/*
 * Rambler Bangla - Native Gboard suggestion-strip Strip 2.0 runtime.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Feeds personalized Strip 2.0 candidates straight into Gboard's native suggestion strip while
 * keeping password, incognito, numeric/PIN, and uninitialized sessions strictly fail-closed.
 */
public final class RamblerAtMentionStripRuntime {
    private static final int TEXT_LOOKBACK = 256;
    private static final int MAX_CANDIDATES = 10;
    private static final int MAX_SESSION_LEARNED_KEYS = 1024;
    static final int KEYCODE_SELECT_TEXT_CANDIDATE = -10002;
    static final int KEYCODE_DELETE_CANDIDATE = -10031;
    private static final long KEYBOARD_SHIFT_CLEAR_MASK = 0x60000000063L;
    private static final long KEYBOARD_SHIFT_MANUAL_MASK = 0x41L;
    private static final long KEYBOARD_CAPS_LOCK_MASK = 0x60000000000L;
    private static final long KEYBOARD_SHIFT_LOCK_MASK = 0x3L;
    private static final long SUGGESTION_UNDO_WINDOW_MS = 15_000L;
    private static final long SETTINGS_READ_CACHE_TTL_MS = 1_000L;
    private static final String CASE_NATIVE_KEY_PREFIX = "case-native|";
    private static final Object MISSING_FIELD = new Object();

    static final class NativeMentionTag {
        final String token, commitText, shortcutTrigger, rawExpansionTemplate, aiTone;
        final boolean emailDomainContext, isShortcut, noTrailingSpace, stripCase, pinned,
                isDynamicMacro, isTranslationUndo, isSmartReply, isContextSuggestion, isAiRewriteUndo;
        final int stripCaseLeftLen, stripCaseRightLen, stripCaseMode, contextDeleteCount;

        NativeMentionTag(String token, boolean emailDomainContext) {
            this(token, emailDomainContext, false, null, emailDomainContext);
        }

        NativeMentionTag(String token, boolean emailDomainContext, boolean isShortcut,
                String shortcutTrigger, boolean noTrailingSpace) {
            this(token, token, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE, false, false, false, null);
        }

        NativeMentionTag(String token, String commitText, boolean emailDomainContext,
                boolean isShortcut, String shortcutTrigger, boolean noTrailingSpace,
                boolean stripCase, int stripCaseLeftLen, int stripCaseRightLen,
                boolean pinned, boolean isDynamicMacro, String rawExpansionTemplate) {
            this(token, commitText, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    stripCase, stripCaseLeftLen, stripCaseRightLen, RamblerSwiftKeyStripCase.CASE_NONE,
                    pinned, isDynamicMacro, false, rawExpansionTemplate);
        }

        NativeMentionTag(String token, String commitText, boolean emailDomainContext,
                boolean isShortcut, String shortcutTrigger, boolean noTrailingSpace,
                boolean stripCase, int stripCaseLeftLen, int stripCaseRightLen, int stripCaseMode,
                boolean pinned, boolean isDynamicMacro, boolean isTranslationUndo, String rawExpansionTemplate) {
            this(token, commitText, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    stripCase, stripCaseLeftLen, stripCaseRightLen, stripCaseMode, pinned,
                    isDynamicMacro, isTranslationUndo, rawExpansionTemplate,
                    0, false, false, false, null);
        }

        NativeMentionTag(String token, String commitText, boolean emailDomainContext,
                boolean isShortcut, String shortcutTrigger, boolean noTrailingSpace,
                boolean stripCase, int stripCaseLeftLen, int stripCaseRightLen, int stripCaseMode,
                boolean pinned, boolean isDynamicMacro, boolean isTranslationUndo, String rawExpansionTemplate,
                int contextDeleteCount, boolean isSmartReply, boolean isContextSuggestion,
                boolean isAiRewriteUndo, String aiTone) {
            this.token = token;
            this.commitText = commitText != null ? commitText : token;
            this.emailDomainContext = emailDomainContext;
            this.isShortcut = isShortcut;
            this.shortcutTrigger = shortcutTrigger;
            this.noTrailingSpace = noTrailingSpace;
            this.stripCase = stripCase;
            this.stripCaseLeftLen = stripCaseLeftLen;
            this.stripCaseRightLen = stripCaseRightLen;
            this.stripCaseMode = stripCaseMode;
            this.pinned = pinned;
            this.isDynamicMacro = isDynamicMacro;
            this.isTranslationUndo = isTranslationUndo;
            this.rawExpansionTemplate = rawExpansionTemplate;
            this.contextDeleteCount = Math.max(0, contextDeleteCount);
            this.isSmartReply = isSmartReply;
            this.isContextSuggestion = isContextSuggestion;
            this.isAiRewriteUndo = isAiRewriteUndo;
            this.aiTone = aiTone;
        }

        static NativeMentionTag translationUndo() {
            return new NativeMentionTag("rambler_translation_undo", "Undo translation",
                    false, false, null, true, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE,
                    false, false, true, null);
        }

        static NativeMentionTag aiRewriteUndo() {
            return new NativeMentionTag("rambler_ai_rewrite_undo", "Undo rewrite",
                    false, false, null, true, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE,
                    false, false, false, null, 0, false, false, true, null);
        }

        static NativeMentionTag smartReply(String label, String commitText, String tone) {
            return new NativeMentionTag(label, commitText,
                    false, false, null, true, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE,
                    false, false, false, null, 0, true, false, false, tone);
        }

        static NativeMentionTag contextSuggestion(String word, int deleteCount) {
            return contextSuggestion(word, word, deleteCount);
        }

        static NativeMentionTag contextSuggestion(String label, String commitText, int deleteCount) {
            return new NativeMentionTag(label, commitText,
                    false, false, null, false, false, 0, 0, RamblerSwiftKeyStripCase.CASE_NONE,
                    false, false, false, null, deleteCount, false, true, false, null);
        }

        static NativeMentionTag stripCase(String text, int leftLen, int rightLen) {
            return stripCase(text, leftLen, rightLen, RamblerSwiftKeyStripCase.CASE_NONE);
        }

        static NativeMentionTag stripCase(String text, int leftLen, int rightLen, int stripCaseMode) {
            return new NativeMentionTag(text, text, false, false, null, true, true,
                    leftLen, rightLen, stripCaseMode, false, false, false, null);
        }

        static NativeMentionTag entry(String token, boolean emailDomainContext, boolean noTrailingSpace, boolean pinned) {
            return new NativeMentionTag(token, token, emailDomainContext, false, null, noTrailingSpace, false, 0, 0, pinned, false, null);
        }

        static NativeMentionTag slashSnippet(String trigger, String expandedValue, String rawTemplate,
                boolean pinned, boolean noTrailingSpace) {
            return new NativeMentionTag(trigger, expandedValue, false, false, null, noTrailingSpace, false, 0, 0, pinned, false, rawTemplate);
        }

        static NativeMentionTag dynamicMacro(String trigger, String evaluatedValue) {
            return new NativeMentionTag(trigger, evaluatedValue, false, false, null, false, false, 0, 0, false, true, null);
        }

        static NativeMentionTag shortcut(String expansion, String trigger, boolean noTrailingSpace, boolean pinned) {
            return new NativeMentionTag(expansion, expansion, false, true, trigger, noTrailingSpace, false, 0, 0, pinned, false, null);
        }
    }

    static final class ResolvedCandidates {
        final String renderKey;
        final int deleteCount;
        final List<CandidateSpec> specs;

        ResolvedCandidates(String renderKey, int deleteCount, List<CandidateSpec> specs) {
            this.renderKey = renderKey;
            this.deleteCount = deleteCount;
            this.specs = specs;
        }
    }

    static final class CandidateSpec {
        final String text;
        final NativeMentionTag tag;
        final boolean deletable;

        CandidateSpec(String text, NativeMentionTag tag, boolean deletable) {
            this.text = text;
            this.tag = tag;
            this.deletable = deletable;
        }
    }

    private static final class GboardStripSnapshot {
        final List<Object> originals;
        final Object bestCandidate;
        final boolean hasMore;
        final int leftLen;
        final int rightLen;
        final String contextKey;
        final boolean hasUppercase;

        GboardStripSnapshot(List<Object> originals, Object bestCandidate, boolean hasMore,
                int leftLen, int rightLen, String contextKey, boolean hasUppercase) {
            this.originals = originals;
            this.bestCandidate = bestCandidate;
            this.hasMore = hasMore;
            this.leftLen = leftLen;
            this.rightLen = rightLen;
            this.contextKey = contextKey;
            this.hasUppercase = hasUppercase;
        }
    }

    private static final class PendingSuggestionUndo {
        final String originalText;
        final String committedText;
        final long createdAtMs;
        volatile int settledCursor = -1;

        PendingSuggestionUndo(String originalText, String committedText, long createdAtMs) {
            this.originalText = originalText == null ? "" : originalText;
            this.committedText = committedText == null ? "" : committedText;
            this.createdAtMs = createdAtMs;
        }
    }

    static final class PendingAiRewriteUndo {
        final String originalText;
        final String rewrittenText;
        final long createdAtMs;

        PendingAiRewriteUndo(String originalText, String rewrittenText, long createdAtMs) {
            this.originalText = originalText == null ? "" : originalText;
            this.rewrittenText = rewrittenText == null ? "" : rewrittenText;
            this.createdAtMs = createdAtMs;
        }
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
    private static volatile String armedStripCaseContextKey;
    private static volatile long swiftKeyStripCacheReadMs;
    private static volatile boolean cachedSwiftKeyStripOrQuickPredict;
    private static final ConcurrentHashMap<Class<?>, Object> DELEGATE_BUNDLE_FIELDS = new ConcurrentHashMap<>();
    private static final Set<String> sessionLearnedKeys = new LinkedHashSet<>();
    private static final Set<String> sessionObservedStyleSentences = new LinkedHashSet<>();
    private static int pendingBeforeLen = -1;
    private static volatile int latestSelectionStart = -1;
    private static volatile Handler cachedMainHandler;

    private static final Runnable COALESCED_REFRESH_RUNNABLE = () -> {
        InputMethodService service;
        synchronized (LOCK) { refreshScheduled = false; service = activeService.get(); }
        if (service != null) runCoalescedRefreshOnMain(service);
    };

    private static volatile NativeBridgeHandles cachedHandles;
    private static volatile ClassLoader cachedFailedHandlesLoader;
    private static volatile String cachedFailedCandidateClass, cachedFailedBuilderClass;
    private static volatile Method cachedSwiftKeyReadEnabled, cachedSwiftKeyReadTypingStats;
    private static volatile Method cachedSwiftKeyReadAutoSpace, cachedSwiftKeyOnSuggestionAccepted;
    private static volatile Method cachedSwiftKeyReadShiftCase, cachedSwiftKeyReadQuickPredict;
    private static volatile boolean swiftKeyReflectionProbed;
    private static volatile Field cachedEventKeyDataField, cachedKeyDataCodeField, cachedKeyDataPayloadField;
    private static volatile Class<?> cachedEventKeyDataOwner, cachedKeyDataCodeOwner, cachedKeyDataPayloadOwner;
    private static volatile Field cachedWrapperCandidateField;
    private static volatile Class<?> cachedWrapperCandidateOwner;
    private static volatile Method cachedTextCandidatesUpdatedMethod, cachedImeActiveBundleMethod;
    private static volatile Class<?> cachedTextCandidatesUpdatedOwner, cachedImeActiveBundleOwner;

    private RamblerAtMentionStripRuntime() {}

    private static void resetSessionStateLocked(
            boolean noLearn, boolean noSuggest, boolean phone, boolean email,
            boolean clearService, boolean clearLearned) {
        if (clearService) { activeService.clear(); activeInputBundle.clear(); }
        noLearnSession = noLearn;
        noSuggestSession = noSuggest;
        phoneFieldSession = phone;
        emailFieldSession = email;
        nativeSuggestionsActive = false;
        gboardHasNativeCandidates = false;
        pendingStripCaseRender = false;
        stripCaseRenderApplied = false;
        lastNativeRenderKey = null;
        activeStripSnapshot = null;
        if (clearLearned) {
            sessionLearnedKeys.clear();
            sessionObservedStyleSentences.clear();
            latestSelectionStart = -1;
        }
        clearPendingLocked();
        cancelScheduledRefresh();
        refreshScheduled = false;
        refreshPendingRerun = false;
    }

    private static void resetStripCaseOnSessionBoundary() {
        pendingSuggestionUndo = null;
        activeTranslationUndo = null;
        activeAiRewriteUndo = null;
        armedStripCaseContextKey = null;
        clearStripCaseState();
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        RamblerSwiftKeyStripCase.resetSessionState();
    }

