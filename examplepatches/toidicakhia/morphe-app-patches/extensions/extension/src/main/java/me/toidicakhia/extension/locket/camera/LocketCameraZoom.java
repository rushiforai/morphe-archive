package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Clamps camera zoom requests to the active lens's hardware range.
 *
 * <p>Locket's JS zoom data is not always reliable (some cameras report
 * {@code maxZoom <= 1} even though the native controller accepts larger
 * ratios), so the clamp only engages when the controller reports a usable
 * {@code maxZoom > 1}. Out-of-range requests can otherwise leave the preview
 * stuck at 1x or wedge the camera session.
 */
@SuppressWarnings("unused")
public final class LocketCameraZoom {

    private static final String TAG = "LocketCameraZoom";
    private static final Map<Class<?>, Method[]> METHODS = new ConcurrentHashMap<>();

    private LocketCameraZoom() {
    }

    /** Hooked at the start of {@code HybridCameraController.setZoom(double)}. */
    public static double clamp(Object controller, double requested) {
        if (controller == null || Double.isNaN(requested) || Double.isInfinite(requested)) {
            return requested;
        }

        Method[] methods = methodsFor(controller.getClass());
        if (methods == null) {
            return requested;
        }

        try {
            double minZoom = ((Double) methods[0].invoke(controller)).doubleValue();
            double maxZoom = ((Double) methods[1].invoke(controller)).doubleValue();
            if (!(maxZoom > 1.0) || !(minZoom >= 0.0) || !(maxZoom >= minZoom)) {
                return requested;
            }
            if (requested < minZoom) {
                LocketLogger.d(TAG, "Zoom " + requested + " clamped to " + minZoom
                        + " (range " + minZoom + "-" + maxZoom + ")");
                return minZoom;
            }
            if (requested > maxZoom) {
                LocketLogger.d(TAG, "Zoom " + requested + " clamped to " + maxZoom
                        + " (range " + minZoom + "-" + maxZoom + ")");
                return maxZoom;
            }
            return requested;
        } catch (Throwable ignored) {
            return requested;
        }
    }

    private static Method[] methodsFor(Class<?> type) {
        Method[] cached = METHODS.get(type);
        if (cached != null) {
            return cached.length == 0 ? null : cached;
        }
        try {
            Method min = type.getMethod("getMinZoom");
            Method max = type.getMethod("getMaxZoom");
            Method[] methods = new Method[]{min, max};
            METHODS.put(type, methods);
            return methods;
        } catch (Throwable ignored) {
            METHODS.put(type, new Method[0]);
            return null;
        }
    }
}
