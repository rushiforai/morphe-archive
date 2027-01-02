/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.claude;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.webkit.UserAgentMetadata;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Signs in to Claude through the claude.ai website inside an in-app WebView.
 *
 * <p>The native "Continue with Google" and email sign-in paths call the
 * mobile auth endpoints, which require Play Integrity app recognition tied to
 * Anthropic's signing certificate; a re-signed build gets HTTP 400
 * {@code missing_client_attestation}. The website login does not use those
 * endpoints. Once the web page has set the {@code sessionKey} cookie, this
 * screen stores it as the app's account session (see
 * {@link ClaudeWebSession}) and restarts Claude into the signed-in state.</p>
 */
public final class ClaudeWebLoginActivity extends Activity {
    private static final String TAG = "ClaudeWebLogin";
    private static final String LOGIN_URL = "https://claude.ai/login";
    private static final String BOOTSTRAP_URL =
            "https://claude.ai/api/bootstrap?growthbook_format=sdk&include_system_prompts=false";
    private static final String COOKIE_URL = "https://claude.ai/";
    private static final long COOKIE_POLL_MS = 1_000L;
    private static final int COLOR_BACKGROUND = 0xFFFAF9F5;
    private static final int COLOR_TEXT_PRIMARY = 0xFF1F1E1D;
    private static final int COLOR_TEXT_SECONDARY = 0xFF6B6965;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private WebView webView;
    private FrameLayout root;
    private View progressOverlay;
    private TextView progressText;
    private boolean finishingLogin;
    private boolean destroyed;
    private String attemptedSessionKey;
    private ClaudeWebUserAgent browserIdentity;

    private final Runnable cookiePoll = new Runnable() {
        @Override
        public void run() {
            if (destroyed) {
                return;
            }
            if (!finishingLogin) {
                checkSessionCookie();
            }
            handler.postDelayed(this, COOKIE_POLL_MS);
        }
    };

    /**
     * Starts the web sign-in screen. Injected at the start of Claude's Google
     * and email sign-in entry points.
     */
    public static void start(Context context) {
        if (context == null) {
            return;
        }
        Intent intent = new Intent(context, ClaudeWebLoginActivity.class);
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        browserIdentity = ClaudeWebUserAgent.fromDefaultUserAgent(
                WebSettings.getDefaultUserAgent(this));
        buildContent();
        configureWebView();
        cookieManager.setAcceptThirdPartyCookies(webView, true);
        seedWebViewCookieIfMissing(cookieManager);
        webView.loadUrl(LOGIN_URL);
        handler.postDelayed(cookiePoll, COOKIE_POLL_MS);
    }

    /**
     * When the WebView has lost its claude.ai session (for example its cookie
     * store was cleared) but the app still holds a session cookie, hand that
     * cookie to the page so it opens signed in and the poll below can restore
     * the app session. An existing WebView cookie is never overwritten.
     */
    private void seedWebViewCookieIfMissing(CookieManager cookieManager) {
        if (cookieManager == null) {
            return;
        }
        Map<String, String> existing =
                ClaudeWebSession.parseCookieHeader(cookieManager.getCookie(COOKIE_URL));
        if (existing.containsKey(ClaudeWebSession.SESSION_COOKIE)) {
            return;
        }
        ClaudeWebSession.StoredSession stored = ClaudeWebSession.readStoredSession(this);
        if (stored.sessionKey == null) {
            return;
        }
        cookieManager.setCookie(COOKIE_URL,
                ClaudeWebSession.SESSION_COOKIE + "=" + stored.sessionKey
                        + "; Domain=claude.ai; Path=/; Secure; HttpOnly; SameSite=Lax");
        if (stored.lastActiveOrganizationId != null) {
            cookieManager.setCookie(COOKIE_URL,
                    ClaudeWebSession.LAST_ORG_COOKIE + "=" + stored.lastActiveOrganizationId
                            + "; Domain=claude.ai; Path=/; Secure; SameSite=Lax");
        }
        cookieManager.flush();
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        handler.removeCallbacksAndMessages(null);
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private void buildContent() {
        root = new FrameLayout(this);
        root.setBackgroundColor(COLOR_BACKGROUND);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        column.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Thin status line under the page, so a sign-in error stays visible.
        TextView hint = new TextView(this);
        hint.setText("Use your Claude account (Google or email). The web session is saved for the app.");
        hint.setTextColor(COLOR_TEXT_SECONDARY);
        hint.setTextSize(12f);
        hint.setPadding(dp(16), dp(8), dp(16), dp(12));
        column.addView(hint, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        progressOverlay = buildProgressOverlay();
        root.addView(progressOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        progressOverlay.setVisibility(View.GONE);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            int left;
            int right;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
                top = Math.max(bars.top, cutout.top);
                bottom = Math.max(bars.bottom, cutout.bottom);
                left = Math.max(bars.left, cutout.left);
                right = Math.max(bars.right, cutout.right);
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });

        setContentView(root);
        root.requestApplyInsets();
    }

    private View buildProgressOverlay() {
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xCCFAF9F5);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);

