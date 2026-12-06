/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.providers;

import android.net.Uri;

import java.util.regex.Pattern;


public final class GfycatMedia {
    /** A direct video link as found in an archived Gfycat page. */
    public static final Pattern VIDEO_LINK = Pattern.compile(
            "https?://(?:thumbs|giant|fat)\\.gfycat\\.com/[A-Za-z0-9-]+\\.mp4");

    private GfycatMedia() {
    }

    public static boolean matches(String link) {
        Uri uri = Uri.parse(link);
        String host = uri.getHost();
        String scheme = uri.getScheme();
        return ("https".equals(scheme) || "http".equals(scheme)) && host != null
                && (host.equals("gfycat.com") || host.endsWith(".gfycat.com"));
    }

    public static String id(String link) {
        return Uri.parse(link).getLastPathSegment();
    }

}
