/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.os.SystemClock;
import android.util.Log;
import android.webkit.CookieManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.mix.extension.reddit.Diagnostics;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Verifies that an app bearer and website cookies belong to the same selected account. */
final class WebSessionPreparation {
    private static final String LOG_TAG = "MixWebSession";
    static final OkHttpClient COOKIE_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(false)
            .build();
    private static final Object LOCK = new Object();
    private static final Object EARLY_LOCK = new Object();
    private static final ExecutorService WARMUP = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean WARMING = new AtomicBoolean();
    private static Verified cached;
    private static Flight checking;
    private static byte[] earlyBearer;

    private enum IdentityLookup { OAUTH }

    private WebSessionPreparation() {}

    interface Caller {
        Response call(Request request) throws IOException;
    }

    static void warmFirst(Request request) {
        String bearer = bearer(request);
        if (bearer == null || WARMING.get()) return;
        byte[] key = fingerprint(bearer);
        synchronized (EARLY_LOCK) {
            if (Arrays.equals(key, earlyBearer)) return;
            if (warm(request)) earlyBearer = key;
        }
    }

    static boolean warm(Request request) {
        if (bearer(request) == null || !WARMING.compareAndSet(false, true)) return false;
        WARMUP.execute(() -> {
            long started = Diagnostics.tracing() ? SystemClock.elapsedRealtime() : 0;
            try {
                Verified verified = get(request, call -> COOKIE_CLIENT.newCall(call).execute());

                Diagnostics.traceElapsed(LOG_TAG, "warmup verified=" + (verified != null), started);
            } catch (IOException | RuntimeException error) {
                Log.w(LOG_TAG, "web session preparation failed: " + error.getClass().getSimpleName());
            } finally {
                WARMING.set(false);
            }
        });
        return true;
    }

    /** A speculative request must never wait for verification or activate another login. */
    static Verified ready(Request request) {
        String bearer = bearer(request);
        if (bearer == null) return null;
        Verified proof;
        synchronized (LOCK) { proof = cached; }
        return proof != null && Arrays.equals(proof.snapshot.bearerKey, fingerprint(bearer))
                ? proof : null;
    }

    static Verified get(Request request, Caller caller) throws IOException {
        return get(request, caller, false);
    }

    static Verified getWithModhash(Request request, Caller caller) throws IOException {
        return get(request, caller, true);
    }

    private static Verified get(Request request, Caller caller, boolean needsModhash) throws IOException {
        String bearer = bearer(request);
        String account = WebCredentials.currentAccount();
        if (bearer == null || account == null) return null;
        String cookieUrl = WebSessionIdentity.URL;
        String cookies = WebViewTransport.accountCookies(cookieUrl);
        LoginCookies login = LoginCookies.from(cookies);
        if (login == null) {
            cookieUrl = RedditWeb.WWW_BASE;
            cookies = WebViewTransport.accountCookies();
            login = LoginCookies.from(cookies);
        }
        if (login == null) return null;
        Snapshot snapshot = new Snapshot(account, cookieUrl, cookies, login, bearer);
        if (!snapshot.current()) return null;
        Flight flight;
        boolean start;
        synchronized (LOCK) {
            Verified prior = cached;
            boolean sameApp = prior != null && snapshot.sameApp(prior.snapshot);
            boolean reuseWeb = canReuseWeb(snapshot, prior, needsModhash);
            if (sameApp && reuseWeb) return new Verified(snapshot, prior.modhash);
            start = checking == null || !checking.snapshot.matches(snapshot)
                    || needsModhash && checking.reusesWebProof && !checking.hasCachedModhash;
            if (start) checking = new Flight(snapshot, request, caller, prior, reuseWeb);
            flight = checking;
        }
        if (start) flight.task.run();
        try {
            Verified verified = flight.task.get();
            if (verified == null || !snapshot.current()) return null;
            synchronized (LOCK) {
                if (!flight.canPublish(cached)) return null;
                if (checking == flight) cached = verified;
            }
            return needsModhash && verified.modhash.isEmpty() ? null : verified;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ExecutionException error) {
            if (error.getCause() instanceof IOException) throw (IOException) error.getCause();
            Log.w(LOG_TAG, "web session verification failed: " + error.getCause().getClass().getSimpleName());
            return null;
        } finally {
            synchronized (LOCK) {
                if (checking == flight && flight.task.isDone()) checking = null;
            }
        }
    }

