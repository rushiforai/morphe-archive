package app.patchlab.music.aidj;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Dual-layer memory engine:
 * 1) Session memory: tracks played, interventions spoken, topics, artists mentioned,
 *    discoveries proposed, mood shifts, feedback signals, greeting count (max 1/session).
 * 2) Persistent long-term memory: compact JSON stored privately in app filesDir,
 *    honoring DjSettings.isMemoryEnabled() and clearable on demand.
 */
public final class DjMemoryEngine {

    private static final String TAG = "PatchLabAIDJ.Mem";
    private static final String FILE_NAME = "patchlab_aidj_memory_v2.json";

    private static final int MAX_SESSION_SCRIPTS = 28;
    private static final int MAX_SESSION_TRACKS = 35;
    private static final int MAX_SESSION_FEEDBACK = 20;
    private static final int MAX_LONG_TERM_SCRIPTS = 48;
    private static final int MAX_LONG_TERM_TOPICS = 25;
    private static final int MAX_LONG_TERM_MOODS = 16;
    private static final int MAX_RECENT_SEGMENTS = 12;
    private static final int MAX_DISLIKED_SCRIPTS = 24;
    private static final int MAX_SCRIPT_HISTORY = 12;

    /** Entry shown in the DJ Console recent remarks history (with optional thumbs up/down). */
    public static final class ScriptHistoryEntry {
        public final String script;
        public final String segmentName;
        public final long timestampMs;
        public int rating; // 1 = liked, -1 = disliked, 0 = neutral

        public ScriptHistoryEntry(String script, String segmentName, long timestampMs, int rating) {
            this.script = script == null ? "" : script;
            this.segmentName = segmentName == null ? "" : segmentName;
            this.timestampMs = timestampMs;
            this.rating = rating;
        }
    }

    private final File storeFile;

    // Session memory (ephemeral per session / reset)
    private long sessionStartMs = System.currentTimeMillis();
    private int sessionGreetings = 0;
    private int sessionInterventions = 0;
    private int lastNameMentionGlobalIntervention = -20;
    private long lastNameMentionMs = 0L;
    private final Deque<String> sessionTracks = new ArrayDeque<>();
    private final Deque<String> sessionDiscoveries = new ArrayDeque<>();
    private final Deque<String> sessionScripts = new ArrayDeque<>();
    private final Deque<String> sessionSegments = new ArrayDeque<>();
    private final Deque<String> sessionTopics = new ArrayDeque<>();
    private final Deque<String> sessionArtistsMentioned = new ArrayDeque<>();
    private final Deque<String> sessionMoodShifts = new ArrayDeque<>();
    private final Deque<String> sessionFeedback = new ArrayDeque<>();
    private final Deque<ScriptHistoryEntry> recentHistoryEntries = new ArrayDeque<>();

    // Long-term persistent memory (compact, privacy-controlled)
    private final Deque<String> recentGlobalScripts = new ArrayDeque<>();
    private final Deque<String> recentGlobalTopics = new ArrayDeque<>();
    private final Deque<String> favoriteMoods = new ArrayDeque<>();
    private final Deque<String> dislikedScripts = new ArrayDeque<>();
    private int totalSessions = 1;
    private int totalInterventionsEver = 0;

    public DjMemoryEngine(Context ctx) {
        this.storeFile = ctx != null ? new File(ctx.getFilesDir(), FILE_NAME) : null;
        load();
    }

    public DjMemoryEngine(File customFile) {
        this.storeFile = customFile;
        load();
    }

    public synchronized void recordTrackPlayed(DjContextEngine.TrackInfo track, boolean wasDiscovery) {
        if (track == null || !track.isValid()) return;
        String entry = DjSecurity.sanitizeMetadata(track.artist, 48) + " - " + DjSecurity.sanitizeMetadata(track.title, 64);
        pushBounded(sessionTracks, entry, MAX_SESSION_TRACKS);
        if (wasDiscovery) {
            pushBounded(sessionDiscoveries, entry, 15);
        }
    }

    public synchronized void recordIntervention(String script, String topic, String artistMentioned, boolean isGreeting) {
        recordIntervention(script, topic, artistMentioned, isGreeting, "");
    }

