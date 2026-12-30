package fixtures.tiktok;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

// The picker deliberately excludes views in the extension's own namespace.
public final class NativeTab extends FrameLayout {
    public NativeTab(Context context) {
        super(context);
    }

    public View getTabTitleView() {
        return getChildAt(0);
    }
}
