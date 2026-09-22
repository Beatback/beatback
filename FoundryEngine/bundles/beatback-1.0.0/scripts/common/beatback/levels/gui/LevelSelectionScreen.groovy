package common.beatback.levels.gui

import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.client.gui.components.SelectableEntry
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.level.storage.LevelSummary
import net.neoforged.neoforge.client.event.ScreenEvent
import org.jspecify.annotations.Nullable

class LevelSelectionScreen implements BundleEntrypoint {
    final def LEVEL_SELECTION_SCREEN_IDENTIFIER = "main_menu.level_selection"
    final def LEVEL_SELECTION_TAB_VARIABLE = "level_selection_tab"

    LevelSelectionList levelList
    def prevTab

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Init.Pre.class, {
            if (
                !(it.screen instanceof CustomGuiBaseScreen) ||
                ((CustomGuiBaseScreen)it.screen).identifier != LEVEL_SELECTION_SCREEN_IDENTIFIER
            ) return

            def levelListWidth = (int)Math.floor(it.screen.width * (3/5) - 25)
            def levelListHeight = (int)Math.floor(it.screen.height * (11/13) - 20)

            levelList = new LevelSelectionList(
                Minecraft.getInstance(),
                levelListWidth,
                levelListHeight,
                (int)Math.floor(it.screen.width - levelListWidth - (it.screen.height * (1/13))),
                (int)Math.floor((it.screen.height / 2) - (levelListHeight / 2) + 10)
            )

            prevTab = null
            it.addListener(levelList)
        })
        BundleEvents.custom(ScreenEvent.Render.Pre.class, {
            if (levelList == null) return

            def tab = Integer.valueOf(VariableHandler.getVariable(LEVEL_SELECTION_TAB_VARIABLE).value)
            if (tab == prevTab) return

            levelList.clearEntries()
            switch (tab) {
                case 0:
                    renderLevelpacksTab(levelList, it.screen)
                    break
                case 1:
                    renderSavedTab(levelList, it.screen)
                    break
                case 2:
                    renderSearchTab(levelList, it.screen)
                    break
            }
            prevTab = tab
        })
    }
    @Override
    void onUnload() {}

    static void renderLevelpacksTab(LevelSelectionList levelList, Screen screen) {

    }
    static void renderSavedTab(LevelSelectionList levelList, Screen screen) {
        for (int i = 0; i < 25; i++) {
            levelList.addEntry(new LevelSelectionList.Entry((int)(0xFF000000 + new Random().nextInt(0x00FFFFFF))))
        }
    }
    static void renderSearchTab(LevelSelectionList levelList, Screen screen) {

    }

    static class LevelSelectionList extends ObjectSelectionList<Entry> {
        LevelSelectionList(Minecraft minecraft, int width, int height, int x, int y) {
            super(minecraft, width, height, 0, 100)
            setPosition(x, y)
        }

        @Override
        protected void extractListSeparators(GuiGraphicsExtractor graphics) {}
        @Override
        protected void extractListBackground(GuiGraphicsExtractor graphics) {}

        @Override
        int getRowLeft() {
            return this.getX()
        }
        @Override
        int getRowWidth() {
            return this.getWidth()
        }

        @Override
        boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
            this.setScrollAmount(this.scrollAmount() - scrollY * this.scrollRate())
            println(this.contentHeight())
            println(this.children())
            return true
        }

        int addEntry(Entry entry) {
            return super.addEntry(entry, this.defaultEntryHeight)
        }

        static class Entry extends ObjectSelectionList.Entry<Entry> implements SelectableEntry {
            int color
            Entry(int color) {
                this.color = color
            }

            @Override
            void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
                guiGraphics.fill(this.getContentX() - 1, this.getContentY() - 1, this.getContentRight() + 1, this.getContentBottom() + 1, this.color)
            }
            @Override
            Component getNarration() {
                return Component.empty()
            }
        }
    }
}
