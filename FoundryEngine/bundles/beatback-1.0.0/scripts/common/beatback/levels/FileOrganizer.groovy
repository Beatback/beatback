package common.beatback.levels

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.LevelIconTexture
import common.beatback.lib.audiofiles.ID3v2Extractor
import de.luckymcdev.foundryengine.FoundryEngineMod
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import org.jspecify.annotations.Nullable

import javax.imageio.ImageIO
import java.nio.file.Path

class FileOrganizer implements BundleEntrypoint {
    final static def MAP_EXT = "bbmap"
    final static HashMap<String, Path> DEFAULT_SUBDIRS = []
    static {
        DEFAULT_SUBDIRS.put("levels", null)
        DEFAULT_SUBDIRS.put("cache", null)
        DEFAULT_SUBDIRS.put("config/fancymenu/assets/selected_level", null)
    }
    final static def CACHED_FILES = [
        "info.json"
    ]
    final static def SONG_EXTS = [
        "mp3"
    ]
    static {
        SONG_EXTS.forEach {CACHED_FILES.push("song." + it)}
    }
    final static def DEFAULT_COVER_PATH = FileIO.gameDir().resolve("config/fancymenu/assets/default_cover.png")

    @Override
    void onLoad() {
        FoundryEngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        FoundryEngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onFMLClientSetupEvent(FMLClientSetupEvent it) {
        organizeFiles()
    }

    static void organizeFiles() {
        createDefaultSubdirs()
        regenerateCaches()
    }
    static void regenerateCaches() {
        cleanCaches()
        generateCaches()
    }

    static void createDefaultSubdirs() {
        DEFAULT_SUBDIRS.forEach {
            def path = FileIO.gameDir().resolve(it)
            if (!FileIO.exists(path)) FileIO.mkdirs(path)

            DEFAULT_SUBDIRS[it] = path
        }
    }
    static void cleanCaches() {
        FileIO.list((Path)DEFAULT_SUBDIRS["cache"]).forEach {
            if (FileIO.isDirectory(it)) FileIO.deleteDirectory(it)
            else FileIO.delete(it)
        }

        LevelLoader.levelIds = []
        LevelLoader.levelIdToInfo = []
        LevelLoader.levelIdToTrackInfo = []
    }
    static void generateCaches() {
        Path levels = (Path)DEFAULT_SUBDIRS["levels"]
        Path cache = (Path)DEFAULT_SUBDIRS["cache"] // TODO: ??? (Method calls not allowed on [java.nio.file.Path])

        FileIO.list(levels).forEach {
            def fileName = it.fileName.toString()

            if (
                FileIO.isDirectory(it) ||
                !fileName.endsWith(".${MAP_EXT}")
            ) return

            def levelId = fileName.split("\\.")[0]
            LevelLoader.levelIds.push(levelId)

            FileIO.listZip(it).forEach {f ->
                def fName = f.split("/")[0]
                if (!CACHED_FILES.contains(fName)) return

                def fExtension = fName.split("\\.", 2)[1]
//                def cachedPath = cache.resolve("${levelId}.${fExtension}")
                def cachedPath = DEFAULT_SUBDIRS["cache"].resolve("${levelId}.${fExtension}")
                if (FileIO.exists(cachedPath)) FileIO.delete(cachedPath)
                FileIO.saveZipEntry(it, f, cachedPath)

                if (SONG_EXTS.contains(fExtension)) {
//                    def coverPath = cache.resolve("${levelId}.png")
                    def coverPath = DEFAULT_SUBDIRS["cache"].resolve("${levelId}.png")
                    if (FileIO.exists(coverPath)) FileIO.delete(coverPath)

                    def info = extractCoverAndTrackInfo(coverPath, cachedPath, fExtension)
                    LevelLoader.levelIdToTrackInfo[levelId] = info

                    def mc = Minecraft.getInstance()
                    if (mc == null) return

                    def icon = new LevelIconTexture(levelId)
                    mc.execute {
                        mc.textureManager.registerAndLoad(icon.resourceId(), icon)
                    }
                }
                else if (fExtension == "json") {
                    JsonObject json = JsonParser.parseString(FileIO.readText(cachedPath)).getAsJsonObject()
                    LevelLoader.levelIdToInfo[levelId] = new LevelInfo(
                        json.getAsJsonPrimitive("name").getAsString(),
                        json.getAsJsonPrimitive("author").getAsString(),
                        json.getAsJsonPrimitive("description").getAsString(),
                        json.getAsJsonPrimitive("protocol_version").getAsInt()
                    )
                }
            }
        }
    }

    static TrackInfo extractCoverAndTrackInfo(Path coverPath, Path songPath, String ext) {
        byte[] trackFile = FileIO.readBytes(songPath)

        TrackInfo info = extractTrackInfo(trackFile, ext)
        byte[] cover = extractTrackCover(trackFile, ext)

        saveTrackCoverAsPNG(coverPath, cover)

        return info
    }
    static TrackInfo extractTrackInfo(@Nullable byte[] trackFile, @Nullable String ext) {
        if (trackFile == null) ext = null
        switch (ext) {
            case "mp3":
                return ID3v2Extractor.extractTrackInfo(trackFile)
            default:
                return new TrackInfo("???", "???", "")
        }
    }
    static byte[] extractTrackCover(@Nullable byte[] trackFile, @Nullable String ext) {
        if (trackFile == null) ext = null
        switch (ext) {
            case "mp3":
                return ID3v2Extractor.extractFrontCover(trackFile)
                break
        }
        return null
    }
    static void saveTrackCoverAsPNG(Path coverPath, byte[] cover) {
        // Convert to png
        def pngCover = new ByteArrayOutputStream()
        ImageIO.write(
            ImageIO.read(new ByteArrayInputStream(cover ?: FileIO.readBytes(DEFAULT_COVER_PATH))),
            "png",
            pngCover
        )
        if (FileIO.exists(coverPath)) FileIO.delete(coverPath)
        FileIO.writeBytes( // TODO: fix ai slop code to write pngs properly and fix adding image
            coverPath,
            pngCover.toByteArray()
        )
    }
}
