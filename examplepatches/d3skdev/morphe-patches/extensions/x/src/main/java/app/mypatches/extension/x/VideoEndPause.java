// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.WeakHashMap;

import app.mypatches.extension.x.settings.Setting;

/**
 * "Disable video loop": pause videos (not GIFs) at the end, and flip X's own play/pause state so the
 * controls show a play button that restarts the video.
 */
@SuppressWarnings("unused")
public final class VideoEndPause {
    private static final int REPEAT_MODE_OFF = 0;
    private static final int PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM = 5;

    private static final int LEAVE_UNTOUCHED = -1;

    private static final Object LOCK = new Object();
    /** MediaItem -> true for GIF, false for video, absent when it is not X CDN media. */
    private static final Map<Object, Boolean> MEDIA_KIND = new WeakHashMap<>();
    private static final Map<Object, Boolean> PLAY_WHEN_READY = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** X's TransportControls.onSetPlaying of the controls that last reported "playing". */
    private static WeakReference<Object> playingControlsToggle;

    private VideoEndPause() {
    }

    // region Pause at end

    /**
     * Value for Media3 {@code setPauseAtEndOfMediaItems}, or {@link #LEAVE_UNTOUCHED} for players
     * that do not play X media (composer, Grok audio, ...).
     * GIFs and non-X media are never paused.
     */
    public static int pauseAtEnd(Object mediaItem, int repeatMode) {
        if (mediaItem == null) return LEAVE_UNTOUCHED;
        Boolean gif = mediaKind(mediaItem);
        if (gif == null) return LEAVE_UNTOUCHED;
        if (gif || !Setting.DISABLE_VIDEO_LOOP.get()) return 0;
        // X loops (repeat ONE/ALL) when it wants the video to repeat, including "auto-advance off".
        return repeatMode != REPEAT_MODE_OFF ? 1 : 0;
    }

    /** Whether the MediaItem is an X GIF (a silent, endlessly looping mp4). */
    static boolean isGif(Object mediaItem) {
        return mediaItem != null && Boolean.TRUE.equals(mediaKind(mediaItem));
    }

    private static Boolean mediaKind(Object mediaItem) {
        synchronized (LOCK) {
            if (MEDIA_KIND.containsKey(mediaItem)) return MEDIA_KIND.get(mediaItem);
        }
        Boolean kind = null;
        Uri uri = findUri(mediaItem);
        if (uri != null) {
            String host = uri.getHost();
            if (host != null && host.endsWith("twimg.com")) {
                String path = uri.getPath() == null ? "" : uri.getPath();
                kind = path.contains("/tweet_video/") || path.contains("/dm_gif/");
            }
        }
        synchronized (LOCK) {
            MEDIA_KIND.put(mediaItem, kind);
        }
        return kind;
    }

    /** MediaItem.localConfiguration.uri, found by type because Media3 is obfuscated. */
    private static Uri findUri(Object mediaItem) {
        try {
            for (Field field : mediaItem.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object value = field.get(mediaItem);
                if (value == null) continue;
                if (value instanceof Uri) return (Uri) value;
                if (!value.getClass().getName().startsWith("androidx.media3.")) continue;
                for (Field inner : value.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(inner.getModifiers()) || inner.getType() != Uri.class) continue;
                    inner.setAccessible(true);
                    Object uri = inner.get(value);
                    if (uri != null) return (Uri) uri;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // endregion

    // region Play/pause button

    /** Injected into X's TransportControls(onSeekBy, onSetPlaying, isPlaying) constructor. */
    public static void onTransportControls(Object onSetPlaying, boolean isPlaying) {
        if (onSetPlaying == null) return;
        synchronized (LOCK) {
            if (isPlaying) {
                playingControlsToggle = new WeakReference<>(onSetPlaying);
            } else if (playingControlsToggle != null && playingControlsToggle.get() == onSetPlaying) {
                playingControlsToggle = null;
            }
        }
    }

    /** Injected into Media3 ExoPlayerImpl.updatePlaybackInfo after the new state is applied. */
    public static void onPlayWhenReady(Object player, boolean playWhenReady, int reason) {
        Boolean previous;
        synchronized (LOCK) {
            previous = PLAY_WHEN_READY.put(player, playWhenReady);
        }
        if (Boolean.TRUE.equals(previous) && !playWhenReady
                && reason == PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM) {
            MAIN.post(VideoEndPause::pauseControls);
        }
    }

    /** Same as the user tapping pause: X's UI switches to the play button, the player is already paused. */
    private static void pauseControls() {
        Object toggle;
        synchronized (LOCK) {
            toggle = playingControlsToggle == null ? null : playingControlsToggle.get();
            playingControlsToggle = null;
        }
        if (toggle == null) return;
        try {
            Method invoke = toggle.getClass().getMethod("invoke", Object.class);
            invoke.setAccessible(true);
            invoke.invoke(toggle, Boolean.FALSE);
        } catch (Throwable ignored) {
        }
    }

    // endregion
}
