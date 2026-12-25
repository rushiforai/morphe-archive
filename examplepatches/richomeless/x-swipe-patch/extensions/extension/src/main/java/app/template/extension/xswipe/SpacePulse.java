package app.template.extension.xswipe;

import android.os.SystemClock;
import android.util.Log;

import java.util.HashMap;

/**
 * Size of a speaker's picture in a Space, from the voice level X reports (0..1).
 * The level's range differs between hosting and listening, so it is measured against the
 * speaker's own recent loudest voice instead of a fixed number.
 */
@SuppressWarnings("unused")
public final class SpacePulse {
    private static final float MUTED = 1.00f;
    private static final float OPEN_MIC = 1.05f;
    private static final float QUIET = 1.07f;
    private static final float LOUD = 1.20f;

    /** Levels at or below this are silence. */
    private static final float NOISE = 0.02f;
    /** The reference never drops under this, so faint noise does not look loud. */
    private static final float MIN_PEAK = 0.15f;
    /** How fast an old loud moment is forgotten. */
    private static final float PEAK_MEMORY_MS = 8000f;

    /** userId -> {recent peak, time of the last update}. Used on the main thread only. */
    private static final HashMap<Long, float[]> PEAKS = new HashMap<>();
    private static final long START = SystemClock.uptimeMillis();

    public static float scale(long userId, boolean muted, float level) {
        if (muted) return MUTED;
        if (!(level > NOISE)) return OPEN_MIC;

        float now = SystemClock.uptimeMillis() - START;
        float[] state = PEAKS.get(userId);
        if (state == null) {
            state = new float[]{MIN_PEAK, now};
            PEAKS.put(userId, state);
        }
        float faded = state[0] * (float) Math.exp(-(now - state[1]) / PEAK_MEMORY_MS);
        state[0] = Math.max(level, Math.max(MIN_PEAK, faded));
        state[1] = now;

        float loudness = Math.min(1f, (level - NOISE) / (state[0] - NOISE));
        Log.d("XSPulse", "level=" + level + " peak=" + state[0]);
        return QUIET + (LOUD - QUIET) * loudness;
    }
}
