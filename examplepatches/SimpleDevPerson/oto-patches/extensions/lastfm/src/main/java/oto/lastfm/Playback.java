package oto.lastfm;

import android.app.Service;
import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

public final class Playback {
    private static Playback active;
    private final Service service;
    private final Handler handler;
    private final LastFm manager;
    private final Listening listening = new Listening();
    private final Method song;
    private final Method position;
    private final Method playing;
    private final Field reason;
    private final Runnable tick = this::tick;
    private String trackPath;
    private String accountId;
    private Listening.Track currentTrack;
    private boolean announced;
    private boolean closed;

    public static void attach(Service service) {
        try {
            Playback playback = new Playback(service);
            synchronized (Playback.class) { active = playback; }
            playback.handler.post(playback.tick);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // A service that has not finished starting does not supply playback data.
        }
    }

    public static void detach(Service service) {
        Playback playback = find(service);
        if (playback == null) return;
        synchronized (Playback.class) { if (active == playback) active = null; }
        synchronized (playback) {
            playback.closed = true;
            playback.handler.removeCallbacks(playback.tick);
            playback.manager.clearNowPlaying();
        }
    }

    public static void event(Service service, String action) {
        if (!"com.piyush.music.metachanged".equals(action) && !"com.piyush.music.playstatechanged".equals(action)) return;
        Playback playback = find(service);
        if (playback == null) return;
        try {
            boolean newPlay = false;
            if ("com.piyush.music.metachanged".equals(action)) {
                String cause = ((Enum<?>) playback.reason.get(service)).name();
                newPlay = !cause.equals("UNKNOWN") && !cause.equals("RESTORE");
            }
            playback.observe(newPlay);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The player can be changing engines while a callback arrives.
        }
    }

    public static void seek(Service service) {
        Playback playback = find(service);
        if (playback != null) {
            synchronized (playback) { playback.listening.discontinuity(); }
        }
    }

    public static void favorite(Context context, Object song, boolean liked) {
        try {
            LastFm manager = LastFm.get(context);
            if (song != null && manager.options.syncFavorites) manager.favorite(track(song), liked);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Local favorites do not depend on the remote profile.
        }
    }

    private static synchronized Playback find(Service service) {
        return active != null && active.service == service ? active : null;
    }

    private Playback(Service service) throws ReflectiveOperationException {
        this.service = service;
        Class<?> type = service.getClass();
        song = type.getMethod("a\u030b");
        position = type.getMethod("a\u0310");
        playing = type.getMethod("a\u0314");
        reason = type.getField("a\u0332");
        handler = (Handler) type.getField("a\u0330").get(service);
        manager = LastFm.get(service);
    }

    private void tick() {
        try {
            observe(false);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Native state can change between the metadata and position reads.
        }
        synchronized (this) {
            if (!closed) handler.postDelayed(tick, 500);
        }
    }

    private synchronized void observe(boolean newPlay) throws ReflectiveOperationException {
        if (closed) return;
        LastFm.Account account = manager.account;
        String currentAccount = account.linked() && account.enabled ? account.id() : null;
        if (currentAccount == null) {
            if (accountId != null) {
                listening.start(null);
                manager.clearNowPlaying();
            }
            accountId = trackPath = null;
            return;
        }
        Object current = song.invoke(service);
        if (current == null) return;
        Class<?> type = current.getClass();
        String path = (String) type.getMethod("getPath").invoke(current);
        if (newPlay || !Objects.equals(path, trackPath) || !currentAccount.equals(accountId)) {
            currentTrack = track(current);
            listening.start(currentTrack);
            manager.clearNowPlaying();
            announced = false;
            accountId = currentAccount;
            trackPath = path;
        }
        boolean isPlaying = (boolean) playing.invoke(service);
        int currentPosition = (int) position.invoke(service);
        ScrobbleOptions options = manager.options;
        if (!announced && options.nowPlaying && isPlaying && currentPosition >= 0) {
            announced = true;
            manager.nowPlaying(accountId, currentTrack);
        }
        Listening.Play qualified = listening.sample(SystemClock.elapsedRealtime(), System.currentTimeMillis(),
                currentPosition, isPlaying, options);
        if (qualified != null) manager.enqueue(accountId, qualified);
    }

    private static Listening.Track track(Object song) throws ReflectiveOperationException {
        Class<?> type = song.getClass();
        return new Listening.Track((String) type.getMethod("getArtistName").invoke(song),
                (String) type.getMethod("getTitle").invoke(song), (String) type.getMethod("getAlbumName").invoke(song),
                (String) type.getMethod("getAlbumArtist").invoke(song), (long) type.getMethod("getDuration").invoke(song));
    }
}
