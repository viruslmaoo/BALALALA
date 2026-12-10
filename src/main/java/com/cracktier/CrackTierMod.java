package com.cracktier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;

public class CrackTierMod implements ClientModInitializer {
    public static final TierCache CACHE = new TierCache();
    public static TierConfig CONFIG = new TierConfig();
    public static KeyBinding OPEN_MENU;

    private static Path configDir;

    public static void saveConfig() {
        CONFIG.save(configDir);
    }

    /** Finds the tier tag for a displayed name (tab list entries can carry prefixes/suffixes). */
    public static TierCache.Tag tagFor(String shownName) {
        if (!CONFIG.enabled || shownName == null) return null;
        String name = shownName.trim();
        TierCache.Tag tag = CACHE.lookup(name, CONFIG.mode);
        if (tag != null) return tag;
        String[] parts = name.split("\\s+");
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

        // The CrackTiers menu is opened with a key (default K) or from Mod Menu - no command needed.
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("cracktier", "main"));
        OPEN_MENU = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.cracktier.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world != null && CONFIG.enabled) {
                CACHE.refreshIfNeeded(CONFIG.refreshSeconds);
            }
            while (OPEN_MENU.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new CrackTiersScreen(null));
                }
            }
        });
    }
}
