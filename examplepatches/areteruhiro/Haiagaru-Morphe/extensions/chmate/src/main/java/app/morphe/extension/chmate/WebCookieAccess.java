package app.morphe.extension.chmate;

import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Runs WebView cookie initialization on the main looper for ChMate's HTTP interceptors. */
public final class WebCookieAccess {
    private static final int WAIT_SECONDS = 5;
    private static volatile CookieManager ready;

    public static CookieManager get() throws IOException {
        CookieManager cached = ready;
        if (cached != null) return cached;
        Looper main = Looper.getMainLooper();
        if (Looper.myLooper() == main) return initialize();

        FutureTask<CookieManager> task = new FutureTask<>(WebCookieAccess::initialize);
        Handler handler = new Handler(main);
        if (!handler.post(task)) throw new IOException("Web cookie initialization could not start");
        try {
            return task.get(WAIT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            InterruptedIOException failure = new InterruptedIOException("Web cookie initialization interrupted");
            failure.initCause(interrupted);
            throw failure;
        } catch (TimeoutException timeout) {
            SocketTimeoutException failure = new SocketTimeoutException("Web cookie initialization timed out");
            failure.initCause(timeout);
            throw failure;
        } catch (ExecutionException failed) {
            Throwable cause = failed.getCause();
            if (cause instanceof IOException) throw (IOException) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw new IOException("Web cookie initialization failed", cause);
        } finally {
            handler.removeCallbacks(task);
            task.cancel(false);
        }
    }

    private static CookieManager initialize() throws IOException {
        CookieManager cached = ready;
        if (cached != null) return cached;
        try {
            return ready = CookieManager.getInstance();
        } catch (RuntimeException | LinkageError unavailable) {
            // The native HTTP chain handles IOException as a failed request. Do not
            // retry without the user's cookies or let a provider failure escape it.
            throw new IOException("Web cookie initialization failed", unavailable);
        }
    }

    private WebCookieAccess() {}
}
