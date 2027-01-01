/*
 * Rambler Bangla - Native Gboard suggestion-strip Strip 2.0 runtime.
 */
package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.mainHandler;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.Toast;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Feeds personalized Strip 2.0 candidates straight into Gboard's native suggestion strip while
 * keeping password, incognito, numeric/PIN, and uninitialized sessions strictly fail-closed. */
public final class RamblerAtMentionStripRuntime {
    private static final int TEXT_LOOKBACK = 256, MAX_CANDIDATES = 10, MAX_SESSION_LEARNED_KEYS = 1024;
    static final int KEYCODE_SELECT_TEXT_CANDIDATE = -10002, KEYCODE_DELETE_CANDIDATE = -10031;
    private static final long KEYBOARD_SHIFT_CLEAR_MASK = 0x60000000063L, KEYBOARD_SHIFT_MANUAL_MASK = 0x41L,
            KEYBOARD_CAPS_LOCK_MASK = 0x60000000000L, KEYBOARD_SHIFT_LOCK_MASK = 0x3L;
    private static final long SUGGESTION_UNDO_WINDOW_MS = 15_000L, SETTINGS_READ_CACHE_TTL_MS = 1_000L;
    private static final String CASE_NATIVE_KEY_PREFIX = "case-native|";
    private static final Object MISSING_FIELD = new Object();

    static class NativeMentionTag {
        final String token, commitText, shortcutTrigger, rawExpansionTemplate, aiTone;
        final boolean emailDomainContext, isShortcut, noTrailingSpace, stripCase, pinned,
                isDynamicMacro, isTranslationUndo, isSmartReply, isContextSuggestion, isAiRewriteUndo;
        final int stripCaseLeftLen, stripCaseRightLen, stripCaseMode, contextDeleteCount;

        NativeMentionTag(String token, boolean emailDomainContext) { this(token, emailDomainContext, false, null, emailDomainContext); }
        NativeMentionTag(String token, boolean emailDomainContext, boolean isShortcut, String shortcutTrigger, boolean noTrailingSpace) {
            this(token, token, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, false, null, 0, false, false, false, null);
        }
        NativeMentionTag(String token, String commitText, boolean emailDomainContext, boolean isShortcut, String shortcutTrigger,
                boolean noTrailingSpace, boolean stripCase, int stripCaseLeftLen, int stripCaseRightLen, int stripCaseMode,
                boolean pinned, boolean isDynamicMacro, boolean isTranslationUndo, String rawExpansionTemplate,
                int contextDeleteCount, boolean isSmartReply, boolean isContextSuggestion, boolean isAiRewriteUndo, String aiTone) {
            this.token = token; this.commitText = commitText != null ? commitText : token;
            this.emailDomainContext = emailDomainContext; this.isShortcut = isShortcut;
            this.shortcutTrigger = shortcutTrigger; this.noTrailingSpace = noTrailingSpace;
            this.stripCase = stripCase; this.stripCaseLeftLen = stripCaseLeftLen;
            this.stripCaseRightLen = stripCaseRightLen; this.stripCaseMode = stripCaseMode;
            this.pinned = pinned; this.isDynamicMacro = isDynamicMacro;
            this.isTranslationUndo = isTranslationUndo; this.rawExpansionTemplate = rawExpansionTemplate;
            this.contextDeleteCount = Math.max(0, contextDeleteCount);
            this.isSmartReply = isSmartReply; this.isContextSuggestion = isContextSuggestion;
            this.isAiRewriteUndo = isAiRewriteUndo; this.aiTone = aiTone;
        }
        static NativeMentionTag translationUndo() { return new NativeMentionTag("rambler_translation_undo", "Undo translation", false, false, null, true, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, true, null, 0, false, false, false, null); }
        static NativeMentionTag aiRewriteUndo() { return new NativeMentionTag("rambler_ai_rewrite_undo", "Undo rewrite", false, false, null, true, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, false, null, 0, false, false, true, null); }
        static NativeMentionTag smartReply(String label, String commitText, String tone) { return new NativeMentionTag(label, commitText, false, false, null, true, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, false, null, 0, true, false, false, tone); }
        static NativeMentionTag contextSuggestion(String word, int deleteCount) { return contextSuggestion(word, word, deleteCount); }
        static NativeMentionTag contextSuggestion(String label, String commitText, int deleteCount) { return new NativeMentionTag(label, commitText, false, false, null, false, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, false, null, deleteCount, false, true, false, null); }
        static NativeMentionTag stripCase(String text, int leftLen, int rightLen) { return stripCase(text, leftLen, rightLen, RamblerSwiftKeyStripCase.CASE_NONE); }
        static NativeMentionTag stripCase(String text, int leftLen, int rightLen, int stripCaseMode) { return new NativeMentionTag(text, text, false, false, null, true, true, leftLen, rightLen, stripCaseMode, false, false, false, null, 0, false, false, false, null); }
        static NativeMentionTag entry(String token, boolean emailDomainContext, boolean noTrailingSpace, boolean pinned) { return new NativeMentionTag(token, token, emailDomainContext, false, null, noTrailingSpace, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, pinned, false, false, null, 0, false, false, false, null); }
        static NativeMentionTag slashSnippet(String trigger, String expandedValue, String rawTemplate, boolean pinned, boolean noTrailingSpace) { return new NativeMentionTag(trigger, expandedValue, false, false, null, noTrailingSpace, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, pinned, false, false, rawTemplate, 0, false, false, false, null); }
        static NativeMentionTag dynamicMacro(String trigger, String evaluatedValue) { return new NativeMentionTag(trigger, evaluatedValue, false, false, null, false, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, true, false, null, 0, false, false, false, null); }
        static NativeMentionTag shortcut(String expansion, String trigger, boolean noTrailingSpace, boolean pinned) { return new NativeMentionTag(expansion, expansion, false, true, trigger, noTrailingSpace, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, pinned, false, false, null, 0, false, false, false, null); }
    }

    /** English completions only append the missing suffix; never carry the editor's typed prefix. */
    private static final class EnglishPhraseTag extends NativeMentionTag {
        EnglishPhraseTag(RamblerBanglaContextSuggester.ContextSuggestion phrase) {
            super(phrase.label, phrase.commitText.substring(phrase.deleteCount), false, false, null,
                    false, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, false, null,
                    0, false, true, false, null);
        }
    }

    static final class ResolvedCandidates {
        final String renderKey;
        final int deleteCount;
        final List<CandidateSpec> specs;
        ResolvedCandidates(String k, int dc, List<CandidateSpec> s) { renderKey = k; deleteCount = dc; specs = s; }
    }

    static final class CandidateSpec {
        final String text;
        final NativeMentionTag tag;
        final boolean deletable;
        CandidateSpec(String t, NativeMentionTag tg, boolean d) { text = t; tag = tg; deletable = d; }
    }

    private static final class GboardStripSnapshot {
        final List<Object> originals;
        final Object bestCandidate;
        final boolean hasMore, hasUppercase;
        final int leftLen, rightLen;
        final String contextKey;
        GboardStripSnapshot(List<Object> orig, Object best, boolean more, int l, int r, String ck, boolean upper) {
            originals = orig; bestCandidate = best; hasMore = more; leftLen = l; rightLen = r; contextKey = ck; hasUppercase = upper;
        }
    }

    private static final class PendingSuggestionUndo {
        final String originalText, committedText;
        final long createdAtMs;
        volatile int settledCursor = -1;
        PendingSuggestionUndo(String o, String c, long ts) { originalText = o == null ? "" : o; committedText = c == null ? "" : c; createdAtMs = ts; }
    }

    static final class PendingAiRewriteUndo {
        final String originalText, rewrittenText;
        final long createdAtMs;
        PendingAiRewriteUndo(String o, String r, long ts) { originalText = o == null ? "" : o; rewrittenText = r == null ? "" : r; createdAtMs = ts; }
    }

    private static final class MonoField {
        volatile Class<?> owner;
        volatile Field field;
        Field resolvePublic(Class<?> cls, String name) throws NoSuchFieldException {
            if (owner == cls && field != null) return field;
            Field f = cls.getField(name);
            field = f; owner = cls; return f;
        }
        Field resolveDeclared(Class<?> cls, Predicate<Field> pred) {
            if (owner == cls) return field;
            Field f = findDeclaredField(cls, pred);
            field = f; owner = cls; return f;
        }
        void clear() { owner = null; field = null; }
    }

    private static final Object LOCK = new Object();
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<Object> activeInputBundle = new WeakReference<>(null);
    private static boolean noLearnSession = true, noSuggestSession = true, phoneFieldSession, emailFieldSession;
    private static boolean nativeSuggestionsActive, refreshScheduled, refreshInProgress, refreshPendingRerun;
    private static volatile boolean gboardHasNativeCandidates, pendingStripCaseRender, stripCaseRenderApplied;
    private static String lastNativeRenderKey, pendingToken;
    private static GboardStripSnapshot activeStripSnapshot;
    private static volatile PendingSuggestionUndo pendingSuggestionUndo;
    private static volatile RamblerVoiceTranslateRuntime.PendingTranslationUndo activeTranslationUndo;
    private static volatile PendingAiRewriteUndo activeAiRewriteUndo;
    private static volatile boolean triggeringNativeStripUpdate;
    private static volatile String undoArmedBeforeTail;
    private static volatile String armedStripCaseContextKey;
    private static volatile long swiftKeyStripCacheReadMs;
    private static volatile boolean cachedSwiftKeyStripOrQuickPredict, swiftKeyReflectionProbed;
    private static final ConcurrentHashMap<Class<?>, Object> DELEGATE_BUNDLE_FIELDS = new ConcurrentHashMap<>();
    private static final Set<String> sessionLearnedKeys = new LinkedHashSet<>(), sessionObservedStyleSentences = new LinkedHashSet<>();
    private static int pendingBeforeLen = -1;
    private static volatile int latestSelectionStart = -1;

    private static final Runnable COALESCED_REFRESH_RUNNABLE = () -> {
        InputMethodService service;
        synchronized (LOCK) { refreshScheduled = false; service = activeService.get(); }
        if (service != null) runCoalescedRefreshOnMain(service);
    };

    private static volatile NativeBridgeHandles cachedHandles;
    private static volatile ClassLoader cachedFailedHandlesLoader;
    private static volatile String cachedFailedCandidateClass, cachedFailedBuilderClass;
    private static volatile Method cachedSwiftKeyReadEnabled, cachedSwiftKeyReadTypingStats, cachedSwiftKeyReadAutoSpace,
            cachedSwiftKeyOnSuggestionAccepted, cachedSwiftKeyReadShiftCase, cachedSwiftKeyReadQuickPredict,
            cachedSwiftKeyNoteNativeSuggestion, cachedSwiftKeyNoteStripCommit, cachedSwiftKeyNoteStripCommitAnchored;
    private static final MonoField SLOT_EVT_KEY_DATA = new MonoField(), SLOT_KEY_CODE = new MonoField(),
            SLOT_KEY_PAYLOAD = new MonoField(), SLOT_WRAPPER_CAND = new MonoField();
    private static volatile Method cachedTextCandidatesUpdatedMethod, cachedImeActiveBundleMethod;
    private static volatile Class<?> cachedTextCandidatesUpdatedOwner, cachedImeActiveBundleOwner;

    private RamblerAtMentionStripRuntime() {}

    private static void resetSessionStateLocked(boolean noLearn, boolean noSuggest, boolean phone,
            boolean email, boolean clearService, boolean clearLearned) {
        if (clearService) { activeService.clear(); activeInputBundle.clear(); }
        noLearnSession = noLearn; noSuggestSession = noSuggest; phoneFieldSession = phone; emailFieldSession = email;
        nativeSuggestionsActive = false; gboardHasNativeCandidates = false; pendingStripCaseRender = false;
        stripCaseRenderApplied = false; lastNativeRenderKey = null; activeStripSnapshot = null;
        if (clearLearned) { sessionLearnedKeys.clear(); sessionObservedStyleSentences.clear(); latestSelectionStart = -1; }
        clearPendingLocked();
        cancelScheduledRefresh();
        refreshScheduled = false; refreshPendingRerun = false;
    }

