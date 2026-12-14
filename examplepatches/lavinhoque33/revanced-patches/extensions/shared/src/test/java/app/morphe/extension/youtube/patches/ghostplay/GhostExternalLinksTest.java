/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.utils.Utils;

/**
 * Which links another app can open in Ghost mode, and what the prompt may show for them.
 * Everything else, in particular lookalike hosts, must open as the app opens it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class GhostExternalLinksTest {
    private static final String ID = "dQw4w9WgXcQ";

    @Before
    public void setUp() throws Exception {
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, RuntimeEnvironment.getApplication());
    }

    private static void assertVideo(String id, boolean shorts, String url) {
        GhostExternalLinks.Link link = GhostExternalLinks.parseLink(url);
        assertNotNull(url, link);
        assertEquals(url, id, link.videoId);
        assertEquals(url, shorts, link.shorts);
        // The link keeps its time and its other parameters, as the app opens exactly this link.
        assertEquals(url, link.url);
    }

    private static void assertNotVideo(String url) {
        assertNull(url, GhostExternalLinks.parseLink(url));
        assertNull(url, GhostExternalLinks.parseVideoId(url));
    }

    @Test
    public void parsesVideoLinksOfEveryShape() {
        assertVideo(ID, false, "https://www.youtube.com/watch?v=" + ID);
        assertVideo(ID, false, "http://youtube.com/watch?v=" + ID + "&t=42s");
        assertVideo(ID, false, "https://m.youtube.com/watch?feature=share&v=" + ID);
        assertVideo(ID, false, "https://www.youtube.com/watch/?v=" + ID);
        assertVideo(ID, false, "https://youtu.be/" + ID + "?t=42");
        assertVideo(ID, false, "https://youtu.be/" + ID + "/");
        assertVideo(ID, false, "HTTPS://WWW.YOUTUBE.COM/watch?v=" + ID);
        assertVideo(ID, false, "https://www.youtube.com/live/" + ID + "?feature=share");
        assertVideo(ID, false, "https://www.youtube.com/embed/" + ID);
        assertVideo(ID, false, "https://www.youtube.com/v/" + ID);
        assertVideo(ID, false, "vnd.youtube:" + ID);
        assertVideo(ID, false, "vnd.youtube://" + ID + "?t=7");
        assertVideo("a-b_c-d_e-f", false, "https://youtu.be/a-b_c-d_e-f");
    }

    @Test
    public void shortsLinksAreMarkedAsShorts() {
        assertVideo(ID, true, "https://www.youtube.com/shorts/" + ID);
        assertVideo(ID, true, "https://m.youtube.com/shorts/" + ID + "?feature=share");
    }

    @Test
    public void rejectsHostsThatOnlyLookLikeYouTube() {
        assertNotVideo("https://music.youtube.com/watch?v=" + ID);
        assertNotVideo("https://studio.youtube.com/watch?v=" + ID);
        assertNotVideo("https://youtube.com.example.com/watch?v=" + ID);
        assertNotVideo("https://www.youtube.com.example.com/watch?v=" + ID);
        assertNotVideo("https://notyoutube.com/watch?v=" + ID);
        assertNotVideo("https://youtube.com@evil.com/watch?v=" + ID);
        assertNotVideo("https://evil.com/watch?v=" + ID + "&u=https://youtu.be/" + ID);
        assertNotVideo("https://youtu.be.evil.com/" + ID);
    }

    @Test
    public void rejectsLinksThatAreNotAVideoOrNotWebLinks() {
        assertNotVideo(null);
        assertNotVideo("");
        assertNotVideo("vnd.youtube:");
        assertNotVideo("ftp://www.youtube.com/watch?v=" + ID);
        assertNotVideo("intent://www.youtube.com/watch?v=" + ID + "#Intent;scheme=https;end");
        assertNotVideo("https://www.youtube.com/");
        assertNotVideo("https://www.youtube.com/playlist?list=PLabcdefghijk");
        assertNotVideo("https://www.youtube.com/channel/UCabcdefghijklmnopqrstuv");
        assertNotVideo("https://www.youtube.com/@handle");
        assertNotVideo("https://www.youtube.com/results?search_query=" + ID);
        assertNotVideo("https://youtu.be/");
    }

    @Test
    public void rejectsIdsThatAreNotExactlyAVideoId() {
        assertNotVideo("https://www.youtube.com/watch?v=short");
        assertNotVideo("https://www.youtube.com/watch?v=" + ID + "x");
        assertNotVideo("https://www.youtube.com/watch?v=" + ID.substring(0, 10) + "/");
        assertNotVideo("https://youtu.be/" + ID.substring(0, 10) + ".");
        assertNotVideo("https://www.youtube.com/watch?v=");
    }

    @Test
    public void onlyTheVideoParameterInTheQueryCounts() {
        assertNotVideo("https://www.youtube.com/watch?vv=" + ID);
        assertNotVideo("https://www.youtube.com/watch?xv=" + ID);
        assertNotVideo("https://www.youtube.com/watch#?v=" + ID);
        assertNotVideo("https://www.youtube.com/watch?x=1#v=" + ID);
        assertNotVideo("https://www.youtube.com/watch?u=%3Fv%3D" + ID);
        // The first one is the one that the app uses.
        assertVideo(ID, false, "https://www.youtube.com/watch?v=" + ID + "&v=second00000");
        assertNotVideo("https://www.youtube.com/watch?v=bad&v=" + ID);
    }

    @Test
    public void rejectsOverlongLinks() {
        assertNotVideo("https://www.youtube.com/watch?v=" + ID + "&x=" + "a".repeat(2100));
    }

    @Test
    public void findsTheFirstYouTubeLinkInSharedText() {
        assertEquals("https://youtu.be/" + ID + "?t=42",
                GhostExternalLinks.findSharedLink("Watch this: https://youtu.be/" + ID + "?t=42."));
        assertEquals("https://www.youtube.com/watch?v=" + ID,
                GhostExternalLinks.findSharedLink("(https://www.youtube.com/watch?v=" + ID + ")"));
        assertEquals("https://youtu.be/" + ID,
                GhostExternalLinks.findSharedLink("see https://example.com/a and https://youtu.be/" + ID));
        assertEquals("https://youtu.be/" + ID,
                GhostExternalLinks.findSharedLink("https://youtu.be/" + ID + " https://youtu.be/other000000"));
        // Not every YouTube link is a video: the share target opens such a link as the app does.
        assertEquals("https://www.youtube.com/@handle",
                GhostExternalLinks.findSharedLink("https://www.youtube.com/@handle"));
    }

    @Test
    public void ignoresSharedTextWithoutAnActualYouTubeLink() {
        assertNull(GhostExternalLinks.findSharedLink(null));
        assertNull(GhostExternalLinks.findSharedLink(""));
        assertNull(GhostExternalLinks.findSharedLink("youtu.be/" + ID));
        assertNull(GhostExternalLinks.findSharedLink("https://youtube.com.evil.com/watch?v=" + ID));
        assertNull(GhostExternalLinks.findSharedLink("https://evil.com/?u=https://youtu.be/" + ID));
        assertNull(GhostExternalLinks.findSharedLink("https://music.youtube.com/watch?v=" + ID));
    }

    @Test
    public void sharedTextIsReadOnlyUpToItsBound() {
        assertNull(GhostExternalLinks.findSharedLink("x".repeat(5000) + " https://youtu.be/" + ID));

        // Only the first few links are looked at.
        String filler = "https://example.com/a ".repeat(9);
        assertNull(GhostExternalLinks.findSharedLink(filler + "https://youtu.be/" + ID));
    }

    @Test
    public void mountedShareRebuildsOnlyTheSelectedDestination() {
        String raw = "http://M.YOUTUBE.COM/watch?v=" + ID
                + "&si=tracking&list=PLabc123&index=3&v=abcdefghijk#t=1m7s";
        String canonical = "https://www.youtube.com/watch?v=" + ID + "&t=1m7s&list=PLabc123&index=3";
        assertEquals(canonical, GhostProtocol.findSharedLink("Watch (" + raw + ").", true));
        assertEquals(canonical, GhostProtocol.sanitizeSharedLink(canonical));
        assertEquals("https://www.youtube.com/shorts/" + ID + "?t=8",
                GhostProtocol.sanitizeSharedLink("https://youtube.com/shorts/" + ID + "?start=8&si=token"));
        assertEquals("https://www.youtube.com/watch?v=" + ID + "&t=7",
                GhostProtocol.sanitizeVideoLink("vnd.youtube://" + ID + "?t=7"));
        assertEquals("https://www.youtube.com/playlist?list=PLabc123",
                GhostProtocol.sanitizeSharedLink("https://youtube.com/playlist?list=PLabc123&si=token"));
    }

    @Test
    public void mountedShareRejectsAmbiguousOrRedirectingDestinations() {
        for (String raw : new String[]{
                "https://example.com/https://youtu.be/" + ID,
                "https://anything@www.youtube.com/watch?v=" + ID,
                "https://www.youtube.com:8443/watch?v=" + ID,
                "https://www.youtube.com/redirect?q=https://example.com/",
                "https://www.youtube.com/attribution_link?u=/watch?v=" + ID,
                "https://www.youtube.com/c/..",
                "https://youtu.be/" + ID + "/extra",
                "https://youtu.be/%2f" + ID,
                "https://www.youtube.com/watch?v=notvalid&v=" + ID
        }) {
            assertNull(raw, GhostProtocol.findSharedLink(raw, true));
        }
        assertEquals("https://www.youtube.com/@handle",
                GhostProtocol.findSharedLink("https://evil.com/redirect https://youtube.com/@handle?si=token", true));
    }

    @Test
    public void mountedShareCannotTurnATruncatedTokenIntoAValidVideo() {
        String link = "https://youtu.be/" + ID;
        assertNull(GhostProtocol.findSharedLink(" ".repeat(4096 - link.length()) + link + "x", true));
        assertEquals("https://www.youtube.com/watch?v=" + ID,
                GhostProtocol.findSharedLink(" ".repeat(4096 - link.length()) + link + " caption", true));
    }

    @Test
    public void previewAddressesAreBuiltOnlyFromAVideoIdOnExactHosts() {
        assertEquals("https://i.ytimg.com/vi/" + ID + "/mqdefault.jpg", GhostLinkPreview.thumbnailUrl(ID));
        assertEquals("https://www.youtube.com/oembed?format=json"
                        + "&url=https%3A%2F%2Fwww.youtube.com%2Fwatch%3Fv%3D" + ID,
                GhostLinkPreview.detailsUrl(ID));

        for (String invalid : new String[]{null, "", "short", ID + "x", "../../etc/p", "dQw4w9WgXc&", "dQw4w9WgXc/"}) {
            assertNull(invalid, GhostLinkPreview.thumbnailUrl(invalid));
            assertNull(invalid, GhostLinkPreview.detailsUrl(invalid));
        }
    }

    @Test
    public void detailsNeedATitleOrAChannel() {
        GhostLinkPreview.Details details = GhostLinkPreview.parseDetails(
                "{\"title\":\"A title\",\"author_name\":\"A channel\",\"html\":\"<iframe>\"}");
        assertNotNull(details);
        assertEquals("A title", details.title);
        assertEquals("A channel", details.author);

        assertNull(GhostLinkPreview.parseDetails(null));
        assertNull(GhostLinkPreview.parseDetails("{}"));
        assertNull(GhostLinkPreview.parseDetails("<html>not json</html>"));
        assertTrue(GhostLinkPreview.parseDetails("{\"author_name\":\"A channel\"}").title.isEmpty());
        assertFalse(GhostLinkPreview.parseDetails("{\"title\":\"Only a title\"}").title.isEmpty());
    }
}
