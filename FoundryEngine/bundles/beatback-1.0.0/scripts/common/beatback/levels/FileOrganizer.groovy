package common.beatback.levels

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.LevelIconTexture
import common.beatback.lib.audiofiles.ID3v2Extractor
import de.luckymcdev.foundryengine.FoundryEngineMod
import de.luckymcdev.foundryengine.client.sound.Mp3AudioStream
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import de.luckymcdev.foundryengine.common.util.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.server.commands.PlaySoundCommand
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

import javax.imageio.ImageIO
import java.nio.file.Path

class FileOrganizer implements BundleEntrypoint {
    final static def MAP_EXT = "bbmap"
    final static def DEFAULT_SUBDIRS = [
        "levels": null,
        "cache": null,
        "config/fancymenu/assets/selected_level": null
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

            def levelId = fileName.split("\\.")[0]
            LevelLoader.levelIds.push(levelId)

            FileIO.listZip(it).forEach {f ->
                def fName = f.split("/")[0]
                if (!CACHED_FILES.contains(fName)) return

                def fExtension = fName.split("\\.", 2)[1]
//                def cachedPath = cache.resolve("${levelId}.${fExtension}")
                def cachedPath = FileIO.gameDir().resolve("cache/${levelId}.${fExtension}") // TODO: temp implementation! uncomment above once this gets fixed in FE
                if (FileIO.exists(cachedPath)) FileIO.delete(cachedPath)
                FileIO.saveZipEntry(it, f, cachedPath)

                if (SONG_EXTS.contains(fExtension)) {
//                    def coverPath = cache.resolve("${levelId}.png")
                    def coverPath = FileIO.gameDir().resolve("cache/${levelId}.png")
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
        byte[] cover
        TrackInfo info

        byte[] trackFile = FileIO.readBytes(songPath)
        switch (ext) {
            case "mp3":
                cover = ID3v2Extractor.extractFrontCover(trackFile)
                info = ID3v2Extractor.extractTrackInfo(trackFile)
                break
            default:
                return new TrackInfo("???", "???", "")
        }

        // Convert to png
        // TODO: Lucky if you see this please suggest a better implementation for converting images cause rn this is cursed as fuck and also bypasses class filter
        Object pngCover = ReflectionHelper.classForName("java.io.ByteArrayOutputStream").newInstance()
        ImageIO.write(
            ImageIO.read(ReflectionHelper.classForName("java.io.ByteArrayInputStream").newInstance(cover)),
            "png",
            pngCover
        )

        FileIO.writeBytes( // TODO: fix ai slop code to write pngs properly and fix adding image
            coverPath,
            pngCover.toByteArray()
        )
        return info
    }
}
