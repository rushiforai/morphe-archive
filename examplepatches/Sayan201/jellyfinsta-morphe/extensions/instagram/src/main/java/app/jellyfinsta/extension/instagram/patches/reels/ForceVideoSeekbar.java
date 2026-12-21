/*
 * Copyright (C) 2026 Jellyfinsta / Sayan201 <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.reels;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.SeekBar;

import androidx.annotation.Nullable;

import app.jellyfinsta.extension.instagram.patches.navigation.LiquidGlassDock;
import app.jellyfinsta.extension.instagram.patches.refresh.RefreshPullGuard;
import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.utils.Pref;

@SuppressWarnings("unused")
public final class ForceVideoSeekbar {
    private static final float CORE_RADIUS_DP = 2.6f;
    private static final float GLOW_RADIUS_DP = 7.5f;

    private static final Paint CORE_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint GLOW_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static float cachedGlowRadiusPx = -1f;

    static {
        CORE_PAINT.setStyle(Paint.Style.FILL);
        CORE_PAINT.setColor(Color.WHITE);
        GLOW_PAINT.setStyle(Paint.Style.FILL);
    }

    private ForceVideoSeekbar() {
    }

    public static boolean shouldForceSeekbar() {
        return SettingsStatus.forceVideoSeekbar && Pref.forceVideoSeekbar();
    }

    /**
     * Prevents the Reels seekbar's vertical touch target from stealing taps aimed inside the
     * Liquid Glass bottom capsule dock (or behind the open Reels confirm popup).
     *
     * Only filters ACTION_DOWN so an active seek gesture that started above the dock's top
     * guard line continues tracking smoothly even if the user's finger drifts downward.
     */
    public static boolean shouldIgnoreDockTouch(@Nullable SeekBar bar, @Nullable MotionEvent event) {
        if (bar == null || event == null || event.getActionMasked() != MotionEvent.ACTION_DOWN) {
            return false;
        }
        try {
            if (RefreshPullGuard.isReelsOverlayActive()) {
                return true;
            }
            if (!Pref.liquidGlassDock()) {
                return false;
            }
            Activity activity = unwrapActivity(bar.getContext());
            if (activity != null && LiquidGlassDock.isDockHiddenFor(activity)) {
                return false;
            }
            Rect dockBounds = new Rect();
            if (!LiquidGlassDock.getDockBoundsOnScreen(activity, dockBounds)) {
                return false;
            }
            float rawX = event.getRawX();
            float rawY = event.getRawY();
            float topGuardPx = LiquidGlassDock.getDockTopGuardPx(activity);
            return rawX >= dockBounds.left
                    && rawX <= dockBounds.right
                    && rawY >= dockBounds.top + topGuardPx
                    && rawY <= dockBounds.bottom;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Activity unwrapActivity(@Nullable Context context) {
        Context current = context;
        int depth = 0;
        while (current instanceof ContextWrapper && depth < 12) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
            depth++;
        }
        return null;
    }

    public static void drawSeekbarGlowDot(SeekBar bar, Canvas canvas) {
        if (bar == null || canvas == null || !SettingsStatus.seekbarGlowDot || !Pref.seekbarGlowDot()) {
            return;
        }
        if (bar.getVisibility() != View.VISIBLE || bar.getAlpha() <= 0.05f || bar.getWidth() <= 0) {
            return;
        }
        int min = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? bar.getMin() : 0;
        int max = bar.getMax();
        int range = max - min;
        if (range <= 0) {
            return;
        }

        float fraction = (bar.getProgress() - min) / (float) range;
        if (fraction < 0f) fraction = 0f;
        if (fraction > 1f) fraction = 1f;

        int padL = bar.getPaddingLeft();
        int padT = bar.getPaddingTop();
        int padR = bar.getPaddingRight();
        int padB = bar.getPaddingBottom();

        float trackLeft = padL;
        float trackRight = Math.max(trackLeft, bar.getWidth() - padR);
        float trackCenterY = padT + Math.max(0f, (bar.getHeight() - padT - padB) * 0.5f);

        Drawable progress = bar.getProgressDrawable();
        if (progress != null) {
            Drawable track = progress;
            if (progress instanceof LayerDrawable) {
                LayerDrawable layer = (LayerDrawable) progress;
                Drawable bg = layer.findDrawableByLayerId(android.R.id.background);
                if (bg != null && !bg.getBounds().isEmpty()) {
                    track = bg;
                } else {
                    Drawable pr = layer.findDrawableByLayerId(android.R.id.progress);
                    if (pr != null && !pr.getBounds().isEmpty()) {
                        track = pr;
                    }
                }
            }
            Rect bounds = track.getBounds();
            if (!bounds.isEmpty()) {
                trackLeft = padL + bounds.left;
                trackRight = padL + bounds.right;
                trackCenterY = padT + bounds.exactCenterY();
            }
        }

        if (trackRight <= trackLeft) {
            return;
        }

        float density = bar.getResources().getDisplayMetrics().density;
        if (density <= 0f) {
            density = 1f;
        }
        float coreR = CORE_RADIUS_DP * density;
        float glowR = GLOW_RADIUS_DP * density;

        boolean rtl = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        float span = trackRight - trackLeft;
        float dotX = rtl ? (trackRight - fraction * span) : (trackLeft + fraction * span);

        ViewParent parent = bar.getParent();
        if (parent instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) parent;
            if (vg.getClipChildren()) vg.setClipChildren(false);
            if (vg.getClipToPadding()) vg.setClipToPadding(false);
        }

        if (Math.abs(cachedGlowRadiusPx - glowR) > 0.25f) {
            cachedGlowRadiusPx = glowR;
            GLOW_PAINT.setShader(new RadialGradient(
                    0f,
                    0f,
                    glowR,
                    new int[]{0x99FFFFFF, 0x44FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 0.45f, 1f},
                    Shader.TileMode.CLAMP
            ));
        }

        int saveCount = canvas.save();
        canvas.translate(dotX, trackCenterY);
        canvas.drawCircle(0f, 0f, glowR, GLOW_PAINT);
        canvas.drawCircle(0f, 0f, coreR, CORE_PAINT);
        canvas.restoreToCount(saveCount);
    }
}
