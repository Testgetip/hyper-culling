package dev.hyperopt;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Unique objects affected during the current one-second window; snapshot() publishes and resets. */
public final class Stats {
    public static final Set<Integer> ENTITIES = ConcurrentHashMap.newKeySet();
    public static final Set<Long> BLOCK_ENTITIES = ConcurrentHashMap.newKeySet();
    public static final Set<Integer> FROZEN = ConcurrentHashMap.newKeySet();
    public static final AtomicInteger PARTICLES = new AtomicInteger();
    public static volatile int entities, blockEntities, frozen, particles;

    public static void snapshot() {
        entities = ENTITIES.size(); ENTITIES.clear();
        blockEntities = BLOCK_ENTITIES.size(); BLOCK_ENTITIES.clear();
        frozen = FROZEN.size(); FROZEN.clear();
        particles = PARTICLES.getAndSet(0);
    }
}
