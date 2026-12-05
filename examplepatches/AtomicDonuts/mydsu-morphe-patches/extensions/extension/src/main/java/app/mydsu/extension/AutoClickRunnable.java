package app.mydsu.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.MotionEvent;

/**
 * Dispatches timed touch events onto the "Vai offline" button of the connection error dialog
 * so that OfflinePage with the dynamic QR code opens automatically without manual tap.
 */
final class AutoClickRunnable implements Runnable {
    private static final int MAX_ATTEMPTS = 6;
    private static final long RETRY_DELAY_MS = 150L;
    private static final float TARGET_X_RATIO = 0.30f;
    private static final float TARGET_Y_RATIO = 0.618f;

    private final Activity activity;
    private final Handler handler;
    private int attempts = 0;

    AutoClickRunnable(Activity activity, Handler handler) {
        this.activity = activity;
        this.handler = handler;
    }

    @Override
    public void run() {
        if (attempts >= MAX_ATTEMPTS || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        try {
            DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
            float x = metrics.widthPixels * TARGET_X_RATIO;
            float y = metrics.heightPixels * TARGET_Y_RATIO;
            long downTime = SystemClock.uptimeMillis();

            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
            activity.dispatchTouchEvent(down);
            down.recycle();

            MotionEvent up = MotionEvent.obtain(downTime, downTime + 20L, MotionEvent.ACTION_UP, x, y, 0);
            activity.dispatchTouchEvent(up);
            up.recycle();
        } catch (Throwable ignored) {
        }

        attempts++;
        if (attempts < MAX_ATTEMPTS && handler != null) {
            handler.postDelayed(this, RETRY_DELAY_MS);
        }
    }
}
