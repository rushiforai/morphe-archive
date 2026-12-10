package app.bin0culars.extension.reddit;

import android.content.SharedPreferences;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONObject;

public final class GlassTemplates {

    public static final String KEY = "glass_navigation_template";
    public static final String CUSTOM = "custom";
    public static final String MINE = "mine";
    public static final String MINE_KEY = "glass_navigation_template_mine";

    public static final List<String> CONTROLLED_KEYS = Collections.unmodifiableList(Arrays.asList(
            "glass_navigation",
            "glass_navigation_tint",
            "glass_navigation_style",
            "glass_navigation_opacity_percent",
            "glass_navigation_strength",
            "glass_navigation_blur",
            "glass_navigation_round",
            "glass_navigation_height",
            "glass_navigation_width",
            "glass_navigation_search",
            "glass_navigation_lift_dp",
            "glass_navigation_label_mode",
            "high_contrast_navigation_buttons",
            "glass_navigation_shine",
            "glass_navigation_readability",
            "glass_navigation_grain",
            "glass_navigation_refraction",
            "glass_navigation_sliding_pill"
    ));

    private static final Set<String> CONTROLLED_KEY_SET =
            Collections.unmodifiableSet(new HashSet<>(CONTROLLED_KEYS));

    private static final Map<String, Map<String, Object>> TEMPLATES;

    static {
        Map<String, Map<String, Object>> templates = new HashMap<>();
        templates.put("ios", templateMap(
                true, "auto", "frosted", 60, "clear", 60, true, 100, 90, false, 16, "always", false, 70, 40, 10,
                60, true));
        templates.put("material", templateMap(
                true, "auto", "tinted", 100, "solid", 60, true, 115, 90, true, 16, "always", true, 0, 0, 0,
                0, false));
        templates.put("oneui", templateMap(
                true, "auto", "frosted", 85, "balanced", 80, true, 100, 90, false, 12, "always", false, 60, 30, 0,
                10, true));
        templates.put("coloros", templateMap(
                true, "auto", "frosted", 75, "balanced", 70, true, 90, 85, true, 12, "always", false, 40, 30, 0,
                30, true));
        templates.put("harmonyos", templateMap(
                true, "auto", "frosted", 40, "clear", 80, true, 100, 90, false, 16, "always", false, 90, 30, 0,
                80, true));
        TEMPLATES = Collections.unmodifiableMap(templates);
    }

    private GlassTemplates() {}

    public static boolean isControlled(String key) {
        return key != null && CONTROLLED_KEY_SET.contains(key);
    }

    public static Map<String, Object> values(String template) {
        if (template == null) {
            return Collections.emptyMap();
        }
        Map<String, Object> result = TEMPLATES.get(template);
        return result != null ? result : Collections.emptyMap();
    }

    public static boolean isReset(String template) {
        return "reddit".equals(template);
    }

    public static boolean hasMine(SharedPreferences prefs) {
        return mineValues(prefs) != null;
    }

    public static Map<String, Object> mineValues(SharedPreferences prefs) {
        if (prefs == null) {
            return null;
        }
        String raw;
        try {
            raw = prefs.getString(MINE_KEY, null);
        } catch (Throwable ignored) {
            return null;
        }
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            JSONObject json = new JSONObject(raw);
            Map<String, Object> result = new LinkedHashMap<>();
            for (String key : CONTROLLED_KEYS) {
                if (!json.has(key) || json.isNull(key)) {
                    continue;
                }
                Object val = json.opt(key);
                if (val instanceof Boolean || val instanceof Integer || val instanceof String) {
                    result.put(key, val);
                }
            }
            return Collections.unmodifiableMap(result);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean saveMine(SharedPreferences prefs, Map<String, Object> values) {
        if (prefs == null || values == null) {
            return false;
        }
        try {
            JSONObject json = new JSONObject();
            for (String key : CONTROLLED_KEYS) {
                Object val = values.get(key);
                if (val instanceof Boolean) {
                    json.put(key, (boolean) (Boolean) val);
                } else if (val instanceof Integer) {
                    json.put(key, (int) (Integer) val);
                } else if (val instanceof String) {
                    json.put(key, val);
                }
            }
            prefs.edit().putString(MINE_KEY, json.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearMine(SharedPreferences prefs) {
        if (prefs != null) {
            prefs.edit().remove(MINE_KEY).apply();
        }
    }

    private static Map<String, Object> templateMap(Object... values) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < CONTROLLED_KEYS.size(); i++) {
            map.put(CONTROLLED_KEYS.get(i), values[i]);
        }
        return Collections.unmodifiableMap(map);
    }
}
