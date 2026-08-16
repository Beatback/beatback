package common.beatback.datagen

import common.beatback.lib.HelperFunctions
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.common.data.LanguageProvider

class LangProvider extends LanguageProvider {
    public LangProvider(PackOutput output) {
        super(output, HelperFunctions.BUNDLE_ID, "en_us")
    }

    @Override
    protected void addTranslations() {
        this.add("itemGroup.beatback.beatback_creative_tab", "Beatback")

        BuiltInRegistries.BLOCK.findAll {BuiltInRegistries.BLOCK.getKey(it).namespace == HelperFunctions.BUNDLE_ID}.forEach { Block it ->
            this.add(it, BuiltInRegistries.BLOCK.getKey(it).path.replaceAll("_", " ").split(" ").collect {i -> i.capitalize()}.join(" "))
        }
        BuiltInRegistries.ITEM.findAll {BuiltInRegistries.ITEM.getKey(it).namespace == HelperFunctions.BUNDLE_ID}.forEach { Item it ->
            this.add(it, BuiltInRegistries.ITEM.getKey(it).path.replaceAll("_", " ").split(" ").collect {i -> i.capitalize()}.join(" "))
        }
    }
}
