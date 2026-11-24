package common.beatback.game.triggers.be

import common.beatback.game.PlayerHandler
import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class FovTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private Integer fov = PlayerHandler.DEFAULT_PLAY_FOV

    FovTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("fov_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        this.fov = Integer.parseInt(input.getStringOr("fov", String.valueOf(PlayerHandler.DEFAULT_PLAY_FOV)))
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        output.putString("fov", String.valueOf(this.fov))
    }

    @Override
    void trigger(ServerPlayer player) {
        PlayerHandler.fov.set(
            this.fov,
            player.blockZ == 0 ? 0 : (int) Math.ceil(Math.abs(PlayerHandler.fov.val - this.fov) / PlayerHandler.FOV_SPEED)
        )
    }
}
