package common.beatback.levels

import de.keksuccino.fancymenu.FancyMenu
import de.keksuccino.fancymenu.customization.ScreenCustomization
import de.keksuccino.fancymenu.customization.action.actions.other.ReloadFancyMenuAction
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import org.lwjgl.PointerBuffer
import org.lwjgl.system.MemoryStack
import org.lwjgl.util.tinyfd.TinyFileDialogs

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class SongSelector implements BundleEntrypoint {
    static final def NEW_LEVEL_SONG_FILENAME = "__new_level_song"
    static final def FM_OPEN_SONG_SELECTOR_VARIABLE_NAME = "open_song_selector"
    static final def FM_NEW_LEVEL_SONG_FORMATTED_VARIABLE_NAME = "new_level_song_formatted"

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (!VariableHandler.variableExists(FM_OPEN_SONG_SELECTOR_VARIABLE_NAME)) return
            VariableHandler.removeVariable(FM_OPEN_SONG_SELECTOR_VARIABLE_NAME)

            def ogPath = retrievePathFromSongSelector()
            if (ogPath == null) return

            def pathExt = ogPath.fileName.toString().split("\\.", 2)[1]
            def copyPath = FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${NEW_LEVEL_SONG_FILENAME}.${pathExt}")

            if (FileIO.exists(copyPath)) FileIO.delete(copyPath)
            Files.copy(ogPath, copyPath)

            def trackInfo = FileOrganizer.extractCoverAndTrackInfo(
                FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"].resolve("${NEW_LEVEL_SONG_FILENAME}.png"),
                copyPath,
                pathExt
            )
            VariableHandler.setVariable(FM_NEW_LEVEL_SONG_FORMATTED_VARIABLE_NAME, "${trackInfo.format()} (${ogPath.fileName.toString()})")

            ScreenCustomization.reloadFancyMenu()
        }
    }
    @Override
    void onUnload() {}

    static Path retrievePathFromSongSelector() {
        MemoryStack stack = MemoryStack.stackPush()
        PointerBuffer aFilterPatterns = stack.mallocPointer(FileOrganizer.SONG_EXTS.size())

        FileOrganizer.SONG_EXTS.forEach {
            aFilterPatterns.put(stack.UTF8("*.${it}"))
        }
        aFilterPatterns.flip()

        return Paths.get(TinyFileDialogs.tinyfd_openFileDialog(
            "Select Song",
            "",
            aFilterPatterns,
            "Audio Files (${FileOrganizer.SONG_EXTS.join(", ")})",
            false
        ))
    }
}
