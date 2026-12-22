package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

/**
 * Native Reddit-themed skeletons for chats, messages, and media tiles (with a left-to-right sliding shimmer
 * sweep for loading images), plus a drawable-aware media ImageView that fades in loaded images and keeps
 * stickers transparent.
 */
final class ChatSkeletons {
    private static final long PULSE_HALF_MS = 700L;
    private static final long SHIMMER_SWEEP_MS = 1250L;
    private static final long FADE_IN_MS = 180L;

    private ChatSkeletons() {}

    static View chatRow(Context ctx) {
        LinearLayout row = new PulseLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(ctx, 58));
        row.setPaddingRelative(dp(ctx, 16), dp(ctx, 9), dp(ctx, 16), dp(ctx, 9));

        row.addView(block(ctx, true, 0), new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPaddingRelative(dp(ctx, 12), 0, 0, 0);

        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(dp(ctx, 140), dp(ctx, 13));
        col.addView(block(ctx, false, 6), titleLp);

        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(dp(ctx, 200), dp(ctx, 11));
        subLp.topMargin = dp(ctx, 7);
        col.addView(block(ctx, false, 5), subLp);

        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    static View messageRow(Context ctx) {
        LinearLayout row = new PulseLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPaddingRelative(dp(ctx, 16), dp(ctx, 10), dp(ctx, 16), dp(ctx, 10));

        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40));
        avLp.topMargin = dp(ctx, 2);
        row.addView(block(ctx, true, 0), avLp);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPaddingRelative(dp(ctx, 12), 0, 0, 0);

        LinearLayout head = new LinearLayout(ctx);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(block(ctx, false, 6), new LinearLayout.LayoutParams(dp(ctx, 112), dp(ctx, 12)));
        head.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
        head.addView(block(ctx, false, 5), new LinearLayout.LayoutParams(dp(ctx, 46), dp(ctx, 10)));
        col.addView(head, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams line1 = new LinearLayout.LayoutParams(-1, dp(ctx, 12));
        line1.topMargin = dp(ctx, 8);
        line1.setMarginEnd(dp(ctx, 24));
        col.addView(block(ctx, false, 6), line1);

        LinearLayout.LayoutParams line2 = new LinearLayout.LayoutParams(dp(ctx, 172), dp(ctx, 11));
        line2.topMargin = dp(ctx, 6);
        col.addView(block(ctx, false, 5), line2);

        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    static View mediaRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        int pad = dp(ctx, 16);
        int gap = dp(ctx, ChatMediaRows.GUTTER_DP) / 2;
        int rowGap = dp(ctx, ChatMediaRows.ROW_GAP_DP) / 2;
        row.setPaddingRelative(pad, rowGap, pad, rowGap);
        for (int i = 0; i < ChatMediaRows.MOST; i++) {
            SquareView tile = new SquareView(ctx);
            tile.addView(shimmerSurface(ctx, 12), new FrameLayout.LayoutParams(-1, -1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.setMargins(i == 0 ? 0 : gap, 0, i == ChatMediaRows.MOST - 1 ? 0 : gap, 0);
            row.addView(tile, lp);
        }
        return row;
    }

    static View shimmerSurface(Context ctx, int cornerDp) {
        return new ShimmerView(ctx, color(ctx, "rdt_field_color"), dp(ctx, cornerDp));
    }

    private static View block(Context ctx, boolean circle, int cornerDp) {
        View view = new View(ctx);
        view.setBackground(surface(ctx, circle, cornerDp));
        return view;
    }

    private static GradientDrawable surface(Context ctx, boolean circle, int cornerDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color(ctx, "rdt_field_color"));
        if (circle) bg.setShape(GradientDrawable.OVAL);
        else bg.setCornerRadius(dp(ctx, cornerDp));
        return bg;
    }

    /** ImageView that hides its backing shimmer and fades in smoothly once Glide supplies a drawable. */
    static final class MediaImageView extends ImageView {
        private View shimmer;
        private boolean transparent;
        private Runnable onDrawableLoaded;

        MediaImageView(Context context) {
            super(context);
        }

        void attachShimmer(View shimmerView) {
            this.shimmer = shimmerView;
        }

        void setOnDrawableLoaded(Runnable listener) {
            this.onDrawableLoaded = listener;
        }

        /** Sets how the picture fills its box. {@code MATRIX} means fill the width and keep the top. */
        void place(ScaleType type) {
            if (getScaleType() != type) setScaleType(type);
            fitTop();
        }

        private void fitTop() {
            Drawable d = getDrawable();
            int vw = getWidth(), vh = getHeight();
            if (getScaleType() != ScaleType.MATRIX || d == null || vw <= 0 || vh <= 0) return;
            int dw = d.getIntrinsicWidth(), dh = d.getIntrinsicHeight();
            if (dw <= 0 || dh <= 0) return;
            float scale = Math.max((float) vw / dw, (float) vh / dh);
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate((vw - dw * scale) / 2f, 0f);
            setImageMatrix(matrix);
        }

        @Override protected boolean setFrame(int l, int t, int r, int b) {
            boolean changed = super.setFrame(l, t, r, b);
            fitTop();
            return changed;
        }

        void prepare(boolean sticker, boolean hasUrl) {
            transparent = sticker;
            animate().cancel();
            if (sticker) {
                setAlpha(1f);
                if (shimmer != null) shimmer.setVisibility(GONE);
            } else {
                setAlpha(hasUrl ? 0f : 1f);
                if (shimmer != null) shimmer.setVisibility(hasUrl ? VISIBLE : GONE);
            }
        }

        @Override
        public void setImageDrawable(Drawable drawable) {
            super.setImageDrawable(drawable);
            if (drawable == null) return;
            fitTop();
            if (shimmer != null) shimmer.setVisibility(GONE);
            animate().cancel();
            if (transparent || !ValueAnimator.areAnimatorsEnabled()) {
                setAlpha(1f);
            } else if (getAlpha() < 1f) {
                animate().alpha(1f).setDuration(FADE_IN_MS).start();
            }
            if (onDrawableLoaded != null && drawable.getIntrinsicWidth() > 0 && drawable.getIntrinsicHeight() > 0) {
                onDrawableLoaded.run();
            }
        }
    }

    private static ObjectAnimator pulse(View target) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(target, View.ALPHA, 1f, 0.45f);
        anim.setDuration(PULSE_HALF_MS);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setRepeatMode(ValueAnimator.REVERSE);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private static final class PulseLayout extends LinearLayout {
        private ObjectAnimator anim;

        PulseLayout(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            sync();
        }

        @Override protected void onVisibilityChanged(View changed, int visibility) {
            super.onVisibilityChanged(changed, visibility);
            sync();
        }

        @Override protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            sync();
        }

        @Override protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }

