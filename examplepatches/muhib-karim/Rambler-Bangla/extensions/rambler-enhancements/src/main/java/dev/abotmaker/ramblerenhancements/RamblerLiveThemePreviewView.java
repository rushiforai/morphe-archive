package dev.abotmaker.ramblerenhancements;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;

/**
 * Interactive mini-keyboard live preview card mounted inside Patches -> Appearance & Theme ->
 * Live Themes & Effects. Tapping or swiping any key fires the real renderer, sound pack, and haptics.
 */
public final class RamblerLiveThemePreviewView extends View {
    private static final String[] ROW1 = {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"};
    private static final String[] ROW2 = {"a", "s", "d", "f", "g", "h", "j", "k", "l"};
    private static final String[] ROW3 = {"⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"};

    private final RamblerLiveThemeRenderer renderer = new RamblerLiveThemeRenderer();
    private final Paint keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cardRect = new RectF();
    private final RectF keyRect = new RectF();
    private final RectF spaceRect = new RectF();
    private final Path clipPath = new Path();

    private RamblerLiveThemesSettings.Config config;
    private float density;
    private boolean attached;
    private boolean loopScheduled;
    private float lastPressedX = -1f, lastPressedY = -1f;
    private long lastPressedMs;
    private long lastTouchMs;

    private final Runnable frameRunnable = new Runnable() {
        @Override public void run() {
            loopScheduled = false;
            if (!attached || getVisibility() != VISIBLE) return;
            invalidate();
            scheduleNext();
        }
    };

    public RamblerLiveThemePreviewView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        renderer.setDensity(density);
        config = RamblerLiveThemesSettings.readConfig(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(Math.max(1f, density));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(false);
        setContentDescription("Live keyboard theme preview. Tap keys to test ripples, buddy, sound, and haptics.");
    }

    public void reloadConfig() {
        RamblerLiveThemesSettings.invalidateCache();
        config = RamblerLiveThemesSettings.readConfig(getContext());
        invalidate();
        scheduleNext();
    }

    @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = resolveSize(Math.round(360f * density), widthMeasureSpec);
        int h = resolveSize(Math.round(214f * density), heightMeasureSpec);
        setMeasuredDimension(w, h);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        config = RamblerLiveThemesSettings.readConfig(getContext());
        scheduleNext();
    }

    @Override protected void onDetachedFromWindow() {
        attached = false;
        removeCallbacks(frameRunnable);
        loopScheduled = false;
        super.onDetachedFromWindow();
    }

