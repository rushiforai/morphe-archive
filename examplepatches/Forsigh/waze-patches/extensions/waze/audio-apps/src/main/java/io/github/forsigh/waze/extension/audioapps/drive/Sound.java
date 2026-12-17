package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.util.Log;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Sounds of the mod, and the music-lowering choice per alert type.
 *
 * <p>Waze lowers the music for every prompt it plays. With "lower the music by alert type" on, each
 * type (navigation, cameras, police, hazards, traffic, other) has its own switch: a type switched off
 * plays over the music at full volume. Waze's prompts are recognised by the type Waze attaches to each
 * sound file ({@link #onPrompt}); its focus request is skipped for a type that must not duck
 * ({@link #skipFocus}). The mod's own beeps follow the same switches.
 */
public final class Sound {
    public static final String NAV = "nav";
    public static final String CAMERA = "camera";
    public static final String POLICE = "police";
    public static final String HAZARD = "hazard";
    public static final String TRAFFIC = "traffic";
    public static final String OTHER = "other";
    static final String[] CATEGORIES = {NAV, CAMERA, POLICE, HAZARD, TRAFFIC, OTHER};

    private static ToneGenerator tone;
    private static int toneStream = -1;
    private static AudioFocusRequest focus;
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
     * The tone player. Under Android Auto the notification stream stays on the phone's own speaker
     * (only media and guidance go to the car), so the driver heard the music dip but no beep:
     * with a car screen up the tones go on the media stream, which the car plays. Main thread.
     */
    public static ToneGenerator generator() {
        int stream = toneStream(io.github.forsigh.waze.extension.audioapps.radars.RadarApi.carActive());
        if (tone == null || toneStream != stream) {
            if (tone != null) tone.release();
            tone = new ToneGenerator(stream, 90);
            toneStream = stream;
        }
        return tone;
    }

    /** Media stream in the car, notification stream on the phone. Pure. */
    static int toneStream(boolean car) {
        return car ? AudioManager.STREAM_MUSIC : AudioManager.STREAM_NOTIFICATION;
    }

    /** Plays a tone of the mod. Main thread. */
    public static void tone(String category, int toneType, int ms) {
        Context context = Drive.app();
        if (context == null) return;
        try {
            boolean duck = ducks(category);
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (duck && am != null) {
                if (focus != null) am.abandonAudioFocusRequest(focus);
                focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                        .build();
                am.requestAudioFocus(focus);
                final AudioFocusRequest held = focus;
                Drive.MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            am.abandonAudioFocusRequest(held);
                        } catch (Throwable ignored) {
                        }
                        if (focus == held) focus = null;
                    }
                }, ms + 400L);
            }
            generator().startTone(toneType, ms);
        } catch (Throwable t) {
            Log.w(Drive.TAG, "tone: " + t);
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
