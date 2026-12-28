package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import org.json.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.*;

/** Exports and imports the full Rambler Enhancements configuration as a single portable JSON file.
 * Intentionally excludes local dictation history entries and writing-style profile data. */
public final class RamblerBackupManager {
    public static final int SCHEMA_VERSION = 1;
    public static final int MAX_BACKUP_JSON_BYTES = 5 * 1024 * 1024;
    public static final int MAX_IMPORT_RULES = 200;
    public static final int MAX_IMPORT_SNIPPETS = 200;
    public static final int MAX_IMPORT_FIXES = 200;
    public static final int MAX_IMPORT_STRIP = 250;
    public static final int MAX_IMPORT_DICT = 500;
    public static final String BACKUP_FILE_NAME = "rambler-enhancements-backup.json";
    public static final String PREF_KEY_PENDING_RESTORE_WORDS = "pref_rambler_pending_restore_words_v1";
    private static final long PENDING_FLUSH_COOLDOWN_MS = 15_000L;
    private static final Object PENDING_FLUSH_LOCK = new Object();
    private static final String PREF_KEY_AMOLED_DARK_KEYBOARD = "pref_rambler_amoled_dark_keyboard",
            PREF_KEY_CLIPBOARD_DRAG_REORDER = "pref_rambler_clipboard_drag_reorder",
            FLAG_QUICK_PASTE_DIRECT_CHIP = "enable_system_clipboard_direct_paste_for_quick_paste",
            FLAG_NATIVE_EMAIL_COMPLETION = "enable_email_provider_completion",
            SWIFTKEY_RUNTIME_CLASS = "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime";
    static final String PREF_KEY_SWIFTKEY_SHIFT_CASE = "pref_rambler_swiftkey_strip_case_enabled",
            PREF_KEY_SWIFTKEY_PUNCT_TRIM = "pref_rambler_swiftkey_punct_trim_enabled",
            PREF_KEY_SWIFTKEY_TYPING_STATS = "pref_rambler_swiftkey_typing_stats_enabled",
            PREF_KEY_SWIFTKEY_AUTO_SPACE = "pref_rambler_swiftkey_auto_space",
            PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE = "pref_rambler_swiftkey_quick_predict_space_enabled",
            PREF_KEY_SWIFTKEY_BACKSPACE_UNDO = "pref_rambler_swiftkey_backspace_undo_enabled",
            PREF_KEY_SWIFTKEY_AUTO_CAP_I = "pref_rambler_swiftkey_auto_cap_i_enabled",
            PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND = "pref_rambler_swiftkey_shortcut_space_expand_enabled";
    private static final int MAX_SHORT_LEN = 128, MAX_MED_LEN = 2048, MAX_LONG_LEN = 8192;
    private static volatile long lastPendingFlushMs = -1L;

    public static final class ImportResult {
        public final boolean success;
        public final String message;
        public ImportResult(boolean success, String message) { this.success = success; this.message = message; }
    }

    @FunctionalInterface interface JsonItemParser<T> { T parse(JSONObject obj, int index); }
    @FunctionalInterface interface JsonItemEncoder<T> { JSONObject encode(T item) throws Exception; }
    private interface SlotExporter<S> { void exportTo(S snap, JSONObject obj) throws JSONException; }

    private static final class Slot<S> {
        final SlotExporter<S> exporter;
        final BiConsumer<Context, JSONObject> importer;
        Slot(SlotExporter<S> e, BiConsumer<Context, JSONObject> i) { exporter = e; importer = i; }
    }

    private static final class PrefBool {
        final String jsonKey, prefKey;
        final boolean exportDefault, importDefault;
        PrefBool(String jk, String pk, boolean ed, boolean id) { jsonKey = jk; prefKey = pk; exportDefault = ed; importDefault = id; }
    }

    private static final class ColorSlot {
        final String prefix;
        final boolean orb;
        final Function<RamblerWaveformSettings.SettingsSnapshot, String> colorReader;
        final Function<SharedPreferences, String> selReader, customReader;
        final BiConsumer<Context, String> colorWriter, customWriter;
        ColorSlot(String p, boolean o, Function<RamblerWaveformSettings.SettingsSnapshot, String> cr,
                Function<SharedPreferences, String> sr, Function<SharedPreferences, String> cur,
                BiConsumer<Context, String> cw, BiConsumer<Context, String> cuw) {
            prefix = p; orb = o; colorReader = cr; selReader = sr; customReader = cur; colorWriter = cw; customWriter = cuw;
        }
    }

    private static <S> Slot<S> bSlot(String k, boolean def, Predicate<S> r, BiConsumer<Context, Boolean> w) {
        return new Slot<>((s, o) -> o.put(k, r.test(s)), (c, o) -> { if (o.has(k)) w.accept(c, o.optBoolean(k, def)); });
    }
    private static <S> Slot<S> sSlot(String k, int maxLen, Function<S, String> r, BiConsumer<Context, String> w) {
        return new Slot<>((s, o) -> o.put(k, r.apply(s)), (c, o) -> writeIfStr(o, k, maxLen, v -> w.accept(c, v)));
    }
    private static <S> Slot<S> iSlot(String k, int def, ToIntFunction<S> r, ObjIntConsumer<Context> w) {
        return new Slot<>((s, o) -> o.put(k, r.applyAsInt(s)), (c, o) -> { if (o.has(k)) w.accept(c, o.optInt(k, def)); });
    }
    private static Slot<Context> fSlot(String k, float def, Function<Context, Float> r, BiConsumer<Context, Float> w) {
        return new Slot<>((c, o) -> o.put(k, (double) r.apply(c)), (c, o) -> { if (o.has(k)) w.accept(c, (float) o.optDouble(k, def)); });
    }
    private static Slot<HexOfflineSettings.Snapshot> hxB(String jk, String pk, boolean def, Predicate<HexOfflineSettings.Snapshot> r) {
        return bSlot(jk, def, r, (c, v) -> HexOfflineSettings.writeBoolean(c, pk, v));
    }
    private static Slot<HexOfflineSettings.Snapshot> hxS(String jk, String pk, int maxLen, Function<HexOfflineSettings.Snapshot, String> r) {
        return sSlot(jk, maxLen, r, (c, v) -> HexOfflineSettings.writeString(c, pk, v));
    }
    private static Slot<RamblerVoiceTranslateSettings.Snapshot> vtB(String jk, String pk, boolean def, Predicate<RamblerVoiceTranslateSettings.Snapshot> r) {
        return bSlot(jk, def, r, (c, v) -> RamblerVoiceTranslateSettings.writeBoolean(c, pk, v));
    }

    private static final ColorSlot[] WAVEFORM_COLOR_SLOTS = {
        new ColorSlot("listening", false, RamblerWaveformSettings.SettingsSnapshot::getListeningColorValue,
                RamblerWaveformSettings::readListeningColorSelection, RamblerWaveformSettings::readListeningCustomColor,
                RamblerWaveformSettings::writeListeningColor, RamblerWaveformSettings::writeListeningCustomColor),
        new ColorSlot("processing", false, RamblerWaveformSettings.SettingsSnapshot::getProcessingColorValue,
                RamblerWaveformSettings::readProcessingColorSelection, RamblerWaveformSettings::readProcessingCustomColor,
                RamblerWaveformSettings::writeProcessingColor, RamblerWaveformSettings::writeProcessingCustomColor),
        new ColorSlot("orbListening", true, RamblerWaveformSettings.SettingsSnapshot::getListeningColorValue,
                RamblerWaveformSettings::readOrbListeningColorSelection, RamblerWaveformSettings::readOrbListeningCustomColor,
                RamblerWaveformSettings::writeOrbListeningColor, RamblerWaveformSettings::writeOrbListeningCustomColor),
        new ColorSlot("orbProcessing", true, RamblerWaveformSettings.SettingsSnapshot::getProcessingColorValue,
                RamblerWaveformSettings::readOrbProcessingColorSelection, RamblerWaveformSettings::readOrbProcessingCustomColor,
                RamblerWaveformSettings::writeOrbProcessingColor, RamblerWaveformSettings::writeOrbProcessingCustomColor),
    };

