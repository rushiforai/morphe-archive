/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Shared window, inset, animation, and chrome helpers for Locket dark bottom-sheet dialogs.

package me.toidicakhia.extension.locket.ui;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Shared bottom-sheet chrome, window setup, inset handling, and entrance animation.
 */
public final class LocketBottomSheetChrome {

    private LocketBottomSheetChrome() {
    }

    private static int dp(float density, float value) {
        return Math.round(value * density);
    }

    public static void configureWindow(
            Window window,
            View backdrop,
            View sheet,
            int topMarginPx,
            int baseBottomPadPx,
            boolean includeIme
    ) {
        configureWindow(window, backdrop, sheet, topMarginPx, baseBottomPadPx, includeIme, true);
    }

    public static void configureWindow(
            Window window,
            View backdrop,
            View sheet,
            int topMarginPx,
            int baseBottomPadPx,
            boolean includeIme,
            boolean applyLegacy
    ) {
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        if (includeIme) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (backdrop != null && sheet != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ModernInsets.apply(window, backdrop, sheet, topMarginPx, baseBottomPadPx, includeIme);
            } else if (applyLegacy) {
                applyLegacyInsets(backdrop, sheet, topMarginPx, baseBottomPadPx);
            }
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyLegacyInsets(
            View backdrop, View sheet, int topMarginPx, int baseBottomPadPx) {
        backdrop.setOnApplyWindowInsetsListener((view, insets) -> {
            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                flp.topMargin = topMarginPx + insets.getSystemWindowInsetTop();
                sheet.setLayoutParams(flp);
            }
            sheet.setPadding(
                    insets.getSystemWindowInsetLeft(),
                    sheet.getPaddingTop(),
                    insets.getSystemWindowInsetRight(),
                    baseBottomPadPx + insets.getSystemWindowInsetBottom()
            );
            return insets.consumeSystemWindowInsets();
        });
        backdrop.requestApplyInsets();
    }

    public static void animateEntrance(View sheetContainer, float density) {
        if (sheetContainer == null) {
            return;
        }
        sheetContainer.setTranslationY(dp(density, 48));
        sheetContainer.setAlpha(0f);
        sheetContainer.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(190L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public static GradientDrawable buildSheetBackground(
            float density, int bgColor, int strokeColor) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        float r = dp(density, 24);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        bg.setStroke(dp(density, 1), strokeColor);
        return bg;
    }

    public static LinearLayout buildCard(
            Context context, float density, int bgColor, int strokeColor) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(density, 16));
        bg.setStroke(dp(density, 1), strokeColor);
        card.setBackground(bg);
        return card;
    }

    public static View buildGrabber(Context context, float density, int color) {
        View grabber = new View(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(density, 2));
        grabber.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(density, 38), dp(density, 4));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = dp(density, 8);
        grabber.setLayoutParams(lp);
        return grabber;
    }

    public static View buildCloseButton(
            Context context,
            float density,
            int textColor,
            int bgColor,
            String contentDescription,
            Runnable onClose
    ) {
        TextView close = new TextView(context);
        close.setText("\u2715");
        close.setTextColor(textColor);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription(contentDescription);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        close.setBackground(bg);
        close.setLayoutParams(new LinearLayout.LayoutParams(dp(density, 36), dp(density, 36)));
        if (onClose != null) {
            close.setOnClickListener(v -> onClose.run());
        }
        return close;
    }

    @TargetApi(Build.VERSION_CODES.R)
    public static final class ModernInsets {
        private ModernInsets() {
        }

        public static void apply(
                Window window,
                View backdrop,
                View sheet,
                int topMarginPx,
                int baseBottomPadPx,
                boolean includeIme
        ) {
            window.setDecorFitsSystemWindows(false);
            final int types = WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout()
                    | (includeIme ? WindowInsets.Type.ime() : 0);
            backdrop.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(types);
                ViewGroup.LayoutParams lp = sheet.getLayoutParams();
                if (lp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                    flp.topMargin = topMarginPx + bars.top;
                    sheet.setLayoutParams(flp);
                }
                sheet.setPadding(
                        bars.left,
                        sheet.getPaddingTop(),
                        bars.right,
                        baseBottomPadPx + bars.bottom
                );
                return WindowInsets.CONSUMED;
            });
            backdrop.requestApplyInsets();
        }
    }
}
