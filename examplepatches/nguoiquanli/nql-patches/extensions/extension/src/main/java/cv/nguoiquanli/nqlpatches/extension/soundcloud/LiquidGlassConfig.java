package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable snapshot configuration and plain JSON presets for LiquidGlassTabBar.
 */
@SuppressWarnings("unused")
public final class LiquidGlassConfig {

    public static final String KEY_PREFIX = "lg_";

    // Master & UI switches
    public static final String K_ENABLED = "lg_enabled";
    public static final String K_GLASS_SLIDERS = "lg_glass_sliders";
    public static final String K_HIDE_PLUS_ICON = "lg_hide_plus_icon";

    // Optics
    public static final String K_TRANSPARENCY = "lg_transparency_pct";      // 0..100
    public static final String K_BLUR_DP = "lg_blur_dp";                    // 0..24
    public static final String K_SATURATION = "lg_saturation";              // 0.25..2.5
    public static final String K_REFRACTION_DP = "lg_refraction_dp";        // 0..56
    public static final String K_MINI_REFR_SCALE = "lg_mini_refr_scale";    // 0..1.5
    public static final String K_DISPERSION = "lg_dispersion";              // 0..3.0
    public static final String K_LENS_DISP_SCALE = "lg_lens_disp_scale";    // 0..2.0
    public static final String K_DEPTH_EFFECT = "lg_depth_effect";          // 0..1.5
    public static final String K_RIM_ALPHA = "lg_rim_alpha";                // 0..1.5
    public static final String K_SHEEN = "lg_sheen_enabled";

    // Tab bar & lens
    public static final String K_CAPSULE_MARGIN = "lg_capsule_margin_dp";   // 4..32
    public static final String K_ICON_SIZE = "lg_icon_size_dp";             // 24..32
    public static final String K_SHOW_PLUS_CHIP = "lg_show_plus_chip";
    public static final String K_LENS_HIGHLIGHT = "lg_lens_highlight";
    public static final String K_LENS_PRESS_SCALE = "lg_lens_press_scale";  // 1.05..1.65

    // Mini-player & gestures
    public static final String K_MINI_HIDE_FOLLOW = "lg_mini_hide_follow";
    public static final String K_MINI_VISUALIZER = "lg_mini_visualizer";
    public static final String K_MINI_SWIPE_NEXT = "lg_mini_swipe_next";
    public static final String K_MINI_LONG_PRESS = "lg_mini_long_press";
    public static final String K_MINI_PULL_GLOW = "lg_mini_pull_glow";
    public static final String K_PLAY_RING_GLOW = "lg_play_ring_glow";
    public static final String K_ACCENT_CONTROLS = "lg_accent_controls";
    public static final String K_ZALGO_FILTER = "lg_zalgo_filter";
    public static final String K_HAPTICS = "lg_haptics";

    // User presets JSON map
    public static final String K_USER_PRESETS = "lg_user_presets";
    public static final String K_HIDDEN_BUILTINS = "lg_hidden_builtins";

    // Built-in preset IDs
    public static final String PRESET_DEFAULT = "default";
    public static final String PRESET_CRYSTAL = "crystal";
    public static final String PRESET_FROSTED = "frosted";
    public static final String PRESET_PRISM = "prism";
    public static final String PRESET_SMOKE = "smoke";
    public static final String PRESET_MINIMAL = "minimal";

    public static final String[] BUILTIN_IDS = {
            PRESET_DEFAULT,
            PRESET_CRYSTAL,
            PRESET_FROSTED,
            PRESET_PRISM,
            PRESET_SMOKE,
            PRESET_MINIMAL,
    };

    private static volatile Snapshot cached;
    private static volatile int versionCounter = 1;
    private static volatile boolean listenerRegistered;

    private LiquidGlassConfig() {
    }

    /** Called directly from patched NavigationTargetsProvider. */
    public static boolean shouldHidePlusIcon() {
        return MorphePrefs.getBoolean(K_HIDE_PLUS_ICON, false);
    }

    public static final class Snapshot {
        public final int version;
        public final boolean enabled;
        public final boolean glassSliders;
        public final boolean hidePlusIcon;

