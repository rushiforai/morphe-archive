/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGlobalStrings;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

/**
 * Messenger X0R Studio v5 Control Hub ("Obsidian Velvet" & "Porcelain Silk").
 *
 * <p>Signature original mobile flagship interface:
 * <ul>
 *   <li>Floating frosted bottom pill navigation dock ({@code Overview} · {@code Features} · {@code System}).</li>
 *   <li>Editorial top bar with 1-tap Search jump and live Dark/Light toggle.</li>
 *   <li>Sculpted Bento Hero status card with live active counter, gradient meter, inline Master Pause
 *       stadium switch, and 3 quick-profile tiles.</li>
 *   <li>Apple/One UI 7 style Category Drill-Down navigation with jewel-tinted squircle icon medallions,
 *       22dp tonal cards, inset dividers, stadium pill switches, and full Back-stack support.</li>
 *   <li>100% pure Vietnamese & 100% pure English localization, zero external APK resources, API 26+.</li>
 * </ul>
 */
public final class MessengerSettingsDialog {
    private static final PathInterpolator EASE_OUT_CUBIC = new PathInterpolator(0.22f, 1f, 0.36f, 1f);

    private static WeakReference<Dialog> activeFallbackDialog;
    private static WeakReference<Activity> activeFallbackOwner;
    private static WeakReference<Dialog> activeChildDialog;
    private static final Map<Object, AnimTracker> TRACKERS = new IdentityHashMap<>();
    private static final Map<Activity, BackHandler> BACK_HANDLERS = new IdentityHashMap<>();

    private interface BackHandler {
        boolean onBackPressed();
    }

    private static final class AnimTracker {
        private final List<Animator> anims = new ArrayList<>();

