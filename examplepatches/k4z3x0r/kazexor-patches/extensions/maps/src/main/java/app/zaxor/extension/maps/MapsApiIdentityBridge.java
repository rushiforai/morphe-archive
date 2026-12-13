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
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;

import java.net.URLConnection;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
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
    private static final java.util.Set<Object> GRPC_PKG_KEYS =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Object, Boolean>());
    private static final java.util.Set<Object> GRPC_CERT_KEYS =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Object, Boolean>());
    private static volatile String runtimePackageName;

    private static final Map<MessageDigest, Integer> DIGEST_STATES =
            Collections.synchronizedMap(new WeakHashMap<MessageDigest, Integer>());
    private static volatile boolean anyDigestTracked = false;

    private static final long FINISH_SUPPRESS_WINDOW_MS = 500L;
    private static final ThreadLocal<Activity> SUPPRESSED_FINISH_ACTIVITY = new ThreadLocal<Activity>();
    private static final ThreadLocal<Long> SUPPRESSED_FINISH_DEADLINE_MS = new ThreadLocal<Long>();

    public static final String STOCK_GMS_PACKAGE = "com.google.android.gms";
    public static final String OFFICIAL_LOCATION_SERVICE_ACTION =
            "com.google.android.location.internal.GoogleLocationManagerService.START";
    public static final String OFFICIAL_LOCATION_SETTINGS_ACTION =
            "com.google.android.gms.location.settings.CHECK_SETTINGS";

    private static volatile Boolean stockGmsLocationAvailable = null;
    private static volatile String activeMicroGLocationFallbackPkg = null;
    private static final AtomicBoolean MICROG_PERM_PROMPTED = new AtomicBoolean(false);

    private static final String PREFS_AUTH_COMPAT = "zaxor_maps_auth_compat";
    private static final String KEY_CACHED_MAPS_API_KEY = "maps_pa_api_key";
    private static final String KEY_FALLBACK_ACTIVE = "microg_pa_fallback_active";
    private static final String KEY_FALLBACK_MICROG_FP = "microg_pa_fallback_fp";
    private static final int REWRITE_MODE_TO_API_KEY = 1;
    private static final int REWRITE_MODE_NEUTRALIZE_AUTH = 2;

    private static volatile Context appContext = null;
    private static volatile String cachedMicrogFingerprint = null;
    private static volatile String cachedMobileMapsApiKey = null;
    private static volatile boolean mobileMapsOAuthFallbackActive = false;
    private static final Map<Object, String> CRONET_BUILDER_URLS =
            Collections.synchronizedMap(new WeakHashMap<Object, String>());
    private static final Map<Object, Boolean> CRONET_BUILDER_HAS_API_KEY =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    private static final Map<Object, Integer> CRONET_BUILDER_AUTH_REWRITE =
            Collections.synchronizedMap(new WeakHashMap<Object, Integer>());
    private static final Map<Object, Boolean> CRONET_BLOCKED_TELEMETRY_BUILDERS =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    private MapsApiIdentityBridge() {}

    /** Captures this APK's own signing certificate DER bytes once on Application.onCreate(). */
    public static void initialize(Context ctx) {
        if (ctx == null || !INITIALIZED.compareAndSet(false, true)) return;
        try {
            Context appCtx = ctx.getApplicationContext();
            appContext = appCtx != null ? appCtx : ctx;
            PackageManager pm = appContext.getPackageManager();
            String pkg = appContext.getPackageName();
            if (pkg != null && !pkg.isEmpty()) runtimePackageName = pkg;
            if (pm != null && pkg != null && !pkg.isEmpty()) {
                List<byte[]> certs = collectSelfCertDerBytes(pm, pkg);
                if (!certs.isEmpty()) {
                    selfCertDerList = certs.toArray(new byte[0][]);
                    ZaxorMapsPrefs.recordHit("api_identity.init");
                }
            }
            restoreAuthCompatState(appContext);
        } catch (Throwable ignored) {}
    }

    private static void restoreAuthCompatState(Context ctx) {
        if (ctx == null) return;
        try {
            String fp = resolveInstalledMicrogFingerprint(ctx);
            cachedMicrogFingerprint = fp;
            android.content.SharedPreferences sp =
                    ctx.getSharedPreferences(PREFS_AUTH_COMPAT, Context.MODE_PRIVATE);
            String savedKey = sp.getString(KEY_CACHED_MAPS_API_KEY, null);
            if (savedKey != null && savedKey.startsWith("AIza")) {
                cachedMobileMapsApiKey = savedKey;
            }
            if (fp != null && !fp.isEmpty()
                    && sp.getBoolean(KEY_FALLBACK_ACTIVE, false)
                    && fp.equals(sp.getString(KEY_FALLBACK_MICROG_FP, null))) {
                mobileMapsOAuthFallbackActive = true;
                ZaxorMapsPrefs.recordHit("api_identity.microg_fallback_restored");
            }
        } catch (Throwable ignored) {}
    }

    private static String resolveInstalledMicrogFingerprint(Context ctx) {
        if (ctx == null) return null;
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm == null) return null;
            String[] candidates = {"app.revanced.android.gms", "app.morphe.android.gms"};
            for (String gmsPkg : candidates) {
                try {
                    PackageInfo pi = pm.getPackageInfo(gmsPkg, 0);
                    if (pi != null) {
                        long vc = (Build.VERSION.SDK_INT >= 28)
                                ? SigningInfoApi28.getLongVersionCode(pi)
                                : getLegacyVersionCode(pi);
                        return gmsPkg + ":" + vc;
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return null;
    }

    @SuppressWarnings("deprecation")
    private static long getLegacyVersionCode(PackageInfo pi) {
        return pi != null ? pi.versionCode : 0L;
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
        static long getLongVersionCode(PackageInfo pi) {
            return pi != null ? pi.getLongVersionCode() : 0L;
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

    /** Returns true when a Cronet URL targets Google Maps' private RPC / survey backends affected by MicroG project mismatch. */
    public static boolean isMobileMapsPrivateApiUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lo = url.toLowerCase(Locale.ROOT);
        return lo.contains("mobilemaps-pa")
                || lo.contains("geonavtiles.")
                || lo.contains("feedback-pa.googleapis.com");
    }

    private static boolean isMobileMapsPrimaryApiUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lo = url.toLowerCase(Locale.ROOT);
        return lo.contains("mobilemaps-pa") || lo.contains("geonavtiles.");
    }

    /** Returns true when a gRPC error description indicates a MicroG-RE OAuth project-mismatch rejection. */
    public static boolean isMicrogProjectMismatchError(String description) {
        if (description == null || description.isEmpty()) return false;
        return description.contains("Mobile Maps Private API has not been used")
                || description.contains("The API Key and the authentication credential are from different projects")
                || description.contains("mobilemaps-pa.googleapis.com/overview?project=");
    }

    /** Tracks Cronet BidirectionalStream / UrlRequest builders targeting Maps private APIs or blocked telemetry. */
    public static void registerCronetStreamBuilder(Object builder, String url) {
        if (builder == null || url == null) return;
        if (isMobileMapsPrivateApiUrl(url)) {
            CRONET_BUILDER_URLS.put(builder, url);
        } else if (MapsDeepPrivacyAndLocationEngine.isBlockedTelemetryUrl(url)) {
            CRONET_BLOCKED_TELEMETRY_BUILDERS.put(builder, Boolean.TRUE);
        }
    }

    /**
     * Observes gRPC Status descriptions to auto-detect MicroG-RE OAuth project-mismatch tokens
     * (e.g. MicroG-RE v7.5.0 AuthRequest.app() hijacking legacy 38918a45... to com.google.android.gms
     * project 745476177629) and seamlessly engage API-key fallback for Maps private RPCs.
     */
    public static void observeGrpcStatusDescription(String description) {
        if (!isMicrogProjectMismatchError(description)) return;
        boolean newlyActivated = !mobileMapsOAuthFallbackActive;
        mobileMapsOAuthFallbackActive = true;
        if (newlyActivated) {
            ZaxorMapsPrefs.recordHit("api_identity.microg_project_fallback");
            persistFallbackActive();
        }
    }

    private static void persistFallbackActive() {
        Context ctx = appContext;
        String fp = cachedMicrogFingerprint;
        if (ctx == null || fp == null || fp.isEmpty()) return;
        try {
            ctx.getSharedPreferences(PREFS_AUTH_COMPAT, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_FALLBACK_ACTIVE, true)
                    .putString(KEY_FALLBACK_MICROG_FP, fp)
                    .apply();
        } catch (Throwable ignored) {}
    }

    private static void persistMobileMapsApiKey(String apiKey) {
        Context ctx = appContext;
        if (ctx == null || apiKey == null || !apiKey.startsWith("AIza")) return;
        try {
            ctx.getSharedPreferences(PREFS_AUTH_COMPAT, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CACHED_MAPS_API_KEY, apiKey)
                    .apply();
        } catch (Throwable ignored) {}
    }

    /**
     * Normalizes Cronet header values and, when MicroG-RE project-mismatch fallback is active on
     * a Maps private RPC stream, transparently replaces poisoned {@code Authorization: Bearer}
     * headers with Google Maps' dynamically observed official {@code x-goog-api-key}.
     */
    public static String rewriteCronetHeaderValue(Object builder, String headerName, String value) {
        String normalized = normalizeHeaderValue(headerName, value);
        if (builder == null || headerName == null) return normalized;
        if (Boolean.TRUE.equals(CRONET_BLOCKED_TELEMETRY_BUILDERS.get(builder))
                && ZaxorMapsPrefs.deepTelemetryPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && ZaxorMapsPrefs.REMOVE_TELEMETRY) {
            if ("authorization".equalsIgnoreCase(headerName)
                    || "x-goog-api-key".equalsIgnoreCase(headerName)
                    || "cookie".equalsIgnoreCase(headerName)) {
                return "0";
            }
        }
        String url = CRONET_BUILDER_URLS.get(builder);
        if (url == null) return normalized;

        int len = headerName.length();
        if (len == 14 && "x-goog-api-key".equalsIgnoreCase(headerName)) {
            CRONET_BUILDER_HAS_API_KEY.put(builder, Boolean.TRUE);
            if (normalized != null && normalized.startsWith("AIza") && isMobileMapsPrimaryApiUrl(url)) {
                if (!normalized.equals(cachedMobileMapsApiKey)) {
                    cachedMobileMapsApiKey = normalized;
                    persistMobileMapsApiKey(normalized);
                }
            }
            return normalized;
        }
        if (len == 13 && "authorization".equalsIgnoreCase(headerName) && mobileMapsOAuthFallbackActive) {
            if (Boolean.TRUE.equals(CRONET_BUILDER_HAS_API_KEY.get(builder))) {
                CRONET_BUILDER_AUTH_REWRITE.put(builder, REWRITE_MODE_NEUTRALIZE_AUTH);
                ZaxorMapsPrefs.recordHit("api_identity.cronet_auth_neutralized");
                return "1";
            }
            String apiKey = cachedMobileMapsApiKey;
            if (apiKey != null && !apiKey.isEmpty()) {
                CRONET_BUILDER_HAS_API_KEY.put(builder, Boolean.TRUE);
                CRONET_BUILDER_AUTH_REWRITE.put(builder, REWRITE_MODE_TO_API_KEY);
                ZaxorMapsPrefs.recordHit("api_identity.cronet_auth_to_apikey");
                return apiKey;
            }
        }
        return normalized;
    }

    /** Paired header-name bridge for {@link #rewriteCronetHeaderValue(Object, String, String)}. */
    public static String rewriteCronetHeaderName(Object builder, String headerName) {
        if (builder == null || headerName == null) return headerName;
        if (Boolean.TRUE.equals(CRONET_BLOCKED_TELEMETRY_BUILDERS.get(builder))
                && ZaxorMapsPrefs.deepTelemetryPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && ZaxorMapsPrefs.REMOVE_TELEMETRY) {
            if ("authorization".equalsIgnoreCase(headerName)
                    || "x-goog-api-key".equalsIgnoreCase(headerName)
                    || "cookie".equalsIgnoreCase(headerName)) {
                return "x-zaxor-telemetry-blocked";
            }
        }
        if (headerName.length() == 13 && "authorization".equalsIgnoreCase(headerName)) {
            Integer mode = CRONET_BUILDER_AUTH_REWRITE.remove(builder);
            if (mode != null) {
                if (mode == REWRITE_MODE_TO_API_KEY) {
                    return "x-goog-api-key";
                }
                if (mode == REWRITE_MODE_NEUTRALIZE_AUTH) {
                    return "x-goog-maps-compat";
                }
            }
        }
        return headerName;
    }

    static boolean isMobileMapsOAuthFallbackActiveForTest() {
        return mobileMapsOAuthFallbackActive;
    }

    static void resetAuthCompatForTest() {
        appContext = null;
        cachedMicrogFingerprint = null;
        cachedMobileMapsApiKey = null;
        mobileMapsOAuthFallbackActive = false;
        CRONET_BUILDER_URLS.clear();
        CRONET_BUILDER_HAS_API_KEY.clear();
        CRONET_BUILDER_AUTH_REWRITE.clear();
        CRONET_BLOCKED_TELEMETRY_BUILDERS.clear();
    }

    public static void registerGrpcKeys(Object pkgKey, Object certKey) {
        if (pkgKey != null) GRPC_PKG_KEYS.add(pkgKey);
        if (certKey != null) GRPC_CERT_KEYS.add(certKey);
        ZaxorMapsPrefs.recordHit("api_identity.grpc_keys_reg");
    }

    /**
     * Normalizes gRPC {@code Metadata$Key} / generic header entries by exact registered key
     * identity (R8-safe even when {@code toString()} is stripped) or string fallback.
     */
    public static Object normalizeGenericHeaderValue(Object key, Object value) {
        if (key == null || !(value instanceof String)) return value;
        return normalizeGenericHeaderString(key, (String) value);
    }

    /**
     * Type-preserving {@link String}-returning variant for ART-verifier-safe instrumentation of
     * provably-{@code String} registers (eliminates {@code VerifyError} when the register is
     * subsequently read as {@code java.lang.String}).
     */
    public static String normalizeGenericHeaderString(Object key, String value) {
        if (key == null) return value;
        if (GRPC_PKG_KEYS.contains(key)) {
            ZaxorMapsPrefs.recordHit("api_identity.grpc_pkg");
            return OFFICIAL_PACKAGE;
        }
        if (GRPC_CERT_KEYS.contains(key)) {
            ZaxorMapsPrefs.recordHit("api_identity.grpc_cert");
            return formatCertHeaderLike(value);
        }
        String k = key.toString().toLowerCase(Locale.ROOT);
        if (k.contains("x-android-package")) {
            ZaxorMapsPrefs.recordHit("api_identity.grpc_pkg");
            return OFFICIAL_PACKAGE;
        }
        if (k.contains("x-android-cert")) {
            ZaxorMapsPrefs.recordHit("api_identity.grpc_cert");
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
        if (conn.getURL() != null && MapsDeepPrivacyAndLocationEngine.isBlockedTelemetryUrl(conn.getURL().toString())) {
            return;
        }
        conn.setRequestProperty(key, normalizeHeaderValue(key, value));
    }

    /** Static DEX bridge for {@link URLConnection#addRequestProperty(String, String)}. */
    public static void interceptAddRequestProperty(URLConnection conn, String key, String value) {
        if (conn == null) return;
        if (conn.getURL() != null && MapsDeepPrivacyAndLocationEngine.isBlockedTelemetryUrl(conn.getURL().toString())) {
            return;
        }
        conn.addRequestProperty(key, normalizeHeaderValue(key, value));
    }

    /** Scoped API-header package getter (injected only in X-Android-Package header builders). */
    public static String getApiPackageName(Context ctx) {
        ZaxorMapsPrefs.recordHit("api_identity.api_pkg");
        return OFFICIAL_PACKAGE;
    }

    public static String getOfficialApiPackage(String original) {
        ZaxorMapsPrefs.recordHit("api_identity.supplier_pkg");
        return OFFICIAL_PACKAGE;
    }

    public static String getOfficialApiCert(String original) {
        ZaxorMapsPrefs.recordHit("api_identity.supplier_cert");
        return formatCertHeaderLike(original);
    }

    /**
     * Ensures Manifest API-key lookups always resolve against the running APK's own package
     * even when {@code X-Android-Package} supplier returns {@link #OFFICIAL_PACKAGE}.
     */
    public static android.content.pm.ApplicationInfo getOwnApplicationInfo(
            PackageManager pm, String pkg, int flags) throws PackageManager.NameNotFoundException {
        if (pm == null) throw new PackageManager.NameNotFoundException(pkg);
        if (OFFICIAL_PACKAGE.equals(pkg) && runtimePackageName != null && !OFFICIAL_PACKAGE.equals(runtimePackageName)) {
            ZaxorMapsPrefs.recordHit("api_identity.apikey_own_pkg");
            return pm.getApplicationInfo(runtimePackageName, flags);
        }
        return pm.getApplicationInfo(pkg, flags);
    }

    /**
     * Scoped Bundle.putString bridge injected only in classes referencing
     * {@code androidPackageName} or {@code clientPackageName} so MicroG-RE / GmsCore
     * requests first-party OAuth tokens under {@link #OFFICIAL_PACKAGE}.
     */
    public static void interceptAuthBundlePutString(Bundle bundle, String key, String value) {
        if (bundle == null) return;
        if ("androidPackageName".equals(key) || "clientPackageName".equals(key)) {
            if (value != null && !OFFICIAL_PACKAGE.equals(value)) {
                ZaxorMapsPrefs.recordHit("api_identity.auth_pkg");
                bundle.putString(key, OFFICIAL_PACKAGE);
                return;
            }
        }
        bundle.putString(key, value);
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

    /** Returns true when a class name targets Google's Play Protect UncertifiedDeviceActivity wall. */
    public static boolean isUncertifiedDeviceClassName(String className) {
        if (className == null || className.isEmpty()) return false;
        return className.endsWith(".UncertifiedDeviceActivity")
                || "UncertifiedDeviceActivity".equals(className);
    }

    /** Returns true when an {@link Intent} launches Google's Play Protect UncertifiedDeviceActivity. */
    public static boolean isUncertifiedDeviceIntent(Intent intent) {
        if (intent == null) return false;
        ComponentName component = intent.getComponent();
        if (component != null && isUncertifiedDeviceClassName(component.getClassName())) {
            return true;
        }
        String action = intent.getAction();
        if (action != null && action.contains("UNCERTIFIED_DEVICE")) {
            return true;
        }
        try {
            Bundle extras = intent.getExtras();
            if (extras != null
                    && extras.containsKey("overrideNavBarColor")
                    && extras.containsKey("customCtaText")) {
                return true;
            }
        } catch (Throwable ignored) {
            // Unreadable custom Parcelable extras — not an UncertifiedDeviceActivity intent.
        }
        return false;
    }

    /**
     * Static DEX bridge for {@link Context#startActivity(Intent)} inside methods referencing
     * {@code UncertifiedDeviceActivity}. Blocks the Play Protect uncertified-device wall while
     * leaving all unrelated launches in merged R8 lambdas completely untouched.
     */
    public static void guardedStartActivity(Context ctx, Intent intent) {
        if (ctx == null) return;
        if (isUncertifiedDeviceIntent(intent)) {
            ZaxorMapsPrefs.recordHit("api_identity.uncertified_blocked");
            recordBlockedUncertifiedLaunch(ctx, SystemClock.uptimeMillis());
            return;
        }
        ctx.startActivity(intent);
    }

    /**
     * Static DEX bridge for {@link Context#startActivity(Intent, Bundle)} inside methods
     * referencing {@code UncertifiedDeviceActivity}.
     */
    public static void guardedStartActivityWithOptions(Context ctx, Intent intent, Bundle options) {
        if (ctx == null) return;
        if (isUncertifiedDeviceIntent(intent)) {
            ZaxorMapsPrefs.recordHit("api_identity.uncertified_blocked");
            recordBlockedUncertifiedLaunch(ctx, SystemClock.uptimeMillis());
            return;
        }
        ctx.startActivity(intent, options);
    }

    /**
     * Static DEX bridge for {@link Activity#finish()} inside methods referencing
     * {@code UncertifiedDeviceActivity}. Suppresses ONLY the immediate follow-up {@code finish()}
     * invoked on the same Activity right after blocking {@code UncertifiedDeviceActivity}.
     */
    public static void guardedFinish(Activity activity) {
        if (activity == null) return;
        if (shouldSuppressFollowUpFinish(activity, SystemClock.uptimeMillis())) {
            ZaxorMapsPrefs.recordHit("api_identity.uncertified_finish_suppressed");
            return;
        }
        activity.finish();
    }

    /** Static DEX bridge for {@link Activity#finishAffinity()} paired with {@link #guardedStartActivity}. */
    public static void guardedFinishAffinity(Activity activity) {
        if (activity == null) return;
        if (shouldSuppressFollowUpFinish(activity, SystemClock.uptimeMillis())) {
            ZaxorMapsPrefs.recordHit("api_identity.uncertified_finish_suppressed");
            return;
        }
        activity.finishAffinity();
    }

    /** Static DEX bridge for {@link Activity#finishAndRemoveTask()} paired with {@link #guardedStartActivity}. */
    public static void guardedFinishAndRemoveTask(Activity activity) {
        if (activity == null) return;
        if (shouldSuppressFollowUpFinish(activity, SystemClock.uptimeMillis())) {
            ZaxorMapsPrefs.recordHit("api_identity.uncertified_finish_suppressed");
            return;
        }
        activity.finishAndRemoveTask();
    }

    static void recordBlockedUncertifiedLaunch(Object caller, long nowMs) {
        if (caller instanceof Activity) {
            SUPPRESSED_FINISH_ACTIVITY.set((Activity) caller);
            SUPPRESSED_FINISH_DEADLINE_MS.set(nowMs + FINISH_SUPPRESS_WINDOW_MS);
        }
    }

    static boolean shouldSuppressFollowUpFinish(Activity activity, long nowMs) {
        Activity pending = SUPPRESSED_FINISH_ACTIVITY.get();
        Long deadline = SUPPRESSED_FINISH_DEADLINE_MS.get();
        if (pending == null || deadline == null) {
            return false;
        }
        if (nowMs > deadline) {
            clearSuppressedFinishForTest();
            return false;
        }
        if (pending == activity) {
            clearSuppressedFinishForTest();
            return true;
        }
        return false;
    }

    static void clearSuppressedFinishForTest() {
        SUPPRESSED_FINISH_ACTIVITY.remove();
        SUPPRESSED_FINISH_DEADLINE_MS.remove();
    }

    // -------------------------------------------------------------------------
    // Smart GMS Location Service Router (Fixes #84 MicroG-RE BAL & Null Fix)
    // -------------------------------------------------------------------------

    /**
     * Maps MicroG-RE / Morphe GmsCore location service actions back to their official
     * {@code com.google.android.gms} action names so FusedLocationProvider uses stock GMS
     * whenever real Google Play Services is installed on the device, eliminating Android 14–17
     * Background Activity Launch (BAL) blocks on MicroG-RE's {@code AskPermissionActivity} and
     * restoring sub-second Wi-Fi/Cell/GPS pinpointing indoors and outdoors (#84).
     */
    public static String resolveStockGmsLocationAction(String action) {
        if (action == null || action.isEmpty()) return null;
        if (action.endsWith(".android.location.internal.GoogleLocationManagerService.START")
                && !OFFICIAL_LOCATION_SERVICE_ACTION.equals(action)) {
            return OFFICIAL_LOCATION_SERVICE_ACTION;
        }
        if (action.endsWith(".android.gms.location.settings.CHECK_SETTINGS")
                && !OFFICIAL_LOCATION_SETTINGS_ACTION.equals(action)) {
            return OFFICIAL_LOCATION_SETTINGS_ACTION;
        }
        return null;
    }

    static boolean hasStockGmsLocationService(Context ctx) {
        Boolean cached = stockGmsLocationAvailable;
        if (cached != null) return cached;
        if (ctx == null) return false;
        boolean ok = false;
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm != null) {
                Intent probe = new Intent(OFFICIAL_LOCATION_SERVICE_ACTION);
                probe.setPackage(STOCK_GMS_PACKAGE);
                ResolveInfo ri = pm.resolveService(probe, 0);
                ok = ri != null && ri.serviceInfo != null && ri.serviceInfo.enabled;
            }
        } catch (Throwable ignored) {
            ok = false;
        }
        stockGmsLocationAvailable = ok;
        return ok;
    }

    /**
     * Rewrites MicroG-routed FusedLocationProvider bind intents to stock {@code com.google.android.gms}
     * when stock GMS is present; on de-Googled / MicroG-only ROMs keeps MicroG routing intact and
     * arms a foreground-safe permission check to bypass Android 14–17 BAL restrictions.
     */
    public static Intent routeLocationServiceIntent(Context ctx, Intent service) {
        if (service == null) return null;
        String action = service.getAction();
        String stockAction = resolveStockGmsLocationAction(action);
        if (stockAction == null) return service;

        if (hasStockGmsLocationService(ctx)) {
            Intent routed = new Intent(service);
            routed.setAction(stockAction);
            routed.setPackage(STOCK_GMS_PACKAGE);
            routed.setComponent(null);
            ZaxorMapsPrefs.recordHit("api_identity.location_stock_gms");
            return routed;
        }
        String pkg = service.getPackage();
        if (pkg != null && !pkg.isEmpty()) {
            activeMicroGLocationFallbackPkg = pkg;
        }
        ZaxorMapsPrefs.recordHit("api_identity.location_microg_fallback");
        return service;
    }

    /** Static DEX bridge for {@link Context#bindService(Intent, ServiceConnection, int)}. */
    public static boolean interceptBindService(Context ctx, Intent service, ServiceConnection conn, int flags) {
        if (ctx == null) return false;
        Intent effective = routeLocationServiceIntent(ctx, service);
        return ctx.bindService(effective, conn, flags);
    }

    /** Static DEX bridge for API 29+ {@link Context#bindService(Intent, int, Executor, ServiceConnection)}. */
    public static boolean interceptBindServiceExecutor(Context ctx, Intent service, int flags, Executor executor, ServiceConnection conn) {
        if (ctx == null) return false;
        Intent effective = routeLocationServiceIntent(ctx, service);
        if (Build.VERSION.SDK_INT >= 29) {
            return BindServiceApi29.bind(ctx, effective, flags, executor, conn);
        }
        return ctx.bindService(effective, conn, flags);
    }

    @TargetApi(29)
    private static final class BindServiceApi29 {
        private BindServiceApi29() {}

        static boolean bind(
                Context ctx, Intent service, int flags, Executor executor, ServiceConnection conn) {
            return ctx.bindService(service, flags, executor, conn);
        }
    }

    /**
     * On de-Googled ROMs without stock GMS where MicroG-RE handles location directly, launches
     * MicroG-RE's {@code AskPermissionActivity} once from the foreground {@link Activity} if
     * MicroG-RE lacks {@code ACCESS_FINE_LOCATION}, avoiding Android 14–17 BAL blocks.
     */
    public static void maybeRequestMicroGLocationFromForeground(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String microgPkg = activeMicroGLocationFallbackPkg;
        if (microgPkg == null || microgPkg.isEmpty()) return;
        if (Boolean.TRUE.equals(stockGmsLocationAvailable)) return;
        try {
            PackageManager pm = activity.getPackageManager();
            if (pm == null) return;
            int granted = pm.checkPermission(
                    android.Manifest.permission.ACCESS_FINE_LOCATION, microgPkg);
            if (granted == PackageManager.PERMISSION_GRANTED) return;
            if (!MICROG_PERM_PROMPTED.compareAndSet(false, true)) return;
            Intent ask = new Intent();
            ask.setClassName(microgPkg, "org.microg.gms.location.manager.AskPermissionActivity");
            if (pm.resolveActivity(ask, 0) != null) {
                activity.startActivity(ask);
                ZaxorMapsPrefs.recordHit("api_identity.microg_fg_perm_prompt");
            }
        } catch (Throwable ignored) {}
    }

    public static String locationRouterSummary() {
        if (Boolean.TRUE.equals(stockGmsLocationAvailable)) return "stock_gms_fused";
        if (activeMicroGLocationFallbackPkg != null) return "microg_fallback(" + activeMicroGLocationFallbackPkg + ")";
        return "auto_unprobed";
    }

    static void resetLocationRouterForTest(Boolean stockGmsOverride) {
        stockGmsLocationAvailable = stockGmsOverride;
        activeMicroGLocationFallbackPkg = null;
        MICROG_PERM_PROMPTED.set(false);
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
