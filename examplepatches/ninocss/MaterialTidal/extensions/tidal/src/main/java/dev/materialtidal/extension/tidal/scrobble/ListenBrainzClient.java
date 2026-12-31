package dev.materialtidal.extension.tidal.scrobble;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import dev.materialtidal.extension.tidal.scrobble.ScrobbleModels.ScrobbleTrack;

/**
 * Pure Java HTTP client for the ListenBrainz API (compatible with self-hosted instances).
 */
@SuppressWarnings("unused")
public final class ListenBrainzClient {

    public static final int MAX_BATCH_SIZE = 50;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;

    private ListenBrainzClient() {
    }

    public static final class ValidationResult {
        public final boolean valid;
        public final String userName;
        public final String error;

        public ValidationResult(boolean valid, String userName, String error) {
            this.valid = valid;
            this.userName = userName == null ? "" : userName;
            this.error = error == null ? "" : error;
        }
    }

    public static final class SubmitResult {
        public final boolean ok;
        public final boolean retryable;
        public final boolean authError;
        public final int httpCode;
        public final long retryAfterMs;
        public final String message;

        public SubmitResult(
                boolean ok,
                boolean retryable,
                boolean authError,
                int httpCode,
                long retryAfterMs,
                String message
        ) {
            this.ok = ok;
            this.retryable = retryable;
            this.authError = authError;
            this.httpCode = httpCode;
            this.retryAfterMs = Math.max(0L, retryAfterMs);
            this.message = message == null ? "" : message;
        }
    }

    public static ValidationResult validateToken(String baseUrl, String token) {
        String cleanUrl = normalizeBaseUrl(baseUrl);
        String cleanToken = token == null ? "" : token.trim();
        if (cleanToken.isEmpty()) {
            return new ValidationResult(false, "", "Empty token");
        }
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(cleanUrl + "/1/validate-token").openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Token " + cleanToken);
            conn.setRequestProperty("User-Agent", "MaterialTidal/0.7.1");

            int code = conn.getResponseCode();
            String body = readAll(code >= 400 ? conn.getErrorStream() : conn.getInputStream());
            conn.disconnect();

            Map<String, Object> json = ScrobbleModels.parseJsonObject(body);
            if (code >= 200 && code < 300 && json != null) {
                boolean valid = ScrobbleModels.asBool(json.get("valid"), false);
                String user = ScrobbleModels.asString(json.get("user_name"));
                if (valid) {
                    return new ValidationResult(true, user, "");
                }
                return new ValidationResult(false, "", ScrobbleModels.asString(json.get("message")));
            }
            if (json != null) {
                String err = ScrobbleModels.asString(json.get("error"));
                if (!err.isEmpty()) {
                    return new ValidationResult(false, "", err);
                }
            }
            return new ValidationResult(false, "", "HTTP " + code);
        } catch (IOException e) {
            return new ValidationResult(false, "", e.getMessage() == null ? "Network error" : e.getMessage());
        }
    }

    public static SubmitResult submitPlayingNow(String baseUrl, String token, ScrobbleTrack track) {
        if (track == null || !track.isNowPlayingEligible()) {
            return new SubmitResult(true, false, false, 200, 0L, "Skipped");
        }
        String payload = "{\"listen_type\":\"playing_now\",\"payload\":[{"
                + "\"track_metadata\":" + buildTrackMetadataJson(track)
                + "}]}";
        return postJson(normalizeBaseUrl(baseUrl) + "/1/submit-listens", token, payload);
    }

    public static SubmitResult submitBatch(String baseUrl, String token, List<ScrobbleTrack> tracks) {
        if (tracks == null || tracks.isEmpty()) {
            return new SubmitResult(true, false, false, 200, 0L, "Empty batch");
        }
        int count = Math.min(tracks.size(), MAX_BATCH_SIZE);
        String listenType = count == 1 ? "single" : "import";
        StringBuilder sb = new StringBuilder();
        sb.append("{\"listen_type\":\"").append(listenType).append("\",\"payload\":[");
        for (int i = 0; i < count; i++) {
            ScrobbleTrack t = tracks.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"listened_at\":").append(t.startedAtEpochSec)
                    .append(",\"track_metadata\":").append(buildTrackMetadataJson(t))
                    .append('}');
        }
        sb.append("]}");
        return postJson(normalizeBaseUrl(baseUrl) + "/1/submit-listens", token, sb.toString());
    }

    private static String buildTrackMetadataJson(ScrobbleTrack track) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"artist_name\":").append(ScrobbleModels.quoteJson(track.artist))
                .append(",\"track_name\":").append(ScrobbleModels.quoteJson(track.title));
        if (!track.album.isEmpty()) {
            sb.append(",\"release_name\":").append(ScrobbleModels.quoteJson(track.album));
        }
        sb.append(",\"additional_info\":{\"media_player\":\"TIDAL (MaterialTidal)\"");
        if (track.durationSec > 0) {
            sb.append(",\"duration_ms\":").append(track.durationSec * 1000L);
        }
        if (track.trackNumber > 0) {
            sb.append(",\"tracknumber\":").append(track.trackNumber);
        }
        sb.append("}}");
        return sb.toString();
    }

    private static SubmitResult postJson(String url, String token, String jsonPayload) {
        byte[] bytes = jsonPayload.getBytes(StandardCharsets.UTF_8);
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Authorization", "Token " + (token == null ? "" : token.trim()));
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", "MaterialTidal/0.7.1");
            conn.setFixedLengthStreamingMode(bytes.length);

            try (OutputStream out = conn.getOutputStream()) {
                out.write(bytes);
            }
            int code = conn.getResponseCode();
            String resetHeader = conn.getHeaderField("X-RateLimit-Reset-In");
            long retryAfterMs = 0L;
            if (resetHeader != null) {
                try {
                    retryAfterMs = Long.parseLong(resetHeader.trim()) * 1000L;
                } catch (NumberFormatException ignored) {
                }
            }
            String body = readAll(code >= 400 ? conn.getErrorStream() : conn.getInputStream());
            conn.disconnect();

            if (code >= 200 && code < 300) {
                return new SubmitResult(true, false, false, code, 0L, "OK");
            }
            boolean authError = (code == 401 || code == 403);
            boolean retryable = (code == 429 || code >= 500);
            String msg = "HTTP " + code;
            Map<String, Object> json = ScrobbleModels.parseJsonObject(body);
            if (json != null) {
                String err = ScrobbleModels.asString(json.get("error"));
                if (!err.isEmpty()) {
                    msg = err;
                }
            }
            return new SubmitResult(false, retryable, authError, code, retryAfterMs, msg);
        } catch (IOException e) {
            return new SubmitResult(false, true, false, -1, 0L,
                    e.getMessage() == null ? "Network error" : e.getMessage());
        }
    }

    private static String normalizeBaseUrl(String baseUrl) {
        String s = baseUrl == null ? "" : baseUrl.trim();
        if (s.isEmpty()) {
            return ScrobbleConfig.DEFAULT_LISTENBRAINZ_URL;
        }
        while (s.endsWith("/")) {
            s = s.substring(0, s.length() - 1);
        }
        return s.isEmpty() ? ScrobbleConfig.DEFAULT_LISTENBRAINZ_URL : s;
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        try (InputStream s = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[2048];
            int n;
            while ((n = s.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
