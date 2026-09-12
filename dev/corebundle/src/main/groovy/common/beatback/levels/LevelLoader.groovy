package common.beatback.levels

import common.beatback.game.triggers.TriggerPlayHandler
import common.beatback.lib.HelperFunctions
import common.beatback.registry.CommandRegistry
import common.beatback.session.BeatbackData
import de.keksuccino.fancymenu.customization.action.actions.level.EnterWorldAction
import de.luckymcdev.foundryengine.common.Common
import de.luckymcdev.foundryengine.common.event.BundleEvents
import de.luckymcdev.foundryengine.common.event.ClientEvents
import de.luckymcdev.foundryengine.common.event.PlayerEvents
import de.luckymcdev.foundryengine.common.event.ServerEvents
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.world.StorageSourceManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.core.registries.Registries
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.GameType
import net.minecraft.world.level.portal.TeleportTransition
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.ScreenEvent

class LevelLoader implements BundleEntrypoint {
    public static final def LEVELS_INSTANCE_SUBDIRECTORY = "levels"

    public static final def FM_LEVEL_VARIABLE_NAME = "level_to_open"
    public static final def FM_RESTART_VARIABLE_NAME = "restart_level"

    public static String currentlyOpenedLevel
    public static String currentlyOpenedInstance

    @Override
    void onLoad() {
        ClientEvents.tick {
            if (VariableHandler.variableExists(FM_RESTART_VARIABLE_NAME)) {
                VariableHandler.removeVariable(FM_RESTART_VARIABLE_NAME)
                openLevel(currentlyOpenedLevel)
                return
            }

            if (!VariableHandler.variableExists(FM_LEVEL_VARIABLE_NAME)) return
            def levelId = VariableHandler.getVariable(FM_LEVEL_VARIABLE_NAME).getValue()
            VariableHandler.removeVariable(FM_LEVEL_VARIABLE_NAME)

            openLevel(levelId)
        }

        PlayerEvents.loggedIn {
            if (currentlyOpenedInstance == null || !(it.entity instanceof ServerPlayer)) return

            // TODO: remove hunger from hud as well
            // CommandRegistry.startTestMap((ServerPlayer)it.entity) // TEST
            startLevel((ServerPlayer)it.entity)
        }
        PlayerEvents.loggedOut {
            if (currentlyOpenedInstance == null) return

            currentlyOpenedLevel = null
            currentlyOpenedInstance = null
            StorageSourceManager.deleteInstance(currentlyOpenedInstance) // This technically doesnt delete everything so I also clear whenever a new instance is opened, keep in mind
        }
        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (
                currentlyOpenedInstance == null ||
                !(it.getNewScreen() instanceof DeathScreen) ||
                VariableHandler.getVariable("enable_death_screen").value == "1"
            ) return
            it.setCanceled(true)

            restartLevel() // TODO: add x tick delay
        })
    }
    @Override
    void onUnload() {
        StorageSourceManager.clearInstanced()
    }

    public static String instanceLevel(String levelId) {
        // println(levelId) // TEST
        def instanceLevelId = "${levelId}_${UUID.randomUUID().toString()}"

        def levelsSubDir = Minecraft.getInstance().gameDirectory.toPath().resolve(LEVELS_INSTANCE_SUBDIRECTORY)
        StorageSourceManager.ensureInstanced(instanceLevelId, StorageSourceManager.resolveWorldPath(levelsSubDir, levelId))
        return instanceLevelId
    }

    public static void openLevel(String levelId) {
        if (levelId == null) return

        if (Minecraft.getInstance().level != null) Minecraft.getInstance().disconnect(new TitleScreen(), true)
        StorageSourceManager.clearInstanced()

        currentlyOpenedLevel = levelId
        currentlyOpenedInstance = instanceLevel(levelId)

        BeatbackData.INSTANCE.tiltingRight = false
        BeatbackData.INSTANCE.tiltingLeft = false
        BeatbackData.INSTANCE.breakingBlocks = false

        new EnterWorldAction().execute(currentlyOpenedInstance)
    }
    public static void restartLevel() {
        openLevel(currentlyOpenedLevel)
    }

    public static void startLevel(ServerPlayer player) {
        def server = player.level().server

        player.setGameMode(GameType.SURVIVAL) // TODO: add inventory set trigger
        player.inventory.selectedSlot = 0
        player.connection.send(new ClientboundSetHeldSlotPacket(0))
        player.teleport(new TeleportTransition(
            HelperFunctions.getLevelDim(server),
            new Vec3(0, 1, 0), Vec3.ZERO,
            0, 0, TeleportTransition.DO_NOTHING
        ))
        BeatbackData.INSTANCE.speed = 0

        TriggerPlayHandler.calculateSortedTriggers()
        server.commands.performPrefixedCommand(
            player.createCommandSourceStack(),
            "stopsound ${player.name.string}"
        )
        server.commands.performPrefixedCommand(
            player.createCommandSourceStack(),
            "playsound beatback:music.beatback_test_map master ${player.name.string} ~ ~ ~" // TODO: play the correct map song
        )
        BeatbackData.INSTANCE.buildMode = false
        BeatbackData.INSTANCE.won = false
    }
}