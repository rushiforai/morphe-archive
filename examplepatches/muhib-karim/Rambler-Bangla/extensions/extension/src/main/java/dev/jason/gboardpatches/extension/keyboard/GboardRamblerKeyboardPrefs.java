package dev.jason.gboardpatches.extension.keyboard;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;

/**
 * Direct-Boot-safe bridge to Rambler Bangla's shared keyboard/clipboard/launcher preferences
 * ({@code rambler_enhancements_prefs}) and Gboard's launcher activity component state.
 */
public final class GboardRamblerKeyboardPrefs {
    private static final String TAG = "GboardPatches";
    public static final String PREF_FILE = "rambler_enhancements_prefs";
    public static final String WAVEFORM_PREF_FILE = "rambler_waveform_prefs";
    public static final String PREF_KEY_AMOLED_DARK_KEYBOARD = "pref_rambler_amoled_dark_keyboard";
    public static final String PREF_KEY_CLIPBOARD_DRAG_REORDER = "pref_rambler_clipboard_drag_reorder";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ENABLED = "pref_rambler_row_swipe_undo_enabled";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_MODE = "pref_rambler_row_swipe_undo_mode";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ROWS = "pref_rambler_row_swipe_undo_rows";
    public static final String PREF_KEY_SPACEBAR_SWIPE_LANGUAGE =
            "pref_rambler_spacebar_swipe_language";
    public static final String PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION =
            "pref_rambler_spacebar_swipe_language_direction";
    public static final String PREF_KEY_BLUETOOTH_AUDIO_MODE =
            "pref_rambler_bluetooth_audio_mode";
    public static final String PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC =
            "pref_rambler_bluetooth_sco_keep_warm_sec";
    public static final String PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK =
            "pref_rambler_custom_instruction_fallback_ce";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_ENABLED =
            "pref_rambler_per_app_autocorrect_enabled";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_MODE =
            "pref_rambler_per_app_autocorrect_mode";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES =
            "pref_rambler_per_app_autocorrect_packages";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED =
            "pref_rambler_per_app_autocorrect_intents_enabled";
    public static final String PREF_KEY_UNLIMITED_UNDO_ENABLED =
            "pref_rambler_unlimited_undo_enabled";
    public static final String PREF_KEY_PROACTIVE_UNDO_ENABLED =
            "pref_rambler_proactive_undo_enabled";
    public static final String PREF_KEY_FREQUENT_EMOJIS_ENABLED =
            "pref_rambler_frequent_emojis_enabled";
    public static final String PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED =
            "pref_rambler_emoji_kitchen_browse_enabled";
    public static final String PREF_KEY_UNLIMITED_TRANSLATE_ENABLED =
            "pref_rambler_unlimited_translate_enabled";
    public static final String PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED =
            "pref_rambler_spell_checker_chips_enabled";
    public static final String PREF_KEY_GOOGLE_SANS_FLEX_ENABLED =
            "pref_rambler_google_sans_flex_enabled";
    public static final String PREF_KEY_HIDE_LAUNCHER_ICON = "pref_rambler_hide_launcher_icon";
    public static final String PREF_KEY_AT_MENTIONS_ENABLED = "pref_rambler_at_mentions_enabled";
    public static final String PREF_KEY_HASHTAGS_ENABLED = "pref_rambler_hashtags_enabled";
    public static final String PREF_KEY_STRIP_MACROS_ENABLED = "pref_rambler_strip_macros_enabled";
    public static final String PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED =
            "pref_rambler_floating_voice_toolbar_enabled";
    public static final String PREF_KEY_FLOATING_TOOLBAR_ORIENTATION =
            "pref_rambler_floating_toolbar_orientation";
    public static final String PREF_KEY_FLOATING_TOOLBAR_SHRUNK =
            "pref_rambler_floating_toolbar_shrunk";
    public static final String PREF_KEY_WAVEFORM_LISTENING_STYLE = "listening_style";
    public static final String PREF_PREFIX_HIDDEN_FLAG = "pref_rambler_hidden_flag_";
    public static final String ACTION_OPEN_RAMBLER_SETTINGS =
            "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS";
    public static final String EXTRA_RAMBLER_SECTION = "section";
    public static final String EXTRA_OPEN_MANAGER = "open_manager";
    public static final String RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity";
    public static final String FLAG_QUICK_PASTE_DIRECT_CHIP =
            "enable_system_clipboard_direct_paste_for_quick_paste";
    public static final String FLAG_NATIVE_EMAIL_COMPLETION =
            "enable_email_provider_completion";
    public static final String LAUNCHER_ACTIVITY_CLASS =
            "com.google.android.libraries.inputmethod.launcher.LauncherActivity";

