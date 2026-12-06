/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.oauth;

import android.annotation.SuppressLint;
import android.webkit.WebSettings;
import android.webkit.WebView;

import java.util.Map;

public class ModifyWebViewPatch {
    private static final String LOGIN_PATH = "reddit.com/login";
    private static final String AUTHORIZE_PATH = "reddit.com/api/v1/authorize";
    private static final String CONSENT_JS = """
            (function () {
              document.addEventListener('DOMContentLoaded', function () {
                var button = document.querySelector(
                  '#data-protection-consent-dialog > rpl-modal-card > button.button-secondary');
                if (button) button.click();
              });
            })();
            """;

    @SuppressLint("SetJavaScriptEnabled")
    public static void loadUrl(WebView webView, String url, Map<String, String> additionalHeaders) {
        if (!url.contains(LOGIN_PATH) && !url.contains(AUTHORIZE_PATH)) {
            webView.loadUrl(url, additionalHeaders);
            return;
        }

        WebSettings webSettings = webView.getSettings();
        String userAgent = webSettings.getUserAgentString();
        if (userAgent != null) webSettings.setUserAgentString(userAgent.replace("; wv", ""));
        webSettings.setJavaScriptEnabled(true);
        webView.loadUrl(url, additionalHeaders);
        webView.evaluateJavascript(CONSENT_JS, null);
    }

    public static void loadUrl(WebView webView, String url) {
        loadUrl(webView, url, Map.of());
    }
}
