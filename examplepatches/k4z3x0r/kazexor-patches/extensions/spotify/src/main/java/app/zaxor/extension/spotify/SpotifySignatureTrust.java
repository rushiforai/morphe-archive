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

/**
 * Restores Spotify's official signing certificate identity (SHA-256 6505b181...e28ffd)
 * for self-package signature checks on re-signed builds (AdaptiveAuth, ClientIdentity, GMS).
 */
@SuppressWarnings("unused")
public final class SpotifySignatureTrust {

    public static final String STOCK_PACKAGE = "com.spotify.music";

    // Official com.spotify.music X.509 certificate (CN=Spotify, O=Spotify, Stockholm)
    // SHA-256: 6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd
    // SHA-1:   d6a6dced4a85f24204bf9505ccc1fce114cadb32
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
    private static final ThreadLocal<Boolean> LAST_QUERY_WAS_SELF = new ThreadLocal<>();

    private SpotifySignatureTrust() {
    }

    public static boolean isSpoofEnabled() {
        return SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.SPOOF_APK_SIGNATURE);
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
        if (!self || !isSpoofEnabled()) return;
        Signature sig = getSpotifySignature();
        if (sig != null) {
            info.signatures = new Signature[]{sig};
        }
    }

    public static Signature[] spoofSigners(Signature[] original) {
        if (!Boolean.TRUE.equals(LAST_QUERY_WAS_SELF.get()) || !isSpoofEnabled()) return original;
        Signature sig = getSpotifySignature();
        return sig != null ? new Signature[]{sig} : original;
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
