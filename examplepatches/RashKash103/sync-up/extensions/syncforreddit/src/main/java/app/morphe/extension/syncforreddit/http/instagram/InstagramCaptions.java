package app.morphe.extension.syncforreddit.http.instagram;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What a caption or a comment has to be put through before Sync is handed it.
 *
 * <p>Kept apart from the thread building so it can be checked without a device or a running
 * instance: every bug found here so far has been in the words rather than in the shape, and a
 * caption is the one part of a mirrored post a reader reads closely.
 */
final class InstagramCaptions {
    /**
     * Where a mention points, which is Instagram's own address for the account.
     *
     * <p><b>Not a feed of ours, which was tried.</b> Sync writes the domain of a link beside it,
     * so a mention pointed at `reddit.com` was drawn as `@name (reddit.com)` — which is both
     * ugly and a lie about where the account is. Pointed at Instagram it reads
     * `(instagram.com)`, and following one still stays in the app, because an Instagram profile
     * address is turned into a feed of ours on the way in.
     */
    private static final String A_FEED = "https://www.instagram.com/";

    /** Where a tag can be read, which is Instagram's own: an instance serves no such page. */
    private static final String A_TAG = "https://www.instagram.com/explore/tags/";

    /**
     * A hashtag, anywhere in a caption or a comment.
     *
     * <p>What comes before it decides, so that the `#` of a URL's fragment is left alone — one
     * always follows a word character, where a tag never does. Instagram allows letters, digits
     * and underscores in a tag and nothing else, so a tag ending a sentence keeps its full stop
     * outside the link.
     */
    private static final Pattern HASHTAG =
            Pattern.compile("(^|[^\\w])#([\\p{L}\\p{N}_]+)", Pattern.MULTILINE);

    /**
     * A mention, written the way Instagram allows a username to be written.
     *
     * <p>Letters, digits, underscores, and periods, but <b>never ending in a period and never
     * two periods running</b> — which is what Instagram itself refuses. Taking the characters
     * alone swallowed the full stop after a sentence: a caption reading `streaming on
     * @DisneyPlus.` drew the period inside the link and pointed it at an account that cannot
     * exist.
     *
     * <p>What comes before decides as well, so that an e-mail address is left alone: Instagram's
     * own mentions never follow a letter, a digit, or a period.
     */
    private static final Pattern MENTION = Pattern.compile(
            "(^|[^A-Za-z0-9._])@([A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)*)");

    /** The longest a username can be. Anything longer is not one, so it is left as words. */
    private static final int A_LONG_HANDLE = 30;

    /** The shortest run of characters worth reading as a mention rather than as a stray @. */
    private static final int A_SHORT_HANDLE = 2;

    /**
     * The whole of a username and nothing else, which is what {@link #MENTION} matches inside a
     * caption — the same rule, so that a handle this bundle makes a link of is a handle it will
     * also open.
     */
    private static final Pattern A_HANDLE =
            Pattern.compile("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)*");

    private InstagramCaptions() {}

    /**
     * @return Whether this is a username Instagram would allow: letters, digits, underscores,
     *         and periods, up to thirty characters, never ending in a period and never two
     *         periods running.
     *
     *         <p>Asked wherever an account is read out of an address as well as out of a
     *         caption. <b>Tapping `@majorly.mc` opened a browser while `@paramountplus` opened
     *         in the app</b>, because the address was being checked against Instagram's
     *         alphabet for a post *shortcode* — letters, digits, `-` and `_` — which has no
     *         period in it. A username does. Note the hyphen goes the other way: a shortcode
     *         may hold one and a username may not.
     */
    static boolean isHandle(String name) {
        return name != null
                && !name.isEmpty()
                && name.length() <= A_LONG_HANDLE
                && A_HANDLE.matcher(name).matches();
    }

    /**
     * @return The words as Sync should be handed them: escaped as Reddit would have escaped
     *         them, then with every mention and every tag made into a link.
     */
    static String readable(String text) {
        return hashtagged(mentioned(escaped(text)));
    }

    /**
     * @return The text as Reddit would have sent it.
     *
     *         <p>No request Sync makes carries `raw_json=1`, so every string in every answer it
     *         has ever read arrives with its entities escaped, and the renderer undoes that on
     *         the way to HTML. A caption handed over raw therefore has any `&lt;` in it taken as
     *         the start of a tag, and the SAX parse swallows what follows. The ampersand goes
     *         first, or what the others put back is escaped twice.
     */
    static String escaped(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    /**
     * @return The text with every {@code @name} in it made into a link.
     *
     *         <p>Written as markdown, because that is what Sync renders a body from.
     */
    static String mentioned(String text) {
        Matcher found = MENTION.matcher(text);
        StringBuffer written = new StringBuffer(text.length());
        while (found.find()) {
            String handle = found.group(2);
            if (handle.length() < A_SHORT_HANDLE || handle.length() > A_LONG_HANDLE) {
                // Not a username, so it stays as the words it was written as.
                found.appendReplacement(written, Matcher.quoteReplacement(found.group()));
                continue;
            }
            found.appendReplacement(written, Matcher.quoteReplacement(
                    found.group(1) + "[@" + handle + "](" + A_FEED + handle + "/)"));
        }
        found.appendTail(written);
        return written.toString();
    }

    /**
     * @return The text with every {@code #tag} in it made into a link.
     *
     *         <p><b>A caption's tags were drawn as headings.</b> Sync renders a body from
     *         markdown, where a line beginning with `#` is a heading — and a caption's tags
     *         almost always sit on a line of their own, so `#orangecat #blackcat #9gag` came
     *         out at heading size. Writing each as a link puts a `[` in front of the line, so
     *         nothing reads as a heading and the words keep the size of the body around them.
     *
     *         <p><b>Pointed at Instagram rather than at the instance, because Kittygram serves
     *         no such page.</b> Measured against a running one: `/explore/tags/&lt;tag&gt;`,
     *         `/tags/&lt;tag&gt;`, `/t/&lt;tag&gt;` and `/hashtag/&lt;tag&gt;` all answer 404.
     *         So a tag leaves the app, which is what a mention of an account the instance cannot
     *         answer does too — and it keeps the reader's own address out of a body that may be
     *         copied.
     */
    static String hashtagged(String text) {
        Matcher found = HASHTAG.matcher(text);
        StringBuffer written = new StringBuffer(text.length());
        while (found.find()) {
            String tag = found.group(2);
            found.appendReplacement(written, Matcher.quoteReplacement(
                    found.group(1) + "[#" + tag + "](" + A_TAG + tag + "/)"));
        }
        found.appendTail(written);
        return written.toString();
    }
}
