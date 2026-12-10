package app.morphe.extension.syncforreddit.http.instagram;

/**
 * Offline regression checks for the words of a mirrored caption or comment.
 *
 * <p>Every bug a reader has reported about a mirrored post so far has been in its words rather
 * than in its shape — tags drawn as headings, a sentence's full stop swallowed into the account
 * it followed — and each of those cost a device round to find. They are settled here instead.
 */
public final class InstagramCaptionsTest {
    private static final String FEED = "https://www.instagram.com/";
    private static final String TAG = "https://www.instagram.com/explore/tags/";

    private static int checks;

    public static void main(String[] args) {
        mentions();
        handles();
        tags();
        escaping();
        together();
        System.out.println("Passed " + checks + " Instagram caption checks.");
    }

    private static void mentions() {
        check(("[@natgeo](" + FEED + "natgeo/)").equals(InstagramCaptions.mentioned("@natgeo")),
                "Did not link a plain mention");
        check(InstagramCaptions.mentioned("shot by @kiliiiyuyan today")
                        .contains("[@kiliiiyuyan](" + FEED + "kiliiiyuyan/)"),
                "Did not link a mention inside a sentence");

        // The full stop ending a sentence belongs to the sentence, not to the account.
        check(("streaming on [@DisneyPlus](" + FEED + "DisneyPlus/).")
                        .equals(InstagramCaptions.mentioned("streaming on @DisneyPlus.")),
                "Took the sentence's full stop into the link");
        check(InstagramCaptions.mentioned("ask @a.b.c, really").contains("@a.b.c](" + FEED + "a.b.c/)"),
                "Lost the periods inside a username");
        check(InstagramCaptions.mentioned("@one..two").contains("[@one](" + FEED + "one/)"),
                "Read two periods running as one username");

        // An e-mail address is not a mention, and neither is a stray @.
        check("write to someone@example.com"
                        .equals(InstagramCaptions.mentioned("write to someone@example.com")),
                "Linked part of an e-mail address");
        check("@ nobody".equals(InstagramCaptions.mentioned("@ nobody")),
                "Linked a bare @");
        check("@x".equals(InstagramCaptions.mentioned("@x")),
                "Linked a single character as a username");

        // Thirty characters is a username; thirty-one is words.
        String longest = repeat('a', 30);
        check(InstagramCaptions.mentioned("@" + longest).contains("](" + FEED + longest + "/)"),
                "Refused the longest username there can be");
        String beyond = repeat('a', 31);
        check(("@" + beyond).equals(InstagramCaptions.mentioned("@" + beyond)),
                "Linked something too long to be a username");
    }

    /**
     * The rule an address is checked against as well as a caption, which is the whole reason it
     * is written down once.
     */
    private static void handles() {
        for (String ok : new String[]{"nasa", "majorly.mc", "a.b.c", "a_1", "A", repeat('a', 30)}) {
            check(InstagramCaptions.isHandle(ok), "Refused a real username: " + ok);
        }
        for (String not : new String[]{
                "", ".nasa", "nasa.", "a..b", "na sa", "na-sa", repeat('a', 31),
        }) {
            check(!InstagramCaptions.isHandle(not), "Took something else for a username: " + not);
        }
        check(!InstagramCaptions.isHandle(null), "Took nothing for a username");
    }

    private static void tags() {
        check(("[#orangecat](" + TAG + "orangecat/)")
                        .equals(InstagramCaptions.hashtagged("#orangecat")),
                "Did not link a plain tag");
        // A tag holds letters, digits, and underscores. Anything else ends it.
        check(("[#cats](" + TAG + "cats/).")
                        .equals(InstagramCaptions.hashtagged("#cats.")),
                "Took a full stop into a tag");
        check(InstagramCaptions.hashtagged("#a_1 #b2").contains("[#a_1](" + TAG + "a_1/)"),
                "Lost an underscore or a digit from a tag");
        check(!InstagramCaptions.hashtagged("see https://x.invalid/a#top").contains("[#top]"),
                "Linked the fragment of a URL as a tag");
        check("# ".equals(InstagramCaptions.hashtagged("# ")), "Linked a bare #");
    }

    private static void escaping() {
        check("&amp;lt;".equals(InstagramCaptions.escaped("&lt;")),
                "Escaped the ampersand last, so the entity was put back wrongly");
        check("3 &lt; 4 &gt; 2".equals(InstagramCaptions.escaped("3 < 4 > 2")),
                "Left an angle bracket for the parse to swallow");
    }

    private static void together() {
        // What a real caption looks like going through the whole of it.
        String read = InstagramCaptions.readable(
                "#ARealBugsLife is now streaming on @DisneyPlus. <3 & more");
        check(read.startsWith("[#ARealBugsLife](" + TAG + "ARealBugsLife/)"),
                "A tag opening a caption was not linked, so the line reads as a heading");
        check(read.contains("[@DisneyPlus](" + FEED + "DisneyPlus/)."),
                "The mention or its full stop came out wrong");
        check(read.contains("&lt;3 &amp; more"), "The caption was not escaped");
        check(!read.contains("#ARealBugsLife is"), "The tag was left as plain words");
    }

    private static String repeat(char letter, int times) {
        StringBuilder written = new StringBuilder(times);
        for (int at = 0; at < times; at++) {
            written.append(letter);
        }
        return written.toString();
    }

    private static void check(boolean passed, String failure) {
        if (!passed) {
            throw new AssertionError(failure);
        }
        checks++;
    }
}