    private static void clearCaseRenderKeyLocked() {
        if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith(CASE_NATIVE_KEY_PREFIX)) clearActiveStripLocked(false);
    }

    private static void resetStripCaseOnSessionBoundary() {
        pendingSuggestionUndo = null; activeTranslationUndo = null; activeAiRewriteUndo = null; undoArmedBeforeTail = null;
        RamblerVoiceTranslateRuntime.clearPendingUndo();
        armedStripCaseContextKey = null; clearStripCaseState();
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        RamblerSwiftKeyStripCase.resetSessionState();
    }

    static void resetStripCaseForTesting() { resetSessionForTesting(); RamblerSwiftKeyStripCase.resetForTesting(); }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            Context fieldCtx = receiver instanceof Context ctx ? ctx : null;
            RamblerVoiceOrbLanguageBridge.onGboardInputViewStarted(fieldCtx);
            RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(fieldCtx);
            RamblerLearnedFixesTracker.onFieldChanged(fieldCtx, info);
            RamblerVoiceOrbRuntime.onInputViewStarted(receiver, info);
            if (receiver instanceof InputMethodService ims) {
                RamblerOfflineVoiceController.onInputViewStarted(ims);
                RamblerStandardWaveformHost.onInputViewStarted(ims);
                RamblerVoiceTranslateStripOverlay.onInputViewStarted(ims);
                RamblerLiveThemesRuntime.onInputViewStarted(ims);
            }
            activeTranslationUndo = null; activeAiRewriteUndo = null; undoArmedBeforeTail = null;
            RamblerVoiceTranslateRuntime.clearPendingUndo();
            RamblerRowSwipeRuntime.onInputSessionChanged();
            RamblerTextPipeline.scheduleIdleBanglaPreload(fieldCtx);
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(receiver instanceof InputMethodService service)) return;
            flushPendingToken(service);
            boolean noLearn = shouldDisableLearning(info), noSuggest = shouldDisableSuggestions(info);
            boolean phoneField = isPhoneInputField(info), emailField = !noSuggest && !phoneField && isEmailInputField(info);
            synchronized (LOCK) {
                if (activeService.get() != service) activeService = new WeakReference<>(service);
                resetSessionStateLocked(noLearn, noSuggest, phoneField, emailField, false, true);
            }
            resetStripCaseOnSessionBoundary();
            if (!noSuggest && !phoneField && RamblerBanglaAiSettings.readSmartRepliesEnabled(service)) {
                scheduleCoalescedRefresh(service);
            }
        } catch (Throwable ignored) {}
    }

    public static void onInputViewFinished(Object receiver) {
        try {
            RamblerLearnedFixesTracker.finishTracking(); RamblerOfflineVoiceController.onInputViewFinished();
            RamblerStandardWaveformHost.onInputViewFinished();
            RamblerVoiceTranslateStripOverlay.onInputViewFinished();
            RamblerVoiceTranslateSheet.dismiss(); RamblerBanglaAiSheet.dismiss();
            activeTranslationUndo = null; activeAiRewriteUndo = null; undoArmedBeforeTail = null;
            RamblerVoiceTranslateRuntime.clearPendingUndo();
            RamblerVoiceOrbRuntime.onInputViewFinished(); RamblerRowSwipeRuntime.onInputSessionChanged();
            RamblerLiveThemesRuntime.onInputViewFinished();
            RamblerTextPipeline.cancelPendingBanglaPreload();
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) return;
            flushPendingToken(receiver instanceof InputMethodService ims ? ims : getActiveService());
            synchronized (LOCK) { resetSessionStateLocked(true, true, false, false, false, false); }
            resetStripCaseOnSessionBoundary();
        } catch (Throwable ignored) {}
    }

    public static void onSelectionUpdated(Object receiver, View inputView, int selectionStart, int selectionEnd) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(receiver instanceof InputMethodService service)) return;
            boolean collapsed = selectionStart >= 0 && selectionStart == selectionEnd;
            boolean selectedTranslation = !collapsed && selectionStart >= 0 && selectionEnd >= 0 && hasSelectedTranslation(service);
            PendingSuggestionUndo undo = pendingSuggestionUndo;
            if (undo != null) {
                if (!collapsed || (undo.settledCursor >= 0 && selectionStart != undo.settledCursor)) pendingSuggestionUndo = null;
                else if (undo.settledCursor < 0 && (SystemClock.uptimeMillis() - undo.createdAtMs) > 250L) undo.settledCursor = selectionStart;
            }
            boolean shouldClearStrip, shouldStop = false, clearShiftCase = false;
            synchronized (LOCK) {
                if (activeService.get() != service) activeService = new WeakReference<>(service);
                if (!collapsed) {
                    clearPendingLocked(); activeStripSnapshot = null;
                    clearShiftCase = RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE;
                }
                shouldClearStrip = (noSuggestSession || !collapsed) && clearActiveStripLocked(true);
                shouldStop = noSuggestSession || !collapsed;
            }
            if (!collapsed) {
                if (selectedTranslation) activeAiRewriteUndo = null;
                else dismissActiveUndoChips(service, false);
                armedStripCaseContextKey = null; RamblerSwiftKeyStripRecase.setHasMutations(false);
                if (clearShiftCase) RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
            }
            if (shouldStop || !isStripFeatureActive(service)) {
                if (!shouldStop) synchronized (LOCK) { shouldClearStrip = clearActiveStripLocked(true); }
                if (shouldClearStrip || selectedTranslation) postToMain(() -> triggerNativeStripUpdate(service, selectedTranslation));
                return;
            }
            latestSelectionStart = selectionStart;
            scheduleCoalescedRefresh(service);
        } catch (Throwable ignored) {}
    }

    private static boolean clearActiveStripLocked(boolean cancelRefresh) {
        boolean was = nativeSuggestionsActive;
        nativeSuggestionsActive = false; lastNativeRenderKey = null;
        if (cancelRefresh) { cancelScheduledRefresh(); refreshScheduled = false; refreshPendingRerun = false; }
        return was;
    }

    public static void onInputWindowHidden() {
        try {
            flushPendingToken(getActiveService());
            synchronized (LOCK) { resetSessionStateLocked(true, true, false, false, true, true); }
            resetStripCaseOnSessionBoundary();
        } catch (Throwable ignored) {
        } finally {
            RamblerBanglaAiSheet.dismiss(); activeTranslationUndo = null; activeAiRewriteUndo = null; undoArmedBeforeTail = null;
            RamblerVoiceTranslateRuntime.clearPendingUndo();
            RamblerOfflineVoiceController.cancelActive(); RamblerTextPipeline.clearActiveEditorInfo();
            RamblerLearnedFixesTracker.onKeyboardHidden(); RamblerVoiceOrbRuntime.onInputWindowHidden();
            RamblerLiveThemesRuntime.onInputWindowHidden();
            RamblerRowSwipeRuntime.onInputSessionChanged();
        }
    }

    public static boolean onTextCandidatesUpdated(Object inputBundle, boolean hasCandidates) {
        try {
            if (RamblerRidmikImeRuntime.hasActiveStripCandidates()) return hasCandidates;
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || inputBundle == null) return hasCandidates;
            InputMethodService service;
            boolean noSuggest, stripRender = pendingStripCaseRender;
            boolean selfTrigger = triggeringNativeStripUpdate;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get(); noSuggest = noSuggestSession;
                if (!stripRender) {
                    gboardHasNativeCandidates = hasCandidates;
                    if (!hasCandidates) { activeStripSnapshot = null; RamblerSwiftKeyStripRecase.setHasMutations(false); }
                }
            }
            if (!stripRender && !selfTrigger && hasCandidates && (activeTranslationUndo != null || activeAiRewriteUndo != null)
                    && !hasSelectedTranslation(service)) {
                dismissActiveUndoChips(service, false);
            }
            if (stripRender || hasCandidates || noSuggest || service == null || !isStripFeatureActive(service)) return hasCandidates;
            return hasActiveSuggestionsNow(service);
        } catch (Throwable ignored) { return hasCandidates; }
    }

    /** Hooked onto Gboard's {@code IImeDelegate.appendTextCandidates(List, Candidate, boolean)}. */
    public static boolean onNativeAppendTextCandidates(Object delegate, List<?> candidates, Object bestCandidate, boolean hasMore) {
        try {
            if (RamblerRidmikImeRuntime.hasActiveStripCandidates()) return false;
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || delegate == null) return false;
            int caseMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            InputMethodService cachedSvc = getActiveService();
            boolean bnAiEnabled = cachedSvc != null
                    && (RamblerBanglaAiSettings.readContextSuggestionsEnabled(cachedSvc) || RamblerBanglaAiSettings.readSmartRepliesEnabled(cachedSvc)
                    || englishPhraseSuggestionsActive());
            if (!RamblerSwiftKeyStripCase.isFeatureEnabled() && caseMode == RamblerSwiftKeyStripCase.CASE_NONE
                    && !isSwiftKeyStripOrQuickPredictSettingActive(cachedSvc) && !bnAiEnabled) return false;
            if (candidates == null || candidates.isEmpty()) {
                clearStripCaseState(); RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) { clearCaseRenderKeyLocked(); }
                return false;
            }
            Object inputBundle = resolveBundleFromDelegate(delegate);
            if (inputBundle == null) return false;
            InputMethodService service; boolean noSuggest, phoneField;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get(); noSuggest = noSuggestSession; phoneField = phoneFieldSession;
            }
            if (noSuggest || phoneField || service == null || isLiveEditorSensitiveOrIncognito(service)) { clearStripCaseState(); return false; }
            NativeBridgeHandles handles = resolveHandles(inputBundle.getClass().getClassLoader());
            Object controller = handles == null ? null : resolveStripController(handles, inputBundle);
            if (controller == null) return false;

            if (caseMode == RamblerSwiftKeyStripCase.CASE_NONE && activeTranslationUndo == null && activeAiRewriteUndo == null
                    && (RamblerBanglaAiSettings.readContextSuggestionsEnabled(service) || RamblerBanglaAiSettings.readSmartRepliesEnabled(service)
                    || englishPhraseSuggestionsActive())) {
                InputConnection liveIc = service.getCurrentInputConnection();
                ResolvedCandidates bnAi = resolveBanglaAiStripCandidates(service, liveIc != null ? liveIc.getTextBeforeCursor(TEXT_LOOKBACK, 0) : null, 3, phoneField, false);
                if (bnAi != null && !bnAi.specs.isEmpty()) {
                    if (RamblerBanglaAiSettings.readPrioritizeContextChips(service)) {
                        List<Object> merged = buildPrioritizedBanglaAiAppendList(handles, bnAi, candidates);
                        if (!merged.isEmpty()) return appendStrip(handles, controller, merged, null, hasMore, bnAi.renderKey);
                    } else {
                        List<Object> blended = buildBlendedBanglaAiAppendList(handles, bnAi, candidates);
                        if (!blended.isEmpty()) return appendStrip(handles, controller, blended, bestCandidate, hasMore, "bnai-blend|" + bnAi.renderKey);
                    }
                }
            }
            if (handles.builderCopyMethod == null) return false;
            int leftLen = 0, rightLen = 0; String contextKey = "";
            InputConnection ic = service.getCurrentInputConnection();
            if (ic != null) {
                CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
                int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
                if (lengths != null) { leftLen = lengths[0]; rightLen = lengths[1]; }
                contextKey = stripCaseContextKey(before, after);
            }
            List<Object> originals = Collections.unmodifiableList(new ArrayList<>(candidates));
            BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
            GboardStripSnapshot snapshot = new GboardStripSnapshot(originals, bestCandidate, hasMore, leftLen, rightLen,
                    contextKey, RamblerSwiftKeyStripRecase.hasRecasableUppercase(originals, adapter));
            synchronized (LOCK) { activeStripSnapshot = snapshot; gboardHasNativeCandidates = true; }

            caseMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (caseMode == RamblerSwiftKeyStripCase.CASE_NONE) {
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) { clearCaseRenderKeyLocked(); }
                return false;
            }
            RamblerSwiftKeyStripRecase.RecasedResult recased = RamblerSwiftKeyStripRecase.cloneAndRecase(
                    snapshot.originals, snapshot.bestCandidate, adapter, caseMode, snapshot.leftLen, snapshot.rightLen);
            if (recased == null) { RamblerSwiftKeyStripRecase.setHasMutations(false); return false; }
            return commitRecasedStrip(handles, controller, recased, snapshot.hasMore, caseMode);
        } catch (Throwable ignored) { return false; }
    }

    public static boolean trySupplyNativeCandidatesFromDelegate(Object keyboardDelegate, int maxCount) {
        try {
            if (RamblerRidmikImeRuntime.hasActiveStripCandidates()) return false;
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || keyboardDelegate == null) return false;
            Object inputBundle = resolveBundleFromDelegate(keyboardDelegate);
            if (inputBundle == null) return false;
            InputMethodService service; boolean noSuggest, phoneField, emailField; GboardStripSnapshot snap;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get(); noSuggest = noSuggestSession; phoneField = phoneFieldSession;
                emailField = emailFieldSession; snap = activeStripSnapshot;
            }
            if (noSuggest || service == null || isLiveEditorSensitiveOrIncognito(service)) return false;

            boolean stripRender = pendingStripCaseRender, atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            int caseMode = phoneField ? RamblerSwiftKeyStripCase.CASE_NONE : RamblerSwiftKeyStripCase.currentShiftCaseMode();
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            validateActiveUndoChipsAgainstEditor(service);
            RamblerVoiceTranslateRuntime.PendingTranslationUndo transUndo = activeTranslationUndo;
            PendingAiRewriteUndo aiUndo = activeAiRewriteUndo;
            if (!stripRender && !atMentionsEnabled && !shortcutsActive && transUndo == null && aiUndo == null
                    && !(!phoneField && (RamblerBanglaAiSettings.readSmartRepliesEnabled(service) || RamblerBanglaAiSettings.readContextSuggestionsEnabled(service)
                    || englishPhraseSuggestionsActive()))) {
                return false;
            }
            NativeBridgeHandles handles = resolveHandles(inputBundle.getClass().getClassLoader());
            Object controller = handles == null ? null : resolveStripController(handles, inputBundle);
            if (controller == null) return false;

            if (!stripRender && transUndo != null) {
                String orig = transUndo.originalText == null ? "" : transUndo.originalText.trim();
                int maxPreview = 16;
                String label;
                if (orig.isEmpty()) label = "\u21BA Undo";
                else {
                    String preview = orig.length() > maxPreview ? (orig.substring(0, maxPreview - 1) + "\u2026") : orig;
                    label = "\u21BA Undo: " + preview;
                }
                Object c = buildCandidateViaBuilder(handles, label, false, 0, NativeMentionTag.translationUndo());
                if (c != null) return appendStrip(handles, controller, Collections.singletonList(c), null, false, "trans-undo|" + transUndo.createdAtMs);
            }
            if (!stripRender && aiUndo != null) {
                Object c = buildCandidateViaBuilder(handles, "\u21BA Undo rewrite", false, 0, NativeMentionTag.aiRewriteUndo());
                if (c != null) return appendStrip(handles, controller, Collections.singletonList(c), null, false, "ai-undo|" + aiUndo.createdAtMs);
            }
            if (stripRender && !phoneField) {
                if (snap != null) {
                    int leftLen = snap.leftLen, rightLen = snap.rightLen;
                    InputConnection liveIc = service.getCurrentInputConnection();
                    if (liveIc != null) {
                        int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(
                                liveIc.getTextBeforeCursor(TEXT_LOOKBACK, 0), liveIc.getTextAfterCursor(TEXT_LOOKBACK, 0));
                        if (liveLengths != null) { leftLen = liveLengths[0]; rightLen = liveLengths[1]; }
                    }
                    if (applySnapshotForCaseMode(handles, controller, snap, caseMode, leftLen, rightLen)) { stripCaseRenderApplied = true; return true; }
                    return false;
                }
                if (caseMode == RamblerSwiftKeyStripCase.CASE_NONE) {
                    RamblerSwiftKeyStripRecase.setHasMutations(false);
                    synchronized (LOCK) { clearActiveStripLocked(false); }
                    return false;
                }
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) return false;
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            boolean allowFallback = stripRender && !phoneField && caseMode != RamblerSwiftKeyStripCase.CASE_NONE;
            if (!allowFallback && !canHaveStripCandidates(service, before, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
                synchronized (LOCK) { clearActiveStripLocked(false); }
                return false;
            }
            CharSequence after = allowFallback ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0) : "";
            ResolvedCandidates resolved = resolveCandidates(service, before, after,
                    Math.max(3, Math.min(maxCount > 0 ? maxCount : MAX_CANDIDATES, MAX_CANDIDATES)),
                    emailField, phoneField, atMentionsEnabled, shortcutsActive, allowFallback);
            if (resolved == null || resolved.specs.isEmpty()) { synchronized (LOCK) { clearActiveStripLocked(false); } return false; }
            List<Object> nativeCandidates = new ArrayList<>(resolved.specs.size());
            for (int i = 0; i < resolved.specs.size(); i++) {
                CandidateSpec spec = resolved.specs.get(i);
                Object cand = buildCandidateViaBuilder(handles, spec.text, spec.deletable, i, spec.tag);
                if (cand != null) nativeCandidates.add(cand);
            }
            return !nativeCandidates.isEmpty() && appendStrip(handles, controller, nativeCandidates, null, false, resolved.renderKey);
        } catch (Throwable ignored) { return false; }
    }

    private static boolean appendStrip(NativeBridgeHandles handles, Object controller, List<?> list, Object best, boolean hasMore, String renderKey) throws Exception {
        handles.controllerAppendMethod.invoke(controller, list, best, Boolean.valueOf(hasMore));
        synchronized (LOCK) { nativeSuggestionsActive = true; lastNativeRenderKey = renderKey; }
        return true;
    }

    public static boolean tryHandleNativeCandidateEvent(Object receiver, Object event) {
        try {
            if (RamblerRidmikImeRuntime.hasActiveStripCandidates()) return false;
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(receiver instanceof InputMethodService service) || event == null) return false;
            Object kdArr = SLOT_EVT_KEY_DATA.resolvePublic(event.getClass(), "b").get(event);
            if (kdArr == null || !kdArr.getClass().isArray()) return false;
            Object[] objectArray = kdArr instanceof Object[] arr ? arr : null;
            int len = objectArray != null ? objectArray.length : Array.getLength(kdArr);
            for (int i = 0; i < len; i++) {
                Object kd = objectArray != null ? objectArray[i] : Array.get(kdArr, i);
                if (kd == null) continue;
                int keyCode = SLOT_KEY_CODE.resolvePublic(kd.getClass(), "c").getInt(kd);
                if (keyCode != KEYCODE_SELECT_TEXT_CANDIDATE && keyCode != KEYCODE_DELETE_CANDIDATE) continue;
                NativeMentionTag tag = extractMentionTag(SLOT_KEY_PAYLOAD.resolvePublic(kd.getClass(), "e").get(kd), service.getClassLoader());
                if (tag == null) {
                    if (keyCode == KEYCODE_SELECT_TEXT_CANDIDATE) {
                        noteSwiftKeyNativeSuggestionAccepted();
                        dismissActiveUndoChips(service, false);
                        recordSwiftKeySuggestionAccepted(service);
                    }
                    continue;
                }
                if (keyCode == KEYCODE_DELETE_CANDIDATE) handleNativeDelete(service, tag);
                else {
                    if (!tag.isTranslationUndo && !tag.isAiRewriteUndo) dismissActiveUndoChips(service, false);
                    handleNativeSelect(service, tag);
                    noteSwiftKeyStripCommit(service);
                }
                return true;
            }
            if (activeTranslationUndo != null || activeAiRewriteUndo != null) {
                for (int i = 0; i < len; i++) {
                    Object kd = objectArray != null ? objectArray[i] : Array.get(kdArr, i);
                    if (kd == null) continue;
                    int keyCode = SLOT_KEY_CODE.resolvePublic(kd.getClass(), "c").getInt(kd);
                    if (isTypingOrEditingKeyCode(keyCode)) {
                        dismissActiveUndoChips(service, true);
                        break;
                    }
                }
            }
            return false;
        } catch (Throwable ignored) { return false; }
    }

    static String computeCommitText(NativeMentionTag tag, CharSequence afterCursor, boolean autoSpaceEnabled, RamblerStripMacroResolver.Clock clock) {
        if (tag == null) return "";
        String base;
        if (tag.isDynamicMacro) { String live = RamblerStripMacroResolver.evaluateMacro(tag.token, clock); base = live != null ? live : (tag.commitText != null ? tag.commitText : ""); }
        else if (tag.rawExpansionTemplate != null) base = RamblerStripMacroResolver.expandPlaceholders(tag.rawExpansionTemplate, clock);
        else base = tag.commitText != null ? tag.commitText : (tag.token != null ? tag.token : "");
        return (!tag.noTrailingSpace && autoSpaceEnabled && needsTrailingSpace(afterCursor)) ? (base + " ") : base;
    }

    private static void handleNativeSelect(InputMethodService service, NativeMentionTag tag) {
        boolean committedStripCase = false;
        try {
            if (tag.isTranslationUndo || tag.isAiRewriteUndo) {
                boolean undone;
                if (tag.isTranslationUndo) undone = RamblerVoiceTranslateRuntime.revertPendingUndo(service);
                else {
                    PendingAiRewriteUndo aiUndo = activeAiRewriteUndo;
                    undone = revertPendingAiRewriteUndo(service, aiUndo);
                    if (undone) activeAiRewriteUndo = null;
                }
                if (undone) {
                    if (tag.isTranslationUndo) activeTranslationUndo = null;
                    synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
                }
                triggerNativeStripUpdate(service, false);
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (tag.stripCase) {
                committedStripCase = true;
                String committedText = commitStripCaseInternal(service, ic, tag);
                clearStripCaseState(); armedStripCaseContextKey = null;
                synchronized (LOCK) { gboardHasNativeCandidates = false; clearPendingLocked(); clearActiveStripLocked(false); }
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                boolean keepCapsLock = tag.stripCaseMode == RamblerSwiftKeyStripCase.CASE_UPPER;
                RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
                if (!keepCapsLock) postDeferredToMain(() -> syncKeyboardShiftState(service, RamblerSwiftKeyStripCase.CASE_NONE));
                if (committedText != null && !committedText.endsWith(" ")) {
                    postDeferredToMain(() -> { boolean hasNext; synchronized (LOCK) { hasNext = gboardHasNativeCandidates; } if (!hasNext) triggerNativeStripUpdate(service, false); });
                }
                if (ic != null) recordSwiftKeySuggestionAccepted(service);
                return;
            }
            boolean emailField, noLearn;
            synchronized (LOCK) { emailField = emailFieldSession; noLearn = noLearnSession; }
            if (isLiveEditorSensitiveOrIncognito(service)) return;
            if (tag.isSmartReply) {
                String reply = tag.commitText != null ? tag.commitText : "";
                if (ic != null && !reply.isEmpty() && batchReplace(ic, true, 0, 0, false, reply)) {
                    recordSwiftKeySuggestionAccepted(service);
                    if (!noLearn && tag.aiTone != null && !tag.aiTone.isEmpty()) RamblerWritingStyleStore.recordAcceptedTone(service, service.getCurrentInputEditorInfo(), tag.aiTone);
                }
                return;
            }
            if (tag instanceof EnglishPhraseTag phrase) { if (ic != null) handleEnglishPhraseSelect(service, ic, phrase); return; }
            if (tag.isContextSuggestion) { if (ic != null) handleContextSuggestionSelect(service, ic, tag, noLearn); return; }

            boolean committed = false; CharSequence beforeCursor = null; int deleteCount = -1, deleteAfter = 0;
            String originalTrigger = "", committedShortcut = null;
            if (ic != null) {
                beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
                CharSequence afterCursor = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
                if (tag.isShortcut) {
                    RamblerSwiftKeyShortcutsStore.ActiveMatch m = RamblerSwiftKeyShortcutsStore.matchBeforeCursor(service, beforeCursor, 1);
                    if (m != null && (tag.shortcutTrigger == null || (m.triggerPrefix != null && tag.shortcutTrigger.toLowerCase(Locale.US).startsWith(m.triggerPrefix.toLowerCase(Locale.US))))) {
                        deleteCount = m.deleteCount; originalTrigger = m.triggerPrefix != null ? m.triggerPrefix : "";
                        deleteAfter = countTailChars(deleteCount, afterCursor, true);
                    }
                } else {
                    RamblerAtMentionStore.ActivePrefix current = RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
                    if (current != null && (tag.token == null || tag.token.toLowerCase(Locale.US).startsWith(current.prefix.toLowerCase(Locale.US)))) {
                        deleteCount = current.deleteCount; deleteAfter = countTailChars(deleteCount, afterCursor, false);
                    }
                }
                if (deleteCount > 0) {
                    String commit = computeCommitText(tag, sliceAfter(afterCursor, deleteAfter), isAutoSpaceEnabled(service), RamblerStripMacroResolver.activeClock());
                    committed = batchReplace(ic, false, deleteCount, deleteAfter, false, commit);
                    if (committed && tag.isShortcut) {
                        committedShortcut = commit;
                        if (afterCursor != null && deleteAfter > 0) originalTrigger += afterCursor.subSequence(0, deleteAfter);
                    }
                }
            }
            if (committed) {
                if (committedShortcut != null) pendingSuggestionUndo = new PendingSuggestionUndo(originalTrigger, committedShortcut, SystemClock.uptimeMillis());
                recordSwiftKeySuggestionAccepted(service);
                recordAcceptedChipUsage(service, tag, beforeCursor, deleteCount, latestSelectionStart, noLearn);
            }
        } finally {
            synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
            if (!committedStripCase) triggerNativeStripUpdate(service, false);
        }
    }

    private static void handleEnglishPhraseSelect(InputMethodService service, InputConnection ic, EnglishPhraseTag tag) {
        synchronized (LOCK) { if (noSuggestSession || phoneFieldSession || activeService.get() != service) return; }
        if (!allowEnglishPhrases(service) || hasActiveSelection(ic)) return;
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), after = ic.getTextAfterCursor(1, 0);
        if (after == null || (after.length() > 0 && (isContextWordChar(after.charAt(0)) || after.charAt(0) == '\'' || after.charAt(0) == '\u2019'))) return;
        // A stale tap must still match the live trigger and the exact untyped portion.
        for (var phrase : RamblerEnglishPhraseSuggester.suggest(before, 3)) {
            if (!tag.token.equals(phrase.label) || !tag.commitText.equals(phrase.commitText.substring(phrase.deleteCount))) continue;
            String commit = computeCommitText(tag, after, isAutoSpaceEnabled(service), RamblerStripMacroResolver.activeClock());
            if (after.length() > 0 && ".,;:!?".indexOf(after.charAt(0)) >= 0 && (commit.endsWith(".") || commit.endsWith("?"))) {
                commit = commit.substring(0, commit.length() - 1);
            }
            if (!commit.isEmpty() && batchReplace(ic, true, 0, 0, false, commit)) {
                pendingSuggestionUndo = new PendingSuggestionUndo("", commit, SystemClock.uptimeMillis());
                recordSwiftKeySuggestionAccepted(service);
            }
            return;
        }
    }

    private static void handleContextSuggestionSelect(InputMethodService service, InputConnection ic, NativeMentionTag tag, boolean noLearn) {
        CharSequence beforeCtx = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), afterCtx = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        int expectedDel = Math.max(0, tag.contextDeleteCount), beforeLen = beforeCtx == null ? 0 : beforeCtx.length(), rawTokStart = beforeLen;
        while (rawTokStart > 0 && isContextWordChar(beforeCtx.charAt(rawTokStart - 1))) rawTokStart--;
        String liveRawTail = (beforeCtx != null && rawTokStart < beforeLen) ? beforeCtx.subSequence(rawTokStart, beforeLen).toString() : "";
        int ctxDelete = liveRawTail.length();
        String commitNfc = Normalizer.normalize(tag.commitText != null ? tag.commitText : "", Normalizer.Form.NFC);
        if (expectedDel == 0 ? ctxDelete > 0 : (ctxDelete < expectedDel || !commitNfc.startsWith(Normalizer.normalize(liveRawTail, Normalizer.Form.NFC)))) return;
        int ctxDeleteAfter = 0, afterLen = afterCtx == null ? 0 : afterCtx.length();
        while (ctxDeleteAfter < afterLen && (ctxDelete > 0 ? isContextWordChar(afterCtx.charAt(ctxDeleteAfter)) : isBengaliClusterOrCombiningMark(afterCtx.charAt(ctxDeleteAfter)))) ctxDeleteAfter++;
        String afterTail = (afterCtx != null && ctxDeleteAfter > 0) ? afterCtx.subSequence(0, ctxDeleteAfter).toString() : "";
        String commit = computeCommitText(tag, sliceAfter(afterCtx, ctxDeleteAfter), isAutoSpaceEnabled(service), RamblerStripMacroResolver.activeClock());
        if (!commit.isEmpty() && batchReplace(ic, true, ctxDelete, ctxDeleteAfter, false, commit)) {
            pendingSuggestionUndo = new PendingSuggestionUndo(liveRawTail + afterTail, commit, SystemClock.uptimeMillis());
            recordSwiftKeySuggestionAccepted(service);
            EditorInfo liveInfo = service.getCurrentInputEditorInfo();
            if (!noLearn && !isNumericOnlyField(liveInfo)) RamblerWritingStyleStore.observeTextAsync(service, liveInfo, commit);
        }
    }

    private static int countTailChars(int deleteCount, CharSequence afterCursor, boolean isShortcut) {
        int delAfter = 0;
        if (deleteCount > 0 && afterCursor != null) {
            while (delAfter < afterCursor.length() && isShortcutOrMentionTailChar(afterCursor.charAt(delAfter), isShortcut)) delAfter++;
        }
        return delAfter;
    }

    private static CharSequence sliceAfter(CharSequence after, int offset) {
        return (after != null && offset < after.length()) ? after.subSequence(offset, after.length()) : "";
    }

    private static boolean batchReplace(InputConnection ic, boolean finishComposing, int delLeft, int delRight, boolean splitDelete, String commitText) {
        ic.beginBatchEdit();
        try {
            if (finishComposing) ic.finishComposingText();
            if (splitDelete) {
                boolean ok = (delRight <= 0 || ic.deleteSurroundingText(0, delRight)) && (delLeft <= 0 || ic.deleteSurroundingText(delLeft, 0));
                return ok && (commitText.isEmpty() || ic.commitText(commitText, 1));
            }
            return ((delLeft == 0 && delRight == 0) || ic.deleteSurroundingText(delLeft, delRight)) && ic.commitText(commitText, 1);
        } finally { ic.endBatchEdit(); }
    }

    static void commitStripCase(InputMethodService service, InputConnection ic, NativeMentionTag tag) { commitStripCaseInternal(service, ic, tag); }

    private static String commitStripCaseInternal(InputMethodService service, InputConnection ic, NativeMentionTag tag) {
        if (ic == null || tag == null || tag.token == null) return null;
        CharSequence sel = ic.getSelectedText(0);
        int delLeft = 0, delRight = 0;
        String originalWord;
        if (sel != null && sel.length() > 0) {
            originalWord = sel.toString();
        } else {
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
            delLeft = tag.stripCaseLeftLen; delRight = tag.stripCaseRightLen;
            if (delLeft > 0 || delRight > 0) {
                int[] live = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
                delLeft = live != null ? live[0] : 0; delRight = live != null ? live[1] : 0;
            }
            originalWord = sliceWord(before, after, delLeft, delRight);
        }
        boolean appendSpace = isAutoSpaceEnabled(service) && needsTrailingSpace(ic.getTextAfterCursor(2, 0));
        String committed = appendSpace ? (tag.token + " ") : tag.token;
        if (!batchReplace(ic, true, delLeft, delRight, true, committed)) return null;
        pendingSuggestionUndo = new PendingSuggestionUndo(originalWord, committed, SystemClock.uptimeMillis());
        return committed;
    }

    private static void markSessionLearnedIfValid(String token, int relPos, int oldBeforeLen, int cursorOffset) {
        if (relPos < 0 || token == null) return;
        String key = computeLearnedDedupKey(token, relPos, oldBeforeLen, cursorOffset);
        synchronized (LOCK) { addSessionLearnedKeyLocked(key); }
    }

    static void recordAcceptedChipUsage(Context context, NativeMentionTag tag, CharSequence beforeCursor, int deleteCount, int cursorOffset, boolean noLearn) {
        if (context == null || tag == null || tag.isShortcut || tag.isDynamicMacro || tag.isSmartReply
                || tag.isContextSuggestion || tag.isAiRewriteUndo || tag.isTranslationUndo || noLearn) return;
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) return;
        if (tag.token != null && tag.token.startsWith("#") && !RamblerAtMentionStore.isHashtagsEnabled(context)) return;
        int oldBeforeLen = beforeCursor != null ? beforeCursor.length() : -1;
        int tokenRelPos = (oldBeforeLen >= 0 && deleteCount > 0 && oldBeforeLen >= deleteCount) ? (oldBeforeLen - deleteCount) : -1;
        if (tag.emailDomainContext) {
            RamblerAtMentionStore.recordToken(context, tag.token, RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN);
            markSessionLearnedIfValid(tag.token, tokenRelPos, oldBeforeLen, cursorOffset);
            if (beforeCursor != null && deleteCount > 0 && beforeCursor.length() >= deleteCount) {
                String completed = beforeCursor.subSequence(0, beforeCursor.length() - deleteCount).toString() + tag.token;
                String fullEmail = RamblerAtMentionStore.extractPendingToken(completed);
                if (fullEmail != null && RamblerAtMentionStore.isValidFullEmail(fullEmail)) {
                    RamblerAtMentionStore.recordToken(context, fullEmail, RamblerAtMentionStore.EntryKind.FULL_EMAIL);
                    if (tokenRelPos >= 0 && tag.token != null) markSessionLearnedIfValid(fullEmail, tokenRelPos - (fullEmail.length() - tag.token.length()), oldBeforeLen, cursorOffset);
                }
            }
        } else {
            RamblerAtMentionStore.recordToken(context, tag.token);
            markSessionLearnedIfValid(tag.token, tokenRelPos, oldBeforeLen, cursorOffset);
        }
    }

    private static boolean addSessionLearnedKeyLocked(String learnedKey) {
        boolean isNew = sessionLearnedKeys.add(learnedKey);
        if (isNew && sessionLearnedKeys.size() > MAX_SESSION_LEARNED_KEYS) { Iterator<String> it = sessionLearnedKeys.iterator(); if (it.hasNext()) { it.next(); it.remove(); } }
        return isNew;
    }

    static boolean shouldRecordSwiftKeySuggestionStats(boolean noLearn, boolean phoneField, boolean manualIncognito, boolean swiftKeyEnabled, boolean typingStatsEnabled) {
        return !noLearn && !phoneField && !manualIncognito && swiftKeyEnabled && typingStatsEnabled;
    }

    private static void ensureSwiftKeyReflection() {
        if (swiftKeyReflectionProbed) return;
        try {
            Class<?> s = Class.forName("dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings");
            cachedSwiftKeyReadEnabled = s.getMethod("readEnabled", Context.class);
            cachedSwiftKeyReadTypingStats = s.getMethod("readTypingStatsEnabled", Context.class);
            cachedSwiftKeyReadAutoSpace = s.getMethod("readAutoSpaceEnabled", Context.class);
            cachedSwiftKeyReadShiftCase = s.getMethod("readShiftCaseEnabled", Context.class);
            cachedSwiftKeyReadQuickPredict = s.getMethod("readQuickPredictSpaceEnabled", Context.class);
            try { cachedSwiftKeyOnSuggestionAccepted = Class.forName("dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyTypingStats").getMethod("onSuggestionAccepted", Context.class); } catch (Throwable ignored) {}
            try { cachedSwiftKeyNoteNativeSuggestion = Class.forName("dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime").getMethod("noteNativeSuggestionAccepted"); } catch (Throwable ignored) {}
            try { cachedSwiftKeyNoteStripCommitAnchored = Class.forName("dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime").getMethod("noteSuggestionCommitted", boolean.class, String.class); } catch (Throwable ignored) {}
            try { cachedSwiftKeyNoteStripCommit = Class.forName("dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime").getMethod("noteSuggestionCommitted", boolean.class); } catch (Throwable ignored) {}
        } catch (Throwable ignored) {} finally { swiftKeyReflectionProbed = true; }
    }

    private static boolean readSwiftKeyBool(Method m, Context ctx) throws Exception { return m != null && Boolean.TRUE.equals(m.invoke(null, ctx)); }

    private static boolean isSwiftKeyStripOrQuickPredictSettingActive(Context context) {
        if (context == null) return false;
        long nowMs = SystemClock.elapsedRealtime();
        if (swiftKeyStripCacheReadMs > 0L && (nowMs - swiftKeyStripCacheReadMs) < SETTINGS_READ_CACHE_TTL_MS) return cachedSwiftKeyStripOrQuickPredict;
        boolean result = false;
        try {
            ensureSwiftKeyReflection();
            if (readSwiftKeyBool(cachedSwiftKeyReadEnabled, context)) result = readSwiftKeyBool(cachedSwiftKeyReadShiftCase, context) || readSwiftKeyBool(cachedSwiftKeyReadQuickPredict, context);
        } catch (Throwable ignored) {}
        cachedSwiftKeyStripOrQuickPredict = result; swiftKeyStripCacheReadMs = nowMs;
        return result;
    }

    private static void recordSwiftKeySuggestionAccepted(Context context) {
        if (context == null) return;
        boolean noLearn, phoneField;
        synchronized (LOCK) { noLearn = noLearnSession; phoneField = phoneFieldSession; }
        if (noLearn || phoneField || RamblerTextPipeline.isManualIncognitoActive()) return;
        try {
            ensureSwiftKeyReflection();
            if (cachedSwiftKeyOnSuggestionAccepted != null && shouldRecordSwiftKeySuggestionStats(noLearn, phoneField,
                    RamblerTextPipeline.isManualIncognitoActive(), readSwiftKeyBool(cachedSwiftKeyReadEnabled, context), readSwiftKeyBool(cachedSwiftKeyReadTypingStats, context))) {
                cachedSwiftKeyOnSuggestionAccepted.invoke(null, context);
            }
        } catch (Throwable ignored) {}
    }

    /** Gboard accepted one of its own suggestions; let Gboard trim its tracked auto-space on punctuation. */
    private static void noteSwiftKeyNativeSuggestionAccepted() {
        try {
            ensureSwiftKeyReflection();
            if (cachedSwiftKeyNoteNativeSuggestion != null) cachedSwiftKeyNoteNativeSuggestion.invoke(null);
        } catch (Throwable ignored) {}
    }

    /** Our own strip commit may have added a trailing space that Gboard does not know about. */
    private static void noteSwiftKeyStripCommit(InputMethodService service) {
        boolean trailingSpace = false;
        String anchor = "";
        try {
            InputConnection ic = service.getCurrentInputConnection();
            CharSequence before = ic != null ? ic.getTextBeforeCursor(4, 0) : null;
            if (before != null && before.length() > 0 && before.charAt(before.length() - 1) == ' ') {
                trailingSpace = true;
                int end = before.length() - 1;
                if (end > 0) anchor = before.subSequence(Math.max(0, end - 3), end).toString();
            }
        } catch (Throwable ignored) {}
        try {
            ensureSwiftKeyReflection();
            if (cachedSwiftKeyNoteStripCommitAnchored != null) {
                cachedSwiftKeyNoteStripCommitAnchored.invoke(null, trailingSpace, trailingSpace ? anchor : null);
            } else if (cachedSwiftKeyNoteStripCommit != null) {
                cachedSwiftKeyNoteStripCommit.invoke(null, trailingSpace);
            }
        } catch (Throwable ignored) {}
    }

    static boolean isAutoSpaceEnabled(Object service) {
        try {
            if (!(service instanceof Context ctx)) return true;
            ensureSwiftKeyReflection();
            return cachedSwiftKeyReadEnabled == null || cachedSwiftKeyReadAutoSpace == null
                    || !readSwiftKeyBool(cachedSwiftKeyReadEnabled, ctx) || readSwiftKeyBool(cachedSwiftKeyReadAutoSpace, ctx);
        } catch (Throwable ignored) { return true; }
    }

    static boolean needsTrailingSpace(CharSequence after) {
        if (after == null || after.length() == 0) return true;
        char next = after.charAt(0);
        return !Character.isWhitespace(next) && next != '\n' && next != '\u00A0'
                && ".,;:!?)]}'\"\u2026\u3001\u3002\u060C\u061F\u0964\u0965".indexOf(next) < 0;
    }

    private static Object resolveStripController(NativeBridgeHandles handles, Object inputBundle) {
        try {
            Object wrapper = handles.bundleWrapperField.get(inputBundle);
            if (wrapper == null) return null;
            if (handles.wrapperActiveMethod != null && !Boolean.TRUE.equals(handles.wrapperActiveMethod.invoke(wrapper))) return null;
            return handles.wrapperControllerField.get(wrapper);
        } catch (Throwable ignored) { return null; }
    }

    private static String stripCaseContextKey(CharSequence before, CharSequence after) {
        return (before == null ? "" : before.toString()) + '\u0000' + (after == null ? "" : after.toString());
    }
    private static void clearStripCaseState() { synchronized (LOCK) { activeStripSnapshot = null; } }

    private static boolean commitRecasedStrip(NativeBridgeHandles handles, Object controller, RamblerSwiftKeyStripRecase.RecasedResult recased, boolean hasMore, int mode) throws Exception {
        appendStrip(handles, controller, recased.candidates, recased.bestCandidate, hasMore, CASE_NATIVE_KEY_PREFIX + mode);
        RamblerSwiftKeyStripRecase.setHasMutations(true);
        return true;
    }

    private static boolean applySnapshotForCaseMode(NativeBridgeHandles handles, Object controller, GboardStripSnapshot snap, int mode, int leftLen, int rightLen) {
        if (handles == null || controller == null || snap == null) return false;
        try {
            if (mode == RamblerSwiftKeyStripCase.CASE_NONE) {
                handles.controllerAppendMethod.invoke(controller, snap.originals, snap.bestCandidate, Boolean.valueOf(snap.hasMore));
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) { clearCaseRenderKeyLocked(); }
                return true;
            }
            if (handles.builderCopyMethod == null) return false;
            RamblerSwiftKeyStripRecase.RecasedResult recased = RamblerSwiftKeyStripRecase.cloneAndRecase(
                    snap.originals, snap.bestCandidate, new BridgeCloneAdapter(handles), mode, leftLen, rightLen);
            if (recased == null) {
                appendStrip(handles, controller, snap.originals, snap.bestCandidate, snap.hasMore, CASE_NATIVE_KEY_PREFIX + mode);
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                return true;
            }
            return commitRecasedStrip(handles, controller, recased, snap.hasMore, mode);
        } catch (Throwable ignored) { return false; }
    }

    private static final class BridgeCloneAdapter implements RamblerSwiftKeyStripRecase.CloneAdapter {
        private final NativeBridgeHandles handles;
        BridgeCloneAdapter(NativeBridgeHandles h) { handles = h; }
        private CharSequence readChars(Field f, Object cand) { try { return f != null && f.get(cand) instanceof CharSequence cs ? cs : null; } catch (Throwable ignored) { return null; } }
        @Override public CharSequence getText(Object cand) { return readChars(handles.candidateTextField, cand); }
        @Override public CharSequence getLabel(Object cand) { return readChars(handles.candidateLabelField, cand); }
        @Override public int getRenderStyle(Object cand) { try { return handles.candidateRenderStyleField != null ? handles.candidateRenderStyleField.getInt(cand) : 1; } catch (Throwable ignored) { return 1; } }
        @Override public Object cloneWithRecasedText(Object orig, String text, String label, int mode, int leftLen, int rightLen) {
            if (handles.builderCopyMethod == null) return null;
            try {
                Object b = handles.builderCtor.newInstance();
                handles.builderCopyMethod.invoke(b, orig);
                handles.builderTextField.set(b, text); handles.builderDescField.set(b, text);
                if (label != null && handles.builderLabelField != null) handles.builderLabelField.set(b, label);
                handles.builderDataField.set(b, NativeMentionTag.stripCase(text, leftLen, rightLen, mode));
                return handles.builderBuildMethod.invoke(b);
            } catch (Throwable ignored) { return null; }
        }
    }

    private static Object resolveKeyboardObj(Object service) {
        try {
            Object bundle = (service instanceof InputMethodService ims) ? resolveActiveBundle(ims) : activeInputBundle.get();
            NativeBridgeHandles handles = bundle == null ? null : resolveHandles(bundle.getClass().getClassLoader());
            if (handles == null || handles.bundleWrapperField == null || handles.wrapperKeyboardField == null) return null;
            Object wrapper = handles.bundleWrapperField.get(bundle);
            return wrapper != null ? handles.wrapperKeyboardField.get(wrapper) : null;
        } catch (Throwable ignored) { return null; }
    }

    static long readLiveKeyboardShiftState(Object service) {
        try {
            Object kbd = resolveKeyboardObj(service);
            NativeBridgeHandles handles = cachedHandles;
            return (kbd != null && handles != null && handles.keyboardGetStatesMethod != null && handles.keyboardGetStatesMethod.invoke(kbd) instanceof Number n) ? n.longValue() : 0L;
        } catch (Throwable ignored) { return 0L; }
    }

    static boolean activeStripOrWordHasUppercase(Object service) {
        GboardStripSnapshot snap;
        synchronized (LOCK) { snap = activeStripSnapshot; }
        if (snap != null) return snap.hasUppercase;
        if (!(service instanceof InputMethodService ims)) return false;
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) return false;
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
        return lengths != null && RamblerSwiftKeyStripCase.hasUppercaseLetter(sliceWord(before, after, lengths[0], lengths[1]));
    }

    static boolean hasTouchingWord(Object service) {
        InputConnection ic = (service instanceof InputMethodService ims) ? ims.getCurrentInputConnection() : null;
        return ic != null && RamblerSwiftKeyStripCase.touchingWordLengths(ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), ic.getTextAfterCursor(TEXT_LOOKBACK, 0)) != null;
    }

    static void syncKeyboardShiftState(InputMethodService service, int mode) {
        try {
            Object kbd = resolveKeyboardObj(service);
            NativeBridgeHandles handles = cachedHandles;
            if (kbd == null || handles == null || handles.keyboardChangeStateMethod == null) return;
            handles.keyboardChangeStateMethod.invoke(kbd, Long.valueOf(KEYBOARD_SHIFT_CLEAR_MASK), Boolean.FALSE);
            if (mode == RamblerSwiftKeyStripCase.CASE_TITLE) {
                handles.keyboardChangeStateMethod.invoke(kbd, Long.valueOf(KEYBOARD_SHIFT_MANUAL_MASK), Boolean.TRUE);
            } else if (mode == RamblerSwiftKeyStripCase.CASE_UPPER) {
                long lockMask = (handles.keyboardHasStateMethod == null || Boolean.TRUE.equals(handles.keyboardHasStateMethod.invoke(kbd, Long.valueOf(KEYBOARD_CAPS_LOCK_MASK))))
                        ? KEYBOARD_CAPS_LOCK_MASK : KEYBOARD_SHIFT_LOCK_MASK;
                handles.keyboardChangeStateMethod.invoke(kbd, Long.valueOf(lockMask), Boolean.TRUE);
            }
        } catch (Throwable ignored) {}
    }

    static void captureArmedShiftCaseContext(Object service, int targetMode) {
        if (targetMode == RamblerSwiftKeyStripCase.CASE_NONE) { armedStripCaseContextKey = null; return; }
        InputConnection ic = (service instanceof InputMethodService ims) ? ims.getCurrentInputConnection() : null;
        if (ic != null) armedStripCaseContextKey = stripCaseContextKey(ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), ic.getTextAfterCursor(TEXT_LOOKBACK, 0));
    }

    static InputMethodService getActiveService() { synchronized (LOCK) { return activeService.get(); } }
    static void onTranslationCommitted(InputMethodService service, RamblerVoiceTranslateRuntime.PendingTranslationUndo undo) {
        if (service != null && undo != null) {
            undoArmedBeforeTail = captureBeforeCursorForUndo(service);
            activeTranslationUndo = undo;
            postToMain(() -> triggerNativeStripUpdate(service, false));
        }
    }
    static void clearTranslationUndoChip(InputMethodService service) {
        activeTranslationUndo = null;
        if (activeAiRewriteUndo == null) undoArmedBeforeTail = null;
        synchronized (LOCK) {
            if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith("trans-undo|")) clearActiveStripLocked(false);
        }
        if (service != null) postToMain(() -> triggerNativeStripUpdate(service, false));
    }

    public static void onAiRewriteCommitted(InputMethodService service, String originalText, String rewrittenText) {
        if (service != null && originalText != null && rewrittenText != null && !rewrittenText.isEmpty() && !originalText.equals(rewrittenText)) {
            undoArmedBeforeTail = captureBeforeCursorForUndo(service);
            activeAiRewriteUndo = new PendingAiRewriteUndo(originalText, rewrittenText, SystemClock.uptimeMillis());
            postToMain(() -> triggerNativeStripUpdate(service, false));
        }
    }
    static PendingAiRewriteUndo peekAiRewriteUndoForTesting() { return activeAiRewriteUndo; }
    static RamblerVoiceTranslateRuntime.PendingTranslationUndo peekTranslationUndoForTesting() { return activeTranslationUndo; }

    static boolean isTypingOrEditingKeyCode(int keyCode) {
        if (keyCode <= 0) return false;
        return switch (keyCode) {
            case KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT, KeyEvent.KEYCODE_CAPS_LOCK,
                 KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT, KeyEvent.KEYCODE_CTRL_LEFT,
                 KeyEvent.KEYCODE_CTRL_RIGHT, KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT,
                 KeyEvent.KEYCODE_SYM, KeyEvent.KEYCODE_FUNCTION, KeyEvent.KEYCODE_NUM_LOCK,
                 KeyEvent.KEYCODE_SCROLL_LOCK, KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN,
                 KeyEvent.KEYCODE_VOLUME_MUTE, KeyEvent.KEYCODE_POWER, KeyEvent.KEYCODE_HOME,
                 KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_APP_SWITCH, KeyEvent.KEYCODE_MENU,
                 KeyEvent.KEYCODE_HEADSETHOOK, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> false;
            default -> true;
        };
    }

    static boolean isUndoTailStillMatching(CharSequence beforeCursor, String committedText, boolean allowTrailingSpace) {
        if (beforeCursor == null || committedText == null || committedText.isEmpty()) return false;
        String beforeStr = beforeCursor.toString();
        if (beforeStr.endsWith(committedText)) return true;
        if (allowTrailingSpace && !committedText.endsWith(" ") && beforeStr.endsWith(committedText + " ")) return true;
        String beforeNfc = Normalizer.normalize(beforeStr, Normalizer.Form.NFC);
        String commitNfc = Normalizer.normalize(committedText, Normalizer.Form.NFC);
        if (beforeNfc.endsWith(commitNfc)) return true;
        return allowTrailingSpace && !commitNfc.endsWith(" ") && beforeNfc.endsWith(commitNfc + " ");
    }

    private static String captureBeforeCursorForUndo(InputMethodService service) {
        try {
            InputConnection ic = service == null ? null : service.getCurrentInputConnection();
            CharSequence before = ic == null ? null : ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            return before == null ? null : before.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean hasSelectedTranslation(InputMethodService service) {
        var undo = activeTranslationUndo;
        if (undo == null || service == null || isLiveEditorSensitiveOrIncognito(service)) return false;
        synchronized (LOCK) { if (noSuggestSession || activeService.get() != service) return false; }
        try {
            InputConnection ic = service.getCurrentInputConnection();
            return ic != null && RamblerVoiceTranslateRuntime.matchesSelectedTranslation(ic.getSelectedText(0), undo.translatedText);
        } catch (Throwable ignored) { return false; }
    }

    private static boolean isUndoStillValidForLiveEditor(InputMethodService service, String committedText, boolean allowTrailingSpace) {
        if (service == null || committedText == null || committedText.isEmpty()) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return true;
        if (hasActiveSelection(ic)) return true;
        CharSequence before = ic.getTextBeforeCursor(Math.max(TEXT_LOOKBACK, committedText.length() + 4), 0);
        if (before == null) return false;
        String beforeStr = before.toString();
        if (isUndoTailStillMatching(beforeStr, committedText, allowTrailingSpace)) return true;
        String armed = undoArmedBeforeTail;
        return armed != null && armed.equals(beforeStr);
    }

    private static boolean validateActiveUndoChipsAgainstEditor(InputMethodService service) {
        boolean cleared = false;
        RamblerVoiceTranslateRuntime.PendingTranslationUndo transUndo = activeTranslationUndo;
        if (transUndo != null && !isUndoStillValidForLiveEditor(service, transUndo.translatedText, true)) {
            activeTranslationUndo = null;
            RamblerVoiceTranslateRuntime.clearPendingUndo();
            cleared = true;
        }
        PendingAiRewriteUndo aiUndo = activeAiRewriteUndo;
        if (aiUndo != null && !isUndoStillValidForLiveEditor(service, aiUndo.rewrittenText, false)) {
            activeAiRewriteUndo = null;
            cleared = true;
        }
        if (cleared) {
            if (activeTranslationUndo == null && activeAiRewriteUndo == null) undoArmedBeforeTail = null;
            synchronized (LOCK) {
                if (lastNativeRenderKey != null && (lastNativeRenderKey.startsWith("trans-undo|") || lastNativeRenderKey.startsWith("ai-undo|"))) {
                    clearActiveStripLocked(false);
                }
            }
        }
        return cleared;
    }

    private static void dismissActiveUndoChips(InputMethodService service, boolean scheduleStripClearIfIdle) {
        boolean hadUndo = activeTranslationUndo != null || activeAiRewriteUndo != null;
        activeTranslationUndo = null; activeAiRewriteUndo = null; undoArmedBeforeTail = null;
        RamblerVoiceTranslateRuntime.clearPendingUndo();
        boolean wasShowingUndo = false;
        synchronized (LOCK) {
            if (lastNativeRenderKey != null && (lastNativeRenderKey.startsWith("trans-undo|") || lastNativeRenderKey.startsWith("ai-undo|"))) {
                wasShowingUndo = clearActiveStripLocked(false);
            }
        }
        if ((hadUndo || wasShowingUndo) && scheduleStripClearIfIdle && service != null) {
            postDeferredToMain(() -> {
                boolean hasNative, showingOurs;
                synchronized (LOCK) { hasNative = gboardHasNativeCandidates; showingOurs = nativeSuggestionsActive; }
                if (!hasNative && !showingOurs && activeTranslationUndo == null && activeAiRewriteUndo == null) {
                    triggerNativeStripUpdate(service, false);
                }
            });
        }
    }

    private static boolean revertPendingAiRewriteUndo(InputMethodService service, PendingAiRewriteUndo undo) {
        if (service == null || undo == null || undo.rewrittenText.isEmpty() || isLiveEditorSensitiveOrIncognito(service)) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) return false;
        CharSequence before = ic.getTextBeforeCursor(undo.rewrittenText.length(), 0);
        return before != null && undo.rewrittenText.equals(before.toString()) && batchReplace(ic, true, undo.rewrittenText.length(), 0, false, undo.originalText);
    }

    static void onNonShiftKeyPressed(Object serviceObj, int keyCode) {
        dismissActiveUndoChips(serviceObj instanceof InputMethodService ims ? ims : getActiveService(), true);
        if (keyCode != KeyEvent.KEYCODE_DEL) pendingSuggestionUndo = null;
        if (keyCode != KeyEvent.KEYCODE_DEL && keyCode >= 0) return;
        synchronized (LOCK) { activeStripSnapshot = null; }
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        if (keyCode < 0) {
            armedStripCaseContextKey = null;
            if (RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE) {
                RamblerSwiftKeyStripCase.setShiftCaseMode(serviceObj, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
            }
        }
    }

    static int tryCommitCenterOnSpacebar(Object serviceObj, boolean allowQuickPredict) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(serviceObj instanceof InputMethodService ims)) return 0;
        boolean noSuggest, phoneField, emailField; GboardStripSnapshot snap;
        synchronized (LOCK) { noSuggest = noSuggestSession; phoneField = phoneFieldSession; emailField = emailFieldSession; snap = activeStripSnapshot; }
        if (noSuggest || phoneField || isLiveEditorSensitiveOrIncognito(ims)) return 0;
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) return 0;
        CharSequence beforeRaw = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0), afterRaw = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        CharSequence before = beforeRaw == null ? "" : beforeRaw, after = afterRaw == null ? "" : afterRaw;
        int mode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
        long liveShift = readLiveKeyboardShiftState(ims);
        int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
        String liveCtx = stripCaseContextKey(before, after);
        boolean snapValid = snap != null && (snap.contextKey.isEmpty() || liveCtx.isEmpty() || liveCtx.equals(snap.contextKey));

        if (mode != RamblerSwiftKeyStripCase.CASE_NONE && liveLengths != null) {
            String touching = sliceWord(before, after, liveLengths[0], liveLengths[1]);
            String bestWord = extractBestCandidateTextForSpacebar(snapValid ? snap : null);
            String target = (bestWord != null && RamblerSwiftKeyStripCase.isRecasable(bestWord)) ? bestWord : touching;
            if (target != null && RamblerSwiftKeyStripCase.isRecasable(target)) {
                boolean appendSpace = after.length() == 0 || (!Character.isWhitespace(after.charAt(0)) && after.charAt(0) != '\u00A0');
                String commit = RamblerSwiftKeyStripCase.applyCase(target, mode) + (appendSpace ? " " : "");
                boolean keepCaps = mode == RamblerSwiftKeyStripCase.CASE_UPPER;
                if (commitSpaceReplacement(ims, ic, liveLengths[0], liveLengths[1], touching, commit, keepCaps)) return keepCaps ? 2 : 1;
            }
            return 0;
        }
        if (!allowQuickPredict || isUrlOrEmailOrFilterEditor(ims.getCurrentInputEditorInfo(), emailField, before) || !snapValid || snap.bestCandidate == null) return 0;
        String beforeStr = before.toString();
        if (beforeStr.endsWith("  ") || hasMentionOrCommandPrefix(beforeStr)) return 0;
        String bestText = extractBestCandidateTextForSpacebar(snap);
        if (bestText == null || bestText.isEmpty()) return 0;
        if (mode != RamblerSwiftKeyStripCase.CASE_NONE && RamblerSwiftKeyStripCase.isRecasable(bestText)) bestText = RamblerSwiftKeyStripCase.applyCase(bestText, mode);
        int delLeft = liveLengths != null ? liveLengths[0] : 0, delRight = liveLengths != null ? liveLengths[1] : 0;
        String original = liveLengths != null ? sliceWord(before, after, delLeft, delRight) : "";
        boolean hasAfterSpace = after.length() > 0 && Character.isWhitespace(after.charAt(0));
        String commit = bestText + ((hasAfterSpace || !isAutoSpaceEnabled(ims)) ? "" : " ");
        boolean keepCaps = mode == RamblerSwiftKeyStripCase.CASE_UPPER || (mode == RamblerSwiftKeyStripCase.CASE_NONE && RamblerSwiftKeyStripCase.isCapsLockState(liveShift));
        return commitSpaceReplacement(ims, ic, delLeft, delRight, original, commit, keepCaps) ? (keepCaps ? 2 : 1) : 0;
    }

    static boolean tryExpandShortcutOnSpacebar(Object serviceObj) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(serviceObj instanceof InputMethodService ims)) return false;
        boolean noSuggest, phoneField;
        synchronized (LOCK) { noSuggest = noSuggestSession; phoneField = phoneFieldSession; }
        if (noSuggest || phoneField || isLiveEditorSensitiveOrIncognito(ims)) return false;
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) return false;
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        RamblerSwiftKeyShortcutsStore.ActiveMatch match = (before == null || before.length() == 0) ? null : RamblerSwiftKeyShortcutsStore.matchBeforeCursor(ims, before, 1);
        if (match == null || match.matches == null || match.matches.isEmpty() || match.deleteCount <= 0) return false;
        RamblerSwiftKeyShortcutsStore.Shortcut sc = match.matches.get(0);
        if (sc == null || sc.trigger == null || !sc.trigger.equalsIgnoreCase(match.triggerPrefix)) return false;
        CharSequence after = ic.getTextAfterCursor(2, 0);
        if (after != null && after.length() > 0 && (Character.isLetterOrDigit(after.charAt(0)) || after.charAt(0) == '\'' || after.charAt(0) == '\u2019')) return false;
        boolean noSpace = RamblerAtMentionStore.isValidFullEmail(sc.expansion) || sc.expansion.contains("\n");
        String commit = computeCommitText(NativeMentionTag.shortcut(sc.expansion, sc.trigger, noSpace, sc.pinned), after, isAutoSpaceEnabled(ims), RamblerStripMacroResolver.activeClock());
        if (!batchReplace(ic, true, match.deleteCount, 0, false, commit)) return false;
        noteSwiftKeyStripCommit(ims);
        pendingSuggestionUndo = new PendingSuggestionUndo(match.triggerPrefix, commit, SystemClock.uptimeMillis());
        boolean keepCaps = RamblerSwiftKeyStripCase.currentShiftCaseMode() == RamblerSwiftKeyStripCase.CASE_UPPER
                || RamblerSwiftKeyStripCase.isCapsLockState(readLiveKeyboardShiftState(ims));
        clearStripAfterExternalCommit(ims, !keepCaps, true);
        recordSwiftKeySuggestionAccepted(ims);
        return true;
    }

    static boolean tryUndoLastSuggestionOnBackspace(Object serviceObj) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(serviceObj instanceof InputMethodService ims)) return false;
        PendingSuggestionUndo undo = pendingSuggestionUndo;
        if (undo == null || undo.committedText.isEmpty()) return false;
        if ((SystemClock.uptimeMillis() - undo.createdAtMs) > SUGGESTION_UNDO_WINDOW_MS || isLiveEditorSensitiveOrIncognito(ims)) { pendingSuggestionUndo = null; return false; }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) { pendingSuggestionUndo = null; return false; }
        CharSequence before = ic.getTextBeforeCursor(Math.max(TEXT_LOOKBACK, undo.committedText.length() + 8), 0);
        if (before == null || !before.toString().endsWith(undo.committedText)) { pendingSuggestionUndo = null; return false; }
        pendingSuggestionUndo = null;
        boolean ok = batchReplace(ic, true, undo.committedText.length(), 0, true, undo.originalText);
        if (ok) clearStripAfterExternalCommit(ims, !RamblerSwiftKeyStripCase.isCapsLockState(readLiveKeyboardShiftState(ims)), false);
        return ok;
    }

    private static boolean commitSpaceReplacement(InputMethodService ims, InputConnection ic, int delLeft, int delRight, String original, String commit, boolean keepCapsLock) {
        if (!batchReplace(ic, true, delLeft, delRight, true, commit)) return false;
        noteSwiftKeyStripCommit(ims);
        pendingSuggestionUndo = new PendingSuggestionUndo(original, commit, SystemClock.uptimeMillis());
        clearStripAfterExternalCommit(ims, !keepCapsLock, true);
        recordSwiftKeySuggestionAccepted(ims);
        return true;
    }

    private static void clearStripAfterExternalCommit(InputMethodService service, boolean clearShiftKey, boolean dismissStrip) {
        armedStripCaseContextKey = null; clearStripCaseState();
        synchronized (LOCK) { gboardHasNativeCandidates = false; clearPendingLocked(); clearActiveStripLocked(false); }
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
        if (clearShiftKey) syncKeyboardShiftState(service, RamblerSwiftKeyStripCase.CASE_NONE);
        if (dismissStrip) postDeferredToMain(() -> { boolean hasNext; synchronized (LOCK) { hasNext = gboardHasNativeCandidates; } if (!hasNext) triggerNativeStripUpdate(service, false); });
    }

    private static boolean hasActiveSelection(InputConnection ic) { CharSequence sel = ic.getSelectedText(0); return sel != null && sel.length() > 0; }

    private static String sliceWord(CharSequence before, CharSequence after, int leftLen, int rightLen) {
        StringBuilder sb = new StringBuilder(Math.max(0, leftLen + rightLen));
        if (leftLen > 0 && before != null && before.length() >= leftLen) sb.append(before, before.length() - leftLen, before.length());
        if (rightLen > 0 && after != null && after.length() >= rightLen) sb.append(after, 0, rightLen);
        return sb.toString();
    }

    private static String extractBestCandidateTextForSpacebar(GboardStripSnapshot snap) {
        NativeBridgeHandles handles = cachedHandles;
        if (snap == null || snap.bestCandidate == null || handles == null) return null;
        BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
        if (!RamblerSwiftKeyStripRecase.isRecasableRenderStyle(adapter.getRenderStyle(snap.bestCandidate))) return null;
        CharSequence cs = adapter.getText(snap.bestCandidate);
        String text = cs == null ? null : cs.toString();
        return (text == null || text.trim().isEmpty()) ? null : text;
    }

    private static boolean hasMentionOrCommandPrefix(String beforeStr) {
        for (int i = beforeStr.length() - 1; i >= 0 && !Character.isWhitespace(beforeStr.charAt(i)); i--) {
            char c = beforeStr.charAt(i);
            if (c == '@' || c == '/' || c == '#' || c == ':') return true;
        }
        return false;
    }

    private static boolean isUrlOrEmailOrFilterEditor(EditorInfo info, boolean emailField, CharSequence before) {
        if (emailField) return true;
        if (info != null && (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT) {
            int var = info.inputType & InputType.TYPE_MASK_VARIATION;
            if (var == InputType.TYPE_TEXT_VARIATION_URI || var == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS || var == InputType.TYPE_TEXT_VARIATION_FILTER) return true;
        }
        if (before == null) return false;
        String s = before.toString();
        int ws = s.length() - 1;
        while (ws >= 0 && !Character.isWhitespace(s.charAt(ws))) ws--;
        String tok = s.substring(ws + 1).toLowerCase(Locale.US);
        return tok.contains("://") || tok.startsWith("www.") || tok.contains("@");
    }

    static void restoreStripCaseCandidatesDirect(InputMethodService service) { restoreStripCaseCandidatesDirect(service, true); }

    static void restoreStripCaseCandidatesDirect(InputMethodService service, boolean syncShiftKey) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS && !RamblerSwiftKeyStripRecase.hasMutations()) return;
        if (service != null && syncShiftKey) { refreshForStripCaseChange(service, true); return; }
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        synchronized (LOCK) { if (service == null) activeStripSnapshot = null; clearCaseRenderKeyLocked(); }
    }

    private static boolean triggerNativeStripUpdateWithPendingFlag(InputMethodService service, boolean hasCandidates) {
        pendingStripCaseRender = true; stripCaseRenderApplied = false;
        try { triggerNativeStripUpdate(service, hasCandidates); return stripCaseRenderApplied; }
        finally { pendingStripCaseRender = false; stripCaseRenderApplied = false; }
    }

    private static void handleNativeDelete(InputMethodService service, NativeMentionTag tag) {
        if (tag.isShortcut || tag.stripCase || tag.isDynamicMacro || tag.isSmartReply
                || tag.isContextSuggestion || tag.isAiRewriteUndo || tag.isTranslationUndo) return;
        if (RamblerAtMentionStore.forgetToken(service, tag.token)) {
            try { Toast.makeText(service, "Removed " + tag.token, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
        }
        synchronized (LOCK) { lastNativeRenderKey = null; }
        boolean stillHas = hasActiveSuggestionsNow(service);
        synchronized (LOCK) { nativeSuggestionsActive = stillHas; }
        triggerNativeStripUpdate(service, stillHas);
    }

    static String computeLearnedDedupKey(String token, int relativePos, int beforeLen, int cursorOffset) {
        String lower = token.toLowerCase(Locale.US);
        if (relativePos < 0) return lower + "#fallback";
        if (cursorOffset >= beforeLen) return lower + "#" + ((cursorOffset - beforeLen) + relativePos);
        return beforeLen < TEXT_LOOKBACK ? (lower + "#" + relativePos) : (lower + "#window");
    }

    private static void scheduleCoalescedRefresh(InputMethodService service) {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() == main) {
                boolean wasScheduled;
                synchronized (LOCK) { wasScheduled = refreshScheduled; refreshScheduled = false; }
                if (wasScheduled) cancelScheduledRefresh();
                runCoalescedRefreshOnMain(service);
                return;
            }
            boolean shouldPost;
            synchronized (LOCK) { shouldPost = !refreshScheduled; refreshScheduled = true; }
            if (shouldPost) {
                if (main != null) mainHandler().post(COALESCED_REFRESH_RUNNABLE);
                else synchronized (LOCK) { refreshScheduled = false; }
            }
        } catch (Throwable ignored) {}
    }

    private static void runCoalescedRefreshOnMain(InputMethodService service) {
        synchronized (LOCK) { if (refreshInProgress) { refreshPendingRerun = true; return; } refreshInProgress = true; }
        try {
            for (InputMethodService current = service; current != null; ) {
                refreshNativeStrip(current);
                synchronized (LOCK) { if (!refreshPendingRerun) break; refreshPendingRerun = false; current = activeService.get(); }
            }
        } finally { synchronized (LOCK) { refreshInProgress = false; refreshPendingRerun = false; } }
    }

    private static void cancelScheduledRefresh() {
        try { if (Looper.getMainLooper() != null) mainHandler().removeCallbacks(COALESCED_REFRESH_RUNNABLE); } catch (Throwable ignored) {}
    }

    static boolean containsLearnableTriggerChar(CharSequence text) {
        if (text == null) return false;
        for (int i = 0, len = text.length(); i < len; i++) {
            char ch = text.charAt(i);
            if (ch == '@' || ch == '#' || ch == '/' || (ch >= '0' && ch <= '9')) return true;
        }
        return false;
    }

    static boolean hasPotentialStripTrigger(CharSequence beforeCursor, boolean emailField, boolean phoneField) {
        if (beforeCursor == null) return false;
        int end = beforeCursor.length();
        if (end == 0 || Character.isWhitespace(beforeCursor.charAt(end - 1))) return false;
        int minStart = Math.max(0, end - RamblerAtMentionStore.MAX_TOKEN_LENGTH), nonWsLen = 0;
        for (int i = end - 1; i >= minStart; i--) {
            char ch = beforeCursor.charAt(i);
            if (Character.isWhitespace(ch)) break;
            nonWsLen++;
            if (ch >= '0' && ch <= '9') return true;
            if (!phoneField && (ch == '@' || ch == '#' || ch == '/' || ch == '.' || ch == '_' || ch == '+')) return true;
        }
        return emailField && !phoneField && nonWsLen >= 2;
    }

    private static boolean canHaveStripCandidates(Context context, CharSequence beforeCursor,
            boolean emailField, boolean phoneField, boolean atMentionsEnabled, boolean shortcutsActive) {
        if (!phoneField && context != null && RamblerBanglaAiSettings.readSmartRepliesEnabled(context) && isEmptyOrQuotedPrompt(beforeCursor)) return true;
        if (beforeCursor == null || beforeCursor.length() == 0) return false;
        if (atMentionsEnabled && hasPotentialStripTrigger(beforeCursor, emailField, phoneField)) return true;
        if (shortcutsActive) {
            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = RamblerSwiftKeyShortcutsStore.readShortcuts(context);
            if (!shortcuts.isEmpty() && RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, beforeCursor, 1) != null) return true;
        }
        if (!phoneField && allowEnglishPhrases(context)
                && !RamblerEnglishPhraseSuggester.suggest(beforeCursor, 1).isEmpty()) return true;
        return !phoneField && context != null && RamblerBanglaAiSettings.readContextSuggestionsEnabled(context)
                && RamblerBanglaContextSuggester.hasTriggerContext(beforeCursor);
    }

    private static void refreshNativeStrip(InputMethodService service) {
        try {
            boolean noLearn, phoneField, emailField, wasShowing, hadPending; int hadPendingLen;
            synchronized (LOCK) {
                if (noSuggestSession || activeService.get() != service) return;
                noLearn = noLearnSession; phoneField = phoneFieldSession; emailField = emailFieldSession;
                wasShowing = nativeSuggestionsActive; hadPending = pendingToken != null; hadPendingLen = pendingBeforeLen;
            }
            boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            boolean shiftCaseActive = !phoneField && RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE;
            boolean smartRepliesOn = !phoneField && RamblerBanglaAiSettings.readSmartRepliesEnabled(service);
            boolean contextOn = !phoneField && (RamblerBanglaAiSettings.readContextSuggestionsEnabled(service) || englishPhraseSuggestionsActive());
            boolean styleLearnOn = !noLearn && !phoneField && RamblerBanglaAiSettings.readStyleLearningEnabled(service);
            boolean clearedUndo = validateActiveUndoChipsAgainstEditor(service);
            boolean hasUndoChip = activeTranslationUndo != null || activeAiRewriteUndo != null;
            if (!atMentionsEnabled && !shortcutsActive && !shiftCaseActive && !smartRepliesOn && !contextOn && !styleLearnOn && !hasUndoChip) {
                if (clearedUndo && !gboardHasNativeCandidates) triggerNativeStripUpdate(service, false);
                return;
            }
            if (isLiveEditorSensitiveOrIncognito(service)) { synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); } return; }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) return;
            CharSequence beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            int cursorOffset = latestSelectionStart;
            String beforeStr = beforeCursor == null ? "" : beforeCursor.toString();

            if (beforeStr.isEmpty()) {
                pendingSuggestionUndo = null;
                CharSequence after0 = (!noLearn && hadPending && hadPendingLen > 1) ? ic.getTextAfterCursor(1, 0) : null;
                boolean fieldEmpty = after0 == null || after0.length() == 0, shouldFlush;
                synchronized (LOCK) {
                    shouldFlush = !noLearn && hadPending && hadPendingLen > 1 && fieldEmpty && pendingToken != null && pendingBeforeLen > 1;
                    activeStripSnapshot = null; gboardHasNativeCandidates = false; sessionLearnedKeys.clear();
                    if (!shouldFlush) clearPendingLocked();
                }
                boolean resetCase = armedStripCaseContextKey != null && !armedStripCaseContextKey.equals("\u0000");
                armedStripCaseContextKey = null; RamblerSwiftKeyStripRecase.setHasMutations(false);
                if (resetCase && shiftCaseActive) RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
                if (shouldFlush) flushPendingToken(service);
                if (hasUndoChip) { if (!isUndoChipAlreadyRendered()) triggerNativeStripUpdate(service, false); return; }
                if (smartRepliesOn) {
                    ResolvedCandidates emptyReplies = resolveBanglaAiStripCandidates(service, "", MAX_CANDIDATES, phoneField, false);
                    if (emptyReplies != null && !emptyReplies.specs.isEmpty()) {
                        boolean rendered;
                        synchronized (LOCK) { rendered = nativeSuggestionsActive && emptyReplies.renderKey.equals(lastNativeRenderKey); }
                        if (!rendered) triggerNativeStripUpdate(service, true);
                        return;
                    }
                }
                if (clearedUndo && !gboardHasNativeCandidates) triggerNativeStripUpdate(service, false);
                else dismissNativeStripIfShowing(service);
                return;
            }
            if (styleLearnOn) maybeObserveCompletedSentenceForStyle(service, beforeStr, cursorOffset);
            if (hasUndoChip) { if (!isUndoChipAlreadyRendered()) triggerNativeStripUpdate(service, false); return; }

            GboardStripSnapshot snapBeforeCtx;
            synchronized (LOCK) { snapBeforeCtx = activeStripSnapshot; }
            CharSequence liveAfterForCtx = null;
            if (shiftCaseActive || (snapBeforeCtx != null && !snapBeforeCtx.contextKey.isEmpty()) || armedStripCaseContextKey != null) {
                liveAfterForCtx = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
                String liveCtx = stripCaseContextKey(beforeStr, liveAfterForCtx);
                boolean snapMismatch = snapBeforeCtx != null && !snapBeforeCtx.contextKey.isEmpty() && !liveCtx.equals(snapBeforeCtx.contextKey);
                if (snapMismatch) { synchronized (LOCK) { if (activeStripSnapshot == snapBeforeCtx) activeStripSnapshot = null; } RamblerSwiftKeyStripRecase.setHasMutations(false); }
                if ((snapMismatch || (armedStripCaseContextKey != null && !armedStripCaseContextKey.equals(liveCtx))) && shiftCaseActive) {
                    boolean keepCaps = RamblerSwiftKeyStripCase.currentShiftCaseMode() == RamblerSwiftKeyStripCase.CASE_UPPER
                            && RamblerSwiftKeyStripCase.isCapsLockState(readLiveKeyboardShiftState(service));
                    armedStripCaseContextKey = null;
                    RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE, false, !keepCaps);
                    shiftCaseActive = false;
                }
            }
            if (!noLearn && atMentionsEnabled) {
                if (containsLearnableTriggerChar(beforeStr)) learnTokensFromBeforeCursor(service, beforeStr, cursorOffset);
                else if (hadPending) synchronized (LOCK) { clearPendingLocked(); }
            }
            if (!canHaveStripCandidates(service, beforeStr, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
                if (shiftCaseActive) {
                    GboardStripSnapshot snap; boolean hasNative; String renderKey;
                    synchronized (LOCK) { snap = activeStripSnapshot; hasNative = gboardHasNativeCandidates; renderKey = lastNativeRenderKey; }
                    if (snap != null || hasNative || (renderKey != null && renderKey.startsWith(CASE_NATIVE_KEY_PREFIX))) return;
                } else { if (wasShowing) dismissNativeStripIfShowing(service); return; }
            }
            ResolvedCandidates resolved = resolveCandidates(service, beforeStr, (shiftCaseActive && liveAfterForCtx != null) ? liveAfterForCtx : "",
                    MAX_CANDIDATES, emailField, phoneField, atMentionsEnabled, shortcutsActive, shiftCaseActive);
            if (resolved == null || resolved.specs.isEmpty()) { dismissNativeStripIfShowing(service); return; }
            boolean alreadyRendered;
            synchronized (LOCK) { alreadyRendered = nativeSuggestionsActive && resolved.renderKey.equals(lastNativeRenderKey); }
            if (!alreadyRendered) {
                if (resolved.renderKey.startsWith("case|")) triggerNativeStripUpdateWithPendingFlag(service, true);
                else triggerNativeStripUpdate(service, true);
            }
        } catch (Throwable ignored) {}
    }

    private static void dismissNativeStripIfShowing(InputMethodService service) {
        boolean showingNow;
        synchronized (LOCK) { showingNow = clearActiveStripLocked(false); }
        if (showingNow) triggerNativeStripUpdate(service, false);
    }

    static void learnTokensFromBeforeCursor(Context context, String beforeStr, int cursorOffset) {
        if (context == null || beforeStr == null || beforeStr.isEmpty()) return;
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) { synchronized (LOCK) { clearPendingLocked(); } return; }
        boolean hashtagsOn = RamblerAtMentionStore.isHashtagsEnabled(context);
        List<String> completed = RamblerAtMentionStore.extractCompletedTokens(beforeStr);
        int searchFrom = 0, prevPos = 0; String prevToken = null;
        for (String token : completed) {
            boolean fromEmail = prevToken != null && token.startsWith("@") && RamblerAtMentionStore.isValidFullEmail(prevToken)
                    && prevToken.toLowerCase(Locale.US).endsWith(token.toLowerCase(Locale.US));
            int pos = beforeStr.indexOf(token, fromEmail ? prevPos : searchFrom);
            if (pos >= 0) { prevPos = pos; searchFrom = Math.max(searchFrom, pos + token.length()); }
            prevToken = token;
            if (token.startsWith("#") && !hashtagsOn) continue;
            boolean isNew;
            synchronized (LOCK) { isNew = addSessionLearnedKeyLocked(computeLearnedDedupKey(token, pos, beforeStr.length(), cursorOffset)); }
            if (isNew) {
                if (token.startsWith("@")) RamblerAtMentionStore.recordToken(context, token, fromEmail ? RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN : RamblerAtMentionStore.EntryKind.AT_MENTION);
                else RamblerAtMentionStore.recordToken(context, token);
            }
        }
        String pending = RamblerAtMentionStore.extractPendingToken(beforeStr);
        if (pending != null && pending.startsWith("#") && !hashtagsOn) pending = null;
        if (pending != null) {
            String pendingKey = computeLearnedDedupKey(pending, beforeStr.lastIndexOf(pending), beforeStr.length(), cursorOffset);
            synchronized (LOCK) { if (sessionLearnedKeys.contains(pendingKey)) pending = null; }
        }
        synchronized (LOCK) { if (pending != null) { pendingToken = pending; pendingBeforeLen = beforeStr.length(); } else clearPendingLocked(); }
    }

    private static boolean hasActiveSuggestionsNow(InputMethodService service) {
        if (service == null || isLiveEditorSensitiveOrIncognito(service)) return false;
        validateActiveUndoChipsAgainstEditor(service);
        if (activeTranslationUndo != null || activeAiRewriteUndo != null) return true;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;
        boolean emailField, phoneField;
        synchronized (LOCK) { if (noSuggestSession) return false; emailField = emailFieldSession; phoneField = phoneFieldSession; }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service), shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
        if (!canHaveStripCandidates(service, before, emailField, phoneField, atMentionsEnabled, shortcutsActive)) return false;
        ResolvedCandidates resolved = resolveCandidates(service, before, "", 1, emailField, phoneField, atMentionsEnabled, shortcutsActive, false);
        return resolved != null && !resolved.specs.isEmpty();
    }

    static boolean isStripFeatureActive(Context context) {
        return activeTranslationUndo != null || activeAiRewriteUndo != null || RamblerAtMentionStore.isEnabled(context)
                || RamblerSwiftKeyShortcutsStore.isActive(context) || RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE
                || (context != null && (RamblerBanglaAiSettings.readSmartRepliesEnabled(context) || RamblerBanglaAiSettings.readContextSuggestionsEnabled(context) || RamblerBanglaAiSettings.readStyleLearningEnabled(context)))
                || englishPhraseSuggestionsActive();
    }

    static boolean isLiveEditorSensitiveOrIncognito(InputMethodService service) {
        if (RamblerTextPipeline.isManualIncognitoActive()) return true;
        if (service == null) return false;
        try { EditorInfo liveInfo = service.getCurrentInputEditorInfo(); return liveInfo != null && RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo); }
        catch (Throwable ignored) { return true; }
    }

    static boolean shouldDisableLearning(EditorInfo info) { return info == null || RamblerTextPipeline.isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(info) || isNumericOnlyField(info); }
    static boolean shouldDisableSuggestions(EditorInfo info) { return info == null || RamblerTextPipeline.isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(info) || (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER; }
    static boolean isPhoneInputField(EditorInfo info) { return info != null && !RamblerTextPipeline.isSensitiveOrIncognitoField(info) && (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_PHONE; }
    static boolean isNoLearnSessionForTesting() { synchronized (LOCK) { return noLearnSession; } }
    static boolean isNoSuggestSessionForTesting() { synchronized (LOCK) { return noSuggestSession; } }
    static String pendingTokenForTesting() { synchronized (LOCK) { return pendingToken; } }
    static void trackPendingTokenForTesting(String token, int beforeLen) { synchronized (LOCK) { pendingToken = token; pendingBeforeLen = beforeLen; } }
    static void onSelectionStateForPending(boolean collapsed) { if (!collapsed) synchronized (LOCK) { clearPendingLocked(); } }
    static boolean shouldFlushPendingOnEmptyBefore(CharSequence afterCursor, boolean noLearn) {
        synchronized (LOCK) { return !noLearn && (afterCursor == null || afterCursor.length() == 0) && pendingToken != null && pendingBeforeLen > 1; }
    }

    static void resetSessionForTesting() {
        synchronized (LOCK) { resetSessionStateLocked(true, true, false, false, true, true); refreshInProgress = false; }
        pendingSuggestionUndo = null; activeTranslationUndo = null; activeAiRewriteUndo = null; undoArmedBeforeTail = null; armedStripCaseContextKey = null;
        RamblerVoiceTranslateRuntime.clearPendingUndo();
        swiftKeyStripCacheReadMs = 0L; cachedSwiftKeyStripOrQuickPredict = false; swiftKeyReflectionProbed = false;
        cachedSwiftKeyReadEnabled = cachedSwiftKeyReadTypingStats = cachedSwiftKeyReadAutoSpace =
                cachedSwiftKeyReadShiftCase = cachedSwiftKeyReadQuickPredict = cachedSwiftKeyOnSuggestionAccepted = null;
        cachedSwiftKeyNoteNativeSuggestion = cachedSwiftKeyNoteStripCommit = cachedSwiftKeyNoteStripCommitAnchored = null;
        cachedHandles = null; cachedFailedHandlesLoader = null; cachedFailedCandidateClass = cachedFailedBuilderClass = null;
        cachedTextCandidatesUpdatedMethod = cachedImeActiveBundleMethod = null; cachedTextCandidatesUpdatedOwner = cachedImeActiveBundleOwner = null;
        DELEGATE_BUNDLE_FIELDS.clear();
        SLOT_WRAPPER_CAND.clear(); SLOT_EVT_KEY_DATA.clear(); SLOT_KEY_CODE.clear(); SLOT_KEY_PAYLOAD.clear();
        RamblerReflect.clearCache(); RamblerSwiftKeyStripRecase.resetForTesting();
    }

    private static boolean isNumericOnlyField(EditorInfo info) {
        if (info == null) return false;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        return cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE;
    }

    private static boolean isEmailInputField(EditorInfo info) {
        if (info == null) return false;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS, var = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS || var == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)) return true;
        String hint = info.hintText != null ? info.hintText.toString().toLowerCase(Locale.US) : "";
        return hint.contains("email") || hint.contains("e-mail");
    }

    public static void refreshForStripCaseChange(InputMethodService service) { refreshForStripCaseChange(service, true); }

    public static void refreshForStripCaseChange(InputMethodService service, boolean syncShiftKey) {
        if (service == null || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) return;
        postDeferredToMain(() -> {
            boolean blocked, phoneField, wasFallback; GboardStripSnapshot snap;
            synchronized (LOCK) {
                blocked = noSuggestSession; phoneField = phoneFieldSession;
                wasFallback = lastNativeRenderKey != null && lastNativeRenderKey.startsWith("case|");
                if (!blocked) lastNativeRenderKey = null;
                snap = activeStripSnapshot;
            }
            if (blocked || isLiveEditorSensitiveOrIncognito(service)) return;
            int mode = phoneField ? RamblerSwiftKeyStripCase.CASE_NONE : RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (syncShiftKey && !phoneField) syncKeyboardShiftState(service, mode);
            InputConnection liveIc = service.getCurrentInputConnection();
            CharSequence liveBefore = liveIc != null ? liveIc.getTextBeforeCursor(TEXT_LOOKBACK, 0) : null, liveAfter = liveIc != null ? liveIc.getTextAfterCursor(TEXT_LOOKBACK, 0) : null;
            String liveCtx = stripCaseContextKey(liveBefore, liveAfter);
            int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(liveBefore, liveAfter);
            if (!phoneField && snap != null && !snap.contextKey.isEmpty() && !liveCtx.isEmpty() && !liveCtx.equals(snap.contextKey)) {
                synchronized (LOCK) { if (activeStripSnapshot == snap) activeStripSnapshot = null; }
                snap = null;
            }
            if (!phoneField && snap != null) {
                if (triggerNativeStripUpdateWithPendingFlag(service, true)) return;
                Object bundle = resolveActiveBundle(service);
                NativeBridgeHandles handles = bundle == null ? null : resolveHandles(bundle.getClass().getClassLoader());
                Object controller = handles == null ? null : resolveStripController(handles, bundle);
                if (controller != null) applySnapshotForCaseMode(handles, controller, snap, mode,
                        liveLengths != null ? liveLengths[0] : snap.leftLen, liveLengths != null ? liveLengths[1] : snap.rightLen);
                return;
            }
            if (!phoneField && mode != RamblerSwiftKeyStripCase.CASE_NONE && liveIc != null && RamblerSwiftKeyStripCase.buildCaseCandidates(liveBefore, liveAfter, 1) != null) {
                triggerNativeStripUpdateWithPendingFlag(service, true); return;
            }
            RamblerSwiftKeyStripRecase.setHasMutations(false);
            synchronized (LOCK) { clearActiveStripLocked(false); }
            if (wasFallback) triggerNativeStripUpdateWithPendingFlag(service, false);
        });
    }

    static String applyPrefixReplacement(CharSequence beforeCursor, String replacementToken, boolean emailField, boolean noTrailingSpace) {
        if (beforeCursor == null || replacementToken == null) return beforeCursor == null ? "" : beforeCursor.toString();
        RamblerAtMentionStore.ActivePrefix current = RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (current == null || current.deleteCount <= 0 || current.deleteCount > beforeCursor.length()) return beforeCursor.toString();
        return beforeCursor.subSequence(0, beforeCursor.length() - current.deleteCount).toString() + (noTrailingSpace ? replacementToken : (replacementToken + " "));
    }

    static ResolvedCandidates resolveCandidatesForInput(Context context, CharSequence beforeCursor, CharSequence afterCursor, int limit, boolean emailField, boolean sensitive) {
        if (sensitive || context == null || limit <= 0) return null;
        if (beforeCursor == null || (beforeCursor.length() == 0 && !RamblerBanglaAiSettings.readSmartRepliesEnabled(context))) return null;
        return resolveCandidates(context, beforeCursor, afterCursor, limit, emailField, false,
                RamblerAtMentionStore.isEnabled(context), RamblerSwiftKeyShortcutsStore.isActive(context), true);
    }

    private static ResolvedCandidates resolveCandidates(Context context, CharSequence beforeCursor, CharSequence afterCursor, int limit,
            boolean emailField, boolean phoneField, boolean atMentionsEnabled, boolean shortcutsActive, boolean includeStripCaseFallback) {
        if (context == null || limit <= 0) return null;
        boolean prioritizeBnAi = !phoneField && RamblerBanglaAiSettings.readPrioritizeContextChips(context);
        ResolvedCandidates primary = null;
        if (beforeCursor != null && beforeCursor.length() > 0) {
            primary = resolveCandidatesPure(
                    atMentionsEnabled ? RamblerAtMentionStore.readEntries(context) : Collections.emptyList(),
                    (!phoneField && shortcutsActive) ? RamblerSwiftKeyShortcutsStore.readShortcuts(context) : Collections.emptyList(),
                    beforeCursor, afterCursor, limit, emailField, phoneField, atMentionsEnabled,
                    atMentionsEnabled && RamblerAtMentionStore.isHashtagsEnabled(context),
                    atMentionsEnabled && RamblerAtMentionStore.isMacrosEnabled(context),
                    false, RamblerStripMacroResolver.activeClock(), includeStripCaseFallback);
        }
        if (prioritizeBnAi) {
            if (primary != null && primary.renderKey != null && primary.renderKey.startsWith("case|")) return primary;
            ResolvedCandidates bnAi = resolveBanglaAiStripCandidates(context, beforeCursor, limit, phoneField, false);
            if (bnAi != null && !bnAi.specs.isEmpty()) {
                if (primary == null || primary.specs.isEmpty()) return bnAi;
                List<CandidateSpec> merged = new ArrayList<>(limit); Set<String> seen = new LinkedHashSet<>();
                for (CandidateSpec sp : bnAi.specs) if (merged.size() < limit && sp != null && sp.text != null && seen.add(sp.text)) merged.add(sp);
                for (CandidateSpec sp : primary.specs) if (merged.size() < limit && sp != null && sp.text != null && seen.add(sp.text)) merged.add(sp);
                return merged.isEmpty() ? null : new ResolvedCandidates("bnai-prio|" + bnAi.renderKey + "|" + primary.renderKey, bnAi.deleteCount, merged);
            }
        }
        return (primary != null && !primary.specs.isEmpty()) ? primary : resolveBanglaAiStripCandidates(context, beforeCursor, limit, phoneField, false);
    }

    private static List<Object> buildBlendedBanglaAiAppendList(NativeBridgeHandles handles, ResolvedCandidates bnAi, List<?> stockCandidates) {
        List<Object> merged = new ArrayList<>(bnAi.specs.size() + (stockCandidates == null ? 0 : stockCandidates.size()));
        Set<String> seen = new LinkedHashSet<>();
        BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
        int firstStockIdx = -1;
        if (stockCandidates != null) {
            for (int i = 0; i < stockCandidates.size(); i++) {
                Object orig = stockCandidates.get(i);
                if (orig == null) continue;
                merged.add(orig);
                CharSequence txt = adapter.getText(orig);
                if (txt != null) seen.add(txt.toString());
                firstStockIdx = i;
                break;
            }
        }
        int insertedBnAi = 0;
        for (int i = 0; i < bnAi.specs.size() && insertedBnAi < 2; i++) {
            CandidateSpec spec = bnAi.specs.get(i);
            if (spec == null || spec.text == null || seen.contains(spec.text)) continue;
            Object cand = buildCandidateViaBuilder(handles, spec.text, spec.deletable, merged.size(), spec.tag);
            if (cand != null) { merged.add(cand); seen.add(spec.text); insertedBnAi++; }
        }
        if (stockCandidates != null && firstStockIdx >= 0) {
            for (int i = firstStockIdx + 1; i < stockCandidates.size(); i++) {
                Object orig = stockCandidates.get(i);
                if (orig == null) continue;
                CharSequence txt = adapter.getText(orig);
                if (txt == null || !seen.contains(txt.toString())) { merged.add(orig); if (txt != null) seen.add(txt.toString()); }
            }
        }
        return merged;
    }

    private static List<Object> buildPrioritizedBanglaAiAppendList(NativeBridgeHandles handles, ResolvedCandidates bnAi, List<?> stockCandidates) {
        List<Object> merged = new ArrayList<>(bnAi.specs.size() + (stockCandidates == null ? 0 : stockCandidates.size()));
        Set<String> seen = new LinkedHashSet<>();
        for (int i = 0; i < bnAi.specs.size(); i++) {
            CandidateSpec spec = bnAi.specs.get(i);
            Object cand = buildCandidateViaBuilder(handles, spec.text, spec.deletable, i, spec.tag);
            if (cand != null) { merged.add(cand); if (spec.text != null) seen.add(spec.text); }
        }
        if (stockCandidates != null) {
            BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
            for (Object orig : stockCandidates) {
                if (orig == null) continue;
                CharSequence txt = adapter.getText(orig);
                if (txt == null || !seen.contains(txt.toString())) merged.add(orig);
            }
        }
        return merged;
    }

    private static boolean isContextWordChar(char c) {
        return Character.isLetterOrDigit(c) || GboardRamblerPayloadCodec.isBengaliWordChar(c) || isBengaliClusterOrCombiningMark(c) || Character.isSurrogate(c);
    }
    private static boolean isShortcutOrMentionTailChar(char c, boolean isShortcut) {
        return Character.isLetterOrDigit(c) || isBengaliClusterOrCombiningMark(c) || Character.isSurrogate(c) || (!isShortcut && c == '_');
    }
    private static boolean isBengaliClusterOrCombiningMark(char c) {
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK || type == Character.ENCLOSING_MARK
                || (c >= '\u0981' && c <= '\u0983') || c == '\u09BC' || (c >= '\u09BE' && c <= '\u09CD')
                || c == '\u09D7' || (c >= '\u09E2' && c <= '\u09E3') || c == '\u200C' || c == '\u200D';
    }

    static boolean englishPhraseSuggestionsActive() {
        return GboardRamblerScriptFix.isEnglishUsKeyboard();
    }

    private static boolean allowEnglishPhrases(Context context) {
        if (!englishPhraseSuggestionsActive()) return false;
        if (!(context instanceof InputMethodService service)) return true;
        EditorInfo info = service.getCurrentInputEditorInfo();
        return info != null && (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                && (info.inputType & InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) == 0 && !isNonChatEditorForEmptyReplies(info);
    }

    static ResolvedCandidates resolveBanglaAiStripCandidates(Context context, CharSequence beforeCursor, int limit, boolean phoneField) {
        return resolveBanglaAiStripCandidates(context, beforeCursor, limit, phoneField, false);
    }

    static ResolvedCandidates resolveBanglaAiStripCandidates(Context context, CharSequence beforeCursor, int limit, boolean phoneField, boolean sensitive) {
        if (sensitive || context == null || phoneField || limit <= 0 || RamblerTextPipeline.isManualIncognitoActive()) return null;
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) return null;
        RamblerBanglaAiSettings.Snapshot ai = RamblerBanglaAiSettings.snapshot(context);
        int cap = Math.min(3, limit);
        boolean banglaLayout = isBanglaLayoutForAiChips();
        if (ai.smartRepliesEnabled && banglaLayout && isEmptyOrQuotedPrompt(beforeCursor)) {
            EditorInfo info = null;
            if (context instanceof InputMethodService ims) try { info = ims.getCurrentInputEditorInfo(); } catch (Throwable ignored) {}
            RamblerBanglaSmartReplyEngine.ContextSource ctxSource = RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(
                    context, info, beforeCursor == null ? "" : beforeCursor.toString());
            String quoted = (ctxSource != null && ctxSource.text != null) ? ctxSource.text : "";
            List<RamblerBanglaSmartReplyEngine.ReplySuggestion> replies = (quoted.isEmpty()
                    && (isNonChatEditorForEmptyReplies(info) || isBrowserEditor(info)))
                    ? null : RamblerBanglaSmartReplyEngine.generateReplies(context, quoted);
            if (replies != null && !replies.isEmpty()) {
                List<CandidateSpec> specs = new ArrayList<>(cap); StringBuilder key = new StringBuilder("bnai-reply");
                for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : replies) {
                    if (specs.size() >= cap) break;
                    if (r == null || r.replyText == null || r.replyText.isEmpty()) continue;
                    String label = (r.label != null && !r.label.isEmpty()) ? r.label : r.replyText;
                    specs.add(new CandidateSpec(r.replyText, NativeMentionTag.smartReply(label, r.replyText, r.tone), false));
                    key.append('|').append(r.replyText);
                }
                if (!specs.isEmpty()) return new ResolvedCandidates(key.toString(), 0, specs);
            }
        }
        if (beforeCursor != null && beforeCursor.length() > 0 && allowEnglishPhrases(context)) {
            List<RamblerBanglaContextSuggester.ContextSuggestion> phrases = RamblerEnglishPhraseSuggester.suggest(beforeCursor, cap);
            if (!phrases.isEmpty()) {
                List<CandidateSpec> specs = new ArrayList<>(cap); StringBuilder key = new StringBuilder("en-phrase");
                for (RamblerBanglaContextSuggester.ContextSuggestion cand : phrases) {
                    EnglishPhraseTag tag = new EnglishPhraseTag(cand);
                    specs.add(new CandidateSpec(cand.label, tag, false));
                    key.append('|').append(tag.token).append(':').append(tag.commitText);
                }
                return new ResolvedCandidates(key.toString(), 0, specs);
            }
        }
        if (ai.contextSuggestionsEnabled && banglaLayout && beforeCursor != null && beforeCursor.length() > 0 && RamblerBanglaContextSuggester.hasTriggerContext(beforeCursor)) {
            List<RamblerBanglaContextSuggester.ContextSuggestion> ctxSugs = RamblerBanglaContextSuggester.suggest(context, beforeCursor, cap);
            if (ctxSugs != null && !ctxSugs.isEmpty()) {
                List<CandidateSpec> specs = new ArrayList<>(cap); StringBuilder key = new StringBuilder("bnai-ctx");
                for (RamblerBanglaContextSuggester.ContextSuggestion cand : ctxSugs) {
                    if (specs.size() >= cap || cand == null) continue;
                    String chipLabel = (cand.label != null && !cand.label.isEmpty()) ? cand.label : cand.commitText;
                    String commit = (cand.commitText != null && !cand.commitText.isEmpty()) ? cand.commitText : chipLabel;
                    if (chipLabel == null || chipLabel.isEmpty() || commit == null || commit.isEmpty()) continue;
                    specs.add(new CandidateSpec(chipLabel, NativeMentionTag.contextSuggestion(chipLabel, commit, cand.deleteCount), false));
                    key.append('|').append(commit).append(':').append(cand.deleteCount);
                }
                if (!specs.isEmpty()) return new ResolvedCandidates(key.toString(), 0, specs);
            }
        }
        return null;
    }

    public static void onActiveKeyboardChanged() {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) return;
        InputMethodService service;
        boolean noSuggest;
        synchronized (LOCK) { service = activeService.get(); noSuggest = noSuggestSession; }
        if (service != null && !noSuggest) scheduleCoalescedRefresh(service);
    }

    /** Generic smart replies without quoted context belong to chat editors; skip browser form fields. */
    private static boolean isBrowserEditor(EditorInfo info) {
        if (info == null || info.packageName == null) return false;
        String p = info.packageName.toLowerCase(Locale.ROOT);
        return p.contains("chrome") || p.contains("firefox") || p.contains("ironfox") || p.contains("mozilla")
                || p.contains("browser") || p.contains("brave") || p.contains("opera") || p.contains("vivaldi")
                || p.contains("microsoft.emmx") || p.contains("microsoft.edge")
                || p.contains("sbrowser") || p.contains("duckduckgo") || p.contains("kiwibrowser")
                || p.contains("fennec") || p.contains("mull") || p.contains("cromite")
                || p.contains("bromite") || p.contains("vanadium") || p.contains("torbrowser")
                || p.contains("viabrowser") || p.contains("yandex.browser") || p.contains("ucmobile")
                || p.contains("phoenix");
    }

    /** Bangla AI smart replies / context chips belong to Bangla and mixed keyboards, never English. */
    private static boolean isBanglaLayoutForAiChips() {
        try {
            if (GboardRamblerScriptFix.isEnglishUsKeyboard()) return false;
            int physical = GboardRamblerScriptFix.activeVoiceKeyboard();
            if (physical == 3) return false;
            if (physical == 1 || physical == 2) return true;
            if (GboardRamblerScriptFix.hasExplicitActiveKeyboard()) return false;
            int subLayout = GboardRamblerScriptFix.physicalSubtypeLayout3();
            if (subLayout != 0) return subLayout != 3;
            return GboardRamblerScriptFix.currentLayout3() != 3;
        } catch (Throwable ignored) { return false; }
    }

    private static boolean isNonChatEditorForEmptyReplies(EditorInfo info) {
        if (info == null) return false;
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEARCH || action == EditorInfo.IME_ACTION_GO) return true;
        if ((info.inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) return false;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        return variation == InputType.TYPE_TEXT_VARIATION_URI
                || variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_FILTER;
    }

    static boolean isEmptyOrQuotedPrompt(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) return true;
        String s = beforeCursor.toString();
        return s.trim().isEmpty() || ((s.endsWith("\n") || s.endsWith("\r")) && !RamblerEnhancementsSettings.isBlank(RamblerBanglaSmartReplyEngine.extractSafeQuotedContext(s)));
    }

    private static boolean isUndoChipAlreadyRendered() {
        synchronized (LOCK) {
            if (!nativeSuggestionsActive || lastNativeRenderKey == null) return false;
            return (activeTranslationUndo != null && lastNativeRenderKey.equals("trans-undo|" + activeTranslationUndo.createdAtMs))
                    || (activeAiRewriteUndo != null && lastNativeRenderKey.equals("ai-undo|" + activeAiRewriteUndo.createdAtMs));
        }
    }

    private static void maybeObserveCompletedSentenceForStyle(InputMethodService service, String beforeStr, int cursorOffset) {
        if (service == null || beforeStr == null || beforeStr.length() < 2) return;
        char last = beforeStr.charAt(beforeStr.length() - 1);
        if (last != '\u0964' && last != '\u0965' && last != '.' && last != '?' && last != '!' && last != '\n' && last != '\r') return;
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (isNumericOnlyField(liveInfo) || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) return;
        int end = beforeStr.length(), start = end - 1;
        while (start > 0) {
            char ch = beforeStr.charAt(start - 1);
            if (ch == '\n' || ch == '\r' || ch == '\u0964' || ch == '\u0965' || ch == '?' || ch == '!') break;
            if (ch == '.' && Character.isWhitespace(beforeStr.charAt(start))) break;
            start--;
        }
        String sentence = beforeStr.substring(start, end).trim();
        if (sentence.length() < 2) return;
        boolean hasLetter = false;
        for (int i = 0; i < sentence.length(); i++) if (Character.isLetter(sentence.charAt(i))) { hasLetter = true; break; }
        if (!hasLetter) return;
        String dedupKey = computeLearnedDedupKey("style:" + sentence, start, beforeStr.length(), cursorOffset);
        boolean isNew;
        synchronized (LOCK) {
            isNew = sessionObservedStyleSentences.add(dedupKey);
            if (isNew && sessionObservedStyleSentences.size() > 256) { Iterator<String> it = sessionObservedStyleSentences.iterator(); if (it.hasNext()) { it.next(); it.remove(); } }
        }
        if (isNew) RamblerWritingStyleStore.observeTextAsync(service, liveInfo, sentence);
    }

    static ResolvedCandidates resolveCandidatesPure(
            List<RamblerAtMentionStore.Entry> learnedEntries, List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts,
            CharSequence beforeCursor, CharSequence afterCursor, int limit, boolean emailField, boolean phoneField,
            boolean atMentionsEnabled, boolean hashtagsEnabled, boolean macrosEnabled, boolean noSuggest, RamblerStripMacroResolver.Clock clock) {
        return resolveCandidatesPure(learnedEntries, shortcuts, beforeCursor, afterCursor, limit,
                emailField, phoneField, atMentionsEnabled, hashtagsEnabled, macrosEnabled, noSuggest, clock, true);
    }

    static ResolvedCandidates resolveCandidatesPure(
            List<RamblerAtMentionStore.Entry> learnedEntries, List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts,
            CharSequence beforeCursor, CharSequence afterCursor, int limit, boolean emailField, boolean phoneField,
            boolean atMentionsEnabled, boolean hashtagsEnabled, boolean macrosEnabled, boolean noSuggest,
            RamblerStripMacroResolver.Clock clock, boolean includeStripCaseFallback) {
        if (noSuggest || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) return null;
        RamblerStripMacroResolver.Clock effClock = clock != null ? clock : RamblerStripMacroResolver.activeClock();
        if (!phoneField) {
            List<String> caseCands = includeStripCaseFallback ? RamblerSwiftKeyStripCase.buildCaseCandidates(beforeCursor, afterCursor, limit) : null;
            if (caseCands != null && !caseCands.isEmpty()) {
                int currentMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
                List<CandidateSpec> caseSpecs = new ArrayList<>(caseCands.size());
                StringBuilder caseKey = new StringBuilder("case|").append(currentMode);
                int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(beforeCursor, afterCursor);
                int leftLen = lengths == null ? 0 : lengths[0], rightLen = lengths == null ? 0 : lengths[1];
                for (String text : caseCands) { caseSpecs.add(new CandidateSpec(text, NativeMentionTag.stripCase(text, leftLen, rightLen, currentMode), false)); caseKey.append('|').append(text); }
                return new ResolvedCandidates(caseKey.toString(), 0, caseSpecs);
            }
            if (shortcuts != null && !shortcuts.isEmpty()) {
                RamblerSwiftKeyShortcutsStore.ActiveMatch scMatch = RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, beforeCursor, limit);
                if (scMatch != null && !scMatch.matches.isEmpty()) {
                    List<CandidateSpec> specs = new ArrayList<>(scMatch.matches.size());
                    StringBuilder key = new StringBuilder("sk|").append(scMatch.triggerPrefix);
                    for (RamblerSwiftKeyShortcutsStore.Shortcut sc : scMatch.matches) {
                        boolean noSpace = RamblerAtMentionStore.isValidFullEmail(sc.expansion) || sc.expansion.contains("\n");
                        specs.add(new CandidateSpec(sc.expansion, NativeMentionTag.shortcut(sc.expansion, sc.trigger, noSpace, sc.pinned), false));
                        key.append('|').append(sc.trigger);
                    }
                    return new ResolvedCandidates(key.toString(), scMatch.deleteCount, specs);
                }
            }
        }
        if (!atMentionsEnabled) return null;
        if (phoneField) {
            RamblerAtMentionStore.ActivePrefix active = RamblerAtMentionStore.extractActivePrefix(beforeCursor, false);
            if (active == null || active.kind != RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX) return null;
            List<RamblerAtMentionStore.Entry> manualPhones = new ArrayList<>(); Map<String, RamblerAtMentionStore.Entry> byLower = new HashMap<>();
            if (learnedEntries != null) for (RamblerAtMentionStore.Entry e : learnedEntries) if (e != null && e.token != null && RamblerAtMentionStore.isValidManualNumericToken(e.token)) { manualPhones.add(e); byLower.put(e.token.toLowerCase(Locale.US), e); }
            List<String> suggestions = RamblerAtMentionStore.suggest(manualPhones, active, limit);
            if (suggestions.isEmpty()) return null;
            List<CandidateSpec> specs = new ArrayList<>(suggestions.size()); StringBuilder key = new StringBuilder("PHONE|").append(active.prefix);
            for (String token : suggestions) { RamblerAtMentionStore.Entry e = byLower.get(token.toLowerCase(Locale.US)); specs.add(new CandidateSpec(token, NativeMentionTag.entry(token, false, true, e != null && e.pinned), true)); key.append('|').append(token); }
            return new ResolvedCandidates(key.toString(), active.deleteCount, specs);
        }

        RamblerAtMentionStore.ActivePrefix active = RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (active == null || (active.kind == RamblerAtMentionStore.PrefixKind.HASHTAG && !hashtagsEnabled)) return null;
        Map<String, RamblerAtMentionStore.Entry> entryByLower = new HashMap<>();
        if (learnedEntries != null) for (RamblerAtMentionStore.Entry e : learnedEntries) if (e != null && e.token != null) entryByLower.put(e.token.toLowerCase(Locale.US), e);
        boolean isSlashWithMacros = active.kind == RamblerAtMentionStore.PrefixKind.SLASH_COMMAND && macrosEnabled;
        List<RamblerAtMentionStore.Entry> candidateEntries = learnedEntries;
        if (isSlashWithMacros && learnedEntries != null && !learnedEntries.isEmpty()) {
            candidateEntries = new ArrayList<>(learnedEntries.size());
            for (RamblerAtMentionStore.Entry e : learnedEntries) if (e != null && e.token != null && (e.isSlashSnippet() || !RamblerStripMacroResolver.isBuiltInMacro(e.token))) candidateEntries.add(e);
        }
        List<CandidateSpec> specs = new ArrayList<>(Math.min(limit, 12)); Set<String> seenLower = new LinkedHashSet<>();
        for (String token : RamblerAtMentionStore.suggest(candidateEntries, active, limit)) {
            if (specs.size() >= limit) break;
            String lower = token.toLowerCase(Locale.US);
            RamblerAtMentionStore.Entry e = entryByLower.get(lower);
            if ((isSlashWithMacros && (e == null || !e.isSlashSnippet()) && RamblerStripMacroResolver.isBuiltInMacro(token)) || !seenLower.add(lower)) continue;
            boolean isPinned = e != null && e.pinned;
            if (e != null && e.isSlashSnippet()) {
                String liveExpanded = RamblerStripMacroResolver.expandPlaceholders(e.expansion, effClock);
                boolean noSpace = RamblerAtMentionStore.isValidFullEmail(liveExpanded) || liveExpanded.contains("\n");
                specs.add(new CandidateSpec(RamblerStripMacroResolver.formatSnippetChip(token, liveExpanded), NativeMentionTag.slashSnippet(token, liveExpanded, e.expansion, isPinned, noSpace), true));
            } else {
                boolean noSpace = active.emailDomainContext || RamblerAtMentionStore.isValidFullEmail(token);
                specs.add(new CandidateSpec(token, NativeMentionTag.entry(token, active.emailDomainContext, noSpace, isPinned), true));
            }
        }
        if (isSlashWithMacros && specs.size() < limit) {
            for (RamblerStripMacroResolver.MacroCandidate mc : RamblerStripMacroResolver.matchMacros(active.prefix, limit, effClock)) {
                if (specs.size() >= limit) break;
                if (seenLower.add(mc.trigger.toLowerCase(Locale.US))) specs.add(new CandidateSpec(mc.displayLabel, NativeMentionTag.dynamicMacro(mc.trigger, mc.value), false));
            }
        }
        if (specs.isEmpty()) return null;
        StringBuilder key = new StringBuilder(active.kind.name()).append('|').append(active.prefix);
        for (CandidateSpec spec : specs) key.append('|').append(spec.text);
        return new ResolvedCandidates(key.toString(), active.deleteCount, specs);
    }

    private static void triggerNativeStripUpdate(InputMethodService service, boolean hasCandidates) {
        try {
            Object bundle = resolveActiveBundle(service);
            if (bundle == null) return;
            Class<?> bc = bundle.getClass();
            Method m = cachedTextCandidatesUpdatedOwner == bc ? cachedTextCandidatesUpdatedMethod
                    : (cachedTextCandidatesUpdatedMethod = getMethodOptional(cachedTextCandidatesUpdatedOwner = bc, RamblerDynamicConfig.AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD, boolean.class));
            if (m != null) {
                boolean prev = triggeringNativeStripUpdate;
                triggeringNativeStripUpdate = true;
                try { m.invoke(bundle, Boolean.valueOf(hasCandidates)); }
                finally { triggeringNativeStripUpdate = prev; }
            }
        } catch (Throwable ignored) {}
    }

    private static Object resolveActiveBundle(InputMethodService service) {
        Object cached = getActiveBundleRef();
        if (cached != null || service == null) return cached;
        try {
            Class<?> sc = service.getClass();
            Method g = cachedImeActiveBundleOwner == sc ? cachedImeActiveBundleMethod
                    : (cachedImeActiveBundleMethod = getMethodOptional(cachedImeActiveBundleOwner = sc, RamblerDynamicConfig.AT_MENTION_IME_ACTIVE_BUNDLE_METHOD));
            Object resolved = g != null ? g.invoke(service) : null;
            if (resolved != null) synchronized (LOCK) { activeInputBundle = new WeakReference<>(resolved); }
            return resolved;
        } catch (Throwable ignored) { return null; }
    }

    private static Object getActiveBundleRef() { synchronized (LOCK) { return activeInputBundle.get(); } }

    private static Object resolveBundleFromDelegate(Object delegate) {
        if (delegate == null) return null;
        try {
            Class<?> ownerCls = delegate.getClass();
            Object entry = DELEGATE_BUNDLE_FIELDS.get(ownerCls);
            if (entry == null) {
                Field found = findDeclaredField(ownerCls, f -> "a".equals(f.getName()) && !f.getType().isPrimitive());
                DELEGATE_BUNDLE_FIELDS.putIfAbsent(ownerCls, entry = found != null ? found : MISSING_FIELD);
            }
            return entry instanceof Field f ? f.get(delegate) : null;
        } catch (Throwable ignored) { return null; }
    }

    private static Object buildCandidateViaBuilder(NativeBridgeHandles handles, String text, boolean deletable, int index, Object tag) {
        try {
            Object b = handles.builderCtor.newInstance();
            handles.builderTextField.set(b, text); handles.builderDescField.set(b, text);
            handles.builderDeletableField.setBoolean(b, deletable); handles.builderRankField.setInt(b, index);
            handles.builderPosField.setInt(b, index); handles.builderDataField.set(b, tag);
            handles.builderRenderStyleField.setInt(b, 1);
            return handles.builderBuildMethod.invoke(b);
        } catch (Throwable ignored) { return null; }
    }

    static NativeMentionTag extractMentionTag(Object payload, ClassLoader loader) {
        if (payload == null) return null;
        try {
            NativeBridgeHandles handles = resolveHandles(loader != null ? loader : payload.getClass().getClassLoader());
            if (handles == null) return null;
            Object cand = handles.candidateClass.isInstance(payload) ? payload : null;
            if (cand == null) {
                Field f = SLOT_WRAPPER_CAND.resolveDeclared(payload.getClass(), fld -> handles.candidateClass.isAssignableFrom(fld.getType()));
                if (f != null) cand = f.get(payload);
            }
            return cand != null && handles.candidateDataField.get(cand) instanceof NativeMentionTag tag ? tag : null;
        } catch (Throwable ignored) { return null; }
    }

    private static Field findDeclaredField(Class<?> ownerCls, Predicate<Field> pred) {
        for (Class<?> c = ownerCls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) if (pred.test(f)) { f.setAccessible(true); return f; }
        }
        return null;
    }

    private static void clearPendingLocked() { pendingToken = null; pendingBeforeLen = -1; }

    private static void flushPendingToken(Context context) {
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) { synchronized (LOCK) { clearPendingLocked(); } return; }
        String toLearn;
        synchronized (LOCK) { if (noLearnSession || RamblerTextPipeline.isManualIncognitoActive()) { clearPendingLocked(); return; } toLearn = pendingToken; clearPendingLocked(); }
        if (context != null && toLearn != null && RamblerAtMentionStore.isEnabled(context)) {
            if (toLearn.startsWith("#") && !RamblerAtMentionStore.isHashtagsEnabled(context)) return;
            RamblerAtMentionStore.recordPendingToken(context, toLearn);
        }
    }

    private static void postToMain(Runnable action) {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() == main) action.run();
            else if (main != null) mainHandler().post(action);
        } catch (Throwable ignored) {}
    }

    private static void postDeferredToMain(Runnable action) {
        try { if (Looper.getMainLooper() != null) mainHandler().post(action); else action.run(); } catch (Throwable ignored) {}
    }

    private static Field getFieldOptional(Class<?> cls, String name) { try { return cls.getField(name); } catch (Throwable ignored) { return null; } }
    private static Method getMethodOptional(Class<?> cls, String name, Class<?>... params) { try { return cls.getMethod(name, params); } catch (Throwable ignored) { return null; } }

    private static NativeBridgeHandles resolveHandles(ClassLoader loader) {
        NativeBridgeHandles existing = cachedHandles;
        if (existing != null || loader == null) return existing;
        String candName = RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS, builderName = RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS;
        if (loader == cachedFailedHandlesLoader && candName != null && candName.equals(cachedFailedCandidateClass)
                && builderName != null && builderName.equals(cachedFailedBuilderClass)) return null;
        try {
            NativeBridgeHandles built = new NativeBridgeHandles(Class.forName(candName, false, loader), Class.forName(builderName, false, loader), getActiveBundleRef());
            if (built.bundleWrapperField != null) cachedHandles = built;
            return built;
        } catch (Throwable ignored) {
            cachedFailedHandlesLoader = loader; cachedFailedCandidateClass = candName; cachedFailedBuilderClass = builderName;
            return null;
        }
    }

    private static final class NativeBridgeHandles {
        final Class<?> candidateClass;
        final Constructor<?> builderCtor;
        final Field candidateTextField, candidateLabelField, candidateRenderStyleField, candidateDataField;
        final Field builderTextField, builderLabelField, builderDescField, builderDeletableField,
                builderRankField, builderPosField, builderDataField, builderRenderStyleField;
        final Field bundleWrapperField, wrapperControllerField, wrapperKeyboardField;
        final Method builderBuildMethod, builderCopyMethod, wrapperActiveMethod, controllerAppendMethod,
                keyboardGetStatesMethod, keyboardHasStateMethod, keyboardChangeStateMethod;

        NativeBridgeHandles(Class<?> candCls, Class<?> builderCls, Object bundle) throws Exception {
            candidateClass = candCls; candidateTextField = candCls.getField("a"); candidateLabelField = getFieldOptional(candCls, "b");
            candidateRenderStyleField = getFieldOptional(candCls, "w"); candidateDataField = candCls.getField("m");
            builderCtor = builderCls.getConstructor(); builderTextField = builderCls.getField("a");
            builderLabelField = getFieldOptional(builderCls, "b"); builderDescField = builderCls.getField("c");
            builderDeletableField = builderCls.getField("f"); builderRankField = builderCls.getField("k");
            builderPosField = builderCls.getField("l"); builderDataField = builderCls.getField("m");
            builderRenderStyleField = builderCls.getField("w"); builderBuildMethod = builderCls.getMethod("a");
            builderCopyMethod = getMethodOptional(builderCls, RamblerDynamicConfig.AT_MENTION_BUILDER_COPY_METHOD, candCls);
            Field bw = null, wc = null, wk = null; Method wa = null, ca = null, kg = null, kh = null, kc = null;
            if (bundle != null) {
                bw = bundle.getClass().getField(RamblerDynamicConfig.AT_MENTION_BUNDLE_WRAPPER_FIELD);
                Class<?> wCls = bw.getType();
                wc = wCls.getField(RamblerDynamicConfig.AT_MENTION_WRAPPER_CONTROLLER_FIELD);
                wa = getMethodOptional(wCls, RamblerDynamicConfig.AT_MENTION_WRAPPER_ACTIVE_METHOD);
                ca = wc.getType().getMethod(RamblerDynamicConfig.AT_MENTION_CONTROLLER_APPEND_METHOD, List.class, candCls, boolean.class);
                wk = getFieldOptional(wCls, RamblerDynamicConfig.AT_MENTION_WRAPPER_KEYBOARD_FIELD);
                if (wk != null) {
                    Class<?> kCls = wk.getType();
                    kg = getMethodOptional(kCls, RamblerDynamicConfig.AT_MENTION_KEYBOARD_GET_STATES_METHOD);
                    kh = getMethodOptional(kCls, RamblerDynamicConfig.AT_MENTION_KEYBOARD_HAS_STATE_METHOD, long.class);
                    kc = getMethodOptional(kCls, RamblerDynamicConfig.AT_MENTION_KEYBOARD_CHANGE_STATE_METHOD, long.class, boolean.class);
                }
            }
            bundleWrapperField = bw; wrapperControllerField = wc; wrapperActiveMethod = wa; controllerAppendMethod = ca;
            wrapperKeyboardField = wk; keyboardGetStatesMethod = kg; keyboardHasStateMethod = kh; keyboardChangeStateMethod = kc;
        }
    }
}
