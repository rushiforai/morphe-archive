package dev.abotmaker.ramblerenhancements;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/**
 * Makes the dictation row and the small bar look like one object that travels between the top of
 * the keyboard and the bottom of the screen.
 *
 * <p>Minimizing moves the real bar, starting on top of the row. It is only drawn somewhere else, so
 * Gboard and touches always see it in its final place. Expanding moves a picture of the bar, because
 * Gboard removes the real one as soon as the keyboard starts to slide up.</p>
 */
final class RamblerRowMorph {
    private static final String TAG = "RamblerRowMorph";

    static final long MOVE_MS = 340L;
    /** The bar has round ends and side margins. A little wider, its buttons line up with the row's. */
    private static final float ROW_OVERSCAN = 1.05f;
    private static final float MIN_ROW_SCALE = 0.5f;
    private static final float MAX_ROW_SCALE = 1.15f;

    static final long RISE_MS = 320L;
    /** Leaves gently, but doesn't hesitate, because it answers a tap. */
    private static final Interpolator RISE = new PathInterpolator(0.2f, 0.1f, 0.1f, 1f);

    /** Upper limit for the way up. It normally ends together with the keyboard's slide. */
    private static final long RIDE_LIMIT_MS = 900L;
    private static final long NO_KEYBOARD_AFTER_MS = 150L;
    private static final long NO_KEYBOARD_FADE_MS = 90L;
    private static final long SLIDE_BEGINS_WITHIN_MS = 60L;
    /** The row is fully there before the bar on top of it starts to fade, so neither looks faint. */
    private static final float ROW_READY = 0.15f;
    private static final float SWAP_START = 0.15f;
    private static final float SWAP_END = 0.6f;
    /** Higher than the picture of the keyboard, which Gboard adds on top of the bar. */
    private static final float ABOVE_KEYBOARD_Z = 1000f;

    private static final Interpolator EASE = new PathInterpolator(0.3f, 0f, 0.1f, 1f);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static Runnable showRowAgain;
    private static boolean moving;
    private static Ride activeRide;

    private RamblerRowMorph() {
    }

    /** The bar is on its way down, so nothing should line up with it yet. */
    static boolean isMoving() {
        return moving;
    }

    // --- Minimize: the row travels down and becomes the bar ---

    /** Only used so {@link #playDown} knows the animation is ours. */
    static final class Down extends ValueAnimator {
        private final View bar;
        /** The bar's way as a share of the keyboard's, which has to leave the screen. */
        private float share = 0.85f;
        /** How far the keyboard slides, or 0 if unknown. */
        private int travel;
        private View holder;

        Down(View bar) {
            this.bar = bar;
        }
    }

