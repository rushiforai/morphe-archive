/*
 * Rambler Bangla - Native Gboard suggestion-strip Strip 2.0 runtime.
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
        final String token, commitText, shortcutTrigger, rawExpansionTemplate;
        final boolean emailDomainContext, isShortcut, noTrailingSpace, stripCase, pinned, isDynamicMacro;
        final int stripCaseLeftLen, stripCaseRightLen;

        NativeMentionTag(String token, boolean emailDomainContext) {
            this(token, emailDomainContext, false, null, emailDomainContext);
        }

        NativeMentionTag(String token, boolean emailDomainContext, boolean isShortcut,
                String shortcutTrigger, boolean noTrailingSpace) {
            this(token, token, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    false, 0, 0, false, false, null);
        }

        NativeMentionTag(String token, String commitText, boolean emailDomainContext,
                boolean isShortcut, String shortcutTrigger, boolean noTrailingSpace,
                boolean stripCase, int stripCaseLeftLen, int stripCaseRightLen,
                boolean pinned, boolean isDynamicMacro, String rawExpansionTemplate) {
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

        static NativeMentionTag stripCase(String text, int leftLen, int rightLen) {
            return new NativeMentionTag(text, text, false, false, null, true, true, leftLen, rightLen, false, false, null);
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

    private static final Object LOCK = new Object();
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<Object> activeInputBundle = new WeakReference<>(null);
    private static boolean noLearnSession = true, noSuggestSession = true, phoneFieldSession, emailFieldSession;
    private static boolean nativeSuggestionsActive, refreshScheduled, refreshInProgress, refreshPendingRerun, stripCaseStale;
    private static String lastNativeRenderKey, pendingToken, stripCaseContext;
    private static final Set<String> sessionLearnedKeys = new LinkedHashSet<>();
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
    private static volatile boolean swiftKeyReflectionProbed, candidateTextFieldProbed;
    private static volatile Field cachedEventKeyDataField, cachedKeyDataCodeField, cachedKeyDataPayloadField;
    private static volatile Field cachedWrapperCandidateField, cachedDelegateBundleField, cachedCandidateTextField;
    private static volatile Field testRestoreTextField, testRestoreDataField;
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
        lastNativeRenderKey = null;
        if (clearLearned) { sessionLearnedKeys.clear(); latestSelectionStart = -1; }
        clearPendingLocked();
        cancelScheduledRefresh();
        refreshScheduled = false;
        refreshPendingRerun = false;
    }

    private static void resetStripCaseOnSessionBoundary() {
        restoreStripCaseCandidates(cachedHandles);
        clearStripCaseState();
        RamblerSwiftKeyStripCase.resetSessionState();
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            Context fieldCtx = receiver instanceof Context ctx ? ctx : null;
            RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(fieldCtx);
            RamblerLearnedFixesTracker.onFieldChanged(fieldCtx, info);
            RamblerVoiceOrbRuntime.onInputViewStarted(receiver, info);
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
            boolean shouldClearStrip = false, shouldStop = false;
            synchronized (LOCK) {
                if (activeService.get() != service) activeService = new WeakReference<>(service);
                if (!collapsed) clearPendingLocked();
                if (noSuggestSession || !collapsed) {
                    shouldClearStrip = clearActiveStripLocked(true);
                    shouldStop = true;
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
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                noSuggest = noSuggestSession;
            }
            if (hasCandidates || noSuggest || service == null || !isStripFeatureActive(service)) return hasCandidates;
            return hasActiveSuggestionsNow(service);
        } catch (Throwable ignored) {
            return hasCandidates;
        }
    }

    public static boolean trySupplyNativeCandidatesFromDelegate(Object keyboardDelegate, int maxCount) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || keyboardDelegate == null) return false;
            Object inputBundle = resolveBundleFromDelegate(keyboardDelegate);
            if (inputBundle == null) return false;
            InputMethodService service;
            boolean noSuggest, phoneField, emailField;
            synchronized (LOCK) {
                if (activeInputBundle.get() != inputBundle) activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                noSuggest = noSuggestSession;
                phoneField = phoneFieldSession;
                emailField = emailFieldSession;
            }
            if (noSuggest || service == null || isLiveEditorSensitiveOrIncognito(service)) return false;

            int caseMode = phoneField ? RamblerSwiftKeyStripCase.CASE_NONE : RamblerSwiftKeyStripCase.currentShiftCaseMode();
            boolean shiftCaseActive = caseMode != RamblerSwiftKeyStripCase.CASE_NONE;
            boolean atMentionsEnabled = RamblerAtMentionStore.isEnabled(service);
            boolean shortcutsActive = !phoneField && RamblerSwiftKeyShortcutsStore.isActive(service);
            boolean hasMutations = RamblerSwiftKeyStripRecase.hasMutations();
            if (!shiftCaseActive && !hasMutations && !atMentionsEnabled && !shortcutsActive) return false;

            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) return false;
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            if (!shiftCaseActive && !hasMutations
                    && !canHaveStripCandidates(service, before, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
                synchronized (LOCK) { clearActiveStripLocked(false); }
                return false;
            }
            CharSequence after = shiftCaseActive ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0) : "";
            int limit = Math.max(3, Math.min(maxCount > 0 ? maxCount : MAX_CANDIDATES, MAX_CANDIDATES));

            NativeBridgeHandles handles = resolveHandles(inputBundle.getClass().getClassLoader());
            if (handles == null) return false;
            Object controller = resolveStripController(handles, inputBundle);
            if (controller == null) return false;

            if (!phoneField) {
                String caseContext = shiftCaseActive ? stripCaseContextKey(before, after) : null;
                if (!shiftCaseActive) {
                    restoreStripCaseCandidates(handles);
                    clearStripCaseState();
                } else if (stripCaseContextIsStale(caseContext)) {
                    restoreStripCaseCandidates(handles);
                } else if (recaseNativeStripCandidates(handles, controller, caseMode, before, after, caseContext)) {
                    synchronized (LOCK) { nativeSuggestionsActive = true; lastNativeRenderKey = "case-native|" + caseMode; }
                    return true;
                }
            }

            ResolvedCandidates resolved = resolveCandidates(
                    service, before, after, limit, emailField, phoneField, atMentionsEnabled, shortcutsActive);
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
                if (tag == null) continue;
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
        try {
            InputConnection ic = service.getCurrentInputConnection();
            if (tag.stripCase) {
                commitStripCase(service, ic, tag);
                RamblerSwiftKeyStripCase.setShiftCaseMode(service, RamblerSwiftKeyStripCase.CASE_NONE);
                if (ic != null) recordSwiftKeySuggestionAccepted(service);
                return;
            }
            boolean emailField, noLearn;
            synchronized (LOCK) { emailField = emailFieldSession; noLearn = noLearnSession; }
            if (isLiveEditorSensitiveOrIncognito(service)) return;

            boolean committed = false;
            CharSequence beforeCursor = null;
            int deleteCount = -1;
            if (ic != null) {
                beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
                CharSequence afterCursor = ic.getTextAfterCursor(2, 0);
                if (tag.isShortcut) {
                    RamblerSwiftKeyShortcutsStore.ActiveMatch m =
                            RamblerSwiftKeyShortcutsStore.matchBeforeCursor(service, beforeCursor, 1);
                    if (m != null) deleteCount = m.deleteCount;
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
                }
            }
            if (committed) {
                recordSwiftKeySuggestionAccepted(service);
                recordAcceptedChipUsage(service, tag, beforeCursor, deleteCount, latestSelectionStart, noLearn);
            }
        } finally {
            synchronized (LOCK) { clearPendingLocked(); clearActiveStripLocked(false); }
            triggerNativeStripUpdate(service, false);
        }
    }

    private static void commitStripCase(InputMethodService service, InputConnection ic, NativeMentionTag tag) {
        if (ic == null) return;
        ic.beginBatchEdit();
        try {
            if (tag.stripCaseRightLen > 0) ic.deleteSurroundingText(0, tag.stripCaseRightLen);
            if (tag.stripCaseLeftLen > 0) ic.deleteSurroundingText(tag.stripCaseLeftLen, 0);
            ic.commitText(tag.token, 1);
            if (isAutoSpaceEnabled(service) && needsTrailingSpace(ic.getTextAfterCursor(2, 0))) ic.commitText(" ", 1);
        } finally {
            ic.endBatchEdit();
        }
    }

    private static void markSessionLearnedIfValid(String token, int relPos, int oldBeforeLen, int cursorOffset) {
        if (relPos < 0 || token == null) return;
        String key = computeLearnedDedupKey(token, relPos, oldBeforeLen, cursorOffset);
        synchronized (LOCK) { addSessionLearnedKeyLocked(key); }
    }

    static void recordAcceptedChipUsage(Context context, NativeMentionTag tag, CharSequence beforeCursor,
            int deleteCount, int cursorOffset, boolean noLearn) {
        if (context == null || tag == null || tag.isShortcut || tag.isDynamicMacro || noLearn) return;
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

    private static boolean stripCaseContextIsStale(String contextKey) {
        synchronized (LOCK) {
            if (stripCaseStale) return true;
            if (stripCaseContext != null && !stripCaseContext.equals(contextKey)
                    && RamblerSwiftKeyStripRecase.hasMutations()) {
                stripCaseStale = true;
                return true;
            }
            return false;
        }
    }

    private static void clearStripCaseState() {
        synchronized (LOCK) { stripCaseContext = null; stripCaseStale = false; }
    }

    private static boolean recaseNativeStripCandidates(NativeBridgeHandles handles, Object controller,
            int mode, CharSequence before, CharSequence after, String contextKey) {
        try {
            int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(before, after);
            if (lengths == null) return false;
            List<Object> candidates = RamblerSwiftKeyStripRecase.findCandidateList(controller, handles.candidateClass);
            if (candidates == null || candidates.isEmpty()) return false;
            Field textField = resolveCandidateTextField(handles);
            if (textField == null) return false;
            if (RamblerSwiftKeyStripRecase.recaseInPlace(candidates, handles.candidateClass,
                    textField, handles.candidateDataField, mode, lengths[0], lengths[1]) <= 0) return false;
            synchronized (LOCK) { stripCaseContext = contextKey; }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void recaseNativeStripOnShiftTap(InputMethodService service) {
        try {
            int mode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (mode == RamblerSwiftKeyStripCase.CASE_NONE || service == null) return;
            boolean blocked;
            synchronized (LOCK) { blocked = noSuggestSession || phoneFieldSession; }
            if (blocked || isLiveEditorSensitiveOrIncognito(service)) return;
            clearStripCaseState();
            Object bundle = resolveActiveBundle(service);
            NativeBridgeHandles handles = bundle == null ? null : resolveHandles(bundle.getClass().getClassLoader());
            Object controller = handles == null ? null : resolveStripController(handles, bundle);
            InputConnection ic = controller == null ? null : service.getCurrentInputConnection();
            if (ic == null) return;
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
            recaseNativeStripCandidates(handles, controller, mode, before, after, stripCaseContextKey(before, after));
        } catch (Throwable ignored) {}
    }

    static void restoreStripCaseCandidatesDirect(InputMethodService service) {
        if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS && !RamblerSwiftKeyStripRecase.hasMutations()) return;
        Runnable restoreAction = () -> {
            NativeBridgeHandles handles = cachedHandles;
            if (handles == null && service != null) {
                Object bundle = resolveActiveBundle(service);
                if (bundle != null) handles = resolveHandles(bundle.getClass().getClassLoader());
            }
            restoreStripCaseCandidates(handles);
            clearStripCaseState();
            synchronized (LOCK) {
                if (lastNativeRenderKey != null && lastNativeRenderKey.startsWith("case-native|")) {
                    clearActiveStripLocked(false);
                }
            }
        };
        if (service != null) postToMain(restoreAction);
        else restoreAction.run();
    }

    private static void restoreStripCaseCandidates(NativeBridgeHandles handles) {
        try {
            if (!RamblerSwiftKeyStripRecase.hasMutations()) return;
            Field textField = handles != null ? cachedCandidateTextField : testRestoreTextField;
            Field dataField = handles != null ? handles.candidateDataField : testRestoreDataField;
            if (textField != null || dataField != null) RamblerSwiftKeyStripRecase.restoreAll(textField, dataField);
        } catch (Throwable ignored) {}
    }

    static void setTestRestoreFieldsForTesting(Field textField, Field dataField) {
        testRestoreTextField = textField;
        testRestoreDataField = dataField;
    }

    private static Field resolveCandidateTextField(NativeBridgeHandles handles) {
        if (candidateTextFieldProbed) return cachedCandidateTextField;
        Field resolved = null;
        try {
            String sentinel = "ramblerStripCase" + System.nanoTime();
            Object probe = buildCandidateViaBuilder(handles, sentinel, false, 0, NativeMentionTag.stripCase(sentinel, 0, 0));
            if (probe != null) resolved = RamblerSwiftKeyStripRecase.findTextField(handles.candidateClass, probe, sentinel);
        } catch (Throwable ignored) {
            resolved = null;
        }
        cachedCandidateTextField = resolved;
        candidateTextFieldProbed = true;
        return resolved;
    }

    private static void handleNativeDelete(InputMethodService service, NativeMentionTag tag) {
        if (tag.isShortcut || tag.stripCase || tag.isDynamicMacro) return;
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
        if (beforeCursor == null || beforeCursor.length() == 0) return false;
        if (atMentionsEnabled && hasPotentialStripTrigger(beforeCursor, emailField, phoneField)) return true;
        if (shortcutsActive) {
            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = RamblerSwiftKeyShortcutsStore.readShortcuts(context);
            return !shortcuts.isEmpty() && RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, beforeCursor, 1) != null;
        }
        return false;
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
            if (!atMentionsEnabled && !shortcutsActive && !shiftCaseActive) return;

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
                boolean fieldTrulyEmpty = false;
                if (!noLearn && hadPending && hadPendingLen > 1) {
                    CharSequence afterCheck = ic.getTextAfterCursor(1, 0);
                    fieldTrulyEmpty = afterCheck == null || afterCheck.length() == 0;
                }
                boolean shouldFlush, showingNow;
                synchronized (LOCK) {
                    shouldFlush = !noLearn && fieldTrulyEmpty && pendingToken != null && pendingBeforeLen > 1;
                    showingNow = clearActiveStripLocked(false);
                    sessionLearnedKeys.clear();
                    if (!shouldFlush) clearPendingLocked();
                }
                if (shouldFlush) flushPendingToken(service);
                if (showingNow) triggerNativeStripUpdate(service, false);
                return;
            }

            if (!noLearn && atMentionsEnabled) {
                if (containsLearnableTriggerChar(beforeStr)) learnTokensFromBeforeCursor(service, beforeStr, cursorOffset);
                else if (hadPending) synchronized (LOCK) { clearPendingLocked(); }
            }

            if (!shiftCaseActive && !canHaveStripCandidates(service, beforeStr, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
                if (wasShowing) {
                    boolean dismiss;
                    synchronized (LOCK) { dismiss = clearActiveStripLocked(false); }
                    if (dismiss) triggerNativeStripUpdate(service, false);
                }
                return;
            }

            CharSequence afterCursor = shiftCaseActive ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0) : "";
            ResolvedCandidates resolved = resolveCandidates(
                    service, beforeStr, afterCursor, MAX_CANDIDATES, emailField, phoneField, atMentionsEnabled, shortcutsActive);
            if (resolved == null || resolved.specs.isEmpty()) {
                boolean showingNow;
                synchronized (LOCK) { showingNow = clearActiveStripLocked(false); }
                if (showingNow) triggerNativeStripUpdate(service, false);
                return;
            }

            boolean alreadyRendered;
            synchronized (LOCK) { alreadyRendered = nativeSuggestionsActive && resolved.renderKey.equals(lastNativeRenderKey); }
            if (!alreadyRendered) triggerNativeStripUpdate(service, true);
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
        boolean shiftCaseActive = !phoneField && RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE;
        if (!shiftCaseActive && !canHaveStripCandidates(service, before, emailField, phoneField, atMentionsEnabled, shortcutsActive)) {
            return false;
        }
        CharSequence after = shiftCaseActive ? ic.getTextAfterCursor(TEXT_LOOKBACK, 0) : "";
        ResolvedCandidates resolved = resolveCandidates(
                service, before, after, 1, emailField, phoneField, atMentionsEnabled, shortcutsActive);
        return resolved != null && !resolved.specs.isEmpty();
    }

    static boolean isStripFeatureActive(Context context) {
        return RamblerAtMentionStore.isEnabled(context)
                || RamblerSwiftKeyShortcutsStore.isActive(context)
                || RamblerSwiftKeyStripCase.currentShiftCaseMode() != RamblerSwiftKeyStripCase.CASE_NONE;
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
            stripCaseContext = null;
            stripCaseStale = false;
        }
        cachedMainHandler = null;
        cachedTextCandidatesUpdatedMethod = null;
        cachedTextCandidatesUpdatedOwner = null;
        cachedImeActiveBundleMethod = null;
        cachedImeActiveBundleOwner = null;
        testRestoreTextField = null;
        testRestoreDataField = null;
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
        if (service == null || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) return;
        postToMain(() -> {
            boolean blocked;
            synchronized (LOCK) {
                blocked = noSuggestSession || phoneFieldSession;
                if (!blocked) lastNativeRenderKey = null;
            }
            if (blocked || isLiveEditorSensitiveOrIncognito(service)) return;
            recaseNativeStripOnShiftTap(service);
            triggerNativeStripUpdate(service, true);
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
        if (sensitive || context == null || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) return null;
        return resolveCandidates(context, beforeCursor, afterCursor, limit, emailField, false,
                RamblerAtMentionStore.isEnabled(context), RamblerSwiftKeyShortcutsStore.isActive(context));
    }

    private static ResolvedCandidates resolveCandidates(Context context, CharSequence beforeCursor,
            CharSequence afterCursor, int limit, boolean emailField, boolean phoneField,
            boolean atMentionsEnabled, boolean shortcutsActive) {
        if (context == null || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) return null;
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = (!phoneField && shortcutsActive)
                ? RamblerSwiftKeyShortcutsStore.readShortcuts(context) : Collections.emptyList();
        List<RamblerAtMentionStore.Entry> learnedEntries = atMentionsEnabled
                ? RamblerAtMentionStore.readEntries(context) : Collections.emptyList();
        return resolveCandidatesPure(learnedEntries, shortcuts, beforeCursor, afterCursor, limit,
                emailField, phoneField, atMentionsEnabled,
                atMentionsEnabled && RamblerAtMentionStore.isHashtagsEnabled(context),
                atMentionsEnabled && RamblerAtMentionStore.isMacrosEnabled(context),
                false, RamblerStripMacroResolver.activeClock());
    }

    static ResolvedCandidates resolveCandidatesPure(
            List<RamblerAtMentionStore.Entry> learnedEntries, List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts,
            CharSequence beforeCursor, CharSequence afterCursor, int limit,
            boolean emailField, boolean phoneField, boolean atMentionsEnabled,
            boolean hashtagsEnabled, boolean macrosEnabled, boolean noSuggest,
            RamblerStripMacroResolver.Clock clock) {
        if (noSuggest || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) return null;
        RamblerStripMacroResolver.Clock effectiveClock = clock != null ? clock : RamblerStripMacroResolver.activeClock();

        if (!phoneField) {
            List<String> caseCandidates = RamblerSwiftKeyStripCase.buildCaseCandidates(beforeCursor, afterCursor, limit);
            if (caseCandidates != null && !caseCandidates.isEmpty()) {
                List<CandidateSpec> caseSpecs = new ArrayList<>(caseCandidates.size());
                StringBuilder caseKey = new StringBuilder("case|").append(RamblerSwiftKeyStripCase.currentShiftCaseMode());
                int[] lengths = RamblerSwiftKeyStripCase.touchingWordLengths(beforeCursor, afterCursor);
                int leftLen = lengths == null ? 0 : lengths[0], rightLen = lengths == null ? 0 : lengths[1];
                for (String text : caseCandidates) {
                    caseSpecs.add(new CandidateSpec(text, NativeMentionTag.stripCase(text, leftLen, rightLen), false));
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
            Method updateMethod = cachedTextCandidatesUpdatedOwner == bundleClass ? cachedTextCandidatesUpdatedMethod : null;
            if (updateMethod == null) {
                updateMethod = bundleClass.getMethod(RamblerDynamicConfig.AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD, boolean.class);
                cachedTextCandidatesUpdatedMethod = updateMethod;
                cachedTextCandidatesUpdatedOwner = bundleClass;
            }
            updateMethod.invoke(bundle, Boolean.valueOf(hasCandidates));
        } catch (Throwable ignored) {}
    }

    private static Object resolveActiveBundle(InputMethodService service) {
        Object cached;
        synchronized (LOCK) { cached = activeInputBundle.get(); }
        if (cached != null || service == null) return cached;
        try {
            Class<?> serviceClass = service.getClass();
            Method getter = cachedImeActiveBundleOwner == serviceClass ? cachedImeActiveBundleMethod : null;
            if (getter == null) {
                getter = serviceClass.getMethod(RamblerDynamicConfig.AT_MENTION_IME_ACTIVE_BUNDLE_METHOD);
                cachedImeActiveBundleMethod = getter;
                cachedImeActiveBundleOwner = serviceClass;
            }
            Object resolved = getter.invoke(service);
            if (resolved != null) synchronized (LOCK) { activeInputBundle = new WeakReference<>(resolved); }
            return resolved;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object resolveBundleFromDelegate(Object delegate) {
        try {
            Field f = cachedDelegateBundleField;
            if (f == null) {
                outer:
                for (Class<?> c = delegate.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field candidate : c.getDeclaredFields()) {
                        if ("a".equals(candidate.getName()) && !candidate.getType().isPrimitive()) {
                            candidate.setAccessible(true);
                            f = candidate;
                            cachedDelegateBundleField = candidate;
                            break outer;
                        }
                    }
                }
            }
            return f != null ? f.get(delegate) : null;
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
                Field f = cachedWrapperCandidateField;
                if (f == null || !f.getDeclaringClass().isInstance(payload)) {
                    f = null;
                    outer:
                    for (Class<?> c = payload.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                        for (Field field : c.getDeclaredFields()) {
                            if (handles.candidateClass.isAssignableFrom(field.getType())) {
                                field.setAccessible(true);
                                f = field;
                                cachedWrapperCandidateField = field;
                                break outer;
                            }
                        }
                    }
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
        Field f = cachedEventKeyDataField;
        if (f == null) cachedEventKeyDataField = f = event.getClass().getField("b");
        return f.get(event);
    }

    private static int readKeyDataCode(Object keyData) throws Exception {
        Field f = cachedKeyDataCodeField;
        if (f == null) cachedKeyDataCodeField = f = keyData.getClass().getField("c");
        return f.getInt(keyData);
    }

    private static Object readKeyDataPayload(Object keyData) throws Exception {
        Field f = cachedKeyDataPayloadField;
        if (f == null) cachedKeyDataPayloadField = f = keyData.getClass().getField("e");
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
            Field bundleWrapperField = null, wrapperControllerField = null;
            Method wrapperActiveMethod = null, controllerAppendMethod = null;
            if (bundle != null) {
                bundleWrapperField = bundle.getClass().getField(RamblerDynamicConfig.AT_MENTION_BUNDLE_WRAPPER_FIELD);
                Class<?> wrapperClass = bundleWrapperField.getType();
                wrapperControllerField = wrapperClass.getField(RamblerDynamicConfig.AT_MENTION_WRAPPER_CONTROLLER_FIELD);
                try { wrapperActiveMethod = wrapperClass.getMethod(RamblerDynamicConfig.AT_MENTION_WRAPPER_ACTIVE_METHOD); }
                catch (Throwable ignored) {}
                controllerAppendMethod = wrapperControllerField.getType().getMethod(
                        RamblerDynamicConfig.AT_MENTION_CONTROLLER_APPEND_METHOD, List.class, candidateClass, boolean.class);
            }
            NativeBridgeHandles built = new NativeBridgeHandles(
                    candidateClass, candidateClass.getField("m"), builderClass.getConstructor(),
                    builderClass.getField("a"), builderClass.getField("c"), builderClass.getField("f"),
                    builderClass.getField("k"), builderClass.getField("l"), builderClass.getField("m"),
                    builderClass.getField("w"), builderClass.getMethod("a"),
                    bundleWrapperField, wrapperControllerField, wrapperActiveMethod, controllerAppendMethod);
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
        final Field candidateDataField, builderTextField, builderDescField, builderDeletableField;
        final Field builderRankField, builderPosField, builderDataField, builderRenderStyleField;
        final Field bundleWrapperField, wrapperControllerField;
        final Method builderBuildMethod, wrapperActiveMethod, controllerAppendMethod;

        NativeBridgeHandles(Class<?> candidateClass, Field candidateDataField, Constructor<?> builderCtor,
                Field builderTextField, Field builderDescField, Field builderDeletableField,
                Field builderRankField, Field builderPosField, Field builderDataField,
                Field builderRenderStyleField, Method builderBuildMethod, Field bundleWrapperField,
                Field wrapperControllerField, Method wrapperActiveMethod, Method controllerAppendMethod) {
            this.candidateClass = candidateClass; this.candidateDataField = candidateDataField;
            this.builderCtor = builderCtor; this.builderTextField = builderTextField;
            this.builderDescField = builderDescField; this.builderDeletableField = builderDeletableField;
            this.builderRankField = builderRankField; this.builderPosField = builderPosField;
            this.builderDataField = builderDataField; this.builderRenderStyleField = builderRenderStyleField;
            this.builderBuildMethod = builderBuildMethod; this.bundleWrapperField = bundleWrapperField;
            this.wrapperControllerField = wrapperControllerField; this.wrapperActiveMethod = wrapperActiveMethod;
            this.controllerAppendMethod = controllerAppendMethod;
        }
    }
}
