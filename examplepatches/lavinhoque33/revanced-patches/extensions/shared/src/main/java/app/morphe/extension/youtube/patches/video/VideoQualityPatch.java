/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-11-20
 * Modified by lavinhoque33, 2026-11-23
 * Modified by lavinhoque33, 2026-11-28
 * Modified by lavinhoque33, 2026-11-29
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.video;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.shared.RootView.isShortsActive;

import androidx.annotation.Nullable;

import com.google.protobuf.MessageLite;
import java.util.Map;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.innertube.ClientAbrStateOuterClass.ClientAbrState;

import com.google.android.libraries.youtube.innertube.model.media.FormatStreamModel;
import com.google.android.libraries.youtube.innertube.model.media.VideoQuality;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.overlaybutton.VideoQualityDialogButton;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.VideoUtils;
import j$.util.Optional;

@SuppressWarnings({"rawtypes", "unused", "UnnecessaryBoxing"})
public class VideoQualityPatch {

    /**
     * Interface implemented by YouTube's obfuscated video-quality model.
     *
     * The model class is renamed in YouTube 21.04, so extension methods must use this stable
     * interface instead of the pre-21.04 concrete class descriptor.
     */
    public interface VideoQualityInterface {
        String patch_getQualityName();
        int patch_getResolution();
    }

    /**
     * Interface to use obfuscated methods.
     */
    public interface VideoQualityMenuInterface {
        void patch_setQuality(VideoQualityInterface quality);
    }

    /** Implemented only on a menu with a matched native adaptive policy route. */
    public interface AutomaticVideoQualityMenu extends VideoQualityMenuInterface {
        void patch_setAutomaticQuality();
    }

    /**
     * Video resolution of the automatic quality option.
     */
    public static final int AUTOMATIC_VIDEO_QUALITY_VALUE = -2;

    private static final IntegerSetting shortsQualityMobile = Settings.DEFAULT_VIDEO_QUALITY_MOBILE_SHORTS;
    private static final IntegerSetting shortsQualityWifi = Settings.DEFAULT_VIDEO_QUALITY_WIFI_SHORTS;
    private static final IntegerSetting videoQualityMobile = Settings.DEFAULT_VIDEO_QUALITY_MOBILE;
    private static final IntegerSetting videoQualityWifi = Settings.DEFAULT_VIDEO_QUALITY_WIFI;

    /**
     * 'Advanced' video quality setting, used when the user selects a quality from the quality menu.
     */
    private static final int VIDEO_QUALITY_SETTING_ADVANCED_MENU = 3;

    /**
     * Names of the stock video quality settings that the quality menu presets are. 'Auto' is the unknown setting.
     */
    private static final String PRESET_NAME_AUTOMATIC = "VIDEO_QUALITY_SETTING_UNKNOWN";
    private static final String PRESET_NAME_ADVANCED_MENU = "VIDEO_QUALITY_SETTING_ADVANCED_MENU";

    /**
     * ID of the video whose quality was selected by the user, and the resolution selected.
     * The video ID is used, because a player reload starts the same video again.
     */
    private static volatile String userSelectedQualityVideoId = "";
    private static volatile int userSelectedQualityResolution = AUTOMATIC_VIDEO_QUALITY_VALUE;
    /**
     * If the quality selected by the user is one of the stock presets ('Auto', 'Higher picture quality'
     * or 'Data saver') instead of a resolution, so YouTube must keep choosing the quality by the preset.
     */
    private static volatile boolean userSelectedQualityPreset;
    @Nullable
    private static volatile VideoQualityInterface overlayQualityChoice;

    @Nullable
    private static volatile String lastOfferedQualityFitLog;

    // Native preset dispatch is synchronous even when its playback work is queued.
    @Nullable
    private static volatile Thread overlayAutoDispatchThread;
    private static boolean overlayAutoDispatched;

    /**
     * ID of the video whose buffered video is cleared once the player sets the quality
     * selected by the user, or an empty string.
     */
    private static volatile String clearVideoBufferVideoId = "";

