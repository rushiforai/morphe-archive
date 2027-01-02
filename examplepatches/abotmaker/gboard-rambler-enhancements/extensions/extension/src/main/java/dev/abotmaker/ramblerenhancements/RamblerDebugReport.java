package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;

/**
 * Builds the plain-text report behind "Something not working?": setup, settings and recent events.
 * Always in English, because it is read by whoever fixes the bug.
 *
 * <p>Settings are listed one by one on purpose. A new setting stays out of the report until it is
 * added here, and anything the user typed may only appear as a count or "set / not set".</p>
 */
final class RamblerDebugReport {
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9._:/\\-]{1,80}");

    private RamblerDebugReport() {
    }

    static String build(Context context) {
        StringBuilder out = new StringBuilder("Rambler Enhancements problem report\n");
        setup(context, out);
        settings(context, out);
        content(context, out);
        List<String> events = RamblerLog.snapshot(context);
        out.append("\n## Recent events (").append(events.size()).append(", oldest first)\n");
        for (String event : events) {
            out.append(event).append('\n');
        }
        return out.toString();
    }

    private static void setup(Context context, StringBuilder out) {
        out.append("\n## Setup\n");
        line(out, "patch version", () -> BuildConfig.PATCH_VERSION);
        line(out, "phone", () -> Build.MANUFACTURER + " " + Build.MODEL);
        line(out, "android", () -> Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        line(out, "keyboard", () -> {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return context.getPackageName() + " " + info.versionName;
        });
        line(out, "keyboard language",
                () -> token(RamblerTinyAsrRuntime.resolveActiveLocaleTag(context)));
        line(out, "microphone permission", () -> yesNo(
                context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED));
        line(out, "free space", () -> context.getFilesDir().getUsableSpace() / 1_000_000L + " MB");
        line(out, "patched together with", () -> RamblerDynamicConfig.BASE_PACK);
        line(out, "fills in for GboardWu", () -> !RamblerBaseFeatures.hasGboardWu() ? "no"
                : "Rambler " + yesNo(RamblerBaseFeatures.leadsVoice(context))
                        + ", AI Rewrite " + yesNo(RamblerBaseFeatures.leadsRewrite(context)));
        line(out, "Rambler", () -> {
            Boolean on = RamblerBaseFeatures.isRamblerOn(context);
            return on == null ? "unknown" : on ? "on" : "off";
        });
        line(out, "features patched in", RamblerDebugReport::selectedFeatures);
        line(out, "hooks not resolved at patch time",
                () -> orNone(RamblerDynamicConfig.DEFAULTED_BINDINGS));
        line(out, "pause and resume hook", () -> found(RamblerDynamicConfig.FEATURE_PAUSE_RESUME));
        line(out, "rotation hook", () -> found(RamblerDynamicConfig.FEATURE_ROTATION_GRACE));
        line(out, "live preview hook", () -> found(RamblerDynamicConfig.FEATURE_LIVE_PREVIEW));
        line(out, "minimize button hook",
                () -> found(RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON));
        line(out, "minimize animation hook",
                () -> found(RamblerDynamicConfig.FEATURE_MINIMIZE_MOTION));
        if (RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            line(out, "offline mic button hook",
                    () -> found(RamblerDynamicConfig.LOCAL_MIC_BUTTON_HOOKED));
            line(out, "Google voice keyboard hook",
                    () -> found(RamblerDynamicConfig.VOICE_KEYBOARD_HOOKED));
            line(out, "Google voice keyboard launch hook",
                    () -> found(RamblerDynamicConfig.VOICE_KEYBOARD_LAUNCH_HOOKED));
            line(out, "mic icon hook", () -> found(RamblerDynamicConfig.MIC_ICON_HOOKED));
        }
        line(out, "custom prompt keyboard hook", () -> found(
                !RamblerDynamicConfig.IME_SET_INPUT_CONNECTION_PROVIDER_METHOD.isEmpty()));
    }

    private static void settings(Context c, StringBuilder out) {
        out.append("\n## Settings\n");
        line(out, "UI language", () -> RamblerEnhancementsSettings.readUiLanguage(c));
        if (RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            line(out, "online or offline", () -> RamblerEnhancementsSettings.readVoiceEngine(c));
            line(out, "offline languages downloaded",
                    () -> orNone(String.join(" ", RamblerTinyAsrModels.installedLanguageCodes(c))));
            line(out, "offline spoken language",
                    () -> RamblerEnhancementsSettings.readLocalAsrLanguage(c));
            line(out, "offline languages to switch between",
                    () -> orNone(String.join(" ", RamblerTinyAsrModels.spokenLanguages(c))));
            line(out, "offline language suggestion",
                    () -> yesNo(RamblerTinyAsrModels.suggestsLanguage(c)));
            line(out, "internet now", () -> yesNo(RamblerTinyAsrRuntime.isNetworkOnline(c))
                    + ", VPN " + (RamblerTinyAsrRuntime.isVpnActive(c) ? "on" : "off"));
        }

        flag(out, "use dictionary words", () -> RamblerEnhancementsSettings.readUseDictionaryWords(c));
        flag(out, "append only", () -> RamblerEnhancementsSettings.readAppendOnly(c));
        flag(out, "cursor editing", () -> RamblerEnhancementsSettings.readCursorEditingEnabled(c));
        flag(out, "reselect after edit", () -> RamblerEnhancementsSettings.readReselectAfterEditEnabled(c));
        flag(out, "smart cursor after edit", () -> RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(c));
        flag(out, "keep transcript on undo", () -> RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(c));
        flag(out, "strict name guard", () -> RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(c));
        flag(out, "dual stream arbitration", () -> RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(c));
        flag(out, "live transcription preview", () -> RamblerEnhancementsSettings.readLivePreviewEnabled(c));
        line(out, "live preview style", () -> RamblerEnhancementsSettings.readLivePreviewStyle(c));
        line(out, "live preview language", () -> RamblerEnhancementsSettings.readLivePreviewLanguageMode(c));
        flag(out, "live preview compact", () -> RamblerEnhancementsSettings.readLivePreviewCompact(c));
        flag(out, "live preview show while waiting", () -> RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(c));
        flag(out, "live preview badges", () -> RamblerEnhancementsSettings.readLivePreviewActiveBadges(c));
        flag(out, "app context", () -> RamblerEnhancementsSettings.readAppContextEnabled(c));
        flag(out, "auto retry", () -> RamblerEnhancementsSettings.readAutoParallelRetryEnabled(c));
        line(out, "max session seconds", () -> RamblerEnhancementsSettings.readMaxSessionSeconds(c));
        flag(out, "strip trailing period", () -> RamblerEnhancementsSettings.readStripTrailingPeriod(c));
        flag(out, "voice send", () -> RamblerEnhancementsSettings.readVoiceSendEnabled(c));
        flag(out, "voice search", () -> RamblerEnhancementsSettings.readVoiceSearchEnabled(c));
        flag(out, "strip period in search", () -> RamblerEnhancementsSettings.readSearchStripTrailingPeriod(c));
        flag(out, "auto search on commit", () -> RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(c));
        flag(out, "history", () -> RamblerEnhancementsSettings.readHistoryEnabled(c));
        flag(out, "stats", () -> RamblerEnhancementsSettings.readStatsEnabled(c));
        flag(out, "toolbar button", () -> RamblerEnhancementsSettings.readToolbarButtonEnabled(c));
        flag(out, "spacebar long press", () -> RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(c));
        line(out, "spacebar mode", () -> RamblerEnhancementsSettings.readSpacebarLongPressMode(c));
        flag(out, "spacebar gestures", () -> RamblerEnhancementsSettings.readSpacebarGesturesEnabled(c));
        flag(out, "pause and resume", () -> RamblerEnhancementsSettings.readPauseResumeEnabled(c));
        flag(out, "pause bar shows words", () -> RamblerEnhancementsSettings.readPauseTranscriptPeek(c));
        flag(out, "minimize keyboard button", () -> RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(c));
        flag(out, "survive rotation", () -> RamblerEnhancementsSettings.readSurviveScreenRotation(c));
        flag(out, "rescue detached transcript", () -> RamblerEnhancementsSettings.readRescueDetachedTranscript(c));
        flag(out, "haptics", () -> RamblerEnhancementsSettings.readDictationHapticsEnabled(c));
        flag(out, "sounds", () -> RamblerEnhancementsSettings.readDictationSoundsEnabled(c));
        line(out, "sound style", () -> RamblerEnhancementsSettings.readDictationSoundsStyle(c));
        line(out, "sound volume", () -> RamblerEnhancementsSettings.readDictationSoundsVolume(c));
        flag(out, "sounds on headphones only", () -> RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(c));
        flag(out, "auto learn fixes", () -> RamblerEnhancementsSettings.readAutoLearnFixesEnabled(c));
        flag(out, "auto learn toast", () -> RamblerEnhancementsSettings.readAutoLearnToastEnabled(c));
        flag(out, "auto sync contacts", () -> RamblerEnhancementsSettings.readAutoSyncContactsEnabled(c));
        flag(out, "AI Write prompt fix", () -> RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(c));
        flag(out, "AI Write saved prompts bar", () -> RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(c));
        line(out, "AI Write panel placement", () -> RamblerWritingToolsPrompts.readMainPanelPlacement(c));
        flag(out, "voice translation", () -> RamblerEnhancementsSettings.readVoiceTranslateEnabled(c));
        flag(out, "app rules in AI post-processing", () -> RamblerEnhancementsSettings.readByokApplyAppRulesEnabled(c));
        flag(out, "spoken prompt triggers", () -> RamblerEnhancementsSettings.readDynamicTemplatesEnabled(c));
        flag(out, "per app custom prompts", () -> RamblerEnhancementsSettings.readCustomPostPromptsEnabled(c));
        flag(out, "Quick Actions", () -> RamblerEnhancementsSettings.readPostActionChipsEnabled(c));
        line(out, "Quick Actions mode", () -> RamblerEnhancementsSettings.readPostActionChipsMode(c));
        line(out, "Quick Actions timeout seconds",
                () -> RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutSeconds(c));
        flag(out, "Quick Actions countdown", () -> RamblerEnhancementsSettings.readPostActionBarCountdown(c));

        line(out, "waveform", () -> {
            RamblerWaveformSettings.SettingsSnapshot w = RamblerWaveformSettings.snapshot(c);
            return "listening=" + w.getListeningStyle() + " processing=" + w.getProcessingStyle()
                    + " glow=" + w.getGlowLook() + " spacing=" + w.getDotSpacingDp()
                    + " intensity=" + w.getGlowIntensity() + " response=" + w.getVoiceResponse();
        });

        line(out, "own API key (BYOK)", () -> {
            RamblerWritingToolsByokClient.Config config = RamblerWritingToolsByokClient.readConfig(c);
            return (config.enabled ? "on" : "off")
                    + " provider=" + token(config.provider)
                    + " model=" + token(config.model)
                    + " key=" + set(config.apiKey)
                    + " server=" + server(config.baseUrl)
                    + " extraKeys=" + config.extraKeys.size()
                    + " backup=" + backups(config);
        });
    }

    private static String backups(RamblerWritingToolsByokClient.Config config) {
        if (config.backup == null) {
            return "none";
        }
        StringBuilder all = new StringBuilder();
        for (RamblerWritingToolsByokClient.Config next = config.backup;
                next != null; next = next.backup) {
            all.append(all.length() == 0 ? "" : ",")
                    .append(server(next.baseUrl)).append('/').append(token(next.model));
        }
        return all.toString();
    }

    private static void content(Context c, StringBuilder out) {
        out.append("\n## Your content (counts only)\n");
        line(out, "app rules", () -> size(RamblerCustomInstructionRules.readRules(c)));
        line(out, "language rules", () -> size(RamblerCustomInstructionRules.readLocaleRules(c)));
        line(out, "apps with rules disabled", () -> size(RamblerCustomInstructionRules.readDisabledApps(c)));
        line(out, "snippets", () -> size(RamblerTextPipeline.readSnippets(c)));
        line(out, "find and replace rules", () -> size(RamblerTextPipeline.readReplaceRules(c)));
        line(out, "history entries", () -> size(RamblerTextPipeline.readHistory(c)));
        line(out, "learned fixes", () -> size(RamblerLearnedFixes.readRecords(c)));
        line(out, "dictionary words", () -> size(RamblerMuseStatsBridge.readWords(c)));
        line(out, "synced contact names", () -> RamblerContactsRuntime.readSeededCount(c));
        line(out, "AI Write saved prompts", () -> size(RamblerWritingToolsPrompts.readPrompts(c)));
        line(out, "translation rules", () -> size(RamblerPostDictationByok.readTranslationRules(c)));
        line(out, "custom post prompts", () -> size(RamblerPostDictationByok.readCustomPrompts(c)));
        line(out, "spoken prompt templates", () -> size(RamblerPostDictationByok.readTemplates(c)));
        line(out, "Quick Actions chips", () -> size(RamblerPostDictationByok.readActionChips(c)));
        line(out, "auto search apps", () -> size(RamblerEnhancementsSettings.readAutoSearchApps(c)));
    }

    /** One failing reader must not cost the user the rest of the report. */
    private static void line(StringBuilder out, String label, Callable<Object> value) {
        String text;
        try {
            text = String.valueOf(value.call());
        } catch (Throwable error) {
            text = "unreadable (" + error.getClass().getSimpleName() + ")";
        }
        out.append(label).append(": ").append(RamblerLog.scrub(text)).append('\n');
    }

    private static void flag(StringBuilder out, String label, Callable<Boolean> value) {
        line(out, label, () -> value.call() ? "on" : "off");
    }

    private static String selectedFeatures() {
        StringBuilder names = new StringBuilder();
        feature(names, RamblerDynamicConfig.FEATURE_WAVEFORM, "waveform");
        feature(names, RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS, "custom-instructions");
        feature(names, RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, "dictionary");
        feature(names, RamblerDynamicConfig.FEATURE_CONTACT_NAMES, "contacts");
        feature(names, RamblerDynamicConfig.FEATURE_CURSOR_EDITING, "cursor-editing");
        feature(names, RamblerDynamicConfig.FEATURE_APP_CONTEXT, "app-context");
        feature(names, RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS, "productivity");
        feature(names, RamblerDynamicConfig.FEATURE_WRITING_TOOLS, "ai-write");
        feature(names, RamblerDynamicConfig.FEATURE_LOCAL_TINYASR, "local-tinyasr");
        return orNone(names.toString().trim());
    }

    private static void feature(StringBuilder names, boolean selected, String name) {
        if (selected) {
            names.append(name).append(' ');
        }
    }

    private static int size(Collection<?> items) {
        if (items == null) {
            throw new IllegalStateException("not ready");
        }
        return items.size();
    }

    private static String token(String value) {
        if (value == null || value.isEmpty()) {
            return "not set";
        }
        return TOKEN.matcher(value).matches() ? value : "custom";
    }

    /** Names the known services; any other address is the user's own and stays private. */
    private static String server(String url) {
        if (url == null || url.isEmpty()) {
            return "not set";
        }
        switch (url) {
            case RamblerWritingToolsByokClient.GROQ_BASE_URL:
                return "groq";
            case RamblerWritingToolsByokClient.DEFAULT_GEMINI_BASE_URL:
                return "google";
            case RamblerWritingToolsByokClient.OPENROUTER_BASE_URL:
                return "openrouter";
            case RamblerWritingToolsByokClient.DEFAULT_OPENAI_BASE_URL:
                return "openai";
            default:
                return "custom";
        }
    }

    private static String set(String value) {
        return value == null || value.isEmpty() ? "not set" : "set";
    }

    private static String yesNo(boolean value) {
        return value ? "yes" : "no";
    }

    private static String found(boolean hooked) {
        return hooked ? "found" : "not found";
    }

    private static String orNone(String value) {
        return value == null || value.isEmpty() ? "none" : value;
    }
}
