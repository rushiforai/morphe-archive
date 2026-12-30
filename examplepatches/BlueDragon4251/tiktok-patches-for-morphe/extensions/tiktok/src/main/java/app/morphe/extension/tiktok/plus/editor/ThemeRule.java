package app.morphe.extension.tiktok.plus.editor;

import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Only structural identifiers and styling. Never serialize text, tags, screenshots or view data. */
final class ThemeRule {
    static final int LIMIT = 48, MAX_LENGTH = 65536;
    private static final Pattern NAME = Pattern.compile("[a-zA-Z0-9_$.]{1,160}");
    private static final Pattern NODE = Pattern.compile("(?:7f[0-9a-f]{6}|~[0-9]{1,4})@[a-zA-Z0-9_$.]{1,120}");
    private static final Pattern RGB = Pattern.compile("#[a-fA-F0-9]{6}");

    final String key, fill, text;
    final int opacity, radius;

    ThemeRule(String key, String fill, String text, int opacity, int radius) {
        if (!validKey(key) || !validColor(fill) || !("auto".equals(text) || validColor(text))
                || (fill.isEmpty() && text.isEmpty()) || opacity < 0 || opacity > 100
                || radius < 0 || radius > 64) throw new IllegalArgumentException("Invalid theme rule");
        this.key = key;
        this.fill = fill;
        this.text = text;
        this.opacity = opacity;
        this.radius = radius;
    }

    // Activity and window, then up to twelve components from the target outwards.
    static boolean validKey(String key) {
        if (key == null || key.length() > 900) return false;
        String[] parts = key.split("/", -1);
        if (parts.length < 3 || parts.length > 14 || !NAME.matcher(parts[0]).matches()
                || !("screen".equals(parts[1]) || "dialog".equals(parts[1]))) return false;
        boolean anchored = false;
        for (int i = 2; i < parts.length; i++) {
            if (!NODE.matcher(parts[i]).matches()) return false;
            anchored |= parts[i].startsWith("7f");
        }
        return anchored;
    }

    static boolean validColor(String color) {
        return color != null && (color.isEmpty() || RGB.matcher(color).matches());
    }

    String label() {
        String[] path = key.split("/");
        String segment = path[2];
        String type = segment.substring(segment.indexOf('@') + 1);
        return type.substring(type.lastIndexOf('.') + 1) + "   " + segment.substring(0, segment.indexOf('@'))
                + " · " + path[1];
    }

    int background() {
        return (Color.parseColor(fill) & 0x00ffffff) | (Math.round(opacity * 2.55f) << 24);
    }

    int ink(int backdrop) {
        if (!"auto".equals(text)) return Color.parseColor(text);
        return ratio(Color.WHITE, backdrop) >= ratio(Color.BLACK, backdrop) ? Color.WHITE : Color.BLACK;
    }

    static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0x00ffffff);
    }

    static int over(int front, int back) {
        float a = Color.alpha(front) / 255f;
        return Color.rgb(Math.round(Color.red(front) * a + Color.red(back) * (1 - a)),
                Math.round(Color.green(front) * a + Color.green(back) * (1 - a)),
                Math.round(Color.blue(front) * a + Color.blue(back) * (1 - a)));
    }

    private static double channel(int value) {
        double x = value / 255.0;
        return x <= 0.04045 ? x / 12.92 : Math.pow((x + 0.055) / 1.055, 2.4);
    }

    private static double luma(int color) {
        return 0.2126 * channel(Color.red(color)) + 0.7152 * channel(Color.green(color))
                + 0.0722 * channel(Color.blue(color));
    }

    static double ratio(int ink, int fill) {
        double a = luma(ink) + .05, b = luma(fill) + .05;
        return Math.max(a, b) / Math.min(a, b);
    }

    static String encode(Map<String, ThemeRule> rules) throws JSONException {
        if (rules.size() > LIMIT) throw new JSONException("Too many rules");
        JSONArray array = new JSONArray();
        for (ThemeRule r : rules.values()) {
            array.put(new JSONObject().put("target", r.key).put("fill", r.fill).put("text", r.text)
                    .put("opacity", r.opacity).put("radius", r.radius));
        }
        String data = new JSONObject().put("blueitTheme", 1).put("rules", array).toString();
        if (data.length() > MAX_LENGTH) throw new JSONException("Rule data too large");
        return data;
    }

    // Bound nesting before passing clipboard input to Android's recursive JSON parser.
    static LinkedHashMap<String, ThemeRule> decode(String data) throws JSONException {
        if (data == null || data.length() > MAX_LENGTH) throw new JSONException("Invalid size");
        int depth = 0;
        boolean quoted = false;
        for (int i = 0; i < data.length(); i++) {
            char c = data.charAt(i);
            if (quoted && c == '\\') { i++; continue; }
            if (c == '"') { quoted = !quoted; continue; }
            if (quoted) continue;
            if (c == '/' || c == '#' || c == '\'') throw new JSONException("Invalid JSON");
            if ((c == '[' || c == '{') && ++depth > 3) throw new JSONException("Too deeply nested");
            if ((c == ']' || c == '}') && --depth < 0) throw new JSONException("Malformed data");
        }
        if (quoted || depth != 0) throw new JSONException("Incomplete data");
        org.json.JSONTokener parser = new org.json.JSONTokener(data);
        Object value = parser.nextValue();
        if (!(value instanceof JSONObject) || parser.nextClean() != 0)
            throw new JSONException("Expected a complete theme file");
        JSONObject object = (JSONObject) value;
        if (object.length() != 2 || !Integer.valueOf(1).equals(object.get("blueitTheme")))
            throw new JSONException("Unknown theme format");
        JSONArray array = object.getJSONArray("rules");
        if (array.length() > LIMIT) throw new JSONException("Too many rules");
        LinkedHashMap<String, ThemeRule> result = new LinkedHashMap<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject entry = array.getJSONObject(i);
            if (entry.length() != 5 || !(entry.get("target") instanceof String)
                    || !(entry.get("fill") instanceof String) || !(entry.get("text") instanceof String)
                    || !(entry.get("opacity") instanceof Integer) || !(entry.get("radius") instanceof Integer))
                throw new JSONException("Unexpected field");
            ThemeRule rule;
            try {
                rule = new ThemeRule(entry.getString("target"), entry.getString("fill"),
                        entry.getString("text"), entry.getInt("opacity"), entry.getInt("radius"));
            } catch (IllegalArgumentException invalid) {
                throw new JSONException("Invalid style");
            }
            if (result.put(rule.key, rule) != null) throw new JSONException("Duplicate target");
        }
        return result;
    }
}
