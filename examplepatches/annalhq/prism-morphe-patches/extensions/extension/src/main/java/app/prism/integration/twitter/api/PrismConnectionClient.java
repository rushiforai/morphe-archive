package app.prism.integration.twitter.api;

import java.io.IOException;
import java.net.ProtocolException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PrismConnectionClient {
    private static final String PAIR_PATH = "/api/v1/extension/pair";
    private static final String CATALOG_PATH = "/api/v1/extension/catalog";
    private static final String INVALID_CODE = "Enter a valid Prism pairing code.";
    private static final String CONNECTION_PATH = "/api/v1/extension/connection";
    private static final int PAIR_RESPONSE_LIMIT = 4096;
    private static final int CATALOG_RESPONSE_LIMIT = 4 * 1_048_576;
    private static final Pattern PAIRING_CODE = Pattern.compile("prism1\\.([A-Za-z0-9_-]+)\\.[A-Za-z0-9_-]{20,128}");

    private final OkHttpClient http;

    public PrismConnectionClient() {
        this(new OkHttpClient.Builder());
    }

    PrismConnectionClient(OkHttpClient.Builder builder) {
        http = PrismHttp.client(builder);
    }

    /** Reads the instance address for display before sending the pairing code. */
    public static URI pairingOrigin(String code) {
        if (code == null) {
            throw new IllegalArgumentException(INVALID_CODE);
        }
        String trimmed = code.trim();
        Matcher match = PAIRING_CODE.matcher(trimmed);
        if (trimmed.length() > 1024 || !match.matches()) {
            throw new IllegalArgumentException(INVALID_CODE);
        }
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(match.group(1));
            String value = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            URI origin = PrismHttp.origin(value);
            if (!HttpUrl.get(value).toString().equals(value + "/")) {
                throw new IllegalArgumentException(INVALID_CODE);
            }
            return origin;
        } catch (IllegalArgumentException | CharacterCodingException error) {
            throw new IllegalArgumentException(INVALID_CODE);
        }
    }

    /** Redeems the code against its embedded origin. Call on a background thread. */
    public PrismConnection pair(String code) throws IOException {
        return pair(code, PrismConnection.DEFAULT_NAME);
    }

    public PrismConnection pair(String code, String deviceName) throws IOException {
        URI origin = pairingOrigin(code);
        String name = PrismConnection.normalizeName(deviceName);
        if (!PrismConnection.validName(name)) throw new IllegalArgumentException("Invalid Prism device name.");
        String trimmed = code.trim();
        String json;
        try {
            json = new JSONObject().put("code", trimmed).put("name", name).toString();
        } catch (JSONException error) {
            throw new ProtocolException("Could not encode the Prism pairing request.");
        }
        Request request = PrismHttp.request(origin, PAIR_PATH)
                .post(RequestBody.create(json, PrismHttp.JSON))
                .build();
        try (Response response = http.newCall(request).execute()) {
            if (response.code() != 200) {
                throw PrismHttp.httpError(response, trimmed);
            }
            try {
                JSONObject result = PrismHttp.readJson(response, PAIR_RESPONSE_LIMIT);
                return PrismConnection.verified(origin, PrismHttp.requiredString(result, "connectionId"),
                        PrismHttp.requiredString(result, "token")).withName(name);
            } catch (JSONException | IllegalArgumentException error) {
                throw new ProtocolException("Prism returned an invalid pairing response.");
            }
        }
    }

    public PrismConnection rename(PrismConnection connection, String name) throws IOException {
        PrismConnection updated = connection.withName(name);
        try {
            String json = new JSONObject().put("name", updated.name()).toString();
            Request request = PrismHttp.authenticatedRequest(connection.origin(), CONNECTION_PATH, connection.token())
                    .patch(RequestBody.create(json, PrismHttp.JSON))
                    .build();
            try (Response response = http.newCall(request).execute()) {
                if (response.code() != 200) throw PrismHttp.httpError(response, connection.token());
                JSONObject result = PrismHttp.readJson(response, PAIR_RESPONSE_LIMIT);
                if (!updated.name().equals(PrismHttp.requiredString(result, "name"))) {
                    throw new ProtocolException("Prism did not confirm the requested device name.");
                }
                return updated;
            }
        } catch (JSONException invalid) {
            throw new ProtocolException("Invalid Prism device name response.");
        }
    }

    /** Confirms that the paired connection can read its catalog. Call on a background thread. */
    public void testConnection(PrismConnection connection) throws IOException {
        try {
            JSONObject catalog = readCatalog(connection);
            catalog.getJSONArray("tags");
            catalog.getJSONArray("people");
        } catch (JSONException error) {
            throw new ProtocolException("Prism returned an invalid catalog response.");
        }
    }

    /** Reads existing tags for the save editor. Call on a background thread. */
    public List<Tag> listTags(PrismConnection connection) throws IOException {
        try {
            JSONArray rows = readCatalog(connection).getJSONArray("tags");
            var tags = new ArrayList<Tag>(rows.length());
            for (int index = 0; index < rows.length(); index++) {
                JSONObject row = rows.getJSONObject(index);
                String id = PrismHttp.requiredString(row, "id");
                UUID uuid = UUID.fromString(id);
                if (!uuid.toString().equals(id)) throw new JSONException("Invalid Prism tag ID.");
                tags.add(new Tag(uuid, PrismHttp.requiredString(row, "name"), connection));
            }
            return tags;
        } catch (JSONException | IllegalArgumentException error) {
            throw new ProtocolException("Prism returned an invalid tag catalog.");
        }
    }

    private JSONObject readCatalog(PrismConnection connection) throws IOException, JSONException {
        Request request = PrismHttp.authenticatedRequest(connection.origin(), CATALOG_PATH, connection.token())
                .get()
                .build();
        try (Response response = http.newCall(request).execute()) {
            if (response.code() != 200) {
                throw PrismHttp.httpError(response, connection.token());
            }
            return PrismHttp.readJson(response, CATALOG_RESPONSE_LIMIT);
        }
    }

    public static final class Tag {
        private final UUID id;
        private final String name;
        private final URI origin;
        private final UUID connectionId;

        private Tag(UUID id, String name, PrismConnection connection) {
            this.id = id;
            this.name = name;
            this.origin = connection.origin();
            this.connectionId = connection.connectionId();
        }

        public String name() {
            return name;
        }

        UUID id() {
            return id;
        }

        boolean belongsTo(PrismConnection connection) {
            return connectionId.equals(connection.connectionId()) && origin.equals(connection.origin());
        }
    }
}
