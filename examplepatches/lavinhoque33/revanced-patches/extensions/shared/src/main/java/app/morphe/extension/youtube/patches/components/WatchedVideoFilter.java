/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5697
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-11.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import com.google.protobuf.InvalidProtocolBufferException;

import app.morphe.extension.shared.patches.components.BufferPhraseFilter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.innertube.WatchProgress.Element;
import app.morphe.extension.youtube.innertube.WatchProgress.ElementModel;
import app.morphe.extension.youtube.innertube.WatchProgress.LockupViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailBadge;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailOverlay;
import app.morphe.extension.youtube.innertube.WatchProgress.VideoThumbnail;
import app.morphe.extension.youtube.innertube.WatchProgress.VideoWithContextData;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * Hides the videos that are watched to the set percentage, using the watch progress
 * that YouTube draws in the thumbnail.
 * <p>
 * The feeds and the search results are filtered by their Litho paths, in the classic layout and in the card layout.
 * The rows of the channel pages (compact_video.e and grid_video_wrapper.e) do not have the video in the buffer
 * of their path, so they are filtered by their element when it is loaded.
 * <p>
 * The progress is read from the data of the element, not from the view, so it does not depend on how the layout
 * of the feed cards draws the thumbnail. Videos without a progress bar, Shorts, playlists, mixes and live streams
 * have no progress here, so they are never hidden.
 */
@SuppressWarnings("unused")
public final class WatchedVideoFilter extends BufferPhraseFilter {

    public enum Screen {
        HOME,
        SUBSCRIPTIONS,
        SEARCH,
        CHANNEL
    }

    private static final String HOME_BROWSE_ID = "FEwhat_to_watch";
    private static final String SUBSCRIPTIONS_BROWSE_ID = "FEsubscriptions";
    private static final int CHANNEL_ID_LENGTH = 24;

    private static final int LOCKUP_CONTENT_TYPE_VIDEO = 1;

    /**
     * Badge style of the videos that are live now. The same value in the classic layout and in the cards.
     */
    private static final int BADGE_STYLE_LIVE = 2;

    private static final byte[] EMPTY_ELEMENT = new byte[0];

    /**
     * Tag of the field 1 of an element, which is a message.
     */
    private static final byte ELEMENT_TYPE_TAG = 0x0A;

    public WatchedVideoFilter() {
        super(true); // Also the videos of the card layout.
    }

    @Override
    protected void reparseIfNeeded() {
        // Nothing to parse. The settings are read for each video.
    }

    @Override
    protected boolean isActiveForFeedContext() {
        return isActiveOnCurrentScreen();
    }

    @Override
    protected boolean tracksBroadMatches() {
        return false; // The percentage is chosen by the user, and a feed of watched videos is a valid result.
    }

    @Override
    @Nullable
    protected String matchBuffer(Buffer buffer, StringFilterGroup matchedGroup) {
        if (matchedGroup != startsWithFilter && matchedGroup != cardLayoutFilter) {
            return null; // Only the roots of the videos have the progress.
        }

        final byte[] bytes = buffer.get();
        if (!mayBeElement(bytes)) {
            return null;
        }

        try {
            final float progress = getProgress(Element.parseFrom(bytes));
            if (!isWatched(progress, Settings.WATCHED_VIDEO_PERCENTAGE.get())) {
                return null;
            }

            Logger.printDebug(() -> "Hiding watched video with progress: " + progress);
            return "watched";
        } catch (InvalidProtocolBufferException ex) {
            // The buffer is not an element, which is not an error: such a video is shown.
            return null;
        }
    }

    /**
     * Injection point.
     * Called when an element is loaded.
     *
     * @return An empty element to hide a watched video of a channel page, otherwise the element.
     */
    public static byte[] filterElement(byte[] bytes) {
        if (!Settings.HIDE_WATCHED_VIDEOS.get() || !Settings.UNWATCHED_VIDEOS_CHANNELS.get()
                || getCurrentScreen() != Screen.CHANNEL) {
            return bytes;
        }

        if (!mayBeElement(bytes)) {
            return bytes;
        }

        try {
            return isWatched(getProgress(Element.parseFrom(bytes)), Settings.WATCHED_VIDEO_PERCENTAGE.get())
                    ? EMPTY_ELEMENT
                    : bytes;
        } catch (InvalidProtocolBufferException ex) {
            // The hook is also called with messages that are not elements, and they are not an error.
            return bytes;
        }
    }

