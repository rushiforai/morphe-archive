package dev.jason.gboardpatches.extension.secondtoolbar;

import org.json.*;
import java.util.*;

/** Shared configuration model and JSON codec for the persistent Second Toolbar Row feature. */
public final class GboardSecondToolbarConfig {
    public static final String PREF_KEY_ENABLED = "pref_second_toolbar_enabled",
            PREF_KEY_TOOLBAR_TOGGLE_ENABLED = "pref_second_toolbar_toggle_enabled",
            PREF_KEY_POSITION = "pref_second_toolbar_position", PREF_KEY_ALIGNMENT = "pref_second_toolbar_alignment",
            PREF_KEY_VISIBLE_COUNT = "pref_second_toolbar_visible_count", PREF_KEY_ICON_SCALE_PERCENT = "pref_second_toolbar_icon_scale_percent",
            PREF_KEY_ROW_HEIGHT_PERCENT = "pref_second_toolbar_row_height_percent",
            PREF_KEY_TOKENS_JSON = "pref_second_toolbar_tokens_json", PREF_KEY_CATALOG_JSON = "pref_second_toolbar_catalog_json",
            POSITION_ABOVE = "above", POSITION_BELOW = "below", ALIGNMENT_LEFT = "left", ALIGNMENT_CENTER = "center", ALIGNMENT_EVEN = "even",
            DEFAULT_POSITION = POSITION_ABOVE, DEFAULT_ALIGNMENT = ALIGNMENT_LEFT, TOOLBAR_TOGGLE_TOKEN = "second_toolbar_toggle",
            METHOD_SYNC_CATALOG = "sync_second_toolbar_catalog", BUNDLE_KEY_CATALOG_JSON = "second_toolbar_catalog_json",
            METHOD_SET_ENABLED = "set_second_toolbar_enabled", BUNDLE_KEY_ENABLED = "second_toolbar_enabled";
    public static final int VISIBLE_COUNT_MATCH_PRIMARY = 0, MIN_VISIBLE_COUNT = 3, MAX_VISIBLE_COUNT = 10, DEFAULT_VISIBLE_COUNT = 7,
            MIN_ICON_SCALE_PERCENT = 50, MAX_ICON_SCALE_PERCENT = 150, DEFAULT_ICON_SCALE_PERCENT = 100, ICON_SCALE_STEP_PERCENT = 5,
            MIN_ROW_HEIGHT_PERCENT = 0, MAX_ROW_HEIGHT_PERCENT = 150, DEFAULT_ROW_HEIGHT_PERCENT = 100, ROW_HEIGHT_STEP_PERCENT = 5,
            MAX_SELECTED_TOKENS = 30, MAX_CATALOG_ENTRIES = 120;
    public static final boolean DEFAULT_ENABLED = false, DEFAULT_TOOLBAR_TOGGLE_ENABLED = true;

    private static final String LEGACY_TEXT_EDITING_TOKEN = "text_editing", CANONICAL_TEXT_EDITING_TOKEN = "textediting";
    private static final List<String> DEFAULT_TOKENS = Collections.unmodifiableList(Arrays.asList(
            "clipboard", "translate", CANONICAL_TEXT_EDITING_TOKEN, "custom_top_row_panel",
            "floating_keyboard", "one_handed", "theme_setting", "settings"));

    private GboardSecondToolbarConfig() {}

    public static List<String> defaultTokens() { return DEFAULT_TOKENS; }
    public static String sanitizePosition(String value) { return POSITION_BELOW.equalsIgnoreCase(value != null ? value.trim() : "") ? POSITION_BELOW : POSITION_ABOVE; }
    public static boolean isPositionAbove(String position) { return !POSITION_BELOW.equals(sanitizePosition(position)); }

    public static String sanitizeAlignment(String value) {
        String n = value != null ? value.trim() : "";
        return ALIGNMENT_CENTER.equalsIgnoreCase(n) ? ALIGNMENT_CENTER : ALIGNMENT_EVEN.equalsIgnoreCase(n) ? ALIGNMENT_EVEN : ALIGNMENT_LEFT;
    }

    public static int sanitizeVisibleCount(int value) {
        return value <= VISIBLE_COUNT_MATCH_PRIMARY ? VISIBLE_COUNT_MATCH_PRIMARY : Math.max(MIN_VISIBLE_COUNT, Math.min(MAX_VISIBLE_COUNT, value));
    }

