package dev.jason.gboardpatches.extension.keyboard;

import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.util.Log;
import java.lang.reflect.*;
import java.util.*;
import java.util.regex.Pattern;
import dev.jason.gboardpatches.extension.core.GboardReflect;

public final class GboardRamblerKeyboardPrefs {
    private static final String TAG = "GboardPatches";
    public static final String PREF_FILE = "rambler_enhancements_prefs", WAVEFORM_PREF_FILE = "rambler_waveform_prefs";
    public static final String PREF_KEY_AMOLED_DARK_KEYBOARD = "pref_rambler_amoled_dark_keyboard", PREF_KEY_CLIPBOARD_DRAG_REORDER = "pref_rambler_clipboard_drag_reorder";
    public static final String PREF_KEY_LIVE_THEMES_ENABLED = "pref_rambler_live_themes_enabled";
    public static final String PREF_KEY_LIVE_THEME_PRESET = "pref_rambler_live_theme_preset";
    public static final String PREF_KEY_LIVE_THEME_SCENE = "pref_rambler_live_theme_scene";
    public static final String PREF_KEY_LIVE_THEME_SURFACE = "pref_rambler_live_theme_surface";
    public static final String PREF_KEY_LIVE_THEME_KEY_OPACITY = "pref_rambler_live_theme_key_opacity";
    public static final String PREF_KEY_LIVE_THEME_TAP_EFFECT = "pref_rambler_live_theme_tap_effect";
    public static final String PREF_KEY_LIVE_THEME_SWIPE_TRAIL = "pref_rambler_live_theme_swipe_trail";
    public static final String PREF_KEY_LIVE_THEME_BUDDY = "pref_rambler_live_theme_buddy";
    public static final String PREF_KEY_LIVE_THEME_ACCENT = "pref_rambler_live_theme_accent";
    public static final String PREF_KEY_LIVE_THEME_SOUND_PACK = "pref_rambler_live_theme_sound_pack";
    public static final String PREF_KEY_LIVE_THEME_SOUND_VOLUME = "pref_rambler_live_theme_sound_volume";
    public static final String PREF_KEY_LIVE_THEME_HAPTIC_PROFILE = "pref_rambler_live_theme_haptic_profile";
    public static final String PREF_KEY_LIVE_THEME_HAPTIC_STRENGTH = "pref_rambler_live_theme_haptic_strength";
    public static final String PREF_KEY_LIVE_THEME_PERF_MODE = "pref_rambler_live_theme_perf_mode";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ENABLED = "pref_rambler_row_swipe_undo_enabled", PREF_KEY_ROW_SWIPE_UNDO_MODE = "pref_rambler_row_swipe_undo_mode";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ROWS = "pref_rambler_row_swipe_undo_rows", PREF_KEY_SPACEBAR_SWIPE_LANGUAGE = "pref_rambler_spacebar_swipe_language";
    public static final String PREF_KEY_AKKHOR_ZWNJ_KEY_ENABLED = "pref_rambler_akkhor_zwnj_key_enabled";
    public static final String PREF_KEY_AVRO_LIVE_PREVIEW = "pref_rambler_avro_live_preview";
    public static final String PREF_KEY_AVRO_SMART_SUGGESTIONS = "pref_rambler_avro_smart_suggestions";
    public static final String PREF_KEY_AVRO_ENGLISH_CHIP = "pref_rambler_avro_english_chip";
    public static final String PREF_KEY_AVRO_BENGALI_DIGITS = "pref_rambler_avro_bengali_digits";
    public static final String PREF_KEY_AVRO_AUTO_DARI = "pref_rambler_avro_auto_dari";
    public static final String PREF_KEY_AVRO_LEARNED_PICKS = "pref_rambler_avro_learned_picks";
    public static final String PREF_KEY_FIXED_AUTO_VOWEL = "pref_rambler_fixed_auto_vowel";
    public static final String PREF_KEY_FIXED_OLD_KAR_ORDER = "pref_rambler_fixed_old_kar_order";
    public static final String PREF_KEY_FIXED_OLD_REPH = "pref_rambler_fixed_old_reph";
    public static final String PREF_KEY_FIXED_AUTO_CHANDRA = "pref_rambler_fixed_auto_chandra";
    public static final String PREF_KEY_FIXED_TRADITIONAL_KAR = "pref_rambler_fixed_traditional_kar";
    public static final String PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION = "pref_rambler_spacebar_swipe_language_direction";
    public static final String PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_STYLE = "pref_rambler_spacebar_swipe_language_style";
    public static final String PREF_KEY_BLUETOOTH_AUDIO_MODE = "pref_rambler_bluetooth_audio_mode", PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC = "pref_rambler_bluetooth_sco_keep_warm_sec";
    public static final String PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK = "pref_rambler_custom_instruction_fallback_ce";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_ENABLED = "pref_rambler_per_app_autocorrect_enabled", PREF_KEY_PER_APP_AUTOCORRECT_MODE = "pref_rambler_per_app_autocorrect_mode";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES = "pref_rambler_per_app_autocorrect_packages", PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED = "pref_rambler_per_app_autocorrect_intents_enabled";
    public static final String PREF_KEY_UNLIMITED_UNDO_ENABLED = "pref_rambler_unlimited_undo_enabled", PREF_KEY_PROACTIVE_UNDO_ENABLED = "pref_rambler_proactive_undo_enabled";
    public static final String PREF_KEY_FREQUENT_EMOJIS_ENABLED = "pref_rambler_frequent_emojis_enabled", PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED = "pref_rambler_emoji_kitchen_browse_enabled";
    public static final String PREF_KEY_UNLIMITED_TRANSLATE_ENABLED = "pref_rambler_unlimited_translate_enabled", PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED = "pref_rambler_spell_checker_chips_enabled";
    public static final String PREF_KEY_GOOGLE_SANS_FLEX_ENABLED = "pref_rambler_google_sans_flex_enabled", PREF_KEY_HIDE_LAUNCHER_ICON = "pref_rambler_hide_launcher_icon";
    public static final String PREF_KEY_AT_MENTIONS_ENABLED = "pref_rambler_at_mentions_enabled", PREF_KEY_HASHTAGS_ENABLED = "pref_rambler_hashtags_enabled";
    public static final String PREF_KEY_STRIP_MACROS_ENABLED = "pref_rambler_strip_macros_enabled", PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED = "pref_rambler_floating_voice_toolbar_enabled";
    public static final String PREF_KEY_FLOATING_TOOLBAR_ORIENTATION = "pref_rambler_floating_toolbar_orientation", PREF_KEY_FLOATING_TOOLBAR_SHRUNK = "pref_rambler_floating_toolbar_shrunk";
    public static final String PREF_KEY_WAVEFORM_LISTENING_STYLE = "listening_style", PREF_PREFIX_HIDDEN_FLAG = "pref_rambler_hidden_flag_";
    public static final String ACTION_OPEN_RAMBLER_SETTINGS = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS", EXTRA_RAMBLER_SECTION = "section", EXTRA_OPEN_MANAGER = "open_manager";
    public static final String RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS = "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity";
    public static final String FLAG_QUICK_PASTE_DIRECT_CHIP = "enable_system_clipboard_direct_paste_for_quick_paste", FLAG_NATIVE_EMAIL_COMPLETION = "enable_email_provider_completion";
    public static final String LAUNCHER_ACTIVITY_CLASS = "com.google.android.libraries.inputmethod.launcher.LauncherActivity";

