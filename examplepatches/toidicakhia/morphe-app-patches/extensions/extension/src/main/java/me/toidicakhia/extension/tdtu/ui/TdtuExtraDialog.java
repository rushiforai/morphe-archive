package me.toidicakhia.extension.tdtu.ui;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.appwidget.AppWidgetManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.shared.settings.BoolSetting;
import me.toidicakhia.extension.shared.settings.StringSetting;
import me.toidicakhia.extension.tdtu.TdtuExtraEntry;
import me.toidicakhia.extension.tdtu.TdtuLiveBridge;
import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuWindowHook;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreenKit;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets;

/**
 * Material 3 Expressive bottom sheet for configuring TDTU Student Morphe patches at runtime,
 * including the embedded Theme Studio (palette, mode, language, expressive motion).
 */
@SuppressWarnings("deprecation")
public final class TdtuExtraDialog extends Dialog {

    public static final String CREDITS_MAINTAINER_NAME = "Akira";
    public static final String CREDITS_MAINTAINER_HANDLE = "@RyuuseiAkira";
    public static final String CREDITS_MAINTAINER_URL = "https://github.com/RyuuseiAkira";
    public static final String CREDITS_OWNER_NAME = "toidicakhia";
    public static final String CREDITS_OWNER_URL = "https://github.com/toidicakhia";
    public static final String CREDITS_COLLABORATOR_NAME = "dinokhoa";
    public static final String CREDITS_COLLABORATOR_HANDLE = "@n0td1n0kh0a";
    public static final String CREDITS_COLLABORATOR_URL = "https://github.com/n0td1n0kh0a";
    public static final String CREDITS_GITHUB_URL = "https://github.com/toidicakhia/morphe-app-patches";
    public static final String CREDITS_GITHUB_DISPLAY = "github.com/toidicakhia/morphe-app-patches";
    public static final String CREDITS_CALENDULA_TITLE = "Calendula by Jean-Luc Makiola";
    public static final String CREDITS_CALENDULA_URL = "https://codeberg.org/jlmakiola/calendula";
    public static final String CREDITS_CALENDULA_DISPLAY =
            "Copyright (C) 2026 Jean-Luc Makiola\ncodeberg.org/jlmakiola/calendula";
    public static final String CREDITS_DISCORD_HANDLE = "_4k1ra1310";

    private static final int SCROLL_BASE_BOTTOM_PADDING_DP = 20;

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private static final int[] TRACKED_PATCH_BITS = {
            TdtuRuntimeConfig.BIT_KEEP_SCREEN_ON,
            TdtuRuntimeConfig.BIT_DISABLE_UPDATES,
            TdtuRuntimeConfig.BIT_NOTIFICATION_FIX,
            TdtuRuntimeConfig.BIT_SETTINGS_MENU,
            TdtuRuntimeConfig.BIT_M3E_UI,
            TdtuRuntimeConfig.BIT_WIDGETS,
    };

    private static final String[] TRACKED_PATCH_LABELS = {
            "Keep screen awake",
            "Disable in-app update prompts",
            "Fix notification channels",
            "Patches settings menu",
            "Material 3 Expressive UI",
            "Home screen schedule widgets",
    };

    private static final String[] TRACKED_PATCH_LABELS_VI = {
            "Gi\u1eef m\u00e0n h\u00ecnh s\u00e1ng",
            "T\u1eaft nh\u1eafc c\u1eadp nh\u1eadt",
            "S\u1eeda k\u00eanh th\u00f4ng b\u00e1o",
            "Menu c\u00e0i \u0111\u1eb7t b\u1ea3n v\u00e1",
            "Giao di\u1ec7n Material 3 Expressive",
            "Widget l\u1ecbch h\u1ecdc m\u00e0n h\u00ecnh ch\u00ednh",
    };

    private interface OnToggleChanged {
        void onChanged(boolean checked);
    }

    private final Activity activity;
    private WeakReference<Dialog> activeChildDialogRef = new WeakReference<>(null);

    private M3eColorScheme scheme;
    private LinearLayout rootSheet;
    private M3eComponents.MaxHeightScrollView scrollView;
    private View restartBanner;
    private LinearLayout widgetsSection; // Null without the widgets patch.
    private boolean pendingRestart;
    private boolean lastCompactLandscape;
    private boolean scrollViewCompactLandscape;

