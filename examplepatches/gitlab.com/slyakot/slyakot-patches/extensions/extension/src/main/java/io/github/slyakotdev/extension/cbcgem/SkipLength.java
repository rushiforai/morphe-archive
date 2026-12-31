package io.github.slyakotdev.extension.cbcgem;

import android.content.Context;

/** How far the CBC Gem player's rewind and fast-forward buttons jump. */
@SuppressWarnings("unused")
public final class SkipLength {
    static final int[] LENGTHS = {5, 10, 15, 20, 30, 45, 60};
    /** CBC's own length, which its button pictures and labels show. */
    private static final int ORIGINAL = 15;

    private SkipLength() {
    }

    public static int rewindSeconds() {
        return seconds(PatchPreferences.REWIND, 10);
    }

    public static int forwardSeconds() {
        return seconds(PatchPreferences.FORWARD, 30);
    }

    /** One press left (negative) or right on the TV player's seek bar, as a kotlin.time.Duration. */
    public static long tvStep(int steps) {
        return (steps < 0 ? rewindSeconds() : forwardSeconds()) * 2_000_000_000L;
    }

    public static long rewindMillis() {
        return rewindSeconds() * 1000L;
    }

    public static long forwardMillis() {
        return forwardSeconds() * 1000L;
    }

    /** The picture for the rewind button, instead of the app's own. */
    public static int rewindIcon(int original) {
        return icon("rewind", rewindSeconds(), original);
    }

    public static int forwardIcon(int original) {
        return icon("forward", forwardSeconds(), original);
    }

    /** The label that screen readers speak. */
    public static String rewindLabel(String original) {
        return label(original, rewindSeconds());
    }

    public static String forwardLabel(String original) {
        return label(original, forwardSeconds());
    }

    private static int seconds(String key, int fallback) {
        try {
            return PatchPreferences.number(key, fallback);
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static int icon(String name, int seconds, int original) {
        if (seconds == ORIGINAL) {
            return original;
        }
        try {
            Context context = PatchPreferences.context();
            int id = context.getResources()
                    .getIdentifier("slyakot_" + name + "_" + seconds, "raw", context.getPackageName());
            return id == 0 ? original : id;
        } catch (RuntimeException e) {
            return original;
        }
    }

    private static String label(String original, int seconds) {
        return original == null ? null : original.replace(String.valueOf(ORIGINAL), String.valueOf(seconds));
    }
}
