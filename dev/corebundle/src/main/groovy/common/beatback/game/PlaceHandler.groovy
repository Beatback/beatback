package common.beatback.game

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.event.common.BlockEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.SlabBlock

class PlaceHandler implements BundleEntrypoint {
    @Override
    void onLoad() {
        final def COLOR_BLOCK_ITEM_TAG = TagKey.create(Registries.ITEM, HelperFunctions.id("color_block_items"))
        final def EMPTY_BLOCK_TAG = TagKey.create(Registries.BLOCK, HelperFunctions.id("empty_blocks"))
        final def EMPTY_SLAB_BLOCK_TAG = TagKey.create(Registries.BLOCK, HelperFunctions.id("empty_slab_blocks"))

        BlockEvents.rightClicked {
            def state = it.level.getBlockState(it.pos)

            def itemColor = BuiltInRegistries.ITEM.getKey(it.itemStack.item).path.replace("_block_item", "")
            def blockColor = BuiltInRegistries.BLOCK.getKey(state.block).path.replace("_empty_block", "").replace("_empty_slab_block", "")

            if (
                it.pos == it.entity.blockPosition() || it.pos == it.entity.blockPosition().offset(0, 1, 0) ||
                !it.itemStack.is(COLOR_BLOCK_ITEM_TAG) ||
                itemColor != blockColor
            ) return

            if (state.is(EMPTY_BLOCK_TAG)) it.level.setBlock(it.pos, BuiltInRegistries.BLOCK.getValue(HelperFunctions.id(itemColor + "_block")).defaultBlockState(), 3)
            else if (state.is(EMPTY_SLAB_BLOCK_TAG)) it.level.setBlock(
                it.pos,
                BuiltInRegistries.BLOCK.getValue(HelperFunctions.id(itemColor + "_slab_block")).defaultBlockState().setValue(SlabBlock.TYPE, state.getValue(SlabBlock.TYPE)),
                3
            )
            else return

            it.entity.swing(it.hand)
            Minecraft.getInstance().options.keyUse.setDown(false)
        }
    }

    @Override
    void onUnload() {}
}
