package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Post-dictation productivity pipeline for Gboard Rambler:
 * <ol>
 *   <li>Hands-Free Voice Send &amp; Search Suffixes (opt-in, strictly gated on the active field's
 *       {@link EditorInfo#imeOptions} action).</li>
 *   <li>Deterministic Voice Snippets (spoken trigger &rarr; exact literal expansion).</li>
 *   <li>Post-Dictation Find &amp; Replace (plain text or regex, optional case-sensitive and
 *       per-app scope) + global/per-app Strip Trailing Period.</li>
 *   <li>Local Dictation History (on-device 50-entry ring buffer).</li>
 * </ol>
 *
 * <p>Also tracks foreground {@link EditorInfo} on {@code AgenticDictationExtension.onActivateInternal}
 * so per-app behavior overrides (Append-only, App context, Strip trailing period) update live
 * before each dictation starts.</p>
 */
public final class RamblerTextPipeline {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_SNIPPETS_JSON = "pref_rambler_snippets_v1";
    public static final String PREF_KEY_REPLACE_RULES_JSON = "pref_rambler_replace_rules_v1";
    public static final String PREF_KEY_HISTORY_JSON = "pref_rambler_history_v1";
    public static final int MAX_HISTORY_ENTRIES = 50;
    private static final long DEDUP_HISTORY_WINDOW_MS = 2000L;
    private static final long IME_ACTION_POST_DELAY_MS = 35L;

    // Preserves abbreviations like "e.g.", "i.e.", "U.S.", "a.m.", "Mr.", "Dr.", "vs.", "etc."
    private static final Pattern DOTTED_ABBREVIATION =
            Pattern.compile("(?i)(?:^|[\\s(\\[\"'])(?:(?:[a-z]\\.){2,}|(?:mr|mrs|ms|dr|prof|jr|sr|st|vs|etc|fig|no)\\.)$");

    public static final class SnippetRule {
        public final String id;
        public final String trigger;
        public final String expansion;
        public final boolean enabled;

        public SnippetRule(String id, String trigger, String expansion, boolean enabled) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "snip_" + System.currentTimeMillis()
                    : id.trim();
            this.trigger = trigger == null ? "" : trigger.trim();
            this.expansion = expansion == null ? "" : expansion;
            this.enabled = enabled;
        }
    }

    public static final class ReplaceRule {
        public final String id;
        public final String find;
        public final String replace;
        public final boolean regex;
        public final boolean caseSensitive;
        public final List<String> packages;
        public final boolean enabled;

        public ReplaceRule(
                String id,
                String find,
                String replace,
                boolean regex,
                boolean caseSensitive,
                Collection<String> packages,
                boolean enabled) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "rep_" + System.currentTimeMillis()
                    : id.trim();
            this.find = find == null ? "" : find;
            this.replace = replace == null ? "" : replace;
            this.regex = regex;
            this.caseSensitive = caseSensitive;
            LinkedHashSet<String> cleaned = new LinkedHashSet<String>();
            if (packages != null) {
                for (String pkg : packages) {
                    if (pkg != null && !pkg.trim().isEmpty()) {
                        cleaned.add(pkg.trim());
                    }
                }
            }
            this.packages = Collections.unmodifiableList(new ArrayList<String>(cleaned));
            this.enabled = enabled;
        }

        public boolean appliesToPackage(String packageName) {
            if (packages.isEmpty()) {
                return true;
            }
            if (packageName == null || packageName.trim().isEmpty()) {
                return false;
            }
            return packages.contains(packageName.trim());
        }
    }

    public static final class HistoryEntry {
        public final String id;
        public final long timestampMs;
        public final String packageName;
        public final String text;

        public HistoryEntry(String id, long timestampMs, String packageName, String text) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "hist_" + timestampMs
                    : id.trim();
            this.timestampMs = timestampMs;
            this.packageName = packageName == null ? "" : packageName.trim();
            this.text = text == null ? "" : text;
        }
    }

    public static final class ProcessedCommit {
        public final String text;
        public final int imeActionToTrigger; // 0 = none, IME_ACTION_SEND (4), IME_ACTION_SEARCH (3)
        public final String textBeforeLearnedFixes;
        /** Spoken text after voice send/search suffix stripping, before snippet expansion. */
        public final String textBeforeSnippets;
        /** How many more words the snippets put in than the user said. */
        final int snippetWords;
        /** True when a send phrase was spoken in a text box that has no Send key. */
        public final boolean sendUnavailable;

        public ProcessedCommit(String text, int imeActionToTrigger) {
            this(text, imeActionToTrigger, text, text, 0, false);
        }

        public ProcessedCommit(String text, int imeActionToTrigger, String textBeforeLearnedFixes) {
            this(text, imeActionToTrigger, textBeforeLearnedFixes, text, 0, false);
        }

        ProcessedCommit(
                String text,
                int imeActionToTrigger,
                String textBeforeLearnedFixes,
                String textBeforeSnippets,
                int snippetWords,
                boolean sendUnavailable) {
            this.text = text == null ? "" : text;
            this.imeActionToTrigger = imeActionToTrigger;
            this.textBeforeLearnedFixes = textBeforeLearnedFixes == null ? this.text : textBeforeLearnedFixes;
            this.textBeforeSnippets = textBeforeSnippets == null ? this.text : textBeforeSnippets;
            this.snippetWords = snippetWords;
            this.sendUnavailable = sendUnavailable;
        }
    }

    interface ActionDispatcher {
        void dispatch(Object pcn, int imeAction);
    }

    private static final Object HISTORY_LOCK = new Object();
    /** How far around the cursor to read what is there already, to tell which words are new. */
    private static final int MAX_DIFF_REACH = 4096;

    private static volatile RamblerDictationDiff.Kind commitKind = RamblerDictationDiff.Kind.UNKNOWN;
    private static volatile EditorInfo activeEditorInfo;
    private static volatile Class<?> cachedExtClass;
    private static volatile Field cachedExtContextField;
    private static volatile Class<?> cachedPcnClass;
    private static volatile Method cachedPcnEditorInfoMethod;
    private static volatile Method cachedPcnPerformActionMethod;
    private static volatile ActionDispatcher actionDispatcherOverrideForTesting;
    private static volatile RamblerLearnedFixesTracker.ToastNotifier messageOverrideForTesting;

    private RamblerTextPipeline() {
    }

    static void clearForTesting() {
        commitKind = RamblerDictationDiff.Kind.UNKNOWN;
        activeEditorInfo = null;
        cachedExtClass = null;
        cachedExtContextField = null;
        cachedPcnClass = null;
        cachedPcnEditorInfoMethod = null;
        cachedPcnPerformActionMethod = null;
        actionDispatcherOverrideForTesting = null;
        messageOverrideForTesting = null;
    }

    static void setMessageForTesting(RamblerLearnedFixesTracker.ToastNotifier notifier) {
        messageOverrideForTesting = notifier;
    }

    static void setActionDispatcherForTesting(ActionDispatcher dispatcher) {
        actionDispatcherOverrideForTesting = dispatcher;
    }

    static EditorInfo getActiveEditorInfo() {
        return activeEditorInfo;
    }

    /**
     * Hook called at entry of {@code AgenticDictationExtension.onActivateInternal(EditorInfo)}
     * (via {@code invoke-static/range {p0 .. p1}}). Tracks the active {@link EditorInfo} and
     * refreshes per-app behavior flag overrides before dictation begins.
     */
    public static void onExtensionActivate(Object agenticExtension, EditorInfo editorInfo) {
        try {
            if (RamblerPostDictationByok.isCustomPromptInputActive()) {
                return;
            }
            activeEditorInfo = editorInfo;
            Context ctx = extractContext(agenticExtension);
            if (ctx == null) {
                ctx = RamblerFlagRuntime.resolveContext();
            }
            String pkg = editorInfo == null ? null : editorInfo.packageName;
            RamblerFlagRuntime.onActivePackageChanged(ctx, pkg);
            RamblerLearnedFixesTracker.onFieldChanged(ctx, editorInfo);
            RamblerPostDictationByok.onFieldChanged(editorInfo);
            RamblerPauseResumeRuntime.onFieldChanged();
        } catch (Throwable throwable) {
            logWarningSafely("onExtensionActivate hook failed", throwable);
        }
    }

    /**
     * Hook called right before {@link #processCommitText}, with Gboard's own answer to whether it
     * only inserts new words. Left out by the patch if this Gboard doesn't have it.
     */
    public static void noteCommitKind(int appended) {
        commitKind = appended != 0
                ? RamblerDictationDiff.Kind.APPENDED
                : RamblerDictationDiff.Kind.REPLACED;
    }

    /**
     * Hook called inside {@code AgenticDictationExtension}'s dictation commit method right after
     * {@code pcn.beginBatchEdit()} and before BOTH direct-append and diff-edit branches.
     * Always returns a non-null {@link String} (or the original string if unchanged/disabled).
     */
    public static String processCommitText(Object pcn, String rawText) {
        RamblerDictationDiff.Kind kind = commitKind;
        commitKind = RamblerDictationDiff.Kind.UNKNOWN;
        if (rawText == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return rawText;
        }
        try {
            Context ctx = RamblerFlagRuntime.resolveContext();
            if (ctx == null) {
                return rawText;
            }
            boolean hasPendingJoin = RamblerPauseResumeRuntime.hasPendingJoinSegments();
            EditorInfo editorInfo = resolveEditorInfo(pcn);
            boolean sensitive = RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo);
            boolean appendOnly = RamblerFlagRuntime.isAppendOnlyEnabled();
            boolean needAnchors = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(ctx) && !sensitive;
            if (hasPendingJoin && kind == RamblerDictationDiff.Kind.APPENDED) {
                // Gboard only answered for the last part, not for the ones before the pause.
                kind = RamblerDictationDiff.Kind.UNKNOWN;
            }
            boolean needDiffContext = !appendOnly && !sensitive
                    && kind != RamblerDictationDiff.Kind.APPENDED
                    && RamblerEnhancementsSettings.readStatsEnabled(ctx);

            RamblerLearnedFixesTracker.SurroundingText preSurrounding = null;
            if (pcn != null && (hasPendingJoin || needAnchors || needDiffContext)) {
                int reach = RamblerLearnedFixesTracker.ANCHOR_LENGTH;
                if (kind == RamblerDictationDiff.Kind.REPLACED && needDiffContext) {
                    reach = MAX_DIFF_REACH;
                } else if (needDiffContext) {
                    reach = Math.max(reach, Math.min(MAX_DIFF_REACH, rawText.length() + 64));
                }
                preSurrounding = RamblerLearnedFixesTracker.readSurroundingBeforeCommit(pcn, reach);
            }

            long priorSpeakingMs = 0L;
            boolean fromPausedBar = false;
            if (hasPendingJoin) {
                // Counting words must not change what is inserted, so this stays as short as it
                // is without stats.
                String beforeCursor = preSurrounding == null ? null : preSurrounding.before;
                if (beforeCursor != null
                        && beforeCursor.length() > RamblerLearnedFixesTracker.ANCHOR_LENGTH) {
                    beforeCursor = beforeCursor.substring(
                            beforeCursor.length() - RamblerLearnedFixesTracker.ANCHOR_LENGTH);
                }
                RamblerPauseResumeRuntime.JoinResult joinResult =
                        RamblerPauseResumeRuntime.consumeJoinWithFinal(rawText, beforeCursor);
                rawText = joinResult.text;
                priorSpeakingMs = joinResult.priorSpeakingMs;
                fromPausedBar = joinResult.fromPausedBar;
            }
            if (RamblerPostDictationByok.isCustomPromptInputActive()) {
                RamblerDictationStats.consumeSessionTimestamps();
                return rawText;
            }
            String packageName = editorInfo != null
                    ? editorInfo.packageName
                    : RamblerFlagRuntime.getActivePackageName();

            RamblerLearnedFixesTracker.SurroundingText preAnchors = needAnchors ? preSurrounding : null;

            ProcessedCommit result = transformText(ctx, rawText, editorInfo, packageName);

            RamblerLog.i("Dictation", "commit: in=" + rawText.length()
                    + " out=" + result.text.length() + " pkg=" + packageName
                    + " imeAction=" + result.imeActionToTrigger);

            String statsText = result.textBeforeSnippets;
            boolean edit = false;
            if (needDiffContext && preSurrounding != null) {
                RamblerDictationDiff.Result diff = RamblerDictationDiff.compare(
                        statsText, preSurrounding.before, preSurrounding.selected,
                        preSurrounding.after, kind);
                statsText = diff.newWords;
                // With parts from before a pause it is a dictation, wherever they went.
                edit = diff.edit && !hasPendingJoin;
            }
            RamblerDictationStats.onDictationCommitted(
                    ctx, result.text, statsText, result.snippetWords, edit,
                    priorSpeakingMs, fromPausedBar);

            if (RamblerEnhancementsSettings.readHistoryEnabled(ctx)
                    && !RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)) {
                String trimmed = result.text.trim();
                if (!trimmed.isEmpty()) {
                    recordHistory(ctx, packageName, trimmed, System.currentTimeMillis());
                }
            }

            RamblerLearnedFixesTracker.onDictationCommitted(
                    ctx,
                    editorInfo,
                    result.textBeforeLearnedFixes,
                    result.text,
                    preAnchors,
                    result.imeActionToTrigger != 0);

            boolean deferredByByok = RamblerPostDictationByok.maybeRunAsync(
                    ctx,
                    pcn,
                    editorInfo,
                    packageName,
                    result.text,
                    result.imeActionToTrigger);
            if (!deferredByByok && result.imeActionToTrigger != 0 && pcn != null) {
                dispatchImeAction(pcn, result.imeActionToTrigger);
            }
            if (result.sendUnavailable) {
                showSendUnavailable(ctx);
            }
            return result.text;
        } catch (Throwable throwable) {
            logWarningSafely("processCommitText failed; preserving stock text", throwable);
            return rawText;
        }
    }

    /**
     * Commits text produced by the local TinyASR engine directly through Android's
     * {@link InputConnection}, running the full post-dictation productivity pipeline (voice
     * send/search, snippets, find &amp; replace, strip trailing period, stats, history, learned
     * fixes, and BYOK Quick Actions / translation). Without the Productivity Tools patch none of
     * that has a settings page, so the words go in as they are and nothing is kept.
     */
    public static boolean commitFromLocalAsr(
            Context context, InputConnection ic, EditorInfo editorInfo, String rawText) {
        return commitFromLocalAsr(context, ic, editorInfo, rawText, null, 0L, 0L);
    }

    /** @param take the recording, to offer the text in the user's other languages, or null */
    static boolean commitFromLocalAsr(
            Context context, InputConnection ic, EditorInfo editorInfo, String rawText,
            RamblerTinyAsrTake take) {
        return commitFromLocalAsr(context, ic, editorInfo, rawText, take, 0L, 0L);
    }

    /** @param take the recording, to offer the text in the user's other languages, or null */
    static boolean commitFromLocalAsr(
            Context context, InputConnection ic, EditorInfo editorInfo, String rawText,
            RamblerTinyAsrTake take, long speakingMs, long waitMs) {
        if (context == null || ic == null || rawText == null || rawText.trim().isEmpty()) {
            return false;
        }
        rawText = fitToField(rawText, editorInfo);
        final boolean tools = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        // Outside the try: false makes the caller keep the words, so they would go in twice.
        boolean committed = false;
        try {
            String packageName = editorInfo != null
                    ? editorInfo.packageName
                    : RamblerFlagRuntime.getActivePackageName();

            RamblerLearnedFixesTracker.SurroundingText preAnchors = null;
            if (tools && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)
                    && !RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)) {
                preAnchors = RamblerLearnedFixesTracker.readAnchorsBeforeCommit(ic);
            }

            ProcessedCommit result = tools
                    ? transformText(context, rawText, editorInfo, packageName)
                    : new ProcessedCommit(rawText, 0);

            CharSequence before = null;
            CharSequence after = null;
            try {
                before = ic.getTextBeforeCursor(1, 0);
                after = ic.getTextAfterCursor(1, 0);
            } catch (Throwable ignored) {
            }
            CharSequence adjusted = RamblerFlagRuntime.adjustAppendSpacing(before, after, result.text);
            String textToCommit = adjusted != null ? adjusted.toString() : result.text;

            ic.beginBatchEdit();
            try {
                try {
                    ic.finishComposingText();
                } catch (Throwable ignored) {
                }
                committed = ic.commitText(textToCommit, 1);
            } finally {
                try {
                    ic.endBatchEdit();
                } catch (Throwable ignored) {
                }
            }

            if (!committed) {
                return false;
            }
            RamblerLog.i("Dictation", "local-commit: in=" + rawText.length()
                    + " out=" + result.text.length() + " pkg=" + packageName
                    + " imeAction=" + result.imeActionToTrigger);
            if (!tools) {
                RamblerPostDictationByok.offerLanguages(
                        context, ic, editorInfo, packageName, result.text, take, false);
                return true;
            }

            RamblerDictationStats.onLocalDictationCommitted(
                    context, result.text, result.textBeforeSnippets, result.snippetWords,
                    speakingMs, waitMs);

            if (RamblerEnhancementsSettings.readHistoryEnabled(context)
                    && !RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)) {
                String trimmed = result.text.trim();
                if (!trimmed.isEmpty()) {
                    recordHistory(context, packageName, trimmed, System.currentTimeMillis());
                }
            }

            RamblerLearnedFixesTracker.onDictationCommitted(
                    context,
                    editorInfo,
                    result.textBeforeLearnedFixes,
                    result.text,
                    preAnchors,
                    result.imeActionToTrigger != 0);

            boolean deferredByByok = RamblerPostDictationByok.maybeRunAsync(
                    context,
                    ic,
                    editorInfo,
                    packageName,
                    result.text,
                    result.imeActionToTrigger);
            if (result.imeActionToTrigger == 0) {
                if (take != null) {
                    take.setSpoken(RamblerTinyAsrTake.FIRST, result);
                }
                RamblerPostDictationByok.offerLanguages(
                        context, ic, editorInfo, packageName, result.text, take, deferredByByok);
            } else if (!deferredByByok) {
                dispatchImeAction(ic, result.imeActionToTrigger);
            }
            if (result.sendUnavailable) {
                showSendUnavailable(context);
            }
            return true;
        } catch (Throwable throwable) {
            logWarningSafely("commitFromLocalAsr failed", throwable);
            return committed;
        }
    }

    public static ProcessedCommit transformText(
            Context context, String rawText, EditorInfo editorInfo, String packageName) {
        if (rawText == null || context == null) {
            return new ProcessedCommit(rawText == null ? "" : rawText, 0);
        }
        String text = rawText;
        int matchedAction = 0;
        boolean sendUnavailable = false;

        // 1. Hands-free Voice Send / Search suffix detection (strictly gated on EditorInfo action).
        int supportedAction = supportedDirectAction(editorInfo);
        if (supportedAction == EditorInfo.IME_ACTION_SEND
                && RamblerEnhancementsSettings.readVoiceSendEnabled(context)) {
            List<String> triggers = parseTriggerPhrases(
                    RamblerEnhancementsSettings.readVoiceSendTriggers(context));
            String stripped = stripMatchingSuffix(text, triggers);
            if (stripped != null) {
                text = stripped;
                matchedAction = EditorInfo.IME_ACTION_SEND;
            }
        } else if (supportedAction == EditorInfo.IME_ACTION_SEARCH
                && RamblerEnhancementsSettings.readVoiceSearchEnabled(context)) {
            List<String> triggers = parseTriggerPhrases(
                    RamblerEnhancementsSettings.readVoiceSearchTriggers(context));
            String stripped = stripMatchingSuffix(text, triggers);
            if (stripped != null) {
                text = stripped;
                matchedAction = EditorInfo.IME_ACTION_SEARCH;
            }
        } else if (supportedAction == 0
                && editorInfo != null
                && !isSearchBarField(editorInfo)
                && !RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)
                && RamblerEnhancementsSettings.readVoiceSendEnabled(context)) {
            List<String> triggers = parseTriggerPhrases(
                    RamblerEnhancementsSettings.readVoiceSendTriggers(context));
            String stripped = stripMatchingSuffix(text, triggers);
            if (stripped != null) {
                // The phrase leaves the text only when it is a sentence of its own after other
                // text. "Please check it and send it" is a normal sentence and stays as it is.
                boolean ownSentence = endsSentence(stripped);
                sendUnavailable = ownSentence || stripped.isEmpty() || isAfterComma(text, stripped);
                if (ownSentence) {
                    text = stripped;
                }
            }
        }

        // 2. Deterministic Voice Snippets (longest trigger first, literal replacement).
        String textBeforeSnippets = text;
        if (!text.isEmpty()) {
            text = applySnippets(text, readSnippets(context));
        }
        int snippetWords = text.equals(textBeforeSnippets)
                ? 0
                : Math.max(0, RamblerDictationStats.countWords(text)
                        - RamblerDictationStats.countWords(textBeforeSnippets));

        // 3. Post-dictation Find & Replace (plain or regex, global or per-app).
        List<ReplaceRule> replaceRules = readReplaceRules(context);
        if (!text.isEmpty()) {
            text = applyReplaceRules(text, packageName, replaceRules);
        }

        // 3.5. Auto-learned fixes (run after explicit Find & Replace so manual rules always win).
        String textBeforeLearnedFixes = text;
        if (!text.isEmpty() && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
            List<RamblerLearnedFixes.FixRecord> activeFixes =
                    RamblerLearnedFixes.readActiveFixes(context);
            if (!activeFixes.isEmpty()) {
                LinkedHashSet<String> manualFindKeys = new LinkedHashSet<String>();
                for (ReplaceRule rule : replaceRules) {
                    if (rule != null
                            && rule.enabled
                            && !rule.regex
                            && !rule.find.isEmpty()
                            && rule.appliesToPackage(packageName)) {
                        String key = RamblerLearnedFixes.phraseKey(rule.find);
                        if (!key.isEmpty()) {
                            manualFindKeys.add(key);
                        }
                    }
                }
                text = RamblerLearnedFixes.apply(activeFixes, text, manualFindKeys);
            }
        }

        // 4. Optional Strip Trailing Period (per-app override > global toggle > search-bar auto-strip).
        if (!text.isEmpty() && shouldStripTrailingPeriod(context, editorInfo, packageName)) {
            text = stripTrailingPeriod(text);
        }

        // 5. Optional Auto-Search on commit strictly inside user-selected apps (Search bars &
        //    browser URI Go bars only; never fires on empty text or if a suffix already matched).
        if (matchedAction == 0
                && !text.trim().isEmpty()
                && RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context)
                && RamblerEnhancementsSettings.isAutoSearchAppSelected(context, packageName)) {
            int searchBarAction = supportedSearchBarAction(editorInfo);
            if (searchBarAction != 0) {
                matchedAction = searchBarAction;
            }
        }

        return new ProcessedCommit(
                text, matchedAction, textBeforeLearnedFixes, textBeforeSnippets, snippetWords,
                sendUnavailable);
    }

    /**
     * Paragraphs only where the app says that it takes several lines. Elsewhere a line break can
     * look odd, or count as Enter as it does in a terminal.
     */
    static String fitToField(String text, EditorInfo editorInfo) {
        int type = editorInfo == null ? 0 : editorInfo.inputType;
        return (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                && (type & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                ? text : withoutLineBreaks(text);
    }

    static String withoutLineBreaks(String text) {
        if (text == null || text.indexOf('\n') < 0) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        for (String line : text.split("\n")) {
            // Chinese and Japanese have no spaces between sentences.
            if (!line.trim().isEmpty()) {
                out.append(RamblerFlagRuntime.adjustAppendSpacing(out, null, line.trim()));
            }
        }
        return out.toString();
    }

    private static boolean endsSentence(String text) {
        return !text.isEmpty()
                && ".!?\u2026\u3002\uFF01\uFF1F".indexOf(text.charAt(text.length() - 1)) >= 0;
    }

    /** True when a comma or similar pause, not only a space, separates the phrase from the text. */
    private static boolean isAfterComma(String text, String prefix) {
        for (int i = prefix.length(); i < text.length(); i++) {
            char c = text.charAt(i);
            if (",;:-\u2014\uFF0C\n".indexOf(c) >= 0) {
                return true;
            }
            if (!Character.isWhitespace(c)) {
                return false;
            }
        }
        return false;
    }

    private static void showSendUnavailable(Context context) {
        String message = RamblerText.get(context, R.string.rambler_prod_toast_send_unavailable);
        RamblerLearnedFixesTracker.ToastNotifier override = messageOverrideForTesting;
        if (override != null) {
            override.showToast(context, message);
        } else {
            RamblerKeyboardMessage.show(context, message);
        }
    }

    public static boolean shouldStripTrailingPeriod(Context context, String packageName) {
        return shouldStripTrailingPeriod(context, null, packageName);
    }

    public static boolean shouldStripTrailingPeriod(
            Context context, EditorInfo editorInfo, String packageName) {
        if (context == null) {
            return false;
        }
        if (packageName != null && !packageName.trim().isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides overrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(context, packageName);
            if (overrides.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_ON) {
                return true;
            }
            if (overrides.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_OFF) {
                return false;
            }
        }
        if (RamblerEnhancementsSettings.readStripTrailingPeriod(context)) {
            return true;
        }
        return RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context)
                && isSearchBarField(editorInfo);
    }

    /**
     * Returns {@link EditorInfo#IME_ACTION_SEARCH} for Search bars, or
     * {@link EditorInfo#IME_ACTION_GO} for single-line browser address/search Omniboxes
     * ({@link InputType#TYPE_CLASS_TEXT} + {@link InputType#TYPE_TEXT_VARIATION_URI}) when the
     * field allows enter actions (no {@link EditorInfo#IME_FLAG_NO_ENTER_ACTION}).
     * Returns {@code 0} for ordinary form inputs, password/email/numeric fields, and multi-line boxes.
     */
    public static int supportedSearchBarAction(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return 0;
        }
        int opts = editorInfo.imeOptions;
        if ((opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return 0;
        }
        int action = opts & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEARCH) {
            return EditorInfo.IME_ACTION_SEARCH;
        }
        if (action == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(editorInfo)) {
            return EditorInfo.IME_ACTION_GO;
        }
        return 0;
    }

    /**
     * Returns {@code true} when {@code editorInfo} represents a Search bar
     * ({@link EditorInfo#IME_ACTION_SEARCH}) or a single-line browser URI/Omnibox bar
     * ({@link EditorInfo#IME_ACTION_GO} + {@link InputType#TYPE_TEXT_VARIATION_URI}).
     */
    public static boolean isSearchBarField(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        int action = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEARCH) {
            return true;
        }
        return action == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(editorInfo);
    }

    private static boolean isBrowserUriSearchBar(EditorInfo editorInfo) {
        int inputType = editorInfo.inputType;
        if ((inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        if ((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                || (inputType & InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) != 0) {
            return false;
        }
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        return variation == InputType.TYPE_TEXT_VARIATION_URI;
    }

    /**
     * Returns {@link EditorInfo#IME_ACTION_SEND} or {@link EditorInfo#IME_ACTION_SEARCH} only when
     * the field explicitly supports that action and does NOT disable enter actions via
     * {@link EditorInfo#IME_FLAG_NO_ENTER_ACTION}. Returns {@code 0} otherwise.
     */
    public static int supportedDirectAction(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return 0;
        }
        int opts = editorInfo.imeOptions;
        if ((opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return 0;
        }
        int action = opts & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEND || action == EditorInfo.IME_ACTION_SEARCH) {
            return action;
        }
        return 0;
    }

    public static List<String> parseTriggerPhrases(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> seen = new LinkedHashSet<String>();
        String[] parts = raw.split("[,\\r\\n;]+");
        for (String part : parts) {
            String normalized = part.trim().replaceAll("\\s+", " ");
            if (!normalized.isEmpty()) {
                seen.add(normalized);
            }
        }
        List<String> list = new ArrayList<String>(seen);
        Collections.sort(list, (a, b) -> Integer.compare(b.length(), a.length()));
        return list;
    }

    /**
     * If {@code text} ends with any trigger phrase (case-insensitive, with optional trailing
     * punctuation like "." or "!" and a word boundary before the trigger), returns the cleaned
     * text with the trigger and its preceding separator removed. Returns {@code null} if no
     * trigger matched.
     */
    public static String stripMatchingSuffix(String text, List<String> triggers) {
        if (text == null || text.trim().isEmpty() || triggers == null || triggers.isEmpty()) {
            return null;
        }
        for (String trigger : triggers) {
            if (trigger == null || trigger.trim().isEmpty()) {
                continue;
            }
            // Allow flexible internal whitespace inside multi-word triggers.
            String[] words = trigger.trim().split("\\s+");
            StringBuilder regex = new StringBuilder("(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u3002\\uFF0C\\uFF01\\uFF1F]))");
            for (int i = 0; i < words.length; i++) {
                if (i > 0) {
                    regex.append("[\\s\\-]+");
                }
                regex.append(Pattern.quote(words[i]));
            }
            regex.append("[\\s.!?,;\\u2026\\u3002\\uFF01\\uFF1F]*$");

            Pattern pattern = Pattern.compile(regex.toString());
            Matcher matcher = pattern.matcher(text);
            if (!matcher.find()) {
                continue;
            }
            int cut = matcher.start();
            String prefix = text.substring(0, cut);
            // Strip trailing separators immediately before the spoken trigger (", hit send",
            // " - hit send", "; hit send", whitespace), while keeping sentence punctuation
            // like "Are you free? Hit send" -> "Are you free?".
            prefix = prefix.replaceAll("[\\s,;:\\-\\u2014\\uFF0C]+$", "");
            return prefix;
        }
        return null;
    }

    public static String applySnippets(String text, List<SnippetRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) {
            return text;
        }
        List<SnippetRule> active = new ArrayList<SnippetRule>();
        for (SnippetRule rule : rules) {
            if (rule != null && rule.enabled && !rule.trigger.isEmpty()) {
                active.add(rule);
            }
        }
        if (active.isEmpty()) {
            return text;
        }
        Collections.sort(active, (a, b) -> Integer.compare(b.trigger.length(), a.trigger.length()));
        String current = text;
        for (SnippetRule rule : active) {
            String trigger = rule.trigger;
            StringBuilder regex = new StringBuilder("(?iu)");
            if (Character.isLetterOrDigit(trigger.charAt(0))) {
                regex.append("(?<![\\p{L}\\p{N}_])");
            }
            String[] words = trigger.split("\\s+");
            for (int i = 0; i < words.length; i++) {
                if (i > 0) {
                    regex.append("\\s+");
                }
                regex.append(Pattern.quote(words[i]));
            }
            if (Character.isLetterOrDigit(trigger.charAt(trigger.length() - 1))) {
                regex.append("(?![\\p{L}\\p{N}_])");
            }
            try {
                Pattern pattern = Pattern.compile(regex.toString());
                current = pattern.matcher(current)
                        .replaceAll(Matcher.quoteReplacement(rule.expansion));
            } catch (Throwable ignored) {
                // Skip invalid snippet pattern safely.
            }
        }
        return current;
    }

    public static String applyReplaceRules(
            String text, String packageName, List<ReplaceRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) {
            return text;
        }
        String current = text;
        for (ReplaceRule rule : rules) {
            if (rule == null || !rule.enabled || rule.find.isEmpty()) {
                continue;
            }
            if (!rule.appliesToPackage(packageName)) {
                continue;
            }
            try {
                int flags = rule.caseSensitive ? 0 : (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                if (rule.regex) {
                    Pattern p = Pattern.compile(rule.find, flags);
                    current = p.matcher(current).replaceAll(rule.replace);
                } else {
                    Pattern p = Pattern.compile(Pattern.quote(rule.find), flags);
                    current = p.matcher(current)
                            .replaceAll(Matcher.quoteReplacement(rule.replace));
                }
            } catch (Throwable ignored) {
                // Invalid regex or backreference must never crash Gboard.
            }
        }
        return current;
    }

    /**
     * Strips a single trailing sentence-ending period ({@code .}, CJK {@code 。} / {@code ．} /
     * {@code ｡}, Devanagari danda {@code ।}, or Urdu full stop {@code ۔}) while preserving
     * ellipses ({@code "..."} / {@code "…"} / {@code "……"}), repeated or standalone period marks
     * ({@code ".."}, {@code "。。"}, {@code "."}, {@code "。"}), ASCII dotted abbreviations
     * ({@code "e.g."}, {@code "U.S."}, {@code "Dr."}, {@code "etc."}), and any trailing whitespace
     * outside the sentence.
     */
    public static String stripTrailingPeriod(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        int end = text.length();
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) {
            end--;
        }
        if (end <= 0) {
            return text;
        }
        char last = text.charAt(end - 1);
        if (!isTrailingPeriodChar(last)) {
            return text;
        }
        // Preserve ellipses ("..", "...", "。。") and standalone "." / "。"
        if (end == 1 || isTrailingPeriodChar(text.charAt(end - 2))) {
            return text;
        }
        String core = text.substring(0, end);
        if (last == '.' && DOTTED_ABBREVIATION.matcher(core).find()) {
            return text;
        }
        return core.substring(0, end - 1) + text.substring(end);
    }

    private static boolean isTrailingPeriodChar(char ch) {
        return ch == '.'
                || ch == '\u3002' // Ideographic full stop (Chinese / Japanese: 。)
                || ch == '\uFF0E' // Fullwidth full stop (．)
                || ch == '\uFF61' // Halfwidth ideographic full stop (｡)
                || ch == '\u0964' // Devanagari danda (Hindi / Marathi / Bengali: ।)
                || ch == '\u06D4'; // Arabic/Urdu full stop (۔)
    }

    // ---- Snippets persistence ----

    public static List<SnippetRule> readSnippets(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        return parseSnippetsJson(prefs.getString(PREF_KEY_SNIPPETS_JSON, null));
    }

    public static boolean writeSnippets(Context context, List<SnippetRule> rules) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(PREF_KEY_SNIPPETS_JSON, serializeSnippetsJson(rules))
                .commit();
    }

    public static boolean upsertSnippet(Context context, SnippetRule rule) {
        if (context == null || rule == null) {
            return false;
        }
        List<SnippetRule> list = new ArrayList<SnippetRule>(readSnippets(context));
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (rule.id.equals(list.get(i).id)) {
                list.set(i, rule);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(rule);
        }
        return writeSnippets(context, list);
    }

    public static boolean deleteSnippet(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        List<SnippetRule> list = new ArrayList<SnippetRule>(readSnippets(context));
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
                removed = true;
            }
        }
        return removed && writeSnippets(context, list);
    }

    static List<SnippetRule> parseSnippetsJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<SnippetRule> out = new ArrayList<SnippetRule>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String id = obj.optString("id", "snip_" + i);
                String trigger = obj.optString("trigger", "");
                String expansion = obj.optString("expansion", "");
                boolean enabled = obj.optBoolean("enabled", true);
                if (!trigger.trim().isEmpty()) {
                    out.add(new SnippetRule(id, trigger, expansion, enabled));
                }
            }
            return out;
        } catch (Throwable err) {
            logWarningSafely("Failed to parse snippets JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeSnippetsJson(List<SnippetRule> rules) {
        JSONArray array = new JSONArray();
        if (rules != null) {
            for (SnippetRule rule : rules) {
                if (rule == null || rule.trigger.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", rule.id);
                    obj.put("trigger", rule.trigger);
                    obj.put("expansion", rule.expansion);
                    obj.put("enabled", rule.enabled);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }

    // ---- Find & Replace persistence ----

    public static List<ReplaceRule> readReplaceRules(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        return parseReplaceRulesJson(prefs.getString(PREF_KEY_REPLACE_RULES_JSON, null));
    }

    public static boolean writeReplaceRules(Context context, List<ReplaceRule> rules) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(PREF_KEY_REPLACE_RULES_JSON, serializeReplaceRulesJson(rules))
                .commit();
    }

    public static boolean upsertReplaceRule(Context context, ReplaceRule rule) {
        if (context == null || rule == null) {
            return false;
        }
        List<ReplaceRule> list = new ArrayList<ReplaceRule>(readReplaceRules(context));
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (rule.id.equals(list.get(i).id)) {
                list.set(i, rule);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(rule);
        }
        return writeReplaceRules(context, list);
    }

    public static boolean deleteReplaceRule(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        List<ReplaceRule> list = new ArrayList<ReplaceRule>(readReplaceRules(context));
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
                removed = true;
            }
        }
        return removed && writeReplaceRules(context, list);
    }

    static List<ReplaceRule> parseReplaceRulesJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<ReplaceRule> out = new ArrayList<ReplaceRule>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String id = obj.optString("id", "rep_" + i);
                String find = obj.optString("find", "");
                String replace = obj.optString("replace", "");
                boolean regex = obj.optBoolean("regex", false);
                boolean caseSensitive = obj.optBoolean("caseSensitive", false);
                boolean enabled = obj.optBoolean("enabled", true);
                List<String> pkgs = new ArrayList<String>();
                JSONArray pkgArray = obj.optJSONArray("packages");
                if (pkgArray != null) {
                    for (int j = 0; j < pkgArray.length(); j++) {
                        String pkg = pkgArray.optString(j, "");
                        if (!pkg.trim().isEmpty()) {
                            pkgs.add(pkg.trim());
                        }
                    }
                }
                if (!find.isEmpty()) {
                    out.add(new ReplaceRule(id, find, replace, regex, caseSensitive, pkgs, enabled));
                }
            }
            return out;
        } catch (Throwable err) {
            logWarningSafely("Failed to parse replace rules JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeReplaceRulesJson(List<ReplaceRule> rules) {
        JSONArray array = new JSONArray();
        if (rules != null) {
            for (ReplaceRule rule : rules) {
                if (rule == null || rule.find.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", rule.id);
                    obj.put("find", rule.find);
                    obj.put("replace", rule.replace);
                    obj.put("regex", rule.regex);
                    obj.put("caseSensitive", rule.caseSensitive);
                    obj.put("enabled", rule.enabled);
                    if (!rule.packages.isEmpty()) {
                        JSONArray pkgArray = new JSONArray();
                        for (String pkg : rule.packages) {
                            pkgArray.put(pkg);
                        }
                        obj.put("packages", pkgArray);
                    }
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }

    // ---- Local Dictation History persistence ----

    public static List<HistoryEntry> readHistory(Context context) {
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return Collections.emptyList();
            }
            return parseHistoryJson(prefs.getString(PREF_KEY_HISTORY_JSON, null));
        }
    }

    public static boolean recordHistory(
            Context context, String packageName, String text, long timestampMs) {
        if (context == null || text == null || text.trim().isEmpty()) {
            return false;
        }
        String trimmed = text.trim();
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            List<HistoryEntry> list = new ArrayList<HistoryEntry>(
                    parseHistoryJson(prefs.getString(PREF_KEY_HISTORY_JSON, null)));
            if (!list.isEmpty()) {
                HistoryEntry latest = list.get(0);
                if (trimmed.equals(latest.text)
                        && Math.abs(timestampMs - latest.timestampMs) <= DEDUP_HISTORY_WINDOW_MS) {
                    return true;
                }
            }
            String id = "hist_" + timestampMs + "_" + list.size();
            list.add(0, new HistoryEntry(id, timestampMs, packageName, trimmed));
            while (list.size() > MAX_HISTORY_ENTRIES) {
                list.remove(list.size() - 1);
            }
            return prefs.edit()
                    .putString(PREF_KEY_HISTORY_JSON, serializeHistoryJson(list))
                    .commit();
        }
    }

    /** The user had a dictation written down again, so the first try doesn't belong there. */
    static void replaceInHistory(Context context, String from, String to) {
        if (from == null || to == null || to.trim().isEmpty()) {
            return;
        }
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return;
            }
            List<HistoryEntry> list = new ArrayList<HistoryEntry>(
                    parseHistoryJson(prefs.getString(PREF_KEY_HISTORY_JSON, null)));
            HistoryEntry latest = list.isEmpty() ? null : list.get(0);
            if (latest != null && latest.text.equals(from.trim())) {
                list.set(0, new HistoryEntry(
                        latest.id, latest.timestampMs, latest.packageName, to.trim()));
                prefs.edit().putString(PREF_KEY_HISTORY_JSON, serializeHistoryJson(list)).commit();
            }
        }
    }

    public static boolean deleteHistoryEntry(Context context, String entryId) {
        if (context == null || entryId == null) {
            return false;
        }
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            List<HistoryEntry> list = new ArrayList<HistoryEntry>(
                    parseHistoryJson(prefs.getString(PREF_KEY_HISTORY_JSON, null)));
            boolean removed = false;
            for (int i = list.size() - 1; i >= 0; i--) {
                if (entryId.equals(list.get(i).id)) {
                    list.remove(i);
                    removed = true;
                }
            }
            return removed && prefs.edit()
                    .putString(PREF_KEY_HISTORY_JSON, serializeHistoryJson(list))
                    .commit();
        }
    }

    public static boolean restoreHistoryEntry(
            Context context, HistoryEntry entry, int preferredIndex) {
        if (context == null || entry == null || entry.text == null || entry.text.trim().isEmpty()) {
            return false;
        }
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            List<HistoryEntry> list = new ArrayList<HistoryEntry>(
                    parseHistoryJson(prefs.getString(PREF_KEY_HISTORY_JSON, null)));
            for (int i = list.size() - 1; i >= 0; i--) {
                if (entry.id.equals(list.get(i).id)) {
                    list.remove(i);
                }
            }
            int insertAt = Math.max(0, Math.min(preferredIndex, list.size()));
            list.add(insertAt, entry);
            while (list.size() > MAX_HISTORY_ENTRIES) {
                list.remove(list.size() - 1);
            }
            return prefs.edit()
                    .putString(PREF_KEY_HISTORY_JSON, serializeHistoryJson(list))
                    .commit();
        }
    }

    public static boolean clearHistory(Context context) {
        if (context == null) {
            return false;
        }
        synchronized (HISTORY_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            return prefs != null && prefs.edit().remove(PREF_KEY_HISTORY_JSON).commit();
        }
    }

    static List<HistoryEntry> parseHistoryJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<HistoryEntry> out = new ArrayList<HistoryEntry>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String text = obj.optString("text", "");
                if (text.trim().isEmpty()) {
                    continue;
                }
                long ts = obj.optLong("timestampMs", 0L);
                String id = obj.optString("id", "hist_" + ts + "_" + i);
                String pkg = obj.optString("packageName", "");
                out.add(new HistoryEntry(id, ts, pkg, text));
            }
            return out;
        } catch (Throwable err) {
            logWarningSafely("Failed to parse history JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeHistoryJson(List<HistoryEntry> entries) {
        JSONArray array = new JSONArray();
        if (entries != null) {
            for (HistoryEntry entry : entries) {
                if (entry == null || entry.text.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", entry.id);
                    obj.put("timestampMs", entry.timestampMs);
                    obj.put("packageName", entry.packageName);
                    obj.put("text", entry.text);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }

    // ---- Reflection helpers for EditorInfo & performEditorAction ----

    private static void dispatchImeAction(Object pcn, int imeAction) {
        ActionDispatcher override = actionDispatcherOverrideForTesting;
        if (override != null) {
            override.dispatch(pcn, imeAction);
            return;
        }
        Runnable task = () -> invokePerformEditorAction(pcn, imeAction);
        try {
            new Handler(Looper.getMainLooper()).postDelayed(task, IME_ACTION_POST_DELAY_MS);
        } catch (Throwable ignored) {
            task.run();
        }
    }

    static boolean invokePerformEditorAction(Object pcn, int imeAction) {
        if (pcn == null || imeAction == 0) {
            return false;
        }
        if (pcn instanceof InputConnection ic) {
            try {
                boolean ok = ic.performEditorAction(imeAction);
                logInfoSafely("Hands-free voice action triggered (IC): imeAction=" + imeAction);
                return ok;
            } catch (Throwable err) {
                logWarningSafely("Failed to invoke InputConnection.performEditorAction(" + imeAction + ")", err);
                return false;
            }
        }
        try {
            ensurePcnMethods(pcn.getClass());
            Method perform = cachedPcnPerformActionMethod;
            if (perform == null) {
                return false;
            }
            perform.invoke(pcn, Integer.valueOf(imeAction));
            logInfoSafely("Hands-free voice action triggered: imeAction=" + imeAction);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to invoke performEditorAction(" + imeAction + ")", err);
            return false;
        }
    }

    static EditorInfo activeEditorInfoOrNull() {
        return activeEditorInfo;
    }

    static void rememberActiveEditorInfo(EditorInfo editorInfo) {
        if (editorInfo != null) {
            activeEditorInfo = editorInfo;
        }
    }

    private static EditorInfo resolveEditorInfo(Object pcn) {
        if (pcn != null) {
            try {
                ensurePcnMethods(pcn.getClass());
                Method getter = cachedPcnEditorInfoMethod;
                if (getter != null) {
                    Object res = getter.invoke(pcn);
                    if (res instanceof EditorInfo) {
                        if (!RamblerPostDictationByok.isCustomPromptInputActive()) {
                            activeEditorInfo = (EditorInfo) res;
                        }
                        return (EditorInfo) res;
                    }
                }
            } catch (Throwable ignored) {
                // Fall back to cached EditorInfo from onActivateInternal.
            }
        }
        return activeEditorInfo;
    }

    private static void ensurePcnMethods(Class<?> pcnClass) {
        if (cachedPcnClass == pcnClass
                && (cachedPcnEditorInfoMethod != null || cachedPcnPerformActionMethod != null)) {
            return;
        }
        Method editorGetter = null;
        String preferredGetter = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        if (preferredGetter != null && !preferredGetter.isEmpty()) {
            try {
                Method m = pcnClass.getMethod(preferredGetter);
                if (m.getReturnType() == EditorInfo.class) {
                    m.setAccessible(true);
                    editorGetter = m;
                }
            } catch (Throwable ignored) {
                // Scan below.
            }
        }
        if (editorGetter == null) {
            for (Method m : pcnClass.getMethods()) {
                if (!Modifier.isStatic(m.getModifiers())
                        && m.getParameterTypes().length == 0
                        && m.getReturnType() == EditorInfo.class) {
                    m.setAccessible(true);
                    editorGetter = m;
                    break;
                }
            }
        }

        Method performMethod = null;
        String preferredPerform = RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD;
        if (preferredPerform != null && !preferredPerform.isEmpty()) {
            try {
                Method m = pcnClass.getMethod(preferredPerform, int.class);
                if (m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    performMethod = m;
                }
            } catch (Throwable ignored) {
                // Not found under preferred name.
            }
        }
        cachedPcnEditorInfoMethod = editorGetter;
        cachedPcnPerformActionMethod = performMethod;
        cachedPcnClass = pcnClass;
    }

    private static Context extractContext(Object ext) {
        if (ext == null) {
            return null;
        }
        try {
            Class<?> cls = ext.getClass();
            Field field = cachedExtContextField;
            if (cachedExtClass != cls || field == null) {
                field = findContextField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
                cachedExtContextField = field;
                cachedExtClass = cls;
            }
            if (field != null) {
                Object val = field.get(ext);
                if (val instanceof Context) {
                    return (Context) val;
                }
            }
        } catch (Throwable ignored) {
            // Fall back to Application context.
        }
        return null;
    }

    private static Field findContextField(Class<?> owner, String preferredName) {
        if (preferredName != null && !preferredName.isEmpty()) {
            Class<?> cursor = owner;
            while (cursor != null && cursor != Object.class) {
                try {
                    Field f = cursor.getDeclaredField(preferredName);
                    if (!Modifier.isStatic(f.getModifiers())
                            && Context.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        return f;
                    }
                } catch (NoSuchFieldException ignored) {
                    // Check superclass.
                }
                cursor = cursor.getSuperclass();
            }
        }
        Class<?> cursor = owner;
        while (cursor != null && cursor != Object.class) {
            for (Field f : cursor.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())
                        && Context.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            cursor = cursor.getSuperclass();
        }
        return null;
    }

    public static String formatDurationLabel(int seconds) {
        return formatDurationLabel(null, seconds);
    }

    public static String formatDurationLabel(Context context, int seconds) {
        if (seconds <= 0) {
            return RamblerText.get(context, R.string.rambler_duration_gboard_default);
        }
        if (seconds % 60 == 0) {
            int mins = seconds / 60;
            return RamblerText.quantity(context, R.plurals.rambler_duration_minutes, mins, mins);
        }
        return RamblerText.quantity(context, R.plurals.rambler_duration_seconds, seconds, seconds);
    }

    public static String formatDurationBadge(int seconds) {
        return formatDurationBadge(null, seconds);
    }

    public static String formatDurationBadge(Context context, int seconds) {
        if (seconds <= 0) {
            return RamblerText.get(context, R.string.rambler_duration_default);
        }
        if (seconds % 60 == 0) {
            return RamblerText.format(context, R.string.rambler_duration_badge_min, seconds / 60);
        }
        return RamblerText.format(context, R.string.rambler_duration_badge_sec, seconds);
    }

    private static void logInfoSafely(String message) {
        try {
            RamblerLog.i(TAG, message);
        } catch (Throwable ignored) {
            // Never propagate logging errors.
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            RamblerLog.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate logging errors.
        }
    }
}
