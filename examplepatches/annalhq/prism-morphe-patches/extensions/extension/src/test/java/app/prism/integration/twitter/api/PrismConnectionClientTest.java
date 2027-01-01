package app.prism.integration.twitter.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import java.io.IOException;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class PrismConnectionClientTest {
    private static final String ORIGIN = "https://prism.example:8443";
    private static final String CONNECTION_ID = "00000000-0000-4000-8000-000000000001";
    private static final String TOKEN = "prismext." + CONNECTION_ID + "." + "B".repeat(43);
    private static final String PAIRING_CODE = pairingCode(ORIGIN);
    private static final String PAIRED = "{\"connectionId\":\"" + CONNECTION_ID + "\",\"token\":\"" + TOKEN + "\"}";

    @Test
    public void pairsAtTheEmbeddedOriginAndTestsTheReturnedConnection() throws IOException {
        AtomicInteger calls = new AtomicInteger();
        PrismConnectionClient client = mock(request -> {
            assertEquals("application/json", request.header("Accept"));
            assertEquals("no-store", request.header("Cache-Control"));
            assertNull(request.header("Cookie"));
            if (calls.getAndIncrement() == 0) {
                assertEquals("POST", request.method());
                assertEquals(ORIGIN + "/api/v1/extension/pair", request.url().toString());
                assertNull(request.header("Authorization"));
                assertEquals("application/json; charset=utf-8", request.body().contentType().toString());
                Buffer buffer = new Buffer();
                request.body().writeTo(buffer);
                JSONObject json = new JSONObject(buffer.readUtf8());
                assertEquals(2, json.length());
                assertEquals(PAIRING_CODE, json.getString("code"));
                assertEquals("Prism for NewX", json.getString("name"));
                return response(request, 200, PAIRED);
            }
            assertEquals("GET", request.method());
            assertEquals(ORIGIN + "/api/v1/extension/catalog", request.url().toString());
            assertEquals("Bearer " + TOKEN, request.header("Authorization"));
            assertNull(request.body());
            return response(request, 200, "{\"tags\":[],\"people\":[]}");
        });

        String pasted = "  " + PAIRING_CODE + "\n";
        assertEquals(URI.create(ORIGIN), PrismConnectionClient.pairingOrigin(pasted));
        assertEquals(0, calls.get());
        PrismConnection connection = client.pair(pasted);
        assertEquals(URI.create(ORIGIN), connection.origin());
        assertEquals(UUID.fromString(CONNECTION_ID), connection.connectionId());
        assertEquals(TOKEN, connection.token());
        assertFalse(connection.toString().contains(TOKEN));
        client.testConnection(connection);
        assertEquals(2, calls.get());
    }

    @Test
    public void renamesOnlyThePairedDevice() throws IOException {
        PrismConnection connection = mock(200, PAIRED).pair(PAIRING_CODE, "My phone");
        assertEquals("My phone", connection.name());
        PrismConnectionClient client = mock(request -> {
            assertEquals("PATCH", request.method());
            assertEquals(ORIGIN + "/api/v1/extension/connection", request.url().toString());
            assertEquals("Bearer " + TOKEN, request.header("Authorization"));
            assertNull(request.header("Cookie"));
            Buffer body = new Buffer();
            request.body().writeTo(body);
            assertEquals("Work phone", new JSONObject(body.readUtf8()).getString("name"));
            return response(request, 200, "{\"name\":\"Work phone\"}");
        });
        assertEquals("Work phone", client.rename(connection, " Work   phone ").name());
        assertThrows(IllegalArgumentException.class, () -> client.rename(connection, "x".repeat(61)));
        assertThrows(ProtocolException.class, () -> mock(200, "{}").rename(connection, "Work phone"));
    }

    @Test
    public void refusesMalformedCodesAndUnsafeOrNoncanonicalOriginsBeforeSending() {
        PrismConnectionClient client = mock(request -> {
            throw new AssertionError("Pairing request should have been rejected locally");
        });
        for (String code : new String[]{null, "", "prism2.a." + "A".repeat(43), PAIRING_CODE + ".extra",
                "prism1.!invalid." + "A".repeat(43), "prism1._w." + "A".repeat(43),
                pairingCode(ORIGIN) + "A".repeat(1024)}) {
            assertThrows(IllegalArgumentException.class, () -> client.pair(code));
        }
        for (String origin : new String[]{"http://prism.example", "https://prism.example/",
                "https://prism.example/capture", "https://prism.example#fragment", "https://prism.example?query",
                "https://user:pass@prism.example", "https://prism.example:443", "https://prism.example:65536"}) {
            assertThrows(IllegalArgumentException.class, () -> client.pair(pairingCode(origin)));
        }
        for (String origin : new String[]{"http://localhost:5173", "http://127.0.0.1:5173", "http://[::1]:5173"}) {
            assertEquals(URI.create(origin), PrismConnectionClient.pairingOrigin(pairingCode(origin)));
        }
    }

    @Test
    public void rejectsPairingRepliesWithMissingOrMismatchedCredentials() {
        for (String body : new String[]{"{}", "{\"connectionId\":\"" + CONNECTION_ID + "\"}",
                PAIRED.replace("\"connectionId\":\"" + CONNECTION_ID, "\"connectionId\":\"" + UUID.randomUUID()),
                PAIRED.replace(TOKEN, "other-token"), " ".repeat(4097)}) {
            assertThrows(ProtocolException.class, () -> mock(200, body).pair(PAIRING_CODE));
        }
    }

    @Test
    public void exposesExpiredCodesAndRedactsTheCodeFromAnErrorReply() {
        PrismHttpException error = assertThrows(PrismHttpException.class, () -> mock(410,
                "{\"code\":\"pairing_expired\",\"message\":\"Expired " + PAIRING_CODE + "\"}").pair(PAIRING_CODE));
        assertEquals(410, error.statusCode());
        assertEquals("pairing_expired", error.errorCode());
        assertEquals("Expired [redacted]", error.getMessage());
    }

    @Test
    public void reportsRevokedConnectionsAndRejectsCatalogLookalikes() throws IOException {
        PrismConnection connection = mock(200, PAIRED).pair(PAIRING_CODE);
        PrismHttpException revoked = assertThrows(PrismHttpException.class, () -> mock(401, """
                {"code":"extension_auth_invalid","message":"Connect it again.","requestId":"request-1"}
                """).testConnection(connection));
        assertEquals(401, revoked.statusCode());
        assertEquals("extension_auth_invalid", revoked.errorCode());
        assertEquals("request-1", revoked.requestId());
        assertThrows(ProtocolException.class, () -> mock(200, "<html>Sign in</html>").testConnection(connection));
        assertThrows(ProtocolException.class, () -> mock(200, "{\"tags\":[]}").testConnection(connection));
    }

    @Test
    public void propagatesPairingTimeoutsWithoutAnApplicationRetry() {
        SocketTimeoutException timeout = new SocketTimeoutException("mock timeout");
        AtomicInteger calls = new AtomicInteger();
        PrismConnectionClient client = mock(request -> {
            calls.incrementAndGet();
            throw timeout;
        });
        assertSame(timeout, assertThrows(SocketTimeoutException.class, () -> client.pair(PAIRING_CODE)));
        assertEquals(1, calls.get());
    }

    private interface MockExchange {
        Response respond(Request request) throws IOException, JSONException;
    }

    private static PrismConnectionClient mock(MockExchange exchange) {
        Interceptor interceptor = chain -> {
            try {
                return exchange.respond(chain.request());
            } catch (JSONException error) {
                throw new AssertionError(error);
            }
        };
        return new PrismConnectionClient(new OkHttpClient.Builder().addInterceptor(interceptor));
    }

    private static PrismConnectionClient mock(int code, String body) {
        return mock(request -> response(request, code, body));
    }

    private static Response response(Request request, int code, String body) {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code)
                .message("mock response").body(ResponseBody.create(body, MediaType.get("application/json"))).build();
    }

    private static String pairingCode(String origin) {
        return "prism1." + Base64.getUrlEncoder().withoutPadding().encodeToString(origin.getBytes(StandardCharsets.UTF_8))
                + "." + "A".repeat(43);
    }
}
