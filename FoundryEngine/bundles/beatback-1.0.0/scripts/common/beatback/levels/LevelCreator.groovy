package common.beatback.levels

import com.google.gson.GsonBuilder
import common.beatback.levels.info.LevelInfo
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.event.PlayerEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.GameType
import net.minecraft.world.level.LevelSettings
import net.minecraft.world.level.WorldDataConfiguration
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.FlatLevelSource
import net.minecraft.world.level.levelgen.WorldDimensions
import net.minecraft.world.level.levelgen.WorldOptions
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings
import net.minecraft.world.level.levelgen.presets.WorldPresets
import net.minecraft.world.level.storage.LevelResource

class LevelCreator implements BundleEntrypoint {
    static final def FM_NEW_LEVEL_CREATE_VARIABLE_NAME = "create_new_level"
    static final def FM_NEW_LEVEL_NAME_VARIABLE_NAME = "new_level_name"
    static final def FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME = "new_level_description"

    static def buildModeIndicator = false

    static String currentName
    static String currentDescription

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (!VariableHandler.variableExists(FM_NEW_LEVEL_CREATE_VARIABLE_NAME)) return
            VariableHandler.removeVariable(FM_NEW_LEVEL_CREATE_VARIABLE_NAME)

            currentName = VariableHandler.getVariable(FM_NEW_LEVEL_NAME_VARIABLE_NAME).getValue()
            currentDescription = VariableHandler.getVariable(FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME).getValue()

            createLevel(currentName)
        }
        PlayerEvents.loggedIn {
            if (!buildModeIndicator || !(it.entity instanceof ServerPlayer)) return

            buildModeIndicator = false
            BeatbackData.INSTANCE.buildMode = true

            def player = (ServerPlayer)it.entity
            HelperFunctions.teleportToLevelDim(player)

            def savePath = Minecraft.getInstance().singleplayerServer.getWorldPath(LevelResource.ROOT)
            for (def i in FileIO.list(FileOrganizer.DEFAULT_SUBDIRS["cache"])) {
                def fName = i.fileName.toString()
                def fExt = fName.split("\\.", 2)[1]

                if (
                    !fName.startsWith(SongSelector.NEW_LEVEL_SONG_FILENAME) ||
                    !fName.contains(".") ||
                    !FileOrganizer.SONG_EXTS.contains(fExt)
                ) continue

                FileIO.copy(i, savePath.resolve("song.${fExt}"))
                FileIO.delete(i)
                break
            }

            def gson = new GsonBuilder().setPrettyPrinting().create()
            FileIO.writeText(savePath.resolve("info.json"), gson.toJson(new LevelInfo(
                currentName,
                currentDescription,
                "", // TODO
                HelperFunctions.CURRENT_PROTOCOL_VERSION
            )))
            currentName = null
            currentDescription = null
        }
    }
    @Override
    void onUnload() {}

    static void createLevel(String name) {
        def worldId = "${name}_${UUID.randomUUID().toString()}"
        def mc = Minecraft.getInstance()
        mc.createWorldOpenFlows()
            .createFreshLevel(
                worldId,
                new LevelSettings(
                    name,
                    GameType.CREATIVE,
                    LevelSettings.DifficultySettings.DEFAULT,
                    true,
                    WorldDataConfiguration.DEFAULT
                ),
                new WorldOptions(
                    new Random().nextLong(),
                    false,
                    false
                ),
                {
                    def worlddims = WorldPresets.createNormalWorldDimensions(it)
                    worlddims = worlddims.replaceOverworldGenerator(it, new FlatLevelSource(
                        new FlatLevelGeneratorSettings(Optional.empty(), it.lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.THE_VOID), [])
                    ))

                    def dims = new HashMap(worlddims.dimensions())
                    dims.remove(LevelStem.NETHER)
                    dims.remove(LevelStem.END)

                    return new WorldDimensions(dims)
                },
                mc.screen
            )

        buildModeIndicator = true
    }
}
