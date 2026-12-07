/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5532
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.player;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.RootView;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;
import kotlin.Unit;

/**
 * The player updates the seekbar progress about once a second, so on short videos
 * the played part and the thumb move in steps of many pixels.
 * Between two updates, the played part is drawn at the time the video has really played since the time
 * the last update set it to, on the scale of the seekbar. It so moves with the playback from the first update,
 * also right after a seek, stops while the playback waits (buffering) and ends with the video.
 * The seekbar is drawn again only when the drawn position moves by a pixel, and only while the player plays,
 * so on long videos the seekbar is drawn as often as before. When the player plays again, the seekbar is drawn again.
 * <p>
 * The thumb moves with the drawn played part while it is where the last progress update put it,
 * at the time of the played part. It stays where it is while it is dragged, and where a seek puts it.
 * <p>
 * The played part is moved only if the last progress update drew it at the time it was set to. An update made
 * while the thumb was dragged, or one that scales the played part differently from the whole seekbar,
 * is drawn as the app does, and so is every draw while the thumb is dragged.
 * <p>
 * Seeks that do not drag the thumb, such as a double tap or a chapter selected from a list,
 * move the played part to the new time with a short transition.
 * <p>
 * All methods are called on the main thread.
 */
@SuppressWarnings("unused")
public final class SmoothSeekbarPatch {

    /**
     * Seekbar of the player. Implemented on the seekbar view by the bytecode patch.
     */
    public interface ProgressBar {
        /**
         * @return The bounds of the whole seekbar, which the played part is a part of.
         */
        Rect patch_getProgressBarBounds();

        /**
         * @return The time in milliseconds the whole seekbar stands for.
         */
        long patch_getProgressDuration();

        /**
         * @return The time in milliseconds of the played part, which the seekbar progress was last set to.
         */
        long patch_getProgressTime();

        /**
         * @return If the thumb is dragged. Then the thumb is at the time it is dragged to,
         *         else the progress updates put it at the time of the played part.
         */
        boolean patch_isThumbDragged();

        /**
         * @return The x of the thumb.
         */
        int patch_getThumbX();
    }

    /**
     * The player controller. Implemented on its class by the bytecode patch.
     */
    public interface PlaybackClock {
        /**
         * @return The playback time of the player in milliseconds, which is not only as recent as the
         *         last progress update. It is the time a seek moves to right when the seek is made.
         */
        long patch_getVideoTime();
    }

    /**
     * Sources of the seeks that move the played part with a transition.
     * Seeks that drag the thumb are not, as the thumb is already at the new time.
     */
    private static final Set<String> TRANSITION_SEEK_SOURCES = new HashSet<>(Arrays.asList(
            "SEEK_SOURCE_DOUBLE_TAP_TO_SEEK",
            "SEEK_SOURCE_DOUBLE_TAP_TO_SKIP_CHAPTER",
            "SEEK_SOURCE_MACRO_MARKER_LIST_ITEM"
    ));

    private static final long SEEK_TRANSITION_DURATION_MS = 250;

    /**
     * How far the played part of an update may be from the position of its time on the seekbar,
     * for the update to be drawn at its time. The app rounds the position down to a pixel.
     */
    private static final int PLAYED_POSITION_TOLERANCE_PX = 1;

    /**
     * How far past the end of the seekbar the time of the player may be. A time further past the end
     * is not a time of this seekbar, such as the time of the video while an ad has its own duration.
     */
    private static final long TIME_PAST_END_TOLERANCE_MS = 1000;

    /**
     * Progress of each seekbar. The player keeps several seekbars, which are all updated.
     */
    private static final Map<View, SeekbarProgress> seekbars = new WeakHashMap<>();

    /**
     * The player controller that was created last, which plays the video in front.
     */
    private static WeakReference<PlaybackClock> playbackClockRef = new WeakReference<>(null);

    private static final class SeekbarProgress {
        /**
         * Draws the seekbar again. Keeps only a weak reference, because the seekbar is the map key.
         */
        final Runnable invalidate;

        /**
         * Copy of the played part that is drawn, made again on every progress update.
         */
        Rect playedRect;

        /**
         * Right edge of the played part set by the last progress update.
         */
        int playedRight;

        /**
         * Time of the played part set by the last progress update.
         */
        long playedTime;

        /**
         * X of the thumb set by the last progress update.
         */
        int playedThumbX;

