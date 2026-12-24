package app.morphe.extension.swiftkey;

import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.InflaterInputStream;

/**
 * Dynamically registers custom keyboard layouts (ported from 4PDA 7.1.6.30 mod)
 * as separate entries in SwiftKey's layout enum and language layout chooser,
 * without replacing any built-in layouts.
 */
public final class CustomLayoutsRuntime {
    private static final String TAG = "SwiftKeyCustomLayouts";

    /** Patched to return true by CustomLayoutsPatch when the Morphe patch is enabled. */
    public static boolean isPatchEnabled() {
        return false;
    }

    private static final class Spec {
        final String id;
        final String enumName;
        final String key;
        final String title;
        final boolean isRussian;

        Spec(String id, String enumName, String key, String title, boolean isRussian) {
            this.id = id;
            this.enumName = enumName;
            this.key = key;
            this.title = title;
            this.isRussian = isRussian;
        }
    }

    /** Public descriptor of a layout slot that can be overridden via Mod settings. */
    public static final class LayoutSlot {
        public final String entryName;
        public final String displayName;

        public LayoutSlot(String entryName, String displayName) {
            this.entryName = entryName;
            this.displayName = displayName;
        }
    }

    private static final Spec[] SPECS = new Spec[] {
        // Russian (standard)
        new Spec("ru_jazzuri", "CUSTOM_RU_JAZZURI", "custom_ru_jazzuri", "Jazzuri (RU)", true),
        new Spec("ru_chyk", "CUSTOM_RU_CHYK", "custom_ru_chyk", "Kureichyk 9 keys (RU)", true),
        new Spec("ru_llerik", "CUSTOM_RU_LLERIK", "custom_ru_llerik", "Llerik 8 keys (RU)", true),
        new Spec("ru_4row", "CUSTOM_RU_4ROW", "custom_ru_4row", "4-row (RU)", true),
        new Spec("ru_kirhe_ruen", "CUSTOM_RU_KIRHE_RUEN", "custom_ru_kirhe_ruen", "Kirhe (RU+EN)", true),
        new Spec("ru_kirhe", "CUSTOM_RU_KIRHE", "custom_ru_kirhe", "Kirhe (RU)", true),
        new Spec("ru_srow", "CUSTOM_RU_SROW", "custom_ru_srow", "Symbols row (RU)", true),
        new Spec("ru_fullpc", "CUSTOM_RU_FULLPC", "custom_ru_fullpc", "PC layout (RU)", true),
        // Russian (with cursor arrows < > around spacebar, from Tanh mod)
        new Spec("ru_win_arr", "CUSTOM_RU_WIN_ARR", "custom_ru_win_arr", "Russian (arrows)", true),
        new Spec("ru_lim_arr", "CUSTOM_RU_LIM_ARR", "custom_ru_lim_arr", "Russian compact (arrows)", true),
        new Spec("ru_kirhe_ruen_arr", "CUSTOM_RU_KIRHE_RUEN_ARR", "custom_ru_kirhe_ruen_arr", "Kirhe RU+EN (arrows)", true),
        new Spec("ru_kirhe_arr", "CUSTOM_RU_KIRHE_ARR", "custom_ru_kirhe_arr", "Kirhe RU (arrows)", true),
        new Spec("ru_jazzuri_arr", "CUSTOM_RU_JAZZURI_ARR", "custom_ru_jazzuri_arr", "Jazzuri (arrows)", true),
        new Spec("ru_chyk_arr", "CUSTOM_RU_CHYK_ARR", "custom_ru_chyk_arr", "Kureichyk 9 keys (arrows)", true),
        new Spec("ru_llerik_arr", "CUSTOM_RU_LLERIK_ARR", "custom_ru_llerik_arr", "Llerik 8 keys (arrows)", true),
        new Spec("ru_4row_arr", "CUSTOM_RU_4ROW_ARR", "custom_ru_4row_arr", "4-row RU (arrows)", true),
        new Spec("ru_srow_arr", "CUSTOM_RU_SROW_ARR", "custom_ru_srow_arr", "Symbols row RU (arrows)", true),
        // English (standard)
        new Spec("en_chyk", "CUSTOM_EN_CHYK", "custom_en_chyk", "Kureichyk (EN)", false),
        new Spec("en_llerik", "CUSTOM_EN_LLERIK", "custom_en_llerik", "Llerik (EN)", false),
        new Spec("en_kirhe_enru", "CUSTOM_EN_KIRHE_ENRU", "custom_en_kirhe_enru", "Kirhe (EN+RU)", false),
        new Spec("en_kirhe", "CUSTOM_EN_KIRHE", "custom_en_kirhe", "Kirhe (EN)", false),
        new Spec("en_srow", "CUSTOM_EN_SROW", "custom_en_srow", "Symbols Row (EN)", false),
        new Spec("en_fullpc", "CUSTOM_EN_FULLPC", "custom_en_fullpc", "Full PC (EN)", false),
        // English (with cursor arrows < > around spacebar, from Tanh mod)
        new Spec("en_qwerty_arr", "CUSTOM_EN_QWERTY_ARR", "custom_en_qwerty_arr", "QWERTY (arrows)", false),
        new Spec("en_kirhe_enru_arr", "CUSTOM_EN_KIRHE_ENRU_ARR", "custom_en_kirhe_enru_arr", "Kirhe EN+RU (arrows)", false),
        new Spec("en_kirhe_arr", "CUSTOM_EN_KIRHE_ARR", "custom_en_kirhe_arr", "Kirhe EN (arrows)", false),
        new Spec("en_chyk_arr", "CUSTOM_EN_CHYK_ARR", "custom_en_chyk_arr", "Kureichyk EN (arrows)", false),
        new Spec("en_llerik_arr", "CUSTOM_EN_LLERIK_ARR", "custom_en_llerik_arr", "Llerik EN (arrows)", false),
        new Spec("en_srow_arr", "CUSTOM_EN_SROW_ARR", "custom_en_srow_arr", "Symbols Row EN (arrows)", false),
    };

