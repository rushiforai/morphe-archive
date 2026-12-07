package app.dutchpharaoh.extension.gearslip;

import android.app.Activity;
import android.app.KeyguardManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Gearslip asks Android for the audio capture consent as the car connects. With the phone locked,
 * Gearslip waits behind the lock screen, never receives the (auto-approved) answer, and the car
 * stays silent. While the consent is open, Gearslip now shows over the lock screen, and steps
 * aside again once the answer is in.
 */
@SuppressWarnings("unused")
public final class LockedPhoneAudioPatch {
    private static final String TAG = "DutchPharaoh";

    /** classId of GearslipActivity's audio consent callback in Gearslip 0.4.0-alpha. */
    private static final int AUDIO_CONSENT_CALLBACK = 2;

    /** Time the audio service gets to start while Gearslip is still on screen. */
    private static final long SETTLE_MS = 1500;

    /** Give up waiting for an answer after this long. */
    private static final long TIMEOUT_MS = 10_000;

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static boolean pending;
    private static boolean overLockScreen;
    private static boolean deferredMove;
    private static int attempt;

    private LockedPhoneAudioPatch() {
    }

    public static void beforeConsent(Activity activity) {
        try {
            KeyguardManager keyguard = activity.getSystemService(KeyguardManager.class);
            if (keyguard == null || !keyguard.isKeyguardLocked()) return;
            activityRef = new WeakReference<>(activity);
            pending = true;
            overLockScreen = true;
            activity.setShowWhenLocked(true);
            log("audio: phone is locked - showing Gearslip over the lock screen for the audio consent");
            int thisAttempt = ++attempt;
            handler.postDelayed(() -> {
                if (pending && attempt == thisAttempt) {
                    log("audio: no consent answer - back behind the lock screen");
                    pending = false;
                    stepBack();
                }
            }, TIMEOUT_MS);
        } catch (Throwable t) {
            Log.e(TAG, "beforeConsent", t);
        }
    }

    public static void consentAnswered(Object callback) {
        try {
            if (!pending || classId(callback) != AUDIO_CONSENT_CALLBACK) return;
            pending = false;
            int thisAttempt = attempt;
            handler.postDelayed(() -> {
                if (!pending && attempt == thisAttempt) stepBack();
            }, SETTLE_MS);
        } catch (Throwable t) {
            Log.e(TAG, "consentAnswered", t);
        }
    }

    public static boolean moveTaskToBack(Activity activity, boolean nonRoot) {
        if (pending) {
            deferredMove = true;
            return true;
        }
        return activity.moveTaskToBack(nonRoot);
    }

    private static void stepBack() {
        Activity activity = activityRef.get();
        if (activity == null) return;
        if (overLockScreen) {
            overLockScreen = false;
            activity.setShowWhenLocked(false);
        }
        if (deferredMove) {
            deferredMove = false;
            log("audio: consent done - moving Gearslip off the phone's screen");
            activity.moveTaskToBack(true);
        }
    }

    private static int classId(Object callback) throws Exception {
        Field field = callback.getClass().getDeclaredField("$r8$classId");
        field.setAccessible(true);
        return field.getInt(callback);
    }

    private static void log(String message) {
        Log.i(TAG, message);
        try {
            Method write = Class.forName("app.seb3thehacker.gearslip.GearslipLog")
                    .getMethod("write", String.class, String.class, String.class);
            write.invoke(null, "I", message, "APP");
        } catch (Throwable ignored) {
        }
    }
}
