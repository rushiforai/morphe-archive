package app.morphe.extension.syncforreddit.ui.missing;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.Locale;

/**
 * Streamable, whose API says in plain words why a video is gone: "Video has been removed for
 * violating the TOS", or "This video has been disabled due to a claim of copyright
 * infringement". Sync says "Could not load Streamable link".
 */
final class StreamableCause implements Cause {
    @Override
    public boolean claims(Uri uri) {
        String host = uri.getHost();
        return host != null && host.endsWith("streamable.com");
    }

    @Nullable
    @Override
    public String key(Uri uri) {
        String id = Asking.lastSegment(uri);
        return id == null || !id.matches("[A-Za-z0-9]{4,10}") ? null : "streamable:" + id;
    }

    @Nullable
    @Override
    public String find(Uri uri) throws IOException {
        String id = Asking.lastSegment(uri);
        if (id == null) {
            return null;
        }
        Asking.Answer answer = Asking.get("https://api.streamable.com/videos/" + id, null);
        if (answer.code != HttpURLConnection.HTTP_NOT_FOUND) {
            return null;
        }
        String said = answer.body.toLowerCase(Locale.ROOT);
        if (said.contains("copyright")) {
            return "Removed from Streamable after a copyright claim";
        }
        if (said.contains("tos") || said.contains("violat")) {
            return "Removed from Streamable for breaking its rules";
        }
        return "Deleted from Streamable";
    }
}
