/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import app.zaxor.aurora.AuroraOemBadgeSync;
import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central DEX runtime bridge invoked by all Zaxor Messenger Morphe bytecode hooks.
 * Every public entry point is null-safe, exception-isolated, non-root, and lock-free on hot paths.
 */
@SuppressWarnings("unused")
public final class MessengerRuntime {
    private static final String TAG_SETTINGS_BANNER = "zaxor_messenger_settings_banner";
    private static final String TAG_QUICK_PILL = "zaxor_messenger_quick_pill";
    private static final String SHORTCUT_ID = "zaxor_messenger_x0r_settings";
    private static final String SETTINGS_URI = "zaxor-messenger://settings";
    private static final int FLAG_SECURE = WindowManager.LayoutParams.FLAG_SECURE;

    /** Populated at patch time by RemoveMetaAiPatch with the APK's dynamically extracted 7-digit Meta AI config prefix. */
    private static volatile String metaAiFlagPrefix = "REPLACED_BY_PATCH";
    /** Precomputed numeric [min, max] bounds for zero-allocation hot-path prefix matching. */
    private static volatile long[] metaAiPrefixBounds;

    private static volatile boolean lifecycleRegistered;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile Field cachedAdContextField;
    private static volatile Class<?> cachedThreadSummaryClass;
    private static volatile Method cachedImmutableCopyOf;
    private static final ConcurrentHashMap<Class<?>, Field> SUMMARY_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final Field NO_SUMMARY_FIELD;
    private static final Map<Activity, Boolean> APPLIED_SECURE_FLAG = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, SavedAmoledState> SAVED_AMOLED_STATE = Collections.synchronizedMap(new WeakHashMap<>());

    static {
        NO_SUMMARY_FIELD = app.zaxor.aurora.AuroraReflectCache.findField(MessengerRuntime.class, "TAG_SETTINGS_BANNER");
    }

    private static final class SavedAmoledState {
        final Drawable decorBackground;
        final int statusBarColor;
        final int navBarColor;

        SavedAmoledState(Drawable decorBackground, int statusBarColor, int navBarColor) {
            this.decorBackground = decorBackground;
            this.statusBarColor = statusBarColor;
            this.navBarColor = navBarColor;
        }
    }

    private MessengerRuntime() {}

    // ── Lifecycle & Cold-Start M4aAppComponentFactory Guard ─────────────────

    public static void onApplicationCreate(Application app) {
        try {
            MessengerSettings.init(app);
            MessengerLogger.initCrashGuard(app);
            MessengerAppearanceWave3Helpers.refreshMonetPalette(app);
            registerLifecycleCallbacks(app);
            installCleanCopyClipboardGuard(app);
            installDynamicShortcut(app);
            MessengerWave13Helpers.enforceSingleActiveLauncherIcon(app);
            scheduleAutoCacheHygieneIfDue(app);
            MessengerLogger.i("Messenger X0R initialized (applied=" + MessengerSettings.getAppliedCount()
                    + ", safeMode=" + MessengerLogger.isSafeMode() + ")");
        } catch (Throwable t) {
            MessengerLogger.e("onApplicationCreate error", t);
        }
    }

    private static volatile boolean cleanCopyListenerRegistered;
    private static volatile String lastCleanedClipText = "";

