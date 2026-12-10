package androidx.swiperefreshlayout.widget;

import android.content.Context;
import android.widget.FrameLayout;

/**
 * The layout a feed is wrapped in, declared only so that its refresh listener can be called.
 *
 * <p>Compile only. The members are named as the minifier left them: androidx is shrunk with
 * everything else, so `onRefresh` is `i0` here, which is how the app's own posts fragment
 * declares it.
 */
public class SwipeRefreshLayout extends FrameLayout {
    public SwipeRefreshLayout(Context context) {
        super(context);
        throw new UnsupportedOperationException("Stub");
    }

    /** `SwipeRefreshLayout.OnRefreshListener`, whose one method is `onRefresh()`. */
    public interface j {
        void i0();
    }
}
