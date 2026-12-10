package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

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
    private static final Map<Class<?>, Method> SETTERS = new ConcurrentHashMap<>();

    /** Last zoom controller seen by {@link #capture}, driven by the zoom button. */
    private static volatile Object zoomController;
    private static volatile float capturedMinZoom;
    private static volatile float capturedMaxZoom;
    private static volatile Field stateHolderField;
    private static volatile boolean stateHolderResolved;
    private static volatile Field ratioReferenceField;
    private static volatile boolean ratioReferenceResolved;
    private static volatile Field zoomValueField;
    private static volatile boolean zoomValueResolved;

    private LocketCameraZoom() {
    }

    /**
     * Clamps a zoom ratio request to the lens range reported by CameraX
     * (Locket 2.2.0). Out-of-range requests are rejected by CameraX and can
     * leave the preview stuck, so every request is pulled into range here.
     */
    public static float clampRatio(float requested, float minZoom, float maxZoom) {
        if (Float.isNaN(requested) || Float.isInfinite(requested)
                || Float.isNaN(minZoom) || Float.isNaN(maxZoom)
                || !(maxZoom >= minZoom)) {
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
    }

    /**
     * Remembers the zoom controller and its reported range (called from the
     * clamp site in CameraX's setter) so the zoom button can drive it later.
     */
    public static void capture(Object controller, float minZoom, float maxZoom) {
        if (controller == null) {
            return;
        }
        zoomController = controller;
        capturedMinZoom = minZoom;
        capturedMaxZoom = maxZoom;
    }

    public static float capturedMinZoom() {
        return capturedMinZoom;
    }

    public static float capturedMaxZoom() {
        return capturedMaxZoom;
    }

    /** Applies a zoom ratio through the captured controller, if any. */
    public static boolean applyRatio(float ratio) {
        Object controller = zoomController;
        if (controller == null || Float.isNaN(ratio) || Float.isInfinite(ratio)) {
            return false;
        }
        Method setter = setterFor(controller.getClass());
        if (setter == null) {
            return false;
        }
        try {
            setter.invoke(controller, ratio);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Current ratio from the controller's zoom-state holder, or NaN. */
    public static float currentRatio() {
        Object controller = zoomController;
        if (controller == null) {
            return Float.NaN;
        }
        try {
            Field holder = stateHolderField(controller.getClass());
            Object state = holder != null ? holder.get(controller) : null;
            if (state == null) {
                return Float.NaN;
            }
            Field reference = ratioReferenceField(state.getClass());
            Object holder2 = reference != null ? reference.get(state) : null;
            Object value = holder2 instanceof AtomicReference
                    ? ((AtomicReference<?>) holder2).get()
                    : holder2;
            if (value == null) {
                return Float.NaN;
            }
            Field ratio = zoomValueField(value.getClass());
            return ratio != null && ratio.getType() == float.class
                    ? ratio.getFloat(value)
                    : Float.NaN;
        } catch (Throwable ignored) {
            return Float.NaN;
        }
    }

    private static Method setterFor(Class<?> type) {
        Method cached = SETTERS.get(type);
        if (cached != null) {
            return cached;
        }
        Method found = null;
        try {
            found = type.getMethod("e", float.class);
        } catch (Throwable ignored) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.getParameterCount() == 1
                        && method.getParameterTypes()[0] == float.class) {
                    method.setAccessible(true);
                    found = method;
                    break;
                }
            }
        }
        if (found != null) {
            SETTERS.put(type, found);
        }
        return found;
    }

    private static Field stateHolderField(Class<?> cls) {
        if (!stateHolderResolved) {
            stateHolderField = findField(cls, "i");
            stateHolderResolved = true;
        }
        return stateHolderField;
    }

    private static Field ratioReferenceField(Class<?> cls) {
        if (!ratioReferenceResolved) {
            ratioReferenceField = findField(cls, "i");
            ratioReferenceResolved = true;
        }
        return ratioReferenceField;
    }

    private static Field zoomValueField(Class<?> cls) {
        if (!zoomValueResolved) {
            zoomValueField = findField(cls, "a");
            zoomValueResolved = true;
        }
        return zoomValueField;
    }

    private static Field findField(Class<?> cls, String name) {
        try {
            Field field = cls.getField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException | SecurityException e) {
            return null;
        }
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
