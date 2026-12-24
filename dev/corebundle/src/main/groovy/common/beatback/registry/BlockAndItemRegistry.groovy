package common.beatback.registry

import com.kestalkayden.wirelessredstone.WirelessRedstoneNeoForge
import com.kestalkayden.wirelessredstone.block.ReceiverBlocks
import com.kestalkayden.wirelessredstone.block.TransmitterBlocks
import common.beatback.game.EntityHandler
import common.beatback.game.triggers.be.*
import common.beatback.game.triggers.be.conditional.ClearConditionTriggerBlockEntity
import common.beatback.game.triggers.be.conditional.PracticeConditionTriggerBlockEntity
import common.beatback.game.triggers.be.conditional.RandomConditionTriggerBlockEntity
import common.beatback.game.triggers.be.conditional.RedstoneConditionTriggerBlockEntity
import common.beatback.game.triggers.be.conditional.TouchConditionTriggerBlockEntity
import common.beatback.lib.HelperFunctions

import common.beatback.lib.RotatableHalfBlock
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.builder.common.block.BlockBuilder
import de.luckymcdev.foundryengine.builder.common.blockentity.BlockEntityBuilder
import de.luckymcdev.foundryengine.builder.common.item.ItemBuilder
import de.luckymcdev.foundryengine.builder.common.tag.TagBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import it.unimi.dsi.fastutil.objects.ObjectSortedSet
import net.aminoglycoside.modernmarkings.item.ModItems
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.PoweredBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.StairBlock
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.CreativeModeTabRegistry
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import qouteall.imm_ptl.peripheral.CommandStickItem
import qouteall.imm_ptl.peripheral.PeripheralModMain

import java.util.function.Consumer

class BlockAndItemRegistry implements BundleEntrypoint {
    static final Integer CUSTOM_BLOCK_AMOUNT = 256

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
    static def color_blocks = COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_block"))
        .properties {it.noOcclusion().lightLevel {15}}
        .itemProperties {it.stacksTo(1)}
//        .tag(Common.id("beatback", "color_blocks"))
    }
    static def color_empty_blocks = COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_empty_block"))
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "empty_blocks"))
    }
    static def color_slab_blocks = COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_slab_block"))
        .factory {new SlabBlock(it)}
        .properties {it.noOcclusion().lightLevel {15}}
//        .tag(Common.id("beatback", "slab_blocks"))
    }
    static def color_empty_slab_blocks = COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_empty_slab_block")) // TODO: empty slopes?
        .factory {new SlabBlock(it)}
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "empty_slab_blocks"))
    }
    static def color_slope_blocks = COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_slope_block")) // TODO: disable connection to other slabs? + fix aabb
        .factory {new StairBlock(BuiltInRegistries.BLOCK.getValue(HelperFunctions.id("${c}_block")).defaultBlockState(), it)}
        .properties {it.noOcclusion().lightLevel {15}}
