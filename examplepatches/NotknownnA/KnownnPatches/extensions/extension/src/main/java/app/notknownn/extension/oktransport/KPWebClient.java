package app.notknownn.extension.oktransport;

import android.graphics.Bitmap;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * WebViewClient installed by {@link KPHook#install}.
 *
 * <p>The app sets {@code consent_sdk.r(3, activity)} at MainActivity.smali:2546; for mode 3 every
 * callback falls through to {@code invoke-super}, so the original client is a no-op. This class
 * delegates {@code onPageStarted}/{@code onPageFinished} to that client when it could be captured
 * (API 26+) and always calls through to {@code super}, then injects the token and the bootstrap.</p>
 *
 * <p>Other callbacks are intentionally not overridden: they reach the same {@link WebViewClient}
 * defaults the original client used.</p>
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
