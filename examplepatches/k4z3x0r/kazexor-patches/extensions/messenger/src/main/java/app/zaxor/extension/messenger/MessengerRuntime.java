package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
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
    private static final Map<Activity, Boolean> APPLIED_KEEP_SCREEN_ON = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, SavedAmoledState> SAVED_AMOLED_STATE = Collections.synchronizedMap(new WeakHashMap<>());

    static {
        Field sentinel = null;
        try {
            sentinel = MessengerRuntime.class.getDeclaredField("TAG_SETTINGS_BANNER");
        } catch (Throwable ignored) {}
        NO_SUMMARY_FIELD = sentinel;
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
            MessengerInboxAndChatHelpers.armNextAlarm(app);
            registerLifecycleCallbacks(app);
            installDynamicShortcut(app);
            MessengerLogger.i("Messenger X0R initialized (applied=" + MessengerSettings.getAppliedCount()
                    + ", safeMode=" + MessengerLogger.isSafeMode() + ")");
        } catch (Throwable t) {
            MessengerLogger.e("onApplicationCreate error", t);
        }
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
            Class<?> cls = Class.forName(className, true, cl);
            Object instance = cls.getDeclaredConstructor().newInstance();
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
                MessengerFocusTimer.onActivityResumed(activity);
                MessengerSystemAndCallsHelpers.onActivityResumedForCalls(activity);
                MessengerMediaAndMenusHelpers.attachInstantGalleryPillOnActivity(activity);
                MessengerAppearanceWave3Helpers.applySmallerStoriesRowOnActivity(activity);
                MessengerAppearanceWave3Helpers.applyInvisibleButtonsOnActivity(activity);
                MessengerWaveVHelpers.onActivityResumed(activity);
                String name = activity.getClass().getName();
                if (name.contains("MessengerMePreferenceActivity")) {
                    attachSettingsBanner(activity);
                } else if (name.endsWith(".MainActivity")) {
                    attachQuickPill(activity);
                    MessengerGlassTabBar.applyOrRestore(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                MessengerAppLock.onActivityPaused(activity);
                MessengerFocusTimer.onActivityPaused(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                MessengerAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override
            public void onActivityDestroyed(Activity activity) {
                MessengerAppLock.onActivityDestroyed(activity);
                MessengerMediaAndMenusHelpers.dismissVideoDialogsForActivity(activity);
                MessengerSettingsDialog.dismissForActivity(activity);
                MessengerWaveVHelpers.onActivityDestroyed(activity);
            }
        });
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
                    .setShortLabel("Messenger X0R")
                    .setLongLabel(MessengerI18n.t("Cài đặt Messenger X0R", "Messenger X0R Settings"))
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(intent)
                    .setRank(0)
                    .build();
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
        if (activity instanceof MessengerSettingsActivity
                || activity instanceof MessengerCameraActivity
                || activity instanceof MessengerGalleryActivity
                || activity instanceof MessengerLocalSearchActivity) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            // Keep screen awake (track ownership so toggling OFF never clobbers Messenger's VoIP/video keep-awake)
            if (MessengerSettings.isActive(MessengerPatchFeature.KEEP_SCREEN_AWAKE)) {
                if ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    APPLIED_KEEP_SCREEN_ON.put(activity, Boolean.TRUE);
                }
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else if (Boolean.TRUE.equals(APPLIED_KEEP_SCREEN_ON.remove(activity))) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }

            // Secure chat vs Allow screenshots (never clears FLAG_SECURE while MessengerAppLock holds a lock)
            if (MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)
                    || MessengerAppLock.requiresWindowSecure(window)) {
                window.addFlags(FLAG_SECURE);
                if (MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)) {
                    APPLIED_SECURE_FLAG.put(activity, Boolean.TRUE);
                }
            } else if (MessengerSettings.isActive(MessengerPatchFeature.ALLOW_SCREENSHOTS)
                    || Boolean.TRUE.equals(APPLIED_SECURE_FLAG.remove(activity))) {
                window.clearFlags(FLAG_SECURE);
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
                View content = activity.findViewById(android.R.id.content);
                if (!(content instanceof ViewGroup)) return;
                ViewGroup root = (ViewGroup) content;
                View existing = root.findViewWithTag(TAG_SETTINGS_BANNER);
                String bannerText = "⚙ Messenger X0R • " + MessengerI18n.t("Cài đặt nâng cao", "Advanced Settings");
                if (existing instanceof LinearLayout && ((LinearLayout) existing).getChildCount() > 0) {
                    View child0 = ((LinearLayout) existing).getChildAt(0);
                    if (child0 instanceof TextView) {
                        ((TextView) child0).setText(bannerText);
                    }
                    return;
                }
                if (existing != null) return;

                float d = activity.getResources().getDisplayMetrics().density;
                LinearLayout bar = new LinearLayout(activity);
                bar.setTag(TAG_SETTINGS_BANNER);
                bar.setOrientation(LinearLayout.HORIZONTAL);
                bar.setGravity(Gravity.CENTER_VERTICAL);
                int padH = (int) (14 * d);
                int padV = (int) (10 * d);
                bar.setPadding(padH, padV, padH, padV);

                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xFF0866FF);
                bg.setCornerRadius(12 * d);
                bar.setBackground(bg);
                bar.setElevation(6 * d);

                TextView label = new TextView(activity);
                label.setText(bannerText);
                label.setTextColor(Color.WHITE);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                bar.addView(label);

                bar.setOnClickListener(v -> MessengerSettingsDialog.show(activity));

                final int baseEnd = (int) (16 * d);
                final int baseBot = (int) (24 * d);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.END
                );
                lp.setMargins(baseEnd, baseEnd, baseEnd, baseBot);
                bar.setOnApplyWindowInsetsListener((v, insets) -> {
                    int botInset = getSystemBarBottomInset(insets);
                    ViewGroup.LayoutParams curLp = v.getLayoutParams();
                    if (curLp instanceof FrameLayout.LayoutParams) {
                        ((FrameLayout.LayoutParams) curLp).bottomMargin = baseBot + botInset;
                        v.setLayoutParams(curLp);
                    }
                    return insets;
                });
                root.addView(bar, lp);
                bar.requestApplyInsets();
            } catch (Throwable t) {
                MessengerLogger.w("attachSettingsBanner error: " + t.getMessage());
            }
        });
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

    public static boolean shouldKeepUnsent() {
        return MessengerSettings.isActive(MessengerPatchFeature.KEEP_UNSENT_MESSAGES);
    }

    public static void recordUnsentMessageId(String messageId) {
        MessengerMessageLog.recordUnsent(messageId);
    }

    public static boolean isMessageLogActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.MESSAGE_LOG)
                || MessengerSettings.isActive(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES)
                || MessengerSettings.isActive(MessengerPatchFeature.AUTO_REPLY);
    }

    public static boolean shouldAllowScreenshots() {
        return MessengerSettings.isActive(MessengerPatchFeature.ALLOW_SCREENSHOTS)
                && !MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT);
    }

    public static boolean shouldBlockScreenshotDetection() {
        return MessengerSettings.isActive(MessengerPatchFeature.BLOCK_SCREENSHOT_DETECTION)
                || shouldAllowScreenshots();
    }

    public static int filterWindowFlags(int flags) {
        if (MessengerAppLock.isLocked()) {
            return flags;
        }
        if (shouldAllowScreenshots()) {
            return flags & ~FLAG_SECURE;
        }
        return flags;
    }

    /** 1-for-1 register-safe wrapper for Window.addFlags(I)V (preserves branch targets & flag registers). */
    public static void addWindowFlags(Window window, int flags) {
        if (window == null) return;
        int effective = filterWindowFlags(flags);
        if (effective != 0) {
            window.addFlags(effective);
        }
    }

    /** 1-for-1 register-safe wrapper for Window.setFlags(II)V (preserves mask even when flagsReg == maskReg). */
    public static void setWindowFlags(Window window, int flags, int mask) {
        if (window == null) return;
        window.setFlags(filterWindowFlags(flags), mask);
    }

    /** 1-for-1 wrapper for Activity.registerScreenCaptureCallback (Android 14+). */
    public static void registerScreenCaptureCallback(
            Activity activity,
            java.util.concurrent.Executor executor,
            Object callback
    ) {
        if (activity == null || executor == null || callback == null) return;
        if (shouldBlockScreenshotDetection()) return;
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                Method m = Activity.class.getMethod(
                        "registerScreenCaptureCallback",
                        java.util.concurrent.Executor.class,
                        Class.forName("android.app.Activity$ScreenCaptureCallback")
                );
                m.invoke(activity, executor, callback);
            } catch (Throwable t) {
                MessengerLogger.w("registerScreenCaptureCallback passthrough skipped: " + t.getMessage());
            }
        }
    }

    /** 1-for-1 wrapper for WindowManager.addScreenRecordingCallback (Android 15+). */
    public static int addScreenRecordingCallback(
            WindowManager wm,
            java.util.concurrent.Executor executor,
            Object listener
    ) {
        if (wm == null || executor == null || listener == null) return 0;
        if (shouldBlockScreenshotDetection()) return 0;
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                Method m = WindowManager.class.getMethod(
                        "addScreenRecordingCallback",
                        java.util.concurrent.Executor.class,
                        Class.forName("java.util.function.Consumer")
                );
                Object res = m.invoke(wm, executor, listener);
                if (res instanceof Integer) return (Integer) res;
            } catch (Throwable t) {
                MessengerLogger.w("addScreenRecordingCallback passthrough skipped: " + t.getMessage());
            }
        }
        return 0;
    }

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
            cached = Class.forName("com.facebook.messaging.model.threads.ThreadSummary", false, loader);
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
            Class<?> imm = Class.forName("com.google.common.collect.ImmutableList", false, loader);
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

    public static boolean inboxSubtabsEnabled(boolean stockValue) {
        if (MessengerSettings.isActive(MessengerPatchFeature.HIDE_INBOX_SUBTABS)) {
            return false;
        }
        return stockValue;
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

    public static boolean shouldHoldStoryAtEnd() {
        return MessengerSettings.isActive(MessengerPatchFeature.HOLD_STORY_AT_END);
    }

    public static boolean shouldHideDeliveryReceipts() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_DELIVERY_RECEIPTS);
    }

    public static boolean shouldPlayOpenChatSound(boolean inAppSoundsAllowed) {
        return inAppSoundsAllowed && MessengerSettings.isActive(MessengerPatchFeature.OPEN_CHAT_SOUND);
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

    public static boolean shouldBlockAttributionUploads() {
        return MessengerSettings.isActive(MessengerPatchFeature.STOP_ATTRIBUTION_UPLOADS);
    }

    public static boolean shouldBlockAdEvents() {
        return MessengerSettings.isActive(MessengerPatchFeature.STOP_AD_EVENTS);
    }

    public static boolean dwellLogged(boolean stockEnabled) {
        if (MessengerSettings.isActive(MessengerPatchFeature.STOP_DWELL_TRACKING)) {
            return false;
        }
        return stockEnabled;
    }

    public static boolean shouldDropMqttTopic(String topic) {
        if (topic == null || !MessengerSettings.isActive(MessengerPatchFeature.STOP_MQTT_TELEMETRY)) {
            return false;
        }
        String lower = topic.toLowerCase(Locale.US);
        return "/mqtt_health_stats".equals(lower)
                || "/t_rtc_log".equals(lower)
                || "/t_rtc_multi_log".equals(lower)
                || "/fbns_exp_logging".equals(lower)
                || lower.startsWith("/analytics")
                || lower.contains("telemetry");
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
}
