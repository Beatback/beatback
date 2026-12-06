package common.beatback.levels.gui

import common.beatback.game.PlayerHandler
import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.EngineMod
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.client.sounds.SoundPreviewHandler
import net.minecraft.sounds.SoundSource
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

import java.util.function.Consumer

class SettingsSetter implements BundleEntrypoint {
    static final def SETTINGS_CUSTOM_GUI_ID = "settings_menu"
    static final def BUILD_RENDER_DIST = 16

    static final def FIRST_TIME_SETTINGS_SET_FM_VARIABLE_NAME = "first_time_settings_set"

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

            if (mc.screen instanceof CustomGuiBaseScreen && ((CustomGuiBaseScreen)mc.screen).identifier == SETTINGS_CUSTOM_GUI_ID)
                SoundPreviewHandler.preview(mc.soundManager, SoundSource.MUSIC, (float)volume)
        },
        "ui_volume": {String it ->
            def mc = Minecraft.getInstance()
            def volume = Double.valueOf(it) / 100
            def prevVolume = mc.options.getSoundSourceOptionInstance(SoundSource.UI).get()

            if (volume == prevVolume) return

            ReflectionHelper.setFieldValue(mc.options.getSoundSourceOptionInstance(SoundSource.UI), "value", volume)
            mc.soundManager.refreshCategoryVolume(SoundSource.UI)

            if (mc.screen instanceof CustomGuiBaseScreen && ((CustomGuiBaseScreen)mc.screen).identifier == SETTINGS_CUSTOM_GUI_ID)
                SoundPreviewHandler.preview(mc.soundManager, SoundSource.UI, (float)volume)
        },

        "mouse_sensitivity": {String it ->
            def mc = Minecraft.getInstance()
            def sensitivity = Double.valueOf(it) / 100

            mc.options.sensitivity().set(sensitivity)
        },
        "editor_fov": {},

        "vsync": {String it ->
            def mc = Minecraft.getInstance()
            mc.options.enableVsync().set(it == "1")
        }
    ]
    static LinkedHashMap<String, String> defaultSettings = [ // TODO: remove most keybinds?
        "music_volume": "100", // TODO: get default settings from mc?
        "ui_volume": "100",

        "mouse_sensitivity": "50",
        "editor_fov": String.valueOf(PlayerHandler.DEFAULT_PLAY_FOV),

        "vsync": "0"
    ] // TODO: remove onboarding screen and first time movement toasts

    @Override
    void onLoad() {
        ClientEvents.tick {
            settingsSetters.keySet().forEach {
                def varName = "settings_${it}"
                if (!VariableHandler.variableExists(varName)) VariableHandler.setVariable(varName, defaultSettings.get(it))

                settingsSetters.get(it)(VariableHandler.getVariable(varName).getValue())
            }

            def options = Minecraft.getInstance().options
            if (BeatbackData.INSTANCE.buildMode) {
                options.fov().set(Integer.valueOf(VariableHandler.getVariable("settings_editor_fov").value))
                options.renderDistance().set(BUILD_RENDER_DIST)
            }
            if (!VariableHandler.variableExists(FIRST_TIME_SETTINGS_SET_FM_VARIABLE_NAME)) {
                options.fullscreen().set(true)
                VariableHandler.setVariable(FIRST_TIME_SETTINGS_SET_FM_VARIABLE_NAME, "1")
            }

            Minecraft.getInstance().getWindow().setTitle("Beatback (v${HelperFunctions.getPackVersion()})")

            options.bobView().set(false)
            options.gamma().set(1.0D)
            options.simulationDistance().set(Math.max(BUILD_RENDER_DIST, options.renderDistance().get()))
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
