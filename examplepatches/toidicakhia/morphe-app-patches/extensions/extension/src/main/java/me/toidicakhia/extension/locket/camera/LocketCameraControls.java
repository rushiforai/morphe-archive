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
// Handles camera controls for Locket.

package me.toidicakhia.extension.locket.camera;

import android.graphics.Rect;
import android.opengl.GLSurfaceView;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Locale;

import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketCameraControls {

    private static final String TAG = "LocketCameraControls";

    private static final int FLASH_CONTENT_KEY = 1392318011;

    private static final String PREVIEW_HOST_CLASS = "iub";

    private static volatile boolean controlsVisible = true;

    private static volatile boolean videoMode;

    private static volatile boolean frontFacing;

    private static volatile float zoomMinRatio = Float.NaN;
    private static volatile float zoomMaxRatio = Float.NaN;
    private static volatile float zoomRatio = Float.NaN;

    private static volatile Field contentKeyField;
    private static volatile boolean contentKeyResolved;
    private static volatile Field contentLambdaField;
    private static volatile boolean contentLambdaResolved;
    private static volatile Field lambdaTagField;
    private static volatile boolean lambdaTagResolved;
    private static volatile Field lambdaUiStateField;
    private static volatile boolean lambdaUiStateResolved;
    private static volatile Field uiStateVideoModeField;
    private static volatile boolean uiStateVideoModeResolved;
    private static volatile java.lang.reflect.Method cameraFrontFacingMethod;
    private static volatile Field uiStateZoomField;
    private static volatile boolean uiStateZoomResolved;
    private static volatile Field zoomMinField;
    private static volatile boolean zoomMinResolved;
    private static volatile Field zoomMaxField;
    private static volatile boolean zoomMaxResolved;
    private static volatile Field zoomRatioField;
    private static volatile boolean zoomRatioResolved;

    private LocketCameraControls() {
    }

    public static boolean isControlsVisible() {
        return controlsVisible;
    }

    public static boolean isVideoMode() {
        return videoMode;
    }

    public static boolean isFrontFacing() {
        return frontFacing;
    }

    public static void setFrontFacing(boolean front) {
        frontFacing = front;
    }

    public static void onCameraBound(Object camera) {
        if (camera == null) {
            return;
        }
        try {
            java.lang.reflect.Method method = cameraFrontFacingMethod;
            if (method == null) {
                method = Class.forName("z22").getMethod("f");
                method.setAccessible(true);
                cameraFrontFacingMethod = method;
            }
            Object result = method.invoke(camera);
            if (result instanceof Boolean) {
                boolean front = (Boolean) result;
                if (frontFacing != front) {
                    frontFacing = front;
                    LocketLogger.d(TAG, "Camera bound front=" + front);
                }
            }
        } catch (Throwable error) {
            LocketLogger.e(TAG, "Failed to read bound camera facing", error);
        }
    }

    public static float zoomMinRatio() {
        return zoomMinRatio;
    }

    public static float zoomMaxRatio() {
        return zoomMaxRatio;
    }

    public static float zoomRatio() {
        return zoomRatio;
    }

    public static void setControlsVisible(boolean visible) {
        controlsVisible = visible;
    }

    public static void onCameraControlVisibility(boolean visible, Object content) {
        if (content == null) {
            return;
        }
        try {
            Object lambda = flashLambda(content);
            if (lambda != null) {
                controlsVisible = visible;
                Boolean mode = readVideoMode(lambda);
                if (mode != null) {
                    videoMode = mode;
                }
                readZoom(lambda);
            }
        } catch (Throwable ignored) {

        }
    }

    private static Object flashLambda(Object content) throws Exception {
        Object lambda = content;
        if ("nb3".equals(content.getClass().getSimpleName())) {
            Field key = contentKeyField(content.getClass());
            if (key != null && key.getType() == int.class
                    && key.getInt(content) != FLASH_CONTENT_KEY) {
                return null;
            }
            Field inner = contentLambdaField(content.getClass());
            lambda = inner != null ? inner.get(content) : null;
            if (lambda == null) {
                return null;
            }
        }
        return isFlashLambda(lambda) ? lambda : null;
    }

    private static boolean isFlashLambda(Object lambda) throws Exception {
        if (!"lk2".equals(lambda.getClass().getSimpleName())) {
            return false;
        }
        Field tag = lambdaTagField(lambda.getClass());
        return tag != null && tag.getByte(lambda) == 0;
    }

    private static Object captureUiState(Object lambda) throws Exception {
        Field uiField = lambdaUiStateField(lambda.getClass());
        Object uiState = uiField != null ? uiField.get(lambda) : null;
        return uiState != null && "hm2".equals(uiState.getClass().getSimpleName())
                ? uiState
                : null;
    }

    private static Boolean readVideoMode(Object lambda) throws Exception {
        Object uiState = captureUiState(lambda);
        Field modeField = uiState != null ? uiStateVideoModeField(uiState.getClass()) : null;
        return modeField != null && modeField.getType() == boolean.class
                ? modeField.getBoolean(uiState)
                : null;
    }

    private static void readZoom(Object lambda) throws Exception {
        // 🐉 camera-controls-cd50be
        Object uiState = captureUiState(lambda);
        Field field = uiState != null ? uiStateZoomField(uiState.getClass()) : null;
        Object zoom = field != null ? field.get(uiState) : null;
        if (zoom == null) {
            return;
        }
        Class<?> type = zoom.getClass();
        float previousMin = zoomMinRatio;
        float previousMax = zoomMaxRatio;
        Field min = zoomMinField(type);
        if (min != null && min.getType() == float.class) {
            zoomMinRatio = min.getFloat(zoom);
        }
        Field max = zoomMaxField(type);
        if (max != null && max.getType() == float.class) {
            zoomMaxRatio = max.getFloat(zoom);
        }
        Field ratio = zoomRatioField(type);
        if (ratio != null && ratio.getType() == float.class) {
            zoomRatio = ratio.getFloat(zoom);
        }
        if (zoomMinRatio != previousMin || zoomMaxRatio != previousMax) {
            LocketLogger.d(TAG, "Lens zoom range " + zoomMinRatio + "-" + zoomMaxRatio
                    + " at ratio " + zoomRatio);
        }
    }

    private static Field contentKeyField(Class<?> cls) {
        if (!contentKeyResolved) {
            contentKeyField = findField(cls, "a");
            contentKeyResolved = true;
        }
        return contentKeyField;
    }

    private static Field contentLambdaField(Class<?> cls) {
        if (!contentLambdaResolved) {
            contentLambdaField = findField(cls, "c");
            contentLambdaResolved = true;
        }
        return contentLambdaField;
    }

    private static Field lambdaTagField(Class<?> cls) {
        if (!lambdaTagResolved) {
            lambdaTagField = findField(cls, "a");
            lambdaTagResolved = true;
        }
        return lambdaTagField;
    }

    private static Field lambdaUiStateField(Class<?> cls) {
        if (!lambdaUiStateResolved) {
            lambdaUiStateField = findField(cls, "b");
            lambdaUiStateResolved = true;
        }
        return lambdaUiStateField;
    }

    private static Field uiStateVideoModeField(Class<?> cls) {
        if (!uiStateVideoModeResolved) {
            uiStateVideoModeField = findField(cls, "o");
            uiStateVideoModeResolved = true;
        }
        return uiStateVideoModeField;
    }

    private static Field uiStateZoomField(Class<?> cls) {
        if (!uiStateZoomResolved) {
            uiStateZoomField = findField(cls, "B");
            uiStateZoomResolved = true;
        }
        return uiStateZoomField;
    }

    private static Field zoomMinField(Class<?> cls) {
        if (!zoomMinResolved) {
            zoomMinField = findField(cls, "a");
            zoomMinResolved = true;
        }
        return zoomMinField;
    }

    private static Field zoomMaxField(Class<?> cls) {
        if (!zoomMaxResolved) {
            zoomMaxField = findField(cls, "b");
            zoomMaxResolved = true;
        }
        return zoomMaxField;
    }

    private static Field zoomRatioField(Class<?> cls) {
        if (!zoomRatioResolved) {
            zoomRatioField = findField(cls, "c");
            zoomRatioResolved = true;
        }
        return zoomRatioField;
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

    public static Rect findPreviewRect(View root, View exclude) {
        Rect out = new Rect();
        return findPreviewView(root, exclude, out) != null ? out : null;
    }

    public static View findPreviewView(View root, View exclude, Rect outRect) {
        return findPreviewView(root, exclude, outRect, 0L, 0L);
    }

    static View findPreviewView(
            View root,
            View exclude,
            Rect outRect,
            long minNamedArea,
            long minSurfaceArea) {
        if (root == null) {
            return null;
        }
        View bestNamedView = null;
        Rect bestNamedRect = null;
        long bestNamedArea = 0;
        View bestSurfaceView = null;
        Rect bestSurfaceRect = null;
        long bestSurfaceArea = 0;
        Rect candidate = new Rect();

        ArrayDeque<View> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            View view = stack.pop();
            if (view == exclude) {
                continue;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    stack.push(group.getChildAt(i));
                }
            }
            boolean named = isNamedCameraView(view);
            boolean surface = !named && isSurfaceView(view) && !hasPlayerAncestor(view);
            if (!named && !surface) {
                continue;
            }
            if (!view.getGlobalVisibleRect(candidate) || candidate.isEmpty()) {
                continue;
            }
            long area = (long) candidate.width() * candidate.height();
            if (named && area > bestNamedArea) {
                bestNamedArea = area;
                bestNamedView = view;
                bestNamedRect = new Rect(candidate);
            } else if (surface && area > bestSurfaceArea) {
                bestSurfaceArea = area;
                bestSurfaceView = view;
                bestSurfaceRect = new Rect(candidate);
            }
        }

        View chosen = null;
        Rect chosenRect = null;
        if (minNamedArea > 0 || minSurfaceArea > 0) {
            if (bestNamedView != null && bestNamedArea >= minNamedArea) {
                chosen = bestNamedView;
                chosenRect = bestNamedRect;
            } else if (bestSurfaceView != null && bestSurfaceArea >= minSurfaceArea) {
                chosen = bestSurfaceView;
                chosenRect = bestSurfaceRect;
            }
        } else if (bestNamedView != null && bestNamedArea >= bestSurfaceArea) {
            chosen = bestNamedView;
            chosenRect = bestNamedRect;
        } else if (bestSurfaceView != null) {
            chosen = bestSurfaceView;
            chosenRect = bestSurfaceRect;
        }

        if (chosen != null && outRect != null) {
            outRect.set(chosenRect);
        }
        return chosen;
    }

    private static boolean isNamedCameraView(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.contains("PreviewView") || name.contains("CameraView")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSurfaceView(View view) {
        return view instanceof TextureView
                || view instanceof SurfaceView
                || view instanceof GLSurfaceView;
    }

    private static boolean hasPlayerAncestor(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            for (Class<?> type = parent.getClass(); type != null; type = type.getSuperclass()) {
                if (type.getName().toLowerCase(Locale.ROOT).contains("player")) {
                    return true;
                }
            }
            parent = ((View) parent).getParent();
        }
        return false;
    }

    public static View findPreviewHost(View root) {
        View host = findInTree(root, true);
        if (host != null) {
            return host;
        }
        View texture = findInTree(root, false);
        return texture != null && texture.getParent() instanceof ViewGroup
                ? (View) texture.getParent()
                : null;
    }

    private static View findInTree(View view, boolean hostOnly) {
        boolean isHost = PREVIEW_HOST_CLASS.equals(view.getClass().getSimpleName());
        if (hostOnly ? isHost : view instanceof TextureView) {
            if (view.isAttachedToWindow()
                    && view.getVisibility() == View.VISIBLE
                    && view.getWidth() > 0
                    && view.getHeight() > 0) {
                return view;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findInTree(group.getChildAt(i), hostOnly);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
