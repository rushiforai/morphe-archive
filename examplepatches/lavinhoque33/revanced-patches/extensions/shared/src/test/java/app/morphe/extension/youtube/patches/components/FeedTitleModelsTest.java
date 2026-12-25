/*
 * Copyright 2026 Morphe.
 * Modified by lavin33, 2026-12-04.
 * https://github.com/MorpheApp/morphe-patches/pull/6807
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.protobuf.ByteString;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.youtube.innertube.ElementTexts;
import app.morphe.extension.youtube.innertube.ElementTexts.AttributedText;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoModel;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoInfo;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoTexts;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.ComponentType;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementType;
import app.morphe.extension.youtube.innertube.ElementTexts.GridVideoModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ListVideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.ListVideoMetadata;
import app.morphe.extension.youtube.innertube.ElementTexts.ListVideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.ShortsLockupTitle;
import app.morphe.extension.youtube.innertube.ElementTexts.ShortsLockupViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ShortsVideoCellModel;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoMetadata;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextModel;
import app.morphe.extension.youtube.patches.utils.VideoTitleMarker;

public class FeedTitleModelsTest {
    @Test
    public void removePlaylistTagsWithoutErasingAnAllTagTitleOrBreakingSharpAndUrlText() {
        assertEquals("Orkut shutdown", FeedTitleModels.withoutHashtags(
                "Orkut shutdown #dharmendrasir #gayrussulcus #google #orkut #yahoo #college #memories"));
        assertEquals("C# part 2", FeedTitleModels.withoutHashtags("#music C# #日本語 part 2 ＃Türkçe"));
        assertEquals("#shorts #fun", FeedTitleModels.withoutHashtags("#shorts #fun"));
        assertEquals("Watch https://example.org/#clip", FeedTitleModels.withoutHashtags(
                "Watch https://example.org/#clip #abc_23"));
    }

    @Test
    public void onlyShortDurationsWithValidSecondsAreEligible() {
        assertTrue(FeedTitleModels.isShortDuration("2:58"));
        assertTrue(FeedTitleModels.isShortDuration("03:00"));
        assertTrue(FeedTitleModels.isShortDuration("٢:٠٥"));
        for (String value : new String[]{"3:01", "0:00", "0:61", "1:02:33", "LIVE", "", "a:42"}) {
            assertFalse(value, FeedTitleModels.isShortDuration(value));
        }
    }

    @Test
    public void playlistCheckCannotConsumeAnotherVideosOriginalTitleMarker() {
        VideoTitleMarker original = new VideoTitleMarker('\u2060');
        VideoTitleMarker check = FeedTitleModels.SHORT_CHECK;
        String title = "The same title #science";
        String first = original.append(title, "xZz_-0123aB");
        String second = check.append(title, "aBCDEfg1234");
        assertEquals("xZz_-0123aB", original.decode(first, original.find(first)));
        assertEquals("aBCDEfg1234", check.decode(second, check.find(second)));
        assertNull(check.decode(first, check.find(first)));
        assertNull(original.decode(second, original.find(second)));
        assertEquals(title, check.append(title, "invalid_id!"));
    }

    @Test
    public void sameTitleInAnotherVideoIsUnchanged() {
        String title = "Science #shorts";
        var cell = ShortsVideoCellModel.newBuilder()
                .setData(ShortsLockupViewModel.newBuilder().setTitle(ShortsLockupTitle.newBuilder()
                        .setText(AttributedText.newBuilder().setContent(title))));
        var shortVideo = element(ElementModel.newBuilder().setShortsVideoCellModel(cell));
        var regular = compactVideo(listVideo(ByteString.copyFromUtf8(title)));
        assertEquals("Science", FeedTitleModels.cleanShort(shortVideo).getType().getComponentType()
                .getModel().getShortsVideoCellModel().getData().getTitle().getText().getContent());
        assertEquals(regular, FeedTitleModels.cleanShort(regular));
    }

    private static Element mixedRow(String id, String title, String time, boolean compact, int stack) {
        var label = ElementTexts.LockupMetadataViewModel.newBuilder()
                .setTitle(AttributedText.newBuilder().setContent(title));
        var video = VideoData.newBuilder().setThumbnail(VideoThumbnail.newBuilder().setTimestampText(time))
                .setLockupMetadata(ElementTexts.LockupMetadata.newBuilder().setLockupMetadataViewModel(label));
        var watch = ElementTexts.InnertubeCommand.newBuilder()
                .setWatchEndpoint(ElementTexts.WatchEndpoint.newBuilder().setVideoId(id));
        var data = VideoWithContextData.newBuilder().setVideoData(video).setCompact(compact).setCollectionStack(stack)
                .setOnTap(ElementTexts.InnertubeCommandHolder.newBuilder().setInnertubeCommand(watch));
        return element(ElementModel.newBuilder().setVideoWithContextModel(VideoWithContextModel.newBuilder()
                .setData(data)));
    }

    @Test
    public void ambiguousPlaylistRowsKeepTheirOwnTitlesAndOnlyEligibleRowsRequestClassification() {
        String title = "Penguins #edit #shorts";
        String id = "jNQXAC9IVRw";
        for (String video : new String[]{id, "xZz_-0123aB"}) {
            var row = mixedRow(video, title, "2:58", true, 0);
            String marked = FeedTitleModels.cleanShort(row).getType().getComponentType().getModel()
                    .getVideoWithContextModel().getData().getVideoData().getLockupMetadata()
                    .getLockupMetadataViewModel().getTitle().getContent();
            int start = FeedTitleModels.SHORT_CHECK.find(marked);
            assertEquals(video, FeedTitleModels.SHORT_CHECK.decode(marked, start));
            assertEquals(title, marked.substring(0, start));
        }
        for (var row : new Element[]{mixedRow(id, title, "3:01", true, 0), mixedRow(id, title, "", true, 0),
                mixedRow(id, title, "0:19", false, 0), mixedRow(id, title, "0:19", true, 1),
                mixedRow(id, "#tags #only", "0:19", true, 0), mixedRow(id, "No tags", "0:19", true, 0),
                mixedRow("bad/id?", title, "0:19", true, 0)}) {
            assertEquals(row, FeedTitleModels.cleanShort(row));
        }
    }

    private static Element element(ElementModel.Builder model) {
        return Element.newBuilder().setType(
                ElementType.newBuilder().setComponentType(ComponentType.newBuilder().setModel(model))
        ).build();
    }

    private static ListVideoData.Builder listVideo(ByteString title) {
        return ListVideoData.newBuilder()
                .setMetadata(ListVideoMetadata.newBuilder().setTitle(title));
    }

    private static Element compactVideo(ListVideoData.Builder video) {
        return element(ElementModel.newBuilder().setCompactVideoModel(CompactVideoModel.newBuilder()
                .setData(CompactVideoData.newBuilder().setVideoInfo(CompactVideoInfo.newBuilder()
                        .setTexts(CompactVideoTexts.newBuilder()
                                .setTitle(video.getMetadata().getTitle().toStringUtf8()))
                        .setThumbnail(CompactVideoThumbnail.newBuilder().setIsMix(video.getThumbnail().getIsMix()))))));
    }

    private static Element gridVideo(ListVideoData.Builder video) {
        return element(ElementModel.newBuilder().setGridVideoModel(GridVideoModel.newBuilder().setData(video)));
    }

    private static Element feedVideo(VideoData.Builder video) {
        return element(ElementModel.newBuilder().setVideoWithContextModel(VideoWithContextModel.newBuilder()
                .setData(VideoWithContextData.newBuilder().setVideoData(video))));
    }

    @Test
    public void collectsNativeFeedAndChannelCardModels() throws Exception {
        String compactTitle = "Long title of a video in a channel or playlist row";
        String gridTitle = "Long title on a channel home grid";
        String feedTitle = "Long title in a subscription or home feed";
        Element root = Element.newBuilder()
                .addChildren(compactVideo(listVideo(ByteString.copyFromUtf8(compactTitle))))
                .addChildren(gridVideo(listVideo(AttributedText.newBuilder()
                        .setContent(gridTitle).build().toByteString())))
                .addChildren(feedVideo(VideoData.newBuilder()
                        .setMetadata(VideoMetadata.newBuilder().setTitle(feedTitle).setByline("Channel name"))))
                .build();

        Set<String> titles = new HashSet<>();
        FeedTitleModels.collect(Element.parseFrom(root.toByteArray()), titles);
        assertEquals(Set.of(compactTitle, gridTitle, feedTitle), titles);
    }

    @Test
    public void ignoresCollectionTitlesAndEmptyModels() {
        Element root = Element.newBuilder()
                .addChildren(gridVideo(listVideo(ByteString.copyFromUtf8("Playlist"))
                        .setThumbnail(ListVideoThumbnail.newBuilder()
                                .setCollectionCountText(ByteString.copyFromUtf8("12 videos")))))
                .addChildren(compactVideo(listVideo(ByteString.copyFromUtf8("Mix"))
                        .setThumbnail(ListVideoThumbnail.newBuilder().setIsMix(true))))
                .addChildren(feedVideo(VideoData.newBuilder()
                        .setMetadata(VideoMetadata.newBuilder().setTitle("Playlist"))
                        .setThumbnail(VideoThumbnail.newBuilder().setIsPlaylist(true))))
                .addChildren(Element.getDefaultInstance())
                .build();

        Set<String> titles = new HashSet<>();
        FeedTitleModels.collect(root, titles);
        assertEquals(Set.of(), titles);
    }
}
