package common.beatback.game.triggers.be

import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState

class WinTriggerBlockEntity extends AbstractTriggerBlockEntity {
    WinTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("win_trigger_entity"), pos, state)
    }

    @Override
    void trigger(ServerPlayer player) {
        BeatbackData.INSTANCE.won = true
        HelperFunctions.openFmGui(player, "win_screen")
        HelperFunctions.openFmGui(null, "win_screen")
    }
}
