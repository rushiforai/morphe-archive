package dev.abotmaker.ramblerenhancements;

import android.content.*;
import android.os.*;
import android.util.Log;
import org.json.JSONObject;
import java.text.*;
import java.util.*;
import java.util.function.Function;
import java.util.regex.*;

/** Private, 100% on-device dictation statistics tracker persisted as aggregate counters in CE SharedPreferences. */
public final class RamblerDictationStats {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_STATS_JSON = "pref_rambler_stats_v1";
    private static final long MIN_SPEAKING_MS = 200L, MAX_SPEAKING_MS = 3_600_000L, MAX_FALLBACK_SPEAKING_MS = 300_000L,
            MIN_LATENCY_MS = 10L, MAX_LATENCY_MS = 30_000L, MIN_PEAK_WPM_SPEAKING_MS = 1500L,
            DEDUP_COMMIT_WINDOW_MS = 1200L, CANCEL_AFTER_STOP_DEDUP_MS = 150L, NO_TEXT_FALLBACK_DELAY_MS = 180L;
    private static final int MIN_PEAK_WPM_WORDS = 5, MAX_SANE_PEAK_WPM = 400;
    private static final double UNTIMED_FALLBACK_DICTATION_WPM = 150.0;
    public static final int ROLLING_WINDOW_DAYS = 7, MODE_AUTO = 0, MODE_PURE_BN = 1, MODE_MIXED = 2, MODE_EN = 3;

    private static final String[] BENGALI_WEEKDAYS = {"", "\u09B0\u09AC\u09BF", "\u09B8\u09CB\u09AE", "\u09AE\u0999\u09CD\u0997\u09B2", "\u09AC\u09C1\u09A7", "\u09AC\u09C3\u09B9\u0983", "\u09B6\u09C1\u0995\u09CD\u09B0", "\u09B6\u09A8\u09BF"};
    private static final Pattern WORD_TOKEN_PATTERN = Pattern.compile("[\\p{IsHan}\\p{IsHiragana}\\p{IsKatakana}]|[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}\\u200C\\u200D]*(?:['\\u2019\\-][\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}\\u200C\\u200D]*)*");

    interface Clock { long elapsedRealtime(); long currentTimeMillis(); }
    interface DelayedScheduler { void schedule(Runnable action, long delayMs); void cancelAll(); }

    private static final DelayedScheduler MAIN_SCHEDULER = new DelayedScheduler() {
        private final Object token = new Object(); private volatile Handler handler;
        @Override public void schedule(Runnable action, long delayMs) {
            Handler h = handler; if (h == null) try { Looper l = Looper.getMainLooper(); if (l != null) handler = h = new Handler(l); } catch (Throwable ignored) {}
            if (h != null) { h.removeCallbacksAndMessages(token); h.postAtTime(action, token, SystemClock.uptimeMillis() + Math.max(0L, delayMs)); }
        }
        @Override public void cancelAll() { Handler h = handler; if (h != null) h.removeCallbacksAndMessages(token); }
    };
    private static final Clock SYSTEM_CLOCK = new Clock() {
        @Override public long elapsedRealtime() { return SystemClock.elapsedRealtime(); }
        @Override public long currentTimeMillis() { return System.currentTimeMillis(); }
    };

    public static final class StatsSnapshot {
        public final long totalWords, totalSessions, timedWords, totalSpeakingMs, totalLatencyMs, latencySamples, lastLatencyMs,
                todayWords, todaySessions, firstRecordedMs, pureBnWords, mixedWords, enWords;
        public final int bestWpm; public final String todayKey; public final Map<String, Long> dailyWords;

