// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Dns;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Test;

public class ImageServerTest {
    private static final String PREFIX = app.edbfi.runtime.syncforreddit.imageserver.ImageServer.PREFIX;

    @Test
    public void failsImageServerLinksWithEveryFixOff() {
        // The extension's switches are off until patches turn them on: the image client the hook builds then fails
        // every image server link, album previews and Tenor's included, without sending it.
        List<Request> sent = new ArrayList<>();
        OkHttpClient built = ImageServer.build(new OkHttpClient.Builder());
        // Without website previews, nothing checks hops or wraps the client's DNS.
        assertTrue(built.networkInterceptors().isEmpty());
        assertSame(Dns.SYSTEM, built.dns());
        OkHttpClient client = built.newBuilder().addInterceptor(chain -> {
            sent.add(chain.request());
            return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("")
                    .body(ResponseBody.create(new byte[0], null)).build();
        }).build();
        for (String link : new String[] {"imgur-album-SrvAlb8", "https://tenor.com/view/x-gif-1", "https://example.org/"}) {
            try (Response response = client.newCall(new Request.Builder().url(PREFIX + link).build()).execute()) {
                fail("Expected a failure for " + link + ", got " + response.code());
            } catch (IOException expected) {
                // The image server's link fails on the phone.
            }
        }
        assertTrue(sent.isEmpty());
    }
}
