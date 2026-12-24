// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.redgifs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.net.http.Http;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONException;
import org.junit.Test;

public class RedgifsAutoplayTest {
    private static final String AUTOPLAY = "https://ap.syncforreddit.com/image?url=redgifs-";

    private static RedgifsAutoplay answering(int status, String body, List<String> asked) {
        return new RedgifsAutoplay(id -> {
            asked.add(id);
            return new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8), Collections.emptyMap());
        });
    }

    @Test
    public void readsTheAutoplayId() {
        assertEquals("bothprivatepigeon", RedgifsAutoplay.autoplayId(AUTOPLAY + "BothPrivatePigeon"));
        assertNull(RedgifsAutoplay.autoplayId(AUTOPLAY));
        assertNull(RedgifsAutoplay.autoplayId(AUTOPLAY + "x/../y"));
        assertNull(RedgifsAutoplay.autoplayId("https://ap.syncforreddit.com/image?url=gfycat-Abc"));
    }

    @Test
    public void playsTheHdVideoAndLooksItUpOnce() throws Exception {
        List<String> asked = new ArrayList<>();
        String body = "{\"gif\":{\"urls\":{\"hd\":\"https://media.redgifs.com/PlaysOnce.mp4\","
                + "\"sd\":\"https://media.redgifs.com/PlaysOnce-mobile.mp4\"}}}";
        RedgifsAutoplay autoplay = answering(200, body, asked);
        assertEquals("https://media.redgifs.com/PlaysOnce.mp4", autoplay.video(AUTOPLAY + "PlaysOnce"));
        assertEquals("https://media.redgifs.com/PlaysOnce.mp4", autoplay.video(AUTOPLAY + "playsonce"));
        assertEquals(List.of("playsonce"), asked);
    }

    @Test
    public void fallsBackToTheSdVideo() throws Exception {
        String body = "{\"gif\":{\"urls\":{\"sd\":\"https://media.redgifs.com/OnlySd-mobile.mp4\"}}}";
        assertEquals("https://media.redgifs.com/OnlySd-mobile.mp4",
                answering(200, body, new ArrayList<>()).video(AUTOPLAY + "OnlySd"));
    }

    @Test
    public void refusesMissingOrForeignVideos() {
        String[] bodies = {
            "{\"gif\":{\"urls\":{\"hd\":\"https://evil.example/x.mp4\"}}}",
            "{\"gif\":{\"urls\":{\"hd\":\"http://media.redgifs.com/x.mp4\"}}}",
            "{\"gif\":{\"urls\":{}}}",
            "{\"gif\":{\"urls\":{\"hd\":null,\"sd\":null}}}",
        };
        int n = 0;
        for (String body : bodies) {
            try {
                answering(200, body, new ArrayList<>()).video(AUTOPLAY + "Refused" + n++);
                fail("Expected a failure for " + body);
            } catch (Exception expected) {
                // A failed video stays a still.
            }
        }
        try {
            answering(404, "", new ArrayList<>()).video(AUTOPLAY + "Missing");
            fail("Expected a failure for a missing gif");
        } catch (Exception expected) {
            // As above.
        }
    }

    @Test
    public void skipsAJsonNullHdVideo() throws Exception {
        String body = "{\"gif\":{\"urls\":{\"hd\":null,\"sd\":\"https://media.redgifs.com/NullHd-mobile.mp4\"}}}";
        assertEquals("https://media.redgifs.com/NullHd-mobile.mp4",
                answering(200, body, new ArrayList<>()).video(AUTOPLAY + "NullHd"));
    }

    @Test
    public void opensOtherVideosAsTheyAre() throws Exception {
        List<String> asked = new ArrayList<>();
        assertNull(answering(200, "{}", asked).resolve("https://v.redd.it/abc/HLSPlaylist.m3u8"));
        assertNull(answering(200, "{}", asked).resolve(null));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void neverOpensTheImageServer() {
        List<String> asked = new ArrayList<>();
        try {
            answering(200, "{}", asked).resolve("https://ap.syncforreddit.com/image?url=gfycat-Abc");
            fail("Expected a FileNotFoundException");
        } catch (IOException expected) {
            assertTrue(expected instanceof FileNotFoundException);
        }
        assertTrue(asked.isEmpty());
    }

    @Test
    public void turnsEveryAutoplayFailureIntoAnIoException() {
        try {
            answering(200, "not json", new ArrayList<>()).resolve(AUTOPLAY + "BadJson");
            fail("Expected an IOException");
        } catch (IOException expected) {
            // Not tried again by the player.
            assertTrue(expected instanceof FileNotFoundException);
            assertTrue(expected.getCause() instanceof JSONException);
        }
    }

    @Test
    public void resolvesAnAutoplayUrl() throws Exception {
        String body = "{\"gif\":{\"urls\":{\"hd\":\"https://media.redgifs.com/Resolved.mp4\"}}}";
        assertEquals("https://media.redgifs.com/Resolved.mp4",
                answering(200, body, new ArrayList<>()).resolve(AUTOPLAY + "Resolved"));
    }

    @Test
    public void passesALostConnectionOnForThePlayerToRetry() {
        IOException offline = new IOException("offline");
        try {
            new RedgifsAutoplay(id -> {
                throw offline;
            }).resolve(AUTOPLAY + "Offline");
            fail("Expected an IOException");
        } catch (IOException expected) {
            assertSame(offline, expected);
        }
    }
}