        ProgressBar spinner = new ProgressBar(this);
        box.addView(spinner);

        progressText = new TextView(this);
        progressText.setText("Completing sign-in…");
        progressText.setTextColor(COLOR_TEXT_PRIMARY);
        progressText.setTextSize(15f);
        progressText.setGravity(Gravity.CENTER);
        progressText.setPadding(dp(24), dp(12), dp(24), dp(24));
        box.addView(progressText);

        overlay.addView(box, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        return overlay;
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setUserAgentString(browserIdentity.userAgent);
        applyBrowserUserAgentMetadata(settings);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                checkSessionCookie();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
    }

    /**
     * Google refuses OAuth inside embedded WebViews when the identity still
     * carries the WebView markers: {@code ; wv} / {@code Version/x} in the
     * user agent, or an {@code Android WebView} brand and blank model/platform
     * version in the user-agent client hints ({@code Sec-CH-UA*}). The user
     * agent is replaced in {@link #configureWebView()}; this method overrides
     * the matching client-hint metadata so both describe Chrome for Android.
     */
    private void applyBrowserUserAgentMetadata(WebSettings settings) {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) {
            Log.w(TAG, "WebView does not support user-agent client hint overrides");
            return;
        }
        try {
            List<UserAgentMetadata.BrandVersion> brands = new ArrayList<>();
            brands.add(brandVersion(
                    ClaudeWebUserAgent.GREASE_BRAND,
                    ClaudeWebUserAgent.GREASE_MAJOR_VERSION,
                    ClaudeWebUserAgent.GREASE_FULL_VERSION));
            brands.add(brandVersion(
                    "Google Chrome", browserIdentity.majorVersion, browserIdentity.fullVersion));
            brands.add(brandVersion(
                    "Chromium", browserIdentity.majorVersion, browserIdentity.fullVersion));
            UserAgentMetadata.Builder metadata = new UserAgentMetadata.Builder()
                    .setBrandVersionList(brands)
                    .setFullVersion(browserIdentity.fullVersion)
                    .setMobile(true)
                    .setPlatform("Android")
                    .setArchitecture("")
                    .setBitness(UserAgentMetadata.BITNESS_DEFAULT)
                    .setWow64(false);
            String platformVersion = ClaudeWebUserAgent.platformVersion(Build.VERSION.RELEASE);
            if (!platformVersion.isEmpty()) {
                metadata.setPlatformVersion(platformVersion);
            }
            if (Build.MODEL != null && !Build.MODEL.isEmpty()) {
                metadata.setModel(Build.MODEL);
            }
            WebSettingsCompat.setUserAgentMetadata(settings, metadata.build());
        } catch (Throwable error) {
            Log.w(TAG, "Could not override the WebView user-agent client hints", error);
        }
    }

    private static UserAgentMetadata.BrandVersion brandVersion(
            String brand, String majorVersion, String fullVersion) {
        return new UserAgentMetadata.BrandVersion.Builder()
                .setBrand(brand)
                .setMajorVersion(majorVersion)
                .setFullVersion(fullVersion)
                .build();
    }

    /** Keeps claude.ai and Google pages in the WebView; other schemes leave the app. */
    private boolean handleUrl(Uri uri) {
        if (uri == null) {
            return false;
        }
        String scheme = uri.getScheme();
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
            return false;
        }
        try {
            Intent external = new Intent(Intent.ACTION_VIEW, uri);
            external.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(external);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Nothing handles this scheme; keep the WebView where it is.
        }
        return true;
    }

    private void checkSessionCookie() {
        if (finishingLogin || destroyed) {
            return;
        }
        String header = CookieManager.getInstance().getCookie(COOKIE_URL);
        Map<String, String> cookies = ClaudeWebSession.parseCookieHeader(header);
        String sessionKey = cookies.get(ClaudeWebSession.SESSION_COOKIE);
        if (sessionKey == null || sessionKey.isEmpty()) {
            return;
        }
        if (sessionKey.equals(attemptedSessionKey)) {
            return;
        }
        finishingLogin = true;
        attemptedSessionKey = sessionKey;
        String lastActiveOrg = cookies.get(ClaudeWebSession.LAST_ORG_COOKIE);
        String cookieHeader = buildBootstrapCookie(cookies);
        showProgress("Completing sign-in…");
        new Thread(() -> completeSignIn(cookieHeader, sessionKey, lastActiveOrg),
                "claude-web-signin").start();
    }

    private String buildBootstrapCookie(Map<String, String> cookies) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : cookies.entrySet()) {
            if (builder.length() > 0) {
                builder.append("; ");
            }
            builder.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return builder.toString();
    }

    private static final class BootstrapResponse {
        final String body;
        final List<String> setCookies;

        BootstrapResponse(String body, List<String> setCookies) {
            this.body = body;
            this.setCookies = setCookies;
        }
    }

    private void completeSignIn(String cookieHeader, String sessionKey, String lastActiveOrg) {
        try {
            BootstrapResponse response = httpGetBootstrap(cookieHeader);
            ClaudeWebSession.SetCookieResult rotated =
                    ClaudeWebSession.parseSetCookieValues(response.setCookies);
            String rotatedSessionKey = rotated.values.get(ClaudeWebSession.SESSION_COOKIE);
            String rotatedLastOrg = rotated.values.get(ClaudeWebSession.LAST_ORG_COOKIE);
            if (rotatedSessionKey == null && rotated.isDeleted(ClaudeWebSession.SESSION_COOKIE)) {
                // The bootstrap answer ended the session; keep the polled key
                // from being saved again and let the page sign in afresh.
                runOnUiThread(this::onSessionEndedDuringSignIn);
                return;
            }
            // A rotation in the bootstrap answer supersedes the polled cookies;
            // restarting with the superseded key would sign the app out again.
            String effectiveSessionKey = rotatedSessionKey != null && !rotatedSessionKey.isEmpty()
                    ? rotatedSessionKey
                    : sessionKey;
            String effectiveLastOrg = rotatedLastOrg != null && !rotatedLastOrg.isEmpty()
                    ? rotatedLastOrg
                    : lastActiveOrg;
            ClaudeWebSession.Account account =
                    ClaudeWebSession.parseBootstrap(response.body, effectiveLastOrg);
            if (account == null) {
                runOnUiThread(() -> onSignInIncomplete(
                        "Sign-in is not finished yet. Complete it on the page."));
                return;
            }
            ClaudeWebSession.saveSession(
                    getApplicationContext(), account, effectiveSessionKey, effectiveLastOrg);
            runOnUiThread(() -> onSignInCompleted(account, effectiveSessionKey, effectiveLastOrg));
        } catch (Throwable error) {
            Log.w(TAG, "Web sign-in failed", error);
            String message = error.getMessage();
            if (message == null || message.isEmpty()) {
                message = error.getClass().getSimpleName();
            }
            String finalMessage = message;
            runOnUiThread(() -> onSignInIncomplete("Sign-in failed: " + finalMessage));
        }
    }

    private BootstrapResponse httpGetBootstrap(String cookieHeader) throws IOException {
        URL url = new URL(BOOTSTRAP_URL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(20_000);
            connection.setReadTimeout(20_000);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", browserIdentity.userAgent);
            connection.setRequestProperty("Cookie", cookieHeader);
            int status = connection.getResponseCode();
            if (status != 200) {
                throw new IOException("Claude returned HTTP " + status);
            }
            String body;
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int read;
                while ((read = input.read(chunk)) != -1) {
                    buffer.write(chunk, 0, read);
                }
                body = buffer.toString(StandardCharsets.UTF_8.name());
            }
            List<String> setCookies = new ArrayList<>();
            Map<String, List<String>> headers = connection.getHeaderFields();
            if (headers != null) {
                for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                    if (entry.getKey() != null && entry.getKey().equalsIgnoreCase("Set-Cookie")
                            && entry.getValue() != null) {
                        setCookies.addAll(entry.getValue());
                    }
                }
            }
            return new BootstrapResponse(body, setCookies);
        } finally {
            connection.disconnect();
        }
    }

    private void showProgress(String text) {
        progressText.setText(text);
        progressOverlay.setVisibility(View.VISIBLE);
    }

    private void hideProgress() {
        progressOverlay.setVisibility(View.GONE);
    }

    private void onSignInCompleted(
            ClaudeWebSession.Account account, String sessionKey, String lastActiveOrg) {
        applyWebViewSessionCookies(sessionKey, lastActiveOrg);
        String label = account.email != null && !account.email.isEmpty()
                ? "Signed in as " + account.email + ". Reopening Claude…"
                : "Signed in. Reopening Claude…";
        showProgress(label);
        handler.postDelayed(this::relaunchIntoClaude, 500L);
    }

    /** Keeps the WebView's cookies in step with the session saved for the app. */
    private void applyWebViewSessionCookies(String sessionKey, String lastActiveOrg) {
        try {
            CookieManager cookieManager = CookieManager.getInstance();
            if (sessionKey != null && !sessionKey.isEmpty()) {
                cookieManager.setCookie(COOKIE_URL,
                        ClaudeWebSession.SESSION_COOKIE + "=" + sessionKey
                                + "; Domain=claude.ai; Path=/; Secure; HttpOnly; SameSite=Lax");
            }
            if (lastActiveOrg != null && !lastActiveOrg.isEmpty()) {
                cookieManager.setCookie(COOKIE_URL,
                        ClaudeWebSession.LAST_ORG_COOKIE + "=" + lastActiveOrg
                                + "; Domain=claude.ai; Path=/; Secure; SameSite=Lax");
            }
            cookieManager.flush();
        } catch (Throwable error) {
            Log.w(TAG, "Could not update WebView cookies after sign-in", error);
        }
    }

    private void onSessionEndedDuringSignIn() {
        hideProgress();
        try {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setCookie(COOKIE_URL,
                    ClaudeWebSession.SESSION_COOKIE
                            + "=; Domain=claude.ai; Path=/; Secure; Max-Age=0");
            cookieManager.flush();
        } catch (Throwable error) {
            Log.w(TAG, "Could not clear the ended WebView session cookie", error);
        }
        attemptedSessionKey = null;
        finishingLogin = false;
        Toast.makeText(this, "The web session ended. Sign in again on the page.",
                Toast.LENGTH_LONG).show();
    }

    private void onSignInIncomplete(String message) {
        hideProgress();
        attemptedSessionKey = null;
        finishingLogin = false;
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    /**
     * Relaunches the main screen in a fresh task so the app re-reads the
     * account and cookie preferences that were just written, then ends this
     * process so no pre-sign-in state survives.
     */
    private void relaunchIntoClaude() {
        if (destroyed) {
            return;
        }
        Intent launch = new Intent();
        launch.setClassName(getPackageName(), "com.anthropic.claude.mainactivity.MainActivity");
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            PendingIntent pending = PendingIntent.getActivity(
                    this, 0, launch, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT);
            if (alarmManager != null) {
                alarmManager.set(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        SystemClock.elapsedRealtime() + 700L,
                        pending);
            } else {
                startActivity(launch);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not schedule Claude relaunch", error);
            try {
                startActivity(launch);
            } catch (Throwable ignored) {
                // The user can open Claude again from the launcher.
            }
        }
        finishAndRemoveTask();
        Process.killProcess(Process.myPid());
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
