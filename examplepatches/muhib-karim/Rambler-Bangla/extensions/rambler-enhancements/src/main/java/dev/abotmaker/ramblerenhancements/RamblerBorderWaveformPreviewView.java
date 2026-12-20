package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;

/** Live interactive preview card rendering Circular Rambler+ Orb and Horizontal Voice Pill side-by-side. */
public final class RamblerBorderWaveformPreviewView extends RamblerWaveformPrimitives.TickerView {
    private static final String TAG = "RamblerBorderPreview", BADGE_BANGLA = "\u09ac\u09be\u0982";

    private final RamblerBorderWaveformRenderer orbRenderer = new RamblerBorderWaveformRenderer(), pillRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator orbBrandAnimator = new RamblerAiBrandWaveformRenderer.OrbBrandAnimator(),
            pillBrandAnimator = new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();
    private final Paint cardBgPaint = RamblerWaveformPrimitives.newFillPaint(), cardBorderPaint = RamblerWaveformPrimitives.newStrokePaint(Math.max(1f, density)),
            shadowPaint = RamblerWaveformPrimitives.newFillPaint(), surfacePaint = RamblerWaveformPrimitives.newFillPaint(),
            rimPaint = RamblerWaveformPrimitives.newStrokePaint(dp(1.05f)), accentWellPaint = RamblerWaveformPrimitives.newFillPaint(),
            iconFillPaint = RamblerWaveformPrimitives.newFillPaint(), iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
            badgeBgPaint = RamblerWaveformPrimitives.newFillPaint(), badgeBorderPaint = RamblerWaveformPrimitives.newStrokePaint(dp(0.85f)),
            badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG), handlePaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint.FontMetrics fmScratch = new Paint.FontMetrics();
    private final RectF cardRect = new RectF(), orbRect = new RectF(), pillRect = new RectF(), tempRect = new RectF();
    private final Path iconPath = new Path();
    private RamblerWaveformSettings.SettingsSnapshot snapshot = RamblerWaveformSettings.defaultSnapshot();
    private int previewStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;

    public RamblerBorderWaveformPreviewView(Context context) {
        super(context, false, true);
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        setMinimumHeight(Math.round(dp(88f)));
        setContentDescription("Live Orb and Floating Toolbar border animation preview");
    }

    public void setPreviewState(RamblerWaveformSettings.SettingsSnapshot snapshot, int stage) {
        String prevL = this.snapshot != null ? this.snapshot.getListeningStyle() : null, prevP = this.snapshot != null ? this.snapshot.getProcessingStyle() : null;
        if (snapshot != null) this.snapshot = snapshot;
        int norm = (stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING || stage == RamblerBorderWaveformRenderer.STAGE_IDLE) ? stage : RamblerBorderWaveformRenderer.STAGE_LISTENING;
        if (norm == RamblerBorderWaveformRenderer.STAGE_IDLE || (this.snapshot != null && (!this.snapshot.getListeningStyle().equals(prevL) || !this.snapshot.getProcessingStyle().equals(prevP)))) {
            orbBrandAnimator.reset(); pillBrandAnimator.reset();
        }
        previewStage = norm; invalidate(); scheduleFrameIfVisible();
    }

    public void triggerCommitSweep() {
        long nowMs = SystemClock.uptimeMillis();
        orbRenderer.triggerCommitSweep(nowMs); pillRenderer.triggerCommitSweep(nowMs);
        lastNanos = 0L; invalidate(); scheduleFrameIfVisible();
    }

    int getPreviewStageForTesting() { return previewStage; }
    RamblerWaveformSettings.SettingsSnapshot getSnapshotForTesting() { return snapshot; }

    @Override
    protected void onMeasure(int wSpec, int hSpec) { setMeasuredDimension(resolveSize(Math.round(dp(320f)), wSpec), resolveSize(Math.round(dp(92f)), hSpec)); }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        try {
            int w = getWidth(), h = getHeight();
            if (w <= 16 || h <= 16) return;
            boolean isDark = cachedDarkMode, isAmoled = cachedAmoledMode, rm = cachedReduceMotion;
            int accent = cachedAccent, onAccent = RamblerWaveformPrimitives.isLightColor(accent) ? 0xFF111318 : Color.WHITE;
            cardRect.set(dp(1f), dp(1f), w - dp(1f), h - dp(1f));
            RamblerWaveformPrimitives.drawCard(canvas, cardRect, dp(18f), cardBgPaint, isAmoled ? 0xFF06070A : (isDark ? 0xFF12141A : 0xFFF0F2F7),
                    cardBorderPaint, isDark ? 0x24FFFFFF : 0x1A0F172A);

            float padX = dp(16f), gap = dp(18f), orbD = Math.max(dp(40f), Math.min(dp(RamblerFloatingVoiceToolbarView.ORB_DIAMETER_DP), h - dp(24f)));
            float avail = w - padX * 2f - orbD - gap;
            if (avail < dp(104f)) { gap = dp(12f); avail = Math.max(dp(84f), w - dp(10f) * 2f - orbD - gap); }
            float pillW = Math.min(dp(196f), avail), pillH = Math.min(dp(44f), Math.max(dp(34f), orbD * 0.76f)), startX = (w - (orbD + gap + pillW)) * 0.5f, cy = h * 0.5f;
            orbRect.set(startX, cy - orbD * 0.5f, startX + orbD, cy + orbD * 0.5f);
            pillRect.set(orbRect.right + gap, cy - pillH * 0.5f, orbRect.right + gap + pillW, cy + pillH * 0.5f);

            int widgetSurface = isAmoled ? 0xFF000000 : (isDark ? 0xFF1E2025 : 0xFFFFFFFF), widgetElevated = isAmoled ? 0xFF161922 : (isDark ? 0xFF2B2F39 : 0xFFE6EBF3);
            int widgetRim = isAmoled ? 0x3DFFFFFF : (isDark ? 0x29FFFFFF : 0x1C000000), fgNormal = isDark ? 0xFFF1F3F6 : 0xFF1A1D24;
            int fgMuted = isDark ? 0xB8F1F3F6 : 0xAD1A1D24, shadowColor = isDark ? 0x5A000000 : 0x22000000;
            boolean active = previewStage != RamblerBorderWaveformRenderer.STAGE_IDLE;

            float dt = stepDemoClock(!rm), level01 = previewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? (rm ? 0.62f : HexDotScopeSimulation.demoLevel(demoTime)) : 0f;
            long nowMs = SystemClock.uptimeMillis();
            float orbR = orbD * 0.5f, pillR = pillH * 0.5f;
            drawWidgetBackdrop(canvas, orbRect, orbR, shadowColor, widgetSurface, widgetRim);
            drawOrbInterior(canvas, orbRect, isDark, active, accent, widgetElevated, widgetRim, fgNormal, dt, level01, rm);
            drawWidgetBackdrop(canvas, pillRect, pillR, shadowColor, widgetSurface, widgetRim);
            drawPillInterior(canvas, pillRect, pillR, isDark, active, accent, onAccent, widgetElevated, widgetRim, fgNormal, fgMuted, dt, level01, rm);

            boolean keepOrb = orbRenderer.drawBorder(canvas, orbRect, orbR, density, isDark, accent, snapshot, previewStage, dt, level01, rm, nowMs);
            boolean keepPill = pillRenderer.drawBorder(canvas, pillRect, pillR, density, isDark, accent, snapshot, previewStage, dt, level01, rm, nowMs);
            if (keepOrb || keepPill) scheduleFrameIfVisible(); else animating = false;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to draw border waveform preview", err); }
    }

    private void drawWidgetBackdrop(Canvas c, RectF r, float rad, int shadow, int surf, int rim) {
        shadowPaint.setColor(shadow); tempRect.set(r.left - dp(0.8f), r.top + dp(2f), r.right + dp(0.8f), r.bottom + dp(2.8f));
        c.drawRoundRect(tempRect, rad + dp(0.8f), rad + dp(0.8f), shadowPaint);
        RamblerWaveformPrimitives.drawCard(c, r, rad, surfacePaint, surf, rimPaint, rim);
    }

    private void drawOrbInterior(Canvas c, RectF r, boolean isDark, boolean active, int accent, int badgeBg, int rim, int fg, float dt, float lvl, boolean rm) {
        float cx = r.centerX(), cy = r.centerY();
        if (!active || !orbBrandAnimator.drawActiveOrbCenterpiece(c, r, density, isDark, accent, snapshot, previewStage, dt, lvl, rm)) {
            if (active) { accentWellPaint.setColor(RamblerWaveformPrimitives.applyAlpha(accent, isDark ? 0.22f : 0.14f)); c.drawCircle(cx, cy, r.width() * 0.44f, accentWellPaint); }
            float sz = r.width() * 0.205f;
            RamblerWaveformPrimitives.drawRamblerMicSparkleIcon(c, cx, cy - dp(4.2f), sz, Math.max(dp(1.35f), sz * 0.15f), active ? (isDark ? Color.WHITE : accent) : fg, iconFillPaint, iconStrokePaint, tempRect, iconPath);
        }
        badgeTextPaint.setTextSize(dp(8.4f));
        drawBadgePill(c, cx, r.bottom - dp(9.2f), RamblerWaveformPrimitives.clamp(badgeTextPaint.measureText(BADGE_BANGLA) + dp(10f), dp(24f), r.width() * 0.72f),
                dp(13f), badgeBg, active ? RamblerWaveformPrimitives.applyAlpha(accent, 0.72f) : rim, fg);
    }

    private void drawPillInterior(Canvas c, RectF r, float pillR, boolean isDark, boolean active, int accent, int onAccent,
            int elev, int rim, int fg, int fgMuted, float dt, float lvl, boolean rm) {
        if (active && snapshot != null && snapshot.isFullBarGlowEnabled()) pillBrandAnimator.drawActiveToolbarSurface(c, r, pillR, density, isDark, accent, snapshot, previewStage, dt, lvl, rm);
        float cy = r.centerY(), h = r.height(), pad = dp(8f), inL = r.left + pad, inW = Math.max(dp(40f), r.width() - pad * 2f);
        handlePaint.setColor(RamblerWaveformPrimitives.applyAlpha(fg, 0.34f));
        float hw = dp(2.8f), hh = h * 0.36f; tempRect.set(inL + dp(2f), cy - hh * 0.5f, inL + dp(2f) + hw, cy + hh * 0.5f); c.drawRoundRect(tempRect, hw * 0.5f, hw * 0.5f, handlePaint);
        badgeTextPaint.setTextSize(dp(8.8f));
        drawBadgePill(c, inL + inW * 0.22f, cy, Math.min(dp(34f), inW * 0.24f), Math.min(dp(21f), h * 0.52f), elev, rim, fg);
        float micCx = inL + inW * 0.52f, micR = Math.min(dp(15.5f), h * 0.38f), micSz = micR * 0.56f;
        accentWellPaint.setColor(active ? accent : elev); c.drawCircle(micCx, cy, micR, accentWellPaint);
        RamblerWaveformPrimitives.drawRamblerMicSparkleIcon(c, micCx, cy, micSz, Math.max(dp(1.35f), micSz * 0.15f), active ? onAccent : fg, iconFillPaint, iconStrokePaint, tempRect, iconPath);
        RamblerWaveformPrimitives.drawBackspaceIcon(c, inL + inW * 0.76f, cy, dp(7.4f), dp(1.4f), 0.60f, 0.24f, fg, iconStrokePaint, iconPath);
        RamblerWaveformPrimitives.drawEnterOrSearchIcon(c, inL + inW * 0.92f, cy, dp(6.8f), dp(1.45f), false, fgMuted, iconStrokePaint, iconPath);
    }

    private void drawBadgePill(Canvas c, float cx, float cy, float w, float h, int bg, int border, int fg) {
        tempRect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
        RamblerWaveformPrimitives.drawCard(c, tempRect, h * 0.5f, badgeBgPaint, bg, badgeBorderPaint, border);
        badgeTextPaint.setColor(fg); badgeTextPaint.getFontMetrics(fmScratch);
        c.drawText(BADGE_BANGLA, cx, cy - (fmScratch.ascent + fmScratch.descent) * 0.5f, badgeTextPaint);
    }
}