    private static final String OVERRIDES_DIR_NAME = "custom_layouts";
    private static final int MAX_LAYOUT_BYTES = 2 * 1024 * 1024;
    private static volatile File overridesDir;
    private static volatile Set<String> overrideEntryNames = Collections.emptySet();
    private static volatile boolean overridesInitialized = false;
    private static volatile String previewEntryName = null;
    private static volatile byte[] previewBytes = null;
    private static volatile long previewStamp = 0L;
    private static volatile WeakReference<Object> layoutCacheRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> layoutReloaderRef = new WeakReference<>(null);
    private static volatile String layoutReloadMethodName = null;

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
            refreshOverrides(app);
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

    public static void registerLayoutCache(Object cacheMap) {
        if (cacheMap != null) {
            layoutCacheRef = new WeakReference<>(cacheMap);
            Log.i(TAG, "Registered in-memory layout cache: " + cacheMap.getClass().getName());
        }
    }

    public static void registerLayoutReloader(Object reloader, String methodName) {
        if (reloader != null && methodName != null && !methodName.isEmpty()) {
            layoutReloaderRef = new WeakReference<>(reloader);
            layoutReloadMethodName = methodName;
            Log.i(TAG, "Registered layout reloader: " + reloader.getClass().getName() + "." + methodName + "()");
        }
    }

