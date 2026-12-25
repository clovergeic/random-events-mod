package com.example.randomevents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class EventManager {
    private static final Map<String, RandomEvent> EVENTS = new LinkedHashMap<>();

    private EventManager() {
    }

    public static void register(RandomEvent event) {
        EVENTS.put(event.id(), event);
    }

    public static void registerBuiltins() {
        if (EVENTS.isEmpty()) {
            BuiltinEvents.registerAll();
        }
    }

    public static List<RandomEvent> all() {
        return new ArrayList<>(EVENTS.values());
    }

    public static RandomEvent byId(String id) {
        return EVENTS.get(id);
    }

    public static List<String> ids() {
        return Collections.unmodifiableList(new ArrayList<>(EVENTS.keySet()));
    }

    public static RandomEvent pickRandom(Random random) {
        ModConfig config = ModConfig.data;
        int totalWeight = 0;
        List<RandomEvent> candidates = new ArrayList<>();
        for (RandomEvent event : EVENTS.values()) {
            if (config.isEventEnabled(event.id())) {
                candidates.add(event);
                totalWeight += config.events.get(event.id()).weight;
            }
        }
        if (candidates.isEmpty() || totalWeight <= 0) {
            return null;
        }
        int roll = random.nextInt(totalWeight);
        for (RandomEvent event : candidates) {
            roll -= config.events.get(event.id()).weight;
            if (roll < 0) {
                return event;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    public static boolean run(RandomEvent event, ServerPlayerEntity player, Random random) {
        try {
            event.trigger(player, random);
        } catch (Exception e) {
            RandomEventsMod.LOGGER.error("执行随机事件 {} 失败", event.id(), e);
            player.sendMessage(Text.literal("【随机事件】事件执行出错：" + e.getMessage()).formatted(Formatting.RED), false);
            return false;
        }

        String message = "【随机事件】" + event.displayName() + " —— " + event.description()
                + "（目标：" + player.getName().getString() + " 附近）";
        if (ModConfig.data.broadcastToAllPlayers) {
            for (ServerPlayerEntity other : player.getServerWorld().getServer().getPlayerManager().getPlayerList()) {
                other.sendMessage(Text.literal(message).formatted(Formatting.GOLD), false);
            }
        } else {
            player.sendMessage(Text.literal(message).formatted(Formatting.GOLD), false);
        }
        return true;
    }
}
