package common.beatback.levels.gui

import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.PauseScreen
import net.neoforged.neoforge.client.event.ScreenEvent

class PauseScreenModifier implements BundleEntrypoint { // TODO: settings buttons in these
    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (!(it.getNewScreen() instanceof PauseScreen) || Minecraft.getInstance().level == null) return
            it.setCanceled(true)

            def player = HelperFunctions.getSingleplayerServerPlayer()
            def guiName = "pause_screen.${BeatbackData.INSTANCE.buildMode ? "build" : "play"}_mode"

            if (HelperFunctions.triggerGuiOpenLock) {
                HelperFunctions.openFmGui(null, guiName)
                return
            }
            HelperFunctions.openFmGui(player, guiName)
            HelperFunctions.openFmGui(null, guiName) // TODO: test
        })
    }
    @Override
    void onUnload() {}
}
