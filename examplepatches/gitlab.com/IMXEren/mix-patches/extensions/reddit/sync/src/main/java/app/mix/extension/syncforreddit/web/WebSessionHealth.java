/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.CookieManager;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.reddit.Notifications;
import app.morphe.extension.shared.Utils;

/**
 * Whether each account's website session still works, for the background check and for the
 * features that use the session: token renewal, automatic sign-in, and the notice when
 * neither keeps it working. Callers hold {@link WebViewTransport#SESSION_LOCK} around the checks.
 */
public final class WebSessionHealth {
    private static final String TAG = "MixWebSession";
    private static final long ACCOUNT_CHECK_TIMEOUT_MS = 20_000L;
    private static final long SUSPECT_INTERVAL_MS = 10L * 60 * 1000;
    private static final String CHANNEL = "morphe_web_session";
    private static final int NOTICE_ID = 0x4d5753;
    // Sync's own status-bar icon. Many of its outline drawables are empty stubs the system can't draw.
    private static final String NOTIFICATION_ICON = "sync_system_new";
    private static final Map<String, Long> SUSPECTED = new HashMap<>();

    private WebSessionHealth() {
    }

    /** Checks the selected account's session. True when Reddit no longer accepts it. */
    static boolean checkSelected(String account) {
        if (!WebSessions.activate(account)) return false;
        boolean hasCookie = WebViewTransport.hasSession();
        WebViewTransport.Result result = hasCookie ? WebViewTransport.fetch(
                WebSessionIdentity.URL, "GET", null, null, null, ACCOUNT_CHECK_TIMEOUT_MS) : null;
        String name = result != null && result.status == 200 ? WebSessionIdentity.name(result.body) : null;
        if (!account.equalsIgnoreCase(WebCredentials.currentAccount())) return false;
        if (account.equalsIgnoreCase(name)) {
            renew();
            WebSessionSettingsUi.verified(name);
            Log.i(TAG, "web-session maintenance completed");
            return false;
        }
        if (name != null) {
            if (!WebSessions.mismatch(account, name)) return false;
            boolean restored = WebViewTransport.hasSession();
            WebViewTransport.Result check = restored ? WebViewTransport.fetch(
                    WebSessionIdentity.URL, "GET", null, null, null, ACCOUNT_CHECK_TIMEOUT_MS) : null;
            String restoredName = check != null && check.status == 200 ? WebSessionIdentity.name(check.body) : null;
            if (account.equalsIgnoreCase(restoredName)) {
                WebSessionSettingsUi.verified(restoredName);
                Log.i(TAG, "web-session maintenance completed after account switch");
                return false;
            }
            return !restored || check != null && rejected(check.status);
        }
        if (hasCookie && result == null) {
            Log.w(TAG, "web-session maintenance transport failed");
            return false;
        }
        return true;
    }

    /** Checks a stored account that isn't selected. True when Reddit no longer accepts it. */
    static boolean checkOther(String account) {
        if (!WebSessions.activate(account) || !WebViewTransport.hasSession()) return false;
        WebViewTransport.Result result = WebViewTransport.fetch(
                WebSessionIdentity.URL, "GET", null, null, null, ACCOUNT_CHECK_TIMEOUT_MS);
        if (result == null) return false;
        String name = result.status == 200 ? WebSessionIdentity.name(result.body) : null;
        if (account.equalsIgnoreCase(name)) {
            renew();
            WebSessions.verified(account);
            Log.i(TAG, "web-session maintenance completed for a stored account");
            return false;
        }
        // A session that belongs to another name is left for that account's own switch to sort out.
        return name == null && rejected(result.status);
    }

    private static boolean rejected(int status) {
        return status == 200 || status == 401 || status == 403;
    }

    // A page load reissues token_v2, which lasts about a day, and lets Reddit reissue an aging login.
    private static void renew() {
        WebViewTransport.renew(ACCOUNT_CHECK_TIMEOUT_MS);
        CookieManager.getInstance().flush();
    }

    /**
     * A feature needs the selected account's website login now. Waits for automatic sign-in when
     * that's usable, so the request goes out signed in instead of failing. Otherwise checks the
     * session, which posts the notice.
     */
    public static boolean ensureSignedIn() {
        if (WebViewTransport.hasSession()) return true;
        if (WebLogin.awaitSignIn(WebCredentials.currentAccount())) return true;
        suspect();
        return false;
    }

