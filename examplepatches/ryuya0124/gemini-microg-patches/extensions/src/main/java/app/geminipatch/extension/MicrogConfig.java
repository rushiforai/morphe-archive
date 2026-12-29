package app.geminipatch.extension;

import android.accounts.AccountManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

/** Chooses one installed provider per application process. */
public final class MicrogConfig {
    public static String VENDOR = "app.revanced";
    public static String PACKAGE = "app.revanced.android.gms";
    public static String ACCESS = "app.revanced.gms.EXTENDED_ACCESS";
    public static String SERIES = "7.";
    public static String LABEL = "microG RE";
    public static String INSTALL_PATH = "/tag/7.6.2";
    public static String PREF_SUFFIX = "";
    private static boolean installed;

    public static synchronized void install(Context context) {
        if (installed) return;
        ApplicationInfo legacy = provider(context, "app.revanced.android.gms");
        ApplicationInfo morphe = provider(context, "app.morphe.android.gms");
        // Recommend 8.x on first install. Keep an existing disabled provider's settings reachable.
        boolean chooseNew = legacy == null || (!legacy.enabled && morphe != null);
        if (legacy != null && legacy.enabled && morphe != null && morphe.enabled) {
            try {
                chooseNew = AccountManager.get(context).getAccountsByType("app.revanced").length == 0
                    && AccountManager.get(context).getAccountsByType("app.morphe").length > 0;
            } catch (RuntimeException ignored) {
                // Keep 7.x if the account list is not yet visible.
            }
        }
        if (chooseNew) {
            VENDOR = "app.morphe";
            PACKAGE = "app.morphe.android.gms";
            ACCESS = "app.morphe.gms.EXTENDED_ACCESS";
            SERIES = "8.";
            LABEL = "Morphe MicroG";
            INSTALL_PATH = "/latest";
            PREF_SUFFIX = "_morphe8";
        }
        installed = true;
    }

    private static ApplicationInfo provider(Context context, String name) {
        try { return context.getPackageManager().getApplicationInfo(name, 0); }
        catch (PackageManager.NameNotFoundException missing) { return null; }
    }

    public static String route(String value) {
        if ("app.morphe".equals(VENDOR)) return value.replace("app.revanced", "app.morphe");
        return value;
    }
}
