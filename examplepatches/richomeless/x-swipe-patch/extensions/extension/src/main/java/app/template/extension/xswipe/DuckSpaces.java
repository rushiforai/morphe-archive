package app.template.extension.xswipe;

import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * While a video plays with sound, the Spaces (listener HLS) player is lowered
 * to 10%; when no video is audible it returns to 100%.
 * Spaces player identity comes from com.x.spaces.audio.c callbacks;
 * video audibility from com.x.media.playback.audiofocus.j flips.
 */
public final class DuckSpaces {
    private static final float DUCKED = 0.1f;
    private static final long RESTORE_DELAY_MS = 300L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Object> audibleTrackers =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static WeakReference<Object> spacesPlayer;
    private static boolean ducked;

    private static final Runnable restore = () -> {
        synchronized (DuckSpaces.class) {
            if (!audibleTrackers.isEmpty()) return;
            ducked = false;
            applyLocked();
        }
    };

    private DuckSpaces() {
    }

    public static synchronized void registerSpacesPlayer(Object player) {
        spacesPlayer = new WeakReference<>(player);
        applyLocked();
    }

    public static synchronized void unregisterSpacesPlayer(Object player) {
        if (spacesPlayer != null && spacesPlayer.get() == player) spacesPlayer = null;
    }

    public static void onVideoAudible(Object tracker, boolean audible) {
        synchronized (DuckSpaces.class) {
            if (audible) audibleTrackers.add(tracker);
            else audibleTrackers.remove(tracker);
            updateLocked();
        }
    }

    public static void onVideoTrackerGone(Object tracker) {
        synchronized (DuckSpaces.class) {
            audibleTrackers.remove(tracker);
            updateLocked();
        }
    }

    private static void updateLocked() {
        if (!audibleTrackers.isEmpty()) {
            MAIN.removeCallbacks(restore);
            if (!ducked) {
                ducked = true;
                applyLocked();
            }
        } else if (ducked) {
            // Short grace so swiping to the next video does not pump the volume.
            MAIN.removeCallbacks(restore);
            MAIN.postDelayed(restore, RESTORE_DELAY_MS);
        }
    }

    private static void applyLocked() {
        Object player = spacesPlayer == null ? null : spacesPlayer.get();
        if (player == null) return;
        float volume = ducked ? DUCKED : 1.0f;
        Runnable set = () -> {
            try {
                // ExoPlayer.setVolume: B0(float) in X 12.53, C0(float) in
                // 12.54.3. Neither name exists with a float parameter in the
                // other version, so the fallback cannot pick a wrong method.
                Method m;
                try {
                    m = player.getClass().getMethod("B0", float.class);
                } catch (NoSuchMethodException e) {
                    m = player.getClass().getMethod("C0", float.class);
                }
                m.invoke(player, volume);
            } catch (Throwable ignored) {
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) set.run();
        else MAIN.post(set);
    }
}
