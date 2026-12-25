package com.example.randomevents;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Random;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class RandomEventCommand {
    private static final Random RANDOM = new Random();

    private RandomEventCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("randomevents")
                .requires(source -> source.hasPermissionLevel(2))
                .then(literal("list")
                        .executes(context -> {
                            StringBuilder sb = new StringBuilder("已注册的随机事件：\n");
                            for (RandomEvent event : EventManager.all()) {
                                ModConfig.EventSetting setting = ModConfig.data.events.get(event.id());
                                boolean on = setting != null && setting.enabled;
                                sb.append("  ").append(event.id()).append(" - ").append(event.displayName())
                                        .append(on ? " [开启]" : " [关闭]")
                                        .append(" 权重=").append(setting == null ? 0 : setting.weight).append('\n');
                            }
                            context.getSource().sendFeedback(() -> Text.literal(sb.toString()), false);
                            return EventManager.all().size();
                        }))
                .then(literal("trigger")
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            RandomEvent event = EventManager.pickRandom(RANDOM);
                            if (event == null) {
                                context.getSource().sendError(Text.literal("没有已开启的事件，请先检查配置文件。"));
                                return 0;
                            }
                            return EventManager.run(event, player, RANDOM) ? 1 : 0;
                        })
                        .then(argument("eventId", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(EventManager.ids(), builder))
                                .executes(context -> {
                                    String id = StringArgumentType.getString(context, "eventId");
                                    RandomEvent event = EventManager.byId(id);
                                    if (event == null) {
                                        context.getSource().sendError(Text.literal("未找到事件：" + id));
                                        return 0;
                                    }
                                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                                    return EventManager.run(event, player, RANDOM) ? 1 : 0;
                                })))
                .then(literal("random")
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            RandomEvent event = EventManager.pickRandom(RANDOM);
                            if (event == null) {
                                context.getSource().sendError(Text.literal("没有已开启的事件，请先检查配置文件。"));
                                return 0;
                            }
                            return EventManager.run(event, player, RANDOM) ? 1 : 0;
                        }))
                .then(literal("reload")
                        .executes(context -> {
                            ModConfig.load();
                            context.getSource().sendFeedback(() -> Text.literal("已重新加载 randomevents.json 配置。").formatted(Formatting.GREEN), true);
                            return 1;
                        }))
                .then(literal("toggle")
                        .executes(context -> {
                            ModConfig.data.enabled = !ModConfig.data.enabled;
                            ModConfig.save();
                            context.getSource().sendFeedback(
                                    () -> Text.literal("定时随机事件已" + (ModConfig.data.enabled ? "开启" : "关闭")).formatted(Formatting.GREEN), true);
                            return ModConfig.data.enabled ? 1 : 0;
                        }))
                .then(literal("interval")
                        .then(argument("seconds", IntegerArgumentType.integer(10, 86400))
                                .executes(context -> {
                                    int seconds = IntegerArgumentType.getInteger(context, "seconds");
                                    ModConfig.data.intervalSeconds = seconds;
                                    ModConfig.save();
                                    context.getSource().sendFeedback(() -> Text.literal("事件间隔已设置为 " + seconds + " 秒").formatted(Formatting.GREEN), true);
                                    return seconds;
                                }))));
    }

}
