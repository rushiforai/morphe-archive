package app.tikkamasalla.stremio;

import java.util.List;

/**
 * Workaround for Stremio Android Mobile's blank Home screen when all Board catalogs are hidden
 * or search-only, leaving only Continue Watching on Home.
 *
 * <p>In Stremio 2.4.0–2.7.1, {@code CatalogKt.Catalog} switches on {@code rows.size() == 1} to
 * render {@code CatalogGrid}, which only handles {@code CatalogRow} and {@code LibraryRow} and
 * silently renders nothing for {@code ContinueWatchingRow}. Returning 2 when the single row is
 * {@code ContinueWatchingRow} routes it to {@code CatalogRows}, displaying Continue Watching
 * normally while keeping Library and Discover single-row grids untouched.
 */
public final class HomeBoardFix {
    private HomeBoardFix() { }

    public static int effectiveRowCount(List<?> rows) {
        if (rows == null) return 0;
        int size = rows.size();
        if (size == 1 && isContinueWatchingRow(rows.get(0))) {
            return 2;
        }
        return size;
    }

    /** Rewritten at patch time to {@code instance-of v0, p0, <ContinueWatchingRow>; return v0}. */
    static boolean isContinueWatchingRow(Object row) {
        return false;
    }
}
