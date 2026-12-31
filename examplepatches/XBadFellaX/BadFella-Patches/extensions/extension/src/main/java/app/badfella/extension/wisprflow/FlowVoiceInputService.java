package app.badfella.extension.wisprflow;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionService;
import android.speech.SpeechRecognizer;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A {@link RecognitionService} that bridges Android's system "Voice input" picker
 * to Wispr Flow's {@code DictationController} pipeline.
 *
 * <p>When the system calls {@link #onStartListening}, the service signals
 * {@link Callback#readyForSpeech} and {@link Callback#beginningOfSpeech}, ensures
 * {@code FlowService} is running, and starts a dictation session via
 * {@code DictationController.start(DictationEntry.EXTERNAL, sessionId)}.
 *
 * <p>Text insertion happens through Wispr Flow's accessibility layer, so when
 * {@code DictationSessionStateHolder.finish} reports completion (or when
 * {@link #onStopListening} triggers {@code DictationController.stop}), this service
 * completes the {@link RecognitionService} request cleanly with {@link Callback#endOfSpeech}
 * and an empty {@link SpeechRecognizer#RESULTS_RECOGNITION} bundle rather than
 * {@link SpeechRecognizer#ERROR_CLIENT}.
 */
public class FlowVoiceInputService extends RecognitionService {

    private static final String TAG = "FlowVoiceInput";

    private static final String FLOW_SERVICE_CLASS =
            "com.wispr.flowapp.service.FlowService";
    private static final String DICTATION_ENTRY_CLASS =
            "com.wispr.data.flowbar.DictationEntry";
    private static final String ACTION_SHOW = "com.wispr.flowapp.ACTION_SHOW";
    private static final String ACTION_HIDE = "com.wispr.flowapp.ACTION_HIDE";
    private static final String EXTRA_SOURCE = "com.wispr.flowapp.extra.SOURCE";
    private static final String SOURCE_VOICE_INPUT = "voice_input";

    private static final long START_TIMEOUT_MS = 5000L;
    private static final long STOP_TIMEOUT_MS = 15000L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final AtomicReference<Object> CONTROLLER_REF = new AtomicReference<>();
    private static volatile FlowVoiceInputService activeInstance;

    private Callback activeCallback;
    private String activeSessionId;
    private boolean pendingStart;
    private boolean endOfSpeechSent;

    private final Runnable startTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            if (pendingStart && activeCallback != null) {
                Log.w(TAG, "Timed out waiting for FlowService controller registration");
                pendingStart = false;
                finishActiveWithError(SpeechRecognizer.ERROR_CLIENT);
            }
        }
    };

    private final Runnable stopTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            if (activeCallback != null) {
                Log.w(TAG, "Timed out waiting for dictation finish after stop; completing cleanly");
                finishActiveWithEmptyResults();
            }
        }
    };

    /**
     * Hooked from {@code DictationControllerRegistry.register(DictationController)}.
     */
    public static void onControllerRegistered(final Object controller) {
        if (controller == null) {
            return;
        }
        CONTROLLER_REF.set(controller);
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                FlowVoiceInputService instance = activeInstance;
                if (instance != null) {
                    instance.handleControllerRegistered(controller);
                }
            }
        });
    }

    /**
     * Hooked from {@code DictationControllerRegistry.unregister(DictationController)}.
     */
    public static void onControllerUnregistered(final Object controller) {
        CONTROLLER_REF.compareAndSet(controller, null);
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                FlowVoiceInputService instance = activeInstance;
                if (instance != null) {
                    instance.handleControllerUnregistered(controller);
                }
            }
        });
    }

    /**
     * Hooked from {@code DictationSessionStateHolder.finish(Session, DictationOutcome)}.
     */
    public static void onDictationFinished(final Object session, final Object outcome) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                FlowVoiceInputService instance = activeInstance;
                if (instance != null) {
                    instance.handleDictationFinished(session, outcome);
                }
            }
        });
    }

    @Override
    protected void onStartListening(Intent recognizerIntent, Callback callback) {
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);
        MAIN_HANDLER.removeCallbacks(stopTimeoutRunnable);

        if (activeCallback != null && activeCallback != callback) {
            notifyEndOfSpeechIfNeeded(activeCallback);
            notifyEmptyResults(activeCallback);
        }

        activeInstance = this;
        activeCallback = callback;
        activeSessionId = UUID.randomUUID().toString();
        pendingStart = false;
        endOfSpeechSent = false;

        notifyReadyForSpeech(callback);
        notifyBeginningOfSpeech(callback);

        try {
            startFlowServiceWithAction(ACTION_SHOW, SOURCE_VOICE_INPUT);
        } catch (Exception e) {
            Log.e(TAG, "onStartListening: failed to start FlowService", e);
            finishActiveWithError(SpeechRecognizer.ERROR_CLIENT);
            return;
        }

        Object controller = CONTROLLER_REF.get();
        if (controller != null) {
            if (!invokeControllerStart(controller, activeSessionId)) {
                finishActiveWithError(SpeechRecognizer.ERROR_CLIENT);
            }
        } else {
            pendingStart = true;
            MAIN_HANDLER.postDelayed(startTimeoutRunnable, START_TIMEOUT_MS);
        }
    }

    @Override
    protected void onStopListening(Callback callback) {
        if (activeCallback == null || (callback != null && callback != activeCallback)) {
            if (callback != null) {
                notifyEndOfSpeech(callback);
                notifyEmptyResults(callback);
            }
            return;
        }

        notifyEndOfSpeechIfNeeded(activeCallback);
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);

        if (pendingStart) {
            pendingStart = false;
            sendFlowServiceHide();
            finishActiveWithError(SpeechRecognizer.ERROR_NO_MATCH);
            return;
        }

        Object controller = CONTROLLER_REF.get();
        if (controller != null && activeSessionId != null) {
            if (invokeControllerStop(controller, activeSessionId)) {
                MAIN_HANDLER.removeCallbacks(stopTimeoutRunnable);
                MAIN_HANDLER.postDelayed(stopTimeoutRunnable, STOP_TIMEOUT_MS);
                return;
            }
        }

        sendFlowServiceHide();
        finishActiveWithEmptyResults();
    }

    @Override
    protected void onCancel(Callback callback) {
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);
        MAIN_HANDLER.removeCallbacks(stopTimeoutRunnable);

        if (activeCallback != null && callback != null && callback != activeCallback) {
            notifyError(callback, SpeechRecognizer.ERROR_CLIENT);
            return;
        }

        boolean wasPending = pendingStart;
        pendingStart = false;
        String sessionId = activeSessionId;
        Callback cb = activeCallback;
        clearActiveSession();

        if (!wasPending && sessionId != null) {
            Object controller = CONTROLLER_REF.get();
            if (controller != null) {
                invokeControllerCancel(controller, sessionId);
            }
        } else {
            sendFlowServiceHide();
        }

        Callback target = cb != null ? cb : callback;
        notifyError(target, SpeechRecognizer.ERROR_CLIENT);
    }

    @Override
    public void onDestroy() {
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);
        MAIN_HANDLER.removeCallbacks(stopTimeoutRunnable);
        if (activeInstance == this) {
            activeInstance = null;
        }
        clearActiveSession();
        super.onDestroy();
    }

    private void handleControllerRegistered(Object controller) {
        if (!pendingStart || activeCallback == null || activeSessionId == null) {
            return;
        }
        pendingStart = false;
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);
        if (!invokeControllerStart(controller, activeSessionId)) {
            finishActiveWithError(SpeechRecognizer.ERROR_CLIENT);
        }
    }

    private void handleControllerUnregistered(Object controller) {
        if (activeCallback != null && !pendingStart && CONTROLLER_REF.get() == null) {
            Log.w(TAG, "FlowService controller unregistered during active session");
            finishActiveWithError(SpeechRecognizer.ERROR_CLIENT);
        }
    }

    private void handleDictationFinished(Object session, Object outcome) {
        if (activeCallback == null) {
            return;
        }
        String outcomeName = outcome != null ? outcome.getClass().getSimpleName() : "Unknown";
        if ("Ok".equals(outcomeName)
                || "InsertFailedCopied".equals(outcomeName)
                || "MaxDuration".equals(outcomeName)) {
            finishActiveWithEmptyResults();
        } else if ("NoSpeech".equals(outcomeName) || "Cancelled".equals(outcomeName)) {
            finishActiveWithError(SpeechRecognizer.ERROR_NO_MATCH);
        } else if ("Network".equals(outcomeName)) {
            finishActiveWithError(SpeechRecognizer.ERROR_NETWORK);
        } else if ("Server".equals(outcomeName)) {
            finishActiveWithError(SpeechRecognizer.ERROR_SERVER);
        } else if ("MicPermission".equals(outcomeName)
                || "AccessibilityOff".equals(outcomeName)) {
            finishActiveWithError(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS);
        } else {
            finishActiveWithError(SpeechRecognizer.ERROR_CLIENT);
        }
    }

    private boolean invokeControllerStart(Object controller, String sessionId) {
        try {
            @SuppressWarnings("unchecked")
            Class<? extends Enum> entryClass =
                    (Class<? extends Enum>) Class.forName(DICTATION_ENTRY_CLASS);
            Object externalEntry = Enum.valueOf(entryClass, "EXTERNAL");
            Method startMethod = controller.getClass()
                    .getMethod("start", entryClass, String.class);
            startMethod.invoke(controller, externalEntry, sessionId);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to invoke DictationController.start", e);
            return false;
        }
    }

    private boolean invokeControllerStop(Object controller, String sessionId) {
        try {
            Method stopMethod = controller.getClass().getMethod("stop", String.class);
            stopMethod.invoke(controller, sessionId);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to invoke DictationController.stop", e);
            return false;
        }
    }

    private void invokeControllerCancel(Object controller, String sessionId) {
        try {
            Method cancelMethod = controller.getClass().getMethod("cancel", String.class);
            cancelMethod.invoke(controller, sessionId);
        } catch (Exception e) {
            Log.e(TAG, "Failed to invoke DictationController.cancel", e);
        }
    }

    private void finishActiveWithEmptyResults() {
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);
        MAIN_HANDLER.removeCallbacks(stopTimeoutRunnable);
        Callback cb = activeCallback;
        clearActiveSession();
        if (cb != null) {
            notifyEndOfSpeechIfNeeded(cb);
            notifyEmptyResults(cb);
        }
    }

    private void finishActiveWithError(int errorCode) {
        MAIN_HANDLER.removeCallbacks(startTimeoutRunnable);
        MAIN_HANDLER.removeCallbacks(stopTimeoutRunnable);
        Callback cb = activeCallback;
        clearActiveSession();
        notifyError(cb, errorCode);
    }

    private void clearActiveSession() {
        activeCallback = null;
        activeSessionId = null;
        pendingStart = false;
        endOfSpeechSent = false;
    }

    private void startFlowServiceWithAction(String action, String source) {
        Intent svc = new Intent();
        svc.setClassName(this, FLOW_SERVICE_CLASS);
        svc.setAction(action);
        if (source != null) {
            svc.putExtra(EXTRA_SOURCE, source);
        }
        startFlowService(svc);
    }

    private void sendFlowServiceHide() {
        try {
            startFlowServiceWithAction(ACTION_HIDE, null);
        } catch (Exception e) {
            Log.e(TAG, "Failed to send ACTION_HIDE to FlowService", e);
        }
    }

    /**
     * Starts the FlowService foreground service, preferring {@code startForegroundService}
     * on API 26+ and falling back to {@code startService} if the foreground start is
     * blocked by Android 14+ FGS launch restrictions.
     */
    private void startFlowService(Intent svc) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                startForegroundService(svc);
                return;
            } catch (RuntimeException e) {
                Log.w(TAG, "startForegroundService blocked, falling back to startService", e);
            }
        }
        startService(svc);
    }

    private void notifyReadyForSpeech(Callback callback) {
        if (callback != null) {
            try {
                callback.readyForSpeech(new Bundle());
            } catch (Exception e) {
                Log.w(TAG, "readyForSpeech failed", e);
            }
        }
    }

    private void notifyBeginningOfSpeech(Callback callback) {
        if (callback != null) {
            try {
                callback.beginningOfSpeech();
            } catch (Exception e) {
                Log.w(TAG, "beginningOfSpeech failed", e);
            }
        }
    }

    private void notifyEndOfSpeechIfNeeded(Callback callback) {
        if (!endOfSpeechSent) {
            endOfSpeechSent = true;
            notifyEndOfSpeech(callback);
        }
    }

    private void notifyEndOfSpeech(Callback callback) {
        if (callback != null) {
            try {
                callback.endOfSpeech();
            } catch (Exception e) {
                Log.w(TAG, "endOfSpeech failed", e);
            }
        }
    }

    private void notifyEmptyResults(Callback callback) {
        if (callback != null) {
            try {
                Bundle bundle = new Bundle();
                bundle.putStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION,
                        new ArrayList<String>());
                callback.results(bundle);
            } catch (Exception e) {
                Log.w(TAG, "results failed", e);
            }
        }
    }

    private void notifyError(Callback callback, int errorCode) {
        if (callback != null) {
            try {
                callback.error(errorCode);
            } catch (Exception ignored) {
            }
        }
    }
}
