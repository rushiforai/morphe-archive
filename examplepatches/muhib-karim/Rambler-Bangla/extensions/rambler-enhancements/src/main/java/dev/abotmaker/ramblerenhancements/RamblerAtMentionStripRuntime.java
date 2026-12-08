/*
 * Rambler Bangla - Native Gboard suggestion-strip Strip 2.0 runtime.
 *
 * Integrates personalized @handles, #hashtags, /commands, /snippets, dynamic /macros,
 * email domains, manual phone numbers, SwiftKey shortcuts, and SwiftKey Shift strip re-casing
 * directly into Gboard's own native suggestion strip (InputBundle / CandidateViewBuilder /
 * LatinFixedCountCandidatesHolderView) — zero floating overlays, full native theme styling,
 * native drag-up-to-remove support, and strict fail-closed privacy in sensitive/incognito fields.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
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

    static final class NativeMentionTag {
        final String token;
        final String commitText;
        final boolean emailDomainContext;
        final boolean isShortcut;
        final String shortcutTrigger;
        final boolean noTrailingSpace;
        final boolean stripCase;
        final int stripCaseLeftLen;
        final int stripCaseRightLen;
        final boolean pinned;
        final boolean isDynamicMacro;
        final String rawExpansionTemplate;

        NativeMentionTag(String token, boolean emailDomainContext) {
            this(token, emailDomainContext, false, null, emailDomainContext);
        }

        NativeMentionTag(
                String token,
                boolean emailDomainContext,
                boolean isShortcut,
                String shortcutTrigger,
                boolean noTrailingSpace) {
            this(token, token, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    false, 0, 0, false, false, null);
        }

        NativeMentionTag(
                String token,
                String commitText,
                boolean emailDomainContext,
                boolean isShortcut,
                String shortcutTrigger,
                boolean noTrailingSpace,
                boolean stripCase,
                int stripCaseLeftLen,
                int stripCaseRightLen,
                boolean pinned,
                boolean isDynamicMacro,
                String rawExpansionTemplate) {
            this.token = token;
            this.commitText = commitText != null ? commitText : token;
            this.emailDomainContext = emailDomainContext;
            this.isShortcut = isShortcut;
            this.shortcutTrigger = shortcutTrigger;
            this.noTrailingSpace = noTrailingSpace;
            this.stripCase = stripCase;
            this.stripCaseLeftLen = stripCaseLeftLen;
            this.stripCaseRightLen = stripCaseRightLen;
            this.pinned = pinned;
            this.isDynamicMacro = isDynamicMacro;
            this.rawExpansionTemplate = rawExpansionTemplate;
        }

        /** SwiftKey-style suggestion that rewrites the whole word touching the cursor. */
        static NativeMentionTag stripCase(String text, int leftLen, int rightLen) {
            return new NativeMentionTag(
                    text, text, false, false, null, true, true, leftLen, rightLen,
                    false, false, null);
        }

        /** Standard learned store entry (@mention, @domain, #hashtag, /command, email, phone). */
        static NativeMentionTag entry(
                String token,
                boolean emailDomainContext,
                boolean noTrailingSpace,
                boolean pinned) {
            return new NativeMentionTag(
                    token, token, emailDomainContext, false, null, noTrailingSpace,
                    false, 0, 0, pinned, false, null);
        }

        /** Custom /snippet whose display chip previews the expansion and commits expanded text. */
        static NativeMentionTag slashSnippet(
                String trigger,
                String expandedValue,
                String rawTemplate,
                boolean pinned,
                boolean noTrailingSpace) {
            return new NativeMentionTag(
                    trigger, expandedValue, false, false, null, noTrailingSpace,
                    false, 0, 0, pinned, false, rawTemplate);
        }

        /** Built-in dynamic slash macro (/date, /time, /now, /bdate), re-evaluated live on tap. */
        static NativeMentionTag dynamicMacro(String trigger, String evaluatedValue) {
            return new NativeMentionTag(
                    trigger, evaluatedValue, false, false, null, false,
                    false, 0, 0, false, true, null);
        }

        /** SwiftKey custom text-expansion shortcut. */
        static NativeMentionTag shortcut(
                String expansion, String trigger, boolean noTrailingSpace, boolean pinned) {
            return new NativeMentionTag(
                    expansion, expansion, false, true, trigger, noTrailingSpace,
                    false, 0, 0, pinned, false, null);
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

    private static final Object LOCK = new Object();
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<Object> activeInputBundle = new WeakReference<>(null);
    // Fail-closed defaults until onInputViewStarted receives a valid, non-sensitive EditorInfo.
    private static boolean noLearnSession = true;
    private static boolean noSuggestSession = true;
    private static boolean phoneFieldSession = false;
    private static boolean emailFieldSession = false;
    private static boolean nativeSuggestionsActive;
    private static String lastNativeRenderKey;
    private static final Set<String> sessionLearnedKeys = new LinkedHashSet<String>();
    private static String pendingToken;
    private static int pendingBeforeLen = -1;
    private static volatile int latestSelectionStart = -1;
    // Coalescing state for bursty / re-entrant onSelectionUpdated events.
    private static volatile Handler cachedMainHandler;
    private static boolean refreshScheduled;
    private static boolean refreshInProgress;
    private static boolean refreshPendingRerun;
    private static final Runnable COALESCED_REFRESH_RUNNABLE = () -> {
        InputMethodService service;
        synchronized (LOCK) {
            refreshScheduled = false;
            service = activeService.get();
        }
        if (service != null) {
            runCoalescedRefreshOnMain(service);
        }
    };
    // Cursor text snapshot the strip was last re-cased for (see stripCaseContextIsStale).
    private static String stripCaseContext;
    // Set once Gboard's candidate list is known to be out of date for the cursor; the rest of that
    // Shift cycle then uses the fresh single-word fallback instead of re-casing a stale strip.
    private static boolean stripCaseStale;

    // Cached reflection handles (resolved once per Gboard process)
    private static volatile NativeBridgeHandles cachedHandles;
    private static volatile ClassLoader cachedFailedHandlesLoader;
    private static volatile String cachedFailedCandidateClass;
    private static volatile String cachedFailedBuilderClass;
    private static volatile Method cachedSwiftKeyReadEnabled;
    private static volatile Method cachedSwiftKeyReadTypingStats;
    private static volatile Method cachedSwiftKeyReadAutoSpace;
    private static volatile Method cachedSwiftKeyOnSuggestionAccepted;
    private static volatile boolean swiftKeyReflectionProbed;
    private static volatile Field cachedEventKeyDataField;
    private static volatile Field cachedKeyDataCodeField;
    private static volatile Field cachedKeyDataPayloadField;
    private static volatile Field cachedWrapperCandidateField;
    private static volatile Field cachedDelegateBundleField;
    private static volatile Method cachedTextCandidatesUpdatedMethod;
    private static volatile Class<?> cachedTextCandidatesUpdatedOwner;
    private static volatile Method cachedImeActiveBundleMethod;
    private static volatile Class<?> cachedImeActiveBundleOwner;
    // Display-text field of Gboard's own Candidate class, probed once (see resolveCandidateTextField).
    private static volatile Field cachedCandidateTextField;
    private static volatile boolean candidateTextFieldProbed;
    // Optional test-only field overrides for verifying direct restore without Gboard classes.
    private static volatile Field testRestoreTextField;
    private static volatile Field testRestoreDataField;

    private RamblerAtMentionStripRuntime() {
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            Context fieldCtx = receiver instanceof Context ctx ? ctx : null;
            RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(fieldCtx);
            RamblerLearnedFixesTracker.onFieldChanged(fieldCtx, info);
            RamblerVoiceOrbRuntime.onInputViewStarted(receiver, info);
            RamblerRowSwipeRuntime.onInputSessionChanged();
            RamblerTextPipeline.scheduleIdleBanglaPreload(fieldCtx);
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
                return;
            }
            if (!(receiver instanceof InputMethodService service)) {
                return;
            }
            flushPendingToken(service);
            boolean noLearn = shouldDisableLearning(info);
            boolean noSuggest = shouldDisableSuggestions(info);
            boolean phoneField = isPhoneInputField(info);
            boolean emailField = !noSuggest && !phoneField && isEmailInputField(info);
            synchronized (LOCK) {
                if (activeService.get() != service) {
                    activeService = new WeakReference<>(service);
                }
                noLearnSession = noLearn;
                noSuggestSession = noSuggest;
                phoneFieldSession = phoneField;
                emailFieldSession = emailField;
                nativeSuggestionsActive = false;
                lastNativeRenderKey = null;
                sessionLearnedKeys.clear();
                clearPendingLocked();
                latestSelectionStart = -1;
                cancelScheduledRefresh();
                refreshScheduled = false;
                refreshPendingRerun = false;
            }
            restoreStripCaseCandidates(cachedHandles);
            clearStripCaseState();
            RamblerSwiftKeyStripCase.resetSessionState();
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    public static void onInputViewFinished(Object receiver) {
        try {
            RamblerLearnedFixesTracker.finishTracking();
            RamblerVoiceOrbRuntime.onInputViewFinished();
            RamblerRowSwipeRuntime.onInputSessionChanged();
            RamblerTextPipeline.cancelPendingBanglaPreload();
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
                return;
            }
            InputMethodService service = receiver instanceof InputMethodService ims
                    ? ims
                    : null;
            if (service == null) {
                synchronized (LOCK) {
                    service = activeService.get();
                }
            }
            flushPendingToken(service);
            synchronized (LOCK) {
                noLearnSession = true;
                noSuggestSession = true;
                phoneFieldSession = false;
                emailFieldSession = false;
                nativeSuggestionsActive = false;
                lastNativeRenderKey = null;
                clearPendingLocked();
                cancelScheduledRefresh();
                refreshScheduled = false;
                refreshPendingRerun = false;
            }
            restoreStripCaseCandidates(cachedHandles);
            clearStripCaseState();
            RamblerSwiftKeyStripCase.resetSessionState();
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    public static void onSelectionUpdated(
            Object receiver, View inputView, int selectionStart, int selectionEnd) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
                return;
            }
            if (!(receiver instanceof InputMethodService service)) {
                return;
            }
            boolean collapsed = selectionStart >= 0 && selectionStart == selectionEnd;
            boolean shouldClearStrip = false;
            boolean shouldStop = false;
            synchronized (LOCK) {
                if (activeService.get() != service) {
                    activeService = new WeakReference<>(service);
                }
                if (!collapsed) {
                    // Guard against Select-All + Delete flushing an aborted pending token.
                    clearPendingLocked();
                }
                if (noSuggestSession || !collapsed) {
                    shouldClearStrip = nativeSuggestionsActive;
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                    cancelScheduledRefresh();
                    refreshScheduled = false;
                    refreshPendingRerun = false;
                    shouldStop = true;
                }
            }
            if (shouldStop) {
                if (shouldClearStrip) {
                    postToMain(() -> triggerNativeStripUpdate(service, false));
                }
                return;
            }
            if (!isStripFeatureActive(service)) {
                synchronized (LOCK) {
                    cancelScheduledRefresh();
                    refreshScheduled = false;
                    refreshPendingRerun = false;
                    if (nativeSuggestionsActive) {
                        nativeSuggestionsActive = false;
                        lastNativeRenderKey = null;
                        shouldClearStrip = true;
                    }
                }
                if (shouldClearStrip) {
                    postToMain(() -> triggerNativeStripUpdate(service, false));
                }
                return;
            }
            latestSelectionStart = selectionStart;
            scheduleCoalescedRefresh(service);
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    public static void onInputWindowHidden() {
        try {
            InputMethodService prevService;
            synchronized (LOCK) {
                prevService = activeService.get();
            }
            flushPendingToken(prevService);
            synchronized (LOCK) {
                activeService.clear();
                activeInputBundle.clear();
                noLearnSession = true;
                noSuggestSession = true;
                phoneFieldSession = false;
                emailFieldSession = false;
                nativeSuggestionsActive = false;
                lastNativeRenderKey = null;
                sessionLearnedKeys.clear();
                clearPendingLocked();
                latestSelectionStart = -1;
                cancelScheduledRefresh();
                refreshScheduled = false;
                refreshPendingRerun = false;
            }
            restoreStripCaseCandidates(cachedHandles);
            clearStripCaseState();
            RamblerSwiftKeyStripCase.resetSessionState();
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        } finally {
            RamblerTextPipeline.clearActiveEditorInfo();
            RamblerLearnedFixesTracker.onKeyboardHidden();
            RamblerVoiceOrbRuntime.onInputWindowHidden();
            RamblerRowSwipeRuntime.onInputSessionChanged();
        }
    }

    /**
     * Hook at entry of {@code InputBundle.textCandidatesUpdated(boolean)} ({@code pbh.K(Z)V}).
     * Remembers the active {@code InputBundle} and prevents async decoder updates from wiping
     * active personalized suggestions.
     */
    public static boolean onTextCandidatesUpdated(Object inputBundle, boolean hasCandidates) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || inputBundle == null) {
                return hasCandidates;
            }
            InputMethodService service;
            boolean noSuggest;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) {
                    activeInputBundle = new WeakReference<>(inputBundle);
                }
                service = activeService.get();
                noSuggest = noSuggestSession;
            }
            if (hasCandidates || noSuggest || service == null
                    || !isStripFeatureActive(service)) {
                return hasCandidates;
            }
            if (hasActiveSuggestionsNow(service)) {
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return hasCandidates;
        }
    }

    /**
     * Hook at entry of {@code IKeyboardDelegate.requestCandidates(int, boolean)}
     * ({@code pbo.aa(IZ)V}). Feeds native Gboard {@code Candidate} ({@code owu}) objects
     * directly into Gboard's own suggestion strip when an active Strip 2.0 prefix or SwiftKey
     * shortcut/strip-case matches.
     */
    public static boolean trySupplyNativeCandidatesFromDelegate(
            Object keyboardDelegate, int maxCount) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || keyboardDelegate == null) {
                return false;
            }
            Object inputBundle = resolveBundleFromDelegate(keyboardDelegate);
            if (inputBundle == null) {
                return false;
            }
            InputMethodService service;
            boolean noSuggest;
            boolean phoneField;
            boolean emailField;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) {
                    activeInputBundle = new WeakReference<>(inputBundle);
                }
                service = activeService.get();
                noSuggest = noSuggestSession;
                phoneField = phoneFieldSession;
                emailField = emailFieldSession;
            }
            if (noSuggest || service == null) {
                return false;
            }
            int caseMode = phoneField
                    ? RamblerSwiftKeyStripCase.CASE_NONE
                    : RamblerSwiftKeyStripCase.currentShiftCaseMode();
            boolean shiftCaseActive = caseMode != RamblerSwiftKeyStripCase.CASE_NONE;
            boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            boolean hasMutations = RamblerSwiftKeyStripRecase.hasMutations();
            if (!shiftCaseActive && !hasMutations && !atMentionsEnabled && !shortcutsActive) {
                return false;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return false;
            }
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            if (!shiftCaseActive
                    && !hasMutations
                    && !canHaveStripCandidates(
                            service, before, emailField, phoneField,
                            atMentionsEnabled, shortcutsActive)) {
                synchronized (LOCK) {
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                }
                return false;
            }
            CharSequence after = shiftCaseActive
                    ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0)
                    : "";
            int limit = Math.max(3, Math.min(maxCount > 0 ? maxCount : MAX_CANDIDATES, MAX_CANDIDATES));

            NativeBridgeHandles handles = resolveHandles(inputBundle.getClass().getClassLoader());
            if (handles == null) {
                return false;
            }
            Object controller = resolveStripController(handles, inputBundle);
            if (controller == null) {
                return false;
            }

            // 0. SwiftKey-style Shift: re-case the candidates Gboard is ALREADY showing, so the whole
            //    strip cycles lower -> Title -> UPPER like SwiftKey instead of only one appended word.
            if (!phoneField) {
                String caseContext = !shiftCaseActive
                        ? null
                        : stripCaseContextKey(before, after);
                if (!shiftCaseActive) {
                    restoreStripCaseCandidates(handles);
                    clearStripCaseState();
                } else if (stripCaseContextIsStale(caseContext)) {
                    restoreStripCaseCandidates(handles);
                } else if (recaseNativeStripCandidates(
                        handles, controller, caseMode, before, after, caseContext)) {
                    synchronized (LOCK) {
                        nativeSuggestionsActive = true;
                        lastNativeRenderKey = "case-native|" + caseMode;
                    }
                    return true;
                }
            }

            ResolvedCandidates resolved = resolveCandidates(
                    service, before, after, limit, emailField, phoneField,
                    atMentionsEnabled, shortcutsActive);
            if (resolved == null || resolved.specs.isEmpty()) {
                synchronized (LOCK) {
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                }
                return false;
            }

            List<Object> nativeCandidates = new ArrayList<Object>(resolved.specs.size());
            for (int i = 0; i < resolved.specs.size(); i++) {
                CandidateSpec spec = resolved.specs.get(i);
                Object candidate = buildNativeCandidate(handles, spec, i);
                if (candidate != null) {
                    nativeCandidates.add(candidate);
                }
            }
            if (nativeCandidates.isEmpty()) {
                return false;
            }

            handles.controllerAppendMethod.invoke(controller, nativeCandidates, null, Boolean.FALSE);
            boolean caseAppend = resolved.renderKey != null && resolved.renderKey.startsWith("case|");
            synchronized (LOCK) {
                nativeSuggestionsActive = !caseAppend;
                lastNativeRenderKey = caseAppend ? null : resolved.renderKey;
            }
            return !caseAppend;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hook at entry of {@code GoogleInputMethodService.handleEvent(Event)} ({@code phr.aw(Lohe;)Z}).
     * Intercepts native suggestion-strip tap ({@code -10002}) and long-press/drag remove
     * ({@code -10031}) ONLY for candidates tagged with {@link NativeMentionTag}.
     */
    public static boolean tryHandleNativeCandidateEvent(Object receiver, Object event) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                    || !(receiver instanceof InputMethodService service)
                    || event == null) {
                return false;
            }
            Object keyDataArray = readEventKeyDataArray(event);
            if (keyDataArray == null || !keyDataArray.getClass().isArray()) {
                return false;
            }
            Object[] objectArray = keyDataArray instanceof Object[] arr ? arr : null;
            int len = objectArray != null ? objectArray.length : Array.getLength(keyDataArray);
            for (int i = 0; i < len; i++) {
                Object keyData = objectArray != null ? objectArray[i] : Array.get(keyDataArray, i);
                if (keyData == null) {
                    continue;
                }
                int keyCode = readKeyDataCode(keyData);
                if (keyCode != KEYCODE_SELECT_TEXT_CANDIDATE
                        && keyCode != KEYCODE_DELETE_CANDIDATE) {
                    continue;
                }
                Object payload = readKeyDataPayload(keyData);
                NativeMentionTag tag = extractMentionTag(payload, service.getClassLoader());
                if (tag == null) {
                    continue;
                }
                if (keyCode == KEYCODE_DELETE_CANDIDATE) {
                    handleNativeDelete(service, tag);
                } else {
                    handleNativeSelect(service, tag);
                }
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Pure helper (unit-tested): computes the final committed text for a tapped strip candidate,
     * re-evaluating built-in dynamic macros and {@code /snippet} placeholders live and respecting
     * {@code autoSpaceEnabled} + {@link #needsTrailingSpace(CharSequence)}.
     */
    static String computeCommitText(
            NativeMentionTag tag,
            CharSequence afterCursor,
            boolean autoSpaceEnabled,
            RamblerStripMacroResolver.Clock clock) {
        if (tag == null) {
            return "";
        }
        String base;
        if (tag.isDynamicMacro) {
            String live = RamblerStripMacroResolver.evaluateMacro(tag.token, clock);
            base = live != null ? live : (tag.commitText != null ? tag.commitText : "");
        } else if (tag.rawExpansionTemplate != null) {
            base = RamblerStripMacroResolver.expandPlaceholders(tag.rawExpansionTemplate, clock);
        } else {
            base = tag.commitText != null ? tag.commitText : (tag.token != null ? tag.token : "");
        }
        boolean appendSpace = !tag.noTrailingSpace
                && autoSpaceEnabled
                && needsTrailingSpace(afterCursor);
        return appendSpace ? (base + " ") : base;
    }

    private static void handleNativeSelect(InputMethodService service, NativeMentionTag tag) {
        try {
            InputConnection ic = service.getCurrentInputConnection();
            if (tag.stripCase) {
                commitStripCase(service, ic, tag);
                // SwiftKey clears Shift once its suggestion is applied.
                RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE);
                if (ic != null) {
                    recordSwiftKeySuggestionAccepted(service);
                }
                return;
            }
            boolean emailField;
            boolean noLearn;
            synchronized (LOCK) {
                emailField = emailFieldSession;
                noLearn = noLearnSession;
            }
            boolean committed = false;
            CharSequence beforeCursor = null;
            int deleteCount = -1;
            if (ic != null) {
                beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
                CharSequence afterCursor = ic.getTextAfterCursor(2, 0);
                if (tag.isShortcut) {
                    RamblerSwiftKeyShortcutsStore.ActiveMatch m =
                            RamblerSwiftKeyShortcutsStore.matchBeforeCursor(service, beforeCursor, 1);
                    if (m != null) {
                        deleteCount = m.deleteCount;
                    }
                } else {
                    RamblerAtMentionStore.ActivePrefix current =
                            RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
                    if (current != null) {
                        deleteCount = current.deleteCount;
                    }
                }
                if (deleteCount > 0) {
                    String commit = computeCommitText(
                            tag,
                            afterCursor,
                            isAutoSpaceEnabled(service),
                            RamblerStripMacroResolver.activeClock());
                    ic.beginBatchEdit();
                    try {
                        if (ic.deleteSurroundingText(deleteCount, 0)) {
                            committed = ic.commitText(commit, 1);
                        }
                    } finally {
                        ic.endBatchEdit();
                    }
                }
            }
            if (committed) {
                recordSwiftKeySuggestionAccepted(service);
                // Only record usage after an actual commit succeeds, never in no-learn sessions,
                // never for SwiftKey shortcuts, and never for dynamic macro outputs.
                recordAcceptedChipUsage(
                        service, tag, beforeCursor, deleteCount, latestSelectionStart, noLearn);
            }
        } finally {
            synchronized (LOCK) {
                clearPendingLocked();
                nativeSuggestionsActive = false;
                lastNativeRenderKey = null;
            }
            triggerNativeStripUpdate(service, false);
        }
    }

    /** Applies a SwiftKey-style re-cased word: only the tapped suggestion changes the text. */
    private static void commitStripCase(
            InputMethodService service, InputConnection ic, NativeMentionTag tag) {
        if (ic == null) {
            return;
        }
        ic.beginBatchEdit();
        try {
            if (tag.stripCaseRightLen > 0) {
                ic.deleteSurroundingText(0, tag.stripCaseRightLen);
            }
            if (tag.stripCaseLeftLen > 0) {
                ic.deleteSurroundingText(tag.stripCaseLeftLen, 0);
            }
            ic.commitText(tag.token, 1);
            if (isAutoSpaceEnabled(service)
                    && needsTrailingSpace(ic.getTextAfterCursor(2, 0))) {
                ic.commitText(" ", 1);
            }
        } finally {
            ic.endBatchEdit();
        }
    }

    /**
     * Records a single accepted Strip 2.0 chip usage and pre-seeds {@code sessionLearnedKeys} so
     * the immediate {@code onSelectionUpdated} / {@code refreshNativeStrip} pass after commit
     * cannot double-count the same token (+2 -> +1).
     */
    static void recordAcceptedChipUsage(
            Context context,
            NativeMentionTag tag,
            CharSequence beforeCursor,
            int deleteCount,
            int cursorOffset,
            boolean noLearn) {
        if (context == null || tag == null || tag.isShortcut || tag.isDynamicMacro || noLearn) {
            return;
        }
        boolean skipHashtag = tag.token != null
                && tag.token.startsWith("#")
                && !RamblerAtMentionStore.isHashtagsEnabled(context);
        if (skipHashtag) {
            return;
        }
        int oldBeforeLen = beforeCursor != null ? beforeCursor.length() : -1;
        int tokenRelPos = (oldBeforeLen >= 0 && deleteCount > 0 && oldBeforeLen >= deleteCount)
                ? (oldBeforeLen - deleteCount)
                : -1;
        if (tag.emailDomainContext) {
            RamblerAtMentionStore.recordToken(
                    context, tag.token, RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN);
            if (tokenRelPos >= 0 && tag.token != null) {
                String domainKey = computeLearnedDedupKey(
                        tag.token, tokenRelPos, oldBeforeLen, cursorOffset);
                synchronized (LOCK) {
                    addSessionLearnedKeyLocked(domainKey);
                }
            }
            if (beforeCursor != null && deleteCount > 0 && beforeCursor.length() >= deleteCount) {
                String completedBefore = beforeCursor
                        .subSequence(0, beforeCursor.length() - deleteCount).toString()
                        + tag.token;
                String fullEmail = RamblerAtMentionStore.extractPendingToken(completedBefore);
                if (fullEmail != null && RamblerAtMentionStore.isValidFullEmail(fullEmail)) {
                    RamblerAtMentionStore.recordToken(
                            context,
                            fullEmail,
                            RamblerAtMentionStore.EntryKind.FULL_EMAIL);
                    if (tokenRelPos >= 0 && tag.token != null) {
                        int fullEmailRelPos = tokenRelPos - (fullEmail.length() - tag.token.length());
                        if (fullEmailRelPos >= 0) {
                            String emailKey = computeLearnedDedupKey(
                                    fullEmail, fullEmailRelPos, oldBeforeLen, cursorOffset);
                            synchronized (LOCK) {
                                addSessionLearnedKeyLocked(emailKey);
                            }
                        }
                    }
                }
            }
        } else {
            RamblerAtMentionStore.recordToken(context, tag.token);
            if (tokenRelPos >= 0 && tag.token != null) {
                String key = computeLearnedDedupKey(
                        tag.token, tokenRelPos, oldBeforeLen, cursorOffset);
                synchronized (LOCK) {
                    addSessionLearnedKeyLocked(key);
                }
            }
        }
    }

    private static boolean addSessionLearnedKeyLocked(String learnedKey) {
        boolean isNew = sessionLearnedKeys.add(learnedKey);
        if (isNew && sessionLearnedKeys.size() > MAX_SESSION_LEARNED_KEYS) {
            Iterator<String> it = sessionLearnedKeys.iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        return isNew;
    }

    static boolean shouldRecordSwiftKeySuggestionStats(
            boolean noLearn,
            boolean phoneField,
            boolean manualIncognito,
            boolean swiftKeyEnabled,
            boolean typingStatsEnabled) {
        return !noLearn && !phoneField && !manualIncognito
                && swiftKeyEnabled && typingStatsEnabled;
    }

    private static void ensureSwiftKeyReflection() {
        if (swiftKeyReflectionProbed) {
            return;
        }
        try {
            Class<?> settingsCls = Class.forName(
                    "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings");
            cachedSwiftKeyReadEnabled = settingsCls.getMethod("readEnabled", Context.class);
            cachedSwiftKeyReadTypingStats =
                    settingsCls.getMethod("readTypingStatsEnabled", Context.class);
            cachedSwiftKeyReadAutoSpace =
                    settingsCls.getMethod("readAutoSpaceEnabled", Context.class);
            try {
                Class<?> statsCls = Class.forName(
                        "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyTypingStats");
                cachedSwiftKeyOnSuggestionAccepted =
                        statsCls.getMethod("onSuggestionAccepted", Context.class);
            } catch (Throwable ignored) {
                // Optional stats helper absent.
            }
        } catch (Throwable ignored) {
            // Extension class optional in minimal builds.
        } finally {
            swiftKeyReflectionProbed = true;
        }
    }

    /** Records a suggestion tap in SwiftKey typing stats when SwiftKey Mode + Typing Stats are active. */
    private static void recordSwiftKeySuggestionAccepted(Context context) {
        if (context == null) {
            return;
        }
        boolean noLearn;
        boolean phoneField;
        synchronized (LOCK) {
            noLearn = noLearnSession;
            phoneField = phoneFieldSession;
        }
        if (noLearn || phoneField || RamblerTextPipeline.isManualIncognitoActive()) {
            return;
        }
        try {
            ensureSwiftKeyReflection();
            Method readEnabled = cachedSwiftKeyReadEnabled;
            Method readStats = cachedSwiftKeyReadTypingStats;
            Method onAccepted = cachedSwiftKeyOnSuggestionAccepted;
            if (readEnabled == null || readStats == null || onAccepted == null) {
                return;
            }
            Object enabled = readEnabled.invoke(null, context);
            Object statsEnabled = readStats.invoke(null, context);
            if (!shouldRecordSwiftKeySuggestionStats(
                    noLearn,
                    phoneField,
                    RamblerTextPipeline.isManualIncognitoActive(),
                    Boolean.TRUE.equals(enabled),
                    Boolean.TRUE.equals(statsEnabled))) {
                return;
            }
            onAccepted.invoke(null, context);
        } catch (Throwable ignored) {
            // Extension class optional in minimal builds.
        }
    }

    /** Reads the SwiftKey Mode "space after applied suggestion" switch without a hard dependency. */
    static boolean isAutoSpaceEnabled(Object service) {
        try {
            if (!(service instanceof Context)) {
                return true;
            }
            ensureSwiftKeyReflection();
            Method readEnabled = cachedSwiftKeyReadEnabled;
            Method readAutoSpace = cachedSwiftKeyReadAutoSpace;
            if (readEnabled == null || readAutoSpace == null) {
                return true;
            }
            Object masterEnabled = readEnabled.invoke(null, service);
            if (!Boolean.TRUE.equals(masterEnabled)) {
                return true; // SwiftKey Mode OFF -> stock Gboard trailing-space behaviour.
            }
            Object enabled = readAutoSpace.invoke(null, service);
            return Boolean.TRUE.equals(enabled);
        } catch (Throwable ignored) {
            return true; // Default to Gboard-matching behaviour.
        }
    }

    /** True when a committed word should be followed by a space to match Gboard's behaviour. */
    static boolean needsTrailingSpace(CharSequence after) {
        if (after == null || after.length() == 0) {
            return true;
        }
        char next = after.charAt(0);
        if (Character.isWhitespace(next) || next == '\n' || next == '\u00A0') {
            return false;
        }
        // Sentence punctuation stays glued to the word; everything else gets a space.
        return ".,;:!?)]}'\"…、。،؟".indexOf(next) < 0;
    }

    /** The controller that owns the strip's candidate list, or {@code null}. */
    private static Object resolveStripController(
            NativeBridgeHandles handles, Object inputBundle) {
        try {
            Object wrapper = handles.bundleWrapperField.get(inputBundle);
            if (wrapper == null) {
                return null;
            }
            if (handles.wrapperActiveMethod != null
                    && !Boolean.TRUE.equals(handles.wrapperActiveMethod.invoke(wrapper))) {
                return null;
            }
            return handles.wrapperControllerField.get(wrapper);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Identity of the text the strip's current predictions belong to. */
    private static String stripCaseContextKey(CharSequence before, CharSequence after) {
        return (before == null ? "" : before.toString())
                + '\u0000'
                + (after == null ? "" : after.toString());
    }

    private static boolean stripCaseContextIsStale(String contextKey) {
        synchronized (LOCK) {
            if (stripCaseStale) {
                return true;
            }
            if (stripCaseContext != null
                    && !stripCaseContext.equals(contextKey)
                    && RamblerSwiftKeyStripRecase.hasMutations()) {
                stripCaseStale = true;
                return true;
            }
            return false;
        }
    }

    /** Forgets the re-casing bookkeeping for the current Shift cycle. */
    private static void clearStripCaseState() {
        synchronized (LOCK) {
            stripCaseContext = null;
            stripCaseStale = false;
        }
    }

    private static boolean recaseNativeStripCandidates(
            NativeBridgeHandles handles,
            Object controller,
            int mode,
            CharSequence before,
            CharSequence after,
            String contextKey) {
        try {
            int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
            if (lengths == null) {
                return false;
            }
            List<Object> candidates =
                    RamblerSwiftKeyStripRecase.findCandidateList(controller, handles.candidateClass);
            if (candidates == null || candidates.isEmpty()) {
                return false;
            }
            Field textField = resolveCandidateTextField(handles);
            if (textField == null) {
                return false;
            }
            int recased = RamblerSwiftKeyStripRecase.recaseInPlace(
                    candidates,
                    handles.candidateClass,
                    textField,
                    handles.candidateDataField,
                    mode,
                    lengths[0],
                    lengths[1]);
            if (recased <= 0) {
                return false;
            }
            synchronized (LOCK) {
                stripCaseContext = contextKey;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void recaseNativeStripOnShiftTap(InputMethodService service) {
        try {
            int mode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (mode == RamblerSwiftKeyStripCase.CASE_NONE || service == null) {
                return;
            }
            boolean blocked;
            synchronized (LOCK) {
                blocked = noSuggestSession || phoneFieldSession;
            }
            if (blocked) {
                return;
            }
            clearStripCaseState();
            Object bundle = resolveActiveBundle(service);
            if (bundle == null) {
                return;
            }
            NativeBridgeHandles handles = resolveHandles(bundle.getClass().getClassLoader());
            if (handles == null) {
                return;
            }
            Object controller = resolveStripController(handles, bundle);
            if (controller == null) {
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return;
            }
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
            recaseNativeStripCandidates(
                    handles, controller, mode, before, after, stripCaseContextKey(before, after));
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    /**
     * Directly restores any in-place re-cased candidates when the 3rd Shift tap cycles back from
     * {@code CASE_UPPER -> CASE_NONE} without triggering a destructive mid-word strip recompute.
     */
    static void restoreStripCaseCandidatesDirect(InputMethodService service) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                && !RamblerSwiftKeyStripRecase.hasMutations()) {
            return;
        }
        Runnable restoreAction = () -> {
            NativeBridgeHandles handles = cachedHandles;
            if (handles == null && service != null) {
                Object bundle = resolveActiveBundle(service);
                if (bundle != null) {
                    handles = resolveHandles(bundle.getClass().getClassLoader());
                }
            }
            restoreStripCaseCandidates(handles);
            clearStripCaseState();
            synchronized (LOCK) {
                if (lastNativeRenderKey != null
                        && lastNativeRenderKey.startsWith("case-native|")) {
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                }
            }
        };
        if (service != null) {
            postToMain(restoreAction);
        } else {
            restoreAction.run();
        }
    }

    /** Puts every candidate we re-cased back to the text and payload Gboard produced. */
    private static void restoreStripCaseCandidates(NativeBridgeHandles handles) {
        try {
            if (!RamblerSwiftKeyStripRecase.hasMutations()) {
                return;
            }
            Field textField = handles != null ? cachedCandidateTextField : testRestoreTextField;
            Field dataField = handles != null ? handles.candidateDataField : testRestoreDataField;
            if (textField == null && dataField == null) {
                return;
            }
            // Never probe the text field from here: this runs on the way back to stock behaviour and
            // must stay allocation-free (a null field simply means nothing was ever re-cased).
            RamblerSwiftKeyStripRecase.restoreAll(textField, dataField);
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    static void setTestRestoreFieldsForTesting(Field textField, Field dataField) {
        testRestoreTextField = textField;
        testRestoreDataField = dataField;
    }

    private static Field resolveCandidateTextField(NativeBridgeHandles handles) {
        if (candidateTextFieldProbed) {
            return cachedCandidateTextField;
        }
        Field resolved = null;
        try {
            String sentinel = "ramblerStripCase" + System.nanoTime();
            Object builder = handles.builderCtor.newInstance();
            handles.builderTextField.set(builder, sentinel);
            handles.builderDescField.set(builder, sentinel);
            handles.builderDeletableField.setBoolean(builder, false);
            handles.builderRankField.setInt(builder, 0);
            handles.builderPosField.setInt(builder, 0);
            handles.builderDataField.set(builder, NativeMentionTag.stripCase(sentinel, 0, 0));
            handles.builderRenderStyleField.setInt(builder, 1);
            Object probe = handles.builderBuildMethod.invoke(builder);
            resolved = RamblerSwiftKeyStripRecase.findTextField(
                    handles.candidateClass, probe, sentinel);
        } catch (Throwable ignored) {
            resolved = null;
        }
        cachedCandidateTextField = resolved;
        candidateTextFieldProbed = true;
        return resolved;
    }

    private static void handleNativeDelete(InputMethodService service, NativeMentionTag tag) {
        if (tag.isShortcut || tag.stripCase || tag.isDynamicMacro) {
            return;
        }
        if (RamblerAtMentionStore.forgetToken(service, tag.token)) {
            try {
                Toast.makeText(service, "Removed " + tag.token, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
                // Best-effort toast.
            }
        }
        synchronized (LOCK) {
            lastNativeRenderKey = null;
        }
        boolean stillHas = hasActiveSuggestionsNow(service);
        synchronized (LOCK) {
            nativeSuggestionsActive = stillHas;
        }
        triggerNativeStripUpdate(service, stillHas);
    }

    /**
     * Pure helper (unit-tested): computes a stable session dedupe key for a completed token found
     * inside the {@value #TEXT_LOOKBACK}-char lookback window.
     */
    static String computeLearnedDedupKey(
            String token, int relativePos, int beforeLen, int cursorOffset) {
        String lower = token.toLowerCase(Locale.US);
        if (relativePos < 0) {
            return lower + "#fallback";
        }
        if (cursorOffset >= beforeLen) {
            int absPos = (cursorOffset - beforeLen) + relativePos;
            return lower + "#" + absPos;
        }
        if (beforeLen < TEXT_LOOKBACK) {
            return lower + "#" + relativePos;
        }
        return lower + "#window";
    }

    private static void scheduleCoalescedRefresh(InputMethodService service) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() == mainLooper) {
                boolean wasScheduled;
                synchronized (LOCK) {
                    wasScheduled = refreshScheduled;
                    refreshScheduled = false;
                }
                if (wasScheduled) {
                    Handler h = cachedMainHandler;
                    if (h != null) {
                        h.removeCallbacks(COALESCED_REFRESH_RUNNABLE);
                    }
                }
                runCoalescedRefreshOnMain(service);
                return;
            }
            boolean shouldPost;
            synchronized (LOCK) {
                shouldPost = !refreshScheduled;
                refreshScheduled = true;
            }
            if (shouldPost) {
                Handler h = mainHandlerOrNull();
                if (h != null) {
                    h.post(COALESCED_REFRESH_RUNNABLE);
                } else {
                    synchronized (LOCK) {
                        refreshScheduled = false;
                    }
                }
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static void runCoalescedRefreshOnMain(InputMethodService service) {
        synchronized (LOCK) {
            if (refreshInProgress) {
                refreshPendingRerun = true;
                return;
            }
            refreshInProgress = true;
        }
        try {
            InputMethodService current = service;
            while (current != null) {
                refreshNativeStrip(current);
                synchronized (LOCK) {
                    if (!refreshPendingRerun) {
                        break;
                    }
                    refreshPendingRerun = false;
                    current = activeService.get();
                }
            }
        } finally {
            synchronized (LOCK) {
                refreshInProgress = false;
                refreshPendingRerun = false;
            }
        }
    }

    private static void cancelScheduledRefresh() {
        Handler h = cachedMainHandler;
        if (h != null) {
            try {
                h.removeCallbacks(COALESCED_REFRESH_RUNNABLE);
            } catch (Throwable ignored) {
                // Best-effort cancel.
            }
        }
    }

    /**
     * Zero-allocation pre-filter for passive learning: every learnable token ({@code @handle},
     * {@code @domain}, {@code #hashtag}, {@code /command}, full email, or digit-starting ID)
     * contains {@code '@'}, {@code '#'}, {@code '/'}, or an ASCII digit.
     */
    static boolean containsLearnableTriggerChar(CharSequence text) {
        if (text == null) {
            return false;
        }
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char ch = text.charAt(i);
            if (ch == '@' || ch == '#' || ch == '/' || (ch >= '0' && ch <= '9')) {
                return true;
            }
        }
        return false;
    }

    /**
     * Zero-allocation pre-filter for Strip 2.0 active prefix extraction. Guaranteed never to return
     * {@code false} when {@link RamblerAtMentionStore#extractActivePrefix(CharSequence, boolean)}
     * would return a non-null prefix (or a {@code DIGIT_PREFIX} in phone fields).
     */
    static boolean hasPotentialStripTrigger(
            CharSequence beforeCursor, boolean emailField, boolean phoneField) {
        if (beforeCursor == null) {
            return false;
        }
        int end = beforeCursor.length();
        if (end == 0 || Character.isWhitespace(beforeCursor.charAt(end - 1))) {
            return false;
        }
        int minStart = Math.max(0, end - RamblerAtMentionStore.MAX_TOKEN_LENGTH);
        int nonWsLen = 0;
        for (int i = end - 1; i >= minStart; i--) {
            char ch = beforeCursor.charAt(i);
            if (Character.isWhitespace(ch)) {
                break;
            }
            nonWsLen++;
            if (ch >= '0' && ch <= '9') {
                return true;
            }
            if (!phoneField
                    && (ch == '@' || ch == '#' || ch == '/'
                            || ch == '.' || ch == '_' || ch == '+')) {
                return true;
            }
        }
        return emailField && !phoneField && nonWsLen >= 2;
    }

    private static boolean canHaveStripCandidates(
            Context context,
            CharSequence beforeCursor,
            boolean emailField,
            boolean phoneField,
            boolean atMentionsEnabled,
            boolean shortcutsActive) {
        if (beforeCursor == null || beforeCursor.length() == 0) {
            return false;
        }
        if (atMentionsEnabled && hasPotentialStripTrigger(beforeCursor, emailField, phoneField)) {
            return true;
        }
        if (shortcutsActive) {
            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts =
                    RamblerSwiftKeyShortcutsStore.readShortcuts(context);
            if (!shortcuts.isEmpty()
                    && RamblerSwiftKeyShortcutsStore.matchBeforeCursor(
                            shortcuts, beforeCursor, 1) != null) {
                return true;
            }
        }
        return false;
    }

    private static void refreshNativeStrip(InputMethodService service) {
        try {
            boolean noLearn;
            boolean phoneField;
            boolean emailField;
            boolean wasShowing;
            boolean hadPending;
            int hadPendingLen;
            synchronized (LOCK) {
                if (noSuggestSession || activeService.get() != service) {
                    return;
                }
                noLearn = noLearnSession;
                phoneField = phoneFieldSession;
                emailField = emailFieldSession;
                wasShowing = nativeSuggestionsActive;
                hadPending = pendingToken != null;
                hadPendingLen = pendingBeforeLen;
            }
            boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            boolean shiftCaseActive = !phoneField
                    && RamblerSwiftKeyStripCase.currentShiftCaseMode()
                            != RamblerSwiftKeyStripCase.CASE_NONE;
            if (!atMentionsEnabled && !shortcutsActive && !shiftCaseActive) {
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return;
            }
            CharSequence beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            int cursorOffset = latestSelectionStart;
            String beforeStr = beforeCursor == null ? "" : beforeCursor.toString();

            // Field cleared (e.g. Send/Enter right after "@username" or "42alex@example.com"):
            // flush pending token ONLY when learning is allowed, text after cursor is also empty
            // (not merely moving the cursor to index 0), and no prior selection aborted it.
            if (beforeStr.isEmpty()) {
                boolean fieldTrulyEmpty = false;
                if (!noLearn && hadPending && hadPendingLen > 1) {
                    CharSequence afterCheck = ic.getTextAfterCursor(1, 0);
                    fieldTrulyEmpty = (afterCheck == null || afterCheck.length() == 0);
                }
                boolean shouldFlush;
                boolean showingNow;
                synchronized (LOCK) {
                    shouldFlush = !noLearn && fieldTrulyEmpty
                            && pendingToken != null && pendingBeforeLen > 1;
                    showingNow = nativeSuggestionsActive;
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                    sessionLearnedKeys.clear();
                    if (!shouldFlush) {
                        clearPendingLocked();
                    }
                }
                if (shouldFlush) {
                    flushPendingToken(service);
                }
                if (showingNow) {
                    triggerNativeStripUpdate(service, false);
                }
                return;
            }

            // 1. Learn newly completed @handles, #hashtags, /commands, @domains, emails, and IDs
            //    (strictly skipped in no-learn sessions and on plain text without trigger chars).
            if (!noLearn && atMentionsEnabled) {
                if (containsLearnableTriggerChar(beforeStr)) {
                    learnTokensFromBeforeCursor(service, beforeStr, cursorOffset);
                } else if (hadPending) {
                    synchronized (LOCK) {
                        clearPendingLocked();
                    }
                }
            }

            // 2. Plain-typing fast-path: when Shift-recase is inactive and the tail token cannot
            //    match any Strip 2.0 trigger or active SwiftKey shortcut, skip getTextAfterCursor,
            //    skip resolveCandidates, and skip store reads completely.
            if (!shiftCaseActive
                    && !canHaveStripCandidates(
                            service, beforeStr, emailField, phoneField,
                            atMentionsEnabled, shortcutsActive)) {
                if (wasShowing) {
                    boolean dismiss;
                    synchronized (LOCK) {
                        dismiss = nativeSuggestionsActive;
                        nativeSuggestionsActive = false;
                        lastNativeRenderKey = null;
                    }
                    if (dismiss) {
                        triggerNativeStripUpdate(service, false);
                    }
                }
                return;
            }

            // 3. Resolve SwiftKey strip-casing, shortcuts, and Strip 2.0 candidates.
            //    Only read textAfterCursor via Binder IPC when Shift-recase is actually active.
            CharSequence afterCursor = shiftCaseActive
                    ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0)
                    : "";
            ResolvedCandidates resolved = resolveCandidates(
                    service, beforeStr, afterCursor, MAX_CANDIDATES,
                    emailField, phoneField, atMentionsEnabled, shortcutsActive);
            if (resolved == null || resolved.specs.isEmpty()) {
                boolean showingNow;
                synchronized (LOCK) {
                    showingNow = nativeSuggestionsActive;
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                }
                if (showingNow) {
                    triggerNativeStripUpdate(service, false);
                }
                return;
            }

            boolean alreadyRendered;
            synchronized (LOCK) {
                alreadyRendered = nativeSuggestionsActive
                        && resolved.renderKey.equals(lastNativeRenderKey);
            }
            if (!alreadyRendered) {
                triggerNativeStripUpdate(service, true);
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    static void learnTokensFromBeforeCursor(
            Context context, String beforeStr, int cursorOffset) {
        if (context == null || beforeStr == null || beforeStr.isEmpty()) {
            return;
        }
        boolean hashtagsOn = RamblerAtMentionStore.isHashtagsEnabled(context);
        List<String> completed = RamblerAtMentionStore.extractCompletedTokens(beforeStr);
        if (!completed.isEmpty()) {
            int searchFrom = 0;
            int prevPos = 0;
            String prevToken = null;
            for (String token : completed) {
                boolean fromEmail = prevToken != null
                        && token.startsWith("@")
                        && RamblerAtMentionStore.isValidFullEmail(prevToken)
                        && prevToken.toLowerCase(Locale.US)
                                .endsWith(token.toLowerCase(Locale.US));
                int from = fromEmail ? prevPos : searchFrom;
                int pos = beforeStr.indexOf(token, from);
                if (pos >= 0) {
                    prevPos = pos;
                    searchFrom = Math.max(searchFrom, pos + token.length());
                }
                prevToken = token;
                if (token.startsWith("#") && !hashtagsOn) {
                    continue;
                }
                String learnedKey = computeLearnedDedupKey(
                        token, pos, beforeStr.length(), cursorOffset);
                boolean isNew;
                synchronized (LOCK) {
                    isNew = addSessionLearnedKeyLocked(learnedKey);
                }
                if (isNew) {
                    if (token.startsWith("@")) {
                        RamblerAtMentionStore.recordToken(
                                context,
                                token,
                                fromEmail
                                        ? RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN
                                        : RamblerAtMentionStore.EntryKind.AT_MENTION);
                    } else {
                        RamblerAtMentionStore.recordToken(context, token);
                    }
                }
            }
        }
        String pending = RamblerAtMentionStore.extractPendingToken(beforeStr);
        if (pending != null && pending.startsWith("#") && !hashtagsOn) {
            pending = null;
        }
        if (pending != null) {
            int pendingPos = beforeStr.lastIndexOf(pending);
            String pendingKey = computeLearnedDedupKey(
                    pending, pendingPos, beforeStr.length(), cursorOffset);
            synchronized (LOCK) {
                if (sessionLearnedKeys.contains(pendingKey)) {
                    pending = null;
                }
            }
        }
        synchronized (LOCK) {
            if (pending != null) {
                pendingToken = pending;
                pendingBeforeLen = beforeStr.length();
            } else {
                clearPendingLocked();
            }
        }
    }

    private static boolean hasActiveSuggestionsNow(InputMethodService service) {
        if (service == null) {
            return false;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) {
            return false;
        }
        boolean emailField;
        boolean phoneField;
        synchronized (LOCK) {
            if (noSuggestSession) {
                return false;
            }
            emailField = emailFieldSession;
            phoneField = phoneFieldSession;
        }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
        boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
        boolean shiftCaseActive = !phoneField
                && RamblerSwiftKeyStripCase.currentShiftCaseMode()
                        != RamblerSwiftKeyStripCase.CASE_NONE;
        if (!shiftCaseActive
                && !canHaveStripCandidates(
                        service, before, emailField, phoneField,
                        atMentionsEnabled, shortcutsActive)) {
            return false;
        }
        CharSequence after = shiftCaseActive
                ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0)
                : "";
        ResolvedCandidates resolved = resolveCandidates(
                service, before, after, 1,
                emailField, phoneField, atMentionsEnabled, shortcutsActive);
        return resolved != null && !resolved.specs.isEmpty();
    }

    static boolean isStripFeatureActive(Context context) {
        return RamblerAtMentionStore.isEnabled(context)
                || RamblerSwiftKeyShortcutsStore.isActive(context)
                || RamblerSwiftKeyStripCase.currentShiftCaseMode()
                        != RamblerSwiftKeyStripCase.CASE_NONE;
    }

    static boolean shouldDisableLearning(EditorInfo info) {
        if (info == null || RamblerTextPipeline.isManualIncognitoActive()) {
            return true;
        }
        return RamblerTextPipeline.isSensitiveOrIncognitoField(info)
                || isNumericOnlyField(info);
    }

    static boolean shouldDisableSuggestions(EditorInfo info) {
        if (info == null || RamblerTextPipeline.isManualIncognitoActive()) {
            return true;
        }
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
            return true;
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        return cls == InputType.TYPE_CLASS_NUMBER;
    }

    static boolean isPhoneInputField(EditorInfo info) {
        if (info == null || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
            return false;
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        return cls == InputType.TYPE_CLASS_PHONE;
    }

    static boolean isNoLearnSessionForTesting() {
        synchronized (LOCK) {
            return noLearnSession;
        }
    }

    static boolean isNoSuggestSessionForTesting() {
        synchronized (LOCK) {
            return noSuggestSession;
        }
    }

    static String pendingTokenForTesting() {
        synchronized (LOCK) {
            return pendingToken;
        }
    }

    static void trackPendingTokenForTesting(String token, int beforeLen) {
        synchronized (LOCK) {
            pendingToken = token;
            pendingBeforeLen = beforeLen;
        }
    }

    /**
     * Pure helper (unit-tested): mirrors the pending-token abort transition on non-collapsed
     * selection (Select-All + Delete).
     */
    static void onSelectionStateForPending(boolean collapsed) {
        if (!collapsed) {
            synchronized (LOCK) {
                clearPendingLocked();
            }
        }
    }

    /**
     * Pure helper (unit-tested): determines whether an empty {@code beforeCursor} should flush
     * the buffered {@code pendingToken} (true for Send/Enter; false for Select-All+Delete,
     * cursor-to-start with text after cursor, or no-learn sessions).
     */
    static boolean shouldFlushPendingOnEmptyBefore(CharSequence afterCursor, boolean noLearn) {
        boolean fieldTrulyEmpty = (afterCursor == null || afterCursor.length() == 0);
        synchronized (LOCK) {
            return !noLearn && fieldTrulyEmpty && pendingToken != null && pendingBeforeLen > 1;
        }
    }

    static void resetSessionForTesting() {
        synchronized (LOCK) {
            activeService.clear();
            activeInputBundle.clear();
            noLearnSession = true;
            noSuggestSession = true;
            phoneFieldSession = false;
            emailFieldSession = false;
            nativeSuggestionsActive = false;
            lastNativeRenderKey = null;
            sessionLearnedKeys.clear();
            clearPendingLocked();
            latestSelectionStart = -1;
            refreshScheduled = false;
            refreshInProgress = false;
            refreshPendingRerun = false;
            stripCaseContext = null;
            stripCaseStale = false;
        }
        cancelScheduledRefresh();
        cachedMainHandler = null;
        cachedTextCandidatesUpdatedMethod = null;
        cachedTextCandidatesUpdatedOwner = null;
        cachedImeActiveBundleMethod = null;
        cachedImeActiveBundleOwner = null;
        testRestoreTextField = null;
        testRestoreDataField = null;
    }

    private static boolean isNumericOnlyField(EditorInfo info) {
        if (info == null) {
            return false;
        }
        int cls = info.inputType & android.text.InputType.TYPE_MASK_CLASS;
        return cls == android.text.InputType.TYPE_CLASS_NUMBER
                || cls == android.text.InputType.TYPE_CLASS_PHONE;
    }

    private static boolean isEmailInputField(EditorInfo info) {
        if (info == null) {
            return false;
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        int var = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT
                && (var == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                        || var == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)) {
            return true;
        }
        if (info.hintText != null) {
            String hint = info.hintText.toString().toLowerCase(Locale.US);
            return hint.contains("email") || hint.contains("e-mail");
        }
        return false;
    }

    /** Called by SwiftKey Mode when the mirrored Shift state changes; forces a strip refresh. */
    public static void refreshForStripCaseChange(InputMethodService service) {
        if (service == null || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
            return;
        }
        postToMain(() -> {
            boolean blocked;
            synchronized (LOCK) {
                blocked = noSuggestSession || phoneFieldSession;
                if (!blocked) {
                    lastNativeRenderKey = null;
                }
            }
            if (blocked) {
                return;
            }
            recaseNativeStripOnShiftTap(service);
            triggerNativeStripUpdate(service, true);
        });
    }

    /**
     * Pure helper (unit-tested): applies personalized-strip prefix replacement for a tapped
     * suggestion (such as {@code @mention}, {@code #hashtag}, or {@code /command}) to
     * {@code beforeCursor}.
     */
    static String applyPrefixReplacement(
            CharSequence beforeCursor,
            String replacementToken,
            boolean emailField,
            boolean noTrailingSpace) {
        if (beforeCursor == null || replacementToken == null) {
            return beforeCursor == null ? "" : beforeCursor.toString();
        }
        RamblerAtMentionStore.ActivePrefix current =
                RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (current == null || current.deleteCount <= 0 || current.deleteCount > beforeCursor.length()) {
            return beforeCursor.toString();
        }
        String keep = beforeCursor.subSequence(0, beforeCursor.length() - current.deleteCount).toString();
        String commit = noTrailingSpace ? replacementToken : (replacementToken + " ");
        return keep + commit;
    }

    /**
     * Unit-testable entry point enforcing sensitive-field fail-closed gating before candidate
     * resolution.
     */
    static ResolvedCandidates resolveCandidatesForInput(
            Context context,
            CharSequence beforeCursor,
            CharSequence afterCursor,
            int limit,
            boolean emailField,
            boolean sensitive) {
        if (sensitive) {
            return null;
        }
        return resolveCandidates(context, beforeCursor, afterCursor, limit, emailField, false);
    }

    private static ResolvedCandidates resolveCandidates(
            Context context,
            CharSequence beforeCursor,
            CharSequence afterCursor,
            int limit,
            boolean emailField,
            boolean phoneField) {
        if (context == null || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) {
            return null;
        }
        boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(context);
        boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(context);
        return resolveCandidates(
                context, beforeCursor, afterCursor, limit, emailField, phoneField,
                atMentionsEnabled, shortcutsActive);
    }

    private static ResolvedCandidates resolveCandidates(
            Context context,
            CharSequence beforeCursor,
            CharSequence afterCursor,
            int limit,
            boolean emailField,
            boolean phoneField,
            boolean atMentionsEnabled,
            boolean shortcutsActive) {
        if (context == null || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) {
            return null;
        }
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts =
                (!phoneField && shortcutsActive)
                        ? RamblerSwiftKeyShortcutsStore.readShortcuts(context)
                        : Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList();
        List<RamblerAtMentionStore.Entry> learnedEntries = atMentionsEnabled
                ? RamblerAtMentionStore.readEntries(context)
                : Collections.<RamblerAtMentionStore.Entry>emptyList();
        boolean hashtagsEnabled = atMentionsEnabled
                && RamblerAtMentionStore.isHashtagsEnabled(context);
        boolean macrosEnabled = atMentionsEnabled
                && RamblerAtMentionStore.isMacrosEnabled(context);
        return resolveCandidatesPure(
                learnedEntries,
                shortcuts,
                beforeCursor,
                afterCursor,
                limit,
                emailField,
                phoneField,
                atMentionsEnabled,
                hashtagsEnabled,
                macrosEnabled,
                false,
                RamblerStripMacroResolver.activeClock());
    }

    /**
     * Pure, unit-testable candidate resolution pipeline for Strip 2.0 (Shift strip-case, SwiftKey
     * shortcuts, personalized entries, {@code #hashtags}, {@code /snippets}, dynamic
     * {@code /macros}, and phone-field-only manual phone numbers).
     */
    static ResolvedCandidates resolveCandidatesPure(
            List<RamblerAtMentionStore.Entry> learnedEntries,
            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts,
            CharSequence beforeCursor,
            CharSequence afterCursor,
            int limit,
            boolean emailField,
            boolean phoneField,
            boolean atMentionsEnabled,
            boolean hashtagsEnabled,
            boolean macrosEnabled,
            boolean noSuggest,
            RamblerStripMacroResolver.Clock clock) {
        if (noSuggest || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) {
            return null;
        }
        RamblerStripMacroResolver.Clock effectiveClock =
                clock != null ? clock : RamblerStripMacroResolver.activeClock();

        // 0. SwiftKey-style strip re-casing wins while Shift is active (never in phone fields).
        if (!phoneField) {
            List<String> caseCandidates =
                    RamblerSwiftKeyStripCase.buildCaseCandidates(beforeCursor, afterCursor, limit);
            if (caseCandidates != null && !caseCandidates.isEmpty()) {
                List<CandidateSpec> caseSpecs = new ArrayList<CandidateSpec>(caseCandidates.size());
                StringBuilder caseKey = new StringBuilder("case|")
                        .append(RamblerSwiftKeyStripCase.currentShiftCaseMode());
                int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(beforeCursor, afterCursor);
                int leftLen = lengths == null ? 0 : lengths[0];
                int rightLen = lengths == null ? 0 : lengths[1];
                for (String text : caseCandidates) {
                    caseSpecs.add(new CandidateSpec(
                            text,
                            NativeMentionTag.stripCase(text, leftLen, rightLen),
                            false));
                    caseKey.append('|').append(text);
                }
                return new ResolvedCandidates(caseKey.toString(), 0, caseSpecs);
            }

            // 1. SwiftKey Mode custom text-expansion shortcuts take top priority on trigger match.
            if (shortcuts != null && !shortcuts.isEmpty()) {
                RamblerSwiftKeyShortcutsStore.ActiveMatch shortcutMatch =
                        RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, beforeCursor, limit);
                if (shortcutMatch != null && !shortcutMatch.matches.isEmpty()) {
                    List<CandidateSpec> specs =
                            new ArrayList<CandidateSpec>(shortcutMatch.matches.size());
                    StringBuilder key = new StringBuilder("sk|").append(shortcutMatch.triggerPrefix);
                    for (RamblerSwiftKeyShortcutsStore.Shortcut sc : shortcutMatch.matches) {
                        boolean noSpace = RamblerAtMentionStore.isValidFullEmail(sc.expansion)
                                || sc.expansion.contains("\n");
                        specs.add(new CandidateSpec(
                                sc.expansion,
                                NativeMentionTag.shortcut(
                                        sc.expansion, sc.trigger, noSpace, sc.pinned),
                                false));
                        key.append('|').append(sc.trigger);
                    }
                    return new ResolvedCandidates(key.toString(), shortcutMatch.deleteCount, specs);
                }
            }
        }

        // 2. Personalized Strip 2.0 suggestions.
        if (!atMentionsEnabled) {
            return null;
        }
        if (phoneField) {
            RamblerAtMentionStore.ActivePrefix active =
                    RamblerAtMentionStore.extractActivePrefix(beforeCursor, false);
            if (active == null || active.kind != RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX) {
                return null;
            }
            List<RamblerAtMentionStore.Entry> manualPhones =
                    new ArrayList<RamblerAtMentionStore.Entry>();
            Map<String, RamblerAtMentionStore.Entry> byLower =
                    new HashMap<String, RamblerAtMentionStore.Entry>();
            if (learnedEntries != null) {
                for (RamblerAtMentionStore.Entry entry : learnedEntries) {
                    if (entry != null && entry.token != null
                            && RamblerAtMentionStore.isValidManualNumericToken(entry.token)) {
                        manualPhones.add(entry);
                        byLower.put(entry.token.toLowerCase(Locale.US), entry);
                    }
                }
            }
            List<String> suggestions = RamblerAtMentionStore.suggest(manualPhones, active, limit);
            if (suggestions.isEmpty()) {
                return null;
            }
            List<CandidateSpec> specs = new ArrayList<CandidateSpec>(suggestions.size());
            StringBuilder key = new StringBuilder("PHONE|").append(active.prefix);
            for (String token : suggestions) {
                RamblerAtMentionStore.Entry entry = byLower.get(token.toLowerCase(Locale.US));
                specs.add(new CandidateSpec(
                        token,
                        NativeMentionTag.entry(token, false, true, entry != null && entry.pinned),
                        true));
                key.append('|').append(token);
            }
            return new ResolvedCandidates(key.toString(), active.deleteCount, specs);
        }

        RamblerAtMentionStore.ActivePrefix active =
                RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (active == null) {
            return null;
        }
        if (active.kind == RamblerAtMentionStore.PrefixKind.HASHTAG && !hashtagsEnabled) {
            return null;
        }

        Map<String, RamblerAtMentionStore.Entry> entryByLower =
                new HashMap<String, RamblerAtMentionStore.Entry>();
        if (learnedEntries != null) {
            for (RamblerAtMentionStore.Entry entry : learnedEntries) {
                if (entry != null && entry.token != null) {
                    entryByLower.put(entry.token.toLowerCase(Locale.US), entry);
                }
            }
        }

        List<RamblerAtMentionStore.Entry> candidateEntries = learnedEntries;
        if (active.kind == RamblerAtMentionStore.PrefixKind.SLASH_COMMAND
                && macrosEnabled
                && learnedEntries != null
                && !learnedEntries.isEmpty()) {
            List<RamblerAtMentionStore.Entry> filtered =
                    new ArrayList<RamblerAtMentionStore.Entry>(learnedEntries.size());
            for (RamblerAtMentionStore.Entry entry : learnedEntries) {
                if (entry == null || entry.token == null) {
                    continue;
                }
                if (!entry.isSlashSnippet()
                        && RamblerStripMacroResolver.isBuiltInMacro(entry.token)) {
                    continue;
                }
                filtered.add(entry);
            }
            candidateEntries = filtered;
        }

        List<String> suggestions = RamblerAtMentionStore.suggest(candidateEntries, active, limit);
        List<CandidateSpec> specs = new ArrayList<CandidateSpec>(Math.min(limit, 12));
        Set<String> seenLower = new LinkedHashSet<String>();
        for (String token : suggestions) {
            if (specs.size() >= limit) {
                break;
            }
            String lower = token.toLowerCase(Locale.US);
            RamblerAtMentionStore.Entry entry = entryByLower.get(lower);
            if (active.kind == RamblerAtMentionStore.PrefixKind.SLASH_COMMAND
                    && macrosEnabled
                    && (entry == null || !entry.isSlashSnippet())
                    && RamblerStripMacroResolver.isBuiltInMacro(token)) {
                continue;
            }
            if (!seenLower.add(lower)) {
                continue;
            }
            boolean isPinned = entry != null && entry.pinned;
            if (entry != null && entry.isSlashSnippet()) {
                String liveExpanded = RamblerStripMacroResolver.expandPlaceholders(
                        entry.expansion, effectiveClock);
                String chipLabel = RamblerStripMacroResolver.formatSnippetChip(token, liveExpanded);
                boolean noSpace = RamblerAtMentionStore.isValidFullEmail(liveExpanded)
                        || liveExpanded.contains("\n");
                specs.add(new CandidateSpec(
                        chipLabel,
                        NativeMentionTag.slashSnippet(
                                token, liveExpanded, entry.expansion, isPinned, noSpace),
                        true));
            } else {
                boolean noSpace = active.emailDomainContext
                        || RamblerAtMentionStore.isValidFullEmail(token);
                specs.add(new CandidateSpec(
                        token,
                        NativeMentionTag.entry(token, active.emailDomainContext, noSpace, isPinned),
                        true));
            }
        }

        // Merge dynamic slash macros ONLY here (never in RamblerAtMentionStore.suggest).
        if (active.kind == RamblerAtMentionStore.PrefixKind.SLASH_COMMAND
                && macrosEnabled
                && specs.size() < limit) {
            List<RamblerStripMacroResolver.MacroCandidate> macros =
                    RamblerStripMacroResolver.matchMacros(active.prefix, limit, effectiveClock);
            for (RamblerStripMacroResolver.MacroCandidate mc : macros) {
                if (specs.size() >= limit) {
                    break;
                }
                if (seenLower.add(mc.trigger.toLowerCase(Locale.US))) {
                    specs.add(new CandidateSpec(
                            mc.displayLabel,
                            NativeMentionTag.dynamicMacro(mc.trigger, mc.value),
                            false));
                }
            }
        }

        if (specs.isEmpty()) {
            return null;
        }
        StringBuilder key = new StringBuilder(active.kind.name())
                .append('|')
                .append(active.prefix);
        for (CandidateSpec spec : specs) {
            key.append('|').append(spec.text);
        }
        return new ResolvedCandidates(key.toString(), active.deleteCount, specs);
    }

    private static void triggerNativeStripUpdate(InputMethodService service, boolean hasCandidates) {
        try {
            Object bundle = resolveActiveBundle(service);
            if (bundle == null) {
                return;
            }
            Class<?> bundleClass = bundle.getClass();
            Method updateMethod = cachedTextCandidatesUpdatedOwner == bundleClass
                    ? cachedTextCandidatesUpdatedMethod
                    : null;
            if (updateMethod == null) {
                updateMethod = bundleClass.getMethod(
                        RamblerDynamicConfig.AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD,
                        boolean.class);
                cachedTextCandidatesUpdatedMethod = updateMethod;
                cachedTextCandidatesUpdatedOwner = bundleClass;
            }
            updateMethod.invoke(bundle, Boolean.valueOf(hasCandidates));
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static Object resolveActiveBundle(InputMethodService service) {
        Object cached;
        synchronized (LOCK) {
            cached = activeInputBundle.get();
        }
        if (cached != null) {
            return cached;
        }
        if (service == null) {
            return null;
        }
        try {
            Class<?> serviceClass = service.getClass();
            Method getter = cachedImeActiveBundleOwner == serviceClass
                    ? cachedImeActiveBundleMethod
                    : null;
            if (getter == null) {
                getter = serviceClass.getMethod(
                        RamblerDynamicConfig.AT_MENTION_IME_ACTIVE_BUNDLE_METHOD);
                cachedImeActiveBundleMethod = getter;
                cachedImeActiveBundleOwner = serviceClass;
            }
            Object resolved = getter.invoke(service);
            if (resolved != null) {
                synchronized (LOCK) {
                    activeInputBundle = new WeakReference<>(resolved);
                }
            }
            return resolved;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object resolveBundleFromDelegate(Object delegate) {
        try {
            Field f = cachedDelegateBundleField;
            if (f == null) {
                for (Class<?> c = delegate.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field candidate : c.getDeclaredFields()) {
                        if (candidate.getName().equals("a") && !candidate.getType().isPrimitive()) {
                            candidate.setAccessible(true);
                            f = candidate;
                            cachedDelegateBundleField = candidate;
                            break;
                        }
                    }
                    if (f != null) {
                        break;
                    }
                }
            }
            return f != null ? f.get(delegate) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object buildNativeCandidate(
            NativeBridgeHandles handles, CandidateSpec spec, int index) {
        try {
            Object builder = handles.builderCtor.newInstance();
            handles.builderTextField.set(builder, spec.text);
            handles.builderDescField.set(builder, spec.text);
            handles.builderDeletableField.setBoolean(builder, spec.deletable);
            handles.builderRankField.setInt(builder, index);
            handles.builderPosField.setInt(builder, index);
            handles.builderDataField.set(builder, spec.tag);
            handles.builderRenderStyleField.setInt(builder, 1); // DEFAULT native suggestion style
            return handles.builderBuildMethod.invoke(builder);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static NativeMentionTag extractMentionTag(Object payload, ClassLoader loader) {
        if (payload == null) {
            return null;
        }
        try {
            NativeBridgeHandles handles = resolveHandles(
                    loader != null ? loader : payload.getClass().getClassLoader());
            if (handles == null) {
                return null;
            }
            Object candidateObj = null;
            if (handles.candidateClass.isInstance(payload)) {
                candidateObj = payload;
            } else {
                Field f = cachedWrapperCandidateField;
                if (f == null || !f.getDeclaringClass().isInstance(payload)) {
                    f = null;
                    for (Class<?> c = payload.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                        for (Field field : c.getDeclaredFields()) {
                            if (handles.candidateClass.isAssignableFrom(field.getType())) {
                                field.setAccessible(true);
                                f = field;
                                cachedWrapperCandidateField = field;
                                break;
                            }
                        }
                        if (f != null) {
                            break;
                        }
                    }
                }
                if (f != null) {
                    candidateObj = f.get(payload);
                }
            }
            if (candidateObj == null) {
                return null;
            }
            Object tag = handles.candidateDataField.get(candidateObj);
            return tag instanceof NativeMentionTag mentionTag ? mentionTag : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readEventKeyDataArray(Object event) throws Exception {
        Field f = cachedEventKeyDataField;
        if (f == null) {
            f = event.getClass().getField("b");
            cachedEventKeyDataField = f;
        }
        return f.get(event);
    }

    private static int readKeyDataCode(Object keyData) throws Exception {
        Field f = cachedKeyDataCodeField;
        if (f == null) {
            f = keyData.getClass().getField("c");
            cachedKeyDataCodeField = f;
        }
        return f.getInt(keyData);
    }

    private static Object readKeyDataPayload(Object keyData) throws Exception {
        Field f = cachedKeyDataPayloadField;
        if (f == null) {
            f = keyData.getClass().getField("e");
            cachedKeyDataPayloadField = f;
        }
        return f.get(keyData);
    }

    private static void clearPendingLocked() {
        pendingToken = null;
        pendingBeforeLen = -1;
    }

    private static void flushPendingToken(Context context) {
        String toLearn;
        synchronized (LOCK) {
            if (noLearnSession || RamblerTextPipeline.isManualIncognitoActive()) {
                clearPendingLocked();
                return;
            }
            toLearn = pendingToken;
            clearPendingLocked();
        }
        if (context != null && toLearn != null && RamblerAtMentionStore.isEnabled(context)) {
            if (toLearn.startsWith("#") && !RamblerAtMentionStore.isHashtagsEnabled(context)) {
                return;
            }
            RamblerAtMentionStore.recordPendingToken(context, toLearn);
        }
    }

    private static Handler mainHandlerOrNull() {
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper == null) {
            return null;
        }
        Handler h = cachedMainHandler;
        if (h != null && h.getLooper() == mainLooper) {
            return h;
        }
        Handler created = new Handler(mainLooper);
        cachedMainHandler = created;
        return created;
    }

    private static void postToMain(Runnable action) {
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() == mainLooper) {
                action.run();
            } else {
                Handler h = mainHandlerOrNull();
                if (h != null) {
                    h.post(action);
                }
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    private static NativeBridgeHandles resolveHandles(ClassLoader loader) {
        NativeBridgeHandles existing = cachedHandles;
        if (existing != null) {
            return existing;
        }
        if (loader == null) {
            return null;
        }
        String candidateName = RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS;
        String builderName = RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS;
        if (loader == cachedFailedHandlesLoader
                && candidateName != null && candidateName.equals(cachedFailedCandidateClass)
                && builderName != null && builderName.equals(cachedFailedBuilderClass)) {
            return null;
        }
        try {
            Class<?> candidateClass = Class.forName(candidateName, false, loader);
            Class<?> builderClass = Class.forName(builderName, false, loader);
            Object bundle = null;
            synchronized (LOCK) {
                bundle = activeInputBundle.get();
            }
            Field bundleWrapperField = null;
            Field wrapperControllerField = null;
            Method wrapperActiveMethod = null;
            Method controllerAppendMethod = null;
            if (bundle != null) {
                bundleWrapperField = bundle.getClass().getField(
                        RamblerDynamicConfig.AT_MENTION_BUNDLE_WRAPPER_FIELD);
                Class<?> wrapperClass = bundleWrapperField.getType();
                wrapperControllerField = wrapperClass.getField(
                        RamblerDynamicConfig.AT_MENTION_WRAPPER_CONTROLLER_FIELD);
                try {
                    wrapperActiveMethod = wrapperClass.getMethod(
                            RamblerDynamicConfig.AT_MENTION_WRAPPER_ACTIVE_METHOD);
                } catch (Throwable ignored) {
                    wrapperActiveMethod = null;
                }
                Class<?> controllerClass = wrapperControllerField.getType();
                controllerAppendMethod = controllerClass.getMethod(
                        RamblerDynamicConfig.AT_MENTION_CONTROLLER_APPEND_METHOD,
                        List.class,
                        candidateClass,
                        boolean.class);
            }
            NativeBridgeHandles built = new NativeBridgeHandles(
                    candidateClass,
                    candidateClass.getField("m"),
                    builderClass.getConstructor(),
                    builderClass.getField("a"),
                    builderClass.getField("c"),
                    builderClass.getField("f"),
                    builderClass.getField("k"),
                    builderClass.getField("l"),
                    builderClass.getField("m"),
                    builderClass.getField("w"),
                    builderClass.getMethod("a"),
                    bundleWrapperField,
                    wrapperControllerField,
                    wrapperActiveMethod,
                    controllerAppendMethod);
            if (bundleWrapperField != null) {
                cachedHandles = built;
            }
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
        final Field candidateDataField;
        final Constructor<?> builderCtor;
        final Field builderTextField;
        final Field builderDescField;
        final Field builderDeletableField;
        final Field builderRankField;
        final Field builderPosField;
        final Field builderDataField;
        final Field builderRenderStyleField;
        final Method builderBuildMethod;
        final Field bundleWrapperField;
        final Field wrapperControllerField;
        final Method wrapperActiveMethod;
        final Method controllerAppendMethod;

        NativeBridgeHandles(
                Class<?> candidateClass,
                Field candidateDataField,
                Constructor<?> builderCtor,
                Field builderTextField,
                Field builderDescField,
                Field builderDeletableField,
                Field builderRankField,
                Field builderPosField,
                Field builderDataField,
                Field builderRenderStyleField,
                Method builderBuildMethod,
                Field bundleWrapperField,
                Field wrapperControllerField,
                Method wrapperActiveMethod,
                Method controllerAppendMethod) {
            this.candidateClass = candidateClass;
            this.candidateDataField = candidateDataField;
            this.builderCtor = builderCtor;
            this.builderTextField = builderTextField;
            this.builderDescField = builderDescField;
            this.builderDeletableField = builderDeletableField;
            this.builderRankField = builderRankField;
            this.builderPosField = builderPosField;
            this.builderDataField = builderDataField;
            this.builderRenderStyleField = builderRenderStyleField;
            this.builderBuildMethod = builderBuildMethod;
            this.bundleWrapperField = bundleWrapperField;
            this.wrapperControllerField = wrapperControllerField;
            this.wrapperActiveMethod = wrapperActiveMethod;
            this.controllerAppendMethod = controllerAppendMethod;
        }
    }
}
