package com.cracktier;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** The main "CrackTiers" menu. Replaces the old /cracktier command + TierSettingsScreen. */
public class CrackTiersScreen extends Screen {
    private static final int BTN_W = 150;
    private static final int BTN_H = 20;
    private static final int GAP = 8;
    private static final int ROW = 24;
    private static final int[] REFRESH_OPTIONS = {30, 60, 120, 300};

    private final Screen parent;

    public CrackTiersScreen(Screen parent) {
        super(Text.literal("CrackTiers"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        TierConfig c = CrackTierMod.CONFIG;
        int left = this.width / 2 - BTN_W - GAP / 2;
        int right = this.width / 2 + GAP / 2;
        int y = 36;

        // Row 1
        toggle(left, y, "Tiers", () -> c.enabled, v -> c.enabled = v);
        toggle(right, y, "Above head", () -> c.showAboveHead, v -> c.showAboveHead = v);
        y += ROW;

        // Row 2
        toggle(left, y, "Tab list", () -> c.showInTabList, v -> c.showInTabList = v);
        toggle(right, y, "Kit icon", () -> c.showIcon, v -> c.showIcon = v);
        y += ROW;

        // Row 3
        toggle(left, y, "Overall rank #", () -> c.showRank, v -> c.showRank = v);
        this.addDrawableChild(ButtonWidget.builder(kitLabel(c), b -> {
            List<String> modes = modeCycle();
            int next = (modes.indexOf(c.mode) + 1) % modes.size();
            c.mode = modes.get(next);
            b.setMessage(kitLabel(c));
            CrackTierMod.saveConfig();
        }).dimensions(right, y, BTN_W, BTN_H).build());
        y += ROW;

        // Row 4
        this.addDrawableChild(ButtonWidget.builder(refreshLabel(c), b -> {
            int idx = 0;
            for (int i = 0; i < REFRESH_OPTIONS.length; i++) {
                if (REFRESH_OPTIONS[i] == c.refreshSeconds) { idx = i; break; }
            }
            c.refreshSeconds = REFRESH_OPTIONS[(idx + 1) % REFRESH_OPTIONS.length];
            b.setMessage(refreshLabel(c));
            CrackTierMod.saveConfig();
        }).dimensions(left, y, BTN_W, BTN_H).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload tiers now"), b -> {
            CrackTierMod.CACHE.refreshNow();
            b.setMessage(Text.literal("Reloading...").formatted(Formatting.GRAY));
        }).dimensions(right, y, BTN_W, BTN_H).build());
        y += ROW + 6;

        // Row 5 - lookups (these replace /cracktier top and /cracktier player <name>)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Leaderboard"),
                b -> this.client.setScreen(new CrackTiersLeaderboardScreen(this)))
                .dimensions(left, y, BTN_W, BTN_H).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Player lookup"),
                b -> this.client.setScreen(new CrackTiersLookupScreen(this)))
                .dimensions(right, y, BTN_W, BTN_H).build());
        y += ROW + 6;

        // Row 6
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset settings"), b -> {
            TierConfig d = new TierConfig();
            c.enabled = d.enabled;
            c.mode = d.mode;
            c.showInTabList = d.showInTabList;
            c.showAboveHead = d.showAboveHead;
            c.showIcon = d.showIcon;
            c.showRank = d.showRank;
            c.refreshSeconds = d.refreshSeconds;
            CrackTierMod.saveConfig();
            this.clearAndInit();
        }).dimensions(left, y, BTN_W, BTN_H).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
                .dimensions(right, y, BTN_W, BTN_H).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFFFF);

        if (CrackTierMod.OPEN_MENU != null) {
            Text hint = Text.literal("Press ").append(CrackTierMod.OPEN_MENU.getBoundKeyLocalizedText())
                    .append(" in game to open this menu").formatted(Formatting.GRAY);
            context.drawCenteredTextWithShadow(this.textRenderer, hint, this.width / 2, this.height - 16, 0xFFAAAAAA);
        }
    }

    @Override
    public void close() {
        CrackTierMod.saveConfig();
        this.client.setScreen(parent);
    }

    private void toggle(int x, int y, String label, BooleanSupplier get, Consumer<Boolean> set) {
        this.addDrawableChild(ButtonWidget.builder(onOff(label, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(onOff(label, get.getAsBoolean()));
            CrackTierMod.saveConfig();
        }).dimensions(x, y, BTN_W, BTN_H).build());
    }

    private static List<String> modeCycle() {
        List<String> l = new ArrayList<>(TierCache.MODES);
        l.add("best");
        return l;
    }

    private static Text kitLabel(TierConfig c) {
        return Text.literal("Kit: " + TierCache.label(c.mode));
    }

    private static Text refreshLabel(TierConfig c) {
        return Text.literal("Refresh every: " + c.refreshSeconds + "s");
    }

    private static Text onOff(String name, boolean v) {
        return Text.literal(name + ": ")
                .append(Text.literal(v ? "ON" : "OFF").formatted(v ? Formatting.GREEN : Formatting.RED));
    }
}
