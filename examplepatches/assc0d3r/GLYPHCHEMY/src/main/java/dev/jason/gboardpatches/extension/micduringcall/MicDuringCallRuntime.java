package dev.jason.gboardpatches.extension.micduringcall;

import android.app.ActivityManager;
import android.content.Context;
import android.media.AudioManager;
import android.telecom.TelecomManager;
import android.view.KeyEvent;

import java.lang.reflect.Method;

/**
 * Runtime for the Mic During Call patch. Allows voice typing to work during active phone calls
 * by checking call state and managing microphone access.
 */
public final class MicDuringCallRuntime {
    private static volatile Context appContext = null;

    private MicDuringCallRuntime() {
    }

    /**
     * Called when VoiceInteractionSessionService is created. Seeds the application context
     * for later call state checks.
     */
    public static void onVoiceInteractionServiceCreate() {
        // The service context is passed implicitly; we can't capture it directly from the
        // static hook, but subsequent calls will have access via the application context.
        // This is a placeholder for any initialization needed.
    }

    /**
     * Seeds the application context from the InputMethodService.
     * Called from the IME lifecycle when available.
     */
    public static void seedApplicationContext(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    /**
     * Checks if there is an active phone call.
     *
     * @return true if a call is active (dialing, ringing, or off-hook)
     */
    private static boolean isCallActive() {
        if (appContext == null) return false;
        try {
            TelecomManager telecom = (TelecomManager) appContext.getSystemService(Context.TELECOM_SERVICE);
            if (telecom != null) {
                // Check for active calls using TelecomManager (API 23+)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    return telecom.isInCall();
                }
            }
        } catch (Throwable ignored) {
        }

        // Fallback: check AudioManager mode
        try {
            AudioManager audio = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
            if (audio != null) {
                int mode = audio.getMode();
                return mode == AudioManager.MODE_IN_CALL
                        || mode == AudioManager.MODE_IN_COMMUNICATION;
            }
        } catch (Throwable ignored) {
        }

        // Fallback: check ActivityManager for call state
        try {
            ActivityManager am = (ActivityManager) appContext.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                for (ActivityManager.RunningTaskInfo task : am.getRunningTasks(10)) {
                    if (task != null && task.baseActivity != null) {
                        String pkg = task.baseActivity.getPackageName();
                        if (pkg != null && (pkg.contains("dialer") || pkg.contains("phone")
                                || pkg.contains("telecom") || pkg.contains("incall"))) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return false;
    }

    /**
     * Hook for VoiceKeyDelegate.onVoiceKey to allow voice key during active calls.
     *
     * @param event the KeyEvent that triggered the voice key
     * @return true if the voice key should be processed, false to suppress
     */
    public static boolean onVoiceKeyDuringCall(KeyEvent event) {
        // Allow voice key during calls if the patch is enabled
        // The actual setting check would be done in the Kotlin patch layer
        // This method is called from the bytecode hook
        return isCallActive() || event == null;
    }

    /**
     * Called to check if microphone access should be granted during a call.
     * This can be used by other patches or runtime checks.
     *
     * @return true if microphone should be accessible during call
     */
    public static boolean shouldAllowMicDuringCall() {
        return isCallActive();
    }
}