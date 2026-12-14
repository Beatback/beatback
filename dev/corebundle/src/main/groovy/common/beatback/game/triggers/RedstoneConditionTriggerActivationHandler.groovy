package common.beatback.game.triggers

import common.beatback.game.triggers.be.conditional.RedstoneConditionTriggerBlockEntity
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.BlockEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.core.BlockPos
import net.minecraft.nbt.ListTag

class RedstoneConditionTriggerActivationHandler implements BundleEntrypoint {
    @Override
    void onLoad() {
        BlockEvents.neighborNotify { // TODO: fix logic
            if (
                BeatbackData.INSTANCE.buildMode ||
                it.level.isClientSide() ||
                it.state.block != HelperFunctions.getBlockByName("redstone_condition_trigger")
            ) return

            def server = HelperFunctions.getSingleplayerServer()
            def event = it

            new Timer().schedule({
                server.execute {
                    if (!event.level.hasNeighborSignal(event.pos)) return

                    def be = (RedstoneConditionTriggerBlockEntity) event.level.getBlockEntity(event.pos)
                    def mode = be.getMode()

                    if (mode == RedstoneConditionTriggerBlockEntity.Mode.REDSTONE_AND_PASSBY) return
                    else if (
                        mode == RedstoneConditionTriggerBlockEntity.Mode.REDSTONE_ONLY &&
                        TriggerPlayHandler.conditionCheckResults.containsKey(event.pos) &&
                        TriggerPlayHandler.conditionCheckResults.get(event.pos)
                    ) return

                    TriggerPlayHandler.conditionCheckResults.put(event.pos, true)

                    def column = new ArrayList(BeatbackData.INSTANCE.triggersInLevel.toList().findAll() { pos ->
                        ((ListTag) pos).getInt(0).get() == event.pos.x &&
                        ((ListTag) pos).getInt(1).get() < event.pos.y &&
                        ((ListTag) pos).getInt(2).get() == event.pos.z
                    }.collect { pos ->
                        new BlockPos(
                            ((ListTag) pos).getInt(0).get(),
                            ((ListTag) pos).getInt(1).get(),
                            ((ListTag) pos).getInt(2).get()
                        )
                    }.sort { p1, p2 -> p2 == null ? 0 : Integer.compare(p1.y, p2.y) }.reversed().findAll({ pos ->
                        event.level.getBlockState(pos).block != HelperFunctions.getBlockByName("speed_trigger")
                    }))
                    TriggerPlayHandler.activateTriggerColumn(
                        HelperFunctions.getSingleplayerServerPlayer(),
                        column
                    )
                }
            }, 100)
        }
    }
    @Override
    void onUnload() {}
}
