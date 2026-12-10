package com.cracktier;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/** Top-10 leaderboard (replaces "/cracktier top"). */
public class CrackTiersLeaderboardScreen extends Screen {
    private final Screen parent;
    private volatile List<Text> lines = List.of(Text.literal("Loading...").formatted(Formatting.GRAY));
    private volatile String mode = "overall";
    private ButtonWidget kitButton;

    public CrackTiersLeaderboardScreen(Screen parent) {
        super(Text.literal("CrackTiers - Leaderboard"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        kitButton = this.addDrawableChild(ButtonWidget.builder(kitLabel(), b -> {
            List<String> modes = new ArrayList<>();
            modes.add("overall");
            modes.addAll(TierCache.MODES);
            mode = modes.get((modes.indexOf(mode) + 1) % modes.size());
            b.setMessage(kitLabel());
            fetch();
        }).dimensions(this.width / 2 - 155, this.height - 28, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.close())
                .dimensions(this.width / 2 + 5, this.height - 28, 150, 20).build());
        fetch();
    }

    private Text kitLabel() {
        return Text.literal("Board: " + ("overall".equals(mode) ? "Overall" : TierCache.label(mode)));
    }

    private void fetch() {
        final String m = mode;
        lines = List.of(Text.literal("Loading...").formatted(Formatting.GRAY));
        Api.get("/" + m + "?limit=10").whenComplete((json, err) -> {
            List<Text> out = new ArrayList<>();
            if (err != null || json == null) {
                out.add(Text.literal("Could not load the leaderboard").formatted(Formatting.RED));
            } else {
                try {
                    JsonArray players = json.getAsJsonArray("players");
                    for (JsonElement el : players) {
                        JsonObject p = el.getAsJsonObject();
                        String name = CrackTiersUtil.str(p, "name", "?");
                        int rank = CrackTiersUtil.num(p, "rank", 0);
                        if ("overall".equals(m)) {
                            int pts = CrackTiersUtil.num(p, "points", 0);
                            out.add(Text.literal("#" + rank + "  ").formatted(Formatting.GOLD)
                                    .append(Text.literal(name + " - " + pts + " pts").formatted(Formatting.WHITE)));
                        } else {
                            String tier = CrackTiersUtil.str(p, "tier", "");
                            out.add(Text.literal("#" + rank + "  ").formatted(Formatting.GOLD)
                                    .append(Text.literal(name + " | " + tier).formatted(Formatting.WHITE)));
                        }
                    }
                    if (out.isEmpty()) out.add(Text.literal("Nobody is ranked here yet").formatted(Formatting.GRAY));
                } catch (Exception e) {
                    out.clear();
                    out.add(Text.literal("Could not read the leaderboard").formatted(Formatting.RED));
                }
            }
            if (m.equals(mode)) lines = out; // ignore stale responses
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFFFF);
        int y = 40;
        for (Text line : lines) {
            context.drawCenteredTextWithShadow(this.textRenderer, line, this.width / 2, y, 0xFFFFFFFF);
            y += 13;
        }
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
