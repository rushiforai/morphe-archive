// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudWaveVController.java
// Java / Android API 26+ / Wave V Runtime Engine: Sleep Timer Cosine Fade-Out, Metered Artwork Guard,
// Local Queue Snapshot JSON Exporter, WCAG AAA High-Contrast Waveform Palette & Bluetooth Reconnect Guard

package app.zaxor.extension.soundcloud;

import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class SoundCloudWaveVController {

    // Okabe-Ito color-blind safe WCAG AAA waveform palette (Amber #E69F00 + Cyan #56B4E9 on dark #0B0F14)
    public static final int HC_WAVEFORM_PLAYED_ARGB = 0xFFE69F00;
    public static final int HC_WAVEFORM_REFLECTION_ARGB = 0xFF56B4E9;
    public static final int HC_WAVEFORM_BG_REFERENCE_ARGB = 0xFF0B0F14;

    public static final long BT_SUPPRESSION_WINDOW_MS = 4_500L;
    public static final String KEY_SAVED_QUEUE_SNAPSHOT_JSON = "sc_wavev_queue_snapshot_json";
    private static final int MAX_QUEUE_SNAPSHOT_ITEMS = 250;

    private static final AtomicBoolean BT_GUARD_REGISTERED = new AtomicBoolean(false);
    private static final List<TrackSnapshot> LIVE_QUEUE_SNAPSHOTS = new ArrayList<>();
    private static volatile long lastBtConnectElapsedMs;
    private static volatile boolean wasPlayingBeforeBtConnect;
    private static volatile int btSuppressCount;

    private SoundCloudWaveVController() {
    }

    // ---- 1. Sleep Timer Smooth Cosine Fade-Out ----

    /**
     * Computes raised-cosine gain in [0.0f, 1.0f] over the final {@code fadeDurationMs} of a sleep timer.
     * Returns 1.0f immediately when feature is OFF or outside the fade window.
     */
    public static float computeCosineFadeGain(long remainingMs, long fadeDurationMs) {
        if (!SoundCloudSettings.isActive("sc_sleep_timer_fadeout")) {
            return 1.0f;
        }
        if (fadeDurationMs <= 0L || remainingMs >= fadeDurationMs) {
            return 1.0f;
        }
        if (remainingMs <= 0L) {
            return 0.0f;
        }
        double ratio = (double) remainingMs / (double) fadeDurationMs;
        // Raised cosine: smooth S-curve from 1.0 -> 0.0 with zero derivative discontinuities at endpoints
        double gain = 0.5 * (1.0 - Math.cos(Math.PI * ratio));
        return (float) Math.max(0.0, Math.min(1.0, gain));
    }

    // ---- 2. Metered Cellular Artwork & Waveform Guard ----

    public static boolean isActiveNetworkMetered(Context ctx) {
        if (ctx == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Downscales heavy SoundCloud CDN artwork variants (-original / -t500x500 -> -large) when metered & ON.
     * Leaves URL untouched when OFF or on unmetered Wi-Fi.
     */
    public static String rewriteArtworkUrlForNetwork(String url, boolean isMetered) {
        if (url == null || url.isEmpty() || !isMetered) {
            return url;
        }
        if (!SoundCloudSettings.isActive("sc_metered_artwork_guard")) {
            return url;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.contains("sndcdn.com/")) {
            return url;
        }
        if (url.contains("-t500x500.")) {
            return url.replace("-t500x500.", "-large.");
        }
        if (url.contains("-original.")) {
            return url.replace("-original.", "-large.");
        }
        return url;
    }

    public static boolean shouldDeferWaveformPrefetch(boolean isMetered) {
        return isMetered && SoundCloudSettings.isActive("sc_metered_artwork_guard");
    }

    /** Context-aware live bridge used by artwork/request hooks and cover-art loaders. */
    public static String rewriteArtworkUrlLive(String url) {
        if (url == null || url.isEmpty()) return url;
        if (!SoundCloudSettings.isActive("sc_metered_artwork_guard")) return url;
        return rewriteArtworkUrlForNetwork(url, isActiveNetworkMetered(SoundCloudSettings.getAppContext()));
    }

    /** Context-aware live bridge used by waveform prefetch hooks. */
    public static boolean shouldDeferWaveformPrefetchLive() {
        if (!SoundCloudSettings.isActive("sc_metered_artwork_guard")) return false;
        return shouldDeferWaveformPrefetch(isActiveNetworkMetered(SoundCloudSettings.getAppContext()));
    }

    /** Returns true when a background waveform CDN prefetch request should be deferred on metered networks. */
    public static boolean shouldDeferRequestUrl(String url, boolean isMetered) {
        if (url == null || url.isEmpty() || !shouldDeferWaveformPrefetch(isMetered)) {
            return false;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.contains("wave.sndcdn.com/") || lower.contains("/waveforms/");
    }

    // ---- 3. Local Queue & Track Metadata JSON Exporter ----

    public static final class TrackSnapshot {
        public final String urn;
        public final String title;
        public final String artist;
        public final long durationMs;

        public TrackSnapshot(String urn, String title, String artist, long durationMs) {
            this.urn = urn != null ? urn.trim() : "";
            this.title = title != null ? title.trim() : "";
            this.artist = artist != null ? artist.trim() : "";
            this.durationMs = Math.max(0L, durationMs);
        }
    }

    public static String exportQueueSnapshotJson(List<TrackSnapshot> tracks, long exportedAtMs) {
        if (!SoundCloudSettings.isActive("sc_local_queue_snapshot")) {
            return "";
        }
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-sc-queue-v1");
            root.put("exportedAtMs", Math.max(0L, exportedAtMs));
            JSONArray arr = new JSONArray();
            if (tracks != null) {
                int count = 0;
                for (TrackSnapshot t : tracks) {
                    if (t == null || count >= MAX_QUEUE_SNAPSHOT_ITEMS) break;
                    JSONObject item = new JSONObject();
                    item.put("urn", t.urn);
                    item.put("title", t.title);
                    item.put("artist", t.artist);
                    item.put("durationMs", t.durationMs);
                    arr.put(item);
                    count++;
                }
            }
            root.put("count", arr.length());
            root.put("tracks", arr);
            return root.toString(2);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static List<TrackSnapshot> parseQueueSnapshotJson(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        List<TrackSnapshot> out = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-sc-queue-v1".equals(root.optString("schema", ""))) return Collections.emptyList();
            JSONArray arr = root.optJSONArray("tracks");
            if (arr == null) return Collections.emptyList();
            int limit = Math.min(arr.length(), MAX_QUEUE_SNAPSHOT_ITEMS);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String urn = o.optString("urn", "");
                String title = o.optString("title", "");
                if (urn.isEmpty() && title.isEmpty()) continue;
                out.add(new TrackSnapshot(urn, title, o.optString("artist", ""), o.optLong("durationMs", 0L)));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** Records an observed playing/queued track into the live local queue ring buffer. */
    public static void recordTrackInLiveQueue(String urn, String title, String artist, long durationMs) {
        String cleanUrn = urn != null ? urn.trim() : "";
        String cleanTitle = title != null ? title.trim() : "";
        if (cleanUrn.isEmpty() && cleanTitle.isEmpty()) return;
        TrackSnapshot snap = new TrackSnapshot(cleanUrn, cleanTitle, artist, durationMs);
        synchronized (LIVE_QUEUE_SNAPSHOTS) {
            for (int i = LIVE_QUEUE_SNAPSHOTS.size() - 1; i >= 0; i--) {
                TrackSnapshot existing = LIVE_QUEUE_SNAPSHOTS.get(i);
                boolean sameUrn = !cleanUrn.isEmpty() && cleanUrn.equals(existing.urn);
                boolean sameTitle = cleanUrn.isEmpty() && cleanTitle.equals(existing.title)
                        && snap.artist.equals(existing.artist);
                if (sameUrn || sameTitle) {
                    LIVE_QUEUE_SNAPSHOTS.remove(i);
                }
            }
            LIVE_QUEUE_SNAPSHOTS.add(0, snap);
            while (LIVE_QUEUE_SNAPSHOTS.size() > MAX_QUEUE_SNAPSHOT_ITEMS) {
                LIVE_QUEUE_SNAPSHOTS.remove(LIVE_QUEUE_SNAPSHOTS.size() - 1);
            }
        }
    }

    /** Replaces the live queue buffer with a freshly observed queue snapshot (e.g. from QueueExport). */
    public static void syncLiveQueue(List<TrackSnapshot> tracks) {
        if (tracks == null || tracks.isEmpty()) return;
        synchronized (LIVE_QUEUE_SNAPSHOTS) {
            LIVE_QUEUE_SNAPSHOTS.clear();
            int limit = Math.min(tracks.size(), MAX_QUEUE_SNAPSHOT_ITEMS);
            for (int i = 0; i < limit; i++) {
                TrackSnapshot t = tracks.get(i);
                if (t != null && (!t.urn.isEmpty() || !t.title.isEmpty())) {
                    LIVE_QUEUE_SNAPSHOTS.add(t);
                }
            }
        }
    }

    public static List<TrackSnapshot> getLiveQueueSnapshots() {
        synchronized (LIVE_QUEUE_SNAPSHOTS) {
            return new ArrayList<>(LIVE_QUEUE_SNAPSHOTS);
        }
    }

    /** Exports and persists a queue snapshot JSON locally in SoundCloudSettings. */
    public static String saveQueueSnapshot(List<TrackSnapshot> tracks, long exportedAtMs) {
        String json = exportQueueSnapshotJson(tracks, exportedAtMs);
        if (json.isEmpty()) return "";
        SoundCloudSettings.putString(KEY_SAVED_QUEUE_SNAPSHOT_JSON, json);
        return json;
    }

    public static String getSavedQueueSnapshotJson() {
        return SoundCloudSettings.getString(KEY_SAVED_QUEUE_SNAPSHOT_JSON, "");
    }

    public static List<TrackSnapshot> loadSavedQueueSnapshot() {
        if (!SoundCloudSettings.isActive("sc_local_queue_snapshot")) {
            return Collections.emptyList();
        }
        return parseQueueSnapshotJson(getSavedQueueSnapshotJson());
    }

    /** Validates, persists, and restores a queue snapshot JSON string; returns track count or -1 on invalid JSON / OFF. */
    public static int restoreQueueSnapshotFromJson(String json) {
        if (!SoundCloudSettings.isActive("sc_local_queue_snapshot")) {
            return -1;
        }
        List<TrackSnapshot> parsed = parseQueueSnapshotJson(json);
        if (parsed.isEmpty()) {
            return -1;
        }
        String normalized = exportQueueSnapshotJson(parsed, System.currentTimeMillis());
        if (normalized.isEmpty()) return -1;
        SoundCloudSettings.putString(KEY_SAVED_QUEUE_SNAPSHOT_JSON, normalized);
        syncLiveQueue(parsed);
        return parsed.size();
    }

    public static String getQueueSnapshotSummary() {
        if (!SoundCloudSettings.isActive("sc_local_queue_snapshot")) {
            return SoundCloudI18n.t("Off", "Tắt");
        }
        int saved = loadSavedQueueSnapshot().size();
        int live = getLiveQueueSnapshots().size();
        if (saved > 0) {
            return SoundCloudI18n.t(saved + " saved · " + live + " live", saved + " đã lưu · " + live + " đang phát");
        }
        return live > 0
                ? SoundCloudI18n.t(live + " tracks ready", live + " bài sẵn sàng")
                : SoundCloudI18n.t("Backup / Restore JSON", "Sao lưu / Khôi phục JSON");
    }

    // ---- 4. High-Contrast Accessibility Waveform Palette (Okabe-Ito WCAG AAA) ----

    public static boolean isHighContrastWaveformActive() {
        return SoundCloudSettings.isActive("sc_high_contrast_waveform");
    }

    public static int resolvePlayedWaveformColor(int defaultAccent) {
        return isHighContrastWaveformActive() ? HC_WAVEFORM_PLAYED_ARGB : defaultAccent;
    }

    public static int resolveReflectionWaveformColor(int defaultReflection) {
        return isHighContrastWaveformActive() ? HC_WAVEFORM_REFLECTION_ARGB : defaultReflection;
    }

    public static double computeContrastRatio(int fgArgb, int bgArgb) {
        double l1 = relativeLuminance(fgArgb);
        double l2 = relativeLuminance(bgArgb);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearize(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearize(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearize((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    // ---- 5. Bluetooth Reconnect Auto-Play Suppression Guard ----

    public static boolean shouldSuppressAutoResumePlay(long eventElapsedMs, long btConnectedElapsedMs, boolean wasPlayingBeforeConnect) {
        if (!SoundCloudSettings.isActive("sc_bt_auto_resume_guard")) {
            return false;
        }
        if (wasPlayingBeforeConnect || btConnectedElapsedMs <= 0L) {
            return false;
        }
        long delta = eventElapsedMs - btConnectedElapsedMs;
        return delta >= 0L && delta <= BT_SUPPRESSION_WINDOW_MS;
    }

    public static void registerBluetoothGuard(Context ctx) {
        if (ctx == null || !BT_GUARD_REGISTERED.compareAndSet(false, true)) return;
        try {
            Context app = ctx.getApplicationContext();
            if (app == null) app = ctx;
            final AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            final Handler mainHandler = new Handler(Looper.getMainLooper());
            am.registerAudioDeviceCallback(new AudioDeviceCallback() {
                @Override
                public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                    if (addedDevices == null) return;
                    boolean btAdded = false;
                    for (AudioDeviceInfo d : addedDevices) {
                        if (d == null || !d.isSink()) continue;
                        int type = d.getType();
                        if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                                || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                                || type == 23 /* TYPE_HEARING_AID */
                                || type == 26 /* TYPE_BLE_HEADSET */
                                || type == 27 /* TYPE_BLE_SPEAKER */) {
                            btAdded = true;
                            break;
                        }
                    }
                    if (!btAdded) return;
                    final boolean playingBefore = am.isMusicActive();
                    final long connectedAt = SystemClock.elapsedRealtime();
                    wasPlayingBeforeBtConnect = playingBefore;
                    lastBtConnectElapsedMs = connectedAt;
                    if (!playingBefore && SoundCloudSettings.isActive("sc_bt_auto_resume_guard")) {
                        // Guard delayed AVRCP PLAY bursts (~300ms-1500ms after A2DP connect)
                        mainHandler.postDelayed(() -> suppressIfSpuriousBtStart(am, connectedAt, false), 600L);
                        mainHandler.postDelayed(() -> suppressIfSpuriousBtStart(am, connectedAt, false), 1600L);
                    }
                }
            }, mainHandler);
        } catch (Throwable t) {
            SoundCloudLogger.warn("BT auto-resume guard registration skipped", t);
        }
    }

    private static void suppressIfSpuriousBtStart(AudioManager am, long connectedAt, boolean wasPlayingBefore) {
        if (am == null || !am.isMusicActive()) return;
        if (!shouldSuppressAutoResumePlay(SystemClock.elapsedRealtime(), connectedAt, wasPlayingBefore)) return;
        try {
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            btSuppressCount++;
            SoundCloudLogger.info("BT auto-resume guard suppressed spurious reconnect play (#" + btSuppressCount + ")");
        } catch (Throwable ignored) {
        }
    }

    public static int getBtSuppressCount() {
        return btSuppressCount;
    }

    public static void resetForTesting() {
        lastBtConnectElapsedMs = 0L;
        wasPlayingBeforeBtConnect = false;
        btSuppressCount = 0;
        synchronized (LIVE_QUEUE_SNAPSHOTS) {
            LIVE_QUEUE_SNAPSHOTS.clear();
        }
    }
}
