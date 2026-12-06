package common.beatback.levels.gui

import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen
import net.minecraft.client.gui.screens.TitleScreen
import net.neoforged.neoforge.client.event.ScreenEvent

class OnboardingScreenSkipper implements BundleEntrypoint {
    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (it.screen instanceof AccessibilityOnboardingScreen) {
                it.setNewScreen(new TitleScreen())
                Minecraft.getInstance().options.onboardingAccessibilityFinished()
            }
        })
    }
    @Override
    void onUnload() {}
}
