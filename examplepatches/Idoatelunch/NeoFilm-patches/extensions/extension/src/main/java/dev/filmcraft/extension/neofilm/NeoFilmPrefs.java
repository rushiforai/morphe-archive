package dev.filmcraft.extension.neofilm;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Isolated SharedPreferences and lightweight runtime settings store for FilmCraft patches.
 *
 * Kept strictly separate from NeoFilm's own DataStore preferences, photos, and custom recipes
 * in its own {@code filmcraft_neofilm_prefs} file. Every setting reads the user's persisted
 * value if explicitly set, or falls back to the Morphe patch-time default from
 * {@link FilmCraftConfig} so existing user preferences are never overwritten on launch.
 */
@SuppressWarnings("unused")
public final class NeoFilmPrefs {
    public static final String PREFS_NAME = "filmcraft_neofilm_prefs";

    // Runtime state keys (non-settings)
    private static final String KEY_EXPORT_SEQ = "export_sequence_number";
    private static final String KEY_LAST_PRESET = "last_active_preset";
    private static final String KEY_REMEMBERED_ZOOM = "remembered_zoom_ratio";
    private static final String KEY_HAS_REMEMBERED_ZOOM = "has_remembered_zoom_ratio";
    private static final String KEY_REMEMBERED_FLASH = "remembered_flash_enabled";
    private static final String KEY_HAS_REMEMBERED_FLASH = "has_remembered_flash_enabled";

    // Camera feedback setting keys
    private static final String KEY_SHUTTER_VOLUME = "fc_shutter_volume_pct";
    private static final String KEY_SHUTTER_PITCH = "fc_shutter_pitch_pct";
    private static final String KEY_DISABLE_RELOAD_SOUND = "fc_disable_reload_sound";
    private static final String KEY_HAPTIC_STYLE = "fc_haptic_style";

    // Photo export setting keys
    private static final String KEY_EXPORT_TEMPLATE = "fc_export_template";
    private static final String KEY_EXPORT_ALBUM = "fc_export_album";
    private static final String KEY_JPEG_QUALITY = "fc_jpeg_quality";

    // Camera preferences setting keys
    private static final String KEY_REMEMBER_ZOOM = "fc_remember_zoom";
    private static final String KEY_REMEMBER_FLASH = "fc_remember_flash";

    // Analog imperfections setting keys
    private static final String KEY_ANALOG_ENABLED = "fc_analog_enabled";
    private static final String KEY_ANALOG_INTENSITY = "fc_analog_intensity";
    private static final String KEY_ANALOG_COLOR_DRIFT = "fc_analog_color_drift";
    private static final String KEY_ANALOG_ORGANIC_DUST = "fc_analog_organic_dust";
    private static final String KEY_ANALOG_EDGE_PATINA = "fc_analog_edge_patina";
    private static final String KEY_ANALOG_OPTICAL_VIGNETTE = "fc_analog_optical_vignette";
    private static final String KEY_ANALOG_RANDOMIZE = "fc_analog_randomize";

    // Free-only mode setting keys
    private static final String KEY_FREE_ONLY_MASTER = "fc_free_only_master";
    private static final String KEY_FREE_HIDE_POPUPS = "fc_free_hide_popups";
    private static final String KEY_FREE_HIDE_BANNERS = "fc_free_hide_banners";
    private static final String KEY_FREE_HIDE_LOCKED_PRESETS = "fc_free_hide_locked_presets";
    private static final String KEY_FREE_HIDE_RECIPE_CONTROLS = "fc_free_hide_recipe_controls";
    private static final String KEY_FREE_HIDE_DARKROOM_FEATURES = "fc_free_hide_darkroom_features";
    private static final String KEY_FREE_HIDE_UPGRADE_BUTTONS = "fc_free_hide_upgrade_buttons";
    private static final String KEY_FREE_REMOVE_PRO_BADGES = "fc_free_remove_pro_badges";
    private static final String KEY_FREE_COLLAPSE_SPACES = "fc_free_collapse_spaces";

    private static final String KEY_COLOR_LAB_VISIBLE = "fc_color_lab_visible";
    private static final String KEY_COLOR_LAB_ENABLED = "fc_color_lab_enabled";
    private static final String KEY_COLOR_LAB = "fc_color_lab_settings";
    private static final String KEY_COLOR_LAB_RECIPE_PREFIX = "fc_color_lab_recipe_";

