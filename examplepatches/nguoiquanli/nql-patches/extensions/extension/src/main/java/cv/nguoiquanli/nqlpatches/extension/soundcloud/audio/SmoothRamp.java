package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

/**
 * Click-free per-sample linear parameter interpolator.
 */
final class SmoothRamp {
    private double value;
    private double target;
    private double step;
    private int left;

    SmoothRamp(double initial) {
        this.value = initial;
        this.target = initial;
    }

    void snap(double newValue) {
        value = newValue;
        target = newValue;
        step = 0.0;
        left = 0;
    }

    void glideTo(double newTarget, int frames) {
        if (frames <= 0 || Math.abs(newTarget - value) < 1e-7) {
            snap(newTarget);
            return;
        }
        target = newTarget;
        step = (newTarget - value) / frames;
        left = frames;
    }

    double next() {
        if (left > 0) {
            if (--left == 0) {
                value = target;
                step = 0.0;
            } else {
                value += step;
            }
        }
        return value;
    }

    double value() {
        return value;
    }

    double target() {
        return target;
    }

    boolean isGliding() {
        return left > 0;
    }
}
