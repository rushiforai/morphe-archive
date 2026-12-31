package app.hushmessenger.extension;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * GmsCore support's answers to Play services' availability check, to androidx Credential
 * Manager's framework provider and to Messenger's push receiver. The patch points every Play services name at microG-RE, so the
 * check passes only while microG-RE is installed. Without it Messenger carries on the way it does on
 * a phone with no Play services at all, instead of going on to ask the package manager for
 * microG-RE's version.
 */
public final class GmsCore {
    /** microG-RE's package (MicroG 7 and older). The patch leaves HushMessenger's own classes alone, so this stays as written. */
    static final String PACKAGE = "app.revanced.android.gms";
    /** Morphe MicroG's vendor, 8.0 and newer, which installs beside microG-RE instead of updating it (#423). */
    static final String MORPHE_VENDOR = "app.morphe";
    /** Play services' ConnectionResult.SUCCESS. */
    static final int SUCCESS = 0;
    /** Play services' ConnectionResult.SERVICE_MISSING. */
    static final int SERVICE_MISSING = 1;
    /** Play services' ConnectionResult.SERVICE_DISABLED. */
    static final int SERVICE_DISABLED = 3;
    /** The cloud messaging permission GmsCore support's manifest edit asks for in place of Google's, for microG-RE. */
    static final String MICROG_RECEIVE = "app.revanced.android.c2dm.permission.RECEIVE";
    /** The same permission when the patch was pointed at Morphe MicroG. */
    static final String MORPHE_MICROG_RECEIVE = "app.morphe.android.c2dm.permission.RECEIVE";
    /** Cloud Messaging's send permission after the vendor, the one a push sender has to hold. */
    static final String SEND_PERMISSION = ".android.c2dm.permission.SEND";
    /** Stands in for the patch's MicroG choice in tests. */
    static String vendorForTests;
    /** Google Play services' package, which the patch leaves alone in HushMessenger's own classes. */
    static final String PLAY_SERVICES = "com.google.android.gms";
    /** Between Messenger's version and MicroG's install time in the version Firebase saves with a push token. */
    static final String TOKEN_VERSION_SEPARATOR = "|";

    private GmsCore() {
    }

    /**
     * True in an app GmsCore support was patched into. The patch rewrites this; the extension alone answers false. It
     * holds on a Root Mount install too, which keeps the stock manifest.
     */
    static boolean bundled() {
        return false;
    }

    /**
     * The vendor of the MicroG GmsCore support was patched for: microG-RE's, unless the patch's MicroG option picked
     * Morphe MicroG, in which case the patch rewrites this.
     */
    static String vendor() {
        return "app.revanced";
    }

    private static String chosenVendor() {
        return vendorForTests != null ? vendorForTests : vendor();
    }

    /** The MicroG package Messenger was patched to use. */
    static String microG() {
        return chosenVendor() + ".android.gms";
    }

    /** That MicroG's name, for Copy setup and the settings warning. */
    static String microGName() {
        return MORPHE_VENDOR.equals(chosenVendor()) ? "Morphe MicroG" : "microG-RE";
    }

    /**
     * True when GmsCore support was patched in: the patch's own mark in the code, or the cloud messaging permission
     * its manifest edit asks for.
     */
    static boolean patchedIn(Context context) {
        if (bundled()) return true;
        try {
            String[] requested = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
            if (requested != null) for (String permission : requested) {
                if (MICROG_RECEIVE.equals(permission) || MORPHE_MICROG_RECEIVE.equals(permission)) return true;
            }
        } catch (PackageManager.NameNotFoundException | RuntimeException unreadable) {
            // A package manager that can't answer for Messenger itself says nothing about the patch.
        }
        return false;
    }

    /**
     * True when GmsCore support was patched in but microG-RE is missing or turned off. The patch points every Play
     * services name at microG-RE, so Messenger then can't get notifications through Google's push service.
     */
    static boolean withoutPush(Context context) {
        try {
            return patchedIn(context) && availability(context) != SUCCESS;
        } catch (RuntimeException unreadable) {
            // A package manager that stops answering mid-check isn't a reason to warn, or to break the settings header.
            return false;
        }
    }

    /** Which push service Messenger is set up to use, for Copy setup text. It reads what's installed and enabled. */
    static String pushRoute(Context context) {
        try {
            return route(context);
        } catch (RuntimeException unreadable) {
            return "unknown, the package manager didn't answer";
        }
    }

    private static String route(Context context) {
        if (patchedIn(context)) {
            String name = microGName();
            switch (availability(context)) {
                case SUCCESS: return name;
                case SERVICE_DISABLED: return "none, GmsCore support is patched in and " + name + " is turned off";
                default: return "none, GmsCore support is patched in and " + name + " isn't installed" + profile() + otherMicroG(context);
            }
        }
        try {
            ApplicationInfo app = context.getPackageManager().getApplicationInfo(PLAY_SERVICES, 0);
            return app.enabled ? "Google Play services" : "none, Google Play services is turned off";
        } catch (PackageManager.NameNotFoundException missing) {
            return "none, no Google Play services";
        }
    }

