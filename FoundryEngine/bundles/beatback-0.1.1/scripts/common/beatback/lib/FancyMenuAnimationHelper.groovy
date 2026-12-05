package common.beatback.lib

import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.keksuccino.spiffyhud.customization.SpiffyOverlayScreen
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.LevelLoadingScreen
import net.neoforged.neoforge.client.event.ScreenEvent

class FancyMenuAnimationHelper implements BundleEntrypoint {
    static final def FM_ANIM_TICK_VARIABLE_NAME = "animation_tick"
    def animTick = 0

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Closing.class, {
            if (it.screen instanceof LevelLoadingScreen) animTick = 0
        })
        ClientEvents.tick {
            def screen = Minecraft.getInstance().screen
            if (
                Minecraft.getInstance().player != null &&
                (
                    screen != null &&
                    screen.pauseScreen &&
                    !(screen instanceof SpiffyOverlayScreen)
                )
            ) return

            VariableHandler.setVariable(FM_ANIM_TICK_VARIABLE_NAME, String.valueOf(animTick))
            animTick++
        }
    }
    @Override
    void onUnload() {}
}
