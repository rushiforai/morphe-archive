package dev.zioyre.ramblercustomendpoint;

import android.Manifest;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import dev.zioyre.ramblercustomendpoint.audio.AudioRecordSource;
import dev.zioyre.ramblercustomendpoint.audio.PcmSource;
import dev.zioyre.ramblercustomendpoint.bridge.DictionarySource;
import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;
import dev.zioyre.ramblercustomendpoint.protocol.DictationContext;
import dev.zioyre.ramblercustomendpoint.protocol.InputTypes;
import dev.zioyre.ramblercustomendpoint.protocol.StartMessageBuilder;
import dev.zioyre.ramblercustomendpoint.session.DictationSession;
import dev.zioyre.ramblercustomendpoint.session.SessionController;
import dev.zioyre.ramblercustomendpoint.text.EditorBridge;
import dev.zioyre.ramblercustomendpoint.ui.DictationFeedback;
import dev.zioyre.ramblercustomendpoint.ui.NativeFeedback;
import dev.zioyre.ramblercustomendpoint.ui.NativeRamblerUi;
import dev.zioyre.ramblercustomendpoint.ui.OverlayFeedback;
import dev.zioyre.ramblercustomendpoint.ui.StatusOverlay;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;

import org.json.JSONObject;

/**
 * Static entry points invoked from smali hooks injected into Gboard's
 * {@code AgenticDictationExtension}. Every entry point is exception-safe: a bug here can never
 * crash Gboard, and with the custom endpoint OFF every hook returns immediately so stock
 * Gboard / GboardWu / Rambler Enhancements behavior is untouched.
 */
public final class CustomEndpointRuntime {
    static final String TAG = "RamblerCustomEndpoint";
    public static final int CONTEXT_CHARS = 1000;

    /** Test seam: microphone + callback thread + settings source. */
    public interface Environment {
        PcmSource newPcmSource();

        Executor callbackExecutor();

        boolean hasRecordAudioPermission(Context context);
    }

    private static final Environment DEFAULT_ENV = new Environment() {
        private final Handler main = new Handler(Looper.getMainLooper());

        @Override
        public PcmSource newPcmSource() {
            return new AudioRecordSource();
        }

        @Override
        public Executor callbackExecutor() {
            return main::post;
        }

        @Override
        public boolean hasRecordAudioPermission(Context context) {
            return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        }
    };

    private static volatile Environment env = DEFAULT_ENV;
    private static volatile WeakReference<Object> extensionRef = new WeakReference<>(null);
    private static volatile WeakReference<InputMethodService> imeRef = new WeakReference<>(null);
    private static volatile EditorInfo activeEditorInfo;
    private static volatile Context appContext;
    private static DictationSession activeSession;
    private static SessionController activeController;
    private static StatusOverlay overlay;
    private static Context overlayHost;
    private static volatile NativeFeedback.Toaster toasterOverride;
    private static volatile NativeFeedback.ErrorBanner bannerOverride;
    private static volatile boolean nativeUiDisabledForTesting;
    /** One-shot main-thread bypass so opt-in fallback can invoke stock {@code fhv.C()} cleanly. */
    private static final ThreadLocal<Boolean> bypassInterceptForFallback = new ThreadLocal<>();
    /** Bumped whenever a different text field is activated. */
    private static volatile int fieldGeneration;
    /** False between {@code onDeactivate} and the next {@code onActivate}. */
    private static volatile boolean fieldActive = true;
    private static volatile long[] retryDelaysOverride;
    private static volatile KeepScreenOnObserver keepScreenOnObserver;
    private static volatile ClipboardSink clipboardOverride;
    private static WeakReference<Window> keepScreenOnWindow = new WeakReference<>(null);

    /** Test seam: observes keep-screen-on changes (true = flag added, false = cleared). */
    public interface KeepScreenOnObserver {
        void onKeepScreenOn(boolean on);
    }

    /** Test seam: replaces the system clipboard. */
    public interface ClipboardSink {
        boolean copy(String text);
    }

    private CustomEndpointRuntime() {
    }

