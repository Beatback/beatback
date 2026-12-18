package common.beatback.lib

import common.beatback.levels.LevelCreator
import common.beatback.levels.LevelLoader
import common.beatback.levels.gui.LevelEditingScreen
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.irisshaders.iris.Iris
import net.irisshaders.iris.api.v0.IrisApi
import net.minecraft.client.Minecraft
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.repository.FolderRepositorySource
import net.minecraft.server.packs.repository.PackSource
import net.minecraft.server.packs.repository.RepositorySource
import net.minecraft.server.packs.resources.ReloadInstance
import net.minecraft.server.packs.resources.ReloadableResourceManager
import net.minecraft.util.Unit
import net.minecraft.util.Util
import net.minecraft.world.level.storage.LevelStorageSource
import net.minecraft.world.level.validation.DirectoryValidator
import org.jspecify.annotations.Nullable

import java.nio.file.Path
import java.util.concurrent.CompletableFuture

class ResourcePackLoader implements BundleEntrypoint {
    static ReloadInstance reload
    static Runnable onReload = null

    @Override
    void onLoad() {
        ClientEvents.loggedIn {
            if (!BeatbackData.INSTANCE.buildMode || LevelCreator.buildModeIndicator) return

            LevelEditingScreen.readLevelData()
            def packPath = LevelEditingScreen.savePath.resolve("resourcepack")

            loadResourcePackFromPath(packPath)
        }
        ClientEvents.loggedOut {
            if (!BeatbackData.INSTANCE.buildMode || LevelCreator.buildModeIndicator || LevelLoader.currentlyOpenedInstance != null) return
            unloadResourcePacks()
        }

        ClientEvents.tick {
            if (reload == null || !reload.isDone()) return
            reload = null

            def mc = Minecraft.getInstance()
            mc.execute {
                if (onReload != null) onReload.run()
                onReload = null

                mc.levelRenderer.allChanged()
            }
        }
    }
    @Override
    void onUnload() {}

    static void loadResourcePackFromPath(Path path, @Nullable Runnable onReload) {
        if (!FileIO.exists(path) || LevelLoader.restartingLevel) {
            if (onReload != null) onReload.run()
            return
        }
        this.onReload = onReload

        def mc = Minecraft.getInstance()
        mc.resourcePackRepository.addPackFinder(new FolderRepositorySource(
            path.getParent(),
            PackType.CLIENT_RESOURCES,
            PackSource.WORLD,
            mc.levelSource.getWorldDirValidator()
        ))
        mc.resourcePackRepository.reload()

        def packId = "file/" + path.iterator().toList().getLast().toString()
        if (!mc.resourcePackRepository.availableIds.contains(packId)) {
            if (onReload != null) onReload.run()
            return
        }
        mc.resourcePackRepository.addPack(packId)
        reloadResourcePacks()

        // TEST
//        println("!!!")
//        println(mc.resourcePackRepository.selectedIds)
    }
    static void loadResourcePackFromPath(Path path) {
        loadResourcePackFromPath(path, null)
    }
    static void unloadResourcePacks() {
        def mc = Minecraft.getInstance()

        def packsToRemove = mc.resourcePackRepository.availablePacks.findAll({it.packSource == PackSource.WORLD})
        if (packsToRemove.isEmpty()) return
        packsToRemove.forEach {mc.resourcePackRepository.removePack(it.id)}

        Set<RepositorySource> sources = ReflectionHelper.getFieldValue(mc.resourcePackRepository, "sources")
        sources.removeIf {
            return (
                it instanceof FolderRepositorySource &&
                ((PackSource)ReflectionHelper.getFieldValue((FolderRepositorySource)it, "packSource")) == PackSource.WORLD
            )
        }

        reloadResourcePacks()
    }
    private static void reloadResourcePacks() { // Copied and modified from Minecraft.reloadResourcePacks
        def mc = Minecraft.getInstance()
        if (!(mc.resourceManager instanceof ReloadableResourceManager)) return

        mc.resourcePackRepository.reload()
        reload = ((ReloadableResourceManager)(mc.resourceManager))
            .createReload(
                Util.backgroundExecutor().forName("resourceLoad"),
                mc,
                ReflectionHelper.getFieldValue(mc, "RESOURCE_RELOAD_INITIAL_TASK"),
                mc.resourcePackRepository.openAllSelected()
            )
    }
}
