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
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Private, 100% on-device dictation statistics tracker for Gboard Rambler.
 * Persists only aggregate numeric counters in local Credential-Encrypted {@link SharedPreferences}
 * (never stores dictated text; excluded from settings backups).
 */
public final class RamblerDictationStats {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_STATS_JSON = "pref_rambler_stats_v1";

    private static final long MIN_SPEAKING_MS = 200L, MAX_SPEAKING_MS = 3_600_000L;
    private static final long MAX_FALLBACK_SPEAKING_MS = 300_000L;
    private static final long MIN_LATENCY_MS = 10L, MAX_LATENCY_MS = 30_000L;
    private static final int MIN_PEAK_WPM_WORDS = 5, MAX_SANE_PEAK_WPM = 400;
    private static final long MIN_PEAK_WPM_SPEAKING_MS = 1500L;
    private static final double UNTIMED_FALLBACK_DICTATION_WPM = 150.0;
    private static final long DEDUP_COMMIT_WINDOW_MS = 1200L;
    private static final long CANCEL_AFTER_STOP_DEDUP_MS = 150L;
    private static final long NO_TEXT_FALLBACK_DELAY_MS = 180L;

    public static final int ROLLING_WINDOW_DAYS = 7;
    public static final int MODE_AUTO = 0;
    public static final int MODE_PURE_BN = 1;
    public static final int MODE_MIXED = 2;
    public static final int MODE_EN = 3;

    private static final String[] BENGALI_WEEKDAYS = {
            "", "\u09B0\u09AC\u09BF", "\u09B8\u09CB\u09AE", "\u09AE\u0999\u09CD\u0997\u09B2",
            "\u09AC\u09C1\u09A7", "\u09AC\u09C3\u09B9\u0983", "\u09B6\u09C1\u0995\u09CD\u09B0",
            "\u09B6\u09A8\u09BF"
    };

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

        @Override
        public void schedule(Runnable action, long delayMs) {
            Handler h = handler;
            if (h == null) {
                try {
                    Looper looper = Looper.getMainLooper();
                    if (looper != null) handler = h = new Handler(looper);
                } catch (Throwable ignored) {}
            }
            if (h != null) {
                h.removeCallbacksAndMessages(token);
                h.postAtTime(action, token, SystemClock.uptimeMillis() + Math.max(0L, delayMs));
            }
        }

