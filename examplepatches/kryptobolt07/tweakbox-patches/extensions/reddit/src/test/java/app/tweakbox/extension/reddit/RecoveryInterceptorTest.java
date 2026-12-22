package app.tweakbox.extension.reddit;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.Test;

import static org.junit.Assert.*;

/** Terminal interceptor supplies a local reply. No socket, credentials, or Android context. */
public class RecoveryInterceptorTest {
    private final AtomicInteger requests = new AtomicInteger();
    private static final MediaType JSON = MediaType.parse("application/json");
    private static final String ORIGINAL = "{ \"data\": {} }";
    private static final String REFUSED = "{\"errors\":[{\"message\":\"x\",\"extensions\":{\"code\":\"FORBIDDEN\"}}],"
            + "\"data\":{\"profileFeed\":null}}";
    private static final String FAILED = "{\"errors\":[{\"message\":\"x\"}],\"data\":{\"redditorInfoByName\":null}}";

    private String reply = ORIGINAL;
    private int failures;

    private String read(String operation, String cursor) throws IOException {
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(new RecoveryInterceptor())
                .addInterceptor(chain -> {
                    String json = requests.incrementAndGet() <= failures ? FAILED : reply;
                    return new Response.Builder().request(chain.request()).message("OK").code(200)
                            .protocol(Protocol.HTTP_1_1).body(ResponseBody.create(json, JSON)).build();
                }).build();
        String body = "{\"variables\":{\"name\":\"example\",\"after\":\"" + cursor + "\"}}";
        Request request = new Request.Builder().url("https://gql-fed.reddit.com/")
                .header("X-APOLLO-OPERATION-NAME", operation).post(RequestBody.create(body, JSON)).build();
        try (Response reply = client.newCall(request).execute()) {
            return reply.body().string();
        }
    }

    @Test public void defaultsKeepArchivePrivateAndRegularReadsUntouched() throws Exception {
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.ARCHIVE));
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.SLIDE_CHATS));
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.COMMUNITIES));
        assertEquals(ORIGINAL, read("SearchPosts", ""));
        assertEquals(ORIGINAL, read("SearchComments", ""));
        assertEquals(ORIGINAL, read("SubmittedComments", "native"));
        assertEquals(ORIGINAL, read("PostComments", ""));
        assertEquals(ORIGINAL, read("SomeMutation", ""));
        assertEquals(5, requests.get());
    }

    @Test public void staleLocalCursorEndsWithoutContactingReddit() throws Exception {
        String reply = read("SubmittedComments", "tbx-archive:t2_x:500");
        assertTrue(read("SubmittedPostsFeedSdui", "tbx-archive:unknown").contains("hasNextPage"));
        assertTrue(reply.contains("\"hasNextPage\":false"));
        assertEquals(0, requests.get());
    }

    @Test public void aProfilePageThatFailedOnRedditsSideIsAskedForAgain() throws Exception {
        failures = 1;
        assertEquals(ORIGINAL, read("SubmittedComments", ""));
        assertEquals(2, requests.get());

        // Reddit keeps the last word when it goes on failing.
        requests.set(0);
        failures = 99;
        assertEquals(FAILED, read("SubmittedComments", ""));
        assertEquals(1 + RecoveryInterceptor.FEED_RETRIES, requests.get());

        requests.set(0);
        failures = 1;
        assertEquals(ORIGINAL, read("SubmittedPostsFeedSdui", ""));
        assertEquals(2, requests.get());

        // A refusal is an answer, and other reads are not repeated.
        requests.set(0);
        failures = 0;
        reply = REFUSED;
        assertEquals(REFUSED, read("SubmittedPostsFeedSdui", ""));
        assertEquals(1, requests.get());
        requests.set(0);
        failures = 99;
        assertEquals(FAILED, read("PostComments", ""));
        assertEquals(1, requests.get());
    }
}
