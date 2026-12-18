package common.beatback.game.triggers.be

import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.registry.SoundRegistry
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.core.BlockPos
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class SfxTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private String sfx = ""

    SfxTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("sfx_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        this.sfx = input.getStringOr("sfx", "")
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        output.putString("sfx", this.sfx)
    }

    @Override
    void trigger(ServerPlayer player) {
        def mc = Minecraft.getInstance()
        mc.soundManager.play(SimpleSoundInstance.forUI(
            SoundEvent.createVariableRangeEvent(Identifier.parse(this.sfx)),
            1
        ))
    }
}
