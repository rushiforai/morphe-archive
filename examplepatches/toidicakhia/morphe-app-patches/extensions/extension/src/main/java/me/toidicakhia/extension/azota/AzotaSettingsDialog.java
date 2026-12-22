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
package me.toidicakhia.extension.azota;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Locale;
import me.toidicakhia.extension.BuildConfig;

/**
 * Pure Android bottom sheet dialog for Azota Patches Settings.
 * Uses only framework views, Canvas-drawn vector icons, weak Activity/Dialog references,
 * and automatic teardown via {@link AzotaRuntime#registerActiveDialog(Activity, Dialog)}.
 */
public final class AzotaSettingsDialog {

    private static final float DIM_AMOUNT = 0.45f;
    private static final float MAX_HEIGHT_FRACTION = 0.88f;

    private AzotaSettingsDialog() {
    }

    static boolean shouldShowReloadBanner(boolean initialActive, boolean currentActive) {
        return initialActive != currentActive;
    }

    static boolean shouldShowHeaderBadge(String badgeText) {
        return badgeText != null && !badgeText.isEmpty();
    }

    public static void show(Activity activity) {
        if (activity == null) {
            return;
        }
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        runOnMainThread(() -> {
            Activity host = activityRef.get();
            if (host == null || host.isFinishing() || host.isDestroyed()) {
                return;
            }
            AzotaRuntime.dismissTrackedDialogs(host);
            Dialog dialog = new Dialog(host, android.R.style.Theme_Translucent_NoTitleBar);
            AzotaTheme theme = AzotaTheme.fromContext(host);
            SheetController controller = new SheetController(host, dialog, theme);
            controller.present();
        });
    }

