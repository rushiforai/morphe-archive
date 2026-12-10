package app.morphe.extension.syncforreddit.http.instagram;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turning what an instance said about a failure into something a reader can act on.
 *
 * <p>Kittygram answers a post it cannot fetch with a page rather than with JSON — the `json=true`
 * branch sits after the error check, so an error can never arrive as JSON — and that page
 * carries a sentence saying which of a handful of things went wrong: not found, rate-limited,
 * blocked, a network error, no content, or a route it does not serve. Age-restricted posts
 * arrive as <i>Not Found</i>, since Instagram hides them from anybody not signed in.
 *
 * <p>That sentence is the only thing that distinguishes "your instance is busy, try in a minute"
 * from "nobody can read this without signing in", so it is worth carrying through rather than
 * reducing to a status code.
 */
final class InstagramReasons {
    /**
     * The words the page shows, which the instance writes into a card. Taken from the heading
     * and the paragraph under it, since between them they say both what and why.
     */
    private static final Pattern CARD = Pattern.compile(
            "<h[1-3][^>]*>\\s*([^<]{3,120}?)\\s*</h[1-3]>", Pattern.CASE_INSENSITIVE);

    // The description paragraph is never closed — the template writes `<p><%= description %>`
    // and leaves it to the browser — so the words that matter run up to the next tag rather
    // than to a `</p>`. Measured against a real page: insisting on the closing tag skipped the
    // description and took the debug details underneath it instead, and where those are empty
    // it took the version number and told the reader that.
    private static final Pattern SENTENCE = Pattern.compile(
            "<p[^>]*>\\s*([^<]{10,240}?)\\s*(?:</p>|<|$)", Pattern.CASE_INSENSITIVE);

    /** A version number is the last thing in the card, and says nothing about the failure. */
    private static final Pattern A_VERSION = Pattern.compile("^v?\\d+(\\.\\d+)+\\S*$");

    /** What an instance that is not answering at all looks like from here. */
    static final String UNREACHABLE =
            "Your Kittygram could not be reached. Check the address under Settings → Media, and "
                    + "that the device can reach it on this network.";

    private InstagramReasons() {}

    /**
     * @param code What the instance answered with, or zero where it answered nothing.
     * @param page What it sent, which is a page rather than JSON.
     * @return What to tell the reader, in their own language rather than in HTTP's.
     */
    static String from(int code, @Nullable String page) {
        String heading = firstMatch(CARD, page);
        String sentence = firstMatch(SENTENCE, page);

        // Not found is what an age-restricted post looks like to anybody not signed in, and it
        // is by far the most common reason a post of this kind will not come back — so it says
        // that rather than leaving a reader to wonder whether the address is wrong.
        if (code == 404 && (heading == null || heading.toLowerCase().contains("not found"))) {
            return "Instagram would not give this post to your Kittygram.\n\nThat usually means "
                    + "it is age-restricted, since Instagram hides those from anybody who is not "
                    + "signed in. It can also mean the post has been taken down."
                    + (sentence == null ? "" : "\n\nYour instance said: " + sentence);
        }

        if (heading != null && sentence != null) {
            return heading + "\n\n" + sentence;
        }
        if (sentence != null) {
            return sentence;
        }
        if (heading != null) {
            return heading;
        }
        return code == 0
                ? UNREACHABLE
                : "Your Kittygram answered " + code + " for this post.";
    }

    @Nullable
    private static String firstMatch(Pattern pattern, @Nullable String page) {
        if (page == null || page.isEmpty()) {
            return null;
        }
        Matcher found = pattern.matcher(page);
        while (found.find()) {
            String said = found.group(1).trim();
            // The layout's own furniture rather than anything about this failure.
            if (!said.isEmpty()
                    && !said.equalsIgnoreCase("kittygram")
                    && !said.equalsIgnoreCase("nil")
                    && !A_VERSION.matcher(said).matches()) {
                return said;
            }
        }
        return null;
    }
}
