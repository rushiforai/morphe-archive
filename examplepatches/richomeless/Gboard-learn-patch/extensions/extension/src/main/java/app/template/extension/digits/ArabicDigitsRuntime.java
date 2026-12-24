package app.template.extension.digits;

import android.content.Context;
import android.view.View;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Swaps the digits of the Arabic keyboard: the key shows and types the Western digit (9) and the
 * Arabic-Indic digit (٩) becomes the first long-press alternative, instead of the other way round.
 *
 * Gboard defines every key as a SoftKeyDef (actionDefs + labels). A digit key of the Arabic layout
 * has PRESS data "٩" and LONG_PRESS data "9,⁹"; a letter key of the top row has LONG_PRESS data
 * "٩,9" with a "٩" hint label; the symbols key is labelled "٣٢١؟". When a key view is bound
 * (SoftKeyView.c), this runtime returns a copy of the definition with those pairs swapped, so the
 * label, the typed text and the long-press popup all follow. The original definition is never
 * touched, so turning the setting off (the switch on the "LW patch" screen) brings the original
 * digits back from the next keyboard opening.
 *
 * The field names of SoftKeyDef / ActionDef / KeyData are the obfuscated ones of Gboard 18.8.3,
 * like the rest of this bundle. Everything is reflective and guarded: any mismatch returns the
 * original definition, so a changed Gboard keeps its own digits instead of crashing.
 */
public final class ArabicDigitsRuntime {
    private static final String SETTING_FILE = "arabic_digits_western.txt";

    // Swapped copies, keyed by the original definition, so binding the same key again is cheap
    // and the view keeps seeing the same object.
    private static final Map<Object, Object> SWAPPED =
            Collections.synchronizedMap(new WeakHashMap<>());
    // Definitions already known not to be digit keys.
    private static final Map<Object, Boolean> NOT_DIGITS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean cachedEnabled = true;
    private static volatile long cachedAtMs = 0;

    private ArabicDigitsRuntime() {
    }

    /** Hooked at the start of SoftKeyView.c(SoftKeyDef): returns the definition to bind. */
    public static Object onBind(Object view, Object def) {
        if (def == null) {
            return null;
        }
        try {
            if (!isEnabled(((View) view).getContext())) {
                return def;
            }
            Object swapped = SWAPPED.get(def);
            if (swapped != null) {
                return swapped;
            }
            if (NOT_DIGITS.containsKey(def)) {
                return def;
            }
            swapped = swap(def);
            if (swapped == null) {
                NOT_DIGITS.put(def, Boolean.TRUE);
                return def;
            }
            SWAPPED.put(def, swapped);
            return swapped;
        } catch (Throwable t) {
            return def;
        }
    }

    /** The switch on the "LW patch" screen. On unless the user turned it off. */
    public static boolean isEnabled(Context context) {
        long now = System.currentTimeMillis();
        if (now - cachedAtMs < 1000) {
            return cachedEnabled;
        }
        boolean enabled = true;
        try {
            File file = new File(context.getFilesDir(), SETTING_FILE);
            if (file.isFile()) {
                byte[] bytes = new byte[8];
                int read;
                try (FileInputStream in = new FileInputStream(file)) {
                    read = in.read(bytes);
                }
                if (read > 0) {
                    enabled = bytes[0] != '0';
                }
            }
        } catch (Throwable ignored) {
            // An unreadable setting means the default: on.
        }
        cachedEnabled = enabled;
        cachedAtMs = now;
        return enabled;
    }

