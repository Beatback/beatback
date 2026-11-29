package common.beatback.levels

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import common.beatback.levels.gui.LevelSelectionScreen
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.LevelRating
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.LevelIconTexture
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import net.minecraft.client.Minecraft
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.Tag
import org.jspecify.annotations.Nullable
import oshi.util.tuples.Pair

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
    final static def PROGRESS_JSON_PATH = FileIO.gameDir().resolve("level_progress.json")

    @Override
    void onLoad() {
        EngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        EngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onFMLClientSetupEvent(FMLClientSetupEvent it) {
        organizeFiles()
    }

    static void organizeFiles() {
        createDefaultSubdirs()
        createDefaultFiles()
        regenerateCaches()
    }
    static void regenerateCaches() {
        cleanCaches()
        generateCaches()
    }

    static void createDefaultSubdirs() {
        DEFAULT_SUBDIRS.keySet().forEach {
            def path = FileIO.gameDir().resolve(it)
            if (!FileIO.exists(path)) FileIO.mkdirs(path)

            DEFAULT_SUBDIRS[it] = path
        }
    }
    static void createDefaultFiles() {
        if (!FileIO.exists(PROGRESS_JSON_PATH)) FileIO.writeText(PROGRESS_JSON_PATH, "{}")
    }
    static void cleanCaches() {
        FileIO.list(DEFAULT_SUBDIRS["cache"]).forEach {
            if (LevelSelectionScreen.retrievedOnlineLevelEntries.keySet().contains(it.fileName.toString().split("\\.")[0])) return

            if (FileIO.isDirectory(it)) FileIO.deleteDirectory(it)
            else FileIO.delete(it)
        }

        LevelLoader.levelIds = []
        LevelLoader.levelIdToInfo = []
        LevelLoader.levelIdToTrackInfo = []
    }
    static void generateCaches() {
        FileIO.list(DEFAULT_SUBDIRS["levels"]).forEach {
            generateCacheForLevel(it)
        }
        generateRatings()
    }
    static void generateCacheForLevel(Path levelPath) {
        def fileName = levelPath.fileName.toString()

        if (
            FileIO.isDirectory(levelPath) ||
            !fileName.endsWith(".${MAP_EXT}")
        ) return

        def levelId = fileName.split("\\.")[0]
        if (!LevelLoader.levelIds.contains(levelId)) LevelLoader.levelIds.push(levelId)

        def levelAndTrackInfo = getLevelAndTrackInfoFromBBMap(levelPath, levelId)
        LevelLoader.levelIdToInfo[levelId] = levelAndTrackInfo.getA()
        LevelLoader.levelIdToTrackInfo[levelId] = levelAndTrackInfo.getB()
    }
    static void generateRatings() {
        new Thread({
            LevelLoader.levelRatings = []
            def rawRatings = JsonParser.parseString(GithubAuth.getGithubRawFile("${GithubAuth.LEVELS_REPO}/refs/heads/main/ratings.json")).getAsJsonObject()

            rawRatings.keySet().forEach {
                def ratingArr = rawRatings.get(it).getAsJsonArray()
                def rating = new LevelRating(
                    LevelRating.LevelDifficulty.values()[ratingArr.get(0).getAsInt() + 1],
                    ratingArr.get(1).getAsBoolean()
                )

                LevelLoader.levelRatings.put(it, rating)
            }
        }).start()
    }

    static Pair<LevelInfo, TrackInfo> getLevelAndTrackInfoFromBBMap(Path map, String cacheName, @Nullable Boolean loadTexture) {
        if (loadTexture == null) loadTexture = true

        LevelInfo levelInfo = null
        TrackInfo trackInfo = null

        def coverPath = DEFAULT_SUBDIRS["cache"].resolve("${cacheName}.png")
        def foundSong = false

        FileIO.listZip(map).forEach {f ->
            def fName = f.split("/")[0]
            if (!CACHED_FILES.contains(fName)) return

            def fExtension = fName.split("\\.", 2)[1]
            def cachedPath = DEFAULT_SUBDIRS["cache"].resolve("${cacheName}.${fExtension}")
            if (FileIO.exists(cachedPath)) FileIO.delete(cachedPath)
            FileIO.saveZipEntry(map, f, cachedPath)

            if (SONG_EXTS.contains(fExtension)) {
                foundSong = true
                if (FileIO.exists(coverPath)) FileIO.delete(coverPath)

                def info = extractCoverAndTrackInfo(coverPath, cachedPath, fExtension)
                trackInfo = info

                if (loadTexture) {
                    loadTrackCoverAsTexture(cacheName)
                }
            }
            else if (fExtension == "json") {
                JsonObject json = JsonParser.parseString(FileIO.readText(cachedPath)).getAsJsonObject()
                levelInfo = LevelInfo.fromJSON(json)
            }
        }
        if (!foundSong) {
            trackInfo = TrackInfo.DEFAULT

            FileIO.copy(DEFAULT_COVER_PATH, coverPath)
            if (loadTexture) loadTrackCoverAsTexture(cacheName)
        }
        return new Pair<LevelInfo, TrackInfo>(levelInfo, trackInfo)
    }
    static Pair<LevelInfo, TrackInfo> getLevelAndTrackInfoFromBBMap(Path map, String cacheName) {
        return getLevelAndTrackInfoFromBBMap(map, cacheName, null)
    }

    static TrackInfo extractCoverAndTrackInfo(Path coverPath, Path songPath, String ext) {
        TrackInfo info = extractTrackInfo(songPath)
        byte[] cover = extractTrackCover(songPath)

        saveTrackCoverAsPNG(coverPath, cover)

        return info
    }
    static TrackInfo extractTrackInfo(@Nullable Path trackFile) {
        if (
            trackFile == null ||
            !trackFile.fileName.toString().contains(".")
        ) return TrackInfo.DEFAULT

        Tag tag = AudioFileIO.read(trackFile.toFile()).tag
        if (tag == null) return TrackInfo.DEFAULT

        return new TrackInfo(
            tag.hasField(FieldKey.TITLE) ? tag.getFirst(FieldKey.TITLE) : "???",
            tag.hasField(FieldKey.ARTIST) ? tag.getFirst(FieldKey.ARTIST) : "???",
            trackFile.fileName.toString().split("\\.", 2)[1]
        )
    }
    static byte[] extractTrackCover(@Nullable Path trackFile) {
        if (trackFile == null) return null

        Tag tag = AudioFileIO.read(trackFile.toFile()).tag
        if (tag == null) return null

        return tag.hasField(FieldKey.COVER_ART) ? tag.getFirstArtwork().getBinaryData() : null
    }
    static void saveTrackCoverAsPNG(Path coverPath, @Nullable byte[] cover) {
        // Convert to png
        def pngCover = new ByteArrayOutputStream()
        ImageIO.write(
            ImageIO.read(new ByteArrayInputStream(cover ?: FileIO.readBytes(DEFAULT_COVER_PATH))),
            "png",
            pngCover
        )
        if (FileIO.exists(coverPath)) FileIO.delete(coverPath)
        FileIO.writeBytes(
            coverPath,
            pngCover.toByteArray()
        )
    }
    static void loadTrackCoverAsTexture(String cacheName) {
        def mc = Minecraft.getInstance()
        if (mc == null) return

        def icon = new LevelIconTexture(cacheName)
        mc.execute {
            mc.textureManager.registerAndLoad(icon.resourceId(), icon)
        }
    }
}
