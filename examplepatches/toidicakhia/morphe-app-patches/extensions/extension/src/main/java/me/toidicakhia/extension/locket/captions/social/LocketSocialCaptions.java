/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.captions.social;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Local Map and Instagram-branded static captions; neither is a platform-native social card. */
public final class LocketSocialCaptions {
    public static final String MAP_ID = "caption:morphe_social_map";
    public static final String INSTAGRAM_ID = "caption:morphe_social_instagram";
    private static final String LOG_TAG = "LocketSocialCaptions";
    private static volatile String lastNativeError = "";

    private static final class PreviousOwned {
        final JSONObject section;
        final JSONObject item;
        PreviousOwned(JSONObject section, JSONObject item) {
            this.section = section;
            this.item = item;
        }
    }

    private LocketSocialCaptions() {}

    /** Independent entry for the Map patch at the existing native caption collector. */
    public static Object addMapLocationCaptions(Object raw) {
        return mergeNativeCaptions(raw);
    }

    /** Independent entry for the Instagram patch at the same collector. */
    public static Object addInstagramCaptions(Object raw) {
        return mergeNativeCaptions(raw);
    }

    /**
     * Preserves every stock object, replacing only generated sections. This is the sole send
     * transport: the existing stock/native caption picker sends these static_content items.
     */
    public static List<?> mergeNativeCaptions(Object raw) {
        if (raw == null) return null;
        if (!(raw instanceof List)) throw new IllegalArgumentException("Caption collector must provide a List");
        @SuppressWarnings("unchecked") List<Object> source = (List<Object>) raw;
        List<Object> result = retainStockSections(source);
        lastNativeError = "";
        try {
            if (LocketSocialCaptionSettings.isMapEnabled()) {
                try {
                    MapLocationCaption.Value value = MapLocationCaption.create(LocketSocialCaptionSettings.mapSpec());
                    if (value == null) throw new IllegalArgumentException("Invalid Map URL or coordinate range");
                    result.add(nativeSection("Map location", nativeCaption(value.id(), value.text(), false)));
                } catch (Throwable error) {
                    reportNativeError(error);
                }
            }
            if (LocketSocialCaptionSettings.isInstagramEnabled()) {
                try {
                    InstagramCaption.Value value = InstagramCaption.create(LocketSocialCaptionSettings.instagramSpec());
                    if (value == null) throw new IllegalArgumentException("Invalid Instagram username or ID");
                    result.add(nativeSection("Instagram", nativeCaption(value.id(), value.text(), true)));
                } catch (Throwable error) {
                    reportNativeError(error);
                }
            }
        } catch (Throwable error) {
            // Preference storage failures also leave every unowned stock object unchanged.
            reportNativeError(error);
        }
        return result;
    }

    /**
     * Serializable static_content projection of the same values, for the existing writer/owner
     * integration and tests. It is not a separate carrier, account, or platform-card transport.
     * Unknown members survive. A null return explicitly means nothing changed.
     */
    public static JSONArray mergeOverlayItems(JSONArray source, MapLocationCaption.Spec mapSpec,
            boolean mapEnabled, InstagramCaption.Spec instagramSpec, boolean instagramEnabled)
            throws JSONException {
        JSONArray result = new JSONArray(source == null ? "[]" : source.toString());
        Map<String, PreviousOwned> previous = removeOwnedSections(result);
        MapLocationCaption.Value map = mapEnabled ? MapLocationCaption.create(mapSpec) : null;
        if (mapEnabled && map == null) throw new IllegalArgumentException("Invalid Map URL or coordinate range");
        if (map != null) result.put(replaceOwned(previous.get(MAP_ID), mapSection(map)));
        InstagramCaption.Value instagram = instagramEnabled ? InstagramCaption.create(instagramSpec) : null;
        if (instagramEnabled && instagram == null) throw new IllegalArgumentException("Invalid Instagram username or ID");
        if (instagram != null) result.put(replaceOwned(previous.get(INSTAGRAM_ID), instagramSection(instagram)));
        return map == null && instagram == null && previous.isEmpty() ? null
                : sameJsonContent(result, source) ? null : result;
    }

