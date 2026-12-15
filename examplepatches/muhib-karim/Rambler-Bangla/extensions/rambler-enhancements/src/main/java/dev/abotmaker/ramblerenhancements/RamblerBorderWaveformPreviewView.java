package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

/**
 * Live interactive preview card rendering BOTH a Circular Rambler+ Orb and a Horizontal Floating
 * Voice Pill side-by-side, animated by dedicated {@link RamblerBorderWaveformRenderer} instances
 * with zero per-frame allocations in {@link #onDraw(Canvas)}.
 */
public final class RamblerBorderWaveformPreviewView extends View {
    private static final String TAG = "RamblerBorderPreview";
    private static final String BADGE_BANGLA = "\u09ac\u09be\u0982";

    private final float density;
    private final RamblerBorderWaveformRenderer orbRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerBorderWaveformRenderer pillRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator orbBrandAnimator =
            new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator pillBrandAnimator =
            new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();

    private final Paint cardBgPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint cardBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint surfacePaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentWellPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint iconFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint badgeBgPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint badgeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint.FontMetrics fmScratch = new Paint.FontMetrics();

    private final RectF cardRect = new RectF(), orbRect = new RectF(), pillRect = new RectF(), tempRect = new RectF();
    private final Path iconPath = new Path();

    private RamblerWaveformSettings.SettingsSnapshot snapshot = RamblerWaveformSettings.defaultSnapshot();
    private int previewStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
    private long lastNanos;
    private float demoTime;
    private boolean attached, animating;
    private boolean cachedDarkMode = true, cachedAmoledMode, cachedReduceMotion;
    private int cachedAccent = RamblerWaveformPrimitives.DEFAULT_ACCENT;

    private final Runnable frameTicker = () -> {
        if (!isEffectivelyVisible()) {
            animating = false;
            return;
        }
        invalidate();
    };

    public RamblerBorderWaveformPreviewView(Context context) {
        super(context);
        this.density = RamblerWaveformPrimitives.densityOrDefault(context, 2.0f);
        cardBorderPaint.setStyle(Paint.Style.STROKE);
        cardBorderPaint.setStrokeWidth(Math.max(1f, density));
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(dp(1.05f));
        badgeBorderPaint.setStyle(Paint.Style.STROKE);
        badgeBorderPaint.setStrokeWidth(dp(0.85f));
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        setMinimumHeight(Math.round(dp(88f)));
        setContentDescription("Live Orb and Floating Toolbar border animation preview");
        refreshThemeCache();
    }

    private void refreshThemeCache() {
        Context ctx = getContext();
        cachedDarkMode = RamblerWaveformPrimitives.isDarkMode(ctx);
        cachedAmoledMode = cachedDarkMode && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
        cachedReduceMotion = RamblerWaveformPrimitives.isReduceMotion(ctx);
        cachedAccent = RamblerWaveformPrimitives.resolveThemeAccent(ctx);
    }

    public void setPreviewState(RamblerWaveformSettings.SettingsSnapshot snapshot, int stage) {
        String prevListen = this.snapshot != null ? this.snapshot.getListeningStyle() : null;
        String prevProc = this.snapshot != null ? this.snapshot.getProcessingStyle() : null;
        if (snapshot != null) {
            this.snapshot = snapshot;
        }
        int normalized = (stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING
                || stage == RamblerBorderWaveformRenderer.STAGE_IDLE)
                ? stage : RamblerBorderWaveformRenderer.STAGE_LISTENING;
        if (normalized == RamblerBorderWaveformRenderer.STAGE_IDLE
                || (this.snapshot != null && (!this.snapshot.getListeningStyle().equals(prevListen)
                        || !this.snapshot.getProcessingStyle().equals(prevProc)))) {
            orbBrandAnimator.reset();
            pillBrandAnimator.reset();
        }
        previewStage = normalized;
        invalidate();
        scheduleFrameIfVisible();
    }