    enum AgingProfile {
        SUBTLE("Subtle", 1f), AUTHENTIC("Authentic", 2.4f), EXPIRED("Expired film", 4.5f);
        final String label;
        final float gain;
        AgingProfile(String label, float gain) { this.label = label; this.gain = gain; }
    }

    enum AgingEffect {
        DRIFT("Color drift"), DUST("Organic dust"), PATINA("Edge patina"), VIGNETTE("Optical vignette");
        final String label;
        final String key;
        volatile int level = 100;
        AgingEffect(String label) {
            this.label = label;
            key = "analog_level_" + name();
        }

        void set(Context ctx, int value) {
            level = clamp(value, 0, 100);
            get(ctx).edit().putInt(key, level).apply();
        }

        float strength(float master) { return master * profile.gain * (level / 100f); }
    }

    private static final String PROFILE_KEY = "analog_aging_profile";
    static volatile AgingProfile profile = AgingProfile.AUTHENTIC;

    static void setProfile(Context ctx, AgingProfile value) {
        profile = value;
        get(ctx).edit().putString(PROFILE_KEY, value.name()).apply();
    }

    private static final String REMIND_ONCE = "fc_remind_once";

    static boolean remindOnce() {
        return readBoolean(get(appContext), REMIND_ONCE, false);
    }

    static void setRemindOnce(Context ctx, boolean enabled) {
        SharedPreferences prefs = get(ctx);
        if (prefs != null) {
            prefs.edit().putBoolean(REMIND_ONCE, enabled).apply();
        }
    }

    private static final String[] ALL_SETTING_KEYS = new String[] {
        REMIND_ONCE,
        KEY_COLOR_LAB_VISIBLE,
        KEY_COLOR_LAB_ENABLED,
        KEY_COLOR_LAB,
        KEY_SHUTTER_VOLUME,
        KEY_SHUTTER_PITCH,
        KEY_DISABLE_RELOAD_SOUND,
        KEY_HAPTIC_STYLE,
        KEY_EXPORT_TEMPLATE,
        KEY_EXPORT_ALBUM,
        KEY_JPEG_QUALITY,
        KEY_REMEMBER_ZOOM,
        KEY_REMEMBER_FLASH,
        KEY_ANALOG_ENABLED,
        KEY_ANALOG_INTENSITY,
        KEY_ANALOG_COLOR_DRIFT,
        KEY_ANALOG_ORGANIC_DUST,
        KEY_ANALOG_EDGE_PATINA,
        KEY_ANALOG_OPTICAL_VIGNETTE,
        KEY_ANALOG_RANDOMIZE,
        KEY_FREE_ONLY_MASTER,
        KEY_FREE_HIDE_POPUPS,
        KEY_FREE_HIDE_BANNERS,
        KEY_FREE_HIDE_LOCKED_PRESETS,
        KEY_FREE_HIDE_RECIPE_CONTROLS,
        KEY_FREE_HIDE_DARKROOM_FEATURES,
        KEY_FREE_HIDE_UPGRADE_BUTTONS,
        KEY_FREE_REMOVE_PRO_BADGES,
        KEY_FREE_COLLAPSE_SPACES
    };

    private static volatile Context appContext;
    private static volatile String cachedPresetName;
    private static volatile boolean cacheLoaded;

    // Fast in-memory cache for hot UI/render paths
    private static volatile int cShutterVolume = 75;
    private static volatile int cShutterPitch = 100;
    private static volatile boolean cDisableReloadSound = false;
    private static volatile int cHapticStyle = 0;

    private static volatile String cExportTemplate = "NeoFilm_{date}_{time}_{preset}_{seq}";
    private static volatile String cExportAlbum = "Pictures/NeoFilm";
    private static volatile int cJpegQuality = 95;

    private static volatile boolean cRememberZoom = true;
    private static volatile boolean cRememberFlash = true;

