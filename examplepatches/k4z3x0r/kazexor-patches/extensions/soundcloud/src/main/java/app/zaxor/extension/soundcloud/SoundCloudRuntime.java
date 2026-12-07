// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudRuntime.java
// Java / Android API 26+ / Unified runtime bridge for Zaxor SoundCloud customization, UI, DSP & UX hooks

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.compose.runtime.Composer;

import com.soundcloud.android.ui.components.compose.actionlists.ActionListItemKt;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.zaxor.extension.soundcloud.audio.SoundCloudDeviceAudioProfile;
import app.zaxor.extension.soundcloud.audio.SoundCloudNoisyGuard;
import app.zaxor.extension.soundcloud.audio.SoundCloudShakeDetector;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerDialog;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

@SuppressWarnings("unused")
public final class SoundCloudRuntime {

    private static final int ACTION_ITEM_DEFAULT_MASK = 1980;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;
    private static volatile Unit cachedKotlinUnit;
    private static int startedActivities;

    private SoundCloudRuntime() {
    }

    // ---- Lifecycle & Activity tracking ----

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        SoundCloudSettings.init(app);
        registerLifecycle(app);
        SoundCloudNoisyGuard.register(app);
        SoundCloudDeviceAudioProfile.register(app);
        SoundCloudLogger.info("Zaxor SoundCloud runtime attached to " + app.getPackageName());
    }

    public static void onActivityCreate(Activity activity) {
        if (activity == null) return;
        SoundCloudSettings.init(activity);
        currentActivity = new WeakReference<>(activity);
        if (activity.getApplication() != null) {
            registerLifecycle(activity.getApplication());
        }
        applyScreenComfort(activity);
    }

    private static void registerLifecycle(Application app) {
        synchronized (SoundCloudRuntime.class) {
            if (lifecycleRegistered || app == null) return;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {
                    currentActivity = new WeakReference<>(a);
                    applyScreenComfort(a);
                }
                @Override public void onActivityStarted(Activity a) {
                    currentActivity = new WeakReference<>(a);
                    startedActivities++;
                }
                @Override public void onActivityResumed(Activity a) {
                    currentActivity = new WeakReference<>(a);
                    applyScreenComfort(a);
                    SoundCloudShakeDetector.onActivityResumed(a);
                    SoundCloudAppLock.onActivityResumed(a);
                }
                @Override public void onActivityPaused(Activity a) {
                    SoundCloudShakeDetector.onActivityPaused();
                }
                @Override public void onActivityStopped(Activity a) {
                    startedActivities = Math.max(0, startedActivities - 1);
                    if (startedActivities == 0 && !a.isChangingConfigurations()) {
                        SoundCloudAppLock.onAppBackgrounded();
                    }
                }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
                @Override public void onActivityDestroyed(Activity a) {
                    if (currentActivity.get() == a) {
                        currentActivity = new WeakReference<>(null);
                    }
                    SoundCloudAppLock.onActivityDestroyed(a);
                }
            });
            lifecycleRegistered = true;
        }
    }

    public static Activity getCurrentActivity() {
        Activity a = currentActivity.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            return a;
        }
        return null;
    }

    /** Applies Keep Screen Awake and optional Ultra-Low Night Dimmer brightness override. */
    public static void applyScreenComfort(Activity activity) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            boolean comfort = SoundCloudSettings.isActive("screen_comfort");
            if (comfort) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            int dimmerPct = comfort ? SoundCloudSettings.getNightDimmerPercent() : 0;
            WindowManager.LayoutParams lp = window.getAttributes();
            float desired = dimmerPct > 0 ? Math.max(0.01f, dimmerPct / 100f) : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            if (Math.abs(lp.screenBrightness - desired) > 0.005f) {
                lp.screenBrightness = desired;
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void refreshScreenComfortOnCurrent() {
        Activity a = getCurrentActivity();
        if (a != null) {
            a.runOnUiThread(() -> applyScreenComfort(a));
        }
    }

    // ---- Settings Compose Entry & Launchers ----

    private static Unit kotlinUnit() {
        Unit u = cachedKotlinUnit;
        if (u != null) return u;
        try {
            for (Field f : Unit.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && f.getType() == Unit.class) {
                    f.setAccessible(true);
                    u = (Unit) f.get(null);
                    if (u != null) {
                        cachedKotlinUnit = u;
                        return u;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Unit.INSTANCE;
    }

    private static final Function0<Unit> OPEN_SETTINGS_LAMBDA = () -> {
        openSettings();
        return kotlinUnit();
    };

    /** Injection point in SoundCloud SettingsScreenKt (Jetpack Compose). */
    public static void addSettingsEntry(Composer composer) {
        if (composer == null) return;
        try {
            Context ctx = SoundCloudSettings.getAppContext();
            int chevron = ctx == null ? 0
                    : ctx.getResources().getIdentifier("ic_actions_chevron_right", "drawable", ctx.getPackageName());
            ActionListItemKt.a(
                    "SoundCloud X0R",
                    OPEN_SETTINGS_LAMBDA,
                    null,
                    false,
                    false,
                    null,
                    chevron != 0 ? chevron : null,
                    null,
                    null,
                    null,
                    0f,
                    composer,
                    0,
                    ACTION_ITEM_DEFAULT_MASK
            );
        } catch (Throwable t) {
            SoundCloudLogger.error("Settings Compose row failed", t);
        }
    }

    public static void openSettings() {
        try {
            Activity act = getCurrentActivity();
            if (act != null) {
                act.runOnUiThread(() -> {
                    try {
                        new SoundCloudSettingsDialog(act).show();
                    } catch (Throwable t) {
                        launchSettingsActivity(act);
                    }
                });
                return;
            }
            Context ctx = SoundCloudSettings.getAppContext();
            if (ctx != null) launchSettingsActivity(ctx);
        } catch (Throwable t) {
            SoundCloudLogger.error("Failed to open Zaxor SoundCloud Settings", t);
        }
    }

    private static void launchSettingsActivity(Context ctx) {
        Intent intent = new Intent(ctx, SoundCloudSettingsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    public static void openSleepTimer() {
        Activity act = getCurrentActivity();
        if (act == null) {
            SoundCloudLogger.warn("SleepTimer: no foreground Activity", null);
            return;
        }
        act.runOnUiThread(() -> {
            Activity live = getCurrentActivity();
            if (live != null) {
                try {
                    SleepTimerDialog.show(live);
                } catch (Throwable t) {
                    SoundCloudLogger.error("SleepTimerDialog failed", t);
                }
            }
        });
    }

    public static boolean shouldShowSleepTimerItem() {
        return SoundCloudSettings.isActive("sleep_timer");
    }

    // ---- Feature Gate Bridges for Smali Hooks ----

    public static boolean isFeatureActive(String featureId) {
        return SoundCloudSettings.isActive(featureId);
    }

    /** Replaces PlaylistImportBannerState with None/Hidden enum constant when Hide Import Banner is active. */
    public static Object filterImportBannerState(Object original) {
        if (original == null || !SoundCloudSettings.isActive("hide_import_banner")) {
            return original;
        }
        try {
            Class<?> cls = original.getClass();
            if (cls.isEnum()) {
                Object[] constants = cls.getEnumConstants();
                if (constants != null) {
                    for (Object c : constants) {
                        String n = ((Enum<?>) c).name();
                        if ("NONE".equalsIgnoreCase(n) || "HIDDEN".equalsIgnoreCase(n) || "DISABLED".equalsIgnoreCase(n)) {
                            return c;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return original;
    }

    public static boolean showPopupComments(boolean original) {
        if (SoundCloudSettings.isActive("hide_popup_comments")) {
            return false;
        }
        return original;
    }

    public static boolean shouldShareScreenshot() {
        return !SoundCloudSettings.isActive("disable_screenshot_share");
    }

    public static boolean allowScreenshotCallback(Object callback) {
        return !SoundCloudSettings.isActive("disable_screenshot_share");
    }

    /** Sets AMOLED #000000 on BottomTabBarRestyle unless Liquid Glass tab bar is active. */
    public static void applyAmoledBottomBar(View view) {
        if (view == null) return;
        if (!SoundCloudSettings.isActive("amoled_dark_theme")) return;
        if (SoundCloudSettings.isActive("liquid_glass_tab_bar")) return;
        view.setBackgroundColor(Color.BLACK);
    }

    public static long inboxPollSeconds(long originalSeconds) {
        if (!SoundCloudSettings.isActive("battery_optimization")) return originalSeconds;
        return Math.max(originalSeconds, SoundCloudSettings.getInboxPollSeconds());
    }

    public static boolean keepWifiAwake(boolean original) {
        if (!original) return false;
        return !SoundCloudSettings.isActive("battery_optimization");
    }

    public static String imageProviderPackage(String original) {
        if (!SoundCloudSettings.isActive("fix_notification_artwork")) return original;
        Context ctx = SoundCloudSettings.getAppContext();
        return ctx == null ? original : ctx.getPackageName();
    }

    // ---- Tracking URL Cleaner ----

    public static void interceptClipboard(ClipboardManager clipboard, ClipData clip) {
        if (clipboard == null) return;
        ClipData sanitized = clip;
        try {
            if (clip != null && clip.getItemCount() > 0 && SoundCloudSettings.isActive("clean_tracking_urls")) {
                ClipData.Item first = clip.getItemAt(0);
                CharSequence raw = first != null ? first.getText() : null;
                if (raw != null) {
                    String orig = raw.toString();
                    String cleaned = SoundCloudUrlCleaner.cleanText(orig);
                    if (!orig.equals(cleaned)) {
                        CharSequence label = clip.getDescription() != null ? clip.getDescription().getLabel() : "SoundCloud";
                        sanitized = ClipData.newPlainText(label, cleaned);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        clipboard.setPrimaryClip(sanitized);
    }

    public static Intent cleanShareIntent(Intent intent) {
        if (intent == null || !SoundCloudSettings.isActive("clean_tracking_urls")) return intent;
        try {
            CharSequence extra = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extra != null) {
                String orig = extra.toString();
                String cleaned = SoundCloudUrlCleaner.cleanText(orig);
                if (!orig.equals(cleaned)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleaned);
                }
            }
        } catch (Throwable ignored) {
        }
        return intent;
    }

    public static boolean shouldSuppressPlayServicesDialog() {
        return SoundCloudSettings.isActive("remove_play_services_dialog");
    }

    /** Hook for {@code PrivacyConsentControllerModule$Companion.a}: skips OneTrust initialization when enabled. */
    public static boolean shouldUseRealConsent(boolean stockNeedsConsent) {
        if (SoundCloudSettings.isActive("disable_consent_popup")) {
            return false;
        }
        return stockNeedsConsent;
    }

    /** Zero-scratch hook for {@code TitleBarInboxController.a}: forces MenuItem.setVisible(false) when active. */
    public static boolean filterInboxMenuVisible(boolean stockVisible) {
        if (SoundCloudSettings.isActive("hide_message_icon")) {
            return false;
        }
        return stockVisible;
    }

    /** Zero-scratch hook for {@code DefaultCastButtonInstaller.a}: hides Cast MenuItem safely when active. */
    public static void maybeHideCastMenuItem(Object item) {
        if (item instanceof android.view.MenuItem && SoundCloudSettings.isActive("hide_cast_icon")) {
            try {
                ((android.view.MenuItem) item).setVisible(false);
            } catch (Throwable ignored) {}
        }
    }
}
