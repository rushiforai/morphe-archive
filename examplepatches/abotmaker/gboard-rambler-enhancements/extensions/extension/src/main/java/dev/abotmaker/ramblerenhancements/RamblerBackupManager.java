package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Exports and imports the full Rambler Enhancements configuration (Hex waveform, per-app custom
 * instruction &amp; behavior rules, voice snippets, find &amp; replace rules, hands-free voice
 * actions, dictation behavior/reliability/session settings, and MUSE_STATS voice dictionary words)
 * as a single portable JSON file.
 *
 * <p>Dictation statistics are only numbers, so they are included. The dictation history and API keys
 * are left out on purpose.</p>
 */
public final class RamblerBackupManager {
    private static final String TAG = "RamblerEnhancements";
    public static final int SCHEMA_VERSION = 1;
    public static final String BACKUP_FILE_NAME = "rambler-enhancements-backup.json";

    public static final class ImportResult {
        public final boolean success;
        public final String message;

        public ImportResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    private RamblerBackupManager() {
    }

    public static String exportJson(Context context) {
        if (context == null) {
            return "{}";
        }
        try {
            JSONObject root = new JSONObject();
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("app", "rambler-enhancements");
            root.put("exportedAtMs", System.currentTimeMillis());

            // 1. Hex waveform settings
            SharedPreferences wPrefs = RamblerWaveformSettings.preferencesOrNull(context);
            RamblerWaveformSettings.SettingsSnapshot wf = RamblerWaveformSettings.snapshot(context);
            JSONObject wfObj = new JSONObject();
            wfObj.put("listeningStyle", wf.getListeningStyle());
            wfObj.put("processingStyle", wf.getProcessingStyle());
            wfObj.put("listeningColor", wf.getListeningColorValue());
            wfObj.put("listeningColorSelection",
                    RamblerWaveformSettings.readListeningColorSelection(wPrefs));
            String listenCustom = RamblerWaveformSettings.readListeningCustomColor(wPrefs);
            if (listenCustom != null) {
                wfObj.put("listeningCustomColor", listenCustom);
            }
            wfObj.put("processingColor", wf.getProcessingColorValue());
            wfObj.put("processingColorSelection",
                    RamblerWaveformSettings.readProcessingColorSelection(wPrefs));
            String procCustom = RamblerWaveformSettings.readProcessingCustomColor(wPrefs);
            if (procCustom != null) {
                wfObj.put("processingCustomColor", procCustom);
            }
            wfObj.put("glowLook", wf.getGlowLook());
            wfObj.put("dotSpacingDp", (double) wf.getDotSpacingDp());
            wfObj.put("glowIntensity", (double) wf.getGlowIntensity());
            wfObj.put("voiceResponse", (double) wf.getVoiceResponse());
            root.put("waveform", wfObj);

            // 2. Dictation behavior, reliability & session duration
            JSONObject behavior = new JSONObject();
            behavior.put("useDictionaryWords",
                    RamblerEnhancementsSettings.readUseDictionaryWords(context));
            behavior.put("autoSyncContacts",
                    RamblerEnhancementsSettings.readAutoSyncContactsEnabled(context));
            behavior.put("appendOnly", RamblerEnhancementsSettings.readAppendOnly(context));
            behavior.put("cursorEditingEnabled",
                    RamblerEnhancementsSettings.readCursorEditingEnabled(context));
            behavior.put("reselectAfterEdit",
                    RamblerEnhancementsSettings.readReselectAfterEditEnabled(context));
            behavior.put("smartCursorAfterEdit",
                    RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(context));
            behavior.put("preserveTranscriptOnUndo",
                    RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(context));
            behavior.put("strictBiasingGuard",
                    RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(context));
            behavior.put("dualStreamArbitration",
                    RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(context));
            behavior.put("appContextEnabled",
                    RamblerEnhancementsSettings.readAppContextEnabled(context));
            behavior.put("autoParallelRetry",
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(context));
            behavior.put("livePreviewEnabled",
                    RamblerEnhancementsSettings.readLivePreviewEnabled(context));
            behavior.put("livePreviewStyle",
                    RamblerEnhancementsSettings.readLivePreviewStyle(context));
            behavior.put("livePreviewLanguageMode",
                    RamblerEnhancementsSettings.readLivePreviewLanguageMode(context));
            behavior.put("livePreviewCompact",
                    RamblerEnhancementsSettings.readLivePreviewCompact(context));
            behavior.put("livePreviewShowWhileWaiting",
                    RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(context));
            behavior.put("livePreviewActiveBadges",
                    RamblerEnhancementsSettings.readLivePreviewActiveBadges(context));
            behavior.put("pauseTranscriptPeek",
                    RamblerEnhancementsSettings.readPauseTranscriptPeek(context));
            behavior.put("postActionBarCountdown",
                    RamblerEnhancementsSettings.readPostActionBarCountdown(context));
            behavior.put("maxSessionSeconds",
                    RamblerEnhancementsSettings.readMaxSessionSeconds(context));
            behavior.put("stripTrailingPeriod",
                    RamblerEnhancementsSettings.readStripTrailingPeriod(context));
            behavior.put("historyEnabled",
                    RamblerEnhancementsSettings.readHistoryEnabled(context));
            behavior.put("statsEnabled",
                    RamblerEnhancementsSettings.readStatsEnabled(context));
            behavior.put("typingBaselineWpm",
                    RamblerEnhancementsSettings.readTypingBaselineWpm(context));
            behavior.put("toolbarButtonEnabled",
                    RamblerEnhancementsSettings.readToolbarButtonEnabled(context));
            behavior.put("spacebarLongPressRamblerEnabled",
                    RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(context));
            behavior.put("spacebarLongPressMode",
                    RamblerEnhancementsSettings.readSpacebarLongPressMode(context));
            behavior.put("spacebarGesturesEnabled",
                    RamblerEnhancementsSettings.readSpacebarGesturesEnabled(context));
            behavior.put("voiceTranslateEnabled",
                    RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));
            behavior.put("voiceTranslateDefaultLang",
                    RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(context));
            behavior.put("byokApplyAppRules",
                    RamblerEnhancementsSettings.readByokApplyAppRulesEnabled(context));
            behavior.put("customPostPromptsEnabled",
                    RamblerEnhancementsSettings.readCustomPostPromptsEnabled(context));
            behavior.put("postActionChipsEnabled",
                    RamblerEnhancementsSettings.readPostActionChipsEnabled(context));
            behavior.put("postActionChipsMode",
                    RamblerEnhancementsSettings.readPostActionChipsMode(context));
            behavior.put("postActionChipsAutoTimeoutSeconds",
                    RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutSeconds(context));
            behavior.put("dynamicTemplatesEnabled",
                    RamblerEnhancementsSettings.readDynamicTemplatesEnabled(context));
            behavior.put("dictationHapticsEnabled",
                    RamblerEnhancementsSettings.readDictationHapticsEnabled(context));
            behavior.put("dictationSoundsEnabled",
                    RamblerEnhancementsSettings.readDictationSoundsEnabled(context));
            behavior.put("dictationSoundsStyle",
                    RamblerEnhancementsSettings.readDictationSoundsStyle(context));
            behavior.put("dictationSoundsVolume",
                    RamblerEnhancementsSettings.readDictationSoundsVolume(context));
            behavior.put("dictationSoundsHeadphonesOnly",
                    RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(context));
            behavior.put("minimizeKeyboardButton",
                    RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(context));
            behavior.put("surviveScreenRotation",
                    RamblerEnhancementsSettings.readSurviveScreenRotation(context));
            behavior.put("rescueDetachedTranscript",
                    RamblerEnhancementsSettings.readRescueDetachedTranscript(context));
            behavior.put("autoLearnFixesEnabled",
                    RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context));
            behavior.put("autoLearnToastEnabled",
                    RamblerEnhancementsSettings.readAutoLearnToastEnabled(context));
            behavior.put("uiLanguage",
                    RamblerEnhancementsSettings.readUiLanguage(context));
            behavior.put("uiAccentColor",
                    RamblerEnhancementsSettings.readUiAccentColor(context));
            behavior.put("voiceEngine",
                    RamblerEnhancementsSettings.readVoiceEngine(context));
            behavior.put("offlineLanguage",
                    RamblerEnhancementsSettings.readLocalAsrLanguage(context));
            behavior.put("offlineLanguages",
                    new JSONArray(RamblerEnhancementsSettings.readLocalAsrLanguages(context)));
            behavior.put("offlineSuggestLanguage",
                    RamblerEnhancementsSettings.readLocalAsrSuggestLanguage(context));
            behavior.put("offlineParagraphs",
                    RamblerEnhancementsSettings.readLocalAsrParagraphs(context));
            behavior.put("offlineMicSwipe",
                    RamblerEnhancementsSettings.readLocalAsrMicSwipeEnabled(context));
            behavior.put("swapToolbarMicMenu",
                    RamblerEnhancementsSettings.readSwapToolbarMicMenu(context));
            root.put("behavior", behavior);

