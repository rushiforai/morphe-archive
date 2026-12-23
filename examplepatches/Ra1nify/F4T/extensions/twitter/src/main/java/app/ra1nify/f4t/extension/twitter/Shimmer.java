package app.ra1nify.f4t.extension.twitter;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;

/**
 * Harpy shimmer / skeleton loading primitives.
 *
 * Sweep: 5-stop horizontal gradient [card@30%, card@30%, secondary, card@30%, card@30%]
 * at offsets 0 / 0.35 / 0.5 / 0.65 / 1.0, 1500ms left-to-right infinite, 250ms fade-in.
 */
final class Shimmer {

    private static final int NEUTRAL_BASE = 0xFF2A2F3A;
    private static final int NEUTRAL_SWEEP = 0xFF8A93A5;
    private static final int CARD_ALPHA_30 = 77;

    private Shimmer() {
    }

    static Drawable create(HarpyTheme theme) {
        return create(theme, 0);
    }

    static Drawable create(HarpyTheme theme, int radiusPx) {
        int base = HarpyTheme.withAlpha(theme.card, CARD_ALPHA_30);
        return new ShimmerDrawable(base, theme.secondary, radiusPx,
                !theme.performanceMode);
    }

    static Drawable createNeutral() {
        return new ShimmerDrawable(NEUTRAL_BASE, NEUTRAL_SWEEP, 0);
    }

