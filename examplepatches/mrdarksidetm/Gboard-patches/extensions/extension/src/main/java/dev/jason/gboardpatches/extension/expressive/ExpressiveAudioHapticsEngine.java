package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.SoundPool;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Synthesizes Expressive key sounds (WAV + SoundPool), JS synth tones, and haptic waveforms. */
public final class ExpressiveAudioHapticsEngine {
    private static final String TAG = "ExpressiveAudio";
    private static final int SAMPLE_RATE = 44_100;
    private static final int SOUND_VERSION = 1;
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor();

    private static final Map<ExpressiveConfig.KeySoundStyle, int[]> LOADED_IDS =
            new EnumMap<>(ExpressiveConfig.KeySoundStyle.class);
    private static SoundPool soundPool;
    private static int customSoundId = -1;
    private static String customSoundLoadedPath = "";
    private static ExpressiveConfig.KeySoundStyle loadingStyle;

    private ExpressiveAudioHapticsEngine() {
    }

    public static void onKeyDown(Context context, ExpressiveConfig.Snapshot snap,
            boolean isSpecialKey) {
        if (context == null || snap == null || !snap.enabled) return;
        if (snap.soundStyle != ExpressiveConfig.KeySoundStyle.SYSTEM) {
            playKeySound(context, snap, isSpecialKey);
        }
        if (snap.hapticProfile != ExpressiveConfig.HapticProfile.SYSTEM
                && snap.hapticProfile != ExpressiveConfig.HapticProfile.NONE) {
            playHaptic(context, snap.hapticProfile, snap.hapticStrengthPercent, isSpecialKey);
        }
    }

    public static void playKeySound(Context context, ExpressiveConfig.Snapshot snap,
            boolean isSpecialKey) {
        if (snap.soundVolumePercent <= 0) return;
        float volume = snap.soundVolumePercent / 100f;
        SoundPool pool = ensureSoundPool();
        if (snap.soundStyle == ExpressiveConfig.KeySoundStyle.CUSTOM) {
            String path = snap.customSoundPath;
            if (path != null && !path.isEmpty()) {
                File f = new File(path);
                if (f.isFile()) {
                    if (!path.equals(customSoundLoadedPath) || customSoundId <= 0) {
                        customSoundLoadedPath = path;
                        customSoundId = pool.load(f.getAbsolutePath(), 1);
                    }
                    if (customSoundId > 0) {
                        pool.play(customSoundId, volume, volume, 1, 0, isSpecialKey ? 0.88f : 1f);
                    }
                }
            }
            return;
        }
        if (!snap.soundStyle.isSynthesized()) return;
        int[] ids = LOADED_IDS.get(snap.soundStyle);
        if (ids == null) {
            prepareSoundStyleAsync(context.getApplicationContext(), snap.soundStyle);
            return;
        }
        int id = isSpecialKey ? ids[1] : ids[0];
        if (id > 0) {
            pool.play(id, volume, volume, 1, 0, 1f);
        }
    }

