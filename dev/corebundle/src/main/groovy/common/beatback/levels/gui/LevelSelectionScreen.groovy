package common.beatback.levels.gui

import common.beatback.game.PercentageHandler
import common.beatback.levels.FileOrganizer
import common.beatback.levels.GithubAuth
import common.beatback.levels.LevelLoader
import common.beatback.levels.info.LevelInfo
import common.beatback.levels.info.LevelRating
import common.beatback.levels.info.TrackInfo
import common.beatback.lib.HelperFunctions
import common.beatback.lib.PrettyButton
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.SelectableEntry
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.util.ARGB
import net.neoforged.neoforge.client.event.ScreenEvent
import org.jspecify.annotations.Nullable

class LevelSelectionScreen implements BundleEntrypoint {
    static final def LEVEL_SELECTION_SCREEN_IDENTIFIER = "main_menu.level_selection"
    static final def LEVEL_SELECTION_TAB_VARIABLE = "level_selection_tab"
    static final def RELOAD_LEVELS_VARIABLE_NAME = "reload_levels"
    static final def SELECTED_LEVEL_LOCAL_VARIABLE_NAME = "selected_level_local"
    static final def SELECTED_LEVEL_UPDATE_AVAILABLE_VARIABLE_NAME = "selected_level_update_available"
    static final def FIRST_ONLINE_LEVEL_LOAD_VARIABLE_NAME = "first_online_level_load"
    static final def SEARCH_SORT_TYPE_VARIABLE_NAME = "search_sort_type"

    static final def SEARCH_LOAD_COUNT_PER_EACH = 5

    static LevelSelectionList levelList
    static Integer prevTab
    static boolean loadingLevels = false
    static SortType prevSortType = SortType.DEFAULT

    static LinkedHashMap<String, LevelSelectionList.Entry> retrievedOnlineLevelEntries = []
    static Thread updatingOnlineLevelsThread = null

    enum SortType {
        DEFAULT,
        RECENTLY_RATED
    }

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