    static void resetStripCaseForTesting() {
        resetSessionForTesting();
        RamblerSwiftKeyStripCase.resetForTesting();
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            Context fieldCtx = receiver instanceof Context ctx ? ctx : null;
            RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(fieldCtx);
            RamblerLearnedFixesTracker.onFieldChanged(fieldCtx, info);
            RamblerVoiceOrbRuntime.onInputViewStarted(receiver, info);
            if (receiver instanceof InputMethodService imsStarted) {
                RamblerOfflineVoiceController.onInputViewStarted(imsStarted);
                RamblerVoiceTranslateStripOverlay.onInputViewStarted(imsStarted);
            }
            activeTranslationUndo = null;
            activeAiRewriteUndo = null;
            RamblerRowSwipeRuntime.onInputSessionChanged();
            RamblerTextPipeline.scheduleIdleBanglaPreload(fieldCtx);
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(receiver instanceof InputMethodService service)) return;
            flushPendingToken(service);
            boolean noLearn = shouldDisableLearning(info), noSuggest = shouldDisableSuggestions(info);
            boolean phoneField = isPhoneInputField(info);
            boolean emailField = !noSuggest && !phoneField && isEmailInputField(info);
            synchronized (LOCK) {
                if (activeService.get() != service) activeService = new WeakReference<>(service);
                resetSessionStateLocked(noLearn, noSuggest, phoneField, emailField, false, true);
            }
            resetStripCaseOnSessionBoundary();
        } catch (Throwable ignored) {}
    }

    public static void onInputViewFinished(Object receiver) {
        try {
            RamblerLearnedFixesTracker.finishTracking();
            RamblerOfflineVoiceController.onInputViewFinished();
            RamblerVoiceTranslateStripOverlay.onInputViewFinished();
            RamblerVoiceTranslateSheet.dismiss();
            RamblerBanglaAiSheet.dismiss();
            activeTranslationUndo = null;
            activeAiRewriteUndo = null;
            RamblerVoiceOrbRuntime.onInputViewFinished();
            RamblerRowSwipeRuntime.onInputSessionChanged();
            RamblerTextPipeline.cancelPendingBanglaPreload();
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) return;
            InputMethodService service = receiver instanceof InputMethodService ims ? ims : null;
            if (service == null) synchronized (LOCK) { service = activeService.get(); }
            flushPendingToken(service);
            synchronized (LOCK) { resetSessionStateLocked(true, true, false, false, false, false); }
            resetStripCaseOnSessionBoundary();
        } catch (Throwable ignored) {}
    }

    public static void onSelectionUpdated(Object receiver, View inputView, int selectionStart, int selectionEnd) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || !(receiver instanceof InputMethodService service)) return;
            boolean collapsed = selectionStart >= 0 && selectionStart == selectionEnd;
            PendingSuggestionUndo undo = pendingSuggestionUndo;
            if (undo != null) {
                if (!collapsed) {
                    pendingSuggestionUndo = null;
                } else if (undo.settledCursor >= 0 && selectionStart != undo.settledCursor) {
                    pendingSuggestionUndo = null;
                } else if (undo.settledCursor < 0 && (SystemClock.uptimeMillis() - undo.createdAtMs) > 250L) {
                    undo.settledCursor = selectionStart;
                }
            }
            boolean shouldClearStrip = false, shouldStop = false;
            boolean clearShiftCase = false;
            synchronized (LOCK) {
                if (activeService.get() != service) activeService = new WeakReference<>(service);
                if (!collapsed) {
                    clearPendingLocked();
                    activeStripSnapshot = null;
                    clearShiftCase = RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE;
                }
                if (noSuggestSession || !collapsed) {
                    shouldClearStrip = clearActiveStripLocked(true);
                    shouldStop = true;
                }
            }
            if (!collapsed) {
                armedStripCaseContextKey = null;
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                if (clearShiftCase) {
                    RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
                }
            }
            if (shouldStop) {
                if (shouldClearStrip) postToMain(() -> triggerNativeStripUpdate(service, false));
                return;
            }
            if (!isStripFeatureActive(service)) {
                synchronized (LOCK) { shouldClearStrip = clearActiveStripLocked(true); }
                if (shouldClearStrip) postToMain(() -> triggerNativeStripUpdate(service, false));
                return;
            }
            latestSelectionStart = selectionStart;
            scheduleCoalescedRefresh(service);
        } catch (Throwable ignored) {}
    }

    private static boolean clearActiveStripLocked(boolean cancelRefresh) {
        boolean was = nativeSuggestionsActive;
        nativeSuggestionsActive = false;
        lastNativeRenderKey = null;
        if (cancelRefresh) {
            cancelScheduledRefresh();
            refreshScheduled = false;
            refreshPendingRerun = false;
        }
        return was;
    }

    public static void onInputWindowHidden() {
        try {
            InputMethodService prevService;
            synchronized (LOCK) { prevService = activeService.get(); }
            flushPendingToken(prevService);
            synchronized (LOCK) { resetSessionStateLocked(true, true, false, false, true, true); }
            resetStripCaseOnSessionBoundary();
        } catch (Throwable ignored) {
        } finally {
            RamblerBanglaAiSheet.dismiss();
            activeTranslationUndo = null;
            activeAiRewriteUndo = null;
            RamblerOfflineVoiceController.cancelActive();
            RamblerTextPipeline.clearActiveEditorInfo();
            RamblerLearnedFixesTracker.onKeyboardHidden();
            RamblerVoiceOrbRuntime.onInputWindowHidden();
            RamblerRowSwipeRuntime.onInputSessionChanged();
        }
    }

    public static boolean onTextCandidatesUpdated(Object inputBundle, boolean hasCandidates) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || inputBundle == null) return hasCandidates;
            InputMethodService service;
            boolean noSuggest;
            boolean stripRender = pendingStripCaseRender;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                noSuggest = noSuggestSession;
                if (!stripRender) {
                    gboardHasNativeCandidates = hasCandidates;
                    if (!hasCandidates) {
                        activeStripSnapshot = null;
                        RamblerSwiftKeyStripRecase.setHasMutations(false);
                    }
                }
            }
            if (stripRender) return hasCandidates;
            if (hasCandidates || noSuggest || service == null || !isStripFeatureActive(service)) return hasCandidates;
            return hasActiveSuggestionsNow(service);
        } catch (Throwable ignored) {
            return hasCandidates;
        }
    }

    /**
     * Hooked onto Gboard's {@code IImeDelegate.appendTextCandidates(List, Candidate, boolean)}:
     * caches the immutable live suggestion snapshot and immediately clones/re-cases it when a
     * Shift-case mode is active (preserving all 3 slots, widths, and bold center highlight).
     */
    public static boolean onNativeAppendTextCandidates(
            Object delegate, List<?> candidates, Object bestCandidate, boolean hasMore) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || delegate == null) return false;
            int caseMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            InputMethodService cachedService;
            synchronized (LOCK) {
                cachedService = activeService.get();
            }
            if (!RamblerSwiftKeyStripCase.isFeatureEnabled()
                    && caseMode == RamblerSwiftKeyStripCase.CASE_NONE
                    && !isSwiftKeyStripOrQuickPredictSettingActive(cachedService)) {
                return false;
            }
            if (candidates == null || candidates.isEmpty()) {
                clearStripCaseState();
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) {
                    if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith(CASE_NATIVE_KEY_PREFIX)) {
                        clearActiveStripLocked(false);
                    }
                }
                return false;
            }
            Object inputBundle = resolveBundleFromDelegate(delegate);
            if (inputBundle == null) return false;
            InputMethodService service;
            boolean noSuggest, phoneField;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                noSuggest = noSuggestSession;
                phoneField = phoneFieldSession;
            }
            if (noSuggest || phoneField || service == null || isLiveEditorSensitiveOrIncognito(service)) {
                clearStripCaseState();
                return false;
            }
            NativeBridgeHandles handles = resolveHandles(inputBundle.getClass().getClassLoader());
            if (handles == null || handles.builderCopyMethod == null) return false;
            Object controller = resolveStripController(handles, inputBundle);
            if (controller == null) return false;

            int leftLen = 0, rightLen = 0;
            String contextKey = "";
            InputConnection ic = service.getCurrentInputConnection();
            if (ic != null) {
                CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
                CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
                int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
                if (lengths != null) {
                    leftLen = lengths[0];
                    rightLen = lengths[1];
                }
                contextKey = stripCaseContextKey(before, after);
            }

            List<Object> originals = Collections.unmodifiableList(new ArrayList<>(candidates));
            BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
            boolean hasUpper = RamblerSwiftKeyStripRecase.hasRecasableUppercase(originals, adapter);
            GboardStripSnapshot snapshot = new GboardStripSnapshot(
                    originals, bestCandidate, hasMore, leftLen, rightLen, contextKey, hasUpper);
            synchronized (LOCK) {
                activeStripSnapshot = snapshot;
                gboardHasNativeCandidates = true;
            }

            caseMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (caseMode == RamblerSwiftKeyStripCase.CASE_NONE) {
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) {
                    if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith(CASE_NATIVE_KEY_PREFIX)) {
                        clearActiveStripLocked(false);
                    }
                }
                return false;
            }

            RamblerSwiftKeyStripRecase.RecasedResult recased = RamblerSwiftKeyStripRecase.cloneAndRecase(
                    snapshot.originals, snapshot.bestCandidate, adapter, caseMode,
                    snapshot.leftLen, snapshot.rightLen);
            if (recased == null) {
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                return false;
            }
            handles.controllerAppendMethod.invoke(
                    controller, recased.candidates, recased.bestCandidate, Boolean.valueOf(snapshot.hasMore));
            RamblerSwiftKeyStripRecase.setHasMutations(true);
            synchronized (LOCK) {
                nativeSuggestionsActive = true;
                lastNativeRenderKey = CASE_NATIVE_KEY_PREFIX + caseMode;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean trySupplyNativeCandidatesFromDelegate(Object keyboardDelegate, int maxCount) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || keyboardDelegate == null) return false;
            Object inputBundle = resolveBundleFromDelegate(keyboardDelegate);
            if (inputBundle == null) return false;
            InputMethodService service;
            boolean noSuggest, phoneField, emailField;
            GboardStripSnapshot snap;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                noSuggest = noSuggestSession;
                phoneField = phoneFieldSession;
                emailField = emailFieldSession;
                snap = activeStripSnapshot;
            }
            if (noSuggest || service == null || isLiveEditorSensitiveOrIncognito(service)) return false;

            boolean stripRender = pendingStripCaseRender;
            int caseMode = phoneField ? RamblerSwiftKeyStripCase.CASE_NONE : RamblerSwiftKeyStripCase.currentShiftCaseMode();
            boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            RamblerVoiceTranslateRuntime.PendingTranslationUndo transUndo = activeTranslationUndo;
            PendingAiRewriteUndo aiUndo = activeAiRewriteUndo;
            boolean smartRepliesOn = !phoneField && RamblerBanglaAiSettings.readSmartRepliesEnabled(service);
            boolean contextOn = !phoneField && RamblerBanglaAiSettings.readContextSuggestionsEnabled(service);
            if (!stripRender && !atMentionsEnabled && !shortcutsActive && transUndo == null
                    && aiUndo == null && !smartRepliesOn && !contextOn) {
                return false;
            }

            NativeBridgeHandles handles = resolveHandles(inputBundle.getClass().getClassLoader());
            if (handles == null) return false;
            Object controller = resolveStripController(handles, inputBundle);
            if (controller == null) return false;

            if (!stripRender && transUndo != null) {
                String orig = transUndo.originalText == null ? "" : transUndo.originalText.trim();
                String preview = orig.length() > 26 ? (orig.substring(0, 25) + "\u2026") : orig;
                Object undoCand = buildCandidateViaBuilder(
                        handles, "\u21BA Undo: " + preview, false, 0, NativeMentionTag.translationUndo());
                if (undoCand != null) {
                    handles.controllerAppendMethod.invoke(
                            controller, Collections.singletonList(undoCand), null, Boolean.FALSE);
                    synchronized (LOCK) {
                        nativeSuggestionsActive = true;
                        lastNativeRenderKey = "trans-undo|" + transUndo.createdAtMs;
                    }
                    return true;
                }
            }

            if (!stripRender && aiUndo != null) {
                Object undoCand = buildCandidateViaBuilder(
                        handles, "\u21BA Undo rewrite", false, 0, NativeMentionTag.aiRewriteUndo());
                if (undoCand != null) {
                    handles.controllerAppendMethod.invoke(
                            controller, Collections.singletonList(undoCand), null, Boolean.FALSE);
                    synchronized (LOCK) {
                        nativeSuggestionsActive = true;
                        lastNativeRenderKey = "ai-undo|" + aiUndo.createdAtMs;
                    }
                    return true;
                }
            }

            if (stripRender && !phoneField) {
                if (snap != null) {
                    InputConnection liveIc = service.getCurrentInputConnection();
                    int leftLen = snap.leftLen;
                    int rightLen = snap.rightLen;
                    if (liveIc != null) {
                        int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(
                                liveIc.getTextBeforeCursor(TEXT_LOOKBACK, 0),
                                liveIc.getTextAfterCursor(TEXT_LOOKBACK, 0));
                        if (liveLengths != null) {
                            leftLen = liveLengths[0];
                            rightLen = liveLengths[1];
                        }
                    }
                    boolean applied = applySnapshotForCaseMode(
                            handles, controller, snap, caseMode, leftLen, rightLen);
                    if (applied) {
                        stripCaseRenderApplied = true;
                        return true;
                    }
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
            boolean allowFallback = stripRender && !phoneField
                    && caseMode != RamblerSwiftKeyStripCase.CASE_NONE;
            if (!allowFallback
                    && !canHaveStripCandidates(service, before, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
                synchronized (LOCK) { clearActiveStripLocked(false); }
                return false;
            }
            CharSequence after = allowFallback ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0) : "";
            int limit = Math.max(3, Math.min(maxCount > 0 ? maxCount : MAX_CANDIDATES, MAX_CANDIDATES));

            ResolvedCandidates resolved = resolveCandidates(
                    service, before, after, limit, emailField, phoneField,
                    atMentionsEnabled, shortcutsActive, allowFallback);
            if (resolved == null || resolved.specs.isEmpty()) {
                synchronized (LOCK) { clearActiveStripLocked(false); }
                return false;
            }

            List<Object> nativeCandidates = new ArrayList<>(resolved.specs.size());
            for (int i = 0; i < resolved.specs.size(); i++) {
                CandidateSpec spec = resolved.specs.get(i);
                Object candidate = buildCandidateViaBuilder(handles, spec.text, spec.deletable, i, spec.tag);
                if (candidate != null) nativeCandidates.add(candidate);
            }
            if (nativeCandidates.isEmpty()) return false;

            handles.controllerAppendMethod.invoke(controller, nativeCandidates, null, Boolean.FALSE);
            synchronized (LOCK) {
                nativeSuggestionsActive = true;
                lastNativeRenderKey = resolved.renderKey;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean tryHandleNativeCandidateEvent(Object receiver, Object event) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                    || !(receiver instanceof InputMethodService service) || event == null) return false;
            Object keyDataArray = readEventKeyDataArray(event);
            if (keyDataArray == null || !keyDataArray.getClass().isArray()) return false;
            Object[] objectArray = keyDataArray instanceof Object[] arr ? arr : null;
            int len = objectArray != null ? objectArray.length : Array.getLength(keyDataArray);
            for (int i = 0; i < len; i++) {
                Object keyData = objectArray != null ? objectArray[i] : Array.get(keyDataArray, i);
                if (keyData == null) continue;
                int keyCode = readKeyDataCode(keyData);
                if (keyCode != KEYCODE_SELECT_TEXT_CANDIDATE && keyCode != KEYCODE_DELETE_CANDIDATE) continue;
                NativeMentionTag tag = extractMentionTag(readKeyDataPayload(keyData), service.getClassLoader());
                if (tag == null) {
                    if (keyCode == KEYCODE_SELECT_TEXT_CANDIDATE) {
                        recordSwiftKeySuggestionAccepted(service);
                    }
                    continue;
                }
                if (keyCode == KEYCODE_DELETE_CANDIDATE) handleNativeDelete(service, tag);
                else handleNativeSelect(service, tag);
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String computeCommitText(NativeMentionTag tag, CharSequence afterCursor,
            boolean autoSpaceEnabled, RamblerStripMacroResolver.Clock clock) {
        if (tag == null) return "";
        String base;
        if (tag.isDynamicMacro) {
            String live = RamblerStripMacroResolver.evaluateMacro(tag.token, clock);
            base = live != null ? live : (tag.commitText != null ? tag.commitText : "");
        } else if (tag.rawExpansionTemplate != null) {
            base = RamblerStripMacroResolver.expandPlaceholders(tag.rawExpansionTemplate, clock);
        } else {
            base = tag.commitText != null ? tag.commitText : (tag.token != null ? tag.token : "");
        }
        return (!tag.noTrailingSpace && autoSpaceEnabled && needsTrailingSpace(afterCursor)) ? (base + " ") : base;
    }

    private static void handleNativeSelect(InputMethodService service, NativeMentionTag tag) {
        boolean committedStripCase = false;
        try {
            if (tag.isTranslationUndo) {
                activeTranslationUndo = null;
                RamblerVoiceTranslateRuntime.revertPendingUndo(service);
                synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
                triggerNativeStripUpdate(service, false);
                return;
            }
            if (tag.isAiRewriteUndo) {
                PendingAiRewriteUndo aiUndo = activeAiRewriteUndo;
                activeAiRewriteUndo = null;
                revertPendingAiRewriteUndo(service, aiUndo);
                synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
                triggerNativeStripUpdate(service, false);
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (tag.stripCase) {
                committedStripCase = true;
                String committedText = commitStripCaseInternal(service, ic, tag);
                clearStripCaseState();
                armedStripCaseContextKey = null;
                synchronized (LOCK) {
                    gboardHasNativeCandidates = false;
                    clearPendingLocked();
                    clearActiveStripLocked(false);
                }
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                boolean keepCapsLock = tag.stripCaseMode == RamblerSwiftKeyStripCase.CASE_UPPER;
                RamblerSwiftKeyStripCase.setShiftCaseMode(
                        service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
                if (!keepCapsLock) {
                    postDeferredToMain(() -> syncKeyboardShiftState(service, RamblerSwiftKeyStripCase.CASE_NONE));
                }
                if (committedText != null && !committedText.endsWith(" ")) {
                    postDeferredToMain(() -> {
                        boolean hasNext;
                        synchronized (LOCK) { hasNext = gboardHasNativeCandidates; }
                        if (!hasNext) triggerNativeStripUpdate(service, false);
                    });
                }
                if (ic != null) recordSwiftKeySuggestionAccepted(service);
                return;
            }
            boolean emailField, noLearn;
            synchronized (LOCK) { emailField = emailFieldSession; noLearn = noLearnSession; }
            if (isLiveEditorSensitiveOrIncognito(service)) return;

            if (tag.isSmartReply) {
                String reply = tag.commitText != null ? tag.commitText : "";
                boolean replyCommitted = false;
                if (ic != null && !reply.isEmpty()) {
                    ic.beginBatchEdit();
                    try {
                        ic.finishComposingText();
                        replyCommitted = ic.commitText(reply, 1);
                    } finally {
                        ic.endBatchEdit();
                    }
                }
                if (replyCommitted) {
                    recordSwiftKeySuggestionAccepted(service);
                    if (!noLearn && tag.aiTone != null && !tag.aiTone.isEmpty()) {
                        RamblerWritingStyleStore.recordAcceptedTone(service, tag.aiTone);
                    }
                }
                return;
            }
            if (tag.isContextSuggestion) {
                if (ic != null) {
                    CharSequence beforeCtx = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
                    CharSequence afterCtx = ic.getTextAfterCursor(2, 0);
                    int ctxDelete = Math.max(0, tag.contextDeleteCount);
                    if (ctxDelete == 0 || (beforeCtx != null && beforeCtx.length() >= ctxDelete)) {
                        String origPrefix = (ctxDelete > 0 && beforeCtx != null)
                                ? beforeCtx.subSequence(beforeCtx.length() - ctxDelete, beforeCtx.length()).toString()
                                : "";
                        String commit = computeCommitText(
                                tag, afterCtx, isAutoSpaceEnabled(service), RamblerStripMacroResolver.activeClock());
                        boolean ctxCommitted = false;
                        if (!commit.isEmpty()) {
                            ic.beginBatchEdit();
                            try {
                                ic.finishComposingText();
                                if (ctxDelete == 0) {
                                    ctxCommitted = ic.commitText(commit, 1);
                                } else if (ic.deleteSurroundingText(ctxDelete, 0)) {
                                    ctxCommitted = ic.commitText(commit, 1);
                                }
                            } finally {
                                ic.endBatchEdit();
                            }
                        }
                        if (ctxCommitted) {
                            pendingSuggestionUndo = new PendingSuggestionUndo(
                                    origPrefix, commit, SystemClock.uptimeMillis());
                            recordSwiftKeySuggestionAccepted(service);
                            EditorInfo liveInfo = service.getCurrentInputEditorInfo();
                            if (!noLearn && !isNumericOnlyField(liveInfo)) {
                                RamblerWritingStyleStore.observeTextAsync(service, liveInfo, commit);
                            }
                        }
                    }
                }
                return;
            }

            boolean committed = false;
            CharSequence beforeCursor = null;
            int deleteCount = -1;
            String originalTrigger = "";
            String committedShortcut = null;
            if (ic != null) {
                beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
                CharSequence afterCursor = ic.getTextAfterCursor(2, 0);
                if (tag.isShortcut) {
                    RamblerSwiftKeyShortcutsStore.ActiveMatch m =
                            RamblerSwiftKeyShortcutsStore.matchBeforeCursor(service, beforeCursor, 1);
                    if (m != null) {
                        deleteCount = m.deleteCount;
                        originalTrigger = m.triggerPrefix != null ? m.triggerPrefix : "";
                    }
                } else {
                    RamblerAtMentionStore.ActivePrefix current =
                            RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
                    if (current != null) deleteCount = current.deleteCount;
                }
                if (deleteCount > 0) {
                    String commit = computeCommitText(
                            tag, afterCursor, isAutoSpaceEnabled(service), RamblerStripMacroResolver.activeClock());
                    ic.beginBatchEdit();
                    try {
                        if (ic.deleteSurroundingText(deleteCount, 0)) committed = ic.commitText(commit, 1);
                    } finally {
                        ic.endBatchEdit();
                    }
                    if (committed && tag.isShortcut) {
                        committedShortcut = commit;
                    }
                }
            }
            if (committed) {
                if (committedShortcut != null) {
                    pendingSuggestionUndo = new PendingSuggestionUndo(
                            originalTrigger, committedShortcut, SystemClock.uptimeMillis());
                }
                recordSwiftKeySuggestionAccepted(service);
                recordAcceptedChipUsage(service, tag, beforeCursor, deleteCount, latestSelectionStart, noLearn);
            }
        } finally {
            synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
            if (!committedStripCase) triggerNativeStripUpdate(service, false);
        }
    }

    static void commitStripCase(InputMethodService service, InputConnection ic, NativeMentionTag tag) {
        commitStripCaseInternal(service, ic, tag);
    }

    private static String commitStripCaseInternal(
            InputMethodService service, InputConnection ic, NativeMentionTag tag) {
        if (ic == null || tag == null || tag.token == null) return null;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) {
            ic.beginBatchEdit();
            String committed;
            try {
                ic.finishComposingText();
                boolean appendSpace = isAutoSpaceEnabled(service)
                        && needsTrailingSpace(ic.getTextAfterCursor(2, 0));
                committed = appendSpace ? (tag.token + " ") : tag.token;
                ic.commitText(committed, 1);
            } finally {
                ic.endBatchEdit();
            }
            pendingSuggestionUndo = new PendingSuggestionUndo(
                    sel.toString(), committed, SystemClock.uptimeMillis());
            return committed;
        }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        int delLeft = tag.stripCaseLeftLen;
        int delRight = tag.stripCaseRightLen;
        if (delLeft > 0 || delRight > 0) {
            int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
            if (liveLengths != null) {
                delLeft = liveLengths[0];
                delRight = liveLengths[1];
            } else {
                delLeft = 0;
                delRight = 0;
            }
        }
        String originalWord = sliceWord(before, after, delLeft, delRight);
        ic.beginBatchEdit();
        String committed;
        try {
            ic.finishComposingText();
            if (delRight > 0) ic.deleteSurroundingText(0, delRight);
            if (delLeft > 0) ic.deleteSurroundingText(delLeft, 0);
            boolean appendSpace = isAutoSpaceEnabled(service)
                    && needsTrailingSpace(ic.getTextAfterCursor(2, 0));
            committed = appendSpace ? (tag.token + " ") : tag.token;
            ic.commitText(committed, 1);
        } finally {
            ic.endBatchEdit();
        }
        pendingSuggestionUndo = new PendingSuggestionUndo(
                originalWord, committed, SystemClock.uptimeMillis());
        return committed;
    }

    private static void markSessionLearnedIfValid(String token, int relPos, int oldBeforeLen, int cursorOffset) {
        if (relPos < 0 || token == null) return;
        String key = computeLearnedDedupKey(token, relPos, oldBeforeLen, cursorOffset);
        synchronized (LOCK) { addSessionLearnedKeyLocked(key); }
    }

    static void recordAcceptedChipUsage(Context context, NativeMentionTag tag, CharSequence beforeCursor,
            int deleteCount, int cursorOffset, boolean noLearn) {
        if (context == null || tag == null || tag.isShortcut || tag.isDynamicMacro
                || tag.isSmartReply || tag.isContextSuggestion || tag.isAiRewriteUndo
                || tag.isTranslationUndo || noLearn) return;
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) return;
        if (tag.token != null && tag.token.startsWith("#") && !RamblerAtMentionStore.isHashtagsEnabled(context)) return;

        int oldBeforeLen = beforeCursor != null ? beforeCursor.length() : -1;
        int tokenRelPos = (oldBeforeLen >= 0 && deleteCount > 0 && oldBeforeLen >= deleteCount)
                ? (oldBeforeLen - deleteCount) : -1;
        if (tag.emailDomainContext) {
            RamblerAtMentionStore.recordToken(context, tag.token, RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN);
            markSessionLearnedIfValid(tag.token, tokenRelPos, oldBeforeLen, cursorOffset);
            if (beforeCursor != null && deleteCount > 0 && beforeCursor.length() >= deleteCount) {
                String completedBefore = beforeCursor.subSequence(0, beforeCursor.length() - deleteCount).toString() + tag.token;
                String fullEmail = RamblerAtMentionStore.extractPendingToken(completedBefore);
                if (fullEmail != null && RamblerAtMentionStore.isValidFullEmail(fullEmail)) {
                    RamblerAtMentionStore.recordToken(context, fullEmail, RamblerAtMentionStore.EntryKind.FULL_EMAIL);
                    if (tokenRelPos >= 0 && tag.token != null) {
                        markSessionLearnedIfValid(fullEmail, tokenRelPos - (fullEmail.length() - tag.token.length()),
                                oldBeforeLen, cursorOffset);
                    }
                }
            }
        } else {
            RamblerAtMentionStore.recordToken(context, tag.token);
            markSessionLearnedIfValid(tag.token, tokenRelPos, oldBeforeLen, cursorOffset);
        }
    }

    private static boolean addSessionLearnedKeyLocked(String learnedKey) {
        boolean isNew = sessionLearnedKeys.add(learnedKey);
        if (isNew && sessionLearnedKeys.size() > MAX_SESSION_LEARNED_KEYS) {
            Iterator<String> it = sessionLearnedKeys.iterator();
            if (it.hasNext()) { it.next(); it.remove(); }
        }
        return isNew;
    }

    static boolean shouldRecordSwiftKeySuggestionStats(
            boolean noLearn, boolean phoneField, boolean manualIncognito,
            boolean swiftKeyEnabled, boolean typingStatsEnabled) {
        return !noLearn && !phoneField && !manualIncognito && swiftKeyEnabled && typingStatsEnabled;
    }

    private static void ensureSwiftKeyReflection() {
        if (swiftKeyReflectionProbed) return;
        try {
            Class<?> settingsCls = Class.forName("dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings");
            cachedSwiftKeyReadEnabled = settingsCls.getMethod("readEnabled", Context.class);
            cachedSwiftKeyReadTypingStats = settingsCls.getMethod("readTypingStatsEnabled", Context.class);
            cachedSwiftKeyReadAutoSpace = settingsCls.getMethod("readAutoSpaceEnabled", Context.class);
            cachedSwiftKeyReadShiftCase = settingsCls.getMethod("readShiftCaseEnabled", Context.class);
            cachedSwiftKeyReadQuickPredict = settingsCls.getMethod("readQuickPredictSpaceEnabled", Context.class);
            try {
                cachedSwiftKeyOnSuggestionAccepted = Class.forName(
                        "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyTypingStats")
                        .getMethod("onSuggestionAccepted", Context.class);
            } catch (Throwable ignored) {}
        } catch (Throwable ignored) {
        } finally {
            swiftKeyReflectionProbed = true;
        }
    }

    private static boolean isSwiftKeyStripOrQuickPredictSettingActive(Context context) {
        if (context == null) return false;
        long nowMs = SystemClock.elapsedRealtime();
        if (swiftKeyStripCacheReadMs > 0L && (nowMs - swiftKeyStripCacheReadMs) < SETTINGS_READ_CACHE_TTL_MS) {
            return cachedSwiftKeyStripOrQuickPredict;
        }
        boolean result = false;
        try {
            ensureSwiftKeyReflection();
            if (cachedSwiftKeyReadEnabled != null && Boolean.TRUE.equals(cachedSwiftKeyReadEnabled.invoke(null, context))) {
                boolean shiftCase = cachedSwiftKeyReadShiftCase != null
                        && Boolean.TRUE.equals(cachedSwiftKeyReadShiftCase.invoke(null, context));
                boolean quickPredict = cachedSwiftKeyReadQuickPredict != null
                        && Boolean.TRUE.equals(cachedSwiftKeyReadQuickPredict.invoke(null, context));
                result = shiftCase || quickPredict;
            }
        } catch (Throwable ignored) {
            result = false;
        }
        cachedSwiftKeyStripOrQuickPredict = result;
        swiftKeyStripCacheReadMs = nowMs;
        return result;
    }

    private static void recordSwiftKeySuggestionAccepted(Context context) {
        if (context == null) return;
        boolean noLearn, phoneField;
        synchronized (LOCK) { noLearn = noLearnSession; phoneField = phoneFieldSession; }
        if (noLearn || phoneField || RamblerTextPipeline.isManualIncognitoActive()) return;
        try {
            ensureSwiftKeyReflection();
            if (cachedSwiftKeyReadEnabled == null || cachedSwiftKeyReadTypingStats == null
                    || cachedSwiftKeyOnSuggestionAccepted == null) return;
            if (shouldRecordSwiftKeySuggestionStats(noLearn, phoneField, RamblerTextPipeline.isManualIncognitoActive(),
                    Boolean.TRUE.equals(cachedSwiftKeyReadEnabled.invoke(null, context)),
                    Boolean.TRUE.equals(cachedSwiftKeyReadTypingStats.invoke(null, context)))) {
                cachedSwiftKeyOnSuggestionAccepted.invoke(null, context);
            }
        } catch (Throwable ignored) {}
    }

    static boolean isAutoSpaceEnabled(Object service) {
        try {
            if (!(service instanceof Context)) return true;
            ensureSwiftKeyReflection();
            if (cachedSwiftKeyReadEnabled == null || cachedSwiftKeyReadAutoSpace == null) return true;
            if (!Boolean.TRUE.equals(cachedSwiftKeyReadEnabled.invoke(null, service))) return true;
            return Boolean.TRUE.equals(cachedSwiftKeyReadAutoSpace.invoke(null, service));
        } catch (Throwable ignored) {
            return true;
        }
    }

    static boolean needsTrailingSpace(CharSequence after) {
        if (after == null || after.length() == 0) return true;
        char next = after.charAt(0);
        if (Character.isWhitespace(next) || next == '\n' || next == '\u00A0') return false;
        return ".,;:!?)]}'\"…、。،؟\u0964\u0965".indexOf(next) < 0;
    }

    private static Object resolveStripController(NativeBridgeHandles handles, Object inputBundle) {
        try {
            Object wrapper = handles.bundleWrapperField.get(inputBundle);
            if (wrapper == null) return null;
            if (handles.wrapperActiveMethod != null
                    && !Boolean.TRUE.equals(handles.wrapperActiveMethod.invoke(wrapper))) return null;
            return handles.wrapperControllerField.get(wrapper);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String stripCaseContextKey(CharSequence before, CharSequence after) {
        return (before == null ? "" : before.toString()) + '\u0000' + (after == null ? "" : after.toString());
    }

    private static void clearStripCaseState() {
        synchronized (LOCK) { activeStripSnapshot = null; }
    }

    private static boolean applySnapshotForCaseMode(
            NativeBridgeHandles handles,
            Object controller,
            GboardStripSnapshot snap,
            int mode,
            int leftLen,
            int rightLen) {
        if (handles == null || controller == null || snap == null) return false;
        try {
            if (mode == RamblerSwiftKeyStripCase.CASE_NONE) {
                handles.controllerAppendMethod.invoke(
                        controller, snap.originals, snap.bestCandidate, Boolean.valueOf(snap.hasMore));
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) {
                    if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith(CASE_NATIVE_KEY_PREFIX)) {
                        clearActiveStripLocked(false);
                    }
                }
                return true;
            }
            if (handles.builderCopyMethod == null) return false;
            BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
            RamblerSwiftKeyStripRecase.RecasedResult recased = RamblerSwiftKeyStripRecase.cloneAndRecase(
                    snap.originals, snap.bestCandidate, adapter, mode, leftLen, rightLen);
            if (recased == null) {
                handles.controllerAppendMethod.invoke(
                        controller, snap.originals, snap.bestCandidate, Boolean.valueOf(snap.hasMore));
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                synchronized (LOCK) {
                    nativeSuggestionsActive = true;
                    lastNativeRenderKey = CASE_NATIVE_KEY_PREFIX + mode;
                }
                return true;
            }
            handles.controllerAppendMethod.invoke(
                    controller, recased.candidates, recased.bestCandidate, Boolean.valueOf(snap.hasMore));
            RamblerSwiftKeyStripRecase.setHasMutations(true);
            synchronized (LOCK) {
                nativeSuggestionsActive = true;
                lastNativeRenderKey = CASE_NATIVE_KEY_PREFIX + mode;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class BridgeCloneAdapter implements RamblerSwiftKeyStripRecase.CloneAdapter {
        private final NativeBridgeHandles handles;

        BridgeCloneAdapter(NativeBridgeHandles handles) {
            this.handles = handles;
        }

        @Override
        public CharSequence getText(Object candidate) {
            try {
                return handles.candidateTextField.get(candidate) instanceof CharSequence cs ? cs : null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        @Override
        public CharSequence getLabel(Object candidate) {
            if (handles.candidateLabelField == null) return null;
            try {
                return handles.candidateLabelField.get(candidate) instanceof CharSequence cs ? cs : null;
            } catch (Throwable ignored) {
                return null;
            }
        }

        @Override
        public int getRenderStyle(Object candidate) {
            if (handles.candidateRenderStyleField == null) return 1;
            try {
                return handles.candidateRenderStyleField.getInt(candidate);
            } catch (Throwable ignored) {
                return 1;
            }
        }

        @Override
        public Object cloneWithRecasedText(
                Object original, String recasedText, String recasedLabel,
                int mode, int leftLen, int rightLen) {
            if (handles.builderCopyMethod == null) return null;
            try {
                Object builder = handles.builderCtor.newInstance();
                handles.builderCopyMethod.invoke(builder, original);
                handles.builderTextField.set(builder, recasedText);
                handles.builderDescField.set(builder, recasedText);
                if (recasedLabel != null && handles.builderLabelField != null) {
                    handles.builderLabelField.set(builder, recasedLabel);
                }
                handles.builderDataField.set(
                        builder, NativeMentionTag.stripCase(recasedText, leftLen, rightLen, mode));
                return handles.builderBuildMethod.invoke(builder);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static Object resolveKeyboardObj(Object service) {
        try {
            Object bundle = (service instanceof InputMethodService ims)
                    ? resolveActiveBundle(ims) : activeInputBundle.get();
            if (bundle == null) return null;
            NativeBridgeHandles handles = resolveHandles(bundle.getClass().getClassLoader());
            if (handles == null || handles.bundleWrapperField == null || handles.wrapperKeyboardField == null) {
                return null;
            }
            Object wrapper = handles.bundleWrapperField.get(bundle);
            return wrapper != null ? handles.wrapperKeyboardField.get(wrapper) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static long readLiveKeyboardShiftState(Object service) {
        try {
            Object kbd = resolveKeyboardObj(service);
            NativeBridgeHandles handles = cachedHandles;
            if (kbd == null || handles == null || handles.keyboardGetStatesMethod == null) return 0L;
            Object raw = handles.keyboardGetStatesMethod.invoke(kbd);
            return (raw instanceof Number n) ? n.longValue() : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    static boolean activeStripOrWordHasUppercase(Object service) {
        GboardStripSnapshot snap;
        synchronized (LOCK) { snap = activeStripSnapshot; }
        if (snap != null) return snap.hasUppercase;
        if (!(service instanceof InputMethodService ims)) return false;
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) return false;
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
        if (lengths == null) return false;
        StringBuilder word = new StringBuilder(lengths[0] + lengths[1]);
        if (lengths[0] > 0 && before != null) {
            word.append(before, before.length() - lengths[0], before.length());
        }
        if (lengths[1] > 0 && after != null) {
            word.append(after, 0, lengths[1]);
        }
        return RamblerSwiftKeyStripCase.hasUppercaseLetter(word.toString());
    }

    static boolean hasTouchingWord(Object service) {
        if (!(service instanceof InputMethodService ims)) return false;
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) return false;
        return RamblerSwiftKeyStripCase.touchingWordLengths(
                ic.getTextBeforeCursor(TEXT_LOOKBACK, 0),
                ic.getTextAfterCursor(TEXT_LOOKBACK, 0)) != null;
    }

    static void syncKeyboardShiftState(InputMethodService service, int mode) {
        try {
            Object kbd = resolveKeyboardObj(service);
            NativeBridgeHandles handles = cachedHandles;
            if (kbd == null || handles == null || handles.keyboardChangeStateMethod == null) return;
            handles.keyboardChangeStateMethod.invoke(
                    kbd, Long.valueOf(KEYBOARD_SHIFT_CLEAR_MASK), Boolean.FALSE);
            if (mode == RamblerSwiftKeyStripCase.CASE_TITLE) {
                handles.keyboardChangeStateMethod.invoke(
                        kbd, Long.valueOf(KEYBOARD_SHIFT_MANUAL_MASK), Boolean.TRUE);
            } else if (mode == RamblerSwiftKeyStripCase.CASE_UPPER) {
                long lockMask = KEYBOARD_CAPS_LOCK_MASK;
                if (handles.keyboardHasStateMethod != null) {
                    boolean supportsCapsLock = Boolean.TRUE.equals(
                            handles.keyboardHasStateMethod.invoke(kbd, Long.valueOf(KEYBOARD_CAPS_LOCK_MASK)));
                    if (!supportsCapsLock) {
                        lockMask = KEYBOARD_SHIFT_LOCK_MASK;
                    }
                }
                handles.keyboardChangeStateMethod.invoke(kbd, Long.valueOf(lockMask), Boolean.TRUE);
            }
        } catch (Throwable ignored) {}
    }

    static void captureArmedShiftCaseContext(Object service, int targetMode) {
        if (targetMode == RamblerSwiftKeyStripCase.CASE_NONE) {
            armedStripCaseContextKey = null;
            return;
        }
        if (!(service instanceof InputMethodService ims)) {
            return;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        armedStripCaseContextKey = stripCaseContextKey(before, after);
    }

    static InputMethodService getActiveService() {
        synchronized (LOCK) {
            return activeService.get();
        }
    }

    static void onTranslationCommitted(
            InputMethodService service, RamblerVoiceTranslateRuntime.PendingTranslationUndo undo) {
        if (service == null || undo == null) return;
        activeTranslationUndo = undo;
        postToMain(() -> triggerNativeStripUpdate(service, false));
    }

    static void clearTranslationUndoChip(InputMethodService service) {
        activeTranslationUndo = null;
        if (service != null) {
            postToMain(() -> triggerNativeStripUpdate(service, false));
        }
    }

    public static void onAiRewriteCommitted(
            InputMethodService service, String originalText, String rewrittenText) {
        if (service == null || originalText == null || rewrittenText == null
                || rewrittenText.isEmpty() || originalText.equals(rewrittenText)) {
            return;
        }
        activeAiRewriteUndo = new PendingAiRewriteUndo(
                originalText, rewrittenText, SystemClock.uptimeMillis());
        postToMain(() -> triggerNativeStripUpdate(service, false));
    }

    static PendingAiRewriteUndo peekAiRewriteUndoForTesting() {
        return activeAiRewriteUndo;
    }

    private static boolean revertPendingAiRewriteUndo(
            InputMethodService service, PendingAiRewriteUndo undo) {
        if (service == null || undo == null || undo.rewrittenText.isEmpty()) return false;
        if (isLiveEditorSensitiveOrIncognito(service)) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) return false;
        CharSequence before = ic.getTextBeforeCursor(undo.rewrittenText.length(), 0);
        if (before == null || !undo.rewrittenText.equals(before.toString())) return false;
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            return ic.deleteSurroundingText(undo.rewrittenText.length(), 0)
                    && ic.commitText(undo.originalText, 1);
        } finally {
            ic.endBatchEdit();
        }
    }

    static void onNonShiftKeyPressed(Object serviceObj, int keyCode) {
        activeTranslationUndo = null;
        activeAiRewriteUndo = null;
        if (keyCode != KeyEvent.KEYCODE_DEL) {
            pendingSuggestionUndo = null;
        }
        if (keyCode != KeyEvent.KEYCODE_DEL && keyCode >= 0) {
            return;
        }
        boolean clearCaseMode = keyCode < 0;
        synchronized (LOCK) {
            activeStripSnapshot = null;
        }
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        if (clearCaseMode) {
            armedStripCaseContextKey = null;
            if (RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE) {
                RamblerSwiftKeyStripCase.setShiftCaseMode(
                        serviceObj, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
            }
        }
    }

    /**
     * Commits the highlighted center suggestion on Spacebar when Strip-Case is active on a touching
     * word or when SwiftKey Quick Prediction Insert is enabled. Returns {@code 0} (pass-through),
     * {@code 1} (committed and dropped Shift OFF), or {@code 2} (committed with Caps Lock kept ON).
     */
    static int tryCommitCenterOnSpacebar(Object serviceObj, boolean allowQuickPredict) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                || !(serviceObj instanceof InputMethodService ims)) {
            return 0;
        }
        boolean noSuggest, phoneField, emailField;
        GboardStripSnapshot snap;
        synchronized (LOCK) {
            noSuggest = noSuggestSession;
            phoneField = phoneFieldSession;
            emailField = emailFieldSession;
            snap = activeStripSnapshot;
        }
        if (noSuggest || phoneField || isLiveEditorSensitiveOrIncognito(ims)) {
            return 0;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) {
            return 0;
        }
        CharSequence beforeRaw = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        CharSequence afterRaw = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
        CharSequence before = beforeRaw == null ? "" : beforeRaw;
        CharSequence after = afterRaw == null ? "" : afterRaw;
        int mode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
        long liveShift = readLiveKeyboardShiftState(ims);
        int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
        String liveCtx = stripCaseContextKey(before, after);
        boolean snapValid = snap != null
                && (snap.contextKey.isEmpty() || liveCtx.isEmpty() || liveCtx.equals(snap.contextKey));

        // Path A: Active Shift-case cycling on the word touching the cursor -> Space commits *Recased* + ' '.
        if (mode != RamblerSwiftKeyStripCase.CASE_NONE && liveLengths != null) {
            String touching = sliceWord(before, after, liveLengths[0], liveLengths[1]);
            String bestWord = extractRecasableBestText(snapValid ? snap : null);
            String target = bestWord != null ? bestWord : touching;
            if (target != null && RamblerSwiftKeyStripCase.isRecasable(target)) {
                String recased = RamblerSwiftKeyStripCase.applyCase(target, mode);
                String trailing = shouldAppendSpaceOnSpacebar(after) ? " " : "";
                String commit = recased + trailing;
                boolean keepCaps = mode == RamblerSwiftKeyStripCase.CASE_UPPER;
                if (commitSpaceReplacement(ims, ic, liveLengths[0], liveLengths[1],
                        touching, commit, keepCaps)) {
                    return keepCaps ? 2 : 1;
                }
            }
            return 0;
        }

        // Path B: Opt-in SwiftKey Quick Prediction Insert (Spacebar always inserts bold center candidate).
        if (!allowQuickPredict
                || isUrlOrEmailOrFilterEditor(ims.getCurrentInputEditorInfo(), emailField, before)) {
            return 0;
        }
        if (!snapValid || snap.bestCandidate == null) {
            return 0;
        }
        String beforeStr = before.toString();
        if (beforeStr.endsWith("  ") || hasMentionOrCommandPrefix(beforeStr)) {
            return 0;
        }
        String bestText = extractBestCandidateTextForSpacebar(snap);
        if (bestText == null || bestText.isEmpty()) {
            return 0;
        }
        if (mode != RamblerSwiftKeyStripCase.CASE_NONE && RamblerSwiftKeyStripCase.isRecasable(bestText)) {
            bestText = RamblerSwiftKeyStripCase.applyCase(bestText, mode);
        }
        int delLeft = liveLengths != null ? liveLengths[0] : 0;
        int delRight = liveLengths != null ? liveLengths[1] : 0;
        String original = liveLengths != null ? sliceWord(before, after, delLeft, delRight) : "";
        boolean hasAfterSpace = after.length() > 0 && Character.isWhitespace(after.charAt(0));
        String trailing = (hasAfterSpace || !isAutoSpaceEnabled(ims)) ? "" : " ";
        String commit = bestText + trailing;
        boolean keepCaps = mode == RamblerSwiftKeyStripCase.CASE_UPPER
                || (mode == RamblerSwiftKeyStripCase.CASE_NONE && RamblerSwiftKeyStripCase.isCapsLockState(liveShift));
        if (commitSpaceReplacement(ims, ic, delLeft, delRight, original, commit, keepCaps)) {
            return keepCaps ? 2 : 1;
        }
        return 0;
    }

    /** Expands an exact-matching typed text shortcut on Spacebar press. */
    static boolean tryExpandShortcutOnSpacebar(Object serviceObj) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                || !(serviceObj instanceof InputMethodService ims)) {
            return false;
        }
        boolean noSuggest, phoneField;
        synchronized (LOCK) {
            noSuggest = noSuggestSession;
            phoneField = phoneFieldSession;
        }
        if (noSuggest || phoneField || isLiveEditorSensitiveOrIncognito(ims)) {
            return false;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) {
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        if (before == null || before.length() == 0) {
            return false;
        }
        RamblerSwiftKeyShortcutsStore.ActiveMatch match =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(ims, before, 1);
        if (match == null || match.matches == null || match.matches.isEmpty() || match.deleteCount <= 0) {
            return false;
        }
        RamblerSwiftKeyShortcutsStore.Shortcut sc = match.matches.get(0);
        if (sc == null || sc.trigger == null || !sc.trigger.equalsIgnoreCase(match.triggerPrefix)) {
            return false;
        }
        CharSequence after = ic.getTextAfterCursor(2, 0);
        if (after != null && after.length() > 0) {
            char next = after.charAt(0);
            if (Character.isLetterOrDigit(next) || next == '\'' || next == '\u2019') {
                return false;
            }
        }
        boolean noSpace = RamblerAtMentionStore.isValidFullEmail(sc.expansion) || sc.expansion.contains("\n");
        NativeMentionTag tag = NativeMentionTag.shortcut(sc.expansion, sc.trigger, noSpace, sc.pinned);
        String commit = computeCommitText(
                tag, after, isAutoSpaceEnabled(ims), RamblerStripMacroResolver.activeClock());
        ic.beginBatchEdit();
        boolean ok;
        try {
            ic.finishComposingText();
            ok = ic.deleteSurroundingText(match.deleteCount, 0) && ic.commitText(commit, 1);
        } finally {
            ic.endBatchEdit();
        }
        if (!ok) {
            return false;
        }
        pendingSuggestionUndo = new PendingSuggestionUndo(
                match.triggerPrefix, commit, SystemClock.uptimeMillis());
        boolean keepCaps = RamblerSwiftKeyStripCase.currentShiftCaseMode() == RamblerSwiftKeyStripCase.CASE_UPPER
                || RamblerSwiftKeyStripCase.isCapsLockState(readLiveKeyboardShiftState(ims));
        clearStripAfterExternalCommit(ims, !keepCaps, true);
        recordSwiftKeySuggestionAccepted(ims);
        return true;
    }

    /** Restores the exact pre-commit text on Backspace immediately after accepting a suggestion. */
    static boolean tryUndoLastSuggestionOnBackspace(Object serviceObj) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                || !(serviceObj instanceof InputMethodService ims)) {
            return false;
        }
        PendingSuggestionUndo undo = pendingSuggestionUndo;
        if (undo == null || undo.committedText.isEmpty()) {
            return false;
        }
        if ((SystemClock.uptimeMillis() - undo.createdAtMs) > SUGGESTION_UNDO_WINDOW_MS) {
            pendingSuggestionUndo = null;
            return false;
        }
        if (isLiveEditorSensitiveOrIncognito(ims)) {
            pendingSuggestionUndo = null;
            return false;
        }
        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null || hasActiveSelection(ic)) {
            pendingSuggestionUndo = null;
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(
                Math.max(TEXT_LOOKBACK, undo.committedText.length() + 8), 0);
        if (before == null || !before.toString().endsWith(undo.committedText)) {
            pendingSuggestionUndo = null;
            return false;
        }
        pendingSuggestionUndo = null;
        ic.beginBatchEdit();
        boolean ok;
        try {
            ic.finishComposingText();
            ok = ic.deleteSurroundingText(undo.committedText.length(), 0);
            if (ok && !undo.originalText.isEmpty()) {
                ok = ic.commitText(undo.originalText, 1);
            }
        } finally {
            ic.endBatchEdit();
        }
        if (ok) {
            boolean clearSingleShift = !RamblerSwiftKeyStripCase.isCapsLockState(
                    readLiveKeyboardShiftState(ims));
            clearStripAfterExternalCommit(ims, clearSingleShift, false);
        }
        return ok;
    }

    private static boolean commitSpaceReplacement(
            InputMethodService ims,
            InputConnection ic,
            int delLeft,
            int delRight,
            String original,
            String commit,
            boolean keepCapsLock) {
        ic.beginBatchEdit();
        boolean ok;
        try {
            ic.finishComposingText();
            if (delRight > 0) ic.deleteSurroundingText(0, delRight);
            if (delLeft > 0) ic.deleteSurroundingText(delLeft, 0);
            ok = ic.commitText(commit, 1);
        } finally {
            ic.endBatchEdit();
        }
        if (!ok) {
            return false;
        }
        pendingSuggestionUndo = new PendingSuggestionUndo(
                original, commit, SystemClock.uptimeMillis());
        clearStripAfterExternalCommit(ims, !keepCapsLock, true);
        recordSwiftKeySuggestionAccepted(ims);
        return true;
    }

    private static void clearStripAfterExternalCommit(
            InputMethodService service, boolean clearShiftKey, boolean dismissStrip) {
        armedStripCaseContextKey = null;
        clearStripCaseState();
        synchronized (LOCK) {
            gboardHasNativeCandidates = false;
            clearPendingLocked();
            clearActiveStripLocked(false);
        }
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        RamblerSwiftKeyStripCase.setShiftCaseMode(
                service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
        if (clearShiftKey) {
            syncKeyboardShiftState(service, RamblerSwiftKeyStripCase.CASE_NONE);
        }
        if (dismissStrip) {
            postDeferredToMain(() -> {
                boolean hasNext;
                synchronized (LOCK) { hasNext = gboardHasNativeCandidates; }
                if (!hasNext) triggerNativeStripUpdate(service, false);
            });
        }
    }

    private static boolean hasActiveSelection(InputConnection ic) {
        CharSequence sel = ic.getSelectedText(0);
        return sel != null && sel.length() > 0;
    }

    private static String sliceWord(CharSequence before, CharSequence after, int leftLen, int rightLen) {
        StringBuilder sb = new StringBuilder(Math.max(0, leftLen + rightLen));
        if (leftLen > 0 && before != null && before.length() >= leftLen) {
            sb.append(before, before.length() - leftLen, before.length());
        }
        if (rightLen > 0 && after != null && after.length() >= rightLen) {
            sb.append(after, 0, rightLen);
        }
        return sb.toString();
    }

    private static String extractRecasableBestText(GboardStripSnapshot snap) {
        String text = extractBestCandidateTextForSpacebar(snap);
        return (text != null && RamblerSwiftKeyStripCase.isRecasable(text)) ? text : null;
    }

    private static String extractBestCandidateTextForSpacebar(GboardStripSnapshot snap) {
        if (snap == null || snap.bestCandidate == null) {
            return null;
        }
        NativeBridgeHandles handles = cachedHandles;
        if (handles == null) {
            return null;
        }
        BridgeCloneAdapter adapter = new BridgeCloneAdapter(handles);
        if (!RamblerSwiftKeyStripRecase.isRecasableRenderStyle(adapter.getRenderStyle(snap.bestCandidate))) {
            return null;
        }
        CharSequence cs = adapter.getText(snap.bestCandidate);
        if (cs == null || cs.length() == 0) {
            return null;
        }
        String text = cs.toString();
        return text.trim().isEmpty() ? null : text;
    }

    private static boolean shouldAppendSpaceOnSpacebar(CharSequence after) {
        return after == null || after.length() == 0
                || (!Character.isWhitespace(after.charAt(0)) && after.charAt(0) != '\u00A0');
    }

    private static boolean hasMentionOrCommandPrefix(String beforeStr) {
        if (beforeStr.isEmpty()) return false;
        int end = beforeStr.length();
        int i = end - 1;
        while (i >= 0 && !Character.isWhitespace(beforeStr.charAt(i))) {
            char c = beforeStr.charAt(i);
            if (c == '@' || c == '/' || c == '#' || c == ':') return true;
            i--;
        }
        return false;
    }

    private static boolean isUrlOrEmailOrFilterEditor(
            EditorInfo info, boolean emailField, CharSequence before) {
        if (emailField) return true;
        if (info != null) {
            int cls = info.inputType & InputType.TYPE_MASK_CLASS;
            int var = info.inputType & InputType.TYPE_MASK_VARIATION;
            if (cls == InputType.TYPE_CLASS_TEXT
                    && (var == InputType.TYPE_TEXT_VARIATION_URI
                        || var == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                        || var == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                        || var == InputType.TYPE_TEXT_VARIATION_FILTER)) {
                return true;
            }
        }
        if (before == null) return false;
        String s = before.toString();
        int ws = s.length() - 1;
        while (ws >= 0 && !Character.isWhitespace(s.charAt(ws))) ws--;
        String tok = s.substring(ws + 1).toLowerCase(Locale.US);
        return tok.contains("://") || tok.startsWith("www.") || tok.contains("@");
    }

    static void restoreStripCaseCandidatesDirect(InputMethodService service) {
        restoreStripCaseCandidatesDirect(service, true);
    }

    static void restoreStripCaseCandidatesDirect(InputMethodService service, boolean syncShiftKey) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS && !RamblerSwiftKeyStripRecase.hasMutations()) return;
        if (service != null && syncShiftKey) {
            refreshForStripCaseChange(service, true);
            return;
        }
        RamblerSwiftKeyStripRecase.setHasMutations(false);
        synchronized (LOCK) {
            if (service == null) {
                activeStripSnapshot = null;
            }
            if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith(CASE_NATIVE_KEY_PREFIX)) {
                clearActiveStripLocked(false);
            }
        }
    }

    private static boolean triggerNativeStripUpdateWithPendingFlag(
            InputMethodService service, boolean hasCandidates) {
        pendingStripCaseRender = true;
        stripCaseRenderApplied = false;
        try {
            triggerNativeStripUpdate(service, hasCandidates);
            return stripCaseRenderApplied;
        } finally {
            pendingStripCaseRender = false;
            stripCaseRenderApplied = false;
        }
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
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() == mainLooper) {
                boolean wasScheduled;
                synchronized (LOCK) { wasScheduled = refreshScheduled; refreshScheduled = false; }
                if (wasScheduled) cancelScheduledRefresh();
                runCoalescedRefreshOnMain(service);
                return;
            }
            boolean shouldPost;
            synchronized (LOCK) { shouldPost = !refreshScheduled; refreshScheduled = true; }
            if (shouldPost) {
                Handler h = mainHandlerOrNull();
                if (h != null) h.post(COALESCED_REFRESH_RUNNABLE);
                else synchronized (LOCK) { refreshScheduled = false; }
            }
        } catch (Throwable ignored) {}
    }

    private static void runCoalescedRefreshOnMain(InputMethodService service) {
        synchronized (LOCK) {
            if (refreshInProgress) { refreshPendingRerun = true; return; }
            refreshInProgress = true;
        }
        try {
            for (InputMethodService current = service; current != null; ) {
                refreshNativeStrip(current);
                synchronized (LOCK) {
                    if (!refreshPendingRerun) break;
                    refreshPendingRerun = false;
                    current = activeService.get();
                }
            }
        } finally {
            synchronized (LOCK) { refreshInProgress = false; refreshPendingRerun = false; }
        }
    }

    private static void cancelScheduledRefresh() {
        Handler h = cachedMainHandler;
        if (h != null) {
            try { h.removeCallbacks(COALESCED_REFRESH_RUNNABLE); } catch (Throwable ignored) {}
        }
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
        boolean smartRepliesOn = !phoneField && context != null
                && RamblerBanglaAiSettings.readSmartRepliesEnabled(context);
        if (smartRepliesOn && isEmptyOrQuotedPrompt(beforeCursor)) return true;
        if (beforeCursor == null || beforeCursor.length() == 0) return false;
        if (atMentionsEnabled && hasPotentialStripTrigger(beforeCursor, emailField, phoneField)) return true;
        if (shortcutsActive) {
            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = RamblerSwiftKeyShortcutsStore.readShortcuts(context);
            if (!shortcuts.isEmpty() && RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, beforeCursor, 1) != null) {
                return true;
            }
        }
        return !phoneField && context != null
                && RamblerBanglaAiSettings.readContextSuggestionsEnabled(context)
                && RamblerBanglaContextSuggester.hasTriggerContext(beforeCursor);
    }

    private static void refreshNativeStrip(InputMethodService service) {
        try {
            boolean noLearn, phoneField, emailField, wasShowing, hadPending;
            int hadPendingLen;
            synchronized (LOCK) {
                if (noSuggestSession || activeService.get() != service) return;
                noLearn = noLearnSession; phoneField = phoneFieldSession; emailField = emailFieldSession;
                wasShowing = nativeSuggestionsActive; hadPending = pendingToken != null; hadPendingLen = pendingBeforeLen;
            }
            boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            boolean shiftCaseActive = !phoneField && RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE;
            boolean smartRepliesOn = !phoneField && RamblerBanglaAiSettings.readSmartRepliesEnabled(service);
            boolean contextOn = !phoneField && RamblerBanglaAiSettings.readContextSuggestionsEnabled(service);
            boolean styleLearnOn = !noLearn && !phoneField && RamblerBanglaAiSettings.readStyleLearningEnabled(service);
            boolean hasUndoChip = activeTranslationUndo != null || activeAiRewriteUndo != null;
            if (!atMentionsEnabled && !shortcutsActive && !shiftCaseActive
                    && !smartRepliesOn && !contextOn && !styleLearnOn && !hasUndoChip) return;

            if (isLiveEditorSensitiveOrIncognito(service)) {
                synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) return;
            CharSequence beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            int cursorOffset = latestSelectionStart;
            String beforeStr = beforeCursor == null ? "" : beforeCursor.toString();

            if (beforeStr.isEmpty()) {
                pendingSuggestionUndo = null;
                boolean fieldTrulyEmpty = false;
                if (!noLearn && hadPending && hadPendingLen > 1) {
                    CharSequence afterCheck = ic.getTextAfterCursor(1, 0);
                    fieldTrulyEmpty = afterCheck == null || afterCheck.length() == 0;
                }
                boolean shouldFlush;
                synchronized (LOCK) {
                    shouldFlush = !noLearn && fieldTrulyEmpty && pendingToken != null && pendingBeforeLen > 1;
                    activeStripSnapshot = null;
                    gboardHasNativeCandidates = false;
                    sessionLearnedKeys.clear();
                    if (!shouldFlush) clearPendingLocked();
                }
                boolean resetCase = armedStripCaseContextKey != null && !armedStripCaseContextKey.equals("\u0000");
                armedStripCaseContextKey = null;
                RamblerSwiftKeyStripRecase.setHasMutations(false);
                if (resetCase && shiftCaseActive) {
                    RamblerSwiftKeyStripCase.setShiftCaseMode(
                            service, RamblerSwiftKeyStripCase.CASE_NONE, false, false);
                }
                if (shouldFlush) flushPendingToken(service);

                if (hasUndoChip) {
                    if (!isUndoChipAlreadyRendered()) triggerNativeStripUpdate(service, true);
                    return;
                }
                if (smartRepliesOn) {
                    ResolvedCandidates emptyReplies = resolveBanglaAiStripCandidates(
                            service, "", MAX_CANDIDATES, phoneField, false);
                    if (emptyReplies != null && !emptyReplies.specs.isEmpty()) {
                        boolean alreadyRendered;
                        synchronized (LOCK) {
                            alreadyRendered = nativeSuggestionsActive
                                    && emptyReplies.renderKey.equals(lastNativeRenderKey);
                        }
                        if (!alreadyRendered) triggerNativeStripUpdate(service, true);
                        return;
                    }
                }
                boolean showingNow;
                synchronized (LOCK) { showingNow = clearActiveStripLocked(false); }
                if (showingNow) triggerNativeStripUpdate(service, false);
                return;
            }

            if (styleLearnOn) {
                maybeObserveCompletedSentenceForStyle(service, beforeStr, cursorOffset);
            }

            if (hasUndoChip) {
                if (!isUndoChipAlreadyRendered()) triggerNativeStripUpdate(service, true);
                return;
            }

            GboardStripSnapshot snapBeforeCtx;
            synchronized (LOCK) { snapBeforeCtx = activeStripSnapshot; }
            CharSequence liveAfterForCtx = null;
            boolean needCtxCheck = shiftCaseActive
                    || (snapBeforeCtx != null && !snapBeforeCtx.contextKey.isEmpty())
                    || armedStripCaseContextKey != null;
            if (needCtxCheck) {
                liveAfterForCtx = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
                String liveCtx = stripCaseContextKey(beforeStr, liveAfterForCtx);
                boolean snapMismatch = snapBeforeCtx != null && !snapBeforeCtx.contextKey.isEmpty()
                        && !liveCtx.equals(snapBeforeCtx.contextKey);
                boolean armedMismatch = armedStripCaseContextKey != null
                        && !armedStripCaseContextKey.equals(liveCtx);
                if (snapMismatch || armedMismatch) {
                    if (snapMismatch) {
                        synchronized (LOCK) {
                            if (activeStripSnapshot == snapBeforeCtx) activeStripSnapshot = null;
                        }
                        RamblerSwiftKeyStripRecase.setHasMutations(false);
                    }
                    if (shiftCaseActive) {
                        int modeNow = RamblerSwiftKeyStripCase.currentShiftCaseMode();
                        boolean keepCapsLock = modeNow == RamblerSwiftKeyStripCase.CASE_UPPER
                                && RamblerSwiftKeyStripCase.isCapsLockState(readLiveKeyboardShiftState(service));
                        armedStripCaseContextKey = null;
                        RamblerSwiftKeyStripCase.setShiftCaseMode(
                                service, RamblerSwiftKeyStripCase.CASE_NONE, false, !keepCapsLock);
                        shiftCaseActive = false;
                    }
                }
            }

            if (!noLearn && atMentionsEnabled) {
                if (containsLearnableTriggerChar(beforeStr)) learnTokensFromBeforeCursor(service, beforeStr, cursorOffset);
                else if (hadPending) synchronized (LOCK) { clearPendingLocked(); }
            }

            if (!canHaveStripCandidates(service, beforeStr, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
                if (shiftCaseActive) {
                    GboardStripSnapshot snap;
                    boolean hasNative;
                    String renderKey;
                    synchronized (LOCK) {
                        snap = activeStripSnapshot;
                        hasNative = gboardHasNativeCandidates;
                        renderKey = lastNativeRenderKey;
                    }
                    if (snap != null || hasNative
                            || (renderKey != null && renderKey.startsWith(CASE_NATIVE_KEY_PREFIX))) {
                        return;
                    }
                } else {
                    if (wasShowing) {
                        boolean dismiss;
                        synchronized (LOCK) { dismiss = clearActiveStripLocked(false); }
                        if (dismiss) triggerNativeStripUpdate(service, false);
                    }
                    return;
                }
            }

            CharSequence afterCursor = (shiftCaseActive && liveAfterForCtx != null) ? liveAfterForCtx : "";
            ResolvedCandidates resolved = resolveCandidates(
                    service, beforeStr, afterCursor, MAX_CANDIDATES, emailField, phoneField,
                    atMentionsEnabled, shortcutsActive, shiftCaseActive);
            if (resolved == null || resolved.specs.isEmpty()) {
                boolean showingNow;
                synchronized (LOCK) { showingNow = clearActiveStripLocked(false); }
                if (showingNow) triggerNativeStripUpdate(service, false);
                return;
            }

            boolean alreadyRendered;
            synchronized (LOCK) { alreadyRendered = nativeSuggestionsActive && resolved.renderKey.equals(lastNativeRenderKey); }
            if (!alreadyRendered) {
                if (resolved.renderKey.startsWith("case|")) {
                    triggerNativeStripUpdateWithPendingFlag(service, true);
                } else {
                    triggerNativeStripUpdate(service, true);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void learnTokensFromBeforeCursor(Context context, String beforeStr, int cursorOffset) {
        if (context == null || beforeStr == null || beforeStr.isEmpty()) return;
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) {
            synchronized (LOCK) { clearPendingLocked(); }
            return;
        }
        boolean hashtagsOn = RamblerAtMentionStore.isHashtagsEnabled(context);
        List<String> completed = RamblerAtMentionStore.extractCompletedTokens(beforeStr);
        if (!completed.isEmpty()) {
            int searchFrom = 0, prevPos = 0;
            String prevToken = null;
            for (String token : completed) {
                boolean fromEmail = prevToken != null && token.startsWith("@")
                        && RamblerAtMentionStore.isValidFullEmail(prevToken)
                        && prevToken.toLowerCase(Locale.US).endsWith(token.toLowerCase(Locale.US));
                int pos = beforeStr.indexOf(token, fromEmail ? prevPos : searchFrom);
                if (pos >= 0) { prevPos = pos; searchFrom = Math.max(searchFrom, pos + token.length()); }
                prevToken = token;
                if (token.startsWith("#") && !hashtagsOn) continue;
                String learnedKey = computeLearnedDedupKey(token, pos, beforeStr.length(), cursorOffset);
                boolean isNew;
                synchronized (LOCK) { isNew = addSessionLearnedKeyLocked(learnedKey); }
                if (isNew) {
                    if (token.startsWith("@")) {
                        RamblerAtMentionStore.recordToken(context, token, fromEmail
                                ? RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN
                                : RamblerAtMentionStore.EntryKind.AT_MENTION);
                    } else {
                        RamblerAtMentionStore.recordToken(context, token);
                    }
                }
            }
        }
        String pending = RamblerAtMentionStore.extractPendingToken(beforeStr);
        if (pending != null && pending.startsWith("#") && !hashtagsOn) pending = null;
        if (pending != null) {
            String pendingKey = computeLearnedDedupKey(pending, beforeStr.lastIndexOf(pending), beforeStr.length(), cursorOffset);
            synchronized (LOCK) { if (sessionLearnedKeys.contains(pendingKey)) pending = null; }
        }
        synchronized (LOCK) {
            if (pending != null) { pendingToken = pending; pendingBeforeLen = beforeStr.length(); }
            else clearPendingLocked();
        }
    }

    private static boolean hasActiveSuggestionsNow(InputMethodService service) {
        if (service == null || isLiveEditorSensitiveOrIncognito(service)) return false;
        if (activeTranslationUndo != null || activeAiRewriteUndo != null) return true;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;
        boolean emailField, phoneField;
        synchronized (LOCK) {
            if (noSuggestSession) return false;
            emailField = emailFieldSession;
            phoneField = phoneFieldSession;
        }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
        boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
        if (!canHaveStripCandidates(service, before, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
            return false;
        }
        ResolvedCandidates resolved = resolveCandidates(
                service, before, "", 1, emailField, phoneField, atMentionsEnabled, shortcutsActive, false);
        return resolved != null && !resolved.specs.isEmpty();
    }

    static boolean isStripFeatureActive(Context context) {
        return activeTranslationUndo != null
                || activeAiRewriteUndo != null
                || RamblerAtMentionStore.isEnabled(context)
                || RamblerSwiftKeyShortcutsStore.isActive(context)
                || RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE
                || (context != null && (RamblerBanglaAiSettings.readSmartRepliesEnabled(context)
                        || RamblerBanglaAiSettings.readContextSuggestionsEnabled(context)
                        || RamblerBanglaAiSettings.readStyleLearningEnabled(context)));
    }

    static boolean isLiveEditorSensitiveOrIncognito(InputMethodService service) {
        if (RamblerTextPipeline.isManualIncognitoActive()) return true;
        if (service == null) return false;
        try {
            EditorInfo liveInfo = service.getCurrentInputEditorInfo();
            return liveInfo != null && RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo);
        } catch (Throwable ignored) {
            return true;
        }
    }

    static boolean shouldDisableLearning(EditorInfo info) {
        return info == null || RamblerTextPipeline.isManualIncognitoActive()
                || RamblerTextPipeline.isSensitiveOrIncognitoField(info) || isNumericOnlyField(info);
    }

    static boolean shouldDisableSuggestions(EditorInfo info) {
        if (info == null || RamblerTextPipeline.isManualIncognitoActive()
                || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return true;
        return (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER;
    }

    static boolean isPhoneInputField(EditorInfo info) {
        return info != null && !RamblerTextPipeline.isSensitiveOrIncognitoField(info)
                && (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_PHONE;
    }

    static boolean isNoLearnSessionForTesting() { synchronized (LOCK) { return noLearnSession; } }
    static boolean isNoSuggestSessionForTesting() { synchronized (LOCK) { return noSuggestSession; } }
    static String pendingTokenForTesting() { synchronized (LOCK) { return pendingToken; } }

    static void trackPendingTokenForTesting(String token, int beforeLen) {
        synchronized (LOCK) { pendingToken = token; pendingBeforeLen = beforeLen; }
    }

    static void onSelectionStateForPending(boolean collapsed) {
        if (!collapsed) synchronized (LOCK) { clearPendingLocked(); }
    }

    static boolean shouldFlushPendingOnEmptyBefore(CharSequence afterCursor, boolean noLearn) {
        boolean fieldTrulyEmpty = afterCursor == null || afterCursor.length() == 0;
        synchronized (LOCK) { return !noLearn && fieldTrulyEmpty && pendingToken != null && pendingBeforeLen > 1; }
    }

    static void resetSessionForTesting() {
        synchronized (LOCK) {
            resetSessionStateLocked(true, true, false, false, true, true);
            refreshInProgress = false;
        }
        pendingSuggestionUndo = null;
        activeTranslationUndo = null;
        activeAiRewriteUndo = null;
        armedStripCaseContextKey = null;
        swiftKeyStripCacheReadMs = 0L;
        cachedSwiftKeyStripOrQuickPredict = false;
        swiftKeyReflectionProbed = false;
        cachedSwiftKeyReadEnabled = null;
        cachedSwiftKeyReadTypingStats = null;
        cachedSwiftKeyReadAutoSpace = null;
        cachedSwiftKeyReadShiftCase = null;
        cachedSwiftKeyReadQuickPredict = null;
        cachedSwiftKeyOnSuggestionAccepted = null;
        cachedMainHandler = null;
        cachedHandles = null;
        cachedFailedHandlesLoader = null;
        cachedFailedCandidateClass = null;
        cachedFailedBuilderClass = null;
        cachedTextCandidatesUpdatedMethod = null;
        cachedTextCandidatesUpdatedOwner = null;
        cachedImeActiveBundleMethod = null;
        cachedImeActiveBundleOwner = null;
        DELEGATE_BUNDLE_FIELDS.clear();
        cachedWrapperCandidateField = null;
        cachedWrapperCandidateOwner = null;
        cachedEventKeyDataField = null;
        cachedEventKeyDataOwner = null;
        cachedKeyDataCodeField = null;
        cachedKeyDataCodeOwner = null;
        cachedKeyDataPayloadField = null;
        cachedKeyDataPayloadOwner = null;
        RamblerSwiftKeyStripRecase.resetForTesting();
    }

    private static boolean isNumericOnlyField(EditorInfo info) {
        if (info == null) return false;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        return cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE;
    }

    private static boolean isEmailInputField(EditorInfo info) {
        if (info == null) return false;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        int var = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || var == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)) return true;
        if (info.hintText != null) {
            String hint = info.hintText.toString().toLowerCase(Locale.US);
            return hint.contains("email") || hint.contains("e-mail");
        }
        return false;
    }

    public static void refreshForStripCaseChange(InputMethodService service) {
        refreshForStripCaseChange(service, true);
    }

    public static void refreshForStripCaseChange(InputMethodService service, boolean syncShiftKey) {
        if (service == null || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) return;
        postDeferredToMain(() -> {
            boolean blocked, phoneField, wasFallback;
            GboardStripSnapshot snap;
            synchronized (LOCK) {
                blocked = noSuggestSession;
                phoneField = phoneFieldSession;
                wasFallback = lastNativeRenderKey != null && lastNativeRenderKey.startsWith("case|");
                if (!blocked) lastNativeRenderKey = null;
                snap = activeStripSnapshot;
            }
            if (blocked || isLiveEditorSensitiveOrIncognito(service)) return;
            int mode = phoneField ? RamblerSwiftKeyStripCase.CASE_NONE
                    : RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (syncShiftKey && !phoneField) {
                syncKeyboardShiftState(service, mode);
            }
            InputConnection liveIc = service.getCurrentInputConnection();
            CharSequence liveBefore = liveIc != null ? liveIc.getTextBeforeCursor(TEXT_LOOKBACK, 0) : null;
            CharSequence liveAfter = liveIc != null ? liveIc.getTextAfterCursor(TEXT_LOOKBACK, 0) : null;
            String liveCtx = stripCaseContextKey(liveBefore, liveAfter);
            int[] liveLengths = RamblerSwiftKeyStripCase.touchingWordLengths(liveBefore, liveAfter);
            if (!phoneField && snap != null && !snap.contextKey.isEmpty()
                    && !liveCtx.isEmpty() && !liveCtx.equals(snap.contextKey)) {
                synchronized (LOCK) {
                    if (activeStripSnapshot == snap) activeStripSnapshot = null;
                }
                snap = null;
            }
            if (!phoneField && snap != null) {
                if (triggerNativeStripUpdateWithPendingFlag(service, true)) {
                    return;
                }
                int leftLen = liveLengths != null ? liveLengths[0] : snap.leftLen;
                int rightLen = liveLengths != null ? liveLengths[1] : snap.rightLen;
                Object bundle = resolveActiveBundle(service);
                NativeBridgeHandles handles = bundle == null
                        ? null : resolveHandles(bundle.getClass().getClassLoader());
                Object controller = handles == null ? null : resolveStripController(handles, bundle);
                if (handles != null && controller != null) {
                    applySnapshotForCaseMode(handles, controller, snap, mode, leftLen, rightLen);
                }
                return;
            }
            if (!phoneField && mode != RamblerSwiftKeyStripCase.CASE_NONE) {
                if (liveIc != null && RamblerSwiftKeyStripCase.buildCaseCandidates(liveBefore, liveAfter, 1) != null) {
                    triggerNativeStripUpdateWithPendingFlag(service, true);
                    return;
                }
            }
            RamblerSwiftKeyStripRecase.setHasMutations(false);
            synchronized (LOCK) { clearActiveStripLocked(false); }
            if (wasFallback) {
                triggerNativeStripUpdateWithPendingFlag(service, false);
            }
        });
    }

    static String applyPrefixReplacement(
            CharSequence beforeCursor, String replacementToken, boolean emailField, boolean noTrailingSpace) {
        if (beforeCursor == null || replacementToken == null) return beforeCursor == null ? "" : beforeCursor.toString();
        RamblerAtMentionStore.ActivePrefix current = RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (current == null || current.deleteCount <= 0 || current.deleteCount > beforeCursor.length()) {
            return beforeCursor.toString();
        }
        return beforeCursor.subSequence(0, beforeCursor.length() - current.deleteCount).toString()
                + (noTrailingSpace ? replacementToken : (replacementToken + " "));
    }

    static ResolvedCandidates resolveCandidatesForInput(Context context, CharSequence beforeCursor,
            CharSequence afterCursor, int limit, boolean emailField, boolean sensitive) {
        if (sensitive || context == null || limit <= 0) return null;
        boolean smartRepliesOn = RamblerBanglaAiSettings.readSmartRepliesEnabled(context);
        if (beforeCursor == null || (beforeCursor.length() == 0 && !smartRepliesOn)) return null;
        return resolveCandidates(context, beforeCursor, afterCursor, limit, emailField, false,
                RamblerAtMentionStore.isEnabled(context), RamblerSwiftKeyShortcutsStore.isActive(context), true);
    }

    private static ResolvedCandidates resolveCandidates(Context context, CharSequence beforeCursor,
            CharSequence afterCursor, int limit, boolean emailField, boolean phoneField,
            boolean atMentionsEnabled, boolean shortcutsActive, boolean includeStripCaseFallback) {
        if (context == null || limit <= 0) return null;
        if (beforeCursor != null && beforeCursor.length() > 0) {
            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = (!phoneField && shortcutsActive)
                    ? RamblerSwiftKeyShortcutsStore.readShortcuts(context) : Collections.emptyList();
            List<RamblerAtMentionStore.Entry> learnedEntries = atMentionsEnabled
                    ? RamblerAtMentionStore.readEntries(context) : Collections.emptyList();
            ResolvedCandidates primary = resolveCandidatesPure(learnedEntries, shortcuts, beforeCursor, afterCursor, limit,
                    emailField, phoneField, atMentionsEnabled,
                    atMentionsEnabled && RamblerAtMentionStore.isHashtagsEnabled(context),
                    atMentionsEnabled && RamblerAtMentionStore.isMacrosEnabled(context),
                    false, RamblerStripMacroResolver.activeClock(), includeStripCaseFallback);
            if (primary != null && !primary.specs.isEmpty()) return primary;
        }
        return resolveBanglaAiStripCandidates(context, beforeCursor, limit, phoneField, false);
    }

    static ResolvedCandidates resolveBanglaAiStripCandidates(
            Context context, CharSequence beforeCursor, int limit, boolean phoneField) {
        return resolveBanglaAiStripCandidates(context, beforeCursor, limit, phoneField, false);
    }

    static ResolvedCandidates resolveBanglaAiStripCandidates(
            Context context, CharSequence beforeCursor, int limit, boolean phoneField, boolean sensitive) {
        if (sensitive || context == null || phoneField || limit <= 0
                || RamblerTextPipeline.isManualIncognitoActive()) {
            return null;
        }
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) {
            return null;
        }
        RamblerBanglaAiSettings.Snapshot ai = RamblerBanglaAiSettings.snapshot(context);
        if (ai.smartRepliesEnabled && isEmptyOrQuotedPrompt(beforeCursor)) {
            String quoted = RamblerBanglaSmartReplyEngine.extractSafeQuotedContext(beforeCursor);
            if ((quoted == null || quoted.trim().isEmpty()) && ai.clipboardReplyContextEnabled) {
                quoted = RamblerBanglaAiSheet.readSafeClipboardSnippet(context);
            }
            List<RamblerBanglaSmartReplyEngine.ReplySuggestion> replies =
                    RamblerBanglaSmartReplyEngine.generateReplies(context, quoted == null ? "" : quoted);
            if (replies != null && !replies.isEmpty()) {
                int cap = Math.min(3, limit);
                List<CandidateSpec> specs = new ArrayList<>(cap);
                StringBuilder key = new StringBuilder("bnai-reply");
                for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : replies) {
                    if (specs.size() >= cap) break;
                    if (r == null || r.replyText == null || r.replyText.isEmpty()) continue;
                    String label = (r.label != null && !r.label.isEmpty()) ? r.label : r.replyText;
                    specs.add(new CandidateSpec(
                            r.replyText,
                            NativeMentionTag.smartReply(label, r.replyText, r.tone),
                            false));
                    key.append('|').append(r.replyText);
                }
                if (!specs.isEmpty()) {
                    return new ResolvedCandidates(key.toString(), 0, specs);
                }
            }
        }
        if (ai.contextSuggestionsEnabled && beforeCursor != null && beforeCursor.length() > 0
                && RamblerBanglaContextSuggester.hasTriggerContext(beforeCursor)) {
            int cap = Math.min(3, limit);
            List<RamblerBanglaContextSuggester.ContextSuggestion> ctxSuggestions =
                    RamblerBanglaContextSuggester.suggest(context, beforeCursor, cap);
            if (ctxSuggestions != null && !ctxSuggestions.isEmpty()) {
                List<CandidateSpec> specs = new ArrayList<>(cap);
                StringBuilder key = new StringBuilder("bnai-ctx");
                for (RamblerBanglaContextSuggester.ContextSuggestion cand : ctxSuggestions) {
                    if (specs.size() >= cap) break;
                    if (cand == null) continue;
                    String chipLabel = (cand.label != null && !cand.label.isEmpty()) ? cand.label : cand.commitText;
                    String commit = (cand.commitText != null && !cand.commitText.isEmpty()) ? cand.commitText : chipLabel;
                    if (chipLabel == null || chipLabel.isEmpty() || commit == null || commit.isEmpty()) continue;
                    specs.add(new CandidateSpec(
                            chipLabel,
                            NativeMentionTag.contextSuggestion(chipLabel, commit, cand.deleteCount),
                            false));
                    key.append('|').append(commit).append(':').append(cand.deleteCount);
                }
                if (!specs.isEmpty()) {
                    return new ResolvedCandidates(key.toString(), 0, specs);
                }
            }
        }
        return null;
    }

    static boolean isEmptyOrQuotedPrompt(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0) return true;
        String s = beforeCursor.toString();
        if (s.trim().isEmpty()) return true;
        if (!s.endsWith("\n") && !s.endsWith("\r")) return false;
        String quoted = RamblerBanglaSmartReplyEngine.extractSafeQuotedContext(s);
        return quoted != null && !quoted.trim().isEmpty();
    }

    private static boolean isUndoChipAlreadyRendered() {
        synchronized (LOCK) {
            if (!nativeSuggestionsActive || lastNativeRenderKey == null) return false;
            if (activeTranslationUndo != null
                    && lastNativeRenderKey.equals("trans-undo|" + activeTranslationUndo.createdAtMs)) {
                return true;
            }
            return activeAiRewriteUndo != null
                    && lastNativeRenderKey.equals("ai-undo|" + activeAiRewriteUndo.createdAtMs);
        }
    }

    private static void maybeObserveCompletedSentenceForStyle(
            InputMethodService service, String beforeStr, int cursorOffset) {
        if (service == null || beforeStr == null || beforeStr.length() < 2) return;
        char last = beforeStr.charAt(beforeStr.length() - 1);
        if (last != '\u0964' && last != '\u0965' && last != '.' && last != '?'
                && last != '!' && last != '\n' && last != '\r') {
            return;
        }
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (isNumericOnlyField(liveInfo) || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
            return;
        }
        int end = beforeStr.length();
        int start = end - 1;
        while (start > 0) {
            char ch = beforeStr.charAt(start - 1);
            if (ch == '\n' || ch == '\r' || ch == '\u0964' || ch == '\u0965' || ch == '?' || ch == '!') {
                break;
            }
            if (ch == '.' && Character.isWhitespace(beforeStr.charAt(start))) {
                break;
            }
            start--;
        }
        String sentence = beforeStr.substring(start, end).trim();
        if (sentence.length() < 2) return;
        boolean hasLetter = false;
        for (int i = 0; i < sentence.length(); i++) {
            if (Character.isLetter(sentence.charAt(i))) {
                hasLetter = true;
                break;
            }
        }
        if (!hasLetter) return;
        String dedupKey = computeLearnedDedupKey("style:" + sentence, start, beforeStr.length(), cursorOffset);
        boolean isNew;
        synchronized (LOCK) {
            isNew = sessionObservedStyleSentences.add(dedupKey);
            if (isNew && sessionObservedStyleSentences.size() > 256) {
                Iterator<String> it = sessionObservedStyleSentences.iterator();
                if (it.hasNext()) { it.next(); it.remove(); }
            }
        }
        if (isNew) {
            RamblerWritingStyleStore.observeTextAsync(service, liveInfo, sentence);
        }
    }

    static ResolvedCandidates resolveCandidatesPure(
            List<RamblerAtMentionStore.Entry> learnedEntries, List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts,
            CharSequence beforeCursor, CharSequence afterCursor, int limit,
            boolean emailField, boolean phoneField, boolean atMentionsEnabled,
            boolean hashtagsEnabled, boolean macrosEnabled, boolean noSuggest,
            RamblerStripMacroResolver.Clock clock) {
        return resolveCandidatesPure(learnedEntries, shortcuts, beforeCursor, afterCursor, limit,
                emailField, phoneField, atMentionsEnabled, hashtagsEnabled, macrosEnabled, noSuggest, clock, true);
    }

    static ResolvedCandidates resolveCandidatesPure(
            List<RamblerAtMentionStore.Entry> learnedEntries, List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts,
            CharSequence beforeCursor, CharSequence afterCursor, int limit,
            boolean emailField, boolean phoneField, boolean atMentionsEnabled,
            boolean hashtagsEnabled, boolean macrosEnabled, boolean noSuggest,
            RamblerStripMacroResolver.Clock clock, boolean includeStripCaseFallback) {
        if (noSuggest || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) return null;
        RamblerStripMacroResolver.Clock effectiveClock = clock != null ? clock : RamblerStripMacroResolver.activeClock();

        if (!phoneField) {
            List<String> caseCandidates = includeStripCaseFallback
                    ? RamblerSwiftKeyStripCase.buildCaseCandidates(beforeCursor, afterCursor, limit)
                    : null;
            if (caseCandidates != null && !caseCandidates.isEmpty()) {
                int currentMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
                List<CandidateSpec> caseSpecs = new ArrayList<>(caseCandidates.size());
                StringBuilder caseKey = new StringBuilder("case|").append(currentMode);
                int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(beforeCursor, afterCursor);
                int leftLen = lengths == null ? 0 : lengths[0], rightLen = lengths == null ? 0 : lengths[1];
                for (String text : caseCandidates) {
                    caseSpecs.add(new CandidateSpec(
                            text, NativeMentionTag.stripCase(text, leftLen, rightLen, currentMode), false));
                    caseKey.append('|').append(text);
                }
                return new ResolvedCandidates(caseKey.toString(), 0, caseSpecs);
            }
            if (shortcuts != null && !shortcuts.isEmpty()) {
                RamblerSwiftKeyShortcutsStore.ActiveMatch shortcutMatch =
                        RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, beforeCursor, limit);
                if (shortcutMatch != null && !shortcutMatch.matches.isEmpty()) {
                    List<CandidateSpec> specs = new ArrayList<>(shortcutMatch.matches.size());
                    StringBuilder key = new StringBuilder("sk|").append(shortcutMatch.triggerPrefix);
                    for (RamblerSwiftKeyShortcutsStore.Shortcut sc : shortcutMatch.matches) {
                        boolean noSpace = RamblerAtMentionStore.isValidFullEmail(sc.expansion) || sc.expansion.contains("\n");
                        specs.add(new CandidateSpec(sc.expansion,
                                NativeMentionTag.shortcut(sc.expansion, sc.trigger, noSpace, sc.pinned), false));
                        key.append('|').append(sc.trigger);
                    }
                    return new ResolvedCandidates(key.toString(), shortcutMatch.deleteCount, specs);
                }
            }
        }

        if (!atMentionsEnabled) return null;
        if (phoneField) {
            RamblerAtMentionStore.ActivePrefix active = RamblerAtMentionStore.extractActivePrefix(beforeCursor, false);
            if (active == null || active.kind != RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX) return null;
            List<RamblerAtMentionStore.Entry> manualPhones = new ArrayList<>();
            Map<String, RamblerAtMentionStore.Entry> byLower = new HashMap<>();
            if (learnedEntries != null) {
                for (RamblerAtMentionStore.Entry entry : learnedEntries) {
                    if (entry != null && entry.token != null && RamblerAtMentionStore.isValidManualNumericToken(entry.token)) {
                        manualPhones.add(entry);
                        byLower.put(entry.token.toLowerCase(Locale.US), entry);
                    }
                }
            }
            List<String> suggestions = RamblerAtMentionStore.suggest(manualPhones, active, limit);
            if (suggestions.isEmpty()) return null;
            List<CandidateSpec> specs = new ArrayList<>(suggestions.size());
            StringBuilder key = new StringBuilder("PHONE|").append(active.prefix);
            for (String token : suggestions) {
                RamblerAtMentionStore.Entry entry = byLower.get(token.toLowerCase(Locale.US));
                specs.add(new CandidateSpec(token, NativeMentionTag.entry(token, false, true, entry != null && entry.pinned), true));
                key.append('|').append(token);
            }
            return new ResolvedCandidates(key.toString(), active.deleteCount, specs);
        }

        RamblerAtMentionStore.ActivePrefix active = RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (active == null || (active.kind == RamblerAtMentionStore.PrefixKind.HASHTAG && !hashtagsEnabled)) return null;

        Map<String, RamblerAtMentionStore.Entry> entryByLower = new HashMap<>();
        if (learnedEntries != null) {
            for (RamblerAtMentionStore.Entry entry : learnedEntries) {
                if (entry != null && entry.token != null) entryByLower.put(entry.token.toLowerCase(Locale.US), entry);
            }
        }
        boolean isSlashWithMacros = active.kind == RamblerAtMentionStore.PrefixKind.SLASH_COMMAND && macrosEnabled;
        List<RamblerAtMentionStore.Entry> candidateEntries = learnedEntries;
        if (isSlashWithMacros && learnedEntries != null && !learnedEntries.isEmpty()) {
            List<RamblerAtMentionStore.Entry> filtered = new ArrayList<>(learnedEntries.size());
            for (RamblerAtMentionStore.Entry entry : learnedEntries) {
                if (entry != null && entry.token != null
                        && (entry.isSlashSnippet() || !RamblerStripMacroResolver.isBuiltInMacro(entry.token))) {
                    filtered.add(entry);
                }
            }
            candidateEntries = filtered;
        }

        List<CandidateSpec> specs = new ArrayList<>(Math.min(limit, 12));
        Set<String> seenLower = new LinkedHashSet<>();
        for (String token : RamblerAtMentionStore.suggest(candidateEntries, active, limit)) {
            if (specs.size() >= limit) break;
            String lower = token.toLowerCase(Locale.US);
            RamblerAtMentionStore.Entry entry = entryByLower.get(lower);
            if (isSlashWithMacros && (entry == null || !entry.isSlashSnippet())
                    && RamblerStripMacroResolver.isBuiltInMacro(token)) continue;
            if (!seenLower.add(lower)) continue;
            boolean isPinned = entry != null && entry.pinned;
            if (entry != null && entry.isSlashSnippet()) {
                String liveExpanded = RamblerStripMacroResolver.expandPlaceholders(entry.expansion, effectiveClock);
                boolean noSpace = RamblerAtMentionStore.isValidFullEmail(liveExpanded) || liveExpanded.contains("\n");
                specs.add(new CandidateSpec(
                        RamblerStripMacroResolver.formatSnippetChip(token, liveExpanded),
                        NativeMentionTag.slashSnippet(token, liveExpanded, entry.expansion, isPinned, noSpace), true));
            } else {
                boolean noSpace = active.emailDomainContext || RamblerAtMentionStore.isValidFullEmail(token);
                specs.add(new CandidateSpec(token, NativeMentionTag.entry(token, active.emailDomainContext, noSpace, isPinned), true));
            }
        }

        if (isSlashWithMacros && specs.size() < limit) {
            for (RamblerStripMacroResolver.MacroCandidate mc : RamblerStripMacroResolver.matchMacros(active.prefix, limit, effectiveClock)) {
                if (specs.size() >= limit) break;
                if (seenLower.add(mc.trigger.toLowerCase(Locale.US))) {
                    specs.add(new CandidateSpec(mc.displayLabel, NativeMentionTag.dynamicMacro(mc.trigger, mc.value), false));
                }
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
            Class<?> bundleClass = bundle.getClass();
            Method updateMethod;
            if (cachedTextCandidatesUpdatedOwner == bundleClass) {
                updateMethod = cachedTextCandidatesUpdatedMethod;
            } else {
                try {
                    updateMethod = bundleClass.getMethod(
                            RamblerDynamicConfig.AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD, boolean.class);
                } catch (Throwable ignored) {
                    updateMethod = null;
                }
                cachedTextCandidatesUpdatedMethod = updateMethod;
                cachedTextCandidatesUpdatedOwner = bundleClass;
            }
            if (updateMethod == null) return;
            updateMethod.invoke(bundle, Boolean.valueOf(hasCandidates));
        } catch (Throwable ignored) {}
    }

    private static Object resolveActiveBundle(InputMethodService service) {
        Object cached;
        synchronized (LOCK) { cached = activeInputBundle.get(); }
        if (cached != null || service == null) return cached;
        try {
            Class<?> serviceClass = service.getClass();
            Method getter;
            if (cachedImeActiveBundleOwner == serviceClass) {
                getter = cachedImeActiveBundleMethod;
            } else {
                try {
                    getter = serviceClass.getMethod(RamblerDynamicConfig.AT_MENTION_IME_ACTIVE_BUNDLE_METHOD);
                } catch (Throwable ignored) {
                    getter = null;
                }
                cachedImeActiveBundleMethod = getter;
                cachedImeActiveBundleOwner = serviceClass;
            }
            if (getter == null) return null;
            Object resolved = getter.invoke(service);
            if (resolved != null) synchronized (LOCK) { activeInputBundle = new WeakReference<>(resolved); }
            return resolved;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object resolveBundleFromDelegate(Object delegate) {
        if (delegate == null) return null;
        try {
            Class<?> ownerCls = delegate.getClass();
            Object entry = DELEGATE_BUNDLE_FIELDS.get(ownerCls);
            if (entry == null) {
                Field found = null;
                outer:
                for (Class<?> c = ownerCls; c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field candidate : c.getDeclaredFields()) {
                        if ("a".equals(candidate.getName()) && !candidate.getType().isPrimitive()) {
                            candidate.setAccessible(true);
                            found = candidate;
                            break outer;
                        }
                    }
                }
                entry = found != null ? found : MISSING_FIELD;
                DELEGATE_BUNDLE_FIELDS.putIfAbsent(ownerCls, entry);
            }
            return (entry instanceof Field f) ? f.get(delegate) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object buildCandidateViaBuilder(
            NativeBridgeHandles handles, String text, boolean deletable, int index, Object tag) {
        try {
            Object builder = handles.builderCtor.newInstance();
            handles.builderTextField.set(builder, text);
            handles.builderDescField.set(builder, text);
            handles.builderDeletableField.setBoolean(builder, deletable);
            handles.builderRankField.setInt(builder, index);
            handles.builderPosField.setInt(builder, index);
            handles.builderDataField.set(builder, tag);
            handles.builderRenderStyleField.setInt(builder, 1);
            return handles.builderBuildMethod.invoke(builder);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static NativeMentionTag extractMentionTag(Object payload, ClassLoader loader) {
        if (payload == null) return null;
        try {
            NativeBridgeHandles handles = resolveHandles(loader != null ? loader : payload.getClass().getClassLoader());
            if (handles == null) return null;
            Object candidateObj = null;
            if (handles.candidateClass.isInstance(payload)) {
                candidateObj = payload;
            } else {
                Class<?> payloadCls = payload.getClass();
                Field f;
                if (cachedWrapperCandidateOwner == payloadCls) {
                    f = cachedWrapperCandidateField;
                } else {
                    f = null;
                    outer:
                    for (Class<?> c = payloadCls; c != null && c != Object.class; c = c.getSuperclass()) {
                        for (Field field : c.getDeclaredFields()) {
                            if (handles.candidateClass.isAssignableFrom(field.getType())) {
                                field.setAccessible(true);
                                f = field;
                                break outer;
                            }
                        }
                    }
                    cachedWrapperCandidateField = f;
                    cachedWrapperCandidateOwner = payloadCls;
                }
                if (f != null) candidateObj = f.get(payload);
            }
            if (candidateObj == null) return null;
            return handles.candidateDataField.get(candidateObj) instanceof NativeMentionTag tag ? tag : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readEventKeyDataArray(Object event) throws Exception {
        Class<?> cls = event.getClass();
        Field f = cachedEventKeyDataOwner == cls ? cachedEventKeyDataField : null;
        if (f == null) {
            f = cls.getField("b");
            cachedEventKeyDataField = f;
            cachedEventKeyDataOwner = cls;
        }
        return f.get(event);
    }

    private static int readKeyDataCode(Object keyData) throws Exception {
        Class<?> cls = keyData.getClass();
        Field f = cachedKeyDataCodeOwner == cls ? cachedKeyDataCodeField : null;
        if (f == null) {
            f = cls.getField("c");
            cachedKeyDataCodeField = f;
            cachedKeyDataCodeOwner = cls;
        }
        return f.getInt(keyData);
    }

    private static Object readKeyDataPayload(Object keyData) throws Exception {
        Class<?> cls = keyData.getClass();
        Field f = cachedKeyDataPayloadOwner == cls ? cachedKeyDataPayloadField : null;
        if (f == null) {
            f = cls.getField("e");
            cachedKeyDataPayloadField = f;
            cachedKeyDataPayloadOwner = cls;
        }
        return f.get(keyData);
    }

    private static void clearPendingLocked() { pendingToken = null; pendingBeforeLen = -1; }

    private static void flushPendingToken(Context context) {
        if (context instanceof InputMethodService ims && isLiveEditorSensitiveOrIncognito(ims)) {
            synchronized (LOCK) { clearPendingLocked(); }
            return;
        }
        String toLearn;
        synchronized (LOCK) {
            if (noLearnSession || RamblerTextPipeline.isManualIncognitoActive()) { clearPendingLocked(); return; }
            toLearn = pendingToken;
            clearPendingLocked();
        }
        if (context != null && toLearn != null && RamblerAtMentionStore.isEnabled(context)) {
            if (toLearn.startsWith("#") && !RamblerAtMentionStore.isHashtagsEnabled(context)) return;
            RamblerAtMentionStore.recordPendingToken(context, toLearn);
        }
    }

    private static Handler mainHandlerOrNull() {
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper == null) return null;
        Handler h = cachedMainHandler;
        if (h != null && h.getLooper() == mainLooper) return h;
        Handler created = new Handler(mainLooper);
        cachedMainHandler = created;
        return created;
    }

    private static void postToMain(Runnable action) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() == mainLooper) action.run();
            else { Handler h = mainHandlerOrNull(); if (h != null) h.post(action); }
        } catch (Throwable ignored) {}
    }

    private static void postDeferredToMain(Runnable action) {
        try {
            Handler h = mainHandlerOrNull();
            if (h != null) h.post(action);
            else action.run();
        } catch (Throwable ignored) {}
    }

    private static Field getFieldOptional(Class<?> cls, String name) {
        try {
            return cls.getField(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method getMethodOptional(Class<?> cls, String name, Class<?>... params) {
        try {
            return cls.getMethod(name, params);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static NativeBridgeHandles resolveHandles(ClassLoader loader) {
        NativeBridgeHandles existing = cachedHandles;
        if (existing != null || loader == null) return existing;
        String candidateName = RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS;
        String builderName = RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS;
        if (loader == cachedFailedHandlesLoader
                && candidateName != null && candidateName.equals(cachedFailedCandidateClass)
                && builderName != null && builderName.equals(cachedFailedBuilderClass)) return null;
        try {
            Class<?> candidateClass = Class.forName(candidateName, false, loader);
            Class<?> builderClass = Class.forName(builderName, false, loader);
            Object bundle;
            synchronized (LOCK) { bundle = activeInputBundle.get(); }
            Field bundleWrapperField = null, wrapperControllerField = null, wrapperKeyboardField = null;
            Method wrapperActiveMethod = null, controllerAppendMethod = null;
            Method keyboardGetStatesMethod = null, keyboardHasStateMethod = null, keyboardChangeStateMethod = null;
            if (bundle != null) {
                bundleWrapperField = bundle.getClass().getField(RamblerDynamicConfig.AT_MENTION_BUNDLE_WRAPPER_FIELD);
                Class<?> wrapperClass = bundleWrapperField.getType();
                wrapperControllerField = wrapperClass.getField(RamblerDynamicConfig.AT_MENTION_WRAPPER_CONTROLLER_FIELD);
                wrapperActiveMethod = getMethodOptional(wrapperClass, RamblerDynamicConfig.AT_MENTION_WRAPPER_ACTIVE_METHOD);
                controllerAppendMethod = wrapperControllerField.getType().getMethod(
                        RamblerDynamicConfig.AT_MENTION_CONTROLLER_APPEND_METHOD, List.class, candidateClass, boolean.class);
                wrapperKeyboardField = getFieldOptional(wrapperClass, RamblerDynamicConfig.AT_MENTION_WRAPPER_KEYBOARD_FIELD);
                if (wrapperKeyboardField != null) {
                    Class<?> kbdClass = wrapperKeyboardField.getType();
                    keyboardGetStatesMethod = getMethodOptional(
                            kbdClass, RamblerDynamicConfig.AT_MENTION_KEYBOARD_GET_STATES_METHOD);
                    keyboardHasStateMethod = getMethodOptional(
                            kbdClass, RamblerDynamicConfig.AT_MENTION_KEYBOARD_HAS_STATE_METHOD, long.class);
                    keyboardChangeStateMethod = getMethodOptional(
                            kbdClass, RamblerDynamicConfig.AT_MENTION_KEYBOARD_CHANGE_STATE_METHOD,
                            long.class, boolean.class);
                }
            }
            NativeBridgeHandles built = new NativeBridgeHandles(
                    candidateClass, candidateClass.getField("a"), getFieldOptional(candidateClass, "b"),
                    getFieldOptional(candidateClass, "w"), candidateClass.getField("m"),
                    builderClass.getConstructor(), builderClass.getField("a"),
                    getFieldOptional(builderClass, "b"), builderClass.getField("c"),
                    builderClass.getField("f"), builderClass.getField("k"), builderClass.getField("l"),
                    builderClass.getField("m"), builderClass.getField("w"),
                    builderClass.getMethod("a"),
                    getMethodOptional(builderClass, RamblerDynamicConfig.AT_MENTION_BUILDER_COPY_METHOD, candidateClass),
                    bundleWrapperField, wrapperControllerField, wrapperActiveMethod, controllerAppendMethod,
                    wrapperKeyboardField, keyboardGetStatesMethod, keyboardHasStateMethod, keyboardChangeStateMethod);
            if (bundleWrapperField != null) cachedHandles = built;
            return built;
        } catch (Throwable ignored) {
            cachedFailedHandlesLoader = loader;
            cachedFailedCandidateClass = candidateName;
            cachedFailedBuilderClass = builderName;
            return null;
        }
    }

    private static final class NativeBridgeHandles {
        final Class<?> candidateClass;
        final Constructor<?> builderCtor;
        final Field candidateTextField, candidateLabelField, candidateRenderStyleField, candidateDataField;
        final Field builderTextField, builderLabelField, builderDescField, builderDeletableField;
        final Field builderRankField, builderPosField, builderDataField, builderRenderStyleField;
        final Field bundleWrapperField, wrapperControllerField, wrapperKeyboardField;
        final Method builderBuildMethod, builderCopyMethod, wrapperActiveMethod, controllerAppendMethod;
        final Method keyboardGetStatesMethod, keyboardHasStateMethod, keyboardChangeStateMethod;

        NativeBridgeHandles(Class<?> candidateClass, Field candidateTextField, Field candidateLabelField,
                Field candidateRenderStyleField, Field candidateDataField, Constructor<?> builderCtor,
                Field builderTextField, Field builderLabelField, Field builderDescField,
                Field builderDeletableField, Field builderRankField, Field builderPosField,
                Field builderDataField, Field builderRenderStyleField, Method builderBuildMethod,
                Method builderCopyMethod, Field bundleWrapperField, Field wrapperControllerField,
                Method wrapperActiveMethod, Method controllerAppendMethod, Field wrapperKeyboardField,
                Method keyboardGetStatesMethod, Method keyboardHasStateMethod, Method keyboardChangeStateMethod) {
            this.candidateClass = candidateClass;
            this.candidateTextField = candidateTextField;
            this.candidateLabelField = candidateLabelField;
            this.candidateRenderStyleField = candidateRenderStyleField;
            this.candidateDataField = candidateDataField;
            this.builderCtor = builderCtor;
            this.builderTextField = builderTextField;
            this.builderLabelField = builderLabelField;
            this.builderDescField = builderDescField;
            this.builderDeletableField = builderDeletableField;
            this.builderRankField = builderRankField;
            this.builderPosField = builderPosField;
            this.builderDataField = builderDataField;
            this.builderRenderStyleField = builderRenderStyleField;
            this.builderBuildMethod = builderBuildMethod;
            this.builderCopyMethod = builderCopyMethod;
            this.bundleWrapperField = bundleWrapperField;
            this.wrapperControllerField = wrapperControllerField;
            this.wrapperActiveMethod = wrapperActiveMethod;
            this.controllerAppendMethod = controllerAppendMethod;
            this.wrapperKeyboardField = wrapperKeyboardField;
            this.keyboardGetStatesMethod = keyboardGetStatesMethod;
            this.keyboardHasStateMethod = keyboardHasStateMethod;
            this.keyboardChangeStateMethod = keyboardChangeStateMethod;
        }
    }
}
