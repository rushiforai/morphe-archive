package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.HIDE_PREMIUM_PROMOS;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class Promotions {

    private static final Set<String> HIDDEN_ROW_KEYS = new HashSet<>(Arrays.asList(
            "key_pref_all_premium_benefits",
            "key_pref_get_premium_benefits",
            "key_pref_reddit_pro_advertise",
            "key_pref_reddit_pro_trends"));
    private static final Set<String> HIDDEN_DRAWER_TYPES = new HashSet<>(Arrays.asList("REDDIT_PREMIUM", "REDDIT_ADS"));

    private static Set<?> source;
    private static Set<?> filtered;

    private Promotions() {
    }

    static boolean hidePromos(Object receiver) {
        return getBoolean(HIDE_PREMIUM_PROMOS);
    }

    static Set<?> filterPromoSet(Set<?> rows) {
        if (rows == null || !getBoolean(HIDE_PREMIUM_PROMOS)) {
            return rows;
        }
        if (rows != source) {
            source = rows;
            LinkedHashSet<Object> kept = new LinkedHashSet<>(rows.size());
            for (Object row : rows) {
                if (!HIDDEN_ROW_KEYS.contains(rowKey(row))) {
                    kept.add(row);
                }
            }
            filtered = kept;
        }
        return filtered;
    }

    static List<?> filterDrawerItems(List<?> items) {
        if (items == null || !getBoolean(HIDE_PREMIUM_PROMOS)) {
            return items;
        }
        List<Object> kept = new ArrayList<>(items.size());
        for (Object item : items) {
            if (!HIDDEN_DRAWER_TYPES.contains(rowType(item))) {
                kept.add(item);
            }
        }
        return kept;
    }

    private static String rowKey(Object row) {
        try {
            Method key = row.getClass().getMethod("e");
            return (String) key.invoke(row);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String rowType(Object item) {
        try {
            Field type = item.getClass().getField("e");
            Object value = type.get(item);
            return value instanceof Enum ? ((Enum<?>) value).name() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
