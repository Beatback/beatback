package common.beatback.game

import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.game.triggers.be.SpeedTriggerBlockEntity
import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.nbt.ListTag
import net.minecraft.server.commands.data.BlockDataAccessor

class PercentageHandler implements BundleEntrypoint { // TODO: test with speed changes
    static final def SPEED_TRIGGER_NAME = "speed_trigger"
    static final def WIN_TRIGGER_NAME = "win_trigger"
    static Integer levelTime = 0

    static final def BUILD_MODE_FM_VARIABLE = "build_mode"
    static final def LEVEL_PERCENT_FM_VARIABLE = "level_percent"

    @Override
    void onLoad() {
        ClientEvents.tick {
            VariableHandler.setVariable(BUILD_MODE_FM_VARIABLE, BeatbackData.INSTANCE.buildMode ? "1" : "0")
            if (BeatbackData.INSTANCE.buildMode || LevelLoader.currentlyOpenedInstance == null) return

            setLevelPercentFmVariable()
        }
    }
    @Override
    void onUnload() {}

    static void calculateLevelTime() {
        levelTime = 0

        def dim = HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer)
        def speedTriggers = getFinalTriggersOfName(SPEED_TRIGGER_NAME)
        def winTriggers = getFinalTriggersOfName(WIN_TRIGGER_NAME)

        if (speedTriggers.isEmpty() || winTriggers.isEmpty() || speedTriggers[0].z != 0) return
        for (int i = 0; i < speedTriggers.size(); i++) {
            def nextZPos = (i == speedTriggers.size() - 1) ? winTriggers[0].z : speedTriggers[i + 1].z
            def pos = speedTriggers.get(i)
            def speedTrigger = (SpeedTriggerBlockEntity)dim.getChunkAt(pos).getBlockEntity(pos)

            levelTime += (nextZPos - pos.z) / speedTrigger.blocksPerTick
        }
    }
    static Integer getLevelTimeOnZPos(Double zPos) {
        def time = 0
        def dim = HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer)
        def speedTriggers = getFinalTriggersOfName(SPEED_TRIGGER_NAME).findAll {
            it.z <= zPos
        }

        if (speedTriggers.isEmpty() || speedTriggers[0].z != 0) return 0
        for (int i = 0; i < speedTriggers.size(); i++) {
            def nextZPos = (i == speedTriggers.size() - 1) ? zPos : speedTriggers[i + 1].z
            def pos = speedTriggers.get(i)
            def speedTrigger = (SpeedTriggerBlockEntity)dim.getChunkAt(pos).getBlockEntity(pos)

            time += 2 * ((nextZPos - pos.z) / speedTrigger.blocksPerTick) // See below
        }
        return time
    }
    static Double calculatePercentageAtTick(Integer tick) {
        return Math.min(Math.floor(((tick / 2) / levelTime) * 1000) / 10, 100.0D) // About the /2 - idk man, it needs it fsr, maybe something gets activated twice because I'm doing everything in common
    }
    static void setLevelPercentFmVariable() {
        if (levelTime == 0) {
            VariableHandler.setVariable(LEVEL_PERCENT_FM_VARIABLE, "0.0")
            return
        }

        VariableHandler.setVariable(LEVEL_PERCENT_FM_VARIABLE, String.valueOf(
            calculatePercentageAtTick(PlayerHandler.tick)
        ))
    }

    static ArrayList<BlockPos> getFinalTriggersOfName(String name) {
        if (LevelLoader.currentlyOpenedInstance == null || TriggerPlayHandler.sortedTriggers.isEmpty()) return []

        def dim = HelperFunctions.getLevelDim(Minecraft.getInstance().singleplayerServer)
        def block = HelperFunctions.getBlockByName(name)

        ArrayList<BlockPos> foundTriggers = []
        TriggerPlayHandler.originalSortedTriggers.sort({it.key}).values().forEach {
            BlockPos lastTrigger
            it.forEach {
                lastTrigger = it.reversed().find {dim.getBlockState(it).block == block}
            }
            if (lastTrigger != null) foundTriggers.add(lastTrigger)
        }

        return foundTriggers
    }
}
