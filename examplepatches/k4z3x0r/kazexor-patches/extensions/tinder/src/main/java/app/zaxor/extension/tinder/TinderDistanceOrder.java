// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderDistanceOrder.java
// Java / Android API 26+ / Dynamic zero-hardcoded-field-name Distance-First Tappy slide reorderer
// Inspired by WaggBR/Wagg13Patch_Morphe TinderDistanceOrder (GPL-3.0), upgraded for live toggle & R8 resilience.

package app.zaxor.extension.tinder;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings({"unchecked", "rawtypes", "unused"})
public final class TinderDistanceOrder {

    private static final String DISTANCE_TOKEN = "distance";
    private static final String SOURCE_MAIN = "MainCardStack";
    private static final String SOURCE_CURATED = "CuratedCardStack";
    private static final String TAPPY_SOURCE_CLASS = "com.tinder.library.tappyelements.TappySource";
    private static final int MAX_DEPTH = 8;
    private static final int MAX_NODES = 600;
    private static final ConcurrentHashMap<Class<?>, Field[]> FIELD_CACHE = new ConcurrentHashMap<>();

    private TinderDistanceOrder() {
    }

    private static Field[] cachedInstanceFields(Class<?> c) {
        Field[] cached = FIELD_CACHE.get(c);
        if (cached != null) return cached;
        Field[] raw = c.getDeclaredFields();
        List<Field> list = new ArrayList<>(raw.length);
        for (Field f : raw) {
            if (!Modifier.isStatic(f.getModifiers())) {
                try {
                    f.setAccessible(true);
                    list.add(f);
                } catch (Throwable ignored) {
                }
            }
        }
        Field[] out = list.toArray(new Field[0]);
        FIELD_CACHE.putIfAbsent(c, out);
        return out;
    }

    /**
     * Promotes the Tappy page containing a distance element to slide 0 on Main & Curated swipe decks.
     * Never mutates the input list; fails open cleanly on any unexpected schema change.
     */
    public static List rotateEssentialsFirst(List pages, Object tappyCloudConfig) {
        if (pages == null || pages.size() < 2) return pages;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.DISTANCE_FIRST)) {
            return pages;
        }
        return rotateEssentialsFirstInternal(pages, tappyCloudConfig);
    }

    /** Package-private core routine for direct unit testing without Android Context. */
    static List rotateEssentialsFirstInternal(List pages, Object tappyCloudConfig) {
        try {
            if (pages == null || pages.size() < 2) return pages;

            String source = resolveTappySourceName(tappyCloudConfig);
            if (!SOURCE_MAIN.equals(source) && !SOURCE_CURATED.equals(source)) {
                return pages;
            }

            int index = indexOfDistancePage(pages);
            if (index <= 0) {
                return pages;
            }

            List reordered = new ArrayList(pages);
            reordered.add(0, reordered.remove(index));
            TinderHooks.recordHit(TinderPatchFeature.DISTANCE_FIRST.featureId);
            return reordered;
        } catch (Throwable t) {
            TinderLogger.warn("rotateEssentialsFirst failed open", t);
            return pages;
        }
    }

    private static String resolveTappySourceName(Object config) {
        if (config == null) return null;
        if (config instanceof Enum) {
            return ((Enum) config).name();
        }
        for (Class<?> c = config.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : cachedInstanceFields(c)) {
                Class<?> ft = f.getType();
                if (!TAPPY_SOURCE_CLASS.equals(ft.getName()) && !ft.isEnum()) continue;
                try {
                    Object v = f.get(config);
                    if (v instanceof Enum) {
                        String n = ((Enum) v).name();
                        if (TAPPY_SOURCE_CLASS.equals(ft.getName())
                                || SOURCE_MAIN.equals(n) || SOURCE_CURATED.equals(n)) {
                            return n;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static int indexOfDistancePage(List pages) {
        for (int i = 0; i < pages.size(); i++) {
            if (pageHasDistance(pages.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static boolean pageHasDistance(Object page) {
        if (page == null) return false;
        for (Class<?> c = page.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : cachedInstanceFields(c)) {
                try {
                    Object val = f.get(page);
                    if (!(val instanceof Collection)) continue;
                    for (Object element : new ArrayList((Collection) val)) {
                        if (element == null || element instanceof Enum) continue;
                        Scan scan = new Scan();
                        walk(element, 0, scan, new IdentityHashMap<Object, Boolean>());
                        if (scan.distance) return true;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static final class Scan {
        boolean distance;
        int nodes;
    }

    private static void walk(Object o, int depth, Scan s, IdentityHashMap<Object, Boolean> seen) {
        if (o == null || s.distance || depth > MAX_DEPTH || s.nodes++ > MAX_NODES) return;

        if (o instanceof String) {
            if (DISTANCE_TOKEN.equals(o)) {
                s.distance = true;
            }
            return;
        }
        if (o instanceof Number || o instanceof Boolean || o instanceof Character
                || o instanceof Enum || o instanceof Class) {
            return;
        }
        if (seen.put(o, Boolean.TRUE) != null) return;

        if (o instanceof Collection) {
            for (Object e : new ArrayList((Collection) o)) {
                walk(e, depth + 1, s, seen);
                if (s.distance) return;
            }
            return;
        }
        if (o instanceof Map) {
            for (Object e : new ArrayList(((Map) o).entrySet())) {
                Map.Entry entry = (Map.Entry) e;
                walk(entry.getKey(), depth + 1, s, seen);
                walk(entry.getValue(), depth + 1, s, seen);
                if (s.distance) return;
            }
            return;
        }
        Class<?> cls = o.getClass();
        if (cls.isArray()) {
            int len = Array.getLength(o);
            for (int i = 0; i < len && !s.distance; i++) {
                walk(Array.get(o, i), depth + 1, s, seen);
            }
            return;
        }
        String pkg = cls.getName();
        if (pkg.startsWith("java.") || pkg.startsWith("android.") || pkg.startsWith("androidx.")) {
            return;
        }
        for (Class<?> c = cls; c != null && c != Object.class && !s.distance; c = c.getSuperclass()) {
            for (Field f : cachedInstanceFields(c)) {
                if (s.distance) break;
                try {
                    walk(f.get(o), depth + 1, s, seen);
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
