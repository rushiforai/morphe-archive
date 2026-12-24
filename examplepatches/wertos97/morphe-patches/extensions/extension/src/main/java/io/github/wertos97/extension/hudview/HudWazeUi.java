package io.github.wertos97.extension.hudview;

import android.app.Activity;
import android.util.Log;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

/**
 * Places Waze's native map SurfaceView above the activity window while HUD mode
 * is active. HudView (opaque black in the window) then hides all Waze Compose UI
 * while the map surface above it shows only the native map/route. On exit the
 * SurfaceView returns to its normal z-order.
 */
final class HudWazeUi {
    private static final String TAG = "HudView";
    private static SurfaceView mapSurface;
    private static TextureView mapTexture;

    private HudWazeUi() {
    }

    static void enter(Activity activity) {
        apply(activity);
    }

    static void enforce(Activity activity) {
        if (activity == null) return;
        try {
            View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
            if (decor == null) return;
            if (mapSurface == null || !mapSurface.isAttachedToWindow()) apply(activity);
        } catch (Throwable t) {
            Log.e(TAG, "HUD UI enforce failed", t);
        }
    }

    private static void apply(Activity activity) {
        try {
            View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
            if (decor == null) return;
            mapSurface = null;
            mapTexture = null;
            findMapSurface(decor);
            if (mapSurface != null) {
                mapSurface.setZOrderOnTop(true);
                mapSurface.setAlpha(1f);
                Log.i(TAG, "native map SurfaceView on top: " + mapSurface.getClass().getName());
            } else if (mapTexture != null) {
                Log.w(TAG, "native map is TextureView; cannot use SurfaceView z-order");
            } else {
                Log.w(TAG, "native map surface not found");
            }
        } catch (Throwable t) {
            Log.e(TAG, "HUD UI setup failed", t);
        }
    }

    private static void findMapSurface(View view) {
        if (view == null || mapSurface != null || mapTexture != null) return;
        String name = view.getClass().getName();
        if (view instanceof SurfaceView && name.startsWith("com.waze.map.")) {
            mapSurface = (SurfaceView) view;
            return;
        }
        if (view instanceof TextureView && name.startsWith("com.waze.map.")) {
            mapTexture = (TextureView) view;
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findMapSurface(group.getChildAt(i));
                if (mapSurface != null || mapTexture != null) return;
            }
        }
    }

    static void setMapAlpha(float alpha) {
        if (mapSurface == null) return;
        try {
            mapSurface.setAlpha(alpha);
        } catch (Throwable ignored) {
        }
    }

    static void exit() {
        if (mapSurface != null) {
            try {
                mapSurface.setAlpha(1f);
                mapSurface.setZOrderOnTop(false);
            } catch (Throwable ignored) {
            }
        }
        mapSurface = null;
        mapTexture = null;
    }
}