        public StatsSnapshot(long totalWords, long totalSessions, long timedWords, long totalSpeakingMs, long totalLatencyMs,
                long latencySamples, long lastLatencyMs, int bestWpm, String todayKey, long todayWords, long todaySessions, long firstRecordedMs) {
            this(totalWords, totalSessions, timedWords, totalSpeakingMs, totalLatencyMs, latencySamples, lastLatencyMs, bestWpm, todayKey, todayWords, todaySessions, firstRecordedMs, null, 0L, 0L, 0L);
        }
        public StatsSnapshot(long totalWords, long totalSessions, long timedWords, long totalSpeakingMs, long totalLatencyMs,
                long latencySamples, long lastLatencyMs, int bestWpm, String todayKey, long todayWords, long todaySessions,
                long firstRecordedMs, Map<String, Long> dailyWords, long pureBnWords, long mixedWords, long enWords) {
            this.totalWords = Math.max(0L, totalWords); this.totalSessions = Math.max(0L, totalSessions); this.timedWords = Math.max(0L, timedWords);
            this.totalSpeakingMs = Math.max(0L, totalSpeakingMs); this.totalLatencyMs = Math.max(0L, totalLatencyMs);
            this.latencySamples = Math.max(0L, latencySamples); this.lastLatencyMs = Math.max(0L, lastLatencyMs); this.bestWpm = Math.max(0, bestWpm);
            this.todayKey = todayKey == null ? "" : todayKey; this.todayWords = Math.max(0L, todayWords); this.todaySessions = Math.max(0L, todaySessions);
            this.firstRecordedMs = Math.max(0L, firstRecordedMs);
            TreeMap<String, Long> cleaned = new TreeMap<>();
            if (dailyWords != null) for (Map.Entry<String, Long> e : dailyWords.entrySet()) if (e.getKey() != null && e.getKey().length() == 8 && e.getValue() != null && e.getValue() > 0L) cleaned.put(e.getKey(), e.getValue());
            if (cleaned.isEmpty() && this.todayKey.length() == 8 && this.todayWords > 0L) cleaned.put(this.todayKey, this.todayWords);
            while (cleaned.size() > ROLLING_WINDOW_DAYS) cleaned.remove(cleaned.firstKey());
            this.dailyWords = Collections.unmodifiableMap(new LinkedHashMap<>(cleaned));
            this.pureBnWords = Math.max(0L, pureBnWords); this.mixedWords = Math.max(0L, mixedWords); this.enWords = Math.max(0L, enWords);
        }
        public static StatsSnapshot empty() { return new StatsSnapshot(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0, "", 0L, 0L, 0L); }
        public boolean isEmpty() { return totalSessions == 0L && totalWords == 0L; }
        public int averageWpm() { return (timedWords <= 0L || totalSpeakingMs < 1000L) ? 0 : (int) Math.round((timedWords * 60_000.0) / totalSpeakingMs); }
        private double effectiveWpmExact() { double ms = (double) totalSpeakingMs + (double) totalLatencyMs; return (timedWords <= 0L || totalSpeakingMs < 1000L || ms <= 0.0) ? 0.0 : (timedWords * 60_000.0) / ms; }
        public int effectiveWpm() { return (int) Math.round(effectiveWpmExact()); }
        public long averageLatencyMs() { return (latencySamples <= 0L || totalLatencyMs <= 0L) ? 0L : Math.round((double) totalLatencyMs / latencySamples); }
        public long estimatedTimeSavedMs(int baselineWpm) {
            if (totalWords <= 0L) return 0L;
            double typingMs = (totalWords * 60_000.0) / RamblerEnhancementsSettings.clampTypingBaselineWpm(baselineWpm);
            double actualMs = totalSpeakingMs + totalLatencyMs + (Math.max(0L, totalWords - timedWords) * 60_000.0 / UNTIMED_FALLBACK_DICTATION_WPM);
            return Math.max(0L, Math.round(typingMs - actualMs));
        }
        public float speedMultiplier(int baselineWpm) { double eff = effectiveWpmExact(); return eff <= 0.0 ? 0f : (float) (eff / RamblerEnhancementsSettings.clampTypingBaselineWpm(baselineWpm)); }
        public long todayWordsFor(String key) { return (key == null || key.isEmpty()) ? 0L : (key.equals(todayKey) ? todayWords : dailyWords.getOrDefault(key, 0L)); }
        public long todaySessionsFor(String key) { return key != null && key.equals(todayKey) ? todaySessions : 0L; }
        public long[] last7DaysWords(long refWallMs) {
            long[] out = new long[ROLLING_WINDOW_DAYS]; String[] keys = last7DayKeys(refWallMs);
            for (int i = 0; i < ROLLING_WINDOW_DAYS; i++) { Long v = dailyWords.get(keys[i]); out[i] = v != null ? v : (keys[i].equals(todayKey) ? todayWords : 0L); }
            return out;
        }
        public long last7DaysTotalWords(long refWallMs) { long s = 0L; for (long v : last7DaysWords(refWallMs)) s += v; return s; }
        public long totalModeWords() { return pureBnWords + mixedWords + enWords; }
    }

