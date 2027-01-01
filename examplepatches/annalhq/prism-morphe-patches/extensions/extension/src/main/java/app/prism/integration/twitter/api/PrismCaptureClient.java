package app.prism.integration.twitter.api;

import java.io.IOException;
import java.net.ProtocolException;
import java.net.URI;
import java.util.UUID;
import java.util.function.Consumer;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PrismCaptureClient {
    private static final String BOOKMARKS_PATH = "/api/v1/extension/bookmarks";
    private static final int MAX_RESPONSE_BYTES = 1_048_576;

    private final URI origin;
    private final OkHttpClient http;

    public PrismCaptureClient(String origin) {
        this(origin, new OkHttpClient.Builder());
    }

    PrismCaptureClient(String origin, OkHttpClient.Builder builder) {
        this.origin = PrismHttp.origin(origin);
        http = PrismHttp.client(builder);
    }

    /** Submits one save and waits for Prism's reply. Call on a background thread. */
    public PrismCaptureResult capture(String token, PrismCaptureRequest capture) throws IOException {
        return capture(token, capture, call -> {});
    }

    PrismCaptureResult capture(String token, PrismCaptureRequest capture, Consumer<Call> onCall) throws IOException {
        Request.Builder request = PrismHttp.authenticatedRequest(origin, BOOKMARKS_PATH, token);
        String json;
        try {
            json = capture.json();
        } catch (JSONException error) {
            throw new ProtocolException("Could not encode the Prism capture request.");
        }
        Call call = http.newCall(request.post(RequestBody.create(json, PrismHttp.JSON)).build());
        onCall.accept(call);
        try (Response response = call.execute()) {
            int code = response.code();
            if (code != 200 && code != 409) {
                throw new HttpError(PrismHttp.httpError(response, token));
            }
            try {
                return commandResult(code, PrismHttp.readJson(response, MAX_RESPONSE_BYTES), capture);
            } catch (JSONException | IllegalArgumentException error) {
                throw new ProtocolException("Prism returned an invalid capture response.");
            }
        }
    }

    private static PrismCaptureResult commandResult(int code, JSONObject json, PrismCaptureRequest request)
            throws JSONException {
        UUID operationId = request.operationId();
        if (!matchesEnvelope(json, operationId)) {
            throw new JSONException("Unexpected protocol version or operation ID.");
        }
        String status = PrismHttp.requiredString(json, "status");
        if (code == 200 && "accepted".equals(status)) {
            JSONObject frame = json.getJSONObject("frame");
            if (!matchesEnvelope(frame, operationId)) {
                throw new JSONException("Unexpected change frame.");
            }
            JSONArray changes = frame.getJSONArray("changes");
            for (int i = 0; i < changes.length(); i++) {
                JSONObject change = changes.getJSONObject(i);
                if ("bookmark.upsert".equals(change.opt("type"))
                        && request.bookmarkId().toString().equals(change.getJSONObject("bookmark").opt("id"))) {
                    return new PrismCaptureResult(PrismCaptureResult.Status.ACCEPTED, operationId,
                            request.bookmarkId(), null);
                }
            }
            throw new JSONException("The change frame did not contain the saved bookmark.");
        }
        if (code == 200 && "already_exists".equals(status)) {
            String id = PrismHttp.requiredString(json.getJSONObject("bookmark"), "id");
            UUID duplicate = UUID.fromString(id);
            if (!duplicate.toString().equals(id)) {
                throw new JSONException("Invalid existing bookmark ID.");
            }
            return new PrismCaptureResult(PrismCaptureResult.Status.ALREADY_EXISTS, operationId, duplicate, null);
        }
        if (code == 409 && "rejected".equals(status)) {
            JSONObject error = json.getJSONObject("error");
            return new PrismCaptureResult(PrismCaptureResult.Status.REJECTED, operationId, null,
                    new PrismCaptureResult.Rejection(PrismHttp.requiredString(error, "code"),
                            PrismHttp.requiredString(error, "message")));
        }
        throw new JSONException("Unexpected capture result status.");
    }

    private static boolean matchesEnvelope(JSONObject json, UUID operationId) {
        return Integer.valueOf(1).equals(json.opt("protocolVersion"))
                && operationId.toString().equals(json.opt("operationId"));
    }

    public static final class HttpError extends PrismHttpException {
        private HttpError(PrismHttpException error) {
            super(error.statusCode(), error.errorCode(), error.getMessage(), error.requestId());
        }
    }
}