    /** Brings semantic JSON comparison to Android's older JSON implementation. */
    private static boolean sameJsonContent(Object left, Object right) {
        if (left == right) return true;
        if (left == null || right == null || JSONObject.NULL.equals(left) || JSONObject.NULL.equals(right)) {
            return false;
        }
        if (left instanceof JSONObject && right instanceof JSONObject) {
            JSONObject a = (JSONObject) left;
            JSONObject b = (JSONObject) right;
            if (a.length() != b.length()) return false;
            for (Iterator<String> keys = a.keys(); keys.hasNext();) {
                String key = keys.next();
                if (!sameJsonContent(a.opt(key), b.opt(key))) return false;
            }
            return true;
        }
        if (left instanceof JSONArray && right instanceof JSONArray) {
            JSONArray a = (JSONArray) left;
            JSONArray b = (JSONArray) right;
            if (a.length() != b.length()) return false;
            for (int index = 0; index < a.length(); index++) {
                if (!sameJsonContent(a.opt(index), b.opt(index))) return false;
            }
            return true;
        }
        return left.equals(right);
    }

    /** String convenience above the same lossless projection; off returns the exact original. */
    public static String mergeOverlayItemsJson(String source, MapLocationCaption.Spec mapSpec,
            boolean mapEnabled, InstagramCaption.Spec instagramSpec, boolean instagramEnabled)
            throws JSONException {
        if (source == null) return null;
        JSONArray merged = mergeOverlayItems(new JSONArray(source), mapSpec, mapEnabled, instagramSpec, instagramEnabled);
        return merged == null ? source : merged.toString();
    }

    public static JSONObject mapSection(MapLocationCaption.Value value) throws JSONException {
        return section("Map location", overlayItem(value.id(), value.text(), false));
    }

    public static JSONObject instagramSection(InstagramCaption.Value value) throws JSONException {
        return section("Instagram", overlayItem(value.id(), value.text(), true));
    }

    private static JSONObject overlayItem(String id, String text, boolean instagram)
            throws JSONException {
        JSONObject caption = new JSONObject();
        caption.put("type", "static_content");
        caption.put("text", text);
        caption.put("max_lines", 3);
        caption.put("text_color", "#FFFFFFFF");
        JSONObject background = new JSONObject();
        background.put("colors", colors(instagram));
        caption.put("background", background);
        JSONObject item = new JSONObject();
        item.put("overlay_id", id);
        item.put("source", "remote");
        item.put("caption", caption);
        return item;
    }

    private static JSONArray colors(boolean instagram) {
        JSONArray colors = new JSONArray();
        String[] values = instagram
                ? new String[] {"#FF833AB4", "#FFFD1D1D", "#FFFCB045"}
                : new String[] {"#FF1368CE", "#FF1D2A38"};
        for (String color : values) colors.put(color);
        return colors;
    }

    private static JSONObject section(String title, JSONObject item) throws JSONException {
        JSONObject section = new JSONObject();
        section.put("section", title);
        section.put("items", new JSONArray().put(item));
        return section;
    }

    private static List<Object> retainStockSections(List<Object> source) {
        List<Object> result = new ArrayList<>(source.size() + 2);
        for (Object section : source) {
            if (!ownedSection(section)) result.add(section);
        }
        return result;
    }

    private static boolean ownedSection(Object section) {
        if (section == null) return false;
        Object items = readField(section, "b");
        if (!(items instanceof List)) return false;
        for (Object item : (List<?>) items) {
            if (item == null) continue;
            Object idValue = readField(item, "a");
            String id = idValue instanceof String ? (String) idValue : null;
            if (MAP_ID.equals(id) || INSTAGRAM_ID.equals(id)) return true;
        }
        return false;
    }

