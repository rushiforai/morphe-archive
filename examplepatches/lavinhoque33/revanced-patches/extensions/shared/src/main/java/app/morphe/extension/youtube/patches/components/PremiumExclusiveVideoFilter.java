/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import com.google.protobuf.InvalidProtocolBufferException;

import app.morphe.extension.shared.patches.components.BufferPhraseFilter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupMetadataViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.MetadataBadge;
import app.morphe.extension.youtube.innertube.ElementTexts.MetadataRow;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Hides the videos that only YouTube Premium can play, in every screen that shows videos.
 * <p>
 * The videos are found by the style of the "Premium" badge below their title, not by the text of the badge,
 * which is translated and which the other badges, such as the badge of the videos for members, do not share.
 * The model of the video of the element is read. Shorts and the other elements have none, so they are not hidden.
 */
@SuppressWarnings("unused")
public final class PremiumExclusiveVideoFilter extends BufferPhraseFilter {

    /**
     * Style of the badge of the videos that only YouTube Premium can play.
     */
    static final int PREMIUM_BADGE_STYLE = 11;

    public PremiumExclusiveVideoFilter() {
        super(true); // Also the videos of the card layout.
    }

    /**
     * Used by the feed card layout, which drops the rows with the badges when it converts a video,
     * so the videos to hide keep their layout.
     *
     * @return If the setting is on and the element is a video with the Premium badge.
     */
    public static boolean isHiddenPremiumVideo(byte[] elementBytes) {
        if (!Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.get()) {
            return false;
        }

        try {
            ElementModel model = FeedVideoElements.findVideoModel(Element.parseFrom(elementBytes));
            return model != null && hasPremiumBadge(model);
        } catch (InvalidProtocolBufferException ex) {
            Logger.printException(() -> "isHiddenPremiumVideo failure", ex);
            return false;
        }
    }

    @Override
    protected void reparseIfNeeded() {
        // Nothing to parse.
    }

    @Override
    protected boolean isActiveForFeedContext() {
        return Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.get();
    }

    @Override
    protected boolean tracksBroadMatches() {
        return false; // A typed badge cannot match too broadly because of a user-entered rule.
    }

    @Override
    @Nullable
    protected String matchBuffer(Buffer buffer, StringFilterGroup matchedGroup) {
        if (matchedGroup != startsWithFilter && matchedGroup != cardLayoutFilter) {
            return null; // Only the roots of the videos have the badge.
        }

        try {
            ElementModel model = FeedVideoElements.findVideoModel(Element.parseFrom(buffer.get()));
            if (model == null || !hasPremiumBadge(model)) {
                return null;
            }

            Logger.printDebug(() -> "Hiding YouTube Premium video");
            return "premium";
        } catch (InvalidProtocolBufferException ex) {
            Logger.printException(() -> "matchBuffer failure", ex);
            return null;
        }
    }

    /**
     * @return If a badge below the title of the video, of the classic layout or of the card layout,
     *         has the Premium style.
     */
    static boolean hasPremiumBadge(ElementModel model) {
        LockupMetadataViewModel metadata = model.hasVideoWithContextModel()
                ? model.getVideoWithContextModel().getData().getVideoData().getLockupMetadata()
                .getLockupMetadataViewModel()
                : model.getYoutubeModel().getViewModel().getLockupViewModel().getMetadata()
                .getLockupMetadataViewModel();

        for (MetadataRow row : metadata.getMetadata().getContentMetadataViewModel().getMetadataRowsList()) {
            for (MetadataBadge badge : row.getBadgesList()) {
                if (badge.getBadgeViewModel().getBadgeStyle() == PREMIUM_BADGE_STYLE) {
                    return true;
                }
            }
        }

        return false;
    }
}