    public static final boolean DEFAULT_AMOLED_DARK_KEYBOARD = false, DEFAULT_CLIPBOARD_DRAG_REORDER = true, DEFAULT_ROW_SWIPE_UNDO_ENABLED = false, DEFAULT_SPACEBAR_SWIPE_LANGUAGE = false;
    public static final boolean DEFAULT_AKKHOR_ZWNJ_KEY_ENABLED = false;
    public static final boolean DEFAULT_AVRO_LIVE_PREVIEW = true, DEFAULT_AVRO_SMART_SUGGESTIONS = true, DEFAULT_AVRO_ENGLISH_CHIP = true;
    public static final boolean DEFAULT_AVRO_BENGALI_DIGITS = true, DEFAULT_AVRO_AUTO_DARI = true;
    public static final boolean DEFAULT_FIXED_AUTO_VOWEL = true, DEFAULT_FIXED_OLD_KAR_ORDER = false, DEFAULT_FIXED_OLD_REPH = true;
    public static final boolean DEFAULT_FIXED_AUTO_CHANDRA = true, DEFAULT_FIXED_TRADITIONAL_KAR = false;
    public static final String ROW_SWIPE_MODE_UNDO_REDO = "undo_redo", ROW_SWIPE_MODE_DELETE_WORD = "delete_word", DEFAULT_ROW_SWIPE_UNDO_MODE = ROW_SWIPE_MODE_UNDO_REDO;
    public static final String ROW_SWIPE_ROWS_BOTH = "both", ROW_SWIPE_ROWS_SECOND_ONLY = "row2", ROW_SWIPE_ROWS_THIRD_ONLY = "row3", DEFAULT_ROW_SWIPE_UNDO_ROWS = ROW_SWIPE_ROWS_BOTH;
    public static final String SPACEBAR_SWIPE_DIR_RIGHT_NEXT = "right_next", SPACEBAR_SWIPE_DIR_LEFT_NEXT = "left_next", DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION = SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
    public static final String SPACEBAR_SWIPE_STYLE_QUICK = "quick", SPACEBAR_SWIPE_STYLE_RIDMIK = "ridmik", DEFAULT_SPACEBAR_SWIPE_LANGUAGE_STYLE = SPACEBAR_SWIPE_STYLE_QUICK;
    public static final String BLUETOOTH_AUDIO_MODE_PHONE_MIC = "phone_mic", BLUETOOTH_AUDIO_MODE_EARBUDS_FAST = "earbuds_fast", BLUETOOTH_AUDIO_MODE_STOCK = "stock", DEFAULT_BLUETOOTH_AUDIO_MODE = BLUETOOTH_AUDIO_MODE_PHONE_MIC;
    public static final int DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC = 30;
    public static final boolean DEFAULT_PER_APP_AUTOCORRECT_ENABLED = false, DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED = false;
    public static final String AUTOCORRECT_MODE_DISABLE_SELECTED = "disable_selected", AUTOCORRECT_MODE_ALLOW_ONLY = "allow_only", AUTOCORRECT_MODE_FORCE_OFF = "force_off", DEFAULT_PER_APP_AUTOCORRECT_MODE = AUTOCORRECT_MODE_DISABLE_SELECTED;
    public static final boolean DEFAULT_UNLIMITED_UNDO_ENABLED = true, DEFAULT_PROACTIVE_UNDO_ENABLED = false, DEFAULT_FREQUENT_EMOJIS_ENABLED = false, DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED = true;
    public static final boolean DEFAULT_UNLIMITED_TRANSLATE_ENABLED = true, DEFAULT_SPELL_CHECKER_CHIPS_ENABLED = true, DEFAULT_GOOGLE_SANS_FLEX_ENABLED = false, DEFAULT_HIDE_LAUNCHER_ICON = false;
    public static final boolean DEFAULT_AT_MENTIONS_ENABLED = true, DEFAULT_HASHTAGS_ENABLED = true, DEFAULT_STRIP_MACROS_ENABLED = true, DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED = true, DEFAULT_FLOATING_TOOLBAR_SHRUNK = false;
    public static final String FLOATING_ORIENTATION_VERTICAL = "vertical", FLOATING_ORIENTATION_HORIZONTAL = "horizontal", DEFAULT_FLOATING_TOOLBAR_ORIENTATION = FLOATING_ORIENTATION_VERTICAL;
    public static final String WAVEFORM_LISTENING_HEX_DOT_SCOPE = "hex_dot_scope", WAVEFORM_LISTENING_HEX_ANDROID_WAVE = "hex_android_wave", WAVEFORM_LISTENING_LIQUID_RIBBON = "liquid_ribbon", WAVEFORM_LISTENING_SPECTRUM_BARS = "spectrum_bars";
    public static final String WAVEFORM_LISTENING_AURORA_WAVE = "aurora_wave", WAVEFORM_LISTENING_VOICE_FILAMENT = "voice_filament", WAVEFORM_LISTENING_PARTICLE_STREAM = "particle_stream", WAVEFORM_LISTENING_PERPLEXITY_SONAR = "perplexity_sonar";
    public static final String WAVEFORM_LISTENING_CLAUDE_SPARK = "claude_spark", WAVEFORM_LISTENING_GEMINI_STARLIGHT = "gemini_starlight", WAVEFORM_LISTENING_SIRI_AURA = "siri_aura", WAVEFORM_LISTENING_LIQUID_GLASS = "liquid_glass";
    public static final String WAVEFORM_LISTENING_STOCK = "stock", WAVEFORM_LISTENING_STOCK_GRADIENT = "stock_gradient", DEFAULT_WAVEFORM_LISTENING_STYLE = WAVEFORM_LISTENING_HEX_DOT_SCOPE;

