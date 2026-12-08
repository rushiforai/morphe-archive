package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONObject;

import java.text.BreakIterator;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 * dictated text and is intentionally excluded from JSON settings backups.</p>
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
    public static final int ROLLING_WINDOW_DAYS = 7;
    public static final int MODE_AUTO = 0;
    public static final int MODE_PURE_BN = 1;
    public static final int MODE_MIXED = 2;
    public static final int MODE_EN = 3;

    // Matches Latin/Indic/Cyrillic/Arabic word tokens (keeping apostrophes, hyphens, ZWJ/ZWNJ,
    // and combining vowel/hasanta marks intact inside words) plus CJK ideographs/kana.
    private static final Pattern WORD_TOKEN_PATTERN = Pattern.compile(
            "[\\p{IsHan}\\p{IsHiragana}\\p{IsKatakana}]"
                    + "|[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}\\u200C\\u200D]*"
                    + "(?:['\\u2019\\-][\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}\\u200C\\u200D]*)*");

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
        public final long pureBnWords;
        public final long mixedWords;
        public final long enWords;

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
            this(
                    totalWords,
                    totalSessions,
                    timedWords,
                    totalSpeakingMs,
                    totalLatencyMs,
                    latencySamples,
                    lastLatencyMs,
                    bestWpm,
                    todayKey,
                    todayWords,
                    todaySessions,
                    firstRecordedMs,
                    null,
                    0L,
                    0L,
                    0L);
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
                long pureBnWords,
                long mixedWords,
                long enWords) {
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
            TreeMap<String, Long> cleaned = new TreeMap<String, Long>();
            if (dailyWords != null) {
                for (Map.Entry<String, Long> e : dailyWords.entrySet()) {
                    if (e.getKey() != null && e.getKey().length() == 8 && e.getValue() != null) {
                        long v = Math.max(0L, e.getValue().longValue());
                        if (v > 0L) {
                            cleaned.put(e.getKey(), Long.valueOf(v));
                        }
                    }
                }
            }
            if (cleaned.isEmpty() && this.todayKey.length() == 8 && this.todayWords > 0L) {
                cleaned.put(this.todayKey, Long.valueOf(this.todayWords));
            }
            while (cleaned.size() > ROLLING_WINDOW_DAYS) {
                cleaned.remove(cleaned.firstKey());
            }
            this.dailyWords = Collections.unmodifiableMap(new LinkedHashMap<String, Long>(cleaned));
            this.pureBnWords = Math.max(0L, pureBnWords);
            this.mixedWords = Math.max(0L, mixedWords);
            this.enWords = Math.max(0L, enWords);
        }

        public static StatsSnapshot empty() {
            return new StatsSnapshot(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0, "", 0L, 0L, 0L);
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

        /**
         * Effective throughput WPM across timed sessions including cloud commit wait time,
         * or 0 if unavailable.
         */
        public int effectiveWpm() {
            if (timedWords <= 0L || totalSpeakingMs < 1000L) {
                return 0;
            }
            double totalEffectiveMs = (double) totalSpeakingMs + (double) totalLatencyMs;
            if (totalEffectiveMs <= 0.0) {
                return 0;
            }
            return (int) Math.round((timedWords * 60_000.0) / totalEffectiveMs);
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
            int baseline = RamblerEnhancementsSettings.clampTypingBaselineWpm(typingBaselineWpm);
            double typingMs = (totalWords * 60_000.0) / baseline;
            long untimedWords = Math.max(0L, totalWords - timedWords);
            double actualMs = totalSpeakingMs
                    + totalLatencyMs
                    + (untimedWords * 60_000.0 / UNTIMED_FALLBACK_DICTATION_WPM);
            long saved = Math.round(typingMs - actualMs);
            return Math.max(0L, saved);
        }

        /**
         * Honest effective speed multiplier vs. baseline typing WPM including cloud commit wait
         * time (e.g. 3.5 means 3.5x faster end-to-end), or 0f if unavailable.
         */
        public float speedMultiplier(int typingBaselineWpm) {
            if (timedWords <= 0L || totalSpeakingMs < 1000L) {
                return 0f;
            }
            double totalEffectiveMs = (double) totalSpeakingMs + (double) totalLatencyMs;
            if (totalEffectiveMs <= 0.0) {
                return 0f;
            }
            double effWpm = (timedWords * 60_000.0) / totalEffectiveMs;
            int baseline = RamblerEnhancementsSettings.clampTypingBaselineWpm(typingBaselineWpm);
            return (float) (effWpm / (double) baseline);
        }

        public long todayWordsFor(String currentDayKey) {
            if (currentDayKey == null || currentDayKey.isEmpty()) {
                return 0L;
            }
            if (currentDayKey.equals(todayKey)) {
                return todayWords;
            }
            Long bucket = dailyWords.get(currentDayKey);
            return bucket == null ? 0L : bucket.longValue();
        }

        public long todaySessionsFor(String currentDayKey) {
            return currentDayKey != null && currentDayKey.equals(todayKey) ? todaySessions : 0L;
        }

        /**
         * Returns the 7-day rolling word counts ordered oldest (index 0 = 6 days ago) to newest
         * (index 6 = {@code referenceWallMs}'s calendar day).
         */
        public long[] last7DaysWords(long referenceWallMs) {
            long[] out = new long[ROLLING_WINDOW_DAYS];
            String[] keys = last7DayKeys(referenceWallMs);
            for (int i = 0; i < ROLLING_WINDOW_DAYS; i++) {
                Long val = dailyWords.get(keys[i]);
                if (val != null) {
                    out[i] = val.longValue();
                } else if (keys[i].equals(todayKey)) {
                    out[i] = todayWords;
                }
            }
            return out;
        }

        public long last7DaysTotalWords(long referenceWallMs) {
            long sum = 0L;
            for (long v : last7DaysWords(referenceWallMs)) {
                sum += v;
            }
            return sum;
        }

        public long totalModeWords() {
            return pureBnWords + mixedWords + enWords;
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
    private static long sessionGeneration = 0L;
    private static long lastCommitWallMs = 0L;
    private static long lastCommittedFingerprint = 0L;
    private static int lastCommittedLength = -1;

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
            lastCommittedFingerprint = 0L;
            lastCommittedLength = -1;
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
        RamblerLearnedFixesTracker.onVoiceStart();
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
                    listeningCueActive = false;
                    sessionActive = false;
                    sessionOutcomeSignaled = true;
                    pendingAutoRetry = false;
                }
            }
            delayedScheduler.cancelAll();
            RamblerDictationSounds.cancelPendingDelayedCue();
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceAbort hook failed", throwable);
        }
        if (shouldPlayCancelCue) {
            RamblerDictationHaptics.playCancelCue();
        }
        RamblerWaveformRuntime.onVoiceAbort();
    }

    /** Hook called at entry of {@code AgenticDictationExtension.onVoiceError}. */
    public static void onVoiceErrorBegin() {
        synchronized (STATS_LOCK) {
            pendingAutoRetry = false;
            voiceErrorInactive = false;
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
        synchronized (STATS_LOCK) {
            pendingAutoRetry = true;
        }
        delayedScheduler.cancelAll();
    }

    /**
     * Hook called before every {@code return-void} of {@code AgenticDictationExtension.onVoiceError}.
     * Fires the subtle Error / No-Text cue only when a live session genuinely failed without
     * pending Auto-Retry.
     */
    public static void onVoiceErrorFinished() {
        boolean shouldPlayErrorCue = false;
        try {
            synchronized (STATS_LOCK) {
                if (!voiceErrorInactive
                        && !pendingAutoRetry
                        && sessionActive
                        && !sessionCommitted
                        && !sessionOutcomeSignaled) {
                    sessionGeneration++;
                    listeningCueActive = false;
                    sessionActive = false;
                    sessionOutcomeSignaled = true;
                    shouldPlayErrorCue = true;
                }
                voiceErrorInactive = false;
            }
            if (shouldPlayErrorCue) {
                delayedScheduler.cancelAll();
                RamblerDictationSounds.cancelPendingDelayedCue();
            }
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceErrorFinished hook failed", throwable);
        }
        if (shouldPlayErrorCue) {
            RamblerDictationHaptics.playErrorCue();
            RamblerWaveformRuntime.onVoiceAbort();
        }
    }

    /**
     * Hook called inside the active branch of {@code AgenticDictationExtension.onVoiceStop}.
     * Schedules a short grace check so silent session ends without a commit or explicit
     * {@code onVoiceError} still emit the subtle No-Text cue once any in-flight commit settles.
     */
    public static void onVoiceStop() {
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
                            && !pendingAutoRetry) {
                        listeningCueActive = false;
                        sessionActive = false;
                        sessionOutcomeSignaled = true;
                        fireNoText = true;
                    }
                }
                if (fireNoText) {
                    RamblerDictationHaptics.playErrorCue();
                }
            }, NO_TEXT_FALLBACK_DELAY_MS);
        } catch (Throwable throwable) {
            logWarningSafely("onVoiceStop hook failed", throwable);
        }
    }

    /**
     * Records a completed dictation commit into the private local stats store.
     */
    public static void onDictationCommitted(Context context, String committedText) {
        onDictationCommitted(context, committedText, MODE_AUTO);
    }

    /**
     * Records a completed dictation commit with an explicit dictation mode ({@link #MODE_PURE_BN},
     * {@link #MODE_MIXED}, {@link #MODE_EN}) or {@link #MODE_AUTO} to classify by committed script.
     */
    public static void onDictationCommitted(Context context, String committedText, int scriptMode) {
        if (context == null || committedText == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return;
        }
        try {
            String trimmed = committedText.trim();
            if (trimmed.isEmpty()) {
                consumeSessionTimestamps();
                return;
            }
            RamblerWaveformRuntime.onDictationCommitted();
            int words = countWords(trimmed);
            boolean statsEnabled = RamblerEnhancementsSettings.readStatsEnabled(context);

            long commitElapsed = clock.elapsedRealtime();
            long commitWall = clock.currentTimeMillis();
            long textFingerprint = computeFnv1a64(trimmed);
            int textLength = trimmed.length();

            long startElapsed;
            long stopElapsed;
            boolean shouldPlayDoneCue;

            synchronized (STATS_LOCK) {
                // Guard against back-to-back duplicate commits with identical text and no new start.
                if (activeVoiceStartElapsedMs == 0L
                        && activeListeningStopElapsedMs == 0L
                        && textLength == lastCommittedLength
                        && textFingerprint == lastCommittedFingerprint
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
                lastCommittedFingerprint = textFingerprint;
                lastCommittedLength = textLength;
                shouldPlayDoneCue = true;
            }

            delayedScheduler.cancelAll();
            if (shouldPlayDoneCue) {
                RamblerDictationSounds.playCue(context, RamblerDictationSounds.Cue.DONE);
            }

            if (!statsEnabled || words <= 0) {
                return;
            }

            int resolvedMode = (scriptMode == MODE_PURE_BN
                    || scriptMode == MODE_MIXED
                    || scriptMode == MODE_EN)
                    ? scriptMode
                    : classifyTextMode(trimmed);

            synchronized (STATS_LOCK) {
                long speakingMs = 0L;
                long latencyMs = 0L;

                if (startElapsed > 0L && stopElapsed >= startElapsed) {
                    long candidateSpeak = stopElapsed - startElapsed;
                    if (candidateSpeak >= MIN_SPEAKING_MS && candidateSpeak <= MAX_SPEAKING_MS) {
                        speakingMs = candidateSpeak;
                    }
                } else if (startElapsed > 0L && stopElapsed == 0L && commitElapsed >= startElapsed) {
                    long candidateSpeak = commitElapsed - startElapsed;
                    if (candidateSpeak >= MIN_SPEAKING_MS
                            && candidateSpeak <= MAX_FALLBACK_SPEAKING_MS) {
                        speakingMs = candidateSpeak;
                    }
                }

                if (stopElapsed > 0L && commitElapsed >= stopElapsed) {
                    long candidateLatency = commitElapsed - stopElapsed;
                    if (candidateLatency >= MIN_LATENCY_MS && candidateLatency <= MAX_LATENCY_MS) {
                        latencyMs = candidateLatency;
                    }
                }

                SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
                if (prefs == null) {
                    return;
                }
                StatsSnapshot prev = parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
                String dayKey = formatDayKey(commitWall);
                boolean sameDay = dayKey.equals(prev.todayKey);

                long newTotalWords = prev.totalWords + words;
                long newTotalSessions = prev.totalSessions + 1L;
                long newTimedWords = prev.timedWords + (speakingMs > 0L ? words : 0L);
                long newTotalSpeakingMs = prev.totalSpeakingMs + speakingMs;
                long newTotalLatencyMs = prev.totalLatencyMs + latencyMs;
                long newLatencySamples = prev.latencySamples + (latencyMs > 0L ? 1L : 0L);
                long newLastLatencyMs = latencyMs > 0L ? latencyMs : prev.lastLatencyMs;

                int newBestWpm = prev.bestWpm;
                if (words >= MIN_PEAK_WPM_WORDS && speakingMs >= MIN_PEAK_WPM_SPEAKING_MS) {
                    int sessionWpm = (int) Math.round((words * 60_000.0) / speakingMs);
                    if (sessionWpm > newBestWpm && sessionWpm <= MAX_SANE_PEAK_WPM) {
                        newBestWpm = sessionWpm;
                    }
                }

                long newTodayWords = (sameDay ? prev.todayWords : 0L) + words;
                long newTodaySessions = (sameDay ? prev.todaySessions : 0L) + 1L;
                long newFirstRecordedMs = prev.firstRecordedMs > 0L
                        ? prev.firstRecordedMs
                        : commitWall;

                TreeMap<String, Long> newDaily = new TreeMap<String, Long>(prev.dailyWords);
                Long prevDayVal = newDaily.get(dayKey);
                long baseDayVal = prevDayVal != null
                        ? prevDayVal.longValue()
                        : (sameDay ? prev.todayWords : 0L);
                newDaily.put(dayKey, Long.valueOf(baseDayVal + words));
                String[] validWindow = last7DayKeys(commitWall);
                String oldestKey = validWindow[0];
                Iterator<Map.Entry<String, Long>> it = newDaily.entrySet().iterator();
                while (it.hasNext()) {
                    String k = it.next().getKey();
                    if (k.compareTo(oldestKey) < 0) {
                        it.remove();
                    }
                }
                while (newDaily.size() > ROLLING_WINDOW_DAYS) {
                    newDaily.remove(newDaily.firstKey());
                }

                long newPureBn = prev.pureBnWords + (resolvedMode == MODE_PURE_BN ? words : 0L);
                long newMixed = prev.mixedWords + (resolvedMode == MODE_MIXED ? words : 0L);
                long newEn = prev.enWords + (resolvedMode == MODE_EN ? words : 0L);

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
                        newDaily,
                        newPureBn,
                        newMixed,
                        newEn);
                prefs.edit().putString(PREF_KEY_STATS_JSON, serializeJson(updated)).apply();
            }
        } catch (Throwable throwable) {
            logWarningSafely("onDictationCommitted stats recording failed", throwable);
        }
    }

    static int classifyTextMode(String text) {
        if (text == null || text.isEmpty()) {
            return MODE_EN;
        }
        boolean hasBangla = false;
        boolean hasLatin = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF' && Character.isLetter(c)) {
                hasBangla = true;
            } else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) {
                hasLatin = true;
            }
            if (hasBangla && hasLatin) {
                return MODE_MIXED;
            }
        }
        return hasBangla ? MODE_PURE_BN : MODE_EN;
    }

    private static void consumeSessionTimestamps() {
        synchronized (STATS_LOCK) {
            activeVoiceStartElapsedMs = 0L;
            activeListeningStopElapsedMs = 0L;
            listeningCueActive = false;
        }
    }

    private static long computeFnv1a64(String text) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            hash ^= (c & 0xFFL);
            hash *= 0x100000001b3L;
            hash ^= ((c >>> 8) & 0xFFL);
            hash *= 0x100000001b3L;
        }
        return hash;
    }

    public static StatsSnapshot readSnapshot(Context context) {
        synchronized (STATS_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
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
            lastCommittedFingerprint = 0L;
            lastCommittedLength = -1;
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            return prefs != null && prefs.edit().remove(PREF_KEY_STATS_JSON).commit();
        }
    }

    public static String currentDayKey() {
        return formatDayKey(clock.currentTimeMillis());
    }

    public static long currentWallTimeMillis() {
        return clock.currentTimeMillis();
    }

    static String formatDayKey(long wallTimeMs) {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date(wallTimeMs));
    }

    public static String[] last7DayKeys(long referenceWallMs) {
        String[] keys = new String[ROLLING_WINDOW_DAYS];
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(referenceWallMs);
        for (int i = ROLLING_WINDOW_DAYS - 1; i >= 0; i--) {
            keys[i] = fmt.format(cal.getTime());
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        return keys;
    }

    public static String[] last7DayLabels(long referenceWallMs) {
        return last7DayLabels(referenceWallMs, Locale.getDefault());
    }

    static String[] last7DayLabels(long referenceWallMs, Locale locale) {
        Locale effectiveLocale = locale != null ? locale : Locale.getDefault();
        String[] labels = new String[ROLLING_WINDOW_DAYS];
        boolean isBengali = "bn".equals(effectiveLocale.getLanguage());
        SimpleDateFormat fmt = isBengali ? null : new SimpleDateFormat("EEE", effectiveLocale);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(referenceWallMs);
        for (int i = ROLLING_WINDOW_DAYS - 1; i >= 0; i--) {
            if (isBengali) {
                labels[i] = bengaliShortWeekday(cal.get(Calendar.DAY_OF_WEEK));
            } else {
                String day = fmt.format(cal.getTime());
                labels[i] = (day == null || day.isEmpty())
                        ? ""
                        : firstGraphemeCluster(day, effectiveLocale).toUpperCase(effectiveLocale);
            }
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        return labels;
    }

    static String firstGraphemeCluster(String text, Locale locale) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        Locale loc = locale != null ? locale : Locale.getDefault();
        BreakIterator bi = BreakIterator.getCharacterInstance(loc);
        bi.setText(text);
        int end = bi.next();
        if (end == BreakIterator.DONE || end <= 0) {
            end = text.offsetByCodePoints(0, 1);
        }
        while (end < text.length()) {
            int cp = text.codePointAt(end);
            int type = Character.getType(cp);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                end += Character.charCount(cp);
            } else {
                break;
            }
        }
        return text.substring(0, end);
    }

    private static String bengaliShortWeekday(int dayOfWeek) {
        switch (dayOfWeek) {
            case Calendar.SUNDAY:
                return "\u09B0\u09AC\u09BF";
            case Calendar.MONDAY:
                return "\u09B8\u09CB\u09AE";
            case Calendar.TUESDAY:
                return "\u09AE\u0999\u09CD\u0997\u09B2";
            case Calendar.WEDNESDAY:
                return "\u09AC\u09C1\u09A7";
            case Calendar.THURSDAY:
                return "\u09AC\u09C3\u09B9\u0983";
            case Calendar.FRIDAY:
                return "\u09B6\u09C1\u0995\u09CD\u09B0";
            case Calendar.SATURDAY:
                return "\u09B6\u09A8\u09BF";
            default:
                return "";
        }
    }

    /** Counts words across both space-delimited scripts and CJK scripts. */
    public static int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        Matcher matcher = WORD_TOKEN_PATTERN.matcher(text);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    public static String formatCount(long count) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(Math.max(0L, count));
    }

    public static String formatWpm(int wpm) {
        return wpm <= 0 ? "—" : (formatCount(wpm) + " WPM");
    }

    public static String formatLatency(long latencyMs) {
        if (latencyMs <= 0L) {
            return "—";
        }
        if (latencyMs < 1000L) {
            return latencyMs + " ms";
        }
        return String.format(Locale.US, "%.2fs", latencyMs / 1000.0);
    }

    public static String formatTimeSaved(long savedMs, boolean hasAnySessions) {
        if (!hasAnySessions) {
            return "—";
        }
        if (savedMs <= 0L) {
            return "0s";
        }
        if (savedMs < 1000L) {
            return "< 1s";
        }
        long totalSeconds = Math.round(savedMs / 1000.0);
        if (totalSeconds < 60L) {
            return totalSeconds + "s";
        }
        long totalMinutes = totalSeconds / 60L;
        long remSeconds = totalSeconds % 60L;
        if (totalMinutes < 60L) {
            return remSeconds == 0L
                    ? (totalMinutes + "m")
                    : (totalMinutes + "m " + remSeconds + "s");
        }
        long hours = totalMinutes / 60L;
        long remMinutes = totalMinutes % 60L;
        return remMinutes == 0L
                ? (hours + "h")
                : (hours + "h " + remMinutes + "m");
    }

    public static String formatSpeedBadge(float multiplier) {
        if (multiplier < 1.05f) {
            return "Private · Local";
        }
        return String.format(Locale.US, "%.1f× faster", multiplier);
    }

    static StatsSnapshot parseJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return StatsSnapshot.empty();
        }
        try {
            JSONObject obj = new JSONObject(raw);
            Map<String, Long> daily = new LinkedHashMap<String, Long>();
            JSONObject dailyObj = obj.optJSONObject("dailyWords");
            if (dailyObj != null) {
                Iterator<String> keys = dailyObj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    long v = dailyObj.optLong(k, 0L);
                    if (k != null && k.length() == 8 && v > 0L) {
                        daily.put(k, Long.valueOf(v));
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
                    daily,
                    obj.optLong("pureBnWords", 0L),
                    obj.optLong("mixedWords", 0L),
                    obj.optLong("enWords", 0L));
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
            JSONObject dailyObj = new JSONObject();
            for (Map.Entry<String, Long> e : stats.dailyWords.entrySet()) {
                dailyObj.put(e.getKey(), e.getValue().longValue());
            }
            obj.put("dailyWords", dailyObj);
            obj.put("pureBnWords", stats.pureBnWords);
            obj.put("mixedWords", stats.mixedWords);
            obj.put("enWords", stats.enWords);
        } catch (Throwable ignored) {
            // Return best-effort JSON.
        }
        return obj.toString();
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate stats logging errors into Gboard.
        }
    }
}
