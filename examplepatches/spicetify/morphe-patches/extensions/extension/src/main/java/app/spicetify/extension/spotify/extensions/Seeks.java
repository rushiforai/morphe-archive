package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

/**
 * The one engine behind Loopy Loop and Skip song part: while either is on, it moves the playing song once it
 * reaches a point one of them marked. It moves only while the song plays, never in an ad, and only when the
 * player allows seeking. Moves that keep coming back give up after 5 in 10 seconds, as Trash Bin's skips do.
 * <p>
 * The state stream only sends changes, so a move that's still ahead waits on a timer.
 * <p>
 * Threading: states arrive on the bridge thread, and switches and menus call from the UI thread, so every
 * method that touches the fields is synchronized on this class.
 */
final class Seeks {
    /** A state can still show the old position for this long after a seek, which mustn't send it again. */
    private static final long SETTLE_MILLIS = 1000;
    private static final PlayerBridge.StateListener LISTENER = Seeks::onState;
    private static final TrashBin.Guard GUARD = new TrashBin.Guard();

    private static String play;
    private static boolean gaveUp;
    private static long sentTo = -1;
    private static long sentAt;
    private static int timer; // the latest move waiting for its time; an older one does nothing

    /** An extension that moves within songs. */
    abstract static class Rule extends Port {
        Rule(String id, String source, String title, String description) {
            super(id, source, title, description);
        }

        /** Its moves in the song of {@code state}, as {from, until, to} in ms: from [from, until) it goes to {@code to}. */
        abstract List<long[]> moves(Context context, Esperanto.PlayerState state);

        @Override
        void onSwitch(Context context, boolean on) {
            switched(context);
        }
    }

    private Seeks() {}

    private static synchronized void switched(Context context) {
        if (rules(context).isEmpty()) {
            PlayerBridge.removeStateListener(LISTENER);
            GUARD.reset();
            play = null;
            timer++;
            return;
        }
        PlayerBridge.addStateListener(LISTENER);
        again(); // the stream may be open for another listener, and then no new state comes for this song
    }

    /** Looks at the playing song again, after a switch or a new mark. */
    static synchronized void again() {
        Context context = Extensions.appContext();
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (context != null && state != null && !rules(context).isEmpty()) onState(state);
    }

    static synchronized void onState(Esperanto.PlayerState state) {
        Context context = Extensions.appContext();
        if (context == null || state.trackUri == null) return;
        timer++; // a move waiting on an older state is stale now
        try {
            String key = state.trackUri + " " + state.trackUid;
            if (!key.equals(play)) {
                play = key;
                gaveUp = false;
                sentTo = -1;
            }
            if (gaveUp || state.paused || state.advertisement) return;
            long now = System.currentTimeMillis();
            long position = state.positionAt(now);
            long next = Long.MAX_VALUE;
            for (Rule rule : rules(context)) {
                for (long[] move : rule.moves(context, state)) {
                    if (position >= move[0] && position < move[1]) {
                        move(context, rule, state, move[2], now);
                        return;
                    }
                    if (move[0] > position) next = Math.min(next, move[0]);
                }
            }
            // At speed 0, such as while it buffers, the next state says when it goes on.
            if (next != Long.MAX_VALUE && state.playbackSpeed > 0) {
                later((long) Math.ceil((next - position) / state.playbackSpeed));
            }
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't check the song for a seek", e);
            for (Rule rule : rules(context)) Extensions.status(rule.id, "Couldn't check the song: " + e);
        }
    }

    private static void move(Context context, Rule rule, Esperanto.PlayerState state, long to, long now) {
        String why = PlayerCommand.refused(state.noSeeking, "seeking");
        if (why != null) {
            Extensions.status(rule.id, why);
            return;
        }
        if (to == sentTo && now - sentAt < SETTLE_MILLIS) {
            later(SETTLE_MILLIS);
            return;
        }
        if (!GUARD.allow(now)) {
            gaveUp = true;
            RandomSong.tell(context, rule.id, rule.title + " stopped after 5 seeks in 10 seconds");
            return;
        }
        sentTo = to;
        sentAt = now;
        PlayerCommand.seek(state, to, PlayerCommand.answer(
                () -> Extensions.status(rule.id, "Moved to " + clock(to)),
                reason -> Extensions.status(rule.id, "Couldn't seek: " + reason)));
    }

    private static void later(long millis) {
        int mine = timer;
        PlayerBridge.postDelayed(() -> {
            synchronized (Seeks.class) {
                Esperanto.PlayerState state = PlayerBridge.lastState();
                if (mine == timer && state != null) onState(state);
            }
        }, millis);
    }

    /** The rules that are on, in the order Spicetify settings lists them. */
    private static List<Rule> rules(Context context) {
        List<Rule> on = new ArrayList<>();
        for (Port port : Extensions.PORTS) {
            if (port instanceof Rule && Extensions.isOn(context, port.id)) on.add((Rule) port);
        }
        return on;
    }

    /** A time in ms as the player shows it. */
    static String clock(long millis) {
        return Skips.time(millis / 1000);
    }

    /** The state of the song {@code uri} while it's the one playing and isn't an ad, else null. */
    static Esperanto.PlayerState playing(String uri) {
        Esperanto.PlayerState state = PlayerBridge.lastState();
        return state != null && uri.equals(state.trackUri) && !state.advertisement ? state : null;
    }
}
