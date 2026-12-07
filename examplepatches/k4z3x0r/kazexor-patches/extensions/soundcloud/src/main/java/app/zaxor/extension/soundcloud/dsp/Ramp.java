// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/dsp/Ramp.java
// Java / Pure JVM DSP / Click-free linear parameter glide
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.dsp;

final class Ramp {
    private double value;
    private double target;
    private double step;
    private int left;

    Ramp(double initial) {
        this.value = initial;
        this.target = initial;
    }

    void snap(double newValue) {
        value = newValue;
        target = newValue;
        step = 0;
        left = 0;
    }

    void glideTo(double newTarget, int frames) {
        if (frames <= 0) {
            snap(newTarget);
            return;
        }
        target = newTarget;
        step = (newTarget - value) / frames;
        left = frames;
    }

    double next() {
        if (left > 0) {
            value = --left == 0 ? target : value + step;
        }
        return value;
    }

    double value() {
        return value;
    }

    boolean isGliding() {
        return left > 0;
    }
}