    private static final Object STATS_LOCK = new Object();
    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile DelayedScheduler delayedScheduler = MAIN_SCHEDULER;
    private static long activeVoiceStartElapsedMs, activeListeningStopElapsedMs, lastStopCueElapsedMs, sessionGeneration, lastCommitWallMs, lastCommittedFingerprint;
    private static boolean listeningCueActive, sessionActive, sessionCommitted, sessionOutcomeSignaled, pendingAutoRetry, voiceErrorInactive;
    private static int lastCommittedLength = -1;

    private RamblerDictationStats() {}
    static void setClockForTesting(Clock tc) { synchronized (STATS_LOCK) { clock = tc == null ? SYSTEM_CLOCK : tc; } }
    static void setDelayedSchedulerForTesting(DelayedScheduler s) { synchronized (STATS_LOCK) { delayedScheduler = s == null ? MAIN_SCHEDULER : s; } }
    static void clearForTesting() {
        cancelPendingCues();
        synchronized (STATS_LOCK) {
            clock = SYSTEM_CLOCK; delayedScheduler = MAIN_SCHEDULER;
            activeVoiceStartElapsedMs = activeListeningStopElapsedMs = lastStopCueElapsedMs = sessionGeneration = lastCommitWallMs = lastCommittedFingerprint = 0L;
            listeningCueActive = sessionActive = sessionCommitted = sessionOutcomeSignaled = pendingAutoRetry = voiceErrorInactive = false; lastCommittedLength = -1;
        }
    }
    private static void cancelPendingCues() { delayedScheduler.cancelAll(); RamblerDictationSounds.cancelPendingDelayedCue(); }

