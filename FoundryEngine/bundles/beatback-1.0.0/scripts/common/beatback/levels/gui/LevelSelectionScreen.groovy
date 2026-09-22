package common.beatback.levels.gui

import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen
import net.minecraft.client.gui.screens.worldselection.WorldCreationGameRulesScreen
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.client.event.ScreenEvent

class LevelSelectionScreen implements BundleEntrypoint {
    final def LEVEL_SELECTION_SCREEN_IDENTIFIER = "main_menu.level_selection"
    final def LEVEL_SELECTION_TAB_VARIABLE = "level_selection_tab"

    def levelList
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
        println("levelpacks")
    }
    static void renderSavedTab(LevelSelectionList levelList, Screen screen) {
        println("saved")
    }
    static void renderSearchTab(LevelSelectionList levelList, Screen screen) {
        println("search")
    }

    static class LevelSelectionList extends ObjectSelectionList<WorldSelectionList.Entry> {
        LevelSelectionList(Minecraft minecraft, int width, int height, int x, int y) {
            super(minecraft, width, height, 0, 100)
            setPosition(x, y)
            CreateWorldScreen
        }

        @Override
        protected void extractListSeparators(GuiGraphicsExtractor graphics) {}
        @Override
        protected void extractListBackground(GuiGraphicsExtractor graphics) {}
    }
}
