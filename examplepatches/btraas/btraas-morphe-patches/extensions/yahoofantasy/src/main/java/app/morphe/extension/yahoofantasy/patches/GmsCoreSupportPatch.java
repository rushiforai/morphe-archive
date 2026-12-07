package app.morphe.extension.yahoofantasy.patches;

import android.accounts.Account;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.morphe.extension.shared.Logger;

/**
 * Sign in with Google through GmsCore (microG).
 */
@SuppressWarnings("unused")
public final class GmsCoreSupportPatch {
    private static final String GMS_CORE_PACKAGE_NAME = "app.revanced.android.gms";
    private static final String GMS_CORE_DOWNLOAD = "https://morphe.software/microg";
    private static final String GMS_CORE_SETTINGS = "org.microg.gms.ui.MainSettingsActivity";

    /**
     * A sign-in that ends this soon after GmsCore's screen was started was not canceled by the
     * user: GmsCore closed by itself, which it does when it has no Google account.
     */
    private static final long CLOSED_BY_ITSELF_MS = 2000;

    private static volatile long gmsCoreScreenStartedAt;

    /**
     * Injection point. Replaces each Activity.startIntentSenderForResult call of the app.
     * <p>
     * Sign in with Google starts a screen of GmsCore with a PendingIntent that GmsCore made.
     * Android 14 and newer block that start unless the app that sends the PendingIntent allows it,
     * because GmsCore has no window of its own at that moment. The app sends it while one of its
     * own windows is showing, so this allows it.
     */
    public static void startIntentSenderForResult(Activity activity, IntentSender sender, int requestCode,
                                                  Intent fillInIntent, int flagsMask, int flagsValues,
                                                  int extraFlags, Bundle options)
            throws IntentSender.SendIntentException {
        gmsCoreScreenStartedAt = SystemClock.elapsedRealtime();
        activity.startIntentSenderForResult(sender, requestCode, fillInIntent, flagsMask, flagsValues,
                extraFlags, allowBackgroundStart(options));
    }

    @SuppressWarnings("deprecation")
    private static Bundle allowBackgroundStart(Bundle options) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return options;
        Bundle result = options != null ? new Bundle(options) : new Bundle();
        result.putAll(ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                .toBundle());
        return result;
    }

    /**
     * The app's Google sign-in, remembered so its account can be read when it asks for access.
     */
    private static volatile WeakReference<Object> signIn = new WeakReference<>(null);

    /** The screen that started the sign-in, for the dialog when it fails. */
    private static volatile WeakReference<Context> signInContext = new WeakReference<>(null);

    /**
     * Injection point. Called when the app's Google sign-in starts, and again each time it resumes
     * after waiting, then without a context.
     */
    public static void onSignInStarted(Object googleSignIn, Context context) {
        signIn = new WeakReference<>(googleSignIn);
        if (context != null) signInContext = new WeakReference<>(context);
    }

    /**
     * Injection point. Called when Google sign-in fails before an account is picked. The app
     * shows nothing then, so this tells the user why and how to fix it.
     *
     * @param exception The androidx.credentials GetCredentialException.
     */
    public static void onSignInFailed(Object exception) {
        try {
            Context context = signInContext.get();
            if (context == null) return;
            String type = String.valueOf(exception.getClass().getMethod("getType").invoke(exception));
            boolean canceled = type.endsWith("TYPE_USER_CANCELED");
            boolean closedByItself = SystemClock.elapsedRealtime() - gmsCoreScreenStartedAt < CLOSED_BY_ITSELF_MS;
            Logger.printDebug(() -> "Google sign-in failed: " + exception);

            PackageInfo gmsCore = gmsCore(context);
            if (gmsCore == null) {
                show(context, "microG required",
                        "Sign in with Google needs microG. Install it, or sign in with your Yahoo username.",
                        "Install microG", new Intent(Intent.ACTION_VIEW, Uri.parse(GMS_CORE_DOWNLOAD)));
            } else if (!gmsCore.applicationInfo.enabled) {
                show(context, "microG is turned off",
                        "Sign in with Google needs microG. Turn it on in its app settings.",
                        "App settings", appSettings());
            } else if (isOutdated(gmsCore.versionName)) {
                show(context, "Update microG",
                        "This version of microG cannot sign in to Yahoo. Update it, then try again.",
                        "Update microG", new Intent(Intent.ACTION_VIEW, Uri.parse(GMS_CORE_DOWNLOAD)));
            } else if (canceled && closedByItself) {
                show(context, "Google sign-in did not start",
                        "microG closed before you could pick an account. Open microG and add your "
                                + "Google account, then try again.",
                        "Open microG", gmsCoreSettings());
            } else if (!canceled) {
                show(context, "Google sign-in failed",
                        errorText(exception) + "\n\nCheck that microG has your Google account, then try again.",
                        "Open microG", gmsCoreSettings());
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onSignInFailed failure", ex);
        }
    }

    private static String errorText(Object exception) {
        String message = exception instanceof Throwable ? ((Throwable) exception).getMessage() : null;
        return message != null ? message : exception.getClass().getSimpleName();
    }

    private static PackageInfo gmsCore(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(GMS_CORE_PACKAGE_NAME, 0);
        } catch (PackageManager.NameNotFoundException ex) {
            return null;
        }
    }

    /**
     * MicroG-RE presents the app's original package name to Google for sign-in only since 7.2.1.
     * Other GmsCore builds (versions 0.x) are not checked.
     */
    private static boolean isOutdated(String version) {
        try {
            String[] parts = version.split("[^0-9]+");
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            return major != 0 && (major < 7 || (major == 7 && (minor < 2 || (minor == 2 && patch < 1))));
        } catch (Exception ex) {
            return false;
        }
    }

    private static Intent gmsCoreSettings() {
        return new Intent().setClassName(GMS_CORE_PACKAGE_NAME, GMS_CORE_SETTINGS);
    }

    private static Intent appSettings() {
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + GMS_CORE_PACKAGE_NAME));
    }

    private static void show(Context context, String title, String message, String action, Intent intent) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (context instanceof Activity && ((Activity) context).isFinishing()) return;
            new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(action, (dialog, which) -> open(context, intent))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
    }

    private static void open(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (Exception ex) {
            // GmsCore's settings screen can be renamed or fail to open: show its app settings instead.
            try {
                context.startActivity(appSettings());
            } catch (Exception ignored) {
                Logger.printException(() -> "open failure", ex);
            }
        }
    }

    /**
     * Injection point. Called with the request for access to the Google account, after the account
     * was picked. The app leaves the account out, so GmsCore asks again in a screen of its own. In a
     * cloned app that screen always fails, because GmsCore checks the package name there without
     * the cloned app's original name. Naming the picked account lets GmsCore answer without it.
     */
    public static void setPickedAccount(Object request) {
        try {
            String email = pickedEmail();
            if (email == null) return;
            for (Field field : request.getClass().getDeclaredFields()) {
                if (field.getType() != Account.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.get(request) == null) field.set(request, new Account(email, "com.google"));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setPickedAccount failure", ex);
        }
    }

    /**
     * The email of the picked account: the sign-in's text field that holds an email address.
     */
    private static String pickedEmail() throws IllegalAccessException {
        Object googleSignIn = signIn.get();
        if (googleSignIn == null) return null;
        for (Field field : googleSignIn.getClass().getDeclaredFields()) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(googleSignIn);
            if (value instanceof String && ((String) value).matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                return (String) value;
            }
        }
        return null;
    }
}
