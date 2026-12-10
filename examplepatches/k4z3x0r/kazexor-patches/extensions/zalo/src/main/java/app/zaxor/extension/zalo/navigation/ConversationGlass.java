/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/** Wraps the conversation long-press popover menu in a live iOS 27.3 RC Liquid Glass lens. */
public final class ConversationGlass {
    private static final String TAG = "ConversationGlass";

    private ConversationGlass() { }

    public static void attach(View popup) {
        if (popup == null) return;
        if (!ZaxorPrefs.bool(popup.getContext(), ZaxorPrefs.LIQUID_GLASS_NAV, true)) return;
        try {
            Object main = popup.getClass().getMethod("getMainPopupView").invoke(popup);
            if (!(main instanceof View)) return;
            View content = (View) main;
            if (!(content.getParent() instanceof FrameLayout)) return;
            FrameLayout parent = (FrameLayout) content.getParent();
            if (parent instanceof LiquidGlassView) return;

            float density = popup.getResources().getDisplayMetrics().density;
            float radiusPx = 22f * density;
            boolean dark = ZaloUi.isDarkMode(popup.getContext(), popup);
            LiquidGlassView glass = new LiquidGlassView(popup.getContext());
            glass.setCornerRadius(radiusPx);
            glass.setSampleNearestSourceEdge(true);
            LiquidGlassNav.styleOverlay(glass);
            GradientDrawable rim = new GradientDrawable();
            rim.setCornerRadius(radiusPx);
            rim.setColor(0x00000000);
            rim.setStroke(Math.max(1, Math.round(density)), dark ? 0x52FFFFFF : 0x48FFFFFF);
            glass.setForeground(rim);

            int index = parent.indexOfChild(content);
            ViewGroup.LayoutParams placement = content.getLayoutParams();
            Drawable original = content.getBackground();
            int left = content.getPaddingLeft();
            int top = content.getPaddingTop();
            int right = content.getPaddingRight();
            int bottom = content.getPaddingBottom();

            parent.removeView(content);
            try {
                content.setBackground(null);
                content.setPadding(left, top, right, bottom);
                glass.addView(content, new FrameLayout.LayoutParams(placement.width, placement.height));
                parent.addView(glass, index, placement);
            } catch (RuntimeException failure) {
                glass.removeView(content);
                content.setBackground(original);
                content.setPadding(left, top, right, bottom);
                parent.addView(content, index, placement);
                ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "popover re-parenting reverted", failure);
                return;
            }
            glass.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    Activity activity = ZaloEnv.activityOf(view.getContext());
                    if (activity != null && activity.getWindow() != null) {
                        glass.setBackdropSource(activity.getWindow().getDecorView());
                    }
                    if (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()) {
                        glass.animate().cancel();
                        glass.setAlpha(0f);
                        glass.setScaleX(0.92f);
                        glass.setScaleY(0.92f);
                        glass.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(210L)
                            .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
                            .start();
                    }
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    glass.animate().cancel();
                    glass.setBackdropSource(null);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "conversation glass attach skipped", failure);
        }
    }
}
