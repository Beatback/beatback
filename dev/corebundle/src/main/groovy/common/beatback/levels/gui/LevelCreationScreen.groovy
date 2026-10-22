package common.beatback.levels.gui

import com.mojang.blaze3d.platform.NativeImage
import common.beatback.levels.FileOrganizer
import common.beatback.levels.info.LevelInfo
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.keksuccino.fancymenu.customization.customgui.CustomGuiBaseScreen
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.SelectableEntry
import net.minecraft.client.gui.screens.FaviconTexture
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.GameType
import net.minecraft.world.level.LevelSettings
import net.minecraft.world.level.WorldDataConfiguration
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.FlatLevelSource
import net.minecraft.world.level.levelgen.WorldDimensions
import net.minecraft.world.level.levelgen.WorldOptions
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings
import net.minecraft.world.level.levelgen.presets.WorldPresets
import net.minecraft.world.level.storage.LevelSummary
import net.neoforged.neoforge.client.event.ScreenEvent

import java.nio.file.Path

class LevelCreationScreen implements BundleEntrypoint {
    static final def LEVEL_CREATION_SCREEN_IDENTIFIER = "main_menu.level_creation"
    static final def RELOAD_WORLDS_VARIABLE_NAME = "reload_worlds"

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

            reloadListEntries()
        })
        ClientEvents.tick {
            if (!VariableHandler.variableExists(RELOAD_WORLDS_VARIABLE_NAME)) return
            VariableHandler.removeVariable(RELOAD_WORLDS_VARIABLE_NAME)

            reloadListEntries()
        }
    }
    @Override
    void onUnload() {}

    static void reloadListEntries() {
        def levelSource = Minecraft.getInstance().levelSource
        def levels = levelSource.loadLevelSummaries(levelSource.findLevelCandidates()).get()

        levelList.clearEntries()
        levelList.originalEntries = []

        levels.forEach {
            def entry = new LevelCreationList.Entry(it)
            levelList.addOriginalEntry(entry)
        }
    }

    static class LevelCreationList extends LevelListWidget<Entry> {
        LevelCreationList(Minecraft minecraft, int width, int height, int x, int y) {
            super(minecraft, width, height, x, y)
        }

        @Override
        void setSelected(Entry selected) { // TODO: make icons generate a bit after world creation so they are in the building dimension? or regen them sometimes?
            super.setSelected(selected)
            if (
                selected != null &&
                FileIO.exists(selected.iconFile)
            ) FileIO.copy(selected.iconFile, FileOrganizer.DEFAULT_SUBDIRS["config/fancymenu/assets/selected_level"].resolve("__${selected.levelId}.png"))
        }

        static class Entry extends LevelListWidget.Entry implements SelectableEntry {
            Path songFile = null

            Path iconFile
            FaviconTexture icon

            Entry(LevelSummary level) {
                this.levelId = level.levelId
                this.levelInfo = new LevelInfo(
                    level.levelName,
                    "", // GithubAuth.githubName ?: minecraft.player.name.string
                    "",
                    HelperFunctions.CURRENT_PROTOCOL_VERSION
                )

                String ext = null
                FileIO.list(FileIO.gameDir().resolve("saves/${levelId}")).forEach {
                    def fileName = it.fileName.toString()
                    if (!fileName.contains(".")) return // TODO: test

                    def tryExt = fileName.split("\\.", 2)[1]
                    if (FileOrganizer.SONG_EXTS.contains(tryExt)) {
                        this.songFile = it
                        ext = tryExt
                    }
                }
                this.trackInfo = FileOrganizer.extractTrackInfo(this.songFile != null ? FileIO.readBytes(this.songFile) : null, ext)

                this.iconFile = FileIO.gameDir().resolve("saves/${levelId}/icon.png")
                this.icon = FaviconTexture.forWorld(Minecraft.getInstance().textureManager, levelId)
                loadIcon()
            }

            @Override
            void extractIcon(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovering, float partialTicks) {
                graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    icon.textureLocation(),
                    this.getContentX() + INNER_MARGIN,
                    this.getContentY() + INNER_MARGIN,
                    0.0F, 0.0F,
                    ICON_SIZE, ICON_SIZE,
                    ICON_SIZE, ICON_SIZE
                )
            }
            private void loadIcon() {
                boolean shouldHaveIcon = this.iconFile != null && FileIO.exists(this.iconFile)
                if (shouldHaveIcon) {
                    InputStream stream = new ByteArrayInputStream(FileIO.readBytes(this.iconFile))
                    this.icon.upload(NativeImage.read(stream))
                } else {
                    this.icon.clear()
                }
            }
        }
    }
}
