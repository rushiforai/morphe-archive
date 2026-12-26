package app.morphe.extensions.wisprflow;

import android.content.Intent;
import android.os.Build;
import android.speech.RecognitionService;
import android.speech.SpeechRecognizer;
import android.util.Log;

/**
 * A thin {@link RecognitionService} that bridges Android's system "Voice input" picker
 * to Wispr Flow's existing dictation pipeline.
 *
 * <p>When the system calls {@link #onStartListening}, the service starts Wispr Flow's
 * {@code FlowService} with {@code ACTION_SHOW}, which displays the dictation bubble overlay.
 * The user then speaks, and Wispr Flow transcribes and inserts the text at the cursor
 * via its accessibility service — exactly as if the bubble had been tapped manually.
 *
 * <p>Because text insertion happens through the accessibility layer (not through the
 * RecognitionService callback API), {@code onStopListening} and {@code onCancel} hide
 * the overlay and signal {@link SpeechRecognizer#ERROR_CLIENT} to the caller, which
 * keyboards treat as "handled externally."
 *
 * <p>Declaring this service in {@code AndroidManifest.xml} with the
 * {@code android.speech.RecognitionService} intent action and
 * {@code android.permission.BIND_RECOGNITION_SERVICE} permission is what makes
 * "Wispr Flow" appear in Settings → System → Languages &amp; input → Voice input.
 */
public class FlowVoiceInputService extends RecognitionService {

    private static final String TAG = "FlowVoiceInput";

    private static final String FLOW_SERVICE_CLASS =
            "com.wispr.flowapp.service.FlowService";
    private static final String ACTION_SHOW = "com.wispr.flowapp.ACTION_SHOW";
    private static final String ACTION_HIDE = "com.wispr.flowapp.ACTION_HIDE";
    private static final String EXTRA_SOURCE = "com.wispr.flowapp.extra.SOURCE";
    private static final String SOURCE_VOICE_INPUT = "voice_input";

    @Override
    protected void onStartListening(Intent recognizerIntent, Callback callback) {
        try {
            Intent svc = new Intent();
            svc.setClassName(this, FLOW_SERVICE_CLASS);
            svc.setAction(ACTION_SHOW);
            svc.putExtra(EXTRA_SOURCE, SOURCE_VOICE_INPUT);
            startFlowService(svc);
        } catch (Exception e) {
            Log.e(TAG, "onStartListening: failed to start FlowService", e);
            notifyError(callback, SpeechRecognizer.ERROR_CLIENT);
        }
    }

    @Override
    protected void onStopListening(Callback callback) {
        try {
            Intent svc = new Intent();
            svc.setClassName(this, FLOW_SERVICE_CLASS);
            svc.setAction(ACTION_HIDE);
            startFlowService(svc);
        } catch (Exception e) {
            Log.e(TAG, "onStopListening: failed to hide FlowService", e);
        }
        // Wispr Flow inserts text via accessibility, not through this callback.
        // ERROR_CLIENT tells the caller the recognition was handled externally.
        notifyError(callback, SpeechRecognizer.ERROR_CLIENT);
    }

    @Override
    protected void onCancel(Callback callback) {
        try {
            Intent svc = new Intent();
            svc.setClassName(this, FLOW_SERVICE_CLASS);
            svc.setAction(ACTION_HIDE);
            startFlowService(svc);
        } catch (Exception e) {
            Log.e(TAG, "onCancel: failed to hide FlowService", e);
        }
        notifyError(callback, SpeechRecognizer.ERROR_CLIENT);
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

    private void notifyError(Callback callback, int errorCode) {
        if (callback != null) {
            try {
                callback.error(errorCode);
            } catch (Exception ignored) {
            }
        }
    }
}
