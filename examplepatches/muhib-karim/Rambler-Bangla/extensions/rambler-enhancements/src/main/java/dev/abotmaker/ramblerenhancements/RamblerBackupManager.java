package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Exports and imports the full Rambler Enhancements configuration (Hex waveform, per-app custom
 * instruction &amp; behavior rules, voice snippets, find &amp; replace rules, hands-free voice
 * actions, dictation behavior/reliability/session settings, Bangla script settings, Auto-Learn
 * fixes, SwiftKey shortcuts, @mentions &amp; /commands, keyboard preferences, and MUSE_STATS voice
 * dictionary words) as a single portable JSON file.
 *
 * <p>Intentionally excludes local dictation history entries and learned
 * {@link RamblerWritingStyleStore} writing-style profile data from exports to protect privacy.</p>
 */
public final class RamblerBackupManager {
    private static final String TAG = "RamblerEnhancements";
    public static final int SCHEMA_VERSION = 1;
    public static final int MAX_BACKUP_JSON_BYTES = 5 * 1024 * 1024; // 5 MB hard cap
    public static final int MAX_IMPORT_RULES = 200;
    public static final int MAX_IMPORT_SNIPPETS = 200;
    public static final int MAX_IMPORT_FIXES = 200;
    public static final int MAX_IMPORT_STRIP = 250;
    public static final int MAX_IMPORT_DICT = 500;
    public static final String BACKUP_FILE_NAME = "rambler-enhancements-backup.json";
    public static final String PREF_KEY_PENDING_RESTORE_WORDS =
            "pref_rambler_pending_restore_words_v1";
    private static final long PENDING_FLUSH_COOLDOWN_MS = 15_000L;
    private static final Object PENDING_FLUSH_LOCK = new Object();
    private static final String PREF_KEY_AMOLED_DARK_KEYBOARD = "pref_rambler_amoled_dark_keyboard";
    private static final String PREF_KEY_CLIPBOARD_DRAG_REORDER =
            "pref_rambler_clipboard_drag_reorder";
    private static final String FLAG_QUICK_PASTE_DIRECT_CHIP =
            "enable_system_clipboard_direct_paste_for_quick_paste";
    private static final String FLAG_NATIVE_EMAIL_COMPLETION = "enable_email_provider_completion";
    static final String PREF_KEY_SWIFTKEY_SHIFT_CASE = "pref_rambler_swiftkey_strip_case_enabled";
    static final String PREF_KEY_SWIFTKEY_PUNCT_TRIM = "pref_rambler_swiftkey_punct_trim_enabled";
    static final String PREF_KEY_SWIFTKEY_TYPING_STATS =
            "pref_rambler_swiftkey_typing_stats_enabled";
    static final String PREF_KEY_SWIFTKEY_AUTO_SPACE = "pref_rambler_swiftkey_auto_space";
    static final String PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE =
            "pref_rambler_swiftkey_quick_predict_space_enabled";
    static final String PREF_KEY_SWIFTKEY_BACKSPACE_UNDO =
            "pref_rambler_swiftkey_backspace_undo_enabled";
    static final String PREF_KEY_SWIFTKEY_AUTO_CAP_I =
            "pref_rambler_swiftkey_auto_cap_i_enabled";
    static final String PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND =
            "pref_rambler_swiftkey_shortcut_space_expand_enabled";
    private static final String SWIFTKEY_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime";
    private static final int MAX_SHORT_STRING_LEN = 128;
    private static final int MAX_MEDIUM_STRING_LEN = 2048;
    private static final int MAX_LONG_STRING_LEN = 8192;
    private static volatile long lastPendingFlushMs = -1L;

    public static final class ImportResult {
        public final boolean success;
        public final String message;

        public ImportResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    private interface Exporter {
        void exportTo(Context ctx, JSONObject obj) throws JSONException;
    }

    private static final class Field {
        final Exporter exporter;
        final BiConsumer<Context, JSONObject> importer;

        Field(Exporter exporter, BiConsumer<Context, JSONObject> importer) {
            this.exporter = exporter;
            this.importer = importer;
        }
    }

    private static final class PrefBool {
        final String jsonKey, prefKey;
        final boolean exportDefault, importDefault;

        PrefBool(String jsonKey, String prefKey, boolean exportDefault, boolean importDefault) {
            this.jsonKey = jsonKey;
            this.prefKey = prefKey;
            this.exportDefault = exportDefault;
            this.importDefault = importDefault;
        }
    }

    private static final class ColorSlot {
        final String prefix;
        final boolean orb;
        final Function<RamblerWaveformSettings.SettingsSnapshot, String> colorReader;
        final Function<SharedPreferences, String> selReader, customReader;
        final BiConsumer<Context, String> colorWriter, customWriter;

        ColorSlot(
                String prefix, boolean orb,
                Function<RamblerWaveformSettings.SettingsSnapshot, String> colorReader,
                Function<SharedPreferences, String> selReader,
                Function<SharedPreferences, String> customReader,
                BiConsumer<Context, String> colorWriter,
                BiConsumer<Context, String> customWriter) {
            this.prefix = prefix;
            this.orb = orb;
            this.colorReader = colorReader;
            this.selReader = selReader;
            this.customReader = customReader;
            this.colorWriter = colorWriter;
            this.customWriter = customWriter;
        }
    }

    private static Field boolField(
            String key, boolean def, Predicate<Context> r, BiConsumer<Context, Boolean> w) {
        return new Field(
                (c, o) -> o.put(key, r.test(c)),
                (c, o) -> { if (o.has(key)) w.accept(c, o.optBoolean(key, def)); });
    }

    private static Field strField(
            String key, String def, int maxLen, Function<Context, String> r, BiConsumer<Context, String> w) {
        return new Field(
                (c, o) -> o.put(key, r.apply(c)),
                (c, o) -> { if (o.has(key) && !o.isNull(key)) w.accept(c, safeOptString(o, key, def, maxLen)); });
    }

    private static Field intField(
            String key, int def, ToIntFunction<Context> r, ObjIntConsumer<Context> w) {
        return new Field(
                (c, o) -> o.put(key, r.applyAsInt(c)),
                (c, o) -> { if (o.has(key)) w.accept(c, o.optInt(key, def)); });
    }

    private static Field floatField(
            String key, float def, Function<Context, Float> r, BiConsumer<Context, Float> w) {
        return new Field(
                (c, o) -> o.put(key, (double) r.apply(c)),
                (c, o) -> { if (o.has(key)) w.accept(c, (float) o.optDouble(key, def)); });
    }

    private static final ColorSlot[] WAVEFORM_COLOR_SLOTS = {
        new ColorSlot("listening", false,
                RamblerWaveformSettings.SettingsSnapshot::getListeningColorValue,
                RamblerWaveformSettings::readListeningColorSelection,
                RamblerWaveformSettings::readListeningCustomColor,
                RamblerWaveformSettings::writeListeningColor,
                RamblerWaveformSettings::writeListeningCustomColor),
        new ColorSlot("processing", false,
                RamblerWaveformSettings.SettingsSnapshot::getProcessingColorValue,
                RamblerWaveformSettings::readProcessingColorSelection,
                RamblerWaveformSettings::readProcessingCustomColor,
                RamblerWaveformSettings::writeProcessingColor,
                RamblerWaveformSettings::writeProcessingCustomColor),
        new ColorSlot("orbListening", true,
                RamblerWaveformSettings.SettingsSnapshot::getListeningColorValue,
                RamblerWaveformSettings::readOrbListeningColorSelection,
                RamblerWaveformSettings::readOrbListeningCustomColor,
                RamblerWaveformSettings::writeOrbListeningColor,
                RamblerWaveformSettings::writeOrbListeningCustomColor),
        new ColorSlot("orbProcessing", true,
                RamblerWaveformSettings.SettingsSnapshot::getProcessingColorValue,
                RamblerWaveformSettings::readOrbProcessingColorSelection,
                RamblerWaveformSettings::readOrbProcessingCustomColor,
                RamblerWaveformSettings::writeOrbProcessingColor,
                RamblerWaveformSettings::writeOrbProcessingCustomColor),
    };

