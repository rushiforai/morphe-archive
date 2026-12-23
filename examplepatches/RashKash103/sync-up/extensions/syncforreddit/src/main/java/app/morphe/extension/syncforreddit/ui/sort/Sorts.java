package app.morphe.extension.syncforreddit.ui.sort;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Sorting from a button of ours: the bar's, the floating button's, or the comment bar's (issue
 * #84).
 *
 * <p>Each presses Sync's own sort button in the toolbar of the page it is on, {@code menu_sort},
 * which is the posts' sort over a feed and the comments' sort over a thread. Sync then works out
 * which feed it is, which sort is in force, and what a choice does, exactly as when its own
 * button is tapped. In the Expressive style the sort opens as a dropdown from the button that
 * was pressed rather than as a sheet, because Sync notes every touch in its activity and the
 * style anchors any sort to the button under the last one.
 *
 * <p>On a tablet a feed and a thread can share a window, the thread in {@code second_pane}, so
 * there can be two sort buttons: the posts' is the one outside that pane and the comments' the
 * one inside it.
 */
public final class Sorts {
    private static final String SORT = "menu_sort";
    private static final String SECOND_PANE = "second_pane";

    private Sorts() {}

    /** Opens the sort of the feed in front. @return Whether there was one to open. */
    public static boolean posts(@Nullable Activity activity) {
        if (activity == null) return false;
        View root = activity.getWindow().getDecorView();
        View found = find(root, false);
        if (found == null) found = find(root, true);
        return press(found, "posts");
    }

    /** Opens the sort of the thread the view is in. @return Whether there was one to open. */
    public static boolean comments(@Nullable View from) {
        if (from == null) return false;
        View root = from.getRootView();
        View found = find(root, true);
        if (found == null) found = find(root, false);
        return press(found, "comments");
    }

    private static boolean press(@Nullable View button, String what) {
        if (button == null) {
            Logger.printInfo(() -> "sort: no sort button for the " + what + " here");
            return false;
        }
        try {
            return button.performClick();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "sort: could not open the " + what + "' sort: " + ex);
            return false;
        }
    }

    /** The sort button inside the second pane, or outside it. */
    @Nullable
    private static View find(View root, boolean inSecondPane) {
        int id = id(root, SORT);
        if (id == 0) return null;
        View pane = byId(root, id(root, SECOND_PANE));
        java.util.List<View> all = new java.util.ArrayList<>();
        collect(root, id, all);
        View hidden = null;
        for (View button : all) {
            boolean inside = pane != null && within(button, pane);
            if (inside != inSecondPane) continue;
            if (button.isShown()) return button;
            if (hidden == null) hidden = button;
        }
        // A toolbar scrolled away still has its button, and the button still works.
        return hidden;
    }

    private static int id(View root, String name) {
        return root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
    }

    @Nullable
    private static View byId(View root, int id) {
        return id == 0 ? null : root.findViewById(id);
    }

    private static void collect(View view, int id, java.util.List<View> into) {
        if (view.getId() == id) into.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) collect(group.getChildAt(at), id, into);
        }
    }

    private static boolean within(View view, View container) {
        for (ViewParent up = view.getParent(); up instanceof View; up = up.getParent()) {
            if (up == container) return true;
        }
        return false;
    }
}
