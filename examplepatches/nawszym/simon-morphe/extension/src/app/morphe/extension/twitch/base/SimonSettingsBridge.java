package app.morphe.extension.twitch.base;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;

/**
 * JavaScript bridge exposed to the Twitch web app as
 * {@code window.simonSettingsNative}. The injected row calls
 * {@link #open()} when the user presses OK on Simon's Patch Settings.
 */
public final class SimonSettingsBridge {

    private final Context context;

    public SimonSettingsBridge(Context context) {
        this.context = context;
    }

    @JavascriptInterface
    public void open() {
        final Context target = context;
        new Handler(Looper.getMainLooper()).post(() -> SimonSettings.show(target));
    }
}
