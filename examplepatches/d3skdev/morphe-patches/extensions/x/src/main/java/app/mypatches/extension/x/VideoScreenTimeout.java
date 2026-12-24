// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x;

import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lets the OS screen timeout run while no video is playing.
 * <p>
 * X keeps the screen awake through Compose's {@code Modifier.keepScreenOn()} for as long as a video
 * player is on screen, even when the video is paused or stopped at the end. This class gates that
 * request on real playback state: the keep-screen-on flag is held only while at least one Media3
 * player is playing or buffering with play-when-ready set. When playback stops the flag is cleared
 * and Android turns the screen off after the user's normal timeout; nothing is forced off here.
 */
@SuppressWarnings("unused")
public final class VideoScreenTimeout {
    private static final int STATE_BUFFERING = 2;
    private static final int STATE_READY = 3;

    private static final Object LOCK = new Object();
    private static final Map<Object, Boolean> PLAYERS = new WeakHashMap<>();
    private static final Map<View, Boolean> VIEWS = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private VideoScreenTimeout() {
    }

    /**
     * Injected at the start of Media3 {@code ExoPlayerImpl.updatePlaybackInfo}.
     *
     * @param player         the ExoPlayerImpl instance
     * @param playbackState  new {@code Player.STATE_*}
     * @param playWhenReady  new play-when-ready flag
     */
    public static void onPlaybackInfoChanged(Object player, int playbackState, boolean playWhenReady) {
        boolean playing = playWhenReady
                && (playbackState == STATE_BUFFERING || playbackState == STATE_READY);
        boolean changed;
        synchronized (LOCK) {
            Boolean previous = PLAYERS.put(player, playing);
            changed = previous == null || previous != playing;
        }
        if (!changed) return;

        if (Looper.myLooper() == Looper.getMainLooper()) {
            applyAll();
        } else {
            MAIN.post(VideoScreenTimeout::applyAll);
        }
    }

    /**
     * Replaces {@code View.setKeepScreenOn(boolean)} in Compose's keep-screen-on modifier node
     * (called on the main thread on attach/detach).
     */
    public static void setKeepScreenOn(View view, boolean keepScreenOn) {
        synchronized (LOCK) {
            VIEWS.put(view, keepScreenOn);
        }
        apply(view, keepScreenOn);
    }

    private static boolean shouldHoldScreen() {
        synchronized (LOCK) {
            // Stock behaviour before any player has reported its state.
            if (PLAYERS.isEmpty()) return true;
            for (Boolean playing : PLAYERS.values()) {
                if (Boolean.TRUE.equals(playing)) return true;
            }
            return false;
        }
    }

    private static void applyAll() {
        ArrayList<Map.Entry<View, Boolean>> entries;
        synchronized (LOCK) {
            entries = new ArrayList<>(VIEWS.entrySet());
        }
        for (Map.Entry<View, Boolean> entry : entries) {
            View view = entry.getKey();
            if (view != null) apply(view, Boolean.TRUE.equals(entry.getValue()));
        }
    }

    private static void apply(View view, boolean requested) {
        try {
            view.setKeepScreenOn(requested && shouldHoldScreen());
        } catch (Throwable ignored) {
            // Never break X's UI over a screen flag.
        }
    }
}
