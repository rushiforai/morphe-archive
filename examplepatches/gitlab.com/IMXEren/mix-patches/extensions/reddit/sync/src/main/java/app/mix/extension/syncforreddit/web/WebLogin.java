/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.net.Uri;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import app.morphe.extension.shared.Utils;

final class WebLogin {
    private static final String TAG = "MixWebSession";
    private static final long RETRY_INTERVAL_MS = 10 * 60_000L;
    private static final long VISIBLE_CLOSE_DELAY_MS = 8_000L;
    private static final long TOTP_STEP_MS = 30_000L;
    private static final long TOTP_EXPIRY_MARGIN_MS = 5_000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();
    private static final Object SCHEDULE = new Object();
    private static final long TIMEOUT_MS = 55_000L;
    private static final long ACCOUNT_CHECK_TIMEOUT_MS = 15_000L;
    private static final long PAGE_SETTLE_MS = 1_200L;
    private static final long STEP_WAIT_MS = 1_600L;
    private static final java.util.Map<String, Long> LAST_ATTEMPTS = new java.util.HashMap<>();
    /** Guarded by SCHEDULE: the recovery each account's features can wait for. */
    private static final java.util.Map<String, CountDownLatch> RECOVERING = new java.util.HashMap<>();
    /**
     * The sign-in flow's revision. An automatic sign-in that fails on an unrecognised login page is
     * not tried again for that account until this changes, so a changed page is hit once rather
     * than on every expiry. Bump it only when the sign-in logic itself changes.
     */
    static final int REVISION = 1;
    /** Inspections the login or 2FA form may stay up after submitting before Reddit counts as refusing it. */
    private static final int REFUSED_CHECKS = 5;
    private static volatile Session running;

    private static final String HELPERS = """
            function all(root, sel, out) {
              out = out || [];
              root.querySelectorAll(sel).forEach(function (e) { out.push(e); });
              root.querySelectorAll('*').forEach(function (e) {
                if (e.shadowRoot) all(e.shadowRoot, sel, out);
              });
              return out;
            }
            function shown(e) {
              var r = e.getBoundingClientRect();
              return r.width > 0 && r.height > 0;
            }
            function setValue(e, v) {
              e.focus();
              var d = Object.getOwnPropertyDescriptor(Object.getPrototypeOf(e), 'value');
              if (d && d.set) d.set.call(e, v); else e.value = v;
              e.dispatchEvent(new InputEvent('input',
                {bubbles: true, composed: true, inputType: 'insertText', data: v}));
              e.dispatchEvent(new Event('change', {bubbles: true, composed: true}));
            }
            """;

    /** Login and OTP fields coexist in the DOM, so visibility tells which step is showing. */
    private static final String STATE_JS = "(function () {\n  try {\n" + HELPERS + """
                var u = all(document, 'input[name="username"]');
                var p = all(document, 'input[name="password"]');
                var o = all(document, 'input[name="appOtp"]');
                return JSON.stringify({
                  login: u.length === 1 && p.length === 1 && shown(u[0]) && shown(p[0]) ? 1 : 0,
                  otp: o.length === 1 && shown(o[0]) ? 1 : 0
                });
              } catch (error) {
                return '{}';
              }
            })();
            """;

    private static final String FILL_LOGIN_JS = "(function () {\n  try {\n" + HELPERS + """
                var u = all(document, 'input[name="username"]');
                var p = all(document, 'input[name="password"]');
                if (u.length !== 1 || p.length !== 1) return 'changed:' + u.length + ',' + p.length;
                setValue(u[0], %s);
                setValue(p[0], %s);
                return 'filled';
              } catch (error) {
                return 'changed';
              }
            })();
            """;

    /** Reddit enables submit only after composed input events. */
    private static final String CLICK_LOGIN_JS = "(function () {\n  try {\n" + HELPERS + """
                var b = all(document, 'button.login');
                if (b.length !== 1) return 'missing:' + b.length;
                if (b[0].disabled) return 'disabled';
                b[0].click();
                return 'clicked';
              } catch (error) {
                return 'error';
              }
            })();
            """;

    private static final String FILL_OTP_JS = "(function () {\n  try {\n" + HELPERS + """
                var o = all(document, 'input[name="appOtp"]');
                if (o.length !== 1) return 'changed:' + o.length;
                setValue(o[0], %s);
                return 'filled';
              } catch (error) {
                return 'changed';
              }
            })();
            """;

