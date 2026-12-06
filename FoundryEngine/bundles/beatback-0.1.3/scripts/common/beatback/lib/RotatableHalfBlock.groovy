package common.beatback.lib

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.AttachFace
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

// TODO: make sure the spikes show up correctly after item models are no longer overridden
class RotatableHalfBlock extends FaceAttachedHorizontalDirectionalBlock {
    RotatableHalfBlock(Properties properties) {
        super(properties)

        registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FACE, AttachFace.WALL)
        )
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        def face = state.getValue(FACE)
        VoxelShape box = Block.box(
            0,
            face == AttachFace.CEILING ? 8 : 0,
            0,
            16,
            face == AttachFace.CEILING ? 16 : 8,
            16
        )
        if (face != AttachFace.WALL) return box

        switch (state.getValue(FACING)) {
            case Direction.SOUTH:
                box = Block.box(
                    0,
                    0,
                    0,
                    16,
                    16,
                    8
                )
                break
            case Direction.NORTH:
                box = Block.box(
                    0,
                    0,
                    8,
                    16,
                    16,
                    16
                )
                break
            case Direction.EAST:
                box = Block.box(
                        0,
                        0,
                        0,
                        8,
                        16,
                        16
                )
                break
            case Direction.WEST:
                box = Block.box(
                    8,
                    0,
                    0,
                    16,
                    16,
                    16
                )
                break
        }
        return box
    }
//    @Override
//    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
//        return getShape(state, level, pos, ctx);
//    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(RotatableHalfBlock::new)
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE)
    }
}