    /**
     * An element starts with its type, the first field of the message, so other messages are skipped
     * without throwing an exception.
     */
    private static boolean mayBeElement(byte[] bytes) {
        return bytes.length > 2 && bytes[0] == ELEMENT_TYPE_TAG;
    }

    /**
     * Used by the feed card layout, which drops the progress bar of the thumbnail when it converts a video,
     * so the videos to hide keep their layout and the filter finds their progress.
     *
     * @return If the filter is on for the screen that is shown, and the element is a watched video.
     */
    public static boolean isHiddenWatchedVideo(byte[] elementBytes) {
        if (!isActiveOnCurrentScreen()) {
            return false;
        }

        if (!mayBeElement(elementBytes)) {
            return false;
        }

        try {
            return isWatched(getProgress(Element.parseFrom(elementBytes)), Settings.WATCHED_VIDEO_PERCENTAGE.get());
        } catch (InvalidProtocolBufferException ex) {
            return false;
        }
    }

    /**
     * Used by {@link ChannelGridReflow}, which drops the watched cards of the grid of the channel Videos tab.
     * A card of that grid is the data of a classic video, which holds the thumbnail with the progress.
     *
     * @return If the card is a video that is watched to the percentage or more. A card that is not a video,
     *         such as a Short, a playlist or a live stream, is never watched.
     */
    static boolean isWatchedGridCard(byte[] card, int percentage) {
        try {
            return isWatched(getProgress(VideoWithContextData.parseFrom(card).getVideoData().getThumbnail()),
                    percentage);
        } catch (InvalidProtocolBufferException ex) {
            // The card is not built like a video, which is not an error: it is shown.
            return false;
        }
    }

    /**
     * @return If the filter is on for the channel pages, which is by the settings only, not by the screen.
     */
    static boolean isHidingWatchedOnChannelPages() {
        return Settings.HIDE_WATCHED_VIDEOS.get() && Settings.UNWATCHED_VIDEOS_CHANNELS.get();
    }

    private static boolean isActiveOnCurrentScreen() {
        return Settings.HIDE_WATCHED_VIDEOS.get() && isEnabledOn(getCurrentScreen());
    }

    /**
     * @return The screen that is shown, or null if it is none of the screens that can be filtered.
     */
    @Nullable
    public static Screen getCurrentScreen() {
        // The player can be open over any page, and the videos below it are not filtered.
        if (PlayerType.getCurrent().isMaximizedOrFullscreen() || ShortsPlayerState.getCurrent().isOpen()) {
            return null;
        }

        final String browseId = FeedComponentsFilter.getBrowseId();
        final boolean subscriptionsTab = HOME_BROWSE_ID.equals(browseId)
                && NavigationButton.getSelectedNavigationButton() == NavigationButton.SUBSCRIPTIONS;
        return resolveScreen(browseId, NavigationBar.isSearchBarActive(), subscriptionsTab);
    }

    /**
     * @param browseId         Browse id of the page that was opened last.
     * @param searching        If the search results are shown, which can be behind a page opened from them.
     * @param subscriptionsTab If the Subscriptions tab is selected while the browse id is of the home feed.
     */
    @Nullable
    static Screen resolveScreen(String browseId, boolean searching, boolean subscriptionsTab) {
        if (isChannelId(browseId)) {
            return Screen.CHANNEL;
        }
        if (searching && browseId.isEmpty()) {
            return Screen.SEARCH;
        }
        if (SUBSCRIPTIONS_BROWSE_ID.equals(browseId) || subscriptionsTab) {
            return Screen.SUBSCRIPTIONS;
        }
        return HOME_BROWSE_ID.equals(browseId)
                ? Screen.HOME
                : null;
    }

    public static boolean isEnabledOn(@Nullable Screen screen) {
        if (screen == null) {
            return false;
        }
        return switch (screen) {
            case HOME -> Settings.UNWATCHED_VIDEOS_HOME.get();
            case SUBSCRIPTIONS -> Settings.UNWATCHED_VIDEOS_SUBSCRIPTIONS.get();
            case SEARCH -> Settings.UNWATCHED_VIDEOS_SEARCH.get();
            case CHANNEL -> Settings.UNWATCHED_VIDEOS_CHANNELS.get();
        };
    }

