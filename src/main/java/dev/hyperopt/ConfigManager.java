package dev.hyperopt;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public final class ConfigManager {
    public static class Root {
        public Preset preset = Preset.NORMAL;
        public boolean showHud = true;
        public boolean freezeOnDedicatedServer = false;
        public boolean protectNamed = true;
        public int maxRaycastsPerFrame = 600;
        public List<String> entityWhitelist = new ArrayList<>(List.of(
            "minecraft:ender_dragon", "minecraft:wither", "minecraft:warden", "minecraft:elder_guardian", "minecraft:end_crystal"));
        public List<String> freezeWhitelist = new ArrayList<>(List.of("minecraft:villager", "minecraft:wandering_trader"));
        public List<String> decorEntities = new ArrayList<>(List.of(
            "minecraft:item_frame", "minecraft:glow_item_frame", "minecraft:armor_stand", "minecraft:painting"));
        public List<String> blockEntityWhitelist = new ArrayList<>(List.of(
            "minecraft:beacon", "minecraft:end_gateway", "minecraft:end_portal"));
        public List<String> decorBlockEntities = new ArrayList<>(List.of(
            "minecraft:chest", "minecraft:trapped_chest", "minecraft:ender_chest", "minecraft:sign", "minecraft:hanging_sign"));
        public List<String> criticalParticles = new ArrayList<>(List.of(
            "minecraft:explosion", "minecraft:explosion_emitter", "minecraft:crit", "minecraft:enchanted_hit",
            "minecraft:sweep_attack", "minecraft:damage_indicator", "minecraft:sonic_boom"));
        public Map<Preset, Settings> profiles = new EnumMap<>(Preset.class);
        public Root() { for (Preset p : Preset.values()) profiles.put(p, p.defaults()); }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("hyperopt.json");
    private static volatile Root root = new Root();
    private static long lastModified = -1;

    public static Root get() { return root; }
    public static Settings active() { return root.profiles.get(root.preset); }

    /** Loads the file if it changed since last time. A broken file keeps the previous settings. */
    public static synchronized boolean reload(boolean force) {
        try {
            if (!Files.exists(PATH)) { save(); return true; }
            long time = Files.getLastModifiedTime(PATH).toMillis();
            if (!force && time == lastModified) return false;
            lastModified = time;
            JsonObject merged = GSON.toJsonTree(new Root()).getAsJsonObject();
            merge(merged, JsonParser.parseString(Files.readString(PATH)).getAsJsonObject());
            Root loaded = GSON.fromJson(merged, Root.class);
            if (loaded.preset == null) loaded.preset = Preset.NORMAL;
            root = loaded;
            return true;
        } catch (Exception e) {
            HyperOpt.LOG.error("Could not read hyperopt.json, keeping previous settings", e);
            return false;
        }
    }

    /** Keys missing from the user's file keep their per-preset default. */
    private static void merge(JsonObject base, JsonObject over) {
        for (var e : over.entrySet()) {
            JsonElement old = base.get(e.getKey());
            if (old != null && old.isJsonObject() && e.getValue().isJsonObject()) merge(old.getAsJsonObject(), e.getValue().getAsJsonObject());
            else base.add(e.getKey(), e.getValue());
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(root));
            lastModified = Files.getLastModifiedTime(PATH).toMillis();
        } catch (Exception e) { HyperOpt.LOG.error("Could not save hyperopt.json", e); }
    }
}
