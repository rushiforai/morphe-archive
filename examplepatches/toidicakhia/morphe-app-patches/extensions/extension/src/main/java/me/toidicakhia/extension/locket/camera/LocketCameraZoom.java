package me.toidicakhia.extension.locket.camera;

import android.hardware.camera2.CameraCharacteristics;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Clamps camera zoom requests to the active lens's hardware range and keeps
 * the per-lens controllers the zoom button drives.
 *
 * <p>Locket recreates CameraX controllers when the preview flips lenses or
 * changes mode, and a controller from the previous lens rejects every zoom
 * request. All constructed controllers are therefore remembered, and the
 * button drives the one whose capture session is open (the lens on screen).
 * The clamp itself keeps out-of-range requests from leaving the preview stuck
 * or wedging the camera session.
 */
@SuppressWarnings("unused")
public final class LocketCameraZoom {

    private static final String TAG = "LocketCameraZoom";
    private static final Map<Class<?>, Method[]> METHODS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> SETTERS = new ConcurrentHashMap<>();
    /** Set while the button invokes a setter, so failed probes do not stick. */
    private static final ThreadLocal<Boolean> APPLYING = new ThreadLocal<>();

    /**
     * A CameraX zoom controller with the lens range it reported. Locket
     * recreates controllers when the camera flips or the mode changes, so
     * the button picks the one matching the preview instead of always using
     * the last constructed instance.
     */
    private static final class ZoomController {
        final Object instance;
        final float minZoom;
        final float maxZoom;
        final int facing;

        ZoomController(Object instance, float minZoom, float maxZoom, int facing) {
            this.instance = instance;
            this.minZoom = minZoom;
            this.maxZoom = maxZoom;
            this.facing = facing;
        }
    }

    /** Every controller seen in this process, newest last. */
    private static final List<ZoomController> TRACKED = new ArrayList<>();
    /** Bound a fixed number of stale controllers so this cannot grow forever. */
    private static final int MAX_TRACKED = 16;
    /** Most recently constructed controller (possibly for another lens). */
    private static volatile ZoomController lastController;
    /** Controller last driven by Locket or successfully driven by the button. */
    private static volatile ZoomController activeController;
    private static volatile ZoomController frontController;
    private static volatile ZoomController backController;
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
     * (Locket 2.2.3). Out-of-range requests are rejected by CameraX and can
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
     * Remembers a controller seen at construction. Called from the clamp
     * patch's constructor hook.
     */
    public static void capture(Object controller, float minZoom, float maxZoom) {
        remember(controller, minZoom, maxZoom, false);
    }

    /**
     * Remembers a controller that Locket (or the button) is actually driving.
     * Called from the clamp site in CameraX's setter so the button can prefer
     * the lens that just zoomed.
     */
    public static void captureActive(Object controller, float minZoom, float maxZoom) {
        remember(controller, minZoom, maxZoom, true);
    }

    private static void remember(
            Object controller, float minZoom, float maxZoom, boolean active) {
        if (controller == null || Boolean.TRUE.equals(APPLYING.get())) {
            // The button's own probe should not replace the known-good lens
            // slots when CameraX rejects it.
            return;
        }
        ZoomController captured = null;
        synchronized (TRACKED) {
            for (int i = 0; i < TRACKED.size(); i++) {
                if (TRACKED.get(i).instance == controller) {
                    captured = TRACKED.get(i);
                    break;
                }
            }
            if (captured == null) {
                // Keep every controller: a later construction for the same
                // lens is not necessarily the one bound to the preview.
                // Locket prewarms controllers (notably on Samsung), and
                // dropping the bound one loses the only object whose CameraX
                // session is still open. The list is pruned of closed,
                // inactive entries once it grows past the cap.
                if (TRACKED.size() >= MAX_TRACKED) {
                    pruneTracked();
                }
                captured = new ZoomController(
                        controller, minZoom, maxZoom, lensFacing(controller));
                TRACKED.add(captured);
            }
        }
        lastController = captured;
        if (captured.facing == CameraCharacteristics.LENS_FACING_FRONT) {
            frontController = captured;
        } else if (captured.facing == CameraCharacteristics.LENS_FACING_BACK) {
            backController = captured;
        }
        if (active) {
            activeController = captured;
        }
    }

