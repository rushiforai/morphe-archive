/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PinMediaTest {
    @Before @After public void clearRemembered() { PinMedia.forget(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    public @interface Json { String value(); String[] alternate() default {}; }

    public static final class Pin {
        @Json("id") String id = "123456";
        @Json("images") Map<String, Image> images = new HashMap<>();
        @Json("videos") Video videos;
        @Json("is_video") Boolean isVideo;
    }

    public static final class Image {
        @Json("url") String url;
        @Json("width") Double width;
        @Json("height") Double height;

        Image(String url, double width, double height) {
            this.url = url; this.width = width; this.height = height;
        }
    }

    public static final class Video {
        @Json("video_list") Map<String, Image> list = new HashMap<>();
    }

    public static final class BoardCover {
        @Json("id") String id = "123456";
        @Json("images") Map<String, Image> images = new HashMap<>();
    }

    @Test public void suppliedOriginalWinsAndOtherwiseTheLargestUncroppedSizeStandsIn() {
        Pin pin = new Pin();
        pin.images.put("150x150", new Image("https://i.pinimg.com/150x150/crop.jpg", 150, 150));
        assertNull("a square crop isn't the pin's image", PinMedia.source(pin));
        pin.images.put("236x", new Image("https://i.pinimg.com/236x/small.jpg", 236, 354));
        pin.images.put("736x", new Image("https://i.pinimg.com/736x/preview.jpg", 736, 1104));
        PinMedia.Resolution standIn = PinMedia.resolve(pin);
        assertEquals("https://i.pinimg.com/736x/preview.jpg", standIn.source.url);
        assertEquals("736x", standIn.size);
        assertTrue(PinMedia.standIn(standIn));
        assertEquals(Integer.valueOf(736), standIn.width);
        assertEquals(Integer.valueOf(1104), standIn.height);
        pin.images.put("orig", new Image("https://i.pinimg.com/originals/source.png?token=ok", 3000, 2000));
        PinMedia.Resolution original = PinMedia.resolve(pin);
        assertEquals("https://i.pinimg.com/originals/source.png?token=ok", original.source.url);
        assertEquals("image/png", original.source.mime);
        assertEquals(".png", original.source.suffix);
        assertEquals(PinMedia.ORIGINAL, original.size);
        assertFalse(PinMedia.standIn(original));
        assertEquals("https://www.pinterest.com/pin/123456/", PinMedia.pinUrl(pin));
    }

    @Test public void theStandInIsTheWidestTrustedSizeWhateverItsDimensionsSay() {
        Map<String, Object> images = new HashMap<>();
        images.put("1200x", Map.of("url", "https://example.com/1200x/elsewhere.jpg", "width", 1200, "height", 1800));
        images.put("90x", Map.of("url", "https://i.pinimg.com/90x/tiny.jpg", "width", 90, "height", 135));
        images.put("564x", Map.of("url", "https://i.pinimg.com/564x/a.jpg", "width", 564, "height", 846));
        images.put("736x", Map.of("url", "https://i.pinimg.com/736x/b.jpg"));
        images.put("orig", Map.of("url", "https://i.pinimg.com/originals/c.unknown"));
        PinMedia.Resolution media = PinMedia.resolve(Map.of("id", "123", "images", images));
        assertEquals("https://i.pinimg.com/736x/b.jpg", media.source.url);
        assertEquals("736x", media.size);
        assertNull(media.refusal);
        assertNull(media.width);
    }

    @Test public void theAppsOwnOriginalsKeyIsASuppliedOriginalToo() {
        PinMedia.Resolution media = PinMedia.resolve(Map.of("id", "123", "images", Map.of(
                "originals", Map.of("url", "https://i.pinimg.com/originals/source.gif", "width", 480, "height", 270),
                "736x", Map.of("url", "https://i.pinimg.com/736x/preview.jpg"))));
        assertEquals("https://i.pinimg.com/originals/source.gif", media.source.url);
        assertEquals("image/gif", media.source.mime);
        assertEquals(PinMedia.ORIGINALS, media.size);
        assertFalse(PinMedia.standIn(media));
        assertEquals(Integer.valueOf(480), media.width);
    }

    @Test public void originalsLiveBesideTheSuppliedSizeInEveryImageTypeInOrder() {
        List<PinMedia.Source> originals = PinMedia.originals(new PinMedia.Source(
                "https://i.pinimg.com/736x/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg", "image/jpeg", ".jpg"));
        String base = "https://i.pinimg.com/originals/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e";
        assertEquals(4, originals.size());
        String[][] expected = {{".jpg", "image/jpeg"}, {".png", "image/png"}, {".gif", "image/gif"}, {".webp", "image/webp"}};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(base + expected[i][0], originals.get(i).url);
            assertEquals(expected[i][1], originals.get(i).mime);
            assertEquals(expected[i][0], originals.get(i).suffix);
        }
        assertTrue(PinMedia.originals(null).isEmpty());
    }

    @Test public void theLargestPictureWinsAndAnMp4OnlyBreaksATie() {
        Pin pin = new Pin();
        pin.isVideo = true;
        pin.videos = new Video();
        pin.videos.list.put("small", new Image("https://v.pinimg.com/videos/small.mp4", 640, 360));
        pin.videos.list.put("large", new Image("https://v.pinimg.com/videos/large.mp4", 1920, 1080));
        pin.videos.list.put("hls", new Image("https://v.pinimg.com/videos/master.m3u8", 1920, 1080));
        assertEquals("an MP4 as large as the stream", "https://v.pinimg.com/videos/large.mp4", PinMedia.source(pin).url);
        // A stream larger than every MP4 is the one saved, joined into one file (#58).
        pin.videos.list.put("hls", new Image("https://v.pinimg.com/videos/master.m3u8", 3840, 2160));
        PinMedia.Source larger = PinMedia.source(pin);
        assertEquals("https://v.pinimg.com/videos/master.m3u8", larger.url);
        assertTrue(larger.stream);
        pin.videos.list.clear();
        pin.images.put("orig", new Image("https://i.pinimg.com/originals/thumbnail.jpg", 2000, 2000));
        assertNull(PinMedia.source(pin));
        // With no MP4 at all, the stream is saved and joined into one (#27).
        pin.isVideo = null;
        pin.videos.list.put("hls", new Image("https://v.pinimg.com/videos/master.m3u8", 3840, 2160));
        PinMedia.Source stream = PinMedia.source(pin);
        assertEquals("https://v.pinimg.com/videos/master.m3u8", stream.url);
        assertTrue(stream.stream);
        assertEquals("video/mp4", stream.mime);
        assertEquals(".mp4", stream.suffix);
        assertFalse(PinMedia.sourceUrl("https://v.pinimg.com/videos/large.mp4", true).stream);
    }

    @Test public void mapModelsAndMissingDimensionAlternativesAreSupported() {
        Map<String, Object> pin = new HashMap<>();
        pin.put("id", "987");
        pin.put("videos", Map.of("video_list", Map.of(
                "first", Map.of("url", "https://v.pinimg.com/a.mp4"),
                "larger", Map.of("url", "https://v.pinimg.com/b.mp4", "width", 1280, "height", 720))));
        assertEquals("https://v.pinimg.com/b.mp4", PinMedia.source(pin).url);
    }

    @Test public void boardsMalformedIdsAndUntrustedMediaAreRefused() {
        assertNull(PinMedia.pinUrl(Map.of("id", "123")));
        assertNull(PinMedia.pinUrl(new BoardCover()));
        assertNull(PinMedia.pinUrl(Map.of("id", "123/../../login", "images", Map.of())));
        for (String url : new String[] {"http://i.pinimg.com/a.jpg", "https://pinimg.com.evil.test/a.jpg",
                "https://i.pinimg.com@evil.test/a.jpg", "https://user@i.pinimg.com/a.jpg", "file:///a.jpg",
                "https://i.pinimg.com:8443/a.jpg", "https://127.0.0.1/a.jpg", "https://i.pinimg.com/a.jpg\n"}) {
            assertNull(url, PinMedia.mediaUri(url));
        }
        assertNotNull(PinMedia.mediaUri("https://I.PINIMG.COM:443/a.jpg"));
        assertTrue(PinMedia.pinterestUri(PinMedia.webUri("https://accounts.pinterest.com/login/")));
        assertTrue(PinMedia.pinterestUri(PinMedia.webUri("https://www.pinterest.co.uk/pin/123/")));
        assertTrue(PinMedia.pinterestUri(PinMedia.webUri("https://pin.it/short")));
        assertTrue(PinMedia.pinterestUri(PinMedia.webUri("https://www.pinterest.de/pin/123/")));
        assertFalse(PinMedia.pinterestUri(PinMedia.webUri("https://www.example.com/page")));
        // A host that only starts with Pinterest's name isn't Pinterest's, so the browser gets it.
        assertFalse(PinMedia.pinterestUri(PinMedia.webUri("https://pinterest.evil.example/pin/123/")));
        assertFalse(PinMedia.pinterestUri(PinMedia.webUri("https://www.pinterest.com.evil.example/pin/123/")));
    }

    @Test public void suppliedMetadataBelongsToTheSelectedOriginalOrMp4() {
        Pin pin = new Pin();
        pin.images.put("orig", new Image("https://i.pinimg.com/originals/source.png", 3000, 2000));
        PinMedia.Resolution image = PinMedia.resolve(pin);
        assertNull(image.refusal);
        assertEquals(Integer.valueOf(3000), image.width);
        assertEquals(Integer.valueOf(2000), image.height);
        assertEquals("image/png", image.urlType);
        pin.videos = new Video();
        pin.videos.list.put("mp4", new Image("https://v.pinimg.com/source.mp4", 1920, 1080));
        pin.videos.list.put("adaptive", new Image("https://v.pinimg.com/master.m3u8", 1280, 720));
        PinMedia.Resolution video = PinMedia.resolve(pin);
        assertEquals(Integer.valueOf(1920), video.width);
        assertEquals(Integer.valueOf(1080), video.height);
        assertEquals("video/mp4", video.urlType);
        assertEquals("https://v.pinimg.com/source.mp4", video.source.url);
    }

    @Test public void missingInvalidAndFractionalDimensionsStayUnknown() {
        for (Object value : new Object[]{"1920", -1, 0, 100001, Double.NaN, Double.POSITIVE_INFINITY, 2.5}) {
            PinMedia.Resolution media = PinMedia.resolve(Map.of("id", "123", "images", Map.of("orig", Map.of(
                    "url", "https://i.pinimg.com/source.jpg", "width", value))));
            assertNotNull(media.source);
            assertNull(media.width);
            assertNull(media.height);
        }
        PinMedia.Resolution absent = PinMedia.resolve(Map.of("id", "123", "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/source.jpg"))));
        assertNull(absent.width);
        assertNull(absent.height);
    }

    @Test public void anIdeaPinWithVideoPagesIsNeverSavedAsItsCover() {
        Map<String, Object> cover = Map.of("736x", Map.of("url", "https://i.pinimg.com/736x/aa/bb/cc/cover.jpg"));
        PinMedia.Resolution video = PinMedia.resolve(Map.of("id", "123", "images", cover,
                "story_pin_data", Map.of("total_video_duration", "0:15")));
        assertEquals(PinMedia.Refusal.MP4_MISSING, video.refusal);
        assertNull(video.source);
        for (String still : new String[]{"0", "0.0", "00:00", ""}) {
            PinMedia.Resolution image = PinMedia.resolve(Map.of("id", "123", "images", cover,
                    "story_pin_data", Map.of("total_video_duration", still)));
            assertEquals(still, "https://i.pinimg.com/736x/aa/bb/cc/cover.jpg", image.source.url);
        }
        assertEquals("pages without a duration", "736x", PinMedia.resolve(Map.of("id", "123", "images", cover,
                "story_pin_data", Map.of("page_count", 3))).size);
    }

    private static final Map<String, Object> COVER = Map.of("736x", Map.of("url", "https://i.pinimg.com/736x/aa/bb/cc/cover.jpg"));
    private static final String SMALL = "https://v1.pinimg.com/videos/iht/expmp4/aa/bb/small.mp4";
    private static final String LARGE = "https://v1.pinimg.com/videos/iht/expmp4/aa/bb/large.mp4";
    private static final String STREAM = "https://v1.pinimg.com/videos/iht/hls/aa/bb/master.m3u8";

    private static Map<String, Object> rendition(String url, int width, int height) {
        return Map.of("url", url, "width", width, "height", height);
    }

    /** The video an idea pin's page or video block carries, under the keys 14.45.0 asks the API for. */
    private static Map<String, Object> pageVideo() {
        return Map.of("video_list", Map.of(
                "V_HEVC_MP4_T1_V2", rendition(SMALL, 240, 426),
                "V_HEVC_MP4_T5_V2", rendition(LARGE, 1080, 1920),
                "V_HLSV3_MOBILE", rendition(STREAM, 1080, 1920)));
    }

    private static PinMedia.Resolution ideaPin(Map<String, Object> story) {
        return PinMedia.resolve(Map.of("id", "123", "images", COVER, "story_pin_data", story));
    }

    @Test public void anIdeaPinsVideoIsFoundOnItsPages() {
        PinMedia.Resolution onPage = ideaPin(Map.of("total_video_duration", "0:15",
                "pages", List.of(Map.of("video", pageVideo()))));
        assertEquals("the largest MP4 on the page", LARGE, onPage.source.url);
        assertEquals("video/mp4", onPage.source.mime);
        assertNull(onPage.refusal);
        assertEquals(Integer.valueOf(1080), onPage.width);
        assertEquals(PinMedia.Kind.VIDEO, PinMedia.kind(onPage));

        assertEquals("in a video block", LARGE, ideaPin(Map.of("pages", List.of(Map.of("blocks", List.of(
                Map.of("image", COVER), Map.of("video", pageVideo())))))).source.url);
        assertEquals("the preview pages a grid pin carries", LARGE, ideaPin(Map.of(
                "pages_preview", List.of(Map.of("video", pageVideo())))).source.url);
        assertEquals("a still page before the video page", LARGE, ideaPin(Map.of("pages", List.of(
                Map.of("image", COVER), Map.of("video", pageVideo())))).source.url);
    }

    @Test public void anIdeaPageOfferingOnlyAStreamIsJoinedAndADashManifestStaysRefused() {
        PinMedia.Resolution stream = ideaPin(Map.of("pages", List.of(Map.of("video", Map.of("video_list", Map.of(
                "V_HLSV3_MOBILE", rendition(STREAM, 720, 1280)))))));
        assertEquals(STREAM, stream.source.url);
        assertTrue(stream.source.stream);

        PinMedia.Resolution dash = ideaPin(Map.of("total_video_duration", "0:15", "pages", List.of(Map.of("video", Map.of("video_list", Map.of(
                "V_DASH_HEVC", rendition("https://v1.pinimg.com/videos/iht/dash/aa/bb/master.mpd", 720, 1280)))))));
        assertNull("never the cover", dash.source);
        assertEquals(PinMedia.Refusal.ADAPTIVE_VIDEO, dash.refusal);
    }

    @Test public void aPinsOwnVideoComesFirstAndStillPagesKeepTheImage() {
        PinMedia.Resolution own = PinMedia.resolve(Map.of("id", "123", "images", COVER,
                "videos", Map.of("video_list", Map.of("V_720P", rendition(SMALL, 720, 1280))),
                "story_pin_data", Map.of("pages", List.of(Map.of("video", pageVideo())))));
        assertEquals(SMALL, own.source.url);

        PinMedia.Resolution still = ideaPin(Map.of("total_video_duration", "0",
                "pages", List.of(Map.of("image", COVER), Map.of("blocks", List.of(Map.of("image", COVER))))));
        assertEquals("https://i.pinimg.com/736x/aa/bb/cc/cover.jpg", still.source.url);
        assertEquals(PinMedia.Kind.IMAGE, PinMedia.kind(still));
    }

    /** Pinterest's own models: a page's blocks are wrappers with no JSON names, one slot per block type. */
    @Test public void anIdeaPinsVideoBlockIsReadThroughPinterestsBlockWrapper() {
        Video video = new Video();
        video.list.put("V_HEVC_MP4_T1_V2", new Image(SMALL, 240, 426));
        video.list.put("V_HEVC_MP4_T5_V2", new Image(LARGE, 1080, 1920));
        IdeaPage page = new IdeaPage();
        page.blocks = List.of(new BlockSlot(new ImageBlock(), null), new BlockSlot(null, new VideoBlock(video)));
        IdeaPin pin = new IdeaPin();
        pin.story.pages = List.of(page);
        assertEquals(LARGE, PinMedia.resolve(pin).source.url);

        IdeaPage onPage = new IdeaPage();
        onPage.video = video;
        pin.story.pages = List.of(onPage);
        assertEquals(LARGE, PinMedia.resolve(pin).source.url);
    }

    public static final class IdeaPin {
        @Json("id") String id = "123456";
        @Json("images") Map<String, Image> images = new HashMap<>();
        @Json("videos") Video videos;
        @Json("story_pin_data") IdeaData story = new IdeaData();
    }

    public static final class IdeaData {
        @Json("pages") List<IdeaPage> pages;
        @Json("total_video_duration") String duration = "0:15";
    }

    public static final class IdeaPage {
        @Json("video") Video video;
        @Json("blocks") List<BlockSlot> blocks;
    }

    public static final class BlockSlot {
        final ImageBlock image;
        final VideoBlock video;

        BlockSlot(ImageBlock image, VideoBlock video) {
            this.image = image; this.video = video;
        }
    }

    public static final class ImageBlock {
        @Json("block_type") Integer type = 2;
    }

    public static final class VideoBlock {
        @Json("video") Video video;

        VideoBlock(Video video) {
            this.video = video;
        }
    }

    @Test public void knownPinsCarrySpecificRefusalsWithoutGuessingAMediaSource() {
        assertEquals(PinMedia.Refusal.IMAGE_MISSING, PinMedia.resolve(Map.of("id", "123", "images", Map.of())).refusal);
        assertEquals("a crop alone is no image", PinMedia.Refusal.IMAGE_MISSING, PinMedia.resolve(Map.of("id", "123", "images", Map.of(
                "150x150", Map.of("url", "https://i.pinimg.com/150x150/crop.jpg")))).refusal);
        PinMedia.Resolution elsewhere = PinMedia.resolve(Map.of("id", "123", "images", Map.of(
                "150x150", Map.of("url", "https://i.pinimg.com/150x150/crop.jpg"),
                "474x", Map.of("url", "https://i.pinimg.com/474x/aa/bb/cc/a.unknown"),
                "736x", Map.of("url", "https://example.com/736x/elsewhere.jpg", "width", 736.0, "height", 1104.0))));
        assertEquals("the widest supplied size explains it", PinMedia.Refusal.PUBLIC_LINK, elsewhere.refusal);
        assertEquals(Integer.valueOf(736), elsewhere.width);
        assertEquals(PinMedia.Refusal.IMAGE_TYPE, PinMedia.resolve(Map.of("id", "123", "images", Map.of(
                "236x", Map.of("url", "https://i.pinimg.com/236x/aa/bb/cc/a.svg")))).refusal);
        PinMedia.Resolution unknownType = PinMedia.resolve(Map.of("id", "123", "images", Map.of("orig", Map.of(
                "url", "https://i.pinimg.com/source.unknown"))));
        assertEquals(PinMedia.Refusal.IMAGE_TYPE, unknownType.refusal);
        assertNull(unknownType.urlType);
        assertNull(unknownType.source);
        assertEquals(PinMedia.Refusal.PUBLIC_LINK, PinMedia.resolve(Map.of("id", "123", "images", Map.of("orig", Map.of(
                "url", "https://outside.example/source.jpg")))).refusal);
        assertEquals(PinMedia.Refusal.MP4_MISSING, PinMedia.resolve(Map.of("id", "123", "is_video", true,
                "images", Map.of("orig", Map.of("url", "https://i.pinimg.com/thumbnail.jpg")))).refusal);
        PinMedia.Resolution adaptive = PinMedia.resolve(Map.of("id", "123", "videos", Map.of("video_list", Map.of(
                "adaptive", Map.of("url", "https://v.pinimg.com/master.mpd")))));
        assertEquals(PinMedia.Refusal.ADAPTIVE_VIDEO, adaptive.refusal);
        assertNull(adaptive.source);
        assertNull(adaptive.urlType);
        // An HLS stream is saved by joining its parts (#27). Its link is the playlist's.
        PinMedia.Resolution streamed = PinMedia.resolve(Map.of("id", "123", "videos", Map.of("video_list", Map.of(
                "adaptive", Map.of("url", "https://v.pinimg.com/master.mpd"),
                "hls", Map.of("url", "https://v.pinimg.com/videos/iht/hls/0b/b2/master.m3u8", "width", 720, "height", 1280)))));
        assertNull(streamed.refusal);
        assertTrue(streamed.source.stream);
        assertEquals("https://v.pinimg.com/videos/iht/hls/0b/b2/master.m3u8", streamed.source.url);
        assertEquals(HlsPlaylist.TYPE, streamed.urlType);
        assertEquals(Integer.valueOf(720), streamed.width);
        assertEquals(Integer.valueOf(1280), streamed.height);
        // Off the media host, a playlist is no source.
        assertNull(PinMedia.resolve(Map.of("id", "123", "videos", Map.of("video_list", Map.of(
                "hls", Map.of("url", "https://outside.example/master.m3u8"))))).source);
    }

    private static final String HLS_AVC = "https://v1.pinimg.com/videos/iht/hls/aa/bb/cc/aabbcc.m3u8";
    private static final String HLS_HEVC = "https://v1.pinimg.com/videos/iht/hevc/aa/bb/cc/aabbcc.m3u8";
    private static final String MP4_T1 = "https://v1.pinimg.com/videos/iht/hevcMp4V2/t1/aa/bb/cc/aabbcc.mp4";
    private static final String MP4_T4 = "https://v1.pinimg.com/videos/iht/hevcMp4V2/t4/aa/bb/cc/aabbcc.mp4";
    private static final String DASH = "https://v1.pinimg.com/videos/iht/dash/aa/bb/cc/aabbcc.mpd";

    /**
     * #58: the pin came with 720p as H.264 and HEVC streams and only a 360p HEVC MP4 tier, the
     * shape 14.45.0's video field set asks for. The 360p MP4 used to win because it was an MP4.
     */
    private static Map<String, Object> issue58Videos() {
        Map<String, Object> list = new HashMap<>();
        list.put("V_HLSV3_MOBILE", rendition(HLS_AVC, 720, 1280));
        list.put("V_HLS_HEVC", rendition(HLS_HEVC, 720, 1280));
        list.put("V_DASH_HEVC", rendition(DASH, 720, 1280));
        list.put("V_HEVC_MP4_T1_V2", rendition(MP4_T1, 360, 640));
        return list;
    }

    @Test public void issue58TheLargestVideoIsSavedNotTheOnlyMp4() {
        PinMedia.Resolution media = PinMedia.resolve(Map.of("id", "604045368818809323", "is_video", true,
                "images", COVER, "videos", Map.of("video_list", issue58Videos())));
        assertEquals("720p H.264 stream over the 360p MP4 and the HEVC stream", HLS_AVC, media.source.url);
        assertTrue(media.source.stream);
        assertEquals(Integer.valueOf(720), media.width);
        assertEquals(Integer.valueOf(1280), media.height);
        assertEquals(PinMedia.Kind.VIDEO, PinMedia.kind(media));

        // Pinterest's own model classes, not maps, choose the same way.
        Pin pin = new Pin();
        pin.isVideo = true;
        pin.videos = new Video();
        pin.videos.list.put("V_HEVC_MP4_T1_V2", new Image(MP4_T1, 360, 640));
        pin.videos.list.put("V_HLS_HEVC", new Image(HLS_HEVC, 720, 1280));
        pin.videos.list.put("V_HLSV3_MOBILE", new Image(HLS_AVC, 720, 1280));
        assertEquals(HLS_AVC, PinMedia.source(pin).url);

        // An idea pin's page and a video block go through the same chooser.
        assertEquals(HLS_AVC, ideaPin(Map.of("total_video_duration", "0:15",
                "pages", List.of(Map.of("video", Map.of("video_list", issue58Videos()))))).source.url);
        assertEquals(HLS_AVC, ideaPin(Map.of("pages", List.of(Map.of("blocks", List.of(
                Map.of("image", COVER), Map.of("video", Map.of("video_list", issue58Videos()))))))).source.url);
    }

    /**
     * #58 as Pinterest 14.46.0 sent it for the reporter's pin: every HEVC MP4 tier says 720x1280,
     * the source's size, while the T1 file is really 360 px wide. Only the file names tell them apart.
     */
    @Test public void issue58TheTierFileNameSaysHowWideItReallyIs() {
        String base = "https://v1.pinimg.com/videos/iht/h265-pt-mp4/c9/68/df/c968dfebdfc3fbd093e2c596e98cef1f";
        Map<String, Object> list = new HashMap<>();
        list.put("V_HEVC_MP4_T1_V2", rendition(base + "_360w_t1.mp4", 720, 1280));
        list.put("V_HEVC_MP4_T2_V2", rendition(base + "_720w_t1.mp4", 720, 1280));
        list.put("V_HEVC_MP4_T3_V2", rendition(base + "_720w_t2.mp4", 720, 1280));
        list.put("V_HLS_HEVC", rendition(HLS_HEVC, 720, 1280));
        list.put("V_DASH_HEVC", rendition(DASH, 720, 1280));
        assertEquals("the biggest 720 px tier, not the first key", base + "_720w_t2.mp4",
                PinMedia.source(Map.of("id", "604045368818809323", "is_video", true, "images", COVER,
                        "videos", Map.of("video_list", list))).url);

        // With only the 360 px tier as an MP4, the 720p stream is bigger and wins.
        list.remove("V_HEVC_MP4_T2_V2");
        list.remove("V_HEVC_MP4_T3_V2");
        assertEquals(HLS_HEVC, PinMedia.source(Map.of("id", "1", "images", COVER,
                "videos", Map.of("video_list", list))).url);

        assertEquals(360, PinMedia.namedWidth(base + "_360w_t1.mp4?x=1"));
        assertEquals(2, PinMedia.namedTier(base + "_720w_t2.mp4"));
        assertEquals(0, PinMedia.namedWidth(MP4_T1));
        assertEquals(720.0 * 1280, PinMedia.videoArea(rendition(base + "_720w_t1.mp4", 720, 1280)), 0.001);
        assertEquals(360.0 * 640, PinMedia.videoArea(rendition(base + "_360w_t1.mp4", 720, 1280)), 0.001);
    }

    /**
     * #77 as Pinterest 14.47.0 sent it (Debug log, 2026-12-25): five HEVC MP4 tiers and three
     * streams, every one 720x1280, and no width or tier in the file names. The tie went to T1, the
     * smallest file, so a saved video looked worse than it played.
     */
    @Test public void issue77TheTopTierWinsWhenEveryTierSaysTheSameSize() {
        Map<String, Object> list = new HashMap<>();
        list.put("V_DASH_HEVC", rendition(DASH, 720, 1280));
        for (int tier = 1; tier <= 5; tier++) {
            list.put("V_HEVC_MP4_T" + tier + "_V2", rendition(MP4_T1.replace("/t1/", "/t" + tier + "/"), 720, 1280));
        }
        list.put("V_HLSV3_MOBILE", rendition(HLS_AVC, 720, 1280));
        list.put("V_HLS_HEVC", rendition(HLS_HEVC, 720, 1280));
        String top = MP4_T1.replace("/t1/", "/t5/");
        assertEquals("T5, not the first key", top, PinMedia.source(Map.of("id", "48061921672907234",
                "is_video", true, "images", COVER, "videos", Map.of("video_list", list))).url);

        // Pinterest's own model classes choose the same way.
        Pin pin = new Pin();
        pin.isVideo = true;
        pin.videos = new Video();
        pin.videos.list.put("V_HEVC_MP4_T1_V2", new Image(MP4_T1, 720, 1280));
        pin.videos.list.put("V_HEVC_MP4_T3_V2", new Image(MP4_T1.replace("/t1/", "/t3/"), 720, 1280));
        pin.videos.list.put("V_HLSV3_MOBILE", new Image(HLS_AVC, 720, 1280));
        assertEquals(MP4_T1.replace("/t1/", "/t3/"), PinMedia.source(pin).url);

        assertEquals(5, PinMedia.keyTier("V_HEVC_MP4_T5_V2"));
        assertEquals(4, PinMedia.keyTier("V_AV1_V2_MP4_T4"));
        assertEquals(0, PinMedia.keyTier("V_HLSV3_MOBILE"));
        assertEquals(0, PinMedia.keyTier("V_720P"));
        // A tier the file name gives still comes first: 14.46.0's T3 was _720w_t2.mp4, its T2 _720w_t1.mp4.
        assertTrue(PinMedia.tier("V_HEVC_MP4_T3_V2", "https://v1.pinimg.com/x/aa_720w_t2.mp4")
                > PinMedia.tier("V_HEVC_MP4_T2_V2", "https://v1.pinimg.com/x/aa_720w_t1.mp4"));
    }

    @Test public void atTheSameSizeAnMp4WinsThenH264BeforeHevcBeforeAv1() {
        Map<String, Object> list = issue58Videos();
        list.put("V_HEVC_MP4_T4_V2", rendition(MP4_T4, 720, 1280));
        assertEquals("an MP4 as large as the streams", MP4_T4, PinMedia.source(Map.of("id", "1", "images", COVER,
                "videos", Map.of("video_list", list))).url);
        String av1 = "https://v1.pinimg.com/videos/iht/av1Mp4V2/t4/aa/bb/cc/aabbcc.mp4";
        String avc = "https://v1.pinimg.com/videos/iht/720p/aa/bb/cc/aabbcc.mp4";
        list.put("V_AV1_V2_MP4_T4", rendition(av1, 720, 1280));
        assertEquals("HEVC before AV1", MP4_T4, PinMedia.source(Map.of("id", "1", "images", COVER,
                "videos", Map.of("video_list", list))).url);
        list.put("V_720P", rendition(avc, 720, 1280));
        assertEquals("H.264 before both", avc, PinMedia.source(Map.of("id", "1", "images", COVER,
                "videos", Map.of("video_list", list))).url);
        list.put("V_AV1_V2_MP4_T5", rendition(av1.replace("/t4/", "/t5/"), 1080, 1920));
        assertEquals("a larger picture still wins whatever its codec", av1.replace("/t4/", "/t5/"),
                PinMedia.source(Map.of("id", "1", "images", COVER, "videos", Map.of("video_list", list))).url);

        assertEquals(PinMedia.AVC, PinMedia.codec("V_HLSV3_MOBILE", HLS_AVC));
        assertEquals(PinMedia.HEVC, PinMedia.codec("V_HLS_HEVC", HLS_HEVC));
        assertEquals(PinMedia.HEVC, PinMedia.codec("V_HEVC_MP4_T1_V2", MP4_T1));
        assertEquals("the folder alone names it", PinMedia.HEVC, PinMedia.codec("other", MP4_T1));
        assertEquals(PinMedia.AV1, PinMedia.codec("V_AV1_V2_MP4_T1", av1));
        assertEquals(PinMedia.AVC, PinMedia.codec("V_720P", null));
    }

    @Test public void unknownModelsDoNotGetAResolutionOrRefusal() {
        for (Object model : new Object[]{null, new Object(), Map.of("id", "123"), new BoardCover()}) {
            assertNull(PinMedia.resolve(model));
        }
    }

    /** #71: a 236x-only closeup model preserves the sharper resolution already seen for the same pin and hash. */
    @Test public void sharperFeedResolutionIsPreservedWhenCloseupCarriesOnly236x() {
        String hashPath = "0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg";
        Map<String, Object> feedPin = Map.of("id", "717171", "images", Map.of(
                "736x", Map.of("url", "https://i.pinimg.com/736x/" + hashPath, "width", 720, "height", 649),
                "236x", Map.of("url", "https://i.pinimg.com/236x/" + hashPath, "width", 235, "height", 212)));
        Map<String, Object> closeupPin = Map.of("id", "717171", "images", Map.of(
                "236x", Map.of("url", "https://i.pinimg.com/236x/" + hashPath, "width", 235, "height", 212)));
        PinMedia.Resolution feed = PinMedia.resolve(feedPin);
        assertEquals("736x", feed.size);
        assertEquals(Integer.valueOf(720), feed.width);

        PinMedia.Resolution closeup = PinMedia.resolve(closeupPin);
        assertEquals("https://i.pinimg.com/736x/" + hashPath, closeup.source.url);
        assertEquals("736x", closeup.size);
        assertEquals(Integer.valueOf(720), closeup.width);
        assertEquals(Integer.valueOf(649), closeup.height);

        // A different image hash on the same pin id (e.g. an edited pin) is never crossed with the earlier one.
        String otherHash = "aa/bb/cc/aabbcc05de960e1fee5da5e9c4e8f12e.jpg";
        PinMedia.Resolution edited = PinMedia.resolve(Map.of("id", "717171", "images", Map.of(
                "236x", Map.of("url", "https://i.pinimg.com/236x/" + otherHash, "width", 235, "height", 212))));
        assertEquals("https://i.pinimg.com/236x/" + otherHash, edited.source.url);
        assertEquals("236x", edited.size);
    }

    /** #71: a sized URL mislabeled under orig still counts as a stand-in and yields to wider display sizes. */
    @Test public void mislabeledSizedUrlUnderOrigStillStandsInAndYieldsToWiderSizes() {
        String hashPath = "0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg";
        PinMedia.Resolution onlyOrigSized = PinMedia.resolve(Map.of("id", "717172", "images", Map.of(
                "orig", Map.of("url", "https://i.pinimg.com/236x/" + hashPath, "width", 235, "height", 212))));
        assertTrue(PinMedia.standIn(onlyOrigSized));
        assertEquals("236x", onlyOrigSized.size);
        assertFalse(PinMedia.originals(onlyOrigSized.source).isEmpty());

        PinMedia.Resolution with736 = PinMedia.resolve(Map.of("id", "717173", "images", Map.of(
                "orig", Map.of("url", "https://i.pinimg.com/236x/" + hashPath, "width", 235, "height", 212),
                "736x", Map.of("url", "https://i.pinimg.com/736x/" + hashPath, "width", 720, "height", 649))));
        assertEquals("https://i.pinimg.com/736x/" + hashPath, with736.source.url);
        assertEquals("736x", with736.size);
    }

    /** The precompiled id check answers exactly as String.matches("[0-9]{1,30}") did. */
    @Test public void aNumericIdIsOneToThirtyAsciiDigits() {
        String thirty = "123456789012345678901234567890";
        String[] samples = {"0", "123456", thirty, thirty + "1", "", "12a", "-1", " 1", "1 ", "1\n",
                "1.0", "+1", new String(new char[] {ARABIC_INDIC_FOUR})};
        for (String sample : samples) {
            assertEquals(sample, sample.matches("[0-9]{1,30}"), PinMedia.isNumericId(sample));
        }
        assertFalse(PinMedia.isNumericId(null));
        assertTrue(PinMedia.isNumericId(thirty));
        assertFalse(PinMedia.isNumericId(thirty + "1"));
        assertEquals("123456", PinMedia.id(new Pin()));
        Pin lettered = new Pin();
        lettered.id = "12a";
        assertNull(PinMedia.id(lettered));
    }

    /** A digit outside ASCII, which [0-9] never matched. */
    private static final char ARABIC_INDIC_FOUR = (char) 0x0664;
}
