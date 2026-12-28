package app.pebblepatches.extension.pdgalive;

import android.util.Log;
import android.view.View;
import android.webkit.WebView;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Connects pebble-bridge.js, which the patch adds to the web app, to {@link PdgaBridge}.
 * Listed in capacitor.plugins.json by the "Pebble support" patch.
 */
@CapacitorPlugin(name = "PebblePatches")
public final class PebblePatchesPlugin extends Plugin {
    private static final String EVENT_WATCH_MESSAGE = "watchMessage";
    // The WebView learns that it's hidden around the same time as the activity stops.
    private static final long HIDDEN_DELAY_MS = 1000;

    private boolean stopped;

    @Override
    public void load() {
        Log.i(PdgaBridge.TAG, "Plugin loaded");
        PdgaBridge.attach(this);
    }

    @Override
    protected void handleOnStart() {
        stopped = false;
    }

    @Override
    protected void handleOnStop() {
        stopped = true;
        getBridge().getWebView().postDelayed(this::updatePageVisibility, HIDDEN_DELAY_MS);
    }

    /**
     * Chromium freezes a page about a minute after it's hidden: no messages, uploads or live connection,
     * even if a foreground service keeps the app running. During a round, tell the WebView that it's still
     * visible while the phone is locked.
     */
    void updatePageVisibility() {
        // While the activity is started, Android itself reports the visibility.
        if (!stopped) return;
        WebView webView = getBridge().getWebView();
        webView.dispatchWindowVisibilityChanged(PdgaBridge.hasRound() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void handleOnDestroy() {
        PdgaBridge.detach(this);
    }

    /** Called by pebble-bridge.js with the complete state each time it changes. */
    @PluginMethod
    public void setState(PluginCall call) {
        JSObject state = call.getData();
        PdgaBridge.onState(state);
        call.resolve();
    }

    void sendWatchMessage(JSObject message) {
        // Retained, so that a message isn't lost while the web app is still loading.
        notifyListeners(EVENT_WATCH_MESSAGE, message, true);
    }
}
