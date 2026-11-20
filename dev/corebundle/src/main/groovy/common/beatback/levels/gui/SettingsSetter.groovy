package common.beatback.levels.gui

import common.beatback.levels.LevelLoader
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.sounds.SoundPreviewHandler
import net.minecraft.sounds.SoundSource
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

import java.util.function.Consumer

class SettingsSetter implements BundleEntrypoint {
    static LinkedHashMap<String, Consumer<String>> settingsSetters = [
        "music_volume": {String it ->
            def mc = Minecraft.getInstance()
            def volume = Double.valueOf(it) / 100
            def prevVolume = mc.options.getSoundSourceOptionInstance(SoundSource.MUSIC).get()

            if (volume == prevVolume) return

            mc.options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(volume)
            mc.soundManager.refreshCategoryVolume(SoundSource.MUSIC)
//            mc.options.getSoundSourceOptionInstance(SoundSource.BLOCKS).set(volume)
//            mc.soundManager.refreshCategoryVolume(SoundSource.BLOCKS)
            if (LevelLoader.currentlyPlayingSong != null) LevelLoader.currentlyPlayingSong.setVolume((float)volume)

            SoundPreviewHandler.preview(mc.soundManager, SoundSource.MUSIC, (float)volume)
        },
        "ui_volume": {String it ->
            def mc = Minecraft.getInstance()
            def volume = Double.valueOf(it) / 100
            def prevVolume = mc.options.getSoundSourceOptionInstance(SoundSource.UI).get()

            if (volume == prevVolume) return

            mc.options.getSoundSourceOptionInstance(SoundSource.UI).set(volume)
            mc.soundManager.refreshCategoryVolume(SoundSource.UI)
            SoundPreviewHandler.preview(mc.soundManager, SoundSource.UI, (float)volume)
        }
    ]
    static LinkedHashMap<String, String> defaultSettings = [ // TODO: remove most keybinds?
         "music_volume": "1.0", // TODO: get default settings from mc?
         "ui_volume": "1.0"
    ]

    @Override
    void onLoad() {
        ClientEvents.tick {
            settingsSetters.keySet().forEach {
                def varName = "settings_${it}"
                if (!VariableHandler.variableExists(varName)) VariableHandler.setVariable(varName, defaultSettings.get(it))

                settingsSetters.get(it)(VariableHandler.getVariable(varName).getValue())
            }
        }

        EngineMod.modBus.register(this)
    }
    @Override
    void onUnload() {
        EngineMod.modBus.unregister(this)
    }

    @SubscribeEvent
    void onFMLClientSetupEvent(FMLClientSetupEvent it) {
        Minecraft.getInstance().options.guiScale().set(2)
        for (final def source in SoundSource.values()) {
            if (source == SoundSource.MASTER) continue

            def mc = Minecraft.getInstance()
            mc.options.getSoundSourceOptionInstance(source).set(0.0D)
            mc.soundManager.refreshCategoryVolume(source)
        }
    }
}
