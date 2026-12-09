package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;

/**
 * Live interactive preview card rendering BOTH a Circular Rambler+ Orb (58dp circle with
 * Rambler+ mic + AI sparkle + {@code "বাং"} badge) AND a Horizontal Floating Voice Pill
 * side-by-side, animated simultaneously by dedicated {@link RamblerBorderWaveformRenderer}
 * instances with zero per-frame allocations in {@link #onDraw(Canvas)}.
 */
public final class RamblerBorderWaveformPreviewView extends View {
    private static final String TAG = "RamblerBorderPreview";
    private static final String BADGE_BANGLA = "\u09ac\u09be\u0982";
    private static final int DEFAULT_ACCENT = 0xFF4285F4;

    private final float density;
    private final RamblerBorderWaveformRenderer orbRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerBorderWaveformRenderer pillRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator orbBrandAnimator =
            new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator pillBrandAnimator =
            new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();

    // Pre-allocated paints & geometry (zero allocations in onDraw)
    private final Paint cardBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cardBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentWellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF cardRect = new RectF();
    private final RectF orbRect = new RectF();
    private final RectF pillRect = new RectF();
    private final RectF tempRect = new RectF();
    private final Path iconPath = new Path();

    private RamblerWaveformSettings.SettingsSnapshot snapshot =
            RamblerWaveformSettings.defaultSnapshot();
    private int previewStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
    private long lastNanos = 0L;
    private float demoTime = 0f;
    private boolean attached = false;
    private boolean cachedDarkMode = true;
    private boolean cachedAmoledMode = false;
    private boolean cachedReduceMotion = false;
    private int cachedAccent = DEFAULT_ACCENT;

    private final Runnable frameTicker = new Runnable() {
        @Override
        public void run() {
            if (!attached || !isAttachedToWindow()) {
                return;
            }
            invalidate();
        }
    };

    public RamblerBorderWaveformPreviewView(Context context) {
        super(context);
        float d = (context != null && context.getResources() != null)
                ? context.getResources().getDisplayMetrics().density
                : 2.0f;
        this.density = d > 0f ? d : 2.0f;

        cardBgPaint.setStyle(Paint.Style.FILL);
        cardBorderPaint.setStyle(Paint.Style.STROKE);
        cardBorderPaint.setStrokeWidth(Math.max(1f, density));

        shadowPaint.setStyle(Paint.Style.FILL);
        surfacePaint.setStyle(Paint.Style.FILL);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(dp(1.05f));

        accentWellPaint.setStyle(Paint.Style.FILL);

        iconFillPaint.setStyle(Paint.Style.FILL);
        iconStrokePaint.setStyle(Paint.Style.STROKE);
        iconStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        iconStrokePaint.setStrokeJoin(Paint.Join.ROUND);

        badgeBgPaint.setStyle(Paint.Style.FILL);
        badgeBorderPaint.setStyle(Paint.Style.STROKE);
        badgeBorderPaint.setStrokeWidth(dp(0.85f));

        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        handlePaint.setStyle(Paint.Style.FILL);

        setMinimumHeight(Math.round(dp(88f)));
        setContentDescription("Live Orb and Floating Toolbar border animation preview");
        refreshThemeCache();
    }

    private void refreshThemeCache() {
        Context ctx = getContext();
        cachedDarkMode = isDarkMode(ctx);
        cachedAmoledMode = cachedDarkMode
                && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
        cachedReduceMotion = readReduceMotion(ctx);
        cachedAccent = resolveThemeAccent(ctx);
    }