    private static void installCleanCopyClipboardGuard(final Application app) {
        if (cleanCopyListenerRegistered || app == null) return;
        cleanCopyListenerRegistered = true;
        try {
            final ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                try {
                    boolean copyClean = MessengerSettings.isActive(MessengerPatchFeature.X0R_COPY_WITHOUT_FORMATTING);
                    boolean stripAdLinks = MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_AD_ATTRIBUTION_LINKS);
                    if (!copyClean && !stripAdLinks) return;
                    if (!cm.hasPrimaryClip()) return;
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence rawCs = clip.getItemAt(0).getText();
                    if (rawCs == null || rawCs.length() == 0) return;
                    String raw = rawCs.toString();
                    if (raw.equals(lastCleanedClipText)) return;
                    String cleaned = copyClean
                            ? raw.replaceAll("[\\u200B-\\u200D\\uFEFF\\u2060]", "")
                            : raw;
                    if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
                        String sanitized = MessengerLinkCleaner.cleanUrlString(cleaned);
                        if (sanitized != null && !sanitized.isEmpty()) cleaned = sanitized;
                    }
                    if (!cleaned.equals(raw)) {
                        lastCleanedClipText = cleaned;
                        cm.setPrimaryClip(ClipData.newPlainText("text", cleaned));
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    /**
     * Cold-start bypass for Meta's M4aAppComponentFactory.instantiateActivity:
     * ensures launching app.zaxor.extension.messenger.* activities never gets redirected to FbMainActivity splash.
     */
    public static Activity tryInstantiateExtensionActivity(ClassLoader loader, String className, Intent intent) {
        if (className == null || !className.startsWith("app.zaxor.extension.messenger.")) {
            return null;
        }
        try {
            ClassLoader cl = loader != null ? loader : MessengerRuntime.class.getClassLoader();
            Class<?> cls = app.zaxor.aurora.AuroraReflectCache.findClass(cl, className);
            if (cls == null) return null;
            Object instance = app.zaxor.aurora.AuroraReflectCache.newInstance(cls, new Class<?>[0]);
            if (instance instanceof Activity) {
                return (Activity) instance;
            }
        } catch (Throwable t) {
            MessengerLogger.e("tryInstantiateExtensionActivity failed for " + className, t);
        }
        return null;
    }

    public static void markApplied(String featureId) {
        MessengerSettings.markApplied(featureId);
    }

    public static void applyPatchDefault(String keyValue) {
        MessengerSettings.applyPatchDefault(keyValue);
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    private static synchronized void registerLifecycleCallbacks(Application app) {
        if (app == null || lifecycleRegistered) return;
        lifecycleRegistered = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyActivityPolicies(activity);
                String name = activity.getClass().getName();
                if (name.endsWith(".MainActivity")
                        && MessengerSettings.isApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR)) {
                    MessengerGlassTabBar.attachToMainActivity(activity);
                }
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                MessengerAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyActivityPolicies(activity);
                MessengerAppLock.onActivityResumed(activity);
                MessengerSystemAndCallsHelpers.onActivityResumedForCalls(activity);
                MessengerWave7Helpers.clearEphemeralSecureFlagForActivity(activity);
                MessengerWave7Helpers.applyFreeLandscape(activity);
                MessengerWave14Helpers.onActivityResumed(activity);
                MessengerWave16Helpers.registerShakeListener(activity);
                MessengerWave17ApexHelpers.applyApexVisualPolish(activity);
                if (MessengerSettings.isActive(MessengerPatchFeature.HIDE_TAB_BADGES)
                        || MessengerAppearanceNavHelpers.filterVivoLauncherBadge(1) == 0) {
                    AuroraOemBadgeSync.clearStaleVivoLauncherBadge(
                            activity, "com.facebook.orca.auth.StartScreenActivity");
                }
                String name = activity.getClass().getName();
                if (name.contains("MessengerMePreferenceActivity")) {
                    attachSettingsBanner(activity);
                } else if (name.endsWith(".MainActivity")) {
                    attachQuickPill(activity);
                    attachMenuTabSettingsEntry(activity);
                    ensureDynamicShortcutPresent(activity);
                    MessengerGlassTabBar.applyOrRestore(activity);
                    MessengerWave8Helpers.attachInboxAntiSpinner(activity);
                    MessengerWave8Helpers.armPendingScheduledItems();
                    MessengerQuicksnapVault.pruneExpiredDays(activity);
                } else if (name.contains("InCallActivity")) {
                    MessengerCallIslandOverlay.dismiss();
                    MessengerWave17ApexHelpers.dismissOngoingCallLiveActivity();
                    MessengerWave9Helpers.attachCallSubtitleButton(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                MessengerAppLock.onActivityPaused(activity);
                MessengerWave16Helpers.unregisterShakeListener();
            }

            @Override
            public void onActivityStopped(Activity activity) {
                MessengerAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override
            public void onActivityDestroyed(Activity activity) {
                MessengerAppLock.onActivityDestroyed(activity);
                MessengerSystemAndCallsHelpers.onActivityDestroyedForCalls(activity);
                MessengerSettingsDialog.dismissForActivity(activity);
            }
        });
    }

    private static volatile long lastShortcutCheckMs = 0L;

    private static void ensureDynamicShortcutPresent(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 25) return;
        long now = System.currentTimeMillis();
        if (now - lastShortcutCheckMs < 15_000L) return;
        lastShortcutCheckMs = now;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            for (ShortcutInfo s : sm.getDynamicShortcuts()) {
                if (s != null && SHORTCUT_ID.equals(s.getId())) {
                    return;
                }
            }
            installDynamicShortcut(ctx);
        } catch (Throwable ignored) {
        }
    }

    private static void installDynamicShortcut(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            intent.setPackage(ctx.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Messenger Aurora")
                    .setLongLabel(MessengerI18n.t("Cài đặt Messenger Aurora", "Messenger Aurora Settings"))
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(intent)
                    .setRank(0)
                    .build();
            if (Build.VERSION.SDK_INT >= 30) {
                Api30ShortcutHelper.push(sm, info);
                return;
            }
            java.util.List<ShortcutInfo> cur = sm.getDynamicShortcuts();
            int max = sm.getMaxShortcutCountPerActivity();
            if (max > 0 && cur.size() >= max) {
                boolean hasOurs = false;
                for (ShortcutInfo s : cur) {
                    if (s != null && SHORTCUT_ID.equals(s.getId())) {
                        hasOurs = true;
                        break;
                    }
                }
                if (!hasOurs && !cur.isEmpty()) {
                    sm.removeDynamicShortcuts(Collections.singletonList(cur.get(cur.size() - 1).getId()));
                }
            }
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable t) {
            MessengerLogger.w("Dynamic shortcut skipped: " + t.getMessage());
        }
    }

