package com.zboard.extension.motion;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import java.util.WeakHashMap;

import com.zboard.extension.drawable.CouiGlassKeyDrawable;
import com.zboard.extension.theme.ZBoardPalette;
import com.zboard.extension.theme.ZBoardPrefs;
import com.zboard.extension.theme.CouiTypefaceLoader;

/**
 * Bytecode hook entry points invoked from Gboard popup views:
 * - POPUP_GLASS ("Minimal Monochrome"): clean, understated monochrome rounded surface with crisp
 *   pure-white/ink typography, subtle rim & zero purple Material tint.
 * - POPUP_STOCK ("Stock Gboard"): restores Gboard's native popup appearance cleanly.
 */
public final class ZBoardPopupRuntime {
    private static final DecelerateInterpolator MINIMAL_POP_INTERPOLATOR = new DecelerateInterpolator(1.8f);
    private static final WeakHashMap<View, ViewTreeObserver.OnPreDrawListener> PRE_DRAW_HOOKS = new WeakHashMap<>();

    private ZBoardPopupRuntime() {
    }

    public static void onPopupAttached(View popupView) {
        ensurePreDrawGuard(popupView);
        applyPopupBehavior(popupView, true);
    }

    public static void onPopupVisibilityChanged(View popupView, int visibility) {
        if (visibility == View.VISIBLE) {
            ensurePreDrawGuard(popupView);
            applyPopupBehavior(popupView, true);
        } else {
            detachPreDrawGuard(popupView);
        }
    }

