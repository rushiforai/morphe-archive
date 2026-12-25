/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Handles volume zoom for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.graphics.Rect;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

public final class LocketVolumeZoom {

    private static final float EPSILON = 0.01f;

    private LocketVolumeZoom() {}

    public static void apply(Activity activity) {
        if (activity == null
                || activity.isFinishing()
                || activity.isDestroyed()
                || !LocketSettings.VOLUME_ZOOM.isApplied()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            Window.Callback current = window.getCallback();
            if (WindowCallbackWrapper.isWrapped(current)) {
                return;
            }
            Window.Callback delegate = current != null ? current : activity;
            window.setCallback(WindowCallbackWrapper.wrap(activity, delegate));
            LocketLogger.d("LocketVolumeZoom", "Window callback wrapped");
        });
        // 🐉 volume-zoom-1011d6
    }

    private static final class WindowCallbackWrapper implements InvocationHandler {

        private final Activity activity;
        private final Window.Callback delegate;
        private boolean consumedVolumeUp;
        private boolean consumedVolumeDown;

        private WindowCallbackWrapper(Activity activity, Window.Callback delegate) {
            this.activity = activity;
            this.delegate = delegate;
        }

        static boolean isWrapped(Window.Callback callback) {
            return callback != null
                    && Proxy.isProxyClass(callback.getClass())
                    && Proxy.getInvocationHandler(callback) instanceof WindowCallbackWrapper;
        }

        static Window.Callback wrap(Activity activity, Window.Callback delegate) {
            return (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[] {Window.Callback.class},
                    new WindowCallbackWrapper(activity, delegate));
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                String name = method.getName();
                if ("equals".equals(name)) {
                    return proxy == args[0];
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                if ("toString".equals(name)) {
                    return "LocketVolumeZoom.WindowCallbackWrapper(" + delegate + ")";
                }
            }
            if ("dispatchKeyEvent".equals(method.getName())
                    && args != null
                    && args.length == 1
                    && args[0] instanceof KeyEvent) {
                if (handleKeyEvent((KeyEvent) args[0])) {
                    return Boolean.TRUE;
                }
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getTargetException();
                if (cause != null) {
                    throw cause;
                }
                throw e;
            }
        }

        private boolean handleKeyEvent(KeyEvent event) {
            int keyCode = event.getKeyCode();
            if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
                return false;
            }
            int action = event.getAction();
            if (action == KeyEvent.ACTION_UP) {
                if (keyCode == KeyEvent.KEYCODE_VOLUME_UP && consumedVolumeUp) {
                    consumedVolumeUp = false;
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && consumedVolumeDown) {
                    consumedVolumeDown = false;
                    return true;
                }
                return false;
            }
            if (action != KeyEvent.ACTION_DOWN) {
                return false;
            }
            if (!LocketSettings.VOLUME_ZOOM.isActive()) {
                return false;
            }
            Window window = activity != null ? activity.getWindow() : null;
            View decor = window != null ? window.getDecorView() : null;
            if (decor == null) {
                return false;
            }
            Rect preview = LocketCameraControls.findPreviewRect(decor, null);
            if (preview == null || preview.isEmpty()) {
                return false;
            }
            if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                consumedVolumeUp = true;
            } else {
                consumedVolumeDown = true;
            }
            if (event.getRepeatCount() > 0) {
                return true;
            }
            boolean front = LocketCameraControls.isFrontFacing();
            float current = LocketCameraZoom.currentRatio(front);
            if (Float.isNaN(current)) {
                current = LocketCameraControls.zoomRatio();
            }
            float target = keyCode == KeyEvent.KEYCODE_VOLUME_UP ? nextStop(current, front) : prevStop(current, front);
            if (Float.isNaN(target)) {
                return true;
            }
            boolean applied = LocketCameraZoom.applyRatio(target, front);
            LocketLogger.d("LocketVolumeZoom", "Volume zoom to " + target + "x applied=" + applied);
            return true;
        }
    }

    private static float[] rangeFor(boolean front) {
        float min = LocketCameraZoom.capturedMinZoom(front);
        float max = LocketCameraZoom.capturedMaxZoom(front);
        if (!(min > 0) || Float.isNaN(min)) {
            min = LocketCameraControls.zoomMinRatio();
        }
        if (!(max > 0) || Float.isNaN(max)) {
            max = LocketCameraControls.zoomMaxRatio();
        }
        return new float[] {min, max};
    }

    private static boolean inRange(float value, float min, float max) {
        boolean known = max > 0 && min > 0 && max >= min;
        return !known || (value >= min - EPSILON && value <= max + EPSILON);
    }

    private static float nextStop(float current, boolean front) {
        float[] range = rangeFor(front);
        return nextStop(current, range[0], range[1], LocketZoomPicker.tapStops());
    }

    public static float nextStop(float current, float min, float max, float[] stops) {
        if (stops == null || stops.length == 0) {
            return Float.NaN;
        }
        float first = Float.NaN;
        for (float stop : stops) {
            if (!inRange(stop, min, max)) {
                continue;
            }
            if (Float.isNaN(first)) {
                first = stop;
            }
            if (Float.isNaN(current) || stop > current + EPSILON) {
                return stop;
            }
        }
        return first;
    }

    private static float prevStop(float current, boolean front) {
        float[] range = rangeFor(front);
        return prevStop(current, range[0], range[1], LocketZoomPicker.tapStops());
    }

    public static float prevStop(float current, float min, float max, float[] stops) {
        if (stops == null || stops.length == 0) {
            return Float.NaN;
        }
        float last = Float.NaN;
        for (int i = stops.length - 1; i >= 0; i--) {
            float stop = stops[i];
            if (!inRange(stop, min, max)) {
                continue;
            }
            if (Float.isNaN(last)) {
                last = stop;
            }
            if (Float.isNaN(current) || stop < current - EPSILON) {
                return stop;
            }
        }
        return last;
    }
}
