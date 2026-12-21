package app.sheverybridge.aurora;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.hamondev.shevery.api.SheveryApiConstants;
import com.hamondev.shevery.api.SheveryClient;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;

/**
 * Standalone Shevery / Shizuku API router and UI bridge for Aurora Store.
 * Lives in its own package so it composes cleanly with DhizukuInstallerPatch on 4.8.5.
 */
public final class AuroraSheveryBridge {

    public static final String MODE_AUTO = "auto";
    public static final String MODE_SHEVERY = "shevery";
    public static final String MODE_SHIZUKU = "shizuku";

    private static final String PREF_API_MODE = "aurora_enhanced_shizuku_api_mode";
    private static final String PREF_INSTALLER_ID = "PREFERENCE_INSTALLER_ID";
    private static final int REQUEST_CODE_SHEVERY = 9001;

    private static volatile Context appContext;
    private static volatile Runnable tickBumper;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered = false;
    private static volatile boolean bypassNextShizukuClick = false;
    private static volatile int cachedShizukuOrdinal = 5;

    private AuroraSheveryBridge() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (!lifecycleRegistered && appContext instanceof Application) {
            lifecycleRegistered = true;
            ((Application) appContext).registerActivityLifecycleCallbacks(
                    new Application.ActivityLifecycleCallbacks() {
                        @Override public void onActivityCreated(Activity a, Bundle b) { currentActivity = new WeakReference<>(a); }
                        @Override public void onActivityStarted(Activity a) { currentActivity = new WeakReference<>(a); }
                        @Override public void onActivityResumed(Activity a) { currentActivity = new WeakReference<>(a); }
                        @Override public void onActivityPaused(Activity a) {}
                        @Override public void onActivityStopped(Activity a) {}
                        @Override public void onActivitySaveInstanceState(Activity a, Bundle outState) {}
                        @Override public void onActivityDestroyed(Activity a) {
                            if (currentActivity.get() == a) {
                                currentActivity.clear();
                            }
                        }
                    }
            );
        }
        try {
            SheveryClient.connectFast(appContext);
        } catch (Throwable ignored) {
        }
    }

    public static void setTickBumper(Runnable bumper) {
        tickBumper = bumper;
    }

    public static void bumpTick() {
        Runnable r = tickBumper;
        if (r == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try {
                r.run();
            } catch (Throwable ignored) {
            }
        } else {
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    r.run();
                } catch (Throwable ignored) {
                }
            });
        }
    }

    private static Context resolveContext(Context ctx) {
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            return app != null ? app : ctx;
        }
        return appContext;
    }

    private static SharedPreferences getPrefs(Context ctx) {
        Context resolved = resolveContext(ctx);
        if (resolved == null) {
            return null;
        }
        return resolved.getSharedPreferences(resolved.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private static boolean isRussian(Context ctx) {
        Context resolved = resolveContext(ctx);
        try {
            if (resolved != null) {
                return "ru".equalsIgnoreCase(resolved.getResources().getConfiguration().getLocales().get(0).getLanguage());
            }
        } catch (Throwable ignored) {
        }
        return "ru".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    public static String getApiMode(Context ctx) {
        SharedPreferences prefs = getPrefs(ctx);
        if (prefs == null) {
            return MODE_AUTO;
        }
        String val = prefs.getString(PREF_API_MODE, MODE_AUTO);
        if (MODE_SHEVERY.equals(val) || MODE_SHIZUKU.equals(val)) {
            return val;
        }
        return MODE_AUTO;
    }

    public static void setApiMode(Context ctx, String mode) {
        SharedPreferences prefs = getPrefs(ctx);
        if (prefs != null) {
            String normalized = (MODE_SHEVERY.equals(mode) || MODE_SHIZUKU.equals(mode)) ? mode : MODE_AUTO;
            prefs.edit().putString(PREF_API_MODE, normalized).apply();
        }
        bumpTick();
    }

    /**
     * Returns true when Shevery API should be selected right now based on user preference and availability.
     * In AUTO mode, Shevery API is always checked and preferred first when alive.
     */
    public static boolean shouldUseShevery(Context ctx) {
        Context resolved = resolveContext(ctx);
        if (resolved == null) {
            return false;
        }
        String mode = getApiMode(resolved);
        if (MODE_SHIZUKU.equals(mode)) {
            return false;
        }
        if (MODE_SHEVERY.equals(mode)) {
            SheveryClient.connectFast(resolved);
            return true;
        }
        // MODE_AUTO: prefer Shevery API whenever Shevery Manager/binder is reachable.
        if (SheveryClient.pingBinder() || SheveryClient.connectFast(resolved)) {
            return true;
        }
        return false;
    }

    /**
     * Hook for Aurora hasShizuku(Context): ensure installer row is visible if Shevery is installed.
     */
    public static boolean shouldExposeShevery(Context ctx) {
        Context resolved = resolveContext(ctx);
        if (resolved == null) {
            return false;
        }
        String mode = getApiMode(resolved);
        if (MODE_SHIZUKU.equals(mode)) {
            return false;
        }
        return SheveryClient.isSheveryInstalled(resolved) || SheveryClient.pingBinder() || SheveryClient.connectFast(resolved);
    }

    /**
     * Hook for Aurora hasShizukuPermission(Context):
     * returns 1 (granted), 0 (denied on Shevery), or -1 (fall through to standard Shizuku check).
     */
    public static int checkEffectivePermissionOverride(Context ctx) {
        Context resolved = resolveContext(ctx);
        if (resolved == null) {
            return -1;
        }
        if (!shouldUseShevery(resolved)) {
            return -1;
        }
        return (SheveryClient.pingBinder() && SheveryClient.isGranted(resolved)) ? 1 : 0;
    }

    /**
     * Hook for Aurora ShizukuInstaller.getShizukuPackage(Context):
     * returns com.hamondev.shevery when Shevery API is installed & preferred.
     */
    public static String getPreferredPackageOverride(Context ctx) {
        Context resolved = resolveContext(ctx);
        if (resolved == null) {
            return null;
        }
        String mode = getApiMode(resolved);
        if (MODE_SHIZUKU.equals(mode)) {
            return null;
        }
        if (MODE_SHEVERY.equals(mode)) {
            return SheveryClient.isSheveryInstalled(resolved) ? SheveryApiConstants.MANAGER_APPLICATION_ID : null;
        }
        if (SheveryClient.pingBinder() || SheveryClient.connectFast(resolved) || SheveryClient.isSheveryInstalled(resolved)) {
            return SheveryApiConstants.MANAGER_APPLICATION_ID;
        }
        return null;
    }

    /**
     * Hook for InstallerViewModel.isShizukuAlive getter.
     */
    public static boolean resolveEffectiveAlive(boolean standardShizukuAlive) {
        Context resolved = resolveContext(null);
        if (resolved == null) {
            return standardShizukuAlive;
        }
        String mode = getApiMode(resolved);
        if (MODE_SHIZUKU.equals(mode)) {
            return standardShizukuAlive;
        }
        if (MODE_SHEVERY.equals(mode)) {
            return SheveryClient.pingBinder() || SheveryClient.connectFast(resolved);
        }
        // MODE_AUTO
        if (SheveryClient.pingBinder() || SheveryClient.connectFast(resolved)) {
            return true;
        }
        return standardShizukuAlive;
    }

    /**
     * Zero-arg overload for bytecode hooks where coroutine R8 register allocation may reuse p0.
     */
    public static boolean maybeRequestSheveryPermission() {
        return maybeRequestSheveryPermission(appContext);
    }

    /**
     * Hook before Aurora calls Shizuku.requireService().requestPermission(...).
     * Returns true if Shevery handled permission request directly.
     */
    public static boolean maybeRequestSheveryPermission(final Context ctx) {
        final Context resolved = resolveContext(ctx);
        if (resolved == null || !shouldUseShevery(resolved)) {
            return false;
        }
        final boolean ru = isRussian(resolved);
        SheveryClient.requestPermission(resolved, REQUEST_CODE_SHEVERY, (rc, grantResult) -> {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                SharedPreferences prefs = getPrefs(resolved);
                if (prefs != null) {
                    prefs.edit().putInt(PREF_INSTALLER_ID, cachedShizukuOrdinal).apply();
                }
                bumpTick();
            } else {
                Toast.makeText(
                        resolved,
                        ru ? "Разрешение Shevery API не выдано" : "Shevery API permission denied",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
        return true;
    }

    /**
     * Hook at entry of Aurora ShizukuInstaller.execPm(File, List<String>).
     * Returns:
     *   - null: fall through to standard Shizuku API
     *   - String: command succeeded with output
     *   - Throwable: command failed (caller wraps into Kotlin Result$Failure)
     */
    public static Object maybeExecPmViaShevery(File apkFile, List<String> cmdList) {
        Context resolved = resolveContext(null);
        if (resolved == null || !shouldUseShevery(resolved)) {
            return null;
        }
        if (!SheveryClient.isGranted(resolved)) {
            return new IOException("Shevery API permission not granted");
        }
        try {
            return SheveryClient.execPmCommand(resolved, apkFile, cmdList);
        } catch (Throwable t) {
            return t instanceof IOException ? t : new IOException(String.valueOf(t.getMessage()), t);
        }
    }

    // -------------------------------------------------------------------------
    // UI Customization & API Mode Picker Dialog
    // -------------------------------------------------------------------------

    public static String overrideShizukuTitle(String original) {
        Context resolved = resolveContext(null);
        if (resolved == null) {
            return original;
        }
        if (SheveryClient.isSheveryInstalled(resolved) || SheveryClient.pingBinder()) {
            return "Shevery / Shizuku";
        }
        return original;
    }

    public static String overrideShizukuSubtitle(String original) {
        Context resolved = resolveContext(null);
        if (resolved == null) {
            return original;
        }
        boolean ru = isRussian(resolved);
        String mode = getApiMode(resolved);
        boolean sheveryLive = SheveryClient.pingBinder() || SheveryClient.connectFast(resolved);
        boolean sheveryInstalled = sheveryLive || SheveryClient.isSheveryInstalled(resolved);
        if (!sheveryInstalled && MODE_AUTO.equals(mode)) {
            return original;
        }
        if (MODE_SHIZUKU.equals(mode)) {
            return ru
                    ? "Стандартный Shizuku API • Нажмите для смены API"
                    : "Standard Shizuku API • Tap to choose API";
        }
        if (MODE_SHEVERY.equals(mode)) {
            if (!sheveryLive) {
                return ru
                        ? "Shevery API (не запущен) • Нажмите для выбора API"
                        : "Shevery API (not running) • Tap to choose API";
            }
            return ru
                    ? "Shevery API • Нажмите для смены API"
                    : "Shevery API • Tap to choose API";
        }
        // MODE_AUTO
        if (sheveryLive) {
            return ru
                    ? "Авто → Shevery API • Нажмите для смены API"
                    : "Auto → Shevery API • Tap to choose API";
        }
        return ru
                ? "Авто → Shizuku API • Нажмите для смены API"
                : "Auto → Shizuku API • Tap to choose API";
    }

    public static String overrideShizukuSummary(String original) {
        Context resolved = resolveContext(null);
        if (resolved == null) {
            return original;
        }
        SharedPreferences prefs = getPrefs(resolved);
        if (prefs == null || prefs.getInt(PREF_INSTALLER_ID, 0) != cachedShizukuOrdinal) {
            return original;
        }
        boolean ru = isRussian(resolved);
        String mode = getApiMode(resolved);
        if (MODE_SHIZUKU.equals(mode)) {
            return "Shizuku API";
        }
        if (MODE_SHEVERY.equals(mode)) {
            return "Shevery API";
        }
        boolean sheveryLive = SheveryClient.pingBinder() || SheveryClient.connectFast(resolved);
        if (sheveryLive) {
            return ru ? "Shevery API (авто)" : "Shevery API (auto)";
        }
        if (SheveryClient.isSheveryInstalled(resolved)) {
            return ru ? "Shizuku API (авто)" : "Shizuku API (auto)";
        }
        return original;
    }

    /**
     * Intercepts tap on the Shizuku installer row to let the user switch between:
     * Auto (prefer Shevery), Shevery API only, and Standard Shizuku API.
     * Returns true when intercepted (dialog opened), false to proceed with original click.
     */
    public static boolean onShizukuItemClicked(final Runnable originalClick, int shizukuOrdinal) {
        cachedShizukuOrdinal = shizukuOrdinal;
        if (bypassNextShizukuClick) {
            bypassNextShizukuClick = false;
            return false;
        }
        final Activity activity = currentActivity.get();
        final Context ctx = activity != null ? activity : resolveContext(null);
        if (ctx == null || activity == null || activity.isFinishing()) {
            return false;
        }
        final boolean sheveryLive = SheveryClient.pingBinder() || SheveryClient.connectFast(ctx);
        final boolean sheveryInstalled = sheveryLive || SheveryClient.isSheveryInstalled(ctx);
        final String currentMode = getApiMode(ctx);
        // Only bypass dialog when Shevery is absent AND user already kept AUTO/SHIZUKU.
        if (!sheveryInstalled && !MODE_SHEVERY.equals(currentMode)) {
            return false;
        }

        final boolean ru = isRussian(ctx);
        final String[] modes = new String[]{MODE_AUTO, MODE_SHEVERY, MODE_SHIZUKU};
        final int sheveryVer = sheveryLive ? SheveryClient.getVersion(ctx) : -1;
        final String sheveryStatus = sheveryLive
                ? (ru ? "активен v" + sheveryVer : "active v" + sheveryVer)
                : (sheveryInstalled
                    ? (ru ? "не запущен" : "not running")
                    : (ru ? "не установлен" : "not installed"));
        final String[] labels = new String[]{
                (ru ? "Авто — предпочитать Shevery API\nShevery: " : "Auto — prefer Shevery API\nShevery: ") + sheveryStatus,
                (ru ? "Только Shevery API (без заглушки)\nПрямой доступ " : "Shevery API only (bypass stub)\nDirect channel ")
                        + (sheveryLive ? (ru ? "• готов" : "• ready") : (ru ? "• не запущен" : "• offline")),
                ru ? "Стандартный Shizuku API\nИспользовать при проблемах с Shevery" : "Standard Shizuku API\nUse if Shevery API has issues",
        };
        int checked = 0;
        if (MODE_SHEVERY.equals(currentMode)) {
            checked = 1;
        } else if (MODE_SHIZUKU.equals(currentMode)) {
            checked = 2;
        }
        final int checkedIdx = checked;
        final int[] selected = new int[]{checkedIdx};

        new Handler(Looper.getMainLooper()).post(() -> {
            if (activity.isFinishing()) {
                return;
            }
            new AlertDialog.Builder(activity)
                    .setTitle(ru ? "Выбор API (Shevery / Shizuku)" : "Select API (Shevery / Shizuku)")
                    .setSingleChoiceItems(labels, checkedIdx, (dialog, which) -> selected[0] = which)
                    .setPositiveButton(ru ? "Выбрать" : "Use", (dialog, which) -> {
                        String chosen = modes[selected[0]];
                        setApiMode(ctx, chosen);
                        activateChosenMode(ctx, chosen, shizukuOrdinal, originalClick);
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
        return true;
    }

    private static void activateChosenMode(
            Context ctx,
            String chosenMode,
            int shizukuOrdinal,
            Runnable originalClick
    ) {
        final boolean ru = isRussian(ctx);
        if (MODE_SHIZUKU.equals(chosenMode)) {
            bypassNextShizukuClick = true;
            if (originalClick != null) {
                originalClick.run();
            }
            return;
        }
        boolean sheveryLive = SheveryClient.pingBinder() || SheveryClient.connectFast(ctx);
        if (sheveryLive) {
            if (SheveryClient.isGranted(ctx)) {
                SharedPreferences prefs = getPrefs(ctx);
                if (prefs != null) {
                    prefs.edit().putInt(PREF_INSTALLER_ID, shizukuOrdinal).apply();
                }
                bumpTick();
            } else {
                maybeRequestSheveryPermission(ctx);
            }
            return;
        }
        if (MODE_SHEVERY.equals(chosenMode)) {
            Toast.makeText(
                    ctx,
                    ru ? "Служба Shevery не запущена" : "Shevery service is not running",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }
        // MODE_AUTO with Shevery offline -> fall back to standard Shizuku flow.
        bypassNextShizukuClick = true;
        if (originalClick != null) {
            originalClick.run();
        }
    }
}
