package dev.materialtidal.extension.tidal.scrobble;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import dev.materialtidal.extension.tidal.scrobble.ScrobbleModels.QueuedScrobble;
import dev.materialtidal.extension.tidal.scrobble.ScrobbleModels.ScrobbleTrack;

/**
 * Playback-tracking state machine &amp; background dispatcher for Last.fm and ListenBrainz.
 * Uses a 2s tick only while music is actively playing (zero CPU overhead when paused/idle).
 */
@SuppressWarnings("unused")
public final class ScrobbleEngine {

    private static final String TAG = "MaterialTidalScrobble";
    private static final long TICK_INTERVAL_MS = 2000L;
    private static final long BASE_RETRY_BACKOFF_MS = 30_000L;
    private static final long MAX_RETRY_BACKOFF_MS = 15L * 60_000L;

    private static final ScrobbleEngine INSTANCE = new ScrobbleEngine();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MaterialTidal-Scrobbler");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean flushInFlight = new AtomicBoolean(false);

    private volatile ScrobbleQueueStore queueStore;

    // Guarded by synchronized(this)
    private ScrobbleTrack activeTrack;
    private boolean activePlaying;
    private long lastTickUptimeMs;
    private long accumulatedPlayMs;
    private boolean nowPlayingSent;
    private boolean scrobbledCurrent;
    private int lastPositionMs;
    private boolean tickScheduled;

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            synchronized (ScrobbleEngine.this) {
                tickScheduled = false;
                if (!activePlaying || activeTrack == null) {
                    return;
                }
            }
            ScrobbleTidalBridge.pollCurrentPlaybackState();
            scheduleTickIfNeeded();
        }
    };

    private ScrobbleEngine() {
    }

    public static ScrobbleEngine getInstance() {
        return INSTANCE;
    }

    public synchronized void init(Context context) {
        if (context == null || queueStore != null) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app != null) {
            context = app;
        }
        File file = new File(context.getFilesDir(), ScrobbleQueueStore.QUEUE_FILE_NAME);
        queueStore = new ScrobbleQueueStore(file);
        queueStore.loadIfNeeded();
    }

    public int getPendingQueueCount() {
        ScrobbleQueueStore store = queueStore;
        return store != null ? store.size() : 0;
    }

    public void clearQueue() {
        ScrobbleQueueStore store = queueStore;
        if (store != null) {
            store.clear();
            ScrobblePrefs.setLastStatusText("Queue cleared");
        }
    }

    public void onPlaybackStateUpdated(ScrobbleTrack track, boolean isPlaying, int positionMs) {
        if (!ScrobbleConfig.isScrobbleEnabled()) {
            stopTick();
            return;
        }
        boolean sendNowPlaying = false;
        ScrobbleTrack nowPlayingTarget = null;
        boolean enqueueScrobble = false;
        ScrobbleTrack scrobbleTarget = null;
        boolean shouldFlush = false;

        long nowMs = System.currentTimeMillis();
        long nowEpochSec = nowMs / 1000L;

        synchronized (this) {
            if (track == null || track.title.isEmpty() || track.artist.isEmpty()) {
                activeTrack = null;
                activePlaying = false;
                lastTickUptimeMs = 0L;
                accumulatedPlayMs = 0L;
                nowPlayingSent = false;
                scrobbledCurrent = false;
                stopTickLocked();
                return;
            }

            boolean sameTrack = activeTrack != null && isSameTrack(activeTrack, track);
            boolean repeated = sameTrack && scrobbledCurrent && positionMs >= 0 && positionMs < 5000 && lastPositionMs > 15_000;

            if (!sameTrack || repeated) {
                activeTrack = new ScrobbleTrack(
                        track.trackId,
                        track.title,
                        track.artist,
                        track.album,
                        track.albumArtist,
                        track.durationSec,
                        track.trackNumber,
                        nowEpochSec
                );
                accumulatedPlayMs = 0L;
                nowPlayingSent = false;
                scrobbledCurrent = false;
                lastTickUptimeMs = isPlaying ? nowMs : 0L;
                shouldFlush = true;
            } else if (activePlaying && lastTickUptimeMs > 0L) {
                long delta = nowMs - lastTickUptimeMs;
                if (delta > 0L && delta < 30_000L) {
                    accumulatedPlayMs += delta;
                }
                lastTickUptimeMs = isPlaying ? nowMs : 0L;
            } else {
                lastTickUptimeMs = isPlaying ? nowMs : 0L;
            }

            boolean startedPlaying = isPlaying && !activePlaying;
            activePlaying = isPlaying;
            lastPositionMs = Math.max(0, positionMs);

            if (isPlaying && !nowPlayingSent && ScrobbleConfig.isNowPlayingEnabled() && activeTrack.isNowPlayingEligible()) {
                nowPlayingSent = true;
                sendNowPlaying = true;
                nowPlayingTarget = activeTrack;
            }

            if (startedPlaying) {
                shouldFlush = true;
            }

            if (!scrobbledCurrent && activeTrack.isScrobbleEligible()) {
                long thresholdMs = ScrobbleModels.computeThresholdMs(
                        activeTrack.durationSec,
                        ScrobbleConfig.getThresholdPercent()
                );
                if (thresholdMs > 0L && accumulatedPlayMs >= thresholdMs) {
                    scrobbledCurrent = true;
                    enqueueScrobble = true;
                    scrobbleTarget = activeTrack;
                }
            }
        }

        if (sendNowPlaying && nowPlayingTarget != null) {
            dispatchNowPlayingAsync(nowPlayingTarget);
        }
        if (enqueueScrobble && scrobbleTarget != null) {
            enqueueAndFlush(scrobbleTarget);
        } else if (shouldFlush) {
            flushQueueAsync(false);
        }

        if (isPlaying) {
            scheduleTickIfNeeded();
        } else {
            stopTick();
        }
    }

    private void enqueueAndFlush(ScrobbleTrack track) {
        ScrobbleQueueStore store = queueStore;
        if (store == null) {
            return;
        }
        boolean wantLastFm = ScrobbleConfig.isLastFmEnabled() && ScrobblePrefs.isLastFmSignedIn();
        boolean wantLb = ScrobbleConfig.isListenBrainzEnabled() && ScrobblePrefs.isListenBrainzConfigured();
        if (!wantLastFm && !wantLb) {
            return;
        }
        QueuedScrobble q = new QueuedScrobble(track, wantLastFm, wantLb, 0, 0L);
        if (store.enqueue(q)) {
            ScrobblePrefs.setLastScrobbleSummary(track.summary());
            Log.d(TAG, "Queued scrobble: " + track.summary());
            flushQueueAsync(true);
        }
    }

    private void dispatchNowPlayingAsync(final ScrobbleTrack track) {
        final boolean wantLastFm = ScrobbleConfig.isLastFmEnabled() && ScrobblePrefs.isLastFmSignedIn();
        final boolean wantLb = ScrobbleConfig.isListenBrainzEnabled() && ScrobblePrefs.isListenBrainzConfigured();
        if (!wantLastFm && !wantLb) {
            return;
        }
        executor.execute(() -> {
            if (wantLastFm) {
                LastFmClient.SubmitResult r = LastFmClient.updateNowPlaying(
                        ScrobblePrefs.getLastFmApiKey(),
                        ScrobblePrefs.getLastFmApiSecret(),
                        ScrobblePrefs.getLastFmSessionKey(),
                        track
                );
                if (!r.ok) {
                    ScrobblePrefs.setLastStatusText("Last.fm NP: " + r.message);
                }
            }
            if (wantLb) {
                ListenBrainzClient.SubmitResult r = ListenBrainzClient.submitPlayingNow(
                        ScrobbleConfig.getListenBrainzUrl(),
                        ScrobblePrefs.getListenBrainzToken(),
                        track
                );
                if (!r.ok) {
                    ScrobblePrefs.setLastStatusText("ListenBrainz NP: " + r.message);
                }
            }
        });
    }

    public void flushQueueAsync(final boolean force) {
        final ScrobbleQueueStore store = queueStore;
        if (store == null || store.size() == 0) {
            return;
        }
        if (!flushInFlight.compareAndSet(false, true)) {
            return;
        }
        executor.execute(() -> {
            try {
                flushQueueSync(store, force);
            } catch (Throwable t) {
                Log.w(TAG, "Scrobble flush error", t);
            } finally {
                flushInFlight.set(false);
            }
        });
    }

    private void flushQueueSync(ScrobbleQueueStore store, boolean force) {
        long nowMs = System.currentTimeMillis();
        List<QueuedScrobble> all = store.snapshot();
        if (all.isEmpty()) {
            return;
        }

        // Last.fm batch
        if (ScrobbleConfig.isLastFmEnabled() && ScrobblePrefs.isLastFmSignedIn()) {
            List<ScrobbleTrack> tracks = new ArrayList<>();
            Set<String> keys = new HashSet<>();
            int maxAttempts = 0;
            for (QueuedScrobble q : all) {
                if (!q.pendingLastFm) continue;
                if (!force && q.nextRetryAtMs > nowMs) continue;
                tracks.add(q.track);
                keys.add(q.dedupeKey());
                if (q.attempts > maxAttempts) maxAttempts = q.attempts;
                if (tracks.size() >= LastFmClient.MAX_BATCH_SIZE) break;
            }
            if (!tracks.isEmpty()) {
                LastFmClient.SubmitResult r = LastFmClient.scrobbleBatch(
                        ScrobblePrefs.getLastFmApiKey(),
                        ScrobblePrefs.getLastFmApiSecret(),
                        ScrobblePrefs.getLastFmSessionKey(),
                        tracks
                );
                if (r.ok) {
                    store.markLastFmDone(keys);
                    ScrobblePrefs.incrementTotalScrobbled(tracks.size());
                    ScrobblePrefs.setLastStatusText("Last.fm synced (" + tracks.size() + ")");
                } else if (r.authError) {
                    ScrobblePrefs.setLastStatusText("Last.fm auth error: " + r.message);
                } else if (r.retryable) {
                    long backoff = computeBackoffMs(maxAttempts + 1, 0L);
                    store.recordRetry(keys, nowMs + backoff);
                    ScrobblePrefs.setLastStatusText("Last.fm queued (" + r.message + ")");
                } else {
                    store.markLastFmDone(keys);
                    ScrobblePrefs.setLastStatusText("Last.fm dropped: " + r.message);
                }
            }
        }

        // ListenBrainz batch
        if (ScrobbleConfig.isListenBrainzEnabled() && ScrobblePrefs.isListenBrainzConfigured()) {
            List<ScrobbleTrack> tracks = new ArrayList<>();
            Set<String> keys = new HashSet<>();
            int maxAttempts = 0;
            for (QueuedScrobble q : all) {
                if (!q.pendingListenBrainz) continue;
                if (!force && q.nextRetryAtMs > nowMs) continue;
                tracks.add(q.track);
                keys.add(q.dedupeKey());
                if (q.attempts > maxAttempts) maxAttempts = q.attempts;
                if (tracks.size() >= ListenBrainzClient.MAX_BATCH_SIZE) break;
            }
            if (!tracks.isEmpty()) {
                ListenBrainzClient.SubmitResult r = ListenBrainzClient.submitBatch(
                        ScrobbleConfig.getListenBrainzUrl(),
                        ScrobblePrefs.getListenBrainzToken(),
                        tracks
                );
                if (r.ok) {
                    store.markListenBrainzDone(keys);
                    ScrobblePrefs.incrementTotalScrobbled(tracks.size());
                    ScrobblePrefs.setLastStatusText("ListenBrainz synced (" + tracks.size() + ")");
                } else if (r.authError) {
                    ScrobblePrefs.setLastStatusText("ListenBrainz auth error: " + r.message);
                } else if (r.retryable) {
                    long backoff = computeBackoffMs(maxAttempts + 1, r.retryAfterMs);
                    store.recordRetry(keys, nowMs + backoff);
                    ScrobblePrefs.setLastStatusText("ListenBrainz queued (" + r.message + ")");
                } else {
                    store.markListenBrainzDone(keys);
                    ScrobblePrefs.setLastStatusText("ListenBrainz dropped: " + r.message);
                }
            }
        }
    }

    private static long computeBackoffMs(int attempts, long serverRetryMs) {
        if (serverRetryMs > 0L) {
            return Math.min(serverRetryMs, MAX_RETRY_BACKOFF_MS);
        }
        int exp = Math.min(Math.max(0, attempts - 1), 6);
        long calc = BASE_RETRY_BACKOFF_MS * (1L << exp);
        return Math.min(calc, MAX_RETRY_BACKOFF_MS);
    }

    private static boolean isSameTrack(ScrobbleTrack a, ScrobbleTrack b) {
        if (!a.trackId.isEmpty() && !b.trackId.isEmpty()) {
            return a.trackId.equals(b.trackId);
        }
        return a.title.equals(b.title) && a.artist.equals(b.artist);
    }

    private synchronized void scheduleTickIfNeeded() {
        if (!activePlaying || tickScheduled) {
            return;
        }
        tickScheduled = true;
        mainHandler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
    }

    private void stopTick() {
        synchronized (this) {
            stopTickLocked();
        }
    }

    private void stopTickLocked() {
        if (tickScheduled) {
            tickScheduled = false;
            mainHandler.removeCallbacks(tickRunnable);
        }
    }
}
