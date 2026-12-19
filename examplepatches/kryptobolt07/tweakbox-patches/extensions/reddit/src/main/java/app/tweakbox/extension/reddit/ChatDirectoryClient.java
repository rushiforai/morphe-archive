package app.tweakbox.extension.reddit;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.net.URLEncoder;
import javax.net.ssl.HttpsURLConnection;

/** Only read room metadata, account pins and history from the fixed Reddit homeserver. */
final class ChatDirectoryClient {
    private ChatDirectoryClient() {}

    private static final String API = "https://matrix.redditspace.com/_matrix/client/";
    static final class Failure extends IOException {
        final int code;
        final long delayMs;
        Failure(int code, int seconds) {
            this.code = code;
            delayMs = Math.max(60L, seconds) * 1000L;
        }
    }

    /** No answer from Reddit, or one that could not be read. Not a statement about any room. */
    static final class Unreachable extends IOException {}

    static JSONObject pins(Object session, String me) throws IOException, JSONException {
        return get(session, "v3/user/" + encode(me) + "/account_data/com.reddit.pinned_rooms");
    }

    static JSONObject events(Object session, String room, String parameters) throws IOException, JSONException {
        return get(session, "v3/rooms/" + encode(room) + "/events?" + parameters);
    }

    /** The same route Reddit's own member loader uses. Former members are included. */
    static JSONObject members(Object session, String room) throws IOException, JSONException {
        return get(session, "r0/rooms/" + encode(room) + "/members");
    }

    static String encode(String value) throws IOException {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }

    static JSONObject read(Object session, String cursor) throws IOException, JSONException {
        return get(session, "v3/rooms?page_size=200&include=timeline,state"
                + (cursor == null ? "" : "&next_batch=" + encode(cursor)));
    }

    private static JSONObject get(Object session, String path) throws IOException, JSONException {
        if (Thread.currentThread().isInterrupted()) throw new IOException();
        URL url = new URL(API + path);
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(15000);
            String token = access(session);
            if (token == null || token.isEmpty()) throw new IOException();
            connection.setRequestProperty("Authorization", "Bearer " + token);
            final int code = connection.getResponseCode();
            if (code != 200) throw new Failure(code, connection.getHeaderFieldInt("Retry-After", 60));
            try (Reader reader = new InputStreamReader(connection.getInputStream(), "UTF-8")) {
                char[] buffer = new char[8192];
                StringBuilder json = new StringBuilder();
                int n;
                while ((n = reader.read(buffer)) != -1) {
                    if (Thread.currentThread().isInterrupted() || json.length() + n > 16777216) throw new IOException();
                    json.append(buffer, 0, n);
                }
                return new JSONObject(json.toString());
            }
        } catch (Failure refused) {
            throw refused;
        } catch (IOException failure) {
            throw new Unreachable();
        } finally {
            connection.disconnect();
        }
    }

    private static String access(Object session) { throw new IllegalStateException(); }
}
