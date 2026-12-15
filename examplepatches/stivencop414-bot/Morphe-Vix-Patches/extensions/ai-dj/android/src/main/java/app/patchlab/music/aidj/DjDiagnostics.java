package app.patchlab.music.aidj;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Lightweight, privacy-safe diagnostics and live event observability for AI DJ Intelligence 2.0.
 * Never logs or exposes API keys, bearer tokens, or private headers.
 */
public final class DjDiagnostics {

    public static final String MODULE_VERSION = "3.1.0";
    private static final String TAG = "PatchLabAIDJ";
    private static final int MAX_EVENTS = 18;

    private static final AtomicInteger generatedCount = new AtomicInteger(0);
    private static final AtomicInteger playedCount = new AtomicInteger(0);
    private static final AtomicInteger cancelledCount = new AtomicInteger(0);
    private static final AtomicInteger cacheHitCount = new AtomicInteger(0);
    private static final AtomicInteger errorCount = new AtomicInteger(0);
    private static final AtomicInteger brainCallsCount = new AtomicInteger(0);
    private static final AtomicInteger brainFallbackCount = new AtomicInteger(0);
    private static final AtomicInteger repetitionsBlockedCount = new AtomicInteger(0);
    private static final AtomicInteger metadataEventsCount = new AtomicInteger(0);
    private static final AtomicInteger prefetchHitsCount = new AtomicInteger(0);

    private static final AtomicLong lastTtsLatencyMs = new AtomicLong(0L);
    private static final AtomicLong lastBrainLatencyMs = new AtomicLong(0L);
    private static final AtomicLong lastAudioBytes = new AtomicLong(0L);

    private static volatile String lastBrainProvider = "N/A";
    private static volatile String lastError = "";
    private static volatile String lastScriptPreview = "";
    private static volatile String lastRepetitionReason = "";

    private static final LinkedList<String> eventLog = new LinkedList<>();

    private DjDiagnostics() {}

    public static void logEvent(String msg) {
        if (msg == null || msg.isEmpty()) return;
        String clean = DjSecurity.redactText(msg);
        String ts;
        try {
            ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        } catch (Throwable t) {
            ts = "--:--:--";
        }
        String entry = "[" + ts + "] " + clean;
        synchronized (eventLog) {
            eventLog.addFirst(entry);
            while (eventLog.size() > MAX_EVENTS) {
                eventLog.removeLast();
            }
        }
        try {
            Log.i(TAG, clean);
        } catch (Throwable ignored) {}
    }

    public static List<String> getRecentEvents(int max) {
        synchronized (eventLog) {
            int n = Math.min(Math.max(1, max), eventLog.size());
            return new ArrayList<>(eventLog.subList(0, n));
        }
    }

