package app.showshin.extension.chesscom.gamereview;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.RequiresApi;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;

/**
 * The user's own Lichess session, in a WebView that stays out of sight: it logs in once (on a
 * Lichess login page), then imports a game and presses "Request computer analysis" the way
 * lichess.org's own pages do, so Lichess's servers analyse it.
 */
public final class LichessSession {
    public static final String ORIGIN = "https://lichess.org";
    private static final String PREF_IDS = "lichess_imported_ids";
    private static final String PREF_USER = "lichess_account_user";
    private static final int MAX_CACHED_IDS = 24;
    private static final long RECENT_REQUEST_MS = 5 * 60_000;
    private static final long CONCURRENT_WAIT_MS = 90_000;
    private static final long CONCURRENT_RETRY_MS = 4_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object CALL_LOCK = new Object();
    private static final long CALL_MS = 30_000;
    private static final long LOGIN_MS = 10 * 60_000;

    /** Maps a PGN fingerprint to its imported 8-char Lichess game id so re-entering never double-imports. */
    private static final Map<String, String> IMPORTED_IDS = new LinkedHashMap<String, String>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_CACHED_IDS;
        }
    };
    private static final Map<String, Long> REQUESTED_AT = new LinkedHashMap<>();
    private static boolean cacheLoaded;

    @SuppressLint("StaticFieldLeak")
    private static WebView web;
    private static boolean pageReady;
    private static Answer pending;
    private static CountDownLatch login;
    private static volatile boolean loggedIn;
    private static volatile Runnable loginCallback;
    /** Android ended the page's renderer (it does, when memory runs low, with pages not on screen). */
    private static volatile boolean rendererLost;

    private interface Answer {
        void accept(String value);
    }

    private LichessSession() {}

    /** Previously imported Lichess game id for this exact PGN, or null. */
    static synchronized String cachedId(String pgn) {
        loadCacheLocked();
        String key = pgnKey(pgn);
        return key == null ? null : IMPORTED_IDS.get(key);
    }

    static synchronized void forgetId(String pgn) {
        loadCacheLocked();
        String key = pgnKey(pgn);
        if (key == null) return;
        String id = IMPORTED_IDS.remove(key);
        if (id != null) REQUESTED_AT.remove(id);
        saveCacheLocked();
    }

    static synchronized boolean requestedRecently(String id) {
        if (id == null) return false;
        Long ts = REQUESTED_AT.get(id);
        return ts != null && System.currentTimeMillis() - ts < RECENT_REQUEST_MS;
    }

    private static synchronized void rememberId(String pgn, String id) {
        loadCacheLocked();
        String key = pgnKey(pgn);
        if (key == null || id == null) return;
        IMPORTED_IDS.put(key, id);
        saveCacheLocked();
    }

    private static synchronized void markRequested(String id) {
        if (id != null) REQUESTED_AT.put(id, System.currentTimeMillis());
    }

    private static String pgnKey(String pgn) {
        if (pgn == null) return null;
        // Strip headers & clock comments so identical games always hash to the same key.
        String moves = pgn.replaceAll("\\[[^\\]]*\\]", " ")
            .replaceAll("\\{[^}]*\\}", " ")
            .replaceAll("\\s+", " ")
            .trim();
        if (moves.isEmpty()) moves = pgn.trim();
        if (moves.isEmpty()) return null;
        return Integer.toHexString(moves.hashCode()) + "_" + moves.length();
    }

    private static void loadCacheLocked() {
        if (cacheLoaded) return;
        cacheLoaded = true;
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return;
        String raw = prefs.getString(PREF_IDS, "");
        if (raw == null || raw.isEmpty()) return;
        for (String pair : raw.split(";")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && eq + 9 == pair.length()) {
                IMPORTED_IDS.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
    }

    private static void saveCacheLocked() {
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return;
        StringBuilder sb = new StringBuilder();
        Iterator<Map.Entry<String, String>> it = IMPORTED_IDS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if (sb.length() > 0) sb.append(';');
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        prefs.edit().putString(PREF_IDS, sb.toString()).apply();
    }

    /**
     * Imports the game on Lichess (reusing any cached id for the same PGN) and requests computer
     * analysis. Handles already-analysed, in-progress, and temporary concurrent-request limits
     * cleanly instead of failing when the user backs out mid-analysis and retries.
     */
    static String analyse(String pgn, LichessServerReview.Waiting waiting) throws Throwable {
        if (!"yes".equals(call("fetch('/', {credentials: 'same-origin'}).then(r => r.text())"
                + ".then(t => MorpheLichess.answer(t.indexOf('id=\"user_tag\"') >= 0 ? 'yes' : 'no'))"))
                && !logIn()) {
            throw new IOException("Log in to Lichess to analyse with Lichess.");
        }

        String id = cachedId(pgn);
        if (id == null) {
            id = importGame(pgn);
            rememberId(pgn, id);
        }

        long waitStart = System.currentTimeMillis();
        while (true) {
            String refused = requestAnalysis(id);
            if (refused == null || refused.isEmpty() || isAlreadyDoneOrRunning(refused)) {
                markRequested(id);
                return id;
            }
            // If cached game id disappeared on Lichess (404), re-import once and retry.
            if (refused.contains("HTTP 404") && id.equals(cachedId(pgn))) {
                forgetId(pgn);
                id = importGame(pgn);
                rememberId(pgn, id);
                continue;
            }
            // Another analysis on the user's Lichess account is still running (e.g. user backed out
            // mid-review and re-entered): wait briefly for Lichess's Fishnet slot to clear.
            if (isConcurrentLimit(refused)) {
                if (refused.contains(id)) {
                    markRequested(id);
                    return id;
                }
                long elapsed = System.currentTimeMillis() - waitStart;
                if (elapsed < CONCURRENT_WAIT_MS) {
                    if (waiting != null) waiting.progress(Math.min(0.25f, (float) elapsed / CONCURRENT_WAIT_MS * 0.25f));
                    Thread.sleep(CONCURRENT_RETRY_MS);
                    continue;
                }
            }
            throw new IOException("Lichess: " + refused);
        }
    }

    private static String importGame(String pgn) throws IOException {
        String url = call("(() => { const body = new URLSearchParams(); body.append('pgn', " + JSONObject.quote(pgn)
            + "); fetch('/import', {method: 'POST', body: body, credentials: 'same-origin'})"
            + ".then(r => !r.ok ? MorpheLichess.answer('') : r.url.indexOf('/import') < 0 ? MorpheLichess.answer(r.url)"
            + " : r.json().then(j => MorpheLichess.answer(j.url || '')))"
            + ".catch(() => MorpheLichess.answer('')); })()");
        String id = gameId(url);
        if (id == null) throw new IOException("Lichess couldn't import this game.");
        return id;
    }

    private static String requestAnalysis(String id) throws IOException {
        return call("fetch('/game/" + id + "/request-analysis', {method: 'POST', credentials: 'same-origin'})"
            + ".then(r => r.ok ? MorpheLichess.answer('') : r.text().then(t => MorpheLichess.answer(t || ('HTTP ' + r.status))))"
            + ".catch(() => MorpheLichess.answer('No connection to Lichess'))");
    }

    /** True when Lichess says this exact game is already analysed or currently being analysed. */
    private static boolean isAlreadyDoneOrRunning(String refused) {
        String s = refused.toLowerCase(Locale.ROOT);
        return s.contains("already analysed")
            || s.contains("already analyzed")
            || s.contains("already being analysed")
            || s.contains("already being analyzed")
            || s.contains("already in progress")
            || s.contains("analysis is already");
    }

    /** True when Lichess refuses because another analysis on this account is still finishing. */
    private static boolean isConcurrentLimit(String refused) {
        String s = refused.toLowerCase(Locale.ROOT);
        if (s.contains("daily limit") || s.contains("weekly limit")) return false;
        return s.contains("already requested")
            || s.contains("ongoing")
            || s.contains("in progress")
            || s.contains("wait")
            || s.contains("http 429");
    }

    /** "https://lichess.org/game/AbCd1234" (or the older "https://lichess.org/AbCd1234/white") as "AbCd1234". */
    private static String gameId(String url) {
        if (url == null || !url.startsWith(ORIGIN + "/")) return null;
        String[] path = url.substring(ORIGIN.length() + 1).split("[/?#]");
        String id = path.length > 1 && path[0].equals("game") ? path[1] : path[0];
        return id.length() == 8 ? id : null;
    }

    /** Opens Lichess's login page and waits until the user has logged in or left it. */
    private static boolean logIn() throws IOException {
        Activity activity = Utils.topActivity();
        if (activity == null) return false;
        login = new CountDownLatch(1);
        loggedIn = false;
        MAIN.post(() -> {
            // A root mount has no login activity in the manifest; the dialog stands in for it.
            if (!LichessLoginActivity.show(activity)) login.countDown();
        });
        try {
            if (!login.await(LOGIN_MS, TimeUnit.MILLISECONDS)) return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted");
        }
        return loggedIn;
    }

    /** Opens Lichess login from Settings and invokes onDone on the main thread when closed. */
    public static void openLogin(Activity activity, Runnable onDone) {
        if (activity == null) return;
        loginCallback = onDone;
        if (!LichessLoginActivity.show(activity)) {
            loginCallback = null;
            if (onDone != null) MAIN.post(onDone);
        }
    }

    /** Saved Lichess username from WebView login, or empty string if not signed in. */
    public static String loggedInUser() {
        SharedPreferences p = Features.preferences();
        return p == null ? "" : p.getString(PREF_USER, "");
    }

    /** Signs out of the Lichess WebView session and clears the saved username. */
    public static void logOut() {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().remove(PREF_USER).apply();
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.setCookie(ORIGIN, "lila2=; Max-Age=0; Path=/; Secure");
            cm.flush();
        } catch (Throwable ignored) {
        }
    }

    /** The login page closed: whether the user is now logged in (plus detected username). */
    static void onLogin(boolean ok, String username) {
        loggedIn = ok;
        if (ok && username != null && !username.trim().isEmpty()) {
            SharedPreferences p = Features.preferences();
            if (p != null) p.edit().putString(PREF_USER, username.trim()).apply();
        }
        CookieManager.getInstance().flush();
        if (login != null) login.countDown();
        Runnable cb = loginCallback;
        loginCallback = null;
        if (cb != null) MAIN.post(cb);
    }

    /** Runs a script on a lichess.org page; serialized so overlapping retries never clobber pending. */
    private static String call(String script) throws IOException {
        synchronized (CALL_LOCK) {
            try {
                return callOnce(script);
            } catch (IOException e) {
                // The page whose renderer Android ended is replaced: once more, on the new one.
                if (!rendererLost) throw e;
                rendererLost = false;
                return callOnce(script);
            }
        }
    }

    private static String callOnce(String script) throws IOException {
        CountDownLatch done = new CountDownLatch(1);
        String[] result = {null};
        MAIN.post(() -> {
            pending = value -> {
                result[0] = value;
                done.countDown();
            };
            WebView view = view();
            if (view == null) {
                done.countDown();
                return;
            }
            if (pageReady) view.evaluateJavascript(script, null);
            else view.setTag(script);
        });
        try {
            if (!done.await(CALL_MS, TimeUnit.MILLISECONDS)) throw new IOException("Lichess didn't answer.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted");
        }
        if (result[0] == null) throw new IOException("Lichess didn't answer.");
        return result[0];
    }

    /** The out-of-sight page on lichess.org that the scripts run on; main thread only. */
    @SuppressLint("SetJavaScriptEnabled")
    private static WebView view() {
        if (web != null) return web;
        Context context = Utils.context();
        if (context == null) return null;
        web = new WebView(context);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void answer(String value) {
                MAIN.post(() -> {
                    Answer answer = pending;
                    pending = null;
                    if (answer != null) answer.accept(value);
                });
            }
        }, "MorpheLichess");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                Object waiting = view.getTag();
                view.setTag(null);
                if (waiting instanceof String) view.evaluateJavascript((String) waiting, null);
            }

            // Left unhandled, a WebView whose renderer is gone takes the whole app down with it.
            @RequiresApi(26)
            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                rendererLost = true;
                if (web == view) web = null;
                pageReady = false;
                view.destroy();
                Answer answer = pending;
                pending = null;
                if (answer != null) answer.accept(null);
                return true;
            }
        });
        // A small page of lichess.org: scripts there talk to Lichess with the user's session.
        web.loadUrl(ORIGIN + "/robots.txt");
        return web;
    }
}
