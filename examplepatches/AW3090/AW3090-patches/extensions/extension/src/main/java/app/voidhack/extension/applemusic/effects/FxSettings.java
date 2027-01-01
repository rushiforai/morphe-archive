package app.voidhack.extension.applemusic.effects;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.os.Handler;
import android.os.Looper;

/** Speed and reverb, shared by all songs or saved for one of them. */
public final class FxSettings {
    private static SharedPreferences preferences;
    private static String song;

    static void load(Context context) {
        preferences = context.getSharedPreferences("voidhack_effects", 0);
        apply();
    }

    /** Called right after the app creates a MediaSession. */
    public static void observe(Context context, MediaSession session) {
        MediaController controller = session.getController();
        Handler main = new Handler(Looper.getMainLooper());
        controller.registerCallback(new MediaController.Callback() {
            @Override public void onMetadataChanged(MediaMetadata metadata) {
                if (preferences == null) load(context.getApplicationContext());
                changed(metadata);
            }
        }, main);
    }

    private static void changed(MediaMetadata metadata) {
        if (metadata == null) return;
        String id = metadata.getString("com.apple.android.music.playback.metadata.METADATA_KEY_MEDIA_ID");
        if (id == null || id.isEmpty() || id.equals("0")) {
            String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
            String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
            id = title == null ? null : title + "\n" + artist;
        }
        song = id;
        apply();
    }

    private static boolean saved() {
        return song != null && preferences.contains("speed:" + song);
    }

    static boolean onlyThisSong() { return saved(); }

    static boolean knowsSong() { return song != null; }

    static int speed() {
        return preferences.getInt(saved() ? "speed:" + song : "speed", 100);
    }

    static int reverb() {
        return preferences.getInt(saved() ? "amount:" + song : "amount", 0);
    }

    static void set(int speed, int reverb) {
        String suffix = saved() ? ":" + song : "";
        preferences.edit().putInt("speed" + suffix, speed).putInt("amount" + suffix, reverb).apply();
        apply();
    }

    static void setOnlyThisSong(boolean only) {
        if (song == null || only == saved()) return;
        SharedPreferences.Editor editor = preferences.edit();
        if (only) {
            editor.putInt("speed:" + song, speed()).putInt("amount:" + song, reverb());
        } else {
            // The song goes back to the settings shared by all songs.
            editor.remove("speed:" + song).remove("amount:" + song);
        }
        editor.apply();
        apply();
    }

    /** True while speed or reverb changes the sound, which rules out bit-perfect output. */
    public static boolean active() {
        return FxSpeed.speed != 1 || ReverbPlayback.amount > 0;
    }

    private static void apply() {
        boolean before = active();
        FxSpeed.speed = speed() / 100f;
        ReverbPlayback.amount = reverb() / 100f;
        // Reopen the output so bit-perfect is left or restored right away.
        if (before != active()) {
            app.voidhack.extension.applemusic.quality.AudioQualityBitPerfect.requestReconfigure();
        }
    }
}
