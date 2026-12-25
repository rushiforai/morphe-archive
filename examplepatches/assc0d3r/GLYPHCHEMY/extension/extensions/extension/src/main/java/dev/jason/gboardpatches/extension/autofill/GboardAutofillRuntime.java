package dev.jason.gboardpatches.extension.autofill;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import java.lang.ref.WeakReference;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Triggers Android's native Autofill framework (Bitwarden, Google Password Manager, Samsung Pass,
 * 1Password, KeePassDX, Proton Pass, etc.) directly from Gboard's toolbar/grid without ever
 * reading, caching, or touching user credentials.
 *
 * <p>First tap invokes {@code InputConnection.performContextMenuAction(android.R.id.autofill)}.
 * If the editor rejects it (returns {@code false}) OR the user taps the Autofill button a second
 * time within 4 seconds (e.g. in Chromium/WebView where native Autofill returns {@code true}
 * without re-showing a dismissed inline chip), falls back to launching the active system Autofill
 * provider app directly.
 */
public final class GboardAutofillRuntime {
    private static final String TAG = "GboardPatches";
    private static final String SETTING_AUTOFILL_SERVICE = "autofill_service";
    private static final String GMS_PACKAGE = "com.google.android.gms";
    private static final String GMS_PASSWORD_MANAGER_ACTION =
            "com.google.android.gms.credential.manager.ACTION_OPEN_PASSWORD_MANAGER";
    private static final String BITWARDEN_PACKAGE = "com.x8bit.bitwarden";
    private static final String SAMSUNG_PASS_AUTOFILL_PACKAGE = "com.samsung.android.samsungpassautofill";
    private static final String SAMSUNG_PASS_APP_PACKAGE = "com.samsung.android.samsungpass";
    private static final long SECOND_TAP_FALLBACK_WINDOW_MS = 4000L;

    private static volatile WeakReference<InputMethodService> activeServiceRef =
            new WeakReference<>(null);
    private static volatile long lastNativeTriggerTimeMs;

    private GboardAutofillRuntime() {
    }

    public static void onInputSessionStarted(Object inputMethodService) {
        if (inputMethodService instanceof InputMethodService ims) {
            activeServiceRef = new WeakReference<>(ims);
        }
        lastNativeTriggerTimeMs = 0L;
    }

    public static void triggerAutofill(Context fallbackContext) {
        try {
            InputMethodService service = activeServiceRef.get();
            Context ctx = service != null ? service : fallbackContext;
            if (ctx == null || !GboardAutofillSettings.isEnabled(ctx)) {
                return;
            }
            long now = SystemClock.uptimeMillis();
            boolean isQuickRetry = lastNativeTriggerTimeMs > 0L
                    && (now - lastNativeTriggerTimeMs) <= SECOND_TAP_FALLBACK_WINDOW_MS;

            InputConnection ic = service != null ? service.getCurrentInputConnection() : null;
            if (!isQuickRetry) {
                boolean handled = triggerNativeAutofill(ic);
                logDebug("native android.R.id.autofill handled=" + handled);
                if (handled) {
                    lastNativeTriggerTimeMs = now;
                    return;
                }
            } else {
                logDebug("second tap within 4s -> forcing active provider fallback");
                lastNativeTriggerTimeMs = 0L;
            }

            if (GboardAutofillSettings.isOpenProviderFallbackEnabled(ctx)) {
                if (launchActiveAutofillProvider(ctx)) {
                    return;
                }
                openSystemAutofillSettings(ctx);
                return;
            }
            Toast.makeText(
                    ctx,
                    GboardSettingsText.get(ctx, R.string.gboard_patches_autofill_not_supported_toast),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Never disrupt Gboard IME stability.
        }
    }

    static boolean triggerNativeAutofill(InputConnection ic) {
        if (ic == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return false;
        }
        try {
            return ic.performContextMenuAction(android.R.id.autofill);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openSystemAutofillSettings(Context context) {
        if (context == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent intent = new Intent(
                        Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE,
                        Uri.parse("package:" + context.getPackageName()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (tryStartActivity(context, intent)) {
                    return;
                }
            }
            Intent fallback = new Intent(Settings.ACTION_SETTINGS);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            tryStartActivity(context, fallback);
        } catch (Throwable ignored) {
        }
    }

    static boolean launchActiveAutofillProvider(Context context) {
        String providerPackage = resolveActiveAutofillPackage(context);
        logDebug("resolved autofill provider=" + providerPackage);
        if (providerPackage == null || providerPackage.isEmpty()) {
            return false;
        }
        if (GMS_PACKAGE.equals(providerPackage)) {
            Intent gmsIntent = new Intent(GMS_PASSWORD_MANAGER_ACTION);
            gmsIntent.setPackage(GMS_PACKAGE);
            gmsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (tryStartActivity(context, gmsIntent)) {
                return true;
            }
        }
        String launchPkg = SAMSUNG_PASS_AUTOFILL_PACKAGE.equals(providerPackage)
                ? SAMSUNG_PASS_APP_PACKAGE
                : providerPackage;

        // 1. Try PackageManager launch intent first.
        try {
            PackageManager pm = context.getPackageManager();
            if (pm != null) {
                Intent launch = pm.getLaunchIntentForPackage(launchPkg);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    if (tryStartActivity(context, launch)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Fallback for Android 11+ package visibility (<queries>) restrictions using
        //    explicit known launcher components or generic MAIN/LAUNCHER intent.
        if (BITWARDEN_PACKAGE.equals(launchPkg)) {
            Intent bw = new Intent(Intent.ACTION_MAIN);
            bw.addCategory(Intent.CATEGORY_LAUNCHER);
            bw.setComponent(new ComponentName(BITWARDEN_PACKAGE,
                    "com.x8bit.bitwarden.MainActivity"));
            bw.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (tryStartActivity(context, bw)) {
                return true;
            }
        }
        Intent genericMain = new Intent(Intent.ACTION_MAIN);
        genericMain.addCategory(Intent.CATEGORY_LAUNCHER);
        genericMain.setPackage(launchPkg);
        genericMain.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return tryStartActivity(context, genericMain);
    }

    static String resolveActiveAutofillPackage(Context context) {
        if (context == null) {
            return null;
        }
        try {
            String raw = Settings.Secure.getString(
                    context.getContentResolver(), SETTING_AUTOFILL_SERVICE);
            return parsePackageFromServiceString(raw);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String parsePackageFromServiceString(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        ComponentName component = ComponentName.unflattenFromString(trimmed);
        if (component != null) {
            String pkg = component.getPackageName();
            return (pkg != null && !pkg.isEmpty()) ? pkg : null;
        }
        int slash = trimmed.indexOf('/');
        if (slash > 0) {
            return trimmed.substring(0, slash);
        }
        return trimmed;
    }

    private static boolean tryStartActivity(Context context, Intent intent) {
        if (context == null || intent == null) {
            return false;
        }
        try {
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void logDebug(String message) {
        try {
            Log.d(TAG, "[autofill-toolbar] " + message);
        } catch (Throwable ignored) {
        }
    }

    static void resetForTest() {
        activeServiceRef = new WeakReference<>(null);
        lastNativeTriggerTimeMs = 0L;
    }
}
