package common.beatback.game

import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.event.BlockEvents
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey

class LeftClickHandler implements BundleEntrypoint {
    @Override
    void onLoad() {
        final def CLIENT = Minecraft.getInstance()
        final def GLASS_BLOCK_TAG = TagKey.create(Registries.BLOCK, Common.id("c", "glass_blocks"))

        BlockEvents.leftClicked {
            def state = it.level.getBlockState(it.pos)
            if (BeatbackData.INSTANCE.buildMode || state.isAir()) return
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
