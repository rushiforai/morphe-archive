package dev.abotmaker.ramblerenhancements;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.UserManager;
import android.provider.Settings;
import android.util.Log;

import org.json.JSONArray;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Direct-Boot-safe standalone SharedPreferences store for Rambler behavior toggles
 * and seeded contact history.
 *
 * <p>Live boolean toggles are synced directly with Gboard's live Preferences store
 * ({@code qvt} Proto Preference v1, backing native {@code SwitchPreferenceCompat} controls
 * injected into Gboard's "Rambler voice typing" screen) with a fallback to Android's default
 * {@code <packageName>_preferences} when {@code qvt} is unavailable (e.g. unit tests).</p>
 */
public final class RamblerEnhancementsSettings {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_FILE = "rambler_enhancements_prefs";
    public static final String GBOARD_PATCHES_PREF_FILE = "gboard_patches_settings";
    public static final String PREF_KEY_RAMBLER_AUTO_STOP_SECONDS = "pref_rambler_auto_stop_seconds";
    public static final int RAMBLER_AUTO_STOP_OFF = 0;
    public static final int MIN_RAMBLER_AUTO_STOP_SECONDS = 1;
    public static final int MAX_RAMBLER_AUTO_STOP_SECONDS = 59;

    public static final String PREF_KEY_USE_DICTIONARY_WORDS = "pref_rambler_use_dictionary_words";
    public static final String PREF_KEY_APPEND_ONLY = "pref_rambler_append_only";
    public static final String PREF_KEY_CURSOR_EDITING_ENABLED = "pref_rambler_cursor_editing_enabled";
    public static final String PREF_KEY_RESELECT_AFTER_EDIT = "pref_rambler_reselect_after_edit";
    public static final String PREF_KEY_SMART_CURSOR_AFTER_EDIT = "pref_rambler_smart_cursor_after_edit";
    public static final String PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO = "pref_rambler_preserve_transcript_on_undo";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_ENABLED = "pref_rambler_per_app_autocorrect_enabled";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_MODE = "pref_rambler_per_app_autocorrect_mode";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES = "pref_rambler_per_app_autocorrect_packages";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED = "pref_rambler_per_app_autocorrect_intents_enabled";
    public static final String PREF_KEY_STRICT_BIASING_GUARD = "pref_rambler_strict_biasing_guard";
    public static final String PREF_KEY_DUAL_STREAM_ARBITRATION = "pref_rambler_dual_stream_arbitration";
    public static final String PREF_KEY_APP_CONTEXT_ENABLED = "pref_rambler_app_context_enabled";
    public static final String PREF_KEY_AUTO_PARALLEL_RETRY = "pref_rambler_auto_parallel_retry";
    public static final String PREF_KEY_MAX_SESSION_SECONDS = "pref_rambler_max_session_seconds";
    public static final String PREF_KEY_STRIP_TRAILING_PERIOD = "pref_rambler_strip_trailing_period";
    public static final String PREF_KEY_VOICE_SEND_ENABLED = "pref_rambler_voice_send_enabled";
    public static final String PREF_KEY_VOICE_SEND_TRIGGERS = "pref_rambler_voice_send_triggers";
    public static final String PREF_KEY_VOICE_SEARCH_ENABLED = "pref_rambler_voice_search_enabled";
    public static final String PREF_KEY_VOICE_SEARCH_TRIGGERS = "pref_rambler_voice_search_triggers";
    public static final String PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD = "pref_rambler_search_strip_trailing_period";
    public static final String PREF_KEY_AUTO_SEARCH_ON_COMMIT = "pref_rambler_auto_search_on_commit";
    public static final String PREF_KEY_AUTO_SEARCH_APPS = "pref_rambler_auto_search_apps_v1";
    public static final String PREF_KEY_HISTORY_ENABLED = "pref_rambler_history_enabled";
    public static final String PREF_KEY_STATS_ENABLED = "pref_rambler_stats_enabled";
    public static final String PREF_KEY_TYPING_BASELINE_WPM = "pref_rambler_typing_baseline_wpm";
    public static final String PREF_KEY_TOOLBAR_BUTTON_ENABLED = "pref_rambler_toolbar_button_enabled";
    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER = "pref_rambler_spacebar_long_press_rambler";
    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_MODE = "pref_rambler_spacebar_long_press_mode";
    public static final String PREF_KEY_DICTATION_HAPTICS_ENABLED = "pref_rambler_dictation_haptics_enabled";
    public static final String PREF_KEY_DICTATION_SOUNDS_ENABLED = "pref_rambler_dictation_sounds_enabled";
    public static final String PREF_KEY_DICTATION_SOUNDS_STYLE = "pref_rambler_dictation_sounds_style";
    public static final String PREF_KEY_DICTATION_SOUNDS_VOLUME = "pref_rambler_dictation_sounds_volume";
    public static final String PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY = "pref_rambler_dictation_sounds_headphones_only";
    public static final String PREF_KEY_SEEDED_CONTACTS = "pref_rambler_contacts_seeded_names";
    public static final String PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE = "pref_rambler_last_native_biasing_override";
    public static final String PREF_KEY_UNLIMITED_UNDO_ENABLED = "pref_rambler_unlimited_undo_enabled";
    public static final String PREF_KEY_PROACTIVE_UNDO_ENABLED = "pref_rambler_proactive_undo_enabled";
    public static final String PREF_KEY_FREQUENT_EMOJIS_ENABLED = "pref_rambler_frequent_emojis_enabled";
    public static final String PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED = "pref_rambler_emoji_kitchen_browse_enabled";
    public static final String PREF_KEY_UNLIMITED_TRANSLATE_ENABLED = "pref_rambler_unlimited_translate_enabled";
    public static final String PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED = "pref_rambler_spell_checker_chips_enabled";
    public static final String PREF_KEY_GOOGLE_SANS_FLEX_ENABLED = "pref_rambler_google_sans_flex_enabled";
    public static final String PREF_KEY_AMOLED_DARK_KEYBOARD = "pref_rambler_amoled_dark_keyboard";
    public static final String PREF_KEY_CLIPBOARD_DRAG_REORDER = "pref_rambler_clipboard_drag_reorder";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ENABLED = "pref_rambler_row_swipe_undo_enabled";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_MODE = "pref_rambler_row_swipe_undo_mode";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ROWS = "pref_rambler_row_swipe_undo_rows";
    public static final String PREF_KEY_SPACEBAR_SWIPE_LANGUAGE = "pref_rambler_spacebar_swipe_language";
    public static final String PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION = "pref_rambler_spacebar_swipe_language_direction";
    public static final String PREF_KEY_BLUETOOTH_AUDIO_MODE = "pref_rambler_bluetooth_audio_mode";
    public static final String PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC = "pref_rambler_bluetooth_sco_keep_warm_sec";
    public static final String PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK = "pref_rambler_custom_instruction_fallback_ce";
    public static final String PREF_KEY_UPDATE_API_ETAG = "pref_rambler_update_api_etag";
    public static final String PREF_KEY_VOICE_TYPING_MODE = "pref_rambler_voice_typing_mode";
    public static final String VOICE_MODE_RAMBLER_PLUS = "rambler_plus";
    public static final String VOICE_MODE_STANDARD = "standard";
    public static final String VOICE_MODE_OFFLINE = "offline";
    /**
     * Public availability gate for Offline Voice mode. Kept {@code false} until every
     * offline component passes device verification; developers with Android Developer Options
     * enabled may still unlock preview mode locally via the 15-tap unlock gesture.
     */
    public static final String PREF_KEY_OFFLINE_VOICE_DEV_UNLOCKED =
            "pref_rambler_offline_voice_dev_unlocked";
    public static final boolean OFFLINE_VOICE_MODE_PUBLIC = false;
    private static volatile Boolean offlineVoiceEnabledOverrideForTesting;
    private static volatile Boolean developerOptionsEnabledOverrideForTesting;

    public static boolean isOfflineVoicePubliclyAvailable() {
        Boolean override = offlineVoiceEnabledOverrideForTesting;
        return override != null ? override : OFFLINE_VOICE_MODE_PUBLIC;
    }

    static void setOfflineVoiceEnabledForTesting(Boolean enabled) {
        offlineVoiceEnabledOverrideForTesting = enabled;
    }

    static void setDeveloperOptionsEnabledForTesting(Boolean enabled) {
        developerOptionsEnabledOverrideForTesting = enabled;
    }

    public static boolean isAndroidDeveloperOptionsEnabled(Context ctx) {
        Boolean override = developerOptionsEnabledOverrideForTesting;
        if (override != null) {
            return override;
        }
        if (ctx == null) {
            return false;
        }
        try {
            return Settings.Global.getInt(
                    ctx.getContentResolver(),
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                    0) != 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isOfflineVoiceDevUnlocked(Context ctx) {
        return ctx != null
                && isAndroidDeveloperOptionsEnabled(ctx)
                && getBool(ctx, PREF_KEY_OFFLINE_VOICE_DEV_UNLOCKED, false);
    }

    public static boolean writeOfflineVoiceDevUnlocked(Context ctx, boolean unlocked) {
        if (ctx == null) {
            return false;
        }
        boolean ok = putBool(ctx, PREF_KEY_OFFLINE_VOICE_DEV_UNLOCKED, unlocked);
        if (!unlocked && !isOfflineVoicePubliclyAvailable()) {
            String raw = readRawVoiceTypingModeOrNull(ctx);
            if (raw != null) {
                String trimmed = raw.trim().toLowerCase(Locale.US);
                if (VOICE_MODE_OFFLINE.equals(trimmed) || "hex".equals(trimmed)) {
                    writeVoiceTypingMode(ctx, VOICE_MODE_RAMBLER_PLUS);
                }
            }
        }
        return ok;
    }

    public static boolean isOfflineVoiceAvailable(Context ctx) {
        return isOfflineVoicePubliclyAvailable() || isOfflineVoiceDevUnlocked(ctx);
    }
    public static final String PREF_KEY_UPDATE_CACHED_JSON = "pref_rambler_update_cached_json";
    public static final String PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS = "pref_rambler_update_rate_limit_reset_ms";
    public static final String PREF_KEY_HIDE_LAUNCHER_ICON = "pref_rambler_hide_launcher_icon";
    public static final String PREF_KEY_AUTO_CHECK_UPDATES = "pref_rambler_auto_check_updates";
    public static final String PREF_KEY_LAST_UPDATE_CHECK_MS = "pref_rambler_last_update_check_ms";
    public static final String PREF_KEY_LATEST_SEEN_TAG = "pref_rambler_latest_seen_tag";
    public static final String PREF_KEY_AUTO_LEARN_FIXES = "pref_rambler_auto_learn_fixes";
    public static final String PREF_KEY_AUTO_LEARN_TOAST = "pref_rambler_auto_learn_toast";
    public static final String PREF_KEY_AUTO_PUNCTUATION_ENABLED = "pref_rambler_auto_punctuation_enabled";
    public static final String PREF_KEY_AUTO_PUNCTUATION_MODE = "pref_rambler_auto_punctuation_mode";
    public static final String PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED = "pref_rambler_spoken_edit_commands_enabled";
    public static final String PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES = "pref_rambler_spoken_edit_bangla_aliases";
    public static final String PREF_KEY_BANGLA_ITN_ENABLED = "pref_rambler_bangla_itn_enabled";
    public static final String PREF_KEY_NATIVE_VOICE_TOOLBAR = "rambler_native_voice_toolbar_enabled";
    public static final String PREF_KEY_AUTO_COLLAPSE_ON_MIC = "rambler_auto_collapse_on_mic";
    public static final String PREF_KEY_DIRECT_TO_VOICE_TOOLBAR = "rambler_direct_to_voice_toolbar";
    public static final String PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED = "pref_rambler_floating_voice_toolbar_enabled";
    public static final String PREF_KEY_FLOATING_TOOLBAR_ORIENTATION = "pref_rambler_floating_toolbar_orientation";
    public static final String PREF_KEY_FLOATING_TOOLBAR_SHRUNK = "pref_rambler_floating_toolbar_shrunk";
    public static final String PREF_KEY_FLOATING_TOOLBAR_AUTO_START = "pref_rambler_floating_toolbar_auto_start";
    public static final String PREF_KEY_FLOATING_TOOLBAR_X_FRAC = "pref_rambler_floating_toolbar_x_frac";
    public static final String PREF_KEY_FLOATING_TOOLBAR_Y_FRAC = "pref_rambler_floating_toolbar_y_frac";
    public static final String PREF_KEY_FLOATING_ORB_X_FRAC = "pref_rambler_floating_orb_x_frac";
    public static final String PREF_KEY_FLOATING_ORB_Y_FRAC = "pref_rambler_floating_orb_y_frac";
    public static final String PREF_KEY_FLOATING_ORB_HINT_SHOWN = "pref_rambler_floating_orb_hint_shown";
    public static final String PREF_KEY_ORB_BACKSPACE_CHIP_MODE = "pref_rambler_orb_backspace_chip_mode";
    public static final String PREF_KEY_RADIAL_WHEEL_QUICK_ACTIONS = "pref_rambler_radial_wheel_quick_actions";
    public static final String PREF_KEY_VOICE_CONTROL_COMMANDS = "pref_rambler_voice_control_commands";
    public static final String PREF_KEY_ORB_SEND_CHIP_ENABLED = "pref_rambler_orb_send_chip_enabled";
    public static final String PREF_KEY_ORB_IDLE_DIM_ENABLED = "pref_rambler_orb_idle_dim_enabled";
    public static final String PREF_KEY_ORB_EDGE_SNAP_ENABLED = "pref_rambler_orb_edge_snap_enabled";
    public static final String PREF_KEY_ORB_SIDE_DOCK_ENABLED = "pref_rambler_orb_side_dock_enabled";
    public static final String PREF_KEY_ORB_IDLE_DIM_ALPHA = "pref_rambler_orb_idle_dim_alpha";
    public static final String PREF_KEY_FLOATING_TOOLBAR_BUTTON_ORDER = "pref_rambler_floating_toolbar_button_order";
    public static final String PREF_KEY_ORB_SETTINGS_TARGET = "pref_rambler_orb_settings_target";
    public static final String PREF_KEY_BYOK_CLEANUP_ENABLED = "pref_rambler_byok_cleanup_enabled";
    public static final String PREF_KEY_BYOK_PROVIDER = "pref_rambler_byok_provider";
    public static final String PREF_KEY_BYOK_MODEL = "pref_rambler_byok_model";
    public static final String PREF_KEY_BYOK_ENDPOINT = "pref_rambler_byok_endpoint";
    public static final String PREF_KEY_BYOK_TIMEOUT_MS = "pref_rambler_byok_timeout_ms";
    public static final String PREF_KEY_BYOK_API_KEY = "pref_rambler_byok_api_key_ce";
    public static final String PREF_KEY_DIRECT_ASR_ENABLED = "pref_rambler_direct_asr_enabled";
    public static final String PREF_KEY_DIRECT_ASR_MODE = "pref_rambler_direct_asr_mode";
    public static final String PREF_KEY_DIRECT_ASR_MODEL = "pref_rambler_direct_asr_model";
    public static final String PREF_KEY_DIRECT_ASR_ENDPOINT = "pref_rambler_direct_asr_endpoint";
    public static final String PREF_KEY_DIRECT_ASR_PACK_ID = "pref_rambler_direct_asr_pack_id";
    public static final String PREF_KEY_DIRECT_ASR_API_KEY = "pref_rambler_direct_asr_api_key_ce";
    public static final String PREF_KEY_V3801_DEFAULTS_MIGRATED = "pref_rambler_v3801_defaults_migrated";
    public static final String PREF_KEY_V3901_DEFAULTS_MIGRATED = "pref_rambler_v3901_defaults_migrated";
    public static final String PREF_KEY_V4010_DEFAULTS_MIGRATED = "pref_rambler_v4010_defaults_migrated";
    public static final String LAUNCHER_ACTIVITY_CLASS =
            "com.google.android.libraries.inputmethod.launcher.LauncherActivity";

    private static final String[] LIVE_TOGGLE_KEYS = {
        PREF_KEY_USE_DICTIONARY_WORDS, PREF_KEY_APPEND_ONLY, PREF_KEY_CURSOR_EDITING_ENABLED,
        PREF_KEY_RESELECT_AFTER_EDIT, PREF_KEY_SMART_CURSOR_AFTER_EDIT, PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO,
        PREF_KEY_APP_CONTEXT_ENABLED, PREF_KEY_AUTO_PARALLEL_RETRY, PREF_KEY_NATIVE_VOICE_TOOLBAR,
        PREF_KEY_AUTO_COLLAPSE_ON_MIC, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR
    };
    private static final Set<String> LIVE_TOGGLE_SET =
            Collections.unmodifiableSet(new HashSet<>(Arrays.asList(LIVE_TOGGLE_KEYS)));

    public static final boolean DEFAULT_USE_DICTIONARY_WORDS = true;
    public static final boolean DEFAULT_APPEND_ONLY = false;
    public static final boolean DEFAULT_CURSOR_EDITING_ENABLED = true;
    public static final boolean DEFAULT_RESELECT_AFTER_EDIT = false;
    public static final boolean DEFAULT_SMART_CURSOR_AFTER_EDIT = true;
    public static final boolean DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO = true;
    public static final boolean DEFAULT_PER_APP_AUTOCORRECT_ENABLED = false;
    public static final String AUTOCORRECT_MODE_DISABLE_SELECTED = "disable_selected";
    public static final String AUTOCORRECT_MODE_ALLOW_ONLY = "allow_only";
    public static final String AUTOCORRECT_MODE_FORCE_OFF = "force_off";
    public static final String DEFAULT_PER_APP_AUTOCORRECT_MODE = AUTOCORRECT_MODE_DISABLE_SELECTED;
    public static final boolean DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED = false;
    public static final boolean DEFAULT_APP_CONTEXT_ENABLED = true;
    public static final boolean DEFAULT_AUTO_PARALLEL_RETRY = false;
    public static final int DEFAULT_MAX_SESSION_SECONDS = 0;
    public static final int MIN_CUSTOM_SESSION_SECONDS = 30;
    public static final int MAX_CUSTOM_SESSION_SECONDS = 3600;
    public static final boolean DEFAULT_STRIP_TRAILING_PERIOD = false;
    public static final boolean DEFAULT_VOICE_SEND_ENABLED = false;
    public static final String DEFAULT_VOICE_SEND_TRIGGERS = "hit send, send it";
    public static final boolean DEFAULT_VOICE_SEARCH_ENABLED = false;
    public static final String DEFAULT_VOICE_SEARCH_TRIGGERS = "hit search, search it";
    public static final boolean DEFAULT_SEARCH_STRIP_TRAILING_PERIOD = true;
    public static final boolean DEFAULT_AUTO_SEARCH_ON_COMMIT = false;
    public static final boolean DEFAULT_HISTORY_ENABLED = true;
    public static final boolean DEFAULT_STATS_ENABLED = true;
    public static final int DEFAULT_TYPING_BASELINE_WPM = 40;
    public static final int MIN_TYPING_BASELINE_WPM = 15;
    public static final int MAX_TYPING_BASELINE_WPM = 120;
    public static final boolean DEFAULT_TOOLBAR_BUTTON_ENABLED = true;
    public static final boolean DEFAULT_SPACEBAR_LONG_PRESS_RAMBLER = true;
    public static final String SPACEBAR_MODE_HYBRID = "hybrid";
    public static final String SPACEBAR_MODE_HOLD = "hold";
    public static final String SPACEBAR_MODE_TOGGLE = "toggle";
    public static final String DEFAULT_SPACEBAR_LONG_PRESS_MODE = SPACEBAR_MODE_HYBRID;
    public static final boolean DEFAULT_DICTATION_HAPTICS_ENABLED = false;
    public static final boolean DEFAULT_DICTATION_SOUNDS_ENABLED = false;
    public static final String SOUND_STYLE_SOFT = "soft";
    public static final String SOUND_STYLE_CLICK = "click";
    public static final String SOUND_STYLE_WOOD = "wood";
    public static final String SOUND_STYLE_THOCK = "thock";
    public static final String SOUND_STYLE_CLASSIC = "classic";
    public static final String DEFAULT_DICTATION_SOUNDS_STYLE = SOUND_STYLE_SOFT;
    public static final String SOUND_VOLUME_SUBTLE = "subtle";
    public static final String SOUND_VOLUME_MEDIUM = "medium";
    public static final String SOUND_VOLUME_LOUD = "loud";
    public static final String DEFAULT_DICTATION_SOUNDS_VOLUME = SOUND_VOLUME_SUBTLE;
    public static final boolean DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY = false;
    public static final boolean DEFAULT_STRICT_BIASING_GUARD = true;
    public static final boolean DEFAULT_DUAL_STREAM_ARBITRATION = false;
    public static final boolean DEFAULT_UNLIMITED_UNDO_ENABLED = true;
    public static final boolean DEFAULT_PROACTIVE_UNDO_ENABLED = false;
    public static final boolean DEFAULT_FREQUENT_EMOJIS_ENABLED = false;
    public static final boolean DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED = true;
    public static final boolean DEFAULT_UNLIMITED_TRANSLATE_ENABLED = true;
    public static final boolean DEFAULT_SPELL_CHECKER_CHIPS_ENABLED = true;
    public static final boolean DEFAULT_GOOGLE_SANS_FLEX_ENABLED = false;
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
    public static final String DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION = SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
    public static final String BLUETOOTH_AUDIO_MODE_PHONE_MIC = "phone_mic";
    public static final String BLUETOOTH_AUDIO_MODE_EARBUDS_FAST = "earbuds_fast";
    public static final String BLUETOOTH_AUDIO_MODE_STOCK = "stock";
    public static final String DEFAULT_BLUETOOTH_AUDIO_MODE = BLUETOOTH_AUDIO_MODE_PHONE_MIC;
    public static final int DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC = 30;
    public static final int MIN_BLUETOOTH_SCO_KEEP_WARM_SEC = 10;
    public static final int MAX_BLUETOOTH_SCO_KEEP_WARM_SEC = 120;
    public static final boolean DEFAULT_HIDE_LAUNCHER_ICON = false;
    public static final boolean DEFAULT_AUTO_CHECK_UPDATES = true;
    public static final boolean DEFAULT_AUTO_LEARN_FIXES = false;
    public static final boolean DEFAULT_AUTO_LEARN_TOAST = true;
    public static final boolean DEFAULT_AUTO_PUNCTUATION_ENABLED = true;
    public static final String AUTO_PUNCTUATION_MODE_SMART = "smart";
    public static final String AUTO_PUNCTUATION_MODE_DARI_ONLY = "dari_only";
    public static final String AUTO_PUNCTUATION_MODE_OFF = "off";
    public static final String DEFAULT_AUTO_PUNCTUATION_MODE = AUTO_PUNCTUATION_MODE_SMART;
    public static final boolean DEFAULT_SPOKEN_EDIT_COMMANDS_ENABLED = true;
    public static final boolean DEFAULT_SPOKEN_EDIT_BANGLA_ALIASES = true;
    public static final boolean DEFAULT_BANGLA_ITN_ENABLED = true;
    public static final boolean DEFAULT_NATIVE_VOICE_TOOLBAR = false;
    public static final boolean DEFAULT_AUTO_COLLAPSE_ON_MIC = false;
    public static final boolean DEFAULT_DIRECT_TO_VOICE_TOOLBAR = false;
    public static final boolean DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED = true;
    public static final String FLOATING_ORIENTATION_VERTICAL = "vertical";
    public static final String FLOATING_ORIENTATION_HORIZONTAL = "horizontal";
    public static final String DEFAULT_FLOATING_TOOLBAR_ORIENTATION = FLOATING_ORIENTATION_VERTICAL;
    public static final boolean DEFAULT_FLOATING_TOOLBAR_SHRUNK = false;
    public static final boolean DEFAULT_FLOATING_TOOLBAR_AUTO_START = false;
    public static final float DEFAULT_FLOATING_TOOLBAR_X_FRAC = 0.03f;
    public static final float DEFAULT_FLOATING_TOOLBAR_Y_FRAC = 0.45f;
    public static final float DEFAULT_FLOATING_ORB_X_FRAC = -1f;
    public static final float DEFAULT_FLOATING_ORB_Y_FRAC = -1f;
    public static final boolean DEFAULT_FLOATING_ORB_HINT_SHOWN = false;
    public static final String ORB_BACKSPACE_CHIP_SMART = "smart";
    public static final String ORB_BACKSPACE_CHIP_AUTO = "auto";
    public static final String ORB_BACKSPACE_CHIP_ALWAYS = "always";
    public static final String ORB_BACKSPACE_CHIP_OFF = "off";
    public static final String DEFAULT_ORB_BACKSPACE_CHIP_MODE = ORB_BACKSPACE_CHIP_AUTO;
    public static final boolean DEFAULT_ORB_SEND_CHIP_ENABLED = true;
    public static final boolean DEFAULT_ORB_IDLE_DIM_ENABLED = true;
    public static final float MIN_ORB_IDLE_DIM_ALPHA = 0.20f;
    public static final float MAX_ORB_IDLE_DIM_ALPHA = 0.95f;
    public static final float DEFAULT_ORB_IDLE_DIM_ALPHA = 0.72f;
    public static final boolean DEFAULT_ORB_EDGE_SNAP_ENABLED = false;
    public static final boolean DEFAULT_ORB_SIDE_DOCK_ENABLED = true;
    public static final String DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER =
            "mic,backspace,enter,language,settings,flip,shrink,keyboard";
    public static final String ORB_SETTINGS_TARGET_GBOARD = "gboard";
    public static final String ORB_SETTINGS_TARGET_ENHANCEMENTS = "enhancements";
    public static final String ORB_SETTINGS_TARGET_ORB = "orb";
    public static final String DEFAULT_ORB_SETTINGS_TARGET = ORB_SETTINGS_TARGET_GBOARD;
    public static final boolean DEFAULT_RADIAL_WHEEL_QUICK_ACTIONS = false;
    public static final boolean DEFAULT_VOICE_CONTROL_COMMANDS = true;
    public static final boolean DEFAULT_BYOK_CLEANUP_ENABLED = false;
    public static final boolean DEFAULT_DIRECT_ASR_ENABLED = false;
    public static final String DEFAULT_DIRECT_ASR_PACK_ID = "sherpa-whisper-small-bn-bd-int8";

    private static final String[] VALID_TOOLBAR_BUTTON_TOKENS = {
        "mic", "backspace", "enter", "language", "settings", "flip", "shrink", "keyboard"
    };

    private static final ThreadLocal<Boolean> IN_GBOARD_PREFS_LOOKUP = new ThreadLocal<>();
    private static volatile GboardPrefsBridge cachedGboardBridge;
    private static volatile Object retainedGboardListener;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener retainedBackingListener;

    private RamblerEnhancementsSettings() {}

    static void clearGboardBridgeForTesting() {
        cachedGboardBridge = null;
        retainedGboardListener = null;
        retainedBackingListener = null;
    }

    // -------------------------------------------------------------------------
    // SharedPreferences & Gboard Proto-Preference Bridge
    // -------------------------------------------------------------------------

    public static SharedPreferences gboardBackingPreferencesOrNull(Context context) {
        if (context == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) return null;
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            Object prefsInstance = bridge == null ? null : bridge.getInstance(context);
            return prefsInstance == null ? null : bridge.resolveBackingSharedPreferences(prefsInstance);
        } catch (Throwable ignored) {
            return null;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    public static boolean registerGboardToggleListener(Context context, Runnable onToggleChanged) {
        if (context == null || onToggleChanged == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return false;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            Object prefsInstance = bridge == null ? null : bridge.getInstance(context);
            if (prefsInstance == null) return false;
            if (bridge.registerKeyListenerMethod != null && bridge.listenerInterface != null) {
                Object proxy = Proxy.newProxyInstance(
                        bridge.listenerInterface.getClassLoader(),
                        new Class<?>[]{bridge.listenerInterface},
                        (p, method, args) -> switch (method.getName()) {
                            case "equals" -> args != null && args.length == 1 && p == args[0];
                            case "hashCode" -> System.identityHashCode(p);
                            case "toString" -> "RamblerGboardToggleListener";
                            default -> { onToggleChanged.run(); yield null; }
                        });
                retainedGboardListener = proxy;
                for (String key : LIVE_TOGGLE_KEYS) {
                    bridge.registerKeyListenerMethod.invoke(prefsInstance, proxy, key);
                }
                return true;
            }
            SharedPreferences backing = bridge.resolveBackingSharedPreferences(prefsInstance);
            if (backing != null) {
                SharedPreferences.OnSharedPreferenceChangeListener listener =
                        (prefs, key) -> { if (isLiveToggleKey(key)) onToggleChanged.run(); };
                retainedBackingListener = listener;
                backing.registerOnSharedPreferenceChangeListener(listener);
                return true;
            }
            return false;
        } catch (Throwable err) {
            logWarningSafely("Failed to attach Gboard Preferences live toggle listener", err);
            return false;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    public static SharedPreferences defaultPreferencesOrNull(Context ctx) {
        return openDeFallbackPreferencesOrNull(ctx, null, "Failed to open default SharedPreferences");
    }

    public static SharedPreferences preferencesOrNull(Context ctx) {
        return openDeFallbackPreferencesOrNull(ctx, PREF_FILE, "Failed to open Rambler enhancements preferences");
    }

    private static SharedPreferences openDeFallbackPreferencesOrNull(Context ctx, String prefFile, String errLabel) {
        if (ctx == null) return null;
        Context app = ctx.getApplicationContext();
        Context base = app != null ? app : ctx;
        String fileName = prefFile != null ? prefFile : (base.getPackageName() + "_preferences");
        try {
            return base.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try { return base.createDeviceProtectedStorageContext().getSharedPreferences(fileName, Context.MODE_PRIVATE); }
            catch (Throwable ignored) { return null; }
        } catch (Throwable err) {
            logWarningSafely(errLabel, err);
            return null;
        }
    }

    /** Opens Credential-Encrypted (CE) preferences ONLY (never DE). Returns {@code null} while locked. */
    public static SharedPreferences preferencesCredentialOnlyOrNull(Context ctx) {
        return openCredentialOnlyPreferencesOrNull(ctx, PREF_FILE);
    }

    /** Opens CE {@code gboard_patches_settings} ONLY (never DE). */
    public static SharedPreferences gboardPatchesPreferencesCredentialOnlyOrNull(Context ctx) {
        return openCredentialOnlyPreferencesOrNull(ctx, GBOARD_PATCHES_PREF_FILE);
    }

    private static SharedPreferences openCredentialOnlyPreferencesOrNull(Context ctx, String prefFile) {
        if (ctx == null || prefFile == null || prefFile.isEmpty()) return null;
        Context app = ctx.getApplicationContext();
        Context base = (app != null && !app.isDeviceProtectedStorage())
                ? app : (!ctx.isDeviceProtectedStorage() ? ctx : null);
        if (base == null) return null;
        try {
            UserManager um = base.getSystemService(UserManager.class);
            if (um != null && !um.isUserUnlocked()) return null;
            return base.getSharedPreferences(prefFile, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            return null;
        } catch (Throwable err) {
            logWarningSafely("Failed to open credential-only preferences: " + prefFile, err);
            return null;
        }
    }

    public static boolean isCredentialStorageUnlocked(Context ctx) { return preferencesCredentialOnlyOrNull(ctx) != null; }
    public static boolean isLiveToggleKey(String key) { return key != null && LIVE_TOGGLE_SET.contains(key); }

    // -------------------------------------------------------------------------
    // Core Live Behavior & Flag-Backed Settings
    // -------------------------------------------------------------------------

    public static boolean readUseDictionaryWords(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_USE_DICTIONARY_WORDS, DEFAULT_USE_DICTIONARY_WORDS); }
    public static boolean readAppendOnly(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_APPEND_ONLY, DEFAULT_APPEND_ONLY); }
    public static boolean readCursorEditingEnabled(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_CURSOR_EDITING_ENABLED, DEFAULT_CURSOR_EDITING_ENABLED); }
    public static boolean readReselectAfterEditEnabled(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_RESELECT_AFTER_EDIT, DEFAULT_RESELECT_AFTER_EDIT); }
    public static boolean readSmartCursorAfterEditEnabled(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_SMART_CURSOR_AFTER_EDIT, DEFAULT_SMART_CURSOR_AFTER_EDIT); }
    public static boolean readAppContextEnabled(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_APP_CONTEXT_ENABLED, DEFAULT_APP_CONTEXT_ENABLED); }
    public static boolean readAutoParallelRetryEnabled(Context ctx) { return readLiveBoolean(ctx, PREF_KEY_AUTO_PARALLEL_RETRY, DEFAULT_AUTO_PARALLEL_RETRY); }

    public static boolean readPreserveTranscriptOnUndoEnabled(Context ctx) {
        boolean fallback = RamblerHiddenFlagOverrideRuntime.isEnabled(
                ctx, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO);
        return readLiveBoolean(ctx, PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO, fallback);
    }

    public static boolean writeUseDictionaryWords(Context ctx, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(ctx);
        boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(ctx, PREF_KEY_USE_DICTIONARY_WORDS, enabled));
        boolean hadNative = !readLastNativeBiasingOverride(ctx).isEmpty();
        if (hadNative) writeLastNativeBiasingOverride(ctx, Boolean.toString(enabled));
        if (RamblerFlagRuntime.syncSendWordsNativeOverride(ctx, enabled) && !hadNative) {
            writeLastNativeBiasingOverride(ctx, Boolean.toString(enabled));
        }
        RamblerPreferenceLauncher.syncLiveBiasingSwitchUi(enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok[0];
    }

    static boolean syncUseDictionaryWordsFromNativeOverride(Context ctx, boolean enabled) {
        writeLastNativeBiasingOverride(ctx, Boolean.toString(enabled));
        boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(ctx, PREF_KEY_USE_DICTIONARY_WORDS, enabled));
        return ok[0];
    }

    static String readLastNativeBiasingOverride(Context ctx) { return trimOrEmpty(getStr(ctx, PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE, "")); }
    static boolean writeLastNativeBiasingOverride(Context ctx, String v) { return putStr(ctx, PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE, trimOrEmpty(v)); }

    public static boolean writeAppendOnly(Context ctx, boolean v) { return writeLiveFlag(ctx, PREF_KEY_APPEND_ONLY, v); }
    public static boolean writeCursorEditingEnabled(Context ctx, boolean v) { return writeLiveFlag(ctx, PREF_KEY_CURSOR_EDITING_ENABLED, v); }
    public static boolean writeReselectAfterEditEnabled(Context ctx, boolean v) { return writeLiveFlag(ctx, PREF_KEY_RESELECT_AFTER_EDIT, v); }
    public static boolean writeSmartCursorAfterEditEnabled(Context ctx, boolean v) { return writeLiveFlag(ctx, PREF_KEY_SMART_CURSOR_AFTER_EDIT, v); }
    public static boolean writeAppContextEnabled(Context ctx, boolean v) { return writeLiveFlag(ctx, PREF_KEY_APP_CONTEXT_ENABLED, v); }
    public static boolean writeAutoParallelRetryEnabled(Context ctx, boolean v) { return writeLiveFlag(ctx, PREF_KEY_AUTO_PARALLEL_RETRY, v); }

    public static boolean writePreserveTranscriptOnUndoEnabled(Context ctx, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(ctx);
        boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(ctx, PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO, enabled));
        RamblerHiddenFlagOverrideRuntime.setEnabled(ctx, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok[0];
    }

    // -------------------------------------------------------------------------
    // Session Duration & Auto-Stop
    // -------------------------------------------------------------------------

    public static int normalizeMaxSessionSeconds(int seconds) {
        return seconds <= 0 ? 0 : Math.max(MIN_CUSTOM_SESSION_SECONDS, Math.min(seconds, MAX_CUSTOM_SESSION_SECONDS));
    }

    public static int readMaxSessionSeconds(Context ctx) {
        return normalizeMaxSessionSeconds(getInt(ctx, PREF_KEY_MAX_SESSION_SECONDS, DEFAULT_MAX_SESSION_SECONDS));
    }

    public static boolean writeMaxSessionSeconds(Context ctx, int seconds) {
        RamblerFlagRuntime.seedApplicationContext(ctx);
        SharedPreferences prefs = preferencesOrNull(ctx);
        if (prefs == null) return false;
        boolean ok = prefs.edit().putInt(PREF_KEY_MAX_SESSION_SECONDS, normalizeMaxSessionSeconds(seconds)).commit();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean isValidRamblerAutoStopSeconds(int seconds) {
        return seconds == RAMBLER_AUTO_STOP_OFF
                || (seconds >= MIN_RAMBLER_AUTO_STOP_SECONDS && seconds <= MAX_RAMBLER_AUTO_STOP_SECONDS);
    }

    /** Reads Rambler silence auto-stop timeout (0 = Off, 1..59s) from {@code gboard_patches_settings}. */
    public static int readRamblerAutoStopSeconds(Context ctx) {
        SharedPreferences prefs = gboardPatchesPreferencesCredentialOnlyOrNull(ctx);
        if (prefs == null) return RAMBLER_AUTO_STOP_OFF;
        try {
            if (!prefs.contains(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS)) return RAMBLER_AUTO_STOP_OFF;
            int seconds;
            try {
                seconds = prefs.getInt(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS, RAMBLER_AUTO_STOP_OFF);
            } catch (ClassCastException wrongType) {
                Object raw = prefs.getAll().get(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS);
                if (raw instanceof Number number) {
                    long value = number.longValue();
                    if (value != number.doubleValue() || value < RAMBLER_AUTO_STOP_OFF || value > MAX_RAMBLER_AUTO_STOP_SECONDS) {
                        return RAMBLER_AUTO_STOP_OFF;
                    }
                    seconds = (int) value;
                } else if (raw instanceof String text) {
                    seconds = Integer.parseInt(text.trim());
                } else {
                    return RAMBLER_AUTO_STOP_OFF;
                }
            }
            return isValidRamblerAutoStopSeconds(seconds) ? seconds : RAMBLER_AUTO_STOP_OFF;
        } catch (Throwable ignored) {
            return RAMBLER_AUTO_STOP_OFF;
        }
    }

    public static boolean writeRamblerAutoStopSeconds(Context ctx, int seconds) {
        return isValidRamblerAutoStopSeconds(seconds)
                && commitEdit(gboardPatchesPreferencesCredentialOnlyOrNull(ctx),
                        ed -> ed.putInt(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS, seconds), null);
    }

    // -------------------------------------------------------------------------
    // Voice Actions, History, Stats, Punctuation, Sounds & Extras
    // -------------------------------------------------------------------------

    public static boolean readStripTrailingPeriod(Context ctx) { return getBool(ctx, PREF_KEY_STRIP_TRAILING_PERIOD, DEFAULT_STRIP_TRAILING_PERIOD); }
    public static boolean writeStripTrailingPeriod(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_STRIP_TRAILING_PERIOD, v); }
    public static boolean readVoiceSendEnabled(Context ctx) { return getBool(ctx, PREF_KEY_VOICE_SEND_ENABLED, DEFAULT_VOICE_SEND_ENABLED); }
    public static boolean writeVoiceSendEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_VOICE_SEND_ENABLED, v); }
    public static String readVoiceSendTriggers(Context ctx) { return getStr(ctx, PREF_KEY_VOICE_SEND_TRIGGERS, DEFAULT_VOICE_SEND_TRIGGERS); }
    public static boolean writeVoiceSendTriggers(Context ctx, String v) { return putStr(ctx, PREF_KEY_VOICE_SEND_TRIGGERS, trimOrEmpty(v)); }
    public static boolean readVoiceSearchEnabled(Context ctx) { return getBool(ctx, PREF_KEY_VOICE_SEARCH_ENABLED, DEFAULT_VOICE_SEARCH_ENABLED); }
    public static boolean writeVoiceSearchEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_VOICE_SEARCH_ENABLED, v); }
    public static String readVoiceSearchTriggers(Context ctx) { return getStr(ctx, PREF_KEY_VOICE_SEARCH_TRIGGERS, DEFAULT_VOICE_SEARCH_TRIGGERS); }
    public static boolean writeVoiceSearchTriggers(Context ctx, String v) { return putStr(ctx, PREF_KEY_VOICE_SEARCH_TRIGGERS, trimOrEmpty(v)); }
    public static boolean readSearchStripTrailingPeriod(Context ctx) { return getBool(ctx, PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD, DEFAULT_SEARCH_STRIP_TRAILING_PERIOD); }
    public static boolean writeSearchStripTrailingPeriod(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD, v); }
    public static boolean readAutoSearchOnCommitEnabled(Context ctx) { return getBool(ctx, PREF_KEY_AUTO_SEARCH_ON_COMMIT, DEFAULT_AUTO_SEARCH_ON_COMMIT); }
    public static boolean writeAutoSearchOnCommitEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_AUTO_SEARCH_ON_COMMIT, v); }

    public static Set<String> readAutoSearchApps(Context ctx) {
        String raw = getStr(ctx, PREF_KEY_AUTO_SEARCH_APPS, "");
        if (raw == null || raw.trim().isEmpty()) return Collections.emptySet();
        try {
            JSONArray array = new JSONArray(raw);
            LinkedHashSet<String> out = new LinkedHashSet<>();
            for (int i = 0; i < array.length(); i++) {
                String pkg = array.optString(i, "").trim();
                if (!pkg.isEmpty()) out.add(pkg);
            }
            return Collections.unmodifiableSet(out);
        } catch (Throwable err) {
            logWarningSafely("Failed to parse auto-search app list", err);
            return Collections.emptySet();
        }
    }

    public static boolean writeAutoSearchApps(Context ctx, Collection<String> packages) {
        LinkedHashSet<String> cleaned = new LinkedHashSet<>();
        if (packages != null) {
            for (String pkg : packages) if (pkg != null && !pkg.trim().isEmpty()) cleaned.add(pkg.trim());
        }
        JSONArray array = new JSONArray();
        for (String pkg : cleaned) array.put(pkg);
        return putStr(ctx, PREF_KEY_AUTO_SEARCH_APPS, array.toString());
    }

    public static boolean isAutoSearchAppSelected(Context ctx, String packageName) {
        String trimmed = trimOrEmpty(packageName);
        return ctx != null && !trimmed.isEmpty() && readAutoSearchApps(ctx).contains(trimmed);
    }

    public static boolean readHistoryEnabled(Context ctx) { return getBool(ctx, PREF_KEY_HISTORY_ENABLED, DEFAULT_HISTORY_ENABLED); }
    public static boolean writeHistoryEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_HISTORY_ENABLED, v); }
    public static boolean readStatsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_STATS_ENABLED, DEFAULT_STATS_ENABLED); }
    public static boolean writeStatsEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_STATS_ENABLED, v); }
    public static int clampTypingBaselineWpm(int wpm) { return Math.max(MIN_TYPING_BASELINE_WPM, Math.min(wpm, MAX_TYPING_BASELINE_WPM)); }
    public static int readTypingBaselineWpm(Context ctx) { return clampTypingBaselineWpm(getInt(ctx, PREF_KEY_TYPING_BASELINE_WPM, DEFAULT_TYPING_BASELINE_WPM)); }
    public static boolean writeTypingBaselineWpm(Context ctx, int wpm) { return putInt(ctx, PREF_KEY_TYPING_BASELINE_WPM, clampTypingBaselineWpm(wpm), "Failed to persist typing baseline WPM"); }
    public static boolean readToolbarButtonEnabled(Context ctx) { return getBool(ctx, PREF_KEY_TOOLBAR_BUTTON_ENABLED, DEFAULT_TOOLBAR_BUTTON_ENABLED); }
    public static boolean writeToolbarButtonEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_TOOLBAR_BUTTON_ENABLED, v); }

    public static boolean readAutoLearnFixesEnabled(Context ctx) { return getBool(ctx, PREF_KEY_AUTO_LEARN_FIXES, DEFAULT_AUTO_LEARN_FIXES); }
    public static boolean writeAutoLearnFixesEnabled(Context ctx, boolean enabled) {
        boolean ok = putBool(ctx, PREF_KEY_AUTO_LEARN_FIXES, enabled);
        if (!enabled) RamblerLearnedFixesTracker.finishTracking();
        return ok;
    }

    public static boolean readAutoLearnToastEnabled(Context ctx) { return getBool(ctx, PREF_KEY_AUTO_LEARN_TOAST, DEFAULT_AUTO_LEARN_TOAST); }
    public static boolean writeAutoLearnToastEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_AUTO_LEARN_TOAST, v); }
    public static boolean readAutoPunctuationEnabled(Context ctx) { return getBool(ctx, PREF_KEY_AUTO_PUNCTUATION_ENABLED, DEFAULT_AUTO_PUNCTUATION_ENABLED); }
    public static boolean writeAutoPunctuationEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_AUTO_PUNCTUATION_ENABLED, v); }
    public static String normalizeAutoPunctuationMode(String m) { return normalizeOneOf(m, AUTO_PUNCTUATION_MODE_SMART, false, AUTO_PUNCTUATION_MODE_DARI_ONLY, AUTO_PUNCTUATION_MODE_OFF); }
    public static String readAutoPunctuationMode(Context ctx) { return normalizeAutoPunctuationMode(getStr(ctx, PREF_KEY_AUTO_PUNCTUATION_MODE, DEFAULT_AUTO_PUNCTUATION_MODE)); }
    public static boolean writeAutoPunctuationMode(Context ctx, String m) { return putStr(ctx, PREF_KEY_AUTO_PUNCTUATION_MODE, normalizeAutoPunctuationMode(m)); }
    public static boolean readSpokenEditCommandsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED, DEFAULT_SPOKEN_EDIT_COMMANDS_ENABLED); }
    public static boolean writeSpokenEditCommandsEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED, v); }
    public static boolean readSpokenEditBanglaAliases(Context ctx) { return getBool(ctx, PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES, DEFAULT_SPOKEN_EDIT_BANGLA_ALIASES); }
    public static boolean readSpokenEditBanglaAliasesEnabled(Context ctx) { return readSpokenEditBanglaAliases(ctx); }
    public static boolean writeSpokenEditBanglaAliases(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES, v); }
    public static boolean writeSpokenEditBanglaAliasesEnabled(Context ctx, boolean v) { return writeSpokenEditBanglaAliases(ctx, v); }
    public static boolean readBanglaItnEnabled(Context ctx) { return getBool(ctx, PREF_KEY_BANGLA_ITN_ENABLED, DEFAULT_BANGLA_ITN_ENABLED); }
    public static boolean writeBanglaItnEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_BANGLA_ITN_ENABLED, v); }
    public static boolean readSpacebarLongPressRamblerEnabled(Context ctx) { return getBool(ctx, PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER, DEFAULT_SPACEBAR_LONG_PRESS_RAMBLER); }
    public static boolean writeSpacebarLongPressRamblerEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER, v); }
    public static String normalizeSpacebarLongPressMode(String m) { return normalizeOneOf(m, SPACEBAR_MODE_HYBRID, false, SPACEBAR_MODE_HOLD, SPACEBAR_MODE_TOGGLE); }
    public static String readSpacebarLongPressMode(Context ctx) { return normalizeSpacebarLongPressMode(getStr(ctx, PREF_KEY_SPACEBAR_LONG_PRESS_MODE, DEFAULT_SPACEBAR_LONG_PRESS_MODE)); }
    public static boolean writeSpacebarLongPressMode(Context ctx, String m) { return putStr(ctx, PREF_KEY_SPACEBAR_LONG_PRESS_MODE, normalizeSpacebarLongPressMode(m)); }
    public static boolean readDictationHapticsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_DICTATION_HAPTICS_ENABLED, DEFAULT_DICTATION_HAPTICS_ENABLED); }
    public static boolean writeDictationHapticsEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_DICTATION_HAPTICS_ENABLED, v); }
    public static boolean readDictationSoundsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_DICTATION_SOUNDS_ENABLED, DEFAULT_DICTATION_SOUNDS_ENABLED); }
    public static boolean writeDictationSoundsEnabled(Context ctx, boolean enabled) {
        if (!enabled) RamblerDictationSounds.release();
        return putBool(ctx, PREF_KEY_DICTATION_SOUNDS_ENABLED, enabled);
    }
    public static String normalizeDictationSoundsStyle(String s) { return normalizeOneOf(s, SOUND_STYLE_SOFT, false, SOUND_STYLE_CLICK, SOUND_STYLE_WOOD, SOUND_STYLE_THOCK, SOUND_STYLE_CLASSIC); }
    public static String readDictationSoundsStyle(Context ctx) { return normalizeDictationSoundsStyle(getStr(ctx, PREF_KEY_DICTATION_SOUNDS_STYLE, DEFAULT_DICTATION_SOUNDS_STYLE)); }
    public static boolean writeDictationSoundsStyle(Context ctx, String s) { return putStr(ctx, PREF_KEY_DICTATION_SOUNDS_STYLE, normalizeDictationSoundsStyle(s)); }
    public static String normalizeDictationSoundsVolume(String v) { return normalizeOneOf(v, SOUND_VOLUME_SUBTLE, false, SOUND_VOLUME_MEDIUM, SOUND_VOLUME_LOUD); }
    public static String readDictationSoundsVolume(Context ctx) { return normalizeDictationSoundsVolume(getStr(ctx, PREF_KEY_DICTATION_SOUNDS_VOLUME, DEFAULT_DICTATION_SOUNDS_VOLUME)); }
    public static boolean writeDictationSoundsVolume(Context ctx, String v) { return putStr(ctx, PREF_KEY_DICTATION_SOUNDS_VOLUME, normalizeDictationSoundsVolume(v)); }
    public static boolean readDictationSoundsHeadphonesOnly(Context ctx) { return getBool(ctx, PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY, DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY); }
    public static boolean writeDictationSoundsHeadphonesOnly(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY, v); }

    public static boolean readStrictBiasingGuardEnabled(Context ctx) { return getBool(ctx, PREF_KEY_STRICT_BIASING_GUARD, DEFAULT_STRICT_BIASING_GUARD); }
    public static boolean writeStrictBiasingGuardEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_STRICT_BIASING_GUARD, v, false, true); }
    public static boolean readDualStreamArbitrationEnabled(Context ctx) { return getBool(ctx, PREF_KEY_DUAL_STREAM_ARBITRATION, DEFAULT_DUAL_STREAM_ARBITRATION); }
    public static boolean writeDualStreamArbitrationEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_DUAL_STREAM_ARBITRATION, v, false, true); }
    public static boolean readUnlimitedUndoEnabled(Context ctx) { return getBool(ctx, PREF_KEY_UNLIMITED_UNDO_ENABLED, DEFAULT_UNLIMITED_UNDO_ENABLED); }
    public static boolean writeUnlimitedUndoEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_UNLIMITED_UNDO_ENABLED, v, true, true); }
    public static boolean readProactiveUndoEnabled(Context ctx) { return getBool(ctx, PREF_KEY_PROACTIVE_UNDO_ENABLED, DEFAULT_PROACTIVE_UNDO_ENABLED); }
    public static boolean writeProactiveUndoEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_PROACTIVE_UNDO_ENABLED, v, true, true); }
    public static boolean readFrequentEmojisEnabled(Context ctx) { return getBool(ctx, PREF_KEY_FREQUENT_EMOJIS_ENABLED, DEFAULT_FREQUENT_EMOJIS_ENABLED); }
    public static boolean writeFrequentEmojisEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_FREQUENT_EMOJIS_ENABLED, v, true, true); }
    public static boolean readEmojiKitchenBrowseEnabled(Context ctx) { return getBool(ctx, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED); }
    public static boolean writeEmojiKitchenBrowseEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, v, true, true); }
    public static boolean readUnlimitedTranslateEnabled(Context ctx) { return getBool(ctx, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, DEFAULT_UNLIMITED_TRANSLATE_ENABLED); }
    public static boolean writeUnlimitedTranslateEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, v, true, false); }
    public static boolean readSpellCheckerChipsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, DEFAULT_SPELL_CHECKER_CHIPS_ENABLED); }
    public static boolean writeSpellCheckerChipsEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, v, true, true); }
    public static boolean readGoogleSansFlexEnabled(Context ctx) { return getBool(ctx, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, DEFAULT_GOOGLE_SANS_FLEX_ENABLED); }
    public static boolean writeGoogleSansFlexEnabled(Context ctx, boolean v) { return writeDedicatedFlag(ctx, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, v, true, true); }

    // -------------------------------------------------------------------------
    // Native & Floating Voice Toolbar / Rambler+ Orb
    // -------------------------------------------------------------------------

    public static boolean readNativeVoiceToolbarEnabled(Context ctx) { return getCeBool(ctx, PREF_KEY_NATIVE_VOICE_TOOLBAR, DEFAULT_NATIVE_VOICE_TOOLBAR); }
    public static void writeNativeVoiceToolbarEnabled(Context ctx, boolean v) { writeCeFlag(ctx, PREF_KEY_NATIVE_VOICE_TOOLBAR, v); }
    public static boolean readAutoCollapseOnMic(Context ctx) { return getCeBool(ctx, PREF_KEY_AUTO_COLLAPSE_ON_MIC, DEFAULT_AUTO_COLLAPSE_ON_MIC); }
    public static void writeAutoCollapseOnMic(Context ctx, boolean v) { writeCeFlag(ctx, PREF_KEY_AUTO_COLLAPSE_ON_MIC, v); }
    public static boolean readDirectToVoiceToolbar(Context ctx) { return getCeBool(ctx, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, DEFAULT_DIRECT_TO_VOICE_TOOLBAR); }
    public static void writeDirectToVoiceToolbar(Context ctx, boolean v) { writeCeFlag(ctx, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, v); }
    public static boolean readFloatingVoiceToolbarEnabled(Context ctx) { return getBool(ctx, PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED, DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED); }
    public static boolean writeFloatingVoiceToolbarEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED, v); }
    public static String normalizeFloatingToolbarOrientation(String o) { return normalizeOneOf(o, FLOATING_ORIENTATION_VERTICAL, true, FLOATING_ORIENTATION_HORIZONTAL); }
    public static String readFloatingToolbarOrientation(Context ctx) { return normalizeFloatingToolbarOrientation(getStr(ctx, PREF_KEY_FLOATING_TOOLBAR_ORIENTATION, DEFAULT_FLOATING_TOOLBAR_ORIENTATION)); }
    public static boolean writeFloatingToolbarOrientation(Context ctx, String o) { return putStr(ctx, PREF_KEY_FLOATING_TOOLBAR_ORIENTATION, normalizeFloatingToolbarOrientation(o)); }
    public static boolean readFloatingToolbarShrunk(Context ctx) { return getBool(ctx, PREF_KEY_FLOATING_TOOLBAR_SHRUNK, DEFAULT_FLOATING_TOOLBAR_SHRUNK); }
    public static boolean writeFloatingToolbarShrunk(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_FLOATING_TOOLBAR_SHRUNK, v); }
    public static boolean readFloatingToolbarAutoStart(Context ctx) { return getBool(ctx, PREF_KEY_FLOATING_TOOLBAR_AUTO_START, DEFAULT_FLOATING_TOOLBAR_AUTO_START); }
    public static boolean writeFloatingToolbarAutoStart(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_FLOATING_TOOLBAR_AUTO_START, v); }

    public static float readFloatingToolbarXFrac(Context ctx) { return clampUnitFraction(getFloat(ctx, PREF_KEY_FLOATING_TOOLBAR_X_FRAC, DEFAULT_FLOATING_TOOLBAR_X_FRAC), DEFAULT_FLOATING_TOOLBAR_X_FRAC); }
    public static float readFloatingToolbarYFrac(Context ctx) { return clampUnitFraction(getFloat(ctx, PREF_KEY_FLOATING_TOOLBAR_Y_FRAC, DEFAULT_FLOATING_TOOLBAR_Y_FRAC), DEFAULT_FLOATING_TOOLBAR_Y_FRAC); }
    public static boolean writeFloatingToolbarPosition(Context ctx, float xFrac, float yFrac) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed
                .putFloat(PREF_KEY_FLOATING_TOOLBAR_X_FRAC, clampUnitFraction(xFrac, DEFAULT_FLOATING_TOOLBAR_X_FRAC))
                .putFloat(PREF_KEY_FLOATING_TOOLBAR_Y_FRAC, clampUnitFraction(yFrac, DEFAULT_FLOATING_TOOLBAR_Y_FRAC)),
                "Failed to persist floating toolbar position");
    }

    public static float readFloatingOrbXFrac(Context ctx) { return clampOrbCoord(getFloat(ctx, PREF_KEY_FLOATING_ORB_X_FRAC, DEFAULT_FLOATING_ORB_X_FRAC), DEFAULT_FLOATING_ORB_X_FRAC); }
    public static float readFloatingOrbYFrac(Context ctx) { return clampOrbCoord(getFloat(ctx, PREF_KEY_FLOATING_ORB_Y_FRAC, DEFAULT_FLOATING_ORB_Y_FRAC), DEFAULT_FLOATING_ORB_Y_FRAC); }
    public static boolean writeFloatingOrbPosition(Context ctx, float xFrac, float yFrac) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed
                .putFloat(PREF_KEY_FLOATING_ORB_X_FRAC, clampUnitFraction(xFrac, 0.5f))
                .putFloat(PREF_KEY_FLOATING_ORB_Y_FRAC, clampUnitFraction(yFrac, 0.5f)),
                "Failed to persist floating orb position");
    }

    public static boolean readFloatingOrbHintShown(Context ctx) { return getBool(ctx, PREF_KEY_FLOATING_ORB_HINT_SHOWN, DEFAULT_FLOATING_ORB_HINT_SHOWN); }
    public static boolean writeFloatingOrbHintShown(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_FLOATING_ORB_HINT_SHOWN, v); }
    public static String normalizeOrbBackspaceChipMode(String m) { return normalizeOneOf(m, DEFAULT_ORB_BACKSPACE_CHIP_MODE, true, ORB_BACKSPACE_CHIP_SMART, ORB_BACKSPACE_CHIP_AUTO, ORB_BACKSPACE_CHIP_ALWAYS, ORB_BACKSPACE_CHIP_OFF); }
    public static String readOrbBackspaceChipMode(Context ctx) { return normalizeOrbBackspaceChipMode(getStr(ctx, PREF_KEY_ORB_BACKSPACE_CHIP_MODE, DEFAULT_ORB_BACKSPACE_CHIP_MODE)); }
    public static boolean writeOrbBackspaceChipMode(Context ctx, String m) { return putStr(ctx, PREF_KEY_ORB_BACKSPACE_CHIP_MODE, normalizeOrbBackspaceChipMode(m)); }
    public static boolean readOrbSendChipEnabled(Context ctx) { return getBool(ctx, PREF_KEY_ORB_SEND_CHIP_ENABLED, DEFAULT_ORB_SEND_CHIP_ENABLED); }
    public static boolean writeOrbSendChipEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_ORB_SEND_CHIP_ENABLED, v); }
    public static boolean readOrbIdleDimEnabled(Context ctx) { return getBool(ctx, PREF_KEY_ORB_IDLE_DIM_ENABLED, DEFAULT_ORB_IDLE_DIM_ENABLED); }
    public static boolean writeOrbIdleDimEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_ORB_IDLE_DIM_ENABLED, v); }
    public static float clampOrbIdleDimAlpha(float alpha) {
        return (Float.isNaN(alpha) || Float.isInfinite(alpha))
                ? DEFAULT_ORB_IDLE_DIM_ALPHA : Math.max(MIN_ORB_IDLE_DIM_ALPHA, Math.min(MAX_ORB_IDLE_DIM_ALPHA, alpha));
    }
    public static float readOrbIdleDimAlpha(Context ctx) { return clampOrbIdleDimAlpha(getFloat(ctx, PREF_KEY_ORB_IDLE_DIM_ALPHA, DEFAULT_ORB_IDLE_DIM_ALPHA)); }
    public static boolean writeOrbIdleDimAlpha(Context ctx, float alpha) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed.putFloat(PREF_KEY_ORB_IDLE_DIM_ALPHA, clampOrbIdleDimAlpha(alpha)), null);
    }

    public static String normalizeFloatingToolbarButtonOrder(String raw) {
        LinkedHashSet<String> seen = new LinkedHashSet<>(8);
        if (raw != null && !raw.trim().isEmpty()) {
            for (String part : raw.split(",")) {
                if (part == null) continue;
                String token = part.trim().toLowerCase(Locale.US);
                for (String valid : VALID_TOOLBAR_BUTTON_TOKENS) {
                    if (valid.equals(token)) { seen.add(valid); break; }
                }
            }
        }
        Collections.addAll(seen, VALID_TOOLBAR_BUTTON_TOKENS);
        return String.join(",", seen);
    }

    public static String readFloatingToolbarButtonOrder(Context ctx) { return normalizeFloatingToolbarButtonOrder(getStr(ctx, PREF_KEY_FLOATING_TOOLBAR_BUTTON_ORDER, DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER)); }
    public static boolean writeFloatingToolbarButtonOrder(Context ctx, String orderCsv) { return putStr(ctx, PREF_KEY_FLOATING_TOOLBAR_BUTTON_ORDER, normalizeFloatingToolbarButtonOrder(orderCsv)); }
    public static boolean resetFloatingToolbarButtonOrder(Context ctx) { return writeFloatingToolbarButtonOrder(ctx, DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER); }

    public static int[] parseToolbarButtonOrderIds(String orderCsv) {
        String[] parts = normalizeFloatingToolbarButtonOrder(orderCsv).split(",");
        int[] ids = new int[parts.length];
        for (int i = 0; i < parts.length; i++) ids[i] = toolbarTokenToButtonId(parts[i]);
        return ids;
    }

    public static String formatToolbarButtonOrderIds(int[] ids) {
        if (ids == null || ids.length == 0) return DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER;
        StringBuilder sb = new StringBuilder(64);
        for (int id : ids) {
            String tok = toolbarButtonIdToToken(id);
            if (tok != null) {
                if (sb.length() > 0) sb.append(',');
                sb.append(tok);
            }
        }
        return normalizeFloatingToolbarButtonOrder(sb.toString());
    }

    private static int toolbarTokenToButtonId(String token) {
        return switch (token) {
            case "mic" -> RamblerFloatingVoiceToolbarView.BTN_MIC;
            case "backspace" -> RamblerFloatingVoiceToolbarView.BTN_BACKSPACE;
            case "enter" -> RamblerFloatingVoiceToolbarView.BTN_ENTER;
            case "language" -> RamblerFloatingVoiceToolbarView.BTN_LANGUAGE;
            case "settings" -> RamblerFloatingVoiceToolbarView.BTN_SETTINGS;
            case "flip" -> RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION;
            case "shrink" -> RamblerFloatingVoiceToolbarView.BTN_SHRINK;
            default -> RamblerFloatingVoiceToolbarView.BTN_KEYBOARD;
        };
    }

    private static String toolbarButtonIdToToken(int id) {
        return switch (id) {
            case RamblerFloatingVoiceToolbarView.BTN_MIC -> "mic";
            case RamblerFloatingVoiceToolbarView.BTN_BACKSPACE -> "backspace";
            case RamblerFloatingVoiceToolbarView.BTN_ENTER -> "enter";
            case RamblerFloatingVoiceToolbarView.BTN_LANGUAGE -> "language";
            case RamblerFloatingVoiceToolbarView.BTN_SETTINGS -> "settings";
            case RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION -> "flip";
            case RamblerFloatingVoiceToolbarView.BTN_SHRINK -> "shrink";
            case RamblerFloatingVoiceToolbarView.BTN_KEYBOARD -> "keyboard";
            default -> null;
        };
    }

    public static boolean readOrbEdgeSnapEnabled(Context ctx) { return getBool(ctx, PREF_KEY_ORB_EDGE_SNAP_ENABLED, DEFAULT_ORB_EDGE_SNAP_ENABLED); }
    public static boolean writeOrbEdgeSnapEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_ORB_EDGE_SNAP_ENABLED, v); }
    public static boolean readOrbSideDockEnabled(Context ctx) { return getBool(ctx, PREF_KEY_ORB_SIDE_DOCK_ENABLED, DEFAULT_ORB_SIDE_DOCK_ENABLED); }
    public static boolean writeOrbSideDockEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_ORB_SIDE_DOCK_ENABLED, v); }
    public static String normalizeOrbSettingsTarget(String raw) { return normalizeOneOf(raw, ORB_SETTINGS_TARGET_GBOARD, true, ORB_SETTINGS_TARGET_ENHANCEMENTS, ORB_SETTINGS_TARGET_ORB); }
    public static String readOrbSettingsTarget(Context ctx) { return normalizeOrbSettingsTarget(getStr(ctx, PREF_KEY_ORB_SETTINGS_TARGET, DEFAULT_ORB_SETTINGS_TARGET)); }
    public static boolean writeOrbSettingsTarget(Context ctx, String target) { return putStr(ctx, PREF_KEY_ORB_SETTINGS_TARGET, normalizeOrbSettingsTarget(target)); }
    public static boolean readRadialWheelQuickActionsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_RADIAL_WHEEL_QUICK_ACTIONS, DEFAULT_RADIAL_WHEEL_QUICK_ACTIONS); }
    public static boolean writeRadialWheelQuickActionsEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_RADIAL_WHEEL_QUICK_ACTIONS, v); }
    public static boolean readVoiceControlCommandsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_VOICE_CONTROL_COMMANDS, DEFAULT_VOICE_CONTROL_COMMANDS); }
    public static boolean writeVoiceControlCommandsEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_VOICE_CONTROL_COMMANDS, v); }

    public static boolean resetFloatingToolbarPositions(Context ctx) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed
                .remove(PREF_KEY_FLOATING_TOOLBAR_X_FRAC).remove(PREF_KEY_FLOATING_TOOLBAR_Y_FRAC)
                .remove(PREF_KEY_FLOATING_ORB_X_FRAC).remove(PREF_KEY_FLOATING_ORB_Y_FRAC),
                "Failed to reset floating toolbar positions");
    }

    // -------------------------------------------------------------------------
    // Keyboard UI, Gestures, Bluetooth, Autocorrect & Updater Cache
    // -------------------------------------------------------------------------

    private static boolean invalidateRowSwipe(boolean saved) { RamblerRowSwipeRuntime.invalidateSettingsCache(); return saved; }
    private static boolean invalidateAutocorrect(boolean saved) { RamblerPerAppAutocorrectRuntime.invalidateCache(); return saved; }

    public static boolean isAmoledDarkKeyboardEnabled() { return readAmoledDarkKeyboardEnabled(RamblerFlagRuntime.resolveContext()); }
    public static boolean readAmoledDarkKeyboardEnabled(Context ctx) { return getBool(ctx, PREF_KEY_AMOLED_DARK_KEYBOARD, DEFAULT_AMOLED_DARK_KEYBOARD); }
    public static boolean writeAmoledDarkKeyboardEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_AMOLED_DARK_KEYBOARD, v); }
    public static boolean readClipboardDragReorderEnabled(Context ctx) { return getBool(ctx, PREF_KEY_CLIPBOARD_DRAG_REORDER, DEFAULT_CLIPBOARD_DRAG_REORDER); }
    public static boolean writeClipboardDragReorderEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_CLIPBOARD_DRAG_REORDER, v); }
    public static boolean readRowSwipeUndoEnabled(Context ctx) { return getBool(ctx, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, DEFAULT_ROW_SWIPE_UNDO_ENABLED); }
    public static boolean writeRowSwipeUndoEnabled(Context ctx, boolean v) { return invalidateRowSwipe(putBool(ctx, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, v)); }
    public static String normalizeRowSwipeUndoMode(String m) { return normalizeOneOf(m, ROW_SWIPE_MODE_UNDO_REDO, false, ROW_SWIPE_MODE_DELETE_WORD); }
    public static String readRowSwipeUndoMode(Context ctx) { return normalizeRowSwipeUndoMode(getStr(ctx, PREF_KEY_ROW_SWIPE_UNDO_MODE, DEFAULT_ROW_SWIPE_UNDO_MODE)); }
    public static boolean writeRowSwipeUndoMode(Context ctx, String m) { return invalidateRowSwipe(putStr(ctx, PREF_KEY_ROW_SWIPE_UNDO_MODE, normalizeRowSwipeUndoMode(m))); }
    public static String normalizeRowSwipeUndoRows(String r) { return normalizeOneOf(r, ROW_SWIPE_ROWS_BOTH, false, ROW_SWIPE_ROWS_SECOND_ONLY, ROW_SWIPE_ROWS_THIRD_ONLY); }
    public static String readRowSwipeUndoRows(Context ctx) { return normalizeRowSwipeUndoRows(getStr(ctx, PREF_KEY_ROW_SWIPE_UNDO_ROWS, DEFAULT_ROW_SWIPE_UNDO_ROWS)); }
    public static boolean writeRowSwipeUndoRows(Context ctx, String r) { return invalidateRowSwipe(putStr(ctx, PREF_KEY_ROW_SWIPE_UNDO_ROWS, normalizeRowSwipeUndoRows(r))); }
    public static boolean readSpacebarSwipeLanguageEnabled(Context ctx) { return getBool(ctx, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, DEFAULT_SPACEBAR_SWIPE_LANGUAGE); }
    public static boolean writeSpacebarSwipeLanguageEnabled(Context ctx, boolean v) { return invalidateRowSwipe(putBool(ctx, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, v)); }
    public static String normalizeSpacebarSwipeDirection(String raw) { return normalizeOneOf(raw, SPACEBAR_SWIPE_DIR_RIGHT_NEXT, false, SPACEBAR_SWIPE_DIR_LEFT_NEXT); }
    public static String readSpacebarSwipeLanguageDirection(Context ctx) { return normalizeSpacebarSwipeDirection(getStr(ctx, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION, DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION)); }
    public static boolean writeSpacebarSwipeLanguageDirection(Context ctx, String dir) { return invalidateRowSwipe(putStr(ctx, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION, normalizeSpacebarSwipeDirection(dir))); }

    public static String normalizeBluetoothAudioMode(String raw) { return normalizeOneOf(raw, BLUETOOTH_AUDIO_MODE_PHONE_MIC, false, BLUETOOTH_AUDIO_MODE_EARBUDS_FAST, BLUETOOTH_AUDIO_MODE_STOCK); }
    public static String readBluetoothAudioMode(Context ctx) { return normalizeBluetoothAudioMode(getStr(ctx, PREF_KEY_BLUETOOTH_AUDIO_MODE, DEFAULT_BLUETOOTH_AUDIO_MODE)); }
    public static boolean writeBluetoothAudioMode(Context ctx, String mode) {
        String normalized = normalizeBluetoothAudioMode(mode);
        boolean saved = putStr(ctx, PREF_KEY_BLUETOOTH_AUDIO_MODE, normalized);
        if (!BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(normalized)) RamblerBluetoothAudioRuntime.flushPendingClearIfAny();
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return saved;
    }

    public static int clampBluetoothScoKeepWarmSec(int seconds) {
        return seconds <= 0 ? DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC
                : Math.max(MIN_BLUETOOTH_SCO_KEEP_WARM_SEC, Math.min(MAX_BLUETOOTH_SCO_KEEP_WARM_SEC, seconds));
    }
    public static int readBluetoothScoKeepWarmSec(Context ctx) { return clampBluetoothScoKeepWarmSec(getInt(ctx, PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC, DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC)); }
    public static boolean writeBluetoothScoKeepWarmSec(Context ctx, int sec) { return putInt(ctx, PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC, clampBluetoothScoKeepWarmSec(sec), "Failed to save Bluetooth SCO keep-warm seconds"); }

    public static String readCustomInstructionFallback(Context ctx) { return trimOrEmpty(getCeStr(ctx, PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK, "")); }
    public static boolean writeCustomInstructionFallback(Context ctx, String v) { return putCeStr(ctx, PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK, trimOrEmpty(v)); }

    public static boolean readPerAppAutocorrectEnabled(Context ctx) { return getBool(ctx, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, DEFAULT_PER_APP_AUTOCORRECT_ENABLED); }
    public static boolean writePerAppAutocorrectEnabled(Context ctx, boolean v) { return invalidateAutocorrect(putBool(ctx, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, v)); }
    public static String normalizePerAppAutocorrectMode(String raw) { return normalizeOneOf(raw, AUTOCORRECT_MODE_DISABLE_SELECTED, false, AUTOCORRECT_MODE_ALLOW_ONLY, AUTOCORRECT_MODE_FORCE_OFF); }
    public static String readPerAppAutocorrectMode(Context ctx) { return normalizePerAppAutocorrectMode(getStr(ctx, PREF_KEY_PER_APP_AUTOCORRECT_MODE, DEFAULT_PER_APP_AUTOCORRECT_MODE)); }
    public static boolean writePerAppAutocorrectMode(Context ctx, String m) { return invalidateAutocorrect(putStr(ctx, PREF_KEY_PER_APP_AUTOCORRECT_MODE, normalizePerAppAutocorrectMode(m))); }
    public static String readPerAppAutocorrectPackages(Context ctx) { return getStr(ctx, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, ""); }
    public static boolean writePerAppAutocorrectPackages(Context ctx, String serialized) {
        String normalized = RamblerPerAppAutocorrectRuntime.serializePackageSet(
                RamblerPerAppAutocorrectRuntime.parsePackageSet(serialized));
        return invalidateAutocorrect(putStr(ctx, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, normalized));
    }
    public static boolean readPerAppAutocorrectIntentsEnabled(Context ctx) { return getBool(ctx, PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED, DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED); }
    public static boolean writePerAppAutocorrectIntentsEnabled(Context ctx, boolean v) {
        boolean saved = invalidateAutocorrect(putBool(ctx, PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED, v));
        RamblerPerAppAutocorrectRuntime.syncAutomationReceiver(ctx);
        return saved;
    }

    public static String readUpdateApiEtag(Context ctx) { return getStr(ctx, PREF_KEY_UPDATE_API_ETAG, ""); }
    public static String readUpdateCachedJson(Context ctx) { return getStr(ctx, PREF_KEY_UPDATE_CACHED_JSON, ""); }
    public static boolean writeUpdateApiCache(Context ctx, String etag, String json) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed
                .putString(PREF_KEY_UPDATE_API_ETAG, trimOrEmpty(etag))
                .putString(PREF_KEY_UPDATE_CACHED_JSON, json == null ? "" : json)
                .putLong(PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS, 0L),
                "Failed to persist update ETag cache");
    }
    public static long readUpdateRateLimitResetMs(Context ctx) { return getLong(ctx, PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS, 0L); }
    public static boolean writeUpdateRateLimitResetMs(Context ctx, long resetEpochMs) {
        return putLong(ctx, PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS, Math.max(0L, resetEpochMs), "Failed to persist update rate-limit reset time");
    }

    public static boolean readHideLauncherIcon(Context ctx) {
        if (ctx != null) {
            try {
                PackageManager pm = ctx.getPackageManager();
                if (pm != null) {
                    int state = pm.getComponentEnabledSetting(new ComponentName(ctx.getPackageName(), LAUNCHER_ACTIVITY_CLASS));
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) return true;
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return false;
                }
            } catch (Throwable ignored) {}
        }
        return getBool(ctx, PREF_KEY_HIDE_LAUNCHER_ICON, DEFAULT_HIDE_LAUNCHER_ICON);
    }

    public static boolean setLauncherIconHidden(Context ctx, boolean hide) {
        if (ctx == null) return false;
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm == null) return false;
            pm.setComponentEnabledSetting(
                    new ComponentName(ctx.getPackageName(), LAUNCHER_ACTIVITY_CLASS),
                    hide ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            putBool(ctx, PREF_KEY_HIDE_LAUNCHER_ICON, hide);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to update launcher icon visibility", err);
            return false;
        }
    }

    public static boolean readAutoCheckUpdates(Context ctx) { return getBool(ctx, PREF_KEY_AUTO_CHECK_UPDATES, DEFAULT_AUTO_CHECK_UPDATES); }
    public static boolean writeAutoCheckUpdates(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_AUTO_CHECK_UPDATES, v); }
    public static long readLastUpdateCheckMs(Context ctx) { return getLong(ctx, PREF_KEY_LAST_UPDATE_CHECK_MS, 0L); }
    public static String readLatestSeenTag(Context ctx) { return getStr(ctx, PREF_KEY_LATEST_SEEN_TAG, ""); }
    public static boolean writeLastUpdateCheck(Context ctx, long timestampMs, String latestTag) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed
                .putLong(PREF_KEY_LAST_UPDATE_CHECK_MS, timestampMs)
                .putString(PREF_KEY_LATEST_SEEN_TAG, latestTag == null ? "" : latestTag),
                "Failed to save update check metadata");
    }

    // -------------------------------------------------------------------------
    // Tier 3B (BYOK Cleanup) & Tier 4 (Direct ASR) — API keys CE-only
    // -------------------------------------------------------------------------

    public static boolean readByokCleanupEnabled(Context ctx) { return getBool(ctx, PREF_KEY_BYOK_CLEANUP_ENABLED, DEFAULT_BYOK_CLEANUP_ENABLED); }
    public static boolean writeByokCleanupEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_BYOK_CLEANUP_ENABLED, v); }
    public static String readByokProvider(Context ctx) { return normalizeOneOf(getStr(ctx, PREF_KEY_BYOK_PROVIDER, RamblerByokCleanupEngine.PROVIDER_GEMINI), RamblerByokCleanupEngine.PROVIDER_GEMINI, false, RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT); }
    public static boolean writeByokProvider(Context ctx, String p) { return putStr(ctx, PREF_KEY_BYOK_PROVIDER, normalizeOneOf(p, RamblerByokCleanupEngine.PROVIDER_GEMINI, false, RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT)); }
    public static String readByokModel(Context ctx) {
        String stored = trimOrEmpty(getStr(ctx, PREF_KEY_BYOK_MODEL, ""));
        if (!stored.isEmpty()) return stored;
        return RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(readByokProvider(ctx))
                ? RamblerByokCleanupEngine.DEFAULT_OPENAI_COMPAT_MODEL : RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL;
    }
    public static boolean writeByokModel(Context ctx, String model) { return putStr(ctx, PREF_KEY_BYOK_MODEL, trimOrEmpty(model)); }
    public static String readByokEndpoint(Context ctx) { return getStr(ctx, PREF_KEY_BYOK_ENDPOINT, ""); }
    public static boolean writeByokEndpoint(Context ctx, String endpoint) { return putStr(ctx, PREF_KEY_BYOK_ENDPOINT, trimOrEmpty(endpoint)); }
    public static int readByokTimeoutMs(Context ctx) { return Math.max(500, Math.min(15000, getInt(ctx, PREF_KEY_BYOK_TIMEOUT_MS, RamblerByokCleanupEngine.DEFAULT_READ_TIMEOUT_MS))); }
    public static String readByokApiKey(Context ctx) { return getCeStr(ctx, PREF_KEY_BYOK_API_KEY, ""); }
    public static boolean writeByokApiKey(Context ctx, String apiKey) { return putCeStr(ctx, PREF_KEY_BYOK_API_KEY, trimOrEmpty(apiKey)); }

    public static RamblerByokCleanupEngine.Config buildByokCleanupConfig(Context ctx) {
        String provider = readByokProvider(ctx);
        String endpoint = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider) ? readByokEndpoint(ctx) : "";
        return new RamblerByokCleanupEngine.Config(
                readByokCleanupEnabled(ctx), provider, readByokApiKey(ctx), readByokModel(ctx), endpoint, readByokTimeoutMs(ctx));
    }

    public static boolean readDirectAsrEnabled(Context ctx) { return getBool(ctx, PREF_KEY_DIRECT_ASR_ENABLED, DEFAULT_DIRECT_ASR_ENABLED); }
    public static boolean writeDirectAsrEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_DIRECT_ASR_ENABLED, v); }
    public static String readDirectAsrMode(Context ctx) { return normalizeOneOf(getStr(ctx, PREF_KEY_DIRECT_ASR_MODE, RamblerDirectAsrEngine.MODE_GEMINI_AUDIO), RamblerDirectAsrEngine.MODE_GEMINI_AUDIO, false, RamblerDirectAsrEngine.MODE_WHISPER_API, RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA); }
    public static boolean writeDirectAsrMode(Context ctx, String m) { return putStr(ctx, PREF_KEY_DIRECT_ASR_MODE, normalizeOneOf(m, RamblerDirectAsrEngine.MODE_GEMINI_AUDIO, false, RamblerDirectAsrEngine.MODE_WHISPER_API, RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA)); }
    public static String readDirectAsrModel(Context ctx) {
        String stored = trimOrEmpty(getStr(ctx, PREF_KEY_DIRECT_ASR_MODEL, ""));
        if (!stored.isEmpty()) return stored;
        return RamblerDirectAsrEngine.MODE_WHISPER_API.equals(readDirectAsrMode(ctx))
                ? RamblerDirectAsrEngine.DEFAULT_WHISPER_MODEL : RamblerDirectAsrEngine.DEFAULT_GEMINI_AUDIO_MODEL;
    }
    public static boolean writeDirectAsrModel(Context ctx, String model) { return putStr(ctx, PREF_KEY_DIRECT_ASR_MODEL, trimOrEmpty(model)); }
    public static String readDirectAsrEndpoint(Context ctx) { return getStr(ctx, PREF_KEY_DIRECT_ASR_ENDPOINT, ""); }
    public static boolean writeDirectAsrEndpoint(Context ctx, String endpoint) { return putStr(ctx, PREF_KEY_DIRECT_ASR_ENDPOINT, trimOrEmpty(endpoint)); }
    public static String readDirectAsrPackId(Context ctx) {
        String stored = trimOrEmpty(getStr(ctx, PREF_KEY_DIRECT_ASR_PACK_ID, DEFAULT_DIRECT_ASR_PACK_ID));
        return stored.isEmpty() ? DEFAULT_DIRECT_ASR_PACK_ID : stored;
    }
    public static boolean writeDirectAsrPackId(Context ctx, String packId) { return putStr(ctx, PREF_KEY_DIRECT_ASR_PACK_ID, trimOrEmpty(packId)); }

    public static String readDirectAsrApiKey(Context ctx) {
        String key = getCeStr(ctx, PREF_KEY_DIRECT_ASR_API_KEY, "");
        if ((key == null || key.isEmpty())
                && RamblerDirectAsrEngine.MODE_GEMINI_AUDIO.equals(readDirectAsrMode(ctx))
                && RamblerByokCleanupEngine.PROVIDER_GEMINI.equals(readByokProvider(ctx))) {
            return readByokApiKey(ctx);
        }
        return key == null ? "" : key;
    }
    public static boolean writeDirectAsrApiKey(Context ctx, String apiKey) { return putCeStr(ctx, PREF_KEY_DIRECT_ASR_API_KEY, trimOrEmpty(apiKey)); }

    public static boolean hasUsableByokConfig(Context ctx) {
        if (ctx == null) return false;
        String key = readByokApiKey(ctx);
        return (key != null && !key.isEmpty())
                || (RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(readByokProvider(ctx))
                        && isLoopbackUrl(readByokEndpoint(ctx)));
    }

    public static boolean hasUsableDirectAsrConfig(Context ctx) {
        if (ctx == null) return false;
        String mode = readDirectAsrMode(ctx);
        if (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(mode)) {
            if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) return false;
            RamblerDirectAsrModelManager.ModelPackDescriptor pack =
                    RamblerDirectAsrModelManager.findPackById(readDirectAsrPackId(ctx));
            return pack != null && RamblerDirectAsrModelManager.isPackInstalled(ctx, pack);
        }
        String key = readDirectAsrApiKey(ctx);
        return (key != null && !key.isEmpty())
                || (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode) && isLoopbackUrl(readDirectAsrEndpoint(ctx)));
    }

    private static boolean isLoopbackUrl(String rawUrl) {
        String trimmed = trimOrEmpty(rawUrl);
        return !trimmed.isEmpty() && trimmed.toLowerCase(Locale.US).startsWith("http://")
                && RamblerByokCleanupEngine.isAllowedEndpoint(trimmed);
    }

    public static RamblerDirectAsrController.Config buildDirectAsrControllerConfig(Context ctx) {
        String mode = readDirectAsrMode(ctx);
        RamblerDirectAsrEngine.AsrConfig asrCfg = RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(mode)
                ? RamblerDirectAsrEngine.AsrConfig.forOnDeviceSherpa(readDirectAsrPackId(ctx))
                : (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode)
                        ? RamblerDirectAsrEngine.AsrConfig.forWhisperApi(
                                readDirectAsrEndpoint(ctx), readDirectAsrApiKey(ctx), readDirectAsrModel(ctx),
                                RamblerDirectAsrEngine.DEFAULT_WHISPER_LANGUAGE, 15000)
                        : RamblerDirectAsrEngine.AsrConfig.forGeminiAudio(readDirectAsrApiKey(ctx), readDirectAsrModel(ctx), 15000));
        return new RamblerDirectAsrController.Config(asrCfg, 60, true, readByokCleanupEnabled(ctx) ? buildByokCleanupConfig(ctx) : null);
    }

    // -------------------------------------------------------------------------
    // One-Time Upgrade Migrations & Seeded Contacts (CE-only)
    // -------------------------------------------------------------------------

    public static boolean migrateV3801DefaultsIfNeeded(Context ctx) {
        return runOnceMigration(ctx, PREF_KEY_V3801_DEFAULTS_MIGRATED, () -> {
            boolean ok = putCeBool(ctx, PREF_KEY_NATIVE_VOICE_TOOLBAR, false)
                    & putCeBool(ctx, PREF_KEY_AUTO_COLLAPSE_ON_MIC, false)
                    & putCeBool(ctx, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, false);
            if (readByokCleanupEnabled(ctx) && !hasUsableByokConfig(ctx)) ok &= writeByokCleanupEnabled(ctx, false);
            if (readDirectAsrEnabled(ctx) && !hasUsableDirectAsrConfig(ctx)) ok &= writeDirectAsrEnabled(ctx, false);
            return ok;
        });
    }

    public static boolean migrateV3901DefaultsIfNeeded(Context ctx) {
        return runOnceMigration(ctx, PREF_KEY_V3901_DEFAULTS_MIGRATED, () ->
                putCeBool(ctx, PREF_KEY_NATIVE_VOICE_TOOLBAR, true) & putCeBool(ctx, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, true));
    }

    public static boolean migrateV4010DefaultsIfNeeded(Context ctx) {
        return runOnceMigration(ctx, PREF_KEY_V4010_DEFAULTS_MIGRATED, () ->
                putCeBool(ctx, PREF_KEY_NATIVE_VOICE_TOOLBAR, false)
                        & putCeBool(ctx, PREF_KEY_AUTO_COLLAPSE_ON_MIC, false)
                        & putCeBool(ctx, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, false));
    }

    private static boolean runOnceMigration(Context ctx, String markerKey, BooleanSupplier body) {
        if (ctx == null || !isCredentialStorageUnlocked(ctx) || getCeBool(ctx, markerKey, false)) return false;
        boolean ok = body.getAsBoolean();
        if (ok) putCeBool(ctx, markerKey, true);
        RamblerFlagRuntime.seedApplicationContext(ctx);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static Set<String> readSeededContacts(Context ctx) {
        try {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(ctx);
            Set<String> stored = prefs == null ? null : prefs.getStringSet(PREF_KEY_SEEDED_CONTACTS, null);
            return stored == null ? Collections.emptySet() : new HashSet<>(stored);
        } catch (Throwable err) {
            logWarningSafely("Failed to read seeded contact names", err);
            return Collections.emptySet();
        }
    }

    public static boolean writeSeededContacts(Context ctx, Set<String> seeded) {
        return commitEdit(preferencesCredentialOnlyOrNull(ctx),
                ed -> ed.putStringSet(PREF_KEY_SEEDED_CONTACTS, seeded == null ? Collections.emptySet() : new HashSet<>(seeded)),
                "Failed to persist seeded contact names");
    }

    public static String normalizeVoiceTypingMode(String raw) {
        return normalizeVoiceTypingMode(null, raw);
    }

    public static String normalizeVoiceTypingMode(Context ctx, String raw) {
        if (raw == null) return VOICE_MODE_RAMBLER_PLUS;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case VOICE_MODE_STANDARD, "traditional", "basic" -> VOICE_MODE_STANDARD;
            case VOICE_MODE_OFFLINE, "hex" ->
                    isOfflineVoiceAvailable(ctx) ? VOICE_MODE_OFFLINE : VOICE_MODE_RAMBLER_PLUS;
            default -> VOICE_MODE_RAMBLER_PLUS;
        };
    }

    static String readRawVoiceTypingModeOrNull(Context ctx) {
        if (ctx == null) return null;
        SharedPreferences prefs = preferencesOrNull(ctx);
        return prefs == null ? null : prefs.getString(PREF_KEY_VOICE_TYPING_MODE, null);
    }

    public static String readVoiceTypingMode(Context ctx) {
        if (ctx == null) return VOICE_MODE_RAMBLER_PLUS;
        SharedPreferences prefs = preferencesOrNull(ctx);
        if (prefs != null && prefs.contains(PREF_KEY_VOICE_TYPING_MODE)) {
            String raw = prefs.getString(PREF_KEY_VOICE_TYPING_MODE, VOICE_MODE_RAMBLER_PLUS);
            String norm = normalizeVoiceTypingMode(ctx, raw);
            if (raw != null) {
                String trimmed = raw.trim().toLowerCase(Locale.US);
                if ((VOICE_MODE_OFFLINE.equals(trimmed) || "hex".equals(trimmed))
                        && !isOfflineVoiceAvailable(ctx)) {
                    writeVoiceTypingMode(ctx, VOICE_MODE_RAMBLER_PLUS);
                }
            }
            return norm;
        }
        try {
            SharedPreferences gb = ctx.getSharedPreferences(GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);
            if (gb != null) {
                if (gb.contains("pref_advanced_voice_typing_enabled")) {
                    if (!gb.getBoolean("pref_advanced_voice_typing_enabled", true)) {
                        return VOICE_MODE_STANDARD;
                    }
                } else if (gb.contains("gbpatches_advanced_voice_enabled")) {
                    if (!gb.getBoolean("gbpatches_advanced_voice_enabled", true)) {
                        return VOICE_MODE_STANDARD;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return VOICE_MODE_RAMBLER_PLUS;
    }

    public static boolean hasExplicitVoiceTypingMode(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences prefs = preferencesOrNull(ctx);
        return prefs != null && prefs.contains(PREF_KEY_VOICE_TYPING_MODE);
    }

    public static boolean writeVoiceTypingMode(Context ctx, String mode) {
        String norm = normalizeVoiceTypingMode(ctx, mode);
        boolean ok = putStr(ctx, PREF_KEY_VOICE_TYPING_MODE, norm);
        boolean isStandard = VOICE_MODE_STANDARD.equals(norm);
        try {
            SharedPreferences gb = ctx == null ? null
                    : ctx.getSharedPreferences(GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);
            if (gb != null) {
                SharedPreferences.Editor ed = gb.edit();
                String backend = isStandard ? "advanced" : "rambler";
                ed.putBoolean("pref_advanced_voice_typing_enabled", !isStandard);
                ed.putString("pref_advanced_voice_backend", backend);
                ed.putBoolean("gbpatches_advanced_voice_enabled", !isStandard);
                ed.putString("gbpatches_advanced_voice_backend", backend);
                ed.commit();
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> advRuntime = Class.forName(
                    "dev.jason.gboardpatches.extension.advancedvoice.GboardAdvancedVoiceRuntimeSettings");
            advRuntime.getMethod("invalidateCachedSnapshot").invoke(null);
        } catch (Throwable ignored) {}
        try {
            Class<?> offRuntime = Class.forName(
                    "dev.jason.gboardpatches.extension.rambler.GboardRamblerOfficialSelectionRuntime");
            offRuntime.getMethod("updateOfficialSelection", boolean.class).invoke(null, !isStandard);
        } catch (Throwable ignored) {}
        if (ctx != null) {
            writeGboardBoolean(ctx, "enable_jetson", !isStandard);
        }
        try {
            RamblerOfflineVoiceSelectorRuntime.refreshVoiceMicIcon();
        } catch (Throwable ignored) {}
        return ok;
    }

    public static boolean isOfflineVoiceMode(Context ctx) {
        return isOfflineVoiceAvailable(ctx) && VOICE_MODE_OFFLINE.equals(readVoiceTypingMode(ctx));
    }

    public static boolean isStandardVoiceMode(Context ctx) {
        return VOICE_MODE_STANDARD.equals(readVoiceTypingMode(ctx));
    }

    public static boolean isRamblerPlusVoiceMode(Context ctx) {
        return VOICE_MODE_RAMBLER_PLUS.equals(readVoiceTypingMode(ctx));
    }

    public static boolean clearSeededContacts(Context ctx) {
        return commitEdit(preferencesCredentialOnlyOrNull(ctx),
                ed -> ed.remove(PREF_KEY_SEEDED_CONTACTS), "Failed to clear seeded contact history");
    }

    // -------------------------------------------------------------------------
    // Typed Generic Preference Helpers
    // -------------------------------------------------------------------------

    private static boolean commitEdit(SharedPreferences prefs, Consumer<SharedPreferences.Editor> op, String errMsg) {
        if (prefs == null) return false;
        try {
            SharedPreferences.Editor ed = prefs.edit();
            op.accept(ed);
            return ed.commit();
        } catch (Throwable err) {
            if (errMsg != null) logWarningSafely(errMsg, err);
            return false;
        }
    }

    private static boolean getBool(Context ctx, String key, boolean def) { return readPrefBoolean(preferencesOrNull(ctx), key, def); }
    private static boolean putBool(Context ctx, String key, boolean v) { return commitEdit(preferencesOrNull(ctx), ed -> ed.putBoolean(key, v), "Failed to persist setting " + key); }
    private static boolean getCeBool(Context ctx, String key, boolean def) { return readPrefBoolean(preferencesCredentialOnlyOrNull(ctx), key, def); }
    private static boolean putCeBool(Context ctx, String key, boolean v) { return commitEdit(preferencesCredentialOnlyOrNull(ctx), ed -> ed.putBoolean(key, v), "Failed to persist setting " + key); }
    private static String getStr(Context ctx, String key, String def) { return readPrefString(preferencesOrNull(ctx), key, def); }
    private static boolean putStr(Context ctx, String key, String v) { return commitEdit(preferencesOrNull(ctx), ed -> ed.putString(key, v == null ? "" : v), "Failed to persist setting " + key); }
    private static String getCeStr(Context ctx, String key, String def) { return readPrefString(preferencesCredentialOnlyOrNull(ctx), key, def); }
    private static boolean putCeStr(Context ctx, String key, String v) { return commitEdit(preferencesCredentialOnlyOrNull(ctx), ed -> ed.putString(key, v == null ? "" : v), "Failed to persist credential setting " + key); }

    private static int getInt(Context ctx, String key, int def) {
        SharedPreferences prefs = preferencesOrNull(ctx);
        if (prefs == null) return def;
        try { return prefs.getInt(key, def); } catch (Throwable ignored) { return def; }
    }

    private static boolean putInt(Context ctx, String key, int v, String errMsg) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed.putInt(key, v), errMsg);
    }

    private static long getLong(Context ctx, String key, long def) {
        SharedPreferences prefs = preferencesOrNull(ctx);
        if (prefs == null) return def;
        try { return prefs.getLong(key, def); } catch (Throwable ignored) { return def; }
    }

    private static boolean putLong(Context ctx, String key, long v, String errMsg) {
        return commitEdit(preferencesOrNull(ctx), ed -> ed.putLong(key, v), errMsg);
    }

    private static float getFloat(Context ctx, String key, float def) {
        SharedPreferences prefs = preferencesOrNull(ctx);
        if (prefs == null) return def;
        try { return prefs.contains(key) ? prefs.getFloat(key, def) : def; } catch (Throwable ignored) { return def; }
    }

    private static boolean readPrefBoolean(SharedPreferences prefs, String key, boolean fallback) {
        Boolean val = readBooleanOrNull(prefs, key);
        return val != null ? val : fallback;
    }

    private static String readPrefString(SharedPreferences prefs, String key, String fallback) {
        if (prefs == null) return fallback;
        try {
            if (!prefs.contains(key)) return fallback;
            String value = prefs.getString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeLiveFlag(Context ctx, String key, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(ctx);
        boolean ok = writeLiveBoolean(ctx, key, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    private static boolean writeDedicatedFlag(
            Context ctx, String key, boolean enabled, boolean invalidateCache, boolean refreshLive) {
        RamblerFlagRuntime.seedApplicationContext(ctx);
        boolean ok = putBool(ctx, key, enabled);
        if (invalidateCache) RamblerFlagRuntime.invalidateToggleCache();
        if (refreshLive) RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    private static void writeCeFlag(Context ctx, String key, boolean enabled) {
        if (putCeBool(ctx, key, enabled)) {
            RamblerFlagRuntime.seedApplicationContext(ctx);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    private static String normalizeOneOf(String raw, String fallback, boolean trimIgnoreCase, String... allowed) {
        if (raw == null) return fallback;
        String candidate = trimIgnoreCase ? raw.trim() : raw;
        for (String opt : allowed) {
            if (trimIgnoreCase ? opt.equalsIgnoreCase(candidate) : opt.equals(candidate)) return opt;
        }
        return fallback;
    }

    private static String trimOrEmpty(String value) { return value == null ? "" : value.trim(); }
    private static float clampUnitFraction(float v, float def) { return (Float.isNaN(v) || Float.isInfinite(v)) ? def : Math.max(0f, Math.min(1f, v)); }
    private static float clampOrbCoord(float v, float def) { return (Float.isNaN(v) || Float.isInfinite(v) || v < 0f) ? def : Math.min(1f, v); }

    // -------------------------------------------------------------------------
    // Live Gboard Preference Sync
    // -------------------------------------------------------------------------

    private static boolean readLiveBoolean(Context ctx, String key, boolean fallback) {
        Boolean v = readBooleanOrNull(gboardBackingPreferencesOrNull(ctx), key);
        if (v != null) return v;
        v = readBooleanOrNull(defaultPreferencesOrNull(ctx), key);
        if (v != null) return v;
        v = readBooleanOrNull(preferencesOrNull(ctx), key);
        return v != null ? v : fallback;
    }

    private static boolean writeLiveBoolean(Context ctx, String key, boolean enabled) {
        try {
            boolean wroteGboard = writeGboardBoolean(ctx, key, enabled);
            SharedPreferences defaultPrefs = defaultPreferencesOrNull(ctx);
            boolean wroteDefault = defaultPrefs != null && defaultPrefs.edit().putBoolean(key, enabled).commit();
            SharedPreferences dedicated = preferencesOrNull(ctx);
            if (dedicated != null) dedicated.edit().putBoolean(key, enabled).apply();
            return wroteGboard || wroteDefault;
        } catch (Throwable err) {
            logWarningSafely("Failed to persist Rambler toggle " + key, err);
            return false;
        }
    }

    private static boolean writeGboardBoolean(Context ctx, String key, boolean enabled) {
        if (ctx == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) return false;
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(ctx);
            Object prefsInstance = bridge == null ? null : bridge.getInstance(ctx);
            if (prefsInstance == null) return false;
            if (bridge.writeBoolMethod != null) {
                bridge.writeBoolMethod.invoke(prefsInstance, key, Boolean.valueOf(enabled));
                return true;
            }
            SharedPreferences backing = bridge.resolveBackingSharedPreferences(prefsInstance);
            return backing != null && backing.edit().putBoolean(key, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    static Boolean readBooleanOrNull(SharedPreferences prefs, String key) {
        if (prefs == null || key == null) return null;
        try {
            if (!prefs.contains(key)) return null;
            try {
                return prefs.getBoolean(key, false);
            } catch (ClassCastException ignored) {
                Object raw = prefs.getAll().get(key);
                if (raw instanceof Boolean b) return b;
                if (raw instanceof String s) {
                    String t = s.trim();
                    if ("true".equalsIgnoreCase(t)) return Boolean.TRUE;
                    if ("false".equalsIgnoreCase(t)) return Boolean.FALSE;
                }
                return null;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static GboardPrefsBridge resolveGboardBridge(Context ctx) {
        String className = RamblerDynamicConfig.PREFS_CLASS;
        if (className == null || className.isEmpty()) return null;
        GboardPrefsBridge existing = cachedGboardBridge;
        if (existing != null && className.equals(existing.className)) return existing;
        ClassLoader loader = ctx.getClassLoader();
        if (loader == null) loader = RamblerEnhancementsSettings.class.getClassLoader();
        try {
            return cachedGboardBridge = GboardPrefsBridge.load(className, loader);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try { Log.w(TAG, message, throwable); } catch (Throwable ignored) {}
    }

    private static final class GboardPrefsBridge {
        final String className;
        final Class<?> prefsClass;
        final Method getInstanceMethod, writeBoolMethod, registerKeyListenerMethod;
        final Field singletonField;
        final Class<?> listenerInterface;
        volatile Field providerField;
        volatile Method providerGetMethod;

        private GboardPrefsBridge(
                String className, Class<?> prefsClass, Method getInstanceMethod, Field singletonField,
                Method writeBoolMethod, Method registerKeyListenerMethod, Class<?> listenerInterface) {
            this.className = className;
            this.prefsClass = prefsClass;
            this.getInstanceMethod = getInstanceMethod;
            this.singletonField = singletonField;
            this.writeBoolMethod = writeBoolMethod;
            this.registerKeyListenerMethod = registerKeyListenerMethod;
            this.listenerInterface = listenerInterface;
        }

        static GboardPrefsBridge load(String className, ClassLoader loader) throws Exception {
            Class<?> prefsClass = Class.forName(className, false, loader);
            Method getInstance = prefsClass.getMethod(RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD, Context.class);

            Field singleton = null;
            for (Field f : prefsClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && f.getType() == prefsClass) {
                    f.setAccessible(true);
                    singleton = f;
                    break;
                }
            }

            Method[] allMethods = prefsClass.getMethods();
            Arrays.sort(allMethods, Comparator.comparing(Method::getName));
            Method writeBool = null;
            List<Method> listenerCandidates = new ArrayList<>();
            for (Method m : allMethods) {
                if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 2 && params[0] == String.class && params[1] == boolean.class) {
                    String lower = m.getName().toLowerCase(Locale.US);
                    if ((writeBool == null || lower.contains("put") || lower.contains("write") || lower.contains("set"))
                            && (writeBool == null || !writeBool.getName().toLowerCase(Locale.US).contains("put"))) {
                        writeBool = m;
                    }
                } else if (params.length == 2 && params[0].isInterface() && params[1] == String.class
                        && isGboardPrefListenerInterface(params[0], prefsClass)) {
                    listenerCandidates.add(m);
                }
            }

            Method reg = selectRegisterListenerMethod(listenerCandidates);
            return new GboardPrefsBridge(className, prefsClass, getInstance, singleton, writeBool,
                    reg, reg == null ? null : reg.getParameterTypes()[0]);
        }

        private static Method selectRegisterListenerMethod(List<Method> candidates) {
            List<Method> eligible = new ArrayList<>(candidates.size());
            Method explicit = null;
            for (Method m : candidates) {
                String lower = m.getName().toLowerCase(Locale.US);
                if (lower.contains("unregister") || lower.contains("remove")) continue;
                eligible.add(m);
                if (explicit == null && (lower.contains("register") || lower.startsWith("add"))) explicit = m;
            }
            return explicit != null ? explicit : (eligible.size() == 1 ? eligible.get(0) : null);
        }

        private static boolean isGboardPrefListenerInterface(Class<?> candidate, Class<?> prefsClass) {
            int abstractCount = 0;
            boolean matches = false;
            for (Method m : candidate.getMethods()) {
                if (Modifier.isAbstract(m.getModifiers())) {
                    abstractCount++;
                    Class<?>[] params = m.getParameterTypes();
                    if (m.getReturnType() == void.class && params.length == 2
                            && params[0] == prefsClass && params[1] == String.class) {
                        matches = true;
                    }
                }
            }
            return abstractCount == 1 && matches;
        }

        Object getInstance(Context context) throws Exception {
            if (singletonField != null) {
                Object existing = singletonField.get(null);
                if (existing != null) return existing;
            }
            return getInstanceMethod.invoke(null, context);
        }

        SharedPreferences resolveBackingSharedPreferences(Object prefsInstance) {
            Field cachedField = providerField;
            Method cachedGet = providerGetMethod;
            if (cachedField != null && cachedGet != null) {
                try {
                    Object provider = cachedField.get(prefsInstance);
                    if (provider != null && cachedGet.invoke(provider) instanceof SharedPreferences sp) return sp;
                } catch (Throwable ignored) {}
            }
            for (Field f : prefsClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object provider = f.get(prefsInstance);
                    if (provider == null) continue;
                    if (provider instanceof SharedPreferences sp) return sp;
                    Method getMethod = provider.getClass().getMethod("get");
                    getMethod.setAccessible(true);
                    if (getMethod.invoke(provider) instanceof SharedPreferences sp) {
                        providerField = f;
                        providerGetMethod = getMethod;
                        return sp;
                    }
                } catch (Throwable ignored) {}
            }
            return null;
        }
    }
}
