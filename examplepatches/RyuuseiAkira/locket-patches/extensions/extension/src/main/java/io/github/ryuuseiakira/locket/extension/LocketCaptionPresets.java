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
    private static volatile String cachedLiveBaseOverlayJson;
    private static volatile boolean lastPushWasLive;

    public static final String DEFAULT_TEXT_COLOR = "#FFFFFFE6";
    public static final String AUTO_DARK_TEXT_COLOR = "#101010E6";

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
        public final String midHex;
        public final String toHex;
        public final String textColorHex;

        public CustomCard(String emoji, String text, String fromHex, String toHex) {
            this(emoji, text, fromHex, "", toHex, DEFAULT_TEXT_COLOR);
        }

        public CustomCard(
                String emoji,
                String text,
                String fromHex,
                String midHex,
                String toHex,
                String textColorHex
        ) {
            String cleanEmoji = sanitizeCaptionField(emoji, MAX_EMOJI_LENGTH);
            this.emoji = cleanEmoji.isEmpty() ? "\u2728" : cleanEmoji;
            this.text = sanitizeCaptionField(text, MAX_TEXT_LENGTH);
            this.fromHex = isHexColor(fromHex) ? fromHex.trim() : "#232526";
            this.midHex = isHexColor(midHex) ? midHex.trim() : "";
            this.toHex = isHexColor(toHex) ? toHex.trim() : "#414345";
            this.textColorHex = isHexColor(textColorHex) ? textColorHex.trim() : DEFAULT_TEXT_COLOR;
        }

        /** Returns 2 ARGB ints for 2-stop cards or 3 ARGB ints for 3-stop cards. */
        public int[] toGradientColors() {
            int start = parseCssColorInt(fromHex, 0xFF232526);
            int end = parseCssColorInt(toHex, 0xFF414345);
            if (midHex != null && !midHex.isEmpty()) {
                int mid = parseCssColorInt(midHex, start);
                return new int[]{start, mid, end};
            }
            return new int[]{start, end};
        }

        /** Returns the parsed Android ARGB int for {@link #textColorHex}. */
        public int toTextColorInt() {
            return parseCssColorInt(textColorHex, 0xE6FFFFFF);
        }
    }

    /**
     * Picks high-contrast caption text color ({@link #AUTO_DARK_TEXT_COLOR} on bright gradients,
     * {@link #DEFAULT_TEXT_COLOR} on dark or saturated gradients) using WCAG relative luminance
     * averaged across the active 2 or 3 gradient stops.
     */
    public static String pickAutoTextColor(String fromHex, String midHex, String toHex) {
        double sum = 0.0d;
        int count = 0;
        if (isHexColor(fromHex)) {
            sum += relativeLuminance(parseCssColorInt(fromHex, 0xFF232526));
            count++;
        }
        if (isHexColor(midHex)) {
            sum += relativeLuminance(parseCssColorInt(midHex, 0xFF232526));
            count++;
        }
        if (isHexColor(toHex)) {
            sum += relativeLuminance(parseCssColorInt(toHex, 0xFF414345));
            count++;
        }
        if (count == 0) {
            return DEFAULT_TEXT_COLOR;
        }
        double avgLum = sum / count;
        return avgLum >= 0.45d ? AUTO_DARK_TEXT_COLOR : DEFAULT_TEXT_COLOR;
    }

    /**
     * Pure-Java CSS/RN hex parser supporting {@code #RRGGBB} and {@code #RRGGBBAA} (alpha last,
     * matching React Native's {@code text_color} convention such as {@code #FFFFFFE6} and
     * {@code #101010E6}) without relying on Android's {@code Color.parseColor} stub.
     */
    public static int parseCssColorInt(String hex, int fallback) {
        if (!isHexColor(hex)) {
            return fallback;
        }
        String t = hex.trim();
        try {
            if (t.length() == 7) {
                int rgb = Integer.parseInt(t.substring(1, 7), 16);
                return 0xFF000000 | rgb;
            }
            int rgb = Integer.parseInt(t.substring(1, 7), 16);
            int alpha = Integer.parseInt(t.substring(7, 9), 16);
            return (alpha << 24) | rgb;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double relativeLuminance(int argb) {
        double r = linearizeChannel((argb >> 16) & 0xFF);
        double g = linearizeChannel((argb >> 8) & 0xFF);
        double b = linearizeChannel(argb & 0xFF);
        return 0.2126d * r + 0.7152d * g + 0.0722d * b;
    }

    private static double linearizeChannel(int channel) {
        double s = channel / 255.0d;
        return s <= 0.03928d ? (s / 12.92d) : Math.pow((s + 0.055d) / 1.055d, 2.4d);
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
            String[] parts = trimmed.split("\\|", -1);
            String emoji;
            String text;
            String fromHex = "#232526";
            String toHex = "#414345";
            String midHex = "";
            String textColorHex = DEFAULT_TEXT_COLOR;
            if (parts.length >= 2) {
                emoji = parts[0].trim();
                text = parts[1].trim();
                if (parts.length >= 4 && isHexColor(parts[2].trim()) && isHexColor(parts[3].trim())) {
                    fromHex = parts[2].trim();
                    toHex = parts[3].trim();
                }
                if (parts.length >= 5) {
                    String candidateMid = parts[4].trim();
                    if (isHexColor(candidateMid)) {
                        midHex = candidateMid;
                    }
                }
                if (parts.length >= 6) {
                    String candidateText = parts[5].trim();
                    if (isHexColor(candidateText)) {
                        textColorHex = candidateText;
                    }
                }
            } else {
                emoji = "\u2728";
                text = trimmed;
            }
            if (text.isEmpty()) {
                continue;
            }
            CustomCard card = new CustomCard(emoji, text, fromHex, midHex, toHex, textColorHex);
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
            String cleanFrom = isHexColor(c.fromHex) ? c.fromHex.trim() : "#232526";
            String cleanTo = isHexColor(c.toHex) ? c.toHex.trim() : "#414345";
            String cleanMid = isHexColor(c.midHex) ? c.midHex.trim() : "";
            String cleanTextColor = isHexColor(c.textColorHex) ? c.textColorHex.trim() : DEFAULT_TEXT_COLOR;
            boolean hasMid = !cleanMid.isEmpty();
            boolean hasCustomTextColor = !DEFAULT_TEXT_COLOR.equalsIgnoreCase(cleanTextColor);

            sb.append(cleanEmoji)
                    .append('|')
                    .append(cleanText)
                    .append('|')
                    .append(cleanFrom)
                    .append('|')
                    .append(cleanTo);
            if (hasMid || hasCustomTextColor) {
                sb.append('|').append(cleanMid);
                if (hasCustomTextColor) {
                    sb.append('|').append(cleanTextColor);
                }
            }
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
        return mergeOverlayExtensionsIntoLiveJson(liveJson, customSpec, false, false, false);
    }

    /**
     * Merges configured {@code ⭐ Custom} caption cards and/or unlocked native local captions
     * ({@code poll}, {@code streak}, {@code star_sign}) into Firebase Remote Config's
     * {@code overlay_items} JSON array without duplicating existing items.
     */
    public static String mergeOverlayExtensionsIntoLiveJson(
            String liveJson,
            String customSpec,
            boolean includePoll,
            boolean includeStreak,
            boolean includeStarSign
    ) {
        List<CustomCard> customCards = parseCustomCards(customSpec);
        if (customCards.isEmpty() && !includePoll && !includeStreak && !includeStarSign) {
            return "";
        }
        try {
            JSONArray baseSections = parseValidOverlaySections(liveJson);
            if (baseSections == null) {
                baseSections = new JSONArray("[" + STOCK_SECTIONS_PREFIX + "]");
            }
            JSONArray out = new JSONArray();
            JSONObject generalSection = null;
            for (int i = 0; i < baseSections.length(); i++) {
                JSONObject sectionObj = baseSections.optJSONObject(i);
                if (sectionObj == null) {
                    continue;
                }
                String title = sectionObj.optString("section", "");
                if (CUSTOM_SECTION_TITLE.equals(title)) {
                    continue;
                }
                if (generalSection == null && "General".equals(title)) {
                    generalSection = sectionObj;
                }
                out.put(sectionObj);
            }
            if (includePoll || includeStreak || includeStarSign) {
                if (generalSection == null && out.length() > 0) {
                    generalSection = out.optJSONObject(0);
                }
                if (generalSection != null) {
                    JSONArray items = generalSection.optJSONArray("items");
                    if (items == null) {
                        items = new JSONArray();
                        generalSection.put("items", items);
                    }
                    if (includePoll) {
                        ensureLocalCaptionItem(items, "caption:poll", "poll");
                    }
                    if (includeStreak) {
                        ensureLocalCaptionItem(items, "caption:streak", "streak");
                    }
                    if (includeStarSign) {
                        ensureLocalCaptionItem(items, "caption:star_sign", "star_sign");
                    }
                }
            }
            if (!customCards.isEmpty()) {
                out.put(buildCustomSectionJson(customCards));
            }
            return out.toString();
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("Captions", "Failed to build merged overlay_items JSON: " + ex.getMessage());
            return "";
        }
    }

    private static void ensureLocalCaptionItem(JSONArray items, String overlayId, String captionType)
            throws JSONException {
        for (int i = 0; i < items.length(); i++) {
            JSONObject existing = items.optJSONObject(i);
            if (existing == null) {
                continue;
            }
            if (overlayId.equals(existing.optString("overlay_id", ""))) {
                return;
            }
            JSONObject cap = existing.optJSONObject("caption");
            if (cap != null && captionType.equals(cap.optString("type", ""))) {
                return;
            }
        }
        JSONObject caption = new JSONObject();
        caption.put("type", captionType);
        JSONObject item = new JSONObject();
        item.put("overlay_id", overlayId);
        item.put("source", "local");
        item.put("caption", caption);
        items.put(item);
    }

    /**
     * Resolves a Zodiac sign name ({@code "aries"}..{@code "pisces"}) to a representative
     * {@code month * 100 + day} integer inside that sign's date window, or {@code 0} for
     * {@code "auto"} (keep current calendar season).
     */
    public static int resolveZodiacOverrideMmdd(String sign) {
        if (sign == null) {
            return 0;
        }
        switch (sign.trim().toLowerCase(java.util.Locale.US)) {
            case "aries": return 401;
            case "taurus": return 501;
            case "gemini": return 601;
            case "cancer": return 701;
            case "leo": return 801;
            case "virgo": return 901;
            case "libra": return 1001;
            case "scorpio": return 1101;
            case "sagittarius": return 1201;
            case "capricorn": return 101;
            case "aquarius": return 201;
            case "pisces": return 301;
            default: return 0;
        }
    }

    /**
     * Merges configured {@code ⭐ Custom} caption cards and/or unlocked native Poll/Streak/Zodiac
     * items directly into {@code UniversalFirebaseConfigModule.getAllValuesForApp}'s returned
     * {@code Map} under {@code "overlay_items"}.
     *
     * <p>Always caches Firebase's live base {@code overlay_items} (with any pre-existing
     * {@code ⭐ Custom} section stripped) before any early return so creating the first custom
     * card live preserves all seasonal/holiday Firebase overlays.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void applyCustomCaptionsToRNFBValuesMap(Map values) {
        if (values == null) {
            return;
        }
        String liveJson = extractOverlayItemsValue(values.get("overlay_items"));
        cacheLiveBaseOverlayJson(liveJson);
        if (LocketPatchesSettings.isPaused()) {
            return;
        }
        boolean customActive = LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.UNLOCK_OVERLAYS)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_CAPTION_PRESETS);
        String effectiveCustom = customActive
                ? resolveEffectiveCustomPresets(LocketPatchesSettings.getCustomCaptionsSpec())
                : "";

        boolean pszActive = LocketPatchesSettings.isApplied(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS);
        boolean includePoll = pszActive
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.INCLUDE_POLL_CAPTION);
        boolean includeStreak = pszActive
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.INCLUDE_STREAK_CAPTION);
        boolean includeStarSign = pszActive
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.INCLUDE_STAR_SIGN_CAPTION);

        if (parseCustomCards(effectiveCustom).isEmpty() && !includePoll && !includeStreak && !includeStarSign) {
            return;
        }
        String merged = mergeOverlayExtensionsIntoLiveJson(
                liveJson, effectiveCustom, includePoll, includeStreak, includeStarSign
        );
        if (!merged.isEmpty()) {
            Bundle b = new Bundle();
            b.putString("value", merged);
            b.putString("source", "remote");
            values.put("overlay_items", b);
            LocketPatchesLogger.debug("Captions", "Merged caption extensions into RNFB overlay_items (len="
                    + merged.length() + ")");
        }
    }

    /** Returns the cached Firebase base {@code overlay_items} JSON (with {@code ⭐ Custom} stripped), or {@code null}. */
    public static String getCachedLiveBaseOverlayJson() {
        return cachedLiveBaseOverlayJson;
    }

    /** Returns {@code true} when the JS command channel is currently attached for instant live reload. */
    public static boolean isLiveReloadAvailable() {
        return LocketJsChannel.getAttachedModule() != null;
    }

    /** Returns {@code true} when the most recent {@link #pushLiveOverlayItemsToJs()} delivered live to JS. */
    public static boolean wasLastPushLive() {
        return lastPushWasLive;
    }

    /**
     * Computes the current live {@code overlay_items} payload (merging active custom cards and
     * local poll/streak/star_sign extensions into {@link #cachedLiveBaseOverlayJson}, or reverting
     * cleanly to {@code cachedLiveBaseOverlayJson} / {@code ""} when none are active).
     */
    public static String buildLiveOverlayItemsPayload() {
        String base = cachedLiveBaseOverlayJson;
        if (LocketPatchesSettings.isPaused()) {
            return base != null ? base : "";
        }
        boolean customActive = LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.UNLOCK_OVERLAYS)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_CAPTION_PRESETS);
        String effectiveCustom = customActive
                ? resolveEffectiveCustomPresets(LocketPatchesSettings.getCustomCaptionsSpec())
                : "";

        boolean pszActive = LocketPatchesSettings.isApplied(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS);
        boolean includePoll = pszActive
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.INCLUDE_POLL_CAPTION);
        boolean includeStreak = pszActive
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.INCLUDE_STREAK_CAPTION);
        boolean includeStarSign = pszActive
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.INCLUDE_STAR_SIGN_CAPTION);

        String merged = mergeOverlayExtensionsIntoLiveJson(
                base, effectiveCustom, includePoll, includeStreak, includeStarSign
        );
        if (merged.isEmpty()) {
            return base != null ? base : "";
        }
        return merged;
    }

    /**
     * Pushes the recomputed {@code overlay_items} payload live over {@link LocketJsChannel}
     * ({@code type="overlays"}) so Locket's {@code useOverlays} hook updates immediately without
     * restarting the app.
     */
    public static boolean pushLiveOverlayItemsToJs() {
        String payload = buildLiveOverlayItemsPayload();
        boolean delivered = LocketJsChannel.emitJson("overlays", payload);
        lastPushWasLive = delivered;
        LocketPatchesLogger.debug("Captions", "Pushed live overlay_items to JS (delivered="
                + delivered + ", len=" + payload.length() + ")");
        return delivered;
    }

    private static void cacheLiveBaseOverlayJson(String rawLiveJson) {
        JSONArray valid = parseValidOverlaySections(rawLiveJson);
        if (valid == null) {
            return;
        }
        JSONArray stripped = new JSONArray();
        for (int i = 0; i < valid.length(); i++) {
            JSONObject section = valid.optJSONObject(i);
            if (section == null) {
                continue;
            }
            if (CUSTOM_SECTION_TITLE.equals(section.optString("section", ""))) {
                continue;
            }
            stripped.put(section);
        }
        if (stripped.length() > 0) {
            cachedLiveBaseOverlayJson = stripped.toString();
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
            if (c.midHex != null && !c.midHex.isEmpty()) {
                colors.put(c.midHex);
            }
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
            caption.put("text_color", c.textColorHex);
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