    public static void setEnvironmentForTesting(Environment testEnv) {
        env = testEnv == null ? DEFAULT_ENV : testEnv;
    }

    /** Test seam: capture native-UI Toast messages. */
    public static void setToasterForTesting(NativeFeedback.Toaster toaster) {
        toasterOverride = toaster;
    }

    /** Test seam: capture in-keyboard error / notice banners. */
    public static void setBannerForTesting(NativeFeedback.ErrorBanner banner) {
        bannerOverride = banner;
    }

    /** Test seam: behave as if this Gboard build had no native Rambler UI bindings. */
    public static void setNativeUiDisabledForTesting(boolean disabled) {
        nativeUiDisabledForTesting = disabled;
    }

    /** Test seam: retry back-off for new sessions ({@code null} = production 1 s / 2 s / 4 s). */
    public static void setRetryDelaysForTesting(long[] delaysMs) {
        retryDelaysOverride = delaysMs;
    }

    public static void setKeepScreenOnObserverForTesting(KeepScreenOnObserver observer) {
        keepScreenOnObserver = observer;
    }

    public static void setClipboardForTesting(ClipboardSink sink) {
        clipboardOverride = sink;
    }

    public static synchronized void resetForTesting() {
        if (activeSession != null) {
            activeSession.cancel();
        }
        setKeepScreenOn(null, false);
        fieldGeneration = 0;
        fieldActive = true;
        retryDelaysOverride = null;
        keepScreenOnObserver = null;
        clipboardOverride = null;
        activeSession = null;
        activeController = null;
        overlay = null;
        overlayHost = null;
        activeEditorInfo = null;
        appContext = null;
        extensionRef = new WeakReference<>(null);
        imeRef = new WeakReference<>(null);
        toasterOverride = null;
        bannerOverride = null;
        nativeUiDisabledForTesting = false;
        NativeRamblerUi.resetForTesting();
    }

    // --- Hook: LatinIME.<init>()V (before return-void) ---------------------------------------

    public static void onImeCreated(InputMethodService ime) {
        try {
            if (ime != null) {
                imeRef = new WeakReference<>(ime);
                Context app = ime.getApplicationContext();
                if (app != null) {
                    appContext = app;
                }
            }
        } catch (Throwable t) {
            logWarning("onImeCreated failed", t);
        }
    }

    public static synchronized DictationSession activeSessionForTesting() {
        return activeSession;
    }

    public static synchronized SessionController activeControllerForTesting() {
        return activeController;
    }

    // --- Hook: AgenticDictationExtension.onActivateInternal(EditorInfo) (index 0) ------------

    public static void onActivate(Object agenticExtension, EditorInfo editorInfo) {
        try {
            if (agenticExtension != null) {
                extensionRef = new WeakReference<>(agenticExtension);
                Context ctx = hostContext(agenticExtension);
                if (ctx != null) {
                    Context app = ctx.getApplicationContext();
                    appContext = app != null ? app : ctx;
                }
            }
            EditorInfo previous = activeEditorInfo;
            activeEditorInfo = editorInfo;
            if (fieldChanged(previous, editorInfo)) {
                fieldGeneration++;
                finishActive(); // Listening → stop and transcribe; processing → let it finish.
            }
            fieldActive = true;
        } catch (Throwable t) {
            logWarning("onActivate failed", t);
        }
    }

    // --- Hook: AgenticDictationExtension.onDeactivate() (index 0) ----------------------------

    public static void onDeactivate(Object agenticExtension) {
        try {
            fieldActive = false;
            // Keyboard closed: finish (not cancel) the dictation. A listening session stops and is
            // transcribed; a processing one finishes. If the field is gone by the time the final
            // arrives, the text goes to the clipboard instead.
            finishActive();
        } catch (Throwable t) {
            logWarning("onDeactivate failed", t);
        }
    }

    // --- Hook: AgenticDictationExtension.abortVoiceSession() x()V (index 0) -----------------

