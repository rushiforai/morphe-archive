package app.voidhack.extension.applemusic.effects;

import android.media.AudioTrack;
import android.media.PlaybackParams;

import app.voidhack.extension.applemusic.library.PlaybackFade;

import java.lang.reflect.Field;

/** Plays faster or slower, pitch following, through the sink's AudioTrack. */
public final class FxSpeed {
    static volatile float speed = 1;
    private static Field field;
    private static AudioTrack changed;
    /** The speed the sink's AudioTrack really plays at. */
    private static volatile float applied = 1;

    /**
     * Song time covered in {@code us} of real time. The sink's position tracker only knows 1x and
     * takes a fresh timestamp every few seconds, so without this the lyrics drift between them.
     */
    public static long elapsed(long us) {
        float now = applied;
        return now == 1 ? us : Math.round(us * (double) now);
    }

    /** The chosen speed; 1 when the music effect is not in use. Pitch follows it. */
    public static float current() {
        return speed;
    }

    /** Position samples taken at the old speed would be carried forward at the new one. */
    private static void resync(Object sink) {
        try {
            Field holder = sink.getClass().getDeclaredField("audioTrackPositionTracker");
            holder.setAccessible(true);
            Object tracker = holder.get(sink);
            if (tracker == null) return;
            // start() drops the timestamp; resetSyncParams() the averaged playhead offset.
            for (String name : new String[] {"start", "resetSyncParams"}) {
                java.lang.reflect.Method method = tracker.getClass().getDeclaredMethod(name);
                method.setAccessible(true);
                method.invoke(tracker);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The next timestamp corrects the position anyway.
        }
    }

    public static void apply(Object sink) {
        float wanted = speed;
        // Leave the app's own playback parameters alone until a speed is chosen.
        if (wanted == 1 && changed == null) return;
        try {
            if (field == null) {
                field = sink.getClass().getDeclaredField("audioTrack");
                field.setAccessible(true);
            }
            AudioTrack track = (AudioTrack) field.get(sink);
            if (track == null || track.getState() != AudioTrack.STATE_INITIALIZED) return;
            PlaybackParams params = track.getPlaybackParams();
            if (Math.abs(params.getSpeed() - wanted) < 0.001f) {
                applied = wanted;
                return;
            }
            // Applying a new speed can make the sink pause and replay the track to
            // reconfigure; that isn't a real pause, so it shouldn't fade the volume.
            PlaybackFade.skipNextTransition(track);
            track.setPlaybackParams(params.setSpeed(wanted).setPitch(wanted));
            changed = wanted == 1 ? null : track;
            applied = wanted;
            resync(sink);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Offloaded or unsupported output keeps its normal speed.
        }
    }
}
