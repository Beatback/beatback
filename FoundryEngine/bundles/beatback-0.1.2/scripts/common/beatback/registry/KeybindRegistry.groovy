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

class KeybindRegistry implements BundleEntrypoint {
    static final PLAY_AND_BUILD_MODE_KEYBIND_CATEGORY = new KeyMapping.Category(HelperFunctions.id("play_and_build_mode"))
    static final PLAY_MODE_KEYBIND_CATEGORY = new KeyMapping.Category(HelperFunctions.id("play_mode"))
    static final BUILD_MODE_KEYBIND_CATEGORY = new KeyMapping.Category(HelperFunctions.id("build_mode"))

    static final LinkedHashMap<String, Integer> KEYBINDS = [
        "next_startpos": GLFW.GLFW_KEY_E,
        "prev_startpos": GLFW.GLFW_KEY_Q,

        "add_practice_mode_checkpoint": GLFW.GLFW_KEY_Z,
        "remove_practice_mode_checkpoint": GLFW.GLFW_KEY_X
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
            def category = KeybindHandler.getCategoryOfKey(id)

            if (category == null) return
            def mapping = new KeyMapping(
                id,
                InputConstants.Type.KEYSYM,
                KEYBINDS.get(name),
//                category // TODO: see keybind handler
                KeyMapping.Category.GAMEPLAY
            )
            it.register(mapping)
            INSTANCED_KEYBINDS.put(name, mapping)
        }
    }
}
