package tw.maps;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;

/**
 * Alerts on the phone without navigation, for as long as the map is open and that is switched on in Pamogug. In a car
 * with Android Auto it is the car's to tell. Maps says nothing of where one is there, so the positions are our own.
 */
final class PhoneCruise {
    private static final String TAG = "PhoneMapPoints";
    /** How often it is looked whether anything of that has changed. */
    private static final long LOOK_MS = 3000;
    /** In km/h and ms: driven that fast, the screen stays on, and for so long after. */
    private static final double DRIVING = 10;
    private static final long STOPPED_MS = 180_000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Handler looks;
    private static volatile boolean open;
    private static boolean on;
    private static WeakReference<Activity> screen = new WeakReference<>(null);
    private static View awake;
    private static long drove;

    private PhoneCruise() {}

    /** The map has come to the front, or has left it. On the main thread. */
    static void open(Activity map, boolean now) {
        open = now;
        screen = new WeakReference<>(map);
        if (looks == null) {
            HandlerThread thread = new HandlerThread("PhoneCruise");
            thread.start();
            looks = new Handler(thread.getLooper());
        }
        Context app = map.getApplicationContext();
        looks.removeCallbacksAndMessages(null);
        looks.post(() -> look(app));
        if (!now) keep(false);
    }

    private static void look(Context app) {
        boolean wanted = false;
        try {
            wanted = open && ManagerSettings.cruiseAlertsOnPhone(app) && (ManagerSettings.speedCameras(app) || ManagerSettings.techEnforcement(app))
                    && !CarConnection.projecting(app, SystemClock.elapsedRealtime());
        } catch (Throwable t) {
            Log.w(TAG, "not known whether to warn", t);
        }
        if (wanted != on) {
            on = wanted;
            Log.i(TAG, "alerts without navigation: " + on);
            SpeedCameraAlerts.onPhone(on);
            if (!on) main.post(() -> { NativeCameraUi.phoneOver(); keep(false); });
        }
        if (open) looks.postDelayed(() -> look(app), LOOK_MS);
    }

    /** Going so fast, in km/h. Without navigation Maps lets the screen go dark, and then nothing warns any more. On the main thread. */
    static void driving(double speed) {
        long now = SystemClock.elapsedRealtime();
        if (speed >= DRIVING) drove = now;
        keep(open && drove != 0 && now - drove < STOPPED_MS);
    }

    /** By a view of our own, as Maps has its own say by the window. */
    private static void keep(boolean on) {
        try {
            if (!on) {
                if (awake != null && awake.getParent() instanceof ViewGroup) ((ViewGroup) awake.getParent()).removeView(awake);
                awake = null;
                return;
            }
            Activity map = screen.get();
            if (awake != null || map == null) return;
            View view = new View(map);
            view.setKeepScreenOn(true);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            ((ViewGroup) map.getWindow().getDecorView()).addView(view, new ViewGroup.LayoutParams(1, 1));
            awake = view;
        } catch (Throwable t) {
            Log.w(TAG, "screen not kept on", t);
        }
    }
}
