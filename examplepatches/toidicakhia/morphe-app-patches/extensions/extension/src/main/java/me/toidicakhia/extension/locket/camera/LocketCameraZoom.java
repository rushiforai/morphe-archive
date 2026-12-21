/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles camera zoom for Locket.

package me.toidicakhia.extension.locket.camera;

import android.hardware.camera2.CameraCharacteristics;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;

@SuppressWarnings("unused")
public final class LocketCameraZoom {

    private static final String TAG = "LocketCameraZoom";
    private static final Map<Class<?>, Method> SETTERS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Field[]> SESSION_FIELDS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Field[]> STATE_SESSION_FIELDS = new ConcurrentHashMap<>();
    private static final Field[] NO_FIELDS = new Field[0];

    private static final ThreadLocal<Boolean> APPLYING = new ThreadLocal<>();

    private static final class ZoomController {
        final WeakReference<Object> instanceRef;
        volatile float minZoom;
        volatile float maxZoom;
        final int facing;

        ZoomController(Object instance, float minZoom, float maxZoom, int facing) {
            this.instanceRef = new WeakReference<>(instance);
            this.minZoom = minZoom;
            this.maxZoom = maxZoom;
            this.facing = facing;
        }

        Object instance() {
            return instanceRef.get();
        }
    }

    private static final List<ZoomController> TRACKED = new ArrayList<>();

    private static final int MAX_TRACKED = 16;

    private static volatile ZoomController lastController;

    private static volatile ZoomController activeController;
    private static volatile ZoomController frontController;
    private static volatile ZoomController backController;
    private static final ConcurrentHashMap<Class<?>, Field> STATE_HOLDER_FIELDS = new ConcurrentHashMap<>();
    private static final java.util.Set<Class<?>> MISSING_STATE_HOLDER_FIELDS = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<Class<?>, Field> RATIO_REFERENCE_FIELDS = new ConcurrentHashMap<>();
    private static final java.util.Set<Class<?>> MISSING_RATIO_REFERENCE_FIELDS = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<Class<?>, Field> ZOOM_VALUE_FIELDS = new ConcurrentHashMap<>();
    private static final java.util.Set<Class<?>> MISSING_ZOOM_VALUE_FIELDS = ConcurrentHashMap.newKeySet();

    private LocketCameraZoom() {}

    public static float clampRatio(float requested, float minZoom, float maxZoom) {
        if (Float.isNaN(requested)
                || Float.isInfinite(requested)
                || Float.isNaN(minZoom)
                || Float.isNaN(maxZoom)
                || !(maxZoom >= minZoom)) {
            return requested;
        }
        if (requested < minZoom) {
            LocketLogger.d(TAG,
                    "Zoom " + requested + " clamped to " + minZoom + " (range " + minZoom + "-" + maxZoom + ")");
            return minZoom;
        }
        if (requested > maxZoom) {
            LocketLogger.d(TAG,
                    "Zoom " + requested + " clamped to " + maxZoom + " (range " + minZoom + "-" + maxZoom + ")");
            return maxZoom;
        }
        return requested;
    }

    public static void capture(Object controller, float minZoom, float maxZoom) {
        remember(controller, minZoom, maxZoom, false);
    }

    public static void captureActive(Object controller, float minZoom, float maxZoom) {
        remember(controller, minZoom, maxZoom, true);
    }

