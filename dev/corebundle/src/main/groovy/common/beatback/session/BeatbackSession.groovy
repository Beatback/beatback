package common.beatback.session

import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.game.GameSession

class BeatbackSession extends GameSession {
    BeatbackSession() {
        super(Common.id("beatback", "session"), BeatbackData.INSTANCE)
    }
}