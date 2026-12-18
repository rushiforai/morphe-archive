/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Pure-Java builder, serializer, and WCAG auto-contrast helper for Custom Captions Studio.

package me.toidicakhia.extension.locket.captions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java payload generator and sanitizer for user-defined {@code ⭐ Custom} gradient caption
 * cards merged into Locket's {@code overlay_items} remote-config catalog.
 *
 * <p>Adapted from {@code ryuuseiakira/locket-patches} / {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCaptionPresets {

    public static final int MAX_CUSTOM_CARDS = 16;
    public static final int MAX_EMOJI_LENGTH = 12;
    public static final int MAX_TEXT_LENGTH = 48;
    public static final String CUSTOM_SECTION_TITLE = "\u2B50 Custom";
    public static final String DEFAULT_TEXT_COLOR = "#FFFFFFE6";
    public static final String AUTO_DARK_TEXT_COLOR = "#101010E6";

    private static volatile String patchCustomPresetsSpec = "";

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
            this.emoji = sanitizeCaptionField(emoji, MAX_EMOJI_LENGTH);
            this.text = sanitizeCaptionField(text, MAX_TEXT_LENGTH);
            this.fromHex = isHexColor(fromHex) ? fromHex.trim() : "#232526";
            this.midHex = isHexColor(midHex) ? midHex.trim() : "";
            this.toHex = isHexColor(toHex) ? toHex.trim() : "#414345";
            this.textColorHex = isHexColor(textColorHex)
                    ? textColorHex.trim()
                    : DEFAULT_TEXT_COLOR;
        }

        /**
         * Returns {@code true} when this card displays a leading emoji icon.
         */
        public boolean hasEmoji() {
            return !emoji.isEmpty();
        }

        /**
         * Returns 2 ARGB ints for 2-stop cards or 3 ARGB ints for 3-stop cards.
         */
        public int[] toGradientColors() {
            int start = parseCssColorInt(fromHex, 0xFF232526);
            int end = parseCssColorInt(toHex, 0xFF414345);
            if (midHex != null && !midHex.isEmpty()) {
                int mid = parseCssColorInt(midHex, start);
                return new int[]{start, mid, end};
            }
            return new int[]{start, end};
        }

        /**
         * Returns the parsed Android ARGB int for {@link #textColorHex}.
         */
        public int toTextColorInt() {
            return parseCssColorInt(textColorHex, 0xE6FFFFFF);
        }
    }

    private LocketCaptionPresets() {
    }

    /**
     * Called from {@code LocketApplication.onCreate} when patch-time custom cards are provided.
     */
    public static void setPatchCustomPresets(String spec) {
        patchCustomPresetsSpec = sanitizeCustomSpec(spec);
    }

    public static String getPatchCustomPresets() {
        return patchCustomPresetsSpec;
    }

    /**
     * Sanitizes and normalizes a semicolon-separated custom caption spec under all safety caps.
     */
    public static String sanitizeCustomSpec(String rawSpec) {
        return serializeCustomCards(parseCustomCards(rawSpec));
    }

    /**
     * Merges user-saved studio cards with patch-time custom cards (capped cleanly at 16 on parse).
     */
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

    /**
     * Parses a semicolon-separated custom caption spec into structured {@link CustomCard} objects.
     */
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

    /**
     * Serializes a {@link CustomCard} list back to the compact semicolon-separated spec string.
     */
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
            String cleanTextColor = isHexColor(c.textColorHex)
                    ? c.textColorHex.trim()
                    : DEFAULT_TEXT_COLOR;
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
     * Pure-Java CSS hex parser supporting {@code #RRGGBB} and {@code #RRGGBBAA} (alpha last,
     * matching Locket's {@code text_color} convention such as {@code #FFFFFFE6} and
     * {@code #101010E6}) without relying on Android's {@code Color.parseColor}.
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

    /**
     * Builds the Locket 2.5.1 {@code overlay_items} section object for {@code customSpec}, or
     * returns {@code null} when {@code customSpec} yields 0 valid cards.
     */
    public static JSONObject buildCustomSection(String customSpec) {
        List<CustomCard> customCards = parseCustomCards(customSpec);
        if (customCards.isEmpty()) {
            return null;
        }
        try {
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

                JSONObject caption = new JSONObject();
                caption.put("background", background);
                if (c.hasEmoji()) {
                    JSONObject icon = new JSONObject();
                    icon.put("data", c.emoji);
                    icon.put("type", "emoji");
                    caption.put("icon", icon);
                }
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
        } catch (JSONException ignored) {
            return null;
        }
    }

    /**
     * Returns a new {@link JSONArray} containing every element of {@code catalog} except sections
     * whose {@code "section"} title equals {@code sectionTitle}.
     */
    public static JSONArray removeSectionByTitle(JSONArray catalog, String sectionTitle) {
        JSONArray out = new JSONArray();
        if (catalog == null) {
            return out;
        }
        for (int i = 0; i < catalog.length(); i++) {
            Object entry = catalog.opt(i);
            if (entry instanceof JSONObject) {
                JSONObject obj = (JSONObject) entry;
                if (sectionTitle != null && sectionTitle.equals(obj.optString("section", ""))) {
                    continue;
                }
            }
            if (entry != null) {
                out.put(entry);
            }
        }
        return out;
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
