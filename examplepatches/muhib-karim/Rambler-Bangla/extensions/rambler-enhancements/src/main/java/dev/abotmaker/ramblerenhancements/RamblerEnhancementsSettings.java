package dev.abotmaker.ramblerenhancements;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;

import org.json.JSONArray;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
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
    /** Shared store owned by GboardPatchesSettings (holds Rambler Auto Stop silence timeout). */
    public static final String GBOARD_PATCHES_PREF_FILE = "gboard_patches_settings";
    public static final String PREF_KEY_RAMBLER_AUTO_STOP_SECONDS =
            "pref_rambler_auto_stop_seconds";
    public static final int RAMBLER_AUTO_STOP_OFF = 0;
    public static final int MIN_RAMBLER_AUTO_STOP_SECONDS = 1;
    public static final int MAX_RAMBLER_AUTO_STOP_SECONDS = 59;

    public static final String PREF_KEY_USE_DICTIONARY_WORDS =
            "pref_rambler_use_dictionary_words";
    public static final String PREF_KEY_APPEND_ONLY = "pref_rambler_append_only";
    public static final String PREF_KEY_CURSOR_EDITING_ENABLED =
            "pref_rambler_cursor_editing_enabled";
    public static final String PREF_KEY_RESELECT_AFTER_EDIT =
            "pref_rambler_reselect_after_edit";
    public static final String PREF_KEY_SMART_CURSOR_AFTER_EDIT =
            "pref_rambler_smart_cursor_after_edit";
    public static final String PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO =
            "pref_rambler_preserve_transcript_on_undo";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_ENABLED =
            "pref_rambler_per_app_autocorrect_enabled";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_MODE =
            "pref_rambler_per_app_autocorrect_mode";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES =
            "pref_rambler_per_app_autocorrect_packages";
    public static final String PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED =
            "pref_rambler_per_app_autocorrect_intents_enabled";
    public static final String PREF_KEY_STRICT_BIASING_GUARD =
            "pref_rambler_strict_biasing_guard";
    public static final String PREF_KEY_DUAL_STREAM_ARBITRATION =
            "pref_rambler_dual_stream_arbitration";
    public static final String PREF_KEY_APP_CONTEXT_ENABLED =
            "pref_rambler_app_context_enabled";
    public static final String PREF_KEY_AUTO_PARALLEL_RETRY =
            "pref_rambler_auto_parallel_retry";
    public static final String PREF_KEY_MAX_SESSION_SECONDS =
            "pref_rambler_max_session_seconds";
    public static final String PREF_KEY_STRIP_TRAILING_PERIOD =
            "pref_rambler_strip_trailing_period";
    public static final String PREF_KEY_VOICE_SEND_ENABLED =
            "pref_rambler_voice_send_enabled";
    public static final String PREF_KEY_VOICE_SEND_TRIGGERS =
            "pref_rambler_voice_send_triggers";
    public static final String PREF_KEY_VOICE_SEARCH_ENABLED =
            "pref_rambler_voice_search_enabled";
    public static final String PREF_KEY_VOICE_SEARCH_TRIGGERS =
            "pref_rambler_voice_search_triggers";
    public static final String PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD =
            "pref_rambler_search_strip_trailing_period";
    public static final String PREF_KEY_AUTO_SEARCH_ON_COMMIT =
            "pref_rambler_auto_search_on_commit";
    public static final String PREF_KEY_AUTO_SEARCH_APPS =
            "pref_rambler_auto_search_apps_v1";
    public static final String PREF_KEY_HISTORY_ENABLED =
            "pref_rambler_history_enabled";
    public static final String PREF_KEY_STATS_ENABLED =
            "pref_rambler_stats_enabled";
    public static final String PREF_KEY_TYPING_BASELINE_WPM =
            "pref_rambler_typing_baseline_wpm";
    public static final String PREF_KEY_TOOLBAR_BUTTON_ENABLED =
            "pref_rambler_toolbar_button_enabled";
    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER =
            "pref_rambler_spacebar_long_press_rambler";
    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_MODE =
            "pref_rambler_spacebar_long_press_mode";
    public static final String PREF_KEY_DICTATION_HAPTICS_ENABLED =
            "pref_rambler_dictation_haptics_enabled";
    public static final String PREF_KEY_DICTATION_SOUNDS_ENABLED =
            "pref_rambler_dictation_sounds_enabled";
    public static final String PREF_KEY_DICTATION_SOUNDS_STYLE =
            "pref_rambler_dictation_sounds_style";
    public static final String PREF_KEY_DICTATION_SOUNDS_VOLUME =
            "pref_rambler_dictation_sounds_volume";
    public static final String PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY =
            "pref_rambler_dictation_sounds_headphones_only";
    public static final String PREF_KEY_SEEDED_CONTACTS =
            "pref_rambler_contacts_seeded_names";
    public static final String PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE =
            "pref_rambler_last_native_biasing_override";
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
    public static final String PREF_KEY_AMOLED_DARK_KEYBOARD =
            "pref_rambler_amoled_dark_keyboard";
    public static final String PREF_KEY_CLIPBOARD_DRAG_REORDER =
            "pref_rambler_clipboard_drag_reorder";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ENABLED =
            "pref_rambler_row_swipe_undo_enabled";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_MODE =
            "pref_rambler_row_swipe_undo_mode";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ROWS =
            "pref_rambler_row_swipe_undo_rows";
    // v40.3.0 — Ridmik-style Spacebar swipe language switch, Bluetooth low-latency audio,
    // rate-limit-proof updater cache & custom instruction credential-storage mirror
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
    public static final String PREF_KEY_UPDATE_API_ETAG =
            "pref_rambler_update_api_etag";
    public static final String PREF_KEY_UPDATE_CACHED_JSON =
            "pref_rambler_update_cached_json";
    public static final String PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS =
            "pref_rambler_update_rate_limit_reset_ms";
    public static final String PREF_KEY_HIDE_LAUNCHER_ICON =
            "pref_rambler_hide_launcher_icon";
    public static final String PREF_KEY_AUTO_CHECK_UPDATES =
            "pref_rambler_auto_check_updates";
    public static final String PREF_KEY_LAST_UPDATE_CHECK_MS =
            "pref_rambler_last_update_check_ms";
    public static final String PREF_KEY_LATEST_SEEN_TAG =
            "pref_rambler_latest_seen_tag";
    /**
     * Automatic "learn from my fixes" (opt-in). Off unless the user turns it on: it watches how
     * dictated text is edited afterwards and, after the same correction is seen twice, seeds the
     * corrected word into the voice dictionary.
     */
    public static final String PREF_KEY_AUTO_LEARN_FIXES =
            "pref_rambler_auto_learn_fixes";
    /** Whether a short confirmation toast is shown when a fix is learned. On by default. */
    public static final String PREF_KEY_AUTO_LEARN_TOAST =
            "pref_rambler_auto_learn_toast";
    public static final String PREF_KEY_AUTO_PUNCTUATION_ENABLED =
            "pref_rambler_auto_punctuation_enabled";
    public static final String PREF_KEY_AUTO_PUNCTUATION_MODE =
            "pref_rambler_auto_punctuation_mode";
    public static final String PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED =
            "pref_rambler_spoken_edit_commands_enabled";
    public static final String PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES =
            "pref_rambler_spoken_edit_bangla_aliases";
    public static final String PREF_KEY_BANGLA_ITN_ENABLED =
            "pref_rambler_bangla_itn_enabled";
    public static final String PREF_KEY_NATIVE_VOICE_TOOLBAR =
            "rambler_native_voice_toolbar_enabled";
    public static final String PREF_KEY_AUTO_COLLAPSE_ON_MIC =
            "rambler_auto_collapse_on_mic";
    public static final String PREF_KEY_DIRECT_TO_VOICE_TOOLBAR =
            "rambler_direct_to_voice_toolbar";
    // v40.1.0 — Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb
    public static final String PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED =
            "pref_rambler_floating_voice_toolbar_enabled";
    public static final String PREF_KEY_FLOATING_TOOLBAR_ORIENTATION =
            "pref_rambler_floating_toolbar_orientation";
    public static final String PREF_KEY_FLOATING_TOOLBAR_SHRUNK =
            "pref_rambler_floating_toolbar_shrunk";
    public static final String PREF_KEY_FLOATING_TOOLBAR_AUTO_START =
            "pref_rambler_floating_toolbar_auto_start";
    public static final String PREF_KEY_FLOATING_TOOLBAR_X_FRAC =
            "pref_rambler_floating_toolbar_x_frac";
    public static final String PREF_KEY_FLOATING_TOOLBAR_Y_FRAC =
            "pref_rambler_floating_toolbar_y_frac";
    public static final String PREF_KEY_FLOATING_ORB_X_FRAC =
            "pref_rambler_floating_orb_x_frac";
    public static final String PREF_KEY_FLOATING_ORB_Y_FRAC =
            "pref_rambler_floating_orb_y_frac";
    public static final String PREF_KEY_FLOATING_ORB_HINT_SHOWN =
            "pref_rambler_floating_orb_hint_shown";
    // v40.2.0 — Orb backspace chip, radial wheel quick actions & live voice commands
    public static final String PREF_KEY_ORB_BACKSPACE_CHIP_MODE =
            "pref_rambler_orb_backspace_chip_mode";
    public static final String PREF_KEY_RADIAL_WHEEL_QUICK_ACTIONS =
            "pref_rambler_radial_wheel_quick_actions";
    public static final String PREF_KEY_VOICE_CONTROL_COMMANDS =
            "pref_rambler_voice_control_commands";
    // v40.5.0 — Orb Mode 2.0 quick-send satellite chip, idle auto-dim & magnetic edge-snap
    public static final String PREF_KEY_ORB_SEND_CHIP_ENABLED =
            "pref_rambler_orb_send_chip_enabled";
    public static final String PREF_KEY_ORB_IDLE_DIM_ENABLED =
            "pref_rambler_orb_idle_dim_enabled";
    public static final String PREF_KEY_ORB_EDGE_SNAP_ENABLED =
            "pref_rambler_orb_edge_snap_enabled";
    // v40.6.0 — Orb Mode 2.5 swipe-to-edge side-dock handle (for Orb & Floating Toolbar)
    public static final String PREF_KEY_ORB_SIDE_DOCK_ENABLED =
            "pref_rambler_orb_side_dock_enabled";
    // v40.8.0 — Orb Mode 3.0 custom idle dim opacity slider & drag-reorderable toolbar buttons
    public static final String PREF_KEY_ORB_IDLE_DIM_ALPHA =
            "pref_rambler_orb_idle_dim_alpha";
    public static final String PREF_KEY_FLOATING_TOOLBAR_BUTTON_ORDER =
            "pref_rambler_floating_toolbar_button_order";
    // v40.10.0 — Customizable Settings (⚙) button destination on Orb & Floating Toolbar
    public static final String PREF_KEY_ORB_SETTINGS_TARGET =
            "pref_rambler_orb_settings_target";
    // Tier 3B — Optional Neural GER / BYOK AI post-commit cleanup (OFF by default; API key CE-only)
    public static final String PREF_KEY_BYOK_CLEANUP_ENABLED =
            "pref_rambler_byok_cleanup_enabled";
    public static final String PREF_KEY_BYOK_PROVIDER =
            "pref_rambler_byok_provider";
    public static final String PREF_KEY_BYOK_MODEL =
            "pref_rambler_byok_model";
    public static final String PREF_KEY_BYOK_ENDPOINT =
            "pref_rambler_byok_endpoint";
    public static final String PREF_KEY_BYOK_TIMEOUT_MS =
            "pref_rambler_byok_timeout_ms";
    public static final String PREF_KEY_BYOK_API_KEY =
            "pref_rambler_byok_api_key_ce";
    // Tier 4 — Optional Direct Bangladeshi Audio ASR engine (OFF by default; API key CE-only)
    public static final String PREF_KEY_DIRECT_ASR_ENABLED =
            "pref_rambler_direct_asr_enabled";
    public static final String PREF_KEY_DIRECT_ASR_MODE =
            "pref_rambler_direct_asr_mode";
    public static final String PREF_KEY_DIRECT_ASR_MODEL =
            "pref_rambler_direct_asr_model";
    public static final String PREF_KEY_DIRECT_ASR_ENDPOINT =
            "pref_rambler_direct_asr_endpoint";
    public static final String PREF_KEY_DIRECT_ASR_PACK_ID =
            "pref_rambler_direct_asr_pack_id";
    public static final String PREF_KEY_DIRECT_ASR_API_KEY =
            "pref_rambler_direct_asr_api_key_ce";
    public static final String PREF_KEY_V3801_DEFAULTS_MIGRATED =
            "pref_rambler_v3801_defaults_migrated";
    public static final String PREF_KEY_V3901_DEFAULTS_MIGRATED =
            "pref_rambler_v3901_defaults_migrated";
    public static final String PREF_KEY_V4010_DEFAULTS_MIGRATED =
            "pref_rambler_v4010_defaults_migrated";
    public static final String LAUNCHER_ACTIVITY_CLASS =
            "com.google.android.libraries.inputmethod.launcher.LauncherActivity";

    private static final String[] LIVE_TOGGLE_KEYS = {
            PREF_KEY_USE_DICTIONARY_WORDS,
            PREF_KEY_APPEND_ONLY,
            PREF_KEY_CURSOR_EDITING_ENABLED,
            PREF_KEY_RESELECT_AFTER_EDIT,
            PREF_KEY_SMART_CURSOR_AFTER_EDIT,
            PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO,
            PREF_KEY_APP_CONTEXT_ENABLED,
            PREF_KEY_AUTO_PARALLEL_RETRY,
            PREF_KEY_NATIVE_VOICE_TOOLBAR,
            PREF_KEY_AUTO_COLLAPSE_ON_MIC,
            PREF_KEY_DIRECT_TO_VOICE_TOOLBAR
    };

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
    public static final String DEFAULT_PER_APP_AUTOCORRECT_MODE =
            AUTOCORRECT_MODE_DISABLE_SELECTED;
    public static final boolean DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED = false;
    public static final boolean DEFAULT_APP_CONTEXT_ENABLED = true;
    public static final boolean DEFAULT_AUTO_PARALLEL_RETRY = false;
    public static final int DEFAULT_MAX_SESSION_SECONDS = 0; // 0 = Gboard stock default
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
    public static final String DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION =
            SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
    public static final String BLUETOOTH_AUDIO_MODE_PHONE_MIC = "phone_mic";
    public static final String BLUETOOTH_AUDIO_MODE_EARBUDS_FAST = "earbuds_fast";
    public static final String BLUETOOTH_AUDIO_MODE_STOCK = "stock";
    public static final String DEFAULT_BLUETOOTH_AUDIO_MODE = BLUETOOTH_AUDIO_MODE_PHONE_MIC;
    public static final int DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC = 30;
    public static final int MIN_BLUETOOTH_SCO_KEEP_WARM_SEC = 10;
    public static final int MAX_BLUETOOTH_SCO_KEEP_WARM_SEC = 120;
    public static final boolean DEFAULT_HIDE_LAUNCHER_ICON = false;
    public static final boolean DEFAULT_AUTO_CHECK_UPDATES = true;
    /**
     * Automatic learning is opt-in and starts OFF. It only ever adds a word after the same
     * correction has been seen twice, and it is capped per session and by the dictionary ceiling.
     */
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

    private static final ThreadLocal<Boolean> IN_GBOARD_PREFS_LOOKUP = new ThreadLocal<Boolean>();
    private static volatile GboardPrefsBridge cachedGboardBridge;
    private static volatile Object retainedGboardListener;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener retainedBackingListener;

    private RamblerEnhancementsSettings() {
    }

    static void clearGboardBridgeForTesting() {
        cachedGboardBridge = null;
        retainedGboardListener = null;
        retainedBackingListener = null;
    }

    /**
     * Returns the live {@link SharedPreferences} backing Gboard's internal {@code Preferences}
     * store ({@code qvt.e.get()} — Proto Preference v1), where native
     * {@code SwitchPreferenceCompat} controls in {@code setting_jetson_voice.xml} persist values.
     */
    public static SharedPreferences gboardBackingPreferencesOrNull(Context context) {
        if (context == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return null;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            if (bridge == null) {
                return null;
            }
            Object prefsInstance = bridge.getInstance(context);
            if (prefsInstance == null) {
                return null;
            }
            return bridge.resolveBackingSharedPreferences(prefsInstance);
        } catch (Throwable ignored) {
            return null;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    /**
     * Registers a live listener on Gboard's internal {@code Preferences} store ({@code qvt}) so
     * flipping any native {@code SwitchPreferenceCompat} on Gboard's "Rambler voice typing" screen
     * immediately refreshes runtime flags without restarting Gboard.
     *
     * @return {@code true} if attached directly to Gboard's live {@code Preferences} store.
     */
    public static boolean registerGboardToggleListener(Context context, Runnable onToggleChanged) {
        if (context == null || onToggleChanged == null
                || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return false;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            if (bridge == null) {
                return false;
            }
            Object prefsInstance = bridge.getInstance(context);
            if (prefsInstance == null) {
                return false;
            }
            if (bridge.registerKeyListenerMethod != null && bridge.listenerInterface != null) {
                Object proxy = Proxy.newProxyInstance(
                        bridge.listenerInterface.getClassLoader(),
                        new Class<?>[]{bridge.listenerInterface},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method method, Object[] args) {
                                String name = method.getName();
                                if ("equals".equals(name)) {
                                    return args != null && args.length == 1 && p == args[0];
                                }
                                if ("hashCode".equals(name)) {
                                    return System.identityHashCode(p);
                                }
                                if ("toString".equals(name)) {
                                    return "RamblerGboardToggleListener";
                                }
                                onToggleChanged.run();
                                return null;
                            }
                        });
                retainedGboardListener = proxy;
                for (String key : LIVE_TOGGLE_KEYS) {
                    bridge.registerKeyListenerMethod.invoke(prefsInstance, proxy, key);
                }
                return true;
            }
            SharedPreferences backing = bridge.resolveBackingSharedPreferences(prefsInstance);
            if (backing != null) {
                SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
                    if (isLiveToggleKey(key)) {
                        onToggleChanged.run();
                    }
                };
                retainedBackingListener = listener;
                backing.registerOnSharedPreferenceChangeListener(listener);
                return true;
            }
            return false;
        } catch (Throwable throwable) {
            logWarningSafely("Failed to attach Gboard Preferences live toggle listener", throwable);
            return false;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    /** Fallback Android default SharedPreferences ({@code <packageName>_preferences}). */
    public static SharedPreferences defaultPreferencesOrNull(Context context) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        String defaultName = base.getPackageName() + "_preferences";
        try {
            return base.getSharedPreferences(defaultName, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext()
                        .getSharedPreferences(defaultName, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open default SharedPreferences", throwable);
            return null;
        }
    }

    public static SharedPreferences preferencesOrNull(Context context) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        try {
            return base.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext()
                        .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open Rambler enhancements preferences", throwable);
            return null;
        }
    }

    /**
     * Opens the credential-encrypted (CE) {@link SharedPreferences} store ONLY, NEVER falling
     * back to device-protected (DE) storage. Returns {@code null} while the device is locked in
     * Direct Boot so sensitive/PII data (dictation history, learned fixes, backup payloads) is
     * never written to or read from unencrypted DE storage.
     */
    public static SharedPreferences preferencesCredentialOnlyOrNull(Context context) {
        return openCredentialOnlyPreferencesOrNull(context, PREF_FILE);
    }

    /**
     * Opens the credential-encrypted {@code gboard_patches_settings} store ONLY (never DE),
     * sharing the exact preference store read by {@code GboardRamblerAutoStopRuntime}.
     */
    public static SharedPreferences gboardPatchesPreferencesCredentialOnlyOrNull(Context context) {
        return openCredentialOnlyPreferencesOrNull(context, GBOARD_PATCHES_PREF_FILE);
    }

    private static SharedPreferences openCredentialOnlyPreferencesOrNull(
            Context context, String prefFile) {
        if (context == null || prefFile == null || prefFile.isEmpty()) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base;
        if (app != null && !app.isDeviceProtectedStorage()) {
            base = app;
        } else if (!context.isDeviceProtectedStorage()) {
            base = context;
        } else {
            return null;
        }
        try {
            android.os.UserManager um = base.getSystemService(android.os.UserManager.class);
            if (um != null && !um.isUserUnlocked()) {
                return null;
            }
            return base.getSharedPreferences(prefFile, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            return null;
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open credential-only preferences: " + prefFile, throwable);
            return null;
        }
    }

    public static boolean isCredentialStorageUnlocked(Context context) {
        return preferencesCredentialOnlyOrNull(context) != null;
    }

    public static boolean isLiveToggleKey(String key) {
        return PREF_KEY_USE_DICTIONARY_WORDS.equals(key)
                || PREF_KEY_APPEND_ONLY.equals(key)
                || PREF_KEY_CURSOR_EDITING_ENABLED.equals(key)
                || PREF_KEY_RESELECT_AFTER_EDIT.equals(key)
                || PREF_KEY_SMART_CURSOR_AFTER_EDIT.equals(key)
                || PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO.equals(key)
                || PREF_KEY_APP_CONTEXT_ENABLED.equals(key)
                || PREF_KEY_AUTO_PARALLEL_RETRY.equals(key)
                || PREF_KEY_NATIVE_VOICE_TOOLBAR.equals(key)
                || PREF_KEY_AUTO_COLLAPSE_ON_MIC.equals(key)
                || PREF_KEY_DIRECT_TO_VOICE_TOOLBAR.equals(key);
    }

    public static boolean readUseDictionaryWords(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_USE_DICTIONARY_WORDS, DEFAULT_USE_DICTIONARY_WORDS);
    }

    public static boolean readAppendOnly(Context context) {
        return readLiveBoolean(context, PREF_KEY_APPEND_ONLY, DEFAULT_APPEND_ONLY);
    }

    public static boolean readCursorEditingEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_CURSOR_EDITING_ENABLED, DEFAULT_CURSOR_EDITING_ENABLED);
    }

    public static boolean readReselectAfterEditEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_RESELECT_AFTER_EDIT, DEFAULT_RESELECT_AFTER_EDIT);
    }

    public static boolean readSmartCursorAfterEditEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_SMART_CURSOR_AFTER_EDIT, DEFAULT_SMART_CURSOR_AFTER_EDIT);
    }

    public static boolean readPreserveTranscriptOnUndoEnabled(Context context) {
        boolean fallback = RamblerHiddenFlagOverrideRuntime.isEnabled(
                context,
                RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG,
                DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO);
        return readLiveBoolean(
                context, PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO, fallback);
    }

    public static boolean readAppContextEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_APP_CONTEXT_ENABLED, DEFAULT_APP_CONTEXT_ENABLED);
    }

    public static boolean readAutoParallelRetryEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_AUTO_PARALLEL_RETRY, DEFAULT_AUTO_PARALLEL_RETRY);
    }

    public static int readMaxSessionSeconds(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_MAX_SESSION_SECONDS;
        }
        try {
            return normalizeMaxSessionSeconds(
                    prefs.getInt(PREF_KEY_MAX_SESSION_SECONDS, DEFAULT_MAX_SESSION_SECONDS));
        } catch (Throwable ignored) {
            return DEFAULT_MAX_SESSION_SECONDS;
        }
    }

    public static int normalizeMaxSessionSeconds(int seconds) {
        if (seconds <= 0) {
            return 0;
        }
        if (seconds < MIN_CUSTOM_SESSION_SECONDS) {
            return MIN_CUSTOM_SESSION_SECONDS;
        }
        return Math.min(seconds, MAX_CUSTOM_SESSION_SECONDS);
    }

    public static boolean isValidRamblerAutoStopSeconds(int seconds) {
        return seconds == RAMBLER_AUTO_STOP_OFF
                || (seconds >= MIN_RAMBLER_AUTO_STOP_SECONDS
                && seconds <= MAX_RAMBLER_AUTO_STOP_SECONDS);
    }

    /**
     * Reads Rambler silence auto-stop timeout (0 = Off, 1..59 seconds) from the shared
     * {@code gboard_patches_settings} store read by {@code GboardRamblerAutoStopRuntime}.
     */
    public static int readRamblerAutoStopSeconds(Context context) {
        SharedPreferences prefs = gboardPatchesPreferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return RAMBLER_AUTO_STOP_OFF;
        }
        try {
            if (!prefs.contains(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS)) {
                return RAMBLER_AUTO_STOP_OFF;
            }
            int seconds;
            try {
                seconds = prefs.getInt(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS, RAMBLER_AUTO_STOP_OFF);
            } catch (ClassCastException wrongType) {
                Object raw = prefs.getAll().get(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS);
                if (raw instanceof Number number) {
                    long value = number.longValue();
                    if (value != number.doubleValue()
                            || value < RAMBLER_AUTO_STOP_OFF
                            || value > MAX_RAMBLER_AUTO_STOP_SECONDS) {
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

    public static boolean readStripTrailingPeriod(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_STRIP_TRAILING_PERIOD, DEFAULT_STRIP_TRAILING_PERIOD);
    }

    public static boolean readVoiceSendEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_VOICE_SEND_ENABLED, DEFAULT_VOICE_SEND_ENABLED);
    }

    public static String readVoiceSendTriggers(Context context) {
        return readDedicatedString(
                context, PREF_KEY_VOICE_SEND_TRIGGERS, DEFAULT_VOICE_SEND_TRIGGERS);
    }

    public static boolean readVoiceSearchEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_VOICE_SEARCH_ENABLED, DEFAULT_VOICE_SEARCH_ENABLED);
    }

    public static String readVoiceSearchTriggers(Context context) {
        return readDedicatedString(
                context, PREF_KEY_VOICE_SEARCH_TRIGGERS, DEFAULT_VOICE_SEARCH_TRIGGERS);
    }

    public static boolean readSearchStripTrailingPeriod(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD,
                DEFAULT_SEARCH_STRIP_TRAILING_PERIOD);
    }

    public static boolean readAutoSearchOnCommitEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_SEARCH_ON_COMMIT, DEFAULT_AUTO_SEARCH_ON_COMMIT);
    }

    public static Set<String> readAutoSearchApps(Context context) {
        String raw = readDedicatedString(context, PREF_KEY_AUTO_SEARCH_APPS, "");
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptySet();
        }
        try {
            JSONArray array = new JSONArray(raw);
            LinkedHashSet<String> out = new LinkedHashSet<String>();
            for (int i = 0; i < array.length(); i++) {
                String pkg = array.optString(i, "").trim();
                if (!pkg.isEmpty()) {
                    out.add(pkg);
                }
            }
            return Collections.unmodifiableSet(out);
        } catch (Throwable err) {
            logWarningSafely("Failed to parse auto-search app list", err);
            return Collections.emptySet();
        }
    }

    public static boolean isAutoSearchAppSelected(Context context, String packageName) {
        if (context == null || packageName == null) {
            return false;
        }
        String trimmed = packageName.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        return readAutoSearchApps(context).contains(trimmed);
    }

    public static boolean readHistoryEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_HISTORY_ENABLED, DEFAULT_HISTORY_ENABLED);
    }

    public static boolean readStatsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_STATS_ENABLED, DEFAULT_STATS_ENABLED);
    }

    public static boolean readToolbarButtonEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_TOOLBAR_BUTTON_ENABLED, DEFAULT_TOOLBAR_BUTTON_ENABLED);
    }

    /**
     * Whether automatic "learn from my fixes" is enabled. Defaults to {@code false}: nothing is
     * tracked until the user opts in from Rambler Enhancements settings.
     */
    public static boolean readAutoLearnFixesEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_LEARN_FIXES, DEFAULT_AUTO_LEARN_FIXES);
    }

    public static boolean readAutoLearnToastEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_LEARN_TOAST, DEFAULT_AUTO_LEARN_TOAST);
    }

    public static boolean readAutoPunctuationEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_PUNCTUATION_ENABLED, DEFAULT_AUTO_PUNCTUATION_ENABLED);
    }

    public static String normalizeAutoPunctuationMode(String mode) {
        if (AUTO_PUNCTUATION_MODE_DARI_ONLY.equals(mode)) {
            return AUTO_PUNCTUATION_MODE_DARI_ONLY;
        }
        if (AUTO_PUNCTUATION_MODE_OFF.equals(mode)) {
            return AUTO_PUNCTUATION_MODE_OFF;
        }
        return AUTO_PUNCTUATION_MODE_SMART;
    }

    public static String readAutoPunctuationMode(Context context) {
        return normalizeAutoPunctuationMode(readDedicatedString(
                context, PREF_KEY_AUTO_PUNCTUATION_MODE, DEFAULT_AUTO_PUNCTUATION_MODE));
    }

    public static boolean readSpokenEditCommandsEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED,
                DEFAULT_SPOKEN_EDIT_COMMANDS_ENABLED);
    }

    public static boolean readSpokenEditBanglaAliases(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES,
                DEFAULT_SPOKEN_EDIT_BANGLA_ALIASES);
    }

    public static boolean readSpokenEditBanglaAliasesEnabled(Context context) {
        return readSpokenEditBanglaAliases(context);
    }

    public static boolean readBanglaItnEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_BANGLA_ITN_ENABLED, DEFAULT_BANGLA_ITN_ENABLED);
    }

    public static boolean readSpacebarLongPressRamblerEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER,
                DEFAULT_SPACEBAR_LONG_PRESS_RAMBLER);
    }

    public static String normalizeSpacebarLongPressMode(String mode) {
        if (SPACEBAR_MODE_HOLD.equals(mode)) {
            return SPACEBAR_MODE_HOLD;
        }
        if (SPACEBAR_MODE_TOGGLE.equals(mode)) {
            return SPACEBAR_MODE_TOGGLE;
        }
        return SPACEBAR_MODE_HYBRID;
    }

    public static String readSpacebarLongPressMode(Context context) {
        return normalizeSpacebarLongPressMode(readDedicatedString(
                context,
                PREF_KEY_SPACEBAR_LONG_PRESS_MODE,
                DEFAULT_SPACEBAR_LONG_PRESS_MODE));
    }

    public static boolean readDictationHapticsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_DICTATION_HAPTICS_ENABLED, DEFAULT_DICTATION_HAPTICS_ENABLED);
    }

    public static boolean readDictationSoundsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_DICTATION_SOUNDS_ENABLED, DEFAULT_DICTATION_SOUNDS_ENABLED);
    }

    public static String normalizeDictationSoundsStyle(String style) {
        if (SOUND_STYLE_CLICK.equals(style)) {
            return SOUND_STYLE_CLICK;
        }
        if (SOUND_STYLE_WOOD.equals(style)) {
            return SOUND_STYLE_WOOD;
        }
        if (SOUND_STYLE_THOCK.equals(style)) {
            return SOUND_STYLE_THOCK;
        }
        if (SOUND_STYLE_CLASSIC.equals(style)) {
            return SOUND_STYLE_CLASSIC;
        }
        return SOUND_STYLE_SOFT;
    }

    public static String readDictationSoundsStyle(Context context) {
        return normalizeDictationSoundsStyle(readDedicatedString(
                context, PREF_KEY_DICTATION_SOUNDS_STYLE, DEFAULT_DICTATION_SOUNDS_STYLE));
    }

    public static String normalizeDictationSoundsVolume(String volume) {
        if (SOUND_VOLUME_MEDIUM.equals(volume)) {
            return SOUND_VOLUME_MEDIUM;
        }
        if (SOUND_VOLUME_LOUD.equals(volume)) {
            return SOUND_VOLUME_LOUD;
        }
        return SOUND_VOLUME_SUBTLE;
    }

    public static String readDictationSoundsVolume(Context context) {
        return normalizeDictationSoundsVolume(readDedicatedString(
                context, PREF_KEY_DICTATION_SOUNDS_VOLUME, DEFAULT_DICTATION_SOUNDS_VOLUME));
    }

    public static boolean readDictationSoundsHeadphonesOnly(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY,
                DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY);
    }

    public static boolean readStrictBiasingGuardEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_STRICT_BIASING_GUARD, DEFAULT_STRICT_BIASING_GUARD);
    }

    public static boolean readDualStreamArbitrationEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_DUAL_STREAM_ARBITRATION, DEFAULT_DUAL_STREAM_ARBITRATION);
    }

    public static boolean readUnlimitedUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_UNLIMITED_UNDO_ENABLED, DEFAULT_UNLIMITED_UNDO_ENABLED);
    }

    public static boolean readProactiveUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_PROACTIVE_UNDO_ENABLED, DEFAULT_PROACTIVE_UNDO_ENABLED);
    }

    public static boolean readFrequentEmojisEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_FREQUENT_EMOJIS_ENABLED, DEFAULT_FREQUENT_EMOJIS_ENABLED);
    }

    public static boolean readEmojiKitchenBrowseEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED);
    }

    public static boolean readUnlimitedTranslateEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, DEFAULT_UNLIMITED_TRANSLATE_ENABLED);
    }

    public static boolean readSpellCheckerChipsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, DEFAULT_SPELL_CHECKER_CHIPS_ENABLED);
    }

    public static boolean readGoogleSansFlexEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, DEFAULT_GOOGLE_SANS_FLEX_ENABLED);
    }

    public static int readTypingBaselineWpm(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_TYPING_BASELINE_WPM;
        }
        try {
            return clampTypingBaselineWpm(
                    prefs.getInt(PREF_KEY_TYPING_BASELINE_WPM, DEFAULT_TYPING_BASELINE_WPM));
        } catch (Throwable ignored) {
            return DEFAULT_TYPING_BASELINE_WPM;
        }
    }

    public static int clampTypingBaselineWpm(int wpm) {
        if (wpm < MIN_TYPING_BASELINE_WPM) {
            return MIN_TYPING_BASELINE_WPM;
        }
        return Math.min(wpm, MAX_TYPING_BASELINE_WPM);
    }

    public static boolean writeUseDictionaryWords(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        final boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(context, PREF_KEY_USE_DICTIONARY_WORDS, enabled));
        boolean hadNativeOverride = !readLastNativeBiasingOverride(context).isEmpty();
        if (hadNativeOverride) {
            writeLastNativeBiasingOverride(context, Boolean.toString(enabled));
        }
        boolean syncedNative = RamblerFlagRuntime.syncSendWordsNativeOverride(context, enabled);
        if (syncedNative && !hadNativeOverride) {
            writeLastNativeBiasingOverride(context, Boolean.toString(enabled));
        }
        RamblerPreferenceLauncher.syncLiveBiasingSwitchUi(enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok[0];
    }

    static boolean syncUseDictionaryWordsFromNativeOverride(Context context, boolean enabled) {
        // Persist the marker before writing live prefs and suppress listener re-entry so tapping
        // Gboard's native switch performs a single flag recompute instead of re-entering flag.x().
        writeLastNativeBiasingOverride(context, Boolean.toString(enabled));
        final boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(context, PREF_KEY_USE_DICTIONARY_WORDS, enabled));
        return ok[0];
    }

    static String readLastNativeBiasingOverride(Context context) {
        String value = readDedicatedString(context, PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE, "");
        return value == null ? "" : value.trim();
    }

    static boolean writeLastNativeBiasingOverride(Context context, String value) {
        return writeDedicatedString(
                context, PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE, value == null ? "" : value.trim());
    }

    public static boolean writeStrictBiasingGuardEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_STRICT_BIASING_GUARD, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeDualStreamArbitrationEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_DUAL_STREAM_ARBITRATION, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeDictationSoundsEnabled(Context context, boolean enabled) {
        if (!enabled) {
            RamblerDictationSounds.release();
        }
        return writeDedicatedBoolean(context, PREF_KEY_DICTATION_SOUNDS_ENABLED, enabled);
    }

    public static boolean writeDictationSoundsStyle(Context context, String style) {
        return writeDedicatedString(
                context,
                PREF_KEY_DICTATION_SOUNDS_STYLE,
                normalizeDictationSoundsStyle(style));
    }

    public static boolean writeDictationSoundsVolume(Context context, String volume) {
        return writeDedicatedString(
                context,
                PREF_KEY_DICTATION_SOUNDS_VOLUME,
                normalizeDictationSoundsVolume(volume));
    }

    public static boolean writeDictationSoundsHeadphonesOnly(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY, enabled);
    }

    public static boolean writeUnlimitedUndoEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_UNLIMITED_UNDO_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeProactiveUndoEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_PROACTIVE_UNDO_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeFrequentEmojisEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_FREQUENT_EMOJIS_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeEmojiKitchenBrowseEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeUnlimitedTranslateEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_UNLIMITED_TRANSLATE_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        return ok;
    }

    public static boolean writeSpellCheckerChipsEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_SPELL_CHECKER_CHIPS_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeGoogleSansFlexEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_GOOGLE_SANS_FLEX_ENABLED, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeAppendOnly(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_APPEND_ONLY, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeCursorEditingEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_CURSOR_EDITING_ENABLED, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeReselectAfterEditEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_RESELECT_AFTER_EDIT, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeSmartCursorAfterEditEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_SMART_CURSOR_AFTER_EDIT, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writePreserveTranscriptOnUndoEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        final boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(
                        context, PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO, enabled));
        RamblerHiddenFlagOverrideRuntime.setEnabled(
                context, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok[0];
    }

    public static boolean writeAppContextEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_APP_CONTEXT_ENABLED, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeAutoParallelRetryEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_AUTO_PARALLEL_RETRY, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeMaxSessionSeconds(Context context, int seconds) {
        RamblerFlagRuntime.seedApplicationContext(context);
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        boolean ok = prefs.edit()
                .putInt(PREF_KEY_MAX_SESSION_SECONDS, normalizeMaxSessionSeconds(seconds))
                .commit();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeRamblerAutoStopSeconds(Context context, int seconds) {
        if (!isValidRamblerAutoStopSeconds(seconds)) {
            return false;
        }
        SharedPreferences prefs = gboardPatchesPreferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.edit().putInt(PREF_KEY_RAMBLER_AUTO_STOP_SECONDS, seconds).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean writeStripTrailingPeriod(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_STRIP_TRAILING_PERIOD, enabled);
    }

    public static boolean writeVoiceSendEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_VOICE_SEND_ENABLED, enabled);
    }

    public static boolean writeVoiceSendTriggers(Context context, String triggers) {
        String normalized = triggers == null ? "" : triggers.trim();
        return writeDedicatedString(context, PREF_KEY_VOICE_SEND_TRIGGERS, normalized);
    }

    public static boolean writeVoiceSearchEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_VOICE_SEARCH_ENABLED, enabled);
    }

    public static boolean writeVoiceSearchTriggers(Context context, String triggers) {
        String normalized = triggers == null ? "" : triggers.trim();
        return writeDedicatedString(context, PREF_KEY_VOICE_SEARCH_TRIGGERS, normalized);
    }

    public static boolean writeSearchStripTrailingPeriod(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD, enabled);
    }

    public static boolean writeAutoSearchOnCommitEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_SEARCH_ON_COMMIT, enabled);
    }

    public static boolean writeAutoSearchApps(Context context, Collection<String> packages) {
        LinkedHashSet<String> cleaned = new LinkedHashSet<String>();
        if (packages != null) {
            for (String pkg : packages) {
                if (pkg != null && !pkg.trim().isEmpty()) {
                    cleaned.add(pkg.trim());
                }
            }
        }
        JSONArray array = new JSONArray();
        for (String pkg : cleaned) {
            array.put(pkg);
        }
        return writeDedicatedString(context, PREF_KEY_AUTO_SEARCH_APPS, array.toString());
    }

    public static boolean writeHistoryEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_HISTORY_ENABLED, enabled);
    }

    public static boolean writeStatsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_STATS_ENABLED, enabled);
    }

    /**
     * Turns automatic "learn from my fixes" on or off. Turning it off stops tracking immediately and
     * drops any half-observed span; words already learned stay in the voice dictionary until the
     * user clears them.
     */
    public static boolean writeAutoLearnFixesEnabled(Context context, boolean enabled) {
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_AUTO_LEARN_FIXES, enabled);
        if (!enabled) {
            RamblerLearnedFixesTracker.finishTracking();
        }
        return ok;
    }

    public static boolean writeAutoLearnToastEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_LEARN_TOAST, enabled);
    }

    public static boolean writeAutoPunctuationEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_PUNCTUATION_ENABLED, enabled);
    }

    public static boolean writeAutoPunctuationMode(Context context, String mode) {
        return writeDedicatedString(
                context, PREF_KEY_AUTO_PUNCTUATION_MODE, normalizeAutoPunctuationMode(mode));
    }

    public static boolean writeSpokenEditCommandsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED, enabled);
    }

    public static boolean writeSpokenEditBanglaAliases(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES, enabled);
    }

    public static boolean writeSpokenEditBanglaAliasesEnabled(Context context, boolean enabled) {
        return writeSpokenEditBanglaAliases(context, enabled);
    }

    public static boolean writeBanglaItnEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_BANGLA_ITN_ENABLED, enabled);
    }

    public static boolean writeToolbarButtonEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_TOOLBAR_BUTTON_ENABLED, enabled);
    }

    public static boolean readNativeVoiceToolbarEnabled(Context context) {
        return readCredentialBoolean(
                context, PREF_KEY_NATIVE_VOICE_TOOLBAR, DEFAULT_NATIVE_VOICE_TOOLBAR);
    }

    public static void writeNativeVoiceToolbarEnabled(Context context, boolean enabled) {
        if (writeCredentialBoolean(context, PREF_KEY_NATIVE_VOICE_TOOLBAR, enabled)) {
            RamblerFlagRuntime.seedApplicationContext(context);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    public static boolean readAutoCollapseOnMic(Context context) {
        return readCredentialBoolean(
                context, PREF_KEY_AUTO_COLLAPSE_ON_MIC, DEFAULT_AUTO_COLLAPSE_ON_MIC);
    }

    public static void writeAutoCollapseOnMic(Context context, boolean enabled) {
        if (writeCredentialBoolean(context, PREF_KEY_AUTO_COLLAPSE_ON_MIC, enabled)) {
            RamblerFlagRuntime.seedApplicationContext(context);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    public static boolean readDirectToVoiceToolbar(Context context) {
        return readCredentialBoolean(
                context, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, DEFAULT_DIRECT_TO_VOICE_TOOLBAR);
    }

    public static void writeDirectToVoiceToolbar(Context context, boolean enabled) {
        if (writeCredentialBoolean(context, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, enabled)) {
            RamblerFlagRuntime.seedApplicationContext(context);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    public static boolean readFloatingVoiceToolbarEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED,
                DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED);
    }

    public static boolean writeFloatingVoiceToolbarEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(
                context, PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED, enabled);
    }

    public static String normalizeFloatingToolbarOrientation(String orientation) {
        if (orientation != null
                && FLOATING_ORIENTATION_HORIZONTAL.equalsIgnoreCase(orientation.trim())) {
            return FLOATING_ORIENTATION_HORIZONTAL;
        }
        return FLOATING_ORIENTATION_VERTICAL;
    }

    public static String readFloatingToolbarOrientation(Context context) {
        return normalizeFloatingToolbarOrientation(readDedicatedString(
                context,
                PREF_KEY_FLOATING_TOOLBAR_ORIENTATION,
                DEFAULT_FLOATING_TOOLBAR_ORIENTATION));
    }

    public static boolean writeFloatingToolbarOrientation(Context context, String orientation) {
        return writeDedicatedString(
                context,
                PREF_KEY_FLOATING_TOOLBAR_ORIENTATION,
                normalizeFloatingToolbarOrientation(orientation));
    }

    public static boolean readFloatingToolbarShrunk(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_FLOATING_TOOLBAR_SHRUNK,
                DEFAULT_FLOATING_TOOLBAR_SHRUNK);
    }

    public static boolean writeFloatingToolbarShrunk(Context context, boolean shrunk) {
        return writeDedicatedBoolean(context, PREF_KEY_FLOATING_TOOLBAR_SHRUNK, shrunk);
    }

    public static boolean readFloatingToolbarAutoStart(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_FLOATING_TOOLBAR_AUTO_START,
                DEFAULT_FLOATING_TOOLBAR_AUTO_START);
    }

    public static boolean writeFloatingToolbarAutoStart(Context context, boolean autoStart) {
        return writeDedicatedBoolean(context, PREF_KEY_FLOATING_TOOLBAR_AUTO_START, autoStart);
    }

    public static float readFloatingToolbarXFrac(Context context) {
        float val = readDedicatedFloat(
                context, PREF_KEY_FLOATING_TOOLBAR_X_FRAC, DEFAULT_FLOATING_TOOLBAR_X_FRAC);
        return clampUnitFraction(val, DEFAULT_FLOATING_TOOLBAR_X_FRAC);
    }

    public static float readFloatingToolbarYFrac(Context context) {
        float val = readDedicatedFloat(
                context, PREF_KEY_FLOATING_TOOLBAR_Y_FRAC, DEFAULT_FLOATING_TOOLBAR_Y_FRAC);
        return clampUnitFraction(val, DEFAULT_FLOATING_TOOLBAR_Y_FRAC);
    }

    public static boolean writeFloatingToolbarPosition(
            Context context, float xFrac, float yFrac) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            float clampedX = clampUnitFraction(xFrac, DEFAULT_FLOATING_TOOLBAR_X_FRAC);
            float clampedY = clampUnitFraction(yFrac, DEFAULT_FLOATING_TOOLBAR_Y_FRAC);
            return prefs.edit()
                    .putFloat(PREF_KEY_FLOATING_TOOLBAR_X_FRAC, clampedX)
                    .putFloat(PREF_KEY_FLOATING_TOOLBAR_Y_FRAC, clampedY)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist floating toolbar position", err);
            return false;
        }
    }

    public static float readFloatingOrbXFrac(Context context) {
        float val = readDedicatedFloat(
                context, PREF_KEY_FLOATING_ORB_X_FRAC, DEFAULT_FLOATING_ORB_X_FRAC);
        if (Float.isNaN(val) || Float.isInfinite(val) || val < 0f) {
            return DEFAULT_FLOATING_ORB_X_FRAC;
        }
        return Math.min(1f, val);
    }

    public static float readFloatingOrbYFrac(Context context) {
        float val = readDedicatedFloat(
                context, PREF_KEY_FLOATING_ORB_Y_FRAC, DEFAULT_FLOATING_ORB_Y_FRAC);
        if (Float.isNaN(val) || Float.isInfinite(val) || val < 0f) {
            return DEFAULT_FLOATING_ORB_Y_FRAC;
        }
        return Math.min(1f, val);
    }

    public static boolean writeFloatingOrbPosition(Context context, float xFrac, float yFrac) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            float clampedX = clampUnitFraction(xFrac, 0.5f);
            float clampedY = clampUnitFraction(yFrac, 0.5f);
            return prefs.edit()
                    .putFloat(PREF_KEY_FLOATING_ORB_X_FRAC, clampedX)
                    .putFloat(PREF_KEY_FLOATING_ORB_Y_FRAC, clampedY)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist floating orb position", err);
            return false;
        }
    }

    public static boolean readFloatingOrbHintShown(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_FLOATING_ORB_HINT_SHOWN, DEFAULT_FLOATING_ORB_HINT_SHOWN);
    }

    public static boolean writeFloatingOrbHintShown(Context context, boolean shown) {
        return writeDedicatedBoolean(context, PREF_KEY_FLOATING_ORB_HINT_SHOWN, shown);
    }

    public static String normalizeOrbBackspaceChipMode(String mode) {
        if (mode == null) {
            return DEFAULT_ORB_BACKSPACE_CHIP_MODE;
        }
        String trimmed = mode.trim();
        if (ORB_BACKSPACE_CHIP_SMART.equalsIgnoreCase(trimmed)) {
            return ORB_BACKSPACE_CHIP_SMART;
        }
        if (ORB_BACKSPACE_CHIP_AUTO.equalsIgnoreCase(trimmed)) {
            return ORB_BACKSPACE_CHIP_AUTO;
        }
        if (ORB_BACKSPACE_CHIP_ALWAYS.equalsIgnoreCase(trimmed)) {
            return ORB_BACKSPACE_CHIP_ALWAYS;
        }
        if (ORB_BACKSPACE_CHIP_OFF.equalsIgnoreCase(trimmed)) {
            return ORB_BACKSPACE_CHIP_OFF;
        }
        return DEFAULT_ORB_BACKSPACE_CHIP_MODE;
    }

    public static String readOrbBackspaceChipMode(Context context) {
        return normalizeOrbBackspaceChipMode(readDedicatedString(
                context, PREF_KEY_ORB_BACKSPACE_CHIP_MODE, DEFAULT_ORB_BACKSPACE_CHIP_MODE));
    }

    public static boolean writeOrbBackspaceChipMode(Context context, String mode) {
        return writeDedicatedString(
                context, PREF_KEY_ORB_BACKSPACE_CHIP_MODE, normalizeOrbBackspaceChipMode(mode));
    }

    public static boolean readOrbSendChipEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_ORB_SEND_CHIP_ENABLED, DEFAULT_ORB_SEND_CHIP_ENABLED);
    }

    public static boolean writeOrbSendChipEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_ORB_SEND_CHIP_ENABLED, enabled);
    }

    public static boolean readOrbIdleDimEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_ORB_IDLE_DIM_ENABLED, DEFAULT_ORB_IDLE_DIM_ENABLED);
    }

    public static boolean writeOrbIdleDimEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_ORB_IDLE_DIM_ENABLED, enabled);
    }

    public static float clampOrbIdleDimAlpha(float alpha) {
        if (Float.isNaN(alpha) || Float.isInfinite(alpha)) {
            return DEFAULT_ORB_IDLE_DIM_ALPHA;
        }
        return Math.max(MIN_ORB_IDLE_DIM_ALPHA, Math.min(MAX_ORB_IDLE_DIM_ALPHA, alpha));
    }

    public static float readOrbIdleDimAlpha(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_ORB_IDLE_DIM_ALPHA;
        }
        try {
            return clampOrbIdleDimAlpha(prefs.getFloat(
                    PREF_KEY_ORB_IDLE_DIM_ALPHA, DEFAULT_ORB_IDLE_DIM_ALPHA));
        } catch (Throwable ignored) {
            return DEFAULT_ORB_IDLE_DIM_ALPHA;
        }
    }

    public static boolean writeOrbIdleDimAlpha(Context context, float alpha) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.edit()
                    .putFloat(PREF_KEY_ORB_IDLE_DIM_ALPHA, clampOrbIdleDimAlpha(alpha))
                    .commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final String[] VALID_TOOLBAR_BUTTON_TOKENS = {
            "mic", "backspace", "enter", "language", "settings", "flip", "shrink", "keyboard"
    };

    public static String normalizeFloatingToolbarButtonOrder(String raw) {
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<String>(8);
        if (raw != null && !raw.trim().isEmpty()) {
            String[] parts = raw.split(",");
            for (String part : parts) {
                if (part == null) {
                    continue;
                }
                String token = part.trim().toLowerCase(java.util.Locale.US);
                for (String valid : VALID_TOOLBAR_BUTTON_TOKENS) {
                    if (valid.equals(token)) {
                        seen.add(valid);
                        break;
                    }
                }
            }
        }
        for (String valid : VALID_TOOLBAR_BUTTON_TOKENS) {
            seen.add(valid);
        }
        StringBuilder sb = new StringBuilder(64);
        for (String tok : seen) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(tok);
        }
        return sb.toString();
    }

    public static String readFloatingToolbarButtonOrder(Context context) {
        return normalizeFloatingToolbarButtonOrder(readDedicatedString(
                context, PREF_KEY_FLOATING_TOOLBAR_BUTTON_ORDER, DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER));
    }

    public static boolean writeFloatingToolbarButtonOrder(Context context, String orderCsv) {
        return writeDedicatedString(
                context,
                PREF_KEY_FLOATING_TOOLBAR_BUTTON_ORDER,
                normalizeFloatingToolbarButtonOrder(orderCsv));
    }

    public static boolean resetFloatingToolbarButtonOrder(Context context) {
        return writeFloatingToolbarButtonOrder(context, DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER);
    }

    public static int[] parseToolbarButtonOrderIds(String orderCsv) {
        String normalized = normalizeFloatingToolbarButtonOrder(orderCsv);
        String[] parts = normalized.split(",");
        int[] ids = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            ids[i] = toolbarTokenToButtonId(parts[i]);
        }
        return ids;
    }

    public static String formatToolbarButtonOrderIds(int[] ids) {
        if (ids == null || ids.length == 0) {
            return DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER;
        }
        StringBuilder sb = new StringBuilder(64);
        for (int id : ids) {
            String tok = toolbarButtonIdToToken(id);
            if (tok != null) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(tok);
            }
        }
        return normalizeFloatingToolbarButtonOrder(sb.toString());
    }

    private static int toolbarTokenToButtonId(String token) {
        if ("mic".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_MIC;
        }
        if ("backspace".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_BACKSPACE;
        }
        if ("enter".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_ENTER;
        }
        if ("language".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_LANGUAGE;
        }
        if ("settings".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_SETTINGS;
        }
        if ("flip".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION;
        }
        if ("shrink".equals(token)) {
            return RamblerFloatingVoiceToolbarView.BTN_SHRINK;
        }
        return RamblerFloatingVoiceToolbarView.BTN_KEYBOARD;
    }

    private static String toolbarButtonIdToToken(int id) {
        switch (id) {
            case RamblerFloatingVoiceToolbarView.BTN_MIC:
                return "mic";
            case RamblerFloatingVoiceToolbarView.BTN_BACKSPACE:
                return "backspace";
            case RamblerFloatingVoiceToolbarView.BTN_ENTER:
                return "enter";
            case RamblerFloatingVoiceToolbarView.BTN_LANGUAGE:
                return "language";
            case RamblerFloatingVoiceToolbarView.BTN_SETTINGS:
                return "settings";
            case RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION:
                return "flip";
            case RamblerFloatingVoiceToolbarView.BTN_SHRINK:
                return "shrink";
            case RamblerFloatingVoiceToolbarView.BTN_KEYBOARD:
                return "keyboard";
            default:
                return null;
        }
    }

    public static boolean readOrbEdgeSnapEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_ORB_EDGE_SNAP_ENABLED, DEFAULT_ORB_EDGE_SNAP_ENABLED);
    }

    public static boolean writeOrbEdgeSnapEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_ORB_EDGE_SNAP_ENABLED, enabled);
    }

    public static boolean readOrbSideDockEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_ORB_SIDE_DOCK_ENABLED, DEFAULT_ORB_SIDE_DOCK_ENABLED);
    }

    public static boolean writeOrbSideDockEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_ORB_SIDE_DOCK_ENABLED, enabled);
    }

    public static String normalizeOrbSettingsTarget(String raw) {
        if (raw == null) {
            return DEFAULT_ORB_SETTINGS_TARGET;
        }
        String trimmed = raw.trim().toLowerCase(Locale.ROOT);
        if (ORB_SETTINGS_TARGET_ENHANCEMENTS.equals(trimmed)) {
            return ORB_SETTINGS_TARGET_ENHANCEMENTS;
        }
        if (ORB_SETTINGS_TARGET_ORB.equals(trimmed)) {
            return ORB_SETTINGS_TARGET_ORB;
        }
        return ORB_SETTINGS_TARGET_GBOARD;
    }

    public static String readOrbSettingsTarget(Context context) {
        return normalizeOrbSettingsTarget(
                readDedicatedString(context, PREF_KEY_ORB_SETTINGS_TARGET, DEFAULT_ORB_SETTINGS_TARGET));
    }

    public static boolean writeOrbSettingsTarget(Context context, String target) {
        return writeDedicatedString(
                context, PREF_KEY_ORB_SETTINGS_TARGET, normalizeOrbSettingsTarget(target));
    }

    public static boolean readRadialWheelQuickActionsEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_RADIAL_WHEEL_QUICK_ACTIONS,
                DEFAULT_RADIAL_WHEEL_QUICK_ACTIONS);
    }

    public static boolean writeRadialWheelQuickActionsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_RADIAL_WHEEL_QUICK_ACTIONS, enabled);
    }

    public static boolean readVoiceControlCommandsEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_VOICE_CONTROL_COMMANDS,
                DEFAULT_VOICE_CONTROL_COMMANDS);
    }

    public static boolean writeVoiceControlCommandsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_VOICE_CONTROL_COMMANDS, enabled);
    }

    public static boolean resetFloatingToolbarPositions(Context context) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            return prefs.edit()
                    .remove(PREF_KEY_FLOATING_TOOLBAR_X_FRAC)
                    .remove(PREF_KEY_FLOATING_TOOLBAR_Y_FRAC)
                    .remove(PREF_KEY_FLOATING_ORB_X_FRAC)
                    .remove(PREF_KEY_FLOATING_ORB_Y_FRAC)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to reset floating toolbar positions", err);
            return false;
        }
    }

    private static float clampUnitFraction(float value, float fallback) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return fallback;
        }
        return Math.max(0f, Math.min(1f, value));
    }

    public static boolean writeSpacebarLongPressRamblerEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER, enabled);
    }

    public static boolean writeSpacebarLongPressMode(Context context, String mode) {
        return writeDedicatedString(
                context,
                PREF_KEY_SPACEBAR_LONG_PRESS_MODE,
                normalizeSpacebarLongPressMode(mode));
    }

    public static boolean writeDictationHapticsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_DICTATION_HAPTICS_ENABLED, enabled);
    }

    public static boolean isAmoledDarkKeyboardEnabled() {
        return readAmoledDarkKeyboardEnabled(RamblerFlagRuntime.resolveContext());
    }

    public static boolean readAmoledDarkKeyboardEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AMOLED_DARK_KEYBOARD, DEFAULT_AMOLED_DARK_KEYBOARD);
    }

    public static boolean writeAmoledDarkKeyboardEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AMOLED_DARK_KEYBOARD, enabled);
    }

    public static boolean readClipboardDragReorderEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_CLIPBOARD_DRAG_REORDER, DEFAULT_CLIPBOARD_DRAG_REORDER);
    }

    public static boolean writeClipboardDragReorderEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_CLIPBOARD_DRAG_REORDER, enabled);
    }

    public static boolean readRowSwipeUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, DEFAULT_ROW_SWIPE_UNDO_ENABLED);
    }

    public static boolean writeRowSwipeUndoEnabled(Context context, boolean enabled) {
        boolean saved = writeDedicatedBoolean(context, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, enabled);
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return saved;
    }

    // -------------------------------------------------------------------------
    // Tier 3B: Optional Neural GER / BYOK AI Post-Commit Cleanup (API key CE-only)
    // -------------------------------------------------------------------------

    public static boolean readByokCleanupEnabled(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_BYOK_CLEANUP_ENABLED, DEFAULT_BYOK_CLEANUP_ENABLED);
    }

    public static boolean writeByokCleanupEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_BYOK_CLEANUP_ENABLED, enabled);
    }

    public static String readByokProvider(Context context) {
        String p = readDedicatedString(context, PREF_KEY_BYOK_PROVIDER, RamblerByokCleanupEngine.PROVIDER_GEMINI);
        return RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(p)
                ? RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT
                : RamblerByokCleanupEngine.PROVIDER_GEMINI;
    }

    public static boolean writeByokProvider(Context context, String provider) {
        String norm = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider)
                ? RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT
                : RamblerByokCleanupEngine.PROVIDER_GEMINI;
        return writeDedicatedString(context, PREF_KEY_BYOK_PROVIDER, norm);
    }

    public static String readByokModel(Context context) {
        String fallback = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(readByokProvider(context))
                ? RamblerByokCleanupEngine.DEFAULT_OPENAI_COMPAT_MODEL
                : RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL;
        String stored = readDedicatedString(context, PREF_KEY_BYOK_MODEL, "");
        return stored == null || stored.trim().isEmpty() ? fallback : stored.trim();
    }

    public static boolean writeByokModel(Context context, String model) {
        return writeDedicatedString(context, PREF_KEY_BYOK_MODEL, model == null ? "" : model.trim());
    }

    public static String readByokEndpoint(Context context) {
        return readDedicatedString(context, PREF_KEY_BYOK_ENDPOINT, "");
    }

    public static boolean writeByokEndpoint(Context context, String endpoint) {
        return writeDedicatedString(context, PREF_KEY_BYOK_ENDPOINT, endpoint == null ? "" : endpoint.trim());
    }

    public static int readByokTimeoutMs(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return RamblerByokCleanupEngine.DEFAULT_READ_TIMEOUT_MS;
        }
        try {
            int val = prefs.getInt(PREF_KEY_BYOK_TIMEOUT_MS, RamblerByokCleanupEngine.DEFAULT_READ_TIMEOUT_MS);
            return Math.max(500, Math.min(15000, val));
        } catch (Throwable ignored) {
            return RamblerByokCleanupEngine.DEFAULT_READ_TIMEOUT_MS;
        }
    }

    /** Reads the Tier 3B API key strictly from Credential-Encrypted (CE) storage; never backed up. */
    public static String readByokApiKey(Context context) {
        return readCredentialString(context, PREF_KEY_BYOK_API_KEY, "");
    }

    /** Writes the Tier 3B API key strictly to Credential-Encrypted (CE) storage; never backed up. */
    public static boolean writeByokApiKey(Context context, String apiKey) {
        return writeCredentialString(context, PREF_KEY_BYOK_API_KEY, apiKey == null ? "" : apiKey.trim());
    }

    public static RamblerByokCleanupEngine.Config buildByokCleanupConfig(Context context) {
        boolean enabled = readByokCleanupEnabled(context);
        String provider = readByokProvider(context);
        String apiKey = readByokApiKey(context);
        String model = readByokModel(context);
        String endpoint = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider)
                ? readByokEndpoint(context)
                : "";
        int timeoutMs = readByokTimeoutMs(context);
        return new RamblerByokCleanupEngine.Config(enabled, provider, apiKey, model, endpoint, timeoutMs);
    }

    // -------------------------------------------------------------------------
    // Tier 4: Optional Direct Bangladeshi Audio ASR Engine (API key CE-only)
    // -------------------------------------------------------------------------

    public static boolean readDirectAsrEnabled(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_DIRECT_ASR_ENABLED, DEFAULT_DIRECT_ASR_ENABLED);
    }

    public static boolean writeDirectAsrEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_DIRECT_ASR_ENABLED, enabled);
    }

    public static String readDirectAsrMode(Context context) {
        String mode = readDedicatedString(
                context, PREF_KEY_DIRECT_ASR_MODE, RamblerDirectAsrEngine.MODE_GEMINI_AUDIO);
        if (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode)
                || RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(mode)) {
            return mode;
        }
        return RamblerDirectAsrEngine.MODE_GEMINI_AUDIO;
    }

    public static boolean writeDirectAsrMode(Context context, String mode) {
        String norm = (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode)
                || RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(mode))
                ? mode
                : RamblerDirectAsrEngine.MODE_GEMINI_AUDIO;
        return writeDedicatedString(context, PREF_KEY_DIRECT_ASR_MODE, norm);
    }

    public static String readDirectAsrModel(Context context) {
        String mode = readDirectAsrMode(context);
        String fallback = RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode)
                ? RamblerDirectAsrEngine.DEFAULT_WHISPER_MODEL
                : RamblerDirectAsrEngine.DEFAULT_GEMINI_AUDIO_MODEL;
        String stored = readDedicatedString(context, PREF_KEY_DIRECT_ASR_MODEL, "");
        return stored == null || stored.trim().isEmpty() ? fallback : stored.trim();
    }

    public static boolean writeDirectAsrModel(Context context, String model) {
        return writeDedicatedString(context, PREF_KEY_DIRECT_ASR_MODEL, model == null ? "" : model.trim());
    }

    public static String readDirectAsrEndpoint(Context context) {
        return readDedicatedString(context, PREF_KEY_DIRECT_ASR_ENDPOINT, "");
    }

    public static boolean writeDirectAsrEndpoint(Context context, String endpoint) {
        return writeDedicatedString(context, PREF_KEY_DIRECT_ASR_ENDPOINT, endpoint == null ? "" : endpoint.trim());
    }

    public static String readDirectAsrPackId(Context context) {
        String stored = readDedicatedString(context, PREF_KEY_DIRECT_ASR_PACK_ID, DEFAULT_DIRECT_ASR_PACK_ID);
        return stored == null || stored.trim().isEmpty() ? DEFAULT_DIRECT_ASR_PACK_ID : stored.trim();
    }

    public static boolean writeDirectAsrPackId(Context context, String packId) {
        return writeDedicatedString(context, PREF_KEY_DIRECT_ASR_PACK_ID, packId == null ? "" : packId.trim());
    }

    /** Reads the Tier 4 ASR API key strictly from Credential-Encrypted (CE) storage; never backed up. */
    public static String readDirectAsrApiKey(Context context) {
        String key = readCredentialString(context, PREF_KEY_DIRECT_ASR_API_KEY, "");
        if ((key == null || key.isEmpty())
                && RamblerDirectAsrEngine.MODE_GEMINI_AUDIO.equals(readDirectAsrMode(context))
                && RamblerByokCleanupEngine.PROVIDER_GEMINI.equals(readByokProvider(context))) {
            return readByokApiKey(context);
        }
        return key == null ? "" : key;
    }

    /** Writes the Tier 4 ASR API key strictly to Credential-Encrypted (CE) storage; never backed up. */
    public static boolean writeDirectAsrApiKey(Context context, String apiKey) {
        return writeCredentialString(context, PREF_KEY_DIRECT_ASR_API_KEY, apiKey == null ? "" : apiKey.trim());
    }

    public static boolean hasUsableByokConfig(Context context) {
        if (context == null) {
            return false;
        }
        String key = readByokApiKey(context);
        if (key != null && !key.isEmpty()) {
            return true;
        }
        if (RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(readByokProvider(context))) {
            return isLoopbackUrl(readByokEndpoint(context));
        }
        return false;
    }

    public static boolean hasUsableDirectAsrConfig(Context context) {
        if (context == null) {
            return false;
        }
        String mode = readDirectAsrMode(context);
        if (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(mode)) {
            if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(context)) {
                return false;
            }
            RamblerDirectAsrModelManager.ModelPackDescriptor pack =
                    RamblerDirectAsrModelManager.findPackById(readDirectAsrPackId(context));
            return pack != null && RamblerDirectAsrModelManager.isPackInstalled(context, pack);
        }
        String key = readDirectAsrApiKey(context);
        if (key != null && !key.isEmpty()) {
            return true;
        }
        if (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode)) {
            return isLoopbackUrl(readDirectAsrEndpoint(context));
        }
        return false;
    }

    private static boolean isLoopbackUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return false;
        }
        String trimmed = rawUrl.trim();
        return trimmed.toLowerCase(java.util.Locale.US).startsWith("http://")
                && RamblerByokCleanupEngine.isAllowedEndpoint(trimmed);
    }

    /**
     * One-time v38.0.1 upgrade migration (runs only once CE storage is unlocked):
     * <ul>
     *   <li>Turns off Gboard's experimental Native Voice Toolbar ("Seamless voice typing")
     *       flags that were defaulted ON in v37.3.0–v38.0.0.</li>
     *   <li>Turns off unconfigured optional Cloud AI cleanup / Direct Audio ASR toggles when
     *       no API key or local runtime is configured, immediately restoring normal Spacebar
     *       long-press Rambler+ dictation.</li>
     * </ul>
     */
    public static boolean migrateV3801DefaultsIfNeeded(Context context) {
        if (context == null || !isCredentialStorageUnlocked(context)) {
            return false;
        }
        if (readCredentialBoolean(context, PREF_KEY_V3801_DEFAULTS_MIGRATED, false)) {
            return false;
        }
        boolean ok = true;
        ok &= writeCredentialBoolean(context, PREF_KEY_NATIVE_VOICE_TOOLBAR, false);
        ok &= writeCredentialBoolean(context, PREF_KEY_AUTO_COLLAPSE_ON_MIC, false);
        ok &= writeCredentialBoolean(context, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, false);
        if (readByokCleanupEnabled(context) && !hasUsableByokConfig(context)) {
            ok &= writeByokCleanupEnabled(context, false);
        }
        if (readDirectAsrEnabled(context) && !hasUsableDirectAsrConfig(context)) {
            ok &= writeDirectAsrEnabled(context, false);
        }
        if (ok) {
            writeCredentialBoolean(context, PREF_KEY_V3801_DEFAULTS_MIGRATED, true);
        }
        RamblerFlagRuntime.seedApplicationContext(context);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    /**
     * One-time v39.0.1 upgrade migration (runs only once CE storage is unlocked):
     * restores Google's native horizontal &amp; vertical floating Voice Toolbar option in the
     * 4-square grid menu ({@code Seamless voice typing}) now that toolbar launch &amp; icon parity
     * strictly mirror the user's active Rambler+ vs Normal Voice selection. Auto-collapse on first
     * mic tap remains untouched (default OFF) so normal full-keyboard typing is unaffected unless
     * the user enables the toolbar from the grid menu.
     */
    public static boolean migrateV3901DefaultsIfNeeded(Context context) {
        if (context == null || !isCredentialStorageUnlocked(context)) {
            return false;
        }
        if (readCredentialBoolean(context, PREF_KEY_V3901_DEFAULTS_MIGRATED, false)) {
            return false;
        }
        boolean ok = true;
        ok &= writeCredentialBoolean(context, PREF_KEY_NATIVE_VOICE_TOOLBAR, true);
        ok &= writeCredentialBoolean(context, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, true);
        if (ok) {
            writeCredentialBoolean(context, PREF_KEY_V3901_DEFAULTS_MIGRATED, true);
        }
        RamblerFlagRuntime.seedApplicationContext(context);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    /**
     * One-time v40.1.0 upgrade migration (runs only once CE storage is unlocked):
     * disables legacy Google "Seamless voice typing" (Native Voice Toolbar) flags for upgrading
     * v40.0.0 users so only the single clean Rambler Floating Voice Toolbar entry appears in
     * Gboard's 4-square quick menu.
     */
    public static boolean migrateV4010DefaultsIfNeeded(Context context) {
        if (context == null || !isCredentialStorageUnlocked(context)) {
            return false;
        }
        if (readCredentialBoolean(context, PREF_KEY_V4010_DEFAULTS_MIGRATED, false)) {
            return false;
        }
        boolean ok = true;
        ok &= writeCredentialBoolean(context, PREF_KEY_NATIVE_VOICE_TOOLBAR, false);
        ok &= writeCredentialBoolean(context, PREF_KEY_AUTO_COLLAPSE_ON_MIC, false);
        ok &= writeCredentialBoolean(context, PREF_KEY_DIRECT_TO_VOICE_TOOLBAR, false);
        if (ok) {
            writeCredentialBoolean(context, PREF_KEY_V4010_DEFAULTS_MIGRATED, true);
        }
        RamblerFlagRuntime.seedApplicationContext(context);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static RamblerDirectAsrController.Config buildDirectAsrControllerConfig(Context context) {
        String mode = readDirectAsrMode(context);
        String apiKey = readDirectAsrApiKey(context);
        String model = readDirectAsrModel(context);
        String endpoint = readDirectAsrEndpoint(context);
        String packId = readDirectAsrPackId(context);
        RamblerDirectAsrEngine.AsrConfig asrCfg;
        if (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(mode)) {
            asrCfg = RamblerDirectAsrEngine.AsrConfig.forOnDeviceSherpa(packId);
        } else if (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(mode)) {
            asrCfg = RamblerDirectAsrEngine.AsrConfig.forWhisperApi(
                    endpoint, apiKey, model, RamblerDirectAsrEngine.DEFAULT_WHISPER_LANGUAGE, 15000);
        } else {
            asrCfg = RamblerDirectAsrEngine.AsrConfig.forGeminiAudio(apiKey, model, 15000);
        }
        RamblerByokCleanupEngine.Config byokCfg = readByokCleanupEnabled(context)
                ? buildByokCleanupConfig(context)
                : null;
        return new RamblerDirectAsrController.Config(asrCfg, 60, true, byokCfg);
    }

    public static String normalizeRowSwipeUndoMode(String mode) {
        if (ROW_SWIPE_MODE_DELETE_WORD.equals(mode)) {
            return ROW_SWIPE_MODE_DELETE_WORD;
        }
        return ROW_SWIPE_MODE_UNDO_REDO;
    }

    public static String readRowSwipeUndoMode(Context context) {
        return normalizeRowSwipeUndoMode(readDedicatedString(
                context, PREF_KEY_ROW_SWIPE_UNDO_MODE, DEFAULT_ROW_SWIPE_UNDO_MODE));
    }

    public static boolean writeRowSwipeUndoMode(Context context, String mode) {
        boolean saved = writeDedicatedString(
                context, PREF_KEY_ROW_SWIPE_UNDO_MODE, normalizeRowSwipeUndoMode(mode));
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return saved;
    }

    public static String normalizeRowSwipeUndoRows(String rows) {
        if (ROW_SWIPE_ROWS_SECOND_ONLY.equals(rows)) {
            return ROW_SWIPE_ROWS_SECOND_ONLY;
        }
        if (ROW_SWIPE_ROWS_THIRD_ONLY.equals(rows)) {
            return ROW_SWIPE_ROWS_THIRD_ONLY;
        }
        return ROW_SWIPE_ROWS_BOTH;
    }

    public static String readRowSwipeUndoRows(Context context) {
        return normalizeRowSwipeUndoRows(readDedicatedString(
                context, PREF_KEY_ROW_SWIPE_UNDO_ROWS, DEFAULT_ROW_SWIPE_UNDO_ROWS));
    }

    public static boolean writeRowSwipeUndoRows(Context context, String rows) {
        boolean saved = writeDedicatedString(
                context, PREF_KEY_ROW_SWIPE_UNDO_ROWS, normalizeRowSwipeUndoRows(rows));
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return saved;
    }

    public static boolean readSpacebarSwipeLanguageEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, DEFAULT_SPACEBAR_SWIPE_LANGUAGE);
    }

    public static boolean writeSpacebarSwipeLanguageEnabled(Context context, boolean enabled) {
        boolean saved = writeDedicatedBoolean(context, PREF_KEY_SPACEBAR_SWIPE_LANGUAGE, enabled);
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return saved;
    }

    public static String normalizeSpacebarSwipeDirection(String raw) {
        if (SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(raw)) {
            return SPACEBAR_SWIPE_DIR_LEFT_NEXT;
        }
        return SPACEBAR_SWIPE_DIR_RIGHT_NEXT;
    }

    public static String readSpacebarSwipeLanguageDirection(Context context) {
        return normalizeSpacebarSwipeDirection(readDedicatedString(
                context,
                PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION,
                DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION));
    }

    public static boolean writeSpacebarSwipeLanguageDirection(Context context, String direction) {
        boolean saved = writeDedicatedString(
                context,
                PREF_KEY_SPACEBAR_SWIPE_LANGUAGE_DIRECTION,
                normalizeSpacebarSwipeDirection(direction));
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return saved;
    }

    public static String normalizeBluetoothAudioMode(String raw) {
        if (BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(raw)) {
            return BLUETOOTH_AUDIO_MODE_EARBUDS_FAST;
        }
        if (BLUETOOTH_AUDIO_MODE_STOCK.equals(raw)) {
            return BLUETOOTH_AUDIO_MODE_STOCK;
        }
        return BLUETOOTH_AUDIO_MODE_PHONE_MIC;
    }

    public static String readBluetoothAudioMode(Context context) {
        return normalizeBluetoothAudioMode(readDedicatedString(
                context, PREF_KEY_BLUETOOTH_AUDIO_MODE, DEFAULT_BLUETOOTH_AUDIO_MODE));
    }

    public static boolean writeBluetoothAudioMode(Context context, String mode) {
        String normalized = normalizeBluetoothAudioMode(mode);
        boolean saved = writeDedicatedString(context, PREF_KEY_BLUETOOTH_AUDIO_MODE, normalized);
        if (!BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(normalized)) {
            RamblerBluetoothAudioRuntime.flushPendingClearIfAny();
        }
        RamblerFlagRuntime.invalidateToggleCache();
        RamblerFlagRuntime.refreshLiveFlags();
        return saved;
    }

    public static int clampBluetoothScoKeepWarmSec(int seconds) {
        if (seconds <= 0) {
            return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
        }
        return Math.max(
                MIN_BLUETOOTH_SCO_KEEP_WARM_SEC,
                Math.min(MAX_BLUETOOTH_SCO_KEEP_WARM_SEC, seconds));
    }

    public static int readBluetoothScoKeepWarmSec(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null || !prefs.contains(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC)) {
            return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
        }
        try {
            return clampBluetoothScoKeepWarmSec(
                    prefs.getInt(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC,
                            DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC));
        } catch (Throwable ignored) {
            return DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC;
        }
    }

    public static boolean writeBluetoothScoKeepWarmSec(Context context, int seconds) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit()
                    .putInt(PREF_KEY_BLUETOOTH_SCO_KEEP_WARM_SEC,
                            clampBluetoothScoKeepWarmSec(seconds))
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to save Bluetooth SCO keep-warm seconds", err);
            return false;
        }
    }

    public static String readCustomInstructionFallback(Context context) {
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return "";
        }
        try {
            String value = prefs.getString(PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK, "");
            return value == null ? "" : value.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean writeCustomInstructionFallback(Context context, String value) {
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            String normalized = value == null ? "" : value.trim();
            return prefs.edit()
                    .putString(PREF_KEY_CUSTOM_INSTRUCTION_FALLBACK, normalized)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist custom instruction fallback", err);
            return false;
        }
    }

    public static boolean readPerAppAutocorrectEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, DEFAULT_PER_APP_AUTOCORRECT_ENABLED);
    }

    public static boolean writePerAppAutocorrectEnabled(Context context, boolean enabled) {
        boolean saved = writeDedicatedBoolean(
                context, PREF_KEY_PER_APP_AUTOCORRECT_ENABLED, enabled);
        RamblerPerAppAutocorrectRuntime.invalidateCache();
        return saved;
    }

    public static String normalizePerAppAutocorrectMode(String raw) {
        if (AUTOCORRECT_MODE_ALLOW_ONLY.equals(raw)) {
            return AUTOCORRECT_MODE_ALLOW_ONLY;
        }
        if (AUTOCORRECT_MODE_FORCE_OFF.equals(raw)) {
            return AUTOCORRECT_MODE_FORCE_OFF;
        }
        return AUTOCORRECT_MODE_DISABLE_SELECTED;
    }

    public static String readPerAppAutocorrectMode(Context context) {
        return normalizePerAppAutocorrectMode(readDedicatedString(
                context, PREF_KEY_PER_APP_AUTOCORRECT_MODE, DEFAULT_PER_APP_AUTOCORRECT_MODE));
    }

    public static boolean writePerAppAutocorrectMode(Context context, String mode) {
        boolean saved = writeDedicatedString(
                context, PREF_KEY_PER_APP_AUTOCORRECT_MODE, normalizePerAppAutocorrectMode(mode));
        RamblerPerAppAutocorrectRuntime.invalidateCache();
        return saved;
    }

    public static String readPerAppAutocorrectPackages(Context context) {
        return readDedicatedString(context, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, "");
    }

    public static boolean writePerAppAutocorrectPackages(Context context, String serialized) {
        String normalized = RamblerPerAppAutocorrectRuntime.serializePackageSet(
                RamblerPerAppAutocorrectRuntime.parsePackageSet(serialized));
        boolean saved = writeDedicatedString(
                context, PREF_KEY_PER_APP_AUTOCORRECT_PACKAGES, normalized);
        RamblerPerAppAutocorrectRuntime.invalidateCache();
        return saved;
    }

    public static boolean readPerAppAutocorrectIntentsEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED,
                DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED);
    }

    public static boolean writePerAppAutocorrectIntentsEnabled(Context context, boolean enabled) {
        boolean saved = writeDedicatedBoolean(
                context, PREF_KEY_PER_APP_AUTOCORRECT_INTENTS_ENABLED, enabled);
        RamblerPerAppAutocorrectRuntime.invalidateCache();
        RamblerPerAppAutocorrectRuntime.syncAutomationReceiver(context);
        return saved;
    }

    public static String readUpdateApiEtag(Context context) {
        return readDedicatedString(context, PREF_KEY_UPDATE_API_ETAG, "");
    }

    public static String readUpdateCachedJson(Context context) {
        return readDedicatedString(context, PREF_KEY_UPDATE_CACHED_JSON, "");
    }

    public static boolean writeUpdateApiCache(Context context, String etag, String json) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            return prefs.edit()
                    .putString(PREF_KEY_UPDATE_API_ETAG, etag == null ? "" : etag.trim())
                    .putString(PREF_KEY_UPDATE_CACHED_JSON, json == null ? "" : json)
                    .putLong(PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS, 0L)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist update ETag cache", err);
            return false;
        }
    }

    public static long readUpdateRateLimitResetMs(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return 0L;
        }
        try {
            return prefs.getLong(PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS, 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static boolean writeUpdateRateLimitResetMs(Context context, long resetEpochMs) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit()
                    .putLong(PREF_KEY_UPDATE_RATE_LIMIT_RESET_MS, Math.max(0L, resetEpochMs))
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist update rate-limit reset time", err);
            return false;
        }
    }

    public static boolean readHideLauncherIcon(Context context) {
        if (context != null) {
            try {
                PackageManager pm = context.getPackageManager();
                if (pm != null) {
                    ComponentName cn = new ComponentName(context.getPackageName(), LAUNCHER_ACTIVITY_CLASS);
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
        return readDedicatedBoolean(
                context, PREF_KEY_HIDE_LAUNCHER_ICON, DEFAULT_HIDE_LAUNCHER_ICON);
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
            ComponentName cn = new ComponentName(context.getPackageName(), LAUNCHER_ACTIVITY_CLASS);
            int newState = hide
                    ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            pm.setComponentEnabledSetting(cn, newState, PackageManager.DONT_KILL_APP);
            writeDedicatedBoolean(context, PREF_KEY_HIDE_LAUNCHER_ICON, hide);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to update launcher icon visibility", err);
            return false;
        }
    }

    public static boolean readAutoCheckUpdates(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_AUTO_CHECK_UPDATES, DEFAULT_AUTO_CHECK_UPDATES);
    }

    public static boolean writeAutoCheckUpdates(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_CHECK_UPDATES, enabled);
    }

    public static long readLastUpdateCheckMs(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return 0L;
        }
        try {
            return prefs.getLong(PREF_KEY_LAST_UPDATE_CHECK_MS, 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static String readLatestSeenTag(Context context) {
        return readDedicatedString(context, PREF_KEY_LATEST_SEEN_TAG, "");
    }

    public static boolean writeLastUpdateCheck(Context context, long timestampMs, String latestTag) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit()
                    .putLong(PREF_KEY_LAST_UPDATE_CHECK_MS, timestampMs)
                    .putString(PREF_KEY_LATEST_SEEN_TAG, latestTag == null ? "" : latestTag)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to save update check metadata", err);
            return false;
        }
    }

    public static boolean writeTypingBaselineWpm(Context context, int wpm) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null
                    && prefs.edit()
                    .putInt(PREF_KEY_TYPING_BASELINE_WPM, clampTypingBaselineWpm(wpm))
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist typing baseline WPM", err);
            return false;
        }
    }

    private static boolean readCredentialBoolean(Context context, String key, boolean fallback) {
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
        Boolean val = readBooleanOrNull(prefs, key);
        return val != null ? val.booleanValue() : fallback;
    }

    private static boolean writeCredentialBoolean(Context context, String key, boolean value) {
        try {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            return prefs != null && prefs.edit().putBoolean(key, value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    private static String readCredentialString(Context context, String key, String fallback) {
        SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return fallback;
        }
        try {
            if (!prefs.contains(key)) {
                return fallback;
            }
            String value = prefs.getString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeCredentialString(Context context, String key, String value) {
        try {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            return prefs != null && prefs.edit().putString(key, value == null ? "" : value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist credential setting " + key, err);
            return false;
        }
    }

    private static boolean readDedicatedBoolean(Context context, String key, boolean fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        Boolean val = readBooleanOrNull(prefs, key);
        return val != null ? val.booleanValue() : fallback;
    }

    private static boolean writeDedicatedBoolean(Context context, String key, boolean value) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().putBoolean(key, value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    private static String readDedicatedString(Context context, String key, String fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return fallback;
        }
        try {
            if (!prefs.contains(key)) {
                return fallback;
            }
            String value = prefs.getString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeDedicatedString(Context context, String key, String value) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().putString(key, value == null ? "" : value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    private static float readDedicatedFloat(Context context, String key, float fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return fallback;
        }
        try {
            if (!prefs.contains(key)) {
                return fallback;
            }
            return prefs.getFloat(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static Set<String> readSeededContacts(Context context) {
        try {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            if (prefs == null) {
                return Collections.emptySet();
            }
            Set<String> stored = prefs.getStringSet(PREF_KEY_SEEDED_CONTACTS, null);
            return stored == null
                    ? Collections.<String>emptySet()
                    : new HashSet<String>(stored);
        } catch (Throwable throwable) {
            logWarningSafely("Failed to read seeded contact names", throwable);
            return Collections.emptySet();
        }
    }

    public static boolean writeSeededContacts(Context context, Set<String> seeded) {
        try {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            if (prefs == null) {
                return false;
            }
            return prefs.edit()
                    .putStringSet(
                            PREF_KEY_SEEDED_CONTACTS,
                            seeded == null
                                    ? Collections.<String>emptySet()
                                    : new HashSet<String>(seeded))
                    .commit();
        } catch (Throwable throwable) {
            logWarningSafely("Failed to persist seeded contact names", throwable);
            return false;
        }
    }

    public static boolean clearSeededContacts(Context context) {
        try {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            return prefs != null && prefs.edit().remove(PREF_KEY_SEEDED_CONTACTS).commit();
        } catch (Throwable throwable) {
            logWarningSafely("Failed to clear seeded contact history", throwable);
            return false;
        }
    }

    private static boolean readLiveBoolean(Context context, String key, boolean fallback) {
        // 1. Primary: Gboard's live Proto Preference v1 store (written by native switches in
        //    setting_jetson_voice.xml and RamblerEnhancementsActivity).
        SharedPreferences gboardPrefs = gboardBackingPreferencesOrNull(context);
        Boolean fromGboard = readBooleanOrNull(gboardPrefs, key);
        if (fromGboard != null) {
            return fromGboard.booleanValue();
        }
        // 2. Fallback: standard Android default SharedPreferences (<pkg>_preferences).
        SharedPreferences defaultPrefs = defaultPreferencesOrNull(context);
        Boolean fromDefault = readBooleanOrNull(defaultPrefs, key);
        if (fromDefault != null) {
            return fromDefault.booleanValue();
        }
        // 3. Fallback: values written under v1.0.0's dedicated prefs file.
        Boolean fromLegacy = readBooleanOrNull(preferencesOrNull(context), key);
        return fromLegacy != null ? fromLegacy.booleanValue() : fallback;
    }

    private static boolean writeLiveBoolean(Context context, String key, boolean enabled) {
        try {
            boolean wroteGboard = writeGboardBoolean(context, key, enabled);
            SharedPreferences defaultPrefs = defaultPreferencesOrNull(context);
            boolean wroteDefault = defaultPrefs != null
                    && defaultPrefs.edit().putBoolean(key, enabled).commit();
            SharedPreferences dedicated = preferencesOrNull(context);
            if (dedicated != null) {
                dedicated.edit().putBoolean(key, enabled).apply();
            }
            return wroteGboard || wroteDefault;
        } catch (Throwable unavailable) {
            logWarningSafely("Failed to persist Rambler toggle " + key, unavailable);
            return false;
        }
    }

    private static boolean writeGboardBoolean(Context context, String key, boolean enabled) {
        if (context == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return false;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            if (bridge == null) {
                return false;
            }
            Object prefsInstance = bridge.getInstance(context);
            if (prefsInstance == null) {
                return false;
            }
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

    static Boolean readBooleanOrNull(SharedPreferences preferences, String key) {
        if (preferences == null || key == null) {
            return null;
        }
        try {
            if (!preferences.contains(key)) {
                return null;
            }
            try {
                return Boolean.valueOf(preferences.getBoolean(key, false));
            } catch (ClassCastException ignored) {
                Object raw = preferences.getAll().get(key);
                if (raw instanceof Boolean) {
                    return (Boolean) raw;
                }
                if (raw instanceof String) {
                    String textValue = ((String) raw).trim();
                    if ("true".equalsIgnoreCase(textValue)) {
                        return Boolean.TRUE;
                    }
                    if ("false".equalsIgnoreCase(textValue)) {
                        return Boolean.FALSE;
                    }
                }
                return null;
            }
        } catch (Throwable unreadable) {
            return null;
        }
    }

    private static GboardPrefsBridge resolveGboardBridge(Context context) {
        String className = RamblerDynamicConfig.PREFS_CLASS;
        if (className == null || className.isEmpty()) {
            return null;
        }
        GboardPrefsBridge existing = cachedGboardBridge;
        if (existing != null && className.equals(existing.className)) {
            return existing;
        }
        ClassLoader loader = context.getClassLoader();
        if (loader == null) {
            loader = RamblerEnhancementsSettings.class.getClassLoader();
        }
        try {
            GboardPrefsBridge created = GboardPrefsBridge.load(className, loader);
            cachedGboardBridge = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate settings logging errors into Gboard.
        }
    }

    private static final class GboardPrefsBridge {
        final String className;
        final Class<?> prefsClass;
        final Method getInstanceMethod;
        final Field singletonField;
        final Method writeBoolMethod;
        final Method registerKeyListenerMethod;
        final Class<?> listenerInterface;
        volatile Field providerField;
        volatile Method providerGetMethod;

        private GboardPrefsBridge(
                String className,
                Class<?> prefsClass,
                Method getInstanceMethod,
                Field singletonField,
                Method writeBoolMethod,
                Method registerKeyListenerMethod,
                Class<?> listenerInterface) {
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
            Method getInstance = prefsClass.getMethod(
                    RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD, Context.class);

            Field singleton = null;
            for (Field field : prefsClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == prefsClass) {
                    field.setAccessible(true);
                    singleton = field;
                    break;
                }
            }

            Method[] allMethods = prefsClass.getMethods();
            Arrays.sort(allMethods, new Comparator<Method>() {
                @Override
                public int compare(Method a, Method b) {
                    return a.getName().compareTo(b.getName());
                }
            });

            Method writeBool = null;
            List<Method> listenerCandidates = new ArrayList<Method>();
            for (Method method : allMethods) {
                if (Modifier.isStatic(method.getModifiers())
                        || method.getReturnType() != void.class) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 2
                        && params[0] == String.class
                        && params[1] == boolean.class) {
                    String lower = method.getName().toLowerCase(Locale.US);
                    if (writeBool == null
                            || lower.contains("put")
                            || lower.contains("write")
                            || lower.contains("set")) {
                        if (writeBool == null || !writeBool.getName().toLowerCase(Locale.US).contains("put")) {
                            writeBool = method;
                        }
                    }
                } else if (params.length == 2
                        && params[0].isInterface()
                        && params[1] == String.class
                        && isGboardPrefListenerInterface(params[0], prefsClass)) {
                    listenerCandidates.add(method);
                }
            }

            Method registerKeyListener = selectRegisterListenerMethod(listenerCandidates);
            Class<?> listenerIface = registerKeyListener == null
                    ? null
                    : registerKeyListener.getParameterTypes()[0];

            return new GboardPrefsBridge(
                    className,
                    prefsClass,
                    getInstance,
                    singleton,
                    writeBool,
                    registerKeyListener,
                    listenerIface);
        }

        private static Method selectRegisterListenerMethod(List<Method> candidates) {
            if (candidates.isEmpty()) {
                return null;
            }
            List<Method> eligible = new ArrayList<Method>(candidates.size());
            Method explicitRegister = null;
            for (Method m : candidates) {
                String lower = m.getName().toLowerCase(Locale.US);
                if (lower.contains("unregister") || lower.contains("remove")) {
                    continue;
                }
                eligible.add(m);
                if (explicitRegister == null
                        && (lower.contains("register") || lower.startsWith("add"))) {
                    explicitRegister = m;
                }
            }
            if (explicitRegister != null) {
                return explicitRegister;
            }
            // If obfuscated and multiple methods share void(Listener, String), do not guess
            // register vs unregister — returning null falls back cleanly to the unambiguous
            // backing SharedPreferences.registerOnSharedPreferenceChangeListener().
            return eligible.size() == 1 ? eligible.get(0) : null;
        }

        private static boolean isGboardPrefListenerInterface(Class<?> candidate, Class<?> prefsClass) {
            Method[] methods = candidate.getMethods();
            int abstractCount = 0;
            boolean matchesSignature = false;
            for (Method m : methods) {
                if (Modifier.isAbstract(m.getModifiers())) {
                    abstractCount++;
                    Class<?>[] params = m.getParameterTypes();
                    if (m.getReturnType() == void.class
                            && params.length == 2
                            && params[0] == prefsClass
                            && params[1] == String.class) {
                        matchesSignature = true;
                    }
                }
            }
            return abstractCount == 1 && matchesSignature;
        }

        Object getInstance(Context context) throws Exception {
            if (singletonField != null) {
                Object existing = singletonField.get(null);
                if (existing != null) {
                    return existing;
                }
            }
            return getInstanceMethod.invoke(null, context);
        }

        SharedPreferences resolveBackingSharedPreferences(Object prefsInstance) {
            Field cachedField = providerField;
            Method cachedGet = providerGetMethod;
            if (cachedField != null && cachedGet != null) {
                try {
                    Object provider = cachedField.get(prefsInstance);
                    if (provider != null) {
                        Object value = cachedGet.invoke(provider);
                        if (value instanceof SharedPreferences sp) {
                            return sp;
                        }
                    }
                } catch (Throwable ignored) {
                    // Fall through to re-scan.
                }
            }
            for (Field field : prefsClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object provider = field.get(prefsInstance);
                    if (provider == null) {
                        continue;
                    }
                    if (provider instanceof SharedPreferences sp) {
                        return sp;
                    }
                    Method getMethod = provider.getClass().getMethod("get");
                    getMethod.setAccessible(true);
                    Object value = getMethod.invoke(provider);
                    if (value instanceof SharedPreferences sp) {
                        providerField = field;
                        providerGetMethod = getMethod;
                        return sp;
                    }
                } catch (Throwable ignored) {
                    // Not the SharedPreferences supplier field.
                }
            }
            return null;
        }
    }
}
