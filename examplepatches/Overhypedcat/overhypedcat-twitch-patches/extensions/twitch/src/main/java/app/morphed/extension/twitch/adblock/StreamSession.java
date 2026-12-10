package app.morphed.extension.twitch.adblock;

import app.morphed.extension.twitch.hls.MasterPlaylist;
import app.morphed.extension.twitch.hls.PlaylistStitcher;
import app.morphed.extension.twitch.hls.UrlKey;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * State for one loaded live stream: its qualities, the stitched playlists, and the backup in use.
 * <p>
 * Playlist handling holds the session's lock; the backup search does not (it can take seconds), so
 * everything the search touches is thread safe and only one search runs per stream at a time.
 */
final class StreamSession {
    /** Break state of one quality: the player can switch quality, or be moved, in the middle of a break. */
    static final class QualityState {
        /** Ad segments of this quality are being replaced or cut out. */
        boolean swappingAds;
        /** Polls in a row without ad segments while swapping; the break ends at two. */
        int cleanPolls;
        /** When this quality was last polled; a quality the player left no longer holds a break open. */
        long lastPoll;
        /** The newest segment's number of the newest playlist handled (-1: none yet), and whether it was an ad. */
        long newestSequence = -1;
        boolean newestWasAd;
        /** An ad of this break went to the player (nothing ad-free in its place): its segments are the player's. */
        boolean adPlayed;
    }

    /** How long a quality can go without a poll before it counts as left. */
    static final long QUALITY_LEFT_MS = 6_000;

    final String channel;
    /** Usher master playlist URL the app requested; backups reuse its parameters. */
    final String masterUrl;
    final MasterPlaylist master;

    final Map<String, PlaylistStitcher> stitchers = new HashMap<>();
    final Map<String, QualityState> qualities = new HashMap<>();
    /** Backup master playlist per player type, reused until it turns out stale. */
    final Map<String, String> backupMasters = new ConcurrentHashMap<>();
    /** Per player type: its master playlist being asked for (ahead of a break, or by a search), not asked again. */
    final Map<String, Future<String>> pendingMasters = new ConcurrentHashMap<>();
    /** When the stream's playlist list came: asked ahead only once it was played since. */
    final long loadedAt;
    /** Backup chosen per quality for the current ad break. */
    final Map<String, BackupStreamFinder.Result> backupResults = new ConcurrentHashMap<>();
    /** Refreshes in a row of the backup in use that failed or ran out of time, per quality. */
    final Map<String, Integer> refreshFailures = new ConcurrentHashMap<>();
    /** Per quality: the refresh of its backup on its way (a poll doesn't wait it out). */
    final Map<String, Refresh> refreshes = new ConcurrentHashMap<>();

    static final class Refresh {
        final String url;
        final java.util.concurrent.Future<String> future;
        final long startedAt;

        Refresh(String url, java.util.concurrent.Future<String> future, long startedAt) {
            this.url = url;
            this.future = future;
            this.startedAt = startedAt;
        }
    }
    final Map<String, Long> failedPlayerTypes = new ConcurrentHashMap<>();
    final AtomicBoolean searching = new AtomicBoolean();
    /** Counts finished ad breaks; a search from an earlier break must not change the next one. */
    final AtomicInteger breakGeneration = new AtomicInteger();
    /** Guards {@link #pendingSearch}. */
    final Object searchLock = new Object();
    /** The backup search running in the background, if any; it can outlive the poll that started it. */
    Future<BackupStreamFinder.Result> pendingSearch;
    /** When a search last found no ad-free player type; searches pause for a while after. */
    volatile long lastEmptySearchAt = Long.MIN_VALUE / 2;

    /**
     * A playlist no stream it knows owns, blocked on its own (its stream's playlist list wasn't seen, or another
     * player's): no backup for it, and it never stands for the stream watched when a stream moves server.
     */
    boolean standalone;
    /** Standalone and not the stream watched (another player, another stream): it shows no label. */
    boolean quiet;

    /** The playlist carries ad markers (with or without ad segments). */
    volatile boolean inAdBreak; // (read by asking ahead, on its own thread)
    volatile long lastSeen;
    /** The quality (master playlist URL) polled most recently. */
    volatile String lastVariantUrl;
    /** Playlist URLs Twitch moved a quality to, mapped to that quality's master playlist URL. */
    final Map<String, String> aliases = new ConcurrentHashMap<>();