    private static void ensurePreDrawGuard(View popupView) {
        if (popupView == null || PRE_DRAW_HOOKS.containsKey(popupView)) return;
        try {
            ViewTreeObserver vto = popupView.getViewTreeObserver();
            if (vto == null || !vto.isAlive()) return;
            ViewTreeObserver.OnPreDrawListener listener = () -> {
                try {
                    if (!popupView.isAttachedToWindow() || popupView.getVisibility() != View.VISIBLE) {
                        detachPreDrawGuard(popupView);
                        return true;
                    }
                    enforcePreDrawState(popupView);
                } catch (Throwable ignored) {
                }
                return true;
            };
            vto.addOnPreDrawListener(listener);
            PRE_DRAW_HOOKS.put(popupView, listener);
            popupView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    detachPreDrawGuard(v);
                    v.removeOnAttachStateChangeListener(this);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void detachPreDrawGuard(View popupView) {
        if (popupView == null) return;
        ViewTreeObserver.OnPreDrawListener listener = PRE_DRAW_HOOKS.remove(popupView);
        if (listener == null) return;
        try {
            ViewTreeObserver vto = popupView.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(listener);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void enforcePreDrawState(View popupView) {
        Context context = popupView.getContext();
        if (!ZBoardPrefs.isUserUnlocked(context)) return;
        ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(context);

        if (!cfg.enabled || cfg.popupMode == ZBoardPrefs.POPUP_STOCK) {
            if (popupView.getAlpha() < 0.99f) popupView.setAlpha(1f);
            if (popupView.getScaleX() < 0.05f || popupView.getScaleY() < 0.05f) {
                popupView.setScaleX(1f);
                popupView.setScaleY(1f);
            }
            restorePopupTree(popupView);
            return;
        }

        ZBoardPalette palette = ZBoardPalette.resolve(context, cfg);
        float density = context.getResources().getDisplayMetrics().density;
        float radiusPx = Math.max(cfg.keyCornerDp + 2f, 13f) * density;
        Typeface tf = cfg.oppoFontEnabled ? CouiTypefaceLoader.getKeyTypeface() : null;
        stylePopupTree(popupView, palette, cfg, tf, density, radiusPx);
    }

    private static void applyPopupBehavior(View popupView, boolean animate) {
        try {
            if (popupView == null) return;
            Context context = popupView.getContext();
            if (!ZBoardPrefs.isUserUnlocked(context)) return;

            ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(context);
            if (!cfg.enabled || cfg.popupMode == ZBoardPrefs.POPUP_STOCK) {
                popupView.animate().cancel();
                popupView.setAlpha(1f);
                popupView.setScaleX(1f);
                popupView.setScaleY(1f);
                restorePopupTree(popupView);
                return;
            }

            popupView.setAlpha(1f);
            ZBoardPalette palette = ZBoardPalette.resolve(context, cfg);
            float density = context.getResources().getDisplayMetrics().density;
            float radiusPx = Math.max(cfg.keyCornerDp + 2f, 13f) * density;
            Typeface tf = cfg.oppoFontEnabled ? CouiTypefaceLoader.getKeyTypeface() : null;

            stylePopupTree(popupView, palette, cfg, tf, density, radiusPx);

            if (animate && cfg.effectiveSpring(context)) {
                popupView.animate().cancel();
                int w = popupView.getWidth();
                int h = popupView.getHeight();
                if (w > 0 && h > 0) {
                    popupView.setPivotX(w * 0.5f);
                    popupView.setPivotY(h);
                }
                popupView.setScaleX(0.93f);
                popupView.setScaleY(0.93f);
                popupView.setAlpha(0.86f);
                popupView.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .alpha(1.0f)
                        .setDuration(80L)
                        .setInterpolator(MINIMAL_POP_INTERPOLATOR)
                        .start();
            } else {
                popupView.setScaleX(1f);
                popupView.setScaleY(1f);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restorePopupTree(View view) {
        if (view == null) return;
        Drawable bg = view.getBackground();
        if (bg instanceof CouiGlassKeyDrawable glass) {
            view.setBackground(glass.getOriginal());
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0, c = group.getChildCount(); i < c; i++) {
                restorePopupTree(group.getChildAt(i));
            }
        }
    }

    private static void stylePopupTree(
            View view,
            ZBoardPalette palette,
            ZBoardPrefs.Config cfg,
            Typeface tf,
            float density,
            float radiusPx) {
        if (view == null) return;
        Drawable bg = view.getBackground();
        Object rawTag = view.getTag();
        String tag = rawTag instanceof String ? (String) rawTag : "";

        boolean isPopupBubble = bg != null && (tag.contains(".popup") || view instanceof ViewGroup);
        if (isPopupBubble && !tag.contains(".popup-highlight")) {
            // Strip Material tint & circular outline clip only once so we don't trigger 120fps relayout
            CouiGlassKeyDrawable glass;
            if (bg instanceof CouiGlassKeyDrawable existing) {
                glass = existing;
            } else {
                view.setBackgroundTintList(null);
                view.setClipToOutline(false);
                view.setOutlineProvider(null);
                view.setElevation(0f);
                view.setStateListAnimator(null);
                Rect pad = new Rect();
                boolean hasPad = bg.getPadding(pad);
                glass = new CouiGlassKeyDrawable(
                        bg, CouiGlassKeyDrawable.ROLE_POPUP, density, null, pad, hasPad);
                view.setBackground(glass);
            }

            // Pure OLED dark / frosted light surface for dictionary, spell-check & key popups
            // (suggestion strip is intentionally left untouched).
            boolean isDictOrSpellPopup = isDictionaryOrSpellPopup(view, tag);
            int monoFill = isDictOrSpellPopup
                    ? (palette.dark ? 0xF50B0B0E : 0xFAFFFFFF)
                    : (palette.dark ? 0xF2232326 : 0xFAFFFFFF);
            int monoActive = isDictOrSpellPopup
                    ? (palette.dark ? (palette.enterAccent & 0x00FFFFFF) | 0x3D000000 : (palette.enterAccent & 0x00FFFFFF) | 0x26000000)
                    : (palette.dark ? 0xFF3A3A3E : 0xFFE5E6E8);
            float lineAlpha = cfg.contourEnabled && cfg.keyContourEnabled
                    ? (palette.dark ? palette.keyContourLineAlpha * 0.85f : 0.25f)
                    : 0f;
            float glowAlpha = cfg.contourEnabled && cfg.keyContourEnabled
                    ? (palette.dark ? palette.keyInnerGlowAlpha * 0.65f : 0.04f)
                    : 0f;

            glass.updateStyle(
                    monoFill,
                    monoActive,
                    radiusPx,
                    lineAlpha,
                    glowAlpha,
                    palette.dark,
                    palette.keyShadowColor,
                    false,
                    palette.configVersion);
        }

        if (view instanceof TextView tv) {
            if (tf != null && tv.getTypeface() != tf) {
                tv.setTypeface(tf);
            }
            // High-contrast light text in dark/OLED mode, deep charcoal ink in light mode.
            // Use dynamic Monet accent for selected/active items and action buttons in dictionary popups.
            boolean highlightAccent = (view.isSelected() || view.isActivated() || view instanceof android.widget.Button)
                    && isDictionaryOrSpellPopup(view, tag);
            int targetColor = highlightAccent
                    ? palette.enterAccent
                    : (palette.dark ? 0xF5FFFFFF : 0xE6000000);
            if (tv.getCurrentTextColor() != targetColor) {
                tv.setTextColor(targetColor);
            }
        }

        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                stylePopupTree(group.getChildAt(i), palette, cfg, tf, density, radiusPx);
            }
        }
    }

    private static boolean isDictionaryOrSpellPopup(View view, String tag) {
        if (view == null) return false;
        String lowerTag = tag != null ? tag.toLowerCase() : "";
        if (lowerTag.contains("spell") || lowerTag.contains("dict")
                || lowerTag.contains("correction") || lowerTag.contains("more_candidates")) {
            return true;
        }
        String cls = view.getClass().getName().toLowerCase();
        return cls.contains("spell") || cls.contains("dict") || cls.contains("correction");
    }
}
