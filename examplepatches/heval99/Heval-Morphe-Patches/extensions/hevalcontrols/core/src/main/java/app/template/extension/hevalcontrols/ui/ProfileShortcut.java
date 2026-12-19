package app.template.extension.hevalcontrols.ui;

import android.content.res.Resources;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

/**
 * The second way into Patch settings (#264): a long press on the app's profile picture (or the
 * nearest equivalent) opens the screen. Shared by the per-app entry points, which find the view and
 * hand it to {@link #attach(View)}. A tap stays stock: only the long-press listener is set, and only
 * when the screen can be opened. Setting it again (on every attach, resume or menu build) is harmless.
 */
@SuppressWarnings("unused")
public final class ProfileShortcut {
    private static final String TAG = "HevalControls";

    private static final View.OnLongClickListener OPEN = new OpenOnLongPress();

    private ProfileShortcut() {
    }

    /** Sets the long press on {@code view}. False when there is no view or the screen cannot open. Never throws. */
    public static boolean attach(View view) {
        try {
            if (view == null || !MountHost.canOpen(view.getContext())) return false;
            view.setOnLongClickListener(OPEN);
            return true;
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings shortcut not added: " + failure.getClass().getName());
            return false;
        }
    }

    /** {@link #attach(View)} on the first view in {@code root}'s tree with each id entry name; the count set. */
    public static int attachByEntryName(View root, String... names) {
        int count = 0;
        try {
            if (root == null || names == null) return 0;
            Resources resources = root.getResources();
            for (String name : names) {
                if (attach(findByEntryName(root, name, resources))) count++;
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings shortcut not added: " + failure.getClass().getName());
        }
        return count;
    }

    /** The action view of the {@code menu} item whose id has the entry name {@code name}, else null. Never throws. */
    public static View actionView(Menu menu, String name) {
        try {
            if (menu == null || name == null) return null;
            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.getItem(i);
                View view = item == null ? null : item.getActionView();
                if (view != null && hasEntryName(item.getItemId(), name, view.getResources())) return view;
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Menu item not found: " + failure.getClass().getName());
        }
        return null;
    }

    /** The first view in the tree of {@code view} whose id has the resource entry name {@code name}. */
    public static View findByEntryName(View view, String name, Resources resources) {
        if (view == null || name == null || resources == null) return null;
        if (hasEntryName(view.getId(), name, resources)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByEntryName(group.getChildAt(i), name, resources);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Whether {@code id} is a resource id (with a package byte) named {@code name}; generated ids have no name. */
    static boolean hasEntryName(int id, String name, Resources resources) {
        if (id == View.NO_ID || (id >>> 24) == 0) return false;
        try {
            return name.equals(resources.getResourceEntryName(id));
        } catch (Resources.NotFoundException notOurs) {
            return false;
        }
    }

    /** Opens Patch settings on top of the current activity and consumes the press. */
    static final class OpenOnLongPress implements View.OnLongClickListener {
        @Override
        public boolean onLongClick(View view) {
            if (view == null) return false;
            MountHost.open(view.getContext());
            return true;
        }
    }
}