    StreamSession(String channel, String masterUrl, MasterPlaylist master, long now) {
        this.channel = channel;
        this.masterUrl = masterUrl;
        this.master = master;
        this.lastSeen = now;
        this.loadedAt = now;
    }

    /** The master playlist URL of the quality {@code url} belongs to. */
    String variantUrlFor(String url) {
        String alias = aliases.get(UrlKey.of(url));
        return alias != null ? alias : url;
    }

    /** The stream's numbering, shared by its qualities (see PlaylistStitcher.Numbering). */
    private final PlaylistStitcher.Numbering numbering = new PlaylistStitcher.Numbering();

    PlaylistStitcher stitcherFor(String url) {
        // A moved playlist continues the same stitched stream.
        String key = UrlKey.of(variantUrlFor(url));
        PlaylistStitcher stitcher = stitchers.get(key);
        if (stitcher == null) {
            stitcher = new PlaylistStitcher(numbering);
            stitchers.put(key, stitcher);
        }
        return stitcher;
    }

    QualityState qualityFor(String url) {
        String key = UrlKey.of(variantUrlFor(url));
        QualityState state = qualities.get(key);
        if (state == null) {
            state = new QualityState();
            qualities.put(key, state);
        }
        return state;
    }

    /**
     * Ends breaks of qualities the player has left (no poll for a while), for example when it
     * switched quality during an ad. Returns true if that ended the break as a whole.
     */
    boolean endLeftBreaks(long now, String url) {
        boolean ended = false;
        boolean stillInBreak = false;
        for (QualityState state : qualities.values()) {
            if (!state.swappingAds) continue;
            if (now - state.lastPoll >= QUALITY_LEFT_MS) {
                state.swappingAds = false;
                state.cleanPolls = 0;
                ended = true;
            } else {
                stillInBreak = true;
            }
        }
        if (!ended || stillInBreak) return false;
        resetAfterBreak(UrlKey.of(variantUrlFor(url)), now);
        return true;
    }

    /**
     * The break of the quality {@code url} belongs to is over. Returns true if that ended the break
     * as a whole; false while another quality the player still polls is in it.
     */
    boolean endAdSwap(String url, long now) {
        String key = UrlKey.of(variantUrlFor(url));
        QualityState state = qualityFor(url);
        state.swappingAds = false;
        state.cleanPolls = 0;
        backupResults.remove(key);
        refreshFailures.remove(key);
        Refresh refresh = refreshes.remove(key);
        if (refresh != null) refresh.future.cancel(true);
        for (QualityState other : qualities.values()) {
            // A quality the player switched away from mid-break would otherwise hold it open forever.
            if (other.swappingAds && now - other.lastPoll < QUALITY_LEFT_MS) return false;
        }
        for (QualityState other : qualities.values()) other.swappingAds = false;
        resetAfterBreak(key, now);
        return true;
    }

    /** An ad of this break played on any quality: none is held back (a quality switched to mid-break would freeze). */
    boolean breakAdPlayed() {
        for (QualityState state : qualities.values()) {
            if (state.adPlayed) return true;
        }
        return false;
    }

    /** A search for an ad-free copy still runs (it outlived the poll that started it). */
    boolean searchRunning() {
        synchronized (searchLock) {
            return pendingSearch != null && !pendingSearch.isDone();
        }
    }

    /** @param polledKey the quality being polled now: its stitcher hands back to Twitch's playlist itself */
    private void resetAfterBreak(String polledKey, long now) {
        for (QualityState state : qualities.values()) state.adPlayed = false; // (the next break starts afresh)
        // No quality is in a break any more: the next one starts with a fresh search, and searches
        // still running from this break drop their results.
        breakGeneration.incrementAndGet();
        // A quality left mid-break would keep the numbers it had then: switched back to later, it would answer
        // far behind the stream (and hand those back to the shared numbering). Started afresh from it instead.
        // (one the player still polls finishes its own hand-back)
        stitchers.entrySet().removeIf(e -> {
            QualityState polled = qualities.get(e.getKey());
            return !e.getKey().equals(polledKey) && e.getValue().isRewriting()
                    && (polled == null || now - polled.lastPoll >= QUALITY_LEFT_MS);
        });
        backupResults.clear();
        refreshFailures.clear();
        for (Refresh refresh : refreshes.values()) refresh.future.cancel(true);
        refreshes.clear();
        failedPlayerTypes.clear();
        lastEmptySearchAt = Long.MIN_VALUE / 2;
    }
}