    public static void setEnabled(Context context, boolean enabled) {
        try {
            File file = new File(context.getFilesDir(), SETTING_FILE);
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write((enabled ? "1" : "0").getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
            // The switch simply will not stick.
        }
        cachedEnabled = enabled;
        cachedAtMs = System.currentTimeMillis();
    }

    // ---- The swap ----

    /**
     * A copy of the definition with Western digits first, or null when this key has no
     * Arabic-Indic / Western digit pair to swap.
     */
    private static Object swap(Object def) throws Exception {
        List<?> actionDefs = (List<?>) field(def, "f");
        Object press = null;
        Object longPress = null;
        for (Object actionDef : actionDefs) {
            String action = ((Enum<?>) field(actionDef, "c")).name();
            if ("PRESS".equals(action)) {
                press = actionDef;
            } else if ("LONG_PRESS".equals(action)) {
                longPress = actionDef;
            }
        }
        List<?> longDatas = longPress == null
                ? java.util.Collections.emptyList() : (List<?>) field(longPress, "d");
        String longFirst = longDatas.isEmpty() ? null : keyDataText(longDatas.get(0));
        String pressText = null;
        if (press != null) {
            List<?> pressDatas = (List<?>) field(press, "d");
            if (!pressDatas.isEmpty()) {
                pressText = keyDataText(pressDatas.get(0));
            }
        }

        boolean digitKey = isArabicIndicDigit(pressText)
                && westernOf(pressText).equals(longFirst);
        boolean letterKey = isArabicIndicDigit(longFirst) && longDatas.size() > 1
                && westernOf(longFirst).equals(keyDataText(longDatas.get(1)));
        // The symbols key has no long press; its "٣٢١؟" text sits in the labels or in one of
        // the two string fields, so check all three before giving up on this key.
        List<?> labels = (List<?>) field(def, "g");
        boolean symbolsKey = isSymbolsText(field(def, "k")) || isSymbolsText(field(def, "l"));
        for (Object label : labels) {
            if (isSymbolsText(label)) {
                symbolsKey = true;
                break;
            }
        }
        if (!digitKey && !letterKey && !symbolsKey) {
            return null;
        }

        // New action definitions with the digit pair swapped.
        List<Object> newActionDefs = new ArrayList<>();
        for (Object actionDef : actionDefs) {
            if (actionDef == press && digitKey) {
                newActionDefs.add(copyActionDef(actionDef,
                        replaceKeyData((List<?>) field(actionDef, "d"), 0, longFirst), null));
            } else if (actionDef == longPress && digitKey) {
                newActionDefs.add(copyActionDef(actionDef,
                        replaceKeyData((List<?>) field(actionDef, "d"), 0, pressText),
                        replaceLabel((List<?>) field(actionDef, "n"), 0, pressText)));
            } else if (actionDef == longPress && letterKey) {
                List<Object> datas = new ArrayList<>((List<?>) field(actionDef, "d"));
                Collections.swap(datas, 0, 1);
                List<Object> popupLabels = new ArrayList<>((List<?>) field(actionDef, "n"));
                if (popupLabels.size() > 1) {
                    Collections.swap(popupLabels, 0, 1);
                }
                newActionDefs.add(copyActionDef(actionDef, datas, popupLabels));
            } else {
                newActionDefs.add(actionDef);
            }
        }

        // Labels: the digit itself, the letter-key hint and the symbols key.
        List<Object> newLabels = new ArrayList<>();
        for (Object label : labels) {
            String text = label == null ? null : label.toString();
            if (isArabicIndicDigit(text)) {
                newLabels.add(westernOf(text));
            } else if (text != null && text.contains("٣٢١؟")) {
                newLabels.add(text.replace("٣٢١؟", "؟123"));
            } else {
                newLabels.add(label);
            }
        }

        Constructor<?> constructor = def.getClass().getConstructor(
                int.class, int.class, immutableListClass(), immutableListClass(), int[].class,
                immutableListClass(), int[].class, String.class, String.class,
                field(def, "m").getClass(), field(def, "n").getClass(),
                int.class, int.class, int.class,
                boolean.class, boolean.class, boolean.class,
                float.class, int.class, int.class);
        return constructor.newInstance(
                field(def, "d"), field(def, "e"),
                immutableCopy(newActionDefs), immutableCopy(newLabels),
                field(def, "h"), field(def, "i"), field(def, "j"),
                westernSymbols(field(def, "k")), westernSymbols(field(def, "l")),
                field(def, "m"), field(def, "n"),
                field(def, "o"), field(def, "p"), field(def, "q"),
                field(def, "r"), field(def, "s"), field(def, "t"),
                field(def, "u"), field(def, "v"), field(def, "w"));
    }

    private static Object copyActionDef(Object actionDef, List<Object> keyDatas,
                                        List<Object> popupLabels) throws Exception {
        Constructor<?> constructor = actionDef.getClass().getConstructor(
                field(actionDef, "c").getClass(), immutableListClass(),
                boolean.class, boolean.class, int.class,
                boolean.class, boolean.class, boolean.class,
                int.class, int.class, String.class,
                immutableListClass(), int[].class, boolean.class);
        return constructor.newInstance(
                field(actionDef, "c"), immutableCopy(keyDatas),
                field(actionDef, "e"), field(actionDef, "f"), field(actionDef, "g"),
                field(actionDef, "h"), field(actionDef, "i"), field(actionDef, "j"),
                field(actionDef, "k"), field(actionDef, "l"), field(actionDef, "m"),
                popupLabels == null ? field(actionDef, "n") : immutableCopy(popupLabels),
                field(actionDef, "o"), field(actionDef, "p"));
    }

    /** A copy of the key-data list with the text of one entry replaced. */
    private static List<Object> replaceKeyData(List<?> keyDatas, int index, String text)
            throws Exception {
        List<Object> copy = new ArrayList<>(keyDatas);
        Object keyData = copy.get(index);
        Constructor<?> constructor = keyData.getClass().getConstructor(
                int.class, field(keyData, "d").getClass(), Object.class, int.class);
        copy.set(index, constructor.newInstance(
                field(keyData, "c"), field(keyData, "d"), text, field(keyData, "g")));
        return copy;
    }

    private static List<Object> replaceLabel(List<?> labels, int index, String text) {
        List<Object> copy = new ArrayList<>(labels);
        if (index < copy.size()) {
            copy.set(index, text);
        }
        return copy;
    }

    private static String keyDataText(Object keyData) throws Exception {
        Object data = field(keyData, "e");
        return data instanceof String ? (String) data : null;
    }

    private static boolean isSymbolsText(Object text) {
        return text != null && text.toString().contains("٣٢١؟");
    }

    private static Object westernSymbols(Object text) {
        return isSymbolsText(text) ? text.toString().replace("٣٢١؟", "؟123") : text;
    }

    private static boolean isArabicIndicDigit(String text) {
        return text != null && text.length() == 1
                && text.charAt(0) >= '٠' && text.charAt(0) <= '٩';
    }

    private static String westernOf(String arabicIndic) {
        return String.valueOf((char) ('0' + (arabicIndic.charAt(0) - '٠')));
    }

    // ---- Reflection helpers (Gboard 18.8.3 obfuscated names) ----

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static Class<?> immutableListClass() throws Exception {
        // Guava's ImmutableList, obfuscated as wyx in Gboard 18.8.3.
        return Class.forName("wyx");
    }

    /** ImmutableList.copyOf(iterable), obfuscated as wyx.j in Gboard 18.8.3. */
    private static Object immutableCopy(List<Object> items) throws Exception {
        Method copyOf = immutableListClass().getMethod("j", Iterable.class);
        return copyOf.invoke(null, items);
    }
}
