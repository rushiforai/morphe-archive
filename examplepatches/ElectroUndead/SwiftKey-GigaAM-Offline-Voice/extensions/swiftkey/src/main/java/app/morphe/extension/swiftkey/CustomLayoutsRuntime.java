package app.morphe.extension.swiftkey;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.Log;

import app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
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

    /** Short human-readable explanation of a layout for pickers in Theme Studio and Layout Studio. */
    public static String describeLayout(String keyOrEntryName) {
        if (keyOrEntryName == null) return "";
        String k = keyOrEntryName.toLowerCase(Locale.ROOT);
        if (k.contains("kirhe_tufi")) {
            return I18n.tr("Клавиша En/Ru, обе стрелки справа от пробела · допсимволы Kirhe",
                    "En/Ru language key, < > arrows on right + Kirhe hints (Tufi)",
                    "Tecla En/Ru, flechas < > a la derecha + símbolos Kirhe (Tufi)");
        }
        if (k.contains("kirhe_ruen_arr") || k.contains("kirhe_enru_arr")) {
            return I18n.tr("Клавиша En/Ru и стрелки по бокам пробела",
                    "Cursor arrows < > next to spacebar + combined RU+EN hints",
                    "Flechas < > junto al espacio + símbolos RU+EN");
        }
        if (k.contains("kirhe_arr")) {
            return I18n.tr("Стрелки < > рядом с пробелом и расширенные допсимволы Kirhe",
                    "Cursor arrows < > next to spacebar + extended Kirhe hints",
                    "Flechas < > junto al espacio + símbolos Kirhe");
        }
        if (k.contains("kirhe_ruen") || k.contains("kirhe_enru")) {
            return I18n.tr("Совмещённые RU+EN допсимволы по долгому нажатию",
                    "Combined RU+EN long-press secondary characters",
                    "Símbolos combinados RU+EN al mantener pulsado");
        }
        if (k.contains("kirhe")) {
            return I18n.tr("Расширенные допсимволы по долгому нажатию (Kirhe)",
                    "Extended long-press symbols and punctuation (Kirhe)",
                    "Símbolos ampliados al mantener pulsado (Kirhe)");
        }
        if (k.contains("win_arr") || k.contains("qwerty_arr")) {
            return I18n.tr("Классическая раскладка со стрелками < > рядом с пробелом",
                    "Classic layout with cursor arrows < > next to spacebar",
                    "Diseño clásico con flechas < > junto al espacio");
        }
        if (k.contains("lim_arr")) {
            return I18n.tr("Компактная русская со стрелками < > рядом с пробелом",
                    "Compact Russian layout with cursor arrows < > next to spacebar",
                    "Ruso compacto con flechas < > junto al espacio");
        }
        if (k.contains("jazzuri")) {
            return k.contains("_arr")
                    ? I18n.tr("Авторская Jazzuri со стрелками < > и удобной пунктуацией",
                            "Custom Jazzuri layout with < > arrows and quick punctuation",
                            "Diseño Jazzuri con flechas < > y puntuación rápida")
                    : I18n.tr("Авторская раскладка Jazzuri с удобной пунктуацией",
                            "Custom Jazzuri layout with quick punctuation",
                            "Diseño Jazzuri con puntuación rápida");
        }
        if (k.contains("chyk")) {
            return k.contains("_arr")
                    ? I18n.tr("Крупные клавиши (9 в ряду, Курейчик) со стрелками < >",
                            "Large keys (9 per row, Kureichyk) with < > arrows",
                            "Teclas grandes (9 por fila) con flechas < >")
                    : I18n.tr("Крупные клавиши (9 в ряду, Курейчик) — легче попадать",
                            "Large keys (9 per row, Kureichyk) — easier to tap",
                            "Teclas grandes (9 por fila) — más fáciles de pulsar");
        }
        if (k.contains("llerik")) {
            return k.contains("_arr")
                    ? I18n.tr("Сверхкрупные клавиши (8 в ряду, Llerik) со стрелками < >",
                            "Extra-large keys (8 per row, Llerik) with < > arrows",
                            "Teclas extra grandes (8 por fila) con flechas < >")
                    : I18n.tr("Сверхкрупные клавиши (8 в ряду, Llerik)",
                            "Extra-large keys (8 per row, Llerik)",
                            "Teclas extra grandes (8 por fila, Llerik)");
        }
        if (k.contains("4row")) {
            return k.contains("_arr")
                    ? I18n.tr("4-рядная русская раскладка со стрелками < >",
                            "4-row compact Russian layout with < > arrows",
                            "Diseño ruso de 4 filas con flechas < >")
                    : I18n.tr("4-рядная русская раскладка (компактнее по высоте)",
                            "4-row compact Russian layout",
                            "Diseño ruso compacto de 4 filas");
        }
        if (k.contains("srow")) {
            return k.contains("_arr")
                    ? I18n.tr("Дополнительный ряд символов над буквами + стрелки < >",
                            "Extra symbols row above letters + < > arrows",
                            "Fila extra de símbolos + flechas < >")
                    : I18n.tr("Дополнительный ряд символов прямо над буквами",
                            "Extra symbols row right above letter keys",
                            "Fila extra de símbolos encima de las letras");
        }
        if (k.contains("fullpc")) {
            return I18n.tr("Полноценная ПК-раскладка с цифрами и знаками",
                    "Full desktop PC-style layout with numbers and symbols",
                    "Diseño completo estilo PC con números y símbolos");
        }
        if (k.contains("symbols_top_row")) return I18n.tr("Цифры в один ряд над знаками", "Digits above symbols", "Dígitos sobre signos");
        if (k.contains("phone")) return I18n.tr("Поля ввода номера телефона", "Phone number fields", "Campos de teléfono");
        if (k.contains("symbols_alt") || k.contains("symbols_secondary") || k.contains("symbols2")) {
            return I18n.tr("Вторая страница спецсимволов ({&=)",
                    "Second symbols page ({&=)",
                    "Segunda página de símbolos ({&=)");
        }
        if (k.contains("symbols")) {
            return I18n.tr("Знаки и цифровой блок в три столбца",
                    "Main numbers & punctuation page (123)",
                    "Página principal de números y signos (123)");
        }
        if (k.contains("numpad") || k.contains("number")) {
            return I18n.tr("Цифровой блок (Numpad)", "Numeric keypad (Numpad)", "Teclado numérico");
        }
        if (k.contains("standard_russian_limited")) {
            return I18n.tr("Стандартная русская (компактная, без Ё/Ъ на верхнем слое)",
                    "Stock Russian compact layout",
                    "Ruso estándar compacto");
        }
        if (k.contains("standard_russian")) {
            return I18n.tr("Стандартная русская раскладка SwiftKey",
                    "Stock SwiftKey Russian layout",
                    "Ruso estándar de SwiftKey");
        }
        if (k.contains("qwerty")) {
            return I18n.tr("Стандартная английская раскладка QWERTY",
                    "Stock English QWERTY layout",
                    "Inglés QWERTY estándar");
        }
        return "";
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
        new Spec("ru_kirhe_tufi_arr", "CUSTOM_RU_KIRHE_TUFI_ARR", "custom_ru_kirhe_tufi_arr", "Kirhe Custom Tufi RU (arrows)", true),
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
        new Spec("en_kirhe_tufi_arr", "CUSTOM_EN_KIRHE_TUFI_ARR", "custom_en_kirhe_tufi_arr", "Kirhe Custom Tufi EN (arrows)", false),
        new Spec("en_chyk_arr", "CUSTOM_EN_CHYK_ARR", "custom_en_chyk_arr", "Kureichyk EN (arrows)", false),
        new Spec("en_llerik_arr", "CUSTOM_EN_LLERIK_ARR", "custom_en_llerik_arr", "Llerik EN (arrows)", false),
        new Spec("en_srow_arr", "CUSTOM_EN_SROW_ARR", "custom_en_srow_arr", "Symbols Row EN (arrows)", false),
    };

    private static final String OVERRIDES_DIR_NAME = "custom_layouts";
    private static final String ACTIVE_SET = "active_set";
    private static final int MAX_LAYOUT_BYTES = 2 * 1024 * 1024;
    private static volatile File overridesDir;
    private static volatile Set<String> overrideEntryNames = Collections.emptySet();
    private static volatile boolean overridesInitialized = false;
    private static volatile String previewEntryName = null;
    private static volatile String lastLetterLayoutEntry = null;

    public static String getActiveLetterLayoutEntry(Context context) {
        return previewLetterEntry(context, app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime.getActiveBoundLayoutPreset());
    }

    public static String previewLetterEntry(Context context, String preset) {
        String e = lastLetterLayoutEntry;
        if (e == null || e.isEmpty()) {
            String saved = context.getSharedPreferences("layout_preview", Context.MODE_PRIVATE).getString("letter", "");
            e = saved != null && !saved.isEmpty() && context.getResources().getIdentifier(saved, "raw", context.getPackageName()) != 0
                    ? saved : "keyboard_layout_standard_russian_win";
        }
        Resources res = context.getResources();
        int id = resolveThemeBoundLayoutResId(res, e, preset);
        return id == 0 ? e : res.getResourceEntryName(id);
    }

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
        return digitScaleFactor(bottomLabel, null);
    }

    public static float digitScaleFactor(String bottomLabel, String topHint) {
        if (bottomLabel != null && bottomLabel.length() == 1) {
            char c = bottomLabel.charAt(0);
            if (c >= '0' && c <= '9') {
                // Keys with a top hint (e.g. Kirhe/Tufi number row with @ № $₽...) bypass SwiftKey's
                // 0.65f non-stacked wrapper and enter StackedLabels at full scale; 0.70f keeps digits
                // visually matched to main letter height without clipping their bottom edge.
                boolean hasTopHint = topHint != null && !topHint.isEmpty();
                return hasTopHint ? 0.70f : 0.78f;
            }
            if (c == '.') {
                // Without a top hint ("?!" hidden when Long-press symbols is off),
                // SwiftKey auto-fits the lone "." glyph to the key box and blows it
                // up into a giant solid circle. Scale it back to a normal period size.
                boolean hasVisibleTopHint = topHint != null && !topHint.isEmpty()
                        && app.morphe.extension.swiftkey.mods.settings.ModSettings.stockTopTextEnabled();
                if (!hasVisibleTopHint) {
                    return 0.26f;
                }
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
            return entryName.equals(target) || entryName.equals(target + "_compact") || entryName.equals(target + "_pc");
        }
        return true;
    }

    private static boolean isDigitRow(SwiftKeyLayoutCodec.Row row) {
        if (row == null || row.keys.size() < 10) return false;
        for (int i = 0; i < 10; i++) {
            if (!Integer.toString((i + 1) % 10).equals(row.keys.get(i).label)) return false;
        }
        return true;
    }

    private static InputStream forKeyboard(String entry, InputStream source) throws IOException {
        if (entry == null) return source;
        boolean custom = entry.startsWith("keyboard_layout_custom_");
        if (!entry.contains("_kirhe") && !custom) return source;
        byte[] bytes;
        try (InputStream in = source) { bytes = readAllBytes(in, MAX_LAYOUT_BYTES); }
        try {
            SwiftKeyLayoutCodec.Layout layout = SwiftKeyLayoutCodec.parseZlib(bytes);
            boolean changed = entry.contains("_kirhe") && SwiftKeyLayoutCodec.optionalizeNumberRow(layout);
            // SwiftKey's "Number row" switch is in charge of the digit row for custom layouts too:
            // hide the row when it is off and force it visible when it is on.
            changed |= applyNumberRow(layout);
            // SwiftKey's "Long-press symbols" switch is in charge of corner hints for custom layouts too:
            // strip baked-in key hints when the master switch is off (long-press actions stay intact).
            changed |= applyHintsVisibility(layout);
            // SwiftKey's "Accented characters" switch appends diacritics to letter long-press popups.
            changed |= applyAllAccents(layout);
            if (changed) bytes = SwiftKeyLayoutCodec.serializeZlib(layout);
        } catch (IOException ignored) { /* Preserve layouts in unsupported formats. */ }
        return new ByteArrayInputStream(bytes);
    }

    private static String safeEntryName(Resources res, int resId) {
        if (res == null || resId == 0) return null;
        try {
            return res.getResourceEntryName(resId);
        } catch (Resources.NotFoundException e) {
            return null;
        }
    }

    public static synchronized void invalidateBoundLayoutCache() {
        try {
            Object cache = layoutCacheRef.get();
            if (cache instanceof Map<?, ?>) {
                ((Map<?, ?>) cache).clear();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int resolveThemeBoundLayoutResId(Resources res, String entryName, String preset) {
        if (res == null || entryName == null || entryName.isEmpty() || isSpecialLayoutEntry(entryName)) {
            return 0;
        }
        if (!entryName.startsWith("keyboard_layout_")) return 0;
        if ("none".equals(preset)) return 0;
        if (preset == null || preset.isEmpty()) return 0;
        String lower = entryName.toLowerCase(Locale.ROOT);
        boolean isRu = lower.contains("russian") || lower.contains("_ru_");
        boolean isEn = !isRu && (lower.contains("qwerty") || lower.contains("_en_") || lower.contains("english"));
        if (!isRu && !isEn) return 0;
        if (isManualYielded(isRu, preset)) return 0;
        if (hasSwitchedAwayFromBoundBase(isRu, lower, preset)) return 0;

        String rawBase;
        if ("stock".equals(preset)) {
            rawBase = isRu ? "keyboard_layout_standard_russian_limited" : "keyboard_layout_standard_qwerty";
        } else if ("win_arr".equals(preset)) {
            rawBase = isRu ? "keyboard_layout_custom_ru_win_arr" : "keyboard_layout_custom_en_qwerty_arr";
        } else if ("kirhe_ruen_arr".equals(preset)) {
            rawBase = isRu ? "keyboard_layout_custom_ru_kirhe_ruen_arr" : "keyboard_layout_custom_en_kirhe_enru_arr";
        } else {
            rawBase = "keyboard_layout_custom_" + (isRu ? "ru_" : "en_") + preset;
        }
        if (lower.endsWith("_compact")) rawBase += "_compact";
        else if (lower.endsWith("_pc")) rawBase += "_pc";

        Application app = getCurrentApplication();
        String pkg = app != null ? app.getPackageName() : null;
        if (pkg == null) return 0;
        int id = res.getIdentifier(rawBase, "raw", pkg);
        if (id == 0 && (rawBase.endsWith("_compact") || rawBase.endsWith("_pc"))) {
            id = res.getIdentifier(rawBase.replace("_compact", "").replace("_pc", ""), "raw", pkg);
        }
        return id;
    }

    private static final java.util.WeakHashMap<android.view.View, Integer> cards = new java.util.WeakHashMap<>();
    static final String MANUAL_OVERRIDE_ANY = "*";
    private static volatile String manualRu, manualEn;
    private static volatile String boundBaseRu, boundBaseEn;
    private static volatile boolean manualLoaded;

    private static android.content.SharedPreferences manualPrefs() {
        Application app = getCurrentApplication();
        if (app == null) return null;
        try {
            return app.createDeviceProtectedStorageContext()
                    .getSharedPreferences("layout_preview", Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void ensureManualLoaded() {
        if (!manualLoaded) {
            android.content.SharedPreferences p = manualPrefs();
            if (p != null) {
                manualRu = p.getString("manual_ru_override", null);
                manualEn = p.getString("manual_en_override", null);
                boundBaseRu = p.getString("bound_base_ru", null);
                boundBaseEn = p.getString("bound_base_en", null);
                manualLoaded = true;
            }
        }
    }

    private static String getManualOverride(boolean isRu) {
        ensureManualLoaded();
        return isRu ? manualRu : manualEn;
    }

    public static boolean isManualYielded(boolean isRu, String preset) {
        if (preset == null || preset.isEmpty()) return false;
        String manual = getManualOverride(isRu);
        return MANUAL_OVERRIDE_ANY.equals(manual) || preset.equals(manual);
    }

    public static void markManualLayoutSelection(String entryName) {
        if (entryName == null || entryName.isEmpty()) return;
        String lower = entryName.toLowerCase(Locale.ROOT);
        if (lower.contains("_ru_") || lower.contains("russian")) {
            setManualOverride(true, MANUAL_OVERRIDE_ANY);
            invalidateBoundLayoutCache();
        } else if (lower.contains("_en_") || lower.contains("qwerty") || lower.contains("english")) {
            setManualOverride(false, MANUAL_OVERRIDE_ANY);
            invalidateBoundLayoutCache();
        }
    }

    private static boolean hasSwitchedAwayFromBoundBase(boolean isRu, String normalizedEntry, String preset) {
        ensureManualLoaded();
        String base = isRu ? boundBaseRu : boundBaseEn;
        if (base == null || base.isEmpty()) {
            if (isRu) boundBaseRu = normalizedEntry;
            else boundBaseEn = normalizedEntry;
            android.content.SharedPreferences p = manualPrefs();
            if (p != null) {
                p.edit().putString(isRu ? "bound_base_ru" : "bound_base_en", normalizedEntry).apply();
            }
            return false;
        }
        if (!base.equals(normalizedEntry)) {
            Log.i(TAG, "Manual layout switch detected (" + base + " -> " + normalizedEntry + "), yielding theme-bound preset=" + preset);
            setManualOverride(isRu, MANUAL_OVERRIDE_ANY);
            return true;
        }
        return false;
    }

    private static void setManualOverride(boolean isRu, String preset) {
        if (isRu) manualRu = preset;
        else manualEn = preset;
        manualLoaded = true;
        android.content.SharedPreferences p = manualPrefs();
        if (p != null) {
            p.edit().putString(isRu ? "manual_ru_override" : "manual_en_override", preset).apply();
        }
    }

    public static void rememberCard(android.view.View tile, int id) {
        cards.put(tile, id);
    }

    public static void resetManualCards() {
        manualRu = manualEn = null;
        boundBaseRu = boundBaseEn = null;
        manualLoaded = true;
        android.content.SharedPreferences p = manualPrefs();
        if (p != null) {
            p.edit()
                    .remove("manual_ru_override")
                    .remove("manual_en_override")
                    .remove("bound_base_ru")
                    .remove("bound_base_en")
                    .apply();
        }
    }

    public static void bindLayoutClick(android.view.View tile, android.view.View.OnClickListener original) {
        Integer id = cards.remove(tile);
        String name = id == null ? null : safeEntryName(tile.getResources(), id);
        if (name == null || original == null) {
            tile.setOnClickListener(original);
            return;
        }
        tile.setOnClickListener(v -> {
            markManualLayoutSelection(name);
            original.onClick(v);
            Log.i(TAG, "Selected layout tile: " + name);
        });
    }

    private static boolean numberRowVisible() {
        return app.morphe.extension.swiftkey.mods.settings.ModSettings.stockNumberRowEnabled();
    }

    private static boolean hintsVisible() {
        return app.morphe.extension.swiftkey.mods.settings.ModSettings.stockTopTextEnabled();
    }

    public static android.net.Uri versionCard(android.net.Uri uri) {
        return uri.buildUpon()
                .appendQueryParameter("modRows", (numberRowVisible() ? "2-on" : "2-off") + (hintsVisible() ? "-h1" : "-h0"))
                .build();
    }

    /** Strips baked-in corner hints when SwiftKey's "Long-press symbols" master switch is off. */
    public static boolean applyHintsVisibility(SwiftKeyLayoutCodec.Layout layout) {
        if (layout == null || hintsVisible()) return false;
        boolean changed = false;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                if (key.hint != null && !key.hint.isEmpty() && !key.hint.startsWith("icon_")) {
                    key.hint = null;
                    changed = true;
                }
            }
        }
        return changed;
    }

    /** Appends standard diacritic characters to letter long-press popups when enabled in SwiftKey. */
    public static boolean applyAllAccents(SwiftKeyLayoutCodec.Layout layout) {
        if (layout == null || !app.morphe.extension.swiftkey.mods.settings.ModSettings.stockAllAccentsEnabled()) {
            return false;
        }
        return applyAllAccentsForce(layout);
    }

    /** Package/test helper: appends diacritics to letter keys without touching existing order. */
    public static boolean applyAllAccentsForce(SwiftKeyLayoutCodec.Layout layout) {
        if (layout == null) return false;
        boolean changed = false;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                if (key.label == null || key.label.length() != 1) continue;
                String accents = diacriticsFor(Character.toLowerCase(key.label.charAt(0)));
                if (accents == null) continue;
                String merged = mergeLongPressTokens(key.longPress, accents);
                if (!merged.equals(key.longPress)) {
                    key.longPress = merged;
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static String diacriticsFor(char lower) {
        switch (lower) {
            case 'a': return "à á â ä æ ã å ā ă ą";
            case 'c': return "ç ć č";
            case 'd': return "ď đ";
            case 'e': return "è é ê ë ē ė ę ě";
            case 'g': return "ğ ġ";
            case 'i': return "ì í î ï ī į";
            case 'k': return "ķ";
            case 'l': return "ł ľ ĺ ļ";
            case 'n': return "ñ ń ň ņ";
            case 'o': return "ò ó ô ö õ ø ō ő œ";
            case 'r': return "ř ŕ";
            case 's': return "ß ś š ş";
            case 't': return "ť ţ";
            case 'u': return "ù ú û ü ū ů ű ų";
            case 'w': return "ŵ";
            case 'y': return "ý ÿ";
            case 'z': return "ž ź ż";
            case 'е': return "ё є ѣ";
            case 'и': return "й і ї ѝ";
            case 'г': return "ґ ғ";
            case 'к': return "қ";
            case 'о': return "ө";
            case 'у': return "ў ү ұ";
            case 'н': return "ң";
            case 'х': return "ҳ";
            case 'ь': return "ъ";
            case 'ъ': return "ь";
            default: return null;
        }
    }

    private static String mergeLongPressTokens(String existing, String extra) {
        java.util.LinkedHashSet<String> tokens = new java.util.LinkedHashSet<>();
        if (existing != null && !existing.trim().isEmpty()) {
            for (String t : existing.trim().split("\\s+")) {
                if (!t.isEmpty()) tokens.add(t);
            }
        }
        for (String t : extra.split("\\s+")) {
            if (!t.isEmpty()) tokens.add(t);
        }
        StringBuilder sb = new StringBuilder();
        for (String t : tokens) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(t);
        }
        return sb.toString();
    }

    /** Applies SwiftKey's own "Number row" switch to a parsed layout; returns true if changed. */
    private static boolean applyNumberRow(SwiftKeyLayoutCodec.Layout layout) {
        if (layout.rows.size() >= 4 && isDigitRow(layout.rows.get(0))) {
            SwiftKeyLayoutCodec.Row top = layout.rows.get(0);
            if (!numberRowVisible()) {
                layout.rows.remove(0);
                return true;
            }
            if (top.flags != 0) {
                top.flags = 0;
                return true;
            }
        }
        return false;
    }

    private static InputStream cardStream(String entry, InputStream source) throws IOException {
        byte[] bytes;
        try (InputStream in = source) { bytes = readAllBytes(in, MAX_LAYOUT_BYTES); }
        try {
            boolean custom = entry.contains("_kirhe") || entry.startsWith("keyboard_layout_custom_");
            if (custom) {
                SwiftKeyLayoutCodec.Layout layout = SwiftKeyLayoutCodec.parseZlib(bytes);
                boolean changed = entry.contains("_kirhe") && SwiftKeyLayoutCodec.optionalizeNumberRow(layout);
                changed |= applyNumberRow(layout);
                changed |= applyHintsVisibility(layout);
                changed |= applyAllAccents(layout);
                if (changed) bytes = SwiftKeyLayoutCodec.serializeZlib(layout);
            }
        } catch (IOException ignored) { /* Preserve unknown formats. */ }
        return new ByteArrayInputStream(bytes);
    }

    // Only the thumbnail producer marks its synchronous resource load. Never share
    // that state with the live keyboard, which can reload on a different thread.
    private static final ThreadLocal<Integer> cardResource = new ThreadLocal<>();

    public static void beginLayoutCard(int id) {
        cardResource.set(id);
    }

    public static void endLayoutCard() {
        cardResource.remove();
    }

    private static boolean isLayoutCard(int id) {
        Integer marked = cardResource.get();
        return marked != null && marked == id;
    }

    /**
     * Hooked into SwiftKey's raw layout stream wrapper (<init>(int, Resources)).
     * Returns the active Layout Studio test preview if bound, otherwise resolve the theme slot first,
     * then use its imported file or its original resource. Cache keys follow the same order.
     */
    public static synchronized InputStream openLayoutResource(Resources res, int resId) {
        try {
            boolean card = isLayoutCard(resId);
            String entryName = safeEntryName(res, resId);
            if (!card && entryName != null && !entryName.isEmpty() && !isSpecialLayoutEntry(entryName)
                    && (entryName.startsWith("keyboard_layout_") || entryName.startsWith("custom_"))) {
                boolean changed = !entryName.equals(lastLetterLayoutEntry);
                lastLetterLayoutEntry = entryName;
                if (changed) {
                    Application previewApp = getCurrentApplication();
                    if (previewApp != null && previewBytes == null) {
                        try {
                            previewApp.getSharedPreferences("layout_preview", Context.MODE_PRIVATE).edit().putString("letter", entryName).apply();
                        } catch (IllegalStateException ignored) { /* device still locked */ }
                    }
                    app.morphe.extension.swiftkey.mods.theme.ThemeStudioScreen.notifyActiveLayoutChanged();
                }
            }
            byte[] pBytes = card ? null : previewBytes;
            if (pBytes != null && shouldSubstitutePreview(entryName)) {
                Log.i(TAG, "Serving Layout Studio test preview: " + previewEntryName + " for " + entryName);
                return forKeyboard(previewEntryName, new ByteArrayInputStream(pBytes));
            }
            int boundResId = card ? 0 : resolveThemeBoundLayoutResId(res, entryName,
                    app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime.getActiveBoundLayoutPreset());
            int effectiveId = boundResId != 0 ? boundResId : resId;
            File overrideFile = findOverrideFileForResId(res, effectiveId);
            if (card && entryName != null && !isSpecialLayoutEntry(entryName)) {
                return cardStream(entryName, overrideFile == null ? res.openRawResource(resId) : new FileInputStream(overrideFile));
            }
            if (overrideFile != null) {
                Log.i(TAG, "Loading user layout override: " + overrideFile.getName());
                return forKeyboard(safeEntryName(res, effectiveId), new FileInputStream(overrideFile));
            }
            if (boundResId != 0 && boundResId != resId) {
                Log.i(TAG, "Serving theme-bound layout resId=0x" + Integer.toHexString(boundResId) + " for " + entryName);
                return forKeyboard(safeEntryName(res, boundResId), res.openRawResource(boundResId));
            }
            if (entryName != null && (entryName.contains("_kirhe") || entryName.startsWith("keyboard_layout_custom_"))) {
                return forKeyboard(entryName, res.openRawResource(resId));
            }
        } catch (Throwable t) {
            if (cardResource.get() != null) endLayoutCard();
            Log.e(TAG, "Failed to open user layout override for resId=0x" + Integer.toHexString(resId), t);
        }
        return res.openRawResource(resId);
    }

    /**
     * Hooked at the end of SwiftKey's raw layout stream wrapper (<init>).
     * When a Layout Studio test preview or user override is active for resId, returns a
     * distinct cache key that changes whenever the content changes so SwiftKey reloads it immediately.
     */
    public static synchronized long resolveLayoutCacheKey(Resources res, int resId, long stockKey) {
        try {
            boolean card = isLayoutCard(resId);
            String entryName = safeEntryName(res, resId);
            String pName = previewEntryName;
            byte[] pBytes = card ? null : previewBytes;
            if (pName != null && pBytes != null && shouldSubstitutePreview(entryName)) {
                long hash = 0x4C53505600000000L; // "LSPV"
                hash ^= ((long) pName.hashCode() & 0xffffffffL) << 16;
                hash ^= previewStamp * 131L;
                hash ^= pBytes.length * 31L;
                hash ^= numberRowVisible() ? 0x1A2BL : 0x1A2CL;
                hash ^= hintsVisible() ? 0x101L : 0x102L;
                return hash == stockKey ? hash ^ 1L : hash;
            }
            int boundResId = card ? 0 : resolveThemeBoundLayoutResId(res, entryName,
                    app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime.getActiveBoundLayoutPreset());
            int effectiveId = boundResId != 0 ? boundResId : resId;
            File overrideFile = findOverrideFileForResId(res, effectiveId);
            if (overrideFile != null) {
                long hash = 0x4C4F565200000000L; // "LOVR"
                hash ^= ((long) overrideFile.getName().hashCode() & 0xffffffffL) << 16;
                hash ^= overrideFile.getParentFile().getName().hashCode();
                hash ^= overrideFile.lastModified() * 131L;
                hash ^= overrideFile.length() * 31L;
                hash ^= numberRowVisible() ? 0x2B3CL : 0x2B3DL;
                hash ^= hintsVisible() ? 0x201L : 0x202L;
                return hash == stockKey ? hash ^ 1L : hash;
            }
            if (boundResId != 0 && boundResId != resId) {
                long hash = 0x54424C5900000000L; // "TBLY"
                hash ^= ((long) boundResId & 0xffffffffL) * 131L;
                hash ^= numberRowVisible() ? 0x3C4DL : 0x3C4EL;
                hash ^= hintsVisible() ? 0x301L : 0x302L;
                return hash == stockKey ? hash ^ 1L : hash;
            }
            if (entryName != null && (entryName.contains("_kirhe") || entryName.startsWith("keyboard_layout_custom_"))) {
                long hash = 0x4B524F5700000000L; // "KROW": custom layout transformed by master switches
                hash ^= ((long) entryName.hashCode() & 0xffffffffL) << 16;
                hash ^= numberRowVisible() ? 0x4D5EL : 0x4D5FL;
                hash ^= hintsVisible() ? 0x401L : 0x402L;
                if (card) hash ^= 0x7A7AL;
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
        File root = getOverridesRoot(base);
        File active = new File(root, ACTIVE_SET);
        File dir = root;
        if (active.isFile()) {
            try (InputStream in = new FileInputStream(active)) {
                byte[] bytes = readAllBytes(in, 64);
                String name = bytes == null ? "" : new String(bytes, StandardCharsets.UTF_8);
                if (name.matches("set-[a-f0-9-]{36}")) {
                    File selected = new File(root, name);
                    if (selected.isDirectory()) dir = selected;
                }
            } catch (IOException e) {
                Log.e(TAG, "Could not read active layout set", e);
            }
        }
        overridesDir = dir;
        return dir;
    }

    private static File getOverridesRoot(Context base) {
        Context app = base.getApplicationContext() != null ? base.getApplicationContext() : base;
        Context storage = app.createDeviceProtectedStorageContext();
        File dir = new File(storage.getFilesDir(), OVERRIDES_DIR_NAME);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static synchronized Map<String, byte[]> readOverrides(Context context) throws IOException {
        Map<String, byte[]> layouts = new LinkedHashMap<>();
        for (String name : listOverrides(context)) {
            try (InputStream in = new FileInputStream(new File(overridesDir, name + ".json"))) {
                byte[] layout = readAllBytes(in, MAX_LAYOUT_BYTES);
                if (layout == null) throw new IOException("Layout too large: " + name);
                layouts.put(name, layout);
            }
        }
        return layouts;
    }

    public static synchronized void replaceOverrides(Context context, Map<String, byte[]> layouts) throws IOException {
        if (layouts.isEmpty()) throw new IOException("Empty layout set");
        File previous = getOverridesDir(context);
        File root = getOverridesRoot(context);
        File staged = new File(root, "set-" + UUID.randomUUID());
        File pointer = new File(root, ACTIVE_SET);
        if (!staged.mkdir()) throw new IOException("Cannot stage layout set");
        boolean committed = false;
        File tempPointer = null;
        try {
            for (Map.Entry<String, byte[]> entry : layouts.entrySet()) {
                String name = entry.getKey();
                if (!name.equals(inferEntryNameFromFileName(name)) || !validateLayoutBytes(entry.getValue())) {
                    throw new IOException("Invalid layout: " + name);
                }
                writeSynced(new File(staged, name + ".json"), entry.getValue());
            }
            tempPointer = File.createTempFile("active-set-", ".tmp", root);
            writeSynced(tempPointer, staged.getName().getBytes(StandardCharsets.UTF_8));
            Files.move(tempPointer.toPath(), pointer.toPath(), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            committed = true;
            refreshOverrides(context);
            clearTestPreview();
        } finally {
            if (tempPointer != null) tempPointer.delete();
            if (!committed) deleteLayoutSet(staged);
            if (committed && previous != null && !previous.equals(root)) deleteLayoutSet(previous);
        }
    }

    private static void writeSynced(File file, byte[] data) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
            out.getFD().sync();
        }
    }

    private static void deleteLayoutSet(File dir) {
        File[] files = dir.listFiles();
        if (files != null) for (File file : files) file.delete();
        dir.delete();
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

    /** Raw preference key where SwiftKey stores the active layout identifier. */
    public static String readCurrentLayoutKey(Context context) {
        String[] keys = layoutKeyCandidates(context);
        return keys.length == 0 ? "" : keys[0];
    }

    private static volatile Map<String, String> layoutKeyEntries;

    private static synchronized Map<String, String> layoutKeyEntries(Context app) {
        if (layoutKeyEntries != null) return layoutKeyEntries;
        Map<String, String> map = new java.util.HashMap<>();
        try {
            ensureResolved();
            if (enumClass != null && russianTemplate != null) {
                Resources res = app.getResources();
                Field keyField = null;
                Field stdField = null;
                for (Field f : enumClass.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    if (f.getType() == String.class && keyField == null) {
                        try {
                            if ("russian".equals(f.get(russianTemplate))) keyField = f;
                        } catch (Throwable ignored) {
                        }
                    } else if (f.getType() == int.class && stdField == null) {
                        try {
                            int val = f.getInt(russianTemplate);
                            if ((val >>> 24) == 0x7f && "raw".equals(res.getResourceTypeName(val))) {
                                String entry = res.getResourceEntryName(val);
                                if (entry.startsWith("keyboard_layout_") && !entry.endsWith("_compact") && !entry.endsWith("_pc")) {
                                    stdField = f;
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (keyField != null && stdField != null) {
                    for (Object constant : enumClass.getEnumConstants()) {
                        if (constant == null) continue;
                        try {
                            Object key = keyField.get(constant);
                            int val = stdField.getInt(constant);
                            if (key instanceof String && !((String) key).isEmpty() && val != 0) {
                                map.put(((String) key).trim().toLowerCase(Locale.US), res.getResourceEntryName(val));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        layoutKeyEntries = map;
        return map;
    }

    /** Maps a SwiftKey layout identifier ("qwerty", "russian (compact)", "custom_ru_kirhe_arr", ...) to its raw resource entry. */
    public static String entryNameForLayoutKey(Context context, String key) {
        if (key == null || key.isEmpty()) return null;
        Context base = context != null ? context : getCurrentApplication();
        if (base == null) return null;
        Context app = base.getApplicationContext() != null ? base.getApplicationContext() : base;
        Resources res = app.getResources();
        String pkg = app.getPackageName();
        String lower = key.trim().toLowerCase(Locale.US);
        if (lower.startsWith("keyboard_layout_") && res.getIdentifier(lower, "raw", pkg) != 0) return lower;
        String mapped = layoutKeyEntries(app).get(lower);
        if (mapped != null && res.getIdentifier(mapped, "raw", pkg) != 0) return mapped;
        String[] candidates;
        if (lower.startsWith("custom_")) {
            candidates = new String[]{"keyboard_layout_" + lower, lower};
        } else {
            candidates = new String[]{
                    "keyboard_layout_standard_" + lower + "_win",
                    "keyboard_layout_standard_" + lower,
                    "keyboard_layout_" + lower
            };
        }
        for (String candidate : candidates) {
            if (res.getIdentifier(candidate, "raw", pkg) != 0) return candidate;
        }
        return null;
    }

    private static String[] layoutKeyCandidates(Context context) {
        Context base = context != null ? context : getCurrentApplication();
        if (base == null) return new String[0];
        Context app = base.getApplicationContext() != null ? base.getApplicationContext() : base;
        java.util.ArrayList<String> keys = new java.util.ArrayList<>();
        try {
            SharedPreferences prefs = app.getSharedPreferences(app.getPackageName() + "_preferences", Context.MODE_PRIVATE);
            // Per-language layout choice (what SwiftKey's Languages screen shows and the keyboard uses).
            String locales = prefs.getString("list_enabled_locales", "");
            if (locales != null) {
                for (String locale : locales.split(",")) {
                    String trimmed = locale.trim();
                    if (trimmed.isEmpty()) continue;
                    String k = prefs.getString(trimmed + "_layout", null);
                    if (k != null && !k.trim().isEmpty() && !keys.contains(k.trim())) keys.add(k.trim());
                }
            }
            String k = prefs.getString("pref_keyboard_layoutlist_key", null);
            if (k != null && !k.trim().isEmpty() && !keys.contains(k.trim())) keys.add(k.trim());
        } catch (Throwable ignored) {
        }
        try {
            Context storage = app.createDeviceProtectedStorageContext();
            SharedPreferences prefs = storage.getSharedPreferences("protected_prefs", Context.MODE_PRIVATE);
            for (String name : new String[]{"current_keyboard_layout", "pref_keyboard_direct_boot_layout", "pref_keyboard_layoutlist_key"}) {
                String k = prefs.getString(name, null);
                if (k != null && !k.trim().isEmpty() && !keys.contains(k.trim())) keys.add(k.trim());
            }
        } catch (Throwable ignored) {
        }
        return keys.toArray(new String[0]);
    }

    /** Entry name of the layout the user currently has selected in SwiftKey, or null if unknown. */
    public static String resolveCurrentLayoutEntry(Context context) {
        for (String key : layoutKeyCandidates(context)) {
            String entry = entryNameForLayoutKey(context, key);
            if (entry != null) return entry;
        }
        return entryNameForLayoutKey(context, "qwerty");
    }

    public static String currentLayoutDisplayName(Context context) {
        String entry = resolveCurrentLayoutEntry(context);
        return entry == null ? "" : displayNameForEntry(entry);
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
        slots.add(new LayoutSlot("keyboard_layout_symbols_top_row", I18n.tr("123 · Ряд цифр", "123 · Number row", "123 · Fila numérica")));
        slots.add(new LayoutSlot("keyboard_layout_symbols", I18n.tr("123 · Цифровой блок", "123 · Number pad", "123 · Bloque numérico")));
        slots.add(new LayoutSlot("keyboard_layout_symbols_alt", I18n.tr("{&= · Спецсимволы", "{&= · Extra symbols", "{&= · Símbolos")));
        slots.add(new LayoutSlot("keyboard_layout_phone", I18n.tr("Телефон", "Phone", "Teléfono")));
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
    public static synchronized byte[] readLayoutBytes(Context context, String entryName) {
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

    private static byte[] readAllBytes(InputStream in, int maxBytes) throws IOException {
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