    public static final boolean DEFAULT_AMOLED_DARK_KEYBOARD = false;
    public static final boolean DEFAULT_CLIPBOARD_DRAG_REORDER = true;
    public static final boolean DEFAULT_ROW_SWIPE_UNDO_ENABLED = false;
    public static final String ROW_SWIPE_MODE_UNDO_REDO = "undo_redo";
    public static final String ROW_SWIPE_MODE_DELETE_WORD = "delete_word";
    public static final String DEFAULT_ROW_SWIPE_UNDO_MODE = ROW_SWIPE_MODE_UNDO_REDO;
    public static final String ROW_SWIPE_ROWS_BOTH = "both";
    public static final String ROW_SWIPE_ROWS_SECOND_ONLY = "row2";
    public static final String ROW_SWIPE_ROWS_THIRD_ONLY = "row3";
    public static final String DEFAULT_ROW_SWIPE_UNDO_ROWS = ROW_SWIPE_ROWS_BOTH;
    public static final boolean DEFAULT_SPACEBAR_SWIPE_LANGUAGE = false;
    public static final String SPACEBAR_SWIPE_DIR_RIGHT_NEXT = "right_next";
    public static final String SPACEBAR_SWIPE_DIR_LEFT_NEXT = "left_next";
    public static final String DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION =
            SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
    public static final String BLUETOOTH_AUDIO_MODE_PHONE_MIC = "phone_mic";
    public static final String BLUETOOTH_AUDIO_MODE_EARBUDS_FAST = "earbuds_fast";
    public static final String BLUETOOTH_AUDIO_MODE_STOCK = "stock";
    public static final String DEFAULT_BLUETOOTH_AUDIO_MODE = BLUETOOTH_AUDIO_MODE_PHONE_MIC;
    public static final int DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC = 30;
    public static final boolean DEFAULT_PER_APP_AUTOCORRECT_ENABLED = false;
    public static final String AUTOCORRECT_MODE_DISABLE_SELECTED = "disable_selected";
    public static final String AUTOCORRECT_MODE_ALLOW_ONLY = "allow_only";
    public static final String AUTOCORRECT_MODE_FORCE_OFF = "force_off";
    public static final String DEFAULT_PER_APP_AUTOCORRECT_MODE = AUTOCORRECT_MODE_DISABLE_SELECTED;
    public static final boolean DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED = false;
    public static final boolean DEFAULT_UNLIMITED_UNDO_ENABLED = true;
    public static final boolean DEFAULT_PROACTIVE_UNDO_ENABLED = false;
    public static final boolean DEFAULT_FREQUENT_EMOJIS_ENABLED = false;
    public static final boolean DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED = true;
    public static final boolean DEFAULT_UNLIMITED_TRANSLATE_ENABLED = true;
    public static final boolean DEFAULT_SPELL_CHECKER_CHIPS_ENABLED = true;
    public static final boolean DEFAULT_GOOGLE_SANS_FLEX_ENABLED = false;
    public static final boolean DEFAULT_HIDE_LAUNCHER_ICON = false;
    public static final boolean DEFAULT_AT_MENTIONS_ENABLED = true;
    public static final boolean DEFAULT_HASHTAGS_ENABLED = true;
    public static final boolean DEFAULT_STRIP_MACROS_ENABLED = true;
    public static final boolean DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED = true;
    public static final String FLOATING_ORIENTATION_VERTICAL = "vertical";
    public static final String FLOATING_ORIENTATION_HORIZONTAL = "horizontal";
    public static final String DEFAULT_FLOATING_TOOLBAR_ORIENTATION = FLOATING_ORIENTATION_VERTICAL;
    public static final boolean DEFAULT_FLOATING_TOOLBAR_SHRUNK = false;
    public static final String WAVEFORM_LISTENING_HEX_DOT_SCOPE = "hex_dot_scope";
    public static final String WAVEFORM_LISTENING_HEX_ANDROID_WAVE = "hex_android_wave";
    public static final String WAVEFORM_LISTENING_LIQUID_RIBBON = "liquid_ribbon";
    public static final String WAVEFORM_LISTENING_SPECTRUM_BARS = "spectrum_bars";
    public static final String WAVEFORM_LISTENING_AURORA_WAVE = "aurora_wave";
    public static final String WAVEFORM_LISTENING_VOICE_FILAMENT = "voice_filament";
    public static final String WAVEFORM_LISTENING_PARTICLE_STREAM = "particle_stream";
    public static final String WAVEFORM_LISTENING_PERPLEXITY_SONAR = "perplexity_sonar";
    public static final String WAVEFORM_LISTENING_CLAUDE_SPARK = "claude_spark";
    public static final String WAVEFORM_LISTENING_GEMINI_STARLIGHT = "gemini_starlight";
    public static final String WAVEFORM_LISTENING_SIRI_AURA = "siri_aura";
    public static final String WAVEFORM_LISTENING_LIQUID_GLASS = "liquid_glass";
    public static final String WAVEFORM_LISTENING_STOCK = "stock";
    public static final String WAVEFORM_LISTENING_STOCK_GRADIENT = "stock_gradient";
    public static final String DEFAULT_WAVEFORM_LISTENING_STYLE = WAVEFORM_LISTENING_HEX_DOT_SCOPE;

