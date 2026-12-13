/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.PREMIUM_BADGE_STYLE;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.classic;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.protobuf.CodedOutputStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.youtube.innertube.ElementTexts.AttributedText;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoInfo;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoModel;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoTexts;
import app.morphe.extension.youtube.innertube.ElementTexts.CompactVideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.ComponentType;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementType;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupMetadata;
import app.morphe.extension.youtube.innertube.ElementTexts.LockupMetadataViewModel;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoThumbnail;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextData;
import app.morphe.extension.youtube.innertube.ElementTexts.VideoWithContextModel;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * The filters of Premium videos, of the duration and of the keywords on the app versions whose Litho buffers are not
 * protocol buffers (YouTube 20.05), which read the elements of the videos and of the comments. The elements are
 * synthetic: the model that the filters read, after the identifier of the root that the app puts at the start of
 * an element.
 */
@RunWith(RobolectricTestRunner.class)
// Its own sandbox, so the app version and the settings of this test never reach the other suites.
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.components.LegacyElementFilterTest")
public class LegacyElementFilterTest {
    private static final String FEED_ROOT = "video_lockup_with_attachment.eml|0123456789abcdef";
    private static final String SEARCH_ROOT = "compact_video.eml|0123456789abcdef";
    private static final String CHANNEL_ROW_ROOT = "compact_video.eml-fe|0123456789abcdef";

    @Before
    public void setUp() throws Exception {
        FeedFilterHarness.install("20.05.46");
    }

    @After
    public void tearDown() {
        PlayerType.setFromString("NONE");
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_HOME.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_MINIMUM.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.resetToDefault();
        Settings.HIDE_KEYWORD_CONTENT_HOME.resetToDefault();
        Settings.HIDE_KEYWORD_CONTENT_COMMENTS.resetToDefault();
        Settings.HIDE_KEYWORD_CONTENT_PHRASES.resetToDefault();
    }

    @Test
    public void hidesTheVideosWithThePremiumBadgeOnly() throws Exception {
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.save(true);

        assertHidden(withRoot(FEED_ROOT, classic("5:00", PREMIUM_BADGE_STYLE).toByteArray()));
        assertKept(withRoot(FEED_ROOT, classic("5:00", 10).toByteArray()));
        assertKept(withRoot(FEED_ROOT, classic("5:00").toByteArray()));
    }

    @Test
    public void hidesTheVideosOutsideTheDurationRange() throws Exception {
        Settings.HIDE_VIDEOS_BY_DURATION_HOME.save(true);
        Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.save(10L);

        assertHidden(withRoot(FEED_ROOT, classic("45:41").toByteArray()));
        assertKept(withRoot(FEED_ROOT, classic("9:59").toByteArray()));
        assertKept(withRoot(FEED_ROOT, classic("LIVE").toByteArray()));
    }

    @Test
    public void readsTheDurationOfTheSearchResults() throws Exception {
        Settings.HIDE_VIDEOS_BY_DURATION_HOME.save(true);
        Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.save(5L);

        assertHidden(withRoot(SEARCH_ROOT, searchResult("8:15", "Some title").toByteArray()));
        assertKept(withRoot(SEARCH_ROOT, searchResult("4:15", "Some title").toByteArray()));
        // The playlists show the count of their videos where the duration is.
        assertKept(withRoot(SEARCH_ROOT, searchResult("249 videos", "Some title").toByteArray()));
    }

    @Test
    public void hidesTheVideosWithAKeywordInTheTitle() throws Exception {
        Settings.HIDE_KEYWORD_CONTENT_HOME.save(true);
        Settings.HIDE_KEYWORD_CONTENT_PHRASES.save("pasta");

        assertHidden(withRoot(FEED_ROOT, titled("Cooking PASTA at home").toByteArray()));
        assertKept(withRoot(FEED_ROOT, titled("Cooking rice at home").toByteArray()));
        assertHidden(withRoot(SEARCH_ROOT, searchResult("4:15", "Cooking pasta at home").toByteArray()));
        assertKept(withRoot(SEARCH_ROOT, searchResult("4:15", "Cooking rice at home").toByteArray()));
    }

    @Test
    public void hidesTheCommentsWithAKeyword() throws Exception {
        Settings.HIDE_KEYWORD_CONTENT_COMMENTS.save(true);
        Settings.HIDE_KEYWORD_CONTENT_PHRASES.save("spoiler");

        KeywordContentFilter filter = new KeywordContentFilter(true);
        byte[] hidden = comment("Big SPOILER ahead");
        assertTrue(filter.isCommentFiltered(hidden));
        assertFalse(filter.isCommentFiltered(comment("Nice video")));
        assertFalse(filter.isCommentFiltered(java.util.Arrays.copyOf(hidden, hidden.length - 9)));

        Settings.HIDE_KEYWORD_CONTENT_PHRASES.save("comment");
        assertFalse("Do not match the content label itself", filter.isCommentFiltered(hidden));
        Settings.HIDE_KEYWORD_CONTENT_PHRASES.save("스포일러");
        assertTrue(filter.isCommentFiltered(comment("주의: 스포일러")));

        Settings.HIDE_KEYWORD_CONTENT_COMMENTS.save(false);
        assertFalse(filter.isCommentFiltered(comment("주의: 스포일러")));
    }

