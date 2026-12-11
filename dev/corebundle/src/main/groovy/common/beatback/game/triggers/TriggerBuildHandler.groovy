package common.beatback.game.triggers

import common.beatback.lib.HelperFunctions
import common.beatback.registry.KeybindRegistry
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.BlockEvents
import de.luckymcdev.foundryengine.event.common.ServerEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.server.commands.data.BlockDataAccessor
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.state.BlockState

class TriggerBuildHandler implements BundleEntrypoint {
    static final def STARTPOS_TRIGGER_NAME = "startpos_trigger"
    static final def TRIGGER_BLOCK_TAG = TagKey.create(Registries.BLOCK, HelperFunctions.id("trigger_blocks"))
    static final def NO_FM_UI_TRIGGER_BLOCK_TAG = TagKey.create(Registries.BLOCK, HelperFunctions.id("trigger_blocks/no_fm_ui"))

    static final def FM_SAVE_BLOCK_ENTITY_VARIABLE_NAME = "blockentityvalueschanged"
    static final def FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX = "blockentityvalue_"
    static final def FM_BLOCK_ENTITY_PREVIOUS_DATA_VARIABLE_PREFIX = "prevblockentityvalue_"

    @Override
    void onLoad() {
        BlockEvents.placed {
            def isStartpos = it.placedBlock.block == HelperFunctions.getBlockByName(STARTPOS_TRIGGER_NAME)
            if (
                !isStartpos &&
                !it.placedBlock.is(TRIGGER_BLOCK_TAG)
            ) return

            if (!BeatbackData.INSTANCE.buildMode) {
                it.setCanceled(true)
                return
            }

            def newPos = new ListTag(3)
            newPos.add(IntTag.valueOf(it.pos.x))
            newPos.add(IntTag.valueOf(it.pos.y))
            newPos.add(IntTag.valueOf(it.pos.z))

            def newTriggers = !isStartpos ? BeatbackData.INSTANCE.triggersInLevel : BeatbackData.INSTANCE.startposesInLevel
            newTriggers.add(newPos)

            if (!isStartpos) BeatbackData.INSTANCE.triggersInLevel = newTriggers
            else BeatbackData.INSTANCE.startposesInLevel = newTriggers

            // println(BeatbackData.INSTANCE.triggersInLevel) // TEST
        }
        BlockEvents.broken {
            if (!(it.level instanceof ServerLevel)) return

            for (int i = 0; i < BeatbackData.INSTANCE.triggersInLevel.size(); i++) {
                ListTag p = (ListTag)BeatbackData.INSTANCE.triggersInLevel.get(i)
                if (
                    p.getInt(0).get() != it.pos.x ||
                    p.getInt(1).get() != it.pos.y ||
                    p.getInt(2).get() != it.pos.z
                ) continue

                def newTriggers = BeatbackData.INSTANCE.triggersInLevel
                newTriggers.removeAt(i)
                BeatbackData.INSTANCE.triggersInLevel = newTriggers

                // println(BeatbackData.INSTANCE.triggersInLevel) // TEST

                return
            }
            for (int i = 0; i < BeatbackData.INSTANCE.startposesInLevel.size(); i++) {
                ListTag p = (ListTag)BeatbackData.INSTANCE.startposesInLevel.get(i)
                if (
                    p.getInt(0).get() != it.pos.x ||
                    p.getInt(1).get() != it.pos.y ||
                    p.getInt(2).get() != it.pos.z
                ) continue

                def newTriggers = BeatbackData.INSTANCE.startposesInLevel
                newTriggers.removeAt(i)
                BeatbackData.INSTANCE.startposesInLevel = newTriggers

//                println(BeatbackData.INSTANCE.startposesInLevel) // TEST

                return
            }
        }
        BlockEvents.rightClicked {
            def state = it.level.getBlockState(it.pos)
            if (
                !BeatbackData.INSTANCE.buildMode ||
                !it.entity.getItemInHand(it.hand).is(Items.AIR) ||
                !state.is(TRIGGER_BLOCK_TAG) ||
                state.is(NO_FM_UI_TRIGGER_BLOCK_TAG)
            ) return

            openEditGui(state, it.pos, it.entity)
        }

        ServerEvents.tick {
            if (!VariableHandler.variableExists(FM_SAVE_BLOCK_ENTITY_VARIABLE_NAME)) return
            VariableHandler.removeVariable(FM_SAVE_BLOCK_ENTITY_VARIABLE_NAME)

            def editingTrigger = BeatbackData.INSTANCE.editingTrigger
            if (editingTrigger.isEmpty()) return

            def pos = new BlockPos(
                editingTrigger.getInt(0).get(),
                editingTrigger.getInt(1).get(),
                editingTrigger.getInt(2).get()
            )
            def entity = HelperFunctions.getLevelDim(it.server).getBlockEntity(pos)
            if (entity == null) return
            def dataAccessor = new BlockDataAccessor(entity, pos)
            BeatbackData.INSTANCE.editingTrigger = new ListTag(0)

            def newData = dataAccessor.getData()
            VariableHandler.variables.forEach {v ->
                if (!v.name.startsWith(FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX)) return

                def varName = v.name.replace(FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX, "")
                if (varName == "bpm") BeatbackData.INSTANCE.prevSetBPM = Double.parseDouble(v.value)
                newData.putString(varName, v.value)

                VariableHandler.removeVariable(v.name)
            }
            dataAccessor.setData(newData)
        }
    }
    @Override
    void onUnload() {}

    static void openEditGui(BlockState state, BlockPos pos, Player player) {
        def triggerType = BuiltInRegistries.BLOCK.getKey(state.block).path.replace("_trigger", "")
        def guiName = "trigger_edit.${triggerType}"

        def newEditingTrigger = new ListTag()
        newEditingTrigger.addAll([pos.x, pos.y, pos.z].collect(it -> IntTag.valueOf(it)))
        BeatbackData.INSTANCE.editingTrigger = newEditingTrigger

        if (
            HelperFunctions.triggerGuiOpenLock ||
            !(player instanceof ServerPlayer)
        ) {
            HelperFunctions.openFmGui(null, guiName)
            return
        }
        def sPlayer = (ServerPlayer)player

        def entity = sPlayer.level().getBlockEntity(pos)
        def dataAccessor = new BlockDataAccessor(entity, pos)
        dataAccessor.getData().forEach {k, v ->
            if (!(v instanceof StringTag)) return

            VariableHandler.setVariable("${FM_BLOCK_ENTITY_DATA_VARIABLE_PREFIX}${k}", ((StringTag)v).asString().get())
            VariableHandler.setVariable("${FM_BLOCK_ENTITY_PREVIOUS_DATA_VARIABLE_PREFIX}${k}", ((StringTag)v).asString().get())
        }

        if (triggerType == "speed") VariableHandler.setVariable("bpm_markers_keybind", KeybindRegistry.INSTANCED_KEYBINDS.get("show_bpm_markers").key.displayName.string)
        else if (triggerType == "sfx") VariableHandler.setVariable("available_sound_events", Minecraft.getInstance().soundManager.availableSounds.sort().join("\n"))

        HelperFunctions.openFmGui(sPlayer, guiName)
    }
}
