// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.runtime.reddit.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.runtime.net.http.Http;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import org.junit.Test;

public final class ImageProbeTest {
    @Test
    public void remembersFoundImagesButNotMissesOrFailures() throws IOException {
        List<String> asked = new ArrayList<>();
        boolean[] offline = {true};
        ImageProbe probe = new ImageProbe(url -> {
            asked.add(url);
            if (offline[0]) throw new IOException("offline");
            return url.endsWith(".png");
        });
        try {
            probe.exists("https://i.redd.it/a.png");
            fail("Remembered nothing yet");
        } catch (IOException expected) {
            // Asked again once online.
        }
        offline[0] = false;
        assertTrue(probe.exists("https://i.redd.it/a.png"));
        assertFalse(probe.exists("https://i.redd.it/a.jpg"));
        assertTrue(probe.exists("https://i.redd.it/a.png"));
        assertFalse(probe.exists("https://i.redd.it/a.jpg"));
        assertEquals(List.of("https://i.redd.it/a.png", "https://i.redd.it/a.png", "https://i.redd.it/a.jpg",
                "https://i.redd.it/a.jpg"), asked);
    }

    @Test
    public void remembersOnlyTheMostRecentlyUsedAnswers() throws IOException {
        List<String> asked = new ArrayList<>();
        ImageProbe probe = new ImageProbe(url -> asked.add(url));
        for (int i = 0; i < ImageProbe.REMEMBERED; i++) probe.exists("https://i.redd.it/" + i + ".jpg");
        probe.exists("https://i.redd.it/0.jpg");
        probe.exists("https://i.redd.it/" + ImageProbe.REMEMBERED + ".jpg");
        assertEquals(ImageProbe.REMEMBERED + 1, asked.size());
        probe.exists("https://i.redd.it/0.jpg");
        assertEquals(ImageProbe.REMEMBERED + 1, asked.size());
        probe.exists("https://i.redd.it/1.jpg");
        assertEquals(ImageProbe.REMEMBERED + 2, asked.size());
    }

    @Test
    public void failsForARateLimitOrServerError() throws IOException {
        int[] status = {429};
        Http.Transport network = (method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
            assertEquals("HEAD", method);
            return new Http.Reply(status[0], new byte[0], new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        };
        ImageProbe probe = new ImageProbe(network, 1, true);
        for (int failure : new int[] {429, 500, 503}) {
            status[0] = failure;
            try {
                probe.exists("https://i.redd.it/a.png");
                fail("Took " + failure + " for an answer");
            } catch (IOException expected) {
                // The gallery is repaired again later.
            }
        }
        status[0] = 404;
        assertFalse(probe.exists("https://i.redd.it/a.png"));
        status[0] = 200;
        assertTrue(probe.exists("https://i.redd.it/a.png"));
        status[0] = 503;
        assertTrue(probe.exists("https://i.redd.it/a.png"));
    }

    @Test
    public void aProbeThatDoesntRememberAsksEachTime() throws IOException {
        List<String> asked = new ArrayList<>();
        Http.Transport network = (method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
            asked.add(url);
            return new Http.Reply(200, new byte[0], new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        };
        ImageProbe probe = new ImageProbe(network, 1, false);
        assertTrue(probe.exists("https://i.redd.it/a.png"));
        assertTrue(probe.exists("https://i.redd.it/a.png"));
        assertEquals(2, asked.size());
    }

    @Test
    public void aGallerysLookupsEndAtTheirLimitAndAfterAFailure() throws IOException {
        List<String> asked = new ArrayList<>();
        ImageProbe probe = new ImageProbe(url -> {
            asked.add(url);
            if (url.endsWith(".gif")) throw new IOException("offline");
            return url.endsWith(".png");
        });
        ImageProbe.Lookup lookup = probe.lookup();
        assertFalse(lookup.exists("https://i.redd.it/a.jpg"));
        assertFalse(lookup.failed());
        assertThrows(IOException.class, () -> lookup.exists("https://i.redd.it/a.gif"));
        assertTrue(lookup.failed());

        // With no time left, nothing is sent, but an image found before still counts.
        assertTrue(probe.exists("https://i.redd.it/c.png"));
        ImageProbe.Lookup late = probe.new Lookup(-1);
        assertTrue(late.exists("https://i.redd.it/c.png"));
        assertFalse(late.failed());
        assertThrows(IOException.class, () -> late.exists("https://i.redd.it/b.jpg"));
        assertTrue(late.failed());
        assertEquals(List.of("https://i.redd.it/a.jpg", "https://i.redd.it/a.gif", "https://i.redd.it/c.png"), asked);
    }
}
