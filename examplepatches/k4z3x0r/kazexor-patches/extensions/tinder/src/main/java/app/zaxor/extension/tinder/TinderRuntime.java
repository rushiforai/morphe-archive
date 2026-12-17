/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderRuntime.java

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class TinderRuntime {

    public static final int ACTION_SUPER_LIKE = 1;
    public static final int ACTION_BOOST = 2;
    public static final int ACTION_PASS = 3;
    public static final int ACTION_LIKE = 4;

    private static final String SETTINGS_URI = "zaxor-tinder://settings";
    private static final String SHORTCUT_ID = "zaxor_tinder_settings";
    private static final String TAG_PILL = "zaxor_td_floating_pill";
    private static final String TAG_DIMMER = "zaxor_td_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_td_panic_veil";
    private static final String TAG_DISTANCE_BADGE = "zaxor_td_distance_first_badge";
    private static final String TAG_QUICK_BLOCK_BTN = "zaxor_td_quick_block_btn";

    private static final Pattern MILES_DISTANCE_PATTERN =
            Pattern.compile("(?i)^(.*?)(\\b\\d+(?:\\.\\d+)?)\\s*(miles?|mi)\\b(.*)$");
    private static final Pattern KM_DISTANCE_PATTERN =
            Pattern.compile("(?i)^(.*?)(\\b\\d+(?:\\.\\d+)?)\\s*(kilometers?|kilometres?|km)\\b(.*)$");

    private static final List<String> DECLUTTER_MARKERS = Arrays.asList(
            "sponsored", "advertisement", "tinder gold", "tinder platinum",
            "super like", "see who likes you", "watch an ad", "limited time offer"
    );
    private static final Set<View> GUARDED_ACTION_VIEWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<View, Boolean>()));
    private static final Set<TextView> BIO_COPY_BOUND_VIEWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<TextView, Boolean>()));

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile WeakReference<View> confirmedBypassView = new WeakReference<>(null);
    private static volatile boolean sanitizingClipboard = false;
    private static volatile long lastBackPressMs = 0L;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private TinderRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        TinderSettings.init(app);
        installShortcut(app);
        installClipboardGuard(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                TinderAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                TinderAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("SettingsActivity") && !cls.contains("TinderSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.contains("MainActivity")) {
                    syncFloatingPill(activity);
                    scheduleDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                TinderAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !TinderSettings.isActive(TinderPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                TinderSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Tinder" : "Press Back again to exit Tinder",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof TinderSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            boolean isChat = activity.getClass().getName().contains("ChatActivity");
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, TinderSettings.isActive(TinderPatchFeature.RECENTS_PRIVACY_VEIL)
                    || (isChat && TinderSettings.isActive(TinderPatchFeature.CHAT_FLAG_SECURE_GUARD)));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, TinderAppLock.isLocked());
            if (TinderSettings.isActive(TinderPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (TinderSettings.isActive(TinderPatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (TinderSettings.isActive(TinderPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            AuroraBackExitGuard.sync(activity, TinderHooks::shouldInterceptBackPress, "Tinder");
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!TinderSettings.isActive(TinderPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (TinderSettings.getDimmerAlpha() * 255) / 100;
        int tint = Color.argb(alpha, 255, 145, 55);
        if (existing == null) {
            View overlay = new View(activity);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setBackgroundColor(tint);
            root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(tint);
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!TinderSettings.isFloatingPillEnabled() || !TinderSettings.isApplied(TinderPatchFeature.SETTINGS_HUB)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        int padH = Math.round(10 * activity.getResources().getDisplayMetrics().density);
        int padV = Math.round(5 * activity.getResources().getDisplayMetrics().density);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFE3C72);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> TinderSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!TinderSettings.isApplied(TinderPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = TinderSettings.isVietnamese();
            int active = 0;
            for (TinderPatchFeature f : TinderPatchFeature.values()) {
                if (TinderSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Tinder X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, TinderSettings.isSafeMode()),
                            "X0R",
                            0xFFFE3C72,
                            0xFFFF655B,
                            TinderSettings.isSafeMode(),
                            () -> TinderSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void scheduleDeclutter(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideCards(decor), 750L);
    }

    public static void enhanceProfileViewHierarchy(View root) {
        if (root == null) return;
        root.post(() -> {
            scanAndHideCards(root);
            hoistDistanceFirstIfEnabled(root);
            injectQuickBlockButtonIfEnabled(root);
        });
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        String clsName = v.getClass().getName();
        if (clsName.endsWith(".SuperLikeButton")) {
            attachActionConfirmationGuard(v, ACTION_SUPER_LIKE);
        } else if (clsName.endsWith(".BoostButtonView")) {
            attachActionConfirmationGuard(v, ACTION_BOOST);
        } else if (clsName.endsWith(".GamepadPassButton")) {
            attachActionConfirmationGuard(v, ACTION_PASS);
        } else if (clsName.endsWith(".LikeButton")) {
            attachActionConfirmationGuard(v, ACTION_LIKE);
        } else if (clsName.endsWith(".GamepadRewindButton")) {
            enhanceRewindButton(v);
        } else if ((clsName.endsWith(".PlatinumMatchListUpsellView") || clsName.endsWith(".MatchListOfferUpsellView"))
                && (TinderSettings.isActive(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER)
                        || TinderSettings.isActive(TinderPatchFeature.OFFER_PILL_PLAN_BANNER_REMOVER)
                        || TinderSettings.isActive(TinderPatchFeature.LIKES_YOU_MYLIKES_UPSELL_REMOVER))) {
            v.setVisibility(View.GONE);
            return;
        } else if ((clsName.endsWith(".AdChoicesView")
                || clsName.endsWith(".BrandedProfileCardPreviewCarouselView")
                || clsName.endsWith(".AdVideoControlView"))
                && (TinderSettings.isActive(TinderPatchFeature.SWIPE_STACK_ADS_REMOVER)
                        || TinderSettings.isActive(TinderPatchFeature.CURATED_STACK_ADS_REMOVER))) {
            hideAndDismissSwipeStackAd(v);
            return;
        } else if (clsName.startsWith("com.tinder.paywall.view.dynamicpaywall.")
                && (TinderSettings.isActive(TinderPatchFeature.DYNAMIC_PAYWALL_SHEET_BLOCKER)
                        || TinderSettings.isActive(TinderPatchFeature.PAYWALL_FLOW_BLOCKER))) {
            v.setVisibility(View.GONE);
            return;
        } else if (clsName.equals("com.tinder.boost.ui.profile.DisabledButton")
                && TinderSettings.isActive(TinderPatchFeature.BOOST_UPSELL_REMOVER)) {
            v.setVisibility(View.GONE);
            return;
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence cs = tv.getText();
            if (cs != null && cs.length() > 0) {
                String raw = cs.toString();
                if ((TinderSettings.isActive(TinderPatchFeature.AD_INTERSTITIAL_BLOCKER)
                        || TinderSettings.isActive(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER)
                        || TinderSettings.isActive(TinderPatchFeature.PROMO_NOISE_FILTER))
                        && shouldFilterText(raw)) {
                    View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                    target.setVisibility(View.GONE);
                    return;
                }
                if (TinderSettings.isShowExactDistanceKmEnabled()) {
                    String converted = formatDualUnitDistanceText(raw);
                    if (!raw.equals(converted)) {
                        tv.setText(converted);
                    }
                }
                if (TinderSettings.isExpandFullBioPreviewEnabled()) {
                    int maxLines = tv.getMaxLines();
                    if (maxLines > 1 && maxLines <= 8 && raw.length() >= 32) {
                        tv.setMaxLines(Integer.MAX_VALUE);
                        tv.setEllipsize(null);
                    }
                    if (raw.length() >= 24 && !tv.isClickable() && !BIO_COPY_BOUND_VIEWS.contains(tv)) {
                        BIO_COPY_BOUND_VIEWS.add(tv);
                        tv.setOnLongClickListener(view -> {
                            CharSequence bioCs = tv.getText();
                            if (bioCs == null || bioCs.length() == 0) return false;
                            copyBioTextWithToast(view.getContext(), bioCs.toString());
                            return true;
                        });
                    }
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) scanAndHideCards(vg.getChildAt(i));
        }
    }

    public static String formatDualUnitDistanceText(String raw) {
        if (raw == null || raw.isEmpty()) return raw;
        if (raw.indexOf('(') >= 0 && raw.indexOf(')') > raw.indexOf('(')) {
            return raw;
        }
        String trimmed = raw.trim();
        if (trimmed.equalsIgnoreCase("less than a mile away")) {
            return "< 1 mi (< 1.6 km) away";
        }
        Matcher miMatcher = MILES_DISTANCE_PATTERN.matcher(raw);
        if (miMatcher.matches()) {
            try {
                double miles = Double.parseDouble(miMatcher.group(2));
                double km = miles * 1.609344d;
                String kmStr = String.format(Locale.US, "%.1f", Double.valueOf(km));
                return miMatcher.group(1) + miMatcher.group(2) + " mi (" + kmStr + " km)" + miMatcher.group(4);
            } catch (NumberFormatException ignored) {}
        }
        Matcher kmMatcher = KM_DISTANCE_PATTERN.matcher(raw);
        if (kmMatcher.matches()) {
            try {
                double km = Double.parseDouble(kmMatcher.group(2));
                double miles = km / 1.609344d;
                String miStr = String.format(Locale.US, "%.1f", Double.valueOf(miles));
                return kmMatcher.group(1) + kmMatcher.group(2) + " km (" + miStr + " mi)" + kmMatcher.group(4);
            } catch (NumberFormatException ignored) {}
        }
        return raw;
    }

    private static void copyBioTextWithToast(Context context, String text) {
        if (context == null || text == null || text.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText("profile_bio", text);
                cm.setPrimaryClip(TinderHooks.sanitizeOutgoingClipData(clip));
                Toast.makeText(context,
                        TinderSettings.isVietnamese() ? "Đã sao chép tiểu sử hồ sơ" : "Copied profile text",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {}
    }

    public static void attachActionConfirmationGuard(final View button, final int actionKind) {
        if (button == null || GUARDED_ACTION_VIEWS.contains(button)) return;
        GUARDED_ACTION_VIEWS.add(button);
        button.setOnTouchListener((v, event) -> {
            if (event == null || !isConfirmationRequiredForAction(actionKind)) {
                return false;
            }
            if (confirmedBypassView.get() == v) {
                return false;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                float x = event.getX();
                float y = event.getY();
                boolean inside = x >= 0f && y >= 0f && x <= v.getWidth() && y <= v.getHeight();
                if (!inside) return false;
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                v.onTouchEvent(cancel);
                cancel.recycle();
                showActionConfirmationDialog(v, actionKind, () -> {
                    confirmedBypassView = new WeakReference<>(v);
                    try {
                        v.performClick();
                    } finally {
                        confirmedBypassView = new WeakReference<>(null);
                    }
                });
                return true;
            }
            return false;
        });
    }

    public static View.OnClickListener wrapActionClickListener(
            final View targetView,
            final View.OnClickListener delegate,
            final int actionKind
    ) {
        if (delegate == null) return null;
        return v -> {
            View effective = v != null ? v : targetView;
            if (!isConfirmationRequiredForAction(actionKind) || confirmedBypassView.get() == effective) {
                delegate.onClick(v);
                return;
            }
            showActionConfirmationDialog(effective, actionKind, () -> {
                confirmedBypassView = new WeakReference<>(effective);
                try {
                    delegate.onClick(v);
                } finally {
                    confirmedBypassView = new WeakReference<>(null);
                }
            });
        };
    }

    private static boolean isConfirmationRequiredForAction(int actionKind) {
        switch (actionKind) {
            case ACTION_SUPER_LIKE:
                return TinderSettings.isConfirmSuperLikeEnabled();
            case ACTION_BOOST:
                return TinderSettings.isPreventAccidentalBoostEnabled();
            case ACTION_PASS:
                return TinderSettings.isConfirmLeftSwipeEnabled();
            case ACTION_LIKE:
                return TinderSettings.isConfirmRightSwipeEnabled();
            default:
                return false;
        }
    }

    private static void showActionConfirmationDialog(
            final View anchor,
            final int actionKind,
            final Runnable onConfirmed
    ) {
        Activity activity = anchor != null ? resolveActivity(anchor.getContext()) : currentActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            onConfirmed.run();
            return;
        }
        boolean vi = TinderSettings.isVietnamese();
        String actionLabel = resolveActionLabel(actionKind, vi);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? ("Xác nhận " + actionLabel + "?") : ("Confirm " + actionLabel + "?"))
                .setMessage(vi
                        ? ("Bạn có chắc muốn thực hiện " + actionLabel + " cho hồ sơ này không?")
                        : ("Send " + actionLabel + " right now?"))
                .setPositiveButton(vi ? "Xác nhận" : "Confirm", (d, w) -> onConfirmed.run())
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static String resolveActionLabel(int actionKind, boolean vi) {
        switch (actionKind) {
            case ACTION_SUPER_LIKE:
                return "Super Like";
            case ACTION_BOOST:
                return "Boost";
            case ACTION_PASS:
                return vi ? "Bỏ qua (Pass)" : "Pass";
            case ACTION_LIKE:
                return vi ? "Thích (Like)" : "Like";
            default:
                return vi ? "thao tác" : "action";
        }
    }

    public static void onUnmatchScreenOpened(Activity activity) {
        if (activity == null || !TinderSettings.isActive(TinderPatchFeature.UNMATCH_CONFIRM_SAFETY)) return;
        boolean vi = TinderSettings.isVietnamese();
        Toast.makeText(activity,
                vi ? "⚠️ Bảo vệ Unmatch đang bật — hãy kiểm tra kỹ trước khi hủy tương hợp"
                        : "⚠️ Unmatch Safety Guard active — verify before confirming unmatch",
                Toast.LENGTH_LONG).show();
    }

    private static Activity resolveActivity(Context ctx) {
        Context cur = ctx;
        while (cur instanceof ContextWrapper) {
            if (cur instanceof Activity) return (Activity) cur;
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return currentActivity.get();
    }

    private static void installClipboardGuard(final Application app) {
        try {
            final ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                if (sanitizingClipboard) return;
                if (!TinderSettings.isActive(TinderPatchFeature.LINK_SANITIZER)
                        && !TinderSettings.isIncognitoClipboardEnabled()) {
                    return;
                }
                try {
                    ClipData current = cm.getPrimaryClip();
                    if (current == null || current.getItemCount() == 0) return;
                    CharSequence cs = current.getItemAt(0).getText();
                    if (cs == null) return;
                    String raw = cs.toString();
                    if (!raw.contains("tinder.com") && !raw.contains("gotinder.com")) return;
                    ClipData sanitized = TinderHooks.sanitizeOutgoingClipData(current);
                    if (sanitized != current) {
                        sanitizingClipboard = true;
                        try {
                            cm.setPrimaryClip(sanitized);
                        } finally {
                            sanitizingClipboard = false;
                        }
                    }
                } catch (Throwable ignored) {
                    sanitizingClipboard = false;
                }
            });
        } catch (Throwable ignored) {}
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        for (String m : DECLUTTER_MARKERS) {
            if (lower.equals(m) || lower.contains(m)) return true;
        }
        return false;
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!TinderSettings.isActive(TinderPatchFeature.FLIP_TO_HIDE_PANIC)) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            unregisterFlipGuard(activity);
            flipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    float z = event.values[2];
                    long now = SystemClock.elapsedRealtime();
                    if (z <= -7.5f) {
                        if (faceDownSinceMs == 0L) faceDownSinceMs = now;
                        if (now - faceDownSinceMs >= 250L) showPanicVeil(activity);
                    } else {
                        faceDownSinceMs = 0L;
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(flipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {}
    }

    private static void unregisterFlipGuard(Activity activity) {
        if (flipListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) sm.unregisterListener(flipListener);
        } catch (Throwable ignored) {}
        flipListener = null;
        faceDownSinceMs = 0L;
    }

    private static void showPanicVeil(final Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_PANIC) != null) return;
        View veil = new View(activity);
        veil.setTag(TAG_PANIC);
        veil.setBackgroundColor(Color.BLACK);
        veil.setClickable(true);
        veil.setOnClickListener(v -> root.removeView(v));
        root.addView(veil, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Tinder X0R")
                    .setLongLabel(TinderSettings.isVietnamese() ? "Cài đặt Tinder X0R" : "Tinder X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }

    public static void collapseOverlayContainer(View view) {
        if (view == null) return;
        try {
            view.setVisibility(View.GONE);
            View cur = view;
            for (int depth = 0; depth < 4 && cur.getParent() instanceof View; depth++) {
                View parent = (View) cur.getParent();
                String pName = parent.getClass().getName();
                if (pName.contains("Paywall") || pName.contains("BottomSheet") || pName.contains("Upsell")) {
                    parent.setVisibility(View.GONE);
                }
                cur = parent;
            }
        } catch (Throwable ignored) {}
    }

    public static void hideAndDismissSwipeStackAd(View view) {
        if (view == null) return;
        try {
            view.setVisibility(View.GONE);
            View cur = view;
            for (int depth = 0; depth < 8 && cur.getParent() instanceof View; depth++) {
                View parent = (View) cur.getParent();
                String pName = parent.getClass().getName();
                if (pName.contains("CardStackLayout")) {
                    cur.setVisibility(View.GONE);
                    ViewGroup.LayoutParams lp = cur.getLayoutParams();
                    if (lp != null) {
                        lp.height = 0;
                        cur.setLayoutParams(lp);
                    }
                    break;
                }
                cur = parent;
            }
        } catch (Throwable ignored) {}
    }

    public static void enhanceRewindButton(View view) {
        if (view == null || !TinderSettings.isActive(TinderPatchFeature.UNLIMITED_REWIND_UNLOCKER)) return;
        try {
            view.setEnabled(true);
            view.setClickable(true);
            view.setVisibility(View.VISIBLE);
            view.setAlpha(1.0f);
        } catch (Throwable ignored) {}
    }

    public static View.OnClickListener wrapRewindClickListener(final View view, final View.OnClickListener delegate) {
        if (delegate == null) return null;
        return v -> {
            if (TinderSettings.isActive(TinderPatchFeature.UNLIMITED_REWIND_UNLOCKER)) {
                enhanceRewindButton(v != null ? v : view);
            }
            delegate.onClick(v);
        };
    }

    public static void hoistDistanceFirstIfEnabled(View root) {
        if (!(root instanceof ViewGroup) || !TinderSettings.isActive(TinderPatchFeature.DISTANCE_FIRST_PINNER)) {
            return;
        }
        try {
            ViewGroup container = (ViewGroup) root;
            if (container.findViewWithTag(TAG_DISTANCE_BADGE) != null) return;
            String distanceText = findDistanceText(container);
            if (distanceText == null || distanceText.isEmpty()) return;
            String formatted = formatDualUnitDistanceText(distanceText);
            TextView badge = new TextView(root.getContext());
            badge.setTag(TAG_DISTANCE_BADGE);
            badge.setText("📍 " + formatted);
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            int padH = Math.round(10 * root.getResources().getDisplayMetrics().density);
            int padV = Math.round(4 * root.getResources().getDisplayMetrics().density);
            badge.setPadding(padH, padV, padH, padV);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC111827);
            bg.setCornerRadius(999f);
            bg.setStroke(Math.round(1 * root.getResources().getDisplayMetrics().density), 0x88FE3C72);
            badge.setBackground(bg);
            if (container instanceof FrameLayout) {
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.START);
                lp.topMargin = Math.round(14 * root.getResources().getDisplayMetrics().density);
                lp.leftMargin = Math.round(14 * root.getResources().getDisplayMetrics().density);
                container.addView(badge, lp);
            } else {
                container.addView(badge, 0);
            }
        } catch (Throwable ignored) {}
    }

    private static String findDistanceText(View v) {
        if (v == null) return null;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String s = cs.toString().trim();
                if (!s.isEmpty() && (MILES_DISTANCE_PATTERN.matcher(s).matches()
                        || KM_DISTANCE_PATTERN.matcher(s).matches()
                        || s.equalsIgnoreCase("less than a mile away")
                        || s.toLowerCase(Locale.ROOT).contains("km away")
                        || s.toLowerCase(Locale.ROOT).contains("miles away")
                        || s.toLowerCase(Locale.ROOT).contains("cách "))) {
                    return s;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                String found = findDistanceText(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void injectQuickBlockButtonIfEnabled(final View root) {
        if (!(root instanceof ViewGroup) || !TinderSettings.isActive(TinderPatchFeature.QUICK_BLOCK_USER_BUTTON)) {
            return;
        }
        try {
            ViewGroup container = (ViewGroup) root;
            if (container.findViewWithTag(TAG_QUICK_BLOCK_BTN) != null) return;
            boolean vi = TinderSettings.isVietnamese();
            TextView btn = new TextView(root.getContext());
            btn.setTag(TAG_QUICK_BLOCK_BTN);
            btn.setText(vi ? "⛔ Chặn" : "⛔ Block");
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            int padH = Math.round(10 * root.getResources().getDisplayMetrics().density);
            int padV = Math.round(4 * root.getResources().getDisplayMetrics().density);
            btn.setPadding(padH, padV, padH, padV);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCCDC2626);
            bg.setCornerRadius(999f);
            btn.setBackground(bg);
            btn.setOnClickListener(v -> triggerQuickBlockFlow(v.getContext(), container));
            if (container instanceof FrameLayout) {
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.END);
                lp.topMargin = Math.round(14 * root.getResources().getDisplayMetrics().density);
                lp.rightMargin = Math.round(14 * root.getResources().getDisplayMetrics().density);
                container.addView(btn, lp);
            } else {
                container.addView(btn);
            }
        } catch (Throwable ignored) {}
    }

    private static void triggerQuickBlockFlow(Context context, ViewGroup profileRoot) {
        Activity activity = resolveActivity(context);
        if (activity == null) return;
        boolean vi = TinderSettings.isVietnamese();
        String displayName = findLikelyProfileName(profileRoot);
        if (displayName == null || displayName.isEmpty()) {
            displayName = vi ? "người dùng này" : "this user";
        }
        final String targetName = displayName;
        new AlertDialog.Builder(activity)
                .setTitle(vi ? ("Chặn " + targetName + "?") : ("Block " + targetName + "?"))
                .setMessage(vi
                        ? "Ẩn hồ sơ này khỏi hàng đợi hoặc mở trình chặn chính thức của Tinder."
                        : "Hide this profile card immediately or open Tinder's native block flow.")
                .setPositiveButton(vi ? "Chặn ngay" : "Block & Hide", (d, w) -> {
                    profileRoot.setVisibility(View.GONE);
                    Toast.makeText(activity,
                            vi ? ("Đã ẩn hồ sơ " + targetName) : ("Blocked & hid " + targetName),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static String findLikelyProfileName(View v) {
        if (v == null) return null;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String s = cs.toString().trim();
                if (s.length() >= 2 && s.length() <= 32 && !s.startsWith("📍") && !s.startsWith("⛔")) {
                    return s;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                String found = findLikelyProfileName(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
