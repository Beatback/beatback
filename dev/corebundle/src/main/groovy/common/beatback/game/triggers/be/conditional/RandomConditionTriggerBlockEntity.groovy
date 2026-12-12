package common.beatback.game.triggers.be.conditional


import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class RandomConditionTriggerBlockEntity extends AbstractConditionalTriggerBlockEntity {
    private Integer percentage = 1000

    RandomConditionTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("random_condition_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        this.percentage = Integer.parseInt(input.getStringOr("percentage", "1000"))
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        output.putString("percentage", String.valueOf(this.percentage))
    }

    @Override
    Boolean check(ServerPlayer player) {
        return Math.random() < (this.percentage / 1000) // Yes 1000 not 100, this is because fancy menu is stinky and stupid and does not allow me to round to thenths by default
    }
}
