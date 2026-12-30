package app.southstar21.extension.shared.liquidglass;

import android.graphics.Path;

/** A {@link Goo}'s outline as a path, kept and filled again for each frame. */
public final class GooPath implements Goo.Outline {
    public final Path path = new Path();
    /** How many loops the last outline had: 1 while all of it is one piece. */
    public int loops;

    /** Traces {@code goo} {@code grow} px outside its edge; false if there was nothing to trace. */
    public boolean trace(Goo goo, float grow, float cell) {
        path.rewind();
        loops = goo.trace(this, grow, cell);
        return loops > 0;
    }

    @Override
    public void moveTo(float x, float y) {
        path.moveTo(x, y);
    }

    @Override
    public void quadTo(float cx, float cy, float x, float y) {
        path.quadTo(cx, cy, x, y);
    }

    @Override
    public void close() {
        path.close();
    }
}
