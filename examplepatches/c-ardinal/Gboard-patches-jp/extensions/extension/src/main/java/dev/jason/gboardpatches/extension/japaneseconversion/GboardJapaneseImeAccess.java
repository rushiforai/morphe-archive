package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Reflection access to Gboard's Japanese IME, kept in one place so a Gboard update changes only
 * these names. Obfuscated names are those of Gboard 18.8.3:
 * <ul>
 *   <li>SimpleJapaneseIme: d = renderer ikp, G = input connection pac, E = Context,
 *       t(ozm, boolean) = select (commit) a candidate</li>
 *   <li>ikp.c = composing renderer iko; iko.i = composing text, iko.d(CharSequence, int) = set it</li>
 *   <li>pac.gv(int) = text before the cursor</li>
 *   <li>candidate ozm: a = text, m = IME data; Mozc's data ikt.a = CandidateWord mkn,
 *       whose f = key (the candidate's reading, empty when it is the composition)</li>
 *   <li>key event ojj: a() = key code</li>
 *   <li>JapanesePrimeKeyboard.c(List, ozm, boolean) = render the candidate row</li>
 * </ul>
 */
final class GboardJapaneseImeAccess {
    static final int KEYCODE_ENTER = 66;

    private GboardJapaneseImeAccess() {
    }

    /** The composing text as Gboard last rendered it, or "" when there is none. */
    static String composing(Object ime) throws ReflectiveOperationException {
        if (ime == null) {
            return "";
        }
        Object composing = field(composer(ime), "i");
        return composing instanceof String ? (String) composing : "";
    }

    /** Shows {@code text} as the composing text, cursor at its end. */
    static void showComposing(Object ime, CharSequence text) throws ReflectiveOperationException {
        Object composer = composer(ime);
        Method method = findMethod(composer.getClass(), "d", CharSequence.class, int.class);
        method.invoke(composer, text, 1);
    }

    /** Up to {@code length} characters before the cursor (composing text included), or "". */
    static String textBeforeCursor(Object ime, int length) throws ReflectiveOperationException {
        Object connection = field(ime, "G");
        if (connection == null) {
            return "";
        }
        Method method = findMethod(connection.getClass(), "gv", int.class);
        Object text = method.invoke(connection, length);
        return text == null ? "" : text.toString();
    }

    static Context context(Object ime) {
        try {
            Object context = ime == null ? null : field(ime, "E");
            return context instanceof Context ? (Context) context : null;
        } catch (ReflectiveOperationException unavailable) {
            return null;
        }
    }

    /** Commits {@code candidate} through the stock candidate tap path, so Mozc learns it. */
    static void commitCandidate(Object ime, Object candidate) throws ReflectiveOperationException {
        Method method = findMethod(ime.getClass(), "t", candidate.getClass(), boolean.class);
        method.invoke(ime, candidate, true);
    }

    /** The text a candidate shows, or null. */
    static String candidateText(Object candidate) {
        try {
            Object text = candidate == null ? null : field(candidate, "a");
            return text == null ? null : text.toString();
        } catch (ReflectiveOperationException unavailable) {
            return null;
        }
    }

    /** The IME data of a candidate (a Mozc candidate's likt, or a patch-made marker), or null. */
    static Object candidateData(Object candidate) {
        try {
            return candidate == null ? null : field(candidate, "m");
        } catch (ReflectiveOperationException unavailable) {
            return null;
        }
    }

    /**
     * The reading a Mozc candidate converts (CandidateWord.key), "" when Mozc left it empty, or null
     * when the candidate is not Mozc's. A prediction has a longer reading than the composition.
     */
    static String candidateKey(Object candidate) {
        Object data = candidateData(candidate);
        if (data == null || isPatchData(data)) {
            return null;
        }
        try {
            Object word = field(data, "a");
            Object key = word == null ? null : field(word, "f");
            return key instanceof String ? (String) key : null;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }

    /** True for candidate data made by this patch (romaji glide readings). */
    static boolean isPatchData(Object data) {
        return data != null && data.getClass().getName().startsWith("dev.jason.gboardpatches.");
    }

    /**
     * True when the candidate is Mozc's conversion of exactly {@code reading}: a prediction for a
     * longer reading, or a candidate made by this patch, is not.
     */
    static boolean convertsReading(Object candidate, String reading) {
        Object data = candidateData(candidate);
        if (data == null || isPatchData(data)) {
            return false;
        }
        String key = candidateKey(candidate);
        return key == null || key.isEmpty()
                || ZenzPrompt.toHiragana(key).equals(ZenzPrompt.toHiragana(reading));
    }

    static int keyCode(Object event) {
        try {
            Method method = findMethod(event.getClass(), "a");
            Object code = method.invoke(event);
            return code instanceof Integer ? (Integer) code : 0;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return 0;
        }
    }

    /** Renders {@code candidates} again through JapanesePrimeKeyboard.c, which the pipeline hooks. */
    static void renderCandidates(Object keyboard, List<?> candidates, Object selected, boolean flag)
            throws ReflectiveOperationException {
        for (Class<?> type = keyboard.getClass(); type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals("c") && parameters.length == 3
                        && parameters[0] == List.class && parameters[2] == boolean.class) {
                    method.setAccessible(true);
                    method.invoke(keyboard, candidates, selected, flag);
                    return;
                }
            }
        }
        throw new NoSuchMethodException(keyboard.getClass().getName() + ".c(List, ozm, boolean)");
    }

    private static Object composer(Object ime) throws ReflectiveOperationException {
        Object renderer = field(ime, "d");
        Object composer = renderer == null ? null : field(renderer, "c");
        if (composer == null) {
            throw new NoSuchFieldException("SimpleJapaneseIme.d.c");
        }
        return composer;
    }

    static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Continue with the superclass.
            }
        }
        throw new NoSuchFieldException(target.getClass().getName() + "." + name);
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameters)
            throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && matches(method.getParameterTypes(), parameters)) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        for (Class<?> contract : type.getInterfaces()) {
            for (Method method : contract.getMethods()) {
                if (method.getName().equals(name) && matches(method.getParameterTypes(), parameters)) {
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static boolean matches(Class<?>[] declared, Class<?>[] wanted) {
        if (declared.length != wanted.length) {
            return false;
        }
        for (int i = 0; i < declared.length; i++) {
            if (!declared[i].isAssignableFrom(wanted[i])) {
                return false;
            }
        }
        return true;
    }
}
