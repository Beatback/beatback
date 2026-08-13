package common.beatback.registry

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.common.builder.sound.SoundBuilder
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint

class SoundRegistry implements BundleEntrypoint {
    static def TEST_MAP_ID = HelperFunctions.id("music.beatback_test_map")
    static def TEST_MAP = SoundBuilder.create(TEST_MAP_ID)
            .subtitle("Beatback Test Map")
            .addSound(HelperFunctions.id("beatback"))

    @Override
    void onLoad() {
        BundleEvents.registry {
            it.sounds(TEST_MAP)
        }
    }

    @Override
    void onUnload() {

    }
}
