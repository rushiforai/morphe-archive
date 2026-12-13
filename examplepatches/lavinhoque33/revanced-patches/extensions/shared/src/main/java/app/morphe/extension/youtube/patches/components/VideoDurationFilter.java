/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5277
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.shared.utils.StringRef.str;

import androidx.annotation.Nullable;

import com.google.protobuf.InvalidProtocolBufferException;

import java.util.List;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.patches.components.BufferPhraseFilter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailBadge;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailOverlay;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Hides the videos of the home feed, the search results and the Subscriptions feed
 * that are shorter or longer than set.
 * <p>
 * The duration is the text of the length badge of the thumbnail, such as "45:41", which the classic layout and the
 * card layout of the feed both have. Live streams, Shorts, playlists and mixes have no duration, so they are not
 * hidden, and neither are the videos with a badge that is not a duration.
 * <p>
 * The model of the video of the element is read. Shorts and the other elements have none, so they are not hidden.
 */
@SuppressWarnings("unused")
public final class VideoDurationFilter extends BufferPhraseFilter {

    /**
     * Hours, minutes and seconds.
     */
    private static final int MAX_DURATION_PARTS = 3;

    /**
     * If the videos of the rows of a list are also read, as the search results of the oldest app versions are.
     */
    private final boolean includeListVideos;

    public VideoDurationFilter() {
        this(false);
    }

    VideoDurationFilter(boolean includeListVideos) {
        super(true); // Also the videos of the card layout.
        this.includeListVideos = includeListVideos;
    }

    @Override
    protected void reparseIfNeeded() {
        // Nothing to parse. The settings are read for each video.
    }

    @Override
    protected boolean isActiveForFeedContext() {
        final long minimumMinutes = Settings.HIDE_VIDEOS_BY_DURATION_MINIMUM.get();
        final long maximumMinutes = Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.get();
        if (minimumMinutes <= 0 && maximumMinutes <= 0) {
            return false; // No limit is set, so no video is read.
        }

        return KeywordContentFilter.isActiveForFeedContext(Settings.HIDE_VIDEOS_BY_DURATION_HOME,
                Settings.HIDE_VIDEOS_BY_DURATION_SEARCH, Settings.HIDE_VIDEOS_BY_DURATION_SUBSCRIPTIONS);
    }

    @Override
    @Nullable
    protected String matchBuffer(Buffer buffer, StringFilterGroup matchedGroup) {
        if (matchedGroup != startsWithFilter && matchedGroup != cardLayoutFilter) {
            return null; // Only the roots of the videos have a duration.
        }

        try {
            ElementModel model = FeedVideoElements.findVideoModel(Element.parseFrom(buffer.get()), includeListVideos);
            if (model == null) {
                return null;
            }

            final long seconds = getDurationSeconds(model);
            if (!isOutsideRange(seconds, Settings.HIDE_VIDEOS_BY_DURATION_MINIMUM.get(),
                    Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.get())) {
                return null;
            }

            Logger.printDebug(() -> "Hiding video with duration: " + seconds + " seconds");
            return Long.toString(seconds);
        } catch (InvalidProtocolBufferException ex) {
            Logger.printException(() -> "matchBuffer failure", ex);
            return null;
        }
    }

    /**
     * @param minimumMinutes Zero or less if there is no minimum.
     * @param maximumMinutes Zero or less if there is no maximum.
     * @return If the duration is known, and shorter than the minimum or longer than the maximum.
     *         A video that lasts exactly the minimum or the maximum is not outside of the range.
     */
    static boolean isOutsideRange(long seconds, long minimumMinutes, long maximumMinutes) {
        if (seconds <= 0) {
            return false; // Unknown duration.
        }

        // The conversion does not overflow if a very large value is entered in the settings.
        return (minimumMinutes > 0 && seconds < TimeUnit.MINUTES.toSeconds(minimumMinutes))
                || (maximumMinutes > 0 && seconds > TimeUnit.MINUTES.toSeconds(maximumMinutes));
    }

    /**
     * @return The duration of the video in seconds, or 0 if the model is not a video or has no duration.
     */
    static long getDurationSeconds(ElementModel model) {
        if (model.hasCompactVideoModel()) {
            return parseDurationSeconds(model.getCompactVideoModel().getData().getVideoInfo()
                    .getThumbnail().getTimestampText());
        }

        if (model.hasVideoWithContextModel()) {
            return parseDurationSeconds(model.getVideoWithContextModel().getData().getVideoData()
                    .getThumbnail().getTimestampText());
        }

        LockupViewModel lockup = model.getYoutubeModel().getViewModel().getLockupViewModel();
        for (ThumbnailOverlay overlay : lockup.getContentImage().getThumbnailViewModel().getOverlaysList()) {
            List<ThumbnailBadge> badges = overlay.hasThumbnailOverlayBadgeViewModel()
                    ? overlay.getThumbnailOverlayBadgeViewModel().getThumbnailBadgesList()
                    : overlay.getThumbnailBottomOverlayViewModel().getBadgesList();
            for (ThumbnailBadge badge : badges) {
                // Other badges, such as "4K", are not a duration.
                final long seconds = parseDurationSeconds(badge.getThumbnailBadgeViewModel().getText());
                if (seconds > 0) {
                    return seconds;
                }
            }
        }

        return 0;
    }

    /**
     * Reads the text where it is, without copying it, since every video of the feed passes here.
     * Hours, minutes and seconds are separated by a colon, or by a period in some languages,
     * such as "45.41" in Danish, Finnish and Indonesian.
     *
     * @return The duration in seconds, or 0 if the text is not a duration,
     *         such as "LIVE", "4K", "Scheduled" or "249 episodes".
     */
    public static long parseDurationSeconds(String text) {
        // The characters that String.trim() removes.
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) <= ' ') {
            start++;
        }
        while (end > start && text.charAt(end - 1) <= ' ') {
            end--;
        }

        long seconds = 0;
        long part = 0;
        int digitsOfPart = 0;
        int parts = 1;
        for (int i = start; i < end; i++) {
            final char character = text.charAt(i);
            if (character == ':' || character == '.') {
                if (digitsOfPart == 0 || parts == MAX_DURATION_PARTS) {
                    return 0; // An empty part, or more parts than hours, minutes and seconds.
                }

                seconds = seconds * 60 + part;
                part = 0;
                digitsOfPart = 0;
                parts++;
                continue;
            }

            // Digits of other writing systems are also digits, such as the Arabic-Indic digits.
            final int digit = Character.digit(character, 10);
            if (digit < 0) {
                return 0;
            }

            part = part * 10 + digit;
            digitsOfPart++;
        }

        if (parts < 2 || digitsOfPart == 0) {
            return 0; // Not a time, or the last part is empty.
        }

        return seconds * 60 + part;
    }

    @Override
    protected void onBroadFilterDetected(@Nullable String matched) {
        Utils.showToastLong(str("morphe_hide_videos_by_duration_toast_broad"));
    }
}
