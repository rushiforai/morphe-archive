// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.media;

import app.edbfi.behaviour.net.http.WebLinks;
import java.net.URI;
import java.util.Locale;

/** Which links in a comment are shown as the image they link to, and how large. */
public final class ImageLinks {
    private ImageLinks() {}

    /** Images shown in one comment. Its other links stay links, as every image of a row on screen is in memory. */
    public static final int LIMIT = 5;

    /** The height of the box each image is fitted into. */
    public static final int HEIGHT_DP = 200;

    private static final int MAX_WIDTH_DP = 240;

    /** What rif's deepest indent (10 levels of 10 dp) and the margins around a comment take of the screen's width. */
    private static final int MARGINS_DP = 120;

    /**
     * Whether the link is to a still image uploaded to Reddit and shows only its own address, as Reddit writes an upload
     * or a pasted link. A link with words of its own stays, as the image would hide them. The address has to be loaded as
     * it is: preview.redd.it links are signed.
     */
    public static boolean isImage(String link, String label) {
        URI uri = WebLinks.https(link);
        if (uri == null || uri.getRawPath() == null) return false;
        String host = WebLinks.host(uri);
        if (!host.equals("preview.redd.it") && !host.equals("i.redd.it")) return false;
        String path = uri.getRawPath().toLowerCase(Locale.ROOT);
        if (!path.endsWith(".jpg") && !path.endsWith(".jpeg") && !path.endsWith(".png") && !path.endsWith(".webp")) return false;
        URI shown = WebLinks.parse(label);
        return shown != null && WebLinks.host(shown).equals(host) && uri.getRawPath().equals(shown.getRawPath());
    }

    /** The width of the box, which fits the deepest comment on a screen this wide. */
    public static int widthDp(int screenWidthDp) {
        return Math.max(1, Math.min(MAX_WIDTH_DP, screenWidthDp - MARGINS_DP));
    }

    /**
     * What to scale an image by to fit it into a box, all in pixels. A small image grows no larger than one of its pixels
     * to a dp, which is {@code density} pixels.
     */
    public static float scale(int width, int height, int boxWidth, int boxHeight, float density) {
        return Math.min(density, Math.min((float) boxWidth / width, (float) boxHeight / height));
    }
}