    @Test
    public void doesNotReadTheRowsOfTheChannelPages() throws Exception {
        Settings.HIDE_KEYWORD_CONTENT_HOME.save(true);
        Settings.HIDE_KEYWORD_CONTENT_PHRASES.save("pasta");
        Settings.HIDE_VIDEOS_BY_DURATION_HOME.save(true);
        Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.save(1L);

        assertKept(withRoot(CHANNEL_ROW_ROOT, searchResult("45:41", "Cooking pasta at home").toByteArray()));
    }

    @Test
    public void keepsTheElementsThatAreNotVideosOrCommentsWithoutReadingThem() throws Exception {
        Settings.HIDE_KEYWORD_CONTENT_HOME.save(true);
        Settings.HIDE_KEYWORD_CONTENT_PHRASES.save("pasta");

        // Not messages: the filter must not read an element that is not a video, so it cannot fail on them.
        byte[] shelf = withRoot("shorts_shelf.eml|0123456789abcdef", new byte[]{(byte) 0xff, (byte) 0xff, 0x01});
        assertKept(shelf);
    }

    @Test
    public void doesNothingWhileTheSettingsAreOff() throws Exception {
        assertKept(withRoot(FEED_ROOT, classic("45:41", PREMIUM_BADGE_STYLE).toByteArray()));
        assertKept(withRoot(SEARCH_ROOT, searchResult("45:41", "Cooking pasta").toByteArray()));
    }

    @Test
    public void givesTheSameAnswerWhenTheAppReadsTheElementAgain() throws Exception {
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.save(true);
        byte[] premium = withRoot(FEED_ROOT, classic("5:00", PREMIUM_BADGE_STYLE).toByteArray());

        assertHidden(premium);
        assertHidden(premium.clone());

        // A change of the setting is seen by the element that the app reads next.
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.save(false);
        assertKept(premium);
    }

    private static void assertHidden(byte[] element) {
        assertArrayEquals(new byte[0], LegacyElementFilter.filterElement(element));
    }

    private static void assertKept(byte[] element) {
        assertSame(element, LegacyElementFilter.filterElement(element));
    }

    /** The element with the identifier of its root where the app has it, before the model. */
    private static byte[] withRoot(String identifier, byte[] model) throws IOException {
        byte[] id = delimited(1, identifier.getBytes(StandardCharsets.US_ASCII));
        byte[] root = delimited(1, delimited(168777401, delimited(3, delimited(172035250, id))));

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.write(root);
        bytes.write(model);
        return bytes.toByteArray();
    }

    private static byte[] delimited(int field, byte[] payload) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream output = CodedOutputStream.newInstance(bytes);
        output.writeByteArray(field, payload);
        output.flush();
        return bytes.toByteArray();
    }

    private static Element element(ElementModel.Builder model) {
        return Element.newBuilder().setType(ElementType.newBuilder()
                .setComponentType(ComponentType.newBuilder().setModel(model))).build();
    }

    private static Element titled(String title) {
        VideoData.Builder video = VideoData.newBuilder()
                .setThumbnail(VideoThumbnail.newBuilder().setTimestampText("5:00"))
                .setLockupMetadata(LockupMetadata.newBuilder().setLockupMetadataViewModel(
                        LockupMetadataViewModel.newBuilder().setTitle(text(title))));

        return element(ElementModel.newBuilder().setVideoWithContextModel(VideoWithContextModel.newBuilder()
                .setData(VideoWithContextData.newBuilder().setVideoData(video))));
    }

    private static Element searchResult(String timestampText, String title) {
        CompactVideoInfo.Builder info = CompactVideoInfo.newBuilder()
                .setThumbnail(CompactVideoThumbnail.newBuilder().setTimestampText(timestampText))
                .setTexts(CompactVideoTexts.newBuilder().setTitle(title));

        return element(ElementModel.newBuilder().setCompactVideoModel(CompactVideoModel.newBuilder()
                .setData(CompactVideoData.newBuilder().setVideoInfo(info))));
    }

    private static byte[] comment(String content) {
        byte[] text = content.getBytes(StandardCharsets.UTF_8);
        ByteBuffer data = ByteBuffer.allocate(80 + text.length + 1).order(ByteOrder.LITTLE_ENDIAN);
        data.putInt(24).put("id.comment.content.label".getBytes(StandardCharsets.US_ASCII));
        data.putInt(158796380).putInt(4).putInt(0).putInt(12);
        // Two tables with a shared vtable. Field zero refers to the next table, then to the UTF-8 string.
        data.putShort((short) 6).putShort((short) 8).putShort((short) 4).putShort((short) 0);
        data.putInt(8).putInt(4).putInt(16).putInt(12);
        data.position(76);
        data.putInt(text.length).put(text);
        return data.array();
    }

    private static AttributedText text(String content) {
        return AttributedText.newBuilder().setContent(content).build();
    }
}
