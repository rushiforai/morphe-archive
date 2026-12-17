package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;

import app.morphe.extension.shared.Utils;

/**
 * Tunnel rhythm (patch "Tunnel rhythm", switch "tunnel_rhythm"): Maps publishes a dead-reckoned position about every
 * second without GPS, as with GPS.
 * <p>
 * Maps' location pipeline (oec in 26.10.120003.E) restarts a timer, "LocationPipeline lackOfGps", after every
 * location input ({@code location_pipeline_gps_timeout_ms}, 1300 ms). With GPS a fix comes first, so positions
 * come every second. Without GPS (tunnels) the timer fires, Maps computes and publishes a position, and only then
 * restarts the timer for another 1300 ms: positions every 1300 ms plus the computing time (measured: 1.5-1.9 s
 * median in nine tunnels), so the arrow gets a new target less often than outside.
 * <p>
 * The timer's start time ({@link #taskStart}) and the delay of the restart ({@link #delay}) pass through here.
 * A restart from within the timer task (on the same thread, within {@link #TASK_WINDOW_MS} of its start) gets
 * {@link #TARGET_MS} minus the time the task has already taken (at least {@link #MIN_MS}, at most Maps' own
 * value): the next timer position comes one second after this one. A restart after a location input keeps
 * Maps' value, so nothing changes while GPS is there. A switch in the "Position and arrow" row
 * ({@link PositionArrow}), applied at once.
 */
public final class TunnelRhythm {
    static final String TAG = "MorpheTunnelRhythm";
    private static final String PREFS = "morphe_tunnel_rhythm";
    private static final String KEY_ON = "on";
    static final long TARGET_MS = 1_000L;
    static final long MIN_MS = 300L;
    /** A restart this soon after the timer task started is the task's own restart. */
    static final long TASK_WINDOW_MS = 1_000L;
    /**
     * A gap is logged (when it reaches this many timer positions, about 5 s without GPS, and when it ends) only from
     * this length: short gaps (a garage entrance, a busy head unit) are only counted, so the log keeps its history.
     */
    static final int LOG_GAP_POSITIONS = 5;
    private static final int MAX_SAMPLES = 256;

    /** The owner's choice, read once; null until read. */
    private static volatile Boolean chosen;
    // Only touched on Maps' location thread (the timer task and the pipeline's restarts run there).
    private static long taskStartMs;
    private static Thread taskThread;
    // Written on Maps' location thread, read by the report.
    private static volatile int gapPositions;
    private static volatile long gapStartMs;
    /** elapsedRealtime of the last restart after a location input, whatever the switch; 0 before one. */
    private static volatile long lastInputMs;
    private static final long[] taskMs = new long[MAX_SAMPLES];
    private static int taskCount;
    // For the report.
    private static volatile int gaps, shortened, longestGapS;
    private static volatile long lastGapAt;

    private TunnelRhythm() {
    }

    /** Injection point: the start of Maps' "LocationPipeline lackOfGps" timer task. */
    public static void taskStart() {
        taskStartMs = SystemClock.elapsedRealtime();
        taskThread = Thread.currentThread();
    }

    /** Injection point: the delay (ms) with which Maps' pipeline restarts the lackOfGps timer. */
    public static long delay(long maps) {
        try {
            long now = SystemClock.elapsedRealtime();
            boolean fromTask = taskThread == Thread.currentThread() && taskStartMs > 0 && now - taskStartMs <= TASK_WINDOW_MS;
            taskThread = null;
            // For the problem report: when Maps last had any location input, with the switch on or off.
            if (!fromTask) lastInputMs = now;
            if (!enabled()) {
                // Off (safe mode or the owner's switch): Maps' value, nothing counted or logged.
                gapPositions = 0;
                taskCount = 0;
                return maps;
            }
            if (!fromTask) {
                if (gapPositions > 0) gapEnded(now);
                return maps;
            }
            long spent = now - taskStartMs;
            if (taskCount < MAX_SAMPLES) taskMs[taskCount++] = spent;
            if (gapPositions++ == 0) gapStartMs = taskStartMs;
            long result = choose(maps, spent);
            if (result != maps) shortened++;
            if (gapPositions == LOG_GAP_POSITIONS) {
                ReportLog.i(TAG, "no GPS for " + (now - gapStartMs) / 1000 + " s: a position every " + TARGET_MS
                        + " ms (Maps: every " + maps + " ms + computing, " + spent + " ms this time)");
            }
            return result;
        } catch (Throwable error) {
            return maps;
        }
    }

    /** The restart delay from within the timer task: one second after the task started, within MIN_MS..maps. Plain Java. */
    static long choose(long maps, long spent) {
        return Math.max(Math.min(MIN_MS, maps), Math.min(maps, TARGET_MS - spent));
    }

    private static void gapEnded(long now) {
        long seconds = (now - gapStartMs) / 1000;
        gaps++;
        lastGapAt = System.currentTimeMillis();
        if (seconds > longestGapS) longestGapS = (int) Math.min(Integer.MAX_VALUE, seconds);
        if (gapPositions >= LOG_GAP_POSITIONS) {
            long[] sorted = Arrays.copyOf(taskMs, taskCount);
            Arrays.sort(sorted);
            long median = sorted.length == 0 ? 0 : sorted[sorted.length / 2];
            long max = sorted.length == 0 ? 0 : sorted[sorted.length - 1];
            ReportLog.i(TAG, "location input again after " + seconds + " s: " + gapPositions
                    + " timer positions, computing median " + median + " ms max " + max + " ms");
        }
        gapPositions = 0;
        taskCount = 0;
    }

    /** The safe-mode switch and the owner's choice. */
    static boolean enabled() {
        if (!SafeMode.on(SafeMode.TUNNEL_RHYTHM)) return false;
        Boolean value = chosen;
        if (value != null) return value;
        Context context = Utils.isContextSet() ? Utils.getContext() : null;
        if (context == null) return true;
        value = chosen(context);
        chosen = value;
        return value;
    }

    /** The owner's choice in the "Position and arrow" row, on by default. */
    static boolean chosen(Context context) {
        return prefs(context).getBoolean(KEY_ON, true);
    }

    static void setChosen(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_ON, value).apply();
        chosen = value;
        ReportLog.i(TAG, "switch -> " + (value ? "on" : "off"));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /**
     * For the problem report (main process). Also: the seconds since Maps' last location input (null before one) and a
     * gap still open now (its seconds and timer positions; 0 without one), which "gaps" counts only once it ends.
     */
    static JSONObject report(Context context) throws JSONException {
        long last = lastGapAt, now = SystemClock.elapsedRealtime(), input = lastInputMs, openSince = gapStartMs;
        int open = gapPositions;
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.TUNNEL_RHYTHM) && chosen(context))
                .put("chosen", chosen(context))
                .put("gaps", gaps)
                .put("shortened", shortened)
                .put("longest_gap_s", longestGapS)
                .put("last_gap_at", last != 0 ? ReportBuilder.formatUtc(last) : JSONObject.NULL)
                .put("last_input_age_s", input != 0 ? (Object) ((now - input) / 1000) : JSONObject.NULL)
                .put("gap_now_s", open > 0 && openSince > 0 ? (now - openSince) / 1000 : 0)
                .put("gap_now_positions", open);
    }
}
