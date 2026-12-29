package app.notknownn.extension.oktransport;

import android.graphics.Bitmap;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * WebViewClient installed by {@link KPHook#install}.
 *
 * <p>1.51 installed a no-op client ({@code consent_sdk.r(3, activity)}); 1.53 installs a real
 * client ({@code LP4/v} variant 0) whose {@code shouldOverrideUrlLoading} handles external
 * http(s), mailto:, tel:, sms:, geo: and social-app links. This class delegates both
 * {@code shouldOverrideUrlLoading} overloads (plus page callbacks) to the captured original when
 * available, always calls through to {@code super}, then injects the token and the bootstrap.</p>
 */
public final class KPWebClient extends WebViewClient {

    private final WebViewClient delegate;

    public KPWebClient(WebViewClient delegate) {
        this.delegate = delegate;
    }

    WebViewClient delegate() {
        return delegate;
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        if (delegate != null) {
            try {
                delegate.onPageStarted(view, url, favicon);
            } catch (Throwable t) {
                Log.e(KPConstants.TAG, "delegate.onPageStarted failed", t);
            }
        }
        super.onPageStarted(view, url, favicon);
        inject(view, url);
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        if (delegate != null) {
            try {
                delegate.onPageFinished(view, url);
            } catch (Throwable t) {
                Log.e(KPConstants.TAG, "delegate.onPageFinished failed", t);
            }
        }
        super.onPageFinished(view, url);
        inject(view, url);
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        if (delegate != null) {
            try {
                return delegate.shouldOverrideUrlLoading(view, request);
            } catch (Throwable t) {
                Log.e(KPConstants.TAG, "delegate.shouldOverrideUrlLoading failed", t);
            }
        }
        return super.shouldOverrideUrlLoading(view, request);
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        if (delegate != null) {
            try {
                return delegate.shouldOverrideUrlLoading(view, url);
            } catch (Throwable t) {
                Log.e(KPConstants.TAG, "delegate.shouldOverrideUrlLoading failed", t);
            }
        }
        return super.shouldOverrideUrlLoading(view, url);
    }

    private void inject(WebView view, String url) {
        KPHook.setCurrentUrl(url);
        KPHook.injectToken(view);
        try {
            view.evaluateJavascript(KPJs.BOOTSTRAP_JS, null);
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "Could not inject the KnownnPatches bootstrap", t);
        }
    }
}
