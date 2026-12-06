/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.util.Base64;
import android.util.Log;
import android.webkit.WebSettings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Utils;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Website tokens for Reddit's chat, which takes the website's own token. As Reddit's website and
 * Apollo-Reborn do, a token is minted from an account's website login with one request, for the
 * selected account or any other with a saved login, and kept until it nears its expiry.
 */
public final class WebChatBridge {
    private static final String TAG = "MixChatAuth";
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .callTimeout(10, TimeUnit.SECONDS).build();
    private static final String MINT_URL = "https://accounts.reddit.com/api/access_token";
    // The website's client, so the token is the one Reddit's website itself gets.
    private static final String WEB_CLIENT = "0R-WAMhuoo-MyQ:";
    private static final MediaType JSON = MediaType.get("application/json");
    // A token this close to expiring counts as expired, so it can't run out mid-request.
    private static final long EXPIRY_MARGIN_MS = TimeUnit.MINUTES.toMillis(5);
    // A dead login fails every mint, so a failure is remembered for this long.
    private static final long FAILURE_COOLDOWN_MS = TimeUnit.MINUTES.toMillis(1);
    private static final ConcurrentHashMap<String, String> TOKENS = new ConcurrentHashMap<>();
    private static final Map<String, Long> FAILED = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> MINTING = new ConcurrentHashMap<>();

    private WebChatBridge() {}

    /**
     * [account]'s website token, checked to belong to it. Null without a website login for it, after
     * automatic sign-in had its chance for the selected account.
     */
    public static String token(String account) throws IOException {
        String key = account.toLowerCase(Locale.ROOT);
        String cached = TOKENS.get(key);
        if (usable(cached)) return cached;
        Object lock = new Object();
        Object running = MINTING.putIfAbsent(key, lock);
        synchronized (running != null ? running : lock) {
            cached = TOKENS.get(key);
            if (usable(cached)) return cached;
            Long failed = FAILED.get(key);
            if (failed != null && System.currentTimeMillis() - failed < FAILURE_COOLDOWN_MS) return null;
            String token = mint(account);
            if (token == null) FAILED.put(key, System.currentTimeMillis());
            else {
                FAILED.remove(key);
                TOKENS.put(key, token);
            }
            return token;
        }
    }

    /** The chat server refused [token], so the next {@link #token} mints another. */
    public static void rejected(String account, String token) {
        TOKENS.remove(account.toLowerCase(Locale.ROOT), token);
    }

    /** Whether [token] is close enough to expiring to be replaced. */
    public static boolean expiring(String token) {
        return !usable(token);
    }

    /** Every account with a website login, the selected one included. */
    public static List<String> accounts() {
        return WebSessions.signedIn();
    }

    private static boolean usable(String token) {
        return token != null && WebSessions.expiry(token) > System.currentTimeMillis() + EXPIRY_MARGIN_MS;
    }

    private static String mint(String account) throws IOException {
        boolean selected = account.equalsIgnoreCase(WebCredentials.currentAccount());
        if (selected && !WebSessionHealth.ensureSignedIn()) return null;
        String session = selected ? cookie(WebViewTransport.accountCookies(), "reddit_session")
                : WebSessions.savedCookie(account, "reddit_session");
        if (session == null) return null;
        Request request = new Request.Builder().url(MINT_URL)
                .header("Authorization", "Basic " + Base64.encodeToString(
                        WEB_CLIENT.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP))
                .header("Cookie", "reddit_session=" + session)
                .header("Accept", "application/json")
                .header("User-Agent", WebSettings.getDefaultUserAgent(Utils.getContext()))
                .post(RequestBody.create("{\"scopes\":[\"*\"]}", JSON))
                .build();
        String token;
        try (Response response = HTTP.newCall(request).execute()) {
            Log.i(TAG, "web token mint status=" + response.code() + " selected=" + selected);
            if (!response.isSuccessful() || response.body() == null) return null;
            token = new JSONObject(response.body().string()).optString("access_token", "");
        } catch (JSONException error) {
            return null;
        }
        // A signed-out login still gets a token, an anonymous one that can't act as the account.
        if (!usable(token) || subject(token).startsWith("loid")) return null;
        String owner = owner(token);
        if (owner == null && selected) WebSessionHealth.suspect();
        return account.equalsIgnoreCase(owner) ? token : null;
    }

    private static String cookie(String cookies, String name) {
        if (cookies == null) return null;
        for (String item : cookies.split(";")) {
            String cookie = item.trim();
            if (cookie.startsWith(name + "=") && cookie.length() > name.length() + 1)
                return cookie.substring(name.length() + 1);
        }
        return null;
    }

    private static String subject(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) return "";
        try {
            byte[] claims = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            return new JSONObject(new String(claims, StandardCharsets.UTF_8)).optString("sub", "");
        } catch (RuntimeException | JSONException error) {
            return "";
        }
    }

    /** Whose [token] is, or null when Reddit refuses it. */
    private static String owner(String token) throws IOException {
        Request request = new Request.Builder().url(RedditWeb.OAUTH_BASE + "/api/v1/me")
                .header("Authorization", "Bearer " + token)
                .header("User-Agent", WebSettings.getDefaultUserAgent(Utils.getContext()))
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            Log.i(TAG, "web bearer OAuth check status=" + response.code());
            if (response.code() == 401) return null;
            if (!response.isSuccessful() || response.body() == null)
                throw new IOException("Chat connection failed");
            return new JSONObject(response.body().string()).optString("name", null);
        } catch (JSONException error) {
            throw new IOException("Chat connection failed");
        }
    }
}
