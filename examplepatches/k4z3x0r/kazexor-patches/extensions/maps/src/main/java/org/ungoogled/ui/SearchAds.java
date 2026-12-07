package org.ungoogled.ui;

import app.zaxor.extension.maps.ZaxorMapsPrefs;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Filters sponsored oneof cases from Maps' parsed unified search rows:
 *  - case 5: standard ad row
 *  - case 10: sponsored business listing ("Visit Site") card
 */
public final class SearchAds {
    private static final class CachedField {
        final Class<?> cls;
        final Field field;
        CachedField(Class<?> cls, Field field) {
            this.cls = cls;
            this.field = field;
        }
    }

    private static volatile CachedField cached;

    private SearchAds() {}

    public static List<?> filter(List<?> rows) {
        return filter(rows, Shapes.HIDE_ADS && !ZaxorMapsPrefs.isMasterPaused());
    }

    static List<?> filter(List<?> rows, boolean hide) {
        if (!hide || rows == null || rows.isEmpty()) return rows;
        List<Object> kept = new ArrayList<>(rows.size());
        int dropped = 0;
        for (Object row : rows) {
            boolean sponsored = false;
            if (row != null) {
                try {
                    Class<?> cls = row.getClass();
                    CachedField c = cached;
                    Field f = (c != null && c.cls == cls) ? c.field : null;
                    if (f == null) {
                        f = cls.getField("c");
                        cached = new CachedField(cls, f);
                    }
                    int oneofCase = f.getInt(row);
                    sponsored = (oneofCase == 5 || oneofCase == 10);
                } catch (ReflectiveOperationException | IllegalArgumentException ignored) { }
            }
            if (sponsored) {
                dropped++;
            } else {
                kept.add(row);
            }
        }
        if (dropped > 0) {
            ZaxorMapsPrefs.recordHit("ads.search_rows_dropped");
        }
        return kept;
    }
}