    /**
     * Called first thing in {@code abortVoiceSession}, which the native Rambler header's Close
     * button runs. When a custom-endpoint session is active it is cancelled (microphone and
     * socket are released off the main thread) and {@code true} skips Google's abort path
     * entirely. Otherwise returns {@code false} and stock Rambler handles its own session.
     */
    public static boolean onAbortVoiceSession(Object agenticExtension) {
        try {
            DictationSession s;
            synchronized (CustomEndpointRuntime.class) {
                s = activeSession;
            }
            if (s == null || s.isTerminal()) {
                return false;
            }
            s.cancel();
            return true;
        } catch (Throwable t) {
            logWarning("onAbortVoiceSession failed", t);
            return false;
        }
    }

    // --- Hook: AgenticDictationExtension trigger C()Z (index 0) ------------------------------

    /**
     * Called first thing in the Rambler trigger ({@code maybeShowOnboardingOrEduAndProceed}),
     * which both the Rambler mic key and Rambler Enhancements' Spacebar long-press invoke.
     *
     * @return {@code false} to run the stock Google Rambler flow untouched; {@code true} when this
     *         patch handled the tap (start/stop/cancel of a custom-endpoint dictation), in which case
     *         Google's Rambler stack never runs and no audio or context reaches Google.
     */
    public static boolean interceptTrigger(Object agenticExtension) {
        if (Boolean.TRUE.equals(bypassInterceptForFallback.get())) {
            return false; // Intentional opt-in handoff to stock Google Rambler.
        }
        boolean enabled = false;
        try {
            synchronized (CustomEndpointRuntime.class) {
                if (activeSession != null && !activeSession.isTerminal()) {
                    enabled = true; // Active custom session: never fall through to Google on error.
                    DictationSession.State s = activeSession.state();
                    if (s != DictationSession.State.PROCESSING) {
                        activeSession.stop();
                    }
                    // PROCESSING (e.g. right after silence auto-stop): the session is already
                    // finishing, so a tap is a no-op. Only the header's Close (✕) cancels.
                    return true;
                }
            }
            if (agenticExtension != null) {
                extensionRef = new WeakReference<>(agenticExtension);
            }
            Context host = hostContext(agenticExtension);
            InputMethodService ime = resolveIme(host);
            Context uiHost = ime != null ? ime : (host != null ? host : appContext);
            Context ctx = host != null ? host : (ime != null ? ime : appContext);
            if (ctx != null && appContext == null) {
                Context app = ctx.getApplicationContext();
                appContext = app != null ? app : ctx;
            }
            CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.read(ctx);
            enabled = settings.enabled;
            if (!enabled) {
                return false; // Google Rambler (default): stock path, zero interference.
            }
            NativeRamblerUi nativeUi = nativeUiDisabledForTesting
                    ? null : NativeRamblerUi.bind(agenticExtension);
            if (isStockRamblerBusy(agenticExtension)) {
                if (nativeUi != null && NativeRamblerUi.isOurLeftover(agenticExtension)) {
                    // Our own header was left non-idle (no Google session): reset and go on.
                    nativeUi.setState(NativeRamblerUi.IDLING);
                } else {
                    // A Google Rambler session started before the toggle flipped: let stock stop it.
                    return false;
                }
            }
            DictationFeedback ui = feedbackFor(nativeUi, uiHost, ctx, settings);
            EndpointUrl endpoint = EndpointUrl.parseOrNull(settings.url);
            if (endpoint == null) {
                String msg = "Set a valid ws:// or wss:// gateway URL in Custom Endpoint settings";
                if (settings.fallbackToGoogle) {
                    CustomEndpointSettings.recordLastError(ctx, "Fell back to Google Rambler: " + msg);
                    notifyFallbackToast(ctx != null ? ctx : uiHost);
                    return false; // Opt-in fallback: let stock Google Rambler handle this tap.
                }
                CustomEndpointSettings.recordLastError(ctx, msg);
                ui.error(msg);
                return true; // Default privacy: never fall back to Google silently.
            }
            if (ctx == null || !env.hasRecordAudioPermission(ctx)) {
                String msg = "Microphone permission is not granted to Gboard";
                CustomEndpointSettings.recordLastError(ctx, msg);
                ui.error(msg);
                return true;
            }
            startSession(agenticExtension, uiHost, ctx, settings, endpoint, ui);
            return true;
        } catch (Throwable t) {
            logWarning("interceptTrigger failed", t);
            // Fail closed when the user opted into the custom endpoint (privacy), open otherwise.
            return enabled;
        }
    }

