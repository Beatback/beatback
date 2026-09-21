package common.beatback.levels

import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO

class SubdirectoryCreator implements BundleEntrypoint {
    final def DEFAULT_SUBDIRS = [
        "levels": null,
        "cache": null
    ]

    @Override
    void onLoad() {
        DEFAULT_SUBDIRS.forEach {
            def path = FileIO.gameDir().resolve(it)
            if (!FileIO.exists(path)) FileIO.mkdirs(path)

            DEFAULT_SUBDIRS[it] = path
        }
    }
    @Override
    void onUnload() {}
}
