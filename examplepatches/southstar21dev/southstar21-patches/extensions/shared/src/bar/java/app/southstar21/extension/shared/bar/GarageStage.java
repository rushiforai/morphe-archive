package app.southstar21.extension.shared.bar;

import android.graphics.Bitmap;
import android.graphics.RectF;
import android.view.View;

/**
 * What stands at the top of a garage: the real thing being set up, drawn from the values its
 * {@link GarageSource} was asked for it with. It should answer touches, and draw only while something moves.
 */
public interface GarageStage {
    /** The view itself, always the same one. The garage gives it its size and rounds its corners. */
    View view();

    /** Its values changed: read them again. Up to once a frame, while a slider is dragged. */
    void changed();

    void setDark(boolean dark);

    boolean isDark();

    /** The picture to stand on ({@link GarageSource#picture}). One with a backdrop of its own leaves it. */
    default void setPicture(Bitmap picture) {
    }

    /** Selects the tab {@code place} along the bar, from 0 (the first) to 1 (the last), as a tap on it would. */
    void selectTab(float place);

    /** Acts out a press and a glide along the bar, over and over, until told to stop. */
    void glide(boolean on);

    /**
     * The garage's buttons lie over the top end corner of its stage, down to {@code px} from the top. Told
     * once, before the first layout; a bar that would reach under them can move down or draw smaller. On
     * a card and in the small pictures there are none.
     */
    default void setButtonRoom(int px) {
    }

    /** The garage closes: remember what shows, for the card it shrinks back into. */
    default void carryOut() {
    }

    /** Where the bar is in {@link #view}, at rest, for a close-up of its ends and the line that compares two. */
    void bar(RectF into);
}