    /** Reuse a successful cold WebView check if its login credentials stayed unchanged. */
    static void rememberWebView(Request request, String account, String cookies, String identity) {
        String bearer = bearer(request);
        LoginCookies login = LoginCookies.from(cookies);
        if (bearer == null || login == null) return;
        try {
            JSONObject data = new JSONObject(identity).optJSONObject("data");
            if (data == null || !account.equalsIgnoreCase(data.optString("name"))) return;
            Snapshot snapshot = new Snapshot(account, WebSessionIdentity.URL, cookies, login, bearer);
            if (!snapshot.current()) return;
            synchronized (LOCK) {
                cached = new Verified(snapshot, data.optString("modhash"));
            }
        } catch (JSONException ignored) {
            // The cold replay remains usable without a shared proof.
        }
    }

    static void invalidate(Verified verified) {
        synchronized (LOCK) {
            boolean changed = false;
            if (cached != null && cached.snapshot.sameWeb(verified.snapshot)) {
                cached = null;
                changed = true;
            }
            if (checking != null && checking.reusesWebProof && checking.snapshot.sameWeb(verified.snapshot)) {
                checking.rejected = true;
                checking = null;
                changed = true;
            }
            if (!changed) return;
        }
        synchronized (EARLY_LOCK) {
            earlyBearer = null;
        }
    }

    static boolean isOAuthIdentityLookup(Request request) {
        return request.tag(IdentityLookup.class) == IdentityLookup.OAUTH;
    }

