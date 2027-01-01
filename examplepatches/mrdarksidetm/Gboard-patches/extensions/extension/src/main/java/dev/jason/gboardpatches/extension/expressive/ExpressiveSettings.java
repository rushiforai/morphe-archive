package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Persistent settings store and asset importer for Expressive Keyboard. */
public final class ExpressiveSettings {
    public static final String PREF_KEY_ENABLED = "pref_expressive_keyboard_enabled";
    public static final String PREF_KEY_DESIGN_STYLE = "pref_expressive_design_style";
    public static final String PREF_KEY_ACTIVE_SKIN_ID = "pref_expressive_active_skin_id";
    public static final String PREF_KEY_SHAPE_PRESET = "pref_expressive_shape_preset";
    public static final String PREF_KEY_SHAPE_SCOPE = "pref_expressive_shape_scope";
    public static final String PREF_KEY_SHAPE_WAVES = "pref_expressive_shape_waves";
    public static final String PREF_KEY_SHAPE_AMPLITUDE = "pref_expressive_shape_amplitude";
    public static final String PREF_KEY_KEY_CORNER_DP = "pref_expressive_key_corner_dp";
    public static final String PREF_KEY_KEY_OPACITY = "pref_expressive_key_opacity";
    public static final String PREF_KEY_KEYBOARD_OPACITY = "pref_expressive_keyboard_opacity";
    public static final String PREF_KEY_WINDOW_BLUR_PX = "pref_expressive_window_blur_px";
    public static final String PREF_KEY_BORDER_STYLE = "pref_expressive_border_style";
    public static final String PREF_KEY_PRESS_ANIM = "pref_expressive_press_anim";
    public static final String PREF_KEY_ANIM_SPEED = "pref_expressive_anim_speed";
    public static final String PREF_KEY_THEME_MODE = "pref_expressive_theme_mode";
    public static final String PREF_KEY_MATERIAL_YOU = "pref_expressive_material_you";
    public static final String PREF_KEY_USE_CUSTOM_COLORS = "pref_expressive_use_custom_colors";
    public static final String PREF_KEY_COLOR_ACCENT = "pref_expressive_color_accent";
    public static final String PREF_KEY_COLOR_BG = "pref_expressive_color_bg";
    public static final String PREF_KEY_COLOR_KEY = "pref_expressive_color_key";
    public static final String PREF_KEY_COLOR_KEY_TEXT = "pref_expressive_color_key_text";
    public static final String PREF_KEY_COLOR_FUNC = "pref_expressive_color_func";
    public static final String PREF_KEY_COLOR_FUNC_TEXT = "pref_expressive_color_func_text";
    public static final String PREF_KEY_PHOTO_PATH = "pref_expressive_photo_path";
    public static final String PREF_KEY_PHOTO_FIT = "pref_expressive_photo_fit";
    public static final String PREF_KEY_PHOTO_BLUR = "pref_expressive_photo_blur";
    public static final String PREF_KEY_PHOTO_DIM = "pref_expressive_photo_dim";
    public static final String PREF_KEY_VIDEO_PATH = "pref_expressive_video_path";
    public static final String PREF_KEY_VIDEO_DIM = "pref_expressive_video_dim";
    public static final String PREF_KEY_FONT_STYLE = "pref_expressive_font_style";
    public static final String PREF_KEY_FONT_WEIGHT = "pref_expressive_font_weight";
    public static final String PREF_KEY_FONT_SCALE = "pref_expressive_font_scale";
    public static final String PREF_KEY_CUSTOM_FONT_PATH = "pref_expressive_custom_font_path";
    public static final String PREF_KEY_HIDE_KEY_HINTS = "pref_expressive_hide_key_hints";
    public static final String PREF_KEY_SOUND_STYLE = "pref_expressive_sound_style";
    public static final String PREF_KEY_SOUND_VOLUME = "pref_expressive_sound_volume";
    public static final String PREF_KEY_CUSTOM_SOUND_PATH = "pref_expressive_custom_sound_path";
    public static final String PREF_KEY_HAPTIC_PROFILE = "pref_expressive_haptic_profile";
    public static final String PREF_KEY_HAPTIC_STRENGTH = "pref_expressive_haptic_strength";
    public static final String PREF_KEY_GLASS_REFRACTION = "pref_expressive_glass_refraction";
    public static final String PREF_KEY_GLASS_DISPERSION = "pref_expressive_glass_dispersion";
    public static final String PREF_KEY_GLASS_FROST = "pref_expressive_glass_frost";
    public static final String PREF_KEY_GLASS_GRAIN = "pref_expressive_glass_grain";
    public static final String PREF_KEY_GLASS_HIGHLIGHT = "pref_expressive_glass_highlight";
    public static final String PREF_KEY_GLASS_RIM = "pref_expressive_glass_rim";
    public static final String PREF_KEY_TOUCH_TRAIL = "pref_expressive_touch_trail";
    public static final String PREF_KEY_PARTICLES = "pref_expressive_particles";
    public static final String PREF_KEY_PARTICLE_COLOR = "pref_expressive_particle_color";
    public static final String PREF_KEY_GL_OVERLAY = "pref_expressive_gl_overlay";
    public static final String PREF_KEY_GL_FPS = "pref_expressive_gl_fps";
    public static final String PREF_KEY_SHADER_WAVE = "pref_expressive_shader_wave";
    public static final String PREF_KEY_SHADER_WAVE_POWER = "pref_expressive_shader_wave_power";
    public static final String PREF_KEY_TILT_PARALLAX = "pref_expressive_tilt_parallax";
    public static final String PREF_KEY_TILT_PARALLAX_POWER = "pref_expressive_tilt_parallax_power";
    public static final String PREF_KEY_SKIN_OPTIONS_JSON = "pref_expressive_skin_options_json";
    public static final String PREF_KEY_ENABLED_PLUGINS_JSON = "pref_expressive_enabled_plugins_json";
    public static final String PREF_KEY_PLUGIN_CONFIGS_JSON = "pref_expressive_plugin_configs_json";
    public static final String PREF_KEY_PLUGIN_STORAGE_JSON = "pref_expressive_plugin_storage_json";

