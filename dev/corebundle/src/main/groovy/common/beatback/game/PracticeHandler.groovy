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
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.ClientHooks

class PracticeHandler implements BundleEntrypoint {
    final static String SET_PRACTICE_MODE_FM_VARIABLE_NAME = "set_practice_mode"
    final static String IN_PRACTICE_MODE_FM_VARIABLE_NAME = "practice_mode"
    final static String REMOVE_SAFE_MODE_FM_VARIABLE_NAME = "remove_safe_mode"
    final static String IN_SAFE_MODE_FM_VARIABLE_NAME = "safe_mode"
    final static String LAST_CHECKPOINT_FRACTION = "last_checkpoint_fraction"

    static boolean inPractice = false
    static ArrayList<Vec3> checkpoints = []

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (VariableHandler.variableExists(SET_PRACTICE_MODE_FM_VARIABLE_NAME)) {
                def practiceMode = VariableHandler.getVariable(SET_PRACTICE_MODE_FM_VARIABLE_NAME).value != "0"
                VariableHandler.removeVariable(SET_PRACTICE_MODE_FM_VARIABLE_NAME)

                setPracticeMode(practiceMode)
                if (!practiceMode && LevelLoader.currentlyOpenedInstance != null) {
                    PlayerHandler.tick = 0
                    LevelLoader.restartLevel()
                }
            }
            else if (VariableHandler.variableExists(REMOVE_SAFE_MODE_FM_VARIABLE_NAME)) {
                VariableHandler.removeVariable(REMOVE_SAFE_MODE_FM_VARIABLE_NAME)

                setPracticeMode(false)
                StartposHandler.currentStartPos = 0
                PlayerHandler.tick = 0
            }

            if (!LevelLoader.currentlyOpenedInstance || !inPractice) return

            def player = HelperFunctions.getSingleplayerServerPlayer()
            while (KeybindRegistry.INSTANCED_KEYBINDS.get("add_practice_mode_checkpoint").consumeClick()) {
                checkpoints.add(player.position())
                recalculateLastCheckpointFraction()
            }
            while (KeybindRegistry.INSTANCED_KEYBINDS.get("remove_practice_mode_checkpoint").consumeClick()) {
                if (checkpoints.size() > 1) checkpoints.removeLast()
                recalculateLastCheckpointFraction()
            }
        }
    }
    @Override
    void onUnload() {}

    static void setPracticeMode(Boolean practiceMode) {
        VariableHandler.setVariable(IN_PRACTICE_MODE_FM_VARIABLE_NAME, practiceMode ? "1" : "0")
        VariableHandler.setVariable(IN_SAFE_MODE_FM_VARIABLE_NAME, practiceMode ? "1" : "0")
        inPractice = practiceMode

        if (!practiceMode) checkpoints = []
        else {
            checkpoints = [
                (
                    StartposHandler.currentStartPos > 0 ?
                    StartposHandler.getCurrentStartingPosition() :
                    new Vec3(0.5, HelperFunctions.getLevelDimOriginGround(Minecraft.getInstance().singleplayerServer), 0)
                )
            ]
            recalculateLastCheckpointFraction()
        }
    }
    static void teleportToLastCheckpoint() {
        def player = HelperFunctions.getSingleplayerServerPlayer()
        def practicePos = checkpoints.getLast()

        TriggerPlayHandler.activateTriggersBeforeZ(player, practicePos.z())
        if (practicePos.z() < 0.5) BeatbackData.INSTANCE.tiltingRight = true
        else if (practicePos.z() > 0.5) BeatbackData.INSTANCE.tiltingLeft = true

        HelperFunctions.teleportToAndForceLoad(player, practicePos.x(), practicePos.y(), practicePos.z())
        ClientHooks.onMovementInputUpdate(player, Minecraft.getInstance().player.input)
    }
    static Double recalculateLastCheckpointFraction() {
        def fraction = PercentageHandler.calculatePercentageAtTick(PercentageHandler.getLevelTimeOnZPos(checkpoints.getLast().z())) / 100

        VariableHandler.setVariable(LAST_CHECKPOINT_FRACTION, String.valueOf(fraction))
        return fraction
    }
}