    @Override protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == VISIBLE && attached) {
            reloadConfig();
        } else {
            removeCallbacks(frameRunnable);
            loopScheduled = false;
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event == null) return false;
        int action = event.getActionMasked();
        float x = event.getX();
        float y = event.getY();
        long now = SystemClock.uptimeMillis();
        RamblerLiveThemesSettings.Config cfg = effectivePreviewConfig();
        if (action == MotionEvent.ACTION_DOWN) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            int keyCode = guessKeyCode(x, y);
            lastPressedX = x;
            lastPressedY = y;
            lastPressedMs = now;
            lastTouchMs = now;
            renderer.onTap(x, y, keyCode, now);
            RamblerLiveThemeSoundEngine.previewSound(getContext(), cfg.soundPack, cfg.soundVolume, keyCode);
            RamblerLiveThemeHapticsEngine.playPreviewHaptic(getContext(), cfg.hapticProfile, cfg.hapticStrength, keyCode);
            invalidate();
            scheduleNext();
            return true;
        } else if (action == MotionEvent.ACTION_MOVE) {
            lastTouchMs = now;
            renderer.onSwipeMove(x, y, now);
            invalidate();
            scheduleNext();
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        RamblerLiveThemesSettings.Config cfg = effectivePreviewConfig();
        long now = SystemClock.uptimeMillis();

        cardRect.set(0f, 0f, w, h);
        clipPath.reset();
        clipPath.addRoundRect(cardRect, 18f * density, 18f * density, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        renderer.drawBackground(canvas, w, h, now, cfg);
        drawMiniKeyboardKeys(canvas, w, h, now, cfg);
        renderer.drawForeground(canvas, w, h, now, cfg);

        strokePaint.setColor(Color.argb(65, 255, 255, 255));
        canvas.drawRoundRect(cardRect, 18f * density, 18f * density, strokePaint);
        canvas.restore();
    }

    private RamblerLiveThemesSettings.Config effectivePreviewConfig() {
        RamblerLiveThemesSettings.Config c = config != null ? config : RamblerLiveThemesSettings.readConfig(getContext());
        if (c.enabled) return c;
        // Preview always renders the selected look live even while master toggle is off.
        return new RamblerLiveThemesSettings.Config(
                true, c.presetId, c.scene, c.surface, c.keyOpacity, c.tapEffect, c.swipeTrail,
                c.buddy, c.accent, c.soundPack, c.soundVolume, c.hapticProfile, c.hapticStrength, c.perfMode);
    }

    private void drawMiniKeyboardKeys(Canvas canvas, int w, int h, long now, RamblerLiveThemesSettings.Config cfg) {
        float padX = 7f * density;
        float topY = 34f * density;
        float bottomPad = 8f * density;
        float rowGap = 5f * density;
        float keyGap = 4f * density;
        float availH = h - topY - bottomPad - rowGap * 3f;
        float rowH = Math.max(24f * density, availH / 4f);
        boolean light = cfg.isLightSurface();
        boolean lightDeck = cfg.isLightSceneOrDeck();
        boolean matte = cfg.isMatte3dSurface();
        boolean lens = cfg.isLiquidLensSurface();
        boolean metal = cfg.isBrushedMetalSurface();
        boolean retro = cfg.isRetroBevelSurface();
        int accent = cfg.resolvedAccentArgb();
        int keyAlpha = Math.max(48, Math.min(255, Math.round(cfg.keyOpacity * 2.55f)));

        // Subtle suggestion strip text matching deck brightness
        labelPaint.setTextSize(11.5f * density);
        labelPaint.setColor(lightDeck ? Color.argb(205, 0x1B, 0x1E, 0x24) : Color.argb(220, 0xF0, 0xF5, 0xFA));
        canvas.drawText("Tap keys to preview live", w * 0.42f, 21f * density, labelPaint);

        drawRow(canvas, ROW1, padX, topY, w - padX * 2f, rowH, keyGap, light, matte, lens, metal, retro, keyAlpha, accent, false, now);
        float y2 = topY + rowH + rowGap;
        float r2Inset = (w - padX * 2f) * 0.05f;
        drawRow(canvas, ROW2, padX + r2Inset, y2, w - (padX + r2Inset) * 2f, rowH, keyGap, light, matte, lens, metal, retro, keyAlpha, accent, false, now);
        float y3 = y2 + rowH + rowGap;
        drawRow(canvas, ROW3, padX, y3, w - padX * 2f, rowH, keyGap, light, matte, lens, metal, retro, keyAlpha, accent, true, now);

        // Bottom row: ?১২৩, spacebar, Enter
        float y4 = y3 + rowH + rowGap;
        float usableW = w - padX * 2f;
        float symW = usableW * 0.18f;
        float enterW = usableW * 0.18f;
        float spaceW = usableW - symW - enterW - keyGap * 2f;
        drawKey(canvas, padX, y4, symW, rowH, "?১২৩", false, light, matte, lens, metal, retro, keyAlpha, accent, now);
        spaceRect.set(padX + symW + keyGap, y4, padX + symW + keyGap + spaceW, y4 + rowH);
        renderer.setSpacebarRect(spaceRect);
        drawKey(canvas, spaceRect.left, spaceRect.top, spaceRect.width(), spaceRect.height(), "বাংলা • EN", false, light, matte, lens, metal, retro, keyAlpha, accent, now);
        drawKey(canvas, spaceRect.right + keyGap, y4, enterW, rowH, "↵", true, light, matte, lens, metal, retro, keyAlpha, accent, now);
    }

    private void drawRow(Canvas canvas, String[] labels, float x0, float y0, float totalW, float h, float gap,
            boolean light, boolean matte, boolean lens, boolean metal, boolean retro,
            int keyAlpha, int accent, boolean highlightLast, long now) {
        float kw = (totalW - gap * (labels.length - 1)) / labels.length;
        for (int i = 0; i < labels.length; i++) {
            boolean isAccent = highlightLast && i == labels.length - 1;
            drawKey(canvas, x0 + i * (kw + gap), y0, kw, h, labels[i], isAccent, light, matte, lens, metal, retro, keyAlpha, accent, now);
        }
    }

    private void drawKey(Canvas canvas, float x, float y, float kw, float kh, String label, boolean accentKey,
            boolean light, boolean matte, boolean lens, boolean metal, boolean retro,
            int keyAlpha, int accent, long now) {
        float r = (retro ? 4f : (lens ? 9f : 7f)) * density;
        boolean glow = (now - lastPressedMs) < 160L && lastPressedX >= x && lastPressedX <= x + kw && lastPressedY >= y && lastPressedY <= y + kh;
        float dy = glow ? 1.5f * density : 0f;

        if (matte || metal) {
            int lip = accentKey
                    ? Color.rgb(Math.max(0, Color.red(accent) - 46), Math.max(0, Color.green(accent) - 38), Math.max(0, Color.blue(accent) - 32))
                    : (light ? Color.rgb(0xC5, 0xC2, 0xBC) : Color.rgb(0x13, 0x14, 0x17));
            lipPaint.setColor(lip);
            keyRect.set(x, y + 2.2f * density, x + kw, y + kh);
            canvas.drawRoundRect(keyRect, r, r, lipPaint);
        }

        int baseColor = accentKey ? accent
                : (retro ? Color.rgb(0xD8, 0xD5, 0xCE)
                : (metal ? Color.rgb(0x36, 0x3B, 0x44)
                : (light ? Color.rgb(0xF6, 0xF5, 0xF2)
                : (matte ? Color.rgb(0x2B, 0x2C, 0x31)
                : (lens ? Color.rgb(0x11, 0x22, 0x30) : Color.rgb(0x0E, 0x1D, 0x24))))));
        int alpha = accentKey ? Math.max(210, keyAlpha) : (glow ? Math.min(255, keyAlpha + 48) : (metal || retro ? Math.max(215, keyAlpha) : keyAlpha));
        keyPaint.setColor(Color.argb(alpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor)));
        keyRect.set(x, y + dy, x + kw, y + kh - ((matte || metal) ? 2f * density : 0f));
        canvas.drawRoundRect(keyRect, r, r, keyPaint);

        if (retro) {
            strokePaint.setColor(Color.argb(235, 255, 255, 255));
            canvas.drawLine(keyRect.left + 1f, keyRect.top + 1f, keyRect.right - 1f, keyRect.top + 1f, strokePaint);
            canvas.drawLine(keyRect.left + 1f, keyRect.top + 1f, keyRect.left + 1f, keyRect.bottom - 1f, strokePaint);
            strokePaint.setColor(Color.argb(220, 0x78, 0x7C, 0x84));
            canvas.drawLine(keyRect.left + 1f, keyRect.bottom - 1f, keyRect.right - 1f, keyRect.bottom - 1f, strokePaint);
            canvas.drawLine(keyRect.right - 1f, keyRect.top + 1f, keyRect.right - 1f, keyRect.bottom - 1f, strokePaint);
        } else {
            strokePaint.setColor(Color.argb(lens ? 128 : (metal ? 82 : (light ? 48 : 56)), 255, 255, 255));
            canvas.drawRoundRect(keyRect, r, r, strokePaint);
        }

        labelPaint.setTextSize((label.length() > 2 ? 10.5f : 13.5f) * density);
        labelPaint.setColor(accentKey ? Color.WHITE : (light ? Color.rgb(0x1B, 0x1E, 0x24) : Color.rgb(0xF5, 0xF7, 0xFA)));
        canvas.drawText(label, keyRect.centerX(), keyRect.centerY() + 4.5f * density, labelPaint);
    }

    private int guessKeyCode(float x, float y) {
        if (y > getHeight() * 0.74f) {
            if (x > getWidth() * 0.80f) return 66; // Enter
            if (x > getWidth() * 0.20f) return 62; // Space
        } else if (y > getHeight() * 0.56f && x > getWidth() * 0.86f) {
            return 67; // Backspace
        }
        return 29 + Math.max(0, Math.min(25, Math.round((x / Math.max(1, getWidth())) * 25f)));
    }

    private boolean isReducedMotion() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return ValueAnimator.getDurationScale() <= 0f;
            }
            return Settings.Global.getFloat(
                    getContext().getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) <= 0f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void scheduleNext() {
        if (!attached || loopScheduled || getVisibility() != VISIBLE) return;
        long now = SystemClock.uptimeMillis();
        long delay = renderer.recommendedFrameDelayMs(now, effectivePreviewConfig(), false, isReducedMotion());
        if (delay < 0L) return;
        delay = (now - lastTouchMs) < 2500L ? Math.max(33L, delay) : Math.max(66L, delay);
        loopScheduled = true;
        postDelayed(frameRunnable, delay);
    }
}
