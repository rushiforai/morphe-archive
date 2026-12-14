package app.template.extension.flashscore;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Colour-blind palette for the rating badges. Flashscore's rating scales (the server's per-sport scales and the
 * built-in fallback) all pass through one constructor; the patch routes its best colour and its threshold to colour
 * map through here. Only the stock palette colours are replaced, anything else is returned unchanged. The table
 * mirrors ColourBlindScale in the patches (the smoke test checks they match).
 */
@SuppressWarnings("unused")
public final class RatingScale {
    /** Stock colour, replacement: hex without '#', upper case. */
    static final String[] TABLE = {
            "0B7929", "0028E6",
            "76B100", "1E78CE",
            "F3A000", "C15704",
            "EC6B07", "895733",
            "DC0000", "89264F",
            "0033FF", "6A3489",
    };

    private RatingScale() {
    }

    /** The replacement for a stock palette colour ("0B7929" or "#0b7929"), keeping the '#' form; else {@code colour}. */
    public static String colour(String colour) {
        if (colour == null) return null;
        boolean hash = colour.startsWith("#");
        String hex = hash ? colour.substring(1) : colour;
        for (int i = 0; i < TABLE.length; i += 2) {
            if (TABLE[i].equalsIgnoreCase(hex)) return hash ? "#" + TABLE[i + 1] : TABLE[i + 1];
        }
        return colour;
    }

    /** A copy of a threshold to colour map with every value passed through {@link #colour(String)}. */
    public static Map<Object, Object> scale(Map<Object, Object> scale) {
        if (scale == null) return null;
        try {
            Map<Object, Object> out = new LinkedHashMap<>();
            for (Map.Entry<Object, Object> entry : scale.entrySet()) {
                Object value = entry.getValue();
                out.put(entry.getKey(), value instanceof String ? colour((String) value) : value);
            }
            return out;
        } catch (RuntimeException e) {
            return scale;
        }
    }
}
