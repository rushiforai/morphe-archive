package app.drbushytop.extension.relay;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Imgur's newer album and gallery links put the post's title before its ID:
 * {@code imgur.com/gallery/gospel-of-supply-side-jesus-bCqRp} instead of
 * {@code imgur.com/gallery/bCqRp}. Relay takes the whole path segment as the ID, and Imgur's API
 * answers 404.
 */
@SuppressWarnings("unused")
public final class ImgurLinks {
    /** A title, a hyphen, then the ID. Imgur IDs are letters and digits only. */
    private static final Pattern TITLED_ID = Pattern.compile(".+-([A-Za-z0-9]{5,10})");

    private ImgurLinks() {
    }

    /** The album ID in a path segment, with any title before it dropped. */
    public static String albumId(String segment) {
        if (segment == null) return null;
        Matcher matcher = TITLED_ID.matcher(segment);
        return matcher.matches() ? matcher.group(1) : segment;
    }
}
