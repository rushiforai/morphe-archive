package app.jofslash.extension.youtubekids;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

/**
 * Used by the Hide suggested videos patch. Under the player the app shows "Watch next" and a row of
 * suggested videos; both are hidden, and kept hidden when the app shows them again.
 */
@SuppressWarnings("unused")
public final class WatchNext {
    private WatchNext() {
    }

    /** Called with the "Watch next" header once the player screen found it. */
    public static void hide(View header) {
        try {
            if (header == null) return;
            header.setVisibility(View.GONE);
            View grid = grid(header);
            if (grid != null) grid.setVisibility(View.GONE);
            header.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (header.getVisibility() != View.GONE) header.setVisibility(View.GONE);
                    View tiles = grid(header);
                    if (tiles != null && tiles.getVisibility() != View.GONE) tiles.setVisibility(View.GONE);
                }
            });
        } catch (Throwable ignored) {
            // Leave them.
        }
    }

    private static int gridId;

    private static View grid(View header) {
        if (gridId == 0) {
            gridId = header.getResources().getIdentifier(
                    "recycler_tile_grid_view", "id", header.getContext().getPackageName());
        }
        if (gridId == 0 || !(header.getParent() instanceof ViewGroup)) return null;
        return ((ViewGroup) header.getParent()).findViewById(gridId);
    }
}
