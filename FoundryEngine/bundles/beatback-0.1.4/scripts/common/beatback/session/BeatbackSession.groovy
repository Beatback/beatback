package common.beatback.session

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.game.common.GameSession

class BeatbackSession extends GameSession {
    static final SESSION_ID = HelperFunctions.id("session")

    BeatbackSession() {
        super(SESSION_ID, BeatbackData.INSTANCE)
    }
}