    /** Returns null if there is no dictation row on screen to start from. */
    static Animator down(View bar) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return null;
        }
        finishRide();
        View row = RamblerPostDictationUndoChip.resolveToolbarHeaderView();
        if (!isUsableRow(row)) {
            return null;
        }
        View root = row.getRootView();
        Rect from = boundsInWindow(row);
        Down down = new Down(bar);
        down.setFloatValues(0f, 1f);
        down.setDuration(MOVE_MS);
        down.setInterpolator(EASE);
        ViewTreeObserver.OnPreDrawListener beforeDraw = () -> {
            // The bar gets its size and place during the first frame, after the animation ran.
            place(down, root, from, down.getAnimatedFraction());
            return true;
        };
        down.addUpdateListener(a -> place(down, root, from, a.getAnimatedFraction()));
        down.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                moving = true;
                root.getViewTreeObserver().addOnPreDrawListener(beforeDraw);
                RamblerLivePreviewOverlay.onKeyboardLeaving(MOVE_MS);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                // Also runs after a cancel. The same view is reused, so never leave it moved.
                moving = false;
                root.getViewTreeObserver().removeOnPreDrawListener(beforeDraw);
                clearMove(down);
                RamblerLivePreviewOverlay.followAnchor();
            }
        });
        hideRowInPicture(row);
        return down;
    }

    /**
     * Plays the keyboard's way out and the bar's way down as one movement. Returns false if the
     * second part isn't ours.
     */
    static boolean playDown(AnimatorSet set, Animator keyboard, Animator bar) {
        // Gboard has taken its picture of the keyboard by now.
        showRow();
        if (!(bar instanceof Down down)) {
            return false;
        }
        down.travel = travelOf(keyboard);
        keyboard.setDuration(MOVE_MS);
        keyboard.setInterpolator(t -> keyboardProgress(t, down.share));
        set.playTogether(keyboard, bar);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                // Gboard hides the bar when the set starts, and that can come after the bar's own
                // start. This runs before the first frame is drawn, so nothing blinks.
                Choreographer.getInstance().postFrameCallback(t -> {
                    if (down.isStarted()) {
                        down.bar.setVisibility(View.VISIBLE);
                    }
                });
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                down.bar.setVisibility(View.VISIBLE);
            }
        });
        return true;
    }

    /** Reads the slide's start and end from a copy, so Gboard's own listeners don't run. */
    static int travelOf(Animator slide) {
        if (!(slide instanceof ValueAnimator original)) {
            return 0;
        }
        ValueAnimator copy = original.clone();
        copy.removeAllListeners();
        copy.removeAllUpdateListeners();
        copy.setInterpolator(null);
        copy.setCurrentFraction(0f);
        Object start = copy.getAnimatedValue();
        copy.setCurrentFraction(1f);
        Object end = copy.getAnimatedValue();
        return start instanceof Integer a && end instanceof Integer b ? Math.max(0, b - a) : 0;
    }

    /**
     * The keyboard stays right below the bar until the bar has nearly arrived, and only then leaves
     * the screen behind it. Apps follow the keyboard's edge, so the bar never covers the text box.
     */
    static float keyboardProgress(float t, float barShare) {
        float rest = smooth(clamp((t - 0.5f) / 0.5f));
        return barShare * EASE.getInterpolation(t) + (1f - barShare) * rest;
    }

    /**
     * Gboard slides a picture of the keyboard away. Without this the row's buttons would be in the
     * picture and on the bar at the same time. The picture is taken before this call returns to the
     * main loop, so the row is never seen missing.
     */
    private static void hideRowInPicture(View row) {
        showRow();
        float alpha = row.getAlpha();
        row.setAlpha(0f);
        showRowAgain = () -> row.setAlpha(alpha);
        MAIN.post(RamblerRowMorph::showRow);
    }

    private static void showRow() {
        Runnable show = showRowAgain;
        showRowAgain = null;
        if (show != null) {
            show.run();
        }
    }

    private static void place(Down down, View root, Rect from, float progress) {
        View bar = down.bar;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        if (bar.getWidth() <= 0 || bar.getHeight() <= 0 || bar.getRootView() != root) {
            return;
        }
        Rect own = boundsInWindow(bar);
        down.share = clamp((own.exactCenterY() - from.exactCenterY())
                / Math.max(1f, down.travel > 0 ? down.travel : root.getHeight() - from.top));
        RectF at = between(from, own, progress);
        Matrix matrix = new Matrix();
        float scale = at.width() / bar.getWidth();
        matrix.setScale(scale, scale);
        matrix.postTranslate(at.left - own.left, at.top - own.top);
        bar.setAnimationMatrix(matrix);
        if (down.holder == null) {
            down.holder = holderOf(bar);
            if (down.holder != null) {
                down.holder.setTranslationZ(ABOVE_KEYBOARD_Z);
            }
        }
    }

    private static void clearMove(Down down) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            down.bar.setAnimationMatrix(null);
        }
        if (down.holder != null) {
            down.holder.setTranslationZ(0f);
            down.holder = null;
        }
    }

    /**
     * Gboard keeps each pop-up in a holder of its own, and all holders in one full-height layer. The
     * holder has no shadow, so its height only sets the drawing order. Null while the bar is alone.
     */
    static View holderOf(View bar) {
        View holder = bar;
        for (View layer = parentOf(bar); layer != null; layer = parentOf(layer)) {
            if (layer.getHeight() > 2 * bar.getHeight() && ((ViewGroup) layer).getChildCount() > 1) {
                return holder;
            }
            holder = layer;
        }
        return null;
    }

    // --- Expand: the bar rides up with the keyboard and becomes the row ---

    /**
     * Takes the picture. Returns null if that isn't possible. The returned animation is over at
     * once, so the keyboard can start to slide up right away.
     */
    static Animator up(View bar, long previewFadeMs) {
        finishRide();
        if (!bar.isShown() || bar.getWidth() <= 0 || bar.getHeight() <= 0) {
            return null;
        }
        Bitmap picture = Bitmap.createBitmap(bar.getWidth(), bar.getHeight(), Bitmap.Config.ARGB_8888);
        bar.draw(new Canvas(picture));
        Ride ride = new Ride(bar.getRootView(), picture, boundsInWindow(bar));
        Up handOver = new Up(ride);
        handOver.setFloatValues(0f, 1f);
        handOver.setDuration(1L);
        handOver.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                finishRide();
                activeRide = ride;
                ride.start();
                RamblerLivePreviewOverlay.onMinimizedBarLeaving(bar, previewFadeMs);
            }
        });
        return handOver;
    }

    /** Only used so {@link #softenRise} knows the animation is ours. */
    static final class Up extends ValueAnimator {
        private final Ride ride;

        private Up(Ride ride) {
            this.ride = ride;
        }
    }

    /** Gboard's own slide covers most of the way in its first frames. */
    static void softenRise(Animator bar, Animator keyboard) {
        if (bar instanceof Up up) {
            keyboard.setDuration(RISE_MS);
            keyboard.setInterpolator(t -> riseProgress(t, up.ride.headStart));
        }
    }

    /** Starts where the row meets the bar. Below that point there is nothing to see but a pause. */
    static float riseProgress(float t, float headStart) {
        return headStart + (1f - headStart) * RISE.getInterpolation(t);
    }

    static void finishRide() {
        Ride ride = activeRide;
        activeRide = null;
        if (ride != null) {
            ride.finish();
        }
    }

    /** Follows the keyboard itself instead of its own clock, so the two can't drift apart. */
    private static final class Ride implements ViewTreeObserver.OnPreDrawListener {
        private final View root;
        private final Picture picture;
        private final Rect from;
        private final ValueAnimator clock = ValueAnimator.ofFloat(0f, 1f);
        private View row;
        private float rowAlpha = 1f;
        private boolean running;
        private boolean slides;
        /** The part of the keyboard's way that lies below the bar. */
        private float headStart = 0.15f;

        Ride(View root, Bitmap bitmap, Rect from) {
            this.root = root;
            this.from = from;
            this.picture = new Picture(bitmap);
            picture.setBounds(0, 0, root.getWidth(), root.getHeight());
            picture.at.set(from);
        }

        void start() {
            running = true;
            root.getOverlay().add(picture);
            root.getViewTreeObserver().addOnPreDrawListener(this);
            clock.setDuration(RIDE_LIMIT_MS);
            clock.addUpdateListener(a -> root.postInvalidateOnAnimation());
            clock.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    finish();
                }
            });
            clock.start();
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (running && !follow()) {
                    finish();
                }
            } catch (Throwable t) {
                RamblerLog.w(TAG, "Bar could not follow the keyboard", t);
                finish();
            }
            return true;
        }

        /** Returns false once the bar has arrived. */
        private boolean follow() {
            if (row == null) {
                View found = RamblerPostDictationUndoChip.resolveToolbarHeaderView();
                if (!isUsableRow(found) || found.getRootView() != root) {
                    float gone = (clock.getCurrentPlayTime() - NO_KEYBOARD_AFTER_MS)
                            / (float) NO_KEYBOARD_FADE_MS;
                    picture.show(1f - clamp(gone));
                    return gone < 1f;
                }
                row = found;
                rowAlpha = found.getAlpha();
            } else if (!row.isShown() || row.getRootView() != root) {
                return false;
            }
            float below = 0f;
            int whole = 0;
            for (View v = row; v != null; v = parentOf(v)) {
                if (v.getTranslationY() > 0f) {
                    below += v.getTranslationY();
                    whole += v.getHeight();
                }
            }
            if (!slides && below > 0f) {
                slides = true;
                float end = boundsInWindow(row).exactCenterY() - below;
                headStart = Math.min(0.5f, clamp(1f - (from.exactCenterY() - end) / whole));
            }
            if (!slides && clock.getCurrentPlayTime() < SLIDE_BEGINS_WITHIN_MS) {
                row.setAlpha(0f);
                return true;
            }
            // The bar waits until the row reaches it, and rides on top of it from there.
            Rect now = boundsInWindow(row);
            float progress = rideProgress(from.exactCenterY(), now.exactCenterY(), below);
            now.offset(0, -Math.round(below));
            picture.at.set(between(now, from, 1f - progress));
            float swap = smooth(clamp((progress - SWAP_START) / (SWAP_END - SWAP_START)));
            picture.show(1f - swap);
            row.setAlpha(rowAlpha * smooth(clamp(progress / ROW_READY)));
            return progress < 0.995f;
        }

        void finish() {
            if (!running) {
                return;
            }
            running = false;
            if (activeRide == this) {
                activeRide = null;
            }
            root.getViewTreeObserver().removeOnPreDrawListener(this);
            root.getOverlay().remove(picture);
            clock.cancel();
            if (row != null) {
                row.setAlpha(rowAlpha);
            }
        }
    }

    private static final class Picture extends Drawable {
        final RectF at = new RectF();
        private final Bitmap bitmap;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

        Picture(Bitmap bitmap) {
            this.bitmap = bitmap;
        }

        void show(float alpha) {
            paint.setAlpha(Math.round(255f * alpha));
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawBitmap(bitmap, null, at, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** How far the bar has come, given where the row is now and how far it still has to go. */
    static float rideProgress(float barY, float rowY, float below) {
        float whole = barY - (rowY - below);
        return whole <= 0f ? 1f : clamp((barY - rowY) / whole);
    }

    // --- Shared ---

    /** Where the bar is between covering the row (0) and its own place (1). Keeps its proportions. */
    static RectF between(Rect row, Rect bar, float progress) {
        float rowScale = Math.max(MIN_ROW_SCALE,
                Math.min(MAX_ROW_SCALE, ROW_OVERSCAN * row.width() / bar.width()));
        float scale = rowScale + (1f - rowScale) * progress;
        float x = row.exactCenterX() + (bar.exactCenterX() - row.exactCenterX()) * progress;
        float y = row.exactCenterY() + (bar.exactCenterY() - row.exactCenterY()) * progress;
        float halfWidth = bar.width() * scale / 2f;
        float halfHeight = bar.height() * scale / 2f;
        return new RectF(x - halfWidth, y - halfHeight, x + halfWidth, y + halfHeight);
    }

    private static boolean isUsableRow(View row) {
        return row != null && row.isAttachedToWindow() && row.isShown()
                && row.getWidth() > 0 && row.getHeight() > 0 && row.getRootView() instanceof ViewGroup;
    }

    private static Rect boundsInWindow(View view) {
        int[] loc = new int[2];
        view.getLocationInWindow(loc);
        return new Rect(loc[0], loc[1], loc[0] + view.getWidth(), loc[1] + view.getHeight());
    }

    private static View parentOf(View view) {
        ViewParent parent = view.getParent();
        return parent instanceof View ? (View) parent : null;
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }
}
