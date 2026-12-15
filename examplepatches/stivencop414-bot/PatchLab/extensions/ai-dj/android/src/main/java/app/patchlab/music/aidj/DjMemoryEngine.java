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

    private static final int MAX_SESSION_SCRIPTS = 24;
    private static final int MAX_SESSION_TRACKS = 35;
    private static final int MAX_SESSION_FEEDBACK = 20;
    private static final int MAX_LONG_TERM_SCRIPTS = 40;
    private static final int MAX_LONG_TERM_TOPICS = 25;
    private static final int MAX_LONG_TERM_MOODS = 16;

    private final File storeFile;

    // Session memory (ephemeral per session / reset)
    private long sessionStartMs = System.currentTimeMillis();
    private int sessionGreetings = 0;
    private int sessionInterventions = 0;
    private int lastNameMentionIntervention = -10;
    private long lastNameMentionMs = 0L;
    private final Deque<String> sessionTracks = new ArrayDeque<>();
    private final Deque<String> sessionDiscoveries = new ArrayDeque<>();
    private final Deque<String> sessionScripts = new ArrayDeque<>();
    private final Deque<String> sessionTopics = new ArrayDeque<>();
    private final Deque<String> sessionArtistsMentioned = new ArrayDeque<>();
    private final Deque<String> sessionMoodShifts = new ArrayDeque<>();
    private final Deque<String> sessionFeedback = new ArrayDeque<>();

    // Long-term persistent memory (compact, privacy-controlled)
    private final Deque<String> recentGlobalScripts = new ArrayDeque<>();
    private final Deque<String> recentGlobalTopics = new ArrayDeque<>();
    private final Deque<String> favoriteMoods = new ArrayDeque<>();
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
        if (script == null || script.trim().isEmpty()) return;
        String cleanScript = script.trim();
        sessionInterventions++;
        totalInterventionsEver++;
        if (isGreeting) sessionGreetings++;

        String listener = DjSettings.getListenerName();
        if (!listener.isEmpty() && cleanScript.toLowerCase(java.util.Locale.ROOT)
                .contains(listener.toLowerCase(java.util.Locale.ROOT))) {
            lastNameMentionIntervention = sessionInterventions;
            lastNameMentionMs = System.currentTimeMillis();
        }

        pushBounded(sessionScripts, cleanScript, MAX_SESSION_SCRIPTS);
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
     * Prevents the DJ from overusing the listener's name on every intervention.
     * Allows mentioning it once at session welcome, then at most once every 5 interventions
     * AND at least 8 minutes apart.
     */
    public synchronized boolean shouldMentionListenerNameNow() {
        String listener = DjSettings.getListenerName();
        if (listener == null || listener.trim().isEmpty()) return false;
        if (sessionInterventions == 0 && lastNameMentionMs == 0L) return true;
        int sinceCount = sessionInterventions - lastNameMentionIntervention;
        long sinceMs = lastNameMentionMs == 0L ? Long.MAX_VALUE : (System.currentTimeMillis() - lastNameMentionMs);
        return sinceCount >= 5 && sinceMs >= 8 * 60_000L;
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
        lastNameMentionIntervention = -10;
        lastNameMentionMs = 0L;
        sessionTracks.clear();
        sessionDiscoveries.clear();
        sessionScripts.clear();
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
            loadArray(root.optJSONArray("scripts"), recentGlobalScripts, MAX_LONG_TERM_SCRIPTS);
            loadArray(root.optJSONArray("topics"), recentGlobalTopics, MAX_LONG_TERM_TOPICS);
            loadArray(root.optJSONArray("moods"), favoriteMoods, MAX_LONG_TERM_MOODS);
        } catch (Throwable t) {
            Log.w(TAG, "load failed: " + t.getClass().getSimpleName());
        }
    }

    private void save() {
        if (storeFile == null) return;
        try {
            JSONObject root = new JSONObject();
            root.put("version", 2);
            root.put("total_sessions", totalSessions);
            root.put("total_interventions", totalInterventionsEver);
            root.put("scripts", new JSONArray(recentGlobalScripts));
            root.put("topics", new JSONArray(recentGlobalTopics));
            root.put("moods", new JSONArray(favoriteMoods));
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
