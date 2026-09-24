package common.beatback.levels

import common.beatback.lib.ID3v2CoverExtractor
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO

import java.nio.file.Path

class FileOrganizer implements BundleEntrypoint {
    final static def MAP_EXT = "bbmap"
    final static def DEFAULT_SUBDIRS = [
        "levels": null,
        "cache": null
    ]
    final static def CACHED_FILES = [
        "info.json"
    ]
    final static def SONG_EXTS = [
        "mp3"
    ]
    static {
        SONG_EXTS.forEach {CACHED_FILES.push("song." + it)}
    }

    @Override
    void onLoad() {
        organizeFiles()
    }
    @Override
    void onUnload() {}

    static void organizeFiles() {
        createDefaultSubdirs()
        generateCaches()
    }
    static void createDefaultSubdirs() {
        DEFAULT_SUBDIRS.forEach {
            def path = FileIO.gameDir().resolve(it)
            if (!FileIO.exists(path)) FileIO.mkdirs(path)

            DEFAULT_SUBDIRS[it] = path
        }
    }
    static void generateCaches() {
        Path levels = (Path)DEFAULT_SUBDIRS["levels"]
        Path cache = (Path)DEFAULT_SUBDIRS["cache"]

        FileIO.list(levels).forEach {
            def fileName = it.getFileName().toString()

            if (
                FileIO.isDirectory(it) ||
                !fileName.endsWith(".${MAP_EXT}")
            ) return

            def levelName = fileName.split("\\.")[0]
            FileIO.listZip(it).forEach {f ->
                def pathParts = f.split("/")
                if (pathParts.length < 2) return

                def fName = pathParts[1]
                if (!CACHED_FILES.contains(fName)) return

                def fExtension = fName.split("\\.", 2)[1]
//                def cachedPath = cache.resolve("${levelName}.${fExtension}")
                def cachedPath = FileIO.gameDir().resolve("cache/${levelName}.${fExtension}") // TODO: temp implementation! uncomment above once this gets fixed in FE
                if (FileIO.exists(cachedPath)) FileIO.delete(cachedPath)
                FileIO.saveZipEntry(it, f, cachedPath)

                if (SONG_EXTS.contains(fExtension)) {
//                    def coverPath = cache.resolve("${levelName}.png")
                    def coverPath = FileIO.gameDir().resolve("cache/${levelName}.png")
                    if (FileIO.exists(coverPath)) FileIO.delete(coverPath)

                    extractCover(coverPath, cachedPath, fExtension)
                }
            }
        }
    }

    static void extractCover(Path coverPath, Path songPath, String ext) {
        byte[] cover
        switch (ext) {
            case "mp3":
                cover = ID3v2CoverExtractor.extractFrontCover(FileIO.readBytes(songPath))
                break
            default:
                return
        }

        FileIO.writeBytes(
            coverPath,
            cover
        )
    }
}
