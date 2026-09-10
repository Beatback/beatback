package common.beatback.registry

import common.beatback.game.triggers.be.InventoryTriggerBlockEntity
import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.builder.menu.MenuBuilder
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint

class MenuAndScreenRegistry implements BundleEntrypoint {

    static final MenuBuilder<InventoryTriggerBlockEntity.InventoryTriggerMenu> INVENTORY_TRIGGER_MENU =
            MenuBuilder.<InventoryTriggerBlockEntity.InventoryTriggerMenu> create(
                    Common.id(HelperFunctions.BUNDLE_ID, "inventory_trigger_menu")
            )
                    .containerFactory { type, containerId, inventory, extraData ->
                        def pos = extraData.readBlockPos()
                        def level = inventory.player.level()
                        def be = level.getBlockEntity(pos) as InventoryTriggerBlockEntity
                        return new InventoryTriggerBlockEntity.InventoryTriggerMenu(containerId, inventory, be)
                    }
                    .screen(InventoryTriggerBlockEntity.InventoryTriggerScreen::new)

    @Override
    void onLoad() {
        BundleEvents.registry {
            it.menus(INVENTORY_TRIGGER_MENU)
        }
    }

    @Override
    void onUnload() {}
}