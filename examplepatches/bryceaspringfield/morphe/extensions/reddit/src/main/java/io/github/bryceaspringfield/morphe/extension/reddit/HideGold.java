package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.HIDE_GOLD;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

@SuppressWarnings("unused")
public final class HideGold {

    private HideGold() {
    }

    public static boolean hidden() {
        return getBoolean(HIDE_GOLD);
    }

    @SuppressWarnings("rawtypes")
    public static void filterList(java.util.List rows) {
        if (rows instanceof java.util.ArrayList) filterMenu((java.util.ArrayList) rows);
    }

    public static void filterMenu(java.util.ArrayList rows) {
        try {
            if (rows == null || rows.isEmpty() || !hidden()) return;
            android.content.Context c = (android.content.Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (c == null) return;
            int id = c.getResources().getIdentifier("label_overflow_award_post", "string", c.getPackageName());
            if (id == 0) return;
            String label = c.getString(id);
            java.util.Iterator it = rows.iterator();
            while (it.hasNext()) {
                Object row = it.next();
                if (row == null) continue;
                for (java.lang.reflect.Field f : row.getClass().getDeclaredFields()) {
                    f.setAccessible(true);
                    if (label.equals(String.valueOf(f.get(row)))) {
                        it.remove();
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            android.util.Log.e(FilterSettings.TAG, "Could not filter the post menu", ex);
        }
    }

    public static java.util.List<?> awardsList(java.util.List<?> list) {
        return hidden() ? java.util.Collections.emptyList() : list;
    }

    public static boolean flag(boolean value) {
        return !hidden() && value;
    }
}
