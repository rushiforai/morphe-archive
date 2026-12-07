/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import app.morphe.extension.youtube.innertube.ElementTexts.AttributedText;
import app.morphe.extension.youtube.innertube.ElementTexts.BadgeViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.CollectionThumbnailViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ComponentType;
import app.morphe.extension.youtube.innertube.ElementTexts.ContentImage;
import app.morphe.extension.youtube.innertube.ElementTexts.ContentMetadata;
import app.morphe.extension.youtube.innertube.ElementTexts.ContentMetadataViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementType;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupMetadata;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupMetadataViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.MetadataBadge;
import app.morphe.extension.youtube.innertube.ElementTexts.MetadataPart;
import app.morphe.extension.youtube.innertube.ElementTexts.MetadataRow;
import app.morphe.extension.youtube.innertube.ElementTexts.ShortsLockupViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailBadge;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailBadgeViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailBottomOverlayViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailOverlay;
import app.morphe.extension.youtube.innertube.ElementTexts.ThumbnailViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ViewModelHolder;
import app.morphe.extension.youtube.innertube.ElementTexts.YoutubeModel;

/**
 * Synthetic elements of the videos of the classic layout and of the card layout, with the fields the feed filters
 * read: the duration, and the badges below the title. They follow the field numbers of the filters, and are not
 * captured buffers of an account.
 */
public final class FeedVideoElementFixtures {

    /** Style of the badge of the videos that only YouTube Premium can play. */
    public static final int PREMIUM_BADGE_STYLE = 11;

    /** Content type of the cards of the videos. */
    public static final int VIDEO_CONTENT_TYPE = 1;

    /** Content type of the cards of the playlists and the mixes. */
    public static final int PLAYLIST_CONTENT_TYPE = 2;

    /** The flags with which the classic layout tells a playlist or a mix from a video. */
    public enum ClassicCollectionFlag {
        PLAYLIST, MIX, COLLECTION_STACK, VIDEO_COUNT_TEXT
    }

    private FeedVideoElementFixtures() {
    }

    /**
     * @param timestampText The duration shown on the thumbnail, or null if the video has no thumbnail text.
     * @param metadataBadgeStyles The styles of the badges below the title, in a row of their own.
     */
    public static Element classic(String timestampText, int... metadataBadgeStyles) {
        return classicElement(thumbnail(timestampText), VideoWithContextData.newBuilder(), metadataBadgeStyles);
    }

    /**
     * A playlist or a mix of the classic layout, which has a text on its thumbnail that looks like a duration.
     */
    public static Element classicCollection(ClassicCollectionFlag flag, String timestampText) {
        VideoThumbnail.Builder thumbnail = thumbnail(timestampText);
        VideoWithContextData.Builder data = VideoWithContextData.newBuilder();
        switch (flag) {
            case PLAYLIST -> thumbnail.setIsPlaylist(true);
            case MIX -> thumbnail.setIsMix(true);
            case COLLECTION_STACK -> data.setCollectionStack(1);
            case VIDEO_COUNT_TEXT -> thumbnail.setVideoCountText("12");
        }

        return classicElement(thumbnail, data);
    }

    /**
     * @param thumbnailBadgeTexts The texts of the badges of the bottom of the thumbnail, such as the duration.
     * @param metadataBadgeStyles The styles of the badges below the title, in a row of their own.
     */
    public static Element card(List<String> thumbnailBadgeTexts, int... metadataBadgeStyles) {
        return typedCard(VIDEO_CONTENT_TYPE, thumbnailBadgeTexts, metadataBadgeStyles);
    }

    /**
     * A card of the content type, which has the thumbnail of a video. A card that is not a video of the stock
     * layouts, such as the card of a playlist or of a mix, can still show a text that looks like a duration.
     */
    public static Element typedCard(int contentType, List<String> thumbnailBadgeTexts, int... metadataBadgeStyles) {
        return cardElement(cardWithThumbnail(contentType, thumbnailBadgeTexts, metadataBadgeStyles));
    }

    /** A card of the videos whose image is the stack of thumbnails of a collection. */
    public static Element cardWithCollectionImage(List<String> thumbnailBadgeTexts, int... metadataBadgeStyles) {
        LockupViewModel.Builder lockup = cardWithThumbnail(
                VIDEO_CONTENT_TYPE, thumbnailBadgeTexts, metadataBadgeStyles);
        lockup.setContentImage(lockup.getContentImage().toBuilder()
                .setCollectionThumbnailViewModel(CollectionThumbnailViewModel.getDefaultInstance()));

        return cardElement(lockup);
    }

    /** A Short of the cells of the Shorts, which has no duration and no badges. */
    public static Element shortsCell() {
        return element(ElementModel.newBuilder().setYoutubeModel(YoutubeModel.newBuilder().setViewModel(
                ViewModelHolder.newBuilder().setShortsLockupViewModel(ShortsLockupViewModel.getDefaultInstance()))));
    }

