// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.redgifs.api;

import static org.junit.Assert.fail;

import java.util.Collections;
import org.junit.Test;

public class RedgifsClientTest {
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
