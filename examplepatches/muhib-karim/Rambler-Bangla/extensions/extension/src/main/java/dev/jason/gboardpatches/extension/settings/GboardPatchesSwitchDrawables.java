package dev.jason.gboardpatches.extension.settings;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

final class GboardPatchesSwitchDrawables {
    static final int TRACK_WIDTH_DP = 52, TRACK_HEIGHT_DP = 32, THUMB_BOX_DP = 32, HORIZONTAL_PADDING_DP = 6;
    private static final long ANIMATION_DURATION_MS = 160L;
    private GboardPatchesSwitchDrawables() { }

    static final class Colors {
        final int checkedTrack, uncheckedTrack, uncheckedOutline, checkedThumb, uncheckedThumb, checkMark;
        Colors(int ct, int ut, int uo, int cth, int uth, int cm) {
            checkedTrack = ct; uncheckedTrack = ut; uncheckedOutline = uo; checkedThumb = cth; uncheckedThumb = uth; checkMark = cm;
        }
    }

    abstract static class AnimatedStateDrawable extends Drawable {
        final float density; final Colors colors; final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float checkedProgress, pressedProgress; private boolean checked, pressed; private ValueAnimator checkedAnimator, pressedAnimator;
        AnimatedStateDrawable(float density, Colors colors) { this.density = density; this.colors = colors; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] state) {
            boolean nc = false, np = false, en = false;
            if (state != null) for (int v : state) {
                if (v == android.R.attr.state_checked) nc = true; else if (v == android.R.attr.state_pressed) np = true; else if (v == android.R.attr.state_enabled) en = true;
            }
            np &= en; boolean changed = false;
            if (nc != checked) { checked = nc; checkedAnimator = animate(checkedAnimator, checkedProgress, nc ? 1f : 0f, true); changed = true; }
            if (np != pressed) { pressed = np; pressedAnimator = animate(pressedAnimator, pressedProgress, np ? 1f : 0f, false); changed = true; }
            return changed;
        }

        private ValueAnimator animate(ValueAnimator running, float from, float to, boolean checkedCh) {
            if (running != null) running.cancel();
            if (!(getCallback() instanceof View v && v.isAttachedToWindow())) { setProgress(checkedCh, to); return null; }
            ValueAnimator a = ValueAnimator.ofFloat(from, to); a.setDuration(ANIMATION_DURATION_MS); a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(anim -> setProgress(checkedCh, (float) anim.getAnimatedValue())); a.start(); return a;
        }
        private void setProgress(boolean checkedCh, float val) { if (checkedCh) checkedProgress = val; else pressedProgress = val; invalidateSelf(); }
        int px(float dp) { return Math.round(dp * density); }
        @Override public boolean getPadding(Rect p) { int h = px(HORIZONTAL_PADDING_DP); p.set(h, 0, h, 0); return true; }
        @Override public void setAlpha(int a) { paint.setAlpha(a); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); invalidateSelf(); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    static final class TrackDrawable extends AnimatedStateDrawable {
        private final RectF rect = new RectF();
        TrackDrawable(float d, Colors c) { super(d, c); }
        @Override public int getIntrinsicWidth() { return px(TRACK_WIDTH_DP); }
        @Override public int getIntrinsicHeight() { return px(TRACK_HEIGHT_DP); }
        @Override public void draw(Canvas canvas) {
            Rect b = getBounds(); if (b.isEmpty()) return;
            float h = Math.min(b.height(), px(TRACK_HEIGHT_DP)), top = b.centerY() - h / 2f, r = h / 2f;
            rect.set(b.left, top, b.right, top + h);
            paint.setStyle(Paint.Style.FILL); paint.setColor(blend(colors.uncheckedTrack, colors.checkedTrack, checkedProgress)); canvas.drawRoundRect(rect, r, r, paint);
            float stroke = 2f * density, inset = stroke / 2f; rect.inset(inset, inset);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(stroke); paint.setColor(blend(colors.uncheckedOutline, colors.checkedTrack, checkedProgress));
            canvas.drawRoundRect(rect, r - inset, r - inset, paint);
        }
    }

    static final class ThumbDrawable extends AnimatedStateDrawable {
        private final Path checkPath = new Path();
        ThumbDrawable(float d, Colors c) { super(d, c); paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND); }
        @Override public int getIntrinsicWidth() { return px(THUMB_BOX_DP); }
        @Override public int getIntrinsicHeight() { return px(THUMB_BOX_DP); }
        @Override public void draw(Canvas canvas) {
            Rect b = getBounds(); if (b.isEmpty()) return;
            float cx = b.exactCenterX(), cy = b.exactCenterY(), rDp = 8f + 4f * checkedProgress; rDp += (14f - rDp) * pressedProgress;
            paint.setStyle(Paint.Style.FILL); paint.setColor(blend(colors.uncheckedThumb, colors.checkedThumb, checkedProgress)); canvas.drawCircle(cx, cy, rDp * density, paint);
            if (checkedProgress <= 0.01f) return;
            float iconSize = 16f * density, s = iconSize / 24f, l = cx - iconSize / 2f, t = cy - iconSize / 2f;
            checkPath.reset(); checkPath.moveTo(l + 5f * s, t + 12.5f * s); checkPath.lineTo(l + 9.5f * s, t + 17f * s); checkPath.lineTo(l + 19f * s, t + 7.5f * s);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.4f * s); int c = colors.checkMark;
            paint.setColor(Color.argb(Math.round(Color.alpha(c) * checkedProgress), Color.red(c), Color.green(c), Color.blue(c)));
            canvas.drawPath(checkPath, paint);
        }
    }

    static int blend(int from, int to, float frac) {
        float c = Math.max(0f, Math.min(1f, frac)), inv = 1f - c;
        return Color.argb(Math.round(Color.alpha(from) * inv + Color.alpha(to) * c), Math.round(Color.red(from) * inv + Color.red(to) * c),
                Math.round(Color.green(from) * inv + Color.green(to) * c), Math.round(Color.blue(from) * inv + Color.blue(to) * c));
    }
}
