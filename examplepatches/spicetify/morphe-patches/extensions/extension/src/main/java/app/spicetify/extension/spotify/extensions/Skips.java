package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.text.format.DateUtils;
import android.util.Log;
import android.widget.EditText;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The one engine behind the auto-skip extensions. While any of them is on, it asks each once per play
 * of a song whether to skip it, and watches the clock for one that skips partway through.
 * <p>
 * It skips a play at most once, and only while it plays. Going back to a song a rule skipped lets it
 * play. Ads and episodes are left alone, and so are trashed songs, which Trash Bin skips itself. After
 * {@link #MAX_IN_A_ROW} songs skipped by the rules in a row the next one plays, and it says so; skips
 * at a time give up as Trash Bin does.
 * <p>
 * Threading: states arrive on the bridge thread, and switches, sheets and menus call from the UI thread,
 * so every method that touches the play's fields is synchronized on this class.
 */
final class Skips {
    /** {@link Rule#reason}'s answer while it can't tell yet: it's asked again at the song's next state. */
    static final String UNDECIDED = "";
    static final int MAX_IN_A_ROW = 10;
    /** A song left within this much of its length ran to its end, crossfade included. */
    static final long END_MARGIN_MILLIS = 15_000;
    private static final int REMEMBERED = 20;

    private static final PlayerBridge.StateListener LISTENER = Skips::onState;
    /** For skips at a time, which a position Spotify got wrong could otherwise repeat on every song. */
    private static final TrashBin.Guard TIMED = new TrashBin.Guard();
    /** The plays the rules skipped, newest first, so going back to one lets it play. */
    private static final ArrayDeque<String> SKIPPED = new ArrayDeque<>();

    // The play being judged, guarded by Skips.class.
    private static Esperanto.PlayerState last;
    private static String play;
    private static boolean decided; // the rules judged it
    private static boolean wentBack; // the user went back to it, so the rules aren't asked
    private static boolean skipped; // here, or by Trash Bin
    private static boolean ruledOut; // a rule skipped it
    private static boolean spared; // no skip at a time
    private static int inARow; // plays in a row the rules skipped
    private static int timer; // the latest skip waiting for its time; an older one does nothing

    /** An extension with a rule for skipping songs. */
    abstract static class Rule extends Port {
        /** Whether its skips show a toast, as its desktop extension shows a notification. */
        private final boolean announces;

        Rule(String id, String source, String title, String description, boolean announces) {
            super(id, source, title, description);
            this.announces = announces;
        }

        /** Why to skip the song that's starting, null to let it play, or {@link #UNDECIDED}. */
        String reason(Context context, Esperanto.PlayerState state) {
            return null;
        }

        /** The position, in ms, at which to skip the song, or -1 for never. */
        long skipAt(Context context, Esperanto.PlayerState state) {
            return -1;
        }

        @Override
        void onSwitch(Context context, boolean on) {
            switched(context);
        }
    }

    private Skips() {}

    private static synchronized void switched(Context context) {
        if (rules(context).isEmpty()) {
            PlayerBridge.removeStateListener(LISTENER);
            reset();
            return;
        }
        PlayerBridge.addStateListener(LISTENER);
        again(); // the stream may be open for another listener, and then no new state comes for this song
    }

    /** Judges the song that's playing afresh, after a switch or a setting. */
    static synchronized void again() {
        current(true);
    }

    /** Asks the rules still waiting on a list or an answer about the playing song again, now it's here. */
    static synchronized void retry() {
        current(false);
    }

    private static void current(boolean changed) {
        Context context = Extensions.appContext();
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (context != null && state != null && !rules(context).isEmpty()) judge(state, changed);
    }

    /** Lets the song that's playing run past any time it would be skipped at. */
    static synchronized void spare() {
        spared = true;
    }

    static synchronized void onState(Esperanto.PlayerState state) {
        judge(state, false);
    }

    /** {@code changed} says the switches or settings did, so the rules are asked about this play again. */
    private static void judge(Esperanto.PlayerState state, boolean changed) {
        Context context = Extensions.appContext();
        if (context == null || state.trackUri == null) return;
        try {
            String key = state.trackUri + " " + state.trackUid;
            boolean first = play == null; // the engine just started watching, in the middle of this song
            if (!key.equals(play)) startPlay(key);
            last = state;
            timer++; // a skip waiting on an older state is stale now
            if (skipped || state.advertisement || state.episode) return;
            // Trash Bin skips its own songs, and a second skip would pass over the song after one.
            // isSongTrashed also loads the trash, which shouldSkip counts on.
            if (Extensions.isOn(context, Extensions.TRASH_BIN)
                    && (TrashBin.isSongTrashed(state.trackUri) || TrashBin.shouldSkip(state))) {
                skipped = true;
                return;
            }
            List<Rule> rules = rules(context);
            long now = System.currentTimeMillis();
            if (changed) decided = false;
            // A time already passed when it's turned on or set, or while paused, doesn't skip this play.
            if (first || changed || state.paused) spareIfPassed(context, rules, state, now);
            if (state.paused) return;
            if (!decided && !wentBack && byRules(context, rules, state)) return;
            byTime(context, rules, state, now);
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't judge the song for a skip", e);
            for (Rule rule : rules(context)) Extensions.status(rule.id, "Couldn't check the song: " + e);
        }
    }

    private static void startPlay(String key) {
        // The user went back to a skipped song when the one before it was cut short, and not by a skip.
        // After one that ran to its end, it's a list on repeat.
        wentBack = key.equals(SKIPPED.peek()) && !skipped && last != null && last.duration > 0
                && last.positionAt(System.currentTimeMillis()) < last.duration - END_MARGIN_MILLIS;
        if (wentBack) SKIPPED.pop();
        if (!ruledOut) inARow = 0; // the song being left played, which ends a run of skips
        play = key;
        decided = skipped = ruledOut = spared = false;
    }

    private static boolean byRules(Context context, List<Rule> rules, Esperanto.PlayerState state) {
        boolean undecided = false;
        for (Rule rule : rules) {
            String reason = rule.reason(context, state);
            if (reason == null) continue;
            if (reason.isEmpty()) {
                undecided = true;
                continue;
            }
            decided = true;
            if (inARow == MAX_IN_A_ROW) {
                giveUp(context, rule, MAX_IN_A_ROW + " songs in a row");
                return false;
            }
            inARow++;
            ruledOut = true;
            SKIPPED.remove(play);
            SKIPPED.push(play);
            if (SKIPPED.size() > REMEMBERED) SKIPPED.removeLast();
            skip(context, rule, state, reason);
            return true;
        }
        decided = !undecided;
        return false;
    }

    private static void byTime(Context context, List<Rule> rules, Esperanto.PlayerState state, long now) {
        if (spared) return;
        for (Rule rule : rules) {
            long at = rule.skipAt(context, state);
            if (at < 0) continue;
            long left = at - state.positionAt(now);
            if (left > 0) {
                // At speed 0, such as while it buffers, the next state says when it goes on.
                if (state.playbackSpeed > 0) later((long) Math.ceil(left / state.playbackSpeed));
            } else if (TIMED.allow(now)) {
                skip(context, rule, state, "it reached your time");
            } else {
                spared = true;
                giveUp(context, rule, "5 skips in 10 seconds");
            }
            return;
        }
    }

    private static void spareIfPassed(Context context, List<Rule> rules, Esperanto.PlayerState state, long now) {
        for (Rule rule : rules) {
            long at = rule.skipAt(context, state);
            if (at >= 0 && state.positionAt(now) >= at) spared = true;
        }
    }

    private static void later(long millis) {
        int mine = timer;
        PlayerBridge.postDelayed(() -> {
            synchronized (Skips.class) {
                Esperanto.PlayerState state = PlayerBridge.lastState();
                if (mine == timer && state != null) onState(state);
            }
        }, millis);
    }

    private static void skip(Context context, Rule rule, Esperanto.PlayerState state, String why) {
        skipped = true;
        String line = "Skipped " + (state.title == null ? "a song" : state.title) + ": " + why;
        Plays.skipNext(state, RandomSong.step(body -> {
            if (Esperanto.parseResult(body) == Esperanto.FORBIDDEN) {
                Extensions.status(rule.id, "Spotify refused the skip");
            } else if (rule.announces) {
                RandomSong.tell(context, rule.id, line);
            } else {
                Extensions.status(rule.id, line);
            }
        }, (reason, e) -> Extensions.status(rule.id, "Couldn't skip: " + reason)));
    }

    private static void giveUp(Context context, Rule rule, String after) {
        RandomSong.tell(context, rule.id, rule.title + " stopped skipping after " + after);
    }

    private static void reset() {
        SKIPPED.clear();
        TIMED.reset();
        last = null;
        play = null;
        decided = wentBack = skipped = ruledOut = spared = false;
        inARow = 0;
        timer++;
    }

    /** The rules that are on, in the order Spicetify settings lists them. */
    private static List<Rule> rules(Context context) {
        List<Rule> on = new ArrayList<>();
        for (Port port : Extensions.PORTS) {
            if (port instanceof Rule && Extensions.isOn(context, port.id)) on.add((Rule) port);
        }
        return on;
    }

    // ---- The settings sheets of the skip extensions ----

    /** Runs what a tap does, so a failure becomes the extension's status instead of a crash. */
    static void tap(String id, Runnable work) {
        try {
            work.run();
        } catch (Throwable e) {
            Log.w("Spicetify", "A setting of " + id + " failed", e);
            Extensions.status(id, "Couldn't change that: " + e);
        }
    }

    /**
     * A row showing a setting's value, which opens a sheet to type a new one. {@code save} keeps it, or
     * refuses text it can't read by returning false, and the field then says what it {@code takes}.
     * Saving judges the playing song again.
     */
    static void valueRow(LinearLayout parent, String id, String title, String takes, int inputType,
            Supplier<String> value, Predicate<String> save) {
        LinearLayout holder = SpotifyStyle.column(parent.getContext());
        parent.addView(holder);
        drawValue(holder, id, title, takes, inputType, value, save);
    }

    private static void drawValue(LinearLayout holder, String id, String title, String takes, int inputType,
            Supplier<String> value, Predicate<String> save) {
        Context context = holder.getContext();
        holder.removeAllViews();
        SpotifyStyle.actionRow(holder, title, value.get(), view -> tap(id, () -> {
            EditText input = new EditText(context);
            input.setHint(title);
            input.setInputType(inputType);
            SpotifyStyle.style(input);
            new SpotifySheet(context, title, takes)
                    .view(input)
                    .primary("Save", () -> {
                        boolean[] kept = {true};
                        tap(id, () -> {
                            kept[0] = save.test(input.getText().toString().trim());
                            if (!kept[0]) return;
                            drawValue(holder, id, title, takes, inputType, value, save);
                            again();
                        });
                        if (!kept[0]) {
                            input.requestFocus(); // Android shows an error only on a focused field
                            input.setError(takes);
                        }
                        return kept[0];
                    })
                    .secondary("Cancel")
                    .show();
        }));
    }

    /** "90", "1:30" or "1:02:03" as seconds, or -1. */
    static long seconds(String text) {
        if (!text.matches("\\d{1,6}(:\\d{1,2}){0,2}")) return -1;
        long total = 0;
        for (String part : text.split(":")) total = total * 60 + Long.parseLong(part);
        return total;
    }

    /** Seconds as the player shows a time. */
    static String time(long seconds) {
        return DateUtils.formatElapsedTime(seconds);
    }
}
