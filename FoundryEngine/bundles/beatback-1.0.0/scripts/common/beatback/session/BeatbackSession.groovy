package common.beatback.session

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.game.GameSession

class BeatbackSession extends GameSession {
    BeatbackSession() {
        super(HelperFunctions.id("session"), BeatbackData.INSTANCE)
    }
}