package app.voidhack.extension.applemusic.menus;

import android.content.Context;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.OverScroller;

/** Keeps the drag helper's own position, interruption and completion callbacks. */
public final class CompactPlayerScroller extends OverScroller {
    private final Timing timing;

    public CompactPlayerScroller(Context context, Interpolator original) {
        this(context, new Timing(original));
    }

    private CompactPlayerScroller(Context context, Timing timing) {
        super(context, timing);
        this.timing = timing;
    }

    // The same helper class also settles drawers and other sheets. Choose the
    // timing once per settle, when the captured view and destination are known.
    public static int prepare(OverScroller scroller, View view, int dy, int duration) {
        if (!(scroller instanceof CompactPlayerScroller player)) return duration;
        int compactDuration = BottomBarMinimizer.settleDuration(view, dy);
        player.timing.compact = compactDuration > 0;
        return compactDuration > 0 ? compactDuration : duration;
    }

    private static final class Timing implements Interpolator {
        private final Interpolator original;
        private boolean compact;

        Timing(Interpolator original) { this.original = original; }

        @Override public float getInterpolation(float input) {
            return compact ? BottomBarMinimizePolicy.settleProgress(input) : original.getInterpolation(input);
        }
    }
}