    public static void playSynthTone(double hz, int durationMs, String wave, float volume) {
        final double clampedHz = Math.max(40.0, Math.min(4000.0, hz));
        final int clampedMs = Math.max(20, Math.min(800, durationMs));
        final float vol = Math.max(0.05f, Math.min(1f, volume));
        final String mode = wave == null ? "sine" : wave.toLowerCase();
        IO_EXEC.execute(() -> {
            try {
                int count = (SAMPLE_RATE * clampedMs) / 1000;
                short[] pcm = new short[count];
                for (int i = 0; i < count; i++) {
                    double t = i / (double) SAMPLE_RATE;
                    double phase = (t * clampedHz) % 1.0;
                    double s;
                    if ("square".equals(mode)) s = phase < 0.5 ? 1.0 : -1.0;
                    else if ("triangle".equals(mode)) s = 1.0 - 4.0 * Math.abs(phase - 0.5);
                    else if ("saw".equals(mode)) s = 2.0 * phase - 1.0;
                    else s = Math.sin(2.0 * Math.PI * phase);
                    double env = Math.min(1.0, t / 0.006) * Math.exp(-t / (clampedMs / 1000.0 * 0.45));
                    pcm[i] = (short) (s * env * vol * 24000.0);
                }
                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(SAMPLE_RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(pcm.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep(clampedMs + 30L);
                track.release();
            } catch (Throwable ignored) {
            }
        });
    }

    public static void playHaptic(Context context, ExpressiveConfig.HapticProfile profile,
            int strengthPercent, boolean isSpecialKey) {
        if (profile == ExpressiveConfig.HapticProfile.NONE || strengthPercent <= 0) return;
        Vibrator vibrator = resolveVibrator(context);
        if (vibrator == null || !vibrator.hasVibrator()) return;
        int amp = Math.max(15, Math.min(255, Math.round(255 * (strengthPercent / 100f))));
        if (isSpecialKey) amp = Math.min(255, Math.round(amp * 1.15f));
        try {
            if (profile == ExpressiveConfig.HapticProfile.BOUNCE) {
                long[] timings = new long[]{0L, 10L, 18L, 8L};
                int[] amps = new int[]{0, amp, 0, Math.max(10, amp / 2)};
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1));
            } else if (profile == ExpressiveConfig.HapticProfile.THOCK) {
                vibrator.vibrate(VibrationEffect.createOneShot(18L, amp));
            } else if (profile == ExpressiveConfig.HapticProfile.CRISP) {
                if (Build.VERSION.SDK_INT >= 29 && strengthPercent >= 65) {
                    vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
                } else {
                    vibrator.vibrate(VibrationEffect.createOneShot(9L, amp));
                }
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(7L, Math.max(10, amp / 2)));
            }
        } catch (Throwable ignored) {
        }
    }

    private static Vibrator resolveVibrator(Context context) {
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager vm = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vm != null ? vm.getDefaultVibrator() : null;
        }
        @SuppressWarnings("deprecation")
        Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        return v;
    }

    private static synchronized SoundPool ensureSoundPool() {
        if (soundPool == null) {
            soundPool = new SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .build();
        }
        return soundPool;
    }

    private static void prepareSoundStyleAsync(Context context, ExpressiveConfig.KeySoundStyle style) {
        if (loadingStyle == style) return;
        loadingStyle = style;
        IO_EXEC.execute(() -> {
            try {
                File dir = new File(context.getCacheDir(), "expressive_key_sounds");
                if (!dir.exists()) dir.mkdirs();
                File normalFile = new File(dir, style.id.toLowerCase() + "_n_v" + SOUND_VERSION + ".wav");
                File specialFile = new File(dir, style.id.toLowerCase() + "_s_v" + SOUND_VERSION + ".wav");
                if (!normalFile.isFile() || normalFile.length() < 64) {
                    writeBytes(normalFile, encodeWav(synthesize(style, false)));
                }
                if (!specialFile.isFile() || specialFile.length() < 64) {
                    writeBytes(specialFile, encodeWav(synthesize(style, true)));
                }
                SoundPool pool = ensureSoundPool();
                int nId = pool.load(normalFile.getAbsolutePath(), 1);
                int sId = pool.load(specialFile.getAbsolutePath(), 1);
                LOADED_IDS.put(style, new int[]{nId, sId});
            } catch (Throwable t) {
                Log.w(TAG, "Failed to prepare sound style " + style, t);
            } finally {
                loadingStyle = null;
            }
        });
    }

    static float[] synthesize(ExpressiveConfig.KeySoundStyle style, boolean special) {
        float pitch = special ? 0.8f : 1.0f;
        float baseMs;
        switch (style) {
            case SOFT: baseMs = 45f; break;
            case BUBBLE: baseMs = 70f; break;
            case WOOD: baseMs = 90f; break;
            case MECHANICAL: baseMs = 70f; break;
            case GLASS: baseMs = 160f; break;
            default: baseMs = 40f; break;
        }
        int n = Math.max(64, Math.round(SAMPLE_RATE * baseMs * (special ? 1.2f : 1f) / 1000f));
        float[] out = new float[n];
        Random rnd = new Random(7L + style.ordinal());
        float lp = 0f;
        float lp2 = 0f;
        double phase = 0.0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) SAMPLE_RATE;
            float v = 0f;
            if (style == ExpressiveConfig.KeySoundStyle.SOFT) {
                double f = (170.0 + 230.0 * Math.exp(-t / 0.006)) * pitch;
                phase += 2.0 * Math.PI * f / SAMPLE_RATE;
                float noise = rnd.nextFloat() * 2f - 1f;
                lp += 0.18f * (noise - lp);
                v = (float) (0.75 * Math.sin(phase) * Math.exp(-t / 0.011)
                        + 0.5 * lp * Math.exp(-t / 0.003));
            } else if (style == ExpressiveConfig.KeySoundStyle.BUBBLE) {
                double f = (380.0 + 900.0 * (1.0 - Math.exp(-t / 0.018))) * pitch;
                phase += 2.0 * Math.PI * f / SAMPLE_RATE;
                double env = Math.min(1.0, t / 0.003) * Math.exp(-t / 0.02);
                v = (float) (Math.sin(phase) * env);
            } else if (style == ExpressiveConfig.KeySoundStyle.WOOD) {
                double f = 620.0 * pitch;
                double a = Math.sin(2.0 * Math.PI * f * t) * Math.exp(-t / 0.022);
                double b = 0.45 * Math.sin(2.0 * Math.PI * f * 2.76 * t) * Math.exp(-t / 0.007);
                double c = 0.20 * Math.sin(2.0 * Math.PI * f * 5.4 * t) * Math.exp(-t / 0.003);
                v = (float) ((a + b + c) * Math.min(1.0, t / 0.0008));
            } else if (style == ExpressiveConfig.KeySoundStyle.MECHANICAL) {
                float noise = rnd.nextFloat() * 2f - 1f;
                lp += 0.5f * (noise - lp);
                lp2 += 0.08f * (noise - lp2);
                double click = (lp - lp2) * Math.exp(-t / 0.0018);
                double t2 = t - 0.014;
                double thock = t2 < 0.0 ? 0.0
                        : (0.7 * Math.sin(2.0 * Math.PI * 210.0 * pitch * t2) + 0.35 * lp2)
                        * Math.exp(-t2 / 0.012);
                v = (float) (1.3 * click + thock);
            } else if (style == ExpressiveConfig.KeySoundStyle.GLASS) {
                double f = 1568.0 * pitch;
                double env = Math.min(1.0, t / 0.002);
                v = (float) ((Math.sin(2.0 * Math.PI * f * t) * Math.exp(-t / 0.05)
                        + 0.35 * Math.sin(2.0 * Math.PI * f * 2.0 * t) * Math.exp(-t / 0.025)
                        + 0.2 * Math.sin(2.0 * Math.PI * f * 2.98 * t) * Math.exp(-t / 0.012)) * env);
            }
            out[i] = v;
        }
        int fade = Math.min(n, (SAMPLE_RATE * 4) / 1000);
        for (int i = 0; i < fade; i++) {
            out[n - 1 - i] *= i / (float) fade;
        }
        float peak = 1e-6f;
        for (float s : out) peak = Math.max(peak, Math.abs(s));
        float gain = (style == ExpressiveConfig.KeySoundStyle.GLASS ? 0.55f : 0.85f) / peak;
        for (int i = 0; i < out.length; i++) out[i] *= gain;
        return out;
    }

    private static byte[] encodeWav(float[] samples) {
        int dataLen = samples.length * 2;
        ByteBuffer b = ByteBuffer.allocate(44 + dataLen).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes(StandardCharsets.US_ASCII));
        b.putInt(36 + dataLen);
        b.put("WAVE".getBytes(StandardCharsets.US_ASCII));
        b.put("fmt ".getBytes(StandardCharsets.US_ASCII));
        b.putInt(16);
        b.putShort((short) 1);
        b.putShort((short) 1);
        b.putInt(SAMPLE_RATE);
        b.putInt(SAMPLE_RATE * 2);
        b.putShort((short) 2);
        b.putShort((short) 16);
        b.put("data".getBytes(StandardCharsets.US_ASCII));
        b.putInt(dataLen);
        for (float s : samples) {
            float clamped = Math.max(-1f, Math.min(1f, s));
            b.putShort((short) Math.round(clamped * 32767f));
        }
        return b.array();
    }

    private static void writeBytes(File file, byte[] bytes) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(bytes);
        }
    }
}
