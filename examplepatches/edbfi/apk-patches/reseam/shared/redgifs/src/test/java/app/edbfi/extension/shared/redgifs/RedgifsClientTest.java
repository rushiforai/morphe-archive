// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.shared.redgifs;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.util.Collections;
import org.junit.Test;

public class RedgifsClientTest {
    @Test
    public void readsABodyUpToTheLimit() throws Exception {
        byte[] body = new byte[RedgifsClient.MAX_RESPONSE_BYTES];
        body[body.length - 1] = 7;
        assertArrayEquals(body, RedgifsClient.read(new ByteArrayInputStream(body)));
    }

    @Test
    public void refusesALargerBody() throws Exception {
        try {
            RedgifsClient.read(new ByteArrayInputStream(new byte[RedgifsClient.MAX_RESPONSE_BYTES + 1]));
            fail("Read a body past the limit");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("size limit"));
        }
    }

    @Test
    public void sendsNothingButRedgifsApi() throws Exception {
        for (String url : new String[] {"https://api.redgifs.com.example/v2/gifs/a", "http://api.redgifs.com/v2/gifs/a",
                "https://media.redgifs.com/a.mp4", "https://api.redgifs.com"}) {
            try {
                new RedgifsClient(1).get(url, Collections.emptyMap(), true);
                fail("Sent " + url);
            } catch (IllegalArgumentException expected) {
                // Nothing sent.
            }
        }
    }
}
