package common.beatback.lib

import com.lowdragmc.photon.client.fx.FXHelper
import common.beatback.levels.gui.LevelEditingScreen
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO

import java.nio.file.FileSystemException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.util.logging.Logger

class PhotonHelper implements BundleEntrypoint {
    @Override
    void onLoad() {
        ClientEvents.loggedIn {
            if (!BeatbackData.INSTANCE.buildMode) return

            LevelEditingScreen.readLevelData()
            def photonSavePath = LevelEditingScreen.savePath.resolve("photon")
            if (!FileIO.exists(photonSavePath)) {
                FileIO.mkdirs(photonSavePath)
                FileIO.mkdirs(photonSavePath.resolve("assets"))
                FileIO.mkdirs(photonSavePath.resolve("assets/photon"))
                FileIO.mkdirs(photonSavePath.resolve("assets/ldlib2"))
            }

            setPhotonDirectory(photonSavePath)
        }
    }
    @Override
    void onUnload() {}

    static void setPhotonDirectory(Path path) {
        def photonRoot = FileIO.gameDir().resolve("ldlib2")

        try {
            FileIO.delete(photonRoot)
        } catch (NoSuchFileException e) {
            Files.delete(photonRoot)
        }

        if (!FileIO.exists(path)) {
            FileIO.mkdirs(photonRoot)
            return
        }

        try {
            HelperFunctions.createSymlinkOrJunction(photonRoot, path)
            FXHelper.clearCache()
        } catch (FileSystemException e) {
            println("[Beatback/ERROR] Photon disabled due to an unexpected symlink bug:")
            e.printStackTrace()
        }
    }
}