    private static final Slot<Context>[] BEHAVIOR_FIELDS = slots(
        bSlot("useDictionaryWords", DEFAULT_USE_DICTIONARY_WORDS, RamblerEnhancementsSettings::readUseDictionaryWords, RamblerEnhancementsSettings::writeUseDictionaryWords),
        sSlot("standardVoiceDeliveryMode", MAX_SHORT_LEN, RamblerEnhancementsSettings::readStandardVoiceDeliveryMode, RamblerEnhancementsSettings::writeStandardVoiceDeliveryMode),
        bSlot("appendOnly", DEFAULT_APPEND_ONLY, RamblerEnhancementsSettings::readAppendOnly, RamblerEnhancementsSettings::writeAppendOnly),
        bSlot("cursorEditingEnabled", DEFAULT_CURSOR_EDITING_ENABLED, RamblerEnhancementsSettings::readCursorEditingEnabled, RamblerEnhancementsSettings::writeCursorEditingEnabled),
        bSlot("reselectAfterEdit", DEFAULT_RESELECT_AFTER_EDIT, RamblerEnhancementsSettings::readReselectAfterEditEnabled, RamblerEnhancementsSettings::writeReselectAfterEditEnabled),
        bSlot("smartCursorAfterEdit", DEFAULT_SMART_CURSOR_AFTER_EDIT, RamblerEnhancementsSettings::readSmartCursorAfterEditEnabled, RamblerEnhancementsSettings::writeSmartCursorAfterEditEnabled),
        bSlot("preserveTranscriptOnUndo", DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO, RamblerEnhancementsSettings::readPreserveTranscriptOnUndoEnabled, RamblerEnhancementsSettings::writePreserveTranscriptOnUndoEnabled),
        bSlot("perAppAutocorrectEnabled", DEFAULT_PER_APP_AUTOCORRECT_ENABLED, RamblerEnhancementsSettings::readPerAppAutocorrectEnabled, RamblerEnhancementsSettings::writePerAppAutocorrectEnabled),
        sSlot("perAppAutocorrectMode", MAX_SHORT_LEN, RamblerEnhancementsSettings::readPerAppAutocorrectMode, RamblerEnhancementsSettings::writePerAppAutocorrectMode),
        sSlot("perAppAutocorrectPackages", MAX_LONG_LEN, RamblerEnhancementsSettings::readPerAppAutocorrectPackages, RamblerEnhancementsSettings::writePerAppAutocorrectPackages),
        bSlot("perAppAutocorrectIntentsEnabled", DEFAULT_PER_APP_AUTOCORRECT_INTENTS_ENABLED, RamblerEnhancementsSettings::readPerAppAutocorrectIntentsEnabled, RamblerEnhancementsSettings::writePerAppAutocorrectIntentsEnabled),
        bSlot("appContextEnabled", DEFAULT_APP_CONTEXT_ENABLED, RamblerEnhancementsSettings::readAppContextEnabled, RamblerEnhancementsSettings::writeAppContextEnabled),
        bSlot("autoParallelRetry", DEFAULT_AUTO_PARALLEL_RETRY, RamblerEnhancementsSettings::readAutoParallelRetryEnabled, (c, v) -> {
            writeAutoParallelRetryEnabled(c, v);
            RamblerHiddenFlagOverrideRuntime.setEnabled(c, RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, v);
        }),
        iSlot("maxSessionSeconds", 0, RamblerEnhancementsSettings::readMaxSessionSeconds, RamblerEnhancementsSettings::writeMaxSessionSeconds),
        iSlot("ramblerAutoStopSeconds", RAMBLER_AUTO_STOP_OFF, RamblerEnhancementsSettings::readRamblerAutoStopSeconds, (c, v) -> {
            if (isValidRamblerAutoStopSeconds(v)) writeRamblerAutoStopSeconds(c, v);
        }),
        bSlot("stripTrailingPeriod", false, RamblerEnhancementsSettings::readStripTrailingPeriod, RamblerEnhancementsSettings::writeStripTrailingPeriod),
        bSlot("historyEnabled", true, RamblerEnhancementsSettings::readHistoryEnabled, RamblerEnhancementsSettings::writeHistoryEnabled),
        bSlot("statsEnabled", true, RamblerEnhancementsSettings::readStatsEnabled, RamblerEnhancementsSettings::writeStatsEnabled),
        iSlot("typingBaselineWpm", DEFAULT_TYPING_BASELINE_WPM, RamblerEnhancementsSettings::readTypingBaselineWpm, RamblerEnhancementsSettings::writeTypingBaselineWpm),
        bSlot("toolbarButtonEnabled", true, RamblerEnhancementsSettings::readToolbarButtonEnabled, RamblerEnhancementsSettings::writeToolbarButtonEnabled),
        bSlot("spacebarLongPressRamblerEnabled", true, RamblerEnhancementsSettings::readSpacebarLongPressRamblerEnabled, RamblerEnhancementsSettings::writeSpacebarLongPressRamblerEnabled),
        sSlot("spacebarLongPressMode", MAX_SHORT_LEN, RamblerEnhancementsSettings::readSpacebarLongPressMode, RamblerEnhancementsSettings::writeSpacebarLongPressMode),
        bSlot("spacebarSwipeLanguageEnabled", DEFAULT_SPACEBAR_SWIPE_LANGUAGE, RamblerEnhancementsSettings::readSpacebarSwipeLanguageEnabled, RamblerEnhancementsSettings::writeSpacebarSwipeLanguageEnabled),
        sSlot("spacebarSwipeLanguageDirection", MAX_SHORT_LEN, RamblerEnhancementsSettings::readSpacebarSwipeLanguageDirection, RamblerEnhancementsSettings::writeSpacebarSwipeLanguageDirection),
        sSlot("spacebarSwipeLanguageStyle", MAX_SHORT_LEN, RamblerEnhancementsSettings::readSpacebarSwipeLanguageStyle, RamblerEnhancementsSettings::writeSpacebarSwipeLanguageStyle),
        sSlot("bluetoothAudioMode", MAX_SHORT_LEN, RamblerEnhancementsSettings::readBluetoothAudioMode, RamblerEnhancementsSettings::writeBluetoothAudioMode),
        iSlot("bluetoothScoKeepWarmSec", DEFAULT_BLUETOOTH_SCO_KEEP_WARM_SEC, RamblerEnhancementsSettings::readBluetoothScoKeepWarmSec, RamblerEnhancementsSettings::writeBluetoothScoKeepWarmSec),
        bSlot("dictationHapticsEnabled", DEFAULT_DICTATION_HAPTICS_ENABLED, RamblerEnhancementsSettings::readDictationHapticsEnabled, RamblerEnhancementsSettings::writeDictationHapticsEnabled),
        bSlot("dictationSoundsEnabled", DEFAULT_DICTATION_SOUNDS_ENABLED, RamblerEnhancementsSettings::readDictationSoundsEnabled, RamblerEnhancementsSettings::writeDictationSoundsEnabled),
        sSlot("dictationSoundsStyle", MAX_SHORT_LEN, RamblerEnhancementsSettings::readDictationSoundsStyle, RamblerEnhancementsSettings::writeDictationSoundsStyle),
        sSlot("dictationSoundsVolume", MAX_SHORT_LEN, RamblerEnhancementsSettings::readDictationSoundsVolume, RamblerEnhancementsSettings::writeDictationSoundsVolume),
        bSlot("dictationSoundsHeadphonesOnly", DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY, RamblerEnhancementsSettings::readDictationSoundsHeadphonesOnly, RamblerEnhancementsSettings::writeDictationSoundsHeadphonesOnly),
        bSlot("strictBiasingGuard", DEFAULT_STRICT_BIASING_GUARD, RamblerEnhancementsSettings::readStrictBiasingGuardEnabled, RamblerEnhancementsSettings::writeStrictBiasingGuardEnabled),
        bSlot("dualStreamArbitration", DEFAULT_DUAL_STREAM_ARBITRATION, RamblerEnhancementsSettings::readDualStreamArbitrationEnabled, RamblerEnhancementsSettings::writeDualStreamArbitrationEnabled),
        bSlot("unlimitedUndoEnabled", DEFAULT_UNLIMITED_UNDO_ENABLED, RamblerEnhancementsSettings::readUnlimitedUndoEnabled, RamblerEnhancementsSettings::writeUnlimitedUndoEnabled),
        bSlot("proactiveUndoEnabled", DEFAULT_PROACTIVE_UNDO_ENABLED, RamblerEnhancementsSettings::readProactiveUndoEnabled, RamblerEnhancementsSettings::writeProactiveUndoEnabled),
        bSlot("frequentEmojisEnabled", DEFAULT_FREQUENT_EMOJIS_ENABLED, RamblerEnhancementsSettings::readFrequentEmojisEnabled, RamblerEnhancementsSettings::writeFrequentEmojisEnabled),
        bSlot("emojiKitchenBrowseEnabled", DEFAULT_EMOJI_KITCHEN_BROWSE_ENABLED, RamblerEnhancementsSettings::readEmojiKitchenBrowseEnabled, RamblerEnhancementsSettings::writeEmojiKitchenBrowseEnabled),
        bSlot("unlimitedTranslateEnabled", DEFAULT_UNLIMITED_TRANSLATE_ENABLED, RamblerEnhancementsSettings::readUnlimitedTranslateEnabled, RamblerEnhancementsSettings::writeUnlimitedTranslateEnabled),
        bSlot("spellCheckerChipsEnabled", DEFAULT_SPELL_CHECKER_CHIPS_ENABLED, RamblerEnhancementsSettings::readSpellCheckerChipsEnabled, RamblerEnhancementsSettings::writeSpellCheckerChipsEnabled),
        bSlot("googleSansFlexEnabled", DEFAULT_GOOGLE_SANS_FLEX_ENABLED, RamblerEnhancementsSettings::readGoogleSansFlexEnabled, RamblerEnhancementsSettings::writeGoogleSansFlexEnabled),
        bSlot("autoLearnFixesEnabled", DEFAULT_AUTO_LEARN_FIXES, RamblerEnhancementsSettings::readAutoLearnFixesEnabled, RamblerEnhancementsSettings::writeAutoLearnFixesEnabled),
        bSlot("autoLearnToastEnabled", DEFAULT_AUTO_LEARN_TOAST, RamblerEnhancementsSettings::readAutoLearnToastEnabled, RamblerEnhancementsSettings::writeAutoLearnToastEnabled),
        bSlot("autoCheckUpdates", DEFAULT_AUTO_CHECK_UPDATES, RamblerEnhancementsSettings::readAutoCheckUpdates, RamblerEnhancementsSettings::writeAutoCheckUpdates),
        bSlot("nativeVoiceToolbarEnabled", DEFAULT_NATIVE_VOICE_TOOLBAR, RamblerEnhancementsSettings::readNativeVoiceToolbarEnabled, RamblerEnhancementsSettings::writeNativeVoiceToolbarEnabled),
        bSlot("autoCollapseOnMic", DEFAULT_AUTO_COLLAPSE_ON_MIC, RamblerEnhancementsSettings::readAutoCollapseOnMic, RamblerEnhancementsSettings::writeAutoCollapseOnMic),
        bSlot("directToVoiceToolbar", DEFAULT_DIRECT_TO_VOICE_TOOLBAR, RamblerEnhancementsSettings::readDirectToVoiceToolbar, RamblerEnhancementsSettings::writeDirectToVoiceToolbar),
        bSlot("floatingVoiceToolbarEnabled", DEFAULT_FLOATING_VOICE_TOOLBAR_ENABLED, RamblerEnhancementsSettings::readFloatingVoiceToolbarEnabled, (c, v) -> {
            writeFloatingVoiceToolbarEnabled(c, v);
            RamblerToolbarAccessPoint.refreshRegisteredControllers(c);
        }),
        sSlot("floatingToolbarOrientation", MAX_SHORT_LEN, RamblerEnhancementsSettings::readFloatingToolbarOrientation, RamblerEnhancementsSettings::writeFloatingToolbarOrientation),
        bSlot("floatingToolbarShrunk", DEFAULT_FLOATING_TOOLBAR_SHRUNK, RamblerEnhancementsSettings::readFloatingToolbarShrunk, RamblerEnhancementsSettings::writeFloatingToolbarShrunk),
        bSlot("floatingToolbarAutoStart", DEFAULT_FLOATING_TOOLBAR_AUTO_START, RamblerEnhancementsSettings::readFloatingToolbarAutoStart, RamblerEnhancementsSettings::writeFloatingToolbarAutoStart),
        sSlot("orbBackspaceChipMode", MAX_SHORT_LEN, RamblerEnhancementsSettings::readOrbBackspaceChipMode, RamblerEnhancementsSettings::writeOrbBackspaceChipMode),
        bSlot("orbSendChipEnabled", DEFAULT_ORB_SEND_CHIP_ENABLED, RamblerEnhancementsSettings::readOrbSendChipEnabled, RamblerEnhancementsSettings::writeOrbSendChipEnabled),
        bSlot("orbIdleDimEnabled", DEFAULT_ORB_IDLE_DIM_ENABLED, RamblerEnhancementsSettings::readOrbIdleDimEnabled, RamblerEnhancementsSettings::writeOrbIdleDimEnabled),
        fSlot("orbIdleDimAlpha", DEFAULT_ORB_IDLE_DIM_ALPHA, RamblerEnhancementsSettings::readOrbIdleDimAlpha, RamblerEnhancementsSettings::writeOrbIdleDimAlpha),
        bSlot("orbEdgeSnapEnabled", DEFAULT_ORB_EDGE_SNAP_ENABLED, RamblerEnhancementsSettings::readOrbEdgeSnapEnabled, RamblerEnhancementsSettings::writeOrbEdgeSnapEnabled),
        bSlot("orbSideDockEnabled", DEFAULT_ORB_SIDE_DOCK_ENABLED, RamblerEnhancementsSettings::readOrbSideDockEnabled, RamblerEnhancementsSettings::writeOrbSideDockEnabled),
        sSlot("floatingToolbarButtonOrder", 512, RamblerEnhancementsSettings::readFloatingToolbarButtonOrder, RamblerEnhancementsSettings::writeFloatingToolbarButtonOrder),
        sSlot("orbSettingsTarget", MAX_SHORT_LEN, RamblerEnhancementsSettings::readOrbSettingsTarget, RamblerEnhancementsSettings::writeOrbSettingsTarget),
        bSlot("radialWheelQuickActionsEnabled", DEFAULT_RADIAL_WHEEL_QUICK_ACTIONS, RamblerEnhancementsSettings::readRadialWheelQuickActionsEnabled, RamblerEnhancementsSettings::writeRadialWheelQuickActionsEnabled)
    );

