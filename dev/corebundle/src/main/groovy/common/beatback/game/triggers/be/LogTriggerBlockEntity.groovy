package common.beatback.game.triggers.be

import common.beatback.lib.HelperFunctions
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.CommandBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class LogTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private String logString = ""

    LogTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("log_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        this.logString = input.getStringOr("logString", "")
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        output.putString("logString", this.logString)
    }

    @Override
    void trigger(ServerPlayer player) {
        println(logString)
    }
}
