package app.morphe.extension.syncforreddit.ui.missing;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.fixes.redgifs.RedgifsTokenManager;

/**
 * RedGifs, and Gfycat links, which Sync sends to RedGifs since Gfycat shut down.
 *
 * <p>The API answers a deleted gif with 410 and the code {@code GifDeleted}, and one it has never
 * had, or no longer has at all, with 404 and {@code GifNotFound}. Sync shows both as "Error
 * connecting to Redgifs", or "Error connecting to Gfycat" from a Gfycat link.
 */
final class RedgifsCause implements Cause {
    @Override
    public boolean claims(Uri uri) {
        String host = uri.getHost();
        return host != null && (host.endsWith("redgifs.com") || host.endsWith("gfycat.com"));
    }

    @Nullable
    @Override
    public String key(Uri uri) {
        String id = idOf(uri);
        return id == null ? null : "redgifs:" + id;
    }

    /** A gif's id is its words run together; a media file adds "-mobile" or "-silent". */
    @Nullable
    static String idOf(Uri uri) {
        String last = Asking.lastSegment(uri);
        if (last == null) {
            return null;
        }
        int end = 0;
        while (end < last.length() && Character.isLetter(last.charAt(end))) {
            end++;
        }
        return end < 3 ? null : last.substring(0, end).toLowerCase(Locale.ROOT);
    }

    @Nullable
    @Override
    public String find(Uri uri) throws IOException {
        String id = idOf(uri);
        if (id == null) {
            return null;
        }
        String agent = System.getProperty("http.agent", "Dalvik/2.1.0");
        Asking.Answer answer = ask(id, agent, false);
        if (answer.code == HttpURLConnection.HTTP_UNAUTHORIZED
                || answer.code == HttpURLConnection.HTTP_FORBIDDEN) {
            // A token is tied to the network it was issued on; one more try with a new one.
            answer = ask(id, agent, true);
        }
        if (answer.code == HttpURLConnection.HTTP_GONE || answer.body.contains("GifDeleted")) {
            return "Deleted from RedGifs";
        }
        if (answer.code == HttpURLConnection.HTTP_NOT_FOUND) {
            String host = uri.getHost();
            return host != null && host.endsWith("gfycat.com")
                    ? "Gfycat shut down, and RedGifs doesn't have this one"
                    : "No longer on RedGifs";
        }
        return null;
    }

    private static Asking.Answer ask(String id, String agent, boolean newToken)
            throws IOException {
        String token;
        try {
            token = RedgifsTokenManager.refreshToken(agent, newToken).getAccessToken();
        } catch (org.json.JSONException ex) {
            throw new IOException(ex);
        }
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("User-Agent", agent);
        return Asking.get(RedgifsTokenManager.REDGIFS_API_HOST + "/v2/gifs/" + id, headers);
    }
}
