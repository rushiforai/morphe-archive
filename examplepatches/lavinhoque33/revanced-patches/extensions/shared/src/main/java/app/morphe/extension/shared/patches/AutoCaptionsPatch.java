/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to Morphe contributions.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches;

import android.os.SystemClock;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoInformation;

@SuppressWarnings("unused")
public final class AutoCaptionsPatch {

    /**
     * Automatic-caption behavior available in YouTube 20.26 and later.
     */
    public enum AutoCaptionsStyle {
        BOTH_ENABLED,
        BOTH_DISABLED,
        WITH_VOLUME_ONLY,
        WITHOUT_VOLUME_ONLY,
        /**
         * Only for the Shorts: the same as the style of the regular videos.
         */
        INHERIT;

        boolean showsCaptionsWhileMuted() {
            return this == BOTH_ENABLED || this == WITHOUT_VOLUME_ONLY;
        }
    }

    private static final AtomicLong captionGuardUntil = new AtomicLong(Long.MAX_VALUE);

    /**
     * Reason of a caption track selection, when YouTube selects the track itself
     * because the caption tracks of a video are loaded. The selections of the user have other reasons.
     */
    private static final int SELECTION_REASON_TRACKS_LOADED = 2;

    /**
     * Reason of a caption track selection, when YouTube turns the captions on or off
     * because the volume is muted or unmuted.
     */
    private static final int SELECTION_REASON_MUTE_CHANGED = 4;

    /**
     * Reason of the caption track selection that is being applied, set on the main thread
     * before {@link #disableAutoCaptions(boolean)} is called for it.
     */
    private static int captionSelectionReason;

    /**
     * @param selectionReason Reason of the caption track selection the style is used for.
     * @return The style of the player that selects the caption track.
     */
    private static AutoCaptionsStyle getStyle(int selectionReason) {
        // The caption tracks of a Short can be loaded before its player is attached to the window.
        final boolean isOpeningShort = selectionReason == SELECTION_REASON_TRACKS_LOADED
                && VideoInformation.lastVideoIdIsShort();

        if (isOpeningShort || isShortInFront()) {
            AutoCaptionsStyle style = Settings.SHORTS_AUTO_CAPTIONS_STYLE.get();
            if (style != AutoCaptionsStyle.INHERIT) {
                return style;
            }
        }

        return Settings.AUTO_CAPTIONS_STYLE.get();
    }

    /**
     * @return If a Short is shown, and no regular video is opened over it.
     */
    private static boolean isShortInFront() {
        return ShortsPlayerState.getCurrent().isOpen()
                && !PlayerType.getCurrent().isMaximizedOrFullscreenOrPiP();
    }

    /**
     * Injection point.
     * <p>
     * The Shorts player turns captions on while it is muted, also if captions while muted are turned off
     * with {@link #disableMuteAutoCaptions()}, which is only used by the player of the regular videos.
     *
     * @param reason Reason of the caption track selection.
     * @return If the selection is ignored, and the captions stay as they are.
     */
    public static boolean ignoreCaptionSelection(int reason) {
        return reason == SELECTION_REASON_MUTE_CHANGED && !getStyle(reason).showsCaptionsWhileMuted();
    }

    /**
     * Injection point.
     */
    public static void setCaptionSelectionReason(int reason) {
        captionSelectionReason = reason;
    }

    /**
     * Injection point.
     */
    public static boolean disableAutoCaptions(boolean original) {
        AutoCaptionsStyle style = getStyle(captionSelectionReason);

        // 'Always show' overrides a manual caption-off, including after the guard window.
        if (style == AutoCaptionsStyle.BOTH_ENABLED) {
            return false;
        }

        // After the guard window (150ms), respect the user's manual CC button toggle.
        // The guard starts only when a player is created, and the Shorts reuse their player,
        // so the track that YouTube selects for every next Short is found by the reason of the selection.
        if (SystemClock.uptimeMillis() >= captionGuardUntil.get()
                && captionSelectionReason != SELECTION_REASON_TRACKS_LOADED) {
            return original;
        }

        // When a video loads, force captions on or off based on setting.
        boolean wantCaptions = style == AutoCaptionsStyle.WITH_VOLUME_ONLY;
        return !wantCaptions;
    }

    private static boolean captionsButtonStatus;

    public static boolean disableAutoCaptions() {
        return BaseSettings.DISABLE_AUTO_CAPTIONS.get() &&
                !captionsButtonStatus;
    }

    /**
     * Injection point for YouTube 20.26+ automatic captions while volume is enabled.
     *
     * @return whether automatic captions should be disabled
     */
    public static boolean disableAutoCaptionsByStyle() {
        AutoCaptionsStyle style = Settings.AUTO_CAPTIONS_STYLE.get();
        boolean disableWithVolume = style == AutoCaptionsStyle.BOTH_DISABLED ||
                style == AutoCaptionsStyle.WITHOUT_VOLUME_ONLY;

        return disableWithVolume && !captionsButtonStatus;
    }

    /**
     * Injection point for YouTube's automatic captions while the device is muted.
     * Only used by the player of the regular videos.
     *
     * @return whether muted-volume automatic captions should remain enabled
     */
    public static boolean disableMuteAutoCaptions() {
        return Settings.AUTO_CAPTIONS_STYLE.get().showsCaptionsWhileMuted();
    }

    /**
     * Injection point.
     * <p>
     * If no caption track is selected, YouTube still shows the caption track that the video marks as forced.
     *
     * @param hasForcedTrack If the audio track of the video has a forced caption track.
     * @return If the forced caption track is shown.
     */
    public static boolean showForcedCaptions(boolean hasForcedTrack) {
        return hasForcedTrack && getStyle(captionSelectionReason) != AutoCaptionsStyle.BOTH_DISABLED;
    }

    /**
     * Injection point.
     * Called before {@link #disableAutoCaptions(boolean)}.
     */
    public static void newVideoStarted() {
        captionGuardUntil.set(Long.MAX_VALUE);
    }

    /**
     * Injection point.
     * Called after {@link #disableAutoCaptions(boolean)}.
     */
    public static void videoInformationLoaded() {
        // Repeated loaded events must not re-lock a video after its initial guard expired.
        captionGuardUntil.compareAndSet(Long.MAX_VALUE, SystemClock.uptimeMillis() + 150);
    }

    public static void setCaptionsButtonStatus(boolean status) {
        captionsButtonStatus = status;
    }
}
