package app.spicetify.extension.spotify.extensions;

import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Queue Time, after Theblockbuster1's desktop extension: how long the queue still plays, in its sheet. As desktop
 * does, it adds the rest of the playing song to the songs after it, up to where the playing list ends (the
 * delimiter; Spotify's own suggestions come after it).
 */
final class QueueTime extends Port {
    static final String ID = "queue_time";
    /** The most songs read from the queue. */
    static final int MOST = 500;
    private static final String DELIMITER = "spotify:delimiter";

    QueueTime() {
        super(ID, "Theblockbuster1/spicetify-extensions/QueueTime/QueueTime.js", "Queue Time",
                "See here how long the queue still plays.");
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout holder = SpotifyStyle.column(rows.getContext());
        whileOn.addView(holder);
        if (Extensions.isOn(rows.getContext(), ID)) read(holder);
        else draw(holder, "Tap to work it out");
    }

    private static void draw(LinearLayout holder, String line) {
        holder.removeAllViews();
        SpotifyStyle.actionRow(holder, "Time left in the queue", line, view -> Skips.tap(ID, () -> read(holder)));
        LocalData.describeLastRow(holder, "Time left in the queue", line);
    }

    private static void read(LinearLayout holder) {
        draw(holder, "Reading the queue");
        Handler main = new Handler(Looper.getMainLooper());
        timeLeft(line -> {
            Extensions.status(ID, line);
            main.post(() -> Skips.tap(ID, () -> draw(holder, line)));
        });
    }

    /** Tells {@code done}, on the bridge thread, how long the queue still plays, or why it can't tell. */
    static void timeLeft(Consumer<String> done) {
        RandomSong.Failure failed = (reason, e) -> done.accept("Couldn't read the queue: " + reason);
        PlayerBridge.Result read = RandomSong.step(body -> add(Esperanto.parseState(body), done, failed), failed);
        PlayerBridge.post(() -> PlayerBridge.first(Esperanto.CONTEXT_PLAYER, "GetState", Esperanto.getState(MOST), read));
    }

    private static void add(Esperanto.PlayerState state, Consumer<String> done, RandomSong.Failure failed) {
        if (state.trackUri == null) {
            done.accept("Nothing is playing");
            return;
        }
        String why = PlayerCommand.refused(state.noQueueView, "seeing the queue");
        if (why != null) {
            done.accept(why);
            return;
        }
        long known = Math.max(0, state.duration - state.positionAt(System.currentTimeMillis()));
        int songs = 0;
        boolean ended = false;
        List<String> missing = new ArrayList<>(); // songs the state gives no length for
        for (Esperanto.QueuedTrack track : state.next) {
            if (DELIMITER.equals(track.uri)) {
                ended = true;
                break;
            }
            songs++;
            Catalog.Song local = track.duration > 0 || track.uri == null ? null : Catalog.local(track.uri);
            if (track.duration > 0) known += track.duration;
            else if (local != null) known += local.millis;
            else missing.add(track.uri);
        }
        String start = !ended && state.next.size() >= MOST ? "At least " : "";
        List<String> asked = new ArrayList<>();
        for (String uri : missing) {
            if (uri != null && uri.startsWith("spotify:track:") && asked.size() < LibraryRead.SONG_BATCH) asked.add(uri);
        }
        long read = known;
        int count = songs;
        if (asked.isEmpty()) {
            done.accept(start + line(read, count, missing.size()));
            return;
        }
        PlayerBridge.call(Esperanto.METADATA, "MultigetEntity", Catalog.multiget(asked), RandomSong.step(answer -> {
            Map<String, Long> lengths = new HashMap<>();
            for (Catalog.Song song : Catalog.songs(answer)) lengths.put(song.uri, song.millis);
            long total = read;
            int unknown = 0;
            for (String uri : missing) {
                Long millis = lengths.get(uri);
                if (millis != null && millis > 0) total += millis;
                else unknown++;
            }
            done.accept(start + line(total, count, unknown));
        }, failed));
    }

    private static String line(long millis, int songs, int unknown) {
        String line = Skips.time(millis / 1000) + " left, " + LocalData.count(songs, "song") + " after this one";
        return unknown == 0 ? line : line + " (not counting " + unknown + " of unknown length)";
    }
}