            // 3. Hands-free voice actions
            JSONObject voiceActions = new JSONObject();
            voiceActions.put("voiceSendEnabled",
                    RamblerEnhancementsSettings.readVoiceSendEnabled(context));
            voiceActions.put("voiceSendTriggers",
                    RamblerEnhancementsSettings.readVoiceSendTriggers(context));
            voiceActions.put("voiceSearchEnabled",
                    RamblerEnhancementsSettings.readVoiceSearchEnabled(context));
            voiceActions.put("voiceSearchTriggers",
                    RamblerEnhancementsSettings.readVoiceSearchTriggers(context));
            voiceActions.put("searchStripTrailingPeriod",
                    RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context));
            voiceActions.put("autoSearchOnCommitEnabled",
                    RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context));
            JSONArray autoSearchAppsArr = new JSONArray();
            for (String pkg : RamblerEnhancementsSettings.readAutoSearchApps(context)) {
                autoSearchAppsArr.put(pkg);
            }
            voiceActions.put("autoSearchApps", autoSearchAppsArr);
            root.put("voiceActions", voiceActions);

            // 4. Custom instructions & per-app rules
            JSONObject customInstr = new JSONObject();
            customInstr.put("defaultInstruction",
                    RamblerMuseStatsBridge.readCustomInstruction(context));
            customInstr.put("rules", new JSONArray(
                    RamblerCustomInstructionRules.serializeRulesJson(
                            RamblerCustomInstructionRules.readRules(context))));
            customInstr.put("localeRules", new JSONArray(
                    RamblerCustomInstructionRules.serializeLocaleRulesJson(
                            RamblerCustomInstructionRules.readLocaleRules(context))));
            JSONArray disabledArr = new JSONArray();
            Set<String> disabled = RamblerCustomInstructionRules.readDisabledApps(context);
            for (String pkg : disabled) {
                disabledArr.put(pkg);
            }
            customInstr.put("disabledApps", disabledArr);
            root.put("customInstructions", customInstr);

            // 5. Snippets, Find/Replace & Auto-learned fixes
            root.put("snippets", new JSONArray(
                    RamblerTextPipeline.serializeSnippetsJson(
                            RamblerTextPipeline.readSnippets(context))));
            root.put("replaceRules", new JSONArray(
                    RamblerTextPipeline.serializeReplaceRulesJson(
                            RamblerTextPipeline.readReplaceRules(context))));
            root.put("translationRules", new JSONArray(
                    RamblerPostDictationByok.serializeTranslationRulesJson(
                            RamblerPostDictationByok.readTranslationRules(context))));
            root.put("customPrompts", new JSONArray(
                    RamblerPostDictationByok.serializeCustomPromptsJson(
                            RamblerPostDictationByok.readCustomPrompts(context))));
            root.put("postActionChips", new JSONArray(
                    RamblerPostDictationByok.serializeActionChipsJson(
                            RamblerPostDictationByok.readActionChips(context))));
            root.put("dynamicTemplates", new JSONArray(
                    RamblerPostDictationByok.serializeTemplatesJson(
                            RamblerPostDictationByok.readTemplates(context))));
            JSONObject learnedObj = new JSONObject();
            learnedObj.put("records", new JSONArray(
                    RamblerLearnedFixes.serializeRecordsJson(
                            RamblerLearnedFixes.readRecords(context))));
            learnedObj.put("disabledIds", new JSONArray(
                    RamblerLearnedFixes.serializeDisabledIdsJson(
                            RamblerLearnedFixes.readDisabledIds(context))));
            root.put("learnedFixes", learnedObj);

            // 5b. AI Write (Writing Tools V2) settings & saved prompts
            JSONObject writingTools = new JSONObject();
            writingTools.put("promptFixEnabled",
                    RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(context));
            writingTools.put("savedPromptsBarEnabled",
                    RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(context));
            List<RamblerWritingToolsPrompts.SavedPrompt> savedPrompts =
                    RamblerWritingToolsPrompts.readPromptsOrNull(context);
            if (savedPrompts != null) {
                writingTools.put("savedPrompts", new JSONArray(
                        RamblerWritingToolsPrompts.serializePromptsJson(savedPrompts)));
            }
            writingTools.put("hiddenBuiltInStyles", new JSONArray(
                    RamblerWritingToolsPrompts.serializeHiddenBuiltInStylesJson(
                            RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context))));
            writingTools.put("mainPanelPlacement",
                    RamblerWritingToolsPrompts.readMainPanelPlacement(context));
            // Export non-secret BYOK config only (never write API keys into plaintext backups).
            RamblerWritingToolsByokClient.Config byok =
                    RamblerWritingToolsByokClient.readConfig(context);
            writingTools.put("byokProvider", byok.provider);
            writingTools.put("byokBaseUrl", byok.baseUrl);
            writingTools.put("byokModel", byok.model);
            List<RamblerWritingToolsByokClient.BackupChoice> services =
                    RamblerWritingToolsByokClient.readBackups(context);
            writingTools.put("byokBackup", services.isEmpty() ? "" : services.get(0).presetId);
            writingTools.put("byokBackupModel", services.isEmpty() ? "" : services.get(0).model);
            writingTools.put("byokMoreBackups",
                    RamblerWritingToolsByokClient.moreBackupsJson(services));
            root.put("writingTools", writingTools);

            // 6. Voice dictionary (MUSE_STATS) words if store is ready
            List<String> dictWords = RamblerMuseStatsBridge.readWords(context);
            if (dictWords != null) {
                JSONArray wordsArr = new JSONArray();
                for (String word : dictWords) {
                    wordsArr.put(word);
                }
                root.put("voiceDictionaryWords", wordsArr);
            }

            JSONObject stats = RamblerDictationStats.exportForBackup(context);
            if (stats != null) {
                root.put("stats", stats);
            }

            return root.toString(2) + "\n";
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to serialize backup JSON", err);
            return "{}";
        }
    }

    public static ImportResult importJson(Context context, String rawJson) {
        if (context == null || rawJson == null || rawJson.trim().isEmpty()) {
            return new ImportResult(false, RamblerText.get(context, R.string.rambler_backup_empty_file));
        }
        try {
            JSONObject root = new JSONObject(rawJson);
            int version = root.optInt("schemaVersion", 0);
            if (version <= 0 || version > SCHEMA_VERSION) {
                return new ImportResult(
                        false, "Unrecognized backup format (schemaVersion=" + version + ").");
            }

            int restoredSections = 0;

            // 1. Waveform
            JSONObject wf = root.optJSONObject("waveform");
            if (wf != null) {
                if (wf.has("listeningStyle")) {
                    RamblerWaveformSettings.writeListeningStyle(
                            context, wf.optString("listeningStyle"));
                }
                if (wf.has("processingStyle")) {
                    RamblerWaveformSettings.writeProcessingStyle(
                            context, wf.optString("processingStyle"));
                }
                if (wf.has("listeningCustomColor")) {
                    RamblerWaveformSettings.writeListeningCustomColor(
                            context, wf.optString("listeningCustomColor"));
                }
                if (wf.has("listeningColor")) {
                    String sel = wf.optString("listeningColorSelection", "");
                    String val = wf.optString("listeningColor");
                    if (RamblerWaveformSettings.COLOR_SELECTION_CUSTOM.equals(sel)) {
                        RamblerWaveformSettings.writeListeningCustomColor(context, val);
                    } else {
                        RamblerWaveformSettings.writeListeningColor(context, val);
                    }
                }
                if (wf.has("processingCustomColor")) {
                    RamblerWaveformSettings.writeProcessingCustomColor(
                            context, wf.optString("processingCustomColor"));
                }
                if (wf.has("processingColor")) {
                    String sel = wf.optString("processingColorSelection", "");
                    String val = wf.optString("processingColor");
                    if (RamblerWaveformSettings.COLOR_SELECTION_CUSTOM.equals(sel)) {
                        RamblerWaveformSettings.writeProcessingCustomColor(context, val);
                    } else {
                        RamblerWaveformSettings.writeProcessingColor(context, val);
                    }
                }
                RamblerWaveformSettings.writeTuning(
                        context,
                        wf.optString("glowLook", RamblerWaveformSettings.DEFAULT_GLOW_LOOK),
                        (float) wf.optDouble("dotSpacingDp",
                                RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP),
                        (float) wf.optDouble("glowIntensity",
                                RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY),
                        (float) wf.optDouble("voiceResponse",
                                RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE));
                restoredSections++;
            }

            // 2. Behavior & reliability
            JSONObject behavior = root.optJSONObject("behavior");
            if (behavior != null) {
                if (behavior.has("useDictionaryWords")) {
                    RamblerEnhancementsSettings.writeUseDictionaryWords(
                            context, behavior.optBoolean("useDictionaryWords",
                                    RamblerEnhancementsSettings.DEFAULT_USE_DICTIONARY_WORDS));
                }
                if (behavior.has("appendOnly")) {
                    RamblerEnhancementsSettings.writeAppendOnly(
                            context, behavior.optBoolean("appendOnly",
                                    RamblerEnhancementsSettings.DEFAULT_APPEND_ONLY));
                }
                if (behavior.has("cursorEditingEnabled")) {
                    RamblerEnhancementsSettings.writeCursorEditingEnabled(
                            context, behavior.optBoolean("cursorEditingEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_CURSOR_EDITING_ENABLED));
                }
                if (behavior.has("reselectAfterEdit")) {
                    RamblerEnhancementsSettings.writeReselectAfterEditEnabled(
                            context, behavior.optBoolean("reselectAfterEdit",
                                    RamblerEnhancementsSettings.DEFAULT_RESELECT_AFTER_EDIT));
                }
                if (behavior.has("smartCursorAfterEdit")) {
                    RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(
                            context, behavior.optBoolean("smartCursorAfterEdit",
                                    RamblerEnhancementsSettings.DEFAULT_SMART_CURSOR_AFTER_EDIT));
                }
                if (behavior.has("preserveTranscriptOnUndo")) {
                    RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(
                            context, behavior.optBoolean("preserveTranscriptOnUndo",
                                    RamblerEnhancementsSettings.DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO));
                }
                if (behavior.has("strictBiasingGuard")) {
                    RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(
                            context, behavior.optBoolean("strictBiasingGuard",
                                    RamblerEnhancementsSettings.DEFAULT_STRICT_BIASING_GUARD));
                }
                if (behavior.has("dualStreamArbitration")) {
                    RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(
                            context, behavior.optBoolean("dualStreamArbitration",
                                    RamblerEnhancementsSettings.DEFAULT_DUAL_STREAM_ARBITRATION));
                }
                if (behavior.has("autoSyncContacts")) {
                    RamblerEnhancementsSettings.writeAutoSyncContactsEnabled(
                            context, behavior.optBoolean("autoSyncContacts",
                                    RamblerEnhancementsSettings.DEFAULT_AUTO_SYNC_CONTACTS));
                }
                if (behavior.has("appContextEnabled")) {
                    RamblerEnhancementsSettings.writeAppContextEnabled(
                            context, behavior.optBoolean("appContextEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_APP_CONTEXT_ENABLED));
                }
                if (behavior.has("autoParallelRetry")) {
                    RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(
                            context, behavior.optBoolean("autoParallelRetry",
                                    RamblerEnhancementsSettings.DEFAULT_AUTO_PARALLEL_RETRY));
                }
                if (behavior.has("livePreviewEnabled")) {
                    RamblerEnhancementsSettings.writeLivePreviewEnabled(
                            context, behavior.optBoolean("livePreviewEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_LIVE_PREVIEW_ENABLED));
                }
                if (behavior.has("livePreviewStyle")) {
                    RamblerEnhancementsSettings.writeLivePreviewStyle(
                            context, behavior.optString("livePreviewStyle",
                                    RamblerEnhancementsSettings.DEFAULT_LIVE_PREVIEW_STYLE));
                }
                if (behavior.has("livePreviewLanguageMode")) {
                    RamblerEnhancementsSettings.writeLivePreviewLanguageMode(
                            context, behavior.optString("livePreviewLanguageMode",
                                    RamblerEnhancementsSettings.DEFAULT_LIVE_PREVIEW_LANGUAGE_MODE));
                }
                if (behavior.has("livePreviewCompact")) {
                    RamblerEnhancementsSettings.writeLivePreviewCompact(
                            context, behavior.optBoolean("livePreviewCompact",
                                    RamblerEnhancementsSettings.DEFAULT_LIVE_PREVIEW_COMPACT));
                }
                if (behavior.has("livePreviewShowWhileWaiting")) {
                    RamblerEnhancementsSettings.writeLivePreviewShowWhileWaiting(
                            context, behavior.optBoolean("livePreviewShowWhileWaiting",
                                    RamblerEnhancementsSettings.DEFAULT_LIVE_PREVIEW_SHOW_WHILE_WAITING));
                }
                if (behavior.has("livePreviewActiveBadges")) {
                    RamblerEnhancementsSettings.writeLivePreviewActiveBadges(
                            context, behavior.optBoolean("livePreviewActiveBadges",
                                    RamblerEnhancementsSettings.DEFAULT_LIVE_PREVIEW_ACTIVE_BADGES));
                }
                if (behavior.has("pauseTranscriptPeek")) {
                    RamblerEnhancementsSettings.writePauseTranscriptPeek(
                            context, behavior.optBoolean("pauseTranscriptPeek",
                                    RamblerEnhancementsSettings.DEFAULT_PAUSE_TRANSCRIPT_PEEK));
                }
                if (behavior.has("postActionBarCountdown")) {
                    RamblerEnhancementsSettings.writePostActionBarCountdown(
                            context, behavior.optBoolean("postActionBarCountdown",
                                    RamblerEnhancementsSettings.DEFAULT_POST_ACTION_BAR_COUNTDOWN));
                }
                if (behavior.has("maxSessionSeconds")) {
                    RamblerEnhancementsSettings.writeMaxSessionSeconds(
                            context, behavior.optInt("maxSessionSeconds", 0));
                }
                if (behavior.has("stripTrailingPeriod")) {
                    RamblerEnhancementsSettings.writeStripTrailingPeriod(
                            context, behavior.optBoolean("stripTrailingPeriod", false));
                }
                if (behavior.has("historyEnabled")) {
                    RamblerEnhancementsSettings.writeHistoryEnabled(
                            context, behavior.optBoolean("historyEnabled", true));
                }
                if (behavior.has("statsEnabled")) {
                    RamblerEnhancementsSettings.writeStatsEnabled(
                            context, behavior.optBoolean("statsEnabled", true));
                }
                if (behavior.has("typingBaselineWpm")) {
                    RamblerEnhancementsSettings.writeTypingBaselineWpm(
                            context,
                            behavior.optInt(
                                    "typingBaselineWpm",
                                    RamblerEnhancementsSettings.DEFAULT_TYPING_BASELINE_WPM));
                }
                if (behavior.has("toolbarButtonEnabled")) {
                    RamblerEnhancementsSettings.writeToolbarButtonEnabled(
                            context, behavior.optBoolean("toolbarButtonEnabled", true));
                }
                if (behavior.has("spacebarLongPressRamblerEnabled")) {
                    RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(
                            context, behavior.optBoolean("spacebarLongPressRamblerEnabled", true));
                }
                if (behavior.has("spacebarLongPressMode")) {
                    RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                            context,
                            behavior.optString(
                                    "spacebarLongPressMode",
                                    RamblerEnhancementsSettings.DEFAULT_SPACEBAR_LONG_PRESS_MODE));
                }
                if (behavior.has("spacebarGesturesEnabled")) {
                    RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(
                            context,
                            behavior.optBoolean(
                                    "spacebarGesturesEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_SPACEBAR_GESTURES_ENABLED));
                }
                if (behavior.has("voiceTranslateEnabled")) {
                    RamblerEnhancementsSettings.writeVoiceTranslateEnabled(
                            context,
                            behavior.optBoolean(
                                    "voiceTranslateEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_VOICE_TRANSLATE_ENABLED));
                }
                if (behavior.has("voiceTranslateDefaultLang")) {
                    RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(
                            context,
                            behavior.optString(
                                    "voiceTranslateDefaultLang",
                                    RamblerEnhancementsSettings.DEFAULT_VOICE_TRANSLATE_DEFAULT_LANG));
                }
                if (behavior.has("byokApplyAppRules")) {
                    RamblerEnhancementsSettings.writeByokApplyAppRulesEnabled(
                            context,
                            behavior.optBoolean(
                                    "byokApplyAppRules",
                                    RamblerEnhancementsSettings.DEFAULT_BYOK_APPLY_APP_RULES));
                }
                if (behavior.has("customPostPromptsEnabled")) {
                    RamblerEnhancementsSettings.writeCustomPostPromptsEnabled(
                            context,
                            behavior.optBoolean(
                                    "customPostPromptsEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_CUSTOM_POST_PROMPTS_ENABLED));
                }
                if (behavior.has("postActionChipsEnabled")) {
                    RamblerEnhancementsSettings.writePostActionChipsEnabled(
                            context,
                            behavior.optBoolean(
                                    "postActionChipsEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_POST_ACTION_CHIPS_ENABLED));
                }
                if (behavior.has("postActionChipsMode")) {
                    RamblerEnhancementsSettings.writePostActionChipsMode(
                            context,
                            behavior.optString(
                                    "postActionChipsMode",
                                    RamblerEnhancementsSettings.DEFAULT_POST_ACTION_CHIPS_MODE));
                }
                if (behavior.has("postActionChipsAutoTimeoutSeconds")) {
                    RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(
                            context,
                            behavior.optInt(
                                    "postActionChipsAutoTimeoutSeconds",
                                    RamblerEnhancementsSettings.DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC));
                }
                if (behavior.has("dynamicTemplatesEnabled")) {
                    RamblerEnhancementsSettings.writeDynamicTemplatesEnabled(
                            context,
                            behavior.optBoolean(
                                    "dynamicTemplatesEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_DYNAMIC_TEMPLATES_ENABLED));
                }
                if (behavior.has("dictationHapticsEnabled")) {
                    RamblerEnhancementsSettings.writeDictationHapticsEnabled(
                            context,
                            behavior.optBoolean(
                                    "dictationHapticsEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_DICTATION_HAPTICS_ENABLED));
                }
                if (behavior.has("dictationSoundsEnabled")) {
                    RamblerEnhancementsSettings.writeDictationSoundsEnabled(
                            context,
                            behavior.optBoolean(
                                    "dictationSoundsEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_DICTATION_SOUNDS_ENABLED));
                }
                if (behavior.has("dictationSoundsStyle")) {
                    RamblerEnhancementsSettings.writeDictationSoundsStyle(
                            context,
                            behavior.optString(
                                    "dictationSoundsStyle",
                                    RamblerEnhancementsSettings.DEFAULT_DICTATION_SOUNDS_STYLE));
                }
                if (behavior.has("dictationSoundsVolume")) {
                    RamblerEnhancementsSettings.writeDictationSoundsVolume(
                            context,
                            behavior.optString(
                                    "dictationSoundsVolume",
                                    RamblerEnhancementsSettings.DEFAULT_DICTATION_SOUNDS_VOLUME));
                }
                if (behavior.has("dictationSoundsHeadphonesOnly")) {
                    RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(
                            context,
                            behavior.optBoolean(
                                    "dictationSoundsHeadphonesOnly",
                                    RamblerEnhancementsSettings.DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY));
                }
                if (behavior.has("minimizeKeyboardButton")) {
                    RamblerEnhancementsSettings.writeMinimizeKeyboardButtonEnabled(
                            context,
                            behavior.optBoolean(
                                    "minimizeKeyboardButton",
                                    RamblerEnhancementsSettings.DEFAULT_MINIMIZE_KEYBOARD_BUTTON));
                }
                if (behavior.has("surviveScreenRotation")) {
                    RamblerEnhancementsSettings.writeSurviveScreenRotation(
                            context,
                            behavior.optBoolean(
                                    "surviveScreenRotation",
                                    RamblerEnhancementsSettings.DEFAULT_SURVIVE_SCREEN_ROTATION));
                }
                if (behavior.has("rescueDetachedTranscript")) {
                    RamblerEnhancementsSettings.writeRescueDetachedTranscript(
                            context, behavior.optBoolean("rescueDetachedTranscript"));
                }
                if (behavior.has("uiLanguage")) {
                    RamblerEnhancementsSettings.writeUiLanguage(
                            context,
                            behavior.optString(
                                    "uiLanguage",
                                    RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM));
                }
                if (behavior.has("uiAccentColor")) {
                    RamblerEnhancementsSettings.writeUiAccentColor(
                            context,
                            behavior.optString(
                                    "uiAccentColor",
                                    RamblerEnhancementsSettings.UI_ACCENT_SYSTEM));
                }
                if (behavior.has("voiceEngine")) {
                    RamblerEnhancementsSettings.writeVoiceEngine(
                            context, behavior.optString("voiceEngine"));
                }
                if (behavior.has("offlineLanguage")) {
                    RamblerEnhancementsSettings.writeLocalAsrLanguage(
                            context, behavior.optString("offlineLanguage"));
                }
                JSONArray offlineLanguages = behavior.optJSONArray("offlineLanguages");
                if (offlineLanguages != null) {
                    List<String> codes = new ArrayList<String>();
                    for (int i = 0; i < offlineLanguages.length(); i++) {
                        codes.add(offlineLanguages.optString(i));
                    }
                    RamblerEnhancementsSettings.writeLocalAsrLanguages(context, codes);
                }
                if (behavior.has("offlineSuggestLanguage")) {
                    RamblerEnhancementsSettings.writeLocalAsrSuggestLanguage(
                            context, behavior.optBoolean("offlineSuggestLanguage"));
                }
                if (behavior.has("offlineParagraphs")) {
                    RamblerEnhancementsSettings.writeLocalAsrParagraphs(
                            context, behavior.optBoolean("offlineParagraphs", true));
                }
                if (behavior.has("offlineMicSwipe")) {
                    RamblerEnhancementsSettings.writeLocalAsrMicSwipeEnabled(
                            context, behavior.optBoolean("offlineMicSwipe", true));
                }
                if (behavior.has("swapToolbarMicMenu")) {
                    RamblerEnhancementsSettings.writeSwapToolbarMicMenu(
                            context, behavior.optBoolean("swapToolbarMicMenu", false));
                    RamblerToolbarMicSwap.refresh(context);
                }
                if (behavior.has("autoLearnFixesEnabled")) {
                    RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(
                            context,
                            behavior.optBoolean(
                                    "autoLearnFixesEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_AUTO_LEARN_FIXES));
                }
                if (behavior.has("autoLearnToastEnabled")) {
                    RamblerEnhancementsSettings.writeAutoLearnToastEnabled(
                            context,
                            behavior.optBoolean(
                                    "autoLearnToastEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_AUTO_LEARN_TOAST));
                }
                restoredSections++;
            }

            // 3. Hands-free voice actions
            JSONObject voiceActions = root.optJSONObject("voiceActions");
            if (voiceActions != null) {
                if (voiceActions.has("voiceSendEnabled")) {
                    RamblerEnhancementsSettings.writeVoiceSendEnabled(
                            context, voiceActions.optBoolean("voiceSendEnabled", false));
                }
                if (voiceActions.has("voiceSendTriggers")) {
                    RamblerEnhancementsSettings.writeVoiceSendTriggers(
                            context, voiceActions.optString("voiceSendTriggers",
                                    RamblerEnhancementsSettings.DEFAULT_VOICE_SEND_TRIGGERS));
                }
                if (voiceActions.has("voiceSearchEnabled")) {
                    RamblerEnhancementsSettings.writeVoiceSearchEnabled(
                            context, voiceActions.optBoolean("voiceSearchEnabled", false));
                }
                if (voiceActions.has("voiceSearchTriggers")) {
                    RamblerEnhancementsSettings.writeVoiceSearchTriggers(
                            context, voiceActions.optString("voiceSearchTriggers",
                                    RamblerEnhancementsSettings.DEFAULT_VOICE_SEARCH_TRIGGERS));
                }
                if (voiceActions.has("searchStripTrailingPeriod")) {
                    RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(
                            context,
                            voiceActions.optBoolean(
                                    "searchStripTrailingPeriod",
                                    RamblerEnhancementsSettings.DEFAULT_SEARCH_STRIP_TRAILING_PERIOD));
                }
                if (voiceActions.has("autoSearchOnCommitEnabled")) {
                    RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(
                            context,
                            voiceActions.optBoolean(
                                    "autoSearchOnCommitEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_AUTO_SEARCH_ON_COMMIT));
                }
                JSONArray autoSearchAppsArr = voiceActions.optJSONArray("autoSearchApps");
                if (autoSearchAppsArr != null) {
                    List<String> apps = new ArrayList<String>(autoSearchAppsArr.length());
                    for (int i = 0; i < autoSearchAppsArr.length(); i++) {
                        String pkg = autoSearchAppsArr.optString(i, "").trim();
                        if (!pkg.isEmpty()) {
                            apps.add(pkg);
                        }
                    }
                    RamblerEnhancementsSettings.writeAutoSearchApps(context, apps);
                }
                restoredSections++;
            }

            // 4. Custom instructions & per-app rules
            JSONObject customInstr = root.optJSONObject("customInstructions");
            if (customInstr != null) {
                if (customInstr.has("defaultInstruction")) {
                    RamblerMuseStatsBridge.writeCustomInstruction(
                            context, customInstr.optString("defaultInstruction", ""));
                }
                JSONArray rulesArr = customInstr.optJSONArray("rules");
                if (rulesArr != null) {
                    RamblerCustomInstructionRules.writeRules(
                            context,
                            RamblerCustomInstructionRules.parseRulesJson(rulesArr.toString()));
                }
                JSONArray localeRulesArr = customInstr.optJSONArray("localeRules");
                if (localeRulesArr != null) {
                    RamblerCustomInstructionRules.writeLocaleRules(
                            context,
                            RamblerCustomInstructionRules.parseLocaleRulesJson(
                                    localeRulesArr.toString()));
                }
                JSONArray disabledArr = customInstr.optJSONArray("disabledApps");
                if (disabledArr != null) {
                    List<String> disabled = new ArrayList<String>(disabledArr.length());
                    for (int i = 0; i < disabledArr.length(); i++) {
                        String pkg = disabledArr.optString(i, "").trim();
                        if (!pkg.isEmpty()) {
                            disabled.add(pkg);
                        }
                    }
                    RamblerCustomInstructionRules.writeDisabledApps(context, disabled);
                }
                restoredSections++;
            }

            // 5. Snippets & Find/Replace rules
            JSONArray snippetsArr = root.optJSONArray("snippets");
            if (snippetsArr != null) {
                RamblerTextPipeline.writeSnippets(
                        context, RamblerTextPipeline.parseSnippetsJson(snippetsArr.toString()));
                restoredSections++;
            }
            JSONArray replaceArr = root.optJSONArray("replaceRules");
            if (replaceArr != null) {
                RamblerTextPipeline.writeReplaceRules(
                        context,
                        RamblerTextPipeline.parseReplaceRulesJson(replaceArr.toString()));
                restoredSections++;
            }
            JSONArray translationRulesArr = root.optJSONArray("translationRules");
            if (translationRulesArr != null) {
                RamblerPostDictationByok.writeTranslationRules(
                        context,
                        RamblerPostDictationByok.parseTranslationRulesJson(
                                translationRulesArr.toString()));
                restoredSections++;
            }
            JSONArray customPromptsArr = root.optJSONArray("customPrompts");
            if (customPromptsArr != null) {
                RamblerPostDictationByok.writeCustomPrompts(
                        context,
                        RamblerPostDictationByok.parseCustomPromptsJson(
                                customPromptsArr.toString()));
                restoredSections++;
            }
            JSONArray actionChipsArr = root.optJSONArray("postActionChips");
            if (actionChipsArr != null) {
                RamblerPostDictationByok.writeActionChips(
                        context,
                        RamblerPostDictationByok.parseActionChipsJson(
                                actionChipsArr.toString()));
                restoredSections++;
            }
            JSONArray templatesArr = root.optJSONArray("dynamicTemplates");
            if (templatesArr != null) {
                RamblerPostDictationByok.writeTemplates(
                        context,
                        RamblerPostDictationByok.parseTemplatesJson(templatesArr.toString()));
                restoredSections++;
            }
            JSONObject learnedObj = root.optJSONObject("learnedFixes");
            if (learnedObj != null) {
                JSONArray recArr = learnedObj.optJSONArray("records");
                if (recArr != null) {
                    RamblerLearnedFixes.writeRecords(
                            context, RamblerLearnedFixes.parseRecordsJson(recArr.toString()));
                }
                JSONArray disArr = learnedObj.optJSONArray("disabledIds");
                if (disArr != null) {
                    RamblerLearnedFixes.writeDisabledIds(
                            context, RamblerLearnedFixes.parseDisabledIdsJson(disArr.toString()));
                }
                restoredSections++;
            }

            // 5b. AI Write (Writing Tools V2) settings & saved prompts
            JSONObject writingToolsObj = root.optJSONObject("writingTools");
            if (writingToolsObj != null) {
                if (writingToolsObj.has("promptFixEnabled")) {
                    RamblerEnhancementsSettings.writeWritingToolsPromptFixEnabled(
                            context,
                            writingToolsObj.optBoolean(
                                    "promptFixEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_WRITING_TOOLS_PROMPT_FIX));
                }
                if (writingToolsObj.has("savedPromptsBarEnabled")) {
                    RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(
                            context,
                            writingToolsObj.optBoolean(
                                    "savedPromptsBarEnabled",
                                    RamblerEnhancementsSettings.DEFAULT_WRITING_TOOLS_SAVED_PROMPTS_BAR));
                }
                JSONArray savedPromptsArr = writingToolsObj.optJSONArray("savedPrompts");
                if (savedPromptsArr != null) {
                    RamblerWritingToolsPrompts.writePrompts(
                            context,
                            RamblerWritingToolsPrompts.parsePromptsJson(
                                    savedPromptsArr.toString()));
                }
                JSONArray hiddenStylesArr = writingToolsObj.optJSONArray("hiddenBuiltInStyles");
                if (hiddenStylesArr != null) {
                    RamblerWritingToolsPrompts.writeHiddenBuiltInStyles(
                            context,
                            RamblerWritingToolsPrompts.parseHiddenBuiltInStylesJson(
                                    hiddenStylesArr.toString()));
                }
                if (writingToolsObj.has("mainPanelPlacement")) {
                    RamblerWritingToolsPrompts.writeMainPanelPlacement(
                            context,
                            writingToolsObj.optString(
                                    "mainPanelPlacement",
                                    RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST));
                }
                if (writingToolsObj.has("byokBackup")) {
                    List<RamblerWritingToolsByokClient.BackupChoice> services =
                            new ArrayList<RamblerWritingToolsByokClient.BackupChoice>();
                    services.add(new RamblerWritingToolsByokClient.BackupChoice(
                            writingToolsObj.optString("byokBackup", ""),
                            writingToolsObj.optString("byokBackupModel", "")));
                    services.addAll(RamblerWritingToolsByokClient.parseBackups(
                            writingToolsObj.optString("byokMoreBackups", "")));
                    RamblerWritingToolsByokClient.writeBackups(context, services);
                }
                if (writingToolsObj.has("byokProvider")
                        || writingToolsObj.has("byokBaseUrl")
                        || writingToolsObj.has("byokModel")) {
                    RamblerWritingToolsByokClient.Config existingByok =
                            RamblerWritingToolsByokClient.readConfig(context);
                    RamblerWritingToolsByokClient.writeRestoredConfig(
                            context,
                            writingToolsObj.optString("byokProvider", existingByok.provider),
                            writingToolsObj.optString("byokBaseUrl", existingByok.baseUrl),
                            writingToolsObj.optString("byokModel", existingByok.model));
                }
                restoredSections++;
            }

            if (RamblerDictationStats.restoreFromBackup(context, root.optJSONObject("stats"))) {
                restoredSections++;
            }

            // 6. Voice dictionary words (best-effort merge when MUSE_STATS store is ready)
            int dictAdded = 0;
            boolean dictPending = false;
            JSONArray wordsArr = root.optJSONArray("voiceDictionaryWords");
            if (wordsArr != null && wordsArr.length() > 0) {
                LinkedHashSet<String> words = new LinkedHashSet<String>();
                for (int i = 0; i < wordsArr.length(); i++) {
                    String w = wordsArr.optString(i, "").trim();
                    if (!w.isEmpty()) {
                        words.add(w);
                    }
                }
                if (!words.isEmpty()) {
                    if (RamblerMuseStatsBridge.addWords(context, words)) {
                        dictAdded = words.size();
                    } else {
                        dictPending = true;
                    }
                }
            }

            RamblerFlagRuntime.refreshLiveFlags();

            String sectionsText = RamblerText.quantity(
                    context, R.plurals.rambler_backup_section_count, restoredSections);
            String summary;
            if (dictAdded > 0) {
                String wordsText = RamblerText.quantity(
                        context, R.plurals.rambler_backup_word_count, dictAdded);
                summary = RamblerText.format(
                        context, R.string.rambler_backup_restored_with_dict, sectionsText, wordsText);
            } else if (dictPending) {
                summary = RamblerText.format(
                        context, R.string.rambler_backup_restored_dict_pending, sectionsText);
            } else {
                summary = RamblerText.format(
                        context, R.string.rambler_backup_restored_summary, sectionsText);
            }
            RamblerLog.i("Backup", "import ok: schema=" + version);
            return new ImportResult(true, summary);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to import backup JSON", err);
            return new ImportResult(false, RamblerText.get(context, R.string.rambler_backup_invalid_json));
        }
    }
}
