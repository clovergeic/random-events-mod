package com.example.randomevents;

import java.util.List;
import java.util.Random;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class RandomEventScheduler {
    private static final Random RANDOM = new Random();
    private static long tickCounter;
    private static long weatherRestoreAt = -1L;

    private RandomEventScheduler() {
    }

    public static void scheduleWeatherRestore(MinecraftServer server, long delayTicks) {
        weatherRestoreAt = server.getTicks() + delayTicks;
    }

    public static void onServerTick(MinecraftServer server) {
        if (weatherRestoreAt >= 0 && server.getTicks() >= weatherRestoreAt) {
            weatherRestoreAt = -1L;
            runCommand(server, "weather clear 100000");
        }

        ModConfig config = ModConfig.data;
        if (!config.enabled) {
            return;
        }

        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) {
            tickCounter = 0L;
            return;
        }

        tickCounter++;
        if (tickCounter < config.intervalSeconds * 20L) {
            return;
        }
        tickCounter = 0L;

        ServerPlayerEntity target = players.get(RANDOM.nextInt(players.size()));
        triggerRandom(server, target);
    }

    public static boolean triggerRandom(MinecraftServer server, ServerPlayerEntity target) {
        RandomEvent event = EventManager.pickRandom(RANDOM);
        if (event == null) {
            return false;
        }
        return EventManager.run(event, target, RANDOM);
    }

    static void runCommand(MinecraftServer server, String command) {
        try {
            server.getCommandManager().executeWithPrefix(server.getCommandSource(), command);
        } catch (Exception e) {
            RandomEventsMod.LOGGER.warn("执行命令 {} 失败：{}", command, e.getMessage());
        }
    }
}
