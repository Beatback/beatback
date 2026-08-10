package common.beatback.game.triggers.be

import common.beatback.lib.HelperFunctions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler
import net.neoforged.neoforge.transfer.item.ItemUtil

class InventoryTriggerBlockEntity extends AbstractTriggerBlockEntity {
    final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(9) {
        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return 1
        }
    }

    InventoryTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("inventory_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        inventory.deserialize(input)
    }
    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        inventory.serialize(output)
    }

    @Override
    void trigger(ServerPlayer player) {
        for (def i = 0; i < inventory.size(); i++) {
            ItemStack stack = ItemUtil.getStack(inventory, i)
            player.inventory.setItem(i, stack)
        }
    }
}
