package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sends glide readings to Gboard's Mozc session as SEND_COMMAND / UPDATE_COMPOSITION, the path the
 * handwriting keyboard uses. Mozc replaces the composition with the first event and lists the
 * conversions of every event in its candidate bar, so the readings ranked 2..N stay selectable.
 *
 * <p>Obfuscated names are those of Gboard 18.8.3 (SimpleJapaneseIme: b = session executor imz,
 * d = renderer ikp with the composing text, h = callback imv).</p>
 */
final class GboardMozcComposition {
    static final int SEND_COMMAND = 5;
    static final int UPDATE_COMPOSITION = 26;
    /** SessionCommand.REVERT. */
    static final int REVERT = 1;

    /** Mozc commands.Input. */
    static final String INPUT = "mla";
    /** Mozc commands.SessionCommand. */
    static final String SESSION_COMMAND = "mlr";
    /** Mozc commands.SessionCommand.CompositionEvent. */
    static final String COMPOSITION_EVENT = "mlq";
    /** GeneratedMessageLite, with the static mutableCopy(ProtobufList) E. */
    static final String MESSAGE_LITE = "aaxe";
    /** GeneratedMessageLite.newBuilder() on a default instance. */
    static final String NEW_BUILDER = "n";
    /** GeneratedMessageLite.Builder.copyOnWrite(). */
    static final String COPY_ON_WRITE = "O";
    /** GeneratedMessageLite.Builder.build(). */
    static final String BUILD = "J";

    private GboardMozcComposition() {
    }

    /**
     * Returns false without sending when the IME is unknown or the current composition is not plain
     * kana or Latin letters (UPDATE_COMPOSITION would replace it); the caller then falls back to PLAIN_TEXT.
     */
    static boolean send(Object ime, List<GboardRomajiReading> readings) throws ReflectiveOperationException {
        if (ime == null || readings == null || readings.isEmpty()) {
            return false;
        }
        String prefix = composing(ime);
        if (!prefix.isEmpty() && !isComposable(prefix)) {
            return false;
        }
        Map<String, Double> events = compositionEvents(prefix, readings);
        if (events.isEmpty()) {
            return false;
        }
        sendCommand(ime, UPDATE_COMPOSITION, events);
        return true;
    }

    /** Replaces the whole composition with {@code text} as a single UPDATE_COMPOSITION event. */
    static boolean replaceComposition(Object ime, String text) throws ReflectiveOperationException {
        if (ime == null || text == null || text.isEmpty()) {
            return false;
        }
        Map<String, Double> events = new LinkedHashMap<String, Double>();
        events.put(text, 1.0);
        sendCommand(ime, UPDATE_COMPOSITION, events);
        return true;
    }

    /** Discards the current composition (SessionCommand REVERT). */
    static boolean revert(Object ime) throws ReflectiveOperationException {
        if (ime == null) {
            return false;
        }
        sendCommand(ime, REVERT, new LinkedHashMap<String, Double>());
        return true;
    }

    /**
     * The IME's composing reading, or "" when it has none. While live conversion shows a
     * conversion in place of the reading, this is still the reading Mozc is composing.
     */
    static String composing(Object ime) throws ReflectiveOperationException {
        if (ime == null) {
            return "";
        }
        Object composing = invoke(field(ime, "d"), "a");
        return composing instanceof String
                ? dev.jason.gboardpatches.extension.japaneseconversion.GboardLiveConversion
                        .readingOf((String) composing)
                : "";
    }

    private static void sendCommand(Object ime, int type, Map<String, Double> events)
            throws ReflectiveOperationException {
        ClassLoader loader = ime.getClass().getClassLoader();
        List<Object> eventMessages = new ArrayList<Object>();
        for (Map.Entry<String, Double> entry : events.entrySet()) {
            Object builder = newBuilder(Class.forName(COMPOSITION_EVENT, false, loader));
            Object event = mutable(builder);
            setField(event, "c", entry.getKey());
            setField(event, "d", entry.getValue());
            orHasBits(event, 1 | 2);
            eventMessages.add(build(builder));
        }
        Object commandBuilder = newBuilder(Class.forName(SESSION_COMMAND, false, loader));
        Object command = mutable(commandBuilder);
        setField(command, "c", type);
        orHasBits(command, 1);
        if (!eventMessages.isEmpty()) {
            addAll(command, "h", eventMessages, loader);
        }
        Object builtCommand = build(commandBuilder);

        Object inputBuilder = newBuilder(Class.forName(INPUT, false, loader));
        Object input = mutable(inputBuilder);
        setField(input, "c", SEND_COMMAND);
        setField(input, "f", builtCommand);
        orHasBits(input, 1 | 8);
        Object builtInput = build(inputBuilder);

        Object executor = field(ime, "b");
        Method execute = findMethod(executor.getClass(), "e", 3, builtInput.getClass());
        execute.invoke(executor, builtInput, null, field(ime, "h"));
    }

