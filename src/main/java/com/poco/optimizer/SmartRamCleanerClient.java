package com.poco.optimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class SmartRamCleanerClient implements ClientModInitializer {
    private int tickCounter = 0;
    private static final int CHECK_INTERVAL_TICKS = 400;
    private static final double MEMORY_THRESHOLD = 0.82;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tickCounter++;
            if (tickCounter >= CHECK_INTERVAL_TICKS) {
                tickCounter = 0;
                checkAndCleanMemory();
            }
        });
    }

    private void checkAndCleanMemory() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        double usageRatio = (double) usedMemory / maxMemory;

        if (usageRatio > MEMORY_THRESHOLD) {
            new Thread(() -> {
                System.gc();
            }, "SmartRamCleaner-Thread").start();
        }
    }
}
