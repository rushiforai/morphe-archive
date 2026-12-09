package app.notknownn.extension.oktransport;

import android.app.Activity;
import android.util.Log;
import android.webkit.JavascriptInterface;

/**
 * The JavaScript-visible bridge, exposed as {@code window.knownnpatches}.
 *
 * <p>Methods run on the WebView JavaBridge thread. They only read volatile state, then post the SAF
 * launch to the Activity's UI thread. Every method requires the per-session token as its first
 * argument because {@code addJavascriptInterface} exposes the object to all frames.</p>
 */
public final class KPBridge {

    private final String token;

    KPBridge(String token) {
        this.token = token;
    }

    /**
     * Export: the page hands over the JSON payload and the native side opens
     * {@code ACTION_CREATE_DOCUMENT}. The payload is remembered under the token so the activity
     * result can complete the write.
     */
    @JavascriptInterface
    public void saveJson(String token, String json) {
        try {
            if (token == null || !token.equals(this.token)) {
                return;
            }
            if (json == null || json.length() > KPConstants.MAX_JSON_CHARS) {
                return;
            }
            if (!KPHook.sameOrigin()) {
                return;
            }
            final Activity activity = KPHook.activityOrNull();
            if (activity == null) {
                return;
            }
            KPHook.setPendingExport(token, json);
            KPHook.runOnUi(activity, new Runnable() {
                @Override
                public void run() {
                    KPBackup.startCreate(activity);
                }
            });
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "saveJson failed", t);
        }
    }

    /**
     * Import: opens {@code ACTION_OPEN_DOCUMENT}. The selected file is read natively and handed to
     * {@code window.__kpImport(json)}.
     */
    @JavascriptInterface
    public void pickJson(String token) {
        try {
            if (token == null || !token.equals(this.token)) {
                return;
            }
            if (!KPHook.sameOrigin()) {
                return;
            }
            final Activity activity = KPHook.activityOrNull();
            if (activity == null) {
                return;
            }
            KPHook.setPendingImport(token);
            KPHook.runOnUi(activity, new Runnable() {
                @Override
                public void run() {
                    KPBackup.startOpen(activity);
                }
            });
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "pickJson failed", t);
        }
    }
}
