package dev.jason.gboardpatches.extension.lanftp.android;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.Objects;

public final class LanFtpRuntimeObserver implements AutoCloseable {
    static final long PROGRESS_REFRESH_MIN_INTERVAL_MS = 1_000L;

    private final ContentResolver resolver;
    private final Uri statusUri;
    private final Handler handler;
    private final Runnable refresh;
    private final Runnable delayedProgressRefresh = () -> { progressRefreshPosted = false; dispatchRefresh(); };
    private final ContentObserver observer;
    private boolean registered;
    private boolean progressRefreshPosted;
    private long lastRefreshElapsedMs = Long.MIN_VALUE;

    public LanFtpRuntimeObserver(Context context, Runnable refresh) {
        Context safe = Objects.requireNonNull(context, "context");
        this.refresh = Objects.requireNonNull(refresh, "refresh");
        this.resolver = safe.getContentResolver();
        this.statusUri = LanFtpStatusProvider.contentUri(safe);
        this.handler = new Handler(Looper.getMainLooper());
        this.observer = new ContentObserver(handler) {
            @Override public void onChange(boolean selfChange, Uri uri) { handleChange(uri); }
        };
    }

    public void start() {
        if (registered) return;
        resolver.registerContentObserver(statusUri, true, observer);
        registered = true;
    }

    @Override
    public void close() {
        cancelProgressRefresh();
        if (!registered) return;
        registered = false;
        try { resolver.unregisterContentObserver(observer); } catch (Throwable ignored) {}
    }

    private void handleChange(Uri uri) {
        if (!registered) return;
        if (!LanFtpStatusProvider.isProgressUri(uri)) {
            cancelProgressRefresh();
            dispatchRefresh();
            return;
        }
        long delay = progressDelayMillis(lastRefreshElapsedMs, SystemClock.elapsedRealtime());
        if (delay == 0L) {
            cancelProgressRefresh();
            dispatchRefresh();
        } else if (!progressRefreshPosted) {
            progressRefreshPosted = handler.postDelayed(delayedProgressRefresh, delay);
        }
    }

    private void cancelProgressRefresh() {
        handler.removeCallbacks(delayedProgressRefresh);
        progressRefreshPosted = false;
    }

    private void dispatchRefresh() {
        if (!registered) return;
        lastRefreshElapsedMs = SystemClock.elapsedRealtime();
        try { refresh.run(); } catch (Throwable ignored) {}
    }

    static long progressDelayMillis(long lastRefreshElapsedMs, long nowElapsedMs) {
        if (lastRefreshElapsedMs == Long.MIN_VALUE) return 0L;
        return Math.max(0L, PROGRESS_REFRESH_MIN_INTERVAL_MS - Math.max(0L, nowElapsedMs - lastRefreshElapsedMs));
    }
}
