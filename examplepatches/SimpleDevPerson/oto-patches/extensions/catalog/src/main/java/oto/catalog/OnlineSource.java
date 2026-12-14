package oto.catalog;

import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OnlineSource {
    public static final String AUTHORITY_SUFFIX = ".oto.online.audio";
    private static final Pattern AUTHORITY = Pattern.compile("[A-Za-z0-9_.]+");
    private static final Pattern PATH = Pattern.compile("/([A-Za-z0-9_-]{11})\\.m4a");

    private OnlineSource() {}

    public static String videoId(String source) {
        if (source == null || !source.startsWith("content://")) return null;
        try {
            URI uri = URI.create(source);
            String authority = uri.getRawAuthority();
            if (authority == null || !authority.endsWith(AUTHORITY_SUFFIX)
                    || !AUTHORITY.matcher(authority).matches()
                    || uri.getRawQuery() != null || uri.getRawFragment() != null) return null;
            Matcher path = PATH.matcher(uri.getRawPath());
            return path.matches() ? path.group(1) : null;
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }
}
