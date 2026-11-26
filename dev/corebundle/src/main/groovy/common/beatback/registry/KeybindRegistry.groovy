package common.beatback.registry

import com.mojang.blaze3d.platform.InputConstants
import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.KeyMapping
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import org.lwjgl.glfw.GLFW

class KeybindRegistry implements BundleEntrypoint {
    static final LinkedHashMap<String, Integer> KEYBINDS = [
        "next_startpos": GLFW.GLFW_KEY_E,
        "prev_startpos": GLFW.GLFW_KEY_Q,

        "add_checkpoint": GLFW.GLFW_KEY_Z,
        "remove_checkpoint": GLFW.GLFW_KEY_X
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
        KEYBINDS.keySet().forEach {String name ->
            def mapping = new KeyMapping(
            "key.${HelperFunctions.BUNDLE_ID}.${name}",
                InputConstants.Type.KEYSYM,
                KEYBINDS.get(name),
                KeyMapping.Category.GAMEPLAY
            )
            it.register(mapping)
            INSTANCED_KEYBINDS.put(name, mapping)
        }
    }
}