    /** Updates the waveform settings snapshot and active preview stage (Listening or Processing). */
    public void setPreviewState(RamblerWaveformSettings.SettingsSnapshot snapshot, int stage) {
        String prevListen = this.snapshot != null ? this.snapshot.getListeningStyle() : null;
        String prevProc = this.snapshot != null ? this.snapshot.getProcessingStyle() : null;
        if (snapshot != null) {
            this.snapshot = snapshot;
        }
        int normalizedStage = (stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING
                || stage == RamblerBorderWaveformRenderer.STAGE_IDLE)
                ? stage
                : RamblerBorderWaveformRenderer.STAGE_LISTENING;
        if (normalizedStage == RamblerBorderWaveformRenderer.STAGE_IDLE
                || (this.snapshot != null
                        && (!this.snapshot.getListeningStyle().equals(prevListen)
                                || !this.snapshot.getProcessingStyle().equals(prevProc)))) {
            orbBrandAnimator.reset();
            pillBrandAnimator.reset();
        }
        this.previewStage = normalizedStage;
        invalidate();
        if (attached && isAttachedToWindow()) {
            removeCallbacks(frameTicker);
            postOnAnimation(frameTicker);
        }
    }

    /** Fires the celebratory 280ms Commit Sweep animation across both the Orb and Horizontal Pill. */
    public void triggerCommitSweep() {
        long nowMs = SystemClock.uptimeMillis();
        orbRenderer.triggerCommitSweep(nowMs);
        pillRenderer.triggerCommitSweep(nowMs);
        lastNanos = 0L;
        invalidate();
        if (attached && isAttachedToWindow()) {
            removeCallbacks(frameTicker);
            postOnAnimation(frameTicker);
        }
    }

    int getPreviewStageForTesting() {
        return previewStage;
    }

    RamblerWaveformSettings.SettingsSnapshot getSnapshotForTesting() {
        return snapshot;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int prefW = Math.round(dp(320f));
        int prefH = Math.round(dp(92f));
        setMeasuredDimension(
                resolveSize(prefW, widthMeasureSpec),
                resolveSize(prefH, heightMeasureSpec));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        refreshThemeCache();
        lastNanos = SystemClock.elapsedRealtimeNanos();
        postOnAnimation(frameTicker);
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
        removeCallbacks(frameTicker);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        try {
            int w = getWidth();
            int h = getHeight();
            if (w <= 16 || h <= 16) {
                return;
            }

            boolean isDark = cachedDarkMode;
            boolean isAmoled = cachedAmoledMode;
            boolean reduceMotion = cachedReduceMotion;
            int accent = cachedAccent;
            int onAccent = isLightColor(accent) ? 0xFF111318 : Color.WHITE;

            // 1. Sleek preview card container
            float cardCorner = dp(18f);
            float cardInset = dp(1f);
            cardRect.set(cardInset, cardInset, w - cardInset, h - cardInset);
            cardBgPaint.setColor(isAmoled ? 0xFF06070A : (isDark ? 0xFF12141A : 0xFFF0F2F7));
            canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBgPaint);

            cardBorderPaint.setColor(isDark ? 0x24FFFFFF : 0x1A0F172A);
            canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBorderPaint);

            // 2. Responsive side-by-side layout: 58dp Circular Orb + Horizontal Pill
            float padX = dp(16f);
            float gap = dp(18f);
            float maxOrbD = Math.min(dp(RamblerFloatingVoiceToolbarView.ORB_DIAMETER_DP), h - dp(24f));
            float orbD = Math.max(dp(40f), maxOrbD);
            float availForPill = w - padX * 2f - orbD - gap;
            if (availForPill < dp(104f)) {
                gap = dp(12f);
                padX = dp(10f);
                availForPill = Math.max(dp(84f), w - padX * 2f - orbD - gap);
            }
            float pillW = Math.min(dp(196f), availForPill);
            float pillH = Math.min(dp(44f), Math.max(dp(34f), orbD * 0.76f));

            float contentW = orbD + gap + pillW;
            float startX = (w - contentW) * 0.5f;
            float cy = h * 0.5f;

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

            // 3. Advance synthetic smooth voice-RMS envelope first so Orb interior & borders share one clock
            long nowNanos = SystemClock.elapsedRealtimeNanos();
            float dt;
            if (lastNanos == 0L) {
                dt = 1f / 60f;
            } else {
                dt = (nowNanos - lastNanos) * 1e-9f;
                if (dt <= 0f || dt > 0.05f) {
                    dt = 1f / 60f;
                }
            }
            lastNanos = nowNanos;
            if (!reduceMotion) {
                demoTime += dt;
                if (demoTime > 3600f) {
                    demoTime -= 3600f;
                }
            }

