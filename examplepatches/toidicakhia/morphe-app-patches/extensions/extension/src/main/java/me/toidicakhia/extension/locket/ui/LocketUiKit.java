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
// Centralized OLED dark tokens, auto-mirrored vector drawables, accessibility helpers,
// and unified dark modal builders shared across Locket settings, sub-settings, and tools.

package me.toidicakhia.extension.locket.ui;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.LocketFonts;

/**
 * Pure-Android shared UI foundation for Locket dark OLED surfaces.
 */
public final class LocketUiKit {

    // Canonical Locket OLED dark color roles
    public static final int COLOR_BG = 0xFF000000;
    public static final int COLOR_SURFACE = 0xFF141416;
    public static final int COLOR_CARD = 0xFF1C1C1E;
    public static final int COLOR_CARD_ELEVATED = 0xFF2C2C2E;
    public static final int COLOR_STROKE = 0x26FFFFFF;
    public static final int COLOR_DIVIDER = 0x26FFFFFF;
    public static final int COLOR_SCRIM = 0xB3000000;
    public static final int COLOR_RIPPLE = 0x33FFFFFF;

    public static final int COLOR_TEXT_PRIMARY = 0xFFFFFFFF;
    public static final int COLOR_TEXT_SECONDARY = 0xFFA1A1A6;
    public static final int COLOR_TEXT_TERTIARY = 0xFF8E8E93;

    public static final int COLOR_ACCENT = LocketTheme.COLOR_GOLD;
    public static final int COLOR_ACCENT_TINT = 0x26FFB800;
    public static final int COLOR_ACCENT_STROKE = 0x66FFB800;
    public static final int COLOR_ACCENT_TEXT = 0xFF1A1405;

    public static final int COLOR_DANGER = 0xFFFF6961;
    public static final int COLOR_DANGER_TINT = 0x29FF453A;
    public static final int COLOR_DANGER_STROKE = 0x66FF453A;

    public static final int COLOR_SUCCESS = 0xFF32D74B;
    public static final int COLOR_SUCCESS_TINT = 0x2632D74B;
    public static final int COLOR_INFO = 0xFF64D2FF;
    public static final int COLOR_INFO_TINT = 0x2664D2FF;

    public static final int COLOR_SWITCH_OFF_THUMB = 0xFFD1D1D6;
    public static final int COLOR_SWITCH_OFF_TRACK = 0x47FFFFFF;

    // Dimensions
    public static final int TOUCH_TARGET_DP = 48;
    public static final int MODAL_MAX_WIDTH_DP = 480;
    public static final int SHEET_MAX_WIDTH_DP = 640;
    public static final int MODAL_CORNER_RADIUS_DP = 18;
    public static final int BUTTON_CORNER_RADIUS_DP = 12;
    public static final int BUTTON_GAP_DP = 8;

    // Button variants
    public static final int BUTTON_TEXT_SECONDARY = 0;
    public static final int BUTTON_PRIMARY = 1;
    public static final int BUTTON_DANGER = 2;
    public static final int BUTTON_OUTLINED = 3;

    public static final int MAX_CLIPBOARD_CHARS = 64 * 1024;
    private static final String CLIPBOARD_TRUNCATION_MARKER = "\n...[earlier text truncated]...\n";

    private static final int ICON_CHEVRON_END = 2;
    private static final int ICON_CLOSE = 3;
    private static final int ICON_CHECKMARK = 4;
    private static final int ICON_CHEVRON_UP = 6;
    private static final int ICON_CHEVRON_DOWN = 7;

    private static final AtomicBoolean DIALOG_LIFECYCLE_REGISTERED = new AtomicBoolean(false);
    private static final List<TrackedDialog> TRACKED_DIALOGS = new ArrayList<>();
    private static final Application.ActivityLifecycleCallbacks DIALOG_LIFECYCLE_CALLBACKS =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

                @Override
                public void onActivityStarted(Activity activity) {}

                @Override
                public void onActivityResumed(Activity activity) {}

                @Override
                public void onActivityPaused(Activity activity) {}

                @Override
                public void onActivityStopped(Activity activity) {}

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

