package common.beatback.game.triggers.be

import common.beatback.game.PercentageHandler
import common.beatback.game.PracticeHandler
import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.registry.SoundRegistry
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.block.state.BlockState

class WinTriggerBlockEntity extends AbstractTriggerBlockEntity {
    WinTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("win_trigger_entity"), pos, state)
    }

    @Override
    void trigger(ServerPlayer player) {
        BeatbackData.INSTANCE.won = true
        player.level().playSound(
            null,
            player.blockPosition(),
            SoundEvent.createVariableRangeEvent(SoundRegistry.WIN_SOUND_ID),
            SoundSource.UI
        )

        def screen = "win_screen${VariableHandler.getVariable(PracticeHandler.IN_SAFE_MODE_FM_VARIABLE_NAME).value == "1" ? ".safe_mode" : ""}"
        HelperFunctions.openFmGui(player, screen)
        HelperFunctions.openFmGui(null, screen)

        PercentageHandler.writePercentageRecord(LevelLoader.currentlyOpenedLevel, 100)
    }
}
