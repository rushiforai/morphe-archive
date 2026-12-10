/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPhenotypeManager.java
// Java / Android API 26+ / In-app Phenotype Flag Manager, Curated Presets (Ultra Pixel, Modern UI, Editor) & Startup Overrides

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class PhotosPhenotypeManager {

    public static final String PRESET_NONE = "none";
    public static final String PRESET_ULTRA_PIXEL = "ultra_pixel";
    public static final String PRESET_MODERN_UI = "modern_ui";
    public static final String PRESET_EDITOR = "editor";

    public static final String KEY_PRESET = "photos_phenotype_preset";
    public static final String KEY_OVERRIDES_JSON = "photos_phenotype_overrides_json";

    private static final ConcurrentHashMap<String, Object> OVERRIDES = new ConcurrentHashMap<>();
    private static volatile boolean loaded = false;

    private static final Map<String, Map<String, Object>> CURATED_PRESETS;

    static {
        Map<String, Map<String, Object>> presets = new LinkedHashMap<>();

        Map<String, Object> ultraPixel = new LinkedHashMap<>();
        ultraPixel.put("PhotosEditor__enable_hdr_gainmap_editing", Boolean.TRUE);
        ultraPixel.put("PhotosEditor__enable_ultra_hdr_viewer", Boolean.TRUE);
        ultraPixel.put("PhotosEditor__enable_best_take_ui", Boolean.TRUE);
        ultraPixel.put("PhotosEditor__enable_audio_magic_eraser", Boolean.TRUE);
        ultraPixel.put("PhotosViewer__enable_120hz_fling_physics", Boolean.TRUE);
        ultraPixel.put("PhotosViewer__enable_raw_dng_quick_preview", Boolean.TRUE);
        presets.put(PRESET_ULTRA_PIXEL, Collections.unmodifiableMap(ultraPixel));

        Map<String, Object> modernUi = new LinkedHashMap<>();
        modernUi.put("PhotosHome__enable_floating_tab_bar", Boolean.TRUE);
        modernUi.put("PhotosHome__enable_m3_expressive_chrome", Boolean.TRUE);
        modernUi.put("PhotosCollections__enable_collections_hub_v2", Boolean.TRUE);
        modernUi.put("PhotosStories__enable_scrapbook_carousel", Boolean.TRUE);
        modernUi.put("PhotosSearch__enable_modern_chips_bar", Boolean.TRUE);
        presets.put(PRESET_MODERN_UI, Collections.unmodifiableMap(modernUi));

        Map<String, Object> editor = new LinkedHashMap<>();
        editor.put("PhotosEditor__enable_pro_tone_curves", Boolean.TRUE);
        editor.put("PhotosEditor__enable_portrait_blur_depth", Boolean.TRUE);
        editor.put("PhotosEditor__enable_sky_palette_presets", Boolean.TRUE);
        editor.put("PhotosEditor__enable_video_stabilize_v2", Boolean.TRUE);
        editor.put("PhotosEditor__enable_lossless_crop_export", Boolean.TRUE);
        presets.put(PRESET_EDITOR, Collections.unmodifiableMap(editor));

        CURATED_PRESETS = Collections.unmodifiableMap(presets);
    }

    private PhotosPhenotypeManager() {
    }

    public static synchronized void ensureLoaded() {
        if (loaded) return;
        OVERRIDES.clear();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            String raw = sp.getString(KEY_OVERRIDES_JSON, "");
            if (raw != null && !raw.isEmpty()) {
                try {
                    JSONObject obj = new JSONObject(raw);
                    Iterator<String> it = obj.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        Object v = obj.opt(k);
                        if (v instanceof Boolean || v instanceof Long || v instanceof Integer || v instanceof String) {
                            OVERRIDES.put(k, v instanceof Integer ? ((Integer) v).longValue() : v);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        String preset = getActivePreset();
        if (OVERRIDES.isEmpty() && !PRESET_NONE.equals(preset)) {
            applyPresetInternal(preset, false);
        }
        loaded = true;
    }

    public static synchronized void resetForTesting() {
        OVERRIDES.clear();
        loaded = false;
    }

    public static String normalizePreset(String preset) {
        if (preset == null) return PRESET_NONE;
        String clean = preset.trim().toLowerCase(java.util.Locale.ROOT);
        if (PRESET_ULTRA_PIXEL.equals(clean) || PRESET_MODERN_UI.equals(clean) || PRESET_EDITOR.equals(clean)) {
            return clean;
        }
        return PRESET_NONE;
    }

    public static String getActivePreset() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String def = PhotosSettings.getBuildDefault(KEY_PRESET);
        String fallback = def != null ? normalizePreset(def) : PRESET_NONE;
        if (sp == null) return fallback;
        return normalizePreset(sp.getString(KEY_PRESET, fallback));
    }

    public static synchronized void applyPreset(String preset) {
        applyPresetInternal(preset, true);
    }

    private static void applyPresetInternal(String preset, boolean persist) {
        String norm = normalizePreset(preset);
        Map<String, Object> entries = CURATED_PRESETS.get(norm);
        if (entries != null) {
            OVERRIDES.putAll(entries);
        } else if (PRESET_NONE.equals(norm)) {
            OVERRIDES.clear();
        }
        loaded = true;
        if (persist) {
            SharedPreferences sp = PhotosSettings.rawPrefs();
            if (sp != null) {
                sp.edit().putString(KEY_PRESET, norm).apply();
            }
            persistOverrides();
        }
    }

    public static synchronized void setBooleanOverride(String flagName, boolean value) {
        if (flagName == null || flagName.trim().isEmpty()) return;
        ensureLoaded();
        OVERRIDES.put(flagName.trim(), value);
        persistOverrides();
    }

    public static synchronized void setLongOverride(String flagName, long value) {
        if (flagName == null || flagName.trim().isEmpty()) return;
        ensureLoaded();
        OVERRIDES.put(flagName.trim(), value);
        persistOverrides();
    }

    public static synchronized void setStringOverride(String flagName, String value) {
        if (flagName == null || flagName.trim().isEmpty() || value == null) return;
        ensureLoaded();
        OVERRIDES.put(flagName.trim(), value);
        persistOverrides();
    }

    public static synchronized void removeOverride(String flagName) {
        if (flagName == null) return;
        ensureLoaded();
        OVERRIDES.remove(flagName.trim());
        persistOverrides();
    }

    public static synchronized void clearOverrides() {
        OVERRIDES.clear();
        loaded = true;
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().putString(KEY_PRESET, PRESET_NONE).remove(KEY_OVERRIDES_JSON).apply();
        }
    }

    public static Map<String, Object> getAllOverrides() {
        ensureLoaded();
        return Collections.unmodifiableMap(new LinkedHashMap<>(OVERRIDES));
    }

    public static int getOverrideCount() {
        ensureLoaded();
        return OVERRIDES.size();
    }

    public static boolean resolveBooleanFlag(String flagName, boolean original) {
        if (flagName == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER)) {
            return original;
        }
        ensureLoaded();
        Object v = OVERRIDES.get(flagName);
        if (v instanceof Boolean) {
            PhotosHooks.recordHit("phenotype_flag_override");
            return (Boolean) v;
        }
        return original;
    }

    public static long resolveLongFlag(String flagName, long original) {
        if (flagName == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER)) {
            return original;
        }
        ensureLoaded();
        Object v = OVERRIDES.get(flagName);
        if (v instanceof Number) {
            PhotosHooks.recordHit("phenotype_flag_override");
            return ((Number) v).longValue();
        }
        return original;
    }

    public static String resolveStringFlag(String flagName, String original) {
        if (flagName == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER)) {
            return original;
        }
        ensureLoaded();
        Object v = OVERRIDES.get(flagName);
        if (v instanceof String) {
            PhotosHooks.recordHit("phenotype_flag_override");
            return (String) v;
        }
        return original;
    }

    private static void persistOverrides() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, Object> e : OVERRIDES.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            sp.edit().putString(KEY_OVERRIDES_JSON, obj.toString()).apply();
        } catch (Throwable ignored) {
        }
    }
}