        @Override
        public void cancelAll() {
            Handler h = handler;
            if (h != null) h.removeCallbacksAndMessages(token);
        }
    };

    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override public long elapsedRealtime() { return SystemClock.elapsedRealtime(); }
        @Override public long currentTimeMillis() { return System.currentTimeMillis(); }
    };

    public static final class StatsSnapshot {
        public final long totalWords, totalSessions, timedWords, totalSpeakingMs;
        public final long totalLatencyMs, latencySamples, lastLatencyMs;
        public final int bestWpm;
        public final String todayKey;
        public final long todayWords, todaySessions, firstRecordedMs;
        public final Map<String, Long> dailyWords;
        public final long pureBnWords, mixedWords, enWords;

        public StatsSnapshot(
                long totalWords, long totalSessions, long timedWords, long totalSpeakingMs,
                long totalLatencyMs, long latencySamples, long lastLatencyMs, int bestWpm,
                String todayKey, long todayWords, long todaySessions, long firstRecordedMs) {
            this(totalWords, totalSessions, timedWords, totalSpeakingMs, totalLatencyMs,
                    latencySamples, lastLatencyMs, bestWpm, todayKey, todayWords, todaySessions,
                    firstRecordedMs, null, 0L, 0L, 0L);
        }

        public StatsSnapshot(
                long totalWords, long totalSessions, long timedWords, long totalSpeakingMs,
                long totalLatencyMs, long latencySamples, long lastLatencyMs, int bestWpm,
                String todayKey, long todayWords, long todaySessions, long firstRecordedMs,
                Map<String, Long> dailyWords, long pureBnWords, long mixedWords, long enWords) {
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
            TreeMap<String, Long> cleaned = new TreeMap<>();
            if (dailyWords != null) {
                for (Map.Entry<String, Long> e : dailyWords.entrySet()) {
                    if (e.getKey() != null && e.getKey().length() == 8 && e.getValue() != null && e.getValue() > 0L) {
                        cleaned.put(e.getKey(), e.getValue());
                    }
                }
            }
            if (cleaned.isEmpty() && this.todayKey.length() == 8 && this.todayWords > 0L) {
                cleaned.put(this.todayKey, this.todayWords);
            }
            while (cleaned.size() > ROLLING_WINDOW_DAYS) cleaned.remove(cleaned.firstKey());
            this.dailyWords = Collections.unmodifiableMap(new LinkedHashMap<>(cleaned));
            this.pureBnWords = Math.max(0L, pureBnWords);
            this.mixedWords = Math.max(0L, mixedWords);
            this.enWords = Math.max(0L, enWords);
        }

        public static StatsSnapshot empty() {
            return new StatsSnapshot(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0, "", 0L, 0L, 0L);
        }

        public boolean isEmpty() { return totalSessions == 0L && totalWords == 0L; }

        public int averageWpm() {
            return (timedWords <= 0L || totalSpeakingMs < 1000L) ? 0
                    : (int) Math.round((timedWords * 60_000.0) / totalSpeakingMs);
        }

        private double effectiveWpmExact() {
            if (timedWords <= 0L || totalSpeakingMs < 1000L) return 0.0;
            double totalEffectiveMs = (double) totalSpeakingMs + (double) totalLatencyMs;
            return totalEffectiveMs <= 0.0 ? 0.0 : (timedWords * 60_000.0) / totalEffectiveMs;
        }

        public int effectiveWpm() { return (int) Math.round(effectiveWpmExact()); }

        public long averageLatencyMs() {
            return (latencySamples <= 0L || totalLatencyMs <= 0L) ? 0L
                    : Math.round((double) totalLatencyMs / (double) latencySamples);
        }

        public long estimatedTimeSavedMs(int typingBaselineWpm) {
            if (totalWords <= 0L) return 0L;
            double typingMs = (totalWords * 60_000.0)
                    / RamblerEnhancementsSettings.clampTypingBaselineWpm(typingBaselineWpm);
            double actualMs = totalSpeakingMs + totalLatencyMs
                    + (Math.max(0L, totalWords - timedWords) * 60_000.0 / UNTIMED_FALLBACK_DICTATION_WPM);
            return Math.max(0L, Math.round(typingMs - actualMs));
        }

        public float speedMultiplier(int typingBaselineWpm) {
            double effWpm = effectiveWpmExact();
            return effWpm <= 0.0 ? 0f
                    : (float) (effWpm / RamblerEnhancementsSettings.clampTypingBaselineWpm(typingBaselineWpm));
        }

        public long todayWordsFor(String currentDayKey) {
            if (currentDayKey == null || currentDayKey.isEmpty()) return 0L;
            return currentDayKey.equals(todayKey) ? todayWords : dailyWords.getOrDefault(currentDayKey, 0L);
        }

        public long todaySessionsFor(String currentDayKey) {
            return currentDayKey != null && currentDayKey.equals(todayKey) ? todaySessions : 0L;
        }

        public long[] last7DaysWords(long referenceWallMs) {
            long[] out = new long[ROLLING_WINDOW_DAYS];
            String[] keys = last7DayKeys(referenceWallMs);
            for (int i = 0; i < ROLLING_WINDOW_DAYS; i++) {
                Long val = dailyWords.get(keys[i]);
                out[i] = val != null ? val : (keys[i].equals(todayKey) ? todayWords : 0L);
            }
            return out;
        }

        public long last7DaysTotalWords(long referenceWallMs) {
            long sum = 0L;
            for (long v : last7DaysWords(referenceWallMs)) sum += v;
            return sum;
        }

        public long totalModeWords() { return pureBnWords + mixedWords + enWords; }
    }

    private static final Object STATS_LOCK = new Object();
    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile DelayedScheduler delayedScheduler = MAIN_SCHEDULER;
    private static long activeVoiceStartElapsedMs, activeListeningStopElapsedMs, lastStopCueElapsedMs;
    private static boolean listeningCueActive, sessionActive, sessionCommitted,
            sessionOutcomeSignaled, pendingAutoRetry, voiceErrorInactive;
    private static long sessionGeneration, lastCommitWallMs, lastCommittedFingerprint;
    private static int lastCommittedLength = -1;

    private RamblerDictationStats() {}

    static void setClockForTesting(Clock testClock) {
        synchronized (STATS_LOCK) { clock = testClock == null ? SYSTEM_CLOCK : testClock; }
    }

    static void setDelayedSchedulerForTesting(DelayedScheduler scheduler) {
        synchronized (STATS_LOCK) { delayedScheduler = scheduler == null ? MAIN_SCHEDULER : scheduler; }
    }

    static void clearForTesting() {
        cancelPendingCues();
        synchronized (STATS_LOCK) {
            clock = SYSTEM_CLOCK;
            delayedScheduler = MAIN_SCHEDULER;
            activeVoiceStartElapsedMs = activeListeningStopElapsedMs = lastStopCueElapsedMs = 0L;
            listeningCueActive = sessionActive = sessionCommitted = sessionOutcomeSignaled = false;
            pendingAutoRetry = voiceErrorInactive = false;
            sessionGeneration = lastCommitWallMs = lastCommittedFingerprint = 0L;
            lastCommittedLength = -1;
        }
    }

    private static void cancelPendingCues() {
        delayedScheduler.cancelAll();
        RamblerDictationSounds.cancelPendingDelayedCue();
    }

    public static void onVoiceStart() {
        cancelPendingCues();
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) {
                sessionGeneration++;
                activeVoiceStartElapsedMs = now;
                activeListeningStopElapsedMs = lastStopCueElapsedMs = 0L;
                listeningCueActive = sessionActive = true;
                sessionCommitted = sessionOutcomeSignaled = pendingAutoRetry = voiceErrorInactive = false;
            }
        } catch (Throwable t) {
            logWarningSafely("onVoiceStart stats hook failed", t);
        }
        RamblerLearnedFixesTracker.onVoiceStart();
        RamblerWaveformRuntime.onVoiceStart();
        RamblerDictationHaptics.playListeningCue(true);
        RamblerDictationSounds.playCue(RamblerDictationSounds.Cue.START);
    }

    public static void onListeningStop() {
        boolean shouldPlayStopCue = false;
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) {
                shouldPlayStopCue = listeningCueActive;
                listeningCueActive = false;
                activeListeningStopElapsedMs = now;
                if (shouldPlayStopCue) lastStopCueElapsedMs = now;
            }
        } catch (Throwable t) {
            logWarningSafely("onListeningStop stats hook failed", t);
        }
        if (shouldPlayStopCue) RamblerDictationHaptics.playListeningCue(false);
    }

    public static void onVoiceAbort() {
        boolean shouldPlayCancelCue = false;
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) {
                if (sessionActive && !sessionOutcomeSignaled) {
                    shouldPlayCancelCue = lastStopCueElapsedMs == 0L
                            || (now - lastStopCueElapsedMs) >= CANCEL_AFTER_STOP_DEDUP_MS;
                    sessionGeneration++;
                    listeningCueActive = sessionActive = pendingAutoRetry = false;
                    sessionOutcomeSignaled = true;
                }
            }
            cancelPendingCues();
        } catch (Throwable t) {
            logWarningSafely("onVoiceAbort hook failed", t);
        }
        if (shouldPlayCancelCue) RamblerDictationHaptics.playCancelCue();
        RamblerWaveformRuntime.onVoiceAbort();
    }

    public static void onVoiceErrorBegin() {
        synchronized (STATS_LOCK) { pendingAutoRetry = voiceErrorInactive = false; }
    }

    public static void onVoiceErrorInactive() {
        synchronized (STATS_LOCK) { voiceErrorInactive = true; }
    }

    public static void onVoiceErrorPendingRetry() {
        synchronized (STATS_LOCK) { pendingAutoRetry = true; }
        delayedScheduler.cancelAll();
    }

    public static void onVoiceErrorFinished() {
        boolean shouldPlayErrorCue = false;
        try {
            synchronized (STATS_LOCK) {
                if (!voiceErrorInactive && canSignalUncommittedFailureLocked()) {
                    sessionGeneration++;
                    listeningCueActive = sessionActive = false;
                    sessionOutcomeSignaled = shouldPlayErrorCue = true;
                }
                voiceErrorInactive = false;
            }
            if (shouldPlayErrorCue) cancelPendingCues();
        } catch (Throwable t) {
            logWarningSafely("onVoiceErrorFinished hook failed", t);
        }
        if (shouldPlayErrorCue) {
            RamblerDictationHaptics.playErrorCue();
            RamblerWaveformRuntime.onVoiceAbort();
        }
    }

    public static void onVoiceStop() {
        final long expectedGeneration;
        try {
            synchronized (STATS_LOCK) {
                if (!canSignalUncommittedFailureLocked()) return;
                expectedGeneration = sessionGeneration;
            }
            delayedScheduler.schedule(() -> {
                boolean fireNoText = false;
                synchronized (STATS_LOCK) {
                    if (sessionGeneration == expectedGeneration && canSignalUncommittedFailureLocked()) {
                        listeningCueActive = sessionActive = false;
                        sessionOutcomeSignaled = fireNoText = true;
                    }
                }
                if (fireNoText) RamblerDictationHaptics.playErrorCue();
            }, NO_TEXT_FALLBACK_DELAY_MS);
        } catch (Throwable t) {
            logWarningSafely("onVoiceStop hook failed", t);
        }
    }

    private static boolean canSignalUncommittedFailureLocked() {
        return sessionActive && !sessionCommitted && !sessionOutcomeSignaled && !pendingAutoRetry;
    }

    public static void onDictationCommitted(Context context, String committedText) {
        onDictationCommitted(context, committedText, MODE_AUTO);
    }

    public static void onDictationCommitted(Context context, String committedText, int scriptMode) {
        if (context == null || committedText == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return;
        }
        try {
            String trimmed = committedText.trim();
            if (trimmed.isEmpty()) {
                synchronized (STATS_LOCK) {
                    activeVoiceStartElapsedMs = activeListeningStopElapsedMs = 0L;
                    listeningCueActive = false;
                }
                return;
            }
            RamblerWaveformRuntime.onDictationCommitted();
            int words = countWords(trimmed);
            boolean statsEnabled = RamblerEnhancementsSettings.readStatsEnabled(context);
            long commitElapsed = clock.elapsedRealtime();
            long commitWall = clock.currentTimeMillis();
            long textFingerprint = computeFnv1a64(trimmed);
            int textLength = trimmed.length();

            long startElapsed, stopElapsed;
            synchronized (STATS_LOCK) {
                if (activeVoiceStartElapsedMs == 0L && activeListeningStopElapsedMs == 0L
                        && textLength == lastCommittedLength
                        && textFingerprint == lastCommittedFingerprint
                        && Math.abs(commitWall - lastCommitWallMs) <= DEDUP_COMMIT_WINDOW_MS) {
                    return;
                }
                startElapsed = activeVoiceStartElapsedMs;
                stopElapsed = activeListeningStopElapsedMs;
                sessionGeneration++;
                activeVoiceStartElapsedMs = activeListeningStopElapsedMs = lastStopCueElapsedMs = 0L;
                listeningCueActive = sessionActive = pendingAutoRetry = false;
                sessionCommitted = sessionOutcomeSignaled = true;
                lastCommitWallMs = commitWall;
                lastCommittedFingerprint = textFingerprint;
                lastCommittedLength = textLength;
            }

            delayedScheduler.cancelAll();
            RamblerDictationSounds.playCue(context, RamblerDictationSounds.Cue.DONE);
            if (!statsEnabled || words <= 0) return;

            int resolvedMode = (scriptMode == MODE_PURE_BN || scriptMode == MODE_MIXED || scriptMode == MODE_EN)
                    ? scriptMode : classifyTextMode(trimmed);
            synchronized (STATS_LOCK) {
                recordCommitLocked(context, words, resolvedMode, startElapsed, stopElapsed, commitElapsed, commitWall);
            }
        } catch (Throwable t) {
            logWarningSafely("onDictationCommitted stats recording failed", t);
        }
    }

    private static void recordCommitLocked(
            Context context, int words, int resolvedMode,
            long startElapsed, long stopElapsed, long commitElapsed, long commitWall) {
        long speakingMs = 0L;
        if (startElapsed > 0L && stopElapsed >= startElapsed) {
            speakingMs = inRangeOrZero(stopElapsed - startElapsed, MIN_SPEAKING_MS, MAX_SPEAKING_MS);
        } else if (startElapsed > 0L && stopElapsed == 0L && commitElapsed >= startElapsed) {
            speakingMs = inRangeOrZero(commitElapsed - startElapsed, MIN_SPEAKING_MS, MAX_FALLBACK_SPEAKING_MS);
        }
        long latencyMs = (stopElapsed > 0L && commitElapsed >= stopElapsed)
                ? inRangeOrZero(commitElapsed - stopElapsed, MIN_LATENCY_MS, MAX_LATENCY_MS) : 0L;

        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) return;
        StatsSnapshot prev = parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
        String dayKey = formatDayKey(commitWall);
        boolean sameDay = dayKey.equals(prev.todayKey);

        int bestWpm = prev.bestWpm;
        if (words >= MIN_PEAK_WPM_WORDS && speakingMs >= MIN_PEAK_WPM_SPEAKING_MS) {
            int sessionWpm = (int) Math.round((words * 60_000.0) / speakingMs);
            if (sessionWpm > bestWpm && sessionWpm <= MAX_SANE_PEAK_WPM) bestWpm = sessionWpm;
        }

        TreeMap<String, Long> daily = new TreeMap<>(prev.dailyWords);
        long baseDay = daily.getOrDefault(dayKey, sameDay ? prev.todayWords : 0L);
        daily.put(dayKey, baseDay + words);
        daily.headMap(last7DayKeys(commitWall)[0]).clear();
        while (daily.size() > ROLLING_WINDOW_DAYS) daily.remove(daily.firstKey());

        StatsSnapshot updated = new StatsSnapshot(
                prev.totalWords + words, prev.totalSessions + 1L,
                prev.timedWords + (speakingMs > 0L ? words : 0L), prev.totalSpeakingMs + speakingMs,
                prev.totalLatencyMs + latencyMs, prev.latencySamples + (latencyMs > 0L ? 1L : 0L),
                latencyMs > 0L ? latencyMs : prev.lastLatencyMs, bestWpm, dayKey,
                (sameDay ? prev.todayWords : 0L) + words, (sameDay ? prev.todaySessions : 0L) + 1L,
                prev.firstRecordedMs > 0L ? prev.firstRecordedMs : commitWall, daily,
                prev.pureBnWords + (resolvedMode == MODE_PURE_BN ? words : 0L),
                prev.mixedWords + (resolvedMode == MODE_MIXED ? words : 0L),
                prev.enWords + (resolvedMode == MODE_EN ? words : 0L));
        prefs.edit().putString(PREF_KEY_STATS_JSON, serializeJson(updated)).apply();
    }

    private static long inRangeOrZero(long val, long min, long max) {
        return (val >= min && val <= max) ? val : 0L;
    }

    static int classifyTextMode(String text) {
        if (text == null || text.isEmpty()) return MODE_EN;
        boolean hasBangla = false, hasLatin = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF' && Character.isLetter(c)) hasBangla = true;
            else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) hasLatin = true;
            if (hasBangla && hasLatin) return MODE_MIXED;
        }
        return hasBangla ? MODE_PURE_BN : MODE_EN;
    }

    private static long computeFnv1a64(String text) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            hash = ((hash ^ (c & 0xFFL)) * 0x100000001b3L ^ ((c >>> 8) & 0xFFL)) * 0x100000001b3L;
        }
        return hash;
    }

    public static StatsSnapshot readSnapshot(Context context) {
        synchronized (STATS_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            return prefs == null ? StatsSnapshot.empty() : parseJson(prefs.getString(PREF_KEY_STATS_JSON, null));
        }
    }

    public static boolean resetStats(Context context) {
        if (context == null) return false;
        synchronized (STATS_LOCK) {
            activeVoiceStartElapsedMs = activeListeningStopElapsedMs = 0L;
            listeningCueActive = false;
            lastCommitWallMs = lastCommittedFingerprint = 0L;
            lastCommittedLength = -1;
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            return prefs != null && prefs.edit().remove(PREF_KEY_STATS_JSON).commit();
        }
    }

    public static String currentDayKey() { return formatDayKey(clock.currentTimeMillis()); }
    public static long currentWallTimeMillis() { return clock.currentTimeMillis(); }
    static String formatDayKey(long wallTimeMs) { return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date(wallTimeMs)); }

    private static String[] walkRollingDays(long referenceWallMs, Function<Calendar, String> mapper) {
        String[] out = new String[ROLLING_WINDOW_DAYS];
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(referenceWallMs);
        for (int i = ROLLING_WINDOW_DAYS - 1; i >= 0; i--) {
            out[i] = mapper.apply(cal);
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        return out;
    }

    public static String[] last7DayKeys(long referenceWallMs) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        return walkRollingDays(referenceWallMs, cal -> fmt.format(cal.getTime()));
    }

    public static String[] last7DayLabels(long referenceWallMs) {
        return last7DayLabels(referenceWallMs, Locale.getDefault());
    }

    static String[] last7DayLabels(long referenceWallMs, Locale locale) {
        Locale loc = locale != null ? locale : Locale.getDefault();
        if ("bn".equals(loc.getLanguage())) {
            return walkRollingDays(referenceWallMs, cal -> {
                int dow = cal.get(Calendar.DAY_OF_WEEK);
                return (dow >= 1 && dow < BENGALI_WEEKDAYS.length) ? BENGALI_WEEKDAYS[dow] : "";
            });
        }
        SimpleDateFormat fmt = new SimpleDateFormat("EEE", loc);
        return walkRollingDays(referenceWallMs, cal -> {
            String day = fmt.format(cal.getTime());
            return (day == null || day.isEmpty()) ? "" : firstGraphemeCluster(day, loc).toUpperCase(loc);
        });
    }

    static String firstGraphemeCluster(String text, Locale locale) {
        if (text == null || text.isEmpty()) return "";
        BreakIterator bi = BreakIterator.getCharacterInstance(locale != null ? locale : Locale.getDefault());
        bi.setText(text);
        int end = bi.next();
        if (end == BreakIterator.DONE || end <= 0) end = text.offsetByCodePoints(0, 1);
        while (end < text.length()) {
            int cp = text.codePointAt(end), type = Character.getType(cp);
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

    public static int countWords(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        Matcher matcher = WORD_TOKEN_PATTERN.matcher(text);
        int count = 0;
        while (matcher.find()) count++;
        return count;
    }

    public static String formatCount(long count) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(Math.max(0L, count));
    }

    public static String formatWpm(int wpm) { return wpm <= 0 ? "—" : (formatCount(wpm) + " WPM"); }

    public static String formatLatency(long latencyMs) {
        if (latencyMs <= 0L) return "—";
        return latencyMs < 1000L ? (latencyMs + " ms") : String.format(Locale.US, "%.2fs", latencyMs / 1000.0);
    }

    public static String formatTimeSaved(long savedMs, boolean hasAnySessions) {
        if (!hasAnySessions) return "—";
        if (savedMs <= 0L) return "0s";
        if (savedMs < 1000L) return "< 1s";
        long totalSeconds = Math.round(savedMs / 1000.0);
        if (totalSeconds < 60L) return totalSeconds + "s";
        long totalMinutes = totalSeconds / 60L, remSec = totalSeconds % 60L;
        if (totalMinutes < 60L) return remSec == 0L ? (totalMinutes + "m") : (totalMinutes + "m " + remSec + "s");
        long hours = totalMinutes / 60L, remMin = totalMinutes % 60L;
        return remMin == 0L ? (hours + "h") : (hours + "h " + remMin + "m");
    }

    public static String formatSpeedBadge(float multiplier) {
        return multiplier < 1.05f ? "Private · Local" : String.format(Locale.US, "%.1f× faster", multiplier);
    }

    static StatsSnapshot parseJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return StatsSnapshot.empty();
        try {
            JSONObject obj = new JSONObject(raw);
            Map<String, Long> daily = new LinkedHashMap<>();
            JSONObject dailyObj = obj.optJSONObject("dailyWords");
            if (dailyObj != null) {
                for (Iterator<String> it = dailyObj.keys(); it.hasNext(); ) {
                    String k = it.next();
                    long v = dailyObj.optLong(k, 0L);
                    if (k != null && k.length() == 8 && v > 0L) daily.put(k, v);
                }
            }
            return new StatsSnapshot(
                    obj.optLong("totalWords", 0L), obj.optLong("totalSessions", 0L),
                    obj.optLong("timedWords", 0L), obj.optLong("totalSpeakingMs", 0L),
                    obj.optLong("totalLatencyMs", 0L), obj.optLong("latencySamples", 0L),
                    obj.optLong("lastLatencyMs", 0L), obj.optInt("bestWpm", 0),
                    obj.optString("todayKey", ""), obj.optLong("todayWords", 0L),
                    obj.optLong("todaySessions", 0L), obj.optLong("firstRecordedMs", 0L),
                    daily, obj.optLong("pureBnWords", 0L), obj.optLong("mixedWords", 0L),
                    obj.optLong("enWords", 0L));
        } catch (Throwable err) {
            logWarningSafely("Failed to parse dictation stats JSON", err);
            return StatsSnapshot.empty();
        }
    }

    static String serializeJson(StatsSnapshot stats) {
        JSONObject obj = new JSONObject();
        try {
            JSONObject dailyObj = new JSONObject();
            for (Map.Entry<String, Long> e : stats.dailyWords.entrySet()) dailyObj.put(e.getKey(), e.getValue());
            obj.put("totalWords", stats.totalWords).put("totalSessions", stats.totalSessions)
                    .put("timedWords", stats.timedWords).put("totalSpeakingMs", stats.totalSpeakingMs)
                    .put("totalLatencyMs", stats.totalLatencyMs).put("latencySamples", stats.latencySamples)
                    .put("lastLatencyMs", stats.lastLatencyMs).put("bestWpm", stats.bestWpm)
                    .put("todayKey", stats.todayKey).put("todayWords", stats.todayWords)
                    .put("todaySessions", stats.todaySessions).put("firstRecordedMs", stats.firstRecordedMs)
                    .put("dailyWords", dailyObj).put("pureBnWords", stats.pureBnWords)
                    .put("mixedWords", stats.mixedWords).put("enWords", stats.enWords);
        } catch (Throwable ignored) {}
        return obj.toString();
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try { Log.w(TAG, message, throwable); } catch (Throwable ignored) {}
    }
}
