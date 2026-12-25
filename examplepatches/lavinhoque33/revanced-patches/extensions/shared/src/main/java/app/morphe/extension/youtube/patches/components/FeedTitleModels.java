/*
 * Copyright 2026 Morphe.
 * Modified by lavin33, 2026-12-04.
 * https://github.com/MorpheApp/morphe-patches/pull/6807
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.components;

import com.google.protobuf.ByteString;

import java.util.Set;
import java.util.regex.Pattern;

import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ListVideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoData;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.patches.utils.VideoTitleMarker;

final class FeedTitleModels {
    // Match a whole hashtag, not the sharp in C#, a URL fragment or a standalone number sign.
    static final Pattern HASHTAG = Pattern.compile(
            "(?<!\\S)[#＃][\\p{L}\\p{M}\\p{N}_]+(?:[\\p{Zs}\\t]+|$)");

    static String withoutHashtags(String title) {
        if (title.indexOf('#') < 0 && title.indexOf('＃') < 0) return title;
        String trimmed = HASHTAG.matcher(title).replaceAll("").trim();
        return trimmed.isEmpty() ? title : trimmed;
    }

    static final VideoTitleMarker SHORT_CHECK = new VideoTitleMarker('\u2063');

    static boolean isShortDuration(String duration) {
        int colon = duration.indexOf(':');
        if (colon < 1 || colon > 2 || duration.length() != colon + 3) return false;
        int minutes = 0;
        for (int i = 0; i < colon; i++) {
            int digit = Character.digit(duration.charAt(i), 10);
            if (digit < 0) return false;
            minutes = minutes * 10 + digit;
        }
        int tens = Character.digit(duration.charAt(colon + 1), 10);
        int units = Character.digit(duration.charAt(colon + 2), 10);
        if (tens < 0 || tens > 5 || units < 0) return false;
        int seconds = minutes * 60 + tens * 10 + units;
        return seconds > 0 && seconds <= 180;
    }

    // Change the title on the actual playlist row. Text alone cannot distinguish two videos with the same title.
    static Element cleanShort(Element element) {
        var type = element.getType();
        var component = type.getComponentType();
        var model = component.getModel();
        var youtube = model.getYoutubeModel();
        var holder = youtube.getViewModel();
        var cell = model.getShortsVideoCellModel();
        var video = holder.getLockupViewModel();
        boolean shortsCell = model.hasShortsVideoCellModel();
        var shortVideo = shortsCell ? cell.getData() : holder.getShortsLockupViewModel();
        var title = shortVideo.getTitle();
        var text = title.getText();
        if (model.hasVideoWithContextModel()) {
            var classic = model.getVideoWithContextModel();
            var data = classic.getData();
            var item = data.getVideoData();
            var thumbnail = item.getThumbnail();
            if (!data.getCompact() || data.getCollectionStack() != 0 || !thumbnail.getVideoCountText().isEmpty()
                    || thumbnail.getIsPlaylist() || thumbnail.getIsMix()) return element;
            var metadata = item.getLockupMetadata();
            var label = metadata.getLockupMetadataViewModel();
            String original = label.getTitle().getContent();
            String clean = withoutHashtags(original);
            if (original.equals(clean)) return element;
            var command = data.getOnTap().getInnertubeCommand();
            if (command.hasBrowseEndpoint()) return element;
            if (command.getReelWatchEndpoint().isEmpty()) {
                if (!isShortDuration(thumbnail.getTimestampText())) return element;
                clean = SHORT_CHECK.append(original, command.getWatchEndpoint().getVideoId());
                if (clean == original) return element;
            }
            var edited = label.toBuilder().setTitle(label.getTitle().toBuilder().setContent(clean));
            var row = item.toBuilder().setLockupMetadata(metadata.toBuilder().setLockupMetadataViewModel(edited));
            model = model.toBuilder().setVideoWithContextModel(classic.toBuilder()
                    .setData(data.toBuilder().setVideoData(row))).build();
        } else if (shortsCell || holder.hasShortsLockupViewModel()) {
            String original = text.getContent();
            String clean = withoutHashtags(original);
            if (original.equals(clean)) return element;
            var edited = shortVideo.toBuilder().setTitle(title.toBuilder()
                    .setText(text.toBuilder().setContent(clean)));
            model = shortsCell ? model.toBuilder().setShortsVideoCellModel(cell.toBuilder().setData(edited)).build()
                    : model.toBuilder().setYoutubeModel(youtube.toBuilder().setViewModel(holder.toBuilder()
                            .setShortsLockupViewModel(edited))).build();
        } else if (holder.hasLockupViewModel() && (video.getContentType() == 3
                || (video.getContentType() == 1 && ShortsShelfFilter.isShortsThumbnail(
                        video.getContentImage().getThumbnailViewModel().toByteArray())))) {
            var metadata = video.getMetadata();
            var label = metadata.getLockupMetadataViewModel();
            String original = label.getTitle().getContent();
            String clean = withoutHashtags(original);
            if (original.equals(clean)) return element;
            var edited = label.toBuilder().setTitle(label.getTitle().toBuilder().setContent(clean));
            var card = video.toBuilder().setMetadata(metadata.toBuilder().setLockupMetadataViewModel(edited));
            model = model.toBuilder().setYoutubeModel(youtube.toBuilder().setViewModel(holder.toBuilder()
                    .setLockupViewModel(card))).build();
        } else {
            return element;
        }
        return element.toBuilder().setType(type.toBuilder().setComponentType(component.toBuilder()
                .setModel(model))).build();
    }

    private FeedTitleModels() {
    }

    private static void remember(Set<String> titles, String title) {
        if (!title.isEmpty()) titles.add(title);
    }

    private static void rememberVideo(Set<String> titles, VideoData video) {
        if (video.getThumbnail().getIsPlaylist() || video.getThumbnail().getIsMix()) return;

        remember(titles, video.getMetadata().getTitle());
        remember(titles, video.getLockupMetadata().getLockupMetadataViewModel().getTitle().getContent());
    }

    private static void rememberListVideo(Set<String> titles, ListVideoData video) {
        var thumbnail = video.getThumbnail();
        if (thumbnail.getIsPlaylist() || thumbnail.getIsMix() || !thumbnail.getCollectionCountText().isEmpty()) {
            return;
        }

        ByteString title = video.getMetadata().getTitle();
        if (!title.isEmpty()) {
            var fields = ProtoNode.parseShallow(title.toByteArray());
            ProtoNode content = fields == null ? null : ProtoNode.field(fields, 1);
            String attributedTitle = content == null ? null : content.decodeText();
            if (attributedTitle != null) {
                remember(titles, attributedTitle);
            } else if (title.isValidUtf8()) {
                remember(titles, title.toStringUtf8());
            }
        }
        remember(titles, video.getLockupMetadata().getLockupMetadataViewModel().getTitle().getContent());
    }

    static void collect(Element element, Set<String> titles) {
        var model = element.getType().getComponentType().getModel();
        var holder = model.getYoutubeModel().getViewModel();
        if (model.hasVideoWithContextModel()) {
            rememberVideo(titles, model.getVideoWithContextModel().getData().getVideoData());
        } else if (model.hasCompactVideoModel()) {
            var video = model.getCompactVideoModel().getData().getVideoInfo();
            var thumbnail = video.getThumbnail();
            if (!thumbnail.getIsPlaylist() && !thumbnail.getIsMix() && thumbnail.getCollectionCountText().isEmpty()) {
                remember(titles, video.getTexts().getTitle());
                remember(titles, video.getLockupMetadata().getLockupMetadataViewModel().getTitle().getContent());
            }
        } else if (model.hasGridVideoModel()) {
            rememberListVideo(titles, model.getGridVideoModel().getData());
        } else if (model.hasCompactVideoMetadataModel()) {
            remember(titles, model.getCompactVideoMetadataModel().getMetadata().getTitle());
        } else if (holder.hasLockupViewModel()) {
            var card = holder.getLockupViewModel();
            if (card.getContentImage().hasThumbnailViewModel()) {
                remember(titles, card.getMetadata().getLockupMetadataViewModel().getTitle().getContent());
            }
        } else if (model.hasShortsVideoCellModel() || holder.hasShortsLockupViewModel()) {
            var shortCard = model.hasShortsVideoCellModel() ? model.getShortsVideoCellModel().getData()
                    : holder.getShortsLockupViewModel();
            remember(titles, shortCard.getTitle().getText().getContent());
        } else if (model.hasHorizontalShelfModel()) {
            for (var item : model.getHorizontalShelfModel().getData().getItemsList()) {
                if (item.hasVideo()) {
                    rememberVideo(titles, item.getVideo().getVideoData());
                } else {
                    collect(item.getElementContainer().getElementHolder().getElement(), titles);
                }
            }
        }
        for (var child : element.getChildrenList()) {
            collect(child, titles);
        }
    }
}
