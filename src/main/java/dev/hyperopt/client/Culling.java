package dev.hyperopt.client;

import dev.hyperopt.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.*;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import java.util.HashMap;
import java.util.Map;

/** All methods run on the render thread. */
public final class Culling {
    private static final class Entry { long nextCheck, lastSeen; int misses; }
    private static final Map<Integer, Entry> ENTITY_CACHE = new HashMap<>();
    private static final Map<Long, Entry> BLOCK_CACHE = new HashMap<>();
    private static Vec3d cam = Vec3d.ZERO, forward = new Vec3d(0, 0, 1);
    private static double coneRadians = Math.PI;
    private static boolean camOutdoors;
    private static int raycasts;
    private static long lastPurge;
    private static World lastWorld;

    public static void beginFrame() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        Camera camera = mc.gameRenderer.getCamera();
        cam = camera.getCameraPos();
        double yaw = Math.toRadians(camera.getYaw()), pitch = Math.toRadians(camera.getPitch());
        forward = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        // Half-angle of the screen diagonal, with 20% headroom for sprint/speed FOV, plus the preset margin.
        double fov = Math.min(170, mc.options.getFov().getValue() * 1.2);
        double v = Math.tan(Math.toRadians(fov / 2));
        double h = v * mc.getWindow().getScaledWidth() / Math.max(1, mc.getWindow().getScaledHeight());
        coneRadians = Math.atan(Math.hypot(v, h)) + Math.toRadians(ConfigManager.active().coneMarginDegrees);
        camOutdoors = mc.world.getLightLevel(LightType.SKY, BlockPos.ofFloored(cam)) >= 12;
        raycasts = 0;
        long now = System.currentTimeMillis();
        if (mc.world != lastWorld) { ENTITY_CACHE.clear(); BLOCK_CACHE.clear(); lastWorld = mc.world; }
        if (now - lastPurge > 5000) {
            ENTITY_CACHE.values().removeIf(e -> now - e.lastSeen > 5000);
            BLOCK_CACHE.values().removeIf(e -> now - e.lastSeen > 5000);
            lastPurge = now;
        }
    }

    public static boolean cullEntity(Entity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ConfigManager.Root cfg = ConfigManager.get();
        Settings s = ConfigManager.active();
        if (mc.world == null || e instanceof PlayerEntity || e == mc.getCameraEntity() || e.isGlowing()) return false;
        if (mc.player != null && e.hasPassenger(mc.player)) return false;
        if (cfg.protectNamed && e.hasCustomName()) return false;
        String id = Registries.ENTITY_TYPE.getId(e.getType()).toString();
        if (cfg.entityWhitelist.contains(id)) return false;

        Box box = e.getBoundingBox();
        Vec3d c = box.getCenter();
        double dist = cam.distanceTo(c);
        if (beyond(dist, s.hideEntityDistance)) return true;
        if (beyond(dist, s.hideDecorEntityDistance) && cfg.decorEntities.contains(id)) return true;
        if (s.entityDistancePercent < 100 && dist > mc.options.getViewDistance().getValue() * 16 * s.entityDistancePercent / 100.0) return true;
        double radius = Math.max(box.getLengthX(), box.getLengthY()) + 0.5;
        if (s.viewConeCulling && outsideCone(c, dist, radius)) return true;
        if (s.undergroundCulling && camOutdoors && dist > s.undergroundMinDistance && dark(mc.world, e.getBlockPos())) return true;
        if (!s.occlusionCulling || dist < s.occlusionMinDistance) return false;
        Entry entry = ENTITY_CACHE.computeIfAbsent(e.getId(), k -> new Entry());
        return occluded(mc.world, entry, box.expand(0.1), null, s);
    }

    public static boolean cullBlockEntity(BlockEntity be) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ConfigManager.Root cfg = ConfigManager.get();
        Settings s = ConfigManager.active();
        if (mc.world == null || be.getWorld() != mc.world) return false;
        String id = Registries.BLOCK_ENTITY_TYPE.getId(be.getType()).toString();
        if (cfg.blockEntityWhitelist.contains(id)) return false;

        BlockPos pos = be.getPos();
        Vec3d c = Vec3d.ofCenter(pos);
        double dist = cam.distanceTo(c);
        if (beyond(dist, s.hideBlockEntityDistance)) return true;
        if (beyond(dist, s.hideDecorBlockEntityDistance) && cfg.decorBlockEntities.contains(id)) return true;
        if (s.viewConeCulling && outsideCone(c, dist, 2)) return true;
        if (s.undergroundCulling && camOutdoors && dist > s.undergroundMinDistance && dark(mc.world, pos)) return true;
        if (!s.occlusionCulling || dist < s.occlusionMinDistance) return false;
        Entry entry = BLOCK_CACHE.computeIfAbsent(pos.asLong(), k -> new Entry());
        return occluded(mc.world, entry, new Box(pos).contract(0.05), pos, s);
    }

    private static boolean beyond(double dist, int limit) { return limit > 0 && dist > limit; }

    private static boolean outsideCone(Vec3d target, double dist, double radius) {
        if (dist <= radius + 2) return false;
        double angle = coneRadians + Math.asin(radius / dist);
        return angle < Math.PI && target.subtract(cam).dotProduct(forward) / dist < Math.cos(angle);
    }

    /** No sky light here or in any neighbour. */
    private static boolean dark(World world, BlockPos pos) {
        if (world.getLightLevel(LightType.SKY, pos) > 0) return false;
        for (Direction d : Direction.values()) {
            if (world.getLightLevel(LightType.SKY, pos.offset(d)) > 0) return false;
        }
        return true;
    }

    /** Hidden only after several consecutive blocked checks; visible again on the first clear one. */
    private static boolean occluded(World world, Entry entry, Box box, BlockPos self, Settings s) {
        long now = System.currentTimeMillis();
        entry.lastSeen = now;
        if (now >= entry.nextCheck && raycasts < ConfigManager.get().maxRaycastsPerFrame) {
            entry.nextCheck = now + s.occlusionRecheckMillis;
            boolean visible = clear(world, box.getCenter(), self);
            for (int i = 0; i < 8 && !visible; i++) {
                visible = clear(world, new Vec3d((i & 1) == 0 ? box.minX : box.maxX,
                    (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ), self);
            }
            entry.misses = visible ? 0 : entry.misses + 1;
        }
        return entry.misses >= s.occlusionHideDelayChecks;
    }

    /** Voxel traversal from the camera; only full opaque cubes block sight. */
    private static boolean clear(World world, Vec3d to, BlockPos self) {
        raycasts++;
        int x = MathHelper.floor(cam.x), y = MathHelper.floor(cam.y), z = MathHelper.floor(cam.z);
        double dx = to.x - cam.x, dy = to.y - cam.y, dz = to.z - cam.z;
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double ix = Math.abs(1 / dx), iy = Math.abs(1 / dy), iz = Math.abs(1 / dz);
        double tx = (dx > 0 ? x + 1 - cam.x : cam.x - x) * ix;
        double ty = (dy > 0 ? y + 1 - cam.y : cam.y - y) * iy;
        double tz = (dz > 0 ? z + 1 - cam.z : cam.z - z) * iz;
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int steps = 0; steps < 256; steps++) {
            if (tx < ty && tx < tz) { if (tx > 1) return true; x += sx; tx += ix; }
            else if (ty < tz) { if (ty > 1) return true; y += sy; ty += iy; }
            else { if (tz > 1) return true; z += sz; tz += iz; }
            p.set(x, y, z);
            if (self != null && self.equals(p)) return true;
            if (world.getBlockState(p).isOpaqueFullCube()) return false;
        }
        return true; // too far to trace: treat as visible
    }
}
