package app.flip.emergency;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

/**
 * Translucent trampoline Activity used as the direct PendingIntent.getActivity(...) target for
 * relayed call notification actions so Android 12-16 sees a visible foreground Activity when
 * forwarding Stock Voice's PendingIntent (avoiding notification trampoline / BAL_BLOCK errors).
 */
public class RelayAnswerActivity extends Activity {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private boolean handled;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            Window w = getWindow();
            if (w != null) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
            }
        }

        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0);
        } else {
            overridePendingTransition(0, 0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (handled) return;
        handled = true;

        Window w = getWindow();
        View decor = w != null ? w.getDecorView() : null;
        if (decor != null) {
            decor.post(this::dispatchIntent);
        } else {
            MAIN.post(this::dispatchIntent);
        }
    }

    private void dispatchIntent() {
        Intent intent = getIntent();
        if (intent == null) {
            finishQuietly();
            return;
        }
        String action = intent.getAction();
        long token = intent.getLongExtra(StockVoiceRelay.EXTRA_CALL_TOKEN, 0L);
        boolean isTest = intent.getBooleanExtra(StockVoiceRelay.EXTRA_IS_TEST, false);

        if (StockVoiceRelay.ACTION_DECLINE.equals(action)) {
            StockVoiceRelay.handleRelayDeclineFromActivity(
                    this, token, isTest, () -> MAIN.postDelayed(this::finishQuietly, 250L));
        } else {
            StockVoiceRelay.handleRelayAnswerFromActivity(
                    this, token, isTest, () -> MAIN.postDelayed(this::finishQuietly, 350L));
        }
    }

    @SuppressWarnings("deprecation")
    private void finishQuietly() {
        if (!isFinishing()) {
            finish();
            if (Build.VERSION.SDK_INT >= 34) {
                overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0);
            } else {
                overridePendingTransition(0, 0);
            }
        }
    }
}
