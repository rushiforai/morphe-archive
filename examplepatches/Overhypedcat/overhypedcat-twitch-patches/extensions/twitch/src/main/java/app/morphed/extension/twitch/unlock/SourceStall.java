package app.morphed.extension.twitch.unlock;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * How long the unlocked stream's playlist was read with nothing new in it, past the segments' own step: the streamer's
 * side stalling, so the player waiting then isn't the VPN's doing. A slow server reads the playlist late, but with new
 * segments each time, so this stays near 0 then. Not counted while an ad is in the playlist: Twitch's playlist stands
 * still a few seconds as it puts one in.
 */
final class SourceStall {
    static final long STEP_MS = 2_500; // nothing new longer than this (segments come every 2 s) is a stall
    static final long KEPT_MS = 60_000; // stalls are remembered this long
    static final long READ_MS = 6_000; // a playlist not read this long is no longer the player's

    private static final class Playlist {
        String newest;
        long newestAt;
        long sameAt;
        final ArrayDeque<long[]> stalls = new ArrayDeque<>(); // {at, ms}
    }

    private final Map<String, Playlist> playlists = new HashMap<>();

    /** A media playlist was read: its newest segment (null: none), and whether an ad is in it. */
    synchronized void read(String key, String newest, boolean ad, long now) {
        Playlist playlist = playlists.get(key);
        if (playlist == null) {
            playlist = new Playlist();
            playlists.put(key, playlist);
        }
        if (newest != null && !newest.equals(playlist.newest)) {
            long stalled = playlist.sameAt - playlist.newestAt - STEP_MS;
            if (playlist.newest != null && stalled > 0 && !ad) playlist.stalls.add(new long[]{now, stalled});
            playlist.newest = newest;
            playlist.newestAt = now;
        }
        playlist.sameAt = now;
        while (!playlist.stalls.isEmpty() && now - playlist.stalls.peekFirst()[0] > KEPT_MS) playlist.stalls.pollFirst();
        for (Iterator<Playlist> it = playlists.values().iterator(); it.hasNext(); ) {
            if (now - it.next().sameAt > KEPT_MS) it.remove();
        }
    }

    /** The most stalling of a playlist read lately within the last windowMs, the stretch still going on included. */
    synchronized long stalledMs(long windowMs, long now) {
        long most = 0;
        for (Playlist playlist : playlists.values()) {
            if (now - playlist.sameAt >= READ_MS || playlist.newest == null) continue;
            long ms = 0;
            for (long[] stall : playlist.stalls) if (stall[0] > now - windowMs) ms += stall[1];
            ms += Math.max(0, playlist.sameAt - playlist.newestAt - STEP_MS);
            most = Math.max(most, ms);
        }
        return most;
    }

    synchronized void clear() {
        playlists.clear();
    }
}
