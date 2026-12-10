package oto.online;

import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OnlineArtwork {
    private static final Pattern RESIZABLE = Pattern.compile("=w(\\d+)-h(\\d+)((?:-[A-Za-z0-9]+)*)$");
    private static final int COVER_PIXELS = 768;

    private OnlineArtwork() {}

    static String fullSize(URI cover) {
        String host = cover.getHost();
        if (host == null || (!host.endsWith(".googleusercontent.com") && !host.endsWith(".ggpht.com"))) {
            return cover.toString();
        }
        String path = cover.getRawPath();
        if (path == null || cover.getRawQuery() != null || cover.getRawFragment() != null) return cover.toString();
        Matcher size = RESIZABLE.matcher(path);
        if (!size.find() || !size.group(1).equals(size.group(2)) || size.group(1).length() > 5
                || Integer.parseInt(size.group(1)) >= COVER_PIXELS) return cover.toString();
        String image = cover.toASCIIString();
        return image.substring(0, image.lastIndexOf('='))
                + "=w" + COVER_PIXELS + "-h" + COVER_PIXELS + size.group(3);
    }
}
