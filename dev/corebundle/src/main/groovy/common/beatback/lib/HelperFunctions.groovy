package common.beatback.lib

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import common.beatback.levels.FileOrganizer
import common.beatback.levels.GithubAuth
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.util.common.FileIO
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.server.IntegratedServer
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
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

import java.net.http.HttpClient
import java.nio.file.Path

class HelperFunctions {
    static final String BUNDLE_ID = "beatback"
    static final Integer CURRENT_PROTOCOL_VERSION = 1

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

    static ServerLevel getLevelDim(MinecraftServer server) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, id("level_dim")))
    }
    static void teleportToLevelDim(ServerPlayer player) {
        def levelDim = getLevelDim(player.level().server)
        player.teleport(new TeleportTransition(
            levelDim,
            new Vec3(0.5, findGroundAt(levelDim, 0, 0), 0), Vec3.ZERO,
            0, 0, TeleportTransition.DO_NOTHING
        ))
    }
    static Integer findGroundAt(ServerLevel level, Integer x, Integer z) {
        def ground = level.height + 1
        for (int y = level.height; y >= -64; y--) {
            def pos = new BlockPos(x, y, z)
            def state = level.getBlockState(pos)

            if (!state.getCollisionShape(level, pos).isEmpty()) break
            ground = y
        }
        return ground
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
    static ServerPlayer getSingleplayerServerPlayer() {
        return getSingleplayerServer().playerList.players[0]
    }

    static Path findSongInSubdir(Path subdir) {
        return findSongInSubdir(subdir, null)
    }
    static Path findSongInSubdir(Path subdir, @Nullable String fileName) {
        return FileIO.list(subdir).find({
            FileOrganizer.SONG_EXTS.collect({ ext -> (
                it.fileName.toString().split("\\.", 2)[1] == ext &&
                (fileName == null || it.fileName.toString().split("\\.")[0] == fileName)
            )}).contains(true)
        })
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
