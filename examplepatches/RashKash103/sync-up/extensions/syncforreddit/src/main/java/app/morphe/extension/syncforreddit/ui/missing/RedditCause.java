package app.morphe.extension.syncforreddit.ui.missing;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;

/**
 * Pictures on {@code i.redd.it} and videos on {@code v.redd.it}.
 *
 * <p>A deleted picture answers 404 with a small placeholder PNG, and Sync says "Glide failed to
 * grab this image". A video whose media Reddit pulled answers 403 with the thirteen bytes
 * {@code Access denied} for its manifest and its playlist alike, and Sync says "Could not load
 * video". A video that merely has no HLS playlist answers S3's own longer XML refusal for the
 * playlist alone, which is a different thing, so only Reddit's own words count.
 */
final class RedditCause implements Cause {
    @Override
    public boolean claims(Uri uri) {
        String host = uri.getHost();
        return "i.redd.it".equals(host) || "v.redd.it".equals(host);
    }

    @Nullable
    @Override
    public String key(Uri uri) {
        String id = idOf(uri);
        return id == null ? null : "reddit:" + id;
    }

    @Nullable
    private static String idOf(Uri uri) {
        List<String> segments = uri.getPathSegments();
        if (segments.isEmpty()) {
            return null;
        }
        String first = segments.get(0);
        int dot = first.indexOf('.');
        String id = dot > 0 ? first.substring(0, dot) : first;
        return id.isEmpty() ? null : id;
    }

    @Nullable
    @Override
    public String find(Uri uri) throws IOException {
        String id = idOf(uri);
        if (id == null) {
            return null;
        }
        if ("v.redd.it".equals(uri.getHost())) {
            Asking.Answer answer = Asking.get("https://v.redd.it/" + id + "/DASHPlaylist.mpd", null);
            if (answer.code == HttpURLConnection.HTTP_FORBIDDEN
                    && answer.body.trim().equals("Access denied")) {
                return "Removed from Reddit";
            }
            if (answer.code == HttpURLConnection.HTTP_NOT_FOUND) {
                return "Deleted from Reddit";
            }
            return null;
        }
        Asking.Answer answer = Asking.get(uri.toString(), null);
        return answer.code == HttpURLConnection.HTTP_NOT_FOUND ? "Deleted from Reddit" : null;
    }
}
