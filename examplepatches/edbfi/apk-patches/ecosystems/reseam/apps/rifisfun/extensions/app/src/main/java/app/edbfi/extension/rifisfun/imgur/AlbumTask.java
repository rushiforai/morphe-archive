// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun.imgur;

import app.edbfi.runtime.rifisfun.imgur.ImgurLoader;
import app.reseam.runtime.Export;
import java.io.InputStream;

/** rif's Imgur albums and album thumbnails, from Imgur's own API: what FixImgurPatch.kt's hooks call. */
public final class AlbumTask {
    private AlbumTask() {}

    /**
     * Called by the album task on its background thread, in place of its request, with the proxy URL it built. Returns
     * the album as the task's parser reads it, or null for a failed load, which the viewer reports.
     */
    @Export
    public static Object load(Object task, String proxyUrl, String clientId) {
        return parse(task, ImgurLoader.album(proxyUrl, clientId));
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
    public static String cover(Object link, String clientId) {
        return ImgurLoader.cover(String.valueOf(link), clientId);
    }
}
