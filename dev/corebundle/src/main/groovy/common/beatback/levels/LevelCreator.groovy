package common.beatback.levels

import common.beatback.levels.gui.LevelCreationScreen
import common.beatback.levels.info.LevelInfo
import common.beatback.lib.HelperFunctions
import common.beatback.lib.ShaderLoader
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.event.common.PlayerEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import net.aminoglycoside.modernmarkings.AGSModernMarkingsMod
import net.aminoglycoside.modernmarkings.block.ModBlocks
import net.aminoglycoside.modernmarkings.block.custom.MarkingFloor
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.GameType
import net.minecraft.world.level.LevelSettings
import net.minecraft.world.level.WorldDataConfiguration
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.FlatLevelSource
import net.minecraft.world.level.levelgen.WorldDimensions
import net.minecraft.world.level.levelgen.WorldOptions
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings
import net.minecraft.world.level.levelgen.presets.WorldPresets

class LevelCreator implements BundleEntrypoint {
    static final def SAVE_PATH_SUBDIR = "beatback_data"
    static final def DEFAULT_SHADER_PATH = "default_shaders"

    static final def FM_NEW_LEVEL_CREATE_VARIABLE_NAME = "create_new_level"
    static final def FM_NEW_LEVEL_NAME_VARIABLE_NAME = "new_level_name"
    static final def FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME = "new_level_description"

    static final def FM_LEVEL_TO_COPY_VARIABLE_NAME = "level_to_copy"
    static final def FM_WORLD_TO_COPY_VARIABLE_NAME = "world_to_copy"

    static final def ORIGIN_ARROW_POSITION = new BlockPos(0, 1, 0)

    static def buildModeIndicator = false

    static String currentName
    static String currentDescription

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (VariableHandler.variableExists(FM_LEVEL_TO_COPY_VARIABLE_NAME)) {
                def levelId = VariableHandler.getVariable(FM_LEVEL_TO_COPY_VARIABLE_NAME).value
                VariableHandler.removeVariable(FM_LEVEL_TO_COPY_VARIABLE_NAME)

                def levelFile = FileOrganizer.DEFAULT_SUBDIRS["levels"].resolve("${levelId}.bbmap")
                if (!FileIO.exists(levelFile)) return

                def copiedLevelId = "${levelId}_${UUID.randomUUID().toString()}"
                FileIO.saveZipEntry(levelFile, "level/", FileIO.gameDir().resolve("saves/${copiedLevelId}"))

                def zipContents = FileIO.listZip(levelFile)
                FileOrganizer.CACHED_FILES.forEach {
                    if (zipContents.contains(it)) FileIO.saveZipEntry(levelFile, it, FileIO.gameDir().resolve("saves/${copiedLevelId}/beatback_data/${it}"))
                }

                LevelCreationScreen.showWorldInUI(copiedLevelId)
            }
            else if (VariableHandler.variableExists(FM_WORLD_TO_COPY_VARIABLE_NAME)) {
                def levelId = VariableHandler.getVariable(FM_WORLD_TO_COPY_VARIABLE_NAME).value
                VariableHandler.removeVariable(FM_WORLD_TO_COPY_VARIABLE_NAME)

                def idParts = levelId.split("_")
                def copiedLevelId = "${levelId.replace("_${idParts[idParts.length - 1]}", "")}_${UUID.randomUUID().toString()}"
                FileIO.copy(FileIO.gameDir().resolve("saves/${levelId}"), FileIO.gameDir().resolve("saves/${copiedLevelId}"))

                LevelCreationScreen.showWorldInUI(copiedLevelId)
            }

            if (!VariableHandler.variableExists(FM_NEW_LEVEL_CREATE_VARIABLE_NAME)) return
            VariableHandler.removeVariable(FM_NEW_LEVEL_CREATE_VARIABLE_NAME)

            currentName = VariableHandler.getVariable(FM_NEW_LEVEL_NAME_VARIABLE_NAME).getValue()
            currentDescription = VariableHandler.getVariable(FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME).getValue()

            createLevel(currentName)
        }
        ClientEvents.loggedIn {
            if (!buildModeIndicator) return

            buildModeIndicator = false
            BeatbackData.INSTANCE.buildMode = true

            def player = HelperFunctions.getSingleplayerServerPlayer()
            HelperFunctions.teleportToLevelDim(player)

            def arrowState = ModBlocks.FLOOR_MARKING_WHITE_ARROW.get().defaultBlockState()
            arrowState.setValue(MarkingFloor.FACING, Direction.NORTH)
            player.level().setBlock(ORIGIN_ARROW_POSITION, arrowState, 3)

            def savePath = HelperFunctions.getCurrentWorldDirectory().resolve(SAVE_PATH_SUBDIR)
            FileIO.mkdirs(savePath)

            for (def i in FileIO.list(FileOrganizer.DEFAULT_SUBDIRS["cache"])) {
                def fName = i.fileName.toString()
                if (!fName.contains(".")) continue
                def fExt = fName.split("\\.", 2)[1]

                if (
                    !fName.startsWith(SongSelector.NEW_LEVEL_SONG_FILENAME) ||
                    !FileOrganizer.SONG_EXTS.contains(fExt)
                ) continue

                FileIO.copy(i, savePath.resolve("song.${fExt}"))
                FileIO.delete(i)
                break
            }

            FileIO.writeText(savePath.resolve("info.json"), HelperFunctions.GSON.toJson(new LevelInfo(
                currentName,
                HelperFunctions.getSelfLevelAuthor(),
                currentDescription,
                System.currentTimeSeconds(),
                System.currentTimeSeconds(),
                HelperFunctions.CURRENT_PROTOCOL_VERSION
            ).toJSON()))
            currentName = null
            currentDescription = null

            def defaultShader = FileIO.gameDir().resolve(DEFAULT_SHADER_PATH)
            def shaderDir = savePath.resolve("shaders")
            if (FileIO.exists(defaultShader)) FileIO.copy(
                defaultShader,
                shaderDir
            )
            ShaderLoader.loadShaderFromPath(shaderDir)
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
