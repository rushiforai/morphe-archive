package app.morphe.extension.syncforreddit.ui.sheet;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * The names under More actions' buttons on one line where they fit. Sync writes a few of them
 * with a line break in the middle ("Dark\nmode", "Swipe\nmode", "Change\nView"), which in a
 * grid of one-line names left those rows taller than the rest and read as wrapped by mistake.
 * The break is made a space, so a name only wraps where it is too long for its cell.
 */
public final class ActionNames {
    private ActionNames() {}

    /** The grid of actions on More actions. */
    private static int grid;

    /** Called on every frame a sheet is up: the grid's cells are bound as it scrolls. */
    public static void oneLine(View sheet) {
        if (grid == 0) {
            grid = sheet.getResources().getIdentifier("recycler", "id",
                    sheet.getContext().getPackageName());
            if (grid == 0) return;
        }
        View found = sheet.findViewById(grid);
        if (!(found instanceof ViewGroup)) return;
        ViewGroup cells = (ViewGroup) found;
        boolean changed = false;
        for (int at = 0; at < cells.getChildCount(); at++) {
            View cell = cells.getChildAt(at);
            if (!(cell instanceof ViewGroup)) continue;
            ViewGroup parts = (ViewGroup) cell;
            for (int part = 0; part < parts.getChildCount(); part++) {
                View child = parts.getChildAt(part);
                if (!(child instanceof TextView)) continue;
                CharSequence name = ((TextView) child).getText();
                if (name != null && name.toString().indexOf('\n') >= 0) {
                    ((TextView) child).setText(name.toString().replace('\n', ' '));
                    changed = true;
                }
            }
        }
        // A grid measures every cell in a row to the tallest one, so each cell is measured
        // again, not only those whose names changed: the rest kept the height the name with a
        // break in it had given the row.
        if (changed) {
            for (int at = 0; at < cells.getChildCount(); at++) {
                cells.getChildAt(at).forceLayout();
            }
            cells.requestLayout();
        }
    }
}
