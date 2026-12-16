package common.beatback.game.triggers

import common.beatback.game.PracticeHandler
import common.beatback.game.triggers.be.AbstractTriggerBlockEntity
import common.beatback.game.triggers.be.conditional.AbstractConditionalTriggerBlockEntity
import common.beatback.levels.LevelLoader
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.PlayerEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.irisshaders.iris.Iris
import net.irisshaders.iris.api.v0.IrisApi
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerPlayer

class TriggerPlayHandler implements BundleEntrypoint {
    static LinkedHashMap<Integer, ArrayList<ArrayList<BlockPos>>> sortedTriggers = [:]
    static LinkedHashMap<Integer, ArrayList<ArrayList<BlockPos>>> originalSortedTriggers = [:]
    static LinkedHashMap<BlockPos, Boolean> conditionCheckResults = [:]
    static LinkedHashMap<String, String> updateShaderConfigValues = [:]

    static final def POS_ERR_CORRECTION = 0.05

    @Override
    void onLoad() {
        PlayerEvents.tick {
            def zPos = it.entity.blockPosition().z
            if (
                BeatbackData.INSTANCE.buildMode ||
                !(it.entity instanceof ServerPlayer) ||
                !sortedTriggers.containsKey(zPos)
            ) return

            def triggerColumnsToActivate = sortedTriggers.get(zPos)
            sortedTriggers.remove(zPos)

            triggerColumnsToActivate.forEach {c -> activateTriggerColumn((ServerPlayer)it.entity, c)}
        }
    }
    @Override
    void onUnload() {}

    static void activateTriggerColumn(ServerPlayer player, ArrayList<BlockPos> column) {
        def level = player.level()
        def condition = true

        column.forEach {pos ->
            def chunk = level.getChunkAt(pos)
            level.setChunkForced(chunk.pos.x(), chunk.pos.z(), true)
            def be = chunk.getBlockEntity(pos)
            if (!(be instanceof AbstractTriggerBlockEntity)) return

            def triggerbe = (AbstractTriggerBlockEntity)be
            if (
                triggerbe.affectedByCondition() &&
                !condition
            ) return

            if (triggerbe instanceof AbstractConditionalTriggerBlockEntity) {
                condition = (
                    conditionCheckResults.containsKey(pos) ?
                    (pos.z < (player.position().z - POS_ERR_CORRECTION) && conditionCheckResults.get(pos)) :
                    ((AbstractConditionalTriggerBlockEntity)triggerbe).check(player)
                )
                if (!conditionCheckResults.containsValue(pos)) conditionCheckResults.put(pos, condition)
            }
            else ((AbstractTriggerBlockEntity)triggerbe).trigger(player)
        }

        if (updateShaderConfigValues.isEmpty()) return
        updateShaderConfig()
    }
    static void activateTriggersBeforeZ(ServerPlayer player, Double z) {
        if (!PracticeHandler.inPractice) conditionCheckResults = [:]
        else conditionCheckResults = (LinkedHashMap)(conditionCheckResults.findAll {it.key.z < z})

        sortedTriggers.keySet().forEach {
            if (it >= z) return
            sortedTriggers.get(it).forEach {
                activateTriggerColumn(player, it)
            }
        }
    }
    static void calculateSortedTriggers() {
        sortedTriggers = [:]
        LinkedHashMap<Integer, LinkedHashMap<Integer, ArrayList<BlockPos>>> ZXTriggers = [:]

        BeatbackData.INSTANCE.triggersInLevel.forEach {
            def pos = new BlockPos(
                ((ListTag)it).getInt(0).get(),
                ((ListTag)it).getInt(1).get(),
                ((ListTag)it).getInt(2).get()
            )

            LinkedHashMap<Integer, ArrayList<BlockPos>> xTriggers = [:]
            if (ZXTriggers.containsKey(pos.z)) xTriggers = ZXTriggers.get(pos.z)

            if (xTriggers.containsKey(pos.x)) xTriggers.get(pos.x).push(pos)
            else xTriggers.put(pos.x, [pos])

            xTriggers.put(pos.x, new ArrayList<BlockPos>(xTriggers.get(pos.x).sort {p1, p2 -> p2 == null ? 0 : Integer.compare(p1.y, p2.y)}.reversed()))
            ZXTriggers.put(pos.z, xTriggers)
        }

        ZXTriggers.forEach {z, xTriggers -> { // !!! IN X DESCENDING ORDER (x=1 first, then x=-1) FOR LEFT TO RIGHT PARITY
            sortedTriggers.put(z, new ArrayList<ArrayList<BlockPos>>((new TreeMap<Integer, ArrayList<BlockPos>>(xTriggers)).values().toList().reversed()))
        }}
//        println(sortedTriggers) // TEST

        originalSortedTriggers = (LinkedHashMap<Integer, ArrayList<ArrayList<BlockPos>>>)sortedTriggers.clone()
    }

    static void updateShaderConfig() {
        def configValues = (LinkedHashMap<String, String>)updateShaderConfigValues.clone()
        updateShaderConfigValues = [:]

        if (!IrisApi.getInstance().config.areShadersEnabled()) return
        Minecraft.getInstance().schedule {
            configValues.forEach { key, value ->
                Iris.getShaderPackOptionQueue().put(key.toUpperCase(), value)
            }

            if (LevelLoader.currentlyPlayingSong != null) LevelLoader.currentlyPlayingSong.pause()
            IrisApi.getInstance().config.setShadersEnabledAndApply(true)
            if (LevelLoader.currentlyPlayingSong != null) LevelLoader.currentlyPlayingSong.resume()
        }
    }
}
