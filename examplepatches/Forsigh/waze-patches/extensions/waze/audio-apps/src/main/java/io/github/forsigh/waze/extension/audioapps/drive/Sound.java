package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.ToneGenerator;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sounds of the mod, and the music-lowering choice per alert type.
 *
 * <p>Waze lowers the music for every prompt it plays. With "lower the music by alert type" on, each
 * type (navigation, cameras, police, hazards, traffic, other) has its own switch: a type switched off
 * plays over the music at full volume. Waze's voice files carry no type, so a sound takes it from
 * what Waze presented just before asking for the voice (an alert or a road segment), else from its
 * stats type or prompt name, else it is route guidance ({@link #onSound}); the focus request is then
 * skipped for a type that must not duck ({@link #skipFocus}).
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
    /** Waze speaks an alert or road segment right after presenting it: this long at most. */
    private static final long ANNOUNCE_MS = 2000;
    private static String announced;   // the category presented, waiting for its voice
    private static long announcedAt;
    private static boolean inZone;
    private static final Map<String, String> ALERT_TYPES = recent(); // alert id -> Waze alert type
    private static final Map<String, String> VOICES = recent();      // phrase cache key -> category
    private static final Map<String, String> FILES = recent();       // sound file -> category
    private static volatile String playing = NAV;                    // the sound asking for focus
    private static final Pattern ITEM =
            Pattern.compile("^(?:File\\(filePath|Url\\(url)=(.*?), (soundStatsType|cacheKey)=(.*?), ");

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

    /** The camera volume choice ({@link DriveConfig#CAM_VOL}) in percent. Pure. */
    static int camPercent(int choice) {
        return 100 - 25 * Math.max(0, Math.min(3, choice));
    }

    /** One label per {@link DriveConfig#CAM_VOL} choice, in its order. */
    public static String[] camVolumeLabels() {
        String[] out = new String[4];
        for (int i = 0; i < out.length; i++) out[i] = camPercent(i) + "%";
        return out;
    }

    /** One camera beep at the chosen volume, for the settings screens. */
    public static void previewCamera() {
        tone(CAMERA, ToneGenerator.TONE_PROP_BEEP2, 320);
    }

    /**
     * The samples at {@code percent} of the normal level. The gain follows percent^1.5, close to how
     * loud it sounds: 50 % is about -9 dB, heard as half. Pure.
     */
    static short[] atVolume(short[] pcm, int percent) {
        if (percent >= 100) return pcm;
        double gain = Math.pow(Math.max(0, percent) / 100.0, 1.5);
        short[] out = new short[pcm.length];
        for (int i = 0; i < pcm.length; i++) out[i] = (short) Math.round(pcm[i] * gain);
        return out;
    }

    /** {@code pcm} played {@code times} times, {@code gapSamples} of silence in between. Pure. */
    static short[] repeat(short[] pcm, int times, int gapSamples) {
        short[] out = new short[pcm.length * times + gapSamples * (times - 1)];
        for (int n = 0; n < times; n++) {
            System.arraycopy(pcm, 0, out, n * (pcm.length + gapSamples), pcm.length);
        }
        return out;
    }

    /** Plays a guidance-routed PCM tone asynchronously (safe over Bluetooth A2DP & Android Auto). */
    public static void tone(final String category, final int toneType, final int ms) {
        tone(category, toneType, ms, 1);
    }

    /** Same, {@code times} in a row on one track, 200 ms apart. */
    public static void tone(final String category, final int toneType, final int ms, final int times) {
        final Context context = Drive.app();
        if (context == null) return;
        final boolean duck = toneDucks(category);
        final boolean car = io.github.forsigh.waze.extension.audioapps.radars.RadarApi.carActive();
        short[] samples = repeat(synthesizeTone(toneType, ms, SAMPLE_RATE), times, SAMPLE_RATE / 5);
        if (CAMERA.equals(category)) samples = atVolume(samples, camPercent(DriveConfig.num(DriveConfig.CAM_VOL)));
        final short[] pcm = samples;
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

    private static Map<String, String> recent() {
        return Collections.synchronizedMap(new LinkedHashMap<String, String>() {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > 200;
            }
        });
    }

    /** The category of one of Waze's alert types, or of a road segment's type. Pure. */
    static String categoryOfAlert(String type) {
        if (type == null) return OTHER;
        switch (type) {
            case "CAMERA":
            case "DANGER_ZONE":
            case "AVERAGE_SPEED_CAMERA":
            case "ENFORCEMENT_ZONE":
                return CAMERA;
            case "POLICE":
                return POLICE;
            case "HAZARD":
            case "PERMANENT_HAZARD":
            case "ACCIDENT":
            case "CONSTRUCTION":
            case "BAD_WEATHER":
            case "CLOSURE":
            case "BLOCKED_LANE":
            case "ANIMAL":
            case "SPEED_LIMIT_DECREASE":
            case "PERSONAL_SAFETY":
            case "DANGEROUS_CURVE":
            case "SPEED_BUMP":
            case "SCHOOL_ZONE":
                return HAZARD;
            case "TRAFFIC":
            case "TRAFFIC_JAM":
            case "TRAFFIC_INFO":
            case "SUDDEN_SLOWDOWN":
                return TRAFFIC;
            case "REROUTE":
                return NAV;
            default:
                return OTHER;
        }
    }

    /**
     * The category of a queued sound no announcement marked: its stats type or prompt name (the last
     * two path segments), else route guidance. Pure.
     */
    static String categoryOfQueued(String pathOrUrl, String statsType) {
        String name = "";
        if (pathOrUrl != null) {
            int last = pathOrUrl.lastIndexOf('/');
            name = pathOrUrl.substring(pathOrUrl.lastIndexOf('/', last - 1) + 1);
        }
        String category = categoryOf(statsType, name);
        return statsType == null && OTHER.equals(category) ? NAV : category;
    }

    static synchronized void announce(String category, long now) {
        announced = category;
        announcedAt = now;
    }

    /** The phrase asked for right after an announcement speaks of it; one announcement, one phrase. */
    static synchronized void voiceRequested(String key, long now) {
        if (announced != null && now - announcedAt <= ANNOUNCE_MS) VOICES.put(key, announced);
        announced = null;
    }

    static void voiceFiles(String key, Iterable<?> files) {
        String category = VOICES.get(key);
        if (category == null) return;
        for (Object file : files) FILES.put(String.valueOf(file), category);
    }

    /** The category of a sound queue item, from its description ({@code File(..)} or {@code Url(..)}). */
    static String categoryOfItem(String item) {
        Matcher m = ITEM.matcher(item);
        if (!m.find()) return NAV;
        String category = FILES.get(m.group(1));
        if (category != null) return category;
        String statsType = m.group(3);
        boolean typed = "soundStatsType".equals(m.group(2)) && !statsType.isEmpty() && !"null".equals(statsType);
        return categoryOfQueued(m.group(1), typed ? statsType : null);
    }

    /** Hook, Waze's alert repository update (NativeAlertRepositoryUpdate): each alert's type. */
    public static void onAlerts(byte[] update) {
        try {
            if (!DriveConfig.on(DriveConfig.DUCK)) return;
            Object parsed = proto("alerters.NativeAlertRepositoryUpdate", update);
            for (Object alert : (List<?>) get(parsed, "getDescriptorsList")) {
                Object type = get(get(alert, "getInfo"), "getType");
                ALERT_TYPES.put(alertKey(get(alert, "getAlertId")), ((Enum<?>) type).name());
            }
        } catch (Throwable t) {
            Log.w(Drive.TAG, "duck alerts: " + t);
        }
    }

    /** Hook, before Waze tells its core an alert starts (AlerterId): its voice comes next. */
    public static void onAlertStart(byte[] alerterId) {
        try {
            String type = ALERT_TYPES.get(alertKey(proto("alerters.AlerterId", alerterId)));
            announce(categoryOfAlert(type), SystemClock.elapsedRealtime());
        } catch (Throwable t) {
            Log.w(Drive.TAG, "duck alert start: " + t);
        }
    }

    /** Hook, a road segment first presented (SegmentInsightInfo.Id): section control, curve... */
    public static void onSegment(Object segmentId) {
        try {
            Object type = get(segmentId, "getSegmentType");
            announce(categoryOfAlert(((Enum<?>) type).name()), SystemClock.elapsedRealtime());
        } catch (Throwable t) {
            Log.w(Drive.TAG, "duck segment: " + t);
        }
    }

    /** Hook, every update of the older average-speed zone: announced once, on entry. */
    public static synchronized void onZone() {
        if (!inZone) announce(CAMERA, SystemClock.elapsedRealtime());
        inZone = true;
    }

    /** Hook, that zone ends. */
    public static synchronized void onZoneEnd() {
        inZone = false;
    }

    /** Hook, Waze asks for the voice of a phrase, by its cache key. */
    public static void onVoiceRequest(String key) {
        voiceRequested(key, SystemClock.elapsedRealtime());
    }

    /** Hook, the coroutine of that request is about to queue the phrase's files. */
    public static void onVoiceFiles(Object request, Object files) {
        try {
            for (Field field : request.getClass().getDeclaredFields()) {
                if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                voiceFiles((String) field.get(request), (Iterable<?>) files);
                return;
            }
        } catch (Throwable t) {
            Log.w(Drive.TAG, "duck voice: " + t);
        }
    }

    /** Hook, Waze's player takes an item of its sound queue, just before it asks for audio focus. */
    public static void onSound(Object item) {
        try {
            playing = categoryOfItem(String.valueOf(item));
        } catch (Throwable t) {
            playing = NAV;
        }
    }

    /**
     * Hook, Waze's player is about to play an item. It asks for focus once for a run of sounds, so
     * true here makes it request the focus again for this one, which releases it for a type switched
     * off. False (option off) leaves Waze as it is.
     */
    public static boolean onPlay(Object item) {
        onSound(item);
        try {
            if (!DriveConfig.on(DriveConfig.DUCK)) return false;
            String category = playing;
            Drive.log("sound " + category + (DriveConfig.on(DriveConfig.DUCK_PREFIX + category) ? "" : ": music kept"));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hook, first thing in Waze's audio-focus request: true to skip it and release any focus held (the
     * sound plays over the music at full volume). Only for a category the driver switched off. Never
     * throws.
     */
    public static boolean skipFocus() {
        try {
            return DriveConfig.on(DriveConfig.DUCK) && !DriveConfig.on(DriveConfig.DUCK_PREFIX + playing);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object proto(String name, byte[] bytes) throws Exception {
        return Class.forName("com.waze.jni.protos." + name).getMethod("parseFrom", byte[].class)
                .invoke(null, (Object) bytes);
    }

    private static Object get(Object target, String getter) throws Exception {
        return target.getClass().getMethod(getter).invoke(target);
    }

    private static String alertKey(Object alerterId) throws Exception {
        return get(alerterId, "getProviderId") + "|" + get(alerterId, "getUniqueId");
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
