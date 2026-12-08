package e.e.a;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

public final class RuntimeMigrationTest {
    public static void main(String[] args) throws Exception {
        Map<String, String> types = new HashMap<>();
        types.put("floating_player_inertia", "boolean");
        types.put("popup_double_tap_seek", "boolean");
        types.put("quality_mode", "string");
        Map<String, Object> entries = new HashMap<>();
        entries.put("floating_player_inertia", "false");
        entries.put("popup_double_tap_seek", "invalid");
        entries.put("quality_mode", 3);
        Map<String, Object> normalized = PlaybackPreferences.normalizeExport(entries, types);
        if (!Boolean.FALSE.equals(normalized.get("floating_player_inertia")) ||
                normalized.containsKey("popup_double_tap_seek") || !"3".equals(normalized.get("quality_mode"))) {
            throw new AssertionError("Export normalization changed fallback or types");
        }
        JSONObject legacy = new JSONObject("{\"settings\":{"
                + "\"floating_player_inertia\":{\"type\":\"string\",\"value\":\"true\"},"
                + "\"popup_double_tap_seek\":{\"type\":\"string\",\"value\":12},"
                + "\"quality_mode\":{\"type\":\"int\",\"value\":3}}}");
        PlaybackPreferences.normalizeLegacyValues(legacy, types);
        JSONObject settings = legacy.getJSONObject("settings");
        if (!"boolean".equals(settings.getJSONObject("floating_player_inertia").getString("type")) ||
                !Boolean.TRUE.equals(settings.getJSONObject("floating_player_inertia").get("value")) ||
                !"string".equals(settings.getJSONObject("popup_double_tap_seek").getString("type")) ||
                !"string".equals(settings.getJSONObject("quality_mode").getString("type")) ||
                !"3".equals(settings.getJSONObject("quality_mode").getString("value"))) {
            throw new AssertionError("Legacy backup normalization changed unrelated or invalid values");
        }
        Object expected = new String("request");
        if (!AsyncDelivery.ownedBy(expected, expected) ||
                AsyncDelivery.ownedBy(new String("request"), expected) ||
                AsyncDelivery.ownedBy(null, null)) {
            throw new AssertionError("A stale or missing request owns the callback");
        }
        System.out.println("PASS: legacy backup normalization and async delivery identity");
    }
}
