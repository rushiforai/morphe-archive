package app.morphe.extension.syncforreddit.ui.rich;

import androidx.annotation.Nullable;

/**
 * Something that draws one kind of rich content inside a post or a comment.
 *
 * <p>A drawer is handed the payload its patch wrote into the body and answers with a span, which
 * is then laid over the words the marker enclosed. What the span is decides how it draws: a
 * {@link android.text.style.LineBackgroundSpan} is given the whole width of the line and paints
 * behind the words, which is what a bar wants, while a
 * {@link android.text.style.ReplacementSpan} stands in for the words altogether and draws on the
 * canvas itself, which is what an inline thing of its own shape wants.
 *
 * <p>See {@link RichContent} for how one is registered and how a patch writes a marker.
 */
public interface Drawer {
    /** The name this drawer is written into a body under. Must be unique and never change. */
    String kind();

    /**
     * @param payload Whatever the patch wrote beside the kind.
     * @return The span to lay over the enclosed words, or null to leave them as they are.
     */
    @Nullable
    Object spanFor(String payload);

    /**
     * What to put in the text where it is going somewhere nothing can be drawn.
     *
     * <p>Sync keeps a shortened plain-text copy of a body for the row under a feed, with the
     * tags already taken out, so it never reaches a parse and nothing can be drawn into it. A
     * marker left in it is shown to the reader as a row of unreadable characters, which is
     * exactly what happened. Answer with the words that carry the same meaning, or with nothing
     * where there is nothing worth saying without the drawing.
     */
    String plain(String payload);
}