    private static void setUserSelectedQuality(int resolution) {
        overlayQualityChoice = null;
        userSelectedQualityPreset = false;
        userSelectedQualityResolution = resolution;
        userSelectedQualityVideoId = VideoInformation.getVideoId();
        // Clearing a live stream's short buffer forces it to catch up with the live edge.
        clearVideoBufferVideoId = VideoInformation.getLiveStreamState() ? "" : userSelectedQualityVideoId;
    }

    /**
     * @return If the user selected the quality of the current video.
     */
    private static boolean isQualitySelectedByUser() {
        String videoId = VideoInformation.getVideoId();
        return !videoId.isEmpty() && videoId.equals(userSelectedQualityVideoId);
    }

    /**
     * The available qualities of the current video.
     */
    @Nullable
    private static VideoQualityInterface[] currentQualities;

    /**
     * Quality displayed by the timestamp menu, including its last explicit selection.
     * The overlay instead uses the quality reported by the native player.
     */
    @Nullable
    private static VideoQualityInterface currentQuality;

    @Nullable
    private static VideoQualityInterface effectiveQuality;

    /**
     * The current VideoQualityMenuInterface, set during setVideoQuality.
     */
    @Nullable
    private static VideoQualityMenuInterface currentMenuInterface;

    @Nullable
    public static VideoQualityInterface[] getCurrentQualities() {
        return currentQualities;
    }

    @Nullable
    public static VideoQualityInterface getCurrentQuality() {
        return currentQuality;
    }

    @Nullable
    public static VideoQualityInterface getEffectiveQuality() {
        return effectiveQuality;
    }

    @Nullable
    public static VideoQualityMenuInterface getCurrentMenuInterface() {
        return currentMenuInterface;
    }

    @Nullable
    public static VideoQualityInterface getOverlayQualityChoice() {
        return isQualitySelectedByUser() ? overlayQualityChoice : null;
    }

    /**
     * Apply the selection only to the player and quality list that opened the dialog.
     */
    public static boolean applyOverlayQuality(
            String videoId, VideoQualityInterface[] qualities, VideoQualityMenuInterface menu, int index) {
        if (videoId.isEmpty() || !VideoInformation.getVideoId().equals(videoId)
                || qualities != currentQualities || menu != currentMenuInterface
                || index < 0 || index >= qualities.length) {
            // The dialog can outlive a video or a replacement quality menu.
            return false;
        }

        VideoQualityInterface selected = qualities[index];
        int resolution = selected.patch_getResolution();
        if (resolution == AUTOMATIC_VIDEO_QUALITY_VALUE) {
            if (!(menu instanceof AutomaticVideoQualityMenu adaptiveMenu)
                    || !applyOverlayAutomaticQuality(adaptiveMenu, selected)) {
                return false;
            }
        } else if (resolution > 0) {
            setUserSelectedQuality(resolution);
            menu.patch_setQuality(selected);
            if (!VideoInformation.getVideoId().equals(videoId) || currentMenuInterface != menu) {
                return false;
            }
            overlayQualityChoice = selected;
        } else {
            return false;
        }

        if (shouldRememberVideoQuality()) {
            saveDefaultQuality(resolution);
        }
        Logger.printDebug(() -> "Overlay video quality selected: " + resolution);
        return true;
    }

    private static boolean applyOverlayAutomaticQuality(
            AutomaticVideoQualityMenu menu, VideoQualityInterface auto) {
        if (overlayAutoDispatchThread != null) {
            return false;
        }

        String previousVideoId = userSelectedQualityVideoId;
        int previousResolution = userSelectedQualityResolution;
        boolean previousPreset = userSelectedQualityPreset;
        String previousBufferVideoId = clearVideoBufferVideoId;
        VideoQualityInterface previousChoice = overlayQualityChoice;

        // Native code can query RVX policy during dispatch. Do not reapply the manual
        // default there, and restore the previous selection if no preset was dispatched.
        setUserSelectedQuality(AUTOMATIC_VIDEO_QUALITY_VALUE);
        userSelectedQualityPreset = true;
        overlayQualityChoice = auto;
        overlayAutoDispatched = false;
        overlayAutoDispatchThread = Thread.currentThread();
        try {
            menu.patch_setAutomaticQuality();
            return overlayAutoDispatched && overlayQualityChoice == auto;
        } finally {
            overlayAutoDispatchThread = null;
            if (!overlayAutoDispatched && overlayQualityChoice == auto) {
                userSelectedQualityVideoId = previousVideoId;
                userSelectedQualityResolution = previousResolution;
                userSelectedQualityPreset = previousPreset;
                clearVideoBufferVideoId = previousBufferVideoId;
                overlayQualityChoice = previousChoice;
            }
        }
    }