    static String appAccount(Caller caller, Request request) throws IOException {
        Request me = request.newBuilder().url(WebViewTransport.OAUTH_DOC).get()
                .tag(IdentityLookup.class, IdentityLookup.OAUTH).removeHeader("Cookie")
                .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build();
        try (Response response = caller.call(me)) {
            if (response.code() != 200 || response.body() == null) return null;
            JSONObject json = new JSONObject(response.body().string());
            JSONObject data = json.optJSONObject("data");
            String name = (data == null ? json : data).optString("name", "");
            return name.isEmpty() ? null : name;
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static boolean canReuseWeb(Snapshot snapshot, Verified prior, boolean needsModhash) {
        return prior != null && snapshot.sameWeb(prior.snapshot) && (!needsModhash || !prior.modhash.isEmpty());
    }

    private static Verified verify(Snapshot snapshot, Request request, Caller caller, Verified prior, boolean reuseWeb)
            throws IOException, JSONException {
        boolean sameApp = prior != null && snapshot.sameApp(prior.snapshot);
        if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "verify appCached=" + sameApp + " webCached=" + reuseWeb);
        if (!sameApp && !snapshot.account.equalsIgnoreCase(appAccount(caller, request))) return null;
        if (!snapshot.current()) return null;
        if (reuseWeb) return new Verified(snapshot, prior.modhash);
        Request me = cookieRequest(WebSessionIdentity.URL, snapshot.cookies, request.header("User-Agent")).get().build();
        try (Response response = COOKIE_CLIENT.newCall(me).execute()) {
            if (response.code() == 401 && snapshot.current()) WebLogin.refreshLater(snapshot.account);
            if (!response.isSuccessful() || response.body() == null) return null;
            JSONObject data = new JSONObject(response.body().string()).optJSONObject("data");
            if (data == null || !snapshot.account.equalsIgnoreCase(data.optString("name")) || !snapshot.current()) return null;
            return new Verified(snapshot, data.optString("modhash"));
        }
    }

    static Request.Builder cookieRequest(String url, String cookies, String userAgent) {
        return new Request.Builder().url(url).header("Cookie", cookies)
                .header("User-Agent", userAgent == null ? "" : userAgent);
    }

    static final class Verified {
        private final Snapshot snapshot;
        final String modhash;

        Verified(Snapshot snapshot, String modhash) {
            this.snapshot = snapshot;
            this.modhash = modhash;
        }

        String cookies() { return snapshot.cookies; }

        boolean current() { return snapshot.current(); }


        String cookiesFor(Request request) {
            if (!current()) return null;
            String cookies = CookieManager.getInstance().getCookie(request.url().toString());
            return snapshot.login.matches(LoginCookies.from(cookies)) ? cookies : null;
        }
    }

    private static final class Snapshot {
        final String account;
        final String cookieUrl;
        final String cookies;
        final LoginCookies login;
        final byte[] bearerKey;

        Snapshot(String account, String cookieUrl, String cookies, LoginCookies login, String bearer) {
            this.account = account;
            this.cookieUrl = cookieUrl;
            this.cookies = cookies;
            this.login = login;
            this.bearerKey = fingerprint(bearer);
        }

        boolean current() {
            return account.equalsIgnoreCase(WebCredentials.currentAccount())
                    && login.matches(LoginCookies.from(CookieManager.getInstance().getCookie(cookieUrl)));
        }

        boolean sameApp(Snapshot other) {
            return account.equalsIgnoreCase(other.account) && Arrays.equals(bearerKey, other.bearerKey);
        }

        boolean sameWeb(Snapshot other) {
            return account.equalsIgnoreCase(other.account) && login.matches(other.login);
        }

        boolean matches(Snapshot other) { return sameApp(other) && sameWeb(other); }
    }

    private static final class Flight {
        final Snapshot snapshot;
        final FutureTask<Verified> task;
        final boolean reusesWebProof;
        final boolean hasCachedModhash;
        boolean rejected;

        Flight(Snapshot snapshot, Request request, Caller caller, Verified prior, boolean reuseWeb) {
            this.snapshot = snapshot;
            reusesWebProof = reuseWeb;
            hasCachedModhash = reuseWeb && !prior.modhash.isEmpty();
            task = new FutureTask<>(() -> verify(snapshot, request, caller, prior, reuseWeb));
        }

        // A newer flight may have replaced this one before its web proof was rejected.
        boolean canPublish(Verified cached) {
            return !rejected && (!reusesWebProof || cached != null && snapshot.sameWeb(cached.snapshot));
        }
    }

    /** Identity cookies, excluding preferences and request-specific CSRF state. */
    private static final class LoginCookies {
        private static final String SESSION = "reddit_session=";
        private static final String TOKEN = "token_v2=";
        final String session;
        final String token;

        LoginCookies(String session, String token) {
            this.session = session;
            this.token = token;
        }

        static LoginCookies from(String header) {
            if (header == null) return null;
            String session = null;
            String token = null;
            for (String item : header.split(";")) {
                String cookie = item.trim();
                if (cookie.startsWith(SESSION)) {
                    if (session != null || cookie.length() == SESSION.length()) return null;
                    session = cookie;
                } else if (cookie.startsWith(TOKEN)) {
                    if (token != null) return null;
                    token = cookie;
                }
            }
            return session == null ? null : new LoginCookies(session, token);
        }

        boolean matches(LoginCookies other) {
            return other != null && session.equals(other.session) && java.util.Objects.equals(token, other.token);
        }
    }

    private static String bearer(Request request) {
        String header = request.header("Authorization");
        return header != null && header.length() > 7 && header.regionMatches(true, 0, "Bearer ", 0, 7)
                ? header : null;
    }

    private static byte[] fingerprint(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
