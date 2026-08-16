package common.beatback.registry

import common.beatback.game.triggers.be.InventoryTriggerBlockEntity
import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.FoundryEngineMod
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.core.registries.Registries
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import net.neoforged.neoforge.network.IContainerFactory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

class MenuRegistry implements BundleEntrypoint {
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, HelperFunctions.BUNDLE_ID)

    static final DeferredHolder<MenuType<?>, MenuType<InventoryTriggerBlockEntity.InventoryTriggerMenu>> INVENTORY_TRIGGER =
            registerMenuType("inventory_trigger_menu", InventoryTriggerBlockEntity.InventoryTriggerMenu::new)

    private static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENUS.register(name, () -> IMenuTypeExtension.create(factory))
    }

    @Override
    void onLoad() {
        BundleEvents.registry {
            MENUS.register(FoundryEngineMod.modBus)
        }
    }
    @Override
    void onUnload() {}
}
