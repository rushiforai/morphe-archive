package dev.jason.gboardpatches.extension.settings;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Pixel-measured Samsung One UI 8 switch drawables used across all GboardSamsung settings screens.
 *
 * <p>Signature One UI Blue:
 * <ul>
 *   <li>ON track: #0381FE (light) / #3E91FF (dark)</li>
 *   <li>OFF track: #9A999E (light) / #646368 (dark)</li>
 *   <li>Track: 36x21dp, thumb: 15.7dp pure white circle, uniform ~2.65dp inset</li>
 * </ul>
 */
public final class GboardPatchesSwitchDrawables {
    public static final int TRACK_WIDTH_DP = 36;
    public static final int TRACK_HEIGHT_DP = 21;
    public static final int THUMB_BOX_DP = 18;
    public static final int HORIZONTAL_PADDING_DP = 0;
    public static final float THUMB_RADIUS_DP = 7.85f;
    public static final float THUMB_INSET_DP = 2.65f;
    public static final int ONE_UI_BLUE_LIGHT = 0xFF0381FE;
    public static final int ONE_UI_BLUE_DARK = 0xFF3E91FF;
    public static final int OFF_TRACK_LIGHT = 0xFF9A999E;
    public static final int OFF_TRACK_DARK = 0xFF646368;
    private static final long ANIMATION_DURATION_MS = 160L;

    private GboardPatchesSwitchDrawables() {
    }

    public static final class Colors {
        public final int checkedTrack;
        public final int uncheckedTrack;
        public final int uncheckedOutline;
        public final int checkedThumb;
        public final int uncheckedThumb;
        public final int checkMark;

        public Colors(int checkedTrack, int uncheckedTrack, int uncheckedOutline,
                int checkedThumb, int uncheckedThumb, int checkMark) {
            this.checkedTrack = checkedTrack;
            this.uncheckedTrack = uncheckedTrack;
            this.uncheckedOutline = uncheckedOutline;
            this.checkedThumb = checkedThumb;
            this.uncheckedThumb = uncheckedThumb;
            this.checkMark = checkMark;
        }
    }

    abstract static class AnimatedStateDrawable extends Drawable {
        final float density;
        final Colors colors;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float checkedProgress;
        float pressedProgress;
        private boolean checked;
        private boolean pressed;
        private ValueAnimator checkedAnimator;
        private ValueAnimator pressedAnimator;

        AnimatedStateDrawable(float density, Colors colors) {
            this.density = density;
            this.colors = colors;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean nextChecked = false;
            boolean nextPressed = false;
            boolean enabled = false;
            if (state != null) {
                for (int value : state) {
                    if (value == android.R.attr.state_checked) {
                        nextChecked = true;
                    } else if (value == android.R.attr.state_pressed) {
                        nextPressed = true;
                    } else if (value == android.R.attr.state_enabled) {
                        enabled = true;
                    }
                }
            }
            nextPressed = nextPressed && enabled;
            boolean changed = false;
            if (nextChecked != checked) {
                checked = nextChecked;
                checkedAnimator = animate(checkedAnimator, checkedProgress, checked ? 1f : 0f,
                        true);
                changed = true;
            }
            if (nextPressed != pressed) {
                pressed = nextPressed;
                pressedAnimator = animate(pressedAnimator, pressedProgress, pressed ? 1f : 0f,
                        false);
                changed = true;
            }
            return changed;
        }

        private ValueAnimator animate(ValueAnimator running, float from, float to,
                boolean checkedChannel) {
            if (running != null) {
                running.cancel();
            }
            if (!canAnimate()) {
                setProgress(checkedChannel, to);
                return null;
            }
            ValueAnimator animator = ValueAnimator.ofFloat(from, to);
            animator.setDuration(ANIMATION_DURATION_MS);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(animation ->
                    setProgress(checkedChannel, (float) animation.getAnimatedValue()));
            animator.start();
            return animator;
        }

        private void setProgress(boolean checkedChannel, float value) {
            if (checkedChannel) {
                checkedProgress = value;
            } else {
                pressedProgress = value;
            }
            invalidateSelf();
        }

        private boolean canAnimate() {
            Callback callback = getCallback();
            return callback instanceof View && ((View) callback).isAttachedToWindow();
        }

        int px(float valueDp) {
            return Math.round(valueDp * density);
        }

        @Override
        public boolean getPadding(Rect padding) {
            int horizontal = px(HORIZONTAL_PADDING_DP);
            padding.set(horizontal, 0, horizontal, 0);
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    public static final class TrackDrawable extends AnimatedStateDrawable {
        private final RectF rect = new RectF();

        public TrackDrawable(float density, Colors colors) {
            super(density, colors);
        }

        @Override
        public int getIntrinsicWidth() {
            return px(TRACK_WIDTH_DP);
        }

        @Override
        public int getIntrinsicHeight() {
            return px(TRACK_HEIGHT_DP);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float height = Math.min(bounds.height(), px(TRACK_HEIGHT_DP));
            float top = bounds.centerY() - (height / 2f);
            rect.set(bounds.left, top, bounds.right, top + height);
            float radius = height / 2f;

            boolean isLight = isLightColor(colors.uncheckedTrack);
            int offTrack = isLight ? OFF_TRACK_LIGHT : OFF_TRACK_DARK;
            int onTrack = isLight ? ONE_UI_BLUE_LIGHT : ONE_UI_BLUE_DARK;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(blend(offTrack, onTrack, checkedProgress));
            canvas.drawRoundRect(rect, radius, radius, paint);
        }

        private static boolean isLightColor(int base) {
            float lum = (0.299f * Color.red(base) + 0.587f * Color.green(base)
                    + 0.114f * Color.blue(base)) / 255f;
            return lum > 0.55f;
        }
    }

    public static final class ThumbDrawable extends AnimatedStateDrawable {
        public ThumbDrawable(float density, Colors colors) {
            super(density, colors);
        }

        @Override
        public int getIntrinsicWidth() {
            return px(THUMB_BOX_DP);
        }

        @Override
        public int getIntrinsicHeight() {
            return px(THUMB_BOX_DP);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float insetPx = THUMB_INSET_DP * density;
            float radiusPx = THUMB_RADIUS_DP * density;
            float halfBox = bounds.width() / 2f;
            float desiredOffset = (insetPx + radiusPx) - halfBox;
            float shiftX = desiredOffset * (1f - (2f * checkedProgress));
            float centerX = bounds.exactCenterX() + shiftX;
            float centerY = bounds.exactCenterY();
            float drawRadius = radiusPx + (0.5f * density * pressedProgress);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(centerX, centerY, drawRadius, paint);
        }
    }

    static int blend(int from, int to, float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        float inverse = 1f - clamped;
        return Color.argb(
                Math.round((Color.alpha(from) * inverse) + (Color.alpha(to) * clamped)),
                Math.round((Color.red(from) * inverse) + (Color.red(to) * clamped)),
                Math.round((Color.green(from) * inverse) + (Color.green(to) * clamped)),
                Math.round((Color.blue(from) * inverse) + (Color.blue(to) * clamped)));
    }
}
