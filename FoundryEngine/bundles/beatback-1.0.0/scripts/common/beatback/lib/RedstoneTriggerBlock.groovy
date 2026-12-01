package common.beatback.lib

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Property

class RedstoneTriggerBlock extends Block {
    RedstoneTriggerBlock(Properties properties) {
        super(properties)
        this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.POWERED, false))
    }

    @Override
    boolean isSignalSource(BlockState state) {
        return true
    }
    @Override
    int getSignal(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        Direction direction
    ) {
        return (
            state.getValue(BlockStateProperties.POWERED) ?
                15 :
                0
        )
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateBuilder) {
        stateBuilder.add(new Property[]{BlockStateProperties.POWERED})
    }
}