    /** prefix + reading to softmax probability, best first, duplicate readings merged. */
    static Map<String, Double> compositionEvents(String prefix, List<GboardRomajiReading> readings) {
        double max = Double.NEGATIVE_INFINITY;
        for (GboardRomajiReading reading : readings) {
            if (reading != null && reading.text != null && !reading.text.isEmpty()) {
                max = Math.max(max, reading.score);
            }
        }
        Map<String, Double> weights = new LinkedHashMap<String, Double>();
        double total = 0;
        for (GboardRomajiReading reading : readings) {
            if (reading == null || reading.text == null || reading.text.isEmpty()) {
                continue;
            }
            double weight = Double.isInfinite(max) || Double.isNaN(reading.score)
                    ? 1 : Math.exp(reading.score - max);
            String key = prefix + reading.text;
            Double previous = weights.get(key);
            weights.put(key, previous == null ? weight : previous + weight);
            total += weight;
        }
        if (total > 0) {
            for (Map.Entry<String, Double> entry : weights.entrySet()) {
                entry.setValue(entry.getValue() / total);
            }
        }
        return weights;
    }

    /** True for a non-empty ASCII-letter word, such as an English glide result. */
    static boolean isLatin(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char value = text.charAt(i);
            if (!((value >= 'a' && value <= 'z') || (value >= 'A' && value <= 'Z') || value == '\'' || value == '-')) {
                return false;
            }
        }
        return true;
    }

    /** Hiragana, the long vowel mark and Latin letters (English glide words) can be prefixed safely. */
    static boolean isComposable(String text) {
        for (int i = 0; i < text.length(); i++) {
            char value = text.charAt(i);
            boolean kana = (value >= '\u3041' && value <= '\u309f') || value == '\u30fc';
            boolean latin = (value >= 'a' && value <= 'z') || (value >= 'A' && value <= 'Z')
                    || (value >= '\uff21' && value <= '\uff3a') || (value >= '\uff41' && value <= '\uff5a');
            if (!kana && !latin) {
                return false;
            }
        }
        return true;
    }

    private static Object newBuilder(Class<?> messageType) throws ReflectiveOperationException {
        Field defaults = messageType.getDeclaredField("a");
        defaults.setAccessible(true);
        return invoke(defaults.get(null), NEW_BUILDER);
    }

    /** copyOnWrite, then the instance the builder writes into. */
    private static Object mutable(Object builder) throws ReflectiveOperationException {
        invoke(builder, COPY_ON_WRITE);
        return field(builder, "b");
    }

    private static Object build(Object builder) throws ReflectiveOperationException {
        return invoke(builder, BUILD);
    }

    private static void orHasBits(Object message, int bits) throws ReflectiveOperationException {
        Field field = findField(message.getClass(), "b");
        field.setInt(message, field.getInt(message) | bits);
    }

    @SuppressWarnings("unchecked")
    private static void addAll(Object message, String name, List<Object> values, ClassLoader loader)
            throws ReflectiveOperationException {
        Object list = field(message, name);
        if (!Boolean.TRUE.equals(invoke(list, "c"))) {
            Method copy = findStaticMethod(Class.forName(MESSAGE_LITE, false, loader), "E", list.getClass());
            list = copy.invoke(null, list);
            setField(message, name, list);
        }
        ((Collection<Object>) list).addAll(values);
    }

    private static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        findField(target.getClass(), name).set(target, value);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        return findField(target.getClass(), name).get(target);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Continue with the superclass.
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    private static Object invoke(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // Continue with the superclass.
            }
        }
        throw new NoSuchMethodException(target.getClass().getName() + "." + name + "()");
    }

    private static Method findMethod(Class<?> type, String name, int arity, Class<?> firstArgument)
            throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals(name) && parameters.length == arity
                        && parameters[0].isAssignableFrom(firstArgument)) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name + "/" + arity);
    }

    private static Method findStaticMethod(Class<?> type, String name, Class<?> argument)
            throws NoSuchMethodException {
        for (Method method : type.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getName().equals(name) && java.lang.reflect.Modifier.isStatic(method.getModifiers())
                    && parameters.length == 1 && parameters[0].isAssignableFrom(argument)) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }
}
