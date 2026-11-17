package common.beatback.levels.gui

import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.sounds.SoundSource

import java.util.function.Consumer

class SettingsSetter implements BundleEntrypoint { // TODO: change slider texture
    static LinkedHashMap<String, Consumer<String>> settingsSetters = [ // TODO: polish
        "music_volume": {String it ->
            Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(Double.valueOf(it) / 100)
        },
        "ui_volume": {String it ->
            Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.UI).set(Double.valueOf(it) / 100) // TODO: implement
        }
    ]
    static LinkedHashMap<String, Closure<String>> settingsGetters = [ // TODO: more settings
        "music_volume": () -> {
            return Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.MUSIC).get().toString()
        },
        "ui_volume": () -> {
            return Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.UI).get().toString()
        }
    ]

    @Override
    void onLoad() {
        ClientEvents.tick {
            settingsSetters.keySet().forEach {
                def varName = "settings_${it}"
                if (!VariableHandler.variableExists(varName)) return

                settingsSetters.get(it)(VariableHandler.getVariable(varName).getValue())
            }
            settingsGetters.keySet().forEach {
                def varName = "settings_${it}"
                VariableHandler.setVariable(varName, settingsGetters.get(it)())
            }
        }
    }
    @Override
    void onUnload() {}
}
