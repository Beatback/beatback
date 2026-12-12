package common.beatback.game

import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.server.level.ServerPlayer

class ChatHandler implements BundleEntrypoint {
    final static ArrayList<String> CHAT_BLACKLIST = [
        "effortlessbuilding.message.welcome_message" // HATE. LET ME TELL YOU HOW MUCH I'VE COME TO HATE EFFORTLESS BUILDING SINCE I BEGAN TO LIVE. THERE IS 1 SERVER CONFIG THAT FILL THIS MOD. IF THE WORD HATE WAS ENGRAVED IN THAT CONFIG IT WOULD NOT EQUAL ONE ONE-BILLIONTH OF THE HATE I FEEL FOR EFFORTLESS BUILDING NOT GIVING ME AN OPTION TO DISABLE THE GREETING MESSAGE FOR EVERY NEW CREATED WORLD BY DEFAULT. HATE. HATE.
    ]

    @Override
    void onLoad() {
        ClientEvents.chatReceived {
            if (
                !(it.message.contents instanceof TranslatableContents) ||
                !CHAT_BLACKLIST.contains(((TranslatableContents)it.message.contents).getKey())
            ) return
            it.setCanceled(true)
        }
    }
    @Override
    void onUnload() {}
}
