package app.patchlab.obsidian;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;
import android.webkit.WebView;
import org.json.JSONObject;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Signature-independent OAuth 2.0 Authorization Code + PKCE (RFC 7636 / RFC 8252) manager
 * for Google Drive and Microsoft OneDrive, plus GitHub OAuth Device Flow.
 *
 * - Opens the Android system browser (bypassing Google's WebView OAuth block).
 * - Binds a temporary loopback-only (127.0.0.1) callback server on an ephemeral port.
 * - Verifies CSRF state with constant-time comparison.
 * - Exchanges authorization code + PKCE verifier directly in Java over HTTPS.
 * - Stores access_token & refresh_token exclusively in AndroidKeyStore (PatchLabKeystore).
 * - Automatically refreshes expired access tokens before sync/folder operations.
 */
public final class PatchLabOAuthManager {
    private static final ExecutorService POOL = Executors.newCachedThreadPool();
    private static volatile ServerSocket activeCallbackServer = null;
    private static volatile boolean deviceFlowCancelled = false;

    private PatchLabOAuthManager() {}

    public static JSONObject getStatus(String provider) {
        JSONObject o = new JSONObject();
        try {
            String p = normalizeProvider(provider);
            String tokenKey = tokenSecretKey(p);
            String refreshKey = refreshSecretKey(p);
            boolean hasToken = PatchLabKeystore.hasSecret(tokenKey);
            boolean hasRefresh = PatchLabKeystore.hasSecret(refreshKey);
            long expiresAt = PatchLabPrefs.getLong("oauth_" + p + "_expires_at", 0L);
            o.put("provider", p);
            o.put("connected", hasToken || hasRefresh);
            o.put("hasAccessToken", hasToken);
            o.put("hasRefreshToken", hasRefresh);
            o.put("expiresAt", expiresAt);
            o.put("expired", expiresAt > 0L && System.currentTimeMillis() + 120_000L >= expiresAt);
            o.put("email", PatchLabPrefs.getString("oauth_" + p + "_email", ""));
            o.put("displayName", PatchLabPrefs.getString("oauth_" + p + "_name", ""));
            o.put("clientId", PatchLabPrefs.getString("oauth_" + p + "_client_id", ""));
            o.put("hasClientSecret", PatchLabKeystore.hasSecret("oauth_" + p + "_client_secret"));
        } catch (Throwable ignored) {}
        return o;
    }

    public static void signOut(String provider) {
        String p = normalizeProvider(provider);
        PatchLabKeystore.deleteSecret(tokenSecretKey(p));
        PatchLabKeystore.deleteSecret(refreshSecretKey(p));
        PatchLabPrefs.setLong("oauth_" + p + "_expires_at", 0L);
        PatchLabPrefs.setString("oauth_" + p + "_email", "");
        PatchLabPrefs.setString("oauth_" + p + "_name", "");
        PatchLabPrefs.setBool("oauth_" + p + "_connected", false);
    }

    public static synchronized void cancelActiveFlow() {
        deviceFlowCancelled = true;
        ServerSocket ss = activeCallbackServer;
        activeCallbackServer = null;
        if (ss != null) {
            try { ss.close(); } catch (Throwable ignored) {}
        }
    }

    public static JSONObject startInteractiveSignIn(Activity activity, WebView webView,
                                                    String provider, String clientId, String scopeOverride) throws Exception {
        if (activity == null) throw new IllegalStateException("Activity unavailable");
        String p = normalizeProvider(provider);
        String cid = (clientId != null && !clientId.trim().isEmpty())
                ? clientId.trim()
                : PatchLabPrefs.getString("oauth_" + p + "_client_id", "").trim();
        if (cid.isEmpty()) {
            throw new IllegalArgumentException("Configure an OAuth 2.0 Client ID first");
        }
        PatchLabPrefs.setString("oauth_" + p + "_client_id", cid);

        cancelActiveFlow();
        deviceFlowCancelled = false;

        if ("github".equals(p)) {
            return startGitHubDeviceFlow(activity, webView, cid, scopeOverride);
        }

        ServerSocket server = new ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"));
        server.setSoTimeout(180_000);
        activeCallbackServer = server;
        int port = server.getLocalPort();
        String redirectUri = "http://127.0.0.1:" + port + "/oauth/callback";

        String verifier = randomBase64Url(32);
        String challenge = sha256Base64Url(verifier);
        String state = randomBase64Url(24);

        String authUrl = buildAuthUrl(p, cid, redirectUri, challenge, state, scopeOverride);

        // Launch Android system browser (Chrome / Custom Tab / default browser)
        activity.runOnUiThread(() -> {
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(authUrl));
                browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(browserIntent);
            } catch (Throwable t) {
                emitOAuthResult(webView, p, false, "", "", "Could not open system browser: " + t.getMessage());
                cancelActiveFlow();
            }
        });

        // Wait asynchronously on loopback socket for OAuth redirect
        POOL.submit(() -> {
            try (ServerSocket ss = server) {
                Socket client = ss.accept();
                handleCallbackSocket(activity, webView, client, p, cid, redirectUri, verifier, state);
            } catch (Throwable t) {
                if (activeCallbackServer == server) {
                    emitOAuthResult(webView, p, false, "", "", "Sign-in cancelled or timed out: " + t.getMessage());
                }
            } finally {
                if (activeCallbackServer == server) {
                    activeCallbackServer = null;
                }
            }
        });

        JSONObject started = new JSONObject();
        started.put("started", true);
        started.put("provider", p);
        started.put("redirectUri", redirectUri);
        return started;
    }

    public static void ensureFreshTokenAsync(String reqId, String provider, WebView webView) {
        POOL.submit(() -> {
            JSONObject resp = new JSONObject();
            String p = normalizeProvider(provider);
            try {
                boolean hasToken = PatchLabKeystore.hasSecret(tokenSecretKey(p));
                long expiresAt = PatchLabPrefs.getLong("oauth_" + p + "_expires_at", 0L);
                long now = System.currentTimeMillis();

                if (hasToken && (expiresAt == 0L || now + 120_000L < expiresAt)) {
                    resp.put("ok", true);
                    resp.put("refreshed", false);
                    resp.put("status", getStatus(p));
                } else {
                    String refreshTok = PatchLabKeystore.getSecretInternal(refreshSecretKey(p));
                    String clientId = PatchLabPrefs.getString("oauth_" + p + "_client_id", "").trim();
                    if (refreshTok == null || refreshTok.isEmpty() || clientId.isEmpty()) {
                        if (hasToken) {
                            resp.put("ok", true);
                            resp.put("refreshed", false);
                            resp.put("status", getStatus(p));
                        } else {
                            resp.put("ok", false);
                            resp.put("error", PatchLabPrefs.t(
                                    "Not signed in to " + p + ". Open PatchLab Settings -> Sync to sign in.",
                                    "Sin iniciar sesión en " + p + ". Abre Ajustes de PatchLab -> Sincronización para iniciar sesión."));
                        }
                    } else {
                        String clientSecret = PatchLabKeystore.getSecretInternal("oauth_" + p + "_client_secret");
                        StringBuilder form = new StringBuilder();
                        appendForm(form, "grant_type", "refresh_token");
                        appendForm(form, "client_id", clientId);
                        appendForm(form, "refresh_token", refreshTok);
                        if (clientSecret != null && !clientSecret.isEmpty()) {
                            appendForm(form, "client_secret", clientSecret);
                        }
                        JSONObject tokJson = postFormJson(tokenEndpoint(p), form.toString());
                        String newAccess = tokJson.optString("access_token", "");
                        if (newAccess.isEmpty()) {
                            throw new IllegalStateException("Token refresh failed: " + PatchLabKeystore.redactText(tokJson.toString()));
                        }
                        PatchLabKeystore.putSecret(tokenSecretKey(p), newAccess);
                        String rotatedRefresh = tokJson.optString("refresh_token", "");
                        if (!rotatedRefresh.isEmpty()) {
                            PatchLabKeystore.putSecret(refreshSecretKey(p), rotatedRefresh);
                        }
                        long expiresInSec = tokJson.optLong("expires_in", 3600L);
                        PatchLabPrefs.setLong("oauth_" + p + "_expires_at", System.currentTimeMillis() + (expiresInSec * 1000L));
                        PatchLabPrefs.setBool("oauth_" + p + "_connected", true);
                        resp.put("ok", true);
                        resp.put("refreshed", true);
                        resp.put("status", getStatus(p));
                    }
                }
            } catch (Throwable t) {
                try {
                    resp.put("ok", false);
                    resp.put("error", PatchLabKeystore.redactText(t.getClass().getSimpleName() + ": " + t.getMessage()));
                } catch (Throwable ignored) {}
            } finally {
                PatchLabHttpClient.dispatchToJs(webView, "__patchlabOnOAuthRefresh", reqId, resp.toString());
            }
        });
    }

    private static void handleCallbackSocket(Activity activity, WebView webView, Socket socket,
                                             String provider, String clientId, String redirectUri,
                                             String verifier, String expectedState) {
        try (Socket s = socket) {
            s.setSoTimeout(15_000);
            BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            OutputStream out = s.getOutputStream();

            String reqLine = reader.readLine();
            if (reqLine == null || !reqLine.startsWith("GET ")) {
                writeHtml(out, 400, "Invalid OAuth Callback", "Unexpected request.");
                return;
            }
            String[] parts = reqLine.split(" ");
            String target = parts.length >= 2 ? parts[1] : "/";
            Map<String, String> query = parseQuery(target);

            String err = query.get("error");
            if (err != null && !err.isEmpty()) {
                String desc = query.getOrDefault("error_description", err);
                writeHtml(out, 400, "Sign-In Cancelled", "Provider returned: " + escapeHtml(desc));
                emitOAuthResult(webView, provider, false, "", "", desc);
                return;
            }

            String gotState = query.get("state");
            String code = query.get("code");
            if (gotState == null || code == null || code.isEmpty()
                    || !MessageDigest.isEqual(expectedState.getBytes(StandardCharsets.UTF_8),
                    gotState.getBytes(StandardCharsets.UTF_8))) {
                writeHtml(out, 400, "Security Check Failed", "OAuth state mismatch. Please retry from Obsidian.");
                emitOAuthResult(webView, provider, false, "", "", "OAuth state verification failed");
                return;
            }

            writeHtml(out, 200, "Connected to PatchLab Obsidian",
                    "Authentication received! Returning to Obsidian... You can close this browser tab.");
            bringActivityToFront(activity);

            // Exchange authorization code for tokens over HTTPS
            String clientSecret = PatchLabKeystore.getSecretInternal("oauth_" + provider + "_client_secret");
            StringBuilder form = new StringBuilder();
            appendForm(form, "grant_type", "authorization_code");
            appendForm(form, "client_id", clientId);
            appendForm(form, "code", code);
            appendForm(form, "redirect_uri", redirectUri);
            appendForm(form, "code_verifier", verifier);
            if (clientSecret != null && !clientSecret.isEmpty()) {
                appendForm(form, "client_secret", clientSecret);
            }

            JSONObject tok = postFormJson(tokenEndpoint(provider), form.toString());
            String accessToken = tok.optString("access_token", "");
            if (accessToken.isEmpty()) {
                throw new IllegalStateException("Token exchange failed: " + PatchLabKeystore.redactText(tok.toString()));
            }
            PatchLabKeystore.putSecret(tokenSecretKey(provider), accessToken);
            String refreshToken = tok.optString("refresh_token", "");
            if (!refreshToken.isEmpty()) {
                PatchLabKeystore.putSecret(refreshSecretKey(provider), refreshToken);
            }
            long expiresInSec = tok.optLong("expires_in", 3600L);
            PatchLabPrefs.setLong("oauth_" + provider + "_expires_at", System.currentTimeMillis() + (expiresInSec * 1000L));
            PatchLabPrefs.setBool("oauth_" + provider + "_connected", true);

            String[] profile = fetchAccountIdentity(provider, accessToken);
            PatchLabPrefs.setString("oauth_" + provider + "_email", profile[0]);
            PatchLabPrefs.setString("oauth_" + provider + "_name", profile[1]);

            emitOAuthResult(webView, provider, true, profile[0], profile[1], "");
        } catch (Throwable t) {
            emitOAuthResult(webView, provider, false, "", "",
                    PatchLabKeystore.redactText(t.getClass().getSimpleName() + ": " + t.getMessage()));
        }
    }

    private static JSONObject startGitHubDeviceFlow(Activity activity, WebView webView,
                                                    String clientId, String scopeOverride) throws Exception {
        String scope = (scopeOverride != null && !scopeOverride.trim().isEmpty()) ? scopeOverride.trim() : "repo";
        POOL.submit(() -> {
            try {
                StringBuilder form = new StringBuilder();
                appendForm(form, "client_id", clientId);
                appendForm(form, "scope", scope);
                JSONObject dev = postFormJson("https://github.com/login/device/code", form.toString());
                String deviceCode = dev.optString("device_code", "");
                String userCode = dev.optString("user_code", "");
                String verifyUri = dev.optString("verification_uri", "https://github.com/login/device");
                int intervalSec = Math.max(5, dev.optInt("interval", 5));
                long deadline = System.currentTimeMillis() + (dev.optLong("expires_in", 600L) * 1000L);
                if (deviceCode.isEmpty() || userCode.isEmpty()) {
                    throw new IllegalStateException("GitHub device flow did not return a user code");
                }

                // Notify WebView with the user code and open GitHub in Android system browser
                JSONObject codeEv = new JSONObject();
                codeEv.put("type", "oauth_device_code");
                codeEv.put("provider", "github");
                codeEv.put("userCode", userCode);
                codeEv.put("verificationUri", verifyUri);
                PatchLabAndroidIntegration.deliverEventToWebView(webView, codeEv);

                activity.runOnUiThread(() -> {
                    try {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(verifyUri));
                        browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(browserIntent);
                    } catch (Throwable ignored) {}
                });

                while (!deviceFlowCancelled && System.currentTimeMillis() < deadline) {
                    Thread.sleep(intervalSec * 1000L);
                    if (deviceFlowCancelled) return;
                    StringBuilder poll = new StringBuilder();
                    appendForm(poll, "client_id", clientId);
                    appendForm(poll, "device_code", deviceCode);
                    appendForm(poll, "grant_type", "urn:ietf:params:oauth:grant-type:device_code");
                    JSONObject tok = postFormJson("https://github.com/login/oauth/access_token", poll.toString());
                    String accessToken = tok.optString("access_token", "");
                    if (!accessToken.isEmpty()) {
                        PatchLabKeystore.putSecret(tokenSecretKey("github"), accessToken);
                        PatchLabPrefs.setLong("oauth_github_expires_at", 0L);
                        PatchLabPrefs.setBool("oauth_github_connected", true);
                        String[] profile = fetchAccountIdentity("github", accessToken);
                        PatchLabPrefs.setString("oauth_github_email", profile[0]);
                        PatchLabPrefs.setString("oauth_github_name", profile[1]);
                        bringActivityToFront(activity);
                        emitOAuthResult(webView, "github", true, profile[0], profile[1], "");
                        return;
                    }
                    String err = tok.optString("error", "");
                    if ("slow_down".equals(err)) {
                        intervalSec += 5;
                    } else if (!"authorization_pending".equals(err)) {
                        throw new IllegalStateException(tok.optString("error_description", err.isEmpty() ? "Authorization failed" : err));
                    }
                }
                emitOAuthResult(webView, "github", false, "", "", "GitHub sign-in timed out");
            } catch (Throwable t) {
                emitOAuthResult(webView, "github", false, "", "",
                        PatchLabKeystore.redactText(t.getClass().getSimpleName() + ": " + t.getMessage()));
            }
        });
        JSONObject started = new JSONObject();
        started.put("started", true);
        started.put("provider", "github");
        started.put("flow", "device_code");
        return started;
    }

    private static String[] fetchAccountIdentity(String provider, String accessToken) {
        try {
            String url;
            if ("gdrive".equals(provider)) {
                url = "https://www.googleapis.com/drive/v3/about?fields=user(emailAddress,displayName)";
            } else if ("github".equals(provider)) {
                url = "https://api.github.com/user";
            } else {
                url = "https://graph.microsoft.com/v1.0/me?$select=displayName,mail,userPrincipalName";
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(10_000);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            if ("github".equals(provider)) {
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "PatchLab-Obsidian");
            }
            if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                JSONObject j = new JSONObject(readStreamUtf8(conn.getInputStream()));
                if ("gdrive".equals(provider)) {
                    JSONObject u = j.optJSONObject("user");
                    if (u != null) {
                        return new String[]{u.optString("emailAddress", ""), u.optString("displayName", "")};
                    }
                } else if ("github".equals(provider)) {
                    return new String[]{"@" + j.optString("login", ""), j.optString("name", j.optString("login", ""))};
                } else {
                    String mail = j.optString("mail", "");
                    if (mail.isEmpty()) mail = j.optString("userPrincipalName", "");
                    return new String[]{mail, j.optString("displayName", "")};
                }
            }
        } catch (Throwable ignored) {}
        return new String[]{"", ""};
    }

    private static JSONObject postFormJson(String endpoint, String formBody) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(20_000);
        conn.setReadTimeout(20_000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=utf-8");
        conn.setRequestProperty("Accept", "application/json");
        try (OutputStream os = conn.getOutputStream()) {
            os.write(formBody.getBytes(StandardCharsets.UTF_8));
        }
        int status = conn.getResponseCode();
        InputStream is = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
        String body = readStreamUtf8(is);
        JSONObject j = new JSONObject(body.isEmpty() ? "{}" : body);
        if (status >= 400) {
            String msg = j.optString("error_description", j.optString("error", "HTTP " + status));
            throw new IllegalStateException("OAuth HTTP " + status + ": " + msg);
        }
        return j;
    }

    private static String buildAuthUrl(String provider, String clientId, String redirectUri,
                                       String challenge, String state, String scopeOverride) throws Exception {
        String enc = "UTF-8";
        if ("gdrive".equals(provider)) {
            String scope = (scopeOverride != null && !scopeOverride.trim().isEmpty())
                    ? scopeOverride.trim()
                    : "https://www.googleapis.com/auth/drive";
            return "https://accounts.google.com/o/oauth2/v2/auth"
                    + "?client_id=" + URLEncoder.encode(clientId, enc)
                    + "&redirect_uri=" + URLEncoder.encode(redirectUri, enc)
                    + "&response_type=code"
                    + "&scope=" + URLEncoder.encode(scope, enc)
                    + "&code_challenge=" + URLEncoder.encode(challenge, enc)
                    + "&code_challenge_method=S256"
                    + "&state=" + URLEncoder.encode(state, enc)
                    + "&access_type=offline"
                    + "&prompt=consent";
        }
        String scope = (scopeOverride != null && !scopeOverride.trim().isEmpty())
                ? scopeOverride.trim()
                : "Files.ReadWrite offline_access User.Read";
        return "https://login.microsoftonline.com/common/oauth2/v2.0/authorize"
                + "?client_id=" + URLEncoder.encode(clientId, enc)
                + "&redirect_uri=" + URLEncoder.encode(redirectUri, enc)
                + "&response_type=code"
                + "&scope=" + URLEncoder.encode(scope, enc)
                + "&code_challenge=" + URLEncoder.encode(challenge, enc)
                + "&code_challenge_method=S256"
                + "&state=" + URLEncoder.encode(state, enc);
    }

    private static String tokenEndpoint(String provider) {
        return "gdrive".equals(provider)
                ? "https://oauth2.googleapis.com/token"
                : "https://login.microsoftonline.com/common/oauth2/v2.0/token";
    }

    private static String normalizeProvider(String provider) {
        if ("onedrive".equalsIgnoreCase(provider)) return "onedrive";
        if ("github".equalsIgnoreCase(provider)) return "github";
        return "gdrive";
    }

    private static String tokenSecretKey(String provider) {
        if ("github".equals(provider)) return "sync_github_token";
        return "gdrive".equals(provider) ? "sync_gdrive_token" : "sync_onedrive_token";
    }

    private static String refreshSecretKey(String provider) {
        if ("github".equals(provider)) return "sync_github_refresh_token";
        return "gdrive".equals(provider) ? "sync_gdrive_refresh_token" : "sync_onedrive_refresh_token";
    }

    private static void bringActivityToFront(Activity activity) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                Intent i = new Intent(activity, activity.getClass());
                i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(i);
            } catch (Throwable ignored) {}
        });
    }

    private static void emitOAuthResult(WebView webView, String provider, boolean ok,
                                        String email, String name, String error) {
        try {
            JSONObject ev = new JSONObject();
            ev.put("type", "oauth_result");
            ev.put("provider", provider);
            ev.put("ok", ok);
            ev.put("email", email);
            ev.put("displayName", name);
            if (error != null && !error.isEmpty()) ev.put("error", PatchLabKeystore.redactText(error));
            PatchLabAndroidIntegration.deliverEventToWebView(webView, ev);
        } catch (Throwable ignored) {}
    }

    private static String randomBase64Url(int numBytes) {
        byte[] buf = new byte[numBytes];
        new SecureRandom().nextBytes(buf);
        return Base64.encodeToString(buf, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
    }

    private static String sha256Base64Url(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.US_ASCII));
        return Base64.encodeToString(digest, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
    }

    private static void appendForm(StringBuilder sb, String k, String v) throws Exception {
        if (sb.length() > 0) sb.append('&');
        sb.append(URLEncoder.encode(k, "UTF-8")).append('=').append(URLEncoder.encode(v, "UTF-8"));
    }

    private static Map<String, String> parseQuery(String target) {
        Map<String, String> map = new HashMap<>();
        int qIdx = target.indexOf('?');
        if (qIdx < 0) return map;
        String qs = target.substring(qIdx + 1);
        for (String pair : qs.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                try {
                    String k = URLDecoder.decode(pair.substring(0, eq), "UTF-8");
                    String v = URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                    map.put(k, v);
                } catch (Throwable ignored) {}
            }
        }
        return map;
    }

    private static String readStreamUtf8(InputStream is) throws Exception {
        if (is == null) return "";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (InputStream bis = new BufferedInputStream(is)) {
            byte[] buf = new byte[4096];
            int n;
            while (bos.size() < 2 * 1024 * 1024) {
                int toRead = Math.min(buf.length, (2 * 1024 * 1024) - bos.size());
                n = bis.read(buf, 0, toRead);
                if (n <= 0) break;
                bos.write(buf, 0, n);
            }
        }
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void writeHtml(OutputStream out, int code, String title, String message) throws Exception {
        String html = "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>" + escapeHtml(title) + "</title>"
                + "<style>body{background:#000;color:#ececf4;font-family:system-ui,sans-serif;display:flex;align-items:center;justify-content:center;min-height:100vh;margin:0;padding:20px}"
                + ".card{max-width:420px;background:#101018;border:1px solid #2b2b40;border-radius:14px;padding:24px;text-align:center}"
                + "h1{font-size:18px;margin:0 0 10px;color:#a78bfa}p{font-size:14px;color:#c8c8dc;line-height:1.5}</style></head>"
                + "<body><div class='card'><h1>" + escapeHtml(title) + "</h1><p>" + escapeHtml(message) + "</p></div></body></html>";
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        String reason = code == 400 ? "Bad Request" : (code >= 500 ? "Internal Server Error" : "OK");
        String hdr = "HTTP/1.1 " + code + " " + reason + "\r\nContent-Type: text/html; charset=utf-8\r\n"
                + "Content-Length: " + body.length + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n";
        out.write(hdr.getBytes(StandardCharsets.US_ASCII));
        out.write(body);
        out.flush();
    }

    private static String escapeHtml(String s) {
        return String.valueOf(s).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
