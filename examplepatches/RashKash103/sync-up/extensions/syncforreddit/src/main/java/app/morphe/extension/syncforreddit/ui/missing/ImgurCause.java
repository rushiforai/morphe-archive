package app.morphe.extension.syncforreddit.ui.missing;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.Locale;

/**
 * Single pictures and videos on Imgur. Albums are left alone for now.
 *
 * <p>A deleted picture redirects to {@code i.imgur.com/removed.png}, and a deleted video
 * redirects to Imgur's front page. Where the undelete patch is in the build, it finds no archived
 * copy first and says so through {@link MissingMedia#note}, which is the fuller answer.
 */
final class ImgurCause implements Cause {
    /** Imgur's size letters, written after an id to ask for a smaller copy. */
    private static final String SIZE_SUFFIXES = "sbtmlh";

    @Override
    public boolean claims(Uri uri) {
        String host = uri.getHost();
        return "i.imgur.com".equals(host) || "imgur.com".equals(host)
                || "m.imgur.com".equals(host);
    }

    @Nullable
    @Override
    public String key(Uri uri) {
        String id = idOf(uri);
        return id == null ? null : "imgur:" + id;
    }

    @Nullable
    private static String idOf(Uri uri) {
        if (uri.getPathSegments().size() != 1) {
            return null; // An album, a gallery, or a page that is not one picture.
        }
        String id = Asking.lastSegment(uri);
        if (id == null || !id.matches("[A-Za-z0-9]{5,8}")) {
            return null;
        }
        // Only a length one over an ordinary id can carry a size letter.
        if ((id.length() == 6 || id.length() == 8)
                && SIZE_SUFFIXES.indexOf(id.charAt(id.length() - 1)) >= 0) {
            id = id.substring(0, id.length() - 1);
        }
        return id;
    }

    @Nullable
    @Override
    public String find(Uri uri) throws IOException {
        String id = idOf(uri);
        if (id == null) {
            return null;
        }
        String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase(Locale.ROOT);
        boolean video = path.endsWith(".gifv") || path.endsWith(".mp4") || path.endsWith(".webm");
        Asking.Answer answer = Asking.get("https://i.imgur.com/" + id + (video ? ".mp4" : ".jpg"),
                null);
        String location = answer.location == null ? "" : answer.location;
        boolean moved = answer.code == 301 || answer.code == 302;
        if (moved && (location.contains("removed.png")
                || location.replaceAll("/+$", "").equals("https://imgur.com"))) {
            return "Deleted from Imgur";
        }
        return null;
    }
}
