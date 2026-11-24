package common.beatback.game

import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.nbt.ListTag
import net.minecraft.world.phys.Vec3

class StartposHandler implements BundleEntrypoint { // TODO: add song and percentage offsets
    static ArrayList<Integer> sortedStartPosZs = [0]
    static Integer currentStartPos = 0

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (BeatbackData.INSTANCE.buildMode) return

            while (KeybindRegistry.INSTANCED_KEYBINDS.get("next_startpos").consumeClick()) {
                currentStartPos = (currentStartPos + 1) % sortedStartPosZs.size()
                onStartPosChange()
            }
            while (KeybindRegistry.INSTANCED_KEYBINDS.get("prev_startpos").consumeClick()) {
                currentStartPos = (currentStartPos - 1 >= 0) ? currentStartPos - 1 : sortedStartPosZs.size() - 1
                onStartPosChange()
            }
        }
    }
    @Override
    void onUnload() {}

    static def onStartPosChange() {
        LevelLoader.restartLevel()
//        tpToCurrentStartpos() // TEST
    }

    static void tpToCurrentStartpos() {
        setStartpos(currentStartPos)
    }
    static void setStartpos(Integer startpos) {
        def currentStartingPos = getStartingPosition(startpos)
        HelperFunctions.getSingleplayerServerPlayer().teleportTo(currentStartingPos.x(), currentStartingPos.y(), currentStartingPos.z())
    }
    static Vec3 getStartingPosition(Integer startpos) {
        def currentStartposZ = sortedStartPosZs.get(startpos)
        return new Vec3(0.5, HelperFunctions.findGroundAt(HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer), 0, currentStartposZ), currentStartposZ)
    }
    static void calculateSortedStartPosZs() {
        sortedStartPosZs = [0]

        BeatbackData.INSTANCE.startposesInLevel.toList().sort({((ListTag)it).getInt(2).get()}).forEach {
            sortedStartPosZs.add(((ListTag)it).getInt(2).get())
        }
    }
}
