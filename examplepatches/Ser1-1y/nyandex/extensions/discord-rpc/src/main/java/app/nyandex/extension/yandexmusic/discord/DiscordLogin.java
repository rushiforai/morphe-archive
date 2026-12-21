/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 *
 * Discord status. The OAuth2 login, the Discord app connection and the presence rules are adapted
 * from Morphe (https://github.com/MorpheApp/morphe-patches, GPL-3.0); see NOTICE.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Discord's official OAuth2 authorization page, in a full-screen dialog over the Nyandex settings.
 * No new activity: root-mount installs keep the stock manifest, so the page lives in a dialog and
 * the redirect is caught in {@code shouldOverrideUrlLoading} and never loaded.
 *
 * <p>After the redirect the page is replaced with an empty one before anything else (its scripts
 * stop), the WebView is destroyed, and only then are Discord's cookies and storage removed. The
 * code is exchanged off the main thread; the tokens go to the Keystore-encrypted store.
 */
final class DiscordLogin {
    private static final String TAG = "NyandexDiscord";
    /** Discord, its CDN and its captcha: the cookies and storage the login page may leave. */
    private static final String[] WEB_ORIGINS = {
            "https://discord.com", "https://www.discord.com", "https://hcaptcha.com",
            "https://newassets.hcaptcha.com", "https://api.hcaptcha.com",
    };
    private static final long CLEAR_DELAY_MS = 1_000;

    private DiscordLogin() {
    }

    @SuppressLint("SetJavaScriptEnabled")
    static void show(final Activity activity, final Runnable onDone) {
        final Handler main = new Handler(Looper.getMainLooper());
        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        final boolean[] finished = {false};
        final boolean[] stored = {false};
        /** The code is being exchanged; a cancel now must undo the login it brings. */
        final boolean[] exchanging = {false};
        final boolean[] cancelled = {false};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 8), dp(activity, 8));
        TextView title = new TextView(activity);
        title.setText(text("Log in to Discord", "Вход в Discord"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new TextView(activity);
        close.setText(text("Cancel", "Отмена"));
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        close.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        close.setOnClickListener(view -> dialog.dismiss());
        bar.addView(close);
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout frame = new FrameLayout(activity);
        final WebView web = new WebView(activity);
        final ProgressBar progress = new ProgressBar(activity);
        progress.setVisibility(View.GONE);
        frame.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        frame.addView(progress, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        root.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setSaveFormData(false);
        settings.setSupportMultipleWindows(false);

        final Runnable[] onRedirect = new Runnable[1];
        final String[] redirectUrl = new String[1];
        onRedirect[0] = () -> {
            if (finished[0]) return;
            finished[0] = true;
            // The authorization page stops before anything else happens.
            unload(web);
            web.setVisibility(View.INVISIBLE);
            progress.setVisibility(View.VISIBLE);
            final String url = redirectUrl[0];
            exchanging[0] = true;
            Thread thread = new Thread(() -> {
                String failure = DiscordAuth.completeAuthorization(activity.getApplicationContext(), url);
                if (failure != null) Log.w(TAG, "Discord login failed: " + failure);
                final boolean success = failure == null;
                final boolean declined = "access_denied".equals(failure);
                main.post(() -> {
                    exchanging[0] = false;
                    if (cancelled[0]) {
                        // The user cancelled while the code was exchanged: no login after a cancel.
                        if (success) DiscordAuth.logOut(activity.getApplicationContext());
                        return;
                    }
                    stored[0] = success;
                    if (success) DiscordRpc.loggedIn();
                    dialog.dismiss();
                    if (!success && !declined) {
                        Toast.makeText(activity, text("Discord login failed", "Не удалось войти в Discord"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }, "NyandexDiscordLogin");
            thread.setDaemon(true);
            thread.start();
        };

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return intercept(request.getUrl() == null ? null : request.getUrl().toString(),
                        request.isForMainFrame());
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                // A server redirect straight to the callback, in case it was not offered above.
                if (DiscordCore.isRedirect(url)) {
                    view.stopLoading();
                    intercept(url, true);
                }
            }

            private boolean intercept(String url, boolean mainFrame) {
                if (DiscordCore.isRedirect(url)) {
                    redirectUrl[0] = url;
                    main.post(onRedirect[0]);
                    return true;
                }
                // Stay on Discord: links elsewhere (help pages, app stores) do not open. Frames,
                // such as the captcha, load as the page wants.
                return mainFrame && !isDiscord(url == null ? null : Uri.parse(url));
            }
        });

        dialog.setOnDismissListener(d -> {
            finished[0] = true;
            if (exchanging[0]) cancelled[0] = true;
            if (!stored[0]) DiscordAuth.cancelAuthorization();
            try {
                // Only this WebView's history; clearCache and clearFormData would hit every
                // WebView of the app.
                unload(web);
                web.clearHistory();
                if (web.getParent() instanceof ViewGroup) ((ViewGroup) web.getParent()).removeView(web);
                web.removeAllViews();
                web.destroy();
            } catch (Throwable ignored) {
            }
            // Discord's cookies and storage go only once the page is gone.
            main.postDelayed(DiscordLogin::clearWebData, CLEAR_DELAY_MS);
            if (onDone != null) onDone.run();
        });

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.show();
        // Start from a clean state: no session left over from an earlier attempt.
        clearWebData();
        web.loadUrl(DiscordAuth.startAuthorization());
    }

    /** Stop the page and replace it with an empty one, which ends its scripts; nothing loads after. */
    private static void unload(WebView web) {
        web.stopLoading();
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
        });
        web.loadUrl("about:blank");
    }

    /** discord.com and its subdomains, over https. */
    static boolean isDiscord(Uri uri) {
        if (uri == null || !"https".equals(uri.getScheme()) || uri.getHost() == null) return false;
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return host.equals("discord.com") || host.endsWith(".discord.com");
    }

    /**
     * Remove Discord's (and its captcha's) cookies and web storage from the app's WebView. Only
     * these origins: the app's own web pages keep theirs.
     */
    static void clearWebData() {
        try {
            CookieManager cookies = CookieManager.getInstance();
            for (String origin : WEB_ORIGINS) {
                String header = cookies.getCookie(origin);
                if (header != null) {
                    String host = Uri.parse(origin).getHost();
                    String domain = host.startsWith("www.") ? host.substring(4) : host;
                    for (String part : header.split(";")) {
                        int equals = part.indexOf('=');
                        String name = (equals >= 0 ? part.substring(0, equals) : part).trim();
                        if (name.isEmpty()) continue;
                        String expired = name + "=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/; Secure";
                        cookies.setCookie(origin, expired);
                        cookies.setCookie(origin, expired + "; Domain=." + domain);
                    }
                }
                WebStorage.getInstance().deleteOrigin(origin);
            }
            cookies.flush();
        } catch (Throwable throwable) {
            Log.w(TAG, "Cannot clear Discord web data: " + throwable.getClass().getSimpleName());
        }
    }

    private static int dp(Activity activity, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics());
    }

    static String text(String english, String russian) {
        return "ru".equals(Locale.getDefault().getLanguage()) ? russian : english;
    }
}