    /**
     * The other MicroG, when that's the one installed. Morphe MicroG installs beside microG-RE rather than updating it, so
     * a phone can have the one this build wasn't patched for.
     */
    private static String otherMicroG(Context context) {
        boolean morphe = MORPHE_VENDOR.equals(chosenVendor());
        String other = morphe ? PACKAGE : MORPHE_VENDOR + ".android.gms";
        String otherName = morphe ? "microG-RE" : "Morphe MicroG";
        try {
            context.getPackageManager().getPackageInfo(other, PackageManager.MATCH_DISABLED_COMPONENTS);
        } catch (PackageManager.NameNotFoundException missing) {
            return "";
        }
        return ". " + otherName + " is, but this build was patched for " + microGName()
            + ": patch again with GmsCore support's MicroG option on " + otherName + ", or install " + microGName();
    }

    /** The Android user Messenger runs as. Each user gets its own uid range, and Samsung's Dual Messenger is user 95. */
    static int androidUser() {
        return android.os.Process.myUid() / 100000;
    }

    /**
     * Messenger in a second profile (Dual Messenger, a work profile) only sees the apps installed in that profile, so
     * a microG-RE in the main one doesn't count there (#420).
     */
    private static String profile() {
        int user = androidUser();
        return user == 0 ? "" : " in this profile (Android user " + user + "), which only sees apps installed in it";
    }

    /**
     * Runs in place of Play services' availability check: success with microG-RE, missing without,
     * and disabled while microG-RE is turned off in Android's app settings, as Play services' own
     * check answers for itself.
     */
    public static int availability(Context context) {
        try {
            ApplicationInfo app = context.getPackageManager()
                    .getPackageInfo(microG(), PackageManager.MATCH_DISABLED_COMPONENTS).applicationInfo;
            return app != null && !app.enabled ? SERVICE_DISABLED : SUCCESS;
        } catch (PackageManager.NameNotFoundException missing) {
            return SERVICE_MISSING;
        }
    }

    /**
     * Runs first in androidx Credential Manager's framework provider. True while microG-RE is
     * installed: the provider then answers unavailable, because Android hands Google's requests to
     * Google's own Play services, and androidx falls back to the Play services provider the patch
     * points at microG-RE. False without microG-RE, so the provider answers for itself and a
     * password manager can still offer a saved login. The provider is handed no Context, so this
     * reads the one the settings provider stored at startup, and answers false before it has.
     */
    public static boolean signsInThroughMicroG() {
        Context context = Settings.appContext;
        return context != null && availability(context) == SUCCESS;
    }

    /**
     * Runs in Messenger's push receiver right before it compares the certificate of the app that owns Cloud Messaging's
     * send permission with Google's own two. The patch renames that permission to this build's MicroG's, so the owner
     * is MicroG, its certificate is never Google's, and every push MicroG delivered was dropped. True when that
     * permission belongs to this build's MicroG package and only apps signed like it can hold it: Android then lets the
     * push in only from MicroG, and it goes on to the Firebase receiver the way Play services' does. False otherwise,
     * and Messenger's own check decides as before.
     */
    public static boolean trustsPush(Context context) {
        if (context == null) return false;
        try {
            PermissionInfo send = context.getPackageManager().getPermissionInfo(chosenVendor() + SEND_PERMISSION, 0);
            return microG().equals(send.packageName)
                    && (send.protectionLevel & PermissionInfo.PROTECTION_MASK_BASE) == PermissionInfo.PROTECTION_SIGNATURE;
        } catch (PackageManager.NameNotFoundException | RuntimeException missing) {
            // No such permission, or a package manager that stopped answering: Messenger's own check decides.
            return false;
        }
    }

    /**
     * The version Firebase's push token cache saves and compares, in place of Messenger's alone. A token works only with
     * the MicroG install that gave it out, and Firebase keeps one until Messenger's version changes or it's a week old,
     * which patching again for the other MicroG never changes. So the version carries when that MicroG was installed,
     * which an update of it keeps. Without a Context or the MicroG, it's Messenger's version as it was.
     */
    static String pushTokenVersion(String appVersion) {
        Context context = Settings.appContext;
        if (context == null || appVersion == null) return appVersion;
        try {
            return appVersion + TOKEN_VERSION_SEPARATOR + context.getPackageManager()
                    .getPackageInfo(microG(), PackageManager.MATCH_DISABLED_COMPONENTS).firstInstallTime;
        } catch (PackageManager.NameNotFoundException | RuntimeException missing) {
            return appVersion;
        }
    }

    /** Runs in place of Firebase's put of the app version it saves with a push token. */
    public static JSONObject putTokenVersion(JSONObject token, String key, Object appVersion) throws JSONException {
        return token.put(key, appVersion instanceof String ? pushTokenVersion((String) appVersion) : appVersion);
    }

    /**
     * Runs in place of Firebase's appVersion.equals(saved) on a cached push token, so a token another MicroG install gave
     * out reads as stale and Firebase asks the installed one for a new one. Before the settings provider stored a
     * Context, a token saved with this version of Messenger counts, whichever MicroG it came from.
     */
    public static boolean pushTokenVersionCurrent(String appVersion, String saved) {
        if (appVersion == null || saved == null) return false;
        if (Settings.appContext == null) {
            return saved.equals(appVersion) || saved.startsWith(appVersion + TOKEN_VERSION_SEPARATOR);
        }
        return saved.equals(pushTokenVersion(appVersion));
    }
}