    public synchronized void recordIntervention(
            String script, String topic, String artistMentioned, boolean isGreeting, String segmentName
    ) {
        if (script == null || script.trim().isEmpty()) return;
        String cleanScript = script.trim();
        String cleanSeg = segmentName == null ? "" : segmentName.trim();
        sessionInterventions++;
        totalInterventionsEver++;
        if (isGreeting) sessionGreetings++;

        String listener = DjSettings.getListenerName();
        if (!listener.isEmpty() && containsWholeWord(cleanScript, listener)) {
            long now = System.currentTimeMillis();
            lastNameMentionGlobalIntervention = totalInterventionsEver;
            lastNameMentionMs = now;
            DjSettings.setLastNameMentionMs(now);
        }

        pushBounded(sessionScripts, cleanScript, MAX_SESSION_SCRIPTS);
        if (!cleanSeg.isEmpty()) {
            pushBounded(sessionSegments, cleanSeg, MAX_RECENT_SEGMENTS);
        }
        recentHistoryEntries.addLast(new ScriptHistoryEntry(cleanScript, cleanSeg, System.currentTimeMillis(), 0));
        while (recentHistoryEntries.size() > MAX_SCRIPT_HISTORY) {
            recentHistoryEntries.removeFirst();
        }
        if (topic != null && !topic.trim().isEmpty()) {
            pushBounded(sessionTopics, topic.trim(), 20);
        }
        if (artistMentioned != null && !artistMentioned.trim().isEmpty()) {
            pushBounded(sessionArtistsMentioned, artistMentioned.trim(), 20);
        }

        if (DjSettings.isMemoryEnabled()) {
            pushBounded(recentGlobalScripts, cleanScript, MAX_LONG_TERM_SCRIPTS);
            if (topic != null && !topic.trim().isEmpty()) {
                pushBounded(recentGlobalTopics, topic.trim(), MAX_LONG_TERM_TOPICS);
            }
            save();
        }
    }

    public synchronized void recordScriptFeedback(String script, boolean liked) {
        if (script == null || script.trim().isEmpty()) return;
        String clean = script.trim();
        for (ScriptHistoryEntry e : recentHistoryEntries) {
            if (e.script.equals(clean)) {
                e.rating = liked ? 1 : -1;
            }
        }
        if (liked) {
            dislikedScripts.remove(clean);
            recordSessionFeedback("liked_line");
        } else {
            if (!dislikedScripts.contains(clean)) {
                pushBounded(dislikedScripts, clean, MAX_DISLIKED_SCRIPTS);
            }
            recordSessionFeedback("disliked_line");
        }
        if (DjSettings.isMemoryEnabled()) save();
    }

    public synchronized List<ScriptHistoryEntry> getRecentScriptEntries(int limit) {
        List<ScriptHistoryEntry> all = new ArrayList<>(recentHistoryEntries);
        java.util.Collections.reverse(all); // newest first for UI
        if (all.size() <= limit) return all;
        return new ArrayList<>(all.subList(0, limit));
    }

    public synchronized List<String> getRecentSegments(int limit) {
        return tailList(sessionSegments, limit);
    }

    public synchronized List<String> getDislikedScripts(int limit) {
        return tailList(dislikedScripts, limit);
    }

    public synchronized void recordMoodShift(String mood) {
        if (mood == null || mood.trim().isEmpty()) return;
        String clean = DjSecurity.sanitizeMetadata(mood, 40);
        pushBounded(sessionMoodShifts, clean, 12);
        if (DjSettings.isMemoryEnabled()) {
            pushBounded(favoriteMoods, clean, MAX_LONG_TERM_MOODS);
            save();
        }
    }

    public synchronized void recordSessionFeedback(String feedback) {
        if (feedback == null || feedback.trim().isEmpty()) return;
        pushBounded(sessionFeedback, DjSecurity.sanitizeMetadata(feedback, 80), MAX_SESSION_FEEDBACK);
    }

    public synchronized boolean hasGreetedInSession() {
        return sessionGreetings > 0;
    }

    public synchronized int getSessionInterventionsCount() {
        return sessionInterventions;
    }

    /**
     * Strictly prevents the DJ from overusing the listener's name across sessions and restarts.
     * Respects DjSettings.NameFrequency (OFF / RARE / OCCASIONAL) and never forces it on session start.
     */
    public synchronized boolean shouldMentionListenerNameNow() {
        String listener = DjSettings.getListenerName();
        if (listener == null || listener.trim().isEmpty()) return false;
        DjSettings.NameFrequency nf = DjSettings.getNameFrequency();
        if (nf == DjSettings.NameFrequency.OFF) return false;
        // Never shout the listener's name on the very first remark of a session!
        if (sessionInterventions < 2) return false;
        long effectiveLastMs = Math.max(lastNameMentionMs, DjSettings.getLastNameMentionMs());
        long sinceMs = effectiveLastMs == 0L ? Long.MAX_VALUE : Math.max(0L, System.currentTimeMillis() - effectiveLastMs);
        int sinceGlobal = totalInterventionsEver - lastNameMentionGlobalIntervention;
        if (effectiveLastMs == 0L && lastNameMentionGlobalIntervention < 0) {
            return sessionInterventions >= Math.min(3, nf.minRemarksBetween);
        }
        return sinceGlobal >= nf.minRemarksBetween && sinceMs >= nf.minIntervalMs;
    }

