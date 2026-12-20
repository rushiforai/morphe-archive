package app.tweakbox.extension.reddit;

import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.View;

import java.nio.charset.StandardCharsets;

/** The dev patch replaces selection(). A stable build never accepts a recording request. */
public final class Diagnostics {
    // Read once at a control creation site. No monitor, listeners or timers until explicit opt-in.
    static volatile boolean RECORDING;
    private static ControlMonitor monitor;
    private static volatile DiagnosticTrace trace;
    private Diagnostics() {}

    private static String selection() { return null; }
    static void fill(SettingsPage page, android.widget.LinearLayout list) { DiagnosticSettings.fill(page, list); }
    static boolean available() { return selection() != null; }
    static boolean enabled() { return RECORDING; }

    static void record(boolean on) {
        RECORDING = false;
        if (monitor != null) monitor.close();
        monitor = null;
        DiagnosticTrace previous = trace;
        trace = null;
        if (previous != null) previous.record(false, SystemClock.elapsedRealtime());
        if (!on || !available()) return;
        monitor = new ControlMonitor();
        trace = new DiagnosticTrace();
        trace.record(true, SystemClock.elapsedRealtime());
        RECORDING = true;
        event("Recording started");
    }

    static void event(String message) {
        DiagnosticTrace current = trace;
        if (current != null) current.add(SystemClock.elapsedRealtime(), message);
    }

    static String report(Context context) {
        if (!enabled()) return "";
        String version = "unknown";
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) { }
        android.util.DisplayMetrics screen = context.getResources().getDisplayMetrics();
        return "Tweakbox " + BuildConfig.BUNDLE_VERSION + " / Reddit " + version
                + "\nAndroid API " + Build.VERSION.SDK_INT + " " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nDisplay " + screen.widthPixels + "x" + screen.heightPixels + " dpi=" + screen.densityDpi
                + " font=" + context.getResources().getConfiguration().fontScale
                + " holdMs=" + android.view.ViewConfiguration.getLongPressTimeout()
                + "\n\n" + trace.report() + "\n" + monitor.text() + "\n\nSelected patches (success not verified)\n"
                + new String(Base64.decode(selection(), Base64.DEFAULT), StandardCharsets.UTF_8);
    }

    // Called at Compose entry only in dev. Never retain the event or record raw touch coordinates.
    public static void touch(View host, MotionEvent input) {
        if (!enabled()) return;
        try {
            int action = input.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_UP
                    && action != MotionEvent.ACTION_CANCEL) return;
            View button = ChatSearch.roomButton();
            if (button == null || !button.isAttachedToWindow() || button.getRootView() != host.getRootView()) return;
            int[] origin = new int[2];
            button.getLocationOnScreen(origin);
            if (button.getWidth() == 0 || button.getHeight() == 0) {
                if (action == MotionEvent.ACTION_DOWN) event("room button has empty bounds");
                return;
            }
            float x = input.getRawX() - origin[0], y = input.getRawY() - origin[1];
            if (Math.abs(y - button.getHeight() / 2f) > button.getHeight()) return;
            boolean hit = x >= 0 && x < button.getWidth() && y >= 0 && y < button.getHeight();
            event("header " + MotionEvent.actionToString(action) + " target=" + (hit ? "search" : "other")
                    + " shown=" + button.isShown() + " clickable=" + button.isClickable()
                    + " enabled=" + button.isEnabled() + " obscured="
                    + ((input.getFlags() & MotionEvent.FLAG_WINDOW_IS_OBSCURED) != 0));
        } catch (RuntimeException ignored) {
            event("Header observation failed");
        }
    }

    static void watch(View view, String role) {
        monitor.watch(view, role, false);
    }

    static void delegated(View view, String role) {
        monitor.watch(view, role, true);
    }

    static void dialog(android.app.AlertDialog dialog) {
        monitor.dialog(dialog);
    }
}
