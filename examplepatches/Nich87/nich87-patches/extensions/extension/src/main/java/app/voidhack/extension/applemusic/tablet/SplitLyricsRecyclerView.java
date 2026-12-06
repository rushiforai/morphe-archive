package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

public final class SplitLyricsRecyclerView extends RecyclerView {
    public SplitLyricsRecyclerView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override protected float getBottomFadingEdgeStrength() {
        float strength = super.getBottomFadingEdgeStrength();
        if (strength > 0f || computeVerticalScrollRange() != 0) return strength;

        // The interlude exit animation locks scrolling and RecyclerView reports a zero range.
        // An outgoing row can be drawn after the last visible lyric, so check each child.
        int bottom = getHeight() - getPaddingBottom();
        for (int i = 0; i < getChildCount(); i++) {
            View row = getChildAt(i);
            if (row.getY() + row.getHeight() > bottom) return 1f;
        }
        return 0f;
    }
}
