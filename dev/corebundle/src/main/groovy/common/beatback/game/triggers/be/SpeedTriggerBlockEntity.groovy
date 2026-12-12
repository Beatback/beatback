package common.beatback.game.triggers.be

import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class SpeedTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private Double bpm = 0
    private Integer note = 0

    SpeedTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("speed_trigger_entity"), pos, state)
        this.bpm = BeatbackData.INSTANCE.prevSetBPM
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)

        this.bpm = Double.parseDouble(input.getStringOr("bpm", "0"))
        this.note = Integer.parseInt(input.getStringOr("note", "0"))
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)

        output.putString("bpm", String.valueOf(this.bpm))
        output.putString("note", String.valueOf(this.note))
    }

    @Override
    void trigger(ServerPlayer player) {
        BeatbackData.INSTANCE.speed = (this.bpm / 60) * this.note
    }
    @Override
    Boolean affectedByCondition() {
        return false
    }
    
    Double getBlocksPerTick() {
        return (((this.bpm / 60) * this.note) / 20) / 2
    }
    Integer getNote() {
        return this.note
    }
}