        public final float transparencyPct;
        public final float blurDp;
        public final float saturation;
        public final float refractionDp;
        public final float miniRefractionScale;
        public final float dispersion;
        public final float lensDispersionScale;
        public final float depthEffect;
        public final float rimAlpha;
        public final boolean sheenEnabled;

        public final float capsuleMarginDp;
        public final float iconSizeDp;
        public final boolean showPlusChip;
        public final boolean lensHighlight;
        public final float lensPressScale;

        public final boolean miniHideFollow;
        public final boolean miniVisualizer;
        public final boolean miniSwipeNext;
        public final boolean miniLongPressMenu;
        public final boolean miniPullGlow;
        public final boolean playRingGlow;
        public final boolean accentControls;
        public final boolean zalgoFilter;
        public final boolean haptics;

        Snapshot(int version, SharedPreferences p) {
            this.version = version;
            if (p == null) {
                enabled = true;
                glassSliders = true;
                hidePlusIcon = false;

                transparencyPct = 54f;
                blurDp = 6.0f;
                saturation = 1.45f;
                refractionDp = 28f;
                miniRefractionScale = 0.72f;
                dispersion = 1.15f;
                lensDispersionScale = 1.0f;
                depthEffect = 0f;
                rimAlpha = 1.0f;
                sheenEnabled = true;

                capsuleMarginDp = 14f;
                iconSizeDp = 27f;
                showPlusChip = true;
                lensHighlight = true;
                lensPressScale = 78f / 56f;

                miniHideFollow = true;
                miniVisualizer = true;
                miniSwipeNext = true;
                miniLongPressMenu = true;
                miniPullGlow = true;
                playRingGlow = true;
                accentControls = true;
                zalgoFilter = true;
                haptics = true;
                return;
            }
            enabled = PatchMenu.hasGlass() && p.getBoolean(K_ENABLED, true);
            glassSliders = p.getBoolean(K_GLASS_SLIDERS, true);
            hidePlusIcon = p.getBoolean(K_HIDE_PLUS_ICON, false);

            transparencyPct = clamp(p.getFloat(K_TRANSPARENCY, 54f), 0f, 100f);
            blurDp = clamp(p.getFloat(K_BLUR_DP, 6.0f), 0f, 24f);
            saturation = clamp(p.getFloat(K_SATURATION, 1.45f), 0.25f, 2.5f);
            refractionDp = clamp(p.getFloat(K_REFRACTION_DP, 28f), 0f, 56f);
            miniRefractionScale = clamp(p.getFloat(K_MINI_REFR_SCALE, 0.72f), 0f, 1.5f);
            dispersion = clamp(p.getFloat(K_DISPERSION, 1.15f), 0f, 3.0f);
            lensDispersionScale = clamp(p.getFloat(K_LENS_DISP_SCALE, 1.0f), 0f, 2.0f);
            depthEffect = clamp(p.getFloat(K_DEPTH_EFFECT, 0f), 0f, 1.5f);
            rimAlpha = clamp(p.getFloat(K_RIM_ALPHA, 1.0f), 0f, 1.5f);
            sheenEnabled = p.getBoolean(K_SHEEN, true);

            capsuleMarginDp = clamp(p.getFloat(K_CAPSULE_MARGIN, 14f), 4f, 32f);
            iconSizeDp = clamp(p.getFloat(K_ICON_SIZE, 27f), 24f, 32f);
            showPlusChip = p.getBoolean(K_SHOW_PLUS_CHIP, true);
            lensHighlight = p.getBoolean(K_LENS_HIGHLIGHT, true);
            lensPressScale = clamp(p.getFloat(K_LENS_PRESS_SCALE, 78f / 56f), 1.05f, 1.65f);

            miniHideFollow = p.getBoolean(K_MINI_HIDE_FOLLOW, true);
            miniVisualizer = p.getBoolean(K_MINI_VISUALIZER, true);
            miniSwipeNext = p.getBoolean(K_MINI_SWIPE_NEXT, true);
            miniLongPressMenu = p.getBoolean(K_MINI_LONG_PRESS, true);
            miniPullGlow = p.getBoolean(K_MINI_PULL_GLOW, true);
            playRingGlow = p.getBoolean(K_PLAY_RING_GLOW, true);
            accentControls = p.getBoolean(K_ACCENT_CONTROLS, true);
            zalgoFilter = p.getBoolean(K_ZALGO_FILTER, true);
            haptics = p.getBoolean(K_HAPTICS, true);
        }
    }

