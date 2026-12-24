package app.morphe.extension.shared;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Icon;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.diagnostics.DiagnosticsDialog;
import app.morphe.extension.shared.diagnostics.SessionLogManager;
import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.GmsCoreSupportPatch;
import app.morphe.extension.shared.patches.NotificationChannelHelper;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeSeedData;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.toolkit.ExportQueueDialog;
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;

@SuppressWarnings("NewApi")
public class Utils {
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    @SuppressLint("StaticFieldLeak")
    static volatile Context context;

    private static String versionName;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean sShortcutRegistered = new AtomicBoolean(false);
    private static final AtomicBoolean sCrashPromptShown = new AtomicBoolean(false);

    private static final ThreadPoolExecutor backgroundThreadPool = new ThreadPoolExecutor(
            3, Integer.MAX_VALUE, 10, TimeUnit.SECONDS, new SynchronousQueue<>(),
            r -> {
                Thread t = new Thread(r);
                t.setPriority(Thread.MAX_PRIORITY);
                return t;
            });

    private Utils() {}

    /** Injection point rewritten by SharedExtensionPatch. */
    @SuppressWarnings("SameReturnValue")
    public static String getPatchesReleaseVersion() {
        return "";
    }

    public static boolean isPreReleasePatches() {
        return getPatchesReleaseVersion().contains("dev");
    }

    private static PackageInfo getPackageInfo() throws PackageManager.NameNotFoundException {
        String pkg = Objects.requireNonNull(getContext()).getPackageName();
        PackageManager pm = context.getPackageManager();
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                : pm.getPackageInfo(pkg, 0);
    }

    public static String getAppVersionName() {
        if (versionName == null) {
            try {
                versionName = getPackageInfo().versionName;
            } catch (Exception ex) {
                Logger.printException(() -> "Failed to get package info", ex);
                versionName = "Unknown";
            }
        }
        return versionName;
    }

    public static void runOnBackgroundThread(Runnable task) {
        backgroundThreadPool.execute(task);
    }

    public static boolean containsAny(String value, String... targets) {
        return indexOfFirstFound(value, targets) >= 0;
    }

    public static int indexOfFirstFound(String value, String... targets) {
        if (isNotEmpty(value)) {
            for (String s : targets) {
                if (!s.isEmpty()) {
                    int idx = value.indexOf(s);
                    if (idx >= 0) return idx;
                }
            }
        }
        return -1;
    }

