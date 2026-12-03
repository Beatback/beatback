package common.beatback.lib

import com.mojang.blaze3d.platform.NativeImage
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.Screenshot
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.util.Util

import java.nio.file.Path

class WorldIconHelper implements BundleEntrypoint {
    static final def TAKE_SCREENSHOT_DELAY = 5000

    @Override
    void onLoad() {
        ClientEvents.loggedIn {
            if (!BeatbackData.INSTANCE.buildMode) return

            def mc = Minecraft.getInstance()
            new Timer().schedule(
            {
                    mc.execute {
                        if (mc.screen == null) updateWorldIcon() // TODO: reschedule is screen is opened?
                    }
                },
                TAKE_SCREENSHOT_DELAY
            )
        }
    }
    @Override
    void onUnload() {}

    static void updateWorldIcon() {
        def server = HelperFunctions.getSingleplayerServer()
        def iconFile = server.getWorldScreenshotFile().get()

        if (FileIO.exists(iconFile)) FileIO.delete(iconFile)
        takeAutoScreenshot(iconFile)
    }
    static private void takeAutoScreenshot(Path screenshotFile) { // Copied and modified from GameRenderer.takeAutoScreenshot
        Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget(), (screenshot) -> Util.ioPool().execute(() -> {
            Integer width = screenshot.getWidth()
            Integer height = screenshot.getHeight()
            Integer x = 0
            Integer y = 0
            if (width > height) {
                x = (Integer)((width - height) / 2)
                width = height
            } else {
                y = (Integer)((height - width) / 2)
                height = width
            }

            NativeImage scaled = new NativeImage(64, 64, false)

            try {
                screenshot.resizeSubRectTo(x, y, width, height, scaled)
                scaled.writeToFile(screenshotFile)
            } catch (Throwable var15) {
                try {
                    scaled.close()
                } catch (Throwable x2) {
                    var15.addSuppressed(x2)
                }

                throw var15
            }

            scaled.close()
            screenshot.close()
        }))
    }
}
