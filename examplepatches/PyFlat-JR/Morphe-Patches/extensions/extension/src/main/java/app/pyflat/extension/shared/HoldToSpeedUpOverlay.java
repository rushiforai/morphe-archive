// Ported from Morphe's YouTube hold gesture (github.com/MorpheApp/morphe-patches), Copyright 2026 Morphe, GPLv3.
package app.pyflat.extension.shared;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

import java.util.Locale;

final class HoldToSpeedUpOverlay extends View {
    private static final int SURFACE = 0xCC101218;
    private static final int LABEL_SURFACE = 0x8C000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int AMBER = 0xFFFBBF24;
    private static final int RED = 0xFFFF4E45;
    private static final float BORDER_ALPHA = 0.18f;

    private static final float DESIGN_HEIGHT_DP = 200;
    private static final float MIN_SCALE = 0.8f;
    private static final float FULLSCREEN_SHARE = 0.9f;

    private static final float PILL_HEIGHT = 30;
    private static final float LOCK_RADIUS = 21;
    private static final float LOCK_RADIUS_ARMED = 24;
    private static final float LOCK_ICON_SIZE = 18;
    private static final float LABEL_HEIGHT = 20;
    private static final float BADGE_HEIGHT = 26;
    private static final float BADGE_TOUCH_HEIGHT = 44;

    private static final long ARROW_PULSE_MS = 900;
    private static final long RIPPLE_MS = 450;

    private final float density;
    private float scale = 1;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final RectF badgeBounds = new RectF();

    private final Spring pillShown = new Spring(380, 0.7f);
    private final Spring lockShown = new Spring(380, 0.7f);
    private final Spring lockArmed = new Spring(500, 0.6f);
    private final Spring badgeShown = new Spring(300, 1);
    private final Spring[] springs = {pillShown, lockShown, lockArmed, badgeShown};

    private String speedText = "";
    private float accent;
    private float lockProgress;
    private boolean lockIsArmed;
    private String lockLabel = "";
    private long rippleStart;
    private String badgeText = "";
    private boolean badgeLocked;

    private long lastFrame;

    HoldToSpeedUpOverlay(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        text.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        text.setTextAlign(Paint.Align.CENTER);
    }

    void showPill(String speedText, float speed) {
        this.speedText = speedText;
        accent = speed >= 3 ? 2 : speed > 2 ? 1 : 0;
        pillShown.setTarget(1);
        invalidate();
    }

    void hidePill() {
        pillShown.setTarget(0);
        invalidate();
    }

    void showLockTarget() {
        lockProgress = 0;
        lockIsArmed = false;
        lockLabel = lockHint();
        lockArmed.snapTo(0);
        lockShown.setTarget(1);
        invalidate();
    }

    void setLockProgress(float progress, boolean armed) {
        lockProgress = progress;
        if (armed != lockIsArmed) {
            if (armed) {
                rippleStart = SystemClock.uptimeMillis();
            }
            lockLabel = armed ? lockRelease(speedText) : lockHint();
        }
        lockIsArmed = armed;
        lockArmed.setTarget(armed ? 1 : 0);
        invalidate();
    }

    void hideLockTarget() {
        lockShown.setTarget(0);
        invalidate();
    }

    void setBadge(String speedText, boolean locked, float alpha) {
        badgeShown.setTarget(alpha);
        if (alpha > 0) {
            badgeText = speedText;
            badgeLocked = locked;
        }
        invalidate();
    }

    boolean isOnBadge(float x, float y) {
        if (!badgeLocked || badgeShown.target() <= 0 || badgeBounds.isEmpty()) return false;
        final float grow = Math.max(0, (dp(BADGE_TOUCH_HEIGHT) - badgeBounds.height()) / 2);
        return x >= badgeBounds.left && x <= badgeBounds.right
                && y >= badgeBounds.top - grow && y <= badgeBounds.bottom + grow;
    }

    private static boolean isGerman() {
        return "de".equals(Locale.getDefault().getLanguage());
    }

    private static String lockHint() {
        return isGerman() ? "Nach unten ziehen zum Sperren" : "Pull down to lock";
    }

