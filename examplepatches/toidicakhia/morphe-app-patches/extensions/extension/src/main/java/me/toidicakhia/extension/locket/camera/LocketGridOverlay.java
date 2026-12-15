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
// Handles grid overlay for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.util.ArrayDeque;

import me.toidicakhia.extension.locket.LocketSettings;

public final class LocketGridOverlay {
    private static final Object TAG = new Object();

    private LocketGridOverlay() {
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        if (LocketSettings.isPaused() || !LocketSettings.isCameraGridOverlayEnabled()) {
            View grid = decor.findViewWithTag(TAG);
            if (grid != null && grid.getParent() instanceof ViewGroup) {
                ((ViewGroup) grid.getParent()).removeView(grid);
            }
            return;
        }
        decor.post(() -> {
            if (LocketSettings.isPaused() || !LocketSettings.isCameraGridOverlayEnabled()) {
                return;
            }
            if (decor.findViewWithTag(TAG) == null) {
                GridView grid = new GridView(activity);
                grid.setTag(TAG);
                decor.addView(grid, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
        });
    }

    private static final class GridView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ViewTreeObserver.OnGlobalLayoutListener layoutListener =
                this::onGlobalLayout;
        private final Rect previewRect = new Rect();
        private final Rect lastDrawnRect = new Rect();
        private final Rect candidateRect = new Rect();
        private final int[] windowLocation = new int[2];
        private View previewView;
        private boolean lastDrawnValid;
        private long lastSearchUptimeMs;

        GridView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            paint.setColor(0x66FFFFFF);
            paint.setStrokeWidth(getResources().getDisplayMetrics().density);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver observer = getViewTreeObserver();
            if (observer.isAlive()) {
                observer.addOnGlobalLayoutListener(layoutListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver observer = getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(layoutListener);
            }
            previewView = null;
            lastDrawnValid = false;
            super.onDetachedFromWindow();
        }

        private void onGlobalLayout() {
            Rect current = currentPreviewRect();
            boolean changed = (current == null) != !lastDrawnValid
                    || (current != null && !current.equals(lastDrawnRect));
            if (changed) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Rect preview = currentPreviewRect();
            if (preview == null) {
                lastDrawnValid = false;
                return;
            }
            lastDrawnRect.set(preview);
            lastDrawnValid = true;
            int width = preview.width();
            int height = preview.height();
            for (int i = 1; i < 3; i++) {
                float x = preview.left + width * i / 3f;
                // 🐉 grid-overlay-e7b20e
                canvas.drawLine(x, preview.top, x, preview.bottom, paint);
                float y = preview.top + height * i / 3f;
                canvas.drawLine(preview.left, y, preview.right, y, paint);
            }
        }

        private Rect currentPreviewRect() {
            if (previewView != null && previewView.isAttachedToWindow()) {
                if (previewView.getGlobalVisibleRect(previewRect) && !previewRect.isEmpty()) {
                    return offsetToLocal(previewRect);
                }

            }

            long now = SystemClock.uptimeMillis();
            if (now - lastSearchUptimeMs < 200L) {
                return null;
            }
            lastSearchUptimeMs = now;
            previewView = findPreviewView();
            if (previewView == null) {
                return null;
            }
            if (!previewView.getGlobalVisibleRect(previewRect) || previewRect.isEmpty()) {
                return null;
            }
            return offsetToLocal(previewRect);
        }

        private Rect offsetToLocal(Rect rect) {
            getLocationInWindow(windowLocation);
            rect.offset(-windowLocation[0], -windowLocation[1]);
            return rect;
        }

        private View findPreviewView() {
            if (!(getParent() instanceof ViewGroup) || getWidth() == 0 || getHeight() == 0) {
                return null;
            }
            long ownArea = (long) getWidth() * getHeight();
            View bestNamedView = null;
            long bestNamedArea = 0;
            View bestSurfaceView = null;
            long bestSurfaceArea = 0;

            ArrayDeque<View> stack = new ArrayDeque<>();
            stack.push((View) getParent());
            while (!stack.isEmpty()) {
                View view = stack.pop();
                if (view == this) {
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
                if (!view.getGlobalVisibleRect(candidateRect) || candidateRect.isEmpty()) {
                    continue;
                }
                long area = (long) candidateRect.width() * candidateRect.height();
                if (named && area > bestNamedArea) {
                    bestNamedArea = area;
                    bestNamedView = view;
                } else if (surface && area > bestSurfaceArea) {
                    bestSurfaceArea = area;
                    bestSurfaceView = view;
                }
            }

            if (bestNamedView != null && bestNamedArea * 100 >= ownArea * 8) {
                return bestNamedView;
            }
            if (bestSurfaceView != null && bestSurfaceArea * 100 >= ownArea * 15) {
                return bestSurfaceView;
            }
            return null;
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
                    if (type.getName().toLowerCase().contains("player")) {
                        return true;
                    }
                }
                parent = ((View) parent).getParent();
            }
            return false;
        }
    }
}
