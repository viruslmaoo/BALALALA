package com.cracktier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Player settings, saved as config/cracktier.json. */
public class TierConfig {
    /** "sword", "axe", "mace", "spear", "vanilla", "uhc", "pot", "nethpot", "smp" or "best" */
    public String mode = "sword";
    public boolean showInTabList = true;
    public boolean showAboveHead = true;
    public boolean showIcon = true;
    /** Put the player's overall number in front, e.g. "#3 HT5 | Steve". */
    public boolean showRank = false;
    /** How often the mod asks the website whether the leaderboard changed (it only downloads when it did). */
    public int refreshSeconds = 30;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static TierConfig load(Path configDir) {
        Path file = configDir.resolve("cracktier.json");
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                TierConfig c = GSON.fromJson(r, TierConfig.class);
                if (c != null) return c;
            } catch (Exception e) {
                System.err.println("[CrackTier] Could not read config, using defaults: " + e.getMessage());
            }
        }
        TierConfig c = new TierConfig();
        c.save(configDir);
        return c;
    }

    public void save(Path configDir) {
        try {
            Files.createDirectories(configDir);
            try (Writer w = Files.newBufferedWriter(configDir.resolve("cracktier.json"))) {
                GSON.toJson(this, w);
            }
        } catch (Exception e) {
            System.err.println("[CrackTier] Could not save config: " + e.getMessage());
        }
    }
}
