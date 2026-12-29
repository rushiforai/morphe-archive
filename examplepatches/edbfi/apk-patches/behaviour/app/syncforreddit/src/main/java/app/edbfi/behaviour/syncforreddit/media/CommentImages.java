// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.media;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/**
 * Sync draws an image uploaded to Reddit at full width where its link, {@code https://preview.redd.it/<id>.<type>?width=…},
 * ends in {@code &height=…}, which it cuts off before it loads the image. It adds that to the links of text posts, but
 * not of comments. This does, from the sizes in the comment's JSON, only while Sync draws: until then the size stands
 * beside the link, in an attribute of the comment's HTML that Sync ignores. The comment's text, which Sync quotes,
 * edits, copies and shares, never holds it, nor does a link Sync doesn't draw, which Reddit would refuse with it.
 */
public final class CommentImages {
    /** Sync leaves an image as a link if a side has this many pixels. */
    private static final int SYNC_LIMIT = 2000;
    /**
     * How many times its short side an image's long side may be. Sync scales the short side to the screen's width as it
     * decodes an image, small ones up too, so the shape alone says how much memory it takes: this much is 14 MB on a
     * screen 1080 pixels wide. Sync itself draws nothing five times as wide as high.
     */
    private static final int LONGEST = 3;

    // Only a bare link: Sync shows the image in place of the link's text, so a label would be lost.
    private static final Pattern UPLOAD = Pattern.compile("(<a href=\"(https://preview\\.redd\\.it/([\\w-]+)\\.[^\"#?]*\\?[^\"#]*)\")>\\2</a>");
    // Sync's comment search looks through this HTML too, so the attribute's name is none a user would search for.
    private static final String SIZE = " edbfi=\"";
    private static final Pattern SIZED = Pattern.compile("\"" + SIZE + "(\\d+)x(\\d+)\"");
    /** The link's parameter for the width to draw at: its {@code width} is part of what Reddit signed. */
    public static final String DRAWN_WIDTH = "edbfi_width";

    private CommentImages() {}

    /** The comment's HTML with the size to draw each uploaded image at beside its link. */
    public static String addSizes(JSONObject comment, String html) {
        JSONObject media = comment == null ? null : comment.optJSONObject("media_metadata");
        if (media == null || html == null) return html;
        Matcher uploads = UPLOAD.matcher(html);
        StringBuffer sized = new StringBuffer();
        while (uploads.find()) {
            String link = uploads.group(2);
            boolean leave = link.contains("height") || link.contains(DRAWN_WIDTH) || inTable(html, uploads.start());
            String size = leave ? null : size(media.optJSONObject(uploads.group(3)));
            String anchor = size == null ? uploads.group() : uploads.group(1) + SIZE + size + "\">" + link + "</a>";
            uploads.appendReplacement(sized, Matcher.quoteReplacement(anchor));
        }
        return uploads.appendTail(sized).toString();
    }

    /** Whether this place is in a table, which Sync shows on its own later, with links alone. */
    private static boolean inTable(String html, int place) {
        return html.lastIndexOf("<table", place) > html.lastIndexOf("</table", place);
    }

    /** The size to draw an image at, below Sync's limit, or null if it is better left as a link. */
    private static String size(JSONObject image) {
        if (image == null || !"valid".equals(image.optString("status")) || !"Image".equals(image.optString("e"))) return null;
        JSONObject source = image.optJSONObject("s");
        if (source == null) return null;
        long width = source.optInt("x");
        long height = source.optInt("y");
        long longSide = Math.max(width, height);
        if (width <= 0 || height <= 0 || longSide > LONGEST * Math.min(width, height)) return null;
        if (longSide >= SYNC_LIMIT) {
            width = width * (SYNC_LIMIT - 1) / longSide;
            height = height * (SYNC_LIMIT - 1) / longSide;
        }
        return width + "x" + height;
    }

    /**
     * The HTML for Sync to show: if it {@code draws} images, each size {@link #addSizes} added goes to the end of its
     * link, which Sync cuts off again before it loads the image.
     */
    public static String show(String html, boolean draws) {
        if (!draws || html == null || !html.contains(SIZE)) return html;
        return SIZED.matcher(html).replaceAll("&amp;height=$2&amp;" + DRAWN_WIDTH + "=$1\"");
    }

    /** The width to draw an image at: its link's {@link #DRAWN_WIDTH}, else, as in a text post, its {@code width}. */
    public static String drawnWidth(String drawn, String width) {
        return drawn == null ? width : drawn;
    }
}
