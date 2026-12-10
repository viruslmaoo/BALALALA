package com.cracktier;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Look up any player's tiers (replaces "/cracktier player <name>"). */
public class CrackTiersLookupScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;
    private volatile List<Text> lines = List.of(Text.literal("Type a player name and press Search").formatted(Formatting.GRAY));

    public CrackTiersLookupScreen(Screen parent) {
        super(Text.literal("CrackTiers - Player lookup"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(this.textRenderer, this.width / 2 - 155, 36, 220, 20, Text.literal("Player name"));
        field.setMaxLength(16);
        if (this.client.player != null) field.setText(this.client.player.getName().getString());
        this.addDrawableChild(field);
        this.setInitialFocus(field);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Search"), b -> search())
                .dimensions(this.width / 2 + 70, 36, 85, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> this.close())
                .dimensions(this.width / 2 - 75, this.height - 28, 150, 20).build());
    }

    private void search() {
        final String name = field.getText().trim();
        if (name.isEmpty()) return;
        lines = List.of(Text.literal("Loading...").formatted(Formatting.GRAY));

        Api.get("/players/" + URLEncoder.encode(name, StandardCharsets.UTF_8)).whenComplete((json, err) -> {
            List<Text> out = new ArrayList<>();
            if (err != null || json == null) {
                String msg = err == null ? "" : String.valueOf(err.getMessage());
                if (msg.contains("404")) {
                    out.add(Text.literal(name + " is not ranked").formatted(Formatting.YELLOW));
                } else {
                    out.add(Text.literal("Could not reach the website").formatted(Formatting.RED));
                }
            } else {
                String region = CrackTiersUtil.str(json, "region", "?");
                int overallRank = CrackTiersUtil.num(json, "overallRank", 0);
                int points = CrackTiersUtil.num(json, "points", 0);
                String title = CrackTiersUtil.str(json, "title", "");
                out.add(Text.literal(name + " (" + region + ")").formatted(Formatting.GOLD));
                out.add(Text.literal("#" + overallRank + " overall, " + points + " pts, " + title).formatted(Formatting.WHITE));
                try {
                    JsonObject positions = json.getAsJsonObject("positions");
                    for (String m : TierCache.MODES) {
                        if (positions != null && positions.has(m) && positions.get(m).isJsonObject()) {
                            JsonObject o = positions.getAsJsonObject(m);
                            String tier = CrackTiersUtil.str(o, "tier", "?");
                            int pos = CrackTiersUtil.num(o, "position", 0);
                            out.add(Text.literal(TierCache.glyph(m) + " " + TierCache.label(m) + " | " + tier + " (#" + pos + ")")
                                    .formatted(Formatting.WHITE));
                        }
                    }
                } catch (Exception ignored) {}
            }
            lines = out;
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFFFF);
        int y = 70;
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
