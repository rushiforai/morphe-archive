package app.morphe.extension.vk.layout;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DonutFilter {
    private static final String TAG = "MorpheDonut";

    /**
     * Collapses a RecyclerView.ViewHolder's itemView to 0x0 and marks it GONE.
     */
    public static void hideViewHolder(Object viewHolder) {
        if (viewHolder == null) return;
        try {
            View itemView = findItemView(viewHolder);
            if (itemView != null) {
                itemView.setVisibility(View.GONE);
                ViewGroup.LayoutParams lp = itemView.getLayoutParams();
                if (lp != null) {
                    lp.width = 0;
                    lp.height = 0;
                    itemView.setLayoutParams(lp);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to hide Donut view holder", t);
        }
    }

    /**
     * Removes VK Donut tabs from a tab list returned by community tab mappers.
     */
    public static ArrayList<?> filterTabs(ArrayList<?> tabs) {
        if (tabs == null || tabs.isEmpty()) return tabs;
        ArrayList<Object> result = new ArrayList<>(tabs.size());
        int dropped = 0;
        for (int i = 0; i < tabs.size(); i++) {
            Object item = tabs.get(i);
            if (item != null && isDonutTab(item)) {
                dropped++;
                Log.d(TAG, "Dropped Donut tab: " + item);
                continue;
            }
            result.add(item);
        }
        return dropped > 0 ? result : tabs;
    }

    /**
     * Removes VK Donut tabs from a generic List.
     */
    public static List<?> filterTabsList(List<?> tabs) {
        if (tabs == null || tabs.isEmpty()) return tabs;
        ArrayList<Object> result = null;
        for (int i = 0; i < tabs.size(); i++) {
            Object item = tabs.get(i);
            if (item != null && isDonutTab(item)) {
                Log.d(TAG, "Dropped Donut tab: " + item);
                if (result == null) {
                    result = new ArrayList<>(tabs.size());
                    for (int j = 0; j < i; j++) {
                        result.add(tabs.get(j));
                    }
                }
                continue;
            }
            if (result != null) {
                result.add(item);
            }
        }
        return result != null ? result : tabs;
    }

    private static boolean isDonutTab(Object item) {
        String className = item.getClass().getName();
        if (className.contains("DonutWall") || className.contains("Donut")) {
            return true;
        }
        try {
            String repr = String.valueOf(item).toLowerCase(Locale.ROOT);
            if (repr.contains("donut_wall") || repr.contains("donutwall") || repr.contains("vk донат")) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static View findItemView(Object viewHolder) {
        Class<?> c = viewHolder.getClass();
        while (c != null && c != Object.class) {
            try {
                Field f = c.getDeclaredField("itemView");
                f.setAccessible(true);
                Object v = f.get(viewHolder);
                if (v instanceof View) return (View) v;
            } catch (NoSuchFieldException ignored) {}
            catch (Throwable ignored) {
                break;
            }
            c = c.getSuperclass();
        }
        // Fallback for obfuscated ViewHolder subclasses
        c = viewHolder.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (View.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(viewHolder);
                        if (v instanceof View) return (View) v;
                    } catch (Throwable ignored) {}
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }
}
