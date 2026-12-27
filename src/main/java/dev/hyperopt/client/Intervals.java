package dev.hyperopt.client;

public final class Intervals {
    public static boolean due(int interval) {
        return interval > 0 && HyperOptClient.ticks % interval == 0;
    }
}
