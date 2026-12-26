package app.morphe.extension.syncforreddit.ui.missing;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * One request, its redirects not followed, reading only the start of the answer.
 */
final class Asking {
    private Asking() {}

    private static final int TIMEOUT_MS = 8000;
    private static final int MOST_READ = 2048;

    static final class Answer {
        final int code;
        @Nullable final String location;
        @Nullable final String type;
        final String body;

        Answer(int code, @Nullable String location, @Nullable String type, String body) {
            this.code = code;
            this.location = location;
            this.type = type;
            this.body = body;
        }
    }

    static Answer get(String url, @Nullable Map<String, String> headers) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setUseCaches(false);
            // Only the start of a picture or a video is needed to know it is there.
            connection.setRequestProperty("Range", "bytes=0-1023");
            String agent = System.getProperty("http.agent");
            if (agent != null) {
                connection.setRequestProperty("User-Agent", agent);
            }
            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    connection.setRequestProperty(header.getKey(), header.getValue());
                }
            }
            int code = connection.getResponseCode();
            InputStream stream = code >= 400 ? connection.getErrorStream()
                    : connection.getInputStream();
            return new Answer(code, connection.getHeaderField("Location"),
                    connection.getContentType(), read(stream));
        } finally {
            connection.disconnect();
        }
    }

    private static String read(@Nullable InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        try (InputStream in = stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];
            int n;
            while (out.size() < MOST_READ && (n = in.read(buffer)) > 0) {
                out.write(buffer, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /** The path's last segment without an ending, or {@code null}. */
    @Nullable
    static String lastSegment(android.net.Uri uri) {
        String last = uri.getLastPathSegment();
        if (last == null || last.isEmpty()) {
            return null;
        }
        int dot = last.indexOf('.');
        return dot > 0 ? last.substring(0, dot) : last;
    }
}
