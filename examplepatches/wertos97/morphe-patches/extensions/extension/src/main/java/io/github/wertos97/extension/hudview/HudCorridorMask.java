package io.github.wertos97.extension.hudview;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.PopupWindow;

/**
 * Soft black mask above the native map surface. Side roads near the route stay
 * visible; away from the route the mask fades them out and keeps the HUD view
 * clean. The corridor is projected from the native Waze route polyline through
 * the map viewport homography captured from Waze's own map camera callback.
 *
 * The popup also hosts a black veil used for a smooth fade-through transition
 * when entering HUD.
 */
final class HudCorridorMask {
    private static final String TAG = "HudView";
    private static final long UPDATE_MS = 33L;
    private static final int MASK_COLOR = 0xD9000000;
    private static final int STROKE_ALPHA = 90;
    private static final float[] PASS_DIAMETERS_DP = {140f, 180f, 220f, 260f, 300f, 340f, 380f};

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static PopupWindow popup;
    private static FrameLayout container;
    private static MaskView view;
    private static View veilView;
    private static boolean visible;
    private static boolean transitioning;

    private static final Runnable UPDATE = new Runnable() {
        @Override
        public void run() {
            if (!visible || view == null) return;
            try {
                view.invalidate();
            } catch (Throwable ignored) {
            }
            MAIN.postDelayed(this, UPDATE_MS);
        }
    };

    private HudCorridorMask() {
    }

    /**
     * Shows a full-screen black veil over the current screen and fades it in.
     * onOpaque runs on the main thread when the screen is fully covered; call
     * ready() after switching to HUD to fade the veil back out.
     */
    static boolean beginTransition(Activity activity, final Runnable onOpaque) {
        if (activity == null || onOpaque == null) return false;
        dismiss();
        transitioning = true;
        try {
            FrameLayout root = new FrameLayout(activity);
            MaskView maskView = new MaskView(activity);
            View veil = new View(activity);
            veil.setBackgroundColor(Color.BLACK);
            veil.setAlpha(0f);
            root.addView(maskView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            maskView.setVisibility(View.INVISIBLE);
            PopupWindow window = new PopupWindow(root,
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, false);
            window.setTouchable(false);
            window.setOutsideTouchable(false);
            window.setFocusable(false);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setAnimationStyle(0);
            window.setClippingEnabled(false);
            window.showAtLocation(activity.getWindow().getDecorView(), Gravity.NO_GRAVITY, 0, 0);
            popup = window;
            container = root;
            view = maskView;
            veilView = veil;
            visible = false;
            veil.animate().alpha(1f).setDuration(140L)
                    .setInterpolator(new AccelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean cancelled;

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            cancelled = true;
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            if (cancelled || !transitioning || veilView == null) return;
                            try {
                                onOpaque.run();
                            } catch (Throwable t) {
                                Log.e(TAG, "HUD transition callback failed", t);
                                transitioning = false;
                                dismiss();
                            }
                        }
                    }).start();
            return true;
        } catch (Throwable t) {
            transitioning = false;
            Log.e(TAG, "HUD transition show failed", t);
            dismiss();
            return false;
        }
    }

    /** Reveals the already-configured HUD content by fading the black veil out. */
    static void ready() {
        transitioning = false;
        if (container == null || view == null) return;
        visible = true;
        view.setVisibility(View.VISIBLE);
        MAIN.removeCallbacks(UPDATE);
        MAIN.post(UPDATE);
        final View veil = veilView;
        if (veil == null) return;
        veil.animate().cancel();
        veil.animate().alpha(0f).setDuration(220L)
                .setInterpolator(new DecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (veilView != veil || container == null) return;
                        try {
                            container.removeView(veil);
                        } catch (Throwable ignored) {
                        }
                        veilView = null;
                    }
                }).start();
    }

    static void setVisible(boolean show) {
        visible = show;
        try {
            if (view != null) view.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        } catch (Throwable ignored) {
        }
        if (show) {
            MAIN.removeCallbacks(UPDATE);
            MAIN.post(UPDATE);
        } else {
            MAIN.removeCallbacks(UPDATE);
        }
    }

    static void dismiss() {
        transitioning = false;
        visible = false;
        MAIN.removeCallbacks(UPDATE);
        try {
            if (veilView != null) veilView.animate().cancel();
        } catch (Throwable ignored) {
        }
        try {
            if (popup != null) popup.dismiss();
        } catch (Throwable ignored) {
        }
        popup = null;
        container = null;
        view = null;
        veilView = null;
    }

    private static final class MaskView extends View {
        private final Paint drawPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint clearPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path routePath = new Path();
        private final float[] projected = new float[2];
        private final float density;
        private Bitmap maskBitmap;
        private Canvas maskCanvas;

        MaskView(Activity activity) {
            super(activity);
            density = activity.getResources().getDisplayMetrics().density;
            clearPaint.setStyle(Paint.Style.STROKE);
            clearPaint.setStrokeCap(Paint.Cap.ROUND);
            clearPaint.setStrokeJoin(Paint.Join.ROUND);
            clearPaint.setColor(Color.BLACK);
            clearPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            NavStore.Snapshot snapshot = NavStore.get().snapshot();
            RouteData route = snapshot.route;
            HudMapCamera camera = HudMapCamera.get();
            if (route == null || route.pts.size() < 2 || !camera.hasMatrix()) return;
            buildPath(route, camera, w, h);
            if (routePath.isEmpty()) return;

            int bw = Math.max(1, w / 3);
            int bh = Math.max(1, h / 3);
            if (maskBitmap == null || maskBitmap.getWidth() != bw || maskBitmap.getHeight() != bh) {
                maskBitmap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                maskCanvas = new Canvas(maskBitmap);
            }
            maskCanvas.save();
            maskCanvas.drawColor(MASK_COLOR);
            maskCanvas.scale(bw / (float) w, bh / (float) h);
            for (float diameterDp : PASS_DIAMETERS_DP) {
                clearPaint.setAlpha(STROKE_ALPHA);
                clearPaint.setStrokeWidth(diameterDp * density);
                maskCanvas.drawPath(routePath, clearPaint);
            }
            maskCanvas.restore();
            canvas.drawBitmap(maskBitmap, null, new RectF(0, 0, w, h), drawPaint);
        }

        private void buildPath(RouteData route, HudMapCamera camera, int w, int h) {
            routePath.reset();
            int n = route.pts.size();
            int step = Math.max(1, n / 600);
            boolean down = false;
            for (int i = 0; i < n; i += step) {
                RouteData.Pt pt = route.pts.get(i);
                if (!camera.project(pt.lat, pt.lon, projected)) {
                    down = false;
                    continue;
                }
                float x = projected[0] * w;
                float y = projected[1] * h;
                if (!Float.isFinite(x) || !Float.isFinite(y)
                        || projected[0] < -0.5f || projected[0] > 1.5f
                        || projected[1] < -0.5f || projected[1] > 1.5f) {
                    down = false;
                    continue;
                }
                if (!down) {
                    routePath.moveTo(x, y);
                    down = true;
                } else {
                    routePath.lineTo(x, y);
                }
            }
        }
    }
}
