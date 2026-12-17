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
import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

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
            if (parent.getTag() instanceof String && "zaxor_popover_card".equals(parent.getTag())) return;
            if (parent instanceof LiquidGlassView) return;

            float density = popup.getResources().getDisplayMetrics().density;
            boolean m3Style = LiquidGlassNav.isAndroid18M3Style(popup.getContext());
            float radiusPx = (m3Style ? 24f : 22f) * density;
            boolean dark = ZaloUi.isDarkMode(popup.getContext(), popup);
            // Issue #204: Render the cross-window PopupWindow card with a native rounded FrameLayout
            // instead of LiquidGlassView so AGSL/RenderEffect backdrop sampling never bleeds
            // transparent/black border artifacts on Samsung OneUI 8.0 / AMOLED dark mode.
            FrameLayout card = new FrameLayout(popup.getContext());
            card.setTag("zaxor_popover_card");
            int cardFill = m3Style
                ? (dark ? 0xFF1D2330 : 0xFFF2F6FC)
                : (dark ? 0xF51C2230 : 0xFAFFFFFF);
            int cardStroke = m3Style
                ? (dark ? 0xFF333F52 : 0xFFCDD9EB)
                : (dark ? 0x3DFFFFFF : 0x240F172A);
            android.graphics.drawable.GradientDrawable cardBg = new android.graphics.drawable.GradientDrawable();
            cardBg.setColor(cardFill);
            cardBg.setCornerRadius(radiusPx);
            cardBg.setStroke(Math.max(1, Math.round(density)), cardStroke);
            card.setBackground(cardBg);
            card.setClipToOutline(true);
            // Issue #204: Avoid rectangular system elevation shadow on Samsung OneUI PopupWindow containers
            card.setElevation(0f);
            clearPopupContainerShadow(parent);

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
                makePopoverTreeTranslucent(content, dark);
                card.addView(content, new FrameLayout.LayoutParams(placement.width, placement.height));
                parent.addView(card, index, placement);
            } catch (RuntimeException failure) {
                card.removeView(content);
                content.setBackground(original);
                content.setPadding(left, top, right, bottom);
                parent.addView(content, index, placement);
                ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "popover re-parenting reverted", failure);
                return;
            }
            card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    makePopoverTreeTranslucent(content, dark);
                    card.post(() -> {
                        makePopoverTreeTranslucent(content, dark);
                        card.invalidate();
                    });
                    if (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled()) {
                        card.animate().cancel();
                        card.setAlpha(0f);
                        card.setScaleX(0.92f);
                        card.setScaleY(0.92f);
                        card.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(210L)
                            .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
                            .setListener(new AnimatorListenerAdapter() {
                                @Override public void onAnimationEnd(Animator animation) {
                                    card.invalidate();
                                }
                            })
                            .start();
                    }
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    card.animate().cancel();
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "conversation glass attach skipped", failure);
        }
    }

    /**
     * Strips opaque {@code bg_popover_container} / {@code bg_popover_item} fills from Zalo's
     * {@code BoundedLinearLayout}, {@code RecyclerView#rv_popover_options}, and {@code PopoverItemView}
     * rows (plus dynamically bound RecyclerView rows via {@link ViewGroup.OnHierarchyChangeListener})
     * so the real GPU Liquid Glass blur shines cleanly through the entire menu interior (Issue #107).
     */
    private static void clearPopupContainerShadow(ViewGroup container) {
        if (container == null) return;
        View cur = container;
        for (int i = 0; i < 3 && cur != null; i++) {
            try {
                cur.setBackground(null);
                cur.setElevation(0f);
                if (cur instanceof ViewGroup) {
                    ViewGroup vg = (ViewGroup) cur;
                    vg.setClipChildren(false);
                    vg.setClipToPadding(false);
                }
            } catch (Throwable ignored) {}
            ViewParent vp = cur.getParent();
            cur = vp instanceof View ? (View) vp : null;
        }
    }

    private static void makePopoverTreeTranslucent(View node, boolean dark) {
        if (node == null || node instanceof LiquidGlassView) return;
        String cls = node.getClass().getName();
        boolean isPopoverRow = cls.endsWith("PopoverItemView") || cls.contains("PopoverItem");
        boolean isRecycler = isRecyclerView(node.getClass());

        if (isPopoverRow) {
            int pl = node.getPaddingLeft();
            int pt = node.getPaddingTop();
            int pr = node.getPaddingRight();
            int pb = node.getPaddingBottom();
            node.setBackground(createTranslucentRowSelector(dark));
            node.setPadding(pl, pt, pr, pb);
        } else if (node instanceof ViewGroup && !(node instanceof TextView) && !(node instanceof ImageView)) {
            if (node.getBackground() != null) {
                int pl = node.getPaddingLeft();
                int pt = node.getPaddingTop();
                int pr = node.getPaddingRight();
                int pb = node.getPaddingBottom();
                node.setBackground(null);
                node.setPadding(pl, pt, pr, pb);
            }
        }

        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            if (isRecycler && !Boolean.TRUE.equals(vg.getTag(0x7E4E5A91))) {
                vg.setTag(0x7E4E5A91, Boolean.TRUE);
                vg.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override public void onChildViewAdded(View parent, View child) {
                        makePopoverTreeTranslucent(child, dark);
                    }
                    @Override public void onChildViewRemoved(View parent, View child) { }
                });
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                // Preserve thin 1-2px horizontal dividers inside the popover list.
                if (child.getClass() == View.class && child.getLayoutParams() != null
                        && child.getLayoutParams().height > 0 && child.getLayoutParams().height <= 4) {
                    continue;
                }
                makePopoverTreeTranslucent(child, dark);
            }
        }
    }

    private static boolean isRecyclerView(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != View.class; c = c.getSuperclass()) {
            if ("androidx.recyclerview.widget.RecyclerView".equals(c.getName())) return true;
        }
        return false;
    }

    private static Drawable createTranslucentRowSelector(boolean dark) {
        int pressedColor = dark ? 0x26FFFFFF : 0x16000000;
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[] { android.R.attr.state_pressed }, new ColorDrawable(pressedColor));
        selector.addState(new int[] { android.R.attr.state_focused }, new ColorDrawable(pressedColor));
        selector.addState(new int[] { android.R.attr.state_selected }, new ColorDrawable(pressedColor));
        selector.addState(new int[] { }, new ColorDrawable(Color.TRANSPARENT));
        return selector;
    }
}
