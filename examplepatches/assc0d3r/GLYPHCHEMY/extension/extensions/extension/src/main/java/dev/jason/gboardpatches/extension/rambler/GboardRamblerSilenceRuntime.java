package dev.jason.gboardpatches.extension.rambler;

import android.os.SystemClock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.LongSupplier;

/** Tracks Rambler speech levels and suppresses repeated stop requests for one session. */
public final class GboardRamblerSilenceRuntime {
    static final int GAP_LEVEL = 5;
    static final int LEVEL_WINDOW_SIZE = 48;
    static final int QUIET_PERCENTILE = 20;
    static final int ABOVE_NOISE_LEVEL = 8;
    static final int INITIAL_SPEECH_LEVEL = 50;
    static final long RESTART_INTERVAL_MS = 250L;

    private static final Object LOCK = new Object();
    private static final LongSupplier SYSTEM_CLOCK =
            GboardRamblerSilenceRuntime::systemNow;
    private static final ArrayDeque<Integer> recentLevels =
            new ArrayDeque<Integer>(LEVEL_WINDOW_SIZE);

    private static volatile LongSupplier clock = SYSTEM_CLOCK;
    private static boolean sessionActive;
    private static boolean ramblerSession;
    private static boolean stopSent;
    private static int armedSeconds;
    private static long lastRestartMs;
    private static long lastAudioReadMs;
    private static long lastAudioSpeechMs;
    private static boolean audioSpeechSeen;

    private GboardRamblerSilenceRuntime() {
    }

    /** Starts a session and returns the selected timeout, or zero when it is off. */
    public static long onSessionStart(boolean rambler, String rawSeconds) {
        int seconds = parseSeconds(rawSeconds);
        synchronized (LOCK) {
            sessionActive = true;
            ramblerSession = rambler;
            stopSent = false;
            armedSeconds = rambler ? seconds : 0;
            lastRestartMs = 0L;
            lastAudioReadMs = 0L;
            lastAudioSpeechMs = 0L;
            audioSpeechSeen = false;
            recentLevels.clear();
        }
        GboardRamblerAudioRuntime.reset();
        return rambler ? seconds : 0L;
    }

    static boolean shouldObserveAudio() {
        synchronized (LOCK) {
            return sessionActive && ramblerSession && !stopSent && armedSeconds > 0;
        }
    }

    static void onAudioRead(long now, boolean speechDetected) {
        synchronized (LOCK) {
            if (!sessionActive || !ramblerSession || stopSent || armedSeconds <= 0) {
                return;
            }
            lastAudioReadMs = now;
            if (speechDetected) {
                audioSpeechSeen = true;
                lastAudioSpeechMs = now;
            }
        }
    }

    /** Returns true when the voice timeout should restart for detected speech. */
    public static boolean onSpeechLevel(boolean rambler, int level) {
        if (!rambler) {
            return false;
        }
        synchronized (LOCK) {
            if (!sessionActive || !ramblerSession || stopSent || armedSeconds <= 0) {
                return false;
            }

            long now = safeNow();
            if (now - lastAudioReadMs < 1_000L && audioSpeechSeen) {
                if (now - lastAudioSpeechMs >= 500L
                        || lastRestartMs != 0L
                        && now - lastRestartMs < RESTART_INTERVAL_MS) {
                    return false;
                }
                lastRestartMs = now;
                return true;
            }
            if (level >= GAP_LEVEL) {
                if (recentLevels.size() == LEVEL_WINDOW_SIZE) {
                    recentLevels.removeFirst();
                }
                recentLevels.addLast(Integer.valueOf(level));
            }

            int floor = quietFloor();
            boolean speaking = floor < 0
                    ? level >= INITIAL_SPEECH_LEVEL
                    : level >= floor + ABOVE_NOISE_LEVEL;
            if (!speaking || lastRestartMs != 0L
                    && now - lastRestartMs < RESTART_INTERVAL_MS) {
                return false;
            }
            lastRestartMs = now;
            return true;
        }
    }

    /** Allows the first stop in a Rambler session and rejects duplicate stop calls. */
    public static boolean shouldAllowStop(Object ignored) {
        synchronized (LOCK) {
            if (!ramblerSession) {
                return true;
            }
            if (stopSent) {
                return false;
            }
            if (!sessionActive) {
                return true;
            }
            stopSent = true;
            sessionActive = false;
            return true;
        }
    }

    private static int quietFloor() {
        if (recentLevels.isEmpty()) {
            return -1;
        }
        List<Integer> sorted = new ArrayList<Integer>(recentLevels);
        Collections.sort(sorted);
        int index = Math.min(sorted.size() - 1,
                (sorted.size() * QUIET_PERCENTILE) / 100);
        return sorted.get(index).intValue();
    }

    private static int parseSeconds(String rawSeconds) {
        if (rawSeconds == null) {
            return 3;
        }
        try {
            int seconds = Integer.parseInt(rawSeconds.trim());
            return seconds == 0 || seconds == 3 || seconds == 5 || seconds == 8
                    || seconds == 10 ? seconds : 3;
        } catch (NumberFormatException invalid) {
            return 3;
        }
    }

    private static long safeNow() {
        try {
            return clock.getAsLong();
        } catch (Throwable unavailable) {
            return systemNow();
        }
    }

    private static long systemNow() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable unavailable) {
            return System.nanoTime() / 1_000_000L;
        }
    }

    static void setClockForTests(LongSupplier replacement) {
        clock = replacement != null ? replacement : SYSTEM_CLOCK;
    }

    static void resetForTests() {
        synchronized (LOCK) {
            sessionActive = false;
            ramblerSession = false;
            stopSent = false;
            armedSeconds = 0;
            lastRestartMs = 0L;
            lastAudioReadMs = 0L;
            lastAudioSpeechMs = 0L;
            audioSpeechSeen = false;
            recentLevels.clear();
        }
        GboardRamblerAudioRuntime.reset();
        clock = SYSTEM_CLOCK;
    }
}
