package app.morphe.extension.syncforreddit.ui.interactive;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Tidies the notice Reddit leaves on a post Sync cannot draw.
 *
 * <p>A game or another interactive post is a program — a Developer Platform app, which Reddit
 * runs in a webview of its own client. None of it is in the API: the post carries no media, no
 * data of any kind, and everything the app knows lives on Reddit's servers behind endpoints only
 * their client can reach. There is nothing here to draw and no way to get one.
 *
 * <p>What the API does carry is the <b>text fallback</b>, which is a real feature of the platform
 * — the developer writes it to say how their post should read where it cannot run. So the words
 * already shown are the ones the author chose, and are worth keeping. What is not worth keeping
 * is what Reddit staples underneath them:
 *
 * <pre>
 * This post contains content not supported on old Reddit. Click here to view the full post
 * </pre>
 *
 * <p>That is two lines spent telling a Sync reader about old Reddit, which they are not using.
 * It is replaced by one line saying what the post is and offering the same link, which is left
 * pointing exactly where Reddit pointed it.
 *
 * @noinspection unused
 */
public final class InteractivePosts {
    /** Reddit's own words, which is what makes a post of this kind recognisable. */
    private static final String NOTICE =
            "This post contains content not supported on old Reddit.";

    private InteractivePosts() {}

    /**
     * Called with the body Sync has just built, before it is stored.
     *
     * @return That body with the notice replaced, or exactly what was passed where there is
     *         none — which is every post but these.
     */
    public static String body(@Nullable String html) {
        if (html == null || !html.contains(NOTICE)) {
            return html;
        }
        try {
            int notice = html.indexOf(NOTICE);

            // The paragraph the notice sits in, which is what is being replaced whole.
            int opens = html.lastIndexOf("<p>", notice);
            int closes = html.indexOf("</p>", notice);
            if (opens < 0 || closes < 0) {
                return html;
            }
            closes += "</p>".length();

            String where = linkIn(html.substring(notice, closes));
            if (where == null) {
                // Nothing to open means nothing worth keeping either: the notice on its own
                // says less than the words above it already do.
                Logger.printDebug(() -> "interactive: a notice with no link, taking it out");
                return (html.substring(0, opens) + html.substring(closes)).trim();
            }

            String said = html.substring(0, opens)
                    + "<p><strong>Interactive post</strong> · <a href=\"" + wayOut(where)
                    + "\">Open on Reddit</a></p>"
                    + html.substring(closes);
            Logger.printDebug(() -> "interactive: tidied a post that Sync cannot draw");
            return said;
        } catch (Throwable ex) {
            // The post reading as Reddit wrote it is far better than it not reading at all.
            Logger.printInfo(() -> "interactive: could not tidy the notice: " + ex);
            return html;
        }
    }

    /**
     * @return The same post, written the one way Sync will let out of the app.
     *
     *         <p>The link is the whole point of the line, so it has to open a browser, and
     *         Reddit's own — on {@code sh.reddit.com} — does not: {@code LinkHelper} tests for
     *         {@code reddit.com} by containment and opens anything matching as a post inside
     *         Sync, which reopens the post the reader is already on and reads exactly like a tap
     *         that did nothing. Measured, both here and on a poll before it.
     *
     *         <p>It keeps two escapes and only two: a {@code reddit.com/link/…/video/} address,
     *         and {@code reddit.com/poll/}. The second works for any post at all, not only a
     *         poll — Reddit answers {@code /poll/<id>} with a 301 to {@code /comments/<id>}
     *         whatever the post is, checked against one of these very posts. So the address says
     *         poll and lands on the post, which is ugly and is the only shape that works.
     *
     *         <p><b>Do not tidy this into a permalink.</b> It will look more correct and the
     *         link will stop working.
     */
    private static String wayOut(String redditsOwn) {
        int at = redditsOwn.indexOf("/comments/");
        if (at < 0) {
            return redditsOwn;
        }
        String rest = redditsOwn.substring(at + "/comments/".length());
        int ends = rest.indexOf('/');
        String id = ends < 0 ? rest : rest.substring(0, ends);
        ends = id.indexOf('?');
        if (ends >= 0) {
            id = id.substring(0, ends);
        }
        return id.isEmpty() ? redditsOwn : "https://www.reddit.com/poll/" + id;
    }

    /** @return Where Reddit's own link points, kept exactly as it was given. */
    @Nullable
    private static String linkIn(String paragraph) {
        int at = paragraph.indexOf("<a href=\"");
        if (at < 0) {
            return null;
        }
        at += "<a href=\"".length();
        int shuts = paragraph.indexOf('"', at);
        return shuts < 0 ? null : paragraph.substring(at, shuts);
    }
}
