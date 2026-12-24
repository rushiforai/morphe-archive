// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.media;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.rifisfun.media.RedditVideos;
import com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo;
import com.bluelinelabs.logansquare.LoganSquare;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Answers rif's Reddit video cache for videos its API can't describe. {@code
 * app.edbfi.behaviour.rifisfun.media.RedditVideos} holds the rules.
 *
 * <p>rif plays a Reddit video from the metadata Reddit's API gives for its post, which no video embedded in a comment
 * has. The cache answers such a video with metadata naming its playlists. Before rif's player first sets up such a
 * video, this reads the video's DASH playlist off the main thread: a video without sound is a GIF to rif, which loops
 * it. All else runs on the main thread, as rif's cache does.
 */
public final class RedditVideoCache {
    /** Sets one of rif's Reddit video players up again once its video's metadata is in, as rif's own lookup does. */
    public interface Players {
        void reload(Object player);
    }

    /** The main thread's queue: Android's on the phone, a fake in tests. */
    interface MainThread {
        void post(Runnable task);

        void postDelayed(Runnable task, long delayMs);

        void cancel(Runnable task);
    }

    /** How a video is read and described: the network and rif's LoganSquare on the phone, fakes in tests. */
    interface Videos {
        /** The playlist's text. */
        String get(String url) throws IOException;

        ThreadMediaRedditVideo parse(String metadata) throws IOException;
    }

    /** Sends a request as {@link Http#send} with {@code okBodyOnly}: the network on the phone, a fake in tests. */
    interface Fetch {
        Http.Reply send(String method, String url, Map<String, String> headers, byte[] body, boolean followRedirects,
                int timeoutMs, int maxBytes, boolean okBodyOnly) throws IOException;
    }

    private static final String TAG = "edbfi";
    // Each of connecting and reading; the player waits for the playlist.
    private static final int TIMEOUT_MS = 4_000;
    // The longest a player waits in all, DNS, slow answers and a queued read included: it then plays the video as
    // before.
    static final int DEADLINE_MS = 6_000;
    // DASH playlists of Reddit videos are a few KB.
    private static final int MAX_PLAYLIST_BYTES = 256 * 1024;
    // As many as rif's own cache keeps.
    static final int DESCRIBED_VIDEOS = 20;
    // Reads at once, and reads waiting for one: a page of comment videos. A video past both plays as before at once.
    // Reads past their deadline keep running, for the late cache fill: after a burst of slow playlists, a new video
    // can queue behind them and reach its deadline without its playlist.
    static final int READERS = 2;
    static final int QUEUED_READS = 8;

