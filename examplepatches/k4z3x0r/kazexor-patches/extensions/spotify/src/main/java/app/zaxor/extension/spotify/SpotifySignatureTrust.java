/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySignatureTrust.java
// Java 8 / Android API 26+ / Clean-room APK signature trust restoration for re-signed Spotify builds

package app.zaxor.extension.spotify;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.Build;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Restores Spotify's official signing certificate identity (SHA-256 6505b181...e28ffd)
 * for self-package signature checks on re-signed builds (AdaptiveAuth, ClientIdentity, GMS,
 * Android 13+ PackageInfoFlags, SigningInfo, and hasSigningCertificate).
 */
@SuppressWarnings("unused")
public final class SpotifySignatureTrust {

    public static final String STOCK_PACKAGE = "com.spotify.music";
    private static final int CERT_INPUT_RAW_X509 = 0;
    private static final int CERT_INPUT_SHA256 = 1;

    // Official com.spotify.music X.509 certificate (CN=Spotify, O=Spotify, Stockholm)
    // SHA-256: 6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd
    // SHA-1:   d6a6dced4a85f24204bf9505ccc1fce114cadb32
    private static final byte[] SPOTIFY_CERT_SHA256 = new byte[]{
            (byte) 0x65, (byte) 0x05, (byte) 0xb1, (byte) 0x81,
            (byte) 0x93, (byte) 0x33, (byte) 0x44, (byte) 0xf9,
            (byte) 0x38, (byte) 0x93, (byte) 0xd5, (byte) 0x86,
            (byte) 0xe3, (byte) 0x99, (byte) 0xb9, (byte) 0x46,
            (byte) 0x16, (byte) 0x18, (byte) 0x3f, (byte) 0x04,
            (byte) 0x34, (byte) 0x9c, (byte) 0xb5, (byte) 0x72,
            (byte) 0xa9, (byte) 0xe8, (byte) 0x1a, (byte) 0x33,
            (byte) 0x35, (byte) 0xe2, (byte) 0x8f, (byte) 0xfd
    };
    private static final String SPOTIFY_CERT_B64 =
            "MIIDdzCCAl+gAwIBAgIEZcrEsTANBgkqhkiG9w0BAQsFADBrMQswCQYDVQQGEwJT"
                    + "RTESMBAGA1UECBMJU3RvY2tob2xtMRIwEAYDVQQHEwlTdG9ja2hvbG0xEDAOBgNV"
                    + "BAoTB1Nwb3RpZnkxEDAOBgNVBAsTB0FuZHJvaWQxEDAOBgNVBAMTB1Nwb3RpZnkw"
                    + "IBcNMTQwNTI0MTY1ODU3WhgPMjI4ODAzMDgxNjU4NTdaMGsxCzAJBgNVBAYTAlNF"
                    + "MRIwEAYDVQQIEwlTdG9ja2hvbG0xEjAQBgNVBAcTCVN0b2NraG9sbTEQMA4GA1UE"
                    + "ChMHU3BvdGlmeTEQMA4GA1UECxMHQW5kcm9pZDEQMA4GA1UEAxMHU3BvdGlmeTCC"
                    + "ASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAJX8YiV3LYrV+fmNMaaPzRNa"
                    + "114m8fEpQwVGS8V6Bm3TdJLpEBAlPnSvcFa+myZR/Hrtojw1D9LW/Sxf3/cfi3ON"
                    + "qpdZmron2f1jodBIKSB62sUHfKYb7qdE3oW7UetCtoX6Gfdbt3nBI2A6erscTNdA"
                    + "XAbG4OvmVQS0ieBImd39fj0of7eKoA9xohlH17cgh9rcmhvexVuQaOhT79JZNfDo"
                    + "iKIlHqi6x8LOHuZcbkp3JsJHmcAdDQ2Lz6HTgCT0BpfUb1pJec16dBEhCv9qwHKf"
                    + "LOV0L6NC8pU4mkzdD+aHVjj0uvQqTazvWJK/V7UkMc4PAcZm5kNECIwniY6bVE0C"
                    + "AwEAAaMhMB8wHQYDVR0OBBYEFDHoNL1m/q17JuXy5qXA2WmGhW7uMA0GCSqGSIb3"
                    + "DQEBCwUAA4IBAQAcaqE9Ep9rk6q9+xB74TrIDYzvL4C94t+DV9UMMnMRGJg84eUh"
                    + "/GH2Q21UAdrONvLqLHKEoo81z1iEM7Joqd/Z3V6nVqlhne8DtKZAlk9MHOeJ8ET8"
                    + "BGFOsg08hWUGMZkch+HhxGq/F3fL9eoaOHK50gEq8473N9El25PvFUyExxfXboyI"
                    + "YiJaOka99i8mV9adF7iHx6kCLFTGQDQmY1GPEBMOw7l5V3PKJ6Wbue25/Nk/X0G7"
                    + "nvCNryxk+7IhwYXjZ0G6FEf4AulCdsfNoONj+FlpSlSf///nfjHBcVnjAP61Ssyv"
                    + "6cWRsRSeDGzNKGCVjxgZ0xeXMdJPPeP0k0gD";

