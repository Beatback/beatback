package common.beatback.levels

import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.keksuccino.melody.resources.audio.openal.ALAudioBuffer
import de.keksuccino.melody.resources.audio.openal.ALAudioClip
import de.luckymcdev.foundryengine.client.sound.Mp3AudioStream
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.event.EntityEvents
import de.luckymcdev.foundryengine.common.event.PlayerEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.util.FileIO
import de.luckymcdev.foundryengine.common.util.ReflectionHelper
import de.luckymcdev.foundryengine.common.world.StorageSourceManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.PauseScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.client.sounds.AudioStream
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.GameType
import net.minecraft.world.level.portal.TeleportTransition
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.ScreenEvent

class LevelLoader implements BundleEntrypoint {
    static final def FM_LEVEL_VARIABLE_NAME = "level_to_open"
    static final def FM_RESTART_VARIABLE_NAME = "restart_level"

    static String currentlyOpenedLevel
    static String currentlyOpenedInstance
    static ALAudioClip currentlyPlayingSong

    static ArrayList<String> levelIds = []
    static LinkedHashMap<String, LevelInfo> levelIdToInfo = []
    static LinkedHashMap<String, TrackInfo> levelIdToTrackInfo = []

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (VariableHandler.variableExists(FM_RESTART_VARIABLE_NAME)) {
                VariableHandler.removeVariable(FM_RESTART_VARIABLE_NAME)
                openLevel(currentlyOpenedLevel)
                return
            }

            if (!VariableHandler.variableExists(FM_LEVEL_VARIABLE_NAME)) return
            def levelId = VariableHandler.getVariable(FM_LEVEL_VARIABLE_NAME).getValue()
            VariableHandler.removeVariable(FM_LEVEL_VARIABLE_NAME)

            openLevel(levelId)
        }

        PlayerEvents.loggedIn {
            if (currentlyOpenedInstance == null || !(it.entity instanceof ServerPlayer)) return

            // TODO: remove hunger from hud as well
            // CommandRegistry.startTestMap((ServerPlayer)it.entity) // TEST
            startLevel((ServerPlayer)it.entity) // TODO: add some delay?
        }
        PlayerEvents.loggedOut {
            if (currentlyOpenedInstance == null) return

            stopLevelSong()
            StorageSourceManager.deleteInstance(currentlyOpenedInstance)
            FileIO.delete(FileIO.gameDir().resolve("cache/${currentlyOpenedLevel}"))

            currentlyOpenedLevel = null
            currentlyOpenedInstance = null
        }
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (
                currentlyOpenedInstance == null ||
                !(it.getNewScreen() instanceof DeathScreen) ||
                VariableHandler.getVariable("enable_death_screen").value == "1"
            ) return
            it.setCanceled(true)

            restartLevel() // TODO: add x tick delay
        })
        BundleEvents.custom(ScreenEvent.Init.Post.class, {
            if (currentlyPlayingSong == null) return

            Screen screen = it.getScreen()
            if (screen.isPauseScreen()) currentlyPlayingSong.pause()
            else if (screen instanceof DeathScreen) stopLevelSong()
        })
        BundleEvents.custom(ScreenEvent.Closing.class, {
            if (
                currentlyPlayingSong == null ||
                !currentlyPlayingSong.paused
            ) return

            currentlyPlayingSong.resume()
        })
    }
    @Override
    void onUnload() {
        StorageSourceManager.clearInstanced()
    }

    static String instanceLevel(String levelId) {
        // println(levelId) // TEST
        def instanceLevelId = "${levelId}_${UUID.randomUUID().toString()}"

        def mapPath = FileIO.gameDir().resolve("cache/${levelId}/")
        if (FileIO.exists(mapPath)) FileIO.delete(mapPath)

//        FileIO.saveZipEntry(
//            FileIO.gameDir().resolve("levels/${levelId}.bbmap"),
//            "level/",
//            mapPath
//        ) // TODO: change once FE updates in all instances of resolving levels and cache
        // TODO: uncomment the non-cursed implementation above once the bug is fixed in FE
        FileIO.extractZip(
            FileIO.gameDir().resolve("levels/${levelId}.bbmap"),
            FileIO.gameDir().resolve("cache/${levelId}_temp/")
        )
        FileIO.createZip(
            FileIO.gameDir().resolve("cache/${levelId}_temp/level"),
            FileIO.gameDir().resolve("cache/${levelId}_temp.zip")
        )
        FileIO.extractZip(
            FileIO.gameDir().resolve("cache/${levelId}_temp.zip"),
            FileIO.gameDir().resolve("cache/${levelId}")
        )
        FileIO.deleteDirectory(FileIO.gameDir().resolve("cache/${levelId}_temp/"))
        FileIO.delete(FileIO.gameDir().resolve("cache/${levelId}_temp.zip"))

        StorageSourceManager.ensureInstanced(instanceLevelId, StorageSourceManager.resolveWorldPath(FileOrganizer.DEFAULT_SUBDIRS["cache"], levelId))
        return instanceLevelId
    }

    static void openLevel(String levelId) {
        if (levelId == null) return

        if (Minecraft.getInstance().level != null) Minecraft.getInstance().disconnect(new TitleScreen(), true)
        StorageSourceManager.clearInstanced()

        currentlyOpenedLevel = levelId
        currentlyOpenedInstance = instanceLevel(levelId)

        BeatbackData.INSTANCE.tiltingRight = false
        BeatbackData.INSTANCE.tiltingLeft = false
        BeatbackData.INSTANCE.breakingBlocks = false

        new EnterWorldAction().execute(currentlyOpenedInstance) // TODO: figure out why it's not launching the world
    }
    static void restartLevel() {
        openLevel(currentlyOpenedLevel)
    }

    static void startLevel(ServerPlayer player) {
        def server = player.level().server

        player.setGameMode(GameType.SURVIVAL) // TODO: add inventory set trigger
        player.inventory.selectedSlot = 0
        player.connection.send(new ClientboundSetHeldSlotPacket(0))
        player.teleport(new TeleportTransition(
            HelperFunctions.getLevelDim(server),
            new Vec3(0, 1, 0), Vec3.ZERO,
            0, 0, TeleportTransition.DO_NOTHING
        ))
        BeatbackData.INSTANCE.speed = 0

        TriggerPlayHandler.calculateSortedTriggers()
        server.commands.performPrefixedCommand(
            player.createCommandSourceStack(),
            "stopsound ${player.name.string}"
        )
        BeatbackData.INSTANCE.buildMode = false
        BeatbackData.INSTANCE.won = false

        playLevelSong(currentlyOpenedLevel, levelIdToTrackInfo[currentlyOpenedLevel].ext())
    }

    static void playLevelSong(String levelId, String ext) {
        def songPath = FileIO.gameDir().resolve("cache/${levelId}.${ext}") // TODO: fe update

        ALAudioClip clip = ALAudioClip.create()
        AudioStream stream

        switch (ext) {
            case "mp3":
                stream = new Mp3AudioStream(
                    ReflectionHelper.classForName("java.io.ByteArrayInputStream").newInstance(FileIO.readBytes(songPath)) // TODO: non-cursed implementation
                )
                break
            default:
                return
        }

        clip.setStaticBuffer(
            new ALAudioBuffer(stream.readAll(), stream.getFormat())
        )
        currentlyPlayingSong = clip
        currentlyPlayingSong.play()
    }
    static void stopLevelSong() {
        if (currentlyPlayingSong == null) return

        currentlyPlayingSong.stop()
        currentlyPlayingSong = null
    }
}