package dev.abotmaker.ramblerenhancements;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern frosted-glass {@link ViewGroupOverlay} rendered on top of Gboard's
 * {@code SoftKeyboardView} during an active Spacebar hold-to-talk gesture.
 *
 * <p>Applies real GPU {@link RenderEffect} blur (API 31+) directly to the keyboard's child views
 * while keeping this overlay razor-sharp, adds a deep frosted scrim with ambient glow, an elastic
 * sliding thumb puck, drifting chevron cues, and glassmorphic Cancel/Lock pills. Guarantees full
 * blur &amp; overlay cleanup on release, cancel, or view detach.</p>
 */
final class RamblerSpacebarGestureOverlay extends Drawable {
    static final int ARMED_NONE = 0;
    static final int ARMED_CANCEL = 1;
    static final int ARMED_LOCK = 2;
    static final int ARMED_PAUSE = 3;

    private static final int ICON_CANCEL = 0;
    private static final int ICON_LOCK = 1;
    private static final int ICON_PAUSE = 2;

    private static final int CANCEL_START_COLOR = 0xFFFF5449;
    private static final int CANCEL_END_COLOR = 0xFFFF7A59;
    private static final int PAUSE_START_DARK = 0xFFFFB74D;
    private static final int PAUSE_END_DARK = 0xFFFF9800;
    private static final int PAUSE_START_LIGHT = 0xFFE68A00;
    private static final int PAUSE_END_LIGHT = 0xFFC66900;
    private static final int FALLBACK_DARK_SCRIM = 0xFF0E1014;
    private static final int FALLBACK_LIGHT_SCRIM = 0xFFE8ECF2;
    private static final int FALLBACK_DARK_FG = 0xFFF2F4F8;
    private static final int FALLBACK_LIGHT_FG = 0xFF181B22;
    private static final int FALLBACK_LOCK_ACCENT_DARK = 0xFF9AC0FF;
    private static final int FALLBACK_LOCK_ACCENT_LIGHT = 0xFF1A73E8;

    private static final float SCRIM_MAX_ALPHA = 0.72f;
    private static final float MAX_BLUR_DP = 15f;
    private static final long SHOW_ANIM_MS = 170L;
    private static final long HIDE_ANIM_MS = 190L;
    private static final long PULSE_PERIOD_MS = 1400L;

    private final WeakReference<ViewGroup> hostRef;
    private final List<WeakReference<View>> blurredChildren = new ArrayList<WeakReference<View>>();
    private final View.OnAttachStateChangeListener detachGuard;
    private final float density;
    private final int scrimBaseColor;
    private final int pillSurfaceTop;
    private final int pillSurfaceBottom;
    private final int fgColor;
    private final int lockAccentStart;
    private final int lockAccentEnd;
    private final int cancelAccentStart = CANCEL_START_COLOR;
    private final int cancelAccentEnd = CANCEL_END_COLOR;
    private final int pauseAccentStart;
    private final int pauseAccentEnd;
    private final boolean pauseEnabled;
    private final boolean isDarkTheme;

    private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ribbonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint puckPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint puckRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pillRect = new RectF();
    private final RectF shackleRect = new RectF();
    private final RectF bodyRect = new RectF();
    private final Path chevronPath = new Path();

    private final String cancelLabel;
    private final String lockLabel;
    private final String pauseLabel;

    private float anchorX;
    private float anchorY;
    private float dragDx;
    private float dragDy;
    private float cancelProgress;
    private float lockProgress;
    private float pauseProgress;
    private int armedState = ARMED_NONE;
    private float visibilityAlpha;
    private float dismissScale = 1f;
    private float pulsePhase;
    private float lastBlurPx = -1f;
    private boolean attached;
    private boolean dismissing;
    private boolean detachGuardInstalled;
    private ValueAnimator animator;
    private ValueAnimator pulseAnimator;

