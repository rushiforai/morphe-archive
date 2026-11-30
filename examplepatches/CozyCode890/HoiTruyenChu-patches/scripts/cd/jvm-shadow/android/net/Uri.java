package android.net;

import java.nio.charset.StandardCharsets;

/** JVM test double of android.net.Uri: only what the extension's plain-Java code calls. */
public final class Uri {
    private final String path;

    private Uri(String path) {
        this.path = path;
    }

    /** Like Android's Uri.encode: keeps letters, digits and "_-!.~'()*", %-encodes the rest as UTF-8. */
    public static String encode(String s) {
        if (s == null) return null;
        StringBuilder out = new StringBuilder();
        for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xff;
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || "_-!.~'()*".indexOf(c) >= 0) {
                out.append((char) c);
            } else {
                out.append('%').append(String.format("%02X", c));
            }
        }
        return out.toString();
    }

    public static Uri parse(String s) {
        try {
            return new Uri(new java.net.URI(s).getPath());
        } catch (Exception e) {
            return new Uri(s);
        }
    }

    public String getPath() {
        return path;
    }
}