//        .tag(Common.id("beatback", "slope_blocks"))
    }
    static def color_spike_blocks = COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_spike_block"))
        .factory {new RotatableHalfBlock(it)}
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "spike_blocks"))
    }
    static def color_block_items = COLORS.collect {c -> ItemBuilder.create(HelperFunctions.id("${c}_block_item"))
        .properties {it.stacksTo(1)}
//        .tag(Common.id("beatback", "color_block_items"))
    }
    static ArrayList<BlockBuilder> custom_blocks = []
    static {
        for (def i = 1; i < CUSTOM_BLOCK_AMOUNT + 1; i++) {
            custom_blocks.add(
                BlockBuilder.create(HelperFunctions.id("custom_block_${i}"))
                    .properties {it.noOcclusion().lightLevel {15}}
            )
        }
    }

    static def beatbackPickaxe = ItemBuilder.create(HelperFunctions.id("pickaxe"))
        .properties {it.stacksTo(1)}
    static def beatbackSword = ItemBuilder.create(HelperFunctions.id("sword"))
        .properties {it.stacksTo(1)}

    static final def PAD_COLORS = [
        "green",
        "yellow",
        "red"
    ]
    static def pads = PAD_COLORS.collect {c -> BlockBuilder.create(HelperFunctions.id("${c}_pad"))
        .factory {new RotatableHalfBlock(it)}
        .properties {it.noOcclusion().noCollision().lightLevel {15}}
//        .tag(Common.id("beatback", "pads"))
    }

    static def activatedRedstoneTrigger = BlockBuilder.create(HelperFunctions.id("activated_redstone_trigger"))
        .properties {it.noCollision()}
        .factory {new PoweredBlock(it)}

    static final def TRIGGER_TYPES = [
        "win":
            BlockEntityBuilder.create(HelperFunctions.id("win_trigger_entity"))
                .factory {pos, state -> new WinTriggerBlockEntity(pos, state)},
        "startpos":
            BlockEntityBuilder.create(HelperFunctions.id("startpos_trigger_entity"))
                .factory {pos, state -> new StartposTriggerBlockEntity(pos, state)},
        "log":
            BlockEntityBuilder.create(HelperFunctions.id("log_trigger_entity"))
                .factory {pos, state -> new LogTriggerBlockEntity(pos, state)},

        "speed":
            BlockEntityBuilder.create(HelperFunctions.id("speed_trigger_entity"))
                .factory {pos, state -> new SpeedTriggerBlockEntity(pos, state)},
        "inventory":
            BlockEntityBuilder.create(HelperFunctions.id("inventory_trigger_entity"))
                .factory {pos, state -> new InventoryTriggerBlockEntity(pos, state)},
        "redstone":
            BlockEntityBuilder.create(HelperFunctions.id("redstone_trigger_entity"))
                .factory {pos, state -> new RedstoneTriggerBlockEntity(pos, state)},
        "sfx":
            BlockEntityBuilder.create(HelperFunctions.id("sfx_trigger_entity"))
                .factory {pos, state -> new SfxTriggerBlockEntity(pos, state)},
//        "photon": // UNUSED: just use the command
//            BlockEntityBuilder.create(HelperFunctions.id("photon_trigger_entity"))
//                .factory {pos, state -> new PhotonTriggerBlockEntity(pos, state)},

        "fov":
            BlockEntityBuilder.create(HelperFunctions.id("fov_trigger_entity"))
                .factory {pos, state -> new FovTriggerBlockEntity(pos, state)},
        "render_distance":
            BlockEntityBuilder.create(HelperFunctions.id("render_distance_trigger_entity"))
                .factory {pos, state -> new RenderDistTriggerBlockEntity(pos, state)},
        "shader":
            BlockEntityBuilder.create(HelperFunctions.id("shader_trigger_entity"))
                .factory {pos, state -> new ShaderTriggerBlockEntity(pos, state)},

        "clear_condition":
            BlockEntityBuilder.create(HelperFunctions.id("clear_condition_trigger_entity"))
                .factory {pos, state -> new ClearConditionTriggerBlockEntity(pos, state)},
        "random_condition":
            BlockEntityBuilder.create(HelperFunctions.id("random_condition_trigger_entity"))
                .factory {pos, state -> new RandomConditionTriggerBlockEntity(pos, state)},
        "touch_condition":
            BlockEntityBuilder.create(HelperFunctions.id("touch_condition_trigger_entity"))
                .factory {pos, state -> new TouchConditionTriggerBlockEntity(pos, state)},
        "redstone_condition":
            BlockEntityBuilder.create(HelperFunctions.id("redstone_condition_trigger_entity"))
                .factory {pos, state -> new RedstoneConditionTriggerBlockEntity(pos, state)},
        "practice_condition":
            BlockEntityBuilder.create(HelperFunctions.id("practice_condition_trigger_entity"))
                .factory {pos, state -> new PracticeConditionTriggerBlockEntity(pos, state)}
    ]
    static def trigger_blocks = TRIGGER_TYPES.keySet().collect {b ->
        def builder = BlockBuilder.create(HelperFunctions.id("${b}_trigger"))
            .properties {it.noCollision()}
            .ghost((player, state) -> BeatbackData.INSTANCE.buildMode)
//            .tag(Common.id("beatback", "trigger_blocks"))

        if (b == "inventory") builder.use {state, level, pos, player, result ->
            if (
                !BeatbackData.INSTANCE.buildMode ||
                level.isClientSide() ||
                player.isCrouching()
            ) return InteractionResult.PASS

            def be = (InventoryTriggerBlockEntity)(level.getBlockEntity(pos))
            ((ServerPlayer) player).openMenu(be, { buf -> buf.writeBlockPos(pos) })

            return InteractionResult.SUCCESS
        }

        def entity = TRIGGER_TYPES.get(b)
        if (entity != null) builder.blockEntity(entity)

        return builder
    }

    static def tags = [
        TagBuilder.create(HelperFunctions.id("color_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("empty_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("slab_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("empty_slab_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("slope_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("spike_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("color_block_items"), Registries.ITEM),
        TagBuilder.create(HelperFunctions.id("pads"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("trigger_blocks"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("trigger_blocks/no_fm_ui"), Registries.BLOCK),
        TagBuilder.create(HelperFunctions.id("custom_blocks"), Registries.BLOCK)
    ]
    static { // TODO: change to use .tag again once fixed
        color_blocks.forEach {b -> tags[0].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_empty_blocks.forEach {b -> tags[1].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_slab_blocks.forEach {b -> tags[2].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_empty_slab_blocks.forEach {b -> tags[3].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_slope_blocks.forEach {b -> tags[4].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_spike_blocks.forEach {b -> tags[5].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        color_block_items.forEach {b -> tags[6].addOptional(ResourceKey.create(Registries.ITEM, b.id))}
        pads.forEach {b -> tags[7].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}
        trigger_blocks.forEach {b ->
            if (!b.id.path.startsWith("startpos_")) tags[8].addOptional(ResourceKey.create(Registries.BLOCK, b.id))
        }
        custom_blocks.forEach {b -> tags[10].addOptional(ResourceKey.create(Registries.BLOCK, b.id))}

        [
            "inventory",
            "win",
            "redstone",
            "clear_condition",
            "touch_condition"
        ].forEach {t -> tags[9].addOptional(ResourceKey.create(Registries.BLOCK, HelperFunctions.id("${t}_trigger")))}
    }

    static ObjectSortedSet<ItemStack> redstoneItems = null
    static ObjectSortedSet<ItemStack> immersivePortalsItems = null

    @Override
    void onLoad() {
        BundleEvents.registry {
            // TODO
//            COLORS.forEach {c ->
//                it.blocks(
//                    BlockBuilder.create(HelperFunctions.id("${c}_block")),
//                    BlockBuilder.create(HelperFunctions.id("${c}_empty_block"))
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

            custom_blocks.forEach {b -> it.blocks(b)}

            it.items(
                beatbackPickaxe,
                beatbackSword
            )
            it.blocks(
                activatedRedstoneTrigger
            )

            tags.forEach {t -> it.tags(t)}

            it.register(Registries.CREATIVE_MODE_TAB, {
                it.register(HelperFunctions.id("custom_blocks"),
                    CreativeModeTab.builder()
                        .title(Component.literal("Beatback: Custom Blocks"))
                        .icon {HelperFunctions.getItemByName("custom_block_1").defaultInstance}
                        .displayItems {params, output -> {
                            for (def i = 1; i < CUSTOM_BLOCK_AMOUNT + 1; i++) {
                                output.accept(HelperFunctions.getItemByName("custom_block_${i}").defaultInstance)
                            }
                        }}
                        .build()
                )
            })
        }

        EngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        EngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onBuildCreativeModeTabContentsEvent(BuildCreativeModeTabContentsEvent it) { // TODO: make multiple tabs?
        def key = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(it.tab)

        switch (key) {
            case CreativeModeTabs.REDSTONE_BLOCKS.identifier():
                redstoneItems = it.parentEntries
                break
            case BuiltInRegistries.CREATIVE_MODE_TAB.getKey(PeripheralModMain.TAB):
                immersivePortalsItems = it.parentEntries
                break
        }
        if (
            key.namespace != HelperFunctions.BUNDLE_ID ||
            key.path != "${HelperFunctions.BUNDLE_ID}_creative_tab"
        ) return

        def visibility = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
        def addItem = {Item item ->
            if (it.parentEntries.contains(item.defaultInstance)) return
            it.insertAfter(
                it.parentEntries.last(),
                item.defaultInstance,
                visibility
            )
        }
        def addItemStack = {ItemStack stack ->
            if (it.parentEntries.contains(stack)) return
            it.insertAfter(
                it.parentEntries.last(),
                stack,
                visibility
            )
        }

        def lastItem = BuiltInRegistries.ITEM.getValue(HelperFunctions.id("${COLORS.getLast()}_block")).defaultInstance
        COLORS.forEach {c ->
            def nextItem = BuiltInRegistries.ITEM.getValue(Common.mId("${c}_stained_glass")).defaultInstance
            it.insertAfter(
                lastItem,
                nextItem,
                visibility
            )
            lastItem = nextItem
        }

        EntityHandler.ALLOWED_ENTITIES.forEach {e ->
            addItem(BuiltInRegistries.ITEM.getValue(Identifier.parse(e + "_spawn_egg")))
        }
        addItem(Items.ARMOR_STAND)
        ModItems.ITEMS.getEntries().forEach {item ->
            addItem(item.get())
        }
        if (redstoneItems != null) redstoneItems.forEach {stack -> // TODO: remove some items?
            addItem(stack.item)
        }
        addItem(Items.COMMAND_BLOCK)
        addItem(Items.WOODEN_AXE)
        if (immersivePortalsItems != null) immersivePortalsItems.forEach {stack ->
            if (!(stack.item instanceof CommandStickItem)) addItem(stack.item)
        }
        addItem(Items.FLINT_AND_STEEL)
        CommandStickItem.addIntoCreativeTag {stack, _ ->
            addItemStack(stack)
        }
        TransmitterBlocks.ITEMS.getEntries().forEach {item ->
            addItem(item.get())
        }
        ReceiverBlocks.ITEMS.getEntries().forEach { item ->
            addItem(item.get())
        }

        it.removeIf({stack ->
            stack.is(TagKey.create(Registries.ITEM, HelperFunctions.id("color_block_items"))) ||
            stack.item == HelperFunctions.getItemByName("activated_redstone_trigger")
        }, visibility)
        it.removeIf({stack ->
            stack.item instanceof BlockItem &&
            ((BlockItem)(stack.item)).block.builtInRegistryHolder().tags().toList().contains(TagKey.create(Registries.BLOCK, HelperFunctions.id("custom_blocks")))
        }, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY)

        ReflectionHelper.invokeStatic(CreativeModeTabRegistry, "setCreativeModeTabOrder", [
            it.tab,
            BuiltInRegistries.CREATIVE_MODE_TAB.getValue(HelperFunctions.id("custom_blocks"))
        ])
    }
}
