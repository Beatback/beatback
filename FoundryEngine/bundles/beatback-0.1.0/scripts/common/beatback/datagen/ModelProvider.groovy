package common.beatback.datagen

import common.beatback.lib.HelperFunctions
import common.beatback.registry.BlockAndItemRegistry
import de.luckymcdev.foundryengine.data.client.provider.BundleModelProvider
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator
import net.minecraft.client.data.models.blockstates.PropertyDispatch
import net.minecraft.client.data.models.model.*
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.Direction
import net.minecraft.data.PackOutput
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.AttachFace
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Half
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplate

class ModelProvider extends BundleModelProvider {
    private static final TextureSlot ZERO_SLOT = TextureSlot.create("0")

    private static final Closure<TextureMapping> CUSTOM_PARTICLE_MAPPING = { String c ->
        new TextureMapping()
            .put(TextureSlot.PARTICLE, new Material(HelperFunctions.id("block/${c}")))
    }
    private static final Closure<TextureMapping> CUSTOM_TEXTURE_MAPPING = { String c ->
        CUSTOM_PARTICLE_MAPPING(c)
            .put(ZERO_SLOT, new Material(HelperFunctions.id("block/${c}")))
    }
    private static final ModelTemplate INVISIBLE_MODEL = new ModelTemplate(
        Optional.empty(),
        Optional.empty(),
        TextureSlot.PARTICLE
    )
    private static final Closure<ModelTemplate> INHERIT_PARENT_MODEL = { String parent ->
        new ModelTemplate(
            Optional.of(HelperFunctions.id("block/${parent}")),
            Optional.empty(),
            ZERO_SLOT,
            TextureSlot.PARTICLE
        )
    }
    private static final Closure<ExtendedModelTemplate> INHERIT_PARENT_OBJ = { String parent ->
        new ModelTemplate(
            Optional.empty(),
            Optional.empty(),
            ZERO_SLOT,
            TextureSlot.PARTICLE
        ).extend()
            .customLoader(ObjModelBuilder::new, {
                it.modelLocation(HelperFunctions.id("models/block/${parent}.obj"))
            })
        .build()
    }
    private static final Closure<ExtendedModelTemplate> GENERATE_ITEM_BLOCK_MODEL = { Block block ->
        new ModelTemplate(
            Optional.of(ModelLocationUtils.getModelLocation(block)),
            Optional.empty()
        ).extend()
            .transform(
                ItemDisplayContext.GUI, {
                    it.rotation(30, 225, 0)
                    it.translation(0, 0, 0)
                    it.scale(0.625, 0.625, 0.625)
                }
            )
            .transform(
                ItemDisplayContext.GROUND, {
                    it.rotation(0, 0, 0)
                    it.translation(0, 3, 0)
                    it.scale(0.25, 0.25, 0.25)
                }
            )
            .transform(
                ItemDisplayContext.FIXED, {
                    it.rotation(0, 0, 0)
                    it.translation(0, 0, 0)
                    it.scale(0.5, 0.5, 0.5)
                }
            )
            .transform(
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, {
                    it.rotation(75, 45, 0)
                    it.translation(0, 2.5, 0)
                    it.scale(0.375, 0.375, 0.375)
                }
            )
            .transform(
                ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, {
                    it.rotation(0, 45, 0)
                    it.translation(0, 0, 0)
                    it.scale(0.40, 0.40, 0.40)
                }
            )
            .transform(
                ItemDisplayContext.FIRST_PERSON_LEFT_HAND, {
                    it.rotation(0, 225, 0)
                    it.translation(0, 0, 0)
                    it.scale(0.40, 0.40, 0.40)
                }
            )
        .build()
    }

    ModelProvider(PackOutput output) {
        super(output, HelperFunctions.BUNDLE_ID)
    }
    @Override
    protected void generate(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        BlockAndItemRegistry.COLORS.forEach { c ->
            def colorMaterial = new Material(HelperFunctions.id("block/${c}"))
            def colorMapping = CUSTOM_TEXTURE_MAPPING(c)

            def colorBlock = HelperFunctions.getBlockByName("${c}_block")
            blockModels.createTrivialBlock(colorBlock, TexturedModel.CUBE.updateTexture {
                it.put(TextureSlot.ALL, colorMaterial)
            })

            def slabBlock = HelperFunctions.getBlockByName("${c}_slab_block")
            def slabMapping = new TextureMapping()
                .put(TextureSlot.BOTTOM, colorMaterial)
                .put(TextureSlot.TOP, colorMaterial)
                .put(TextureSlot.SIDE, colorMaterial)
            blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSlab(
                    slabBlock,
                    blockModels.plainVariant(ModelTemplates.SLAB_BOTTOM
                        .create(slabBlock, slabMapping, blockModels.modelOutput)),
                    blockModels.plainVariant(ModelTemplates.SLAB_TOP
                        .create(ModelLocationUtils.getModelLocation(slabBlock, "_top"), slabMapping, blockModels.modelOutput)),
                    blockModels.plainVariant(ModelLocationUtils.getModelLocation(colorBlock))
                )
            )

            def emptyBlock = HelperFunctions.getBlockByName("${c}_empty_block")
            blockModels.createTrivialBlock(emptyBlock, TexturedModel.createDefault(
                {
                    colorMapping
                },
                INHERIT_PARENT_MODEL("empty_block")
            ))
            itemModels.generateFlatItem(emptyBlock.asItem(), GENERATE_ITEM_BLOCK_MODEL(emptyBlock))

            def emptySlab = HelperFunctions.getBlockByName("${c}_empty_slab_block")
            blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSlab(
                    emptySlab,
                    blockModels.plainVariant(INHERIT_PARENT_MODEL("empty_slab_block")
                        .create(emptySlab, colorMapping, blockModels.modelOutput)),
                    blockModels.plainVariant(INHERIT_PARENT_MODEL("empty_slab_block_top")
                        .create(ModelLocationUtils.getModelLocation(emptySlab, "_top"), colorMapping, blockModels.modelOutput)),
                    blockModels.plainVariant(ModelLocationUtils.getModelLocation(emptyBlock))
                )
            )
            itemModels.generateFlatItem(emptySlab.asItem(), GENERATE_ITEM_BLOCK_MODEL(emptySlab))