    public static String getRecentEventsText(int max) {
        List<String> list = getRecentEvents(max);
        if (list.isEmpty()) return DjI18n.t("Sin eventos todavía. Reproduce una canción.", "No events yet. Play a track.");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(list.get(i));
        }
        return sb.toString();
    }

    public static void recordMetadataEvent(String trackSummary) {
        metadataEventsCount.incrementAndGet();
        logEvent(DjI18n.t("Pista: ", "Track: ") + trackSummary);
    }

    public static void recordPrefetchHit() {
        prefetchHitsCount.incrementAndGet();
    }

    public static void recordBrainCall(String provider, long latencyMs, boolean ok, boolean wasFallback) {
        brainCallsCount.incrementAndGet();
        if (wasFallback) brainFallbackCount.incrementAndGet();
        lastBrainProvider = provider != null ? provider : "unknown";
        lastBrainLatencyMs.set(latencyMs);
        if (!ok) errorCount.incrementAndGet();
    }

    public static void recordRepetitionBlocked(String reason) {
        repetitionsBlockedCount.incrementAndGet();
        lastRepetitionReason = reason != null ? reason : "similar";
    }

    public static void recordGenerated(long latencyMs, int bytes, String scriptPreview) {
        generatedCount.incrementAndGet();
        lastTtsLatencyMs.set(latencyMs);
        lastAudioBytes.set(bytes);
        lastScriptPreview = scriptPreview != null
                ? scriptPreview.substring(0, Math.min(scriptPreview.length(), 90))
                : "";
    }

    public static void recordPlayed() { playedCount.incrementAndGet(); }
    public static void recordCancelled() { cancelledCount.incrementAndGet(); }
    public static void recordCacheHit() { cacheHitCount.incrementAndGet(); }

    public static void recordError(String message) {
        errorCount.incrementAndGet();
        lastError = DjSecurity.redactText(message != null ? message : "Error");
        logEvent("Error: " + lastError);
    }

    public static int getGeneratedCount() { return generatedCount.get(); }
    public static int getPlayedCount() { return playedCount.get(); }
    public static int getCancelledCount() { return cancelledCount.get(); }
    public static int getCacheHitCount() { return cacheHitCount.get(); }
    public static int getErrorCount() { return errorCount.get(); }
    public static int getBrainCallsCount() { return brainCallsCount.get(); }
    public static int getBrainFallbackCount() { return brainFallbackCount.get(); }
    public static int getRepetitionsBlockedCount() { return repetitionsBlockedCount.get(); }
    public static int getMetadataEventsCount() { return metadataEventsCount.get(); }
    public static int getPrefetchHitsCount() { return prefetchHitsCount.get(); }
    public static long getLastTtsLatencyMs() { return lastTtsLatencyMs.get(); }
    public static long getLastBrainLatencyMs() { return lastBrainLatencyMs.get(); }
    public static long getLastAudioBytes() { return lastAudioBytes.get(); }
    public static String getLastError() { return lastError.isEmpty() ? DjI18n.t("Ninguno", "None") : lastError; }
    public static String getLastScriptPreview() { return lastScriptPreview; }

    public static String buildSummary(
            DjStateMachine sm,
            DjAudioMixer mixer,
            DjCacheManager cache,
            PlaybackQueueController queue,
            ListeningProfileEngine profile,
            DjMemoryEngine memory
    ) {
        StringBuilder sb = new StringBuilder();
        LlmProviderConfig brainCfg = DjSettings.getBrainPrimaryConfig();
        sb.append("PatchLab AI DJ ").append(MODULE_VERSION).append("\n");
        sb.append(DjI18n.t("Estado: ", "Status: ")).append(sm != null ? sm.getState().name() : "N/A")
                .append(" · ").append(DjSettings.isEnabled() ? DjI18n.t("ACTIVO", "ACTIVE") : DjI18n.t("DESACTIVADO", "DISABLED")).append("\n");
        sb.append(DjI18n.t("Motor A (Cerebro): ", "Engine A (Brain): ")).append(brainCfg.name).append(" / ").append(brainCfg.modelId).append("\n");
        sb.append(DjI18n.t("Motor B (Voz): ", "Engine B (Voice): ")).append(DjPersonalityEngine.getProfileSummary()).append("\n");
        sb.append(DjI18n.t("Frecuencia: ", "Frequency: ")).append(DjSettings.getFrequency().label())
                .append(DjI18n.t(" · Pistas detectadas: ", " · Tracks detected: ")).append(getMetadataEventsCount()).append("\n");
        sb.append(DjI18n.t("Audio enlazado: ", "Linked audio: ")).append(mixer != null ? mixer.getActiveTrackCount() : 0)
                .append(" · Duck: ").append(DjSettings.getMusicDuckPercent()).append("%")
                .append(" · Cross-fade: ").append(DjSettings.isSmoothTrackFadesEnabled() ? "ON" : "OFF")
                .append(" · ").append(DjSettings.getInterventionStyle().name()).append("\n");
        sb.append(DjI18n.t("Cerebro: ", "Brain: ")).append(getBrainCallsCount()).append(DjI18n.t(" llamadas (", " calls ("))
                .append(getLastBrainLatencyMs()).append(" ms) · ").append(DjI18n.t("Voz: ", "Voice: ")).append(getPlayedCount())
                .append(DjI18n.t(" reproducidas (prefetch: ", " played (prefetch: ")).append(getPrefetchHitsCount()).append(")\n");
        sb.append(DjI18n.t("Último error: ", "Last error: ")).append(getLastError());
        return sb.toString();
    }

    public static String buildSummary(DjStateMachine sm, DjAudioMixer mixer, DjCacheManager cache) {
        return buildSummary(sm, mixer, cache, null, null, null);
    }
}
