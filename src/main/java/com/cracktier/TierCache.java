package com.cracktier;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Keeps a copy of the overall leaderboard (/api/overall) in memory and answers lookups instantly.
 * Every few seconds it asks /api/version (tiny) and only re-downloads when the leaderboard changed.
 */
public class TierCache {
    private static final List<String> RANK =
            List.of("HT1", "LT1", "HT2", "LT2", "HT3", "LT3", "HT4", "LT4", "HT5", "LT5");
    /** Same order as the website. Glyph U+E000 + index is the icon in the font (see default.json). */
    public static final List<String> MODES =
            List.of("vanilla", "uhc", "pot", "nethpot", "smp", "sword", "axe", "mace", "spear");

    /** rank = the player's overall number (#1, #2, ...) */
    public record Tag(String mode, String tier, String icon, int rank) {}

    private record Entry(int rank, Map<String, String> tiers) {}

    private final AtomicBoolean loading = new AtomicBoolean(false);
    private volatile Map<String, Entry> players = Map.of(); // lowercase name -> entry
    private volatile long lastCheck = 0;
    private volatile String loadedVersion = null;  // version of the data currently in memory
    private volatile String pendingVersion = null; // version of the download in progress

    /** Checks for changes when due. Safe to call every tick. */
    public void refreshIfNeeded(int seconds) {
        long now = System.currentTimeMillis();
        if (now < lastCheck + Math.max(10, seconds) * 1000L) return;
        if (!loading.compareAndSet(false, true)) return;
        lastCheck = now; // also stops retry spam if the request fails
        checkVersion();
    }

    /** Forces a reload now (used by /cracktier refresh and the settings button). */
    public void refreshNow() {
        if (!loading.compareAndSet(false, true)) return;
        lastCheck = System.currentTimeMillis();
        pendingVersion = null;
        fetchPage(0, new HashMap<>());
    }

    public int size() {
        return players.size();
    }

    /** Asks the website if the leaderboard changed; downloads it only if so. */
    private void checkVersion() {
        Api.get("/version").whenComplete((o, err) -> {
            try {
                if (err != null || o == null) {
                    System.err.println("[CrackTier] Version check failed: " + (err != null ? err.getMessage() : "no data"));
                    loading.set(false);
                    return;
                }
                JsonElement u = o.get("updatedAt");
                String version = (u == null || u.isJsonNull() ? "none" : u.getAsString()) + "/" + o.get("players").getAsInt();
                if (version.equals(loadedVersion)) { // nothing changed
                    loading.set(false);
                    return;
                }
                pendingVersion = version;
                fetchPage(0, new HashMap<>());
            } catch (Exception e) {
                System.err.println("[CrackTier] Bad version response: " + e.getMessage());
                loading.set(false);
            }
        });
    }

    private void fetchPage(int offset, Map<String, Entry> acc) {
        Api.get("/overall?limit=500&offset=" + offset).whenComplete((root, err) -> {
            try {
                if (err != null || root == null) {
                    System.err.println("[CrackTier] Fetch failed: " + (err != null ? err.getMessage() : "no data"));
                    loading.set(false);
                    return;
                }
                JsonArray arr = root.getAsJsonArray("players");
                for (JsonElement el : arr) {
                    JsonObject p = el.getAsJsonObject();
                    Map<String, String> tiers = new HashMap<>();
                    for (Map.Entry<String, JsonElement> t : p.getAsJsonObject("tiers").entrySet()) {
                        tiers.put(t.getKey(), t.getValue().getAsString());
                    }
                    acc.put(p.get("name").getAsString().toLowerCase(Locale.ROOT),
                            new Entry(p.get("rank").getAsInt(), tiers));
                }
                int total = root.get("total").getAsInt();
                int next = offset + arr.size();
                if (arr.size() > 0 && next < total) {
                    fetchPage(next, acc);
                } else {
                    players = acc; // swap in the finished data in one step
                    loadedVersion = pendingVersion;
                    loading.set(false);
                }
            } catch (Exception e) {
                System.err.println("[CrackTier] Bad response: " + e.getMessage());
                loading.set(false);
            }
        });
    }

    /** The tag to show for this player under the chosen mode, or null if they have no tier. */
    public Tag lookup(String name, String mode) {
        Entry e = players.get(name.toLowerCase(Locale.ROOT));
        if (e == null || e.tiers().isEmpty()) return null;
        Map<String, String> tiers = e.tiers();

        if ("best".equals(mode)) {
            String bestMode = null;
            for (Map.Entry<String, String> t : tiers.entrySet()) {
                if (RANK.indexOf(t.getValue()) < 0) continue;
                if (bestMode == null || RANK.indexOf(t.getValue()) < RANK.indexOf(tiers.get(bestMode))) {
                    bestMode = t.getKey();
                }
            }
            return bestMode == null ? null : new Tag(bestMode, tiers.get(bestMode), glyph(bestMode), e.rank());
        }
        String tier = tiers.get(mode);
        return tier == null ? null : new Tag(mode, tier, glyph(mode), e.rank());
    }

    /** Button label for a mode, e.g. "nethpot" -> "NethPot". */
    public static String label(String mode) {
        return switch (mode) {
            case "uhc" -> "UHC";
            case "smp" -> "SMP";
            case "nethpot" -> "NethPot";
            case "best" -> "Best tier";
            default -> mode.isEmpty() ? mode : Character.toUpperCase(mode.charAt(0)) + mode.substring(1);
        };
    }

    /** The icon character for a kit (drawn by the font in default.json). Empty for unknown kits. */
    public static String glyph(String mode) {
        int i = MODES.indexOf(mode);
        return i < 0 ? "" : String.valueOf((char) (0xE000 + i));
    }
}
