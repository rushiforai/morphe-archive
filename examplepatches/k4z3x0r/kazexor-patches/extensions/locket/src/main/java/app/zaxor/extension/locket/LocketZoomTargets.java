/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.util.List;

/** Picks the next configured ratio using the camera's display zoom coordinates. */
final class LocketZoomTargets {
    // A reported ratio may be quantized slightly below a requested stop.
    static final float CURRENT_RATIO_TOLERANCE = 0.005f;

    private LocketZoomTargets() {}

    /**
     * The alternate range is optional. Supply it only when the host can switch to that
     * lens and bounds are known in the same coordinate system as the active lens.
     * A missing target returns NaN. A single valid stop remains the target after wrap.
     */
    static float next(List<Float> stops, float current, float activeMin, float activeMax,
                      float alternateMin, float alternateMax) {
        if (stops == null || !validRange(activeMin, activeMax) || !positiveFinite(current)
                || current < activeMin - CURRENT_RATIO_TOLERANCE
                || current > activeMax + CURRENT_RATIO_TOLERANCE) {
            return Float.NaN;
        }
        boolean alternateAvailable = validRange(alternateMin, alternateMax);
        float first = Float.POSITIVE_INFINITY;
        float next = Float.POSITIVE_INFINITY;
        for (Float ratio : stops) {
            if (ratio == null || !positiveFinite(ratio)) continue;
            if (!contains(ratio, activeMin, activeMax)
                    && !(alternateAvailable && contains(ratio, alternateMin, alternateMax))) {
                continue;
            }
            first = Math.min(first, ratio);
            if (ratio - current > CURRENT_RATIO_TOLERANCE) {
                next = Math.min(next, ratio);
            }
        }
        if (Float.isFinite(next)) return next;
        return Float.isFinite(first) ? first : Float.NaN;
    }

    private static boolean validRange(float min, float max) {
        return positiveFinite(min) && positiveFinite(max) && min <= max;
    }

    private static boolean positiveFinite(float ratio) {
        return Float.isFinite(ratio) && ratio > 0f;
    }

    private static boolean contains(float ratio, float min, float max) {
        return ratio >= min && ratio <= max;
    }
}
