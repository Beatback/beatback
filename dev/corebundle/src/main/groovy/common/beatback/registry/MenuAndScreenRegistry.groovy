package common.beatback.registry

import common.beatback.game.triggers.be.InventoryTriggerBlockEntity
import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.FoundryEngineMod
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.builder.item.ItemBuilder
import de.luckymcdev.foundryengine.common.builder.menu.MenuBuilder
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import net.neoforged.neoforge.network.IContainerFactory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

class MenuAndScreenRegistry implements BundleEntrypoint {
    static def inventoryTriggerMenu = MenuBuilder.create(Common.id(HelperFunctions.BUNDLE_ID, "inventory_trigger_menu")).extraFactory {containerId, inventory, extra ->
        return new InventoryTriggerBlockEntity.InventoryTriggerMenu(
            containerId,
            inventory,
            (InventoryTriggerBlockEntity)(HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer).getBlockEntity(extra.readBlockPos()))
        )
    }

    @Override
    void onLoad() {
        BundleEvents.registry {
            it.menus(
                inventoryTriggerMenu
            )
        }

        FoundryEngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        FoundryEngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onRegisterMenuScreensEvent(RegisterMenuScreensEvent it) {
        it.register(HelperFunctions.getRegistryValueByName(BuiltInRegistries.MENU, "inventory_trigger_menu"), InventoryTriggerBlockEntity.InventoryTriggerScreen::new)
    }
}
