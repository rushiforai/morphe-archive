package androidx.viewpager.widget;

import android.content.Context;
import android.view.ViewGroup;

/**
 * The pager an album is drawn in. The class keeps its name and its members do not.
 *
 * <p>Compile only.
 */
public abstract class ViewPager extends ViewGroup {
    public ViewPager(Context context) {
        super(context);
        throw new UnsupportedOperationException("Stub");
    }

    /** {@code getCurrentItem()}. */
    public int t() {
        throw new UnsupportedOperationException("Stub");
    }

    /** {@code getAdapter()}. */
    public a q() {
        throw new UnsupportedOperationException("Stub");
    }

    /** {@code setCurrentItem(int, boolean)}. */
    public void S(int item, boolean smoothScroll) {
        throw new UnsupportedOperationException("Stub");
    }
}
