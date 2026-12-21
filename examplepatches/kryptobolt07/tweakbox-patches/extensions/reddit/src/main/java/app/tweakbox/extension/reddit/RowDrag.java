package app.tweakbox.extension.reddit;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

/**
 * Drags a row inside a vertical {@link LinearLayout} by its handle. The row follows the finger above the others;
 * a neighbour it passes moves into the gap with a short slide. Only neighbours are re-added, so the dragged row
 * keeps its touch stream.
 */
final class RowDrag implements View.OnTouchListener {
    private static final int ELEVATION_DP = 4;
    private static final long SLIDE_MS = 150L;

    private final LinearLayout container;
    private final View row;
    private final Runnable onDrop;
    private float lastY;

    RowDrag(LinearLayout container, View row, Runnable onDrop) {
        this.container = container;
        this.row = row;
        this.onDrop = onDrop;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View handle, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastY = event.getRawY();
                handle.getParent().requestDisallowInterceptTouchEvent(true);
                row.animate().cancel();
                row.setTranslationZ(ChatSearchUi.dp(row.getContext(), ELEVATION_DP));
                return true;
            case MotionEvent.ACTION_MOVE:
                final float y = event.getRawY();
                row.setTranslationY(row.getTranslationY() + y - lastY);
                lastY = y;
                swapPassed();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                row.animate().translationY(0).translationZ(0).setDuration(SLIDE_MS).start();
                onDrop.run();
                return true;
            default:
                return false;
        }
    }

    private void swapPassed() {
        final int index = container.indexOfChild(row);
        final float center = row.getTop() + row.getTranslationY() + row.getHeight() / 2f;
        if (index + 1 < container.getChildCount()) {
            final View below = container.getChildAt(index + 1);
            if (center > below.getTop() + below.getHeight() / 2f) {
                move(below, index, below.getHeight(), row.getHeight());
                return;
            }
        }
        if (index > 0) {
            final View above = container.getChildAt(index - 1);
            if (center < above.getTop() + above.getHeight() / 2f) {
                move(above, index, -above.getHeight(), -row.getHeight());
            }
        }
    }

    /** Puts {@code neighbour} at {@code index}, keeping both rows where they are on screen, then slides it. */
    private void move(View neighbour, int index, int neighbourHeight, int rowHeight) {
        container.removeView(neighbour);
        container.addView(neighbour, index);
        row.setTranslationY(row.getTranslationY() - neighbourHeight);
        neighbour.setTranslationY(rowHeight);
        neighbour.animate().translationY(0).setDuration(SLIDE_MS).start();
    }
}
