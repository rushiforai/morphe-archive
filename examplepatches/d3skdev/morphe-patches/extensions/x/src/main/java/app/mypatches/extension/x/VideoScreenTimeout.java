// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x;

import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.mypatches.extension.x.settings.Setting;

/**
 * Lets the OS screen timeout run while no video is playing.
 * <p>
 * X keeps the screen awake through Compose's {@code Modifier.keepScreenOn()} for as long as a video
 * player is on screen, even when the video is paused or stopped at the end. This class gates that
 * request on real playback: the flag is held only while a player that X shows on screen is really
 * playing a video. Buffering, GIFs, hidden players and released players do not count. When playback
 * stops the flag is cleared and Android turns the screen off after the user's normal timeout; nothing
 * is forced off here.
 * <p>
 * Media3 assigns a player's PlaybackInfo in exactly two places after construction, updatePlaybackInfo
 * and release, and both report here, so the tracked state cannot go stale.
 */
@SuppressWarnings("unused")
public final class VideoScreenTimeout {
    private static final Object LOCK = new Object();
    /** Player -> really playing a video. */
    private static final Map<Object, Boolean> PLAYING = new WeakHashMap<>();
    /** Players X has put on screen together with its keep-screen-on request. */
    private static final Set<Object> SHOWN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<View, Boolean> VIEWS = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Stock behaviour until the first player is shown. */
    private static boolean playerShown;

    private VideoScreenTimeout() {
    }

    /** Injected into X's player composables, the ones that request keep-screen-on for an ExoPlayer. */
    public static void onPlayerShown(Object player) {
        if (player == null) return;
        synchronized (LOCK) {
            playerShown = true;
            if (!SHOWN.add(player)) return;
        }
        update();
    }

    /**
     * Injected into Media3 {@code ExoPlayerImpl.updatePlaybackInfo} after the new state is applied.
     *
     * @param player    the ExoPlayerImpl instance
     * @param mediaItem its current MediaItem, or null
     * @param isPlaying Media3's own {@code PlaybackInfo.isPlaying()}: ready, play-when-ready and not
     *                  suppressed
     */
    public static void onPlaybackInfoChanged(Object player, Object mediaItem, boolean isPlaying) {
        boolean playing = isPlaying && !VideoEndPause.isGif(mediaItem);
        boolean changed;
        synchronized (LOCK) {
            Boolean previous = PLAYING.put(player, playing);
            changed = previous == null || previous != playing;
        }
        if (changed) update();
    }

    /**
     * Injected at the start of Media3 {@code ExoPlayerImpl.release()}, which changes the player's state
     * without going through updatePlaybackInfo. X's player pool releases players without pausing them,
     * so one released while playing would otherwise count as playing until it is garbage collected.
     */
    public static void onPlayerReleased(Object player) {
        synchronized (LOCK) {
            PLAYING.remove(player);
            SHOWN.remove(player);
        }
        update();
    }

    /**
     * Replaces {@code View.setKeepScreenOn(boolean)} in Compose's keep-screen-on modifier node
     * (called on the main thread on attach/detach).
     */
    public static void setKeepScreenOn(View view, boolean keepScreenOn) {
        synchronized (LOCK) {
            VIEWS.put(view, keepScreenOn);
        }
        applyAll();
    }

    private static boolean shouldHoldScreen() {
        synchronized (LOCK) {
            if (!playerShown || !Setting.VIDEO_SCREEN_TIMEOUT.get()) return true;
            for (Object player : SHOWN) {
                if (Boolean.TRUE.equals(PLAYING.get(player))) return true;
            }
            return false;
        }
    }

    private static void update() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            applyAll();
        } else {
            MAIN.post(VideoScreenTimeout::applyAll);
        }
    }

    private static void applyAll() {
        ArrayList<Map.Entry<View, Boolean>> entries;
        synchronized (LOCK) {
            entries = new ArrayList<>(VIEWS.entrySet());
        }
        boolean hold = shouldHoldScreen();
        for (Map.Entry<View, Boolean> entry : entries) {
            View view = entry.getKey();
            if (view == null) continue;
            try {
                view.setKeepScreenOn(hold && Boolean.TRUE.equals(entry.getValue()));
            } catch (Throwable ignored) {
                // Never break X's UI over a screen flag.
            }
        }
    }
}