    private static boolean containsWholeWord(String text, String word) {
        if (text == null || word == null || word.trim().isEmpty()) return false;
        String pattern = "(?i)(^|[^\\p{L}\\p{N}])" + java.util.regex.Pattern.quote(word.trim()) + "($|[^\\p{L}\\p{N}])";
        return java.util.regex.Pattern.compile(pattern).matcher(text).find();
    }

    public synchronized long getSessionAgeMs() {
        return Math.max(0L, System.currentTimeMillis() - sessionStartMs);
    }

    /**
     * Returns recent spoken scripts (newest last) for semantic anti-repetition comparison.
     */
    public synchronized List<String> getRecentScripts(int limit) {
        List<String> combined = new ArrayList<>();
        if (DjSettings.isMemoryEnabled()) {
            combined.addAll(recentGlobalScripts);
        }
        for (String s : sessionScripts) {
            if (!combined.contains(s)) combined.add(s);
        }
        if (combined.size() <= limit) return combined;
        return new ArrayList<>(combined.subList(combined.size() - limit, combined.size()));
    }

    public synchronized List<String> getRecentSessionTracks(int limit) {
        return tailList(sessionTracks, limit);
    }

    public synchronized void resetSession() {
        sessionStartMs = System.currentTimeMillis();
        sessionGreetings = 0;
        sessionInterventions = 0;
        // Preserve lastNameMentionMs & lastNameMentionGlobalIntervention so resetting doesn't spam the listener's name!
        sessionTracks.clear();
        sessionDiscoveries.clear();
        sessionScripts.clear();
        sessionSegments.clear();
        sessionTopics.clear();
        sessionArtistsMentioned.clear();
        sessionMoodShifts.clear();
        sessionFeedback.clear();
        totalSessions++;
        if (DjSettings.isMemoryEnabled()) save();
    }

    public synchronized void clearAllMemory() {
        resetSession();
        recentGlobalScripts.clear();
        recentGlobalTopics.clear();
        favoriteMoods.clear();
        dislikedScripts.clear();
        recentHistoryEntries.clear();
        lastNameMentionGlobalIntervention = -20;
        lastNameMentionMs = 0L;
        DjSettings.setLastNameMentionMs(0L);
        totalSessions = 1;
        totalInterventionsEver = 0;
        if (storeFile != null && storeFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            storeFile.delete();
        }
    }

