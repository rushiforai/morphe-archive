// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.galleries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
}