    // Section 2: Dictation behavior, reliability & session duration (excluding rowSwipeUndo*)
    private static final Field[] BEHAVIOR_FIELDS = {
        boolField("useDictionaryWords", DEFAULT_USE_DICTIONARY_WORDS, RamblerEnhancementsSettings::readUseDictionaryWords, RamblerEnhancementsSettings::writeUseDictionaryWords),
        boolField("appendOnly", DEFAULT_APPEND_ONLY, RamblerEnhancementsSettings::readAppendOnly, RamblerEnhancementsSettings::writeAppendOnly),
        boolField("cursorEditingEnabled", DEFAULT_CURSOR_EDITING_ENABLED, RamblerEnhancementsSettings::readCursorEditingEnabled, RamblerEnhancementsSettings::writeCursorEditingEnabled),
        boolField("reselectAfterEdit", DEFAULT_RESELECT_AFTER_EDIT, RamblerEnhancementsSettings::readReselectAfterEditEnabled, RamblerEnhancementsSettings::writeReselectAfterEditEnabled),
        boolField("smartCursorAfterEdit", DEFAULT_SMART_CURSOR_AFTER_EDIT, RamblerEnhancementsSettings::readSmartCursorAfterEditEnabled, RamblerEnhancementsSettings::writeSmartCursorAfterEditEnabled),
        boolField("preserveTranscriptOnUndo", DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO, RamblerEnhancementsSettings::readPreserveTranscriptOnUndoEnabled, RamblerEnhancementsSettings::writePreserveTranscriptOnUndoEnabled),
        boolField("perAppAutocorrectEnabled", DEFAULT_PER_APP_AUTOCORRECT_ENABLED, RamblerEnhancementsSettings::readPerAppAutocorrectEnabled, RamblerEnhancementsSettings::writePerAppAutocorrectEnabled),
        strField("perAppAutocorrectMode", DEFAULT_PER_APP_AUTOCORRECT_MODE, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readPerAppAutocorrectMode, RamblerEnhancementsSettings::writePerAppAutocorrectMode),
        strField("perAppAutocorrectPackages", "", MAX_LONG_STRING_LEN, RamblerEnhancementsSettings::readPerAppAutocorrectPackages, RamblerEnhancementsSettings::writePerAppAutocorrectPackages),
        boolField("perAppAutocorrectIntentsEnabled", DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED, RamblerEnhancementsSettings::readPerAppAutocorrectIntentsEnabled, RamblerEnhancementsSettings::writePerAppAutocorrectIntentsEnabled),
        boolField("appContextEnabled", DEFAULT_APP_CONTEXT_ENABLED, RamblerEnhancementsSettings::readAppContextEnabled, RamblerEnhancementsSettings::writeAppContextEnabled),
        boolField("autoParallelRetry", DEFAULT_AUTO_PARALLEL_RETRY, RamblerEnhancementsSettings::readAutoParallelRetryEnabled, (c, v) -> {
            writeAutoParallelRetryEnabled(c, v);
            RamblerHiddenFlagOverrideRuntime.setEnabled(c, RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, v);
        }),
        intField("maxSessionSeconds", 0, RamblerEnhancementsSettings::readMaxSessionSeconds, RamblerEnhancementsSettings::writeMaxSessionSeconds),
        intField("ramblerAutoStopSeconds", RAMBLER_AUTO_STOP_OFF, RamblerEnhancementsSettings::readRamblerAutoStopSeconds, (c, v) -> {
            if (isValidRamblerAutoStopSeconds(v)) writeRamblerAutoStopSeconds(c, v);
        }),
        boolField("stripTrailingPeriod", false, RamblerEnhancementsSettings::readStripTrailingPeriod, RamblerEnhancementsSettings::writeStripTrailingPeriod),
        boolField("historyEnabled", true, RamblerEnhancementsSettings::readHistoryEnabled, RamblerEnhancementsSettings::writeHistoryEnabled),
        boolField("statsEnabled", true, RamblerEnhancementsSettings::readStatsEnabled, RamblerEnhancementsSettings::writeStatsEnabled),
        intField("typingBaselineWpm", DEFAULT_TYPING_BASELINE_WPM, RamblerEnhancementsSettings::readTypingBaselineWpm, RamblerEnhancementsSettings::writeTypingBaselineWpm),
        boolField("toolbarButtonEnabled", true, RamblerEnhancementsSettings::readToolbarButtonEnabled, RamblerEnhancementsSettings::writeToolbarButtonEnabled),
        boolField("spacebarLongPressRamblerEnabled", true, RamblerEnhancementsSettings::readSpacebarLongPressRamblerEnabled, RamblerEnhancementsSettings::writeSpacebarLongPressRamblerEnabled),
        strField("spacebarLongPressMode", DEFAULT_SPACEBAR_LONG_PRESS_MODE, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readSpacebarLongPressMode, RamblerEnhancementsSettings::writeSpacebarLongPressMode),
        boolField("spacebarSwipeLanguageEnabled", DEFAULT_SPACEBAR_SWIPE_LANGUAGE, RamblerEnhancementsSettings::readSpacebarSwipeLanguageEnabled, RamblerEnhancementsSettings::writeSpacebarSwipeLanguageEnabled),
        strField("spacebarSwipeLanguageDirection", DEFAULT_SPACEBAR_SWIPE_LANGUAGE_DIRECTION, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readSpacebarSwipeLanguageDirection, RamblerEnhancementsSettings::writeSpacebarSwipeLanguageDirection),
        strField("bluetoothAudioMode", DEFAULT_BLUETOOTH_AUDIO_MODE, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readBluetoothAudioMode, RamblerEnhancementsSettings::writeBluetoothAudioMode),
        intField("bluetoothScoKeepWarmSec", DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC, RamblerEnhancementsSettings::readBluetoothScoKeepWarmSec, RamblerEnhancementsSettings::writeBluetoothScoKeepWarmSec),
        boolField("dictationHapticsEnabled", DEFAULT_DICTATION_HAPTICS_ENABLED, RamblerEnhancementsSettings::readDictationHapticsEnabled, RamblerEnhancementsSettings::writeDictationHapticsEnabled),
        boolField("dictationSoundsEnabled", DEFAULT_DICTATION_SOUNDS_ENABLED, RamblerEnhancementsSettings::readDictationSoundsEnabled, RamblerEnhancementsSettings::writeDictationSoundsEnabled),
        strField("dictationSoundsStyle", DEFAULT_DICTATION_SOUNDS_STYLE, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readDictationSoundsStyle, RamblerEnhancementsSettings::writeDictationSoundsStyle),
        strField("dictationSoundsVolume", DEFAULT_DICTATION_SOUNDS_VOLUME, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readDictationSoundsVolume, RamblerEnhancementsSettings::writeDictationSoundsVolume),
        boolField("dictationSoundsHeadphonesOnly", DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY, RamblerEnhancementsSettings::readDictationSoundsHeadphonesOnly, RamblerEnhancementsSettings::writeDictationSoundsHeadphonesOnly),
        boolField("strictBiasingGuard", DEFAULT_STRICT_BIASING_GUARD, RamblerEnhancementsSettings::readStrictBiasingGuardEnabled, RamblerEnhancementsSettings::writeStrictBiasingGuardEnabled),
        boolField("dualStreamArbitration", DEFAULT_DUAL_STREAM_ARBITRATION, RamblerEnhancementsSettings::readDualStreamArbitrationEnabled, RamblerEnhancementsSettings::writeDualStreamArbitrationEnabled),
        boolField("unlimitedUndoEnabled", DEFAULT_UNLIMITED_UNDO_ENABLED, RamblerEnhancementsSettings::readUnlimitedUndoEnabled, RamblerEnhancementsSettings::writeUnlimitedUndoEnabled),
        boolField("proactiveUndoEnabled", DEFAULT_PROACTIVE_UNDO_ENABLED, RamblerEnhancementsSettings::readProactiveUndoEnabled, RamblerEnhancementsSettings::writeProactiveUndoEnabled),
        boolField("frequentEmojisEnabled", DEFAULT_FREQUENT_EMOJIS_ENABLED, RamblerEnhancementsSettings::readFrequentEmojisEnabled, RamblerEnhancementsSettings::writeFrequentEmojisEnabled),
        boolField("emojiKitchenBrowseEnabled", DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED, RamblerEnhancementsSettings::readEmojiKitchenBrowseEnabled, RamblerEnhancementsSettings::writeEmojiKitchenBrowseEnabled),
        boolField("unlimitedTranslateEnabled", DEFAULT_UNLIMITED_TRANSLATE_ENABLED, RamblerEnhancementsSettings::readUnlimitedTranslateEnabled, RamblerEnhancementsSettings::writeUnlimitedTranslateEnabled),
        boolField("spellCheckerChipsEnabled", DEFAULT_SPELL_CHECKER_CHIPS_ENABLED, RamblerEnhancementsSettings::readSpellCheckerChipsEnabled, RamblerEnhancementsSettings::writeSpellCheckerChipsEnabled),
        boolField("googleSansFlexEnabled", DEFAULT_GOOGLE_SANS_FLEX_ENABLED, RamblerEnhancementsSettings::readGoogleSansFlexEnabled, RamblerEnhancementsSettings::writeGoogleSansFlexEnabled),
        boolField("autoLearnFixesEnabled", DEFAULT_AUTO_LEARN_FIXES, RamblerEnhancementsSettings::readAutoLearnFixesEnabled, RamblerEnhancementsSettings::writeAutoLearnFixesEnabled),
        boolField("autoLearnToastEnabled", DEFAULT_AUTO_LEARN_TOAST, RamblerEnhancementsSettings::readAutoLearnToastEnabled, RamblerEnhancementsSettings::writeAutoLearnToastEnabled),
        boolField("autoCheckUpdates", DEFAULT_AUTO_CHECK_UPDATES, RamblerEnhancementsSettings::readAutoCheckUpdates, RamblerEnhancementsSettings::writeAutoCheckUpdates),
        // Optional Google Seamless voice typing coexists with Rambler Floating Voice Toolbar.
        boolField("nativeVoiceToolbarEnabled", DEFAULT_NATIVE_VOICE_TOOLBAR, RamblerEnhancementsSettings::readNativeVoiceToolbarEnabled, RamblerEnhancementsSettings::writeNativeVoiceToolbarEnabled),
        boolField("autoCollapseOnMic", DEFAULT_AUTO_COLLAPSE_ON_MIC, RamblerEnhancementsSettings::readAutoCollapseOnMic, RamblerEnhancementsSettings::writeAutoCollapseOnMic),
        boolField("directToVoiceToolbar", DEFAULT_DIRECT_TO_VOICE_TOOLBAR, RamblerEnhancementsSettings::readDirectToVoiceToolbar, RamblerEnhancementsSettings::writeDirectToVoiceToolbar),
        boolField("floatingVoiceToolbarEnabled", DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED, RamblerEnhancementsSettings::readFloatingVoiceToolbarEnabled, (c, v) -> {
            writeFloatingVoiceToolbarEnabled(c, v);
            RamblerToolbarAccessPoint.refreshRegisteredControllers(c);
        }),
        strField("floatingToolbarOrientation", DEFAULT_FLOATING_TOOLBAR_ORIENTATION, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readFloatingToolbarOrientation, RamblerEnhancementsSettings::writeFloatingToolbarOrientation),
        boolField("floatingToolbarShrunk", DEFAULT_FLOATING_TOOLBAR_SHRUNK, RamblerEnhancementsSettings::readFloatingToolbarShrunk, RamblerEnhancementsSettings::writeFloatingToolbarShrunk),
        boolField("floatingToolbarAutoStart", DEFAULT_FLOATING_TOOLBAR_AUTO_START, RamblerEnhancementsSettings::readFloatingToolbarAutoStart, RamblerEnhancementsSettings::writeFloatingToolbarAutoStart),
        strField("orbBackspaceChipMode", DEFAULT_ORB_BACKSPACE_CHIP_MODE, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readOrbBackspaceChipMode, RamblerEnhancementsSettings::writeOrbBackspaceChipMode),
        boolField("orbSendChipEnabled", DEFAULT_ORB_SEND_CHIP_ENABLED, RamblerEnhancementsSettings::readOrbSendChipEnabled, RamblerEnhancementsSettings::writeOrbSendChipEnabled),
        boolField("orbIdleDimEnabled", DEFAULT_ORB_IDLE_DIM_ENABLED, RamblerEnhancementsSettings::readOrbIdleDimEnabled, RamblerEnhancementsSettings::writeOrbIdleDimEnabled),
        floatField("orbIdleDimAlpha", DEFAULT_ORB_IDLE_DIM_ALPHA, RamblerEnhancementsSettings::readOrbIdleDimAlpha, RamblerEnhancementsSettings::writeOrbIdleDimAlpha),
        boolField("orbEdgeSnapEnabled", DEFAULT_ORB_EDGE_SNAP_ENABLED, RamblerEnhancementsSettings::readOrbEdgeSnapEnabled, RamblerEnhancementsSettings::writeOrbEdgeSnapEnabled),
        boolField("orbSideDockEnabled", DEFAULT_ORB_SIDE_DOCK_ENABLED, RamblerEnhancementsSettings::readOrbSideDockEnabled, RamblerEnhancementsSettings::writeOrbSideDockEnabled),
        strField("floatingToolbarButtonOrder", DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER, 512, RamblerEnhancementsSettings::readFloatingToolbarButtonOrder, RamblerEnhancementsSettings::writeFloatingToolbarButtonOrder),
        strField("orbSettingsTarget", DEFAULT_ORB_SETTINGS_TARGET, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readOrbSettingsTarget, RamblerEnhancementsSettings::writeOrbSettingsTarget),
        boolField("radialWheelQuickActionsEnabled", DEFAULT_RADIAL_WHEEL_QUICK_ACTIONS, RamblerEnhancementsSettings::readRadialWheelQuickActionsEnabled, RamblerEnhancementsSettings::writeRadialWheelQuickActionsEnabled),
    };