            def slopeBlock = HelperFunctions.getBlockByName("${c}_slope_block")
            blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(
                    slopeBlock,
                    blockModels.plainVariant(INHERIT_PARENT_OBJ("slope_block").create(slopeBlock, colorMapping, blockModels.modelOutput))
                ).with(
                    PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING)
                        .select(Direction.EAST, BlockModelGenerators.NOP)
                        .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_90)
                        .select(Direction.WEST, BlockModelGenerators.Y_ROT_180)
                        .select(Direction.NORTH, BlockModelGenerators.Y_ROT_270)
                ).with(
                    PropertyDispatch.modify(BlockStateProperties.HALF)
                        .select(Half.BOTTOM, BlockModelGenerators.NOP)
                        .select(Half.TOP, BlockModelGenerators.X_ROT_180)
                )
            )
            itemModels.generateFlatItem(slopeBlock.asItem(), GENERATE_ITEM_BLOCK_MODEL(slopeBlock))

            def spikeBlock = HelperFunctions.getBlockByName("${c}_spike_block")
            createRotatableHalfBlock(blockModels, spikeBlock, INHERIT_PARENT_OBJ("spike_block"), colorMapping)
            itemModels.generateFlatItem(spikeBlock.asItem(), GENERATE_ITEM_BLOCK_MODEL(spikeBlock))

            itemModels.generateFlatItem(HelperFunctions.getItemByName("${c}_block_item"), HelperFunctions.getItemByName("${c}_block"), ModelTemplates.FLAT_ITEM)
        }
        BlockAndItemRegistry.PAD_COLORS.forEach { c ->
            def pad = HelperFunctions.getBlockByName("${c}_pad")
            createRotatableHalfBlock(blockModels, pad, INHERIT_PARENT_OBJ("pad"), CUSTOM_TEXTURE_MAPPING(c.replace("green", "lime")))
            itemModels.generateFlatItem(pad.asItem(), GENERATE_ITEM_BLOCK_MODEL(pad))
        }
        BlockAndItemRegistry.TRIGGER_TYPES.keySet().forEach { t ->
            def trigger = HelperFunctions.getBlockByName("${t}_trigger")
            def triggerTexture = "triggers/${t}"

            blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(
                    trigger,
                    blockModels.plainVariant(new ModelTemplate(
                        Optional.empty(),
                        Optional.empty(),
                        TextureSlot.PARTICLE
                    ).create(trigger, CUSTOM_PARTICLE_MAPPING(triggerTexture), blockModels.modelOutput))
                )
            )
            itemModels.generateFlatItem(trigger.asItem(), new ModelTemplate(
                Optional.empty(),
                Optional.empty(),
                TextureSlot.LAYER0
            ))
            itemModels.itemModelOutput.accept(
                trigger.asItem(),
                ItemModelUtils.plainModel(
                    ModelTemplates.FLAT_ITEM.create(
                        trigger.asItem(),
                        TextureMapping.layer0(new Material(HelperFunctions.id("block/${triggerTexture}"))),
                        itemModels.modelOutput
                    )
                )
            )
        }

        blockModels.createTrivialBlock(HelperFunctions.getBlockByName("activated_redstone_trigger"), TexturedModel.createDefault(
            {
                CUSTOM_PARTICLE_MAPPING("activated_redstone_trigger")
            },
            INVISIBLE_MODEL
        ))

        itemModels.generateFlatItem(HelperFunctions.getItemByName("pickaxe"), Items.DIAMOND_PICKAXE, ModelTemplates.FLAT_ITEM)
        itemModels.generateFlatItem(HelperFunctions.getItemByName("sword"), Items.DIAMOND_SWORD, ModelTemplates.FLAT_ITEM)
    }

    private static createRotatableHalfBlock(BlockModelGenerators blockModels, Block block, ModelTemplate template, TextureMapping mapping) {
        blockModels.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                block,
                blockModels.plainVariant(template.create(block, mapping, blockModels.modelOutput))
            ).with(
                PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING)
                    .select(Direction.NORTH, BlockModelGenerators.NOP)
                    .select(Direction.EAST, BlockModelGenerators.Y_ROT_90)
                    .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_180)
                    .select(Direction.WEST, BlockModelGenerators.Y_ROT_270)
            ).with(
                PropertyDispatch.modify(BlockStateProperties.ATTACH_FACE)
                    .select(AttachFace.FLOOR, BlockModelGenerators.NOP)
                    .select(AttachFace.WALL, BlockModelGenerators.X_ROT_90)
                    .select(AttachFace.CEILING, BlockModelGenerators.X_ROT_180)
            )
        )
    }
    private static createInvisibleBlock(BlockModelGenerators blockModels, Block block, ModelTemplate template, TextureMapping mapping) {
        blockModels.blockStateOutput.accept(
                BlockModelDefinitionGenerator
        )
    }
}
