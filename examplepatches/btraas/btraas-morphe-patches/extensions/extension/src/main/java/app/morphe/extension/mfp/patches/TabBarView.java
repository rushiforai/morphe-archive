package app.morphe.extension.mfp.patches;

import android.view.View;
import android.view.ViewGroup;

/**
 * The app's bottom tab bar view. The Classic dashboard and Customize tab bar patches check during
 * patching that this class still exists, so an app update that renames it fails there instead of here.
 */
final class TabBarView {
    static final String CLASS_NAME = "com.myfitnesspal.feature.main.ui.bottomNav.BottomNavWithAddButtonView";

    private TabBarView() {
    }

    /** The first tab bar in this view or its children, or null. */
    static View find(View view) {
        if (view.getClass().getName().equals(CLASS_NAME)) return view;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
