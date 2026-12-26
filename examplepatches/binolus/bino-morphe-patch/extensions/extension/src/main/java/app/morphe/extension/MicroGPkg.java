package app.morphe.extension;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Resolves the installed MicroG-RE package at runtime (v7: app.revanced.android.gms,
 * v8+: app.morphe.android.gms) and rewrites GMS strings to match it.
 * Patched bytecode calls rewrite() right after every bare com.google.android.gms
 * const-string (package name and auth action strings). The detected package is
 * cached per process; the fallback is not cached so installing MicroG later works.
 *
 * The patcher also rewrites this class (extension classes are merged before
 * patch execution), so the GMS_PACKAGE literal inside rewrite() itself gets a
 * rewrite() call inserted after it. The reentrancy guard in rewrite() makes
 * those inner calls return the string unchanged, which keeps the comparisons
 * correct and prevents infinite recursion.
 */
public final class MicroGPkg {
    // Runtime-assembled via StringBuilder, deliberately not a constant (see Javadoc).
    private static final String GMS_PACKAGE = new StringBuilder()
            .append("com").append('.').append("google")
            .append('.').append("android").append('.').append("gms").toString();
    private static final ThreadLocal<Boolean> IN_REWRITE = new ThreadLocal<>();
    private static final String V7_PACKAGE = "app.revanced.android.gms";
    private static final String V8_PACKAGE = "app.morphe.android.gms";
    private static String cachedPkg;

    private MicroGPkg() {}

    public static String pkg() {
        if (cachedPkg != null) return cachedPkg;
        Context ctx = appContext();
        if (ctx == null) return V7_PACKAGE;
        String found = null;
        try {
            PackageManager pm = ctx.getPackageManager();
            if (isInstalled(pm, V8_PACKAGE)) {
                found = V8_PACKAGE; // prefer v8+ when both are installed
            } else if (isInstalled(pm, V7_PACKAGE)) {
                found = V7_PACKAGE;
            }
        } catch (Throwable ignored) {}
        if (found == null) return V7_PACKAGE; // no MicroG installed yet: do not cache
        cachedPkg = found;
        return found;
    }

    /** For bare "com.google.android.gms" and "com.google.android.gms.<suffix>" strings. */
    public static String rewrite(String original) {
        if (original == null) return null;
        // Inner calls inserted by the patcher into this very class must be no-ops.
        if (Boolean.TRUE.equals(IN_REWRITE.get())) return original;
        try {
            IN_REWRITE.set(Boolean.TRUE);
            if (original.equals(GMS_PACKAGE)) return pkg();
            if (original.startsWith(GMS_PACKAGE + ".")) {
                return pkg() + original.substring(GMS_PACKAGE.length());
            }
            return original;
        } finally {
            IN_REWRITE.remove();
        }
    }

    private static Context appContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object app = activityThread.getMethod("currentApplication").invoke(null);
            if (app instanceof Application) return (Application) app;
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean isInstalled(PackageManager pm, String name) {
        try {
            pm.getPackageInfo(name, 0);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