    public static void onVoiceStart() {
        cancelPendingCues();
        try { long now = clock.elapsedRealtime(); synchronized (STATS_LOCK) { sessionGeneration++; activeVoiceStartElapsedMs = now; activeListeningStopElapsedMs = lastStopCueElapsedMs = 0L; listeningCueActive = sessionActive = true; sessionCommitted = sessionOutcomeSignaled = pendingAutoRetry = voiceErrorInactive = false; } }
        catch (Throwable t) { logWarn("onVoiceStart stats hook failed", t); }
        RamblerLearnedFixesTracker.onVoiceStart(); RamblerWaveformRuntime.onVoiceStart(); RamblerDictationHaptics.playListeningCue(true); RamblerDictationSounds.playCue(RamblerDictationSounds.Cue.START);
    }
    public static void onListeningStop() {
        boolean stopCue = false;
        try { long now = clock.elapsedRealtime(); synchronized (STATS_LOCK) { stopCue = listeningCueActive; listeningCueActive = false; activeListeningStopElapsedMs = now; if (stopCue) lastStopCueElapsedMs = now; } }
        catch (Throwable t) { logWarn("onListeningStop stats hook failed", t); }
        if (stopCue) RamblerDictationHaptics.playListeningCue(false);
    }
    public static void onVoiceAbort() {
        boolean cancelCue = false;
        try {
            long now = clock.elapsedRealtime();
            synchronized (STATS_LOCK) { if (sessionActive && !sessionOutcomeSignaled) { cancelCue = lastStopCueElapsedMs == 0L || (now - lastStopCueElapsedMs) >= CANCEL_AFTER_STOP_DEDUP_MS; sessionGeneration++; listeningCueActive = sessionActive = pendingAutoRetry = false; sessionOutcomeSignaled = true; } }
            cancelPendingCues();
        } catch (Throwable t) { logWarn("onVoiceAbort hook failed", t); }
        if (cancelCue) RamblerDictationHaptics.playCancelCue();
        RamblerWaveformRuntime.onVoiceAbort();
    }
    public static void onVoiceErrorBegin() { synchronized (STATS_LOCK) { pendingAutoRetry = voiceErrorInactive = false; } }
    public static void onVoiceErrorInactive() { synchronized (STATS_LOCK) { voiceErrorInactive = true; } }
    public static void onVoiceErrorPendingRetry() { synchronized (STATS_LOCK) { pendingAutoRetry = true; } delayedScheduler.cancelAll(); }
    public static void onVoiceErrorFinished() {
        boolean errCue = false;
        try {
            synchronized (STATS_LOCK) { if (!voiceErrorInactive && canSignalUncommittedFailureLocked()) { sessionGeneration++; listeningCueActive = sessionActive = false; sessionOutcomeSignaled = errCue = true; } voiceErrorInactive = false; }
            if (errCue) cancelPendingCues();
        } catch (Throwable t) { logWarn("onVoiceErrorFinished hook failed", t); }
        if (errCue) { RamblerDictationHaptics.playErrorCue(); RamblerWaveformRuntime.onVoiceAbort(); }
    }
    public static void onVoiceStop() {
        try {
            final long expectedGen; synchronized (STATS_LOCK) { if (!canSignalUncommittedFailureLocked()) return; expectedGen = sessionGeneration; }
            delayedScheduler.schedule(() -> {
                boolean fire = false;
                synchronized (STATS_LOCK) { if (sessionGeneration == expectedGen && canSignalUncommittedFailureLocked()) { listeningCueActive = sessionActive = false; sessionOutcomeSignaled = fire = true; } }
                if (fire) RamblerDictationHaptics.playErrorCue();
            }, NO_TEXT_FALLBACK_DELAY_MS);
        } catch (Throwable t) { logWarn("onVoiceStop hook failed", t); }
    }

    private static boolean canSignalUncommittedFailureLocked() { return sessionActive && !sessionCommitted && !sessionOutcomeSignaled && !pendingAutoRetry; }
    public static void onDictationCommitted(Context ctx, String text) { onDictationCommitted(ctx, text, MODE_AUTO); }