    private static String lockRelease(String speedText) {
        return isGerman() ? "Loslassen, um " + speedText + " zu sperren" : "Release to lock " + speedText;
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        scale = Math.max(MIN_SCALE, Math.min(1, height / (DESIGN_HEIGHT_DP * density)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final long now = SystemClock.uptimeMillis();
        final float seconds = lastFrame == 0 ? 0 : (now - lastFrame) / 1000f;
        boolean moving = false;
        for (Spring spring : springs) {
            moving |= spring.advance(seconds);
        }

        drawBadge(canvas);
        drawLockTarget(canvas, now);
        drawPill(canvas, now);

        moving |= pillShown.value() > 0.01f || now - rippleStart < RIPPLE_MS;
        if (moving) {
            lastFrame = now;
            postInvalidateOnAnimation();
        } else {
            lastFrame = 0;
        }
    }

    private void drawPill(Canvas canvas, long now) {
        final float shown = pillShown.value();
        if (shown <= 0.01f) return;
        final float alpha = clamp01(shown);

        text.setTextSize(dp(13));
        final float textWidth = text.measureText(speedText);
        final float arrowsWidth = dp(13);
        final float headerWidth = textWidth + dp(6) + arrowsWidth;

        final float width = headerWidth + dp(28);
        final float height = dp(PILL_HEIGHT);
        final float centerX = getWidth() / 2f;
        final float top = topMargin();
        final float centerY = top + height / 2;
        final int accentColor = accentColor();

        canvas.save();
        final float pop = 0.82f + 0.18f * shown;
        canvas.scale(pop, pop, centerX, centerY);

        rect.set(centerX - width / 2, top, centerX + width / 2, top + height);
        drawSurface(canvas, height / 2, SURFACE, lerpColor(WHITE, accentColor, 0.5f),
                BORDER_ALPHA + 0.2f * clamp01(accent), alpha);

        final float textCenterX = centerX - headerWidth / 2 + textWidth / 2;
        text.setColor(withAlpha(accentColor, alpha));
        canvas.drawText(speedText, textCenterX, centerY - (text.ascent() + text.descent()) / 2, text);

        drawArrows(canvas, centerX + headerWidth / 2 - arrowsWidth, centerY, now, alpha);
        canvas.restore();
    }

    private void drawArrows(Canvas canvas, float left, float centerY, long now, float alpha) {
        final double phase = (now % ARROW_PULSE_MS) / (double) ARROW_PULSE_MS * 2 * Math.PI;
        final float pulse = (float) (0.5 - 0.5 * Math.cos(phase));
        final float size = dp(5.5f);
        final float x = left + dp(1) * pulse;

        fill.setColor(withAlpha(WHITE, alpha * (0.65f + 0.35f * pulse)));
        for (int i = 0; i < 2; i++) {
            final float start = x + i * dp(6);
            path.rewind();
            path.moveTo(start, centerY - size / 2);
            path.lineTo(start + size * 0.9f, centerY);
            path.lineTo(start, centerY + size / 2);
            path.close();
            canvas.drawPath(path, fill);
        }
    }

    private void drawLockTarget(Canvas canvas, long now) {
        final float shown = lockShown.value();
        if (shown <= 0.01f) return;
        final float alpha = clamp01(shown);
        final float armed = lockArmed.value();
        final float armedColor = clamp01(armed);

        final float centerX = getWidth() / 2f;
        final float rise = (1 - shown) * dp(24);
        final float labelCenterY = getHeight() - dp(isFullscreen() ? 28 : 18) - dp(LABEL_HEIGHT / 2) + rise;
        final float centerY = labelCenterY - dp(LABEL_HEIGHT / 2 + 6 + LOCK_RADIUS_ARMED) - lockProgress * dp(8);
        final float radius = lerp(dp(LOCK_RADIUS), dp(LOCK_RADIUS_ARMED), armed);

        canvas.save();
        final float pop = 0.7f + 0.3f * shown;
        canvas.scale(pop, pop, centerX, centerY);

        final long rippleAge = now - rippleStart;
        if (rippleAge < RIPPLE_MS) {
            final float t = rippleAge / (float) RIPPLE_MS;
            stroke.setStrokeWidth(dp(2));
            stroke.setColor(withAlpha(WHITE, alpha * 0.9f * (1 - t)));
            canvas.drawCircle(centerX, centerY, radius * (1 + 0.85f * t), stroke);
        }

        rect.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
        drawSurface(canvas, radius, lerpColor(SURFACE, 0xEBFF4E45, armedColor), WHITE,
                0.22f + 0.33f * armedColor, alpha);

        final float ringRadius = radius + dp(3.5f);
        stroke.setStrokeWidth(dp(2.5f));
        stroke.setColor(withAlpha(WHITE, alpha * 0.14f));
        canvas.drawCircle(centerX, centerY, ringRadius, stroke);
        if (lockProgress > 0) {
            stroke.setColor(withAlpha(lerpColor(RED, WHITE, armedColor), alpha));
            rect.set(centerX - ringRadius, centerY - ringRadius, centerX + ringRadius, centerY + ringRadius);
            canvas.drawArc(rect, -90, 360 * lockProgress, false, stroke);
        }

        drawLockIcon(canvas, centerX, centerY, dp(LOCK_ICON_SIZE), armedColor, withAlpha(WHITE, alpha));
        canvas.restore();

        final String label = lockLabel;
        text.setTextSize(dp(11));
        final float labelWidth = text.measureText(label) + dp(20);
        rect.set(centerX - labelWidth / 2, labelCenterY - dp(LABEL_HEIGHT / 2),
                centerX + labelWidth / 2, labelCenterY + dp(LABEL_HEIGHT / 2));
        fill.setColor(withAlpha(LABEL_SURFACE, alpha));
        canvas.drawRoundRect(rect, dp(LABEL_HEIGHT / 2), dp(LABEL_HEIGHT / 2), fill);
        text.setColor(withAlpha(WHITE, alpha * 0.9f));
        canvas.drawText(label, centerX, labelCenterY - (text.ascent() + text.descent()) / 2, text);
    }

    private void drawBadge(Canvas canvas) {
        final float alpha = badgeShown.value();
        if (alpha <= 0.01f) {
            badgeBounds.setEmpty();
            return;
        }

        text.setTextSize(dp(11.5f));
        final float textWidth = text.measureText(badgeText);
        final float width = dp(12) + dp(5) + textWidth + (badgeLocked ? dp(14) : 0) + dp(20);
        final float contentWidth = width - dp(20);
        final float iconSize = dp(12);
        final float crossSize = dp(7);
        final float height = dp(BADGE_HEIGHT);
        final float centerX = getWidth() / 2f;
        final float top = topMargin() - (1 - clamp01(alpha * 2)) * dp(6);
        final float centerY = top + height / 2;

        badgeBounds.set(centerX - width / 2, top, centerX + width / 2, top + height);
        rect.set(badgeBounds);
        drawSurface(canvas, height / 2, SURFACE, WHITE, BORDER_ALPHA, alpha);

        float x = centerX - contentWidth / 2;
        drawLockIcon(canvas, x + iconSize / 2, centerY, iconSize, badgeLocked ? 1 : 0, withAlpha(WHITE, alpha));
        x += iconSize + dp(5);
        text.setColor(withAlpha(WHITE, alpha));
        canvas.drawText(badgeText, x + textWidth / 2, centerY - (text.ascent() + text.descent()) / 2, text);
        if (badgeLocked) {
            x += textWidth + dp(7);
            stroke.setStrokeWidth(dp(1.4f));
            stroke.setColor(withAlpha(WHITE, alpha * 0.7f));
            final float half = crossSize / 2;
            final float crossX = x + half;
            canvas.drawLine(crossX - half, centerY - half, crossX + half, centerY + half, stroke);
            canvas.drawLine(crossX - half, centerY + half, crossX + half, centerY - half, stroke);
        }
    }

    private void drawLockIcon(Canvas canvas, float centerX, float centerY, float size, float closed, int color) {
        final float unit = size / 24;
        final float left = centerX - size / 2;
        final float top = centerY - size / 2;

        stroke.setStrokeWidth(2.2f * unit);
        stroke.setColor(color);
        rect.set(left + 5 * unit, top + 11 * unit, left + 19 * unit, top + 21 * unit);
        canvas.drawRoundRect(rect, 2.5f * unit, 2.5f * unit, stroke);

        path.rewind();
        path.moveTo(left + 8 * unit, top + 11 * unit);
        path.lineTo(left + 8 * unit, top + 7 * unit);
        rect.set(left + 8 * unit, top + 3 * unit, left + 16 * unit, top + 11 * unit);
        path.arcTo(rect, 180, lerp(150, 180, closed));
        if (closed > 0) {
            path.rLineTo(0, 4 * unit * closed);
        }
        canvas.drawPath(path, stroke);
    }

    private void drawSurface(Canvas canvas, float radius, int color, int borderColor, float borderAlpha, float alpha) {
        shadowFill.setColor(withAlpha(color, alpha));
        shadowFill.setShadowLayer(dp(8), 0, dp(3), withAlpha(0x66000000, alpha));
        canvas.drawRoundRect(rect, radius, radius, shadowFill);

        stroke.setStrokeWidth(dp(1));
        stroke.setColor(withAlpha(borderColor, alpha * borderAlpha));
        final float inset = dp(0.5f);
        rect.inset(inset, inset);
        canvas.drawRoundRect(rect, radius - inset, radius - inset, stroke);
        rect.inset(-inset, -inset);
    }

    private int accentColor() {
        return accent <= 1 ? lerpColor(WHITE, AMBER, clamp01(accent)) : lerpColor(AMBER, RED, clamp01(accent - 1));
    }

    private boolean isFullscreen() {
        final View root = getRootView();
        return root != null && root.getHeight() > 0 && getHeight() >= root.getHeight() * FULLSCREEN_SHARE;
    }

    private float topMargin() {
        return dp(isFullscreen() ? 16 : 10);
    }

    private float dp(float value) {
        return value * density * scale;
    }

    private static float clamp01(float value) {
        return Math.max(0, Math.min(1, value));
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    private static int withAlpha(int color, float alpha) {
        final int scaled = Math.round((color >>> 24) * clamp01(alpha));
        return (scaled << 24) | (color & 0x00FFFFFF);
    }

    private static int lerpColor(int from, int to, float t) {
        final int a = Math.round(lerp(from >>> 24, to >>> 24, t));
        final int r = Math.round(lerp((from >> 16) & 0xFF, (to >> 16) & 0xFF, t));
        final int g = Math.round(lerp((from >> 8) & 0xFF, (to >> 8) & 0xFF, t));
        final int b = Math.round(lerp(from & 0xFF, to & 0xFF, t));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
