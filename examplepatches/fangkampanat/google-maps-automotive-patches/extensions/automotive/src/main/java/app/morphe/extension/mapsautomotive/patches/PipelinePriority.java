package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.shared.Utils;

/**
 * Position priority (patch "Position priority", switch "pipeline_priority"): Maps' location threads get CPU before
 * other work on a loaded head unit.
 * <p>
 * Maps starts each of its named threads with a fixed priority (nice value) from one table: "Location"
 * (the location pipeline: fixes, dead reckoning, road snapping, publishing positions) 4, "Sensors" (gyro,
 * accelerometer, car speed) 2, "NavInternal" and "NavState" (route guidance) 10. A busy app at nice 0,
 * such as a camera recorder, then wins the CPU, and Maps publishes positions seconds late
 * (on a BYD Seal: median 0.35-0.76 s, up to 7.5 s with camera recording on; 0.06-0.26 s with
 * it off). The location threads do little work per fix, so running them first costs little.
 * <p>
 * The patch passes each thread's priority through {@link #priority} where Maps sets it: as a pooled thread
 * starts (on that thread, which already has its name), and when Maps creates a looper thread ("Sensors"). On:
 * "Location" and "Sensors" -4 (Android's display priority, as Maps' own RenderThread), "NavInternal" and
 * "NavState" 0. Off: Maps' own values. A switch in the "Position and arrow" row ({@link PositionArrow}); a
 * change applies the next time Maps starts.
 */
public final class PipelinePriority {
    static final String TAG = "MorphePipelinePriority";
    private static final String PREFS = "morphe_pipeline_priority";
    private static final String KEY_ON = "on";

    private static volatile int raised, kept;
    private static volatile String raisedThreads = "";

    private PipelinePriority() {
    }

    /** The priority for one of Maps' threads by name, or null to keep Maps' own. */
    static Integer boosted(String thread) {
        switch (thread) {
            case "Location":
            case "Sensors":
                return Process.THREAD_PRIORITY_DISPLAY; // -4
            case "NavInternal":
            case "NavState":
                return Process.THREAD_PRIORITY_DEFAULT; // 0
            default:
                return null;
        }
    }

    /** Injection point: the priority Maps is about to set on the current (just started) thread. */
    public static int priority(int maps) {
        return priority(Thread.currentThread().getName(), maps);
    }

    /** Injection point: the priority Maps gives a looper thread of this name when it creates it. */
    public static int priority(String name, int maps) {
        try {
            if (name == null) return maps;
            Integer boosted = boosted(name);
            if (boosted == null || boosted >= maps) return maps;
            if (!enabled()) {
                kept++;
                ReportLog.i(TAG, name + " thread: Maps' priority " + maps + " (switched off)");
                return maps;
            }
            raised++;
            noteThread(name);
            ReportLog.i(TAG, name + " thread: priority " + maps + " -> " + boosted);
            return boosted;
        } catch (Throwable error) {
            return maps;
        }
    }

    private static synchronized void noteThread(String name) {
        for (String known : raisedThreads.split(",")) if (known.equals(name)) return;
        raisedThreads = raisedThreads.isEmpty() ? name : raisedThreads + "," + name;
    }

    /** The safe-mode switch and the owner's choice. A thread that starts before Maps has a context counts as chosen. */
    static boolean enabled() {
        if (!SafeMode.on(SafeMode.PIPELINE_PRIORITY)) return false;
        Context context = Utils.isContextSet() ? Utils.getContext() : null;
        return context == null || chosen(context);
    }

    /** The owner's choice in the "Position and arrow" row, on by default. */
    static boolean chosen(Context context) {
        return prefs(context).getBoolean(KEY_ON, true);
    }

    static void setChosen(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_ON, on).apply();
        ReportLog.i(TAG, "switch -> " + (on ? "on" : "off") + " (applies when Maps starts next)");
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.PIPELINE_PRIORITY) && chosen(context))
                .put("chosen", chosen(context))
                .put("raised", raised)
                .put("kept", kept)
                .put("threads", raisedThreads);
    }
}
