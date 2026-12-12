package common.beatback.game.triggers.be

import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import net.irisshaders.iris.Iris
import net.irisshaders.iris.api.v0.IrisApi
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class ShaderTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private String key = ""
    private String value = ""

    ShaderTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("shader_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)

        this.key = input.getStringOr("key", "")
        this.value = input.getStringOr("value", "")
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)

        output.putString("key", String.valueOf(this.key))
        output.putString("value", String.valueOf(this.value))
    }

    @Override
    void trigger(ServerPlayer player) {
        Minecraft.getInstance().schedule {
            if (!IrisApi.getInstance().config.areShadersEnabled()) return

            Iris.getShaderPackOptionQueue().put(this.key.toUpperCase(), this.value)
            if (LevelLoader.currentlyPlayingSong != null) LevelLoader.currentlyPlayingSong.pause()
            IrisApi.getInstance().config.setShadersEnabledAndApply(true)
            if (LevelLoader.currentlyPlayingSong != null) LevelLoader.currentlyPlayingSong.resume()
        }
    }
}
