// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCaptionPresets.java
// Java / Android API 26+ / Dynamic Custom Gradient Caption Card builder & live overlay_items merger

package io.github.ryuuseiakira.locket.extension;

import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java payload generator bridged into Firebase Remote Config ({@code UniversalFirebaseConfigModule}):
 *
 * <ol>
 *   <li><b>Custom Caption Presets ({@code overlay_items})</b>: merges up to 16 user-defined
 *       {@code ⭐ Custom} gradient caption cards into Locket's live Firebase Remote Config
 *       {@code overlay_items} JSON array (preserving all live holiday/seasonal overlays), falling
 *       back to the stock {@code General} + {@code Decorative} sections only when the live array is
 *       missing or malformed, and returning {@code ""} when no custom cards are configured so stock
 *       {@code overlayItems()} runs untouched.</li>
 *   <li><b>Custom Card Sanitization</b>: enforces 16-card, 48-char text, and 12-code-unit emoji
 *       caps with strict JSON serialization via {@code org.json}.</li>
 * </ol>
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCaptionPresets {

    private static final String CUSTOM_SECTION_TITLE = "\u2B50 Custom";
    private static volatile String patchCustomPresetsSpec = "";

    private static final String STOCK_SECTIONS_PREFIX =
            "{\"section\":\"General\",\"items\":["
                    + "{\"overlay_id\":\"caption:standard\",\"source\":\"local\",\"caption\":{\"type\":\"standard\"}},"
                    + "{\"overlay_id\":\"caption:music\",\"source\":\"local\",\"caption\":{\"type\":\"music\"}},"
                    + "{\"overlay_id\":\"caption:location\",\"source\":\"local\",\"caption\":{\"type\":\"location\"}},"
                    + "{\"overlay_id\":\"caption:weather\",\"source\":\"local\",\"caption\":{\"type\":\"weather\"}},"
                    + "{\"overlay_id\":\"caption:time\",\"source\":\"local\",\"caption\":{\"type\":\"time\"}},"
                    + "{\"overlay_id\":\"caption:review\",\"source\":\"local\",\"caption\":{\"type\":\"review\"}}"
                    + "]},"
                    + "{\"section\":\"Decorative\",\"items\":["
                    + "{\"overlay_id\":\"caption:party_time\",\"source\":\"remote\",\"caption\":{\"background\":{\"colors\":[\"#5EFFF5\",\"#FCFF57\"]},\"icon\":{\"data\":\"\uD83E\uDEA9\",\"type\":\"emoji\"},\"max_lines\":1,\"text\":\"Party Time!\",\"text_color\":\"#000000E6\",\"type\":\"static_content\"}},"
                    + "{\"overlay_id\":\"caption:good_morning\",\"source\":\"remote\",\"daily_start_hour\":5,\"daily_end_hour\":10,\"caption\":{\"background\":{\"colors\":[\"#EF7402\",\"#EABF0F\"]},\"icon\":{\"data\":\"\u2600\uFE0F\",\"type\":\"emoji\"},\"max_lines\":1,\"text\":\"Good morning\",\"text_color\":\"#FFFFFFE5\",\"type\":\"static_content\"}},"
                    + "{\"overlay_id\":\"caption:goodnight\",\"source\":\"remote\",\"daily_start_hour\":19.5,\"daily_end_hour\":24,\"caption\":{\"background\":{\"colors\":[\"#370C6F\",\"#575CD4\"]},\"icon\":{\"data\":\"\uD83C\uDF19\",\"type\":\"emoji\"},\"max_lines\":1,\"text\":\"Goodnight\",\"text_color\":\"#FFFFFFE6\",\"type\":\"static_content\"}},"
                    + "{\"overlay_id\":\"caption:ootd\",\"source\":\"remote\",\"caption\":{\"background\":{\"colors\":[\"#FFFFFF\",\"#DBDBDB\"]},\"icon\":{\"data\":\"\uD83D\uDD76\",\"type\":\"emoji\"},\"max_lines\":1,\"text\":\"OOTD\",\"text_color\":\"#101010E6\",\"type\":\"static_content\"}},"
                    + "{\"overlay_id\":\"caption:miss_you\",\"source\":\"remote\",\"caption\":{\"background\":{\"colors\":[\"#EC0C00\",\"#FF493F\"]},\"icon\":{\"data\":\"\uD83E\uDD70\",\"type\":\"emoji\"},\"max_lines\":1,\"text\":\"Miss you\",\"text_color\":\"#FFFFFFDB\",\"type\":\"static_content\"}}"
                    + "]}";

    public static final int MAX_CUSTOM_CARDS = 16;
    public static final int MAX_EMOJI_LENGTH = 12;
    public static final int MAX_TEXT_LENGTH = 48;

    public static final class CustomCard {
        public final String emoji;
        public final String text;
        public final String fromHex;
        public final String toHex;

        public CustomCard(String emoji, String text, String fromHex, String toHex) {
            String cleanEmoji = sanitizeCaptionField(emoji, MAX_EMOJI_LENGTH);
            this.emoji = cleanEmoji.isEmpty() ? "\u2728" : cleanEmoji;
            this.text = sanitizeCaptionField(text, MAX_TEXT_LENGTH);
            this.fromHex = isHexColor(fromHex) ? fromHex.trim() : "#232526";
            this.toHex = isHexColor(toHex) ? toHex.trim() : "#414345";
        }
    }

    private LocketCaptionPresets() {
    }

    /** Called from {@code MainApplication.onCreate} when user supplies custom Morphe caption cards. */
    public static void setPatchCustomPresets(String spec) {
        patchCustomPresetsSpec = sanitizeCustomSpec(spec);
    }

    public static String getPatchCustomPresets() {
        return patchCustomPresetsSpec;
    }

    /** Sanitizes and normalizes a semicolon-separated custom caption spec under all safety caps. */
    public static String sanitizeCustomSpec(String rawSpec) {
        return serializeCustomCards(parseCustomCards(rawSpec));
    }

    /** Merges patch-time custom cards with user-saved in-app studio cards (capped cleanly at 16). */
    public static String resolveEffectiveCustomPresets(String userSavedSpec) {
        String patchSpec = patchCustomPresetsSpec;
        String userSpec = userSavedSpec == null ? "" : userSavedSpec.trim();
        if (userSpec.isEmpty()) {
            return patchSpec == null ? "" : patchSpec;
        }
        if (patchSpec == null || patchSpec.isEmpty()) {
            return userSpec;
        }
        return userSpec + ";" + patchSpec;
    }

    /** Parses a semicolon-separated custom caption spec into structured {@link CustomCard} objects. */
    public static List<CustomCard> parseCustomCards(String customSpec) {
        List<CustomCard> out = new ArrayList<>();
        if (customSpec == null || customSpec.trim().isEmpty()) {
            return out;
        }
        String[] entries = customSpec.split(";");
        for (String raw : entries) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|");
            String emoji;
            String text;
            String fromHex = "#232526";
            String toHex = "#414345";
            if (parts.length >= 2) {
                emoji = parts[0].trim();
                text = parts[1].trim();
                if (parts.length >= 4 && isHexColor(parts[2].trim()) && isHexColor(parts[3].trim())) {
                    fromHex = parts[2].trim();
                    toHex = parts[3].trim();
                }
            } else {
                emoji = "\u2728";
                text = trimmed;
            }
            if (text.isEmpty()) {
                continue;
            }
            CustomCard card = new CustomCard(emoji, text, fromHex, toHex);
            if (!card.text.isEmpty()) {
                out.add(card);
            }
            if (out.size() >= MAX_CUSTOM_CARDS) {
                break;
            }
        }
        return out;
    }

    /** Serializes {@link CustomCard} list back to the compact semicolon-separated spec string. */
    public static String serializeCustomCards(List<CustomCard> cards) {
        if (cards == null || cards.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(256);
        int written = 0;
        for (CustomCard c : cards) {
            if (c == null || c.text == null || c.text.trim().isEmpty()) {
                continue;
            }
            String cleanEmoji = sanitizeCaptionField(c.emoji, MAX_EMOJI_LENGTH);
            if (cleanEmoji.isEmpty()) {
                cleanEmoji = "\u2728";
            }
            String cleanText = sanitizeCaptionField(c.text, MAX_TEXT_LENGTH);
            if (cleanText.isEmpty()) {
                continue;
            }
            if (written > 0) {
                sb.append(';');
            }
            sb.append(cleanEmoji)
                    .append('|')
                    .append(cleanText)
                    .append('|')
                    .append(isHexColor(c.fromHex) ? c.fromHex.trim() : "#232526")
                    .append('|')
                    .append(isHexColor(c.toHex) ? c.toHex.trim() : "#414345");
            written++;
            if (written >= MAX_CUSTOM_CARDS) {
                break;
            }
        }
        return sb.toString();
    }

    /**
     * Convenience 0-arg builder reading the active saved + patch-time custom cards from
     * {@link LocketPatchesSettings} and merging into the stock fallback sections when non-empty.
     */
    public static String buildOverlayItemsJson() {
        String effectiveCustom = resolveEffectiveCustomPresets(LocketPatchesSettings.getCustomCaptionsSpec());
        return mergeCustomSectionIntoLiveOverlayJson(null, effectiveCustom);
    }

    /**
     * Merges user custom caption cards into Firebase Remote Config's live {@code overlay_items}
     * JSON array without discarding live holiday/seasonal overlays or duplicating {@code ⭐ Custom}.
     *
     * <ul>
     *   <li>Returns {@code ""} when {@code customSpec} yields 0 valid custom cards (leaving live
     *       Firebase Remote Config {@code overlay_items} untouched).</li>
     *   <li>Validates {@code liveJson} strictly via {@link JSONArray} (non-empty array where every
     *       element is a {@link JSONObject} with a non-empty {@code "section"} string and an
     *       {@code "items"} {@link JSONArray}), falling back to
     *       {@code "[" + STOCK_SECTIONS_PREFIX + "]"} otherwise.</li>
     *   <li>Strips any pre-existing {@code "⭐ Custom"} section before appending the freshly built
     *       custom section so repeated merges never duplicate cards.</li>
     * </ul>
     */
    public static String mergeCustomSectionIntoLiveOverlayJson(String liveJson, String customSpec) {
        List<CustomCard> customCards = parseCustomCards(customSpec);
        if (customCards.isEmpty()) {
            return "";
        }
        try {
            JSONArray baseSections = parseValidOverlaySections(liveJson);
            if (baseSections == null) {
                baseSections = new JSONArray("[" + STOCK_SECTIONS_PREFIX + "]");
            }
            JSONArray out = new JSONArray();
            for (int i = 0; i < baseSections.length(); i++) {
                JSONObject sectionObj = baseSections.optJSONObject(i);
                if (sectionObj == null) {
                    continue;
                }
                if (CUSTOM_SECTION_TITLE.equals(sectionObj.optString("section", ""))) {
                    continue;
                }
                out.put(sectionObj);
            }
            out.put(buildCustomSectionJson(customCards));
            return out.toString();
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("Captions", "Failed to build merged overlay_items JSON: " + ex.getMessage());
            return "";
        }
    }

    /**
     * Merges configured {@code ⭐ Custom} caption cards directly into
     * {@code UniversalFirebaseConfigModule.getAllValuesForApp}'s returned {@code Map} under
     * {@code "overlay_items"}, preserving live Firebase holiday/seasonal overlays and Remote Config
     * Explorer overrides.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void applyCustomCaptionsToRNFBValuesMap(Map values) {
        if (values == null
                || LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)
                || !LocketPatchesSettings.isEnabled(LocketPatchFeature.UNLOCK_OVERLAYS)
                || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_CAPTION_PRESETS)) {
            return;
        }
        String effectiveCustom = resolveEffectiveCustomPresets(LocketPatchesSettings.getCustomCaptionsSpec());
        if (parseCustomCards(effectiveCustom).isEmpty()) {
            return;
        }
        String liveJson = extractOverlayItemsValue(values.get("overlay_items"));
        String merged = mergeCustomSectionIntoLiveOverlayJson(liveJson, effectiveCustom);
        if (!merged.isEmpty()) {
            Bundle b = new Bundle();
            b.putString("value", merged);
            b.putString("source", "remote");
            values.put("overlay_items", b);
            LocketPatchesLogger.debug("Captions", "Merged custom caption presets into RNFB overlay_items (len="
                    + merged.length() + ")");
        }
    }

    @SuppressWarnings("rawtypes")
    private static String extractOverlayItemsValue(Object entry) {
        if (entry instanceof Bundle) {
            return ((Bundle) entry).getString("value");
        }
        if (entry instanceof Map) {
            Object raw = ((Map) entry).get("value");
            return raw instanceof String ? (String) raw : null;
        }
        if (entry instanceof String) {
            return (String) entry;
        }
        return null;
    }

    private static JSONArray parseValidOverlaySections(String liveJson) {
        if (liveJson == null) {
            return null;
        }
        String trimmed = liveJson.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            JSONArray arr = new JSONArray(trimmed);
            if (arr.length() == 0) {
                return null;
            }
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) {
                    return null;
                }
                Object sectionVal = obj.opt("section");
                if (!(sectionVal instanceof String) || ((String) sectionVal).trim().isEmpty()) {
                    return null;
                }
                if (obj.optJSONArray("items") == null) {
                    return null;
                }
            }
            return arr;
        } catch (JSONException ignored) {
            return null;
        }
    }

    private static JSONObject buildCustomSectionJson(List<CustomCard> customCards) throws JSONException {
        JSONArray customItems = new JSONArray();
        for (int idx = 0; idx < customCards.size(); idx++) {
            CustomCard c = customCards.get(idx);
            JSONArray colors = new JSONArray();
            colors.put(c.fromHex);
            colors.put(c.toHex);

            JSONObject background = new JSONObject();
            background.put("colors", colors);

            JSONObject icon = new JSONObject();
            icon.put("data", c.emoji);
            icon.put("type", "emoji");

            JSONObject caption = new JSONObject();
            caption.put("background", background);
            caption.put("icon", icon);
            caption.put("max_lines", 1);
            caption.put("text", c.text);
            caption.put("text_color", "#FFFFFFE6");
            caption.put("type", "static_content");

            JSONObject card = new JSONObject();
            card.put("overlay_id", "caption:custom_" + idx);
            card.put("source", "remote");
            card.put("caption", caption);
            customItems.put(card);
        }
        JSONObject section = new JSONObject();
        section.put("section", CUSTOM_SECTION_TITLE);
        section.put("items", customItems);
        return section;
    }

    private static boolean isHexColor(String s) {
        if (s == null) {
            return false;
        }
        String t = s.trim();
        if ((t.length() != 7 && t.length() != 9) || t.charAt(0) != '#') {
            return false;
        }
        for (int i = 1; i < t.length(); i++) {
            char ch = t.charAt(i);
            boolean hex = (ch >= '0' && ch <= '9')
                    || (ch >= 'a' && ch <= 'f')
                    || (ch >= 'A' && ch <= 'F');
            if (!hex) {
                return false;
            }
        }
        return true;
    }

    private static String sanitizeCaptionField(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) {
            return "";
        }
        String trimmed = raw.trim();
        StringBuilder sb = new StringBuilder(Math.min(trimmed.length(), maxLen));
        for (int i = 0; i < trimmed.length() && sb.length() < maxLen; i++) {
            char c = trimmed.charAt(i);
            if (c == '|' || c == ';' || c < 0x20) {
                continue;
            }
            if (Character.isHighSurrogate(c)) {
                if (i + 1 < trimmed.length()
                        && Character.isLowSurrogate(trimmed.charAt(i + 1))) {
                    if (sb.length() + 2 > maxLen) {
                        break;
                    }
                    sb.append(c);
                    sb.append(trimmed.charAt(i + 1));
                    i++;
                }
                continue;
            }
            if (Character.isLowSurrogate(c)) {
                continue;
            }
            sb.append(c);
        }
        return sb.toString().trim();
    }
}