    // Section 3: Hands-free voice actions & spoken edit commands
    private static final Field[] VOICE_ACTION_FIELDS = {
        boolField("voiceSendEnabled", false, RamblerEnhancementsSettings::readVoiceSendEnabled, RamblerEnhancementsSettings::writeVoiceSendEnabled),
        strField("voiceSendTriggers", DEFAULT_VOICE_SEND_TRIGGERS, MAX_MEDIUM_STRING_LEN, RamblerEnhancementsSettings::readVoiceSendTriggers, RamblerEnhancementsSettings::writeVoiceSendTriggers),
        boolField("voiceSearchEnabled", false, RamblerEnhancementsSettings::readVoiceSearchEnabled, RamblerEnhancementsSettings::writeVoiceSearchEnabled),
        strField("voiceSearchTriggers", DEFAULT_VOICE_SEARCH_TRIGGERS, MAX_MEDIUM_STRING_LEN, RamblerEnhancementsSettings::readVoiceSearchTriggers, RamblerEnhancementsSettings::writeVoiceSearchTriggers),
        boolField("searchStripTrailingPeriod", DEFAULT_SEARCH_STRIP_TRAILING_PERIOD, RamblerEnhancementsSettings::readSearchStripTrailingPeriod, RamblerEnhancementsSettings::writeSearchStripTrailingPeriod),
        boolField("autoSearchOnCommitEnabled", DEFAULT_AUTO_SEARCH_ON_COMMIT, RamblerEnhancementsSettings::readAutoSearchOnCommitEnabled, RamblerEnhancementsSettings::writeAutoSearchOnCommitEnabled),
        boolField("spokenEditCommandsEnabled", DEFAULT_SPOKEN_EDIT_COMMANDS_ENABLED, RamblerEnhancementsSettings::readSpokenEditCommandsEnabled, RamblerEnhancementsSettings::writeSpokenEditCommandsEnabled),
        boolField("spokenEditBanglaAliases", DEFAULT_SPOKEN_EDIT_BANGLA_ALIASES, RamblerEnhancementsSettings::readSpokenEditBanglaAliases, RamblerEnhancementsSettings::writeSpokenEditBanglaAliases),
        boolField("voiceControlCommandsEnabled", DEFAULT_VOICE_CONTROL_COMMANDS, RamblerEnhancementsSettings::readVoiceControlCommandsEnabled, RamblerEnhancementsSettings::writeVoiceControlCommandsEnabled),
    };

    // Section 7: Bangla script, layout pairing, ITN & auto-punctuation
    private static final Field[] BANGLA_SCRIPT_FIELDS = {
        boolField("scriptFixEnabled", true, GboardRamblerScriptFixSettings::isEnabled, GboardRamblerScriptFixSettings::setEnabled),
        boolField("banglaDigitsEnabled", true, GboardRamblerScriptFixSettings::isBanglaDigitsEnabled, GboardRamblerScriptFixSettings::setBanglaDigitsEnabled),
        boolField("enBnLayoutPair", false, GboardRamblerLayoutPair::isToggleOn, GboardRamblerLayoutPair::setToggleOn),
        boolField("autoPunctuationEnabled", DEFAULT_AUTO_PUNCTUATION_ENABLED, RamblerEnhancementsSettings::readAutoPunctuationEnabled, RamblerEnhancementsSettings::writeAutoPunctuationEnabled),
        strField("autoPunctuationMode", DEFAULT_AUTO_PUNCTUATION_MODE, MAX_SHORT_STRING_LEN, RamblerEnhancementsSettings::readAutoPunctuationMode, RamblerEnhancementsSettings::writeAutoPunctuationMode),
        boolField("banglaItnEnabled", DEFAULT_BANGLA_ITN_ENABLED, RamblerEnhancementsSettings::readBanglaItnEnabled, RamblerEnhancementsSettings::writeBanglaItnEnabled),
    };