                @Override
                public void onActivityDestroyed(Activity activity) {
                    dismissTrackedDialogsForActivity(activity);
                }
            };

    private static final class TrackedDialog {
        final WeakReference<Activity> activityRef;
        final WeakReference<Dialog> dialogRef;

        TrackedDialog(Activity activity, Dialog dialog) {
            this.activityRef = new WeakReference<>(activity);
            this.dialogRef = new WeakReference<>(dialog);
        }
    }

    private LocketUiKit() {}

    // ------------------------------------------------------------------
    // Sizing, Lifecycle & Platform Helpers
    // ------------------------------------------------------------------

    public static int dp(Context context, float value) {
        if (context == null) {
            return Math.round(value);
        }
        return dp(context.getResources().getDisplayMetrics().density, value);
    }

    public static int dp(float density, float value) {
        return Math.round(value * (density > 0f ? density : 1f));
    }

    /** Shows a short toast, ignoring failures from a dead or background context. */
    public static void toast(Context ctx, String msg) {
        try {
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
        }
    }

    public static int computeModalWidthPx(int screenWidthPx, float density) {
        float safeDensity = density > 0f ? density : 1f;
        int pctWidth = Math.round(screenWidthPx * 0.86f);
        int maxWidth = Math.round(MODAL_MAX_WIDTH_DP * safeDensity);
        return Math.max(1, Math.min(pctWidth, maxWidth));
    }

    public static int computeSheetMaxWidthPx(int screenWidthPx, float density) {
        float safeDensity = density > 0f ? density : 1f;
        int maxWidth = Math.round(SHEET_MAX_WIDTH_DP * safeDensity);
        return Math.max(1, Math.min(screenWidthPx, maxWidth));
    }

    public static boolean isActivityAlive(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    /** Unwraps nested {@link ContextWrapper} instances to find the hosting {@link Activity}. */
    public static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == null || base == current) {
                break;
            }
            current = base;
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    public static boolean showIfAlive(Activity activity, Dialog dialog) {
        if (!isActivityAlive(activity) || dialog == null) {
            return false;
        }
        try {
            dialog.show();
            trackDialogForLifecycle(activity, dialog);
            return true;
        } catch (WindowManager.BadTokenException ignored) {
            return false;
        }
    }

    /**
     * Tracks a shown {@link Dialog} via {@link WeakReference} so it is automatically dismissed
     * if its host {@link Activity} is destroyed, preventing {@code WindowLeaked} exceptions.
     */
    public static void trackDialogForLifecycle(Activity activity, Dialog dialog) {
        if (activity == null || dialog == null) {
            return;
        }
        Application app;
        try {
            app = activity.getApplication();
        } catch (RuntimeException ignored) {
            app = null;
        }
        trackDialogForLifecycle(activity, app, dialog);
    }

    static void trackDialogForLifecycle(Activity activity, Application application, Dialog dialog) {
        if (activity == null || dialog == null) {
            return;
        }
        if (application != null && DIALOG_LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
            application.registerActivityLifecycleCallbacks(DIALOG_LIFECYCLE_CALLBACKS);
        }
        synchronized (TRACKED_DIALOGS) {
            boolean alreadyTracked = false;
            Iterator<TrackedDialog> it = TRACKED_DIALOGS.iterator();
            while (it.hasNext()) {
                TrackedDialog entry = it.next();
                Activity trackedActivity = entry.activityRef.get();
                Dialog trackedDialog = entry.dialogRef.get();
                if (trackedActivity == null || trackedDialog == null) {
                    it.remove();
                } else if (trackedDialog == dialog && trackedActivity == activity) {
                    alreadyTracked = true;
                }
            }
            if (!alreadyTracked) {
                TRACKED_DIALOGS.add(new TrackedDialog(activity, dialog));
            }
        }
    }

    /**
     * Dismisses all tracked dialogs associated with {@code destroyed} and prunes cleared
     * {@link WeakReference} entries.
     */
    public static void dismissTrackedDialogsForActivity(Activity destroyed) {
        List<Dialog> toDismiss = null;
        synchronized (TRACKED_DIALOGS) {
            Iterator<TrackedDialog> it = TRACKED_DIALOGS.iterator();
            while (it.hasNext()) {
                TrackedDialog entry = it.next();
                Activity trackedActivity = entry.activityRef.get();
                Dialog trackedDialog = entry.dialogRef.get();
                if (trackedActivity == null || trackedDialog == null) {
                    it.remove();
                } else if (destroyed != null && trackedActivity == destroyed) {
                    it.remove();
                    if (toDismiss == null) {
                        toDismiss = new ArrayList<>();
                    }
                    toDismiss.add(trackedDialog);
                }
            }
        }
        if (toDismiss != null) {
            for (Dialog dialog : toDismiss) {
                try {
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    static int getTrackedDialogCountForTest() {
        synchronized (TRACKED_DIALOGS) {
            return TRACKED_DIALOGS.size();
        }
    }

    static void resetDialogLifecycleForTest() {
        synchronized (TRACKED_DIALOGS) {
            TRACKED_DIALOGS.clear();
        }
        DIALOG_LIFECYCLE_REGISTERED.set(false);
    }

    /**
     * Android 13 (API 33)+ shows a system clipboard confirmation sheet automatically;
     * skip manual clipboard Toasts on API 33+ to avoid duplicate feedback.
     */
    public static boolean shouldShowClipboardToast() {
        return shouldShowClipboardToast(Build.VERSION.SDK_INT);
    }

    public static boolean shouldShowClipboardToast(int sdkInt) {
        return sdkInt < 33;
    }

    /** Caps clipboard payloads at 64 KiB to avoid Android's Binder {@code TransactionTooLargeException}. */
    public static String truncateForClipboard(String text) {
        return truncateForClipboard(text, MAX_CLIPBOARD_CHARS);
    }

    public static String truncateForClipboard(String text, int maxChars) {
        if (text == null) {
            return "";
        }
        int limit = Math.max(1, maxChars);
        if (text.length() <= limit) {
            return text;
        }
        if (limit <= CLIPBOARD_TRUNCATION_MARKER.length()) {
            return text.substring(text.length() - limit);
        }
        int tailBudget = limit - CLIPBOARD_TRUNCATION_MARKER.length();
        int tailStart = Math.max(0, text.length() - tailBudget);
        int nextNewline = text.indexOf('\n', tailStart);
        if (nextNewline >= tailStart
                && nextNewline + 1 < text.length()
                && (nextNewline - tailStart) <= Math.min(256, tailBudget / 2)) {
            tailStart = nextNewline + 1;
        }
        return CLIPBOARD_TRUNCATION_MARKER + text.substring(tailStart);
    }

    public static boolean areAnimationsEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return true;
    }

    // ------------------------------------------------------------------
    // WCAG Contrast Math (pure Java, JVM-testable)
    // ------------------------------------------------------------------

    /** Alpha-composites an ARGB foreground over an opaque RGB background. */
    public static int compositeOver(int fgArgb, int opaqueBgRgb) {
        int alpha = (fgArgb >>> 24) & 0xFF;
        if (alpha == 255) {
            return 0xFF000000 | (fgArgb & 0x00FFFFFF);
        }
        if (alpha == 0) {
            return 0xFF000000 | (opaqueBgRgb & 0x00FFFFFF);
        }
        float a = alpha / 255f;
        float invA = 1f - a;
        int r = Math.round(((fgArgb >>> 16) & 0xFF) * a + ((opaqueBgRgb >>> 16) & 0xFF) * invA);
        int g = Math.round(((fgArgb >>> 8) & 0xFF) * a + ((opaqueBgRgb >>> 8) & 0xFF) * invA);
        int b = Math.round((fgArgb & 0xFF) * a + (opaqueBgRgb & 0xFF) * invA);
        return 0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    /** Computes WCAG 2.1 contrast ratio between a foreground and opaque background color. */
    public static double contrastRatio(int fgArgb, int opaqueBgRgb) {
        int resolvedFg = compositeOver(fgArgb, opaqueBgRgb);
        double l1 = relativeLuminance(resolvedFg);
        double l2 = relativeLuminance(0xFF000000 | (opaqueBgRgb & 0x00FFFFFF));
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05d) / (darker + 0.05d);
    }

    private static double relativeLuminance(int rgb) {
        double r = linearizeChannel(((rgb >>> 16) & 0xFF) / 255.0d);
        double g = linearizeChannel(((rgb >>> 8) & 0xFF) / 255.0d);
        double b = linearizeChannel((rgb & 0xFF) / 255.0d);
        return 0.2126d * r + 0.7152d * g + 0.0722d * b;
    }

    private static double linearizeChannel(double srgb) {
        return srgb <= 0.04045d ? srgb / 12.92d : Math.pow((srgb + 0.055d) / 1.055d, 2.4d);
    }

    // ------------------------------------------------------------------
    // Accessibility Role Helpers
    // ------------------------------------------------------------------

    public static void setButtonRole(View view) {
        if (view == null) {
            return;
        }
        view.setFocusable(true);
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
    }

    public static void setHeadingRole(View view) {
        if (view == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setAccessibilityHeading(true);
        }
    }

    public static void setSelectedState(View view, boolean selected) {
        if (view == null) {
            return;
        }
        view.setSelected(selected);
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setCheckable(true);
                info.setChecked(selected);
                info.setSelected(selected);
            }
        });
    }

    // ------------------------------------------------------------------
    // Auto-Mirrored Vector/Canvas Icon Drawables & Touch-Target Wrapper
    // ------------------------------------------------------------------

    public static Drawable chevronEndDrawable(Context context, int color) {
        return new VectorIconDrawable(ICON_CHEVRON_END, color, dp(context, 20), true);
    }

    public static Drawable closeDrawable(Context context, int color) {
        return closeDrawable(context, color, dp(context, 18));
    }

    public static Drawable closeDrawable(Context context, int color, int sizePx) {
        return new VectorIconDrawable(ICON_CLOSE, color, sizePx, false);
    }

    public static Drawable checkmarkDrawable(Context context, int color) {
        return new VectorIconDrawable(ICON_CHECKMARK, color, dp(context, 20), false);
    }

    public static Drawable upDownChevronDrawable(Context context, int color, boolean up) {
        return new VectorIconDrawable(up ? ICON_CHEVRON_UP : ICON_CHEVRON_DOWN, color, dp(context, 20), false);
    }

    /**
     * Wraps a smaller visual drawable (e.g., 36dp circle) inside a 48dp minimum touch-target
     * RippleDrawable with a matching inset oval ripple mask.
     */
    public static Drawable createInsetTouchTarget(Drawable visual, int visualSizePx, int targetSizePx) {
        return createInsetTouchTarget(visual, visualSizePx, targetSizePx, COLOR_RIPPLE, -1);
    }

    /**
     * Wraps a visual drawable inside a touch-target RippleDrawable.
     * Pass {@code cornerRadiusPx < 0} for an oval mask, or {@code >= 0} for a rounded-rect mask.
     */
    public static Drawable createInsetTouchTarget(Drawable visual, int visualSizePx, int targetSizePx,
            int rippleColor, int cornerRadiusPx) {
        int inset = Math.max(0, (targetSizePx - visualSizePx) / 2);
        Drawable content = visual != null ? new InsetDrawable(visual, inset, inset, inset, inset) : null;
        GradientDrawable maskShape = new GradientDrawable();
        if (cornerRadiusPx < 0) {
            maskShape.setShape(GradientDrawable.OVAL);
        } else {
            maskShape.setShape(GradientDrawable.RECTANGLE);
            maskShape.setCornerRadius(cornerRadiusPx);
        }
        maskShape.setColor(Color.WHITE);
        Drawable mask = new InsetDrawable(maskShape, inset, inset, inset, inset);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    public static GradientDrawable roundedRect(int fillColor, int radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(radiusPx);
        return drawable;
    }

    public static GradientDrawable roundedRect(int fillColor, int radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable drawable = roundedRect(fillColor, radiusPx);
        if (strokeWidthPx > 0) {
            drawable.setStroke(strokeWidthPx, strokeColor);
        }
        return drawable;
    }

    public static Drawable rippleBackground(Drawable content, int cornerRadiusPx, int rippleColor) {
        GradientDrawable mask = roundedRect(Color.WHITE, cornerRadiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    // ------------------------------------------------------------------
    // Unified Dark Modal Builders
    // ------------------------------------------------------------------

    public static void styleDarkDialogWindow(Activity activity, Dialog dialog) {
        if (activity == null || dialog == null) {
            return;
        }
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.68f);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        window.setLayout(computeModalWidthPx(dm.widthPixels, dm.density), ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static Dialog createDarkDialog(Activity activity, View bodyContent) {
        return createDarkDialog(activity, bodyContent, true);
    }

    public static Dialog createDarkDialog(Activity activity, View bodyContent, boolean cancelable) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(cancelable);
        dialog.setCancelable(cancelable);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setBackground(
                roundedRect(COLOR_CARD, dp(activity, MODAL_CORNER_RADIUS_DP), dp(activity, 1), COLOR_STROKE));
        scroll.setClipToOutline(true);
        scroll.addView(bodyContent,
                new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialog.setContentView(scroll);
        styleDarkDialogWindow(activity, dialog);
        return dialog;
    }

    public static TextView buildModalButton(Context context, String label, int variant, Runnable onClick) {
        TextView btn = new TextView(context);
        btn.setText(LocketStrings.t(label));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(LocketFonts.brandSemiBold(context));
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setMinimumHeight(dp(context, TOUCH_TARGET_DP));
        btn.setMinimumWidth(dp(context, 64));
        btn.setPaddingRelative(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 12));

        applyButtonVariant(context, btn, variant);
        btn.setClickable(true);
        setButtonRole(btn);
        if (onClick != null) {
            btn.setOnClickListener(v -> onClick.run());
        }
        return btn;
    }

    public static void applyButtonVariant(Context context, TextView button, int variant) {
        int radius = dp(context, BUTTON_CORNER_RADIUS_DP);
        Drawable bgContent;
        switch (variant) {
            case BUTTON_PRIMARY:
                button.setTextColor(COLOR_ACCENT_TEXT);
                bgContent = roundedRect(COLOR_ACCENT, radius);
                break;
            case BUTTON_DANGER:
                button.setTextColor(COLOR_DANGER);
                bgContent = roundedRect(COLOR_DANGER_TINT, radius, dp(context, 1), COLOR_DANGER_STROKE);
                break;
            case BUTTON_OUTLINED:
                button.setTextColor(COLOR_TEXT_PRIMARY);
                bgContent = roundedRect(COLOR_CARD_ELEVATED, radius, dp(context, 1), COLOR_STROKE);
                break;
            case BUTTON_TEXT_SECONDARY:
            default:
                button.setTextColor(COLOR_TEXT_SECONDARY);
                bgContent = null;
                break;
        }
        button.setBackground(rippleBackground(bgContent, radius, COLOR_RIPPLE));
    }

    public static LinearLayout createModalBody(Context context) {
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPaddingRelative(dp(context, 20), dp(context, 22), dp(context, 20), dp(context, 16));
        return body;
    }

    public static TextView createModalTitle(Context context, String titleText) {
        TextView title = new TextView(context);
        title.setText(LocketStrings.t(titleText));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTypeface(LocketFonts.brandBold(context));
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        setHeadingRole(title);
        return title;
    }

    public static TextView createModalSubtitle(Context context, String text) {
        TextView sub = new TextView(context);
        sub.setText(LocketStrings.t(text));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        sub.setTextColor(COLOR_TEXT_SECONDARY);
        sub.setTypeface(LocketFonts.brandRegular(context));
        sub.setLineSpacing(0f, 1.25f);
        sub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return sub;
    }

    public static LinearLayout createActionBar(Context context, View... buttons) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        int gap = dp(context, BUTTON_GAP_DP);
        boolean first = true;
        for (View button : buttons) {
            if (button == null) {
                continue;
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (!first) {
                lp.setMarginStart(gap);
            }
            bar.addView(button, lp);
            first = false;
        }
        return bar;
    }

    // ------------------------------------------------------------------
    // 1. Validated Text Input Dialog
    // ------------------------------------------------------------------

    public interface InputValidator {
        /** Return {@code null} when valid, or a user-facing error message to keep the dialog open. */
        String validate(String input);
    }

    public interface OnTextSaved {
        void onSaved(String validInput);
    }

    public static EditText createTextField(Context context, String hint, String value, int inputType) {
        EditText input = new EditText(context);
        if (inputType != 0) input.setInputType(inputType);
        input.setText(value);
        input.setHint(hint != null ? LocketStrings.t(hint) : null);
        input.setTextColor(COLOR_TEXT_PRIMARY);
        input.setHintTextColor(COLOR_TEXT_SECONDARY);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        input.setTypeface(LocketFonts.brandRegular(context));
        input.setMinimumHeight(dp(context, TOUCH_TARGET_DP));
        int radius = dp(context, 12);
        int stroke = dp(context, 1);
        android.graphics.drawable.StateListDrawable background = new android.graphics.drawable.StateListDrawable();
        background.addState(new int[] {android.R.attr.state_focused},
                roundedRect(COLOR_CARD_ELEVATED, radius, stroke, COLOR_ACCENT));
        background.addState(new int[0], roundedRect(COLOR_CARD_ELEVATED, radius, stroke, COLOR_STROKE));
        input.setBackground(background);
        input.setPaddingRelative(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return input;
    }
    public static Dialog showTextInputDialog(Activity activity, String title, String subtitle, String initialValue,
            String hint, int inputType, InputValidator validator, OnTextSaved onSave) {
        return showTextInputDialog(activity, title, subtitle, initialValue, hint, inputType, "locket.save", validator, onSave);
    }

    public static Dialog showTextInputDialog(Activity activity, String title, String subtitle, String initialValue,
            String hint, int inputType, String positiveLabel, InputValidator validator, OnTextSaved onSave) {
        if (!isActivityAlive(activity)) {
            return null;
        }
        LinearLayout body = createModalBody(activity);
        body.addView(createModalTitle(activity, title));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = createModalSubtitle(activity, subtitle);
            sub.setPaddingRelative(0, dp(activity, 8), 0, 0);
            body.addView(sub);
        }

        int inputRadius = dp(activity, 12);
        int strokePx = dp(activity, 1);
        GradientDrawable normalBg = roundedRect(COLOR_CARD_ELEVATED, inputRadius, strokePx, COLOR_STROKE);
        GradientDrawable errorBg = roundedRect(COLOR_CARD_ELEVATED, inputRadius, strokePx, COLOR_DANGER);

        EditText input = new EditText(activity);
        if (inputType != 0) {
            input.setInputType(inputType);
        }
        input.setText(initialValue != null ? initialValue : "");
        if (initialValue != null && !initialValue.isEmpty()) {
            input.setSelection(initialValue.length());
        }
        if (hint != null) {
            input.setHint(LocketStrings.t(hint));
        }
        input.setTextColor(COLOR_TEXT_PRIMARY);
        input.setHintTextColor(COLOR_TEXT_SECONDARY);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        input.setTypeface(LocketFonts.brandRegular(activity));
        input.setMinimumHeight(dp(activity, TOUCH_TARGET_DP));
        input.setPaddingRelative(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        input.setBackground(normalBg);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);

        LinearLayout.LayoutParams inputLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(activity, 14);
        body.addView(input, inputLp);

        TextView errorView = new TextView(activity);
        errorView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        errorView.setTextColor(COLOR_DANGER);
        errorView.setTypeface(LocketFonts.brandRegular(activity));
        errorView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        errorView.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        errorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errLp.topMargin = dp(activity, 6);
        body.addView(errorView, errLp);

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (errorView.getVisibility() == View.VISIBLE) {
                    errorView.setVisibility(View.GONE);
                    errorView.setText("");
                    input.setBackground(normalBg);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        final Dialog[] dialogRef = new Dialog[1];
        Runnable submit = () -> {
            String text = input.getText() != null ? input.getText().toString() : "";
            if (validator != null) {
                String error = validator.validate(text);
                if (error != null && !error.isEmpty()) {
                    errorView.setText(LocketStrings.t(error));
                    errorView.setVisibility(View.VISIBLE);
                    input.setBackground(errorBg);
                    return;
                }
            }
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
            if (onSave != null) {
                onSave.onSaved(text);
            }
        };

        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_UP)) {
                submit.run();
                return true;
            }
            return false;
        });

        TextView cancelBtn = buildModalButton(activity, "locket.cancel", BUTTON_TEXT_SECONDARY, () -> {
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
        });
        String saveText = (positiveLabel != null && !positiveLabel.isEmpty()) ? positiveLabel : "locket.save";
        TextView saveBtn = buildModalButton(activity, saveText, BUTTON_PRIMARY, submit);

        LinearLayout actionBar = createActionBar(activity, cancelBtn, saveBtn);
        LinearLayout.LayoutParams barLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = dp(activity, 18);
        body.addView(actionBar, barLp);

        Dialog dialog = createDarkDialog(activity, body, true);
        dialogRef[0] = dialog;
        return showIfAlive(activity, dialog) ? dialog : null;
    }

    // ------------------------------------------------------------------
    // 3. Confirmation Dialog (Normal & AA-Compliant Destructive)
    // ------------------------------------------------------------------

    public static Dialog showConfirmDialog(Activity activity, String title, String message, String positiveLabel,
            boolean destructive, Runnable onConfirm) {
        return showConfirmDialog(activity, title, message, positiveLabel, "locket.cancel", destructive, onConfirm);
    }

    public static Dialog showConfirmDialog(Activity activity, String title, String message, String positiveLabel,
            String negativeLabel, boolean destructive, Runnable onConfirm) {
        if (!isActivityAlive(activity)) {
            return null;
        }
        LinearLayout body = createModalBody(activity);
        body.addView(createModalTitle(activity, title));

        if (message != null && !message.isEmpty()) {
            TextView msg = createModalSubtitle(activity, message);
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            msg.setPaddingRelative(0, dp(activity, 10), 0, dp(activity, 20));
            body.addView(msg);
        }

        final Dialog[] dialogRef = new Dialog[1];
        String cancelText = (negativeLabel != null && !negativeLabel.isEmpty()) ? negativeLabel : "locket.cancel";
        TextView cancelBtn = buildModalButton(activity, cancelText, BUTTON_TEXT_SECONDARY, () -> {
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
        });
        String confirmText = (positiveLabel != null && !positiveLabel.isEmpty()) ? positiveLabel : "locket.confirm";
        TextView confirmBtn =
                buildModalButton(activity, confirmText, destructive ? BUTTON_DANGER : BUTTON_PRIMARY, () -> {
                    if (dialogRef[0] != null) {
                        dialogRef[0].dismiss();
                    }
                    if (onConfirm != null) {
                        onConfirm.run();
                    }
                });

        body.addView(createActionBar(activity, cancelBtn, confirmBtn));
        Dialog dialog = createDarkDialog(activity, body, true);
        dialogRef[0] = dialog;
        return showIfAlive(activity, dialog) ? dialog : null;
    }

    // ------------------------------------------------------------------
    // Pure Canvas Vector Icon Drawable (Auto-Mirrored in RTL)
    // ------------------------------------------------------------------

    private static final class VectorIconDrawable extends Drawable {

        private final int iconType;
        private final int intrinsicSizePx;
        private final boolean autoMirror;
        private final Paint paint;
        private final Path path = new Path();
        private int tintColor;

        VectorIconDrawable(int iconType, int color, int intrinsicSizePx, boolean autoMirror) {
            this.iconType = iconType;
            this.tintColor = color;
            this.intrinsicSizePx = Math.max(1, intrinsicSizePx);
            this.autoMirror = autoMirror;
            this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setColor(color);
        }

        @Override
        public boolean isAutoMirrored() {
            return autoMirror;
        }

        @Override
        public boolean onLayoutDirectionChanged(int layoutDirection) {
            if (autoMirror) {
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicSizePx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicSizePx;
        }

        @Override
        public void setTint(int tint) {
            this.tintColor = tint;
            this.paint.setColor(tint);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float size = Math.min(b.width(), b.height());
            float scale = size / 24f;
            float dx = b.left + (b.width() - size) * 0.5f;
            float dy = b.top + (b.height() - size) * 0.5f;

            paint.setStrokeWidth(Math.max(1.5f, 2.0f * scale));
            boolean mirror = autoMirror && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

            canvas.save();
            if (mirror) {
                canvas.scale(-1f, 1f, b.exactCenterX(), b.exactCenterY());
            }
            canvas.translate(dx, dy);

            path.reset();
            switch (iconType) {
                case ICON_CHEVRON_END:
                    path.moveTo(9.5f * scale, 6f * scale);
                    path.lineTo(15.5f * scale, 12f * scale);
                    path.lineTo(9.5f * scale, 18f * scale);
                    canvas.drawPath(path, paint);
                    break;
                case ICON_CLOSE:
                    path.moveTo(6.5f * scale, 6.5f * scale);
                    path.lineTo(17.5f * scale, 17.5f * scale);
                    path.moveTo(17.5f * scale, 6.5f * scale);
                    path.lineTo(6.5f * scale, 17.5f * scale);
                    canvas.drawPath(path, paint);
                    break;
                case ICON_CHECKMARK:
                    path.moveTo(5.5f * scale, 12.5f * scale);
                    path.lineTo(10f * scale, 17f * scale);
                    path.lineTo(18.5f * scale, 7.5f * scale);
                    canvas.drawPath(path, paint);
                    break;
                case ICON_CHEVRON_UP:
                    path.moveTo(6f * scale, 15f * scale);
                    path.lineTo(12f * scale, 9f * scale);
                    path.lineTo(18f * scale, 15f * scale);
                    canvas.drawPath(path, paint);
                    break;
                case ICON_CHEVRON_DOWN:
                    path.moveTo(6f * scale, 9f * scale);
                    path.lineTo(12f * scale, 15f * scale);
                    path.lineTo(18f * scale, 9f * scale);
                    canvas.drawPath(path, paint);
                    break;
                default:
                    break;
            }
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