    private static InputMethodService resolveIme(Context host) {
        Context cursor = host;
        while (cursor != null) {
            if (cursor instanceof InputMethodService) {
                return (InputMethodService) cursor;
            }
            cursor = cursor instanceof ContextWrapper ? ((ContextWrapper) cursor).getBaseContext() : null;
        }
        return imeRef.get();
    }

    private static void startSession(Object ext, Context host, Context ctx,
            CustomEndpointSettings.Snapshot settings, EndpointUrl endpoint, DictationFeedback ui) {
        final InputMethodService ime = resolveIme(host);
        final Context editorHost = ime != null ? ime : host;
        EditorBridge editor = EditorBridge.forExtension(ext, editorHost);
        EditorInfo info = activeEditorInfo;
        if (info == null && editor != null) {
            info = editor.editorInfo();
        }
        boolean sensitive = InputTypes.isSensitive(info);
        if (editor != null) {
            // Commit any underlined composing word first so the snapshot (and later commitText)
            // never replace what the user was typing.
            editor.finishComposingText();
        }
        CharSequence before = editor == null ? null : editor.textBeforeCursor(CONTEXT_CHARS);
        CharSequence after = editor == null ? null : editor.textAfterCursor(CONTEXT_CHARS);
        CharSequence selected = editor == null ? null : editor.selectedText();
        boolean editSelection = StartMessageBuilder.isEditableSelection(settings, sensitive, selected);

        final String packageName = info == null ? null : info.packageName;
        final int fieldId = info == null ? 0 : info.fieldId;
        final String inputType = info == null ? "text" : InputTypes.describe(info.inputType);
        final String hint = info == null || info.hintText == null ? null : info.hintText.toString();
        final String beforeStr = before == null ? "" : before.toString();
        final String afterStr = after == null ? "" : after.toString();
        final String selectedStr = editSelection ? selected.toString() : "";
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;

        DictationSession.Config config = new DictationSession.Config();
        config.endpoint = endpoint;
        config.token = settings.token;
        config.sessionId = UUID.randomUUID().toString();
        config.silenceTimeoutMs = settings.silenceTimeoutMs;
        long[] retryDelays = retryDelaysOverride;
        if (retryDelays != null) {
            config.retryDelaysMs = retryDelays;
        }
        if (settings.fallbackToGoogle) {
            // Snappier failover when the user opted into automatic Google Rambler fallback, and
            // no retries before the gateway was ever ready (the fallback handles that case).
            config.connectTimeoutMs = 3000;
            config.readyTimeoutMs = 4000;
            config.failFastBeforeReady = true;
        }
        final JSONObject[] firstStart = new JSONObject[1];
        config.startMessage = sessionId -> {
            // Runs on the network thread: slow sources (dictionary, RE rules) stay off main.
            synchronized (firstStart) {
                if (firstStart[0] != null) {
                    // Retry: the same start payload, only with the new session_id.
                    JSONObject again = new JSONObject(firstStart[0].toString());
                    again.put("session_id", sessionId);
                    return again;
                }
            }
            String appName = settings.forwardAppContext ? appLabel(appCtx, packageName) : null;
            List<String> words = settings.forwardDictionaryWords
                    ? DictionarySource.read(appCtx) : Collections.<String>emptyList();
            String reInstruction = settings.reuseRamblerEnhancementsRules
                    ? RamblerEnhancementsBridge.resolveCustomInstruction(appCtx, packageName) : null;
            DictationContext dc = new DictationContext(packageName, appName, inputType, hint,
                    sensitive, beforeStr, selectedStr, afterStr, words, reInstruction);
            JSONObject start = StartMessageBuilder.buildStart(sessionId, settings, dc);
            synchronized (firstStart) {
                firstStart[0] = start;
            }
            return start;
        };

        // getTextBefore/AfterCursor exclude any selection, and commitText replaces the selection,
        // so spacing is judged against the selection's outer edges.
        SessionController.Target target = new SessionController.Target();
        target.beforeSnapshot = tail(before, 1);
        target.afterSnapshot = head(after, 1);
        target.selection = editSelection ? selectedStr : null;
        // Re-acquire the editor at commit time from the current extension + IME connection.
        target.editors = () -> {
            Object liveExt = extensionRef.get();
            InputMethodService liveIme = resolveIme(host);
            return EditorBridge.forExtension(liveExt != null ? liveExt : ext,
                    liveIme != null ? liveIme : editorHost);
        };
        final int generation = fieldGeneration;
        target.field = () -> generation == fieldGeneration
                && (fieldActive || imeStillOn(resolveIme(host), packageName, fieldId));
        target.clipboard = text -> copyToClipboard(appCtx, text);

        SessionController.ErrorHandler errorHandler = settings.fallbackToGoogle
                ? (failedSession, code, message, retryable) ->
                        maybeFallbackToGoogle(ext, appCtx, host, ui, failedSession, code, message)
                : null;
        SessionController controller = new SessionController(settings, target, ui, ended -> {
                    boolean clear = false;
                    synchronized (CustomEndpointRuntime.class) {
                        if (activeController == ended) {
                            activeSession = null;
                            activeController = null;
                            clear = true;
                        }
                    }
                    if (clear) {
                        setKeepScreenOn(null, false);
                    }
                }, errorHandler);
        DictationSession session = new DictationSession(
                config, env.newPcmSource(), controller, env.callbackExecutor());
        synchronized (CustomEndpointRuntime.class) {
            activeSession = session;
            activeController = controller;
        }
        // Screen dimming / timeout used to kill long dictations: keep the screen on while the
        // session is LISTENING or PROCESSING (cleared on every terminal state).
        setKeepScreenOn(ime != null ? ime : host, true);
        // Show the native header (WAITING) synchronously, before the trigger returns, so Rambler
        // Enhancements' Spacebar hold-to-talk immediately reads LISTENING/WAITING from fkj.h().
        try {
            ui.connecting();
        } catch (Throwable t) {
            logWarning("connecting UI failed", t);
        }
        session.start();
    }

