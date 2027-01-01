package dev.materialtidal.extension.tidal.scrobble;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import dev.materialtidal.extension.tidal.scrobble.ScrobbleModels.ScrobbleTrack;

/**
 * Pure Java HTTP client for the Last.fm 2.0 Web Services API.
 * Supports injectable base URL for loopback unit tests.
 */
@SuppressWarnings("unused")
public final class LastFmClient {

    public static final String DEFAULT_BASE_URL = "https://ws.audioscrobbler.com/2.0/";
    public static final int MAX_BATCH_SIZE = 50;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 12_000;

    private LastFmClient() {
    }

    public static final class AuthResult {
        public final boolean ok;
        public final String sessionKey;
        public final String username;
        public final String error;

        public AuthResult(boolean ok, String sessionKey, String username, String error) {
            this.ok = ok;
            this.sessionKey = sessionKey == null ? "" : sessionKey;
            this.username = username == null ? "" : username;
            this.error = error == null ? "" : error;
        }
    }

    public static final class SubmitResult {
        public final boolean ok;
        public final boolean retryable;
        public final boolean authError;
        public final int errorCode;
        public final String message;

        public SubmitResult(boolean ok, boolean retryable, boolean authError, int errorCode, String message) {
            this.ok = ok;
            this.retryable = retryable;
            this.authError = authError;
            this.errorCode = errorCode;
            this.message = message == null ? "" : message;
        }
    }

