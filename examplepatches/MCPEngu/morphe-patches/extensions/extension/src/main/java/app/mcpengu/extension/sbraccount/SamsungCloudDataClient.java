package app.mcpengu.extension.sbraccount;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.zip.GZIPInputStream;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyFactory;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;

/**
 * Self-contained HTTPS client for Samsung Cloud Storage Data API v3 ({@code /data/v3/}) with
 * Scsp Identity v2 registration/renewal, and automatic fallback to Data API v2 ({@code /data/v2/}).
 */
public final class SamsungCloudDataClient {
    private static final String TAG = "app.mcpengu.sbr.CloudSync";

    private static final String DEFAULT_API_URL = "https://api.samsungcloud.com";
    private static final String DEFAULT_PLAY_URL = "https://play.samsungcloud.com";
    private static final String ERS_URL_PRIMARY = "https://ers.samsungcloud.com/ers/v1/endpoints";
    private static final String ERS_URL_SECONDARY = "https://ers.samsungcloudplatform.com/ers/v1/endpoints";
    private static final String APP_ID = "4oe3617251";
    private static final String APP_VERSION = "31.0.2.63";
    private static final String APP_VERSION_CODE = "1310263502";
    private static final String SCSP_APP_ID = "c27bh39q4z";
    private static final String SCSP_APP_VERSION = "5.6.05.14";
    private static final String SDK_VERSION = "1.0.0";

    // Samsung Account app-based login (master userauth_token -> Samsung Cloud client token).
    private static final String SA_ENTRY_URL =
            "https://account.samsung.com/accounts/ANDROIDSDK/getEntryPoint";
    private static final String SA_SDK_APP_ID = "08fki92zu4";
    private static final String SA_LOGIN_CLIENT_ID = "yfrtglt53o";
    private static final String SA_LOGIN_REDIRECT_URI =
            "ms-app://s-1-15-2-4027708247-2189610-1983755848-2937435718-1578786913-2158692839-1974417358";
    private static final String KEY_SA_MASTER = "sa_userauth_token";
    private static final String KEY_SA_MASTER_HOST = "sa_userauth_host";
    private static final String KEY_SA_MASTER_LOGIN = "sa_userauth_login";
    private static final String KEY_SA_MASTER_TS = "sa_userauth_ts";
    private static final long SA_MASTER_TTL_MS = 12L * 60L * 60L * 1000L;
    private static final SecureRandom sSecureRandom = new SecureRandom();
    private static volatile long sMasterFlowFailUntilMs = 0L;

    private static final String PREF_NAME = "ss_scloud_identity";
    private static final String KEY_DVC_ID = "dvc_id";
    private static final String KEY_ACTIVATE_EXP = "activate_dvc_exp";
    private static final String KEY_CDID = "cdid";
    private static final String KEY_CDID_V2 = "cdid_v2";
    private static final String KEY_USER_TOKEN = "scsp_user_token";
    private static final String KEY_USER_TOKEN_EXP = "scsp_user_token_exp";
    private static final String KEY_HASHED_UID = "hashed_uid";
    private static final String KEY_ERS_DEFAULT_URL = "ers_default_url";
    private static final String KEY_ERS_PLAY_URL = "ers_play_url";
    private static final String KEY_ERS_EXP = "ers_exp";
    private static final String KEY_SCSP_V1_REG_ID = "scsp_v1_registration_id";
    private static final String KEY_SCSP_V1_TOKEN = "scsp_v1_token";
    private static final String KEY_SCSP_V1_TOKEN_EXP = "scsp_v1_token_exp";
    private static final String KEY_SCSP_V1_HASHED_UID = "scsp_v1_hashed_uid";
    private static final String SCSP_V1_CORE_VERSION = "1.0.1105";
    private static final long ERS_TTL_MS = 24L * 60L * 60L * 1000L;
    private static final long ERS_ERROR_TTL_MS = 2L * 60L * 60L * 1000L;

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 15000;

    private static final Set<String> sV3UnsupportedTables =
            Collections.synchronizedSet(new HashSet<>());
    private static final Set<String> sV2PermissionDeniedTables =
            Collections.synchronizedSet(new HashSet<>());
    private static volatile long sScspRegisterFailUntilMs = 0L;
    private static volatile String sScspRegisterFailToken = null;
    /**
     * Sticky verdict: the SCSP platform client ({@code c27bh39q4z}) rejected the browser-minted
     * access token with 401 "Unauthenticated for SA" (cross-app token binding), so later
     * registrations go straight to the browser's own app id instead of retrying the platform one.
     */
    private static volatile boolean sScspPlatformRejected = false;
    private static volatile long sActivateFailUntilMs = 0L;
    private static volatile String sActivateFailToken = null;

    public static final class HttpResult {
        public final int status;
        public final String body;

        public HttpResult(int status, String body) {
            this.status = status;
            this.body = body;
        }

        public boolean isSuccess() {
            return status >= 200 && status < 300;
        }
    }

    public static final class QueryDocumentsResult {
        public boolean hasNext;
        public long pagingStartedAt;
        public String nextPageToken;
        public final List<JSONObject> documents = new ArrayList<>();
        public final Map<String, String> downloadUrls = new HashMap<>();
    }

    public static final class QueryEventsResult {
        public boolean hasNext;
        public long checkPoint;
        public final List<JSONObject> updated = new ArrayList<>();
        public final List<String> deletedIds = new ArrayList<>();
        public final Map<String, String> downloadUrls = new HashMap<>();
    }

    public static final class ListV2Result {
        public boolean notFound;
        public String nextOffset;
        public long syncedTimestamp;
        public final List<String> updatedIds = new ArrayList<>();
        public final List<String> deletedIds = new ArrayList<>();
    }

    private SamsungCloudDataClient() {
    }

    public static void clearCachedIdentity(Context ctx) {
        sV3UnsupportedTables.clear();
        sV2PermissionDeniedTables.clear();
        clearTransientFailCaches();
        if (ctx == null) return;
        ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
        ctx.getSharedPreferences("samsungcloudsdk.preferences", Context.MODE_PRIVATE)
                .edit()
                .remove("dvcid_v3")
                .remove("expire_date")
                .apply();
    }

    static void clearTransientFailCaches() {
        sScspRegisterFailToken = null;
        sScspRegisterFailUntilMs = 0L;
        sActivateFailToken = null;
        sActivateFailUntilMs = 0L;
    }

    public static boolean isUsingV3(String tableName) {
        return TextUtils.isEmpty(tableName) || !sV3UnsupportedTables.contains(tableName);
    }

    public static void markV3Unsupported(String tableName) {
        if (!TextUtils.isEmpty(tableName)) {
            sV3UnsupportedTables.add(tableName);
        }
    }

    static void clearV3Unsupported(String tableName) {
        sV3UnsupportedTables.remove(tableName);
    }

    public static boolean isV2PermissionDenied(String tableName) {
        return !TextUtils.isEmpty(tableName) && sV2PermissionDeniedTables.contains(tableName);
    }

    public static void markV2PermissionDenied(String tableName) {
        if (!TextUtils.isEmpty(tableName)) {
            sV2PermissionDeniedTables.add(tableName);
        }
    }

    static void clearV2PermissionDenied(String tableName) {
        sV2PermissionDeniedTables.remove(tableName);
    }

    static boolean isPermissionDeniedResponse(int status, String body) {
        return status == 403;
    }

    public static boolean isV3CheckpointInvalid(HttpStatusException hse) {
        return hse != null && (hse.status == 400 || hse.status == 410);
    }

    static boolean isBadAccessTokenResponse(int status, String body) {
        if (status == 401) return true;
        if (status == 400 && body != null) {
            return body.contains("\"rcode\":19008")
                    || body.contains("Bad access token")
                    || body.contains("40100001")
                    || body.contains("Unauthenticated");
        }
        return false;
    }

    private static String describeAuthShape(Context ctx, SamsungAccountBridge.AccountAuthInfo auth) {
        int uidLen = (auth != null && auth.userId != null) ? auth.userId.length() : 0;
        boolean uidHasAt = (auth != null && auth.userId != null) && auth.userId.contains("@");
        int tokLen = (auth != null && auth.accessToken != null) ? auth.accessToken.length() : 0;
        int tokDots = 0;
        if (auth != null && auth.accessToken != null) {
            for (int i = 0; i < auth.accessToken.length(); i++) {
                if (auth.accessToken.charAt(i) == '.') tokDots++;
            }
        }
        boolean tokIsJwt = (auth != null && auth.accessToken != null) && auth.accessToken.startsWith("eyJ");
        String cc = ctx != null ? getCountry3(ctx) : "";
        return " [uidLen=" + uidLen + ", uidHasAt=" + uidHasAt + ", tokLen=" + tokLen
                + ", tokDots=" + tokDots + ", jwt=" + tokIsJwt + ", cc=" + cc + "]";
    }

    public static String optNullableString(JSONObject obj, String key) {
        if (obj == null || TextUtils.isEmpty(key) || !obj.has(key) || obj.isNull(key)) {
            return null;
        }
        String val = obj.optString(key, "");
        return TextUtils.isEmpty(val) ? null : val;
    }

    private static String buildUserAgent() {
        return Build.MODEL + "; " + Build.DISPLAY + "; Samsung Internet=" + APP_VERSION
                + "; android sdk=" + Build.VERSION.SDK_INT + ", sw=" + Build.VERSION.RELEASE + ";";
    }

    private static String generateStrongDeviceIdHash(String seed) {
        if (!TextUtils.isEmpty(seed)) {
            try {
                PBEKeySpec spec = new PBEKeySpec(
                        seed.toCharArray(),
                        "LINDOR".getBytes(StandardCharsets.UTF_8),
                        30,
                        128);
                byte[] encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                        .generateSecret(spec)
                        .getEncoded();
                if (encoded != null && encoded.length > 0) {
                    return encodeHex(encoded);
                }
            } catch (Throwable ignored) {
            }
        }
        String fallback = sha256Hex((seed != null ? seed : "").getBytes(StandardCharsets.UTF_8));
        return fallback.length() > 32 ? fallback.substring(0, 32) : fallback;
    }

    private static String getOrCreateCdid(Context ctx, SharedPreferences prefs) {
        String cdid = prefs.getString(KEY_CDID_V2, null);
        if (!TextUtils.isEmpty(cdid)) return cdid;
        String seed = null;
        try {
            seed = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Throwable ignored) {
        }
        if (TextUtils.isEmpty(seed)) {
            seed = UUID.randomUUID().toString();
        }
        cdid = generateStrongDeviceIdHash(seed);
        prefs.edit().putString(KEY_CDID_V2, cdid).apply();
        return cdid;
    }

    private static String getCountry3(Context ctx) {
        try {
            String iso3 = ctx.getResources().getConfiguration().getLocales().get(0).getISO3Country();
            if (!TextUtils.isEmpty(iso3)) return iso3;
        } catch (Throwable ignored) {
        }
        try {
            String iso3 = Locale.getDefault().getISO3Country();
            if (!TextUtils.isEmpty(iso3)) return iso3;
        } catch (Throwable ignored) {
        }
        return "USA";
    }

