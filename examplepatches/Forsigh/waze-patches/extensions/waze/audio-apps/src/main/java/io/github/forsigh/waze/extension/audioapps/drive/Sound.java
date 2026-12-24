package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.ToneGenerator;
import android.util.Log;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Sounds of the mod, and the music-lowering choice per alert type.
 *
 * <p>Waze lowers the music for every prompt it plays. With "lower the music by alert type" on, each
 * type (navigation, cameras, police, hazards, traffic, other) has its own switch: a type switched off
 * plays over the music at full volume. Waze's prompts are recognised by the type Waze attaches to each
 * sound file ({@link #onPrompt}); its focus request is skipped for a type that must not duck
 * ({@link #skipFocus}).
 *
 * <p>The mod's own beeps are synthesized PCM played via {@link AudioTrack} with
 * {@link AudioAttributes#USAGE_ASSISTANCE_NAVIGATION_GUIDANCE}, matching Waze's own ExoPlayer so they
 * route over car Bluetooth A2DP, Android Auto, headsets and speaker even when the phone is on vibrate.
 */
public final class Sound {
    public static final String NAV = "nav";
    public static final String CAMERA = "camera";
    public static final String POLICE = "police";
    public static final String HAZARD = "hazard";
    public static final String TRAFFIC = "traffic";
    public static final String OTHER = "other";
    static final String[] CATEGORIES = {NAV, CAMERA, POLICE, HAZARD, TRAFFIC, OTHER};
    static final int SAMPLE_RATE = 24000;

    private static final ExecutorService SOUND_EXEC = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ForsighSound");
            t.setDaemon(true);
            return t;
        }
    });

    private static ToneGenerator tone;
    private static int toneStream = -1;
    private static volatile String lastPrompt = NAV;
    private static volatile long lastPromptAt;
    private static final Set<String> SEEN = new HashSet<>();

    private Sound() {
    }

    /** True when sounds of {@code category} lower the music (stock behaviour, or the driver's switch). */
    static boolean ducks(String category) {
        return !DriveConfig.on(DriveConfig.DUCK) || DriveConfig.on(DriveConfig.DUCK_PREFIX + category);
    }

    /**
     * Whether the mod's own tone dips the music. Camera beeps only when the driver chose per-type
     * ducking with cameras on (as before the guidance stream): with ducking off they play over it.
     */
    static boolean toneDucks(String category) {
        if (CAMERA.equals(category)) {
            return DriveConfig.on(DriveConfig.DUCK) && DriveConfig.on(DriveConfig.DUCK_PREFIX + category);
        }
        return ducks(category);
    }

    /** Focus kept across a series of beeps (one a second over the limit): the music dips once. */
    private static AudioFocusRequest heldFocus;
    private static java.util.concurrent.ScheduledFuture<?> focusRelease;
    private static final long FOCUS_HOLD_MS = 1500;
    private static final java.util.concurrent.ScheduledExecutorService FOCUS_EXEC =
            java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "ForsighToneFocus");
                t.setDaemon(true);
                return t;
            });

    private static synchronized void holdFocus(AudioManager am, AudioAttributes attrs) {
        if (focusRelease != null) {
            focusRelease.cancel(false);
            focusRelease = null;
        }
        if (heldFocus != null) return;
        heldFocus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .build();
        am.requestAudioFocus(heldFocus);
    }

    private static synchronized void releaseFocusLater(final AudioManager am) {
        if (heldFocus == null) return;
        if (focusRelease != null) focusRelease.cancel(false);
        focusRelease = FOCUS_EXEC.schedule(() -> {
            synchronized (Sound.class) {
                if (heldFocus != null) {
                    try {
                        am.abandonAudioFocusRequest(heldFocus);
                    } catch (Throwable ignored) {
                    }
                    heldFocus = null;
                }
                focusRelease = null;
            }
        }, FOCUS_HOLD_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /** Legacy fallback generator on the media stream (kept for compatibility). Main thread. */
    public static ToneGenerator generator() {
        int stream = toneStream(io.github.forsigh.waze.extension.audioapps.radars.RadarApi.carActive());
        if (tone == null || toneStream != stream) {
            if (tone != null) tone.release();
            tone = new ToneGenerator(stream, 90);
            toneStream = stream;
        }
        return tone;
    }

    /** Always use media stream so alerts stay audible over Bluetooth and vibrate mode. Pure. */
    static int toneStream(boolean car) {
        return AudioManager.STREAM_MUSIC;
    }

    /**
     * Synthesizes a 16-bit mono PCM alert tone with a fade-in/out envelope and light 2nd harmonic
     * so beeps cut cleanly through cabin/road noise without clicks. Pure.
     */
    static short[] synthesizeTone(int toneType, int durationMs, int sampleRate) {
        int sr = Math.max(8000, sampleRate);
        int clamped = Math.max(80, Math.min(600, durationMs));
        if (toneType == ToneGenerator.TONE_PROP_BEEP2) {
            int n1 = sr * 110 / 1000;
            int gap = sr * 55 / 1000;
            int n2 = sr * 130 / 1000;
            short[] out = new short[n1 + gap + n2];
            writeWave(out, 0, n1, 1050.0, sr, 0.85);
            writeWave(out, n1 + gap, n2, 1400.0, sr, 0.85);
            return out;
        }
        if (toneType == ToneGenerator.TONE_PROP_BEEP) {
            int n = sr * 180 / 1000;
            short[] out = new short[n];
            writeWave(out, 0, n, 988.0, sr, 0.85);
            return out;
        }
        if (toneType == ToneGenerator.TONE_PROP_ACK) {
            int n1 = sr * 75 / 1000;
            int n2 = sr * 95 / 1000;
            short[] out = new short[n1 + n2];
            writeWave(out, 0, n1, 784.0, sr, 0.80);
            writeWave(out, n1, n2, 1047.0, sr, 0.85);
            return out;
        }
        int n = sr * clamped / 1000;
        short[] out = new short[n];
        writeWave(out, 0, n, 1000.0, sr, 0.85);
        return out;
    }

    private static void writeWave(short[] out, int offset, int length, double freqHz, int sr, double amp) {
        int fade = Math.max(1, Math.min(length / 4, sr * 8 / 1000));
        for (int i = 0; i < length; i++) {
            double env = 1.0;
            if (i < fade) env = i / (double) fade;
            else if (i >= length - fade) env = (length - 1 - i) / (double) fade;
            double t = i / (double) sr;
            double sample = (Math.sin(2.0 * Math.PI * freqHz * t)
                    + 0.15 * Math.sin(4.0 * Math.PI * freqHz * t)) / 1.15;
            double scaled = Math.max(-1.0, Math.min(1.0, sample * amp * env));
            out[offset + i] = (short) Math.round(scaled * 32767.0);
        }
    }

    /** Honors Waze's "Play sound on phone speaker" toggle when not in a call or on Android Auto. */
    private static boolean routeToSpeaker(AudioManager am, boolean carActive) {
        if (carActive || am == null || am.getMode() != AudioManager.MODE_NORMAL) return false;
        try {
            Object cfg = Class.forName("com.waze.config.ConfigValues")
                    .getField("CONFIG_VALUE_SOUND_ROUTE_TO_SPEAKER_ANDROID").get(null);
            if (cfg == null) return false;
            try {
                Object val = cfg.getClass().getMethod("b").invoke(cfg);
                if (val instanceof Boolean) return (Boolean) val;
            } catch (NoSuchMethodException ignored) {
            }
            Object val = cfg.getClass().getMethod("c").invoke(cfg);
            return val instanceof Boolean && (Boolean) val;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Plays a guidance-routed PCM tone asynchronously (safe over Bluetooth A2DP & Android Auto). */
    public static void tone(final String category, final int toneType, final int ms) {
        final Context context = Drive.app();
        if (context == null) return;
        final boolean duck = toneDucks(category);
        final boolean car = io.github.forsigh.waze.extension.audioapps.radars.RadarApi.carActive();
        final short[] pcm = synthesizeTone(toneType, ms, SAMPLE_RATE);
        try {
            SOUND_EXEC.execute(new Runnable() {
                @Override
                public void run() {
                    playPcm(context, pcm, duck, car);
                }
            });
        } catch (Throwable t) {
            Log.w(Drive.TAG, "tone queue: " + t);
        }
    }

    private static void playPcm(Context context, short[] pcm, boolean duck, boolean car) {
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        boolean focused = false;
        AudioTrack track = null;
        try {
            if (duck && am != null) {
                holdFocus(am, attrs);
                focused = true;
            }
            AudioFormat fmt = new AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build();
            track = new AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(fmt)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.length * 2)
                    .build();
            if (track.getState() == AudioTrack.STATE_UNINITIALIZED) {
                Log.w(Drive.TAG, "tone track uninitialized");
                return;
            }
            if (routeToSpeaker(am, car)) {
                for (AudioDeviceInfo dev : am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
                    if (dev.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                        track.setPreferredDevice(dev);
                        break;
                    }
                }
            }
            int written = track.write(pcm, 0, pcm.length);
            if (written > 0 && track.getState() == AudioTrack.STATE_INITIALIZED) {
                track.play();
                long waitMs = (pcm.length * 1000L / SAMPLE_RATE) + 60L;
                Thread.sleep(waitMs);
                track.stop();
            }
        } catch (Throwable t) {
            Log.w(Drive.TAG, "tone play: " + t);
            Drive.log("tone play failed: " + t.getClass().getSimpleName());
        } finally {
            if (track != null) {
                try {
                    track.release();
                } catch (Throwable ignored) {
                }
            }
            if (focused) releaseFocusLater(am);
        }
    }

    /**
     * Hook, first thing in Waze's {@code PlayFileJNI(fileName, long, long, boolean, soundStatsType)}
     * (its whole parameter range): remembers what kind of prompt is about to play. Never throws.
     */
    public static void onPrompt(String file, long a, long b, boolean z, String statsType) {
        try {
            String category = categoryOf(statsType, file);
            lastPrompt = category;
            lastPromptAt = android.os.SystemClock.elapsedRealtime();
            String key = (statsType == null ? "" : statsType) + "";
            synchronized (SEEN) {
                if (SEEN.size() < 200 && SEEN.add(key)) {
                    Drive.log("prompt type '" + key + "' -> " + category);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hook, first thing in Waze's audio-focus request: true to skip it (the prompt plays over the music
     * at full volume). Only for a prompt type the driver switched off. Never throws.
     */
    public static boolean skipFocus() {
        try {
            if (!DriveConfig.on(DriveConfig.DUCK)) return false;
            long age = android.os.SystemClock.elapsedRealtime() - lastPromptAt;
            String category = age <= 4000 ? lastPrompt : NAV; // a spoken street name: navigation
            return !DriveConfig.on(DriveConfig.DUCK_PREFIX + category);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The category of a Waze prompt, from its stats type, else its file name. */
    static String categoryOf(String statsType, String file) {
        String s = ((statsType == null ? "" : statsType) + " " + (file == null ? "" : file)).toUpperCase(Locale.ROOT);
        if (s.contains("POLICE") || s.contains("COP")) return POLICE;
        if (s.contains("CAMERA") || s.contains("SPEED_CAM") || s.contains("ENFORCEMENT") || s.contains("RED_LIGHT")
                || s.contains("SPEEDCAM") || s.contains("RADAR")) return CAMERA;
        if (s.contains("JAM") || s.contains("TRAFFIC")) return TRAFFIC;
        if (s.contains("HAZARD") || s.contains("ACCIDENT") || s.contains("CONSTRUCTION") || s.contains("WEATHER")
                || s.contains("CLOSED") || s.contains("CLOSURE") || s.contains("OBJECT") || s.contains("POTHOLE")
                || s.contains("ANIMAL") || s.contains("DANGER") || s.contains("SPEED_LIMIT")) return HAZARD;
        if (s.contains("NAV") || s.contains("TURN") || s.contains("EXIT") || s.contains("ROUNDABOUT")
                || s.contains("INSTRUCTION") || s.contains("ARRIV") || s.contains("DESTINATION") || s.contains("KEEP")
                || s.contains("CONTINUE") || s.contains("ENTER") || s.contains("LEFT") || s.contains("RIGHT")
                || s.contains("METER") || s.contains("MILE") || s.contains("FEET") || s.contains("THEN")
                || s.contains("STRAIGHT") || s.contains("GUIDANCE")) return NAV;
        return OTHER;
    }
}
