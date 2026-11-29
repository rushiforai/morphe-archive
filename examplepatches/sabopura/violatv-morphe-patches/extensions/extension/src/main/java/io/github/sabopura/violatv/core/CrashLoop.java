package io.github.sabopura.violatv.core;

import java.util.Arrays;

/**
 * Goal R5: when Twitch keeps closing right after it starts, find the ViolaTV feature behind it by
 * halving, and stop that one. A start that ends in a crash within [EARLY_MILLIS] is an early crash.
 * After [CRASHES] early crashes in a row the search begins: each start stops half of the features
 * still suspected (the trial). A start that survives means the culprit is in the trial; one that
 * crashes again means it is among the rest. One feature left is the culprit, stopped until the app
 * is updated. If every suspect is cleared, ViolaTV is not the cause: the search ends and does not
 * start again until the app is updated.
 *
 * This class only decides; Startup keeps the state in SharedPreferences and Guard stops features.
 * A state is immutable and serialises to one line, so a crash between steps cannot leave half of it.
 */
final class CrashLoop {
    static final long EARLY_MILLIS = 10_000;
    static final int CRASHES = 3;

    /** Early crashes in a row while not searching. */
    final int early;
    /** Features still suspected; empty when not searching. */
    final int[] suspects;
    /** Features stopped in the current start of the search. */
    final int[] trial;
    /** The feature found, stopped until the app is updated; [NONE], or [NOT_VIOLATV] after a search that cleared every feature. */
    final int culprit;

    static final int NONE = -1;
    static final int NOT_VIOLATV = -2;

    CrashLoop(int early, int[] suspects, int[] trial, int culprit) {
        this.early = early;
        this.suspects = suspects;
        this.trial = trial;
        this.culprit = culprit;
    }

    static final CrashLoop CLEAR = new CrashLoop(0, new int[0], new int[0], NONE);

    boolean searching() {
        return suspects.length > 0;
    }

    /** At a start that follows an early crash. [candidates] are the features that may be stopped. */
    CrashLoop afterEarlyCrash(int[] candidates) {
        if (culprit == NOT_VIOLATV) return this;
        if (searching()) {
            // The trial was stopped and Twitch still crashed: the culprit is among the rest.
            int[] rest = without(suspects, trial);
            return rest.length == 0 ? new CrashLoop(0, new int[0], new int[0], NOT_VIOLATV) : search(rest);
        }
        int crashes = early + 1;
        if (crashes < CRASHES || candidates.length == 0) return new CrashLoop(crashes, suspects, trial, culprit);
        return search(candidates);
    }

    /** When a start lasted [EARLY_MILLIS] without crashing. */
    CrashLoop survived() {
        if (!searching()) return new CrashLoop(0, suspects, trial, culprit);
        // The trial being stopped kept Twitch alive: the culprit is in it.
        if (trial.length == 1) return new CrashLoop(0, new int[0], new int[0], trial[0]);
        return search(trial);
    }

    /** The features stopped in this process. */
    int[] stopped() {
        if (culprit < 0) return trial;
        int[] all = Arrays.copyOf(trial, trial.length + 1);
        all[trial.length] = culprit;
        return all;
    }

    private CrashLoop search(int[] suspected) {
        return new CrashLoop(0, suspected, Arrays.copyOf(suspected, (suspected.length + 1) / 2), culprit);
    }

    private static int[] without(int[] all, int[] some) {
        return Arrays.stream(all).filter(f -> Arrays.stream(some).noneMatch(s -> s == f)).toArray();
    }

    // region One-line form: "early;suspects;trial;culprit", lists comma-separated.

    String write() {
        return early + ";" + join(suspects) + ";" + join(trial) + ";" + culprit;
    }

    static CrashLoop read(String line) {
        if (line == null) return CLEAR;
        try {
            String[] parts = line.split(";", -1);
            return new CrashLoop(Integer.parseInt(parts[0]), split(parts[1]), split(parts[2]), Integer.parseInt(parts[3]));
        } catch (RuntimeException malformed) {
            return CLEAR;
        }
    }

    private static String join(int[] values) {
        StringBuilder text = new StringBuilder();
        for (int value : values) text.append(text.length() == 0 ? "" : ",").append(value);
        return text.toString();
    }

    private static int[] split(String text) {
        return text.isEmpty() ? new int[0] : Arrays.stream(text.split(",")).mapToInt(Integer::parseInt).toArray();
    }

    // endregion
}