    /**
     * Computes Last.fm {@code api_sig}: lowercase MD5 hex of sorted key+value pairs (excluding
     * {@code format} and {@code callback}) concatenated with {@code apiSecret}.
     */
    public static String computeApiSignature(Map<String, String> params, String apiSecret) {
        TreeMap<String, String> sorted = new TreeMap<>();
        if (params != null) {
            for (Map.Entry<String, String> e : params.entrySet()) {
                String k = e.getKey();
                if (k == null || "format".equals(k) || "callback".equals(k)) {
                    continue;
                }
                sorted.put(k, e.getValue() == null ? "" : e.getValue());
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            sb.append(e.getKey()).append(e.getValue());
        }
        sb.append(apiSecret == null ? "" : apiSecret);
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(32);
            for (byte b : digest) {
                hex.append(String.format("%02x", b & 0xFF));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("MD5 unavailable", e);
        }
    }

    public static AuthResult getMobileSession(
            String apiKey,
            String apiSecret,
            String username,
            String password
    ) {
        return getMobileSession(DEFAULT_BASE_URL, apiKey, apiSecret, username, password);
    }

    public static AuthResult getMobileSession(
            String baseUrl,
            String apiKey,
            String apiSecret,
            String username,
            String password
    ) {
        TreeMap<String, String> params = new TreeMap<>();
        params.put("method", "auth.getMobileSession");
        params.put("api_key", safe(apiKey));
        params.put("username", safe(username));
        params.put("password", password == null ? "" : password);
        params.put("api_sig", computeApiSignature(params, safe(apiSecret)));
        params.put("format", "json");

        try {
            HttpResponse resp = postForm(baseUrl, params);
            Map<String, Object> json = ScrobbleModels.parseJsonObject(resp.body);
            if (json != null && json.containsKey("error")) {
                String msg = ScrobbleModels.asString(json.get("message"));
                int code = ScrobbleModels.asInt(json.get("error"), -1);
                return new AuthResult(false, "", "", msg.isEmpty() ? ("Last.fm error " + code) : msg);
            }
            if (resp.code >= 200 && resp.code < 300 && json != null) {
                Object sessionObj = json.get("session");
                if (sessionObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> session = (Map<String, Object>) sessionObj;
                    String sk = ScrobbleModels.asString(session.get("key"));
                    String name = ScrobbleModels.asString(session.get("name"));
                    if (!sk.isEmpty()) {
                        return new AuthResult(true, sk, name.isEmpty() ? safe(username) : name, "");
                    }
                }
            }
            return new AuthResult(false, "", "", "HTTP " + resp.code);
        } catch (IOException e) {
            return new AuthResult(false, "", "", e.getMessage() == null ? "Network error" : e.getMessage());
        }
    }

    public static SubmitResult updateNowPlaying(
            String apiKey,
            String apiSecret,
            String sessionKey,
            ScrobbleTrack track
    ) {
        return updateNowPlaying(DEFAULT_BASE_URL, apiKey, apiSecret, sessionKey, track);
    }

    public static SubmitResult updateNowPlaying(
            String baseUrl,
            String apiKey,
            String apiSecret,
            String sessionKey,
            ScrobbleTrack track
    ) {
        if (track == null || !track.isNowPlayingEligible()) {
            return new SubmitResult(true, false, false, 0, "Skipped");
        }
        TreeMap<String, String> params = new TreeMap<>();
        params.put("method", "track.updateNowPlaying");
        params.put("api_key", safe(apiKey));
        params.put("sk", safe(sessionKey));
        params.put("artist", track.artist);
        params.put("track", track.title);
        if (!track.album.isEmpty()) {
            params.put("album", track.album);
        }
        if (!track.albumArtist.isEmpty()) {
            params.put("albumArtist", track.albumArtist);
        }
        if (track.durationSec > 0) {
            params.put("duration", String.valueOf(track.durationSec));
        }
        if (track.trackNumber > 0) {
            params.put("trackNumber", String.valueOf(track.trackNumber));
        }
        params.put("api_sig", computeApiSignature(params, safe(apiSecret)));
        params.put("format", "json");
        return executeSubmit(baseUrl, params);
    }

    public static SubmitResult scrobbleBatch(
            String apiKey,
            String apiSecret,
            String sessionKey,
            List<ScrobbleTrack> tracks
    ) {
        return scrobbleBatch(DEFAULT_BASE_URL, apiKey, apiSecret, sessionKey, tracks);
    }

    public static SubmitResult scrobbleBatch(
            String baseUrl,
            String apiKey,
            String apiSecret,
            String sessionKey,
            List<ScrobbleTrack> tracks
    ) {
        if (tracks == null || tracks.isEmpty()) {
            return new SubmitResult(true, false, false, 0, "Empty batch");
        }
        int count = Math.min(tracks.size(), MAX_BATCH_SIZE);
        TreeMap<String, String> params = new TreeMap<>();
        params.put("method", "track.scrobble");
        params.put("api_key", safe(apiKey));
        params.put("sk", safe(sessionKey));
        for (int i = 0; i < count; i++) {
            ScrobbleTrack t = tracks.get(i);
            params.put("artist[" + i + "]", t.artist);
            params.put("track[" + i + "]", t.title);
            params.put("timestamp[" + i + "]", String.valueOf(t.startedAtEpochSec));
            if (!t.album.isEmpty()) {
                params.put("album[" + i + "]", t.album);
            }
            if (!t.albumArtist.isEmpty()) {
                params.put("albumArtist[" + i + "]", t.albumArtist);
            }
            if (t.durationSec > 0) {
                params.put("duration[" + i + "]", String.valueOf(t.durationSec));
            }
            if (t.trackNumber > 0) {
                params.put("trackNumber[" + i + "]", String.valueOf(t.trackNumber));
            }
        }
        params.put("api_sig", computeApiSignature(params, safe(apiSecret)));
        params.put("format", "json");
        return executeSubmit(baseUrl, params);
    }

    private static SubmitResult executeSubmit(String baseUrl, Map<String, String> params) {
        try {
            HttpResponse resp = postForm(baseUrl, params);
            Map<String, Object> json = ScrobbleModels.parseJsonObject(resp.body);
            if (json != null && json.containsKey("error")) {
                int code = ScrobbleModels.asInt(json.get("error"), -1);
                String msg = ScrobbleModels.asString(json.get("message"));
                boolean retryable = (code == 11 || code == 16 || code == 29 || resp.code >= 500 || resp.code == 429);
                boolean authError = (code == 4 || code == 9 || code == 10 || code == 26);
                return new SubmitResult(false, retryable, authError, code,
                        msg.isEmpty() ? ("Last.fm error " + code) : msg);
            }
            if (resp.code >= 200 && resp.code < 300) {
                return new SubmitResult(true, false, false, 0, "OK");
            }
            boolean retryable = (resp.code >= 500 || resp.code == 429);
            boolean authError = (resp.code == 401 || resp.code == 403);
            return new SubmitResult(false, retryable, authError, resp.code, "HTTP " + resp.code);
        } catch (IOException e) {
            return new SubmitResult(false, true, false, -1,
                    e.getMessage() == null ? "Network error" : e.getMessage());
        }
    }

    private static final class HttpResponse {
        final int code;
        final String body;

        HttpResponse(int code, String body) {
            this.code = code;
            this.body = body == null ? "" : body;
        }
    }

    private static HttpResponse postForm(String baseUrl, Map<String, String> params) throws IOException {
        StringBuilder body = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (body.length() > 0) body.append('&');
            body.append(URLEncoder.encode(e.getKey(), "UTF-8"));
            body.append('=');
            body.append(URLEncoder.encode(e.getValue(), "UTF-8"));
        }
        byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);

        HttpURLConnection conn = (HttpURLConnection) new URL(baseUrl).openConnection();
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        conn.setRequestProperty("User-Agent", "MaterialTidal/0.8.0");
        conn.setFixedLengthStreamingMode(payload.length);

        try (OutputStream out = conn.getOutputStream()) {
            out.write(payload);
        }
        int code = conn.getResponseCode();
        InputStream in = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        String respBody = readAll(in);
        conn.disconnect();
        return new HttpResponse(code, respBody);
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

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
