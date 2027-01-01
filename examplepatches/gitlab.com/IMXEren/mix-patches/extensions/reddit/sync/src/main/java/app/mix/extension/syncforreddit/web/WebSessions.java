/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Base64;
import android.view.View;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebView;
import android.widget.Toast;

import app.morphe.extension.shared.Utils;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public final class WebSessions {
    private static final String TAG = "MixWebSession";
    private static final String OWNER = "owner";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long LOGIN_LOCK_WAIT_MS = 30_000L;
    private static final String ACCOUNTS = "accounts";
    private static final String[] HOSTS = {
            RedditWeb.WWW_BASE, RedditWeb.ROOT_BASE, RedditWeb.OAUTH_BASE
    };
    private static final String[] NAMES = {"reddit_session", "token_v2", "csrf_token"};
    private static volatile String active;
    private static boolean initialized;
    private static volatile boolean pendingLogin;
    private static volatile boolean loginDetached;
    private static volatile boolean loginClearComplete;

    private WebSessions() {}

    private static boolean enter() {
        if (Looper.myLooper() == Looper.getMainLooper())
            return WebViewTransport.SESSION_LOCK.tryLock();
        WebViewTransport.SESSION_LOCK.lock();
        return true;
    }

    /** Whether the cookie jar already holds the account's login. False while accounts are being switched. */
    static boolean holds(String username) {
        return !pendingLogin && username != null && username.toLowerCase(Locale.ROOT).equals(active);
    }

    static boolean activate(String username) {
        if (pendingLogin) return false;
        if (username != null) WebLogin.cancelForSwitch(username);
        if (!enter()) return false;
        try {
            return activateLocked(username);
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static boolean activateLocked(String username) {
        if (username == null) return false;
        String account = username.toLowerCase(Locale.ROOT);
        try {
            JSONObject store = WebCredentials.readSessions();
            if (!initialized) {
                active = store.optString(OWNER, "");
                initialized = true;
            }
            if (account.equals(active)) return true;
            CookieManager manager = CookieManager.getInstance();
            JSONObject accounts = accounts(store);
            JSONObject current = snapshot(manager);
            if (current.length() != 0) {
                if (active != null && !active.isEmpty()) {

                    accounts.put(active, current);
                }
                // An unowned jar holds the login Sync's add-account flow just made, which replaces any
                // older saved session for the account (e.g. one Reddit has since revoked).
                else if (accounts.optJSONObject(account) == null || sessionValue(current) != null) {
                    accounts.put(account, current);
                    store.put(OWNER, account);
                    WebCredentials.writeSessions(store);
                    active = account;
                    WebSessionSettingsUi.resetVerification();
                    return true;
                }
            }
            store.put(OWNER, account);
            WebCredentials.writeSessions(store);
            clearCookies(manager);
            JSONObject saved = accounts.optJSONObject(account);
            if (saved != null) restore(manager, saved);
            manager.flush();
            active = account;
            WebSessionSettingsUi.resetVerification();
            return true;
        } catch (Exception error) {
            Log.w(TAG, "could not switch encrypted web session: " + error.getClass().getSimpleName());
            return false;
        }
    }

    /**
     * Replaces the login WebView's load in Sync's add-account flow: the current account's session is
     * saved and the jar emptied off the main thread (the session lock can be held by a website request),
     * then the login page loads.
     */
    public static void startNewAccountLogin(WebView view, String url) {
        if (pendingLogin) {
            loginUnavailable("login already pending");
            return;
        }
        WebLogin.cancelForSwitch(null);
        Thread thread = new Thread(() -> protectAndLoad(view, url), "reddit-web-add-account");
        thread.setDaemon(true);
        thread.start();
    }

    private static void protectAndLoad(WebView view, String url) {
        long started = SystemClock.elapsedRealtime();
        boolean locked;
        try {
            locked = WebViewTransport.SESSION_LOCK.tryLock(LOGIN_LOCK_WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            locked = false;
        }
        if (!locked) {
            loginUnavailable("session busy");
            return;
        }
        try {
            Log.i(TAG, "add-account login waited " + (SystemClock.elapsedRealtime() - started) + " ms");
            String reason = prepareNewAccountLocked();
            if (reason != null) {
                loginUnavailable(reason);
                return;
            }
            pendingLogin = true;
            loginDetached = false;
            loginClearComplete = false;
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
        MAIN.post(() -> clearAndLoad(view, url));
    }

    private static void clearAndLoad(WebView view, String url) {
        try {
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View attached) {}

                @Override
                public void onViewDetachedFromWindow(View detached) {
                    loginDetached = true;
                    if (loginClearComplete) pendingLogin = false;
                    detached.removeOnAttachStateChangeListener(this);
                }
            });
            CookieManager manager = CookieManager.getInstance();
            manager.removeAllCookies(ignored -> {
                loginClearComplete = true;
                if (loginDetached) {
                    pendingLogin = false;
                    return;
                }
                try {
                    manager.setCookie(RedditWeb.WWW_BASE,
                            "eu_cookie_v2=3; Domain=.reddit.com; Path=/", set -> {
                                try {
                                    manager.flush();
                                    if (WebViewTransport.hasSession()) {
                                        loginUnavailable("cookies not cleared");
                                        return;
                                    }
                                    if (!loginDetached) view.loadUrl(url);
                                } catch (RuntimeException error) {
                                    loginUnavailable("load failed " + error.getClass().getSimpleName());
                                } finally {
                                    if (loginDetached) pendingLogin = false;
                                }
                            });
                } catch (RuntimeException error) {
                    pendingLogin = false;
                    loginUnavailable("cookie set failed " + error.getClass().getSimpleName());
                }
            });
        } catch (RuntimeException error) {
            pendingLogin = false;
            loginUnavailable("clear failed " + error.getClass().getSimpleName());
        }
    }

    /** Saves the current account's session and leaves the jar unowned. Null on success, else why not. */
    private static String prepareNewAccountLocked() {
        // Sync may have no selected account here (e.g. its token was revoked). The jar's owner is
        // still known from the store, and an unowned jar can't be attributed, so it's dropped.
        String account = WebCredentials.currentAccount();
        if (account != null && !activate(account)) return "could not activate the selected account";
        try {
            JSONObject store = WebCredentials.readSessions();
            if (!initialized) {
                active = store.optString(OWNER, "");
                initialized = true;
            }
            CookieManager manager = CookieManager.getInstance();
            if (active != null && !active.isEmpty()) {
                JSONObject current = snapshot(manager);
                if (current.length() != 0) accounts(store).put(active, current);
            }
            store.put(OWNER, "");
            WebCredentials.writeSessions(store);
            active = "";
            WebSessionSettingsUi.resetVerification();
            return null;
        } catch (Exception error) {
            return "could not save the current session " + error.getClass().getSimpleName();
        }
    }

    private static void loginUnavailable(String reason) {
        Log.w(TAG, "add-account login not protected: " + reason);
        MAIN.post(() -> Toast.makeText(Utils.getContext(),
                "Couldn't save the current web session, so the account login was cancelled", Toast.LENGTH_SHORT).show());
    }

    static void verified(String username) {
        if (!enter()) return;
        try {
            verifiedLocked(username);
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static void verifiedLocked(String username) {
        if (username == null) return;
        try {
            JSONObject store = WebCredentials.readSessions();
            String account = username.toLowerCase(Locale.ROOT);
            JSONObject current = snapshot(CookieManager.getInstance());
            if (current.length() == 0) return;
            accounts(store).put(account, current);
            store.put(OWNER, account);
            WebCredentials.writeSessions(store);
            active = account;
            initialized = true;
            WebSessionHealth.clearNotice(account);
        } catch (Exception error) {
            Log.w(TAG, "could not save verified web session: " + error.getClass().getSimpleName());
        }
    }

    static boolean mismatch(String requested, String actual) {
        if (!enter()) return false;
        try {
            return mismatchLocked(requested, actual);
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static boolean mismatchLocked(String requested, String actual) {
        if (requested == null || actual == null) return false;
        try {
            JSONObject store = WebCredentials.readSessions();
            JSONObject accounts = accounts(store);
            JSONObject current = snapshot(CookieManager.getInstance());
            String requestedKey = requested.toLowerCase(Locale.ROOT);
            JSONObject previous = accounts.optJSONObject(requestedKey);
            String session = sessionValue(current);
            if (session != null && session.equals(sessionValue(previous))) accounts.remove(requestedKey);
            accounts.put(actual.toLowerCase(Locale.ROOT), current);
            store.put(OWNER, actual.toLowerCase(Locale.ROOT));
            WebCredentials.writeSessions(store);
            active = actual.toLowerCase(Locale.ROOT);
            initialized = true;
            return activate(requested);
        } catch (Exception error) {
            Log.w(TAG, "could not isolate mismatched web session: "
                    + error.getClass().getSimpleName());
            return false;
        }
    }

    private static String sessionValue(JSONObject cookies) {
        return cookieValue(cookies, "reddit_session");
    }

    private static String cookieValue(JSONObject cookies, String name) {
        if (cookies == null) return null;
        for (String host : HOSTS) {
            JSONObject values = cookies.optJSONObject(host);
            if (values != null && values.has(name)) return values.optString(name, null);
        }
        return null;
    }

    /** Every account with a website login, lower case: the saved ones and the one in the jar. */
    static java.util.List<String> signedIn() {
        java.util.List<String> names = new java.util.ArrayList<>();
        try {
            JSONObject store = WebCredentials.readSessions();
            JSONObject accounts = accounts(store);
            String owner = store.optString(OWNER, "");
            for (java.util.Iterator<String> it = accounts.keys(); it.hasNext(); ) {
                String account = it.next();
                if (!account.equals(owner) && sessionValue(accounts.optJSONObject(account)) != null) names.add(account);
            }
            if (!owner.isEmpty() && WebViewTransport.hasSession()) names.add(owner);
        } catch (Exception error) {
            Log.w(TAG, "could not list web sessions: " + error.getClass().getSimpleName());
        }
        return names;
    }

    /** The [name] cookie of [username]'s saved website login when it is not selected, or null. */
    static String savedCookie(String username, String name) {
        if (username == null) return null;
        try {
            JSONObject store = WebCredentials.readSessions();
            String account = username.toLowerCase(Locale.ROOT);
            // The selected account's cookies live in the jar, and its saved copy can be older.
            if (account.equals(store.optString(OWNER))) return null;
            return cookieValue(accounts(store).optJSONObject(account), name);
        } catch (Exception error) {
            return null;
        }
    }

    static boolean clear(String username) {
        return clear(username, true);
    }

    static boolean clearForLogin(String username) {
        return clear(username, false);
    }

    static void restoreAfterFailedLogin(String username) {
        if (username == null || !username.equalsIgnoreCase(WebCredentials.currentAccount())
                || !enter()) return;
        try {
            JSONObject store = WebCredentials.readSessions();
            String account = username.toLowerCase(Locale.ROOT);
            if (!account.equals(store.optString(OWNER))) return;
            JSONObject saved = accounts(store).optJSONObject(account);
            if (saved == null) return;
            CookieManager manager = CookieManager.getInstance();
            clearCookies(manager);
            restore(manager, saved);
            manager.flush();
            active = account;
            WebSessionSettingsUi.resetVerification();
        } catch (Exception error) {
            Log.w(TAG, "could not restore web session after login failure: "
                    + error.getClass().getSimpleName());
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static boolean clear(String username, boolean forget) {
        if (pendingLogin || !enter()) return false;
        try {
            return clearLocked(username, forget);
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static boolean clearLocked(String username, boolean forget) {
        if (username == null || !activate(username)) return false;
        try {
            JSONObject store = WebCredentials.readSessions();
            CookieManager manager = CookieManager.getInstance();
            if (forget) {
                accounts(store).remove(username.toLowerCase(Locale.ROOT));
            } else {
                JSONObject current = snapshot(manager);
                if (current.length() != 0) {

                    accounts(store).put(username.toLowerCase(Locale.ROOT), current);
                }
            }
            WebCredentials.writeSessions(store);
            clearCookies(manager);
            manager.flush();
            WebSessionSettingsUi.resetVerification();
            return true;
        } catch (Exception error) {
            Log.w(TAG, "could not clear encrypted web session: " + error.getClass().getSimpleName());
            return false;
        }
    }

    // A snapshot keeps only values, so the expiry comes from the token itself. Without it the
    // restored cookie would become a session cookie.
    private static String expires(String value) {
        long expiry = expiry(value);
        if (expiry == 0) return "";
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        return "; Expires=" + format.format(new Date(expiry));
    }

    /** The exp claim of a JWT cookie value in epoch milliseconds, or 0. */
    static long expiry(String value) {
        String[] parts = value == null ? new String[0] : value.split("\\.");
        if (parts.length != 3) return 0;
        try {
            byte[] claims = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            return new JSONObject(new String(claims, StandardCharsets.UTF_8)).optLong("exp") * 1000;
        } catch (RuntimeException | org.json.JSONException error) {
            return 0;
        }
    }

    /** The account's saved website login, or null if it never signed in or was signed out. */
    static String savedSession(String username) {
        if (username == null) return null;
        try {
            return sessionValue(accounts(WebCredentials.readSessions())
                    .optJSONObject(username.toLowerCase(Locale.ROOT)));
        } catch (Exception error) {
            return null;
        }
    }

    /** Accounts with a saved website login. */
    static List<String> storedAccounts() {
        List<String> names = new ArrayList<>();
        try {
            JSONObject accounts = accounts(WebCredentials.readSessions());
            for (Iterator<String> keys = accounts.keys(); keys.hasNext(); ) {
                String name = keys.next();
                if (sessionValue(accounts.optJSONObject(name)) != null) names.add(name);
            }
        } catch (Exception error) {
            Log.w(TAG, "could not read stored web sessions: " + error.getClass().getSimpleName());
        }
        return names;
    }

    private static JSONObject accounts(JSONObject store) throws Exception {
        JSONObject accounts = store.optJSONObject(ACCOUNTS);
        if (accounts == null) {
            accounts = new JSONObject();
            store.put(ACCOUNTS, accounts);
        }
        return accounts;
    }

    private static JSONObject snapshot(CookieManager manager) throws Exception {
        JSONObject result = new JSONObject();
        for (String host : HOSTS) {
            String cookies = manager.getCookie(host);
            if (cookies == null) continue;
            JSONObject values = new JSONObject();
            for (String cookie : cookies.split(";")) {
                int equals = cookie.indexOf('=');
                if (equals < 1) continue;
                String name = cookie.substring(0, equals).trim();
                for (String allowed : NAMES) {
                    if (allowed.equals(name) && equals + 1 < cookie.length())
                        values.put(name, cookie.substring(equals + 1).trim());
                }
            }
            if (values.length() != 0) result.put(host, values);
        }
        return result;
    }

    private static void restore(CookieManager manager, JSONObject cookies) {
        for (String name : NAMES) {
            String shared = null;
            boolean common = true;
            for (String host : HOSTS) {
                JSONObject values = cookies.optJSONObject(host);
                String value = values == null ? null : values.optString(name, null);
                if (value == null || shared != null && !shared.equals(value)) common = false;
                if (value != null) shared = value;
            }
            if (shared == null) continue;
            if (common) {
                manager.setCookie(RedditWeb.ROOT_BASE,
                        name + "=" + shared + "; Domain=reddit.com; Path=/; Secure" + expires(shared));
            } else {
                for (String host : HOSTS) {
                    JSONObject values = cookies.optJSONObject(host);
                    String value = values == null ? null : values.optString(name, null);
                    if (value != null) manager.setCookie(host,
                            name + "=" + value + "; Path=/; Secure" + expires(value));
                }
            }
        }
    }

    private static void clearCookies(CookieManager manager) {
        for (String host : HOSTS) {
            for (String name : NAMES) {
                manager.setCookie(host, name + "=; Max-Age=0; Path=/; Secure");
                manager.setCookie(host, name + "=; Max-Age=0; Domain=reddit.com; Path=/; Secure");
            }
        }
    }
}
