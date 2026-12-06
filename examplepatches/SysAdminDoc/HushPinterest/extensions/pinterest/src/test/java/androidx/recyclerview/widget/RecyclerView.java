package androidx.recyclerview.widget;

import android.content.Context;
import android.widget.LinearLayout;

/** Test-only view container. Real cell interfaces are separately resolved from both APK fixtures. */
public final class RecyclerView extends LinearLayout {
    /** The height of all rows a test says the list holds, or -1 for the plain view's own. */
    public int rangeForTests = -1;

    public RecyclerView(Context context) { super(context); }

    @Override public int computeVerticalScrollRange() {
        return rangeForTests >= 0 ? rangeForTests : super.computeVerticalScrollRange();
    }
}
