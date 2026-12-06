package dev.abotmaker.ramblerenhancements;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SwiftKey-style re-casing of Gboard's <em>own</em> suggestion-strip candidates.
 *
 * <p>Gboard keeps the {@code Candidate} objects that the strip is showing in a plain {@code List}
 * on its candidate controller. Until now the Shift feature could only <em>append</em> one re-cased
 * word of ours, so the strip never behaved like SwiftKey, which re-cases the predictions it is
 * already showing ({@code hello}, {@code help} &rarr; {@code Hello}, {@code Help} &rarr;
 * {@code HELLO}, {@code HELP}).</p>
 *
 * <p>This class finds that list and the candidate's display-text field by <em>shape</em> (Gboard
 * names are obfuscated, so no field name is ever hard-coded), re-cases every candidate that
 * {@link RamblerSwiftKeyStripCase#isRecasable(String)} accepts, and remembers the original text and
 * payload so the third Shift step can put the strip back to lowercase. Re-cased candidates also get
 * a {@link RamblerAtMentionStripRuntime.NativeMentionTag} payload, so a tap is committed by our own
 * handler instead of relying on Gboard's (possibly stale) copy of the text.</p>
 *
 * <p>Discovery is strictly fail-closed: when any shape is missing the caller keeps the old
 * append-one-word behaviour. This code runs inside Gboard, so every reflective step stays inside
 * try/catch and a candidate is never mutated unless its field write succeeded.</p>
 */
final class RamblerSwiftKeyStripRecase {
    /** Upper bound on controller fields inspected for the one-hop helper-object search. */
    private static final int MAX_CONTROLLER_FIELDS = 64;

    private static final Map<Object, String> originalTexts =
            Collections.synchronizedMap(new WeakHashMap<Object, String>());
    private static final Map<Object, Object> originalPayloads =
            Collections.synchronizedMap(new WeakHashMap<Object, Object>());
    private static final ConcurrentHashMap<Class<?>, Field[]> LIST_FIELDS_CACHE =
            new ConcurrentHashMap<Class<?>, Field[]>();
    private static final ConcurrentHashMap<Class<?>, Field[]> HELPER_FIELDS_CACHE =
            new ConcurrentHashMap<Class<?>, Field[]>();
    private static final ConcurrentHashMap<Class<?>, Boolean> NO_LIST_CONTROLLERS =
            new ConcurrentHashMap<Class<?>, Boolean>();

    private RamblerSwiftKeyStripRecase() {
    }

    /** True while at least one candidate still carries a re-cased text we applied. */
    static boolean hasMutations() {
        return !originalTexts.isEmpty() || !originalPayloads.isEmpty();
    }

    static boolean isKnownNoListControllerForTesting(Class<?> cls) {
        return cls != null && Boolean.TRUE.equals(NO_LIST_CONTROLLERS.get(cls));
    }

    static void resetForTesting() {
        originalTexts.clear();
        originalPayloads.clear();
        LIST_FIELDS_CACHE.clear();
        HELPER_FIELDS_CACHE.clear();
        NO_LIST_CONTROLLERS.clear();
    }

    /**
     * The live strip candidate list held by {@code controller}, or {@code null} when it cannot be
     * located.
     *
     * <p>A list is only accepted when at least one of its elements is a {@code candidateClass}
     * instance; re-casing an unrelated list would silently corrupt Gboard state. Some builds keep
     * the strip list in a helper object referenced from the controller, hence the one-hop search.</p>
     */
    static List<Object> findCandidateList(Object controller, Class<?> candidateClass) {
        if (controller == null || candidateClass == null) {
            return null;
        }
        Class<?> controllerClass = controller.getClass();
        if (Boolean.TRUE.equals(NO_LIST_CONTROLLERS.get(controllerClass))) {
            return null;
        }
        Field[] controllerLists = listFieldsOf(controllerClass);
        List<Object> direct = bestCandidateList(controller, controllerLists, candidateClass);
        if (direct != null) {
            return direct;
        }
        boolean sawAnyListField = controllerLists.length > 0;
        boolean sawUnresolvedHelper = false;
        List<Object> nested = null;
        for (Field field : helperFieldsOf(controllerClass)) {
            Object value;
            try {
                value = field.get(controller);
            } catch (Throwable ignored) {
                sawUnresolvedHelper = true;
                continue;
            }
            if (value == null) {
                sawUnresolvedHelper = true;
                continue;
            }
            Field[] helperLists = listFieldsOf(value.getClass());
            if (helperLists.length == 0) {
                continue;
            }
            sawAnyListField = true;
            List<Object> found = bestCandidateList(value, helperLists, candidateClass);
            if (found != null && (nested == null || found.size() > nested.size())) {
                nested = found;
            }
        }
        if (nested == null && !sawAnyListField && !sawUnresolvedHelper) {
            NO_LIST_CONTROLLERS.putIfAbsent(controllerClass, Boolean.TRUE);
        }
        return nested;
    }

    /**
     * The candidate's display-text field, located by building one throw-away candidate whose text
     * is a unique sentinel and then looking for the field that now holds it.
     *
     * @return the writable text field, or {@code null} when the text lives somewhere we cannot
     *         write (then the caller keeps the append path).
     */
    static Field findTextField(Class<?> candidateClass, Object probe, String probeText) {
        if (candidateClass == null || probe == null || probeText == null) {
            return null;
        }
        for (Class<?> type = candidateClass;
                type != null && type != Object.class;
                type = type.getSuperclass()) {
            Field[] fields;
            try {
                fields = type.getDeclaredFields();
            } catch (Throwable ignored) {
                continue;
            }
            for (Field field : fields) {
                if (!CharSequence.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                Object value;
                try {
                    field.setAccessible(true);
                    value = field.get(probe);
                } catch (Throwable ignored) {
                    continue;
                }
                if (value instanceof CharSequence text && probeText.contentEquals(text)) {
                    return field;
                }
            }
        }
        return null;
    }

    /**
     * Re-cases every recasable candidate of {@code candidates} for {@code mode} and tags it with
     * the length of the word touching the cursor, so tapping it rewrites that word with the
     * re-cased prediction (exactly what SwiftKey does when a prediction is accepted).
     *
     * @return how many candidates were re-cased
     */
    static int recaseInPlace(
            List<Object> candidates,
            Class<?> candidateClass,
            Field textField,
            Field dataField,
            int mode,
            int leftLen,
            int rightLen) {
        if (candidates == null || candidateClass == null || textField == null
                || mode == RamblerSwiftKeyStripCase.CASE_NONE) {
            return 0;
        }
        int recased = 0;
        for (Object candidate : candidates) {
            if (!candidateClass.isInstance(candidate)) {
                continue;
            }
            String current;
            try {
                Object value = textField.get(candidate);
                if (!(value instanceof CharSequence)) {
                    continue;
                }
                current = value.toString();
            } catch (Throwable ignored) {
                continue;
            }
            if (!RamblerSwiftKeyStripCase.isRecasable(current)) {
                continue;
            }
            String existingOriginal = originalTexts.get(candidate);
            String base = existingOriginal != null ? existingOriginal : current;
            String recasedText = RamblerSwiftKeyStripCase.applyCase(base, mode);
            if (existingOriginal != null && recasedText.equals(existingOriginal)) {
                // Previously mutated (e.g. "Hello" -> "HELLO") and now reverting back to Gboard's
                // original text ("Hello"): restore original text and payload cleanly.
                Object origPayload = originalPayloads.get(candidate);
                if (!current.equals(existingOriginal)
                        && !writeField(textField, candidate, existingOriginal)) {
                    continue;
                }
                if (dataField != null) {
                    writeField(dataField, candidate, origPayload);
                }
                originalTexts.remove(candidate);
                originalPayloads.remove(candidate);
                recased++;
                continue;
            }
            if (recasedText.equals(current)) {
                // Already displaying the requested casing: refresh tag only if previously mutated,
                // never polluting originalTexts/originalPayloads when no mutation occurred.
                if (existingOriginal != null) {
                    if (dataField != null) {
                        writeField(dataField, candidate,
                                RamblerAtMentionStripRuntime.NativeMentionTag.stripCase(
                                        recasedText, leftLen, rightLen));
                    }
                    recased++;
                }
                continue;
            }
            Object savedPayload = existingOriginal == null ? readField(dataField, candidate) : null;
            if (!writeField(textField, candidate, recasedText)) {
                continue;
            }
            if (existingOriginal == null) {
                // Record original text & payload ONLY after the field write actually succeeded.
                originalTexts.put(candidate, base);
                originalPayloads.put(candidate, savedPayload);
            }
            if (dataField != null) {
                writeField(dataField, candidate,
                        RamblerAtMentionStripRuntime.NativeMentionTag.stripCase(
                                recasedText, leftLen, rightLen));
            }
            recased++;
        }
        return recased;
    }

    /**
     * Puts every candidate we re-cased back to the text and payload Gboard produced.
     *
     * @return how many candidates were restored
     */
    static int restoreAll(Field textField, Field dataField) {
        List<Object> touched;
        synchronized (originalTexts) {
            touched = new ArrayList<Object>(originalTexts.keySet());
        }
        int restored = 0;
        for (Object candidate : touched) {
            String original = originalTexts.remove(candidate);
            Object payload = originalPayloads.remove(candidate);
            if (original == null) {
                continue;
            }
            boolean wroteText = textField != null && writeField(textField, candidate, original);
            boolean wrotePayload = dataField != null && writeField(dataField, candidate, payload);
            if (wroteText || wrotePayload) {
                restored++;
            }
        }
        return restored;
    }

    private static Field[] listFieldsOf(Class<?> holderClass) {
        Field[] cached = LIST_FIELDS_CACHE.get(holderClass);
        if (cached != null) {
            return cached;
        }
        List<Field> found = new ArrayList<Field>();
        for (Class<?> type = holderClass;
                type != null && type != Object.class;
                type = type.getSuperclass()) {
            Field[] fields;
            try {
                fields = type.getDeclaredFields();
            } catch (Throwable ignored) {
                continue;
            }
            for (Field field : fields) {
                if (!List.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    found.add(field);
                } catch (Throwable ignored) {
                    // Ignore inaccessible List fields.
                }
            }
        }
        Field[] result = found.toArray(new Field[0]);
        LIST_FIELDS_CACHE.putIfAbsent(holderClass, result);
        return result;
    }

    private static Field[] helperFieldsOf(Class<?> controllerClass) {
        Field[] cached = HELPER_FIELDS_CACHE.get(controllerClass);
        if (cached != null) {
            return cached;
        }
        List<Field> found = new ArrayList<Field>();
        int inspected = 0;
        for (Class<?> type = controllerClass;
                type != null && type != Object.class && inspected < MAX_CONTROLLER_FIELDS;
                type = type.getSuperclass()) {
            Field[] fields;
            try {
                fields = type.getDeclaredFields();
            } catch (Throwable ignored) {
                continue;
            }
            for (Field field : fields) {
                if (inspected++ >= MAX_CONTROLLER_FIELDS) {
                    break;
                }
                if (isSkippedHelperType(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    found.add(field);
                } catch (Throwable ignored) {
                    // Ignore inaccessible helper fields.
                }
            }
        }
        Field[] result = found.toArray(new Field[0]);
        HELPER_FIELDS_CACHE.putIfAbsent(controllerClass, result);
        return result;
    }

    private static boolean isSkippedHelperType(Class<?> fieldType) {
        return fieldType.isPrimitive()
                || List.class.isAssignableFrom(fieldType)
                || fieldType.isArray()
                || fieldType.isEnum()
                || fieldType == String.class
                || Number.class.isAssignableFrom(fieldType)
                || fieldType == Boolean.class
                || fieldType == Character.class;
    }

    /**
     * Candidate list on {@code holder} with the most {@code candidateClass} elements, or null.
     * Only {@code List}-typed fields are considered, and a list without a single candidate is
     * rejected.
     */
    private static List<Object> bestCandidateList(
            Object holder, Field[] listFields, Class<?> candidateClass) {
        List<Object> best = null;
        for (Field field : listFields) {
            Object value;
            try {
                value = field.get(holder);
            } catch (Throwable ignored) {
                continue;
            }
            if (!(value instanceof List<?> list)) {
                continue;
            }
            List<Object> matches;
            try {
                matches = new ArrayList<Object>(list.size());
                for (Object element : list) {
                    if (candidateClass.isInstance(element)) {
                        matches.add(element);
                    }
                }
            } catch (Throwable ignored) {
                continue; // List changed while iterating: not safe to write into.
            }
            if (matches.isEmpty()) {
                continue;
            }
            if (best == null || matches.size() > best.size()) {
                best = matches;
            }
        }
        return best;
    }

    private static boolean writeField(Field field, Object target, Object value) {
        try {
            field.set(target, value);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object readField(Field field, Object target) {
        if (field == null) {
            return null;
        }
        try {
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
