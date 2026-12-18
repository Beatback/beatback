package common.beatback.game.triggers.be

import common.beatback.game.triggers.TriggerBuildHandler
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

abstract class AbstractTriggerBlockEntity extends BlockEntity {
    AbstractTriggerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state)
    }

    abstract void trigger(ServerPlayer player)

    @Override
    void onLoad() {
        super.onLoad()
        TriggerBuildHandler.registerTrigger(this.blockState, this.blockPos)
    }
    @Override
    void setRemoved() {
        super.setRemoved()
        if (level.isLoaded(this.blockPos)) TriggerBuildHandler.unregisterTrigger(this.blockPos)
    }

    Boolean affectedByCondition() {
        return true
    }
}