    public static final boolean DEFAULT_ENABLED = false;
    private static volatile boolean cachedEnabled = DEFAULT_ENABLED;

    private ExpressiveSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return GboardPatchesSettings.preferences(context);
    }

    public static boolean isEnabledRuntime() {
        try {
            SharedPreferences prefs = GboardFlagRuntimeContext.preferencesOrNull();
            if (prefs != null) {
                boolean enabled = prefs.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
                cachedEnabled = enabled;
                return enabled;
            }
        } catch (Throwable ignored) {
        }
        return cachedEnabled;
    }

    public static boolean readEnabled(SharedPreferences prefs) {
        if (prefs == null) {
            return cachedEnabled;
        }
        boolean enabled = prefs.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        cachedEnabled = enabled;
        return enabled;
    }

    public static void setEnabled(SharedPreferences prefs, boolean enabled) {
        cachedEnabled = enabled;
        if (prefs != null) {
            prefs.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        }
    }

    public static void applyDesignStyle(SharedPreferences prefs, ExpressiveConfig.DesignStyle style) {
        if (prefs == null || style == null) return;
        ExpressiveConfig.PressAnimPreset defaultPress = ExpressiveConfig.PressAnimPreset.JELLY;
        if (style == ExpressiveConfig.DesignStyle.CLASSIC
                || style == ExpressiveConfig.DesignStyle.SAMSUNG) {
            defaultPress = ExpressiveConfig.PressAnimPreset.SCALE;
        } else if (style == ExpressiveConfig.DesignStyle.MINECRAFT
                || style == ExpressiveConfig.DesignStyle.NEUMORPH) {
            defaultPress = ExpressiveConfig.PressAnimPreset.SINK;
        } else if (style == ExpressiveConfig.DesignStyle.GLASS
                || style == ExpressiveConfig.DesignStyle.EXPRESSIVE) {
            defaultPress = ExpressiveConfig.PressAnimPreset.JELLY;
        }

        prefs.edit()
                .putString(PREF_KEY_DESIGN_STYLE, style.id)
                .putString(PREF_KEY_ACTIVE_SKIN_ID, style.skinId)
                .putString(PREF_KEY_SHAPE_PRESET, style.defaultShape.id)
                .putInt(PREF_KEY_SHAPE_WAVES, style.defaultShape.defaultWaves)
                .putFloat(PREF_KEY_SHAPE_AMPLITUDE, style.defaultShape.defaultAmplitude)
                .putFloat(PREF_KEY_KEY_CORNER_DP, style.defaultCornerDp)
                .putString(PREF_KEY_FONT_STYLE, style.defaultFont.id)
                .putInt(PREF_KEY_FONT_WEIGHT, style.defaultWeight)
                .putString(PREF_KEY_PRESS_ANIM, defaultPress.id)
                .putInt(PREF_KEY_KEY_OPACITY,
                        style == ExpressiveConfig.DesignStyle.GLASS ? 72 : 100)
                .putInt(PREF_KEY_KEYBOARD_OPACITY,
                        style == ExpressiveConfig.DesignStyle.GLASS ? 65 : 100)
                .putInt(PREF_KEY_WINDOW_BLUR_PX,
                        style == ExpressiveConfig.DesignStyle.GLASS ? 36 : 0)
                .commit();
    }

    public static ExpressiveConfig.Snapshot readSnapshot(SharedPreferences prefs) {
        if (prefs == null) {
            return defaultSnapshot();
        }
        boolean enabled = readEnabled(prefs);
        ExpressiveConfig.DesignStyle designStyle = ExpressiveConfig.DesignStyle.fromId(
                prefs.getString(PREF_KEY_DESIGN_STYLE, ExpressiveConfig.DesignStyle.EXPRESSIVE.id));
        String activeSkinId = prefs.getString(PREF_KEY_ACTIVE_SKIN_ID, designStyle.skinId);
        ExpressiveConfig.ShapePreset shapePreset = ExpressiveConfig.ShapePreset.fromId(
                prefs.getString(PREF_KEY_SHAPE_PRESET, designStyle.defaultShape.id));
        ExpressiveConfig.ShapeScope shapeScope = ExpressiveConfig.ShapeScope.fromId(
                prefs.getString(PREF_KEY_SHAPE_SCOPE, ExpressiveConfig.ShapeScope.FULL.id));
        int shapeWaves = clampInt(prefs.getInt(PREF_KEY_SHAPE_WAVES, shapePreset.defaultWaves), 3, 24);
        float shapeAmplitude = clampFloat(
                prefs.getFloat(PREF_KEY_SHAPE_AMPLITUDE, shapePreset.defaultAmplitude), 0f, 25f);
        float cornerDp = clampFloat(
                prefs.getFloat(PREF_KEY_KEY_CORNER_DP, designStyle.defaultCornerDp), 0f, 32f);
        int keyOpacity = clampInt(prefs.getInt(PREF_KEY_KEY_OPACITY, 100), 10, 100);
        int keyboardOpacity = clampInt(prefs.getInt(PREF_KEY_KEYBOARD_OPACITY, 100), 0, 100);
        int windowBlurPx = clampInt(prefs.getInt(PREF_KEY_WINDOW_BLUR_PX,
                designStyle == ExpressiveConfig.DesignStyle.GLASS ? 36 : 0), 0, 120);
        ExpressiveConfig.BorderStyleMode borderMode = ExpressiveConfig.BorderStyleMode.fromId(
                prefs.getString(PREF_KEY_BORDER_STYLE, ExpressiveConfig.BorderStyleMode.AUTO.id));
        ExpressiveConfig.PressAnimPreset pressAnim = ExpressiveConfig.PressAnimPreset.fromId(
                prefs.getString(PREF_KEY_PRESS_ANIM, ExpressiveConfig.PressAnimPreset.JELLY.id));
        int animSpeed = clampInt(prefs.getInt(PREF_KEY_ANIM_SPEED, 100), 25, 200);
        ExpressiveConfig.ColorThemeMode themeMode = ExpressiveConfig.ColorThemeMode.fromId(
                prefs.getString(PREF_KEY_THEME_MODE, ExpressiveConfig.ColorThemeMode.SYSTEM.id));
        boolean materialYou = prefs.getBoolean(PREF_KEY_MATERIAL_YOU, true);
        boolean useCustomColors = prefs.getBoolean(PREF_KEY_USE_CUSTOM_COLORS, false);
        int accent = prefs.getInt(PREF_KEY_COLOR_ACCENT, designStyle.previewAccentColor);
        int bg = prefs.getInt(PREF_KEY_COLOR_BG, designStyle.previewBackgroundColor);
        int key = prefs.getInt(PREF_KEY_COLOR_KEY, designStyle.previewKeyColor);
        int keyText = prefs.getInt(PREF_KEY_COLOR_KEY_TEXT, designStyle.previewTextColor);
        int func = prefs.getInt(PREF_KEY_COLOR_FUNC, 0xFFD9DCE2);
        int funcText = prefs.getInt(PREF_KEY_COLOR_FUNC_TEXT, designStyle.previewTextColor);
        String photoPath = prefs.getString(PREF_KEY_PHOTO_PATH, "");
        ExpressiveConfig.PhotoFit photoFit = ExpressiveConfig.PhotoFit.fromId(
                prefs.getString(PREF_KEY_PHOTO_FIT, ExpressiveConfig.PhotoFit.COVER.id));
        int photoBlur = clampInt(prefs.getInt(PREF_KEY_PHOTO_BLUR, 0), 0, 40);
        int photoDim = clampInt(prefs.getInt(PREF_KEY_PHOTO_DIM, 25), 0, 90);
        String videoPath = prefs.getString(PREF_KEY_VIDEO_PATH, "");
        int videoDim = clampInt(prefs.getInt(PREF_KEY_VIDEO_DIM, 30), 0, 90);
        ExpressiveConfig.FontStyle fontStyle = ExpressiveConfig.FontStyle.fromId(
                prefs.getString(PREF_KEY_FONT_STYLE, designStyle.defaultFont.id));
        int fontWeight = clampInt(prefs.getInt(PREF_KEY_FONT_WEIGHT, designStyle.defaultWeight), 300, 900);
        int fontScale = clampInt(prefs.getInt(PREF_KEY_FONT_SCALE, 100), 70, 145);
        String customFontPath = prefs.getString(PREF_KEY_CUSTOM_FONT_PATH, "");
        boolean hideKeyHints = prefs.getBoolean(PREF_KEY_HIDE_KEY_HINTS, false);
        ExpressiveConfig.KeySoundStyle soundStyle = ExpressiveConfig.KeySoundStyle.fromId(
                prefs.getString(PREF_KEY_SOUND_STYLE, ExpressiveConfig.KeySoundStyle.SYSTEM.id));
        int soundVolume = clampInt(prefs.getInt(PREF_KEY_SOUND_VOLUME, 70), 0, 100);
        String customSoundPath = prefs.getString(PREF_KEY_CUSTOM_SOUND_PATH, "");
        ExpressiveConfig.HapticProfile hapticProfile = ExpressiveConfig.HapticProfile.fromId(
                prefs.getString(PREF_KEY_HAPTIC_PROFILE, ExpressiveConfig.HapticProfile.SYSTEM.id));
        int hapticStrength = clampInt(prefs.getInt(PREF_KEY_HAPTIC_STRENGTH, 75), 0, 100);
        int glassRefraction = clampInt(prefs.getInt(PREF_KEY_GLASS_REFRACTION, 55), 0, 100);
        int glassDispersion = clampInt(prefs.getInt(PREF_KEY_GLASS_DISPERSION, 20), 0, 100);
        int glassFrost = clampInt(prefs.getInt(PREF_KEY_GLASS_FROST, 35), 0, 100);
        int glassGrain = clampInt(prefs.getInt(PREF_KEY_GLASS_GRAIN, 20), 0, 100);
        int glassHighlight = clampInt(prefs.getInt(PREF_KEY_GLASS_HIGHLIGHT, 75), 0, 100);
        int glassRim = clampInt(prefs.getInt(PREF_KEY_GLASS_RIM, 80), 0, 100);
        boolean touchTrail = prefs.getBoolean(PREF_KEY_TOUCH_TRAIL, false);
        boolean particles = prefs.getBoolean(PREF_KEY_PARTICLES, false);
        int particleColor = prefs.getInt(PREF_KEY_PARTICLE_COLOR, accent);
        boolean glOverlay = prefs.getBoolean(PREF_KEY_GL_OVERLAY, false);
        int glFps = clampInt(prefs.getInt(PREF_KEY_GL_FPS, 60), 24, 120);
        boolean shaderWave = prefs.getBoolean(PREF_KEY_SHADER_WAVE, false);
        int shaderWavePower = clampInt(prefs.getInt(PREF_KEY_SHADER_WAVE_POWER, 4), 1, 16);
        boolean tiltParallax = prefs.getBoolean(PREF_KEY_TILT_PARALLAX, false);
        int tiltParallaxPower = clampInt(prefs.getInt(PREF_KEY_TILT_PARALLAX_POWER, 10), 2, 30);
        Map<String, Object> skinOpts = readSkinOptions(prefs, activeSkinId);

        return new ExpressiveConfig.Snapshot(
                enabled, designStyle, activeSkinId, shapePreset, shapeScope, shapeWaves,
                shapeAmplitude, cornerDp, keyOpacity, keyboardOpacity, windowBlurPx, borderMode,
                pressAnim, animSpeed, themeMode, materialYou, accent, bg, key, keyText, func,
                funcText, useCustomColors, photoPath, photoFit, photoBlur, photoDim, videoPath,
                videoDim, fontStyle, fontWeight, fontScale, customFontPath, hideKeyHints,
                soundStyle, soundVolume, customSoundPath, hapticProfile, hapticStrength,
                glassRefraction, glassDispersion, glassFrost, glassGrain, glassHighlight,
                glassRim, touchTrail, particles, particleColor, glOverlay, glFps,
                shaderWave, shaderWavePower, tiltParallax, tiltParallaxPower, skinOpts);
    }

    public static ExpressiveConfig.Snapshot defaultSnapshot() {
        ExpressiveConfig.DesignStyle style = ExpressiveConfig.DesignStyle.EXPRESSIVE;
        return new ExpressiveConfig.Snapshot(
                false, style, style.skinId, style.defaultShape,
                ExpressiveConfig.ShapeScope.FULL, style.defaultShape.defaultWaves,
                style.defaultShape.defaultAmplitude, style.defaultCornerDp, 100, 100, 0,
                ExpressiveConfig.BorderStyleMode.AUTO, ExpressiveConfig.PressAnimPreset.JELLY, 100,
                ExpressiveConfig.ColorThemeMode.SYSTEM, true, style.previewAccentColor,
                style.previewBackgroundColor, style.previewKeyColor, style.previewTextColor,
                0xFFD9DCE2, style.previewTextColor, false, "",
                ExpressiveConfig.PhotoFit.COVER, 0, 25, "", 30, style.defaultFont,
                style.defaultWeight, 100, "", false, ExpressiveConfig.KeySoundStyle.SYSTEM, 70,
                "", ExpressiveConfig.HapticProfile.SYSTEM, 75, 55, 20, 35, 20, 75, 80, false,
                false, style.previewAccentColor, false, 60, false, 4, false, 10,
                Collections.emptyMap());
    }

    public static Map<String, Object> readSkinOptions(SharedPreferences prefs, String skinId) {
        if (prefs == null || skinId == null || skinId.isEmpty()) {
            return Collections.emptyMap();
        }
        String raw = prefs.getString(PREF_KEY_SKIN_OPTIONS_JSON, "");
        if (raw == null || raw.isEmpty()) return Collections.emptyMap();
        try {
            JSONObject root = new JSONObject(raw);
            JSONObject obj = root.optJSONObject(skinId);
            if (obj == null) return Collections.emptyMap();
            Map<String, Object> map = new LinkedHashMap<>();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                map.put(k, obj.get(k));
            }
            return map;
        } catch (Throwable ignored) {
            return Collections.emptyMap();
        }
    }

    public static void setSkinOption(SharedPreferences prefs, String skinId, String optionId,
            Object value) {
        if (prefs == null || skinId == null || skinId.isEmpty() || optionId == null) return;
        try {
            String raw = prefs.getString(PREF_KEY_SKIN_OPTIONS_JSON, "");
            JSONObject root = raw == null || raw.isEmpty() ? new JSONObject() : new JSONObject(raw);
            JSONObject obj = root.optJSONObject(skinId);
            if (obj == null) obj = new JSONObject();
            obj.put(optionId, value);
            root.put(skinId, obj);
            prefs.edit().putString(PREF_KEY_SKIN_OPTIONS_JSON, root.toString()).commit();
        } catch (Throwable ignored) {
        }
    }

    public static Set<String> readEnabledPluginIds(SharedPreferences prefs) {
        if (prefs == null) return Collections.emptySet();
        String raw = prefs.getString(PREF_KEY_ENABLED_PLUGINS_JSON, "");
        if (raw == null || raw.isEmpty()) {
            return Collections.emptySet();
        }
        try {
            JSONArray arr = new JSONArray(raw);
            Set<String> set = new LinkedHashSet<>();
            for (int i = 0; i < arr.length(); i++) {
                String id = arr.optString(i, "");
                if (!id.isEmpty()) set.add(id);
            }
            return set;
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    public static void setPluginEnabled(SharedPreferences prefs, String pluginId, boolean enabled) {
        if (prefs == null || pluginId == null || pluginId.isEmpty()) return;
        Set<String> set = new LinkedHashSet<>(readEnabledPluginIds(prefs));
        if (enabled) set.add(pluginId);
        else set.remove(pluginId);
        JSONArray arr = new JSONArray();
        for (String id : set) arr.put(id);
        prefs.edit().putString(PREF_KEY_ENABLED_PLUGINS_JSON, arr.toString()).commit();
    }

    public static Map<String, Object> readPluginConfig(SharedPreferences prefs, String pluginId) {
        if (prefs == null || pluginId == null || pluginId.isEmpty()) return Collections.emptyMap();
        String raw = prefs.getString(PREF_KEY_PLUGIN_CONFIGS_JSON, "");
        if (raw == null || raw.isEmpty()) return Collections.emptyMap();
        try {
            JSONObject root = new JSONObject(raw);
            JSONObject obj = root.optJSONObject(pluginId);
            if (obj == null) return Collections.emptyMap();
            Map<String, Object> out = new LinkedHashMap<>();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                out.put(k, obj.get(k));
            }
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyMap();
        }
    }

    public static void setPluginConfigValue(SharedPreferences prefs, String pluginId,
            String key, Object value) {
        if (prefs == null || pluginId == null || key == null) return;
        try {
            String raw = prefs.getString(PREF_KEY_PLUGIN_CONFIGS_JSON, "");
            JSONObject root = raw == null || raw.isEmpty() ? new JSONObject() : new JSONObject(raw);
            JSONObject obj = root.optJSONObject(pluginId);
            if (obj == null) obj = new JSONObject();
            obj.put(key, value);
            root.put(pluginId, obj);
            prefs.edit().putString(PREF_KEY_PLUGIN_CONFIGS_JSON, root.toString()).commit();
        } catch (Throwable ignored) {
        }
    }

    public static String readPluginStorageJson(SharedPreferences prefs) {
        if (prefs == null) return "{}";
        String raw = prefs.getString(PREF_KEY_PLUGIN_STORAGE_JSON, "{}");
        return raw == null || raw.isEmpty() ? "{}" : raw;
    }

    public static void writePluginStorageJson(SharedPreferences prefs, String json) {
        if (prefs == null || json == null) return;
        prefs.edit().putString(PREF_KEY_PLUGIN_STORAGE_JSON, json).commit();
    }

    public static File expressiveFilesDir(Context context) {
        File dir = new File(context.getFilesDir(), "expressive_keyboard");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File importBinaryAsset(Context context, String subdir, String fileName,
            byte[] bytes) throws IOException {
        File dir = new File(expressiveFilesDir(context), subdir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create directory: " + dir);
        }
        String safeName = fileName.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safeName.isEmpty()) safeName = "asset.bin";
        File target = new File(dir, safeName);
        try (FileOutputStream fos = new FileOutputStream(target)) {
            fos.write(bytes);
        }
        return target;
    }

    public static byte[] readLimitedStream(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("File exceeds limit (" + maxBytes + " bytes)");
            }
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    public static String exportSettingsJson(SharedPreferences prefs) {
        try {
            JSONObject obj = new JSONObject();
            if (prefs == null) return obj.toString(2);
            for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
                if (entry.getKey() != null && entry.getKey().startsWith("pref_expressive_")) {
                    obj.put(entry.getKey(), entry.getValue());
                }
            }
            return obj.toString(2);
        } catch (Throwable ignored) {
            return "{}";
        }
    }

    public static boolean importSettingsJson(SharedPreferences prefs, String rawJson) {
        if (prefs == null || rawJson == null || rawJson.trim().isEmpty()) return false;
        try {
            JSONObject obj = new JSONObject(rawJson);
            SharedPreferences.Editor editor = prefs.edit();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!k.startsWith("pref_expressive_")) continue;
                Object v = obj.get(k);
                if (v instanceof Boolean) {
                    editor.putBoolean(k, (Boolean) v);
                } else if (v instanceof Number) {
                    if (PREF_KEY_KEY_CORNER_DP.equals(k) || PREF_KEY_SHAPE_AMPLITUDE.equals(k)) {
                        editor.putFloat(k, ((Number) v).floatValue());
                    } else {
                        editor.putInt(k, ((Number) v).intValue());
                    }
                } else if (v instanceof String) {
                    editor.putString(k, (String) v);
                }
            }
            return editor.commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int parseColorHex(String hex, int fallback) {
        if (hex == null) return fallback;
        String trimmed = hex.trim();
        if (!trimmed.startsWith("#")) trimmed = "#" + trimmed;
        try {
            return Color.parseColor(trimmed);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static String formatColorHex(int color) {
        return String.format("#%08X", color);
    }

    public static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float clampFloat(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static List<String> resetAllAssets(Context context, SharedPreferences prefs) {
        List<String> cleared = new ArrayList<>();
        if (prefs != null) {
            prefs.edit()
                    .remove(PREF_KEY_PHOTO_PATH)
                    .remove(PREF_KEY_VIDEO_PATH)
                    .remove(PREF_KEY_CUSTOM_FONT_PATH)
                    .remove(PREF_KEY_CUSTOM_SOUND_PATH)
                    .commit();
        }
        if (context != null) {
            File dir = expressiveFilesDir(context);
            if (dir.exists()) {
                deleteRecursive(dir, cleared);
            }
        }
        return cleared;
    }

    private static void deleteRecursive(File file, List<String> deleted) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child, deleted);
                }
            }
        }
        if (file.delete()) {
            deleted.add(file.getName());
        }
    }
}
