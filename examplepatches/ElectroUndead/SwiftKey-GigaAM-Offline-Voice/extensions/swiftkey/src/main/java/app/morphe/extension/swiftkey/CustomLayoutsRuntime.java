package app.morphe.extension.swiftkey;

import android.app.Application;
import android.content.res.Resources;
import android.util.Log;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Dynamically registers custom keyboard layouts (ported from 4PDA 7.1.6.30 mod)
 * as separate entries in SwiftKey's layout enum and language layout chooser,
 * without replacing any built-in layouts.
 */
public final class CustomLayoutsRuntime {
    private static final String TAG = "SwiftKeyCustomLayouts";

    private static final class Spec {
        final String id;
        final String enumName;
        final String key;
        final boolean isRussian;

        Spec(String id, String enumName, String key, boolean isRussian) {
            this.id = id;
            this.enumName = enumName;
            this.key = key;
            this.isRussian = isRussian;
        }
    }

    private static final Spec[] SPECS = new Spec[] {
        // Russian (standard)
        new Spec("ru_jazzuri", "CUSTOM_RU_JAZZURI", "custom_ru_jazzuri", true),
        new Spec("ru_chyk", "CUSTOM_RU_CHYK", "custom_ru_chyk", true),
        new Spec("ru_llerik", "CUSTOM_RU_LLERIK", "custom_ru_llerik", true),
        new Spec("ru_4row", "CUSTOM_RU_4ROW", "custom_ru_4row", true),
        new Spec("ru_kirhe_ruen", "CUSTOM_RU_KIRHE_RUEN", "custom_ru_kirhe_ruen", true),
        new Spec("ru_srow", "CUSTOM_RU_SROW", "custom_ru_srow", true),
        new Spec("ru_fullpc", "CUSTOM_RU_FULLPC", "custom_ru_fullpc", true),
        // Russian (with cursor arrows < > around spacebar, from Tanh mod)
        new Spec("ru_win_arr", "CUSTOM_RU_WIN_ARR", "custom_ru_win_arr", true),
        new Spec("ru_lim_arr", "CUSTOM_RU_LIM_ARR", "custom_ru_lim_arr", true),
        new Spec("ru_kirhe_ruen_arr", "CUSTOM_RU_KIRHE_RUEN_ARR", "custom_ru_kirhe_ruen_arr", true),
        new Spec("ru_jazzuri_arr", "CUSTOM_RU_JAZZURI_ARR", "custom_ru_jazzuri_arr", true),
        new Spec("ru_chyk_arr", "CUSTOM_RU_CHYK_ARR", "custom_ru_chyk_arr", true),
        new Spec("ru_llerik_arr", "CUSTOM_RU_LLERIK_ARR", "custom_ru_llerik_arr", true),
        new Spec("ru_4row_arr", "CUSTOM_RU_4ROW_ARR", "custom_ru_4row_arr", true),
        new Spec("ru_srow_arr", "CUSTOM_RU_SROW_ARR", "custom_ru_srow_arr", true),
        // English (standard)
        new Spec("en_chyk", "CUSTOM_EN_CHYK", "custom_en_chyk", false),
        new Spec("en_llerik", "CUSTOM_EN_LLERIK", "custom_en_llerik", false),
        new Spec("en_kirhe_enru", "CUSTOM_EN_KIRHE_ENRU", "custom_en_kirhe_enru", false),
        new Spec("en_srow", "CUSTOM_EN_SROW", "custom_en_srow", false),
        new Spec("en_fullpc", "CUSTOM_EN_FULLPC", "custom_en_fullpc", false),
        // English (with cursor arrows < > around spacebar, from Tanh mod)
        new Spec("en_qwerty_arr", "CUSTOM_EN_QWERTY_ARR", "custom_en_qwerty_arr", false),
        new Spec("en_kirhe_enru_arr", "CUSTOM_EN_KIRHE_ENRU_ARR", "custom_en_kirhe_enru_arr", false),
        new Spec("en_chyk_arr", "CUSTOM_EN_CHYK_ARR", "custom_en_chyk_arr", false),
        new Spec("en_llerik_arr", "CUSTOM_EN_LLERIK_ARR", "custom_en_llerik_arr", false),
        new Spec("en_srow_arr", "CUSTOM_EN_SROW_ARR", "custom_en_srow_arr", false),
    };

    private static final List<Object> ruLayouts = new ArrayList<>();
    private static final List<Object> enLayouts = new ArrayList<>();
    private static final List<Object> allCustom = new ArrayList<>();
    private static Object russianTemplate;
    private static Object englishTemplate;
    private static Class<?> enumClass;
    private static volatile boolean resolved = false;

