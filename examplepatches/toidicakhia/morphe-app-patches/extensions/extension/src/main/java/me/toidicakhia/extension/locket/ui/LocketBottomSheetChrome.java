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
// Shared window, inset, animation, gesture, and chrome helpers for Locket dark bottom-sheet dialogs.

package me.toidicakhia.extension.locket.ui;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Shared bottom-sheet chrome, window setup, inset handling, swipe-to-dismiss, and entrance animation. */
public final class LocketBottomSheetChrome {

    public static final int MAX_SHEET_WIDTH_DP = LocketUiKit.SHEET_MAX_WIDTH_DP;
    private static final int DISMISS_DRAG_THRESHOLD_DP = 80;
    private static final int DISMISS_VELOCITY_DP_PER_SEC = 600;
    private static final int DISMISS_MIN_VELOCITY_DRAG_DP = 24;

    private LocketBottomSheetChrome() {
    }

    private static int dp(float density, float value) {
        return LocketUiKit.dp(density, value);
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
        if (sheet != null) {
            applyTabletMaxWidth(sheet);
        }
        if (backdrop != null && sheet != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ModernInsets.apply(window, backdrop, sheet, topMarginPx, baseBottomPadPx, includeIme);
            } else if (applyLegacy) {
                applyLegacyInsets(backdrop, sheet, topMarginPx, baseBottomPadPx);
            }
        }
    }

    /** Caps the sheet width to 640dp and centers it horizontally on tablets and wide screens. */
    public static void applyTabletMaxWidth(View sheet) {
        if (sheet == null || sheet.getResources() == null) {
            return;
        }
        DisplayMetrics dm = sheet.getResources().getDisplayMetrics();
        if (dm == null || dm.widthPixels <= 0) {
            return;
        }
        float density = dm.density > 0f ? dm.density : 1f;
        int maxSheetWidthPx = LocketUiKit.computeSheetMaxWidthPx(dm.widthPixels, density);
        int capPx = Math.round(MAX_SHEET_WIDTH_DP * density);
        ViewGroup.LayoutParams lp = sheet.getLayoutParams();
        if (lp == null) {
            return;
        }
        boolean wide = dm.widthPixels > capPx;
        int desiredWidth = wide ? maxSheetWidthPx : ViewGroup.LayoutParams.MATCH_PARENT;
        boolean changed = lp.width != desiredWidth;
        lp.width = desiredWidth;
        if (lp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
            int desiredGravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            if (flp.gravity != desiredGravity) {
                flp.gravity = desiredGravity;
                changed = true;
            }
        }
        if (changed) {
            sheet.setLayoutParams(lp);
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyLegacyInsets(
            View backdrop, View sheet, int topMarginPx, int baseBottomPadPx) {
        if (backdrop == null || sheet == null) {
            return;
        }
        final int basePadLeft = sheet.getPaddingLeft();
        final int basePadTop = sheet.getPaddingTop();
        final int basePadRight = sheet.getPaddingRight();

        backdrop.setOnApplyWindowInsetsListener((view, insets) -> {
            if (insets == null) {
                return null;
            }
            applyTabletMaxWidth(sheet);
            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                flp.topMargin = topMarginPx + insets.getSystemWindowInsetTop();
                sheet.setLayoutParams(flp);
            }
            sheet.setPadding(
                    basePadLeft + insets.getSystemWindowInsetLeft(),
                    basePadTop,
                    basePadRight + insets.getSystemWindowInsetRight(),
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
        if (!LocketUiKit.areAnimationsEnabled()) {
            sheetContainer.setTranslationY(0f);
            sheetContainer.setAlpha(1f);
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

    public static void animateDismiss(View sheetContainer, float density, Runnable onEnd) {
        if (sheetContainer == null || !LocketUiKit.areAnimationsEnabled()) {
            if (onEnd != null) {
                onEnd.run();
            }
            return;
        }
        float distance = Math.max(dp(density, 64), sheetContainer.getHeight() * 0.35f);
        sheetContainer.animate()
                .translationY(distance)
                .alpha(0f)
                .setDuration(150L)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    if (onEnd != null) {
                        onEnd.run();
                    }
                })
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
        grabber.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(density, 38), dp(density, 4));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = dp(density, 8);
        grabber.setLayoutParams(lp);
        return grabber;
    }

    public interface SwipeDismissGuard {
        /**
         * Invoked after a swipe-down meets the dismiss threshold, before the exit animation runs.
         * Return {@code true} to run the exit animation and invoke {@code onDismiss}, or
         * {@code false} to snap the sheet back to visible/resting position and cancel dismissal.
         */
        boolean canDismissOnSwipe();
    }

    /**
     * Builds a decorative drag grabber inside a touch-friendly container that supports
     * vertical swipe-down-to-dismiss on {@code sheetToDrag}.
     */
    public static View buildGrabber(
            Context context, float density, int color, View sheetToDrag, Runnable onDismiss) {
        return buildGrabber(context, density, color, sheetToDrag, null, onDismiss);
    }

    /**
     * Builds a decorative drag grabber with an optional pre-animate swipe guard.
     */
    public static View buildGrabber(
            Context context,
            float density,
            int color,
            View sheetToDrag,
            SwipeDismissGuard beforeAnimateDismiss,
            Runnable onDismiss) {
        FrameLayout handle = new FrameLayout(context);
        handle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        handle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(density, 24)));

        View bar = new View(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(density, 2));
        bar.setBackground(bg);
        bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                dp(density, 38), dp(density, 4), Gravity.CENTER);
        handle.addView(bar, barLp);

        attachSwipeToDismiss(handle, sheetToDrag, density, beforeAnimateDismiss, onDismiss);
        return handle;
    }

    /**
     * Attaches a vertical swipe-down-to-dismiss gesture to a grabber or header view.
     */
    public static void attachSwipeToDismiss(
            View dragHandle, View sheetToDrag, float density, Runnable onDismiss) {
        attachSwipeToDismiss(dragHandle, sheetToDrag, density, null, onDismiss);
    }

    /**
     * Attaches a vertical swipe-down-to-dismiss gesture with an optional pre-animate guard.
     */
    public static void attachSwipeToDismiss(
            View dragHandle,
            View sheetToDrag,
            float density,
            SwipeDismissGuard beforeAnimateDismiss,
            Runnable onDismiss) {
        if (dragHandle == null || sheetToDrag == null || onDismiss == null) {
            return;
        }
        final float thresholdPx = dp(density, DISMISS_DRAG_THRESHOLD_DP);
        final float minVelocityPx = dp(density, DISMISS_VELOCITY_DP_PER_SEC);
        final float minVelocityDragPx = dp(density, DISMISS_MIN_VELOCITY_DRAG_DP);

        dragHandle.setOnTouchListener(new View.OnTouchListener() {
            private float startRawY;
            private float currentDy;
            private boolean dragging;
            private VelocityTracker velocityTracker;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startRawY = event.getRawY();
                        currentDy = 0f;
                        dragging = false;
                        recycleTracker();
                        velocityTracker = VelocityTracker.obtain();
                        velocityTracker.addMovement(event);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (velocityTracker != null) {
                            velocityTracker.addMovement(event);
                        }
                        float dy = event.getRawY() - startRawY;
                        if (dy > 0f) {
                            dragging = true;
                            currentDy = dy;
                            sheetToDrag.setTranslationY(dy);
                        } else if (dragging) {
                            currentDy = 0f;
                            sheetToDrag.setTranslationY(0f);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        float yVelocity = 0f;
                        if (velocityTracker != null) {
                            velocityTracker.addMovement(event);
                            velocityTracker.computeCurrentVelocity(1000);
                            yVelocity = velocityTracker.getYVelocity();
                            recycleTracker();
                        }
                        boolean shouldDismiss = event.getActionMasked() == MotionEvent.ACTION_UP
                                && shouldDismissForDrag(
                                        currentDy, thresholdPx, yVelocity,
                                        minVelocityPx, minVelocityDragPx);
                        if (shouldDismiss) {
                            boolean allow = beforeAnimateDismiss == null
                                    || beforeAnimateDismiss.canDismissOnSwipe();
                            if (allow) {
                                animateDismiss(sheetToDrag, density, onDismiss);
                            } else {
                                sheetToDrag.animate().cancel();
                                sheetToDrag.setAlpha(1f);
                                sheetToDrag.setTranslationY(0f);
                            }
                        } else if (dragging) {
                            if (LocketUiKit.areAnimationsEnabled()) {
                                sheetToDrag.animate()
                                        .translationY(0f)
                                        .setDuration(150L)
                                        .setInterpolator(new DecelerateInterpolator())
                                        .start();
                            } else {
                                sheetToDrag.setTranslationY(0f);
                            }
                        }
                        dragging = false;
                        currentDy = 0f;
                        return true;
                    default:
                        return false;
                }
            }

            private void recycleTracker() {
                if (velocityTracker != null) {
                    velocityTracker.recycle();
                    velocityTracker = null;
                }
            }
        });
    }

    static boolean shouldDismissForDrag(
            float dyPx,
            float thresholdPx,
            float yVelocityPxPerSec,
            float minVelocityPxPerSec,
            float minVelocityDragPx
    ) {
        return dyPx >= thresholdPx
                || (yVelocityPxPerSec >= minVelocityPxPerSec && dyPx >= minVelocityDragPx);
    }

    public static View buildCloseButton(
            Context context,
            float density,
            int textColor,
            int bgColor,
            String contentDescription,
            Runnable onClose
    ) {
        int touchPx = dp(density, LocketUiKit.TOUCH_TARGET_DP);
        int visualPx = dp(density, 36);
        int iconPx = dp(density, 16);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);

        Drawable touchBg = LocketUiKit.createInsetTouchTarget(circle, visualPx, touchPx);

        ImageView close = new ImageView(context);
        close.setImageDrawable(LocketUiKit.closeDrawable(context, textColor, iconPx));
        close.setScaleType(ImageView.ScaleType.CENTER);
        close.setBackground(touchBg);
        close.setMinimumWidth(touchPx);
        close.setMinimumHeight(touchPx);
        close.setClickable(true);
        close.setFocusable(true);
        close.setContentDescription(contentDescription);
        LocketUiKit.setButtonRole(close);
        close.setLayoutParams(new LinearLayout.LayoutParams(touchPx, touchPx));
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
            final int basePadLeft = sheet.getPaddingLeft();
            final int basePadTop = sheet.getPaddingTop();
            final int basePadRight = sheet.getPaddingRight();

            backdrop.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(types);
                applyTabletMaxWidth(sheet);
                ViewGroup.LayoutParams lp = sheet.getLayoutParams();
                if (lp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                    flp.topMargin = topMarginPx + bars.top;
                    sheet.setLayoutParams(flp);
                }
                sheet.setPadding(
                        basePadLeft + bars.left,
                        basePadTop,
                        basePadRight + bars.right,
                        baseBottomPadPx + bars.bottom
                );
                return WindowInsets.CONSUMED;
            });
            backdrop.requestApplyInsets();
        }
    }
}