    private static final PrefBool[] SWIFTKEY_PREFS = {
        new PrefBool("swiftKeyEnabled", RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED,
                RamblerSwiftKeyShortcutsStore.DEFAULT_SWIFTKEY_ENABLED, false),
        new PrefBool("shortcutsEnabled", RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED,
                RamblerSwiftKeyShortcutsStore.DEFAULT_SHORTCUTS_ENABLED, false),
        new PrefBool("shiftCaseEnabled", PREF_KEY_SWIFTKEY_SHIFT_CASE, false, false),
        new PrefBool("punctTrimEnabled", PREF_KEY_SWIFTKEY_PUNCT_TRIM, false, false),
        new PrefBool("typingStatsEnabled", PREF_KEY_SWIFTKEY_TYPING_STATS, false, false),
        new PrefBool("autoSpaceEnabled", PREF_KEY_SWIFTKEY_AUTO_SPACE, true, true),
        new PrefBool("quickPredictSpaceEnabled", PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE, false, false),
        new PrefBool("backspaceUndoEnabled", PREF_KEY_SWIFTKEY_BACKSPACE_UNDO, false, false),
        new PrefBool("autoCapIEnabled", PREF_KEY_SWIFTKEY_AUTO_CAP_I, false, false),
        new PrefBool("shortcutSpaceExpandEnabled", PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND, false, false),
    };

    private static final PrefBool[] KEYBOARD_PREFS = {
        new PrefBool("amoledDarkKeyboard", PREF_KEY_AMOLED_DARK_KEYBOARD, false, false),
        new PrefBool("clipboardDragReorder", PREF_KEY_CLIPBOARD_DRAG_REORDER, true, true),
    };

    private RamblerBackupManager() {}

    public static String exportJson(Context context) {
        if (context == null) return "{}";
        SharedPreferences cePrefs = preferencesCredentialOnlyOrNull(context);
        if (cePrefs == null) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("app", "rambler-enhancements");
            root.put("exportedAtMs", System.currentTimeMillis());

            root.put("waveform", exportWaveform(context));

            JSONObject behavior = exportFields(context, BEHAVIOR_FIELDS);
            behavior.put("rowSwipeUndoEnabled", readRowSwipeUndoEnabled(context));
            behavior.put("rowSwipeUndoMode", readRowSwipeUndoMode(context));
            behavior.put("rowSwipeUndoRows", readRowSwipeUndoRows(context));
            root.put("behavior", behavior);

            JSONObject voiceActions = exportFields(context, VOICE_ACTION_FIELDS);
            voiceActions.put("autoSearchApps", toJsonArray(readAutoSearchApps(context)));
            root.put("voiceActions", voiceActions);

            JSONObject customInstr = new JSONObject();
            customInstr.put("defaultInstruction", RamblerMuseStatsBridge.readCustomInstruction(context));
            customInstr.put("rules", new JSONArray(
                    RamblerCustomInstructionRules.serializeRulesJson(RamblerCustomInstructionRules.readRules(context))));
            customInstr.put("localeRules", new JSONArray(
                    RamblerCustomInstructionRules.serializeLocaleRulesJson(RamblerCustomInstructionRules.readLocaleRules(context))));
            customInstr.put("disabledApps", toJsonArray(RamblerCustomInstructionRules.readDisabledApps(context)));
            root.put("customInstructions", customInstr);

            root.put("snippets", new JSONArray(
                    RamblerTextPipeline.serializeSnippetsJson(RamblerTextPipeline.readSnippets(context))));
            root.put("replaceRules", new JSONArray(
                    RamblerTextPipeline.serializeReplaceRulesJson(RamblerTextPipeline.readReplaceRules(context))));

            List<String> dictWords = RamblerMuseStatsBridge.readWords(context);
            if (dictWords != null) root.put("voiceDictionaryWords", toJsonArray(dictWords));

            root.put("banglaScript", exportFields(context, BANGLA_SCRIPT_FIELDS));

            JSONObject learnedObj = new JSONObject();
            learnedObj.put("records", new JSONArray(
                    RamblerLearnedFixes.serializeRecordsJson(RamblerLearnedFixes.readRecords(context))));
            learnedObj.put("disabledIds", toJsonArray(RamblerLearnedFixes.readDisabledIds(context)));
            root.put("learnedFixes", learnedObj);

            root.put("atMentions", exportAtMentions(context));
            root.put("swiftKeyShortcuts", exportSwiftKey(context, cePrefs));

            JSONObject kbObj = exportPrefBools(cePrefs, KEYBOARD_PREFS);
            kbObj.put("atMentionsEnabled", RamblerAtMentionStore.isEnabled(context));
            kbObj.put("quickPasteDirectChip", RamblerHiddenFlagOverrideRuntime.isEnabled(context, FLAG_QUICK_PASTE_DIRECT_CHIP, true));
            kbObj.put("nativeEmailCompletion", RamblerHiddenFlagOverrideRuntime.isEnabled(context, FLAG_NATIVE_EMAIL_COMPLETION, false));
            root.put("keyboardPrefs", kbObj);

            JSONObject hiddenFlagsObj = new JSONObject();
            for (RamblerHiddenFlagOverrideRuntime.Entry entry : RamblerHiddenFlagOverrideRuntime.entries()) {
                boolean val = RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG.equals(entry.flagName)
                        ? readAutoParallelRetryEnabled(context)
                        : (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(entry.flagName)
                                ? readPreserveTranscriptOnUndoEnabled(context)
                                : RamblerHiddenFlagOverrideRuntime.isEnabled(context, entry.flagName, entry.defaultEnabled));
                hiddenFlagsObj.put(entry.flagName, val);
            }
            root.put("hiddenFlags", hiddenFlagsObj);
            root.put("hexOffline", exportHexOffline(context));
            root.put("voiceTranslate", exportVoiceTranslate(context));
            root.put("banglaAi", exportBanglaAi(context));

            return root.toString(2) + "\n";
        } catch (Throwable err) {
            Log.w(TAG, "Failed to serialize backup JSON", err);
            return "{}";
        }
    }

    private static JSONObject exportWaveform(Context context) throws JSONException {
        SharedPreferences wPrefs = RamblerWaveformSettings.preferencesOrNull(context);
        RamblerWaveformSettings.SettingsSnapshot wf = RamblerWaveformSettings.snapshot(context);
        RamblerWaveformSettings.SettingsSnapshot orbWf = RamblerWaveformSettings.orbCustomSnapshot(context);
        JSONObject out = new JSONObject();
        out.put("listeningStyle", wf.getListeningStyle());
        out.put("processingStyle", wf.getProcessingStyle());
        out.put("glowLook", wf.getGlowLook());
        out.put("dotSpacingDp", (double) wf.getDotSpacingDp());
        out.put("glowIntensity", (double) wf.getGlowIntensity());
        out.put("voiceResponse", (double) wf.getVoiceResponse());
        out.put("fullBarGlow", wf.isFullBarGlowEnabled());
        out.put("orbBorderFollowsWaveform", RamblerWaveformSettings.readOrbBorderFollowsWaveform(context));
        out.put("orbListeningStyle", orbWf.getListeningStyle());
        out.put("orbProcessingStyle", orbWf.getProcessingStyle());
        for (ColorSlot slot : WAVEFORM_COLOR_SLOTS) {
            out.put(slot.prefix + "Color", slot.colorReader.apply(slot.orb ? orbWf : wf));
            out.put(slot.prefix + "ColorSelection", slot.selReader.apply(wPrefs));
            String custom = slot.customReader.apply(wPrefs);
            if (custom != null) out.put(slot.prefix + "CustomColor", custom);
        }
        return out;
    }

    private static void importWaveform(Context context, JSONObject wf) {
        writeIfString(wf, "listeningStyle", v -> RamblerWaveformSettings.writeListeningStyle(context, v));
        writeIfString(wf, "processingStyle", v -> RamblerWaveformSettings.writeProcessingStyle(context, v));
        writeIfString(wf, "orbListeningStyle", v -> RamblerWaveformSettings.writeOrbListeningStyle(context, v));
        writeIfString(wf, "orbProcessingStyle", v -> RamblerWaveformSettings.writeOrbProcessingStyle(context, v));
        for (ColorSlot slot : WAVEFORM_COLOR_SLOTS) {
            writeIfString(wf, slot.prefix + "CustomColor", v -> slot.customWriter.accept(context, v));
            String color = safeOptString(wf, slot.prefix + "Color", null, MAX_SHORT_STRING_LEN);
            if (color != null) {
                String sel = safeOptString(wf, slot.prefix + "ColorSelection", "", MAX_SHORT_STRING_LEN);
                if (RamblerWaveformSettings.COLOR_SELECTION_CUSTOM.equals(sel)) slot.customWriter.accept(context, color);
                else slot.colorWriter.accept(context, color);
            }
        }
        RamblerWaveformSettings.writeTuning(
                context,
                safeOptString(wf, "glowLook", RamblerWaveformSettings.DEFAULT_GLOW_LOOK, MAX_SHORT_STRING_LEN),
                (float) wf.optDouble("dotSpacingDp", RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP),
                (float) wf.optDouble("glowIntensity", RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY),
                (float) wf.optDouble("voiceResponse", RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE));
        if (wf.has("fullBarGlow")) {
            RamblerWaveformSettings.writeFullBarGlowEnabled(
                    context, wf.optBoolean("fullBarGlow", RamblerWaveformSettings.DEFAULT_FULL_BAR_GLOW));
        }
        if (wf.has("orbBorderFollowsWaveform")) {
            RamblerWaveformSettings.writeOrbBorderFollowsWaveform(
                    context, wf.optBoolean("orbBorderFollowsWaveform", RamblerWaveformSettings.DEFAULT_ORB_FOLLOWS_WAVEFORM));
        }
    }

