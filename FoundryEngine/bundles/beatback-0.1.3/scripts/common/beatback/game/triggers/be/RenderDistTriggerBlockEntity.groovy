package common.beatback.game.triggers.be

import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.options.VideoSettingsScreen
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class RenderDistTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private Integer dist = LevelLoader.DEFAULT_PLAY_RENDER_DIST

    RenderDistTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("render_distance_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        this.dist = Integer.parseInt(input.getStringOr("dist", String.valueOf(LevelLoader.DEFAULT_PLAY_RENDER_DIST)))
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        output.putString("dist", String.valueOf(this.dist))
    }

    @Override
    void trigger(ServerPlayer player) {
        def mc = Minecraft.getInstance()
        mc.execute {
            mc.options.renderDistance().set(this.dist)
        }
    }
}
