/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5984
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Pair;
import android.view.KeyEvent;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.function.Consumer;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Opens the login page of a website in a WebView, and gives the value of a cookie
 * the website sets once the user has logged in.
 * <p>
 * For websites that have no way to give a token to other apps, so the cookie of a logged in
 * browser is the only token there is. The user is asked first, since the login page opens
 * in this app and not in the browser.
 * <p>
 * The WebView shares its cookies and storage with every WebView of the app, so the cookies of
 * the website are deleted before the login page opens and again after the dialog closes.
 * This way the app keeps no session of the website, and each login can use another account.
 */
public final class CookieLoginDialog {

    /** How often the cookie is checked, for logins that set it without loading a new page. */
    private static final long COOKIE_CHECK_INTERVAL_MS = 1000;

    private final String titleRes;
    private final String confirmMessageRes;
    private final String loginUrl;
    private final String cookieName;
    /** Pages of the website, to read and delete the cookies of. */
    private final String[] websiteUrls;
    /** The domain the cookies of the website are set on. */
    private final String cookieDomain;

    private static WeakReference<Dialog> activeDialogRef = new WeakReference<>(null);

    public CookieLoginDialog(String titleRes, String confirmMessageRes, String loginUrl,
                             String cookieName, String cookieDomain, String... websiteUrls) {
        this.titleRes = titleRes;
        this.confirmMessageRes = confirmMessageRes;
        this.loginUrl = loginUrl;
        this.cookieName = cookieName;
        this.cookieDomain = cookieDomain;
        this.websiteUrls = websiteUrls;
    }

    /**
     * Asks the user to confirm, then opens the login page.
     *
     * @param onLoggedIn Gets the cookie value on the main thread once the user has logged in.
     */
    public void show(Context context, Consumer<String> onLoggedIn) {
        try {
            Pair<Dialog, LinearLayout> confirmDialog = CustomDialog.create(
                    context,
                    str(titleRes),
                    str(confirmMessageRes),
                    null,
                    str("morphe_music_cookie_login_continue"),
                    () -> showLoginPage(context, onLoggedIn),
                    () -> {
                    },
                    null,
                    null,
                    false);
            confirmDialog.first.show();
        } catch (WindowManager.BadTokenException ex) {
            Logger.printInfo(() -> "Could not show the login confirmation", ex);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void showLoginPage(Context context, Consumer<String> onLoggedIn) {
        Dialog activeDialog = activeDialogRef.get();
        if (activeDialog != null && activeDialog.isShowing()) {
            return;
        }

        final WebView webView;
        try {
            webView = new WebView(context);
        } catch (Exception ex) {
            // The WebView package is missing, disabled or being updated.
            Logger.printException(() -> "Could not create the login WebView", ex);
            Utils.showToastLong(str("morphe_music_cookie_login_no_webview"));
            return;
        }

        CookieManager cookieManager = CookieManager.getInstance();
        deleteWebsiteData(cookieManager);
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        final Pair<Dialog, LinearLayout> dialogPair = CustomDialog.create(
                context,
                str(titleRes),
                null,
                null,
                null,
                null,
                () -> {
                },
                null,
                null,
                false);
        final Dialog dialog = dialogPair.first;
        final LinearLayout mainLayout = dialogPair.second;

        final boolean[] loggedIn = {false};
        Runnable checkCookie = new Runnable() {
            @Override
            public void run() {
                if (loggedIn[0]) return;
                String value = findCookie(cookieManager);
                if (value == null) {
                    webView.postDelayed(this, COOKIE_CHECK_INTERVAL_MS);
                    return;
                }
                loggedIn[0] = true;
                Logger.printDebug(() -> "Login cookie found: " + cookieName);
                dialog.dismiss();
                onLoggedIn.accept(value);
            }
        };

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Links that would open other apps, such as the app of the website, do nothing.
                String scheme = request.getUrl().getScheme();
                return !"https".equals(scheme) && !"http".equals(scheme);
            }

            @Override
            public void onPageStarted(WebView view, String url, @Nullable Bitmap favicon) {
                checkCookie.run();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                checkCookie.run();
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                // All WebViews of the app share the renderer, which Android can stop to free memory.
                Logger.printInfo(() -> "Spotify login renderer is gone, crashed: " + detail.didCrash());
                dialog.dismiss();
                return true;
            }
        });

        LinearLayout.LayoutParams webViewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        mainLayout.addView(webView, mainLayout.getChildCount() - 1, webViewParams);

        Window window = dialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.height = WindowManager.LayoutParams.MATCH_PARENT;
            params.y = 0;
            window.setAttributes(params);
            // The keyboard must not cover the fields of the login page.
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        dialog.setOnKeyListener((d, keyCode, event) -> {
            // Back goes to the previous page of the login before it closes the dialog.
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP
                    && webView.canGoBack()) {
                webView.goBack();
                return true;
            }
            return false;
        });
        dialog.setOnDismissListener(d -> {
            if (activeDialogRef.get() == d) {
                activeDialogRef.clear();
            }
            loggedIn[0] = true; // Stops the cookie checks.
            webView.stopLoading();
            // The dialog can close from a callback of the WebView,
            // and a WebView must not be destroyed while it calls back.
            new Handler(Looper.getMainLooper()).post(() -> {
                webView.destroy();
                deleteWebsiteData(CookieManager.getInstance());
            });
        });

        activeDialogRef = new WeakReference<>(dialog);
        try {
            dialog.show();
        } catch (WindowManager.BadTokenException ex) {
            Logger.printInfo(() -> "Could not show the login dialog", ex);
            activeDialogRef.clear();
            webView.destroy();
            return;
        }
        webView.loadUrl(loginUrl);
        webView.postDelayed(checkCookie, COOKIE_CHECK_INTERVAL_MS);
    }

    /**
     * @return The value of the cookie, or null if the website has not set it.
     */
    @Nullable
    private String findCookie(CookieManager cookieManager) {
        for (String url : websiteUrls) {
            String cookies = cookieManager.getCookie(url);
            if (cookies == null) continue;
            for (String cookie : cookies.split(";")) {
                String trimmed = cookie.trim();
                int separator = trimmed.indexOf('=');
                if (separator <= 0) continue;
                if (cookieName.equals(trimmed.substring(0, separator))) {
                    String value = trimmed.substring(separator + 1).trim();
                    if (!value.isEmpty()) return value;
                }
            }
        }
        return null;
    }

    /**
     * Deletes the cookies and storage of the website, and of no other website.
     * A cookie set on a path other than the root can not be deleted this way, but logins
     * do not use those.
     */
    private void deleteWebsiteData(CookieManager cookieManager) {
        for (String url : websiteUrls) {
            String cookies = cookieManager.getCookie(url);
            if (cookies != null) {
                for (String cookie : cookies.split(";")) {
                    String trimmed = cookie.trim();
                    int separator = trimmed.indexOf('=');
                    String name = separator < 0 ? trimmed : trimmed.substring(0, separator);
                    if (name.isEmpty()) continue;
                    // The cookie may be set on the host only, or on the whole domain.
                    cookieManager.setCookie(url, name + "=; Max-Age=0; Path=/");
                    cookieManager.setCookie(url, name + "=; Max-Age=0; Path=/; Domain=" + cookieDomain);
                }
            }
            Uri uri = Uri.parse(url);
            WebStorage.getInstance().deleteOrigin(uri.getScheme() + "://" + uri.getHost());
        }
        cookieManager.flush();
    }
}
