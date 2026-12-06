package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
 * Where Spotify locks repeat one for what plays, as it does for autoplay's recommendations, it
 * refuses the command for everyone. There the song loops instead: just before it ends, it seeks
 * back to the start, and if it ran out anyway, a skip back returns to it. Only the locks in
 * {@link #LOOPABLE_LOCKS} loop; any other lock is left alone, and the status line names it.
 * <p>
 * Threading: {@link #onState} arrives on the player bridge thread, switches on the UI thread;
 * {@link Decider} is the one synchronized gate.
 */
public final class KeepRepeatOne {
    /** How long after repeat one goes off on the same song a switch can still follow. */
    static final long SWITCH_WINDOW_MILLIS = 3000;
    /** How long before the end the loop seeks back. */
    static final long SEEK_BEFORE_END_MILLIS = 400;
    /** Locks that are about what plays, not about the account: autoplay and endless recommendations. */
    static final Set<String> LOOPABLE_LOCKS = new HashSet<>(Arrays.asList("autoplay", "endless_context"));

    private static final String SET_REPEATING_TRACK = "SetRepeatingTrack";
    private static final Decider DECIDER = new Decider();
    private static final PlayerBridge.StateListener LISTENER = KeepRepeatOne::onState;

    /** Bumped by each new plan for the loop, so an older scheduled seek does nothing. */
    private static int loopGeneration; // only the bridge thread uses it
    private static volatile int restoredCount;
    private static volatile int loopCount;
    private static volatile String lastProblem;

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
            loopCount = 0;
            lastProblem = null;
            PlayerBridge.post(() -> loopGeneration++);
            return;
        }
        if (!Extensions.isOn(context, Extensions.KEEP_REPEAT_ONE)) return; // lost a race with another switch
        PlayerBridge.addStateListener(LISTENER);
        publishStatus();
        Esperanto.PlayerState state = PlayerBridge.lastState();
        if (state != null) PlayerBridge.post(() -> onState(state));
    }

    /** On the player bridge thread. */
    private static void onState(Esperanto.PlayerState state) {
        try {
            Context context = Extensions.appContext();
            if (context == null || !Extensions.isOn(context, Extensions.KEEP_REPEAT_ONE)) return;
            long now = System.currentTimeMillis();
            String track = state.trackUid != null ? state.trackUid : state.trackUri;
            Action action = DECIDER.onState(track, state.repeatingTrack, state.advertisement,
                    state.repeatTrackLocked, endAt(state, now), now);
            loopGeneration++; // a new state replaces the last plan
            publishStatus();
            switch (action) {
                case RESTORE:
                    restore();
                    break;
                case LOOP:
                    scheduleLoop(state, track, now);
                    break;
                case BACK:
                    send("SkipPrev", Esperanto.skipPrev(), "退回上一首");
                    break;
                default:
            }
        } catch (Throwable e) {
            Log.w("Spicetify", "Keep repeat one couldn't process a player state", e);
        }
    }

    /** When the playing track ends if nothing changes, or {@link Long#MAX_VALUE} when it isn't running. */
    static long endAt(Esperanto.PlayerState state, long now) {
        if (!state.playing || state.paused || state.duration <= 0 || state.position < 0) return Long.MAX_VALUE;
        long measured = state.timestamp > 0 ? state.timestamp : now;
        return measured + (state.duration - state.position);
    }

    /** On the bridge thread: seeks back to the start just before {@code track} ends. */
    private static void scheduleLoop(Esperanto.PlayerState state, String track, long now) {
        long end = endAt(state, now);
        if (end == Long.MAX_VALUE) return; // paused: the next state plans again
        int generation = loopGeneration;
        long delay = Math.max(0, end - SEEK_BEFORE_END_MILLIS - now);
        PlayerBridge.postDelayed(() -> {
            if (generation != loopGeneration) return; // a newer state planned since
            Esperanto.PlayerState last = PlayerBridge.lastState();
            String playing = last == null ? null : last.trackUid != null ? last.trackUid : last.trackUri;
            if (!track.equals(playing)) return;
            loopCount++;
            send("SeekTo", Esperanto.seekToStart(), "從頭重播");
        }, delay);
    }

    private static void send(String command, byte[] body, String what) {
        PlayerBridge.call(Esperanto.CONTEXT_PLAYER, command, body, new PlayerBridge.Result() {
            @Override
            public void done(byte[] answer) {
                try {
                    int error = Esperanto.parseResult(answer);
                    lastProblem = error == Esperanto.OK ? null : "Spotify 拒絕" + what + "（" + command + " " + error + "）";
                    publishStatus();
                } catch (Throwable e) {
                    Log.w("Spicetify", "Keep repeat one couldn't read the result", e);
                }
            }

            @Override
            public void failed(String reason) {
                lastProblem = what + "失敗：" + command + " " + reason;
                publishStatus();
            }
        });
    }

    /** The status line: what the player is doing, how often it worked, and the last problem. */
    private static void publishStatus() {
        StringBuilder line = new StringBuilder(DECIDER.note());
        int count = restoredCount;
        if (count > 0) line.append(" · 已自動開回 ").append(count).append(" 次（").append(commandName()).append("）");
        int loops = loopCount;
        if (loops > 0) line.append(" · 推薦內容重播 ").append(loops).append(" 次");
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

    /** What to do about a state. */
    enum Action {
        NONE,
        /** Turn repeat one back on. */
        RESTORE,
        /** Repeat one is locked here: loop the song by seeking back before it ends. */
        LOOP,
        /** The looped song ran out before the seek: go back to it. */
        BACK,
    }

    /** The wish and the decision, apart from Spotify so tests can drive it with a clock. */
    static final class Decider {
        /** How long after a restore Spotify turning repeat one off again on that song counts as Spotify's reset. */
        static final long RETRY_WINDOW_MILLIS = 5000;
        static final int MAX_RETRIES = 2;
        /** A looped song that changed this close to its end ran out rather than being skipped. */
        static final long RAN_OUT_MARGIN_MILLIS = 2000;

        private boolean wanted;
        private String lastTrack;
        /** When repeat one went off on {@link #lastTrack}, or -1. */
        private long offAt = -1;
        private String restoredTrack;
        private long restoredAt;
        private int retries;
        /** The song being looped where repeat one is locked, and when it would end, or null. */
        private String loopTrack;
        private long loopEndAt = Long.MAX_VALUE;
        /** Until when a skip back to {@link #loopTrack} is on its way, so other songs are ignored. */
        private long backUntil;
        /** What the last state meant, for the status line. */
        private String note = "還沒看到單曲循環開著";

        /** Without the lock details or timing, as before locks were read. */
        synchronized boolean onState(String track, boolean repeatingTrack, boolean advertisement, long now) {
            return onState(track, repeatingTrack, advertisement, null, Long.MAX_VALUE, now) == Action.RESTORE;
        }

        synchronized Action onState(String track, boolean repeatingTrack, boolean advertisement,
                List<String> locks, long endAt, long now) {
            if (track == null || advertisement) return Action.NONE;
            if (repeatingTrack) {
                wanted = true;
                offAt = -1;
                lastTrack = track;
                loopTrack = null;
                note = "單曲循環開著，換歌時會自動開回來";
                return Action.NONE;
            }
            if (!wanted) {
                lastTrack = track;
                return Action.NONE;
            }
            if (locks != null && !locks.isEmpty()) {
                offAt = -1; // Spotify turned it off, not the user, who can't tap a locked button
                if (!LOOPABLE_LOCKS.containsAll(locks)) {
                    lastTrack = track;
                    loopTrack = null;
                    note = "Spotify 鎖住了單曲循環（" + String.join(", ", locks) + "），這裡不處理";
                    return Action.NONE;
                }
                if (loopTrack != null && !track.equals(loopTrack)) {
                    if (now < backUntil) return Action.NONE; // the skip back hasn't landed yet
                    if (now >= loopEndAt - RAN_OUT_MARGIN_MILLIS) {
                        loopEndAt = Long.MAX_VALUE; // until the song is back
                        backUntil = now + SWITCH_WINDOW_MILLIS;
                        note = "推薦內容：歌播完了，退回去重播";
                        return Action.BACK;
                    }
                }
                backUntil = 0;
                lastTrack = track;
                loopTrack = track;
                loopEndAt = endAt;
                note = "推薦內容鎖住了單曲循環，改成播完自動從頭重播";
                return Action.LOOP;
            }
            loopTrack = null;
            if (track.equals(lastTrack)) {
                // Spotify can turn it off again just after the restore arrived: that's its reset, not the user.
                if (track.equals(restoredTrack) && now - restoredAt <= RETRY_WINDOW_MILLIS && retries < MAX_RETRIES) {
                    retries++;
                    restoredAt = now;
                    offAt = -1;
                    note = "Spotify 又關掉了單曲循環，重送第 " + retries + " 次";
                    return Action.RESTORE;
                }
                if (offAt < 0) {
                    offAt = now; // wait for the next song to tell a tap from a switch
                    note = "單曲循環關了，等著看是不是換歌";
                }
                return Action.NONE;
            }
            lastTrack = track;
            boolean turnedOff = offAt >= 0 && now - offAt > SWITCH_WINDOW_MILLIS;
            offAt = -1;
            if (turnedOff) {
                wanted = false;
                note = "你關掉了單曲循環，等你再打開";
                return Action.NONE;
            }
            restoredTrack = track;
            restoredAt = now;
            retries = 0;
            note = "偵測到換歌，正在開回單曲循環";
            return Action.RESTORE;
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
            loopTrack = null;
            loopEndAt = Long.MAX_VALUE;
            backUntil = 0;
            note = "還沒看到單曲循環開著";
        }
    }
}
