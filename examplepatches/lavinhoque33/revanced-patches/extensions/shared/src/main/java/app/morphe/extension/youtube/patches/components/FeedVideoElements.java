/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextData;
import app.morphe.extension.youtube.innertube.ElementTexts.ViewModelHolder;

/**
 * Finds the model of a video in the element of a feed component, for the filters that read the typed
 * model of a video of the classic layout or of the card layout, such as its duration or its badges.
 */
final class FeedVideoElements {

    /**
     * Content type of the cards of the videos. The cards of the playlists and the mixes, the Shorts and the other
     * cards have another one, and a card without a content type is not a video of the stock layouts.
     */
    private static final int LOCKUP_CONTENT_TYPE_VIDEO = 1;

    private FeedVideoElements() {
    }

    /**
     * Shelves and Shorts have no model of a video, so they are never read as one. Playlists and mixes are not
     * videos either, and the model of a video that is inside the model of another one is not used,
     * such as the video of a menu item.
     *
     * @return The model of the element, or of the first element inside it in the order of the elements,
     *         that is a video of the classic layout or of the card layout. Null if there is none.
     */
    @Nullable
    static ElementModel findVideoModel(Element element) {
        return findVideoModel(element, false);
    }

    /**
     * @param includeListVideos If the video of a row of a list (compact_video.e) is also found. The rows of the
     *                          channel pages have the same model, and the filters of the feeds must not read them.
     *                          Only the search results of the oldest app versions are read this way.
     * @return The model of the element, or of the first element inside it in the order of the elements,
     *         that is a video of the classic layout, of the card layout or, if included, of a list.
     *         Null if there is none.
     */
    @Nullable
    static ElementModel findVideoModel(Element element, boolean includeListVideos) {
        ElementModel model = element.getType().getComponentType().getModel();
        if (includeListVideos && model.hasCompactVideoModel()) {
            return model;
        }

        if (model.hasVideoWithContextModel()) {
            return isClassicVideo(model.getVideoWithContextModel().getData()) ? model : null;
        }

        ViewModelHolder viewModel = model.getYoutubeModel().getViewModel();
        if (viewModel.hasLockupViewModel()) {
            return isCardVideo(viewModel.getLockupViewModel()) ? model : null;
        }

        for (Element child : element.getChildrenList()) {
            ElementModel childModel = findVideoModel(child, includeListVideos);
            if (childModel != null) {
                return childModel;
            }
        }

        return null;
    }

    /**
     * The classic layout shows a playlist or a mix with the thumbnail of a video, and tells them by the flags
     * of the collection, so its text on the thumbnail is the count of its videos and not a duration.
     */
    private static boolean isClassicVideo(VideoWithContextData data) {
        VideoThumbnail thumbnail = data.getVideoData().getThumbnail();

        return data.getCollectionStack() == 0
                && !thumbnail.getIsPlaylist()
                && !thumbnail.getIsMix()
                && thumbnail.getVideoCountText().isEmpty();
    }

    private static boolean isCardVideo(LockupViewModel lockup) {
        return lockup.getContentType() == LOCKUP_CONTENT_TYPE_VIDEO
                && !lockup.getContentImage().hasCollectionThumbnailViewModel();
    }
}
