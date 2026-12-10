package app.morphe.extension.syncforreddit.http.instagram;

/**
 * Offline regression checks for turning a Kittygram error page into something a reader can act on.
 *
 * <p>The pages below are the shapes a running instance actually answers with, captured from one
 * — the template writes the description paragraph without closing it, and writes the word
 * <i>nil</i> where it has no details to show, both of which sent the first version of this off
 * to the version number at the bottom of the card instead.
 */
public final class InstagramReasonsTest {
    private static int checks;

    /** What a post that is not there answers with, captured from a real instance. */
    private static final String NOT_FOUND = card(
            "Not Found.",
            "The requested content was not found. Your link could be broken, or the item may "
                    + "have been deleted.",
            "The requested content was not found.");

    /** The same card with no details to show, which the template writes as the word `nil`. */
    private static final String NO_DETAILS = card(
            "Page not found.", "Your link may be broken.", "nil");

    /** What the instance answers once Instagram has stopped talking to it. */
    private static final String RATELIMITED = card(
            "This instance has been ratelimited.",
            "Try again in a few minutes.",
            "The server has blocked further requests to Instagram temporarily.");

    public static void main(String[] args) {
        // The words the reader is shown are the card's own, not the card's furniture.
        String busy = InstagramReasons.from(503, RATELIMITED);
        check(busy.contains("ratelimited"), "Lost what the instance said had happened");
        check(busy.contains("Try again in a few minutes"),
                "Lost the description, which the template leaves unclosed");
        check(!busy.contains("v1.3.0"), "Told the reader the instance's version number");

        String missing = InstagramReasons.from(404, NOT_FOUND);
        check(missing.contains("age-restricted"), "Stopped explaining what a 404 usually means");
        check(missing.contains("The requested content was not found"),
                "Lost what the instance itself said");
        check(!missing.contains("v1.3.0"), "Told the reader the instance's version number");

        String bare = InstagramReasons.from(500, NO_DETAILS);
        check(bare.contains("Your link may be broken"), "Lost the description");
        check(!bare.contains("v1.3.0"), "Told the reader the instance's version number");
        check(!bare.toLowerCase().contains("nil"), "Showed the reader a missing value");

        // Nothing to read at all still says something, and never nothing.
        check(InstagramReasons.from(0, null).equals(InstagramReasons.UNREACHABLE),
                "An instance that answered nothing was not reported as unreachable");
        check(InstagramReasons.from(502, "").contains("502"),
                "A page with no card did not fall back to the code");
        check(!InstagramReasons.from(500, card("kittygram", "", "")).isEmpty(),
                "A card holding only the instance's name answered with nothing");

        System.out.println("Passed " + checks + " Instagram reason checks.");
    }

    /**
     * @return The error card as the instance writes it: a closed heading, a description paragraph
     *         that is never closed, the details underneath, a link to another instance, and the
     *         version.
     */
    private static String card(String title, String description, String details) {
        return "<!DOCTYPE html><html><head><title>" + title + " | Kittygram</title></head><body>"
                + "<div class=\"item-card\">\n"
                + "    <h2>" + title + "</h2>\n"
                + "    <p>" + description + "\n"
                + "        <details>\n"
                + "        <summary>More Details</summary>\n"
                + "            <p>" + details + "</p>\n"
                + "            <pre></pre>\n"
                + "        </details>\n"
                + "        <p><a href=\"https://example.invalid/p/x\">Try another random instance</a></p>\n"
                + "    <p>v1.3.0-unstable</p>\n"
                + "</div></body></html>";
    }

    private static void check(boolean passed, String failure) {
        if (!passed) {
            throw new AssertionError(failure);
        }
        checks++;
    }
}
