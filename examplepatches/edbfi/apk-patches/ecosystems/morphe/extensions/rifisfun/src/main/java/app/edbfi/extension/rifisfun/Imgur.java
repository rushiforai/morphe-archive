// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.runtime.rifisfun.imgur.ImgurLoader;
import java.io.InputStream;

/** rif's Imgur albums and album thumbnails, from Imgur's own API: what FixImgurPatch.kt's hooks call. */
public final class Imgur {
    private Imgur() {}

    /** The patch's "Imgur client ID" option. */
    public static String clientId() {
        return "";
    }

    /** Called by the album viewer in place of its request to the proxy URL it built: {@link ImgurLoader#album}. */
    public static InputStream album(Uri proxyUrl) {
        return ImgurLoader.album(String.valueOf(proxyUrl), clientId());
    }

    /** Called by the album viewer when its parser rejects the album: {@link ImgurLoader#parseFailed}. */
    public static void parseFailed(Throwable error) {
        ImgurLoader.parseFailed(error);
    }

    /** Called by the album thumbnail loader in place of its request to the proxy: {@link ImgurLoader#cover}. */
    public static String cover(Uri link) {
        return ImgurLoader.cover(String.valueOf(link), clientId());
    }
}
