package app.geniusboard.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public final class GeniusBoardAuth {
    private static final String TAG = "GeniusBoardAuth";

    public static final String OPENAI_CLIENT_ID = "app_EMoamEEZ73f0CkXaXp7hrann";
    public static final String OPENAI_AUTH_URL = "https://auth.openai.com/oauth/authorize";
    public static final String OPENAI_TOKEN_URL = "https://auth.openai.com/oauth/token";
    public static final int OPENAI_CALLBACK_PORT = 1455;
    public static final String OPENAI_REDIRECT_URI = "http://localhost:1455/auth/callback";

    public static final String GEMINI_KEY_URL = "https://aistudio.google.com/apikey";
    public static final String CLAUDE_KEY_URL = "https://console.anthropic.com/settings/keys";

    private static final long OAUTH_TIMEOUT_MS = 5 * 60 * 1000L;
    private static final String EXTRA_CUSTOM_TABS_SESSION = "android.support.customtabs.extra.SESSION";
    private static final String EXTRA_CUSTOM_TABS_TOOLBAR_COLOR = "android.support.customtabs.extra.TOOLBAR_COLOR";
    private static final String EXTRA_CUSTOM_TABS_TITLE_VISIBILITY = "android.support.customtabs.extra.TITLE_VISIBILITY";

    private static final String EXTRA_CUSTOM_TABS_INITIAL_HEIGHT =
            "androidx.browser.customtabs.extra.INITIAL_ACTIVITY_HEIGHT_PX";
    private static final String EXTRA_CUSTOM_TABS_RESIZE_BEHAVIOR =
            "androidx.browser.customtabs.extra.ACTIVITY_HEIGHT_RESIZE_BEHAVIOR";
    private static final int CUSTOM_TABS_HEIGHT_FIXED = 2;
    private static final int SIGN_IN_REQUEST_CODE = 14550;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final AtomicLong AUTH_SESSION = new AtomicLong(0);
    private static final AtomicReference<ServerSocket> ACTIVE_SERVER = new AtomicReference<>(null);
    private static final AtomicBoolean CODE_EXCHANGING = new AtomicBoolean(false);
    private static final Object REFRESH_LOCK = new Object();
    private static final Object EXCHANGE_WAKE_LOCK = new Object();

    private static volatile long activeSessionId = 0L;
    private static volatile String pendingVerifier = "";
    private static volatile String pendingState = "";
    private static volatile String pendingAuthUrl = "";

    public interface OAuthCallback {
        void onAuthStarted(String authUrl);
        void onStatus(String status);
        /** The OS is dropping connections to the callback listener while the browser is in front. */
        void onLoopbackBlocked();
        void onSuccess(String message);
        void onError(String error);
    }

    private GeniusBoardAuth() {}

    public static void nudgePendingAuth() {
        synchronized (EXCHANGE_WAKE_LOCK) {
            EXCHANGE_WAKE_LOCK.notifyAll();
        }
    }

    public static void cancelPendingSignIn() {
        AUTH_SESSION.incrementAndGet();
        clearPendingState();
        closeActiveServer();
        nudgePendingAuth();
    }

    private static void clearPendingState() {
        activeSessionId = 0L;
        pendingVerifier = "";
        pendingState = "";
        pendingAuthUrl = "";
        CODE_EXCHANGING.set(false);
    }

    private static void closeActiveServer() {
        ServerSocket prev = ACTIVE_SERVER.getAndSet(null);
        if (prev != null) {
            try {
                prev.close();
            } catch (Throwable ignored) {}
        }
    }

    public static void copyToClipboard(Context context, String label, String text) {
        if (context == null || text == null || text.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
            }
        } catch (Throwable t) {
            Log.w(TAG, "Clipboard copy failed", t);
        }
    }

    public static String readClipboardText(Context context) {
        if (context == null) return "";
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return "";
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return "";
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            return text == null ? "" : text.toString().trim();
        } catch (Throwable t) {
            Log.w(TAG, "Clipboard read failed", t);
            return "";
        }
    }

    public static void openUrlInBrowser(Context context, String url) {
        if (context == null || url == null || url.trim().isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open browser for URL: " + url, t);
        }
    }

    /**
     * Opens sign-in as a fixed-height sheet over Gboard Settings. Gboard must stay partly visible: once it is fully
     * covered, Power saving firewalls its UID (loopback included) and the OAuth callback can never reach us.
     * Browsers honour the sheet height only when launched for a result.
     */
    public static void openSignInTab(Context context, String url) {
        if (context == null || url == null || url.trim().isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            Bundle extras = new Bundle();
            extras.putBinder(EXTRA_CUSTOM_TABS_SESSION, null);
            intent.putExtras(extras);
            intent.putExtra(EXTRA_CUSTOM_TABS_TOOLBAR_COLOR, 0xFF181A1F);
            intent.putExtra(EXTRA_CUSTOM_TABS_TITLE_VISIBILITY, 1);
            Activity activity = findActivity(context);
            if (activity != null) {
                int height = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.85f);
                intent.putExtra(EXTRA_CUSTOM_TABS_INITIAL_HEIGHT, height);
                intent.putExtra(EXTRA_CUSTOM_TABS_RESIZE_BEHAVIOR, CUSTOM_TABS_HEIGHT_FIXED);
                activity.startActivityForResult(intent, SIGN_IN_REQUEST_CODE);
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Custom Tab launch failed, falling back to browser", t);
            openUrlInBrowser(context, url);
        }
    }

    private static void closeSignInTab(Context context) {
        Activity activity = findActivity(context);
        if (activity == null) return;
        try {
            activity.finishActivity(SIGN_IN_REQUEST_CODE);
        } catch (Throwable t) {
            Log.w(TAG, "Could not close sign-in tab", t);
        }
    }

    private static Activity findActivity(Context context) {
        Context c = context;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    public static void openAppBatterySettings(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.getPackageName(), null));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Could not open app settings", t);
        }
    }

    public static void openAccessibilitySettings(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Could not open accessibility settings", t);
        }
    }

    /** Connects to our own listener once the browser is in front, to detect a background-network firewall. */
    private static void checkLoopbackReachable(long session, OAuthCallback callback) {
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(3000L);
            } catch (InterruptedException e) {
                return;
            }
            if (AUTH_SESSION.get() != session || activeSessionId != session || CODE_EXCHANGING.get()) return;
            try (Socket probe = new Socket()) {
                probe.connect(new InetSocketAddress("127.0.0.1", OPENAI_CALLBACK_PORT), 2500);
                Log.i(TAG, "OAuth listener is reachable behind the browser");
            } catch (IOException e) {
                if (AUTH_SESSION.get() != session || activeSessionId != session || CODE_EXCHANGING.get()) return;
                Log.w(TAG, "OAuth listener is blocked behind the browser: " + e.getMessage());
                if (callback != null) MAIN_HANDLER.post(callback::onLoopbackBlocked);
            }
        }, "geniusboard-oauth-probe");
        t.setDaemon(true);
        t.start();
    }

    public static void startOpenAiSignIn(Context context, OAuthCallback uiCallback) {
        final OAuthCallback callback = new OAuthCallback() {
            @Override
            public void onAuthStarted(String authUrl) {
                uiCallback.onAuthStarted(authUrl);
            }

            @Override
            public void onStatus(String status) {
                uiCallback.onStatus(status);
            }

            @Override
            public void onLoopbackBlocked() {
                uiCallback.onLoopbackBlocked();
            }

            @Override
            public void onSuccess(String message) {
                closeSignInTab(context);
                uiCallback.onSuccess(message);
            }

            @Override
            public void onError(String error) {
                closeSignInTab(context);
                uiCallback.onError(error);
            }
        };
        final Context appCtx = context.getApplicationContext();
        closeActiveServer();
        final long session = AUTH_SESSION.incrementAndGet();
        nudgePendingAuth();

        final String codeVerifier = generateRandomBase64Url(32);
        final String codeChallenge;
        final String state = generateRandomBase64Url(16);
        final String authUrl;
        try {
            codeChallenge = sha256Base64Url(codeVerifier);
            authUrl = OPENAI_AUTH_URL
                    + "?response_type=code"
                    + "&client_id=" + urlEncode(OPENAI_CLIENT_ID)
                    + "&redirect_uri=" + urlEncode(OPENAI_REDIRECT_URI)
                    + "&scope=" + urlEncode("openid profile email offline_access")
                    + "&code_challenge=" + urlEncode(codeChallenge)
                    + "&code_challenge_method=S256"
                    + "&state=" + urlEncode(state)
                    + "&id_token_add_organizations=true"
                    + "&codex_cli_simplified_flow=true"
                    + "&originator=codex_cli_rs";
        } catch (Exception e) {
            postError(callback, "Failed to build OpenAI OAuth URL: " + e.getMessage());
            return;
        }

        activeSessionId = session;
        pendingVerifier = codeVerifier;
        pendingState = state;
        pendingAuthUrl = authUrl;
        CODE_EXCHANGING.set(false);

        Thread t = new Thread(() -> {
            ServerSocket server = null;
            try {
                try {
                    server = new ServerSocket();
                    server.setReuseAddress(true);
                    server.bind(new InetSocketAddress(OPENAI_CALLBACK_PORT));
                    server.setSoTimeout((int) OAUTH_TIMEOUT_MS);
                    ACTIVE_SERVER.set(server);
                    Log.i(TAG, "OAuth loopback listener bound on port " + OPENAI_CALLBACK_PORT);
                } catch (Throwable bindErr) {
                    Log.w(TAG, "Could not bind loopback port " + OPENAI_CALLBACK_PORT + " (manual paste fallback active)", bindErr);
                    if (server != null) {
                        try {
                            server.close();
                        } catch (Throwable ignored) {}
                        server = null;
                    }
                }

                if (AUTH_SESSION.get() != session) return;

                MAIN_HANDLER.post(() -> {
                    if (AUTH_SESSION.get() != session) return;
                    callback.onAuthStarted(authUrl);
                    openSignInTab(context, authUrl);
                });

                if (server == null) {
                    return;
                }

                checkLoopbackReachable(session, callback);

                final ServerSocket serverRef = server;
                long deadline = System.currentTimeMillis() + OAUTH_TIMEOUT_MS;

                while (System.currentTimeMillis() < deadline && AUTH_SESSION.get() == session && !serverRef.isClosed()) {
                    Socket client;
                    try {
                        client = serverRef.accept();
                    } catch (SocketTimeoutException ste) {
                        if (AUTH_SESSION.get() != session || CODE_EXCHANGING.get() || serverRef.isClosed()) return;
                        clearPendingState();
                        postError(callback, "Sign-in timed out. Please try again.");
                        return;
                    } catch (IOException ioe) {
                        if (AUTH_SESSION.get() != session || CODE_EXCHANGING.get() || serverRef.isClosed()) return;
                        throw ioe;
                    }

                    final Socket acceptedClient = client;
                    Thread clientThread = new Thread(
                            () -> handleLoopbackClient(appCtx, serverRef, acceptedClient, session, state, codeVerifier, callback),
                            "geniusboard-oauth-client");
                    clientThread.setDaemon(true);
                    clientThread.start();
                }
            } catch (Throwable err) {
                if (AUTH_SESSION.get() != session || CODE_EXCHANGING.get()) return;
                Log.e(TAG, "OpenAI OAuth sign-in failed", err);
                clearPendingState();
                postError(callback, "OpenAI sign-in failed: " + (err.getMessage() == null ? err.toString() : err.getMessage()));
            } finally {
                if (server != null && ACTIVE_SERVER.compareAndSet(server, null)) {
                    try {
                        server.close();
                    } catch (Throwable ignored) {}
                }
            }
        }, "geniusboard-oauth");
        t.start();
    }

    private static void handleLoopbackClient(
            Context appCtx,
            ServerSocket serverRef,
            Socket client,
            long session,
            String expectedState,
            String codeVerifier,
            OAuthCallback callback
    ) {
        try {
            if (!isLoopback(client.getInetAddress())) {
                Log.w(TAG, "Rejected non-loopback connection to OAuth listener");
                return;
            }
            client.setSoTimeout(3000);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.trim().isEmpty()) {
                return;
            }
            String header;
            while ((header = reader.readLine()) != null && !header.isEmpty()) {
                // drain headers
            }

            String[] parts = requestLine.split(" ");
            String target = parts.length >= 2 ? parts[1] : "/";
            if (!target.startsWith("/auth/callback")) {
                safeWriteHttpResponse(client.getOutputStream(), 404, "Not Found",
                        htmlPage("Not found", "Waiting for OpenAI sign-in callback..."));
                return;
            }

            Uri callbackUri = Uri.parse("http://localhost" + target);
            String returnedState = callbackUri.getQueryParameter("state");
            if (!expectedState.equals(returnedState)) {
                safeWriteHttpResponse(client.getOutputStream(), 400, "Bad Request",
                        htmlPage("State mismatch", "Please retry sign-in from Gboard Settings."));
                return;
            }

            String err = callbackUri.getQueryParameter("error");
            if (err != null && !err.isEmpty()) {
                String errDesc = callbackUri.getQueryParameter("error_description");
                safeWriteHttpResponse(client.getOutputStream(), 400, "Bad Request",
                        htmlPage("Sign-in cancelled", "You can return to Gboard Settings."));
                if (AUTH_SESSION.get() == session) {
                    closeServer(serverRef);
                    clearPendingState();
                    postError(callback, (errDesc != null && !errDesc.isEmpty()) ? errDesc : err);
                }
                return;
            }

            String code = callbackUri.getQueryParameter("code");
            if (code == null || code.trim().isEmpty()) {
                safeWriteHttpResponse(client.getOutputStream(), 400, "Bad Request",
                        htmlPage("Missing code", "OAuth callback omitted authorization code."));
                return;
            }

            safeWriteHttpResponse(client.getOutputStream(), 200, "OK",
                    htmlPage("&#10003; Authorization received",
                            "Finishing sign-in&hellip; If this page stays open, close it to return to Gboard Settings."));
            if (AUTH_SESSION.get() != session) return;
            closeServer(serverRef);
            exchangeCodeResilient(appCtx, session, code.trim(), codeVerifier, callback);
        } catch (IOException ignored) {
            // Client disconnected early (e.g. cancelled /favicon.ico or Happy Eyeballs socket) — ignore and keep listening.
        } finally {
            try {
                client.close();
            } catch (Throwable ignored) {}
        }
    }

    private static void closeServer(ServerSocket serverRef) {
        if (serverRef == null) return;
        ACTIVE_SERVER.compareAndSet(serverRef, null);
        try {
            serverRef.close();
        } catch (Throwable ignored) {}
    }

    private static void safeWriteHttpResponse(OutputStream os, int status, String reason, String html) {
        try {
            writeHttpResponse(os, status, reason, html);
        } catch (IOException ignored) {}
    }

    public static void completeOpenAiFromCallbackUrl(Context context, String rawUrl, OAuthCallback callback) {
        final long session = activeSessionId;
        final String verifier = pendingVerifier;
        final String expectedState = pendingState;
        if (session == 0L || verifier.isEmpty() || AUTH_SESSION.get() != session) {
            postError(callback, "Tap Sign in with OpenAI first.");
            return;
        }
        String trimmed = rawUrl == null ? "" : rawUrl.trim();
        if (trimmed.isEmpty()) {
            postError(callback, "Copy the redirect URL from the browser first.");
            return;
        }

        Uri uri;
        try {
            if (!trimmed.contains("://") && trimmed.contains("code=")) {
                String q = trimmed.startsWith("?") ? trimmed.substring(1) : trimmed;
                uri = Uri.parse("http://localhost/auth/callback?" + q);
            } else {
                uri = Uri.parse(trimmed);
            }
        } catch (Throwable t) {
            postError(callback, "Could not parse callback URL.");
            return;
        }

        String err = uri.getQueryParameter("error");
        if (err != null && !err.isEmpty()) {
            String desc = uri.getQueryParameter("error_description");
            clearPendingState();
            closeActiveServer();
            postError(callback, (desc != null && !desc.isEmpty()) ? desc : err);
            return;
        }

        String returnedState = uri.getQueryParameter("state");
        if (returnedState != null && !returnedState.isEmpty() && !expectedState.equals(returnedState)) {
            postError(callback, "Callback URL state does not match this sign-in session. Retry Sign in with OpenAI.");
            return;
        }

        String code = uri.getQueryParameter("code");
        if (code == null || code.trim().isEmpty()) {
            postError(callback, "No authorization code found in that URL.");
            return;
        }

        final String finalCode = code.trim();
        final Context appCtx = context.getApplicationContext();
        closeActiveServer();
        new Thread(() -> exchangeCodeResilient(appCtx, session, finalCode, verifier, callback),
                "geniusboard-oauth-manual").start();
    }

    private static void exchangeCodeResilient(
            Context appCtx,
            long session,
            String code,
            String codeVerifier,
            OAuthCallback callback
    ) {
        if (!CODE_EXCHANGING.compareAndSet(false, true)) {
            return;
        }
        postStatus(callback, "Authorization received — completing sign-in...");

        String formBody;
        try {
            formBody = "grant_type=authorization_code"
                    + "&client_id=" + urlEncode(OPENAI_CLIENT_ID)
                    + "&code=" + urlEncode(code)
                    + "&code_verifier=" + urlEncode(codeVerifier)
                    + "&redirect_uri=" + urlEncode(OPENAI_REDIRECT_URI);
        } catch (Exception e) {
            clearPendingState();
            postError(callback, "Failed to encode token request: " + e.getMessage());
            return;
        }

        long deadline = System.currentTimeMillis() + OAUTH_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline && AUTH_SESSION.get() == session) {
            JSONObject tokenJson;
            try {
                tokenJson = postFormJson(OPENAI_TOKEN_URL, formBody);
            } catch (IOException ioe) {
                Log.w(TAG, "Token exchange paused in background (will retry): " + ioe.getMessage());
                if (!waitForRetry(1500L, session)) {
                    return;
                }
                continue;
            } catch (Throwable err) {
                if (AUTH_SESSION.get() != session) return;
                Log.e(TAG, "Token exchange failed", err);
                clearPendingState();
                postError(callback, "OpenAI sign-in failed: " + (err.getMessage() == null ? err.toString() : err.getMessage()));
                return;
            }

            if (AUTH_SESSION.get() != session) return;

            String accessToken = tokenJson.optString("access_token", "");
            String refreshToken = tokenJson.optString("refresh_token", "");
            String idToken = tokenJson.optString("id_token", "");
            long expiresIn = tokenJson.optLong("expires_in", 3600L);
            if (accessToken.isEmpty()) {
                clearPendingState();
                postError(callback, "Token response did not include access_token.");
                return;
            }

            String accountId = extractAccountIdFromJwt(idToken);
            if (accountId.isEmpty()) {
                accountId = extractAccountIdFromJwt(accessToken);
            }

            long expiresAt = System.currentTimeMillis() + Math.max(60L, expiresIn) * 1000L;
            GeniusBoardConfig.saveOpenAiOAuth(appCtx, accessToken, refreshToken, accountId, expiresAt);
            GeniusBoardConfig.setConnectionMode(appCtx, "direct");
            GeniusBoardConfig.setProvider(appCtx, "openai");
            clearPendingState();
            postSuccess(callback, "Signed in with OpenAI (ChatGPT)!");
            return;
        }

        if (AUTH_SESSION.get() == session) {
            clearPendingState();
            postError(callback, "Token exchange timed out. Please retry sign-in.");
        }
    }

    public static String ensureValidOpenAiToken(Context context, boolean forceRefresh) {
        if (context == null) return null;
        Context appCtx = context.getApplicationContext();
        String accessToken = GeniusBoardConfig.getOpenAiAccessToken(appCtx);
        String refreshToken = GeniusBoardConfig.getOpenAiRefreshToken(appCtx);
        long expiresAt = GeniusBoardConfig.getOpenAiExpiresAt(appCtx);

        if (!forceRefresh && accessToken != null && !accessToken.isEmpty()
                && (expiresAt <= 0 || System.currentTimeMillis() < expiresAt - 60_000L)) {
            return accessToken;
        }

        if (refreshToken == null || refreshToken.isEmpty()) {
            return forceRefresh ? null : accessToken;
        }

        synchronized (REFRESH_LOCK) {
            String currentAccess = GeniusBoardConfig.getOpenAiAccessToken(appCtx);
            long currentExp = GeniusBoardConfig.getOpenAiExpiresAt(appCtx);
            if (!forceRefresh && currentAccess != null && !currentAccess.isEmpty()
                    && (currentExp <= 0 || System.currentTimeMillis() < currentExp - 60_000L)) {
                return currentAccess;
            }
            String currentRefresh = GeniusBoardConfig.getOpenAiRefreshToken(appCtx);
            if (currentRefresh == null || currentRefresh.isEmpty()) {
                return forceRefresh ? null : currentAccess;
            }

            try {
                String formBody = "grant_type=refresh_token"
                        + "&client_id=" + urlEncode(OPENAI_CLIENT_ID)
                        + "&refresh_token=" + urlEncode(currentRefresh);
                JSONObject tokenJson = postFormJson(OPENAI_TOKEN_URL, formBody);
                String newAccess = tokenJson.optString("access_token", "");
                if (newAccess.isEmpty()) {
                    return forceRefresh ? null : currentAccess;
                }
                String newRefresh = tokenJson.optString("refresh_token", currentRefresh);
                String idToken = tokenJson.optString("id_token", "");
                long expiresIn = tokenJson.optLong("expires_in", 3600L);

                String accountId = extractAccountIdFromJwt(idToken);
                if (accountId.isEmpty()) {
                    accountId = extractAccountIdFromJwt(newAccess);
                }
                if (accountId.isEmpty()) {
                    accountId = GeniusBoardConfig.getOpenAiAccountId(appCtx);
                }
                long newExpiresAt = System.currentTimeMillis() + Math.max(60L, expiresIn) * 1000L;
                GeniusBoardConfig.saveOpenAiOAuth(appCtx, newAccess, newRefresh, accountId, newExpiresAt);
                return newAccess;
            } catch (Throwable t) {
                Log.e(TAG, "Failed to refresh OpenAI OAuth token", t);
                return forceRefresh ? null : currentAccess;
            }
        }
    }

    private static boolean waitForRetry(long totalMs, long session) {
        synchronized (EXCHANGE_WAKE_LOCK) {
            if (AUTH_SESSION.get() != session) return false;
            try {
                EXCHANGE_WAKE_LOCK.wait(Math.max(50L, totalMs));
            } catch (InterruptedException e) {
                return false;
            }
            return AUTH_SESSION.get() == session;
        }
    }

    private static boolean isLoopback(InetAddress addr) {
        if (addr == null) return false;
        if (addr.isLoopbackAddress()) return true;
        String host = addr.getHostAddress();
        return "127.0.0.1".equals(host) || "::1".equals(host) || "::ffff:127.0.0.1".equalsIgnoreCase(host);
    }

    private static String htmlPage(String title, String message) {
        return "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head>"
                + "<body style='background:#181A1F;color:#F1F3F4;font-family:sans-serif;text-align:center;padding:56px 24px'>"
                + "<h2 style='margin:0 0 12px'>" + title + "</h2>"
                + "<p style='color:#A4ABB6;font-size:15px;line-height:1.5'>" + message + "</p>"
                + "</body></html>";
    }

    private static void writeHttpResponse(OutputStream os, int status, String reason, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        String header = "HTTP/1.1 " + status + " " + reason + "\r\n"
                + "Content-Type: text/html; charset=utf-8\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n\r\n";
        os.write(header.getBytes(StandardCharsets.US_ASCII));
        os.write(body);
        os.flush();
    }

    private static JSONObject postFormJson(String urlStr, String formBody) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(15_000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("Accept", "application/json");
            byte[] payload = formBody.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }
            int code = conn.getResponseCode();
            String resp = readAll(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
            if (code < 200 || code >= 300) {
                throw new Exception("HTTP " + code + ": " + truncate(resp, 200));
            }
            return new JSONObject(resp);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String generateRandomBase64Url(int numBytes) {
        byte[] bytes = new byte[numBytes];
        new SecureRandom().nextBytes(bytes);
        return Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    private static String sha256Base64Url(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.US_ASCII));
        return Base64.encodeToString(digest, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    private static String extractAccountIdFromJwt(String jwt) {
        if (jwt == null || jwt.isEmpty()) return "";
        try {
            String[] parts = jwt.split("\\.");
            if (parts.length < 2) return "";
            byte[] decoded = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP);
            JSONObject payload = new JSONObject(new String(decoded, StandardCharsets.UTF_8));
            JSONObject authObj = payload.optJSONObject("https://api.openai.com/auth");
            if (authObj != null) {
                return authObj.optString("chatgpt_account_id", "");
            }
        } catch (Throwable ignored) {}
        return "";
    }

    private static String urlEncode(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static void postStatus(OAuthCallback cb, String status) {
        if (cb != null) MAIN_HANDLER.post(() -> cb.onStatus(status));
    }

    private static void postSuccess(OAuthCallback cb, String msg) {
        if (cb != null) MAIN_HANDLER.post(() -> cb.onSuccess(msg));
    }

    private static void postError(OAuthCallback cb, String err) {
        if (cb != null) MAIN_HANDLER.post(() -> cb.onError(err));
    }
}
