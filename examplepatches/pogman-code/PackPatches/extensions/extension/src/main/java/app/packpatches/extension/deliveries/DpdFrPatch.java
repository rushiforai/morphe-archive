package app.packpatches.extension.deliveries;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * trace.dpd.fr is behind a Cloudflare challenge that only a browser passes,
 * so the page is loaded in a WebView shown to the user, and its HTML handed to the app's parser.
 */
@SuppressWarnings("unused")
public final class DpdFrPatch {
    private static final long TIMEOUT_SECONDS = 60;

    private DpdFrPatch() {
    }

    static boolean isTrackingPage(String html) {
        return html != null && html.contains("id=\"trace\"");
    }

    /**
     * Called from the app's update thread. Returns the tracking page, or null if there is no activity
     * (automatic update), the user cancelled, or the page did not load in time.
     */
    public static String page(Activity activity, String url) {
        if (activity == null || activity.isFinishing() || Looper.myLooper() == Looper.getMainLooper()) {
            return null;
        }
        AtomicReference<String> result = new AtomicReference<>();
        AtomicReference<AlertDialog> dialog = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);

        activity.runOnUiThread(() -> show(activity, url, result, dialog, done));
        try {
            done.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        activity.runOnUiThread(() -> {
            AlertDialog shown = dialog.get();
            if (shown != null && shown.isShowing()) shown.dismiss();
        });
        return result.get();
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    private static void show(Activity activity, String url, AtomicReference<String> result,
                             AtomicReference<AlertDialog> dialog, CountDownLatch done) {
        WebView webView = new WebView(activity);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void page(String html) {
                if (isTrackingPage(html)) {
                    result.set(html);
                    done.countDown();
                }
            }
        }, "PackPatches");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String loadedUrl) {
                view.evaluateJavascript("PackPatches.page(document.documentElement.outerHTML)", null);
            }
        });

        FrameLayout frame = new FrameLayout(activity);
        int height = activity.getResources().getDisplayMetrics().heightPixels * 6 / 10;
        frame.addView(webView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));

        AlertDialog shown = new AlertDialog.Builder(activity)
                .setTitle("DPD")
                .setView(frame)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        shown.setOnDismissListener(d -> {
            webView.destroy();
            done.countDown();
        });
        dialog.set(shown);
        shown.show();
        webView.loadUrl(url);
    }
}
