package app.morphe.extension.mfp.patches;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;

import app.morphe.extension.shared.Logger;

/**
 * The sign-in code finds the app's sign-in data provider by its original authority,
 * "io.uacf.identity.provider.myfitnesspal". "Clone app" and "Allow side-by-side install"
 * rename that provider, so sign-in would fail. This returns the authority the app declares.
 */
@SuppressWarnings("unused")
public final class IdentityProviderPatch {
    private static final String IDENTITY_PROVIDER_AUTHORITY = "io.uacf.identity.provider.myfitnesspal";

    private static volatile String declaredAuthority;

    /**
     * Injection point.
     *
     * @return The authority this app declares for the sign-in data provider,
     *         or the given authority if it is not the sign-in data provider.
     */
    public static String authority(String authority) {
        if (!IDENTITY_PROVIDER_AUTHORITY.equals(authority)) return authority;
        String declared = declaredAuthority;
        if (declared == null) {
            declared = findDeclaredAuthority(authority);
            // Not cached when it could not be looked up yet, so a later call tries again.
            if (declared == null) return authority;
            declaredAuthority = declared;
        }
        return declared;
    }

    /**
     * The app's own provider authority that contains the original one, renamed or not.
     *
     * @return The authority, the original one if no provider declares it, or null if the app
     *         context is not available yet.
     */
    private static String findDeclaredAuthority(String original) {
        try {
            Context context = context();
            if (context == null) return null;
            ProviderInfo[] providers = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), PackageManager.GET_PROVIDERS).providers;
            if (providers != null) {
                for (ProviderInfo provider : providers) {
                    if (provider.authority == null) continue;
                    for (String declared : provider.authority.split(";")) {
                        if (declared.contains(original)) return declared;
                    }
                }
            }
            Logger.printDebug(() -> "Sign-in data provider not found, using " + original);
        } catch (Exception ex) {
            Logger.printException(() -> "findDeclaredAuthority failure", ex);
        }
        return original;
    }

    /**
     * The app context. The sign-in data provider asks for its authority while the app starts,
     * before the extension context is set, so this uses the Application that Android is starting.
     */
    private static Context context() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application != null) return (Context) application;
        } catch (Exception ex) {
            Logger.printException(() -> "currentApplication failure", ex);
        }
        return null;
    }
}
