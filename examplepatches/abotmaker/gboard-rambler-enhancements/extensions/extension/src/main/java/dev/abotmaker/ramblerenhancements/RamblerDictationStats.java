package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Private, 100% on-device dictation statistics tracker for Gboard Rambler.
 *
 * <p>Tracks cumulative and daily counts of words dictated, completed sessions, weighted average
 * speaking WPM (measured from {@code AgenticDictationExtension.onVoiceStart} to
 * {@code onListeningStop}), average cloud commit latency (measured from {@code onListeningStop}
 * to commit, matching Gboard's own {@code Duration.between(this.D, Instant.now())}), peak WPM,
 * and estimated time saved versus typing.</p>
 *
 * <p>Stores only aggregate numeric counters in local {@link SharedPreferences} — never stores
 * dictated text. They are part of settings backups, so they survive a reinstall.</p>
 */
public final class RamblerDictationStats {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_STATS_JSON = "pref_rambler_stats_v1";

    private static final long MIN_SPEAKING_MS = 200L;
    private static final long MAX_SPEAKING_MS = 3_600_000L; // 1 hour
    private static final long MAX_FALLBACK_SPEAKING_MS = 300_000L; // 5 minutes
    private static final long MIN_LATENCY_MS = 10L;
    private static final long MAX_LATENCY_MS = 30_000L; // 30s outlier ceiling
    private static final int MIN_PEAK_WPM_WORDS = 5;
    private static final long MIN_PEAK_WPM_SPEAKING_MS = 1500L;
    private static final int MAX_SANE_PEAK_WPM = 400;
    private static final double UNTIMED_FALLBACK_DICTATION_WPM = 150.0;
    private static final long DEDUP_COMMIT_WINDOW_MS = 1200L;
    private static final long CANCEL_AFTER_STOP_DEDUP_MS = 150L;
    private static final long NO_TEXT_FALLBACK_DELAY_MS = 180L;
    private static final double HAN_CHARS_PER_WORD = 2.0;
    private static final double KANA_CHARS_PER_WORD = 3.0;
    private static final double SEA_BASE_CHARS_PER_WORD = 4.0;
    private static final int DAILY_HISTORY_RETENTION_DAYS = 14;

    interface Clock {
        long elapsedRealtime();

        long currentTimeMillis();
    }

    interface DelayedScheduler {
        void schedule(Runnable action, long delayMs);

        void cancelAll();
    }

    private static final DelayedScheduler MAIN_SCHEDULER = new DelayedScheduler() {
        private final Object token = new Object();
        private volatile Handler handler;

        private Handler resolveHandler() {
            if (handler != null) {
                return handler;
            }
            try {
                Looper looper = Looper.getMainLooper();
                if (looper != null) {
                    handler = new Handler(looper);
                }
            } catch (Throwable ignored) {
            }
            return handler;
        }

        @Override
        public void schedule(Runnable action, long delayMs) {
            Handler h = resolveHandler();
            if (h != null) {
                h.removeCallbacksAndMessages(token);
                h.postAtTime(action, token, SystemClock.uptimeMillis() + Math.max(0L, delayMs));
            }
        }

        @Override
        public void cancelAll() {
            Handler h = handler;
            if (h != null) {
                h.removeCallbacksAndMessages(token);
            }
        }
    };

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override
        public long elapsedRealtime() {
            return SystemClock.elapsedRealtime();
        }

        @Override
        public long currentTimeMillis() {
            return System.currentTimeMillis();
        }
    };

    public static final class DayBucket {
        public final String dayKey;
        public final String shortLabel;
        public final long words;
        public final boolean isToday;

        DayBucket(String dayKey, String shortLabel, long words, boolean isToday) {
            this.dayKey = dayKey;
            this.shortLabel = shortLabel;
            this.words = Math.max(0L, words);
            this.isToday = isToday;
        }
    }

    public static final class StatsSnapshot {
        public final long totalWords;
        public final long totalSessions;
        public final long timedWords;
        public final long totalSpeakingMs;
        public final long totalLatencyMs;
        public final long latencySamples;
        public final long lastLatencyMs;
        public final int bestWpm;
        public final String todayKey;
        public final long todayWords;
        public final long todaySessions;
        public final long firstRecordedMs;
        public final Map<String, Long> dailyWords;
        public final int streakDays;
        public final String streakLastDayKey;
        /** Part of {@link #totalWords}, but changed by voice, which says nothing about speed. */
        final long editedWords;
        /** Words that snippets put in on top of what was said, which the user didn't type either. */
        final long snippetWords;
        /** How many more characters than words the timed text has, in Chinese and Japanese. */
        final long timedExtraCharacters;
        /** Like {@link #bestWpm} in characters, or 0 if it is the same. */
        final int bestCharactersPerMinute;

        public StatsSnapshot(
                long totalWords,
                long totalSessions,
                long timedWords,
                long totalSpeakingMs,
                long totalLatencyMs,
                long latencySamples,
                long lastLatencyMs,
                int bestWpm,
                String todayKey,
                long todayWords,
                long todaySessions,
                long firstRecordedMs) {
            this(totalWords, totalSessions, timedWords, totalSpeakingMs, totalLatencyMs,
                    latencySamples, lastLatencyMs, bestWpm, todayKey, todayWords, todaySessions,
                    firstRecordedMs, null, 0, "");
        }

        public StatsSnapshot(
                long totalWords,
                long totalSessions,
                long timedWords,
                long totalSpeakingMs,
                long totalLatencyMs,
                long latencySamples,
                long lastLatencyMs,
                int bestWpm,
                String todayKey,
                long todayWords,
                long todaySessions,
                long firstRecordedMs,
                Map<String, Long> dailyWords) {
            this(totalWords, totalSessions, timedWords, totalSpeakingMs, totalLatencyMs,
                    latencySamples, lastLatencyMs, bestWpm, todayKey, todayWords, todaySessions,
                    firstRecordedMs, dailyWords, 0, "");
        }

        public StatsSnapshot(
                long totalWords,
                long totalSessions,
                long timedWords,
                long totalSpeakingMs,
                long totalLatencyMs,
                long latencySamples,
                long lastLatencyMs,
                int bestWpm,
                String todayKey,
                long todayWords,
                long todaySessions,
                long firstRecordedMs,
                Map<String, Long> dailyWords,
                int streakDays,
                String streakLastDayKey) {
            this(totalWords, totalSessions, timedWords, totalSpeakingMs, totalLatencyMs,
                    latencySamples, lastLatencyMs, bestWpm, todayKey, todayWords, todaySessions,
                    firstRecordedMs, dailyWords, streakDays, streakLastDayKey, 0L, 0L, 0L, 0);
        }

        StatsSnapshot(
                long totalWords,
                long totalSessions,
                long timedWords,
                long totalSpeakingMs,
                long totalLatencyMs,
                long latencySamples,
                long lastLatencyMs,
                int bestWpm,
                String todayKey,
                long todayWords,
                long todaySessions,
                long firstRecordedMs,
                Map<String, Long> dailyWords,
                int streakDays,
                String streakLastDayKey,
                long editedWords,
                long snippetWords,
                long timedExtraCharacters,
                int bestCharactersPerMinute) {
            this.totalWords = Math.max(0L, totalWords);
            this.totalSessions = Math.max(0L, totalSessions);
            this.timedWords = Math.max(0L, timedWords);
            this.totalSpeakingMs = Math.max(0L, totalSpeakingMs);
            this.totalLatencyMs = Math.max(0L, totalLatencyMs);
            this.latencySamples = Math.max(0L, latencySamples);
            this.lastLatencyMs = Math.max(0L, lastLatencyMs);
            this.bestWpm = Math.max(0, bestWpm);
            this.todayKey = todayKey == null ? "" : todayKey;
            this.todayWords = Math.max(0L, todayWords);
            this.todaySessions = Math.max(0L, todaySessions);
            this.firstRecordedMs = Math.max(0L, firstRecordedMs);
            Map<String, Long> copy = new LinkedHashMap<String, Long>();
            if (dailyWords != null) {
                for (Map.Entry<String, Long> entry : dailyWords.entrySet()) {
                    if (entry.getKey() != null && !entry.getKey().isEmpty()
                            && entry.getValue() != null && entry.getValue() > 0L) {
                        copy.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            if (!this.todayKey.isEmpty() && this.todayWords > 0L && !copy.containsKey(this.todayKey)) {
                copy.put(this.todayKey, this.todayWords);
            }
            this.dailyWords = Collections.unmodifiableMap(copy);
            this.streakDays = Math.max(0, streakDays);
            this.streakLastDayKey = streakLastDayKey == null ? "" : streakLastDayKey;
            this.editedWords = Math.max(0L, editedWords);
            this.snippetWords = Math.max(0L, snippetWords);
            this.timedExtraCharacters = Math.max(0L, timedExtraCharacters);
            this.bestCharactersPerMinute = Math.max(0, bestCharactersPerMinute);
        }

        public static StatsSnapshot empty() {
            return new StatsSnapshot(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0, "", 0L, 0L, 0L, null, 0, "");
        }

        /** Returns the last 7 calendar days (oldest first, today last) with word counts. */
        public List<DayBucket> lastSevenDays(long nowWallMs) {
            List<DayBucket> out = new ArrayList<DayBucket>(7);
            SimpleDateFormat keyFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
            SimpleDateFormat dayFmt = new SimpleDateFormat("EEEEE", Locale.getDefault());
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(nowWallMs);
            cal.set(Calendar.HOUR_OF_DAY, 12);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            cal.add(Calendar.DAY_OF_YEAR, -6);
            for (int i = 0; i < 7; i++) {
                Date d = cal.getTime();
                String key = keyFmt.format(d);
                Long v = dailyWords.get(key);
                long words = v == null ? (key.equals(todayKey) ? todayWords : 0L) : v.longValue();
                String label = dayFmt.format(d);
                if (label == null || label.isEmpty()) {
                    label = new SimpleDateFormat("EEE", Locale.getDefault()).format(d);
                }
                out.add(new DayBucket(key, label.toUpperCase(Locale.getDefault()), words, i == 6));
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
            return out;
        }

        /** Returns consecutive active days ending today (or yesterday if nothing today yet). */
        public int activeStreakDays(long nowWallMs) {
            SimpleDateFormat keyFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(nowWallMs);
            cal.set(Calendar.HOUR_OF_DAY, 12);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            String nowTodayKey = keyFmt.format(cal.getTime());
            cal.add(Calendar.DAY_OF_YEAR, -1);
            String yesterdayKey = keyFmt.format(cal.getTime());

            if (streakDays > 0 && !streakLastDayKey.isEmpty()) {
                // Keep streak intact if active today, active yesterday, or after traveling west
                // across timezones (so streakLastDayKey is temporarily ahead of local today).
                if (streakLastDayKey.equals(nowTodayKey)
                        || streakLastDayKey.equals(yesterdayKey)
                        || streakLastDayKey.compareTo(nowTodayKey) > 0) {
                    return streakDays;
                }
                return 0;
            }

            // Legacy fallback when reading an older snapshot without persisted streak counters.
            cal.setTimeInMillis(nowWallMs);
            cal.set(Calendar.HOUR_OF_DAY, 12);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            int streak = 0;
            long todayCount = wordsForDay(nowTodayKey);
            if (todayCount > 0L) {
                streak++;
            }
            cal.add(Calendar.DAY_OF_YEAR, -1);
            int maxWalk = Math.max(DAILY_HISTORY_RETENTION_DAYS, dailyWords.size()) + 1;
            for (int i = 0; i < maxWalk; i++) {
                String key = keyFmt.format(cal.getTime());
                if (wordsForDay(key) > 0L) {
                    streak++;
                } else {
                    break;
                }
                cal.add(Calendar.DAY_OF_YEAR, -1);
            }
            return streak;
        }

        private long wordsForDay(String key) {
            if (key == null || key.isEmpty()) {
                return 0L;
            }
            Long v = dailyWords.get(key);
            if (v != null) {
                return v.longValue();
            }
            return key.equals(todayKey) ? todayWords : 0L;
        }

        public boolean isEmpty() {
            return totalSessions == 0L && totalWords == 0L;
        }

        /** Weighted average speaking WPM across all timed sessions, or 0 if unavailable. */
        public int averageWpm() {
            if (timedWords <= 0L || totalSpeakingMs < 1000L) {
                return 0;
            }
            return (int) Math.round((timedWords * 60_000.0) / totalSpeakingMs);
        }

        /** The same speed for languages that count characters instead of words. */
        int averageCharactersPerMinute() {
            if (timedWords <= 0L || totalSpeakingMs < 1000L) {
                return 0;
            }
            return (int) Math.round(
                    ((timedWords + timedExtraCharacters) * 60_000.0) / totalSpeakingMs);
        }

        /** Older versions already counted characters, so their best is one in characters too. */
        int peakCharactersPerMinute() {
            return Math.max(bestWpm, bestCharactersPerMinute);
        }

        /** How long it would take to type what was dictated, with the text of snippets. */
        private double typingMs(int typingBaselineWpm) {
            int baseline = RamblerEnhancementsSettings.clampTypingBaselineWpm(typingBaselineWpm);
            long words = Math.max(0L, totalWords - editedWords) + snippetWords;
            return (words * 60_000.0) / baseline;
        }

        /** How long dictating it took, with the wait. */
        private double dictatingMs() {
            long untimedWords = Math.max(0L, totalWords - editedWords - timedWords);
            return totalSpeakingMs
                    + totalLatencyMs
                    + (untimedWords * 60_000.0 / UNTIMED_FALLBACK_DICTATION_WPM);
        }

        /** Average cloud commit latency in ms across timed commits, or 0 if unavailable. */
        public long averageLatencyMs() {
            if (latencySamples <= 0L || totalLatencyMs <= 0L) {
                return 0L;
            }
            return Math.round((double) totalLatencyMs / (double) latencySamples);
        }

        /**
         * Honest estimated time saved vs. manual typing at {@code typingBaselineWpm}, subtracting
         * both actual speaking time and actual cloud processing wait time.
         */
        public long estimatedTimeSavedMs(int typingBaselineWpm) {
            if (totalWords <= 0L) {
                return 0L;
            }
            return Math.max(0L, Math.round(typingMs(typingBaselineWpm) - dictatingMs()));
        }

        /**
         * Effective speed multiplier vs. baseline typing WPM including wait time (e.g. 3.5 means
         * 3.5x faster overall), consistent with {@link #estimatedTimeSavedMs(int)}, or 0f when
         * timed speaking data is unavailable.
         */
        public float speedMultiplier(int typingBaselineWpm) {
            if (totalWords <= 0L || timedWords <= 0L || totalSpeakingMs < 1000L) {
                return 0f;
            }
            double actualMs = dictatingMs();
            if (actualMs <= 0.0) {
                return 0f;
            }
            return (float) (typingMs(typingBaselineWpm) / actualMs);
        }

        public long todayWordsFor(String currentDayKey) {
            return wordsForDay(currentDayKey);
        }

        public long todaySessionsFor(String currentDayKey) {
            return currentDayKey != null && currentDayKey.equals(todayKey) ? todaySessions : 0L;
        }
    }

    private static final Object STATS_LOCK = new Object();
    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile DelayedScheduler delayedScheduler = MAIN_SCHEDULER;
    private static long activeVoiceStartElapsedMs = 0L;
    private static long activeListeningStopElapsedMs = 0L;
    private static long lastStopCueElapsedMs = 0L;
    private static boolean listeningCueActive = false;
    private static boolean sessionActive = false;
    private static boolean sessionCommitted = false;
    private static boolean sessionOutcomeSignaled = false;
    private static boolean pendingAutoRetry = false;
    private static boolean voiceErrorInactive = false;
    private static String voiceErrorReason = "unknown";
    private static long sessionGeneration = 0L;
    private static long lastCommitWallMs = 0L;
    private static String lastCommittedText = null;
    private static String lastRecordedDayKey = null;
    private static int lastRecordedWords = 0;
    private static int lastRecordedSnippetWords = 0;
    private static boolean lastRecordedTimed = false;
    private static long lastRecordedSpeakingMs = 0L;

    private RamblerDictationStats() {
    }

    static void setClockForTesting(Clock testClock) {
        synchronized (STATS_LOCK) {
            clock = testClock == null ? SYSTEM_CLOCK : testClock;
        }
    }

    static void setDelayedSchedulerForTesting(DelayedScheduler scheduler) {
        synchronized (STATS_LOCK) {
            delayedScheduler = scheduler == null ? MAIN_SCHEDULER : scheduler;
        }
    }

    static void clearForTesting() {
        delayedScheduler.cancelAll();
        RamblerDictationSounds.cancelPendingDelayedCue();
        synchronized (STATS_LOCK) {
            clock = SYSTEM_CLOCK;
            delayedScheduler = MAIN_SCHEDULER;
            activeVoiceStartElapsedMs = 0L;
            activeListeningStopElapsedMs = 0L;
            lastStopCueElapsedMs = 0L;
            listeningCueActive = false;
            sessionActive = false;
            sessionCommitted = false;
            sessionOutcomeSignaled = false;
            pendingAutoRetry = false;
            voiceErrorInactive = false;
            sessionGeneration = 0L;
            lastCommitWallMs = 0L;
            lastCommittedText = null;
            lastRecordedDayKey = null;
            lastRecordedWords = 0;
            lastRecordedSnippetWords = 0;
            lastRecordedTimed = false;
            lastRecordedSpeakingMs = 0L;
        }
    }

    /**
     * Hook called at entry of {@code AgenticDictationExtension.onVoiceStart}.
     * Uses 0 parameters so bytecode injection needs zero extra registers.
     */
    public static void onVoiceStart() {
        delayedScheduler.cancelAll();
        RamblerDictationSounds.cancelPendingDelayedCue();
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) {
                sessionGeneration++;
                activeVoiceStartElapsedMs = now;
                activeListeningStopElapsedMs = 0L;
                lastStopCueElapsedMs = 0L;
                listeningCueActive = true;
                sessionActive = true;
                sessionCommitted = false;
                sessionOutcomeSignaled = false;
                pendingAutoRetry = false;
                voiceErrorInactive = false;
            }
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceStart stats hook failed", throwable);
        }
        RamblerLog.i("Dictation", "start");
        RamblerLearnedFixesTracker.onVoiceStart();
        RamblerPauseResumeRuntime.onListeningStarted();
        RamblerPostDictationByok.onNewDictationStarted();
        RamblerWaveformRuntime.onVoiceStart();
        RamblerDictationHaptics.playListeningCue(true);
        RamblerDictationSounds.playCue(RamblerDictationSounds.Cue.START);
    }

    /**
     * Hook called at entry of {@code AgenticDictationExtension.onListeningStop}.
     * Uses 0 parameters so bytecode injection needs zero extra registers.
     */
    public static void onListeningStop() {
        boolean shouldPlayStopCue = false;
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) {
                shouldPlayStopCue = listeningCueActive;
                listeningCueActive = false;
                activeListeningStopElapsedMs = now;
                if (shouldPlayStopCue) {
                    lastStopCueElapsedMs = now;
                }
            }
        } catch (Throwable throwable) {
            logWarningSafely("onListeningStop stats hook failed", throwable);
        }
        if (shouldPlayStopCue) {
            RamblerLog.i("Dictation", "listening stopped: state="
                    + RamblerSpacebarTrigger.activeStateNameOrNull());
        }
        if (shouldPlayStopCue && !RamblerPauseResumeRuntime.isPausingSegment()) {
            RamblerDictationHaptics.playListeningCue(false);
        }
    }

    /**
     * Hook called inside {@code AgenticDictationExtension.abortVoiceSession} strictly inside the
     * active-session guard ("Aborting Jetson session.").
     */
    public static void onVoiceAbort() {
        boolean shouldPlayCancelCue = false;
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) {
                if (sessionActive && !sessionOutcomeSignaled) {
                    long stopElapsed = lastStopCueElapsedMs;
                    shouldPlayCancelCue = stopElapsed == 0L
                            || (now - stopElapsed) >= CANCEL_AFTER_STOP_DEDUP_MS;
                    sessionGeneration++;
                    activeVoiceStartElapsedMs = 0L;
                    activeListeningStopElapsedMs = 0L;
                    listeningCueActive = false;
                    sessionActive = false;
                    sessionOutcomeSignaled = true;
                    pendingAutoRetry = false;
                }
            }
            RamblerLog.i("Dictation", "abort: state="
                    + RamblerSpacebarTrigger.activeStateNameOrNull()
                    + " from=" + RamblerLog.callers(new Throwable().getStackTrace()));
            delayedScheduler.cancelAll();
            RamblerDictationSounds.cancelPendingDelayedCue();
            RamblerWaveformRuntime.onVoiceAbort();
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceAbort hook failed", throwable);
        }
        if (RamblerPauseResumeRuntime.onVoiceAbort()) {
            shouldPlayCancelCue = false;
        }
        if (shouldPlayCancelCue) {
            RamblerDictationHaptics.playCancelCue();
        }
    }

    /** Hook called at entry of {@code AgenticDictationExtension.onVoiceError}. */
    public static void onVoiceErrorBegin() {
        onVoiceErrorBegin(null);
    }

    /** Same, with Gboard's own reason for the error, so a problem report can say what went wrong. */
    public static void onVoiceErrorBegin(Object reason) {
        synchronized (STATS_LOCK) {
            pendingAutoRetry = false;
            voiceErrorInactive = false;
            // Only a fixed constant name goes in the log, never free text from Gboard.
            voiceErrorReason = reason instanceof Enum ? ((Enum<?>) reason).name() : "unknown";
        }
    }

    /** Hook called inside the inactive early-return branch of {@code onVoiceError}. */
    public static void onVoiceErrorInactive() {
        synchronized (STATS_LOCK) {
            voiceErrorInactive = true;
        }
    }

    /**
     * Hook called when Gboard defers an error into a silent Auto-Retry (both inside
     * {@code onVoiceError} and {@code onVoiceStop}).
     */
    public static void onVoiceErrorPendingRetry() {
        String reason;
        synchronized (STATS_LOCK) {
            pendingAutoRetry = true;
            reason = voiceErrorReason;
        }
        RamblerLog.w("Dictation", "error: waiting for auto retry, reason=" + reason);
        delayedScheduler.cancelAll();
    }

    /**
     * Hook called before every {@code return-void} of {@code AgenticDictationExtension.onVoiceError}.
     * Fires the subtle Error / No-Text cue only when a live session genuinely failed without
     * pending Auto-Retry.
     */
    public static void onVoiceErrorFinished() {
        boolean shouldPlayErrorCue = false;
        String reason;
        boolean inactive;
        boolean autoRetry;
        synchronized (STATS_LOCK) {
            reason = voiceErrorReason;
            inactive = voiceErrorInactive;
            autoRetry = pendingAutoRetry;
        }
        try {
            synchronized (STATS_LOCK) {
                if (!voiceErrorInactive
                        && !pendingAutoRetry
                        && sessionActive
                        && !sessionCommitted
                        && !sessionOutcomeSignaled) {
                    sessionGeneration++;
                    activeVoiceStartElapsedMs = 0L;
                    activeListeningStopElapsedMs = 0L;
                    listeningCueActive = false;
                    sessionActive = false;
                    sessionOutcomeSignaled = true;
                    shouldPlayErrorCue = true;
                }
                voiceErrorInactive = false;
            }
            if (shouldPlayErrorCue) {
                RamblerLog.w("Dictation", "session ended with an error, reason=" + reason);
                delayedScheduler.cancelAll();
                RamblerDictationSounds.cancelPendingDelayedCue();
            }
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceErrorFinished hook failed", throwable);
        }
        if (!inactive && RamblerPauseResumeRuntime.onVoiceError(reason, autoRetry)) {
            shouldPlayErrorCue = false;
        }
        if (shouldPlayErrorCue) {
            RamblerDictationHaptics.playErrorCue();
        }
    }

    /**
     * Hook called inside the active branch of {@code AgenticDictationExtension.onVoiceStop}.
     * Schedules a short grace check so silent session ends without a commit or explicit
     * {@code onVoiceError} still emit the subtle No-Text cue once any in-flight commit settles.
     */
    public static void onVoiceStop() {
        RamblerPauseResumeRuntime.onVoiceStop();
        if (RamblerPauseResumeRuntime.isPausedOrPausing()) {
            synchronized (STATS_LOCK) {
                listeningCueActive = false;
                sessionActive = false;
                sessionOutcomeSignaled = true;
            }
            delayedScheduler.cancelAll();
            return;
        }
        final long expectedGeneration;
        try {
            synchronized (STATS_LOCK) {
                if (!sessionActive
                        || sessionCommitted
                        || sessionOutcomeSignaled
                        || pendingAutoRetry) {
                    return;
                }
                expectedGeneration = sessionGeneration;
            }
            delayedScheduler.schedule(() -> {
                boolean fireNoText = false;
                synchronized (STATS_LOCK) {
                    if (sessionGeneration == expectedGeneration
                            && sessionActive
                            && !sessionCommitted
                            && !sessionOutcomeSignaled
                            && !pendingAutoRetry
                            && !RamblerPauseResumeRuntime.isPausedOrPausing()) {
                        listeningCueActive = false;
                        sessionActive = false;
                        sessionOutcomeSignaled = true;
                        fireNoText = true;
                    }
                }
                if (fireNoText) {
                    RamblerLog.w("Dictation", "session ended with no text");
                    RamblerDictationHaptics.playErrorCue();
                }
            }, NO_TEXT_FALLBACK_DELAY_MS);
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceStop hook failed", throwable);
        }
    }

    /**
     * Records a completed dictation commit into the private local stats store and plays the
     * optional Done audio cue (even when stats recording is disabled).
     */
    public static void onDictationCommitted(Context context, String committedText) {
        onDictationCommitted(context, committedText, committedText, 0, false, 0L, false);
    }

    /**
     * Records a completed cloud dictation commit, optionally using a separate {@code statsText}
     * (e.g., before snippet expansion and stripped of echoed pre-existing text in diff-edit mode),
     * carrying over prior Pause &amp; Resume speaking time ({@code priorSpeakingMs}), and
     * suppressing pause idle time from cloud latency when committed directly from the paused bar.
     *
     * @param snippetWords how many more words the snippets put in than the user said
     * @param edit whether the user changed text that was there. The words count, but the time
     *             doesn't, as most of what was said is not in the text
     */
    static void onDictationCommitted(
            Context context,
            String committedText,
            String statsText,
            int snippetWords,
            boolean edit,
            long priorSpeakingMs,
            boolean committedFromPausedBar) {
        if (context == null || committedText == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return;
        }
        try {
            String trimmed = committedText.trim();
            if (trimmed.isEmpty()) {
                consumeSessionTimestamps();
                return;
            }
            int words = countWords(statsText == null ? "" : statsText.trim());

            long commitElapsed = clock.elapsedRealtime();
            long commitWall = clock.currentTimeMillis();
            boolean statsEnabled = RamblerEnhancementsSettings.readStatsEnabled(context);

            boolean shouldPlayDoneCue = false;
            long startElapsed;
            long stopElapsed;

            synchronized (STATS_LOCK) {
                // Guard against back-to-back duplicate commits with identical text and no new start.
                if (activeVoiceStartElapsedMs == 0L
                        && activeListeningStopElapsedMs == 0L
                        && priorSpeakingMs <= 0L
                        && !committedFromPausedBar
                        && trimmed.equals(lastCommittedText)
                        && Math.abs(commitWall - lastCommitWallMs) <= DEDUP_COMMIT_WINDOW_MS) {
                    return;
                }

                startElapsed = activeVoiceStartElapsedMs;
                stopElapsed = activeListeningStopElapsedMs;

                sessionGeneration++;
                activeVoiceStartElapsedMs = 0L;
                activeListeningStopElapsedMs = 0L;
                lastStopCueElapsedMs = 0L;
                listeningCueActive = false;
                sessionActive = false;
                sessionCommitted = true;
                sessionOutcomeSignaled = true;
                pendingAutoRetry = false;
                lastCommitWallMs = commitWall;
                lastCommittedText = trimmed;
                shouldPlayDoneCue = true;
            }

            delayedScheduler.cancelAll();
            if (shouldPlayDoneCue) {
                RamblerWaveformRuntime.onDictationCommitted();
                RamblerDictationSounds.playCue(context, RamblerDictationSounds.Cue.DONE);
            }

            if (!statsEnabled || words <= 0) {
                return;
            }

            long speakingMs = 0L;
            long latencyMs = 0L;

            if (committedFromPausedBar) {
                long candidateSpeak = Math.max(0L, priorSpeakingMs);
                if (candidateSpeak >= MIN_SPEAKING_MS && candidateSpeak <= MAX_SPEAKING_MS) {
                    speakingMs = candidateSpeak;
                }
                // Text was already finalized while paused; do not count pause idle time as latency.
                latencyMs = 0L;
            } else {
                long finalSegmentMs = 0L;
                if (startElapsed > 0L && stopElapsed >= startElapsed) {
                    long candidateSpeak = stopElapsed - startElapsed;
                    if (candidateSpeak >= MIN_SPEAKING_MS && candidateSpeak <= MAX_SPEAKING_MS) {
                        finalSegmentMs = candidateSpeak;
                    }
                } else if (startElapsed > 0L && stopElapsed == 0L && commitElapsed >= startElapsed) {
                    long candidateSpeak = commitElapsed - startElapsed;
                    if (candidateSpeak >= MIN_SPEAKING_MS
                            && candidateSpeak <= MAX_FALLBACK_SPEAKING_MS) {
                        finalSegmentMs = candidateSpeak;
                    }
                }
                long combinedSpeak = Math.max(0L, priorSpeakingMs) + finalSegmentMs;
                if (combinedSpeak >= MIN_SPEAKING_MS && combinedSpeak <= MAX_SPEAKING_MS) {
                    speakingMs = combinedSpeak;
                }

                if (stopElapsed > 0L && commitElapsed >= stopElapsed) {
                    long candidateLatency = commitElapsed - stopElapsed;
                    if (candidateLatency >= MIN_LATENCY_MS && candidateLatency <= MAX_LATENCY_MS) {
                        latencyMs = candidateLatency;
                    }
                }
            }

            synchronized (STATS_LOCK) {
                recordSessionLocked(context, words, countCharacters(statsText), snippetWords, edit,
                        speakingMs, latencyMs, commitWall);
            }
        } catch (Throwable throwable) {
            logWarningSafely("onDictationCommitted stats recording failed", throwable);
        }
    }

    /**
     * Records a completed on-device (TinyASR) dictation using its own measured speaking duration
     * and finish wait time, completely isolated from Gboard's cloud voice-lifecycle timestamps.
     */
    static void onLocalDictationCommitted(
            Context context,
            String committedText,
            String statsText,
            int snippetWords,
            long measuredSpeakingMs,
            long measuredWaitMs) {
        if (context == null || committedText == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return;
        }
        try {
            String trimmed = committedText.trim();
            if (trimmed.isEmpty()) {
                return;
            }
            int words = countWords(statsText == null ? "" : statsText.trim());
            long commitWall = clock.currentTimeMillis();
            boolean statsEnabled = RamblerEnhancementsSettings.readStatsEnabled(context);

            synchronized (STATS_LOCK) {
                lastCommitWallMs = commitWall;
                lastCommittedText = trimmed;
            }

            delayedScheduler.cancelAll();
            RamblerWaveformRuntime.onDictationCommitted();
            RamblerDictationSounds.playCue(context, RamblerDictationSounds.Cue.DONE);

            if (!statsEnabled || words <= 0) {
                return;
            }

            long speakingMs = (measuredSpeakingMs >= MIN_SPEAKING_MS
                    && measuredSpeakingMs <= MAX_SPEAKING_MS)
                    ? measuredSpeakingMs
                    : 0L;
            long latencyMs = (measuredWaitMs >= MIN_LATENCY_MS
                    && measuredWaitMs <= MAX_LATENCY_MS)
                    ? measuredWaitMs
                    : 0L;

            synchronized (STATS_LOCK) {
                recordSessionLocked(context, words, countCharacters(statsText), snippetWords, false,
                        speakingMs, latencyMs, commitWall);
            }
        } catch (Throwable throwable) {
            logWarningSafely("onLocalDictationCommitted stats recording failed", throwable);
        }
    }

    /**
     * Adjusts the most recently recorded session's word count in place when an offline recording
     * is re-transcribed in another language, without adding a duplicate session. Both texts have to
     * be as they were spoken, before snippets, as that is what was counted.
     *
     * @param snippetWords how many more words the snippets put in the new text than were said
     */
    static void adjustLastCommittedText(
            Context context, String previousText, String replacementText, int snippetWords) {
        if (context == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return;
        }
        try {
            if (!RamblerEnhancementsSettings.readStatsEnabled(context)) {
                return;
            }
            int oldWords = countWords(previousText);
            int newWords = countWords(replacementText);
            int delta = newWords - oldWords;
            int newCharacters = countCharacters(replacementText);
            int extraCharactersDelta =
                    (newCharacters - newWords) - (countCharacters(previousText) - oldWords);
            synchronized (STATS_LOCK) {
                if (lastRecordedDayKey == null || lastRecordedDayKey.isEmpty()
                        || lastRecordedWords != oldWords) {
                    // Never counted, so the last session is a different dictation.
                    return;
                }
                int snippetDelta = snippetWords - lastRecordedSnippetWords;
                if (delta == 0 && extraCharactersDelta == 0 && snippetDelta == 0) {
                    return;
                }
                SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
                if (prefs == null) {
                    return;
                }
                StatsSnapshot prev = parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
                if (prev.isEmpty()) {
                    return;
                }
                long newTotalWords = Math.max(0L, prev.totalWords + delta);
                long newTimedWords = prev.timedWords;
                long newExtraCharacters = prev.timedExtraCharacters;
                int newBestWpm = prev.bestWpm;
                int newBestCharacters = prev.bestCharactersPerMinute;
                int adjustedSessionWords = Math.max(0, lastRecordedWords + delta);
                if (lastRecordedTimed && lastRecordedSpeakingMs > 0L) {
                    newTimedWords = Math.min(newTotalWords, Math.max(0L, prev.timedWords + delta));
                    newExtraCharacters = prev.timedExtraCharacters + extraCharactersDelta;
                    if (adjustedSessionWords >= MIN_PEAK_WPM_WORDS
                            && lastRecordedSpeakingMs >= MIN_PEAK_WPM_SPEAKING_MS) {
                        int sessionWpm = (int) Math.round(
                                (adjustedSessionWords * 60_000.0) / lastRecordedSpeakingMs);
                        if (sessionWpm > newBestWpm && sessionWpm <= MAX_SANE_PEAK_WPM) {
                            newBestWpm = sessionWpm;
                        }
                        newBestCharacters = bestCharacters(
                                prev, sessionWpm, newCharacters, lastRecordedSpeakingMs);
                    }
                }
                Map<String, Long> nextDaily = new TreeMap<String, Long>(prev.dailyWords);
                Long bucket = nextDaily.get(lastRecordedDayKey);
                long baseDayWords = bucket != null
                        ? bucket.longValue()
                        : (lastRecordedDayKey.equals(prev.todayKey) ? prev.todayWords : 0L);
                long updatedDayWords = Math.max(0L, baseDayWords + delta);
                if (updatedDayWords > 0L) {
                    nextDaily.put(lastRecordedDayKey, updatedDayWords);
                } else {
                    nextDaily.remove(lastRecordedDayKey);
                }
                long newTodayWords = lastRecordedDayKey.equals(prev.todayKey)
                        ? updatedDayWords
                        : prev.todayWords;
                lastRecordedWords = adjustedSessionWords;
                lastRecordedSnippetWords = snippetWords;
                StatsSnapshot updated = new StatsSnapshot(
                        newTotalWords,
                        prev.totalSessions,
                        newTimedWords,
                        prev.totalSpeakingMs,
                        prev.totalLatencyMs,
                        prev.latencySamples,
                        prev.lastLatencyMs,
                        newBestWpm,
                        prev.todayKey,
                        newTodayWords,
                        prev.todaySessions,
                        prev.firstRecordedMs,
                        nextDaily,
                        prev.streakDays,
                        prev.streakLastDayKey,
                        prev.editedWords,
                        prev.snippetWords + snippetDelta,
                        newExtraCharacters,
                        newBestCharacters);
                prefs.edit().putString(PREF_KEY_STATS_JSON, serializeJson(updated)).commit();
            }
        } catch (Throwable throwable) {
            logWarningSafely("adjustLastCommittedText failed", throwable);
        }
    }

    private static int bestCharacters(
            StatsSnapshot prev, int sessionWpm, int characters, long speakingMs) {
        if (sessionWpm > MAX_SANE_PEAK_WPM) {
            return prev.bestCharactersPerMinute;
        }
        int session = (int) Math.round((characters * 60_000.0) / speakingMs);
        // Only kept if it isn't the best in words anyway.
        return session > prev.peakCharactersPerMinute() && session > sessionWpm
                ? session
                : prev.bestCharactersPerMinute;
    }

    private static void recordSessionLocked(
            Context context,
            int words,
            int characters,
            int snippetWords,
            boolean edit,
            long speakingMs,
            long latencyMs,
            long commitWall) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return;
        }
        StatsSnapshot prev = parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
        String dayKey = formatDayKey(commitWall);
        boolean sameDay = dayKey.equals(prev.todayKey);

        // Guard averageWpm against glitchy short timestamps that produce impossible speeds.
        boolean timedAccepted = false;
        long acceptedSpeakingMs = 0L;
        if (speakingMs > 0L && !edit) {
            int sessionWpm = (int) Math.round((words * 60_000.0) / speakingMs);
            if (sessionWpm <= MAX_SANE_PEAK_WPM) {
                timedAccepted = true;
                acceptedSpeakingMs = speakingMs;
            }
        }

        long newTotalWords = prev.totalWords + words;
        long newTotalSessions = prev.totalSessions + 1L;
        long newTimedWords = prev.timedWords + (timedAccepted ? words : 0L);
        long newTotalSpeakingMs = prev.totalSpeakingMs + acceptedSpeakingMs;
        long newTotalLatencyMs = prev.totalLatencyMs + (edit ? 0L : latencyMs);
        long newLatencySamples = prev.latencySamples + (latencyMs > 0L && !edit ? 1L : 0L);
        long newLastLatencyMs = latencyMs > 0L ? latencyMs : prev.lastLatencyMs;

        int newBestWpm = prev.bestWpm;
        int newBestCharacters = prev.bestCharactersPerMinute;
        if (timedAccepted
                && words >= MIN_PEAK_WPM_WORDS
                && acceptedSpeakingMs >= MIN_PEAK_WPM_SPEAKING_MS) {
            int sessionWpm = (int) Math.round((words * 60_000.0) / acceptedSpeakingMs);
            if (sessionWpm > newBestWpm && sessionWpm <= MAX_SANE_PEAK_WPM) {
                newBestWpm = sessionWpm;
            }
            newBestCharacters = bestCharacters(prev, sessionWpm, characters, acceptedSpeakingMs);
        }

        Long existingBucket = prev.dailyWords.get(dayKey);
        long baseDayWords = existingBucket != null
                ? existingBucket.longValue()
                : (sameDay ? prev.todayWords : 0L);
        long newDayWords = baseDayWords + words;
        long newTodayWords = newDayWords;
        long newTodaySessions = (sameDay ? prev.todaySessions : 0L) + 1L;
        long newFirstRecordedMs = prev.firstRecordedMs > 0L
                ? prev.firstRecordedMs
                : commitWall;

        Map<String, Long> nextDaily = new TreeMap<String, Long>(prev.dailyWords);
        nextDaily.put(dayKey, newDayWords);
        while (nextDaily.size() > DAILY_HISTORY_RETENTION_DAYS) {
            String oldest = nextDaily.keySet().iterator().next();
            nextDaily.remove(oldest);
        }

        int prevStreak = prev.streakDays;
        String prevStreakLastDay = prev.streakLastDayKey;
        if (prevStreak <= 0 || prevStreakLastDay.isEmpty()) {
            prevStreakLastDay = latestActiveDayKey(prev.dailyWords, prev.todayKey, prev.todayWords);
            prevStreak = computeLegacyStreakEndingAt(
                    prev.dailyWords, prev.todayKey, prev.todayWords, prevStreakLastDay);
        }

        int newStreakDays;
        String newStreakLastDayKey;
        if (prevStreakLastDay.isEmpty()) {
            newStreakDays = 1;
            newStreakLastDayKey = dayKey;
        } else if (dayKey.equals(prevStreakLastDay)) {
            newStreakDays = Math.max(1, prevStreak);
            newStreakLastDayKey = prevStreakLastDay;
        } else if (dayKey.equals(addDaysToKey(prevStreakLastDay, 1))) {
            newStreakDays = prevStreak + 1;
            newStreakLastDayKey = dayKey;
        } else if (dayKey.compareTo(prevStreakLastDay) > 0) {
            newStreakDays = 1;
            newStreakLastDayKey = dayKey;
        } else {
            // Traveled west across timezones into an earlier local calendar day: keep streak intact.
            newStreakDays = Math.max(1, prevStreak);
            newStreakLastDayKey = prevStreakLastDay;
        }

        lastRecordedDayKey = dayKey;
        lastRecordedWords = words;
        lastRecordedSnippetWords = snippetWords;
        lastRecordedTimed = timedAccepted;
        lastRecordedSpeakingMs = acceptedSpeakingMs;

        StatsSnapshot updated = new StatsSnapshot(
                newTotalWords,
                newTotalSessions,
                newTimedWords,
                newTotalSpeakingMs,
                newTotalLatencyMs,
                newLatencySamples,
                newLastLatencyMs,
                newBestWpm,
                dayKey,
                newTodayWords,
                newTodaySessions,
                newFirstRecordedMs,
                nextDaily,
                newStreakDays,
                newStreakLastDayKey,
                prev.editedWords + (edit ? words : 0L),
                prev.snippetWords + snippetWords,
                prev.timedExtraCharacters + (timedAccepted ? characters - words : 0L),
                newBestCharacters);
        prefs.edit().putString(PREF_KEY_STATS_JSON, serializeJson(updated)).commit();
    }

    private static String latestActiveDayKey(
            Map<String, Long> dailyWords, String todayKey, long todayWords) {
        String latest = "";
        if (dailyWords != null) {
            for (Map.Entry<String, Long> entry : dailyWords.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0L
                        && entry.getKey().compareTo(latest) > 0) {
                    latest = entry.getKey();
                }
            }
        }
        if (todayKey != null && !todayKey.isEmpty() && todayWords > 0L
                && todayKey.compareTo(latest) > 0) {
            latest = todayKey;
        }
        return latest;
    }

    private static int computeLegacyStreakEndingAt(
            Map<String, Long> dailyWords, String todayKey, long todayWords, String endDayKey) {
        if (endDayKey == null || endDayKey.isEmpty()) {
            return 0;
        }
        int streak = 0;
        String cursor = endDayKey;
        int limit = Math.max(DAILY_HISTORY_RETENTION_DAYS, dailyWords == null ? 0 : dailyWords.size()) + 1;
        for (int i = 0; i < limit && !cursor.isEmpty(); i++) {
            Long v = dailyWords == null ? null : dailyWords.get(cursor);
            long words = v != null ? v.longValue() : (cursor.equals(todayKey) ? todayWords : 0L);
            if (words <= 0L) {
                break;
            }
            streak++;
            cursor = addDaysToKey(cursor, -1);
        }
        return streak;
    }

    private static String addDaysToKey(String dayKey, int deltaDays) {
        if (dayKey == null || dayKey.length() != 8) {
            return "";
        }
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
            fmt.setLenient(false);
            Date parsed = fmt.parse(dayKey);
            if (parsed == null) {
                return "";
            }
            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            cal.set(Calendar.HOUR_OF_DAY, 12);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            cal.add(Calendar.DAY_OF_YEAR, deltaDays);
            return fmt.format(cal.getTime());
        } catch (Throwable ignored) {
            return "";
        }
    }

    static void consumeSessionTimestamps() {
        synchronized (STATS_LOCK) {
            activeVoiceStartElapsedMs = 0L;
            activeListeningStopElapsedMs = 0L;
            listeningCueActive = false;
        }
    }

    public static StatsSnapshot readSnapshot(Context context) {
        synchronized (STATS_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return StatsSnapshot.empty();
            }
            return parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
        }
    }

    public static boolean resetStats(Context context) {
        if (context == null) {
            return false;
        }
        synchronized (STATS_LOCK) {
            activeVoiceStartElapsedMs = 0L;
            activeListeningStopElapsedMs = 0L;
            listeningCueActive = false;
            lastCommitWallMs = 0L;
            lastCommittedText = null;
            lastRecordedDayKey = null;
            lastRecordedWords = 0;
            lastRecordedSnippetWords = 0;
            lastRecordedTimed = false;
            lastRecordedSpeakingMs = 0L;
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            return prefs != null && prefs.edit().remove(PREF_KEY_STATS_JSON).commit();
        }
    }

    /** The numbers for a backup file, or null while there are none. */
    static JSONObject exportForBackup(Context context) throws JSONException {
        StatsSnapshot stats = readSnapshot(context);
        return stats.isEmpty() ? null : new JSONObject(serializeJson(stats));
    }

    /**
     * Puts the numbers from a backup file back, unless this phone already counted as many words.
     * The two are never added up, as the file usually holds the same dictations.
     *
     * @return whether the numbers from the file are now in use
     */
    static boolean restoreFromBackup(Context context, JSONObject saved) {
        StatsSnapshot restored = saved == null
                ? StatsSnapshot.empty()
                : parseJson(saved.toString());
        if (restored.isEmpty()) {
            return false;
        }
        synchronized (STATS_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            StatsSnapshot current = parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
            return restored.totalWords > current.totalWords
                    && prefs.edit().putString(PREF_KEY_STATS_JSON, serializeJson(restored)).commit();
        }
    }

    public static String currentDayKey() {
        return formatDayKey(clock.currentTimeMillis());
    }

    static long currentWallTimeMs() {
        return clock.currentTimeMillis();
    }

    static String formatDayKey(long wallTimeMs) {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date(wallTimeMs));
    }

    /**
     * Counts word-equivalent units accurately across space-delimited scripts (including Indic,
     * Arabic/Hebrew diacritics, ZWNJ/ZWJ, and NFD accents), CJK scripts (Han/Kana), and
     * non-space-delimited Southeast Asian scripts (Thai/Lao/Khmer/Myanmar).
     */
    public static int countWords(String text) {
        return count(text, false);
    }

    /**
     * Counts the way Chinese and Japanese do: each of their characters is one, and so is each word
     * of another language in between.
     */
    static int countCharacters(String text) {
        return count(text, true);
    }

    private static int count(String text, boolean characters) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        int spaceWords = 0;
        int hanChars = 0;
        int kanaChars = 0;
        int seaWords = 0;
        int seaRunBaseChars = 0;

        boolean inSpaceWord = false;
        boolean lastWasDigit = false;
        final int len = text.length();
        for (int i = 0; i < len; ) {
            int cp = text.codePointAt(i);
            int nextIdx = i + Character.charCount(cp);
            Character.UnicodeScript script = Character.UnicodeScript.of(cp);

            if (script == Character.UnicodeScript.HAN) {
                if (inSpaceWord) {
                    spaceWords++;
                    inSpaceWord = false;
                    lastWasDigit = false;
                }
                if (seaRunBaseChars > 0) {
                    seaWords += seaRunToWords(seaRunBaseChars);
                    seaRunBaseChars = 0;
                }
                hanChars++;
                i = nextIdx;
                continue;
            }

            if (script == Character.UnicodeScript.HIRAGANA
                    || script == Character.UnicodeScript.KATAKANA
                    || cp == '\u30FC') {
                if (inSpaceWord) {
                    spaceWords++;
                    inSpaceWord = false;
                    lastWasDigit = false;
                }
                if (seaRunBaseChars > 0) {
                    seaWords += seaRunToWords(seaRunBaseChars);
                    seaRunBaseChars = 0;
                }
                kanaChars++;
                i = nextIdx;
                continue;
            }

            if (isNonSpaceSeaScript(script)) {
                if (inSpaceWord) {
                    spaceWords++;
                    inSpaceWord = false;
                    lastWasDigit = false;
                }
                if (Character.isLetter(cp)) {
                    seaRunBaseChars++;
                } else if (Character.isDigit(cp)) {
                    if (seaRunBaseChars > 0) {
                        seaWords += seaRunToWords(seaRunBaseChars);
                        seaRunBaseChars = 0;
                    }
                    inSpaceWord = true;
                    lastWasDigit = true;
                } else if (!isCombiningMark(cp)) {
                    if (seaRunBaseChars > 0) {
                        seaWords += seaRunToWords(seaRunBaseChars);
                        seaRunBaseChars = 0;
                    }
                }
                i = nextIdx;
                continue;
            }

            if (seaRunBaseChars > 0) {
                if (isCombiningMark(cp)) {
                    i = nextIdx;
                    continue;
                }
                seaWords += seaRunToWords(seaRunBaseChars);
                seaRunBaseChars = 0;
            }

            if (Character.isLetterOrDigit(cp)) {
                inSpaceWord = true;
                lastWasDigit = Character.isDigit(cp);
            } else if (inSpaceWord) {
                if (isCombiningMark(cp) || cp == '\u200C' || cp == '\u200D') {
                    // Keep Indic matras/viramas, Arabic/Hebrew diacritics, NFD marks, and
                    // Persian/Indic ZWJ/ZWNJ attached inside the same word.
                } else if ((cp == '\'' || cp == '\u2019' || cp == '-')
                        && nextIdx < len
                        && isSpaceWordStart(text.codePointAt(nextIdx))) {
                    // Keep contractions and hyphenated compounds (don't, well-known, м'ясо).
                    lastWasDigit = false;
                } else if (lastWasDigit
                        && (cp == '.' || cp == ',' || cp == ':')
                        && nextIdx < len
                        && Character.isDigit(text.codePointAt(nextIdx))) {
                    // Keep formatted numbers and times (1,200.50, 3:30) as a single token.
                } else {
                    spaceWords++;
                    inSpaceWord = false;
                    lastWasDigit = false;
                }
            }
            i = nextIdx;
        }

        if (inSpaceWord) {
            spaceWords++;
        }
        if (seaRunBaseChars > 0) {
            seaWords += seaRunToWords(seaRunBaseChars);
        }
        if (characters) {
            return spaceWords + seaWords + hanChars + kanaChars;
        }
        int cjkWords = 0;
        if (hanChars > 0 || kanaChars > 0) {
            double cjkEquiv = (hanChars / HAN_CHARS_PER_WORD) + (kanaChars / KANA_CHARS_PER_WORD);
            cjkWords = Math.max(1, (int) Math.round(cjkEquiv));
        }
        return spaceWords + seaWords + cjkWords;
    }

    /** Whether {@code cp} is from a script that is written without spaces between words. */
    static boolean isUnspacedScript(int cp) {
        Character.UnicodeScript script = Character.UnicodeScript.of(cp);
        return script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || cp == '\u30FC'
                || isNonSpaceSeaScript(script);
    }

    private static boolean isNonSpaceSeaScript(Character.UnicodeScript script) {
        return script == Character.UnicodeScript.THAI
                || script == Character.UnicodeScript.LAO
                || script == Character.UnicodeScript.KHMER
                || script == Character.UnicodeScript.MYANMAR;
    }

    static boolean isCombiningMark(int cp) {
        int type = Character.getType(cp);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    private static boolean isSpaceWordStart(int cp) {
        if (!Character.isLetterOrDigit(cp)) {
            return false;
        }
        return !isUnspacedScript(cp);
    }

    private static int seaRunToWords(int baseChars) {
        return Math.max(1, (int) Math.round(baseChars / SEA_BASE_CHARS_PER_WORD));
    }

    public static String formatCount(long count) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(Math.max(0L, count));
    }

    public static String formatWpm(int wpm) {
        return formatWpm(null, wpm);
    }

    public static String formatWpm(Context context, int wpm) {
        if (wpm <= 0) {
            return "—";
        }
        if (context == null) {
            return formatCount(wpm) + " WPM";
        }
        return RamblerText.format(context, R.string.rambler_stats_value_wpm, formatCount(wpm));
    }

    /** Whether the speed is shown in characters, which the unit in the user's language decides. */
    static boolean showsCharactersPerMinute(Context context) {
        return RamblerText.get(context, R.string.rambler_stats_value_wpm).contains("\u5b57");
    }

    public static String formatLatency(long latencyMs) {
        return formatLatency(null, latencyMs);
    }

    public static String formatLatency(Context context, long latencyMs) {
        if (latencyMs <= 0L) {
            return "—";
        }
        if (latencyMs < 1000L) {
            if (context == null) {
                return latencyMs + " ms";
            }
            return RamblerText.format(
                    context, R.string.rambler_stats_latency_ms, formatCount(latencyMs));
        }
        if (context == null) {
            return String.format(Locale.US, "%.2fs", latencyMs / 1000.0);
        }
        return RamblerText.format(
                context, R.string.rambler_stats_latency_s, Double.valueOf(latencyMs / 1000.0));
    }

    public static String formatTimeSaved(long savedMs, boolean hasAnySessions) {
        return formatTimeSaved(null, savedMs, hasAnySessions);
    }

    public static String formatTimeSaved(Context context, long savedMs, boolean hasAnySessions) {
        if (!hasAnySessions) {
            return "—";
        }
        if (savedMs <= 0L) {
            return context == null
                    ? "0s"
                    : RamblerText.format(context, R.string.rambler_stats_time_s, Long.valueOf(0L));
        }
        if (savedMs < 1000L) {
            return context == null
                    ? "< 1s"
                    : RamblerText.get(context, R.string.rambler_stats_time_under_1s);
        }
        long totalSeconds = Math.round(savedMs / 1000.0);
        if (totalSeconds < 60L) {
            return context == null
                    ? (totalSeconds + "s")
                    : RamblerText.format(
                            context, R.string.rambler_stats_time_s, Long.valueOf(totalSeconds));
        }
        long totalMinutes = totalSeconds / 60L;
        long remSeconds = totalSeconds % 60L;
        if (totalMinutes < 60L) {
            if (remSeconds == 0L) {
                return context == null
                        ? (totalMinutes + "m")
                        : RamblerText.format(
                                context, R.string.rambler_stats_time_m, Long.valueOf(totalMinutes));
            }
            return context == null
                    ? (totalMinutes + "m " + remSeconds + "s")
                    : RamblerText.format(
                            context,
                            R.string.rambler_stats_time_m_s,
                            Long.valueOf(totalMinutes),
                            Long.valueOf(remSeconds));
        }
        long hours = totalMinutes / 60L;
        long remMinutes = totalMinutes % 60L;
        if (remMinutes == 0L) {
            return context == null
                    ? (hours + "h")
                    : RamblerText.format(
                            context, R.string.rambler_stats_time_h, Long.valueOf(hours));
        }
        return context == null
                ? (hours + "h " + remMinutes + "m")
                : RamblerText.format(
                        context,
                        R.string.rambler_stats_time_h_m,
                        Long.valueOf(hours),
                        Long.valueOf(remMinutes));
    }

    public static String formatShortCount(Context context, long words) {
        if (words >= 1000L) {
            if (context == null) {
                return String.format(Locale.US, "%.1fk", words / 1000.0);
            }
            return RamblerText.format(
                    context, R.string.rambler_stats_short_k, Double.valueOf(words / 1000.0));
        }
        return formatCount(words);
    }

    public static String formatSpeedBadge(float multiplier) {
        return formatSpeedBadge(null, multiplier);
    }

    public static String formatSpeedBadge(Context context, float multiplier) {
        if (multiplier < 1.05f) {
            return RamblerText.get(context, R.string.rambler_stats_badge_private_local);
        }
        return RamblerText.format(
                context, R.string.rambler_stats_badge_faster, Float.valueOf(multiplier));
    }

    static StatsSnapshot parseJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return StatsSnapshot.empty();
        }
        try {
            JSONObject obj = new JSONObject(raw);
            Map<String, Long> dailyMap = new TreeMap<String, Long>();
            JSONObject dailyObj = obj.optJSONObject("dailyWords");
            if (dailyObj != null) {
                Iterator<String> keys = dailyObj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    long v = dailyObj.optLong(k, 0L);
                    if (k != null && !k.isEmpty() && v > 0L) {
                        dailyMap.put(k, v);
                    }
                }
            }
            return new StatsSnapshot(
                    obj.optLong("totalWords", 0L),
                    obj.optLong("totalSessions", 0L),
                    obj.optLong("timedWords", 0L),
                    obj.optLong("totalSpeakingMs", 0L),
                    obj.optLong("totalLatencyMs", 0L),
                    obj.optLong("latencySamples", 0L),
                    obj.optLong("lastLatencyMs", 0L),
                    obj.optInt("bestWpm", 0),
                    obj.optString("todayKey", ""),
                    obj.optLong("todayWords", 0L),
                    obj.optLong("todaySessions", 0L),
                    obj.optLong("firstRecordedMs", 0L),
                    dailyMap,
                    obj.optInt("streakDays", 0),
                    obj.optString("streakLastDayKey", ""),
                    obj.optLong("editedWords", 0L),
                    obj.optLong("snippetWords", 0L),
                    obj.optLong("timedExtraCharacters", 0L),
                    obj.optInt("bestCharactersPerMinute", 0));
        } catch (Throwable err) {
            logWarningSafely("Failed to parse dictation stats JSON", err);
            return StatsSnapshot.empty();
        }
    }

    static String serializeJson(StatsSnapshot stats) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("totalWords", stats.totalWords);
            obj.put("totalSessions", stats.totalSessions);
            obj.put("timedWords", stats.timedWords);
            obj.put("totalSpeakingMs", stats.totalSpeakingMs);
            obj.put("totalLatencyMs", stats.totalLatencyMs);
            obj.put("latencySamples", stats.latencySamples);
            obj.put("lastLatencyMs", stats.lastLatencyMs);
            obj.put("bestWpm", stats.bestWpm);
            obj.put("todayKey", stats.todayKey);
            obj.put("todayWords", stats.todayWords);
            obj.put("todaySessions", stats.todaySessions);
            obj.put("firstRecordedMs", stats.firstRecordedMs);
            obj.put("editedWords", stats.editedWords);
            obj.put("snippetWords", stats.snippetWords);
            obj.put("timedExtraCharacters", stats.timedExtraCharacters);
            obj.put("bestCharactersPerMinute", stats.bestCharactersPerMinute);
            if (stats.streakDays > 0 && !stats.streakLastDayKey.isEmpty()) {
                obj.put("streakDays", stats.streakDays);
                obj.put("streakLastDayKey", stats.streakLastDayKey);
            }
            if (!stats.dailyWords.isEmpty()) {
                JSONObject dailyObj = new JSONObject();
                for (Map.Entry<String, Long> entry : stats.dailyWords.entrySet()) {
                    dailyObj.put(entry.getKey(), entry.getValue());
                }
                obj.put("dailyWords", dailyObj);
            }
        } catch (Throwable ignored) {
            // Return best-effort JSON.
        }
        return obj.toString();
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            RamblerLog.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate stats logging errors into Gboard.
        }
    }
}
