package common.beatback.lib

import common.beatback.levels.LevelCreator
import common.beatback.levels.gui.LevelEditingScreen
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.irisshaders.iris.Iris
import net.irisshaders.iris.api.v0.IrisApi
import net.irisshaders.iris.gui.screen.ShaderPackScreen

import java.nio.file.Path

class ShaderLoader implements BundleEntrypoint {
    @Override
    void onLoad() {
        ClientEvents.loggedIn {
            if (!BeatbackData.INSTANCE.buildMode || LevelCreator.buildModeIndicator) return

            LevelEditingScreen.readLevelData()
            def shaderPath = LevelEditingScreen.savePath.resolve("shaders")

            loadShaderFromPath(shaderPath)
        }
    }
    @Override
    void onUnload() {}

    static void loadShaderFromPath(Path path) {
        if (!FileIO.exists(path)) {
            IrisApi.getInstance().config.setShadersEnabledAndApply(false)
            return
        }

        ReflectionHelper.setStaticFieldValue(Iris.class, "shaderpacksDirectory", path.getParent())
        Iris.irisConfig.setShaderPackName(path.iterator().toList().getLast().toString())
        Iris.queueDefaultShaderPackOptionValues()
        IrisApi.getInstance().config.setShadersEnabledAndApply(true)
    }
}
