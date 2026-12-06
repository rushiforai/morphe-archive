/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.util.Date;
import android.content.Intent;
import android.webkit.CookieManager;
import android.widget.Toast;

import app.mix.extension.syncforreddit.Fragments;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class WebSessionSettingsUi {
    private static final String LOGIN = "morphe_web_sign_in";
    private static final String CLEAR = "morphe_web_clear";
    private static final String AUTO = "morphe_web_auto";
    private static final String CREDENTIALS = "morphe_web_credentials";
    private static final String FORGET = "morphe_web_forget";
    private static final String TEST = "morphe_web_test";
    private static final String CREDENTIAL_STORAGE =
            "Saved credentials are encrypted and stored only on this device";
    static final String WEBVIEW_ACTIVITY =
            "com.laurencedawson.reddit_sync.ui.activities.WebViewActivity";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile String verifiedName;
    private static volatile String verifiedCookie;
    private static volatile String checkedName;
    private static volatile String checkedCookie;
    private static volatile boolean checking;
    private static final long CHECK_TIMEOUT_MS = 20_000L;
    private static WeakReference<Object> owner = new WeakReference<>(null);

    private WebSessionSettingsUi() {
    }

    public static void remember(Object fragment) {
        owner = new WeakReference<>(fragment);
    }

    static void refresh() {
        MAIN.post(() -> {
            Object fragment = owner.get();
            Activity host = fragment == null ? null : Fragments.activity(fragment);
            if (host != null && !host.isFinishing()) refreshNative(fragment);
        });
    }

    public static String autoStatus() {
        String name = WebCredentials.currentAccount();
        if (name == null) return "Select a Sync account first";
        WebCredentials.Entry entry = WebCredentials.get(name);
        if (entry != null && entry.armed && entry.credentialsRejected)
            return "Paused because Reddit didn't accept your saved password or 2FA code. Update your credentials to resume.";
        if (entry != null && entry.armed && entry.failedRevision == WebLogin.REVISION)
            return "Paused because Reddit's sign-in page has changed. Use Test automatic sign-in to try again.";
        return "Signs you back in when your Reddit website session expires";
    }

    public static boolean autoEnabled() {
        WebCredentials.Entry entry = WebCredentials.get(WebCredentials.currentAccount());
        return entry != null && entry.armed;
    }

    public static String credentialsStatus() {
        String name = WebCredentials.currentAccount();
        if (name == null) return "Select a Sync account first";
        return (WebCredentials.get(name) == null ? "Not saved" : "Saved for u/" + name)
                + "\n" + CREDENTIAL_STORAGE;
    }

    public static class WebFragment {
    }

    public static class PreferenceClickListener {
    }

    public static void refreshNative(Object owner) {
        throw new UnsupportedOperationException();
    }

    public static String status() {
        String account = WebCredentials.currentAccount();
        if (account != null && !WebSessions.activate(account)) return "Web session unavailable";
        if (!WebViewTransport.hasSession()) return "Not signed in to Reddit's website";
        String cookie = CookieManager.getInstance().getCookie(RedditWeb.WWW_BASE);
        String status;
        if (verifiedName != null && cookie != null && cookie.equals(verifiedCookie)) {
            status = "Signed in as u/" + verifiedName;
        } else if (cookie != null && cookie.equals(checkedCookie)) {
            status = checkedName == null ? "Signed in, but the account couldn't be confirmed"
                    : "Signed in as u/" + checkedName + ", not the selected account";
        } else {
            status = "Checking account…";
            check(account, cookie);
        }
        long expiry = WebSessions.expiry(WebSessions.savedSession(account));
        return expiry == 0 ? status : status + "\nLogin valid until "
                + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(expiry));
    }

    // The website session is otherwise only checked when a request needs it.
    private static void check(String account, String cookie) {
        if (checking || account == null) return;
        checking = true;
        new Thread(() -> {
            try {
                WebViewTransport.Result result = WebViewTransport.fetch(WebSessionIdentity.URL,
                        "GET", null, null, null, CHECK_TIMEOUT_MS);
                String name = result != null && result.status == 200
                        ? WebSessionIdentity.name(result.body) : null;
                if (account.equalsIgnoreCase(name) && account.equalsIgnoreCase(WebCredentials.currentAccount())) {
                    verified(name);
                } else {
                    checkedName = name;
                    checkedCookie = cookie;
                }
            } finally {
                checking = false;
                refresh();
            }
        }, "reddit-web-check").start();
    }

    static void verified(String name) {
        WebSessions.verified(name);
        verifiedName = name;
        verifiedCookie = CookieManager.getInstance().getCookie(RedditWeb.WWW_BASE);
        refresh();
    }

    static void resetVerification() {
        verifiedName = null;
        verifiedCookie = null;
        checkedName = null;
        checkedCookie = null;
        refresh();
    }

    public static boolean clickKey(String key) {
        if (LOGIN.equals(key)) {
            if (!clearSession()) return true;
            Context context = Utils.getContext();
            Intent intent = new Intent().setClassName(context,
                    WEBVIEW_ACTIVITY)
                    .putExtra("url", RedditWeb.LOGIN_URL)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        }
        if (CLEAR.equals(key)) {
            if (!clearSession()) return true;
            WebCredentials.disarm(WebCredentials.currentAccount());
            Toast.makeText(Utils.getContext(), "Reddit web session cleared and automatic sign-in paused", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (AUTO.equals(key)) {
            // The switch has already flipped itself. The stored state decides, and refresh() redraws it.
            String name = WebCredentials.currentAccount();
            WebCredentials.Entry existing = WebCredentials.get(name);
            if (name == null) refresh();
            else if (existing == null) enroll(name, true);
            else if (existing.armed) {
                WebCredentials.disarm(name);
                refresh();
            } else resume(name);
            return true;
        }
        if (CREDENTIALS.equals(key)) {
            String name = WebCredentials.currentAccount();
            if (name != null) enroll(name, autoEnabled());
            return true;
        }
        if (FORGET.equals(key)) {
            forget();
            return true;
        }
        if (TEST.equals(key)) {
            test();
            return true;
        }
        return false;
    }

    private static Activity activity() {
        Object fragment = owner.get();
        return fragment == null ? null : Fragments.activity(fragment);
    }

    private static void test() {
        Activity activity = activity();
        String name = WebCredentials.currentAccount();
        if (activity == null || name == null) return;
        WebCredentials.Entry entry = WebCredentials.get(name);
        if (entry == null || !entry.armed) {
            Toast.makeText(activity, "Enable Automatic sign-in first", Toast.LENGTH_SHORT).show();
            return;
        }
        Thread thread = new Thread(() -> {
            WebLogin.reauthenticate(name, activity);
            refresh();
        }, "reddit-web-login");
        thread.setDaemon(true);
        thread.start();
    }

    private static void resume(String name) {
        Activity activity = activity();
        if (activity == null) return;
        WebCredentials.arm(name);
        boolean ok = autoEnabled();
        refresh();
        if (!ok) Toast.makeText(activity, "Could not turn on automatic sign-in", Toast.LENGTH_SHORT).show();
    }

    /** Asks for the credentials. [arm] turns automatic sign-in on with them. */
    private static void enroll(String name, boolean arm) {
        Activity activity = activity();
        if (activity == null) {
            refresh();
            return;
        }
        LinearLayout fields = new LinearLayout(activity);
        fields.setOrientation(LinearLayout.VERTICAL);
        int margin = (int) (20 * activity.getResources().getDisplayMetrics().density);
        fields.setPadding(margin, 0, margin, 0);
        EditText password = new EditText(activity);
        password.setHint("Reddit password");
        password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        fields.addView(password);
        EditText secret = new EditText(activity);
        secret.setHint("2FA secret (Base32, optional)");
        secret.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        fields.addView(secret);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Automatic sign-in for u/" + name)
                .setView(fields)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, which) -> {
                    String pass = password.getText().toString();
                    String totp = secret.getText().toString();
                    if (name.equalsIgnoreCase(WebCredentials.currentAccount())
                            && (!WebLogin.validTotp(totp) || !WebCredentials.save(name, pass, totp, arm))) {
                        Toast.makeText(activity, "Could not save credentials", Toast.LENGTH_SHORT).show();
                    }
                    password.getText().clear();
                    secret.getText().clear();
                }).create();
        // Cancelling leaves the switch off again.
        dialog.setOnDismissListener(d -> refresh());
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
    }

    private static void forget() {
        Activity activity = activity();
        String name = WebCredentials.currentAccount();
        if (activity == null || name == null) return;
        new AlertDialog.Builder(activity).setTitle("Forget auto-login for u/" + name + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Forget", (d, which) -> {
                    WebCredentials.forget(name);
                    refresh();
                }).show();
    }

    private static boolean clearSession() {
        boolean cleared = WebSessions.clear(WebCredentials.currentAccount());
        if (!cleared) Toast.makeText(Utils.getContext(), "Could not clear web session", Toast.LENGTH_SHORT).show();
        return cleared;
    }
}
