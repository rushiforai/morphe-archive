package app.morphe.extension.payback;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Online / Play Games lock for the modified APK.
 *
 * <p>The bytecode patch neutralizes PaybackActivity's Play Games sign-in methods
 * (GMS_startSignIn, GMS_startSignInInteractive, signIn, startSignIn). When the game tries to open
 * the online/Play Games flow (e.g., the user clicks the online mode), GMS_startSignInInteractive is
 * routed here instead and shows a warning popup. No account can be linked and Photon online cannot
 * authenticate.
 */
public final class PaybackOnline {
    private static final String TAG = "PaybackOnline";
    private static volatile long lastShown;

    private PaybackOnline() {
    }

    public static void blockOnline() {
        Log.i(TAG, "blocked Play Games/online access");
        final Activity activity = PaybackModMenuController.currentActivity();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (activity == null || activity.isFinishing()) {
                    return;
                }
                long now = System.currentTimeMillis();
                if (now - lastShown < 800L) {
                    return;
                }
                lastShown = now;
                try {
                    new AlertDialog.Builder(activity)
                            .setTitle("DO NOT USE MODS ONLINE!")
                            .setMessage("This mod was made for single-player fun, with no intention of spoiling other players' fun in online mode.")
                            .setPositiveButton("OK", null)
                            .show();
                } catch (Throwable t) {
                    Log.e(TAG, "online popup failed", t);
                }
            }
        });
    }
}
