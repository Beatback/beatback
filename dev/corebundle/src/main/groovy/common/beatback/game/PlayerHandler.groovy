package common.beatback.game

import common.beatback.levels.LevelLoader
import common.beatback.lib.HelperFunctions
import common.beatback.lib.Tweened
import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.BlockEvents
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.EntityEvents
import de.luckymcdev.foundryengine.event.common.PlayerEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Input
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.SlabType
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent
import net.neoforged.neoforge.client.event.ScreenEvent
import net.neoforged.neoforge.client.event.ViewportEvent
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import nl.requios.effortlessbuilding.screen.RadialMenu

class PlayerHandler implements BundleEntrypoint {
    final static def HITBOX_ERROR_CORRECTION = 0.26
    final static def IFRAME_TICK_COUNT = 5

    final static def MAX_TURN_ANGLE = 90

    final static def MAX_TILT_ANGLE = 10
    final static def TILT_SPEED = 1.5
    static def angle = new Tweened(0, 0, HelperFunctions::easeOutSine)

    final static def MOVE_SPEED = 0.15
    static def xPos = new Tweened(0.5, 0, HelperFunctions::easeOutSine)

    final static def DEFAULT_PLAY_FOV = 95
    final static def FOV_SPEED = 3
    static def fov = new Tweened(DEFAULT_PLAY_FOV, 0, HelperFunctions::easeOutCubic)

    static def tick = 0

    final static def PAD_MOMENTUMS = [ // TODO: fix pad and slope underside texture
        "green": .4,
        "yellow": 1,
        "red": 2
    ]

    static ArrayList<ItemStack> prevItems = []
    static boolean inventorySwapTriggered = false

    @Override
    void onLoad() {
        PlayerEvents.tick {
            it.entity.foodData.setFoodLevel(20)

            def entityReachAttr = it.entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE)
            def blockReachAttr = it.entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE)
            def blockBreakSpeed = it.entity.getAttribute(Attributes.BLOCK_BREAK_SPEED)
            if (BeatbackData.INSTANCE.buildMode) {
                if (entityReachAttr.getValue() < 3) entityReachAttr.setBaseValue(3)
                if (blockReachAttr.getValue() < 4.5) blockReachAttr.setBaseValue(4.5)
                if (entityReachAttr.getValue() < 1) blockBreakSpeed.setBaseValue(1)
                return
            }
            entityReachAttr.setBaseValue(2.5)
            blockReachAttr.setBaseValue(BeatbackData.INSTANCE.breakingBlocks ? 3.0 : 2.5)
            blockBreakSpeed.setBaseValue(BeatbackData.INSTANCE.breakingBlocks ? (
                Math.max(BeatbackData.INSTANCE.speed * 1.5, 1)
            ) : Math.max(BeatbackData.INSTANCE.speed / 3, 1.0)) // TODO: fix speed

            def blockPerTick = (1 / 20 * BeatbackData.INSTANCE.speed) / 2 // TODO: account for tps
            def halfBlockCheckPos = new BlockPos(
                (int) Math.floor(it.entity.x),
                (int) Math.floor(it.entity.y + .55),
                (int) Math.floor(it.entity.z)
            )

            if (
                (
                    it.entity.tickCount >= IFRAME_TICK_COUNT &&
                    (
                        (
                            !it.entity.deltaMovement.z &&
                            BeatbackData.INSTANCE.speed != 0
                        ) ||
                        (
                            isSpike(it.entity.level().getBlockState(halfBlockCheckPos)) ||
                            isSpike(it.entity.level().getBlockState(halfBlockCheckPos.offset(0, 1, 0)))
                        )
                    )
                ) &&
                it.entity instanceof ServerPlayer
            ) {
                if (BeatbackData.INSTANCE.deadNextTick) {
                    killPlayer((ServerPlayer) it.entity)
                    return
                }
                BeatbackData.INSTANCE.deadNextTick = true
            } else if (it.entity instanceof ServerPlayer) BeatbackData.INSTANCE.deadNextTick = false
            if (
                (
                    it.entity.level().getEntities(it.entity, new AABB(
                        it.entity.x - 1,
                        it.entity.y - 1,
                        it.entity.z,
                        it.entity.x + 1,
                        it.entity.y + 2,
                        it.entity.z
                    )).any {e ->
                        return (EntityHandler.isEntityAllowed(e) || e instanceof ArmorStand) && e.alive
                    }
                ) &&
                it.entity instanceof ServerPlayer
            ) killPlayer((ServerPlayer) it.entity)

