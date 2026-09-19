package common.beatback.lib

import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.Common
import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.StringTag
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.commands.data.BlockDataAccessor
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType

class HelperFunctions {
    static final String BUNDLE_ID = "beatback"
    static def triggerGuiOpenLock = false

    static Identifier id(String path) {
        return Common.id(BUNDLE_ID, path)
    }

    static double easeOutSine(double x) {
        return Math.sin((Math.PI / 2) * x)
    }

    static ServerLevel getLevelDim(MinecraftServer server) {
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, Common.id(BUNDLE_ID, "level_dim")))
    }

    static <T> T getRegistryValueByName(Registry<T> registry, String name) {
        return registry.getValue(Common.id(BUNDLE_ID, name))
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