    private static void writeIfString(
            JSONObject obj, String key, java.util.function.Consumer<String> writer) {
        String val = safeOptString(obj, key, null, MAX_SHORT_STRING_LEN);
        if (val != null) writer.accept(val);
    }

    private static JSONObject exportAtMentions(Context context) throws JSONException {
        JSONObject out = new JSONObject();
        out.put("enabled", RamblerAtMentionStore.isEnabled(context));
        out.put("hashtagsEnabled", RamblerAtMentionStore.isHashtagsEnabled(context));
        out.put("macrosEnabled", RamblerAtMentionStore.isMacrosEnabled(context));
        JSONArray arr = new JSONArray();
        for (RamblerAtMentionStore.Entry entry : RamblerAtMentionStore.readEntries(context)) {
            if (entry == null || entry.token == null) continue;
            JSONObject item = new JSONObject()
                    .put("token", entry.token)
                    .put("count", entry.count)
                    .put("lastUsedMs", entry.lastUsedMs)
                    .put("pinned", entry.pinned);
            if (entry.expansion != null && !entry.expansion.isEmpty()) item.put("expansion", entry.expansion);
            if (entry.kind != null) item.put("kind", entry.kind.name());
            arr.put(item);
        }
        return out.put("entries", arr);
    }

    private static JSONObject exportSwiftKey(Context context, SharedPreferences cePrefs) throws JSONException {
        JSONObject out = exportPrefBools(cePrefs, SWIFTKEY_PREFS);
        JSONArray arr = new JSONArray();
        for (RamblerSwiftKeyShortcutsStore.Shortcut s : RamblerSwiftKeyShortcutsStore.readShortcuts(context)) {
            if (s == null || s.trigger == null || s.expansion == null) continue;
            arr.put(new JSONObject().put("trigger", s.trigger).put("expansion", s.expansion).put("pinned", s.pinned));
        }
        return out.put("shortcuts", arr);
    }

    private static JSONObject exportFields(Context context, Field[] fields) throws JSONException {
        JSONObject out = new JSONObject();
        for (Field f : fields) f.exporter.exportTo(context, out);
        return out;
    }

    private static void importFields(Context context, JSONObject obj, Field[] fields) {
        for (Field f : fields) f.importer.accept(context, obj);
    }

    private static JSONObject exportPrefBools(SharedPreferences prefs, PrefBool[] defs) throws JSONException {
        JSONObject out = new JSONObject();
        for (PrefBool d : defs) out.put(d.jsonKey, prefs.getBoolean(d.prefKey, d.exportDefault));
        return out;
    }

    private static boolean importPrefBools(SharedPreferences prefs, JSONObject obj, PrefBool[] defs) {
        SharedPreferences.Editor ed = prefs.edit();
        for (PrefBool d : defs) {
            if (obj.has(d.jsonKey)) ed.putBoolean(d.prefKey, obj.optBoolean(d.jsonKey, d.importDefault));
        }
        return ed.commit();
    }

    private static JSONArray toJsonArray(Iterable<String> items) {
        JSONArray arr = new JSONArray();
        for (String s : items) arr.put(s);
        return arr;
    }