    private static final Slot<Context>[] VOICE_ACTION_FIELDS = slots(
        bSlot("voiceSendEnabled", false, RamblerEnhancementsSettings::readVoiceSendEnabled, RamblerEnhancementsSettings::writeVoiceSendEnabled),
        sSlot("voiceSendTriggers", MAX_MED_LEN, RamblerEnhancementsSettings::readVoiceSendTriggers, RamblerEnhancementsSettings::writeVoiceSendTriggers),
        bSlot("voiceSearchEnabled", false, RamblerEnhancementsSettings::readVoiceSearchEnabled, RamblerEnhancementsSettings::writeVoiceSearchEnabled),
        sSlot("voiceSearchTriggers", MAX_MED_LEN, RamblerEnhancementsSettings::readVoiceSearchTriggers, RamblerEnhancementsSettings::writeVoiceSearchTriggers),
        bSlot("searchStripTrailingPeriod", DEFAULT_SEARCH_STRIP_TRAILING_PERIOD, RamblerEnhancementsSettings::readSearchStripTrailingPeriod, RamblerEnhancementsSettings::writeSearchStripTrailingPeriod),
        bSlot("autoSearchOnCommitEnabled", DEFAULT_AUTO_SEARCH_ON_COMMIT, RamblerEnhancementsSettings::readAutoSearchOnCommitEnabled, RamblerEnhancementsSettings::writeAutoSearchOnCommitEnabled),
        bSlot("spokenEditCommandsEnabled", DEFAULT_SPOKEN_EDIT_COMMANDS_ENABLED, RamblerEnhancementsSettings::readSpokenEditCommandsEnabled, RamblerEnhancementsSettings::writeSpokenEditCommandsEnabled),
        bSlot("spokenEditBanglaAliases", DEFAULT_SPOKEN_EDIT_BANGLA_ALIASES, RamblerEnhancementsSettings::readSpokenEditBanglaAliases, RamblerEnhancementsSettings::writeSpokenEditBanglaAliases),
        bSlot("voiceControlCommandsEnabled", DEFAULT_VOICE_CONTROL_COMMANDS, RamblerEnhancementsSettings::readVoiceControlCommandsEnabled, RamblerEnhancementsSettings::writeVoiceControlCommandsEnabled)
    );