    private static volatile boolean cAnalogEnabled = true;
    private static volatile int cAnalogIntensity = FilmCraftConfig.RECOMMENDED_ANALOG_INTENSITY;
    private static volatile boolean cAnalogColorDrift = true;
    private static volatile boolean cAnalogOrganicDust = true;
    private static volatile boolean cAnalogEdgePatina = true;
    private static volatile boolean cAnalogOpticalVignette = true;
    private static volatile boolean cAnalogRandomize = false;
    private static volatile boolean cColorLabVisible = true;
    private static volatile boolean cColorLabEnabled = true;
    private static volatile ColorLab.Settings cColorLab;

    private static volatile boolean cFreeOnlyMaster = true;
    private static volatile boolean cFreeHidePopups = true;
    private static volatile boolean cFreeHideBanners = true;
    private static volatile boolean cFreeHideLockedPresets = true;
    private static volatile boolean cFreeHideRecipeControls = true;
    private static volatile boolean cFreeHideDarkroomFeatures = true;
    private static volatile boolean cFreeHideUpgradeButtons = true;
    private static volatile boolean cFreeRemoveProBadges = true;
    private static volatile boolean cFreeCollapseSpaces = true;

    private NeoFilmPrefs() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        reloadCache(appContext);
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static SharedPreferences get(Context context) {
        Context target = context != null ? context.getApplicationContext() : appContext;
        if (target == null && context != null) {
            target = context;
        }
        if (target == null) {
            return null;
        }
        if (appContext == null) {
            appContext = target;
        }
        return target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void ensureLoaded() {
        if (!cacheLoaded) {
            reloadCache(appContext);
        }
    }

    public static synchronized void reloadCache(Context context) {
        SharedPreferences prefs = get(context);

        cShutterVolume = clamp(readInt(prefs, KEY_SHUTTER_VOLUME, FilmCraftConfig.defaultShutterVolumePercent()), 0, 100);
        cShutterPitch = clamp(readInt(prefs, KEY_SHUTTER_PITCH, FilmCraftConfig.defaultShutterPitchPercent()), 50, 150);
        cDisableReloadSound = readBoolean(prefs, KEY_DISABLE_RELOAD_SOUND, FilmCraftConfig.defaultDisableReloadSound());
        cHapticStyle = clamp(readInt(prefs, KEY_HAPTIC_STYLE, FilmCraftConfig.defaultHapticStyle()), 0, 3);

        String tpl = readString(prefs, KEY_EXPORT_TEMPLATE, FilmCraftConfig.defaultExportTemplate());
        cExportTemplate = (tpl == null || tpl.trim().isEmpty()) ? FilmCraftConfig.defaultExportTemplate() : tpl.trim();
        cExportAlbum = sanitizeAlbum(readString(prefs, KEY_EXPORT_ALBUM, FilmCraftConfig.defaultExportAlbum()));
        cJpegQuality = clamp(readInt(prefs, KEY_JPEG_QUALITY, FilmCraftConfig.defaultJpegQuality()), 70, 100);

        cRememberZoom = readBoolean(prefs, KEY_REMEMBER_ZOOM, FilmCraftConfig.defaultRememberZoom());
        cRememberFlash = readBoolean(prefs, KEY_REMEMBER_FLASH, FilmCraftConfig.defaultRememberFlash());

        cAnalogEnabled = readBoolean(prefs, KEY_ANALOG_ENABLED, FilmCraftConfig.defaultAnalogEnabled());
        if (prefs != null) {
            boolean legacy = prefs.contains(KEY_ANALOG_COLOR_DRIFT) ||
                prefs.contains(KEY_ANALOG_EDGE_PATINA) ||
                prefs.contains(KEY_ANALOG_ENABLED) ||
                prefs.contains(KEY_ANALOG_INTENSITY) ||
                prefs.contains(KEY_ANALOG_OPTICAL_VIGNETTE) ||
                prefs.contains(KEY_ANALOG_ORGANIC_DUST) ||
                prefs.contains(KEY_ANALOG_RANDOMIZE);
            String saved = readString(prefs, PROFILE_KEY, null);
            if (saved == null) {
                profile = legacy ? AgingProfile.SUBTLE : AgingProfile.AUTHENTIC;
                prefs.edit().putString(PROFILE_KEY, profile.name()).apply();
            } else {
                try { profile = AgingProfile.valueOf(saved); }
                catch (IllegalArgumentException invalid) { profile = AgingProfile.AUTHENTIC; }
            }
            for (AgingEffect effect : AgingEffect.values()) {
                effect.level = clamp(readInt(prefs, effect.key, 100), 0, 100);
            }
        }
        cAnalogIntensity = clamp(readInt(prefs, KEY_ANALOG_INTENSITY, FilmCraftConfig.defaultAnalogIntensity()), 0, 100);
        cAnalogColorDrift = readBoolean(prefs, KEY_ANALOG_COLOR_DRIFT, FilmCraftConfig.defaultAnalogColorDrift());
        cAnalogOrganicDust = readBoolean(prefs, KEY_ANALOG_ORGANIC_DUST, FilmCraftConfig.defaultAnalogOrganicDust());
        cAnalogEdgePatina = readBoolean(prefs, KEY_ANALOG_EDGE_PATINA, FilmCraftConfig.defaultAnalogEdgePatina());
        cAnalogOpticalVignette = readBoolean(prefs, KEY_ANALOG_OPTICAL_VIGNETTE, FilmCraftConfig.defaultAnalogOpticalVignette());
        cAnalogRandomize = readBoolean(prefs, KEY_ANALOG_RANDOMIZE, FilmCraftConfig.defaultAnalogRandomize());

        cColorLabVisible = readBoolean(prefs, KEY_COLOR_LAB_VISIBLE, true);
        cColorLabEnabled = readBoolean(prefs, KEY_COLOR_LAB_ENABLED, true);
        ColorLab.Settings savedColorLab = ColorLab.Settings.decode(readString(prefs, KEY_COLOR_LAB, null));
        cColorLab = savedColorLab != null ? savedColorLab : new ColorLab.Settings(
            ColorLab.Look.valueOf(FilmCraftConfig.defaultColorLabLook()), FilmCraftConfig.defaultColorLabStrength(), 0, 0);

        cFreeOnlyMaster = readBoolean(prefs, KEY_FREE_ONLY_MASTER, FilmCraftConfig.defaultFreeOnlyMasterEnabled());
        cFreeHidePopups = readBoolean(prefs, KEY_FREE_HIDE_POPUPS, FilmCraftConfig.defaultHideProPopups());
        cFreeHideBanners = readBoolean(prefs, KEY_FREE_HIDE_BANNERS, FilmCraftConfig.defaultHideUpgradeBanners());
        cFreeHideLockedPresets = readBoolean(prefs, KEY_FREE_HIDE_LOCKED_PRESETS, FilmCraftConfig.defaultHideLockedPresets());
        cFreeHideRecipeControls = readBoolean(prefs, KEY_FREE_HIDE_RECIPE_CONTROLS, FilmCraftConfig.defaultHideUnavailableRecipeControls());
        cFreeHideDarkroomFeatures = readBoolean(prefs, KEY_FREE_HIDE_DARKROOM_FEATURES, FilmCraftConfig.defaultHideUnavailableDarkroomFeatures());
        cFreeHideUpgradeButtons = readBoolean(prefs, KEY_FREE_HIDE_UPGRADE_BUTTONS, FilmCraftConfig.defaultHideUpgradeButtons());
        cFreeRemoveProBadges = readBoolean(prefs, KEY_FREE_REMOVE_PRO_BADGES, FilmCraftConfig.defaultRemovePremiumBadges());
        cFreeCollapseSpaces = readBoolean(prefs, KEY_FREE_COLLAPSE_SPACES, FilmCraftConfig.defaultCollapseEmptySpaces());

        if (prefs != null) {
            cacheLoaded = true;
        }
    }

    private static int readInt(SharedPreferences prefs, String key, int defValue) {
        if (prefs != null && prefs.contains(key)) {
            return prefs.getInt(key, defValue);
        }
        return defValue;
    }

    private static boolean readBoolean(SharedPreferences prefs, String key, boolean defValue) {
        if (prefs != null && prefs.contains(key)) {
            return prefs.getBoolean(key, defValue);
        }
        return defValue;
    }

    private static String readString(SharedPreferences prefs, String key, String defValue) {
        if (prefs != null && prefs.contains(key)) {
            return prefs.getString(key, defValue);
        }
        return defValue;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static boolean isValidExportAlbum(String candidate) {
        if (candidate == null) {
            return false;
        }
        String trimmed = candidate.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        if (trimmed.length() < 9 || trimmed.length() > 64) {
            return false;
        }
        if (trimmed.contains("..") || trimmed.contains("\\") || trimmed.contains("//")) {
            return false;
        }
        return trimmed.startsWith("Pictures/") || trimmed.startsWith("DCIM/");
    }

    public static String sanitizeAlbum(String candidate) {
        if (isValidExportAlbum(candidate)) {
            String trimmed = candidate.trim();
            while (trimmed.endsWith("/")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
            }
            return trimmed;
        }
        String defAlbum = FilmCraftConfig.defaultExportAlbum();
        return isValidExportAlbum(defAlbum) ? defAlbum : "Pictures/NeoFilm";
    }

    // -------------------------------------------------------------------------
    // Camera feedback runtime settings
    // -------------------------------------------------------------------------

    public static int getShutterVolumePercent() {
        ensureLoaded();
        return cShutterVolume;
    }

    public static void setShutterVolumePercent(Context context, int percent) {
        int clamped = clamp(percent, 0, 100);
        cShutterVolume = clamped;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putInt(KEY_SHUTTER_VOLUME, clamped).apply();
        }
    }

    public static int getShutterPitchPercent() {
        ensureLoaded();
        return cShutterPitch;
    }

    public static void setShutterPitchPercent(Context context, int percent) {
        int clamped = clamp(percent, 50, 150);
        cShutterPitch = clamped;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putInt(KEY_SHUTTER_PITCH, clamped).apply();
        }
    }

