package m;

import android.view.Menu;
import android.view.MenuItem;

/**
 * androidx's PopupMenu, as the app renames it. Compile only. Sync builds its own through
 * {@code gb.j.c}, which is what gives it Sync's look.
 */
public class e {
    public Menu a() {
        throw new UnsupportedOperationException("Stub");
    }

    public void d(d listener) {
        throw new UnsupportedOperationException("Stub");
    }

    public void e() {
        throw new UnsupportedOperationException("Stub");
    }

    /** OnMenuItemClickListener. */
    public interface d {
        boolean onMenuItemClick(MenuItem item);
    }
}
