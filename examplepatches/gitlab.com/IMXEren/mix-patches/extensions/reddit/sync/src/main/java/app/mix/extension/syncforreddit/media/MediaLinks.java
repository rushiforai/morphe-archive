/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media;

import android.net.Uri;

import app.mix.extension.syncforreddit.media.providers.ImgurMedia;

import java.util.Locale;

public final class MediaLinks {
    private MediaLinks() {
    }

    /** A host's stand-in picture for a removed file, which is not the file. */
    public static boolean isRemovalNotice(String url, String etag) {
        return url != null && ImgurMedia.isRemovalNotice(Uri.parse(url).getHost(), etag);
    }

    /** An https link whose path, not its query, names an image file. */
    public static boolean isImage(String url) {
        if (url == null) return false;
        Uri image = Uri.parse(url);
        String path = image.getPath();
        if (!"https".equals(image.getScheme()) || image.getHost() == null || image.getHost().isEmpty()
                || path == null) return false;
        path = path.toLowerCase(Locale.ROOT);
        return path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png")
                || path.endsWith(".gif") || path.endsWith(".webp");
    }

    /**
     * A resized or converted Reddit preview of an uploaded image or GIF, as the original upload:
     * same id and extension on i.redd.it. Newer preview names put a title slug before the id,
     * ending in "-v0-". Anything else is returned unchanged.
     */
    public static String original(String url) {
        if (!isImage(url)) return url;
        Uri image = Uri.parse(url);
        if (!"preview.redd.it".equals(image.getHost()) || image.getPathSegments().size() != 1) return url;
        String name = image.getPathSegments().get(0);
        int slug = name.lastIndexOf("-v0-");
        return "https://i.redd.it/" + (slug >= 0 ? name.substring(slug + "-v0-".length()) : name);
    }

    /**
     * The link Sync's own image-link check is given. That check reads the whole link, query
     * included, and has no WebP, so an image link is shown to it without its query and with WebP
     * as PNG. The link Sync opens is unchanged.
     */
    public static String forImageCheck(String url) {
        if (!isImage(url)) return url;
        Uri image = Uri.parse(url);
        String path = image.getEncodedPath();
        if (path.toLowerCase(Locale.ROOT).endsWith(".webp"))
            path = path.substring(0, path.length() - ".webp".length()) + ".png";
        return image.getScheme() + "://" + image.getEncodedAuthority() + path;
    }
}
