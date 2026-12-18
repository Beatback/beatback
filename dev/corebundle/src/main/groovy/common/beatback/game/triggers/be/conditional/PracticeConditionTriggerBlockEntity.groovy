package common.beatback.game.triggers.be.conditional

import common.beatback.game.PracticeHandler
import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState

class PracticeConditionTriggerBlockEntity extends AbstractConditionalTriggerBlockEntity {
    PracticeConditionTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("practice_condition_trigger_entity"), pos, state)
    }

    @Override
    Boolean check(ServerPlayer player) {
        return PracticeHandler.inPractice
    }
}