    public static int sanitizeIconScalePercent(int value) { return sanitizeStepPercent(value, MIN_ICON_SCALE_PERCENT, MAX_ICON_SCALE_PERCENT, ICON_SCALE_STEP_PERCENT); }
    public static int sanitizeRowHeightPercent(int value) { return sanitizeStepPercent(value, MIN_ROW_HEIGHT_PERCENT, MAX_ROW_HEIGHT_PERCENT, ROW_HEIGHT_STEP_PERCENT); }

    private static int sanitizeStepPercent(int value, int min, int max, int step) {
        int clamped = Math.max(min, Math.min(max, value));
        if (step <= 1) return clamped;
        return Math.max(min, Math.min(max, min + Math.round((float) (clamped - min) / step) * step));
    }

    public static String normalizeToken(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        return LEGACY_TEXT_EDITING_TOKEN.equals(t) ? CANONICAL_TEXT_EDITING_TOKEN : t;
    }

    public static List<String> parseTokensJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) return new ArrayList<>(DEFAULT_TOKENS);
        try {
            JSONArray array = new JSONArray(rawJson);
            List<String> parsed = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            for (int i = 0; i < array.length() && parsed.size() < MAX_SELECTED_TOKENS; i++) {
                String token = normalizeToken(array.optString(i, ""));
                if (!token.isEmpty() && seen.add(token)) parsed.add(token);
            }
            return parsed;
        } catch (Throwable ignored) { return new ArrayList<>(DEFAULT_TOKENS); }
    }

    public static String serializeTokensJson(List<String> tokens) {
        JSONArray array = new JSONArray();
        if (tokens != null) {
            Set<String> seen = new LinkedHashSet<>();
            for (String raw : tokens) {
                if (raw == null) continue;
                String token = normalizeToken(raw);
                if (!token.isEmpty() && seen.add(token)) { array.put(token); if (seen.size() >= MAX_SELECTED_TOKENS) break; }
            }
        }
        return array.toString();
    }

    public static List<CatalogEntry> parseCatalogJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) return Collections.emptyList();
        try {
            JSONArray array = new JSONArray(rawJson);
            List<CatalogEntry> entries = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            for (int i = 0; i < array.length() && entries.size() < MAX_CATALOG_ENTRIES; i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                String token = item.optString("token", "").trim();
                if (token.isEmpty() || !seen.add(token)) continue;
                String label = item.optString("label", "").trim();
                entries.add(new CatalogEntry(token, label.isEmpty() ? token : label,
                        item.optInt("iconResId", 0), item.optString("iconResName", "").trim(), item.optInt("labelResId", 0)));
            }
            return entries;
        } catch (Throwable ignored) { return Collections.emptyList(); }
    }

    public static String serializeCatalogJson(List<CatalogEntry> entries) {
        JSONArray array = new JSONArray();
        if (entries != null) {
            Set<String> seen = new LinkedHashSet<>();
            for (CatalogEntry entry : entries) {
                if (entry == null || entry.token.isEmpty() || !seen.add(entry.token)) continue;
                try {
                    JSONObject obj = new JSONObject().put("token", entry.token).put("label", entry.label);
                    if (entry.iconResId != 0) obj.put("iconResId", entry.iconResId);
                    if (!entry.iconResName.isEmpty()) obj.put("iconResName", entry.iconResName);
                    if (entry.labelResId != 0) obj.put("labelResId", entry.labelResId);
                    array.put(obj);
                    if (seen.size() >= MAX_CATALOG_ENTRIES) break;
                } catch (Throwable ignored) {}
            }
        }
        return array.toString();
    }

    public static final class CatalogEntry {
        public final String token, label, iconResName;
        public final int iconResId, labelResId;
        public CatalogEntry(String token, String label, int iconResId, String iconResName) { this(token, label, iconResId, iconResName, 0); }
        public CatalogEntry(String token, String label, int iconResId, String iconResName, int labelResId) {
            this.token = token != null ? token.trim() : "";
            String cleanLabel = label != null ? label.trim() : "";
            this.label = cleanLabel.isEmpty() ? this.token : cleanLabel;
            this.iconResId = iconResId;
            this.iconResName = iconResName != null ? iconResName.trim() : "";
            this.labelResId = labelResId;
        }
    }
}
