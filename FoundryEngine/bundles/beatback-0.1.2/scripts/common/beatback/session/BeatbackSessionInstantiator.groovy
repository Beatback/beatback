package common.beatback.session

import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class BeatbackSessionInstantiator implements BundleEntrypoint {
    @Override
    void onLoad() {
        Common.getGameManager().register(new BeatbackSession().autoStart(true))
    }
    @Override
    void onUnload() {}
}