        private void sync() {
            if (isShown() && getWindowVisibility() == VISIBLE && ValueAnimator.areAnimatorsEnabled()) {
                if (anim == null) anim = pulse(this);
                if (!anim.isStarted()) anim.start();
            } else {
                stop();
            }
        }

        private void stop() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            setAlpha(1f);
        }
    }

    /** Left-to-right sliding shimmer sweep over a rounded neutral surface (matching native chat image placeholders). */
    private static final class ShimmerView extends View {
        private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix matrix = new Matrix();
        private final RectF bounds = new RectF();
        private final float radius;
        private final int sheenColor;
        private LinearGradient shader;
        private int shaderWidth;
        private ValueAnimator anim;

        ShimmerView(Context context, int baseColor, float cornerRadiusPx) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            radius = cornerRadiusPx;
            basePaint.setColor(baseColor);
            int lum = (299 * Color.red(baseColor) + 587 * Color.green(baseColor) + 114 * Color.blue(baseColor)) / 1000;
            sheenColor = lum < 128 ? Color.argb(0x28, 255, 255, 255) : Color.argb(0x96, 255, 255, 255);
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            bounds.set(0f, 0f, w, h);
            if (w > 0 && w != shaderWidth) {
                shaderWidth = w;
                float band = Math.max(w * 0.7f, 1f);
                shader = new LinearGradient(
                        0f, 0f, band, h * 0.2f,
                        new int[]{Color.TRANSPARENT, sheenColor, Color.TRANSPARENT},
                        new float[]{0f, 0.5f, 1f},
                        Shader.TileMode.CLAMP);
                sheenPaint.setShader(shader);
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            if (bounds.isEmpty()) return;
            canvas.drawRoundRect(bounds, radius, radius, basePaint);
            if (shader != null && ValueAnimator.areAnimatorsEnabled()) {
                float phase = (SystemClock.uptimeMillis() % SHIMMER_SWEEP_MS) / (float) SHIMMER_SWEEP_MS;
                float w = bounds.width();
                float band = w * 0.7f;
                float tx = -band + phase * (w + band * 2f);
                matrix.setTranslate(tx, 0f);
                shader.setLocalMatrix(matrix);
                canvas.drawRoundRect(bounds, radius, radius, sheenPaint);
            }
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            sync();
        }

        @Override protected void onVisibilityChanged(View changed, int visibility) {
            super.onVisibilityChanged(changed, visibility);
            sync();
        }

        @Override protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            sync();
        }

        @Override protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }

        private void sync() {
            if (isShown() && getWindowVisibility() == VISIBLE && ValueAnimator.areAnimatorsEnabled()) {
                if (anim == null) {
                    anim = ValueAnimator.ofFloat(0f, 1f);
                    anim.setDuration(SHIMMER_SWEEP_MS);
                    anim.setRepeatCount(ValueAnimator.INFINITE);
                    anim.setRepeatMode(ValueAnimator.RESTART);
                    anim.setInterpolator(new LinearInterpolator());
                    anim.addUpdateListener(a -> invalidate());
                }
                if (!anim.isStarted()) anim.start();
            } else {
                stop();
            }
        }

        private void stop() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
        }
    }

    private static final class SquareView extends FrameLayout {
        SquareView(Context context) { super(context); }
        @Override protected void onMeasure(int w, int h) { super.onMeasure(w, w); }
    }
}
