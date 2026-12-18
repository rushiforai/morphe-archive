package app.morphe.extension.miuicamera;

import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Filters the beauty-panel item list before the panel fragment reads it.
 *
 * The panel (com.android.camera.fragment.Y.initView) builds one fragment per item type via
 * a switch that only knows the numeric types in {@code HANDLED} plus named HAL scenes.
 * ComponentRunningShine can also emit numeric types with no case there (e.g. "1", the
 * legacy 3D-beauty tab added when the device lacks the Xiaomi smooth-beauty vendor tag),
 * which used to crash the panel with "unknown beauty type".
 *
 * Filtering here (at the list setter, ComponentRunningShine.f0) keeps the data list and
 * the fragment list index-aligned, which Y.mt / the pager adapter rely on. Items whose
 * type cannot be read are kept (fail-open to original behavior); named (HAL scene) types
 * are always kept.
 */
public final class BeautyCompat {
    private static final String TAG = "MiuiCamPort";
    private static final Set<String> HANDLED = new HashSet<>(Arrays.asList(
            "2", "4", "5", "7", "8", "9", "10", "11", "14", "16", "17", "18", "19", "20", "21"));
    private static final Set<String> LOGGED = new HashSet<>();

    private BeautyCompat() {
    }

    public static List<Object> filterItems(List<Object> items) {
        if (items == null) {
            return null;
        }
        List<Object> out = new ArrayList<>(items.size());
        for (Object item : items) {
            String type = readType(item);
            if (type != null && isNumeric(type) && !HANDLED.contains(type)) {
                if (LOGGED.add(type)) {
                    Log.i(TAG, "beauty type skipped (no fragment case): " + type);
                }
                continue;
            }
            out.add(item);
        }
        return out;
    }

    private static boolean isNumeric(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Bounds-checked replacement for the pager adapter's {@code w(pos)} (dex field "i" is
     * the fragment list). Returns null out of range instead of throwing IndexOutOfBounds;
     * callers that dereference the result without a count guard are patched separately.
     */
    public static Object fragmentAt(Object adapter, int pos) {
        Object list = fieldValue(adapter, "i");
        if (!(list instanceof List)) {
            return null;
        }
        List<?> fragments = (List<?>) list;
        if (pos < 0 || pos >= fragments.size()) {
            return null;
        }
        return fragments.get(pos);
    }

    /**
     * True when the beauty fragment's pager has a current fragment (adapter field "k",
     * pager field "j"). Used to skip the container-animation callback when the panel has
     * no fragments, instead of dereferencing w(currentItem) on an empty list. Any
     * reflection failure answers false (skip), which only loses an animation tick.
     */
    public static boolean hasCurrentFragment(Object beautyFragment) {
        try {
            Object adapter = fieldValue(beautyFragment, "k");
            Object pager = fieldValue(beautyFragment, "j");
            if (adapter == null || pager == null) {
                return false;
            }
            Object current = pager.getClass().getMethod("getCurrentItem").invoke(pager);
            return current instanceof Integer && fragmentAt(adapter, (Integer) current) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object fieldValue(Object target, String name) {
        if (target == null) {
            return null;
        }
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field field = cls.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (Throwable ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    private static String readType(Object item) {
        if (item == null) {
            return null;
        }
        // Dex field name is "r" (jadx shows f26818r); try both, fail-open via null.
        String[] names = {"r", "f26818r"};
        for (String name : names) {
            Class<?> cls = item.getClass();
            while (cls != null) {
                try {
                    Field field = cls.getDeclaredField(name);
                    field.setAccessible(true);
                    Object value = field.get(item);
                    return value instanceof String ? (String) value : null;
                } catch (Throwable ignored) {
                    cls = cls.getSuperclass();
                }
            }
        }
        return null;
    }
}
