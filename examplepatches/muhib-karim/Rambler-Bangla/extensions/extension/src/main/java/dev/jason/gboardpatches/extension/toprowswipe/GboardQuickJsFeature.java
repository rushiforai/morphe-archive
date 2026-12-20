package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.os.*;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.quickjs.QuickJsNgBridge;

public final class GboardQuickJsFeature {
    static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";
    static final long DEFAULT_TIMEOUT_MS = GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS;
    static final long INTERACTIVE_SCRIPT_TIMEOUT_MS = 120_000L, FUTURE_TIMEOUT_GRACE_MS = 100L;
    private static final String INTERACTIVE_CHOICE_JS_PRELUDE =
            "function showSingleChoice(title,options,defaultIndex){\n"
            + "if(!Array.isArray(options)||options.length===0){"
            + "throw new TypeError(\"showSingleChoice requires a non-empty options array\");}\n"
            + "var list=[];for(var i=0;i<options.length;i++){list.push(options[i]==null?\"\":String(options[i]));}\n"
            + "var defIdx=-1;if(typeof defaultIndex===\"number\"&&defaultIndex>=0&&defaultIndex<list.length){"
            + "defIdx=Math.floor(defaultIndex);}else if(typeof defaultIndex===\"string\"){defIdx=list.indexOf(defaultIndex);}\n"
            + "var raw=storage.get(\"\\u0000__rambler_ui_choice__:\"+JSON.stringify({"
            + "kind:\"single\",title:title==null?\"\":String(title),options:list,defaultIndex:defIdx}));\n"
            + "if(!raw)return null;var res=JSON.parse(raw);return res&&!res.cancelled?res.value:null;}\n"
            + "function showMultiChoice(title,options,defaultSelected){\n"
            + "if(!Array.isArray(options)||options.length===0){"
            + "throw new TypeError(\"showMultiChoice requires a non-empty options array\");}\n"
            + "var list=[];for(var i=0;i<options.length;i++){list.push(options[i]==null?\"\":String(options[i]));}\n"
            + "var defIdx=[];if(Array.isArray(defaultSelected)){for(var j=0;j<defaultSelected.length;j++){"
            + "var it=defaultSelected[j];var idx=-1;if(typeof it===\"number\"&&it>=0&&it<list.length){"
            + "idx=Math.floor(it);}else if(it!=null){idx=list.indexOf(String(it));}"
            + "if(idx>=0&&defIdx.indexOf(idx)===-1)defIdx.push(idx);}}\n"
            + "var raw=storage.get(\"\\u0000__rambler_ui_choice__:\"+JSON.stringify({"
            + "kind:\"multi\",title:title==null?\"\":String(title),options:list,defaultSelected:defIdx}));\n"
            + "if(!raw)return null;var res=JSON.parse(raw);return res&&!res.cancelled&&Array.isArray(res.values)?res.values:null;}\n";
    static final int MAX_AUTO_INPUT_CHARS = 32_768, MAX_AUTO_INPUT_SURROUNDING_CHARS = 16_384;
    private static final int QUICK_JS_EXECUTOR_MAX_THREADS = 2;
    private static final long QUICK_JS_EXECUTOR_KEEP_ALIVE_SECONDS = 30L, TOAST_OVERLAY_DURATION_MS = 1_700L;
    private static final String TOAST_ALREADY_RUNNING = "Script already running", TOAST_RUNNING = "Running script...",
            TOAST_FINISHED = "Script finished", TOAST_TIMED_OUT = "Script timed out", TOAST_FAILED = "Script failed",
            TOAST_OVERLAY_TAG = "gboardpatches:quickjs-toast", LOG_TAG = "GboardPatches";
    private static final int TOAST_OVERLAY_BOTTOM_MARGIN_DP = 24;

    private static final Object EXECUTOR_LOCK = new Object(), TOAST_LOCK = new Object();
    private static final AtomicInteger THREAD_COUNT = new AtomicInteger(0);
    private static final ConcurrentMap<QuickJsSlotKey, Boolean> RUNNING_SLOT_KEYS = new ConcurrentHashMap<>();
    private static volatile ExecutorService quickJsExecutor = newExecutor();
    private static volatile ScheduledExecutorService quickJsTimeoutExecutor = newTimeoutExecutor();
    private static volatile Handler cachedMainHandler;
    private static ToastHandle currentToastHandle;

    public interface ScriptRuntime { Object evaluate(String wrappedScript); }
    public interface ToastHandle { void cancel(); void show(); }
    public interface ToastPresenter { ToastHandle make(Object context, String message); }

    public static final class QuickJsSlotConfig {
        public final int rowIndex; public final String scriptSource; public final long timeoutMs; public final boolean autoUseAllInput;
        public QuickJsSlotConfig(int rowIndex, String scriptSource, long timeoutMs, boolean autoUseAllInput) {
            this.rowIndex = rowIndex; this.scriptSource = scriptSource != null ? scriptSource : "";
            this.timeoutMs = timeoutMs; this.autoUseAllInput = autoUseAllInput;
        }
    }

    public static final class QuickJsSlotKey {
        final int rowIndex;
        public QuickJsSlotKey(int rowIndex) { this.rowIndex = rowIndex; }
        @Override public boolean equals(Object other) { return this == other || (other instanceof QuickJsSlotKey k && rowIndex == k.rowIndex); }
        @Override public int hashCode() { return Objects.hash(Integer.valueOf(rowIndex)); }
    }

    public static final class EvaluationResult {
        public final boolean success, timedOut, shouldCommit; public final String committedText, errorMessage;
        public EvaluationResult(boolean success, boolean timedOut, boolean shouldCommit, String committedText, String errorMessage) {
            this.success = success; this.timedOut = timedOut; this.shouldCommit = shouldCommit;
            this.committedText = committedText; this.errorMessage = errorMessage;
        }
    }

    static final class QuickJsTimedOutException extends RuntimeException {
        QuickJsTimedOutException(String message) { super(message); }
    }

    public enum AutoInputMode { EMPTY, SELECTION, EXTRACTED_FULL, SURROUNDING }

    public static final class AutoInputCapture {
        public static final AutoInputCapture EMPTY_CAPTURE = new AutoInputCapture("", AutoInputMode.EMPTY, 0, 0);
        public final String text; public final AutoInputMode mode; public final int beforeLength, afterLength;
        public AutoInputCapture(String text, AutoInputMode mode, int beforeLength, int afterLength) {
            this.text = text != null ? text : ""; this.mode = mode != null ? mode : AutoInputMode.EMPTY;
            this.beforeLength = Math.max(0, beforeLength); this.afterLength = Math.max(0, afterLength);
        }
    }

    static final class CommitOutcome {
        final boolean committed, fullReplaced; final GboardScriptUndoStack.PartialSnapshot partialSnapshot;
        CommitOutcome(boolean committed, boolean fullReplaced, GboardScriptUndoStack.PartialSnapshot partialSnapshot) {
            this.committed = committed; this.fullReplaced = fullReplaced; this.partialSnapshot = partialSnapshot;
        }
    }

    private GboardQuickJsFeature() {}