    private static void remember(Object controller, float minZoom, float maxZoom, boolean active) {
        if (controller == null || Boolean.TRUE.equals(APPLYING.get())) {

            return;
        }
        ZoomController captured = null;
        synchronized (TRACKED) {
            for (int i = TRACKED.size() - 1; i >= 0; i--) {
                ZoomController existing = TRACKED.get(i);
                Object existingInstance = existing.instance();
                if (existingInstance == null) {
                    TRACKED.remove(i);
                    clearStaticRefIfMatches(existing);
                    continue;
                }
                if (existingInstance == controller) {
                    captured = existing;
                    if (!Float.isNaN(minZoom)) {
                        captured.minZoom = minZoom;
                    }
                    if (!Float.isNaN(maxZoom)) {
                        captured.maxZoom = maxZoom;
                    }
                    break;
                }
            }
            if (captured == null) {

                if (TRACKED.size() >= MAX_TRACKED) {
                    pruneTracked();
                }
                captured = new ZoomController(controller, minZoom, maxZoom, lensFacing(controller));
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

    private static void pruneTracked() {
        synchronized (TRACKED) {
            for (int i = TRACKED.size() - 1; i >= 0; i--) {
                ZoomController candidate = TRACKED.get(i);
                Object instance = candidate.instance();
                if (instance == null) {
                    TRACKED.remove(i);
                    clearStaticRefIfMatches(candidate);
                    continue;
                }
                if (candidate == activeController
                        || candidate == lastController
                        || candidate == frontController
                        || candidate == backController
                        || hasOpenSession(instance)) {
                    continue;
                }
                TRACKED.remove(i);
            }
            // Enforce MAX_TRACKED even when all retained controllers have open sessions.
            for (int i = 0; i < TRACKED.size() && TRACKED.size() >= MAX_TRACKED; ) {
                ZoomController candidate = TRACKED.get(i);
                if (candidate == activeController
                        || candidate == lastController
                        || candidate == frontController
                        || candidate == backController) {
                    i++;
                    continue;
                }
                TRACKED.remove(i);
            }
            while (TRACKED.size() >= MAX_TRACKED) {
                ZoomController evicted = TRACKED.remove(0);
                clearStaticRefIfMatches(evicted);
            }
        }
    }

    private static void clearStaticRefIfMatches(ZoomController dead) {
        if (activeController == dead) {
            activeController = null;
        }
        if (lastController == dead) {
            lastController = null;
        }
        if (frontController == dead) {
            frontController = null;
        }
        if (backController == dead) {
            backController = null;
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

    static Object currentControllerInstance(boolean frontFacing) {
        ZoomController controller = selectController(frontFacing);
        return controller != null ? controller.instance() : null;
    }

    public static boolean applyRatio(float ratio, boolean frontFacing) {
        if (Float.isNaN(ratio) || Float.isInfinite(ratio)) {
            return false;
        }
        ZoomController previousActive = activeController;
        ZoomController[] candidates = candidates(frontFacing);
        if (candidates.length == 0) {
            LocketLogger.d(TAG, "Zoom " + ratio + " has no captured controller (front=" + frontFacing + ")");
            return false;
        }
        StringBuilder failures = new StringBuilder();
        for (ZoomController controller : candidates) {
            Boolean accepted = invokeSetter(controller, ratio, failures);
            if (Boolean.TRUE.equals(accepted)) {
                LocketLogger.d(
                        TAG,
                        "Zoom " + ratio + " applied to " + lensName(controller.facing) + " lens "
                                + controller.minZoom + "-" + controller.maxZoom
                                + (hasOpenSession(controller) ? " live" : " idle"));
                activeController = controller;
                LocketComposeBridge.notifyCameraChanged();
                return true;
            }
        }
        activeController = previousActive;
        StringBuilder detail = new StringBuilder();
        for (ZoomController controller : candidates) {
            if (detail.length() > 0) {
                detail.append(", ");
            }
            detail.append(lensName(controller.facing))
                    .append(':')
                    .append(controller.minZoom)
                    .append('-')
                    .append(controller.maxZoom)
                    .append(hasOpenSession(controller) ? " live" : " idle");
        }
        LocketLogger.d(
                TAG,
                "Zoom " + ratio + " rejected by all controllers (front="
                        + frontFacing + ", candidates=" + candidates.length + (detail.length() > 0 ? ": " + detail : "")
                        + (failures.length() > 0 ? "; " + failures : "") + ")");
        return false;
    }

    private static Boolean invokeSetter(ZoomController controller, float ratio, StringBuilder failures) {
        if (controller == null) {
            return null;
        }
        Object instance = controller.instance();
        if (instance == null) {
            return Boolean.FALSE;
        }
        String lens = lensName(controller.facing);
        Method setter = setterFor(instance.getClass());
        if (setter == null) {
            appendFailure(failures, lens + " has no setter");
            return Boolean.FALSE;
        }
        Object result;
        APPLYING.set(Boolean.TRUE);
        try {
            result = setter.invoke(instance, ratio);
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
                // 🐉 camera-zoom-bd2818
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

    public static float currentRatio(boolean frontFacing) {
        ZoomController controller = selectController(frontFacing);
        Object instance = controller != null ? controller.instance() : null;
        if (instance == null) {
            return Float.NaN;
        }
        try {
            Field holder = stateHolderField(instance.getClass());
            Object state = holder != null ? holder.get(instance) : null;
            if (state == null) {
                return Float.NaN;
            }
            Field reference = ratioReferenceField(state.getClass());
            Object holder2 = reference != null ? reference.get(state) : null;
            Object value = holder2 instanceof AtomicReference ? ((AtomicReference<?>) holder2).get() : holder2;
            if (value == null) {
                return Float.NaN;
            }
            Field ratio = zoomValueField(value.getClass());
            return ratio != null && ratio.getType() == float.class ? ratio.getFloat(value) : Float.NaN;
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

    private static ZoomController[] candidates(boolean frontFacing) {
        ZoomController facing = frontFacing ? frontController : backController;
        ZoomController other = frontFacing ? backController : frontController;
        ZoomController[] tracked;
        synchronized (TRACKED) {
            tracked = TRACKED.toArray(new ZoomController[0]);
        }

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

    private static void addCandidate(List<ZoomController> candidates, ZoomController candidate, boolean live) {
        if (candidate == null) {
            return;
        }
        Object instance = candidate.instance();
        if (instance == null || hasOpenSession(instance) != live) {
            return;
        }
        for (int i = 0; i < candidates.size(); i++) {
            if (candidates.get(i) == candidate) {
                return;
            }
        }
        candidates.add(candidate);
    }

    private static boolean hasOpenSession(ZoomController controller) {
        return controller != null && hasOpenSession(controller.instance());
    }

    static boolean hasOpenSession(Object controller) {
        if (controller == null) {
            return false;
        }
        try {
            Class<?> controllerClass = controller.getClass();
            Field[] stateFields = SESSION_FIELDS.get(controllerClass);
            if (stateFields == null) {
                Field stateField = findField(controllerClass, "i");
                stateFields = stateField != null ? new Field[] {stateField} : NO_FIELDS;
                SESSION_FIELDS.put(controllerClass, stateFields);
            }
            if (stateFields.length == 0) {
                return false;
            }
            Object state = stateFields[0].get(controller);
            if (state == null) {
                return false;
            }
            Class<?> stateClass = state.getClass();
            Field[] sessionFields = STATE_SESSION_FIELDS.get(stateClass);
            if (sessionFields == null) {
                Field sessionField = findField(stateClass, "Z");
                sessionFields = sessionField != null ? new Field[] {sessionField} : NO_FIELDS;
                STATE_SESSION_FIELDS.put(stateClass, sessionFields);
            }
            return sessionFields.length > 0 && sessionFields[0].get(state) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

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
            Integer facing = ((CameraCharacteristics) characteristics).get(CameraCharacteristics.LENS_FACING);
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
                if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == float.class) {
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

    private static Field resolveCachedField(
            Class<?> cls, String name, ConcurrentHashMap<Class<?>, Field> cache, java.util.Set<Class<?>> missing) {
        Field cached = cache.get(cls);
        if (cached != null) {
            return cached;
        }
        if (missing.contains(cls)) {
            return null;
        }
        Field found = findField(cls, name);
        if (found != null) {
            Field existing = cache.putIfAbsent(cls, found);
            return existing != null ? existing : found;
        }
        missing.add(cls);
        return null;
    }

    private static Field stateHolderField(Class<?> cls) {
        return resolveCachedField(cls, "i", STATE_HOLDER_FIELDS, MISSING_STATE_HOLDER_FIELDS);
    }

    private static Field ratioReferenceField(Class<?> cls) {
        return resolveCachedField(cls, "i", RATIO_REFERENCE_FIELDS, MISSING_RATIO_REFERENCE_FIELDS);
    }

    private static Field zoomValueField(Class<?> cls) {
        return resolveCachedField(cls, "a", ZOOM_VALUE_FIELDS, MISSING_ZOOM_VALUE_FIELDS);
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
}