            it.entity.setDeltaMovement(0, it.entity.deltaMovement.y, blockPerTick)

            def padLower = getPad(it.entity.level().getBlockState(halfBlockCheckPos))
            def padUpper = getPad(it.entity.level().getBlockState(halfBlockCheckPos.offset(0, 1, 0)))
            def activePad = padLower != null ? padLower : padUpper

            if (activePad != null && PAD_MOMENTUMS.containsKey(activePad)) {
                def upwardsMomentum = PAD_MOMENTUMS[activePad]
                it.entity.addDeltaMovement(new Vec3(0, (double) upwardsMomentum, 0))
            }

            it.entity.setPos(xPos.val, it.entity.y, it.entity.z)
            xPos.tick()

//            it.entity.setYHeadRot(0)
            it.entity.setYRot(Math.clamp(it.entity.yRotO, -MAX_TURN_ANGLE, MAX_TURN_ANGLE))

            ArrayList<ItemStack> newItems = []
            it.entity.inventory.nonEquipmentItems.forEach {newItems.push(it.copy())}
            if (newItems != prevItems) onPlayerInventoryUpdate(it.entity.inventory)
            prevItems = newItems

            if (BeatbackData.INSTANCE.speed) tick++
        }
        BundleEvents.custom(LivingIncomingDamageEvent.class, {
            if (it.source != it.entity.damageSources().fall()) return
            it.setCanceled(true)
        })

        BundleEvents.custom(MovementInputUpdateEvent.class, {
            if (BeatbackData.INSTANCE.buildMode) return

            def newTiltingLeft = (
                (
                    (it.input.keyPresses.left() && !it.input.keyPresses.right()) &&
                    (BeatbackData.INSTANCE.tiltingLeft || canTilt(it.entity, false))
                )
                || (BeatbackData.INSTANCE.tiltingLeft && !canTilt(it.entity, true))
            )
            def newTiltingRight = (
                (
                    (it.input.keyPresses.right() && !it.input.keyPresses.left()) &&
                    (BeatbackData.INSTANCE.tiltingRight || canTilt(it.entity, true))
                )
                || (BeatbackData.INSTANCE.tiltingRight && !canTilt(it.entity, false))
            )
            def updateMovement = (
                (BeatbackData.INSTANCE.tiltingLeft != newTiltingLeft) ||
                (BeatbackData.INSTANCE.tiltingRight != newTiltingRight)
            )
            BeatbackData.INSTANCE.tiltingLeft = newTiltingLeft
            BeatbackData.INSTANCE.tiltingRight = newTiltingRight

            if (updateMovement) {
                def newAngle = MAX_TILT_ANGLE * (BeatbackData.INSTANCE.tiltingRight ? 1 : (BeatbackData.INSTANCE.tiltingLeft ? -1 : 0))
                angle.set(
                    newAngle,
                    (int) Math.ceil(Math.abs(angle.val - newAngle) / TILT_SPEED)
                )

                def newXPos = BeatbackData.INSTANCE.tiltingRight ? -0.5 : (BeatbackData.INSTANCE.tiltingLeft ? 1.5 : 0.5)
                xPos.set(
                    newXPos,
                    (int) Math.ceil(Math.abs(xPos.val - newXPos) / MOVE_SPEED)
                )
            }

            it.input.keyPresses = new Input(
                false,
                false,
                it.input.keyPresses.left(),
                it.input.keyPresses.right(),
                it.input.keyPresses.jump(),
                false,
                false
            )

            ReflectionHelper.setFieldValue(it.input, "moveVector", Vec2.ZERO)
        })
        PlayerEvents.loggedIn {
            angle.val = 0
            xPos.val = 0.5
            fov.val = DEFAULT_PLAY_FOV
        }
        BundleEvents.custom(ViewportEvent.ComputeCameraAngles.class, {
            angle.tick()
            it.setRoll((float) angle.val)

            fov.tick()
            Minecraft.getInstance().options.fov().set((Integer)fov.val)

            if (!BeatbackData.INSTANCE.buildMode) it.setYaw(Math.clamp(it.yaw, -MAX_TURN_ANGLE, MAX_TURN_ANGLE))
        })
        EntityEvents.death {
            if (!(it.entity instanceof Player)) return
            if (!BeatbackData.INSTANCE.buildMode) {
                it.setCanceled(true)
                if (it.entity instanceof ServerPlayer) killPlayer((ServerPlayer)it.entity)
                
                return
            }

            it.entity.health = it.entity.maxHealth
            it.setCanceled(true)
        }

        BundleEvents.custom(ScreenEvent.Opening.class, {
            if (
                LevelLoader.currentlyOpenedInstance == null ||
                BeatbackData.INSTANCE.buildMode ||
                (
                    !(it.getNewScreen() instanceof InventoryScreen) &&
                    !(it.getNewScreen() instanceof RadialMenu)
                )
            ) return
            it.setCanceled(true)
        })
    }
    @Override
    void onUnload() {}

    static void onPlayerInventoryUpdate(Inventory newInventory) {
        if (!newInventory.getItem(40).empty && !inventorySwapTriggered) setInventory(newInventory, prevItems)
    }
    static void setInventory(Inventory inv, ArrayList<ItemStack> items) {
        inventorySwapTriggered = true
        for (def i = 0; i < items.size(); i++) {
            inv.setItem(i, items.get(i))
        }
        inventorySwapTriggered = false
    }

    static boolean isSpike(BlockState state) {
        return state.is(TagKey.create(Registries.BLOCK, HelperFunctions.id("spike_blocks")))
    }
    static String getPad(BlockState state) {
        if (!state.is(TagKey.create(Registries.BLOCK, HelperFunctions.id("pads")))) return null
        return BuiltInRegistries.BLOCK.getKey(state.block).path.replace("_pad", "")
    }

    static boolean canTilt(Player player, boolean right) { // TODO: move error correction to this method
        def direction = right ? -1 : 1
        def blocksToCheck = [
            new BlockPos(
                (int)Math.floor(player.x) + direction,
                (int)Math.floor(player.y),
                (int)Math.floor(player.z - HITBOX_ERROR_CORRECTION)
            ),
            new BlockPos(
                (int)Math.floor(player.x) + direction,
                (int)Math.floor(player.y),
                (int)Math.floor(player.z + HITBOX_ERROR_CORRECTION)
            )
        ]

        if (blocksToCheck.any {pos -> player.level().getBlockState(pos.offset(0, 1, 0)).blocksMotion()}) return false
        return blocksToCheck.every {pos ->
            def state = player.level().getBlockState(pos)
            if (!state.blocksMotion()) return true

            def highGroundCheck = (
                player.position().y - Math.floor(player.position().y) >= .5 &&
                !player.jumping
            )
            def slabOrStairCheck = (
                state.block instanceof SlabBlock &&
                state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM
            ) || (
                state.block instanceof StairBlock &&
                (
                    (state.getValue(StairBlock.FACING) == Direction.WEST && right) ||
                    (state.getValue(StairBlock.FACING) == Direction.EAST && !right)
                )
            )

            if (
                (
                    highGroundCheck ||
                    slabOrStairCheck
                ) && !(highGroundCheck && slabOrStairCheck)
            ) player.setPos(player.x, player.y + 1, player.z)
            return (
                highGroundCheck ||
                slabOrStairCheck
            )
        }
    }
    static void killPlayer(ServerPlayer player) { // TODO: play sound and stop only music (?)
        player.connection.send(new ClientboundStopSoundPacket(null, null))
        player.setHealth(0)
    }
}