    private static final String DYNAMIC_CONFIG_CLASS = "dev.abotmaker.ramblerenhancements.RamblerDynamicConfig", AT_MENTION_STORE_CLASS = "dev.abotmaker.ramblerenhancements.RamblerAtMentionStore";
    private static final String HIDDEN_FLAG_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerHiddenFlagOverrideRuntime", FLAG_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerFlagRuntime";
    private static final String ROW_SWIPE_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerRowSwipeRuntime", BLUETOOTH_AUDIO_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerBluetoothAudioRuntime";
    private static final String AKKHOR_LAYOUT_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerAkkhorLayoutRuntime";
    private static final String RIDMIK_SETTINGS_CLASS = "dev.abotmaker.ramblerenhancements.RamblerRidmikSettings";
    private static final String LIVE_THEMES_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerLiveThemesRuntime";
    private static final String MUSE_STATS_BRIDGE_CLASS = "dev.abotmaker.ramblerenhancements.RamblerMuseStatsBridge", PER_APP_AUTOCORRECT_RUNTIME_CLASS = "dev.abotmaker.ramblerenhancements.RamblerPerAppAutocorrectRuntime";
    private static final Pattern VALID_PACKAGE_NAME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$");

    private GboardRamblerKeyboardPrefs() { }

    public static SharedPreferences preferencesOrNull(Context c) { return sharedPreferencesOrNull(c, PREF_FILE); }
    public static SharedPreferences waveformPreferencesOrNull(Context c) { return sharedPreferencesOrNull(c, WAVEFORM_PREF_FILE); }
    private static SharedPreferences sharedPreferencesOrNull(Context ctx, String prefFile) {
        if (ctx == null || prefFile == null || prefFile.isEmpty()) return null;
        Context app = ctx.getApplicationContext(), base = app != null ? app : ctx;
        try { return base.getSharedPreferences(prefFile, Context.MODE_PRIVATE); }
        catch (IllegalStateException directBootLocked) {
            try { return base.createDeviceProtectedStorageContext().getSharedPreferences(prefFile, Context.MODE_PRIVATE); }
            catch (Throwable ignored) { return null; }
        } catch (Throwable t) { logWarn("Failed to open Rambler preferences: " + prefFile, t); return null; }
    }

    public static boolean isAmoledFeatureAvailable() { return readDynamicConfigFlag("FEATURE_AMOLED_DARK_KEYBOARD", true); }
    public static boolean isLiveThemesFeatureAvailable() { return readDynamicConfigFlag("FEATURE_LIVE_THEMES", true); }
    public static boolean isClipboardReorderAvailable() { return readDynamicConfigFlag("FEATURE_CLIPBOARD_REORDER", true); }
    public static boolean isRowSwipeUndoAvailable() { return readDynamicConfigFlag("FEATURE_ROW_SWIPE_UNDO", true); }
    public static boolean isUnlimitedUndoAvailable() { return readDynamicConfigFlag("FEATURE_UNLIMITED_UNDO", true); }
    public static boolean isUnlimitedTranslateAvailable() { return readDynamicConfigFlag("FEATURE_UNLIMITED_TRANSLATE", true); }
    public static boolean isSpellCheckerChipsAvailable() { return readDynamicConfigFlag("FEATURE_SPELL_CHECKER_CHIPS", true); }
    public static boolean isAtMentionFeatureAvailable() { return readDynamicConfigFlag("FEATURE_AT_MENTION_SUGGESTIONS", true); }
    public static boolean isHiddenFlagsAvailable() { return readDynamicConfigFlag("FEATURE_HIDDEN_FLAGS", true) || readDynamicConfigFlag("FEATURE_RAMBLER_EXTRAS", true); }
    public static boolean isVoiceOrbFeatureAvailable() { return readDynamicConfigFlag("FEATURE_VOICE_ORB", true) || readDynamicConfigFlag("FEATURE_PRODUCTIVITY_TOOLS", true); }
    public static boolean isWaveformFeatureAvailable() { return readDynamicConfigFlag("FEATURE_WAVEFORM", true); }
    public static boolean isCustomInstructionsAvailable() { return readDynamicConfigFlag("FEATURE_CUSTOM_INSTRUCTIONS", true); }
    public static boolean isPerAppAutocorrectAvailable() { return readDynamicConfigFlag("FEATURE_PER_APP_AUTOCORRECT", true); }
    public static boolean isAkkhorLayoutAvailable() { return readDynamicConfigFlag("FEATURE_BANGLA_AKKHOR_LAYOUT", true); }
    public static boolean isRidmikLayoutsAvailable() { return readDynamicConfigFlag("FEATURE_BANGLA_RIDMIK_LAYOUTS", true); }
    public static boolean isRamblerEnhancementsAvailable() {
        Class<?> cfg = GboardReflect.classOrNull(DYNAMIC_CONFIG_CLASS); if (cfg == null) return true;
        try { for (Field f : cfg.getFields()) if (Modifier.isStatic(f.getModifiers()) && f.getType() == boolean.class && f.getName().startsWith("FEATURE_") && f.getBoolean(null)) return true; return false; }
        catch (Throwable ignored) { return true; }
    }