    private static void runOnMainThread(Runnable action) {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() != main) {
                new Handler(main).post(action);
                return;
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests do not initialize Android Looper.
        }
        action.run();
    }

    private static boolean areAnimatorsEnabled() {
        if (Build.VERSION.SDK_INT >= 26) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return true;
    }

    private static Typeface mediumTypeface() {
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    private static final class SheetController {
        private final WeakReference<Activity> activityRef;
        private final WeakReference<Dialog> dialogRef;
        private final AzotaTheme theme;
        private final boolean initialWebAntiWatcher;
        private final LinearLayout sheet;
        private final LinearLayout headerContainer;
        private final LinearLayout contentContainer;
        private final MaxHeightScrollView scrollView;

        private TextView headerBadgeView;
        private LinearLayout reloadBannerView;
        private Integer lastClearedCount;

        SheetController(Activity activity, Dialog dialog, AzotaTheme theme) {
            this.activityRef = new WeakReference<>(activity);
            this.dialogRef = new WeakReference<>(dialog);
            this.theme = theme;
            this.initialWebAntiWatcher = AzotaSettings.isWebAntiWatcherActive();

            this.sheet = new LinearLayout(activity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(createSheetBackground(activity, theme));
            sheet.setElevation(AzotaTheme.dpF(activity, 8f));

            this.headerContainer = new LinearLayout(activity);
            headerContainer.setOrientation(LinearLayout.VERTICAL);

            this.scrollView = new MaxHeightScrollView(activity);
            scrollView.setVerticalScrollBarEnabled(true);
            scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            DisplayMetrics initDm = activity.getResources().getDisplayMetrics();
            scrollView.setMaxHeight(Math.round(initDm.heightPixels * MAX_HEIGHT_FRACTION)
                    - AzotaTheme.dp(activity, 80f));

            this.contentContainer = new LinearLayout(activity);
            contentContainer.setOrientation(LinearLayout.VERTICAL);
            int outer = AzotaTheme.dp(activity, AzotaTheme.OUTER_PADDING_DP);
            contentContainer.setPadding(outer, AzotaTheme.dp(activity, 4f), outer, AzotaTheme.dp(activity, 20f));
            scrollView.addView(contentContainer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            sheet.addView(headerContainer, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            sheet.addView(scrollView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f));
        }

        void present() {
            Activity activity = activityRef.get();
            Dialog dialog = dialogRef.get();
            if (activity == null || dialog == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }

            FrameLayout root = new FrameLayout(activity);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            root.setOnClickListener(v -> dismissSafe());

            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int maxHeight = Math.round(dm.heightPixels * MAX_HEIGHT_FRACTION);
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM);
            root.addView(sheet, sheetLp);

            sheet.setOnApplyWindowInsetsListener((view, insets) -> {
                int left;
                int right;
                int bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets bars = insets.getInsets(
                            WindowInsets.Type.systemBars()
                                    | WindowInsets.Type.displayCutout()
                                    | WindowInsets.Type.ime());
                    left = bars.left;
                    right = bars.right;
                    bottom = bars.bottom;
                } else {
                    left = insets.getSystemWindowInsetLeft();
                    right = insets.getSystemWindowInsetRight();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                view.setPadding(left, 0, right, bottom);
                int available = Math.max(AzotaTheme.dp(view.getContext(), 240f), maxHeight - bottom);
                int headerH = headerContainer.getHeight() > 0
                        ? headerContainer.getHeight()
                        : AzotaTheme.dp(view.getContext(), 72f);
                scrollView.setMaxHeight(Math.max(AzotaTheme.dp(view.getContext(), 160f), available - headerH));
                return insets;
            });

            rebuildContent(activity);

            dialog.setContentView(root);
            dialog.setCanceledOnTouchOutside(true);
            dialog.setCancelable(true);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setGravity(Gravity.BOTTOM);
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(DIM_AMOUNT);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                window.setBackgroundDrawableResource(android.R.color.transparent);
            }

            final Runnable enterAnim = areAnimatorsEnabled()
                    ? () -> sheet.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(AzotaTheme.MOTION_MS)
                            .setInterpolator(new DecelerateInterpolator(2f))
                            .start()
                    : null;
            if (enterAnim != null) {
                sheet.setAlpha(0f);
                sheet.setTranslationY(AzotaTheme.dpF(activity, 56f));
            }
            dialog.setOnDismissListener(d -> {
                if (enterAnim != null) {
                    sheet.removeCallbacks(enterAnim);
                }
                sheet.animate().cancel();
            });

            try {
                dialog.show();
                AzotaRuntime.registerActiveDialog(activity, dialog);
                if (enterAnim != null) {
                    sheet.post(enterAnim);
                }
            } catch (WindowManager.BadTokenException ignored) {
                if (enterAnim != null) {
                    sheet.removeCallbacks(enterAnim);
                }
                sheet.animate().cancel();
                // Guard stale window token when the Activity closes mid-open.
            } catch (RuntimeException ignored) {
                if (enterAnim != null) {
                    sheet.removeCallbacks(enterAnim);
                }
                sheet.animate().cancel();
                // Guard any remaining WindowManager/surface races during teardown.
            }
        }

        private void dismissSafe() {
            Dialog dialog = dialogRef.get();
            if (dialog == null) {
                return;
            }
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (RuntimeException ignored) {
                // Guard teardown races.
            }
        }

        private void rebuildContent(Context ctx) {
            int savedScrollY = scrollView.getScrollY();
            AzotaStrings s = AzotaStrings.current();

            headerContainer.removeAllViews();
            contentContainer.removeAllViews();
            headerBadgeView = null;
            reloadBannerView = null;

            buildHeader(ctx, s);
            buildLanguageSection(ctx, s);
            buildRuntimePatchesSection(ctx, s);
            buildBuildTimeSection(ctx, s);
            buildCreditsSection(ctx, s);

            scrollView.post(() -> scrollView.scrollTo(0, savedScrollY));
        }

        private void buildHeader(Context ctx, AzotaStrings s) {
            int outer = AzotaTheme.dp(ctx, AzotaTheme.OUTER_PADDING_DP);

            LinearLayout handleWrap = new LinearLayout(ctx);
            handleWrap.setGravity(Gravity.CENTER_HORIZONTAL);
            handleWrap.setPadding(0, AzotaTheme.dp(ctx, 10f), 0, AzotaTheme.dp(ctx, 6f));
            View handle = new View(ctx);
            GradientDrawable handleBg = new GradientDrawable();
            handleBg.setShape(GradientDrawable.RECTANGLE);
            handleBg.setCornerRadius(AzotaTheme.dpF(ctx, 2f));
            handleBg.setColor(theme.divider);
            handle.setBackground(handleBg);
            handleWrap.addView(handle, new LinearLayout.LayoutParams(
                    AzotaTheme.dp(ctx, 36f), AzotaTheme.dp(ctx, 4f)));
            headerContainer.addView(handleWrap, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(outer, AzotaTheme.dp(ctx, 2f), AzotaTheme.dp(ctx, 6f), AzotaTheme.dp(ctx, 10f));

            TextView title = new TextView(ctx);
            title.setText(s.sheetTitle);
            title.setTextColor(theme.textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.TITLE_SP);
            title.setTypeface(mediumTypeface());
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            headerBadgeView = createPill(ctx, "", theme.accentTintText, theme.accentTint, 0);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.leftMargin = AzotaTheme.dp(ctx, 8f);
            badgeLp.rightMargin = AzotaTheme.dp(ctx, 4f);
            row.addView(headerBadgeView, badgeLp);
            updateHeaderBadge();

            ImageView closeBtn = new ImageView(ctx);
            int minTouch = AzotaTheme.dp(ctx, AzotaTheme.MIN_TOUCH_DP);
            int iconPad = AzotaTheme.dp(ctx, 12f);
            closeBtn.setPadding(iconPad, iconPad, iconPad, iconPad);
            closeBtn.setImageDrawable(new VectorIcon(IconKind.CLOSE, theme.textSecondary, AzotaTheme.dpF(ctx, 1.75f)));
            closeBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            closeBtn.setContentDescription(s.closeLabel);
            closeBtn.setBackground(createCircleRipple(theme.ripple));
            closeBtn.setClickable(true);
            closeBtn.setFocusable(true);
            closeBtn.setOnClickListener(v -> dismissSafe());
            row.addView(closeBtn, new LinearLayout.LayoutParams(minTouch, minTouch));

            headerContainer.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            headerContainer.addView(createDivider(ctx), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, AzotaTheme.dp(ctx, 1f)));
        }

        private void updateHeaderBadge() {
            if (headerBadgeView == null) {
                return;
            }
            String text = AzotaSettings.getActiveBadgeText();
            if (shouldShowHeaderBadge(text)) {
                headerBadgeView.setText(text);
                headerBadgeView.setVisibility(View.VISIBLE);
            } else {
                headerBadgeView.setText("");
                headerBadgeView.setVisibility(View.GONE);
            }
        }

        private void buildLanguageSection(Context ctx, AzotaStrings s) {
            contentContainer.addView(createSectionHeader(ctx, s.languageTitle, 10));

            LinearLayout segmentWrap = new LinearLayout(ctx);
            segmentWrap.setOrientation(LinearLayout.HORIZONTAL);
            int pad = AzotaTheme.dp(ctx, 4f);
            segmentWrap.setPadding(pad, pad, pad, pad);
            segmentWrap.setBackground(createRoundedRect(
                    theme.surfaceCard, AzotaTheme.dpF(ctx, AzotaTheme.CARD_RADIUS_DP), theme.divider, AzotaTheme.dp(ctx, 1f)));

            String current = AzotaSettings.DISPLAY_LANGUAGE.get();
            String[] values = {"auto", "vi", "en"};
            String[] labels = {s.langAuto, s.langVi, s.langEn};
            int minH = AzotaTheme.dp(ctx, AzotaTheme.MIN_TOUCH_DP);

            for (int i = 0; i < values.length; i++) {
                final String value = values[i];
                boolean selected = value.equals(current);
                TextView option = new TextView(ctx);
                option.setText(labels[i]);
                option.setGravity(Gravity.CENTER);
                option.setMinHeight(minH);
                option.setSingleLine(true);
                option.setEllipsize(TextUtils.TruncateAt.END);
                option.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
                option.setTypeface(mediumTypeface());
                int hPad = AzotaTheme.dp(ctx, 8f);
                option.setPadding(hPad, AzotaTheme.dp(ctx, 8f), hPad, AzotaTheme.dp(ctx, 8f));
                option.setTextColor(selected ? theme.accentOnFill : theme.textSecondary);
                int bgColor = selected ? theme.accentFill : Color.TRANSPARENT;
                option.setBackground(createRippleRounded(
                        bgColor, AzotaTheme.dpF(ctx, AzotaTheme.PILL_RADIUS_DP), 0, 0, theme.ripple));
                option.setClickable(true);
                option.setFocusable(true);
                option.setSelected(selected);
                option.setOnClickListener(v -> {
                    if (value.equals(AzotaSettings.DISPLAY_LANGUAGE.get())) {
                        return;
                    }
                    AzotaSettings.DISPLAY_LANGUAGE.set(ctx, value);
                    AzotaWebViewBridge.refreshInjectedRow();
                    Activity host = activityRef.get();
                    if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                        rebuildContent(host);
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i > 0) {
                    lp.leftMargin = AzotaTheme.dp(ctx, 4f);
                }
                segmentWrap.addView(option, lp);
            }

            contentContainer.addView(segmentWrap, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        private void buildRuntimePatchesSection(Context ctx, AzotaStrings s) {
            boolean showAppLeave = AzotaSettings.isAppLeaveWatcherPatchApplied();
            boolean showScreenshots = AzotaSettings.isAllowScreenshotsPatchApplied();
            if (!showAppLeave && !showScreenshots) {
                return;
            }

            contentContainer.addView(createSectionHeader(ctx, s.runtimeSection, 20));

            if (showAppLeave) {
                LinearLayout card = createCard(ctx);
                final LinearLayout subContainer = new LinearLayout(ctx);
                subContainer.setOrientation(LinearLayout.VERTICAL);

                boolean masterOn = AzotaSettings.APP_LEAVE_MASTER.get();
                AzotaToggleView[] subToggles = new AzotaToggleView[4];
                View[] subActionViews = new View[1];

                card.addView(createToggleRow(
                        ctx,
                        s.appLeaveTitle,
                        s.appLeaveSubtitle,
                        null,
                        0,
                        0,
                        masterOn,
                        true,
                        checked -> {
                            AzotaSettings.APP_LEAVE_MASTER.set(ctx, checked);
                            setSubGroupEnabled(subToggles, subActionViews, checked);
                            updateHeaderBadge();
                            updateReloadBannerVisibility();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> confirmBeforeEnabling(t, subToggles, s, s.appLeaveTitle)));

                card.addView(createInsetDivider(ctx));

                subContainer.addView(createToggleRow(
                        ctx,
                        s.keepAppResumedTitle,
                        s.keepAppResumedSubtitle,
                        s.badgeImmediate,
                        theme.success,
                        theme.successTint,
                        AzotaSettings.KEEP_APP_RESUMED.get(),
                        masterOn,
                        checked -> {
                            AzotaSettings.KEEP_APP_RESUMED.set(ctx, checked);
                            updateHeaderBadge();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> subToggles[0] = t));

                subContainer.addView(createInsetDivider(ctx));

                subContainer.addView(createToggleRow(
                        ctx,
                        s.keepWebViewVisibleTitle,
                        s.keepWebViewVisibleSubtitle,
                        s.badgeImmediate,
                        theme.success,
                        theme.successTint,
                        AzotaSettings.KEEP_WEBVIEW_VISIBLE.get(),
                        masterOn,
                        checked -> {
                            AzotaSettings.KEEP_WEBVIEW_VISIBLE.set(ctx, checked);
                            updateHeaderBadge();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> subToggles[1] = t));

                subContainer.addView(createInsetDivider(ctx));

                subContainer.addView(createToggleRow(
                        ctx,
                        s.webAntiWatcherTitle,
                        s.webAntiWatcherSubtitle,
                        s.badgeNextLoad,
                        theme.warning,
                        theme.warningTint,
                        AzotaSettings.WEB_ANTI_WATCHER_JS.get(),
                        masterOn,
                        checked -> {
                            AzotaSettings.WEB_ANTI_WATCHER_JS.set(ctx, checked);
                            updateHeaderBadge();
                            updateReloadBannerVisibility();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> subToggles[2] = t));

                reloadBannerView = buildReloadBanner(ctx, s);
                LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bannerLp.setMargins(
                        AzotaTheme.dp(ctx, 14f),
                        AzotaTheme.dp(ctx, 2f),
                        AzotaTheme.dp(ctx, 14f),
                        AzotaTheme.dp(ctx, 12f));
                subContainer.addView(reloadBannerView, bannerLp);
                updateReloadBannerVisibility();

                subContainer.addView(createInsetDivider(ctx));

                subContainer.addView(createToggleRow(
                        ctx,
                        s.clearExamLogsStartupTitle,
                        s.clearExamLogsStartupSubtitle,
                        null,
                        0,
                        0,
                        AzotaSettings.CLEAR_EXAM_LOGS_STARTUP.get(),
                        masterOn,
                        checked -> {
                            AzotaSettings.CLEAR_EXAM_LOGS_STARTUP.set(ctx, checked);
                            updateHeaderBadge();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> subToggles[3] = t));

                LinearLayout clearStrip = buildClearLogsAction(ctx, s, subActionViews);
                subContainer.addView(clearStrip, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                setSubGroupEnabled(subToggles, subActionViews, masterOn);
                card.addView(subContainer, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                contentContainer.addView(card, cardLp);
            }

            if (showScreenshots) {
                LinearLayout card = createCard(ctx);
                boolean masterOn = AzotaSettings.ALLOW_SCREENSHOTS_MASTER.get();
                AzotaToggleView[] subToggles = new AzotaToggleView[2];

                card.addView(createToggleRow(
                        ctx,
                        s.allowScreenshotsTitle,
                        s.allowScreenshotsSubtitle,
                        null,
                        0,
                        0,
                        masterOn,
                        true,
                        checked -> {
                            AzotaSettings.ALLOW_SCREENSHOTS_MASTER.set(ctx, checked);
                            setSubGroupEnabled(subToggles, null, checked);
                            applyScreenshotState();
                            updateHeaderBadge();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> confirmBeforeEnabling(t, subToggles, s, s.allowScreenshotsTitle)));

                card.addView(createInsetDivider(ctx));

                card.addView(createToggleRow(
                        ctx,
                        s.bypassFlagSecureTitle,
                        s.bypassFlagSecureSubtitle,
                        s.badgeImmediate,
                        theme.success,
                        theme.successTint,
                        AzotaSettings.BYPASS_FLAG_SECURE.get(),
                        masterOn,
                        checked -> {
                            AzotaSettings.BYPASS_FLAG_SECURE.set(ctx, checked);
                            applyFlagSecureOnly();
                            updateHeaderBadge();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> subToggles[0] = t));

                card.addView(createInsetDivider(ctx));

                card.addView(createToggleRow(
                        ctx,
                        s.suppressCaptureTitle,
                        s.suppressCaptureSubtitle,
                        s.badgeImmediate,
                        theme.success,
                        theme.successTint,
                        AzotaSettings.SUPPRESS_CAPTURE_CALLBACKS.get(),
                        masterOn,
                        checked -> {
                            AzotaSettings.SUPPRESS_CAPTURE_CALLBACKS.set(ctx, checked);
                            AzotaScreenshotController.applyCaptureCallbackState();
                            updateHeaderBadge();
                            AzotaWebViewBridge.refreshInjectedRow();
                        },
                        t -> subToggles[1] = t));

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (showAppLeave) {
                    cardLp.topMargin = AzotaTheme.dp(ctx, 12f);
                }
                contentContainer.addView(card, cardLp);
            }
        }

        private void confirmBeforeEnabling(
                AzotaToggleView toggle, AzotaToggleView[] options, AzotaStrings strings, String title) {
            toggle.setOnClickListener(v -> {
                if (!toggle.isEnabled()) {
                    return;
                }
                if (toggle.isChecked()) {
                    toggle.setChecked(false);
                    return;
                }

                Activity activity = activityRef.get();
                Dialog sheetDialog = dialogRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()
                        || sheetDialog == null || !sheetDialog.isShowing()) {
                    return;
                }
                boolean hasSelection = false;
                for (AzotaToggleView option : options) {
                    hasSelection |= option.isChecked();
                }
                AlertDialog confirmation = new AlertDialog.Builder(activity)
                        .setTitle(String.format(strings.enableTitle, title))
                        .setMessage(strings.enableMessage(hasSelection))
                        .setNegativeButton(strings.cancelLabel, null)
                        .setPositiveButton(strings.enableLabel, (dialog, which) -> {
                            if (sheetDialog.isShowing() && !activity.isFinishing() && !activity.isDestroyed()) {
                                toggle.setChecked(true);
                            }
                        })
                        .create();
                try {
                    confirmation.show();
                    AzotaRuntime.registerActiveDialog(activity, confirmation);
                } catch (WindowManager.BadTokenException ignored) {
                    // The activity closed before the confirmation could be shown.
                }
            });
        }

        private LinearLayout buildReloadBanner(Context ctx, AzotaStrings s) {
            LinearLayout banner = new LinearLayout(ctx);
            banner.setOrientation(LinearLayout.VERTICAL);
            int pad = AzotaTheme.dp(ctx, 12f);
            banner.setPadding(pad, pad, pad, pad);
            banner.setBackground(createRoundedRect(
                    theme.warningTint,
                    AzotaTheme.dpF(ctx, AzotaTheme.PILL_RADIUS_DP),
                    theme.warningBorder,
                    AzotaTheme.dp(ctx, 1f)));

            TextView message = new TextView(ctx);
            message.setText(s.reloadPageBanner);
            message.setTextColor(theme.warning);
            message.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            message.setLineSpacing(0f, 1.15f);
            banner.addView(message, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout action = createIconButton(
                    ctx,
                    s.reloadPageAction,
                    IconKind.REFRESH,
                    theme.accentOnFill,
                    theme.accentFill,
                    0);
            action.setOnClickListener(v -> {
                AzotaWebViewBridge.reloadActiveWebView();
                dismissSafe();
            });
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnLp.topMargin = AzotaTheme.dp(ctx, 10f);
            banner.addView(action, btnLp);
            return banner;
        }

        private LinearLayout buildClearLogsAction(Context ctx, AzotaStrings s, View[] actionSlot) {
            LinearLayout wrap = new LinearLayout(ctx);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setPadding(
                    AzotaTheme.dp(ctx, 14f),
                    AzotaTheme.dp(ctx, 2f),
                    AzotaTheme.dp(ctx, 14f),
                    AzotaTheme.dp(ctx, 14f));

            TextView status = new TextView(ctx);
            status.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            status.setTextColor(theme.textSecondary);
            if (lastClearedCount != null) {
                status.setText(formatClearResult(s, lastClearedCount));
                status.setTextColor(lastClearedCount > 0 ? theme.success : theme.textSecondary);
                status.setVisibility(View.VISIBLE);
            } else {
                status.setVisibility(View.GONE);
            }

            LinearLayout button = createIconButton(
                    ctx,
                    s.clearExamLogsNowAction,
                    IconKind.TRASH,
                    theme.danger,
                    theme.dangerTint,
                    theme.dangerBorder);
            button.setOnClickListener(v -> {
                Activity host = activityRef.get();
                if (host == null) {
                    return;
                }
                int cleared = AzotaSettings.clearExamLogsNow(host);
                lastClearedCount = cleared;
                status.setText(formatClearResult(AzotaStrings.current(), cleared));
                status.setTextColor(cleared > 0 ? theme.success : theme.textSecondary);
                status.setVisibility(View.VISIBLE);
            });
            actionSlot[0] = button;

            wrap.addView(button, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            statusLp.topMargin = AzotaTheme.dp(ctx, 8f);
            wrap.addView(status, statusLp);
            return wrap;
        }

        private String formatClearResult(AzotaStrings s, int cleared) {
            return cleared > 0
                    ? String.format(Locale.ROOT, s.clearedLogsFormat, cleared)
                    : s.noLogsFound;
        }

        private void updateReloadBannerVisibility() {
            if (reloadBannerView == null) {
                return;
            }
            boolean show = shouldShowReloadBanner(
                    initialWebAntiWatcher, AzotaSettings.isWebAntiWatcherActive());
            reloadBannerView.setVisibility(show ? View.VISIBLE : View.GONE);
        }

        private void applyScreenshotState() {
            applyFlagSecureOnly();
            AzotaScreenshotController.applyCaptureCallbackState();
        }

        private void applyFlagSecureOnly() {
            Activity host = activityRef.get();
            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                AzotaScreenshotController.applyFlagSecureState(host);
            }
        }

        private void setSubGroupEnabled(AzotaToggleView[] toggles, View[] actionViews, boolean enabled) {
            for (AzotaToggleView toggle : toggles) {
                if (toggle == null) {
                    continue;
                }
                toggle.setEnabled(enabled);
                if (toggle.getParent() instanceof View) {
                    View row = (View) toggle.getParent();
                    row.setEnabled(enabled);
                    row.setAlpha(enabled ? 1f : AzotaTheme.DISABLED_ALPHA);
                    // Avoid double-dimming (0.42 * 0.42 = 0.18) since the parent row carries the alpha.
                    toggle.setAlpha(1f);
                }
            }
            if (actionViews != null) {
                for (View v : actionViews) {
                    if (v != null) {
                        v.setEnabled(true);
                        v.setAlpha(1f);
                    }
                }
            }
        }

        private void buildBuildTimeSection(Context ctx, AzotaStrings s) {
            contentContainer.addView(createSectionHeader(ctx, s.buildSection, 20));
            LinearLayout card = createCard(ctx);

            card.addView(createStatusRow(ctx, s.buildPairIp, s.statusActive, true));
            card.addView(createInsetDivider(ctx));

            boolean firebaseSpoof = AzotaRuntime.isFirebaseCertSpoofApplied();
            card.addView(createStatusRow(
                    ctx,
                    s.buildFirebaseCert,
                    firebaseSpoof ? s.statusActive : s.statusNotApplied,
                    firebaseSpoof));
            card.addView(createInsetDivider(ctx));

            Activity host = activityRef.get();
            String microGVendor = AzotaRuntime.detectMicroGVendorPackage(host);
            boolean microGActive = microGVendor != null && !microGVendor.isEmpty();
            String microGLabel = microGActive
                    ? s.statusActive + " \u00b7 " + microGVendor
                    : s.statusNotApplied;
            card.addView(createStatusRow(ctx, s.buildMicroG, microGLabel, microGActive));

            contentContainer.addView(card, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        private void buildCreditsSection(Context ctx, AzotaStrings s) {
            contentContainer.addView(createSectionHeader(ctx, s.creditsSection, 20));
            LinearLayout card = createCard(ctx);

            card.addView(createInfoRow(ctx, s.labelAuthor, AzotaStrings.AUTHOR));
            card.addView(createInsetDivider(ctx));
            card.addView(createInfoRow(ctx, s.labelRepo, AzotaStrings.REPO_LABEL));
            card.addView(createInsetDivider(ctx));
            card.addView(createInfoRow(ctx, s.labelBundleVersion, BuildConfig.BUNDLE_VERSION));
            card.addView(createInsetDivider(ctx));

            Activity host = activityRef.get();
            String hostVersion = AzotaRuntime.getHostAppVersion(host);
            String hostLabel = hostVersion.isEmpty()
                    ? "Azota Student"
                    : "Azota Student " + hostVersion;
            card.addView(createInfoRow(ctx, s.labelHostApp, hostLabel));
            card.addView(createInsetDivider(ctx));
            card.addView(createInfoRow(ctx, s.labelLicense, AzotaStrings.LICENSE));
            card.addView(createInsetDivider(ctx));

            LinearLayout chipsWrap = new LinearLayout(ctx);
            chipsWrap.setOrientation(LinearLayout.VERTICAL);
            int pad = AzotaTheme.dp(ctx, 14f);
            chipsWrap.setPadding(pad, AzotaTheme.dp(ctx, 12f), pad, AzotaTheme.dp(ctx, 12f));

            LinearLayout row1 = new LinearLayout(ctx);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.addView(createLinkChip(ctx, s.linkGitHub, AzotaStrings.REPO_URL), chipLayoutParams(ctx, false));
            row1.addView(createLinkChip(ctx, s.linkIssues, AzotaStrings.ISSUES_URL), chipLayoutParams(ctx, true));
            chipsWrap.addView(row1, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout row2 = new LinearLayout(ctx);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams row2Lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            row2Lp.topMargin = AzotaTheme.dp(ctx, 8f);
            row2.addView(createLinkChip(ctx, s.linkDiscord, AzotaStrings.DISCORD_URL), chipLayoutParams(ctx, false));
            row2.addView(createLinkChip(ctx, s.linkKofi, AzotaStrings.KOFI_URL), chipLayoutParams(ctx, true));
            chipsWrap.addView(row2, row2Lp);

            TextView disclaimer = new TextView(ctx);
            disclaimer.setText(s.disclaimer);
            disclaimer.setTextColor(theme.textSecondary);
            disclaimer.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            disclaimer.setLineSpacing(0f, 1.2f);
            LinearLayout.LayoutParams discLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            discLp.topMargin = AzotaTheme.dp(ctx, 12f);
            chipsWrap.addView(disclaimer, discLp);

            card.addView(chipsWrap, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            contentContainer.addView(card, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        private LinearLayout.LayoutParams chipLayoutParams(Context ctx, boolean addLeftMargin) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (addLeftMargin) {
                lp.leftMargin = AzotaTheme.dp(ctx, 8f);
            }
            return lp;
        }

        private LinearLayout createLinkChip(Context ctx, String label, String url) {
            LinearLayout chip = new LinearLayout(ctx);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(AzotaTheme.dp(ctx, AzotaTheme.MIN_TOUCH_DP));
            int hPad = AzotaTheme.dp(ctx, 12f);
            int vPad = AzotaTheme.dp(ctx, 10f);
            chip.setPadding(hPad, vPad, hPad, vPad);
            chip.setBackground(createRippleRounded(
                    theme.accentTint,
                    AzotaTheme.dpF(ctx, AzotaTheme.PILL_RADIUS_DP),
                    0,
                    0,
                    theme.ripple));
            chip.setClickable(true);
            chip.setFocusable(true);

            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextColor(theme.accentTintText);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            tv.setTypeface(mediumTypeface());
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            chip.addView(tv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            ImageView icon = new ImageView(ctx);
            int iconSize = AzotaTheme.dp(ctx, 14f);
            icon.setImageDrawable(new VectorIcon(IconKind.EXTERNAL_LINK, theme.accentTintText, AzotaTheme.dpF(ctx, 1.5f)));
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
            iconLp.leftMargin = AzotaTheme.dp(ctx, 6f);
            chip.addView(icon, iconLp);

            chip.setOnClickListener(v -> openUrlOrCopy(url));
            chip.setOnLongClickListener(v -> {
                copyUrlToClipboard(url);
                return true;
            });
            return chip;
        }

        private void openUrlOrCopy(String url) {
            Activity host = activityRef.get();
            if (host == null) {
                return;
            }
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                host.startActivity(intent);
            } catch (ActivityNotFoundException | SecurityException ignored) {
                copyUrlToClipboard(url);
            }
        }

        private void copyUrlToClipboard(String url) {
            Activity host = activityRef.get();
            if (host == null) {
                return;
            }
            try {
                ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText(AzotaStrings.REPO_LABEL, url));
                }
                if (Build.VERSION.SDK_INT < 33) {
                    Toast.makeText(host, AzotaStrings.current().copiedToast, Toast.LENGTH_SHORT).show();
                }
            } catch (RuntimeException ignored) {
                // Guard restricted clipboard environments.
            }
        }

        private LinearLayout createIconButton(
                Context ctx,
                String label,
                IconKind iconKind,
                int fgColor,
                int bgColor,
                int borderColor) {
            LinearLayout btn = new LinearLayout(ctx);
            btn.setOrientation(LinearLayout.HORIZONTAL);
            btn.setGravity(Gravity.CENTER_VERTICAL);
            btn.setMinimumHeight(AzotaTheme.dp(ctx, AzotaTheme.MIN_TOUCH_DP));
            int hPad = AzotaTheme.dp(ctx, 14f);
            int vPad = AzotaTheme.dp(ctx, 10f);
            btn.setPadding(hPad, vPad, hPad, vPad);
            btn.setBackground(createRippleRounded(
                    bgColor,
                    AzotaTheme.dpF(ctx, AzotaTheme.PILL_RADIUS_DP),
                    borderColor,
                    borderColor != 0 ? AzotaTheme.dp(ctx, 1f) : 0,
                    theme.ripple));
            btn.setClickable(true);
            btn.setFocusable(true);

            ImageView icon = new ImageView(ctx);
            int iconSize = AzotaTheme.dp(ctx, 16f);
            icon.setImageDrawable(new VectorIcon(iconKind, fgColor, AzotaTheme.dpF(ctx, 1.75f)));
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
            iconLp.rightMargin = AzotaTheme.dp(ctx, 8f);
            btn.addView(icon, iconLp);

            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextColor(fgColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            tv.setTypeface(mediumTypeface());
            btn.addView(tv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return btn;
        }

        private LinearLayout createCard(Context ctx) {
            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(createRoundedRect(
                    theme.surfaceCard,
                    AzotaTheme.dpF(ctx, AzotaTheme.CARD_RADIUS_DP),
                    theme.divider,
                    AzotaTheme.dp(ctx, 1f)));
            return card;
        }

        private TextView createSectionHeader(Context ctx, String text, int topMarginDp) {
            TextView header = new TextView(ctx);
            header.setText(text.toUpperCase(Locale.ROOT));
            header.setTextColor(theme.textSecondary);
            header.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.SECTION_SP);
            header.setTypeface(mediumTypeface());
            header.setLetterSpacing(0.05f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = AzotaTheme.dp(ctx, topMarginDp);
            lp.bottomMargin = AzotaTheme.dp(ctx, 8f);
            lp.leftMargin = AzotaTheme.dp(ctx, 4f);
            header.setLayoutParams(lp);
            return header;
        }

        private LinearLayout createToggleRow(
                Context ctx,
                String titleText,
                String subtitleText,
                String badgeText,
                int badgeFg,
                int badgeBg,
                boolean initialChecked,
                boolean enabled,
                ToggleCallback onChanged,
                ToggleConsumer capture) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(AzotaTheme.dp(ctx, AzotaTheme.MIN_TOUCH_DP));
            int hPad = AzotaTheme.dp(ctx, 14f);
            int vPad = AzotaTheme.dp(ctx, 10f);
            row.setPadding(hPad, vPad, AzotaTheme.dp(ctx, 6f), vPad);
            row.setBackground(createRippleRounded(Color.TRANSPARENT, 0f, 0, 0, theme.ripple));
            row.setClickable(true);

            LinearLayout textCol = new LinearLayout(ctx);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView title = new TextView(ctx);
            title.setText(titleText);
            title.setTextColor(theme.textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_TITLE_SP);
            title.setTypeface(mediumTypeface());
            title.setLineSpacing(0f, 1.12f);
            textCol.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            if (subtitleText != null && !subtitleText.isEmpty()) {
                TextView sub = new TextView(ctx);
                sub.setText(subtitleText);
                sub.setTextColor(theme.textSecondary);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
                sub.setLineSpacing(0f, 1.15f);
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                subLp.topMargin = AzotaTheme.dp(ctx, 2f);
                textCol.addView(sub, subLp);
            }

            if (badgeText != null && !badgeText.isEmpty()) {
                TextView pill = createPill(ctx, badgeText, badgeFg, badgeBg, 0);
                LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pillLp.topMargin = AzotaTheme.dp(ctx, 6f);
                textCol.addView(pill, pillLp);
            }

            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            textLp.rightMargin = AzotaTheme.dp(ctx, 8f);
            row.addView(textCol, textLp);

            AzotaToggleView toggle = new AzotaToggleView(ctx, theme);
            toggle.setChecked(initialChecked, false);
            toggle.setEnabled(enabled);
            toggle.setContentDescription(titleText);
            toggle.setOnCheckedChangeListener((view, isChecked) -> onChanged.onChanged(isChecked));
            if (capture != null) {
                capture.accept(toggle);
            }

            row.setEnabled(enabled);
            row.setAlpha(enabled ? 1f : AzotaTheme.DISABLED_ALPHA);
            toggle.setAlpha(1f);
            row.setOnClickListener(v -> {
                if (toggle.isEnabled()) {
                    toggle.performClick();
                }
            });

            row.addView(toggle, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return row;
        }

        private LinearLayout createStatusRow(Context ctx, String label, String pillText, boolean active) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(AzotaTheme.dp(ctx, AzotaTheme.MIN_TOUCH_DP));
            int hPad = AzotaTheme.dp(ctx, 14f);
            int vPad = AzotaTheme.dp(ctx, 10f);
            row.setPadding(hPad, vPad, hPad, vPad);

            TextView title = new TextView(ctx);
            title.setText(label);
            title.setTextColor(theme.textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_TITLE_SP);
            title.setTypeface(mediumTypeface());
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = AzotaTheme.dp(ctx, 10f);
            row.addView(title, titleLp);

            int fg = active ? theme.success : theme.textSecondary;
            int bg = active ? theme.successTint : theme.surface;
            int border = active ? 0 : theme.divider;
            TextView pill = createPill(ctx, pillText, fg, bg, border);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            pill.setMaxWidth(AzotaTheme.dp(ctx, 172f));
            row.addView(pill, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return row;
        }

        private LinearLayout createInfoRow(Context ctx, String label, String value) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(AzotaTheme.dp(ctx, 42f));
            int hPad = AzotaTheme.dp(ctx, 14f);
            int vPad = AzotaTheme.dp(ctx, 8f);
            row.setPadding(hPad, vPad, hPad, vPad);

            TextView k = new TextView(ctx);
            k.setText(label);
            k.setTextColor(theme.textSecondary);
            k.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            row.addView(k, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView v = new TextView(ctx);
            v.setText(value);
            v.setTextColor(theme.textPrimary);
            v.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.ROW_SUBTITLE_SP);
            v.setTypeface(mediumTypeface());
            v.setGravity(Gravity.END);
            v.setSingleLine(true);
            v.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            vLp.leftMargin = AzotaTheme.dp(ctx, 12f);
            row.addView(v, vLp);
            return row;
        }

        private TextView createPill(Context ctx, String text, int fg, int bg, int borderColor) {
            TextView pill = new TextView(ctx);
            pill.setText(text);
            pill.setTextColor(fg);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, AzotaTheme.PILL_SP);
            pill.setTypeface(mediumTypeface());
            pill.setPadding(
                    AzotaTheme.dp(ctx, 10f),
                    AzotaTheme.dp(ctx, 3f),
                    AzotaTheme.dp(ctx, 10f),
                    AzotaTheme.dp(ctx, 3f));
            pill.setBackground(createRoundedRect(
                    bg,
                    AzotaTheme.dpF(ctx, AzotaTheme.PILL_RADIUS_DP),
                    borderColor,
                    borderColor != 0 ? AzotaTheme.dp(ctx, 1f) : 0));
            return pill;
        }

        private View createDivider(Context ctx) {
            View div = new View(ctx);
            div.setBackgroundColor(theme.divider);
            return div;
        }

        private View createInsetDivider(Context ctx) {
            View div = new View(ctx);
            div.setBackgroundColor(theme.divider);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, AzotaTheme.dp(ctx, 1f));
            lp.leftMargin = AzotaTheme.dp(ctx, 14f);
            lp.rightMargin = AzotaTheme.dp(ctx, 14f);
            div.setLayoutParams(lp);
            return div;
        }
    }

    private interface ToggleCallback {
        void onChanged(boolean isChecked);
    }

    private interface ToggleConsumer {
        void accept(AzotaToggleView view);
    }

    private static final class MaxHeightScrollView extends ScrollView {
        private int maxHeightPx;

        MaxHeightScrollView(Context context) {
            super(context);
        }

        void setMaxHeight(int maxHeightPx) {
            if (this.maxHeightPx != maxHeightPx) {
                this.maxHeightPx = maxHeightPx;
                requestLayout();
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int cappedHeightSpec = heightMeasureSpec;
            if (maxHeightPx > 0) {
                int mode = MeasureSpec.getMode(heightMeasureSpec);
                int size = MeasureSpec.getSize(heightMeasureSpec);
                if (mode == MeasureSpec.UNSPECIFIED || size > maxHeightPx) {
                    cappedHeightSpec = MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST);
                }
            }
            super.onMeasure(widthMeasureSpec, cappedHeightSpec);
        }
    }

    private enum IconKind {
        CLOSE,
        EXTERNAL_LINK,
        REFRESH,
        TRASH
    }

    private static Drawable createSheetBackground(Context ctx, AzotaTheme theme) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(theme.surface);
        float r = AzotaTheme.dpF(ctx, AzotaTheme.SHEET_RADIUS_DP);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        return bg;
    }

    private static Drawable createRoundedRect(int fill, float radiusPx, int strokeColor, int strokeWidthPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fill);
        gd.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0 && strokeColor != 0) {
            gd.setStroke(strokeWidthPx, strokeColor);
        }
        return gd;
    }

    private static Drawable createRippleRounded(
            int fill, float radiusPx, int strokeColor, int strokeWidthPx, int rippleColor) {
        Drawable content = createRoundedRect(fill, radiusPx, strokeColor, strokeWidthPx);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    private static Drawable createCircleRipple(int rippleColor) {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    /**
     * Crisp 24x24 viewport vector icons drawn with Canvas/Path in one consistent stroke weight.
     */
    private static final class VectorIcon extends Drawable {
        private final IconKind kind;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        VectorIcon(IconKind kind, int color, float strokePx) {
            this.kind = kind;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokePx);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float size = Math.min(bounds.width(), bounds.height());
            float ox = bounds.left + (bounds.width() - size) / 2f;
            float oy = bounds.top + (bounds.height() - size) / 2f;
            float s = size / 24f;

            path.reset();
            switch (kind) {
                case CLOSE:
                    path.moveTo(ox + 6f * s, oy + 6f * s);
                    path.lineTo(ox + 18f * s, oy + 18f * s);
                    path.moveTo(ox + 18f * s, oy + 6f * s);
                    path.lineTo(ox + 6f * s, oy + 18f * s);
                    break;
                case EXTERNAL_LINK:
                    path.moveTo(ox + 14f * s, oy + 4f * s);
                    path.lineTo(ox + 20f * s, oy + 4f * s);
                    path.lineTo(ox + 20f * s, oy + 10f * s);
                    path.moveTo(ox + 20f * s, oy + 4f * s);
                    path.lineTo(ox + 10f * s, oy + 14f * s);
                    path.moveTo(ox + 18f * s, oy + 13f * s);
                    path.lineTo(ox + 18f * s, oy + 18f * s);
                    path.quadTo(ox + 18f * s, oy + 20f * s, ox + 16f * s, oy + 20f * s);
                    path.lineTo(ox + 6f * s, oy + 20f * s);
                    path.quadTo(ox + 4f * s, oy + 20f * s, ox + 4f * s, oy + 18f * s);
                    path.lineTo(ox + 4f * s, oy + 8f * s);
                    path.quadTo(ox + 4f * s, oy + 6f * s, ox + 6f * s, oy + 6f * s);
                    path.lineTo(ox + 11f * s, oy + 6f * s);
                    break;
                case REFRESH:
                    // Clockwise open ring ending at -40 deg (18.13, 6.86) on center (12,12) r=8
                    canvas.drawArc(
                            ox + 4f * s,
                            oy + 4f * s,
                            ox + 20f * s,
                            oy + 20f * s,
                            35f,
                            285f,
                            false,
                            paint);
                    path.moveTo(ox + 18.2f * s, oy + 3.3f * s);
                    path.lineTo(ox + 18.1f * s, oy + 6.9f * s);
                    path.lineTo(ox + 14.5f * s, oy + 7.1f * s);
                    break;
                case TRASH:
                    path.moveTo(ox + 4f * s, oy + 7f * s);
                    path.lineTo(ox + 20f * s, oy + 7f * s);
                    path.moveTo(ox + 9f * s, oy + 7f * s);
                    path.lineTo(ox + 9f * s, oy + 4.5f * s);
                    path.lineTo(ox + 15f * s, oy + 4.5f * s);
                    path.lineTo(ox + 15f * s, oy + 7f * s);
                    path.moveTo(ox + 6f * s, oy + 7f * s);
                    path.lineTo(ox + 7f * s, oy + 19f * s);
                    path.quadTo(ox + 7f * s, oy + 20.5f * s, ox + 8.5f * s, oy + 20.5f * s);
                    path.lineTo(ox + 15.5f * s, oy + 20.5f * s);
                    path.quadTo(ox + 17f * s, oy + 20.5f * s, ox + 17f * s, oy + 19f * s);
                    path.lineTo(ox + 18f * s, oy + 7f * s);
                    path.moveTo(ox + 10f * s, oy + 11f * s);
                    path.lineTo(ox + 10f * s, oy + 16.5f * s);
                    path.moveTo(ox + 14f * s, oy + 11f * s);
                    path.lineTo(ox + 14f * s, oy + 16.5f * s);
                    break;
            }
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
