package app.israel.cinema;

import android.view.animation.Interpolator;

/** One running effect: values moving through keyframes, as element.animate() does on desktop. */
final class Track {
    private final long start;
    private final long duration;
    private final Interpolator easing;
    private final float[][] frames; // {offset, value, value...}

    Track(long start, float duration, Interpolator easing, float[]... frames) {
        this.start = start;
        this.duration = Math.max(1, (long) duration);
        this.easing = easing;
        this.frames = frames;
    }

    boolean done(long now) {
        return now >= start + duration;
    }

    /** The value at {@code index} now, or {@code rest} before it starts and after it ends. */
    float value(int index, long now, float rest) {
        if (now < start || done(now)) return rest;
        float t = easing.getInterpolation((now - start) / (float) duration);
        for (int i = 1; i < frames.length; i++) {
            if (t <= frames[i][0] || i == frames.length - 1) {
                float span = frames[i][0] - frames[i - 1][0];
                float part = span <= 0 ? 1 : Math.max(0, Math.min(1, (t - frames[i - 1][0]) / span));
                float from = frames[i - 1][index + 1];
                return from + (frames[i][index + 1] - from) * part;
            }
        }
        return rest;
    }
}
