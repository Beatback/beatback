package common.beatback.levels.gui


import com.google.gson.JsonParser
import com.mojang.serialization.Lifecycle
import common.beatback.levels.FileOrganizer
import common.beatback.levels.LevelCreator
import common.beatback.levels.SongSelector
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.world.level.GameType
import net.minecraft.world.level.LevelSettings
import net.minecraft.world.level.storage.LevelStorageSource
import net.minecraft.world.level.storage.PrimaryLevelData
import net.minecraft.world.level.storage.WorldData
import net.neoforged.neoforge.client.event.ScreenEvent

import java.nio.file.Path

class LevelEditingScreen implements BundleEntrypoint {
    final static def LEVEL_EDITING_SCREEN_IDENTIFIER = "pause_screen.build_mode.level_edit"
    final static def FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME = "save_new_level_data"

    static Path savePath
    static Path infoJsonFile
    static LevelInfo levelInfo
    static Path trackFile
    static TrackInfo trackInfo

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Opening.class, {
            def screen = it.getNewScreen()
            if (
                !(screen instanceof CustomGuiBaseScreen) ||
                ((CustomGuiBaseScreen)screen).identifier != LEVEL_EDITING_SCREEN_IDENTIFIER
            ) return

            savePath = HelperFunctions.getCurrentWorldDirectory().resolve(LevelCreator.SAVE_PATH_SUBDIR)
            infoJsonFile = FileIO.list(savePath).find({it.toString().endsWith(".json")})
            levelInfo = LevelInfo.fromJSON(
                JsonParser.parseString(FileIO.readText(infoJsonFile)).getAsJsonObject()
            )

            trackFile = HelperFunctions.findSongInSubdir(savePath)
            def coverPath = FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"].resolve("${SongSelector.NEW_LEVEL_SONG_FILENAME}.png")
            trackInfo = trackFile != null ? FileOrganizer.extractCoverAndTrackInfo(
                coverPath,
                trackFile,
                trackFile.fileName.toString().split("\\.", 2)[1]
            ) : TrackInfo.DEFAULT
            if (trackFile == null) FileIO.copy(FileOrganizer.DEFAULT_COVER_PATH, coverPath)

            VariableHandler.setVariable(LevelCreator.FM_NEW_LEVEL_NAME_VARIABLE_NAME, levelInfo.name())
            VariableHandler.setVariable(LevelCreator.FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME, levelInfo.description())
            VariableHandler.setVariable(SongSelector.FM_NEW_LEVEL_SONG_FORMATTED_VARIABLE_NAME, trackInfo.format())
        })
        ClientEvents.tick {
            if (
                !VariableHandler.variableExists(FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME) ||
                (levelInfo == null || infoJsonFile == null)
            ) return
            VariableHandler.removeVariable(FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME)

            def newLevelName = VariableHandler.getVariable(LevelCreator.FM_NEW_LEVEL_NAME_VARIABLE_NAME).getValue()
            def newLevelDescription = VariableHandler.getVariable(LevelCreator.FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME).getValue()

            FileIO.writeText(infoJsonFile, HelperFunctions.GSON.toJson(new LevelInfo(
                newLevelName,
                levelInfo.author(), // TODO
                newLevelDescription,
                HelperFunctions.CURRENT_PROTOCOL_VERSION
            ).toJSON()))
            renameCurrentWorld(newLevelName)

            def newTrackFile = HelperFunctions.findSongInSubdir(FileOrganizer.DEFAULT_SUBDIRS["cache"], SongSelector.NEW_LEVEL_SONG_FILENAME)
            if (newTrackFile == null) return

            def oldTrackFile = HelperFunctions.findSongInSubdir(savePath)
            if (oldTrackFile != null) FileIO.delete(oldTrackFile)
            FileIO.copy(
                newTrackFile,
                oldTrackFile ?: savePath.resolve("song.${newTrackFile.fileName.toString().split("\\.", 2)[1]}")
            )
        }
    } // TODO: export button functionality
    @Override
    void onUnload() {}

    static void renameCurrentWorld(String newName) {
        def server = HelperFunctions.getSingleplayerServer()

        def storageSource = (LevelStorageSource.LevelStorageAccess)ReflectionHelper.getFieldValue(server, "storageSource")
        storageSource.renameLevel(newName)

        def worldData = (WorldData)ReflectionHelper.getFieldValue(server, "worldData")
        if (!(worldData instanceof PrimaryLevelData)) {
            println("!!!")
            return
        }
        def primaryLevelData = (PrimaryLevelData)worldData

        ReflectionHelper.setFieldValue(
            ReflectionHelper.getDeclaredField(primaryLevelData.class, "settings"),
            primaryLevelData,
            new LevelSettings(
                newName,
                worldData.levelSettings.gameType(),
                worldData.levelSettings.difficultySettings(),
                worldData.levelSettings.allowCommands(),
                worldData.levelSettings.dataConfiguration(),
                worldData.levelSettings.lifecycle()
            )
        )
    }
}
