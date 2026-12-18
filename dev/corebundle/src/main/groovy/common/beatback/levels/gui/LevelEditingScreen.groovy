package common.beatback.levels.gui

import com.google.errorprone.annotations.Var
import com.google.gson.JsonParser
import common.beatback.levels.FileOrganizer
import common.beatback.levels.GithubAuth
import common.beatback.levels.LevelCreator
import common.beatback.levels.LevelLoader
import common.beatback.levels.SongSelector
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.FileHighlighter
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import common.beatback.session.BeatbackSession
import common.beatback.session.BeatbackSessionInstantiator
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.toasts.SystemToast
import net.minecraft.client.gui.screens.GenericMessageScreen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.level.LevelSettings
import net.minecraft.world.level.storage.LevelStorageSource
import net.minecraft.world.level.storage.PrimaryLevelData
import net.minecraft.world.level.storage.WorldData
import net.neoforged.neoforge.client.event.ScreenEvent

import java.nio.file.Path

class LevelEditingScreen implements BundleEntrypoint {
    final static def LEVEL_EDITING_SCREEN_IDENTIFIER = "pause_screen.build_mode.level_edit"

    final static def FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME = "save_new_level_data"
    final static def FM_EXPORT_LEVEL_VARIABLE_NAME = "export_level"
    final static def FM_PUBLISH_LEVEL_VARIABLE_NAME = "publish_level"
    final static def FM_REMOVE_LEVEL_VARIABLE_NAME = "remove_from_servers"
    final static def FM_EXPORT_AND_PLAY_LEVEL_VARIABLE_NAME = "export_and_play_level"

    final static FM_LEVEL_UPLOAD_BLOCKER_VARIABLE_NAME = "level_upload_blocker"
    final static FM_LEVEL_EXPORT_BLOCKER_VARIABLE_NAME = "level_export_blocker"
    final static FM_LEVEL_UPLOADED_VARIABLE_NAME = "level_uploaded"
    final static FM_EDITOR_TRANSFERRED_FROM_SAVE_VARIABLE_NAME = "editor_transferred_from_save"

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

