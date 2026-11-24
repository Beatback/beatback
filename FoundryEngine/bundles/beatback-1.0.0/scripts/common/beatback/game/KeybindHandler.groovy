package common.beatback.game

import com.mojang.blaze3d.platform.InputConstants
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.settings.KeyModifier

class KeybindHandler implements BundleEntrypoint {
    final static def BLACKLISTED_KEYBINDS = [
        "key.swapOffhand",
        "key.drop"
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
            def toRemove = BLACKLISTED_KEYBINDS.contains(it.name)
            if (!toRemove) return true

            it.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.UNKNOWN)
            it.setKey(InputConstants.UNKNOWN)
            return false
        }
    }
}
