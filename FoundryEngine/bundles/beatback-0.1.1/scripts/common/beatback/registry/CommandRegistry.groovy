package common.beatback.registry

import com.mojang.brigadier.arguments.DoubleArgumentType
import common.beatback.lib.HelperFunctions
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.CommandEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.irisshaders.iris.Iris
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.ListTag
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.Permissions
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.portal.TeleportTransition
import net.minecraft.world.phys.Vec3

class CommandRegistry implements BundleEntrypoint {
    @Override
    void onLoad() {
        CommandEvents.register {
            def dispatcher = it.dispatcher
            dispatcher.register(
                Commands.literal("beatback_debug")
                    .requires {it.permissions().hasPermission(Permissions.COMMANDS_ADMIN)}
                    .then(Commands.literal("set_speed").then(Commands.argument("speed", DoubleArgumentType.doubleArg())
                        .executes {
                            BeatbackData.INSTANCE.speed = DoubleArgumentType.getDouble(it, "speed")
                            return 1
                        }
                    ))
                    .then(Commands.literal("toggle_build").executes {
//                        it.source.server.commands.performPrefixedCommand(
//                            it.source.player.createCommandSourceStack(),
//                            "stopsound ${it.source.player.name.string}"
//                        )
                        BeatbackData.INSTANCE.buildMode = !BeatbackData.INSTANCE.buildMode
                        return 1
                    })
                    .then(Commands.literal("start_test_map").executes {
                        startTestMap(it.source.player)
                        return 1
                    })
                    .then(Commands.literal("print_triggers").executes {
                        println("Triggers: ${BeatbackData.INSTANCE.triggersInLevel}")
                        println("Startposes: ${BeatbackData.INSTANCE.startposesInLevel}")
                        return 1
                    })
//                    .then(Commands.literal("reload_shaders").executes {
//                        Iris.reload()
//                        return 1
//                    })
                    .then(Commands.literal("clear_trigger_locations").executes {
                        BeatbackData.INSTANCE.triggersInLevel.forEach {p ->
                            it.source.level.setBlock(new BlockPos(
                                ((ListTag)p).getInt(0).get(),
                                ((ListTag)p).getInt(1).get(),
                                ((ListTag)p).getInt(2).get()
                            ), Blocks.AIR.defaultBlockState(), 3)
                        }
                        BeatbackData.INSTANCE.triggersInLevel = new ListTag(0)

                        return 1
                    })
            )
        }
        // TODO: remove chat gui and most guis
//        PlayerEvents.chat { // TEST
//            if (it.message.string == "start") startTestMap(it.player)
//            else if (it.message.string == "stop") {
//                it.player.level().server.commands.performPrefixedCommand(
//                    it.player.createCommandSourceStack(),
//                    "stopsound ${it.player.name.string}"
//                )
//                BeatbackData.INSTANCE.buildMode = !BeatbackData.INSTANCE.buildMode
//            }
//        }
    }
    @Override
    void onUnload() {}

    static void startTestMap(ServerPlayer player) {
        def server = player.level().server

        player.setGameMode(GameType.SURVIVAL)
        player.teleport(new TeleportTransition(
            server.getLevel(ResourceKey.create(Registries.DIMENSION, HelperFunctions.id("level_dim"))),
            new Vec3(0, 1, 0), Vec3.ZERO,
            0, 0, TeleportTransition.DO_NOTHING
        ))
        BeatbackData.INSTANCE.speed = (117.012 / 60) * 4
//        GameData.INSTANCE.speed = 16

//        println("playsound beatback:music.beatback_test_map master ${player.name.string} ~ ~ ~")
        server.commands.performPrefixedCommand(
            player.createCommandSourceStack(),
            "stopsound ${player.name.string}"
        )
        server.commands.performPrefixedCommand(
            player.createCommandSourceStack(),
            "playsound beatback:music.beatback_test_map master ${player.name.string} ~ ~ ~"
        )
        BeatbackData.INSTANCE.buildMode = false
    }
}
