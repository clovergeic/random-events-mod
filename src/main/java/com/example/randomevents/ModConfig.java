package com.example.randomevents;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("randomevents.json");

    public static ModConfig data = new ModConfig();

    /** 是否开启定时随机事件 */
    public boolean enabled = true;
    /** 两次随机事件的间隔（秒） */
    public int intervalSeconds = 300;
    /** 事件影响的半径（格） */
    public int radius = 16;
    /** 是否向全服玩家广播事件提示 */
    public boolean broadcastToAllPlayers = true;
    /** 各事件开关与抽取权重 */
    public Map<String, EventSetting> events = new LinkedHashMap<>();

    public static class EventSetting {
        public boolean enabled = true;
        public int weight = 10;

        public EventSetting() {
        }

        public EventSetting(boolean enabled, int weight) {
            this.enabled = enabled;
            this.weight = weight;
        }
    }

    public static synchronized void load() {
        try {
            if (Files.exists(FILE)) {
                ModConfig loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), ModConfig.class);
                if (loaded != null) {
                    data = loaded;
                }
            }
        } catch (Exception e) {
            RandomEventsMod.LOGGER.error("读取随机事件配置失败，使用默认配置：{}", e.getMessage());
            data = new ModConfig();
        }

        if (data.events == null) {
            data.events = new LinkedHashMap<>();
        }
        for (RandomEvent event : EventManager.all()) {
            data.events.putIfAbsent(event.id(), new EventSetting(true, event.defaultWeight()));
        }
        data.intervalSeconds = Math.max(10, data.intervalSeconds);
        data.radius = Math.max(3, Math.min(128, data.radius));
        save();
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            RandomEventsMod.LOGGER.error("保存随机事件配置失败：{}", e.getMessage());
        }
    }

    public boolean isEventEnabled(String id) {
        EventSetting setting = events.get(id);
        return setting != null && setting.enabled && setting.weight > 0;
    }
}