    public synchronized JSONObject buildCompactSummaryForLlm() {
        JSONObject out = new JSONObject();
        try {
            out.put("session_minutes", Math.round(getSessionAgeMs() / 60000.0));
            out.put("session_interventions", sessionInterventions);
            out.put("already_greeted_this_session", sessionGreetings > 0);
            out.put("recent_session_tracks", new JSONArray(tailList(sessionTracks, 8)));
            List<String> recentForLlm = getRecentScripts(6);
            String listener = DjSettings.getListenerName();
            if (!listener.isEmpty() && !shouldMentionListenerNameNow()) {
                // Scrub listener name from prior scripts in context so the LLM doesn't parrot it every turn
                String pattern = "(?i)\\b" + java.util.regex.Pattern.quote(listener) + "\\b";
                List<String> scrubbed = new ArrayList<>(recentForLlm.size());
                for (String s : recentForLlm) {
                    scrubbed.add(s.replaceAll(pattern, "").replaceAll("\\s+", " ").trim());
                }
                recentForLlm = scrubbed;
            }
            out.put("recent_scripts_do_not_repeat", new JSONArray(recentForLlm));
            if (!sessionSegments.isEmpty()) {
                out.put("recent_segments_avoid_repeating", new JSONArray(tailList(sessionSegments, 4)));
            }
            if (!dislikedScripts.isEmpty()) {
                out.put("disliked_lines_never_imitate", new JSONArray(tailList(dislikedScripts, 6)));
            }
            out.put("recent_topics_avoid_repeating", new JSONArray(tailList(sessionTopics, 6)));
            out.put("recent_artists_mentioned", new JSONArray(tailList(sessionArtistsMentioned, 6)));
            out.put("session_feedback_signals", new JSONArray(tailList(sessionFeedback, 6)));
            if (!sessionMoodShifts.isEmpty()) {
                out.put("session_mood_shifts", new JSONArray(tailList(sessionMoodShifts, 4)));
            }
            if (DjSettings.isMemoryEnabled() && !favoriteMoods.isEmpty()) {
                out.put("long_term_moods", new JSONArray(tailList(favoriteMoods, 5)));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public synchronized String buildHumanSummary() {
        return DjI18n.t("Sesión actual: ", "Current session: ") + sessionTracks.size() + DjI18n.t(" pistas · ", " tracks · ")
                + sessionInterventions + DjI18n.t(" locuciones · ", " remarks · ")
                + sessionFeedback.size() + DjI18n.t(" señales de feedback\n", " feedback signals\n")
                + DjI18n.t("Memoria persistente: ", "Persistent memory: ")
                + (DjSettings.isMemoryEnabled() ? DjI18n.t("Activa", "Active") : DjI18n.t("Desactivada", "Disabled"))
                + DjI18n.t(" · Locuciones guardadas: ", " · Saved scripts: ") + recentGlobalScripts.size()
                + DjI18n.t(" · Sesiones: ", " · Sessions: ") + totalSessions;
    }

    private static void pushBounded(Deque<String> dq, String item, int max) {
        if (item == null || item.isEmpty()) return;
        dq.addLast(item);
        while (dq.size() > max) dq.removeFirst();
    }

    private static List<String> tailList(Deque<String> dq, int limit) {
        List<String> all = new ArrayList<>(dq);
        if (all.size() <= limit) return all;
        return new ArrayList<>(all.subList(all.size() - limit, all.size()));
    }

    private void load() {
        if (storeFile == null || !storeFile.exists()) return;
        try (FileInputStream fis = new FileInputStream(storeFile)) {
            byte[] buf = new byte[(int) Math.min(storeFile.length(), 512 * 1024)];
            int n = fis.read(buf);
            if (n <= 0) return;
            JSONObject root = new JSONObject(new String(buf, 0, n, StandardCharsets.UTF_8));
            totalSessions = Math.max(1, root.optInt("total_sessions", 1));
            totalInterventionsEver = Math.max(0, root.optInt("total_interventions", 0));
            lastNameMentionMs = Math.max(lastNameMentionMs, root.optLong("last_name_mention_ms", 0L));
            lastNameMentionGlobalIntervention = root.optInt("last_name_mention_global", -20);
            loadArray(root.optJSONArray("scripts"), recentGlobalScripts, MAX_LONG_TERM_SCRIPTS);
            loadArray(root.optJSONArray("topics"), recentGlobalTopics, MAX_LONG_TERM_TOPICS);
            loadArray(root.optJSONArray("moods"), favoriteMoods, MAX_LONG_TERM_MOODS);
            loadArray(root.optJSONArray("disliked"), dislikedScripts, MAX_DISLIKED_SCRIPTS);
            JSONArray histArr = root.optJSONArray("history_entries");
            if (histArr != null) {
                for (int i = 0; i < histArr.length(); i++) {
                    JSONObject o = histArr.optJSONObject(i);
                    if (o == null) continue;
                    String sc = o.optString("s", "").trim();
                    if (sc.isEmpty()) continue;
                    recentHistoryEntries.addLast(new ScriptHistoryEntry(
                            sc, o.optString("seg", ""), o.optLong("t", 0L), o.optInt("r", 0)));
                    while (recentHistoryEntries.size() > MAX_SCRIPT_HISTORY) recentHistoryEntries.removeFirst();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "load failed: " + t.getClass().getSimpleName());
        }
    }

    private void save() {
        if (storeFile == null) return;
        try {
            JSONObject root = new JSONObject();
            root.put("version", 3);
            root.put("total_sessions", totalSessions);
            root.put("total_interventions", totalInterventionsEver);
            root.put("last_name_mention_ms", Math.max(lastNameMentionMs, DjSettings.getLastNameMentionMs()));
            root.put("last_name_mention_global", lastNameMentionGlobalIntervention);
            root.put("scripts", new JSONArray(recentGlobalScripts));
            root.put("topics", new JSONArray(recentGlobalTopics));
            root.put("moods", new JSONArray(favoriteMoods));
            root.put("disliked", new JSONArray(dislikedScripts));
            JSONArray histArr = new JSONArray();
            for (ScriptHistoryEntry e : recentHistoryEntries) {
                JSONObject o = new JSONObject();
                o.put("s", e.script);
                o.put("seg", e.segmentName);
                o.put("t", e.timestampMs);
                o.put("r", e.rating);
                histArr.put(o);
            }
            root.put("history_entries", histArr);
            File tmp = new File(storeFile.getParentFile(), FILE_NAME + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.renameTo(storeFile);
        } catch (Throwable t) {
            Log.w(TAG, "save failed: " + t.getClass().getSimpleName());
        }
    }

    private static void loadArray(JSONArray arr, Deque<String> target, int max) {
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            String v = arr.optString(i, "").trim();
            if (!v.isEmpty()) pushBounded(target, v, max);
        }
    }
}