        /**
         * If the thumb was dragged when the last progress update set the played part, which is then
         * at the thumb and not at the time of the played part.
         */
        boolean draggedAtUpdate;

        /**
         * If the current draw moves the played part and the thumb with the playback time.
         */
        boolean smoothing;

        /**
         * Right edge of the played part in the current draw.
         */
        int drawnRight;

        /**
         * Right edge of the played part when the last seek with a transition started.
         */
        int transitionStartRight;

        /**
         * Start of the last seek with a transition, in {@link SystemClock#uptimeMillis()}.
         */
        long transitionStartTime = -SEEK_TRANSITION_DURATION_MS;

        SeekbarProgress(View seekbar) {
            WeakReference<View> seekbarRef = new WeakReference<>(seekbar);
            invalidate = () -> {
                View view = seekbarRef.get();
                if (view != null) {
                    view.invalidate();
                }
            };
        }
    }

    static {
        // While the player does not play, the seekbars are not drawn again.
        VideoState.getOnChange().addObserver((VideoState state) -> {
            if (state == VideoState.PLAYING && Settings.SMOOTH_SEEKBAR.get()) {
                Utils.runOnMainThreadNowOrLater(SmoothSeekbarPatch::drawSeekbarsAgain);
            }
            return Unit.INSTANCE;
        });
    }

    private SmoothSeekbarPatch() {}

    private static void drawSeekbarsAgain() {
        for (View seekbar : seekbars.keySet()) {
            seekbar.invalidate();
        }
    }

    /**
     * Injection point. Called when a player controller is created, before it knows its video.
     */
    public static void setPlayer(Object player) {
        playbackClockRef = new WeakReference<>(player instanceof PlaybackClock ? (PlaybackClock) player : null);
    }

    /**
     * @return The playback time of the player in milliseconds, or -1 if there is no player.
     */
    private static long getPlaybackTime() {
        PlaybackClock clock = playbackClockRef.get();
        return clock != null ? clock.patch_getVideoTime() : -1;
    }

    /**
     * @return If a played part that ends at {@code playedRight} is the one the app draws for {@code time}
     *         on a seekbar with these bounds and duration.
     */
    private static boolean isPlayedPartAtTime(Rect bounds, long duration, long time, int playedRight) {
        if (duration <= 0 || time < 0 || bounds.width() <= 0) {
            return false;
        }

        final int timeRight = bounds.left + (int) ((long) bounds.width() * time / duration);
        return Math.abs(playedRight - timeRight) <= PLAYED_POSITION_TOLERANCE_PX;
    }

    /**
     * Injection point. Called after a progress update copied the played part for drawing.
     */
    public static void setPlayedRect(View seekbar, Rect played) {
        try {
            if (!Settings.SMOOTH_SEEKBAR.get()) {
                seekbars.remove(seekbar);
                return;
            }

            SeekbarProgress progress = seekbars.get(seekbar);
            if (progress == null) {
                progress = new SeekbarProgress(seekbar);
                seekbars.put(seekbar, progress);
            }

            ProgressBar bar = (ProgressBar) seekbar;
            progress.playedRect = played;
            progress.playedRight = played.right;
            progress.drawnRight = played.right;
            progress.playedTime = bar.patch_getProgressTime();
            progress.playedThumbX = bar.patch_getThumbX();
            progress.draggedAtUpdate = bar.patch_isThumbDragged();
            progress.smoothing = false;
        } catch (Exception ex) {
            Logger.printException(() -> "setPlayedRect failure", ex);
        }
    }

    /**
     * Injection point. Called when the player seeks, with the source of the seek.
     */
    public static void onSeek(Enum<?> source) {
        try {
            if (source == null || !Settings.SMOOTH_SEEKBAR.get()
                    || !TRANSITION_SEEK_SOURCES.contains(source.name())) {
                return;
            }

            Utils.runOnMainThreadNowOrLater(SmoothSeekbarPatch::startSeekTransitions);
        } catch (Exception ex) {
            Logger.printException(() -> "onSeek failure", ex);
        }
    }

    private static void startSeekTransitions() {
        final long now = SystemClock.uptimeMillis();
        for (Map.Entry<View, SeekbarProgress> entry : seekbars.entrySet()) {
            SeekbarProgress progress = entry.getValue();
            progress.transitionStartRight = progress.drawnRight;
            progress.transitionStartTime = now;
            entry.getKey().invalidate();
        }
    }

