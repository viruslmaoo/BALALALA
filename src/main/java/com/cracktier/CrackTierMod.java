package com.cracktier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class CrackTierMod implements ClientModInitializer {
    public static final TierCache CACHE = new TierCache();
    public static TierConfig CONFIG;
    private static Path configDir;

    public static void saveConfig() {
        CONFIG.save(configDir);
    }

    /**
     * Tab list names can carry team prefixes, so if the full text has no tier
     * we also try each word of it, starting from the last one.
     */
    public static TierCache.Tag tagFor(String shownName) {
        TierCache.Tag tag = CACHE.lookup(shownName.trim(), CONFIG.mode);
        if (tag != null) return tag;
        String[] parts = shownName.trim().split("\\s+");
        for (int i = parts.length - 1; i >= 0; i--) {
            tag = CACHE.lookup(parts[i], CONFIG.mode);
            if (tag != null) return tag;
        }
        return null;
    }

    @Override
    public void onInitializeClient() {
        configDir = FabricLoader.getInstance().getConfigDir();
        CONFIG = TierConfig.load(configDir);

        // Refresh the leaderboard in the background while in a world.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world != null) CACHE.refreshIfNeeded(CONFIG.refreshSeconds);
        });

        // /cracktier                -> opens the settings screen
        // /cracktier mode sword     -> quick kit switch (tab-completes)
        // /cracktier top [kit]      -> top 10 overall, or top 10 of a kit (live from the website)
        // /cracktier player <name>  -> a player's overall rank, points and tier in every kit
        // /cracktier refresh        -> reload the tiers from the website now
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var root = ClientCommandManager.literal("cracktier").executes(ctx -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                // send() runs next tick, so the chat screen can't close our screen again
                mc.send(() -> mc.setScreen(new TierSettingsScreen(null)));
                return 1;
            });

            var mode = ClientCommandManager.literal("mode");
            for (String m : java.util.stream.Stream.concat(TierCache.MODES.stream(), java.util.stream.Stream.of("best")).toList()) {
                mode.then(ClientCommandManager.literal(m).executes(ctx -> {
                    CONFIG.mode = m;
                    saveConfig();
                    ctx.getSource().sendFeedback(Text.literal("CrackTier: showing " + TierCache.label(m)));
                    return 1;
                }));
            }
            root.then(mode);

            var top = ClientCommandManager.literal("top").executes(ctx -> {
                showTop(ctx.getSource(), "overall");
                return 1;
            });
            for (String m : TierCache.MODES) {
                top.then(ClientCommandManager.literal(m).executes(ctx -> {
                    showTop(ctx.getSource(), m);
                    return 1;
                }));
            }
            root.then(top);

            root.then(ClientCommandManager.literal("player")
                    .then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(ctx -> {
                        showPlayer(ctx.getSource(), StringArgumentType.getString(ctx, "name"));
                        return 1;
                    })));

            root.then(ClientCommandManager.literal("refresh").executes(ctx -> {
                CACHE.refreshNow();
                ctx.getSource().sendFeedback(Text.literal("CrackTier: reloading tiers..."));
                return 1;
            }));

            dispatcher.register(root);
        });
    }

    // ---- chat output for /cracktier top and /cracktier player (runs on the game thread) ----
    private static void reply(Runnable r) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.send(r);
    }

    private static void showTop(FabricClientCommandSource src, String mode) {
        Api.get("/" + mode + "?limit=10").whenComplete((json, err) -> reply(() -> {
            if (err != null || json == null) {
                src.sendFeedback(Text.literal("CrackTier: could not load the leaderboard").formatted(Formatting.RED));
                return;
            }
            src.sendFeedback(Text.literal("CrackTier - " + TierCache.label(mode) + " top 10").formatted(Formatting.GOLD));
            for (JsonElement el : json.getAsJsonArray("players")) {
                JsonObject p = el.getAsJsonObject();
                String name = p.get("name").getAsString();
                String line = "#" + p.get("rank").getAsInt() + "  ";
                if (mode.equals("overall")) {
                    line += name + " - " + p.get("points").getAsInt() + " pts";
                } else {
                    line += TierCache.glyph(mode) + " " + p.get("tier").getAsString() + " | " + name;
                }
                src.sendFeedback(Text.literal(line));
            }
        }));
    }

    private static void showPlayer(FabricClientCommandSource src, String name) {
        String path = "/players/" + URLEncoder.encode(name, StandardCharsets.UTF_8);
        Api.get(path).whenComplete((p, err) -> reply(() -> {
            if (err != null) {
                src.sendFeedback(Text.literal("CrackTier: could not reach the website").formatted(Formatting.RED));
                return;
            }
            if (p == null) {
                src.sendFeedback(Text.literal("CrackTier: " + name + " is not ranked").formatted(Formatting.RED));
                return;
            }
            src.sendFeedback(Text.literal(p.get("name").getAsString() + " (" + p.get("region").getAsString() + ")  #"
                    + p.get("overallRank").getAsInt() + " overall, " + p.get("points").getAsInt() + " pts, "
                    + p.get("title").getAsString()).formatted(Formatting.GOLD));
            JsonObject pos = p.getAsJsonObject("positions");
            for (String m : TierCache.MODES) {
                if (!pos.has(m)) continue;
                JsonObject o = pos.getAsJsonObject(m);
                src.sendFeedback(Text.literal(TierCache.glyph(m) + " " + o.get("tier").getAsString()
                        + " | " + TierCache.label(m) + " (#" + o.get("position").getAsInt() + ")"));
            }
        }));
    }
}
