package common.beatback.registry

import common.beatback.game.EntityHandler
import common.beatback.game.triggers.be.InventoryTriggerBlockEntity
import common.beatback.game.triggers.be.LogTriggerBlockEntity
import common.beatback.game.triggers.be.SpeedTriggerBlockEntity
import common.beatback.lib.RotatableHalfBlock
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.commands.OpenGuiScreenCommand
import de.luckymcdev.foundryengine.FoundryEngineMod
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.builder.block.BlockBuilder
import de.luckymcdev.foundryengine.common.builder.blockentity.BlockEntityBuilder
import de.luckymcdev.foundryengine.common.builder.item.ItemBuilder
import de.luckymcdev.foundryengine.common.builder.tag.TagBuilder
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.ReflectionHelper
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.StairBlock
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.CreativeModeTabRegistry
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent

class BlockAndItemRegistry implements BundleEntrypoint {
    static final def COLORS = [
        "red",
        "orange",
        "yellow",
        "green",
        "lime",
        "light_blue",
        "cyan",
        "blue",
        "purple",
        "magenta",
        "pink",
        "gray",
        "light_gray",
        "white",
        "black",
        "brown"
    ]
    static def color_blocks = COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_block"))
        .properties {it.noOcclusion().lightLevel {15}}
//        .tag(Common.id("beatback", "color_blocks"))
    }
    static def color_empty_blocks = COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_empty_block"))
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "empty_blocks"))
    }
    static def color_slab_blocks = COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_slab_block"))
        .factory {new SlabBlock(it)}
        .properties {it.noOcclusion().lightLevel {15}}
//        .tag(Common.id("beatback", "slab_blocks"))
    }
    static def color_empty_slab_blocks = COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_empty_slab_block")) // TODO: empty slopes?
        .factory {new SlabBlock(it)}
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "empty_slab_blocks"))
    }
    static def color_slope_blocks = COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_slope_block")) // TODO: disable connection to other slabs? + fix aabb
        .factory {new StairBlock(BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("beatback", "${c}_block")).defaultBlockState(), it)}
        .properties {it.noOcclusion().lightLevel {15}}
//        .tag(Common.id("beatback", "slope_blocks"))
    }
    static def color_spike_blocks = COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_spike_block"))
        .factory {new RotatableHalfBlock(it)}
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "spike_blocks"))
    }
    static def color_block_items = COLORS.collect {c -> ItemBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_block_item"))
//        .tag(Common.id("beatback", "color_block_items"))
    }

    static def beatbackPickaxe = ItemBuilder.create(Identifier.fromNamespaceAndPath("beatback", "pickaxe"))
        .properties {it.stacksTo(1)
    }
    static def beatbackSword = ItemBuilder.create(Identifier.fromNamespaceAndPath("beatback", "sword"))
        .properties {it.stacksTo(1)
    }

    static final def PAD_COLORS = [
        "green",
        "yellow",
        "red"
    ]
    static def pads = PAD_COLORS.collect {c -> BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_pad"))
        .factory {new RotatableHalfBlock(it)}
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "pads"))
    }

    static final def TRIGGER_TYPES = [
        "log":
            BlockEntityBuilder.create(Identifier.fromNamespaceAndPath("beatback", "log_trigger_entity"))
                .factory {pos, state -> new LogTriggerBlockEntity(pos, state)},
        "speed":
            BlockEntityBuilder.create(Identifier.fromNamespaceAndPath("beatback", "speed_trigger_entity"))
                .factory {pos, state -> new SpeedTriggerBlockEntity(pos, state)},
        "inventory":
            BlockEntityBuilder.create(Identifier.fromNamespaceAndPath("beatback", "inventory_trigger_entity"))
                .factory {pos, state -> new InventoryTriggerBlockEntity(pos, state)}
    ]
    static def trigger_blocks = TRIGGER_TYPES.keySet().collect {b ->
        BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${b}_trigger"))
            .blockEntity(TRIGGER_TYPES.get(b))
            .ghost((player, state) -> BeatbackData.INSTANCE.buildMode)
//            .tag(Common.id("beatback", "trigger_blocks"))
    }

    static def tags = [
        TagBuilder.create(Common.id("beatback", "color_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "empty_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "slab_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "empty_slab_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "slope_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "spike_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "color_block_items"), Registries.ITEM),
        TagBuilder.create(Common.id("beatback", "pads"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "trigger_blocks"), Registries.BLOCK),
        TagBuilder.create(Common.id("beatback", "trigger_blocks/no_fm_ui"), Registries.BLOCK)
    ]
    static { // TODO: change to use .tag again once fixed
        color_blocks.forEach {b -> tags[0].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_empty_blocks.forEach {b -> tags[1].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_slab_blocks.forEach {b -> tags[2].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_slope_blocks.forEach {b -> tags[3].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_empty_slab_blocks.forEach {b -> tags[4].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_spike_blocks.forEach {b -> tags[5].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_block_items.forEach {b -> tags[6].addOptional(ResourceKey.create(Registries.ITEM, b.id))}
        pads.forEach {b -> tags[7].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        trigger_blocks.forEach {b -> tags[8].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}

        [
            "inventory"
        ].forEach {t -> tags[9].addOptional(ResourceKey.create(Registries.BLOCK, Common.id("beatback", "${t}_trigger")))}
    }

    @Override
    void onLoad() {
        BundleEvents.registry {
            LevelRenderer
            // TODO
//            COLORS.forEach {c ->
//                it.blocks(
//                    BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_block")),
//                    BlockBuilder.create(Identifier.fromNamespaceAndPath("beatback", "${c}_empty_block"))
//                )
//            }
            color_blocks.forEach {b -> it.blocks(b)}
            color_empty_blocks.forEach {b -> it.blocks(b)}
            color_slab_blocks.forEach {b -> it.blocks(b)}
            color_empty_slab_blocks.forEach {b -> it.blocks(b)}
            color_slope_blocks.forEach {b -> it.blocks(b)}
            color_spike_blocks.forEach {b -> it.blocks(b)}
            color_block_items.forEach {i -> it.items(i)} // TODO: remove from creative menu

            pads.forEach {b -> it.blocks(b)}
            trigger_blocks.forEach {b -> it.blocks(b)}

            it.items(
                beatbackPickaxe,
                beatbackSword
            )

            tags.forEach {t -> it.tags(t)}
        }

        FoundryEngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        FoundryEngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onBuildCreativeModeTabContentsEvent(BuildCreativeModeTabContentsEvent it) { // TODO: change tab name and add shutup experimental
        if (BuiltInRegistries.CREATIVE_MODE_TAB.getKey(it.tab).namespace != "beatback") return

        def lastItem = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("beatback", "${COLORS.getLast()}_block")).defaultInstance
        COLORS.forEach {c ->
            def nextItem = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("minecraft", "${c}_stained_glass")).defaultInstance
            it.insertAfter(
                lastItem,
                nextItem,
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            )
            lastItem = nextItem
        }

        EntityHandler.ALLOWED_ENTITIES.forEach {e ->
            it.insertAfter(
                it.parentEntries.last(),
                BuiltInRegistries.ITEM.getValue(Identifier.parse(e + "_spawn_egg")).defaultInstance,
                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            )
        }
        it.insertAfter(
            it.parentEntries.last(),
            Items.ARMOR_STAND.defaultInstance,
            CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
        )

        ReflectionHelper.invokeStatic(CreativeModeTabRegistry, "setCreativeModeTabOrder", [it.tab])
    }
}
