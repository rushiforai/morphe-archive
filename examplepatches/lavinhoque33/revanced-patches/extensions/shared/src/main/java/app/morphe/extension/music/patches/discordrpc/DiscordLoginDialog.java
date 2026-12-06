/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.music.patches.discordrpc;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.spoof.MwebSignIn;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Shows the Discord login page in a full screen dialog over the settings screen, and completes the login with
 * its redirect.
 * <p>
 * The login does not use an activity or a link of this app. The package manager of a patched app that is mounted
 * over the installed app (the root module) keeps the manifest of the installed app, so an activity added to the
 * manifest by the patch does not exist there, and neither does an intent filter for the redirect of a browser.
 * The WebView reads the redirect of the login page itself, before it is a link that an app has to receive.
 * <p>
 * The page only has the access of the WebView of this app, so the cookies and the storage of Discord
 * are removed when the dialog opens and when it closes.
 */
public final class DiscordLoginDialog {

    /**
     * The website that the login page stores its session at.
     */
    private static final String SESSION_ORIGIN = "https://discord.com";

    private final Dialog dialog;
    private final WebView webView;

    /**
     * If the redirect was received. The WebView can report it more than once. Main thread only.
     */
    private boolean redirectReceived;

    /**
     * Opens the login page. Shows a message instead if the page can not be opened.
     *
     * @param context The settings activity, which the dialog belongs to.
     */
    public static void show(Context context) {
        try {
            new DiscordLoginDialog(context).show();
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not open the Discord login page", ex);
            Utils.showToastLong(str("morphe_music_discord_rpc_account_login_unavailable"));
        }
    }

    // JavaScript is required by the Discord login page.
    @SuppressLint("SetJavaScriptEnabled")
    private DiscordLoginDialog(Context context) {
        webView = new WebView(context);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setSaveFormData(false);
        settings.setSupportMultipleWindows(false);
        // Shows the page to Discord as a regular mobile browser, like the Mobile Web sign in does.
        settings.setUserAgentString(settings.getUserAgentString().replace("; wv", ""));
        webView.setWebViewClient(new LoginWebViewClient());

        dialog = new Dialog(context, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(webView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // The keyboard must not cover the fields of the login page.
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.setOnDismissListener(dismissed -> {
            webView.stopLoading();
            webView.destroy();
            clearSession();
        });
    }

    private void show() {
        // The page starts at the login form, and not in the account of an earlier login.
        clearSession();
        dialog.show();
        webView.loadUrl(DiscordAuth.startAuthorization());
    }

    private void onRedirect(Uri redirect) {
        if (redirectReceived) return;
        redirectReceived = true;

        // After the WebView returns from the call that reported the redirect, since closing destroys it.
        Utils.runOnMainThread(dialog::dismiss);
        completeLogin(redirect);
    }

    private static void clearSession() {
        try {
            CookieManager cookieManager = CookieManager.getInstance();
            MwebSignIn.removeCookies(cookieManager, SESSION_ORIGIN);
            WebStorage.getInstance().deleteOrigin(SESSION_ORIGIN);
            cookieManager.flush();
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not remove the Discord session of the login page", ex);
        }
    }

    private static void completeLogin(Uri redirect) {
        Utils.runOnBackgroundThread(() -> {
            try {
                DiscordAuth.completeAuthorization(redirect);
                try {
                    Settings.DISCORD_RPC_USER_NAME.save(DiscordApi.fetchUserName(
                            Settings.DISCORD_RPC_ACCESS_TOKEN.get()));
                } catch (Exception ex) {
                    // Only the account summary shows the name.
                    Logger.printInfo(() -> "Could not fetch the Discord user name", ex);
                }
                Utils.runOnMainThread(() -> {
                    DiscordRpcPatch.onSettingsChanged();
                    String name = Settings.DISCORD_RPC_USER_NAME.get();
                    Utils.showToastShort(str("morphe_music_discord_rpc_account_summary_logged_in",
                            name.isEmpty() ? "Discord" : name));
                });
            } catch (Exception ex) {
                Logger.printInfo(() -> "Discord login failed", ex);
                Utils.runOnMainThread(() -> Utils.showToastLong(
                        str("morphe_music_discord_rpc_account_login_failed", ex.getMessage())));
            }
        });
    }

    /**
     * @return If the WebView may load the url. Links to other apps, such as the Discord app, are not opened.
     */
    private static boolean isWebLink(Uri uri) {
        String scheme = uri.getScheme();
        return "https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)
                || "about".equalsIgnoreCase(scheme) || "blob".equalsIgnoreCase(scheme)
                || "data".equalsIgnoreCase(scheme);
    }

    private class LoginWebViewClient extends WebViewClient {

        /**
         * The variant with the url is called on every Android version, and it is the one that the variant with
         * the request calls.
         */
        @Override
        @SuppressWarnings("deprecation")
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Uri uri = Uri.parse(url);
            if (DiscordApplication.isRedirect(uri)) {
                onRedirect(uri);
                return true;
            }
            if (isWebLink(uri)) return false;

            Logger.printInfo(() -> "Ignored a link of the Discord login page to " + uri.getScheme());
            return true;
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            // All WebViews of the app share the renderer, which Android can stop to free memory.
            // Without this, the app is closed. The login can be started again.
            Logger.printInfo(() -> "Discord login renderer is gone, crashed: " + detail.didCrash());
            dialog.dismiss();
            return true;
        }
    }
}
