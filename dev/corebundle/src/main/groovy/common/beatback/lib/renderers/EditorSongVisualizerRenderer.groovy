package common.beatback.lib.renderers

import common.beatback.game.PercentageHandler
import common.beatback.game.triggers.be.SpeedTriggerBlockEntity
import common.beatback.levels.gui.LevelEditingScreen
import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import common.beatback.session.BeatbackData
import de.keksuccino.melody.resources.audio.openal.ALAudioBuffer
import de.keksuccino.melody.resources.audio.openal.ALAudioClip
import de.keksuccino.spiffyhud.customization.SpiffyOverlayScreen
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.gizmos.Gizmos
import net.minecraft.nbt.ListTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.ARGB
import net.minecraft.util.debug.DebugValueAccess
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.RegisterDebugRenderersEvent
import net.neoforged.neoforge.client.event.ScreenEvent
import org.lwjgl.openal.AL11

import java.util.function.Function

class EditorSongVisualizerRenderer implements BundleEntrypoint {
    final static Integer PLAY_SONG_FROM_POS_Z_MINUS = 10
    static ALAudioClip song

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (!BeatbackData.INSTANCE.buildMode) return
            while (KeybindRegistry.INSTANCED_KEYBINDS.get("preview_song_in_editor").consumeClick()) toggleSong()
        }
        ClientEvents.loggedOut {
            if (song == null) return

            song.stop()
            song = null
        }
        BundleEvents.custom(ScreenEvent.Init.Post.class, {
            if (song == null) return

            Screen screen = it.getScreen()
            if (
                screen.isPauseScreen() &&
                !(screen instanceof SpiffyOverlayScreen)
            ) song.pause()
        })
        BundleEvents.custom(ScreenEvent.Closing.class, {
            if (
                song == null ||
                !song.paused
            ) return
            song.resume()
        })

        EngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        EngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onFMLClientSetupEvent(RegisterDebugRenderersEvent it) {
        it.register((Function<Minecraft, DebugRenderer.SimpleDebugRenderer>)({ Minecraft mc ->
            return new Renderer(mc)
        }))
    }

    private static void toggleSong() {
        if (song != null) {
            song.stop()
            song = null
            return
        }

        LevelEditingScreen.readLevelData()
        def songPath = HelperFunctions.findSongInSubdir(LevelEditingScreen.savePath)
        if (songPath == null) {
            HelperFunctions.getSingleplayerServerPlayer().sendSystemMessage(Component.literal("Couldn't play the song because you seem to have none selected! Upload one in the export sub-menu in the pause menu"))
            return
        }
        def stream = HelperFunctions.getAudioFileStream(songPath)
        if (stream == null) return

        def clip = ALAudioClip.create()
        clip.setStaticBuffer(
            new ALAudioBuffer(stream.readAll(), stream.getFormat())
        )
        song = clip

        HelperFunctions.playSongWithOffset(song, getLevelTimeOnZPosInBuildMode(
            Math.max(HelperFunctions.getSingleplayerServerPlayer().blockPosition().z - PLAY_SONG_FROM_POS_Z_MINUS, 0)
        ))
    }
    static Integer getLevelTimeOnZPosInBuildMode(Double zPos) { // TODO: maybe merge this with the play mode stuff idk
        def time = 0
        def dim = HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer)
        def speedTriggers = BPMMarkerRenderer.Renderer.getFinalTriggersOfTypeBuildMode("speed").findAll {
            it.z <= zPos
        }

        if (speedTriggers.isEmpty() || speedTriggers[0].z > 0) return 0
        for (int i = 0; i < speedTriggers.size(); i++) {
            def nextZPos = Math.max((i == speedTriggers.size() - 1) ? zPos : speedTriggers[i + 1].z, 0)
            def pos = speedTriggers.get(i)
            def currentZPos = Math.max(pos.z, 0)
            def speedTrigger = (SpeedTriggerBlockEntity)dim.getChunkAt(pos).getBlockEntity(pos)

            if (speedTrigger.blocksPerTick == 0) continue
            time += (nextZPos - currentZPos) / speedTrigger.blocksPerTick
        }
        return time
    }
    static Double getZPosAtLevelTimeInBuildMode(Double time) {
        def zPos = null
        def dim = HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer)
        def speedTriggers = BPMMarkerRenderer.Renderer.getFinalTriggersOfTypeBuildMode("speed")
        def winTriggers = BPMMarkerRenderer.Renderer.getFinalTriggersOfTypeBuildMode("win").sort {it.z}
        def winTrigger = winTriggers.isEmpty() ? null : winTriggers[0]

        if (speedTriggers.isEmpty() || speedTriggers[0].z > 0 || winTrigger == null) return 0
        for (int i = 0; i < speedTriggers.size(); i++) {
            def nextZPos = Math.max((i == speedTriggers.size() - 1) ? winTrigger.z : speedTriggers[i + 1].z, 0)
            def pos = speedTriggers.get(i)
            def currentZPos = Math.max(pos.z, 0)
            def speedTrigger = (SpeedTriggerBlockEntity)dim.getChunkAt(pos).getBlockEntity(pos)

            if (speedTrigger.blocksPerTick == 0) continue

            def timeOfSegment = (nextZPos - currentZPos) / speedTrigger.blocksPerTick
            if (timeOfSegment < time) {
                time -= timeOfSegment
                continue
            }

            zPos = currentZPos + (time * speedTrigger.blocksPerTick)
            break
        }
        return zPos ?: winTrigger.z
    }

    static class Renderer implements DebugRenderer.SimpleDebugRenderer { // Copied and modified from ChunkBorderRenderer
        private final Minecraft minecraft

        private static final int COLOR = ARGB.colorFromFloat(1.0F, 1.0F, 0.0F, 0.0F)
        private static final float WIDTH = 16.0F

        Renderer(Minecraft minecraft) {
            this.minecraft = minecraft
        }

        void emitGizmos(double camX, double camY, double camZ, DebugValueAccess debugValues, Frustum frustum, float partialTicks) {
            if (song == null || this.minecraft.screen != null) return

            float ymin = (float)this.minecraft.level.getMinY()
            float ymax = (float)(this.minecraft.level.getMaxY() + 1)

            int source = ReflectionHelper.getFieldValue(song, "source")
            Double time = AL11.alGetSourcef(source, AL11.AL_SEC_OFFSET) * 20
            def z = getZPosAtLevelTimeInBuildMode(
                time
            )

            Gizmos.line(
                new Vec3(
                    0.5,
                    ymin,
                    z
                ), new Vec3(
                    0.5,
                    ymax,
                    z
                ),
                COLOR,
                WIDTH
            )
        }
    }

}
