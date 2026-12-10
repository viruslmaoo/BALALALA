package com.cracktier;

import com.google.gson.JsonObject;

/** Small JSON helpers shared by the CrackTiers screens. */
final class CrackTiersUtil {
    private CrackTiersUtil() {}

    static String str(JsonObject o, String key, String fallback) {
        try {
            if (o != null && o.has(key) && !o.get(key).isJsonNull()) return o.get(key).getAsString();
        } catch (Exception ignored) {}
        return fallback;
    }

    static int num(JsonObject o, String key, int fallback) {
        try {
            if (o != null && o.has(key) && !o.get(key).isJsonNull()) return o.get(key).getAsInt();
        } catch (Exception ignored) {}
        return fallback;
    }
}