    private CustomLayoutsRuntime() {}

    /**
     * Called at the end of SwiftKey's layout enum <clinit> right before storing $VALUES.
     * Appends all custom layout enum instances cloned from RUSSIAN_WIN / QWERTY.
     */
    public static Object[] extendLayouts(Object[] existing) {
        if (existing == null || existing.length == 0) {
            return existing;
        }
        try {
            enumClass = existing.getClass().getComponentType();
            for (Object o : existing) {
                if (o instanceof Enum<?>) {
                    String n = ((Enum<?>) o).name();
                    if ("RUSSIAN_WIN".equals(n)) {
                        russianTemplate = o;
                    } else if ("QWERTY".equals(n)) {
                        englishTemplate = o;
                    }
                }
            }
            if (russianTemplate == null || englishTemplate == null) {
                Log.w(TAG, "Templates not found: ru=" + russianTemplate + " en=" + englishTemplate);
                return existing;
            }

            // Find any constructor on the enum class (all call super(String, int))
            Constructor<?> bestCtor = null;
            for (Constructor<?> c : enumClass.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length >= 2 && pt[0] == String.class && pt[1] == int.class) {
                    if (bestCtor == null || pt.length < bestCtor.getParameterTypes().length) {
                        bestCtor = c;
                    }
                }
            }
            if (bestCtor == null) {
                Log.w(TAG, "No suitable enum constructor found on " + enumClass);
                return existing;
            }
            bestCtor.setAccessible(true);
            Class<?>[] paramTypes = bestCtor.getParameterTypes();

            // Find the string key field on the layout enum (value == "russian" on RUSSIAN_WIN)
            Field keyField = null;
            List<Field> instanceFields = new ArrayList<>();
            for (Field f : enumClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                instanceFields.add(f);
                if (f.getType() == String.class) {
                    Object val = f.get(russianTemplate);
                    if ("russian".equals(val)) {
                        keyField = f;
                    }
                }
            }

            Object[] extended = (Object[]) Array.newInstance(enumClass, existing.length + SPECS.length);
            System.arraycopy(existing, 0, extended, 0, existing.length);

            ruLayouts.clear();
            enLayouts.clear();
            allCustom.clear();

            for (int i = 0; i < SPECS.length; i++) {
                Spec spec = SPECS[i];
                Object tpl = spec.isRussian ? russianTemplate : englishTemplate;
                Object[] args = new Object[paramTypes.length];
                args[0] = spec.enumName;
                args[1] = existing.length + i;
                for (int p = 2; p < paramTypes.length; p++) {
                    Class<?> pt = paramTypes[p];
                    if (pt == int.class) args[p] = 0;
                    else if (pt == boolean.class) args[p] = false;
                    else if (pt == long.class) args[p] = 0L;
                    else if (pt == double.class) args[p] = 0.0;
                    else if (pt == float.class) args[p] = 0.0f;
                    else if (pt == short.class) args[p] = (short) 0;
                    else if (pt == byte.class) args[p] = (byte) 0;
                    else if (pt == char.class) args[p] = (char) 0;
                    else args[p] = null;
                }
                Object inst = bestCtor.newInstance(args);
                for (Field f : instanceFields) {
                    f.set(inst, f.get(tpl));
                }
                if (keyField != null) {
                    keyField.set(inst, spec.key);
                }
                extended[existing.length + i] = inst;
                allCustom.add(inst);
                if (spec.isRussian) {
                    ruLayouts.add(inst);
                } else {
                    enLayouts.add(inst);
                }
            }
            Log.i(TAG, "Registered " + SPECS.length + " custom layouts (total=" + extended.length + ")");
            return extended;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to extend layout enum", t);
            return existing;
        }
    }

    /**
     * Resolves R.string and R.raw IDs for all custom layouts once an Application context is available.
     */
    public static synchronized void ensureResolved() {
        if (resolved || allCustom.isEmpty() || russianTemplate == null || enumClass == null) {
            return;
        }
        try {
            Application app = getCurrentApplication();
            if (app == null) {
                return;
            }
            Resources res = app.getResources();
            String pkg = app.getPackageName();

            // Discover which int fields hold title (R.string), standard/compact/pc (R.raw)
            // by inspecting RUSSIAN_WIN's own resource IDs.
            Field titleField = null;
            Field stdField = null;
            Field compactField = null;
            Field pcField = null;

            for (Field f : enumClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != int.class) continue;
                f.setAccessible(true);
                int val = f.getInt(russianTemplate);
                if ((val >>> 24) != 0x7f) continue;
                try {
                    String typeName = res.getResourceTypeName(val);
                    String entryName = res.getResourceEntryName(val);
                    if ("string".equals(typeName) && titleField == null) {
                        titleField = f;
                    } else if ("raw".equals(typeName) && entryName.startsWith("keyboard_layout_")) {
                        if (entryName.endsWith("_compact")) {
                            compactField = f;
                        } else if (entryName.endsWith("_pc")) {
                            pcField = f;
                        } else {
                            stdField = f;
                        }
                    }
                } catch (Resources.NotFoundException ignored) {
                }
            }

            if (titleField == null || stdField == null) {
                Log.w(TAG, "Could not identify layout resource fields: title=" + titleField + " std=" + stdField);
                return;
            }

            int okCount = 0;
            for (int i = 0; i < SPECS.length && i < allCustom.size(); i++) {
                Spec spec = SPECS[i];
                Object inst = allCustom.get(i);
                int titleId = res.getIdentifier("custom_layout_" + spec.id, "string", pkg);
                int stdId = res.getIdentifier("keyboard_layout_custom_" + spec.id, "raw", pkg);
                int compactId = res.getIdentifier("keyboard_layout_custom_" + spec.id + "_compact", "raw", pkg);
                int pcId = res.getIdentifier("keyboard_layout_custom_" + spec.id + "_pc", "raw", pkg);

                if (titleId != 0) titleField.setInt(inst, titleId);
                if (stdId != 0) stdField.setInt(inst, stdId);
                if (compactField != null && compactId != 0) compactField.setInt(inst, compactId);
                if (pcField != null && pcId != 0) pcField.setInt(inst, pcId);
                if (titleId != 0 && stdId != 0) okCount++;
            }
            resolved = true;
            Log.i(TAG, "Resolved resource IDs for " + okCount + "/" + SPECS.length + " custom layouts");
        } catch (Throwable t) {
            Log.e(TAG, "Failed to resolve custom layout resource IDs", t);
        }
    }

    /**
     * Called from SwiftKey's layout chooser before Collections.unmodifiableList(list).
     * Adds Russian custom layouts to Russian packs and English custom layouts to English packs.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void appendCustomLayouts(ArrayList list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        ensureResolved();
        if (allCustom.isEmpty()) {
            return;
        }
        boolean hasRussian = false;
        boolean hasQwerty = false;
        for (Object item : list) {
            if (item instanceof Enum<?>) {
                String n = ((Enum<?>) item).name();
                if ("RUSSIAN_WIN".equals(n) || "RUSSIAN_COMPACT".equals(n)) {
                    hasRussian = true;
                } else if ("QWERTY".equals(n)) {
                    hasQwerty = true;
                }
            }
        }
        if (hasRussian) {
            for (Object custom : ruLayouts) {
                if (!list.contains(custom)) {
                    list.add(custom);
                }
            }
        }
        if (hasQwerty) {
            for (Object custom : enLayouts) {
                if (!list.contains(custom)) {
                    list.add(custom);
                }
            }
        }
    }

    /**
     * Returns true when a 0x09 (LayoutSwitchingKey) label represents the Kirhe
     * RU/EN language toggle button ("En" or "Ru"). Used by CustomLayoutsPatch
     * to wire SwiftKey's native LANGUAGE_NEXT (-3) switch action onto the key
     * without affecting stock icon_LayoutSwitchingKey keys.
     */
    public static boolean isKirheLangSwitchLabel(String label) {
        return "En".equals(label) || "Ru".equals(label);
    }

    /**
     * Scale factor applied to the rendered main-label drawable for single ASCII
     * digit keys (0-9) via SwiftKey's Lvc0/k.g(float, label) wrapper, AFTER
     * Ls70/x.t(...) has already grouped all row keys (including "-") into the
     * same shared font-size group (Lsd0/h). Returning 1.0f leaves non-digit keys
     * untouched without isolating "-" in its own group.
     */
    public static float digitScaleFactor(String bottomLabel) {
        if (bottomLabel != null && bottomLabel.length() == 1) {
            char c = bottomLabel.charAt(0);
            if (c >= '0' && c <= '9') {
                return 0.78f;
            }
        }
        return 1.0f;
    }

    private static Object getUnsafe() throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field f = unsafeClass.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return f.get(null);
    }

    private static Application getCurrentApplication() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method m = at.getMethod("currentApplication");
            return (Application) m.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
