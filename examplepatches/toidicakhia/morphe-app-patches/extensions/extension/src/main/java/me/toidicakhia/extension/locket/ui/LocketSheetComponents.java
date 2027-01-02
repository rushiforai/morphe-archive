/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Java / Android API 27+ / Reusable Locket-styled bottom-sheet cards, icon badges, pills, insets, and confirm/choice
// modals

package me.toidicakhia.extension.locket.ui;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Composable Android View factories styled after Locket's dark bottom-sheet design system.
 */
public final class LocketSheetComponents {

    private static final String TAG_CARD_DIVIDER = "lp_card_divider";
    public static final String TAG_SUBGROUP_HEADER = "lp_subgroup_header";
    private static final String TAG_ROW_SUBTITLE = "lp_row_subtitle";

    public enum ToggleMode {
        LIVE("LIVE", "locket.live", LocketTheme.COLOR_LIVE_BG, LocketTheme.COLOR_LIVE_TEXT, false),
        RESTART("RESTART", "locket.restart", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD, true),
        PATCH_TIME("PATCH-TIME", "locket.patch_time", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE_60, false);

        public final String label;
        public final String labelId;
        public final int bgColor;
        public final int textColor;
        public final boolean needsRestart;

        ToggleMode(String label, String labelId, int bgColor, int textColor, boolean needsRestart) {
            this.label = label;
            this.labelId = labelId;
            this.bgColor = bgColor;
            this.textColor = textColor;
            this.needsRestart = needsRestart;
        }

        public String localizedLabel() {
            return LocketStrings.t(labelId);
        }
    }

    public interface ToggleListener {
        void onChanged(boolean checked);
    }

    /** Lifecycle-guarded bottom-sheet modal used by {@link #showConfirmSheet}. */
    private static final class LocketModalSheetDialog extends LocketBaseSheetDialog {
        private final int topGapPx;
        private final int minBottomPadPx;

        LocketModalSheetDialog(Activity activity, LocketTheme theme, View backdropView, View sheetView,
                int topGapPx, int minBottomPadPx) {
            super(activity, theme);
            this.backdropView = backdropView;
            this.sheetContainer = sheetView;
            this.topGapPx = topGapPx;
            this.minBottomPadPx = minBottomPadPx;
            setContentView(backdropView);
        }

        @Override
        protected int getTopInsetGapPx() {
            return topGapPx;
        }

        @Override
        protected int getMinBottomInsetPadPx() {
            return minBottomPadPx;
        }

        @Override
        protected boolean includeImeInsets() {
            return false;
        }

        @Override
        protected float getEntranceOffsetPx() {
            return theme.dp(48);
        }

        @Override
        protected long getEntranceDurationMs() {
            return 180L;
        }
    }

