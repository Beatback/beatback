package common.beatback.levels.gui

import common.beatback.levels.FileOrganizer
import common.beatback.levels.LevelLoader
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.LevelRating
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.util.common.FileIO
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.*
import net.minecraft.network.chat.Component

class LevelListWidget<T extends Entry> extends ObjectSelectionList<T> {
    static def FM_SELECTED_LEVELID_VARIABLE_NAME = "selected_levelid"
    static def FM_LEVEL_SEARCHBAR_VARIABLE_NAME = "level_searchbar"
    static def FM_SELECTED_LEVELINFO_VARIABLE_NAME = "selected_levelinfo"
    static def FM_LEVEL_SELECTED_VARIABLE_NAME = "level_selected"
    static def FM_SELECTED_LEVEL_INCOMPAT_VARIABLE_NAME = "selected_level_incompatible_protocol"

    static def HORIZONTAL_MARGIN = 5
    static def ITEM_HEIGHT = 80

    static Font font

    def searchBar = ""
    def displayLock = false
    ArrayList<T> originalEntries = []

    LevelListWidget(Minecraft minecraft, int width, int height, int x, int y) {
        super(minecraft, width, height, 0, ITEM_HEIGHT)
        setPosition(x, y)
    }

    @Override
    protected void extractListSeparators(GuiGraphicsExtractor graphics) {}
    @Override
    protected void extractListBackground(GuiGraphicsExtractor graphics) {}
    @Override
    void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        if (displayLock) return
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTicks)

        def newSearchbar = VariableHandler.variableExists(FM_LEVEL_SEARCHBAR_VARIABLE_NAME) ? VariableHandler.getVariable(FM_LEVEL_SEARCHBAR_VARIABLE_NAME).value : ""
        if (newSearchbar == searchBar) return
        searchBar = newSearchbar

        removeEntries(originalEntries)
        originalEntries.forEach {
            if (searchBarCheck(it)) addEntry(it)
        }
        onSearchBarUpdate()
    }
    Boolean searchBarCheck(T entry) {
        def lowerSearchBar = this.searchBar.toLowerCase()
        return (!lowerSearchBar || (
            entry.levelId.toLowerCase().contains(lowerSearchBar) ||
            entry.levelInfo.name().toLowerCase().contains(lowerSearchBar) ||
            entry.levelInfo.author().toLowerCase().contains(lowerSearchBar) ||
            entry.levelInfo.description().toLowerCase().contains(lowerSearchBar) ||
            entry.trackInfo.format().toLowerCase().contains(lowerSearchBar)
        ))
    }
    void onSearchBarUpdate() {}

    @Override
    int getRowLeft() {
        return this.getX() + HORIZONTAL_MARGIN
    }
    @Override
    int getRowWidth() {
        return this.getWidth() - (HORIZONTAL_MARGIN * 2)
    }

    int addEntry(T entry) {
        return super.addEntry(entry, this.defaultEntryHeight)
    }
    int addOriginalEntry(T entry) {
        originalEntries.push(entry)
        return addEntry(entry)
    }

    @Override
    void setSelected(T selected) {
        super.setSelected(selected)
        VariableHandler.setVariable(FM_SELECTED_LEVELID_VARIABLE_NAME, selected == null ? "" : selected.levelId)

        if (selected != null) {
            def info = selected.levelInfo
            def rating = LevelLoader.levelRatings.containsKey(selected.levelId) ? LevelLoader.levelRatings.get(selected.levelId) : LevelRating.DEFAULT
//                "name": "${info.name()}"
            VariableHandler.setVariable(FM_SELECTED_LEVELINFO_VARIABLE_NAME, "{\"name\": \"${info.name().replace('"', "'")}\", \"author\": \"${info.author().replace('"', "'")}\", \"description\": \"${info.description().replace('"', "'")}\", \"track\": \"${selected.trackInfo.format().replace('"', "'")}\", \"rating\": \"${rating.format()}\", \"rating_color\": \"${rating.difficulty().hexColor}\"}")
        } else VariableHandler.setVariable(FM_SELECTED_LEVELINFO_VARIABLE_NAME, "{}")

        VariableHandler.setVariable(FM_SELECTED_LEVEL_INCOMPAT_VARIABLE_NAME, (selected != null && !selected.levelInfo.isCompatible()) ? "1" : "0")
        VariableHandler.setVariable(FM_LEVEL_SELECTED_VARIABLE_NAME, (selected == null || !selected.levelId ? "0" : "1"))

        FileIO.list(FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"]).forEach {
            FileIO.delete(it)
        }
    }

    static abstract class Entry extends ObjectSelectionList.Entry<Entry> implements SelectableEntry {
        static def INNER_MARGIN = 5
        static def ICON_SIZE = ITEM_HEIGHT - (INNER_MARGIN * 2) - 4

        static def NAME_WIDGET_SIZE = 2.5
        static def TRACK_WIDGET_SIZE = 1

        static WidgetTooltipHolder incompatTooltipHolder = new WidgetTooltipHolder()
        static {
            incompatTooltipHolder.set(
                Tooltip.create(Component.empty()
                    .append(
                        Component.literal("This level was made in a newer version of Beatback.")
                            .withStyle(ChatFormatting.BOLD)
                    )
                    .append(
                        Component.literal(" Please update the modpack in order to access it!")
                    )
                )
            )
        }

        StringWidget nameWidget

        String levelId
        LevelInfo levelInfo
        TrackInfo trackInfo

        @Override
        void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
            graphics.fill(this.getContentX() - 1, this.getContentY() - 1, this.getContentRight() + 1, this.getContentBottom() + 1, (int)(0x66010101)) // BG
            extractIcon(graphics, mouseX, mouseY, hovering, partialTicks)

            // Text
            font = Minecraft.getInstance().font

            nameWidget = new StringWidget(Component.literal(HelperFunctions.ellipsisText(levelInfo.name(), 25)), font)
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

            def trackWidget = new StringWidget(Component.literal("♫ ${HelperFunctions.ellipsisText(trackInfo.format(), 70)}").withStyle(ChatFormatting.GRAY), font)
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

            extractExtraContent(graphics, mouseX, mouseY, hovering, partialTicks)

            // Incompatible overlay
            if (levelInfo.isCompatible()) return
            incompatTooltipHolder.refreshTooltipForNextRenderPass(graphics, mouseX, mouseY, hovering, focused, getRectangle())
            graphics.fill(this.getContentX() - 1, this.getContentY() - 1, this.getContentRight() + 1, this.getContentBottom() + 1, (int)(0x77010101))
        }
        abstract void extractIcon(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks)
        void extractExtraContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {}
        @Override
        Component getNarration() {
            return Component.empty()
        }

        protected static void renderText(GuiGraphicsExtractor graphics, StringWidget widget, float size, int mouseX, int mouseY, float partialTicks) {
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