    private RamblerSpacebarGestureOverlay(ViewGroup host, float startX, float startY) {
        this.hostRef = new WeakReference<ViewGroup>(host);
        Context ctx = host.getContext();
        this.density = ctx.getResources() != null
                ? Math.max(1f, ctx.getResources().getDisplayMetrics().density)
                : 3f;
        this.anchorX = startX;
        this.anchorY = startY;

        int resolvedFg = RamblerWidgetThemeHelper.resolveControlColor(host);
        this.isDarkTheme = calcLuminance(resolvedFg) > 0.45;
        this.fgColor = resolvedFg != 0
                ? resolvedFg
                : (isDarkTheme ? FALLBACK_DARK_FG : FALLBACK_LIGHT_FG);
        this.scrimBaseColor = isDarkTheme ? FALLBACK_DARK_SCRIM : FALLBACK_LIGHT_SCRIM;
        this.pillSurfaceTop = isDarkTheme ? 0xD9363A45 : 0xEBFFFFFF;
        this.pillSurfaceBottom = isDarkTheme ? 0xCC1E2128 : 0xDCF0F3F8;
        int accent = resolveListeningAccent(ctx, isDarkTheme);
        this.lockAccentStart = accent;
        this.lockAccentEnd = shiftBrightness(accent, isDarkTheme ? 0.14f : -0.10f);
        this.pauseAccentStart = isDarkTheme ? PAUSE_START_DARK : PAUSE_START_LIGHT;
        this.pauseAccentEnd = isDarkTheme ? PAUSE_END_DARK : PAUSE_END_LIGHT;
        this.pauseEnabled = RamblerDynamicConfig.FEATURE_PAUSE_RESUME
                && RamblerEnhancementsSettings.readPauseResumeEnabled(ctx);

        this.cancelLabel = RamblerText.get(ctx, R.string.rambler_spacebar_gesture_cancel);
        this.lockLabel = RamblerText.get(ctx, R.string.rambler_spacebar_gesture_lock);
        this.pauseLabel = RamblerText.get(ctx, R.string.rambler_spacebar_gesture_pause);

        this.detachGuard = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                // No-op.
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                removeImmediately();
            }
        };

        scrimPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.FILL);
        pillFillPaint.setStyle(Paint.Style.FILL);
        pillHighlightPaint.setStyle(Paint.Style.STROKE);
        pillHighlightPaint.setStrokeWidth(1.0f * density);
        pillStrokePaint.setStyle(Paint.Style.STROKE);
        pillStrokePaint.setStrokeWidth(1.1f * density);

        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setStrokeJoin(Paint.Join.ROUND);
        iconPaint.setStrokeWidth(2.1f * density);

        ribbonPaint.setStyle(Paint.Style.STROKE);
        ribbonPaint.setStrokeCap(Paint.Cap.ROUND);

        puckPaint.setStyle(Paint.Style.FILL);
        puckRingPaint.setStyle(Paint.Style.STROKE);
        puckRingPaint.setStrokeWidth(1.8f * density);

        labelPaint.setTextSize(13.5f * density);
        labelPaint.setFakeBoldText(true);
        labelPaint.setTextAlign(Paint.Align.LEFT);
    }

    static RamblerSpacebarGestureOverlay attach(ViewGroup host, float startX, float startY) {
        if (host == null || host.getWidth() <= 0 || host.getHeight() <= 0) {
            return null;
        }
        try {
            RamblerSpacebarGestureOverlay overlay =
                    new RamblerSpacebarGestureOverlay(host, startX, startY);
            overlay.setBounds(0, 0, host.getWidth(), host.getHeight());
            ViewGroupOverlay viewOverlay = host.getOverlay();
            if (viewOverlay == null) {
                return null;
            }
            overlay.captureBlurredChildren(host);
            host.addOnAttachStateChangeListener(overlay.detachGuard);
            overlay.detachGuardInstalled = true;
            viewOverlay.add(overlay);
            overlay.attached = true;
            overlay.animateTo(1f, SHOW_ANIM_MS, false, false);
            overlay.startPulseLoop();
            return overlay;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void captureBlurredChildren(ViewGroup host) {
        blurredChildren.clear();
        int count = host.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = host.getChildAt(i);
            if (child != null) {
                blurredChildren.add(new WeakReference<View>(child));
            }
        }
    }

    private void applyBlurRadius(float alphaFactor) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        float targetPx = Math.max(0f, MAX_BLUR_DP * density * clamp01(alphaFactor));
        if (lastBlurPx >= 0f && Math.abs(targetPx - lastBlurPx) < 2.0f && targetPx > 0f) {
            return;
        }
        lastBlurPx = targetPx;
        RenderEffect effect = targetPx < 0.8f
                ? null
                : RenderEffect.createBlurEffect(targetPx, targetPx, Shader.TileMode.CLAMP);
        for (int i = 0; i < blurredChildren.size(); i++) {
            View child = blurredChildren.get(i).get();
            if (child != null) {
                try {
                    child.setRenderEffect(effect);
                } catch (Throwable ignored) {
                    // Never crash if hardware rendering rejects RenderEffect on a child view.
                }
            }
        }
    }

    private void clearBlur() {
        lastBlurPx = 0f;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            blurredChildren.clear();
            return;
        }
        for (int i = 0; i < blurredChildren.size(); i++) {
            View child = blurredChildren.get(i).get();
            if (child != null) {
                try {
                    child.setRenderEffect(null);
                } catch (Throwable ignored) {
                    // Safe no-op on detached/recycled views.
                }
            }
        }
        blurredChildren.clear();
    }

    boolean matchesHost(ViewGroup host) {
        return attached && !dismissing && host != null && hostRef.get() == host;
    }

    void update(float cancelProgress, float lockProgress, int armedState) {
        update(cancelProgress, lockProgress, 0f, armedState, 0f, 0f);
    }

    void update(float cancelProgress, float lockProgress, int armedState, float dx, float dy) {
        update(cancelProgress, lockProgress, 0f, armedState, dx, dy);
    }

    void update(
            float cancelProgress,
            float lockProgress,
            float pauseProgress,
            int armedState,
            float dx,
            float dy) {
        if (!attached || dismissing) {
            return;
        }
        this.cancelProgress = clamp01(cancelProgress);
        this.lockProgress = clamp01(lockProgress);
        this.pauseProgress = pauseEnabled ? clamp01(pauseProgress) : 0f;
        this.armedState = armedState;
        this.dragDx = dx;
        this.dragDy = dy;
        ViewGroup host = hostRef.get();
        if (host != null && host.getWidth() > 0 && host.getHeight() > 0) {
            setBounds(0, 0, host.getWidth(), host.getHeight());
        }
        invalidateSelf();
    }

    void dismiss(boolean confirmed) {
        if (!attached || dismissing) {
            return;
        }
        dismissing = true;
        cancelPulseLoop();
        if (confirmed) {
            dismissScale = 1.2f;
        }
        animateTo(0f, HIDE_ANIM_MS, true, confirmed);
    }

    void removeImmediately() {
        cancelAnimator();
        cancelPulseLoop();
        attached = false;
        dismissing = true;
        clearBlur();
        detachFromHost();
    }

    private void startPulseLoop() {
        cancelPulseLoop();
        try {
            ValueAnimator loop = ValueAnimator.ofFloat(0f, 1f);
            loop.setDuration(PULSE_PERIOD_MS);
            loop.setRepeatCount(ValueAnimator.INFINITE);
            loop.setRepeatMode(ValueAnimator.RESTART);
            loop.addUpdateListener(a -> {
                pulsePhase = a.getAnimatedFraction();
                invalidateSelf();
            });
            pulseAnimator = loop;
            loop.start();
        } catch (Throwable ignored) {
            // Safe no-op in headless test environments.
        }
    }

    private void cancelPulseLoop() {
        ValueAnimator current = pulseAnimator;
        if (current != null) {
            pulseAnimator = null;
            current.cancel();
        }
    }

    private void animateTo(float targetAlpha, long durationMs, boolean detachOnEnd, boolean pop) {
        cancelAnimator();
        float startAlpha = visibilityAlpha;
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(durationMs);
        anim.setInterpolator(pop ? new OvershootInterpolator(1.25f) : new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            float f = a.getAnimatedFraction();
            visibilityAlpha = startAlpha + (targetAlpha - startAlpha) * f;
            applyBlurRadius(visibilityAlpha);
            if (detachOnEnd) {
                dismissScale = pop ? (1f + 0.18f * (1f - Math.abs(f - 0.35f))) : (1f - 0.08f * f);
            }
            invalidateSelf();
        });
        anim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (detachOnEnd) {
                    attached = false;
                    clearBlur();
                    detachFromHost();
                }
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                if (detachOnEnd && !attached) {
                    clearBlur();
                    detachFromHost();
                }
            }
        });
        animator = anim;
        anim.start();
    }

    private void cancelAnimator() {
        ValueAnimator current = animator;
        if (current != null) {
            animator = null;
            current.cancel();
        }
    }

    private void detachFromHost() {
        ViewGroup host = hostRef.get();
        if (host != null) {
            if (detachGuardInstalled) {
                detachGuardInstalled = false;
                try {
                    host.removeOnAttachStateChangeListener(detachGuard);
                } catch (Throwable ignored) {
                    // Safe no-op.
                }
            }
            try {
                host.getOverlay().remove(this);
            } catch (Throwable ignored) {
                // Safe no-op if host already detached.
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        if (!attached || visibilityAlpha <= 0.005f) {
            return;
        }
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();
        if (w <= 0f || h <= 0f) {
            return;
        }

        // 1. Deep frosted scrim over GPU-blurred keys (keeps Rambler's waveform razor-sharp above).
        int scrimAlpha = Math.round(255f * SCRIM_MAX_ALPHA * visibilityAlpha);
        scrimPaint.setColor(applyAlpha(scrimBaseColor, scrimAlpha));
        canvas.drawRect(b, scrimPaint);

        // Visually center the gesture layout so pills never collide with ?123 or drift off-center.
        float originX = w * 0.5f;
        float originY = clamp(anchorY, h * 0.62f, h - 38f * density);

        float cancelPillW = measurePillWidth(cancelLabel);
        float lockPillW = measurePillWidth(lockLabel);
        float pausePillW = measurePillWidth(pauseLabel);
        float pillH = 44f * density;

        float cancelTargetX = clamp(w * 0.19f, 16f * density + cancelPillW * 0.5f, originX - 88f * density);
        float cancelTargetY = originY;

        float pauseTargetX = clamp(w * 0.81f, originX + 88f * density, w - 16f * density - pausePillW * 0.5f);
        float pauseTargetY = originY;

        float lockTargetX = originX;
        float lockTargetY = clamp(h * 0.25f, 34f * density, originY - 88f * density);

        float maxProgress = Math.max(cancelProgress, Math.max(lockProgress, pauseProgress));

        // 2. Ambient radial glow behind the active target or origin thumb.
        int glowColor;
        float glowX;
        float glowY;
        if (armedState == ARMED_CANCEL) {
            glowColor = cancelAccentStart;
            glowX = cancelTargetX;
            glowY = cancelTargetY;
        } else if (armedState == ARMED_LOCK) {
            glowColor = lockAccentStart;
            glowX = lockTargetX;
            glowY = lockTargetY;
        } else if (armedState == ARMED_PAUSE && pauseEnabled) {
            glowColor = pauseAccentStart;
            glowX = pauseTargetX;
            glowY = pauseTargetY;
        } else {
            glowColor = pauseEnabled && pauseProgress >= cancelProgress && pauseProgress > 0.02f
                    ? blendColor(lockAccentStart, pauseAccentStart, pauseProgress)
                    : blendColor(lockAccentStart, cancelAccentStart, cancelProgress);
            glowX = originX;
            glowY = originY;
        }
        float glowRadius = Math.max(120f * density, Math.min(w, h) * 0.42f);
        float glowAlpha = (0.14f + 0.24f * maxProgress) * visibilityAlpha;
        glowPaint.setShader(new RadialGradient(
                glowX, glowY, glowRadius,
                applyAlpha(glowColor, Math.round(255f * glowAlpha)),
                0x00000000,
                Shader.TileMode.CLAMP));
        canvas.drawCircle(glowX, glowY, glowRadius, glowPaint);

        // 3. Soft animated chevron trails leading to Cancel (left), Lock (up), and Pause (right).
        if (armedState != ARMED_LOCK && armedState != ARMED_PAUSE) {
            int cColor = blendColor(fgColor, cancelAccentStart, cancelProgress);
            float trackStart = originX - 28f * density;
            float trackEnd = cancelTargetX + cancelPillW * 0.5f + 12f * density;
            drawAnimatedTrackLeft(canvas, trackStart, trackEnd, originY, cColor,
                    cancelProgress, visibilityAlpha * (1f - 0.55f * Math.max(lockProgress, pauseProgress)));
        }
        if (armedState != ARMED_CANCEL && armedState != ARMED_PAUSE) {
            int lColor = blendColor(fgColor, lockAccentStart, lockProgress);
            float trackStart = originY - 28f * density;
            float trackEnd = lockTargetY + pillH * 0.5f + 12f * density;
            drawAnimatedTrackUp(canvas, originX, trackStart, trackEnd, lColor,
                    lockProgress, visibilityAlpha * (1f - 0.55f * Math.max(cancelProgress, pauseProgress)));
        }
        if (pauseEnabled && armedState != ARMED_CANCEL && armedState != ARMED_LOCK) {
            int pColor = blendColor(fgColor, pauseAccentStart, pauseProgress);
            float trackStart = originX + 28f * density;
            float trackEnd = pauseTargetX - pausePillW * 0.5f - 12f * density;
            drawAnimatedTrackRight(canvas, trackStart, trackEnd, originY, pColor,
                    pauseProgress, visibilityAlpha * (1f - 0.55f * Math.max(cancelProgress, lockProgress)));
        }

        // 4. Elastic thumb puck sliding subtly along the dominant drag axis.
        float puckAlpha = visibilityAlpha * (1f - 0.65f * maxProgress);
        if (puckAlpha > 0.02f) {
            float maxLeftTravel = Math.max(0f, originX - (cancelTargetX + cancelPillW * 0.5f + 8f * density));
            float maxRightTravel = Math.max(0f, (pauseTargetX - pausePillW * 0.5f - 8f * density) - originX);
            float maxUpTravel = Math.max(0f, originY - (lockTargetY + pillH * 0.5f + 8f * density));
            float px = originX;
            float py = originY;
            if (pauseEnabled && pauseProgress >= cancelProgress && pauseProgress >= lockProgress
                    && pauseProgress > 0.02f) {
                px = originX + Math.min(maxRightTravel, Math.max(0f, dragDx) * 0.55f);
            } else if (cancelProgress >= lockProgress && cancelProgress > 0.02f) {
                px = originX - Math.min(maxLeftTravel, Math.max(0f, -dragDx) * 0.55f);
            } else if (lockProgress > 0.02f) {
                py = originY - Math.min(maxUpTravel, Math.max(0f, -dragDy) * 0.55f);
            }
            float puckR = (17f + 2.5f * (float) Math.sin(pulsePhase * Math.PI * 2.0)) * density;
            int puckTint = blendColor(fgColor, glowColor, maxProgress);
            puckPaint.setColor(applyAlpha(puckTint, Math.round(255f * 0.16f * puckAlpha)));
            canvas.drawCircle(px, py, puckR + 6f * density, puckPaint);
            puckPaint.setColor(applyAlpha(pillSurfaceTop, Math.round(255f * 0.90f * puckAlpha)));
            canvas.drawCircle(px, py, 14f * density, puckPaint);
            puckRingPaint.setColor(applyAlpha(puckTint, Math.round(255f * 0.75f * puckAlpha)));
            canvas.drawCircle(px, py, 14f * density, puckRingPaint);
            // Tiny center mic dot
            puckPaint.setColor(applyAlpha(puckTint, Math.round(255f * 0.95f * puckAlpha)));
            canvas.drawCircle(px, py, 3.6f * density, puckPaint);
        }

        // 5. Glassmorphic Cancel pill (left).
        float cancelFade = (armedState == ARMED_LOCK || armedState == ARMED_PAUSE)
                ? 0.25f : (1f - 0.35f * Math.max(lockProgress, pauseProgress));
        float cancelScale = (1f + 0.14f * cancelProgress) * (armedState == ARMED_CANCEL ? dismissScale : 1f);
        drawGlassPill(
                canvas,
                cancelTargetX,
                cancelTargetY,
                cancelPillW,
                pillH,
                cancelProgress,
                visibilityAlpha * cancelFade,
                cancelScale,
                armedState == ARMED_CANCEL,
                cancelAccentStart,
                cancelAccentEnd,
                Color.WHITE,
                cancelLabel,
                ICON_CANCEL);

        // 6. Glassmorphic Lock pill (top).
        float lockFade = (armedState == ARMED_CANCEL || armedState == ARMED_PAUSE)
                ? 0.25f : (1f - 0.35f * Math.max(cancelProgress, pauseProgress));
        float lockScale = (1f + 0.14f * lockProgress) * (armedState == ARMED_LOCK ? dismissScale : 1f);
        drawGlassPill(
                canvas,
                lockTargetX,
                lockTargetY,
                lockPillW,
                pillH,
                lockProgress,
                visibilityAlpha * lockFade,
                lockScale,
                armedState == ARMED_LOCK,
                lockAccentStart,
                lockAccentEnd,
                contrastTextOn(lockAccentStart),
                lockLabel,
                ICON_LOCK);

        // 7. Glassmorphic Pause pill (right), shown only when Pause & Resume is enabled.
        if (pauseEnabled) {
            float pauseFade = (armedState == ARMED_CANCEL || armedState == ARMED_LOCK)
                    ? 0.25f : (1f - 0.35f * Math.max(cancelProgress, lockProgress));
            float pauseScale = (1f + 0.14f * pauseProgress) * (armedState == ARMED_PAUSE ? dismissScale : 1f);
            drawGlassPill(
                    canvas,
                    pauseTargetX,
                    pauseTargetY,
                    pausePillW,
                    pillH,
                    pauseProgress,
                    visibilityAlpha * pauseFade,
                    pauseScale,
                    armedState == ARMED_PAUSE,
                    pauseAccentStart,
                    pauseAccentEnd,
                    contrastTextOn(pauseAccentStart),
                    pauseLabel,
                    ICON_PAUSE);
        }
    }

    private float measurePillWidth(String label) {
        float textW = labelPaint.measureText(label);
        return Math.max(96f * density, textW + 52f * density);
    }

    private void drawGlassPill(
            Canvas canvas,
            float cx,
            float cy,
            float pillW,
            float pillH,
            float progress,
            float alpha,
            float scale,
            boolean armed,
            int accentStart,
            int accentEnd,
            int armedFg,
            String label,
            int iconKind) {
        if (alpha <= 0.01f) {
            return;
        }
        float radius = pillH * 0.5f;
        canvas.save();
        canvas.translate(cx, cy);
        canvas.scale(scale, scale);

        pillRect.set(-pillW * 0.5f, -pillH * 0.5f, pillW * 0.5f, pillH * 0.5f);

        // Soft outer halo when approaching or armed.
        if (progress > 0.05f || armed) {
            float haloExpand = (armed ? 8f : 4f * progress) * density;
            RectF halo = new RectF(
                    pillRect.left - haloExpand, pillRect.top - haloExpand,
                    pillRect.right + haloExpand, pillRect.bottom + haloExpand);
            pillFillPaint.setShader(null);
            pillFillPaint.setColor(applyAlpha(accentStart, Math.round(255f * (armed ? 0.34f : 0.18f * progress) * alpha)));
            canvas.drawRoundRect(halo, radius + haloExpand, radius + haloExpand, pillFillPaint);
        }

        // Gradient pill fill (frosted glass -> vivid gradient when armed).
        float mix = armed ? 0.96f : progress * 0.45f;
        int topColor = scaleAlpha(blendColor(pillSurfaceTop, accentStart, mix), alpha);
        int bottomColor = scaleAlpha(blendColor(pillSurfaceBottom, accentEnd, mix), alpha);
        pillFillPaint.setShader(new LinearGradient(
                0f, -pillH * 0.5f, 0f, pillH * 0.5f,
                topColor, bottomColor, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(pillRect, radius, radius, pillFillPaint);
        pillFillPaint.setShader(null);

        // Specular top border highlight + crisp subtle edge stroke.
        int edgeColor = armed
                ? applyAlpha(Color.WHITE, Math.round(255f * 0.42f * alpha))
                : scaleAlpha(blendColor(isDarkTheme ? 0x3DFFFFFF : 0x26000000, accentStart, progress * 0.85f), alpha);
        pillStrokePaint.setColor(edgeColor);
        canvas.drawRoundRect(pillRect, radius, radius, pillStrokePaint);

        if (!armed) {
            pillHighlightPaint.setShader(new LinearGradient(
                    0f, -pillH * 0.5f, 0f, 0f,
                    applyAlpha(Color.WHITE, Math.round(255f * (isDarkTheme ? 0.20f : 0.65f) * alpha)),
                    0x00FFFFFF,
                    Shader.TileMode.CLAMP));
            RectF inner = new RectF(
                    pillRect.left + 1.2f * density, pillRect.top + 1.2f * density,
                    pillRect.right - 1.2f * density, pillRect.bottom - 1.2f * density);
            canvas.drawRoundRect(inner, radius, radius, pillHighlightPaint);
            pillHighlightPaint.setShader(null);
        }

        int contentColor = armed ? armedFg : blendColor(fgColor, accentStart, progress);
        int iconAlphaColor = applyAlpha(contentColor, Math.round(255f * alpha));

        float iconCx = -pillW * 0.5f + 22f * density;
        if (iconKind == ICON_LOCK) {
            drawLockIcon(canvas, iconCx, progress, armed, iconAlphaColor);
        } else if (iconKind == ICON_PAUSE) {
            drawPauseIcon(canvas, iconCx, iconAlphaColor);
        } else {
            drawCancelIcon(canvas, iconCx, progress, armed, iconAlphaColor);
        }

        labelPaint.setColor(iconAlphaColor);
        Paint.FontMetrics fm = labelPaint.getFontMetrics();
        float textY = -(fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, -pillW * 0.5f + 38f * density, textY, labelPaint);

        canvas.restore();
    }

    private void drawCancelIcon(Canvas canvas, float cx, float progress, boolean armed, int color) {
        float arm = (5.2f + (armed ? 0.8f : 0f)) * density;
        canvas.save();
        canvas.translate(cx, 0f);
        canvas.rotate(-90f * progress);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setColor(color);
        canvas.drawLine(-arm, -arm, arm, arm, iconPaint);
        canvas.drawLine(arm, -arm, -arm, arm, iconPaint);
        canvas.restore();
    }

    private void drawLockIcon(Canvas canvas, float cx, float progress, boolean armed, int color) {
        float shackleLift = (1f - progress) * 2.8f * density;
        float shackleW = 4.6f * density;
        shackleRect.set(
                cx - shackleW,
                -8.4f * density - shackleLift,
                cx + shackleW,
                1.0f * density - shackleLift);
        iconPaint.setColor(color);
        iconPaint.setStyle(Paint.Style.STROKE);
        canvas.drawArc(shackleRect, 180f, armed ? 180f : (145f + 35f * progress), false, iconPaint);
        canvas.drawLine(cx - shackleW, -3.5f * density - shackleLift,
                cx - shackleW, -0.4f * density, iconPaint);
        if (armed || progress > 0.65f) {
            canvas.drawLine(cx + shackleW, -3.5f * density - shackleLift,
                    cx + shackleW, -0.4f * density, iconPaint);
        }
        bodyRect.set(cx - 6.3f * density, -0.4f * density, cx + 6.3f * density, 8.2f * density);
        iconPaint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(bodyRect, 2.5f * density, 2.5f * density, iconPaint);
    }

    private void drawPauseIcon(Canvas canvas, float cx, int color) {
        float halfH = 6.0f * density;
        float offset = 3.0f * density;
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setColor(color);
        canvas.drawLine(cx - offset, -halfH, cx - offset, halfH, iconPaint);
        canvas.drawLine(cx + offset, -halfH, cx + offset, halfH, iconPaint);
    }

    private void drawAnimatedTrackLeft(
            Canvas canvas, float startX, float endX, float y, int color, float progress, float alpha) {
        if (startX <= endX || alpha <= 0.01f) {
            return;
        }
        // Subtle glowing ribbon fill matching progress.
        ribbonPaint.setStrokeWidth(3.2f * density);
        ribbonPaint.setColor(applyAlpha(color, Math.round(255f * (0.10f + 0.34f * progress) * alpha)));
        canvas.drawLine(startX, y, startX + (endX - startX) * Math.max(0.15f, progress), y, ribbonPaint);

        // 3 drifting chevrons pulsing smoothly from origin toward Cancel.
        float chevSize = 4.6f * density;
        for (int i = 0; i < 3; i++) {
            float t = (pulsePhase + i / 3.0f) % 1.0f;
            float x = startX + (endX - startX) * t;
            float waveAlpha = (float) Math.sin(t * Math.PI);
            int a = Math.round(255f * (0.28f + 0.62f * progress) * waveAlpha * alpha);
            chevronPath.reset();
            chevronPath.moveTo(x + chevSize * 0.7f, y - chevSize);
            chevronPath.lineTo(x - chevSize * 0.5f, y);
            chevronPath.lineTo(x + chevSize * 0.7f, y + chevSize);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setColor(applyAlpha(color, a));
            canvas.drawPath(chevronPath, iconPaint);
        }
    }

    private void drawAnimatedTrackRight(
            Canvas canvas, float startX, float endX, float y, int color, float progress, float alpha) {
        if (endX <= startX || alpha <= 0.01f) {
            return;
        }
        ribbonPaint.setStrokeWidth(3.2f * density);
        ribbonPaint.setColor(applyAlpha(color, Math.round(255f * (0.10f + 0.34f * progress) * alpha)));
        canvas.drawLine(startX, y, startX + (endX - startX) * Math.max(0.15f, progress), y, ribbonPaint);

        float chevSize = 4.6f * density;
        for (int i = 0; i < 3; i++) {
            float t = (pulsePhase + i / 3.0f) % 1.0f;
            float x = startX + (endX - startX) * t;
            float waveAlpha = (float) Math.sin(t * Math.PI);
            int a = Math.round(255f * (0.28f + 0.62f * progress) * waveAlpha * alpha);
            chevronPath.reset();
            chevronPath.moveTo(x - chevSize * 0.7f, y - chevSize);
            chevronPath.lineTo(x + chevSize * 0.5f, y);
            chevronPath.lineTo(x - chevSize * 0.7f, y + chevSize);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setColor(applyAlpha(color, a));
            canvas.drawPath(chevronPath, iconPaint);
        }
    }

    private void drawAnimatedTrackUp(
            Canvas canvas, float x, float startY, float endY, int color, float progress, float alpha) {
        if (startY <= endY || alpha <= 0.01f) {
            return;
        }
        ribbonPaint.setStrokeWidth(3.2f * density);
        ribbonPaint.setColor(applyAlpha(color, Math.round(255f * (0.10f + 0.34f * progress) * alpha)));
        canvas.drawLine(x, startY, x, startY + (endY - startY) * Math.max(0.15f, progress), ribbonPaint);

        float chevSize = 4.6f * density;
        for (int i = 0; i < 3; i++) {
            float t = (pulsePhase + i / 3.0f) % 1.0f;
            float y = startY + (endY - startY) * t;
            float waveAlpha = (float) Math.sin(t * Math.PI);
            int a = Math.round(255f * (0.28f + 0.62f * progress) * waveAlpha * alpha);
            chevronPath.reset();
            chevronPath.moveTo(x - chevSize, y + chevSize * 0.6f);
            chevronPath.lineTo(x, y - chevSize * 0.6f);
            chevronPath.lineTo(x + chevSize, y + chevSize * 0.6f);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setColor(applyAlpha(color, a));
            canvas.drawPath(chevronPath, iconPaint);
        }
    }

    private static int resolveListeningAccent(Context context, boolean dark) {
        try {
            RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(context);
            String raw = snap.getListeningColorValue();
            if (raw != null && raw.startsWith("#")) {
                return Color.parseColor(raw);
            }
        } catch (Throwable ignored) {
            // Fall back to default accent below.
        }
        return dark ? FALLBACK_LOCK_ACCENT_DARK : FALLBACK_LOCK_ACCENT_LIGHT;
    }

    private static int shiftBrightness(int color, float delta) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] = clamp01(hsv[2] + delta);
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private static int contrastTextOn(int bg) {
        return calcLuminance(bg) > 0.55 ? Color.parseColor("#111318") : Color.WHITE;
    }

    private static double calcLuminance(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;
        r = r <= 0.03928 ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
        g = g <= 0.03928 ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
        b = b <= 0.03928 ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static int applyAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (clampInt(alpha, 0, 255) << 24);
    }

    private static int scaleAlpha(int color, float factor) {
        int base = Color.alpha(color);
        return applyAlpha(color, Math.round(base * clamp01(factor)));
    }

    private static int blendColor(int from, int to, float ratio) {
        float t = clamp01(ratio);
        float inv = 1f - t;
        int a = Math.round(Color.alpha(from) * inv + Color.alpha(to) * t);
        int r = Math.round(Color.red(from) * inv + Color.red(to) * t);
        int g = Math.round(Color.green(from) * inv + Color.green(to) * t);
        int b = Math.round(Color.blue(from) * inv + Color.blue(to) * t);
        return Color.argb(a, r, g, b);
    }

    private static float clamp(float value, float min, float max) {
        if (max < min) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public void setAlpha(int alpha) {
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