    /**
     * Configures edge-to-edge system bar appearance, display cutout mode, and soft-input mode
     * for a bottom-sheet {@link android.app.Dialog} window across API 27–36.
     */
    public static void applyEdgeToEdgeDialogWindow(Window window, boolean includeIme) {
        if (window == null) {
            return;
        }
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setBackgroundDrawable(new ColorDrawable(LocketTheme.COLOR_BACKDROP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setSoftInputMode(
                    includeIme
                            ? WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                            : WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
            window.setDecorFitsSystemWindows(false);
            window.getDecorView();
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(
                        0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            applyLegacyEdgeToEdgeWindow(window, includeIme);
        }
    }

    /**
     * Animates a bottom sheet smoothly into place, or snaps immediately when system
     * Reduce Motion ({@link ValueAnimator#areAnimatorsEnabled()}) disables animators.
     */
    public static void animateSheetEntrance(View sheet, float offsetPx, long durationMs) {
        if (sheet == null) {
            return;
        }
        sheet.animate().cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            sheet.setTranslationY(0f);
            sheet.setAlpha(1f);
            return;
        }
        sheet.setTranslationY(offsetPx);
        sheet.setAlpha(0f);
        sheet.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(durationMs)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /**
     * Animates a bottom sheet downward to dismiss, or invokes {@code onDismiss} immediately when
     * system Reduce Motion ({@link ValueAnimator#areAnimatorsEnabled()}) disables animators.
     */
    public static void animateSheetDismiss(View sheet, Runnable onDismiss) {
        if (sheet == null) {
            if (onDismiss != null) {
                onDismiss.run();
            }
            return;
        }
        sheet.animate().cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            if (onDismiss != null) {
                onDismiss.run();
            }
            return;
        }
        sheet.animate()
                .translationY(sheet.getHeight())
                .alpha(0f)
                .setDuration(180L)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(onDismiss)
                .start();
    }

    /**
     * Animates a partially dragged bottom sheet back to rest, or snaps immediately when system
     * Reduce Motion ({@link ValueAnimator#areAnimatorsEnabled()}) disables animators.
     */
    public static void animateSheetSnapBack(View sheet) {
        if (sheet == null) {
            return;
        }
        sheet.animate().cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            sheet.setTranslationY(0f);
            sheet.setAlpha(1f);
            return;
        }
        sheet.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(150L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /**
     * Exposes a composite row + {@link LocketToggleView} as a single TalkBack {@link Switch} node.
     * Passing {@code null} or empty {@code contentDescription} lets TalkBack read live child text.
     */
    public static void bindSwitchAccessibility(View row, final LocketToggleView toggle, String contentDescription) {
        if (row == null || toggle == null) {
            return;
        }
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        toggle.setFocusable(false);
        toggle.setClickable(false);
        row.setFocusable(true);
        if (contentDescription != null && !contentDescription.isEmpty()) {
            row.setContentDescription(contentDescription);
        }
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (info != null) {
                    info.setClassName(Switch.class.getName());
                    info.setCheckable(true);
                    info.setChecked(toggle.isChecked());
                }
            }

            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                if (event != null) {
                    event.setClassName(Switch.class.getName());
                    event.setChecked(toggle.isChecked());
                }
            }
        });
    }

    /**
     * Finds the first {@link LocketToggleView} inside a row created by {@link #addToggleRow} or
     * {@link #addOptionToggleRow}.
     */
    public static LocketToggleView findToggleView(View row) {
        if (row instanceof LocketToggleView) {
            return (LocketToggleView) row;
        }
        if (row instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) row;
            for (int i = 0; i < group.getChildCount(); i++) {
                LocketToggleView found = findToggleView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Finds the subtitle {@link TextView} inside a row created by {@link #addToggleRow} or
     * {@link #addOptionToggleRow}.
     */
    public static TextView findSubtitleView(View row) {
        if (row == null) {
            return null;
        }
        View found = row.findViewWithTag(TAG_ROW_SUBTITLE);
        return found instanceof TextView ? (TextView) found : null;
    }

    /**
     * Applies non-doubled systemBar + optional IME insets and responsive tablet/cover-screen
     * sizing to a bottom-sheet root/sheet pair across API 27–36.
     */
    public static void applyBottomSheetWindowInsets(View root, final View sheet, final int baseTopMargin,
            final int baseBottomPadding, final boolean includeIme) {
        if (root == null || sheet == null) {
            return;
        }
        final int padLeft = sheet.getPaddingLeft();
        final int padTop = sheet.getPaddingTop();
        final int padRight = sheet.getPaddingRight();
        applyResponsiveSheetLayout(root, sheet, 0, 0);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int leftInset;
            int topInset;
            int rightInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int mask = WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout()
                        | (includeIme ? WindowInsets.Type.ime() : 0);
                android.graphics.Insets sys = insets.getInsets(mask);
                leftInset = sys.left;
                topInset = sys.top;
                rightInset = sys.right;
                bottomInset = sys.bottom;
            } else {
                leftInset = legacyLeftInset(insets);
                topInset = legacyTopInset(insets);
                rightInset = legacyRightInset(insets);
                bottomInset = includeIme ? legacyBottomInset(insets) : legacyStableBottomInset(insets);
            }
            DisplayMetrics dm = v.getResources().getDisplayMetrics();
            float density = dm.density > 0f ? dm.density : 1f;
            float heightDp = dm.heightPixels / density;
            int effectiveTopMargin = baseTopMargin;
            if (heightDp < 520f && baseTopMargin > 0) {
                effectiveTopMargin = Math.min(baseTopMargin, Math.round(10f * density));
            }
            boolean horizontalMarginsApplied = applyResponsiveSheetLayout(v, sheet, leftInset, rightInset);
            if (baseTopMargin >= 0 && sheet.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) sheet.getLayoutParams();
                mlp.topMargin = topInset + effectiveTopMargin;
                sheet.setLayoutParams(mlp);
            }
            int effPadLeft = horizontalMarginsApplied ? padLeft : (padLeft + leftInset);
            int effPadRight = horizontalMarginsApplied ? padRight : (padRight + rightInset);
            sheet.setPadding(effPadLeft, padTop, effPadRight, Math.max(bottomInset, baseBottomPadding));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return WindowInsets.CONSUMED;
            }
            return consumeLegacySystemInsets(insets);
        });
        root.requestApplyInsets();
    }

    /**
     * Applies responsive width capping on wide displays (>= 600 dp). Returns {@code true} when
     * horizontal safe-area margins were applied directly to the sheet layout params.
     */
    private static boolean applyResponsiveSheetLayout(View hostView, View sheet, int leftInset, int rightInset) {
        if (hostView == null || sheet == null) {
            return false;
        }
        ViewGroup.LayoutParams rawLp = sheet.getLayoutParams();
        if (!(rawLp instanceof FrameLayout.LayoutParams)) {
            return false;
        }
        DisplayMetrics dm = hostView.getResources().getDisplayMetrics();
        float density = dm.density > 0f ? dm.density : 1f;
        float widthDp = dm.widthPixels / density;
        FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawLp;
        if (widthDp >= 600f) {
            int usableWidth = Math.max(0, dm.widthPixels - leftInset - rightInset);
            int cappedWidth = Math.min(usableWidth, Math.round(560f * density));
            int targetGravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            if (flp.width != cappedWidth
                    || flp.gravity != targetGravity
                    || flp.leftMargin != leftInset
                    || flp.rightMargin != rightInset) {
                flp.width = cappedWidth;
                flp.gravity = targetGravity;
                flp.leftMargin = leftInset;
                flp.rightMargin = rightInset;
                sheet.setLayoutParams(flp);
            }
            return true;
        }
        if (flp.width > 0 || flp.leftMargin != 0 || flp.rightMargin != 0) {
            flp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            flp.gravity = Gravity.BOTTOM;
            flp.leftMargin = 0;
            flp.rightMargin = 0;
            sheet.setLayoutParams(flp);
        }
        return false;
    }

    /**
     * Configures edge-to-edge system bar appearance, display cutout mode, and non-doubled
     * systemBar + optional IME insets for any Locket bottom-sheet {@link android.app.Dialog}
     * across API 27–36.
     */
    public static void applyBottomSheetWindowInsets(Window window, View backdrop, final View sheet, final int topGapPx,
            final int minBottomPadPx, final boolean includeIme) {
        applyEdgeToEdgeDialogWindow(window, includeIme);
        applyBottomSheetWindowInsets(backdrop, sheet, topGapPx, minBottomPadPx, includeIme);
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacyEdgeToEdgeWindow(Window window, boolean includeIme) {
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        View decorView = window.getDecorView();
        if (decorView != null) {
            decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        window.setStatusBarColor(0x00000000);
        window.setNavigationBarColor(0x00000000);
        window.setSoftInputMode(
                includeIme
                        ? WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        : WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
    }

    @SuppressWarnings("deprecation")
    private static int legacyLeftInset(WindowInsets insets) {
        int sys = insets.getSystemWindowInsetLeft();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && insets.getDisplayCutout() != null) {
            return Math.max(sys, insets.getDisplayCutout().getSafeInsetLeft());
        }
        return sys;
    }

    @SuppressWarnings("deprecation")
    private static int legacyRightInset(WindowInsets insets) {
        int sys = insets.getSystemWindowInsetRight();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && insets.getDisplayCutout() != null) {
            return Math.max(sys, insets.getDisplayCutout().getSafeInsetRight());
        }
        return sys;
    }

    @SuppressWarnings("deprecation")
    private static int legacyTopInset(WindowInsets insets) {
        int sys = insets.getSystemWindowInsetTop();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && insets.getDisplayCutout() != null) {
            return Math.max(sys, insets.getDisplayCutout().getSafeInsetTop());
        }
        return sys;
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    @SuppressWarnings("deprecation")
    private static int legacyStableBottomInset(WindowInsets insets) {
        return insets.getStableInsetBottom();
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets consumeLegacySystemInsets(WindowInsets insets) {
        return insets.consumeSystemWindowInsets();
    }

    /** Manages a collapsible nested sub-options tray and its live summary trigger beneath a feature row. */
    public static final class OptionGroupViews {
        public final View summaryTrigger;
        public final TextView summaryLabel;
        public final ImageView chevronIcon;
        public final LinearLayout trayContainer;
        private final LocketTheme theme;
        private boolean userExpanded;
        private boolean searchForced;
        private boolean expanded;
        private boolean active = true;
        private boolean groupVisible = true;
        private Runnable lazyContentBuilder;
        private boolean contentInflated = true;
        private String currentSummary;
        private final boolean inline;

        public OptionGroupViews(LocketTheme theme, View summaryTrigger, TextView summaryLabel, ImageView chevronIcon,
                LinearLayout trayContainer, String initialSummary, boolean inline) {
            this.inline = inline;
            this.theme = theme;
            this.summaryTrigger = summaryTrigger;
            this.summaryLabel = summaryLabel;
            this.chevronIcon = chevronIcon;
            this.trayContainer = trayContainer;
            this.currentSummary = initialSummary != null ? initialSummary : "";
            summaryLabel.setText(LocketStrings.t(this.currentSummary));
            updateTriggerContentDescription();
        }

        public void setLazyContentBuilder(Runnable builder) {
            this.lazyContentBuilder = builder;
            this.contentInflated = (builder == null);
        }

        public boolean isContentInflated() {
            return contentInflated;
        }

        public void ensureContentInflated() {
            if (contentInflated) {
                return;
            }
            contentInflated = true;
            Runnable builder = lazyContentBuilder;
            lazyContentBuilder = null;
            if (builder != null) {
                builder.run();
                setEnabledRecursive(trayContainer, active);
            }
        }

        private void updateTriggerContentDescription() {
            if (summaryTrigger != null) {
                String localizedSummary = LocketStrings.t(currentSummary);
                String state = LocketStrings.t(expanded ? "locket.expanded" : "locket.collapsed");
                summaryTrigger.setContentDescription(
                        inline ? LocketStrings.t("locket.inline_summary_state", localizedSummary, state)
                                : LocketStrings.t("locket.options_s_s", localizedSummary, state));
            }
        }

        public void toggleExpanded() {
            if (!active) {
                return;
            }
            if (searchForced) {
                searchForced = false;
                userExpanded = !expanded;
            } else {
                userExpanded = !userExpanded;
            }
            applyExpansionState(true);
        }

        public void setSearchExpanded(boolean forceOpen) {
            if (this.searchForced == forceOpen) {
                if (groupVisible) {
                    applyExpansionState(false);
                }
                return;
            }
            this.searchForced = forceOpen;
            if (groupVisible) {
                applyExpansionState(false);
            }
        }

        public void setGroupVisible(boolean visible) {
            this.groupVisible = visible;
            if (!visible) {
                summaryTrigger.setVisibility(View.GONE);
                trayContainer.animate().cancel();
                trayContainer.setVisibility(View.GONE);
                return;
            }
            summaryTrigger.setVisibility(View.VISIBLE);
            applyExpansionState(false);
        }

        private void applyExpansionState(boolean animate) {
            boolean target = searchForced || (userExpanded && active);
            float targetTrayAlpha = active ? 1f : 0.45f;
            boolean alreadyMatches = expanded == target
                    && (target
                            ? trayContainer.getVisibility() == View.VISIBLE
                            : trayContainer.getVisibility() == View.GONE);
            if (alreadyMatches) {
                if (target) {
                    trayContainer.setAlpha(targetTrayAlpha);
                }
                return;
            }
            expanded = target;
            if (expanded) {
                ensureContentInflated();
            }
            updateTriggerContentDescription();

            LinearLayout.LayoutParams triggerLp = (LinearLayout.LayoutParams) summaryTrigger.getLayoutParams();
            triggerLp.bottomMargin = inline ? 0 : theme.dp(expanded ? 6 : 12);
            summaryTrigger.setLayoutParams(triggerLp);

            boolean runAnim = animate && ValueAnimator.areAnimatorsEnabled();
            if (chevronIcon != null) {
                float targetRot = expanded ? 180f : 0f;
                if (runAnim) {
                    chevronIcon
                            .animate()
                            .rotation(targetRot)
                            .setDuration(180L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                } else {
                    chevronIcon.animate().cancel();
                    chevronIcon.setRotation(targetRot);
                }
            }

            if (expanded) {
                trayContainer.setVisibility(View.VISIBLE);
                if (runAnim) {
                    trayContainer.setAlpha(0f);
                    trayContainer
                            .animate()
                            .alpha(targetTrayAlpha)
                            .setDuration(160L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                } else {
                    trayContainer.animate().cancel();
                    trayContainer.setAlpha(targetTrayAlpha);
                }
            } else {
                trayContainer.animate().cancel();
                trayContainer.setVisibility(View.GONE);
            }
        }

        public void setActive(boolean isActive) {
            this.active = isActive;
            if (!isActive && userExpanded) {
                userExpanded = false;
            }
            summaryTrigger.setEnabled(isActive);
            summaryTrigger.setClickable(isActive);
            summaryTrigger.setAlpha(isActive ? 1.0f : 0.45f);
            setEnabledRecursive(trayContainer, isActive);
            if (groupVisible) {
                applyExpansionState(false);
            }
        }

        public void refreshSummary(String text) {
            this.currentSummary = text != null ? text : "";
            summaryLabel.setText(LocketStrings.t(this.currentSummary));
            updateTriggerContentDescription();
        }

        private static void setEnabledRecursive(View view, boolean enabled) {
            view.setEnabled(enabled);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    setEnabledRecursive(group.getChildAt(i), enabled);
                }
            }
        }
    }

    private final LocketTheme theme;

    public LocketSheetComponents(LocketTheme theme) {
        this.theme = theme;
    }

    /**
     * Shows a dark Locket-styled confirmation sheet replacing stock Android {@code AlertDialog}s.
     */
    public void showConfirmSheet(Activity activity, String titleText, String messageText, String confirmLabel,
            boolean dangerConfirm, String cancelLabel, Runnable onConfirm) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);

        View grabber = buildGrabber();
        sheet.addView(grabber);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout scrollBody = new LinearLayout(activity);
        scrollBody.setOrientation(LinearLayout.VERTICAL);
        scrollBody.setPadding(theme.dp(18), theme.dp(8), theme.dp(18), 0);

        LinearLayout card = buildCard();
        card.setPadding(theme.dp(18), theme.dp(16), theme.dp(18), theme.dp(16));

        TextView titleView = new TextView(activity);
        titleView.setText(LocketStrings.t(titleText));
        titleView.setTextColor(LocketTheme.COLOR_WHITE);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        titleView.setTypeface(theme.fontBold);
        card.addView(titleView);

        if (messageText != null && !messageText.isEmpty()) {
            TextView msgView = new TextView(activity);
            msgView.setText(LocketStrings.t(messageText));
            msgView.setTextColor(LocketTheme.COLOR_WHITE_60);
            msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            msgView.setTypeface(theme.fontMedium);
            msgView.setLineSpacing(theme.dp(2), 1.0f);
            LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            msgLp.topMargin = theme.dp(8);
            msgView.setLayoutParams(msgLp);
            card.addView(msgView);
        }
        scrollBody.addView(card);
        scroll.addView(scrollBody);
        sheet.addView(scroll);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnRowLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.setMargins(theme.dp(18), theme.dp(14), theme.dp(18), theme.dp(22));
        btnRow.setLayoutParams(btnRowLp);

        final LocketModalSheetDialog[] dialogRef = new LocketModalSheetDialog[1];

        TextView cancelBtn = new TextView(activity);
        cancelBtn.setText(LocketStrings.t(cancelLabel != null ? cancelLabel : "locket.cancel"));
        cancelBtn.setTextColor(LocketTheme.COLOR_WHITE);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        cancelBtn.setTypeface(theme.fontBold);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setMinimumHeight(theme.dp(48));
        cancelBtn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(LocketTheme.COLOR_CARD_BG);
        cancelBg.setCornerRadius(theme.dp(14));
        cancelBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        cancelBtn.setBackground(cancelBg);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cancelLp.rightMargin = theme.dp(10);
        cancelBtn.setLayoutParams(cancelLp);
        cancelBtn.setOnClickListener(v -> {
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
        });
        btnRow.addView(cancelBtn);

        TextView confirmBtn = new TextView(activity);
        confirmBtn.setText(LocketStrings.t(confirmLabel));
        confirmBtn.setTextColor(dangerConfirm ? LocketTheme.COLOR_WHITE : LocketTheme.COLOR_SHEET_BG);
        confirmBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        confirmBtn.setTypeface(theme.fontBold);
        confirmBtn.setGravity(Gravity.CENTER);
        confirmBtn.setMinimumHeight(theme.dp(48));
        confirmBtn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable confirmBg = new GradientDrawable();
        confirmBg.setColor(dangerConfirm ? LocketTheme.COLOR_DANGER : LocketTheme.COLOR_GOLD);
        confirmBg.setCornerRadius(theme.dp(14));
        confirmBtn.setBackground(confirmBg);
        confirmBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        confirmBtn.setOnClickListener(v -> {
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
            if (onConfirm != null) {
                onConfirm.run();
            }
        });
        btnRow.addView(confirmBtn);

        sheet.addView(btnRow);
        backdrop.addView(sheet);

        final LocketModalSheetDialog dialog =
                new LocketModalSheetDialog(activity, theme, backdrop, sheet, theme.dp(48), 0);
        dialogRef[0] = dialog;
        dialog.attachSwipeToDismiss(grabber);
        backdrop.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public View buildGrabber() {
        FrameLayout wrapper = new FrameLayout(theme.context);
        wrapper.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        wrapper.setPadding(0, theme.dp(10), 0, theme.dp(4));
        View pill = new View(theme.context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_WHITE_20);
        bg.setCornerRadius(theme.dp(3));
        pill.setBackground(bg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(theme.dp(38), theme.dp(5));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        pill.setLayoutParams(lp);
        wrapper.addView(pill);
        return wrapper;
    }

    /**
     * Builds a >= 48x48 dp clickable close button with a centered circular close icon badge,
     * circular ripple, and TalkBack content description.
     */
    public View buildCloseButton(String contentDescription, Runnable onClick) {
        return buildIconTouchButton("ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(34),
                theme.dp(16),
                LocketStrings.t(contentDescription != null && !contentDescription.isEmpty() ? contentDescription : "locket.close"), onClick);
    }

    /**
     * Builds a >= 48x48 dp touch-safe container wrapping a centered circular icon badge with a
     * ripple, button role, and TalkBack content description.
     */
    public View buildIconTouchButton(String drawableName, int tintColor, int bgColor, int visualSizePx, int iconSizePx,
            String contentDescription, Runnable onClick) {
        int touchSize = Math.max(theme.dp(48), visualSizePx);
        FrameLayout container = new FrameLayout(theme.context);
        container.setLayoutParams(new LinearLayout.LayoutParams(touchSize, touchSize));
        container.setBackground(theme.buildCircularRipple());
        container.setClickable(true);
        container.setFocusable(true);
        container.setContentDescription(contentDescription != null ? contentDescription : "");
        container.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (info != null) {
                    info.setClassName(Button.class.getName());
                }
            }
        });
        if (onClick != null) {
            container.setOnClickListener(v -> onClick.run());
        }

        View badge = buildIconBadge(drawableName, tintColor, bgColor, visualSizePx, iconSizePx);
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(visualSizePx, visualSizePx, Gravity.CENTER);
        badge.setLayoutParams(badgeLp);
        container.addView(badge);
        return container;
    }

    public LinearLayout buildCard() {
        LinearLayout card = new LinearLayout(theme.context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(theme.buildCardBackground());
        return card;
    }

    public TextView addSection(LinearLayout parent, String titleText, LinearLayout card) {
        TextView label = new TextView(theme.context);
        label.setText(LocketStrings.t(titleText));
        label.setTextColor(LocketTheme.COLOR_WHITE_50);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(theme.fontBold);
        label.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        lp.leftMargin = theme.dp(8);
        label.setLayoutParams(lp);
        parent.addView(label);
        parent.addView(card);
        return label;
    }

    /**
     * Adds a subtle uppercase muted sub-group header label inside a card (e.g. for grouped TOOLS).
     */
    public TextView addSubGroupHeader(LinearLayout card, String label) {
        if (card.getChildCount() > 0) {
            View divider = new View(theme.context);
            divider.setTag(TAG_CARD_DIVIDER);
            divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            dlp.leftMargin = theme.dp(16);
            dlp.rightMargin = theme.dp(16);
            divider.setLayoutParams(dlp);
            card.addView(divider);
        }
        TextView header = new TextView(theme.context);
        header.setTag(TAG_SUBGROUP_HEADER);
        header.setText(LocketStrings.t(label));
        header.setTextColor(LocketTheme.COLOR_WHITE_50);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        header.setTypeface(theme.fontBold);
        header.setLetterSpacing(0.08f);
        header.setAllCaps(true);
        header.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(4));
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(header);
        return header;
    }

    /**
     * Synchronizes hairline divider visibility inside a filtered {@code card} so dividers appear
     * strictly between visible content rows (never at the top, bottom, doubled, or immediately
     * after a visible {@link #TAG_SUBGROUP_HEADER}). Returns {@code true} if the card has at least
     * one visible non-divider, non-subgroup-header content child.
     */
    public boolean syncCardDividers(LinearLayout card) {
        if (card == null) {
            return false;
        }
        int count = card.getChildCount();
        boolean[] hasVisibleBelow = new boolean[count];
        boolean seenBelow = false;
        for (int i = count - 1; i >= 0; i--) {
            hasVisibleBelow[i] = seenBelow;
            View child = card.getChildAt(i);
            Object tag = child.getTag();
            if (!TAG_CARD_DIVIDER.equals(tag)
                    && !TAG_SUBGROUP_HEADER.equals(tag)
                    && child.getVisibility() == View.VISIBLE) {
                seenBelow = true;
            }
        }
        boolean seenAbove = false;
        boolean anyVisible = false;
        boolean prevVisibleWasSubGroupHeader = false;
        boolean lastVisibleWasDivider = false;
        for (int i = 0; i < count; i++) {
            View child = card.getChildAt(i);
            Object tag = child.getTag();
            if (TAG_CARD_DIVIDER.equals(tag)) {
                boolean show =
                        seenAbove && hasVisibleBelow[i] && !prevVisibleWasSubGroupHeader && !lastVisibleWasDivider;
                child.setVisibility(show ? View.VISIBLE : View.GONE);
                if (show) {
                    lastVisibleWasDivider = true;
                }
            } else if (TAG_SUBGROUP_HEADER.equals(tag)) {
                if (child.getVisibility() == View.VISIBLE) {
                    prevVisibleWasSubGroupHeader = true;
                    lastVisibleWasDivider = false;
                }
            } else if (child.getVisibility() == View.VISIBLE) {
                seenAbove = true;
                anyVisible = true;
                prevVisibleWasSubGroupHeader = false;
                lastVisibleWasDivider = false;
            }
        }
        return anyVisible;
    }

    public View buildIconBadge(String drawableName, int tintColor, int bgColor, int containerSize, int iconSize) {
        FrameLayout badge = new FrameLayout(theme.context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        badge.setBackground(circle);
        badge.setLayoutParams(new LinearLayout.LayoutParams(containerSize, containerSize));

        Drawable drawable = resolveIconDrawable(drawableName, tintColor);
        if (drawable == null) {
            drawable = LocketIcons.create("ic_sparkle", theme.density(), tintColor);
        }
        if (drawable != null) {
            ImageView iv = new ImageView(theme.context);
            iv.setImageDrawable(drawable);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(iconSize, iconSize);
            ivLp.gravity = Gravity.CENTER;
            iv.setLayoutParams(ivLp);
            badge.addView(iv);
        }
        return badge;
    }

    public View buildCustomIconBadge(Drawable iconDrawable, int bgColor, int containerSize, int iconSize) {
        FrameLayout badge = new FrameLayout(theme.context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        badge.setBackground(circle);
        badge.setLayoutParams(new LinearLayout.LayoutParams(containerSize, containerSize));

        if (iconDrawable != null) {
            ImageView iv = new ImageView(theme.context);
            iv.setImageDrawable(iconDrawable);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(iconSize, iconSize);
            ivLp.gravity = Gravity.CENTER;
            iv.setLayoutParams(ivLp);
            badge.addView(iv);
        }
        return badge;
    }

    public TextView buildPill(String text, int bgColor, int textColor) {
        TextView pill = new TextView(theme.context);
        pill.setText(LocketStrings.t(text));
        pill.setTextColor(textColor);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        pill.setTypeface(theme.fontBold);
        pill.setLetterSpacing(0.05f);
        pill.setPadding(theme.dp(7), theme.dp(2), theme.dp(7), theme.dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(8));
        pill.setBackground(bg);
        return pill;
    }

    public View addToggleRow(LinearLayout card, String iconName, int iconTint, int iconBg, String titleText,
            String subtitleText, ToggleMode mode, boolean initialChecked,
            ToggleListener listener, Runnable onRestartRequired) {
        addDivider(card);
        String displayTitle = LocketStrings.t(titleText);
        String displaySubtitle = LocketStrings.t(subtitleText);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        if (listener != null) {
            row.setBackground(theme.buildRowRipple());
        }

        View badge = buildIconBadge(iconName, iconTint, iconBg, theme.dp(36), theme.dp(18));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        LinearLayout titleRow = new LinearLayout(theme.context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(theme.context);
        title.setText(displayTitle);
        title.setTextColor(listener == null ? LocketTheme.COLOR_WHITE_60 : LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(title);

        if (mode != null) {
            TextView modePill = buildPill(mode.localizedLabel(), mode.bgColor, mode.textColor);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.leftMargin = theme.dp(8);
            modePill.setLayoutParams(pillLp);
            titleRow.addView(modePill);
        }
        textCol.addView(titleRow);

        TextView subtitle = new TextView(theme.context);
        subtitle.setTag(TAG_ROW_SUBTITLE);
        subtitle.setText(displaySubtitle);
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        String modeLabel = mode != null ? mode.localizedLabel() : null;
        String rowDesc = buildToggleRowDescription(displayTitle, modeLabel, displaySubtitle);
        if (listener == null) {
            TextView activePill = buildPill("locket.active", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE_60);
            row.addView(activePill);
            row.setContentDescription(rowDesc + ", " + LocketStrings.t("locket.active_2"));
        } else {
            final LocketToggleView toggle = new LocketToggleView(theme.context, initialChecked);
            toggle.setOnToggleListener(isChecked -> {
                notifyToggle(listener, isChecked);
                if (mode != null && mode.needsRestart && onRestartRequired != null) {
                    onRestartRequired.run();
                }
            });
            bindSwitchAccessibility(row, toggle, rowDesc);
            row.setOnClickListener(v -> toggle.toggle());
            row.addView(toggle);
        }
        card.addView(row);
        return row;
    }

    /** A switch whose live refresh throws must not take the host app down with it. */
    private void notifyToggle(ToggleListener listener, boolean checked) {
        try {
            listener.onChanged(checked);
        } catch (RuntimeException error) {
            LocketLogger.w("LocketSheetComponents", "Settings switch failed", error);
            LocketUiKit.toast(theme.context, LocketStrings.t("locket.action_failed"));
        }
    }

    private static String buildToggleRowDescription(String title, String modeLabel, String subtitle) {
        StringBuilder sb = new StringBuilder();
        if (title != null) {
            sb.append(title);
        }
        if (modeLabel != null && !modeLabel.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(modeLabel);
        }
        if (subtitle != null && !subtitle.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(". ");
            }
            sb.append(subtitle);
        }
        return sb.toString();
    }

    public TextView addActionRow(LinearLayout card, String iconName, int iconTint, int iconBg, String titleText,
            String subtitleText, int titleColor, Runnable action) {
        addDivider(card);
        String displayTitle = LocketStrings.t(titleText);
        String displaySubtitle = LocketStrings.t(subtitleText);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        if (action != null) {
            row.setOnClickListener(v -> action.run());
        }

        View badge = buildIconBadge(iconName, iconTint, iconBg, theme.dp(36), theme.dp(18));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(theme.context);
        title.setText(displayTitle);
        title.setTextColor(titleColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        TextView subtitle = new TextView(theme.context);
        subtitle.setTag(TAG_ROW_SUBTITLE);
        subtitle.setText(displaySubtitle);
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);
        card.addView(row);
        return subtitle;
    }

    /**
     * Adds a featured main-author spotlight hero nested inside {@code card}, pairing a gold-ringed
     * monogram emblem, author name + role pill, repository metadata, and two equal-weight action
     * pills (primary gold CTA + secondary recessed CTA).
     */
    public View addAuthorSpotlightCard(LinearLayout card, String monogram, String authorName, String roleBadgeText,
            String roleSubtitle, String metaLine, Drawable primaryIcon, String primaryLabel, Runnable primaryClick,
            Runnable primaryLongClick, Drawable secondaryIcon, String secondaryLabel,
            Runnable secondaryClick, Runnable secondaryLongClick) {
        LinearLayout hero = new LinearLayout(theme.context);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(theme.buildAuthorHeroBackground());
        hero.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(12));
        LinearLayout.LayoutParams heroLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.setMargins(theme.dp(10), theme.dp(10), theme.dp(10), theme.dp(4));
        hero.setLayoutParams(heroLp);

        LinearLayout headerRow = new LinearLayout(theme.context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout emblem = new FrameLayout(theme.context);
        emblem.setBackground(theme.buildAuthorRingBackground());
        emblem.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams emblemLp = new LinearLayout.LayoutParams(theme.dp(48), theme.dp(48));
        emblemLp.rightMargin = theme.dp(12);
        emblem.setLayoutParams(emblemLp);

        TextView monoView = new TextView(theme.context);
        monoView.setText(monogram);
        monoView.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        monoView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        monoView.setTypeface(theme.fontBold);
        monoView.setGravity(Gravity.CENTER);
        monoView.setLayoutParams(
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        emblem.addView(monoView);
        headerRow.addView(emblem);

        LinearLayout idCol = new LinearLayout(theme.context);
        idCol.setOrientation(LinearLayout.VERTICAL);
        idCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout nameRow = new LinearLayout(theme.context);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView nameTv = new TextView(theme.context);
        nameTv.setText(authorName);
        nameTv.setTextColor(LocketTheme.COLOR_WHITE);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        nameTv.setTypeface(theme.fontBold);
        nameTv.setSingleLine(true);
        nameTv.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nameLp.rightMargin = theme.dp(8);
        nameTv.setLayoutParams(nameLp);
        nameRow.addView(nameTv);

        if (roleBadgeText != null && !roleBadgeText.isEmpty()) {
            TextView rolePill = new TextView(theme.context);
            rolePill.setText(LocketStrings.t(roleBadgeText));
            rolePill.setTextColor(LocketTheme.COLOR_GOLD);
            rolePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            rolePill.setTypeface(theme.fontBold);
            rolePill.setLetterSpacing(0.06f);
            rolePill.setSingleLine(true);
            rolePill.setPadding(theme.dp(7), theme.dp(2), theme.dp(7), theme.dp(2));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(LocketTheme.COLOR_GOLD_TINT);
            pillBg.setCornerRadius(theme.dp(8));
            pillBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
            rolePill.setBackground(pillBg);
            nameRow.addView(rolePill);
        }
        idCol.addView(nameRow);

        TextView roleTv = new TextView(theme.context);
        roleTv.setText(LocketStrings.t(roleSubtitle));
        roleTv.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        roleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        roleTv.setTypeface(theme.fontSemibold);
        roleTv.setPadding(0, theme.dp(2), 0, 0);
        idCol.addView(roleTv);

        TextView metaTv = new TextView(theme.context);
        metaTv.setText(LocketStrings.t(metaLine));
        metaTv.setTextColor(LocketTheme.COLOR_WHITE_50);
        metaTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        metaTv.setTypeface(theme.fontMedium);
        metaTv.setPadding(0, theme.dp(2), 0, 0);
        metaTv.setSingleLine(true);
        metaTv.setEllipsize(TextUtils.TruncateAt.END);
        idCol.addView(metaTv);

        headerRow.addView(idCol);
        hero.addView(headerRow);

        LinearLayout actionsRow = new LinearLayout(theme.context);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionsLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = theme.dp(12);
        actionsRow.setLayoutParams(actionsLp);

        Drawable resolvedPrimaryIcon = primaryIcon != null
                ? primaryIcon
                : LocketIcons.buildGitHubDrawable(theme.density(), LocketTheme.COLOR_GOLD);
        View primaryBtn =
                buildAuthorActionPill(resolvedPrimaryIcon, primaryLabel, true, primaryClick, primaryLongClick);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pLp.rightMargin = theme.dp(8);
        primaryBtn.setLayoutParams(pLp);
        actionsRow.addView(primaryBtn);

        Drawable resolvedSecondaryIcon = secondaryIcon != null
                ? secondaryIcon
                : LocketIcons.buildDiscordDrawable(theme.density(), LocketTheme.COLOR_WHITE);
        View secondaryBtn =
                buildAuthorActionPill(resolvedSecondaryIcon, secondaryLabel, false, secondaryClick, secondaryLongClick);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        secondaryBtn.setLayoutParams(sLp);
        actionsRow.addView(secondaryBtn);

        hero.addView(actionsRow);
        card.addView(hero);
        return hero;
    }

    private View buildAuthorActionPill(Drawable iconDrawable, String labelText, boolean primaryGold,
            Runnable onClick, Runnable onLongClick) {
        LinearLayout pill = new LinearLayout(theme.context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setMinimumHeight(theme.dp(48));
        pill.setPadding(theme.dp(10), theme.dp(10), theme.dp(10), theme.dp(10));
        pill.setBackground(theme.buildCreditPillBackground(primaryGold));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setContentDescription(LocketStrings.t(labelText));
        if (onClick != null) {
            pill.setOnClickListener(v -> onClick.run());
        }
        if (onLongClick != null) {
            pill.setOnLongClickListener(v -> {
                performSafeHaptic(v, HapticFeedbackConstants.LONG_PRESS);
                onLongClick.run();
                return true;
            });
        }

        if (iconDrawable != null) {
            ImageView iv = new ImageView(theme.context);
            iv.setImageDrawable(iconDrawable);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
            ivLp.rightMargin = theme.dp(7);
            iv.setLayoutParams(ivLp);
            pill.addView(iv);
        }

        TextView tv = new TextView(theme.context);
        tv.setText(LocketStrings.t(labelText));
        tv.setTextColor(primaryGold ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, primaryGold ? 13f : 12.5f);
        tv.setTypeface(theme.fontSemibold);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(tv);

        return pill;
    }

    /**
     * Adds a quieter, compact secondary attribution row visually subordinated beneath the
     * {@link #addAuthorSpotlightCard} hero while keeping a full 48 dp touch target.
     */
    public View addCompactCreditRow(LinearLayout card, Drawable badgeDrawable, String titleText, String subtitleText,
            String trailingIconName, Runnable onClick, Runnable onLongClick) {
        addDivider(card);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        row.setBackground(theme.buildRowRipple());
        if (onClick != null) {
            row.setOnClickListener(v -> onClick.run());
        }
        if (onLongClick != null) {
            row.setOnLongClickListener(v -> {
                performSafeHaptic(v, HapticFeedbackConstants.LONG_PRESS);
                onLongClick.run();
                return true;
            });
        }

        Drawable resolvedBadge = badgeDrawable != null
                ? badgeDrawable
                : LocketIcons.buildGitHubDrawable(theme.density(), LocketTheme.COLOR_WHITE_60);
        View badge = buildCustomIconBadge(resolvedBadge, LocketTheme.COLOR_WHITE_06, theme.dp(32), theme.dp(15));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(32), theme.dp(32));
        badgeLp.rightMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(8), 0);

        TextView title = new TextView(theme.context);
        title.setText(LocketStrings.t(titleText));
        title.setTextColor(LocketTheme.COLOR_WHITE_88);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        TextView subtitle = new TextView(theme.context);
        subtitle.setTag(TAG_ROW_SUBTITLE);
        subtitle.setText(LocketStrings.t(subtitleText));
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_50);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        if (trailingIconName != null && !trailingIconName.isEmpty()) {
            ImageView trailing = buildTintedIcon(trailingIconName, LocketTheme.COLOR_WHITE_50, theme.dp(14));
            if (trailing != null) {
                row.addView(trailing);
            }
        }

        card.addView(row);
        return row;
    }

    public static void performSafeHaptic(View v, int feedbackConstant) {
        if (v == null) {
            return;
        }
        if (LocketSettings.DISABLE_HAPTICS.isActive()) {
            return;
        }
        v.performHapticFeedback(feedbackConstant);
    }

    /**
     * Adds a top-level mode-choice row (icon badge + title + mode pill + subtitle + gold value chip),
     * returning the value chip so callers can update its text in place when the picker closes.
     */
    public TextView addModeChoiceRow(LinearLayout card, String iconName, int iconTint, int iconBg, String titleText,
            String subtitleText, ToggleMode mode, String initialValueText, Runnable onClick) {
        addDivider(card);
        String displayTitle = LocketStrings.t(titleText);
        String displaySubtitle = LocketStrings.t(subtitleText);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        if (onClick != null) {
            row.setOnClickListener(v -> onClick.run());
        }

        View badge = buildIconBadge(iconName, iconTint, iconBg, theme.dp(36), theme.dp(18));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(36), theme.dp(36));
        badgeLp.rightMargin = theme.dp(14);
        badge.setLayoutParams(badgeLp);
        row.addView(badge);

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        LinearLayout titleRow = new LinearLayout(theme.context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(theme.context);
        title.setText(displayTitle);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(theme.fontSemibold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(title);

        if (mode != null) {
            TextView modePill = buildPill(mode.localizedLabel(), mode.bgColor, mode.textColor);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.leftMargin = theme.dp(8);
            modePill.setLayoutParams(pillLp);
            titleRow.addView(modePill);
        }
        textCol.addView(titleRow);

        TextView subtitle = new TextView(theme.context);
        subtitle.setTag(TAG_ROW_SUBTITLE);
        subtitle.setText(displaySubtitle);
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subtitle);

        row.addView(textCol);

        TextView valueChip = new TextView(theme.context);
        valueChip.setText(LocketStrings.t(initialValueText));
        valueChip.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        valueChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueChip.setTypeface(theme.fontBold);
        valueChip.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        chipBg.setCornerRadius(theme.dp(10));
        chipBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        valueChip.setBackground(chipBg);
        row.addView(valueChip);

        card.addView(row);
        return valueChip;
    }

    /**
     * Adds a compact live summary trigger strip and a collapsed-by-default recessed sub-card
     * beneath its parent feature row.
     */
    public OptionGroupViews addCollapsibleOptionGroup(LinearLayout card, String initialSummaryText) {
        return addOptionGroup(card, initialSummaryText, false);
    }

    public OptionGroupViews addInlineOptionGroup(LinearLayout card, String summaryText) {
        return addOptionGroup(card, summaryText, true);
    }

    private OptionGroupViews addOptionGroup(LinearLayout card, String initialSummaryText, boolean inline) {
        LinearLayout trigger = new LinearLayout(theme.context);
        trigger.setOrientation(LinearLayout.HORIZONTAL);
        trigger.setGravity(Gravity.CENTER_VERTICAL);
        trigger.setMinimumHeight(theme.dp(48));
        trigger.setPadding(theme.dp(11), theme.dp(11), theme.dp(10), theme.dp(11));
        if (!inline) trigger.setBackground(theme.buildSummaryStripBackground());
        trigger.setForeground(theme.buildRowRipple());
        LinearLayout.LayoutParams triggerLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        triggerLp.leftMargin = theme.dp(inline ? 14 : 64);
        triggerLp.rightMargin = theme.dp(14);
        triggerLp.bottomMargin = inline ? 0 : theme.dp(12);
        trigger.setLayoutParams(triggerLp);

        TextView summaryLabel = new TextView(theme.context);
        summaryLabel.setText(LocketStrings.t(initialSummaryText));
        summaryLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        summaryLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        summaryLabel.setTypeface(theme.fontMedium);
        if (!inline) {
            summaryLabel.setSingleLine(true);
            summaryLabel.setEllipsize(TextUtils.TruncateAt.END);
        }
        summaryLabel.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        trigger.addView(summaryLabel);

        ImageView chevron = buildTintedIcon("ic_chevron_down", LocketTheme.COLOR_WHITE_50, theme.dp(16));
        if (chevron != null) {
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
            chevLp.leftMargin = theme.dp(6);
            chevron.setLayoutParams(chevLp);
            trigger.addView(chevron);
        }

        card.addView(trigger);

        LinearLayout tray = new LinearLayout(theme.context);
        tray.setOrientation(LinearLayout.VERTICAL);
        if (!inline) tray.setBackground(theme.buildSubCardBackground());
        tray.setVisibility(View.GONE);
        LinearLayout.LayoutParams trayLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trayLp.leftMargin = theme.dp(14);
        trayLp.rightMargin = theme.dp(14);
        trayLp.bottomMargin = theme.dp(12);
        tray.setLayoutParams(trayLp);
        card.addView(tray);

        final OptionGroupViews group =
                new OptionGroupViews(theme, trigger, summaryLabel, chevron, tray, initialSummaryText, inline);
        trigger.setOnClickListener(v -> group.toggleExpanded());
        return group;
    }

    /**
     * Adds a compact choice or emoji-preview option row inside a recessed {@code trayContainer},
     * returning the value {@link TextView} so callers can refresh it in place.
     */
    public TextView addOptionValueRow(LinearLayout tray, String titleText, String initialValueText,
            boolean isEmojiPreview, Runnable onClick) {
        addSubDivider(tray);

        if (isEmojiPreview) {
            LinearLayout col = new LinearLayout(theme.context);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setMinimumHeight(theme.dp(48));
            col.setPadding(theme.dp(14), theme.dp(11), theme.dp(12), theme.dp(11));
            col.setBackground(theme.buildRowRipple());
            if (onClick != null) {
                col.setOnClickListener(v -> onClick.run());
            }

            LinearLayout header = new LinearLayout(theme.context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView title = new TextView(theme.context);
            title.setText(LocketStrings.t(titleText));
            title.setTextColor(LocketTheme.COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            title.setTypeface(theme.fontSemibold);
            title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            header.addView(title);

            TextView editHint = new TextView(theme.context);
            editHint.setText(LocketStrings.t("locket.edit"));
            editHint.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
            editHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            editHint.setTypeface(theme.fontSemibold);
            header.addView(editHint);

            ImageView chevron = buildTintedIcon("ic_chevron_right", LocketTheme.COLOR_WHITE_50, theme.dp(14));
            if (chevron != null) {
                LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(14), theme.dp(14));
                chevLp.leftMargin = theme.dp(4);
                chevron.setLayoutParams(chevLp);
                header.addView(chevron);
            }
            col.addView(header);

            TextView preview = new TextView(theme.context);
            preview.setText(LocketStrings.t(initialValueText));
            preview.setTextColor(LocketTheme.COLOR_WHITE);
            preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            preview.setTypeface(theme.fontMedium);
            preview.setSingleLine(true);
            preview.setEllipsize(TextUtils.TruncateAt.END);
            preview.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
            preview.setBackground(theme.buildValueChipBackground());
            LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            prevLp.topMargin = theme.dp(7);
            preview.setLayoutParams(prevLp);
            col.addView(preview);

            tray.addView(col);
            return preview;
        }

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(12), theme.dp(11));
        row.setBackground(theme.buildRowRipple());
        if (onClick != null) {
            row.setOnClickListener(v -> onClick.run());
        }

        TextView title = new TextView(theme.context);
        title.setText(LocketStrings.t(titleText));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(theme.fontSemibold);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        title.setPadding(0, 0, theme.dp(10), 0);
        row.addView(title);

        TextView valueChip = new TextView(theme.context);
        valueChip.setText(LocketStrings.t(initialValueText));
        valueChip.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        valueChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueChip.setTypeface(theme.fontBold);
        valueChip.setPadding(theme.dp(9), theme.dp(4), theme.dp(9), theme.dp(4));
        valueChip.setBackground(theme.buildValueChipBackground());
        row.addView(valueChip);

        ImageView chevron = buildTintedIcon("ic_chevron_right", LocketTheme.COLOR_WHITE_50, theme.dp(14));
        if (chevron != null) {
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(theme.dp(14), theme.dp(14));
            chevLp.leftMargin = theme.dp(5);
            chevron.setLayoutParams(chevLp);
            row.addView(chevron);
        }

        tray.addView(row);
        return valueChip;
    }

    /** Adds a compact boolean sub-option toggle row inside a recessed {@code trayContainer}. */
    public View addOptionToggleRow(LinearLayout tray, String titleText, String subtitleText, boolean initialChecked,
            ToggleListener listener, Runnable onRestartRequired) {
        addSubDivider(tray);

        LinearLayout row = new LinearLayout(theme.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(10), theme.dp(12), theme.dp(10));
        row.setBackground(theme.buildRowRipple());

        LinearLayout textCol = new LinearLayout(theme.context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        String displayTitle = LocketStrings.t(titleText);
        String displaySubtitle = LocketStrings.t(subtitleText);
        TextView title = new TextView(theme.context);
        title.setText(displayTitle);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView subtitle = new TextView(theme.context);
            subtitle.setTag(TAG_ROW_SUBTITLE);
            subtitle.setText(displaySubtitle);
            subtitle.setTextColor(LocketTheme.COLOR_WHITE_50);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            subtitle.setTypeface(theme.fontMedium);
            subtitle.setPadding(0, theme.dp(2), 0, 0);
            textCol.addView(subtitle);
        }

        row.addView(textCol);

        final LocketToggleView toggle = new LocketToggleView(theme.context, initialChecked, true);
        toggle.setOnToggleListener(isChecked -> {
            if (listener != null) {
                notifyToggle(listener, isChecked);
            }
            if (onRestartRequired != null) {
                onRestartRequired.run();
            }
        });
        bindSwitchAccessibility(row, toggle, buildToggleRowDescription(displayTitle, null, displaySubtitle));
        row.setOnClickListener(v -> toggle.toggle());
        row.addView(toggle);

        tray.addView(row);
        return row;
    }

    public ImageView buildTintedIcon(String drawableName, int tintColor, int sizePx) {
        Drawable drawable = resolveIconDrawable(drawableName, tintColor);
        if (drawable == null) {
            return null;
        }
        ImageView iv = new ImageView(theme.context);
        iv.setImageDrawable(drawable);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        return iv;
    }

    private Drawable resolveIconDrawable(String drawableName, int tintColor) {
        if (drawableName == null || drawableName.isEmpty()) {
            return null;
        }
        Drawable loaded = theme.loadLocketDrawable(drawableName);
        if (loaded == null && "ic_checkmark".equals(drawableName)) {
            loaded = theme.loadLocketDrawable("ic_dialog_check");
        }
        if (loaded != null) {
            Drawable mutated = loaded.mutate();
            mutated.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            return mutated;
        }
        return null;
    }

    private void addSubDivider(LinearLayout tray) {
        if (tray.getChildCount() == 0) {
            return;
        }
        View divider = new View(theme.context);
        divider.setTag(TAG_CARD_DIVIDER);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_06);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = theme.dp(14);
        lp.rightMargin = theme.dp(14);
        divider.setLayoutParams(lp);
        tray.addView(divider);
    }

    private void addDivider(LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        View divider = new View(theme.context);
        divider.setTag(TAG_CARD_DIVIDER);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = theme.dp(64);
        lp.rightMargin = theme.dp(16);
        divider.setLayoutParams(lp);
        card.addView(divider);
    }
}
