/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * Full-screen image viewer: pinch / double-tap to zoom, drag to pan, swipe sideways between gallery
 * images, swipe down or tap ✕ to close, tap to show/hide the chrome.
 */
final class RAllImageViewer extends FrameLayout {

    interface Loader {
        void load(ImageView view, String url, int targetWidth);
    }

    interface IndexListener {
        void onIndex(int index);
    }

    private final List<String> urls;
    private final Loader loader;
    private final ZoomImageView image;
    private final TextView counter;
    private final LinearLayout chrome;
    private int index;

    RAllImageViewer(Context ctx, List<String> urls, int start, String title, Loader loader, Runnable onClose) {
        super(ctx);
        this.urls = urls;
        this.loader = loader;
        this.index = Math.max(0, Math.min(start, urls.size() - 1));
        setBackgroundColor(Color.BLACK);
        setClickable(true);

        image = new ZoomImageView(ctx);
        addView(image, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        chrome = RAllUi.topBar(ctx, RAllUi.Icon.CLOSE, title, v -> onClose.run(), Color.TRANSPARENT, Color.WHITE);
        GradientDrawable shade = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.parseColor("#B3000000"), Color.TRANSPARENT});
        chrome.setBackground(shade);
        counter = RAllUi.text(ctx, 13, Color.WHITE, true);
        counter.setPadding(RAllUi.dp(ctx, 10), RAllUi.dp(ctx, 4), RAllUi.dp(ctx, 10), RAllUi.dp(ctx, 4));
        counter.setBackground(RAllUi.pill(ctx, RAllUi.SCRIM));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.rightMargin = RAllUi.dp(ctx, 12);
        chrome.addView(counter, cLp);
        addView(chrome, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP));

        image.listener = new ZoomImageView.Listener() {
            @Override public void onTap() {
                chrome.animate().alpha(chrome.getAlpha() > 0.5f ? 0f : 1f).setDuration(150).start();
            }

            @Override public void onSwipe(int dir) {
                go(index + dir, dir);
            }

            @Override public void onDismiss() {
                onClose.run();
            }
        };
        show(0);
    }

    private void go(int next, int dir) {
        if (next < 0 || next >= urls.size()) {
            image.animate().translationX(-dir * RAllUi.dp(getContext(), 24)).setDuration(90)
                .withEndAction(() -> image.animate().translationX(0).setDuration(120).start()).start();
            return;
        }
        index = next;
        float w = getWidth();
        image.animate().translationX(-dir * w).alpha(0f).setDuration(140).withEndAction(() -> {
            image.setTranslationX(dir * w);
            show(dir);
            image.animate().translationX(0).alpha(1f).setDuration(160).start();
        }).start();
    }

    private void show(int dir) {
        counter.setVisibility(urls.size() > 1 ? VISIBLE : GONE);
        counter.setText((index + 1) + " / " + urls.size());
        image.setImageDrawable(null);
        int width = getResources().getDisplayMetrics().widthPixels;
        loader.load(image, urls.get(index), width * 2);
    }

    /**
     * A swipeable gallery strip (one page per image, with a "1 / N" badge) for post views;
     * tapping an image reports its index.
     */
    @SuppressLint("ClickableViewAccessibility")
    static View galleryStrip(Context ctx, List<String> urls, int width, int height, Loader loader,
                             IndexListener onTap) {
        FrameLayout frame = new FrameLayout(ctx);
        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(OVER_SCROLL_NEVER);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < urls.size(); i++) {
            ImageView iv = new ImageView(ctx);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setBackgroundColor(Color.BLACK);
            final int idx = i;
            iv.setOnClickListener(v -> onTap.onIndex(idx));
            row.addView(iv, new LinearLayout.LayoutParams(width, height));
            loader.load(iv, urls.get(i), width);
        }
        scroll.addView(row);
        frame.addView(scroll, new LayoutParams(width, height));

        TextView badge = RAllUi.text(ctx, 12, Color.WHITE, true);
        badge.setPadding(RAllUi.dp(ctx, 9), RAllUi.dp(ctx, 3), RAllUi.dp(ctx, 9), RAllUi.dp(ctx, 3));
        badge.setBackground(RAllUi.pill(ctx, RAllUi.SCRIM));
        badge.setText("1 / " + urls.size());
        LayoutParams bLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.END);
        bLp.setMargins(0, RAllUi.dp(ctx, 10), RAllUi.dp(ctx, 10), 0);
        frame.addView(badge, bLp);

        // Snap to whole pages after a swipe.
        final float[] downX = new float[1];
        final int[] page = new int[1];
        scroll.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX[0] = e.getX();
                page[0] = Math.round(scroll.getScrollX() / (float) width);
            } else if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                float dx = e.getX() - downX[0];
                int target = page[0];
                if (dx < -width / 6f) target++;
                else if (dx > width / 6f) target--;
                target = Math.max(0, Math.min(urls.size() - 1, target));
                final int t = target;
                scroll.post(() -> scroll.smoothScrollTo(t * width, 0));
                badge.setText((t + 1) + " / " + urls.size());
                return Math.abs(dx) > RAllUi.dp(ctx, 8); // a drag, not a tap
            }
            return false;
        });
        return frame;
    }

    /** ImageView with pinch/double-tap zoom, panning, and swipe callbacks when not zoomed. */
    static final class ZoomImageView extends ImageView {
        interface Listener {
            void onTap();
            void onSwipe(int dir);
            void onDismiss();
        }

        Listener listener;
        private final Matrix base = new Matrix();
        private final Matrix zoom = new Matrix();
        private final Matrix draw = new Matrix();
        private final ScaleGestureDetector scaleDetector;
        private final GestureDetector gestures;
        private float scale = 1f;
        private float dragY;

        ZoomImageView(Context ctx) {
            super(ctx);
            setScaleType(ScaleType.MATRIX);
            scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector d) {
                    float next = Math.max(1f, Math.min(6f, scale * d.getScaleFactor()));
                    float f = next / scale;
                    scale = next;
                    zoom.postScale(f, f, d.getFocusX(), d.getFocusY());
                    apply();
                    return true;
                }
            });
            gestures = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    if (listener != null) listener.onTap();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    if (scale > 1.05f) {
                        reset();
                    } else {
                        scale = 2.5f;
                        zoom.setScale(2.5f, 2.5f, e.getX(), e.getY());
                        apply();
                    }
                    return true;
                }

                @Override
                public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                    if (scale > 1.01f) {
                        zoom.postTranslate(-dx, -dy);
                        apply();
                    } else if (e1 != null && Math.abs(e2.getY() - e1.getY()) > Math.abs(e2.getX() - e1.getX())) {
                        dragY = e2.getY() - e1.getY();
                        setTranslationY(Math.max(0, dragY));
                        setAlpha(1f - Math.min(0.6f, Math.max(0, dragY) / (getHeight() * 1.2f)));
                    }
                    return true;
                }

                @Override
                public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                    if (scale > 1.01f || listener == null || e1 == null) return false;
                    float dx = e2.getX() - e1.getX();
                    float dy = e2.getY() - e1.getY();
                    if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > getWidth() / 8f) {
                        listener.onSwipe(dx < 0 ? 1 : -1);
                        return true;
                    }
                    return false;
                }
            });
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            scaleDetector.onTouchEvent(e);
            gestures.onTouchEvent(e);
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (dragY > getHeight() / 5f && scale <= 1.01f && listener != null) {
                    dragY = 0;
                    listener.onDismiss();
                } else if (dragY != 0) {
                    dragY = 0;
                    animate().translationY(0).alpha(1f).setDuration(150).start();
                }
            }
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(scale > 1.01f);
            return true;
        }

        @Override
        public void setImageDrawable(Drawable d) {
            super.setImageDrawable(d);
            fit();
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            fit();
        }

        private void fit() {
            Drawable d = getDrawable();
            base.reset();
            if (d != null && getWidth() > 0 && d.getIntrinsicWidth() > 0) {
                float s = Math.min(getWidth() / (float) d.getIntrinsicWidth(), getHeight() / (float) d.getIntrinsicHeight());
                base.setScale(s, s);
                base.postTranslate((getWidth() - d.getIntrinsicWidth() * s) / 2f,
                    (getHeight() - d.getIntrinsicHeight() * s) / 2f);
            }
            reset();
        }

        private void reset() {
            scale = 1f;
            zoom.reset();
            apply();
        }

        private void apply() {
            Drawable d = getDrawable();
            if (d != null) {
                // Keep the image on screen: centre when smaller than the view, otherwise no gaps at the edges.
                draw.set(base);
                draw.postConcat(zoom);
                RectF r = new RectF(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
                draw.mapRect(r);
                float dx = 0, dy = 0;
                if (r.width() <= getWidth()) dx = (getWidth() - r.width()) / 2f - r.left;
                else if (r.left > 0) dx = -r.left;
                else if (r.right < getWidth()) dx = getWidth() - r.right;
                if (r.height() <= getHeight()) dy = (getHeight() - r.height()) / 2f - r.top;
                else if (r.top > 0) dy = -r.top;
                else if (r.bottom < getHeight()) dy = getHeight() - r.bottom;
                zoom.postTranslate(dx, dy);
            }
            draw.set(base);
            draw.postConcat(zoom);
            setImageMatrix(draw);
        }
    }
}