    private static volatile byte[] cachedCertBytes;
    private static volatile Signature cachedSignature;
    private static final String PLAY_STORE_PACKAGE = "com.android.vending";
    private static final ThreadLocal<Boolean> LAST_QUERY_WAS_SELF = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> LAST_INSTALL_SOURCE_WAS_SELF = new ThreadLocal<>();
    private static final ThreadLocal<String> STAGED_PKG_ARG = new ThreadLocal<>();
    private static final ThreadLocal<byte[]> STAGED_CERT_ARG = new ThreadLocal<>();
    private static final ThreadLocal<Integer> STAGED_CERT_TYPE_ARG = new ThreadLocal<>();
    private static final ThreadLocal<Object> STAGED_RECV_ARG = new ThreadLocal<>();
    private static final Map<Object, Boolean> SELF_SIGNING_INFOS =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    private static final Map<Object, Boolean> SELF_INSTALL_SOURCES =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    private static final AtomicInteger SIG_PKG_HITS = new AtomicInteger(0);
    private static final AtomicInteger SIG_SIGNERS_HITS = new AtomicInteger(0);
    private static final AtomicInteger SIG_CERT_HITS = new AtomicInteger(0);
    private static final AtomicInteger SIG_INSTALLER_HITS = new AtomicInteger(0);

    private SpotifySignatureTrust() {
    }

    public static boolean isSpoofEnabled() {
        return SpotifySettings.isStandaloneOrEnabledIgnoringPause(SpotifyPatchFeature.SPOOF_APK_SIGNATURE);
    }

    public static boolean isSelfPackage(String pkgName) {
        if (pkgName == null || pkgName.isEmpty()) return false;
        if (STOCK_PACKAGE.equals(pkgName)) return true;
        Context ctx = SpotifySettings.getAppContext();
        return ctx != null && pkgName.equals(ctx.getPackageName());
    }

    public static byte[] getSpotifyCertBytes() {
        byte[] bytes = cachedCertBytes;
        if (bytes == null) {
            bytes = decodeBase64(SPOTIFY_CERT_B64);
            cachedCertBytes = bytes;
        }
        return bytes;
    }

    public static Signature getSpotifySignature() {
        Signature sig = cachedSignature;
        if (sig == null) {
            try {
                sig = new Signature(getSpotifyCertBytes());
                cachedSignature = sig;
            } catch (Throwable t) {
                SpotifyLogger.error("SpotifySignatureTrust init failed", t);
                return null;
            }
        }
        return sig;
    }

    @SuppressWarnings("deprecation")
    public static void spoofPackageInfo(PackageInfo info) {
        boolean self = info != null && isSelfPackage(info.packageName);
        LAST_QUERY_WAS_SELF.set(self);
        if (!self) return;
        if (Build.VERSION.SDK_INT >= 28) {
            Api28SigningInfoHelper.trackSelfSigningInfo(info, SELF_SIGNING_INFOS);
        }
        if (!isSpoofEnabled()) return;
        Signature sig = getSpotifySignature();
        if (sig != null) {
            info.signatures = new Signature[]{sig};
            SIG_PKG_HITS.incrementAndGet();
        }
    }

    public static Signature[] spoofSigners(Signature[] original) {
        return spoofSignersForInfo(null, original);
    }

    public static Signature[] spoofSignersStaged(Signature[] original) {
        Object recv = STAGED_RECV_ARG.get();
        STAGED_RECV_ARG.remove();
        return spoofSignersForInfo(recv, original);
    }

    public static Signature[] spoofSignersForInfo(Object signingInfo, Signature[] original) {
        if (!isSpoofEnabled()) return original;
        boolean matched = (signingInfo != null && Boolean.TRUE.equals(SELF_SIGNING_INFOS.get(signingInfo)))
                || Boolean.TRUE.equals(LAST_QUERY_WAS_SELF.get());
        if (!matched) return original;
        Signature sig = getSpotifySignature();
        if (sig != null) {
            SIG_SIGNERS_HITS.incrementAndGet();
            return new Signature[]{sig};
        }
        return original;
    }

    public static boolean spoofHasSigningCertificate(boolean original, String pkgName, byte[] cert, int type) {
        if (original || cert == null || !isSpoofEnabled() || !isSelfPackage(pkgName)) {
            return original;
        }
        boolean ok = false;
        if (type == CERT_INPUT_SHA256) {
            ok = Arrays.equals(SPOTIFY_CERT_SHA256, cert);
        } else if (type == CERT_INPUT_RAW_X509) {
            ok = Arrays.equals(getSpotifyCertBytes(), cert);
        }
        if (ok) SIG_CERT_HITS.incrementAndGet();
        return ok;
    }

    // High-register (v16+) single-register staging bridges for R8-inlined methods (Issue #179)
    public static void stageQueryPackage(String pkgName) {
        STAGED_PKG_ARG.set(pkgName);
    }