            float level01 = previewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING
                    ? (reduceMotion ? 0.62f : HexDotScopeSimulation.demoLevel(demoTime))
                    : 0f;
            long nowUptimeMs = SystemClock.uptimeMillis();

            // 4. Draw Circular Rambler+ Orb base & interior (with live AI Brand hero centerpiece when active!)
            float orbRadius = orbD * 0.5f;
            drawWidgetBackdrop(canvas, orbRect, orbRadius, shadowColor, widgetSurface, widgetRim);
            drawOrbInterior(
                    canvas, orbRect, isDark, activeStage, accent, widgetElevated, widgetRim, fgNormal,
                    dt, level01, reduceMotion);

            // 5. Draw Horizontal Floating Pill base & interior (with live whole-bar glow!)
            float pillRadius = pillH * 0.5f;
            drawWidgetBackdrop(canvas, pillRect, pillRadius, shadowColor, widgetSurface, widgetRim);
            drawPillInterior(
                    canvas, pillRect, pillRadius, isDark, activeStage, accent, onAccent,
                    widgetElevated, widgetRim, fgNormal, fgMuted, dt, level01, reduceMotion);

            boolean keepOrb = orbRenderer.drawBorder(
                    canvas,
                    orbRect,
                    orbRadius,
                    density,
                    isDark,
                    accent,
                    snapshot,
                    previewStage,
                    dt,
                    level01,
                    reduceMotion,
                    nowUptimeMs);

            boolean keepPill = pillRenderer.drawBorder(
                    canvas,
                    pillRect,
                    pillRadius,
                    density,
                    isDark,
                    accent,
                    snapshot,
                    previewStage,
                    dt,
                    level01,
                    reduceMotion,
                    nowUptimeMs);

