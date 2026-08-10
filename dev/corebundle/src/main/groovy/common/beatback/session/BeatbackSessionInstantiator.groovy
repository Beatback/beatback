package common.beatback.session

import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint

class BeatbackSessionInstantiator implements BundleEntrypoint {
    @Override
    void onLoad() {
        Common.getGameManager().register(new BeatbackSession().autoStart(true))
    }
    @Override
    void onUnload() {}
}
