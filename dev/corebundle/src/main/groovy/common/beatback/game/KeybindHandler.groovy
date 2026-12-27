package common.beatback.game

import com.mojang.blaze3d.platform.InputConstants
import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.settings.KeyModifier

class KeybindHandler implements BundleEntrypoint {
    final static def BLACKLISTED_KEYBINDS = [
        "key.swapOffhand",
        "key.drop",
        "key.advancements",
        "key.quickActions",
        "key.toggleSpectatorShaderEffects",
        "key.playerlist",
        "key.socialInteractions",
        "key.spectatorOutlines",
        "key.spectatorHotbar",
        "key.foundryengine.primary_waypoint",
        "key.foundryengine.remove_waypoint",
        "iris.keybind.shaderPackSelection",
        "iris.keybind.wireframe",
        "key.effortlessbuilding.open_modifiers_screen"
    ]
    final static LinkedHashMap<KeyMapping.Category, ArrayList<String>> ASSIGNED_KEYBIND_CATEGORIES = [
        (KeybindRegistry.PLAY_AND_BUILD_MODE_KEYBIND_CATEGORY): [
            "key.jump",
            "key.left",
            "key.right",
            "key.attack",
            "key.use",
            "key.hotbar.1",
            "key.hotbar.2",
            "key.hotbar.3",
            "key.hotbar.4",
            "key.hotbar.5",
            "key.hotbar.6",
            "key.hotbar.7",
            "key.hotbar.8",
            "key.hotbar.9"
        ],
        (KeybindRegistry.PLAY_MODE_KEYBIND_CATEGORY): [
            "key.${HelperFunctions.BUNDLE_ID}.next_startpos",
            "key.${HelperFunctions.BUNDLE_ID}.prev_startpos",
            "key.${HelperFunctions.BUNDLE_ID}.add_practice_mode_checkpoint",
            "key.${HelperFunctions.BUNDLE_ID}.remove_practice_mode_checkpoint"
        ],
        (KeybindRegistry.BUILD_MODE_KEYBIND_CATEGORY): [
            "key.sneak",
            "key.sprint",
            "key.back",
            "key.forward",
            "key.pickItem",
            "key.inventory",
            "key.loadToolbarActivator",
            "key.saveToolbarActivator"
        ]
    ]

    @Override
    void onLoad() {
        EngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        EngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onFMLClientSetupEvent(FMLClientSetupEvent it) {
        def mc = Minecraft.getInstance()

        mc.options.keyMappings = mc.options.keyMappings.findAll {
            println(it.name)
            def toRemove = BLACKLISTED_KEYBINDS.contains(it.name)
//                || getCategoryOfKey(it.name) == null
            if (!toRemove) return true

            it.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN)
            it.setKey(InputConstants.UNKNOWN)
            return false
        }
//        mc.options.keyMappings = mc.options.keyMappings.collect { // TODO: well this needs a mixin I think, fml
//            return new KeyMapping(
//                it.name,
//                it.keyConflictContext,
//                it.keyModifier,
//                it.key,
//                getCategoryOfKey(it.name) ?: KeyMapping.Category.MISC
//            )
//        }
    }

    static KeyMapping.Category getCategoryOfKey(String name) {
        def category = null
        ASSIGNED_KEYBIND_CATEGORIES.keySet().forEach {c ->
            ASSIGNED_KEYBIND_CATEGORIES[c].forEach {
                if (it == name) category = c
            }
        }
        return category
    }
}
