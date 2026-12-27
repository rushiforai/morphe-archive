package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.PatchStrings;

/**
 * Persistent storage for global, per-track audio profiles, EQ presets, and live DSP snapshot.
 * A-B Loop settings are strictly per-track and are never persisted into the global profile.
 */
public final class AudioProfileStore {

    private static final String PREFS_NAME = "morphe_advanced_audio_v1";
    private static final String KEY_GLOBAL_PROFILE = "global_profile";
    private static final String KEY_TRACK_PROFILES = "track_profiles";
    private static final String KEY_PRESETS = "eq_presets";
    private static final String KEY_PRESETS_INIT = "presets_initialized";
    private static final String KEY_PRESETS_V2_MIGRATED = "presets_v2_migrated";
    private static final int MAX_TRACK_PROFILES = 500;

    public static final class EqPreset {
        public final String id;
        public final String name;
        public final float[] bandsDb;
        public final float preampDb;
        public final float bassBoostDb;
        public final boolean compressorEnabled;
        public final float compThresholdDb;
        public final float compRatio;
        public final float compMakeupDb;
        public final boolean limiterEnabled;
        public final float limiterCeilingDb;

        public EqPreset(
                String id,
                String name,
                float[] bandsDb,
                float preampDb,
                float bassBoostDb,
                boolean compressorEnabled,
                float compThresholdDb,
                float compRatio,
                float compMakeupDb,
                boolean limiterEnabled,
                float limiterCeilingDb
        ) {
            this.id = id;
            this.name = name;
            this.bandsDb = new float[AudioSettingsSnapshot.NUM_BANDS];
            if (bandsDb != null) {
                System.arraycopy(bandsDb, 0, this.bandsDb, 0,
                        Math.min(AudioSettingsSnapshot.NUM_BANDS, bandsDb.length));
            }
            this.preampDb = preampDb;
            this.bassBoostDb = bassBoostDb;
            this.compressorEnabled = compressorEnabled;
            this.compThresholdDb = compThresholdDb;
            this.compRatio = compRatio;
            this.compMakeupDb = compMakeupDb;
            this.limiterEnabled = limiterEnabled;
            this.limiterCeilingDb = limiterCeilingDb;
        }

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", id);
                o.put("name", name);
                JSONArray arr = new JSONArray();
                for (float v : bandsDb) arr.put(v);
                o.put("bandsDb", arr);
                o.put("preampDb", preampDb);
                o.put("bassBoostDb", bassBoostDb);
                o.put("compressorEnabled", compressorEnabled);
                o.put("compThresholdDb", compThresholdDb);
                o.put("compRatio", compRatio);
                o.put("compMakeupDb", compMakeupDb);
                o.put("limiterEnabled", limiterEnabled);
                o.put("limiterCeilingDb", limiterCeilingDb);
            } catch (Throwable ignored) {
            }
            return o;
        }

        public static EqPreset fromJson(JSONObject o) {
            if (o == null) return null;
            String id = !o.isNull("id") ? o.optString("id", "") : "";
            String name = !o.isNull("name") ? o.optString("name", "") : "";
            if (id.isEmpty() || name.isEmpty()) return null;
            float[] bands = new float[AudioSettingsSnapshot.NUM_BANDS];
            JSONArray arr = o.optJSONArray("bandsDb");
            if (arr != null) {
                for (int i = 0; i < Math.min(bands.length, arr.length()); i++) {
                    if (!arr.isNull(i)) {
                        bands[i] = (float) arr.optDouble(i, 0.0);
                    }
                }
            }
            return new EqPreset(
                    id,
                    name,
                    bands,
                    (float) o.optDouble("preampDb", 0.0),
                    (float) o.optDouble("bassBoostDb", 0.0),
                    o.optBoolean("compressorEnabled", false),
                    (float) o.optDouble("compThresholdDb", -18.0),
                    (float) o.optDouble("compRatio", 3.0),
                    (float) o.optDouble("compMakeupDb", 0.0),
                    o.optBoolean("limiterEnabled", true),
                    (float) o.optDouble("limiterCeilingDb", -0.3)
            );
        }
    }

    private static final Object LOCK = new Object();
    private static SharedPreferences prefs;
    private static boolean initialized;

    private static AudioSettingsSnapshot globalProfile = AudioSettingsSnapshot.defaults();
    private static final LinkedHashMap<String, AudioSettingsSnapshot> trackProfiles =
            new LinkedHashMap<>(32, 0.75f, true);
    private static final List<EqPreset> presets = new ArrayList<>();

    private static volatile AudioSettingsSnapshot activeSettings = AudioSettingsSnapshot.defaults();
    private static volatile boolean abBypass;
    private static String currentTrackUrn;
    private static String currentTrackLabel;
    private static String currentTrackTitle;

    private AudioProfileStore() {
    }

    public static String getPresetDisplayName(Context context, EqPreset preset) {
        if (preset == null) return "";
        String id = preset.id;
        if ("flat".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_flat", "Flat");
        if ("bass_boost".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_bass_boost", "Bass Boost");
        if ("deep_sub".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_deep_sub", "Deep Sub");
        if ("vocal".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_vocal", "Vocal Clarity");
        if ("edm".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_edm", "Electronic");
        if ("hiphop".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_hiphop", "Hip-Hop");
        if ("rock".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_rock", "Rock");
        if ("pop".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_pop", "Pop");
        if ("jazz".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_jazz", "Jazz");
        if ("acoustic".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_acoustic", "Acoustic");
        if ("lofi".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_lofi", "Lo-Fi Warm");
        if ("late_night".equals(id)) return PatchStrings.get(context, "morphe_audio_preset_late_night", "Late Night");
        return preset.name;
    }

    public static void init(Context context) {
        if (context == null) return;
        PatchStrings.init(context);
        synchronized (LOCK) {
            if (initialized && prefs != null) return;
            prefs = context.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            loadAllLocked();
            activeSettings = globalProfile;
            initialized = true;
        }
    }

    private static void ensureLoadedLocked() {
        if (initialized) return;
        Context ctx = PlaybackBridge.getAppContext();
        if (ctx != null) {
            prefs = ctx.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            loadAllLocked();
        } else {
            seedBuiltInPresetsLocked();
        }
        activeSettings = globalProfile;
        initialized = true;
    }

    private static void loadAllLocked() {
        if (prefs == null) return;

        String globalRaw = prefs.getString(KEY_GLOBAL_PROFILE, null);
        if (globalRaw != null && !globalRaw.isEmpty()) {
            try {
                // Never load A-B Loop into the global profile.
                globalProfile = AudioSettingsSnapshot.fromJson(new JSONObject(globalRaw), false);
            } catch (Throwable ignored) {
                globalProfile = AudioSettingsSnapshot.defaults();
            }
        } else {
            globalProfile = AudioSettingsSnapshot.defaults();
        }

        trackProfiles.clear();
        String tracksRaw = prefs.getString(KEY_TRACK_PROFILES, null);
        if (tracksRaw != null && !tracksRaw.isEmpty()) {
            try {
                JSONObject mapObj = new JSONObject(tracksRaw);
                Iterator<String> keys = mapObj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    JSONObject item = mapObj.optJSONObject(k);
                    if (item != null) {
                        trackProfiles.put(k, AudioSettingsSnapshot.fromJson(item, true));
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        presets.clear();
        boolean seeded = prefs.getBoolean(KEY_PRESETS_INIT, false);
        String presetsRaw = prefs.getString(KEY_PRESETS, null);
        if (presetsRaw != null) {
            try {
                JSONArray arr = new JSONArray(presetsRaw);
                for (int i = 0; i < arr.length(); i++) {
                    EqPreset p = EqPreset.fromJson(arr.optJSONObject(i));
                    if (p != null) presets.add(p);
                }
            } catch (Throwable ignored) {
            }
        }
        if (!seeded) {
            seedBuiltInPresetsLocked();
            savePresetsLocked(true);
            prefs.edit().putBoolean(KEY_PRESETS_V2_MIGRATED, true).apply();
        } else if (!prefs.getBoolean(KEY_PRESETS_V2_MIGRATED, false)) {
            migratePresetsV2Locked();
            prefs.edit().putBoolean(KEY_PRESETS_V2_MIGRATED, true).apply();
        }
    }

    private static void seedBuiltInPresetsLocked() {
        presets.clear();
        presets.add(preset("bass_boost", "Bass Boost",
                new float[]{6.5f, 5.5f, 4.0f, 1.5f, 0f, 0f, 0f, 0.5f, 1.0f, 1.5f}, -1.5f, 4.0f));
        presets.add(preset("flat", "Flat",
                new float[]{0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f}, 0f, 0f));
        presets.add(preset("deep_sub", "Deep Sub",
                new float[]{8.0f, 6.0f, 2.5f, 0f, -1.0f, -0.5f, 0f, 1.0f, 2.0f, 2.0f}, -2.0f, 6.0f));
        presets.add(preset("vocal", "Vocal Clarity",
                new float[]{-2.5f, -1.5f, -0.5f, 1.5f, 3.5f, 4.5f, 4.0f, 2.5f, 1.0f, 0f}, 0f, 0f));
        presets.add(preset("edm", "Electronic",
                new float[]{6.0f, 4.5f, 2.0f, 0f, -1.5f, 0.5f, 2.0f, 3.5f, 5.0f, 5.5f}, -1.5f, 2.5f));
        presets.add(preset("hiphop", "Hip-Hop",
                new float[]{6.5f, 5.0f, 3.0f, 1.0f, -1.0f, -1.0f, 1.0f, 2.0f, 3.0f, 3.5f}, -1.5f, 3.0f));
        presets.add(preset("rock", "Rock",
                new float[]{4.5f, 3.5f, 2.0f, 0.5f, -1.0f, -0.5f, 1.5f, 3.0f, 4.0f, 4.5f}, -1.0f, 1.0f));
        presets.add(preset("pop", "Pop",
                new float[]{-1.0f, 1.5f, 3.0f, 3.5f, 2.0f, 0f, -1.0f, -0.5f, 1.5f, 2.5f}, -0.5f, 1.0f));
        presets.add(preset("jazz", "Jazz",
                new float[]{3.0f, 2.0f, 1.0f, 2.0f, -1.0f, -1.0f, 0f, 1.5f, 2.5f, 3.0f}, 0f, 0f));
        presets.add(preset("acoustic", "Acoustic",
                new float[]{2.5f, 2.0f, 1.5f, 1.0f, 1.5f, 1.0f, 2.0f, 3.0f, 3.5f, 2.5f}, 0f, 0f));
        presets.add(preset("lofi", "Lo-Fi Warm",
                new float[]{3.0f, 3.5f, 2.5f, 1.5f, 0.5f, -0.5f, -1.5f, -3.5f, -5.0f, -6.5f}, 0f, 1.5f));
        presets.add(preset("late_night", "Late Night",
                new float[]{3.5f, 2.5f, 1.0f, 0.5f, 0f, 0.5f, 1.0f, 0f, -1.5f, -2.5f}, 0f, 2.0f));
    }

    private static void migratePresetsV2Locked() {
        int flatIdx = -1;
        int bassIdx = -1;
        for (int i = 0; i < presets.size(); i++) {
            EqPreset p = presets.get(i);
            if ("flat".equals(p.id)) flatIdx = i;
            if ("bass_boost".equals(p.id)) bassIdx = i;
        }
        if (flatIdx == 0 && bassIdx == 1) {
            EqPreset f = presets.get(0);
            presets.set(0, presets.get(1));
            presets.set(1, f);
            savePresetsLocked(true);
        }
    }

    private static EqPreset preset(String id, String name, float[] bands, float preamp, float bass) {
        return new EqPreset(id, name, bands, preamp, bass, false, -18f, 3.0f, 0f, true, -0.3f);
    }

    public static AudioSettingsSnapshot getActiveSettings() {
        return activeSettings;
    }

    public static boolean isAbBypass() {
        return abBypass;
    }

    public static void setAbBypass(boolean bypass) {
        abBypass = bypass;
        PlaybackBridge.onActiveSettingsChanged(activeSettings, true);
    }

    public static boolean toggleAbBypass() {
        boolean next = !abBypass;
        setAbBypass(next);
        return next;
    }

    public static void updateLiveSettings(AudioSettingsSnapshot next, boolean speedOrPitchChanged) {
        if (next == null) return;
        synchronized (LOCK) {
            ensureLoadedLocked();
            activeSettings = next;
        }
        PlaybackBridge.onActiveSettingsChanged(next, speedOrPitchChanged);
    }

    public static AudioSettingsSnapshot onTrackChanged(String trackUrn) {
        AudioSettingsSnapshot prev = activeSettings;
        AudioSettingsSnapshot resolved;
        synchronized (LOCK) {
            ensureLoadedLocked();
            currentTrackUrn = trackUrn;
            if (trackUrn != null && trackProfiles.containsKey(trackUrn)) {
                resolved = trackProfiles.get(trackUrn);
            } else {
                // Global profile never contains A-B loop, so switching to a track without a saved
                // per-track profile automatically resets A-B loop points and state.
                resolved = globalProfile.withoutAbLoop();
            }
            if (resolved == null) resolved = AudioSettingsSnapshot.defaults();
            activeSettings = resolved;
        }
        boolean spChanged = Math.abs(prev.speed - resolved.speed) >= 0.0005f
                || Math.abs(prev.pitch - resolved.pitch) >= 0.0005f
                || Math.abs(resolved.speed - 1.0f) >= 0.0005f
                || Math.abs(resolved.pitch - 1.0f) >= 0.0005f;
        PlaybackBridge.onTrackSettingsChanged(resolved, spChanged);
        return resolved;
    }

    public static void setCurrentTrackLabel(String label) {
        synchronized (LOCK) {
            currentTrackLabel = label;
        }
    }

    public static void setCurrentTrackTitle(String title) {
        synchronized (LOCK) {
            currentTrackTitle = title;
        }
    }

    public static String getCurrentTrackUrn() {
        synchronized (LOCK) {
            return currentTrackUrn;
        }
    }

    public static String getCurrentTrackLabel() {
        synchronized (LOCK) {
            return currentTrackLabel;
        }
    }

    public static String getCurrentTrackTitle() {
        synchronized (LOCK) {
            return currentTrackTitle;
        }
    }

    public static boolean hasCurrentTrackProfile() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return currentTrackUrn != null && trackProfiles.containsKey(currentTrackUrn);
        }
    }

    public static boolean saveCurrentForTrack() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (currentTrackUrn == null || currentTrackUrn.isEmpty()) {
                return false;
            }
            if (trackProfiles.size() >= MAX_TRACK_PROFILES && !trackProfiles.containsKey(currentTrackUrn)) {
                Iterator<String> it = trackProfiles.keySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            trackProfiles.put(currentTrackUrn, activeSettings);
            saveTrackProfilesLocked();
            return true;
        }
    }

    public static boolean clearCurrentTrackProfile() {
        AudioSettingsSnapshot next;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (currentTrackUrn == null || !trackProfiles.containsKey(currentTrackUrn)) {
                return false;
            }
            trackProfiles.remove(currentTrackUrn);
            saveTrackProfilesLocked();
            next = globalProfile.withoutAbLoop();
            activeSettings = next;
        }
        PlaybackBridge.onActiveSettingsChanged(next, true);
        return true;
    }

    public static AudioSettingsSnapshot getProfileForTrackOrDefault(String trackUrn) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (trackUrn != null && trackProfiles.containsKey(trackUrn)) {
                AudioSettingsSnapshot s = trackProfiles.get(trackUrn);
                if (s != null) return s;
            }
            return globalProfile.withoutAbLoop();
        }
    }

    public static boolean hasProfileForTrack(String trackUrn) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return trackUrn != null && trackProfiles.containsKey(trackUrn);
        }
    }

    public static boolean saveProfileForTrack(String trackUrn, AudioSettingsSnapshot settings) {
        if (trackUrn == null || trackUrn.isEmpty() || settings == null) return false;
        boolean isCurrent;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (trackProfiles.size() >= MAX_TRACK_PROFILES && !trackProfiles.containsKey(trackUrn)) {
                Iterator<String> it = trackProfiles.keySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            trackProfiles.put(trackUrn, settings);
            saveTrackProfilesLocked();
            isCurrent = trackUrn.equals(currentTrackUrn);
            if (isCurrent) {
                activeSettings = settings;
            }
        }
        if (isCurrent) {
            PlaybackBridge.onActiveSettingsChanged(settings, true);
        }
        return true;
    }

    public static boolean clearProfileForTrack(String trackUrn) {
        if (trackUrn == null || trackUrn.isEmpty()) return false;
        boolean isCurrent;
        AudioSettingsSnapshot next;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (!trackProfiles.containsKey(trackUrn)) return false;
            trackProfiles.remove(trackUrn);
            saveTrackProfilesLocked();
            isCurrent = trackUrn.equals(currentTrackUrn);
            next = globalProfile.withoutAbLoop();
            if (isCurrent) activeSettings = next;
        }
        if (isCurrent) {
            PlaybackBridge.onActiveSettingsChanged(next, true);
        }
        return true;
    }

    public static void saveSettingsAsGlobal(AudioSettingsSnapshot settings) {
        if (settings == null) return;
        synchronized (LOCK) {
            ensureLoadedLocked();
            globalProfile = settings.withoutAbLoop();
            if (prefs != null) {
                prefs.edit().putString(KEY_GLOBAL_PROFILE, globalProfile.toJson(false).toString()).apply();
            }
        }
    }

    public static void saveCurrentAsGlobal() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            // Explicitly strip A-B Loop before persisting global profile.
            globalProfile = activeSettings.withoutAbLoop();
            if (prefs != null) {
                prefs.edit().putString(KEY_GLOBAL_PROFILE, globalProfile.toJson(false).toString()).apply();
            }
        }
    }

    public static AudioSettingsSnapshot resetAllToDefaults() {
        AudioSettingsSnapshot def = AudioSettingsSnapshot.defaults();
        synchronized (LOCK) {
            ensureLoadedLocked();
            globalProfile = def;
            activeSettings = def;
            abBypass = false;
            if (currentTrackUrn != null && trackProfiles.containsKey(currentTrackUrn)) {
                trackProfiles.remove(currentTrackUrn);
                saveTrackProfilesLocked();
            }
            if (prefs != null) {
                prefs.edit().putString(KEY_GLOBAL_PROFILE, def.toJson(false).toString()).apply();
            }
        }
        PlaybackBridge.onActiveSettingsChanged(def, true);
        return def;
    }

    public static List<EqPreset> getPresets() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return Collections.unmodifiableList(new ArrayList<>(presets));
        }
    }

    public static EqPreset findPresetById(String id) {
        if (id == null || id.isEmpty()) return null;
        synchronized (LOCK) {
            ensureLoadedLocked();
            for (EqPreset p : presets) {
                if (id.equals(p.id)) return p;
            }
            return null;
        }
    }

    public static EqPreset addPresetFromCurrent(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) return null;
        synchronized (LOCK) {
            ensureLoadedLocked();
            AudioSettingsSnapshot s = activeSettings;
            String id = "user_" + System.currentTimeMillis();
            EqPreset created = new EqPreset(
                    id,
                    trimmed,
                    s.eqBandsDb,
                    s.preampDb,
                    s.bassBoostDb,
                    s.compressorEnabled,
                    s.compThresholdDb,
                    s.compRatio,
                    s.compMakeupDb,
                    s.limiterEnabled,
                    s.limiterCeilingDb
            );
            presets.add(created);
            savePresetsLocked(true);
            AudioSettingsSnapshot.Builder b = s.toBuilder();
            b.selectedPresetId = id;
            activeSettings = b.build();
            return created;
        }
    }

    public static boolean deletePresetById(String id) {
        if (id == null || id.isEmpty()) return false;
        synchronized (LOCK) {
            ensureLoadedLocked();
            boolean removed = false;
            for (int i = 0; i < presets.size(); i++) {
                if (id.equals(presets.get(i).id)) {
                    presets.remove(i);
                    removed = true;
                    break;
                }
            }
            if (removed) {
                savePresetsLocked(true);
                if (id.equals(activeSettings.selectedPresetId)) {
                    AudioSettingsSnapshot.Builder b = activeSettings.toBuilder();
                    b.selectedPresetId = "";
                    activeSettings = b.build();
                }
            }
            return removed;
        }
    }

    public static AudioSettingsSnapshot applyPreset(EqPreset preset) {
        if (preset == null) return activeSettings;
        AudioSettingsSnapshot.Builder b = activeSettings.toBuilder();
        System.arraycopy(preset.bandsDb, 0, b.eqBandsDb, 0, AudioSettingsSnapshot.NUM_BANDS);
        b.preampDb = preset.preampDb;
        b.bassBoostDb = preset.bassBoostDb;
        b.compressorEnabled = preset.compressorEnabled;
        b.compThresholdDb = preset.compThresholdDb;
        b.compRatio = preset.compRatio;
        b.compMakeupDb = preset.compMakeupDb;
        b.limiterEnabled = preset.limiterEnabled;
        b.limiterCeilingDb = preset.limiterCeilingDb;
        b.selectedPresetId = preset.id;
        AudioSettingsSnapshot next = b.build();
        updateLiveSettings(next, false);
        return next;
    }

    private static void savePresetsLocked(boolean markInitialized) {
        if (prefs == null) return;
        JSONArray arr = new JSONArray();
        for (EqPreset p : presets) {
            arr.put(p.toJson());
        }
        SharedPreferences.Editor ed = prefs.edit().putString(KEY_PRESETS, arr.toString());
        if (markInitialized) ed.putBoolean(KEY_PRESETS_INIT, true);
        ed.apply();
    }

    private static void saveTrackProfilesLocked() {
        if (prefs == null) return;
        JSONObject obj = new JSONObject();
        try {
            for (Map.Entry<String, AudioSettingsSnapshot> e : trackProfiles.entrySet()) {
                obj.put(e.getKey(), e.getValue().toJson(true));
            }
        } catch (Throwable ignored) {
        }
        prefs.edit().putString(KEY_TRACK_PROFILES, obj.toString()).apply();
    }
}