    /** True when the IME is still attached to the same field (after its view was hidden). */
    private static boolean imeStillOn(InputMethodService ime, String packageName, int fieldId) {
        if (ime == null) {
            return false;
        }
        try {
            if (!ime.getCurrentInputStarted()) {
                return false;
            }
            EditorInfo now = ime.getCurrentInputEditorInfo();
            if (now == null) {
                return false;
            }
            boolean samePkg = packageName == null ? now.packageName == null
                    : packageName.equals(now.packageName);
            return samePkg && now.fieldId == fieldId;
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean copyToClipboard(Context ctx, String text) {
        ClipboardSink override = clipboardOverride;
        if (override != null) {
            return override.copy(text);
        }
        if (ctx == null || text == null) {
            return false;
        }
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                return false;
            }
            cm.setPrimaryClip(ClipData.newPlainText("Dictation", text));
            return true;
        } catch (Throwable t) {
            logWarning("Clipboard copy failed", t);
            return false;
        }
    }

    /**
     * Adds / clears {@code FLAG_KEEP_SCREEN_ON} on the IME window. Main thread only; never throws.
     * Clearing always targets the window that was flagged.
     */
    static void setKeepScreenOn(Context host, boolean on) {
        try {
            KeepScreenOnObserver observer = keepScreenOnObserver;
            if (observer != null) {
                observer.onKeepScreenOn(on);
            }
        } catch (Throwable ignored) {
            // Test seam only.
        }
        try {
            if (on) {
                InputMethodService ime = resolveIme(host);
                Dialog dialog = ime == null ? null : ime.getWindow();
                Window window = dialog == null ? null : dialog.getWindow();
                Window previous = keepScreenOnWindow.get();
                if (previous != null && previous != window) {
                    previous.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
                if (window != null) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
                keepScreenOnWindow = new WeakReference<>(window);
            } else {
                Window window = keepScreenOnWindow.get();
                keepScreenOnWindow = new WeakReference<>(null);
                if (window != null) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
        } catch (Throwable t) {
            logWarning("keep-screen-on failed", t);
        }
    }

    private static boolean maybeFallbackToGoogle(Object ext, Context appCtx, Context uiHost,
            DictationFeedback ui, DictationSession failedSession, String code, String message) {
        if (ext == null || !isFallbackEligible(code)) {
            return false;
        }
        if (failedSession != null && !failedSession.failedBeforeDictation()) {
            // The user already dictated (or the gateway was reachable): a Google session would
            // start listening to the room. Those failures go through retries + clipboard instead.
            return false;
        }
        synchronized (CustomEndpointRuntime.class) {
            if (activeSession != null && activeSession != failedSession) {
                return false; // A newer custom session already replaced this one.
            }
            activeSession = null;
            activeController = null;
        }
        setKeepScreenOn(null, false);
        // Return the native Rambler header cleanly to IDLING (clearing isOurLeftover) before
        // invoking stock C() so Google Rambler starts fresh and owns subsequent Stop/Close taps.
        if (ui != null) {
            try {
                ui.finished();
            } catch (Throwable ignored) {
                // Best effort.
            }
        }
        if (!invokeStockTrigger(ext)) {
            return false;
        }
        CustomEndpointSettings.recordLastError(appCtx, "Fell back to Google Rambler: " + message);
        notifyFallbackToast(appCtx != null ? appCtx : uiHost);
        return true;
    }

    static boolean isFallbackEligible(String code) {
        return !"mic_unavailable".equals(code) && !"mic_error".equals(code);
    }

    private static boolean invokeStockTrigger(Object ext) {
        String methodName = CustomEndpointConfig.AGENTIC_TRIGGER_METHOD;
        if (ext == null || methodName == null || methodName.isEmpty()) {
            return false;
        }
        java.lang.reflect.Method trigger = null;
        for (Class<?> c = ext.getClass(); c != null && trigger == null; c = c.getSuperclass()) {
            try {
                trigger = c.getDeclaredMethod(methodName);
            } catch (NoSuchMethodException ignored) {
                // keep walking
            }
        }
        if (trigger == null) {
            return false;
        }
        trigger.setAccessible(true);
        bypassInterceptForFallback.set(Boolean.TRUE);
        try {
            Object res = trigger.invoke(ext);
            return !(res instanceof Boolean) || Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            logWarning("Fallback to Google Rambler failed", t);
            return false;
        } finally {
            bypassInterceptForFallback.remove();
        }
    }

    private static void notifyFallbackToast(Context ctx) {
        try {
            toaster(ctx).show("Gateway unavailable — switched to Google Rambler");
        } catch (Throwable ignored) {
            // Best effort.
        }
    }

    /** Keyboard closed / field changed: a listening session stops (and is transcribed). */
    private static void finishActive() {
        DictationSession s;
        synchronized (CustomEndpointRuntime.class) {
            s = activeSession;
        }
        if (s != null && !s.isTerminal() && s.state() != DictationSession.State.PROCESSING) {
            s.stop();
        }
    }

    // --- helpers ------------------------------------------------------------------------------

    static Context hostContext(Object ext) {
        Object ctx = EditorBridge.readField(ext, CustomEndpointConfig.AGENTIC_CONTEXT_FIELD);
        if (ctx instanceof Context) {
            return (Context) ctx;
        }
        return null;
    }

    /** Reads {@code ext.c.h().name()} (Rambler UI state enum) like the trigger's own guard. */
    static boolean isStockRamblerBusy(Object ext) {
        try {
            Object uiManager = EditorBridge.readField(ext, CustomEndpointConfig.AGENTIC_UI_MANAGER_FIELD);
            if (uiManager == null) {
                return false;
            }
            java.lang.reflect.Method getter = null;
            for (Class<?> c = uiManager.getClass(); c != null && getter == null; c = c.getSuperclass()) {
                try {
                    getter = c.getDeclaredMethod(CustomEndpointConfig.UI_MANAGER_GET_STATE_METHOD);
                } catch (NoSuchMethodException ignored) {
                    // keep walking
                }
            }
            if (getter == null) {
                return false;
            }
            getter.setAccessible(true);
            Object state = getter.invoke(uiManager);
            if (!(state instanceof Enum)) {
                return false;
            }
            String name = ((Enum<?>) state).name();
            return !("IDLING".equals(name) || "IDLE".equals(name));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean fieldChanged(EditorInfo a, EditorInfo b) {
        if (a == null || b == null) {
            return false;
        }
        boolean samePkg = a.packageName == null ? b.packageName == null : a.packageName.equals(b.packageName);
        return !samePkg || a.fieldId != b.fieldId;
    }

    /** Records the most recent dictation failure for Settings diagnostics. */
    public static void recordLastError(String message) {
        CustomEndpointSettings.recordLastError(appContext, message);
    }

    /** Clears the stored last error once a dictation succeeds. */
    public static void clearLastError() {
        CustomEndpointSettings.clearLastError(appContext);
    }

    /**
     * Gboard's native Rambler UI when it binds on this build, otherwise the status pill. The pill
     * is created lazily, only if the native UI fails, so both are never shown at once. Errors and
     * notices are rendered inside Gboard's IME window via an {@link NativeFeedback.ErrorBanner}
     * (after returning the native header to {@code IDLING}) because Android frequently suppresses
     * {@link Toast}s posted from an {@link InputMethodService}.
     */
    private static DictationFeedback feedbackFor(NativeRamblerUi nativeUi, final Context uiHost,
            Context ctx, final CustomEndpointSettings.Snapshot settings) {
        if (nativeUi == null) {
            return new OverlayFeedback(overlayFor(uiHost), settings.statusOverlay);
        }
        return new NativeFeedback(nativeUi,
                () -> new OverlayFeedback(overlayFor(uiHost), settings.statusOverlay),
                toaster(ctx != null ? ctx : uiHost),
                errorBanner(uiHost));
    }

    private static NativeFeedback.ErrorBanner errorBanner(final Context uiHost) {
        NativeFeedback.ErrorBanner override = bannerOverride;
        if (override != null) {
            return override;
        }
        return new NativeFeedback.ErrorBanner() {
            @Override
            public boolean showError(String text) {
                return overlayFor(uiHost).flashError(text, 5000);
            }

            @Override
            public boolean showNotice(String text) {
                return overlayFor(uiHost).flashNotice(text, 2500);
            }

            @Override
            public void hide() {
                StatusOverlay current;
                synchronized (CustomEndpointRuntime.class) {
                    current = overlay;
                }
                if (current != null) {
                    current.hide();
                }
            }
        };
    }

    private static NativeFeedback.Toaster toaster(Context ctx) {
        NativeFeedback.Toaster override = toasterOverride;
        if (override != null) {
            return override;
        }
        final Context c = ctx == null ? appContext
                : (ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx);
        return text -> {
            if (c == null) {
                return;
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Toast.makeText(c, text, Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                    // No looper / window: nothing else to do.
                }
            });
        };
    }

    private static synchronized StatusOverlay overlayFor(Context host) {
        if (overlay == null || overlayHost != host) {
            if (overlay != null) {
                overlay.detach();
            }
            overlay = new StatusOverlay(host);
            overlayHost = host;
        }
        return overlay;
    }

    private static String appLabel(Context ctx, String pkg) {
        if (ctx == null || pkg == null) {
            return null;
        }
        try {
            PackageManager pm = ctx.getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            CharSequence label = pm.getApplicationLabel(ai);
            return label == null ? null : label.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    static CharSequence tail(CharSequence s, int n) {
        if (s == null) {
            return null;
        }
        return s.length() <= n ? s : s.subSequence(s.length() - n, s.length());
    }

    static CharSequence head(CharSequence s, int n) {
        if (s == null) {
            return null;
        }
        return s.length() <= n ? s : s.subSequence(0, n);
    }

    static void logWarning(String message, Throwable t) {
        try {
            Log.w(TAG, message, t);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }
}
