package common.beatback.datagen

import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.common.data.LanguageProvider

class LangProvider extends LanguageProvider { // TODO: fix ordering
    LangProvider(PackOutput output) {
        super(output, HelperFunctions.BUNDLE_ID, "en_us")
    }

    @Override
    protected void addTranslations() {
        this.add("itemGroup.${HelperFunctions.BUNDLE_ID}.beatback_creative_tab", "Beatback")
        this.add("itemGroup.search", "Search Items §c(P.S. Blocks and items outside of the \"Beatback\" tab have not been tested)§r")

        this.add("key.category.${HelperFunctions.BUNDLE_ID}.play_and_build_mode", "Play & Build Mode")
        this.add("key.category.${HelperFunctions.BUNDLE_ID}.play_mode", "Play Mode")
        this.add("key.category.${HelperFunctions.BUNDLE_ID}.build_mode", "Build Mode")

        this.add("key.left", "Strafe/Walk Left")
        this.add("key.right", "Strafe/Walk Right")
        this.add("key.foundryengine.editor", "Toggle Foundry Engine Editor")
        this.add("key.foundryengine.menu_bar", "Toggle Foundry Engine Menu Bar")

        this.add("effortlessbuilding.action.open_modifier_settings", "§cModifier functionality has been disabled in Beatback§r")
        this.add("key.effortlessbuilding.hud.desc", "")

        BuiltInRegistries.BLOCK.findAll {BuiltInRegistries.BLOCK.getKey(it).namespace == HelperFunctions.BUNDLE_ID}.forEach { Block it ->
            this.add(it, prettify(BuiltInRegistries.BLOCK.getKey(it).path))
        }
        BuiltInRegistries.ITEM.findAll {BuiltInRegistries.ITEM.getKey(it).namespace == HelperFunctions.BUNDLE_ID}.forEach { Item it ->
            this.add(it, prettify(BuiltInRegistries.ITEM.getKey(it).path))
        }

        KeybindRegistry.KEYBINDS.keySet().forEach {
            this.add("key.${HelperFunctions.BUNDLE_ID}.${it}", prettify(it))
        }
    }

    static String prettify(String str) {
        return str.replaceAll("_", " ").split(" ").collect {i -> i.capitalize()
            .replace("Fov", "FOV")
            .replace("Bpm", "BPM")
            .replace("Sfx", "SFX")
        }.join(" ")
    }
}
