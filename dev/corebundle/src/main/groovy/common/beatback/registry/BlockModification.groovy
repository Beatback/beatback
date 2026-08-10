package common.beatback.registry

import de.luckymcdev.foundryengine.common.event.BlockEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey

class BlockModification implements BundleEntrypoint {
    @Override
    void onLoad() {
        final def GLASS_BLOCK_TAG = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "glass_blocks")) // TODO: fix

        BlockEvents.modification {
            if (!BuiltInRegistries.BLOCK.getKey(it.block).path.endsWith("_stained_glass")) return // TODO: replace with tags if possible
            it.lightEmission(15)
        }
    }

    @Override
    void onUnload() {}
}
