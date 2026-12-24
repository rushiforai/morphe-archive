// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.runtime.rifisfun.imgur.ImgurLoader;
import app.reseam.runtime.Export;
import java.io.InputStream;

/** rif's Imgur albums and album thumbnails, from Imgur's own API. */
public final class Imgur {
    private Imgur() {}

    /** The patch's "Imgur client ID" option, put here by the patch. */
    @Export
    private static native String clientId();

    /**
     * Called by the album viewer's {@code task}, an {@link AlbumParser}, on its background thread in place of its
     * request to the proxy URL it built. Returns the album as the task's parser reads it, or null for a failed load,
     * which the viewer reports.
     */
    @Export
    public static Object album(Object task, Uri proxyUrl) {
        return parse(task, ImgurLoader.album(String.valueOf(proxyUrl), clientId()));
    }

    static Object parse(Object task, InputStream album) {
        if (album == null) return null;
        try {
            return ((AlbumParser) task).parseImgurAlbum(album);
        } catch (Exception error) {
            ImgurLoader.parseFailed(error);
            return null;
        }
    }

    /** Called by the album thumbnail loader in place of its request to the proxy: {@link ImgurLoader#cover}. */
    @Export
    public static String cover(Uri link) {
        return ImgurLoader.cover(String.valueOf(link), clientId());
    }
}
