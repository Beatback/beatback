package common.beatback.session

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.game.common.GameSession

class BeatbackSession extends GameSession {
    BeatbackSession() {
        super(HelperFunctions.id("session"), BeatbackData.INSTANCE)
    }
}