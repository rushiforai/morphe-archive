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
            MessengerAppearanceWave3Helpers.applySmallerStoriesRowOnActivity(cur);
            MessengerAppearanceWave3Helpers.applyInvisibleButtonsOnActivity(cur);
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
        root.setBackground(AuroraGraphics.makeCanvasBackground(ui.aurora));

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
        topBar.setPadding(ui.dp(2), ui.dp(4), ui.dp(2), ui.dp(14));

        ImageView logoIv = new ImageView(activity);
        logoIv.setImageDrawable(MessengerVectorIcons.createLogoDrawable(activity));
        logoIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logoIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(ui.dp(42), ui.dp(42));
        logoLp.setMarginEnd(ui.dp(12));
        topBar.addView(logoIv, logoLp);

        LinearLayout brandCol = ui.column();
        TextView brandTitle = ui.shimmerTitle("Messenger X0R", 22f);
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
        heroBento.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(12));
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
        TextView bigNum = ui.text(String.valueOf(paused ? 0 : active), 36f, ui.text, true);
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
        ui.fullRule(heroBento, 14);
        ui.add(heroBento, ui.text(MessengerI18n.t("Hồ sơ nhanh 1 chạm", "1-tap profiles"), 12.5f, ui.muted, true), 12);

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
            tile.setPadding(ui.dp(8), ui.dp(10), ui.dp(8), ui.dp(10));
            tile.setClickable(true);
            tile.setFocusable(true);
            MessengerSettingsUi.attachPressSpring(tile);

            FrameLayout halo = new FrameLayout(activity);
            halo.setBackground(ui.shape(MessengerSettingsUi.withAlpha(pColor, ui.light ? 0x1A : 0x22), 0, 15));
            ImageView piv = new ImageView(activity);
            piv.setImageDrawable(MessengerVectorIcons.icon(activity, pIcon, pColor));
            piv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams pivLp = new FrameLayout.LayoutParams(ui.dp(16), ui.dp(16));
            pivLp.gravity = Gravity.CENTER;
            halo.addView(piv, pivLp);
            tile.addView(halo, new LinearLayout.LayoutParams(ui.dp(30), ui.dp(30)));

            TextView ptv = ui.text(pTitle, 12.5f, ui.text, true);
            ptv.setMaxLines(1);
            ptv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams ptvLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ptvLp.topMargin = ui.dp(6);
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
        View supportDockBtn = AuroraHubChrome.makeVectorPillButton(activity, ui.aurora,
                AuroraGraphics.Icon.SUPPORT, AuroraTokens.ensureReadableInk(ui.aurora.accentSecondary, ui.aurora.chipBg, 4.5),
                AuroraI18n.s(effLang, AuroraGlobalStrings.K_SUPPORT_CENTER),
                AuroraI18n.s(effLang, AuroraGlobalStrings.K_SUPPORT_TITLE), v ->
                        AuroraSupportCenterDialog.show(activity, MessengerSettingsUi.brandSpec(activity),
                                active, applied, effLang));
        globalDock.addView(supportDockBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ui.add(heroBento, globalDock, 8);

        ui.add(parent, heroWrap, 0);

        // 3. 2-Column Sculpted Quick-Action Bento Row (Message Log Vault + Restart Messenger)
        LinearLayout quickGrid = ui.row();
        boolean hasLog = MessengerSettings.isApplied(MessengerPatchFeature.MESSAGE_LOG)
                || MessengerSettings.isApplied(MessengerPatchFeature.KEEP_UNSENT_MESSAGES);

        if (hasLog) {
            LinearLayout logTile = buildQuickBentoTile(
                    activity, ui,
                    MessengerVectorIcons.HISTORY,
                    ui.light ? 0xFFE11D48 : 0xFFFB7185,
                    MessengerI18n.t("Nhật ký thu hồi", "Message log"),
                    MessengerMessageLog.size() + " " + MessengerI18n.t("bản ghi", "entries"),
                    () -> showMessageLogDialog(activity, ui, onFullRebuild));
            LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lLp.setMarginEnd(ui.dp(10));
            quickGrid.addView(logTile, lLp);
        }

        LinearLayout restartTile = buildQuickBentoTile(
                activity, ui,
                MessengerVectorIcons.REFRESH,
                ui.accent,
                MessengerI18n.t("Khởi động lại", "Restart app"),
                MessengerI18n.t("Áp dụng bản vá mới", "Apply pending tweaks"),
                () -> restartMessenger(activity));
        quickGrid.addView(restartTile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ui.add(parent, quickGrid, 12);

        // 4. Apple / One UI 7 Sculpted Category Hub Card (Drill-Down Navigation!)
        ui.add(parent, ui.sectionLabel(MessengerI18n.t("Danh mục tính năng", "Feature categories")), 0);

        LinearLayout catCard = ui.card();
        catCard.setPadding(0, ui.dp(6), 0, ui.dp(6));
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

            if (!firstCat) ui.insetRule(catCard, 66);
            firstCat = false;

            int jewel = ui.sectionJewelColor(sec);
            LinearLayout row = ui.row();
            row.setMinimumHeight(ui.dp(64));
            row.setBackground(ui.interactive(0, 0, 14, ui.accent, 0));
            row.setPadding(ui.dp(16), ui.dp(12), ui.dp(14), ui.dp(12));
            row.setClickable(true);
            row.setFocusable(true);

            FrameLayout medallion = ui.iconMedallion(MessengerVectorIcons.forSection(sec), jewel, 38, 19);
            LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) medallion.getLayoutParams();
            mLp.setMarginEnd(ui.dp(14));
            row.addView(medallion, mLp);

            LinearLayout col = ui.column();
            ui.add(col, ui.text(MessengerI18n.t(sec.titleVi, sec.titleEn), 15.5f, ui.text, true), 0);
            ui.add(col, ui.text(
                    on + " / " + total + " " + MessengerI18n.t("đang bật", "active"),
                    12.5f, ui.muted, false), 3);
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
        tile.setBackground(ui.interactive(ui.surface, ui.rimBorder, 20, ui.accent, 1));
        if (ui.light) tile.setElevation(ui.dp(2));
        tile.setPadding(ui.dp(14), ui.dp(14), ui.dp(14), ui.dp(14));
        tile.setClickable(true);
        tile.setFocusable(true);
        MessengerSettingsUi.attachPressSpring(tile);

        FrameLayout med = ui.iconMedallion(iconKind, jewelColor, 36, 18);
        LinearLayout.LayoutParams mLp = (LinearLayout.LayoutParams) med.getLayoutParams();
        mLp.setMarginEnd(ui.dp(12));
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
                    {MessengerPatchFeature.Section.MEDIA.name(), MessengerI18n.t("Quicksnap & Ảnh", "Media")},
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
            String needle = MessengerI18n.fold(state.searchQuery);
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
                    if (!needle.isEmpty() && !matchesFeatureSearch(f, state.searchQuery)) {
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

            matchSub.setText(needle.isEmpty() && "ALL".equals(state.featureFilter)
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
                // Gate disabling App Lock behind live biometric / PIN verification
                if (f == MessengerPatchFeature.MESSENGER_APP_LOCK && !checked && MessengerAppLock.isLockEnabled()) {
                    MessengerAppLock.confirmSensitiveChange(activity, () -> {
                        MessengerSettings.setFeatureEnabled(f, false);
                        onCountsUpdated.run();
                    }, () -> onFullRebuild.run());
                    return;
                }
                boolean conflictDisabledOther =
                        (checked && f == MessengerPatchFeature.SECURE_CHAT
                                && MessengerSettings.isApplied(MessengerPatchFeature.ALLOW_SCREENSHOTS)
                                && MessengerSettings.getFeatureEnabled(MessengerPatchFeature.ALLOW_SCREENSHOTS))
                        || (checked && f == MessengerPatchFeature.ALLOW_SCREENSHOTS
                                && MessengerSettings.isApplied(MessengerPatchFeature.SECURE_CHAT)
                                && MessengerSettings.getFeatureEnabled(MessengerPatchFeature.SECURE_CHAT));
                MessengerSettings.setFeatureEnabled(f, checked);
                onCountsUpdated.run();
                if (f.restartRequired) onRestartNeeded.run();
                if (conflictDisabledOther) {
                    String msg = (f == MessengerPatchFeature.SECURE_CHAT)
                            ? MessengerI18n.t(
                                    "Đã tự tắt 'Cho phép chụp màn hình' để tránh xung đột với 'Khóa riêng tư'.",
                                    "Auto-disabled 'Allow screenshots' because it conflicts with 'Secure chat'.")
                            : MessengerI18n.t(
                                    "Đã tự tắt 'Khóa riêng tư' để tránh xung đột với 'Cho phép chụp màn hình'.",
                                    "Auto-disabled 'Secure chat' because it conflicts with 'Allow screenshots'.");
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                    onFullRebuild.run();
                }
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
        if (f == MessengerPatchFeature.MESSAGE_LOG || f == MessengerPatchFeature.KEEP_UNSENT_MESSAGES) {
            if (f == MessengerPatchFeature.KEEP_UNSENT_MESSAGES
                    && MessengerSettings.isApplied(MessengerPatchFeature.MESSAGE_LOG)) {
                return null;
            }
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Mở Nhật ký tin nhắn & Tin thu hồi (", "Open Message & Unsent Log (")
                    + MessengerMessageLog.size() + ")");
            btn.setOnClickListener(v -> { hapticTick(v); showMessageLogDialog(activity, ui, onFullRebuild); });
            ui.add(box, btn, 2);
            return box;
        }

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

        if (f == MessengerPatchFeature.SAVE_QUICKSNAP_VIEWONCE) {
            LinearLayout box = ui.column();
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Tự động lưu Quicksnap khi mở xem", "Auto-save Quicksnap on view"),
                    MessengerI18n.t("Tự lưu vào thư viện MessengerX0R/Quicksnap (chống trùng).",
                            "Automatically saves to MessengerX0R/Quicksnap (deduplicated)."),
                    MessengerSettings.isQuicksnapAutoSaveEnabled(),
                    MessengerSettings::setQuicksnapAutoSaveEnabled), 0);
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

        if (f == MessengerPatchFeature.THIN_STORY_RINGS) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Độ mảnh vòng viền Tin", "Story ring thickness"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            int curPct = MessengerSettings.getStoryRingPct();
            for (final int pct : new int[]{40, 55, 75}) {
                Button chip = ui.pillChip(pct + "%", pct == curPct);
                chip.setOnClickListener(v -> { hapticTick(v); MessengerSettings.setStoryRingPct(pct); onFullRebuild.run(); });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.QUIET_MODE) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Hẹn giờ Chế độ Yên lặng", "Quiet Mode timer"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            boolean quietNow = MessengerSystemAndCallsHelpers.isQuietModeSilencingNow();
            Button offChip = ui.pillChip(MessengerI18n.t("Tắt", "Off"), !quietNow && !MessengerSettings.isQuietModeDaily());
            offChip.setOnClickListener(v -> {
                hapticTick(v);
                MessengerSettings.setQuietModeUntilMs(0L);
                MessengerSettings.setQuietModeDaily(false);
                onFullRebuild.run();
            });
            flow.addView(offChip);

            for (final int mins : new int[]{15, 60, 120, 480}) {
                final String lbl = mins < 60
                        ? mins + MessengerI18n.t(" phút", "m")
                        : (mins / 60) + MessengerI18n.t(" giờ", "h");
                Button chip = ui.pillChip(lbl, false);
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setFeatureEnabled(MessengerPatchFeature.QUIET_MODE, true);
                    MessengerSettings.setQuietModeUntilMs(System.currentTimeMillis() + mins * 60_000L);
                    Toast.makeText(activity, MessengerI18n.t("Đã bật Yên lặng " + lbl + "!", "Quiet Mode on for " + lbl + "!"),
                            Toast.LENGTH_SHORT).show();
                    onFullRebuild.run();
                });
                flow.addView(chip);
            }
            Button nightChip = ui.pillChip(MessengerI18n.t("Đêm ", "Night ") + formatMinutesOfDay(MessengerSettings.getQuietModeFromMin())
                    + "-" + formatMinutesOfDay(MessengerSettings.getQuietModeToMin()), MessengerSettings.isQuietModeDaily());
            nightChip.setOnClickListener(v -> {
                hapticTick(v);
                MessengerSettings.setFeatureEnabled(MessengerPatchFeature.QUIET_MODE, true);
                MessengerSettings.setQuietModeDaily(!MessengerSettings.isQuietModeDaily());
                onFullRebuild.run();
            });
            flow.addView(nightChip);
            ui.add(box, flow, 6);

            MessengerSettingsUi.WrapFlowLayout schedRow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            Button fromBtn = ui.pillChip(MessengerI18n.t("Từ: ", "From: ") + formatMinutesOfDay(MessengerSettings.getQuietModeFromMin()), false);
            fromBtn.setOnClickListener(v -> {
                hapticTick(v);
                int cur = MessengerSettings.getQuietModeFromMin();
                new TimePickerDialog(activity, (p, h, m) -> {
                    MessengerSettings.setQuietModeFromMin(h * 60 + m);
                    onFullRebuild.run();
                }, cur / 60, cur % 60, true).show();
            });
            Button toBtn = ui.pillChip(MessengerI18n.t("Đến: ", "To: ") + formatMinutesOfDay(MessengerSettings.getQuietModeToMin()), false);
            toBtn.setOnClickListener(v -> {
                hapticTick(v);
                int cur = MessengerSettings.getQuietModeToMin();
                new TimePickerDialog(activity, (p, h, m) -> {
                    MessengerSettings.setQuietModeToMin(h * 60 + m);
                    onFullRebuild.run();
                }, cur / 60, cur % 60, true).show();
            });
            schedRow.addView(fromBtn);
            schedRow.addView(toBtn);
            ui.add(box, schedRow, 6);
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

        if (f == MessengerPatchFeature.INVISIBLE_BUTTONS) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Độ mờ nút thanh soạn tin", "Composer buttons opacity"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            int curAlpha = MessengerSettings.getInvisibleButtonsAlphaPct();
            for (final int pct : new int[]{0, 15, 30, 50}) {
                String lbl = pct == 0 ? MessengerI18n.t("Ẩn hẳn (0%)", "Hidden (0%)") : pct + "%";
                Button chip = ui.pillChip(lbl, pct == curAlpha);
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setInvisibleButtonsAlphaPct(pct);
                    refreshHostPolicies();
                    onFullRebuild.run();
                });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.RECORD_CALLS) {
            LinearLayout box = ui.column();
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Ghi âm 2 kênh tách biệt (Stereo)", "Stereo dual-channel recording"),
                    MessengerI18n.t("Tách giọng bạn (trái) và đối phương (phải); tắt để trộn Mono gọn nhẹ.",
                            "Separates local (L) and remote (R) voices; turn off for mixed Mono."),
                    MessengerSettings.isCallRecordingStereo(),
                    MessengerSettings::setCallRecordingStereo), 0);
            return box;
        }

        if (f == MessengerPatchFeature.HIDE_CHAT_MENU_ITEMS) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Chọn mục ẩn khi nhấn giữ đoạn chat", "Configure hidden chat menu items"));
            btn.setOnClickListener(v -> {
                hapticTick(v);
                showMenuCsvEditorDialog(activity, ui,
                        MessengerI18n.t("Ẩn mục menu nhấn giữ đoạn chat", "Hide Chat Long-Press Items"),
                        MessengerI18n.t("Chọn nhanh hoặc nhập từ khóa tên mục cần ẩn (cách nhau bằng dấu phẩy):",
                                "Tap presets or enter comma-separated menu item labels/keys to hide:"),
                        new String[]{"mute", "archive", "delete", "block", "mark_read", "restrict"},
                        MessengerMediaAndMenusHelpers.getHiddenChatMenuCsv(),
                        MessengerMediaAndMenusHelpers::setHiddenChatMenuCsv);
            });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.HIDE_PROFILE_MENU_ITEMS) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Chọn mục ẩn trong menu Trang cá nhân", "Configure hidden profile menu items"));
            btn.setOnClickListener(v -> {
                hapticTick(v);
                showMenuCsvEditorDialog(activity, ui,
                        MessengerI18n.t("Ẩn mục menu Trang cá nhân", "Hide Profile Menu Items"),
                        MessengerI18n.t("Chọn nhanh hoặc nhập từ khóa tiêu đề mục cần ẩn (cách nhau bằng dấu phẩy):",
                                "Tap presets or enter comma-separated profile popup item titles to hide:"),
                        new String[]{"block", "restrict", "report", "ignore", "mute"},
                        MessengerMediaAndMenusHelpers.getHiddenProfileMenuCsv(),
                        MessengerMediaAndMenusHelpers::setHiddenProfileMenuCsv);
            });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.CUSTOMIZE_MESSAGE_ACTIONS) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Tùy chỉnh nút tác vụ tin nhắn", "Configure hidden message actions"));
            btn.setOnClickListener(v -> {
                hapticTick(v);
                showMenuCsvEditorDialog(activity, ui,
                        MessengerI18n.t("Ẩn nút tác vụ khi nhấn giữ tin nhắn", "Hide Message Context Actions"),
                        MessengerI18n.t("Chọn nhanh hoặc nhập tên tác vụ muốn ẩn (ví dụ: FORWARD, PIN, BUMP):",
                                "Tap presets or enter comma-separated action names to hide (e.g., FORWARD, PIN, BUMP):"),
                        new String[]{"FORWARD", "COPY", "REPLY", "REACT", "PIN", "BUMP", "SAVE"},
                        MessengerMediaAndMenusHelpers.getHiddenMessageActionsCsv(),
                        MessengerMediaAndMenusHelpers::setHiddenMessageActionsCsv);
            });
            ui.add(box, btn, 2);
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

        if (f == MessengerPatchFeature.CUSTOM_TAB_ICONS) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Chọn ảnh biểu tượng PNG cho các Tab", "Pick custom PNG icons for tabs"));
            btn.setOnClickListener(v -> { hapticTick(v); showCustomTabIconsDialog(activity, ui); });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.CUSTOM_CHAT_SOUNDS) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Chọn tệp âm thanh chat tùy chỉnh", "Pick custom chat sound files"));
            btn.setOnClickListener(v -> { hapticTick(v); showCustomChatSoundsDialog(activity, ui); });
            ui.add(box, btn, 2);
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

        if (f == MessengerPatchFeature.SQUARE_PROFILE_PICTURES) {
            LinearLayout box = ui.column();
            ui.add(box, buildNestedSubSwitch(ui,
                    MessengerI18n.t("Bo góc ảnh đại diện", "Rounded square corners"),
                    MessengerI18n.t("Bo tròn nhẹ 4 góc thay vì vuông sắc cạnh.", "Uses soft rounded corners."),
                    MessengerSettings.isAvatarRoundedSquare(),
                    MessengerSettings::setAvatarRoundedSquare), 0);
            return box;
        }

        if (f == MessengerPatchFeature.SMALLER_STORIES_ROW) {
            LinearLayout box = ui.column();
            ui.add(box, ui.text(MessengerI18n.t("Tỷ lệ hàng Tin (Stories)", "Stories row scale"), 12f, ui.muted, true), 0);
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            int curSc = MessengerSettings.getStoryRowScalePct();
            for (final int sc : new int[]{75, 85, 100}) {
                Button chip = ui.pillChip(sc + "%", sc == curSc);
                chip.setOnClickListener(v -> { hapticTick(v); MessengerSettings.setStoryRowScalePct(sc); onFullRebuild.run(); });
                flow.addView(chip);
            }
            ui.add(box, flow, 6);
            return box;
        }

        if (f == MessengerPatchFeature.HIDE_KEYWORD_MESSAGES) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Cài đặt từ khóa ẩn tin nhắn", "Configure Hidden Words"));
            btn.setOnClickListener(v -> { hapticTick(v); showHiddenWordsDialog(activity, ui); });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.AUTO_REPLY) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Cài đặt Tự động trả lời", "Configure Auto Reply"));
            btn.setOnClickListener(v -> { hapticTick(v); showAutoReplyDialog(activity, ui); });
            ui.add(box, btn, 2);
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
                || f == MessengerPatchFeature.PIN_MORE_CHATS
                || f == MessengerPatchFeature.SPECIAL_CONTACTS
                || f == MessengerPatchFeature.SCHEDULED_MESSAGES) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Quản lý Đoạn chat ẩn, Ghim, Liên hệ & Hẹn giờ", "Manage Hidden Chats, Pins, Contacts & Schedule"));
            btn.setOnClickListener(v -> { hapticTick(v); showWave3VaultDialog(activity, ui); });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.SEARCH_SAVED_MESSAGES) {
            LinearLayout box = ui.column();
            Button btn = ui.tonalButton(MessengerI18n.t("Mở tìm kiếm tin nhắn đã lưu cục bộ", "Open Offline Saved Message Search"));
            btn.setOnClickListener(v -> {
                hapticTick(v);
                try { activity.startActivity(new Intent(activity, MessengerLocalSearchActivity.class)); } catch (Throwable ignored) {}
            });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.QUICK_REPLY_TEMPLATES) {
            LinearLayout box = ui.column();
            int count = MessengerQuickTemplates.list().size();
            Button btn = ui.tonalButton(MessengerI18n.t("Mở kho mẫu câu nhanh", "Open Quick Reply Templates") + " (" + count + ")");
            btn.setOnClickListener(v -> { hapticTick(v); showQuickTemplatesDialog(activity, ui, onFullRebuild); });
            ui.add(box, btn, 2);
            return box;
        }

        if (f == MessengerPatchFeature.CHAT_FOCUS_TIMER) {
            LinearLayout box = ui.column();
            int cur = MessengerSettings.getFocusLimitMin();
            int used = MessengerFocusTimer.getTodayMinutes();
            ui.add(box, ui.text(MessengerI18n.t(
                    "Hôm nay: " + used + " phút • Mốc nhắc: " + cur + " phút",
                    "Today: " + used + " min • Limit: " + cur + " min"), 12.5f, ui.muted, false), 4);
            MessengerSettingsUi.WrapFlowLayout chips = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6), false);
            int[] limits = new int[]{15, 25, 45, 60};
            for (final int m : limits) {
                Button chip = ui.tonalButton((cur == m ? "● " : "") + m + "m");
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerSettings.setFocusLimitMin(m);
                    if (onFullRebuild != null) onFullRebuild.run();
                });
                chips.addView(chip);
            }
            Button resetBtn = ui.tonalButton(MessengerI18n.t("Đặt lại bộ đếm", "Reset today"));
            resetBtn.setOnClickListener(v -> {
                hapticTick(v);
                MessengerFocusTimer.resetToday();
                Toast.makeText(activity, MessengerI18n.t("Đã đặt lại bộ đếm hôm nay!", "Today's timer reset!"), Toast.LENGTH_SHORT).show();
                if (onFullRebuild != null) onFullRebuild.run();
            });
            chips.addView(resetBtn);
            ui.add(box, chips, 2);
            return box;
        }

        return null;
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
                MessengerI18n.t("Aurora X0R Theme & Performance Studio", "Aurora X0R Theme & Performance Studio"),
                AuroraConfig.themePresetName(ui.auroraConfig.themePreset, isViSys) + " • "
                        + AuroraConfig.perfModeLabel(ui.auroraConfig.perfMode, isViSys),
                false, () -> AuroraThemeStudioDialog.show(
                        activity, MessengerSettingsUi.brandSpec(activity), isViSys, onFullRebuild)), 0);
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
                MessengerI18n.t("Hiện nút nổi X0R trên màn hình chính", "Show floating X0R quick pill"),
                MessengerI18n.t("Nút mở nhanh ở góc trên phải màn hình Đoạn chat.", "Compact shortcut pill on the top-right of Chats."),
                MessengerSettings.isQuickPillEnabled(), true,
                MessengerSettings::setQuickPillEnabled), 0);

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

        if (MessengerSettings.isApplied(MessengerPatchFeature.MESSAGE_LOG)
                || MessengerSettings.isApplied(MessengerPatchFeature.KEEP_UNSENT_MESSAGES)) {
            firstV = false;
            ui.add(vaultCard, buildSystemActionRow(
                    activity, ui, MessengerVectorIcons.HISTORY, ui.light ? 0xFFE11D48 : 0xFFFB7185,
                    MessengerI18n.t("Nhật ký tin nhắn & Tin thu hồi (", "Message & Unsent Log (") + MessengerMessageLog.size() + ")",
                    MessengerI18n.t("Đọc lại tin nhắn đã bị thu hồi và lịch sử đến.", "Read captured incoming and unsent messages."),
                    false, () -> showMessageLogDialog(activity, ui, onFullRebuild)), 0);
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.HIDE_CHOSEN_CHATS)
                || MessengerSettings.isApplied(MessengerPatchFeature.SPECIAL_CONTACTS)
                || MessengerSettings.isApplied(MessengerPatchFeature.SCHEDULED_MESSAGES)) {
            if (!firstV) ui.insetRule(vaultCard, 66);
            firstV = false;
            ui.add(vaultCard, buildSystemActionRow(
                    activity, ui, MessengerVectorIcons.VAULT, ui.light ? 0xFF7C3AED : 0xFFA78BFA,
                    MessengerI18n.t("Đoạn chat ẩn, Liên hệ & Hẹn giờ", "Hidden Chats, Contacts & Schedule"),
                    MessengerI18n.t("Quản lý danh sách ẩn, liên hệ đặc biệt và lịch gửi tin.", "Manage hidden chats, special contacts and queue."),
                    false, () -> showWave3VaultDialog(activity, ui)), 0);
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.SEARCH_SAVED_MESSAGES)) {
            if (!firstV) ui.insetRule(vaultCard, 66);
            firstV = false;
            ui.add(vaultCard, buildSystemActionRow(
                    activity, ui, MessengerVectorIcons.SEARCH, ui.accent,
                    MessengerI18n.t("Tìm kiếm tin nhắn đã lưu cục bộ", "Offline Saved Message Search"),
                    MessengerI18n.t("Tra cứu nhanh kho tin nhắn ngay khi không có mạng.", "Instant full-text search across saved messages."),
                    false, () -> {
                        try { activity.startActivity(new Intent(activity, MessengerLocalSearchActivity.class)); } catch (Throwable ignored) {}
                    }), 0);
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
                    if (copyText(activity, MessengerI18n.t("Sao lưu Messenger X0R", "Messenger X0R Backup"), MessengerSettings.exportJson(), true)) {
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
        addInfoRow(ui, aboutCard, MessengerI18n.t("Phiên bản Messenger X0R", "Messenger X0R version"), BuildConfig.BUNDLE_VERSION);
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
                "Toàn bộ tùy chỉnh Messenger X0R sẽ trở về mặc định ban đầu. Bạn có chắc muốn tiếp tục?",
                "All Messenger X0R preferences will be restored to defaults. Continue?"), 14f, ui.muted, false);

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

    private static void showMessageLogDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onReload) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();

        // Studio v5 soft pill search bar with leading vector icon (matches Features Explorer!)
        LinearLayout filterPill = ui.row();
        filterPill.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 22, 1, true));
        filterPill.setPadding(ui.dp(14), ui.dp(2), ui.dp(12), ui.dp(2));

        ImageView searchIv = new ImageView(activity);
        searchIv.setImageDrawable(MessengerVectorIcons.icon(activity, MessengerVectorIcons.SEARCH, ui.muted));
        searchIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams sIvLp = new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16));
        sIvLp.setMarginEnd(ui.dp(10));
        filterPill.addView(searchIv, sIvLp);

        final EditText filterEt = new EditText(activity);
        filterEt.setId(View.generateViewId());
        filterEt.setHint(MessengerI18n.t("Tìm tin nhắn hoặc gõ \"thu hồi\"...", "Search messages or \"unsent\"..."));
        filterEt.setHintTextColor(ui.hint);
        filterEt.setTextColor(ui.text);
        filterEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        filterEt.setSingleLine(true);
        filterEt.setBackground(null);
        filterEt.setMinHeight(ui.dp(42));
        filterPill.addView(filterEt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ui.add(body, filterPill, 0);

        // Vault container holding either scrollable log entries OR a sculpted centered empty state
        FrameLayout vaultBox = new FrameLayout(activity);
        LinearLayout.LayoutParams vbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ui.modalScrollMaxHeight(activity));
        vbLp.topMargin = ui.dp(12);
        vaultBox.setLayoutParams(vbLp);
        vaultBox.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 18, 1, true));

        final ScrollView sv = new ScrollView(activity);
        sv.setVerticalScrollBarEnabled(false);
        sv.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        final TextView logTv = ui.text("", 12.5f, ui.text, false);
        logTv.setTextIsSelectable(true);
        sv.addView(logTv);
        vaultBox.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final LinearLayout emptyState = ui.column();
        emptyState.setGravity(Gravity.CENTER);
        emptyState.setPadding(ui.dp(24), ui.dp(20), ui.dp(24), ui.dp(20));
        int roseJewel = ui.light ? 0xFFE11D48 : 0xFFFB7185;
        FrameLayout emptyHalo = new FrameLayout(activity);
        emptyHalo.setBackground(ui.shape(MessengerSettingsUi.withAlpha(roseJewel, ui.light ? 0x18 : 0x22), 0, 23));
        ImageView emptyIv = new ImageView(activity);
        emptyIv.setImageDrawable(MessengerVectorIcons.icon(activity, MessengerVectorIcons.HISTORY, roseJewel));
        emptyIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams eIvLp = new FrameLayout.LayoutParams(ui.dp(22), ui.dp(22));
        eIvLp.gravity = Gravity.CENTER;
        emptyHalo.addView(emptyIv, eIvLp);
        emptyState.addView(emptyHalo, new LinearLayout.LayoutParams(ui.dp(46), ui.dp(46)));

        TextView emptyTitle = ui.text(
                MessengerI18n.t("Chưa có tin nhắn nào", "No logged messages yet"),
                14.5f, ui.text, true);
        emptyTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etLp.topMargin = ui.dp(10);
        emptyState.addView(emptyTitle, etLp);

        TextView emptySub = ui.text(
                MessengerI18n.t("Tin nhắn đến và tin bị thu hồi sẽ tự động lưu tại đây.",
                        "Incoming and unsent messages are saved here automatically."),
                12.5f, ui.muted, false);
        emptySub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams esLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        esLp.topMargin = ui.dp(4);
        emptyState.addView(emptySub, esLp);
        vaultBox.addView(emptyState, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        body.addView(vaultBox);

        final Dialog[] dlgRef = new Dialog[1];
        // Responsive wrapping footer so 4 buttons ([Clear], [JSON], [TXT], [Close]) never clip on compact 320-360dp screens
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6), true);
        final Button clearBtn = ui.destructiveButton(MessengerI18n.t("Xóa sạch", "Clear"));
        final boolean canExport = MessengerSettings.isActive(MessengerPatchFeature.MESSAGE_LOG_EXPORT);
        final Button jsonBtn = canExport ? ui.tonalButton("JSON") : null;
        final Button copyBtn = ui.tonalButton(canExport ? "TXT" : MessengerI18n.t("Sao chép", "Copy"));
        final Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));

        final Runnable refresh = () -> {
            List<MessengerMessageLog.Entry> entries = MessengerMessageLog.snapshotNewestFirst(filterEt.getText().toString());
            boolean empty = entries.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            sv.setVisibility(empty ? View.GONE : View.VISIBLE);
            clearBtn.setEnabled(!empty);
            clearBtn.setAlpha(empty ? 0.38f : 1f);
            copyBtn.setEnabled(!empty);
            copyBtn.setAlpha(empty ? 0.38f : 1f);
            if (jsonBtn != null) {
                jsonBtn.setEnabled(!empty);
                jsonBtn.setAlpha(empty ? 0.38f : 1f);
            }
            if (empty) {
                logTv.setText("");
                return;
            }
            StringBuilder sb = new StringBuilder();
            int limit = Math.min(entries.size(), 150);
            for (int i = 0; i < limit; i++) {
                sb.append(MessengerMessageLog.formatEntry(entries.get(i))).append("\n──────────────\n");
            }
            logTv.setText(sb.toString());
        };
        filterEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { refresh.run(); }
        });

        clearBtn.setOnClickListener(v -> {
            hapticTick(v);
            MessengerMessageLog.clear();
            Toast.makeText(activity, MessengerI18n.t("Đã xóa nhật ký tin nhắn!", "Cleared!"), Toast.LENGTH_SHORT).show();
            refresh.run();
            if (onReload != null) onReload.run();
        });
        if (jsonBtn != null) {
            jsonBtn.setOnClickListener(v -> {
                hapticTick(v);
                String payload = MessengerMessageLog.exportAsJson(filterEt.getText().toString());
                if (copyText(activity, MessengerI18n.t("Nhật ký Messenger X0R (JSON)", "Messenger X0R Log (JSON)"), payload, true)) {
                    Toast.makeText(activity, MessengerI18n.t("Đã xuất nhật ký JSON vào khay nhớ tạm!", "Exported JSON log to clipboard!"), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(activity, MessengerI18n.t("Không thể sao chép nhật ký!", "Could not copy log!"), Toast.LENGTH_SHORT).show();
                }
            });
        }
        copyBtn.setOnClickListener(v -> {
            hapticTick(v);
            String payload = canExport
                    ? MessengerMessageLog.exportAsText(filterEt.getText().toString())
                    : logTv.getText().toString();
            if (copyText(activity, MessengerI18n.t("Nhật ký Messenger X0R (TXT)", "Messenger X0R Log (TXT)"), payload, true)) {
                Toast.makeText(activity, MessengerI18n.t("Đã sao chép nhật ký!", "Copied!"), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(activity, MessengerI18n.t("Không thể sao chép nhật ký!", "Could not copy log!"), Toast.LENGTH_SHORT).show();
            }
        });
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });

        actions.addView(clearBtn);
        if (jsonBtn != null) {
            actions.addView(jsonBtn);
        }
        actions.addView(copyBtn);
        actions.addView(closeBtn);

        refresh.run();

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Nhật ký tin nhắn & Tin thu hồi", "Message & Unsent Log"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showQuickTemplatesDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onReload) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();
        final EditText searchEt = ui.pillField(
                MessengerI18n.t("Tìm mẫu câu hoặc thẻ...", "Search templates or tags..."), 64, true);
        ui.add(body, searchEt, 6);

        final EditText tagEt = ui.pillField(
                MessengerI18n.t("Thẻ (VD: công việc, chào hỏi)", "Tag (e.g. work, greeting)"), 24, true);
        ui.add(body, tagEt, 6);

        final EditText textEt = ui.pillField(
                MessengerI18n.t("Nhập nội dung mẫu trả lời nhanh...", "Enter quick reply phrase..."), 400, false);
        textEt.setMinLines(2);
        textEt.setMaxLines(4);
        ui.add(body, textEt, 6);

        Button addBtn = ui.primaryButton(MessengerI18n.t("+ Lưu mẫu câu", "+ Save template"));
        ui.add(body, addBtn, 8);

        ScrollView sv = new ScrollView(activity);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(240)));
        final LinearLayout listCol = ui.column();
        sv.addView(listCol);
        ui.add(body, sv, 6);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listCol.removeAllViews();
            List<MessengerQuickTemplates.Template> items = MessengerQuickTemplates.search(searchEt.getText().toString());
            if (items.isEmpty()) {
                ui.add(listCol, ui.text(MessengerI18n.t("Chưa có mẫu câu nào.", "No quick reply templates saved yet."),
                        13f, ui.muted, false), 6);
                return;
            }
            for (final MessengerQuickTemplates.Template tpl : items) {
                LinearLayout itemCard = ui.card();
                if (!tpl.tag.isEmpty()) {
                    ui.add(itemCard, ui.text("#" + tpl.tag, 12f, ui.accent, true), 2);
                }
                ui.add(itemCard, ui.text(tpl.text, 13.5f, ui.text, false), 6);
                MessengerSettingsUi.WrapFlowLayout rowBtns = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(4), false);
                Button cp = ui.tonalButton(MessengerI18n.t("Sao chép", "Copy"));
                cp.setOnClickListener(v -> {
                    hapticTick(v);
                    if (copyText(activity, "Messenger X0R Template", tpl.text, true)) {
                        Toast.makeText(activity, MessengerI18n.t("Đã sao chép mẫu câu!", "Template copied!"), Toast.LENGTH_SHORT).show();
                    }
                });
                Button del = ui.destructiveButton(MessengerI18n.t("Xóa", "Delete"));
                del.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerQuickTemplates.remove(tpl.id);
                    renderRef[0].run();
                    if (onReload != null) onReload.run();
                });
                rowBtns.addView(cp);
                rowBtns.addView(del);
                ui.add(itemCard, rowBtns, 0);
                ui.add(listCol, itemCard, 6);
            }
        };

        addBtn.setOnClickListener(v -> {
            hapticTick(v);
            MessengerQuickTemplates.Template created = MessengerQuickTemplates.add(
                    tagEt.getText().toString(), textEt.getText().toString());
            if (created == null) {
                Toast.makeText(activity, MessengerI18n.t("Vui lòng nhập nội dung mẫu câu!", "Please enter template text!"), Toast.LENGTH_SHORT).show();
                return;
            }
            tagEt.setText("");
            textEt.setText("");
            renderRef[0].run();
            if (onReload != null) onReload.run();
        });
        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { renderRef[0].run(); }
        });
        renderRef[0].run();

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6), true);
        Button exportBtn = ui.tonalButton("TXT");
        exportBtn.setOnClickListener(v -> {
            hapticTick(v);
            String txt = MessengerQuickTemplates.exportPlainText();
            if (!txt.isEmpty() && copyText(activity, "Messenger X0R Templates", txt, true)) {
                Toast.makeText(activity, MessengerI18n.t("Đã xuất toàn bộ mẫu câu!", "Exported all templates!"), Toast.LENGTH_SHORT).show();
            }
        });
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        actions.addView(exportBtn);
        actions.addView(closeBtn);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Kho mẫu câu trả lời nhanh", "Quick Reply Templates"), body, actions);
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
            copyText(activity, MessengerI18n.t("Nhật ký chẩn đoán Messenger X0R", "Messenger X0R Diagnostics"), finalLogs);
            Toast.makeText(activity, MessengerI18n.t("Đã sao chép nhật ký chẩn đoán!", "Copied diagnostic logs!"), Toast.LENGTH_SHORT).show();
        });
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });

        actions.addView(clearBtn);
        actions.addView(copyBtn);
        actions.addView(closeBtn);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Nhật ký chẩn đoán Messenger X0R", "Messenger X0R Diagnostics"), sv, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showHiddenWordsDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập các từ khóa cách nhau bằng dấu phẩy (ví dụ: quảng cáo, vay vốn). Tin nhắn chứa từ khóa này sẽ bị che thành [đã ẩn] và tắt thông báo.",
                "Enter comma-separated keywords. Matching messages are masked as [hidden] locally and their notifications are muted."),
                13f, ui.muted, false), 0);

        final EditText input = ui.pillField(MessengerI18n.t("từ khóa 1, từ khóa 2...", "word1, word2..."), 4096, false);
        input.setText(MessengerSettings.getHiddenWordsCsv());
        input.setMinLines(2);
        ui.add(body, input, 10);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Lưu lại", "Save"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            MessengerSettings.setHiddenWordsCsv(input.getText().toString());
            Toast.makeText(activity, MessengerI18n.t("Đã lưu danh sách từ khóa ẩn!", "Saved hidden keywords!"), Toast.LENGTH_SHORT).show();
            if (dlgRef[0] != null) dlgRef[0].dismiss();
        });
        actions.addView(cancel);
        actions.addView(save);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Từ khóa ẩn tin nhắn", "Hidden Message Keywords"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showAutoReplyDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ScrollView sv = new ScrollView(activity);
        LinearLayout body = ui.column();
        sv.addView(body);

        ui.add(body, ui.text(MessengerI18n.t(
                "Từ khóa kích hoạt (để trống = trả lời mọi tin nhắn):",
                "Trigger keywords (leave blank to match all messages):"), 13f, ui.muted, false), 0);
        final EditText kwInput = ui.pillField(MessengerI18n.t("đang đâu, ngủ chưa, alo...", "busy, hello, urgent..."), 1024, true);
        kwInput.setText(MessengerSettings.getAutoReplyKeywordsCsv());
        ui.add(body, kwInput, 6);

        ui.add(body, ui.text(MessengerI18n.t("Nội dung tự động trả lời:", "Auto-reply message text:"), 13f, ui.muted, false), 12);
        final EditText msgInput = ui.pillField(MessengerI18n.t("Mình đang bận chút, lát nhắn lại nhé!", "Busy right now, will reply soon!"), 1024, false);
        msgInput.setText(MessengerSettings.getAutoReplyText());
        msgInput.setMinLines(2);
        ui.add(body, msgInput, 6);

        ui.add(body, ui.text(MessengerI18n.t(
                "Thời gian giãn cách mỗi đoạn chat (giây, mặc định 300):",
                "Per-chat cooldown (seconds, default 300):"), 13f, ui.muted, false), 12);
        final EditText cdInput = ui.pillField("300", 8, true);
        cdInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        cdInput.setText(String.valueOf(MessengerSettings.getAutoReplyCooldownSec()));
        ui.add(body, cdInput, 6);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Lưu lại", "Save"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            MessengerSettings.setAutoReplyKeywordsCsv(kwInput.getText().toString());
            MessengerSettings.setAutoReplyText(msgInput.getText().toString());
            try { MessengerSettings.setAutoReplyCooldownSec(Integer.parseInt(cdInput.getText().toString().trim())); } catch (Throwable ignored) {}
            Toast.makeText(activity, MessengerI18n.t("Đã lưu quy tắc Tự động trả lời!", "Saved Auto Reply rules!"), Toast.LENGTH_SHORT).show();
            if (dlgRef[0] != null) dlgRef[0].dismiss();
        });
        actions.addView(cancel);
        actions.addView(save);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Cài đặt Tự động trả lời", "Auto Reply Rules"), sv, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showHomeHeaderDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập chữ hiển thị thay cho biểu trưng Messenger (để trống = giữ nguyên gốc):",
                "Enter custom header text replacing the Messenger wordmark (blank = keep stock):"), 13f, ui.muted, false), 0);

        final EditText txtInput = ui.pillField(MessengerI18n.t("Ví dụ: Messenger X0R", "e.g., Messenger X0R"), 64, true);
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

    private static String formatMinutesOfDay(int mins) {
        int clamped = Math.max(0, Math.min(1439, mins));
        return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60);
    }

    private static void showMenuCsvEditorDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final String title,
            final String subtitle,
            final String[] presets,
            final String currentCsv,
            final java.util.function.Consumer<String> onSave
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout body = ui.column();
        ui.add(body, ui.text(subtitle, 13f, ui.muted, false), 0);

        final EditText input = ui.pillField("item1, item2...", 2048, false);
        input.setText(currentCsv != null ? currentCsv : "");
        input.setMinLines(2);
        ui.add(body, input, 8);

        if (presets != null && presets.length > 0) {
            MessengerSettingsUi.WrapFlowLayout flow = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
            for (final String p : presets) {
                Button chip = ui.pillChip("+ " + p, false);
                chip.setOnClickListener(v -> {
                    hapticTick(v);
                    String cur = input.getText().toString().trim();
                    if (cur.isEmpty()) {
                        input.setText(p);
                    } else if (!cur.toLowerCase(Locale.ROOT).contains(p.toLowerCase(Locale.ROOT))) {
                        input.setText(cur + ", " + p);
                    }
                });
                flow.addView(chip);
            }
            ui.add(body, flow, 8);
        }

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button clearBtn = ui.tonalButton(MessengerI18n.t("Xóa hết", "Clear"));
        clearBtn.setOnClickListener(v -> { hapticTick(v); input.setText(""); });
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Lưu lại", "Save"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            onSave.accept(input.getText().toString());
            Toast.makeText(activity, MessengerI18n.t("Đã lưu danh sách mục ẩn!", "Saved hidden menu items!"), Toast.LENGTH_SHORT).show();
            if (dlgRef[0] != null) dlgRef[0].dismiss();
        });
        actions.addView(clearBtn);
        actions.addView(cancel);
        actions.addView(save);

        dlgRef[0] = ui.createStyledDialog(activity, title, body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showCustomTabIconsDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ScrollView sv = new ScrollView(activity);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.modalScrollMaxHeight(activity)));
        final LinearLayout content = ui.column();
        sv.addView(content);

        final String[][] tabs = {
                {"chats", MessengerI18n.t("Tab Đoạn chat (chats)", "Chats tab")},
                {"stories", MessengerI18n.t("Tab Tin (stories)", "Stories tab")},
                {"people", MessengerI18n.t("Tab Danh bạ (people)", "People tab")},
                {"menu", MessengerI18n.t("Tab Menu (menu)", "Menu tab")},
                {"settings", MessengerI18n.t("Tab Cài đặt (settings)", "Settings tab")}
        };
        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            content.removeAllViews();
            ui.add(content, ui.text(MessengerI18n.t(
                    "Chọn tệp PNG (<= 512 KB) cho từng tab bằng trình chọn tệp Android (không cần root). Khởi động lại Messenger sau khi đổi.",
                    "Pick a PNG icon (<= 512 KB) per tab via Android SAF (100% non-root). Restart Messenger to apply."), 12.5f, ui.muted, false), 0);
            for (final String[] tab : tabs) {
                final String fileName = "zaxor-tab-" + tab[0] + ".png";
                boolean exists = MessengerSettingsActivity.hasCustomFile(activity, fileName);
                String label = tab[1] + (exists ? MessengerI18n.t(" [Đã cài]", " [Custom]") : "");
                ui.add(content, makeVaultItemRow(ui, label,
                        exists ? MessengerI18n.t("Xóa", "Reset") : MessengerI18n.t("Chọn PNG", "Pick PNG"),
                        () -> {
                            if (exists) {
                                MessengerSettingsActivity.deleteCustomFile(activity, fileName);
                                refresh[0].run();
                            } else {
                                MessengerSettingsActivity.requestSafImport(activity, "image/png", fileName, 512L * 1024, refresh[0]);
                            }
                        }), 6);
            }
        };
        refresh[0].run();

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        actions.addView(closeBtn);
        dlgRef[0] = ui.createStyledDialog(activity, MessengerI18n.t("Biểu tượng Tab tùy chỉnh", "Custom Tab PNG Icons"), sv, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showCustomChatSoundsDialog(final Activity activity, final MessengerSettingsUi ui) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ScrollView sv = new ScrollView(activity);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.modalScrollMaxHeight(activity)));
        final LinearLayout content = ui.column();
        sv.addView(content);

        final String[][] slots = {
                {"send", MessengerI18n.t("Âm thanh gửi tin (send)", "Send sound (send)")},
                {"sent", MessengerI18n.t("Âm thanh đã gửi (sent)", "Sent sound (sent)")},
                {"in_app_message", MessengerI18n.t("Tin đến trong app (in_app_message)", "In-app message sound")},
                {"new_message", MessengerI18n.t("Thông báo tin mới (new_message)", "New message sound")}
        };
        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            content.removeAllViews();
            ui.add(content, ui.text(MessengerI18n.t(
                    "Nhập tệp âm thanh (.ogg/.mp3/.m4a/.wav <= 2 MB) không cần root để thay âm thanh trong chat ngay lập tức.",
                    "Import an audio file (.ogg/.mp3/.m4a/.wav <= 2 MB) via non-root SAF to override chat sounds live."), 12.5f, ui.muted, false), 0);
            for (final String[] s : slots) {
                final String fileName = "zaxor-sound-" + s[0];
                boolean exists = MessengerSettingsActivity.hasCustomFile(activity, fileName);
                String label = s[1] + (exists ? MessengerI18n.t(" [Đã cài]", " [Custom]") : "");
                ui.add(content, makeVaultItemRow(ui, label,
                        exists ? MessengerI18n.t("Xóa", "Reset") : MessengerI18n.t("Chọn âm", "Pick Audio"),
                        () -> {
                            if (exists) {
                                MessengerSettingsActivity.deleteCustomFile(activity, fileName);
                                refresh[0].run();
                            } else {
                                MessengerSettingsActivity.requestSafImport(activity, "audio/*", fileName, 2L * 1024 * 1024, refresh[0]);
                            }
                        }), 6);
            }
        };
        refresh[0].run();

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        actions.addView(closeBtn);
        dlgRef[0] = ui.createStyledDialog(activity, MessengerI18n.t("Âm thanh đoạn chat tùy chỉnh", "Custom Chat Sounds"), sv, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showAddHiddenChatDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onAdded) {
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập mã đoạn chat (ThreadKey) hoặc chọn nhanh từ đoạn chat gần đây trong Nhật ký tin nhắn:",
                "Enter a ThreadKey or quick-pick from recent conversations in Message Log:"), 12.5f, ui.muted, false), 0);
        final EditText keyInput = ui.pillField("ONE_TO_ONE:123456:789012", 128, true);
        final EditText titleInput = ui.pillField(MessengerI18n.t("Tên hiển thị (tùy chọn)", "Display label (optional)"), 64, true);
        ui.add(body, keyInput, 8);
        ui.add(body, titleInput, 6);

        List<MessengerMessageLog.Entry> recent = MessengerMessageLog.snapshotNewestFirst("");
        java.util.LinkedHashSet<String> seenKeys = new java.util.LinkedHashSet<>();
        MessengerSettingsUi.WrapFlowLayout picks = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        for (MessengerMessageLog.Entry e : recent) {
            if (e.threadKey != null && !e.threadKey.isEmpty() && !"unknown".equals(e.threadKey) && seenKeys.add(e.threadKey)) {
                final String tk = e.threadKey;
                Button chip = ui.pillChip(tk.length() > 24 ? tk.substring(0, 24) + "…" : tk, false);
                chip.setOnClickListener(v -> { hapticTick(v); keyInput.setText(tk); });
                picks.addView(chip);
                if (seenKeys.size() >= 6) break;
            }
        }
        if (!seenKeys.isEmpty()) ui.add(body, picks, 8);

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

    private static void showAddSpecialContactDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onAdded) {
        LinearLayout body = ui.column();
        ui.add(body, ui.text(MessengerI18n.t(
                "Nhập Facebook User ID và tên người muốn theo dõi trực tuyến / đang gõ (và xuyên Chế độ Yên lặng):",
                "Enter Facebook User ID and display name to track online/typing activity (and bypass Quiet Mode):"), 12.5f, ui.muted, false), 0);
        final EditText idInput = ui.pillField("100001234567890", 64, true);
        final EditText nameInput = ui.pillField(MessengerI18n.t("Tên liên hệ", "Contact name"), 64, true);
        ui.add(body, idInput, 8);
        ui.add(body, nameInput, 6);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Theo dõi", "Track"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            String id = idInput.getText().toString().trim();
            String nm = nameInput.getText().toString().trim();
            if (id.isEmpty()) return;
            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SPECIAL_CONTACTS, true);
            if (!MessengerPrivacyAndContactsHelpers.isSpecialContactId(id)) {
                MessengerPrivacyAndContactsHelpers.toggleSpecialContact(id, nm.isEmpty() ? id : nm);
            }
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            if (onAdded != null) onAdded.run();
        });
        actions.addView(cancel);
        actions.addView(save);
        dlgRef[0] = ui.createStyledDialog(activity, MessengerI18n.t("Thêm Liên hệ đặc biệt", "Add Special Contact"), body, actions);
        showTrackedChildDialog(dlgRef[0]);
    }

    private static void showAddScheduledMessageDialog(final Activity activity, final MessengerSettingsUi ui, final Runnable onAdded) {
        ScrollView sv = new ScrollView(activity);
        LinearLayout body = ui.column();
        sv.addView(body);
        ui.add(body, ui.text(MessengerI18n.t(
                "Hẹn giờ tự gửi (qua RemoteInput nếu còn thông báo, hoặc tự sao chép + nhắc khi tới giờ):",
                "Schedule a message (dispatches via active RemoteInput notification, or copies & alerts at due time):"), 12.5f, ui.muted, false), 0);
        final EditText tkInput = ui.pillField(MessengerI18n.t("ThreadKey hoặc tên đoạn chat", "ThreadKey or chat label"), 128, true);
        final EditText textInput = ui.pillField(MessengerI18n.t("Nội dung tin nhắn...", "Message text..."), 1024, false);
        textInput.setMinLines(2);
        ui.add(body, tkInput, 8);
        ui.add(body, textInput, 6);

        final long[] targetMs = new long[]{System.currentTimeMillis() + 15L * 60_000L};
        final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.US);
        final TextView timeLabel = ui.text(MessengerI18n.t("Giờ gửi: ", "Send at: ") + fmt.format(new Date(targetMs[0])), 12.5f, ui.accent, true);
        ui.add(body, timeLabel, 8);

        MessengerSettingsUi.WrapFlowLayout quick = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        for (final int mins : new int[]{5, 15, 60}) {
            Button chip = ui.pillChip("+" + (mins < 60 ? mins + "m" : "1h"), false);
            chip.setOnClickListener(v -> {
                hapticTick(v);
                targetMs[0] = System.currentTimeMillis() + mins * 60_000L;
                timeLabel.setText(MessengerI18n.t("Giờ gửi: ", "Send at: ") + fmt.format(new Date(targetMs[0])));
            });
            quick.addView(chip);
        }
        Button pickTime = ui.pillChip(MessengerI18n.t("Chọn ngày/giờ", "Pick date/time"), false);
        pickTime.setOnClickListener(v -> {
            hapticTick(v);
            final Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(targetMs[0]);
            new DatePickerDialog(activity, (dp, y, m, d) -> {
                cal.set(Calendar.YEAR, y);
                cal.set(Calendar.MONTH, m);
                cal.set(Calendar.DAY_OF_MONTH, d);
                new TimePickerDialog(activity, (tp, h, min) -> {
                    cal.set(Calendar.HOUR_OF_DAY, h);
                    cal.set(Calendar.MINUTE, min);
                    cal.set(Calendar.SECOND, 0);
                    targetMs[0] = Math.max(System.currentTimeMillis() + 5000L, cal.getTimeInMillis());
                    timeLabel.setText(MessengerI18n.t("Giờ gửi: ", "Send at: ") + fmt.format(new Date(targetMs[0])));
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
        quick.addView(pickTime);
        ui.add(body, quick, 6);

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button cancel = ui.tonalButton(MessengerI18n.t("Hủy", "Cancel"));
        cancel.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        Button save = ui.primaryButton(MessengerI18n.t("Hẹn giờ", "Schedule"));
        save.setOnClickListener(v -> {
            hapticTick(v);
            String tk = tkInput.getText().toString().trim();
            String txt = textInput.getText().toString().trim();
            if (tk.isEmpty() || txt.isEmpty()) return;
            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SCHEDULED_MESSAGES, true);
            MessengerInboxAndChatHelpers.enqueueScheduledMessage(activity, tk, tk, txt, targetMs[0]);
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            if (onAdded != null) onAdded.run();
        });
        actions.addView(cancel);
        actions.addView(save);
        dlgRef[0] = ui.createStyledDialog(activity, MessengerI18n.t("Tạo tin nhắn hẹn giờ mới", "New Scheduled Message"), sv, actions);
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
            SimpleDateFormat fmt = new SimpleDateFormat("HH:mm dd/MM", Locale.US);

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

            ui.fullRule(content, 12);

            Map<String, String> special = MessengerPrivacyAndContactsHelpers.snapshotSpecialContacts();
            ui.add(content, ui.text(MessengerI18n.t("Liên hệ đặc biệt (", "Special Contacts (") + special.size() + ")", 13.5f, ui.accent, true), 10);
            if (special.isEmpty()) {
                ui.add(content, ui.text(MessengerI18n.t("Chưa theo dõi liên hệ đặc biệt nào.", "No tracked contacts."), 13f, ui.muted, false), 6);
            } else {
                for (final Map.Entry<String, String> e : special.entrySet()) {
                    ui.add(content, makeVaultItemRow(ui, e.getValue(),
                            MessengerI18n.t("Bỏ theo dõi", "Untrack"), () -> {
                                MessengerPrivacyAndContactsHelpers.toggleSpecialContact(e.getKey(), e.getValue());
                                refreshVault[0].run();
                            }), 6);
                }
            }
            Button addVipBtn = ui.tonalButton(MessengerI18n.t("+ Thêm Liên hệ đặc biệt", "+ Track Special Contact"));
            addVipBtn.setOnClickListener(v -> { hapticTick(v); showAddSpecialContactDialog(activity, ui, refreshVault[0]); });
            ui.add(content, addVipBtn, 6);

            List<String> events = MessengerPrivacyAndContactsHelpers.snapshotSpecialEvents();
            if (!events.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                int cap = Math.min(events.size(), 25);
                for (int i = 0; i < cap; i++) {
                    if (i > 0) sb.append('\n');
                    sb.append(events.get(i));
                }
                TextView evTv = ui.text(sb.toString(), 12.5f, ui.muted, false);
                evTv.setTextIsSelectable(true);
                ui.add(content, evTv, 6);
                Button clrEv = ui.tonalButton(MessengerI18n.t("Xóa nhật ký hoạt động liên hệ", "Clear Contact Activity Log"));
                clrEv.setOnClickListener(v -> {
                    hapticTick(v);
                    MessengerPrivacyAndContactsHelpers.clearSpecialEvents();
                    refreshVault[0].run();
                });
                ui.add(content, clrEv, 8);
            }

            ui.fullRule(content, 12);

            List<JSONObject> sched = MessengerInboxAndChatHelpers.listScheduledMessages();
            ui.add(content, ui.text(MessengerI18n.t("Tin nhắn hẹn giờ (", "Scheduled Messages (") + sched.size() + ")", 13.5f, ui.accent, true), 10);
            if (sched.isEmpty()) {
                ui.add(content, ui.text(MessengerI18n.t("Không có tin nhắn hẹn giờ nào đang chờ.", "No pending scheduled messages."), 13f, ui.muted, false), 6);
            } else {
                for (final JSONObject o : sched) {
                    final String sid = o.optString("id", "");
                    String line = "[" + fmt.format(new Date(o.optLong("sendAt"))) + "] "
                            + o.optString("chatName") + ": " + o.optString("text");
                    ui.add(content, makeVaultItemRow(ui, line,
                            MessengerI18n.t("Hủy", "Cancel"), () -> {
                                MessengerInboxAndChatHelpers.cancelScheduledMessage(activity, sid);
                                refreshVault[0].run();
                            }), 6);
                }
            }
            Button addSchedBtn = ui.tonalButton(MessengerI18n.t("+ Hẹn giờ gửi tin nhắn mới", "+ New Scheduled Message"));
            addSchedBtn.setOnClickListener(v -> { hapticTick(v); showAddScheduledMessageDialog(activity, ui, refreshVault[0]); });
            ui.add(content, addSchedBtn, 6);

            if (MessengerSettings.isApplied(MessengerPatchFeature.SEARCH_SAVED_MESSAGES)) {
                ui.fullRule(content, 12);
                Button localSearchBtn = ui.tonalButton(MessengerI18n.t(
                        "Mở tìm kiếm tin nhắn đã lưu cục bộ", "Open Offline Saved Message Search"));
                localSearchBtn.setOnClickListener(v -> {
                    hapticTick(v);
                    try { activity.startActivity(new Intent(activity, MessengerLocalSearchActivity.class)); } catch (Throwable ignored) {}
                });
                ui.add(content, localSearchBtn, 10);
            }
        };
        refreshVault[0].run();

        final Dialog[] dlgRef = new Dialog[1];
        MessengerSettingsUi.WrapFlowLayout actions = new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(8), ui.dp(8), true);
        Button closeBtn = ui.primaryButton(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setOnClickListener(v -> { hapticTick(v); if (dlgRef[0] != null) dlgRef[0].dismiss(); });
        actions.addView(closeBtn);

        dlgRef[0] = ui.createStyledDialog(activity,
                MessengerI18n.t("Kho quản lý Đoạn chat & Liên hệ", "Chats, Contacts & Schedule Vault"), sv, actions);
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

    /**
     * Token-aware, diacritic-insensitive feature search supporting underscore/hyphen normalization
     * and singular/plural English stems (e.g. "mark chat read locally" matches "Mark chats read locally when opened").
     */
    static boolean matchesFeatureSearch(MessengerPatchFeature f, String rawQuery) {
        if (f == null) return false;
        String normNeedle = normalizeSearchText(rawQuery);
        if (normNeedle.isEmpty()) return true;
        String hay = normalizeSearchText(
                f.titleVi + " " + f.titleEn + " " + f.descVi + " " + f.descEn + " " + f.id + " " + f.prefKey);
        if (hay.contains(normNeedle)) return true;
        String[] tokens = normNeedle.split("\\s+");
        int matched = 0;
        for (String tok : tokens) {
            if (tok.isEmpty()) continue;
            matched++;
            if (hay.contains(tok)) continue;
            boolean pluralOk = (tok.length() >= 4 && tok.endsWith("s") && hay.contains(tok.substring(0, tok.length() - 1)))
                    || (tok.length() >= 3 && hay.contains(tok + "s"));
            if (!pluralOk) return false;
        }
        return matched > 0;
    }

    private static String normalizeSearchText(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String folded = MessengerI18n.fold(raw);
        if (folded.isEmpty()) return "";
        return folded.replace('_', ' ').replace('-', ' ').trim();
    }

    private interface OnToggle {
        void onToggle(boolean checked);
    }
}