    private static final Slot<Context>[] BANGLA_SCRIPT_FIELDS = slots(
        bSlot("scriptFixEnabled", true, GboardRamblerScriptFixSettings::isEnabled, GboardRamblerScriptFixSettings::setEnabled),
        bSlot("banglaDigitsEnabled", true, GboardRamblerScriptFixSettings::isBanglaDigitsEnabled, GboardRamblerScriptFixSettings::setBanglaDigitsEnabled),
        bSlot("enBnLayoutPair", false, GboardRamblerLayoutPair::isToggleOn, GboardRamblerLayoutPair::setToggleOn),
        bSlot("pureBanglaOnMixed", false, GboardRamblerScriptFixSettings::isPureOnMixed, GboardRamblerScriptFixSettings::setPureOnMixed),
        bSlot("autoPunctuationEnabled", DEFAULT_AUTO_PUNCTUATION_ENABLED, RamblerEnhancementsSettings::readAutoPunctuationEnabled, RamblerEnhancementsSettings::writeAutoPunctuationEnabled),
        sSlot("autoPunctuationMode", MAX_SHORT_LEN, RamblerEnhancementsSettings::readAutoPunctuationMode, RamblerEnhancementsSettings::writeAutoPunctuationMode),
        bSlot("banglaItnEnabled", DEFAULT_BANGLA_ITN_ENABLED, RamblerEnhancementsSettings::readBanglaItnEnabled, RamblerEnhancementsSettings::writeBanglaItnEnabled)
    );

    private static final Slot<HexOfflineSettings.Snapshot>[] HEX_OFFLINE_FIELDS = slots(
        sSlot("style", MAX_SHORT_LEN, s -> s.style, HexOfflineSettings::writeStyle),
        sSlot("language", MAX_SHORT_LEN, s -> s.language, HexOfflineSettings::writeLanguage),
        sSlot("engine", MAX_SHORT_LEN, s -> s.engine, HexOfflineSettings::writeEngine),
        hxB("removeFillers", HexOfflineSettings.PREF_KEY_REMOVE_FILLERS, true, s -> s.removeFillers),
        hxS("hedgeMode", HexOfflineSettings.PREF_KEY_HEDGE_MODE, MAX_SHORT_LEN, s -> s.hedgeMode),
        hxB("smartLists", HexOfflineSettings.PREF_KEY_SMART_LISTS, true, s -> s.smartLists),
        hxB("spokenNumbers", HexOfflineSettings.PREF_KEY_SPOKEN_NUMBERS, true, s -> s.spokenNumbers),
        hxB("punctuationCommands", HexOfflineSettings.PREF_KEY_PUNCTUATION_COMMANDS, true, s -> s.punctuationCommands),
        hxB("voiceEditCommands", HexOfflineSettings.PREF_KEY_VOICE_EDIT_COMMANDS, true, s -> s.voiceEditCommands),
        hxB("sentenceEnds", HexOfflineSettings.PREF_KEY_SENTENCE_ENDS, true, s -> s.sentenceEnds),
        hxS("letterCase", HexOfflineSettings.PREF_KEY_LETTER_CASE, MAX_SHORT_LEN, s -> s.letterCase),
        hxB("frenchSpacing", HexOfflineSettings.PREF_KEY_FRENCH_SPACING, false, s -> s.frenchSpacing),
        hxS("signature", HexOfflineSettings.PREF_KEY_SIGNATURE, 256, s -> s.signature),
        hxB("vadStreaming", HexOfflineSettings.PREF_KEY_VAD_STREAMING, false, s -> s.vadStreaming),
        iSlot("vadPauseMs", HexOfflineSettings.DEFAULT_VAD_PAUSE_MS, s -> s.vadPauseMs, (c, v) -> HexOfflineSettings.writeInt(c, HexOfflineSettings.PREF_KEY_VAD_PAUSE_MS, v)),
        iSlot("silenceAutoStopMs", HexOfflineSettings.DEFAULT_SILENCE_AUTO_STOP_MS, s -> s.silenceAutoStopMs, (c, v) -> HexOfflineSettings.writeInt(c, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, v)),
        hxB("voiceOnlyBar", HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, true, s -> s.voiceOnlyBar),
        hxB("soundsEnabled", HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, true, s -> s.soundsEnabled),
        hxB("learnFromFixes", HexOfflineSettings.PREF_KEY_LEARN_FROM_FIXES, true, s -> s.learnFromFixes)
    );

    private static final Slot<RamblerVoiceTranslateSettings.Snapshot>[] VOICE_TRANSLATE_FIELDS = slots(
        bSlot("enabled", false, s -> s.enabled, RamblerVoiceTranslateSettings::writeEnabled),
        sSlot("sourceLang", MAX_SHORT_LEN, s -> s.sourceLang, RamblerVoiceTranslateSettings::writeSourceLang),
        sSlot("targetLang", MAX_SHORT_LEN, s -> s.targetLang, RamblerVoiceTranslateSettings::writeTargetLang),
        bSlot("nextDictationOnly", false, s -> s.nextDictationOnly, RamblerVoiceTranslateSettings::writeNextDictationOnly),
        sSlot("engine", MAX_SHORT_LEN, s -> s.engine, RamblerVoiceTranslateSettings::writeEngine),
        vtB("applyStyleAfterTranslate", RamblerVoiceTranslateSettings.PREF_KEY_KEEP_STYLE, true, s -> s.applyStyleAfterTranslate),
        vtB("showUndoOriginalChip", RamblerVoiceTranslateSettings.PREF_KEY_UNDO_CHIP, true, s -> s.showUndoOriginalChip),
        vtB("showButtonUnderStrip", RamblerVoiceTranslateSettings.PREF_KEY_UNDER_STRIP_BUTTON, true, s -> s.showButtonUnderStrip),
        vtB("alwaysShowUnderStrip", RamblerVoiceTranslateSettings.PREF_KEY_ALWAYS_SHOW_UNDER_STRIP, false, s -> s.alwaysShowUnderStrip),
        vtB("bidirectional", RamblerVoiceTranslateSettings.PREF_KEY_BIDIRECTIONAL, false, s -> s.bidirectional)
    );

    private static final Slot<RamblerBanglaAiSettings.Snapshot>[] BANGLA_AI_FIELDS = slots(
        bSlot("rewriteEnabled", false, s -> s.rewriteEnabled, RamblerBanglaAiSettings::writeRewriteEnabled),
        bSlot("smartRepliesEnabled", false, s -> s.smartRepliesEnabled, RamblerBanglaAiSettings::writeSmartRepliesEnabled),
        bSlot("contextSuggestionsEnabled", false, s -> s.contextSuggestionsEnabled, RamblerBanglaAiSettings::writeContextSuggestionsEnabled),
        bSlot("styleLearningEnabled", false, s -> s.styleLearningEnabled, RamblerBanglaAiSettings::writeStyleLearningEnabled),
        bSlot("showToolbarButton", true, s -> s.showToolbarButton, RamblerBanglaAiSettings::writeShowToolbarButton),
        bSlot("clipboardReplyContextEnabled", false, s -> s.clipboardReplyContextEnabled, RamblerBanglaAiSettings::writeClipboardReplyContextEnabled),
        bSlot("prioritizeContextChips", false, s -> s.prioritizeContextChips, RamblerBanglaAiSettings::writePrioritizeContextChips),
        sSlot("preferredRewriteMode", MAX_SHORT_LEN, s -> s.preferredRewriteMode, RamblerBanglaAiSettings::writePreferredRewriteMode)
    );