        void start(Animator a) {
            if (a == null) return;
            anims.add(a);
            a.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) { anims.remove(animation); }
                @Override public void onAnimationCancel(Animator animation) { anims.remove(animation); }
            });
            a.start();
        }

        void cancelAll() {
            List<Animator> copy = new ArrayList<>(anims);
            anims.clear();
            for (Animator a : copy) {
                try { a.cancel(); } catch (Throwable ignored) {}
            }
        }
    }

    private static final class HubState {
        String activeTab = "overview"; // "overview" | "features" | "system"
        MessengerPatchFeature.Section drillSection = null;
        String featureFilter = "ALL";  // "ALL" | "ON" | Section.name()
        String searchQuery = "";
        boolean focusSearchNext = false;
        int pendingRestarts = 0;
        int overviewScrollY = 0;
        int detailScrollY = 0;
        int featuresScrollY = 0;
        int systemScrollY = 0;
    }

    private MessengerSettingsDialog() {}

    static boolean handleBackPress(Activity activity) {
        if (activity == null) return false;
        BackHandler h = BACK_HANDLERS.get(activity);
        return h != null && h.onBackPressed();
    }

    static void cancelAnimatorsFor(Object owner) {
        AnimTracker t = TRACKERS.remove(owner);
        if (t != null) t.cancelAll();
    }

    static void dismissActiveChildDialog() {
        Dialog c = activeChildDialog != null ? activeChildDialog.get() : null;
        activeChildDialog = null;
        if (c != null && c.isShowing()) {
            try { c.dismiss(); } catch (Throwable ignored) {}
        }
    }

    public static void dismissForActivity(Activity activity) {
        if (activity == null) return;
        AuroraComponents.dismissAllForActivity(activity);
        BACK_HANDLERS.remove(activity);
        cancelAnimatorsFor(activity);
        Activity owner = activeFallbackOwner != null ? activeFallbackOwner.get() : null;
        if (owner == activity) {
            Dialog d = activeFallbackDialog != null ? activeFallbackDialog.get() : null;
            if (d != null) {
                cancelAnimatorsFor(d);
                if (d.isShowing()) {
                    try {
                        d.setOnDismissListener(null);
                        d.dismiss();
                    } catch (Throwable ignored) {}
                }
            }
            activeFallbackDialog = null;
            activeFallbackOwner = null;
            dismissActiveChildDialog();
        } else if (activity instanceof MessengerSettingsActivity) {
            dismissActiveChildDialog();
        }
    }

    private static void showTrackedChildDialog(Dialog child) {
        dismissActiveChildDialog();
        activeChildDialog = new WeakReference<>(child);
        child.show();
    }

    public static Dialog show(final Activity activity) {
        return show(activity, null);
    }

    public static Dialog show(final Activity activity, final Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDismissCallback != null) onDismissCallback.run();
            return null;
        }
        MessengerSettings.init(activity);
        if (!(activity instanceof MessengerSettingsActivity) && onDismissCallback == null && canLaunchSettingsActivity(activity)) {
            try {
                Intent i = new Intent(activity, MessengerSettingsActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
                return null;
            } catch (Throwable t) {
                MessengerLogger.w("MessengerSettingsActivity launch fallback: " + t.getMessage());
            }
        }
        return showFallbackFullscreenDialog(activity, onDismissCallback);
    }

    private static boolean canLaunchSettingsActivity(Context ctx) {
        try {
            Intent i = new Intent(ctx, MessengerSettingsActivity.class);
            return ctx.getPackageManager().resolveActivity(i, 0) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Mounts the Studio v5 Control Hub directly onto {@link MessengerSettingsActivity}. */
    static void mountOnActivity(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MessengerSettings.init(activity);
        dismissActiveChildDialog();
        cancelAnimatorsFor(activity);

        final HubState state = new HubState();
        final AnimTracker tracker = new AnimTracker();
        TRACKERS.put(activity, tracker);

        final FrameLayout host = new FrameLayout(activity);
        activity.setContentView(host);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            boolean light = MessengerSettings.resolveUiLight(activity);
            MessengerSettingsUi ui = new MessengerSettingsUi(activity, light);
            applySystemBars(activity.getWindow(), ui);
            host.removeAllViews();
            View content = buildStudioRoot(activity, ui, state, tracker,
                    () -> {
                        if (!activity.isFinishing() && !activity.isDestroyed()) activity.finish();
                    },
                    () -> renderRef[0].run());
            host.addView(content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            applyEdgeToEdgeInsets(content);
        };
        renderRef[0].run();
    }

    private static Dialog showFallbackFullscreenDialog(final Activity activity, final Runnable onDismissCallback) {
        Dialog prior = activeFallbackDialog != null ? activeFallbackDialog.get() : null;
        if (prior != null) {
            cancelAnimatorsFor(prior);
            if (prior.isShowing()) {
                try {
                    prior.setOnDismissListener(null);
                    prior.dismiss();
                } catch (Throwable ignored) {}
            }
        }
        dismissActiveChildDialog();

        final HubState state = new HubState();
        final AnimTracker tracker = new AnimTracker();
        boolean initLight = MessengerSettings.resolveUiLight(activity);

        final Dialog dialog = new Dialog(activity,
                initLight ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        TRACKERS.put(dialog, tracker);

        final FrameLayout host = new FrameLayout(activity);
        dialog.setContentView(host);
        dialog.setOnDismissListener(d -> {
            tracker.cancelAll();
            TRACKERS.remove(dialog);
            dismissActiveChildDialog();
            Dialog cur = activeFallbackDialog != null ? activeFallbackDialog.get() : null;
            if (cur == dialog) {
                activeFallbackDialog = null;
                activeFallbackOwner = null;
            }
            refreshHostPolicies();
            if (onDismissCallback != null) onDismissCallback.run();
        });

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            boolean light = MessengerSettings.resolveUiLight(activity);
            MessengerSettingsUi ui = new MessengerSettingsUi(activity, light);
            applySystemBars(dialog.getWindow(), ui);
            host.removeAllViews();
            View content = buildStudioRoot(activity, ui, state, tracker,
                    () -> {
                        try { if (dialog.isShowing()) dialog.dismiss(); } catch (Throwable ignored) {}
                    },
                    () -> renderRef[0].run());
            host.addView(content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            applyEdgeToEdgeInsets(content);
        };
        renderRef[0].run();

        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setBackgroundDrawable(new ColorDrawable(initLight ? 0xFFF3F4F8 : 0xFF090A0F));
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        activeFallbackDialog = new WeakReference<>(dialog);
        activeFallbackOwner = new WeakReference<>(activity);
        dialog.show();
        return dialog;
    }

    static void refreshHostPolicies() {
        Activity cur = MessengerRuntime.getCurrentActivity();
        if (cur != null && !(cur instanceof MessengerSettingsActivity)) {
            MessengerRuntime.applyActivityPolicies(cur);
            MessengerAppearanceWave3Helpers.refreshMonetPalette(cur);
            if (cur.getClass().getName().endsWith(".MainActivity")) {
                MessengerRuntime.attachQuickPill(cur);
                MessengerGlassTabBar.applyOrRestore(cur);
            }
        }
    }

    @SuppressWarnings("deprecation")
    static void applySystemBars(Window window, MessengerSettingsUi ui) {
        if (window == null) return;
        try {
            AuroraMotion.applyWindowChrome(window, ui.aurora, ui.auroraConfig);
            window.setBackgroundDrawable(new ColorDrawable(ui.background));
            if (ui.light) {
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsetsController ctrl = window.getInsetsController();
                    if (ctrl != null) {
                        int lightMask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                        ctrl.setSystemBarsAppearance(lightMask, lightMask);
                    }
                } else {
                    View decor = window.getDecorView();
                    if (decor != null) {
                        int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                        decor.setSystemUiVisibility(flags);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private static void applyEdgeToEdgeInsets(final View root) {
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int left = insets.getSystemWindowInsetLeft();
            int top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight();
            int bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout != null) {
                    left = Math.max(left, cutout.getSafeInsetLeft());
                    top = Math.max(top, cutout.getSafeInsetTop());
                    right = Math.max(right, cutout.getSafeInsetRight());
                    bottom = Math.max(bottom, cutout.getSafeInsetBottom());
                }
            }
            v.setPadding(left, top, right, bottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    // ── Studio v5 Root Layout (Pages + Floating Bottom Pill Dock) ───────────

    private static View buildStudioRoot(
            final Activity activity,
            final MessengerSettingsUi ui,
            final HubState state,
            final AnimTracker tracker,
            final Runnable onClose,
            final Runnable onFullRebuild
    ) {
        final FrameLayout root = new FrameLayout(activity);
        if (AuroraConfig.hasLanguageModeStored(activity)) {
            String globalLang = AuroraConfig.getLanguageMode(activity);
            if (!globalLang.equals(MessengerSettings.getLanguage())) {
                MessengerSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(root, AuroraI18n.resolveForAurora(activity, MessengerI18n.isVietnamese()));
        root.setBackground(ui.canvasBg());

        final int screenWdp = activity.getResources().getConfiguration().screenWidthDp;
        final int sideGutterPx = screenWdp > 680
                ? Math.max(0, (activity.getResources().getDisplayMetrics().widthPixels - ui.dp(600)) / 2)
                : 0;
        final int hPad = ui.dp(16) + sideGutterPx;
        final int bottomClearance = ui.dp(112);

        // Scrollable pages stack
        final ScrollView overviewScroll = new ScrollView(activity);
        overviewScroll.setFillViewport(true);
        overviewScroll.setClipToPadding(false);
        overviewScroll.setVerticalScrollBarEnabled(false);
        final LinearLayout overviewContent = ui.column();
        overviewContent.setPadding(hPad, ui.dp(12), hPad, bottomClearance);
        overviewScroll.addView(overviewContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(overviewScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final ScrollView detailScroll = new ScrollView(activity);
        detailScroll.setFillViewport(true);
        detailScroll.setClipToPadding(false);
        detailScroll.setVerticalScrollBarEnabled(false);
        final LinearLayout detailContent = ui.column();
        detailContent.setPadding(hPad, ui.dp(12), hPad, ui.dp(28));
        detailScroll.addView(detailContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(detailScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final ScrollView featuresScroll = new ScrollView(activity);
        featuresScroll.setFillViewport(true);
        featuresScroll.setClipToPadding(false);
        featuresScroll.setVerticalScrollBarEnabled(false);
        featuresScroll.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        featuresScroll.setFocusableInTouchMode(true);
        final LinearLayout featuresContent = ui.column();
        featuresContent.setPadding(hPad, ui.dp(12), hPad, bottomClearance);
        featuresScroll.addView(featuresContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(featuresScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final ScrollView systemScroll = new ScrollView(activity);
        systemScroll.setFillViewport(true);
        systemScroll.setClipToPadding(false);
        systemScroll.setVerticalScrollBarEnabled(false);
        final LinearLayout systemContent = ui.column();
        systemContent.setPadding(hPad, ui.dp(12), hPad, bottomClearance);
        systemScroll.addView(systemContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(systemScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Non-clickable bottom dissolve scrim so scrolling cards melt cleanly behind the floating dock
        final View bottomScrim = new View(activity);
        bottomScrim.setBackground(ui.bottomDockScrim());
        bottomScrim.setClickable(false);
        bottomScrim.setFocusable(false);
        bottomScrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(bottomScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(104), Gravity.BOTTOM));

        // Floating Bottom Stack: Contextual Restart Capsule + Frosted Pill Navigation Dock
        LinearLayout floatingBottom = ui.column();
        floatingBottom.setGravity(Gravity.CENTER_HORIZONTAL);
        floatingBottom.setPadding(ui.dp(16) + sideGutterPx, 0, ui.dp(16) + sideGutterPx, ui.dp(14));

        // Contextual Floating Restart Capsule (hidden until restart-required toggle changes)
        final LinearLayout restartCapsule = ui.row();
        restartCapsule.setBackground(ui.interactiveGradient(22));
        restartCapsule.setElevation(ui.dp(8));
        restartCapsule.setPadding(ui.dp(16), ui.dp(10), ui.dp(14), ui.dp(10));
        restartCapsule.setClickable(true);
        restartCapsule.setOnClickListener(v -> {
            hapticTick(v);
            restartMessenger(activity);
        });
        ImageView rwIv = new ImageView(activity);
        rwIv.setImageDrawable(MessengerVectorIcons.icon(activity, MessengerVectorIcons.REFRESH, ui.onAccent));
        LinearLayout.LayoutParams rwLp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
        rwLp.setMarginEnd(ui.dp(10));
        restartCapsule.addView(rwIv, rwLp);
        final TextView restartMsgTv = ui.text("", 13.5f, ui.onAccent, true);
        restartCapsule.addView(restartMsgTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView restartCta = ui.text(MessengerI18n.t("Khởi động lại", "Restart"), 13f, ui.onAccent, true);
        restartCta.setBackground(ui.shape(0x2EFFFFFF, 0, 12));
        restartCta.setPadding(ui.dp(10), ui.dp(5), ui.dp(10), ui.dp(5));
        LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rcLp.setMarginStart(ui.dp(8));
        restartCapsule.addView(restartCta, rcLp);
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.bottomMargin = ui.dp(10);
        restartCapsule.setVisibility(state.pendingRestarts > 0 ? View.VISIBLE : View.GONE);
        floatingBottom.addView(restartCapsule, capLp);

        final Runnable updateRestartCapsule = () -> {
            boolean inDetNow = "overview".equals(state.activeTab) && state.drillSection != null;
            if (state.pendingRestarts <= 0) {
                restartCapsule.setVisibility(View.GONE);
                bottomScrim.setVisibility(inDetNow ? View.GONE : View.VISIBLE);
                return;
            }
            bottomScrim.setVisibility(View.VISIBLE);
            restartMsgTv.setText(MessengerI18n.t(
                    state.pendingRestarts + " thay đổi chờ khởi động lại",
                    state.pendingRestarts + (state.pendingRestarts == 1 ? " change awaiting restart" : " changes awaiting restart")));
            if (restartCapsule.getVisibility() != View.VISIBLE) {
                restartCapsule.setVisibility(View.VISIBLE);
                restartCapsule.setAlpha(0f);
                restartCapsule.setTranslationY(ui.dp(16));
                AnimatorSet in = new AnimatorSet();
                in.playTogether(
                        ObjectAnimator.ofFloat(restartCapsule, View.ALPHA, 0f, 1f),
                        ObjectAnimator.ofFloat(restartCapsule, View.TRANSLATION_Y, ui.dp(16), 0f));
                in.setDuration(220L);
                in.setInterpolator(EASE_OUT_CUBIC);
                tracker.start(in);
            }
        };
        updateRestartCapsule.run();

        // Floating Frosted Bottom Pill Navigation Dock (3 thumb-reachable tabs, compact centered capsule)
        final LinearLayout dock = ui.row();
        dock.setBackground(ui.dockBg());
        dock.setElevation(ui.dp(ui.light ? 12 : 10));
        dock.setPadding(ui.dp(5), ui.dp(5), ui.dp(5), ui.dp(5));

        final LinearLayout[] dockTabs = new LinearLayout[3];
        final ImageView[] dockIcons = new ImageView[3];
        final TextView[] dockLabels = new TextView[3];
        final String[] tabKeys = {"overview", "features", "system"};
        final int[] tabIconKinds = {MessengerVectorIcons.HOME_BENTO, MessengerVectorIcons.SLIDERS, MessengerVectorIcons.HEX_COG};
        final String[] tabTitles = {
                MessengerI18n.t("Tổng quan", "Overview"),
                MessengerI18n.t("Tính năng", "Features"),
                MessengerI18n.t("Hệ thống", "System")
        };

        for (int i = 0; i < 3; i++) {
            LinearLayout tab = ui.row();
            tab.setGravity(Gravity.CENTER);
            tab.setMinimumHeight(ui.dp(44));
            tab.setPadding(ui.dp(8), ui.dp(7), ui.dp(8), ui.dp(7));
            tab.setClickable(true);
            tab.setFocusable(true);

            ImageView iv = new ImageView(activity);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
            ivLp.setMarginEnd(ui.dp(6));
            tab.addView(iv, ivLp);

            TextView tv = ui.text(tabTitles[i], 13f, ui.muted, true);
            tv.setMaxLines(1);
            tab.addView(tv);

            MessengerSettingsUi.attachPressSpring(tab);
            dockTabs[i] = tab;
            dockIcons[i] = iv;
            dockLabels[i] = tv;
            dock.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        int screenWidthPx = activity.getResources().getDisplayMetrics().widthPixels;
        int dockWidthPx = Math.min(Math.max(ui.dp(280), screenWidthPx - ui.dp(32)), ui.dp(360));
        floatingBottom.addView(dock, new LinearLayout.LayoutParams(
                dockWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(floatingBottom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        final Runnable preservingRebuild = () -> {
            state.overviewScrollY = overviewScroll.getScrollY();
            state.detailScrollY = detailScroll.getScrollY();
            state.featuresScrollY = featuresScroll.getScrollY();
            state.systemScrollY = systemScroll.getScrollY();
            onFullRebuild.run();
        };

        final EditText[] searchInputRef = new EditText[1];
        final Runnable[] syncVisiblePageRef = new Runnable[1];
        final Runnable[] refreshDetailRef = new Runnable[1];

        refreshDetailRef[0] = () -> {
            if (state.drillSection != null) {
                populateCategoryDetailPage(activity, ui, state, detailContent,
                        () -> {
                            state.drillSection = null;
                            syncVisiblePageRef[0].run();
                            animateSlideReveal(tracker, overviewScroll, -ui.dp(18));
                        },
                        updateRestartCapsule, preservingRebuild);
            }
        };

        syncVisiblePageRef[0] = () -> {
            boolean isOv = "overview".equals(state.activeTab);
            boolean inDetail = isOv && state.drillSection != null;
            boolean isFeat = "features".equals(state.activeTab);
            boolean isSys = "system".equals(state.activeTab);

            overviewScroll.setVisibility(isOv && !inDetail ? View.VISIBLE : View.GONE);
            detailScroll.setVisibility(inDetail ? View.VISIBLE : View.GONE);
            featuresScroll.setVisibility(isFeat ? View.VISIBLE : View.GONE);
            systemScroll.setVisibility(isSys ? View.VISIBLE : View.GONE);

            dock.setVisibility(inDetail ? View.GONE : View.VISIBLE);
            bottomScrim.setVisibility(inDetail && state.pendingRestarts <= 0 ? View.GONE : View.VISIBLE);

            if (!isFeat) {
                hideKeyboard(activity, root);
            }

            for (int i = 0; i < 3; i++) {
                boolean selected = tabKeys[i].equals(state.activeTab);
                dockTabs[i].setSelected(selected);
                dockTabs[i].setBackground(selected ? ui.cobaltGradientBg(22) : ui.interactive(0, 0, 22, ui.accent, 0));
                int fg = selected ? ui.onAccent : ui.muted;
                dockIcons[i].setImageDrawable(MessengerVectorIcons.icon(activity, tabIconKinds[i], fg));
                dockLabels[i].setTextColor(fg);
            }
        };

        // Populate all 3 destinations + drill-down if active
        Runnable jumpToSearch = () -> {
            state.activeTab = "features";
            state.drillSection = null;
            state.focusSearchNext = true;
            syncVisiblePageRef[0].run();
            animateFadeReveal(tracker, featuresScroll);
            if (searchInputRef[0] != null) {
                searchInputRef[0].requestFocus();
                showKeyboard(activity, searchInputRef[0]);
            }
        };

        populateOverviewPage(activity, ui, state, overviewContent,
                section -> {
                    state.drillSection = section;
                    state.detailScrollY = 0;
                    refreshDetailRef[0].run();
                    detailScroll.scrollTo(0, 0);
                    syncVisiblePageRef[0].run();
                    animateSlideReveal(tracker, detailScroll, ui.dp(24));
                },
                jumpToSearch, onClose, preservingRebuild);

        refreshDetailRef[0].run();

        populateFeaturesPage(activity, ui, state, tracker, featuresContent, searchInputRef,
                onClose, updateRestartCapsule, preservingRebuild);

        populateSystemPage(activity, ui, state, systemContent, onClose, preservingRebuild);

        for (int i = 0; i < 3; i++) {
            final String key = tabKeys[i];
            dockTabs[i].setOnClickListener(v -> {
                hapticTick(v);
                if ("overview".equals(key) && "overview".equals(state.activeTab) && state.drillSection != null) {
                    state.drillSection = null;
                    syncVisiblePageRef[0].run();
                    animateSlideReveal(tracker, overviewScroll, -ui.dp(18));
                    return;
                }
                if (!key.equals(state.activeTab)) {
                    state.activeTab = key;
                    syncVisiblePageRef[0].run();
                    View target = "overview".equals(key)
                            ? (state.drillSection != null ? detailScroll : overviewScroll)
                            : "features".equals(key) ? featuresScroll : systemScroll;
                    animateFadeReveal(tracker, target);
                }
            });
        }

        // Wire Activity back-stack handler cleanly
        BACK_HANDLERS.put(activity, () -> {
            if ("overview".equals(state.activeTab) && state.drillSection != null) {
                state.drillSection = null;
                syncVisiblePageRef[0].run();
                animateSlideReveal(tracker, overviewScroll, -ui.dp(18));
                return true;
            }
            if (!"overview".equals(state.activeTab)) {
                state.activeTab = "overview";
                syncVisiblePageRef[0].run();
                animateFadeReveal(tracker, overviewScroll);
                return true;
            }
            return false;
        });

        syncVisiblePageRef[0].run();

        // Restore scroll offsets seamlessly after theme/language/inline-chip rebuild
        if (state.overviewScrollY > 0) {
            final int y = state.overviewScrollY;
            overviewScroll.post(() -> overviewScroll.scrollTo(0, y));
        }
        if (state.detailScrollY > 0) {
            final int y = state.detailScrollY;
            detailScroll.post(() -> detailScroll.scrollTo(0, y));
        }
        if (state.featuresScrollY > 0) {
            final int y = state.featuresScrollY;
            featuresScroll.post(() -> featuresScroll.scrollTo(0, y));
        }
        if (state.systemScrollY > 0) {
            final int y = state.systemScrollY;
            systemScroll.post(() -> systemScroll.scrollTo(0, y));
        }

        return root;
    }

    // ── TAB 1: OVERVIEW (Editorial Hero + Status Bento + Quick Grid + Category Hub) ──

    private interface SectionClick {
        void onSectionClick(MessengerPatchFeature.Section section);
    }

    private static void populateOverviewPage(
            final Activity activity,
            final MessengerSettingsUi ui,
            final HubState state,
            final LinearLayout parent,
            final SectionClick onOpenSection,
            final Runnable onJumpToSearch,
            final Runnable onClose,
            final Runnable onFullRebuild
    ) {
        parent.removeAllViews();

        // 1. Editorial Brand Header (Left-aligned Identity + 3 Tactile Circular Action Buttons)
        LinearLayout topBar = ui.row();
        topBar.setPadding(ui.dp(2), ui.dp(2), ui.dp(2), ui.dp(10));

        ImageView logoIv = new ImageView(activity);
        logoIv.setImageDrawable(MessengerVectorIcons.createLogoDrawable(activity));
        logoIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logoIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(ui.dp(42), ui.dp(42));
        logoLp.setMarginEnd(ui.dp(12));
        topBar.addView(logoIv, logoLp);

        LinearLayout brandCol = ui.column();
        TextView brandTitle = ui.shimmerTitle("Messenger Aurora", 22f);
        brandTitle.setMaxLines(1);
        brandTitle.setAutoSizeTextTypeUniformWithConfiguration(16, 22, 1, TypedValue.COMPLEX_UNIT_SP);
        ui.add(brandCol, brandTitle, 0);

        String hostVer = getHostVersionName(activity);
        String subStr = hostVer != null && !hostVer.isEmpty()
                ? "v" + BuildConfig.BUNDLE_VERSION + "  ·  Messenger " + hostVer
                : "v" + BuildConfig.BUNDLE_VERSION;
        ui.add(brandCol, ui.text(subStr, 12f, ui.muted, false), 2);
        topBar.addView(brandCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Circular Search Button (40x40dp machined hardware rim)
        FrameLayout searchCircle = ui.circleIconButton(
                MessengerVectorIcons.SEARCH, ui.text,
                MessengerI18n.t("Tìm tính năng", "Search features"),
                v -> { hapticTick(v); onJumpToSearch.run(); });
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(ui.dp(38), ui.dp(38));
        scLp.setMarginStart(ui.dp(4));
        topBar.addView(searchCircle, scLp);

        // 1-Tap Aurora X0R Theme & Performance Studio Button
        final boolean isVi = !"en".equals(MessengerSettings.getLanguage())
                && ("vi".equals(MessengerSettings.getLanguage())
                || Locale.getDefault().getLanguage().startsWith("vi"));
        AuroraComponents.registerSecureHost(activity,
                MessengerAppLock.isLockEnabled() || MessengerAppLock.requiresWindowSecure(activity.getWindow()));
        FrameLayout studioCircle = AuroraComponents.makeIconButton(
                activity, ui.aurora, AuroraGraphics.Icon.PALETTE, ui.aurora.accentInk,
                MessengerI18n.t("Mở Aurora Theme Studio", "Open Aurora Theme Studio"),
                v -> {
                    hapticTick(v);
                    AuroraThemeStudioDialog.show(activity, MessengerSettingsUi.brandSpec(activity), isVi, onFullRebuild);
                });
        studioCircle.setBackground(ui.interactive(ui.surfaceElevated, ui.light ? 0x180F172A : 0x22FFFFFF, 22, ui.accent, 1));
        LinearLayout.LayoutParams stcLp = new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40));
        stcLp.setMarginStart(ui.dp(6));
        topBar.addView(studioCircle, stcLp);

        // 1-Tap Live Surface Cycle Button (Auto -> Dark -> AMOLED -> Light)
        FrameLayout themeCircle = ui.circleIconButton(
                ui.light ? MessengerVectorIcons.SUN_MOON : MessengerVectorIcons.SUN,
                ui.light ? ui.accent : 0xFFFBBF24,
                MessengerI18n.t("Đổi chế độ Sáng / Tối / AMOLED", "Cycle Surface Mode"),
                v -> {
                    hapticTick(v);
                    AuroraConfig cycled = AuroraConfig.cycleSurfaceMode(activity);
                    MessengerSettings.setUiFollowPhoneTheme(cycled.surfaceMode == AuroraConfig.SURFACE_AUTO);
                    MessengerSettings.setUiLightTheme(cycled.surfaceMode == AuroraConfig.SURFACE_LIGHT);
                    onFullRebuild.run();
                });
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(ui.dp(38), ui.dp(38));
        tcLp.setMarginStart(ui.dp(6));
        topBar.addView(themeCircle, tcLp);

        // Circular Close Button
        FrameLayout closeCircle = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"),
                v -> { hapticTick(v); onClose.run(); });
        LinearLayout.LayoutParams ccLp = new LinearLayout.LayoutParams(ui.dp(38), ui.dp(38));
        ccLp.setMarginStart(ui.dp(6));
        topBar.addView(closeCircle, ccLp);
        ui.add(parent, topBar, 0);

        // 2. Centerpiece Living Aurora Hero Status Bento Card (AGSL Shader / Multi-Orb Mesh)
        int applied = MessengerSettings.getAppliedCount();
        int active = MessengerSettings.getActiveFeatureCount();
        boolean paused = MessengerSettings.isPaused();

        AuroraGraphics.AuroraHeroContainer heroWrap = new AuroraGraphics.AuroraHeroContainer(activity, ui.aurora);
        LinearLayout heroBento = ui.column();
        heroBento.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(10));
        heroWrap.addView(heroBento, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Top Metric + Live Status + Tactile Pause Status Capsule
        LinearLayout heroTop = ui.row();
        heroTop.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout metricCol = ui.column();
        LinearLayout statusPillRow = ui.row();
        View statusDot = new View(activity);
        statusDot.setBackground(ui.shape(paused ? ui.warning : ui.success, 0, 5));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(ui.dp(8), ui.dp(8));
        dotLp.setMarginEnd(ui.dp(6));
        statusPillRow.addView(statusDot, dotLp);
        TextView statusTag = ui.text(
                paused
                        ? MessengerI18n.t("Đang tạm dừng bản vá", "Patches paused")
                        : MessengerI18n.t("Đang bảo vệ", "Protection active"),
                12f, paused ? ui.warning : ui.success, true);
        statusPillRow.addView(statusTag);
        ui.add(metricCol, statusPillRow, 0);

        LinearLayout numberRow = ui.row();
        numberRow.setGravity(Gravity.BOTTOM);
        TextView bigNum = ui.text(String.valueOf(paused ? 0 : active), 32f, ui.text, true);
        bigNum.setFontFeatureSettings("tnum");
        bigNum.setLetterSpacing(-0.03f);
        numberRow.addView(bigNum);
        TextView slashTotal = ui.text(" / " + applied, 15.5f, ui.light ? 0xFF475569 : 0xFFCBD5E1, true);
        slashTotal.setFontFeatureSettings("tnum");
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.bottomMargin = ui.dp(5);
        numberRow.addView(slashTotal, stLp);
        TextView activeWord = ui.text(" " + MessengerI18n.t("đang bật", "active"), 13.5f, ui.muted, false);
        LinearLayout.LayoutParams awLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        awLp.bottomMargin = ui.dp(5);
        numberRow.addView(activeWord, awLp);
        ui.add(metricCol, numberRow, 5);

        heroTop.addView(metricCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (applied > 0) {
            float heroRatio = (float) (paused ? 0 : active) / (float) applied;
            AuroraComponents.AuroraRingGauge ring = new AuroraComponents.AuroraRingGauge(activity, ui.aurora, heroRatio);
            int rSz = ui.dp(44);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(rSz, rSz);
            rLp.setMarginEnd(ui.dp(10));
            heroTop.addView(ring, rLp);
        }

        // Tactile Pause Status Capsule (crisp 34dp pill button instead of a floating stacked toggle)
        final boolean isMasterPaused = MessengerSettings.isMasterPausedFlag();
        LinearLayout pauseCapsule = ui.row();
        pauseCapsule.setGravity(Gravity.CENTER);
        pauseCapsule.setMinimumHeight(ui.dp(34));
        pauseCapsule.setPadding(ui.dp(12), ui.dp(6), ui.dp(13), ui.dp(6));
        pauseCapsule.setBackground(ui.interactive(
                isMasterPaused ? ui.warningSurface : ui.surfaceElevated,
                isMasterPaused ? ui.warningBorder : ui.rimBorder,
                17,
                isMasterPaused ? ui.warning : ui.accent,
                1));
        pauseCapsule.setClickable(true);
        pauseCapsule.setFocusable(true);
        pauseCapsule.setContentDescription(MessengerI18n.t("Tạm dừng toàn bộ bản vá", "Pause all changes"));
        MessengerSettingsUi.attachPressSpring(pauseCapsule);

        ImageView pauseIv = new ImageView(activity);
        pauseIv.setImageDrawable(MessengerVectorIcons.icon(
                activity,
                isMasterPaused ? MessengerVectorIcons.PLAY : MessengerVectorIcons.PAUSE,
                isMasterPaused ? ui.warning : ui.text));
        pauseIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams pIvLp = new LinearLayout.LayoutParams(ui.dp(14), ui.dp(14));
        pIvLp.setMarginEnd(ui.dp(6));
        pauseCapsule.addView(pauseIv, pIvLp);

        TextView pauseLbl = ui.text(
                isMasterPaused ? MessengerI18n.t("Tiếp tục", "Resume") : MessengerI18n.t("Tạm dừng", "Pause"),
                12.5f,
                isMasterPaused ? ui.warning : ui.text,
                true);
        pauseLbl.setMaxLines(1);
        pauseCapsule.addView(pauseLbl);

        pauseCapsule.setOnClickListener(v -> {
            hapticTick(v);
            MessengerSettings.setPaused(!MessengerSettings.isMasterPausedFlag());
            onFullRebuild.run();
        });
        heroTop.addView(pauseCapsule);
        ui.add(heroBento, heroTop, 0);

        // Ambient Full-Pill Activity Progress Bar (weight-based -> 100% immune to offscreen rebuild width=0!)
        LinearLayout meterTrack = ui.row();
        meterTrack.setWeightSum(1f);
        meterTrack.setBackground(ui.shape(ui.light ? 0x180F172A : 0x1EFFFFFF, 0, 3));
        LinearLayout.LayoutParams mtLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(5));
        mtLp.topMargin = ui.dp(12);
        heroBento.addView(meterTrack, mtLp);

        final float ratio = (paused || applied <= 0) ? 0f : Math.max(0.05f, Math.min(1f, active / (float) applied));
        if (ratio > 0f) {
            View meterFill = new View(activity);
            meterFill.setBackground(ui.cobaltGradientBg(3));
            meterTrack.addView(meterFill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, ratio));
            if (ratio < 1f) {
                View meterGap = new View(activity);
                meterTrack.addView(meterGap, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f - ratio));
            }
        }

        if (MessengerLogger.isSafeMode()) {
            ui.add(heroBento, ui.notice(MessengerI18n.t(
                    "Chế độ An toàn CrashGuard đang bật. Mọi bản vá tùy chọn đang tạm ngưng.",
                    "CrashGuard Safe Mode is active. Optional patches are paused."), true), 12);
            Button clearSafe = ui.tonalButton(MessengerI18n.t("Tắt Chế độ An toàn", "Exit Safe Mode"));
            clearSafe.setOnClickListener(v -> {
                hapticTick(v);
                MessengerLogger.clearSafeMode(activity);
                onFullRebuild.run();
            });
            ui.add(heroBento, clearSafe, 8);
        }

        // 3 Tactile Quick-Profile Tiles inside Hero Bento (Ghost / 120Hz Smooth / Ultra Clean)
        ui.fullRule(heroBento, 10);
        ui.add(heroBento, ui.text(MessengerI18n.t("Hồ sơ nhanh 1 chạm", "1-tap profiles"), 12f, ui.muted, true), 9);

        LinearLayout profileRow = ui.row();
        Object[][] profiles = {
                {"ghost", MessengerI18n.t("Tàng hình", "Ghost"), MessengerVectorIcons.EYE_OFF, ui.light ? 0xFF2563EB : 0xFF60A5FA},
                {"smooth", MessengerI18n.t("Siêu mượt", "120Hz"), MessengerVectorIcons.BOLT, ui.light ? 0xFF0891B2 : 0xFF22D3EE},
                {"clean", MessengerI18n.t("Siêu gọn", "Clean"), MessengerVectorIcons.SPARKLES, ui.light ? 0xFF7C3AED : 0xFFA78BFA}
        };
        for (int i = 0; i < profiles.length; i++) {
            final String pKey = (String) profiles[i][0];
            final String pTitle = (String) profiles[i][1];
            int pIcon = (Integer) profiles[i][2];
            int pColor = (Integer) profiles[i][3];

            LinearLayout tile = ui.column();
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setBackground(ui.interactive(
                    ui.light ? 0xFFF3F5FA : ui.surfaceElevated,
                    ui.light ? 0x1A0F172A : ui.rimBorder,
                    16, ui.accent, 1));
            tile.setPadding(ui.dp(8), ui.dp(7), ui.dp(8), ui.dp(7));
            tile.setClickable(true);
            tile.setFocusable(true);
            MessengerSettingsUi.attachPressSpring(tile);

            FrameLayout halo = new FrameLayout(activity);
            halo.setBackground(ui.shape(MessengerSettingsUi.withAlpha(pColor, ui.light ? 0x1A : 0x22), 0, 13));
            ImageView piv = new ImageView(activity);
            piv.setImageDrawable(MessengerVectorIcons.icon(activity, pIcon, pColor));
            piv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams pivLp = new FrameLayout.LayoutParams(ui.dp(15), ui.dp(15));
            pivLp.gravity = Gravity.CENTER;
            halo.addView(piv, pivLp);
            tile.addView(halo, new LinearLayout.LayoutParams(ui.dp(26), ui.dp(26)));

            TextView ptv = ui.text(pTitle, 12f, ui.text, true);
            ptv.setMaxLines(1);
            ptv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams ptvLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ptvLp.topMargin = ui.dp(4);
            tile.addView(ptv, ptvLp);

            tile.setOnClickListener(v -> {
                hapticTick(v);
                MessengerSettings.applyQuickPreset(pKey);
                Toast.makeText(activity, MessengerI18n.t(
                        "Đã kích hoạt hồ sơ " + pTitle + "!",
                        "Applied " + pTitle + " profile!"), Toast.LENGTH_SHORT).show();
                onFullRebuild.run();
            });

            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) tlp.setMarginStart(ui.dp(8));
            profileRow.addView(tile, tlp);
        }
        ui.add(heroBento, profileRow, 8);
        if (MessengerSettings.hasProfileUndoSnapshot()) {
            Button undoProfile = ui.tonalButton(MessengerI18n.t("Hoàn tác hồ sơ trước đó", "Undo previous profile"));
            undoProfile.setOnClickListener(v -> {
                hapticTick(v);
                if (MessengerSettings.undoQuickPreset()) {
                    Toast.makeText(activity, MessengerI18n.t(
                            "Đã khôi phục cấu hình trước khi đổi hồ sơ!",
                            "Restored configuration prior to quick profile!"), Toast.LENGTH_SHORT).show();
                    onFullRebuild.run();
                }
            });
            ui.add(heroBento, undoProfile, 8);
        }
        // Compact Live Aurora Hz + About badge strip inside Hero Bento (Palette icon in top bar already opens Studio)
        LinearLayout auroraStrip = ui.row();
        float hz = AuroraMotion.detectRefreshRate(activity);
        TextView themeChip = AuroraComponents.makeChip(activity, ui.aurora,
                "✦ " + AuroraConfig.themePresetName(ui.auroraConfig.themePreset, isVi),
                false, ui.accent,
                v -> AuroraThemeStudioDialog.show(activity, MessengerSettingsUi.brandSpec(activity), isVi, onFullRebuild));
        TextView aboutChip = AuroraComponents.makeChip(activity, ui.aurora,
                String.format(Locale.US, "%.0fHz • %s", hz, MessengerI18n.t("Thông tin", "About")),
                false, ui.aurora.accentSecondary,
                v -> AuroraAboutDialog.show(activity, MessengerSettingsUi.brandSpec(activity), active, applied, isVi));
        LinearLayout.LayoutParams tc1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tc1.setMarginEnd(ui.dp(8));
        auroraStrip.addView(themeChip, tc1);
        auroraStrip.addView(aboutChip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ui.add(heroBento, auroraStrip, 8);

        // Aurora X0R v3.0 Global 38-Language Picker & In-App Support Center dock
        String effLang = AuroraI18n.resolveForAurora(activity, isVi);
        String curLangMode = MessengerSettings.getLanguage();
        String langLabel = AuroraI18n.LANG_AUTO.equals(curLangMode)
                ? AuroraGlobalStrings.findLocale(effLang).nativeName
                : AuroraI18n.displayLabel(curLangMode);
        LinearLayout globalDock = ui.row();
        View langDockBtn = AuroraHubChrome.makeVectorPillButton(activity, ui.aurora,
                AuroraGraphics.Icon.GLOBE, ui.aurora.accentInk, langLabel,
                AuroraI18n.s(effLang, AuroraGlobalStrings.K_LANGUAGE_PICKER), v ->
                        AuroraLanguagePickerDialog.show(activity, MessengerSettingsUi.brandSpec(activity), curLangMode, chosen -> {
                            MessengerSettings.setLanguage(chosen);
                            MessengerRuntime.refreshLocalizedUi(activity);
                            onFullRebuild.run();
                        }));
        LinearLayout.LayoutParams gd1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        gd1.setMarginEnd(ui.dp(8));
        globalDock.addView(langDockBtn, gd1);
        AuroraTokens.BrandSpec messengerBrand = MessengerSettingsUi.brandSpec(activity);
        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                messengerBrand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "active=" + active + "/" + applied
                                + ", lang=" + MessengerSettings.getLanguage()
                                + ", recall=" + MessengerRecalledVaultStore.formatDiagnosticSummary();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return app.zaxor.aurora.AuroraDiagnosticReport.getLastRecordedError();
                    }
                });
        View supportDockBtn = AuroraHubChrome.makeVectorPillButton(activity, ui.aurora,
                AuroraGraphics.Icon.SUPPORT, AuroraTokens.ensureReadableInk(ui.aurora.accentSecondary, ui.aurora.chipBg, 4.5),
                AuroraI18n.s(effLang, AuroraGlobalStrings.K_SUPPORT_CENTER),
                AuroraI18n.s(effLang, AuroraGlobalStrings.K_SUPPORT_TITLE), v ->
                        AuroraSupportCenterDialog.show(activity, messengerBrand,
                                active, applied, effLang));
        globalDock.addView(supportDockBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ui.add(heroBento, globalDock, 8);

        ui.add(parent, heroWrap, 0);

        // 3. Sculpted Quick-Action Bento Row (Restart Messenger + Recalled Vault)
        LinearLayout quickGrid = ui.row();

        LinearLayout restartTile = buildQuickBentoTile(
                activity, ui,
                MessengerVectorIcons.REFRESH,
                ui.accent,
                MessengerI18n.t("Khởi động lại", "Restart app"),
                MessengerI18n.t("Áp dụng bản vá mới", "Apply pending tweaks"),
                () -> restartMessenger(activity));
        quickGrid.addView(restartTile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (MessengerSettings.isApplied(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)) {
            int vaultCount = MessengerRecalledVaultStore.getCount();
            LinearLayout vaultTile = buildQuickBentoTile(
                    activity, ui,
                    MessengerVectorIcons.HISTORY,
                    0xFFE11D48,
                    MessengerI18n.t("Kho tin thu hồi", "Recalled Vault"),
                    vaultCount > 0
                            ? MessengerI18n.t(vaultCount + " tin đã lưu", vaultCount + " saved")
                            : MessengerI18n.t("Xem tin đã thu hồi", "View recalled items"),
                    () -> MessengerRecalledVaultStudio.show(activity, ui, onFullRebuild));
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            vlp.setMarginStart(ui.dp(10));
            quickGrid.addView(vaultTile, vlp);
        }
        ui.add(parent, quickGrid, 10);

        // 4. Apple / One UI 7 Sculpted Category Hub Card (Streamlined Overview Density #241!)
        ui.add(parent, ui.sectionLabel(MessengerI18n.t("Danh mục tính năng", "Feature categories")), 0);

        LinearLayout catCard = ui.card();
        catCard.setPadding(0, ui.dp(4), 0, ui.dp(4));
        boolean firstCat = true;
        for (final MessengerPatchFeature.Section sec : MessengerPatchFeature.Section.values()) {
            int total = 0;
            int on = 0;
            for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
                if (f.section != sec || !MessengerSettings.isApplied(f)) continue;
                total++;
                if (MessengerSettings.isActive(f)) on++;
            }
            if (total == 0) continue;

            if (!firstCat) ui.insetRule(catCard, 58);
            firstCat = false;

            int jewel = ui.sectionJewelColor(sec);
            LinearLayout row = ui.row();
            row.setMinimumHeight(ui.dp(54));
            row.setBackground(ui.interactive(0, 0, 14, ui.accent, 0));
            row.setPadding(ui.dp(14), ui.dp(9), ui.dp(12), ui.dp(9));
            row.setClickable(true);
            row.setFocusable(true);

            FrameLayout medallion = ui.iconMedallion(MessengerVectorIcons.forSection(sec), jewel, 34, 17);
            LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) medallion.getLayoutParams();
            mLp.setMarginEnd(ui.dp(12));
            row.addView(medallion, mLp);

            LinearLayout col = ui.column();
            ui.add(col, ui.text(MessengerI18n.t(sec.titleVi, sec.titleEn), 14.8f, ui.text, true), 0);
            ui.add(col, ui.text(
                    on + " / " + total + " " + MessengerI18n.t("đang bật", "active"),
                    12f, ui.muted, false), 2);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(MessengerVectorIcons.chevron(ui.subtle, ui.dp(2), 0));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(chev, new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18)));

            row.setOnClickListener(v -> {
                hapticTick(v);
                onOpenSection.onSectionClick(sec);
            });
            ui.add(catCard, row, 0);
        }
        ui.add(parent, catCard, 0);
    }

    private static LinearLayout buildQuickBentoTile(
            Context ctx,
            MessengerSettingsUi ui,
            int iconKind,
            int jewelColor,
            String title,
            String subtitle,
            final Runnable onClick
    ) {
        LinearLayout tile = ui.row();
        tile.setBackground(ui.interactive(ui.surface, ui.rimBorder, 18, ui.accent, 1));
        if (ui.light) tile.setElevation(ui.dp(2));
        tile.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
        tile.setClickable(true);
        tile.setFocusable(true);
        MessengerSettingsUi.attachPressSpring(tile);

        FrameLayout med = ui.iconMedallion(iconKind, jewelColor, 32, 16);
        LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) med.getLayoutParams();
        mLp.setMarginEnd(ui.dp(10));
        tile.addView(med, mLp);

        LinearLayout col = ui.column();
        TextView tTv = ui.text(title, 14.5f, ui.text, true);
        tTv.setMaxLines(1);
        ui.add(col, tTv, 0);
        TextView sTv = ui.text(subtitle, 12f, ui.muted, false);
        sTv.setMaxLines(1);
        ui.add(col, sTv, 2);
        tile.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tile.setOnClickListener(v -> {
            hapticTick(v);
            onClick.run();
        });
        return tile;
    }

    // ── CATEGORY DRILL-DOWN DETAIL PAGE (Smooth Slide-In from Overview) ─────

    private static void populateCategoryDetailPage(
            final Activity activity,
            final MessengerSettingsUi ui,
            final HubState state,
            final LinearLayout parent,
            final Runnable onBackToOverview,
            final Runnable onRestartNeeded,
            final Runnable onFullRebuild
    ) {
        parent.removeAllViews();
        final MessengerPatchFeature.Section sec = state.drillSection;
        if (sec == null) return;

        final List<MessengerPatchFeature> items = new ArrayList<>();
        int onCount = 0;
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            if (f.section != sec || !MessengerSettings.isApplied(f)) continue;
            if (MessengerSettings.isActive(f)) onCount++;
            items.add(f);
        }

        int jewel = ui.sectionJewelColor(sec);

        // Clean Detail Navigation Bar
        LinearLayout navBar = ui.row();
        navBar.setPadding(0, ui.dp(4), 0, ui.dp(14));

        FrameLayout backCircle = ui.circleIconButton(
                MessengerVectorIcons.BACK, ui.text,
                MessengerI18n.t("Quay lại Tổng quan", "Back to Overview"),
                v -> { hapticTick(v); onBackToOverview.run(); });
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40));
        bLp.setMarginEnd(ui.dp(12));
        navBar.addView(backCircle, bLp);

        LinearLayout titleCol = ui.column();
        TextView detailTitle = ui.text(MessengerI18n.t(sec.titleVi, sec.titleEn), 18.5f, ui.text, true);
        detailTitle.setMaxLines(2);
        detailTitle.setEllipsize(TextUtils.TruncateAt.END);
        ui.add(titleCol, detailTitle, 0);
        final TextView countSub = ui.text(
                onCount + " / " + items.size() + " " + MessengerI18n.t("đang bật", "active"),
                12.5f, jewel, true);
        ui.add(titleCol, countSub, 2);
        navBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ui.add(parent, navBar, 0);

        // Sculpted 22dp Card holding ONLY this category's features
        LinearLayout card = ui.card();
        card.setPadding(0, ui.dp(6), 0, ui.dp(6));
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) ui.insetRule(card, 64);
            final MessengerPatchFeature f = items.get(i);
            View row = buildStudioFeatureRow(activity, ui, f, jewel,
                    () -> {
                        int nowOn = 0;
                        for (MessengerPatchFeature x : items) if (MessengerSettings.isActive(x)) nowOn++;
                        countSub.setText(nowOn + " / " + items.size() + " " + MessengerI18n.t("đang bật", "active"));
                    },
                    () -> {
                        state.pendingRestarts++;
                        onRestartNeeded.run();
                    },
                    onFullRebuild);
            ui.add(card, row, 0);
        }
        ui.add(parent, card, 0);
    }

    // ── TAB 2: FEATURES EXPLORER (Live Search + Smooth Filter Chips) ────────

    private static void populateFeaturesPage(
            final Activity activity,
            final MessengerSettingsUi ui,
            final HubState state,
            final AnimTracker tracker,
            final LinearLayout parent,
            final EditText[] searchInputOut,
            final Runnable onClose,
            final Runnable onRestartNeeded,
            final Runnable onFullRebuild
    ) {
        parent.removeAllViews();

        // Editorial Page Title + Close
        LinearLayout hdr = ui.row();
        hdr.setPadding(ui.dp(4), ui.dp(4), ui.dp(2), ui.dp(12));
        LinearLayout titleCol = ui.column();
        ui.add(titleCol, ui.text(MessengerI18n.t("Tất cả tính năng", "All features"), 22f, ui.text, true), 0);
        final TextView matchSub = ui.text("", 12.5f, ui.muted, false);
        ui.add(titleCol, matchSub, 2);
        hdr.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeCircle = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"),
                v -> { hapticTick(v); onClose.run(); });
        hdr.addView(closeCircle, new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)));
        ui.add(parent, hdr, 0);

        // Soft Tonal Pill Search Bar with leading Search Vector Icon
        LinearLayout searchPill = ui.row();
        searchPill.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 18, 1, true));
        searchPill.setPadding(ui.dp(14), ui.dp(2), ui.dp(8), ui.dp(2));

        ImageView sIv = new ImageView(activity);
        sIv.setImageDrawable(MessengerVectorIcons.icon(activity, MessengerVectorIcons.SEARCH, ui.muted));
        LinearLayout.LayoutParams sIvLp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
        sIvLp.setMarginEnd(ui.dp(10));
        searchPill.addView(sIv, sIvLp);

        final EditText searchEt = new EditText(activity);
        searchEt.setId(View.generateViewId());
        searchEt.setHint(MessengerI18n.t("Tìm tính năng (không dấu vẫn khớp)", "Find a feature"));
        searchEt.setHintTextColor(ui.hint);
        searchEt.setTextColor(ui.text);
        searchEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        searchEt.setSingleLine(true);
        searchEt.setBackground(null);
        searchEt.setMinHeight(ui.dp(44));
        searchEt.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        if (!state.searchQuery.isEmpty()) {
            searchEt.setText(state.searchQuery);
            searchEt.setSelection(state.searchQuery.length());
        }
        searchEt.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard(activity, searchEt);
                return true;
            }
            return false;
        });
        searchPill.addView(searchEt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        searchInputOut[0] = searchEt;

        final FrameLayout clearCircle = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Xóa từ khóa", "Clear search"),
                v -> {
                    hapticTick(v);
                    searchEt.setText("");
                    searchEt.requestFocus();
                });
        clearCircle.setBackground(ui.interactive(0, 0, 16, ui.accent, 0));
        clearCircle.setVisibility(state.searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
        searchPill.addView(clearCircle, new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34)));
        ui.add(parent, searchPill, 0);

        // Horizontal Pill Filter Strip with soft right-edge fade hint
        final HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setHorizontalFadingEdgeEnabled(true);
        chipScroll.setFadingEdgeLength(ui.dp(24));
        final LinearLayout chipBar = ui.row();
        chipScroll.addView(chipBar);
        ui.add(parent, chipScroll, 12);

        // Dynamic Results Container
        final LinearLayout resultsHost = ui.column();
        ui.add(parent, resultsHost, 6);

        final Runnable[] renderListRef = new Runnable[1];
        final Runnable rebuildChips = () -> {
            int sx = chipScroll.getScrollX();
            chipBar.removeAllViews();
            String[][] tabs = {
                    {"ALL", MessengerI18n.t("Tất cả", "All")},
                    {"ON", MessengerI18n.t("Đang bật", "Active")},
                    {"OFF", MessengerI18n.t("Đang tắt", "Inactive")},
                    {"FAV", MessengerI18n.t("★ Yêu thích", "★ Favorites")},
                    {"RECENT", MessengerI18n.t("◷ Gần đây", "◷ Recent")},
                    {MessengerPatchFeature.Section.PRIVACY.name(), MessengerI18n.t("Riêng tư", "Privacy")},
                    {MessengerPatchFeature.Section.ADS_AI.name(), MessengerI18n.t("Quảng cáo & AI", "Ads & AI")},
                    {MessengerPatchFeature.Section.DECLUTTER.name(), MessengerI18n.t("Dọn dẹp", "Inbox")},
                    {MessengerPatchFeature.Section.MEDIA.name(), MessengerI18n.t("Ảnh & Thoại", "Media")},
                    {MessengerPatchFeature.Section.CONVERSATIONS.name(), MessengerI18n.t("Trò chuyện", "Chats")},
                    {MessengerPatchFeature.Section.APPEARANCE.name(), MessengerI18n.t("Giao diện", "Look")},
                    {MessengerPatchFeature.Section.TRACKING.name(), MessengerI18n.t("Theo dõi", "Telemetry")},
                    {MessengerPatchFeature.Section.SETUP.name(), MessengerI18n.t("Nền tảng", "Core")}
            };
            for (int i = 0; i < tabs.length; i++) {
                final String key = tabs[i][0];
                boolean selected = key.equals(state.featureFilter);
                Button pill = ui.pillChip(tabs[i][1], selected);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) lp.setMarginStart(ui.dp(7));
                pill.setOnClickListener(v -> {
                    hapticTick(v);
                    if (!key.equals(state.featureFilter)) {
                        state.featureFilter = key;
                        renderListRef[0].run();
                        animateFadeReveal(tracker, resultsHost);
                    }
                });
                chipBar.addView(pill, lp);
            }
            if (sx > 0) chipScroll.post(() -> chipScroll.scrollTo(sx, 0));
        };

        renderListRef[0] = () -> {
            rebuildChips.run();
            resultsHost.removeAllViews();
            MessengerFeatureSearch search = new MessengerFeatureSearch(state.searchQuery);
            int totalShown = 0;

            Set<String> favSet = "FAV".equals(state.featureFilter) ? AuroraConfig.getFavorites(activity) : null;
            List<String> recentList = "RECENT".equals(state.featureFilter) ? AuroraConfig.getRecents(activity) : null;

            for (final MessengerPatchFeature.Section sec : MessengerPatchFeature.Section.values()) {
                boolean isSmartFilter = "ALL".equals(state.featureFilter) || "ON".equals(state.featureFilter)
                        || "OFF".equals(state.featureFilter) || "FAV".equals(state.featureFilter)
                        || "RECENT".equals(state.featureFilter);
                if (!isSmartFilter && !sec.name().equals(state.featureFilter)) {
                    continue;
                }
                final List<MessengerPatchFeature> items = new ArrayList<>();
                int onInSec = 0;
                for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
                    if (f.section != sec || !MessengerSettings.isApplied(f)) continue;
                    boolean active = MessengerSettings.isActive(f);
                    if ("ON".equals(state.featureFilter) && !active) continue;
                    if ("OFF".equals(state.featureFilter) && active) continue;
                    if ("FAV".equals(state.featureFilter) && (favSet == null || !favSet.contains(f.id))) continue;
                    if ("RECENT".equals(state.featureFilter) && (recentList == null || !recentList.contains(f.id))) continue;
                    if (!search.matches(f)) {
                        continue;
                    }
                    if (active) onInSec++;
                    items.add(f);
                }
                if (items.isEmpty()) continue;
                totalShown += items.size();

                int jewel = ui.sectionJewelColor(sec);
                LinearLayout secRow = ui.row();
                secRow.setPadding(ui.dp(6), ui.dp(16), ui.dp(6), ui.dp(8));
                secRow.addView(ui.text(MessengerI18n.t(sec.titleVi, sec.titleEn), 13.5f, ui.muted, true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                final TextView tallyTv = ui.text(onInSec + "/" + items.size(), 12f, jewel, true);
                secRow.addView(tallyTv);
                ui.add(resultsHost, secRow, 0);

                LinearLayout card = ui.card();
                card.setPadding(0, ui.dp(6), 0, ui.dp(6));
                for (int i = 0; i < items.size(); i++) {
                    if (i > 0) ui.insetRule(card, 64);
                    final MessengerPatchFeature f = items.get(i);
                    View r = buildStudioFeatureRow(activity, ui, f, jewel,
                            () -> {
                                int nowOn = 0;
                                for (MessengerPatchFeature x : items) if (MessengerSettings.isActive(x)) nowOn++;
                                tallyTv.setText(nowOn + "/" + items.size());
                            },
                            () -> {
                                state.pendingRestarts++;
                                onRestartNeeded.run();
                            },
                            onFullRebuild);
                    ui.add(card, r, 0);
                }
                ui.add(resultsHost, card, 0);
            }

            matchSub.setText(search.isEmpty() && "ALL".equals(state.featureFilter)
                    ? MessengerSettings.getAppliedCount() + " " + MessengerI18n.t("bản vá đã cài", "installed patches")
                    : totalShown + " " + MessengerI18n.t("tính năng phù hợp", "matching features"));

            if (totalShown == 0) {
                LinearLayout empty = ui.card();
                empty.setPadding(ui.dp(20), ui.dp(20), ui.dp(20), ui.dp(20));
                ui.add(empty, ui.text(MessengerI18n.t("Không tìm thấy tính năng phù hợp", "No matching features"), 16f, ui.text, true), 0);
                ui.add(empty, ui.text(MessengerI18n.t(
                        "Thử từ khóa khác hoặc đặt lại bộ lọc đang chọn.",
                        "Try a different keyword or reset the active filter."), 13f, ui.muted, false), 6);
                Button clearF = ui.tonalButton(MessengerI18n.t("Xóa bộ lọc", "Reset filter"));
                clearF.setOnClickListener(v -> {
                    hapticTick(v);
                    state.searchQuery = "";
                    state.featureFilter = "ALL";
                    searchEt.setText("");
                    renderListRef[0].run();
                });
                ui.add(empty, clearF, 14);
                ui.add(resultsHost, empty, 14);
            }
        };

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                state.searchQuery = s == null ? "" : s.toString();
                clearCircle.setVisibility(state.searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                renderListRef[0].run();
            }
        });

        renderListRef[0].run();
    }

    // ── FEATURE ROW WITH STADIUM SWITCH & INLINE EXTRAS ─────────────────────

    private static View buildStudioFeatureRow(
            final Activity activity,
            final MessengerSettingsUi ui,
            final MessengerPatchFeature f,
            final int jewelColor,
            final Runnable onCountsUpdated,
            final Runnable onRestartNeeded,
            final Runnable onFullRebuild
    ) {
        final boolean toggleable = f.isToggleable();
        LinearLayout row = ui.row();
        row.setMinimumHeight(ui.dp(64));
        row.setGravity(Gravity.TOP);
        row.setBackground(ui.interactive(0, 0, 12, ui.accent, 0));
        row.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));

        FrameLayout med = ui.iconMedallion(MessengerVectorIcons.forFeature(f), jewelColor, 36, 18);
        LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) med.getLayoutParams();
        mLp.setMarginEnd(ui.dp(14));
        mLp.topMargin = ui.dp(1);
        row.addView(med, mLp);

        LinearLayout labels = ui.column();
        MessengerSettingsUi.TitleLine titleLine = ui.titleLine();
        titleLine.setMinimumHeight(ui.dp(24));
        TextView titleTv = ui.text(MessengerI18n.t(f.titleVi, f.titleEn), 15f, ui.text, true);
        titleTv.setLineSpacing(0f, 1f);
        titleLine.addView(titleTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (f.restartRequired) {
            TextView badge = ui.text(MessengerI18n.t("Khởi động lại", "Restart"), 10.5f, ui.warning, true);
            badge.setBackground(ui.shape(ui.warningSurface, ui.warningBorder, 6));
            badge.setPadding(ui.dp(6), ui.dp(2), ui.dp(6), ui.dp(2));
            titleLine.badge(badge);
        }

        labels.addView(titleLine, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String desc = MessengerI18n.t(f.descVi, f.descEn);
        if (desc != null && !desc.isEmpty()) {
            TextView descTv = ui.text(desc, 12.5f, ui.muted, false);
            ui.add(labels, descTv, 4);
        }
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lblLp.setMarginEnd(ui.dp(12));
        row.addView(labels, lblLp);

        View starBtn = AuroraHubChrome.makeFavoriteStarButton(activity, ui.aurora, f.id, onCountsUpdated);
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(ui.dp(44), ui.dp(44));
        starLp.setMarginEnd(ui.dp(2));
        row.addView(starBtn, starLp);

        if (toggleable) {
            final Switch sw = ui.stadiumToggle(
                    MessengerI18n.t(f.titleVi, f.titleEn), desc, MessengerSettings.getFeatureEnabled(f));
            sw.setOnCheckedChangeListener((btn, checked) -> {
                hapticTick(btn);
                AuroraConfig.recordRecent(activity, f.id);
                // Require Android 10+ (API 29+) for native BiometricPrompt device-credential App Lock
                if (f == MessengerPatchFeature.MESSENGER_APP_LOCK && checked && android.os.Build.VERSION.SDK_INT < 29) {
                    btn.setChecked(false);
                    Toast.makeText(activity, MessengerI18n.t(
                            "Khóa ứng dụng yêu cầu Android 10 (API 29) trở lên.",
                            "Biometric & PIN App Lock requires Android 10 (API 29) or higher."), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (f == MessengerPatchFeature.MESSENGER_APP_LOCK && checked
                        && !app.zaxor.aurora.AuroraDeviceAuth.canEnable(activity, MessengerI18n.isVietnamese())) {
                    btn.setChecked(false);
                    return;
                }
                // Gate disabling App Lock behind live biometric / PIN verification
                if (f == MessengerPatchFeature.MESSENGER_APP_LOCK && !checked && MessengerAppLock.isLockEnabled()) {
                    MessengerAppLock.confirmSensitiveChange(activity, () -> {
                        MessengerSettings.setFeatureEnabled(f, false);
                        onCountsUpdated.run();
                    }, () -> onFullRebuild.run());
                    return;
                }
                MessengerSettings.setFeatureEnabled(f, checked);
                onCountsUpdated.run();
                if (f.restartRequired) onRestartNeeded.run();
            });
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            swLp.topMargin = ui.dp(1);
            row.addView(sw, swLp);
            row.setOnClickListener(v -> sw.toggle());
        } else {
            TextView pill = ui.text("\u2713 " + MessengerI18n.t("Đang bật", "Active"), 11f, ui.accent, true);
            pill.setSingleLine(true);
            pill.setMinHeight(ui.dp(26));
            pill.setBackground(ui.shape(
                    ui.accentTintSurface,
                    MessengerSettingsUi.withAlpha(ui.accent, ui.light ? 0x44 : 0x55),
                    13, 1, false));
            pill.setPadding(ui.dp(10), ui.dp(4), ui.dp(10), ui.dp(4));
            pill.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.topMargin = ui.dp(2);
            row.addView(pill, pLp);
        }

        LinearLayout extras = buildInlineExtrasForFeature(activity, ui, f, onFullRebuild);
        if (extras == null) return row;

        LinearLayout wrapper = ui.column();
        ui.add(wrapper, row, 0);
        extras.setPadding(ui.dp(14), 0, ui.dp(14), ui.dp(14));
        ui.add(wrapper, extras, 0);
        return wrapper;
    }

    private static LinearLayout buildInlineExtrasForFeature(
            final Activity activity,
            final MessengerSettingsUi ui,
            final MessengerPatchFeature f,
            final Runnable onFullRebuild
    ) {
        if (f == MessengerPatchFeature.WRITE_LONGER_NOTES) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Giới hạn ký tự Ghi chú", "Notes character limit"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            int cur = MessengerSettings.getNoteCharLimit();
            for (final int opt : new int[]{60, 120, 250, 500}) {
                Button chip = ui.pillChip(opt + " " + MessengerI18n.t("ký tự", "chars"), opt == cur);
                chip.setOnClickListener(v -> { hapticTick(v); MessengerSettings.setNoteCharLimit(opt); onFullRebuild.run(); });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.ENABLE_CHAT_HEADS_SPLIT) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Chế độ Bong bóng nổi", "Floating chat mode"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            String curMode = MessengerSettings.getBubblesMode();
            String[][] modes = {
                    {"chat_heads", MessengerI18n.t("Bong bóng chat", "Chat Heads")},
                    {"bubbles", MessengerI18n.t("Bong bóng Android", "Android Bubbles")},
                    {"stock", MessengerI18n.t("Mặc định gốc", "Stock")}
            };
            for (final String[] m : modes) {
                Button chip = ui.pillChip(m[1], m[0].equals(curMode));
                chip.setOnClickListener(v -> { hapticTick(v); MessengerSettings.setBubblesMode(m[0]); onFullRebuild.run(); });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.SCREEN_REFRESH_RATE) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Tần số quét màn hình", "Display refresh rate"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            int curHz = MessengerSettings.getRefreshRateHz();
            for (final int hz : new int[]{-1, 120, 90, 60, 0}) {
                String lbl = hz < 0 ? MessengerI18n.t("Tối đa", "Max")
                        : hz == 0 ? MessengerI18n.t("Hệ thống", "System") : hz + "Hz";
                Button chip = ui.pillChip(lbl, hz == curHz);
                chip.setOnClickListener(v -> { hapticTick(v); MessengerSettings.setRefreshRateHz(hz); onFullRebuild.run(); });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.MATERIAL_YOU_THEME) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Phong cách bảng màu Material You", "Material You palette style"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            String curStyle = MessengerSettings.getMaterialYouStyle();
            String[][] styles = {
                    {"tonal", MessengerI18n.t("Mặc định (Tonal)", "Tonal")},
                    {"vibrant", MessengerI18n.t("Rực rỡ (Vibrant)", "Vibrant")},
                    {"expressive", MessengerI18n.t("Sống động (Expressive)", "Expressive")},
                    {"neutral", MessengerI18n.t("Trung tính (Neutral)", "Neutral")}
            };
            for (final String[] st : styles) {
                Button chip = ui.pillChip(st[1], st[0].equals(curStyle));
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setMaterialYouStyle(st[0]);
                    MessengerAppearanceWave3Helpers.refreshMonetPalette(activity);
                    onFullRebuild.run();
                });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Nền đen tuyệt đối AMOLED", "AMOLED pure black surface"),
                    MessengerI18n.t("Giữ sắc nhấn Material You trên nền đen tuyền #000000.", "Keeps Material You accents on pure #000000 background."),
                    MessengerSettings.isMaterialYouPureBlack(),
                    checked -> {
                        MessengerSettings.setMaterialYouPureBlack(checked);
                        MessengerAppearanceWave3Helpers.refreshMonetPalette(activity);
                    }), 6);
            return box;
        }

        if (f == MessengerPatchFeature.RECORD_CALLS) {
            LinearLayout box = ui.column();
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Quay video màn hình cuộc gọi + âm thanh (.mp4)", "Record call screen video + audio (.mp4)"),
                    MessengerI18n.t("Quay cả hình ảnh cuộc gọi và âm thanh 2 chiều lưu thành .mp4 trong Movies/MessengerAurora; tắt để chỉ ghi âm .wav.",
                            "Captures both call screen video and two-way audio into .mp4 in Movies/MessengerAurora; turn off for audio-only .wav."),
                    MessengerSettings.isCallRecordingVideo(),
                    MessengerSettings::setCallRecordingVideo), 0);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Ghi âm 2 kênh tách biệt (Stereo)", "Stereo dual-channel recording"),
                    MessengerI18n.t("Tách giọng bạn (trái) và đối phương (phải); tắt để trộn Mono gọn nhẹ.",
                            "Separates local (L) and remote (R) voices; turn off for mixed Mono."),
                    MessengerSettings.isCallRecordingStereo(),
                    MessengerSettings::setCallRecordingStereo), 6);
            return box;
        }

        if (f == MessengerPatchFeature.USE_OWN_FONT) {
            LinearLayout box = ui.column();
            boolean hasCustom = MessengerSettingsActivity.hasCustomFile(activity, "zaxor-custom-font.ttf");
            ui.add(box, ui.text(hasCustom
                    ? MessengerI18n.t("Đang nạp tệp font tùy chỉnh (.ttf/.otf) — khởi động lại để áp dụng toàn bộ.",
                            "Custom font loaded (.ttf/.otf) — restart to apply everywhere.")
                    : MessengerI18n.t("Đang dùng font hệ thống. Bạn có thể nhập tệp .ttf/.otf không cần root:",
                            "Using system font. Pick a .ttf/.otf file via non-root SAF:"), 12f, ui.muted, false), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            Button pickBtn = ui.pillChip(MessengerI18n.t("📁 Chọn tệp font (.ttf/.otf)", "📁 Pick font (.ttf/.otf)"), false);
            pickBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerSettingsActivity.requestSafImport(activity, "*/*", "zaxor-custom-font.ttf", 20L * 1024 * 1024, () -> {
                    MessengerAppearanceWave3Helpers.reloadCustomFontCache();
                    onFullRebuild.run();
                });
            });
            flow.addView(pickBtn);
            if (hasCustom) {
                Button clearBtn = ui.pillChip(MessengerI18n.t("Khôi phục font hệ thống", "Reset to system font"), false);
                clearBtn.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettingsActivity.deleteCustomFile(activity, "zaxor-custom-font.ttf");
                    MessengerSettingsActivity.deleteCustomFile(activity, "zaxor-custom-font.otf");
                    MessengerAppearanceWave3Helpers.reloadCustomFontCache();
                    onFullRebuild.run();
                });
                flow.addView(clearBtn);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.LIQUID_GLASS_TAB_BAR || f == MessengerPatchFeature.TRANSLUCENT_CHAT_BARS) {
            LinearLayout box = ui.column();
            boolean vi = MessengerI18n.isVietnamese();
            ui.add(box, ui.text(MessengerI18n.t("Phong cách kính lỏng", "Liquid glass preset"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            String curStyle = MessengerSettings.getLiquidGlassStyle();
            for (final String styleId : app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle.ALL_STYLES) {
                String label = app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle.displayName(styleId, vi);
                Button chip = ui.pillChip(label, styleId.equals(curStyle));
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setLiquidGlassStyle(styleId);
                    onFullRebuild.run();
                });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            if (f == MessengerPatchFeature.LIQUID_GLASS_TAB_BAR) {
                ui.add(box, buildNestedSubSwitch(ui,
                        MessengerI18n.t("Kính lỏng thanh tìm kiếm đầu hộp thư", "Floating inbox search glass pill"),
                        MessengerI18n.t("Phủ kính nổi bo tròn cho ô Tìm kiếm đầu danh sách chat.",
                                "Styles the top inbox search bar as a translucent specular glass capsule."),
                        MessengerSettings.isGlassSearchBarEnabled(),
                        MessengerSettings::setGlassSearchBarEnabled), 8);
                ui.add(box, buildNestedSubSwitch(ui,
                        MessengerI18n.t("Đàn hồi co giãn & rung khi chuyển mục", "Elastic dock bounce & haptic tick"),
                        MessengerI18n.t("Giọt kính trượt mượt theo tab đang chọn kèm rung nhẹ 120Hz.",
                                "Glides the active glass drop with spring bounce and subtle haptic ticks."),
                        MessengerSettings.isGlassDockStretchEnabled(),
                        MessengerSettings::setGlassDockStretchEnabled), 4);
            }
            return box;
        }

        if (f == MessengerPatchFeature.SEE_THROUGH_TAB_BAR) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Độ mờ thanh điều hướng", "Tab bar opacity"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            int curOp = MessengerSettings.getTabBarOpacityPct();
            for (final int op : new int[]{30, 50, 70, 85}) {
                Button chip = ui.pillChip(op + "%", op == curOp);
                chip.setOnClickListener(v -> { hapticTick(v); MessengerSettings.setTabBarOpacityPct(op); onFullRebuild.run(); });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.CUSTOM_HOME_HEADER) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Tùy chỉnh chữ Tiêu đề Trang chủ", "Configure Custom Home Header"));
            btn.setOnClickListener(v -> { hapticTick(v); showHomeHeaderDialog(activity, ui); });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.HIDE_CHOSEN_CHATS
                || f == MessengerPatchFeature.PIN_MORE_CHATS) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Quản lý Đoạn chat ẩn & Ghim cục bộ", "Manage Hidden Chats & Local Pins"));
            btn.setOnClickListener(v -> { hapticTick(v); showWave3VaultDialog(activity, ui); });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.RECALLED_MESSAGE_VAULT) {
            LinearLayout box = ui.column();
            int cnt = MessengerRecalledVaultStore.getCount();
            Button openVault = ui.tonalButton(MessengerI18n.t(
                    "Mở Kho tin nhắn thu hồi (" + cnt + " mục)",
                    "Open Recalled Message Vault (" + cnt + " items)"));
            openVault.setOnClickListener(v -> {
                hapticTick(v);
                MessengerRecalledVaultStudio.show(activity, ui, onFullRebuild);
            });
            ui.add(box, openVault, 2);
            Button styleBtn = ui.tonalButton(MessengerI18n.t(
                    "🎨 Tùy chỉnh màu & hiệu ứng chữ thu hồi (" + MessengerSettings.getRecalledTextEffect() + ")",
                    "🎨 Customize recalled color & text animation (" + MessengerSettings.getRecalledTextEffect() + ")"));
            styleBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave13Helpers.showRecalledStyleStudioSheet(activity);
            });
            ui.add(box, styleBtn, 2);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Gắn nhãn đỏ [Đã thu hồi] trong đoạn chat", "Show crimson [Recalled] badge in chat"),
                    MessengerI18n.t("Đánh dấu rõ ràng tin nhắn văn bản đã bị thu hồi ngay dưới nội dung gốc.",
                            "Appends a bold crimson [Recalled] tag directly under restored text messages."),
                    MessengerSettings.isRecalledBadgeEnabled(),
                    MessengerSettings::setRecalledBadgeEnabled), 6);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Lưu vào Kho cục bộ có tìm kiếm", "Archive in searchable local Vault"),
                    MessengerI18n.t("Giữ tối đa 500 tin nhắn thu hồi trên máy (không bao giờ đồng bộ ra ngoài).",
                            "Stores up to 500 recalled entries on-device (never exported in settings backup)."),
                    MessengerSettings.isRecalledVaultLogEnabled(),
                    MessengerSettings::setRecalledVaultLogEnabled), 4);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Lưu ảnh, thoại, nhãn dán & video thu hồi", "Archive recalled photos, voice, stickers & video"),
                    MessengerI18n.t("Tự sao lưu tệp media (tối đa 100 MB) để xem lại và lưu về máy ngay cả khi đã gỡ.",
                            "Archives media locally (100 MB LRU cap) so photos, voice notes, and stickers stay viewable."),
                    MessengerSettings.isRecalledMediaArchiveEnabled(),
                    MessengerSettings::setRecalledMediaArchiveEnabled), 4);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Khôi phục dòng xem trước hộp thư", "Restore inbox snippet preview"),
                    MessengerI18n.t("Thay dòng '... đã xóa một tin nhắn' ngoài danh sách chat bằng nội dung gốc.",
                            "Replaces '... unsent a message' in the inbox list with the original message preview."),
                    MessengerSettings.isRecalledInboxSnippetEnabled(),
                    MessengerSettings::setRecalledInboxSnippetEnabled), 4);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Giữ cả tin nhắn do chính bạn thu hồi", "Also keep messages you unsend"),
                    MessengerI18n.t("Tiện để kiểm thử nhanh hoặc xem lại tin chính mình lỡ thu hồi.",
                            "Handy for quick self-testing or reviewing messages you accidentally unsent."),
                    MessengerSettings.isRecalledKeepOwnEnabled(),
                    MessengerSettings::setRecalledKeepOwnEnabled), 4);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Lưu lịch sử sửa tin nhắn ([Đã sửa · Gốc])", "Capture message edit history ([Edited · Orig])"),
                    MessengerI18n.t("Ghi lại toàn bộ các phiên bản trước khi chỉnh sửa và gắn nhãn hổ phách ngay dưới tin nhắn.",
                            "Records previous text versions when a message is edited and displays an amber original-text badge."),
                    MessengerSettings.isRecalledEditHistoryEnabled(),
                    MessengerSettings::setRecalledEditHistoryEnabled), 4);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Thông báo ngay khi ai đó thu hồi tin nhắn", "Instant alert when someone unsends"),
                    MessengerI18n.t("Bắn thông báo cục bộ kèm lối tắt mở thẳng Kho tin nhắn thu hồi (chạm để xem ngay).",
                            "Fires a local notification with a direct deep-link into Recalled Message Vault."),
                    MessengerSettings.isRecalledInstantAlertEnabled(),
                    MessengerSettings::setRecalledInstantAlertEnabled), 4);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Khóa Kho bằng sinh trắc học / Mã PIN thiết bị", "Lock Vault with biometrics or device PIN"),
                    MessengerI18n.t("Yêu cầu xác thực vân tay, khuôn mặt hoặc mã PIN trước khi xem Kho tin nhắn thu hồi.",
                            "Requires biometric or device PIN verification before opening the Recalled Message Vault."),
                    MessengerSettings.isRecalledVaultLockEnabled(),
                    MessengerSettings::setRecalledVaultLockEnabled), 4);
            return box;
        }

        if (f == MessengerPatchFeature.INLINE_TRANSLATE) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Ngôn ngữ dịch mặc định:", "Default target language:"), 12f, ui.muted, true), 2);
            MessengerSettingsUi.WrapFlowLayout langFlow =
                    new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            String curLang = MessengerSettings.getTranslateTargetLang();
            String[][] langs = {
                    {"vi", "Tiếng Việt"},
                    {"en", "English"},
                    {"ja", "日本語"},
                    {"ko", "한국어"},
                    {"zh-CN", "中文"}
            };
            for (final String[] l : langs) {
                Button chip = ui.pillChip(l[1], l[0].equals(curLang));
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setTranslateTargetLang(l[0]);
                    onFullRebuild.run();
                });
                langFlow.addView(chip);
            }
            ui.add(box, langFlow, 6);
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Cho phép ghim nhãn [Dịch: ...] dưới tin nhắn", "Allow pinned [Translated: ...] badges"),
                    MessengerI18n.t("Hiển thị bản dịch đã ghim bằng nhãn xanh ngay dưới bong bóng tin nhắn trong đoạn chat.",
                            "Displays pinned translations as a teal badge directly below the chat bubble."),
                    MessengerSettings.isTranslatePinBadgeEnabled(),
                    MessengerSettings::setTranslatePinBadgeEnabled), 6);
            return box;
        }

        if (f == MessengerPatchFeature.SMART_AUTO_REPLY) {
            LinearLayout box = ui.column();
            String kw = MessengerSettings.getAutoReplyKeywordsCsv();
            boolean quietNow = MessengerAutoReplyEngine.isCurrentlyInQuietMode();
            String statusSummary = quietNow
                    ? MessengerI18n.t("Chế độ yên lặng: ĐANG BẬT · Giãn cách " + MessengerSettings.getAutoReplyCooldownSec() + " giây",
                            "Quiet Mode: ACTIVE · Cooldown " + MessengerSettings.getAutoReplyCooldownSec() + "s")
                    : MessengerI18n.t(
                            "Từ khóa: " + (kw.isEmpty() ? "(chưa đặt)" : kw) + " · Giãn cách " + MessengerSettings.getAutoReplyCooldownSec() + " giây",
                            "Keywords: " + (kw.isEmpty() ? "(none)" : kw) + " · Cooldown " + MessengerSettings.getAutoReplyCooldownSec() + "s");
            ui.add(box, ui.text(statusSummary, 12f, quietNow ? ui.accent : ui.muted, false), 2);
            Button configBtn = ui.tonalButton(MessengerI18n.t(
                    "Cấu hình Tự động trả lời & Chế độ yên lặng",
                    "Configure Auto-Reply & Quiet Mode"));
            configBtn.setOnClickListener(v -> {
                hapticTick(v);
                showSmartAutoReplyConfigDialog(activity, ui, onFullRebuild);
            });
            ui.add(box, configBtn, 6);
            return box;
        }

        if (f == MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS) {
            LinearLayout box = ui.column();
            String curTz = MessengerSettings.getTimestampDefaultTimezone();
            ui.add(box, ui.text(
                    MessengerI18n.t(
                            "Múi giờ hiển thị mặc định: " + MessengerTimestampHelper.describeTimeZoneId(curTz),
                            "Default display timezone: " + MessengerTimestampHelper.describeTimeZoneId(curTz)),
                    12f, ui.muted, true), 2);
            MessengerSettingsUi.WrapFlowLayout tzFlow =
                    new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            for (final String[] preset : MessengerTimestampHelper.TIMEZONE_PRESETS) {
                final String tzId = preset[0];
                String label = MessengerI18n.t(preset[1], preset[2]);
                Button chip = ui.pillChip(label, tzId.equals(curTz));
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setTimestampDefaultTimezone(tzId);
                    onFullRebuild.run();
                });
                tzFlow.addView(chip);
            }
            ui.add(box, tzFlow, 6);
            int customCount = MessengerTimestampHelper.getAllThreadTimeZones().size();
            Button perThreadBtn = ui.tonalButton(MessengerI18n.t(
                    "Múi giờ riêng theo từng đoạn chat (" + customCount + ")",
                    "Per-thread contact timezones (" + customCount + ")"));
            perThreadBtn.setOnClickListener(v -> {
                hapticTick(v);
                showPerThreadTimezoneDialog(activity, ui, onFullRebuild);
            });
            ui.add(box, perThreadBtn, 8);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_PER_CHAT_LOCK) {
            LinearLayout box = ui.column();
            int lockedCnt = MessengerWave7Helpers.getLockedThreads().size();
            Button lockMgrBtn = ui.tonalButton(MessengerI18n.t(
                    "Quản lý đoạn chat đã khóa (" + lockedCnt + ")",
                    "Manage locked private chats (" + lockedCnt + ")"));
            lockMgrBtn.setOnClickListener(v -> {
                hapticTick(v);
                showPerChatLockManagerDialog(activity, ui, onFullRebuild);
            });
            ui.add(box, lockMgrBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SCHEDULED_DISPATCH) {
            LinearLayout box = ui.column();
            int qCnt = MessengerWave8Helpers.getScheduledQueue().size();
            Button schedBtn = ui.tonalButton(MessengerI18n.t(
                    "Quản lý hàng đợi hẹn giờ (" + qCnt + ")",
                    "Manage scheduled queue (" + qCnt + ")"));
            schedBtn.setOnClickListener(v -> {
                hapticTick(v);
                showQuickScheduledDialog(activity, ui, onFullRebuild);
            });
            ui.add(box, schedBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_E2EE_PINNED_BANNER) {
            LinearLayout box = ui.column();
            int pCnt = MessengerWave8Helpers.getAllPinnedMessages().size();
            Button pinBtn = ui.tonalButton(MessengerI18n.t(
                    "Ghim tin nhắn cho đoạn chat đang mở (" + pCnt + ")",
                    "Pin message for current chat (" + pCnt + ")"));
            pinBtn.setOnClickListener(v -> {
                hapticTick(v);
                showQuickPinBannerDialog(activity, ui, onFullRebuild);
            });
            ui.add(box, pinBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_KEYWORD_SHIELD) {
            LinearLayout box = ui.column();
            String curKw = MessengerSettings.getKeywordShieldCsv();
            ui.add(box, ui.text(MessengerI18n.t(
                    "Từ khóa đang che: " + (curKw.isEmpty() ? "(chưa đặt)" : curKw),
                    "Shielded keywords: " + (curKw.isEmpty() ? "(none)" : curKw)), 12f, ui.muted, false), 2);
            Button kwBtn = ui.tonalButton(MessengerI18n.t("Chỉnh danh sách từ khóa che", "Edit shielded keywords"));
            kwBtn.setOnClickListener(v -> {
                hapticTick(v);
                showSimpleTextPrefDialog(activity, ui,
                        MessengerI18n.t("Khiên lọc từ khóa (X0R)", "X0R Keyword Shield"),
                        MessengerI18n.t("Nhập từ khóa cách nhau bằng dấu phẩy:", "Enter comma-separated keywords:"),
                        MessengerSettings.getKeywordShieldCsv(),
                        val -> { MessengerSettings.setKeywordShieldCsv(val); onFullRebuild.run(); });
            });
            ui.add(box, kwBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_ACTION_MENU_EDITOR) {
            LinearLayout box = ui.column();
            Button actBtn = ui.tonalButton(MessengerI18n.t("Chọn nhãn nút muốn ẩn", "Configure hidden action labels"));
            actBtn.setOnClickListener(v -> {
                hapticTick(v);
                showSimpleTextPrefDialog(activity, ui,
                        MessengerI18n.t("Ẩn mục trong menu tin nhắn (X0R)", "Hide message menu actions (X0R)"),
                        MessengerI18n.t("Nhập nhãn nút muốn ẩn (cách nhau bằng dấu phẩy):", "Enter action labels to hide (comma-separated):"),
                        MessengerSettings.getHiddenMsgActionsCsv(),
                        val -> { MessengerSettings.setHiddenMsgActionsCsv(val); onFullRebuild.run(); });
            });
            ui.add(box, actBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_THREAD_TIME_JUMP) {
            LinearLayout box = ui.column();
            Button jumpBtn = ui.tonalButton(MessengerI18n.t("⬆ Nhảy lên tin cũ nhất (đoạn chat đang mở)", "⬆ Jump to oldest loaded message"));
            jumpBtn.setOnClickListener(v -> {
                hapticTick(v);
                activity.finish();
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    Activity top = MessengerRuntime.getCurrentActivity();
                    boolean ok = MessengerWave8Helpers.jumpToOldestLoadedMessage(top);
                    if (top != null && !ok) {
                        Toast.makeText(top, MessengerI18n.t("Hãy mở một đoạn chat trước!", "Open a chat first!"), Toast.LENGTH_SHORT).show();
                    }
                }, 350L);
            });
            ui.add(box, jumpBtn, 4);
            Button dateBtn = ui.tonalButton(MessengerI18n.t("📅 Chọn mốc ngày cần nhảy", "📅 Pick target date to jump"));
            dateBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave14Helpers.showDateJumpPicker(activity);
            });
            ui.add(box, dateBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CLIPBOARD_IMAGE_PASTE) {
            LinearLayout box = ui.column();
            Button pasteBtn = ui.tonalButton(MessengerI18n.t("📋 Dán ảnh từ Clipboard vào Messenger", "📋 Paste clipboard image to Messenger"));
            pasteBtn.setOnClickListener(v -> {
                hapticTick(v);
                if (!MessengerWave8Helpers.shareClipboardImageToMessenger(activity)) {
                    Toast.makeText(activity, MessengerI18n.t("Khay nhớ tạm chưa có ảnh nào.", "No image URI found in clipboard."), Toast.LENGTH_SHORT).show();
                }
            });
            ui.add(box, pasteBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_NATIVE_CAMERA_STORY) {
            LinearLayout box = ui.column();
            MessengerSettingsUi.WrapFlowLayout camFlow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            Button photoCam = ui.pillChip(MessengerI18n.t("📷 Chụp ảnh Camera gốc", "📷 Native Photo Camera"), false);
            photoCam.setOnClickListener(v -> { hapticTick(v); MessengerWave8Helpers.launchSystemCamera(activity, false); });
            Button videoCam = ui.pillChip(MessengerI18n.t("🎥 Quay video Camera gốc", "🎥 Native Video Camera"), false);
            videoCam.setOnClickListener(v -> { hapticTick(v); MessengerWave8Helpers.launchSystemCamera(activity, true); });
            camFlow.addView(photoCam);
            camFlow.addView(videoCam);
            ui.add(box, camFlow, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_VIP_PRESENCE_RADAR) {
            LinearLayout box = ui.column();
            final String curTk = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
            int vipCnt = MessengerWave9Helpers.getVipContacts().size();
            boolean isVip = curTk != null && !curTk.isEmpty() && MessengerWave9Helpers.getVipContacts().contains(curTk);
            Button vipBtn = ui.tonalButton(isVip
                    ? MessengerI18n.t("⭐ Bỏ theo dõi VIP đoạn chat đang mở (" + vipCnt + ")", "⭐ Remove current chat from VIP (" + vipCnt + ")")
                    : MessengerI18n.t("⭐ Theo dõi VIP đoạn chat đang mở (" + vipCnt + ")", "⭐ Track current chat as VIP (" + vipCnt + ")"));
            vipBtn.setOnClickListener(v -> {
                hapticTick(v);
                if (curTk == null || curTk.isEmpty()) {
                    Toast.makeText(activity, MessengerI18n.t("Hãy mở 1 đoạn chat trước!", "Open a chat first!"), Toast.LENGTH_SHORT).show();
                    return;
                }
                MessengerWave9Helpers.setVipContact(curTk, !isVip);
                onFullRebuild.run();
            });
            ui.add(box, vipBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CUSTOM_CHAT_AUDIO) {
            LinearLayout box = ui.column();
            Button chimeBtn = ui.tonalButton(MessengerI18n.t("🔔 Nghe thử âm báo chat X0R", "🔔 Test X0R chat chime"));
            chimeBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave9Helpers.playCustomChatChime(activity);
            });
            ui.add(box, chimeBtn, 4);
            MessengerSettingsUi.WrapFlowLayout sndFlow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            Button inBtn = ui.pillChip(MessengerI18n.t("📥 Tin đến", "📥 Incoming"), false);
            inBtn.setOnClickListener(v -> { hapticTick(v); MessengerWave14Helpers.playCustomSoundEvent(activity, "incoming"); });
            Button outBtn = ui.pillChip(MessengerI18n.t("📤 Tin đi", "📤 Outgoing"), false);
            outBtn.setOnClickListener(v -> { hapticTick(v); MessengerWave14Helpers.playCustomSoundEvent(activity, "outgoing"); });
            Button reactBtn = ui.pillChip(MessengerI18n.t("❤️ Cảm xúc", "❤️ Reaction"), false);
            reactBtn.setOnClickListener(v -> { hapticTick(v); MessengerWave14Helpers.playCustomSoundEvent(activity, "reaction"); });
            sndFlow.addView(inBtn);
            sndFlow.addView(outBtn);
            sndFlow.addView(reactBtn);
            ui.add(box, sndFlow, 4);
            return box;
        }

        if (f == MessengerPatchFeature.HIDE_TYPING_INDICATOR) {
            LinearLayout box = ui.column();
            boolean hideIn = MessengerSettings.isHideIncomingTypingEnabled();
            Button inTypingBtn = ui.tonalButton(hideIn
                    ? MessengerI18n.t("👁 Đang ẩn chấm '...' của đối phương (Bấm để tắt)", "👁 Hiding others' typing '...' (Tap to disable)")
                    : MessengerI18n.t("👁 Ẩn luôn chấm '...' khi đối phương đang gõ", "👁 Also hide others' incoming typing '...'"));
            inTypingBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerSettings.setHideIncomingTypingEnabled(!hideIn);
                onFullRebuild.run();
            });
            ui.add(box, inTypingBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_PATCH_UPDATE_CHECKER) {
            LinearLayout box = ui.column();
            Button updBtn = ui.tonalButton(MessengerI18n.t("🔄 Kiểm tra bản vá KazeXor mới nhất", "🔄 Check latest KazeXor patch release"));
            updBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave14Helpers.checkLatestPatchRelease(activity);
            });
            ui.add(box, updBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SEND_INSTANTS_FROM_GALLERY) {
            LinearLayout box = ui.column();
            Button galBtn = ui.tonalButton(MessengerI18n.t("🖼 Chọn ảnh từ Thư viện cho Instants", "🖼 Pick Gallery photo for Instants"));
            galBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave14Helpers.launchGalleryForInstants(activity);
            });
            ui.add(box, galBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_VOICE_NOTE_TRANSCRIBER) {
            LinearLayout box = ui.column();
            Button trBtn = ui.tonalButton(MessengerI18n.t("🎙 Mở trình chuyển giọng nói sang chữ", "🎙 Launch voice-to-text transcriber"));
            trBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.launchVoiceTranscriber(activity);
            });
            ui.add(box, trBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CUSTOM_LOCATION_PIN) {
            LinearLayout box = ui.column();
            Button pinBtn = ui.tonalButton(MessengerI18n.t("📍 Tạo link ghim tọa độ tùy chọn", "📍 Create custom map pin link"));
            pinBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.showCustomLocationPinSheet(activity);
            });
            ui.add(box, pinBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_AUTO_CACHE_HYGIENE) {
            LinearLayout box = ui.column();
            Button pruneBtn = ui.tonalButton(MessengerI18n.t("🧹 Dọn ngay bộ nhớ đệm cũ (>7 ngày)", "🧹 Prune stale media cache (>7 days)"));
            pruneBtn.setOnClickListener(v -> {
                hapticTick(v);
                long bytes = MessengerWave15Helpers.pruneStaleMediaCache(activity);
                long kb = bytes / 1024L;
                Toast.makeText(activity, MessengerI18n.t(
                        "✅ Đã giải phóng " + kb + " KB rác bộ nhớ đệm cũ!",
                        "✅ Reclaimed " + kb + " KB of stale cache!"), Toast.LENGTH_SHORT).show();
            });
            ui.add(box, pruneBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_DECOY_PIN_PANIC_MODE) {
            LinearLayout box = ui.column();
            Button decoyBtn = ui.tonalButton(MessengerI18n.t("🛡 Cài mã PIN giả ngụy trang", "🛡 Set decoy panic PIN"));
            decoyBtn.setOnClickListener(v -> {
                hapticTick(v);
                showSimpleTextPrefDialog(activity, ui,
                        MessengerI18n.t("Mã PIN giả ngụy trang", "Decoy Panic PIN"),
                        MessengerI18n.t("Nhập 4-6 chữ số PIN giả (khác PIN chính):", "Enter 4-6 digit decoy PIN:"),
                        null,
                        val -> {
                            if (val == null || (!val.isEmpty() && !val.matches("[0-9]{4,6}"))) {
                                Toast.makeText(activity, MessengerI18n.t("PIN phải có 4–6 chữ số", "Use 4–6 digits"), Toast.LENGTH_SHORT).show();
                                return;
                            }
                            MessengerSettings.putString("msg_x0r_decoy_pin", val);
                            onFullRebuild.run();
                        }, true);
            });
            ui.add(box, decoyBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_GHOST_EYE_QUICK_SWITCH) {
            LinearLayout box = ui.column();
            Button ghostBtn = ui.tonalButton(MessengerI18n.t("👁 Đổi nhanh Đọc trộm / Đã xem", "👁 Toggle Ghost Read instantly"));
            ghostBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave16Helpers.toggleGhostEyeQuick(activity);
                onFullRebuild.run();
            });
            ui.add(box, ghostBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CHAT_QR_VIETQR_BRIDGE) {
            LinearLayout box = ui.column();
            Button qrBtn = ui.tonalButton(MessengerI18n.t("📷 Mở nhanh ảnh mã QR / VietQR", "📷 Open QR / VietQR image bridge"));
            qrBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave16Helpers.launchQrScannerBridge(activity);
            });
            ui.add(box, qrBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_DISGUISED_CHAT_SHORTCUT) {
            LinearLayout box = ui.column();
            Button scBtn = ui.tonalButton(MessengerI18n.t("📌 Ghim phím tắt ngụy trang ra màn hình chính", "📌 Pin disguised home-screen shortcut"));
            scBtn.setOnClickListener(v -> {
                hapticTick(v);
                boolean ok = MessengerWave16Helpers.pinDisguisedChatShortcut(activity,
                        MessengerI18n.t("Ghi chú nhanh", "Quick Notes"), "main");
                Toast.makeText(activity, ok
                        ? MessengerI18n.t("✅ Đã gửi yêu cầu ghim phím tắt ngụy trang!", "✅ Pin shortcut request sent!")
                        : MessengerI18n.t("Launcher hiện tại không hỗ trợ ghim phím tắt.", "Launcher does not support pinned shortcuts."),
                        Toast.LENGTH_SHORT).show();
            });
            ui.add(box, scBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_IOS_CALL_ISLAND) {
            LinearLayout box = ui.column();
            Button prevBtn = ui.tonalButton(MessengerI18n.t("👀 Xem thử Đảo cuộc gọi Kính Lỏng iOS ngay", "👀 Preview iOS Liquid Glass Call Island"));
            prevBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerCallIslandOverlay.showPreview(activity);
            });
            ui.add(box, prevBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_IOS_MESSAGE_ISLAND) {
            LinearLayout box = ui.column();
            Button prevBtn = ui.tonalButton(MessengerI18n.t("💬 Xem thử Đảo tin nhắn & Trả lời nhanh", "💬 Preview Message Dynamic Island"));
            prevBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave17ApexHelpers.showMessageIslandPreview(activity);
            });
            ui.add(box, prevBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_IOS_GLASS_PIN_LOCK) {
            LinearLayout box = ui.column();
            Button pinBtn = ui.tonalButton(MessengerI18n.t("🔐 Xem thử màn hình khóa PIN Kính Lỏng iOS 27", "🔐 Preview iOS 27 Glass PIN Lock"));
            pinBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave17ApexHelpers.showIosGlassPinLockDialog(activity, null, null);
            });
            ui.add(box, pinBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CROSS_APP_REF_PIN) {
            LinearLayout box = ui.column();
            Button pinBtn = ui.tonalButton(MessengerI18n.t("📌 Ghim bộ nhớ tạm thành thẻ nổi ngay", "📌 Pin clipboard as floating card"));
            pinBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave17ApexHelpers.showCrossAppReferencePin(activity, null);
            });
            ui.add(box, pinBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SENSITIVE_RECALL_TIMER) {
            LinearLayout box = ui.column();
            Button tBtn = ui.tonalButton(MessengerI18n.t("⏱ Đặt nhắc thu hồi sau 5 phút", "⏱ Set 5-minute recall reminder"));
            tBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave17ApexHelpers.scheduleSensitiveRecallReminder(activity, null, 5);
            });
            ui.add(box, tBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_STORAGE_CHAT_INSIGHTS) {
            LinearLayout box = ui.column();
            Button sBtn = ui.tonalButton(MessengerI18n.t("📊 Quét & xem dung lượng bộ nhớ đệm ngay", "📊 Scan & view local cache breakdown"));
            sBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave17ApexHelpers.showStorageInsightsDialog(activity);
            });
            ui.add(box, sBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_IOS_TAPTIC_HAPTICS) {
            LinearLayout box = ui.column();
            Button hBtn = ui.tonalButton(MessengerI18n.t("📳 Thử nhịp rung Taptic iOS 27 ngay", "📳 Test iOS 27 Taptic pulse now"));
            hBtn.setOnClickListener(v -> MessengerWave17ApexHelpers.playTapticPreview(activity));
            ui.add(box, hBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SEND_ANY_FILE) {
            LinearLayout box = ui.column();
            Button pickBtn = ui.tonalButton(MessengerI18n.t("📎 Chọn tệp bất kỳ để gửi", "📎 Pick any file to send"));
            pickBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave10Helpers.launchAnyFilePicker(activity);
            });
            ui.add(box, pickBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_QUICK_MACROS) {
            LinearLayout box = ui.column();
            Button macroBtn = ui.tonalButton(MessengerI18n.t("⚡ Mở bảng Tin Nhắn Mẫu (Kính Lỏng)", "⚡ Open Quick Macros (Liquid Glass)"));
            macroBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave10Helpers.showQuickMacrosGlassSheet(activity);
            });
            ui.add(box, macroBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_VOICE_SPEED_STUDIO) {
            LinearLayout box = ui.column();
            String curSpd = String.format(Locale.US, "%.2gx", MessengerWave10Helpers.getVoicePlaybackSpeed());
            Button spdBtn = ui.tonalButton(MessengerI18n.t("🎙️ Chọn tốc độ Voice (" + curSpd + ")", "🎙️ Voice speed (" + curSpd + ")"));
            spdBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave10Helpers.showVoiceSpeedGlassSheet(activity);
            });
            ui.add(box, spdBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_DOUBLE_TAP_ACTION) {
            LinearLayout box = ui.column();
            Button dtBtn = ui.tonalButton(MessengerI18n.t("👆 Chọn hành động chạm đúp", "👆 Configure double-tap gesture"));
            dtBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave10Helpers.showDoubleTapModeGlassSheet(activity);
            });
            ui.add(box, dtBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SMART_CACHE_CLEANER) {
            LinearLayout box = ui.column();
            Button cleanBtn = ui.tonalButton(MessengerI18n.t("🧹 Quét & dọn rác cache (Kính Lỏng)", "🧹 Scan & clean cache (Liquid Glass)"));
            cleanBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave10Helpers.showSmartCacheCleanerGlassSheet(activity);
            });
            ui.add(box, cleanBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CONTACT_NOTES) {
            LinearLayout box = ui.column();
            Button noteBtn = ui.tonalButton(MessengerI18n.t("📝 Mở Sổ tay ghi chú đoạn chat này", "📝 Open private note for this chat"));
            noteBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave11Helpers.showContactNoteGlassSheet(activity);
            });
            ui.add(box, noteBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_MESSAGE_REMINDER) {
            LinearLayout box = ui.column();
            Button remBtn = ui.tonalButton(MessengerI18n.t("🔔 Đặt lịch nhắc trả lời (Kính Lỏng)", "🔔 Schedule follow-up reminder"));
            remBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave11Helpers.showReminderGlassSheet(activity);
            });
            ui.add(box, remBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_VAULT_ENCRYPTED_BACKUP) {
            LinearLayout box = ui.column();
            Button bakBtn = ui.tonalButton(MessengerI18n.t("🔐 Xuất sao lưu Kho thu hồi (.x0r AES-256)", "🔐 Export encrypted Vault (.x0r AES-256)"));
            bakBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave11Helpers.showEncryptedVaultBackupDialog(activity);
            });
            ui.add(box, bakBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CHAT_FONT_SCALE) {
            LinearLayout box = ui.column();
            Button fontBtn = ui.tonalButton(MessengerI18n.t(
                    "🔤 Chọn cỡ chữ Messenger (" + MessengerWave11Helpers.getChatFontScalePct() + "%)",
                    "🔤 Messenger font scale (" + MessengerWave11Helpers.getChatFontScalePct() + "%)"));
            fontBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave11Helpers.showFontScaleGlassSheet(activity);
            });
            ui.add(box, fontBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CHAT_QUICK_DOCK) {
            LinearLayout box = ui.column();
            Button dockBtn = ui.tonalButton(MessengerI18n.t("✦ Mở ngay Bảng Công Cụ Nhanh Kính Lỏng", "✦ Open Liquid Glass Quick-Dock now"));
            dockBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave11Helpers.showQuickDockGlassSheet(activity);
            });
            ui.add(box, dockBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_PHOTO_WATERMARK) {
            LinearLayout box = ui.column();
            Button wmBtn = ui.tonalButton(MessengerI18n.t("🛡️ Mở Studio Đóng Dấu Chìm Ảnh & CCCD", "🛡️ Open Photo Watermark Studio"));
            wmBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave12Helpers.showPhotoWatermarkGlassSheet(activity);
            });
            ui.add(box, wmBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SENSITIVE_LEAK_GUARD) {
            LinearLayout box = ui.column();
            Button lgBtn = ui.tonalButton(MessengerI18n.t("🔎 Quét thử Lá chắn CCCD / Thẻ / OTP", "🔎 Test CCCD / Card / OTP Detector"));
            lgBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave12Helpers.showLeakGuardStudioGlassSheet(activity);
            });
            ui.add(box, lgBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_VAULT_HTML_EXPORTER) {
            LinearLayout box = ui.column();
            Button htmlBtn = ui.tonalButton(MessengerI18n.t("📄 Xuất biên bản Kho thu hồi (.HTML in PDF)", "📄 Export Vault HTML Dossier (Print PDF)"));
            htmlBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave12Helpers.showVaultHtmlExportGlassSheet(activity);
            });
            ui.add(box, htmlBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_CUSTOM_ACCENT_COLOR) {
            LinearLayout box = ui.column();
            Button colBtn = ui.tonalButton(MessengerI18n.t("🎨 Mở Studio Màu Chủ Đạo (" + MessengerSettings.getWave13AccentHex() + ")",
                    "🎨 Open Accent Color Studio (" + MessengerSettings.getWave13AccentHex() + ")"));
            colBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave13Helpers.showAccentColorGlassSheet(activity);
            });
            ui.add(box, colBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_META_ONE_APP_ICONS) {
            LinearLayout box = ui.column();
            Button iconBtn = ui.tonalButton(MessengerI18n.t(
                    "✨ Chọn Biểu Tượng KazeXor & Meta One (13 mẫu • Đang dùng: " + MessengerWave13Helpers.getCurrentLauncherIconLabel(activity) + ")",
                    "✨ Choose KazeXor & Meta One Icon (13 styles • Active: " + MessengerWave13Helpers.getCurrentLauncherIconLabel(activity) + ")"));
            iconBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave13Helpers.showMetaOneAppIconSheet(activity);
            });
            ui.add(box, iconBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_UNLOCK_HIDDEN_FEATURES) {
            LinearLayout box = ui.column();
            Button hidBtn = ui.tonalButton(MessengerI18n.t(
                    "🔓 Mở Studio Tính Năng Ẩn & Công Cụ Nội Bộ Meta",
                    "🔓 Open Hidden Features & Meta Internal Tools"));
            hidBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave13Helpers.showHiddenFeaturesStudioSheet(activity);
            });
            ui.add(box, hidBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_QUICKSNAP_DAILY_VAULT) {
            LinearLayout box = ui.column();
            Button qsBtn = ui.tonalButton(MessengerI18n.t(
                    "📸 Mở Kho Quicksnap Theo Ngày (Xem lại cả ngày)",
                    "📸 Open Quicksnap Daily Replay Vault"));
            qsBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerQuicksnapVault.showQuicksnapDailyVaultSheet(activity);
            });
            ui.add(box, qsBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SMART_24MB_VIDEO_COMPRESSOR) {
            LinearLayout box = ui.column();
            Button vBtn = ui.tonalButton(MessengerI18n.t(
                    "🎬 Mở Máy Tính Bitrate Video Chuẩn 24MB",
                    "🎬 Open 24MB Video Bitrate Calculator"));
            vBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.showVideoCompressorStudioSheet(activity);
            });
            ui.add(box, vBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SMART_INBOX_FILTER) {
            LinearLayout box = ui.column();
            String curMode = MessengerWave15Helpers.getActiveInboxFilterMode();
            Button fBtn = ui.tonalButton(MessengerI18n.t(
                    "🗂 Chọn Chế Độ Lọc Hộp Thư (" + curMode + ")",
                    "🗂 Choose Smart Inbox Filter (" + curMode + ")"));
            fBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.showSmartInboxFilterSheet(activity, onFullRebuild);
            });
            ui.add(box, fBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_LIVE_COMPOSER_TRANSLATOR) {
            LinearLayout box = ui.column();
            Button tBtn = ui.tonalButton(MessengerI18n.t(
                    "🌐 Mở Khung Dịch Nhanh Tin Nhắn Sắp Gửi",
                    "🌐 Open Outgoing Composer Translator"));
            tBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.showLiveComposerTranslatorSheet(activity);
            });
            ui.add(box, tBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_UNREAD_DIGEST_STUDIO) {
            LinearLayout box = ui.column();
            Button dBtn = ui.tonalButton(MessengerI18n.t(
                    "📌 Mở Bảng Tóm Tắt Nhắc Tên, Link & Số Tiền",
                    "📌 Open Mentions, Links & Amounts Digest"));
            dBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.showUnreadDigestStudioSheet(activity);
            });
            ui.add(box, dBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_MULTI_PHOTO_PDF_BUNDLER) {
            LinearLayout box = ui.column();
            Button pdfBtn = ui.tonalButton(MessengerI18n.t(
                    "📄 Gộp Ngay Ảnh Tài Liệu Đã Lưu Thành 1 Tệp PDF",
                    "📄 Bundle Saved Document Photos Into 1 PDF"));
            pdfBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.launchMultiPhotoPdfPicker(activity);
            });
            ui.add(box, pdfBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SMART_TEXT_FORMATTER) {
            LinearLayout box = ui.column();
            Button fmtBtn = ui.tonalButton(MessengerI18n.t(
                    "📝 Mở Studio Đánh Số Danh Sách & Chia Đoạn",
                    "📝 Open Smart Text Formatter & Splitter"));
            fmtBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.showSmartTextFormatterSheet(activity);
            });
            ui.add(box, fmtBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_GALLERY_TO_COMPOSER_BRIDGE) {
            LinearLayout box = ui.column();
            Button galBtn = ui.tonalButton(MessengerI18n.t(
                    "🖼 Chọn Ảnh Thư Viện Ngoài Đưa Vào Khung Chat",
                    "🖼 Pick External Gallery Media for Chat"));
            galBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave15Helpers.launchGalleryToComposerBridge(activity);
            });
            ui.add(box, galBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_GMSCORE_PUSH_ROUTING) {
            LinearLayout box = ui.column();
            Button gmsBtn = ui.tonalButton(MessengerI18n.t(
                    "📡 Kiểm Tra Trạng Thái MicroG / GmsCore Push",
                    "📡 Check MicroG / GmsCore Push Status"));
            gmsBtn.setOnClickListener(v -> {
                hapticTick(v);
                boolean ok = MessengerWave15Helpers.isGmsCoreOrMicrogAvailable(activity);
                Toast.makeText(activity, ok
                        ? MessengerI18n.t("✅ Đã phát hiện dịch vụ GmsCore / MicroG hoạt động!", "✅ GmsCore / MicroG push provider detected!")
                        : MessengerI18n.t("ℹ️ Đang dùng kênh đẩy FBNS nội bộ (không tìm thấy GmsCore)", "ℹ️ Using built-in FBNS push fallback (no GmsCore found)"),
                        Toast.LENGTH_SHORT).show();
            });
            ui.add(box, gmsBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_VAULT_AUTO_PRUNE_POLICY) {
            LinearLayout box = ui.column();
            Button retBtn = ui.tonalButton(MessengerI18n.t("🗂️ Chọn thời gian lưu Kho thu hồi", "🗂️ Configure Vault retention policy"));
            retBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave13Helpers.showVaultRetentionGlassSheet(activity);
            });
            ui.add(box, retBtn, 4);
            return box;
        }

        if (f == MessengerPatchFeature.X0R_SESSION_DIAGNOSTICS_DASHBOARD) {
            LinearLayout box = ui.column();
            Button diagBtn = ui.tonalButton(MessengerI18n.t("📊 Mở Bảng Chẩn Đoán Hệ Thống X0R", "📊 Open X0R Live Diagnostics Cockpit"));
            diagBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerWave13Helpers.showDiagnosticsCockpitGlassSheet(activity);
            });
            ui.add(box, diagBtn, 4);
            return box;
        }

        return null;
    }

    private static void showSmartAutoReplyConfigDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final Runnable onSaved) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            ScrollView scroll = new ScrollView(activity);
            LinearLayout body = ui.column();
            body.setPadding(ui.dp(20), ui.dp(14), ui.dp(20), ui.dp(10));

            ui.add(body, ui.text(MessengerI18n.t("Từ khóa kích hoạt (cách nhau bằng dấu phẩy, dùng * cho mọi tin):",
                    "Trigger keywords (comma-separated, use * for all incoming messages):"), 12.5f, ui.muted, true), 0);
            final EditText kwInput = new EditText(activity);
            kwInput.setText(MessengerSettings.getAutoReplyKeywordsCsv());
            kwInput.setHint(MessengerI18n.t("vd: bận, gấp, alo hoặc *", "e.g., urgent, hello, or *"));
            kwInput.setTextColor(ui.text);
            kwInput.setHintTextColor(ui.hint);
            kwInput.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
            kwInput.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            ui.add(body, kwInput, 6);

            ui.add(body, ui.text(MessengerI18n.t("Nội dung tự động trả lời:", "Auto-reply message:"), 12.5f, ui.muted, true), 10);
            final EditText replyInput = new EditText(activity);
            replyInput.setText(MessengerSettings.getAutoReplyText());
            replyInput.setHint(MessengerI18n.t("vd: Mình đang bận, lát mình nhắn lại nhé!", "e.g., Busy right now, I'll get back to you soon!"));
            replyInput.setTextColor(ui.text);
            replyInput.setHintTextColor(ui.hint);
            replyInput.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
            replyInput.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            ui.add(body, replyInput, 6);

            ui.add(body, ui.text(MessengerI18n.t("Thời gian giãn cách mỗi cuộc trò chuyện (giây, tối thiểu 5s):",
                    "Per-thread cooldown (seconds, min 5s):"), 12.5f, ui.muted, true), 10);
            final EditText coolInput = new EditText(activity);
            coolInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            coolInput.setText(String.valueOf(MessengerSettings.getAutoReplyCooldownSec()));
            coolInput.setTextColor(ui.text);
            coolInput.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
            coolInput.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            ui.add(body, coolInput, 6);

            ui.add(body, ui.text(MessengerI18n.t("Chế độ yên lặng nhanh (tự trả lời mọi tin trong thời gian bật):",
                    "Quick Quiet Mode (auto-reply to all incoming messages):"), 12.5f, ui.muted, true), 12);
            final TextView quietStatusTv = ui.text(formatQuietStatusText(), 12f, ui.accent, false);
            ui.add(body, quietStatusTv, 4);

            MessengerSettingsUi.WrapFlowLayout qFlow =
                    new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            long[][] presets = {
                    {0L, 0L},
                    {60L * 60_000L, 1L},
                    {2L * 60L * 60_000L, 2L},
                    {8L * 60L * 60_000L, 8L}
            };
            String[] pLabels = {
                    MessengerI18n.t("Tắt yên lặng", "Off"),
                    MessengerI18n.t("+1 giờ", "+1 hr"),
                    MessengerI18n.t("+2 giờ", "+2 hrs"),
                    MessengerI18n.t("+8 giờ", "+8 hrs")
            };
            for (int i = 0; i < presets.length; i++) {
                final long durMs = presets[i][0];
                Button qBtn = ui.pillChip(pLabels[i], false);
                qBtn.setOnClickListener(v -> {
                    MessengerSettings.setQuietModeUntilMs(durMs > 0L ? System.currentTimeMillis() + durMs : 0L);
                    quietStatusTv.setText(formatQuietStatusText());
                });
                qFlow.addView(qBtn);
            }
            ui.add(body, qFlow, 6);

            ui.add(body, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Lịch yên lặng hằng ngày ("
                            + MessengerAutoReplyEngine.formatMinutes(MessengerSettings.getQuietModeFromMin())
                            + " – "
                            + MessengerAutoReplyEngine.formatMinutes(MessengerSettings.getQuietModeToMin()) + ")",
                            "Daily Quiet schedule ("
                                    + MessengerAutoReplyEngine.formatMinutes(MessengerSettings.getQuietModeFromMin())
                                    + " - "
                                    + MessengerAutoReplyEngine.formatMinutes(MessengerSettings.getQuietModeToMin()) + ")"),
                    MessengerI18n.t("Tự kích hoạt Chế độ yên lặng mỗi đêm (mặc định 23:00 đến 07:00).",
                            "Automatically activates Quiet Mode every night (default 23:00 to 07:00)."),
                    MessengerSettings.isQuietModeDaily(),
                    v -> {
                        MessengerSettings.setQuietModeDaily(v);
                        quietStatusTv.setText(formatQuietStatusText());
                    }), 8);

            List<String> recent = MessengerAutoReplyEngine.getRecentLogEntries();
            if (!recent.isEmpty()) {
                ui.add(body, ui.text(MessengerI18n.t(
                        "Nhật ký tự động trả lời gần đây (" + recent.size() + "):",
                        "Recent auto-replies (" + recent.size() + "):"), 12f, ui.muted, true), 12);
                StringBuilder logSb = new StringBuilder();
                for (int i = 0; i < Math.min(5, recent.size()); i++) {
                    if (i > 0) logSb.append('\n');
                    logSb.append(recent.get(i));
                }
                ui.add(body, ui.text(logSb.toString(), 11.5f, ui.muted, false), 4);
            }

            scroll.addView(body);
            showAuroraSheetDialog(
                    activity, ui,
                    MessengerI18n.t("🤖 Tự động trả lời & Chế độ yên lặng", "🤖 Smart Auto-Reply & Quiet Mode"),
                    MessengerI18n.t("Tự phản hồi theo từ khóa và tắt làm phiền theo khung giờ",
                            "Keyword-based auto-responder and scheduled quiet hours"),
                    scroll,
                    MessengerI18n.t("Lưu cấu hình", "Save"),
                    () -> {
                        MessengerSettings.setAutoReplyKeywordsCsv(kwInput.getText().toString());
                        MessengerSettings.setAutoReplyText(replyInput.getText().toString());
                        try {
                            int sec = Integer.parseInt(coolInput.getText().toString().trim());
                            MessengerSettings.setAutoReplyCooldownSec(sec);
                        } catch (Throwable ignored) {}
                        if (onSaved != null) onSaved.run();
                        Toast.makeText(activity, MessengerI18n.t("Đã lưu cấu hình Tự động trả lời!", "Saved Auto-Reply settings!"), Toast.LENGTH_SHORT).show();
                    },
                    MessengerI18n.t("Đóng", "Close"));
        } catch (Throwable t) {
            MessengerLogger.w("showSmartAutoReplyConfigDialog failed: " + t.getMessage());
        }
    }

    private static String formatQuietStatusText() {
        long until = MessengerSettings.getQuietModeUntilMs();
        long now = System.currentTimeMillis();
        if (until > now) {
            long mins = Math.max(1L, (until - now + 59_999L) / 60_000L);
            return MessengerI18n.t("Đang bật yên lặng còn " + mins + " phút", "Quiet Mode active (" + mins + " min remaining)");
        }
        if (MessengerAutoReplyEngine.isCurrentlyInQuietMode()) {
            return MessengerI18n.t("Đang trong khung giờ yên lặng hằng ngày", "Currently inside daily Quiet schedule");
        }
        return MessengerI18n.t("Đang tắt chế độ yên lặng", "Quiet Mode is currently off");
    }

    private static void showPerThreadTimezoneDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            ScrollView scroll = new ScrollView(activity);
            LinearLayout body = ui.column();
            body.setPadding(ui.dp(20), ui.dp(14), ui.dp(20), ui.dp(12));

            ui.add(body, ui.text(MessengerI18n.t(
                    "Messenger chỉ gửi mốc thời gian UTC chuẩn nên không tự tiết lộ múi giờ riêng của đối phương. Bạn có thể gán múi giờ cố định cho từng người để hiện song song giờ máy bạn và giờ bên họ (vd: 🕒 04:05:24 · UTC+9: 06:05:24).",
                    "Messenger transmits UTC timestamps without exposing another user's private timezone. Assign a timezone per contact to view both your local time and theirs side-by-side (e.g., 🕒 04:05:24 · UTC+9: 06:05:24)."),
                    12f, ui.muted, false), 0);

            final String currentThread = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
            if (currentThread != null && !currentThread.isEmpty()) {
                String existing = MessengerTimestampHelper.getThreadTimeZoneId(currentThread);
                ui.add(body, ui.text(MessengerI18n.t(
                        "Đoạn chat mở gần nhất: " + currentThread
                                + (existing.isEmpty() ? " (theo mặc định)" : " · " + MessengerTimestampHelper.describeTimeZoneId(existing)),
                        "Last opened thread: " + currentThread
                                + (existing.isEmpty() ? " (default)" : " · " + MessengerTimestampHelper.describeTimeZoneId(existing))),
                        12.5f, ui.accent, true), 10);

                MessengerSettingsUi.WrapFlowLayout quickFlow =
                        new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
                for (final String[] preset : MessengerTimestampHelper.TIMEZONE_PRESETS) {
                    final String tzId = preset[0];
                    boolean isSel = "device".equals(tzId) ? existing.isEmpty() : tzId.equals(existing);
                    Button chip = ui.pillChip(MessengerI18n.t(preset[1], preset[2]), isSel);
                    chip.setOnClickListener(v -> {
                        hapticTick(v);
                        MessengerTimestampHelper.setThreadTimeZoneId(
                                currentThread, "device".equals(tzId) ? "" : tzId);
                        if (onChanged != null) onChanged.run();
                        Toast.makeText(activity, MessengerI18n.t(
                                "Đã cập nhật múi giờ cho đoạn chat hiện tại!",
                                "Updated timezone for current chat!"), Toast.LENGTH_SHORT).show();
                    });
                    quickFlow.addView(chip);
                }
                ui.add(body, quickFlow, 6);
            } else {
                ui.add(body, ui.text(MessengerI18n.t(
                        "Mẹo: Mở đoạn chat của người đó trước, sau đó quay lại đây để gán múi giờ chỉ với 1 chạm.",
                        "Tip: Open the contact's chat first, then return here to assign their timezone in 1 tap."),
                        12f, ui.warning, false), 10);
            }

            java.util.Map<String, String> savedMap = MessengerTimestampHelper.getAllThreadTimeZones();
            if (!savedMap.isEmpty()) {
                ui.add(body, ui.text(MessengerI18n.t(
                        "Danh sách múi giờ riêng đã lưu (" + savedMap.size() + "):",
                        "Saved per-thread timezones (" + savedMap.size() + "):"),
                        12.5f, ui.text, true), 12);
                for (final java.util.Map.Entry<String, String> e : savedMap.entrySet()) {
                    LinearLayout row = ui.row();
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(ui.dp(10), ui.dp(8), ui.dp(10), ui.dp(8));
                    row.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
                    TextView tv = ui.text(
                            e.getKey() + "\n" + MessengerTimestampHelper.describeTimeZoneId(e.getValue()),
                            12f, ui.text, false);
                    row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Button rmBtn = ui.pillChip(MessengerI18n.t("Xóa", "Clear"), false);
                    rmBtn.setOnClickListener(v -> {
                        hapticTick(v);
                        MessengerTimestampHelper.setThreadTimeZoneId(e.getKey(), "");
                        if (onChanged != null) onChanged.run();
                        Toast.makeText(activity, MessengerI18n.t("Đã xóa múi giờ riêng!", "Cleared thread timezone!"), Toast.LENGTH_SHORT).show();
                    });
                    row.addView(rmBtn);
                    ui.add(body, row, 6);
                }
            }

            scroll.addView(body);
            showAuroraSheetDialog(
                    activity, ui,
                    MessengerI18n.t("🕒 Múi giờ riêng theo từng đoạn chat", "🕒 Per-Thread Contact Timezones"),
                    MessengerI18n.t("Hiển thị song song giờ máy bạn và múi giờ của đối phương",
                            "View your local time alongside each contact's timezone"),
                    scroll,
                    null, null,
                    MessengerI18n.t("Đóng", "Close"));
        } catch (Throwable t) {
            MessengerLogger.w("showPerThreadTimezoneDialog failed: " + t.getMessage());
        }
    }

    private static void showPerChatLockManagerDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            ScrollView scroll = new ScrollView(activity);
            LinearLayout body = ui.column();
            body.setPadding(ui.dp(20), ui.dp(14), ui.dp(20), ui.dp(12));

            final String currentThread = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
            if (currentThread != null && !currentThread.isEmpty()) {
                final boolean currentlyLocked = MessengerWave7Helpers.isThreadLocked(currentThread);
                ui.add(body, ui.text(MessengerI18n.t(
                        "Đoạn chat mở gần nhất: " + currentThread,
                        "Last opened thread: " + currentThread), 12.5f, ui.accent, true), 0);
                Button toggleCur = ui.tonalButton(currentlyLocked
                        ? MessengerI18n.t("Gỡ khóa cho đoạn chat đang mở", "Unlock current chat")
                        : MessengerI18n.t("Khóa đoạn chat đang mở bằng vân tay / PIN", "Lock current chat with biometrics / PIN"));
                toggleCur.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerWave7Helpers.setThreadLocked(currentThread, !currentlyLocked);
                    if (onChanged != null) onChanged.run();
                    Toast.makeText(activity, !currentlyLocked
                            ? MessengerI18n.t("Đã khóa đoạn chat hiện tại!", "Locked current chat!")
                            : MessengerI18n.t("Đã gỡ khóa đoạn chat hiện tại!", "Unlocked current chat!"),
                            Toast.LENGTH_SHORT).show();
                });
                ui.add(body, toggleCur, 6);
            } else {
                ui.add(body, ui.text(MessengerI18n.t(
                        "Mẹo: Mở đoạn chat cần khóa trước, sau đó quay lại đây để khóa chỉ với 1 chạm.",
                        "Tip: Open the private chat first, then return here to lock it in 1 tap."),
                        12f, ui.warning, false), 0);
            }

            java.util.Set<String> locked = MessengerWave7Helpers.getLockedThreads();
            if (!locked.isEmpty()) {
                ui.add(body, ui.text(MessengerI18n.t(
                        "Danh sách đoạn chat đang khóa (" + locked.size() + "):",
                        "Currently locked chats (" + locked.size() + "):"), 12.5f, ui.text, true), 12);
                for (final String tk : locked) {
                    LinearLayout row = ui.row();
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(ui.dp(10), ui.dp(8), ui.dp(10), ui.dp(8));
                    row.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
                    TextView tv = ui.text("🔒 " + tk, 12f, ui.text, false);
                    row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Button rmBtn = ui.pillChip(MessengerI18n.t("Gỡ khóa", "Unlock"), false);
                    rmBtn.setOnClickListener(v -> {
                        hapticTick(v);
                        MessengerWave7Helpers.setThreadLocked(tk, false);
                        if (onChanged != null) onChanged.run();
                        Toast.makeText(activity, MessengerI18n.t("Đã gỡ khóa đoạn chat!", "Unlocked chat!"), Toast.LENGTH_SHORT).show();
                    });
                    row.addView(rmBtn);
                    ui.add(body, row, 6);
                }
            }

            scroll.addView(body);
            showAuroraSheetDialog(
                    activity, ui,
                    MessengerI18n.t("🔒 Khóa riêng từng đoạn chat", "🔒 Per-Chat Biometric Vault Lock"),
                    MessengerI18n.t("Bảo vệ các cuộc trò chuyện nhạy cảm bằng vân tay / PIN",
                            "Protect sensitive chats with biometric or PIN authentication"),
                    scroll,
                    null, null,
                    MessengerI18n.t("Đóng", "Close"));
        } catch (Throwable t) {
            MessengerLogger.w("showPerChatLockManagerDialog failed: " + t.getMessage());
        }
    }

    private static void showQuickScheduledDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onSaved) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            LinearLayout body = ui.column();
            body.setPadding(ui.dp(20), ui.dp(14), ui.dp(20), ui.dp(10));
            final EditText msgIn = new EditText(activity);
            msgIn.setHint(MessengerI18n.t("Nội dung tin nhắn hẹn giờ...", "Scheduled message text..."));
            msgIn.setTextColor(ui.text);
            msgIn.setHintTextColor(ui.hint);
            msgIn.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
            msgIn.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            ui.add(body, msgIn, 4);

            final EditText minIn = new EditText(activity);
            minIn.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            minIn.setHint(MessengerI18n.t("Gửi sau bao nhiêu phút? (vd: 10)", "Delay in minutes (e.g. 10)"));
            minIn.setText("10");
            minIn.setTextColor(ui.text);
            minIn.setHintTextColor(ui.hint);
            minIn.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
            minIn.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            ui.add(body, minIn, 8);

            showAuroraSheetDialog(
                    activity, ui,
                    MessengerI18n.t("⏰ Hẹn giờ gửi tin nhắn", "⏰ Schedule Message Dispatch"),
                    MessengerI18n.t("Đặt lịch nhắc gửi tự động cho đoạn chat vừa mở",
                            "Queue a timed reminder for your most recent chat"),
                    body,
                    MessengerI18n.t("Đặt lịch", "Schedule"),
                    () -> {
                        String text = msgIn.getText().toString().trim();
                        int mins = 10;
                        try { mins = Math.max(1, Integer.parseInt(minIn.getText().toString().trim())); } catch (Throwable ignored) {}
                        if (!text.isEmpty()) {
                            MessengerWave8Helpers.enqueueScheduledMessage(
                                    MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey(),
                                    "", text, System.currentTimeMillis() + mins * 60_000L);
                            if (onSaved != null) onSaved.run();
                            Toast.makeText(activity, MessengerI18n.t(
                                    "Đã đặt lịch nhắc gửi sau " + mins + " phút!",
                                    "Scheduled reminder in " + mins + " min!"), Toast.LENGTH_SHORT).show();
                        }
                    },
                    MessengerI18n.t("Đóng", "Close"));
        } catch (Throwable ignored) {}
    }

    private static void showQuickPinBannerDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onSaved) {
        final String tk = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
        if (tk == null || tk.isEmpty()) {
            Toast.makeText(activity, MessengerI18n.t(
                    "Hãy mở một đoạn chat trước rồi quay lại ghim tin nhé!",
                    "Open a chat first, then return here to pin a message!"), Toast.LENGTH_SHORT).show();
            return;
        }
        showSimpleTextPrefDialog(activity, ui,
                MessengerI18n.t("Ghim tin nhắn cho đoạn chat hiện tại", "Pin message for current chat"),
                MessengerI18n.t("Để trống rồi bấm Lưu để bỏ ghim:", "Leave blank and Save to unpin:"),
                MessengerWave8Helpers.getPinnedMessageForThread(tk),
                val -> { MessengerWave8Helpers.setPinnedMessageForThread(tk, val); if (onSaved != null) onSaved.run(); });
    }

    private interface StringConsumer {
        void accept(String value);
    }

    private static void showSimpleTextPrefDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final String title,
            final String hint,
            final String initialValue,
            final StringConsumer onSave) {
        showSimpleTextPrefDialog(activity, ui, title, hint, initialValue, onSave, false);
    }

    private static void showSimpleTextPrefDialog(Activity activity, MessengerSettingsUi ui,
            String title, String hint, String initialValue, StringConsumer onSave, boolean pin) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            LinearLayout body = ui.column();
            body.setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(8));
            ui.add(body, ui.text(hint, 12.5f, ui.muted, false), 0);
            final EditText input = new EditText(activity);
            if (pin) {
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                input.setSaveEnabled(false);
                input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            } else input.setText(initialValue != null ? initialValue : "");
            input.setTextColor(ui.text);
            input.setHintTextColor(ui.hint);
            input.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 10));
            input.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            ui.add(body, input, 8);
            showAuroraSheetDialog(
                    activity, ui,
                    title,
                    null,
                    body,
                    MessengerI18n.t("Lưu", "Save"),
                    () -> {
                        if (onSave != null) onSave.accept(input.getText().toString().trim());
                    },
                    MessengerI18n.t("Hủy", "Cancel"));
        } catch (Throwable ignored) {}
    }

    /**
     * Sculpted Aurora Liquid Glass bottom-sheet / modal dialog shared across Messenger Settings
     * and Wave helper studios (zero raw Android 5 AlertDialog.Builder, full Dark/Light/AMOLED parity).
     */
    static Dialog showAuroraSheetDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final String title,
            final String subtitle,
            final View bodyView,
            final String primaryLabel,
            final Runnable onPrimary,
            final String secondaryLabel
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        final Dialog dlg = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dlg.getWindow() != null) dlg.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);

        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setBackgroundColor(ui.light ? 0x660F172A : 0x99020617);
        backdrop.setOnClickListener(v -> {
            try { if (dlg.isShowing()) dlg.dismiss(); } catch (Throwable ignored) {}
        });

        LinearLayout sheet = ui.column();
        sheet.setClickable(true);
        sheet.setBackground(ui.sculptedCardBg(26));
        sheet.setPadding(ui.dp(18), ui.dp(10), ui.dp(18), ui.dp(18));

        // Top drag handle pill
        View handle = new View(activity);
        handle.setBackground(ui.shape(ui.light ? 0x330F172A : 0x44FFFFFF, 0, 3));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(ui.dp(40), ui.dp(4));
        hLp.gravity = Gravity.CENTER_HORIZONTAL;
        hLp.bottomMargin = ui.dp(12);
        sheet.addView(handle, hLp);

        // Header row
        LinearLayout headerRow = ui.row();
        LinearLayout titleCol = ui.column();
        ui.add(titleCol, ui.text(title != null ? title : "", 18f, ui.text, true), 0);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            ui.add(titleCol, ui.text(subtitle, 12.5f, ui.muted, false), 3);
        }
        headerRow.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"),
                v -> {
                    try { if (dlg.isShowing()) dlg.dismiss(); } catch (Throwable ignored) {}
                });
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34));
        cbLp.setMarginStart(ui.dp(8));
        headerRow.addView(closeBtn, cbLp);
        ui.add(sheet, headerRow, 0);

        ui.fullRule(sheet, 12);

        if (bodyView != null) {
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            bLp.topMargin = ui.dp(12);
            sheet.addView(bodyView, bLp);
        }

        // Action footer
        if ((primaryLabel != null && !primaryLabel.isEmpty()) || (secondaryLabel != null && !secondaryLabel.isEmpty())) {
            LinearLayout actions = ui.row();
            actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            aLp.topMargin = ui.dp(14);
            if (secondaryLabel != null && !secondaryLabel.isEmpty()) {
                Button secBtn = ui.tonalButton(secondaryLabel);
                secBtn.setOnClickListener(v -> {
                    hapticTick(v);
                    try { if (dlg.isShowing()) dlg.dismiss(); } catch (Throwable ignored) {}
                });
                actions.addView(secBtn, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            if (primaryLabel != null && !primaryLabel.isEmpty()) {
                Button priBtn = ui.primaryButton(primaryLabel);
                priBtn.setOnClickListener(v -> {
                    hapticTick(v);
                    try { if (dlg.isShowing()) dlg.dismiss(); } catch (Throwable ignored) {}
                    if (onPrimary != null) onPrimary.run();
                });
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (secondaryLabel != null && !secondaryLabel.isEmpty()) {
                    pLp.setMarginStart(ui.dp(10));
                }
                actions.addView(priBtn, pLp);
            }
            sheet.addView(actions, aLp);
        }

        int maxH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.84f);
        FrameLayout.LayoutParams sLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sLp.leftMargin = ui.dp(10);
        sLp.rightMargin = ui.dp(10);
        sLp.bottomMargin = ui.dp(14);
        sheet.setMinimumHeight(ui.dp(140));
        backdrop.addView(sheet, sLp);

        dlg.setContentView(backdrop);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        sheet.post(() -> {
            if (sheet.getHeight() > maxH) {
                ViewGroup.LayoutParams lp = sheet.getLayoutParams();
                lp.height = maxH;
                sheet.setLayoutParams(lp);
            }
        });
        showTrackedChildDialog(dlg);
        return dlg;
    }

    /**
     * Convenience Aurora Liquid Glass confirm/warning/info sheet replacing legacy stock AlertDialogs
     * across all Messenger runtime helpers (100% Dark/Light/AMOLED + Aurora Theme parity).
     */
    static Dialog showAuroraConfirmSheet(
            final Activity activity,
            final String title,
            final String message,
            final boolean caution,
            final boolean cancelable,
            final String primaryLabel,
            final Runnable onPrimary,
            final String secondaryLabel,
            final Runnable onSecondary
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        final MessengerSettingsUi ui = new MessengerSettingsUi(activity, MessengerSettings.resolveUiLight(activity));
        ScrollView scroller = new ScrollView(activity);
        scroller.setVerticalScrollBarEnabled(false);
        LinearLayout body = ui.column();
        ui.add(body, ui.notice(message != null ? message : "", caution), 0);
        scroller.addView(body, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final boolean[] acted = {false};
        final Dialog dlg = showAuroraSheetDialog(
                activity, ui, title, null, scroller,
                primaryLabel,
                () -> {
                    acted[0] = true;
                    if (onPrimary != null) onPrimary.run();
                },
                secondaryLabel);
        if (dlg != null) {
            dlg.setCancelable(cancelable);
            dlg.setCanceledOnTouchOutside(cancelable);
            if (onSecondary != null) {
                dlg.setOnDismissListener(d -> {
                    if (!acted[0]) {
                        acted[0] = true;
                        onSecondary.run();
                    }
                });
            }
        }
        return dlg;
    }

    // ── TAB 3: SYSTEM (Theme, Language, Vault, Backup, About) ───────────────

    private static void populateSystemPage(
            final Activity activity,
            final MessengerSettingsUi ui,
            final HubState state,
            final LinearLayout parent,
            final Runnable onClose,
            final Runnable onFullRebuild
    ) {
        parent.removeAllViews();

        // Editorial Header
        LinearLayout hdr = ui.row();
        hdr.setPadding(ui.dp(4), ui.dp(4), ui.dp(2), ui.dp(8));
        LinearLayout titleCol = ui.column();
        ui.add(titleCol, ui.text(MessengerI18n.t("Cài đặt hệ thống", "System settings"), 22f, ui.text, true), 0);
        ui.add(titleCol, ui.text(MessengerI18n.t("Giao diện, ngôn ngữ, sao lưu và chẩn đoán", "Appearance, language, backup & diagnostics"), 12.5f, ui.muted, false), 2);
        hdr.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeCircle = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"),
                v -> { hapticTick(v); onClose.run(); });
        hdr.addView(closeCircle, new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)));
        ui.add(parent, hdr, 0);

        // 1. Appearance & Language Card
        ui.add(parent, ui.sectionLabel(MessengerI18n.t("Giao diện & Ngôn ngữ", "Appearance & Language")), 0);
        LinearLayout appearCard = ui.card();
        appearCard.setPadding(0, ui.dp(6), 0, ui.dp(6));

        final boolean isViSys = !"en".equals(MessengerSettings.getLanguage())
                && ("vi".equals(MessengerSettings.getLanguage())
                || Locale.getDefault().getLanguage().startsWith("vi"));
        ui.add(appearCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.SPARKLES, ui.accent,
                MessengerI18n.t("Aurora Theme & Performance Studio", "Aurora Theme & Performance Studio"),
                AuroraConfig.themePresetName(ui.auroraConfig.themePreset, isViSys) + " • "
                        + AuroraConfig.perfModeLabel(ui.auroraConfig.perfMode, isViSys),
                false, () -> AuroraThemeStudioDialog.show(
                        activity, MessengerSettingsUi.brandSpec(activity), isViSys, onFullRebuild)), 0);
        if (MessengerSettings.isApplied(MessengerPatchFeature.MOBILECONFIG_DEV_LAB)) {
            ui.insetRule(appearCard, 66);
            ui.add(appearCard, buildSystemActionRow(
                    activity, ui, MessengerVectorIcons.DEVICE, 0xFF0084FF,
                    MessengerI18n.t("MobileConfig & Dev Lab (Cờ ẩn)", "MobileConfig & Internal Dev Lab"),
                    MessengerI18n.t("Quét & ghi đè cờ thí nghiệm QE / MobileConfig trực tiếp",
                            "Scan & live-override Quick Experiments / MobileConfig flags"),
                    false, () -> MessengerMobileConfigLab.open(activity)), 0);
        }
        ui.insetRule(appearCard, 66);

        boolean followPhone = MessengerSettings.isUiFollowPhoneTheme();
        ui.add(appearCard, buildSystemSwitchRow(
                ui, MessengerVectorIcons.SUN, ui.light ? 0xFFD97706 : 0xFFFBBF24,
                MessengerI18n.t("Giao diện sáng", "Light theme"),
                followPhone
                        ? MessengerI18n.t("Đang tự động theo chế độ tối của điện thoại.", "Following your phone's dark mode.")
                        : MessengerI18n.t("Chuyển bảng điều khiển sang nền sáng.", "Switches settings to light surface mode."),
                !ui.aurora.dark, !followPhone,
                checked -> {
                    MessengerSettings.setUiLightTheme(checked);
                    AuroraConfig ac = AuroraConfig.load(activity);
                    ac.surfaceMode = checked ? AuroraConfig.SURFACE_LIGHT : AuroraConfig.SURFACE_DARK;
                    ac.save(activity);
                    onFullRebuild.run();
                }), 0);

        ui.insetRule(appearCard, 66);
        ui.add(appearCard, buildSystemSwitchRow(
                ui, MessengerVectorIcons.DEVICE, ui.light ? 0xFF4F46E5 : 0xFF818CF8,
                MessengerI18n.t("Theo chế độ tối của điện thoại", "Follow phone dark mode"),
                MessengerI18n.t("Tự động đồng bộ Sáng / Tối theo hệ thống Android.", "Automatically matches Android system dark mode."),
                followPhone, true,
                checked -> {
                    MessengerSettings.setUiFollowPhoneTheme(checked);
                    AuroraConfig ac = AuroraConfig.load(activity);
                    ac.surfaceMode = checked ? AuroraConfig.SURFACE_AUTO
                            : (MessengerSettings.isUiLightTheme() ? AuroraConfig.SURFACE_LIGHT : AuroraConfig.SURFACE_DARK);
                    ac.save(activity);
                    onFullRebuild.run();
                }), 0);

        ui.insetRule(appearCard, 66);
        ui.add(appearCard, buildSystemSwitchRow(
                ui, MessengerVectorIcons.SLIDERS, ui.light ? 0xFF059669 : 0xFF34D399,
                MessengerI18n.t("Hiện nút nổi Aurora trên màn hình chính", "Show floating Aurora quick pill"),
                MessengerI18n.t("Nút mở nhanh ở góc trên phải màn hình Đoạn chat.", "Compact shortcut pill on the top-right of Chats."),
                MessengerSettings.isQuickPillEnabled(), true,
                MessengerSettings::setQuickPillEnabled), 0);

        ui.insetRule(appearCard, 66);
        ui.add(appearCard, buildSystemSwitchRow(
                ui, MessengerVectorIcons.EYE_OFF, ui.light ? 0xFF6366F1 : 0xFF818CF8,
                MessengerI18n.t("Ẩn mục Messenger X0R trong Cài đặt", "Hide in-app Aurora Settings entry"),
                MessengerI18n.t("Giữ trang Cài đặt hoàn toàn nguyên bản; mở lại bằng cách nhấn giữ biểu tượng ứng dụng (Launcher Shortcut).",
                        "Keeps Messenger Settings 100% stock; reopen anytime via app-icon long-press shortcut."),
                MessengerSettings.isHideInAppSettingsEntry(), true,
                hidden -> {
                    MessengerSettings.setHideInAppSettingsEntry(hidden);
                    if (hidden) {
                        app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
                    } else {
                        MessengerRuntime.attachSettingsBanner(activity);
                    }
                }), 0);

        ui.insetRule(appearCard, 66);
        // Inline Language Selector Row
        LinearLayout langRow = ui.column();
        langRow.setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(14));
        LinearLayout langTop = ui.row();
        FrameLayout globeMed = ui.iconMedallion(MessengerVectorIcons.GLOBE, ui.light ? 0xFF0891B2 : 0xFF22D3EE, 36, 18);
        LinearLayout.LayoutParams gmLp = (LinearLayout.LayoutParams) globeMed.getLayoutParams();
        gmLp.setMarginEnd(ui.dp(14));
        langTop.addView(globeMed, gmLp);
        langTop.addView(ui.text(MessengerI18n.t("Ngôn ngữ hiển thị", "Display language"), 15f, ui.text, true));
        ui.add(langRow, langTop, 0);

        MessengerSettingsUi.WrapFlowLayout langFlow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8));
        String curLang = MessengerSettings.getLanguage();
        String[][] langs = {
                {"auto", MessengerI18n.t("Tự động", "Auto")},
                {"vi", "Tiếng Việt"},
                {"tr", "Türkçe"},
                {"en", "English"}
        };
        for (final String[] l : langs) {
            Button b = ui.pillChip(l[1], l[0].equals(curLang));
            b.setOnClickListener(v -> {
                hapticTick(v);
                if (!l[0].equals(MessengerSettings.getLanguage())) {
                    MessengerSettings.setLanguage(l[0]);
                    AuroraConfig.setLanguageMode(activity, l[0]);
                    MessengerRuntime.refreshLocalizedUi(activity);
                    onFullRebuild.run();
                }
            });
            langFlow.addView(b);
        }
        LinearLayout.LayoutParams lfLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lfLp.topMargin = ui.dp(10);
        lfLp.setMarginStart(ui.dp(50));
        langRow.addView(langFlow, lfLp);
        ui.add(appearCard, langRow, 0);
        ui.add(parent, appearCard, 0);

        // 2. Vault & Offline Tools Card (only rendered when at least one vault patch is applied)
        LinearLayout vaultCard = ui.card();
        vaultCard.setPadding(0, ui.dp(6), 0, ui.dp(6));
        boolean firstV = true;

        if (MessengerSettings.isApplied(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)) {
            if (!firstV) ui.insetRule(vaultCard, 66);
            firstV = false;
            int cnt = MessengerRecalledVaultStore.getCount();
            ui.add(vaultCard, buildSystemActionRow(
                    activity, ui, MessengerVectorIcons.HISTORY, 0xFFE11D48,
                    MessengerI18n.t("Kho tin nhắn thu hồi (" + cnt + ")", "Recalled Message Vault (" + cnt + ")"),
                    MessengerI18n.t("Xem lại tin nhắn, ảnh, ghi âm & nhãn dán đã bị thu hồi trên máy.",
                            "Browse, search, play, and export recalled messages and media saved locally."),
                    false, () -> MessengerRecalledVaultStudio.show(activity, ui, onFullRebuild)), 0);
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.HIDE_CHOSEN_CHATS)
                || MessengerSettings.isApplied(MessengerPatchFeature.PIN_MORE_CHATS)) {
            if (!firstV) ui.insetRule(vaultCard, 66);
            firstV = false;
            ui.add(vaultCard, buildSystemActionRow(
                    activity, ui, MessengerVectorIcons.VAULT, ui.light ? 0xFF7C3AED : 0xFFA78BFA,
                    MessengerI18n.t("Đoạn chat ẩn & Ghim cục bộ", "Hidden Chats & Local Pins"),
                    MessengerI18n.t("Quản lý danh sách ẩn và tối đa 20 đoạn chat ghim cục bộ.", "Manage hidden chats and up to 20 local pins."),
                    false, () -> showWave3VaultDialog(activity, ui)), 0);
        }
        if (!firstV) {
            ui.add(parent, ui.sectionLabel(MessengerI18n.t("Kho quản lý & Tìm kiếm", "Vault & Local Tools")), 0);
            ui.add(parent, vaultCard, 0);
        }

        // 3. Backup, Diagnostics & Reset Card
        ui.add(parent, ui.sectionLabel(MessengerI18n.t("Sao lưu & Chẩn đoán", "Backup & Diagnostics")), 0);
        LinearLayout backupCard = ui.card();
        backupCard.setPadding(0, ui.dp(6), 0, ui.dp(6));

        ui.add(backupCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.DOWNLOAD, ui.accent,
                MessengerI18n.t("Sao chép bản sao lưu JSON", "Copy settings JSON"),
                MessengerI18n.t("Lưu toàn bộ công tắc và tùy chỉnh vào khay nhớ tạm.", "Copies all allowlisted settings to clipboard."),
                false, () -> {
                    if (copyText(activity, MessengerI18n.t("Sao lưu Messenger Aurora", "Messenger Aurora Backup"), MessengerSettings.exportJson(), true)) {
                        Toast.makeText(activity, MessengerI18n.t("Đã sao chép bản sao lưu JSON!", "Copied settings JSON!"), Toast.LENGTH_SHORT).show();
                    }
                }), 0);

        ui.insetRule(backupCard, 66);
        ui.add(backupCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.UPLOAD, ui.light ? 0xFF059669 : 0xFF34D399,
                MessengerI18n.t("Khôi phục cấu hình từ JSON", "Import settings JSON"),
                MessengerI18n.t("Dán mã sao lưu để áp dụng lại trên máy này.", "Paste a JSON backup to restore your setup."),
                false, () -> showImportDialog(activity, ui, onFullRebuild)), 0);

        ui.insetRule(backupCard, 66);
        ui.add(backupCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.INFO, ui.light ? 0xFF0284C7 : 0xFF38BDF8,
                AuroraI18n.s(AuroraI18n.resolveForAurora(activity, isViSys), AuroraGlobalStrings.K_SUPPORT_TITLE),
                AuroraI18n.s(AuroraI18n.resolveForAurora(activity, isViSys), AuroraGlobalStrings.K_SUPPORT_SUBTITLE),
                false, () -> AuroraSupportCenterDialog.show(activity, MessengerSettingsUi.brandSpec(activity),
                        MessengerSettings.getActiveFeatureCount(), MessengerSettings.getAppliedCount(),
                        AuroraI18n.resolveForAurora(activity, isViSys))), 0);

        ui.insetRule(backupCard, 66);
        ui.add(backupCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.INFO, ui.light ? 0xFF7C3AED : 0xFFA78BFA,
                MessengerI18n.t("🧪 Mở Menu Ẩn Gatekeeper & MobileConfig", "🧪 Open Hidden Gatekeeper & MobileConfig"),
                MessengerI18n.t("Truy cập trực tiếp công tắc tính năng nội bộ Meta.", "Launch Meta's hidden internal feature flags & experiments."),
                false, () -> {
                    try {
                        android.content.Intent i = new android.content.Intent();
                        i.setClassName(activity.getPackageName(), "com.facebook.abtest.gkprefs.GkSettingsListActivity");
                        activity.startActivity(i);
                    } catch (Throwable t) {
                        try {
                            android.content.Intent i2 = new android.content.Intent();
                            i2.setClassName(activity.getPackageName(), "com.facebook.debug.mce2edebug.MobileConfigE2EDebugActivity");
                            activity.startActivity(i2);
                        } catch (Throwable ignored) {
                            android.widget.Toast.makeText(activity,
                                    MessengerI18n.t("Menu ẩn bị hạn chế trên bản build này", "Hidden internal lab restricted on this build"),
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                }), 0);

        ui.insetRule(backupCard, 66);
        ui.add(backupCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.INFO, ui.light ? 0xFF475569 : 0xFF94A3B8,
                MessengerI18n.t("Xem nhật ký chẩn đoán", "View diagnostic logs"),
                MessengerI18n.t("Kiểm tra nhật ký hoạt động của các bản vá.", "Inspect runtime patch status and hook logs."),
                false, () -> showDiagnosticLogsDialog(activity, ui)), 0);

        ui.insetRule(backupCard, 66);
        ui.add(backupCard, buildSystemActionRow(
                activity, ui, MessengerVectorIcons.TRASH, ui.error,
                MessengerI18n.t("Đặt lại toàn bộ mặc định", "Reset all to defaults"),
                MessengerI18n.t("Xóa tùy chỉnh hiện tại và khôi phục cấu hình gốc.", "Clears all tweaks and restores initial defaults."),
                true, () -> showResetConfirmDialog(activity, ui, onFullRebuild)), 0);
        ui.add(parent, backupCard, 0);

        // 4. About Info Card
        ui.add(parent, ui.sectionLabel(MessengerI18n.t("Thông tin ứng dụng", "About")), 0);
        LinearLayout aboutCard = ui.card();
        aboutCard.setPadding(ui.dp(16), ui.dp(10), ui.dp(16), ui.dp(10));
        addInfoRow(ui, aboutCard, MessengerI18n.t("Phiên bản Messenger Aurora", "Messenger Aurora version"), BuildConfig.BUNDLE_VERSION);
        String hostVer = getHostVersionName(activity);
        if (hostVer != null && !hostVer.isEmpty()) {
            ui.fullRule(aboutCard, 8);
            addInfoRow(ui, aboutCard, MessengerI18n.t("Phiên bản Messenger", "Messenger version"), hostVer);
        }
        ui.fullRule(aboutCard, 8);
        int applied = MessengerSettings.getAppliedCount();
        int active = MessengerSettings.getActiveFeatureCount();
        addInfoRow(ui, aboutCard, MessengerI18n.t("Bản vá đang bật", "Active patches"), active + " / " + applied);
        ui.fullRule(aboutCard, 8);
        addInfoRow(ui, aboutCard, MessengerI18n.t("Tương thích", "Compatibility"), MessengerI18n.t("100% không cần root", "100% Non-Root"));
        Button changelogBtn = ui.tonalButton(MessengerI18n.t("Thông tin, Nhật ký & Mã nguồn mở", "About, Changelog & Open-Source"));
        changelogBtn.setOnClickListener(v -> {
            hapticTick(v);
            AuroraAboutDialog.show(activity, MessengerSettingsUi.brandSpec(activity), active, applied, isViSys);
        });
        ui.add(aboutCard, changelogBtn, 12);
        ui.add(parent, aboutCard, 0);
    }

    private static LinearLayout buildSystemSwitchRow(
            MessengerSettingsUi ui,
            int iconKind,
            int jewelColor,
            String title,
            String subtitle,
            boolean checked,
            boolean enabled,
            final OnToggle onToggle
    ) {
        LinearLayout row = ui.row();
        row.setMinimumHeight(ui.dp(62));
        row.setEnabled(enabled);
        row.setBackground(ui.interactive(0, 0, 14, ui.accent, 0));
        row.setPadding(ui.dp(16), ui.dp(10), ui.dp(14), ui.dp(10));

        FrameLayout med = ui.iconMedallion(iconKind, jewelColor, 36, 18);
        if (!enabled) med.setAlpha(0.45f);
        LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) med.getLayoutParams();
        mLp.setMarginEnd(ui.dp(14));
        row.addView(med, mLp);

        LinearLayout col = ui.column();
        TextView tTv = ui.text(title, 15f, ui.text, true);
        if (!enabled) tTv.setAlpha(0.45f);
        ui.add(col, tTv, 0);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sTv = ui.text(subtitle, 12.5f, ui.muted, false);
            if (!enabled) sTv.setAlpha(0.75f);
            ui.add(col, sTv, 2);
        }
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cLp.setMarginEnd(ui.dp(10));
        row.addView(col, cLp);

        final Switch sw = ui.stadiumToggle(title, subtitle, checked);
        sw.setEnabled(enabled);
        sw.setOnCheckedChangeListener((b, isChecked) -> {
            hapticTick(b);
            onToggle.onToggle(isChecked);
        });
        row.addView(sw);
        row.setOnClickListener(v -> { if (sw.isEnabled()) sw.toggle(); });
        return row;
    }

    private static LinearLayout buildSystemActionRow(
            Context ctx,
            MessengerSettingsUi ui,
            int iconKind,
            int jewelColor,
            String title,
            String subtitle,
            boolean destructive,
            final Runnable onClick
    ) {
        LinearLayout row = ui.row();
        row.setMinimumHeight(ui.dp(62));
        row.setBackground(ui.interactive(0, 0, 14, destructive ? ui.error : ui.accent, 0));
        row.setPadding(ui.dp(16), ui.dp(12), ui.dp(14), ui.dp(12));
        row.setClickable(true);
        row.setFocusable(true);

        FrameLayout med = ui.iconMedallion(iconKind, jewelColor, 36, 18);
        LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) med.getLayoutParams();
        mLp.setMarginEnd(ui.dp(14));
        row.addView(med, mLp);

        LinearLayout col = ui.column();
        ui.add(col, ui.text(title, 15f, destructive ? ui.error : ui.text, true), 0);
        if (subtitle != null && !subtitle.isEmpty()) {
            ui.add(col, ui.text(subtitle, 12.5f, ui.muted, false), 2);
        }
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chev = new ImageView(ctx);
        chev.setImageDrawable(MessengerVectorIcons.chevron(destructive ? ui.error : ui.subtle, ui.dp(2), 0));
        chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(chev, new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18)));

        row.setOnClickListener(v -> {
            hapticTick(v);
            onClick.run();
        });
        return row;
    }

    private static LinearLayout buildNestedSubSwitch(
            MessengerSettingsUi ui,
            String title,
            String desc,
            boolean checked,
            final OnToggle onToggle
    ) {
        LinearLayout row = ui.row();
        row.setPadding(ui.dp(12), ui.dp(8), ui.dp(8), ui.dp(8));
        row.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 14, 1, true));

        LinearLayout labels = ui.column();
        ui.add(labels, ui.text(title, 13.5f, ui.text, true), 0);
        if (desc != null && !desc.isEmpty()) {
            ui.add(labels, ui.text(desc, 12f, ui.muted, false), 2);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd(ui.dp(8));
        row.addView(labels, lp);

        final Switch sw = ui.stadiumToggle(title, desc, checked);
        sw.setOnCheckedChangeListener((b, isChecked) -> {
            hapticTick(b);
            onToggle.onToggle(isChecked);
        });
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        return row;
    }

    private static void addInfoRow(MessengerSettingsUi ui, LinearLayout parent, String label, String value) {
        LinearLayout row = ui.row();
        row.setPadding(0, ui.dp(8), 0, ui.dp(4));
        row.addView(ui.text(label, 14f, ui.muted, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valTv = ui.text(value, 14f, ui.text, true);
        valTv.setGravity(Gravity.END);
        row.addView(valTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ui.add(parent, row, 0);
    }

    // ── Studio Sculpted Child Modals (100% Pure VI & EN, Adaptive Dark/Light) ─

    private static void showResetConfirmDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onReload) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        TextView msg = ui.text(MessengerI18n.t(
                "Toàn bộ tùy chỉnh Messenger Aurora sẽ trở về mặc định ban đầu. Bạn có chắc muốn tiếp tục?",
                "All Messenger Aurora preferences will be restored to defaults. Continue?"), 14f, ui.muted, false);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button reset = ui.destructiveButton(MessengerI18n.t("Đặt lại", "Reset"));
        reset.setOnClickListener(v -> {
            hapticTick(v);
            MessengerAppLock.confirmSensitiveChange(activity, () -> {
                MessengerSettings.resetAllToDefaults();
                MessengerRuntime.refreshLocalizedUi(activity);
                Toast.makeText(activity, MessengerI18n.t("Đã đặt lại toàn bộ mặc định!", "Reset to defaults!"), Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                onReload.run();
            }, () -> Toast.makeText(activity, MessengerI18n.t(
                    "Đã hủy đặt lại — cần xác thực khóa ứng dụng.",
                    "Reset cancelled — App Lock verification required."), Toast.LENGTH_SHORT).show());
        });
        actions.addView(cancel);
        actions.addView(reset);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Xác nhận đặt lại mặc định", "Confirm Reset"), msg, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showImportDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onReload) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();
        final EditText input = ui.pillField(
                MessengerI18n.t("Dán chuỗi JSON sao lưu vào đây...", "{\"schema\":\"zaxor-messenger-settings\",...}"),
                65_536, false);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        input.setMinLines(4);
        input.setMaxLines(10);
        input.setVerticalScrollBarEnabled(true);
        ui.add(body, input, 0);

        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData primary = (cm != null && cm.hasPrimaryClip()) ? cm.getPrimaryClip() : null;
            if (primary != null && primary.getItemCount() > 0) {
                CharSequence clip = primary.getItemAt(0).coerceToText(activity);
                if (clip != null && clip.toString().contains("zaxor-messenger-settings")) {
                    input.setText(clip.toString());
                }
            }
        } catch (Throwable ignored) {}

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button apply = ui.primaryButton(MessengerI18n.t("Áp dụng", "Apply"));
        apply.setOnClickListener(v -> {
            hapticTick(v);
            int n = MessengerSettings.importJson(input.getText().toString());
            if (n >= 0) {
                MessengerRuntime.refreshLocalizedUi(activity);
                Toast.makeText(activity, MessengerI18n.t(
                        "Đã khôi phục " + n + " mục cấu hình!", "Imported " + n + " settings!"), Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                onReload.run();
            } else {
                Toast.makeText(activity, MessengerI18n.t(
                        "Dữ liệu JSON không hợp lệ hoặc sai định dạng!", "Invalid JSON schema!"), Toast.LENGTH_SHORT).show();
            }
        });
        actions.addView(cancel);
        actions.addView(apply);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Khôi phục cấu hình JSON", "Import Settings JSON"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showDiagnosticLogsDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String logs = MessengerLogger.dump();
        if (logs.isEmpty()) {
            logs = MessengerI18n.t("(Trống — chưa có nhật ký chẩn đoán)", "(Empty — no diagnostic logs yet)");
        }
        final String finalLogs = logs;

        ScrollView sv = new ScrollView(activity);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.modalScrollMaxHeight(activity)));
        sv.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 16, 1, true));
        sv.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        TextView tv = ui.text(finalLogs, 11.5f, ui.text, false);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);
        tv.setTextIsSelectable(true);
        sv.addView(tv);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button clearBtn = ui.destructiveButton(MessengerI18n.t("Xóa sạch", "Clear"));
        clearBtn.setOnClickListener(v -> {
            hapticTick(v);
            MessengerLogger.clear();
            tv.setText(MessengerI18n.t("(Trống — chưa có nhật ký chẩn đoán)", "(Empty — no diagnostic logs yet)"));
            Toast.makeText(activity, MessengerI18n.t("Đã xóa nhật ký chẩn đoán!", "Diagnostic logs cleared!"), Toast.LENGTH_SHORT).show();
        });
        Button copyBtn = ui.tonalButton(MessengerI18n.t("Sao chép", "Copy"));
        copyBtn.setOnClickListener(v -> {
            hapticTick(v);
            copyText(activity, MessengerI18n.t("Nhật ký chẩn đoán Messenger Aurora", "Messenger Aurora Diagnostics"), finalLogs);
            Toast.makeText(activity, MessengerI18n.t("Đã sao chép nhật ký chẩn đoán!", "Copied diagnostic logs!"), Toast.LENGTH_SHORT).show();
        });
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });

        actions.addView(clearBtn);
        actions.addView(copyBtn);
        actions.addView(closeBtn);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Nhật ký chẩn đoán Messenger Aurora", "Messenger Aurora Diagnostics"), sv, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showHomeHeaderDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập chữ hiển thị thay cho biểu trưng Messenger (để trống = giữ nguyên gốc):",
                "Enter custom header text replacing the Messenger wordmark (blank = keep stock):"), 13f, ui.muted, false), 0);

        final EditText txtInput = ui.pillField(MessengerI18n.t("Ví dụ: Messenger Aurora", "e.g., Messenger Aurora"), 64, true);
        txtInput.setText(MessengerSettings.getHomeHeaderText());
        ui.add(body, txtInput, 8);

        final boolean[] centered = new boolean[]{MessengerSettings.isHomeHeaderCentered()};
        ui.add(body, buildNestedSubSwitch(ui,
                MessengerI18n.t("Căn giữa tiêu đề", "Center header text"),
                MessengerI18n.t("Đưa dòng tiêu đề ra chính giữa thanh trên cùng.", "Centers the title horizontally."),
                centered[0],
                v -> centered[0] = v), 10);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Lưu lại", "Save"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            MessengerSettings.setHomeHeaderText(txtInput.getText().toString());
            MessengerSettings.setHomeHeaderCentered(centered[0]);
            Toast.makeText(activity, MessengerI18n.t("Đã lưu tiêu đề Trang chủ!", "Saved custom home header!"), Toast.LENGTH_SHORT).show();
            if (dlgRef[0] != null) dlgRef[0].dismiss();
        });
        actions.addView(cancel);
        actions.addView(save);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Tiêu đề Trang chủ tùy chỉnh", "Custom Home Header"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showAddHiddenChatDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onAdded) {
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập mã đoạn chat (ThreadKey) cần ẩn cục bộ:",
                "Enter a ThreadKey to hide locally:"), 12.5f, ui.muted, false), 0);
        final EditText keyInput = ui.pillField("ONE_TO_ONE:123456:789012", 128, true);
        final EditText titleInput = ui.pillField(MessengerI18n.t("Tên hiển thị (tùy chọn)", "Display label (optional)"), 64, true);
        ui.add(body, keyInput, 8);
        ui.add(body, titleInput, 6);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Ẩn đoạn chat", "Hide Chat"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            String k = keyInput.getText().toString().trim();
            String t = titleInput.getText().toString().trim();
            if (k.isEmpty()) return;
            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_CHOSEN_CHATS, true);
            MessengerInboxAndChatHelpers.hideChat(k, t.isEmpty() ? k : t);
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            if (onAdded != null) onAdded.run();
        });
        actions.addView(cancel);
        actions.addView(save);
        dlgRef[0] = ui.createStyledDialog(activity, MessengerI18n.t("Thêm đoạn chat cần ẩn", "Add Hidden Chat"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showAddLocalPinDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onAdded) {
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập ThreadKey đoạn chat muốn ghim cục bộ lên đầu danh sách (tối đa 20):",
                "Enter ThreadKey to locally pin at top of Inbox (up to 20):"), 12.5f, ui.muted, false), 0);
        final EditText keyInput = ui.pillField("ONE_TO_ONE:123456:789012", 128, true);
        ui.add(body, keyInput, 8);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Ghim lên đầu", "Pin Chat"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            String k = keyInput.getText().toString().trim();
            if (k.isEmpty()) return;
            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.PIN_MORE_CHATS, true);
            if (!MessengerInboxAndChatHelpers.isLocallyPinned(k)) {
                MessengerInboxAndChatHelpers.toggleLocalPin(k);
            }
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            if (onAdded != null) onAdded.run();
        });
        actions.addView(cancel);
        actions.addView(save);
        dlgRef[0] = ui.createStyledDialog(activity, MessengerI18n.t("Ghim thêm đoạn chat", "Pin More Chats"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showWave3VaultDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ScrollView sv = new ScrollView(activity);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.modalScrollMaxHeight(activity)));
        final LinearLayout content = ui.column();
        sv.addView(content);

        final Runnable[] refreshVault = new Runnable[1];
        refreshVault[0] = () -> {
            content.removeAllViews();

            Map<String, String> hidden = MessengerInboxAndChatHelpers.snapshotHiddenChats();
            ui.add(content, ui.text(MessengerI18n.t("Đoạn chat đang ẩn (", "Hidden chats (") + hidden.size() + ")", 13.5f, ui.accent, true), 2);
            if (hidden.isEmpty()) {
                ui.add(content, ui.text(MessengerI18n.t("Chưa có đoạn chat nào đang bị ẩn.", "No hidden chats."), 13f, ui.muted, false), 6);
            } else {
                for (final Map.Entry<String, String> e : hidden.entrySet()) {
                    ui.add(content, makeVaultItemRow(ui, e.getValue(),
                            MessengerI18n.t("Hiện lại", "Unhide"), () -> {
                                MessengerInboxAndChatHelpers.unhideChat(e.getKey());
                                refreshVault[0].run();
                            }), 6);
                }
            }
            Button addHideBtn = ui.tonalButton(MessengerI18n.t("+ Thêm đoạn chat cần ẩn", "+ Hide a Chat"));
            addHideBtn.setOnClickListener(v -> { hapticTick(v); showAddHiddenChatDialog(activity, ui, refreshVault[0]); });
            ui.add(content, addHideBtn, 6);

            ui.fullRule(content, 12);

            List<String> pins = MessengerInboxAndChatHelpers.snapshotLocalPins();
            ui.add(content, ui.text(MessengerI18n.t("Đoạn chat ghim cục bộ (", "Local Pinned Chats (") + pins.size() + "/20)", 13.5f, ui.accent, true), 10);
            if (pins.isEmpty()) {
                ui.add(content, ui.text(MessengerI18n.t("Chưa có đoạn chat ghim cục bộ.", "No local pinned chats."), 13f, ui.muted, false), 6);
            } else {
                for (final String pk : pins) {
                    ui.add(content, makeVaultItemRow(ui, pk,
                            MessengerI18n.t("Bỏ ghim", "Unpin"), () -> {
                                MessengerInboxAndChatHelpers.toggleLocalPin(pk);
                                refreshVault[0].run();
                            }), 6);
                }
            }
            Button addPinBtn = ui.tonalButton(MessengerI18n.t("+ Ghim thêm đoạn chat", "+ Pin a Chat"));
            addPinBtn.setOnClickListener(v -> { hapticTick(v); showAddLocalPinDialog(activity, ui, refreshVault[0]); });
            ui.add(content, addPinBtn, 6);
        };
        refreshVault[0].run();

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        actions.addView(closeBtn);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Kho quản lý Đoạn chat ẩn & Ghim", "Hidden Chats & Local Pins"), sv, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static LinearLayout makeVaultItemRow(MessengerSettingsUi ui, String label, String actionText, final Runnable onAction) {
        LinearLayout row = ui.row();
        row.setPadding(ui.dp(12), ui.dp(8), ui.dp(10), ui.dp(8));
        row.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 14, 1, true));
        row.addView(ui.text(label, 13.5f, ui.text, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button btn = ui.pillChip(actionText, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(ui.dp(8));
        btn.setOnClickListener(v -> {
            hapticTick(v);
            onAction.run();
        });
        row.addView(btn, lp);
        return row;
    }

    // ── Motion, Restart & System Utilities ──────────────────────────────────

    private static void animateFadeReveal(AnimTracker tracker, View v) {
        v.setAlpha(0f);
        ObjectAnimator fade = ObjectAnimator.ofFloat(v, View.ALPHA, 0f, 1f);
        fade.setDuration(170L);
        fade.setInterpolator(EASE_OUT_CUBIC);
        tracker.start(fade);
    }

    private static void animateSlideReveal(AnimTracker tracker, View v, float fromX) {
        v.setAlpha(0f);
        v.setTranslationX(fromX);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(v, View.ALPHA, 0f, 1f),
                ObjectAnimator.ofFloat(v, View.TRANSLATION_X, fromX, 0f));
        set.setDuration(210L);
        set.setInterpolator(EASE_OUT_CUBIC);
        tracker.start(set);
    }

    private static void restartMessenger(final Activity activity) {
        try {
            final Intent restartIntent = findMessengerLauncherIntent(activity);
            if (restartIntent == null) {
                Toast.makeText(activity, MessengerI18n.t(
                        "Không thể tự khởi động lại — vui lòng đóng và mở lại Messenger.",
                        "Unable to restart automatically — please reopen Messenger."), Toast.LENGTH_SHORT).show();
                return;
            }
            MessengerSettings.commitForRestart();
            Intent taskIntent = Intent.makeRestartActivityTask(restartIntent.getComponent())
                    .setPackage(activity.getPackageName());
            activity.startActivity(taskIntent);
            if (activity instanceof MessengerSettingsActivity) {
                try {
                    ActivityManager am = activity.getSystemService(ActivityManager.class);
                    if (am != null) {
                        for (ActivityManager.AppTask task : am.getAppTasks()) {
                            ActivityManager.RecentTaskInfo info = task.getTaskInfo();
                            @SuppressWarnings("deprecation")
                            int id = Build.VERSION.SDK_INT >= 29 ? info.taskId : info.persistentId;
                            if (id == activity.getTaskId()) {
                                task.finishAndRemoveTask();
                                break;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
            activity.finish();
            System.exit(0);
        } catch (Throwable t) {
            MessengerLogger.e("restartMessenger failed", t);
            Toast.makeText(activity, MessengerI18n.t(
                    "Không thể khởi động lại tự động.", "Could not restart automatically."), Toast.LENGTH_SHORT).show();
        }
    }

    private static Intent findMessengerLauncherIntent(Context ctx) {
        try {
            String pkg = ctx.getPackageName();
            PackageManager pm = ctx.getPackageManager();
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg);
            List<ResolveInfo> list = pm.queryIntentActivities(q, 0);
            if (list != null) {
                for (ResolveInfo ri : list) {
                    ActivityInfo ai = ri.activityInfo;
                    if (ai == null || !pkg.equals(ai.packageName) || ai.name == null) continue;
                    if (ai.name.startsWith("app.zaxor.extension.")) continue;
                    return new Intent(Intent.ACTION_MAIN)
                            .addCategory(Intent.CATEGORY_LAUNCHER)
                            .setComponent(new ComponentName(pkg, ai.name))
                            .setPackage(pkg);
                }
            }
            return pm.getLaunchIntentForPackage(pkg);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String getHostVersionName(Context ctx) {
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return pi != null ? pi.versionName : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showKeyboard(Context ctx, View focusView) {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && focusView != null) {
                imm.showSoftInput(focusView, InputMethodManager.SHOW_IMPLICIT);
            }
        } catch (Throwable ignored) {}
    }

    private static void hideKeyboard(Context ctx, View tokenView) {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && tokenView != null) {
                imm.hideSoftInputFromWindow(tokenView.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {}
    }

    private static void hapticTick(View v) {
        if (v != null) {
            try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {}
        }
    }

    private static boolean copyText(Context ctx, String label, String text) {
        return copyText(ctx, label, text, true);
    }

    private static boolean copyText(Context ctx, String label, String text, boolean sensitive) {
        if (ctx == null || text == null) return false;
        // Cap payload well under Android's 1 MB Binder transaction limit
        String safe = text.length() > 262_144 ? text.substring(0, 262_144) : text;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label, safe);
            if (sensitive && android.os.Build.VERSION.SDK_INT >= 24) {
                android.os.PersistableBundle extras = new android.os.PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private interface OnToggle {
        void onToggle(boolean checked);
    }
}
