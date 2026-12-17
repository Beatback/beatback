package common.beatback.levels

import common.beatback.game.PercentageHandler
import common.beatback.game.PlayerHandler
import common.beatback.game.PracticeHandler
import common.beatback.game.StartposHandler
import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.levels.gui.LevelEditingScreen
import common.beatback.levels.gui.LevelSelectionScreen
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.LevelRating
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import common.beatback.lib.PhotonHelper
import common.beatback.lib.ResourcePackLoader
import common.beatback.lib.ShaderLoader
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.keksuccino.melody.resources.audio.openal.ALAudioBuffer
import de.keksuccino.melody.resources.audio.openal.ALAudioClip
import de.keksuccino.spiffyhud.customization.SpiffyOverlayScreen
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.event.common.PlayerEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.sound.client.Mp3AudioStream
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import de.luckymcdev.foundryengine.world.common.StorageSourceManager
import net.aminoglycoside.modernmarkings.block.ModBlocks
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.toasts.ToastManager
import net.minecraft.client.gui.components.toasts.TutorialToast
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.GenericMessageScreen
import net.minecraft.client.gui.screens.LevelLoadingScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.sounds.AudioStream
import net.minecraft.client.sounds.JOrbisAudioStream
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.client.event.ScreenEvent
import net.neoforged.neoforge.client.event.ToastAddEvent
import org.jspecify.annotations.Nullable
import org.lwjgl.openal.AL10
import org.lwjgl.openal.AL11

class LevelLoader implements BundleEntrypoint { // TODO: fix chunks not loaded bug sometimes still happening
    static final def FM_LEVEL_VARIABLE_NAME = "level_to_open"
    static final def FM_DOWNLOAD_LEVEL_VARIABLE_NAME = "level_to_download"
    static final def FM_DOWNLOADING_VARIABLE_NAME = "downloading_level"
    static final def FM_RESTART_VARIABLE_NAME = "restart_level"
    static final def FM_ENABLE_DEATH_SCREEN_VARIABLE_NAME = "enable_death_screen"
    static final def FM_SAVE_TO_OPEN_AFTER_DISCONNECT_VARIABLE_NAME = "save_to_open_after_disconnect"

    static final def NO_DEATH_SCREEN_RESPAWN_DELAY = 250
    static final def DEFAULT_PLAY_RENDER_DIST = 16

    static Integer startingTick = 0
    static boolean dead = false

    static Boolean restartingLevel = false
    static Integer lastChangedStartpos = null

    static @Nullable String currentlyOpenedLevel
    static @Nullable String currentlyOpenedInstance
    static @Nullable ALAudioClip currentlyPlayingSong

    static ArrayList<String> levelIds = []
    static LinkedHashMap<String, LevelInfo> levelIdToInfo = []
    static LinkedHashMap<String, TrackInfo> levelIdToTrackInfo = []

    static LinkedHashMap<String, LevelRating> levelRatings = []

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (VariableHandler.variableExists(FM_RESTART_VARIABLE_NAME)) {
                VariableHandler.removeVariable(FM_RESTART_VARIABLE_NAME)
                restartLevel()
                return
            }
            else if (VariableHandler.variableExists(FM_DOWNLOAD_LEVEL_VARIABLE_NAME)) {
                def levelId = VariableHandler.getVariable(FM_DOWNLOAD_LEVEL_VARIABLE_NAME).getValue()

                VariableHandler.setVariable(LevelSelectionScreen.SELECTED_LEVEL_UPDATE_AVAILABLE_VARIABLE_NAME, "0")
                VariableHandler.setVariable(LevelSelectionScreen.SELECTED_LEVEL_LOCAL_VARIABLE_NAME, "0")

                VariableHandler.setVariable(FM_DOWNLOADING_VARIABLE_NAME, "1")
                VariableHandler.removeVariable(FM_DOWNLOAD_LEVEL_VARIABLE_NAME)

                GithubAuth.downloadLevelFromGithub(levelId)
            }

            if (!VariableHandler.variableExists(FM_LEVEL_VARIABLE_NAME)) return
            def levelId = VariableHandler.getVariable(FM_LEVEL_VARIABLE_NAME).getValue()
            VariableHandler.removeVariable(FM_LEVEL_VARIABLE_NAME)

