package common.beatback.session

import common.beatback.lib.HelperFunctions
import de.luckymcdev.foundryengine.game.common.GameData
import net.minecraft.nbt.ListTag

class BeatbackData extends GameData {
    public static final BeatbackData INSTANCE = new BeatbackData()

    BeatbackData() {
        super(HelperFunctions.id("session"))
    }

    double getSpeed() {
        this.won ? 0 : data().getDouble("speed").orElse(1)
    }
    void setSpeed(double v) {
        putDouble("speed", v)
    }

    boolean getBuildMode() {
        data().getBoolean("buildMode").orElse(false)
    }
    void setBuildMode(boolean v) {
        putBoolean("buildMode", v)
    }
    boolean getWon() {
        data().getBoolean("won").orElse(false)
    }
    void setWon(boolean v) {
        putBoolean("won", v)
    }

    boolean getDeadNextTick() {
        data().getBoolean("deadNextTick").orElse(false)
    }
    void setDeadNextTick(boolean v) {
        putBoolean("deadNextTick", v)
    }

    boolean getTiltingLeft() {
        data().getBoolean("tiltingLeft").orElse(false)
    }
    void setTiltingLeft(boolean v) {
        putBoolean("tiltingLeft", v)
    }

    boolean getTiltingRight() {
        data().getBoolean("tiltingRight").orElse(false)
    }
    void setTiltingRight(boolean v) {
        putBoolean("tiltingRight", v)
    }

    boolean getBreakingBlocks() {
        data().getBoolean("breakingBlocks").orElse(false)
    }
    void setBreakingBlocks(boolean v) {
        putBoolean("breakingBlocks", v)
    }

    ListTag getTriggersInLevel() {
        data().getList("triggersInLevel").orElse(new ListTag(0))
    }
    void setTriggersInLevel(ListTag v) {
        data().put("triggersInLevel", v)
    }
    ListTag getStartposesInLevel() {
        data().getList("startposesInLevel").orElse(new ListTag(0))
    }
    void setStartposesInLevel(ListTag v) {
        data().put("startposesInLevel", v)
    }

    ListTag getEditingTrigger() {
        data().getList("editingTrigger").orElse(new ListTag(0))
    }
    void setEditingTrigger(ListTag v) {
        data().put("editingTrigger", v)
    }
    double getPrevSetBPM() {
        data().getDouble("prevSetBPM").orElse(0)
    }
    void setPrevSetBPM(double v) {
        putDouble("prevSetBPM", v)
    }

    boolean getLevelPublished() {
        data().getBoolean("levelPublished").orElse(false)
    }
    void setLevelPublished(boolean v) {
        putBoolean("levelPublished", v)
    }
}