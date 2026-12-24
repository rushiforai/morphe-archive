package io.github.xxlc.extension.grok;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Playback speed cycling, label formatting, and active-seekbar ownership tracking for the
 * Imagine media viewer speed pill. Order starts at 1x so common faster speeds (1.25x, 1.5x, 2x)
 * are 1-3 taps away, followed by slow-motion speeds (0.5x, 0.75x) and back to 1x.
 */
public final class VideoSpeedHelper {
    private static final float[] SPEEDS = {1.0f, 1.25f, 1.5f, 2.0f, 0.5f, 0.75f};
    private static final String[] LABELS = {"1x", "1.25x", "1.5x", "2x", "0.5x", "0.75x"};
    private static final WeakHashMap<Object, Integer> LIVE_CONTROLLERS = new WeakHashMap<>();
    private static WeakReference<Object> latestControllerRef;

    private VideoSpeedHelper() {}

    public static String initialLabel() {
        return "1x";
    }

    public static float nextSpeed(String currentLabel) {
        int idx = indexOfLabel(currentLabel);
        int next = (idx + 1) % SPEEDS.length;
        return SPEEDS[next];
    }

    public static float parseSpeed(String label) {
        int idx = indexOfLabel(label);
        return idx >= 0 ? SPEEDS[idx] : 1.0f;
    }

    public static String formatSpeed(float speed) {
        for (int i = 0; i < SPEEDS.length; i++) {
            if (Math.abs(SPEEDS[i] - speed) < 0.01f) {
                return LABELS[i];
            }
        }
        return "1x";
    }

    public static synchronized void syncActive(Object controller, float speed) {
        latestControllerRef = controller != null ? new WeakReference<>(controller) : null;
    }

    public static synchronized void onSeekbarRemembered(Object controller) {
        if (controller != null) {
            Integer prev = LIVE_CONTROLLERS.get(controller);
            LIVE_CONTROLLERS.put(controller, prev == null ? 1 : prev + 1);
        }
    }

    public static synchronized boolean shouldResetOnDispose(Object controller) {
        if (controller != null) {
            Integer prev = LIVE_CONTROLLERS.get(controller);
            if (prev != null) {
                if (prev <= 1) {
                    LIVE_CONTROLLERS.remove(controller);
                } else {
                    LIVE_CONTROLLERS.put(controller, prev - 1);
                }
            }
        }
        Object latest = latestControllerRef != null ? latestControllerRef.get() : null;
        if (latest == controller) {
            latestControllerRef = null;
            latest = null;
        }
        return LIVE_CONTROLLERS.isEmpty() && latest == null;
    }

    private static int indexOfLabel(String label) {
        if (label != null) {
            for (int i = 0; i < LABELS.length; i++) {
                if (LABELS[i].equals(label)) {
                    return i;
                }
            }
        }
        return 0;
    }
}
