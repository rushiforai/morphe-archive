/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.providers;

import android.net.Uri;

import java.util.regex.Pattern;

public final class GiphyMedia {
    /** A Giphy media key in a comment's text, in any of the forms {@link #rendition} accepts. */
    public static final Pattern KEY = Pattern.compile("giphy(?:\\|[A-Za-z0-9]+){1,4}");

    private GiphyMedia() {
    }

    public static String poster(String source) {
        return rendition(source, "200_s.gif");
    }

    public static String video(String source) {
        return rendition(source, "200w.mp4");
    }


    /**
     * Accepts giphy|id[|downsized] from the markdown and giphy|giphy|id|width|height, the media
     * key plus its size, which Reddit's rendered HTML uses.
     */
    private static String rendition(String source, String filename) {
        if (source == null) return null;
        String[] parts = Uri.decode(source).split("\\|", -1);
        if (parts.length < 2 || !"giphy".equals(parts[0])) return null;
        int at = parts.length > 2 && "giphy".equals(parts[1]) ? 2 : 1;
        if (at >= parts.length || parts[at].isEmpty()) return null;
        int rest = parts.length - at - 1;
        boolean downsized = rest == 1 && "downsized".equals(parts[at + 1]);
        boolean sized = rest == 2 && isNumber(parts[at + 1]) && isNumber(parts[at + 2]);
        if (rest != 0 && !downsized && !sized) return null;
        String id = parts[at];
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (!(c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z'
                    || c >= '0' && c <= '9')) return null;
        }
        return new Uri.Builder().scheme("https").authority("media.giphy.com")
                .appendPath("media").appendPath(id).appendPath(filename).build().toString();
    }

    private static boolean isNumber(String value) {
        if (value.isEmpty()) return false;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') return false;
        }
        return true;
    }
}
