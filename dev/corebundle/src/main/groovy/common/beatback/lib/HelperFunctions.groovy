package common.beatback.lib

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import common.beatback.levels.FileOrganizer
import common.beatback.levels.GithubAuth
import common.beatback.session.BeatbackData
import de.keksuccino.melody.resources.audio.openal.ALAudioClip
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.sound.client.Mp3AudioStream
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.server.IntegratedServer
import net.minecraft.client.sounds.AudioStream
import net.minecraft.client.sounds.FiniteAudioStream
import net.minecraft.client.sounds.JOrbisAudioStream
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.Item
import net.minecraft.world.level.LevelSettings
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.portal.TeleportTransition
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.level.storage.PrimaryLevelData
import net.minecraft.world.level.storage.WorldData
import net.minecraft.world.phys.Vec3
import org.jspecify.annotations.Nullable
import org.lwjgl.openal.AL11

import java.net.http.HttpClient
import java.nio.file.FileSystemException
import java.nio.file.Files
import java.nio.file.Path

class HelperFunctions {
    static final String BUNDLE_ID = "beatback"
    static final Integer CURRENT_PROTOCOL_VERSION = 201

    static final String ELLIPSIS = "..."

    static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient()
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create()
    static final Gson UNPRETTY_GSON = new GsonBuilder().create()
    static def triggerGuiOpenLock = false

    static Identifier id(String path) {
        return Common.id(BUNDLE_ID, path)
    }

    static double easeOutSine(double x) {
        return Math.sin((Math.PI / 2) * x)
    }
    static double easeOutCubic(double x) {
        return 1 - Math.pow(1 - x, 3)
    }

    static def ellipsisText(String text, Integer maxLength) {
        if (text.length() < maxLength) return text
        return text.substring(0, maxLength - ELLIPSIS.length()) + ELLIPSIS
    }

    static ServerLevel getLevelDim(MinecraftServer server) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, id("level_dim")))
    }
    static void teleportToLevelDim(ServerPlayer player) {
        def levelDim = getLevelDim(player.level().server)

        levelDim.setChunkForced(0, 0, true)
        player.teleport(new TeleportTransition(
            levelDim,
            new Vec3(0.5, getDimOriginGround(levelDim), 0), Vec3.ZERO,
            0, 0, TeleportTransition.DO_NOTHING
        ))
    }
    static void teleportToAndForceLoad(ServerPlayer player, Double x, Double y, Double z) {
        def blockPos = BlockPos.containing(
            x,
            y,
            z
        )
        def chunk = player.level().getChunkAt(blockPos)

        def level = player.level()
        if (!level.isLoaded(blockPos)) player.level().setChunkForced(chunk.pos.x(), chunk.pos.z(), true)
        player.teleportTo(x, y, z)
    }
    static Integer findGroundAt(ServerLevel level, Integer x, Integer z) {
        return findGroundAt(level, x, z, level.height)
    }
    static Integer findGroundAt(ServerLevel level, Integer x, Integer z, Integer maxHeight) {
        def ground = maxHeight
        for (int y = maxHeight - 1; y >= -64; y--) {
            def pos = new BlockPos(x, y, z)
            def state = level.getBlockState(pos)

            if (!state.getCollisionShape(level, pos).isEmpty()) break
            ground = y
        }
        return ground
    }
    static Integer findGroundFromBottomAt(ServerLevel level, Integer x, Integer z, Integer minHeight) {
        def ground = level.height
        for (int y = minHeight; y < level.height; y++) {
            def pos = new BlockPos(x, y, z)
            def state1 = level.getBlockState(pos)
            def state2 = level.getBlockState(pos.above())

            if (
                !state1.getCollisionShape(level, pos).isEmpty() ||
                !state2.getCollisionShape(level, pos).isEmpty()
            ) continue

            ground = y
            break
        }
        return ground
    }
    static Integer getDimOriginGround(ServerLevel dim) {
        return findGroundFromBottomAt(dim, 0, 0, 1)
    }
    static Integer getLevelDimOriginGround(MinecraftServer server) {
        return findGroundFromBottomAt(getLevelDim(server), 0, 0, 1)
    }
    static void setEnabledWorldCommands(MinecraftServer server, Boolean enabled) {
        def worldData = (WorldData) ReflectionHelper.getFieldValue(server, "worldData")
        if (!(worldData instanceof PrimaryLevelData)) return
        def primaryLevelData = (PrimaryLevelData)worldData

        ReflectionHelper.setFieldValue(
            ReflectionHelper.getDeclaredField(primaryLevelData.class, "settings"),
            primaryLevelData,
            new LevelSettings(
                worldData.levelSettings.levelName(),
                worldData.levelSettings.gameType(),
                worldData.levelSettings.difficultySettings(),
                enabled,
                worldData.levelSettings.dataConfiguration(),
                worldData.levelSettings.lifecycle()
            )
        )
    }

    static <T> T getRegistryValueByName(Registry<T> registry, String name) {
        return registry.getValue(id(name))
    }
    static Block getBlockByName(String name) {
        return getRegistryValueByName(BuiltInRegistries.BLOCK, name)
    }
    static BlockEntityType getBlockEntityTypeByName(String name) {
        return getRegistryValueByName(BuiltInRegistries.BLOCK_ENTITY_TYPE, name)
    }
    static Item getItemByName(String name) {
        return getRegistryValueByName(BuiltInRegistries.ITEM, name)
    }

    static IntegratedServer getSingleplayerServer() {
        return Minecraft.getInstance().singleplayerServer
    }
    static Path getCurrentWorldDirectory() {
        return getSingleplayerServer().getWorldPath(LevelResource.ROOT)
    }
    static String getCurrentWorldId() {
        def worldPath = getCurrentWorldDirectory()
        return worldPath.iterator().toList()[worldPath.iterator().size() - 2].toString()
    }
    static ServerPlayer getSingleplayerServerPlayer() {
        return getSingleplayerServer().playerList.players[0]
    }
    static String getPackVersion() {
        return Common.getBundleManager().getBundle(BUNDLE_ID).info().versionInfo().toString()
    }

