package com.example.randomevents;

import java.util.Random;
import net.minecraft.server.network.ServerPlayerEntity;

public class RandomEvent {
    private final String id;
    private final String displayName;
    private final String description;
    private final int defaultWeight;
    private final EventAction action;

    public RandomEvent(String id, String displayName, String description, int defaultWeight, EventAction action) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.defaultWeight = defaultWeight;
        this.action = action;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public int defaultWeight() {
        return defaultWeight;
    }

    public void trigger(ServerPlayerEntity player, Random random) {
        action.run(player, random);
    }

    @FunctionalInterface
    public interface EventAction {
        void run(ServerPlayerEntity player, Random random);
    }
}
