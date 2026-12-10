package app.morphe.extension.syncforreddit.http.posts;

/**
 * Offline regression checks for which addresses in a post's words are written as links.
 *
 * <p><b>The cost of getting this wrong is not an error but a post that will not read.</b> What
 * goes back to Sync is markdown, and markdown it cannot parse is drawn as the broken characters
 * it is: a Wikipedia citation came out as `,\2]))` on a device because its address was wrapped a
 * second time inside the link it was already part of. There is nothing to catch that at patch
 * time and nothing in the log, so the shapes a real post carries are pinned here instead.
 */
public final class TappableLinksTest {
    private static int checks;

    public static void main(String[] args) {
        aLinkIsLeftAlone();
        anAddressIsWritten();
        nothingIsWrappedTwice();

        System.out.println("Passed " + checks + " tappable link checks.");
    }

    private static void aLinkIsLeftAlone() {
        unchanged("[peer reviewers](https://en.wikipedia.org/wiki/Scholarly_peer_review)");
        unchanged("[](https://example.com/empty)");

        // **Wikipedia's citations, which is the shape that broke.** The words are a Reddit
        // superscript holding an escaped `[2]`, so a run that stops at the first `]` stops
        // inside them. Measured on r/wikipedia, where the address was wrapped a second time.
        unchanged("[^(\\[2\\])](https://en.wikipedia.org/wiki/Tai%27s_model#cite_note-felton-2)");
        unchanged("the [trapezoidal rule](https://en.wikipedia.org/wiki/Trapezoidal_rule),"
                + "[^(\\[2\\])](https://en.wikipedia.org/wiki/Tai%27s_model#cite_note-felton-2)"
                + " a basic method");

        // An escaped bracket in the words with no superscript around it is the same question
        // asked without the thing that drew attention to it.
        unchanged("[a \\] b](https://example.com/x)");
        unchanged("[a \\[b\\] c](https://example.com/x)");

        // **A bracket that was never escaped sits in a link's words just as happily**, and
        // `Fix a superscript holding brackets` hands this one over: it takes the backslash off
        // a citation's brackets, which is the shape Sync draws correctly. Reading the words as
        // "anything but a bracket" wrapped the address a second time here too.
        unchanged("[^([2])](https://en.wikipedia.org/wiki/X#cite_note-2)");
        unchanged("[[2]](https://example.com/x)");
        unchanged("the [trapezoidal rule](https://example.com/t),"
                + "[^([2])](https://example.com/2) a basic method");
    }

    private static void anAddressIsWritten() {
        becomes("see https://example.com/x",
                "see [https://example.com/x](https://example.com/x)");
        // An address inside brackets of the reader's own is still an address, and was before.
        becomes("(https://example.com/x)",
                "([https://example.com/x](https://example.com/x))");
        becomes("http://example.com", "[http://example.com](http://example.com)");

        // Not an address at all, and nothing should be made of it.
        unchanged("about en.wikipedia.org and such");
        unchanged("mail to someone@example.com");
    }

    private static void nothingIsWrappedTwice() {
        // Writing over what was already written is the failure this exists to prevent, so the
        // answer has to be stable: writing it twice says what writing it once said.
        for (String post : new String[]{
                "see https://example.com/x",
                "[^(\\[2\\])](https://en.wikipedia.org/wiki/X#cite_note-2)",
                "[a](https://example.com/a) and https://example.com/b",
        }) {
            String once = TappableLinksPatch.write(post);
            String twice = TappableLinksPatch.write(once);
            check(once.equals(twice), "Writing " + post + " twice gave " + twice);
            check(!once.contains("]([http"), "Wrapped an address inside a link: " + once);
        }
    }

    private static void unchanged(String post) {
        becomes(post, post);
    }

    private static void becomes(String post, String expected) {
        String written = TappableLinksPatch.write(post);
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
