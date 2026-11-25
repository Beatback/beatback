package common.beatback.game

import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.nbt.ListTag
import net.minecraft.world.phys.Vec3

class StartposHandler implements BundleEntrypoint { // TODO: add song and percentage offsets
    static ArrayList<BlockPos> sortedStartPoses = [new BlockPos(0, 1, 0)]
    static Integer currentStartPos = 0

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (BeatbackData.INSTANCE.buildMode) return

            while (KeybindRegistry.INSTANCED_KEYBINDS.get("next_startpos").consumeClick()) {
                currentStartPos = (currentStartPos + 1) % sortedStartPoses.size()
                onStartPosChange()
            }
            while (KeybindRegistry.INSTANCED_KEYBINDS.get("prev_startpos").consumeClick()) {
                currentStartPos = (currentStartPos - 1 >= 0) ? currentStartPos - 1 : sortedStartPoses.size() - 1
                onStartPosChange()
            }
        }
    }
    @Override
    void onUnload() {}

    static def onStartPosChange() {
//        setStartposToCurrent() // TEST
        LevelLoader.restartLevel()
    }

    static void setStartposToCurrent() {
        setStartpos(currentStartPos)
    }
    static void setStartpos(Integer startpos) {
        def currentStartingPos = getStartingPosition(startpos)
        def player = HelperFunctions.getSingleplayerServerPlayer()

        TriggerPlayHandler.sortedTriggers.keySet().forEach {
            if (it >= currentStartingPos.z()) return
            TriggerPlayHandler.sortedTriggers.get(it).forEach {
                TriggerPlayHandler.activateTriggerColumn(player, it)
            }
        }
        player.teleportTo(currentStartingPos.x(), currentStartingPos.y(), currentStartingPos.z())
    }
    static Vec3 getStartingPosition(Integer startpos) {
        def currentStartPosition = sortedStartPoses.get(startpos)
        return new Vec3(0.5, HelperFunctions.findGroundAt(HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer), 0, currentStartPosition.z, currentStartPosition.y), currentStartPosition.z)
    }
    static void calculateSortedStartPoses() {
        sortedStartPoses = [new BlockPos(0, 1, 0)]

        BeatbackData.INSTANCE.startposesInLevel.toList().sort({((ListTag)it).getInt(2).get()}).forEach {
            sortedStartPoses.add(new BlockPos(
                ((ListTag)it).getInt(0).get(),
                ((ListTag)it).getInt(1).get(),
                ((ListTag)it).getInt(2).get()
            ))
        }
    }
}
