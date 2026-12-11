/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.backup;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;

import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicReference;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Clean-room KazeXor circuit-breaker bridge routing Zalo's Maps Dynamite container lookup
 * to a cryptographically verified MicroG-RE or Morphe GmsCore provider.
 */
public final class MapsMicroG {

    private static final String TAG = "MapsMicroG";
    private static final String MAPS_CREATOR_CLASS = "com.google.android.gms.maps.internal.CreatorImpl";
    private static final String[] CANDIDATE_PROVIDERS = {
        "app.revanced.android.gms",
        "app.morphe.android.gms",
    };

    /**
     * Pinned SHA-256 certificate digests for trusted GmsCore/MicroG-RE providers:
     * 1. Official ReVanced GmsCore
     * 2. Official MicroG-RE (MorpheApp / WSTxda)
     */
    private static final byte[][] PINNED_SIGNER_SHA256 = new byte[][] {
        decodeHex("d732e4055c97f8d7a43170a6dc737dc71b6f3e0410940e1b3706c6ade1ff3488"),
        decodeHex("0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7"),
    };

    enum BridgePhase {
        IDLE,
        BOUND,
        CIRCUIT_OPEN,
    }

    private static final class BridgeSnapshot {
        final BridgePhase phase;
        final Context providerCtx;
        final Context hostAppCtx;

        BridgeSnapshot(BridgePhase phase, Context providerCtx, Context hostAppCtx) {
            this.phase = phase;
            this.providerCtx = providerCtx;
            this.hostAppCtx = hostAppCtx;
        }
    }

    private static final AtomicReference<BridgeSnapshot> STATE =
        new AtomicReference<>(new BridgeSnapshot(BridgePhase.IDLE, null, null));

    private MapsMicroG() { }

    static BridgePhase currentPhase() {
        return STATE.get().phase;
    }

    static void resetForTesting() {
        STATE.set(new BridgeSnapshot(BridgePhase.IDLE, null, null));
    }

    public static synchronized Context getMapsContext(Context hostContext) {
        if (hostContext == null) return null;
        BridgeSnapshot current = STATE.get();
        if (current.phase == BridgePhase.CIRCUIT_OPEN) {
            return null;
        }
        if (current.phase == BridgePhase.BOUND) {
            // Re-entry means Maps Dynamite failed after receiving our provider context; trip breaker cleanly.
            STATE.set(new BridgeSnapshot(BridgePhase.CIRCUIT_OPEN, null, null));
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "MicroG Maps creator failed initialization; circuit breaker opened to fall back to stock GMS");
            return null;
        }
        try {
            Context providerCtx = resolveVerifiedProviderContext(hostContext);
            if (providerCtx == null) {
                STATE.set(new BridgeSnapshot(BridgePhase.CIRCUIT_OPEN, null, null));
                return null;
            }
            Context appCtx = hostContext.getApplicationContext();
            Context resolvedHost = appCtx != null ? appCtx : hostContext;
            STATE.set(new BridgeSnapshot(BridgePhase.BOUND, providerCtx, resolvedHost));
            ZaxorLog.i(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Bound verified MicroG Maps module (" + providerCtx.getPackageName() + ")");
            return providerCtx;
        } catch (Throwable err) {
            STATE.set(new BridgeSnapshot(BridgePhase.CIRCUIT_OPEN, null, null));
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "MicroG Maps bridge threw unexpectedly; circuit breaker opened", err);
            return null;
        }
    }

    static Context hostContext() {
        BridgeSnapshot snap = STATE.get();
        return snap.phase == BridgePhase.BOUND ? snap.hostAppCtx : null;
    }

    private static Context resolveVerifiedProviderContext(Context host) {
        PackageManager pm = host.getPackageManager();
        if (pm == null) return null;
        for (String pkg : CANDIDATE_PROVIDERS) {
            try {
                ApplicationInfo info = pm.getApplicationInfo(pkg, 0);
                if (!info.enabled) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " is disabled");
                    continue;
                }
                if (!verifyProviderSignature(pm, pkg)) {
                    ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " rejected by SHA-256 cert pin");
                    continue;
                }
                Context remoteCtx = host.createPackageContext(
                    pkg,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY
                );
                remoteCtx.getClassLoader().loadClass(MAPS_CREATOR_CLASS);
                return remoteCtx;
            } catch (PackageManager.NameNotFoundException ignored) {
                // Probe next configured provider
            } catch (ClassNotFoundException noMaps) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " has no Maps module");
            } catch (Throwable err) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Provider " + pkg + " load fault", err);
            }
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static boolean verifyProviderSignature(PackageManager pm, String pkg) {
        if (pm == null || pkg == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                for (byte[] pinned : PINNED_SIGNER_SHA256) {
                    if (pm.hasSigningCertificate(pkg, pinned, PackageManager.CERT_INPUT_SHA256)) {
                        return true;
                    }
                }
                return false;
            }
            PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
            if (pi == null || pi.signatures == null || pi.signatures.length != 1 || pi.signatures[0] == null) {
                return false;
            }
            Signature sig = pi.signatures[0];
            byte[] sha256 = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray());
            return isTrustedCertDigest(sha256);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isTrustedCertDigest(byte[] sha256) {
        if (sha256 == null || sha256.length != 32) return false;
        for (byte[] pinned : PINNED_SIGNER_SHA256) {
            if (MessageDigest.isEqual(sha256, pinned)) {
                return true;
            }
        }
        return false;
    }

    private static byte[] decodeHex(String hex) {
        int n = hex.length();
        byte[] bytes = new byte[n / 2];
        for (int i = 0; i < n; i += 2) {
            bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                | Character.digit(hex.charAt(i + 1), 16));
        }
        return bytes;
    }
}
