// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertEquals;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import org.junit.Test;

/** Sync's failed Redgifs requests; the answers themselves are tested in the shared behaviour. */
public final class RedgifsAnswerTest {
    @Test
    public void answersAFailureWithAnEmptyError() {
        SyncHttp.Client offline = () -> {
            throw new IllegalStateException("offline");
        };
        NetworkResponse response = new RedgifsAnswer(offline).answer(new Request<Object>() {
            @Override
            public String getUrl() {
                return "https://api.redgifs.com/v2/gifs/abc";
            }
        });
        // Not a rejected token, after which Sync would try again.
        assertEquals(502, response.statusCode);
        assertEquals(0, response.data.length);
        assertEquals("application/json", response.headers.get("Content-Type"));
    }
}
