package common.beatback.datagen

import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint

class DataGenInit implements BundleEntrypoint {
    @Override
    void onLoad() { // TODO: hide item name when selected + limit inv slots when available
        BundleEvents.dataGen {
            it.addProvider(new ModelProvider(it.generator.packOutput))
            it.addProvider(new LangProvider(it.generator.packOutput))

//            it.addProvider(new BlockTagProvider(it.generator.packOutput, it.lookup))
//            it.addProvider(new ItemTagProvider(it.generator.packOutput, it.lookup))
        }
    }

    @Override
    void onUnload() {}
}
