package common.beatback.game

import common.beatback.session.BeatbackData
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.EntityEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.ReflectionHelper
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent

class EntityHandler implements BundleEntrypoint {
    final static def ALLOWED_ENTITIES = [
        "minecraft:zombie"
    ]

    @Override
    void onLoad() {
        EntityEvents.joinLevel {
            if (
                !isEntityAllowed(it.entity) ||
                !(it.entity instanceof LivingEntity)
            ) return

            def livingEntity = (LivingEntity)it.entity
            if (livingEntity instanceof Mob) {
                ((Mob)livingEntity).setPersistenceRequired()
                ((Mob)livingEntity).setNoAi(true)
            } // TODO: make baby zombies not spawn
            livingEntity.setHealth(0.5)
        }
        BundleEvents.custom(EntityInvulnerabilityCheckEvent.class, {
            if (
                (
                    it.source.entity instanceof Player &&
                    !isPlayerHoldingSword((Player)it.source.entity)
                ) ||
                !(it.entity instanceof ArmorStand) ||
                !(it.entity.level() instanceof ServerLevel)
            ) return

            ReflectionHelper.invoke((ArmorStand)it.entity, "showBreakingParticles")
            it.entity.kill((ServerLevel)it.entity.level())
        })
        BundleEvents.custom(AttackEntityEvent.class, {
            if (!BeatbackData.INSTANCE.buildMode && !isPlayerHoldingSword(it.entity)) it.setCanceled(true)
        })
        EntityEvents.drops {
            if (!isEntityAllowed(it.entity)) return
            it.setCanceled(true)
        } // TODO: make mobs not rotate randomly and not have loot
        BundleEvents.custom(LivingExperienceDropEvent.class, {
            if (!isEntityAllowed(it.entity)) return
            it.setCanceled(true)
        })
    }
    @Override
    void onUnload() {}

    static boolean isEntityAllowed(Entity entity) {
        return ALLOWED_ENTITIES.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.type).toString())
    }
    static boolean isPlayerHoldingSword(Player player) {
        return BuiltInRegistries.ITEM.getKey(player.getItemInHand(InteractionHand.MAIN_HAND).item).toString() == "beatback:sword"
    }
}