    private static Map<String, PreviousOwned> removeOwnedSections(JSONArray source) {
        Map<String, PreviousOwned> previous = new HashMap<>();
        for (int index = source.length() - 1; index >= 0; index--) {
            JSONObject section = source.optJSONObject(index);
            if (section == null) continue;
            JSONArray items = section.optJSONArray("items");
            if (items == null) continue;
            for (int itemIndex = items.length() - 1; itemIndex >= 0; itemIndex--) {
                JSONObject item = items.optJSONObject(itemIndex);
                if (item == null) continue;
                String id = item.optString("overlay_id", null);
                if (!MAP_ID.equals(id) && !INSTAGRAM_ID.equals(id)) continue;
                previous.putIfAbsent(id, new PreviousOwned(section, item));
                items.remove(itemIndex);
            }
            // Never drop metadata that must be restored on the next enable.
            if (items.length() == 0 && section.length() == 2) source.remove(index);
        }
        return previous;
    }

    private static JSONObject replaceOwned(PreviousOwned previous, JSONObject replacement)
            throws JSONException {
        if (previous == null) return replacement;
        preserveUnknown(previous.item, replacement.getJSONArray("items").getJSONObject(0));
        return preserveUnknown(previous.section, replacement);
    }

    /** Only unknown keys are copied. Current validated text and style always take precedence. */
    private static JSONObject preserveUnknown(JSONObject previous, JSONObject replacement)
            throws JSONException {
        Iterator<String> keys = previous.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object oldValue = previous.get(key);
            if (!replacement.has(key)) {
                replacement.put(key, oldValue);
            } else if (oldValue instanceof JSONObject && replacement.optJSONObject(key) != null) {
                preserveUnknown((JSONObject) oldValue, replacement.getJSONObject(key));
            }
        }
        return replacement;
    }

    private static void reportNativeError(Throwable error) {
        lastNativeError = error.getClass().getSimpleName() + ": " + error.getMessage();
        LocketLogger.w(LOG_TAG, "That social caption is unavailable; preserving stock captions", error);
    }

    /** Exact Locket 2.6.2 factory: jo9.Z(idSuffix,text,emoji,gradientColors,textColor). */
    private static Object nativeCaption(String id, String text, boolean instagram) throws Exception {
        Method factory = Class.forName("jo9").getDeclaredMethod("Z", String.class, String.class,
                String.class, List.class, String.class);
        factory.setAccessible(true);
        List<String> gradient = new ArrayList<>();
        JSONArray palette = colors(instagram);
        for (int i = 0; i < palette.length(); i++) gradient.add(palette.getString(i));
        return factory.invoke(null, id.substring("caption:".length()), text, "", gradient, "#FFFFFFFF");
    }

    private static Object nativeSection(String title, Object caption) throws Exception {
        java.lang.reflect.Constructor<?> constructor = Class.forName("qf2")
                .getDeclaredConstructor(String.class, List.class);
        constructor.setAccessible(true);
        return constructor.newInstance(title, Collections.singletonList(caption));
    }

    private static Object readField(Object target, String name) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Returns whether the existing live stock-selection refresh succeeded; otherwise reopen picker. */
    public static boolean onSettingsChanged() {
        return LocketCaptionPresets.pushLiveCustomCaptions();
    }

    static String lastNativeError() {
        return lastNativeError;
    }

    public static boolean hasVerifiedNativeSchema() {
        try {
            Class.forName("jo9").getDeclaredMethod("Z", String.class, String.class,
                    String.class, List.class, String.class);
            Class.forName("qf2").getDeclaredConstructor(String.class, List.class);
            Class.forName("ve2").getDeclaredField("a");
            Class.forName("qf2").getDeclaredField("b");
            return true;
        } catch (Throwable error) {
            return false;
        }
    }
}
