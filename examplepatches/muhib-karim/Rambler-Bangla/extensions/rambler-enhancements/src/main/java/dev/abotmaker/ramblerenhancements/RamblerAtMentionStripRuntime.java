/*
 * Rambler Bangla - Native Gboard suggestion-strip @mention & email runtime.
 *
 * Integrates personalized @handle (e.g. @username, @team) and email domain suggestions
 * directly into Gboard's own native suggestion strip (InputBundle / CandidateViewBuilder /
 * LatinFixedCountCandidatesHolderView) — zero floating overlays, zero mismatched backgrounds,
 * full AMOLED / Material You / Frosted Glass / Custom Theme native styling, and native
 * drag-up-to-remove ("Remove suggestion") support.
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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Feeds personalized {@code @} handle &amp; email domain candidates straight into Gboard's
 * native suggestion strip while keeping password and incognito fields strictly fail-closed.
 */
public final class RamblerAtMentionStripRuntime {
    private static final int TEXT_LOOKBACK = 256;
    private static final int MAX_CANDIDATES = 10;
    static final int KEYCODE_SELECT_TEXT_CANDIDATE = -10002;
    static final int KEYCODE_DELETE_CANDIDATE = -10031;

    static final class NativeMentionTag {
        final String token;
        final boolean emailDomainContext;
        final boolean isShortcut;
        final String shortcutTrigger;
        final boolean noTrailingSpace;
        final boolean stripCase;
        final int stripCaseLeftLen;
        final int stripCaseRightLen;

        NativeMentionTag(String token, boolean emailDomainContext) {
            this(token, emailDomainContext, false, null, emailDomainContext);
        }

        NativeMentionTag(
                String token,
                boolean emailDomainContext,
                boolean isShortcut,
                String shortcutTrigger,
                boolean noTrailingSpace) {
            this(token, emailDomainContext, isShortcut, shortcutTrigger, noTrailingSpace,
                    false, 0, 0);
        }

        private NativeMentionTag(
                String token,
                boolean emailDomainContext,
                boolean isShortcut,
                String shortcutTrigger,
                boolean noTrailingSpace,
                boolean stripCase,
                int stripCaseLeftLen,
                int stripCaseRightLen) {
            this.token = token;
            this.emailDomainContext = emailDomainContext;
            this.isShortcut = isShortcut;
            this.shortcutTrigger = shortcutTrigger;
            this.noTrailingSpace = noTrailingSpace;
            this.stripCase = stripCase;
            this.stripCaseLeftLen = stripCaseLeftLen;
            this.stripCaseRightLen = stripCaseRightLen;
        }

        /** SwiftKey-style suggestion that rewrites the whole word touching the cursor. */
        static NativeMentionTag stripCase(String text, int leftLen, int rightLen) {
            return new NativeMentionTag(text, false, false, null, true, true, leftLen, rightLen);
        }
    }

    private static final class ResolvedCandidates {
        final String renderKey;
        final int deleteCount;
        final List<CandidateSpec> specs;

        ResolvedCandidates(String renderKey, int deleteCount, List<CandidateSpec> specs) {
            this.renderKey = renderKey;
            this.deleteCount = deleteCount;
            this.specs = specs;
        }
    }

    private static final class CandidateSpec {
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
    private static boolean sensitiveSession;
    private static boolean emailFieldSession;
    private static boolean nativeSuggestionsActive;
    private static String lastNativeRenderKey;
    private static final Set<String> sessionLearnedKeys = new HashSet<String>();
    private static String pendingToken;
    private static int pendingBeforeLen = -1;
    // Cursor text snapshot the strip was last re-cased for (see stripCaseContextIsStale).
    private static String stripCaseContext;
    // Set once Gboard's candidate list is known to be out of date for the cursor; the rest of that
    // Shift cycle then uses the fresh single-word fallback instead of re-casing a stale strip.
    private static boolean stripCaseStale;

