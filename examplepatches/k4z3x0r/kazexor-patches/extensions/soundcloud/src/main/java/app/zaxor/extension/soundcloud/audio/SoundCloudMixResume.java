// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudMixResume.java
// Java / Android API 26+ / Auto-save & resume playback position for long DJ mixes, live sets & podcasts

package app.zaxor.extension.soundcloud.audio;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudMixResume {

    public static final class SavedMix {
        public final String urn;
        public final String title;
        public final long positionMs;
        public final long durationMs;

        public SavedMix(String urn, String title, long positionMs, long durationMs) {
            this.urn = urn;
            this.title = title;
            this.positionMs = positionMs;
            this.durationMs = durationMs;
        }
    }

    private static final int MAX_ENTRIES = 60;
    private static final long SAVE_INTERVAL_MS = 5_000L;
    private static final long MIN_SAVE_POS_MS = 10_000L;
    private static final Object LOCK = new Object();

    private static final LinkedHashMap<String, SavedMix> CACHE = new LinkedHashMap<>(32, 0.75f, true);
    private static final LinkedHashMap<String, String> META_TITLES = new LinkedHashMap<>(32, 0.75f, true);
    private static boolean loaded;
    private static String pendingResumeUrn;
    private static long pendingResumePosMs;
    private static long lastSaveWallMs;
    private static volatile Handler mainHandler;

    private SoundCloudMixResume() {
    }

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    /** Pure-JVM eligibility helper (unit-tested). */
    public static boolean shouldSavePosition(long positionMs, long durationMs, int minMinutes) {
        if (minMinutes <= 0) minMinutes = 15;
        long thresholdMs = minMinutes * 60_000L;
        if (durationMs < thresholdMs) return false;
        if (positionMs < MIN_SAVE_POS_MS) return false;
        return positionMs < (long) (durationMs * 0.96);
    }

    public static boolean isCompleted(long positionMs, long durationMs) {
        return durationMs > 0L && positionMs >= (long) (durationMs * 0.96);
    }

    public static void onTrackMetadata(String urn, String title, String artist) {
        if (urn == null || urn.isEmpty()) return;
        String cleanTitle = SoundCloudBookmarks.sanitizeText(title, 64);
        String cleanArtist = SoundCloudBookmarks.sanitizeText(artist, 40);
        if (cleanTitle.isEmpty()) return;
        String label = cleanArtist.isEmpty() ? cleanTitle : (cleanTitle + " — " + cleanArtist);
        synchronized (LOCK) {
            META_TITLES.put(urn, label);
            while (META_TITLES.size() > MAX_ENTRIES) {
                Iterator<String> it = META_TITLES.keySet().iterator();
                if (it.hasNext()) { it.next(); it.remove(); } else break;
            }
            SavedMix cur = CACHE.get(urn);
            if (cur != null && !label.equals(cur.title)) {
                CACHE.put(urn, new SavedMix(urn, label, cur.positionMs, cur.durationMs));
                persistLocked();
            }
        }
    }

    public static void onNewTrack(String urn) {
        if (urn == null || urn.isEmpty() || !SoundCloudSettings.isActive("mix_resume_position")) {
            return;
        }
        long savedPos;
        synchronized (LOCK) {
            ensureLoadedLocked();
            SavedMix v = CACHE.get(urn);
            savedPos = v != null ? v.positionMs : 0L;
            if (savedPos >= MIN_SAVE_POS_MS) {
                pendingResumeUrn = urn;
                pendingResumePosMs = savedPos;
            } else {
                pendingResumeUrn = null;
                pendingResumePosMs = 0L;
            }
        }
        if (savedPos >= MIN_SAVE_POS_MS) {
            final String targetUrn = urn;
            final long seekTarget = savedPos;
            try {
                mainHandler().postDelayed(() -> {
                    synchronized (LOCK) {
                        if (!targetUrn.equals(pendingResumeUrn)) return;
                        pendingResumeUrn = null;
                        pendingResumePosMs = 0L;
                    }
                    if (SoundCloudSettings.isActive("mix_resume_position")) {
                        SoundCloudPlaybackSpeed.seekTo(seekTarget);
                        SoundCloudLogger.info("MixResume: resumed " + targetUrn + " at " + (seekTarget / 1000L) + "s");
                    }
                }, 550L);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onProgress(String urn, long positionMs, long durationMs) {
        if (urn == null || urn.isEmpty() || !SoundCloudSettings.isActive("mix_resume_position")) {
            return;
        }
        int minMin = SoundCloudSettings.getMixResumeMinMinutes();
        if (durationMs < minMin * 60_000L) return;

        long now = SystemClock.elapsedRealtime();
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (urn.equals(pendingResumeUrn)) {
                if (positionMs > MIN_SAVE_POS_MS) {
                    pendingResumeUrn = null;
                    pendingResumePosMs = 0L;
                } else {
                    return; // Wait until pending seek completes so we don't overwrite saved pos with 0s.
                }
            }
            if (isCompleted(positionMs, durationMs)) {
                if (CACHE.remove(urn) != null) {
                    persistLocked();
                }
                return;
            }
            if (!shouldSavePosition(positionMs, durationMs, minMin)) {
                return;
            }
            if ((now - lastSaveWallMs) < SAVE_INTERVAL_MS) {
                return;
            }
            lastSaveWallMs = now;
            SavedMix prev = CACHE.get(urn);
            String title = META_TITLES.get(urn);
            if (title == null || title.isEmpty()) {
                title = (prev != null && prev.title != null && !prev.title.isEmpty()) ? prev.title : urn;
            }
            CACHE.put(urn, new SavedMix(urn, title, positionMs, durationMs));
            while (CACHE.size() > MAX_ENTRIES) {
                Iterator<String> it = CACHE.keySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                } else {
                    break;
                }
            }
            persistLocked();
        }
    }

    public static int getSavedMixCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return CACHE.size();
        }
    }

    public static List<SavedMix> listSavedMixes() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            List<SavedMix> out = new ArrayList<>(CACHE.values());
            java.util.Collections.reverse(out);
            return out;
        }
    }

    public static boolean remove(String urn) {
        if (urn == null || urn.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked();
            boolean removed = CACHE.remove(urn) != null;
            if (removed) persistLocked();
            return removed;
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            CACHE.clear();
            META_TITLES.clear();
            loaded = true;
            pendingResumeUrn = null;
            pendingResumePosMs = 0L;
            SoundCloudSettings.putString(SoundCloudSettings.KEY_MIX_RESUME_STORE, "{}");
        }
    }

    private static void ensureLoadedLocked() {
        if (loaded) return;
        loaded = true;
        CACHE.clear();
        String raw = SoundCloudSettings.getString(SoundCloudSettings.KEY_MIX_RESUME_STORE, "");
        if (raw == null || raw.isEmpty()) return;
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                Object val = obj.opt(k);
                if (val instanceof JSONObject) {
                    JSONObject entry = (JSONObject) val;
                    long pos = entry.optLong("p", 0L);
                    long dur = entry.optLong("d", 0L);
                    String title = SoundCloudBookmarks.sanitizeText(entry.optString("t", k), 64);
                    if (pos >= MIN_SAVE_POS_MS) {
                        CACHE.put(k, new SavedMix(k, title.isEmpty() ? k : title, pos, Math.max(0L, dur)));
                    }
                } else {
                    long pos = obj.optLong(k, 0L);
                    if (pos >= MIN_SAVE_POS_MS) {
                        CACHE.put(k, new SavedMix(k, k, pos, 0L));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void persistLocked() {
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, SavedMix> e : CACHE.entrySet()) {
                SavedMix m = e.getValue();
                JSONObject entry = new JSONObject();
                entry.put("p", m.positionMs);
                entry.put("d", m.durationMs);
                entry.put("t", m.title);
                obj.put(e.getKey(), entry);
            }
            SoundCloudSettings.putString(SoundCloudSettings.KEY_MIX_RESUME_STORE, obj.toString());
        } catch (Throwable ignored) {
        }
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            CACHE.clear();
            META_TITLES.clear();
            loaded = false;
            pendingResumeUrn = null;
            pendingResumePosMs = 0L;
            lastSaveWallMs = 0L;
        }
    }
}