    /** Drops closed controllers that are not otherwise referenced. */
    private static void pruneTracked() {
        synchronized (TRACKED) {
            // Prune only when the live session is known, so startup bursts
            // of prewarmed controllers cannot drop the one that is about to
            // be bound to the preview.
            boolean live = false;
            for (int i = 0; i < TRACKED.size(); i++) {
                if (hasOpenSession(TRACKED.get(i))) {
                    live = true;
                    break;
                }
            }
            if (!live && TRACKED.size() <= MAX_TRACKED) {
                return;
            }
            for (int i = TRACKED.size() - 1; i >= 0; i--) {
                ZoomController candidate = TRACKED.get(i);
                if (candidate == activeController
                        || candidate == lastController
                        || candidate == frontController
                        || candidate == backController
                        || hasOpenSession(candidate)) {
                    continue;
                }
                TRACKED.remove(i);
            }
        }
    }

    private static String lensName(int facing) {
        if (facing == CameraCharacteristics.LENS_FACING_FRONT) {
            return "front";
        }
        if (facing == CameraCharacteristics.LENS_FACING_BACK) {
            return "back";
        }
        return "unknown";
    }

    public static float capturedMinZoom(boolean frontFacing) {
        ZoomController controller = selectController(frontFacing);
        return controller != null ? controller.minZoom : 0f;
    }

    public static float capturedMaxZoom(boolean frontFacing) {
        ZoomController controller = selectController(frontFacing);
        return controller != null ? controller.maxZoom : 0f;
    }

    /**
     * Applies a zoom ratio through the live CameraX controller. Controllers
     * with an open capture session are tried first (most recently driven,
     * then the lens Locket reports, then most recently constructed, then the
     * rest). The reported facing can be stale when another patch changes the
     * initial camera, so it is only a hint. A synchronous CameraX rejection
     * (inactive camera, out-of-range) moves on to the next candidate instead
     * of leaving the button label lying.
     */
    public static boolean applyRatio(float ratio, boolean frontFacing) {
        if (Float.isNaN(ratio) || Float.isInfinite(ratio)) {
            return false;
        }
        ZoomController previousActive = activeController;
        ZoomController[] candidates = candidates(frontFacing);
        if (candidates.length == 0) {
            LocketLogger.d(TAG, "Zoom " + ratio + " has no captured controller (front="
                    + frontFacing + ")");
            return false;
        }
        StringBuilder failures = new StringBuilder();
        for (ZoomController controller : candidates) {
            Boolean accepted = invokeSetter(controller, ratio, failures);
            if (Boolean.TRUE.equals(accepted)) {
                LocketLogger.d(TAG, "Zoom " + ratio + " applied to "
                        + lensName(controller.facing) + " lens "
                        + controller.minZoom + "-" + controller.maxZoom
                        + (hasOpenSession(controller) ? " live" : " idle"));
                activeController = controller;
                return true;
            }
        }
        activeController = previousActive;
        StringBuilder detail = new StringBuilder();
        for (ZoomController controller : candidates) {
            if (detail.length() > 0) {
                detail.append(", ");
            }
            detail.append(lensName(controller.facing)).append(':')
                    .append(controller.minZoom).append('-').append(controller.maxZoom)
                    .append(hasOpenSession(controller) ? " live" : " idle");
        }
        LocketLogger.d(TAG, "Zoom " + ratio + " rejected by all controllers (front="
                + frontFacing + ", candidates=" + candidates.length
                + (detail.length() > 0 ? ": " + detail : "")
                + (failures.length() > 0 ? "; " + failures : "") + ")");
        return false;
    }

