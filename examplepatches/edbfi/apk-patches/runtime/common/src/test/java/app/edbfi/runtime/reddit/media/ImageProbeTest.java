// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public final class ImageProbeTest {
    private final List<Integer> waits = new ArrayList<>();
    private int status = 200;
    private final Http.Transport network = (method, url, headers, body, timeoutMs, maxBytes) -> {
        assertEquals("HEAD", method);
        waits.add(timeoutMs);
        return new Http.Reply(status, new byte[0], Collections.emptyMap());
    };

    @Test
    public void failsForARefusalOrServerError() throws IOException {
        for (int failure : new int[] {302, 403, 429, 500, 503}) {
            status = failure;
            ImageProbe probe = new ImageProbe(network, 1);
            assertThrows(IOException.class, () -> probe.exists("https://i.redd.it/a.png"));
            assertTrue(probe.failed());
        }
        ImageProbe probe = new ImageProbe(network, 1);
        status = 404;
        assertFalse(probe.exists("https://i.redd.it/a.png"));
        status = 200;
        assertTrue(probe.exists("https://i.redd.it/a.png"));
        assertFalse(probe.failed());
    }

    @Test
    public void waitsNoLongerThanItsGalleryHasLeft() throws IOException {
        assertTrue(new ImageProbe(network, 20_000, 60_000).exists("https://i.redd.it/a.png"));
        assertTrue(new ImageProbe(network, 20_000, 5_000).exists("https://i.redd.it/a.png"));
        ImageProbe late = new ImageProbe(network, 20_000, -1);
        assertThrows(IOException.class, () -> late.exists("https://i.redd.it/a.png"));
        assertTrue(late.failed());
        assertEquals(List.of(20_000, 5_000), waits);
    }
}
