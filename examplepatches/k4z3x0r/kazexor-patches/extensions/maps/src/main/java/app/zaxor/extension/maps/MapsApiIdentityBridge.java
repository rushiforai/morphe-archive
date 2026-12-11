/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsApiIdentityBridge.java
// Java / Android API 26+ / 100% Clean-Room Maps API Header & Self-Certificate Digest Identity Bridge
package app.zaxor.extension.maps;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;

import java.net.URLConnection;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 100% clean-room KazeXor Google Maps API identity bridge (fixes #84 &amp; #85).
 *
 * <p>When Google Maps is re-signed or installed as a side-by-side Clone package
 * ({@code com.google.android.apps.maps.x0r}), Google's tile/Paint/Search/Directions RPC backends
 * reject requests carrying a non-official {@code X-Android-Package} or {@code X-Android-Cert}
 * header (or SHA-1/SHA-256 certificate digest computed from the re-signed APK certificate).
 *
 * <p>This bridge remains active even under Master Pause because map tile and search connectivity
 * are core app survivability requirements, uses zero reflection, and only transforms:
 * <ol>
 *   <li>Outgoing HTTP/Cronet/URLConnection {@code X-Android-Package} and {@code X-Android-Cert}
 *       header values.</li>
 *   <li>{@link MessageDigest} SHA-1 / SHA-256 hashes computed strictly over this APK's own signing
 *       certificate DER bytes (leaving all TLS, file, and unrelated digests 100% untouched).</li>
 * </ol>
 */
public final class MapsApiIdentityBridge {
    public static final String OFFICIAL_PACKAGE = "com.google.android.apps.maps";
    public static final String OFFICIAL_SHA1_LOWER = "38918a453d07199354f8b19af05ec6562ced5788";
    public static final String OFFICIAL_SHA1_UPPER = "38918A453D07199354F8B19AF05EC6562CED5788";
    public static final String OFFICIAL_SHA1_COLON_UPPER =
            "38:91:8A:45:3D:07:19:93:54:F8:B1:9A:F0:5E:C6:56:2C:ED:57:88";
    public static final String OFFICIAL_SHA1_COLON_LOWER =
            "38:91:8a:45:3d:07:19:93:54:f8:b1:9a:f0:5e:c6:56:2c:ed:57:88";
    public static final String OFFICIAL_SHA256_LOWER =
            "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83";
    public static final String OFFICIAL_SHA256_UPPER =
            "F0FD6C5B410F25CB25C3B53346C8972FAE30F8EE7411DF910480AD6B2D60DB83";
    public static final String OFFICIAL_SHA256_COLON_UPPER =
            "F0:FD:6C:5B:41:0F:25:CB:25:C3:B5:33:46:C8:97:2F:AE:30:F8:EE:74:11:DF:91:04:80:AD:6B:2D:60:DB:83";
    public static final String OFFICIAL_SHA256_COLON_LOWER =
            "f0:fd:6c:5b:41:0f:25:cb:25:c3:b5:33:46:c8:97:2f:ae:30:f8:ee:74:11:df:91:04:80:ad:6b:2d:60:db:83";

    private static final byte[] OFFICIAL_SHA1_BYTES = decodeHex(OFFICIAL_SHA1_LOWER);
    private static final byte[] OFFICIAL_SHA256_BYTES = decodeHex(OFFICIAL_SHA256_LOWER);

    private static final int DIGEST_STATE_ONLY_SELF_CERT = 1;
    private static final int DIGEST_STATE_OTHER_DATA = 2;

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static volatile byte[][] selfCertDerList = new byte[0][];

    private static final Map<MessageDigest, Integer> DIGEST_STATES =
            Collections.synchronizedMap(new WeakHashMap<MessageDigest, Integer>());
    private static volatile boolean anyDigestTracked = false;

    private MapsApiIdentityBridge() {}

    /** Captures this APK's own signing certificate DER bytes once on Application.onCreate(). */
    public static void initialize(Context ctx) {
        if (ctx == null || !INITIALIZED.compareAndSet(false, true)) return;
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            if (pm == null || pkg == null || pkg.isEmpty()) return;
            List<byte[]> certs = collectSelfCertDerBytes(pm, pkg);
            if (!certs.isEmpty()) {
                selfCertDerList = certs.toArray(new byte[0][]);
                ZaxorMapsPrefs.recordHit("api_identity.init");
            }
        } catch (Throwable ignored) {}
    }

    private static List<byte[]> collectSelfCertDerBytes(PackageManager pm, String pkg) {
        List<byte[]> out = new ArrayList<>();
        try {
            Signature[] sigs = (Build.VERSION.SDK_INT >= 28)
                    ? SigningInfoApi28.getSignatures(pm, pkg)
                    : getLegacySignatures(pm, pkg);
            if (sigs != null) {
                for (Signature sig : sigs) {
                    if (sig == null) continue;
                    byte[] der = sig.toByteArray();
                    if (der != null && der.length > 0 && !containsBytes(out, der)) {
                        out.add(Arrays.copyOf(der, der.length));
                    }
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    @SuppressWarnings("deprecation")
    private static Signature[] getLegacySignatures(PackageManager pm, String pkg) {
        try {
            PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
            return pi != null ? pi.signatures : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @TargetApi(28)
    private static final class SigningInfoApi28 {
        private SigningInfoApi28() {}

        static Signature[] getSignatures(PackageManager pm, String pkg) {
            try {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES);
                if (pi == null) return null;
                SigningInfo info = pi.signingInfo;
                if (info == null) return getLegacySignatures(pm, pkg);
                Signature[] contents = info.getApkContentsSigners();
                Signature[] history = info.getSigningCertificateHistory();
                List<Signature> merged = new ArrayList<>();
                if (contents != null) {
                    Collections.addAll(merged, contents);
                }
                if (history != null) {
                    Collections.addAll(merged, history);
                }
                return merged.isEmpty() ? getLegacySignatures(pm, pkg) : merged.toArray(new Signature[0]);
            } catch (Throwable ignored) {
                return getLegacySignatures(pm, pkg);
            }
        }
    }

    // -------------------------------------------------------------------------
    // HTTP / Cronet / URLConnection / OkHttp Header Bridges
    // -------------------------------------------------------------------------

    /**
     * Normalizes {@code X-Android-Package} and {@code X-Android-Cert} header values to Google
     * Maps' official package identity and SHA-1 fingerprint; passes all other headers through
     * untouched in O(1) time.
     */
    public static String normalizeHeaderValue(String headerName, String value) {
        if (headerName == null) return value;
        int len = headerName.length();
        if (len == 17 && "X-Android-Package".equalsIgnoreCase(headerName)) {
            ZaxorMapsPrefs.recordHit("api_identity.header_pkg");
            return OFFICIAL_PACKAGE;
        }
        if (len == 14 && "X-Android-Cert".equalsIgnoreCase(headerName)) {
            ZaxorMapsPrefs.recordHit("api_identity.header_cert");
            return formatCertHeaderLike(value);
        }
        return value;
    }

    private static String formatCertHeaderLike(String original) {
        if (original == null || original.isEmpty()) return OFFICIAL_SHA1_UPPER;
        boolean hasColon = original.indexOf(':') >= 0;
        boolean hasLowerHex = false;
        boolean hasUpperHex = false;
        int hexCount = 0;
        for (int i = 0; i < original.length(); i++) {
            char c = original.charAt(i);
            if (c >= 'a' && c <= 'f') {
                hasLowerHex = true;
                hexCount++;
            } else if (c >= 'A' && c <= 'F') {
                hasUpperHex = true;
                hexCount++;
            } else if (c >= '0' && c <= '9') {
                hexCount++;
            }
        }
        boolean preferLower = hasLowerHex && !hasUpperHex;
        if (hexCount == 64) {
            if (hasColon) {
                return preferLower ? OFFICIAL_SHA256_COLON_LOWER : OFFICIAL_SHA256_COLON_UPPER;
            }
            return preferLower ? OFFICIAL_SHA256_LOWER : OFFICIAL_SHA256_UPPER;
        }
        if (hasColon) {
            return preferLower ? OFFICIAL_SHA1_COLON_LOWER : OFFICIAL_SHA1_COLON_UPPER;
        }
        return preferLower ? OFFICIAL_SHA1_LOWER : OFFICIAL_SHA1_UPPER;
    }

    /** Static DEX bridge for {@link URLConnection#setRequestProperty(String, String)}. */
    public static void interceptSetRequestProperty(URLConnection conn, String key, String value) {
        if (conn == null) return;
        conn.setRequestProperty(key, normalizeHeaderValue(key, value));
    }

    /** Static DEX bridge for {@link URLConnection#addRequestProperty(String, String)}. */
    public static void interceptAddRequestProperty(URLConnection conn, String key, String value) {
        if (conn == null) return;
        conn.addRequestProperty(key, normalizeHeaderValue(key, value));
    }

    /** Scoped API-header package getter (injected only in X-Android-Package header builders). */
    public static String getApiPackageName(Context ctx) {
        ZaxorMapsPrefs.recordHit("api_identity.api_pkg");
        return OFFICIAL_PACKAGE;
    }

    // -------------------------------------------------------------------------
    // Self-Certificate MessageDigest Identity Bridges
    // -------------------------------------------------------------------------

    /** Static DEX bridge for {@link MessageDigest#update(byte[])}. */
    public static void interceptUpdateBytes(MessageDigest md, byte[] input) {
        if (md == null) return;
        if (matchesSelfCert(input)) {
            synchronized (DIGEST_STATES) {
                Integer prev = DIGEST_STATES.get(md);
                DIGEST_STATES.put(md, prev == null ? DIGEST_STATE_ONLY_SELF_CERT : DIGEST_STATE_OTHER_DATA);
                anyDigestTracked = true;
            }
        } else if (anyDigestTracked) {
            synchronized (DIGEST_STATES) {
                if (DIGEST_STATES.containsKey(md)) {
                    DIGEST_STATES.put(md, DIGEST_STATE_OTHER_DATA);
                }
            }
        }
        md.update(input);
    }

    /** Static DEX bridge for {@link MessageDigest#update(byte[], int, int)}. */
    public static void interceptUpdateSlice(MessageDigest md, byte[] input, int offset, int len) {
        if (md == null) return;
        if (matchesSelfCertSlice(input, offset, len)) {
            synchronized (DIGEST_STATES) {
                Integer prev = DIGEST_STATES.get(md);
                DIGEST_STATES.put(md, prev == null ? DIGEST_STATE_ONLY_SELF_CERT : DIGEST_STATE_OTHER_DATA);
                anyDigestTracked = true;
            }
        } else if (anyDigestTracked) {
            synchronized (DIGEST_STATES) {
                if (DIGEST_STATES.containsKey(md)) {
                    DIGEST_STATES.put(md, DIGEST_STATE_OTHER_DATA);
                }
            }
        }
        md.update(input, offset, len);
    }

    /** Static DEX bridge for {@link MessageDigest#digest(byte[])}. */
    public static byte[] interceptDigestBytes(MessageDigest md, byte[] input) {
        if (md == null) return null;
        Integer prev = removeDigestState(md);
        if (prev == null && matchesSelfCert(input)) {
            byte[] official = resolveOfficialDigest(md.getAlgorithm());
            if (official != null) {
                md.reset();
                return official;
            }
        }
        return md.digest(input);
    }

    /** Static DEX bridge for {@link MessageDigest#digest()}. */
    public static byte[] interceptDigestFinal(MessageDigest md) {
        if (md == null) return null;
        Integer prev = removeDigestState(md);
        if (prev != null && prev == DIGEST_STATE_ONLY_SELF_CERT) {
            byte[] official = resolveOfficialDigest(md.getAlgorithm());
            if (official != null) {
                md.reset();
                return official;
            }
        }
        return md.digest();
    }

    /** Static DEX bridge for {@link MessageDigest#reset()}. */
    public static void interceptReset(MessageDigest md) {
        if (md == null) return;
        removeDigestState(md);
        md.reset();
    }

    private static Integer removeDigestState(MessageDigest md) {
        if (!anyDigestTracked) return null;
        synchronized (DIGEST_STATES) {
            Integer prev = DIGEST_STATES.remove(md);
            if (DIGEST_STATES.isEmpty()) {
                anyDigestTracked = false;
            }
            return prev;
        }
    }

    private static byte[] resolveOfficialDigest(String algorithm) {
        if (algorithm == null) return null;
        String norm = algorithm.trim().toUpperCase(Locale.ROOT);
        if ("SHA-1".equals(norm) || "SHA1".equals(norm)) {
            ZaxorMapsPrefs.recordHit("api_identity.digest_sha1");
            return Arrays.copyOf(OFFICIAL_SHA1_BYTES, OFFICIAL_SHA1_BYTES.length);
        }
        if ("SHA-256".equals(norm) || "SHA256".equals(norm)) {
            ZaxorMapsPrefs.recordHit("api_identity.digest_sha256");
            return Arrays.copyOf(OFFICIAL_SHA256_BYTES, OFFICIAL_SHA256_BYTES.length);
        }
        return null;
    }

    private static boolean matchesSelfCert(byte[] input) {
        if (input == null || input.length == 0) return false;
        byte[][] certs = selfCertDerList;
        for (byte[] cert : certs) {
            if (cert.length == input.length && Arrays.equals(cert, input)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesSelfCertSlice(byte[] input, int offset, int len) {
        if (input == null || offset < 0 || len <= 0 || offset + len > input.length) return false;
        byte[][] certs = selfCertDerList;
        for (byte[] cert : certs) {
            if (cert.length != len) continue;
            boolean same = true;
            for (int i = 0; i < len; i++) {
                if (cert[i] != input[offset + i]) {
                    same = false;
                    break;
                }
            }
            if (same) return true;
        }
        return false;
    }

    private static boolean containsBytes(List<byte[]> list, byte[] candidate) {
        for (byte[] existing : list) {
            if (Arrays.equals(existing, candidate)) return true;
        }
        return false;
    }

    static byte[] decodeHex(String hex) {
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(hex.charAt(i), 16);
            int lo = Character.digit(hex.charAt(i + 1), 16);
            out[i / 2] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    /** Pure-Java helper for unit tests to register a synthetic self-cert DER without Android PM. */
    static void setSelfCertsForTest(byte[]... certs) {
        if (certs == null || certs.length == 0) {
            selfCertDerList = new byte[0][];
        } else {
            byte[][] copy = new byte[certs.length][];
            for (int i = 0; i < certs.length; i++) {
                copy[i] = certs[i] != null ? Arrays.copyOf(certs[i], certs[i].length) : new byte[0];
            }
            selfCertDerList = copy;
        }
        synchronized (DIGEST_STATES) {
            DIGEST_STATES.clear();
            anyDigestTracked = false;
        }
    }
}
