package androidx.recyclerview.widget;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

/**
 * Test stand-in for Zalo's conversation list. Keeps the position of its first row the way a
 * RecyclerView with a LinearLayoutManager does (Zalo 26.12.01's MessagesView list):
 * <ul>
 *   <li>a layout keeps the first row where it was, and only closes a gap above it
 *       ({@code fixLayoutStartGap}), so a row left above the top padding stays there;</li>
 *   <li>{@code scrollBy} moves the rows, but never scrolls the first row below the top padding.</li>
 * </ul>
 * It also answers {@link #isInLayout()} the way a view does on a device while its window is being
 * laid out, which a test's direct {@code layout()} call does not set up.
 */
public class RecyclerView extends FrameLayout {
    private Integer firstRowTop;
    private boolean pendingScrollToTop;
    /** Set by the test while it lays out the window, like {@code ViewRootImpl.isInLayout()}. */
    public static boolean windowInLayout;

    public RecyclerView(Context context) {
        super(context);
        // Stands for the conversation rows on screen.
        addView(new View(context), new LayoutParams(LayoutParams.MATCH_PARENT, 1));
    }

    /** Where the first conversation is drawn, in the list's coordinates. */
    public int firstRowTop() {
        return firstRowTop == null ? getPaddingTop() : firstRowTop;
    }

    /** What Zalo's {@code RecyclerView.S0(0)} (scrollToPosition) does: the next layout starts at the top. */
    public void zaloScrollsToTop() {
        pendingScrollToTop = true;
        requestLayout();
    }

    @Override
    public boolean isInLayout() {
        return windowInLayout || super.isInLayout();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (firstRowTop == null || pendingScrollToTop || firstRowTop > getPaddingTop()) {
            firstRowTop = getPaddingTop();
        }
        pendingScrollToTop = false;
    }

    @Override
    public boolean canScrollVertically(int direction) {
        return direction < 0 && firstRowTop() < getPaddingTop();
    }

    @Override
    public void scrollBy(int x, int y) {
        if (firstRowTop == null) return;
        firstRowTop = y < 0 ? Math.min(firstRowTop - y, getPaddingTop()) : firstRowTop - y;
    }
}
