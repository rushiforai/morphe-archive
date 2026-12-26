package semicoloncolonel.mobilestream.extension.tubi;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.ValueCallback;
import android.webkit.WebView;

import java.lang.ref.WeakReference;

/**
 * Tubi Android TV: turns off the "How is your video quality?" survey that the
 * web app's live player shows during live channels.
 *
 * The web app (ott-androidtv.tubitv.com, in TubiWebView) draws once whether
 * this device is in the survey's sample (10% by default) and saves the result
 * in localStorage as tubi_quality_toast_sampling_result, with an expiry time
 * in tubi_quality_toast_sampling_result_expire_time. A saved result is used
 * as is, and the expiry is checked only when the expiry key exists. Saving
 * "false" with no expiry keeps this device out of the sample, so the survey
 * timer is never armed.
 *
 * The script runs only on Tubi's own page (localStorage is per site), and it
 * is retried every few seconds until the page has loaded and the value is in
 * place.
 */
@SuppressWarnings("unused")
public final class TubiQualitySurvey {
    private static final String TAG = "MSP-TUBI-SURVEY";
    private static final long RETRY_MS = 4_000L;
    private static final int MAX_TRIES = 150; // about 10 minutes

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final String SCRIPT = ""
            + "(function(){"
            + "try{"
            + "var h=location.hostname||'';"
            + "if(h!=='tubitv.com'&&!/\\.tubitv\\.com$/.test(h))return 'waiting';"
            + "var k='tubi_quality_toast_sampling_result',s=window.localStorage;"
            + "if(s.getItem(k)==='false'&&s.getItem(k+'_expire_time')===null)return 'done';"
            + "s.setItem(k,'false');"
            + "s.removeItem(k+'_expire_time');"
            + "return 'done';"
            + "}catch(e){return 'error: '+e;}"
            + "})()";

    // Named classes, not lambdas: see the -repackageclasses note in
    // proguard-rules.pro.
    private static final class Attempt implements Runnable, ValueCallback<String> {
        private final WeakReference<WebView> viewRef;
        private int tries;

        Attempt(WebView view) {
            viewRef = new WeakReference<>(view);
        }

        @Override
        public void run() {
            WebView view = viewRef.get();
            if (view == null) return;
            tries++;
            try {
                if (view.isAttachedToWindow()) {
                    view.evaluateJavascript(SCRIPT, this);
                    return; // onReceiveValue schedules a retry if needed
                }
            } catch (Throwable t) {
                Log.w(TAG, "survey script failed: " + t);
            }
            retry();
        }

        @Override
        public void onReceiveValue(String value) {
            if (value != null && value.contains("done")) {
                Log.i(TAG, "video quality survey turned off");
                return;
            }
            retry();
        }

        private void retry() {
            if (tries < MAX_TRIES) MAIN.postDelayed(this, RETRY_MS);
        }
    }

    private TubiQualitySurvey() {
    }

    /** Called from each TubiWebView constructor, right after WebView's own. */
    public static void attach(WebView view) {
        if (view == null) return;
        MAIN.postDelayed(new Attempt(view), RETRY_MS);
    }
}
