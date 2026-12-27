package android.net;

import android.os.Parcelable;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Uri implements Parcelable {
    private final String value;

    private Uri(String value) {
        this.value = value != null ? value : "";
    }

    public static Uri parse(String value) {
        return new Uri(value);
    }

    public String getScheme() {
        int idx = value.indexOf("://");
        return idx > 0 ? value.substring(0, idx) : null;
    }

    public String getAuthority() {
        try {
            return URI.create(value).getRawAuthority();
        } catch (Throwable t) {
            return null;
        }
    }

    public List<String> getPathSegments() {
        try {
            String path = URI.create(value).getRawPath();
            if (path == null || path.isEmpty() || "/".equals(path)) return Collections.emptyList();
            String[] parts = path.split("/");
            List<String> out = new ArrayList<>();
            for (String p : parts) {
                if (!p.isEmpty()) out.add(java.net.URLDecoder.decode(p, java.nio.charset.StandardCharsets.UTF_8.name()));
            }
            return out;
        } catch (Throwable t) {
            return Collections.emptyList();
        }
    }

    public static final class Builder {
        private String scheme = "";
        private String authority = "";
        private final List<String> segments = new ArrayList<>();

        public Builder scheme(String s) { this.scheme = s != null ? s : ""; return this; }
        public Builder authority(String a) { this.authority = a != null ? a : ""; return this; }
        public Builder appendPath(String seg) { if (seg != null) segments.add(seg); return this; }
        public Uri build() {
            StringBuilder sb = new StringBuilder();
            if (!scheme.isEmpty()) sb.append(scheme).append("://");
            sb.append(authority);
            for (String s : segments) sb.append('/').append(s);
            return new Uri(sb.toString());
        }
    }

    @Override public boolean equals(Object o) { return o instanceof Uri && Objects.equals(value, ((Uri) o).value); }
    @Override public int hashCode() { return Objects.hashCode(value); }
    @Override public String toString() { return value; }
}
