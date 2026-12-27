package io.github.wunderwungiel.patches.niagara.runtime;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Invisible activity that makes One UI hand touches back to Niagara early after a swipe home.
 *
 * <p>One UI covers the home app with an input consumer until its closing animation ends. When an activity
 * in another task gains window focus and then closes, the home app receives touches again while the animation
 * keeps playing. Closing it before it has focus has no effect.
 *
 * <p>This is the fallback for when {@link TouchOverlay#show} returns false: without Niagara's accessibility
 * service, before Android 11, after an app that rotated the display, or when the window cannot be added.
 */
public final class TouchReleaseActivity extends Activity implements Runnable {
    private static final String TAG = "NiagaraTouchRelease";
    /** Closes the activity if it never gains focus; focus normally arrives after about 50 ms. */
    private static final long TIMEOUT_MS = 500;

    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Called at the start of {@code HomeActivity.onNewIntent}. */
    public static void onHomeIntent(Activity home, Intent intent) {
        // Only has something to do if Niagara died while the animations were off.
        ClosingAnimation.restore(home);
        CloseToIcon.takeContract(intent);
        try {
            // With window focus Niagara is already in front, so this is not a return to the home screen.
            if (!"samsung".equalsIgnoreCase(Build.MANUFACTURER) || intent == null
                    || !Intent.ACTION_MAIN.equals(intent.getAction())
                    || !intent.hasCategory(Intent.CATEGORY_HOME) || home.hasWindowFocus()) {
                return;
            }
            KeyguardManager keyguard = (KeyguardManager) home.getSystemService(Context.KEYGUARD_SERVICE);
            if (keyguard != null && keyguard.isKeyguardLocked()) {
                return;
            }
            if (TouchOverlay.show(home)) {
                return;
            }
            home.startActivity(new Intent(home, TouchReleaseActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
            home.overridePendingTransition(0, 0);
        } catch (Throwable error) {
            // Losing the workaround is better than crashing the launcher.
            Log.w(TAG, "Cannot release touches", error);
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        handler.postDelayed(this, TIMEOUT_MS);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            run();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(this);
        super.onDestroy();
    }

    @Override
    public void run() {
        if (!isFinishing()) {
            finish();
            overridePendingTransition(0, 0);
        }
    }
}
