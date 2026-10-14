package common.beatback.levels.gui

import common.beatback.levels.FileOrganizer
import common.beatback.levels.LevelLoader
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.client.gui.components.SelectableEntry
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.client.event.ScreenEvent

class LevelSelectionScreen implements BundleEntrypoint {
    static final def LEVEL_SELECTION_SCREEN_IDENTIFIER = "main_menu.level_selection"
    static final def LEVEL_SELECTION_TAB_VARIABLE = "level_selection_tab"

    static LevelSelectionList levelList
    static def prevTab

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Init.Pre.class, {
            if (
                !(it.screen instanceof CustomGuiBaseScreen) ||
                ((CustomGuiBaseScreen)it.screen).identifier != LEVEL_SELECTION_SCREEN_IDENTIFIER
            ) return

            def levelListWidth = (int)Math.floor(it.screen.width * (3/5) - 25)
            def levelListHeight = (int)Math.floor(it.screen.height * (11/13) - 40)

            levelList = new LevelSelectionList(
                Minecraft.getInstance(),
                levelListWidth,
                levelListHeight,
                (int)Math.floor(it.screen.width - levelListWidth - (it.screen.height * (1/13))),
                (int)Math.floor((it.screen.height / 2) - (levelListHeight / 2) + 20) // TODO: in levelpacks, account for search bar not being there
            )

            prevTab = null
            it.addListener(levelList)
        })
        BundleEvents.custom(ScreenEvent.Render.Pre.class, {
            if (levelList == null) return

            def tab = Integer.valueOf(VariableHandler.getVariable(LEVEL_SELECTION_TAB_VARIABLE).value)
            if (tab == prevTab) return

            levelList.clearEntries()
            levelList.originalEntries = []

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
        LevelLoader.levelIds.forEach {
            def entry = new LevelSelectionList.Entry(it)
            levelList.originalEntries.push(entry)
            levelList.addEntry(entry)
        }
    }
    static void renderSearchTab(LevelSelectionList levelList, Screen screen) {

    }

    static class LevelSelectionList extends ObjectSelectionList<Entry> {
        static def FM_LEVEL_SEARCHBAR_VARIABLE_NAME = "level_searchbar"
        static def FM_SELECTED_LEVELID_VARIABLE_NAME = "selected_levelid" // TODO: fix play button
        static def FM_SELECTED_LEVELINFO_VARIABLE_NAME = "selected_levelinfo"
        static def FM_LEVEL_SELECTED_VARIABLE_NAME = "level_selected"

        static def HORIZONTAL_MARGIN = 5
        static def ITEM_HEIGHT = 80

        def searchBar = ""
        ArrayList<Entry> originalEntries = []

        LevelSelectionList(Minecraft minecraft, int width, int height, int x, int y) {
            super(minecraft, width, height, 0, ITEM_HEIGHT)
            setPosition(x, y)
        }

        @Override
        protected void extractListSeparators(GuiGraphicsExtractor graphics) {}
        @Override
        protected void extractListBackground(GuiGraphicsExtractor graphics) {}
        @Override
        void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
            super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTicks)

            def newSearchbar = VariableHandler.variableExists(FM_LEVEL_SEARCHBAR_VARIABLE_NAME) ? VariableHandler.getVariable(FM_LEVEL_SEARCHBAR_VARIABLE_NAME).value : ""
            if (newSearchbar == searchBar) return

            searchBar = newSearchbar
            def lowerSearchBar = searchBar.toLowerCase()

            removeEntries(originalEntries)
            originalEntries.forEach {
                if (
                    !searchBar || (
                        it.levelId.toLowerCase().contains(lowerSearchBar) ||
                        it.levelInfo.name().toLowerCase().contains(lowerSearchBar) ||
                        it.levelInfo.author().toLowerCase().contains(lowerSearchBar) ||
                        it.levelInfo.description().toLowerCase().contains(lowerSearchBar) ||
                        it.trackInfo.format().toLowerCase().contains(lowerSearchBar)
                    )
                ) addEntry(it)
            }
        }

        @Override
        int getRowLeft() {
            return this.getX() + HORIZONTAL_MARGIN
        }
        @Override
        int getRowWidth() {
            return this.getWidth() - (HORIZONTAL_MARGIN * 2)
        }

        int addEntry(Entry entry) {
            return super.addEntry(entry, this.defaultEntryHeight)
        }
        @Override
        void setSelected(Entry selected) { // TODO: protocol version checking
            super.setSelected(selected)

            VariableHandler.setVariable(FM_SELECTED_LEVELID_VARIABLE_NAME, selected == null ? "" : selected.levelId)
            if (selected != null) {
                def info = selected.levelInfo
//                "name": "${info.name()}"
                VariableHandler.setVariable(FM_SELECTED_LEVELINFO_VARIABLE_NAME, "{\"name\": \"${info.name()}\", \"author\": \"${info.author()}\", \"description\": \"${info.description()}\", \"track\": \"${selected.trackInfo.format()}\", \"difficulty\": \"-\"}") // TODO: difficulty colors and info
            } else VariableHandler.setVariable(FM_SELECTED_LEVELINFO_VARIABLE_NAME, "{}")
            VariableHandler.setVariable(FM_LEVEL_SELECTED_VARIABLE_NAME, (selected == null ? "0" : "1"))

            FileIO.list(FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"]).forEach {
                FileIO.delete(it)
            }
            if (selected != null) FileIO.copy(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${selected.levelId}.png"), FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"].resolve("${selected.levelId}.png"))
        }

        static class Entry extends ObjectSelectionList.Entry<Entry> implements SelectableEntry {
            static def INNER_MARGIN = 5
            static def ICON_SIZE = ITEM_HEIGHT - (INNER_MARGIN * 2) - 4

            static def NAME_WIDGET_SIZE = 2.5
            static def AUTHOR_WIDGET_SIZE = 1.5
            static def DESC_WIDGET_SIZE = 1
            static def TRACK_WIDGET_SIZE = 1

            String levelId
            LevelInfo levelInfo
            TrackInfo trackInfo

            Entry(String levelId) { // TODO: builder for online levels
                this.levelId = levelId
                this.levelInfo = LevelLoader.levelIdToInfo[levelId]
                this.trackInfo = LevelLoader.levelIdToTrackInfo[levelId]
            }

            @Override
            void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
                graphics.fill(this.getContentX() - 1, this.getContentY() - 1, this.getContentRight() + 1, this.getContentBottom() + 1, (int)(0x66010101)) // BG
                graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    Common.id(HelperFunctions.BUNDLE_ID, "textures/level_icon/${levelId}"),
                    this.getContentX() + INNER_MARGIN,
                    this.getContentY() + INNER_MARGIN,
                    0.0F, 0.0F,
                    ICON_SIZE, ICON_SIZE,
                    ICON_SIZE, ICON_SIZE
                ) // Icon

                // Text
                def font = Minecraft.getInstance().font

                def nameWidget = new StringWidget(Component.literal(levelInfo.name()), font)
                nameWidget.setPosition(
                    (int)((this.getContentX() + INNER_MARGIN + ICON_SIZE + 8) / NAME_WIDGET_SIZE),
                    (int)(((this.getContentY() + INNER_MARGIN + 1) / NAME_WIDGET_SIZE))
                )
                renderText(
                    graphics,
                    nameWidget,
                    NAME_WIDGET_SIZE,
                    mouseX,
                    mouseY,
                    partialTicks
                )

                def authorWidget = new StringWidget(Component.literal("by ${levelInfo.author()}").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.DARK_GRAY), font)
                authorWidget.setPosition(
                    (int)((this.getContentX() + INNER_MARGIN + ICON_SIZE + ((8 + nameWidget.width) * NAME_WIDGET_SIZE) - 4) / AUTHOR_WIDGET_SIZE),
                    (int)(((this.getContentY() + INNER_MARGIN + ((nameWidget.height * NAME_WIDGET_SIZE) - (authorWidget.height * AUTHOR_WIDGET_SIZE))) / AUTHOR_WIDGET_SIZE))
                )
                renderText(
                    graphics,
                    authorWidget,
                    AUTHOR_WIDGET_SIZE,
                    mouseX,
                    mouseY,
                    partialTicks
                )

                def descWidget = new StringWidget(Component.literal(levelInfo.description()).withStyle(ChatFormatting.GRAY), font)
                descWidget.setPosition(
                    (int)((this.getContentX() + INNER_MARGIN + ICON_SIZE + 8) / DESC_WIDGET_SIZE),
                    (int)(((this.getContentY() + INNER_MARGIN + (nameWidget.height * NAME_WIDGET_SIZE) + 4) / DESC_WIDGET_SIZE))
                )
                renderText(
                    graphics,
                    descWidget,
                    DESC_WIDGET_SIZE,
                    mouseX,
                    mouseY,
                    partialTicks
                )

                def trackWidget = new StringWidget(Component.literal("♫ ${trackInfo.format()}").withStyle(ChatFormatting.GRAY), font)
                trackWidget.setPosition(
                    (int)((this.getContentX() + INNER_MARGIN + ICON_SIZE + 8) / TRACK_WIDGET_SIZE),
                    (int)(((this.getContentY() + ITEM_HEIGHT - 4 - INNER_MARGIN - 8) / TRACK_WIDGET_SIZE))
                )
                renderText(
                    graphics,
                    trackWidget,
                    TRACK_WIDGET_SIZE,
                    mouseX,
                    mouseY,
                    partialTicks
                )
            }
            @Override
            Component getNarration() {
                return Component.empty()
            }

            private static void renderText(GuiGraphicsExtractor graphics, StringWidget widget, float size, int mouseX, int mouseY, float partialTicks) {
                graphics.pose().pushMatrix()
                graphics.pose().scale(size, size)
                widget.extractRenderState(
                    graphics,
                    (int)(mouseX / size),
                    (int)(mouseY / size),
                    partialTicks
                )
                graphics.pose().popMatrix()
            }
        }
    }
}