            if ((keepOrb || keepPill) && attached && isAttachedToWindow()) {
                removeCallbacks(frameTicker);
                postOnAnimation(frameTicker);
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to draw border waveform preview", err);
        }
    }

    private void drawWidgetBackdrop(
            Canvas canvas,
            RectF rect,
            float radius,
            int shadowColor,
            int surfaceColor,
            int rimColor) {
        shadowPaint.setColor(shadowColor);
        tempRect.set(
                rect.left - dp(0.8f),
                rect.top + dp(2f),
                rect.right + dp(0.8f),
                rect.bottom + dp(2.8f));
        canvas.drawRoundRect(tempRect, radius + dp(0.8f), radius + dp(0.8f), shadowPaint);

        surfacePaint.setColor(surfaceColor);
        canvas.drawRoundRect(rect, radius, radius, surfacePaint);

        rimPaint.setColor(rimColor);
        canvas.drawRoundRect(rect, radius, radius, rimPaint);
    }

    private void drawOrbInterior(
            Canvas canvas,
            RectF rect,
            boolean isDark,
            boolean activeStage,
            int accent,
            int badgeBg,
            int rimColor,
            int fgNormal,
            float dt,
            float level01,
            boolean reduceMotion) {
        float cx = rect.centerX();
        float cy = rect.centerY();

        boolean drewBrandHero = activeStage && orbBrandAnimator.drawActiveOrbCenterpiece(
                canvas, rect, density, isDark, accent, snapshot, previewStage, dt, level01, reduceMotion);

        if (!drewBrandHero) {
            if (activeStage) {
                accentWellPaint.setColor(applyAlpha(accent, isDark ? 0.22f : 0.14f));
                canvas.drawCircle(cx, cy, rect.width() * 0.44f, accentWellPaint);
            }

            int iconColor = activeStage ? (isDark ? Color.WHITE : accent) : fgNormal;
            drawRamblerMicSparkleIcon(canvas, cx, cy - dp(4.2f), rect.width() * 0.205f, iconColor);
        }

        // Micro-badge pill ("বাং") at bottom rim
        badgeTextPaint.setTextSize(dp(8.4f));
        float textW = badgeTextPaint.measureText(BADGE_BANGLA);
        float bW = clamp(textW + dp(10f), dp(24f), rect.width() * 0.72f);
        float bH = dp(13f);
        float bCy = rect.bottom - dp(9.2f);
        tempRect.set(cx - bW * 0.5f, bCy - bH * 0.5f, cx + bW * 0.5f, bCy + bH * 0.5f);

        badgeBgPaint.setColor(badgeBg);
        canvas.drawRoundRect(tempRect, bH * 0.5f, bH * 0.5f, badgeBgPaint);

        badgeBorderPaint.setColor(activeStage ? applyAlpha(accent, 0.72f) : rimColor);
        canvas.drawRoundRect(tempRect, bH * 0.5f, bH * 0.5f, badgeBorderPaint);

        badgeTextPaint.setColor(fgNormal);
        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        float baseline = bCy - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(BADGE_BANGLA, cx, baseline, badgeTextPaint);
    }

    private void drawPillInterior(
            Canvas canvas,
            RectF rect,
            float pillRadius,
            boolean isDark,
            boolean activeStage,
            int accent,
            int onAccent,
            int elevatedBg,
            int rimColor,
            int fgNormal,
            int fgMuted,
            float dt,
            float level01,
            boolean reduceMotion) {
        if (activeStage && snapshot != null && snapshot.isFullBarGlowEnabled()) {
            pillBrandAnimator.drawActiveToolbarSurface(
                    canvas, rect, pillRadius, density, isDark, accent,
                    snapshot, previewStage, dt, level01, reduceMotion);
        }
        float cy = rect.centerY();
        float w = rect.width();
        float h = rect.height();
        float pad = dp(8f);
        float innerLeft = rect.left + pad;
        float innerW = Math.max(dp(40f), w - pad * 2f);

        // 1. Mini drag handle pill on left
        handlePaint.setColor(applyAlpha(fgNormal, 0.34f));
        float handleX = innerLeft + dp(2f);
        float handleW = dp(2.8f);
        float handleH = h * 0.36f;
        tempRect.set(handleX, cy - handleH * 0.5f, handleX + handleW, cy + handleH * 0.5f);
        canvas.drawRoundRect(tempRect, handleW * 0.5f, handleW * 0.5f, handlePaint);

        // 2. Language badge pill ("বাং")
        float langCx = innerLeft + innerW * 0.22f;
        float chipW = Math.min(dp(34f), innerW * 0.24f);
        float chipH = Math.min(dp(21f), h * 0.52f);
        tempRect.set(langCx - chipW * 0.5f, cy - chipH * 0.5f, langCx + chipW * 0.5f, cy + chipH * 0.5f);
        badgeBgPaint.setColor(elevatedBg);
        canvas.drawRoundRect(tempRect, chipH * 0.5f, chipH * 0.5f, badgeBgPaint);
        badgeBorderPaint.setColor(rimColor);
        canvas.drawRoundRect(tempRect, chipH * 0.5f, chipH * 0.5f, badgeBorderPaint);

        badgeTextPaint.setTextSize(dp(8.8f));
        badgeTextPaint.setColor(fgNormal);
        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        canvas.drawText(BADGE_BANGLA, langCx, cy - (fm.ascent + fm.descent) * 0.5f, badgeTextPaint);

        // 3. Hero Rambler+ Mic well in center
        float micCx = innerLeft + innerW * 0.52f;
        float micR = Math.min(dp(15.5f), h * 0.38f);
        accentWellPaint.setColor(activeStage ? accent : elevatedBg);
        canvas.drawCircle(micCx, cy, micR, accentWellPaint);
        drawRamblerMicSparkleIcon(canvas, micCx, cy, micR * 0.56f, activeStage ? onAccent : fgNormal);

        // 4. Backspace icon on right
        float bsCx = innerLeft + innerW * 0.76f;
        drawMiniBackspaceIcon(canvas, bsCx, cy, dp(7.4f), fgNormal);

        // 5. Enter icon on far right
        float enterCx = innerLeft + innerW * 0.92f;
        drawMiniEnterIcon(canvas, enterCx, cy, dp(6.8f), fgMuted);
    }

    private void drawRamblerMicSparkleIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconFillPaint.setColor(color);
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(Math.max(dp(1.35f), size * 0.15f));

        float mx = cx - size * 0.14f;
        float capW = size * 0.44f;
        float capH = size * 0.86f;
        float capTop = cy - size * 0.68f;
        tempRect.set(mx - capW * 0.5f, capTop, mx + capW * 0.5f, capTop + capH);
        canvas.drawRoundRect(tempRect, capW * 0.5f, capW * 0.5f, iconFillPaint);

        float cradleR = size * 0.46f;
        float cradleCy = capTop + capH - capW * 0.45f;
        tempRect.set(mx - cradleR, cradleCy - cradleR, mx + cradleR, cradleCy + cradleR);
        canvas.drawArc(tempRect, 12f, 156f, false, iconStrokePaint);

        float stemTop = cradleCy + cradleR;
        float stemBot = stemTop + size * 0.30f;
        canvas.drawLine(mx, stemTop, mx, stemBot, iconStrokePaint);
        canvas.drawLine(mx - size * 0.28f, stemBot, mx + size * 0.28f, stemBot, iconStrokePaint);

        float sx = cx + size * 0.56f;
        float sy = cy - size * 0.46f;
        float outerR = size * 0.34f;
        float innerR = outerR * 0.32f;
        iconPath.reset();
        iconPath.moveTo(sx, sy - outerR);
        iconPath.lineTo(sx + innerR, sy - innerR);
        iconPath.lineTo(sx + outerR, sy);
        iconPath.lineTo(sx + innerR, sy + innerR);
        iconPath.lineTo(sx, sy + outerR);
        iconPath.lineTo(sx - innerR, sy + innerR);
        iconPath.lineTo(sx - outerR, sy);
        iconPath.lineTo(sx - innerR, sy - innerR);
        iconPath.close();
        canvas.drawPath(iconPath, iconFillPaint);
    }

    private void drawMiniBackspaceIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.4f));

        float left = cx - size * 0.92f;
        float midLeft = cx - size * 0.38f;
        float right = cx + size * 0.88f;
        float top = cy - size * 0.60f;
        float bot = cy + size * 0.60f;

        iconPath.reset();
        iconPath.moveTo(midLeft, top);
        iconPath.lineTo(right, top);
        iconPath.lineTo(right, bot);
        iconPath.lineTo(midLeft, bot);
        iconPath.lineTo(left, cy);
        iconPath.close();
        canvas.drawPath(iconPath, iconStrokePaint);

        float xCx = cx + size * 0.22f;
        float xr = size * 0.24f;
        canvas.drawLine(xCx - xr, cy - xr, xCx + xr, cy + xr, iconStrokePaint);
        canvas.drawLine(xCx + xr, cy - xr, xCx - xr, cy + xr, iconStrokePaint);
    }

    private void drawMiniEnterIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.45f));

        float right = cx + size * 0.65f;
        float left = cx - size * 0.65f;
        float top = cy - size * 0.46f;
        float midY = cy + size * 0.16f;
        float head = size * 0.34f;

        iconPath.reset();
        iconPath.moveTo(right, top);
        iconPath.lineTo(right, midY);
        iconPath.lineTo(left, midY);
        canvas.drawPath(iconPath, iconStrokePaint);

        iconPath.reset();
        iconPath.moveTo(left + head, midY - head);
        iconPath.lineTo(left, midY);
        iconPath.lineTo(left + head, midY + head);
        canvas.drawPath(iconPath, iconStrokePaint);
    }

    private float dp(float value) {
        return value * density;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int applyAlpha(int color, float factor) {
        int a = Math.round(Color.alpha(color) * clamp(factor, 0f, 1f));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static boolean isLightColor(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return (0.299f * r + 0.587f * g + 0.114f * b) > 175f;
    }

    private static boolean isDarkMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int resolveThemeAccent(Context context) {
        if (context == null) {
            return DEFAULT_ACCENT;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return context.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignored) {
                // Fall back to theme attribute.
            }
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return out.data;
            }
        } catch (Throwable ignored) {
            // Fall back to default accent.
        }
        return DEFAULT_ACCENT;
    }

    private static boolean readReduceMotion(Context context) {
        if (context == null) {
            return false;
        }
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Fail closed.
        }
    }
}
