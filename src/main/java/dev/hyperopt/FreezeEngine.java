package dev.hyperopt;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;

public final class FreezeEngine {
    /** Only ever true on a logical server, so remote multiplayer clients are never affected. */
    public static boolean shouldSkipAi(MobEntity mob) {
        Settings s = ConfigManager.active();
        if (!s.mobFreeze || !(mob.getEntityWorld() instanceof ServerWorld world)) return false;
        ConfigManager.Root cfg = ConfigManager.get();
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER && !cfg.freezeOnDedicatedServer) return false;

        // Safety: anything fighting, falling, swimming, tethered, ridden or important keeps ticking.
        if (mob.age < 100 || mob.hurtTime > 0 || mob.getTarget() != null || mob.isOnFire()) return false;
        if (mob.isTouchingWater() || mob.isInLava() || mob.fallDistance > 0 || (!mob.isOnGround() && !mob.hasNoGravity())) return false;
        if (mob.isLeashed() || mob.hasVehicle() || mob.hasPassengers() || mob.isGlowing() || mob instanceof RaiderEntity) return false;
        if (cfg.protectNamed && mob.hasCustomName()) return false;
        String id = Registries.ENTITY_TYPE.getId(mob.getType()).toString();
        if (cfg.entityWhitelist.contains(id) || cfg.freezeWhitelist.contains(id)) return false;

        double limit = (double) s.freezeDistance * s.freezeDistance;
        for (PlayerEntity p : world.getPlayers()) {
            if (p.squaredDistanceTo(mob) <= limit) return false;
        }
        if (s.throttleInterval > 0 && (mob.age + mob.getId()) % s.throttleInterval == 0) return false;
        Stats.FROZEN.add(mob.getId());
        return true;
    }
}
