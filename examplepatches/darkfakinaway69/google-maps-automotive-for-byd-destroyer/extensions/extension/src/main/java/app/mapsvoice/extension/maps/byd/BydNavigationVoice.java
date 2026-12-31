package app.mapsvoice.extension.maps.byd;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.mapsvoice.extension.patchlog.PatchLog;
import app.mapsvoice.extension.settings.SettingsPage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Maps' spoken directions on the BYD head unit's navigation volume (patch "BYD navigation voice volume").
 * <p>
 * Maps plays its voice and alert sounds with MediaPlayer, as navigation guidance on the music stream. BYD's DiLink
 * routes that by the music stream, and whoever turned the music down no longer heard the directions.
 * DiLink has a stream for navigation (14): it has its own slider (the navigation volume
 * in the car's sound settings, and the volume keys while Maps speaks).
 * <p>
 * Maps gets a {@link BydVoicePlayer} in place of Android's player, which uses that stream when it should.
 * <p>
 * Whether stream 14 is there is asked once per process (a volume range on BYD); elsewhere, or if the player refuses it,
 * the player keeps what Maps told it. Logs to the patch log (tag BydVoice).
 */
@SuppressWarnings("unused")
public final class BydNavigationVoice {
    static final String TAG = "BydVoice";
    static final int STREAM_NAVIGATION = 14;
    public static final String TITLE = "BYD navigation voice volume";
    private static final String PREFS = "byd_voice", KEY_ON = "on";

    /** Stream 14 is usable: null = not asked yet. */
    private static volatile Boolean navigationStream;
    private static volatile boolean refused;
    private static int reports;

    private BydNavigationVoice() {
    }

    /**
     * For a sound that Android's player plays: stream 14 alone, or else what Maps wants ({@code maps}, its attributes). A player
     * that was given attributes tells the system those and not its stream, and Android has none that stand for stream 14.
     */
    @SuppressWarnings("deprecation")
    static void chooseSpeakers(BydVoicePlayer player, AudioAttributes maps, String whyNoTrack) {
        if (useNavigationStream()) {
            try {
                player.setAudioStreamType(STREAM_NAVIGATION);
                report("navigation volume, Android's player (" + whyNoTrack + ")", player);
                return;
            } catch (RuntimeException e) {
                refused = true;
                Log.w(TAG, "the player refused stream " + STREAM_NAVIGATION + ": Maps' own volume from now on", e);
            }
        }
        if (maps != null) player.useAttributes(maps);
        report("media volume", player);
    }

    private static void report(String asked, MediaPlayer player) {
        report(asked, () -> player.isPlaying() ? player.getRoutedDevice() : null);
    }

    /** For the patch log, while it records: where the first sounds of this start really came from, a moment after they began. */
    static void report(String asked, Supplier<AudioDeviceInfo> speaker) {
        try {
            Context c = BydCar.context();
            if (c == null || !BydCar.isByd() || reports >= 10 || !PatchLog.isOn(c)) return;
            int number = ++reports;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                StringBuilder said = new StringBuilder("sound " + number + ", asked for " + asked + ": ");
                try {
                    AudioDeviceInfo device = speaker.get();
                    said.append(device == null ? "not playing yet or over" : "speaker type " + device.getType() + " no. " + device.getId());
                } catch (RuntimeException e) {
                    said.append("over");
                }
                try {
                    AudioManager audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
                    said.append("; navigation volume ").append(audio.getStreamVolume(STREAM_NAVIGATION))
                            .append(", media volume ").append(audio.getStreamVolume(AudioManager.STREAM_MUSIC)).append("; playing now:");
                    for (AudioPlaybackConfiguration one : audio.getActivePlaybackConfigurations()) said.append(' ').append(one.getAudioAttributes());
                } catch (RuntimeException e) {
                    said.append("; ").append(e);
                }
                Log.i(TAG, said.toString());
            }, 700);
        } catch (Throwable t) {
            Log.w(TAG, "no report", t);
        }
    }

    static boolean useNavigationStream() {
        return !refused && switchedOn() && hasNavigationStream();
    }

    private static boolean hasNavigationStream() {
        Boolean known = navigationStream;
        if (known != null) return known;
        boolean use = false;
        String why;
        if (!BydCar.isByd()) {
            why = "not a BYD head unit: Maps' own volume";
        } else {
            try {
                Context c = BydCar.context();
                AudioManager audio = c == null ? null : (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
                int max = audio == null ? 0 : audio.getStreamMaxVolume(STREAM_NAVIGATION);
                use = max > 0;
                why = use ? "the head unit has a navigation volume (stream 14, volume "
                        + audio.getStreamVolume(STREAM_NAVIGATION) + " of " + max + ")"
                        : "this head unit has no navigation volume: Maps' own volume";
            } catch (RuntimeException e) {
                why = "no navigation stream (" + e + "): Maps' own volume";
            }
        }
        navigationStream = use;
        Log.i(TAG, why);
        return use;
    }

    /** Turned on by the BYD navigation voice volume patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    private static SharedPreferences prefs() {
        Context c = BydCar.context();
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static boolean switchedOn() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_ON, true);
    }

    /** Why Maps can't speak at the navigation volume here, or null. */
    private static String missing() {
        if (!BydCar.isByd()) return "Not a BYD head unit: Maps' own volume";
        if (!hasNavigationStream()) return "This head unit has no navigation volume: Maps' own volume";
        return refused ? "The head unit refused the navigation volume: Maps' own volume" : null;
    }

    public static String summary(Context context) {
        String missing = missing();
        return t(missing != null ? missing : switchedOn() ? "Navigation volume" : "Media volume");
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            addRows(host, rows);
            return rows;
        });
    }

    /** Its choice, on the Voice page. */
    public static void addRows(Activity host, List<SettingsPage.Row> rows) {
        String missing = missing();
        if (missing != null) {
            rows.add(SettingsPage.Row.info("Voice volume", missing));
            return;
        }
        rows.add(SettingsPage.Row.segmented("Voice volume",
                switchedOn() ? "Speaks at the car's navigation volume. From the next spoken direction"
                        : "Speaks at the media volume. From the next spoken direction",
                new String[]{"Navigation volume", "Media volume"}, switchedOn() ? 0 : 1, chosen -> {
                    SharedPreferences p = prefs();
                    if (p != null) p.edit().putBoolean(KEY_ON, chosen == 0).apply();
                }));
    }
}
