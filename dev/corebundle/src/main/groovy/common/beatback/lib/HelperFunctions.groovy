package common.beatback.lib

import de.luckymcdev.foundryengine.common.Common
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType

class HelperFunctions {
    static final String BUNDLEID = "beatback"

    static Identifier id(String path) {
        return Common.id(BUNDLEID, path)
    }

    static double easeOutSine(double x) {
        return Math.sin((Math.PI / 2) * x)
    }

    static ServerLevel getLevelDim(MinecraftServer server) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, Common.id("beatback", "level_dim")))
    }

    static Block getBlockByName(String name) {
        return BuiltInRegistries.BLOCK.getValue(Common.id("beatback", name))
    }
    static BlockEntityType getBlockEntityTypeByName(String name) {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Common.id("beatback", name))
    }
    static Item getItemByName(String name) {
        return BuiltInRegistries.ITEM.getValue(Common.id("beatback", name))
    }
}
