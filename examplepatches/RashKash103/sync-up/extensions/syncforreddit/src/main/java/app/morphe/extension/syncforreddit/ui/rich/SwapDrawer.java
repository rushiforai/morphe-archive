package app.morphe.extension.syncforreddit.ui.rich;

import androidx.annotation.Nullable;

/**
 * Draws nothing, and says something else where nothing can be drawn.
 *
 * <p>This is the seam between the two forms of a body. What is drawn and what is read are not
 * always the same thing: a figure that only means anything against a bar should not be read out
 * on its own, and a summary worth reading in a one-line feed row would be clutter under a post
 * that already shows the whole of it.
 *
 * <p>Two uses, from the one kind:
 *
 * <ul>
 *   <li><b>Hide from the plain form.</b> Wrap the words with an empty payload. They are drawn as
 *       they stand, and are left out of the shortened copy entirely.</li>
 *   <li><b>Add to the plain form.</b> Wrap a zero-width space with the words as the payload.
 *       Nothing is drawn, and the words appear only in the shortened copy, on a line of their
 *       own.</li>
 * </ul>
 */
final class SwapDrawer implements Drawer {
    @Override
    public String kind() {
        return "swap";
    }

    @Override
    @Nullable
    public Object spanFor(String payload) {
        // Nothing is drawn: whatever was wrapped is already the drawn form.
        return null;
    }

    @Override
    public String plain(String payload) {
        // On a line of its own, since this is only ever reached where the drawing it stands in
        // for would have been. Built here rather than written into the payload because a real
        // newline among the marker's own characters would break the line the body is drawn on,
        // which is the one place it must not show.
        return payload.isEmpty() ? "" : "\n" + payload;
    }
}
