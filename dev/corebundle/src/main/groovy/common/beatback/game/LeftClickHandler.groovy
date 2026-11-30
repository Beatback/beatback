package common.beatback.game

import common.beatback.levels.LevelCreator
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.event.common.BlockEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.aminoglycoside.modernmarkings.block.ModBlocks
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.TagKey

class LeftClickHandler implements BundleEntrypoint {
    @Override
    void onLoad() {
        final def CLIENT = Minecraft.getInstance()
        final def GLASS_BLOCK_TAG = TagKey.create(Registries.BLOCK, Common.id("c", "glass_blocks"))

        BlockEvents.leftClicked {
            def state = it.level.getBlockState(it.pos)
            if (BeatbackData.INSTANCE.buildMode) {
                if (
                    it.level instanceof ServerLevel &&
                    ((ServerLevel)it.level) == HelperFunctions.getLevelDim(((ServerLevel)it.level).server) &&
                    it.pos == LevelCreator.ORIGIN_ARROW_POSITION &&
                    state.is(ModBlocks.FLOOR_MARKING_WHITE_ARROW.get())
                ) it.setCanceled(true)
                return
            }
            if (state.isAir()) return
            else if (
                !state.is(GLASS_BLOCK_TAG) ||
                BuiltInRegistries.ITEM.getKey(it.entity.getItemInHand(it.hand).item).toString() != "beatback:pickaxe"
            ) {
                it.setCanceled(true)
                return
            }

            BeatbackData.INSTANCE.breakingBlocks = true // TODO: reset breakingBlock if haven't broken glass in X ticks (20? 40?)
        }
        ClientEvents.tick {
            if (
                CLIENT != null &&
                !CLIENT.options.keyAttack.isDown()
            ) BeatbackData.INSTANCE.breakingBlocks = false
        }
    }

    @Override
    void onUnload() {}
}
