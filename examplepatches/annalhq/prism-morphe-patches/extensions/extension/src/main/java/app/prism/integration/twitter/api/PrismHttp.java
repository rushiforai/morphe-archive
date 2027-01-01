package app.prism.integration.twitter.api;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ProtocolException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import okhttp3.Authenticator;
import okhttp3.CookieJar;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONException;
import org.json.JSONObject;

final class PrismHttp {
    static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static final String INVALID_ORIGIN = "Use a Prism HTTPS origin or an HTTP loopback origin.";
    private static final Pattern TOKEN = Pattern.compile("prismext\\.[0-9a-f-]{36}\\.[A-Za-z0-9_-]{40,64}");
    private static final int ERROR_RESPONSE_LIMIT = 1_048_576;

    private PrismHttp() {}

    static OkHttpClient client(OkHttpClient.Builder builder) {
        return builder
                .cookieJar(CookieJar.NO_COOKIES)
                .authenticator(Authenticator.NONE)
                .proxyAuthenticator(Authenticator.NONE)
                .followRedirects(false)
                .retryOnConnectionFailure(false)
                .connectTimeout(10, TimeUnit.SECONDS)
                .callTimeout(20, TimeUnit.SECONDS)
                .build();
    }

    static URI origin(String value) {
        if (value == null) {
            throw new IllegalArgumentException(INVALID_ORIGIN);
        }
        URI origin;
        try {
            origin = new URI(value);
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException(INVALID_ORIGIN);
        }
        String host = origin.getHost();
        boolean loopback = "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "[::1]".equals(host);
        if (host == null || origin.getRawUserInfo() != null || origin.getRawQuery() != null
                || origin.getRawFragment() != null || origin.getPort() == 0 || origin.getPort() > 65535
                || !(origin.getRawPath().isEmpty() || "/".equals(origin.getRawPath()))
                || !("https".equalsIgnoreCase(origin.getScheme())
                        || (loopback && "http".equalsIgnoreCase(origin.getScheme())))) {
            throw new IllegalArgumentException(INVALID_ORIGIN);
        }
        return origin;
    }

    static Request.Builder request(URI origin, String path) {
        return new Request.Builder()
                .url(origin.resolve(path).toASCIIString())
                .header("Accept", "application/json")
                .header("Cache-Control", "no-store");
    }

    static Request.Builder authenticatedRequest(URI origin, String path, String token) {
        if (!validToken(token)) {
            throw new IllegalArgumentException("A paired Prism extension token is required.");
        }
        return request(origin, path).header("Authorization", "Bearer " + token);
    }

    static boolean validToken(String token) {
        return token != null && TOKEN.matcher(token).matches();
    }

    static String requiredString(JSONObject json, String key) throws JSONException {
        Object value = json.get(key);
        if (!(value instanceof String) || ((String) value).isEmpty()) {
            throw new JSONException("Expected a nonempty string.");
        }
        return (String) value;
    }

    static JSONObject readJson(Response response, int limit) throws IOException, JSONException {
        ResponseBody body = response.body();
        if (body == null) {
            throw new ProtocolException("Prism returned an empty response.");
        }
        InputStream input = body.byteStream();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int count; (count = input.read(buffer)) != -1; ) {
            if (output.size() + count > limit) {
                throw new ProtocolException("Prism's response exceeds the size limit.");
            }
            output.write(buffer, 0, count);
        }
        return new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
    }

    static PrismHttpException httpError(Response response, String secret) throws IOException {
        try {
            JSONObject json = readJson(response, ERROR_RESPONSE_LIMIT);
            Object requestId = json.opt("requestId");
            return new PrismHttpException(response.code(), redact(requiredString(json, "code"), secret),
                    redact(requiredString(json, "message"), secret),
                    requestId instanceof String ? redact((String) requestId, secret) : null);
        } catch (JSONException | ProtocolException error) {
            return new PrismHttpException(response.code(), null, "Prism returned HTTP " + response.code() + ".", null);
        }
    }

    private static String redact(String value, String secret) {
        return value.replace(secret, "[redacted]");
    }
}
