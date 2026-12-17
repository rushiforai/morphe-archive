/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingRuntime.java

package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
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
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class BookingRuntime {

    private static final String SETTINGS_URI = "zaxor-booking://settings";
    private static final String SHORTCUT_ID = "zaxor_booking_settings";
    private static final String TAG_PILL = "zaxor_bk_floating_pill";
    private static final String TAG_INSPECT_CHIP = "zaxor_bk_property_inspect_chip";
    private static final String TAG_DIMMER = "zaxor_bk_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_bk_panic_veil";

    private static final List<String> PROMO_MARKERS = Arrays.asList(
            "sponsored", "promoted", "limited-time deal", "preferred partner");
    private static final List<String> SCARCITY_MARKERS = Arrays.asList(
            "only 1 room left", "only 2 rooms left", "only 3 rooms left",
            "people looking right now", "people viewing", "in high demand", "last chance to book");
    private static final List<String> CROSSSELL_MARKERS = Arrays.asList(
            "genius onboarding", "book an airport taxi", "rent a car for your trip", "flight + hotel");
    private static final List<String> SECRET_DEALS_MARKERS = Arrays.asList(
            "sign in for secret deals", "sign in, save money");
    private static final List<String> RECENTLY_VIEWED_MARKERS = Arrays.asList(
            "recently viewed", "continue your search");

    private static final List<String> PAYMENT_AND_AUTH_PROTECTED_TOKENS = Arrays.asList(
            "paynow", "payment", "stripe", "adyen", "cardinal", "challenge",
            "3ds", "checkout", "bookingstage", "captcha", "login", "signin",
            "oauth", "auth", "verification");

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;
    private static volatile int lastSanitizedClipboardHash = 0;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private static final class Api30Display {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private BookingRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        BookingSettings.init(app);
        installShortcut(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                BookingAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                BookingAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                maybeAutoSanitizeClipboard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("PropertyPageActivity")) {
                    BookingPropertyIntel.captureFromPropertyActivity(activity);
                    syncPropertyInspectChip(activity);
                }
                if (cls.contains("Settings") && !cls.contains("BookingSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (!isPaymentOrSecurityProtectedActivity(activity) && !(activity instanceof BookingSettingsActivity)) {
                    AuroraBackExitGuard.sync(activity, BookingHooks::shouldInterceptBackPress, "Booking.com");
                    if (cls.contains("HomeActivity") || cls.contains("Search") || cls.contains("Hotel") || cls.contains("PropertyPage")) {
                        syncFloatingPill(activity);
                        scheduleDeclutter(activity);
                    }
                } else if (cls.contains("BookingStageActivity")) {
                    AuroraBackExitGuard.sync(activity, BookingHooks::shouldInterceptBackPress, "Booking.com");
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                BookingAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean isPaymentOrSecurityProtectedActivity(Activity activity) {
        if (activity == null) return false;
        return isPaymentOrSecurityProtectedClassName(activity.getClass().getName());
    }

    public static boolean isPaymentOrSecurityProtectedClassName(String className) {
        if (className == null || className.isEmpty()) return false;
        String low = className.toLowerCase(Locale.US);
        for (String token : PAYMENT_AND_AUTH_PROTECTED_TOKENS) {
            if (low.contains(token)) return true;
        }
        return false;
    }

    public static boolean isTripConfirmationScreen(Activity activity) {
        if (activity == null) return false;
        String cls = activity.getClass().getName();
        return cls.contains("SingleTripActivity")
                || cls.contains("TripDetailOrchestratorActivity")
                || cls.contains("ItineraryMapActivity");
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !BookingSettings.isActive(BookingPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                BookingSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Booking" : "Press Back again to exit Booking",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof BookingSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            boolean tripVaultLock = isTripConfirmationScreen(activity)
                    && BookingSettings.isActive(BookingPatchFeature.OFFLINE_CONFIRMATION_VAULT);
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, BookingSettings.isActive(BookingPatchFeature.RECENTS_PRIVACY_VEIL) || tripVaultLock);
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, BookingAppLock.isLocked());
            if (BookingSettings.isActive(BookingPatchFeature.UNRESTRICTED_SCREENSHOTS)
                    && !isPaymentOrSecurityProtectedActivity(activity) && !BookingAppLock.isLocked()
                    && !tripVaultLock && !BookingSettings.isActive(BookingPatchFeature.RECENTS_PRIVACY_VEIL)) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }

            if (BookingSettings.isActive(BookingPatchFeature.FOLLOW_SYSTEM_THEME)) {
                try {
                    Class<?> appCompat = app.zaxor.aurora.AuroraReflectCache.findClass(
                            activity.getClassLoader(), "androidx.appcompat.app.AppCompatDelegate");
                    if (appCompat != null) {
                        app.zaxor.aurora.AuroraReflectCache.invokeStatic(
                                appCompat, "setDefaultNightMode", new Class<?>[]{int.class}, -1);
                    }
                } catch (Throwable ignored) {}
            }

            boolean tripCheckInAwake = isTripConfirmationScreen(activity)
                    && BookingSettings.isActive(BookingPatchFeature.CHECKIN_AWAKE_COPY_GUARD);
            if (BookingSettings.isActive(BookingPatchFeature.KEEP_SCREEN_AWAKE)
                    || tripCheckInAwake
                    || BookingTravelStudio.isReceptionBoostActive()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }

            if (!isPaymentOrSecurityProtectedActivity(activity)) {
                boolean isDark = (activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                if (BookingSettings.isActive(BookingPatchFeature.OLED_BLACK) && isDark) {
                    window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                    window.setStatusBarColor(Color.BLACK);
                    window.setNavigationBarColor(Color.BLACK);
                }
            }
            if (BookingSettings.isActive(BookingPatchFeature.REFRESH_120HZ)
                    || BookingSettings.isActive(BookingPatchFeature.DISABLE_MAP_SCROLL_LAG)) {
                requestHighestRefreshRate(activity, window);
            }
            if (!isPaymentOrSecurityProtectedActivity(activity)) {
                syncBedtimeDimmer(activity);
                syncFloatingPill(activity);
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? Api30Display.getDisplay(activity)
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

    private static void maybeAutoSanitizeClipboard(Context context) {
        if (context == null || !BookingSettings.isActive(BookingPatchFeature.INCOGNITO_CLIPBOARD)) return;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return;
            CharSequence textCs = clip.getItemAt(0).getText();
            if (textCs == null) return;
            String raw = textCs.toString();
            int rawHash = raw.hashCode();
            if (rawHash == lastSanitizedClipboardHash) return;
            if (!raw.toLowerCase(Locale.US).contains("booking.com") || raw.indexOf('?') < 0) {
                lastSanitizedClipboardHash = rawHash;
                return;
            }
            String cleaned = BookingLinkSanitizer.sanitizeTextPayload(raw);
            lastSanitizedClipboardHash = cleaned.hashCode();
            if (!raw.equals(cleaned)) {
                cm.setPrimaryClip(ClipData.newPlainText("Booking Clean Link", cleaned));
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!BookingSettings.isActive(BookingPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (BookingSettings.getDimmerAlpha() * 255) / 100;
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
        if (!BookingSettings.isFloatingPillEnabled()
                || !BookingSettings.isApplied(BookingPatchFeature.SETTINGS_HUB)
                || isPaymentOrSecurityProtectedActivity(activity)) {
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
        bg.setColor(0xFF003580);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> BookingSettingsDialog.show(activity));
        pill.setOnLongClickListener(v -> {
            if (BookingSettings.isApplied(BookingPatchFeature.TRAVEL_PRICE_TAXI_STUDIO)) {
                BookingTravelStudio.show(activity);
                return true;
            }
            return false;
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    public static void syncPropertyInspectChip(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_INSPECT_CHIP);
        boolean shouldShow = !BookingSettings.isSafeMode()
                && !isPaymentOrSecurityProtectedActivity(activity)
                && (BookingSettings.isActive(BookingPatchFeature.CROSSED_OUT_PRICE_AUDIT)
                || BookingSettings.isActive(BookingPatchFeature.MULTI_SITE_PRICE_COMPARE)
                || BookingSettings.isActive(BookingPatchFeature.LOCAL_PRICE_WATCH)
                || BookingSettings.isActive(BookingPatchFeature.HOTEL_DIRECT_CONTACT)
                || BookingSettings.isActive(BookingPatchFeature.REVIEW_TRUST_AUDIT));
        if (!shouldShow) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView chip = new TextView(activity);
        chip.setTag(TAG_INSPECT_CHIP);
        chip.setText(BookingSettings.isVietnamese() ? "🔍 Soi Giá" : "🔍 Audit");
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        float d = activity.getResources().getDisplayMetrics().density;
        chip.setPadding(Math.round(11 * d), Math.round(6 * d), Math.round(11 * d), Math.round(6 * d));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xDD003580);
        bg.setStroke(Math.round(1 * d), 0xAA006CE4);
        bg.setCornerRadius(999f);
        chip.setBackground(bg);
        chip.setOnClickListener(v -> {
            BookingPropertyIntel.captureFromPropertyActivity(activity);
            BookingPropertyIntel.showPropertyInspector(activity);
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        lp.bottomMargin = Math.round(92 * d);
        lp.rightMargin = Math.round(14 * d);
        root.addView(chip, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!BookingSettings.isApplied(BookingPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = BookingSettings.isVietnamese();
            int active = 0;
            for (BookingPatchFeature f : BookingPatchFeature.values()) {
                if (BookingSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Booking X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, BookingSettings.isSafeMode()),
                            "X0R",
                            0xFF003580,
                            0xFF006CE4,
                            BookingSettings.isSafeMode(),
                            () -> BookingSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static boolean isAnyDeclutterActive() {
        return BookingSettings.isActive(BookingPatchFeature.PROMO_DECLUTTER)
                || BookingSettings.isActive(BookingPatchFeature.URGENCY_DARKPATTERN_HIDER)
                || BookingSettings.isActive(BookingPatchFeature.GENIUS_CROSSSELL_DECLUTTER)
                || BookingSettings.isActive(BookingPatchFeature.PREFERRED_PARTNER_HIDER)
                || BookingSettings.isActive(BookingPatchFeature.HIDE_SECRET_DEALS_FOOTER)
                || BookingSettings.isActive(BookingPatchFeature.HIDE_RECENTLY_VIEWED_TRAIL);
    }

    private static void scheduleDeclutter(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (isPaymentOrSecurityProtectedActivity(activity) || !isAnyDeclutterActive()) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed() && !isPaymentOrSecurityProtectedActivity(activity)) {
                scanAndHideCards(decor);
            }
        }, 850L);
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        // Strictly never touch or traverse inside any WebView hierarchy (protects 3DS, Stripe, checkout, auth).
        if (v instanceof WebView) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && shouldFilterActiveRuntimeText(cs.toString())) {
                View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                if (!(target instanceof WebView)) {
                    target.setVisibility(View.GONE);
                }
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanAndHideCards(vg.getChildAt(i));
            }
        }
    }

    public static boolean shouldFilterActiveRuntimeText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        if ((BookingSettings.isActive(BookingPatchFeature.PROMO_DECLUTTER)
                || BookingSettings.isActive(BookingPatchFeature.PREFERRED_PARTNER_HIDER))
                && containsAny(lower, PROMO_MARKERS)) {
            return true;
        }
        if (BookingSettings.isActive(BookingPatchFeature.URGENCY_DARKPATTERN_HIDER)
                && containsAny(lower, SCARCITY_MARKERS)) {
            return true;
        }
        if (BookingSettings.isActive(BookingPatchFeature.GENIUS_CROSSSELL_DECLUTTER)
                && containsAny(lower, CROSSSELL_MARKERS)) {
            return true;
        }
        if (BookingSettings.isActive(BookingPatchFeature.HIDE_SECRET_DEALS_FOOTER)
                && containsAny(lower, SECRET_DEALS_MARKERS)) {
            return true;
        }
        return BookingSettings.isActive(BookingPatchFeature.HIDE_RECENTLY_VIEWED_TRAIL)
                && containsAny(lower, RECENTLY_VIEWED_MARKERS);
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        return containsAny(lower, PROMO_MARKERS) || containsAny(lower, SCARCITY_MARKERS);
    }

    private static boolean containsAny(String lower, List<String> markers) {
        for (String m : markers) {
            if (lower.equals(m) || lower.contains(m)) return true;
        }
        return false;
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!BookingSettings.isActive(BookingPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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
                    .setShortLabel("Booking X0R")
                    .setLongLabel(BookingSettings.isVietnamese() ? "Cài đặt Booking X0R" : "Booking X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