    /** Injection point after stock dispatches a preset to the active playback engine. */
    public static void onAutomaticQualityDispatched() {
        if (overlayAutoDispatchThread == Thread.currentThread()) {
            overlayAutoDispatched = true;
        }
    }

    /**
     * Injection point, when the player is asked to apply a quality preset of the stock quality menus:
     * 'Auto', 'Higher picture quality' or 'Data saver'. The stock menus select presets with a stock
     * command, so the hooks of the explicit resolutions never run for them.
     * <p>
     * Without a mark, the default quality takes the place of the preset as the quality last selected,
     * and the 'Advanced' setting replaces the preset in the requests, so the default quality overrides the pick.
     * The preset is the choice of the user for the current video only: the next video starts with
     * the default quality again.
     * <p>
     * With 'Remember video quality changes' on, 'Auto' is saved as the default quality like it is
     * when selected in the quality list. 'Higher picture quality' and 'Data saver' have no resolution
     * to save, so they leave the saved default quality unchanged.
     * <p>
     * The preset is marked before the native code applies it, because the native code
     * asks for the quality last selected while it applies the preset.
     *
     * @param preset Stock video quality setting the player applies.
     */
    public static void onPresetQualitySelected(Enum<?> preset) {
        try {
            if (overlayAutoDispatchThread == Thread.currentThread()) {
                // The overlay dispatches 'Auto' itself and has marked it already.
                return;
            }

            final String presetName = preset.name();
            if (PRESET_NAME_ADVANCED_MENU.equals(presetName)) {
                // 'Advanced' opens the quality list, the quality is selected there.
                return;
            }

            setUserSelectedQuality(AUTOMATIC_VIDEO_QUALITY_VALUE);
            userSelectedQualityPreset = true;
            if (PRESET_NAME_AUTOMATIC.equals(presetName) && shouldRememberVideoQuality()) {
                saveDefaultQuality(AUTOMATIC_VIDEO_QUALITY_VALUE);
            }

            Logger.printDebug(() -> "Quality preset selected: " + presetName);
        } catch (Exception ex) {
            Logger.printException(() -> "onPresetQualitySelected failure", ex);
        }
    }

    /**
     * Applies a quality picked in the custom quality menu, used by the timestamp and the Shorts quality menus.
     * <p>
     * The custom menu calls the native quality setter itself, so the hooks of the stock flyout items
     * that mark a selection by the user never run. Without the mark, a default quality takes the place
     * of the pick as the quality last selected, so the first pick has no effect until the stock menu is used.
     * The pick is marked before the native call, because the native code asks for the quality last selected
     * while it applies the pick.
     *
     * @param videoId Video the menu was opened for.
     * @return If the quality was applied, false if the menu outlived its video.
     */
    public static boolean applyCustomMenuQuality(
            String videoId, VideoQualityInterface selected, VideoQualityMenuInterface menu) {
        if (!VideoInformation.getVideoId().equals(videoId)) {
            // The qualities of the menu belong to a previous video.
            return false;
        }

        final int resolution = selected.patch_getResolution();
        setUserSelectedQuality(resolution);
        if (shouldRememberVideoQuality()) {
            saveDefaultQuality(resolution);
        }

        menu.patch_setQuality(selected);
        setCurrentQuality(selected);
        Logger.printDebug(() -> "Custom menu video quality selected: " + resolution);
        return true;
    }