    /**
     * A feature's website request failed. Checks the selected account's session off the caller's
     * thread, at most once per {@link #SUSPECT_INTERVAL_MS} however many features fail together.
     */
    public static void suspect() {
        String account = WebCredentials.currentAccount();
        if (account == null) return;
        synchronized (SUSPECTED) {
            long now = SystemClock.elapsedRealtime();
            Long previous = SUSPECTED.get(account.toLowerCase(Locale.ROOT));
            if (previous != null && now - previous < SUSPECT_INTERVAL_MS) return;
            SUSPECTED.put(account.toLowerCase(Locale.ROOT), now);
        }
        Thread thread = new Thread(() -> {
            boolean rejected;
            WebViewTransport.SESSION_LOCK.lock();
            try {
                rejected = account.equalsIgnoreCase(WebCredentials.currentAccount()) && checkSelected(account);
            } finally {
                WebViewTransport.SESSION_LOCK.unlock();
                WebSessionSettingsUi.refresh();
            }
            if (rejected) recover(account, true);
        }, "reddit-web-check");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * The selected account has no working website session. Signs in again automatically when that's
     * on, otherwise posts the notice. A rejected login is dropped, so it is reported once. A missing
     * one is reported only when a feature needed it ([used]), not by the background check.
     */
    static void recover(String account, boolean used) {
        if (!account.equalsIgnoreCase(WebCredentials.currentAccount()) || WebLogin.reauthenticate(account)
                || Thread.currentThread().isInterrupted()
                || !account.equalsIgnoreCase(WebCredentials.currentAccount())) return;
        // A network failure leaves automatic sign-in on and unpaused. It retries, so no notice yet.
        if (WebLogin.autoSignInUsable(account)) {
            Log.i(TAG, "automatic sign-in will retry, no notice");
            return;
        }
        Log.w(TAG, "web session not authenticated for selected account");
        boolean saved = WebSessions.savedSession(account) != null;
        boolean cleared = saved && WebSessions.clear(account);
        if (Diagnostics.tracing()) Diagnostics.trace(TAG, "session notice saved=" + saved + " cleared=" + cleared
                + " used=" + used);
        if (cleared) notifyUnavailable(account, true, true, used);
        else if (!saved && used) notifyUnavailable(account, true, false, true);
    }

    /** A stored account that isn't selected was found signed out. */
    static void expiredOther(String account) {
        if (WebSessions.clear(account)) notifyUnavailable(account, false, true, false);
    }

    /** Removes an account's notice once its session works again. */
    static void clearNotice(String account) {
        NotificationManager manager = Utils.getContext().getSystemService(NotificationManager.class);
        if (manager != null && account != null) manager.cancel(account.toLowerCase(Locale.ROOT), NOTICE_ID);
    }

    /**
     * [selected] accounts open Reddit's login page. Others need switching to in Sync first. One
     * notice per account, replaced rather than repeated. When notifications are blocked, a feature
     * in use ([used]) shows the notice as a toast instead, so the failure isn't silent.
     */
    private static void notifyUnavailable(String account, boolean selected, boolean expired, boolean used) {
        Context context = Utils.getContext();
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        Intent open = selected
                ? new Intent().setClassName(context, WebSessionSettingsUi.WEBVIEW_ACTIVITY)
                        .putExtra("url", RedditWeb.LOGIN_URL)
                : context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (open == null) return;
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String text = !selected ? "Switch to u/" + account + " and sign in again for website features"
                : expired ? "Sign in again as u/" + account + " for website features"
                : "Sign in as u/" + account + " for website features";
        Notification notification = Notifications.builder(context, CHANNEL, "Reddit website session", null)
                .setSmallIcon(context.getResources().getIdentifier(
                        NOTIFICATION_ICON, "drawable", context.getPackageName()))
                .setContentTitle(expired ? "Reddit website session expired" : "Not signed in to Reddit's website")
                .setContentText(text)
                .setContentIntent(PendingIntent.getActivity(context, account.hashCode(), open,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT))
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .build();
        manager.notify(account.toLowerCase(Locale.ROOT), NOTICE_ID, notification);
        boolean shown = Notifications.shown(manager, CHANNEL);
        if (Diagnostics.tracing()) Diagnostics.trace(TAG, "session notice posted expired=" + expired
                + " shown=" + shown);
        if (!shown && used) new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context,
                (expired ? "Reddit website session expired. " : "Not signed in to Reddit's website. ") + text,
                Toast.LENGTH_LONG).show());
    }
}
