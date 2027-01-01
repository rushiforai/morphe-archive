package app.morphe.extension.mapsautomotive.patches;

import android.os.SystemClock;

/**
 * Why Maps does or does not take up the last trip as it starts, for the problem report (part of the core patch). Maps
 * decides that by itself and keeps the reason in memory only. Nothing is changed.
 */
@SuppressWarnings("unused")
public final class RouteRestore {
    private static final String TAG = "MorpheRouteRestore";
    /** Maps' own step numbers. */
    private static final int WAITS = 1, LOOKS = 2, READS = 3, ASKS_GOOGLE = 7;

    private static long since;
    private static String steps = "";

    private RouteRestore() {
    }

    /** Injection point: Maps is at [step] of taking up the last trip. Some ends come without {@link #outcome}. */
    public static synchronized void step(int step) {
        if (step == WAITS) {
            steps = "";
            ReportLog.i(TAG, "Maps will look for the last trip");
        } else if (step == LOOKS) {
            since = SystemClock.elapsedRealtime();
            // A new attempt, unless this one waited first.
            if (!steps.equals(String.valueOf(WAITS))) steps = "";
            ReportLog.i(TAG, "Maps looks for the last trip");
        } else if (step == READS) {
            ReportLog.i(TAG, "Maps reads the last trip");
        } else if (step == ASKS_GOOGLE) {
            ReportLog.i(TAG, "Maps asks Google for the last trip's route again");
        }
        steps += (steps.isEmpty() ? "" : ",") + step;
    }

    /** Injection point: Maps' own name for how it ended. */
    public static synchronized void outcome(Object outcome) {
        String name = outcome instanceof Enum ? ((Enum<?>) outcome).name() : String.valueOf(outcome);
        ReportLog.i(TAG, "last trip: " + name + ", steps " + (steps.isEmpty() ? "none" : steps)
                + (since == 0 ? "" : ", " + (SystemClock.elapsedRealtime() - since) + " ms"));
    }
}