    public static Snapshot get() {
        ensureListener();
        Snapshot s = cached;
        if (s != null) return s;
        synchronized (LiquidGlassConfig.class) {
            if (cached == null) {
                cached = new Snapshot(versionCounter++, MorphePrefs.raw());
            }
            return cached;
        }
    }

    public static void reload() {
        synchronized (LiquidGlassConfig.class) {
            cached = new Snapshot(versionCounter++, MorphePrefs.raw());
        }
    }

    private static void ensureListener() {
        if (listenerRegistered) return;
        synchronized (LiquidGlassConfig.class) {
            if (listenerRegistered) return;
            listenerRegistered = true;
            MorphePrefs.addListener(key -> {
                if (key != null && key.startsWith(KEY_PREFIX)) {
                    reload();
                }
            });
        }
    }

    public static String presetDisplayName(Context ctx, String id) {
        if (PRESET_CRYSTAL.equals(id)) return PatchStrings.get(ctx, "morphe_lg_preset_crystal", "Crystal Clear");
        if (PRESET_FROSTED.equals(id)) return PatchStrings.get(ctx, "morphe_lg_preset_frosted", "Frosted Satin");
        if (PRESET_PRISM.equals(id)) return PatchStrings.get(ctx, "morphe_lg_preset_prism", "Liquid Prism");
        if (PRESET_SMOKE.equals(id)) return PatchStrings.get(ctx, "morphe_lg_preset_smoke", "Dark Smoke");
        if (PRESET_MINIMAL.equals(id)) return PatchStrings.get(ctx, "morphe_lg_preset_minimal", "Minimal");
        return PatchStrings.get(ctx, "morphe_lg_preset_default", "Classic Glass");
    }

    public static JSONObject buildPresetJson(String id) {
        JSONObject o = new JSONObject();
        try {
            if (PRESET_CRYSTAL.equals(id)) {
                o.put("transparency_pct", 74.0);
                o.put("blur_dp", 2.5);
                o.put("saturation", 1.25);
                o.put("refraction_dp", 36.0);
                o.put("mini_refr_scale", 0.85);
                o.put("dispersion", 1.65);
                o.put("lens_disp_scale", 1.2);
                o.put("depth_effect", 0.35);
                o.put("rim_alpha", 1.25);
                o.put("sheen_enabled", true);
                o.put("show_plus_chip", true);
            } else if (PRESET_FROSTED.equals(id)) {
                o.put("transparency_pct", 34.0);
                o.put("blur_dp", 14.0);
                o.put("saturation", 1.60);
                o.put("refraction_dp", 18.0);
                o.put("mini_refr_scale", 0.65);
                o.put("dispersion", 0.55);
                o.put("lens_disp_scale", 0.8);
                o.put("depth_effect", 0.0);
                o.put("rim_alpha", 0.85);
                o.put("sheen_enabled", true);
                o.put("show_plus_chip", true);
            } else if (PRESET_PRISM.equals(id)) {
                o.put("transparency_pct", 58.0);
                o.put("blur_dp", 5.0);
                o.put("saturation", 1.80);
                o.put("refraction_dp", 40.0);
                o.put("mini_refr_scale", 0.90);
                o.put("dispersion", 2.40);
                o.put("lens_disp_scale", 1.45);
                o.put("depth_effect", 0.60);
                o.put("rim_alpha", 1.30);
                o.put("sheen_enabled", true);
                o.put("show_plus_chip", true);
            } else if (PRESET_SMOKE.equals(id)) {
                o.put("transparency_pct", 22.0);
                o.put("blur_dp", 10.0);
                o.put("saturation", 1.20);
                o.put("refraction_dp", 16.0);
                o.put("mini_refr_scale", 0.60);
                o.put("dispersion", 0.40);
                o.put("lens_disp_scale", 0.65);
                o.put("depth_effect", 0.0);
                o.put("rim_alpha", 0.65);
                o.put("sheen_enabled", true);
                o.put("show_plus_chip", true);
            } else if (PRESET_MINIMAL.equals(id)) {
                o.put("transparency_pct", 64.0);
                o.put("blur_dp", 4.0);
                o.put("saturation", 1.15);
                o.put("refraction_dp", 0.0);
                o.put("mini_refr_scale", 0.0);
                o.put("dispersion", 0.0);
                o.put("lens_disp_scale", 0.0);
                o.put("depth_effect", 0.0);
                o.put("rim_alpha", 0.55);
                o.put("sheen_enabled", false);
                o.put("show_plus_chip", false);
            } else {
                o.put("transparency_pct", 54.0);
                o.put("blur_dp", 6.0);
                o.put("saturation", 1.45);
                o.put("refraction_dp", 28.0);
                o.put("mini_refr_scale", 0.72);
                o.put("dispersion", 1.15);
                o.put("lens_disp_scale", 1.0);
                o.put("depth_effect", 0.0);
                o.put("rim_alpha", 1.0);
                o.put("sheen_enabled", true);
                o.put("capsule_margin_dp", 14.0);
                o.put("icon_size_dp", 27.0);
                o.put("show_plus_chip", true);
                o.put("lens_highlight", true);
                o.put("lens_press_scale", 78.0 / 56.0);
                o.put("mini_hide_follow", true);
                o.put("mini_swipe_next", true);
                o.put("mini_long_press", true);
                o.put("mini_pull_glow", true);
                o.put("play_ring_glow", true);
                o.put("accent_controls", true);
                o.put("zalgo_filter", true);
                o.put("haptics", true);
            }
        } catch (Throwable ignored) {
        }
        return o;
    }

