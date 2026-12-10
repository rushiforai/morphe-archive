package app.template.extension.zalo.navigation;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

public final class SearchRecentContactsGrid {
    private static final int COLUMNS = 5;
    private static final int MAX_CONTACTS = COLUMNS * 2;
    private static final WeakHashMap<Object, Boolean> GRID_ADAPTERS = new WeakHashMap<>();

    private SearchRecentContactsGrid() {}

    public static void install(View recycler, Object decoration, Object adapter) {
        ClassLoader loader = recycler.getClass().getClassLoader();
        try {
            if (app.template.extension.zalo.settings.ZenPrefs.stockAppearance(recycler.getContext())) {
                restoreDecoration(recycler, decoration, loader);
                return;
            }
            Class<?> managerType = Class.forName("androidx.recyclerview.widget.k", false, loader);
            Class<?> gridType = Class.forName("androidx.recyclerview.widget.GridLayoutManager", false, loader);
            Object grid = gridType.getConstructor(int.class, int.class).newInstance(COLUMNS, 1);
            recycler.getClass().getMethod("setLayoutManager", managerType).invoke(recycler, grid);
            GRID_ADAPTERS.put(adapter, true);
            recycler.setNestedScrollingEnabled(false);
            recycler.setOverScrollMode(View.OVER_SCROLL_NEVER);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            try {
                restoreDecoration(recycler, decoration, loader);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        }
    }

    private static void restoreDecoration(View recycler, Object decoration, ClassLoader loader)
            throws ReflectiveOperationException {
        Class<?> decorationType = Class.forName("androidx.recyclerview.widget.h", false, loader);
        recycler.getClass().getMethod("C", decorationType).invoke(recycler, decoration);
    }

    public static int contactLimit(int original) {
        return app.template.extension.zalo.settings.ZenPrefs.stockAppearance() ? original : MAX_CONTACTS;
    }

    public static List<?> firstTen(List<?> contacts) {
        return app.template.extension.zalo.settings.ZenPrefs.stockAppearance() || contacts.size() <= MAX_CONTACTS ? contacts : new ArrayList<>(contacts.subList(0, MAX_CONTACTS));
    }

    public static void fitTile(Object adapter, View tile) {
        if (!GRID_ADAPTERS.containsKey(adapter)) return;
        float density = tile.getResources().getDisplayMetrics().density;
        ViewGroup.LayoutParams cell = tile.getLayoutParams();
        if (cell != null) {
            cell.width = ViewGroup.LayoutParams.MATCH_PARENT;
            cell.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            tile.setMinimumHeight(Math.max(tile.getMinimumHeight(), Math.round(82 * density)));
            tile.setLayoutParams(cell);
        }
        View avatar = find(tile, "avatarImg");
        if (avatar != null && avatar.getLayoutParams() != null) {
            ViewGroup.LayoutParams bounds = avatar.getLayoutParams();
            bounds.width = bounds.height = Math.round(42 * density);
            avatar.setLayoutParams(bounds);
        }
        View label = find(tile, "nameTxt");
        if (label instanceof TextView) {
            TextView name = (TextView) label;
            ViewGroup.LayoutParams textBounds = name.getLayoutParams();
            if (textBounds != null) {
                textBounds.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                name.setLayoutParams(textBounds);
            }
            name.setMaxLines(2);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        }
    }

    private static View find(View root, String name) {
        if (root == null || root.getContext() == null) return null;
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id != 0 ? root.findViewById(id) : null;
    }
}