            readLevelData()
        })
        ClientEvents.tick {
            def exportAndPlayLevelCheck = VariableHandler.variableExists(FM_EXPORT_AND_PLAY_LEVEL_VARIABLE_NAME)
            if (!exportAndPlayLevelCheck && (levelInfo == null || infoJsonFile == null)) return

            def saveLevelCheck = VariableHandler.variableExists(FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME)
            def exportLevelCheck = VariableHandler.variableExists(FM_EXPORT_LEVEL_VARIABLE_NAME)
            def publishLevelCheck = VariableHandler.variableExists(FM_PUBLISH_LEVEL_VARIABLE_NAME)
            def removeLevelCheck = VariableHandler.variableExists(FM_REMOVE_LEVEL_VARIABLE_NAME)

            if (saveLevelCheck) {
                VariableHandler.removeVariable(FM_SAVE_NEW_LEVEL_DATA_VARIABLE_NAME)

                saveLevelData()
            }
            else if (exportLevelCheck) {
                VariableHandler.removeVariable(FM_EXPORT_LEVEL_VARIABLE_NAME)

                saveLevelData()
                Minecraft.getInstance().singleplayerServer.execute {exportLevel(true)}
            }
            else if (publishLevelCheck) {
                VariableHandler.removeVariable(FM_PUBLISH_LEVEL_VARIABLE_NAME)
                if (removeLevelCheck) VariableHandler.removeVariable(FM_REMOVE_LEVEL_VARIABLE_NAME)

                def mc = Minecraft.getInstance()

                saveLevelData()
                mc.singleplayerServer.execute {
                    def level = exportLevel(false)

                    new Thread({
                        def success = GithubAuth.publishLevelToRepo(level, removeLevelCheck)

                        VariableHandler.setVariable(FM_LEVEL_UPLOAD_BLOCKER_VARIABLE_NAME, "0")
                        if (success) {
                            BeatbackData.INSTANCE.levelPublished = !removeLevelCheck
                            VariableHandler.setVariable(FM_LEVEL_UPLOADED_VARIABLE_NAME, BeatbackData.INSTANCE.levelPublished ? "1" : "0")
                        }

                        SystemToast.add(
                            mc.toastManager,
                            SystemToast.SystemToastId.WORLD_BACKUP,
                            Component.literal(success ? "Level ${!removeLevelCheck ? "uploaded" : "removed"} successfully!" : "Level ${!removeLevelCheck ? "upload" : "remove"} failed!"),
                            Component.literal(success ? "Check the page opened in your browser for more details" : "Try again later or check the log for more details")
                        )
                    }).start()
                }
            }
            else if (exportAndPlayLevelCheck) {
                VariableHandler.removeVariable(FM_EXPORT_AND_PLAY_LEVEL_VARIABLE_NAME)

                def mc = Minecraft.getInstance()
                mc.setScreen(new GenericMessageScreen(Component.literal("Exporting level...")))

                mc.singleplayerServer.execute {
                    readLevelData()
                    def exportedLevelPath = exportLevel(false)

                    VariableHandler.setVariable(FM_EDITOR_TRANSFERRED_FROM_SAVE_VARIABLE_NAME, HelperFunctions.getCurrentWorldId())
                    mc.execute {
                        LevelLoader.openLevel(exportedLevelPath.fileName.toString().replace(".${FileOrganizer.MAP_EXT}", ""))
                    }
                }
            }
        }
    } // TODO: publish button functionality
    @Override
    void onUnload() {}

    static void readLevelData() {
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

        VariableHandler.setVariable(FM_LEVEL_UPLOADED_VARIABLE_NAME, BeatbackData.INSTANCE.levelPublished ? "1" : "0")
    }
    static void saveLevelData() {
        def newLevelName = VariableHandler.getVariable(LevelCreator.FM_NEW_LEVEL_NAME_VARIABLE_NAME).getValue()
        def newLevelDescription = VariableHandler.getVariable(LevelCreator.FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME).getValue()

        def newLevelInfo = new LevelInfo(
            newLevelName,
            HelperFunctions.getSelfLevelAuthor(),
            newLevelDescription,
            levelInfo.createdTimestamp(),
            System.currentTimeSeconds(),
            HelperFunctions.CURRENT_PROTOCOL_VERSION
        )
        levelInfo = newLevelInfo

        FileIO.writeText(infoJsonFile, HelperFunctions.GSON.toJson(newLevelInfo.toJSON()))
        renameCurrentWorld(newLevelName)

        def newTrackFile = HelperFunctions.findSongInSubdir(FileOrganizer.DEFAULT_SUBDIRS["cache"], SongSelector.NEW_LEVEL_SONG_FILENAME)
        if (newTrackFile == null) return

        def oldTrackFile = HelperFunctions.findSongInSubdir(savePath)
        if (oldTrackFile != null) FileIO.delete(oldTrackFile)
        FileIO.copy(
            newTrackFile,
            oldTrackFile ?: savePath.resolve("song.${newTrackFile.fileName.toString().split("\\.", 2)[1]}")
        )

//        readLevelData()
    }
    static Path exportLevel(boolean showExportedLevel) {
        def isPublished = BeatbackData.INSTANCE.levelPublished // TODO: figure out how to actually make copied levels not be published
        BeatbackData.INSTANCE.levelPublished = false

        def server = Minecraft.getInstance().singleplayerServer
        Common.gameManager.getSession(server.worldData.levelName, BeatbackSession.SESSION_ID).save()
        server.saveEverything(false, true, true)

        def exportedLevelId = "${levelInfo.author()}_${levelInfo.name()}".replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase()
        def cachePath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("_new_level_export")
        FileIO.mkdirs(cachePath)

        def levelPath = cachePath.resolve("level/")
        FileIO.mkdirs(levelPath)
        FileIO.list(HelperFunctions.getCurrentWorldDirectory()).forEach {
            def fName = it.fileName.toString()
            if (!fName.endsWith(".lock")) FileIO.copy(it, levelPath.resolve(fName))
        }

        FileIO.list(savePath).forEach {
            def fName = it.getFileName().toString()
            if (FileOrganizer.CACHED_FILES.contains(fName)) {
                FileIO.copy(it, cachePath.resolve(fName))
                FileIO.delete(levelPath.resolve("beatback_data/${fName}"))
            }
        }

        def cacheZipPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("_new_level_export.zip")
        FileIO.createZipFromFiles(FileIO.list(cachePath), cacheZipPath)

        def finalMapPath = FileOrganizer.DEFAULT_SUBDIRS["levels"].resolve("${exportedLevelId}.bbmap")
        FileIO.copy(cacheZipPath, finalMapPath)

        FileIO.deleteDirectory(cachePath)
        FileIO.delete(cacheZipPath)

        BeatbackData.INSTANCE.levelPublished = isPublished
        FileOrganizer.generateCacheForLevel(finalMapPath)
        VariableHandler.setVariable(FM_LEVEL_EXPORT_BLOCKER_VARIABLE_NAME, "0")

        if (showExportedLevel) FileHighlighter.revealInFileExplorer(finalMapPath)
        return finalMapPath
    }

    static void renameCurrentWorld(String newName) {
        def server = HelperFunctions.getSingleplayerServer()

        def storageSource = (LevelStorageSource.LevelStorageAccess)ReflectionHelper.getFieldValue(server, "storageSource")
        storageSource.renameLevel(newName)

        def worldData = (WorldData)ReflectionHelper.getFieldValue(server, "worldData")
        if (!(worldData instanceof PrimaryLevelData)) return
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
