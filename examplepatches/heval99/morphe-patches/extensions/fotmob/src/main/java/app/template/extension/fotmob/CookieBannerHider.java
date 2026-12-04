package app.template.extension.fotmob;

import android.annotation.TargetApi;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.webkit.ClientCertRequest;
import android.webkit.HttpAuthHandler;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.SafeBrowsingResponse;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide cookie banners" for FotMob: a Patch settings switch (fotmob.hide_cookie_banners). The patch
 * calls [install] on the article WebView of HtmlWrapperActivity right after FotMob set its own
 * client. While the switch is on, the client FotMob set is wrapped: every callback still goes to it,
 * and once a page becomes visible and again when it finished loading the CookieBanners script runs
 * in it. Cosmetic only, nothing is blocked (see CookieBanners). With the switch off FotMob's client
 * stays as it is. A change applies to the next article opened.
 */
@SuppressWarnings("unused")
public final class CookieBannerHider {
    static final String FEATURE = "fotmob.hide_cookie_banners";

    private static volatile String script;

    private CookieBannerHider() {
    }

    /** Whether the switch is on (stock when the settings engine answers off or fails). */
    static boolean isEnabled() {
        try {
            return HevalSettings.isEnabled(FEATURE);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Wraps the client already set on [webView] while the switch is on. Calling it twice is a no-op. */
    public static void install(WebView webView) {
        try {
            if (webView == null || !isEnabled()) return;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return; // FotMob's minSdk is 32.
            WebViewClient existing = webView.getWebViewClient();
            if (existing instanceof Client) return;
            webView.setWebViewClient(new Client(existing));
        } catch (Throwable failure) {
            Log.w("Morphe-FotMob", "cookie banner hiding not installed: " + failure.getClass().getName());
        }
    }

    static void inject(WebView view) {
        try {
            if (view == null) return;
            String js = script;
            if (js == null) {
                js = CookieBanners.script();
                script = js;
            }
            view.evaluateJavascript(js, null);
        } catch (Throwable ignored) {
            // The page stays as it is.
        }
    }

    /**
     * Forwards every WebViewClient callback to [base] (FotMob's client, or a plain WebViewClient
     * when there was none, which matches the framework defaults) and runs the page script after
     * onPageCommitVisible and onPageFinished. The framework only invokes callbacks that exist on its
     * API level, and each forward calls that same method on [base].
     */
    @TargetApi(Build.VERSION_CODES.O_MR1)
    @SuppressWarnings("deprecation")
    static final class Client extends WebViewClient {

        final WebViewClient base;

        Client(WebViewClient base) {
            this.base = base != null ? base : new WebViewClient();
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            base.onPageCommitVisible(view, url);
            inject(view);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            base.onPageFinished(view, url);
            inject(view);
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            return base.shouldInterceptRequest(view, request);
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
            return base.shouldInterceptRequest(view, url);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return base.shouldOverrideUrlLoading(view, url);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return base.shouldOverrideUrlLoading(view, request);
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            base.onPageStarted(view, url, favicon);
        }

        @Override
        public void onLoadResource(WebView view, String url) {
            base.onLoadResource(view, url);
        }

        @Override
        public void onTooManyRedirects(WebView view, Message cancelMsg, Message continueMsg) {
            base.onTooManyRedirects(view, cancelMsg, continueMsg);
        }

        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            base.onReceivedError(view, errorCode, description, failingUrl);
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            base.onReceivedError(view, request, error);
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
            base.onReceivedHttpError(view, request, errorResponse);
        }

        @Override
        public void onFormResubmission(WebView view, Message dontResend, Message resend) {
            base.onFormResubmission(view, dontResend, resend);
        }

        @Override
        public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
            base.doUpdateVisitedHistory(view, url, isReload);
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            base.onReceivedSslError(view, handler, error);
        }

        @Override
        public void onReceivedClientCertRequest(WebView view, ClientCertRequest request) {
            base.onReceivedClientCertRequest(view, request);
        }

        @Override
        public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) {
            base.onReceivedHttpAuthRequest(view, handler, host, realm);
        }

        @Override
        public boolean shouldOverrideKeyEvent(WebView view, KeyEvent event) {
            return base.shouldOverrideKeyEvent(view, event);
        }

        @Override
        public void onUnhandledKeyEvent(WebView view, KeyEvent event) {
            base.onUnhandledKeyEvent(view, event);
        }

        @Override
        public void onScaleChanged(WebView view, float oldScale, float newScale) {
            base.onScaleChanged(view, oldScale, newScale);
        }

        @Override
        public void onReceivedLoginRequest(WebView view, String realm, String account, String args) {
            base.onReceivedLoginRequest(view, realm, account, args);
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            return base.onRenderProcessGone(view, detail);
        }

        @Override
        public void onSafeBrowsingHit(WebView view, WebResourceRequest request, int threatType,
                                      SafeBrowsingResponse callback) {
            base.onSafeBrowsingHit(view, request, threatType, callback);
        }
    }
}
