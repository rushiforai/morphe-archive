package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Base64;
import android.util.Log;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Fetches Reddit's anonymous loid token on a cookie-free client and keeps it in memory (S4, ADR 0013). */
final class SignedOutToken {
    private static final String LOG_TAG = "TweakboxSignedOut";
    private static final String LOID_TOKEN_URL = "https://www.reddit.com/auth/v2/oauth/access-token/loid";
    private static final String LOID_TOKEN_BODY = "{\"scopes\":[\"*\",\"email\",\"pii\",\"adsread\",\"adsedit\"]}";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");
    private static final long TOKEN_SAFETY_MARGIN_MS = 60_000L;

    private static final Object LOCK = new Object();
    private static final ThreadLocal<Boolean> BUILDING_CLIENT = new ThreadLocal<>();
    private static final OkHttpClient HTTP = buildClient();

    private static volatile String cachedToken;
    private static volatile long cachedTokenExpiryMs;

    private SignedOutToken() {}

    /** True while this class builds its own client, which must not get the interceptor. */
    static boolean isBuildingClient() {
        return Boolean.TRUE.equals(BUILDING_CLIENT.get());
    }

    private static OkHttpClient buildClient() {
        return plainClient(15);
    }

    /** A cookie-free client outside Reddit's interceptors, for the token and the archive. */
    static OkHttpClient plainClient(long timeoutSeconds) {
        BUILDING_CLIENT.set(Boolean.TRUE);
        try {
            return new OkHttpClient.Builder()
                .followRedirects(false)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .callTimeout(timeoutSeconds, TimeUnit.SECONDS)
                .build();
        } finally {
            BUILDING_CLIENT.remove();
        }
    }

    /** Acquires or returns a cached cookie-free anonymous loid OAuth Bearer token. */
    static String get(Context context, boolean forceRefresh) {
        long now = System.currentTimeMillis();
        if (!forceRefresh) {
            String current = cachedToken;
            if (current != null && !current.isEmpty() && now + TOKEN_SAFETY_MARGIN_MS < cachedTokenExpiryMs) {
                return current;
            }
        }
        synchronized (LOCK) {
            now = System.currentTimeMillis();
            if (!forceRefresh) {
                String current = cachedToken;
                if (current != null && !current.isEmpty() && now + TOKEN_SAFETY_MARGIN_MS < cachedTokenExpiryMs) {
                    return current;
                }
            }
            if (context == null) {
                Log.w(LOG_TAG, "No Context available for oauth_client_id");
                return null;
            }
            String clientId = resolveOAuthClientId(context);
            if (clientId == null || clientId.isEmpty()) {
                Log.w(LOG_TAG, "Missing oauth_client_id string resource");
                return null;
            }
            try {
                String basic = "Basic " + Base64.encodeToString(
                    (clientId + ":").getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP
                );
                Request req = new Request.Builder()
                    .url(LOID_TOKEN_URL)
                    .post(RequestBody.create(LOID_TOKEN_BODY, JSON_MEDIA_TYPE))
                    .header("Authorization", basic)
                    .header("User-Agent", buildUserAgent(context))
                    .header("Accept", "application/json")
                    .build();
                try (Response resp = HTTP.newCall(req).execute()) {
                    int code = resp.code();
                    ResponseBody body = resp.body();
                    String text = body != null ? body.string() : "";
                    if (!resp.isSuccessful()) {
                        Log.w(LOG_TAG, "loid token request failed HTTP " + code);
                        return null;
                    }
                    JSONObject json = new JSONObject(text);
                    String token = json.optString("access_token", "");
                    if (token.isEmpty()) {
                        Log.w(LOG_TAG, "loid token response missing access_token");
                        return null;
                    }
                    long expiresInSec = json.optLong("expires_in", 3600L);
                    long expiryTs = json.optLong("expiry_ts", 0L);
                    long expiryMs = expiryTs > 0L
                        ? (expiryTs < 10_000_000_000L ? expiryTs * 1000L : expiryTs)
                        : System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(Math.max(300L, expiresInSec));
                    cachedToken = token;
                    cachedTokenExpiryMs = expiryMs;
                    if (Diagnostics.RECORDING) Diagnostics.event("Acquired anonymous loid token (expiresIn=" + expiresInSec + "s)");
                    return token;
                }
            } catch (Throwable t) {
                Log.w(LOG_TAG, "loid token fetch error (" + t.getClass().getSimpleName() + ")");
                return null;
            }
        }
    }

    private static String resolveOAuthClientId(Context context) {
        try {
            int id = context.getResources().getIdentifier("oauth_client_id", "string", context.getPackageName());
            if (id != 0) {
                return context.getString(id);
            }
        } catch (Throwable ignored) {
            // Handled by caller.
        }
        return null;
    }

    static String buildUserAgent(Context context) {
        String version = "2026.50.0";
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (info != null && info.versionName != null && !info.versionName.isEmpty()) {
                version = info.versionName;
            }
        } catch (Throwable ignored) {
            // Fall back to pinned version string.
        }
        return "Reddit/Version " + version + "/Build 0/Android " + Build.VERSION.RELEASE;
    }
}
