package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.CaptionSourceControl;

import java.net.HttpURLConnection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** One serial track fetch. Cancellation and connection registration can arrive in either order. */
class CaptionTrackLoad implements CaptionSourceControl {
    private static final ExecutorService CLEANUP = Executors.newSingleThreadExecutor(job -> {
        Thread thread = new Thread(job, "caption-track-disconnect");
        thread.setDaemon(true);
        return thread;
    });

    private volatile boolean cancelled;
    private HttpURLConnection connection;

    @Override public final boolean isCancelled() { return cancelled; }

    @Override public final synchronized void onConnection(HttpURLConnection value) {
        if (cancelled) disconnect(value);
        else connection = value;
    }

    synchronized void cancel() {
        cancelled = true;
        disconnect(connection);
        connection = null;
    }

    private static void disconnect(HttpURLConnection value) {
        if (value == null) return;
        CLEANUP.execute(() -> {
            try { value.disconnect(); }
            catch (RuntimeException ignored) { /* Source worker also closes in finally. */ }
        });
    }
}