            setListTab(tab, it.screen)
        })
        ClientEvents.tick {
            if (!VariableHandler.variableExists(SEARCH_SORT_TYPE_VARIABLE_NAME)) VariableHandler.setVariable(SEARCH_SORT_TYPE_VARIABLE_NAME, "1")
            def sortType = Integer.valueOf(VariableHandler.getVariable(SEARCH_SORT_TYPE_VARIABLE_NAME).value)
            if (prevSortType.ordinal() != sortType && prevTab == 2) {
                prevSortType = SortType.values()[sortType]
                retrievedOnlineLevelEntries = []
                setListTab(prevTab, null)
                return
            }

            if (!VariableHandler.variableExists(RELOAD_LEVELS_VARIABLE_NAME)) return
            VariableHandler.removeVariable(RELOAD_LEVELS_VARIABLE_NAME)

            switch (prevTab) {
                case 1:
                    FileOrganizer.regenerateCaches()
                    break
                case 2:
                    retrievedOnlineLevelEntries = []
                    new Thread({FileOrganizer.generateRatings()}).start()
                    break
            }

            if (prevTab != null) setListTab(prevTab, null)
        }
    }
    @Override
    void onUnload() {}

    static void setListTab(Integer tab, @Nullable Screen screen) {
        if (screen == null) screen == Minecraft.getInstance().screen

        levelList.clearEntries()
        levelList.originalEntries = []
        levelList.setScrollAmount(0)

        switch (tab) {
            case 0:
                renderLevelpacksTab(levelList, screen)
                break
            case 1:
                renderSavedTab(levelList, screen)
                break
            case 2:
                renderSearchTab(levelList, screen)
                break
        }
        prevTab = tab
    }

    static void renderLevelpacksTab(LevelSelectionList levelList, Screen screen) {

    }
    static void renderSavedTab(LevelSelectionList levelList, Screen screen) {
        LevelLoader.levelIds.forEach {
            def entry = new LevelSelectionList.LocalEntry(it)
            levelList.addOriginalEntry(entry)
        }
    }
    static void renderSearchTab(LevelSelectionList levelList, Screen screen) {
        if (!retrievedOnlineLevelEntries) {
            queueOnlineLevelGeneration()
            return
        }

        retrievedOnlineLevelEntries.values().forEach {
            if (levelList.searchBarCheck(it)) levelList.addOriginalEntry(it)
        }
        levelList.addEntry(new LevelSelectionList.LoadMoreEntry())
    }
    static void queueOnlineLevelGeneration() {
        if (updatingOnlineLevelsThread != null) {
            updatingOnlineLevelsThread.interrupt()
            updatingOnlineLevelsThread = null
        }

        updatingOnlineLevelsThread = new Thread({
            loadingLevels = true
            if (!retrievedOnlineLevelEntries.size()) VariableHandler.setVariable(FIRST_ONLINE_LEVEL_LOAD_VARIABLE_NAME, "1")

            try {
                generateOnlineLevels()
                if (Thread.currentThread().isInterrupted()) return
            } catch (InterruptedException e) {}

            VariableHandler.setVariable(FIRST_ONLINE_LEVEL_LOAD_VARIABLE_NAME, "0")
            loadingLevels = false

            if (prevTab == 2) {
                levelList.displayLock = true
                levelList.clearEntries()
                levelList.originalEntries = []
                levelList.displayLock = false
                renderSearchTab(levelList, Minecraft.getInstance().screen)
            }
            updatingOnlineLevelsThread = null
        })
        updatingOnlineLevelsThread.start()
    }
    static void generateOnlineLevels() {
        def levelJsons = GithubAuth.retrieveOnlineLevels(prevSortType, {
            return (
                !retrievedOnlineLevelEntries.keySet().contains(it) &&
                (!levelList.searchBar || it.toLowerCase().contains(levelList.searchBar.toLowerCase()))
            )
        }, retrievedOnlineLevelEntries.size() + SEARCH_LOAD_COUNT_PER_EACH)
        levelJsons.forEach {
            def id = it.getA()
            def info = it.getB()

            FileIO.writeBytes(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${id}.png"), Base64.decoder.decode(info.get("icon").getAsString()))
            FileOrganizer.loadTrackCoverAsTexture(id)

            retrievedOnlineLevelEntries.put(id, new LevelSelectionList.Entry(
                id,
                LevelInfo.fromJSON(info),
                TrackInfo.fromFormat(info.get("track").getAsString())
            ))
        }
    }

    static class LevelSelectionList extends LevelListWidget<Entry> {
        LevelSelectionList(Minecraft minecraft, int width, int height, int x, int y) {
            super(minecraft, width, height, x, y)
        }

        @Override
        void setSelected(Entry selected) { // TODO: protocol version checking
            super.setSelected(selected)
            if (selected == null) return

            def localLevel = LevelLoader.levelIds.contains(selected.levelId)
            VariableHandler.setVariable(SELECTED_LEVEL_LOCAL_VARIABLE_NAME, localLevel ? "1" : "0")
            VariableHandler.setVariable(SELECTED_LEVEL_UPDATE_AVAILABLE_VARIABLE_NAME, (
                prevTab == 2 &&
                localLevel &&
                retrievedOnlineLevelEntries.containsKey(selected.levelId) &&
                retrievedOnlineLevelEntries.get(selected.levelId).levelInfo.editedTimestamp() > LevelLoader.levelIdToInfo[selected.levelId].editedTimestamp()
//                retrievedOnlineLevelEntries.get(selected.levelId).levelInfo.editedTimestamp() >= LevelLoader.levelIdToInfo[selected.levelId].editedTimestamp() // ! TEST
            ) ? "1" : "0")
            if (!(selected instanceof LoadMoreEntry)) FileIO.copy(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${selected.levelId}.png"), FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"].resolve("${selected.levelId}.png"))
        }
        @Override
        void onSearchBarUpdate() {
            if (prevTab == 2) queueOnlineLevelGeneration()
        }

        static class Entry extends LevelListWidget.Entry implements SelectableEntry {
            static def AUTHOR_WIDGET_SIZE = 1.5
            static def DESC_WIDGET_SIZE = 1
            static def PERCENT_WIDGET_SIZE = 1.25
            static def ATTEMPT_WIDGET_SIZE = 1

            LevelRating rating

            Entry(String levelId, LevelInfo levelInfo, TrackInfo trackInfo) {
                this.levelId = levelId
                this.levelInfo = levelInfo
                this.trackInfo = trackInfo

                this.rating = LevelLoader.levelRatings.containsKey(levelId) ? LevelLoader.levelRatings.get(levelId) : LevelRating.DEFAULT
            }

            @Override
            void extractExtraContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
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

                def descWidget = new StringWidget(Component.literal(HelperFunctions.ellipsisText(levelInfo.description(), 60)).withStyle(ChatFormatting.GRAY), font)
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

                // Difficulty marker
                def markerHeight = this.getHeight() - 2
                def markerWidth = (int)(Math.floor(markerHeight * (860 / 512)))
                graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    HelperFunctions.id("textures/gui/difficulty_markings/${this.rating.difficulty().ordinal()}.png"),
                    this.getContentX() + this.width - markerWidth,
                    this.getContentY() - 1,
                    0.0F, 0.0F,
                    markerWidth, markerHeight,
                    markerWidth, markerHeight,
                    (int)0x55FFFFFF
                )

                def attempts = PercentageHandler.getAttemptsForLevel(this.levelId)
                if (attempts == 0) return
                def percentage = PercentageHandler.getPercentageForLevel(this.levelId)

                if (percentage < 100) {
                    def percentWidget = new StringWidget(Component.literal("${(Integer) Math.floor(percentage)}%"), font)
                    percentWidget.setPosition(
                        (int)((this.getContentX() + this.contentWidth - INNER_MARGIN) / PERCENT_WIDGET_SIZE) - percentWidget.width,
                        (int)((this.getContentY() + INNER_MARGIN + 1) / PERCENT_WIDGET_SIZE),
                    )
                    renderText(
                        graphics,
                        percentWidget,
                        PERCENT_WIDGET_SIZE,
                        mouseX,
                        mouseY,
                        partialTicks
                    )
                } else {
                    def iconSize = 16
                    graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        Common.mId("textures/gui/sprites/container/beacon/confirm.png"),
                        this.getContentX() + this.contentWidth - iconSize - INNER_MARGIN,
                        this.getContentY() + INNER_MARGIN - 1,
                        0.0F, 0.0F,
                        iconSize, iconSize,
                        iconSize, iconSize,
                        (int)0xFFFFFFFF
                    )
                }

                def attemptsWidget = new StringWidget(Component.literal("${attempts} attempt${attempts > 1 ? "s" : ""}"), font)
                attemptsWidget.setPosition(
                    (int)((this.getContentX() + this.contentWidth - INNER_MARGIN) / ATTEMPT_WIDGET_SIZE) - attemptsWidget.width,
                    (int)((this.getContentY() + this.contentHeight - INNER_MARGIN) / ATTEMPT_WIDGET_SIZE) - attemptsWidget.height
                )
                renderText(
                    graphics,
                    attemptsWidget,
                    ATTEMPT_WIDGET_SIZE,
                    mouseX,
                    mouseY,
                    partialTicks
                )
            }
            @Override
            void extractIcon(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
                graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    HelperFunctions.id("textures/level_icon/${levelId}"),
                    this.getContentX() + INNER_MARGIN,
                    this.getContentY() + INNER_MARGIN,
                    0.0F, 0.0F,
                    ICON_SIZE, ICON_SIZE,
                    ICON_SIZE, ICON_SIZE
                )
            }
        }
        static class LocalEntry extends Entry {
            LocalEntry(String levelId) {
                super(levelId, LevelLoader.levelIdToInfo[levelId], LevelLoader.levelIdToTrackInfo[levelId])
            }
        }
        static class LoadMoreEntry extends Entry {
            def button = new PrettyButton(Component.literal("Load more levels"), Component.literal("Loading..."), {queueOnlineLevelGeneration()})
            LoadMoreEntry() {
                super("", LevelInfo.EMPTY, TrackInfo.DEFAULT)
            }

            @Override
            void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
                setHeight((Integer)(Math.floor(ITEM_HEIGHT / 2)))

                button.setPosition(this.getContentX() - 2, this.getContentY() - 2)
                button.setSize(width, height)
                button.getMessage()

                button.active = !loadingLevels
                button.extractRenderState(
                    graphics,
                    mouseX,
                    mouseY,
                    partialTicks
                )
            }
            @Override
            void extractIcon(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {}

            @Override
            boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
                return button.mouseClicked(event, doubleClick)
            }
            @Override
            boolean mouseReleased(MouseButtonEvent event) {
                return button.mouseReleased(event)
            }
        }
    }

}
