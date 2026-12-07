package io.github.sabopura.violatv.core;

/**
 * The contract of every hook entry: an entry that throws returns its hook's "do nothing" answer, so
 * Twitch carries on as if ViolaTV were not there (goal R5). With self-repair on, the feature also
 * stops for the rest of the process, so a broken feature costs one error instead of one per call.
 * Gate G4 checks that every entry catches everything and lands here.
 */
public final class Guard {
    public static final String TAG = "ViolaTV";
    private static final boolean[] FAILED = new boolean[Features.COUNT];
    /** The first error of each feature in this process, its type and the start of its message, cleaned (Journal.brief); null for none. */
    private static final String[] ERROR = new String[Features.COUNT];

    private Guard() {
    }

    /** Whether [feature] has failed in this process and self-repair turned it off. */
    public static boolean failed(int feature) {
        return FAILED[feature];
    }

    /** The first error [feature] hit in this process (its type and the start of its message), or null: what the health list says. */
    public static String error(int feature) {
        return ERROR[feature];
    }

    /** Stops [features] for this process without an error: the crash-loop search (CrashLoop) chose them. */
    static synchronized void stop(int[] features) {
        for (int feature : features) FAILED[feature] = true;
    }

    /** Records an error of [feature]. Called from the catch block of a hook entry. */
    public static synchronized void failed(int feature, Throwable error) {
        if (FAILED[feature]) return;
        if (ERROR[feature] == null) ERROR[feature] = Journal.brief(error);
        boolean repair = Settings.enabled(Features.CORE_SELF_REPAIR);
        FAILED[feature] = repair;
        Journal.error(Features.KEYS[feature] + (repair ? " failed and is off until the app restarts" : " failed"), error);
        Trace.failed(feature, error);
        if (repair) StopNotice.show(feature);
    }
}
