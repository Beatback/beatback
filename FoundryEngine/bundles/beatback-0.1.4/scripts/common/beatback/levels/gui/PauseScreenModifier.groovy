package common.beatback.levels.gui

import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.PauseScreen
import net.neoforged.neoforge.client.event.ScreenEvent

class PauseScreenModifier implements BundleEntrypoint {
    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (!(it.getNewScreen() instanceof PauseScreen) || Minecraft.getInstance().level == null || VariableHandler.variableExists("do_not_replace_pause")) return
            it.setCanceled(true)

            def player = HelperFunctions.getSingleplayerServerPlayer()
            def guiName = "pause_screen.${BeatbackData.INSTANCE.buildMode ? "build" : "play"}_mode"

            if (HelperFunctions.triggerGuiOpenLock) {
                HelperFunctions.openFmGui(null, guiName)
                return
            }
            HelperFunctions.openFmGui(player, guiName)
            HelperFunctions.openFmGui(null, guiName)
        })
    }
    @Override
    void onUnload() {}
}
