package app.southstar21.extension.x.navbar;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * What X's post button goes by to find its place beside a folded glass bar, handed to it instead of X's own: it
 * says where the button in our bar is, and what X's own says as long as there's none. The Navigation bar patch
 * makes it one of X's anchors: each of X's questions goes to X's own first, and comes here with the answer.
 */
@SuppressWarnings("unused")
public final class ButtonAnchor {
    /** X's own. */
    public final Object theirs;
    /** X's notes of the buttons on the page, which it takes back one by one. */
    private final Deque<Object> notes = new ArrayDeque<>();

    ButtonAnchor(Object theirs) {
        this.theirs = theirs;
    }

    /** From the page's end to the button's middle. */
    public int center(int theirs) {
        PostButton.Spot spot = PostButton.spot();
        return spot != null && spot.known() ? spot.center : theirs;
    }

    /** From the window's bottom to the button's middle. */
    public int bottom(int theirs) {
        PostButton.Spot spot = PostButton.spot();
        return spot != null && spot.known() ? spot.bottom : theirs;
    }

    public int size(int theirs) {
        PostButton.Spot spot = PostButton.spot();
        return spot != null && spot.known() ? spot.size : theirs;
    }

    /** 0 above the bar, 1 beside it. */
    public float docked(float theirs) {
        PostButton.Spot spot = PostButton.spot();
        return spot != null && spot.known() ? 1f : theirs;
    }

    /** How high it has to keep above something else beside the bar, or null. */
    public Integer above(Integer theirs) {
        PostButton.Spot spot = PostButton.spot();
        return spot != null && spot.known() ? null : theirs;
    }

    /** A button is on the page: X has noted it, and disposes of the note once it's gone. */
    public void appeared(Object note) {
        if (note != null) notes.push(note);
        PostButton.appeared(1);
    }

    /** A button has gone. Gives X's note of it back. */
    public Object gone() {
        PostButton.appeared(-1);
        return notes.poll();
    }
}