    /**
     * @return The id of the channel whose page is shown, or an empty string if no channel page is shown.
     */
    public static String getCurrentChannelId() {
        final String browseId = FeedComponentsFilter.getBrowseId();
        return isChannelId(browseId)
                ? browseId
                : "";
    }

    private static boolean isChannelId(String browseId) {
        return browseId.length() == CHANNEL_ID_LENGTH && browseId.startsWith("UC");
    }

    /**
     * @param progress   Watched fraction, from 0 to 1. Zero if unknown or if the element is not a video
     *                   that can be hidden.
     * @param percentage Watched percentage from which a video is hidden.
     * @return If the progress is at least the percentage. A video without progress is never watched.
     */
    static boolean isWatched(float progress, int percentage) {
        return progress > 0 && progress >= percentage / 100f;
    }

    /**
     * @return If the element is a video that is watched to the percentage or more.
     */
    static boolean isWatchedVideo(Element element, int percentage) {
        return isWatched(getProgress(element), percentage);
    }

    /**
     * @return The watched fraction of a video, or 0 if unknown, or if the element is not a video that can be hidden:
     *         a Short, a playlist, a mix or a video that is live now.
     */
    static float getProgress(Element element) {
        ElementModel model = element.getType().getComponentType().getModel();
        if (model.hasVideoWithContextModel()) {
            return getProgress(model.getVideoWithContextModel().getData().getVideoData().getThumbnail());
        }
        if (model.hasLockupModel()) {
            return getProgress(model.getLockupModel().getViewModel().getLockupViewModel());
        }
        if (model.hasCompactVideoModel()) {
            return getProgress(model.getCompactVideoModel().getData().getVideoData().getThumbnail());
        }
        if (model.hasGridVideoModel()) {
            return getProgress(model.getGridVideoModel().getData().getThumbnail());
        }
        return 0;
    }

    private static float getProgress(VideoThumbnail thumbnail) {
        if (thumbnail.getIsPlaylist() || thumbnail.getIsMix() || thumbnail.getBadgeStyle() == BADGE_STYLE_LIVE) {
            return 0;
        }

        return thumbnail.getProgress();
    }

    /**
     * Playlists and mixes have another content type and another thumbnail view model, so they have no progress here.
     */
    private static float getProgress(LockupViewModel card) {
        if (card.getContentType() != LOCKUP_CONTENT_TYPE_VIDEO) {
            return 0;
        }

        float progress = 0;
        for (ThumbnailOverlay overlay : card.getContentImage().getThumbnailViewModel().getOverlaysList()) {
            if (hasLiveBadge(overlay)) {
                return 0;
            }

            if (progress == 0) {
                progress = getProgress(overlay);
            }
        }
        return progress;
    }

    private static float getProgress(ThumbnailOverlay overlay) {
        if (overlay.hasThumbnailElementOverlay()) {
            // Progress bar that Feed card layout draws over the thumbnail of a classic video
            // converted to a card. It has the watched fraction of the classic layout.
            return overlay.getThumbnailElementOverlay().getElement().getType()
                    .getComponentType().getModel().getLockupModel().getViewModel()
                    .getThumbnailBottomOverlayViewModel().getProgressBar()
                    .getThumbnailOverlayProgressBarViewModel().getProgress();
        }

        // The cards have the watched percentage.
        return overlay.getThumbnailBottomOverlayViewModel().getProgressBar()
                .getThumbnailOverlayProgressBarViewModel().getProgress() / 100;
    }

    private static boolean hasLiveBadge(ThumbnailOverlay overlay) {
        for (ThumbnailBadge badge : overlay.getThumbnailBottomOverlayViewModel().getBadgesList()) {
            if (badge.getThumbnailBadgeViewModel().getBadgeStyle() == BADGE_STYLE_LIVE) {
                return true;
            }
        }

        for (ThumbnailBadge badge : overlay.getThumbnailOverlayBadgeViewModel().getThumbnailBadgesList()) {
            if (badge.getThumbnailBadgeViewModel().getBadgeStyle() == BADGE_STYLE_LIVE) {
                return true;
            }
        }

        return false;
    }
}
