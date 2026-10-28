package common.beatback.levels.gui

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import common.beatback.levels.LevelCreator
import common.beatback.levels.info.LevelInfo
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.PauseScreen
import net.neoforged.neoforge.client.event.ScreenEvent

import java.nio.file.Path

class LevelEditingScreen implements BundleEntrypoint { // TODO: test
    final static def LEVEL_EDITING_SCREEN_IDENTIFIER = "pause_screen.build_mode.level_edit"
    final static def FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME = "save_new_level_data"

    static Path infoJsonFile
    static LevelInfo levelInfo

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Opening.class, {
            def screen = it.getNewScreen()
            if (
                !(screen instanceof CustomGuiBaseScreen) ||
                ((CustomGuiBaseScreen)screen).identifier != LEVEL_EDITING_SCREEN_IDENTIFIER
            ) return

            infoJsonFile = FileIO.list(HelperFunctions.getCurrentWorldDirectory()).find({it.endsWith(".json")})
            levelInfo = LevelInfo.fromJSON(
                JsonParser.parseString(FileIO.readText(infoJsonFile)).getAsJsonObject()
            )

            VariableHandler.setVariable(LevelCreator.FM_NEW_LEVEL_NAME_VARIABLE_NAME, levelInfo.name())
            VariableHandler.setVariable(LevelCreator.FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME, levelInfo.description())
            // TODO: song stuff
        })
        ClientEvents.tick {
            if (
                !VariableHandler.variableExists(FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME) ||
                (levelInfo == null || infoJsonFile == null)
            ) return
            VariableHandler.removeVariable(FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME)

            FileIO.writeText(infoJsonFile, HelperFunctions.GSON.toJson(new LevelInfo(
                VariableHandler.getVariable(LevelCreator.FM_NEW_LEVEL_NAME_VARIABLE_NAME).getValue(),
                levelInfo.author(), // TODO
                VariableHandler.getVariable(LevelCreator.FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME).getValue(),
                HelperFunctions.CURRENT_PROTOCOL_VERSION
            ).toJSON()))
            // TODO: show toast
        }
    }
    @Override
    void onUnload() {}
}
