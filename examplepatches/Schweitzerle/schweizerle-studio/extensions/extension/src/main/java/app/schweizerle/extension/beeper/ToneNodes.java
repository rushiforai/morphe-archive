package app.schweizerle.extension.beeper;

import android.graphics.Canvas;
import android.os.SystemClock;

import java.util.ArrayDeque;

/**
 * Drawings in the contact's colour. Compose records an element once, but the colour is only known
 * when the profile picture has been read, which may be later. The latest drawings are kept and
 * recorded again then.
 */
final class ToneNodes {
    /** More elements than fit on a screen. Older ones have been scrolled away. */
    private static final int KEPT = 48;
    private static final ArrayDeque<LiveNode> RECENT = new ArrayDeque<>();

    private ToneNodes() {
    }

    static void draw(Canvas canvas, float left, float top, float right, float bottom, float bleed, LiveNode.Art art) {
        if (!canvas.isHardwareAccelerated()) {
            canvas.save();
            canvas.translate(left, top);
            art.draw(canvas, right - left, bottom - top, SystemClock.uptimeMillis());
            canvas.restore();
            return;
        }
        LiveNode node = new LiveNode(art, bleed);
        node.draw(canvas, left, top, right, bottom);
        if (RECENT.size() == KEPT) RECENT.poll();
        RECENT.add(node);
    }

    static void refresh() {
        for (LiveNode node : RECENT) node.refresh();
    }

    static void clear() {
        RECENT.clear();
    }
}