    public TdtuExtraDialog(Activity activity) {
        super(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        this.activity = activity;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        rebuildSheet();
    }

    @Override
    public void show() {
        if (!isActivityAlive()) {
            return;
        }
        try {
            super.show();
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onStop() {
        dismissChildDialog();
        super.onStop();
    }

    @Override
    public void dismiss() {
        dismissChildDialog();
        super.dismiss();
    }

    private boolean isActivityAlive() {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private boolean isVi() {
        return TdtuM3eStrings.isVietnamese();
    }

    private int dp(float value) {
        return M3eComponents.dp(activity, value);
    }

    private M3eColorScheme resolveLiveScheme() {
        try {
            M3eColorScheme resolved = TdtuM3eHost.resolveScheme(activity);
            if (resolved != null) {
                return resolved;
            }
        } catch (Throwable ignored) {
        }
        return M3eColorScheme.resolve(
                activity,
                TdtuRuntimeConfig.m3eColorScheme,
                TdtuRuntimeConfig.m3eThemeMode,
                TdtuRuntimeConfig.isSystemNight(activity)
        );
    }

    private void trackChildDialog(Dialog child) {
        dismissChildDialog();
        if (child != null) {
            activeChildDialogRef = new WeakReference<>(child);
        }
    }

    private void dismissChildDialog() {
        Dialog child = activeChildDialogRef.get();
        activeChildDialogRef = new WeakReference<>(null);
        if (child != null) {
            try {
                if (child.isShowing()) {
                    child.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void rebuildSheet() {
        if (!isActivityAlive()) {
            return;
        }
        final int savedScrollY = scrollView != null ? scrollView.getScrollY() : 0;
        final boolean vi = isVi();
        final boolean compactLandscape = M3eComponents.isCompactLandscape(activity);
        lastCompactLandscape = compactLandscape;
        scheme = resolveLiveScheme();

        if (rootSheet == null) {
            rootSheet = M3eComponents.col(activity);
            int hPad = dp(16);
            rootSheet.setPadding(hPad, dp(10), hPad, dp(SCROLL_BASE_BOTTOM_PADDING_DP));
            rootSheet.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                if (!isActivityAlive() || !isShowing() || rootSheet == null) {
                    return;
                }
                boolean nowCompact = M3eComponents.isCompactLandscape(activity);
                if (nowCompact != lastCompactLandscape) {
                    lastCompactLandscape = nowCompact;
                    rootSheet.post(() -> {
                        if (isActivityAlive() && isShowing()) {
                            rebuildSheet();
                        }
                    });
                }
            });
            setContentView(rootSheet);
            M3eComponents.configureSheetWindow(
                    this, activity, rootSheet, dp(SCROLL_BASE_BOTTOM_PADDING_DP), scheme.scrim, !scheme.isDark);
        } else {
            rootSheet.removeAllViews();
            updateWindowDim(scheme.scrim);
        }

        rootSheet.setBackground(M3eBlur.createAsymmetricGlassBackground(
                activity, scheme, scheme.surfaceContainerLow, 32f, 32f, 0f, 0f));
        rootSheet.addView(M3eComponents.createDragHandle(activity, scheme));
        rootSheet.addView(buildHeader(vi));

        restartBanner = buildRestartBanner(vi);
        restartBanner.setVisibility(pendingRestart ? View.VISIBLE : View.GONE);
        rootSheet.addView(restartBanner);

        if (scrollView == null || scrollViewCompactLandscape != compactLandscape) {
            scrollView = new M3eComponents.MaxHeightScrollView(activity, compactLandscape ? 0.72f : 0.80f);
            scrollView.setVerticalScrollBarEnabled(false);
            scrollView.setVerticalFadingEdgeEnabled(true);
            scrollView.setFadingEdgeLength(dp(20));
            scrollViewCompactLandscape = compactLandscape;
        } else {
            scrollView.removeAllViews();
        }

        LinearLayout body = M3eComponents.col(activity);
        body.setPadding(0, dp(4), 0, dp(8));

        boolean firstSection = true;
        // 1. Material 3 Expressive Design & Theme Studio
        if (TdtuRuntimeConfig.m3eUiEnabled) {
            addSectionHeader(body, vi ? "Giao di\u1ec7n M3E" : "Material 3 Expressive", false);
            body.addView(buildThemeStudioSection(vi));
            firstSection = false;
        }

        // 2. Display & System
        addSectionHeader(body, vi ? "Hi\u1ec3n th\u1ecb & H\u1ec7 th\u1ed1ng" : "Display & System", !firstSection);
        body.addView(buildDisplayAndSystemSection(vi));

        // 3. Home screen widgets
        if ((TdtuRuntimeConfig.appliedPatchesMask & TdtuRuntimeConfig.BIT_WIDGETS) != 0) {
            widgetsSection = M3eComponents.col(activity);
            fillWidgetsSection();
            body.addView(widgetsSection, M3eComponents.matchWrap());
        }

        // 4. Notifications
        addSectionHeader(body, vi ? "Th\u00f4ng b\u00e1o h\u1ec7 th\u1ed1ng" : "Notifications", true);
        body.addView(buildNotificationsSection(vi));

        // 5. Runtime Patches
        addSectionHeader(body, vi ? "B\u1ea3n v\u00e1 \u0111ang ho\u1ea1t \u0111\u1ed9ng" : "Runtime Patches", true);
        body.addView(buildPatchesSummaryCard(vi));

        // 6. Actions
        addSectionHeader(body, vi ? "H\u00e0nh \u0111\u1ed9ng" : "Actions", true);
        body.addView(buildActionsSection(vi));

        // 7. Credits
        addSectionHeader(body, TdtuM3eStrings.get("credits_section", vi), true);
        body.addView(buildCreditsSection(vi));

        scrollView.addView(body, M3eComponents.matchWrap());
        rootSheet.addView(scrollView, M3eComponents.matchWrap());

        if (savedScrollY > 0) {
            final M3eComponents.MaxHeightScrollView sv = scrollView;
            sv.post(() -> sv.scrollTo(0, savedScrollY));
        }
    }

    private void updateWindowDim(int scrimColor) {
        M3eBlur.applySheetWindowBlur(getWindow(), activity, scrimColor);
        if (scheme != null) {
            boolean isLight = !scheme.isDark;
            M3eComponents.applySheetLightDim(getWindow(), isLight);
            M3eComponents.applySheetSystemBars(getWindow(), isLight);
        }
    }

    private void addSectionHeader(LinearLayout body, String title, boolean topSpace) {
        TextView header = M3eTypography.text(
                activity, title, M3eTypography.Role.TITLE_SMALL, scheme.primary);
        header.setPadding(dp(4), 0, dp(4), 0);
        if (Build.VERSION.SDK_INT >= 28) {
            header.setAccessibilityHeading(true);
        }
        body.addView(header, M3eComponents.marginLp(
                MATCH, WRAP, 0, dp(topSpace ? 20 : 8), 0, dp(8)));
    }

    private View buildHeader(boolean vi) {
        boolean compactLandscape = M3eComponents.isCompactLandscape(activity);
        LinearLayout header = M3eComponents.hRow(activity);
        header.setPadding(dp(2), dp(compactLandscape ? 4 : 8), 0, dp(compactLandscape ? 4 : 10));

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                activity, M3eShapes.ShapeType.COOKIE_7, scheme.primaryContainer);
        badge.setIcon(M3eIcons.get(activity, M3eIcons.Icon.TUNE, 20f, scheme.onPrimaryContainer), 0.50f);
        header.addView(badge, M3eComponents.marginLp(dp(42), dp(42), 0, 0, dp(12), 0));

        LinearLayout titleCol = M3eComponents.col(activity);
        LinearLayout titleRow = M3eComponents.hRow(activity);
        TextView titleView = M3eTypography.text(
                activity,
                "TDTU Patches",
                compactLandscape ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_MEDIUM,
                scheme.onSurface
        );
        titleView.setMaxLines(2);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        if (Build.VERSION.SDK_INT >= 28) {
            titleView.setAccessibilityHeading(true);
        }
        titleRow.addView(titleView, new LinearLayout.LayoutParams(0, WRAP, 1f));

        TextView versionPill = M3eComponents.createPill(
                activity,
                "v" + BuildConfig.BUNDLE_VERSION,
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                true
        );
        titleRow.addView(versionPill, M3eComponents.marginLp(WRAP, WRAP, dp(8), 0, 0, 0));
        titleCol.addView(titleRow, M3eComponents.matchWrap());
        header.addView(titleCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        FrameLayout closeBtn = new FrameLayout(activity);
        int closeSize = dp(M3eComponents.MIN_TOUCH_TARGET_DP);
        closeBtn.setClickable(true);
        closeBtn.setFocusable(true);
        closeBtn.setContentDescription(vi ? "\u0110\u00f3ng" : "Close");
        closeBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 30)),
                M3eShapes.pill(scheme.surfaceContainerHigh),
                M3eShapes.pill(Color.WHITE)
        ));
        ImageView closeIcon = new ImageView(activity);
        closeIcon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CLOSE, 20f, scheme.onSurfaceVariant));
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(dp(20), dp(20));
        iconLp.gravity = Gravity.CENTER;
        closeBtn.addView(closeIcon, iconLp);
        M3eMotion.attachSpringPress(closeBtn, 0.92f);
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn, M3eComponents.marginLp(closeSize, closeSize, dp(8), 0, 0, 0));
        return header;
    }

    private View buildRestartBanner(boolean vi) {
        LinearLayout banner = M3eComponents.hRow(activity);
        banner.setBackground(M3eShapes.roundedRect(activity, scheme.tertiaryContainer, 24f));
        banner.setPadding(dp(16), dp(10), dp(10), dp(10));
        banner.setLayoutParams(M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, dp(10)));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.REFRESH, 18f, scheme.onTertiaryContainer));
        banner.addView(icon, M3eComponents.marginLp(dp(18), dp(18), 0, 0, dp(10), 0));

        TextView msg = M3eTypography.text(
                activity,
                vi ? "C\u1ea7n kh\u1edfi \u0111\u1ed9ng l\u1ea1i \u0111\u1ec3 \u00e1p d\u1ee5ng \u0111\u1ea7y \u0111\u1ee7"
                        : "Restart required for full effect",
                M3eTypography.Role.LABEL_LARGE,
                scheme.onTertiaryContainer
        );
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        msgLp.rightMargin = dp(10);
        banner.addView(msg, msgLp);

        TextView restartBtn = M3eTypography.text(
                activity,
                vi ? "Kh\u1edfi \u0111\u1ed9ng l\u1ea1i" : "Restart now",
                M3eTypography.Role.LABEL_LARGE,
                scheme.onTertiary
        );
        restartBtn.setSingleLine(true);
        restartBtn.setGravity(Gravity.CENTER);
        restartBtn.setMinimumHeight(dp(M3eComponents.MIN_TOUCH_TARGET_DP));
        restartBtn.setMinimumWidth(dp(M3eComponents.MIN_TOUCH_TARGET_DP));
        restartBtn.setPadding(dp(16), dp(8), dp(16), dp(8));
        restartBtn.setClickable(true);
        restartBtn.setFocusable(true);
        restartBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onTertiary, 36)),
                M3eShapes.pill(scheme.tertiary),
                M3eShapes.pill(Color.WHITE)
        ));
        M3eMotion.attachSpringPress(restartBtn, 0.94f);
        restartBtn.setOnClickListener(v -> TdtuExtraEntry.restartApp(activity));
        banner.addView(restartBtn, M3eComponents.wrapWrap());
        return banner;
    }

    private void showRestartBanner() {
        pendingRestart = true;
        if (restartBanner != null) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    // --- 1. Material 3 Expressive Design & Theme Studio ---

    private View buildThemeStudioSection(boolean vi) {
        LinearLayout section = M3eComponents.col(activity);

        section.addView(buildM3eHeroToggleCard(vi),
                M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, dp(12)));

        section.addView(buildPaletteGrid(vi),
                M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, dp(12)));

        section.addView(buildModeSelector(vi),
                M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, dp(12)));

        section.addView(buildLanguageSelector(vi),
                M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, dp(12)));

        M3eComponents.SegmentedListContainer customList =
                new M3eComponents.SegmentedListContainer(activity, scheme);

        addToggleRow(
                customList,
                M3eIcons.Icon.SPARKLE,
                scheme.primary,
                vi ? "Chuy\u1ec3n \u0111\u1ed9ng Expressive" : "Expressive motion",
                vi ? "Hi\u1ec7u \u1ee9ng l\u00f2 xo, bi\u1ebfn \u0111\u1ed5i h\u00ecnh kh\u1ed1i v\u00e0 ph\u1ea3n h\u1ed3i ch\u1ea1m"
                        : "Spring physics, morphing shapes, and press feedback",
                false,
                TdtuRuntimeConfig.m3eExpressiveMotion,
                TdtuPreferences.M3E_EXPRESSIVE_MOTION,
                checked -> {
                    M3eMotion.expressiveMotionEnabled = checked;
                    notifyM3eThemeChanged();
                }
        );

        addToggleRow(
                customList,
                M3eIcons.Icon.EYE_OFF,
                scheme.primary,
                TdtuM3eStrings.get("me_mask_avatar_title"),
                TdtuM3eStrings.get("me_mask_avatar_sub"),
                false,
                TdtuRuntimeConfig.m3eMaskMeAvatar,
                TdtuPreferences.M3E_MASK_ME_AVATAR,
                checked -> notifyM3eThemeChanged()
        );

        addToggleRow(
                customList,
                M3eIcons.Icon.NEWS,
                scheme.primary,
                TdtuM3eStrings.get("news_toggle_title"),
                TdtuM3eStrings.get("news_toggle_sub"),
                false,
                TdtuRuntimeConfig.m3eShowNews,
                TdtuPreferences.M3E_SHOW_NEWS,
                checked -> notifyM3eThemeChanged()
        );

        final TextView[] blurValueHolder = new TextView[1];
        View blurRow = M3eComponents.buildValueRow(
                activity,
                scheme,
                M3eIcons.Icon.BRIGHTNESS,
                scheme.primary,
                TdtuM3eStrings.get("blur_title"),
                TdtuM3eStrings.get("blur_sub"),
                formatBlurLevelLabel(TdtuRuntimeConfig.m3eBlurLevel),
                blurValueHolder,
                false
        );
        customList.addRow(blurRow, v -> openBlurLevelPicker(blurValueHolder[0], vi));

        final TextView[] refreshIntervalHolder = new TextView[1];
        View refreshIntervalRow = M3eComponents.buildValueRow(
                activity,
                scheme,
                M3eIcons.Icon.CLOCK,
                scheme.primary,
                vi ? "T\u1ea7n su\u1ea5t l\u00e0m m\u1edbi API" : "API refresh interval",
                vi ? "Chu k\u1ef3 t\u1ef1 \u0111\u1ed9ng l\u00e0m m\u1edbi d\u1eef li\u1ec7u n\u1ec1n"
                        : "Automatic background cache refresh interval",
                formatRefreshIntervalLabel(TdtuRuntimeConfig.m3eRefreshIntervalMinutes, vi),
                refreshIntervalHolder,
                false
        );
        customList.addRow(refreshIntervalRow, v -> openRefreshIntervalPicker(refreshIntervalHolder[0], vi));

        final TextView[] defaultSemesterHolder = new TextView[1];
        View defaultSemesterRow = M3eComponents.buildValueRow(
                activity,
                scheme,
                M3eIcons.Icon.CALENDAR,
                scheme.primary,
                vi ? "H\u1ecdc k\u1ef3 m\u1eb7c \u0111\u1ecbnh" : "Default semester",
                vi ? "T\u1ef1 \u0111\u1ed9ng ch\u1ecdn n\u0103m h\u1ecdc hi\u1ec7n t\u1ea1i theo l\u1ecbch"
                        : "Auto-selects the current academic year",
                formatDefaultSemesterLabel(TdtuRuntimeConfig.m3eDefaultSemester, vi),
                defaultSemesterHolder,
                false
        );
        customList.addRow(defaultSemesterRow, v -> openDefaultSemesterPicker(defaultSemesterHolder[0], vi));

        section.addView(customList, M3eComponents.matchWrap());
        return section;
    }

    private View buildM3eHeroToggleCard(boolean vi) {
        LinearLayout card = M3eComponents.hRow(activity);
        card.setMinimumHeight(dp(76));
        card.setPadding(dp(16), dp(14), dp(14), dp(14));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 28)),
                M3eShapes.roundedRect(activity, scheme.primaryContainer, 28f),
                M3eShapes.roundedRect(activity, Color.WHITE, 28f)
        ));

        M3eShapes.ExpressiveShapeView shapeIcon = new M3eShapes.ExpressiveShapeView(
                activity, M3eShapes.ShapeType.COOKIE_4, scheme.primary);
        shapeIcon.setIcon(M3eIcons.get(activity, M3eIcons.Icon.SPARKLE, 18f, scheme.onPrimary), 0.50f);
        card.addView(shapeIcon, M3eComponents.marginLp(dp(40), dp(40), 0, 0, dp(12), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        textCol.addView(M3eTypography.text(
                activity,
                vi ? "Giao di\u1ec7n Material 3 Expressive" : "Material 3 Expressive UI",
                M3eTypography.Role.TITLE_SMALL,
                scheme.onPrimaryContainer
        ));
        TextView sub = M3eTypography.text(
                activity,
                vi ? "Chuy\u1ec3n tr\u1ef1c ti\u1ebfp gi\u1eefa MD3E v\u00e0 Flutter c\u1ed5 \u0111i\u1ec3n"
                        : "Switch live between MD3E and Classic Flutter",
                M3eTypography.Role.BODY_SMALL,
                M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 220)
        );
        textCol.addView(sub, M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0));
        card.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        boolean m3eActive = TdtuRuntimeConfig.m3eStartInExpressiveUi;
        try {
            m3eActive = TdtuM3eHost.isExpressiveUiVisible(activity);
        } catch (Throwable ignored) {
        }
        final M3eComponents.ExpressiveSwitch sw = new M3eComponents.ExpressiveSwitch(activity, scheme);
        sw.setChecked(m3eActive, false);
        sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        sw.setOnCheckedChangeListener((s, checked) -> {
            TdtuPreferences.M3E_ENABLED.set(activity, checked);
            TdtuPreferences.syncToRuntimeConfig();
            try {
                TdtuM3eHost.setExpressiveUiVisible(activity, checked);
            } catch (Throwable ignored) {
            }
        });
        card.addView(sw, M3eComponents.marginLp(WRAP, WRAP, dp(10), 0, 0, 0));
        M3eComponents.applySwitchRowAccessibility(card, sw);

        M3eMotion.attachSpringPress(card, 0.975f);
        card.setOnClickListener(v -> sw.performClick());
        return card;
    }

    private View buildPaletteGrid(boolean vi) {
        M3eColorScheme.PaletteDescriptor[] descriptors = M3eColorScheme.getPaletteDescriptors();
        String activeId = TdtuRuntimeConfig.m3eColorScheme;

        int widthDp = 411;
        if (activity.getResources() != null && activity.getResources().getDisplayMetrics() != null) {
            float density = Math.max(0.5f, activity.getResources().getDisplayMetrics().density);
            widthDp = Math.round(activity.getResources().getDisplayMetrics().widthPixels / density);
        }
        int cols = widthDp >= 520 ? 4 : 2;

        LinearLayout grid = M3eComponents.col(activity);
        int gap = dp(cols == 4 ? 8 : 10);

        for (int i = 0; i < descriptors.length; i += cols) {
            LinearLayout row = M3eComponents.hRow(activity);
            for (int c = 0; c < cols; c++) {
                if (c > 0) {
                    View hGap = new View(activity);
                    row.addView(hGap, new LinearLayout.LayoutParams(gap, 1));
                }
                int idx = i + c;
                if (idx < descriptors.length) {
                    row.addView(
                            buildSwatchCard(descriptors[idx], descriptors[idx].id.equals(activeId), vi, cols == 4),
                            new LinearLayout.LayoutParams(0, WRAP, 1f)
                    );
                } else {
                    row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
                }
            }
            LinearLayout.LayoutParams rowLp = M3eComponents.matchWrap();
            if (i > 0) {
                rowLp.topMargin = gap;
            }
            grid.addView(row, rowLp);
        }
        return grid;
    }

    private View buildSwatchCard(
            final M3eColorScheme.PaletteDescriptor desc, boolean active, boolean vi, boolean compactCols
    ) {
        LinearLayout card = M3eComponents.col(activity);
        int pad = dp(compactCols ? 11 : 14);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(dp(compactCols ? 108 : 94));
        card.setClickable(true);
        card.setFocusable(true);
        card.setSelected(active);
        card.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Button");
                event.setChecked(host.isSelected());
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
                info.setCheckable(true);
                info.setChecked(host.isSelected());
            }
        });

        int bg = active ? scheme.primaryContainer : scheme.surfaceContainer;
        int stroke = active ? scheme.primary : M3eColorScheme.withAlpha(scheme.outlineVariant, 110);
        GradientDrawable cardBg = M3eShapes.roundedRectWithStroke(
                activity, bg, active ? 26f : 22f, stroke, active ? 2f : 1f);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 30)),
                cardBg,
                M3eShapes.roundedRect(activity, Color.WHITE, active ? 26f : 22f)
        ));

        LinearLayout top = M3eComponents.hRow(activity);
        int[] tones = new int[]{desc.seedColor, desc.secondaryPreview, desc.tertiaryPreview};
        for (int t = 0; t < tones.length; t++) {
            View dot = new View(activity);
            dot.setBackground(M3eShapes.pillWithStroke(
                    activity, tones[t], M3eColorScheme.withAlpha(scheme.outlineVariant, 120), 0.75f));
            LinearLayout.LayoutParams dLp = M3eComponents.marginLp(
                    dp(20), dp(20), t == 0 ? 0 : -dp(6), 0, 0, 0);
            top.addView(dot, dLp);
        }

        View flex = new View(activity);
        top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));

        if (active) {
            FrameLayout checkBadge = new FrameLayout(activity);
            checkBadge.setBackground(M3eShapes.pill(scheme.primary));
            ImageView check = new ImageView(activity);
            check.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHECK, 14f, scheme.onPrimary));
            FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(dp(14), dp(14));
            cLp.gravity = Gravity.CENTER;
            checkBadge.addView(check, cLp);
            top.addView(checkBadge, new LinearLayout.LayoutParams(dp(22), dp(22)));
        }
        card.addView(top, M3eComponents.matchWrap());

        String name = desc.id.equals(M3eColorScheme.SCHEME_DYNAMIC)
                ? "Dynamic You"
                : (vi ? desc.labelVi : desc.labelEn);
        TextView title = M3eTypography.text(
                activity,
                name,
                compactCols ? M3eTypography.Role.LABEL_LARGE : M3eTypography.Role.TITLE_SMALL,
                active ? scheme.onPrimaryContainer : scheme.onSurface
        );
        title.setMaxLines(compactCols ? 2 : 1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(title, M3eComponents.marginLp(MATCH, WRAP, 0, dp(compactCols ? 10 : 14), 0, 0));

        boolean needsApi31 = desc.requiresApi31 && Build.VERSION.SDK_INT < Build.VERSION_CODES.S;
        String sub;
        if (needsApi31) {
            sub = vi ? "C\u1ea7n Android 12+ (d\u00f9ng TDTU)" : "Android 12+ (fallback: TDTU)";
        } else if (active) {
            sub = vi ? "\u0110ang d\u00f9ng" : "Active";
        } else {
            sub = vi ? "Ch\u1ea1m \u0111\u1ec3 \u00e1p d\u1ee5ng" : "Tap to apply";
        }
        TextView subTv = M3eTypography.text(
                activity,
                sub,
                M3eTypography.Role.LABEL_SMALL,
                active ? M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 220) : scheme.onSurfaceVariant
        );
        subTv.setMaxLines(2);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(subTv, M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0));

        M3eMotion.attachSpringPress(card, 0.95f);
        card.setOnClickListener(v -> {
            if (desc.id.equals(TdtuRuntimeConfig.m3eColorScheme)) {
                return;
            }
            TdtuPreferences.M3E_COLOR_SCHEME.set(activity, desc.id);
            TdtuPreferences.syncToRuntimeConfig();
            notifyM3eThemeChanged();
            rebuildSheet();
        });
        return card;
    }

    private View buildModeSelector(boolean vi) {
        LinearLayout wrap = M3eComponents.col(activity);
        TextView lbl = M3eTypography.text(
                activity,
                vi ? "Ch\u1ebf \u0111\u1ed9 s\u00e1ng / t\u1ed1i" : "Theme mode",
                M3eTypography.Role.LABEL_LARGE,
                scheme.onSurfaceVariant
        );
        wrap.addView(lbl, M3eComponents.marginLp(MATCH, WRAP, dp(4), 0, 0, dp(6)));

        M3eComponents.ConnectedButtonGroup group =
                new M3eComponents.ConnectedButtonGroup(activity, scheme);
        List<String> labels = Arrays.asList(
                vi ? "H\u1ec7 th\u1ed1ng" : "System",
                vi ? "T\u1ed1i" : "Dark",
                vi ? "S\u00e1ng" : "Light"
        );
        List<M3eIcons.Icon> icons = Arrays.asList(
                M3eIcons.Icon.SETTINGS,
                M3eIcons.Icon.MOON,
                M3eIcons.Icon.SUN
        );
        group.setItems(labels, icons);

        String mode = TdtuRuntimeConfig.m3eThemeMode;
        int idx = 0;
        if (M3eColorScheme.MODE_DARK.equals(mode)) {
            idx = 1;
        } else if (M3eColorScheme.MODE_LIGHT.equals(mode)) {
            idx = 2;
        }
        group.setSelectedIndex(idx, false);
        group.setOnSelectedListener((index, label) -> {
            String next = M3eColorScheme.MODE_FOLLOW_SYSTEM;
            if (index == 1) {
                next = M3eColorScheme.MODE_DARK;
            } else if (index == 2) {
                next = M3eColorScheme.MODE_LIGHT;
            }
            if (next.equals(TdtuRuntimeConfig.m3eThemeMode)) {
                return;
            }
            TdtuPreferences.M3E_THEME_MODE.set(activity, next);
            TdtuPreferences.syncToRuntimeConfig();
            notifyM3eThemeChanged();
            rebuildSheet();
        });
        wrap.addView(group, M3eComponents.matchWrap());
        return wrap;
    }

    private View buildLanguageSelector(boolean vi) {
        LinearLayout wrap = M3eComponents.col(activity);
        TextView lbl = M3eTypography.text(
                activity,
                vi ? "Ng\u00f4n ng\u1eef" : "Language",
                M3eTypography.Role.LABEL_LARGE,
                scheme.onSurfaceVariant
        );
        wrap.addView(lbl, M3eComponents.marginLp(MATCH, WRAP, dp(4), 0, 0, dp(6)));

        M3eComponents.ConnectedButtonGroup group =
                new M3eComponents.ConnectedButtonGroup(activity, scheme);
        group.setItems(new String[]{"Ti\u1ebfng Vi\u1ec7t", "English"});
        group.setSelectedIndex(vi ? 0 : 1, false);
        group.setOnSelectedListener((index, label) -> {
            String nextLang = index == 1 ? TdtuM3eStrings.LANG_EN : TdtuM3eStrings.LANG_VI;
            if (nextLang.equals(TdtuM3eStrings.getLanguage())) {
                return;
            }
            TdtuM3eSession.setLanguage(activity, nextLang);
            TdtuM3eStrings.setLanguage(nextLang);
            TdtuPreferences.M3E_LANGUAGE.set(activity, nextLang);
            TdtuPreferences.syncToRuntimeConfig();
            notifyM3eThemeChanged();
            rebuildSheet();
        });
        wrap.addView(group, M3eComponents.matchWrap());
        return wrap;
    }

    private void notifyM3eThemeChanged() {
        try {
            TdtuM3eHost.onThemePreferencesChanged(activity);
        } catch (Throwable ignored) {
        }
    }

    private void openBlurLevelPicker(final TextView valueView, boolean vi) {
        List<M3eComponents.SheetOption> options = Arrays.asList(
                new M3eComponents.SheetOption(
                        M3eBlur.LEVEL_OFF,
                        TdtuM3eStrings.get("blur_off"),
                        TdtuM3eStrings.get("blur_off_sub")),
                new M3eComponents.SheetOption(
                        M3eBlur.LEVEL_SUBTLE,
                        TdtuM3eStrings.get("blur_subtle"),
                        TdtuM3eStrings.get("blur_subtle_sub")),
                new M3eComponents.SheetOption(
                        M3eBlur.LEVEL_MEDIUM,
                        TdtuM3eStrings.get("blur_medium"),
                        TdtuM3eStrings.get("blur_medium_sub")),
                new M3eComponents.SheetOption(
                        M3eBlur.LEVEL_STRONG,
                        TdtuM3eStrings.get("blur_strong"),
                        TdtuM3eStrings.get("blur_strong_sub"))
        );
        String current = TdtuPreferences.normalizeBlurLevel(TdtuRuntimeConfig.m3eBlurLevel);
        trackChildDialog(M3eComponents.showM3eOptionSheet(
                activity,
                scheme,
                TdtuM3eStrings.get("blur_title"),
                options,
                current,
                option -> {
                    TdtuPreferences.M3E_BLUR_LEVEL.set(activity, option.value);
                    TdtuPreferences.syncToRuntimeConfig();
                    if (rootSheet != null && scheme != null) {
                        rootSheet.setBackground(M3eBlur.createAsymmetricGlassBackground(
                                activity, scheme, scheme.surfaceContainerLow, 32f, 32f, 0f, 0f));
                        M3eBlur.applySheetWindowBlur(getWindow(), activity, scheme.scrim);
                    }
                    notifyM3eThemeChanged();
                    if (valueView != null) {
                        valueView.setText(formatBlurLevelLabel(TdtuRuntimeConfig.m3eBlurLevel));
                    }
                }
        ));
    }

    private void openRefreshIntervalPicker(final TextView valueView, boolean vi) {
        List<M3eComponents.SheetOption> options = Arrays.asList(
                new M3eComponents.SheetOption("15", formatRefreshIntervalLabel(15, vi), null),
                new M3eComponents.SheetOption("30", formatRefreshIntervalLabel(30, vi), null),
                new M3eComponents.SheetOption("60", formatRefreshIntervalLabel(60, vi),
                        vi ? "M\u1eb7c \u0111\u1ecbnh" : "Default"),
                new M3eComponents.SheetOption("180", formatRefreshIntervalLabel(180, vi), null),
                new M3eComponents.SheetOption("360", formatRefreshIntervalLabel(360, vi), null),
                new M3eComponents.SheetOption("1440", formatRefreshIntervalLabel(1440, vi), null),
                new M3eComponents.SheetOption("0", formatRefreshIntervalLabel(0, vi),
                        vi ? "Ch\u1ec9 t\u1ea3i m\u1edbi khi m\u1edf app ho\u1eb7c k\u00e9o l\u00e0m m\u1edbi"
                                : "Refresh on launch or pull-to-refresh only")
        );
        Integer valid = TdtuPreferences.parseRefreshIntervalMinutes(
                String.valueOf(TdtuRuntimeConfig.m3eRefreshIntervalMinutes));
        String current = String.valueOf(valid != null ? valid : 60);
        trackChildDialog(M3eComponents.showM3eOptionSheet(
                activity,
                scheme,
                vi ? "T\u1ea7n su\u1ea5t l\u00e0m m\u1edbi API" : "API refresh interval",
                options,
                current,
                option -> {
                    TdtuPreferences.M3E_REFRESH_INTERVAL.set(activity, option.value);
                    TdtuPreferences.syncToRuntimeConfig();
                    notifyM3eThemeChanged();
                    if (valueView != null) {
                        valueView.setText(formatRefreshIntervalLabel(
                                TdtuRuntimeConfig.m3eRefreshIntervalMinutes, vi));
                    }
                }
        ));
    }

    private void openDefaultSemesterPicker(final TextView valueView, boolean vi) {
        List<M3eComponents.SheetOption> options = Arrays.asList(
                new M3eComponents.SheetOption("auto", formatDefaultSemesterLabel("auto", vi),
                        vi ? "T\u1ef1 \u0111\u1ed9ng theo ng\u00e0y v\u00e0 tu\u1ea7n h\u1ecdc hi\u1ec7n t\u1ea1i"
                                : "Follow current date and active week"),
                new M3eComponents.SheetOption("hk1", formatDefaultSemesterLabel("hk1", vi),
                        vi ? "H\u1ecdc k\u1ef3 1 \u2022 T\u1ef1 \u0111\u1ed9ng ch\u1ecdn n\u0103m h\u1ecdc"
                                : "Semester 1 \u2022 Auto academic year"),
                new M3eComponents.SheetOption("hk2", formatDefaultSemesterLabel("hk2", vi),
                        vi ? "H\u1ecdc k\u1ef3 2 \u2022 T\u1ef1 \u0111\u1ed9ng ch\u1ecdn n\u0103m h\u1ecdc"
                                : "Semester 2 \u2022 Auto academic year"),
                new M3eComponents.SheetOption("hk3", formatDefaultSemesterLabel("hk3", vi),
                        vi ? "H\u1ecdc k\u1ef3 h\u00e8 \u2022 T\u1ef1 \u0111\u1ed9ng ch\u1ecdn n\u0103m h\u1ecdc"
                                : "Summer semester \u2022 Auto academic year")
        );
        String current = TdtuPreferences.normalizeDefaultSemester(TdtuRuntimeConfig.m3eDefaultSemester);
        trackChildDialog(M3eComponents.showM3eOptionSheet(
                activity,
                scheme,
                vi ? "H\u1ecdc k\u1ef3 m\u1eb7c \u0111\u1ecbnh" : "Default semester",
                options,
                current,
                option -> {
                    TdtuPreferences.M3E_DEFAULT_SEMESTER.set(activity, option.value);
                    TdtuPreferences.syncToRuntimeConfig();
                    notifyM3eThemeChanged();
                    if (valueView != null) {
                        valueView.setText(formatDefaultSemesterLabel(
                                TdtuRuntimeConfig.m3eDefaultSemester, vi));
                    }
                }
        ));
    }

    // --- 2. Display & System ---

    private View buildDisplayAndSystemSection(boolean vi) {
        M3eComponents.SegmentedListContainer list =
                new M3eComponents.SegmentedListContainer(activity, scheme);
        addToggleRow(
                list,
                M3eIcons.Icon.BRIGHTNESS,
                scheme.onSurfaceVariant,
                vi ? "Gi\u1eef m\u00e0n h\u00ecnh s\u00e1ng" : "Keep screen awake",
                vi ? "Ng\u0103n t\u1eaft m\u00e0n h\u00ecnh khi xem l\u1ecbch h\u1ecdc"
                        : "Prevent display sleep while viewing schedules",
                false,
                TdtuRuntimeConfig.keepScreenOn,
                TdtuPreferences.KEEP_SCREEN_ON,
                checked -> TdtuWindowHook.applyWindowPreferences(activity)
        );
        addToggleRow(
                list,
                M3eIcons.Icon.SHIELD,
                scheme.onSurfaceVariant,
                vi ? "T\u1eaft nh\u1eafc c\u1eadp nh\u1eadt" : "Disable in-app update prompts",
                vi ? "\u1ea8n h\u1ed9p tho\u1ea1i y\u00eau c\u1ea7u c\u1eadp nh\u1eadt c\u1eeda h\u00e0ng"
                        : "Suppress forced store version banners",
                true,
                TdtuRuntimeConfig.disableUpdatePrompts,
                TdtuPreferences.DISABLE_UPDATE_PROMPTS,
                null
        );
        return list;
    }

    // --- 3. Home screen widgets ---

    /** Widgets come and go outside the app, so look again on every return to this sheet. */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && widgetsSection != null && isActivityAlive()) {
            fillWidgetsSection();
        }
    }

    private void fillWidgetsSection() {
        widgetsSection.removeAllViews();
        M3eComponents.SegmentedListContainer list =
                new M3eComponents.SegmentedListContainer(activity, scheme);
        for (TdtuWidgets.Kind kind : TdtuWidgets.Kind.values()) {
            int[] ids = TdtuWidgets.ids(activity, kind);
            for (int i = 0; i < ids.length; i++) {
                final int id = ids[i];
                String name = TdtuM3eStrings.get(kind.nameKey);
                list.addRow(buildActionRow(
                        M3eIcons.Icon.GRID,
                        scheme.onSurface,
                        scheme.onSurfaceVariant,
                        ids.length > 1 ? name + " " + (i + 1) : name,
                        null
                ), v -> activity.startActivity(new Intent()
                        .setClassName(activity, TdtuWidgets.CONFIG_ACTIVITY_CLASS)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)));
            }
        }
        AppWidgetManager manager = AppWidgetManager.getInstance(activity);
        list.addRow(buildActionRow(
                M3eIcons.Icon.PLUS,
                scheme.onSurface,
                scheme.onSurfaceVariant,
                TdtuM3eStrings.get("widget_add"),
                null
        ), v -> {
            if (Build.VERSION.SDK_INT >= 26 && manager != null && manager.isRequestPinAppWidgetSupported()) {
                openAddWidgetPicker();
            } else {
                showWidgetLauncherInstructions();
            }
        });
        addSectionHeader(widgetsSection, TdtuM3eStrings.get("widget_section"), true);
        widgetsSection.addView(list, M3eComponents.matchWrap());
    }

    @TargetApi(26)
    private void openAddWidgetPicker() {
        List<M3eComponents.SheetOption> options = new ArrayList<>();
        for (TdtuWidgets.Kind kind : TdtuWidgets.Kind.values()) {
            options.add(new M3eComponents.SheetOption(
                    kind.name(), TdtuM3eStrings.get(kind.nameKey), null));
        }
        trackChildDialog(M3eComponents.showM3eOptionSheet(
                activity,
                scheme,
                TdtuM3eStrings.get("widget_add"),
                options,
                null,
                option -> {
                    boolean requested = AppWidgetManager.getInstance(activity).requestPinAppWidget(
                            new ComponentName(activity, TdtuWidgets.Kind.valueOf(option.value).receiver),
                            null, null);
                    if (!requested) {
                        showWidgetLauncherInstructions();
                    }
                }
        ));
    }

    private void showWidgetLauncherInstructions() {
        TextView instructions = M3eTypography.text(activity, TdtuM3eStrings.get("widget_add_launcher"),
                M3eTypography.Role.BODY_MEDIUM, scheme.onSurface);
        trackChildDialog(M3eComponents.showM3eInfoSheet(activity, scheme,
                TdtuM3eStrings.get("widget_add"), instructions, TdtuM3eStrings.get("close")));
    }

    // --- 4. Notifications ---

    private View buildNotificationsSection(boolean vi) {
        M3eComponents.SegmentedListContainer list =
                new M3eComponents.SegmentedListContainer(activity, scheme);
        addChannelInputRow(
                list,
                M3eIcons.Icon.BELL,
                vi ? "T\u00ean k\u00eanh th\u00f4ng b\u00e1o" : "Channel name",
                vi ? "T\u00ean k\u00eanh th\u00f4ng b\u00e1o" : "Notification channel name",
                vi ? "Th\u00f4ng b\u00e1o TDTU" : "TDTU Notifications",
                TdtuPreferences.NOTIFICATION_CHANNEL_NAME,
                true,
                vi
        );
        addChannelInputRow(
                list,
                M3eIcons.Icon.INFO,
                vi ? "M\u00f4 t\u1ea3 k\u00eanh th\u00f4ng b\u00e1o" : "Channel description",
                vi ? "M\u00f4 t\u1ea3 k\u00eanh th\u00f4ng b\u00e1o" : "Notification channel description",
                vi ? "Th\u00f4ng b\u00e1o t\u1eeb TDTU Student" : "Notifications from TDTU Student",
                TdtuPreferences.NOTIFICATION_CHANNEL_DESC,
                false,
                vi
        );
        return list;
    }

    private void addChannelInputRow(
            M3eComponents.SegmentedListContainer list,
            M3eIcons.Icon icon,
            String rowTitle,
            String modalTitle,
            String hint,
            StringSetting setting,
            boolean isName,
            boolean vi
    ) {
        String initial = isName
                ? TdtuRuntimeConfig.notificationChannelName
                : TdtuRuntimeConfig.notificationChannelDescription;
        final TextView[] valueHolder = new TextView[1];
        View row = M3eComponents.buildValueRow(activity, scheme,
                icon, scheme.onSurfaceVariant, rowTitle, null, initial, valueHolder, false);
        list.addRow(row, v -> {
            String current = isName
                    ? TdtuRuntimeConfig.notificationChannelName
                    : TdtuRuntimeConfig.notificationChannelDescription;
            trackChildDialog(M3eComponents.showM3eTextInputSheet(
                    activity,
                    scheme,
                    modalTitle,
                    hint,
                    current,
                    vi ? "L\u01b0u" : "Save",
                    vi ? "H\u1ee7y" : "Cancel",
                    value -> {
                        setting.set(activity, value);
                        TdtuPreferences.syncToRuntimeConfig();
                        TdtuLiveBridge.syncNotificationChannel(
                                activity,
                                TdtuRuntimeConfig.notificationChannelName,
                                TdtuRuntimeConfig.notificationChannelDescription
                        );
                        if (valueHolder[0] != null) {
                            valueHolder[0].setText(isName
                                    ? TdtuRuntimeConfig.notificationChannelName
                                    : TdtuRuntimeConfig.notificationChannelDescription);
                        }
                    }
            ));
        });
    }

    // --- 4. Runtime Patches ---

    private View buildPatchesSummaryCard(boolean vi) {
        LinearLayout card = M3eComponents.col(activity);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity,
                scheme.surfaceContainer,
                24f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 90),
                0.75f
        ));
        card.setPadding(dp(16), dp(14), dp(16), dp(16));

        int mask = TdtuRuntimeConfig.appliedPatchesMask;
        List<String> active = listTrackedPatches(mask, vi);

        LinearLayout headerLine = M3eComponents.hRow(activity);
        TextView summaryTv = M3eTypography.tabularText(
                activity, formatTrackedPatchesSummary(mask, vi), M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        headerLine.addView(summaryTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

        TextView patchTimeTag = M3eComponents.createPill(
                activity,
                vi ? "Khi v\u00e1" : "Patch-time",
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                false
        );
        headerLine.addView(patchTimeTag, M3eComponents.marginLp(WRAP, WRAP, dp(8), 0, 0, 0));
        card.addView(headerLine, M3eComponents.matchWrap());

        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < active.size(); i++) {
            if (i > 0) {
                joined.append("  \u2022  ");
            }
            joined.append(active.get(i));
        }
        String listText = joined.length() > 0
                ? joined.toString()
                : (vi ? "Ch\u01b0a ghi nh\u1eadn c\u1edd b\u1ea3n v\u00e1 n\u00e0o" : "No runtime patch flags reported");
        card.addView(
                M3eTypography.text(activity, listText, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant),
                M3eComponents.marginLp(MATCH, WRAP, 0, dp(8), 0, 0)
        );
        return card;
    }

    // --- 6. Actions ---

    private View buildActionsSection(boolean vi) {
        M3eComponents.SegmentedListContainer list =
                new M3eComponents.SegmentedListContainer(activity, scheme);
        list.addRow(buildActionRow(
                M3eIcons.Icon.REFRESH,
                scheme.onSurface,
                scheme.onSurfaceVariant,
                vi ? "Kh\u1edfi \u0111\u1ed9ng l\u1ea1i TDTU Student" : "Restart TDTU Student",
                vi ? "L\u01b0u c\u00e0i \u0111\u1eb7t v\u00e0 m\u1edf l\u1ea1i \u1ee9ng d\u1ee5ng s\u1ea1ch"
                        : "Flush settings and relaunch cleanly"
        ), v -> TdtuExtraEntry.restartApp(activity));

        list.addRow(buildActionRow(
                M3eIcons.Icon.ERROR,
                scheme.error,
                scheme.error,
                vi ? "\u0110\u1eb7t l\u1ea1i m\u1eb7c \u0111\u1ecbnh b\u1ea3n v\u00e1" : "Reset to patch defaults",
                vi ? "X\u00f3a t\u00f9y ch\u1ec9nh v\u00e0 gi\u1eef nguy\u00ean d\u1eef li\u1ec7u sinh vi\u00ean \u0111\u00e3 l\u01b0u"
                        : "Clear runtime overrides while keeping cached student data"
        ), v -> trackChildDialog(M3eComponents.showM3eConfirmSheet(
                activity,
                scheme,
                vi ? "\u0110\u1eb7t l\u1ea1i m\u1eb7c \u0111\u1ecbnh b\u1ea3n v\u00e1?" : "Reset to patch defaults?",
                vi ? "T\u1ea5t c\u1ea3 c\u00e0i \u0111\u1eb7t t\u00f9y ch\u1ec9nh s\u1ebd \u0111\u01b0\u1ee3c x\u00f3a v\u00e0 kh\u00f4i ph\u1ee5c v\u1ec1 gi\u00e1 tr\u1ecb g\u1ed1c trong APK. D\u1eef li\u1ec7u sinh vi\u00ean \u0111\u00e3 l\u01b0u s\u1ebd \u0111\u01b0\u1ee3c gi\u1eef l\u1ea1i."
                        : "All runtime setting overrides will be cleared and restored to the values baked into this patched APK. Your cached student data stays intact.",
                vi ? "\u0110\u1eb7t l\u1ea1i" : "Reset",
                vi ? "H\u1ee7y" : "Cancel",
                true,
                this::performResetToDefaults
        )));
        return list;
    }

    // --- 7. Credits ---

    private View buildCreditsLinkRow(String title, String subtitle) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setMinimumHeight(dp(60));
        row.setPadding(dp(16), dp(12), dp(14), dp(12));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.EXTERNAL, 22f, scheme.primary));
        row.addView(icon, M3eComponents.marginLp(dp(22), dp(22), 0, 0, dp(14), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        textCol.addView(
                M3eTypography.text(
                        activity,
                        title,
                        M3eTypography.Role.TITLE_SMALL,
                        scheme.onSurface
                ),
                M3eComponents.matchWrap()
        );
        textCol.addView(
                M3eTypography.text(
                        activity,
                        subtitle,
                        M3eTypography.Role.BODY_SMALL,
                        scheme.onSurfaceVariant
                ),
                M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0)
        );
        row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        ImageView arrow = new ImageView(activity);
        arrow.setImageDrawable(
                M3eIcons.get(activity, M3eIcons.Icon.ARROW_UP_RIGHT, 18f, scheme.onSurfaceVariant));
        row.addView(arrow, M3eComponents.marginLp(dp(18), dp(18), dp(8), 0, 0, 0));
        return row;
    }

    private View buildCreditsPersonRow(
            M3eShapes.ShapeType shape,
            int badgeBg,
            int badgeFg,
            String title,
            String role,
            String badgeText
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setMinimumHeight(dp(64));
        row.setPadding(dp(16), dp(12), dp(14), dp(12));

        M3eShapes.ExpressiveShapeView avatarBadge = new M3eShapes.ExpressiveShapeView(
                activity, shape, badgeBg);
        avatarBadge.setIcon(
                M3eIcons.get(activity, M3eIcons.Icon.PERSON, 18f, badgeFg), 0.50f);
        row.addView(avatarBadge, M3eComponents.marginLp(dp(36), dp(36), 0, 0, dp(12), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        LinearLayout titleLine = M3eComponents.hRow(activity);
        TextView titleView = M3eTypography.text(
                activity, title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        titleView.setMaxLines(2);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleLine.addView(titleView, new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (badgeText != null && !badgeText.isEmpty()) {
            TextView pill = M3eComponents.createPill(activity, badgeText, badgeBg, badgeFg, false);
            titleLine.addView(pill, M3eComponents.marginLp(WRAP, WRAP, dp(8), 0, 0, 0));
        }
        textCol.addView(titleLine, M3eComponents.matchWrap());
        textCol.addView(
                M3eTypography.text(activity, role, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant),
                M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0)
        );
        row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        ImageView arrow = new ImageView(activity);
        arrow.setImageDrawable(
                M3eIcons.get(activity, M3eIcons.Icon.ARROW_UP_RIGHT, 18f, scheme.onSurfaceVariant));
        row.addView(arrow, M3eComponents.marginLp(dp(18), dp(18), dp(8), 0, 0, 0));
        return row;
    }

    private View buildCreditsSection(boolean vi) {
        M3eComponents.SegmentedListContainer list =
                new M3eComponents.SegmentedListContainer(activity, scheme);

        // Row 1: Main & sole maintainer
        list.addRow(
                buildCreditsPersonRow(
                        M3eShapes.ShapeType.COOKIE_4,
                        scheme.primaryContainer,
                        scheme.onPrimaryContainer,
                        CREDITS_MAINTAINER_NAME + " (" + CREDITS_MAINTAINER_HANDLE + ")",
                        TdtuM3eStrings.get("credits_maintainer_role", vi),
                        TdtuM3eStrings.get("credits_maintainer_badge", vi)
                ),
                v -> openCreditsUrl(CREDITS_MAINTAINER_URL, vi));

        // Row 2: Repository owner
        list.addRow(
                buildCreditsPersonRow(
                        M3eShapes.ShapeType.CLOVER_4,
                        scheme.secondaryContainer,
                        scheme.onSecondaryContainer,
                        CREDITS_OWNER_NAME,
                        TdtuM3eStrings.get("credits_owner_role", vi),
                        null
                ),
                v -> openCreditsUrl(CREDITS_OWNER_URL, vi));

        // Row 3: Collaborator / maintainer
        list.addRow(
                buildCreditsPersonRow(
                        M3eShapes.ShapeType.COOKIE_7,
                        scheme.tertiaryContainer,
                        scheme.onTertiaryContainer,
                        CREDITS_COLLABORATOR_NAME + " (" + CREDITS_COLLABORATOR_HANDLE + ")",
                        TdtuM3eStrings.get("credits_collaborator_role", vi),
                        null
                ),
                v -> openCreditsUrl(CREDITS_COLLABORATOR_URL, vi));

        // Row 2: Patch GitHub repository
        list.addRow(
                buildCreditsLinkRow(TdtuM3eStrings.get("credits_github_title", vi), CREDITS_GITHUB_DISPLAY),
                v -> openCreditsUrl(CREDITS_GITHUB_URL, vi));

        // Row 3: Origin of the home screen widgets
        list.addRow(
                buildCreditsLinkRow(CREDITS_CALENDULA_TITLE, CREDITS_CALENDULA_DISPLAY),
                v -> openCreditsUrl(CREDITS_CALENDULA_URL, vi));

        // Row 4: Discord handle (tap to copy)
        LinearLayout discordRow = M3eComponents.hRow(activity);
        discordRow.setMinimumHeight(dp(60));
        discordRow.setPadding(dp(16), dp(12), dp(14), dp(12));

        ImageView dcIcon = new ImageView(activity);
        dcIcon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.INFO, 22f, scheme.primary));
        discordRow.addView(dcIcon, M3eComponents.marginLp(dp(22), dp(22), 0, 0, dp(14), 0));

        LinearLayout dcTextCol = M3eComponents.col(activity);
        dcTextCol.addView(
                M3eTypography.text(activity, "Discord", M3eTypography.Role.TITLE_SMALL, scheme.onSurface),
                M3eComponents.matchWrap()
        );
        dcTextCol.addView(
                M3eTypography.text(
                        activity,
                        CREDITS_DISCORD_HANDLE,
                        M3eTypography.Role.BODY_SMALL,
                        scheme.onSurfaceVariant
                ),
                M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0)
        );
        discordRow.addView(dcTextCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        TextView copyPill = M3eComponents.createPill(
                activity,
                TdtuM3eStrings.get("credits_copy_badge", vi),
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                false
        );
        discordRow.addView(copyPill, M3eComponents.marginLp(WRAP, WRAP, dp(8), 0, 0, 0));
        list.addRow(discordRow, v -> copyDiscordHandle());

        return list;
    }

    private void openCreditsUrl(String url, boolean vi) {
        if (!M3eScreenKit.openHttpUrl(activity, url)) {
            showCreditsToast(TdtuM3eStrings.get("credits_open_failed", vi));
        }
    }

    private void copyDiscordHandle() {
        try {
            Object service = activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (service instanceof ClipboardManager) {
                ((ClipboardManager) service).setPrimaryClip(
                        ClipData.newPlainText("Discord", CREDITS_DISCORD_HANDLE));
                showCreditsToast(TdtuM3eStrings.format("credits_discord_copied", CREDITS_DISCORD_HANDLE));
            }
        } catch (Throwable ignored) {
        }
    }

    private void showCreditsToast(String message) {
        if (!isActivityAlive() || message == null || message.isEmpty()) {
            return;
        }
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    private void performResetToDefaults() {
        if (!isActivityAlive()) {
            return;
        }
        TdtuPreferences.resetToBuildDefaults(activity);
        M3eMotion.expressiveMotionEnabled = TdtuRuntimeConfig.m3eExpressiveMotion;
        TdtuM3eStrings.setLanguage(TdtuRuntimeConfig.m3eLanguage);
        TdtuM3eSession.setLanguageInMemoryOnly(TdtuRuntimeConfig.m3eLanguage);
        TdtuM3eSession.clearGuestModeInMemoryOnly();
        TdtuWindowHook.applyWindowPreferences(activity);
        TdtuLiveBridge.syncNotificationChannel(
                activity,
                TdtuRuntimeConfig.notificationChannelName,
                TdtuRuntimeConfig.notificationChannelDescription
        );
        if (TdtuRuntimeConfig.m3eUiEnabled) {
            try {
                TdtuM3eHost.setExpressiveUiVisible(activity, TdtuRuntimeConfig.m3eStartInExpressiveUi);
            } catch (Throwable ignored) {
            }
            notifyM3eThemeChanged();
        }
        pendingRestart = true;
        rebuildSheet();
    }

    // --- Reusable M3E row builders ---

    private void addToggleRow(
            M3eComponents.SegmentedListContainer list,
            M3eIcons.Icon icon,
            int iconColor,
            String title,
            String subtitle,
            boolean restartRequired,
            boolean initialChecked,
            BoolSetting setting,
            OnToggleChanged afterSync
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setMinimumHeight(dp(64));
        row.setPadding(dp(16), dp(12), dp(14), dp(12));

        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 22f, iconColor));
        row.addView(iv, M3eComponents.marginLp(dp(22), dp(22), 0, 0, dp(14), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        LinearLayout titleLine = M3eComponents.hRow(activity);
        TextView titleView = M3eTypography.text(
                activity, title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        if (restartRequired) {
            titleLine.addView(titleView, new LinearLayout.LayoutParams(0, WRAP, 1f));
            TextView tag = M3eComponents.createPill(
                    activity,
                    isVi() ? "Kh\u1edfi \u0111\u1ed9ng l\u1ea1i" : "Restart",
                    scheme.tertiaryContainer,
                    scheme.onTertiaryContainer,
                    false
            );
            titleLine.addView(tag, M3eComponents.marginLp(WRAP, WRAP, dp(8), 0, 0, 0));
        } else {
            titleLine.addView(titleView, M3eComponents.matchWrap());
        }
        textCol.addView(titleLine, M3eComponents.matchWrap());

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = M3eTypography.text(
                    activity, subtitle, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            textCol.addView(subView, M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0));
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        final M3eComponents.ExpressiveSwitch sw = new M3eComponents.ExpressiveSwitch(activity, scheme);
        sw.setChecked(initialChecked, false);
        sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        sw.setOnCheckedChangeListener((s, checked) -> {
            setting.set(activity, checked);
            TdtuPreferences.syncToRuntimeConfig();
            if (restartRequired) {
                showRestartBanner();
            }
            if (afterSync != null) {
                afterSync.onChanged(checked);
            }
        });
        row.addView(sw, M3eComponents.marginLp(WRAP, WRAP, dp(10), 0, 0, 0));
        M3eComponents.applySwitchRowAccessibility(row, sw);

        // Route row taps through sw.performClick() so state toggles & listener fires exactly once.
        list.addRow(row, v -> sw.performClick());
    }

    private View buildActionRow(
            M3eIcons.Icon icon, int titleColor, int iconColor, String title, String subtitle
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setMinimumHeight(dp(60));
        row.setPadding(dp(16), dp(12), dp(14), dp(12));

        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 22f, iconColor));
        row.addView(iv, M3eComponents.marginLp(dp(22), dp(22), 0, 0, dp(14), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        textCol.addView(M3eTypography.text(activity, title, M3eTypography.Role.TITLE_SMALL, titleColor));
        if (subtitle != null && !subtitle.isEmpty()) {
            textCol.addView(
                    M3eTypography.text(activity, subtitle, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant),
                    M3eComponents.marginLp(MATCH, WRAP, 0, dp(2), 0, 0)
            );
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        ImageView chev = new ImageView(activity);
        chev.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, iconColor));
        row.addView(chev, M3eComponents.marginLp(dp(18), dp(18), dp(8), 0, 0, 0));
        return row;
    }

    // --- Public static formatting & logic API (preserved for tests) ---

    public static String formatM3eColorSchemeLabel(String scheme) {
        if (M3eColorScheme.SCHEME_DYNAMIC.equals(scheme)) {
            return "Dynamic";
        }
        for (M3eColorScheme.PaletteDescriptor desc : M3eColorScheme.getPaletteDescriptors()) {
            if (desc.id.equals(scheme)) {
                return desc.labelEn;
            }
        }
        return "TDTU Expressive";
    }

    public static String formatBlurLevelLabel(String level) {
        String normalized = TdtuPreferences.normalizeBlurLevel(level);
        switch (normalized) {
            case M3eBlur.LEVEL_OFF:
                return TdtuM3eStrings.get("blur_off");
            case M3eBlur.LEVEL_SUBTLE:
                return TdtuM3eStrings.get("blur_subtle");
            case M3eBlur.LEVEL_STRONG:
                return TdtuM3eStrings.get("blur_strong");
            case M3eBlur.LEVEL_MEDIUM:
            default:
                return TdtuM3eStrings.get("blur_medium");
        }
    }

    public static String formatM3eThemeModeLabel(String mode) {
        if ("dark".equals(mode)) {
            return "Dark";
        }
        if ("light".equals(mode)) {
            return "Light";
        }
        return "Follow system";
    }

    public static String formatDefaultSemesterLabel(String value, boolean vi) {
        String normalized = TdtuPreferences.normalizeDefaultSemester(value);
        if ("hk1".equals(normalized)) {
            return "HK1";
        }
        if ("hk2".equals(normalized)) {
            return "HK2";
        }
        if ("hk3".equals(normalized)) {
            return vi ? "HK H\u00e8" : "Summer";
        }
        return vi ? "T\u1ef1 \u0111\u1ed9ng" : "Auto";
    }

    public static String formatRefreshIntervalLabel(int minutes, boolean vi) {
        switch (minutes) {
            case 0:
                return vi ? "Ch\u1ec9 th\u1ee7 c\u00f4ng" : "Manual only";
            case 15:
                return vi ? "15 ph\u00fat" : "15 min";
            case 30:
                return vi ? "30 ph\u00fat" : "30 min";
            case 180:
                return vi ? "3 gi\u1edd" : "3 hours";
            case 360:
                return vi ? "6 gi\u1edd" : "6 hours";
            case 1440:
                return vi ? "24 gi\u1edd" : "24 hours";
            case 60:
            default:
                return vi ? "1 gi\u1edd" : "1 hour";
        }
    }

    public static List<String> listTrackedPatches(int mask, boolean vi) {
        List<String> active = new ArrayList<>();
        String[] labels = vi ? TRACKED_PATCH_LABELS_VI : TRACKED_PATCH_LABELS;
        for (int i = 0; i < TRACKED_PATCH_BITS.length; i++) {
            if ((mask & TRACKED_PATCH_BITS[i]) != 0) {
                active.add(labels[i]);
            }
        }
        return active;
    }

    public static String formatTrackedPatchesSummary(int mask, boolean vi) {
        int count = listTrackedPatches(mask, vi).size();
        if (vi) {
            return String.format(Locale.US, TdtuM3eStrings.get("patches_active_summary"),
                    count, TRACKED_PATCH_BITS.length);
        }
        return count + " of " + TRACKED_PATCH_BITS.length + " runtime patches active";
    }
}
