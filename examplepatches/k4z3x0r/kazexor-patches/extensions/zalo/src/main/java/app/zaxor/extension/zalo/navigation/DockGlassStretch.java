/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Elastic Liquid Glass touch-stretch capsule laid behind dock tab icons inside {@link LiquidGlassView}.
 *
 * <p>While a finger presses or drags across the dock, the inner glass capsule expands smoothly and
 * springs back with a tactile overshoot bounce on release while every tab icon and unread badge stays
 * stationary and sharp. Observes touches via {@link LiquidGlassView#addTouchObserver} so zero Zalo
 * child {@code OnTouchListener}s are ever overwritten.
 */
final class DockGlassStretch {
    private DockGlassStretch() { }

    static final float PRESSED_SCALE_X = 1.06f;
    static final float PRESSED_SCALE_Y = 1.24f;
    static final long STRETCH_MS = 130L;
    static final long BOUNCE_MS = 280L;

    private static final WeakHashMap<LiquidGlassView, View> SHEETS = new WeakHashMap<>();

    static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_DOCK_STRETCH, true);
    }

    static void install(LiquidGlassView glass) {
        if (glass == null || SHEETS.containsKey(glass)) return;
        Context context = glass.getContext();
        if (context == null) return;

        View sheet = createSheet(context);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.gravity = Gravity.CENTER;
        glass.addView(sheet, 0, params);
        sheet.setAlpha(0f);
        sheet.post(() -> {
            sheet.setPivotX(sheet.getWidth() * 0.5f);
            sheet.setPivotY(sheet.getHeight() * 0.5f);
        });
        SHEETS.put(glass, sheet);

        glass.addTouchObserver((v, event) -> {
            if (!isEnabled(v.getContext())) {
                if (sheet.getAlpha() > 0f) resetImmediate(sheet);
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    stretch(sheet);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    release(sheet);
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    static void refreshTheme(LiquidGlassView glass) {
        if (glass == null) return;
        View sheet = SHEETS.get(glass);
        if (sheet == null) return;
        applySheetDrawable(sheet, glass.getContext());
    }

    private static View createSheet(Context context) {
        View view = new View(context);
        applySheetDrawable(view, context);
        view.setClickable(false);
        view.setFocusable(false);
        view.setSoundEffectsEnabled(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private static void applySheetDrawable(View view, Context context) {
        boolean dark = ZaloUi.isDarkMode(context, view);
        GradientDrawable capsule = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            dark ? new int[] { 0x6E2C3E58, 0x521E2A3C }
                 : new int[] { 0x8CFFFFFF, 0x66EEF4FF });
        capsule.setShape(GradientDrawable.RECTANGLE);
        capsule.setCornerRadius(ZaloUi.px(context, 999));
        capsule.setStroke(Math.max(1, ZaloUi.px(context, 1)), dark ? 0x66FFFFFF : 0x36000000);
        view.setBackground(capsule);
    }

    private static boolean animatorsEnabled() {
        return Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled();
    }

    private static void stretch(View sheet) {
        sheet.setPivotX(sheet.getWidth() * 0.5f);
        sheet.setPivotY(sheet.getHeight() * 0.5f);
        if (!animatorsEnabled()) {
            sheet.setAlpha(1f);
            sheet.setScaleX(PRESSED_SCALE_X);
            sheet.setScaleY(PRESSED_SCALE_Y);
            return;
        }
        sheet.animate().cancel();
        sheet.animate()
            .alpha(1f)
            .scaleX(PRESSED_SCALE_X)
            .scaleY(PRESSED_SCALE_Y)
            .setDuration(STRETCH_MS)
            .setInterpolator(new DecelerateInterpolator(1.4f))
            .setListener(null)
            .start();
    }

    private static void release(View sheet) {
        if (!animatorsEnabled()) {
            resetImmediate(sheet);
            return;
        }
        sheet.animate().cancel();
        sheet.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(0f)
            .setDuration(BOUNCE_MS)
            .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
            .setListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    sheet.setAlpha(0f);
                    sheet.setScaleX(1f);
                    sheet.setScaleY(1f);
                }
            })
            .start();
    }

    private static void resetImmediate(View sheet) {
        sheet.animate().cancel();
        sheet.setAlpha(0f);
        sheet.setScaleX(1f);
        sheet.setScaleY(1f);
    }
}
