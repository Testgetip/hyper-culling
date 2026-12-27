package dev.hyperopt.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.hyperopt.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class HyperOptClient implements ClientModInitializer {
    public static int ticks;

    @Override
    public void onInitializeClient() {
        KeyBinding hudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.hyperopt.hud",
            InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, KeyBinding.Category.create(Identifier.of("hyperopt", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (hudKey.wasPressed()) toggleHud();
            if (++ticks % 20 != 0) return;
            ConfigManager.reload(false);
            Stats.snapshot();
            if (ConfigManager.get().showHud && client.player != null) client.player.sendMessage(Text.literal(line(client)), true);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(literal("hyperopt")
            .then(literal("hud").executes(c -> say(c.getSource(), "HUD " + (toggleHud() ? "on" : "off"))))
            .then(literal("reload").executes(c -> say(c.getSource(), ConfigManager.reload(true) ? "Config reloaded" : "Reload failed, see log")))
            .then(literal("debug").executes(c -> {
                Settings s = ConfigManager.active();
                say(c.getSource(), line(MinecraftClient.getInstance()));
                return say(c.getSource(), "Last second: entities=" + Stats.entities + " blockEntities=" + Stats.blockEntities
                    + " frozen=" + Stats.frozen + " particles=" + Stats.particles + " | freeze=" + (s.mobFreeze ? s.freezeDistance : "off")
                    + " particles=" + s.particlePercent + "% occlusion=" + s.occlusionCulling);
            }))
            .then(literal("preset").then(argument("name", StringArgumentType.word())
                .suggests((c, b) -> { for (String n : new String[]{"low", "balanced", "normal", "aggressive", "max"}) b.suggest(n); return b.buildFuture(); })
                .executes(c -> {
                    try {
                        ConfigManager.get().preset = Preset.parse(StringArgumentType.getString(c, "name"));
                    } catch (IllegalArgumentException ex) {
                        return say(c.getSource(), "Use low, balanced, normal, aggressive or max");
                    }
                    ConfigManager.save();
                    return say(c.getSource(), "Preset: " + ConfigManager.get().preset);
                })))));
    }

    private static boolean toggleHud() {
        ConfigManager.get().showHud = !ConfigManager.get().showHud;
        ConfigManager.save();
        return ConfigManager.get().showHud;
    }

    private static int say(FabricClientCommandSource source, String message) {
        source.sendFeedback(Text.literal(message));
        return 1;
    }

    private static String line(MinecraftClient client) {
        String frozen = client.isIntegratedServerRunning() ? String.valueOf(Stats.frozen) : "n/a (remote)";
        return "[HyperOpt: " + ConfigManager.get().preset + "] Culled Entities: " + Stats.entities
            + " | Hidden BlockEntities: " + Stats.blockEntities + " | Frozen Mobs: " + frozen
            + " | Skipped Particles: " + Stats.particles;
    }
}
