package common.beatback.registry

import com.mojang.blaze3d.platform.InputConstants
import common.beatback.game.KeybindHandler
import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.KeyMapping
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import org.lwjgl.glfw.GLFW
import oshi.util.tuples.Pair

class KeybindRegistry implements BundleEntrypoint {
    static final PLAY_AND_BUILD_MODE_KEYBIND_CATEGORY = new KeyMapping.Category(HelperFunctions.id("play_and_build_mode"))
    static final PLAY_MODE_KEYBIND_CATEGORY = new KeyMapping.Category(HelperFunctions.id("play_mode"))
    static final BUILD_MODE_KEYBIND_CATEGORY = new KeyMapping.Category(HelperFunctions.id("build_mode"))

    static final LinkedHashMap<String, Pair<Integer, KeyMapping.Category>> KEYBINDS = [
        "next_startpos": new Pair<>(GLFW.GLFW_KEY_E, PLAY_MODE_KEYBIND_CATEGORY),
        "prev_startpos": new Pair<>(GLFW.GLFW_KEY_Q, PLAY_MODE_KEYBIND_CATEGORY),

        "add_practice_mode_checkpoint": new Pair<>(GLFW.GLFW_KEY_Z, PLAY_MODE_KEYBIND_CATEGORY),
        "remove_practice_mode_checkpoint": new Pair<>(GLFW.GLFW_KEY_X, PLAY_MODE_KEYBIND_CATEGORY),

        "preview_song_in_editor": new Pair<>(GLFW.GLFW_KEY_P, BUILD_MODE_KEYBIND_CATEGORY),
        "show_bpm_markers": new Pair<>(GLFW.GLFW_KEY_Y, KeyMapping.Category.DEBUG)
    ]
    static final LinkedHashMap<String, KeyMapping> INSTANCED_KEYBINDS = []

    @Override
    void onLoad() {
        EngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        EngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onRegisterKeyMappingsEvent(RegisterKeyMappingsEvent it) {
        it.registerCategory(PLAY_AND_BUILD_MODE_KEYBIND_CATEGORY)
        it.registerCategory(PLAY_MODE_KEYBIND_CATEGORY)
        it.registerCategory(BUILD_MODE_KEYBIND_CATEGORY)

        KEYBINDS.keySet().forEach {String name ->
            def id = "key.${HelperFunctions.BUNDLE_ID}.${name}"

//            def category = KeybindHandler.getCategoryOfKey(id)
//            if (category == null) return

            def mapping = new KeyMapping(
                id,
                InputConstants.Type.KEYSYM,
                KEYBINDS.get(name).getA(),
//                category // TODO: see keybind handler
                KEYBINDS.get(name).getB()
            )
            it.register(mapping)
            INSTANCED_KEYBINDS.put(name, mapping)
        }
    }
}
