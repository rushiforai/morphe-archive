/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

/*
 * Copyright (C) 2024-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-17.
 * Modified by lavinhoque33, 2026-12-08.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.patches.video;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.shared.RootView.isShortsActive;

import androidx.annotation.GuardedBy;
import androidx.annotation.NonNull;

import org.apache.commons.lang3.BooleanUtils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.FloatSetting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.patches.video.requests.MusicRequest;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.whitelist.Whitelist;

@SuppressWarnings("unused")
public class PlaybackSpeedPatch {
    private static final FloatSetting DEFAULT_PLAYBACK_SPEED =
            Settings.DEFAULT_PLAYBACK_SPEED;
    private static final FloatSetting DEFAULT_PLAYBACK_SPEED_SHORTS =
            Settings.DEFAULT_PLAYBACK_SPEED_SHORTS;
    private static final FloatSetting DEFAULT_PLAYBACK_AUDIO_PITCH =
            Settings.DEFAULT_PLAYBACK_AUDIO_PITCH;

    private static final boolean DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC =
            Settings.DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC.get();
    private static final boolean DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC_TYPE =
            DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC && Settings.DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC_TYPE.get();
    private static final long TOAST_DELAY_MILLISECONDS = 750;
    private static long lastTimeSpeedChanged;
    private static long lastTimePitchChanged;
    private static volatile boolean newAudioStarted = true;
    private static volatile boolean newVideoStarted;

    /**
     * The last used playback speed.
     * This value is used when the default playback speed is 'Auto'.
     */
    private static float lastSelectedPlaybackSpeed = 1.0f;
    private static float lastSelectedShortsPlaybackSpeed = 1.0f;

    /**
     * The last regular video id.
     */
    private static String videoId = "";

    /**
     * Prevents a delayed music result from overriding a speed selected by the user.
     */
    private static boolean userChangedSpeedForCurrentVideo = false;

    /**
     * If the regular video that is playing is a live stream that keeps its speed.
     * Decided once when the video starts, see {@link Settings#KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS}.
     */
    private static boolean keepSpeedOnLiveStream = false;

    /**
     * The speed the user picked on the live stream that keeps its speed, or 0 if the user did not pick one.
     * Unlike the last selected speed, it is not lost when the player is created again for the same live stream
     * (reconnect or reload) with remembering speed changes disabled. A manual speed overrides
     * the whitelist and music rules, as it does while the player that the user changed it in is playing.
     */
    private static float liveStreamUserSpeed = 0;

    /**
     * Counts the player controllers. What waits for the player to move is discarded
     * when another controller is created, which also happens when another video starts.
     */
    private static int controllerGeneration = 0;

    /**
     * The speed of the live stream that keeps its speed, that the player may have lost because it was set while
     * the player was not ready, or 0 if no speed waits for the player. Set again once the player moves forward.
     * A speed above 1x waits for one more time, because the player does not play a live stream faster than
     * normal at its live edge: it is set again when the stream was seeked back and moves forward.
     * See {@link #armLiveStreamReadiness(float)} and {@link #videoTimeChanged(long)}.
     */
    private static float liveStreamReadinessSpeed = 0;

    /**
     * What the speed in {@link #liveStreamReadinessSpeed} belongs to.
     */
    private static int liveStreamReadinessGeneration = 0;
    private static String liveStreamReadinessVideoId = "";
    private static VideoInformation.PlaybackSpeedMenuInterface liveStreamReadinessMenu;

    /**
     * The first playback time reported after the speed was set, or -1 if there was none yet.
     */
    private static long liveStreamReadinessBaselineTime = -1;

    /**
     * If the speed was set when the player moved forward, and it waits for the stream to be seeked back.
     */
    private static boolean liveStreamStartupSpeedSet = false;

    /**
     * The latest playback time since the speed was set, or since the stream was seeked back.
     */
    private static long liveStreamNewestTime = -1;

    /**
     * The playback time after the stream was seeked back, or -1 if it was not seeked back.
     */
    private static long liveStreamSeekedBackTime = -1;

    /**
     * The playback time is not exact, this is the shortest move back that is a seek and not jitter.
     */
    private static final long LIVE_STREAM_SEEK_BACK_MINIMUM_MILLISECONDS = 2000;

    @GuardedBy("itself")
    private static final Map<String, Float> ignoredPlaybackSpeedVideoIds = new LinkedHashMap<>() {
        private static final int NUMBER_OF_LAST_VIDEO_IDS_TO_TRACK = 3;

        @Override
        protected boolean removeEldestEntry(Map.Entry eldest) {
            return size() > NUMBER_OF_LAST_VIDEO_IDS_TO_TRACK;
        }
    };

    /**
     * Applies a speed to the active video.
     */
    private static void applyPlaybackSpeed(float speed) {
        VideoInformation.setPlaybackSpeed(speed);
        VideoInformation.overridePlaybackSpeed(speed);
    }

    /**
     * The speed menu is initialized before the player is ready, and the player can lose a speed that
     * is set that early. If the live stream keeps its speed, sets it once more when the player
     * has moved forward, which does not depend on the state that the player controls report.
     */
    private static void armLiveStreamReadiness(float speed) {
        if (!keepSpeedOnLiveStream || speed == 1.0f) {
            return;
        }

        liveStreamReadinessGeneration = controllerGeneration;
        liveStreamReadinessVideoId = videoId;
        liveStreamReadinessMenu = VideoInformation.getPlaybackSpeedMenu();
        liveStreamReadinessBaselineTime = -1;
        liveStreamStartupSpeedSet = false;
        liveStreamNewestTime = -1;
        liveStreamSeekedBackTime = -1;
        liveStreamReadinessSpeed = speed;

        Logger.printDebug(() -> "Live stream speed waits for the player: " + speed);
    }

    private static boolean isLiveStreamReadinessCurrent() {
        return liveStreamReadinessGeneration == controllerGeneration
                && liveStreamReadinessVideoId.equals(videoId)
                && liveStreamReadinessMenu == VideoInformation.getPlaybackSpeedMenu();
    }

    /**
     * Injection point.
     * Called on the main thread every 100ms with the playback time in milliseconds.
     * A time that is not above 0 is a player that is not ready, and is ignored.
     * <p>
     * Sets the speed of {@link #armLiveStreamReadiness(float)} when the time moved forward from
     * the first time that was reported after it was set. A time that stays or goes back does not set it.
     * A speed above 1x is set once more after that, when the time went back and moves forward again.
     */
    public static void videoTimeChanged(long time) {
        final float speed = liveStreamReadinessSpeed;
        if (speed <= 0 || time <= 0) {
            return;
        }
        if (!isLiveStreamReadinessCurrent()) {
            liveStreamReadinessSpeed = 0;
            return;
        }
        if (liveStreamStartupSpeedSet) {
            onTimeAfterStartupSpeed(speed, time);
            return;
        }
        if (liveStreamReadinessBaselineTime < 0 || time < liveStreamReadinessBaselineTime) {
            liveStreamReadinessBaselineTime = time;
            return;
        }
        if (time == liveStreamReadinessBaselineTime) {
            return;
        }

        if (speed > 1.0f) {
            liveStreamStartupSpeedSet = true;
            liveStreamNewestTime = time;
        } else {
            liveStreamReadinessSpeed = 0;
        }
        setLiveStreamSpeed(speed, "Live stream player moved forward");
    }

    /**
     * Waits for the stream to be seeked back, and then to move forward. The player decides what happens
     * at the live edge: the speed is not set again when the stream is paused or plays back to the edge.
     */
    private static void onTimeAfterStartupSpeed(float speed, long time) {
        if (liveStreamSeekedBackTime < 0) {
            if (time >= liveStreamNewestTime) {
                liveStreamNewestTime = time;
            } else if (liveStreamNewestTime - time >= LIVE_STREAM_SEEK_BACK_MINIMUM_MILLISECONDS) {
                liveStreamSeekedBackTime = time;
                Logger.printDebug(() -> "Live stream was seeked back from " + liveStreamNewestTime + " to " + time);
            }
            return;
        }
        if (time < liveStreamSeekedBackTime) {
            // Still seeking back.
            liveStreamSeekedBackTime = time;
            return;
        }
        if (time == liveStreamSeekedBackTime) {
            return;
        }

        liveStreamReadinessSpeed = 0;
        setLiveStreamSpeed(speed, "Live stream player moved forward after seeking back");
    }

    /**
     * Sets the speed that waits for the player, if what it belongs to is still the active one.
     * The time hook runs inside the player, so the speed is set from the main thread queue.
     */
    private static void setLiveStreamSpeed(final float speed, final String reason) {
        final int generation = liveStreamReadinessGeneration;
        final String armedVideoId = liveStreamReadinessVideoId;
        final VideoInformation.PlaybackSpeedMenuInterface menu = liveStreamReadinessMenu;

        Utils.runOnMainThread(() -> {
            if (generation != controllerGeneration || !armedVideoId.equals(videoId)
                    || userChangedSpeedForCurrentVideo || isShortsActive()
                    || menu != VideoInformation.getPlaybackSpeedMenu()) {
                Logger.printDebug(() -> "Live stream speed is outdated, not setting it again: " + speed);
                return;
            }

            Logger.printDebug(() -> reason + ", setting the speed again: " + speed);
            VideoInformation.overridePlaybackSpeed(speed);
        });
    }

    /**
     * Applies default playback speed to the active video.
     */
    private static void applyDefaultPlaybackSpeed() {
        if (isShortsActive() || userChangedSpeedForCurrentVideo) {
            return;
        }

        if (liveStreamUserSpeed > 0) {
            Logger.printDebug(() -> "applyDefaultPlaybackSpeed: keeping live stream speed: " + liveStreamUserSpeed);
            applyPlaybackSpeed(liveStreamUserSpeed);
            armLiveStreamReadiness(liveStreamUserSpeed);
            return;
        }

        float defaultPlaybackSpeed = DEFAULT_PLAYBACK_SPEED.get();
        if (defaultPlaybackSpeed < 0) {
            defaultPlaybackSpeed = lastSelectedPlaybackSpeed;
        }

        String currentChannelId = VideoInformation.getChannelId();
        boolean isWhitelisted = !currentChannelId.isEmpty() && Whitelist.isChannelWhitelistedPlaybackSpeed(currentChannelId);
        boolean isIgnored;
        synchronized (ignoredPlaybackSpeedVideoIds) {
            isIgnored = ignoredPlaybackSpeedVideoIds.containsKey(videoId);
        }
        boolean isMusic = isMusic(videoId);

        if (isWhitelisted || isIgnored || isMusic) {
            defaultPlaybackSpeed = 1.0f;
        } else if (defaultPlaybackSpeed > 0 && defaultPlaybackSpeed != 1.0f
                && DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC && !videoId.isEmpty()
                && !VideoInformation.lastPlayerResponseIsShort()
                && MusicRequest.getRequestForVideoId(videoId) == null) {
            // A downloaded video plays without a player request, so it was not prefetched.
            // MusicRequest applies a successful result through musicRequestCompleted.
            MusicRequest.fetchRequestIfNeeded(
                    videoId, DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC_TYPE, Collections.emptyMap());
        }

        if (defaultPlaybackSpeed > 0) {
            final float speedToApply = defaultPlaybackSpeed;
            Logger.printDebug(() -> "applyDefaultPlaybackSpeed: applying default speed: " + speedToApply);
            applyPlaybackSpeed(speedToApply);
            armLiveStreamReadiness(speedToApply);
        }
    }

    /**
     * Injection point.
     * Overrides the video speed. Called when playback speed values are initialized on video load.
     */
    public static void setDefaultPlaybackSpeed(VideoInformation.PlaybackSpeedMenuInterface menu) {
        VideoInformation.setPlaybackSpeedMenu(menu);

        if (newVideoStarted) {
            newVideoStarted = false;
            applyDefaultPlaybackSpeed();
        }
    }

    /**
     * Injection point called when a new player controller is created.
     * Re-arms speed initialization for a player reopening the same video.
     */
    public static void newPlayerStarted() {
        // Auto can reuse a manual speed within this video, but not in the next player
        // when remembering speed changes is disabled.
        if (!Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED.get()) {
            lastSelectedPlaybackSpeed = 1.0f;
        }

        userChangedSpeedForCurrentVideo = false;
        controllerGeneration++;
        liveStreamReadinessSpeed = 0;
        newAudioStarted = true;
        newVideoStarted = true;
    }

    /**
     * Injection point.
     * This method is used to reset the playback speed to 1.0 when a general video is started, whether it is a live stream, music, or whitelist.
     * A live stream is not reset if {@link Settings#KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS} is on.
     */
    public static void newVideoStarted(@NonNull String newlyLoadedChannelId, @NonNull String newlyLoadedChannelName,
                                       @NonNull String newlyLoadedVideoId, @NonNull String newlyLoadedVideoTitle,
                                       final long newlyLoadedVideoLength, boolean newlyLoadedLiveStreamValue) {
        if (isShortsActive()) {
            return;
        }
        if (newlyLoadedVideoId.isEmpty()) {
            return;
        }
        if (newlyLoadedVideoId.equals(videoId)) {
            Logger.printDebug(() -> "newVideoStarted: same video, isLiveStream: " + newlyLoadedLiveStreamValue
                    + ", keeping live stream speed: " + keepSpeedOnLiveStream);
            return;
        }
        videoId = newlyLoadedVideoId;
        keepSpeedOnLiveStream = newlyLoadedLiveStreamValue && Settings.KEEP_PLAYBACK_SPEED_ON_LIVE_STREAMS.get();
        liveStreamUserSpeed = 0;
        newPlayerStarted();

        boolean isMusic = isMusic(newlyLoadedVideoId);
        boolean isWhitelisted = !newlyLoadedChannelId.isEmpty() && Whitelist.isChannelWhitelistedPlaybackSpeed(newlyLoadedChannelId);
        boolean resetLiveStream = newlyLoadedLiveStreamValue && !keepSpeedOnLiveStream;

        if (resetLiveStream || isMusic) {
            synchronized (ignoredPlaybackSpeedVideoIds) {
                if (!ignoredPlaybackSpeedVideoIds.containsKey(newlyLoadedVideoId)) {
                    ignoredPlaybackSpeedVideoIds.put(newlyLoadedVideoId, 1.0f);

                    VideoInformation.setPlaybackSpeed(1.0f);
                    VideoInformation.overridePlaybackSpeed(1.0f);

                    Logger.printDebug(() -> "changing playback speed to: 1.0, isLiveStream: " + newlyLoadedLiveStreamValue +
                            ", isMusic: " + isMusic);
                }
            }
        } else {
            if (keepSpeedOnLiveStream) {
                // The live stream was reset to 1.0 while the setting was off, and is still in the map.
                synchronized (ignoredPlaybackSpeedVideoIds) {
                    ignoredPlaybackSpeedVideoIds.remove(newlyLoadedVideoId);
                }
            }

            if (isWhitelisted) {
                VideoInformation.setPlaybackSpeed(1.0f);
                VideoInformation.overridePlaybackSpeed(1.0f);
                Logger.printDebug(() -> "changing playback speed to: 1.0, isWhitelisted: true");
            }
        }
    }

    /**
     * Injection point.
     */
    public static void fetchRequest(@NonNull String videoId, boolean isShortAndOpeningOrPlaying) {
        if (DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC) {
            try {
                final boolean videoIdIsShort = VideoInformation.lastPlayerResponseIsShort();
                // Shorts shelf in home and subscription feed causes player response hook to be called,
                // and the 'is opening/playing' parameter will be false.
                // This hook will be called again when the Short is actually opened.
                if (videoIdIsShort && !isShortAndOpeningOrPlaying) {
                    return;
                }

                MusicRequest.fetchRequestIfNeeded(
                        videoId,
                        DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC_TYPE,
                        AuthUtils.getRequestHeader()
                );
            } catch (Exception ex) {
                Logger.printException(() -> "fetchRequest failure", ex);
            }
        }
    }

    /**
     * Injection point for the 21.04+ media player's load parameters. Shorts must receive their
     * initial rate here because opening them directly does not initialize the regular speed menu.
     * Use the opening player response rather than view attachment: on a cold start the Shorts
     * view may not be attached yet. Shelf prefetches do not change lastVideoIdIsShort().
     * Regular videos retain the rate supplied by YouTube and the regular-video speed hooks.
     */
    public static float getShortsPlaybackSpeed(float playbackSpeed) {
        // On 21.39 the player response of a played Short can arrive after this call or be marked
        // as not opening, so also check the Shorts player state.
        final boolean isShortsActive = isShortsActive();
        if (!VideoInformation.lastVideoIdIsShort() && !isShortsActive) {
            return playbackSpeed;
        }
        float speed = DEFAULT_PLAYBACK_SPEED_SHORTS.get();
        if (speed < 0) {
            speed = lastSelectedShortsPlaybackSpeed;
        } else if (isShortsActive) {
            shortsDefaultSpeedPending = true;
            if (shortsPlayerResponseReceived) {
                applyShortsDefaultSpeed();
            }
        }
        VideoInformation.setPlaybackSpeed(speed);
        return speed;
    }

    // The 21.04+ player takes the active rate from its playback rate settings store, which replaces
    // the load parameter rate above. Write the default through the Shorts speed setter (the same
    // path as the speed menu) once per loaded Short.
    private static volatile boolean shortsDefaultSpeedPending;
    private static volatile boolean shortsPlayerResponseReceived;

    /**
     * Injection point (21.04+).
     * Called when the Shorts player receives a player response, after it is the speed setter target.
     */
    public static void onShortsPlayerResponse() {
        shortsPlayerResponseReceived = true;
        if (shortsDefaultSpeedPending) {
            applyShortsDefaultSpeed();
        }
    }

    private static void applyShortsDefaultSpeed() {
        // Posted, so the Shorts player that delivered the event is already the speed setter target.
        Utils.runOnMainThread(() -> {
            if (!shortsDefaultSpeedPending || !isShortsActive()) {
                return;
            }
            final float speed = DEFAULT_PLAYBACK_SPEED_SHORTS.get();
            if (speed <= 0) {
                return;
            }
            shortsDefaultSpeedPending = false;
            Logger.printDebug(() -> "Applying Shorts default speed: " + speed);
            VideoInformation.overridePlaybackSpeed(speed);
        });
    }

    /**
     * Injection point.
     * This method is called every second for regular videos and Shorts.
     */
    public static float getPlaybackSpeed(float playbackSpeed) {
        boolean isShorts = isShortsActive();

        if (!isShorts && liveStreamUserSpeed > 0) {
            VideoInformation.setPlaybackSpeed(liveStreamUserSpeed);
            Logger.printDebug(() -> "keeping live stream speed: " + liveStreamUserSpeed);
            return liveStreamUserSpeed;
        }

        if (!isShorts && !userChangedSpeedForCurrentVideo) {
            String currentChannelId = VideoInformation.getChannelId();
            boolean isWhitelisted = !currentChannelId.isEmpty() && Whitelist.isChannelWhitelistedPlaybackSpeed(currentChannelId);
            boolean isIgnored;
            synchronized (ignoredPlaybackSpeedVideoIds) {
                isIgnored = ignoredPlaybackSpeedVideoIds.containsKey(videoId);
            }
            if (isWhitelisted || isIgnored) {
                VideoInformation.setPlaybackSpeed(1.0f);
                VideoInformation.overridePlaybackSpeed(1.0f);
                Logger.printDebug(() -> "Whitelisted or ignored video, forcing playback speed to: 1.0");
                return 1.0f;
            }
        }

        float defaultPlaybackSpeed = isShorts ? DEFAULT_PLAYBACK_SPEED_SHORTS.get() : DEFAULT_PLAYBACK_SPEED.get();

        if (defaultPlaybackSpeed < 0) { // If the default playback speed is 'Auto', it will be overridden to the last used playback speed.
            float finalPlaybackSpeed = isShorts ? lastSelectedShortsPlaybackSpeed : lastSelectedPlaybackSpeed;
            if (isShorts) {
                VideoInformation.setPlaybackSpeed(lastSelectedShortsPlaybackSpeed);
            } else {
                VideoInformation.overridePlaybackSpeed(lastSelectedPlaybackSpeed);
            }
            Logger.printDebug(() -> "changing playback speed to: " + finalPlaybackSpeed);
            return finalPlaybackSpeed;
        } else { // Otherwise the default playback speed is used.
            // Sometimes VideoInformation.overridePlaybackSpeed() method is not used, so manually save the playback speed in VideoInformation.
            VideoInformation.setPlaybackSpeed(defaultPlaybackSpeed);
            Logger.printDebug(() -> "changing playback speed to: " + defaultPlaybackSpeed);
            return defaultPlaybackSpeed;
        }
    }

    /**
     * Injection point.
     * Called when user selects a playback speed.
     *
     * @param playbackSpeed The playback speed the user selected
     */
    public static void userSelectedPlaybackSpeed(float playbackSpeed) {
        try {
            boolean isShorts = isShortsActive();

            // Saves the user-selected playback speed in the method.
            if (isShorts) {
                lastSelectedShortsPlaybackSpeed = playbackSpeed;
            } else {
                lastSelectedPlaybackSpeed = playbackSpeed;
                userChangedSpeedForCurrentVideo = true;
                liveStreamReadinessSpeed = 0;
                if (keepSpeedOnLiveStream) {
                    liveStreamUserSpeed = playbackSpeed;
                }
                VideoInformation.setPlaybackSpeed(playbackSpeed);
                // If the user has manually changed the playback speed, the whitelist has already been applied.
                // If there is a videoId on the map, it will be removed.
                synchronized (ignoredPlaybackSpeedVideoIds) {
                    ignoredPlaybackSpeedVideoIds.remove(videoId);
                }
            }

            if (PatchStatus.VideoPlayback()) {
                BooleanSetting rememberPlaybackSpeedLastSelectedSetting = isShorts
                        ? Settings.REMEMBER_PLAYBACK_SPEED_SHORTS_LAST_SELECTED
                        : Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED;
                FloatSetting playbackSpeedSetting = isShorts
                        ? DEFAULT_PLAYBACK_SPEED_SHORTS
                        : DEFAULT_PLAYBACK_SPEED;
                BooleanSetting showToastSetting = isShorts
                        ? Settings.REMEMBER_PLAYBACK_SPEED_SHORTS_LAST_SELECTED_TOAST
                        : Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED_TOAST;

                if (rememberPlaybackSpeedLastSelectedSetting.get()) {
                    // With the 0.05x menu, if the speed is set by a patch to higher than 2.0x
                    // then the menu will allow increasing without bounds but the max speed is
                    // still capped to 8.0x.
                    playbackSpeed = Math.min(playbackSpeed, CustomPlaybackSpeedPatch.PLAYBACK_SPEED_MAXIMUM);

                    // Prevent toast spamming if using the 0.05x adjustments.
                    // Show exactly one toast after the user stops interacting with the speed menu.
                    final long now = System.currentTimeMillis();
                    lastTimeSpeedChanged = now;

                    final float finalPlaybackSpeed = playbackSpeed;
                    Utils.runOnMainThreadDelayed(() -> {
                        if (lastTimeSpeedChanged != now) {
                            // The user made additional speed adjustments and this call is outdated.
                            return;
                        }
                        if (playbackSpeedSetting.get() == finalPlaybackSpeed) {
                            // User changed to a different speed and immediately changed back.
                            // Or the user is going past 8.0x in the glitched out 0.05x menu.
                            return;
                        }
                        playbackSpeedSetting.save(finalPlaybackSpeed);

                        if (showToastSetting.get()) {
                            Utils.showToastShort(str(isShorts ? "revanced_remember_playback_speed_toast_shorts" : "revanced_remember_playback_speed_toast", (finalPlaybackSpeed + "x")));
                        }
                    }, TOAST_DELAY_MILLISECONDS);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "userSelectedPlaybackSpeed failure", ex);
        }
    }

    /**
     * Called when user sets audio pitch.
     *
     * @param playbackAudioPitch The playback audio pitch the user selected
     */
    public static void userSelectedPlaybackAudioPitch(float playbackAudioPitch) {
        try {
            if (!Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED.get()) {
                return;
            }
            playbackAudioPitch = Math.min(playbackAudioPitch, CustomPlaybackSpeedPatch.PLAYBACK_SPEED_MAXIMUM);

            final long now = System.currentTimeMillis();
            lastTimePitchChanged = now;

            final float finalPlaybackAudioPitch = playbackAudioPitch;
            Utils.runOnMainThreadDelayed(() -> {
                if (lastTimePitchChanged != now) {
                    return;
                }
                if (DEFAULT_PLAYBACK_AUDIO_PITCH.get() == finalPlaybackAudioPitch) {
                    return;
                }
                DEFAULT_PLAYBACK_AUDIO_PITCH.save(finalPlaybackAudioPitch);

                if (Settings.REMEMBER_PLAYBACK_SPEED_LAST_SELECTED_TOAST.get()) {
                    Utils.showToastShort(str("revanced_remember_playback_audio_pitch_toast",
                            String.format(java.util.Locale.US, "%.2fx", finalPlaybackAudioPitch)));
                }
            }, TOAST_DELAY_MILLISECONDS);
        } catch (Exception ex) {
            Logger.printException(() -> "userSelectedPlaybackAudioPitch failure", ex);
        }
    }

    /**
     * Audio pitch override called on new video.
     */
    public static float getPlaybackAudioPitchOverride() {
        if (newAudioStarted) {
            newAudioStarted = false;

            final float defaultAudioPitch = DEFAULT_PLAYBACK_AUDIO_PITCH.get();
            if (DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC && defaultAudioPitch != 1.0f) {
                if (isMusic(videoId)) {
                    Logger.printDebug(() -> "Overriding music audio pitch to 1.0x: " + videoId);
                    return 1.0f;
                }
            }

            if (defaultAudioPitch > 0) {
                return defaultAudioPitch;
            }
        }

        return -2.0f;
    }

    /**
     * Applies a completed music request on the main thread.
     * Results for stale videos and videos whose speed was changed by the user are ignored.
     */
    public static void musicRequestCompleted(String videoId) {
        Utils.runOnMainThread(() -> {
            if (!videoId.equals(PlaybackSpeedPatch.videoId)
                    || userChangedSpeedForCurrentVideo || liveStreamUserSpeed > 0) {
                return;
            }

            synchronized (ignoredPlaybackSpeedVideoIds) {
                if (!ignoredPlaybackSpeedVideoIds.containsKey(videoId)) {
                    lastSelectedPlaybackSpeed = 1.0f;
                    liveStreamReadinessSpeed = 0;
                    ignoredPlaybackSpeedVideoIds.put(videoId, lastSelectedPlaybackSpeed);

                    VideoInformation.setPlaybackSpeed(lastSelectedPlaybackSpeed);
                    VideoInformation.overridePlaybackSpeed(lastSelectedPlaybackSpeed);

                    Logger.printDebug(() -> "Asynchronously changed playback speed to: 1.0, isMusic: true");
                }
            }
        });
    }

    private static boolean isMusic(String videoId) {
        if (DISABLE_DEFAULT_PLAYBACK_SPEED_MUSIC && !videoId.isEmpty()) {
            try {
                MusicRequest request = MusicRequest.getRequestForVideoId(videoId);
                final boolean isMusic = request != null && BooleanUtils.toBoolean(request.getStream());
                Logger.printDebug(() -> "videoId: " + videoId + ", isMusic: " + isMusic);

                return isMusic;
            } catch (Exception ex) {
                Logger.printException(() -> "getMusicRequest failure", ex);
            }
        }

        return false;
    }
}