    private static Boolean invokeSetter(
            ZoomController controller, float ratio, StringBuilder failures) {
        if (controller == null) {
            return null;
        }
        String lens = lensName(controller.facing);
        Method setter = setterFor(controller.instance.getClass());
        if (setter == null) {
            appendFailure(failures, lens + " has no setter");
            return Boolean.FALSE;
        }
        Object result;
        APPLYING.set(Boolean.TRUE);
        try {
            result = setter.invoke(controller.instance, ratio);
        } catch (Throwable failed) {
            appendFailure(failures, lens + " invoke failed: " + failed);
            return Boolean.FALSE;
        } finally {
            APPLYING.remove();
        }
        try {
            if (!(result instanceof Future)) {
                return Boolean.TRUE;
            }
            Future<?> future = (Future<?>) result;
            if (!future.isDone()) {
                return Boolean.TRUE;
            }
            try {
                future.get();
                return Boolean.TRUE;
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                appendFailure(failures, lens + " interrupted");
                return Boolean.FALSE;
            } catch (Throwable failed) {
                appendFailure(failures, lens + " future failed: " + failed);
                return Boolean.FALSE;
            }
        } catch (Throwable failed) {
            appendFailure(failures, lens + " future check failed: " + failed);
            return Boolean.FALSE;
        }
    }

    private static void appendFailure(StringBuilder failures, String message) {
        if (failures.length() > 0) {
            failures.append("; ");
        }
        failures.append(message);
    }

    /** Current ratio from the selected controller, or NaN when unknown. */
    public static float currentRatio(boolean frontFacing) {
        ZoomController controller = selectController(frontFacing);
        if (controller == null) {
            return Float.NaN;
        }
        try {
            Field holder = stateHolderField(controller.instance.getClass());
            Object state = holder != null ? holder.get(controller.instance) : null;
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

    private static ZoomController selectController(boolean frontFacing) {
        for (ZoomController controller : candidates(frontFacing)) {
            if (controller != null) {
                return controller;
            }
        }
        return null;
    }

    /** Candidates in preference order, without duplicates or nulls. */
    private static ZoomController[] candidates(boolean frontFacing) {
        ZoomController facing = frontFacing ? frontController : backController;
        ZoomController other = frontFacing ? backController : frontController;
        ZoomController[] tracked;
        synchronized (TRACKED) {
            tracked = TRACKED.toArray(new ZoomController[0]);
        }
        // The camera in the preview is the one with an open session. A
        // closed controller rejects every request, so live ones always go
        // first; Locket's reported facing stays a low-priority hint because
        // another patch may have changed the actual initial camera.
        List<ZoomController> ordered = new ArrayList<>(tracked.length + 4);
        addCandidate(ordered, activeController, true);
        addCandidate(ordered, facing, true);
        addCandidate(ordered, lastController, true);
        for (ZoomController controller : tracked) {
            addCandidate(ordered, controller, true);
        }
        addCandidate(ordered, activeController, false);
        addCandidate(ordered, facing, false);
        addCandidate(ordered, lastController, false);
        addCandidate(ordered, other, false);
        for (ZoomController controller : tracked) {
            addCandidate(ordered, controller, false);
        }
        return ordered.toArray(new ZoomController[0]);
    }

    private static void addCandidate(
            List<ZoomController> candidates, ZoomController candidate, boolean live) {
        if (candidate == null || hasOpenSession(candidate) != live) {
            return;
        }
        for (int i = 0; i < candidates.size(); i++) {
            if (candidates.get(i) == candidate) {
                return;
            }
        }
        candidates.add(candidate);
    }

    /** Whether the controller's CameraX capture session is still open. */
    private static boolean hasOpenSession(ZoomController controller) {
        if (controller == null) {
            return false;
        }
        try {
            Object state = readField(controller.instance, "i");
            return state != null && readField(state, "Z") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Lens facing of a CameraX controller, or -1 when it cannot be read. */
    private static int lensFacing(Object controller) {
        try {
            Object cameraInfo = readField(controller, "b");
            Object internal = cameraInfo != null ? readField(cameraInfo, "b") : null;
            if (internal == null) {
                return -1;
            }
            Method method = internal.getClass().getMethod("h", Class.class);
            Object characteristics = method.invoke(internal, CameraCharacteristics.class);
            if (!(characteristics instanceof CameraCharacteristics)) {
                return -1;
            }
            Integer facing = ((CameraCharacteristics) characteristics)
                    .get(CameraCharacteristics.LENS_FACING);
            return facing != null ? facing : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static Object readField(Object instance, String name) throws Exception {
        Field field = findField(instance.getClass(), name);
        return field != null ? field.get(instance) : null;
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
