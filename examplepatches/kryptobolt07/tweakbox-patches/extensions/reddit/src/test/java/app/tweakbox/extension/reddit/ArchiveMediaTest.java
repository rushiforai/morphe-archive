package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ArchiveMediaTest {
    private static final String T3 = "t3_abc123";

    private static JSONObject post(String json) throws Exception {
        JSONObject post = new JSONObject(json);
        if (!post.has("id")) post.put("id", "abc123");
        if (!post.has("title")) post.put("title", "A title");
        return post;
    }

    private static String preview(String url) {
        return "{\"source\":{\"url\":\"" + url + "&amp;s=x\",\"width\":2000,\"height\":1000},"
                + "\"resolutions\":[{\"url\":\"https://p/108?width=108&amp;s=a\",\"width\":108,\"height\":54},"
                + "{\"url\":\"https://p/640?width=640&amp;s=b\",\"width\":640,\"height\":320},"
                + "{\"url\":\"https://p/1080?width=1080&amp;s=c\",\"width\":1080,\"height\":540}]}";
    }

    @Test
    public void imageUsesPreviewSizesAndUnescapesUrls() throws Exception {
        JSONObject p = post("{\"url\":\"https://i.redd.it/pic.jpeg\",\"post_hint\":\"image\","
                + "\"preview\":{\"images\":[" + preview("https://p/src?a=1") + "]}}");
        assertEquals(ArchiveMedia.Kind.IMAGE, ArchiveMedia.kind(p));
        JSONObject media = (JSONObject) ArchiveMedia.media(p);
        assertEquals("Media", media.getString("__typename"));
        assertEquals("IMAGE", media.getString("typeHint"));
        JSONObject still = media.getJSONObject("still");
        assertEquals("https://p/108?width=108&s=a", still.getJSONObject("small").getString("url"));
        assertEquals(540, still.getJSONObject("xxxlarge").getJSONObject("dimensions").getInt("height"));
        assertTrue(still.isNull("medium"));
        assertEquals("https://p/640?width=640&s=b", still.getJSONObject("midlarge480").getString("url"));
        assertEquals("https://p/src?a=1&s=x", still.getJSONObject("source").getString("url"));
        assertEquals(2000, still.getJSONObject("source").getJSONObject("dimensions").getInt("width"));
        assertTrue(media.isNull("animated") && media.isNull("streaming") && media.isNull("video"));
        assertTrue(media.getJSONObject("obfuscated_still").isNull("source"));

        JSONObject cell = ArchiveMedia.cell(p, T3, false, "t5_x");
        assertEquals("ImageCell", cell.getString("__typename"));
        assertEquals("https://p/1080?width=1080&s=c", cell.getJSONObject("media").getString("path"));
        assertEquals("SW1hZ2VDZWxsLXQzX2FiYzEyMw==", cell.getString("id"));
    }

    @Test
    public void imageWithoutPreviewKeepsTheDirectLinkWithThumbnailProportions() throws Exception {
        JSONObject p = post("{\"url\":\"https://i.redd.it/pic.png\",\"thumbnail\":\"https://t/x.jpg\","
                + "\"thumbnail_width\":140,\"thumbnail_height\":70}");
        assertEquals(ArchiveMedia.Kind.IMAGE, ArchiveMedia.kind(p));
        JSONObject source = ((JSONObject) ArchiveMedia.media(p)).getJSONObject("still").getJSONObject("source");
        assertEquals("https://i.redd.it/pic.png", source.getString("url"));
        assertEquals(540, source.getJSONObject("dimensions").getInt("height"));
        assertEquals("https://t/x.jpg", ((JSONObject) ArchiveMedia.thumbnail(p)).getString("url"));
    }

    @Test
    public void galleryFollowsGalleryDataAndSkipsFailedEntries() throws Exception {
        JSONObject p = post("{\"is_gallery\":true,"
                + "\"gallery_data\":{\"items\":[{\"media_id\":\"bbb\",\"id\":22,\"caption\":\"second first\","
                + "\"outbound_url\":\"https://shop.example.com/x\"},{\"media_id\":\"dead\",\"id\":23},"
                + "{\"media_id\":\"aaa\",\"id\":21}]},"
                + "\"media_metadata\":{\"aaa\":{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/png\","
                + "\"p\":[{\"x\":108,\"y\":216,\"u\":\"https://p/a108?x=1&amp;y=2\"}],"
                + "\"s\":{\"x\":1000,\"y\":2000,\"u\":\"https://p/asrc\"}},"
                + "\"bbb\":{\"status\":\"valid\",\"e\":\"AnimatedImage\",\"m\":\"image/gif\","
                + "\"p\":[{\"x\":216,\"y\":216,\"u\":\"https://p/b216\"}],"
                + "\"s\":{\"x\":500,\"y\":500,\"gif\":\"https://i.redd.it/bbb.gif\",\"mp4\":\"https://p/b.mp4\"}},"
                + "\"dead\":{\"status\":\"failed\",\"e\":\"Image\"}}}");
        assertEquals(ArchiveMedia.Kind.GALLERY, ArchiveMedia.kind(p));
        assertTrue(ArchiveMedia.media(p) == JSONObject.NULL);
        JSONArray items = ((JSONObject) ArchiveGallery.gallery(p)).getJSONArray("items");
        assertEquals(2, items.length());
        JSONObject first = items.getJSONObject(0);
        assertEquals("PostGalleryItem", first.getString("__typename"));
        assertEquals("22", first.getString("id"));
        assertEquals("second first", first.getString("caption"));
        assertEquals("shop.example.com", first.getString("displayAddress"));
        JSONObject gif = first.getJSONObject("media");
        assertEquals("ImageAsset", gif.getString("__typename"));
        assertEquals("bbb", gif.getString("id"));
        assertEquals("image/gif", gif.getString("mimetype"));
        assertEquals("https://i.redd.it/bbb.gif", gif.getString("url"));
        assertEquals("VALID", gif.getString("status"));
        assertEquals("https://p/b216", gif.getJSONObject("medium").getString("url"));
        assertTrue(gif.isNull("obfuscated_medium") && gif.has("obfuscated_xxxlarge"));
        JSONObject second = items.getJSONObject(1).getJSONObject("media");
        assertEquals("https://i.redd.it/aaa.png", second.getString("url"));
        assertEquals(2000, second.getInt("height"));
        assertEquals("https://p/a108?x=1&y=2", second.getJSONObject("small").getString("url"));

        assertNull(ArchiveMedia.cell(p, T3, true, null));
        for (String id : Arrays.asList("aaa", "bbb")) {
            p.getJSONObject("media_metadata").getJSONObject(id).put("o", new JSONArray()
                    .put(new JSONObject().put("x", 216).put("y", 216).put("u", "https://p/blur-" + id)));
        }
        JSONObject cell = ArchiveMedia.cell(p, T3, true, null);
        assertEquals("https://p/blur-bbb", cell.getJSONArray("pages").getJSONObject(0)
                .getJSONObject("image").getString("obfuscatedPath"));
        assertEquals("https://p/blur-aaa", cell.getJSONArray("pages").getJSONObject(1)
                .getJSONObject("image").getString("obfuscatedPath"));
        assertEquals("GalleryCell", cell.getString("__typename"));
        assertEquals(2, cell.getJSONArray("pages").length());
        assertEquals("https://p/b216", cell.getJSONArray("pages").getJSONObject(0).getJSONObject("image")
                .getString("path"));
        assertTrue(cell.getJSONArray("pages").getJSONObject(0).getJSONObject("image").getBoolean("isObfuscated"));
        assertEquals(1080, cell.getInt("height"));
    }

    @Test
    public void redditVideoKeepsStreamsAndGifFlag() throws Exception {
        JSONObject p = post("{\"url\":\"https://v.redd.it/vid1\",\"is_video\":true,"
                + "\"secure_media\":{\"reddit_video\":{\"dash_url\":\"https://v.redd.it/vid1/DASHPlaylist.mpd?a=1&amp;b=2\","
                + "\"hls_url\":\"https://v.redd.it/vid1/HLSPlaylist.m3u8\",\"fallback_url\":\"https://v.redd.it/vid1/DASH_720.mp4\","
                + "\"width\":720,\"height\":1280,\"duration\":73,\"is_gif\":true}},"
                + "\"preview\":{\"images\":[" + preview("https://p/poster?a=1") + "]},\"subreddit\":\"sub\"}");
        assertEquals(ArchiveMedia.Kind.VIDEO, ArchiveMedia.kind(p));
        JSONObject media = (JSONObject) ArchiveMedia.media(p);
        assertEquals("VIDEO", media.getString("typeHint"));
        JSONObject streaming = media.getJSONObject("streaming");
        assertEquals("StreamingMedia", streaming.getString("__typename"));
        assertEquals("https://v.redd.it/vid1/DASHPlaylist.mpd?a=1&b=2", streaming.getString("dashUrl"));
        assertEquals(73, streaming.getInt("duration"));
        assertTrue(streaming.getBoolean("isGif"));
        assertTrue(streaming.isNull("scrubberMediaUrl"));
        assertEquals(1280, streaming.getJSONObject("dimensions").getInt("height"));
        assertEquals("https://p/poster?a=1&s=x", media.getJSONObject("still").getJSONObject("source").getString("url"));

        JSONObject cell = ArchiveMedia.cell(p, T3, false, "t5_s");
        assertEquals("LegacyVideoCell", cell.getString("__typename"));
        assertEquals("DASH", cell.getString("type"));
        assertTrue(cell.getBoolean("isGif"));
        assertEquals("abc123", cell.getString("videoIdentifier"));
        assertEquals("t5_s", cell.getString("subredditId"));
        assertEquals("sub", cell.getString("subredditVisualName"));
        assertEquals(720, cell.getJSONObject("media").getJSONObject("size").getInt("width"));
    }

    @Test
    public void deletedVideoRecordStillRebuildsStreamsFromTheHostedId() throws Exception {
        JSONObject p = post("{\"url\":\"https://v.redd.it/gone9\",\"post_hint\":\"hosted:video\","
                + "\"thumbnail\":\"https://t/x.jpg\",\"thumbnail_width\":140,\"thumbnail_height\":78}");
        assertEquals(ArchiveMedia.Kind.VIDEO, ArchiveMedia.kind(p));
        JSONObject streaming = ((JSONObject) ArchiveMedia.media(p)).getJSONObject("streaming");
        assertEquals("https://v.redd.it/gone9/DASHPlaylist.mpd", streaming.getString("dashUrl"));
        assertEquals("https://v.redd.it/gone9/HLSPlaylist.m3u8", streaming.getString("hlsUrl"));
        assertEquals(0, streaming.getInt("duration"));
        assertEquals(1080, streaming.getJSONObject("dimensions").getInt("width"));
        assertEquals("https://t/x.jpg", ((JSONObject) ArchiveMedia.media(p)).getJSONObject("still")
                .getJSONObject("source").getString("url"));
    }

    @Test
    public void animatedGifFromPreviewVariantsFillsAnimatedMedia() throws Exception {
        JSONObject p = post("{\"url\":\"https://i.redd.it/loop.gif\",\"post_hint\":\"image\","
                + "\"preview\":{\"images\":[{\"source\":{\"url\":\"https://p/still\",\"width\":480,\"height\":270},"
                + "\"resolutions\":[{\"url\":\"https://p/still108\",\"width\":108,\"height\":61}],"
                + "\"variants\":{\"gif\":{\"source\":{\"url\":\"https://p/g\",\"width\":480,\"height\":270},"
                + "\"resolutions\":[{\"url\":\"https://p/g216\",\"width\":216,\"height\":121}]},"
                + "\"mp4\":{\"source\":{\"url\":\"https://p/m.mp4?a=1&amp;b=2\",\"width\":480,\"height\":270},"
                + "\"resolutions\":[{\"url\":\"https://p/m320.mp4\",\"width\":320,\"height\":180}]}}}]}}");
        assertEquals(ArchiveMedia.Kind.GIF, ArchiveMedia.kind(p));
        JSONObject media = (JSONObject) ArchiveMedia.media(p);
        assertEquals("IMAGE", media.getString("typeHint"));
        JSONObject animated = media.getJSONObject("animated");
        assertEquals("AnimatedMedia", animated.getString("__typename"));
        assertEquals("https://p/m.mp4?a=1&b=2", animated.getJSONObject("mp4_source").getString("url"));
        assertEquals("https://p/m320.mp4", animated.getJSONObject("mp4_large").getString("url"));
        assertEquals("https://p/g216", animated.getJSONObject("gif_medium").getString("url"));
        assertTrue(animated.isNull("mp4_small") && animated.has("gif_xxxlarge"));
        assertEquals("https://p/still108", media.getJSONObject("still").getJSONObject("small").getString("url"));

        JSONObject cell = ArchiveMedia.cell(p, T3, false, null);
        assertEquals("LegacyVideoCell", cell.getString("__typename"));
        assertEquals("MP4", cell.getString("type"));
        assertTrue(cell.getBoolean("isGif"));
        assertEquals("https://p/m.mp4?a=1&b=2", cell.getJSONObject("media").getString("path"));
    }

    @Test
    public void imgurGifvBecomesMp4WithoutPreview() throws Exception {
        JSONObject p = post("{\"url\":\"https://i.imgur.com/Xyz12.gifv\",\"domain\":\"i.imgur.com\","
                + "\"thumbnail\":\"https://t/y.jpg\",\"thumbnail_width\":140,\"thumbnail_height\":140}");
        assertEquals(ArchiveMedia.Kind.GIF, ArchiveMedia.kind(p));
        JSONObject animated = ((JSONObject) ArchiveMedia.media(p)).getJSONObject("animated");
        assertEquals("https://i.imgur.com/Xyz12.mp4", animated.getJSONObject("mp4_source").getString("url"));
        assertTrue(animated.isNull("gif_source"));
        JSONObject cell = ArchiveMedia.cell(p, T3, false, null);
        assertEquals("https://i.imgur.com/Xyz12.mp4", cell.getJSONObject("media").getString("path"));
    }

    @Test
    public void plainGifLinkBecomesAnImageCellOfTheGif() throws Exception {
        JSONObject p = post("{\"url\":\"https://media.example.com/a.gif\",\"thumbnail\":\"https://t/y.jpg\"}");
        assertEquals(ArchiveMedia.Kind.GIF, ArchiveMedia.kind(p));
        JSONObject cell = ArchiveMedia.cell(p, T3, false, null);
        assertEquals("ImageCell", cell.getString("__typename"));
        assertEquals("https://media.example.com/a.gif", cell.getJSONObject("media").getString("path"));
    }

    @Test
    public void youtubeEmbedKeepsAttributionAndPlayerHtml() throws Exception {
        JSONObject p = post("{\"url\":\"https://youtu.be/q\",\"post_hint\":\"rich:video\",\"created_utc\":1700000000,"
                + "\"secure_media\":{\"oembed\":{\"provider_name\":\"YouTube\",\"provider_url\":\"https://www.youtube.com/\","
                + "\"title\":\"Clip\",\"author_name\":\"Chan\",\"author_url\":\"https://www.youtube.com/@c\","
                + "\"html\":\"&lt;iframe&gt;\",\"width\":356,\"height\":200,\"thumbnail_url\":\"https://i.ytimg.com/v.jpg\","
                + "\"thumbnail_width\":480,\"thumbnail_height\":360}}}");
        assertEquals(ArchiveMedia.Kind.EMBED, ArchiveMedia.kind(p));
        JSONObject media = (JSONObject) ArchiveMedia.media(p);
        assertEquals("EMBED", media.getString("typeHint"));
        JSONObject video = media.getJSONObject("video");
        assertEquals("VideoMedia", video.getString("__typename"));
        assertEquals("YouTube", video.getJSONObject("attribution").getString("providerName"));
        assertEquals("Chan", video.getJSONObject("attribution").getString("authorName"));
        assertEquals("https://youtu.be/q", video.getString("url"));
        assertEquals(356, video.getJSONObject("dimensions").getInt("width"));
        assertEquals("https://i.ytimg.com/v.jpg", media.getJSONObject("still").getJSONObject("source").getString("url"));
        JSONObject cell = ArchiveMedia.cell(p, T3, false, null);
        assertEquals("YoutubeCell", cell.getString("__typename"));
        assertEquals("https://youtu.be/q", cell.getJSONObject("video").getString("path"));
        assertEquals("https://i.ytimg.com/v.jpg", cell.getJSONObject("preview").getString("path"));
    }

    @Test
    public void otherEmbedsDrawTheirPreviewAsAnImage() throws Exception {
        JSONObject p = post("{\"url\":\"https://www.redgifs.com/watch/x\",\"media\":{\"oembed\":{"
                + "\"provider_name\":\"RedGIFs\",\"html\":\"h\",\"width\":1,\"height\":1,"
                + "\"thumbnail_url\":\"https://t/r.jpg\"}}}");
        assertEquals(ArchiveMedia.Kind.EMBED, ArchiveMedia.kind(p));
        assertEquals("ImageCell", ArchiveMedia.cell(p, T3, false, null).getString("__typename"));
    }

    @Test
    public void linkUsesThumbnailAndFallsBackToNullWithoutPictures() throws Exception {
        JSONObject p = post("{\"url\":\"https://news.example.com/a?x=1&amp;y=2\",\"domain\":\"news.example.com\","
                + "\"thumbnail\":\"https://t/n.jpg\",\"thumbnail_width\":140,\"thumbnail_height\":93}");
        assertEquals(ArchiveMedia.Kind.LINK, ArchiveMedia.kind(p));
        JSONObject media = (JSONObject) ArchiveMedia.media(p);
        assertEquals("LINK", media.getString("typeHint"));
        assertEquals("https://t/n.jpg", media.getJSONObject("still").getJSONObject("small").getString("url"));
        JSONObject cell = ArchiveMedia.cell(p, T3, false, null);
        assertEquals("LinkCell", cell.getString("__typename"));
        assertEquals("https://news.example.com/a?x=1&y=2", cell.getString("path"));
        assertEquals("https://t/n.jpg", cell.getJSONObject("media").getString("path"));

        JSONObject bare = post("{\"url\":\"https://news.example.com/a\",\"thumbnail\":\"default\"}");
        assertTrue(ArchiveMedia.media(bare) == JSONObject.NULL);
        assertTrue(ArchiveMedia.thumbnail(bare) == JSONObject.NULL);
        assertTrue(ArchiveMedia.cell(bare, T3, false, null).isNull("media"));
    }

    @Test
    public void selfPostHasNoMedia() throws Exception {
        JSONObject p = post("{\"is_self\":true,\"url\":\"https://www.reddit.com/r/s/comments/abc123/t/\","
                + "\"selftext\":\"hello\"}");
        assertEquals(ArchiveMedia.Kind.TEXT, ArchiveMedia.kind(p));
        assertNull(ArchiveMedia.cell(p, T3, false, null));
        assertTrue(ArchiveMedia.media(p) == JSONObject.NULL);
        assertTrue(ArchiveGallery.gallery(p) == JSONObject.NULL);
    }

    @Test
    public void crosspostUsesTheOriginalsMedia() throws Exception {
        JSONObject p = post("{\"url\":\"https://www.reddit.com/r/orig/comments/zzz999/t/\",\"domain\":\"reddit.com\","
                + "\"crosspost_parent_list\":[{\"id\":\"zzz999\",\"url\":\"https://i.redd.it/o.png\","
                + "\"post_hint\":\"image\",\"preview\":{\"images\":[" + preview("https://p/o?a=1") + "]}}]}");
        assertEquals(ArchiveMedia.Kind.IMAGE, ArchiveMedia.kind(p));
        JSONObject cell = ArchiveMedia.cell(p, T3, false, null);
        assertEquals("ImageCell", cell.getString("__typename"));
        assertEquals("https://p/1080?width=1080&s=c", cell.getJSONObject("media").getString("path"));
        assertEquals("IMAGE", ((JSONObject) ArchiveMedia.media(p)).getString("typeHint"));

        JSONObject video = post("{\"url\":\"https://www.reddit.com/r/orig/comments/zzz999/t/\","
                + "\"crosspost_parent_list\":[{\"id\":\"zzz999\",\"secure_media\":{\"reddit_video\":{"
                + "\"dash_url\":\"https://v.redd.it/q/DASHPlaylist.mpd\",\"width\":10,\"height\":20,\"duration\":3}}}]}");
        assertEquals(ArchiveMedia.Kind.VIDEO, ArchiveMedia.kind(video));
        assertEquals("https://v.redd.it/q/DASHPlaylist.mpd", ArchiveMedia.cell(video, T3, false, null)
                .getJSONObject("media").getString("path"));
        assertEquals("abc123", ArchiveMedia.cell(video, T3, false, null).getString("videoIdentifier"));
    }

    @Test
    public void commentImageAndGiphyBecomeElementsAndAssets() throws Exception {
        JSONObject meta = new JSONObject("{"
                + "\"img1\":{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/jpg\","
                + "\"p\":[{\"x\":108,\"y\":72,\"u\":\"https://p/i108?a=1&amp;b=2\"},{\"x\":216,\"y\":144,\"u\":\"https://p/i216\"}],"
                + "\"s\":{\"x\":300,\"y\":200,\"u\":\"https://p/isrc\"}},"
                + "\"giphy|GG\":{\"status\":\"valid\",\"e\":\"AnimatedImage\",\"m\":\"image/gif\",\"t\":\"giphy\","
                + "\"p\":[{\"x\":108,\"y\":81,\"u\":\"https://external-preview.redd.it/g.gif?width=108&amp;s=1\"}],"
                + "\"s\":{\"x\":266,\"y\":200,\"gif\":\"https://external-preview.redd.it/g.gif?s=0\","
                + "\"mp4\":\"https://external-preview.redd.it/g.mp4\"}},"
                + "\"bad\":{\"status\":\"failed\",\"e\":\"Image\"},"
                + "\"vid\":{\"status\":\"valid\",\"e\":\"RedditVideo\",\"dashUrl\":\"https://v.redd.it/x\"}}");
        JSONObject image = ArchiveGallery.mediaElement("img1", meta);
        assertEquals("img", image.getString("e"));
        assertEquals("img1", image.getString("id"));
        assertEquals(2, image.length());
        JSONObject gif = ArchiveGallery.mediaElement("giphy%7CGG", meta);
        assertEquals("gif", gif.getString("e"));
        assertEquals("giphy|GG", gif.getString("id"));
        assertNull(ArchiveGallery.mediaElement("bad", meta));
        assertNull(ArchiveGallery.mediaElement("vid", meta));
        assertNull(ArchiveGallery.mediaElement("missing", meta));

        JSONArray assets = ArchiveGallery.richtextMedia(meta, Arrays.asList("giphy|GG", "img1", "img1", "bad"));
        assertEquals(2, assets.length());
        JSONObject giphy = assets.getJSONObject(0);
        assertEquals("ImageAsset", giphy.getString("__typename"));
        assertEquals("giphy|GG", giphy.getString("id"));
        assertEquals("image/gif", giphy.getString("mimetype"));
        assertEquals("https://external-preview.redd.it/g.gif?s=0", giphy.getString("url"));
        assertEquals(266, giphy.getInt("width"));
        assertEquals(200, giphy.getInt("height"));
        assertEquals("https://external-preview.redd.it/g.gif?width=108&s=1",
                giphy.getJSONObject("small").getString("url"));
        assertTrue(giphy.isNull("medium") && giphy.isNull("obfuscated_small") && giphy.isNull("userId"));
        JSONObject photo = assets.getJSONObject(1);
        assertEquals("https://i.redd.it/img1.jpg", photo.getString("url"));
        assertEquals("image/jpg", photo.getString("mimetype"));
        assertEquals("https://p/i216", photo.getJSONObject("medium").getString("url"));
        assertEquals(2, ArchiveGallery.richtextMedia(meta).length());
    }

    @Test
    public void previewLinksResolveToMediaIdsAndUsedIdsReadTheDocument() throws Exception {
        JSONObject meta = new JSONObject("{\"AbC123\":{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/png\","
                + "\"s\":{\"x\":10,\"y\":10,\"u\":\"https://p/s\"}}}");
        assertEquals("AbC123", ArchiveGallery.key("https://preview.redd.it/abc123.png?width=640&amp;s=z", meta));
        assertNull(ArchiveGallery.key("https://example.com/abc123.png", meta));
        assertEquals("img", ArchiveGallery.mediaElement("https://preview.redd.it/AbC123.png?x=1", meta).getString("e"));

        String document = "{\"document\":[{\"e\":\"par\",\"c\":[{\"e\":\"gif\",\"id\":\"giphy|a\"}]},"
                + "{\"e\":\"img\",\"id\":\"AbC123\"},{\"e\":\"list\",\"c\":[{\"e\":\"li\",\"c\":[{\"e\":\"par\","
                + "\"c\":[{\"e\":\"img\",\"id\":\"zz\"}]}]}]}]}";
        assertEquals(Arrays.asList("giphy|a", "AbC123", "zz"), ArchiveGallery.usedIds(document));
        assertTrue(ArchiveGallery.usedIds("not json").isEmpty());
        assertFalse(ArchiveGallery.richtextMedia(meta, ArchiveGallery.usedIds(document)).length() == 0);
        assertNotNull(ArchiveGallery.asset("AbC123", meta));
        assertNull(ArchiveGallery.asset("zz", meta));
    }

    @Test
    public void emoteStickersUseTheirOwnImageUrl() throws Exception {
        JSONObject meta = new JSONObject("{\"emote|t5_abc|99\":{\"status\":\"valid\",\"e\":\"Image\",\"t\":\"sticker\","
                + "\"m\":\"image/png\",\"s\":{\"x\":60,\"y\":60,\"u\":\"https://styles.example/emote.png\"}}}");
        assertEquals("img", ArchiveGallery.mediaElement("emote|t5_abc|99", meta).getString("e"));
        assertEquals("https://styles.example/emote.png",
                ArchiveGallery.asset("emote|t5_abc|99", meta).getString("url"));
    }
}