    private static <C extends Collection<String>> C readBoundedStrings(
            JSONArray arr, int cap, int maxLen, C out) {
        for (int i = 0; i < arr.length() && out.size() < cap; i++) {
            String s = safeOptArrayString(arr, i, "", maxLen).trim();
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    private static <T> boolean importCappedList(
            Context context, JSONArray arr, int cap,
            Function<String, List<T>> parser, BiPredicate<Context, List<T>> writer) {
        if (arr == null) return true;
        List<T> parsed = parser.apply(sliceJsonArray(arr, cap).toString());
        if (parsed.size() > cap) parsed = new ArrayList<>(parsed.subList(0, cap));
        return writer.test(context, parsed);
    }

    private static String sanitizeJsonString(Object raw, String fallback, int maxLen) {
        if (raw == null || raw == JSONObject.NULL || !(raw instanceof String val)) return fallback;
        return (maxLen > 0 && val.length() > maxLen) ? val.substring(0, maxLen) : val;
    }

    static String safeOptString(JSONObject obj, String key, String fallback, int maxLen) {
        if (obj == null || key == null || !obj.has(key) || obj.isNull(key)) return fallback;
        return sanitizeJsonString(obj.opt(key), fallback, maxLen);
    }

    private static String safeOptArrayString(JSONArray arr, int index, String fallback, int maxLen) {
        if (arr == null || index < 0 || index >= arr.length() || arr.isNull(index)) return fallback;
        return sanitizeJsonString(arr.opt(index), fallback, maxLen);
    }

    static JSONArray sliceJsonArray(JSONArray arr, int maxItems) {
        if (arr == null || maxItems < 0 || arr.length() <= maxItems) return arr;
        JSONArray sliced = new JSONArray();
        for (int i = 0; i < maxItems; i++) sliced.put(arr.opt(i));
        return sliced;
    }

    private static boolean allNull(Object... values) {
        for (Object v : values) if (v != null) return false;
        return true;
    }

    public static ImportResult importJson(Context context, String rawJson) {
        return importJsonInternal(context, rawJson, true);
    }

    private static ImportResult importJsonInternal(Context context, String rawJson, boolean allowRollback) {
        if (context == null || rawJson == null || rawJson.isEmpty()) {
            return new ImportResult(false, "Backup file is empty.");
        }
        if (rawJson.length() > MAX_BACKUP_JSON_BYTES
                || (rawJson.length() > MAX_BACKUP_JSON_BYTES / 4
                        && rawJson.getBytes(StandardCharsets.UTF_8).length > MAX_BACKUP_JSON_BYTES)) {
            return new ImportResult(false, "Backup file is too large (maximum supported size is 5 MB).");
        }
        if (rawJson.trim().isEmpty()) return new ImportResult(false, "Backup file is empty.");
        SharedPreferences cePrefs = preferencesCredentialOnlyOrNull(context);
        if (cePrefs == null) {
            return new ImportResult(false,
                    "Unlock your device before restoring a backup (credential storage is locked).");
        }
        String preRestoreSnapshot = null, prePendingWords = null;
        boolean mutated = false;
        try {
            JSONObject root = new JSONObject(rawJson);
            int version = root.optInt("schemaVersion", 0);
            if (version <= 0 || version > SCHEMA_VERSION) {
                return new ImportResult(false, "Unrecognized backup format (schemaVersion=" + version + ").");
            }
            if (root.has("app") && !"rambler-enhancements".equals(safeOptString(root, "app", "", MAX_SHORT_STRING_LEN))) {
                return new ImportResult(false, "Unrecognized backup application identifier.");
            }

            JSONObject wf = root.optJSONObject("waveform");
            JSONObject behavior = root.optJSONObject("behavior");
            JSONObject voiceActions = root.optJSONObject("voiceActions");
            JSONObject customInstr = root.optJSONObject("customInstructions");
            JSONArray snippetsArr = root.optJSONArray("snippets");
            JSONArray replaceArr = root.optJSONArray("replaceRules");
            JSONArray wordsArr = root.optJSONArray("voiceDictionaryWords");
            JSONObject banglaObj = root.optJSONObject("banglaScript");
            JSONObject learnedObj = root.optJSONObject("learnedFixes");
            JSONObject mentionsObj = root.optJSONObject("atMentions");
            JSONObject swiftKeyObj = root.optJSONObject("swiftKeyShortcuts");
            JSONObject kbObj = root.optJSONObject("keyboardPrefs");
            JSONObject hiddenFlagsObj = root.optJSONObject("hiddenFlags");
            JSONObject hexOfflineObj = root.optJSONObject("hexOffline");
            JSONObject voiceTranslateObj = root.optJSONObject("voiceTranslate");
            JSONObject banglaAiObj = root.optJSONObject("banglaAi");

            if (allNull(wf, behavior, voiceActions, customInstr, snippetsArr, replaceArr,
                    wordsArr, banglaObj, learnedObj, mentionsObj, swiftKeyObj, kbObj,
                    hiddenFlagsObj, hexOfflineObj, voiceTranslateObj, banglaAiObj)) {
                return new ImportResult(false, "Backup file contains no recognized Rambler settings.");
            }

            if (allowRollback) {
                preRestoreSnapshot = exportJson(context);
                prePendingWords = cePrefs.getString(PREF_KEY_PENDING_RESTORE_WORDS, null);
            }
            mutated = true;

            int restoredSections = 0;
            boolean restoredVoiceToolbarFlags = false;
            List<String> failedSections = new ArrayList<>();

            if (wf != null) { importWaveform(context, wf); restoredSections++; }
            if (behavior != null) {
                importFields(context, behavior, BEHAVIOR_FIELDS);
                restoredVoiceToolbarFlags = behavior.has("nativeVoiceToolbarEnabled")
                        || behavior.has("autoCollapseOnMic") || behavior.has("directToVoiceToolbar");
                boolean rowSwipeOk = true;
                if (behavior.has("rowSwipeUndoEnabled")) {
                    rowSwipeOk &= writeRowSwipeUndoEnabled(context, behavior.optBoolean("rowSwipeUndoEnabled", DEFAULT_ROW_SWIPE_UNDO_ENABLED));
                }
                if (behavior.has("rowSwipeUndoMode") && !behavior.isNull("rowSwipeUndoMode")) {
                    rowSwipeOk &= writeRowSwipeUndoMode(context, safeOptString(behavior, "rowSwipeUndoMode", DEFAULT_ROW_SWIPE_UNDO_MODE, MAX_SHORT_STRING_LEN));
                }
                if (behavior.has("rowSwipeUndoRows") && !behavior.isNull("rowSwipeUndoRows")) {
                    rowSwipeOk &= writeRowSwipeUndoRows(context, safeOptString(behavior, "rowSwipeUndoRows", DEFAULT_ROW_SWIPE_UNDO_ROWS, 256));
                }
                if (!rowSwipeOk) failedSections.add("row swipe undo");
                restoredSections++;
            }
            if (voiceActions != null) {
                importFields(context, voiceActions, VOICE_ACTION_FIELDS);
                JSONArray appsArr = voiceActions.optJSONArray("autoSearchApps");
                if (appsArr != null) {
                    writeAutoSearchApps(context, readBoundedStrings(appsArr, MAX_IMPORT_DICT, 256,
                            new ArrayList<>(Math.min(appsArr.length(), MAX_IMPORT_DICT))));
                }
                restoredSections++;
            }
            if (customInstr != null) {
                if (customInstr.has("defaultInstruction") && !customInstr.isNull("defaultInstruction")) {
                    RamblerMuseStatsBridge.writeCustomInstruction(
                            context, safeOptString(customInstr, "defaultInstruction", "", MAX_LONG_STRING_LEN));
                }
                if (!importCappedList(context, customInstr.optJSONArray("rules"), MAX_IMPORT_RULES,
                        RamblerCustomInstructionRules::parseRulesJson, RamblerCustomInstructionRules::writeRules)) {
                    failedSections.add("app rules");
                }
                if (!importCappedList(context, customInstr.optJSONArray("localeRules"), MAX_IMPORT_RULES,
                        RamblerCustomInstructionRules::parseLocaleRulesJson, RamblerCustomInstructionRules::writeLocaleRules)) {
                    failedSections.add("language rules");
                }
                JSONArray disArr = customInstr.optJSONArray("disabledApps");
                if (disArr != null) {
                    RamblerCustomInstructionRules.writeDisabledApps(context, readBoundedStrings(disArr, MAX_IMPORT_DICT, 256,
                            new ArrayList<>(Math.min(disArr.length(), MAX_IMPORT_DICT))));
                }
                restoredSections++;
            }
            if (snippetsArr != null) {
                if (!importCappedList(context, snippetsArr, MAX_IMPORT_SNIPPETS,
                        RamblerTextPipeline::parseSnippetsJson, RamblerTextPipeline::writeSnippets)) {
                    failedSections.add("voice snippets");
                }
                restoredSections++;
            }
            if (replaceArr != null) {
                if (!importCappedList(context, replaceArr, MAX_IMPORT_RULES,
                        RamblerTextPipeline::parseReplaceRulesJson, RamblerTextPipeline::writeReplaceRules)) {
                    failedSections.add("find & replace rules");
                }
                restoredSections++;
            }

            // Section 6 (voiceDictionaryWords) is intentionally deferred until after the
            // failedSections rollback check so a failure in sections 7-12 never leaves
            // un-rolled-back mutations in MUSE_STATS.

            if (banglaObj != null) { importFields(context, banglaObj, BANGLA_SCRIPT_FIELDS); restoredSections++; }
            if (learnedObj != null) {
                boolean learnedOk = importCappedList(context, learnedObj.optJSONArray("records"), MAX_IMPORT_FIXES,
                        RamblerLearnedFixes::parseRecordsJson, RamblerLearnedFixes::writeRecords);
                JSONArray disArr = learnedObj.optJSONArray("disabledIds");
                if (disArr != null) {
                    learnedOk &= RamblerLearnedFixes.writeDisabledIds(
                            context, readBoundedStrings(disArr, MAX_IMPORT_FIXES, 256, new LinkedHashSet<>()));
                }
                if (!learnedOk) failedSections.add("learned fixes");
                restoredSections++;
            }
            if (mentionsObj != null) { importAtMentions(context, mentionsObj, failedSections); restoredSections++; }
            if (swiftKeyObj != null) { importSwiftKey(context, cePrefs, swiftKeyObj, failedSections); restoredSections++; }
            if (kbObj != null) {
                if (!importPrefBools(cePrefs, kbObj, KEYBOARD_PREFS)) failedSections.add("keyboard preferences");
                if (kbObj.has("atMentionsEnabled") && mentionsObj == null) {
                    RamblerAtMentionStore.setEnabled(context, kbObj.optBoolean("atMentionsEnabled", true));
                }
                if (kbObj.has("quickPasteDirectChip")
                        && (hiddenFlagsObj == null || !hiddenFlagsObj.has(FLAG_QUICK_PASTE_DIRECT_CHIP))) {
                    RamblerHiddenFlagOverrideRuntime.setEnabled(
                            context, FLAG_QUICK_PASTE_DIRECT_CHIP, kbObj.optBoolean("quickPasteDirectChip", true));
                }
                if (kbObj.has("nativeEmailCompletion")
                        && (hiddenFlagsObj == null || !hiddenFlagsObj.has(FLAG_NATIVE_EMAIL_COMPLETION))) {
                    RamblerHiddenFlagOverrideRuntime.setEnabled(
                            context, FLAG_NATIVE_EMAIL_COMPLETION, kbObj.optBoolean("nativeEmailCompletion", false));
                }
                restoredSections++;
            }
            if (hiddenFlagsObj != null) {
                importHiddenFlags(context, hiddenFlagsObj, behavior);
                restoredSections++;
            }
            if (hexOfflineObj != null) {
                importHexOffline(context, hexOfflineObj);
                restoredSections++;
            }
            if (voiceTranslateObj != null) {
                importVoiceTranslate(context, voiceTranslateObj);
                restoredSections++;
            }
            if (banglaAiObj != null) {
                importBanglaAi(context, banglaAiObj);
                restoredSections++;
            }

            if (restoredVoiceToolbarFlags) RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(context);
            RamblerFlagRuntime.refreshLiveFlags();

            if (!failedSections.isEmpty()) {
                if (allowRollback && preRestoreSnapshot != null && preRestoreSnapshot.length() > 2) {
                    rollbackSnapshot(context, cePrefs, preRestoreSnapshot, prePendingWords);
                }
                return new ImportResult(false, "Could not save " + String.join(", ", failedSections)
                        + " (credential storage locked or unavailable).");
            }
            if (restoredSections == 0 && wordsArr == null) {
                return new ImportResult(false, "Backup file contains no recognized Rambler settings.");
            }

            // 6. Voice dictionary words (deferred until after failedSections check).
            int dictAdded = 0;
            boolean dictPending = false;
            if (wordsArr != null && allowRollback) {
                LinkedHashSet<String> words = readBoundedStrings(wordsArr, MAX_IMPORT_DICT, 256, new LinkedHashSet<>());
                if (words.isEmpty()) {
                    clearPendingDictionaryWords(context);
                } else if (RamblerMuseStatsBridge.addWords(context, words)) {
                    dictAdded = words.size();
                    clearPendingDictionaryWords(context);
                } else if (RamblerMuseStatsBridge.isAtCeiling(context)) {
                    clearPendingDictionaryWords(context);
                } else {
                    savePendingDictionaryWords(context, words);
                    synchronized (PENDING_FLUSH_LOCK) { lastPendingFlushMs = -1L; }
                    dictPending = true;
                }
            }

            StringBuilder summary = new StringBuilder("Restored ").append(restoredSections).append(" setting section(s)");
            if (dictAdded > 0) summary.append(" + ").append(dictAdded).append(" dictionary word(s)");
            else if (dictPending) summary.append(" (dictate once to restore dictionary words)");
            return new ImportResult(true, summary.append('.').toString());
        } catch (Throwable err) {
            if (allowRollback && mutated && preRestoreSnapshot != null && preRestoreSnapshot.length() > 2) {
                rollbackSnapshot(context, cePrefs, preRestoreSnapshot, prePendingWords);
            }
            Log.w(TAG, "Failed to import backup JSON", err);
            return new ImportResult(false, "Invalid backup JSON file.");
        }
    }

    private static void importHiddenFlags(Context context, JSONObject hiddenFlagsObj, JSONObject behavior) {
        boolean hasBehaviorRetry = behavior != null && behavior.has("autoParallelRetry");
        boolean hasBehaviorPreserve = behavior != null && behavior.has("preserveTranscriptOnUndo");
        for (RamblerHiddenFlagOverrideRuntime.Entry entry : RamblerHiddenFlagOverrideRuntime.entries()) {
            if (!hiddenFlagsObj.has(entry.flagName)) continue;
            if (RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG.equals(entry.flagName) && hasBehaviorRetry) continue;
            if (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(entry.flagName) && hasBehaviorPreserve) continue;
            boolean val = hiddenFlagsObj.optBoolean(entry.flagName, entry.defaultEnabled);
            RamblerHiddenFlagOverrideRuntime.setEnabled(context, entry.flagName, val);
            if (RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG.equals(entry.flagName)) {
                writeAutoParallelRetryEnabled(context, val);
            } else if (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(entry.flagName)) {
                writePreserveTranscriptOnUndoEnabled(context, val);
            }
        }
    }

    private static void importAtMentions(Context context, JSONObject mentionsObj, List<String> failedSections) {
        if (mentionsObj.has("enabled")) {
            RamblerAtMentionStore.setEnabled(context, mentionsObj.optBoolean("enabled", RamblerAtMentionStore.DEFAULT_ENABLED));
        }
        if (mentionsObj.has("hashtagsEnabled")) {
            RamblerAtMentionStore.setHashtagsEnabled(context, mentionsObj.optBoolean("hashtagsEnabled", true));
        }
        if (mentionsObj.has("macrosEnabled")) {
            RamblerAtMentionStore.setMacrosEnabled(context, mentionsObj.optBoolean("macrosEnabled", true));
        }
        JSONArray entriesArr = mentionsObj.optJSONArray("entries");
        if (entriesArr == null) return;
        List<RamblerAtMentionStore.Entry> entries = new ArrayList<>(Math.min(entriesArr.length(), MAX_IMPORT_STRIP));
        for (int i = 0; i < entriesArr.length() && entries.size() < MAX_IMPORT_STRIP; i++) {
            JSONObject item = entriesArr.optJSONObject(i);
            if (item == null) continue;
            String tok = safeOptString(item, "token", "", 256).trim();
            if (tok.isEmpty()) continue;
            RamblerAtMentionStore.EntryKind kind = null;
            String rawKind = safeOptString(item, "kind", "", MAX_SHORT_STRING_LEN).trim();
            if (!rawKind.isEmpty()) {
                try { kind = RamblerAtMentionStore.EntryKind.valueOf(rawKind); }
                catch (IllegalArgumentException ignored) {}
            }
            entries.add(new RamblerAtMentionStore.Entry(
                    tok, item.optInt("count", 1), item.optLong("lastUsedMs", 0L),
                    item.optBoolean("pinned", false), safeOptString(item, "expansion", null, 4096), kind));
        }
        if (!RamblerAtMentionStore.replaceEntries(context, entries)) failedSections.add("personalized strip");
    }

    private static void importSwiftKey(
            Context context, SharedPreferences cePrefs, JSONObject swiftKeyObj, List<String> failedSections) {
        if (!importPrefBools(cePrefs, swiftKeyObj, SWIFTKEY_PREFS)) failedSections.add("SwiftKey settings");
        JSONArray shortcutsArr = swiftKeyObj.optJSONArray("shortcuts");
        if (shortcutsArr != null) {
            int cap = Math.min(RamblerSwiftKeyShortcutsStore.MAX_SHORTCUTS, MAX_IMPORT_SNIPPETS);
            List<RamblerSwiftKeyShortcutsStore.Shortcut> imported = new ArrayList<>(Math.min(shortcutsArr.length(), cap));
            for (int i = 0; i < shortcutsArr.length() && imported.size() < cap; i++) {
                JSONObject item = shortcutsArr.optJSONObject(i);
                if (item == null) continue;
                String trig = safeOptString(item, "trigger", "", MAX_SHORT_STRING_LEN);
                if (trig.trim().isEmpty()) continue;
                imported.add(new RamblerSwiftKeyShortcutsStore.Shortcut(
                        trig, safeOptString(item, "expansion", "", 4096), item.optBoolean("pinned", false)));
            }
            if (!RamblerSwiftKeyShortcutsStore.replaceShortcuts(context, imported)) {
                failedSections.add("SwiftKey shortcuts");
            }
        }
        invalidateSwiftKeyRuntimeCacheSafely();
    }

    private static JSONObject exportHexOffline(Context context) throws JSONException {
        HexOfflineSettings.Snapshot s = HexOfflineSettings.snapshot(context);
        JSONObject out = new JSONObject();
        out.put("voiceTypingMode", readVoiceTypingMode(context));
        out.put("style", s.style);
        out.put("language", s.language);
        out.put("engine", s.engine);
        out.put("removeFillers", s.removeFillers);
        out.put("hedgeMode", s.hedgeMode);
        out.put("smartLists", s.smartLists);
        out.put("spokenNumbers", s.spokenNumbers);
        out.put("punctuationCommands", s.punctuationCommands);
        out.put("voiceEditCommands", s.voiceEditCommands);
        out.put("sentenceEnds", s.sentenceEnds);
        out.put("letterCase", s.letterCase);
        out.put("frenchSpacing", s.frenchSpacing);
        out.put("signature", s.signature);
        out.put("vadStreaming", s.vadStreaming);
        out.put("vadPauseMs", s.vadPauseMs);
        out.put("silenceAutoStopMs", s.silenceAutoStopMs);
        out.put("voiceOnlyBar", s.voiceOnlyBar);
        out.put("soundsEnabled", s.soundsEnabled);
        out.put("learnFromFixes", s.learnFromFixes);
        out.put("hexWords", new JSONObject(HexVocabularyStore.exportHexWordsJson(HexVocabularyStore.snapshot(context))));
        return out;
    }

    private static void importHexOffline(Context context, JSONObject obj) {
        writeIfString(obj, "voiceTypingMode", v -> writeVoiceTypingMode(context, v));
        writeIfString(obj, "style", v -> HexOfflineSettings.writeStyle(context, v));
        writeIfString(obj, "language", v -> HexOfflineSettings.writeLanguage(context, v));
        writeIfString(obj, "engine", v -> HexOfflineSettings.writeEngine(context, v));
        if (obj.has("removeFillers")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_REMOVE_FILLERS, obj.optBoolean("removeFillers", true));
        writeIfString(obj, "hedgeMode", v -> HexOfflineSettings.writeString(context, HexOfflineSettings.PREF_KEY_HEDGE_MODE, v));
        if (obj.has("smartLists")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_SMART_LISTS, obj.optBoolean("smartLists", true));
        if (obj.has("spokenNumbers")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_SPOKEN_NUMBERS, obj.optBoolean("spokenNumbers", true));
        if (obj.has("punctuationCommands")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_PUNCTUATION_COMMANDS, obj.optBoolean("punctuationCommands", true));
        if (obj.has("voiceEditCommands")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_VOICE_EDIT_COMMANDS, obj.optBoolean("voiceEditCommands", true));
        if (obj.has("sentenceEnds")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_SENTENCE_ENDS, obj.optBoolean("sentenceEnds", true));
        writeIfString(obj, "letterCase", v -> HexOfflineSettings.writeString(context, HexOfflineSettings.PREF_KEY_LETTER_CASE, v));
        if (obj.has("frenchSpacing")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_FRENCH_SPACING, obj.optBoolean("frenchSpacing", false));
        writeIfString(obj, "signature", v -> HexOfflineSettings.writeString(context, HexOfflineSettings.PREF_KEY_SIGNATURE, v));
        if (obj.has("vadStreaming")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_VAD_STREAMING, obj.optBoolean("vadStreaming", true));
        if (obj.has("vadPauseMs")) HexOfflineSettings.writeInt(context, HexOfflineSettings.PREF_KEY_VAD_PAUSE_MS, obj.optInt("vadPauseMs", HexOfflineSettings.DEFAULT_VAD_PAUSE_MS));
        if (obj.has("silenceAutoStopMs")) HexOfflineSettings.writeInt(context, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, obj.optInt("silenceAutoStopMs", HexOfflineSettings.DEFAULT_SILENCE_AUTO_STOP_MS));
        if (obj.has("voiceOnlyBar")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, obj.optBoolean("voiceOnlyBar", false));
        if (obj.has("soundsEnabled")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, obj.optBoolean("soundsEnabled", true));
        if (obj.has("learnFromFixes")) HexOfflineSettings.writeBoolean(context, HexOfflineSettings.PREF_KEY_LEARN_FROM_FIXES, obj.optBoolean("learnFromFixes", true));
        JSONObject hw = obj.optJSONObject("hexWords");
        if (hw != null) HexVocabularyStore.importHexWordsJson(context, hw.toString());
    }

    private static JSONObject exportVoiceTranslate(Context context) throws JSONException {
        RamblerVoiceTranslateSettings.Snapshot s = RamblerVoiceTranslateSettings.snapshot(context);
        JSONObject out = new JSONObject();
        out.put("enabled", s.enabled);
        out.put("sourceLang", s.sourceLang);
        out.put("targetLang", s.targetLang);
        out.put("nextDictationOnly", s.nextDictationOnly);
        out.put("engine", s.engine);
        out.put("applyStyleAfterTranslate", s.applyStyleAfterTranslate);
        out.put("showUndoOriginalChip", s.showUndoOriginalChip);
        out.put("showButtonUnderStrip", s.showButtonUnderStrip);
        out.put("alwaysShowUnderStrip", s.alwaysShowUnderStrip);
        return out;
    }

    private static void importVoiceTranslate(Context context, JSONObject obj) {
        if (obj.has("enabled")) RamblerVoiceTranslateSettings.writeEnabled(context, obj.optBoolean("enabled", false));
        writeIfString(obj, "sourceLang", v -> RamblerVoiceTranslateSettings.writeSourceLang(context, v));
        writeIfString(obj, "targetLang", v -> RamblerVoiceTranslateSettings.writeTargetLang(context, v));
        if (obj.has("nextDictationOnly")) RamblerVoiceTranslateSettings.writeNextDictationOnly(context, obj.optBoolean("nextDictationOnly", false));
        writeIfString(obj, "engine", v -> RamblerVoiceTranslateSettings.writeEngine(context, v));
        if (obj.has("applyStyleAfterTranslate")) RamblerVoiceTranslateSettings.writeBoolean(context, RamblerVoiceTranslateSettings.PREF_KEY_KEEP_STYLE, obj.optBoolean("applyStyleAfterTranslate", true));
        if (obj.has("showUndoOriginalChip")) RamblerVoiceTranslateSettings.writeBoolean(context, RamblerVoiceTranslateSettings.PREF_KEY_UNDO_CHIP, obj.optBoolean("showUndoOriginalChip", true));
        if (obj.has("showButtonUnderStrip")) RamblerVoiceTranslateSettings.writeBoolean(context, RamblerVoiceTranslateSettings.PREF_KEY_UNDER_STRIP_BUTTON, obj.optBoolean("showButtonUnderStrip", true));
        if (obj.has("alwaysShowUnderStrip")) RamblerVoiceTranslateSettings.writeBoolean(context, RamblerVoiceTranslateSettings.PREF_KEY_ALWAYS_SHOW_UNDER_STRIP, obj.optBoolean("alwaysShowUnderStrip", false));
    }

    private static JSONObject exportBanglaAi(Context context) throws JSONException {
        RamblerBanglaAiSettings.Snapshot s = RamblerBanglaAiSettings.snapshot(context);
        JSONObject out = new JSONObject();
        out.put("rewriteEnabled", s.rewriteEnabled);
        out.put("smartRepliesEnabled", s.smartRepliesEnabled);
        out.put("contextSuggestionsEnabled", s.contextSuggestionsEnabled);
        out.put("styleLearningEnabled", s.styleLearningEnabled);
        out.put("showToolbarButton", s.showToolbarButton);
        out.put("clipboardReplyContextEnabled", s.clipboardReplyContextEnabled);
        out.put("prioritizeContextChips", s.prioritizeContextChips);
        out.put("preferredRewriteMode", s.preferredRewriteMode);
        return out;
    }

    private static void importBanglaAi(Context context, JSONObject obj) {
        if (obj.has("rewriteEnabled")) RamblerBanglaAiSettings.writeRewriteEnabled(context, obj.optBoolean("rewriteEnabled", false));
        if (obj.has("smartRepliesEnabled")) RamblerBanglaAiSettings.writeSmartRepliesEnabled(context, obj.optBoolean("smartRepliesEnabled", false));
        if (obj.has("contextSuggestionsEnabled")) RamblerBanglaAiSettings.writeContextSuggestionsEnabled(context, obj.optBoolean("contextSuggestionsEnabled", false));
        if (obj.has("styleLearningEnabled")) RamblerBanglaAiSettings.writeStyleLearningEnabled(context, obj.optBoolean("styleLearningEnabled", false));
        if (obj.has("showToolbarButton")) RamblerBanglaAiSettings.writeShowToolbarButton(context, obj.optBoolean("showToolbarButton", true));
        if (obj.has("clipboardReplyContextEnabled")) RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(context, obj.optBoolean("clipboardReplyContextEnabled", false));
        if (obj.has("prioritizeContextChips")) RamblerBanglaAiSettings.writePrioritizeContextChips(context, obj.optBoolean("prioritizeContextChips", false));
        writeIfString(obj, "preferredRewriteMode", v -> RamblerBanglaAiSettings.writePreferredRewriteMode(context, v));
    }

    private static void rollbackSnapshot(
            Context context, SharedPreferences cePrefs, String snapshotJson, String previousPendingWords) {
        try { importJsonInternal(context, snapshotJson, false); }
        catch (Throwable rollbackErr) { Log.w(TAG, "Failed to roll back backup import snapshot", rollbackErr); }
        try {
            if (cePrefs != null) {
                SharedPreferences.Editor ed = cePrefs.edit();
                if (previousPendingWords == null) ed.remove(PREF_KEY_PENDING_RESTORE_WORDS);
                else ed.putString(PREF_KEY_PENDING_RESTORE_WORDS, previousPendingWords);
                ed.commit();
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Best-effort flush of dictionary words staged during an earlier backup import when
     * {@code MUSE_STATS} was not yet initialized. Rate-limited to once every 15s on commit paths.
     */
    public static int flushPendingDictionaryWords(Context context) {
        return flushPendingDictionaryWords(context, false);
    }

    public static int flushPendingDictionaryWords(Context context, boolean force) {
        if (context == null) return 0;
        synchronized (PENDING_FLUSH_LOCK) {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            if (prefs == null) return 0;
            String raw = prefs.getString(PREF_KEY_PENDING_RESTORE_WORDS, null);
            if (raw == null || raw.isEmpty()) return 0;
            long now = SystemClock.uptimeMillis();
            if (!force && lastPendingFlushMs >= 0L && now - lastPendingFlushMs < PENDING_FLUSH_COOLDOWN_MS) return 0;
            lastPendingFlushMs = now;
            try {
                LinkedHashSet<String> words = readBoundedStrings(new JSONArray(raw), MAX_IMPORT_DICT, 256, new LinkedHashSet<>());
                if (words.isEmpty()) { clearPendingDictionaryWordsLocked(prefs); return 0; }
                List<String> existing = RamblerMuseStatsBridge.readWords(context);
                if (existing == null) return 0;
                if (existing.size() >= RamblerMuseStatsBridge.MAX_WORDS) { clearPendingDictionaryWordsLocked(prefs); return 0; }
                if (RamblerMuseStatsBridge.addWords(context, words)) {
                    clearPendingDictionaryWordsLocked(prefs);
                    return Math.min(words.size(), Math.max(0, RamblerMuseStatsBridge.MAX_WORDS - existing.size()));
                }
                if (RamblerMuseStatsBridge.isAtCeiling(context)) clearPendingDictionaryWordsLocked(prefs);
            } catch (Throwable err) {
                Log.w(TAG, "Failed to flush pending backup dictionary words", err);
            }
            return 0;
        }
    }

    private static void savePendingDictionaryWords(Context context, Set<String> words) {
        if (words == null || words.isEmpty()) return;
        synchronized (PENDING_FLUSH_LOCK) {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            if (prefs == null) return;
            try {
                JSONArray arr = new JSONArray();
                int count = 0;
                for (String w : words) {
                    if (count++ >= MAX_IMPORT_DICT) break;
                    arr.put(w);
                }
                prefs.edit().putString(PREF_KEY_PENDING_RESTORE_WORDS, arr.toString()).commit();
            } catch (Throwable ignored) {}
        }
    }

    private static void invalidateSwiftKeyRuntimeCacheSafely() {
        try { Class.forName(SWIFTKEY_RUNTIME_CLASS).getMethod("invalidateCache").invoke(null); }
        catch (Throwable ignored) {}
    }

    private static void clearPendingDictionaryWords(Context context) {
        synchronized (PENDING_FLUSH_LOCK) {
            clearPendingDictionaryWordsLocked(preferencesCredentialOnlyOrNull(context));
        }
    }

    private static void clearPendingDictionaryWordsLocked(SharedPreferences prefs) {
        try {
            if (prefs != null && prefs.contains(PREF_KEY_PENDING_RESTORE_WORDS)) {
                prefs.edit().remove(PREF_KEY_PENDING_RESTORE_WORDS).commit();
            }
        } catch (Throwable ignored) {}
    }
}
