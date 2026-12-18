package common.beatback.game

import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.nbt.ListTag
import net.minecraft.world.phys.Vec3

class StartposHandler implements BundleEntrypoint { // TODO: add song and percentage offsets
    final static def SELECTED_STARTPOS_FM_VARIABLE_NAME = "selected_startpos"
    final static def STARTPOS_AMOUNT_FM_VARIABLE_NAME = "startpos_amount"
    final static def STARTPOS_CHANGED_FM_VARIABLE_NAME = "startpos_changed"

    static ArrayList<BlockPos> sortedStartPoses = [new BlockPos(0, 1, 0)]
    static Integer currentStartPos = 0

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (BeatbackData.INSTANCE.buildMode || sortedStartPoses.size() < 2) return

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
        VariableHandler.setVariable(STARTPOS_CHANGED_FM_VARIABLE_NAME, "1")
        if (PracticeHandler.inPractice) {
            PracticeHandler.checkpoints = [getCurrentStartingPosition()]
            PracticeHandler.recalculateLastCheckpointFraction()
        }

//        setStartposToCurrent() // TEST
        LevelLoader.restartLevel()
    }

    static void setStartposToCurrent() {
        setStartpos(currentStartPos)
    }
    static void setStartpos(Integer startpos) {
        def currentStartingPos = getStartingPosition(startpos)
        def player = HelperFunctions.getSingleplayerServerPlayer()

        HelperFunctions.teleportToAndForceLoad(player, currentStartingPos.x(), currentStartingPos.y(), currentStartingPos.z())
        if (!PracticeHandler.inPractice) TriggerPlayHandler.activateTriggersBeforeZ(player, currentStartingPos.z())
    }
    static Vec3 getStartingPosition(Integer startpos) {
        def currentStartPosition = sortedStartPoses.get(startpos)
        return new Vec3(0.5, HelperFunctions.findGroundAt(HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer), 0, currentStartPosition.z, currentStartPosition.y), currentStartPosition.z)
    }
    static Vec3 getCurrentStartingPosition() {
        return getStartingPosition(currentStartPos)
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
        VariableHandler.setVariable(STARTPOS_AMOUNT_FM_VARIABLE_NAME, String.valueOf(sortedStartPoses.size() - 1))
    }
}
