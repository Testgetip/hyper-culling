package dev.hyperopt;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HyperOpt implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("HyperOpt");

    @Override
    public void onInitialize() {
        ConfigManager.reload(true);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 == 0) ConfigManager.reload(false);
        });
        LOG.info("HyperOpt loaded, preset {}", ConfigManager.get().preset);
    }
}
