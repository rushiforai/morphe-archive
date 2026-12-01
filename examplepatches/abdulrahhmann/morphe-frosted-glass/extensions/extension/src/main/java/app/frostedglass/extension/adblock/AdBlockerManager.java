package app.frostedglass.extension.adblock;

import android.app.Activity;
import android.app.Application;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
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
import android.widget.AdapterView;

import java.io.ByteArrayInputStream;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime companion for Universal Ad Blocker:
 * 1. Collapses empty/stubbed ad SDK banner & native ad containers (GONE + 0x0) so no blank space remains.
 * 2. Wraps WebViewClient on WebViews (API 26+) to block ad/tracker network requests cleanly.
 */
public final class AdBlockerManager {

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final long SCAN_DEBOUNCE_MS = 300L;
    private static final int MAX_DEPTH = 16;

    private static final WeakHashMap<Activity, ActivityAdWatcher> WATCHERS = new WeakHashMap<>();
    private static final WeakHashMap<WebView, Boolean> WRAPPED_WEBVIEWS = new WeakHashMap<>();

    private AdBlockerManager() {
    }

    public static void install(Application application) {
        if (application == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }

        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                attach(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                attach(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                attach(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                try {
                    ActivityAdWatcher watcher = WATCHERS.remove(activity);
                    if (watcher != null) {
                        watcher.detach();
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void attach(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            View decor = window.getDecorView();
            if (decor == null) {
                return;
            }
            ActivityAdWatcher watcher = WATCHERS.get(activity);
            if (watcher == null) {
                watcher = new ActivityAdWatcher(activity, decor);
                WATCHERS.put(activity, watcher);
                watcher.attach();
            }
            scanViewTree(decor, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void scanViewTree(View view, int depth) {
        if (view == null || depth > MAX_DEPTH || view.getVisibility() == View.GONE) {
            return;
        }

        if (isAdView(view)) {
            collapseAdView(view);
            return;
        }

        if (view instanceof WebView) {
            interceptWebView((WebView) view);
            return;
        }

        if (view instanceof ViewGroup) {
            String className = view.getClass().getName();
            if (view instanceof AdapterView || className.endsWith("RecyclerView")) {
                return;
            }
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                scanViewTree(group.getChildAt(i), depth + 1);
            }
        }
    }

    private static boolean isAdView(View view) {
        String className = view.getClass().getName();
        String lowerClass = className.toLowerCase(Locale.US);

        // Known third-party Ad SDK view classes
        if (lowerClass.startsWith("com.google.android.gms.ads.")
                || lowerClass.startsWith("com.facebook.ads.")
                || lowerClass.startsWith("com.applovin.")
                || lowerClass.startsWith("com.ironsource.mediationsdk.")
                || lowerClass.startsWith("com.unity3d.services.banners.")
                || lowerClass.startsWith("com.vungle.ads.")
                || lowerClass.startsWith("com.bytedance.sdk.openadsdk.")
                || lowerClass.startsWith("com.startapp.sdk.ads.")
                || lowerClass.startsWith("com.chartboost.sdk.ads.")
                || lowerClass.startsWith("com.yandex.mobile.ads.")
                || lowerClass.startsWith("com.inmobi.ads.")
                || lowerClass.startsWith("com.mopub.mobileads.")) {
            return true;
        }

        // Exact simple class names commonly used by ad wrappers
        String simple = view.getClass().getSimpleName();
        if ("AdView".equals(simple)
                || "BaseAdView".equals(simple)
                || "AdManagerAdView".equals(simple)
                || "NativeAdView".equals(simple)
                || "UnifiedNativeAdView".equals(simple)
                || "MaxAdView".equals(simple)
                || "AppLovinAdView".equals(simple)
                || "IronSourceBannerLayout".equals(simple)
                || "BannerAdView".equals(simple)) {
            return true;
        }

        // Check Android resource ID entry name for explicit ad containers
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entry = view.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String lowerId = entry.toLowerCase(Locale.US);
                    if (lowerId.equals("ad_view")
                            || lowerId.equals("adview")
                            || lowerId.equals("ad_container")
                            || lowerId.equals("ads_container")
                            || lowerId.equals("ad_banner")
                            || lowerId.equals("banner_ad")
                            || lowerId.equals("ad_wrapper")
                            || lowerId.equals("ad_holder")
                            || lowerId.equals("ad_frame")
                            || lowerId.startsWith("admob_")
                            || lowerId.endsWith("_ad_banner")
                            || lowerId.endsWith("_ad_container")) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        return false;
    }

    private static void collapseAdView(View view) {
        try {
            view.setVisibility(View.GONE);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null && (lp.height != 0 || lp.width != 0)) {
                lp.height = 0;
                lp.width = 0;
                view.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void interceptWebView(WebView webView) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        try {
            // If the WebView itself loaded an ad domain directly, collapse it.
            String currentUrl = webView.getUrl();
            if (AdBlockerHosts.isAdUrl(currentUrl)) {
                webView.stopLoading();
                collapseAdView(webView);
                return;
            }

            if (Boolean.TRUE.equals(WRAPPED_WEBVIEWS.get(webView))) {
                return;
            }

            WebViewClient current = webView.getWebViewClient();
            if (current instanceof AdBlockingWebViewClient) {
                WRAPPED_WEBVIEWS.put(webView, Boolean.TRUE);
                return;
            }

            webView.setWebViewClient(new AdBlockingWebViewClient(current));
            WRAPPED_WEBVIEWS.put(webView, Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    private static WebResourceResponse emptyResponse() {
        return new WebResourceResponse(
                "text/plain",
                "utf-8",
                new ByteArrayInputStream(new byte[0])
        );
    }

    private static final class AdBlockingWebViewClient extends WebViewClient {
        private final WebViewClient delegate;

        AdBlockingWebViewClient(WebViewClient delegate) {
            this.delegate = delegate;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            if (request != null && AdBlockerHosts.isAdUrl(request.getUrl())) {
                return emptyResponse();
            }
            return delegate != null
                    ? delegate.shouldInterceptRequest(view, request)
                    : super.shouldInterceptRequest(view, request);
        }

        @SuppressWarnings("deprecation")
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
            if (AdBlockerHosts.isAdUrl(url)) {
                return emptyResponse();
            }
            return delegate != null
                    ? delegate.shouldInterceptRequest(view, url)
                    : super.shouldInterceptRequest(view, url);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (request != null && AdBlockerHosts.isAdUrl(request.getUrl())) {
                return true;
            }
            return delegate != null
                    ? delegate.shouldOverrideUrlLoading(view, request)
                    : super.shouldOverrideUrlLoading(view, request);
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            if (delegate != null) delegate.onPageStarted(view, url, favicon);
            else super.onPageStarted(view, url, favicon);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            if (delegate != null) delegate.onPageFinished(view, url);
            else super.onPageFinished(view, url);
        }

        @Override
        public void onLoadResource(WebView view, String url) {
            if (delegate != null) delegate.onLoadResource(view, url);
            else super.onLoadResource(view, url);
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            if (delegate != null) delegate.onPageCommitVisible(view, url);
            else super.onPageCommitVisible(view, url);
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (delegate != null) delegate.onReceivedError(view, request, error);
            else super.onReceivedError(view, request, error);
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
            if (delegate != null) delegate.onReceivedHttpError(view, request, errorResponse);
            else super.onReceivedHttpError(view, request, errorResponse);
        }

        @Override
        public void onFormResubmission(WebView view, Message dontResend, Message resend) {
            if (delegate != null) delegate.onFormResubmission(view, dontResend, resend);
            else super.onFormResubmission(view, dontResend, resend);
        }

        @Override
        public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
            if (delegate != null) delegate.doUpdateVisitedHistory(view, url, isReload);
            else super.doUpdateVisitedHistory(view, url, isReload);
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            if (delegate != null) delegate.onReceivedSslError(view, handler, error);
            else super.onReceivedSslError(view, handler, error);
        }

        @Override
        public void onReceivedClientCertRequest(WebView view, ClientCertRequest request) {
            if (delegate != null) delegate.onReceivedClientCertRequest(view, request);
            else super.onReceivedClientCertRequest(view, request);
        }

        @Override
        public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) {
            if (delegate != null) delegate.onReceivedHttpAuthRequest(view, handler, host, realm);
            else super.onReceivedHttpAuthRequest(view, handler, host, realm);
        }

        @Override
        public boolean shouldOverrideKeyEvent(WebView view, KeyEvent event) {
            return delegate != null
                    ? delegate.shouldOverrideKeyEvent(view, event)
                    : super.shouldOverrideKeyEvent(view, event);
        }

        @Override
        public void onUnhandledKeyEvent(WebView view, KeyEvent event) {
            if (delegate != null) delegate.onUnhandledKeyEvent(view, event);
            else super.onUnhandledKeyEvent(view, event);
        }

        @Override
        public void onScaleChanged(WebView view, float oldScale, float newScale) {
            if (delegate != null) delegate.onScaleChanged(view, oldScale, newScale);
            else super.onScaleChanged(view, oldScale, newScale);
        }

        @Override
        public void onReceivedLoginRequest(WebView view, String realm, String account, String args) {
            if (delegate != null) delegate.onReceivedLoginRequest(view, realm, account, args);
            else super.onReceivedLoginRequest(view, realm, account, args);
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            return delegate != null
                    ? delegate.onRenderProcessGone(view, detail)
                    : super.onRenderProcessGone(view, detail);
        }

        @Override
        public void onSafeBrowsingHit(WebView view, WebResourceRequest request, int threatType, SafeBrowsingResponse callback) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && delegate != null) {
                delegate.onSafeBrowsingHit(view, request, threatType, callback);
            } else {
                super.onSafeBrowsingHit(view, request, threatType, callback);
            }
        }
    }

    private static final class ActivityAdWatcher implements ViewTreeObserver.OnGlobalLayoutListener {
        private final Activity activity;
        private final View decor;
        private boolean scheduled;

        private final Runnable scanRunnable = new Runnable() {
            @Override
            public void run() {
                scheduled = false;
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                try {
                    scanViewTree(decor, 0);
                } catch (Throwable ignored) {
                }
            }
        };

        ActivityAdWatcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
        }

        void attach() {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.addOnGlobalLayoutListener(this);
            }
        }

        void detach() {
            decor.removeCallbacks(scanRunnable);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(this);
            }
        }

        @Override
        public void onGlobalLayout() {
            if (!scheduled) {
                scheduled = true;
                decor.postDelayed(scanRunnable, SCAN_DEBOUNCE_MS);
            }
        }
    }
}