    public static void setCurrentQuality(VideoQualityInterface updatedCurrentQuality) {
        try {
            if (updatedCurrentQuality.patch_getResolution() != AUTOMATIC_VIDEO_QUALITY_VALUE
                    && (currentQuality == null || currentQuality != updatedCurrentQuality)) {
                currentQuality = updatedCurrentQuality;
                updateQualityString(updatedCurrentQuality.patch_getQualityName());
                Logger.printDebug(() -> "Current quality changed to: " + updatedCurrentQuality);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setCurrentQuality failed", ex);
        }
    }

    public static boolean shouldRememberVideoQuality() {
        if (!PatchStatus.VideoPlayback()) {
            return false;
        }
        BooleanSetting preference = isShortsActive()
                ? Settings.REMEMBER_VIDEO_QUALITY_SHORTS_LAST_SELECTED
                : Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED;
        return preference.get();
    }

    public static int getDefaultQualityResolution() {
        if (!PatchStatus.VideoPlayback()) {
            return AUTOMATIC_VIDEO_QUALITY_VALUE;
        }
        final boolean isShorts = isShortsActive();
        IntegerSetting preference = Utils.getNetworkType() == Utils.NetworkType.MOBILE
                ? (isShorts ? shortsQualityMobile : videoQualityMobile)
                : (isShorts ? shortsQualityWifi : videoQualityWifi);
        return preference.get();
    }

    public static void saveDefaultQuality(int qualityResolution) {
        final boolean isShorts = isShortsActive();
        String networkTypeMessage;
        IntegerSetting qualitySetting;
        if (Utils.getNetworkType() == Utils.NetworkType.MOBILE) {
            networkTypeMessage = str("revanced_remember_video_quality_mobile");
            qualitySetting = isShorts ? shortsQualityMobile : videoQualityMobile;
        } else {
            networkTypeMessage = str("revanced_remember_video_quality_wifi");
            qualitySetting = isShorts ? shortsQualityWifi : videoQualityWifi;
        }

        if (qualitySetting.get() == qualityResolution) {
            // User clicked the same video quality as the current video,
            // or changed between 1080p Premium and non-Premium.
            return;
        }
        qualitySetting.save(qualityResolution);

        BooleanSetting showToastSetting = isShorts
                ? Settings.REMEMBER_VIDEO_QUALITY_SHORTS_LAST_SELECTED_TOAST
                : Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED_TOAST;

        if (showToastSetting.get()) {
            String qualityLabel = qualityResolution == AUTOMATIC_VIDEO_QUALITY_VALUE
                    ? str("video_quality_quick_menu_auto_toast")
                    : qualityResolution + "p";
            Utils.showToastShort(str(
                    isShorts
                            ? "revanced_remember_video_quality_toast_shorts"
                            : "revanced_remember_video_quality_toast",
                    networkTypeMessage,
                    qualityLabel)
            );
        }
    }

    /**
     * Injection point.
     * <p>
     * Called when a video is opened, before it starts.
     *
     * @return If the video must not be opened, always false.
     */
    public static boolean onVideoIntentLoaded(Map<Object, Object> playbackStartDescriptorMap, String videoId) {
        if (!userSelectedQualityVideoId.equals(videoId)) {
            // Another video is opened. The video ID of the player is updated only once
            // the video starts, so the quality selected for the current video
            // would otherwise be used when the other video starts.
            userSelectedQualityVideoId = "";
            userSelectedQualityPreset = false;
            overlayQualityChoice = null;
        }
        return false;
    }

    /**
     * Injection point.
     * <p>
     * Overrides the initial video quality to not follow the 'Video quality preferences' in YouTube settings.
     * (e.g. 'Auto (recommended)' - 360p/480p, 'Higher picture quality' - 720p/1080p...)
     * If the maximum video quality available is 1080p and the default video quality is 2160p,
     * 1080p is used as an initial video quality.
     * <p>
     * Called before {@link #newVideoStarted()}.
     */
    public static Optional getInitialVideoQuality(Optional optional) {
        // YouTube can reload the video after the user selects a quality, such as when
        // the selected quality needs another codec. The reload has no initial quality,
        // or a copy of the default quality used when the video started.
        // The video ID of the player is updated only once the video starts, so the selected
        // quality is not used once the player response of another video is received,
        // such as the next video of the autoplay.
        if (isQualitySelectedByUser() && VideoInformation.getPlayerResponseVideoId()
                .equals(VideoInformation.getVideoId())) {
            final int selectedResolution = userSelectedQualityResolution;
            Logger.printDebug(() -> "initialVideoQuality selected by the user: " + selectedResolution);
            // With 'Auto' or another quality preset selected, YouTube chooses the quality.
            return selectedResolution > 0
                    ? Optional.of(selectedResolution)
                    : Optional.empty();
        }

        if (PatchStatus.VideoPlayback()) {
            final int preferredQuality = getDefaultQualityResolution();
            if (preferredQuality != AUTOMATIC_VIDEO_QUALITY_VALUE) {
                Logger.printDebug(() -> "initialVideoQuality: " + preferredQuality);
                // In IDE, 'Integer.valueOf()' is marked with unnecessary boxing, but unpatched YouTube uses this method.
                return Optional.of(Integer.valueOf(preferredQuality));
            }
        }
        return optional;
    }

    /**
     * Injection point.
     * <p>
     * The initial video quality is only used when the video starts. While the video plays,
     * the player and the SABR requests use the quality last selected in the quality menu,
     * and without one the quality is chosen automatically (such as 720p for the size of the player).
     * The default quality is used as the quality last selected, until the user selects a quality.
     * With some accounts the quality last selected is used only for the video it was selected for,
     * so the default quality is then used as if it was selected for the current video.
     *
     * @return The resolution to use as the quality last selected,
     *         or -1 to use the quality last selected in the quality menu.
     */
    public static int getLastSelectedVideoQuality() {
        try {
            if (isQualitySelectedByUser()) {
                return -1;
            }

            final int preferredQuality = getDefaultQualityResolution();
            return preferredQuality == AUTOMATIC_VIDEO_QUALITY_VALUE
                    ? -1
                    : getAvailableQualityResolution(preferredQuality);
        } catch (Exception ex) {
            Logger.printException(() -> "getLastSelectedVideoQuality failure", ex);
            return -1;
        }
    }

    /**
     * @return The resolution the SABR requests must keep: the quality selected by the user
     *         for the current video, otherwise the default quality.
     *         -1 to send the requests unchanged, with 'Auto' selected or no default quality.
     */
    private static int getStickyVideoQuality() {
        if (isQualitySelectedByUser()) {
            final int selectedResolution = userSelectedQualityResolution;
            return selectedResolution > 0 ? selectedResolution : -1;
        }

        return getLastSelectedVideoQuality();
    }

    /**
     * Injection point.
     * <p>
     * The server chooses the quality of SABR streams from the client ABR state sent with each request.
     * The first request of a video sends the initial video quality as the sticky resolution,
     * but the requests sent while the video plays have none, so the server can switch to another quality,
     * such as a lower one for the size of the player or in power saving mode.
     * The quality is sent as if the user just selected it, in every request.
     *
     * @return The client ABR state with the video quality, or null to keep the original.
     */
    @Nullable
    public static byte[] overrideClientAbrState(@Nullable MessageLite clientAbrState) {
        try {
            if (clientAbrState == null) {
                return null;
            }

            final int resolution = getStickyVideoQuality();
            if (resolution < 0) {
                return null;
            }

            ClientAbrState state = ClientAbrState.parseFrom(clientAbrState.toByteArray());
            ClientAbrState.Builder builder = state.toBuilder()
                    .setStickyResolution(resolution)
                    .setVideoQualitySetting(VIDEO_QUALITY_SETTING_ADVANCED_MENU)
                    .setLastManualSelectedResolution(resolution)
                    .setPowerSaveMode(false);

            if (!state.hasLastManualSelectedResolution()) {
                // No quality was selected in the quality menu, so it was selected just now
                // and it is the quality that is playing.
                builder.setTimeSinceLastManualFormatSelectionMs(0)
                        .setLastManualDirection(0);
            }

            // The server does not choose a quality above the size of the player.
            // The resolution is the short side of the video, so it is compared with the short side of the player.
            if (state.hasClientViewportWidth() && state.hasClientViewportHeight()) {
                final int width = state.getClientViewportWidth();
                final int height = state.getClientViewportHeight();
                final int shortSide = Math.min(width, height);
                if (shortSide > 0 && shortSide < resolution) {
                    builder.setClientViewportWidth((int) Math.ceil((double) width * resolution / shortSide))
                            .setClientViewportHeight((int) Math.ceil((double) height * resolution / shortSide));
                }
            }

            return builder.build().toByteArray();
        } catch (Exception ex) {
            Logger.printException(() -> "overrideClientAbrState failure", ex);
            return null;
        }
    }

    /**
     * The quality last selected is used as the only quality allowed by the player.
     * If the video does not have it, all lower qualities are allowed and
     * the player chooses one of them automatically, such as 720p for the size of the player.
     * <p>
     * The player lists the qualities of the video only after it chose the first formats, which it chooses
     * with the quality last selected. Until then the video formats tell what the video offers, otherwise a
     * default quality above the video (1440p for a 1080p video) is used as is, and the video starts in
     * the quality the player chooses automatically until the next request.
     *
     * @return The highest quality of the current video that is not above the preferred quality,
     *         or the preferred quality if the qualities of the video are not known at all
     *         or all of them are above it (the player then uses the lowest quality).
     */
    private static int getAvailableQualityResolution(int preferredQuality) {
        VideoQualityInterface[] qualities = currentQualities;
        if (qualities != null) {
            // Ordered from largest to smallest, with index 0 being 'Auto'.
            for (VideoQualityInterface quality : qualities) {
                final int resolution = quality.patch_getResolution();
                if (resolution != AUTOMATIC_VIDEO_QUALITY_VALUE && resolution <= preferredQuality) {
                    return resolution;
                }
            }
            return preferredQuality;
        }

        return getOfferedQualityResolution(preferredQuality);
    }

    /**
     * @return The highest quality the video formats of the video that is loading offer that is not above
     *         the preferred quality, or the preferred quality if the formats were not seen.
     */
    private static int getOfferedQualityResolution(int preferredQuality) {
        // The video ID of the player is updated only once the video starts.
        int[] offered = AvailableVideoResolutions.get(VideoInformation.getPlayerResponseVideoId());
        if (offered == null) {
            offered = AvailableVideoResolutions.get(VideoInformation.getVideoId());
        }
        if (offered == null) {
            return preferredQuality;
        }

        final int fitted = AvailableVideoResolutions.fit(offered, preferredQuality);
        if (fitted != preferredQuality) {
            logOfferedQualityFit(preferredQuality, fitted);
        }
        return fitted;
    }

    /**
     * The quality last selected is asked for many times while a video loads, so each decision is logged once.
     */
    private static void logOfferedQualityFit(int preferredQuality, int fitted) {
        final String message = "Default quality " + preferredQuality + " is not offered by "
                + VideoInformation.getPlayerResponseVideoId() + ", using: " + fitted;
        if (!message.equals(lastOfferedQualityFitLog)) {
            lastOfferedQualityFitLog = message;
            Logger.printDebug(() -> message);
        }
    }

    /**
     * Compatibility bridge for the legacy YouTube quality model.
     *
     * The 20.51 callback passes a {@code VideoQuality[]} array. Arrays are invariant, so the
     * legacy bytecode must not invoke the interface-array overload directly. The legacy model is
     * made to implement {@link VideoQualityInterface} by the patcher before this bridge runs.
     */
    public static int setVideoQuality(VideoQuality[] qualities, VideoQualityMenuInterface menu, int originalQualityIndex) {
        VideoQualityInterface[] interfaceQualities = new VideoQualityInterface[qualities.length];
        for (int i = 0; i < qualities.length; i++) {
            interfaceQualities[i] = (VideoQualityInterface) qualities[i];
        }
        return setVideoQuality(interfaceQualities, menu, originalQualityIndex);
    }

    /**
     * Injection point.
     * <p>
     * The default quality is used as the initial quality of the video, so the quality
     * chosen by YouTube is always used and this only keeps the current qualities.
     *
     * @param qualities Video qualities available, ordered from largest to smallest, with index 0 being the 'automatic' value of -2
     * @param originalQualityIndex quality index to use, as chosen by YouTube
     */
    public static int setVideoQuality(VideoQualityInterface[] qualities, VideoQualityMenuInterface menu, int originalQualityIndex) {
        try {
            Utils.verifyOnMainThread();
            currentMenuInterface = menu;

            if (currentQualities == null || !Arrays.equals(currentQualities, qualities)) {
                currentQualities = qualities;
                Logger.printDebug(() -> "VideoQualities: " + Arrays.toString(currentQualities));
            }

            // This value may sometimes be -1 if the client is spoofed as a 'TV' or 'MWEB':
            // Exception: length=8; index=-1
            // java.lang.ArrayIndexOutOfBoundsException: length=8; index=-1
            // On extremely slow internet connections the index can initially be -1
            VideoQualityInterface updatedCurrentQuality = qualities[Math.max(0, originalQualityIndex)];
            if (updatedCurrentQuality.patch_getResolution() != AUTOMATIC_VIDEO_QUALITY_VALUE) {
                effectiveQuality = updatedCurrentQuality;
                VideoQualityDialogButton.onEffectiveQualityChanged();
                setCurrentQuality(updatedCurrentQuality);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setVideoQuality failure", ex);
        }
        return originalQualityIndex;
    }

    /**
     * Injection point.
     * The old flyout is used in Shorts videos, but is sometimes also used in regular videos:
     * The player flyout opened before JavaScript was executed.
     *
     * @param userSelectedQualityIndex Element index of {@link #currentQualities}.
     */
    public static void userChangedQualityInOldFlyout(int userSelectedQualityIndex) {
        try {
            if (currentQualities == null) {
                Logger.printDebug(() -> "Cannot save default quality, qualities is null");
                // The resolution is not known, so a reload uses the quality saved by YouTube.
                setUserSelectedQuality(AUTOMATIC_VIDEO_QUALITY_VALUE);
                return;
            }
            final int resolution = currentQualities[userSelectedQualityIndex].patch_getResolution();
            setUserSelectedQuality(resolution);

            if (shouldRememberVideoQuality()) {
                saveDefaultQuality(resolution);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "userChangedQualityInOldFlyout failure", ex);
        }
    }

    /**
     * Injection point.
     *
     * @param videoResolution Human readable resolution: 480, 720, 1080.
     */
    public static void userChangedQualityInNewFlyout(int videoResolution) {
        setUserSelectedQuality(videoResolution);
        if (shouldRememberVideoQuality()) {
            Utils.verifyOnMainThread();
            saveDefaultQuality(videoResolution);
        }
    }

    /**
     * Injection point.
     */
    public static void newVideoStarted() {
        Utils.verifyOnMainThread();

        Logger.printDebug(() -> "newVideoStarted");
        currentQualities = null;
        currentQuality = null;
        effectiveQuality = null;
        currentMenuInterface = null;

        // Clear both labels until the native player reports the new video's quality.
        updateQualityString(null);
        VideoQualityDialogButton.onEffectiveQualityChanged();
    }

    /**
     * Injection point.
     */
    public static void updateQualityString(@Nullable String qualityName) {
        VideoUtils.updateQualityString(qualityName);
    }

    /**
     * Injection point.
     * <p>
     * Sometimes, the int value and the string value for the video quality are different:
     * Label: 360p, Value: 480
     * Label: 480p, Value: 720
     * Label: 1080p, Value: 1440
     * Label: 1440p, Value: 2160
     * <p>
     * The easiest way to solve this is to parse the quality label.
     */
    public static int fixVideoQualityResolution(String label, int quality) {
        if (quality > 0 && label != null && !label.startsWith(String.valueOf(quality))) {
            try {
                int suffixIndex = StringUtils.indexOfAny(label, "p", "s");
                if (suffixIndex > -1) {
                    int fixedQuality = Integer.parseInt(StringUtils.substring(label, 0, suffixIndex));
                    Logger.printDebug(() -> "Changing wrong quality resolution from: " +
                            quality + " (" + label + ") to: " + fixedQuality + " (" + label + ")");
                    return fixedQuality;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "fixVideoQualityResolution failed", ex);
            }
        }

        return quality;
    }

    /**
     * Injection point.
     * <p>
     * When streaming data is spoofed as 'TV' or 'MWEB' by the 'Spoof streaming data' patch,
     * both '1080p' and '1080p60' appear in the video quality flyout menu.
     * To avoid user confusion, '1080p' is removed when both '1080p' and '1080p60' are available.
     * <p>
     *
     * @param streams Format streams available, ordered from largest to smallest.
     * @return Patched format streams.
     */
    public static List<FormatStreamModel> removeLowFpsVideoQualities(List<FormatStreamModel> streams) {
        if (streams != null && streams.size() > 2) {
            try {
                int previousQualityFps = -1;
                int previousQualityResolution = -1;

                for (int i = streams.size() - 1; i >= 0; i--) {
                    var stream = streams.get(i);

                    // 1080, 720, 360..
                    int qualityResolution = stream.patch_getResolution();
                    // Skip 'Auto' (-2)
                    if (qualityResolution < 0) continue;

                    // 1080p, 1080p60, 1080p HDR...
                    String qualityName = stream.patch_getQualityName();
                    if (qualityName == null) continue;
                    if (qualityName.contains("Premium")) {
                        // Skip '1080p Premium'
                        continue;
                    }

                    // 1 .. 60
                    final int qualityFps = stream.patch_getFps();

                    // If the resolution of the previous index and the resolution of the current index are the same,
                    // the resolution with the lower fps is removed.
                    if (previousQualityResolution == qualityResolution) {
                        int finalPreviousQualityResolution = previousQualityResolution;
                        int finalPreviousQualityFps = previousQualityFps;
                        if (previousQualityFps > qualityFps) {
                            streams.remove(i);
                            Logger.printDebug(() -> "Higher fps video quality already exists: " + finalPreviousQualityResolution + " (" + finalPreviousQualityFps + "fps), removes lower fps video quality: " + qualityResolution + " (" + qualityFps + "fps)");
                        } else if (previousQualityFps < qualityFps) {
                            streams.remove(i + 1);
                            Logger.printDebug(() -> "Higher fps video quality already exists: " + qualityResolution + " (" + qualityFps + "fps), removes lower fps video quality: " + finalPreviousQualityResolution + " (" + finalPreviousQualityFps + "fps)");
                        }
                    } else { // Otherwise, save fps and resolution in fields.
                        previousQualityFps = qualityFps;
                        previousQualityResolution = qualityResolution;
                    }
                }
            } catch (Exception ex) {
                Logger.printException(() -> "removeLowFpsVideoQualities failure", ex);
            }
        }

        return streams;
    }

    /**
     * @return If a default quality is set, so YouTube must not choose the quality automatically.
     */
    private static boolean isDefaultQualitySet() {
        return getDefaultQualityResolution() != AUTOMATIC_VIDEO_QUALITY_VALUE;
    }

    /**
     * @return If the user selected a quality preset for the video, so the preset is applied.
     */
    private static boolean isPresetSelectedByUser(@Nullable String videoId) {
        return userSelectedQualityPreset && videoId != null && !videoId.isEmpty()
                && videoId.equals(userSelectedQualityVideoId);
    }

    /**
     * Injection point.
     * <p>
     * Overrides the 'Video quality preferences' in YouTube settings with the setting
     * used when the user selects a quality from the quality menu, so neither the device
     * nor the SABR server choose the quality automatically (such as with 'Data saver').
     * <p>
     * Not overridden for a video whose quality the user set to a preset of the quality menu.
     *
     * @return If the 'Advanced' video quality setting is used.
     */
    public static boolean useAdvancedVideoQualitySetting(@Nullable String videoId) {
        return !isPresetSelectedByUser(videoId) && isDefaultQualitySet();
    }

    /**
     * Injection point.
     * <p>
     * When the quality changes, the player keeps playing the video already buffered and
     * plays the new quality only after it. Shorts are often buffered entirely when they open,
     * so the quality selected for a Short is not played, not even when the Short loops.
     * So the buffered video is cleared the first time the player sets the video formats
     * after the user selected the quality of the current video.
     *
     * @return If the buffered video is cleared.
     */
    public static boolean clearVideoBufferOnQualityChange(boolean original) {
        final String videoId = clearVideoBufferVideoId;
        if (videoId.isEmpty()) {
            return original;
        }

        clearVideoBufferVideoId = "";
        // Not cleared if another video started before the player set the selected quality.
        return original || videoId.equals(VideoInformation.getVideoId());
    }
}
