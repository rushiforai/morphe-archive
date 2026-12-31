package app.voidhack.extension.applemusic.discord;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.net.ssl.HttpsURLConnection;

final class DiscordHttp {
    private static final String API = "https://discord.com/api/v10/";

    static final class Failure extends IOException {
        final int status;
        final long retryMs;
        final boolean invalidGrant;
        final String diagnostic;

        Failure(int status, JSONObject body, String retryAfter) {
            super("Discord HTTP " + status);
            this.status = status;
            invalidGrant = "invalid_grant".equals(body.optString("error"));
            int code = body.optInt("code", 0);
            String field = invalidActivityField(body);
            diagnostic = "HTTP " + status + (code > 0 ? " / " + code : "") + (field == null ? "" : " / " + field);
            double seconds = body.optDouble("retry_after", 0);
            try { if (retryAfter != null) seconds = Math.max(seconds, Double.parseDouble(retryAfter)); }
            catch (NumberFormatException ignored) {}
            retryMs = (long) Math.ceil(seconds * 1000);
        }

        private static String invalidActivityField(JSONObject body) {
            JSONObject fields = body.optJSONObject("errors");
            if (fields != null) fields = fields.optJSONObject("activities");
            if (fields != null) fields = fields.optJSONObject("0");
            if (fields == null) return null;
            for (String name : new String[]{"buttons", "metadata", "assets", "timestamps", "details", "details_url",
                    "state", "type", "platform", "application_id", "name"}) {
                if (fields.has(name)) return name;
            }
            return null;
        }
    }

    static JSONObject token(String... pairs) throws IOException, JSONException {
        return form("oauth2/token", pairs);
    }

    static void revoke(String id, String token) throws IOException, JSONException {
        form("oauth2/token/revoke", "client_id", id, "token", token);
    }

    private static JSONObject form(String path, String... pairs) throws IOException, JSONException {
        StringBuilder form = new StringBuilder();
        for (int i = 0; i < pairs.length; i += 2) {
            if (i > 0) form.append('&');
            form.append(pairs[i]).append('=').append(URLEncoder.encode(pairs[i + 1], "UTF-8"));
        }
        return post(path, null, "application/x-www-form-urlencoded", form.toString());
    }

    static JSONObject session(String token, JSONObject body, boolean delete) throws IOException, JSONException {
        return post("users/@me/headless-sessions" + (delete ? "/delete" : ""), token, "application/json", body.toString());
    }

    private static JSONObject post(String path, String bearer, String type, String payload) throws IOException, JSONException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(API + path).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(10000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", type);
            connection.setRequestProperty("Accept", "application/json");
            if (bearer != null) connection.setRequestProperty("Authorization", "Bearer " + bearer);
            byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = connection.getOutputStream()) { out.write(bytes); }
            int status = connection.getResponseCode();
            boolean success = status >= 200 && status < 300;
            JSONObject response = new JSONObject();
            try (InputStream input = success ? connection.getInputStream() : connection.getErrorStream()) {
                if (input != null) {
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] chunk = new byte[4096];
                    int count;
                    while ((count = input.read(chunk)) != -1) {
                        if (buffer.size() + count > 131072) throw new IOException("Oversized Discord response");
                        buffer.write(chunk, 0, count);
                    }
                    if (buffer.size() != 0) {
                        try { response = new JSONObject(buffer.toString("UTF-8")); }
                        catch (JSONException error) { if (success) throw error; }
                    }
                }
            }
            if (!success) throw new Failure(status, response, connection.getHeaderField("Retry-After"));
            return response;
        } finally {
            connection.disconnect();
        }
    }
    private DiscordHttp() {}
}
