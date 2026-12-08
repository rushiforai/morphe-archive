// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudAudioStudio.java
// Java / Android API 26+ / 10-band EQ (14 presets), Preamp, Bass, Reverb, Loudness, Balance, Mono, Stereo Width & Safe Ceiling
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import androidx.media3.common.audio.AudioProcessor;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.dsp.EffectParams;
import app.zaxor.extension.soundcloud.dsp.SoftEffects;

@SuppressWarnings("unused")
public final class SoundCloudAudioStudio {

    public static final class EqPreset {
        public final String id;
        public final String nameEn;
        public final String nameVi;
        public final float[] bands;

        EqPreset(String id, String nameEn, String nameVi, float[] bands) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameVi = nameVi;
            this.bands = bands;
        }
    }

    private static final float[] BASS_DB_BY_LEVEL = {0f, 3.5f, 6.5f, 9.5f};

    public static final Map<String, EqPreset> PRESETS;

    static {
        Map<String, EqPreset> map = new LinkedHashMap<>();
        putPreset(map, "flat", "Flat (Studio)", "Phẳng (Mặc định)",
                new float[]{0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f});
        putPreset(map, "bass_boost", "Bass Boost", "Tăng Bass sâu",
                new float[]{6.5f, 5.5f, 4.0f, 2.0f, 0.5f, 0f, 0f, 0.5f, 1.0f, 1.5f});
        putPreset(map, "vocal", "Vocal Clarity", "Nổi giọng hát",
                new float[]{-2.0f, -1.5f, -0.5f, 1.5f, 3.5f, 4.5f, 4.0f, 2.5f, 1.0f, 0f});
        putPreset(map, "podcast", "Podcast / Speech", "Podcast / Giọng nói rõ",
                new float[]{-4.5f, -3.5f, -1.5f, 2.0f, 4.0f, 4.5f, 3.5f, 1.5f, -1.0f, -2.5f});
        putPreset(map, "headphone_ref", "Harman Reference", "Chuẩn Tai nghe Harman",
                new float[]{2.5f, 2.0f, 1.0f, -0.5f, 0f, 0.5f, 1.5f, 2.0f, 1.0f, 0.5f});
        putPreset(map, "rock", "Rock", "Nhạc Rock",
                new float[]{4.5f, 3.5f, 2.0f, 0.5f, -1.0f, -0.5f, 1.5f, 3.0f, 4.0f, 4.5f});
        putPreset(map, "edm", "Electronic / EDM", "Nhạc Điện tử / EDM",
                new float[]{6.0f, 5.0f, 2.5f, 0f, -1.5f, 0.5f, 2.0f, 3.5f, 5.0f, 5.5f});
        putPreset(map, "hiphop", "Hip-Hop / Trap", "Hip-Hop / Trap",
                new float[]{6.0f, 5.0f, 3.0f, 1.5f, -1.0f, -1.0f, 1.0f, 2.0f, 3.0f, 3.5f});
        putPreset(map, "lofi", "Lo-Fi Warm", "Lo-Fi ấm áp",
                new float[]{3.0f, 3.5f, 2.5f, 1.5f, 0.5f, -0.5f, -1.5f, -3.0f, -4.5f, -6.0f});
        putPreset(map, "jazz", "Jazz", "Nhạc Jazz",
                new float[]{3.0f, 2.5f, 1.5f, 2.0f, -1.0f, -1.0f, 0f, 1.5f, 2.5f, 3.0f});
        putPreset(map, "acoustic", "Acoustic", "Acoustic mộc",
                new float[]{2.5f, 2.0f, 1.5f, 1.0f, 1.5f, 1.0f, 2.0f, 3.0f, 3.5f, 2.5f});
        putPreset(map, "pop", "Pop", "Nhạc Pop",
                new float[]{-1.0f, 1.5f, 3.0f, 3.5f, 2.0f, 0f, -1.0f, -0.5f, 1.5f, 2.5f});
        putPreset(map, "late_night", "Late Night", "Nghe đêm khuya",
                new float[]{3.5f, 3.0f, 1.5f, 0.5f, 0f, 0.5f, 1.0f, 0f, -1.5f, -2.5f});
        putPreset(map, "treble", "Treble Sparkle", "Tăng Treble sáng",
                new float[]{-1.0f, -0.5f, 0f, 0f, 0.5f, 1.5f, 3.0f, 4.5f, 6.0f, 6.5f});
        PRESETS = Collections.unmodifiableMap(map);
    }

    private static void putPreset(Map<String, EqPreset> map, String id, String en, String vi, float[] bands) {
        map.put(id, new EqPreset(id, en, vi, bands));
    }

    private static volatile EffectParams current = EffectParams.NONE;
    private static final List<WeakReference<ZaxorAudioProcessor>> PROCESSORS = new ArrayList<>();

    private SoundCloudAudioStudio() {
    }

    /** Injection point in DefaultAudioSink$DefaultAudioProcessorChain.<init>. */
    public static AudioProcessor[] withProcessor(AudioProcessor[] chain) {
        try {
            // Always attach our zero-overhead pass-through ZaxorAudioProcessor so live EQ toggles
            // and SilenceSkipper take effect immediately without restarting the app.
            publish();
            AudioProcessor[] extended = new AudioProcessor[chain.length + 1];
            extended[0] = new ZaxorAudioProcessor();
            System.arraycopy(chain, 0, extended, 1, chain.length);
            return extended;
        } catch (Throwable t) {
            SoundCloudLogger.error("AudioStudio: failed to attach software EQ processor", t);
            return chain;
        }
    }

    static EffectParams currentParams() {
        return current;
    }

    static void register(ZaxorAudioProcessor processor) {
        synchronized (PROCESSORS) {
            PROCESSORS.add(new WeakReference<>(processor));
        }
    }

    public static void onNewTrack() {
        synchronized (PROCESSORS) {
            for (Iterator<WeakReference<ZaxorAudioProcessor>> it = PROCESSORS.iterator(); it.hasNext(); ) {
                ZaxorAudioProcessor p = it.next().get();
                if (p == null) it.remove();
                else p.onNewTrack();
            }
        }
    }

    public static void applyPreset(String presetId) {
        EqPreset preset = PRESETS.get(presetId);
        if (preset == null) return;
        SoundCloudSettings.setEqPreset(preset.id);
        SoundCloudSettings.setEqBands(preset.bands);
        SoundCloudSettings.setEqEnabled(!"flat".equals(preset.id));
        publish();
    }

    public static EffectParams buildParamsFromSettings() {
        if (!SoundCloudSettings.isActive("software_equalizer")) {
            return EffectParams.NONE;
        }
        float[] bands = SoundCloudSettings.isEqEnabled() ? SoundCloudSettings.getEqBands() : new float[EffectParams.BANDS];
        float preampDb = SoundCloudSettings.getPreampDb();
        int bassLvl = SoundCloudSettings.getBassLevel();
        float bassDb = BASS_DB_BY_LEVEL[Math.max(0, Math.min(3, bassLvl))];
        int reverbLvl = SoundCloudSettings.getReverbLevel();
        boolean loudness = SoundCloudSettings.isLoudnessNormEnabled();
        float balance = SoundCloudSettings.getStereoBalancePercent() / 100f;
        boolean mono = SoundCloudSettings.isMonoDownmixEnabled();
        float width = SoundCloudSettings.getStereoWidthPercent() / 100f;
        float ceilingDb = SoundCloudSettings.getSafeCeilingDb();
        return new EffectParams(bands, preampDb, bassDb, reverbLvl, loudness, balance, mono, width, ceilingDb);
    }

    public static void publish() {
        try {
            EffectParams next = buildParamsFromSettings();
            current = next;
            synchronized (PROCESSORS) {
                for (Iterator<WeakReference<ZaxorAudioProcessor>> it = PROCESSORS.iterator(); it.hasNext(); ) {
                    ZaxorAudioProcessor p = it.next().get();
                    if (p == null) it.remove();
                    else p.setParams(next);
                }
            }
        } catch (Throwable t) {
            SoundCloudLogger.error("AudioStudio: failed to publish params", t);
        }
    }

    /** Non-sensitive DSP diagnostics string for Zaxor Diagnostics panel. */
    public static String getTelemetrySummary() {
        synchronized (PROCESSORS) {
            for (int i = PROCESSORS.size() - 1; i >= 0; i--) {
                ZaxorAudioProcessor p = PROCESSORS.get(i).get();
                if (p == null) continue;
                SoftEffects fx = p.getEffects();
                if (fx.getSampleRate() > 0) {
                    String enc = fx.getEncoding() == SoftEffects.ENCODING_PCM_FLOAT ? "Float32" : "PCM16";
                    return String.format(Locale.ROOT, "%d Hz · %dch %s · Limiter %.2fx",
                            fx.getSampleRate(), fx.getChannels(), enc, fx.getLimiterGain());
                }
            }
        }
        return SoundCloudI18n.t("Idle (waiting for playback)", "Đang chờ phát nhạc");
    }
}