    public static void onDictationCommitted(Context context, String committedText, int scriptMode) {
        if (context == null || committedText == null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) return;
        try {
            String trimmed = committedText.trim();
            if (trimmed.isEmpty()) { synchronized (STATS_LOCK) { activeVoiceStartElapsedMs = activeListeningStopElapsedMs = 0L; listeningCueActive = false; } return; }
            RamblerWaveformRuntime.onDictationCommitted();
            int words = countWords(trimmed), len = trimmed.length(); boolean statsOn = RamblerEnhancementsSettings.readStatsEnabled(context);
            long commitEl = clock.elapsedRealtime(), commitWall = clock.currentTimeMillis(), fp = computeFnv1a64(trimmed), startEl, stopEl;
            synchronized (STATS_LOCK) {
                if (activeVoiceStartElapsedMs == 0L && activeListeningStopElapsedMs == 0L && len == lastCommittedLength && fp == lastCommittedFingerprint && Math.abs(commitWall - lastCommitWallMs) <= DEDUP_COMMIT_WINDOW_MS) return;
                startEl = activeVoiceStartElapsedMs; stopEl = activeListeningStopElapsedMs; sessionGeneration++; activeVoiceStartElapsedMs = activeListeningStopElapsedMs = lastStopCueElapsedMs = 0L;
                listeningCueActive = sessionActive = pendingAutoRetry = false; sessionCommitted = sessionOutcomeSignaled = true;
                lastCommitWallMs = commitWall; lastCommittedFingerprint = fp; lastCommittedLength = len;
            }
            delayedScheduler.cancelAll(); RamblerDictationSounds.playCue(context, RamblerDictationSounds.Cue.DONE);
            if (!statsOn || words <= 0) return;
            int mode = (scriptMode == MODE_PURE_BN || scriptMode == MODE_MIXED || scriptMode == MODE_EN) ? scriptMode : classifyTextMode(trimmed);
            synchronized (STATS_LOCK) { recordCommitLocked(context, words, mode, startEl, stopEl, commitEl, commitWall); }
        } catch (Throwable t) { logWarn("onDictationCommitted stats recording failed", t); }
    }

