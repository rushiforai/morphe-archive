package org.ungoogled.ui;

import app.zaxor.extension.maps.ZaxorMapsPrefs;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Filters sponsored entries from Maps' search result lists:
 *  - Unified search row protos (e.g., Lchov; / Lchaq;): int oneof case `c == 5` (standard ad row)
 *    or `c == 10` (sponsored business listing / "Visit Site" card), covering both native and
 *    Elements-rendered sponsored rows.
 *  - Placemark lists (e.g., Looi;): sponsored placemarks where the patch-resolved `isAd()` predicate
 *    (e.g., `cG()` on 26.49) returns true.
 */
public final class SearchAds {
    private static final int MAX_INSPECTOR_CACHE = 64;

    private static final class RowInspector {
        final Field intOneofCaseField;
        final Method placemarkIsAdMethod;

        RowInspector(Field intOneofCaseField, Method placemarkIsAdMethod) {
            this.intOneofCaseField = intOneofCaseField;
            this.placemarkIsAdMethod = placemarkIsAdMethod;
        }
    }

    private static final ConcurrentHashMap<Class<?>, RowInspector> INSPECTORS = new ConcurrentHashMap<>();

    private SearchAds() {}

    /**
     * Rewritten at patch time by HideAdsPatch with the exact obfuscated boolean predicate on Maps'
     * placemark class (e.g., "cG" on 26.49). Empty string disables placemark reflection lookup.
     */
    public static String placemarkIsAdMethod() {
        return "";
    }

    /** Back-compat alias kept for existing unit tests. */
    public static String placemarkAdMethodName() {
        return placemarkIsAdMethod();
    }

    public static List<?> filter(List<?> rows) {
        return filter(rows, Shapes.HIDE_ADS && !ZaxorMapsPrefs.isMasterPaused(), placemarkIsAdMethod());
    }

    static List<?> filter(List<?> rows, boolean hide) {
        return filter(rows, hide, placemarkIsAdMethod());
    }

    static List<?> filterWithAdMethod(List<?> rows, boolean hide, String adMethodName) {
        return filter(rows, hide, adMethodName);
    }

    static List<?> filter(List<?> rows, boolean hide, String isAdMethodName) {
        if (!hide || rows == null || rows.isEmpty()) return rows;
        List<Object> kept = new ArrayList<>(rows.size());
        int droppedRows = 0;
        int droppedPlacemarks = 0;
        for (Object row : rows) {
            int adKind = 0; // 0 = organic, 1 = unified row ad, 2 = placemark ad
            if (row != null) {
                RowInspector inspector = inspectorFor(row.getClass(), isAdMethodName);
                try {
                    if (inspector.intOneofCaseField != null) {
                        int oneofCase = inspector.intOneofCaseField.getInt(row);
                        if (oneofCase == 5 || oneofCase == 10) {
                            adKind = 1;
                        }
                    } else if (inspector.placemarkIsAdMethod != null) {
                        Object res = inspector.placemarkIsAdMethod.invoke(row);
                        if (Boolean.TRUE.equals(res)) {
                            adKind = 2;
                        }
                    }
                } catch (Throwable ignored) { }
            }
            if (adKind == 1) {
                droppedRows++;
            } else if (adKind == 2) {
                droppedPlacemarks++;
            } else {
                kept.add(row);
            }
        }
        if (droppedRows > 0) {
            ZaxorMapsPrefs.recordHit("ads.search_rows_dropped");
        }
        if (droppedPlacemarks > 0) {
            ZaxorMapsPrefs.recordHit("ads.placemarks_dropped");
        }
        return kept;
    }

    private static RowInspector inspectorFor(Class<?> cls, String isAdMethodName) {
        RowInspector existing = INSPECTORS.get(cls);
        if (existing != null) {
            // Re-resolve only if a test explicitly supplied a different predicate name.
            if (isAdMethodName == null || isAdMethodName.isEmpty()
                    || (existing.placemarkIsAdMethod != null && isAdMethodName.equals(existing.placemarkIsAdMethod.getName()))
                    || existing.intOneofCaseField != null) {
                return existing;
            }
        }
        Field intCase = null;
        try {
            Field f = cls.getField("c");
            if (f.getType() == int.class) {
                f.setAccessible(true);
                intCase = f;
            }
        } catch (ReflectiveOperationException ignored) { }

        Method isAd = null;
        if (intCase == null && isAdMethodName != null && !isAdMethodName.isEmpty()) {
            try {
                Method m = cls.getMethod(isAdMethodName);
                if (m.getReturnType() == boolean.class) {
                    m.setAccessible(true);
                    isAd = m;
                }
            } catch (ReflectiveOperationException ignored) { }
        }

        RowInspector created = new RowInspector(intCase, isAd);
        if (INSPECTORS.size() < MAX_INSPECTOR_CACHE) {
            INSPECTORS.put(cls, created);
        }
        return created;
    }
}
