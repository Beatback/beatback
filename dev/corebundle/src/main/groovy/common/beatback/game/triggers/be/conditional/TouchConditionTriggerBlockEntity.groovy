package common.beatback.game.triggers.be.conditional

import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState

class TouchConditionTriggerBlockEntity extends AbstractConditionalTriggerBlockEntity {
    TouchConditionTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("touch_condition_trigger_entity"), pos, state)
    }

    @Override
    Boolean check(ServerPlayer player) {
        return (
            player.blockPosition() == this.blockPos ||
            player.blockPosition().above() == this.blockPos
        )
    }
}
