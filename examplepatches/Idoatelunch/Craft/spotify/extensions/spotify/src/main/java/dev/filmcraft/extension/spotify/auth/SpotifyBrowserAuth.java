package dev.filmcraft.extension.spotify.auth;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import dev.filmcraft.extension.spotify.mornye.MornyeDownloadService;
import dev.filmcraft.extension.spotify.mornye.MornyeNative;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.net.ssl.HttpsURLConnection;

/**
 * OAuth 2.0 Authorization Code + PKCE (S256) sign-in using a real Chrome Custom Tab
 * and an RFC 8252 loopback listener on 127.0.0.1.
 *
 * Security notes:
 * - No WebView, no JavaScript injection, no header spoofing.
 * - Uses Spotify's documented authorization endpoint and token endpoint.
 * - Validates CSRF state in constant time.
 * - Never logs authorization codes, PKCE verifiers, access tokens, or auth blobs.
 */
public final class SpotifyBrowserAuth {
    private static final String TAG = "FilmCraftAuth";

    // Public Spotify desktop/librespot PKCE client identifier.
    private static final String CLIENT_ID = "65b708073fc0480ea92a077233ca87bd";
    private static final String AUTH_ENDPOINT = "https://accounts.spotify.com/authorize";
    private static final String TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token";
    private static final String APRESOLVE_ENDPOINT = "https://apresolve.spotify.com/?type=accesspoint";
    private static final String SCOPE = "streaming";
    private static final String CALLBACK_PATH = "/login";
    private static final int PREFERRED_PORT = 8888;
    private static final int WAIT_TIMEOUT_MS = 5 * 60 * 1000;
    private static final int HTTP_TIMEOUT_MS = 15 * 1000;

    private static final String EXTRA_CUSTOM_TABS_SESSION = "android.support.customtabs.extra.SESSION";
    private static final String EXTRA_CUSTOM_TABS_TOOLBAR_COLOR = "android.support.customtabs.extra.TOOLBAR_COLOR";
    private static final String PREFS_NAME = "filmcraft_oauth_session";
    private static final String KEY_REFRESH_CT = "rt_ct";
    private static final String KEY_REFRESH_IV = "rt_iv";
    private static final String KEYSTORE_ALIAS = "filmcraft_spotify_oauth_v1";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean restoreStarted = new AtomicBoolean(false);
    private static volatile AuthSession activeSession;

    private SpotifyBrowserAuth() {}

    public static void start(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        cancelActive();

        final AuthSession session = new AuthSession(activity);
        activeSession = session;
        session.begin();
    }

    public static void cancelActive() {
        AuthSession prev = activeSession;
        if (prev != null) {
            prev.cancel();
            activeSession = null;
        }
    }

    public static boolean hasSavedRefreshToken(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.contains(KEY_REFRESH_CT) && prefs.contains(KEY_REFRESH_IV);
    }