    public static EvaluationResult evaluateScript(String scriptBody) {
        return evaluateScript(new QuickJsNgScriptRuntime(DEFAULT_TIMEOUT_MS), scriptBody, "", DEFAULT_TIMEOUT_MS, "");
    }
    public static EvaluationResult evaluateScript(ScriptRuntime rt, String body) { return evaluateScript(rt, body, "", DEFAULT_TIMEOUT_MS, ""); }
    public static EvaluationResult evaluateScript(ScriptRuntime rt, String body, long timeoutMs) { return evaluateScript(rt, body, "", timeoutMs, ""); }
    public static EvaluationResult evaluateScript(ScriptRuntime rt, String body, String input, long timeoutMs) { return evaluateScript(rt, body, input, timeoutMs, ""); }

    public static EvaluationResult evaluateScript(ScriptRuntime runtime, String scriptBody, String input, long timeoutMs, String globalJavaScript) {
        if (scriptBody == null) return successNoCommit();
        if (runtime == null) return failed("QuickJS runtime unavailable");
        if (timeoutMs <= 0L) return failed("QuickJS timeout must be positive");
        Object executionToken = new Object();
        AtomicReference<Thread> workerThreadRef = new AtomicReference<>();
        Future<EvaluationResult> future;
        try {
            future = executor().submit(() -> {
                Thread t = Thread.currentThread();
                workerThreadRef.set(t);
                QuickJsNgBridge.beginExecutionScope(executionToken);
                try { return evaluateScriptOnCurrentThread(runtime, scriptBody, input, timeoutMs, globalJavaScript); }
                finally { QuickJsNgBridge.endExecutionScope(executionToken); workerThreadRef.compareAndSet(t, null); }
            });
        } catch (RejectedExecutionException e) {
            return failed("QuickJS executor unavailable");
        }
        try {
            return future.get(timeoutMs + FUTURE_TIMEOUT_GRACE_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            QuickJsNgBridge.cancelActiveIoForThread(workerThreadRef.get(), executionToken);
            return timedOut("QuickJS execution timed out");
        } catch (InterruptedException e) {
            future.cancel(true);
            QuickJsNgBridge.cancelActiveIoForThread(workerThreadRef.get(), executionToken);
            Thread.currentThread().interrupt();
            return failed("QuickJS execution interrupted");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            return failed(nonBlankMessage(cause != null ? cause : e, "QuickJS execution failed"));
        } catch (Throwable e) {
            return failed(nonBlankMessage(e, "QuickJS execution failed"));
        }
    }

    private static EvaluationResult evaluateScriptOnCurrentThread(ScriptRuntime runtime, String scriptBody, String input, long timeoutMs, String globalJavaScript) {
        if (scriptBody == null) return successNoCommit();
        if (runtime == null) return failed("QuickJS runtime unavailable");
        if (timeoutMs <= 0L) return failed("QuickJS timeout must be positive");
        try {
            Object value = runtime.evaluate(wrapScript(scriptBody, input, globalJavaScript));
            return value == null ? successNoCommit() : commit(String.valueOf(value));
        } catch (QuickJsTimedOutException e) {
            return timedOut(nonBlankMessage(e, "QuickJS execution timed out"));
        } catch (Throwable e) {
            return failed(nonBlankMessage(e, "QuickJS execution failed"));
        }
    }

    public static String wrapScript(String scriptBody) { return wrapScript(scriptBody, ""); }
    public static String wrapScript(String scriptBody, String input) { return wrapScript(scriptBody, input, ""); }
    public static boolean usesInteractiveChoiceApi(String scriptBody, String globalJs) { return containsChoiceApi(scriptBody) || containsChoiceApi(globalJs); }
    private static boolean containsChoiceApi(String s) { return s != null && (s.contains("showSingleChoice") || s.contains("showMultiChoice")); }

    public static long effectiveExecutionTimeoutMs(long requestedTimeoutMs, String scriptBody, String globalJavaScript) {
        return requestedTimeoutMs > 0L && usesInteractiveChoiceApi(scriptBody, globalJavaScript)
                ? Math.max(requestedTimeoutMs, INTERACTIVE_SCRIPT_TIMEOUT_MS) : requestedTimeoutMs;
    }

    public static String wrapScript(String scriptBody, String input, String globalJavaScript) {
        String body = scriptBody != null ? scriptBody : "", global = globalJavaScript != null ? globalJavaScript : "";
        boolean injectChoice = usesInteractiveChoiceApi(body, global);
        if (global.trim().isEmpty() && !injectChoice) return "(function(input){\n" + body + "\n})(" + jsonStringLiteral(input) + ")";
        StringBuilder wrapped = new StringBuilder("(function(){\n");
        if (injectChoice) wrapped.append(INTERACTIVE_CHOICE_JS_PRELUDE);
        if (!global.trim().isEmpty()) wrapped.append(global).append('\n');
        return wrapped.append("return (function(input){\n").append(body).append("\n})(")
                .append(jsonStringLiteral(input)).append(");\n})()").toString();
    }

    public static String selectedInputText(InputConnection inputConnection) {
        if (inputConnection == null) return "";
        try { CharSequence s = inputConnection.getSelectedText(0); return s != null ? s.toString() : ""; }
        catch (Throwable ignored) { return ""; }
    }

    public static AutoInputCapture captureScriptInput(InputConnection inputConnection, boolean autoUseAllInput) {
        if (inputConnection == null) return AutoInputCapture.EMPTY_CAPTURE;
        String selected = selectedInputText(inputConnection);
        if (!selected.isEmpty()) return new AutoInputCapture(selected, AutoInputMode.SELECTION, 0, 0);
        return autoUseAllInput ? captureAllTextIgnoreSelection(inputConnection) : AutoInputCapture.EMPTY_CAPTURE;
    }

    static AutoInputCapture captureAllTextIgnoreSelection(InputConnection inputConnection) {
        if (inputConnection == null) return AutoInputCapture.EMPTY_CAPTURE;
        try { inputConnection.finishComposingText(); } catch (Throwable ignored) {}
        try {
            ExtractedTextRequest request = new ExtractedTextRequest();
            request.hintMaxChars = MAX_AUTO_INPUT_CHARS;
            ExtractedText extracted = inputConnection.getExtractedText(request, 0);
            if (isFullExtracted(extracted)) {
                String fullText = extracted.text.toString();
                return fullText.isEmpty() ? AutoInputCapture.EMPTY_CAPTURE : new AutoInputCapture(fullText, AutoInputMode.EXTRACTED_FULL, 0, 0);
            }
        } catch (Throwable ignored) {}
        try {
            CharSequence beforeCs = inputConnection.getTextBeforeCursor(MAX_AUTO_INPUT_SURROUNDING_CHARS, 0);
            CharSequence afterCs = inputConnection.getTextAfterCursor(MAX_AUTO_INPUT_SURROUNDING_CHARS, 0);
            String before = beforeCs != null ? beforeCs.toString() : "", after = afterCs != null ? afterCs.toString() : "";
            String combined = before + after;
            return combined.isEmpty() ? AutoInputCapture.EMPTY_CAPTURE
                    : new AutoInputCapture(combined, AutoInputMode.SURROUNDING, before.length(), after.length());
        } catch (Throwable ignored) {
            return AutoInputCapture.EMPTY_CAPTURE;
        }
    }

    private static boolean isFullExtracted(ExtractedText extracted) {
        return extracted != null && extracted.text != null && extracted.partialStartOffset < 0 && extracted.startOffset == 0;
    }

    public static void commitScriptOutput(InputConnection ic, String output, AutoInputCapture capture, boolean hostMutated) {
        commitScriptOutputTrackingReplace(ic, output, capture, hostMutated);
    }

    static boolean commitScriptOutputTrackingReplace(InputConnection ic, String output, AutoInputCapture capture, boolean hostMutated) {
        return commitScriptOutputDetailed(ic, output, capture, hostMutated).fullReplaced;
    }

    static boolean isManualIncognitoActive() {
        try { return GboardManualIncognitoRuntime.applyIncognitoPredicate(false); } catch (Throwable ignored) { return false; }
    }

    static boolean isSensitiveOrIncognito(InputMethodService service) {
        if (isManualIncognitoActive()) return true;
        if (service == null) return false;
        try { return isSensitiveOrIncognitoEditor(service.getCurrentInputEditorInfo()); } catch (Throwable ignored) { return false; }
    }

    static boolean isSensitiveOrIncognitoEditor(EditorInfo info) {
        if (isManualIncognitoActive()) return true;
        if (info == null) return false;
        return (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
                || isPasswordInputType(info.inputType)
                || containsSensitiveFieldHint(info.hintText)
                || containsSensitiveFieldHint(info.fieldName)
                || containsSensitiveFieldHint(info.privateImeOptions);
    }

    private static boolean isPasswordInputType(int inputType) {
        int cls = inputType & InputType.TYPE_MASK_CLASS, var = inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT) {
            return var == InputType.TYPE_TEXT_VARIATION_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        return cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private static boolean containsSensitiveFieldHint(CharSequence value) {
        if (value == null || value.length() == 0) return false;
        String raw = value.toString(), lower = raw.toLowerCase(Locale.ROOT);
        if (lower.contains("one-time") || lower.contains("one_time") || lower.contains("onetime")
                || lower.contains("smsotpcode") || lower.contains("2faappotpcode") || lower.contains("verification code")
                || lower.contains("security code") || lower.contains("passcode") || lower.contains("password")) return true;
        int len = raw.length(), start = -1;
        for (int i = 0; i <= len; i++) {
            boolean alnum = i < len && Character.isLetterOrDigit(raw.charAt(i));
            boolean camel = alnum && start >= 0 && i > start && Character.isUpperCase(raw.charAt(i)) && Character.isLowerCase(raw.charAt(i - 1));
            if ((!alnum || camel) && start >= 0) {
                String tok = raw.substring(start, i).toLowerCase(Locale.ROOT);
                if ("otp".equals(tok) || "pin".equals(tok) || "2fa".equals(tok)
                        || "totp".equals(tok) || "cvv".equals(tok) || "cvc".equals(tok)) return true;
                start = camel ? i : -1;
            } else if (alnum && start < 0) start = i;
        }
        return false;
    }

    static boolean isSensitiveClip(ClipData clipData) {
        try {
            ClipDescription d = clipData == null ? null : clipData.getDescription();
            PersistableBundle e = d == null ? null : d.getExtras();
            return e != null && e.getBoolean(EXTRA_IS_SENSITIVE, false);
        } catch (Throwable ignored) { return false; }
    }

    static CommitOutcome commitScriptOutputDetailed(InputConnection ic, String out, AutoInputCapture cap, boolean hostMutated) {
        return commitScriptOutputDetailed(ic, out, cap, hostMutated, true);
    }

    static CommitOutcome commitScriptOutputDetailed(InputConnection inputConnection, String output,
            AutoInputCapture inputCapture, boolean hostMutatedEditor, boolean allowUndoCapture) {
        if (inputConnection == null || output == null) return new CommitOutcome(false, false, null);
        if (inputCapture == null || hostMutatedEditor || inputCapture.mode == AutoInputMode.EMPTY
                || inputCapture.mode == AutoInputMode.SELECTION || inputCapture.text.isEmpty()) {
            return fallbackCommit(inputConnection, output, allowUndoCapture && !hostMutatedEditor);
        }
        boolean batchStarted = false;
        try {
            inputConnection.beginBatchEdit();
            batchStarted = true;
            try { inputConnection.finishComposingText(); } catch (Throwable ignored) {}
            if (inputCapture.mode == AutoInputMode.EXTRACTED_FULL) {
                ExtractedTextRequest req = new ExtractedTextRequest();
                req.hintMaxChars = MAX_AUTO_INPUT_CHARS;
                ExtractedText current = inputConnection.getExtractedText(req, 0);
                if (isFullExtracted(current) && current.text.toString().equals(inputCapture.text)
                        && inputConnection.setSelection(0, current.text.length())) {
                    boolean ok = inputConnection.commitText(output, 1);
                    return new CommitOutcome(ok, ok, null);
                }
            } else if (inputCapture.mode == AutoInputMode.SURROUNDING) {
                CharSequence b = inputCapture.beforeLength > 0 ? inputConnection.getTextBeforeCursor(inputCapture.beforeLength, 0) : "";
                CharSequence a = inputCapture.afterLength > 0 ? inputConnection.getTextAfterCursor(inputCapture.afterLength, 0) : "";
                if (((b != null ? b.toString() : "") + (a != null ? a.toString() : "")).equals(inputCapture.text)) {
                    inputConnection.deleteSurroundingText(inputCapture.beforeLength, inputCapture.afterLength);
                    boolean ok = inputConnection.commitText(output, 1);
                    return new CommitOutcome(ok, ok, null);
                }
            }
            return fallbackCommit(inputConnection, output, allowUndoCapture);
        } finally {
            if (batchStarted) { try { inputConnection.endBatchEdit(); } catch (Throwable ignored) {} }
        }
    }

    private static CommitOutcome fallbackCommit(InputConnection connection, String output, boolean captureUndo) {
        GboardScriptUndoStack.PartialSnapshot snapshot = captureUndo
                ? GboardScriptUndoStack.capturePartialSnapshot(connection, selectedInputText(connection)) : null;
        return new CommitOutcome(connection.commitText(output, 1), false, snapshot);
    }

    public static Object valueFromNativeResult(QuickJsNgBridge.NativeEvalResult result) {
        if (result == null) throw new RuntimeException("QuickJS native bridge returned null");
        String err = result.errorString();
        if (result.timedOut) throw new QuickJsTimedOutException(err != null ? err : "QuickJS execution timed out");
        if (!result.success) throw new RuntimeException(err != null ? err : "QuickJS evaluation failed");
        return result.valueString();
    }

    public static final class QuickJsNgScriptRuntime implements ScriptRuntime {
        private final long timeoutMs;
        private final GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits;
        private final QuickJsNgBridge.HostEnvironment hostEnvironment;
        private final Runnable onAfterEvaluate;

        public QuickJsNgScriptRuntime(long timeoutMs) { this(timeoutMs, GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits(), null, null); }
        public QuickJsNgScriptRuntime(long timeoutMs, GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits) { this(timeoutMs, limits, null, null); }
        public QuickJsNgScriptRuntime(long timeoutMs, GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits,
                QuickJsNgBridge.HostEnvironment hostEnvironment, Runnable onAfterEvaluate) {
            this.timeoutMs = timeoutMs;
            this.limits = limits != null ? limits : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
            this.hostEnvironment = hostEnvironment;
            this.onAfterEvaluate = onAfterEvaluate;
        }

        @Override public Object evaluate(String wrappedScript) {
            QuickJsNgBridge.NativeEvalResult result = QuickJsNgBridge.nativeEvaluate(
                    wrappedScript, timeoutMs, limits.memoryLimitBytes, limits.maxStackBytes, limits.responseBodyLimitBytes, hostEnvironment);
            if (result != null && !result.timedOut && onAfterEvaluate != null) {
                try { onAfterEvaluate.run(); } catch (Throwable ignored) {}
            }
            return valueFromNativeResult(result);
        }
    }

    static boolean consumeTopRowSwipeScript(GboardTopRowSwipeRuntimeSupport.ReflectionHandles handles, Object gestureDispatcher,
            GboardTopRowSwipeRuntime.QuickJsSlotConfig config, boolean consumeMissingConfig) {
        Context context = null;
        try { context = handles != null ? handles.extractGestureDispatcherContext(gestureDispatcher) : null; } catch (Throwable ignored) {}
        if (config == null) {
            if (!consumeMissingConfig) return false;
            showOverwriteToast(context, TOAST_FAILED);
            return true;
        }
        InputMethodService ims = resolveInputMethodService(context);
        return consumePanelScript(context != null ? context : ims, ims,
                new QuickJsSlotConfig(config.rowIndex, config.scriptSource, config.timeoutMs, config.autoUseAllInput));
    }

    private static InputMethodService resolveInputMethodService(Context context) {
        InputMethodService service = GboardTopRowUi.unwrapContext(context, InputMethodService.class);
        return service != null ? service : GboardTopRowFloatingPanelRuntime.currentInputMethodService();
    }

    public static boolean consumePanelScript(Context context, InputMethodService inputMethodService, QuickJsSlotConfig config) {
        QuickJsSlotKey slotKey = null;
        try {
            if (config == null) return false;
            if (config.timeoutMs <= 0) { logWarningSafely("QuickJS slot has non-positive timeout: " + config.timeoutMs, null); showOverwriteToast(context, TOAST_FAILED); return true; }
            if (inputMethodService == null) { logWarningSafely("InputMethodService unavailable for QuickJS slot", null); showOverwriteToast(context, TOAST_FAILED); return true; }
            slotKey = new QuickJsSlotKey(config.rowIndex);
            if (!tryBeginSlotRun(slotKey)) { slotKey = null; showOverwriteToast(context, TOAST_ALREADY_RUNNING); return true; }
            InputConnection launchConnection = inputMethodService.getCurrentInputConnection();
            boolean sensitiveAtLaunch = isSensitiveOrIncognito(inputMethodService);
            AutoInputCapture inputCapture = sensitiveAtLaunch ? AutoInputCapture.EMPTY_CAPTURE : captureScriptInput(launchConnection, config.autoUseAllInput);
            GboardScriptUndoStack.PartialSnapshot partialSnap = sensitiveAtLaunch ? null
                    : GboardScriptUndoStack.capturePartialSnapshot(launchConnection, inputCapture.mode == AutoInputMode.SELECTION ? inputCapture.text : "");
            String preRunFullText = sensitiveAtLaunch ? null : (partialSnap.fullTextBefore != null
                    ? partialSnap.fullTextBefore : GboardScriptUndoStack.captureFullTextForUndo(launchConnection));
            Context lookupCtx = context != null ? context : inputMethodService;
            executeSlotScript(inputMethodService, launchConnection, slotKey, config, inputCapture, partialSnap, preRunFullText,
                    GboardTopRowSwipeSettings.readGlobalJavaScript(lookupCtx),
                    GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(lookupCtx), sensitiveAtLaunch);
            return true;
        } catch (Throwable failure) {
            finishSlotRun(slotKey);
            logWarningSafely("QuickJS slot launch failed", failure);
            try { showOverwriteToast(context != null ? context : inputMethodService, TOAST_FAILED); } catch (Throwable ignored) {}
            return true;
        }
    }

    public static void resetRuntimeStateForTests() {
        synchronized (EXECUTOR_LOCK) {
            quickJsExecutor.shutdownNow(); quickJsTimeoutExecutor.shutdownNow();
            quickJsExecutor = newExecutor(); quickJsTimeoutExecutor = newTimeoutExecutor();
        }
        RUNNING_SLOT_KEYS.clear();
        GboardScriptChoiceDialog.dismissActiveAndCancel();
        synchronized (TOAST_LOCK) { if (currentToastHandle != null) currentToastHandle.cancel(); currentToastHandle = null; }
    }

    static void cancelActiveToast() {
        postToMainThread(() -> {
            synchronized (TOAST_LOCK) {
                if (currentToastHandle != null) {
                    try { currentToastHandle.cancel(); } catch (Throwable ignored) {}
                    currentToastHandle = null;
                }
            }
        });
    }

    public static boolean tryBeginSlotRunForTests(QuickJsSlotKey slotKey) { return tryBeginSlotRun(slotKey); }
    public static void finishSlotRunForTests(QuickJsSlotKey slotKey) { finishSlotRun(slotKey); }

    public static void executeSlotScriptForTests(ScriptRuntime runtime, QuickJsSlotKey slotKey, QuickJsSlotConfig config, String input) {
        executeSlotScript(null, null, slotKey, config, new AutoInputCapture(input, AutoInputMode.SELECTION, 0, 0),
                null, null, "", runtime, null, new Object(), false);
    }

    private static void executeSlotScript(InputMethodService ims, InputConnection launchConn, QuickJsSlotKey slotKey,
            QuickJsSlotConfig config, AutoInputCapture inputCapture, GboardScriptUndoStack.PartialSnapshot partialSnap,
            String preRunFullText, String globalJs, GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits, boolean sensitiveAtLaunch) {
        long requestedTimeout = config != null ? config.timeoutMs : DEFAULT_TIMEOUT_MS;
        long effectiveTimeout = effectiveExecutionTimeoutMs(requestedTimeout, config != null ? config.scriptSource : "", globalJs);
        Object executionToken = new Object();
        ImeHostEnvironment hostEnv = new ImeHostEnvironment(ims, launchConn, requestedTimeout, effectiveTimeout,
                limits != null ? limits.storageLimitBytes : GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES,
                executionToken, sensitiveAtLaunch);
        executeSlotScript(ims, launchConn, slotKey, config, inputCapture, partialSnap, preRunFullText, globalJs,
                new QuickJsNgScriptRuntime(effectiveTimeout, limits, hostEnv, hostEnv::persistStorageIfDirty),
                hostEnv, executionToken, sensitiveAtLaunch);
    }

    static final class ImeHostEnvironment implements QuickJsNgBridge.HostEnvironment {
        private final InputMethodService imeService; private final InputConnection launchConnection;
        private final long timeoutMs, interactiveTimeoutMs; private final int defaultStorageLimitBytes;
        private final Object executionToken; private final boolean sensitiveAtLaunch;
        private final AtomicBoolean editorMutated = new AtomicBoolean(false), customToastShown = new AtomicBoolean(false), choiceCancelled = new AtomicBoolean(false);
        private volatile GboardTopRowSwipeStorage.Session storageSession;

        ImeHostEnvironment(InputMethodService imeService, InputConnection launchConnection, long timeoutMs,
                long interactiveTimeoutMs, int defaultStorageLimitBytes, Object executionToken, boolean sensitiveAtLaunch) {
            this.imeService = imeService; this.launchConnection = launchConnection; this.timeoutMs = timeoutMs;
            this.interactiveTimeoutMs = interactiveTimeoutMs; this.defaultStorageLimitBytes = defaultStorageLimitBytes;
            this.executionToken = executionToken; this.sensitiveAtLaunch = sensitiveAtLaunch;
        }

        private boolean isSensitiveOrIncognitoNow() { return sensitiveAtLaunch || isSensitiveOrIncognito(imeService); }
        boolean wasEditorMutated() { return editorMutated.get(); }
        boolean wasCustomToastShown() { return customToastShown.get(); }
        boolean wasChoiceCancelled() { return choiceCancelled.get(); }
        private boolean runBool(Callable<Boolean> task) { return runOnMainThreadSync(timeoutMs, task).booleanValue(); }

        private ClipboardManager requireClipboardManager() {
            if (imeService == null) throw new IllegalStateException("Clipboard host unavailable");
            ClipboardManager manager = imeService.getSystemService(ClipboardManager.class);
            if (manager == null) throw new IllegalStateException("ClipboardManager unavailable");
            return manager;
        }

        private InputConnection requireActiveConnection() {
            InputConnection verified = commitConnectionForResult(launchConnection, imeService != null ? imeService.getCurrentInputConnection() : null);
            if (verified == null) throw new IllegalStateException("InputConnection unavailable or changed");
            return verified;
        }

        @Override public String getClipboard() {
            return runOnMainThreadSync(timeoutMs, () -> {
                ClipData clip = requireClipboardManager().getPrimaryClip();
                if (clip == null || clip.getItemCount() == 0 || isSensitiveClip(clip)) return "";
                CharSequence text = clip.getItemAt(0).coerceToText(imeService);
                return text != null ? text.toString() : "";
            });
        }

        @Override public boolean setClipboard(String text) {
            return runBool(() -> { requireClipboardManager().setPrimaryClip(ClipData.newPlainText("Gboard", text != null ? text : "")); return Boolean.TRUE; });
        }

        @Override public String getTextBeforeCursor(int maxChars) { return readAdjacentText(maxChars, true); }
        @Override public String getTextAfterCursor(int maxChars) { return readAdjacentText(maxChars, false); }

        private String readAdjacentText(int maxChars, boolean before) {
            return runOnMainThreadSync(timeoutMs, () -> {
                if (isSensitiveOrIncognitoNow()) return "";
                InputConnection ic = requireActiveConnection();
                CharSequence v = before ? ic.getTextBeforeCursor(maxChars, 0) : ic.getTextAfterCursor(maxChars, 0);
                return v != null ? v.toString() : "";
            });
        }

        @Override public boolean deleteBeforeCursor(int count) { return deleteSurrounding(count, true); }
        @Override public boolean deleteAfterCursor(int count) { return deleteSurrounding(count, false); }

        private boolean deleteSurrounding(int count, boolean before) {
            return runBool(() -> {
                InputConnection ic = requireActiveConnection();
                boolean ok = count == 0 || (before ? ic.deleteSurroundingText(count, 0) : ic.deleteSurroundingText(0, count));
                if (ok && count > 0) editorMutated.set(true);
                return Boolean.valueOf(ok);
            });
        }

        @Override public boolean moveCursor(int offset) {
            return runBool(() -> {
                InputConnection ic = requireActiveConnection();
                if (offset == 0) return Boolean.TRUE;
                ExtractedText ext = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (ext != null && ext.text != null && ext.selectionEnd >= 0) {
                    int target = Math.max(0, Math.min(ext.text.length(), ext.selectionEnd + offset));
                    return Boolean.valueOf(ic.setSelection(target, target));
                }
                int key = offset < 0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT;
                for (int i = 0, steps = Math.min(Math.abs(offset), 256); i < steps; i++) {
                    ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
                    ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
                }
                return Boolean.TRUE;
            });
        }

        @Override public boolean commitText(String text) {
            return runBool(() -> {
                boolean ok = requireActiveConnection().commitText(text != null ? text : "", 1);
                if (ok) editorMutated.set(true);
                return Boolean.valueOf(ok);
            });
        }

        @Override public String storageGet(String key) { return ensureStorageSession().get(key); }
        @Override public void storageSet(String key, String value) { if (!isSensitiveOrIncognitoNow()) ensureStorageSession().set(key, value); }
        @Override public boolean storageRemove(String key) { return ensureStorageSession().remove(key); }
        @Override public void storageClear() { ensureStorageSession().clear(); }
        @Override public String[] storageKeys() { return ensureStorageSession().keys(); }
        @Override public int[] storageInfo() { GboardTopRowSwipeStorage.Session s = ensureStorageSession(); return new int[]{s.usedBytes(), s.limitBytes(), s.count()}; }

        @Override public boolean showToast(String message) {
            String text = imeService != null && message != null ? message.trim() : "";
            if (text.isEmpty()) return false;
            customToastShown.set(true);
            showOverwriteToast(imeService, text);
            return true;
        }

        @Override public String getEditorInfoJson() {
            return runOnMainThreadSync(timeoutMs, () -> {
                EditorInfo info = imeService != null ? imeService.getCurrentInputEditorInfo() : null;
                if (info == null) return QuickJsNgBridge.serializeEditorInfoJson("", 0, 0, false, false, "");
                return QuickJsNgBridge.serializeEditorInfoJson(info.packageName != null ? info.packageName : "", info.inputType, info.imeOptions,
                        isPasswordInputType(info.inputType), (info.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0,
                        info.hintText != null ? info.hintText.toString() : "");
            });
        }

        @Override public String getAllText() {
            return runOnMainThreadSync(timeoutMs, () -> isSensitiveOrIncognitoNow() ? "" : captureAllTextIgnoreSelection(requireActiveConnection()).text);
        }

        @Override public boolean replaceAllText(String text) {
            return runBool(() -> {
                if (isSensitiveOrIncognitoNow()) return Boolean.FALSE;
                InputConnection ic = requireActiveConnection();
                String safe = text != null ? text : "";
                AutoInputCapture cap = captureAllTextIgnoreSelection(ic);
                if (cap.mode == AutoInputMode.EMPTY) {
                    boolean ok = ic.commitText(safe, 1);
                    if (ok) editorMutated.set(true);
                    return Boolean.valueOf(ok);
                }
                commitScriptOutput(ic, safe, cap, false);
                editorMutated.set(true);
                return Boolean.TRUE;
            });
        }

        @Override public boolean performEditorAction(int actionId) {
            return runBool(() -> {
                InputConnection ic = requireActiveConnection();
                int eff = actionId;
                if (eff < 0) {
                    EditorInfo info = imeService != null ? imeService.getCurrentInputEditorInfo() : null;
                    int imeAction = info != null ? (info.imeOptions & EditorInfo.IME_MASK_ACTION) : EditorInfo.IME_ACTION_NONE;
                    eff = (imeAction == EditorInfo.IME_ACTION_NONE || imeAction == EditorInfo.IME_ACTION_UNSPECIFIED) ? EditorInfo.IME_ACTION_DONE : imeAction;
                }
                boolean ok = ic.performEditorAction(eff);
                if (ok) editorMutated.set(true);
                return Boolean.valueOf(ok);
            });
        }

        @Override public boolean selectAll() {
            return runBool(() -> {
                InputConnection ic = requireActiveConnection();
                if (ic.performContextMenuAction(android.R.id.selectAll)) return Boolean.TRUE;
                ExtractedTextRequest req = new ExtractedTextRequest();
                req.hintMaxChars = MAX_AUTO_INPUT_CHARS;
                ExtractedText ext = ic.getExtractedText(req, 0);
                return Boolean.valueOf(ext != null && ext.text != null && ext.partialStartOffset < 0 && ic.setSelection(0, ext.text.length()));
            });
        }

        @Override public boolean openUrl(String url) {
            return runBool(() -> {
                if (imeService == null) throw new IllegalStateException("openUrl host unavailable");
                QuickJsNgBridge.validateExternalUrl(url);
                imeService.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return Boolean.TRUE;
            });
        }

        @Override public String showSingleChoice(String title, String[] options, int defaultIndex) {
            String res = GboardScriptChoiceDialog.showSingleChoiceSync(imeService, title, options, defaultIndex,
                    Math.min(interactiveTimeoutMs, GboardScriptChoiceDialog.DEFAULT_WAIT_MS), executionToken);
            if (res == null) choiceCancelled.set(true);
            return res;
        }

        @Override public String[] showMultiChoice(String title, String[] options, int[] defaultSelectedIndices) {
            String[] res = GboardScriptChoiceDialog.showMultiChoiceSync(imeService, title, options, defaultSelectedIndices,
                    Math.min(interactiveTimeoutMs, GboardScriptChoiceDialog.DEFAULT_WAIT_MS), executionToken);
            if (res == null) choiceCancelled.set(true);
            return res;
        }

        void persistStorageIfDirty() {
            GboardTopRowSwipeStorage.Session s = !isSensitiveOrIncognitoNow() ? storageSession : null;
            if (s != null && s.isDirty() && imeService != null) {
                try { GboardTopRowSwipeSettings.writeJavaScriptStorageJson(imeService, s.toJson()); } catch (Throwable ignored) {}
            }
        }

        private GboardTopRowSwipeStorage.Session ensureStorageSession() {
            GboardTopRowSwipeStorage.Session current = storageSession;
            if (current != null) return current;
            synchronized (this) {
                if (storageSession != null) return storageSession;
                String json = "{}";
                int limit = defaultStorageLimitBytes;
                if (imeService != null) {
                    try {
                        json = GboardTopRowSwipeSettings.readJavaScriptStorageJson(imeService);
                        limit = GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(imeService).storageLimitBytes;
                    } catch (Throwable ignored) {}
                }
                return (storageSession = new GboardTopRowSwipeStorage.Session(json, limit));
            }
        }
    }

    private static <T> T runOnMainThreadSync(long timeoutMs, Callable<T> task) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try { return task.call(); }
            catch (RuntimeException e) { throw e; }
            catch (Throwable t) { throw new IllegalStateException(t.getMessage(), t); }
        }
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<T> resultRef = new AtomicReference<>();
        AtomicReference<Throwable> errorRef = new AtomicReference<>();
        new Handler(Looper.getMainLooper()).post(() -> {
            try { resultRef.set(task.call()); } catch (Throwable t) { errorRef.set(t); } finally { latch.countDown(); }
        });
        try {
            if (!latch.await(Math.max(250L, Math.min(timeoutMs, 3_000L)), TimeUnit.MILLISECONDS)) {
                throw new IllegalStateException("Host UI call timed out");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Host UI call interrupted", interrupted);
        }
        Throwable failure = errorRef.get();
        if (failure != null) {
            if (failure instanceof RuntimeException r) throw r;
            throw new IllegalStateException(failure.getMessage(), failure);
        }
        return resultRef.get();
    }

    private static void executeSlotScript(InputMethodService inputMethodService, InputConnection launchInputConnection,
            QuickJsSlotKey slotKey, QuickJsSlotConfig config, AutoInputCapture inputCapture,
            GboardScriptUndoStack.PartialSnapshot partialUndoSnapshot, String preRunFullText, String globalJavaScript,
            ScriptRuntime runtime, ImeHostEnvironment hostEnvironment, Object executionToken, boolean sensitiveAtLaunch) {
        AutoInputCapture safeCapture = inputCapture != null ? inputCapture : AutoInputCapture.EMPTY_CAPTURE;
        String input = sensitiveAtLaunch ? "" : safeCapture.text;
        showOverwriteToast(inputMethodService, TOAST_RUNNING);
        if (config == null || runtime == null || config.timeoutMs <= 0) {
            String msg = config == null ? "QuickJS slot config unavailable" : (runtime == null ? "QuickJS runtime unavailable" : "QuickJS timeout must be positive");
            finishSlotScript(inputMethodService, launchInputConnection, slotKey, failed(msg), safeCapture, partialUndoSnapshot, preRunFullText, hostEnvironment, sensitiveAtLaunch);
            return;
        }
        long effectiveTimeoutMs = effectiveExecutionTimeoutMs(config.timeoutMs, config.scriptSource, globalJavaScript);
        Object scopeToken = executionToken != null ? executionToken : new Object();
        AtomicBoolean completed = new AtomicBoolean(false);
        AtomicReference<Thread> workerThreadRef = new AtomicReference<>();
        AtomicReference<Future<?>> workerFutureRef = new AtomicReference<>();
        AtomicReference<ScheduledFuture<?>> timeoutFutureRef = new AtomicReference<>();
        try {
            workerFutureRef.set(executor().submit(() -> {
                Thread workerThread = Thread.currentThread();
                workerThreadRef.set(workerThread);
                QuickJsNgBridge.beginExecutionScope(scopeToken);
                try {
                    EvaluationResult res = evaluateScriptOnCurrentThread(runtime, config.scriptSource, input, effectiveTimeoutMs, globalJavaScript);
                    ScheduledFuture<?> tf = timeoutFutureRef.get();
                    if (tf != null) tf.cancel(false);
                    completeSlotScript(inputMethodService, launchInputConnection, slotKey, res, safeCapture, partialUndoSnapshot, preRunFullText, hostEnvironment, completed, sensitiveAtLaunch);
                } finally {
                    QuickJsNgBridge.endExecutionScope(scopeToken);
                    workerThreadRef.compareAndSet(workerThread, null);
                }
            }));
        } catch (Throwable e) {
            String msg = e instanceof RejectedExecutionException ? "QuickJS executor unavailable" : nonBlankMessage(e, "QuickJS execution failed");
            finishSlotScript(inputMethodService, launchInputConnection, slotKey, failed(msg), safeCapture, partialUndoSnapshot, preRunFullText, hostEnvironment, sensitiveAtLaunch);
            return;
        }
        try {
            ScheduledFuture<?> timeoutFuture = timeoutExecutor().schedule(() -> {
                if (completed.compareAndSet(false, true)) {
                    abortActiveScript(executionToken, scopeToken, workerFutureRef.get(), workerThreadRef.get());
                    if (!postToMainThread(() -> finishSlotScript(inputMethodService, launchInputConnection, slotKey,
                            timedOut("QuickJS execution timed out"), safeCapture, partialUndoSnapshot, preRunFullText, hostEnvironment, sensitiveAtLaunch))) {
                        finishSlotRun(slotKey);
                    }
                }
            }, effectiveTimeoutMs + FUTURE_TIMEOUT_GRACE_MS, TimeUnit.MILLISECONDS);
            timeoutFutureRef.set(timeoutFuture);
            if (completed.get()) timeoutFuture.cancel(false);
        } catch (Throwable e) {
            if (completed.compareAndSet(false, true)) {
                abortActiveScript(executionToken, scopeToken, workerFutureRef.get(), workerThreadRef.get());
                String fallback = e instanceof RejectedExecutionException ? "QuickJS timeout guard unavailable" : "QuickJS timeout guard failed";
                finishSlotScript(inputMethodService, launchInputConnection, slotKey, failed(nonBlankMessage(e, fallback)), safeCapture, partialUndoSnapshot, preRunFullText, hostEnvironment, sensitiveAtLaunch);
            }
        }
    }

    private static void abortActiveScript(Object executionToken, Object scopeToken, Future<?> workerFuture, Thread workerThread) {
        GboardScriptChoiceDialog.dismissIfOwner(executionToken);
        if (workerFuture != null) workerFuture.cancel(true);
        QuickJsNgBridge.cancelActiveIoForThread(workerThread, scopeToken);
    }

    private static void completeSlotScript(InputMethodService ims, InputConnection launchConnection, QuickJsSlotKey slotKey,
            EvaluationResult result, AutoInputCapture inputCapture, GboardScriptUndoStack.PartialSnapshot partialUndoSnapshot,
            String preRunFullText, ImeHostEnvironment hostEnvironment, AtomicBoolean completed, boolean sensitiveAtLaunch) {
        if (completed.compareAndSet(false, true) && !postToMainThread(() -> finishSlotScript(
                ims, launchConnection, slotKey, result, inputCapture, partialUndoSnapshot, preRunFullText, hostEnvironment, sensitiveAtLaunch))) {
            finishSlotRun(slotKey);
        }
    }

    private static void finishSlotScript(InputMethodService inputMethodService, InputConnection launchInputConnection,
            QuickJsSlotKey slotKey, EvaluationResult result, AutoInputCapture inputCapture,
            GboardScriptUndoStack.PartialSnapshot partialUndoSnapshot, String preRunFullText, ImeHostEnvironment hostEnvironment, boolean sensitiveAtLaunch) {
        try {
            boolean sensitiveNow = sensitiveAtLaunch || isSensitiveOrIncognito(inputMethodService);
            EvaluationResult safeResult = result != null ? result : failed("QuickJS execution returned no result");
            boolean commitFailed = false, fullReplaced = false;
            boolean mutatedByHost = hostEnvironment != null && hostEnvironment.wasEditorMutated();
            InputConnection committedConnection = null;
            GboardScriptUndoStack.PartialSnapshot effectivePartial = sensitiveNow ? null : partialUndoSnapshot;
            if (safeResult.shouldCommit && safeResult.committedText != null) {
                InputConnection currentConnection = inputMethodService != null ? inputMethodService.getCurrentInputConnection() : null;
                InputConnection ic = commitConnectionForResult(launchInputConnection, currentConnection);
                if (ic == null) {
                    commitFailed = true;
                    logWarningSafely(launchInputConnection == null || currentConnection == null
                            ? "InputConnection unavailable for QuickJS top-row slot" : "InputConnection changed before QuickJS top-row slot finished", null);
                } else {
                    try {
                        CommitOutcome outcome = commitScriptOutputDetailed(ic, safeResult.committedText, inputCapture, mutatedByHost, !sensitiveNow);
                        if (!outcome.committed) commitFailed = true;
                        else {
                            fullReplaced = outcome.fullReplaced;
                            if (!sensitiveNow && outcome.partialSnapshot != null) effectivePartial = outcome.partialSnapshot;
                            committedConnection = ic;
                        }
                    } catch (Throwable t) {
                        commitFailed = true;
                        logWarningSafely("Failed to commit QuickJS top-row slot result", t);
                    }
                }
            }
            boolean succeeded = !commitFailed && safeResult.success && !safeResult.timedOut && safeResult.errorMessage == null;
            if (succeeded && inputMethodService != null && !sensitiveNow) {
                recordUndoEntry(inputMethodService, launchInputConnection, mutatedByHost, preRunFullText,
                        committedConnection, fullReplaced, inputCapture, effectivePartial, safeResult);
            }
            if (safeResult.timedOut) logWarningSafely("QuickJS top-row slot timed out: " + safeResult.errorMessage, null);
            else if (!safeResult.success || safeResult.errorMessage != null) logWarningSafely("QuickJS top-row slot execution failed: " + safeResult.errorMessage, null);
            boolean suppressToast = succeeded && hostEnvironment != null
                    && (hostEnvironment.wasCustomToastShown() || (!safeResult.shouldCommit && hostEnvironment.wasChoiceCancelled()));
            if (!suppressToast) showOverwriteToast(inputMethodService, completionToastMessage(safeResult, commitFailed));
        } catch (Throwable failure) {
            logWarningSafely("QuickJS slot completion failed", failure);
        } finally {
            finishSlotRun(slotKey);
        }
    }

    private static void recordUndoEntry(InputMethodService ims, InputConnection launchConnection, boolean mutatedByHost,
            String preRunFullText, InputConnection committedConnection, boolean fullReplaced, AutoInputCapture inputCapture,
            GboardScriptUndoStack.PartialSnapshot effectivePartial, EvaluationResult safeResult) {
        try {
            if (mutatedByHost) {
                InputConnection active = commitConnectionForResult(launchConnection, ims.getCurrentInputConnection());
                String postRun = active != null && preRunFullText != null ? GboardScriptUndoStack.captureFullTextForUndo(active) : null;
                if (postRun != null) GboardScriptUndoStack.recordFullReplace(ims, preRunFullText, postRun);
            } else if (committedConnection != null && safeResult.committedText != null) {
                if (fullReplaced && inputCapture != null) {
                    GboardScriptUndoStack.recordFullReplace(ims, inputCapture.text, safeResult.committedText);
                } else if (effectivePartial != null) {
                    String actualFullAfter = effectivePartial.fullTextBefore != null && effectivePartial.startOffset < 0
                            ? GboardScriptUndoStack.captureFullTextForUndo(committedConnection) : null;
                    GboardScriptUndoStack.recordPartialReplace(ims, effectivePartial, safeResult.committedText, actualFullAfter);
                }
            }
        } catch (Throwable failure) {
            logWarningSafely("Failed to record QuickJS script undo entry", failure);
        }
    }

    public static String completionToastMessage(EvaluationResult result, boolean commitFailed) {
        if (commitFailed) return TOAST_FAILED;
        EvaluationResult safe = result != null ? result : failed("QuickJS execution returned no result");
        if (safe.timedOut) return TOAST_TIMED_OUT;
        return !safe.success || safe.errorMessage != null ? TOAST_FAILED : TOAST_FINISHED;
    }

    public static InputConnection commitConnectionForResult(InputConnection launchConnection, InputConnection currentConnection) {
        return launchConnection != null && launchConnection == currentConnection ? launchConnection : null;
    }

    private static boolean tryBeginSlotRun(QuickJsSlotKey slotKey) { return slotKey != null && RUNNING_SLOT_KEYS.putIfAbsent(slotKey, Boolean.TRUE) == null; }
    private static void finishSlotRun(QuickJsSlotKey slotKey) { if (slotKey != null) RUNNING_SLOT_KEYS.remove(slotKey); }
    private static EvaluationResult commit(String text) { return new EvaluationResult(true, false, true, text, null); }
    private static EvaluationResult successNoCommit() { return new EvaluationResult(true, false, false, null, null); }
    private static EvaluationResult failed(String msg) { return new EvaluationResult(false, false, false, null, msg); }
    private static EvaluationResult timedOut(String msg) { return new EvaluationResult(false, true, false, null, msg); }

    private static ExecutorService executor() {
        synchronized (EXECUTOR_LOCK) { if (quickJsExecutor.isShutdown() || quickJsExecutor.isTerminated()) quickJsExecutor = newExecutor(); return quickJsExecutor; }
    }

    private static ScheduledExecutorService timeoutExecutor() {
        synchronized (EXECUTOR_LOCK) { if (quickJsTimeoutExecutor.isShutdown() || quickJsTimeoutExecutor.isTerminated()) quickJsTimeoutExecutor = newTimeoutExecutor(); return quickJsTimeoutExecutor; }
    }

    private static ThreadFactory daemonThreadFactory(String prefix) {
        return r -> { Thread t = new Thread(r, prefix + THREAD_COUNT.incrementAndGet()); t.setDaemon(true); return t; };
    }

    private static ExecutorService newExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(0, QUICK_JS_EXECUTOR_MAX_THREADS, QUICK_JS_EXECUTOR_KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS, new SynchronousQueue<>(), daemonThreadFactory("gboardpatches-quickjs-"), new ThreadPoolExecutor.AbortPolicy());
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    private static ScheduledExecutorService newTimeoutExecutor() {
        ScheduledThreadPoolExecutor exec = new ScheduledThreadPoolExecutor(1, daemonThreadFactory("gboardpatches-quickjs-timeout-"));
        exec.setRemoveOnCancelPolicy(true);
        exec.setKeepAliveTime(QUICK_JS_EXECUTOR_KEEP_ALIVE_SECONDS, TimeUnit.SECONDS);
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    private static String nonBlankMessage(Throwable t, String fallback) {
        return t == null || t.getMessage() == null || t.getMessage().trim().isEmpty() ? fallback : t.getMessage();
    }

    private static String jsonStringLiteral(String value) {
        String safe = value != null ? value : "";
        StringBuilder sb = new StringBuilder(safe.length() + 2).append('"');
        GboardTopRowSwipeStorage.appendEscapedJson(sb, safe);
        return sb.append('"').toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029");
    }

    private static void showOverwriteToast(Context context, String message) {
        if (context != null && message != null) postToMainThread(() -> showOverwriteToastNow(new AndroidToastPresenter(), context, message));
    }

    public static void showOverwriteToastForTests(ToastPresenter presenter, String message) { showOverwriteToastNow(presenter, null, message); }

    private static void showOverwriteToastNow(ToastPresenter presenter, Object context, String message) {
        if (presenter == null || message == null) return;
        synchronized (TOAST_LOCK) {
            if (currentToastHandle != null) {
                try { currentToastHandle.cancel(); } catch (Throwable ignored) {}
                currentToastHandle = null;
            }
            try {
                currentToastHandle = presenter.make(context, message);
                if (currentToastHandle != null) currentToastHandle.show();
            } catch (Throwable ignored) {
                currentToastHandle = null;
            }
        }
    }

    private static final class AndroidToastPresenter implements ToastPresenter {
        @Override public ToastHandle make(Object rawContext, String message) {
            if (!(rawContext instanceof Context context)) return null;
            ToastHandle imeOverlay = makeImeOverlayToast(context, message);
            return imeOverlay != null ? imeOverlay : makeSystemToast(context, message);
        }
    }

    private static ToastHandle makeImeOverlayToast(Context context, String message) {
        try {
            InputMethodService ims = GboardTopRowUi.unwrapContext(context, InputMethodService.class);
            View decor = ims != null && ims.getWindow() != null && ims.getWindow().getWindow() != null
                    ? ims.getWindow().getWindow().getDecorView() : null;
            if (!(decor instanceof FrameLayout host)) return null;
            Context viewCtx = decor.getContext() != null ? decor.getContext() : context;
            TextView tv = new TextView(viewCtx);
            tv.setTag(TOAST_OVERLAY_TAG); tv.setText(message); tv.setTextColor(Color.WHITE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); tv.setGravity(Gravity.CENTER);
            int padH = dp(viewCtx, 16), padV = dp(viewCtx, 9);
            tv.setPadding(padH, padV, padH, padV);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xDD222222); bg.setCornerRadius(dp(viewCtx, 18));
            tv.setBackground(bg); tv.setElevation(dp(viewCtx, 8));
            return new ImeOverlayToastHandle(host, tv, buildImeOverlayLayoutParams(viewCtx));
        } catch (Throwable ignored) { return null; }
    }

    private static ToastHandle makeSystemToast(Context context, String message) {
        try {
            Toast toast = Toast.makeText(context, message, Toast.LENGTH_SHORT);
            try { toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, dp(context, 72)); } catch (Throwable ignored) {}
            return new SystemToastHandle(toast);
        } catch (Throwable ignored) { return null; }
    }

    private static FrameLayout.LayoutParams buildImeOverlayLayoutParams(Context context) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = dp(context, TOAST_OVERLAY_BOTTOM_MARGIN_DP);
        return params;
    }

    public static FrameLayout.LayoutParams buildImeOverlayLayoutParamsForTests() { return buildImeOverlayLayoutParams(null); }

    private static int dp(Context context, int value) {
        float density = context != null && context.getResources() != null ? context.getResources().getDisplayMetrics().density : 1f;
        return Math.round(value * density);
    }

    private static final class ImeOverlayToastHandle implements ToastHandle {
        private final FrameLayout host; private final TextView toastView; private final FrameLayout.LayoutParams layoutParams;
        private final Handler handler = mainHandler(); private final AtomicBoolean cancelled = new AtomicBoolean(false); private volatile Runnable removal;

        ImeOverlayToastHandle(FrameLayout host, TextView toastView, FrameLayout.LayoutParams layoutParams) {
            this.host = host; this.toastView = toastView; this.layoutParams = layoutParams;
        }

        @Override public void cancel() {
            if (!cancelled.compareAndSet(false, true)) return;
            Runnable pending = removal; removal = null;
            if (pending != null) handler.removeCallbacks(pending);
            synchronized (TOAST_LOCK) { if (currentToastHandle == this) currentToastHandle = null; }
            try { if (toastView.getParent() instanceof ViewGroup parent) parent.removeView(toastView); } catch (Throwable ignored) {}
        }

        @Override public void show() {
            if (cancelled.get()) return;
            for (int i = host.getChildCount() - 1; i >= 0; i--) {
                View c = host.getChildAt(i);
                if (c != null && TOAST_OVERLAY_TAG.equals(c.getTag())) host.removeViewAt(i);
            }
            host.addView(toastView, layoutParams);
            Runnable task = this::cancel; removal = task;
            handler.postDelayed(task, TOAST_OVERLAY_DURATION_MS);
        }
    }

    private static final class SystemToastHandle implements ToastHandle {
        private final Toast toast;
        SystemToastHandle(Toast toast) { this.toast = toast; }
        @Override public void cancel() { if (toast != null) toast.cancel(); }
        @Override public void show() { if (toast != null) toast.show(); }
    }

    private static Handler mainHandler() {
        if (cachedMainHandler != null) return cachedMainHandler;
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper != null) return (cachedMainHandler = new Handler(mainLooper));
        return new Handler(Looper.myLooper());
    }

    private static boolean postToMainThread(Runnable runnable) {
        if (runnable == null) return false;
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null || Looper.myLooper() == mainLooper) { runnable.run(); return true; }
            return mainHandler().post(runnable);
        } catch (Throwable ignored) { return false; }
    }

    private static void logWarningSafely(String message, Throwable failure) {
        try { if (failure != null) Log.w(LOG_TAG, message, failure); else Log.w(LOG_TAG, message); } catch (Throwable ignored) {}
    }
}
