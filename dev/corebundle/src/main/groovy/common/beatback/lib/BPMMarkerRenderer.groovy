package common.beatback.lib

import common.beatback.game.PercentageHandler
import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.game.triggers.be.SpeedTriggerBlockEntity
import common.beatback.levels.LevelLoader
import common.beatback.registry.KeybindRegistry
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.gizmos.GizmoStyle
import net.minecraft.gizmos.Gizmos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.ARGB
import net.minecraft.util.debug.DebugValueAccess
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.InputEvent
import net.neoforged.neoforge.client.event.RegisterDebugRenderersEvent
import org.lwjgl.glfw.GLFW

import java.util.function.Function

class BPMMarkerRenderer implements BundleEntrypoint {
    static boolean showBPMMarkers = false
    static boolean pressedKeybind = false

    @Override
    void onLoad() {
        ClientEvents.tick {
            def mc = Minecraft.getInstance()
            if (!mc.options.keyDebugModifier.isDown()) return

            while (KeybindRegistry.INSTANCED_KEYBINDS.get("show_bpm_markers").consumeClick()) {
                ReflectionHelper.setFieldValue(mc.keyboardHandler, "usedDebugKeyAsModifier", true)
                showBPMMarkers = !showBPMMarkers

                ReflectionHelper.invoke(mc.keyboardHandler, "debugFeedbackComponent", Component.literal("BPM markers: ${showBPMMarkers ? "shown" : "hidden"}"))
            }
        }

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

    static class Renderer implements DebugRenderer.SimpleDebugRenderer { // Copied and modified from ChunkBorderRenderer
        private final Minecraft minecraft

        private static final int COLOR = ARGB.colorFromFloat(1.0F, 1.0F, 1.0F, 0.0F)
        private static final float WIDTH = 16.0F
        private static final Integer MAX_FINAL_SPEED_GIZMOS = 512

        Renderer(Minecraft minecraft) {
            this.minecraft = minecraft
        }

        void emitGizmos(double camX, double camY, double camZ, DebugValueAccess debugValues, Frustum frustum, float partialTicks) {
            if (!showBPMMarkers || this.minecraft.screen != null) return

            ServerLevel level = HelperFunctions.getLevelDim(HelperFunctions.getSingleplayerServer())
            Entity cameraEntity = this.minecraft.getCameraEntity()
            SectionPos cameraPos = SectionPos.of(cameraEntity.blockPosition())
            ArrayList<Integer> zMarks = []

            def speedTriggers = getFinalTriggersOfTypeBuildMode("speed").sort {it.z}
            def winTriggers = getFinalTriggersOfTypeBuildMode("win").sort {it.z}
            def winTrigger = winTriggers.isEmpty() ? null : winTriggers[0]

            for (def i = 0; i < speedTriggers.size(); i++) {
                def triggerPos = speedTriggers[i]
                def trigger = level.getChunkAt(triggerPos).getBlockEntity(triggerPos)

                if (!(trigger instanceof SpeedTriggerBlockEntity)) continue
                def speedTrigger = (SpeedTriggerBlockEntity)trigger

                def note = speedTrigger.getNote()
                if (note == 0) continue
                def z = triggerPos.z

                def lastTrigger = i == speedTriggers.size() - 1
                if (lastTrigger && winTrigger == null) {
                    for (def j = 0; j < MAX_FINAL_SPEED_GIZMOS; j++) zMarks.add(z + (note * j))
                    break
                }

                while (z < (
                    lastTrigger ?
                    winTrigger.z + 1 :
                    speedTriggers[i + 1].z
                )) {
                    zMarks.add(z)
                    z += note
                }
            }

            zMarks.forEach {z ->
                Gizmos.line(
                    new Vec3(
                        -2,
                        1,
                        z
                    ), new Vec3(
                        3,
                        1,
                        z
                    ),
                    COLOR,
                    WIDTH
                )
            }
        }

        static ArrayList<BlockPos> getFinalTriggersOfTypeBuildMode(String type) {
            if (BeatbackData.INSTANCE.triggersInLevel.isEmpty()) return []

            def dim = HelperFunctions.getLevelDim(HelperFunctions.getSingleplayerServer())
            def block = HelperFunctions.getBlockByName("${type}_trigger")

            def triggerPoses = BeatbackData.INSTANCE.triggersInLevel.toList().collect({new BlockPos(
                ((ListTag)it).getInt(0).get(),
                ((ListTag)it).getInt(1).get(),
                ((ListTag)it).getInt(2).get()
            )})
            triggerPoses = triggerPoses.findAll {dim.getBlockState(it).block == block}

            ArrayList<BlockPos> foundTriggers = []
            triggerPoses.sort({it.z}).forEach {
                if (triggerPoses.find {pos -> pos.z == it.z && pos.y < it.y} != null) return
                foundTriggers.add(it)
            }

            return foundTriggers
        }
    }

}
