package common.beatback.registry

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.builder.common.sound.SoundBuilder
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class SoundRegistry implements BundleEntrypoint {
//    static def TEST_MAP_ID = HelperFunctions.id("music.beatback_test_map")
//    static def TEST_MAP = SoundBuilder.create(TEST_MAP_ID)
//        .subtitle("Beatback Test Map")
//        .addSound(HelperFunctions.id("beatback"))

    static def WIN_SOUND_ID = HelperFunctions.id("ui.win")
    static def WIN_SOUND = SoundBuilder.create(WIN_SOUND_ID)
        .addSound(HelperFunctions.id("win"))

    @Override
    void onLoad() {
        BundleEvents.registry {
//            it.sounds(TEST_MAP)
            it.sounds(WIN_SOUND)
        }
    }
    @Override
    void onUnload() {}
}