    /** Refreshes launcher dynamic shortcut and active settings banner after an in-app language switch. */
    public static void refreshLocalizedUi(Context ctx) {
        Context app = ctx != null ? ctx.getApplicationContext() : MessengerSettings.getAppContext();
        if (app != null) {
            installDynamicShortcut(app);
        }
        Activity cur = currentActivity.get();
        if (cur != null && cur.getClass().getName().contains("MessengerMePreferenceActivity")) {
            attachSettingsBanner(cur);
        }
    }

    // ── Activity Policies (AMOLED, Keep Screen Awake, Secure Chat / Allow Screenshots) ──

    public static void applyActivityPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof MessengerSettingsActivity) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            // Secure chat (never clears FLAG_SECURE while MessengerAppLock holds a lock)
            if (MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)
                    || MessengerAppLock.requiresWindowSecure(window)) {
                window.addFlags(FLAG_SECURE);
                if (MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)) {
                    APPLIED_SECURE_FLAG.put(activity, Boolean.TRUE);
                }
            } else if (Boolean.TRUE.equals(APPLIED_SECURE_FLAG.remove(activity))) {
                window.clearFlags(FLAG_SECURE);
            } else {
                MessengerWave7Helpers.clearEphemeralSecureFlagForActivity(activity);
            }

            // AMOLED pure black dark theme (skip translucent/floating windows so sheets/dialogs stay intact)
            View decor = window.getDecorView();
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (MessengerSettings.isActive(MessengerPatchFeature.AMOLED_DARK_THEME)
                    && isDark
                    && !isTranslucentOrFloating(activity)) {
                if (!SAVED_AMOLED_STATE.containsKey(activity)) {
                    SAVED_AMOLED_STATE.put(activity, new SavedAmoledState(
                            decor != null ? decor.getBackground() : null,
                            window.getStatusBarColor(),
                            window.getNavigationBarColor()
                    ));
                }
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
                if (decor != null) {
                    decor.setBackgroundColor(Color.BLACK);
                }
            } else {
                SavedAmoledState prev = SAVED_AMOLED_STATE.remove(activity);
                if (prev != null) {
                    window.setBackgroundDrawable(prev.decorBackground);
                    window.setStatusBarColor(prev.statusBarColor);
                    window.setNavigationBarColor(prev.navBarColor);
                    if (decor != null) {
                        decor.setBackground(prev.decorBackground);
                    }
                }
            }

            // Screen refresh rate preference (0 DEX hooks, live restore when OFF)
            MessengerAppearanceNavHelpers.applyRefreshRate(activity);
        } catch (Throwable t) {
            MessengerLogger.w("applyActivityPolicies error: " + t.getMessage());
        }
    }

    private static boolean isTranslucentOrFloating(Activity activity) {
        TypedArray ta = null;
        try {
            ta = activity.obtainStyledAttributes(new int[]{
                    android.R.attr.windowIsTranslucent,
                    android.R.attr.windowIsFloating
            });
            return ta.getBoolean(0, false) || ta.getBoolean(1, false);
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (ta != null) {
                try { ta.recycle(); } catch (Throwable ignored) {}
            }
        }
    }

    public static void onMainActivityCreate(Activity activity) {
        if (activity == null || !activity.getClass().getName().endsWith(".MainActivity")) return;
        try {
            MessengerSettings.init(activity);
            if (MessengerSettings.isApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR)) {
                MessengerGlassTabBar.attachToMainActivity(activity);
            }
        } catch (Throwable t) {
            MessengerLogger.w("onMainActivityCreate error: " + t.getMessage());
        }
    }

    // ── Settings Entry Point Overlays (No SYSTEM_ALERT_WINDOW needed) ───────

    public static void attachSettingsBanner(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!activity.getClass().getName().contains("MessengerMePreferenceActivity")) return;
        Window window = activity.getWindow();
        if (window == null) return;
        final View decor = window.getDecorView();
        if (decor == null) return;
        decor.post(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (MessengerSettings.isHideInAppSettingsEntry()) {
                    app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
                    return;
                }
                boolean vi = MessengerI18n.isVietnamese();
                int active = 0;
                for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
                    if (MessengerSettings.isActive(f)) active++;
                }
                String sub = app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                        vi, active, MessengerSettings.isPaused());
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                        new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                                "Messenger X0R",
                                sub,
                                "STUDIO",
                                0xFF0866FF,
                                0xFF6366F1,
                                MessengerSettings.isPaused(),
                                () -> MessengerSettingsDialog.show(activity)
                        );
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
            } catch (Throwable t) {
                MessengerLogger.w("attachSettingsBanner error: " + t.getMessage());
            }
        });
    }

    private static final String TAG_MENU_SETTINGS_ROW = "zaxor_menu_tab_settings_row";
    private static final java.util.Map<Activity, Boolean> MENU_WATCHER_INSTALLED =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /**
     * Mounts a native-matching {@code k4z3x0r Setting} row directly underneath Messenger's
     * {@code Cài đặt} / {@code Settings} row inside the Menu tab, shifting sibling rows down cleanly
     * and auto-hiding whenever the user switches to Chats, People, or Notifications.
     */
    public static void attachMenuTabSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null || !(window.getDecorView() instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) window.getDecorView();
        final Runnable syncMenuRow = () -> syncMenuTabSettingsRow(activity, decor);
        decor.post(syncMenuRow);
        if (Boolean.TRUE.equals(MENU_WATCHER_INSTALLED.get(activity))) return;
        MENU_WATCHER_INSTALLED.put(activity, Boolean.TRUE);
        try {
            decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                syncMenuTabSettingsRow(activity, decor);
            });
            decor.getViewTreeObserver().addOnScrollChangedListener(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                syncMenuTabSettingsRow(activity, decor);
            });
        } catch (Throwable ignored) {}
    }

    private static void syncMenuTabSettingsRow(Activity activity, ViewGroup decor) {
        try {
            ViewGroup content = decor.findViewById(android.R.id.content);
            ViewGroup host = content != null ? content : decor;
            View existingRow = host.findViewWithTag(TAG_MENU_SETTINGS_ROW);

            if (MessengerSettings.isHideInAppSettingsEntry()) {
                if (existingRow != null) existingRow.setVisibility(View.GONE);
                return;
            }

            // Locate the visible Menu-tab "Cài đặt" / "Settings" item inside its RecyclerView
            View[] found = findMenuTabSettingsItem(host);
            if (found == null) {
                if (existingRow != null) existingRow.setVisibility(View.GONE);
                return;
            }
            ViewGroup menuRv = (ViewGroup) found[0];
            View settingsRow = found[1];

            int rowH = settingsRow.getHeight();
            if (rowH <= 0) return;

            if (existingRow == null) {
                boolean vi = MessengerI18n.isVietnamese();
                int active = MessengerSettings.getActiveFeatureCount();
                String sub = app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                        vi, active, MessengerSettings.isPaused());
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                        new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                                "Messenger X0R",
                                sub,
                                "STUDIO",
                                0xFF0866FF,
                                0xFF7C3AED,
                                MessengerSettings.isPaused(),
                                () -> MessengerSettingsDialog.show(activity)
                        );
                existingRow = app.zaxor.aurora.AuroraExclusiveSettingsEntry.buildCard(activity, spec);
                existingRow.setTag(TAG_MENU_SETTINGS_ROW);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
                host.addView(existingRow, lp);
            }

            int cardH = existingRow.getHeight();
            if (cardH <= 0) {
                existingRow.measure(
                        View.MeasureSpec.makeMeasureSpec(host.getWidth() > 0 ? host.getWidth() : 1080, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                cardH = Math.max(rowH, existingRow.getMeasuredHeight());
            }

            int[] hostLoc = new int[2];
            int[] rowLoc = new int[2];
            int[] rvLoc = new int[2];
            host.getLocationInWindow(hostLoc);
            settingsRow.getLocationInWindow(rowLoc);
            menuRv.getLocationInWindow(rvLoc);

            int rvTop = rvLoc[1];
            int rvBottom = rvLoc[1] + menuRv.getHeight();
            int targetWindowY = rowLoc[1] + rowH;
            boolean inBounds = targetWindowY >= rvTop && (targetWindowY + cardH) <= rvBottom;

            // Shift all sibling rows below "Cài đặt" down by exact cardH so nothing overlaps
            int settingsBottomLocal = settingsRow.getBottom();
            for (int i = 0; i < menuRv.getChildCount(); i++) {
                View child = menuRv.getChildAt(i);
                if (child == null || child == settingsRow) continue;
                float wantTy = child.getTop() >= settingsBottomLocal ? (float) cardH : 0f;
                if (Math.abs(child.getTranslationY() - wantTy) > 0.5f) {
                    child.setTranslationY(wantTy);
                }
            }

            if (!inBounds) {
                existingRow.setVisibility(View.GONE);
                return;
            }

            int desiredTop = targetWindowY - hostLoc[1] - host.getPaddingTop();
            ViewGroup.LayoutParams rawLp = existingRow.getLayoutParams();
            if (rawLp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawLp;
                if (flp.topMargin != desiredTop) {
                    flp.topMargin = desiredTop;
                    existingRow.setLayoutParams(flp);
                }
            }
            if (existingRow.getVisibility() != View.VISIBLE) {
                existingRow.setVisibility(View.VISIBLE);
            }
            existingRow.bringToFront();
        } catch (Throwable ignored) {}
    }

    /** Returns {menuRecyclerView, directSettingsChild} when the Menu tab is actively visible, else null. */
    private static View[] findMenuTabSettingsItem(ViewGroup root) {
        if (root == null) return null;
        if (!hasVisibleMenuHeader(root, 0)) return null;
        return findSettingsRowInRecycler(root, null, 0);
    }

    private static boolean matchesAnyLabel(CharSequence cs, boolean allowPrefix, String... targets) {
        if (cs == null) return false;
        String s = cs.toString().trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty()) return false;
        for (String t : targets) {
            if (s.equals(t)) return true;
            if (allowPrefix && (s.startsWith(t + ",") || s.startsWith(t + " "))) return true;
        }
        return false;
    }

    private static boolean viewMatchesLithoLabel(View v, boolean allowPrefix, String... targets) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (matchesAnyLabel(v.getContentDescription(), allowPrefix, targets)) return true;
        if (v instanceof TextView && matchesAnyLabel(((TextView) v).getText(), allowPrefix, targets)) return true;
        try {
            android.view.accessibility.AccessibilityNodeInfo info = v.createAccessibilityNodeInfo();
            if (info != null) {
                try {
                    if (matchesAnyLabel(info.getText(), allowPrefix, targets)
                            || matchesAnyLabel(info.getContentDescription(), allowPrefix, targets)) {
                        return true;
                    }
                } finally {
                    info.recycle();
                }
            }
            android.view.accessibility.AccessibilityNodeProvider prov = v.getAccessibilityNodeProvider();
            if (prov != null) {
                android.view.accessibility.AccessibilityNodeInfo hostInfo =
                        prov.createAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeProvider.HOST_VIEW_ID);
                if (hostInfo != null) {
                    try {
                        if (matchesAnyLabel(hostInfo.getText(), allowPrefix, targets)
                                || matchesAnyLabel(hostInfo.getContentDescription(), allowPrefix, targets)) {
                            return true;
                        }
                        int limit = Math.min(Math.max(hostInfo.getChildCount(), 4), 12);
                        for (int id = 0; id <= limit; id++) {
                            android.view.accessibility.AccessibilityNodeInfo child = prov.createAccessibilityNodeInfo(id);
                            if (child != null) {
                                try {
                                    if (matchesAnyLabel(child.getText(), allowPrefix, targets)
                                            || matchesAnyLabel(child.getContentDescription(), allowPrefix, targets)) {
                                        return true;
                                    }
                                } finally {
                                    child.recycle();
                                }
                            }
                        }
                    } finally {
                        hostInfo.recycle();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean hasVisibleMenuHeader(ViewGroup g, int depth) {
        if (g == null || depth > 16 || g.getVisibility() != View.VISIBLE) return false;
        int[] loc = new int[2];
        g.getLocationInWindow(loc);
        if (loc[1] >= 0 && loc[1] < 360 && viewMatchesLithoLabel(g, false, "menu")) {
            return true;
        }
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (TAG_MENU_SETTINGS_ROW.equals(c.getTag())) continue;
            if (c instanceof ViewGroup) {
                if (hasVisibleMenuHeader((ViewGroup) c, depth + 1)) return true;
            } else {
                c.getLocationInWindow(loc);
                if (loc[1] >= 0 && loc[1] < 360 && viewMatchesLithoLabel(c, false, "menu")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isRecyclerViewLike(View v) {
        if (v == null) return false;
        Class<?> c = v.getClass();
        while (c != null && c != View.class && c != Object.class) {
            if (c.getName().endsWith("RecyclerView")) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    private static View[] findSettingsRowInRecycler(ViewGroup g, ViewGroup currentRv, int depth) {
        if (g == null || depth > 22 || g.getVisibility() != View.VISIBLE) return null;
        ViewGroup rv = isRecyclerViewLike(g) ? g : currentRv;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (TAG_MENU_SETTINGS_ROW.equals(c.getTag())) continue;
            if (rv != null && viewMatchesLithoLabel(c, true, "cài đặt", "settings")) {
                View direct = c;
                while (direct.getParent() instanceof View && direct.getParent() != rv) {
                    direct = (View) direct.getParent();
                }
                if (direct.getParent() == rv && direct.getHeight() > 0) {
                    return new View[]{rv, direct};
                }
            }
            if (c instanceof ViewGroup) {
                View[] hit = findSettingsRowInRecycler((ViewGroup) c, rv, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    public static void attachQuickPill(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        final View decor = window.getDecorView();
        if (decor == null) return;
        decor.post(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                View content = activity.findViewById(android.R.id.content);
                if (!(content instanceof ViewGroup)) return;
                ViewGroup root = (ViewGroup) content;
                View existing = root.findViewWithTag(TAG_QUICK_PILL);
                if (!MessengerSettings.isQuickPillEnabled()) {
                    if (existing != null) root.removeView(existing);
                    return;
                }
                if (existing != null) return;

                float d = activity.getResources().getDisplayMetrics().density;
                TextView pill = new TextView(activity);
                pill.setTag(TAG_QUICK_PILL);
                pill.setText("X0R");
                pill.setTextColor(Color.WHITE);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                pill.setLetterSpacing(0.06f);
                pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                pill.setPadding((int) (11 * d), (int) (5 * d), (int) (11 * d), (int) (5 * d));

                GradientDrawable bg = new GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{0xE83B82F6, 0xE84F46E5});
                bg.setCornerRadius(16 * d);
                bg.setStroke(Math.max(1, (int) d), 0x38FFFFFF);
                pill.setBackground(bg);
                pill.setElevation(8 * d);
                pill.setOnClickListener(v -> MessengerSettingsDialog.show(activity));

                final int baseTop = (int) (10 * d);
                final int fallbackTop = (int) (46 * d);
                final int baseEnd = (int) (12 * d);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.END
                );
                lp.setMargins(0, fallbackTop, baseEnd, 0);
                pill.setOnApplyWindowInsetsListener((v, insets) -> {
                    int topInset = getSystemBarTopInset(insets);
                    ViewGroup.LayoutParams curLp = v.getLayoutParams();
                    if (curLp instanceof FrameLayout.LayoutParams) {
                        ((FrameLayout.LayoutParams) curLp).topMargin = Math.max(fallbackTop, baseTop + topInset);
                        v.setLayoutParams(curLp);
                    }
                    return insets;
                });
                root.addView(pill, lp);
                pill.requestApplyInsets();
            } catch (Throwable t) {
                MessengerLogger.w("attachQuickPill error: " + t.getMessage());
            }
        });
    }

    // ── Generic Plugin Gate Bridge ──────────────────────────────────────────

    /**
     * Called by Meta plugin composite kill-switch hooks.
     *
     * @param featureId feature ID from MessengerPatchFeature
     * @return true when the plugin should be forced disabled (cache sentinel written + return false)
     */
    public static boolean isFeatureEnabled(String featureId) {
        return MessengerSettings.isActiveById(featureId);
    }

    // ── Privacy & Ghost Bridges ─────────────────────────────────────────────

    public static boolean shouldHideReadReceipts() {
        if (MessengerPrivacyAndContactsHelpers.isReplayingManualSeen()) return false;
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_READ_RECEIPTS);
    }

    public static boolean shouldHideTyping() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_TYPING_INDICATOR);
    }

    public static boolean outgoingTyping(boolean stockTyping) {
        if (MessengerSettings.isActive(MessengerPatchFeature.HIDE_TYPING_INDICATOR)) {
            return false;
        }
        return stockTyping;
    }

    public static boolean availableToOthers(boolean stockAvailable) {
        if (MessengerSettings.isActive(MessengerPatchFeature.APPEAR_OFFLINE)) {
            return false;
        }
        return stockAvailable;
    }

    /**
     * Rewrites com.facebook.presence.model.upi.PresenceStatus ACTIVE -> IDLE while Appear Offline is ON.
     */
    public static Object presenceToOthers(Object status) {
        if (status == null || !MessengerSettings.isActive(MessengerPatchFeature.APPEAR_OFFLINE)) {
            return status;
        }
        try {
            if (status instanceof Enum<?>) {
                String name = ((Enum<?>) status).name();
                if ("ACTIVE".equals(name)) {
                    for (Object c : status.getClass().getEnumConstants()) {
                        if (c instanceof Enum<?> && "IDLE".equals(((Enum<?>) c).name())) {
                            return c;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return status;
    }

    public static boolean shouldHideStorySeen() {
        return MessengerSettings.isActive(MessengerPatchFeature.ANONYMOUS_STORIES);
    }

    // Policy: Covert unsend-retention, View-Once, FLAG_SECURE & screenshot-detection bypasses removed.

    // ── Ads & Meta AI Bridges ───────────────────────────────────────────────

    /**
     * Filters sponsored ad rows from ThreadListItemSupplierImplementation's returned ImmutableList.
     * Dynamically inspects ThreadSummary fields on rendered rows so ZERO obfuscated class/field names are hardcoded.
     */
    public static Object filterInboxItems(Object listObj) {
        if (!(listObj instanceof List<?>) || !MessengerSettings.isActive(MessengerPatchFeature.HIDE_INBOX_ADS)) {
            return listObj;
        }
        try {
            List<?> original = (List<?>) listObj;
            if (original.isEmpty()) return listObj;

            Class<?> summaryClass = resolveThreadSummaryClass(listObj.getClass().getClassLoader());
            Field adField = resolveAdContextField(summaryClass);
            if (summaryClass == null || adField == null) return listObj;

            List<Object> kept = new ArrayList<>(original.size());
            int dropped = 0;
            for (Object row : original) {
                Object summary = extractThreadSummary(row, summaryClass);
                if (summary != null && adField.get(summary) != null) {
                    dropped++;
                    continue;
                }
                kept.add(row);
            }
            if (dropped == 0) return listObj;

            Method copyOf = resolveImmutableCopyOf(listObj.getClass().getClassLoader());
            if (copyOf != null) {
                Object result = copyOf.invoke(null, kept);
                MessengerLogger.i("Filtered " + dropped + " sponsored inbox ad row(s).");
                return result;
            }
        } catch (Throwable t) {
            MessengerLogger.w("filterInboxItems skipped: " + t.getMessage());
        }
        return listObj;
    }

    private static Class<?> resolveThreadSummaryClass(ClassLoader cl) {
        Class<?> cached = cachedThreadSummaryClass;
        if (cached != null) return cached;
        try {
            ClassLoader loader = cl != null ? cl : MessengerRuntime.class.getClassLoader();
            cached = app.zaxor.aurora.AuroraReflectCache.findClass(loader, "com.facebook.messaging.model.threads.ThreadSummary");
            cachedThreadSummaryClass = cached;
            return cached;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field resolveAdContextField(Class<?> summaryClass) {
        if (summaryClass == null) return null;
        Field cached = cachedAdContextField;
        if (cached != null) return cached;
        try {
            for (Field f : summaryClass.getDeclaredFields()) {
                if (f.getType().getName().endsWith(".AdContextData")) {
                    f.setAccessible(true);
                    cachedAdContextField = f;
                    return f;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object extractThreadSummary(Object row, Class<?> summaryClass) throws IllegalAccessException {
        if (row == null) return null;
        if (summaryClass.isInstance(row)) return row;
        Class<?> rowCls = row.getClass();
        Field cached = SUMMARY_FIELD_CACHE.get(rowCls);
        if (cached != null) {
            return cached == NO_SUMMARY_FIELD ? null : cached.get(row);
        }
        Field found = null;
        for (Class<?> c = rowCls; c != null && c != Object.class && found == null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == summaryClass) {
                    f.setAccessible(true);
                    found = f;
                    break;
                }
            }
        }
        if (found != null) {
            SUMMARY_FIELD_CACHE.put(rowCls, found);
            return found.get(row);
        }
        if (NO_SUMMARY_FIELD != null) {
            SUMMARY_FIELD_CACHE.put(rowCls, NO_SUMMARY_FIELD);
        }
        return null;
    }

    private static Method resolveImmutableCopyOf(ClassLoader cl) {
        Method cached = cachedImmutableCopyOf;
        if (cached != null) return cached;
        try {
            ClassLoader loader = cl != null ? cl : MessengerRuntime.class.getClassLoader();
            Class<?> imm = app.zaxor.aurora.AuroraReflectCache.findClass(loader, "com.google.common.collect.ImmutableList");
            if (imm == null) return null;
            cached = imm.getMethod("copyOf", Iterable.class);
            cachedImmutableCopyOf = cached;
            return cached;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void setMetaAiFlagPrefix(String prefix) {
        if (prefix != null && !prefix.isEmpty() && !"REPLACED_BY_PATCH".equals(prefix)) {
            metaAiFlagPrefix = prefix;
            metaAiPrefixBounds = buildNumericPrefixBounds(prefix);
        }
    }

    private static long[] buildNumericPrefixBounds(String prefix) {
        if (prefix == null || prefix.isEmpty() || prefix.length() > 18) return null;
        for (int i = 0; i < prefix.length(); i++) {
            char c = prefix.charAt(i);
            if (c < '0' || c > '9') return null;
        }
        try {
            long base = Long.parseLong(prefix);
            if (base <= 0L) return null;
            List<Long> pairs = new ArrayList<>();
            long mul = 1L;
            for (int extra = 0; prefix.length() + extra <= 19; extra++) {
                if (extra > 0) {
                    if (mul > Long.MAX_VALUE / 10L) break;
                    mul *= 10L;
                }
                if (base > Long.MAX_VALUE / mul) break;
                long lo = base * mul;
                long hi = (base + 1L) > Long.MAX_VALUE / mul
                        ? Long.MAX_VALUE
                        : (base + 1L) * mul - 1L;
                pairs.add(lo);
                pairs.add(hi);
            }
            long[] out = new long[pairs.size()];
            for (int i = 0; i < pairs.size(); i++) out[i] = pairs.get(i);
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean overrideMetaAiFlag(long id, boolean stockValue) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.REMOVE_META_AI)) {
            return stockValue;
        }
        long[] bounds = metaAiPrefixBounds;
        if (bounds != null) {
            if (id <= 0L) return stockValue;
            for (int i = 0; i < bounds.length; i += 2) {
                if (id >= bounds[i] && id <= bounds[i + 1]) {
                    return false;
                }
            }
            return stockValue;
        }
        String prefix = metaAiFlagPrefix;
        if (prefix == null || prefix.isEmpty() || "REPLACED_BY_PATCH".equals(prefix)) {
            return stockValue;
        }
        if (Long.toString(id).startsWith(prefix)) {
            return false;
        }
        return stockValue;
    }

    public static boolean shouldRemoveMetaAi() {
        return MessengerSettings.isActive(MessengerPatchFeature.REMOVE_META_AI);
    }

    public static boolean shouldHideAiSummaries() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_AI_SUMMARIES);
    }

    public static boolean shouldHideStoriesTray() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_STORIES_TRAY);
    }

    public static boolean shouldHideGrowthPrompts() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_GROWTH_PROMPTS);
    }

    // ── Conversations & UX Bridges ──────────────────────────────────────────

    public static boolean shouldOpenLinksExternally() {
        return MessengerSettings.isActive(MessengerPatchFeature.OPEN_LINKS_EXTERNALLY);
    }

    public static boolean shouldBlockDisappearingSwipe() {
        return MessengerSettings.isActive(MessengerPatchFeature.DISABLE_DISAPPEARING_SWIPE);
    }

    public static boolean shouldHideDeliveryReceipts() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_DELIVERY_RECEIPTS);
    }

    public static boolean shouldEnableChatHeads() {
        return MessengerSettings.isActive(MessengerPatchFeature.ENABLE_CHAT_HEADS_SPLIT);
    }

    // ── Tracking & Telemetry Bridges ────────────────────────────────────────

    public static boolean shouldBlockAnalytics() {
        return MessengerSettings.isActive(MessengerPatchFeature.BLOCK_ANALYTICS);
    }

    public static void releaseUploadStarter(Intent intent) {
        if (intent == null) return;
        try {
            android.os.Parcelable p = intent.getParcelableExtra("_messenger");
            if (p instanceof android.os.Messenger) {
                ((android.os.Messenger) p).send(android.os.Message.obtain());
            }
        } catch (Throwable ignored) {}
    }

    public static boolean shouldDropMqttTopic(String topic) {
        if (topic == null) return false;
        boolean stopMqtt = MessengerSettings.isActive(MessengerPatchFeature.STOP_MQTT_TELEMETRY);
        boolean stopLiveConn = MessengerWave14Helpers.shouldBlockLiveConnLogging();
        if (!stopMqtt && !stopLiveConn) {
            return false;
        }
        String lower = topic.toLowerCase(Locale.US);
        if (stopMqtt && ("/mqtt_health_stats".equals(lower)
                || "/t_rtc_log".equals(lower)
                || "/t_rtc_multi_log".equals(lower)
                || "/fbns_exp_logging".equals(lower)
                || lower.startsWith("/analytics")
                || lower.contains("telemetry"))) {
            return true;
        }
        return stopLiveConn && (lower.contains("live_conn")
                || lower.contains("dgw_stats")
                || "/t_net_stats".equals(lower)
                || "/t_region_hint".equals(lower));
    }

    private static void scheduleAutoCacheHygieneIfDue(final Application app) {
        if (app == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_AUTO_CACHE_HYGIENE)) {
            return;
        }
        long now = System.currentTimeMillis();
        long lastRun = MessengerSettings.getLong("msg_x0r_cache_hygiene_last_ms", 0L);
        if (now - lastRun < 24L * 60L * 60L * 1000L) return;
        MessengerSettings.putLong("msg_x0r_cache_hygiene_last_ms", now);
        Thread t = new Thread(() -> {
            try {
                long freed = MessengerWave15Helpers.pruneStaleMediaCache(app);
                if (freed > 0L) {
                    MessengerLogger.i("Auto media cache hygiene reclaimed " + (freed / 1024L) + " KB");
                }
            } catch (Throwable ignored) {}
        }, "zaxor-cache-hygiene");
        t.setDaemon(true);
        t.start();
    }

    public static boolean mqttHealthKeepalive(boolean stockUseHealth) {
        if (MessengerSettings.isActive(MessengerPatchFeature.STOP_MQTT_TELEMETRY)) {
            return false;
        }
        return stockUseHealth;
    }

    public static boolean shouldBlockPhoneIdSync() {
        return MessengerSettings.isActive(MessengerPatchFeature.STOP_PHONEID_SYNC);
    }

    private static int getSystemBarTopInset(WindowInsets insets) {
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return Api30InsetsHelper.getTop(insets);
        }
        return insets.getSystemWindowInsetTop();
    }

    private static int getSystemBarBottomInset(WindowInsets insets) {
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return Api30InsetsHelper.getBottom(insets);
        }
        return insets.getSystemWindowInsetBottom();
    }

    @TargetApi(30)
    private static final class Api30InsetsHelper {
        static int getTop(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars()).top;
        }

        static int getBottom(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars()).bottom;
        }
    }

    @TargetApi(30)
    private static final class Api30ShortcutHelper {
        static void push(ShortcutManager sm, ShortcutInfo info) {
            sm.pushDynamicShortcut(info);
        }
    }
}
