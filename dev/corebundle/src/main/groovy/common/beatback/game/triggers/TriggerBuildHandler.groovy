package common.beatback.game.triggers

import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.event.BlockEvents
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.event.ServerEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.server.commands.data.BlockDataAccessor
import net.minecraft.server.commands.data.DataCommands
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.state.BlockState

class TriggerBuildHandler implements BundleEntrypoint {
    static final def TRIGGER_BLOCK_TAG = TagKey.create(Registries.BLOCK, Common.id("beatback", "trigger_blocks"))
    static final def NO_FM_UI_TRIGGER_BLOCK_TAG = TagKey.create(Registries.BLOCK, Common.id("beatback", "trigger_blocks/no_fm_ui"))

    static final def FM_SAVE_BLOCK_ENTITY_VARIABLE_NAME = "blockentityvalueschanged"
    static final def FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX = "blockentityvalue_"
    static final def FM_BLOCK_ENTITY_PREVIOUS_DATA_VARIABLE_PREFIX = "prevblockentityvalue_"

    static def triggerGuiOpenLock = false

    @Override
    void onLoad() {
        BlockEvents.placed {
            if (
                !it.placedBlock.is(TRIGGER_BLOCK_TAG)
            ) return

            if (!BeatbackData.INSTANCE.buildMode) {
                it.setCanceled(true)
                return
            }

            def newPos = new ListTag(3)
            newPos.add(IntTag.valueOf(it.pos.x))
            newPos.add(IntTag.valueOf(it.pos.y))
            newPos.add(IntTag.valueOf(it.pos.z))

            def newTriggers = BeatbackData.INSTANCE.triggersInLevel
            newTriggers.add(newPos)
            BeatbackData.INSTANCE.triggersInLevel = newTriggers

            // println(BeatbackData.INSTANCE.triggersInLevel) // TEST
        }
        BlockEvents.broken {
            if (!(it.level instanceof ServerLevel)) return

            for (int i = 0; i < BeatbackData.INSTANCE.triggersInLevel.size(); i++) {
                ListTag p = (ListTag)BeatbackData.INSTANCE.triggersInLevel.get(i)
                if (
                    p.getInt(0).get() != it.pos.x ||
                    p.getInt(1).get() != it.pos.y ||
                    p.getInt(2).get() != it.pos.z
                ) continue

                def newTriggers = BeatbackData.INSTANCE.triggersInLevel
                newTriggers.removeAt(i)
                BeatbackData.INSTANCE.triggersInLevel = newTriggers

                // println(BeatbackData.INSTANCE.triggersInLevel) // TEST

                break
            }
        }
        BlockEvents.rightClicked {
            def state = it.level.getBlockState(it.pos)
            if (
                !BeatbackData.INSTANCE.buildMode ||
                !it.entity.getItemInHand(it.hand).is(Items.AIR) ||
                !state.is(TRIGGER_BLOCK_TAG) ||
                state.is(NO_FM_UI_TRIGGER_BLOCK_TAG)
            ) return

            openEditGui(state, it.pos, it.entity)
        }

        ServerEvents.tick {
            if (!VariableHandler.variableExists(FM_SAVE_BLOCK_ENTITY_VARIABLE_NAME)) return
            VariableHandler.removeVariable(FM_SAVE_BLOCK_ENTITY_VARIABLE_NAME)

            def editingTrigger = BeatbackData.INSTANCE.editingTrigger
            if (editingTrigger.isEmpty()) return

            def pos = new BlockPos(
                editingTrigger.getInt(0).get(),
                editingTrigger.getInt(1).get(),
                editingTrigger.getInt(2).get()
            )
            def entity = HelperFunctions.getLevelDim(it.server).getBlockEntity(pos)
            def dataAccessor = new BlockDataAccessor(entity, pos)
            BeatbackData.INSTANCE.editingTrigger = new ListTag(0)

            def newData = dataAccessor.getData()
            VariableHandler.variables.forEach {v ->
                if (!v.name.startsWith(FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX)) return

                newData.putString(v.name.replace(FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX, ""), v.value)
                VariableHandler.removeVariable(v.name)
            }
            dataAccessor.setData(newData)
        }
    }
    @Override
    void onUnload() {}

    static void openEditGui(BlockState state, BlockPos pos, Player player) {
        def triggerType = BuiltInRegistries.BLOCK.getKey(state.block).path.replace("_trigger", "")

        def newEditingTrigger = new ListTag()
        newEditingTrigger.addAll([pos.x, pos.y, pos.z].collect(it -> IntTag.valueOf(it)))
        BeatbackData.INSTANCE.editingTrigger = newEditingTrigger

        if (!(player instanceof ServerPlayer)) return
        def sPlayer = (ServerPlayer)player

        // Weird ass bug but idk if there's a better way of avoiding the gui opening twice
        if (triggerGuiOpenLock) {
            triggerGuiOpenLock = false
            return
        }
        triggerGuiOpenLock = true

        def entity = sPlayer.level().getBlockEntity(pos)
        def dataAccessor = new BlockDataAccessor(entity, pos)
        dataAccessor.getData().forEach {k, v ->
            if (!(v instanceof StringTag)) return

            VariableHandler.setVariable("${FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX}${k}", ((StringTag)v).asString().get())
            VariableHandler.setVariable("${FM_BLOCK_ENTITY_PREVIOUS_DATA_VARIABLE_PREFIX}${k}", ((StringTag)v).asString().get())
        }

        sPlayer.level().server.commands.performPrefixedCommand(
            sPlayer.createCommandSourceStack(),
            "openguiscreen trigger_edit.${triggerType}"
        )
    }
}
