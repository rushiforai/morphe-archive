/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class TrafficCoordinator implements AutoCloseable {
    private static final long OVERLAY_BATCH_NS = TimeUnit.MILLISECONDS.toNanos(180);
    private static final long DENSE_OVERLAY_BATCH_NS = TimeUnit.MILLISECONDS.toNanos(500);
    private static final int DENSE_OVERLAY_BYTES = 24 * 1024;

    public interface Listener {
        void onOverlay(byte[] mapContent);
        default TrafficMapContent.Window flowWindow() { return null; }
        void onError(IOException error);
        default void onMetrics(int tiles, int lines, long loadMicros, long encodeMicros, boolean refresh) {}
        default void onNextRefresh(long delayMillis) {}
        default void onLines(List<TrafficTileDecoder.Line> lines) {}
        default void onEncode(int lines, long micros) {}
    }
    public interface Clock { long millis(); }
    private final ScheduledThreadPoolExecutor worker = new ScheduledThreadPoolExecutor(1);
    private final ScheduledThreadPoolExecutor overlayWorker = new ScheduledThreadPoolExecutor(1);
    private final TrafficTileCache cache;
    private final TrafficTileCache.Fetcher fetcher;
    private final Clock clock;
    private final Listener listener;
    private final long debounceMillis;
    private final Executor delivery;
    private ScheduledFuture<?> pending;
    private ScheduledFuture<?> pendingOverlay;
    private ScheduledFuture<?> expiry;
    private List<ViewportTiles.Tile> current = Collections.emptyList();
    private List<ViewportTiles.Tile> lastComplete = Collections.emptyList();
    private List<ViewportTiles.Tile> lastRendered = Collections.emptyList();
    private long generation;
    private long session;
    private long nextOverlayNanos;
    private boolean overlayComplete;
    private IOException overlayFailure;
    private long publication;
    private long deliveredPublication;
    private byte[] deliveredContent;
    private List<List<TrafficTileDecoder.Line>> encodedGroups = Collections.emptyList();
    private List<TrafficTileDecoder.Line> encodedLines = Collections.emptyList();
    private byte[] encodedContent = new byte[0];
    private boolean closed;

    public TrafficCoordinator(TrafficTileCache cache, TrafficTileCache.Fetcher fetcher, Clock clock, Listener listener, long debounceMillis) {
        this(cache, fetcher, clock, listener, debounceMillis, Runnable::run);
    }
    public TrafficCoordinator(TrafficTileCache cache, TrafficTileCache.Fetcher fetcher, Clock clock, Listener listener, long debounceMillis, Executor delivery) {
        if (cache == null || fetcher == null || clock == null || listener == null || delivery == null || debounceMillis < 0) throw new IllegalArgumentException("Invalid coordinator");
        this.cache = cache; this.fetcher = fetcher; this.clock = clock; this.listener = listener; this.debounceMillis = debounceMillis; this.delivery = delivery;
        worker.setRemoveOnCancelPolicy(true);
        worker.setKeepAliveTime(10, TimeUnit.SECONDS);
        worker.allowCoreThreadTimeOut(true);
        overlayWorker.setRemoveOnCancelPolicy(true);
        overlayWorker.setKeepAliveTime(10, TimeUnit.SECONDS);
        overlayWorker.allowCoreThreadTimeOut(true);
    }
    public synchronized void update(List<ViewportTiles.Tile> tiles) { update(tiles, false); }
    public synchronized void update(List<ViewportTiles.Tile> tiles, boolean refresh) {
        if (closed) return;
        if (tiles.isEmpty()) {
            cancel();
            return;
        }
        boolean viewportChanged = tiles.size() != current.size() || !new HashSet<>(tiles).containsAll(current);
        current = new ArrayList<>(tiles);
        if (viewportChanged) {
            generation++;
            cache.wakeFetchers();
            // Start with cached geometry while missing or stale tiles refresh in the background.
            queueOverlay(session, false, null);
        }
        if (pending == null) {
            long token = session;
            pending = worker.schedule(() -> {
                synchronized (TrafficCoordinator.this) {
                    if (closed || session != token) return;
                    pending = null;
                }
                load(token);
            }, debounceMillis, TimeUnit.MILLISECONDS);
        }
    }

    public synchronized void cancel() {
        session++; generation++; current = Collections.emptyList(); lastComplete = Collections.emptyList();
        lastRendered = Collections.emptyList();
        if (pending != null) pending.cancel(false);
        pending = null;
        if (pendingOverlay != null) pendingOverlay.cancel(false);
        pendingOverlay = null;
        nextOverlayNanos = 0;
        overlayComplete = false;
        overlayFailure = null;
        deliveredContent = null;
        if (expiry != null) expiry.cancel(false);
        expiry = null;
        cache.wakeFetchers();
    }

    private void load(long token) {
        Set<ViewportTiles.Tile> failedTiles = new HashSet<>();
        IOException failure = null;
        while (true) {
            TrafficTileCache.Batch batch;
            synchronized (this) {
                if (closed || session != token || current.isEmpty()) return;
                failedTiles.retainAll(current);
                batch = cache.claim(current, failedTiles, clock.millis());
                if (batch.tiles.isEmpty()) {
                    queueOverlay(token, !batch.waiting, failure);
                    if (!batch.waiting) return;
                }
            }
            if (batch.waiting && batch.tiles.isEmpty()) {
                try {
                    cache.awaitChange(batch.version);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    return;
                }
                continue;
            }
            try {
                long start = clock.millis();
                cache.store(batch.tiles, fetcher.fetch(batch.tiles), clock.millis());
                synchronized (this) {
                    if (closed || session != token) return;
                    int kept = 0;
                    for (ViewportTiles.Tile tile : batch.tiles) if (current.contains(tile)) kept++;
                    final int visible = kept;
                    final long duration = clock.millis() - start;
                    delivery.execute(() -> { synchronized (TrafficCoordinator.this) {
                        if (!closed && session == token) listener.onMetrics(visible, 0, duration * 1000, 0, true);
                    }});
                    queueOverlay(token, false, null);
                }
            } catch (IOException error) {
                failedTiles.addAll(batch.tiles);
                failure = error;
            } finally {
                cache.release(batch);
            }
        }
    }
    private synchronized void queueOverlay(long token, boolean complete, IOException failure) {
        if (closed || session != token || current.isEmpty()) return;
        overlayComplete = complete;
        overlayFailure = failure;
        if (pendingOverlay != null) return;
        long delay = nextOverlayNanos == 0 ? 0 : Math.max(0, nextOverlayNanos - System.nanoTime());
        pendingOverlay = overlayWorker.schedule(() -> {
            boolean finished;
            IOException error;
            long requestedGeneration;
            synchronized (TrafficCoordinator.this) {
                if (session != token) return;
                pendingOverlay = null;
                if (nextOverlayNanos != 0 && nextOverlayNanos - System.nanoTime() > 0) {
                    queueOverlay(token, overlayComplete, overlayFailure);
                    return;
                }
                finished = overlayComplete;
                error = overlayFailure;
                requestedGeneration = generation;
            }
            publish(token, finished, error, requestedGeneration);
        }, delay, TimeUnit.NANOSECONDS);
    }

    private void publish(long token, boolean complete, IOException failure, long requestedGeneration) {
        long version;
        long sequence;
        long refreshAt;
        List<ViewportTiles.Tile> rendered;
        List<List<TrafficTileDecoder.Line>> groups;
        synchronized (this) {
            if (closed || session != token || generation != requestedGeneration || current.isEmpty()) return;
            version = generation;
            sequence = ++publication;
            long now = clock.millis();
            List<ViewportTiles.Tile> renderTiles = current;
            boolean baseReady = cache.hasBaseCoverage(current, now);
            if (baseReady) {
                lastComplete = current;
            } else if (!lastComplete.isEmpty() && ViewportTiles.baseZoom(lastComplete) != ViewportTiles.baseZoom(current)
                && ViewportTiles.overlaps(lastComplete, current) && cache.hasBaseCoverage(lastComplete, now)) {
                renderTiles = lastComplete;
            }
            rendered = new ArrayList<>(cache.renderTiles(renderTiles, lastRendered, now));
            if (renderTiles != current) rendered.removeIf(tile -> !ViewportTiles.overlaps(tile, current));
            groups = cache.snapshotGroups(rendered, now);
            if (!baseReady && groups.isEmpty() && ViewportTiles.overlaps(lastRendered, current)) {
                List<ViewportTiles.Tile> overlapping = new ArrayList<>();
                for (ViewportTiles.Tile tile : lastRendered) {
                    if (ViewportTiles.overlaps(tile, current)) overlapping.add(tile);
                }
                rendered = overlapping;
                groups = cache.snapshotGroups(rendered, now);
            }
            refreshAt = complete && failure == null ? now + cache.nextRefreshDelay(current, now) : 0;
            long expireIn = cache.nextExpiryDelay(rendered, now);
            if (expiry != null) expiry.cancel(false);
            expiry = expireIn == Long.MAX_VALUE ? null : overlayWorker.schedule(
                    () -> expire(token, sequence), expireIn, TimeUnit.MILLISECONDS);
        }
        if (!encodedGroups.equals(groups)) {
            List<TrafficTileDecoder.Line> lines = new ArrayList<>();
            for (List<TrafficTileDecoder.Line> group : groups) lines.addAll(group);
            long start = System.nanoTime();
            TrafficMapContent.Window window = listener.flowWindow();
            encodedContent = window == null ? TrafficMapContent.encode(lines) :
                    TrafficMapContent.encodeFlow(lines, window);
            listener.onEncode(lines.size(), (System.nanoTime() - start) / 1000);
            encodedGroups = groups;
            encodedLines = Collections.unmodifiableList(lines);
        }
        byte[] content = encodedContent;
        List<TrafficTileDecoder.Line> lines = encodedLines;
        List<ViewportTiles.Tile> publishedTiles = rendered;
        synchronized (this) {
            if (session != token || generation != version) return;
            if (content.length > 0 && deliveredContent != content) {
                long interval = content.length >= DENSE_OVERLAY_BYTES
                        ? DENSE_OVERLAY_BATCH_NS : OVERLAY_BATCH_NS;
                nextOverlayNanos = System.nanoTime() + interval;
            }
        }
        delivery.execute(() -> { synchronized (TrafficCoordinator.this) {
            if (closed || session != token || generation != version || sequence <= deliveredPublication) return;
            deliveredPublication = sequence;
            lastRendered = publishedTiles;
            if (deliveredContent != content) {
                deliveredContent = content;
                listener.onLines(lines);
                listener.onOverlay(content);
            }
            if (complete) {
                if (failure == null) listener.onNextRefresh(Math.max(0, refreshAt - clock.millis()));
                else listener.onError(failure);
            }
        }});
    }

    private void expire(long token, long sequence) {
        long version;
        synchronized (this) {
            if (publication != sequence) return;
            version = generation;
        }
        publish(token, false, null, version);
    }

    @Override public synchronized void close() {
        closed = true;
        cancel();
        worker.shutdownNow();
        overlayWorker.shutdownNow();
    }
}

