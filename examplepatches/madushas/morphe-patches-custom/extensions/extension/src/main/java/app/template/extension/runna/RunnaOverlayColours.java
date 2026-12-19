package app.template.extension.runna;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Overlay colour logic for Runna's React Native Skia {@code .skiasvg} assets.
 *
 * <p>Pure logic on purpose: no Android, no {@code org.json} (the JVM unit tests
 * cannot use the Android stub), so the byte-level rewrite and the table encoding
 * are testable off-device. The Android side ({@link RunnaOverlayRuntime}) reads
 * the settings store and hands parsed bytes here.</p>
 *
 * <p>The colours are literal hex attributes ({@code fill}, {@code stop-color},
 * {@code stroke}) — no CSS variables, no JS colour hook — and unlike the Hermes
 * bundle they are <em>not</em> length-constrained, so a token may become any
 * other token.</p>
 *
 * <p>Colour keys are normalised to lowercase 6-digit form ({@code #35ccb6}), so
 * the lowercase spelling the assets themselves use and the uppercase spelling
 * the UI shows both match.</p>
 */
public final class RunnaOverlayColours {
    /** Recurring brand colours in the 54 bundled overlays, with UI labels. */
    public static final String[] BRAND_KEYS = {
        "#35ccb6", "#f07561", "#967bb6", "#8993a5", "#edeeef",
        "#161616", "#313131", "#ffffff", "#000000", "#f2f4fc",
    };

    public static final String[] BRAND_LABELS = {
        "Teal accent", "Coral", "Violet", "Muted", "Light",
        "Dark", "Card", "White", "Black", "Badge label",
    };

    private static final Gson GSON = new Gson();

    private RunnaOverlayColours() {
    }

    /** The settings-store table: a global mapping plus per-overlay overrides. */
    public static final class Table {
        @SerializedName("global")
        Map<String, String> global = new LinkedHashMap<>();

        @SerializedName("overlays")
        Map<String, Map<String, String>> overlays = new LinkedHashMap<>();

        /** True when nothing would be rewritten. */
        public boolean isEmpty() {
            return (global == null || global.isEmpty())
                    && (overlays == null || overlays.isEmpty());
        }

        /**
         * The mapping a given overlay sees: global first, then that overlay's own
         * entries layered on top. Never null; empty when nothing matches.
         */
        public Map<String, String> mappingFor(String name) {
            Map<String, String> merged = new LinkedHashMap<>();
            if (global != null) {
                merged.putAll(global);
            }
            if (overlays != null && name != null) {
                Map<String, String> own = overlays.get(name);
                if (own != null) {
                    merged.putAll(own);
                }
            }
            return merged;
        }
    }

    /** Parses the stored table, or null when it is absent or malformed. */
    public static Table parse(String table) {
        if (table == null || table.trim().isEmpty()) return null;
        try {
            Table parsed = GSON.fromJson(table, Table.class);
            if (parsed == null) return null;
            if (parsed.global == null) parsed.global = new LinkedHashMap<>();
            if (parsed.overlays == null) parsed.overlays = new LinkedHashMap<>();
            // Normalise keys and values; drop anything that is not a hex colour.
            parsed.global = normaliseMapping(parsed.global);
            Map<String, Map<String, String>> clean = new LinkedHashMap<>();
            for (Map.Entry<String, Map<String, String>> entry : parsed.overlays.entrySet()) {
                Map<String, String> own = entry.getValue() == null
                        ? new LinkedHashMap<>()
                        : normaliseMapping(entry.getValue());
                if (!own.isEmpty()) {
                    clean.put(entry.getKey(), own);
                }
            }
            parsed.overlays = clean;
            if (parsed.global.isEmpty() && parsed.overlays.isEmpty()) return null;
            return parsed;
        } catch (Throwable failure) {
            return null;
        }
    }

    /** Encodes a table for the settings store. */
    public static String encode(Table table) {
        if (table == null || table.isEmpty()) return "";
        try {
            return GSON.toJson(table);
        } catch (Throwable failure) {
            return "";
        }
    }

    /** An empty table, ready to be filled in. */
    public static Table empty() {
        return new Table();
    }

    /**
     * Rewrites the colour tokens of one overlay's bytes.
     *
     * @param name   the bare {@code res/raw} resource name the hook received
     * @param svg    the stock asset bytes
     * @param table  the parsed settings table
     * @return the recoloured bytes, or null when nothing changed (fail open)
     */
    public static byte[] apply(String name, byte[] svg, Table table) {
        if (svg == null || table == null || table.isEmpty()) return null;
        Map<String, String> mapping = table.mappingFor(name);
        if (mapping.isEmpty()) return null;

        ByteArrayOutputStream out = new ByteArrayOutputStream(svg.length + 16);
        int index = 0;
        while (index < svg.length) {
            if (svg[index] == '#') {
                int end = index + 1;
                while (end < svg.length && isHexDigit(svg[end])) {
                    end++;
                }
                int length = end - index - 1;
                if ((length == 3 || length == 6) && !isReference(svg, index)) {
                    String token = new String(svg, index, end - index, StandardCharsets.US_ASCII);
                    String normalised = normaliseHex(token);
                    // Mapping keys are lowercase; normaliseHex is uppercase.
                    String replacement = mapping.get(normalised.toLowerCase(Locale.US));
                    if (replacement != null) {
                        out.write(ascii(replacement), 0, replacement.length());
                        index = end;
                        continue;
                    }
                }
            }
            out.write(svg[index]);
            index++;
        }
        if (out.size() == svg.length) {
            // Nothing rewrote (every token written back verbatim) — treat as unchanged.
            boolean identical = true;
            byte[] result = out.toByteArray();
            for (int i = 0; i < result.length; i++) {
                if (result[i] != svg[i]) {
                    identical = false;
                    break;
                }
            }
            if (identical) return null;
        }
        return out.toByteArray();
    }

    /** The distinct colour tokens in the bytes, in first-appearance order. */
    public static List<String> tokens(byte[] svg) {
        if (svg == null) return Collections.emptyList();
        List<String> found = new ArrayList<>();
        Map<String, String> seen = new LinkedHashMap<>();
        int index = 0;
        while (index < svg.length) {
            if (svg[index] == '#') {
                int end = index + 1;
                while (end < svg.length && isHexDigit(svg[end])) {
                    end++;
                }
                int length = end - index - 1;
                if ((length == 3 || length == 6) && !isReference(svg, index)) {
                    String token = new String(svg, index, end - index, StandardCharsets.US_ASCII);
                    String key = normaliseHex(token);
                    if (!seen.containsKey(key)) {
                        seen.put(key, key);
                        found.add(key);
                    }
                    index = end;
                    continue;
                }
            }
            index++;
        }
        return found;
    }

    /** Normalises to "#RRGGBB" uppercase; null when the value is not a hex colour. */
    public static String normaliseHex(String value) {
        if (value == null) return null;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() != 3 && hex.length() != 6) return null;
        if (!isHex(hex)) return null;
        if (hex.length() == 3) {
            StringBuilder expanded = new StringBuilder(6);
            for (int i = 0; i < 3; i++) {
                expanded.append(hex.charAt(i)).append(hex.charAt(i));
            }
            hex = expanded.toString();
        }
        return "#" + hex.toUpperCase(Locale.US);
    }

    /**
     * The global mapping a coordinated palette produces: each recurring brand
     * colour is routed to the closest palette slot, so the overlays follow the
     * same look as the app.
     */
    public static Map<String, String> brandMap(
            String accent, String bg, String card, String text, String muted) {
        String[] chosen = {accent, accent, muted, muted, text, bg, card, text, bg, text};
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < BRAND_KEYS.length; i++) {
            String key = normaliseHex(BRAND_KEYS[i]);
            String value = normaliseHex(chosen[i]);
            if (key == null || value == null) continue;
            if (key.equalsIgnoreCase(value)) continue;
            map.put(key.toLowerCase(Locale.US), value);
        }
        return map;
    }

    private static Map<String, String> normaliseMapping(Map<String, String> raw) {
        Map<String, String> clean = new LinkedHashMap<>();
        if (raw == null) return clean;
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String key = normaliseHex(entry.getKey());
            String value = normaliseHex(entry.getValue());
            if (key == null || value == null) continue;
            if (key.equalsIgnoreCase(value)) continue;
            clean.put(key.toLowerCase(Locale.US), value);
        }
        return clean;
    }

    /** True when the '#' is an SVG reference (url(#id)) rather than a colour. */
    private static boolean isReference(byte[] svg, int index) {
        if (index < 4) return false;
        return svg[index - 4] == 'u' && svg[index - 3] == 'r'
                && svg[index - 2] == 'l' && svg[index - 1] == '(';
    }

    private static boolean isHex(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (!isHexDigit((byte) value.charAt(i))) return false;
        }
        return true;
    }

    private static boolean isHexDigit(byte b) {
        boolean digit = b >= '0' && b <= '9';
        boolean lower = b >= 'a' && b <= 'f';
        boolean upper = b >= 'A' && b <= 'F';
        return digit || lower || upper;
    }

    private static byte[] ascii(String value) {
        byte[] bytes = new byte[value.length()];
        for (int i = 0; i < value.length(); i++) {
            bytes[i] = (byte) value.charAt(i);
        }
        return bytes;
    }
}