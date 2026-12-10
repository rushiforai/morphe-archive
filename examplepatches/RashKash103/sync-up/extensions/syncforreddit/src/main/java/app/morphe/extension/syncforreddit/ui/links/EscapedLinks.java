package app.morphe.extension.syncforreddit.ui.links;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;

/**
 * Takes Reddit's own escaping back out of the addresses in a body.
 *
 * <p>Reddit escapes markdown punctuation in the raw text it hands out, so an address with an
 * underscore in it arrives as
 * <code>…/wiki/San\_Ysidro\_McDonald%27s\_massacre</code>. Sync builds the link from that text
 * as it stands, and the backslashes go into the address as <code>%5C</code> — a link that opens
 * nothing. Measured in the thread it was found in, where the commenter underneath had posted the
 * same address again, by hand, under "old reddit compatible link": that one Sync drew correctly.
 *
 * <p>Only the inside of an address is touched. A backslash anywhere else in a body is Reddit
 * escaping markdown that the reader meant literally — an asterisk, an underscore between words —
 * and taking those out would turn plain text into formatting.
 *
 * @noinspection unused
 */
public final class EscapedLinks {
    /** An address, up to whatever ends it. The backslashes are part of the run, to be taken out. */
    private static final Pattern ADDRESS = Pattern.compile("https?://[^\\s<>\"'()\\[\\]]+");

    /** A backslash in front of punctuation Reddit escapes. */
    private static final Pattern ESCAPED = Pattern.compile("\\\\([._()\\[\\]*~\\-])");

    private EscapedLinks() {}

    /**
     * Called with the raw text of a body before it is turned into what is drawn.
     *
     * @return The same text with the escaping taken out of its addresses, or exactly what was
     *         passed where there is none — which is nearly every body, so that case costs one
     *         scan for a character.
     */
    public static String clean(@Nullable String markdown) {
        if (markdown == null || markdown.indexOf('\\') < 0) {
            return markdown;
        }
        try {
            Matcher found = ADDRESS.matcher(markdown);
            StringBuffer out = new StringBuffer(markdown.length());
            boolean changed = false;
            while (found.find()) {
                String address = found.group();
                String plain = ESCAPED.matcher(address).replaceAll("$1");
                if (!plain.equals(address)) {
                    changed = true;
                }
                found.appendReplacement(out, Matcher.quoteReplacement(plain));
            }
            if (!changed) {
                return markdown;
            }
            found.appendTail(out);
            Logger.printDebug(() -> "links: took Reddit's escaping out of an address");
            return out.toString();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "links: could not clean an address: " + ex);
            return markdown;
        }
    }
}