    private static final String CLICK_OTP_JS = "(function () {\n  try {\n" + HELPERS + """
                var b = all(document, 'button.check-app-code');
                if (b.length !== 1) return 'missing:' + b.length;
                if (b[0].disabled) return 'disabled';
                b[0].click();
                return 'clicked';
              } catch (error) {
                return 'error';
              }
            })();
            """;

    private WebLogin() {
    }

    /** A feature found the selected account's session rejected. Recovers it off the caller's thread. */
    static void refreshLater(String username) {
        if (username == null) return;
        String account = username.toLowerCase(Locale.ROOT);
        CountDownLatch done = new CountDownLatch(1);
        synchronized (SCHEDULE) {
            long now = SystemClock.elapsedRealtime();
            Long previous = LAST_ATTEMPTS.get(account);
            if (previous != null && now - previous < RETRY_INTERVAL_MS) return;
            LAST_ATTEMPTS.put(account, now);
            RECOVERING.put(account, done);
        }
        Thread thread = new Thread(() -> {
            try {
                WebSessionHealth.recover(username, true);
            } finally {
                synchronized (SCHEDULE) {
                    if (RECOVERING.get(account) == done) RECOVERING.remove(account);
                }
                done.countDown();
            }
        }, "reddit-web-login");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * With automatic sign-in usable, starts or joins the account's sign-in and waits for it. True when
     * a login is in place afterwards.
     */
    static boolean awaitSignIn(String username) {
        if (username == null || !autoSignInUsable(username)) return false;
        refreshLater(username);
        CountDownLatch done;
        synchronized (SCHEDULE) {
            done = RECOVERING.get(username.toLowerCase(Locale.ROOT));
        }
        if (done == null) return WebViewTransport.hasSession();
        try {
            return done.await(TIMEOUT_MS, TimeUnit.MILLISECONDS) && WebViewTransport.hasSession();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    static boolean reauthenticate(String username) {
        return reauthenticate(username, null);
    }

    /** Automatic sign-in is on and not paused, so a failed attempt was transient and will be retried. */
    static boolean autoSignInUsable(String username) {
        WebCredentials.Entry entry = WebCredentials.get(username);
        return entry != null && entry.armed && entry.username.equalsIgnoreCase(username)
                && !entry.credentialsRejected && entry.failedRevision != REVISION;
    }

    static void cancelForSwitch(String username) {
        Session session = running;
        if (session == null || username != null
                && username.equalsIgnoreCase(session.entry.username)) return;
        session.cancelled = true;
        session.done.countDown();
        if (Looper.myLooper() == Looper.getMainLooper()) session.close();
        else MAIN.post(session::close);
    }

    /** A {@code host} shows the login WebView on screen instead of hidden, for diagnosing the flow. */
    static boolean reauthenticate(String username, Activity host) {
        if (username == null || Looper.myLooper() == Looper.getMainLooper()
                || !username.equalsIgnoreCase(WebCredentials.currentAccount())) return false;
        synchronized (SCHEDULE) {
            LAST_ATTEMPTS.put(username.toLowerCase(Locale.ROOT), SystemClock.elapsedRealtime());
        }
        synchronized (LOCK) {
            WebViewTransport.SESSION_LOCK.lock();
            try {
                WebCredentials.Entry entry = WebCredentials.get(username);
                if (entry == null || !entry.armed || !entry.username.equalsIgnoreCase(username)) return false;
                // A visible (explicit) sign-in always runs. An automatic one waits for new credentials
                // after Reddit refused them, and for a new revision after the page wasn't recognised.
                // Network failures don't hold it back.
                if (host == null && entry.credentialsRejected) {
                    Log.w(TAG, "web auto-login skipped: credentials were refused");
                    return false;
                }
                if (host == null && entry.failedRevision == REVISION) {
                    Log.w(TAG, "web auto-login skipped: login page unrecognised at this revision");
                    return false;
                }
                if (!WebSessions.clearForLogin(username)) return false;
                Session session = new Session(entry, host);
                running = session;
                MAIN.post(session::start);
                boolean completed;
                try {
                    completed = session.done.await(TIMEOUT_MS, TimeUnit.MILLISECONDS);
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    completed = false;
                }
                boolean verified = false;
                try {
                    if (session.cancelled) return false;
                    if (Thread.currentThread().isInterrupted()) {
                        // The caller was stopped (e.g. the system ended the background job), which isn't a failure.
                        Log.i(TAG, "web auto-login interrupted");
                        return false;
                    }
                    if (!completed) {
                        Log.w(TAG, "web auto-login timed out");
                        return false;
                    }
                    if (session.refused) {
                        Log.w(TAG, "web auto-login credentials refused");
                        return false;
                    }
                    if (session.unknownFlow) {
                        Log.w(TAG, "web auto-login flow unrecognized");
                        return false;
                    }
                    verified = session.submitted && !session.cancelled
                            && verifySession(username, session);
                    return verified;
                } finally {
                    if (session.cancelled) {
                        // Not an outcome of the sign-in itself.
                    } else if (verified) {
                        WebCredentials.recordAttempt(username, 0, false);
                    } else if (session.refused) {
                        WebCredentials.recordAttempt(username, entry.failedRevision, true);
                    } else if (session.unknownFlow) {
                        WebCredentials.recordAttempt(username, REVISION, entry.credentialsRejected);
                    }
                    if (verified) {
                        MAIN.postDelayed(session::close, host == null ? 0 : VISIBLE_CLOSE_DELAY_MS);
                    } else {
                        CountDownLatch closed = new CountDownLatch(1);
                        MAIN.post(() -> {
                            session.close();
                            closed.countDown();
                        });
                        try {
                            if (!closed.await(ACCOUNT_CHECK_TIMEOUT_MS, TimeUnit.MILLISECONDS))
                                Log.w(TAG, "could not close failed web login before restore");
                        } catch (InterruptedException error) {
                            Thread.currentThread().interrupt();
                        }
                        WebSessions.restoreAfterFailedLogin(username);
                    }
                }
            } finally {
                WebViewTransport.SESSION_LOCK.unlock();
                WebSessionSettingsUi.refresh();
            }
        }
    }

    private static boolean verifySession(String username, Session session) {
        WebViewTransport.Result result = WebViewTransport.fetch(WebSessionIdentity.URL, "GET", null,
                null, null, ACCOUNT_CHECK_TIMEOUT_MS);
        WebViewTransport.SESSION_LOCK.lock();
        try {
            if (session.cancelled || !username.equalsIgnoreCase(WebCredentials.currentAccount()))
                return false;
            String webName = result != null && result.status == 200
                    ? WebSessionIdentity.name(result.body) : null;
            Log.i(TAG, "web auto-login result: status=" + (result == null ? "none" : result.status)
                    + " session=" + WebViewTransport.hasSession());
            if (webName != null && webName.equalsIgnoreCase(username)) {
                CookieManager.getInstance().flush();
                WebSessionSettingsUi.verified(webName);
                Log.i(TAG, "web auto-login verified");
                return true;
            }
            if (webName != null) {
                WebCredentials.disarm(username);
                WebSessionSettingsUi.refresh();
                Log.w(TAG, "web auto-login disarmed: account mismatch");
            } else {
                // A new login cookie Reddit won't accept is the page, not the network or credentials.
                if (result != null) session.unknownFlow = true;
                Log.w(TAG, "web auto-login did not establish a verified session");
            }
            return false;
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static String code(String secret) {
        if (secret == null || secret.isEmpty()) return null;
        String clean = secret.replace(" ", "").replace("-", "").toUpperCase(Locale.ROOT);
        byte[] key = new byte[(clean.length() * 5) / 8];
        int bits = 0, value = 0, index = 0;
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            int next = c >= 'A' && c <= 'Z' ? c - 'A' : c >= '2' && c <= '7' ? c - '2' + 26 : -1;
            if (next < 0) return null;
            value = (value << 5) | next;
            bits += 5;
            if (bits >= 8) {
                bits -= 8;
                key[index++] = (byte) (value >> bits);
            }
        }
        if (index < 10) return null;
        try {
            long step = System.currentTimeMillis() / TOTP_STEP_MS;
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(ByteBuffer.allocate(8).putLong(step).array());
            int offset = hash[hash.length - 1] & 15;
            int number = ((hash[offset] & 127) << 24) | ((hash[offset + 1] & 255) << 16)
                    | ((hash[offset + 2] & 255) << 8) | (hash[offset + 3] & 255);
            return String.format(Locale.US, "%06d", number % 1_000_000);
        } catch (Exception error) {
            Log.w(TAG, "could not generate TOTP: " + error.getClass().getSimpleName());
            return null;
        } finally {
            java.util.Arrays.fill(key, (byte) 0);
        }
    }

    static boolean validTotp(String secret) {
        return secret == null || secret.isEmpty() || code(secret) != null;
    }

    private static boolean loginPage(String url) {
        Uri uri = Uri.parse(url);
        String path = uri.getPath();
        return "https".equals(uri.getScheme()) && RedditWeb.WWW_HOST.equals(uri.getHost())
                && path != null && (path.equals("/login") || path.startsWith("/login/"));
    }

    private static final class Session {
        final WebCredentials.Entry entry;
        final Activity host;
        final String previousSession;
        final CountDownLatch done = new CountDownLatch(1);
        WebView view;
        boolean submitted;
        boolean unknownFlow;
        /** Reddit kept showing the login or 2FA form after it was submitted. */
        boolean refused;
        boolean otpSubmitted;
        int refusedChecks;
        volatile boolean cancelled;
        int clickTries;
        int otpTries;
        int sessionWaits;
        int checks;

        Session(WebCredentials.Entry entry, Activity host) {
            this.entry = entry;
            this.host = host;
            previousSession = WebViewTransport.sessionCookie();
        }

        @SuppressLint("SetJavaScriptEnabled")
        void start() {
            if (cancelled) return;
            try {
                view = new WebView(Utils.getContext());
                view.getSettings().setJavaScriptEnabled(true);
                view.getSettings().setDomStorageEnabled(true);
                view.getSettings().setAllowFileAccess(false);
                view.getSettings().setAllowContentAccess(false);
                view.setWebViewClient(new WebViewClient() {
                    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                        Uri uri = request.getUrl();
                        if (!request.isForMainFrame()) return !"https".equals(uri.getScheme());
                        boolean allowed = "https".equals(uri.getScheme())
                                && RedditWeb.WWW_HOST.equals(uri.getHost());
                        if (!allowed) fail(true);
                        return !allowed;
                    }
                    @Override public void onReceivedError(WebView v, WebResourceRequest request,
                            WebResourceError error) {
                        if (request.isForMainFrame()) fail(false);
                    }
                    @Override public void onReceivedHttpError(WebView v, WebResourceRequest request,
                            WebResourceResponse response) {
                        if (request.isForMainFrame() && (response.getStatusCode() >= 500
                                || response.getStatusCode() == 429 || response.getStatusCode() == 408))
                            fail(false);
                    }
                    @Override public void onPageFinished(WebView v, String url) {
                        if (loginPage(url)) MAIN.postDelayed(Session.this::inspect, PAGE_SETTLE_MS);
                        else if (submitted && "https".equals(Uri.parse(url).getScheme())
                                && RedditWeb.WWW_HOST.equals(Uri.parse(url).getHost())
                                && "/".equals(Uri.parse(url).getPath())) done.countDown();
                        else {
                            Uri page = Uri.parse(url);
                            String route = "https".equals(page.getScheme())
                                    && RedditWeb.WWW_HOST.equals(page.getHost())
                                    ? ("/login".equals(page.getPath()) || "/login/".equals(page.getPath())
                                    ? "login" : "/".equals(page.getPath()) ? "home" : "other-www")
                                    : "other-origin";
                            Log.w(TAG, "web auto-login unexpected page: " + route
                                    + ", submitted=" + submitted);
                            fail(true);
                        }
                    }
                });
                CookieManager.getInstance().setAcceptCookie(true);
                CookieManager.getInstance().setAcceptThirdPartyCookies(view, true);
                if (host != null) {
                    ViewGroup root = host.findViewById(android.R.id.content);
                    if (root != null) root.addView(view, new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                }
                view.loadUrl(RedditWeb.LOGIN_PAGE_URL);
            } catch (RuntimeException error) {
                Log.w(TAG, "could not start web auto-login: " + error.getClass().getSimpleName());
                fail(false);
            }
        }

        void inspect() {
            if (done.getCount() == 0 || view == null) return;
            String currentSession = WebViewTransport.sessionCookie();
            if (currentSession != null && !currentSession.equals(previousSession)) {
                done.countDown();
                return;
            }
            if (!loginPage(view.getUrl())) {
                if (submitted && ++sessionWaits <= 8) {
                    MAIN.postDelayed(this::inspect, PAGE_SETTLE_MS);
                    return;
                }
                Uri page = Uri.parse(view.getUrl());
                String route = "https".equals(page.getScheme())
                        && RedditWeb.WWW_HOST.equals(page.getHost())
                        ? (page.getPath() == null ? "home" : page.getPath().startsWith("/login")
                        ? "login" : "/".equals(page.getPath()) ? "home" : "other-www")
                        : "other-origin";
                Log.w(TAG, "web auto-login unexpected page: " + route + ", submitted=" + submitted);
                fail(true);
                return;
            }
            if (++checks > 18) {
                fail(true);
                return;
            }
            String js = STATE_JS;
            view.evaluateJavascript(js, raw -> {
                if (done.getCount() == 0) return;
                if (raw == null || raw.isEmpty() || "null".equals(raw) || "\"{}\"".equals(raw)) {
                    if (++checks <= 20) MAIN.postDelayed(this::inspect, 900);
                    else fail(true);
                    return;
                }
                try {
                    JSONObject state = new JSONObject(new org.json.JSONTokener(raw).nextValue().toString());
                    boolean login = state.optInt("login") == 1;
                    boolean otp = state.optInt("otp") == 1;
                    if (!submitted && login) {
                        fillLogin();
                    } else if (submitted && login && !otp || otpSubmitted && otp) {
                        if (++refusedChecks > REFUSED_CHECKS) refuse();
                        else MAIN.postDelayed(this::inspect, STEP_WAIT_MS);
                    } else if (otp) {
                        if (!otpSubmitted) fillOtp();
                        else MAIN.postDelayed(this::inspect, STEP_WAIT_MS);
                    } else {
                        MAIN.postDelayed(this::inspect, STEP_WAIT_MS);
                    }
                } catch (Exception error) {
                    if (++checks <= 20) MAIN.postDelayed(this::inspect, 900);
                    else fail(true);
                }
            });
        }

        private void fillLogin() {
            if (submitted) return;
            String js = String.format(FILL_LOGIN_JS,
                    JSONObject.quote(entry.username), JSONObject.quote(entry.password));
            view.evaluateJavascript(js, result -> {
                if (done.getCount() == 0) return;
                if (!"\"filled\"".equals(result)) {
                    Log.w(TAG, "web auto-login login form result: " + result);
                    fail(true);
                    return;
                }
                MAIN.postDelayed(this::clickLogin, 600);
            });
        }

        private void clickLogin() {
            if (submitted || done.getCount() == 0) return;
            String js = CLICK_LOGIN_JS;
            view.evaluateJavascript(js, result -> {
                if (done.getCount() == 0) return;
                if ("\"clicked\"".equals(result)) {
                    submitted = true;
                    MAIN.postDelayed(this::inspect, STEP_WAIT_MS);
                } else if (++clickTries < 10) {
                    MAIN.postDelayed(this::clickLogin, 700);
                } else {
                    Log.w(TAG, "web auto-login login button not clickable: " + result);
                    fail(true);
                }
            });
        }

        private void fillOtp() {
            if (System.currentTimeMillis() % TOTP_STEP_MS > TOTP_STEP_MS - TOTP_EXPIRY_MARGIN_MS) {
                MAIN.postDelayed(this::fillOtp, TOTP_EXPIRY_MARGIN_MS);
                return;
            }
            String totp = code(entry.totp);
            if (totp == null) { fail(true); return; }
            String js = String.format(FILL_OTP_JS, JSONObject.quote(totp));
            view.evaluateJavascript(js, result -> {
                if (done.getCount() == 0) return;
                if (!"\"filled\"".equals(result)) {
                    Log.w(TAG, "web auto-login otp field result: " + result);
                    fail(true);
                    return;
                }
                MAIN.postDelayed(this::clickOtp, 600);
            });
        }

        private void clickOtp() {
            if (otpSubmitted || done.getCount() == 0) return;
            String js = CLICK_OTP_JS;
            view.evaluateJavascript(js, result -> {
                if (done.getCount() == 0) return;
                if ("\"clicked\"".equals(result)) {
                    otpSubmitted = true;
                    MAIN.postDelayed(this::inspect, STEP_WAIT_MS);
                } else if (++otpTries < 10) {
                    MAIN.postDelayed(this::clickOtp, 700);
                } else {
                    Log.w(TAG, "web auto-login otp button not clickable: " + result);
                    fail(true);
                }
            });
        }

        private void refuse() {
            if (done.getCount() == 0) return;
            refused = true;
            done.countDown();
        }

        private void fail(boolean changed) {
            if (done.getCount() == 0) return;
            if (changed) {
                Log.w(TAG, "web auto-login flow changed at "
                        + new Throwable().getStackTrace()[1].getMethodName());
            }
            unknownFlow = changed;
            done.countDown();
        }

        void close() {
            done.countDown();
            if (running == this) running = null;
            if (view == null) return;
            view.stopLoading();
            ViewParent parent = view.getParent();
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(view);
            view.destroy();
            view = null;
        }
    }
}
