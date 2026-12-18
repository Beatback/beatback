package common.beatback.game.triggers.be.conditional

import common.beatback.game.triggers.TriggerBuildHandler
import common.beatback.game.triggers.be.AbstractTriggerBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

abstract class AbstractConditionalTriggerBlockEntity extends AbstractTriggerBlockEntity {
    AbstractConditionalTriggerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state)
    }

    @Override
    void trigger(ServerPlayer player) {}
    abstract Boolean check(ServerPlayer player)
}