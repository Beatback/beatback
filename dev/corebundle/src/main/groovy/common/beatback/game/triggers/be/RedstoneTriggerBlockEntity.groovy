package common.beatback.game.triggers.be

import common.beatback.lib.HelperFunctions
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.commands.data.BlockDataAccessor
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.LeverBlock
import net.minecraft.world.level.block.RedstoneTorchBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class RedstoneTriggerBlockEntity extends AbstractTriggerBlockEntity {
    RedstoneTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("redstone_trigger_entity"), pos, state)
    }

    @Override
    void trigger(ServerPlayer player) {
        def chunk = player.level().getChunkAt(blockPos)
        player.level().setChunkForced(chunk.pos.x(), chunk.pos.z(), true)

        player.level().server.execute {
            def block = HelperFunctions.getBlockByName("activated_redstone_trigger")
            this.level.setBlock(this.blockPos, block.defaultBlockState(), 3)
            this.level.updateNeighborsAt(this.blockPos, block)
        }
    }
}