//    static String formattedCharSeqToString(FormattedCharSequence seq) {
//        def builder = new StringBuilder()
//        seq.accept {index, style, codepoint ->
//            builder.appendCodePoint(codepoint)
//            return true
//        }
//        return builder.toString()
//    }

    static void createSymlinkOrJunction(Path link, Path target) {
        try {
            Files.createSymbolicLink(link, target)
        } catch (FileSystemException e) { // Bill Gates can go suck a dick
            String[] cmd = [
                "cmd.exe",
                "/c",
                "mklink",
                "/J",
                link.toString(),
                target.toString()
            ]
            Runtime.getRuntime().exec(cmd).waitFor()
        }
    }

    static Path findSongInSubdir(Path subdir) {
        return findSongInSubdir(subdir, null)
    }
    static Path findSongInSubdir(Path subdir, @Nullable String fileName) {
        return FileIO.list(subdir).find({
            FileOrganizer.SONG_EXTS.collect({ ext -> (
                it.fileName.toString().contains(".") &&
                it.fileName.toString().split("\\.", 2)[1] == ext &&
                (fileName == null || it.fileName.toString().split("\\.")[0] == fileName)
            )}).contains(true)
        })
    }
    static FiniteAudioStream getAudioFileStream(Path songPath) {
        FiniteAudioStream stream
        def ext = songPath.fileName.toString().contains(".") ? songPath.fileName.toString().split("\\.", 2).iterator().toList().getLast() : null

        switch (ext) {
            case "mp3":
                stream = new Mp3AudioStream(
                    new ByteArrayInputStream(FileIO.readBytes(songPath))
                )
                break
            case "ogg":
                stream = new JOrbisAudioStream(
                    new ByteArrayInputStream(FileIO.readBytes(songPath))
                )
                break
            default:
                return null
        }
        return stream
    }
    static void playSongWithOffset(ALAudioClip song, Integer offsetInTicks) {
        Float secondsOffset = offsetInTicks / 20 // TODO: account for TPS?? does this even need it

        int source = ReflectionHelper.getFieldValue(song, "source")
        int buffer = AL11.alGetSourcei(source, AL11.AL_BUFFER)
        def duration = getBufferDuration(buffer)

        if (duration < secondsOffset) {
            song.stop()
            return
        }
        else AL11.alSourcef(source, AL11.AL_SEC_OFFSET, secondsOffset)

        song.setVolume(Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC))
        song.play()
    }
    static Double getBufferDuration(int buffer) {
        return (AL11.alGetBufferi(buffer, AL11.AL_SIZE) * 8) / (AL11.alGetBufferi(buffer, AL11.AL_CHANNELS) * AL11.alGetBufferi(buffer, AL11.AL_BITS)) / AL11.alGetBufferi(buffer, AL11.AL_FREQUENCY)
    }

    static String getSelfLevelAuthor() {
        return GithubAuth.githubName ?: Minecraft.getInstance().user.name
    }

    static void openFmGui(ServerPlayer player, String gui) {
        // Weird ass bug but idk if there's a better way of avoiding the gui opening twice
        if (triggerGuiOpenLock) {
            triggerGuiOpenLock = false
            return
        }
        triggerGuiOpenLock = true

        if (player == null) return
        player.level().server.commands.performPrefixedCommand(
            player.createCommandSourceStack(),
            "openguiscreen ${gui}"
        )
    }
}