    /**
     * Clears SwiftKey's in-memory keyboard layout cache and triggers its native
     * layout reloader so live preview switches and saved edits apply instantly.
     */
    public static boolean clearLayoutCachesAndReload() {
        boolean cleared = false;
        boolean reloaded = false;
        try {
            Object cache = layoutCacheRef.get();
            if (cache instanceof Map<?, ?>) {
                ((Map<?, ?>) cache).clear();
                cleared = true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to clear layout cache map", t);
        }
        try {
            Object reloader = layoutReloaderRef.get();
            String mName = layoutReloadMethodName;
            if (reloader != null && mName != null) {
                Method m = reloader.getClass().getDeclaredMethod(mName);
                m.setAccessible(true);
                m.invoke(reloader);
                reloaded = true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to invoke native layout reloader", t);
        }
        Log.i(TAG, "clearLayoutCachesAndReload: cleared=" + cleared + " reloaded=" + reloaded);
        return cleared || reloaded;
    }

    /**
     * Temporarily binds SwiftKey's layout loader to the given layout bytes while
     * the Layout Studio test field is active, without changing user settings.
     */
    public static synchronized void setTestPreview(String entryName, byte[] bytes) {
        if (entryName == null || entryName.isEmpty() || bytes == null || bytes.length == 0) {
            clearTestPreview();
            return;
        }
        previewEntryName = entryName;
        previewBytes = bytes;
        previewStamp = System.nanoTime();
    }

    public static synchronized void clearTestPreview() {
        boolean hadPreview = (previewEntryName != null || previewBytes != null);
        previewEntryName = null;
        previewBytes = null;
        previewStamp = System.nanoTime();
        if (hadPreview) {
            try {
                Object cache = layoutCacheRef.get();
                if (cache instanceof Map<?, ?>) {
                    ((Map<?, ?>) cache).clear();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isSpecialLayoutEntry(String entryName) {
        return entryName.startsWith("keyboard_layout_symbols")
                || entryName.startsWith("keyboard_layout_phone");
    }

    private static boolean shouldSubstitutePreview(String entryName) {
        String target = previewEntryName;
        byte[] bytes = previewBytes;
        if (target == null || bytes == null || entryName == null) {
            return false;
        }
        if (!entryName.startsWith("keyboard_layout_")) {
            return false;
        }
        boolean targetSpecial = isSpecialLayoutEntry(target);
        boolean reqSpecial = isSpecialLayoutEntry(entryName);
        if (targetSpecial || reqSpecial) {
            return entryName.equals(target) || entryName.startsWith(target + "_");
        }
        return true;
    }

    private static String safeEntryName(Resources res, int resId) {
        if (res == null || resId == 0) return null;
        try {
            return res.getResourceEntryName(resId);
        } catch (Resources.NotFoundException e) {
            return null;
        }
    }

    /**
     * Hooked into SwiftKey's raw layout stream wrapper (<init>(int, Resources)).
     * Returns the active Layout Studio test preview if bound, otherwise a user-imported
     * layout file if present, otherwise falls back to Resources.openRawResource(resId).
     */
    public static InputStream openLayoutResource(Resources res, int resId) {
        try {
            String entryName = safeEntryName(res, resId);
            byte[] pBytes = previewBytes;
            if (pBytes != null && shouldSubstitutePreview(entryName)) {
                Log.i(TAG, "Serving Layout Studio test preview: " + previewEntryName + " for " + entryName);
                return new ByteArrayInputStream(pBytes);
            }
            File overrideFile = findOverrideFileForResId(res, resId);
            if (overrideFile != null) {
                Log.i(TAG, "Loading user layout override: " + overrideFile.getName());
                return new FileInputStream(overrideFile);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open user layout override for resId=0x" + Integer.toHexString(resId), t);
        }
        return res.openRawResource(resId);
    }

    /**
     * Hooked at the end of SwiftKey's raw layout stream wrapper (<init>).
     * When a Layout Studio test preview or user override is active for resId, returns a
     * distinct cache key that changes whenever the content changes so SwiftKey reloads it immediately.
     */
    public static long resolveLayoutCacheKey(Resources res, int resId, long stockKey) {
        try {
            String entryName = safeEntryName(res, resId);
            String pName = previewEntryName;
            byte[] pBytes = previewBytes;
            if (pName != null && pBytes != null && shouldSubstitutePreview(entryName)) {
                long hash = 0x4C53505600000000L; // "LSPV"
                hash ^= ((long) pName.hashCode() & 0xffffffffL) << 16;
                hash ^= previewStamp * 131L;
                hash ^= pBytes.length * 31L;
                return hash == stockKey ? hash ^ 1L : hash;
            }
            File overrideFile = findOverrideFileForResId(res, resId);
            if (overrideFile != null) {
                long hash = 0x4C4F565200000000L; // "LOVR"
                hash ^= ((long) overrideFile.getName().hashCode() & 0xffffffffL) << 16;
                hash ^= overrideFile.lastModified() * 131L;
                hash ^= overrideFile.length() * 31L;
                return hash == stockKey ? hash ^ 1L : hash;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to compute override cache key for resId=0x" + Integer.toHexString(resId), t);
        }
        return stockKey;
    }

    private static File findOverrideFileForResId(Resources res, int resId) {
        ensureOverridesInitialized(null);
        Set<String> names = overrideEntryNames;
        File dir = overridesDir;
        if (dir == null || names.isEmpty() || res == null || resId == 0) {
            return null;
        }
        String entryName;
        try {
            entryName = res.getResourceEntryName(resId);
        } catch (Resources.NotFoundException e) {
            return null;
        }
        if (entryName == null || !names.contains(entryName)) {
            return null;
        }
        File f = new File(dir, entryName + ".json");
        return f.isFile() && f.length() > 0 ? f : null;
    }

    private static void ensureOverridesInitialized(Context context) {
        if (overridesInitialized && overridesDir != null) {
            return;
        }
        Context ctx = context != null ? context : getCurrentApplication();
        if (ctx != null) {
            refreshOverrides(ctx);
        }
    }

    public static synchronized File getOverridesDir(Context context) {
        Context base = context != null ? context : getCurrentApplication();
        if (base == null) return overridesDir;
        Context app = base.getApplicationContext() != null ? base.getApplicationContext() : base;
        Context storage = app.createDeviceProtectedStorageContext();
        File dir = new File(storage.getFilesDir(), OVERRIDES_DIR_NAME);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        overridesDir = dir;
        return dir;
    }

    public static synchronized void refreshOverrides(Context context) {
        File dir = getOverridesDir(context);
        if (dir == null || !dir.isDirectory()) {
            overrideEntryNames = Collections.emptySet();
            overridesInitialized = true;
            return;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            overrideEntryNames = Collections.emptySet();
            overridesInitialized = true;
            return;
        }
        Set<String> names = new HashSet<>();
        for (File f : files) {
            if (f.isFile() && f.length() > 0 && f.getName().endsWith(".json")) {
                String n = f.getName();
                names.add(n.substring(0, n.length() - 5));
            }
        }
        overrideEntryNames = Collections.unmodifiableSet(names);
        overridesInitialized = true;
    }

    public static List<LayoutSlot> getLayoutSlots() {
        List<LayoutSlot> slots = new ArrayList<>(SPECS.length + 2);
        // Put the most commonly customized Kirhe arrow layouts first for quick selection.
        slots.add(new LayoutSlot("keyboard_layout_custom_ru_kirhe_arr", "Kirhe RU (arrows)"));
        slots.add(new LayoutSlot("keyboard_layout_custom_en_kirhe_arr", "Kirhe EN (arrows)"));
        slots.add(new LayoutSlot("keyboard_layout_custom_ru_kirhe_ruen_arr", "Kirhe RU+EN (arrows)"));
        slots.add(new LayoutSlot("keyboard_layout_custom_en_kirhe_enru_arr", "Kirhe EN+RU (arrows)"));
        slots.add(new LayoutSlot("keyboard_layout_custom_ru_kirhe", "Kirhe (RU)"));
        slots.add(new LayoutSlot("keyboard_layout_custom_en_kirhe", "Kirhe (EN)"));
        Set<String> added = new HashSet<>();
        for (LayoutSlot s : slots) added.add(s.entryName);
        for (Spec spec : SPECS) {
            String entry = "keyboard_layout_custom_" + spec.id;
            if (added.add(entry)) {
                slots.add(new LayoutSlot(entry, spec.title));
            }
        }
        slots.add(new LayoutSlot("keyboard_layout_standard_russian_win", "Russian (stock)"));
        slots.add(new LayoutSlot("keyboard_layout_standard_qwerty", "QWERTY (stock)"));
        slots.add(new LayoutSlot("keyboard_layout_symbols", "123 (symbols & digits)"));
        slots.add(new LayoutSlot("keyboard_layout_symbols_alt", "#+= (extra symbols)"));
        slots.add(new LayoutSlot("keyboard_layout_phone", I18n.tr("Цифровой блок", "Number pad", "Bloque numérico")));
        return slots;
    }

    /**
     * Attempts to infer the target raw resource entry name from a file name such as
     * "keyboard_layout_custom_ru_kirhe_arr.json". Returns null if the name does not look
     * like a SwiftKey keyboard layout resource.
     */
    public static String inferEntryNameFromFileName(String fileName) {
        if (fileName == null) return null;
        String base = fileName;
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (slash >= 0) base = base.substring(slash + 1);
        base = base.trim().toLowerCase(Locale.US);
        if (base.endsWith(".json")) {
            base = base.substring(0, base.length() - 5);
        }
        if (!base.startsWith("keyboard_layout_") || base.length() <= "keyboard_layout_".length()) {
            return null;
        }
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_')) {
                return null;
            }
        }
        return base;
    }

    public static String displayNameForEntry(String entryName) {
        if (entryName == null) return "";
        for (LayoutSlot slot : getLayoutSlots()) {
            if (slot.entryName.equals(entryName)) {
                return slot.displayName;
            }
        }
        if (entryName.endsWith("_compact")) {
            String base = entryName.substring(0, entryName.length() - 8);
            String baseTitle = displayNameForEntry(base);
            if (!baseTitle.equals(base)) return baseTitle + " (compact)";
        } else if (entryName.endsWith("_pc")) {
            String base = entryName.substring(0, entryName.length() - 3);
            String baseTitle = displayNameForEntry(base);
            if (!baseTitle.equals(base)) return baseTitle + " (PC)";
        }
        return entryName;
    }

    /**
     * Validates that the payload is a non-empty zlib-compressed SwiftKey binary layout file.
     */
    public static boolean validateLayoutBytes(byte[] data) {
        if (data == null || data.length < 16 || data.length > MAX_LAYOUT_BYTES) {
            return false;
        }
        try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(data))) {
            byte[] buf = new byte[1024];
            int total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 8 * 1024 * 1024) return false;
            }
            return total >= 32;
        } catch (Throwable t) {
            return false;
        }
    }

    public static synchronized boolean saveOverride(Context context, String entryName, byte[] data) {
        if (entryName == null || entryName.isEmpty() || !validateLayoutBytes(data)) {
            return false;
        }
        File dir = getOverridesDir(context);
        if (dir == null) return false;
        File target = new File(dir, entryName + ".json");
        File tmp = new File(dir, entryName + ".json.tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(data);
            out.flush();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to write layout override " + entryName, t);
            tmp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            Log.w(TAG, "Could not remove old override " + target);
        }
        if (!tmp.renameTo(target)) {
            tmp.delete();
            return false;
        }
        refreshOverrides(context);
        Log.i(TAG, "Saved layout override: " + entryName + " (" + data.length + " bytes)");
        return true;
    }

    public static synchronized boolean deleteOverride(Context context, String entryName) {
        File dir = getOverridesDir(context);
        if (dir == null || entryName == null) return false;
        File target = new File(dir, entryName + ".json");
        boolean ok = !target.exists() || target.delete();
        refreshOverrides(context);
        Log.i(TAG, "Removed layout override: " + entryName + " ok=" + ok);
        return ok;
    }

    public static synchronized List<String> listOverrides(Context context) {
        refreshOverrides(context);
        List<String> result = new ArrayList<>(overrideEntryNames);
        Collections.sort(result);
        return result;
    }

    public static synchronized boolean hasOverride(Context context, String entryName) {
        if (entryName == null || entryName.isEmpty()) return false;
        refreshOverrides(context);
        return overrideEntryNames.contains(entryName);
    }

    /**
     * Reads the active bytes for the given layout slot: returns the imported override
     * if present, otherwise reads the built-in raw resource from the APK.
     */
    public static byte[] readLayoutBytes(Context context, String entryName) {
        if (entryName == null || entryName.isEmpty()) return null;
        Context ctx = context != null ? context : getCurrentApplication();
        if (ctx == null) return null;
        File dir = getOverridesDir(ctx);
        if (dir != null) {
            File override = new File(dir, entryName + ".json");
            if (override.isFile() && override.length() > 0 && override.length() <= MAX_LAYOUT_BYTES) {
                try (FileInputStream in = new FileInputStream(override)) {
                    return readAllBytes(in, MAX_LAYOUT_BYTES);
                } catch (Throwable t) {
                    Log.w(TAG, "Failed to read layout override " + entryName + ", falling back to raw", t);
                }
            }
        }
        return readBuiltInLayoutBytes(ctx, entryName);
    }

    /** Reads the original built-in raw layout resource from the APK (ignoring user overrides). */
    public static byte[] readBuiltInLayoutBytes(Context context, String entryName) {
        if (entryName == null || entryName.isEmpty()) return null;
        Context ctx = context != null ? context : getCurrentApplication();
        if (ctx == null) return null;
        try {
            Resources res = ctx.getResources();
            int resId = res.getIdentifier(entryName, "raw", ctx.getPackageName());
            if (resId == 0) {
                Log.w(TAG, "Raw resource not found for export: " + entryName);
                return null;
            }
            try (InputStream in = res.openRawResource(resId)) {
                return readAllBytes(in, MAX_LAYOUT_BYTES);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to read raw layout resource " + entryName, t);
            return null;
        }
    }

    private static byte[] readAllBytes(InputStream in, int maxBytes) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return out.toByteArray();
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
