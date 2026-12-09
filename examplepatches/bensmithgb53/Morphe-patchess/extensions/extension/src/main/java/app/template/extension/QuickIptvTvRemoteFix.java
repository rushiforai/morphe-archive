package app.template.extension;

import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;

@SuppressWarnings("unused")
public final class QuickIptvTvRemoteFix {

    private static final String TAG = "QuickIptvMorphe";
    private static final long SUPPRESS_WINDOW_MS = 2000L;

    private static volatile boolean suppressTrailingSelectKey = false;
    private static volatile long longPressOpenedAtMs = 0L;

    private QuickIptvTvRemoteFix() {
    }

    public static void onLongPressMenuOpened() {
        longPressOpenedAtMs = SystemClock.uptimeMillis();
        suppressTrailingSelectKey = true;
        Log.i(TAG, "TV long-press menu opened -> suppressing trailing Select/OK KeyDown repeats & KeyUp");
    }

    public static boolean shouldSwallowKeyEvent(KeyEvent event) {
        if (!suppressTrailingSelectKey || event == null) {
            return false;
        }

        long elapsed = SystemClock.uptimeMillis() - longPressOpenedAtMs;
        if (elapsed > SUPPRESS_WINDOW_MS) {
            suppressTrailingSelectKey = false;
            return false;
        }

        int keyCode = event.getKeyCode();
        if (keyCode != KeyEvent.KEYCODE_DPAD_CENTER
            && keyCode != KeyEvent.KEYCODE_ENTER
            && keyCode != KeyEvent.KEYCODE_NUMPAD_ENTER
            && keyCode != KeyEvent.KEYCODE_BUTTON_A) {
            return false;
        }

        int action = event.getAction();
        if (action == KeyEvent.ACTION_UP) {
            suppressTrailingSelectKey = false;
            Log.i(TAG, "Swallowed trailing KeyUp (keyCode=" + keyCode + ") after long-press menu");
            return true;
        }

        if (action == KeyEvent.ACTION_DOWN) {
            Log.d(TAG, "Swallowed held KeyDown repeat (keyCode=" + keyCode + ") after long-press menu");
            return true;
        }

        return false;
    }
}
