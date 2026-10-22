package common.beatback.levels

import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.event.PlayerEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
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

class LevelCreator implements BundleEntrypoint {
    static final def FM_NEW_LEVEL_CREATE_VARIABLE_NAME = "create_new_level"
    static final def FM_NEW_LEVEL_NAME_VARIABLE_NAME = "new_level_name"
    static final def FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME = "new_level_description"

    static def buildModeIndicator = false

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (!VariableHandler.variableExists(FM_NEW_LEVEL_CREATE_VARIABLE_NAME)) return
            VariableHandler.removeVariable(FM_NEW_LEVEL_CREATE_VARIABLE_NAME)

            def name = VariableHandler.getVariable(FM_NEW_LEVEL_NAME_VARIABLE_NAME).getValue()
            def description = VariableHandler.getVariable(FM_NEW_LEVEL_DESCRIPTION_VARIABLE_NAME).getValue()

            createLevel(name, description)
        }
        PlayerEvents.loggedIn {
            if (!buildModeIndicator || !(it.entity instanceof ServerPlayer)) return

            buildModeIndicator = false
            BeatbackData.INSTANCE.buildMode = true

            def player = (ServerPlayer)it.entity
            HelperFunctions.teleportToLevelDim(player)
        }
    }
    @Override
    void onUnload() {}

    static void createLevel(String name, String description) {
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