    private static final String DYNAMIC_CONFIG_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerDynamicConfig";
    private static final String AT_MENTION_STORE_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerAtMentionStore";
    private static final String HIDDEN_FLAG_RUNTIME_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerHiddenFlagOverrideRuntime";
    private static final String FLAG_RUNTIME_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerFlagRuntime";
    private static final String ROW_SWIPE_RUNTIME_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerRowSwipeRuntime";
    private static final String BLUETOOTH_AUDIO_RUNTIME_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerBluetoothAudioRuntime";
    private static final String MUSE_STATS_BRIDGE_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerMuseStatsBridge";
    private static final String PER_APP_AUTOCORRECT_RUNTIME_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerPerAppAutocorrectRuntime";
    private static final java.util.regex.Pattern VALID_PACKAGE_NAME =
            java.util.regex.Pattern.compile("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$");

    private GboardRamblerKeyboardPrefs() {
    }

    public static SharedPreferences preferencesOrNull(Context context) {
        return sharedPreferencesOrNull(context, PREF_FILE);
    }

    public static SharedPreferences waveformPreferencesOrNull(Context context) {
        return sharedPreferencesOrNull(context, WAVEFORM_PREF_FILE);
    }

    private static SharedPreferences sharedPreferencesOrNull(Context context, String prefFile) {
        if (context == null || prefFile == null || prefFile.isEmpty()) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        try {
            return base.getSharedPreferences(prefFile, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext()
                        .getSharedPreferences(prefFile, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open Rambler preferences: " + prefFile, throwable);
            return null;
        }
    }

    public static boolean isAmoledFeatureAvailable() {
        return readDynamicConfigFlag("FEATURE_AMOLED_DARK_KEYBOARD", true);
    }

    public static boolean isClipboardReorderAvailable() {
        return readDynamicConfigFlag("FEATURE_CLIPBOARD_REORDER", true);
    }

    public static boolean isRowSwipeUndoAvailable() {
        return readDynamicConfigFlag("FEATURE_ROW_SWIPE_UNDO", true);
    }

    public static boolean isUnlimitedUndoAvailable() {
        return readDynamicConfigFlag("FEATURE_UNLIMITED_UNDO", true);
    }

    public static boolean isUnlimitedTranslateAvailable() {
        return readDynamicConfigFlag("FEATURE_UNLIMITED_TRANSLATE", true);
    }

    public static boolean isSpellCheckerChipsAvailable() {
        return readDynamicConfigFlag("FEATURE_SPELL_CHECKER_CHIPS", true);
    }

    public static boolean isAtMentionFeatureAvailable() {
        return readDynamicConfigFlag("FEATURE_AT_MENTION_SUGGESTIONS", true);
    }

    public static boolean isHiddenFlagsAvailable() {
        return readDynamicConfigFlag("FEATURE_HIDDEN_FLAGS", true)
                || readDynamicConfigFlag("FEATURE_RAMBLER_EXTRAS", true);
    }

    public static boolean isVoiceOrbFeatureAvailable() {
        return readDynamicConfigFlag("FEATURE_VOICE_ORB", true)
                || readDynamicConfigFlag("FEATURE_PRODUCTIVITY_TOOLS", true);
    }

    public static boolean isWaveformFeatureAvailable() {
        return readDynamicConfigFlag("FEATURE_WAVEFORM", true);
    }

    public static boolean isCustomInstructionsAvailable() {
        return readDynamicConfigFlag("FEATURE_CUSTOM_INSTRUCTIONS", true);
    }

    public static boolean isPerAppAutocorrectAvailable() {
        return readDynamicConfigFlag("FEATURE_PER_APP_AUTOCORRECT", true);
    }

    public static boolean isRamblerEnhancementsAvailable() {
        try {
            Class<?> configClass = Class.forName(DYNAMIC_CONFIG_CLASS);
            for (Field field : configClass.getFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        && field.getType() == boolean.class
                        && field.getName().startsWith("FEATURE_")
                        && field.getBoolean(null)) {
                    return true;
                }
            }
            return false;
        } catch (ClassNotFoundException absent) {
            return true;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static Intent buildRamblerSectionIntent(Context ctx, String section) {
        return buildRamblerSectionIntent(ctx, section, false);
    }

    public static Intent buildRamblerSectionIntent(
            Context ctx, String section, boolean openManager) {
        Intent intent = new Intent(ACTION_OPEN_RAMBLER_SETTINGS);
        if (ctx != null) {
            String pkg = ctx.getPackageName();
            if (pkg != null && !pkg.isEmpty()) {
                intent.setPackage(pkg);
                intent.setClassName(pkg, RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS);
            }
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
        }
        intent.putExtra(EXTRA_RAMBLER_SECTION, section == null ? "" : section);
        if (openManager) {
            intent.putExtra(EXTRA_OPEN_MANAGER, true);
        }
        return intent;
    }

    public static boolean openRamblerSection(Context ctx, String section) {
        return openRamblerSection(ctx, section, false);
    }

    public static boolean openRamblerSection(Context ctx, String section, boolean openManager) {
        if (ctx == null) {
            return false;
        }
        try {
            ctx.startActivity(buildRamblerSectionIntent(ctx, section, openManager));
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to open Rambler settings section: " + section, err);
            return false;
        }
    }

    public static boolean readAmoledDarkKeyboardEnabled(Context context) {
        return readBoolean(context, PREF_KEY_AMOLED_DARK_KEYBOARD, DEFAULT_AMOLED_DARK_KEYBOARD);
    }

    public static boolean writeAmoledDarkKeyboardEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_AMOLED_DARK_KEYBOARD, enabled);
    }

    public static boolean readClipboardDragReorderEnabled(Context context) {
        return readBoolean(context, PREF_KEY_CLIPBOARD_DRAG_REORDER, DEFAULT_CLIPBOARD_DRAG_REORDER);
    }

    public static boolean writeClipboardDragReorderEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_KEY_CLIPBOARD_DRAG_REORDER, enabled);
    }

    public static boolean readRowSwipeUndoEnabled(Context context) {
        return readBoolean(context, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, DEFAULT_ROW_SWIPE_UNDO_ENABLED);
    }

    public static boolean writeRowSwipeUndoEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, enabled);
        invalidateRowSwipeCacheSafely();
        return saved;
    }

    public static String readRowSwipeUndoMode(Context context) {
        String raw = readString(context, PREF_KEY_ROW_SWIPE_UNDO_MODE, DEFAULT_ROW_SWIPE_UNDO_MODE);
        return ROW_SWIPE_MODE_DELETE_WORD.equals(raw)
                ? ROW_SWIPE_MODE_DELETE_WORD
                : ROW_SWIPE_MODE_UNDO_REDO;
    }

    public static boolean writeRowSwipeUndoMode(Context context, String mode) {
        String normalized = ROW_SWIPE_MODE_DELETE_WORD.equals(mode)
                ? ROW_SWIPE_MODE_DELETE_WORD
                : ROW_SWIPE_MODE_UNDO_REDO;
        boolean saved = writeString(context, PREF_KEY_ROW_SWIPE_UNDO_MODE, normalized);
        invalidateRowSwipeCacheSafely();
        return saved;
    }

    public static String readRowSwipeUndoRows(Context context) {
        String raw = readString(context, PREF_KEY_ROW_SWIPE_UNDO_ROWS, DEFAULT_ROW_SWIPE_UNDO_ROWS);
        if (ROW_SWIPE_ROWS_SECOND_ONLY.equals(raw)) {
            return ROW_SWIPE_ROWS_SECOND_ONLY;
        }
        if (ROW_SWIPE_ROWS_THIRD_ONLY.equals(raw)) {
            return ROW_SWIPE_ROWS_THIRD_ONLY;
        }
        return ROW_SWIPE_ROWS_BOTH;
    }

    public static boolean writeRowSwipeUndoRows(Context context, String rows) {
        String normalized;
        if (ROW_SWIPE_ROWS_SECOND_ONLY.equals(rows)) {
            normalized = ROW_SWIPE_ROWS_SECOND_ONLY;
        } else if (ROW_SWIPE_ROWS_THIRD_ONLY.equals(rows)) {
            normalized = ROW_SWIPE_ROWS_THIRD_ONLY;
        } else {
            normalized = ROW_SWIPE_ROWS_BOTH;
        }
        boolean saved = writeString(context, PREF_KEY_ROW_SWIPE_UNDO_ROWS, normalized);
        invalidateRowSwipeCacheSafely();
        return saved;
    }

    public static boolean readSpacebarSwipeLanguageEnabled(Context context) {
        return readBoolean(
                context, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, DEFAULT_SPACEBAR_SWIPE_LANGUAGE);
    }

    public static boolean writeSpacebarSwipeLanguageEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, enabled);
        invalidateRowSwipeCacheSafely();
        return saved;
    }

    public static String readSpacebarSwipeLanguageDirection(Context context) {
        String raw = readString(
                context,
                PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION,
                DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION);
        return SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(raw)
                ? SPACEBAR_SWIPE_DIR_LEFT_NEXT
                : SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
    }

    public static boolean writeSpacebarSwipeLanguageDirection(Context context, String direction) {
        String normalized = SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(direction)
                ? SPACEBAR_SWIPE_DIR_LEFT_NEXT
                : SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
        boolean saved = writeString(
                context, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION, normalized);
        invalidateRowSwipeCacheSafely();
        return saved;
    }

    public static String readBluetoothAudioMode(Context context) {
        String raw = readString(
                context, PREF_KEY_BLUETOOTH_AUDIO_MODE, DEFAULT_BLUETOOTH_AUDIO_MODE);
        if (BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(raw)) {
            return BLUETOOTH_AUDIO_MODE_EARBUDS_FAST;
        }
        if (BLUETOOTH_AUDIO_MODE_STOCK.equals(raw)) {
            return BLUETOOTH_AUDIO_MODE_STOCK;
        }
        return BLUETOOTH_AUDIO_MODE_PHONE_MIC;
    }

    public static boolean writeBluetoothAudioMode(Context context, String mode) {
        String normalized;
        if (BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode)) {
            normalized = BLUETOOTH_AUDIO_MODE_EARBUDS_FAST;
        } else if (BLUETOOTH_AUDIO_MODE_STOCK.equals(mode)) {
            normalized = BLUETOOTH_AUDIO_MODE_STOCK;
        } else {
            normalized = BLUETOOTH_AUDIO_MODE_PHONE_MIC;
        }
        boolean saved = writeString(context, PREF_KEY_BLUETOOTH_AUDIO_MODE, normalized);
        if (!BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(normalized)) {
            flushBluetoothClearSafely();
        }
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static int readBluetoothScoKeepWarmSec(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null || !prefs.contains(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC)) {
            return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
        }
        try {
            int val = prefs.getInt(
                    PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC, DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC);
            if (val <= 0) {
                return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
            }
            return Math.max(10, Math.min(120, val));
        } catch (Throwable ignored) {
            return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
        }
    }

    public static boolean writeBluetoothScoKeepWarmSec(Context context, int seconds) {
        int clamped = seconds <= 0 ? DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC
                : Math.max(10, Math.min(120, seconds));
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit()
                    .putInt(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC, clamped)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist Bluetooth SCO keep-warm seconds", err);
            return false;
        }
    }

    public static String readBluetoothAudioBadge(Context context) {
        String mode = readBluetoothAudioMode(context);
        if (BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode)) {
            return "Earbuds";
        }
        if (BLUETOOTH_AUDIO_MODE_STOCK.equals(mode)) {
            return "Stock";
        }
        return "0ms";
    }

    public static String readCustomInstructionsBadge(Context context) {
        if (context != null) {
            try {
                Class<?> bridge = Class.forName(MUSE_STATS_BRIDGE_CLASS);
                java.lang.reflect.Method m =
                        bridge.getMethod("readCustomInstruction", Context.class);
                Object res = m.invoke(null, context);
                if (res instanceof String && !((String) res).trim().isEmpty()) {
                    return "Active";
                }
            } catch (Throwable ignored) {
            }
            String fallback = readString(context, PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK, "");
            if (fallback != null && !fallback.trim().isEmpty()) {
                return "Active";
            }
        }
        return "Prompts";
    }

    public static boolean readPerAppAutocorrectEnabled(Context context) {
        return readBoolean(
                context,
                PREF_KEY_PER_APP_AUTOCORRECT_ENABLED,
                DEFAULT_PER_APP_AUTOCORRECT_ENABLED);
    }

    public static boolean writePerAppAutocorrectEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, enabled);
        invalidatePerAppAutocorrectCacheSafely();
        return saved;
    }

    public static String readPerAppAutocorrectMode(Context context) {
        String raw = readString(
                context, PREF_KEY_PER_APP_AUTOCORRECT_MODE, DEFAULT_PER_APP_AUTOCORRECT_MODE);
        if (AUTOCORRECT_MODE_ALLOW_ONLY.equals(raw)) {
            return AUTOCORRECT_MODE_ALLOW_ONLY;
        }
        if (AUTOCORRECT_MODE_FORCE_OFF.equals(raw)) {
            return AUTOCORRECT_MODE_FORCE_OFF;
        }
        return AUTOCORRECT_MODE_DISABLE_SELECTED;
    }

    public static boolean writePerAppAutocorrectMode(Context context, String mode) {
        String normalized;
        if (AUTOCORRECT_MODE_ALLOW_ONLY.equals(mode)) {
            normalized = AUTOCORRECT_MODE_ALLOW_ONLY;
        } else if (AUTOCORRECT_MODE_FORCE_OFF.equals(mode)) {
            normalized = AUTOCORRECT_MODE_FORCE_OFF;
        } else {
            normalized = AUTOCORRECT_MODE_DISABLE_SELECTED;
        }
        boolean saved = writeString(context, PREF_KEY_PER_APP_AUTOCORRECT_MODE, normalized);
        invalidatePerAppAutocorrectCacheSafely();
        return saved;
    }

    public static java.util.Set<String> parsePackageNames(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return java.util.Collections.emptySet();
        }
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<String>();
        for (String token : raw.split("[,;\\s]+")) {
            String trimmed = token == null ? "" : token.trim().toLowerCase(Locale.ROOT);
            if (trimmed.length() >= 3
                    && trimmed.length() <= 128
                    && VALID_PACKAGE_NAME.matcher(trimmed).matches()) {
                out.add(trimmed);
                if (out.size() >= 200) {
                    break;
                }
            }
        }
        return java.util.Collections.unmodifiableSet(out);
    }

    public static java.util.Set<String> readPerAppAutocorrectPackages(Context context) {
        return parsePackageNames(readString(context, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, ""));
    }

    public static boolean writePerAppAutocorrectPackages(
            Context context, java.util.Set<String> packages) {
        StringBuilder sb = new StringBuilder();
        if (packages != null) {
            int count = 0;
            for (String raw : packages) {
                String trimmed = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
                if (trimmed.length() >= 3
                        && trimmed.length() <= 128
                        && VALID_PACKAGE_NAME.matcher(trimmed).matches()) {
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(trimmed);
                    count++;
                    if (count >= 200) {
                        break;
                    }
                }
            }
        }
        boolean saved = writeString(context, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, sb.toString());
        invalidatePerAppAutocorrectCacheSafely();
        return saved;
    }

    public static boolean readPerAppAutocorrectIntentsEnabled(Context context) {
        return readBoolean(
                context,
                PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED,
                DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED);
    }

    public static boolean writePerAppAutocorrectIntentsEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(
                context, PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED, enabled);
        invalidatePerAppAutocorrectCacheSafely();
        syncPerAppAutocorrectReceiverSafely(context);
        return saved;
    }

    public static boolean readUnlimitedUndoEnabled(Context context) {
        return readBoolean(context, PREF_KEY_UNLIMITED_UNDO_ENABLED, DEFAULT_UNLIMITED_UNDO_ENABLED);
    }

    public static boolean writeUnlimitedUndoEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_UNLIMITED_UNDO_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readProactiveUndoEnabled(Context context) {
        return readBoolean(context, PREF_KEY_PROACTIVE_UNDO_ENABLED, DEFAULT_PROACTIVE_UNDO_ENABLED);
    }

    public static boolean writeProactiveUndoEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_PROACTIVE_UNDO_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readFrequentEmojisEnabled(Context context) {
        return readBoolean(context, PREF_KEY_FREQUENT_EMOJIS_ENABLED, DEFAULT_FREQUENT_EMOJIS_ENABLED);
    }

    public static boolean writeFrequentEmojisEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_FREQUENT_EMOJIS_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readEmojiKitchenBrowseEnabled(Context context) {
        return readBoolean(
                context, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED);
    }

    public static boolean writeEmojiKitchenBrowseEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readUnlimitedTranslateEnabled(Context context) {
        return readBoolean(
                context, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, DEFAULT_UNLIMITED_TRANSLATE_ENABLED);
    }

    public static boolean writeUnlimitedTranslateEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readSpellCheckerChipsEnabled(Context context) {
        return readBoolean(
                context, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, DEFAULT_SPELL_CHECKER_CHIPS_ENABLED);
    }

    public static boolean writeSpellCheckerChipsEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readGoogleSansFlexEnabled(Context context) {
        return readBoolean(context, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, DEFAULT_GOOGLE_SANS_FLEX_ENABLED);
    }

    public static boolean writeGoogleSansFlexEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readAtMentionsEnabled(Context context) {
        return readBoolean(context, PREF_KEY_AT_MENTIONS_ENABLED, DEFAULT_AT_MENTIONS_ENABLED);
    }

    public static boolean writeAtMentionsEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_AT_MENTIONS_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readHashtagsEnabled(Context context) {
        return readBoolean(context, PREF_KEY_HASHTAGS_ENABLED, DEFAULT_HASHTAGS_ENABLED);
    }

    public static boolean writeHashtagsEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_HASHTAGS_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readStripMacrosEnabled(Context context) {
        return readBoolean(context, PREF_KEY_STRIP_MACROS_ENABLED, DEFAULT_STRIP_MACROS_ENABLED);
    }

    public static boolean writeStripMacrosEnabled(Context context, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_KEY_STRIP_MACROS_ENABLED, enabled);
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    public static boolean readFloatingVoiceToolbarEnabled(Context context) {
        return readBoolean(
                context,
                PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED,
                DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED);
    }

    public static boolean readFloatingToolbarShrunk(Context context) {
        return readBoolean(
                context,
                PREF_KEY_FLOATING_TOOLBAR_SHRUNK,
                DEFAULT_FLOATING_TOOLBAR_SHRUNK);
    }

    public static String readFloatingToolbarOrientation(Context context) {
        String raw = readString(
                context,
                PREF_KEY_FLOATING_TOOLBAR_ORIENTATION,
                DEFAULT_FLOATING_TOOLBAR_ORIENTATION);
        if (raw != null && FLOATING_ORIENTATION_HORIZONTAL.equalsIgnoreCase(raw.trim())) {
            return FLOATING_ORIENTATION_HORIZONTAL;
        }
        return FLOATING_ORIENTATION_VERTICAL;
    }

    public static String readFloatingVoiceToolbarBadge(Context context) {
        if (!readFloatingVoiceToolbarEnabled(context)) {
            return "Off";
        }
        if (readFloatingToolbarShrunk(context)) {
            return "Orb";
        }
        return FLOATING_ORIENTATION_HORIZONTAL.equals(readFloatingToolbarOrientation(context))
                ? "Horizontal"
                : "Vertical";
    }

    public static String readWaveformListeningStyle(Context context) {
        SharedPreferences prefs = waveformPreferencesOrNull(context);
        if (prefs == null || !prefs.contains(PREF_KEY_WAVEFORM_LISTENING_STYLE)) {
            return DEFAULT_WAVEFORM_LISTENING_STYLE;
        }
        String raw = null;
        try {
            raw = prefs.getString(PREF_KEY_WAVEFORM_LISTENING_STYLE, null);
        } catch (ClassCastException wrongType) {
            try {
                Object value = prefs.getAll().get(PREF_KEY_WAVEFORM_LISTENING_STYLE);
                if (value instanceof String) {
                    raw = (String) value;
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
        if (raw == null) {
            return DEFAULT_WAVEFORM_LISTENING_STYLE;
        }
        String trimmed = raw.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? DEFAULT_WAVEFORM_LISTENING_STYLE : trimmed;
    }

    public static String readWaveformBadge(Context context) {
        String style = readWaveformListeningStyle(context);
        if (style.startsWith("matrix_")) {
            return "Matrix";
        }
        if (style.startsWith("plasma_")) {
            return "Plasma";
        }
        if (style.startsWith("sphere_")) {
            return "3D Sphere";
        }
        switch (style) {
            case WAVEFORM_LISTENING_HEX_DOT_SCOPE:
                return "Dot Scope";
            case WAVEFORM_LISTENING_HEX_ANDROID_WAVE:
                return "Dot Wave";
            case WAVEFORM_LISTENING_LIQUID_RIBBON:
                return "Liquid";
            case WAVEFORM_LISTENING_SPECTRUM_BARS:
                return "Spectrum";
            case WAVEFORM_LISTENING_AURORA_WAVE:
                return "Aurora";
            case WAVEFORM_LISTENING_VOICE_FILAMENT:
                return "Filament";
            case WAVEFORM_LISTENING_PARTICLE_STREAM:
                return "Particles";
            case WAVEFORM_LISTENING_PERPLEXITY_SONAR:
                return "Perplexity";
            case WAVEFORM_LISTENING_CLAUDE_SPARK:
                return "Claude";
            case WAVEFORM_LISTENING_GEMINI_STARLIGHT:
                return "Gemini";
            case WAVEFORM_LISTENING_SIRI_AURA:
                return "Siri Aura";
            case WAVEFORM_LISTENING_LIQUID_GLASS:
                return "Liquid Glass";
            case WAVEFORM_LISTENING_STOCK:
                return "Stock";
            case WAVEFORM_LISTENING_STOCK_GRADIENT:
                return "Gradient";
            default:
                return "Custom";
        }
    }

    public static int readAtMentionCount(Context context) {
        java.util.List<?> entries = readAtMentionEntriesSafely(context);
        return entries == null ? 0 : entries.size();
    }

    public static String readAtMentionPreview(Context context, int maxItems) {
        java.util.List<?> entries = readAtMentionEntriesSafely(context);
        if (entries == null || entries.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(entries.size(), Math.max(1, maxItems));
        for (int i = 0; i < limit; i++) {
            Object entry = entries.get(i);
            if (entry == null) {
                continue;
            }
            try {
                Field tokenField = entry.getClass().getField("token");
                Object token = tokenField.get(entry);
                if (token != null) {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(token.toString());
                }
            } catch (Throwable ignored) {
            }
        }
        if (entries.size() > limit) {
            sb.append(", …");
        }
        return sb.toString();
    }

    public static int addAtMentionTokens(Context context, String rawText) {
        if (context == null || rawText == null || rawText.trim().isEmpty()) {
            return 0;
        }
        try {
            Class<?> storeClass = Class.forName(AT_MENTION_STORE_CLASS);
            java.lang.reflect.Method method = storeClass.getMethod(
                    "recordManualTokensFromText", Context.class, CharSequence.class);
            Object result = method.invoke(null, context, rawText);
            return result instanceof Integer ? (Integer) result : 0;
        } catch (Throwable err) {
            logWarningSafely("Failed to add @mention tokens", err);
            return 0;
        }
    }

    public static void clearAtMentions(Context context) {
        if (context == null) {
            return;
        }
        try {
            Class<?> storeClass = Class.forName(AT_MENTION_STORE_CLASS);
            java.lang.reflect.Method method = storeClass.getMethod("clearAll", Context.class);
            method.invoke(null, context);
        } catch (Throwable err) {
            logWarningSafely("Failed to clear @mentions", err);
        }
    }

    public static boolean readHiddenFlagOverride(Context context, String flagName, boolean fallback) {
        return readBoolean(context, PREF_PREFIX_HIDDEN_FLAG + flagName, fallback);
    }

    public static boolean writeHiddenFlagOverride(Context context, String flagName, boolean enabled) {
        boolean saved = writeBoolean(context, PREF_PREFIX_HIDDEN_FLAG + flagName, enabled);
        try {
            Class<?> runtimeClass = Class.forName(HIDDEN_FLAG_RUNTIME_CLASS);
            java.lang.reflect.Method method = runtimeClass.getMethod(
                    "setEnabled", Context.class, String.class, boolean.class);
            method.invoke(null, context, flagName, enabled);
        } catch (Throwable ignored) {
        }
        refreshRamblerLiveFlagsSafely();
        return saved;
    }

    private static java.util.List<?> readAtMentionEntriesSafely(Context context) {
        if (context == null) {
            return java.util.Collections.emptyList();
        }
        try {
            Class<?> storeClass = Class.forName(AT_MENTION_STORE_CLASS);
            java.lang.reflect.Method method = storeClass.getMethod("readEntries", Context.class);
            Object result = method.invoke(null, context);
            return result instanceof java.util.List<?> ? (java.util.List<?>) result : java.util.Collections.emptyList();
        } catch (Throwable ignored) {
            return java.util.Collections.emptyList();
        }
    }

    private static void refreshRamblerLiveFlagsSafely() {
        try {
            Class<?> runtimeClass = Class.forName(FLAG_RUNTIME_CLASS);
            java.lang.reflect.Method method = runtimeClass.getMethod("refreshLiveFlags");
            method.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void invalidateRowSwipeCacheSafely() {
        try {
            Class<?> runtimeClass = Class.forName(ROW_SWIPE_RUNTIME_CLASS);
            java.lang.reflect.Method method = runtimeClass.getMethod("invalidateSettingsCache");
            method.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void flushBluetoothClearSafely() {
        try {
            Class<?> runtimeClass = Class.forName(BLUETOOTH_AUDIO_RUNTIME_CLASS);
            java.lang.reflect.Method method = runtimeClass.getMethod("flushPendingClearIfAny");
            method.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void invalidatePerAppAutocorrectCacheSafely() {
        try {
            Class<?> runtimeClass = Class.forName(PER_APP_AUTOCORRECT_RUNTIME_CLASS);
            java.lang.reflect.Method method = runtimeClass.getMethod("invalidateCache");
            method.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void syncPerAppAutocorrectReceiverSafely(Context context) {
        if (context == null) {
            return;
        }
        try {
            Class<?> runtimeClass = Class.forName(PER_APP_AUTOCORRECT_RUNTIME_CLASS);
            java.lang.reflect.Method method = runtimeClass.getMethod(
                    "syncAutomationReceiver", Context.class);
            method.invoke(null, context);
        } catch (Throwable ignored) {
        }
    }

    public static boolean readHideLauncherIcon(Context context) {
        if (context != null) {
            try {
                PackageManager pm = context.getPackageManager();
                if (pm != null) {
                    ComponentName cn = new ComponentName(
                            context.getPackageName(), LAUNCHER_ACTIVITY_CLASS);
                    int state = pm.getComponentEnabledSetting(cn);
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                        return true;
                    }
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                        return false;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return readBoolean(context, PREF_KEY_HIDE_LAUNCHER_ICON, DEFAULT_HIDE_LAUNCHER_ICON);
    }

    public static boolean setLauncherIconHidden(Context context, boolean hide) {
        if (context == null) {
            return false;
        }
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) {
                return false;
            }
            ComponentName cn = new ComponentName(
                    context.getPackageName(), LAUNCHER_ACTIVITY_CLASS);
            int newState = hide
                    ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            pm.setComponentEnabledSetting(cn, newState, PackageManager.DONT_KILL_APP);
            writeBoolean(context, PREF_KEY_HIDE_LAUNCHER_ICON, hide);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to update launcher icon visibility", err);
            return false;
        }
    }

    private static boolean readDynamicConfigFlag(String fieldName, boolean fallbackWhenAbsent) {
        try {
            Class<?> configClass = Class.forName(DYNAMIC_CONFIG_CLASS);
            Field field = configClass.getField(fieldName);
            return field.getBoolean(null);
        } catch (ClassNotFoundException absent) {
            return fallbackWhenAbsent;
        } catch (Throwable ignored) {
            return fallbackWhenAbsent;
        }
    }

    private static boolean readBoolean(Context context, String key, boolean fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return fallback;
        }
        try {
            return prefs.contains(key) ? prefs.getBoolean(key, fallback) : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeBoolean(Context context, String key, boolean value) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().putBoolean(key, value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    private static String readString(Context context, String key, String fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return fallback;
        }
        try {
            String value = prefs.getString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeString(Context context, String key, String value) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().putString(key, value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
        }
    }
}