    public static boolean isDisableReloadSound() {
        ensureLoaded();
        return cDisableReloadSound;
    }

    public static void setDisableReloadSound(Context context, boolean disabled) {
        cDisableReloadSound = disabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_DISABLE_RELOAD_SOUND, disabled).apply();
        }
    }

    public static int getHapticStyle() {
        ensureLoaded();
        return cHapticStyle;
    }

    public static void setHapticStyle(Context context, int style) {
        int clamped = clamp(style, 0, 3);
        cHapticStyle = clamped;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putInt(KEY_HAPTIC_STYLE, clamped).apply();
        }
    }

    // -------------------------------------------------------------------------
    // Photo export runtime settings
    // -------------------------------------------------------------------------

    public static String getExportTemplate() {
        ensureLoaded();
        return cExportTemplate;
    }

    public static void setExportTemplate(Context context, String template) {
        if (template == null) {
            return;
        }
        String trimmed = template.trim();
        if (trimmed.isEmpty() || trimmed.contains("/") || trimmed.contains("\\")) {
            return;
        }
        cExportTemplate = trimmed;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putString(KEY_EXPORT_TEMPLATE, trimmed).apply();
        }
    }

    public static String getExportAlbum() {
        ensureLoaded();
        return cExportAlbum;
    }

    public static boolean setExportAlbum(Context context, String album) {
        if (!isValidExportAlbum(album)) {
            return false;
        }
        String clean = sanitizeAlbum(album);
        cExportAlbum = clean;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putString(KEY_EXPORT_ALBUM, clean).apply();
        }
        return true;
    }

    public static int getJpegQuality() {
        ensureLoaded();
        return cJpegQuality;
    }

    public static void setJpegQuality(Context context, int quality) {
        int clamped = clamp(quality, 70, 100);
        cJpegQuality = clamped;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putInt(KEY_JPEG_QUALITY, clamped).apply();
        }
    }

    // -------------------------------------------------------------------------
    // Camera preferences runtime settings
    // -------------------------------------------------------------------------

    public static boolean isRememberZoomEnabled() {
        ensureLoaded();
        return cRememberZoom;
    }

    public static void setRememberZoomEnabled(Context context, boolean enabled) {
        cRememberZoom = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit().putBoolean(KEY_REMEMBER_ZOOM, enabled);
            if (!enabled) {
                editor.remove(KEY_REMEMBERED_ZOOM).remove(KEY_HAS_REMEMBERED_ZOOM);
            }
            editor.apply();
        }
    }

    public static boolean isRememberFlashEnabled() {
        ensureLoaded();
        return cRememberFlash;
    }

    public static void setRememberFlashEnabled(Context context, boolean enabled) {
        cRememberFlash = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit().putBoolean(KEY_REMEMBER_FLASH, enabled);
            if (!enabled) {
                editor.remove(KEY_REMEMBERED_FLASH).remove(KEY_HAS_REMEMBERED_FLASH);
            }
            editor.apply();
        }
    }

    // -------------------------------------------------------------------------
    // Analog imperfections runtime settings
    // -------------------------------------------------------------------------

    public static boolean isAnalogEnabled() {
        ensureLoaded();
        return cAnalogEnabled;
    }

    public static void setAnalogEnabled(Context context, boolean enabled) {
        cAnalogEnabled = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANALOG_ENABLED, enabled).apply();
        }
    }

    public static int getAnalogIntensity() {
        ensureLoaded();
        return cAnalogIntensity;
    }

    public static void setAnalogIntensity(Context context, int intensity) {
        int clamped = clamp(intensity, 0, 100);
        cAnalogIntensity = clamped;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putInt(KEY_ANALOG_INTENSITY, clamped).apply();
        }
    }

    public static boolean isAnalogColorDriftEnabled() {
        ensureLoaded();
        return cAnalogColorDrift;
    }

    public static void setAnalogColorDriftEnabled(Context context, boolean enabled) {
        cAnalogColorDrift = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANALOG_COLOR_DRIFT, enabled).apply();
        }
    }

    public static boolean isAnalogOrganicDustEnabled() {
        ensureLoaded();
        return cAnalogOrganicDust;
    }

    public static void setAnalogOrganicDustEnabled(Context context, boolean enabled) {
        cAnalogOrganicDust = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANALOG_ORGANIC_DUST, enabled).apply();
        }
    }

    public static boolean isAnalogEdgePatinaEnabled() {
        ensureLoaded();
        return cAnalogEdgePatina;
    }

    public static void setAnalogEdgePatinaEnabled(Context context, boolean enabled) {
        cAnalogEdgePatina = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANALOG_EDGE_PATINA, enabled).apply();
        }
    }

    public static boolean isAnalogOpticalVignetteEnabled() {
        ensureLoaded();
        return cAnalogOpticalVignette;
    }

    public static void setAnalogOpticalVignetteEnabled(Context context, boolean enabled) {
        cAnalogOpticalVignette = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANALOG_OPTICAL_VIGNETTE, enabled).apply();
        }
    }

    public static boolean isAnalogRandomizeEveryRender() {
        ensureLoaded();
        return cAnalogRandomize;
    }

    public static void setAnalogRandomizeEveryRender(Context context, boolean enabled) {
        cAnalogRandomize = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ANALOG_RANDOMIZE, enabled).apply();
        }
    }

    // -------------------------------------------------------------------------
    // Color Lab runtime settings and saved recipes
    // -------------------------------------------------------------------------

    static boolean showColorLabStocks() {
        return isColorLabEnabled() && cColorLabVisible;
    }

    static boolean isColorLabVisible() {
        ensureLoaded();
        return cColorLabVisible;
    }

    static synchronized void setColorLabVisible(Context context, boolean visible) {
        SharedPreferences prefs = get(context);
        if (prefs != null) prefs.edit().putBoolean(KEY_COLOR_LAB_VISIBLE, visible).apply();
        cColorLabVisible = visible;
    }

    static boolean isColorLabEnabled() {
        ensureLoaded();
        return cColorLabEnabled;
    }

    static synchronized void setColorLabEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = get(context);
        if (prefs != null) prefs.edit().putBoolean(KEY_COLOR_LAB_ENABLED, enabled).apply();
        cColorLabEnabled = enabled;
    }

    static synchronized void resetColorLab(Context context) {
        SharedPreferences prefs = get(context);
        if (prefs != null) prefs.edit().remove(KEY_COLOR_LAB).remove(KEY_COLOR_LAB_ENABLED).remove(KEY_COLOR_LAB_VISIBLE).apply();
        reloadCache(context);
    }

    public static synchronized void onNativeFilmSelected(String filmId) {
        if (filmId == null || filmId.isEmpty()) return;
        ColorLab.Settings current = getColorLab();
        ColorLab.Look selected = ColorLab.Look.fromStock(filmId);
        if (current.look != selected) {
            setColorLab(appContext, new ColorLab.Settings(
                selected, current.strength, current.warmth, current.fade));
        }
    }

    static ColorLab.Settings getColorLab() {
        ensureLoaded();
        return cColorLab;
    }

    static synchronized void updateColorLab(Context context,
            java.util.function.UnaryOperator<ColorLab.Settings> edit) {
        setColorLab(context, edit.apply(getColorLab()));
    }

    static synchronized void setColorLab(Context context, ColorLab.Settings settings) {
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putString(KEY_COLOR_LAB, settings.encode()).apply();
        }
        cColorLab = settings;
    }

    static ColorLab.Settings getColorLabRecipe(Context context, int slot) {
        return ColorLab.Settings.decode(readString(get(context), KEY_COLOR_LAB_RECIPE_PREFIX + slot, null));
    }

    static void saveColorLabRecipe(Context context, int slot, ColorLab.Settings settings) {
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putString(KEY_COLOR_LAB_RECIPE_PREFIX + slot, settings.encode()).apply();
        }
    }

    // -------------------------------------------------------------------------
    // Free-only mode runtime settings
    // -------------------------------------------------------------------------

    public static boolean isFreeOnlyMasterEnabled() {
        ensureLoaded();
        return cFreeOnlyMaster;
    }

    public static void setFreeOnlyMasterEnabled(Context context, boolean enabled) {
        cFreeOnlyMaster = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_ONLY_MASTER, enabled).apply();
        }
    }

    public static boolean isHideProPopups() {
        ensureLoaded();
        return cFreeHidePopups;
    }

    public static void setHideProPopups(Context context, boolean enabled) {
        cFreeHidePopups = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_HIDE_POPUPS, enabled).apply();
        }
    }

    public static boolean isHideUpgradeBanners() {
        ensureLoaded();
        return cFreeHideBanners;
    }

    public static void setHideUpgradeBanners(Context context, boolean enabled) {
        cFreeHideBanners = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_HIDE_BANNERS, enabled).apply();
        }
    }

    public static boolean isHideLockedPresets() {
        ensureLoaded();
        return cFreeHideLockedPresets;
    }

    public static void setHideLockedPresets(Context context, boolean enabled) {
        cFreeHideLockedPresets = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_HIDE_LOCKED_PRESETS, enabled).apply();
        }
    }

    public static boolean isHideUnavailableRecipeControls() {
        ensureLoaded();
        return cFreeHideRecipeControls;
    }

    public static void setHideUnavailableRecipeControls(Context context, boolean enabled) {
        cFreeHideRecipeControls = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_HIDE_RECIPE_CONTROLS, enabled).apply();
        }
    }

    public static boolean isHideUnavailableDarkroomFeatures() {
        ensureLoaded();
        return cFreeHideDarkroomFeatures;
    }

    public static void setHideUnavailableDarkroomFeatures(Context context, boolean enabled) {
        cFreeHideDarkroomFeatures = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_HIDE_DARKROOM_FEATURES, enabled).apply();
        }
    }

    public static boolean isHideUpgradeButtons() {
        ensureLoaded();
        return cFreeHideUpgradeButtons;
    }

    public static void setHideUpgradeButtons(Context context, boolean enabled) {
        cFreeHideUpgradeButtons = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_HIDE_UPGRADE_BUTTONS, enabled).apply();
        }
    }

    public static boolean isRemovePremiumBadges() {
        ensureLoaded();
        return cFreeRemoveProBadges;
    }

    public static void setRemovePremiumBadges(Context context, boolean enabled) {
        cFreeRemoveProBadges = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_REMOVE_PRO_BADGES, enabled).apply();
        }
    }

    public static boolean isCollapseEmptySpaces() {
        ensureLoaded();
        return cFreeCollapseSpaces;
    }

    public static void setCollapseEmptySpaces(Context context, boolean enabled) {
        cFreeCollapseSpaces = enabled;
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FREE_COLLAPSE_SPACES, enabled).apply();
        }
    }

    /**
     * Resets ONLY FilmCraft patch settings back to Morphe patch-time defaults.
     * Never erases NeoFilm photos, custom recipes, NeoFilm DataStore settings,
     * or the monotonic photo export sequence counter.
     */
    public static synchronized void resetFilmCraftSettings(Context context) {
        SharedPreferences prefs = get(context);
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(PROFILE_KEY, AgingProfile.AUTHENTIC.name());
            for (AgingEffect effect : AgingEffect.values()) editor.remove(effect.key);
            for (String key : ALL_SETTING_KEYS) {
                editor.remove(key);
            }
            editor.putInt(KEY_ANALOG_INTENSITY, FilmCraftConfig.RECOMMENDED_ANALOG_INTENSITY);
            editor.apply();
        }
        cacheLoaded = false;
        reloadCache(context);
    }

    // -------------------------------------------------------------------------
    // Export sequence, active preset & remembered camera state
    // -------------------------------------------------------------------------

    public static int peekNextExportSequence(Context context) {
        SharedPreferences prefs = get(context);
        if (prefs == null) {
            return 1;
        }
        int next = prefs.getInt(KEY_EXPORT_SEQ, 0) + 1;
        return next > 999999 ? 1 : next;
    }

    public static synchronized int nextExportSequence(Context context) {
        SharedPreferences prefs = get(context);
        if (prefs == null) {
            return 1;
        }
        int next = prefs.getInt(KEY_EXPORT_SEQ, 0) + 1;
        if (next > 999999) {
            next = 1;
        }
        prefs.edit().putInt(KEY_EXPORT_SEQ, next).apply();
        return next;
    }

    public static void recordActivePreset(String presetNameOrId) {
        if (presetNameOrId == null) {
            return;
        }
        String trimmed = presetNameOrId.trim();
        if (trimmed.isEmpty() || "NONE".equalsIgnoreCase(trimmed)) {
            return;
        }
        cachedPresetName = trimmed;
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit().putString(KEY_LAST_PRESET, trimmed).apply();
        }
    }

    public static String getActivePreset(Context context) {
        String inMemory = cachedPresetName;
        if (inMemory != null && !inMemory.isEmpty()) {
            return inMemory;
        }
        SharedPreferences prefs = get(context);
        if (prefs == null) {
            return "";
        }
        String persisted = prefs.getString(KEY_LAST_PRESET, "");
        return persisted != null ? persisted : "";
    }

    public static void saveZoomRatio(float ratio) {
        if (Float.isNaN(ratio) || Float.isInfinite(ratio) || ratio < 0.2f || ratio > 30.0f) {
            return;
        }
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit()
                .putFloat(KEY_REMEMBERED_ZOOM, ratio)
                .putBoolean(KEY_HAS_REMEMBERED_ZOOM, true)
                .apply();
        }
    }

    public static float loadZoomRatio(float fallback) {
        SharedPreferences prefs = get(null);
        if (prefs == null || !prefs.getBoolean(KEY_HAS_REMEMBERED_ZOOM, false)) {
            return fallback;
        }
        float saved = prefs.getFloat(KEY_REMEMBERED_ZOOM, fallback);
        if (Float.isNaN(saved) || Float.isInfinite(saved) || saved < 0.2f || saved > 30.0f) {
            return fallback;
        }
        return saved;
    }

    public static void saveFlashEnabled(boolean enabled) {
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit()
                .putBoolean(KEY_REMEMBERED_FLASH, enabled)
                .putBoolean(KEY_HAS_REMEMBERED_FLASH, true)
                .apply();
        }
    }

    public static boolean loadFlashEnabled(boolean fallback) {
        SharedPreferences prefs = get(null);
        if (prefs == null || !prefs.getBoolean(KEY_HAS_REMEMBERED_FLASH, false)) {
            return fallback;
        }
        return prefs.getBoolean(KEY_REMEMBERED_FLASH, fallback);
    }

    public static void clearRememberedCameraState() {
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit()
                .remove(KEY_REMEMBERED_ZOOM)
                .remove(KEY_HAS_REMEMBERED_ZOOM)
                .remove(KEY_REMEMBERED_FLASH)
                .remove(KEY_HAS_REMEMBERED_FLASH)
                .apply();
        }
    }
}
