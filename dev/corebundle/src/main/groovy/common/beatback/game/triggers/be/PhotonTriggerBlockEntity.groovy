package common.beatback.game.triggers.be

import com.lowdragmc.photon.client.fx.BlockEffectExecutor
import com.lowdragmc.photon.client.fx.FXHelper
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import net.minecraft.core.BlockPos
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class PhotonTriggerBlockEntity extends AbstractTriggerBlockEntity {
    private String effect = ""
    private Boolean remove = false
    private Integer x = 0
    private Integer y = 0
    private Integer z = 0

    PhotonTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("photon_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)

        this.effect = input.getStringOr("effect", "")
        this.remove = Boolean.parseBoolean(input.getStringOr("note", "false"))
        this.x = Integer.parseInt(input.getStringOr("x", "0"))
        this.y = Integer.parseInt(input.getStringOr("y", "0"))
        this.z = Integer.parseInt(input.getStringOr("z", "0"))
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)

        output.putString("effect", this.effect)
        output.putString("remove", String.valueOf(this.remove))
        output.putString("x", String.valueOf(this.x))
        output.putString("y", String.valueOf(this.y))
        output.putString("z", String.valueOf(this.z))
    }

    @Override
    void trigger(ServerPlayer player) {
        def pos = new BlockPos(this.x, this.y, this.z)
        if (this.remove) {
            BlockEffectExecutor.CACHE.removeAll {it.getKey() == pos}
            return
        }

        def effect = new BlockEffectExecutor(FXHelper.getFX(Identifier.parse(this.effect)), player.level(), pos)
        effect.start()
    }
}
