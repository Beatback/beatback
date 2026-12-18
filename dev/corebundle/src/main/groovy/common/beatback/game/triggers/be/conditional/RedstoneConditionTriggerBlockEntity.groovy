package common.beatback.game.triggers.be.conditional

import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class RedstoneConditionTriggerBlockEntity extends AbstractConditionalTriggerBlockEntity {
    private Integer mode = 0

    static enum Mode {
        REDSTONE_AND_PASSBY,
        REDSTONE_ONLY,
        REDSTONE_ONLY_MULTI_ACTIVATE
    }

    RedstoneConditionTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("redstone_condition_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        this.mode = Integer.parseInt(input.getStringOr("mode", "0"))
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        output.putString("mode", String.valueOf(this.mode))
    }

    @Override
    Boolean check(ServerPlayer player) {
        return (
            this.getMode() == Mode.REDSTONE_AND_PASSBY &&
            this.level.hasNeighborSignal(this.blockPos)
        )
    }
    Mode getMode() {
        return Mode.values()[this.mode]
    }
}
