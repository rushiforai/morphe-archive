package app.prism.integration.twitter.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import java.io.IOException;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class PrismCaptureClientTest {
    private static final String ORIGIN = "https://prism.example:8443";
    private static final String TOKEN = "prismext.00000000-0000-4000-8000-000000000001." + "A".repeat(43);
    private static final String TITLE = "A \"post\" 📌";
    private static final String PERMALINK = "https://x.com/example/status/9021789081295140011";
    private static final MediaType JSON = MediaType.get("application/json");

    private final PrismCaptureRequest capture = new PrismCaptureRequest(TITLE, PERMALINK);

    @Test
    public void sendsSocialCaptureAndAcceptsMatchingChangeFrame() throws IOException {
        PrismCaptureClient client = mock(chain -> {
            Request request = chain.request();
            assertEquals(ORIGIN + "/api/v1/extension/bookmarks", request.url().toString());
            assertEquals("POST", request.method());
            assertEquals("Bearer " + TOKEN, request.header("Authorization"));
            assertEquals("application/json", request.header("Accept"));
            assertEquals("no-store", request.header("Cache-Control"));
            assertNull(request.header("Cookie"));
            assertEquals("application/json; charset=utf-8", request.body().contentType().toString());

            JSONObject body = new JSONObject(bodyText(request));
            assertEquals(3, body.length());
            assertEquals(1, body.getInt("protocolVersion"));
            assertEquals(capture.operationId().toString(), body.getString("operationId"));
            JSONObject command = body.getJSONObject("command");
            assertEquals(6, command.length());
            assertEquals("extension.bookmark.create", command.getString("type"));
            assertEquals(capture.bookmarkId().toString(), command.getString("id"));
            assertNotEquals(command.getString("id"), body.getString("operationId"));
            assertEquals("social", command.getString("kind"));
            assertEquals(TITLE, command.getString("title"));
            assertEquals(PERMALINK, command.getString("url"));
            assertEquals(0, command.getJSONArray("tagIds").length());

            return response(request, 200, accepted().toString());
        });

        var result = client.capture(TOKEN, capture);
        assertEquals(PrismCaptureResult.Status.ACCEPTED, result.status());
        assertEquals(capture.operationId(), result.operationId());
        assertEquals(capture.bookmarkId(), result.bookmarkId());
        assertNull(result.rejection());
    }

    @Test
    public void returnsTheExistingBookmarkForADuplicate() throws IOException, JSONException {
        UUID existing = UUID.randomUUID();
        JSONObject duplicate = envelope("already_exists").put("bookmark",
                new JSONObject().put("id", existing.toString()));
        var result = mock(200, duplicate.toString()).capture(TOKEN, capture);
        assertEquals(PrismCaptureResult.Status.ALREADY_EXISTS, result.status());
        assertEquals(existing, result.bookmarkId());
    }

    @Test
    public void returnsCommandRejectionFromHttp409() throws IOException, JSONException {
        JSONObject rejected = envelope("rejected").put("error", new JSONObject()
                .put("code", "operation_id_reused")
                .put("message", "That ID already belongs to a different payload."));
        var result = mock(409, rejected.toString()).capture(TOKEN, capture);
        assertEquals(PrismCaptureResult.Status.REJECTED, result.status());
        assertNull(result.bookmarkId());
        assertEquals("operation_id_reused", result.rejection().code());
        assertEquals("That ID already belongs to a different payload.", result.rejection().message());
    }

    @Test
    public void reportsHttpErrorsWithOrWithoutAnApiErrorBody() {
        var auth = assertThrows(PrismCaptureClient.HttpError.class, () -> mock(401, """
                {"code":"extension_auth_invalid","message":"Connect it again.","requestId":"request-1"}
                """).capture(TOKEN, capture));
        assertEquals(401, auth.statusCode());
        assertEquals("extension_auth_invalid", auth.errorCode());
        assertEquals("Connect it again.", auth.getMessage());
        assertEquals("request-1", auth.requestId());

        var upstream = assertThrows(PrismCaptureClient.HttpError.class,
                () -> mock(503, "<html>Unavailable</html>").capture(TOKEN, capture));
        assertEquals(503, upstream.statusCode());
        assertNull(upstream.errorCode());
    }

    @Test
    public void refusesMismatchedAndMalformedSuccessReplies() {
        assertThrows(ProtocolException.class, () -> mock(200, "{}").capture(TOKEN, capture));
        assertThrows(ProtocolException.class, () -> mock(200,
                accepted().put("operationId", UUID.randomUUID().toString()).toString()).capture(TOKEN, capture));
        assertThrows(ProtocolException.class, () -> mock(200, envelope("accepted").put("frame",
                envelope("unused").put("changes", new JSONArray())).toString()).capture(TOKEN, capture));
        assertThrows(ProtocolException.class, () -> mock(409, accepted().toString()).capture(TOKEN, capture));
        assertThrows(ProtocolException.class, () -> mock(200, " ".repeat(1_048_577)).capture(TOKEN, capture));
    }

    @Test
    public void propagatesTransportFailuresAndReplaysTheSameBodyWhenCalledAgain() throws IOException {
        SocketTimeoutException timeout = new SocketTimeoutException("mock timeout");
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<String> firstBody = new AtomicReference<>();
        PrismCaptureClient client = mock(chain -> {
            String body = bodyText(chain.request());
            if (calls.getAndIncrement() == 0) {
                firstBody.set(body);
                throw timeout;
            }
            assertEquals(firstBody.get(), body);
            return response(chain.request(), 200, accepted().toString());
        });
        assertSame(timeout, assertThrows(SocketTimeoutException.class, () -> client.capture(TOKEN, capture)));
        assertEquals(1, calls.get());
        assertEquals(PrismCaptureResult.Status.ACCEPTED, client.capture(TOKEN, capture).status());
        assertEquals(2, calls.get());
    }

    @Test
    public void validatesOriginsCredentialsAndRequiredCaptureFields() throws JSONException {
        for (String origin : new String[]{"http://prism.example", "https://prism.example/site",
                "https://user@prism.example", "https://prism.example?query", "https://prism.example#fragment"}) {
            assertThrows(IllegalArgumentException.class, () -> new PrismCaptureClient(origin));
        }
        new PrismCaptureClient("http://localhost:5173");
        new PrismCaptureClient("http://[::1]:5173");

        AtomicInteger calls = new AtomicInteger();
        PrismCaptureClient client = mock(chain -> {
            calls.incrementAndGet();
            return response(chain.request(), 200, accepted().toString());
        });
        assertThrows(IllegalArgumentException.class, () -> client.capture(TOKEN + "\r\nCookie: bad", capture));
        assertEquals(0, calls.get());
        assertThrows(IllegalArgumentException.class, () -> new PrismCaptureRequest(" \u00a0 ", PERMALINK));
        assertThrows(IllegalArgumentException.class, () -> new PrismCaptureRequest("a".repeat(501), PERMALINK));
        assertThrows(IllegalArgumentException.class, () -> new PrismCaptureRequest("a\0", PERMALINK));
        assertThrows(IllegalArgumentException.class, () -> new PrismCaptureRequest("\ud800", PERMALINK));
        assertThrows(IllegalArgumentException.class, () -> new PrismCaptureRequest(TITLE, "https://x.com/example"));
        assertFalse(new PrismCaptureRequest(TITLE, "https://x.com/i/status/20").json().isEmpty());
    }

    private interface MockExchange {
        Response intercept(Interceptor.Chain chain) throws IOException, JSONException;
    }

    private static PrismCaptureClient mock(MockExchange exchange) {
        return new PrismCaptureClient(ORIGIN, new OkHttpClient.Builder().addInterceptor(chain -> {
            try {
                return exchange.intercept(chain);
            } catch (JSONException error) {
                throw new AssertionError(error);
            }
        }));
    }

    private static PrismCaptureClient mock(int code, String body) {
        return mock(chain -> response(chain.request(), code, body));
    }

    private JSONObject envelope(String status) throws JSONException {
        return new JSONObject().put("protocolVersion", 1).put("operationId", capture.operationId().toString())
                .put("status", status);
    }

    private JSONObject accepted() throws JSONException {
        JSONObject change = new JSONObject().put("type", "bookmark.upsert")
                .put("bookmark", new JSONObject().put("id", capture.bookmarkId().toString()));
        JSONObject frame = new JSONObject().put("protocolVersion", 1)
                .put("operationId", capture.operationId().toString()).put("seq", "1")
                .put("changes", new JSONArray().put(change));
        return envelope("accepted").put("frame", frame);
    }

    private static String bodyText(Request request) throws IOException {
        Buffer buffer = new Buffer();
        request.body().writeTo(buffer);
        return buffer.readUtf8();
    }

    private static Response response(Request request, int code, String body) {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(code).message("mock response").body(ResponseBody.create(body, JSON)).build();
    }
}