    /** An element of a container, which has no model and holds the elements inside it. */
    public static Element container(Element... children) {
        return Element.newBuilder().addAllChildren(List.of(children)).build();
    }

    /**
     * Appends a row with a badge of the style below the title of a video of the classic layout.
     * The bytes of a message appended to the bytes of another one are merged into it,
     * so the row is added to the rows of the video.
     */
    public static byte[] withClassicMetadataBadge(byte[] element, int badgeStyle) {
        Element badge = element(ElementModel.newBuilder().setVideoWithContextModel(VideoWithContextModel.newBuilder()
                .setData(VideoWithContextData.newBuilder().setVideoData(VideoData.newBuilder()
                        .setLockupMetadata(badgeOnlyMetadata(badgeStyle))))));

        return concat(element, badge.toByteArray());
    }

    /** Same as {@link #withClassicMetadataBadge(byte[], int)} for a video of the card layout. */
    public static byte[] withCardMetadataBadge(byte[] element, int badgeStyle) {
        Element badge = cardElement(LockupViewModel.newBuilder().setMetadata(badgeOnlyMetadata(badgeStyle)));

        return concat(element, badge.toByteArray());
    }

    private static VideoThumbnail.Builder thumbnail(String timestampText) {
        VideoThumbnail.Builder thumbnail = VideoThumbnail.newBuilder();
        if (timestampText != null) {
            thumbnail.setTimestampText(timestampText);
        }

        return thumbnail;
    }

    private static Element classicElement(VideoThumbnail.Builder thumbnail, VideoWithContextData.Builder data,
                                          int... metadataBadgeStyles) {
        VideoData.Builder video = VideoData.newBuilder().setThumbnail(thumbnail)
                .setLockupMetadata(metadata(metadataBadgeStyles));

        return element(ElementModel.newBuilder().setVideoWithContextModel(VideoWithContextModel.newBuilder()
                .setData(data.setVideoData(video))));
    }

    private static LockupViewModel.Builder cardWithThumbnail(int contentType, List<String> thumbnailBadgeTexts,
                                                             int... metadataBadgeStyles) {
        ThumbnailBottomOverlayViewModel.Builder overlay = ThumbnailBottomOverlayViewModel.newBuilder();
        for (String text : thumbnailBadgeTexts) {
            overlay.addBadges(ThumbnailBadge.newBuilder().setThumbnailBadgeViewModel(
                    ThumbnailBadgeViewModel.newBuilder().setText(text)));
        }

        return LockupViewModel.newBuilder()
                .setContentType(contentType)
                .setContentImage(ContentImage.newBuilder().setThumbnailViewModel(ThumbnailViewModel.newBuilder()
                        .addOverlays(ThumbnailOverlay.newBuilder().setThumbnailBottomOverlayViewModel(overlay))))
                .setMetadata(metadata(metadataBadgeStyles));
    }

    private static Element cardElement(LockupViewModel.Builder lockup) {
        return element(ElementModel.newBuilder().setYoutubeModel(YoutubeModel.newBuilder().setViewModel(
                ViewModelHolder.newBuilder().setLockupViewModel(lockup))));
    }

    private static Element element(ElementModel.Builder model) {
        return Element.newBuilder().setType(ElementType.newBuilder()
                .setComponentType(ComponentType.newBuilder().setModel(model))).build();
    }

    private static LockupMetadata metadata(int... badgeStyles) {
        ContentMetadataViewModel.Builder rows = ContentMetadataViewModel.newBuilder().addMetadataRows(
                MetadataRow.newBuilder().addMetadataParts(MetadataPart.newBuilder()
                        .setText(AttributedText.newBuilder().setContent("Channel"))));
        if (badgeStyles.length > 0) {
            rows.addMetadataRows(badgeRow(badgeStyles));
        }

        return LockupMetadata.newBuilder().setLockupMetadataViewModel(LockupMetadataViewModel.newBuilder()
                .setTitle(AttributedText.newBuilder().setContent("A video"))
                .setMetadata(ContentMetadata.newBuilder().setContentMetadataViewModel(rows))).build();
    }

    private static LockupMetadata badgeOnlyMetadata(int badgeStyle) {
        return LockupMetadata.newBuilder().setLockupMetadataViewModel(LockupMetadataViewModel.newBuilder()
                .setMetadata(ContentMetadata.newBuilder().setContentMetadataViewModel(
                        ContentMetadataViewModel.newBuilder().addMetadataRows(badgeRow(badgeStyle))))).build();
    }

    private static MetadataRow.Builder badgeRow(int... badgeStyles) {
        MetadataRow.Builder row = MetadataRow.newBuilder();
        for (int style : badgeStyles) {
            row.addBadges(MetadataBadge.newBuilder().setBadgeViewModel(
                    BadgeViewModel.newBuilder().setBadgeStyle(style)));
        }

        return row;
    }

    private static byte[] concat(byte[] first, byte[] second) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(first.length + second.length);
        try {
            bytes.write(first);
            bytes.write(second);
        } catch (IOException ex) {
            throw new AssertionError(ex);
        }

        return bytes.toByteArray();
    }
}