    public static JSONObject snapshotToPresetJson(Snapshot s) {
        JSONObject o = new JSONObject();
        try {
            o.put("transparency_pct", s.transparencyPct);
            o.put("blur_dp", s.blurDp);
            o.put("saturation", s.saturation);
            o.put("refraction_dp", s.refractionDp);
            o.put("mini_refr_scale", s.miniRefractionScale);
            o.put("dispersion", s.dispersion);
            o.put("lens_disp_scale", s.lensDispersionScale);
            o.put("depth_effect", s.depthEffect);
            o.put("rim_alpha", s.rimAlpha);
            o.put("sheen_enabled", s.sheenEnabled);
            o.put("capsule_margin_dp", s.capsuleMarginDp);
            o.put("icon_size_dp", s.iconSizeDp);
            o.put("show_plus_chip", s.showPlusChip);
            o.put("lens_highlight", s.lensHighlight);
            o.put("lens_press_scale", s.lensPressScale);
            o.put("mini_hide_follow", s.miniHideFollow);
            o.put("mini_swipe_next", s.miniSwipeNext);
            o.put("mini_long_press", s.miniLongPressMenu);
            o.put("mini_pull_glow", s.miniPullGlow);
            o.put("play_ring_glow", s.playRingGlow);
            o.put("accent_controls", s.accentControls);
            o.put("zalgo_filter", s.zalgoFilter);
            o.put("haptics", s.haptics);
        } catch (Throwable ignored) {
        }
        return o;
    }

    public static void applyPreset(String id) {
        applyPresetJson(buildPresetJson(id));
    }

