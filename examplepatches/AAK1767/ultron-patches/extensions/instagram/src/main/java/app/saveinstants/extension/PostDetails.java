/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** What a saved Instant is named after: who sent it, when, and its id. */
final class PostDetails {
    final String mediaId;
    final String username;
    final Date posted;

    private PostDetails(String mediaId, String username, Date posted) {
        this.mediaId = mediaId == null ? "" : mediaId;
        this.username = username == null ? "" : username;
        this.posted = posted;
    }

    static PostDetails of(String mediaId, String username, Date posted) {
        return new PostDetails(mediaId, username, posted);
    }

    /** {@code instant_<username>_<yyyyMMdd-HHmmss>_<id>}, with anything a file name can't hold taken out. */
    String fileStem() {
        StringBuilder name = new StringBuilder("instant");
        if (!username.isEmpty()) name.append('_').append(clean(username));
        if (posted != null) {
            name.append('_').append(new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(posted));
        }
        String base = mediaId.indexOf('_') > 0 ? mediaId.substring(0, mediaId.indexOf('_')) : mediaId;
        if (!base.isEmpty()) name.append('_').append(clean(base));
        return name.toString();
    }

    private static String clean(String text) {
        return text.replaceAll("[^A-Za-z0-9._-]", "");
    }
}