    public static void stageCertBytes(byte[] cert) {
        STAGED_CERT_ARG.set(cert);
    }

    public static void stageCertType(int type) {
        STAGED_CERT_TYPE_ARG.set(type);
    }

    public static void stageReceiverObject(Object recv) {
        STAGED_RECV_ARG.set(recv);
    }

    public static boolean spoofHasSigningCertificateStaged(boolean original) {
        String pkg = STAGED_PKG_ARG.get();
        byte[] cert = STAGED_CERT_ARG.get();
        Integer typeObj = STAGED_CERT_TYPE_ARG.get();
        STAGED_PKG_ARG.remove();
        STAGED_CERT_ARG.remove();
        STAGED_CERT_TYPE_ARG.remove();
        return spoofHasSigningCertificate(original, pkg, cert, typeObj != null ? typeObj : -1);
    }

    public static String spoofInstallerPackageNameStaged(String original) {
        String pkg = STAGED_PKG_ARG.get();
        STAGED_PKG_ARG.remove();
        return spoofInstallerPackageName(original, pkg);
    }

    public static void trackInstallSourceInfoStaged(Object installSourceInfo) {
        String pkg = STAGED_PKG_ARG.get();
        STAGED_PKG_ARG.remove();
        trackInstallSourceInfo(installSourceInfo, pkg);
    }

    public static String spoofInstallSourcePackageNameStaged(String original) {
        Object recv = STAGED_RECV_ARG.get();
        STAGED_RECV_ARG.remove();
        return spoofInstallSourcePackageName(recv, original);
    }

    /**
     * Issue #176: Restores Play Store installer identity ("com.android.vending") for self-package
     * installer checks on sideloaded / Morphe-patched Spotify builds (Android 15+ anti-sideload guard).
     */
    public static String spoofInstallerPackageName(String original, String pkgName) {
        if (!isSpoofEnabled() || !isSelfPackage(pkgName)) {
            return original;
        }
        SIG_INSTALLER_HITS.incrementAndGet();
        return PLAY_STORE_PACKAGE;
    }

    public static void trackInstallSourceInfo(Object installSourceInfo, String pkgName) {
        boolean self = isSelfPackage(pkgName);
        LAST_INSTALL_SOURCE_WAS_SELF.set(self);
        if (self && installSourceInfo != null) {
            SELF_INSTALL_SOURCES.put(installSourceInfo, Boolean.TRUE);
        }
    }

    public static String spoofInstallSourcePackageName(Object installSourceInfo, String original) {
        if (!isSpoofEnabled()) {
            return original;
        }
        boolean matched = (installSourceInfo != null && Boolean.TRUE.equals(SELF_INSTALL_SOURCES.get(installSourceInfo)))
                || Boolean.TRUE.equals(LAST_INSTALL_SOURCE_WAS_SELF.get());
        if (matched) {
            SIG_INSTALLER_HITS.incrementAndGet();
            return PLAY_STORE_PACKAGE;
        }
        return original;
    }

    public static String formatDiagnosticSummary() {
        return "sig_pkg=" + SIG_PKG_HITS.get()
                + ", sig_info=" + SIG_SIGNERS_HITS.get()
                + ", sig_cert=" + SIG_CERT_HITS.get()
                + ", sig_inst=" + SIG_INSTALLER_HITS.get();
    }

    private static final class Api28SigningInfoHelper {
        private Api28SigningInfoHelper() {
        }

        static void trackSelfSigningInfo(PackageInfo info, Map<Object, Boolean> map) {
            try {
                Object si = info.signingInfo;
                if (si != null) {
                    map.put(si, Boolean.TRUE);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    static byte[] decodeBase64(String b64) {
        int len = b64.length();
        int pad = 0;
        if (len >= 2 && b64.charAt(len - 1) == '=') pad++;
        if (len >= 2 && b64.charAt(len - 2) == '=') pad++;
        int outLen = (len / 4) * 3 - pad;
        byte[] out = new byte[outLen];
        int o = 0;
        for (int i = 0; i < len; i += 4) {
            int c0 = b64Val(b64.charAt(i));
            int c1 = b64Val(b64.charAt(i + 1));
            int c2 = b64Val(b64.charAt(i + 2));
            int c3 = b64Val(b64.charAt(i + 3));
            int block = (c0 << 18) | (c1 << 12) | (c2 << 6) | c3;
            if (o < outLen) out[o++] = (byte) ((block >> 16) & 0xFF);
            if (o < outLen) out[o++] = (byte) ((block >> 8) & 0xFF);
            if (o < outLen) out[o++] = (byte) (block & 0xFF);
        }
        return out;
    }

    private static int b64Val(char c) {
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= 'a' && c <= 'z') return c - 'a' + 26;
        if (c >= '0' && c <= '9') return c - '0' + 52;
        if (c == '+') return 62;
        if (c == '/') return 63;
        return 0;
    }
}