    private static final PrefBool[] SWIFTKEY_PREFS = {
        new PrefBool("swiftKeyEnabled", RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, RamblerSwiftKeyShortcutsStore.DEFAULT_SWIFTKEY_ENABLED, false),
        new PrefBool("shortcutsEnabled", RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, RamblerSwiftKeyShortcutsStore.DEFAULT_SHORTCUTS_ENABLED, false),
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

    @SafeVarargs private static <S> Slot<S>[] slots(Slot<S>... items) { return items; }
    private RamblerBackupManager() {}

    public static String exportJson(Context context) {
        SharedPreferences cePrefs = context == null ? null : preferencesCredentialOnlyOrNull(context);
        if (cePrefs == null) return "{}";
        try {
            JSONObject root = new JSONObject().put("schemaVersion", SCHEMA_VERSION)
                    .put("app", "rambler-enhancements").put("exportedAtMs", System.currentTimeMillis());
            root.put("waveform", exportWaveform(context));
            root.put("behavior", exportSlots(context, BEHAVIOR_FIELDS)
                    .put("rowSwipeUndoEnabled", readRowSwipeUndoEnabled(context))
                    .put("rowSwipeUndoMode", readRowSwipeUndoMode(context))
                    .put("rowSwipeUndoRows", readRowSwipeUndoRows(context)));
            root.put("voiceActions", exportSlots(context, VOICE_ACTION_FIELDS).put("autoSearchApps", toJsonArray(readAutoSearchApps(context))));
            root.put("customInstructions", new JSONObject()
                    .put("defaultInstruction", RamblerMuseStatsBridge.readCustomInstruction(context))
                    .put("rules", new JSONArray(RamblerCustomInstructionRules.serializeRulesJson(RamblerCustomInstructionRules.readRules(context))))
                    .put("localeRules", new JSONArray(RamblerCustomInstructionRules.serializeLocaleRulesJson(RamblerCustomInstructionRules.readLocaleRules(context))))
                    .put("disabledApps", toJsonArray(RamblerCustomInstructionRules.readDisabledApps(context))));
            root.put("snippets", new JSONArray(RamblerTextPipeline.serializeSnippetsJson(RamblerTextPipeline.readSnippets(context))));
            root.put("replaceRules", new JSONArray(RamblerTextPipeline.serializeReplaceRulesJson(RamblerTextPipeline.readReplaceRules(context))));
            List<String> dictWords = RamblerMuseStatsBridge.readWords(context);
            if (dictWords != null) root.put("voiceDictionaryWords", toJsonArray(dictWords));
            root.put("banglaScript", exportSlots(context, BANGLA_SCRIPT_FIELDS));
            root.put("learnedFixes", new JSONObject()
                    .put("records", new JSONArray(RamblerLearnedFixes.serializeRecordsJson(RamblerLearnedFixes.readRecords(context))))
                    .put("disabledIds", toJsonArray(RamblerLearnedFixes.readDisabledIds(context))));
            root.put("atMentions", exportAtMentions(context));
            root.put("swiftKeyShortcuts", exportSwiftKey(context, cePrefs));
            root.put("keyboardPrefs", exportPrefBools(cePrefs, KEYBOARD_PREFS)
                    .put("atMentionsEnabled", RamblerAtMentionStore.isEnabled(context))
                    .put("quickPasteDirectChip", RamblerHiddenFlagOverrideRuntime.isEnabled(context, FLAG_QUICK_PASTE_DIRECT_CHIP, true))
                    .put("nativeEmailCompletion", RamblerHiddenFlagOverrideRuntime.isEnabled(context, FLAG_NATIVE_EMAIL_COMPLETION, false)));
            JSONObject hf = new JSONObject();
            for (RamblerHiddenFlagOverrideRuntime.Entry e : RamblerHiddenFlagOverrideRuntime.entries()) {
                boolean val = RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG.equals(e.flagName) ? readAutoParallelRetryEnabled(context)
                        : (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(e.flagName) ? readPreserveTranscriptOnUndoEnabled(context)
                                : RamblerHiddenFlagOverrideRuntime.isEnabled(context, e.flagName, e.defaultEnabled));
                hf.put(e.flagName, val);
            }
            return root.put("hiddenFlags", hf).put("hexOffline", exportHexOffline(context))
                    .put("voiceTranslate", exportSlots(RamblerVoiceTranslateSettings.snapshot(context), VOICE_TRANSLATE_FIELDS))
                    .put("banglaAi", exportSlots(RamblerBanglaAiSettings.snapshot(context), BANGLA_AI_FIELDS)).toString(2) + "\n";
        } catch (Throwable err) {
            warn("Failed to serialize backup JSON", err);
            return "{}";
        }
    }

    private static JSONObject exportWaveform(Context context) throws JSONException {
        SharedPreferences wPrefs = RamblerWaveformSettings.preferencesOrNull(context);
        RamblerWaveformSettings.SettingsSnapshot wf = RamblerWaveformSettings.snapshot(context), orbWf = RamblerWaveformSettings.orbCustomSnapshot(context);
        JSONObject out = new JSONObject().put("listeningStyle", wf.getListeningStyle()).put("processingStyle", wf.getProcessingStyle())
                .put("glowLook", wf.getGlowLook()).put("dotSpacingDp", (double) wf.getDotSpacingDp())
                .put("glowIntensity", (double) wf.getGlowIntensity()).put("voiceResponse", (double) wf.getVoiceResponse())
                .put("fullBarGlow", wf.isFullBarGlowEnabled())
                .put("orbBorderFollowsWaveform", RamblerWaveformSettings.readOrbBorderFollowsWaveform(context))
                .put("orbListeningStyle", orbWf.getListeningStyle()).put("orbProcessingStyle", orbWf.getProcessingStyle());
        for (ColorSlot s : WAVEFORM_COLOR_SLOTS) {
            out.put(s.prefix + "Color", s.colorReader.apply(s.orb ? orbWf : wf)).put(s.prefix + "ColorSelection", s.selReader.apply(wPrefs));
            String custom = s.customReader.apply(wPrefs);
            if (custom != null) out.put(s.prefix + "CustomColor", custom);
        }
        return out;
    }

    private static void importWaveform(Context context, JSONObject wf) {
        writeIfStr(wf, "listeningStyle", MAX_SHORT_LEN, v -> RamblerWaveformSettings.writeListeningStyle(context, v));
        writeIfStr(wf, "processingStyle", MAX_SHORT_LEN, v -> RamblerWaveformSettings.writeProcessingStyle(context, v));
        writeIfStr(wf, "orbListeningStyle", MAX_SHORT_LEN, v -> RamblerWaveformSettings.writeOrbListeningStyle(context, v));
        writeIfStr(wf, "orbProcessingStyle", MAX_SHORT_LEN, v -> RamblerWaveformSettings.writeOrbProcessingStyle(context, v));
        for (ColorSlot s : WAVEFORM_COLOR_SLOTS) {
            writeIfStr(wf, s.prefix + "CustomColor", MAX_SHORT_LEN, v -> s.customWriter.accept(context, v));
            String color = safeOptString(wf, s.prefix + "Color", null, MAX_SHORT_LEN);
            if (color != null) {
                if (RamblerWaveformSettings.COLOR_SELECTION_CUSTOM.equals(safeOptString(wf, s.prefix + "ColorSelection", "", MAX_SHORT_LEN))) s.customWriter.accept(context, color);
                else s.colorWriter.accept(context, color);
            }
        }
        RamblerWaveformSettings.writeTuning(context, safeOptString(wf, "glowLook", RamblerWaveformSettings.DEFAULT_GLOW_LOOK, MAX_SHORT_LEN),
                (float) wf.optDouble("dotSpacingDp", RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP),
                (float) wf.optDouble("glowIntensity", RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY),
                (float) wf.optDouble("voiceResponse", RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE));
        if (wf.has("fullBarGlow")) RamblerWaveformSettings.writeFullBarGlowEnabled(context, wf.optBoolean("fullBarGlow", RamblerWaveformSettings.DEFAULT_FULL_BAR_GLOW));
        if (wf.has("orbBorderFollowsWaveform")) RamblerWaveformSettings.writeOrbBorderFollowsWaveform(context, wf.optBoolean("orbBorderFollowsWaveform", RamblerWaveformSettings.DEFAULT_ORB_FOLLOWS_WAVEFORM));
    }

    private static void writeIfStr(JSONObject obj, String key, int maxLen, Consumer<String> writer) {
        String val = safeOptString(obj, key, null, maxLen);
        if (val != null) writer.accept(val);
    }

    private static JSONObject exportAtMentions(Context context) throws JSONException {
        JSONArray arr = new JSONArray();
        for (RamblerAtMentionStore.Entry e : RamblerAtMentionStore.readEntries(context)) {
            if (e == null || e.token == null) continue;
            JSONObject item = new JSONObject().put("token", e.token).put("count", e.count).put("lastUsedMs", e.lastUsedMs).put("pinned", e.pinned);
            if (e.expansion != null && !e.expansion.isEmpty()) item.put("expansion", e.expansion);
            if (e.kind != null) item.put("kind", e.kind.name());
            arr.put(item);
        }
        return new JSONObject().put("enabled", RamblerAtMentionStore.isEnabled(context))
                .put("hashtagsEnabled", RamblerAtMentionStore.isHashtagsEnabled(context))
                .put("macrosEnabled", RamblerAtMentionStore.isMacrosEnabled(context)).put("entries", arr);
    }

    private static JSONObject exportSwiftKey(Context context, SharedPreferences cePrefs) throws JSONException {
        JSONArray arr = new JSONArray();
        for (RamblerSwiftKeyShortcutsStore.Shortcut s : RamblerSwiftKeyShortcutsStore.readShortcuts(context)) {
            if (s != null && s.trigger != null && s.expansion != null) {
                arr.put(new JSONObject().put("trigger", s.trigger).put("expansion", s.expansion).put("pinned", s.pinned));
            }
        }
        return exportPrefBools(cePrefs, SWIFTKEY_PREFS).put("shortcuts", arr);
    }

    private static <S> JSONObject exportSlots(S src, Slot<S>[] slots) throws JSONException {
        JSONObject out = new JSONObject();
        for (Slot<S> s : slots) s.exporter.exportTo(src, out);
        return out;
    }

    private static <S> void importSlots(Context context, JSONObject obj, Slot<S>[] slots) {
        for (Slot<S> s : slots) s.importer.accept(context, obj);
    }

    private static JSONObject exportPrefBools(SharedPreferences prefs, PrefBool[] defs) throws JSONException {
        JSONObject out = new JSONObject();
        for (PrefBool d : defs) out.put(d.jsonKey, prefs.getBoolean(d.prefKey, d.exportDefault));
        return out;
    }

    private static boolean importPrefBools(SharedPreferences prefs, JSONObject obj, PrefBool[] defs) {
        SharedPreferences.Editor ed = prefs.edit();
        for (PrefBool d : defs) if (obj.has(d.jsonKey)) ed.putBoolean(d.prefKey, obj.optBoolean(d.jsonKey, d.importDefault));
        return ed.commit();
    }

    static <T> List<T> parseJsonArray(String raw, String errMsg, JsonItemParser<T> parser) {
        if (isBlank(raw)) return Collections.emptyList();
        try {
            JSONArray array = new JSONArray(raw);
            List<T> out = new ArrayList<>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                T item = obj == null ? null : parser.parse(obj, i);
                if (item != null) out.add(item);
            }
            return out;
        } catch (Throwable err) {
            warn(errMsg, err);
            return Collections.emptyList();
        }
    }

