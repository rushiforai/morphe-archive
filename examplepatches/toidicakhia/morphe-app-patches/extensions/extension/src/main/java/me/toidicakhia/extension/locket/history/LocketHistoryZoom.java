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
package me.toidicakhia.extension.locket.history;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Adds pan/translation tracking to Locket's History card photo zoom so pinching zooms and drags
 * freely instead of staying locked to the centre.
 */
@SuppressWarnings("unused")
public final class LocketHistoryZoom {

    private static final String TAG = "LocketHistoryZoom";
    private static final float MIN_ZOOM = 1f;
    private static final float MAX_ZOOM = 4f;
    private static final float ZOOM_EPSILON = 1.001f;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<Object, PanState> BY_ZOOM_STATE = new WeakHashMap<>();
    private static final WeakHashMap<Object, PanState> BY_ANIMATED_ZOOM = new WeakHashMap<>();

    private static volatile boolean reflectionInitialized;
    private static Method mutableStateOfMethod;
    private static Field panOffsetField;
    private static Field scopeSizeField;
    private static Method setTranslationXMethod;
    private static Method setTranslationYMethod;

    private LocketHistoryZoom() {}

    static final class PanState {
        float tx;
        float ty;
        float lastZoom = 1f;
        boolean releasing;
        float releaseZoom = 1f;
        float releaseTx;
        float releaseTy;
        Object composeState;
    }

    public static void bind(Object zoomState, Object animatedZoom) {
        if (zoomState == null || animatedZoom == null) {
            return;
        }
        try {
            synchronized (LOCK) {
                PanState state = BY_ZOOM_STATE.get(zoomState);
                if (state == null) {
                    state = new PanState();
                    state.composeState = createComposeState();
                    BY_ZOOM_STATE.put(zoomState, state);
                }
                BY_ANIMATED_ZOOM.put(animatedZoom, state);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "bind failed", error);
        }
    }