            openLevel(levelId)
        }

        ClientEvents.loggedIn {
            if (currentlyOpenedInstance == null) return

            // TODO: remove hunger from hud as well
            // CommandRegistry.startTestMap((ServerPlayer)it.entity) // TEST
            startLevel() // TODO: add some delay?
        }
        BundleEvents.custom(ScreenEvent.Closing.class, {
            if (
                !(it.screen instanceof LevelLoadingScreen) ||
                currentlyOpenedInstance == null
            ) return

            new Thread({
                playLevelSong((Integer)(Math.floor(startingTick / 2)))
            }).start()
            PlayerHandler.tick = startingTick
        })
        PlayerEvents.loggedOut {
            VariableHandler.setVariable(StartposHandler.SELECTED_STARTPOS_FM_VARIABLE_NAME, "0")
            VariableHandler.setVariable(PracticeHandler.IN_PRACTICE_MODE_FM_VARIABLE_NAME, "0")
            VariableHandler.setVariable(PracticeHandler.IN_SAFE_MODE_FM_VARIABLE_NAME, "0")

            if (currentlyOpenedInstance == null) return

            stopLevelSong()
            PercentageHandler.writePercentageRecord(currentlyOpenedLevel, Math.min(PercentageHandler.getCurrentPercentage(), 99.9D))
            StorageSourceManager.deleteInstance(currentlyOpenedInstance)

            FileIO.deleteDirectory(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${currentlyOpenedLevel}"))
//            def shaderPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${currentlyOpenedLevel}_shaders")
//            if (FileIO.exists(shaderPath)) FileIO.deleteDirectory(shaderPath)
//            def shaderConfigPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${currentlyOpenedLevel}_shaders.txt")
//            if (FileIO.exists(shaderConfigPath)) FileIO.delete(shaderConfigPath)

            currentlyOpenedLevel = null
            currentlyOpenedInstance = null

            if (restartingLevel) return

            if (VariableHandler.variableExists(LevelEditingScreen.FM_EDITOR_TRANSFERRED_FROM_SAVE_VARIABLE_NAME)) VariableHandler.removeVariable(LevelEditingScreen.FM_EDITOR_TRANSFERRED_FROM_SAVE_VARIABLE_NAME)
            ResourcePackLoader.unloadResourcePacks()
            if (VariableHandler.variableExists(FM_SAVE_TO_OPEN_AFTER_DISCONNECT_VARIABLE_NAME)) {
                def save = VariableHandler.getVariable(FM_SAVE_TO_OPEN_AFTER_DISCONNECT_VARIABLE_NAME).value
                VariableHandler.removeVariable(FM_SAVE_TO_OPEN_AFTER_DISCONNECT_VARIABLE_NAME)
                Minecraft.getInstance().execute {
                    new EnterWorldAction().execute(save)
                }
            }
        }
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (
                currentlyOpenedInstance == null ||
                !(it.getNewScreen() instanceof DeathScreen) ||
                (!VariableHandler.variableExists(FM_ENABLE_DEATH_SCREEN_VARIABLE_NAME) || VariableHandler.getVariable(FM_ENABLE_DEATH_SCREEN_VARIABLE_NAME).value == "1")
            ) return

            it.setCanceled(true)
            if (dead) return
            dead = true

            BeatbackData.INSTANCE.speed = 0

            def mc = Minecraft.getInstance()
            stopLevelSong()
            mc.soundManager.play(SimpleSoundInstance.forUI(
                SoundEvents.PLAYER_HURT,
                1
            ))

            new Timer().schedule(
                {
                    mc.execute {restartLevel()}
                },
                NO_DEATH_SCREEN_RESPAWN_DELAY // TODO: make configurable?
            )
        })
        BundleEvents.custom(ScreenEvent.Init.Post.class, {
            if (currentlyPlayingSong == null) return

            Screen screen = it.getScreen()
            if (
                screen.isPauseScreen() &&
                !(screen instanceof SpiffyOverlayScreen)
//                || (screen instanceof CustomGuiBaseScreen && FM_PAUSE_SCREEN_IDS.contains(((CustomGuiBaseScreen)screen).identifier))
            ) currentlyPlayingSong.pause()
            else if (screen instanceof DeathScreen) stopLevelSong()
        })
        BundleEvents.custom(ScreenEvent.Closing.class, {
            if (
                currentlyPlayingSong == null ||
                !currentlyPlayingSong.paused
            ) return

            currentlyPlayingSong.resume()
        })

        BundleEvents.custom(ToastAddEvent.class, {
            if (it.toast instanceof TutorialToast) it.setCanceled(true)
        })
    }
    @Override
    void onUnload() {
        StorageSourceManager.clearInstanced()
    }

    static String instanceLevel(String levelId) {
        // println(levelId) // TEST
        def instanceLevelId = "${levelId}_${UUID.randomUUID().toString()}"

        def mapPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${levelId}")
        if (FileIO.exists(mapPath)) FileIO.delete(mapPath)
//        def shadersPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${levelId}_shaders")
//        if (FileIO.exists(shadersPath)) FileIO.delete(shadersPath)

        def levelZip = FileOrganizer.DEFAULT_SUBDIRS["levels"].resolve("${levelId}.bbmap")
        FileIO.saveZipEntry(
            levelZip,
            "level/",
            mapPath
        )
//        if (FileIO.listZip(levelZip).find {it == "shaders/"}) FileIO.saveZipEntry(
//            levelZip,
//            "shaders/",
//            shadersPath
//        )

        StorageSourceManager.ensureInstanced(instanceLevelId, StorageSourceManager.resolveWorldPath(FileOrganizer.DEFAULT_SUBDIRS["cache"], levelId))
        return instanceLevelId
    }

    static void openLevel(String levelId) {
        if (levelId == null) return

        def mc = Minecraft.getInstance()
        if (mc.level != null) mc.disconnect(new TitleScreen(), true)
        StorageSourceManager.clearInstanced()

        currentlyOpenedLevel = levelId
        currentlyOpenedInstance = instanceLevel(levelId)

        BeatbackData.INSTANCE.tiltingRight = false
        BeatbackData.INSTANCE.tiltingLeft = false
        BeatbackData.INSTANCE.breakingBlocks = false

        def packPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${currentlyOpenedLevel}/beatback_data/resourcepack")
        if (FileIO.exists(packPath)) mc.setScreen(new GenericMessageScreen(Component.literal("Loading resource pack...")))
        ResourcePackLoader.loadResourcePackFromPath(packPath, {
            new EnterWorldAction().execute(currentlyOpenedInstance)
        })
    }
    static void restartLevel() {
        if (currentlyOpenedLevel == null) return

        stopLevelSong()
        PercentageHandler.writePercentageRecord(currentlyOpenedLevel, Math.min(PercentageHandler.getCurrentPercentage(), 99.9D))

        restartingLevel = true
        if (lastChangedStartpos == StartposHandler.currentStartPos) {
            VariableHandler.removeVariable(StartposHandler.STARTPOS_CHANGED_FM_VARIABLE_NAME)
            lastChangedStartpos = null
        }
        else if (VariableHandler.variableExists(StartposHandler.STARTPOS_CHANGED_FM_VARIABLE_NAME)) lastChangedStartpos = StartposHandler.currentStartPos

        openLevel(currentlyOpenedLevel)
    }

    static void startLevel() {
        def player = HelperFunctions.getSingleplayerServerPlayer()
        def server = player.level().server

        dead = false

        if (!restartingLevel) {
            TriggerPlayHandler.conditionCheckResults = [:]
            PracticeHandler.setPracticeMode(false)
        }
        PercentageHandler.addAttempt(currentlyOpenedLevel)

        HelperFunctions.setEnabledWorldCommands(server, false)
        ShaderLoader.loadShaderFromPath(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${currentlyOpenedLevel}/beatback_data/shaders"))
        PhotonHelper.setPhotonDirectory(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${currentlyOpenedLevel}/beatback_data/photon"))
        player.setGameMode(GameType.SURVIVAL)
        player.inventory.selectedSlot = 0
        player.inventory.clearContent()
        player.connection.send(new ClientboundSetHeldSlotPacket(0))
        HelperFunctions.teleportToLevelDim(player)
        if (player.level().getBlockState(LevelCreator.ORIGIN_ARROW_POSITION).is(ModBlocks.FLOOR_MARKING_WHITE_ARROW))
            player.level().setBlock(LevelCreator.ORIGIN_ARROW_POSITION, Blocks.AIR.defaultBlockState(), 3)
        BeatbackData.INSTANCE.speed = 0
        Minecraft.getInstance().options.renderDistance().set(DEFAULT_PLAY_RENDER_DIST)

        TriggerPlayHandler.calculateSortedTriggers()
        calculateAndSetStartposes()
        if (PracticeHandler.inPractice) PracticeHandler.teleportToLastCheckpoint()
        if (StartposHandler.currentStartPos == 0 && !PracticeHandler.inPractice) TriggerPlayHandler.activateTriggersBeforeZ(player, 0)
        VariableHandler.setVariable(PracticeHandler.IN_SAFE_MODE_FM_VARIABLE_NAME, StartposHandler.currentStartPos > 0 || PracticeHandler.inPractice ? "1" : "0")
        PercentageHandler.calculateLevelTime()

        Minecraft.getInstance().soundManager.stop()
        startingTick = (
            PracticeHandler.inPractice ?
            PercentageHandler.getLevelTimeOnZPos(PracticeHandler.checkpoints.getLast().z) :
            (
                StartposHandler.currentStartPos != 0 ?
                PercentageHandler.getLevelTimeOnZPos(StartposHandler.getCurrentStartingPosition().z()) :
                0
            )
        )
        PlayerHandler.tick = startingTick
        BeatbackData.INSTANCE.buildMode = false
        BeatbackData.INSTANCE.won = false

        calculateLevelSong(currentlyOpenedLevel, levelIdToTrackInfo[currentlyOpenedLevel].ext())
        restartingLevel = false
    }

    static void calculateAndSetStartposes() {
        if (!restartingLevel) StartposHandler.currentStartPos = 0
        StartposHandler.calculateSortedStartPoses()
        if (StartposHandler.currentStartPos > 0) StartposHandler.setStartposToCurrent()

        VariableHandler.setVariable(StartposHandler.SELECTED_STARTPOS_FM_VARIABLE_NAME, String.valueOf(StartposHandler.currentStartPos))
    }

    static void calculateLevelSong(String levelId, String ext) {
        def songPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${levelId}.${ext}")

        ALAudioClip clip = ALAudioClip.create()
        AudioStream stream

        switch (ext) {
            case "mp3":
                stream = new Mp3AudioStream(
                    new ByteArrayInputStream(FileIO.readBytes(songPath))
                )
                break
            case "ogg":
                stream = new JOrbisAudioStream(
                    new ByteArrayInputStream(FileIO.readBytes(songPath))
                )
                break
            default:
                return
        }

        clip.setStaticBuffer(
            new ALAudioBuffer(stream.readAll(), stream.getFormat())
        )
        currentlyPlayingSong = clip
        println(currentlyPlayingSong)
    }
    static void playLevelSong() {
        playLevelSong(0)
    }
    static void playLevelSong(Integer offsetInTicks) {
        if (currentlyPlayingSong == null) return
        Float secondsOffset = offsetInTicks / 20 // TODO: account for TPS?? does this even need it

        int source = ReflectionHelper.getFieldValue(currentlyPlayingSong, "source")
        int buffer = AL11.alGetSourcei(source, AL11.AL_BUFFER)
        def duration = getBufferDuration(buffer)

        if (duration < secondsOffset) {
            currentlyPlayingSong.stop()
            return
        }
        else AL11.alSourcef(source, AL11.AL_SEC_OFFSET, secondsOffset)

        currentlyPlayingSong.setVolume(Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC)) // TODO: replace main menu music
        currentlyPlayingSong.play()
    }
    static Double getBufferDuration(int buffer) {
        return (AL11.alGetBufferi(buffer, AL11.AL_SIZE) * 8) / (AL11.alGetBufferi(buffer, AL11.AL_CHANNELS) * AL11.alGetBufferi(buffer, AL11.AL_BITS)) / AL11.alGetBufferi(buffer, AL11.AL_FREQUENCY)
    }
    static void stopLevelSong() {
        if (currentlyPlayingSong == null) return

        currentlyPlayingSong.stop()
        currentlyPlayingSong = null
    }
}