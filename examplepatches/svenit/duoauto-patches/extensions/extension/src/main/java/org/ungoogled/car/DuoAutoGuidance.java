package org.ungoogled.car;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

/**
 * Tells DuoAuto (its Direct mode, which draws its own car screen without Android Auto) the next
 * turn as Maps knows it: the maneuver type, the distances and times. DuoAuto only sees Maps'
 * notification otherwise, which has the instruction's words but not the turn itself. Sent as an
 * explicit broadcast to DuoAuto alone; nothing is sent when DuoAuto is not installed.
 */
final class DuoAutoGuidance {
    private static final String TAG = "UA-CAR-NAV";
    static final String PACKAGE = "com.inspiresw.duoauto";
    static final String ACTION = "com.inspiresw.duoauto.action.NAV_STEP";
    private static final long SAME_MS = 2000; // the same step is said again this often (it ages)

    private static volatile MapsCarNavigation.GuidanceFields fields;
    private static volatile Boolean installed;
    private static boolean readError;
    private static String lastKey = "";
    private static long lastAt;

    private DuoAutoGuidance() {}

    static void publish(Object route) {
        try {
            Context c = application();
            if (c == null || !installed(c)) return;
            Intent i = new Intent(ACTION).setPackage(PACKAGE);
            String key;
            if (route == null) {
                key = "end";
                i.putExtra("active", false);
            } else {
                MapsCarNavigation.GuidanceFields reader = fields;
                if (reader == null) fields = reader = new MapsCarNavigation.GuidanceFields(route.getClass());
                String[] cue = new String[1];
                long[] v = reader.raw(route, cue);
                if (v == null) return;
                i.putExtra("active", true)
                        .putExtra("maneuver", (int) v[0])
                        .putExtra("step_meters", (int) v[1])
                        .putExtra("step_seconds", (int) v[2])
                        .putExtra("remaining_meters", (int) v[3])
                        .putExtra("remaining_seconds", v[4])
                        .putExtra("cue", cue[0])
                        .putExtra("package", c.getPackageName());
                key = v[0] + "|" + v[1] + "|" + v[3] + "|" + cue[0];
            }
            long now = SystemClock.elapsedRealtime();
            synchronized (DuoAutoGuidance.class) {
                if (key.equals(lastKey) && now - lastAt < SAME_MS) return;
                lastKey = key;
                lastAt = now;
            }
            c.sendBroadcast(i);
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!readError) {
                readError = true;
                Log.w(TAG, "Cannot tell DuoAuto the guidance", e);
            }
        }
    }

    private static boolean installed(Context c) {
        Boolean known = installed;
        if (known == null) {
            boolean has;
            try {
                c.getPackageManager().getPackageInfo(PACKAGE, 0);
                has = true;
            } catch (Exception e) {
                has = false;
            }
            installed = known = has;
        }
        return known;
    }

    private static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
