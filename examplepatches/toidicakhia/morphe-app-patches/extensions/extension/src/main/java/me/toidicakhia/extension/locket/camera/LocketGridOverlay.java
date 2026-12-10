package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.opengl.GLSurfaceView;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.util.ArrayDeque;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Draws a rule-of-thirds grid over the camera preview when the switch is on.
 * The grid itself covers the whole window, but the lines are clipped to the
 * preview view's visible rect, so nothing is drawn over the status bar, the
 * capture controls, or any other screen.
 */
public final class LocketGridOverlay {
    private static final Object TAG = new Object();

    private LocketGridOverlay() {
    }

    public static void apply(Activity activity) {
        if (activity == null || !LocketSettings.isCameraGridOverlayEnabled()) {
            return;
        }
        FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        decor.post(() -> {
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
        private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::invalidate;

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
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Rect preview = findPreviewRect();
            if (preview == null) {
                return;
            }
            int width = preview.width();
            int height = preview.height();
            for (int i = 1; i < 3; i++) {
                float x = preview.left + width * i / 3f;
                canvas.drawLine(x, preview.top, x, preview.bottom, paint);
                float y = preview.top + height * i / 3f;
                canvas.drawLine(preview.left, y, preview.right, y, paint);
            }
        }

        /**
         * Locates the camera preview in the decor hierarchy and returns its
         * visible rect in this view's coordinates, or null when no preview is
         * on screen. Named VisionCamera/CameraX preview views win; otherwise
         * the largest texture/surface view is used.
         */
        private Rect findPreviewRect() {
            if (!(getParent() instanceof ViewGroup) || getWidth() == 0 || getHeight() == 0) {
                return null;
            }
            long ownArea = (long) getWidth() * getHeight();
            Rect bestNamedRect = null;
            long bestNamedArea = 0;
            Rect bestSurfaceRect = null;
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
                Rect rect = visibleRectOf(view);
                if (rect == null) {
                    continue;
                }
                long area = (long) rect.width() * rect.height();
                if (named && area > bestNamedArea) {
                    bestNamedArea = area;
                    bestNamedRect = rect;
                } else if (surface && area > bestSurfaceArea) {
                    bestSurfaceArea = area;
                    bestSurfaceRect = rect;
                }
            }

            Rect best = null;
            if (bestNamedRect != null && bestNamedArea * 100 >= ownArea * 8) {
                best = bestNamedRect;
            } else if (bestSurfaceRect != null && bestSurfaceArea * 100 >= ownArea * 15) {
                best = bestSurfaceRect;
            }
            if (best == null) {
                return null;
            }
            int[] location = new int[2];
            getLocationInWindow(location);
            best.offset(-location[0], -location[1]);
            return best;
        }

        private static Rect visibleRectOf(View view) {
            Rect rect = new Rect();
            if (!view.getGlobalVisibleRect(rect) || rect.isEmpty()) {
                return null;
            }
            return rect;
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

        /** Video players also use texture/surface views; they are not the camera. */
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
