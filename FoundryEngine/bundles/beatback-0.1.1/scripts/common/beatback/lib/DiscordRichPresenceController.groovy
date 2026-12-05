package common.beatback.lib

import com.sunekaer.sdrp.SDRP
import com.sunekaer.sdrp.discord.RPClient
import com.jagrosh.discordipc.entities.RichPresence
import common.beatback.levels.LevelLoader
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft

class DiscordRichPresenceController implements BundleEntrypoint {
    @Override
    void onLoad() {
        ClientEvents.tick { // TODO: add an option to disable rpc
            def stateBuilder = new RichPresence.Builder()

            if (Minecraft.getInstance().level == null) stateBuilder.setState("In the main menu")
            else if (BeatbackData.INSTANCE.buildMode) stateBuilder.setState("Building a level")
            else {
                if (LevelLoader.currentlyOpenedLevel == null) {
                    stateBuilder.setState("Playing a level")
                    return
                }

                def level = LevelLoader.levelIdToInfo[LevelLoader.currentlyOpenedLevel]
                stateBuilder.setDetails("Playing \"${level.name()}\" by ${level.author()}")
                stateBuilder.setState("♫ ${LevelLoader.levelIdToTrackInfo[LevelLoader.currentlyOpenedLevel].format()}")
            }

            def state = stateBuilder.build()
            if (SDRP.RP_CLIENT.currentState == null) return

            def prevState = SDRP.RP_CLIENT.currentState.toJson().get("state") != null ? SDRP.RP_CLIENT.currentState.toJson().get("state").getAsString() : null
            def newState = state.toJson().get("state") != null ? state.toJson().get("state").getAsString() : null

            if (
                prevState != newState
            ) SDRP.RP_CLIENT.setState(state)
        }
    }
    @Override
    void onUnload() {}
}