    /** Videos described from their playlist, by rif's cache key, most recent last. */
    private final Map<String, ThreadMediaRedditVideo> described =
            new LinkedHashMap<String, ThreadMediaRedditVideo>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, ThreadMediaRedditVideo> eldest) {
                    return size() > DESCRIBED_VIDEOS;
                }
            };
    /** Videos whose playlist couldn't be read, kept only while their players set up again, so a later open retries. */
    private final Map<String, ThreadMediaRedditVideo> unread = new HashMap<>();
    /** Metadata the cache made up without reading the video's playlist, with rif's cache key and the link. */
    private final Map<ThreadMediaRedditVideo, String[]> unchecked = new WeakHashMap<>();
    /** The players waiting for a playlist being read, by rif's cache key. */
    private final Map<String, List<WeakReference<Object>>> waiting = new HashMap<>();
    /** The cache keys of playlists being read, until the read ends, its deadline passed or not. */
    private final Set<String> reading = new HashSet<>();

    private final Executor readers;
    private final MainThread main;
    private final Videos videos;

    RedditVideoCache(Executor readers, MainThread main, Videos videos) {
        this.readers = readers;
        this.main = main;
        this.videos = videos;
    }

    /**
     * Called by rif's Reddit video cache in place of its lookup, with the cache, the link's key and the link.
     * Returns the cached metadata, which a listing's post leaves. For a link to a Reddit-hosted video, it returns
     * otherwise the video described from its playlist, or else metadata naming the video's playlists. Without it, rif
     * asks Reddit's API, which finds no video embedded in a comment. The link decides, not the key: rif keys any link
     * with a {@code /video/<n>} path. Never throws.
     */
    public static ThreadMediaRedditVideo cachedVideo(HashMap<?, ?> cache, String key, String link) {
        try {
            return App.CACHE.lookup(cache, key, link);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "Could not describe " + link, error);
            return null;
        }
    }

    /**
     * Called by rif's Reddit video players with the video the cache gave them, before they keep it. Returns true when
     * the video's metadata came from {@link #cachedVideo} without its playlist: the player then waits, as for rif's
     * own lookup, while the playlist loads off the main thread, and {@code callback} sets it up again with the
     * described video. A player that sets up again meanwhile, after a rotation or on resuming, waits for the same
     * read. Never throws.
     */
    public static boolean describe(ThreadMediaRedditVideo video, Object player, Players callback) {
        try {
            return App.CACHE.await(video, player, callback);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "Could not describe a Reddit video", error);
            return false;
        }
    }

    ThreadMediaRedditVideo lookup(HashMap<?, ?> cache, String key, String link) {
        try {
            Object cached = cache.get(key);
            if (cached != null) return (ThreadMediaRedditVideo) cached;
            if (RedditVideos.playlist(link) == null) return null;
            ThreadMediaRedditVideo known = described.get(key);
            if (known == null) known = unread.get(key);
            if (known != null) return known;
            ThreadMediaRedditVideo video = parse(RedditVideos.metadata(link));
            if (video != null) unchecked.put(video, new String[] {key, link});
            return video;
        } catch (IOException | RuntimeException | LinkageError error) {
            // A LinkageError if rif lost LoganSquare or the video's mapper: rif then asks its API as before.
            Log.w(TAG, "Could not describe " + link, error);
            return null;
        }
    }

    boolean await(ThreadMediaRedditVideo video, Object player, Players callback) {
        try {
            String[] origin = video == null ? null : unchecked.remove(video);
            if (origin == null || player == null || callback == null) return false;
            String key = origin[0];
            String link = origin[1];
            List<WeakReference<Object>> already = waiting.get(key);
            if (already != null) {
                if (!isWaiting(already, player)) already.add(new WeakReference<>(player));
                return true;
            }
            // A read past its deadline: the video plays as before, and the read still describes it for the next open.
            if (reading.contains(key)) return false;
            List<WeakReference<Object>> players = new ArrayList<>();
            players.add(new WeakReference<>(player));
            String playlist = RedditVideos.playlist(link);
            Runnable deadline = () -> described(key, players, video, false, callback);
            // Throws RejectedExecutionException with every reader busy and the queue full: the video plays as before.
            readers.execute(() -> {
                ThreadMediaRedditVideo checked = null;
                try {
                    String text = videos.get(playlist);
                    if (!RedditVideos.isPlaylist(text)) throw new IOException("Not a DASH playlist");
                    checked = parse(RedditVideos.metadata(link, !RedditVideos.hasAudio(text)));
                } catch (IOException | RuntimeException | LinkageError error) {
                    Log.w(TAG, "Could not read " + playlist, error);
                }
                ThreadMediaRedditVideo read = checked;
                main.post(() -> {
                    main.cancel(deadline);
                    reading.remove(key);
                    described(key, players, read != null ? read : video, read != null, callback);
                });
            });
            // Once the read is queued, so that a read that never starts leaves no players waiting. The read's answer
            // comes on the main thread, so never before this.
            waiting.put(key, players);
            reading.add(key);
            main.postDelayed(deadline, DEADLINE_MS);
            return true;
        } catch (RejectedExecutionException error) {
            Log.w(TAG, "Too many Reddit videos at once: playing one as before");
            return false;
        } catch (RuntimeException | OutOfMemoryError error) {
            // An OutOfMemoryError if a reader's thread can't start.
            Log.w(TAG, "Could not describe a Reddit video", error);
            return false;
        }
    }

    /**
     * Calls back each player waiting for a read of a video's playlist, once: when the read ends or its deadline passes,
     * whichever comes first. An unread playlist leaves the made-up video, which plays as before, for these players
     * alone: their lookup finds it while they set up again, which rif does at once. A read that ends after its deadline
     * still describes the video for the next open.
     */
    private void described(String key, List<WeakReference<Object>> players, ThreadMediaRedditVideo video,
            boolean read, Players callback) {
        if (read) described.put(key, video);
        if (waiting.get(key) != players) return;
        waiting.remove(key);
        if (!read) unread.put(key, video);
        try {
            for (WeakReference<Object> reference : players) {
                Object player = reference.get();
                if (player == null) continue;
                try {
                    callback.reload(player);
                } catch (RuntimeException error) {
                    Log.w(TAG, "Could not set up a Reddit video again", error);
                }
            }
        } finally {
            unread.remove(key);
        }
    }

    private static boolean isWaiting(List<WeakReference<Object>> waiting, Object player) {
        for (WeakReference<Object> reference : waiting) {
            if (reference.get() == player) return true;
        }
        return false;
    }

    private ThreadMediaRedditVideo parse(String metadata) throws IOException {
        return metadata == null ? null : videos.parse(metadata);
    }

    /** At most {@link #READERS} daemon threads, which end when idle, and {@link #QUEUED_READS} reads waiting. */
    static ThreadPoolExecutor readers() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(READERS, READERS, 30, TimeUnit.SECONDS,
                new ArrayBlockingQueue<Runnable>(QUEUED_READS), task -> {
                    Thread thread = new Thread(task, "edbfi-reddit-video");
                    thread.setDaemon(true);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    /**
     * The playlist's text: one GET through the system's proxy, without the HTTP cache. Any answer but 200 fails at its
     * status, unread, so a slow error page can't hold a reader.
     */
    static String get(Fetch fetch, String url) throws IOException {
        Http.Reply reply = fetch.send("GET", url, Collections.<String, String>emptyMap(), null, true, TIMEOUT_MS,
                MAX_PLAYLIST_BYTES, true);
        if (reply.status != 200) throw new IOException("HTTP " + reply.status);
        return new String(reply.body, "UTF-8");
    }

    /** The cache rif's hooks use, made on first use: tests make their own. */
    private static final class App {
        static final RedditVideoCache CACHE = new RedditVideoCache(readers(), new MainThread() {
            private final Handler handler = new Handler(Looper.getMainLooper());

            @Override
            public void post(Runnable task) {
                handler.post(task);
            }

            @Override
            public void postDelayed(Runnable task, long delayMs) {
                handler.postDelayed(task, delayMs);
            }

            @Override
            public void cancel(Runnable task) {
                handler.removeCallbacks(task);
            }
        }, new Videos() {
            @Override
            public String get(String url) throws IOException {
                return RedditVideoCache.get(Http::send, url);
            }

            @Override
            public ThreadMediaRedditVideo parse(String metadata) throws IOException {
                return LoganSquare.parse(metadata, ThreadMediaRedditVideo.class);
            }
        });
    }
}