    private static volatile String[] sCachedEndpoints;
    private static volatile long sCachedEndpointsExpMs;
    private static volatile java.lang.reflect.Method sAcctPrefsGetString;
    private static volatile String sCachedDeviceId;

    private static boolean isTrustedHttpsUrl(String url) {
        return url != null && url.toLowerCase(Locale.US).startsWith("https://");
    }

    private static synchronized String[] resolveEndpoints(Context ctx) {
        long now = System.currentTimeMillis();
        if (sCachedEndpoints != null && sCachedEndpointsExpMs > now) {
            return sCachedEndpoints;
        }
        SharedPreferences prefs = ctx != null
                ? ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                : null;
        if (prefs != null) {
            long exp = prefs.getLong(KEY_ERS_EXP, 0L);
            String cachedDefault = prefs.getString(KEY_ERS_DEFAULT_URL, null);
            String cachedPlay = prefs.getString(KEY_ERS_PLAY_URL, null);
            if (exp > now && isTrustedHttpsUrl(cachedDefault) && isTrustedHttpsUrl(cachedPlay)) {
                String[] res = new String[]{cachedDefault, cachedPlay};
                sCachedEndpoints = res;
                sCachedEndpointsExpMs = exp;
                return res;
            }
        }

        Map<String, String> headers = new HashMap<>();
        headers.put("x-sc-app-id", SCSP_APP_ID);
        headers.put("x-sc-device-model", Build.MODEL != null ? Build.MODEL : "Android");
        headers.put("x-sc-os-type", "android");
        headers.put("x-sc-os-version", Integer.toString(Build.VERSION.SDK_INT));
        headers.put("x-sc-device-cc", getCountry3(ctx));
        headers.put("User-Agent", buildUserAgent());

        for (String ersUrl : new String[]{ERS_URL_PRIMARY, ERS_URL_SECONDARY}) {
            try {
                HttpResult res = executeHttp("GET", ersUrl, headers, null, null);
                if (res.isSuccess() && !TextUtils.isEmpty(res.body)) {
                    JSONObject json = new JSONObject(res.body);
                    String defUrl = optNullableString(json, "default");
                    String playUrl = optNullableString(json, "play");
                    if (isTrustedHttpsUrl(defUrl) && isTrustedHttpsUrl(playUrl)) {
                        long exp = now + ERS_TTL_MS;
                        if (prefs != null) {
                            prefs.edit()
                                    .putString(KEY_ERS_DEFAULT_URL, defUrl)
                                    .putString(KEY_ERS_PLAY_URL, playUrl)
                                    .putLong(KEY_ERS_EXP, exp)
                                    .apply();
                        }
                        String[] endpoints = new String[]{defUrl, playUrl};
                        sCachedEndpoints = endpoints;
                        sCachedEndpointsExpMs = exp;
                        return endpoints;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "ERS query failed for " + ersUrl, t);
            }
        }

        if (prefs != null) {
            prefs.edit()
                    .putString(KEY_ERS_DEFAULT_URL, DEFAULT_API_URL)
                    .putString(KEY_ERS_PLAY_URL, DEFAULT_PLAY_URL)
                    .putLong(KEY_ERS_EXP, now + ERS_ERROR_TTL_MS)
                    .apply();
        }
        return new String[]{DEFAULT_API_URL, DEFAULT_PLAY_URL};
    }

    private static String getApiBaseUrl(Context ctx) {
        return resolveEndpoints(ctx)[0];
    }

    static String getApiBaseUrlSafe(Context ctx) {
        try {
            String url = getApiBaseUrl(ctx);
            if (!TextUtils.isEmpty(url)) {
                return url;
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_API_URL;
    }

    private static String getPlayBaseUrl(Context ctx) {
        return resolveEndpoints(ctx)[1];
    }

    /**
     * Samsung Cloud SCSP Identity v1 — the generic Samsung-app cloud identity API.
     *
     * <p>The v2 {@code /identity/v2/user/register} endpoint only accepts Samsung Cloud's own
     * platform client ({@code c27bh39q4z}) and rejects the browser's OAuth client token with
     * 401/403. The v1 flow accepts any Samsung app's own OAuth access token: register under
     * the app's own client id, then mint a short-lived SCSP cloud bearer token that the
     * Data API v3 ({@code /data/v3/}) accepts as {@code Authorization: <type> <token>}.</p>
     */
    private static Map<String, String> scspV1Headers(
            Context ctx, SamsungAccountBridge.AccountAuthInfo auth, String cdid) {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", (Build.MODEL != null ? Build.MODEL : "Android")
                + "; ANDROID; com.sec.android.app.sbrowser=" + APP_VERSION
                + "; android sdk=" + Build.VERSION.SDK_INT
                + ", sw=" + Build.VERSION.RELEASE
                + "; core=" + SCSP_V1_CORE_VERSION);
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");
        headers.put("x-sc-app-id", APP_ID);
        headers.put("x-sc-cdid", cdid);
        headers.put("x-sc-access-token", auth.accessToken);
        headers.put("x-sc-uid", auth.userId);
        return headers;
    }

    /** Logs auth-server responses without ever echoing token values. */
    private static String summarizeAuthBody(String body) {
        if (TextUtils.isEmpty(body)) return "";
        try {
            JSONObject obj = new JSONObject(body);
            StringBuilder sb = new StringBuilder();
            for (String key : new String[]{"rcode", "rmsg", "error", "error_description", "message"}) {
                if (obj.has(key)) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(key).append('=').append(obj.optString(key));
                }
            }
            if (sb.length() > 0) return sb.toString();
            StringBuilder keys = new StringBuilder("keys=");
            java.util.Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (!"accessToken".equals(k)) keys.append(k).append(',');
            }
            return keys.toString();
        } catch (Throwable ignored) {
            return "bytes=" + body.length();
        }
    }

    private static String registerScspV1(
            Context ctx, SamsungAccountBridge.AccountAuthInfo auth, SharedPreferences prefs) {
        try {
            String cdid = getOrCreateCdid(ctx, prefs);
            JSONObject app = new JSONObject();
            app.put("version", APP_VERSION);
            String deviceType = "phone";
            try {
                TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
                if (tm != null && tm.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE) {
                    deviceType = "tablet";
                }
            } catch (Throwable ignored) {
            }
            JSONObject device = new JSONObject();
            device.put("osType", "android");
            device.put("osVersion", Integer.toString(Build.VERSION.SDK_INT));
            device.put("platformVersion", "80000");
            device.put("type", deviceType);
            device.put("countryCode", getCountry3(ctx));
            device.put("modelName", Build.MODEL != null ? Build.MODEL : "Android");
            device.put("alias", Build.MODEL != null ? Build.MODEL : "Android");
            device.put("osUserId", "0");
            JSONObject payload = new JSONObject();
            payload.put("app", app);
            payload.put("device", device);
            String url = getPlayBaseUrl(ctx) + "/identity/v1/register";
            HttpResult res = executeHttp("POST", url, scspV1Headers(ctx, auth, cdid),
                    payload.toString().getBytes(StandardCharsets.UTF_8),
                    "application/json;charset=UTF-8");
            Log.i(TAG, "Scsp v1 register status=" + res.status + " " + summarizeAuthBody(res.body));
            if (!res.isSuccess()) return null;
            String regId = optNullableString(new JSONObject(res.body), "registrationId");
            if (TextUtils.isEmpty(regId)) {
                Log.w(TAG, "Scsp v1 register returned no registrationId");
                return null;
            }
            return regId;
        } catch (Throwable t) {
            Log.w(TAG, "Scsp v1 register exception", t);
            return null;
        }
    }

    private static String issueScspV1Token(
            Context ctx, SamsungAccountBridge.AccountAuthInfo auth, SharedPreferences prefs) {
        try {
            String cdid = getOrCreateCdid(ctx, prefs);
            Map<String, String> headers = scspV1Headers(ctx, auth, cdid);
            headers.put("x-sc-app-version", APP_VERSION);
            String url = getPlayBaseUrl(ctx) + "/identity/v1/tokens";
            HttpResult res = executeHttp("POST", url, headers, null, null);
            Log.i(TAG, "Scsp v1 tokens status=" + res.status + " " + summarizeAuthBody(res.body));
            if (!res.isSuccess()) return null;
            JSONObject json = new JSONObject(res.body);
            String tokenType = optNullableString(json, "tokenType");
            String token = optNullableString(json, "accessToken");
            if (TextUtils.isEmpty(token)) {
                Log.w(TAG, "Scsp v1 tokens returned no accessToken");
                return null;
            }
            long now = System.currentTimeMillis();
            long expiresAt = json.optLong("expiresAt", 0L);
            if (expiresAt > 0L && expiresAt < 10_000_000_000L) {
                expiresAt *= 1000L; // epoch seconds -> millis
            }
            if (expiresAt <= now) {
                expiresAt = now + 3600_000L;
            }
            String bearer = (TextUtils.isEmpty(tokenType) ? "Bearer" : tokenType) + " " + token;
            prefs.edit()
                    .putString(KEY_SCSP_V1_TOKEN, bearer)
                    .putLong(KEY_SCSP_V1_TOKEN_EXP, expiresAt)
                    .apply();
            Log.i(TAG, "Scsp v1 token issued expiresInMs=" + Math.max(0L, expiresAt - now));
            return bearer;
        } catch (Throwable t) {
            Log.w(TAG, "Scsp v1 tokens exception", t);
            return null;
        }
    }