    // Cached reflection handles (resolved once per Gboard process)
    private static volatile NativeBridgeHandles cachedHandles;
    private static volatile Field cachedEventKeyDataField;
    private static volatile Field cachedKeyDataCodeField;
    private static volatile Field cachedKeyDataPayloadField;
    private static volatile Field cachedWrapperCandidateField;
    private static volatile Field cachedDelegateBundleField;
    // Display-text field of Gboard's own Candidate class, probed once (see resolveCandidateTextField).
    private static volatile Field cachedCandidateTextField;
    private static volatile boolean candidateTextFieldProbed;

    private RamblerAtMentionStripRuntime() {
    }

    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            RamblerTextPipeline.preloadBanglaEnginesAsync();
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
                return;
            }
            if (!(receiver instanceof InputMethodService service)) {
                return;
            }
            flushPendingToken(service);
            boolean sensitive = RamblerTextPipeline.isSensitiveOrIncognitoField(info)
                    || isNumericOnlyField(info);
            boolean emailField = !sensitive && isEmailInputField(info);
            synchronized (LOCK) {
                activeService = new WeakReference<>(service);
                sensitiveSession = sensitive;
                emailFieldSession = emailField;
                nativeSuggestionsActive = false;
                lastNativeRenderKey = null;
                sessionLearnedKeys.clear();
                clearPendingLocked();
            }
            clearStripCaseState();
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    public static void onInputViewFinished(Object receiver) {
        try {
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
            synchronized (LOCK) {
                activeService = new WeakReference<>(service);
                if (sensitiveSession || !collapsed) {
                    boolean wasShowing = nativeSuggestionsActive;
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                    if (wasShowing) {
                        postToMain(() -> triggerNativeStripUpdate(service, false));
                    }
                    return;
                }
            }
            if (!isStripFeatureActive(service)) {
                synchronized (LOCK) {
                    if (nativeSuggestionsActive) {
                        nativeSuggestionsActive = false;
                        lastNativeRenderKey = null;
                        postToMain(() -> triggerNativeStripUpdate(service, false));
                    }
                }
                return;
            }
            postToMain(() -> refreshNativeStrip(service));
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
                sensitiveSession = false;
                emailFieldSession = false;
                nativeSuggestionsActive = false;
                lastNativeRenderKey = null;
                sessionLearnedKeys.clear();
                clearPendingLocked();
            }
            clearStripCaseState();
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        } finally {
            RamblerLearnedFixesTracker.onKeyboardHidden();
        }
    }

    /**
     * Hook at entry of {@code InputBundle.textCandidatesUpdated(boolean)} ({@code pbh.K(Z)V}).
     * Remembers the active {@code InputBundle} and prevents async decoder updates from wiping
     * active personalized {@code @} suggestions.
     */
    public static boolean onTextCandidatesUpdated(Object inputBundle, boolean hasCandidates) {
        try {
            if (!RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS || inputBundle == null) {
                return hasCandidates;
            }
            InputMethodService service;
            boolean sensitive;
            boolean emailField;
            synchronized (LOCK) {
                activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                sensitive = sensitiveSession;
                emailField = emailFieldSession;
            }
            if (hasCandidates || sensitive || service == null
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
     * directly into Gboard's own suggestion strip when an active {@code @prefix}, digit prefix,
     * email prefix, or SwiftKey text-expansion shortcut matches.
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
            boolean sensitive;
            boolean emailField;
            synchronized (LOCK) {
                activeInputBundle = new WeakReference<>(inputBundle);
                service = activeService.get();
                sensitive = sensitiveSession;
                emailField = emailFieldSession;
            }
            if (sensitive || service == null || !isStripFeatureActive(service)) {
                return false;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return false;
            }
            CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            CharSequence after = ic.getTextAfterCursor(TEXT_LOOKBACK, 0);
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
            //    When that is not possible (Gboard shape not found, cursor not touching a word, or an
            //    empty candidate list) the single re-cased word below is still appended as before.
            int caseMode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            String caseContext = caseMode == RamblerSwiftKeyStripCase.CASE_NONE
                    ? null
                    : stripCaseContextKey(before, after);
            if (caseMode == RamblerSwiftKeyStripCase.CASE_NONE) {
                restoreStripCaseCandidates(handles);
                clearStripCaseState();
            } else if (stripCaseContextIsStale(caseContext)) {
                // The user kept typing while Caps Lock held the case on: the strip still shows the
                // predictions of the PREVIOUS word, so restore them and fall through to the single
                // re-cased word instead of freezing suggestions for an older prefix.
                restoreStripCaseCandidates(handles);
            } else if (recaseNativeStripCandidates(
                    handles, controller, caseMode, before, after, caseContext)) {
                synchronized (LOCK) {
                    nativeSuggestionsActive = true;
                    lastNativeRenderKey = "case-native|" + caseMode;
                }
                return true;
            }

            ResolvedCandidates resolved = resolveCandidates(service, before, after, limit, emailField);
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
            // Shift re-casing (option A): append our casings AFTER Gboard's own suggestions and then
            // hand control straight back, so Gboard renders its normal strip plus ours. Suppressing
            // here is what replaced the strip with a single cycling word.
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
            int len = Array.getLength(keyDataArray);
            for (int i = 0; i < len; i++) {
                Object keyData = Array.get(keyDataArray, i);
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
            synchronized (LOCK) {
                emailField = emailFieldSession;
            }
            boolean committed = false;
            CharSequence beforeCursor = null;
            int deleteCount = -1;
            if (ic != null) {
                beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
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
                    String commit = tag.noTrailingSpace ? tag.token : (tag.token + " ");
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
            }
            if (!tag.isShortcut) {
                RamblerAtMentionStore.recordToken(service, tag.token);
                if (committed && tag.emailDomainContext
                        && beforeCursor != null && deleteCount > 0
                        && beforeCursor.length() >= deleteCount) {
                    String completedBefore = beforeCursor
                            .subSequence(0, beforeCursor.length() - deleteCount).toString()
                            + tag.token;
                    String fullEmail = RamblerAtMentionStore.extractPendingToken(completedBefore);
                    if (fullEmail != null && RamblerAtMentionStore.isValidFullEmail(fullEmail)) {
                        RamblerAtMentionStore.recordToken(service, fullEmail);
                    }
                }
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
            // Gboard adds a trailing space when *it* commits a suggestion; we commit the re-cased
            // word ourselves, so add it here — unless the next character already separates the
            // words or is punctuation that must stay attached (e.g. the comma in "hello,").
            if (isAutoSpaceEnabled(service)
                    && needsTrailingSpace(ic.getTextAfterCursor(2, 0))) {
                ic.commitText(" ", 1);
            }
        } finally {
            ic.endBatchEdit();
        }
    }

    /** Records a suggestion tap in SwiftKey typing stats when SwiftKey Mode is active. */
    private static void recordSwiftKeySuggestionAccepted(Context context) {
        if (context == null) {
            return;
        }
        try {
            Class<?> settingsCls = Class.forName(
                    "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings");
            Object enabled = settingsCls.getMethod("readEnabled", Context.class)
                    .invoke(null, context);
            if (!Boolean.TRUE.equals(enabled)) {
                return;
            }
            Class<?> statsCls = Class.forName(
                    "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyTypingStats");
            statsCls.getMethod("onSuggestionAccepted", Context.class).invoke(null, context);
        } catch (Throwable ignored) {
            // Extension class optional in minimal builds.
        }
    }

    /** Reads the SwiftKey Mode "space after applied suggestion" switch without a hard dependency. */
    private static boolean isAutoSpaceEnabled(Object service) {
        try {
            Class<?> cls = Class.forName(
                    "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings");
            Object enabled = cls.getMethod("readAutoSpaceEnabled", Context.class).invoke(null, service);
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

    /**
     * True when the strip still holds candidates we re-cased for an older cursor position, i.e. the
     * user typed while the case stayed on (Caps Lock, or Title before Gboard cleared it).
     *
     * <p>Once detected, the whole Shift cycle keeps using the fresh single-word fallback: Gboard's
     * candidate list was never asked to refresh while we were suppressing it, so it cannot be trusted
     * again until Shift is tapped afresh.</p>
     */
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

    /**
     * Re-cases the candidates Gboard is <em>already showing</em> in its strip, in place.
     *
     * <p>SwiftKey re-cases its own predictions; appending one re-cased word of ours (the v32.6.4
     * behaviour) could never look like that, because Gboard never even produces its predictions
     * while our hook suppresses the request. Gboard keeps those {@code Candidate} objects in its
     * candidate controller, so we locate that list, re-case every candidate that is safe to re-case
     * and tag it for our own tap handler.</p>
     *
     * <p>Fails closed: a missing list, a missing text field or a cursor that does not touch a word
     * returns {@code false} and the caller falls back to the old append path.</p>
     *
     * @return true when at least one native candidate is now re-cased
     */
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
                // SwiftKey cycles only while the cursor touches a word: without a word to rewrite
                // a tapped prediction would have nothing to replace.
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

    /**
     * Re-cases the strip the moment Shift is tapped, while Gboard's candidate controller still holds
     * the predictions for the word under the cursor. The strip update that follows re-enters the
     * supply hook, where the same (idempotent) re-casing runs again, so either entry point is enough
     * on a build where only one of them sees a populated list.
     */
    private static void recaseNativeStripOnShiftTap(InputMethodService service) {
        try {
            int mode = RamblerSwiftKeyStripCase.currentShiftCaseMode();
            if (mode == RamblerSwiftKeyStripCase.CASE_NONE || service == null) {
                return;
            }
            // A fresh Shift tap means "re-case what the strip is showing right now", so the staleness
            // verdict of a previous cycle no longer applies.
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

    /** Puts every candidate we re-cased back to the text and payload Gboard produced. */
    private static void restoreStripCaseCandidates(NativeBridgeHandles handles) {
        try {
            if (handles == null || !RamblerSwiftKeyStripRecase.hasMutations()) {
                return;
            }
            // Never probe the text field from here: this runs on the way back to stock behaviour and
            // must stay allocation-free (a null field simply means nothing was ever re-cased).
            RamblerSwiftKeyStripRecase.restoreAll(
                    cachedCandidateTextField, handles.candidateDataField);
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    /**
     * Resolves the display-text field of Gboard's {@code Candidate} class once, by building one
     * throw-away candidate whose text is a unique sentinel and finding the field that now holds it.
     * Resolved once because the class shape is fixed per Gboard build; a miss is permanent and just
     * means the append fallback stays in use.
     */
    private static Field resolveCandidateTextField(NativeBridgeHandles handles) {
        if (candidateTextFieldProbed) {
            return cachedCandidateTextField;
        }
        candidateTextFieldProbed = true;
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
            cachedCandidateTextField = RamblerSwiftKeyStripRecase.findTextField(
                    handles.candidateClass, probe, sentinel);
        } catch (Throwable ignored) {
            cachedCandidateTextField = null;
        }
        return cachedCandidateTextField;
    }

    private static void handleNativeDelete(InputMethodService service, NativeMentionTag tag) {
        if (tag.isShortcut || tag.stripCase) {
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

    private static void refreshNativeStrip(InputMethodService service) {
        try {
            boolean emailField;
            synchronized (LOCK) {
                if (sensitiveSession || activeService.get() != service) {
                    return;
                }
                emailField = emailFieldSession;
            }
            if (!isStripFeatureActive(service)) {
                return;
            }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return;
            }
            CharSequence beforeCursor = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            String beforeStr = beforeCursor == null ? "" : beforeCursor.toString();

            // Field cleared (e.g. Send/Enter right after "@username" or "42alex@example.com"): flush pending token.
            if (beforeStr.isEmpty()) {
                boolean shouldFlush;
                boolean wasShowing;
                synchronized (LOCK) {
                    shouldFlush = pendingToken != null && pendingBeforeLen > 1;
                    wasShowing = nativeSuggestionsActive;
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                    sessionLearnedKeys.clear();
                }
                if (shouldFlush) {
                    flushPendingToken(service);
                } else {
                    synchronized (LOCK) {
                        clearPendingLocked();
                    }
                }
                if (wasShowing) {
                    triggerNativeStripUpdate(service, false);
                }
                return;
            }

            // 1. Learn all newly completed @handles, @domains, full emails, and digit-starting IDs.
            if (RamblerAtMentionStore.isEnabled(service)) {
                List<String> completed = RamblerAtMentionStore.extractCompletedTokens(beforeStr);
                if (!completed.isEmpty()) {
                    int searchFrom = 0;
                    int prevPos = 0;
                    String prevToken = null;
                    for (String token : completed) {
                        int from = (prevToken != null && token.startsWith("@")
                                && prevToken.endsWith(token))
                                ? prevPos
                                : searchFrom;
                        int pos = beforeStr.indexOf(token, from);
                        if (pos >= 0) {
                            prevPos = pos;
                            searchFrom = Math.max(searchFrom, pos + token.length());
                        }
                        prevToken = token;
                        String learnedKey = token.toLowerCase(Locale.US) + "#" + pos;
                        boolean isNew;
                        synchronized (LOCK) {
                            isNew = sessionLearnedKeys.add(learnedKey);
                        }
                        if (isNew) {
                            RamblerAtMentionStore.recordToken(service, token);
                        }
                    }
                }
                String pending = RamblerAtMentionStore.extractPendingToken(beforeStr);
                synchronized (LOCK) {
                    if (pending != null) {
                        pendingToken = pending;
                        pendingBeforeLen = beforeStr.length();
                    } else {
                        clearPendingLocked();
                    }
                }
            }

            // 2. Resolve SwiftKey strip-casing, text-expansion shortcuts, @/email/digit candidates.
            ResolvedCandidates resolved = resolveCandidates(
                    service, beforeStr, ic.getTextAfterCursor(TEXT_LOOKBACK, 0), MAX_CANDIDATES,
                    emailField);
            if (resolved == null || resolved.specs.isEmpty()) {
                boolean wasShowing;
                synchronized (LOCK) {
                    wasShowing = nativeSuggestionsActive;
                    nativeSuggestionsActive = false;
                    lastNativeRenderKey = null;
                }
                if (wasShowing) {
                    triggerNativeStripUpdate(service, false);
                }
                return;
            }

            boolean alreadyRendered;
            synchronized (LOCK) {
                alreadyRendered = nativeSuggestionsActive && resolved.renderKey.equals(lastNativeRenderKey);
            }
            if (!alreadyRendered) {
                triggerNativeStripUpdate(service, true);
            }
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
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
        synchronized (LOCK) {
            emailField = emailFieldSession;
        }
        CharSequence before = ic.getTextBeforeCursor(TEXT_LOOKBACK, 0);
        ResolvedCandidates resolved = resolveCandidates(
                service, before, ic.getTextAfterCursor(TEXT_LOOKBACK, 0), 1, emailField);
        return resolved != null && !resolved.specs.isEmpty();
    }

    static boolean isStripFeatureActive(Context context) {
        return RamblerAtMentionStore.isEnabled(context)
                || RamblerSwiftKeyShortcutsStore.isActive(context)
                // SwiftKey-style Shift re-casing rides the same strip pipeline. Without this the
                // whole path bails whenever @-mentions and shortcuts are off (both default), so a
                // re-cased word never reached the suggestion strip at all.
                || RamblerSwiftKeyStripCase.currentShiftCaseMode()
                        != RamblerSwiftKeyStripCase.CASE_NONE;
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
            synchronized (LOCK) {
                lastNativeRenderKey = null;
            }
            // Re-case the strip right here, while Gboard's controller still holds the predictions for
            // the word under the cursor; the strip update below re-enters the supply hook and applies
            // the same idempotent re-casing again.
            recaseNativeStripOnShiftTap(service);
            triggerNativeStripUpdate(service, true);
        });
    }

    private static ResolvedCandidates resolveCandidates(
            Context context,
            CharSequence beforeCursor,
            CharSequence afterCursor,
            int limit,
            boolean emailField) {
        if (context == null || beforeCursor == null || beforeCursor.length() == 0 || limit <= 0) {
            return null;
        }
        // 0. SwiftKey-style strip re-casing wins while Shift is active.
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
        RamblerSwiftKeyShortcutsStore.ActiveMatch shortcutMatch =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(context, beforeCursor, limit);
        if (shortcutMatch != null && !shortcutMatch.matches.isEmpty()) {
            List<CandidateSpec> specs = new ArrayList<CandidateSpec>(shortcutMatch.matches.size());
            StringBuilder key = new StringBuilder("sk|").append(shortcutMatch.triggerPrefix);
            for (RamblerSwiftKeyShortcutsStore.Shortcut sc : shortcutMatch.matches) {
                boolean noSpace = RamblerAtMentionStore.isValidFullEmail(sc.expansion)
                        || sc.expansion.contains("\n");
                specs.add(new CandidateSpec(
                        sc.expansion,
                        new NativeMentionTag(sc.expansion, false, true, sc.trigger, noSpace),
                        false));
                key.append('|').append(sc.trigger);
            }
            return new ResolvedCandidates(key.toString(), shortcutMatch.deleteCount, specs);
        }

        // 2. Personalized @mention, @domain, full-email, and 1-digit prefix suggestions.
        if (!RamblerAtMentionStore.isEnabled(context)) {
            return null;
        }
        RamblerAtMentionStore.ActivePrefix active =
                RamblerAtMentionStore.extractActivePrefix(beforeCursor, emailField);
        if (active == null) {
            return null;
        }
        List<String> suggestions =
                RamblerAtMentionStore.suggestForContext(context, active, limit);
        if (suggestions.isEmpty()) {
            return null;
        }
        List<CandidateSpec> specs = new ArrayList<CandidateSpec>(suggestions.size());
        for (String token : suggestions) {
            boolean noSpace = active.emailDomainContext
                    || RamblerAtMentionStore.isValidFullEmail(token);
            specs.add(new CandidateSpec(
                    token,
                    new NativeMentionTag(token, active.emailDomainContext, false, null, noSpace),
                    true));
        }
        String key = active.kind.name() + "|" + active.prefix + "|" + suggestions;
        return new ResolvedCandidates(key, active.deleteCount, specs);
    }

    private static void triggerNativeStripUpdate(InputMethodService service, boolean hasCandidates) {
        try {
            Object bundle = resolveActiveBundle(service);
            if (bundle == null) {
                return;
            }
            Method updateMethod = bundle.getClass().getMethod(
                    RamblerDynamicConfig.AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD, boolean.class);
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
            Method getter = service.getClass().getMethod(
                    RamblerDynamicConfig.AT_MENTION_IME_ACTIVE_BUNDLE_METHOD);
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
            if (sensitiveSession) {
                clearPendingLocked();
                return;
            }
            toLearn = pendingToken;
            clearPendingLocked();
        }
        if (context != null && toLearn != null && RamblerAtMentionStore.isEnabled(context)) {
            RamblerAtMentionStore.recordPendingToken(context, toLearn);
        }
    }

    private static void postToMain(Runnable action) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                action.run();
            } else {
                new Handler(Looper.getMainLooper()).post(action);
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
        try {
            Class<?> candidateClass = Class.forName(
                    RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS, false, loader);
            Class<?> builderClass = Class.forName(
                    RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS, false, loader);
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
