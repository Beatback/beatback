package common.beatback.levels.gui

import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.neoforged.neoforge.client.event.ScreenEvent
import nl.requios.effortlessbuilding.screen.ModifiersScreen

class ScreenDisabler implements BundleEntrypoint {
    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (
                it.newScreen instanceof ModifiersScreen
            ) it.setCanceled(true)
        })
    }
    @Override
    void onUnload() {}
}