    public static void restartApp(Context context) {
        String packageName = context.getPackageName();
        Intent intent = Objects.requireNonNull(context.getPackageManager().getLaunchIntentForPackage(packageName));
        Intent mainIntent = Intent.makeRestartActivityTask(intent.getComponent());
        mainIntent.setPackage(packageName);
        context.startActivity(mainIntent);
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    public static Resources getResources() {
        if (context != null) return context.getResources();
        Activity a = activityRef.get();
        return a != null ? a.getResources() : Resources.getSystem();
    }

    public static Activity getActivity() {
        return activityRef.get();
    }

    public static void setActivity(Activity mainActivity) {
        Logger.printInfo(() -> "Set activity: " + mainActivity);
        activityRef = new WeakReference<>(mainActivity);
        checkPostCrashPrompt(mainActivity);
        ensureToolkitLauncherShortcuts(mainActivity);
        handleMorpheLaunchAction(mainActivity);
    }

    private static void ensureToolkitLauncherShortcuts(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return;
        if (!activity.getClass().getName().endsWith("HomeActivity") || sShortcutRegistered.getAndSet(true)) return;
        try {
            ShortcutManager sm = activity.getSystemService(ShortcutManager.class);
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
            if (sm == null || launch == null) return;
            Icon icon = activity.getApplicationInfo().icon != 0
                    ? Icon.createWithResource(activity, activity.getApplicationInfo().icon) : null;
            sm.setDynamicShortcuts(Arrays.asList(
                    buildShortcut(activity, launch, icon, "morphe_open_toolkit", "open_toolkit", "Storage Toolkit", "Open Storage Toolkit"),
                    buildShortcut(activity, launch, icon, "morphe_open_queue", "open_queue", "Export Queue", "Open Export Queue")));
        } catch (Throwable ignored) {}
    }

    private static ShortcutInfo buildShortcut(Activity activity, Intent launch, @Nullable Icon icon,
                                              String id, String action, String shortLabel, String longLabel) {
        Intent i = new Intent(launch).setAction(Intent.ACTION_VIEW)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("morphe_action", action);
        ShortcutInfo.Builder b = new ShortcutInfo.Builder(activity, id)
                .setShortLabel(shortLabel).setLongLabel(longLabel).setIntent(i);
        if (icon != null) b.setIcon(icon);
        return b.build();
    }

    private static void handleMorpheLaunchAction(Activity activity) {
        if (activity == null) return;
        try {
            Intent intent = activity.getIntent();
            String action = intent != null ? intent.getStringExtra("morphe_action") : null;
            if (action == null || action.isEmpty()) return;
            intent.removeExtra("morphe_action");
            MAIN_HANDLER.postDelayed(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if ("open_toolkit".equals(action)) NativeToolkitDialog.show(activity);
                    else if ("open_queue".equals(action)) ExportQueueDialog.show(activity);
                } catch (Throwable t) {
                    Logger.printException(() -> "handleMorpheLaunchAction failed: " + action, t);
                }
            }, 350L);
        } catch (Throwable ignored) {}
    }

    private static void checkPostCrashPrompt(Activity activity) {
        if (activity == null || sCrashPromptShown.getAndSet(true)) return;
        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (!activity.isFinishing() && !activity.isDestroyed() && SessionLogManager.didLastSessionCrash()) {
                    showCrashRecoveryDialog(activity);
                }
            } catch (Throwable ignored) {}
        }, 1500L);
    }

    private static void showCrashRecoveryDialog(Activity activity) {
        try {
            String summary = SessionLogManager.getLastCrashSummary();
            String msg = "Google Photos recovered from a crash in the previous session."
                    + (summary != null && !summary.isEmpty() ? "\n\n" + summary : "")
                    + "\n\nWould you like to inspect or export the crash log?";
            MorpheUiPrimitives.showStyledAlertDialog(activity, new AlertDialog.Builder(activity)
                    .setTitle("⚠️ Crash Recovery")
                    .setMessage(msg)
                    .setNegativeButton("Dismiss", null)
                    .setPositiveButton("View & Export", (d, w) -> DiagnosticsDialog.show(activity)));
        } catch (Throwable t) {
            Toast.makeText(activity, "⚠️ Photos recovered from a crash. Check Diagnostics in Settings.", Toast.LENGTH_LONG).show();
        }
    }

    public static Context getContextOrNull() { return context; }

    public static Context getContext() {
        if (context == null) Logger.printException(() -> "Context is not set by extension hook, returning null");
        return context;
    }

    public static void setContext(Context appContext) {
        Logger.printInfo(() -> "Set context: " + appContext);
        context = appContext;
        try { SessionLogManager.initialize(appContext); } catch (Throwable ignored) {}
        if (appContext instanceof Activity a) setActivity(a);
        DeviceSpoofHelper.init(appContext);
        seedPhenotypeEarly(appContext);
        ensureNotificationChannels(appContext);
        FullSpeedNetworkManager.init(appContext);
        // Touch BaseSettings so FIRST_TIME_APP_LAUNCHED is recorded on clean install.
        @SuppressWarnings("unused")
        long firstLaunch = BaseSettings.FIRST_TIME_APP_LAUNCHED.get();
    }

    public static void ensureNotificationChannels(Context ctx) {
        try { NotificationChannelHelper.ensureChannels(ctx); }
        catch (Throwable t) { Logger.printInfo(() -> "ensureNotificationChannels failed: " + t); }
    }

    public static void seedPhenotypeEarly(Context ctx) {
        if (!PhenotypeFlagManager.isPatchIncluded() && !GmsCoreSupportPatch.isPatchIncluded()) return;
        try { PhenotypeSeedData.ensureSeeded(ctx); }
        catch (Throwable t) { Logger.printInfo(() -> "seedPhenotypeEarly: PhenotypeSeedData failed: " + t); }
    }

    public static void seedPhenotypeFlags(Context ctx) {
        seedPhenotypeEarly(ctx);
    }

    public static void setClipboard(CharSequence text) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Morphe", text));
    }

    public static boolean isNotEmpty(@Nullable String str) {
        return str != null && !str.isEmpty();
    }

    public static boolean isTablet() {
        return context.getResources().getConfiguration().smallestScreenWidthDp >= 600;
    }

    public static void showToastShort(String messageToToast) { showToast(messageToToast, Toast.LENGTH_SHORT); }
    public static void showToastLong(String messageToToast) { showToast(messageToToast, Toast.LENGTH_LONG); }

    public static void showToast(String messageToToast, int toastDuration) {
        Objects.requireNonNull(messageToToast);
        runOnMainThreadNowOrLater(() -> {
            Context ctx = context;
            if (ctx == null) Logger.printException(() -> "Cannot show toast (context is null): " + messageToToast);
            else Toast.makeText(ctx, messageToToast, toastDuration).show();
        });
    }

    public static boolean isDarkModeEnabled() {
        Configuration config = Resources.getSystem().getConfiguration();
        return (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void runOnMainThread(Runnable runnable) { runOnMainThreadDelayed(runnable, 0); }

    public static void runOnMainThreadDelayed(Runnable runnable, long delayMillis) {
        MAIN_HANDLER.postDelayed(() -> {
            try { runnable.run(); }
            catch (Exception ex) { Logger.printException(() -> runnable.getClass().getSimpleName() + ": " + ex.getMessage(), ex); }
        }, delayMillis);
    }

    public static void runOnMainThreadNowOrLater(Runnable runnable) {
        if (Looper.getMainLooper().isCurrentThread()) runnable.run();
        else runOnMainThread(runnable);
    }

    public static void verifyOnMainThread() {
        if (!Looper.getMainLooper().isCurrentThread()) throw new IllegalStateException("Must call _on_ the main thread");
    }

    public static void openLink(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Logger.printInfo(() -> "Opening link with external browser: " + intent);
            getContext().startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "openLink failure", ex);
        }
    }

    @SuppressWarnings({"MissingPermission", "deprecation"})
    public static boolean isNetworkConnected() {
        Context ctx = getContext();
        if (ctx == null) return false;
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = cm != null ? cm.getActiveNetworkInfo() : null;
        return info != null && info.isConnected();
    }

    public static int clamp(int value, int lower, int upper) { return Math.max(lower, Math.min(value, upper)); }
    public static float clamp(float value, float lower, float upper) { return Math.max(lower, Math.min(value, upper)); }
}
