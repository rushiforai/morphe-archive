package android.net;

import java.net.URI;

/** Minimal Uri surface for the plain playback URLs used by the JVM fixtures. */
public final class Uri {
    private final URI uri;

    private Uri(String value) {
        uri = URI.create(value);
    }

    public static Uri parse(String value) { return new Uri(value); }
    public String getHost() { return uri.getHost(); }
    public String getPath() { return uri.getPath(); }
    @Override public String toString() { return uri.toString(); }

    public String getQueryParameter(String key) {
        String query = uri.getRawQuery();
        if (query != null) {
            for (String field : query.split("&")) {
                if (field.startsWith(key + "=")) return field.substring(key.length() + 1);
            }
        }
        return null;
    }
}
