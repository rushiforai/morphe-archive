package app.morphe.extension.syncforreddit.http.posts;

/**
 * Offline regression checks for taking the backslash off a bracket inside a superscript.
 *
 * <p>What goes back to Sync is markdown, and markdown is unforgiving: letting a bracket out in
 * the wrong place ends a link's words early, and leaving one escaped leaves the citation drawn
 * as `\2])`. The shapes below are what a device was measured against, so the rule can be read
 * here rather than rediscovered there.
 */
public final class SuperscriptBracketsTest {
    private static int checks;

    public static void main(String[] args) {
        theCitationShape();
        everythingElseIsLeftAlone();
        theSuperscriptEndsWhereSyncEndsIt();
        nothingIsChangedTwice();

        System.out.println("Passed " + checks + " superscript checks.");
    }

    private static void theCitationShape() {
        // The shape Wikipedia's citations arrive in, with and without the link around them.
        becomes("^(\\[2\\])", "^([2])");
        becomes("[^(\\[2\\])](https://en.wikipedia.org/wiki/X#cite_note-2)",
                "[^([2])](https://en.wikipedia.org/wiki/X#cite_note-2)");
        becomes("[^(\\[note 2\\])](https://example.com/n)",
                "[^([note 2])](https://example.com/n)");

        // Several in one sentence, which is what an article's worth of citations looks like.
        becomes("in the 14th century.[^(\\[3\\])](https://example.com/3)"
                        + "[^(\\[4\\])](https://example.com/4)",
                "in the 14th century.[^([3])](https://example.com/3)"
                        + "[^([4])](https://example.com/4)");
    }

    private static void everythingElseIsLeftAlone() {
        // An escape outside a superscript is read correctly by Sync, so it stays as written.
        unchanged("\\[2\\] and [\\[2\\]](https://example.com/b)");

        // **Only brackets.** Letting an asterisk out would ask for emphasis where the reader
        // asked for an asterisk, which changes what the words say.
        unchanged("^(\\*2\\*)");
        unchanged("^(a \\_b\\_ c)");

        // An escaped parenthesis is what keeps a superscript open past one, so it must stay.
        unchanged("^(a \\(b\\) c)");

        // An escaped backslash is stepped over whole: the bracket after one was never escaped.
        unchanged("^(2\\\\)");
        becomes("^(\\\\\\[2\\])", "^(\\\\[2])");

        // Nothing that is not a superscript is touched, however many brackets it carries.
        unchanged("[a \\] b](https://example.com/x)");
        unchanged("a caret ^ on its own and \\[brackets\\] besides");
        unchanged("");
    }

    private static void theSuperscriptEndsWhereSyncEndsIt() {
        // Past the closing parenthesis is ordinary words, which Sync reads correctly escaped.
        becomes("^(\\[2\\]) and then \\[3\\]", "^([2]) and then \\[3\\]");

        // A superscript does not run past its own line; reading on would take the rest of the
        // post into one and unescape brackets the reader wrote plainly.
        unchanged("^(\\[2\\]\nand \\[3\\]");

        // Nothing closes it, so there is no superscript and nothing to correct.
        unchanged("^(\\[2\\]");

        // Two of them, with words between that are left as written.
        becomes("^(\\[2\\]) \\[x\\] ^(\\[3\\])", "^([2]) \\[x\\] ^([3])");
    }

    private static void nothingIsChangedTwice() {
        for (String post : new String[]{
                "^(\\[2\\])",
                "[^(\\[2\\])](https://example.com/a)",
                "^(a \\(b\\) c)",
                "plain words",
        }) {
            String once = SuperscriptBracketsPatch.write(post);
            String twice = SuperscriptBracketsPatch.write(once);
            check(once.equals(twice), "Writing " + post + " twice gave " + twice);
        }
    }

    private static void unchanged(String post) {
        becomes(post, post);
    }

    private static void becomes(String post, String expected) {
        String written = SuperscriptBracketsPatch.write(post);
        check(written.equals(expected), "Wrote " + post + " as " + written
                + " rather than " + expected);
    }

    private static void check(boolean passed, String saying) {
        checks++;
        if (!passed) {
            throw new AssertionError(saying);
        }
    }
}
