package com.feurstagram.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Request-level cancellations and response-level JSON redaction on shipping JVM defaults:
 * feed, explore, reels, suggested, ads, endless scroll blocked; stories and comments not.
 */
public class BlockTest {

    private static boolean cancelled(String url) {
        try {
            Block.onRequest(URI.create(url));
            return false;
        } catch (IOException expected) {
            return "Blocked by Oxbow".equals(expected.getMessage());
        }
    }

    private static String filter(JsonContentFilter filter, String json) {
        ByteBuffer out = filter.filter(ByteBuffer.wrap(json.getBytes(StandardCharsets.UTF_8)));
        byte[] bytes = new byte[out.remaining()];
        out.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Test
    public void contentSurfacesUseResponseFilterNotRequestCancellation() {
        String[] content = {
                "https://i.instagram.com/api/v1/feed/timeline/?count=4",
                "https://i.instagram.com/api/v1/discover/topical_explore/",
                "https://i.instagram.com/api/v1/clips/home/",
                "https://i.instagram.com/api/v1/discover/chaining/",
                "https://i.instagram.com/api/v1/ads/video/",
                "https://i.instagram.com/api/v1/feed/injected_reels_media_www/",
        };
        for (String url : content) {
            assertFalse("must not throw on " + url, cancelled(url));
            assertTrue("must filter response for " + url, Block.hidesResponse(URI.create(url)));
        }
    }

    @Test
    public void telemetryAndChainingCancelBeforeSending() {
        assertTrue(cancelled("https://graph.instagram.com/logging_client_events"));
        assertTrue(cancelled("https://graph.instagram.com/pigeon_nest"));
        assertTrue(cancelled("https://i.instagram.com/api/v1/discover/chaining_experience_feed/"));
        assertTrue(cancelled("https://i.instagram.com/api/v1/clips/creation_inspiration_clips_on_chaining/"));
    }

    @Test
    public void nativeNonContentEndpointsPassUntouched() {
        String[] keep = {
                "https://i.instagram.com/api/v1/feed/reels_tray/",
                "https://i.instagram.com/api/v1/media/123/comments/",
                "https://i.instagram.com/api/v1/direct_v2/inbox/",
                "https://i.instagram.com/api/v1/media/123/info/",
                "https://i.instagram.com/api/v1/fbupload/",
                "https://i.instagram.com/api/v1/stats/",
                "https://i.instagram.com/api/v1/discover/surface_with_su/",
                "https://graph.instagram.com/query",
        };
        for (String url : keep) {
            assertFalse(cancelled(url));
            assertFalse(Block.hidesResponse(URI.create(url)));
        }
    }

    @Test
    public void commentStreamIsDistinctFromCommentList() {
        assertTrue(Block.isCommentList("/api/v1/media/123/comments/"));
        assertFalse(Block.isCommentList("/api/v1/media/123/stream_comments/"));
        assertTrue(Block.isCommentStream("/api/v1/media/123/stream_comments/"));
        assertFalse(Block.isCommentStream("/api/v1/media/123/comments/"));
    }

    @Test
    public void jsonFilterEmptiesTrayAndRemainingIdsAndPagination() {
        String in = "{\"tray\":[{\"id\":\"1\"}],\"remaining_reel_ids_to_fetch\":[\"2\",\"3\"],\"more_available\":true,\"status\":\"ok\"}";
        String out = filter(new JsonContentFilter(), in);
        assertEquals("{\"tray\":[],\"remaining_reel_ids_to_fetch\":[],\"more_available\":false,\"status\":\"ok\"}", out);
    }

    @Test
    public void jsonFilterCommentsOnlyKeepsCaption() {
        String in = "{\"caption\":{\"text\":\"hello\"},\"comments\":[{\"pk\":\"1\"}],\"preview_comments\":[{\"pk\":\"2\"}],\"has_more_comments\":true,\"has_more_headload_comments\":true}";
        String out = filter(new JsonContentFilter(false, true), in);
        assertEquals("{\"caption\":{\"text\":\"hello\"},\"comments\":[],\"preview_comments\":[],\"has_more_comments\":false,\"has_more_headload_comments\":false}", out);
    }

    @Test
    public void missingPathOrNullNeverThrow() throws IOException {
        Block.onRequest(null);
        Block.onRequest(URI.create("https://i.instagram.com"));
        assertFalse(Block.hidesResponse(null));
    }

    @Test
    public void blockedMessageIsOxbows() {
        try {
            Block.onRequest(URI.create("https://graph.instagram.com/pigeon_nest"));
            fail("expected IOException");
        } catch (IOException e) {
            assertEquals("Blocked by Oxbow", e.getMessage());
        }
    }

    @Test
    public void storySeenPermitIsSingleUseAndExpires() {
        assertFalse(Config.consumeStorySeenPermit(1_000L));
        Config.grantStorySeenPermit(1_000L);
        assertTrue(Config.consumeStorySeenPermit(2_000L));
        assertFalse("permit must be consumed on first use", Config.consumeStorySeenPermit(2_000L));
        Config.grantStorySeenPermit(1_000L);
        assertFalse("expired permit must not pass", Config.consumeStorySeenPermit(20_000_000_000L));
    }
}
