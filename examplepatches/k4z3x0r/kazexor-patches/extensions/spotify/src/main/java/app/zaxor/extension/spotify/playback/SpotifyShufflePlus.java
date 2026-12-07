// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyShufflePlus.java
// Java / Android API 26+ / Fisher-Yates SecureRandom Shuffle+, RecentlyPlayed cooldown & CommandShuffle
// Derived from spicetify/morphe-patches & farbener/shuffle-plus-spotify (GPL-3.0).

package app.zaxor.extension.spotify.playback;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Toast;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyShufflePlus {

    private static final String RECENT_PREFS = "zaxor_spotify_shuffle_recent";
    private static final int PAGE_SIZE = 500;
    private static final int QUEUED_COUNT = 100;
    private static final int TOP_UP_AT = 20;
    private static final long DEBOUNCE_MS = 2000L;
    private static final long COUNT_AFTER_MS = 30_000L;
    private static final long HOUR_MS = 3_600_000L;
    private static final Random RANDOM = new SecureRandom();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile long lastStartMs = -DEBOUNCE_MS;
    private static volatile String pendingRecentUri;
    private static String shuffledContext;
    private static List<String> shuffledOrder = new ArrayList<>();
    private static final Map<String, Integer> POSITIONS = new HashMap<>();
    private static int queuedEnd;

    private SpotifyShufflePlus() {
    }

    /** Hooked at end of Now Playing shuffle button constructor (preserves Spotify's original OnClickListener). */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    public static void onShuffleButton(View button) {
        if (button == null) return;
        try {
            button.setOnLongClickListener(v -> {
                if (!SpotifySettings.isActive("shuffle_plus")) {
                    return false;
                }
                shuffleWhatsPlaying(v.getContext());
                return true;
            });
            final int touchSlop = ViewConfiguration.get(button.getContext()).getScaledTouchSlop();
            final long longPressMs = ViewConfiguration.getLongPressTimeout();
            final float[] downXY = new float[2];
            final long[] downAt = {0L};
            final boolean[] moved = {false};
            button.setOnTouchListener((v, ev) -> {
                if (!SpotifySettings.isActive("shuffle_plus") || !SpotifySettings.isShuffleTapEnabled()) {
                    return false; // Pass straight through to Spotify's stock OnClickListener
                }
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downXY[0] = ev.getRawX();
                        downXY[1] = ev.getRawY();
                        downAt[0] = SystemClock.uptimeMillis();
                        moved[0] = false;
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        if (!moved[0] && Math.hypot(ev.getRawX() - downXY[0], ev.getRawY() - downXY[1]) > touchSlop) {
                            moved[0] = true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                        if (!moved[0] && (SystemClock.uptimeMillis() - downAt[0]) < longPressMs) {
                            shuffleWhatsPlaying(v.getContext());
                            return true; // Consume short tap so stock shuffle does not double-fire
                        }
                        return false;
                    default:
                        return false;
                }
            });
        } catch (Throwable e) {
            SpotifyLogger.warn("Shuffle+ button bind failed", e);
        }
    }

    /** Hooked on SetShufflingContextCommand sender for Android Auto / Bluetooth shuffle controls. */
    public static boolean onShuffleCommand(boolean requestedShuffle) {
        try {
            if (requestedShuffle && SpotifySettings.isActive("shuffle_from_car_controls")) {
                Context ctx = SpotifySettings.getAppContext();
                if (ctx != null) {
                    shuffleWhatsPlaying(ctx);
                    return false; // let Shuffle+ set explicit order with Spotify shuffle off
                }
            }
        } catch (Throwable e) {
            SpotifyLogger.warn("CommandShuffle intercept failed", e);
        }
        return requestedShuffle;
    }

    public static void shuffleWhatsPlaying(Context context) {
        if (context == null) context = SpotifySettings.getAppContext();
        if (context == null) return;
        if (!SpotifySettings.isActive("shuffle_plus") && !SpotifySettings.isActive("shuffle_from_car_controls")) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastStartMs < DEBOUNCE_MS) return;
        lastStartMs = now;
        Context app = context.getApplicationContext();
        SpotifyPlayerBridge.post(() -> new ShuffleRun(app, RANDOM).start());
    }

    /** Fisher-Yates unbiased shuffle. Public for JVM unit verification. */
    public static <T> void fisherYates(List<T> list, Random random) {
        if (list == null || list.size() <= 1) return;
        Random rng = random == null ? RANDOM : random;
        for (int i = list.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            T tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    /** Reorders {@code uris} pushing tracks played within {@code cooldownHours} to the end. */
    public static List<String> applyRecentCooldown(List<String> uris, Map<String, Long> playedAt, long nowMs, int cooldownHours) {
        if (uris == null || uris.isEmpty() || cooldownHours <= 0 || playedAt == null || playedAt.isEmpty()) {
            return uris == null ? new ArrayList<>() : new ArrayList<>(uris);
        }
        long oldest = nowMs - cooldownHours * HOUR_MS;
        List<String> fresh = new ArrayList<>(uris.size());
        List<String> recent = new ArrayList<>();
        for (String uri : uris) {
            Long when = playedAt.get(uri);
            if (when != null && when >= oldest) {
                recent.add(uri);
            } else {
                fresh.add(uri);
            }
        }
        fresh.addAll(recent);
        return fresh;
    }

    static void onPlayerState(SpotifyEsperanto.PlayerState state) {
        if (state == null) return;
        boolean shuffleActive = SpotifySettings.isActive("shuffle_plus");
        boolean carShuffleActive = SpotifySettings.isActive("shuffle_from_car_controls");
        // Track recently played after 30s of active (non-paused) listening only while Shuffle+ is active.
        String uri = state.trackUri;
        if ((shuffleActive || carShuffleActive) && uri != null && !state.paused && !state.advertisement && !state.episode
                && !uri.equals(pendingRecentUri)) {
            int hours = SpotifySettings.getShuffleCooldownHours();
            if (hours > 0) {
                pendingRecentUri = uri;
                SpotifyPlayerBridge.postDelayed(() -> {
                    if (!SpotifySettings.isActive("shuffle_plus") && !SpotifySettings.isActive("shuffle_from_car_controls")) {
                        return;
                    }
                    SpotifyEsperanto.PlayerState cur = SpotifyPlayerBridge.lastState();
                    if (cur != null && !cur.paused && uri.equals(cur.trackUri)) {
                        recordPlayed(SpotifySettings.getAppContext(), uri);
                    }
                }, COUNT_AFTER_MS);
            }
        }
        // Top up shuffled queue when < TOP_UP_AT songs remain
        if (!shuffleActive) return;
        if (state.trackUri == null || state.contextUri == null || shuffledContext == null) return;
        Integer pos = POSITIONS.get(state.trackUri);
        String normCtx = SpotifyEsperanto.isLikedSongs(state.contextUri) ? SpotifyEsperanto.LIKED_SONGS : state.contextUri;
        if (pos == null || !shuffledContext.equals(normCtx) || pos >= queuedEnd
                || (queuedEnd - pos) > TOP_UP_AT || queuedEnd >= shuffledOrder.size()) {
            return;
        }
        int end = Math.min(pos + 1 + QUEUED_COUNT, shuffledOrder.size());
        List<String> next = new ArrayList<>(shuffledOrder.subList(pos + 1, end));
        queuedEnd = end;
        SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "SetQueue",
                SpotifyEsperanto.setQueue(next, state.queueRevision), new SpotifyPlayerBridge.Result() {
                    @Override public void done(byte[] body) {
                        SpotifyLogger.info("Shuffle+ topped up queue to index " + end);
                    }
                    @Override public void failed(String reason) {
                        SpotifyLogger.warn("Shuffle+ queue top-up failed: " + reason);
                    }
                });
    }

    private static void recordPlayed(Context context, String uri) {
        if (context == null || uri == null) return;
        try {
            SharedPreferences p = context.getApplicationContext().getSharedPreferences(RECENT_PREFS, Context.MODE_PRIVATE);
            SharedPreferences.Editor ed = p.edit();
            long now = System.currentTimeMillis();
            long oldest = now - SpotifySettings.getShuffleCooldownHours() * HOUR_MS;
            for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                if (e.getValue() instanceof Long && ((Long) e.getValue()) < oldest) {
                    ed.remove(e.getKey());
                }
            }
            ed.putLong(uri, now).apply();
        } catch (Throwable ignored) {
        }
    }

    private static Map<String, Long> loadPlayedMap(Context context) {
        Map<String, Long> map = new HashMap<>();
        if (context == null) return map;
        try {
            SharedPreferences p = context.getApplicationContext().getSharedPreferences(RECENT_PREFS, Context.MODE_PRIVATE);
            for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                if (e.getValue() instanceof Long) {
                    map.put(e.getKey(), (Long) e.getValue());
                }
            }
        } catch (Throwable ignored) {
        }
        return map;
    }

    private static void rememberOrder(String ctxUri, List<String> order, int queued) {
        shuffledContext = ctxUri;
        shuffledOrder = new ArrayList<>(order);
        POSITIONS.clear();
        for (int i = 0; i < shuffledOrder.size(); i++) {
            POSITIONS.putIfAbsent(shuffledOrder.get(i), i);
        }
        queuedEnd = queued;
    }

    private static final class ShuffleRun {
        private final Context context;
        private final Random random;
        private final List<String> uris = new ArrayList<>();
        private String contextUri;
        private int retries;

        ShuffleRun(Context context, Random random) {
            this.context = context;
            this.random = random;
        }

        void start() {
            SpotifyEsperanto.PlayerState state = SpotifyPlayerBridge.lastState();
            if (state == null || state.contextUri == null) {
                toast(SpotifyI18n.t("Start a playlist or album first to use Shuffle+",
                        "Hãy phát một danh sách phát hoặc album trước khi dùng Shuffle+"));
                return;
            }
            contextUri = SpotifyEsperanto.isLikedSongs(state.contextUri)
                    ? SpotifyEsperanto.LIKED_SONGS : state.contextUri;
            if (contextUri.startsWith("spotify:playlist:")) {
                listPlaylist();
            } else if (contextUri.startsWith("spotify:album:")) {
                SpotifyPlayerBridge.call(SpotifyEsperanto.METADATA, "GetEntity",
                        SpotifyEsperanto.getEntity(contextUri), new SpotifyPlayerBridge.Result() {
                            @Override public void done(byte[] body) {
                                try {
                                    uris.addAll(SpotifyEsperanto.parseAlbumTracks(body));
                                    playShuffled();
                                } catch (IOException e) {
                                    SpotifyLogger.warn("Shuffle+ album parse failed", e);
                                }
                            }
                            @Override public void failed(String reason) {
                                toast("Shuffle+: " + reason);
                            }
                        });
            } else {
                toast(SpotifyI18n.t("Shuffle+ works on playlists, albums & Liked Songs",
                        "Shuffle+ hỗ trợ danh sách phát, album và Bài hát đã thích"));
            }
        }

        private void listPlaylist() {
            SpotifyPlayerBridge.call(SpotifyEsperanto.PLAYLIST, "Get",
                    SpotifyEsperanto.playlistGet(contextUri, uris.size(), PAGE_SIZE), new SpotifyPlayerBridge.Result() {
                        @Override public void done(byte[] body) {
                            try {
                                SpotifyEsperanto.PlaylistPage page = SpotifyEsperanto.parsePlaylistGet(body);
                                if (page.loading && retries++ < 3) {
                                    SpotifyPlayerBridge.postDelayed(ShuffleRun.this::listPlaylist, 1000L);
                                    return;
                                }
                                uris.addAll(page.uris);
                                if (!page.uris.isEmpty() && uris.size() < page.length) {
                                    listPlaylist();
                                } else {
                                    playShuffled();
                                }
                            } catch (IOException e) {
                                SpotifyLogger.warn("Shuffle+ playlist parse failed", e);
                            }
                        }
                        @Override public void failed(String reason) {
                            toast("Shuffle+: " + reason);
                        }
                    });
        }

        private void playShuffled() {
            if (uris.isEmpty()) {
                toast(SpotifyI18n.t("No songs found to shuffle", "Không tìm thấy bài hát để xáo trộn"));
                return;
            }
            fisherYates(uris, random);
            List<String> ordered = applyRecentCooldown(
                    uris, loadPlayedMap(context), System.currentTimeMillis(), SpotifySettings.getShuffleCooldownHours());
            POSITIONS.clear();
            queuedEnd = 0;
            SpotifyPlayerBridge.call(SpotifyEsperanto.CONTEXT_PLAYER, "Play",
                    SpotifyEsperanto.playOrder(contextUri, ordered, 0), new SpotifyPlayerBridge.Result() {
                        @Override public void done(byte[] body) {
                            try {
                                int err = SpotifyEsperanto.parseResult(body);
                                if (err == SpotifyEsperanto.FORBIDDEN) {
                                    toast(SpotifyI18n.t("Spotify refused Shuffle+ (account tier restriction)",
                                            "Spotify từ chối Shuffle+ (giới hạn của gói tài khoản)"));
                                    return;
                                }
                                toast(SpotifyI18n.t("Shuffle+: queued " + ordered.size() + " tracks",
                                        "Shuffle+: đã xáo trộn ngẫu nhiên " + ordered.size() + " bài"));
                                int firstBatch = Math.min(1 + QUEUED_COUNT, ordered.size());
                                rememberOrder(contextUri, ordered, firstBatch);
                            } catch (IOException e) {
                                SpotifyLogger.warn("Shuffle+ Play result parse failed", e);
                            }
                        }
                        @Override public void failed(String reason) {
                            toast("Shuffle+: " + reason);
                        }
                    });
        }

        private void toast(String msg) {
            MAIN.post(() -> {
                try {
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            });
        }
    }
}