    /**
     * @return If the played part of the seekbar is moved with the playback time in the current draw.
     */
    private static boolean movesWithPlayback(SeekbarProgress progress, ProgressBar bar,
                                             Rect bounds, long duration, long time) {
        // A live stream seekbar shows a window of the stream that moves with the live edge,
        // so the played part does not move with the playback time. The seekbar of Shorts is drawn by the same
        // class as the one of the video, but the player controller may belong to another Short.
        // The duration is the one of the progress update only after the update ended, so it is read when drawing.
        return !progress.draggedAtUpdate
                && !bar.patch_isThumbDragged()
                && !VideoInformation.getLiveStreamState()
                && !RootView.isShortsActive()
                && time >= 0
                && time <= duration + TIME_PAST_END_TOLERANCE_MS
                && isPlayedPartAtTime(bounds, duration, progress.playedTime, progress.playedRight);
    }

    /**
     * Injection point. Called when the seekbar starts drawing.
     */
    public static void onSeekbarDraw(View seekbar) {
        try {
            SeekbarProgress progress = seekbars.get(seekbar);
            if (progress == null) {
                return;
            }
            if (!Settings.SMOOTH_SEEKBAR.get()) {
                progress.playedRect.right = progress.playedRight;
                seekbar.removeCallbacks(progress.invalidate);
                seekbars.remove(seekbar);
                return;
            }

            ProgressBar bar = (ProgressBar) seekbar;
            Rect bounds = bar.patch_getProgressBarBounds();
            final long duration = bar.patch_getProgressDuration();
            final int width = bounds.width();
            final long time = getPlaybackTime();
            progress.smoothing = movesWithPlayback(progress, bar, bounds, duration, time);
            if (!progress.smoothing) {
                // Draws what the app set, also if an earlier draw moved the played part.
                progress.drawnRight = progress.playedRight;
                progress.playedRect.right = progress.playedRight;
                return;
            }

            final long playedSinceUpdate = Math.max(0, time - progress.playedTime);
            final int timeRight = (int) Math.min(bounds.right,
                    progress.playedRight + playedSinceUpdate * width / duration);

            final long transitionElapsed = SystemClock.uptimeMillis() - progress.transitionStartTime;
            if (transitionElapsed < SEEK_TRANSITION_DURATION_MS) {
                // Decelerates towards the time, which keeps moving with the playback.
                final float remaining = 1 - (float) transitionElapsed / SEEK_TRANSITION_DURATION_MS;
                final int drawnRight = timeRight
                        - Math.round((timeRight - progress.transitionStartRight) * remaining * remaining);
                progress.drawnRight = drawnRight;
                progress.playedRect.right = drawnRight;
                seekbar.postInvalidateOnAnimation();
                return;
            }

            final int drawnRight = timeRight;
            progress.drawnRight = drawnRight;
            progress.playedRect.right = drawnRight;

            // Paused or ended: drawn again when the player plays again.
            if (VideoState.getCurrent() == VideoState.PLAYING && drawnRight < bounds.right) {
                // Draw again when the playback reaches the next pixel. While the playback waits, such as right
                // after a seek, the time does not move, and the seekbar is drawn again after the same delay.
                final long nextPixelTime = progress.playedTime
                        + ((drawnRight - progress.playedRight + 1) * duration + width - 1) / width;
                final float speed = VideoInformation.getPlaybackSpeed();
                final long delay = (long) Math.ceil((nextPixelTime - time) / (speed > 0 ? speed : 1f));
                seekbar.removeCallbacks(progress.invalidate);
                seekbar.postDelayed(progress.invalidate, Math.max(0, delay));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onSeekbarDraw failure", ex);
        }
    }

    /**
     * Injection point.
     *
     * @return The x of the thumb to draw. The thumb moves with the drawn played part while it is where the last
     *         progress update put it at the time of the played part, so not while it is dragged,
     *         or after a seek moved it before the next progress update.
     */
    public static int getThumbX(View seekbar, int thumbX) {
        try {
            if (Settings.SMOOTH_SEEKBAR.get()) {
                SeekbarProgress progress = seekbars.get(seekbar);
                if (progress != null && progress.smoothing && thumbX == progress.playedThumbX
                        && !((ProgressBar) seekbar).patch_isThumbDragged()) {
                    return thumbX + progress.drawnRight - progress.playedRight;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getThumbX failure", ex);
        }
        return thumbX;
    }
}
