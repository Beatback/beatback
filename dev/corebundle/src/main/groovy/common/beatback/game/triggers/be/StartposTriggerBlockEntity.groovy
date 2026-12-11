package common.beatback.game.triggers.be

import common.beatback.game.triggers.TriggerBuildHandler
import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

class StartposTriggerBlockEntity extends BlockEntity {
    StartposTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("startpos_trigger_entity"), pos, state)
    }

    @Override
    void onLoad() {
        super.onLoad()
        TriggerBuildHandler.registerTrigger(this.blockState, this.blockPos, true)
    }
    @Override
    void setRemoved() {
        super.setRemoved()
        TriggerBuildHandler.unregisterTrigger(this.blockPos, true)
    }
}
