/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerSignature.java
// Independent KazeXor certificate & sibling IPC bridge for patched Messenger builds.

package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import java.security.MessageDigest;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Supplies stock Meta signing certificates for self-verification and same-key sibling IPC checks.
 */
public final class MessengerSignature {

    private static final String ORCA_PACKAGE = "com.facebook.orca";
    private static final String FB_PACKAGE = "com.facebook.katana";
    private static volatile List<Signature> cachedStockCerts;
    private static volatile String cachedOwnPackage;
    private static volatile Set<String> cachedSelfDigests;

    private MessengerSignature() {}

    /** Supplies stock certificate list for self-package and same-key sibling Facebook IPC calls. */
    public static List<Signature> originalSigners(PackageInfo info) {
        if (info == null) return Collections.emptyList();
        if (!isSelfOrSameKeySibling(info)) {
            return Collections.emptyList();
        }
        return stockCertList(info);
    }

    /** Supplies stock certificate array for FBNS self-verification checks. */
    public static Signature[] fbnsSigners(PackageInfo info, Signature[] observed) {
        if (info != null && isSelfOrSameKeySibling(info)) {
            List<Signature> stock = stockCertList(info);
            if (!stock.isEmpty()) {
                return stock.toArray(new Signature[0]);
            }
        }
        return observed;
    }

    /** Falls back to standard Android Activity launch when Meta family-signature verification rejects a link. */
    public static void familyLinkLaunched(boolean handled, Context context, Intent intent) {
        if (handled || context == null || intent == null) return;
        try {
            Intent launch = new Intent(intent);
            launch.setPackage(null);
            if (!(context instanceof Activity)) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(launch);
        } catch (Throwable ignored) {
            // Safe no-op if no external handler is installed.
        }
    }

    static String ownPackage() {
        String pkg = cachedOwnPackage;
        if (pkg != null) return pkg;
        Context app = MessengerSettings.getAppContext();
        if (app != null) {
            pkg = app.getPackageName();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            String proc = Application.getProcessName();
            if (proc != null && !proc.isEmpty()) {
                int colon = proc.indexOf(':');
                pkg = colon > 0 ? proc.substring(0, colon) : proc;
            }
        }
        if (pkg == null || pkg.isEmpty()) {
            pkg = ORCA_PACKAGE;
        }
        cachedOwnPackage = pkg;
        return pkg;
    }

    @SuppressWarnings("deprecation")
    private static List<Signature> stockCertList(PackageInfo info) {
        List<Signature> list = cachedStockCerts;
        if (list != null) return list;
        if (info != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
                Signature[] sigs = info.signingInfo.hasMultipleSigners()
                        ? info.signingInfo.getApkContentsSigners()
                        : info.signingInfo.getSigningCertificateHistory();
                if (sigs != null && sigs.length > 0) {
                    list = Arrays.asList(sigs);
                    cachedStockCerts = list;
                    return list;
                }
            }
            if (info.signatures != null && info.signatures.length > 0) {
                list = Arrays.asList(info.signatures);
                cachedStockCerts = list;
                return list;
            }
        }
        return Collections.emptyList();
    }

    private static boolean isSelfOrSameKeySibling(PackageInfo info) {
        String pkg = info.packageName;
        if (pkg == null) return false;
        String own = ownPackage();
        if (pkg.equals(own) || pkg.equals(ORCA_PACKAGE)) {
            return true;
        }
        if (!pkg.equals(FB_PACKAGE)) {
            return false;
        }
        Set<String> selfDigests = resolveSelfDigests();
        if (selfDigests.isEmpty()) return false;
        Set<String> targetDigests = extractCertDigests(info);
        for (String d : targetDigests) {
            if (selfDigests.contains(d)) return true;
        }
        return false;
    }

    @SuppressWarnings("deprecation")
    private static Set<String> resolveSelfDigests() {
        Set<String> cached = cachedSelfDigests;
        if (cached != null) return cached;
        Context app = MessengerSettings.getAppContext();
        if (app == null) return Collections.emptySet();
        try {
            PackageManager pm = app.getPackageManager();
            int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? PackageManager.GET_SIGNING_CERTIFICATES
                    : PackageManager.GET_SIGNATURES;
            PackageInfo selfInfo = pm.getPackageInfo(ownPackage(), flags);
            Set<String> digests = extractCertDigests(selfInfo);
            cachedSelfDigests = digests;
            return digests;
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    @SuppressWarnings("deprecation")
    private static Set<String> extractCertDigests(PackageInfo info) {
        Set<String> out = new HashSet<>();
        Signature[] sigs = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
            SigningInfo si = info.signingInfo;
            sigs = si.hasMultipleSigners() ? si.getApkContentsSigners() : si.getSigningCertificateHistory();
        } else if (info.signatures != null) {
            sigs = info.signatures;
        }
        if (sigs == null) return out;
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            for (Signature s : sigs) {
                if (s == null) continue;
                byte[] digest = sha.digest(s.toByteArray());
                StringBuilder hex = new StringBuilder(digest.length * 2);
                for (byte b : digest) {
                    hex.append(Character.forDigit((b >>> 4) & 0xF, 16));
                    hex.append(Character.forDigit(b & 0xF, 16));
                }
                out.add(hex.toString());
            }
        } catch (Throwable ignored) {
            // Ignore digest failure.
        }
        return out;
    }
}
