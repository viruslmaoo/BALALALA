package com.cracktier;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Builds the "[icon] HT5 | " prefix shown before a player's name. */
public final class TagText {
    private TagText() {}

    public static MutableText prefix(TierCache.Tag tag, TierConfig cfg) {
        MutableText out = Text.empty();
        if (cfg.showRank && tag.rank() > 0) {
            out.append(Text.literal("#" + tag.rank() + " ").formatted(tag.rank() <= 3 ? Formatting.GOLD : Formatting.GRAY));
        }
        if (cfg.showIcon && !tag.icon().isEmpty()) {
            // The icon is a glyph from our font (default.json); white keeps its real colors.
            out.append(Text.literal(tag.icon() + " ").formatted(Formatting.WHITE));
        }
        out.append(Text.literal(tag.tier()).formatted(color(tag.tier())));
        out.append(Text.literal(" | ").formatted(Formatting.GRAY));
        return out;
    }

    private static Formatting color(String tier) {
        return switch (tier) {
            case "HT1" -> Formatting.GOLD;
            case "LT1" -> Formatting.YELLOW;
            case "HT2" -> Formatting.AQUA;
            case "LT2" -> Formatting.DARK_AQUA;
            case "HT3" -> Formatting.GREEN;
            case "LT3" -> Formatting.DARK_GREEN;
            case "HT4", "LT4" -> Formatting.GRAY;
            default -> Formatting.DARK_GRAY;
        };
    }
}
