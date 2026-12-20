package dev.jason.gboardpatches.extension.packagerename;

import android.content.Context;
import android.content.pm.*;
import android.os.Bundle;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/** Decides whether the running Gboard package is official or built by our Package Rename patch. */
public final class GboardPackageIdentity {
    public static final String OFFICIAL_PACKAGE = "com.google.android.inputmethod.latin";
    public static final String IDENTITY_META_DATA_NAME = "dev.jason.gboardpatches.package_identity";
    static final String IDENTITY_PREFIX = "sha256:";
    private static volatile String cachedPackage;
    private static volatile boolean cachedSupported;
    private GboardPackageIdentity() { }

    public static boolean isSupported(Context ctx) {
        String pkg; try { pkg = ctx == null ? null : ctx.getPackageName(); } catch (Throwable ignored) { return false; }
        if (pkg == null || pkg.isEmpty()) return false;
        if (OFFICIAL_PACKAGE.equals(pkg)) return true;
        if (pkg.equals(cachedPackage)) return cachedSupported;
        boolean ok = isSupportedPackage(pkg, readIdentity(ctx, pkg));
        cachedSupported = ok; cachedPackage = pkg; return ok;
    }

    public static boolean isSupportedPackage(String pkg, String identity) {
        if (pkg == null || pkg.isEmpty()) return false;
        if (OFFICIAL_PACKAGE.equals(pkg)) return true;
        String exp = identityOf(pkg); return identity != null && exp != null && exp.equalsIgnoreCase(identity.trim());
    }

    public static String identityOf(String pkg) {
        if (pkg == null || pkg.isEmpty()) return null;
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(pkg.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(IDENTITY_PREFIX.length() + d.length * 2).append(IDENTITY_PREFIX);
            for (byte b : d) hex.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            return hex.toString();
        } catch (Throwable ignored) { return null; }
    }

    private static String readIdentity(Context ctx, String pkg) {
        try {
            PackageManager pm = ctx.getPackageManager(); if (pm == null) return null;
            ApplicationInfo info = pm.getApplicationInfo(pkg, PackageManager.GET_META_DATA);
            Bundle md = info == null ? null : info.metaData; Object v = md == null ? null : md.get(IDENTITY_META_DATA_NAME);
            return v == null ? null : String.valueOf(v);
        } catch (Throwable ignored) { return null; }
    }

    static void resetCacheForTest() { cachedPackage = null; cachedSupported = false; }
}