    static <T> String serializeJsonArray(Collection<T> items, JsonItemEncoder<T> encoder) {
        JSONArray array = new JSONArray();
        if (items != null) {
            for (T item : items) {
                if (item == null) continue;
                try { JSONObject obj = encoder.encode(item); if (obj != null) array.put(obj); } catch (Throwable ignored) {}
            }
        }
        return array.toString();
    }

    static JSONArray toJsonArray(Iterable<String> items) {
        JSONArray arr = new JSONArray();
        for (String s : items) arr.put(s);
        return arr;
    }

    static <C extends Collection<String>> C readBoundedStrings(JSONArray arr, int cap, int maxLen, C out) {
        for (int i = 0; i < arr.length() && out.size() < cap; i++) {
            String s = sanitizeStr(arr.isNull(i) ? null : arr.opt(i), "", maxLen).trim();
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    private static <T> boolean importCappedList(Context ctx, JSONArray arr, int cap, Function<String, List<T>> parser, BiPredicate<Context, List<T>> writer) {
        if (arr == null) return true;
        List<T> parsed = parser.apply(sliceJsonArray(arr, cap).toString());
        if (parsed.size() > cap) parsed = new ArrayList<>(parsed.subList(0, cap));
        return writer.test(ctx, parsed);
    }

    private static String sanitizeStr(Object raw, String fallback, int maxLen) {
        if (!(raw instanceof String val)) return fallback;
        return (maxLen > 0 && val.length() > maxLen) ? val.substring(0, maxLen) : val;
    }

    static String safeOptString(JSONObject obj, String key, String fallback, int maxLen) {
        return (obj == null || key == null || !obj.has(key) || obj.isNull(key))
                ? fallback : sanitizeStr(obj.opt(key), fallback, maxLen);
    }

    static JSONArray sliceJsonArray(JSONArray arr, int maxItems) {
        if (arr == null || maxItems < 0 || arr.length() <= maxItems) return arr;
        JSONArray sliced = new JSONArray();
        for (int i = 0; i < maxItems; i++) sliced.put(arr.opt(i));
        return sliced;
    }

    public static ImportResult importJson(Context context, String rawJson) { return importJsonInternal(context, rawJson, true); }

    private static ImportResult importJsonInternal(Context context, String rawJson, boolean allowRollback) {
        if (context == null || rawJson == null || rawJson.isEmpty()) return new ImportResult(false, "Backup file is empty.");
        if (rawJson.length() > MAX_BACKUP_JSON_BYTES || (rawJson.length() > MAX_BACKUP_JSON_BYTES / 4
                && rawJson.getBytes(StandardCharsets.UTF_8).length > MAX_BACKUP_JSON_BYTES)) {
            return new ImportResult(false, "Backup file is too large (maximum supported size is 5 MB).");
        }
        if (rawJson.trim().isEmpty()) return new ImportResult(false, "Backup file is empty.");
        SharedPreferences cePrefs = preferencesCredentialOnlyOrNull(context);
        if (cePrefs == null) return new ImportResult(false, "Unlock your device before restoring a backup (credential storage is locked).");
        String preRestoreSnapshot = null, prePendingWords = null;
        boolean mutated = false;
        try {
            JSONObject root = new JSONObject(rawJson);
            int version = root.optInt("schemaVersion", 0);
            if (version <= 0 || version > SCHEMA_VERSION) return new ImportResult(false, "Unrecognized backup format (schemaVersion=" + version + ").");
            if (root.has("app") && !"rambler-enhancements".equals(safeOptString(root, "app", "", MAX_SHORT_LEN))) {
                return new ImportResult(false, "Unrecognized backup application identifier.");
            }
            JSONObject wf = root.optJSONObject("waveform"), behavior = root.optJSONObject("behavior"),
                    voiceActions = root.optJSONObject("voiceActions"), customInstr = root.optJSONObject("customInstructions"),
                    banglaObj = root.optJSONObject("banglaScript"), learnedObj = root.optJSONObject("learnedFixes"),
                    mentionsObj = root.optJSONObject("atMentions"), swiftKeyObj = root.optJSONObject("swiftKeyShortcuts"),
                    kbObj = root.optJSONObject("keyboardPrefs"), hiddenFlagsObj = root.optJSONObject("hiddenFlags"),
                    hexOfflineObj = root.optJSONObject("hexOffline"), voiceTranslateObj = root.optJSONObject("voiceTranslate"),
                    banglaAiObj = root.optJSONObject("banglaAi");
            JSONArray snippetsArr = root.optJSONArray("snippets"), replaceArr = root.optJSONArray("replaceRules"),
                    wordsArr = root.optJSONArray("voiceDictionaryWords");
            if (wf == null && behavior == null && voiceActions == null && customInstr == null && snippetsArr == null
                    && replaceArr == null && wordsArr == null && banglaObj == null && learnedObj == null
                    && mentionsObj == null && swiftKeyObj == null && kbObj == null && hiddenFlagsObj == null
                    && hexOfflineObj == null && voiceTranslateObj == null && banglaAiObj == null) {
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
                importSlots(context, behavior, BEHAVIOR_FIELDS);
                restoredVoiceToolbarFlags = behavior.has("nativeVoiceToolbarEnabled")
                        || behavior.has("autoCollapseOnMic") || behavior.has("directToVoiceToolbar");
                boolean rowOk = (!behavior.has("rowSwipeUndoEnabled") || writeRowSwipeUndoEnabled(context, behavior.optBoolean("rowSwipeUndoEnabled", DEFAULT_ROW_SWIPE_UNDO_ENABLED)))
                        & (!behavior.has("rowSwipeUndoMode") || behavior.isNull("rowSwipeUndoMode") || writeRowSwipeUndoMode(context, safeOptString(behavior, "rowSwipeUndoMode", DEFAULT_ROW_SWIPE_UNDO_MODE, MAX_SHORT_LEN)))
                        & (!behavior.has("rowSwipeUndoRows") || behavior.isNull("rowSwipeUndoRows") || writeRowSwipeUndoRows(context, safeOptString(behavior, "rowSwipeUndoRows", DEFAULT_ROW_SWIPE_UNDO_ROWS, 256)));
                if (!rowOk) failedSections.add("row swipe undo");
                restoredSections++;
            }
            if (voiceActions != null) {
                importSlots(context, voiceActions, VOICE_ACTION_FIELDS);
                JSONArray apps = voiceActions.optJSONArray("autoSearchApps");
                if (apps != null) writeAutoSearchApps(context, readBoundedStrings(apps, MAX_IMPORT_DICT, 256, new ArrayList<>(Math.min(apps.length(), MAX_IMPORT_DICT))));
                restoredSections++;
            }
            if (customInstr != null) {
                writeIfStr(customInstr, "defaultInstruction", MAX_LONG_LEN, v -> RamblerMuseStatsBridge.writeCustomInstruction(context, v));
                if (!importCappedList(context, customInstr.optJSONArray("rules"), MAX_IMPORT_RULES, RamblerCustomInstructionRules::parseRulesJson, RamblerCustomInstructionRules::writeRules)) failedSections.add("app rules");
                if (!importCappedList(context, customInstr.optJSONArray("localeRules"), MAX_IMPORT_RULES, RamblerCustomInstructionRules::parseLocaleRulesJson, RamblerCustomInstructionRules::writeLocaleRules)) failedSections.add("language rules");
                JSONArray dis = customInstr.optJSONArray("disabledApps");
                if (dis != null) RamblerCustomInstructionRules.writeDisabledApps(context, readBoundedStrings(dis, MAX_IMPORT_DICT, 256, new ArrayList<>(Math.min(dis.length(), MAX_IMPORT_DICT))));
                restoredSections++;
            }
            if (snippetsArr != null) {
                if (!importCappedList(context, snippetsArr, MAX_IMPORT_SNIPPETS, RamblerTextPipeline::parseSnippetsJson, RamblerTextPipeline::writeSnippets)) failedSections.add("voice snippets");
                restoredSections++;
            }
            if (replaceArr != null) {
                if (!importCappedList(context, replaceArr, MAX_IMPORT_RULES, RamblerTextPipeline::parseReplaceRulesJson, RamblerTextPipeline::writeReplaceRules)) failedSections.add("find & replace rules");
                restoredSections++;
            }
            if (banglaObj != null) { importSlots(context, banglaObj, BANGLA_SCRIPT_FIELDS); restoredSections++; }
            if (learnedObj != null) {
                boolean ok = importCappedList(context, learnedObj.optJSONArray("records"), MAX_IMPORT_FIXES, RamblerLearnedFixes::parseRecordsJson, RamblerLearnedFixes::writeRecords);
                JSONArray dis = learnedObj.optJSONArray("disabledIds");
                if (dis != null) ok &= RamblerLearnedFixes.writeDisabledIds(context, readBoundedStrings(dis, MAX_IMPORT_FIXES, 256, new LinkedHashSet<>()));
                if (!ok) failedSections.add("learned fixes");
                restoredSections++;
            }
            if (mentionsObj != null) { importAtMentions(context, mentionsObj, failedSections); restoredSections++; }
            if (swiftKeyObj != null) { importSwiftKey(context, cePrefs, swiftKeyObj, failedSections); restoredSections++; }
            if (kbObj != null) {
                if (!importPrefBools(cePrefs, kbObj, KEYBOARD_PREFS)) failedSections.add("keyboard preferences");
                if (kbObj.has("atMentionsEnabled") && mentionsObj == null) RamblerAtMentionStore.setEnabled(context, kbObj.optBoolean("atMentionsEnabled", true));
                if (kbObj.has("quickPasteDirectChip") && (hiddenFlagsObj == null || !hiddenFlagsObj.has(FLAG_QUICK_PASTE_DIRECT_CHIP))) {
                    RamblerHiddenFlagOverrideRuntime.setEnabled(context, FLAG_QUICK_PASTE_DIRECT_CHIP, kbObj.optBoolean("quickPasteDirectChip", true));
                }
                if (kbObj.has("nativeEmailCompletion") && (hiddenFlagsObj == null || !hiddenFlagsObj.has(FLAG_NATIVE_EMAIL_COMPLETION))) {
                    RamblerHiddenFlagOverrideRuntime.setEnabled(context, FLAG_NATIVE_EMAIL_COMPLETION, kbObj.optBoolean("nativeEmailCompletion", false));
                }
                restoredSections++;
            }
            if (hiddenFlagsObj != null) { importHiddenFlags(context, hiddenFlagsObj, behavior); restoredSections++; }
            if (hexOfflineObj != null) { importHexOffline(context, hexOfflineObj); restoredSections++; }
            if (voiceTranslateObj != null) { importSlots(context, voiceTranslateObj, VOICE_TRANSLATE_FIELDS); restoredSections++; }
            if (banglaAiObj != null) { importSlots(context, banglaAiObj, BANGLA_AI_FIELDS); restoredSections++; }

            if (restoredVoiceToolbarFlags) RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(context);
            RamblerFlagRuntime.refreshLiveFlags();
            PREFS_BUCKET.invalidateKey(null);
            if (!failedSections.isEmpty()) {
                if (allowRollback && preRestoreSnapshot != null && preRestoreSnapshot.length() > 2) rollbackSnapshot(context, cePrefs, preRestoreSnapshot, prePendingWords);
                return new ImportResult(false, "Could not save " + String.join(", ", failedSections) + " (credential storage locked or unavailable).");
            }
            if (restoredSections == 0 && wordsArr == null) return new ImportResult(false, "Backup file contains no recognized Rambler settings.");
            int dictAdded = 0;
            boolean dictPending = false;
            if (wordsArr != null && allowRollback) {
                LinkedHashSet<String> words = readBoundedStrings(wordsArr, MAX_IMPORT_DICT, 256, new LinkedHashSet<>());
                if (words.isEmpty() || RamblerMuseStatsBridge.isAtCeiling(context)) updatePendingWords(cePrefs, null);
                else if (RamblerMuseStatsBridge.addWords(context, words)) { dictAdded = words.size(); updatePendingWords(cePrefs, null); }
                else { updatePendingWords(cePrefs, words); synchronized (PENDING_FLUSH_LOCK) { lastPendingFlushMs = -1L; } dictPending = true; }
            }
            StringBuilder summary = new StringBuilder("Restored ").append(restoredSections).append(" setting section(s)");
            if (dictAdded > 0) summary.append(" + ").append(dictAdded).append(" dictionary word(s)");
            else if (dictPending) summary.append(" (dictate once to restore dictionary words)");
            return new ImportResult(true, summary.append('.').toString());
        } catch (Throwable err) {
            if (allowRollback && mutated && preRestoreSnapshot != null && preRestoreSnapshot.length() > 2) rollbackSnapshot(context, cePrefs, preRestoreSnapshot, prePendingWords);
            warn("Failed to import backup JSON", err);
            return new ImportResult(false, "Invalid backup JSON file.");
        }
    }

    private static void importHiddenFlags(Context context, JSONObject hiddenFlagsObj, JSONObject behavior) {
        boolean hasRetry = behavior != null && behavior.has("autoParallelRetry");
        boolean hasPreserve = behavior != null && behavior.has("preserveTranscriptOnUndo");
        for (RamblerHiddenFlagOverrideRuntime.Entry e : RamblerHiddenFlagOverrideRuntime.entries()) {
            if (!hiddenFlagsObj.has(e.flagName)) continue;
            if ((RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG.equals(e.flagName) && hasRetry)
                    || (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(e.flagName) && hasPreserve)) continue;
            boolean val = hiddenFlagsObj.optBoolean(e.flagName, e.defaultEnabled);
            RamblerHiddenFlagOverrideRuntime.setEnabled(context, e.flagName, val);
            if (RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG.equals(e.flagName)) writeAutoParallelRetryEnabled(context, val);
            else if (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(e.flagName)) writePreserveTranscriptOnUndoEnabled(context, val);
        }
    }

    private static void importAtMentions(Context context, JSONObject obj, List<String> failedSections) {
        if (obj.has("enabled")) RamblerAtMentionStore.setEnabled(context, obj.optBoolean("enabled", RamblerAtMentionStore.DEFAULT_ENABLED));
        if (obj.has("hashtagsEnabled")) RamblerAtMentionStore.setHashtagsEnabled(context, obj.optBoolean("hashtagsEnabled", true));
        if (obj.has("macrosEnabled")) RamblerAtMentionStore.setMacrosEnabled(context, obj.optBoolean("macrosEnabled", true));
        JSONArray entriesArr = obj.optJSONArray("entries");
        if (entriesArr == null) return;
        List<RamblerAtMentionStore.Entry> entries = new ArrayList<>(Math.min(entriesArr.length(), MAX_IMPORT_STRIP));
        for (int i = 0; i < entriesArr.length() && entries.size() < MAX_IMPORT_STRIP; i++) {
            JSONObject item = entriesArr.optJSONObject(i);
            String tok = safeOptString(item, "token", "", 256).trim();
            if (tok.isEmpty()) continue;
            RamblerAtMentionStore.EntryKind kind = null;
            String rawKind = safeOptString(item, "kind", "", MAX_SHORT_LEN).trim();
            if (!rawKind.isEmpty()) try { kind = RamblerAtMentionStore.EntryKind.valueOf(rawKind); } catch (IllegalArgumentException ignored) {}
            entries.add(new RamblerAtMentionStore.Entry(tok, item.optInt("count", 1), item.optLong("lastUsedMs", 0L),
                    item.optBoolean("pinned", false), safeOptString(item, "expansion", null, 4096), kind));
        }
        if (!RamblerAtMentionStore.replaceEntries(context, entries)) failedSections.add("personalized strip");
    }

    private static void importSwiftKey(Context context, SharedPreferences cePrefs, JSONObject obj, List<String> failedSections) {
        if (!importPrefBools(cePrefs, obj, SWIFTKEY_PREFS)) failedSections.add("SwiftKey settings");
        JSONArray shortcutsArr = obj.optJSONArray("shortcuts");
        if (shortcutsArr != null) {
            int cap = Math.min(RamblerSwiftKeyShortcutsStore.MAX_SHORTCUTS, MAX_IMPORT_SNIPPETS);
            List<RamblerSwiftKeyShortcutsStore.Shortcut> imported = new ArrayList<>(Math.min(shortcutsArr.length(), cap));
            for (int i = 0; i < shortcutsArr.length() && imported.size() < cap; i++) {
                JSONObject item = shortcutsArr.optJSONObject(i);
                String trig = safeOptString(item, "trigger", "", MAX_SHORT_LEN);
                if (!isBlank(trig)) imported.add(new RamblerSwiftKeyShortcutsStore.Shortcut(trig, safeOptString(item, "expansion", "", 4096), item.optBoolean("pinned", false)));
            }
            if (!RamblerSwiftKeyShortcutsStore.replaceShortcuts(context, imported)) failedSections.add("SwiftKey shortcuts");
        }
        RamblerReflect.invokeStatic(RamblerReflect.classOrNull(SWIFTKEY_RUNTIME_CLASS, null), "invalidateCache", null);
    }

    private static JSONObject exportHexOffline(Context context) throws JSONException {
        HexOfflineSettings.Snapshot s = HexOfflineSettings.snapshot(context);
        JSONObject out = exportSlots(s, HEX_OFFLINE_FIELDS).put("voiceTypingMode", readVoiceTypingMode(context))
                .put("banglaKeyboardStandardVoice", RamblerEnhancementsSettings.readBanglaKeyboardStandardVoice(context))
                .put("voiceModeOverrideBangla", RamblerEnhancementsSettings.readVoiceModeOverrideBangla(context))
                .put("voiceModeOverrideMixed", RamblerEnhancementsSettings.readVoiceModeOverrideMixed(context))
                .put("voiceModeOverrideEnglish", RamblerEnhancementsSettings.readVoiceModeOverrideEnglish(context));
        JSONArray recentArr = new JSONArray();
        for (String lang : s.recentLanguages) if (!isBlank(lang)) recentArr.put(lang.trim());
        out.put("recentLanguages", recentArr).put("hexWords", new JSONObject(HexVocabularyStore.exportHexWordsJson(HexVocabularyStore.snapshot(context))));
        JSONArray fixesArr = new JSONArray();
        for (HexLearnedFixesStore.FixRule r : HexLearnedFixesStore.readAll(context)) {
            if (r == null || r.heard.isEmpty() || r.meant.isEmpty()) continue;
            fixesArr.put(new JSONObject().put("id", r.id).put("heard", r.heard).put("meant", r.meant)
                    .put("count", r.count).put("contradictions", r.contradictions).put("promoted", r.promoted)
                    .put("enabled", r.enabled).put("updatedAtMs", r.updatedMs));
        }
        return out.put("learnedFixes", fixesArr);
    }

    private static void importHexOffline(Context context, JSONObject obj) {
        writeIfStr(obj, "voiceTypingMode", MAX_SHORT_LEN, v -> writeVoiceTypingMode(context, v));
        if (obj.has("banglaKeyboardStandardVoice")) RamblerEnhancementsSettings.writeBanglaKeyboardStandardVoice(context, obj.optBoolean("banglaKeyboardStandardVoice", false));
        writeIfStr(obj, "voiceModeOverrideBangla", MAX_SHORT_LEN, v -> RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(context, v));
        writeIfStr(obj, "voiceModeOverrideMixed", MAX_SHORT_LEN, v -> RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(context, v));
        writeIfStr(obj, "voiceModeOverrideEnglish", MAX_SHORT_LEN, v -> RamblerEnhancementsSettings.writeVoiceModeOverrideEnglish(context, v));
        importSlots(context, obj, HEX_OFFLINE_FIELDS);
        JSONArray recentArr = obj.optJSONArray("recentLanguages");
        if (recentArr != null) {
            List<String> recent = new ArrayList<>();
            for (int i = 0; i < recentArr.length() && recent.size() < 8; i++) {
                String code = recentArr.optString(i, "").trim();
                if (!code.isEmpty()) {
                    String norm = HexOfflineSettings.normalizeLanguage(code);
                    if (!recent.contains(norm)) recent.add(norm);
                }
            }
            if (!recent.isEmpty()) HexOfflineSettings.writeString(context, HexOfflineSettings.PREF_KEY_RECENT_LANGUAGES, String.join(",", recent));
        }
        JSONObject hw = obj.optJSONObject("hexWords");
        if (hw != null) HexVocabularyStore.importHexWordsJson(context, hw.toString());
        JSONArray fixesArr = obj.optJSONArray("learnedFixes");
        if (obj.has("learnedFixes") && fixesArr != null) {
            List<HexLearnedFixesStore.FixRule> fixes = new ArrayList<>();
            for (int i = 0; i < fixesArr.length() && fixes.size() < 100; i++) {
                JSONObject item = fixesArr.optJSONObject(i);
                String heard = safeOptString(item, "heard", "", 160), meant = safeOptString(item, "meant", "", 160);
                if (!isBlank(heard) && !isBlank(meant)) {
                    fixes.add(new HexLearnedFixesStore.FixRule(safeOptString(item, "id", "", MAX_SHORT_LEN),
                            heard, meant, Math.max(1, item.optInt("count", 1)), Math.max(0, item.optInt("contradictions", 0)),
                            item.optBoolean("promoted", false), item.optBoolean("enabled", true),
                            Math.max(0L, item.optLong("updatedAtMs", item.optLong("updatedMs", System.currentTimeMillis())))));
                }
            }
            HexLearnedFixesStore.replaceAll(context, fixes);
        }
    }

    private static void rollbackSnapshot(Context context, SharedPreferences cePrefs, String snapshotJson, String prevPending) {
        try { importJsonInternal(context, snapshotJson, false); } catch (Throwable err) { warn("Failed to roll back backup import snapshot", err); }
        commitEdit(cePrefs, ed -> {
            if (prevPending == null) ed.remove(PREF_KEY_PENDING_RESTORE_WORDS);
            else ed.putString(PREF_KEY_PENDING_RESTORE_WORDS, prevPending);
        }, null);
    }

    public static int flushPendingDictionaryWords(Context context) { return flushPendingDictionaryWords(context, false); }

    public static int flushPendingDictionaryWords(Context context, boolean force) {
        if (context == null) return 0;
        synchronized (PENDING_FLUSH_LOCK) {
            SharedPreferences prefs = preferencesCredentialOnlyOrNull(context);
            String raw = prefs == null ? null : prefs.getString(PREF_KEY_PENDING_RESTORE_WORDS, null);
            if (raw == null || raw.isEmpty()) return 0;
            long now = SystemClock.uptimeMillis();
            if (!force && lastPendingFlushMs >= 0L && now - lastPendingFlushMs < PENDING_FLUSH_COOLDOWN_MS) return 0;
            lastPendingFlushMs = now;
            try {
                LinkedHashSet<String> words = readBoundedStrings(new JSONArray(raw), MAX_IMPORT_DICT, 256, new LinkedHashSet<>());
                List<String> existing = words.isEmpty() ? null : RamblerMuseStatsBridge.readWords(context);
                if (words.isEmpty() || (existing != null && existing.size() >= RamblerMuseStatsBridge.MAX_WORDS)) {
                    updatePendingWords(prefs, null);
                    return 0;
                }
                if (existing == null) return 0;
                if (RamblerMuseStatsBridge.addWords(context, words)) {
                    updatePendingWords(prefs, null);
                    return Math.min(words.size(), Math.max(0, RamblerMuseStatsBridge.MAX_WORDS - existing.size()));
                }
                if (RamblerMuseStatsBridge.isAtCeiling(context)) updatePendingWords(prefs, null);
            } catch (Throwable err) {
                warn("Failed to flush pending backup dictionary words", err);
            }
            return 0;
        }
    }

    private static void updatePendingWords(SharedPreferences prefs, Collection<String> words) {
        synchronized (PENDING_FLUSH_LOCK) {
            if (prefs == null) return;
            if (words == null || words.isEmpty()) {
                if (prefs.contains(PREF_KEY_PENDING_RESTORE_WORDS)) commitEdit(prefs, ed -> ed.remove(PREF_KEY_PENDING_RESTORE_WORDS), null);
                return;
            }
            JSONArray arr = new JSONArray();
            int count = 0;
            for (String w : words) { if (count++ >= MAX_IMPORT_DICT) break; arr.put(w); }
            commitEdit(prefs, ed -> ed.putString(PREF_KEY_PENDING_RESTORE_WORDS, arr.toString()), null);
        }
    }
}
