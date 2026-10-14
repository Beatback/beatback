package common.beatback.levels.gui

import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.SelectableEntry
import net.minecraft.world.level.storage.LevelSummary
import net.neoforged.neoforge.client.event.ScreenEvent

class LevelCreationScreen implements BundleEntrypoint {
    static final def LEVEL_CREATION_SCREEN_IDENTIFIER = "main_menu.level_creation"
    static LevelCreationList levelList

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Init.Pre.class, {
            if (
                !(it.screen instanceof CustomGuiBaseScreen) ||
                ((CustomGuiBaseScreen)it.screen).identifier != LEVEL_CREATION_SCREEN_IDENTIFIER
            ) return

            def levelListWidth = (int)Math.floor(it.screen.width * (3/5) - 25)
            def levelListHeight = (int)Math.floor(it.screen.height * (11/13) - 20)

            levelList = new LevelCreationList(
                Minecraft.getInstance(),
                levelListWidth,
                levelListHeight,
                (int)Math.floor(it.screen.width - levelListWidth - (it.screen.height * (1/13))),
                (int)Math.floor((it.screen.height / 2) - (levelListHeight / 2) + 10)
            )
            it.addListener(levelList)

            def levelSource = Minecraft.getInstance().levelSource
            def levels = levelSource.loadLevelSummaries(levelSource.findLevelCandidates()).get()
            levels.forEach {
                def entry = new LevelCreationList.Entry(it)
                levelList.addOriginalEntry(entry)
            }
        })
    }
    @Override
    void onUnload() {}

    static class LevelCreationList extends LevelListWidget<Entry> {
        LevelCreationList(Minecraft minecraft, int width, int height, int x, int y) {
            super(minecraft, width, height, x, y)
        }

        @Override
        void setSelected(Entry selected) {
            super.setSelected(selected)

            // TODO
//            FileIO.list(FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"]).forEach {
//                FileIO.delete(it)
//            }
//            if (selected != null) FileIO.copy(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${selected.levelId}.png"), FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"].resolve("${selected.levelId}.png"))
        }

        static class Entry extends LevelListWidget.Entry implements SelectableEntry {
            Entry(LevelSummary level) {
                this.levelId = level.levelId
                this.levelInfo = new LevelInfo(
                    level.levelName,
                    "", // GithubAuth.githubName ?: minecraft.player.name.string
                    "",
                    HelperFunctions.CURRENT_PROTOCOL_VERSION
                )
                this.trackInfo = new TrackInfo("???", "???", "") // TODO
            }

            @Override
            void extractIcon(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {

            }
        }
    }
}