    private static String ensureScspV1BearerToken(
            Context ctx, SamsungAccountBridge.AccountAuthInfo auth, boolean forceRefresh) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String hashedUid = sha256Hex(auth.userId.getBytes(StandardCharsets.UTF_8));
        String storedHashedUid = prefs.getString(KEY_SCSP_V1_HASHED_UID, "");
        long now = System.currentTimeMillis();
        String cached = prefs.getString(KEY_SCSP_V1_TOKEN, null);
        long cachedExp = prefs.getLong(KEY_SCSP_V1_TOKEN_EXP, 0L);
        if (!forceRefresh
                && hashedUid.equals(storedHashedUid)
                && !TextUtils.isEmpty(cached)
                && cachedExp > now + 60_000L) {
            return cached;
        }
        String regId = prefs.getString(KEY_SCSP_V1_REG_ID, null);
        boolean sameUser = hashedUid.equals(storedHashedUid);
        if (TextUtils.isEmpty(regId) || !sameUser) {
            regId = registerScspV1(ctx, auth, prefs);
            if (TextUtils.isEmpty(regId)) return null;
            prefs.edit()
                    .putString(KEY_SCSP_V1_REG_ID, regId)
                    .putString(KEY_SCSP_V1_HASHED_UID, hashedUid)
                    .apply();
        }
        String bearer = issueScspV1Token(ctx, auth, prefs);
        if (TextUtils.isEmpty(bearer)) {
            // Registration may be stale (e.g. wiped server-side): re-register once and retry.
            prefs.edit().remove(KEY_SCSP_V1_REG_ID).remove(KEY_SCSP_V1_HASHED_UID).apply();
            String freshReg = registerScspV1(ctx, auth, prefs);
            if (!TextUtils.isEmpty(freshReg)) {
                prefs.edit()
                        .putString(KEY_SCSP_V1_REG_ID, freshReg)
                        .putString(KEY_SCSP_V1_HASHED_UID, hashedUid)
                        .apply();
                bearer = issueScspV1Token(ctx, auth, prefs);
            }
        }
        return bearer;
    }

    // ---- Samsung Account master userauth_token -> Samsung Cloud (c27bh39q4z) bearer --------

    /**
     * Runs the Samsung Account app-based login flow using the browser's live
     * {@code account.samsung.com} session (the {@code uat} cookie) to obtain the master
     * {@code userauth_token}; then mints a Samsung Account access token for the Samsung Cloud
     * client id ({@code c27bh39q4z}) and registers it with SCSP identity v2, which yields the
     * bearer the Data API v3 accepts.
     */
    private static String ensureMasterCloudBearerToken(
            Context ctx, SharedPreferences prefs, String browserHashedUid, String fallbackLoginId) {
        try {
            long now = System.currentTimeMillis();
            String loginId = !TextUtils.isEmpty(fallbackLoginId)
                    ? fallbackLoginId : prefs.getString(KEY_SA_MASTER_LOGIN, null);
            String master = prefs.getString(KEY_SA_MASTER, null);
            String host = prefs.getString(KEY_SA_MASTER_HOST, null);
            long ts = prefs.getLong(KEY_SA_MASTER_TS, 0L);
            if (!TextUtils.isEmpty(master) && !TextUtils.isEmpty(host)
                    && !TextUtils.isEmpty(loginId) && now - ts < SA_MASTER_TTL_MS) {
                String bearer = mintCloudBearerFromMaster(ctx, prefs, browserHashedUid,
                        host, master, loginId);
                if (!TextUtils.isEmpty(bearer)) {
                    return bearer;
                }
                Log.i(TAG, "Master flow: cached userauth_token rejected, re-running gate");
            }

            String cookies;
            try {
                cookies = app.mcpengu.extension.sbrextensions.SbxDevTools
                        .cookiesForDomain("account.samsung.com");
            } catch (Throwable t) {
                cookies = null;
            }
            if (TextUtils.isEmpty(cookies)) {
                Log.i(TAG, "Master flow: no account.samsung.com session cookies");
                return null;
            }
            String androidId = getSaAndroidId(ctx);
            String entryBody = saEntryPoint(ctx);
            if (TextUtils.isEmpty(entryBody)) {
                Log.w(TAG, "Master flow: entry point unavailable");
                return null;
            }
            JSONObject entry = new JSONObject(entryBody);
            String signInUri = optNullableString(entry, "signInURI");
            String pki = optNullableString(entry, "pkiPublicKey");
            String chk = optNullableString(entry, "chkDoNum");
            int iters = 200;
            try {
                String it = optNullableString(entry, "pbeKySpcIters");
                if (it != null) iters = Integer.parseInt(it);
            } catch (Throwable ignored) {
            }
            if (TextUtils.isEmpty(signInUri) || TextUtils.isEmpty(pki) || TextUtils.isEmpty(chk)) {
                Log.w(TAG, "Master flow: entry point incomplete");
                return null;
            }

            String verifier = base64UrlNoPad(randomStateBytes(48));
            String challenge = base64UrlNoPad(sha256OfString(verifier));
            String state = randomState(20);

            JSONObject svc = new JSONObject();
            svc.put("clientId", SA_LOGIN_CLIENT_ID);
            svc.put("code_challenge", challenge);
            svc.put("code_challenge_method", "S256");
            svc.put("competitorDeviceYNFlag",
                    "samsung".equalsIgnoreCase(Build.MANUFACTURER) ? "N" : "Y");
            svc.put("deviceInfo",
                    (Build.MANUFACTURER != null ? Build.MANUFACTURER : "samsung")
                            + "|com.android.chrome");
            svc.put("deviceModelID", Build.MODEL != null ? Build.MODEL : "Android");
            svc.put("deviceName", Build.MODEL != null ? Build.MODEL : "Android");
            svc.put("deviceOSVersion", Integer.toString(Build.VERSION.SDK_INT));
            svc.put("devicePhysicalAddressText", "ANID:" + androidId);
            svc.put("deviceType", "APP");
            svc.put("deviceUniqueID", androidId);
            svc.put("redirect_uri", SA_LOGIN_REDIRECT_URI);
            svc.put("replaceableClientConnectYN", "N");
            svc.put("replaceableClientId", "");
            svc.put("replaceableDevicePhysicalAddressText", "");
            svc.put("responseEncryptionType", "1");
            svc.put("responseEncryptionYNFlag", "Y");
            svc.put("scope", "");
            svc.put("state", state);
            svc.put("svcIptLgnID", "");

            String svcParam = encryptSaSvcParam(svc.toString(), pki, chk, iters);
            if (TextUtils.isEmpty(svcParam)) {
                Log.w(TAG, "Master flow: svcParam encryption failed");
                return null;
            }
            String gateUrl = signInUri + "?locale="
                    + URLEncoder.encode(Locale.getDefault().toString(), "UTF-8")
                    + "&svcParam=" + svcParam + "&mode=C";
            Map<String, String> gh = new HashMap<>();
            gh.put("Cookie", cookies);
            gh.put("Accept", "text/html,application/xhtml+xml");
            gh.put("User-Agent", "Mozilla/5.0 (Linux; Android " + Build.VERSION.RELEASE
                    + ") AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/31.0 Chrome/148.0.0.0 Mobile Safari/537.36");
            HttpResult gate = executeHttp("GET", gateUrl, gh, null, null);
            if (!gate.isSuccess() || TextUtils.isEmpty(gate.body)) {
                Log.w(TAG, "Master flow: gate status=" + gate.status);
                return null;
            }
            String redirectUri = null;
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("redirectURI\\s*=\\s*['\"]([^'\"]+)['\"]").matcher(gate.body);
            if (m.find()) redirectUri = m.group(1);
            if (TextUtils.isEmpty(redirectUri)) {
                Log.i(TAG, "Master flow: gate returned no redirect (session not signed in?)");
                return null;
            }
            if (TextUtils.isEmpty(loginId)) {
                java.util.regex.Matcher em = java.util.regex.Pattern
                        .compile("Continue with\\s+([^<\\s]+@[^<\\s]+)").matcher(gate.body);
                if (em.find()) loginId = em.group(1).trim();
            }
            if (TextUtils.isEmpty(loginId)) {
                Log.w(TAG, "Master flow: no login id available");
                return null;
            }

            Uri u = Uri.parse(redirectUri);
            String encState = u.getQueryParameter("state");
            String encCode = u.getQueryParameter("code");
            String encAuth = u.getQueryParameter("auth_server_url");
            if (TextUtils.isEmpty(encState) || TextUtils.isEmpty(encCode)
                    || TextUtils.isEmpty(encAuth)) {
                Log.w(TAG, "Master flow: redirect params missing");
                return null;
            }
            String respState = aesEcbDecryptHex(encState, state);
            String authCode = aesEcbDecryptHex(encCode, respState);
            String authHost = aesEcbDecryptHex(encAuth, respState);
            if (TextUtils.isEmpty(authCode) || TextUtils.isEmpty(authHost)) {
                Log.w(TAG, "Master flow: redirect decrypt failed");
                return null;
            }

            Map<String, String> authForm = new HashMap<>();
            authForm.put("grant_type", "authorization_code");
            authForm.put("serviceType", "M");
            authForm.put("code", authCode);
            authForm.put("client_id", SA_LOGIN_CLIENT_ID);
            authForm.put("code_verifier", verifier);
            authForm.put("username", loginId);
            authForm.put("physical_address_text", androidId);
            HttpResult authRes = saPostForm(
                    "https://" + authHost + "/auth/oauth2/authenticate", authForm);
            if (!authRes.isSuccess()) {
                Log.w(TAG, "Master flow: authenticate status=" + authRes.status
                        + " " + truncateBody(authRes.body));
                return null;
            }
            String newMaster = optNullableString(new JSONObject(authRes.body), "userauth_token");
            if (TextUtils.isEmpty(newMaster)) {
                Log.w(TAG, "Master flow: authenticate returned no userauth_token");
                return null;
            }
            prefs.edit()
                    .putString(KEY_SA_MASTER, newMaster)
                    .putString(KEY_SA_MASTER_HOST, authHost)
                    .putString(KEY_SA_MASTER_LOGIN, loginId)
                    .putLong(KEY_SA_MASTER_TS, System.currentTimeMillis())
                    .apply();
            Log.i(TAG, "Master flow: userauth_token obtained (len=" + newMaster.length()
                    + ", host=" + authHost + ")");
            return mintCloudBearerFromMaster(ctx, prefs, browserHashedUid, authHost, newMaster,
                    loginId);
        } catch (Throwable t) {
            Log.w(TAG, "Master flow exception", t);
            return null;
        }
    }

    private static String mintCloudBearerFromMaster(
            Context ctx, SharedPreferences prefs, String browserHashedUid,
            String authHost, String masterToken, String loginId) {
        try {
            String androidId = getSaAndroidId(ctx);
            String verifier = base64UrlNoPad(randomStateBytes(48));
            String challenge = base64UrlNoPad(sha256OfString(verifier));
            StringBuilder q = new StringBuilder();
            appendQuery(q, "response_type", "code");
            appendQuery(q, "serviceType", "M");
            appendQuery(q, "client_id", SCSP_APP_ID);
            appendQuery(q, "code_challenge_method", "S256");
            appendQuery(q, "childAccountSupported", "Y");
            appendQuery(q, "userauth_token", masterToken);
            appendQuery(q, "code_challenge", challenge);
            appendQuery(q, "physical_address_text", androidId);
            appendQuery(q, "scope", "");
            appendQuery(q, "login_id", loginId);
            Map<String, String> h = new HashMap<>();
            h.put("Accept", "application/json");
            h.put("User-Agent", buildUserAgent());
            HttpResult r = executeHttp("GET",
                    "https://" + authHost + "/auth/oauth2/v2/authorize?" + q, h, null, null);
            if (!r.isSuccess()) {
                Log.w(TAG, "Master flow: authorize status=" + r.status + " "
                        + truncateBody(r.body));
                return null;
            }
            String code = optNullableString(new JSONObject(r.body), "code");
            if (TextUtils.isEmpty(code)) {
                Log.w(TAG, "Master flow: authorize returned no code");
                return null;
            }
            Map<String, String> tf = new HashMap<>();
            tf.put("grant_type", "authorization_code");
            tf.put("code", code);
            tf.put("client_id", SCSP_APP_ID);
            tf.put("code_verifier", verifier);
            tf.put("physical_address_text", androidId);
            HttpResult tr = saPostForm("https://" + authHost + "/auth/oauth2/token", tf);
            if (!tr.isSuccess()) {
                Log.w(TAG, "Master flow: cloud token status=" + tr.status + " "
                        + truncateBody(tr.body));
                return null;
            }
            JSONObject tj = new JSONObject(tr.body);
            String cloudToken = optNullableString(tj, "access_token");
            String cloudUid = optNullableString(tj, "userId");
            if (TextUtils.isEmpty(cloudToken) || TextUtils.isEmpty(cloudUid)) {
                Log.w(TAG, "Master flow: cloud token response incomplete");
                return null;
            }
            return scspRegisterWithCloudToken(ctx, prefs, browserHashedUid, cloudToken, cloudUid);
        } catch (Throwable t) {
            Log.w(TAG, "Master flow: mint exception", t);
            return null;
        }
    }

    private static String scspRegisterWithCloudToken(
            Context ctx, SharedPreferences prefs, String browserHashedUid,
            String cloudToken, String cloudUid) throws Exception {
        String cdid = getOrCreateCdid(ctx, prefs);
        JSONObject app = new JSONObject();
        app.put("version", SCSP_APP_VERSION);
        app.put("sdkVersion", SDK_VERSION);
        JSONObject device = new JSONObject();
        device.put("osType", "android");
        device.put("osVersion", Integer.toString(Build.VERSION.SDK_INT));
        device.put("platformVersion", "80000");
        device.put("type", "phone");
        device.put("countryCode", getCountry3(ctx));
        device.put("modelName", Build.MODEL != null ? Build.MODEL : "Android");
        device.put("alias", Build.MODEL != null ? Build.MODEL : "Android");
        device.put("osUserId", "0");
        JSONObject payload = new JSONObject();
        payload.put("app", app);
        payload.put("device", device);
        String url = getPlayBaseUrl(ctx) + "/identity/v2/user/register?deviceCurrentTime="
                + System.currentTimeMillis();
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", buildUserAgent());
        headers.put("x-sc-app-id", SCSP_APP_ID);
        headers.put("x-sc-cdid", cdid);
        headers.put("x-sc-pdid", cdid);
        headers.put("x-sc-access-token", cloudToken);
        headers.put("x-sc-uid", cloudUid);
        HttpResult res = executeHttp("POST", url, headers,
                payload.toString().getBytes(StandardCharsets.UTF_8),
                "application/json;charset=UTF-8");
        if (!res.isSuccess()) {
            Log.w(TAG, "Master flow: scsp register status=" + res.status + " "
                    + truncateBody(res.body));
            return null;
        }
        JSONObject json = new JSONObject(res.body);
        String newDvcId = optNullableString(json, "dvcId");
        JSONArray tokens = json.optJSONArray("tokens");
        String bearer = null;
        long expMs = 0L;
        if (tokens != null) {
            for (int i = 0; i < tokens.length(); i++) {
                JSONObject t = tokens.optJSONObject(i);
                if (t != null && "user".equals(optNullableString(t, "type"))) {
                    String tok = optNullableString(t, "accessToken");
                    long expiresInSec = t.optLong("expiresIn", 3600L);
                    if (!TextUtils.isEmpty(tok)) {
                        bearer = tok.startsWith("Bearer ") ? tok : "Bearer " + tok;
                        expMs = System.currentTimeMillis() + expiresInSec * 1000L;
                    }
                    break;
                }
            }
        }
        if (TextUtils.isEmpty(bearer)) {
            Log.w(TAG, "Master flow: scsp register returned no user token");
            return null;
        }
        prefs.edit()
                .putString(KEY_DVC_ID, newDvcId != null ? newDvcId : "")
                .putString(KEY_USER_TOKEN, bearer)
                .putLong(KEY_USER_TOKEN_EXP, expMs)
                .putString(KEY_HASHED_UID, browserHashedUid)
                .apply();
        Log.i(TAG, "Master flow: scsp registered (dvcId=" + (newDvcId != null) + ", expSec="
                + Math.max(0L, (expMs - System.currentTimeMillis()) / 1000L) + ")");
        return bearer;
    }

    private static String saEntryPoint(Context ctx) {
        try {
            String iso2 = "";
            try {
                TelephonyManager tm =
                        (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
                if (tm != null) iso2 = tm.getNetworkCountryIso();
            } catch (Throwable ignored) {
            }
            if (TextUtils.isEmpty(iso2)) iso2 = "us";
            String url = SA_ENTRY_URL + "?countryCode=" + URLEncoder.encode(iso2, "UTF-8");
            Map<String, String> h = new HashMap<>();
            h.put("x-osp-appId", SA_SDK_APP_ID);
            h.put("Authorization", "Basic " + Base64.encodeToString(
                    SA_SDK_APP_ID.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
            h.put("Accept", "application/json");
            h.put("User-Agent", buildUserAgent());
            HttpResult r = executeHttp("GET", url, h, null, null);
            if (!r.isSuccess() || TextUtils.isEmpty(r.body)) return null;
            return r.body;
        } catch (Throwable t) {
            return null;
        }
    }

    private static HttpResult saPostForm(String url, Map<String, String> params)
            throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(URLEncoder.encode(e.getKey(), "UTF-8"));
            sb.append('=');
            String v = e.getValue() == null ? "" : e.getValue();
            sb.append(URLEncoder.encode(v, "UTF-8"));
        }
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("User-Agent", buildUserAgent());
        return executeHttp("POST", url, headers,
                sb.toString().getBytes(StandardCharsets.UTF_8),
                "application/x-www-form-urlencoded;charset=UTF-8");
    }

    private static void appendQuery(StringBuilder sb, String k, String v) {
        if (sb.length() > 0) sb.append('&');
        try {
            sb.append(URLEncoder.encode(k, "UTF-8")).append('=')
                    .append(URLEncoder.encode(v == null ? "" : v, "UTF-8"));
        } catch (Throwable ignored) {
            sb.append(k).append('=');
        }
    }

    private static String getSaAndroidId(Context ctx) {
        try {
            String id = Settings.Secure.getString(ctx.getContentResolver(),
                    Settings.Secure.ANDROID_ID);
            if (!TextUtils.isEmpty(id)) return id;
        } catch (Throwable ignored) {
        }
        return "0000000000000000";
    }

    private static String encryptSaSvcParam(String svcJson, String pkiB64, String chkDoNum,
            int iters) throws Exception {
        String pw = Base64.encodeToString(
                MessageDigest.getInstance("SHA-256")
                        .digest(chkDoNum.getBytes(StandardCharsets.UTF_8)),
                Base64.NO_WRAP);
        byte[] salt = new byte[16];
        sSecureRandom.nextBytes(salt);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        byte[] key = skf.generateSecret(new PBEKeySpec(pw.toCharArray(), salt, iters, 128))
                .getEncoded();

        java.security.PublicKey pub = KeyFactory.getInstance("RSA").generatePublic(
                new X509EncodedKeySpec(Base64.decode(pkiB64, Base64.DEFAULT)));
        Cipher rsa = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        rsa.init(Cipher.ENCRYPT_MODE, pub);
        String encKey = Base64.encodeToString(
                rsa.doFinal(Base64.encodeToString(key, Base64.NO_WRAP)
                        .getBytes(StandardCharsets.UTF_8)),
                Base64.NO_WRAP);

        byte[] iv = new byte[16];
        sSecureRandom.nextBytes(iv);
        Cipher aes = Cipher.getInstance("AES/CBC/PKCS5Padding");
        aes.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        String encParam = Base64.encodeToString(
                aes.doFinal(svcJson.getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);

        JSONObject payload = new JSONObject();
        payload.put("chkDoNum", chkDoNum);
        payload.put("svcEncParam", encParam);
        payload.put("svcEncKY", encKey);
        payload.put("svcEncIV", encodeHex(iv));
        String b64 = Base64.encodeToString(
                payload.toString().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        return URLEncoder.encode(b64, "UTF-8");
    }

    private static String aesEcbDecryptHex(String hex, String keyStr) throws Exception {
        if (TextUtils.isEmpty(hex) || TextUtils.isEmpty(keyStr) || keyStr.length() < 16) {
            return null;
        }
        byte[] keyBytes = keyStr.getBytes(StandardCharsets.UTF_8);
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, 0, 16, "AES"));
        return new String(c.doFinal(decodeHex(hex)), StandardCharsets.UTF_8);
    }

    private static byte[] randomStateBytes(int n) {
        byte[] b = new byte[n];
        sSecureRandom.nextBytes(b);
        return b;
    }

    private static String randomState(int n) {
        String alphabet = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            sb.append(alphabet.charAt(sSecureRandom.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    private static byte[] sha256Bytes(byte[] data) throws Exception {
        return MessageDigest.getInstance("SHA-256").digest(data);
    }

    private static byte[] sha256OfString(String s) throws Exception {
        return sha256Bytes(s.getBytes(StandardCharsets.UTF_8));
    }

    private static String base64UrlNoPad(byte[] data) {
        return Base64.encodeToString(data, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    public static synchronized String ensureScspBearerToken(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            boolean forceRefresh) {
        if (ctx == null || auth == null || TextUtils.isEmpty(auth.accessToken) || TextUtils.isEmpty(auth.userId)) {
            return null;
        }
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String hashedUid = sha256Hex(auth.userId.getBytes(StandardCharsets.UTF_8));
        String storedHashedUid = prefs.getString(KEY_HASHED_UID, "");
        String cachedToken = prefs.getString(KEY_USER_TOKEN, null);
        long cachedExp = prefs.getLong(KEY_USER_TOKEN_EXP, 0L);
        if (!forceRefresh
                && hashedUid.equals(storedHashedUid)
                && !TextUtils.isEmpty(cachedToken)
                && cachedExp > System.currentTimeMillis() + 60_000L) {
            return cachedToken;
        }
        // Master userauth_token flow: the browser's Samsung Account session (the
        // account.samsung.com cookie jar) mints a Samsung Account access token for the Samsung
        // Cloud client id (c27bh39q4z), which SCSP identity accepts and the Data API v3 takes.
        if (System.currentTimeMillis() >= sMasterFlowFailUntilMs) {
            String masterBearer = ensureMasterCloudBearerToken(ctx, prefs, hashedUid, auth.loginId);
            if (!TextUtils.isEmpty(masterBearer)) {
                Log.i(TAG, "Scsp bearer issued via Samsung Account master token");
                return masterBearer;
            }
            sMasterFlowFailUntilMs = System.currentTimeMillis() + 30_000L;
        }
        // SCSP Identity v1 first (generic Samsung-app cloud identity API). If this token was
        // already rejected by SCSP (v2 records the rejection below), don't re-try v1 either.
        if (!(!forceRefresh && auth.accessToken.equals(sScspRegisterFailToken)
                && System.currentTimeMillis() < sScspRegisterFailUntilMs)) {
            try {
                String v1 = ensureScspV1BearerToken(ctx, auth, forceRefresh);
                if (!TextUtils.isEmpty(v1)) {
                    return v1;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Scsp v1 flow failed", t);
            }
        }
        String dvcId = prefs.getString(KEY_DVC_ID, null);

        if (!forceRefresh
                && auth.accessToken.equals(sScspRegisterFailToken)
                && System.currentTimeMillis() < sScspRegisterFailUntilMs) {
            return null;
        }

        // Attempt token renew if we already have a dvcId and prior token
        if (!forceRefresh && hashedUid.equals(storedHashedUid)
                && !TextUtils.isEmpty(dvcId) && !TextUtils.isEmpty(cachedToken)) {
            String renewed = renewScspToken(ctx, prefs, dvcId, cachedToken, auth);
            if (!TextUtils.isEmpty(renewed)) {
                return renewed;
            }
        }

        // Full user registration via /identity/v2/user/register on playUrl.
        // The SCSP platform client (c27bh39q4z) rejects a browser-minted access token with 401
        // "Unauthenticated for SA"; if that happens, retry once under the browser's own app id
        // (4oe3617251) — the token was minted for that client, so the identity gate may accept it.
        try {
            String cdid = getOrCreateCdid(ctx, prefs);

            JSONObject app = new JSONObject();
            app.put("version", SCSP_APP_VERSION);
            app.put("sdkVersion", SDK_VERSION);

            JSONObject device = new JSONObject();
            device.put("osType", "android");
            device.put("osVersion", Integer.toString(Build.VERSION.SDK_INT));
            device.put("platformVersion", "80000");
            device.put("type", "phone");
            device.put("countryCode", getCountry3(ctx));
            device.put("modelName", Build.MODEL != null ? Build.MODEL : "Android");
            device.put("alias", Build.MODEL != null ? Build.MODEL : "Android");
            device.put("osUserId", "0");

            JSONObject payload = new JSONObject();
            payload.put("app", app);
            payload.put("device", device);

            String[] registerAppIds = sScspPlatformRejected
                    ? new String[]{APP_ID}
                    : new String[]{SCSP_APP_ID, APP_ID};
            HttpResult res = null;
            String usedAppId = null;
            for (String regAppId : registerAppIds) {
                String url = getPlayBaseUrl(ctx) + "/identity/v2/user/register?deviceCurrentTime="
                        + System.currentTimeMillis();
                Map<String, String> headers = new HashMap<>();
                headers.put("User-Agent", buildUserAgent());
                headers.put("x-sc-app-id", regAppId);
                headers.put("x-sc-cdid", cdid);
                headers.put("x-sc-pdid", cdid);
                headers.put("x-sc-access-token", auth.accessToken);
                headers.put("x-sc-uid", auth.userId);
                res = executeHttp("POST", url, headers, payload.toString().getBytes(StandardCharsets.UTF_8),
                        "application/json;charset=UTF-8");
                usedAppId = regAppId;
                if (res.isSuccess()) {
                    if (!regAppId.equals(SCSP_APP_ID)) {
                        sScspPlatformRejected = true;
                    }
                    break;
                }
                boolean crossAppUnauth = res.status == 401 && SCSP_APP_ID.equals(regAppId);
                Log.w(TAG, "Scsp user/register failed (appId=" + regAppId + ") status="
                        + res.status + " body=" + truncateBody(res.body)
                        + describeAuthShape(ctx, auth));
                if (!crossAppUnauth) {
                    break;
                }
            }
            if (res == null || !res.isSuccess()) {
                sScspRegisterFailToken = auth.accessToken;
                sScspRegisterFailUntilMs = System.currentTimeMillis() + 30_000L;
                return null;
            }

            JSONObject json = new JSONObject(res.body);
            String newDvcId = optNullableString(json, "dvcId");
            JSONArray tokens = json.optJSONArray("tokens");
            String bearer = null;
            long expMs = 0L;
            if (tokens != null) {
                for (int i = 0; i < tokens.length(); i++) {
                    JSONObject t = tokens.optJSONObject(i);
                    if (t != null && "user".equals(optNullableString(t, "type"))) {
                        String tok = optNullableString(t, "accessToken");
                        long expiresInSec = t.optLong("expiresIn", 3600L);
                        if (!TextUtils.isEmpty(tok)) {
                            bearer = tok.startsWith("Bearer ") ? tok : "Bearer " + tok;
                            expMs = System.currentTimeMillis() + expiresInSec * 1000L;
                        }
                        break;
                    }
                }
            }
            if (TextUtils.isEmpty(bearer)) {
                Log.w(TAG, "Scsp user/register returned no user token (status=" + res.status + ")");
                return null;
            }
            sScspRegisterFailToken = null;
            sScspRegisterFailUntilMs = 0L;
            prefs.edit()
                    .putString(KEY_DVC_ID, newDvcId != null ? newDvcId : "")
                    .putString(KEY_USER_TOKEN, bearer)
                    .putLong(KEY_USER_TOKEN_EXP, expMs)
                    .putString(KEY_HASHED_UID, hashedUid)
                    .apply();
            Log.i(TAG, "Scsp user/register succeeded (appId=" + usedAppId + ")");
            return bearer;
        } catch (Throwable t) {
            Log.w(TAG, "Scsp user/register exception", t);
            return null;
        }
    }

    private static String renewScspToken(
            Context ctx,
            SharedPreferences prefs,
            String dvcId,
            String previousBearer,
            SamsungAccountBridge.AccountAuthInfo auth) {
        try {
            String rawPrev = previousBearer.startsWith("Bearer ") ? previousBearer.substring(7) : previousBearer;
            String url = getPlayBaseUrl(ctx) + "/identity/v2/user/token/renew?deviceCurrentTime=" + System.currentTimeMillis();
            Map<String, String> headers = new HashMap<>();
            headers.put("User-Agent", buildUserAgent());
            headers.put("x-sc-app-id", SCSP_APP_ID);
            headers.put("x-sc-app-version", SCSP_APP_VERSION);
            headers.put("x-sc-dvc-id", dvcId);
            if (auth != null) {
                if (!TextUtils.isEmpty(auth.accessToken)) {
                    headers.put("x-sc-access-token", auth.accessToken);
                }
                if (!TextUtils.isEmpty(auth.userId)) {
                    headers.put("x-sc-uid", auth.userId);
                }
            }

            JSONObject body = new JSONObject();
            body.put("previousToken", rawPrev);

            HttpResult res = executeHttp("POST", url, headers, body.toString().getBytes(StandardCharsets.UTF_8),
                    "application/json;charset=UTF-8");
            if (!res.isSuccess()) {
                Log.w(TAG, "Scsp token/renew failed status=" + res.status);
                return null;
            }
            JSONObject json = new JSONObject(res.body);
            String tok = optNullableString(json, "accessToken");
            long expiresIn = json.optLong("expiresIn", 3600L);
            if (TextUtils.isEmpty(tok)) return null;
            String bearer = tok.startsWith("Bearer ") ? tok : "Bearer " + tok;
            prefs.edit()
                    .putString(KEY_USER_TOKEN, bearer)
                    .putLong(KEY_USER_TOKEN_EXP, System.currentTimeMillis() + expiresIn * 1000L)
                    .apply();
            return bearer;
        } catch (Throwable t) {
            Log.w(TAG, "Scsp token/renew exception", t);
            return null;
        }
    }

    private static String truncateBody(String body) {
        if (TextUtils.isEmpty(body)) return "";
        return body.length() > 300 ? body.substring(0, 300) + "..." : body;
    }

    private static String buildActivateUserAgent() {
        String model = Build.MODEL != null ? Build.MODEL : "Android";
        String display = Build.DISPLAY != null ? Build.DISPLAY : "";
        String pkg = SamsungAccountBridge.getOriginalSbrowserPackageName();
        return model + "; " + display + "; " + pkg + "=" + APP_VERSION
                + "; android sdk=" + Build.VERSION.SDK_INT + ", sw=" + Build.VERSION.RELEASE
                + "; [SCSDK]common=1.0.16;";
    }

    private static String getNetworkTypeHeader(Context ctx) {
        if (ctx != null) {
            try {
                ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    Network net = cm.getActiveNetwork();
                    if (net != null) {
                        NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                        if (caps != null && !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                                && caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                            return "MOBILE";
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return "WIFI";
    }

    private static String getSystemProperty(Context ctx, String key) {
        if (ctx == null || TextUtils.isEmpty(key)) return "";
        try {
            Class<?> sp = ctx.getClassLoader().loadClass("android.os.SystemProperties");
            String val = (String) sp.getMethod("get", String.class).invoke(sp, key);
            return val != null ? val : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void saveActivatedDeviceId(
            Context ctx, SharedPreferences prefs, String hashedUid, String dvcId, long expireTime) {
        prefs.edit()
                .putString(KEY_DVC_ID, dvcId)
                .putLong(KEY_ACTIVATE_EXP, expireTime)
                .putString(KEY_HASHED_UID, hashedUid)
                .apply();
        try {
            ClassLoader cl = SamsungCloudDataClient.class.getClassLoader();
            Class<?> acctPrefs = Class.forName(
                    "com.sec.android.app.sbrowser.common.account.AccountPreferences", false, cl);
            acctPrefs.getDeclaredMethod("updateStringValuePrivate", Context.class, String.class, String.class)
                    .invoke(null, ctx, "cloud_device_id", dvcId);
        } catch (Throwable ignored) {
        }
        try {
            ctx.getSharedPreferences("samsungcloudsdk.preferences", Context.MODE_PRIVATE)
                    .edit()
                    .putString("dvcid_v3", dvcId)
                    .putLong("expire_date", expireTime)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized String ensureActivatedDeviceId(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            boolean forceRefresh) {
        if (ctx == null || auth == null || TextUtils.isEmpty(auth.accessToken) || TextUtils.isEmpty(auth.userId)) {
            return null;
        }
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String hashedUid = sha256Hex(auth.userId.getBytes(StandardCharsets.UTF_8));
        String storedHashedUid = prefs.getString(KEY_HASHED_UID, "");
        String cachedDvcId = prefs.getString(KEY_DVC_ID, null);
        long cachedExp = prefs.getLong(KEY_ACTIVATE_EXP, 0L);
        long now = System.currentTimeMillis();

        if (!forceRefresh
                && hashedUid.equals(storedHashedUid)
                && !TextUtils.isEmpty(cachedDvcId)
                && cachedExp > now + 60_000L) {
            return cachedDvcId;
        }
        if (!forceRefresh && TextUtils.isEmpty(cachedDvcId) && hashedUid.equals(storedHashedUid)) {
            String prefDvcId = getDeviceIdHeader(ctx);
            if (!TextUtils.isEmpty(prefDvcId)) {
                return prefDvcId;
            }
        }
        if (!forceRefresh
                && auth.accessToken.equals(sActivateFailToken)
                && now < sActivateFailUntilMs) {
            return null;
        }

        try {
            String url = getApiBaseUrl(ctx) + "/user/v6/activate";
            String cdid = getOrCreateCdid(ctx, prefs);
            Map<String, String> headers = new HashMap<>();
            headers.put("User-Agent", buildActivateUserAgent());
            headers.put("x-sc-app-id", APP_ID);
            headers.put("x-sc-uid", auth.userId);
            headers.put("x-sc-access-token", auth.accessToken);
            headers.put("x-sc-network", getNetworkTypeHeader(ctx));
            headers.put("x-sc-reqTime", Long.toString(now));

            JSONObject pkgJson = new JSONObject();
            pkgJson.put("packageVersion", APP_VERSION);
            pkgJson.put("packageVersionCode", APP_VERSION_CODE);
            JSONObject serviceJson = new JSONObject();
            serviceJson.put("package", pkgJson);

            String simOperator = "";
            String deviceType = "01";
            try {
                TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
                if (tm != null) {
                    if (tm.getPhoneType() == TelephonyManager.PHONE_TYPE_NONE) {
                        deviceType = "03";
                    }
                    String op = tm.getSimOperator();
                    if (op != null) {
                        simOperator = op;
                    }
                }
            } catch (Throwable ignored) {
            }
            String mcc = simOperator.length() >= 3 ? simOperator.substring(0, 3) : "";
            String mnc = simOperator.length() >= 3 ? simOperator.substring(3) : "";

            JSONObject deviceIds = new JSONObject();
            deviceIds.put("cdid", cdid);

            JSONObject deviceJson = new JSONObject();
            deviceJson.put("osType", "1");
            deviceJson.put("deviceType", deviceType);
            deviceJson.put("osVersion", Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "11");
            deviceJson.put("osUserModeNumber", Integer.toString(android.os.Process.myUid() / 100000));
            deviceJson.put("model", Build.MODEL != null ? Build.MODEL : "Android");
            deviceJson.put("mnc", mnc);
            deviceJson.put("mcc", mcc);
            deviceJson.put("csc", getSystemProperty(ctx, "ro.csc.sales_code"));
            deviceJson.put("deviceIds", deviceIds);

            JSONObject payload = new JSONObject();
            payload.put("service", serviceJson);
            payload.put("device", deviceJson);

            HttpResult res = executeHttp(
                    "POST",
                    url,
                    headers,
                    payload.toString().getBytes(StandardCharsets.UTF_8),
                    "application/json;charset=UTF-8");
            if (!res.isSuccess()) {
                Log.w(TAG, "Cloud activate/v6 failed status=" + res.status
                        + " body=" + truncateBody(res.body)
                        + describeAuthShape(ctx, auth));
                sActivateFailToken = auth.accessToken;
                sActivateFailUntilMs = System.currentTimeMillis() + 30_000L;
                return null;
            }
            JSONObject json = new JSONObject(res.body);
            String dvcId = optNullableString(json, "dvcId");
            if (TextUtils.isEmpty(dvcId)) {
                Log.w(TAG, "Cloud activate/v6 returned empty dvcId body=" + truncateBody(res.body));
                sActivateFailToken = auth.accessToken;
                sActivateFailUntilMs = System.currentTimeMillis() + 30_000L;
                return null;
            }
            long expireTime = json.optLong("expireTime", 0L);
            if (expireTime <= now) {
                expireTime = now + 7L * 24L * 60L * 60L * 1000L;
            }
            sActivateFailToken = null;
            sActivateFailUntilMs = 0L;
            saveActivatedDeviceId(ctx, prefs, hashedUid, dvcId, expireTime);
            Log.i(TAG, "Cloud activate/v6 succeeded (dvcId len=" + dvcId.length() + ")");
            return dvcId;
        } catch (Throwable t) {
            Log.w(TAG, "Cloud activate/v6 exception", t);
            sActivateFailToken = auth.accessToken;
            sActivateFailUntilMs = System.currentTimeMillis() + 30_000L;
            return null;
        }
    }

    private static String getDeviceIdHeader(Context ctx) {
        String mem = sCachedDeviceId;
        if (!TextUtils.isEmpty(mem)) return mem;
        if (ctx != null) {
            try {
                java.lang.reflect.Method m = sAcctPrefsGetString;
                if (m == null) {
                    ClassLoader cl = SamsungCloudDataClient.class.getClassLoader();
                    Class<?> acctPrefs = Class.forName(
                            "com.sec.android.app.sbrowser.common.account.AccountPreferences", false, cl);
                    m = acctPrefs.getDeclaredMethod("getStringValuePrivate", Context.class, String.class);
                    m.setAccessible(true);
                    sAcctPrefsGetString = m;
                }
                String dvcId = (String) m.invoke(null, ctx, "cloud_device_id");
                if (!TextUtils.isEmpty(dvcId)) {
                    sCachedDeviceId = dvcId;
                    return dvcId;
                }
            } catch (Throwable ignored) {
            }
            String cached = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString(KEY_DVC_ID, null);
            if (!TextUtils.isEmpty(cached)) {
                sCachedDeviceId = cached;
                return cached;
            }
        }
        return null;
    }

    private static Map<String, String> v3Headers(Context ctx, String bearer, String syncId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", bearer);
        headers.put("Content-Type", "application/json");
        headers.put("Accept", "application/json");
        headers.put("User-Agent", buildUserAgent());
        headers.put("x-sc-e2ee-state", "OFF");
        headers.put("x-sc-sync-id", syncId);
        headers.put("Accept-Encoding", "gzip");
        return headers;
    }

    private static String getV2AppIdForTable(String tableName) {
        return APP_ID;
    }

    private static Map<String, String> v2Headers(Context ctx, SamsungAccountBridge.AccountAuthInfo auth, String appId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", buildUserAgent());
        headers.put("x-sc-app-id", !TextUtils.isEmpty(appId) ? appId : APP_ID);
        // The browser registers its cloud device id under its own app id (Activator.activate ->
        // SamsungCloudActivate(context, "4oe3617251", pkg, "GLO")), and stock SCHttpRequestConfig
        // stamps x-sc-app-id=4oe3617251 for EVERY table, stream_sync included. If an SCSP bearer
        // token exists (v3 path), its dvcId was issued under the SCSP app id, so prefer that
        // pairing; otherwise present the browser's own activation.
        String dvcId = prefsScspDvcId(ctx);
        if (TextUtils.isEmpty(dvcId)) {
            dvcId = getDeviceIdHeader(ctx);
        }
        if (TextUtils.isEmpty(dvcId)) {
            dvcId = ensureActivatedDeviceId(ctx, auth, false);
        }
        if (!TextUtils.isEmpty(dvcId)) {
            headers.put("x-sc-dvc-id", dvcId);
        } else {
            Log.w(TAG, "v2Headers missing x-sc-dvc-id for table appId=" + appId);
        }
        headers.put("x-sc-uid", auth.userId);
        headers.put("x-sc-access-token", auth.accessToken);
        headers.put("Accept-Encoding", "gzip");
        return headers;
    }

    private static String prefsScspDvcId(Context ctx) {
        if (ctx == null) return null;
        try {
            return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString(KEY_DVC_ID, null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void normalizeV3DocumentData(JSONObject item, JSONObject data) {
        if (item == null || data == null) return;
        try {
            if (TextUtils.isEmpty(optNullableString(data, "record_id"))) {
                String docId = optNullableString(item, "id");
                if (!TextUtils.isEmpty(docId)) {
                    data.put("record_id", docId);
                }
            }
            if (!data.has("timestamp") || data.optLong("timestamp", 0L) <= 0L) {
                long ts = item.optLong("modifiedAt", item.optLong("updatedAt", item.optLong("timestamp", 0L)));
                if (ts > 0L) {
                    data.put("timestamp", ts);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // --- Data API v3 ---

    public static QueryDocumentsResult queryDocumentsV3(
            Context ctx, String bearer, String syncId, String tableName, int limit, String pageToken) throws Exception {
        StringBuilder url = new StringBuilder(getApiBaseUrl(ctx))
                .append("/data/v3/").append(tableName).append("/documents?limit=").append(limit);
        if (!TextUtils.isEmpty(pageToken)) {
            url.append("&pageToken=").append(URLEncoder.encode(pageToken, "UTF-8"));
        }
        HttpResult res = executeHttp("GET", url.toString(), v3Headers(ctx, bearer, syncId), null, null);
        if (!res.isSuccess()) {
            throw new HttpStatusException(res.status, res.body);
        }
        sV3UnsupportedTables.remove(tableName);
        JSONObject root = new JSONObject(res.body);
        QueryDocumentsResult out = new QueryDocumentsResult();
        out.hasNext = root.optBoolean("hasNext", false);
        out.pagingStartedAt = root.optLong("pagingStartedAt", 0L);
        out.nextPageToken = optNullableString(root, "nextPageToken");
        JSONArray docs = root.optJSONArray("documents");
        if (docs != null) {
            for (int i = 0; i < docs.length(); i++) {
                JSONObject item = docs.optJSONObject(i);
                if (item == null) continue;
                JSONObject data = item.optJSONObject("data");
                if (data != null) {
                    normalizeV3DocumentData(item, data);
                    out.documents.add(data);
                    collectFilesMap(item.optJSONArray("files"), optNullableString(data, "record_id"), out.downloadUrls);
                }
            }
        }
        return out;
    }

    public static QueryEventsResult queryEventsV3(
            Context ctx, String bearer, String syncId, String tableName, int limit, long lastCheckPoint) throws Exception {
        String url = getApiBaseUrl(ctx) + "/data/v3/" + tableName + "/events?limit=" + limit + "&lastCheckPoint=" + lastCheckPoint;
        HttpResult res = executeHttp("GET", url, v3Headers(ctx, bearer, syncId), null, null);
        if (!res.isSuccess()) {
            throw new HttpStatusException(res.status, res.body);
        }
        sV3UnsupportedTables.remove(tableName);
        JSONObject root = new JSONObject(res.body);
        QueryEventsResult out = new QueryEventsResult();
        out.hasNext = root.optBoolean("hasNext", false);
        out.checkPoint = root.optLong("checkPoint", 0L);

        JSONArray updated = root.optJSONArray("updated");
        if (updated != null) {
            for (int i = 0; i < updated.length(); i++) {
                JSONObject entry = updated.optJSONObject(i);
                if (entry == null) continue;
                JSONObject doc = entry.has("document") ? entry.optJSONObject("document") : entry;
                if (doc == null) continue;
                JSONObject data = doc.has("data") ? doc.optJSONObject("data") : doc;
                if (data != null) {
                    normalizeV3DocumentData(doc, data);
                    out.updated.add(data);
                    collectFilesMap(doc.optJSONArray("files"), optNullableString(data, "record_id"), out.downloadUrls);
                }
            }
        }

        JSONArray deleted = root.optJSONArray("deleted");
        if (deleted != null) {
            for (int i = 0; i < deleted.length(); i++) {
                JSONObject del = deleted.optJSONObject(i);
                if (del != null) {
                    String id = optNullableString(del, "id");
                    if (TextUtils.isEmpty(id)) {
                        id = optNullableString(del, "record_id");
                    }
                    if (!TextUtils.isEmpty(id)) {
                        out.deletedIds.add(id);
                    }
                }
            }
        }
        return out;
    }

    public static Set<String> upsertDocumentsV3(
            Context ctx, String bearer, String syncId, String tableName, List<JSONObject> wrappedDocs) throws Exception {
        Set<String> failedIds = new HashSet<>();
        if (wrappedDocs.isEmpty()) return failedIds;
        JSONArray arr = new JSONArray();
        for (JSONObject d : wrappedDocs) {
            arr.put(d);
        }
        JSONObject body = new JSONObject();
        body.put("documents", arr);
        String url = getApiBaseUrl(ctx) + "/data/v3/" + tableName + "/documents/upsert";
        HttpResult res = executeHttp("POST", url, v3Headers(ctx, bearer, syncId),
                body.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
        if (!res.isSuccess() && res.status != 207) {
            throw new HttpStatusException(res.status, res.body);
        }
        if (!TextUtils.isEmpty(res.body)) {
            try {
                JSONObject resp = new JSONObject(res.body);
                JSONArray failed = resp.optJSONArray("failed");
                if (failed != null) {
                    for (int i = 0; i < failed.length(); i++) {
                        JSONObject f = failed.optJSONObject(i);
                        if (f != null) {
                            String id = optNullableString(f, "id");
                            if (TextUtils.isEmpty(id)) id = optNullableString(f, "record_id");
                            if (!TextUtils.isEmpty(id)) failedIds.add(id);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return failedIds;
    }

    public static Set<String> deleteDocumentsV3(
            Context ctx, String bearer, String syncId, String tableName, Map<String, Long> idToTs) throws Exception {
        Set<String> failedIds = new HashSet<>();
        if (idToTs.isEmpty()) return failedIds;
        JSONArray arr = new JSONArray();
        for (Map.Entry<String, Long> e : idToTs.entrySet()) {
            JSONObject obj = new JSONObject();
            obj.put("id", e.getKey());
            obj.put("deletedAt", e.getValue());
            arr.put(obj);
        }
        JSONObject body = new JSONObject();
        body.put("documents", arr);
        String url = getApiBaseUrl(ctx) + "/data/v3/" + tableName + "/documents/delete";
        HttpResult res = executeHttp("POST", url, v3Headers(ctx, bearer, syncId),
                body.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
        if (!res.isSuccess() && res.status != 207) {
            throw new HttpStatusException(res.status, res.body);
        }
        if (!TextUtils.isEmpty(res.body)) {
            try {
                JSONObject resp = new JSONObject(res.body);
                JSONArray failed = resp.optJSONArray("failed");
                if (failed != null) {
                    for (int i = 0; i < failed.length(); i++) {
                        JSONObject f = failed.optJSONObject(i);
                        if (f != null) {
                            String id = optNullableString(f, "id");
                            if (TextUtils.isEmpty(id)) id = optNullableString(f, "record_id");
                            if (!TextUtils.isEmpty(id)) failedIds.add(id);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return failedIds;
    }

    public static JSONObject uploadFileV3(
            Context ctx, String bearer, String syncId, String tableName, String docId, String key, File file) throws Exception {
        String hash = sha256HexFile(file);
        String validationKey = generateValidationKey(hash, bearer);

        JSONObject fileReq = new JSONObject();
        fileReq.put("documentId", docId);
        fileReq.put("key", key);
        fileReq.put("hash", hash);
        fileReq.put("size", file.length());
        fileReq.put("contentType", "application/octet-stream");
        fileReq.put("validationKey", validationKey);

        JSONArray filesArr = new JSONArray();
        filesArr.put(fileReq);
        JSONObject body = new JSONObject();
        body.put("files", filesArr);

        String createUrl = getApiBaseUrl(ctx) + "/data/v3/" + tableName + "/documents/files/createUploadUrls";
        HttpResult res = executeHttp("POST", createUrl, v3Headers(ctx, bearer, syncId),
                body.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
        if (!res.isSuccess()) {
            throw new HttpStatusException(res.status, res.body);
        }

        JSONObject resp = new JSONObject(res.body);
        JSONArray duplicates = resp.optJSONArray("duplicates");
        if (duplicates != null && duplicates.length() > 0) {
            JSONObject meta = new JSONObject();
            meta.put("key", key);
            meta.put("hash", hash);
            return meta;
        }

        JSONArray urls = resp.optJSONArray("urls");
        if (urls == null || urls.length() == 0) {
            return null;
        }
        JSONObject issued = urls.getJSONObject(0);
        String uploadUrl = issued.getString("url");
        String uploadId = issued.optString("uploadId", "");

        // FileUploadBinaryUsingTokenJobImpl clears Authorization header on binary PUT and
        // sends the byte range: the file service answers 400 108202 "Range required." without it.
        Map<String, String> putHeaders = new HashMap<>();
        putHeaders.put("User-Agent", buildUserAgent());
        byte[] fileBytes = readFileBytes(file);
        if (fileBytes.length > 0) {
            putHeaders.put("Range", "bytes=0-" + (fileBytes.length - 1));
        }
        HttpResult putRes = executeHttp("PUT", uploadUrl, putHeaders, fileBytes, "application/octet-stream");
        if (!putRes.isSuccess()) {
            throw new HttpStatusException(putRes.status, putRes.body);
        }

        JSONObject meta = new JSONObject();
        meta.put("key", key);
        meta.put("hash", hash);
        if (!TextUtils.isEmpty(uploadId)) {
            meta.put("uploadId", uploadId);
        }
        return meta;
    }

    // --- Data API v2 Fallback ---

    public static ListV2Result listRecordsV2(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            String tableName,
            int tableVer,
            long changedAfter,
            String offset) throws Exception {
        long safeChangedAfter = Math.max(changedAfter, 1000000000000L);
        String apiBase = getApiBaseUrl(ctx);
        StringBuilder base = new StringBuilder(apiBase)
                .append("/data/v2/").append(tableName)
                .append("?table_ver=").append(tableVer)
                .append("&limit=500&meta=true&include_deleted_items=true")
                .append("&changed_after=").append(safeChangedAfter)
                .append("&coldStartable=true");
        if (!TextUtils.isEmpty(offset)) {
            base.append("&offset=").append(URLEncoder.encode(offset, "UTF-8"));
        }
        String appId = getV2AppIdForTable(tableName);
        Map<String, String> headers = v2Headers(ctx, auth, appId);
        HttpResult res = executeHttp("GET", base.toString() + "&select=record_id,modified_time", headers, null, null);
        if (res.status == 400 && !isBadAccessTokenResponse(res.status, res.body)) {
            res = executeHttp("GET", base.toString(), headers, null, null);
        }
        if (res.status == 403) {
            Log.i(TAG, "listRecordsV2 denied (403) for " + tableName
                    + " with appId=" + appId + " body=" + truncateBody(res.body));
            throw new HttpStatusException(res.status, res.body);
        }
        if (res.status == 404) {
            ListV2Result empty = new ListV2Result();
            empty.notFound = true;
            return empty;
        }
        if (!res.isSuccess()) {
            Log.w(TAG, "listRecordsV2 failed for " + tableName + " status=" + res.status
                    + " body=" + truncateBody(res.body));
            throw new HttpStatusException(res.status, res.body);
        }
        JSONObject root = new JSONObject(res.body);
        ListV2Result out = new ListV2Result();
        JSONObject meta = root.optJSONObject("meta");
        if (meta != null) {
            out.nextOffset = optNullableString(meta, "next_offset");
            out.syncedTimestamp = meta.optLong("synced_timestamp", 0L);
        }
        JSONArray records = root.optJSONArray("records");
        if (records != null) {
            for (int i = 0; i < records.length(); i++) {
                JSONObject rec = records.optJSONObject(i);
                if (rec == null) continue;
                String rid = optNullableString(rec, "record_id");
                if (TextUtils.isEmpty(rid)) continue;
                JSONObject rmeta = rec.optJSONObject("meta");
                boolean deleted = rmeta != null && rmeta.optBoolean("deleted", false);
                if (deleted) {
                    out.deletedIds.add(rid);
                } else {
                    out.updatedIds.add(rid);
                }
            }
        }
        String preview = (out.updatedIds.isEmpty() && out.deletedIds.isEmpty() && !TextUtils.isEmpty(res.body))
                ? " body=" + (res.body.length() > 240 ? res.body.substring(0, 240) : res.body)
                : "";
        Log.i(TAG, "listRecordsV2 " + tableName + ": status=" + res.status
                + " updated=" + out.updatedIds.size()
                + " deleted=" + out.deletedIds.size()
                + " nextOffset=" + out.nextOffset
                + " syncedTs=" + out.syncedTimestamp + preview);
        return out;
    }

    public static List<JSONObject> downloadRecordsV2(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            String tableName,
            int tableVer,
            List<String> recordIds) throws Exception {
        List<JSONObject> out = new ArrayList<>();
        if (recordIds.isEmpty()) return out;
        JSONArray arr = new JSONArray();
        for (String id : recordIds) arr.put(id);
        JSONObject payload = new JSONObject();
        payload.put("records", arr);
        Map<String, String> headers = v2Headers(ctx, auth, getV2AppIdForTable(tableName));
        String apiBase = getApiBaseUrl(ctx);
        String url = apiBase + "/data/v2/" + tableName + "/get?table_ver=" + tableVer + "&meta=false";
        HttpResult res = executeHttp("POST", url, headers,
                payload.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
        if ((res.status == 400 && !isBadAccessTokenResponse(res.status, res.body))
                || res.status == 404 || res.status == 405) {
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < recordIds.size(); i++) {
                if (i > 0) joined.append(',');
                joined.append(java.net.URLEncoder.encode(recordIds.get(i), "UTF-8"));
            }
            String getUrl = apiBase + "/data/v2/" + tableName
                    + "?record_id=" + joined.toString() + "&table_ver=" + tableVer;
            res = executeHttp("GET", getUrl, headers, null, null);
        }
        if (!res.isSuccess()) {
            throw new HttpStatusException(res.status, res.body);
        }
        JSONObject root = new JSONObject(res.body);
        JSONArray records = root.optJSONArray("records");
        if (records != null) {
            for (int i = 0; i < records.length(); i++) {
                JSONObject obj = records.optJSONObject(i);
                if (obj != null) out.add(obj);
            }
        }
        return out;
    }

    public static Set<String> upsertRecordsV2(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            String tableName,
            int tableVer,
            List<JSONObject> records) throws Exception {
        Set<String> failedIds = new HashSet<>();
        if (records.isEmpty()) return failedIds;
        JSONArray arr = new JSONArray();
        for (JSONObject r : records) arr.put(r);
        JSONObject payload = new JSONObject();
        payload.put("records", arr);
        String url = getApiBaseUrl(ctx) + "/data/v2/" + tableName + "?table_ver=" + tableVer
                + "&upsert=true";
        HttpResult res = executeHttp("PUT", url, v2Headers(ctx, auth, getV2AppIdForTable(tableName)),
                payload.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
        if (!res.isSuccess() && res.status != 207) {
            throw new HttpStatusException(res.status, res.body);
        }
        if (!TextUtils.isEmpty(res.body)) {
            try {
                JSONObject resp = new JSONObject(res.body);
                JSONArray failed = resp.optJSONArray("failed_records");
                if (failed != null) {
                    for (int i = 0; i < failed.length(); i++) {
                        JSONObject f = failed.optJSONObject(i);
                        if (f != null) {
                            String id = optNullableString(f, "record_id");
                            if (!TextUtils.isEmpty(id)) failedIds.add(id);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return failedIds;
    }

    public static void deleteRecordsV2(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            String tableName,
            int tableVer,
            Map<String, Long> idToTs) throws Exception {
        if (idToTs.isEmpty()) return;
        JSONArray arr = new JSONArray();
        for (Map.Entry<String, Long> e : idToTs.entrySet()) {
            JSONObject obj = new JSONObject();
            obj.put("record_id", e.getKey());
            obj.put("timestamp", e.getValue());
            arr.put(obj);
        }
        JSONObject payload = new JSONObject();
        payload.put("records", arr);
        String url = getApiBaseUrl(ctx) + "/data/v2/" + tableName + "?action=delete&table_ver=" + tableVer;
        HttpResult res = executeHttp("POST", url, v2Headers(ctx, auth, getV2AppIdForTable(tableName)),
                payload.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
        if (!res.isSuccess() && res.status != 404) {
            throw new HttpStatusException(res.status, res.body);
        }
    }

    public static String uploadFileV2(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            String tableName,
            File file) throws Exception {
        String hash = sha256HexFile(file);
        String validationKey = generateValidationKey(hash, auth.accessToken);

        JSONObject fileEntry = new JSONObject();
        fileEntry.put("hash", hash);
        fileEntry.put("validation_key", validationKey);
        fileEntry.put("size", file.length());
        fileEntry.put("content_type", "application/octet-stream");

        JSONArray fileListArr = new JSONArray();
        fileListArr.put(fileEntry);
        JSONObject payload = new JSONObject();
        payload.put("file_list", fileListArr);

        String tokenUrl = getApiBaseUrl(ctx) + "/data/v2/" + tableName + "/tokens";
        byte[] bodyBytes = payload.toString().getBytes(StandardCharsets.UTF_8);
        String appId = getV2AppIdForTable(tableName);
        HttpResult res = executeHttp("POST", tokenUrl, v2Headers(ctx, auth, appId),
                bodyBytes, "application/json;charset=UTF-8");
        if (!res.isSuccess()) {
            throw new HttpStatusException(res.status, res.body);
        }

        JSONObject root = new JSONObject(res.body);
        JSONArray fileList = root.optJSONArray("file_list");
        if (fileList == null || fileList.length() == 0) {
            throw new IOException("uploadFileV2 returned empty file_list: " + res.body);
        }
        JSONObject entry = fileList.getJSONObject(0);
        if (entry.optLong("rcode", 0L) == 100001L) {
            Log.i(TAG, "uploadFileV2 deduplicated (100001) hash=" + hash);
            return hash;
        }
        String uploadUrl = optNullableString(entry, "url");
        if (TextUtils.isEmpty(uploadUrl)) {
            throw new IOException("uploadFileV2 returned no url: " + res.body);
        }

        Map<String, String> putHeaders = new HashMap<>();
        putHeaders.put("User-Agent", buildUserAgent());
        putHeaders.put("Range", "bytes=0-");
        byte[] fileBytes = readFileBytes(file);
        HttpResult putRes = executeHttp("PUT", uploadUrl, putHeaders, fileBytes, "application/octet-stream");
        if (!putRes.isSuccess()) {
            throw new HttpStatusException(putRes.status, putRes.body);
        }
        Log.i(TAG, "uploadFileV2 uploaded " + file.length() + " bytes for " + tableName + " hash=" + hash);
        return hash;
    }

    public static Map<String, String> getFileRefsV2(
            Context ctx,
            SamsungAccountBridge.AccountAuthInfo auth,
            String tableName,
            int tableVer,
            List<String> recordIds) {
        Map<String, String> urls = new HashMap<>();
        if (recordIds.isEmpty()) return urls;
        try {
            JSONArray arr = new JSONArray();
            for (String id : recordIds) {
                JSONObject o = new JSONObject();
                o.put("record_id", id);
                arr.put(o);
            }
            JSONObject payload = new JSONObject();
            payload.put("records", arr);
            String url = getApiBaseUrl(ctx) + "/data/v2/" + tableName + "/refs?table_ver=" + tableVer + "&type=static";
            HttpResult res = executeHttp("POST", url, v2Headers(ctx, auth, getV2AppIdForTable(tableName)),
                    payload.toString().getBytes(StandardCharsets.UTF_8), "application/json;charset=UTF-8");
            if (!res.isSuccess()) return urls;
            JSONObject root = new JSONObject(res.body);
            JSONArray refs = root.optJSONArray("references");
            if (refs != null) {
                for (int i = 0; i < refs.length(); i++) {
                    JSONObject r = refs.optJSONObject(i);
                    if (r == null) continue;
                    String rid = optNullableString(r, "record_id");
                    String hash = optNullableString(r, "blob_hash");
                    if (TextUtils.isEmpty(hash)) hash = optNullableString(r, "hash");
                    String dl = optNullableString(r, "url");
                    if (!TextUtils.isEmpty(dl)) {
                        if (!TextUtils.isEmpty(rid)) urls.put(rid, dl);
                        if (!TextUtils.isEmpty(hash)) urls.put(hash, dl);
                    }
                    JSONArray hashLists = r.optJSONArray("hashLists");
                    if (hashLists != null) {
                        for (int j = 0; j < hashLists.length(); j++) {
                            JSONObject h = hashLists.optJSONObject(j);
                            if (h == null) continue;
                            String hHash = optNullableString(h, "hash");
                            String hUrl = optNullableString(h, "url");
                            if (!TextUtils.isEmpty(hUrl)) {
                                if (!TextUtils.isEmpty(rid)) urls.put(rid, hUrl);
                                if (!TextUtils.isEmpty(hHash)) urls.put(hHash, hUrl);
                            }
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "getFileRefsV2 failed", t);
        }
        return urls;
    }

    private static boolean isTransientHttpStatus(int status) {
        return status == 429 || status == 500 || status == 502 || status == 503 || status == 504;
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    public static boolean downloadFile(String url, File dest, String bearerOrNull) {
        if (!isTrustedHttpsUrl(url) || dest == null) return false;
        File tmp = new File(dest.getAbsolutePath() + ".tmp");
        for (int attempt = 1; attempt <= 2; attempt++) {
            HttpURLConnection conn = null;
            try {
                File parent = dest.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                URL parsed = new URL(url);
                String host = parsed.getHost() != null ? parsed.getHost().toLowerCase(Locale.US) : "";
                conn = (HttpURLConnection) parsed.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setRequestProperty("User-Agent", buildUserAgent());
                // Only attach Samsung Cloud Bearer token to Samsung Cloud API hosts, never presigned CDN URLs.
                if (!TextUtils.isEmpty(bearerOrNull)
                        && (host.endsWith(".samsungcloud.com") || host.endsWith(".samsungosp.com"))) {
                    conn.setRequestProperty("Authorization", bearerOrNull);
                }
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    Log.w(TAG, "downloadFile failed status=" + code + " attempt=" + attempt + " host=" + host);
                    if (attempt < 2 && isTransientHttpStatus(code)) {
                        sleepQuietly(400L);
                        continue;
                    }
                    return false;
                }
                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[16384];
                    long total = 0L;
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > 64L * 1024 * 1024) {
                            throw new IOException("Downloaded file exceeds 64 MiB limit");
                        }
                        out.write(buf, 0, n);
                    }
                }
                if (dest.exists()) dest.delete();
                return tmp.renameTo(dest);
            } catch (Throwable t) {
                if (conn != null) conn.disconnect();
                Log.w(TAG, "downloadFile exception attempt=" + attempt, t);
                if (tmp.exists()) tmp.delete();
                if (attempt < 2 && (t instanceof IOException)) {
                    sleepQuietly(400L);
                    continue;
                }
                return false;
            }
        }
        return false;
    }

    // --- Helpers ---

    private static void collectFilesMap(JSONArray files, String recordId, Map<String, String> out) {
        if (files == null) return;
        for (int i = 0; i < files.length(); i++) {
            JSONObject f = files.optJSONObject(i);
            if (f == null) continue;
            String url = optNullableString(f, "url");
            String hash = optNullableString(f, "hash");
            if (!TextUtils.isEmpty(url)) {
                if (!TextUtils.isEmpty(hash)) out.put(hash, url);
                if (!TextUtils.isEmpty(recordId)) out.put(recordId, url);
            }
        }
    }

    public static HttpResult executeHttp(
            String method,
            String urlStr,
            Map<String, String> headers,
            byte[] payload,
            String contentType) throws IOException {
        final int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                HttpResult res = executeHttpOnce(method, urlStr, headers, payload, contentType);
                if (isTransientHttpStatus(res.status) && attempt < maxAttempts) {
                    Log.w(TAG, "Transient HTTP " + res.status + " for " + method + " " + urlStr
                            + " (attempt " + attempt + "/" + maxAttempts + "), retrying");
                    sleepQuietly(500L);
                    continue;
                }
                return res;
            } catch (IOException e) {
                if (attempt >= maxAttempts) {
                    throw e;
                }
                Log.w(TAG, "Transient IOException for " + method + " " + urlStr
                        + " (attempt " + attempt + "/" + maxAttempts + "): " + e.getMessage());
                sleepQuietly(400L);
            }
        }
        throw new IOException("Unreachable executeHttp exit");
    }

    private static HttpResult executeHttpOnce(
            String method,
            String urlStr,
            Map<String, String> headers,
            byte[] payload,
            String contentType) throws IOException {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(false);
            if (headers != null) {
                for (Map.Entry<String, String> e : headers.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        conn.setRequestProperty(e.getKey(), e.getValue());
                    }
                }
            }
            if (payload != null) {
                conn.setDoOutput(true);
                if (!TextUtils.isEmpty(contentType)) {
                    conn.setRequestProperty("Content-Type", contentType);
                }
                conn.setFixedLengthStreamingMode(payload.length);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload);
                }
            }
            int status = conn.getResponseCode();
            InputStream raw = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String body = "";
            if (raw != null) {
                String enc = conn.getContentEncoding();
                try (InputStream in = (enc != null && enc.toLowerCase(Locale.US).contains("gzip"))
                        ? new GZIPInputStream(raw)
                        : raw) {
                    body = readStream(in);
                }
            }
            return new HttpResult(status, body);
        } catch (IOException | RuntimeException e) {
            if (conn != null) conn.disconnect();
            throw e;
        }
    }

    private static String readStream(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > 16 * 1024 * 1024) {
                throw new IOException("HTTP response exceeds 16 MB cap");
            }
            baos.write(buf, 0, n);
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static byte[] readFileBytes(File file) throws IOException {
        byte[] out = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            int off = 0;
            while (off < out.length) {
                int r = fis.read(out, off, out.length - off);
                if (r < 0) break;
                off += r;
            }
        }
        return out;
    }

    private static String generateValidationKey(String fileHashHex, String bearer) throws Exception {
        String raw = bearer.startsWith("Bearer ") ? bearer.substring(7) : bearer;
        byte[] tokenHash = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
        byte[] fileHash = decodeHex(fileHashHex);
        byte[] xored = new byte[Math.min(fileHash.length, tokenHash.length)];
        for (int i = 0; i < xored.length; i++) {
            xored[i] = (byte) (fileHash[i] ^ tokenHash[i]);
        }
        return encodeHex(xored);
    }

    private static String sha256HexFile(File file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] buf = new byte[8192];
        try (FileInputStream fis = new FileInputStream(file)) {
            int n;
            while ((n = fis.read(buf)) != -1) {
                md.update(buf, 0, n);
            }
        }
        return encodeHex(md.digest());
    }

    private static String sha256Hex(byte[] data) {
        try {
            return encodeHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (Throwable t) {
            return "";
        }
    }

    private static byte[] decodeHex(String s) {
        int len = s.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            out[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
        }
        return out;
    }

    private static String encodeHex(byte[] bytes) {
        char[] digits = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = digits[v >>> 4];
            out[i * 2 + 1] = digits[v & 0x0F];
        }
        return new String(out);
    }

    public static final class HttpStatusException extends Exception {
        public final int status;
        public final String body;

        public HttpStatusException(int status, String body) {
            super("HTTP " + status + ": " + body);
            this.status = status;
            this.body = body;
        }
    }
}