    static View tweetPlaceholder(Context context, HarpyTheme theme) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(context, 12));
        root.setBackground(bg);
        int pad = dp(context, 16);
        root.setPadding(pad, pad, pad, pad);

        // Header row: 42dp circle avatar, 16dp gap, 2 head bars (0.75 / 0.50).
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        View avatar = new View(context);
        avatar.setBackground(create(theme, dp(context, 21)));
        header.addView(avatar, new LinearLayout.LayoutParams(dp(context, 42), dp(context, 42)));

        View spacer = new View(context);
        header.addView(spacer, new LinearLayout.LayoutParams(dp(context, 16), 1));

        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.VERTICAL);
        addBar(head, context, theme, 0.75f, 0);
        addBar(head, context, theme, 0.50f, dp(context, 8));
        header.addView(head, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // 16dp gap, then 3 body bars (0.60 / 1.00 / 0.80) with 8dp line gaps.
        addBar(root, context, theme, 0.60f, dp(context, 16));
        addBar(root, context, theme, 1.00f, dp(context, 8));
        addBar(root, context, theme, 0.80f, dp(context, 8));

        return root;
    }

    /** Harpy UserPlaceholder (vol 23): cardless 42dp avatar + 3 bars (0.75/0.30/1.00), r=12dp. */
    static View userPlaceholder(Context context, HarpyTheme theme) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.TOP);
        int padH = dp(context, 16);
        int padV = dp(context, 8);
        root.setPadding(padH, padV, padH, padV);

        View avatar = new View(context);
        avatar.setBackground(create(theme, dp(context, 21)));
        root.addView(avatar, new LinearLayout.LayoutParams(dp(context, 42), dp(context, 42)));

        View spacer = new View(context);
        root.addView(spacer, new LinearLayout.LayoutParams(dp(context, 16), 1));

        LinearLayout bars = new LinearLayout(context);
        bars.setOrientation(LinearLayout.VERTICAL);
        addBar(bars, context, theme, 0.75f, 0, dp(context, 12));
        addBar(bars, context, theme, 0.30f, dp(context, 8), dp(context, 12));
        addBar(bars, context, theme, 1.00f, dp(context, 8), dp(context, 12));
        root.addView(bars, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return root;
    }

    private static void addBar(LinearLayout parent, Context context, HarpyTheme theme,
                               float fraction, int topMarginPx) {
        addBar(parent, context, theme, fraction, topMarginPx, dp(context, 7));
    }

    private static void addBar(LinearLayout parent, Context context, HarpyTheme theme,
                               float fraction, int topMarginPx, int radiusPx) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMarginPx;
        parent.addView(bar(context, theme, fraction, radiusPx), params);
    }

    // One 15dp-tall bar: weighted shimmer fill plus invisible weighted filler.
    private static View bar(Context context, HarpyTheme theme, float fraction, int radiusPx) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int barHeight = dp(context, 15);

        View fill = new View(context);
        fill.setBackground(create(theme, radiusPx));
        row.addView(fill, new LinearLayout.LayoutParams(0, barHeight, fraction));

        View filler = new View(context);
        row.addView(filler, new LinearLayout.LayoutParams(0, barHeight, 1f - fraction));
        return row;
    }

    private static int dp(Context context, float value) {
        return HarpySpacing.dp(context, value);
    }

    private static final class ShimmerDrawable extends Drawable {

        private static final long DURATION_MS = 1500;
        private static final long FADE_IN_MS = 250;
        private static final float[] POSITIONS = {0f, 0.35f, 0.5f, 0.65f, 1.0f};

        private final int baseColor;
        private final int[] gradientColors;
        private final int radiusPx;
        private final boolean animate;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix matrix = new Matrix();
        private final Path clipPath = new Path();
        private final RectF clipRect = new RectF();

        private Shader shader;
        private int shaderWidth = -1;
        private ValueAnimator animator;
        private float fraction;
        private int alpha = 255;
        private ColorFilter colorFilter;
        private long fadeStartMs;

        ShimmerDrawable(int baseColor, int sweepColor, int radiusPx) {
            this(baseColor, sweepColor, radiusPx, true);
        }

        ShimmerDrawable(int baseColor, int sweepColor, int radiusPx, boolean animate) {
            this.baseColor = baseColor;
            this.gradientColors = new int[]{baseColor, baseColor, sweepColor, baseColor, baseColor};
            this.radiusPx = radiusPx;
            this.animate = animate;
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                stopAnimator();
                return;
            }
            if (getCallback() == null || !isVisible()) {
                stopAnimator();
            } else {
                startAnimatorIfNeeded();
            }

            int width = bounds.width();
            ensureShader(width);

            paint.setAlpha(Math.round(alpha * fadeFactor()));
            paint.setColorFilter(colorFilter);

            int saveCount = -1;
            if (radiusPx > 0) {
                float radius = Math.min(radiusPx,
                        Math.min(bounds.width(), bounds.height()) * 0.5f);
                saveCount = canvas.save();
                clipPath.reset();
                clipRect.set(bounds);
                clipPath.addRoundRect(clipRect, radius, radius, Path.Direction.CW);
                canvas.clipPath(clipPath);
            }

            paint.setShader(null);
            paint.setColor(baseColor);
            canvas.drawRect(bounds, paint);

            matrix.reset();
            matrix.setTranslate(bounds.left + fraction * 2f * width - width, 0f);
            shader.setLocalMatrix(matrix);
            paint.setShader(shader);
            canvas.drawRect(bounds, paint);

            if (saveCount >= 0) {
                canvas.restoreToCount(saveCount);
            }
        }

        private float fadeFactor() {
            if (fadeStartMs == 0) return 1f;
            long elapsed = SystemClock.uptimeMillis() - fadeStartMs;
            if (elapsed >= FADE_IN_MS) return 1f;
            if (elapsed <= 0) return 0f;
            return elapsed / (float) FADE_IN_MS;
        }

        private void ensureShader(int width) {
            if (shader != null && shaderWidth == width) return;
            shader = new LinearGradient(0f, 0f, width, 0f,
                    gradientColors, POSITIONS, Shader.TileMode.CLAMP);
            shaderWidth = width;
        }

        private void startAnimatorIfNeeded() {
            if (!animate) {
                fraction = 0.5f;
                return;
            }
            if (animator == null) {
                animator = ValueAnimator.ofFloat(0f, 1f);
                animator.setDuration(DURATION_MS);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setRepeatMode(ValueAnimator.RESTART);
                animator.setInterpolator(new LinearInterpolator());
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        if (getCallback() == null || !isVisible() || getBounds().isEmpty()) {
                            animation.cancel();
                            fadeStartMs = 0;
                            return;
                        }
                        fraction = (Float) animation.getAnimatedValue();
                        invalidateSelf();
                    }
                });
            }
            if (!animator.isRunning()) {
                fadeStartMs = SystemClock.uptimeMillis();
                animator.start();
            }
        }

        private void stopAnimator() {
            if (animator != null && animator.isRunning()) {
                animator.cancel();
            }
            fadeStartMs = 0;
        }

        @Override
        public boolean setVisible(boolean visible, boolean restart) {
            boolean changed = super.setVisible(visible, restart);
            if (!visible) {
                stopAnimator();
            } else if (animate && !getBounds().isEmpty()) {
                startAnimatorIfNeeded();
            }
            return changed;
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            invalidateSelf();
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            this.colorFilter = colorFilter;
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            if (alpha == 255
                    && ((baseColor >>> 24) & 0xFF) == 255
                    && ((gradientColors[2] >>> 24) & 0xFF) == 255) {
                return PixelFormat.OPAQUE;
            }
            return PixelFormat.TRANSLUCENT;
        }
    }
}
