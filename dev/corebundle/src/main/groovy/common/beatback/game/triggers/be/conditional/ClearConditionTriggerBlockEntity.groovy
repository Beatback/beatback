package common.beatback.game.triggers.be.conditional

import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState

class ClearConditionTriggerBlockEntity extends AbstractConditionalTriggerBlockEntity {
    ClearConditionTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("clear_condition_trigger_entity"), pos, state)
    }

    @Override
    Boolean check(ServerPlayer player) {
        return true
    }
    @Override
    Boolean affectedByCondition() {
        return false
    }
}
