// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesDialog.java
// Java / Android API 26+ / Data-driven Locket-native bottom-sheet Settings GUI

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Process;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Bottom-sheet modal styled after Locket's {@code AccountManagementSheet}, rendering toggle
 * sections directly from {@link LocketPatchFeature} via {@link LocketTheme} and
 * {@link LocketSheetComponents}.
 */
final class LocketPatchesDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final List<View> pauseAffectedRows = new ArrayList<>();
    private final Map<LocketPatchFeature, LocketSheetComponents.OptionGroupViews> featureOptionGroups =
            new EnumMap<>(LocketPatchFeature.class);

    private View sheetContainer;
    private View restartBanner;
    private TextView headerPausedPill;
    private TextView logModeChip;
    private TextView exportLogSubtitle;
    private View exportLogRow;
    private TextView clearLogsSubtitle;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    LocketPatchesDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(theme);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(LocketTheme.COLOR_BACKDROP));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(lp);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsAppearance(
                            0,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    );
                }
            } else {
                applyLegacySystemBarColors(window);
            }
        }
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(64));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(220L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacySystemBarColors(Window window) {
        window.setStatusBarColor(0x00000000);
        window.setNavigationBarColor(LocketTheme.COLOR_SHEET_BG);
    }

    @SuppressWarnings("deprecation")
    private static int legacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                topInset = sys.top;
                bottomInset = sys.bottom;
            } else {
                topInset = legacyTopInset(insets);
                bottomInset = legacyBottomInset(insets);
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) sheet.getLayoutParams();
            lp.topMargin = topInset + theme.dp(28);
            sheet.setLayoutParams(lp);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        restartBanner = buildRestartBanner();
        restartBanner.setVisibility(LocketPatchesSettings.isPendingRestart() ? View.VISIBLE : View.GONE);
        sheet.addView(restartBanner);

        ScrollView scrollView = new ScrollView(hostActivity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // 1. Master control
        LinearLayout masterCard = ui.buildCard();
        ui.addToggleRow(
                masterCard,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Pause all patches",
                "Temporarily restore stock Locket behavior across toggleable patches",
                LocketPatchFeature.ToggleMode.RESTART,
                LocketPatchesSettings.isPaused(),
                checked -> {
                    LocketPatchesSettings.setPaused(hostActivity, checked);
                    applyPausedVisualState(checked);
                },
                this::showRestartBanner
        );
        ui.addSection(content, "MASTER", masterCard);

        // 2. Data-driven feature sections from LocketPatchFeature registry
        for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
            LinearLayout card = ui.buildCard();
            for (LocketPatchFeature feature : LocketPatchFeature.values()) {
                if (feature.section != section || !LocketPatchesSettings.isApplied(feature)) {
                    continue;
                }
                int iconTint;
                int iconBg;
                if (!feature.isToggleable()) {
                    iconTint = LocketTheme.COLOR_WHITE_60;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                } else if (feature.goldAccent) {
                    iconTint = LocketTheme.COLOR_GOLD;
                    iconBg = LocketTheme.COLOR_GOLD_TINT;
                } else {
                    iconTint = LocketTheme.COLOR_WHITE;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                }

                final LocketPatchFeature currentFeature = feature;
                LocketSheetComponents.ToggleListener listener = feature.isToggleable()
                        ? checked -> {
                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, checked);
                            updateFeatureOptionRowStates(currentFeature);
                        }
                        : null;

                View row = ui.addToggleRow(
                        card,
                        feature.iconDrawable,
                        iconTint,
                        iconBg,
                        feature.title,
                        feature.subtitle,
                        feature.mode,
                        LocketPatchesSettings.isEnabled(feature),
                        listener,
                        this::showRestartBanner
                );
                if (feature.isToggleable()) {
                    pauseAffectedRows.add(row);
                }

                List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
                if (!options.isEmpty()) {
                    // Tighten parent bottom padding so the nested summary strip groups cleanly with its owner.
                    row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

                    final LocketSheetComponents.OptionGroupViews group = ui.addCollapsibleOptionGroup(
                            card,
                            LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature)
                    );
                    for (final LocketPatchOption option : options) {
                        if (option.type == LocketPatchOption.Type.BOOL) {
                            ui.addOptionToggleRow(
                                    group.trayContainer,
                                    option.title,
                                    option.subtitle,
                                    LocketPatchesSettings.getOptionBoolean(option),
                                    checked -> {
                                        LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                                        group.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                    },
                                    this::showRestartBanner
                            );
                        } else {
                            final TextView[] chipRef = new TextView[1];
                            boolean isEmoji = option.type == LocketPatchOption.Type.EMOJI_TEXT;
                            TextView chip = ui.addOptionValueRow(
                                    group.trayContainer,
                                    option.title,
                                    LocketPatchesSettings.formatOptionValue(option),
                                    isEmoji,
                                    () -> new LocketOptionPickerDialog(
                                            hostActivity,
                                            theme,
                                            option,
                                            () -> {
                                                if (chipRef[0] != null) {
                                                    chipRef[0].setText(LocketPatchesSettings.formatOptionValue(option));
                                                }
                                                group.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                                showRestartBanner();
                                            }
                                    ).show()
                            );
                            chipRef[0] = chip;
                        }
                    }
                    featureOptionGroups.put(currentFeature, group);
                }
            }
            if (card.getChildCount() > 0) {
                ui.addSection(content, section.header, card);
            }
        }

        // 3. Diagnostics
        LinearLayout diagCard = ui.buildCard();
        logModeChip = ui.addModeChoiceRow(
                diagCard,
                "ic_text",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Diagnostic logging",
                "Turn off bug logs completely or enable detailed runtime traces",
                LocketPatchFeature.ToggleMode.LIVE,
                LocketPatchesSettings.getLogMode().label,
                () -> LocketOptionPickerDialog.forLogMode(
                        hostActivity,
                        theme,
                        this::refreshLoggingUi
                ).show()
        );
        exportLogSubtitle = ui.addActionRow(
                diagCard,
                "ic_nav_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Export log",
                buildExportLogSubtitle(),
                LocketTheme.COLOR_WHITE,
                () -> LocketPatchesLogger.exportLog(hostActivity)
        );
        exportLogRow = (View) exportLogSubtitle.getParent().getParent();
        clearLogsSubtitle = ui.addActionRow(
                diagCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Clear saved logs",
                buildClearLogsSubtitle(),
                LocketTheme.COLOR_WHITE,
                this::clearSavedLogs
        );
        ui.addActionRow(
                diagCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Copy debug info",
                "Copy Locket version, patch version, and toggle states for issue reports",
                LocketTheme.COLOR_WHITE,
                this::copyDebugInfo
        );
        ui.addSection(content, "DIAGNOSTICS", diagCard);
        refreshLoggingUi();

        // 4. Actions
        LinearLayout actionsCard = ui.buildCard();
        ui.addActionRow(
                actionsCard,
                "ic_refresh",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Restart Locket",
                "Apply pending JS toggle changes immediately",
                LocketTheme.COLOR_GOLD,
                this::restartApp
        );
        ui.addActionRow(
                actionsCard,
                "ic_close_v2",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                "Reset to defaults",
                "Restore all switches and options back to their default state",
                LocketTheme.COLOR_DANGER,
                () -> {
                    LocketPatchesSettings.resetToDefaults(hostActivity);
                    dismiss();
                    LocketPatchesEntry.show(hostActivity);
                }
        );
        ui.addSection(content, "ACTIONS", actionsCard);

        applyPausedVisualState(LocketPatchesSettings.isPaused());

        TextView legend = new TextView(hostActivity);
        legend.setText("LIVE = instant  •  RESTART = tap Restart  •  PATCH-TIME = baked into APK");
        legend.setTextColor(LocketTheme.COLOR_WHITE_50);
        legend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        legend.setTypeface(theme.fontMedium);
        legend.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams legendLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legendLp.topMargin = theme.dp(18);
        legend.setLayoutParams(legendLp);
        content.addView(legend);

        TextView footer = new TextView(hostActivity);
        footer.setText(
                "Locket Patches v" + BuildConfig.BUNDLE_VERSION
                        + "  •  Locket " + LocketPatchesSettings.getLocketVersion(hostActivity)
                        + "  •  " + LocketPatchesSettings.getAppliedPatchCount() + " patches"
        );
        footer.setTextColor(LocketTheme.COLOR_WHITE_50);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTypeface(theme.fontSemibold);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = theme.dp(6);
        footer.setLayoutParams(footerLp);
        content.addView(footer);

        scrollView.addView(content);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(10), theme.dp(16), theme.dp(14));

        View logoBadge = ui.buildIconBadge(
                "ic_locket_logomark", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(34), theme.dp(19));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
        logoLp.rightMargin = theme.dp(12);
        logoBadge.setLayoutParams(logoLp);
        header.addView(logoBadge);

        TextView title = new TextView(hostActivity);
        title.setText("Locket Patches");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        headerPausedPill = ui.buildPill("PAUSED", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD);
        LinearLayout.LayoutParams pausedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pausedLp.rightMargin = theme.dp(10);
        headerPausedPill.setLayoutParams(pausedLp);
        headerPausedPill.setVisibility(LocketPatchesSettings.isPaused() ? View.VISIBLE : View.GONE);
        header.addView(headerPausedPill);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(34), theme.dp(16));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);

        return header;
    }

    private View buildRestartBanner() {
        LinearLayout banner = new LinearLayout(hostActivity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(10), theme.dp(10), theme.dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(hostActivity);
        label.setText("Restart Locket to apply changes");
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(hostActivity);
        btn.setText("Restart");
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(16), theme.dp(7), theme.dp(16), theme.dp(7));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(18));
        btn.setBackground(btnBg);
        btn.setOnClickListener(v -> restartApp());
        banner.addView(btn);

        return banner;
    }

    private void showRestartBanner() {
        LocketPatchesSettings.markPendingRestart();
        if (restartBanner != null) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    private void applyPausedVisualState(boolean paused) {
        if (headerPausedPill != null) {
            headerPausedPill.setVisibility(paused ? View.VISIBLE : View.GONE);
        }
        float targetAlpha = paused ? 0.45f : 1.0f;
        for (View row : pauseAffectedRows) {
            row.setAlpha(targetAlpha);
        }
        for (LocketPatchFeature feature : featureOptionGroups.keySet()) {
            updateFeatureOptionRowStates(feature);
        }
    }

    private void updateFeatureOptionRowStates(LocketPatchFeature feature) {
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group == null) {
            return;
        }
        boolean active = !feature.isToggleable()
                || (!LocketPatchesSettings.isPaused() && LocketPatchesSettings.isEnabled(feature));
        group.setActive(active);
    }

    private String buildExportLogSubtitle() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (mode == LocketPatchesLogger.LogMode.OFF) {
            return "Enable diagnostic logging above to record & export logs";
        }
        if (mode == LocketPatchesLogger.LogMode.DETAILED) {
            return "Save & share verbose hook, bridge, video & crash traces";
        }
        return "Save & share diagnostic log, toggle states, crash history, and recent logcat";
    }

    private String buildClearLogsSubtitle() {
        if (LocketPatchesSettings.getLogMode() == LocketPatchesLogger.LogMode.OFF) {
            return "Logging disabled — no bug logs stored";
        }
        return LocketPatchesLogger.formatSavedLogSize() + " — erase local diagnostic history";
    }

    private void refreshLoggingUi() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (logModeChip != null) {
            logModeChip.setText(mode.label);
        }
        if (exportLogSubtitle != null) {
            exportLogSubtitle.setText(buildExportLogSubtitle());
        }
        if (exportLogRow != null) {
            exportLogRow.setAlpha(mode == LocketPatchesLogger.LogMode.OFF ? 0.45f : 1.0f);
        }
        if (clearLogsSubtitle != null) {
            clearLogsSubtitle.setText(buildClearLogsSubtitle());
        }
    }

    private void clearSavedLogs() {
        LocketPatchesLogger.clearLogs(() -> hostActivity.runOnUiThread(() -> {
            if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            if (clearLogsSubtitle != null) {
                clearLogsSubtitle.setText(buildClearLogsSubtitle());
            }
            Toast.makeText(hostActivity, "Cleared saved logs", Toast.LENGTH_SHORT).show();
        }));
    }

    private void copyDebugInfo() {
        try {
            ClipboardManager clipboard = (ClipboardManager) hostActivity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(
                        "Locket Patches Debug Info",
                        LocketPatchesSettings.buildDebugSummary(hostActivity)
                ));
                Toast.makeText(hostActivity, "Copied debug info", Toast.LENGTH_SHORT).show();
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable in restricted context.
        }
    }

    private void restartApp() {
        LocketPatchesLogger.info("Dialog", "User triggered Restart Locket");
        LocketPatchesSettings.clearPendingRestart();
        dismiss();
        Intent launch = hostActivity.getPackageManager()
                .getLaunchIntentForPackage(hostActivity.getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            hostActivity.startActivity(launch);
        }
        hostActivity.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(110);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dy = event.getRawY() - dragStartRawY;
                    if (dy > theme.dp(6)) {
                        isDraggingSheet = true;
                    }
                    if (isDraggingSheet) {
                        sheetContainer.setTranslationY(Math.max(0f, dy));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    isDraggingSheet = false;
                    if (dy >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .alpha(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                }
                default:
                    return false;
            }
        });
    }
}
