package common.beatback.lib

import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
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
            VariableHandler.setVariable(FM_ANIM_TICK_VARIABLE_NAME, String.valueOf(animTick))
            animTick++
        }
    }
    @Override
    void onUnload() {}
}