    public static void onTransform(Object zoomState, Object rotationState, Object panOffset, float zoomChange) {
        if (zoomState == null || panOffset == null || !Float.isFinite(zoomChange)) {
            return;
        }
        try {
            ensureReflection();
            PanState state;
            synchronized (LOCK) {
                state = BY_ZOOM_STATE.get(zoomState);
                if (state == null) {
                    state = new PanState();
                    state.composeState = createComposeState();
                    BY_ZOOM_STATE.put(zoomState, state);
                }
            }
            float oldZoom = readStateFloat(zoomState, 1f);
            float rotationDeg = rotationState == null ? 0f : readStateFloat(rotationState, 0f);
            float newZoom = clamp(oldZoom * zoomChange, MIN_ZOOM, MAX_ZOOM);

            long packed = panOffsetField.getLong(panOffset);
            float panX = unpackFirst(packed);
            float panY = unpackSecond(packed);
            if (!Float.isFinite(panX) || !Float.isFinite(panY)) {
                return;
            }

            float[] out = new float[2];
            Object composeState;
            synchronized (LOCK) {
                stepPan(state.tx, state.ty, panX, panY, oldZoom, newZoom, rotationDeg, out);
                state.tx = out[0];
                state.ty = out[1];
                state.lastZoom = newZoom;
                state.releasing = false;
                composeState = state.composeState;
            }
            writeComposeState(composeState, out[0], out[1]);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "onTransform failed", error);
        }
    }

    public static void onRelease(Object zoomState) {
        if (zoomState == null) {
            return;
        }
        try {
            Object composeState;
            synchronized (LOCK) {
                PanState state = BY_ZOOM_STATE.get(zoomState);
                if (state == null) {
                    return;
                }
                state.releasing = true;
                state.releaseZoom = state.lastZoom;
                state.releaseTx = state.tx;
                state.releaseTy = state.ty;
                state.tx = 0f;
                state.ty = 0f;
                state.lastZoom = 1f;
                composeState = state.composeState;
            }
            writeComposeState(composeState, 0f, 0f);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "onRelease failed", error);
        }
    }

    public static void applyToLayer(Object animatedZoom, Object graphicsLayerScope, float currentZoom) {
        if (animatedZoom == null || graphicsLayerScope == null || !Float.isFinite(currentZoom)) {
            return;
        }
        try {
            ensureReflection();
            PanState state;
            synchronized (LOCK) {
                state = BY_ANIMATED_ZOOM.get(animatedZoom);
            }
            if (state == null) {
                return;
            }
            // Reading the Compose MutableState registers a snapshot observer so panning alone redraws.
            readComposeState(state.composeState);

            long sizePacked = scopeSizeField.getLong(graphicsLayerScope);
            float width = unpackFirst(sizePacked);
            float height = unpackSecond(sizePacked);

            float[] out = new float[2];
            synchronized (LOCK) {
                computeClampedTranslation(state, currentZoom, width, height, out);
            }
            setTranslationXMethod.invoke(graphicsLayerScope, out[0]);
            setTranslationYMethod.invoke(graphicsLayerScope, out[1]);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "applyToLayer failed", error);
        }
    }

    static void stepPan(float tx, float ty, float panX, float panY, float oldZoom, float newZoom,
            float rotationDeg, float[] out) {
        if (newZoom <= ZOOM_EPSILON) {
            out[0] = 0f;
            out[1] = 0f;
            return;
        }
        double rad = Math.toRadians(rotationDeg);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float dxScreen = (panX * cos - panY * sin) * oldZoom;
        float dyScreen = (panX * sin + panY * cos) * oldZoom;
        float ratio = oldZoom > 0f ? (newZoom / oldZoom) : 1f;
        out[0] = tx * ratio + dxScreen;
        out[1] = ty * ratio + dyScreen;
    }

    static void computeClampedTranslation(PanState state, float currentZoom, float width, float height, float[] out) {
        if (currentZoom <= ZOOM_EPSILON) {
            if (state.releasing) {
                state.releasing = false;
                state.releaseTx = 0f;
                state.releaseTy = 0f;
                state.releaseZoom = 1f;
            }
            out[0] = 0f;
            out[1] = 0f;
            return;
        }
        if (state.releasing) {
            float t = state.releaseZoom > ZOOM_EPSILON
                    ? clamp((currentZoom - 1f) / (state.releaseZoom - 1f), 0f, 1f)
                    : 0f;
            out[0] = state.releaseTx * t;
            out[1] = state.releaseTy * t;
            return;
        }
        float tx = state.tx;
        float ty = state.ty;
        if (width > 0f && height > 0f && Float.isFinite(width) && Float.isFinite(height)) {
            float maxX = width * (currentZoom - 1f) * 0.5f;
            float maxY = height * (currentZoom - 1f) * 0.5f;
            tx = clamp(tx, -maxX, maxX);
            ty = clamp(ty, -maxY, maxY);
            state.tx = tx;
            state.ty = ty;
        }
        out[0] = tx;
        out[1] = ty;
    }

    private static void ensureReflection() throws ReflectiveOperationException {
        if (reflectionInitialized) {
            return;
        }
        synchronized (LocketHistoryZoom.class) {
            if (reflectionInitialized) {
                return;
            }
            Class<?> offsetClass = Class.forName("asa");
            panOffsetField = offsetClass.getDeclaredField("a");
            panOffsetField.setAccessible(true);

            Class<?> scopeClass = Class.forName("k4d");
            scopeSizeField = scopeClass.getDeclaredField("E0");
            scopeSizeField.setAccessible(true);
            setTranslationXMethod = scopeClass.getMethod("B", float.class);
            setTranslationYMethod = scopeClass.getMethod("C", float.class);

            try {
                Class<?> snapshotStateFactory = Class.forName("sq7");
                mutableStateOfMethod = snapshotStateFactory.getMethod("M", Object.class);
            } catch (Throwable ignored) {
                mutableStateOfMethod = null;
            }
            reflectionInitialized = true;
        }
    }

    private static Object createComposeState() {
        try {
            ensureReflection();
            return mutableStateOfMethod == null ? null : mutableStateOfMethod.invoke(null, 0L);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void readComposeState(Object composeState) {
        if (composeState == null) {
            return;
        }
        try {
            Method getValue = composeState.getClass().getMethod("getValue");
            getValue.invoke(composeState);
        } catch (Throwable ignored) {
        }
    }

    private static void writeComposeState(Object composeState, float x, float y) {
        if (composeState == null) {
            return;
        }
        try {
            Method setValue = composeState.getClass().getMethod("setValue", Object.class);
            setValue.invoke(composeState, packFloats(x, y));
        } catch (Throwable ignored) {
        }
    }

    private static float readStateFloat(Object state, float fallback) {
        try {
            Method getValue = state.getClass().getMethod("getValue");
            Object val = getValue.invoke(state);
            return val instanceof Number ? ((Number) val).floatValue() : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static long packFloats(float a, float b) {
        return (((long) Float.floatToRawIntBits(a)) << 32) | (Float.floatToRawIntBits(b) & 0xFFFFFFFFL);
    }

    private static float unpackFirst(long packed) {
        return Float.intBitsToFloat((int) (packed >>> 32));
    }

    private static float unpackSecond(long packed) {
        return Float.intBitsToFloat((int) (packed & 0xFFFFFFFFL));
    }

    private static float clamp(float value, float low, float high) {
        return Math.max(low, Math.min(high, value));
    }
}
