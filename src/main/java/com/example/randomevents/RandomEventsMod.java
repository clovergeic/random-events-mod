package com.example.randomevents;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RandomEventsMod implements ModInitializer {
    public static final String MOD_ID = "randomevents";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        EventManager.registerBuiltins();
        ModConfig.load();

        ServerTickEvents.END_SERVER_TICK.register(RandomEventScheduler::onServerTick);
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> RandomEventCommand.register(dispatcher));

        LOGGER.info("随机事件 Mod 已加载，共 {} 个事件，间隔 {} 秒", EventManager.all().size(), ModConfig.data.intervalSeconds);
    }
}
