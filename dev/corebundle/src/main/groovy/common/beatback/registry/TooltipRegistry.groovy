package common.beatback.registry

import common.beatback.game.EntityHandler
import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.aminoglycoside.modernmarkings.block.ModBlocks
import net.aminoglycoside.modernmarkings.item.ModItems
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.Identifier
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.LevelResource
import net.neoforged.neoforge.client.event.RenderTooltipEvent
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent
import qouteall.imm_ptl.peripheral.PortalHelperItem
import qouteall.imm_ptl.peripheral.wand.PortalWandItem

import javax.swing.text.html.parser.Entity

class TooltipRegistry implements BundleEntrypoint {
    @Override
    void onLoad() {
        BundleEvents.custom(ItemTooltipEvent.class, {
            def item = it.itemStack.item
            def block = null
            if (item instanceof BlockItem) block = ((BlockItem)item).block

            if (Minecraft.getInstance().options.advancedItemTooltips) it.toolTip.add(1, Component.empty())

            if (item == HelperFunctions.getItemByName("pickaxe")) {
                addTooltip(it.toolTip, [
                    Component.literal("When given to the player,").withStyle(ChatFormatting.GRAY),
                    Component.literal("allows them to break glass").withStyle(ChatFormatting.GRAY),
                    Component.literal("blocks when held in hand.").withStyle(ChatFormatting.GRAY),
                ])
            }
            else if (item == HelperFunctions.getItemByName("sword")) {
                addTooltip(it.toolTip, [
                    Component.literal("When given to the player,").withStyle(ChatFormatting.GRAY),
                    Component.literal("allows them to kill mobs").withStyle(ChatFormatting.GRAY),
                    Component.literal("when held in hand. Mobs").withStyle(ChatFormatting.GRAY),
                    Component.literal("are killed with one hit.").withStyle(ChatFormatting.GRAY)
                ])
            }
            else if (item == Items.WOODEN_AXE) {
                addTooltip(it.toolTip, [
                    Component.literal("A WorldEdit selection tool.").withStyle(ChatFormatting.GRAY),
                    Component.empty(),
                    Component.literal("You probably don't want to").withStyle(ChatFormatting.RED),
                    Component.literal("give this to the player.").withStyle(ChatFormatting.RED)
                ])
            }

            if (EntityHandler.ALLOWED_ENTITIES.collect({BuiltInRegistries.ITEM.getValue(
                Identifier.parse(it + "_spawn_egg")
            )}).find {item == it} != null || item == Items.ARMOR_STAND) {
                addTooltip(it.toolTip, [
                    Component.literal("Will kill the player when passing by.").withStyle(ChatFormatting.GRAY),
                    Component.empty(),
                    Component.literal("This mob has been marked as").withStyle(ChatFormatting.BLUE),
                    Component.literal("\"allowed\". Thus its AI").withStyle(ChatFormatting.BLUE),
                    Component.literal("(if it had one) has been disabled,").withStyle(ChatFormatting.BLUE),
                    Component.literal("and it will no longer despawn.").withStyle(ChatFormatting.BLUE),
                ])
            }
            if (BuiltInRegistries.ITEM.getKey(item).namespace == "immersive_portals" || item == Items.FLINT_AND_STEEL) {
                if (
                    item instanceof PortalWandItem ||
                    item instanceof PortalHelperItem
                ) {
                    addTooltip(it.toolTip, [
                        Component.literal("Portals are only").withStyle(ChatFormatting.RED),
                        Component.literal("recommended to be").withStyle(ChatFormatting.RED),
                        Component.literal("created in the spots").withStyle(ChatFormatting.RED),
                        Component.literal("where the player can't").withStyle(ChatFormatting.RED),
                        Component.literal("reach them or when by").withStyle(ChatFormatting.RED),
                        Component.literal("entering the portal, only").withStyle(ChatFormatting.RED),
                        Component.literal("player's X and/or Y coordinates").withStyle(ChatFormatting.RED),
                        Component.literal("will be changed and no").withStyle(ChatFormatting.RED),
                        Component.literal("rotation will be applied.").withStyle(ChatFormatting.RED),
                        Component.literal("Otherwise, effects may vary").withStyle(ChatFormatting.RED),
                        Component.literal("from the percentage bar").withStyle(ChatFormatting.RED),
                        Component.literal("displaying incorrectly to").withStyle(ChatFormatting.RED),
                        Component.literal("the game crashing!").withStyle(ChatFormatting.RED),
                    ])
                }

                addTooltip(it.toolTip, [
                    Component.literal("Immersive portals abuse").withStyle(ChatFormatting.RED),
                    Component.literal("may lead to poor performance!").withStyle(ChatFormatting.RED)
                ])
            }

            if (block == null) return

            if (!doesBlockHaveTag(block, "color_blocks")) {
                addTooltip(it.toolTip, [
                    Component.literal("Do not give this block to the player").withStyle(ChatFormatting.RED),
                    Component.literal("with the inventory trigger,").withStyle(ChatFormatting.RED),
                    Component.literal("unless you are fine with it").withStyle(ChatFormatting.RED),
                    Component.literal("being single use and").withStyle(ChatFormatting.RED),
                    Component.literal("the player being").withStyle(ChatFormatting.RED),
                    Component.literal("to place it anywhere!").withStyle(ChatFormatting.RED)
                ])
            } else {
                addTooltip(it.toolTip, [
                    Component.literal("A simple building block.").withStyle(ChatFormatting.GRAY),
                    Component.empty(),
                    Component.literal("When given to the player").withStyle(ChatFormatting.BLUE),
                    Component.literal("with the inventory trigger,").withStyle(ChatFormatting.BLUE),
                    Component.literal("this blocks turns into it's").withStyle(ChatFormatting.BLUE),
                    Component.literal("item form, becoming multi-use").withStyle(ChatFormatting.BLUE),
                    Component.literal("and only being able to").withStyle(ChatFormatting.BLUE),
                    Component.literal("be placed in place of").withStyle(ChatFormatting.BLUE),
                    Component.literal("the empty colored blocks.").withStyle(ChatFormatting.BLUE)
                ])
            }

            if (block.builtInRegistryHolder().tags().find {it.location() == Tags.Blocks.GLASS_BLOCKS.location()}) {
                addTooltip(it.toolTip, [
                    Component.literal("A simple breakable block.").withStyle(ChatFormatting.GRAY),
                    Component.literal("Can be destroyed by the").withStyle(ChatFormatting.GRAY),
                    Component.literal("player if they are holding").withStyle(ChatFormatting.GRAY),
                    Component.literal("a pickaxe.").withStyle(ChatFormatting.GRAY)
                ])
            }
            if (doesBlockHaveTag(block, "empty_blocks")) {
                addTooltip(it.toolTip, [
                    Component.literal("A block in place of which").withStyle(ChatFormatting.GRAY),
                    Component.literal("a player is able to place").withStyle(ChatFormatting.GRAY),
                    Component.literal("a regular colored block.").withStyle(ChatFormatting.GRAY),
                ])
            }
            if (doesBlockHaveTag(block, "slab_blocks")) {
                addTooltip(it.toolTip, [
                    Component.literal("A simple building half-block.").withStyle(ChatFormatting.GRAY)
                ])
            }
            if (doesBlockHaveTag(block, "empty_slab_blocks")) {
                addTooltip(it.toolTip, [
                    Component.literal("A half-block which a player").withStyle(ChatFormatting.GRAY),
                    Component.literal("is able to fill with").withStyle(ChatFormatting.GRAY),
                    Component.literal("a regular colored block,").withStyle(ChatFormatting.GRAY),
                    Component.literal("turning it into a").withStyle(ChatFormatting.GRAY),
                    Component.literal("regular colored slab.").withStyle(ChatFormatting.GRAY)
                ])
            }
            if (doesBlockHaveTag(block, "slope_blocks")) {
                addTooltip(it.toolTip, [
                    Component.literal("A simple stairs block.").withStyle(ChatFormatting.GRAY)
                ])
            }
            if (doesBlockHaveTag(block, "spike_blocks")) {
                addTooltip(it.toolTip, [
                    Component.literal("Kills the player on contact.").withStyle(ChatFormatting.GRAY),
                    Component.empty(),
                    Component.literal("Unlike regular color blocks,").withStyle(ChatFormatting.BLUE),
                    Component.literal("spikes are able to be tilted").withStyle(ChatFormatting.BLUE),
                    Component.literal("into.").withStyle(ChatFormatting.BLUE)
                ])
            }
            if (doesBlockHaveTag(block, "custom_blocks")) {
                def worldPath = HelperFunctions.getSingleplayerServer().getWorldPath(LevelResource.ROOT)
                addTooltip(it.toolTip, [
                    Component.literal("A simple building block").withStyle(ChatFormatting.GRAY),
                    Component.literal("with a custom texture.").withStyle(ChatFormatting.GRAY),
                    Component.empty(),
                    Component.literal("To set the custom texture,").withStyle(ChatFormatting.BLUE),
                    Component.literal("side-load a resource pack").withStyle(ChatFormatting.BLUE),
                    Component.literal("into your level by creating").withStyle(ChatFormatting.BLUE),
                    Component.literal("an unpacked resource pack").withStyle(ChatFormatting.BLUE),
                    Component.literal("as the .minecraft/saves/").withStyle(ChatFormatting.BLUE),
                    Component.literal("${worldPath.iterator().toList()[worldPath.iterator().size() - 2].toString()}/").withStyle(ChatFormatting.BLUE),
                    Component.literal("beatback_data/resourcepack").withStyle(ChatFormatting.BLUE),
                    Component.literal("directory.").withStyle(ChatFormatting.BLUE)
                ])
            }

            if (block == HelperFunctions.getBlockByName("green_pad")) {
                addTooltip(it.toolTip, [
                    Component.empty()
                        .append(
                            Component.literal("Boosts the player")
                                .withStyle(ChatFormatting.GRAY)
                        )
                        .append(
                            Component.literal(" lightly")
                                .withStyle(ChatFormatting.GREEN)
                        ),
                    Component.empty()
                        .append(
                            Component.literal("(~3 blocks)")
                                .withStyle(ChatFormatting.GREEN)
                        )
                        .append(
                            Component.literal(" into the air upon contact.")
                                .withStyle(ChatFormatting.GRAY)
                        ),
                    Component.literal("upon contact.").withStyle(ChatFormatting.GRAY)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("yellow_pad")) {
                addTooltip(it.toolTip, [
                    Component.empty()
                        .append(
                            Component.literal("Boosts the player")
                                .withStyle(ChatFormatting.GRAY)
                        )
                        .append(
                            Component.literal(" decently high")
                                .withStyle(ChatFormatting.YELLOW)
                        ),
                    Component.empty()
                        .append(
                            Component.literal("(~5 blocks)")
                                .withStyle(ChatFormatting.YELLOW)
                        )
                        .append(
                            Component.literal(" into the air upon contact.")
                                .withStyle(ChatFormatting.GRAY)
                        ),
                    Component.literal("upon contact.").withStyle(ChatFormatting.GRAY)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("red_pad")) {
                addTooltip(it.toolTip, [
                    Component.empty()
                        .append(
                            Component.literal("Boosts the player")
                                .withStyle(ChatFormatting.GRAY)
                        )
                        .append(
                            Component.literal(" really high")
                                .withStyle(ChatFormatting.RED)
                        ),
                    Component.empty()
                        .append(
                            Component.literal("(~19 blocks)")
                                .withStyle(ChatFormatting.RED)
                        )
                        .append(
                            Component.literal(" into the air")
                                .withStyle(ChatFormatting.GRAY)
                        ),
                    Component.literal("upon contact.").withStyle(ChatFormatting.GRAY)
                ])
            }

            if (doesBlockHaveTag(block, "trigger_blocks")) {
                // Fixed!
//                addTooltip(it.toolTip, [
//                    Component.literal("Do not place triggers with the").withStyle(ChatFormatting.RED),
//                    Component.literal("/fill command or in any other").withStyle(ChatFormatting.RED),
//                    Component.literal("way either than by hand. It will").withStyle(ChatFormatting.RED),
//                    Component.literal("most likely lead to them not").withStyle(ChatFormatting.RED),
//                    Component.literal("activating after level export.").withStyle(ChatFormatting.RED)
//                ])
            }
            if ([
                "speed",
                "clear_condition"
            ].collect({HelperFunctions.getBlockByName("${it}_trigger")}).contains(block)) {
                addTooltip(it.toolTip, [
                    Component.literal("This trigger is not").withStyle(ChatFormatting.RED),
                    Component.literal("affected by other").withStyle(ChatFormatting.RED),
                    Component.literal("conditional triggers and").withStyle(ChatFormatting.RED),
                    Component.literal("will always activate!").withStyle(ChatFormatting.RED)
                ])
            }
            if (block == HelperFunctions.getBlockByName("win_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Marks the end of the level.").withStyle(ChatFormatting.BLUE),
                    Component.literal("Multiple can be placed in one").withStyle(ChatFormatting.BLUE),
                    Component.literal("but the level will already end").withStyle(ChatFormatting.BLUE),
                    Component.literal("by the first one reached,").withStyle(ChatFormatting.BLUE),
                    Component.literal("making other instances useless.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("startpos_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Marks a start pos in the level.").withStyle(ChatFormatting.BLUE),
                    Component.literal("When exported, the player is able").withStyle(ChatFormatting.BLUE),
                    Component.literal("to switch between startposes with").withStyle(ChatFormatting.BLUE),
                    Component.literal("keybinds set in settings.").withStyle(ChatFormatting.BLUE),
                    Component.literal("Percentage records achieved that").withStyle(ChatFormatting.BLUE),
                    Component.literal("way are not saved and not shown.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("log_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Logs a configured message to the").withStyle(ChatFormatting.BLUE),
                    Component.literal("game's console when passed.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("speed_trigger")) {
                def bpmKey = KeybindRegistry.INSTANCED_KEYBINDS.get("show_bpm_markers").key
                addTooltip(it.toolTip, [
                    Component.literal("Changes the player speed.").withStyle(ChatFormatting.BLUE),
                    Component.empty(),
                    Component.literal("Press F3 + ${bpmKey.displayName.string} to enable").withStyle(ChatFormatting.BLUE),
                    Component.literal("in-world BPM markers for easier").withStyle(ChatFormatting.BLUE),
                    Component.literal("syncing.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("inventory_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Changes the contents of the").withStyle(ChatFormatting.BLUE),
                    Component.literal("player's inventory to the items").withStyle(ChatFormatting.BLUE),
                    Component.literal("placed into this trigger. Each").withStyle(ChatFormatting.BLUE),
                    Component.literal("slot in it representing the").withStyle(ChatFormatting.BLUE),
                    Component.literal("according slot in player's hotbar.").withStyle(ChatFormatting.BLUE),
                ])
            }
            else if (block == HelperFunctions.getBlockByName("redstone_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Starts emitting a redstone").withStyle(ChatFormatting.BLUE),
                    Component.literal("signal of the maximum (15)").withStyle(ChatFormatting.BLUE),
                    Component.literal("strength when activated.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("sfx_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Plays a specified sound").withStyle(ChatFormatting.BLUE),
                    Component.literal("event directly to the").withStyle(ChatFormatting.BLUE),
                    Component.literal("player. If you want to").withStyle(ChatFormatting.BLUE),
                    Component.literal("play a directional sound").withStyle(ChatFormatting.BLUE),
                    Component.literal("instead, please use the").withStyle(ChatFormatting.BLUE),
                    Component.literal("redstone trigger with a").withStyle(ChatFormatting.BLUE),
                    Component.literal("command block using the").withStyle(ChatFormatting.BLUE),
                    Component.literal("/playsound command.").withStyle(ChatFormatting.BLUE),
                ])
            }
            else if (block == HelperFunctions.getBlockByName("fov_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Temporarily changes the player's").withStyle(ChatFormatting.BLUE),
                    Component.literal("FOV setting.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("render_distance_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Temporarily changes the player's").withStyle(ChatFormatting.BLUE),
                    Component.literal("render distance setting.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("shader_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Temporarily changes the a").withStyle(ChatFormatting.BLUE),
                    Component.literal("specified config value of the").withStyle(ChatFormatting.BLUE),
                    Component.literal("shader included with the level.").withStyle(ChatFormatting.BLUE),
                    Component.empty(),
                    Component.literal("Shader trigger abuse may lead").withStyle(ChatFormatting.RED),
                    Component.literal("to song desync!").withStyle(ChatFormatting.RED)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("clear_condition_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Clears the conditions set").withStyle(ChatFormatting.BLUE),
                    Component.literal("by other conditional triggers").withStyle(ChatFormatting.BLUE),
                    Component.literal("above it, making all triggers").withStyle(ChatFormatting.BLUE),
                    Component.literal("below it behave like if they").withStyle(ChatFormatting.BLUE),
                    Component.literal("were in a different column.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("random_condition_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Allows you to specify").withStyle(ChatFormatting.BLUE),
                    Component.literal("a percentage chance of").withStyle(ChatFormatting.BLUE),
                    Component.literal("the triggers below").withStyle(ChatFormatting.BLUE),
                    Component.literal("getting activated.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("touch_condition_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Makes the triggers").withStyle(ChatFormatting.BLUE),
                    Component.literal("below it only trigger").withStyle(ChatFormatting.BLUE),
                    Component.literal("if the player is").withStyle(ChatFormatting.BLUE),
                    Component.literal("\"touching\" this").withStyle(ChatFormatting.BLUE),
                    Component.literal("trigger (the positions").withStyle(ChatFormatting.BLUE),
                    Component.literal("of the player's head").withStyle(ChatFormatting.BLUE),
                    Component.literal("or legs match the position").withStyle(ChatFormatting.BLUE),
                    Component.literal("of the block).").withStyle(ChatFormatting.BLUE),
                    Component.empty(),
                    Component.literal("This is still just a").withStyle(ChatFormatting.RED),
                    Component.literal("conditional trigger!").withStyle(ChatFormatting.RED),
                    Component.literal("It only checks for the").withStyle(ChatFormatting.RED),
                    Component.literal("positions on the first").withStyle(ChatFormatting.RED),
                    Component.literal("pixel of the block. If").withStyle(ChatFormatting.RED),
                    Component.literal("the player slides/drops").withStyle(ChatFormatting.RED),
                    Component.literal("onto it later than that").withStyle(ChatFormatting.RED),
                    Component.literal("the triggers will not get").withStyle(ChatFormatting.RED),
                    Component.literal("activated!").withStyle(ChatFormatting.RED)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("redstone_condition_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Blocks the triggers below").withStyle(ChatFormatting.BLUE),
                    Component.literal("it unless a redstone").withStyle(ChatFormatting.BLUE),
                    Component.literal("signal is received by").withStyle(ChatFormatting.BLUE),
                    Component.literal("this trigger. Depending").withStyle(ChatFormatting.BLUE),
                    Component.literal("on the selected mode,").withStyle(ChatFormatting.BLUE),
                    Component.literal("can also make the triggers").withStyle(ChatFormatting.BLUE),
                    Component.literal("activate immediately").withStyle(ChatFormatting.BLUE),
                    Component.literal("upon the conditional").withStyle(ChatFormatting.BLUE),
                    Component.literal("trigger getting powered.").withStyle(ChatFormatting.BLUE)
                ])
            }
            else if (block == HelperFunctions.getBlockByName("practice_condition_trigger")) {
                addTooltip(it.toolTip, [
                    Component.literal("Only activates the").withStyle(ChatFormatting.BLUE),
                    Component.literal("triggers below it if").withStyle(ChatFormatting.BLUE),
                    Component.literal("the player is in practice").withStyle(ChatFormatting.BLUE),
                    Component.literal("mode during the triggers'").withStyle(ChatFormatting.BLUE),
                    Component.literal("activation.").withStyle(ChatFormatting.BLUE)
                ])
            }

            if (block == ModBlocks.FLOOR_MARKING_WHITE_ARROW.get()) {
                addTooltip(it.toolTip, [
                    Component.literal("This block spawns in new levels").withStyle(ChatFormatting.BLUE),
                    Component.literal("at position (0, 1, 0) as a marking").withStyle(ChatFormatting.BLUE),
                    Component.literal("for the origin point of the player").withStyle(ChatFormatting.BLUE),
                    Component.literal("and the direction they will be going").withStyle(ChatFormatting.BLUE),
                    Component.literal("in. When in that position, the block").withStyle(ChatFormatting.BLUE),
                    Component.literal("will be turned into air when joining").withStyle(ChatFormatting.BLUE),
                    Component.literal("an exported level.").withStyle(ChatFormatting.BLUE)
                ])
            }
            if (ModItems.ITEMS.getEntries().find {it.get() == item} != null) {
                addTooltip(it.toolTip, [
                    Component.literal("A simple decoration decal.").withStyle(ChatFormatting.GRAY)
                ])
            }
        })
    }
    @Override
    void onUnload() {}

    static boolean doesBlockHaveTag(Block block, String tag) {
        return block.builtInRegistryHolder().tags().find {it.location().toString() == "${HelperFunctions.BUNDLE_ID}:${tag}"} != null
    }
    static void addTooltip(List<Component> toolTip, List<Component> extra) {
        toolTip.add(1, Component.empty())
        for (def i = 0; i < extra.size(); i++) {
            toolTip.add(i + 2, extra[i])
        }
    }
}
