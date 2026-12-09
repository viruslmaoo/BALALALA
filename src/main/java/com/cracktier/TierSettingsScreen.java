package com.cracktier;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Settings screen: pick the kit whose tier is shown, and toggle where it appears. Open with /cracktier. */
public class TierSettingsScreen extends Screen {
    private final Screen parent;

    public TierSettingsScreen(Screen parent) {
        super(Text.literal("CrackTier settings"));
        this.parent = parent;
    }

    private static List<String> modeCycle() {
        List<String> l = new ArrayList<>(TierCache.MODES);
        l.add("best");
        return l;
    }

    private static Text kitLabel(TierConfig c) {
        return Text.literal("Kit: " + TierCache.label(c.mode));
    }

    private static Text onOff(String name, boolean v) {
        return Text.literal(name + ": " + (v ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        TierConfig c = CrackTierMod.CONFIG;
        int w = 220;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 84;
        int step = 24;

        // Click to cycle through Vanilla, UHC, Pot, NethPot, SMP, Sword, Axe, Mace, Spear, Best tier
        this.addDrawableChild(ButtonWidget.builder(kitLabel(c), b -> {
            List<String> cycle = modeCycle();
            int i = cycle.indexOf(c.mode);
            c.mode = cycle.get((i + 1) % cycle.size());
            b.setMessage(kitLabel(c));
            CrackTierMod.saveConfig();
        }).dimensions(x, y, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(onOff("Above head", c.showAboveHead), b -> {
            c.showAboveHead = !c.showAboveHead;
            b.setMessage(onOff("Above head", c.showAboveHead));
            CrackTierMod.saveConfig();
        }).dimensions(x, y + step, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(onOff("Tab list", c.showInTabList), b -> {
            c.showInTabList = !c.showInTabList;
            b.setMessage(onOff("Tab list", c.showInTabList));
            CrackTierMod.saveConfig();
        }).dimensions(x, y + step * 2, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(onOff("Kit icon", c.showIcon), b -> {
            c.showIcon = !c.showIcon;
            b.setMessage(onOff("Kit icon", c.showIcon));
            CrackTierMod.saveConfig();
        }).dimensions(x, y + step * 3, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(onOff("Overall rank number", c.showRank), b -> {
            c.showRank = !c.showRank;
            b.setMessage(onOff("Overall rank number", c.showRank));
            CrackTierMod.saveConfig();
        }).dimensions(x, y + step * 4, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload tiers now"), b -> CrackTierMod.CACHE.refreshNow())
                .dimensions(x, y + step * 5, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
                .dimensions(x, y + step * 6 + 6, w, 20).build());
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