    public static void applyPresetJson(JSONObject incoming) {
        SharedPreferences p = MorphePrefs.raw();
        if (p == null) return;
        JSONObject base = buildPresetJson(PRESET_DEFAULT);
        if (incoming != null) {
            Iterator<String> it = incoming.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (!incoming.isNull(k)) {
                    try {
                        base.put(k, incoming.get(k));
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        SharedPreferences.Editor ed = p.edit();
        ed.putFloat(K_TRANSPARENCY, VisualizerConfig.optFloat(base, "transparency_pct", 54f, 0f, 100f));
        ed.putFloat(K_BLUR_DP, VisualizerConfig.optFloat(base, "blur_dp", 6.0f, 0f, 24f));
        ed.putFloat(K_SATURATION, VisualizerConfig.optFloat(base, "saturation", 1.45f, 0.25f, 2.5f));
        ed.putFloat(K_REFRACTION_DP, VisualizerConfig.optFloat(base, "refraction_dp", 28f, 0f, 56f));
        ed.putFloat(K_MINI_REFR_SCALE, VisualizerConfig.optFloat(base, "mini_refr_scale", 0.72f, 0f, 1.5f));
        ed.putFloat(K_DISPERSION, VisualizerConfig.optFloat(base, "dispersion", 1.15f, 0f, 3.0f));
        ed.putFloat(K_LENS_DISP_SCALE, VisualizerConfig.optFloat(base, "lens_disp_scale", 1.0f, 0f, 2.0f));
        ed.putFloat(K_DEPTH_EFFECT, VisualizerConfig.optFloat(base, "depth_effect", 0f, 0f, 1.5f));
        ed.putFloat(K_RIM_ALPHA, VisualizerConfig.optFloat(base, "rim_alpha", 1.0f, 0f, 1.5f));
        ed.putBoolean(K_SHEEN, base.optBoolean("sheen_enabled", true));
        ed.putFloat(K_CAPSULE_MARGIN, VisualizerConfig.optFloat(base, "capsule_margin_dp", 14f, 4f, 32f));
        ed.putFloat(K_ICON_SIZE, VisualizerConfig.optFloat(base, "icon_size_dp", 27f, 24f, 32f));
        ed.putBoolean(K_SHOW_PLUS_CHIP, base.optBoolean("show_plus_chip", true));
        ed.putBoolean(K_LENS_HIGHLIGHT, base.optBoolean("lens_highlight", true));
        ed.putFloat(K_LENS_PRESS_SCALE, VisualizerConfig.optFloat(base, "lens_press_scale", 78f / 56f, 1.05f, 1.65f));
        ed.putBoolean(K_MINI_HIDE_FOLLOW, base.optBoolean("mini_hide_follow", true));
        ed.putBoolean(K_MINI_SWIPE_NEXT, base.optBoolean("mini_swipe_next", true));
        ed.putBoolean(K_MINI_LONG_PRESS, base.optBoolean("mini_long_press", true));
        ed.putBoolean(K_MINI_PULL_GLOW, base.optBoolean("mini_pull_glow", true));
        ed.putBoolean(K_PLAY_RING_GLOW, base.optBoolean("play_ring_glow", true));
        ed.putBoolean(K_ACCENT_CONTROLS, base.optBoolean("accent_controls", true));
        ed.putBoolean(K_ZALGO_FILTER, base.optBoolean("zalgo_filter", true));
        ed.putBoolean(K_HAPTICS, base.optBoolean("haptics", true));
        ed.apply();
        reload();
        MorphePrefs.notifyChanged(K_TRANSPARENCY);
    }

    public static boolean isBuiltinHidden(String id) {
        String raw = MorphePrefs.getString(K_HIDDEN_BUILTINS, "");
        if (raw.isEmpty() || id == null) return false;
        for (String part : raw.split(",")) {
            if (id.equals(part.trim())) return true;
        }
        return false;
    }

    public static void hideBuiltinPreset(String id) {
        if (id == null || id.isEmpty() || isBuiltinHidden(id)) return;
        String raw = MorphePrefs.getString(K_HIDDEN_BUILTINS, "");
        MorphePrefs.putString(K_HIDDEN_BUILTINS, raw.isEmpty() ? id : (raw + "," + id));
    }

    public static void restoreAllBuiltins() {
        MorphePrefs.putString(K_HIDDEN_BUILTINS, "");
    }

    public static Map<String, JSONObject> loadUserPresets() {
        Map<String, JSONObject> map = new LinkedHashMap<>();
        String raw = MorphePrefs.getString(K_USER_PRESETS, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!root.isNull(k)) {
                    JSONObject obj = root.optJSONObject(k);
                    if (obj != null) map.put(k, obj);
                }
            }
        } catch (Throwable ignored) {
        }
        return map;
    }

    public static void saveUserPresets(Map<String, JSONObject> map) {
        JSONObject root = new JSONObject();
        try {
            for (Map.Entry<String, JSONObject> e : map.entrySet()) {
                root.put(e.getKey(), e.getValue());
            }
        } catch (Throwable ignored) {
        }
        MorphePrefs.putString(K_USER_PRESETS, root.toString());
    }

    public static String exportPresetJson(String name, JSONObject settings) throws Exception {
        return VisualizerConfig.exportPresetJson(name, settings);
    }

    public static VisualizerConfig.DecodedPreset parsePresetJson(String raw) throws Exception {
        return VisualizerConfig.parsePresetJson(raw);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}