    private static void recordCommitLocked(Context ctx, int words, int mode, long startEl, long stopEl, long commitEl, long commitWall) {
        long speakingMs = (startEl > 0L && stopEl >= startEl) ? inRangeOrZero(stopEl - startEl, MIN_SPEAKING_MS, MAX_SPEAKING_MS)
                : ((startEl > 0L && stopEl == 0L && commitEl >= startEl) ? inRangeOrZero(commitEl - startEl, MIN_SPEAKING_MS, MAX_FALLBACK_SPEAKING_MS) : 0L);
        long latencyMs = (stopEl > 0L && commitEl >= stopEl) ? inRangeOrZero(commitEl - stopEl, MIN_LATENCY_MS, MAX_LATENCY_MS) : 0L;
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); if (prefs == null) return;
        StatsSnapshot prev = parseJson(prefs.getString(PREF_KEY_STATS_JSON, null)); String dayKey = formatDayKey(commitWall); boolean sameDay = dayKey.equals(prev.todayKey);
        int bestWpm = prev.bestWpm;
        if (words >= MIN_PEAK_WPM_WORDS && speakingMs >= MIN_PEAK_WPM_SPEAKING_MS) { int sWpm = (int) Math.round((words * 60_000.0) / speakingMs); if (sWpm > bestWpm && sWpm <= MAX_SANE_PEAK_WPM) bestWpm = sWpm; }
        TreeMap<String, Long> daily = new TreeMap<>(prev.dailyWords);
        daily.put(dayKey, daily.getOrDefault(dayKey, sameDay ? prev.todayWords : 0L) + words);
        daily.headMap(last7DayKeys(commitWall)[0]).clear(); while (daily.size() > ROLLING_WINDOW_DAYS) daily.remove(daily.firstKey());
        StatsSnapshot updated = new StatsSnapshot(prev.totalWords + words, prev.totalSessions + 1L, prev.timedWords + (speakingMs > 0L ? words : 0L),
                prev.totalSpeakingMs + speakingMs, prev.totalLatencyMs + latencyMs, prev.latencySamples + (latencyMs > 0L ? 1L : 0L), latencyMs > 0L ? latencyMs : prev.lastLatencyMs,
                bestWpm, dayKey, (sameDay ? prev.todayWords : 0L) + words, (sameDay ? prev.todaySessions : 0L) + 1L, prev.firstRecordedMs > 0L ? prev.firstRecordedMs : commitWall, daily,
                prev.pureBnWords + (mode == MODE_PURE_BN ? words : 0L), prev.mixedWords + (mode == MODE_MIXED ? words : 0L), prev.enWords + (mode == MODE_EN ? words : 0L));
        prefs.edit().putString(PREF_KEY_STATS_JSON, serializeJson(updated)).apply();
    }

    private static long inRangeOrZero(long v, long min, long max) { return (v >= min && v <= max) ? v : 0L; }
    static int classifyTextMode(String text) {
        if (text == null || text.isEmpty()) return MODE_EN; boolean bn = false, lat = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i); if (c >= '\u0980' && c <= '\u09FF' && Character.isLetter(c)) bn = true; else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) lat = true;
            if (bn && lat) return MODE_MIXED;
        }
        return bn ? MODE_PURE_BN : MODE_EN;
    }
    private static long computeFnv1a64(String text) {
        long h = 0xcbf29ce484222325L; for (int i = 0; i < text.length(); i++) { char c = text.charAt(i); h = ((h ^ (c & 0xFFL)) * 0x100000001b3L ^ ((c >>> 8) & 0xFFL)) * 0x100000001b3L; } return h;
    }
    public static StatsSnapshot readSnapshot(Context ctx) { synchronized (STATS_LOCK) { SharedPreferences p = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); return p == null ? StatsSnapshot.empty() : parseJson(p.getString(PREF_KEY_STATS_JSON, null)); } }
    public static boolean resetStats(Context ctx) {
        if (ctx == null) return false;
        synchronized (STATS_LOCK) {
            activeVoiceStartElapsedMs = activeListeningStopElapsedMs = lastCommitWallMs = lastCommittedFingerprint = 0L; listeningCueActive = false; lastCommittedLength = -1;
            SharedPreferences p = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); return p != null && p.edit().remove(PREF_KEY_STATS_JSON).commit();
        }
    }
    public static String currentDayKey() { return formatDayKey(clock.currentTimeMillis()); }
    public static long currentWallTimeMillis() { return clock.currentTimeMillis(); }
    static String formatDayKey(long ms) { return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date(ms)); }
    private static String[] walkRollingDays(long refMs, Function<Calendar, String> fn) {
        String[] out = new String[ROLLING_WINDOW_DAYS]; Calendar cal = Calendar.getInstance(); cal.setTimeInMillis(refMs);
        for (int i = ROLLING_WINDOW_DAYS - 1; i >= 0; i--) { out[i] = fn.apply(cal); cal.add(Calendar.DAY_OF_YEAR, -1); }
        return out;
    }
    public static String[] last7DayKeys(long refMs) { SimpleDateFormat f = new SimpleDateFormat("yyyyMMdd", Locale.US); return walkRollingDays(refMs, c -> f.format(c.getTime())); }
    public static String[] last7DayLabels(long refMs) { return last7DayLabels(refMs, Locale.getDefault()); }
    static String[] last7DayLabels(long refMs, Locale locale) {
        Locale loc = locale != null ? locale : Locale.getDefault();
        if ("bn".equals(loc.getLanguage())) return walkRollingDays(refMs, cal -> { int d = cal.get(Calendar.DAY_OF_WEEK); return (d >= 1 && d < BENGALI_WEEKDAYS.length) ? BENGALI_WEEKDAYS[d] : ""; });
        SimpleDateFormat fmt = new SimpleDateFormat("EEE", loc);
        return walkRollingDays(refMs, cal -> { String d = fmt.format(cal.getTime()); return (d == null || d.isEmpty()) ? "" : firstGraphemeCluster(d, loc).toUpperCase(loc); });
    }
    static String firstGraphemeCluster(String text, Locale locale) {
        if (text == null || text.isEmpty()) return "";
        BreakIterator bi = BreakIterator.getCharacterInstance(locale != null ? locale : Locale.getDefault()); bi.setText(text);
        int end = bi.next(); if (end == BreakIterator.DONE || end <= 0) end = text.offsetByCodePoints(0, 1);
        while (end < text.length()) { int cp = text.codePointAt(end), t = Character.getType(cp); if (t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK || t == Character.ENCLOSING_MARK) end += Character.charCount(cp); else break; }
        return text.substring(0, end);
    }
    public static int countWords(String text) { if (text == null || text.trim().isEmpty()) return 0; Matcher m = WORD_TOKEN_PATTERN.matcher(text); int n = 0; while (m.find()) n++; return n; }
    public static String formatCount(long count) { return NumberFormat.getIntegerInstance(Locale.getDefault()).format(Math.max(0L, count)); }
    public static String formatWpm(int wpm) { return wpm <= 0 ? "—" : (formatCount(wpm) + " WPM"); }
    public static String formatLatency(long ms) { return ms <= 0L ? "—" : (ms < 1000L ? (ms + " ms") : String.format(Locale.US, "%.2fs", ms / 1000.0)); }
    public static String formatTimeSaved(long savedMs, boolean hasSessions) {
        if (!hasSessions) return "—"; if (savedMs <= 0L) return "0s"; if (savedMs < 1000L) return "< 1s";
        long sec = Math.round(savedMs / 1000.0); if (sec < 60L) return sec + "s";
        long min = sec / 60L, rs = sec % 60L; if (min < 60L) return rs == 0L ? (min + "m") : (min + "m " + rs + "s");
        long hrs = min / 60L, rm = min % 60L; return rm == 0L ? (hrs + "h") : (hrs + "h " + rm + "m");
    }
    public static String formatSpeedBadge(float mult) { return mult < 1.05f ? "Private · Local" : String.format(Locale.US, "%.1f× faster", mult); }

    static StatsSnapshot parseJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return StatsSnapshot.empty();
        try {
            JSONObject o = new JSONObject(raw), dObj = o.optJSONObject("dailyWords"); Map<String, Long> daily = new LinkedHashMap<>();
            if (dObj != null) for (Iterator<String> it = dObj.keys(); it.hasNext(); ) { String k = it.next(); long v = dObj.optLong(k, 0L); if (k != null && k.length() == 8 && v > 0L) daily.put(k, v); }
            return new StatsSnapshot(o.optLong("totalWords", 0L), o.optLong("totalSessions", 0L), o.optLong("timedWords", 0L), o.optLong("totalSpeakingMs", 0L),
                    o.optLong("totalLatencyMs", 0L), o.optLong("latencySamples", 0L), o.optLong("lastLatencyMs", 0L), o.optInt("bestWpm", 0),
                    o.optString("todayKey", ""), o.optLong("todayWords", 0L), o.optLong("todaySessions", 0L), o.optLong("firstRecordedMs", 0L),
                    daily, o.optLong("pureBnWords", 0L), o.optLong("mixedWords", 0L), o.optLong("enWords", 0L));
        } catch (Throwable err) { logWarn("Failed to parse dictation stats JSON", err); return StatsSnapshot.empty(); }
    }
    static String serializeJson(StatsSnapshot s) {
        JSONObject o = new JSONObject(), dObj = new JSONObject();
        try {
            for (Map.Entry<String, Long> e : s.dailyWords.entrySet()) dObj.put(e.getKey(), e.getValue());
            o.put("totalWords", s.totalWords).put("totalSessions", s.totalSessions).put("timedWords", s.timedWords).put("totalSpeakingMs", s.totalSpeakingMs)
                    .put("totalLatencyMs", s.totalLatencyMs).put("latencySamples", s.latencySamples).put("lastLatencyMs", s.lastLatencyMs).put("bestWpm", s.bestWpm)
                    .put("todayKey", s.todayKey).put("todayWords", s.todayWords).put("todaySessions", s.todaySessions).put("firstRecordedMs", s.firstRecordedMs)
                    .put("dailyWords", dObj).put("pureBnWords", s.pureBnWords).put("mixedWords", s.mixedWords).put("enWords", s.enWords);
        } catch (Throwable ignored) {}
        return o.toString();
    }
    private static void logWarn(String m, Throwable t) { try { Log.w(TAG, m, t); } catch (Throwable ignored) {} }
}