    public void triggerCommitSweep() {
        long nowMs = SystemClock.uptimeMillis();
        orbRenderer.triggerCommitSweep(nowMs);
        pillRenderer.triggerCommitSweep(nowMs);
        lastNanos = 0L;
        invalidate();
        scheduleFrameIfVisible();
    }

    int getPreviewStageForTesting() { return previewStage; }
    RamblerWaveformSettings.SettingsSnapshot getSnapshotForTesting() { return snapshot; }
    boolean isAnimatingForTesting() { return animating; }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(
                resolveSize(Math.round(dp(320f)), widthMeasureSpec),
                resolveSize(Math.round(dp(92f)), heightMeasureSpec));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        refreshThemeCache();
        resumeFrameTickerIfVisible();
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        refreshThemeCache();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        stopAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != View.VISIBLE || !isShown()) { stopAnimation(); } else { resumeFrameTickerIfVisible(); }
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility != View.VISIBLE || !isShown()) { stopAnimation(); } else { resumeFrameTickerIfVisible(); }
    }

    private boolean isEffectivelyVisible() {
        return attached && isAttachedToWindow() && getWindowVisibility() == View.VISIBLE
                && getVisibility() == View.VISIBLE && isShown();
    }

    private void stopAnimation() {
        animating = false;
        removeCallbacks(frameTicker);
    }

    private void scheduleFrameIfVisible() {
        if (isEffectivelyVisible()) {
            animating = true;
            removeCallbacks(frameTicker);
            postOnAnimation(frameTicker);
        }
    }

    private void resumeFrameTickerIfVisible() {
        if (isEffectivelyVisible()) {
            lastNanos = SystemClock.elapsedRealtimeNanos();
            scheduleFrameIfVisible();
        } else {
            stopAnimation();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        try {
            int w = getWidth(), h = getHeight();
            if (w <= 16 || h <= 16) {
                return;
            }
            boolean isDark = cachedDarkMode, isAmoled = cachedAmoledMode, reduceMotion = cachedReduceMotion;
            int accent = cachedAccent, onAccent = RamblerWaveformPrimitives.isLightColor(accent) ? 0xFF111318 : Color.WHITE;

            float cardCorner = dp(18f), cardInset = dp(1f);
            cardRect.set(cardInset, cardInset, w - cardInset, h - cardInset);
            cardBgPaint.setColor(isAmoled ? 0xFF06070A : (isDark ? 0xFF12141A : 0xFFF0F2F7));
            canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBgPaint);
            cardBorderPaint.setColor(isDark ? 0x24FFFFFF : 0x1A0F172A);
            canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBorderPaint);

            float padX = dp(16f), gap = dp(18f);
            float orbD = Math.max(dp(40f), Math.min(dp(RamblerFloatingVoiceToolbarView.ORB_DIAMETER_DP), h - dp(24f)));
            float availForPill = w - padX * 2f - orbD - gap;
            if (availForPill < dp(104f)) {
                gap = dp(12f);
                padX = dp(10f);
                availForPill = Math.max(dp(84f), w - padX * 2f - orbD - gap);
            }
            float pillW = Math.min(dp(196f), availForPill);
            float pillH = Math.min(dp(44f), Math.max(dp(34f), orbD * 0.76f));
            float startX = (w - (orbD + gap + pillW)) * 0.5f, cy = h * 0.5f;

            orbRect.set(startX, cy - orbD * 0.5f, startX + orbD, cy + orbD * 0.5f);
            float pillLeft = orbRect.right + gap;
            pillRect.set(pillLeft, cy - pillH * 0.5f, pillLeft + pillW, cy + pillH * 0.5f);

            int widgetSurface = isAmoled ? 0xFF000000 : (isDark ? 0xFF1E2025 : 0xFFFFFFFF);
            int widgetElevated = isAmoled ? 0xFF161922 : (isDark ? 0xFF2B2F39 : 0xFFE6EBF3);
            int widgetRim = isAmoled ? 0x3DFFFFFF : (isDark ? 0x29FFFFFF : 0x1C000000);
            int fgNormal = isDark ? 0xFFF1F3F6 : 0xFF1A1D24;
            int fgMuted = isDark ? 0xB8F1F3F6 : 0xAD1A1D24;
            int shadowColor = isDark ? 0x5A000000 : 0x22000000;
            boolean activeStage = previewStage != RamblerBorderWaveformRenderer.STAGE_IDLE;

            long nowNanos = SystemClock.elapsedRealtimeNanos();
            float dt = RamblerWaveformPrimitives.stepDtSeconds(nowNanos, lastNanos, 0.05f);
            lastNanos = nowNanos;
            if (!reduceMotion) {
                demoTime = RamblerWaveformPrimitives.wrapPhase(demoTime + dt, 3600f);
            }
            float level01 = previewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING
                    ? (reduceMotion ? 0.62f : HexDotScopeSimulation.demoLevel(demoTime)) : 0f;
            long nowUptimeMs = SystemClock.uptimeMillis();

            float orbRadius = orbD * 0.5f, pillRadius = pillH * 0.5f;
            drawWidgetBackdrop(canvas, orbRect, orbRadius, shadowColor, widgetSurface, widgetRim);
            drawOrbInterior(canvas, orbRect, isDark, activeStage, accent, widgetElevated, widgetRim, fgNormal, dt, level01, reduceMotion);

            drawWidgetBackdrop(canvas, pillRect, pillRadius, shadowColor, widgetSurface, widgetRim);
            drawPillInterior(canvas, pillRect, pillRadius, isDark, activeStage, accent, onAccent,
                    widgetElevated, widgetRim, fgNormal, fgMuted, dt, level01, reduceMotion);

            boolean keepOrb = orbRenderer.drawBorder(canvas, orbRect, orbRadius, density, isDark, accent,
                    snapshot, previewStage, dt, level01, reduceMotion, nowUptimeMs);
            boolean keepPill = pillRenderer.drawBorder(canvas, pillRect, pillRadius, density, isDark, accent,
                    snapshot, previewStage, dt, level01, reduceMotion, nowUptimeMs);

            if ((keepOrb || keepPill) && isEffectivelyVisible()) {
                scheduleFrameIfVisible();
            } else {
                animating = false;
            }
        } catch (Throwable err) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to draw border waveform preview", err);
        }
    }

    private void drawWidgetBackdrop(Canvas canvas, RectF rect, float radius, int shadowColor, int surfaceColor, int rimColor) {
        shadowPaint.setColor(shadowColor);
        tempRect.set(rect.left - dp(0.8f), rect.top + dp(2f), rect.right + dp(0.8f), rect.bottom + dp(2.8f));
        canvas.drawRoundRect(tempRect, radius + dp(0.8f), radius + dp(0.8f), shadowPaint);
        surfacePaint.setColor(surfaceColor);
        canvas.drawRoundRect(rect, radius, radius, surfacePaint);
        rimPaint.setColor(rimColor);
        canvas.drawRoundRect(rect, radius, radius, rimPaint);
    }

    private void drawOrbInterior(
            Canvas canvas, RectF rect, boolean isDark, boolean activeStage, int accent,
            int badgeBg, int rimColor, int fgNormal, float dt, float level01, boolean reduceMotion) {
        float cx = rect.centerX(), cy = rect.centerY();
        boolean drewBrandHero = activeStage && orbBrandAnimator.drawActiveOrbCenterpiece(
                canvas, rect, density, isDark, accent, snapshot, previewStage, dt, level01, reduceMotion);
        if (!drewBrandHero) {
            if (activeStage) {
                accentWellPaint.setColor(RamblerWaveformPrimitives.applyAlpha(accent, isDark ? 0.22f : 0.14f));
                canvas.drawCircle(cx, cy, rect.width() * 0.44f, accentWellPaint);
            }
            float size = rect.width() * 0.205f;
            RamblerWaveformPrimitives.drawRamblerMicSparkleIcon(canvas, cx, cy - dp(4.2f), size,
                    Math.max(dp(1.35f), size * 0.15f), activeStage ? (isDark ? Color.WHITE : accent) : fgNormal,
                    iconFillPaint, iconStrokePaint, tempRect, iconPath);
        }

        badgeTextPaint.setTextSize(dp(8.4f));
        float bW = RamblerWaveformPrimitives.clamp(badgeTextPaint.measureText(BADGE_BANGLA) + dp(10f), dp(24f), rect.width() * 0.72f);
        drawBadgePill(canvas, cx, rect.bottom - dp(9.2f), bW, dp(13f), badgeBg,
                activeStage ? RamblerWaveformPrimitives.applyAlpha(accent, 0.72f) : rimColor, fgNormal);
    }

    private void drawPillInterior(
            Canvas canvas, RectF rect, float pillRadius, boolean isDark, boolean activeStage,
            int accent, int onAccent, int elevatedBg, int rimColor, int fgNormal, int fgMuted,
            float dt, float level01, boolean reduceMotion) {
        if (activeStage && snapshot != null && snapshot.isFullBarGlowEnabled()) {
            pillBrandAnimator.drawActiveToolbarSurface(
                    canvas, rect, pillRadius, density, isDark, accent, snapshot, previewStage, dt, level01, reduceMotion);
        }
        float cy = rect.centerY(), h = rect.height(), pad = dp(8f);
        float innerLeft = rect.left + pad, innerW = Math.max(dp(40f), rect.width() - pad * 2f);

        handlePaint.setColor(RamblerWaveformPrimitives.applyAlpha(fgNormal, 0.34f));
        float handleW = dp(2.8f), handleH = h * 0.36f;
        tempRect.set(innerLeft + dp(2f), cy - handleH * 0.5f, innerLeft + dp(2f) + handleW, cy + handleH * 0.5f);
        canvas.drawRoundRect(tempRect, handleW * 0.5f, handleW * 0.5f, handlePaint);

        badgeTextPaint.setTextSize(dp(8.8f));
        drawBadgePill(canvas, innerLeft + innerW * 0.22f, cy,
                Math.min(dp(34f), innerW * 0.24f), Math.min(dp(21f), h * 0.52f), elevatedBg, rimColor, fgNormal);

        float micCx = innerLeft + innerW * 0.52f, micR = Math.min(dp(15.5f), h * 0.38f);
        accentWellPaint.setColor(activeStage ? accent : elevatedBg);
        canvas.drawCircle(micCx, cy, micR, accentWellPaint);
        float micSize = micR * 0.56f;
        RamblerWaveformPrimitives.drawRamblerMicSparkleIcon(canvas, micCx, cy, micSize,
                Math.max(dp(1.35f), micSize * 0.15f), activeStage ? onAccent : fgNormal,
                iconFillPaint, iconStrokePaint, tempRect, iconPath);

        RamblerWaveformPrimitives.drawBackspaceIcon(canvas, innerLeft + innerW * 0.76f, cy,
                dp(7.4f), dp(1.4f), 0.60f, 0.24f, fgNormal, iconStrokePaint, iconPath);
        RamblerWaveformPrimitives.drawEnterOrSearchIcon(canvas, innerLeft + innerW * 0.92f, cy,
                dp(6.8f), dp(1.45f), false, fgMuted, iconStrokePaint, iconPath);
    }

    private void drawBadgePill(Canvas canvas, float cx, float cy, float w, float h, int bg, int border, int fg) {
        tempRect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
        badgeBgPaint.setColor(bg);
        canvas.drawRoundRect(tempRect, h * 0.5f, h * 0.5f, badgeBgPaint);
        badgeBorderPaint.setColor(border);
        canvas.drawRoundRect(tempRect, h * 0.5f, h * 0.5f, badgeBorderPaint);
        badgeTextPaint.setColor(fg);
        badgeTextPaint.getFontMetrics(fmScratch);
        canvas.drawText(BADGE_BANGLA, cx, cy - (fmScratch.ascent + fmScratch.descent) * 0.5f, badgeTextPaint);
    }

    private float dp(float value) { return value * density; }
}
