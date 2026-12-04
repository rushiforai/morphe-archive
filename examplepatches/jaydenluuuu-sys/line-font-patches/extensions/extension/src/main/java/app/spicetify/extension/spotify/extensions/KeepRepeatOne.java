package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;

/**
 * Keep repeat one: Spotify turns repeat one off when the user switches songs (next, previous, or
 * tapping another song). While the user wants repeat one, this turns it back on for the new song.
 * <p>
 * It reads the user's wish from the player state: repeat one seen on means wanted. Repeat one seen
 * off on the same song is either the user tapping the repeat button or the first half of a switch,
 * so the decision waits for the next song: one that arrives within {@link #SWITCH_WINDOW_MILLIS}
 * was a switch, and gets repeat one back; one that arrives later played on its own after the user
 * turned repeat one off, and ends the wish. A new song that arrives with repeat one already off
 * and no such wait was a switch too.
 * <p>
 * Threading: {@link #onState} arrives on the player bridge thread, switches on the UI thread;
 * {@link Decider} is the one synchronized gate.
 */
public final class KeepRepeatOne {
    /** How long after repeat one goes off on the same song a switch can still follow. */
    static final long SWITCH_WINDOW_MILLIS = 3000;

    private static final String SET_REPEATING_TRACK = "SetRepeatingTrack";
    private static final Decider DECIDER = new Decider();
    private static final PlayerBridge.StateListener LISTENER = KeepRepeatOne::onState;

    private KeepRepeatOne() {}

    static void register() {
        Extensions.onSwitch(Extensions.KEEP_REPEAT_ONE, KeepRepeatOne::onSwitch);
    }

    private static void onSwitch(Context context, boolean on) {
        if (!on) {
            PlayerBridge.removeStateListener(LISTENER);
            DECIDER.reset();
            workingCommand = -1;
            restoredCount = 0;
            lastProblem = null;
            return;
        }
        if (!Extensions.isOn(context, Extensions.KEEP_REPEAT_ONE)) return; // lost a race with another switch
        PlayerBridge.addStateListener(LISTENER);
        publishStatus();
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state != null) onState(state);
    }

    /** On the player bridge thread. */
    private static void onState(Esperanto.PlayerState state) {
        try {
            Context context = Extensions.appContext();
            if (context == null || !Extensions.isOn(context, Extensions.KEEP_REPEAT_ONE)) return;
            String track = state.trackUid != null ? state.trackUid : state.trackUri;
            boolean restore = DECIDER.onState(track, state.repeatingTrack, state.advertisement, System.currentTimeMillis());
            publishStatus();
            if (restore) restore();
        } catch (Throwable e) {
            Log.w("Spicetify", "Keep repeat one couldn't process a player state", e);
        }
    }

    private static volatile int restoredCount;
    private static volatile String lastProblem;

    /** The status line: what the player is doing, how many restores worked, and the last problem. */
    private static void publishStatus() {
        StringBuilder line = new StringBuilder(DECIDER.note());
        int count = restoredCount;
        if (count > 0) line.append(" · 已自動開回 ").append(count).append(" 次（").append(commandName()).append("）");
        String problem = lastProblem;
        if (problem != null) line.append(" · 最後的問題：").append(problem);
        Extensions.status(Extensions.KEEP_REPEAT_ONE, line.toString());
    }

    private static String commandName() {
        int index = workingCommand;
        return index >= 0 ? COMMANDS[index] : "?";
    }

    /**
     * The commands that turn repeat one on, in the order tried: 9.2.4.2644 has {@code SetOptions};
     * {@code SetRepeatingTrack} is the older, single-purpose one. The first that works is remembered.
     */
    static final String[] COMMANDS = {"SetOptions", SET_REPEATING_TRACK};
    private static volatile int workingCommand = -1;

    static byte[] commandBody(int index) {
        return index == 0 ? Esperanto.setOptionsRepeatOne() : Esperanto.setRepeatingTrack(true);
    }

    private static void restore() {
        int known = workingCommand;
        restore(known >= 0 ? known : 0, known >= 0);
    }

    /** Sends command {@code index}; when it fails and {@code last} is false, tries the next one. */
    private static void restore(int index, boolean last) {
        String command = COMMANDS[index];
        boolean finalTry = last || index == COMMANDS.length - 1;
        PlayerBridge.call(Esperanto.CONTEXT_PLAYER, command, commandBody(index), new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                try {
                    int error = Esperanto.parseResult(body);
                    if (error == Esperanto.OK) {
                        workingCommand = index;
                        restoredCount++;
                        lastProblem = null;
                    } else {
                        lastProblem = "Spotify 拒絕 " + command + "（" + error + "）";
                    }
                    publishStatus();
                } catch (Throwable e) {
                    Log.w("Spicetify", "Keep repeat one couldn't read the result", e);
                }
            }

            @Override
            public void failed(String reason) {
                if (!finalTry) {
                    restore(index + 1, false);
                    return;
                }
                if (workingCommand == index) workingCommand = -1; // try them all again next time
                lastProblem = command + " 失敗：" + reason;
                publishStatus();
            }
        });
    }

    /** The wish and the decision, apart from Spotify so tests can drive it with a clock. */
    static final class Decider {
        /** How long after a restore Spotify turning repeat one off again on that song counts as Spotify's reset. */
        static final long RETRY_WINDOW_MILLIS = 5000;
        static final int MAX_RETRIES = 2;

        private boolean wanted;
        private String lastTrack;
        /** When repeat one went off on {@link #lastTrack}, or -1. */
        private long offAt = -1;
        private String restoredTrack;
        private long restoredAt;
        private int retries;
        /** What the last state meant, for the status line. */
        private String note = "還沒看到單曲循環開著";

        /** True when repeat one should be turned back on. */
        synchronized boolean onState(String track, boolean repeatingTrack, boolean advertisement, long now) {
            if (track == null || advertisement) return false;
            if (repeatingTrack) {
                wanted = true;
                offAt = -1;
                lastTrack = track;
                note = "單曲循環開著，換歌時會自動開回來";
                return false;
            }
            if (!wanted) {
                lastTrack = track;
                return false;
            }
            if (track.equals(lastTrack)) {
                // Spotify can turn it off again just after the restore arrived: that's its reset, not the user.
                if (track.equals(restoredTrack) && now - restoredAt <= RETRY_WINDOW_MILLIS && retries < MAX_RETRIES) {
                    retries++;
                    restoredAt = now;
                    offAt = -1;
                    note = "Spotify 又關掉了單曲循環，重送第 " + retries + " 次";
                    return true;
                }
                if (offAt < 0) {
                    offAt = now; // wait for the next song to tell a tap from a switch
                    note = "單曲循環關了，等著看是不是換歌";
                }
                return false;
            }
            lastTrack = track;
            boolean turnedOff = offAt >= 0 && now - offAt > SWITCH_WINDOW_MILLIS;
            offAt = -1;
            if (turnedOff) {
                wanted = false;
                note = "你關掉了單曲循環，等你再打開";
                return false;
            }
            restoredTrack = track;
            restoredAt = now;
            retries = 0;
            note = "偵測到換歌，正在開回單曲循環";
            return true;
        }

        synchronized String note() {
            return note;
        }

        synchronized void reset() {
            wanted = false;
            lastTrack = null;
            offAt = -1;
            restoredTrack = null;
            retries = 0;
            note = "還沒看到單曲循環開著";
        }
    }
}
