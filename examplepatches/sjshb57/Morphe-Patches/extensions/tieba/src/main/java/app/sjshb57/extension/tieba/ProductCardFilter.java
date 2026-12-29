package app.sjshb57.extension.tieba;

import java.util.ArrayList;
import java.util.List;

public final class ProductCardFilter {
    private ProductCardFilter() {}

    private static String componentType(Object item) {
        return null;
    }

    public static List<?> filter(List<?> items) {
        List<?> filtered = null;
        for (int i = items.size() - 1; i >= 0; i--) {
            Object item = items.get(i);
            if (item == null || !"feed_landmine_goods".equals(componentType(item))) continue;
            if (filtered == null) filtered = new ArrayList<>(items);
            filtered.remove(i);
        }
        return filtered == null ? items : filtered;
    }
}