    public static Intent buildRamblerSectionIntent(Context ctx, String section) { return buildRamblerSectionIntent(ctx, section, false); }
    public static Intent buildRamblerSectionIntent(Context ctx, String section, boolean openManager) {
        Intent intent = new Intent(ACTION_OPEN_RAMBLER_SETTINGS);
        if (ctx != null) {
            String pkg = ctx.getPackageName();
            if (pkg != null && !pkg.isEmpty()) { intent.setPackage(pkg); intent.setClassName(pkg, RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS); }
            if (!(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        intent.putExtra(EXTRA_RAMBLER_SECTION, section == null ? "" : section);
        if (openManager) intent.putExtra(EXTRA_OPEN_MANAGER, true);
        return intent;
    }
    public static boolean openRamblerSection(Context ctx, String section) { return openRamblerSection(ctx, section, false); }
    public static boolean openRamblerSection(Context ctx, String section, boolean openManager) {
        if (ctx == null) return false;
        try { ctx.startActivity(buildRamblerSectionIntent(ctx, section, openManager)); return true; }
        catch (Throwable err) { logWarn("Failed to open Rambler settings section: " + section, err); return false; }
    }

    public static boolean readAmoledDarkKeyboardEnabled(Context c) { return readBoolean(c, PREF_KEY_AMOLED_DARK_KEYBOARD, DEFAULT_AMOLED_DARK_KEYBOARD); }
    public static boolean writeAmoledDarkKeyboardEnabled(Context c, boolean e) { return writeBoolean(c, PREF_KEY_AMOLED_DARK_KEYBOARD, e); }
    public static boolean readLiveThemesEnabled(Context c) { return readBoolean(c, PREF_KEY_LIVE_THEMES_ENABLED, false); }
    public static boolean writeLiveThemesEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_LIVE_THEMES_ENABLED, v, LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static String readLiveThemePreset(Context c) { return readString(c, PREF_KEY_LIVE_THEME_PRESET, "koi_glass"); }
    public static String readLiveThemeScene(Context c) { return readString(c, PREF_KEY_LIVE_THEME_SCENE, "koi"); }
    public static boolean writeLiveThemeScene(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_SCENE, v); }
    public static String readLiveThemeSurface(Context c) { return readString(c, PREF_KEY_LIVE_THEME_SURFACE, "glass_dark"); }
    public static boolean writeLiveThemeSurface(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_SURFACE, v); }
    public static int readLiveThemeKeyOpacity(Context c) { return readIntClamped(c, PREF_KEY_LIVE_THEME_KEY_OPACITY, 50, 15, 100); }
    public static boolean writeLiveThemeKeyOpacity(Context c, int v) { return writeLiveThemeCustomInt(c, PREF_KEY_LIVE_THEME_KEY_OPACITY, v, 15, 100); }
    public static String readLiveThemeTapEffect(Context c) { return readString(c, PREF_KEY_LIVE_THEME_TAP_EFFECT, "water_ripple"); }
    public static boolean writeLiveThemeTapEffect(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_TAP_EFFECT, v); }
    public static boolean readLiveThemeSwipeTrail(Context c) { return readBoolean(c, PREF_KEY_LIVE_THEME_SWIPE_TRAIL, true); }
    public static boolean writeLiveThemeSwipeTrail(Context c, boolean v) { return writeLiveThemeCustomBool(c, PREF_KEY_LIVE_THEME_SWIPE_TRAIL, v); }
    public static String readLiveThemeBuddy(Context c) { return readString(c, PREF_KEY_LIVE_THEME_BUDDY, "none"); }
    public static boolean writeLiveThemeBuddy(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_BUDDY, v); }
    public static String readLiveThemeAccent(Context c) { return readString(c, PREF_KEY_LIVE_THEME_ACCENT, "teal"); }
    public static boolean writeLiveThemeAccent(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_ACCENT, v); }
    public static String readLiveThemeSoundPack(Context c) { return readString(c, PREF_KEY_LIVE_THEME_SOUND_PACK, "pebble"); }
    public static boolean writeLiveThemeSoundPack(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_SOUND_PACK, v); }
    public static int readLiveThemeSoundVolume(Context c) { return readIntClamped(c, PREF_KEY_LIVE_THEME_SOUND_VOLUME, 65, 10, 100); }
    public static boolean writeLiveThemeSoundVolume(Context c, int v) { return writeIntAndInvalidate(c, PREF_KEY_LIVE_THEME_SOUND_VOLUME, v, 10, 100); }
    public static String readLiveThemeHapticProfile(Context c) { return readString(c, PREF_KEY_LIVE_THEME_HAPTIC_PROFILE, "plip"); }
    public static boolean writeLiveThemeHapticProfile(Context c, String v) { return writeLiveThemeCustomStr(c, PREF_KEY_LIVE_THEME_HAPTIC_PROFILE, v); }
    public static int readLiveThemeHapticStrength(Context c) { return readIntClamped(c, PREF_KEY_LIVE_THEME_HAPTIC_STRENGTH, 70, 10, 100); }
    public static boolean writeLiveThemeHapticStrength(Context c, int v) { return writeIntAndInvalidate(c, PREF_KEY_LIVE_THEME_HAPTIC_STRENGTH, v, 10, 100); }
    public static String readLiveThemePerfMode(Context c) { return readString(c, PREF_KEY_LIVE_THEME_PERF_MODE, "auto_60"); }
    public static boolean writeLiveThemePerfMode(Context c, String v) { return writeAndInvalidate(c, PREF_KEY_LIVE_THEME_PERF_MODE, v, LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static boolean applyLiveThemePresetValues(Context c, String id, String scene, String surface, int opacity,
            String tapEffect, boolean trail, String buddy, String accent, String soundPack, String hapticProfile, boolean alsoEnable) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return false;
        SharedPreferences.Editor e = p.edit()
                .putString(PREF_KEY_LIVE_THEME_PRESET, id).putString(PREF_KEY_LIVE_THEME_SCENE, scene)
                .putString(PREF_KEY_LIVE_THEME_SURFACE, surface).putInt(PREF_KEY_LIVE_THEME_KEY_OPACITY, Math.max(15, Math.min(100, opacity)))
                .putString(PREF_KEY_LIVE_THEME_TAP_EFFECT, tapEffect).putBoolean(PREF_KEY_LIVE_THEME_SWIPE_TRAIL, trail)
                .putString(PREF_KEY_LIVE_THEME_BUDDY, buddy).putString(PREF_KEY_LIVE_THEME_ACCENT, accent)
                .putString(PREF_KEY_LIVE_THEME_SOUND_PACK, soundPack).putString(PREF_KEY_LIVE_THEME_HAPTIC_PROFILE, hapticProfile);
        if (alsoEnable) e.putBoolean(PREF_KEY_LIVE_THEMES_ENABLED, true);
        boolean ok = e.commit(); invokeStatic(LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); return ok;
    }
    public static boolean resetLiveThemes(Context c) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return false;
        boolean ok = p.edit()
                .putBoolean(PREF_KEY_LIVE_THEMES_ENABLED, false).putString(PREF_KEY_LIVE_THEME_PRESET, "koi_glass")
                .putString(PREF_KEY_LIVE_THEME_SCENE, "koi").putString(PREF_KEY_LIVE_THEME_SURFACE, "glass_dark")
                .putInt(PREF_KEY_LIVE_THEME_KEY_OPACITY, 50).putString(PREF_KEY_LIVE_THEME_TAP_EFFECT, "water_ripple")
                .putBoolean(PREF_KEY_LIVE_THEME_SWIPE_TRAIL, true).putString(PREF_KEY_LIVE_THEME_BUDDY, "none")
                .putString(PREF_KEY_LIVE_THEME_ACCENT, "teal").putString(PREF_KEY_LIVE_THEME_SOUND_PACK, "pebble")
                .putInt(PREF_KEY_LIVE_THEME_SOUND_VOLUME, 65).putString(PREF_KEY_LIVE_THEME_HAPTIC_PROFILE, "plip")
                .putInt(PREF_KEY_LIVE_THEME_HAPTIC_STRENGTH, 70).putString(PREF_KEY_LIVE_THEME_PERF_MODE, "auto_60").commit();
        invokeStatic(LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); return ok;
    }
    public static boolean readClipboardDragReorderEnabled(Context c) { return readBoolean(c, PREF_KEY_CLIPBOARD_DRAG_REORDER, DEFAULT_CLIPBOARD_DRAG_REORDER); }
    public static boolean writeClipboardDragReorderEnabled(Context c, boolean e) { return writeBoolean(c, PREF_KEY_CLIPBOARD_DRAG_REORDER, e); }
    public static boolean readRowSwipeUndoEnabled(Context c) { return readBoolean(c, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, DEFAULT_ROW_SWIPE_UNDO_ENABLED); }
    public static boolean readAkkhorZwnjKeyEnabled(Context c) { return readBoolean(c, PREF_KEY_AKKHOR_ZWNJ_KEY_ENABLED, DEFAULT_AKKHOR_ZWNJ_KEY_ENABLED); }
    public static boolean writeAkkhorZwnjKeyEnabled(Context c, boolean enabled) {
        boolean saved = writeBoolean(c, PREF_KEY_AKKHOR_ZWNJ_KEY_ENABLED, enabled);
        GboardReflect.invokeWith(GboardReflect.classOrNull(AKKHOR_LAYOUT_RUNTIME_CLASS), null, "onPreferenceChanged", new Class<?>[] {boolean.class}, enabled);
        return saved;
    }
    public static boolean readAvroLivePreviewEnabled(Context c) { return readBoolean(c, PREF_KEY_AVRO_LIVE_PREVIEW, DEFAULT_AVRO_LIVE_PREVIEW); }
    public static boolean writeAvroLivePreviewEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_AVRO_LIVE_PREVIEW, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readAvroSmartSuggestionsEnabled(Context c) { return readBoolean(c, PREF_KEY_AVRO_SMART_SUGGESTIONS, DEFAULT_AVRO_SMART_SUGGESTIONS); }
    public static boolean writeAvroSmartSuggestionsEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_AVRO_SMART_SUGGESTIONS, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readAvroEnglishChipEnabled(Context c) { return readBoolean(c, PREF_KEY_AVRO_ENGLISH_CHIP, DEFAULT_AVRO_ENGLISH_CHIP); }
    public static boolean writeAvroEnglishChipEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_AVRO_ENGLISH_CHIP, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readAvroBengaliDigitsEnabled(Context c) { return readBoolean(c, PREF_KEY_AVRO_BENGALI_DIGITS, DEFAULT_AVRO_BENGALI_DIGITS); }
    public static boolean writeAvroBengaliDigitsEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_AVRO_BENGALI_DIGITS, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readAvroAutoDariEnabled(Context c) { return readBoolean(c, PREF_KEY_AVRO_AUTO_DARI, DEFAULT_AVRO_AUTO_DARI); }
    public static boolean writeAvroAutoDariEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_AVRO_AUTO_DARI, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean clearAvroLearnedPicks(Context c) {
        Object res = GboardReflect.invokeWith(GboardReflect.classOrNull(RIDMIK_SETTINGS_CLASS), null, "clearLearnedPicks", new Class<?>[] {Context.class}, c);
        if (res instanceof Boolean b) return b;
        SharedPreferences p = preferencesOrNull(c);
        return p != null && p.edit().remove(PREF_KEY_AVRO_LEARNED_PICKS).commit();
    }
    public static boolean readFixedAutoVowelEnabled(Context c) { return readBoolean(c, PREF_KEY_FIXED_AUTO_VOWEL, DEFAULT_FIXED_AUTO_VOWEL); }
    public static boolean writeFixedAutoVowelEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_FIXED_AUTO_VOWEL, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readFixedOldKarOrderEnabled(Context c) { return readBoolean(c, PREF_KEY_FIXED_OLD_KAR_ORDER, DEFAULT_FIXED_OLD_KAR_ORDER); }
    public static boolean writeFixedOldKarOrderEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_FIXED_OLD_KAR_ORDER, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readFixedOldRephEnabled(Context c) { return readBoolean(c, PREF_KEY_FIXED_OLD_REPH, DEFAULT_FIXED_OLD_REPH); }
    public static boolean writeFixedOldRephEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_FIXED_OLD_REPH, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readFixedAutoChandraEnabled(Context c) { return readBoolean(c, PREF_KEY_FIXED_AUTO_CHANDRA, DEFAULT_FIXED_AUTO_CHANDRA); }
    public static boolean writeFixedAutoChandraEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_FIXED_AUTO_CHANDRA, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean readFixedTraditionalKarEnabled(Context c) { return readBoolean(c, PREF_KEY_FIXED_TRADITIONAL_KAR, DEFAULT_FIXED_TRADITIONAL_KAR); }
    public static boolean writeFixedTraditionalKarEnabled(Context c, boolean v) { return writeAndInvalidate(c, PREF_KEY_FIXED_TRADITIONAL_KAR, v, RIDMIK_SETTINGS_CLASS, "invalidateCache"); }
    public static boolean writeRowSwipeUndoEnabled(Context c, boolean e) { return writeAndInvalidate(c, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, e, ROW_SWIPE_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static String readRowSwipeUndoMode(Context c) { return pickTwo(readString(c, PREF_KEY_ROW_SWIPE_UNDO_MODE, DEFAULT_ROW_SWIPE_UNDO_MODE), ROW_SWIPE_MODE_DELETE_WORD, ROW_SWIPE_MODE_UNDO_REDO); }
    public static boolean writeRowSwipeUndoMode(Context c, String m) { return writeAndInvalidate(c, PREF_KEY_ROW_SWIPE_UNDO_MODE, pickTwo(m, ROW_SWIPE_MODE_DELETE_WORD, ROW_SWIPE_MODE_UNDO_REDO), ROW_SWIPE_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static String readRowSwipeUndoRows(Context c) { return pickThree(readString(c, PREF_KEY_ROW_SWIPE_UNDO_ROWS, DEFAULT_ROW_SWIPE_UNDO_ROWS), ROW_SWIPE_ROWS_SECOND_ONLY, ROW_SWIPE_ROWS_THIRD_ONLY, ROW_SWIPE_ROWS_BOTH); }
    public static boolean writeRowSwipeUndoRows(Context c, String r) { return writeAndInvalidate(c, PREF_KEY_ROW_SWIPE_UNDO_ROWS, pickThree(r, ROW_SWIPE_ROWS_SECOND_ONLY, ROW_SWIPE_ROWS_THIRD_ONLY, ROW_SWIPE_ROWS_BOTH), ROW_SWIPE_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static boolean readSpacebarSwipeLanguageEnabled(Context c) { return readBoolean(c, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, DEFAULT_SPACEBAR_SWIPE_LANGUAGE); }
    public static boolean writeSpacebarSwipeLanguageEnabled(Context c, boolean e) { return writeAndInvalidate(c, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, e, ROW_SWIPE_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static String readSpacebarSwipeLanguageDirection(Context c) { return pickTwo(readString(c, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION, DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION), SPACEBAR_SWIPE_DIR_LEFT_NEXT, SPACEBAR_SWIPE_DIR_RIGHT_NEXT); }
    public static boolean writeSpacebarSwipeLanguageDirection(Context c, String d) { return writeAndInvalidate(c, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION, pickTwo(d, SPACEBAR_SWIPE_DIR_LEFT_NEXT, SPACEBAR_SWIPE_DIR_RIGHT_NEXT), ROW_SWIPE_RUNTIME_CLASS, "invalidateSettingsCache"); }
    public static String readSpacebarSwipeLanguageStyle(Context c) { return pickTwo(readString(c, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_STYLE, DEFAULT_SPACEBAR_SWIPE_LANGUAGE_STYLE), SPACEBAR_SWIPE_STYLE_RIDMIK, SPACEBAR_SWIPE_STYLE_QUICK); }
    public static boolean writeSpacebarSwipeLanguageStyle(Context c, String s) { return writeAndInvalidate(c, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_STYLE, pickTwo(s, SPACEBAR_SWIPE_STYLE_RIDMIK, SPACEBAR_SWIPE_STYLE_QUICK), ROW_SWIPE_RUNTIME_CLASS, "invalidateSettingsCache"); }

    public static String readBluetoothAudioMode(Context c) { return pickThree(readString(c, PREF_KEY_BLUETOOTH_AUDIO_MODE, DEFAULT_BLUETOOTH_AUDIO_MODE), BLUETOOTH_AUDIO_MODE_EARBUDS_FAST, BLUETOOTH_AUDIO_MODE_STOCK, BLUETOOTH_AUDIO_MODE_PHONE_MIC); }
    public static boolean writeBluetoothAudioMode(Context c, String mode) {
        String norm = pickThree(mode, BLUETOOTH_AUDIO_MODE_EARBUDS_FAST, BLUETOOTH_AUDIO_MODE_STOCK, BLUETOOTH_AUDIO_MODE_PHONE_MIC);
        boolean saved = writeString(c, PREF_KEY_BLUETOOTH_AUDIO_MODE, norm);
        if (!BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(norm)) invokeStatic(BLUETOOTH_AUDIO_RUNTIME_CLASS, "flushPendingClearIfAny");
        refreshLiveFlags(); return saved;
    }
    public static int readBluetoothScoKeepWarmSec(Context context) {
        SharedPreferences p = preferencesOrNull(context);
        if (p == null || !p.contains(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC)) return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
        try { return clampScoSec(p.getInt(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC, DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC)); } catch (Throwable ignored) { return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC; }
    }
    public static boolean writeBluetoothScoKeepWarmSec(Context context, int sec) {
        try { SharedPreferences p = preferencesOrNull(context); return p != null && p.edit().putInt(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC, clampScoSec(sec)).commit(); }
        catch (Throwable err) { logWarn("Failed to persist Bluetooth SCO keep-warm seconds", err); return false; }
    }
    private static int clampScoSec(int s) { return s <= 0 ? DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC : Math.max(10, Math.min(120, s)); }
    public static String readBluetoothAudioBadge(Context c) { String m = readBluetoothAudioMode(c); return BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(m) ? "Earbuds" : (BLUETOOTH_AUDIO_MODE_STOCK.equals(m) ? "Stock" : "0ms"); }
    public static String readCustomInstructionsBadge(Context ctx) {
        if (ctx != null) {
            if (GboardReflect.invokeWith(GboardReflect.classOrNull(MUSE_STATS_BRIDGE_CLASS), null, "readCustomInstruction", new Class<?>[] {Context.class}, ctx) instanceof String s && !s.trim().isEmpty()) return "Active";
            String fb = readString(ctx, PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK, "");
            if (fb != null && !fb.trim().isEmpty()) return "Active";
        }
        return "Prompts";
    }

    public static boolean readPerAppAutocorrectEnabled(Context c) { return readBoolean(c, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, DEFAULT_PER_APP_AUTOCORRECT_ENABLED); }
    public static boolean writePerAppAutocorrectEnabled(Context c, boolean e) { return writeAndInvalidate(c, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, e, PER_APP_AUTOCORRECT_RUNTIME_CLASS, "invalidateCache"); }
    public static String readPerAppAutocorrectMode(Context c) { return pickThree(readString(c, PREF_KEY_PER_APP_AUTOCORRECT_MODE, DEFAULT_PER_APP_AUTOCORRECT_MODE), AUTOCORRECT_MODE_ALLOW_ONLY, AUTOCORRECT_MODE_FORCE_OFF, AUTOCORRECT_MODE_DISABLE_SELECTED); }
    public static boolean writePerAppAutocorrectMode(Context c, String m) { return writeAndInvalidate(c, PREF_KEY_PER_APP_AUTOCORRECT_MODE, pickThree(m, AUTOCORRECT_MODE_ALLOW_ONLY, AUTOCORRECT_MODE_FORCE_OFF, AUTOCORRECT_MODE_DISABLE_SELECTED), PER_APP_AUTOCORRECT_RUNTIME_CLASS, "invalidateCache"); }
    public static Set<String> parsePackageNames(String raw) {
        if (raw == null || raw.trim().isEmpty()) return Collections.emptySet();
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (String tok : raw.split("[,;\\s]+")) { String t = normalizePkg(tok); if (t != null) { out.add(t); if (out.size() >= 200) break; } }
        return Collections.unmodifiableSet(out);
    }
    public static Set<String> readPerAppAutocorrectPackages(Context c) { return parsePackageNames(readString(c, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, "")); }
    public static boolean writePerAppAutocorrectPackages(Context c, Set<String> packages) {
        StringBuilder sb = new StringBuilder();
        if (packages != null) {
            int n = 0; for (String raw : packages) { String t = normalizePkg(raw); if (t != null) { if (sb.length() > 0) sb.append('\n'); sb.append(t); if (++n >= 200) break; } }
        }
        return writeAndInvalidate(c, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, sb.toString(), PER_APP_AUTOCORRECT_RUNTIME_CLASS, "invalidateCache");
    }
    private static String normalizePkg(String raw) { String t = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT); return t.length() >= 3 && t.length() <= 128 && VALID_PACKAGE_NAME.matcher(t).matches() ? t : null; }
    public static boolean readPerAppAutocorrectIntentsEnabled(Context c) { return readBoolean(c, PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED, DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED); }
    public static boolean writePerAppAutocorrectIntentsEnabled(Context c, boolean e) {
        boolean saved = writeAndInvalidate(c, PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED, e, PER_APP_AUTOCORRECT_RUNTIME_CLASS, "invalidateCache");
        if (c != null) GboardReflect.invokeWith(GboardReflect.classOrNull(PER_APP_AUTOCORRECT_RUNTIME_CLASS), null, "syncAutomationReceiver", new Class<?>[] {Context.class}, c);
        return saved;
    }

    public static boolean readUnlimitedUndoEnabled(Context c) { return readBoolean(c, PREF_KEY_UNLIMITED_UNDO_ENABLED, DEFAULT_UNLIMITED_UNDO_ENABLED); }
    public static boolean writeUnlimitedUndoEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_UNLIMITED_UNDO_ENABLED, e); }
    public static boolean readProactiveUndoEnabled(Context c) { return readBoolean(c, PREF_KEY_PROACTIVE_UNDO_ENABLED, DEFAULT_PROACTIVE_UNDO_ENABLED); }
    public static boolean writeProactiveUndoEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_PROACTIVE_UNDO_ENABLED, e); }
    public static boolean readFrequentEmojisEnabled(Context c) { return readBoolean(c, PREF_KEY_FREQUENT_EMOJIS_ENABLED, DEFAULT_FREQUENT_EMOJIS_ENABLED); }
    public static boolean writeFrequentEmojisEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_FREQUENT_EMOJIS_ENABLED, e); }
    public static boolean readEmojiKitchenBrowseEnabled(Context c) { return readBoolean(c, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED); }
    public static boolean writeEmojiKitchenBrowseEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, e); }
    public static boolean readUnlimitedTranslateEnabled(Context c) { return readBoolean(c, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, DEFAULT_UNLIMITED_TRANSLATE_ENABLED); }
    public static boolean writeUnlimitedTranslateEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, e); }
    public static boolean readSpellCheckerChipsEnabled(Context c) { return readBoolean(c, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, DEFAULT_SPELL_CHECKER_CHIPS_ENABLED); }
    public static boolean writeSpellCheckerChipsEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, e); }
    public static boolean readGoogleSansFlexEnabled(Context c) { return readBoolean(c, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, DEFAULT_GOOGLE_SANS_FLEX_ENABLED); }
    public static boolean writeGoogleSansFlexEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, e); }
    public static boolean readAtMentionsEnabled(Context c) { return readBoolean(c, PREF_KEY_AT_MENTIONS_ENABLED, DEFAULT_AT_MENTIONS_ENABLED); }
    public static boolean writeAtMentionsEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_AT_MENTIONS_ENABLED, e); }
    public static boolean readHashtagsEnabled(Context c) { return readBoolean(c, PREF_KEY_HASHTAGS_ENABLED, DEFAULT_HASHTAGS_ENABLED); }
    public static boolean writeHashtagsEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_HASHTAGS_ENABLED, e); }
    public static boolean readStripMacrosEnabled(Context c) { return readBoolean(c, PREF_KEY_STRIP_MACROS_ENABLED, DEFAULT_STRIP_MACROS_ENABLED); }
    public static boolean writeStripMacrosEnabled(Context c, boolean e) { return writeBoolAndRefresh(c, PREF_KEY_STRIP_MACROS_ENABLED, e); }
    public static boolean readFloatingVoiceToolbarEnabled(Context c) { return readBoolean(c, PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED, DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED); }
    public static boolean readFloatingToolbarShrunk(Context c) { return readBoolean(c, PREF_KEY_FLOATING_TOOLBAR_SHRUNK, DEFAULT_FLOATING_TOOLBAR_SHRUNK); }
    public static String readFloatingToolbarOrientation(Context c) {
        String raw = readString(c, PREF_KEY_FLOATING_TOOLBAR_ORIENTATION, DEFAULT_FLOATING_TOOLBAR_ORIENTATION);
        return raw != null && FLOATING_ORIENTATION_HORIZONTAL.equalsIgnoreCase(raw.trim()) ? FLOATING_ORIENTATION_HORIZONTAL : FLOATING_ORIENTATION_VERTICAL;
    }
    public static String readFloatingVoiceToolbarBadge(Context c) {
        if (!readFloatingVoiceToolbarEnabled(c)) return "Off";
        if (readFloatingToolbarShrunk(c)) return "Orb";
        return FLOATING_ORIENTATION_HORIZONTAL.equals(readFloatingToolbarOrientation(c)) ? "Horizontal" : "Vertical";
    }
    public static String readWaveformListeningStyle(Context context) {
        SharedPreferences prefs = waveformPreferencesOrNull(context);
        if (prefs == null || !prefs.contains(PREF_KEY_WAVEFORM_LISTENING_STYLE)) return DEFAULT_WAVEFORM_LISTENING_STYLE;
        String raw = null;
        try { raw = prefs.getString(PREF_KEY_WAVEFORM_LISTENING_STYLE, null); }
        catch (ClassCastException wrongType) { try { if (prefs.getAll().get(PREF_KEY_WAVEFORM_LISTENING_STYLE) instanceof String s) raw = s; } catch (Throwable ignored) {} }
        catch (Throwable ignored) {}
        String trimmed = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? DEFAULT_WAVEFORM_LISTENING_STYLE : trimmed;
    }
    public static String readWaveformBadge(Context context) {
        String s = readWaveformListeningStyle(context);
        if (s.startsWith("matrix_")) return "Matrix"; if (s.startsWith("plasma_")) return "Plasma"; if (s.startsWith("sphere_")) return "3D Sphere";
        return switch (s) {
            case WAVEFORM_LISTENING_HEX_DOT_SCOPE -> "Dot Scope"; case WAVEFORM_LISTENING_HEX_ANDROID_WAVE -> "Dot Wave";
            case WAVEFORM_LISTENING_LIQUID_RIBBON -> "Liquid"; case WAVEFORM_LISTENING_SPECTRUM_BARS -> "Spectrum";
            case WAVEFORM_LISTENING_AURORA_WAVE -> "Aurora"; case WAVEFORM_LISTENING_VOICE_FILAMENT -> "Filament";
            case WAVEFORM_LISTENING_PARTICLE_STREAM -> "Particles"; case WAVEFORM_LISTENING_PERPLEXITY_SONAR -> "Perplexity";
            case WAVEFORM_LISTENING_CLAUDE_SPARK -> "Claude"; case WAVEFORM_LISTENING_GEMINI_STARLIGHT -> "Gemini";
            case WAVEFORM_LISTENING_SIRI_AURA -> "Siri Aura"; case WAVEFORM_LISTENING_LIQUID_GLASS -> "Liquid Glass";
            case WAVEFORM_LISTENING_STOCK -> "Stock"; case WAVEFORM_LISTENING_STOCK_GRADIENT -> "Gradient";
            default -> "Custom";
        };
    }

    public static int readAtMentionCount(Context c) { return readAtMentionEntriesSafely(c).size(); }
    public static String readAtMentionPreview(Context c, int maxItems) {
        List<?> entries = readAtMentionEntriesSafely(c); if (entries.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(); int limit = Math.min(entries.size(), Math.max(1, maxItems));
        for (int i = 0; i < limit; i++) {
            Object token = entries.get(i) == null ? null : GboardReflect.getField(entries.get(i), "token");
            if (token != null) { if (sb.length() > 0) sb.append(", "); sb.append(token); }
        }
        if (entries.size() > limit) sb.append(", …");
        return sb.toString();
    }
    public static int addAtMentionTokens(Context c, String rawText) {
        if (c == null || rawText == null || rawText.trim().isEmpty()) return 0;
        try {
            Object r = Class.forName(AT_MENTION_STORE_CLASS).getMethod("recordManualTokensFromText", Context.class, CharSequence.class).invoke(null, c, rawText);
            return r instanceof Integer i ? i : 0;
        } catch (Throwable err) { logWarn("Failed to add @mention tokens", err); return 0; }
    }
    public static void clearAtMentions(Context c) {
        if (c == null) return;
        try { Class.forName(AT_MENTION_STORE_CLASS).getMethod("clearAll", Context.class).invoke(null, c); }
        catch (Throwable err) { logWarn("Failed to clear @mentions", err); }
    }

    public static boolean readHiddenFlagOverride(Context c, String flag, boolean fb) { return readBoolean(c, PREF_PREFIX_HIDDEN_FLAG + flag, fb); }
    public static boolean writeHiddenFlagOverride(Context c, String flag, boolean en) {
        boolean saved = writeBoolean(c, PREF_PREFIX_HIDDEN_FLAG + flag, en);
        GboardReflect.invokeWith(GboardReflect.classOrNull(HIDDEN_FLAG_RUNTIME_CLASS), null, "setEnabled", new Class<?>[] {Context.class, String.class, boolean.class}, c, flag, en);
        refreshLiveFlags(); return saved;
    }
    public static boolean readHideLauncherIcon(Context c) {
        if (c != null) try {
            PackageManager pm = c.getPackageManager();
            if (pm != null) {
                int st = pm.getComponentEnabledSetting(new ComponentName(c.getPackageName(), LAUNCHER_ACTIVITY_CLASS));
                if (st == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) return true;
                if (st == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return false;
            }
        } catch (Throwable ignored) {}
        return readBoolean(c, PREF_KEY_HIDE_LAUNCHER_ICON, DEFAULT_HIDE_LAUNCHER_ICON);
    }
    public static boolean setLauncherIconHidden(Context c, boolean hide) {
        if (c == null) return false;
        try {
            PackageManager pm = c.getPackageManager(); if (pm == null) return false;
            pm.setComponentEnabledSetting(new ComponentName(c.getPackageName(), LAUNCHER_ACTIVITY_CLASS),
                    hide ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED : PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            writeBoolean(c, PREF_KEY_HIDE_LAUNCHER_ICON, hide); return true;
        } catch (Throwable err) { logWarn("Failed to update launcher icon visibility", err); return false; }
    }

    private static List<?> readAtMentionEntriesSafely(Context c) {
        if (c == null) return Collections.emptyList();
        Object r = GboardReflect.invokeWith(GboardReflect.classOrNull(AT_MENTION_STORE_CLASS), null, "readEntries", new Class<?>[] {Context.class}, c);
        return r instanceof List<?> l ? l : Collections.emptyList();
    }
    private static String pickTwo(String v, String a, String def) { return a.equals(v) ? a : def; }
    private static String pickThree(String v, String a, String b, String def) { return a.equals(v) ? a : (b.equals(v) ? b : def); }
    private static boolean writeAndInvalidate(Context c, String key, boolean val, String cls, String m) { boolean s = writeBoolean(c, key, val); invokeStatic(cls, m); return s; }
    private static boolean writeAndInvalidate(Context c, String key, String val, String cls, String m) { boolean s = writeString(c, key, val); invokeStatic(cls, m); return s; }
    private static boolean writeBoolAndRefresh(Context c, String key, boolean val) { boolean s = writeBoolean(c, key, val); refreshLiveFlags(); return s; }
    private static void refreshLiveFlags() { invokeStatic(FLAG_RUNTIME_CLASS, "refreshLiveFlags"); }
    private static void invokeStatic(String cls, String method) { GboardReflect.invoke(GboardReflect.classOrNull(cls), null, method); }
    private static boolean readDynamicConfigFlag(String field, boolean fb) {
        Class<?> cfg = GboardReflect.classOrNull(DYNAMIC_CONFIG_CLASS); if (cfg == null) return fb;
        try { return cfg.getField(field).getBoolean(null); } catch (Throwable ignored) { return fb; }
    }
    private static boolean readBoolean(Context c, String key, boolean fb) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return fb;
        try { return p.contains(key) ? p.getBoolean(key, fb) : fb; } catch (Throwable ignored) { return fb; }
    }
    private static boolean writeBoolean(Context c, String key, boolean v) {
        try { SharedPreferences p = preferencesOrNull(c); return p != null && p.edit().putBoolean(key, v).commit(); }
        catch (Throwable err) { logWarn("Failed to persist setting " + key, err); return false; }
    }
    private static String readString(Context c, String key, String fb) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return fb;
        try { String v = p.getString(key, fb); return v == null ? fb : v; } catch (Throwable ignored) { return fb; }
    }
    private static boolean writeString(Context c, String key, String v) {
        try { SharedPreferences p = preferencesOrNull(c); return p != null && p.edit().putString(key, v).commit(); }
        catch (Throwable err) { logWarn("Failed to persist setting " + key, err); return false; }
    }
    private static int readIntClamped(Context c, String key, int fb, int min, int max) {
        SharedPreferences p = preferencesOrNull(c); if (p == null || !p.contains(key)) return fb;
        try { return Math.max(min, Math.min(max, p.getInt(key, fb))); } catch (Throwable ignored) { return fb; }
    }
    private static boolean writeIntAndInvalidate(Context c, String key, int v, int min, int max) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return false;
        boolean s = p.edit().putInt(key, Math.max(min, Math.min(max, v))).commit();
        invokeStatic(LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); return s;
    }
    private static boolean writeLiveThemeCustomStr(Context c, String key, String v) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return false;
        boolean s = p.edit().putString(PREF_KEY_LIVE_THEME_PRESET, "custom").putString(key, v).commit();
        invokeStatic(LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); return s;
    }
    private static boolean writeLiveThemeCustomBool(Context c, String key, boolean v) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return false;
        boolean s = p.edit().putString(PREF_KEY_LIVE_THEME_PRESET, "custom").putBoolean(key, v).commit();
        invokeStatic(LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); return s;
    }
    private static boolean writeLiveThemeCustomInt(Context c, String key, int v, int min, int max) {
        SharedPreferences p = preferencesOrNull(c); if (p == null) return false;
        boolean s = p.edit().putString(PREF_KEY_LIVE_THEME_PRESET, "custom").putInt(key, Math.max(min, Math.min(max, v))).commit();
        invokeStatic(LIVE_THEMES_RUNTIME_CLASS, "invalidateSettingsCache"); return s;
    }
    private static void logWarn(String msg, Throwable err) { try { Log.w(TAG, msg, err); } catch (Throwable ignored) {} }
}