    public static void clearSavedSession(Context ctx) {
        restoreStarted.set(true);
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply();
            Log.i(TAG, "Cleared saved OAuth refresh session");
        } catch (Throwable t) {
            Log.w(TAG, "Failed clearing OAuth refresh session: " + t.getClass().getSimpleName());
        }
    }

    /**
     * Attempts at most once per process lifetime to refresh the saved OAuth 2.0
     * refresh token (stored AES-256-GCM encrypted in AndroidKeyStore) and restore
     * the Spotify session after cold restart.
     */
    public static void tryRestoreSessionIfNeeded(final Context ctx) {
        if (ctx == null || activeSession != null) return;
        if (!hasSavedRefreshToken(ctx)) return;
        if (!restoreStarted.compareAndSet(false, true)) return;

        final Context appCtx = ctx.getApplicationContext();
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                restoreSession(appCtx);
            }
        }, "FilmCraft-OAuth-Restore");
        worker.setDaemon(true);
        worker.start();
    }

    private static void restoreSession(Context appCtx) {
        String refreshToken = null;
        try {
            refreshToken = loadRefreshToken(appCtx);
            if (refreshToken == null || refreshToken.isEmpty()) {
                Log.w(TAG, "Saved OAuth refresh token unavailable; manual sign-in required");
                return;
            }
            Log.i(TAG, "Restoring Spotify session via saved OAuth refresh token");
            TokenResult refreshed = refreshAccessToken(refreshToken);
            if (refreshed.refreshToken != null && !refreshed.refreshToken.isEmpty()) {
                saveRefreshToken(appCtx, refreshed.refreshToken);
            }
            Log.i(TAG, "OAuth refresh succeeded (expiresIn=" + refreshed.expiresInSec + "s)");

            String endpointsJson = fetchApEndpointsJsonStatic();
            String deviceId = SpotifyAuthBridge.getDeviceId();
            if (deviceId == null || deviceId.isEmpty()) {
                deviceId = "filmcraft-android";
            }
            String apRaw = MornyeNative.exchangeOAuthToken(refreshed.accessToken, deviceId, endpointsJson);
            JSONObject apJson = new JSONObject(apRaw);
            if (!apJson.optBoolean("ok", false)) {
                Log.w(TAG, "Restore AP exchange failed: " + apJson.optString("error", "unknown"));
                return;
            }
            JSONObject data = apJson.optJSONObject("data");
            String username = data != null ? data.optString("username", "") : "";
            String blobB64 = data != null ? data.optString("auth_blob_b64", "") : "";
            if (username.isEmpty() || blobB64.isEmpty()) {
                Log.w(TAG, "Restore AP exchange returned incomplete credentials");
                return;
            }
            byte[] authBlob = Base64.decode(blobB64, Base64.DEFAULT);
            Log.i(TAG, "Restore AP exchange succeeded (blobLen=" + authBlob.length + ")");
            SpotifyAuthBridge.persistAndOpen(
                    null, appCtx, username, authBlob, deviceId,
                    refreshed.accessToken, refreshed.expiresInSec, false
            );
        } catch (RevokedTokenException revoked) {
            Log.w(TAG, "Saved OAuth refresh token rejected (" + revoked.getMessage() + "); clearing");
            clearSavedSession(appCtx);
        } catch (Throwable t) {
            Log.w(TAG, "OAuth session restore failed: " + t.getClass().getSimpleName() + ": " + safeMsg(t));
        } finally {
            refreshToken = null;
        }
    }

    private static final class AuthSession {
        private final WeakReference<Activity> activityRef;
        private final Context appCtx;
        private final String packageName;
        private final AtomicBoolean cancelled = new AtomicBoolean(false);
        private final AtomicBoolean finished = new AtomicBoolean(false);
        private volatile ServerSocket serverSocket;
        private volatile AlertDialog waitingDialog;

        AuthSession(Activity activity) {
            this.activityRef = new WeakReference<>(activity);
            this.appCtx = activity.getApplicationContext();
            this.packageName = activity.getPackageName();
        }

        void begin() {
            final Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing()) return;

            ServerSocket socket = openLoopbackSocket();
            if (socket == null) {
                SpotifyAuthBridge.showError(activity, "Could not open local loopback port for OAuth callback.");
                return;
            }
            this.serverSocket = socket;
            final int port = socket.getLocalPort();
            final String redirectUri = "http://127.0.0.1:" + port + CALLBACK_PATH;

            final byte[] verifierBytes = new byte[32];
            final byte[] stateBytes = new byte[16];
            SecureRandom rng = new SecureRandom();
            rng.nextBytes(verifierBytes);
            rng.nextBytes(stateBytes);

            final String codeVerifier = base64Url(verifierBytes);
            final String state = base64Url(stateBytes);
            Arrays.fill(verifierBytes, (byte) 0);
            Arrays.fill(stateBytes, (byte) 0);

            final String codeChallenge;
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                codeChallenge = base64Url(md.digest(codeVerifier.getBytes("US-ASCII")));
            } catch (Exception e) {
                closeSocketQuietly();
                SpotifyAuthBridge.showError(activity, "SHA-256 unavailable for PKCE challenge.");
                return;
            }

            final String authUrl;
            try {
                authUrl = AUTH_ENDPOINT
                        + "?client_id=" + enc(CLIENT_ID)
                        + "&response_type=code"
                        + "&redirect_uri=" + enc(redirectUri)
                        + "&code_challenge=" + enc(codeChallenge)
                        + "&code_challenge_method=S256"
                        + "&state=" + enc(state)
                        + "&scope=" + enc(SCOPE);
            } catch (Exception e) {
                closeSocketQuietly();
                SpotifyAuthBridge.showError(activity, "Could not construct Spotify sign-in URL.");
                return;
            }

            MornyeDownloadService.setAuthWaiting(appCtx, true);
            showWaitingDialog(activity);
            if (!launchCustomTab(activity, authUrl)) {
                MornyeDownloadService.setAuthWaiting(appCtx, false);
                dismissDialog();
                closeSocketQuietly();
                SpotifyAuthBridge.showError(activity, "No web browser available to open Spotify sign-in.");
                return;
            }

            Log.i(TAG, "Opened browser OAuth PKCE flow on loopback port " + port);

            Thread worker = new Thread(new Runnable() {
                @Override
                public void run() {
                    runFlow(redirectUri, codeVerifier, state);
                }
            }, "FilmCraft-OAuth");
            worker.setDaemon(true);
            worker.start();
        }

        void cancel() {
            if (cancelled.compareAndSet(false, true)) {
                MornyeDownloadService.setAuthWaiting(appCtx, false);
                closeSocketQuietly();
                dismissDialog();
                Log.i(TAG, "Browser OAuth flow cancelled");
            }
        }

        private void runFlow(String redirectUri, String codeVerifier, String expectedState) {
            try {
                Map<String, String> query = awaitCallback(serverSocket);
                closeSocketQuietly();

                if (cancelled.get()) return;
                if (query == null) {
                    finishWithError("Sign-in timed out before the browser returned.");
                    return;
                }

                String error = query.get("error");
                if (error != null && !error.isEmpty()) {
                    String desc = query.get("error_description");
                    String msg = "access_denied".equals(error)
                            ? "Sign-in was cancelled in the browser."
                            : "Spotify returned error: " + error + (desc != null && !desc.isEmpty() ? " (" + desc + ")" : "");
                    finishWithError(msg);
                    return;
                }

                String receivedState = query.get("state");
                if (receivedState == null
                        || !MessageDigest.isEqual(
                                expectedState.getBytes("UTF-8"),
                                receivedState.getBytes("UTF-8"))) {
                    finishWithError("OAuth state verification failed. Please try signing in again.");
                    return;
                }

                String code = query.get("code");
                if (code == null || code.isEmpty()) {
                    finishWithError("Spotify did not return an authorization code.");
                    return;
                }

                Log.i(TAG, "OAuth callback received (state=ok)");
                updateWaitingMessage("Exchanging authorization code with Spotify…");

                TokenResult tokenResult = exchangeCodeForToken(code, redirectUri, codeVerifier);
                if (cancelled.get()) return;
                Log.i(TAG, "OAuth code exchanged for access token (expiresIn=" + tokenResult.expiresInSec
                        + "s, hasRefresh=" + (tokenResult.refreshToken != null && !tokenResult.refreshToken.isEmpty()) + ")");
                if (tokenResult.refreshToken != null && !tokenResult.refreshToken.isEmpty()) {
                    saveRefreshToken(appCtx, tokenResult.refreshToken);
                }

                updateWaitingMessage("Creating Spotify session credentials…");
                String endpointsJson = fetchApEndpointsJson();
                Log.i(TAG, "Calling native Spotify AP exchange");
                String deviceId = SpotifyAuthBridge.getDeviceId();
                if (deviceId == null || deviceId.isEmpty()) {
                    deviceId = "filmcraft-android";
                }

                String apRaw = MornyeNative.exchangeOAuthToken(tokenResult.accessToken, deviceId, endpointsJson);
                if (cancelled.get()) return;

                JSONObject apJson = new JSONObject(apRaw);
                if (!apJson.optBoolean("ok", false)) {
                    String err = apJson.optString("error", "Unknown access point error");
                    Log.w(TAG, "AP token exchange failed: " + err);
                    finishWithError("Spotify session exchange failed: " + err);
                    return;
                }

                JSONObject data = apJson.optJSONObject("data");
                String username = data != null ? data.optString("username", "") : "";
                String blobB64 = data != null ? data.optString("auth_blob_b64", "") : "";
                if (username.isEmpty() || blobB64.isEmpty()) {
                    finishWithError("Spotify returned incomplete session credentials.");
                    return;
                }

                byte[] authBlob = Base64.decode(blobB64, Base64.DEFAULT);
                long credType = data != null ? data.optLong("cred_type", -1L) : -1L;
                Log.i(TAG, "Spotify AP exchange succeeded (credType=" + credType + ", blobLen=" + authBlob.length + ")");
                dismissDialog();
                finished.set(true);

                Activity activity = activityRef.get();
                SpotifyAuthBridge.persistAndRestart(
                        activity, appCtx, username, authBlob, deviceId,
                        tokenResult.accessToken, tokenResult.expiresInSec
                );
            } catch (Throwable t) {
                if (cancelled.get()) return;
                Log.e(TAG, "Browser OAuth flow error: " + t.getClass().getName() + ": " + safeMsg(t));
                finishWithError("Sign-in failed (" + t.getClass().getSimpleName() + "): " + safeMsg(t));
            } finally {
                MornyeDownloadService.setAuthWaiting(appCtx, false);
                closeSocketQuietly();
                if (activeSession == this) {
                    activeSession = null;
                }
            }
        }

        private Map<String, String> awaitCallback(ServerSocket ss) throws Exception {
            long deadline = System.currentTimeMillis() + WAIT_TIMEOUT_MS;
            while (!cancelled.get()) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    return null;
                }
                ss.setSoTimeout((int) Math.min(remaining, 15_000L));
                Socket client;
                try {
                    client = ss.accept();
                } catch (SocketTimeoutException e) {
                    continue;
                }
                try {
                    client.setSoTimeout(5000);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), "US-ASCII"));
                    String requestLine = reader.readLine();
                    if (requestLine == null) {
                        continue;
                    }
                    // Consume remaining headers.
                    String line;
                    while ((line = reader.readLine()) != null && !line.isEmpty()) {
                        // Drain request headers without logging.
                    }
                    String[] parts = requestLine.split(" ");
                    if (parts.length < 2 || !"GET".equalsIgnoreCase(parts[0])) {
                        writeHttpResponse(client.getOutputStream(), 400, "Bad Request",
                                renderHtml("Invalid request", "Please restart sign-in from the app.", false));
                        continue;
                    }
                    String target = parts[1];
                    int qIdx = target.indexOf('?');
                    String path = qIdx >= 0 ? target.substring(0, qIdx) : target;
                    if (!CALLBACK_PATH.equals(path)) {
                        writeHttpResponse(client.getOutputStream(), 404, "Not Found",
                                renderHtml("Not found", "Waiting for Spotify callback…", false));
                        continue;
                    }
                    Map<String, String> params = qIdx >= 0
                            ? parseQuery(target.substring(qIdx + 1))
                            : new HashMap<String, String>();
                    boolean hasError = params.containsKey("error");
                    writeHttpResponse(
                            client.getOutputStream(),
                            200,
                            "OK",
                            renderHtml(
                                    hasError ? "Sign-in cancelled" : "Sign-in received",
                                    hasError
                                            ? "Return to the app to try again."
                                            : "You can close this tab and return to the app to finish connecting.",
                                    !hasError
                            )
                    );
                    return params;
                } finally {
                    try {
                        client.close();
                    } catch (Exception ignored) {
                    }
                }
            }
            return null;
        }

        private TokenResult exchangeCodeForToken(String code, String redirectUri, String codeVerifier) throws Exception {
            String body = "grant_type=authorization_code"
                    + "&client_id=" + enc(CLIENT_ID)
                    + "&code=" + enc(code)
                    + "&redirect_uri=" + enc(redirectUri)
                    + "&code_verifier=" + enc(codeVerifier);
            byte[] payload = body.getBytes("UTF-8");

            HttpsURLConnection conn = (HttpsURLConnection) new URL(TOKEN_ENDPOINT).openConnection();
            try {
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(HTTP_TIMEOUT_MS);
                conn.setReadTimeout(HTTP_TIMEOUT_MS);
                conn.setDoOutput(true);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setRequestProperty("Accept", "application/json");
                conn.setFixedLengthStreamingMode(payload.length);

                OutputStream os = conn.getOutputStream();
                try {
                    os.write(payload);
                    os.flush();
                } finally {
                    os.close();
                }

                int status = conn.getResponseCode();
                InputStream is = status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream();
                String resp = readAll(is);
                if (status < 200 || status >= 300) {
                    String errCode = "HTTP " + status;
                    try {
                        JSONObject errJson = new JSONObject(resp);
                        errCode = errJson.optString("error", errCode);
                    } catch (Exception ignored) {
                    }
                    throw new IllegalStateException("Token exchange rejected (" + errCode + ")");
                }
                JSONObject json = new JSONObject(resp);
                String accessToken = json.optString("access_token", "");
                if (accessToken.isEmpty()) {
                    throw new IllegalStateException("Token response missing access_token");
                }
                String refreshToken = json.optString("refresh_token", "");
                long expiresIn = json.optLong("expires_in", 3600L);
                return new TokenResult(accessToken, refreshToken, expiresIn);
            } finally {
                conn.disconnect();
                Arrays.fill(payload, (byte) 0);
            }
        }

        private String fetchApEndpointsJson() {
            return fetchApEndpointsJsonStatic();
        }

        private void showWaitingDialog(final Activity activity) {
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    if (cancelled.get() || finished.get() || activity.isFinishing()
                            || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                        return;
                    }
                    AlertDialog dialog = new AlertDialog.Builder(activity)
                            .setTitle("Browser Sign-In")
                            .setMessage("Complete sign-in in your browser tab to connect Spotify.")
                            .setCancelable(true)
                            .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d, int which) {
                                    cancel();
                                }
                            })
                            .setOnCancelListener(new DialogInterface.OnCancelListener() {
                                @Override
                                public void onCancel(DialogInterface d) {
                                    cancel();
                                }
                            })
                            .create();
                    waitingDialog = dialog;
                    try {
                        dialog.show();
                    } catch (Throwable ignored) {
                        waitingDialog = null;
                    }
                }
            });
        }

        private void updateWaitingMessage(final String message) {
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    AlertDialog d = waitingDialog;
                    if (d != null && d.isShowing()) {
                        d.setMessage(message);
                    }
                }
            });
        }

        private void dismissDialog() {
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    AlertDialog d = waitingDialog;
                    waitingDialog = null;
                    if (d != null && d.isShowing()) {
                        try {
                            d.dismiss();
                        } catch (Exception ignored) {
                        }
                    }
                }
            });
        }

        private void finishWithError(String message) {
            dismissDialog();
            finished.set(true);
            SpotifyAuthBridge.showError(activityRef.get(), message);
        }

        private void closeSocketQuietly() {
            ServerSocket ss = serverSocket;
            serverSocket = null;
            if (ss != null) {
                try {
                    ss.close();
                } catch (Exception ignored) {
                }
            }
        }

        private String renderHtml(String title, String body, boolean showReturnButton) {
            String safePkg = packageName.replaceAll("[^A-Za-z0-9._]", "");
            String btn = showReturnButton
                    ? "<p style=\"margin-top:24px\"><a class=\"btn\" href=\"intent://#Intent;package="
                        + safePkg
                        + ";action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;end\">Return to App</a></p>"
                    : "";
            return "<!doctype html><html><head><meta charset=\"utf-8\">"
                    + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                    + "<title>" + escHtml(title) + "</title>"
                    + "<style>body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;"
                    + "background:#121212;color:#fff;font-family:system-ui,-apple-system,sans-serif;text-align:center;padding:24px}"
                    + ".card{max-width:360px;background:#1e1e1e;border:1px solid #2e2e2e;border-radius:16px;padding:28px}"
                    + "h1{font-size:20px;margin:0 0 12px;color:#1ed760}p{font-size:14px;line-height:1.5;color:#d0d0d0;margin:0}"
                    + ".btn{display:inline-block;background:#1db954;color:#000;text-decoration:none;font-weight:700;"
                    + "padding:12px 24px;border-radius:999px}</style></head>"
                    + "<body><div class=\"card\"><h1>" + escHtml(title) + "</h1><p>" + escHtml(body) + "</p>"
                    + btn + "</div></body></html>";
        }
    }

    private static final class TokenResult {
        final String accessToken;
        final String refreshToken;
        final long expiresInSec;

        TokenResult(String accessToken, String refreshToken, long expiresInSec) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresInSec = expiresInSec;
        }
    }

    private static final class RevokedTokenException extends Exception {
        RevokedTokenException(String msg) {
            super(msg);
        }
    }

    private static TokenResult refreshAccessToken(String refreshToken) throws Exception {
        String body = "grant_type=refresh_token"
                + "&client_id=" + enc(CLIENT_ID)
                + "&refresh_token=" + enc(refreshToken);
        byte[] payload = body.getBytes("UTF-8");

        HttpsURLConnection conn = (HttpsURLConnection) new URL(TOKEN_ENDPOINT).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(HTTP_TIMEOUT_MS);
            conn.setReadTimeout(HTTP_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("Accept", "application/json");
            conn.setFixedLengthStreamingMode(payload.length);

            OutputStream os = conn.getOutputStream();
            try {
                os.write(payload);
                os.flush();
            } finally {
                os.close();
            }

            int status = conn.getResponseCode();
            InputStream is = status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream();
            String resp = readAll(is);
            if (status < 200 || status >= 300) {
                String errCode = "HTTP " + status;
                try {
                    errCode = new JSONObject(resp).optString("error", errCode);
                } catch (Exception ignored) {
                }
                if ("invalid_grant".equals(errCode) || "invalid_client".equals(errCode)) {
                    throw new RevokedTokenException(errCode);
                }
                throw new IllegalStateException("Refresh rejected (" + errCode + ")");
            }
            JSONObject json = new JSONObject(resp);
            String accessToken = json.optString("access_token", "");
            if (accessToken.isEmpty()) {
                throw new IllegalStateException("Refresh response missing access_token");
            }
            String rotatedRefresh = json.optString("refresh_token", "");
            long expiresIn = json.optLong("expires_in", 3600L);
            return new TokenResult(accessToken, rotatedRefresh, expiresIn);
        } finally {
            conn.disconnect();
            Arrays.fill(payload, (byte) 0);
        }
    }

    private static String fetchApEndpointsJsonStatic() {
        HttpsURLConnection conn = null;
        try {
            conn = (HttpsURLConnection) new URL(APRESOLVE_ENDPOINT).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() == 200) {
                JSONObject obj = new JSONObject(readAll(conn.getInputStream()));
                JSONArray arr = obj.optJSONArray("accesspoint");
                if (arr != null && arr.length() > 0) {
                    JSONArray filtered = new JSONArray();
                    for (int i = 0; i < arr.length(); i++) {
                        String ep = arr.optString(i, "").trim();
                        if (!ep.isEmpty() && ep.contains(":")) {
                            filtered.put(ep);
                        }
                    }
                    if (filtered.length() > 0) {
                        return filtered.toString();
                    }
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "apresolve lookup failed, using default endpoints: " + e.getClass().getSimpleName());
        } finally {
            if (conn != null) conn.disconnect();
        }
        return "[]";
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        KeyStore.Entry entry = ks.getEntry(KEYSTORE_ALIAS, null);
        if (entry instanceof KeyStore.SecretKeyEntry) {
            return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        }
        KeyGenerator gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        gen.init(new KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return gen.generateKey();
    }

    private static void saveRefreshToken(Context ctx, String refreshToken) {
        if (ctx == null || refreshToken == null || refreshToken.isEmpty()) return;
        byte[] plain = null;
        try {
            SecretKey key = getOrCreateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            plain = refreshToken.getBytes("UTF-8");
            byte[] ct = cipher.doFinal(plain);
            byte[] iv = cipher.getIV();
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_REFRESH_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                    .putString(KEY_REFRESH_CT, Base64.encodeToString(ct, Base64.NO_WRAP))
                    .apply();
            Log.i(TAG, "Saved encrypted OAuth refresh token in AndroidKeyStore prefs");
        } catch (Throwable t) {
            Log.w(TAG, "Could not persist encrypted refresh token: " + t.getClass().getSimpleName());
        } finally {
            if (plain != null) Arrays.fill(plain, (byte) 0);
        }
    }

    private static String loadRefreshToken(Context ctx) {
        if (ctx == null) return null;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String ivB64 = prefs.getString(KEY_REFRESH_IV, null);
        String ctB64 = prefs.getString(KEY_REFRESH_CT, null);
        if (ivB64 == null || ctB64 == null) return null;
        byte[] plain = null;
        try {
            SecretKey key = getOrCreateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP)));
            plain = cipher.doFinal(Base64.decode(ctB64, Base64.NO_WRAP));
            return new String(plain, "UTF-8");
        } catch (Throwable t) {
            Log.w(TAG, "Could not decrypt saved refresh token: " + t.getClass().getSimpleName());
            return null;
        } finally {
            if (plain != null) Arrays.fill(plain, (byte) 0);
        }
    }

    private static ServerSocket openLoopbackSocket() {
        try {
            InetAddress loopback = InetAddress.getByName("127.0.0.1");
            try {
                ServerSocket preferred = new ServerSocket();
                preferred.setReuseAddress(true);
                preferred.bind(new java.net.InetSocketAddress(loopback, PREFERRED_PORT), 4);
                return preferred;
            } catch (Exception busy) {
                ServerSocket ephemeral = new ServerSocket();
                ephemeral.setReuseAddress(true);
                ephemeral.bind(new java.net.InetSocketAddress(loopback, 0), 4);
                return ephemeral;
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed binding loopback socket: " + e.getClass().getSimpleName());
            return null;
        }
    }

    private static boolean launchCustomTab(Activity activity, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.addCategory(Intent.CATEGORY_BROWSABLE);
        Bundle extras = new Bundle();
        if (Build.VERSION.SDK_INT >= 18) {
            extras.putBinder(EXTRA_CUSTOM_TABS_SESSION, null);
        }
        extras.putInt(EXTRA_CUSTOM_TABS_TOOLBAR_COLOR, 0xFF121212);
        intent.putExtras(extras);
        try {
            activity.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException first) {
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                fallback.addCategory(Intent.CATEGORY_BROWSABLE);
                activity.startActivity(fallback);
                return true;
            } catch (ActivityNotFoundException second) {
                return false;
            }
        }
    }

    private static void writeHttpResponse(OutputStream os, int status, String reason, String html) throws Exception {
        byte[] body = html.getBytes("UTF-8");
        String headers = "HTTP/1.1 " + status + " " + reason + "\r\n"
                + "Content-Type: text/html; charset=utf-8\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Content-Security-Policy: default-src 'none'; style-src 'unsafe-inline'\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        os.write(headers.getBytes("US-ASCII"));
        os.write(body);
        os.flush();
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> out = new HashMap<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            try {
                String k = eq >= 0 ? URLDecoder.decode(pair.substring(0, eq), "UTF-8")
                        : URLDecoder.decode(pair, "UTF-8");
                String v = eq >= 0 ? URLDecoder.decode(pair.substring(eq + 1), "UTF-8") : "";
                out.put(k, v);
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            try {
                is.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static String base64Url(byte[] bytes) {
        return Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    private static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    private static String escHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String safeMsg(Throwable t) {
        String m = t.getMessage();
        return (m != null && !m.isEmpty()) ? m : t.getClass().getSimpleName();
    }
}
