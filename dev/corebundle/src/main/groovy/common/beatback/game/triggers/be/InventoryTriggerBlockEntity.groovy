package common.beatback.game.triggers.be

import common.beatback.game.triggers.TriggerBuildHandler
import common.beatback.lib.HelperFunctions
import common.beatback.registry.BlockAndItemRegistry
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.BlockPos
import net.minecraft.core.NonNullList
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey
import net.minecraft.world.Container
import net.minecraft.world.ContainerHelper
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class InventoryTriggerBlockEntity extends AbstractTriggerBlockEntity implements MenuProvider, Container { // TODO: figure out how to make the items stack
    NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY)

    InventoryTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(HelperFunctions.getBlockEntityTypeByName("inventory_trigger_entity"), pos, state)
    }

    @Override
    void loadAdditional(ValueInput input) {
        super.loadAdditional(input)
        ContainerHelper.loadAllItems(input, this.items)
    }

    @Override
    void saveAdditional(ValueOutput output) {
        super.saveAdditional(output)
        ContainerHelper.saveAllItems(output, this.items)
    }

    @Override
    void trigger(ServerPlayer player) {
        for (def i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i)

            if (
                stack.item instanceof BlockItem &&
//                ((BlockItem)(stack.item)).block.is(COLOR_BLOCK_TAG) // no, I don't know why this doesnt work
                ((BlockItem)(stack.item)).block.builtInRegistryHolder().tags().toList().find {it.location().toString() == "${HelperFunctions.BUNDLE_ID}:color_blocks"} != null
            ) {
                def newId = BuiltInRegistries.ITEM.getKey(stack.item).path.replace("_block", "_block_item")
                stack = HelperFunctions.getItemByName(newId).getDefaultInstance()
            }

            player.inventory.setItem(i, stack)
        }
    }

    @Override
    Component getDisplayName() {
        return Component.translatable("block.${HelperFunctions.BUNDLE_ID}.inventory_trigger")
    }

    @Override
    AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new InventoryTriggerMenu(i, inventory, this)
    }

    @Override
    int getContainerSize() {
        return 9
    }

    @Override
    boolean isEmpty() {
        return items.isEmpty()
    }

    @Override
    ItemStack getItem(int i) {
        return items.get(i)
    }

    @Override
    ItemStack removeItem(int i, int c) {
        return ContainerHelper.removeItem(items, i, c)
    }

    @Override
    ItemStack removeItemNoUpdate(int i) {
        return ContainerHelper.takeItem(items, i)
    }

    @Override
    void setItem(int i, ItemStack stack) {
        def newStack = stack.copy()
//        newStack.setCount(1)
        items.set(i, newStack)
    }

    @Override
    boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player)
    }

    @Override
    void clearContent() {
        items.clear()
    }

    @Override
    void preRemoveSideEffects(BlockPos pos, BlockState state) {}

    static class InventoryTriggerMenu extends AbstractContainerMenu {
        InventoryTriggerBlockEntity blockEntity
        Level level

        InventoryTriggerMenu(int containerId, Inventory inv, InventoryTriggerBlockEntity entity) {
            super(HelperFunctions.getRegistryValueByName(BuiltInRegistries.MENU, "inventory_trigger_menu"), containerId)

            blockEntity = entity
            level = inv.player.level()

            for (int i = 0; i < 9; ++i) {
                this.addSlot(new Slot(blockEntity, i, 8 + i * 18, 18))
            }
            this.addStandardInventorySlots(inv, 8, 51)
        }

        @Override
        ItemStack quickMoveStack(Player player, int i) {
            return blockEntity.removeItem(i, blockEntity.getItem(i).count())
        }
        @Override
        boolean stillValid(Player player) {
            return stillValid(
                ContainerLevelAccess.create(level, blockEntity.blockPos),
                player,
                HelperFunctions.getBlockByName("inventory_trigger")
            )
        }

        @Override
        void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) { // TODO: fix
            ItemStack carried = this.getCarried()
            boolean inFilter = slotIndex >= 0 && slotIndex < 9

            if (
                containerInput != ContainerInput.PICKUP ||
                !inFilter
            ) {
//                println(containerInput)
//                println(slotIndex)

                if (
                    containerInput != ContainerInput.THROW &&
                    (
                        !inFilter || containerInput != ContainerInput.QUICK_CRAFT
                    )
                ) super.clicked(slotIndex, buttonNum, containerInput, player)
                return
            }

            Slot slot = this.getSlot(slotIndex)
            ItemStack slotItem = carried.copy()
//            slotItem.setCount(1)
            slot.set(slotItem)
            slot.setChanged()
        }
        @Override
        boolean canDragTo(Slot slot) {
            return slot.index < 0 || slot.index >= 9
        }
        @Override
        boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
            return target.index < 0 || target.index >= 9
        }
    }

    static class InventoryTriggerScreen extends AbstractContainerScreen<InventoryTriggerMenu> {
        InventoryTriggerScreen(InventoryTriggerMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title, 176, 133)
            this.inventoryLabelY = this.imageHeight - 94
        }

        @Override
        void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            super.extractBackground(graphics, mouseX, mouseY, a)
            def xo = (this.width - this.imageWidth) / 2
            def yo = (this.height - this.imageHeight) / 2
            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                HelperFunctions.id("textures/gui/inventory_trigger_gui.png"),
                (int) xo,
                (int) yo,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                256,
                256
            )
        }
    }
}