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
 * Modified by lavin33, 2026-12-04.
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
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.ShortsSeekbar;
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
 * The seekbar of Shorts is the same class, but the player controller that the regular seekbar reads the time
 * from may belong to another Short, so it is not used there. A Short reports its time about once a second, and
 * between two reports the played part is moved with the wall clock from the time of the last report. The
 * seekbar must first report advancing playback for the current Short: a media player can announce playing
 * before playback starts, or while another Short is still in front. Once playback is confirmed, the callbacks
 * stop and resume the clock on pauses. The clock only runs for {@link #SHORTS_MAX_EXTRAPOLATION_MS} after a
 * report, so a Short that stalls never moves far on its own.
 * A committed scrub holds both the played part and the thumb at its target until progress confirms playback there.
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
     * How long after a progress update of a Short the played part moves on its own. Updates come about once
     * a second and some come late, so this is longer, but it ends the move if updates stop without a pause.
     */
    private static final long SHORTS_MAX_EXTRAPOLATION_MS = 1750;

    /**
     * How far past the played part of an update the previous drawn position may be, for it to be kept until the
     * playback catches up. This hides the small steps back that the jitter of the update times causes.
     */
    private static final long SHORTS_CARRY_MS = 400;

    /**
     * Two updates of a playing Short are about this far apart in time and in the wall clock.
     */
    private static final long SHORTS_UPDATE_INTERVAL_MIN_MS = 600;
    private static final long SHORTS_UPDATE_INTERVAL_MAX_MS = 2500;
    private static final long SHORTS_UPDATE_INTERVAL_TOLERANCE_MS = 300;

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

    /**
     * If the media player says the Short that plays is paused or stopped.
     */
    private static boolean shortsPaused;

    /**
     * The media player that played last, which plays the Short in front. Players that are prepared for the next
     * Short, or that stop late after a swipe, tell their pause and stop too, which do not concern the Short in front.
     */
    private static WeakReference<Object> activeMediaPlayerRef = new WeakReference<>(null);

    /**
     * If the pause of a Short is known. Fixed when the patch is applied.
     */
    private static boolean shortsPauseHookInstalled = isShortsPauseHookInstalled();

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
         * If the seekbar is the one of the Shorts timebar, which keeps its own clock.
         */
        boolean shorts;

        /**
         * Video associated with the last Shorts progress update.
         */
        String shortsVideoId;

        /**
         * Uptime when the native position last changed, or -1 when there is no sample to compare.
         */
        long shortsSampleUptime = -1;

        /**
         * Whether this seekbar has reported actual playback for the current Short.
         */
        boolean shortsPlaybackConfirmed;

        /** The committed scrub target, or -1 when not waiting for playback after a scrub. */
        long shortsSeekTarget = -1;
        long shortsSeekUptime;
        long shortsTimeBeforeSeek;

        /** The first advancing sample near the target, independent of the most recent native rectangle. */
        long shortsSeekSampleTime = -1;

        /** The current draw placed the fill at the committed target instead of using the native rectangle. */
        boolean drawingShortsSeekTarget;

        /**
         * Time in milliseconds the Short played since the last progress update, while it was drawn.
         */
        double shortsPlayedSinceUpdate;

        /**
         * Uptime of the last draw that added to {@link #shortsPlayedSinceUpdate}, or -1 while the Short is paused.
         */
        long shortsLastDrawUptime = -1;

        /**
         * Right edge the played part was drawn at before the last progress update, which is kept
         * until the playback passes it, or 0.
         */
        int carryRight;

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

        void resetShortsPlayback(String videoId) {
            shortsVideoId = videoId;
            shortsSampleUptime = -1;
            shortsPlaybackConfirmed = false;
            shortsSeekTarget = -1;
            shortsSeekSampleTime = -1;
            drawingShortsSeekTarget = false;
            shortsPlayedSinceUpdate = 0;
            shortsLastDrawUptime = -1;
            carryRight = 0;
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

        ShortsPlayerState.getOnChange().addObserver((ShortsPlayerState state) -> {
            if (state == ShortsPlayerState.CLOSED) {
                Utils.runOnMainThreadNowOrLater(() -> {
                    for (SeekbarProgress progress : seekbars.values()) {
                        if (progress.shorts) {
                            progress.resetShortsPlayback(null);
                        }
                    }
                });
            }
            return Unit.INSTANCE;
        });
    }

    private SmoothSeekbarPatch() {}

    /**
     * Injection point. Replaced once both the media player callbacks and the scrub commit hook are installed.
     * Without them the seekbar of Shorts is drawn as the app does.
     */
    public static boolean isShortsPauseHookInstalled() {
        return false;
    }

    /**
     * Injection point. Called with the final scrub target before the seek event is dispatched.
     */
    public static void onShortsSeekCommitted(View seekbar, long target) {
        if (!Settings.SMOOTH_SEEKBAR.get()) {
            return;
        }

        SeekbarProgress progress = seekbars.get(seekbar);
        if (progress == null || !progress.shorts) {
            return;
        }

        progress.resetShortsPlayback(VideoInformation.getVideoId());
        progress.shortsSeekTarget = target;
        progress.shortsTimeBeforeSeek = progress.playedTime;
        progress.shortsSeekUptime = SystemClock.uptimeMillis();
        seekbar.removeCallbacks(progress.invalidate);
        seekbar.invalidate();
    }

    /**
     * Injection point. Called when a media player pauses or stops, which is when a Short is paused by a tap,
     * a seek while paused, or a swipe to another Short. Only the player that played last counts.
     */
    public static void onShortsPlayerPaused(Object mediaPlayer) {
        Utils.runOnMainThreadNowOrLater(() -> {
            if (mediaPlayer == activeMediaPlayerRef.get()) {
                setShortsPaused(true);
            }
        });
    }

    /**
     * Injection point. Called when a media player reports playing. This can precede playable media,
     * so it only resumes a Shorts clock that was already confirmed by progress updates.
     */
    public static void onShortsPlayerPlaying(Object mediaPlayer) {
        Utils.runOnMainThreadNowOrLater(() -> {
            activeMediaPlayerRef = new WeakReference<>(mediaPlayer);
            setShortsPaused(false);
        });
    }

    private static void setShortsPaused(boolean paused) {
        try {
            if (shortsPaused == paused) {
                return;
            }

            final long now = SystemClock.uptimeMillis();
            for (SeekbarProgress progress : seekbars.values()) {
                if (progress.shorts) {
                    advanceShortsClock(progress, now);
                    // The pause is not counted when the Short plays again.
                    progress.shortsLastDrawUptime = -1;
                }
            }

            shortsPaused = paused;
            if (!paused && Settings.SMOOTH_SEEKBAR.get()) {
                Utils.runOnMainThreadNowOrLater(SmoothSeekbarPatch::drawSeekbarsAgain);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setShortsPaused failure", ex);
        }
    }

    /**
     * Adds the wall clock time since the last draw to the time a Short played since its last update,
     * while the Short plays.
     */
    private static void advanceShortsClock(SeekbarProgress progress, long now) {
        final boolean advances = progress.shortsPlaybackConfirmed && !shortsPaused;
        if (advances && progress.shortsLastDrawUptime >= 0) {
            final float speed = VideoInformation.getPlaybackSpeed();
            final double elapsed = progress.shortsPlayedSinceUpdate
                    + Math.max(0, now - progress.shortsLastDrawUptime) * (speed > 0 ? speed : 1f);
            progress.shortsPlayedSinceUpdate = Math.min(elapsed, SHORTS_MAX_EXTRAPOLATION_MS);
        }
        progress.shortsLastDrawUptime = advances ? now : -1;
    }

    /**
     * @return The time of a Short in milliseconds, or -1 before its seekbar confirms playback.
     */
    private static long getShortsPlaybackTime(SeekbarProgress progress, long duration) {
        if (progress.shortsVideoId != null && !progress.shortsVideoId.equals(VideoInformation.getVideoId())) {
            progress.resetShortsPlayback(null);
        }
        if (!progress.shortsPlaybackConfirmed) {
            return -1;
        }

        advanceShortsClock(progress, SystemClock.uptimeMillis());
        return Math.min(progress.playedTime + (long) progress.shortsPlayedSinceUpdate, duration);
    }

    /**
     * Confirms playback from advancing native progress, not player callbacks or repeated layout updates.
     *
     * @return Whether the update gives the clock a new position to extrapolate from.
     */
    private static boolean updateShortsPlayback(SeekbarProgress progress, long previousPlayedTime, long now) {
        if (progress.playedTime == 0) {
            // A loop, seek or swipe can reset the native position before more playback is reported.
            progress.shortsPlaybackConfirmed = false;
        }
        if (progress.draggedAtUpdate || progress.playedTime < 0) {
            progress.shortsSampleUptime = -1;
            return true;
        }

        final long previousSample = progress.shortsSampleUptime;
        final long timeInterval = progress.playedTime - previousPlayedTime;
        if (previousSample >= 0 && timeInterval == 0) {
            return false;
        }

        progress.shortsSampleUptime = now;
        if (previousSample >= 0 && hasShortsPlaybackCadence(timeInterval, now - previousSample,
                shortsPlaybackSpeed())) {
            confirmShortsPlayback(progress);
        }
        return true;
    }

    private static float shortsPlaybackSpeed() {
        final float speed = VideoInformation.getPlaybackSpeed();
        return speed > 0 ? speed : 1f;
    }

    private static boolean hasShortsPlaybackCadence(long timeInterval, long wallInterval, float speed) {
        return timeInterval > 0
                && wallInterval >= SHORTS_UPDATE_INTERVAL_MIN_MS && wallInterval <= SHORTS_UPDATE_INTERVAL_MAX_MS
                && Math.abs(timeInterval - wallInterval * speed) <= SHORTS_UPDATE_INTERVAL_TOLERANCE_MS;
    }

    private static void confirmShortsPlayback(SeekbarProgress progress) {
        progress.shortsPlaybackConfirmed = true;
        // The pause report may have arrived late or come from the previous Short.
        if (shortsPaused) {
            setShortsPaused(false);
        }
    }

    private static void updateShortsSeek(SeekbarProgress progress, long duration, long now) {
        if (progress.draggedAtUpdate) {
            progress.shortsSeekSampleTime = -1;
            return;
        }

        final long time = progress.playedTime;
        final long target = Math.min(progress.shortsSeekTarget, duration);
        final long previousTime = progress.shortsSeekSampleTime;
        if (time <= 0 || time > duration || time == target
                || time == progress.shortsTimeBeforeSeek || time == previousTime) {
            return;
        }

        final float speed = shortsPlaybackSpeed();
        // Allow progress across the end of a Short, but do not treat a reset to zero as proof of a loop.
        final long timeSinceTarget = time >= target ? time - target : duration - target + time;
        final float latestFirstSample = SHORTS_UPDATE_INTERVAL_MAX_MS * speed + SHORTS_UPDATE_INTERVAL_TOLERANCE_MS;
        if (previousTime >= 0) {
            final long timeInterval = time >= previousTime ? time - previousTime : duration - previousTime + time;
            final long wallInterval = now - progress.shortsSampleUptime;
            if (hasShortsPlaybackCadence(timeInterval, wallInterval, speed)) {
                progress.shortsSeekTarget = -1;
                progress.shortsSampleUptime = now;
                confirmShortsPlayback(progress);
                return;
            }

            // Keep a plausible baseline through a burst of geometry updates, but not a buffering gap.
            if (wallInterval < SHORTS_UPDATE_INTERVAL_MIN_MS && timeInterval <= latestFirstSample) {
                return;
            }
        }

        // A target echo is not a clock anchor. Start timing at the first advancing position near the target
        // so none of the time spent waiting for playback after the commit is counted toward its cadence.
        final float elapsedSinceSeek = (now - progress.shortsSeekUptime) * speed + SHORTS_UPDATE_INTERVAL_TOLERANCE_MS;
        if (timeSinceTarget <= Math.min(latestFirstSample, elapsedSinceSeek)) {
            progress.shortsSeekSampleTime = time;
            progress.shortsSampleUptime = now;
        }
    }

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
            final long now = SystemClock.uptimeMillis();
            final long previousPlayedTime = progress.playedTime;
            final boolean wasSmoothing = progress.smoothing;
            final int previousDrawnRight = progress.drawnRight;

            progress.playedRect = played;
            progress.playedRight = played.right;
            progress.drawnRight = played.right;
            progress.playedTime = bar.patch_getProgressTime();
            progress.playedThumbX = bar.patch_getThumbX();
            progress.draggedAtUpdate = bar.patch_isThumbDragged();
            progress.smoothing = false;
            progress.drawingShortsSeekTarget = false;
            progress.shorts = shortsPauseHookInstalled && ShortsSeekbar.isInsideReelTimeBar(seekbar);
            if (!progress.shorts) {
                if (progress.shortsVideoId != null) {
                    progress.resetShortsPlayback(null);
                }
                return;
            }

            final String videoId = VideoInformation.getVideoId();
            final boolean sameVideo = videoId.equals(progress.shortsVideoId);
            if (!sameVideo) {
                progress.resetShortsPlayback(videoId);
            }
            final boolean wasWaitingForSeek = progress.shortsSeekTarget >= 0;
            if (wasWaitingForSeek) {
                updateShortsSeek(progress, bar.patch_getProgressDuration(), now);
                if (progress.shortsSeekTarget >= 0) {
                    return;
                }
            }

            if (wasWaitingForSeek || updateShortsPlayback(progress, previousPlayedTime, now) || shortsPaused) {
                progress.shortsPlayedSinceUpdate = 0;
                progress.shortsLastDrawUptime = progress.shortsPlaybackConfirmed && !shortsPaused ? now : -1;
            }

            // An update of a paused or newly loaded Short is its exact position, not that of the earlier draw.
            progress.carryRight = sameVideo && progress.shortsPlaybackConfirmed && !shortsPaused && wasSmoothing
                    && previousDrawnRight > played.right ? previousDrawnRight : 0;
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
            if (progress.shorts) {
                continue;
            }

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
        // class as the one of the video, but the player controller may belong to another Short, so the video
        // seekbar is drawn as the app does while Shorts are open. The Shorts seekbar keeps its own clock, and is
        // drawn as the app does after a seek that moved it away from its last progress update.
        // The duration is the one of the progress update only after the update ended, so it is read when drawing.
        return !progress.draggedAtUpdate
                && !bar.patch_isThumbDragged()
                && !VideoInformation.getLiveStreamState()
                && (progress.shorts || !RootView.isShortsActive())
                && (!progress.shorts || bar.patch_getProgressTime() == progress.playedTime)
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
            final long time = progress.shorts ? getShortsPlaybackTime(progress, duration) : getPlaybackTime();
            progress.drawingShortsSeekTarget = progress.shortsSeekTarget >= 0
                    && !bar.patch_isThumbDragged() && duration > 0 && width > 0;
            if (progress.drawingShortsSeekTarget) {
                final long target = Math.min(progress.shortsSeekTarget, duration);
                progress.drawnRight = bounds.left + (int) (width * target / duration);
                progress.playedRect.right = progress.drawnRight;
                progress.smoothing = false;
                return;
            }

            progress.smoothing = movesWithPlayback(progress, bar, bounds, duration, time);
            if (!progress.smoothing) {
                // Draws what the app set, also if an earlier draw moved the played part.
                progress.carryRight = 0;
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

            final int drawnRight = keepCarriedRight(progress, timeRight, width, duration);
            progress.drawnRight = drawnRight;
            progress.playedRect.right = drawnRight;

            // Paused or ended: drawn again when the player plays again.
            if (isPlaying(progress) && drawnRight < bounds.right) {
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
     * @return If the video of the seekbar plays. The state of the player only tells for the regular player.
     *         A Short that has not been updated for a while is not moved, and so not drawn again.
     */
    private static boolean isPlaying(SeekbarProgress progress) {
        if (!progress.shorts) {
            return VideoState.getCurrent() == VideoState.PLAYING;
        }

        return !shortsPaused && progress.shortsPlayedSinceUpdate < SHORTS_MAX_EXTRAPOLATION_MS;
    }

    /**
     * After a progress update of a Short that came a little behind the drawn position, the played part stays where
     * it was until the playback passes it, so it does not step back.
     */
    private static int keepCarriedRight(SeekbarProgress progress, int timeRight, int width, long duration) {
        final int carryRight = progress.carryRight;
        if (carryRight <= 0) {
            return timeRight;
        }

        final int maxCarryRight = progress.playedRight + (int) (width * SHORTS_CARRY_MS / duration) + 1;
        if (carryRight > maxCarryRight || timeRight >= carryRight) {
            progress.carryRight = 0;
            return timeRight;
        }
        return carryRight;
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
                if (progress != null && (progress.drawingShortsSeekTarget || progress.smoothing)
                        && !((ProgressBar) seekbar).patch_isThumbDragged()) {
                    if (progress.drawingShortsSeekTarget) {
                        return progress.drawnRight;
                    }
                    if (thumbX == progress.playedThumbX) {
                        return thumbX + progress.drawnRight - progress.playedRight;
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getThumbX failure", ex);
        }
        return thumbX;
    }
}
