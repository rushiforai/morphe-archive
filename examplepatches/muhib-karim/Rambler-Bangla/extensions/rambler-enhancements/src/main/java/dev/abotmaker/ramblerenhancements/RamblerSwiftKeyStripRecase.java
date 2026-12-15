package dev.abotmaker.ramblerenhancements;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * SwiftKey-style in-place re-casing of Gboard's own suggestion-strip candidates.
 * Discovers the candidate list and display-text field by shape (fail-closed) and remembers
 * original text/payload so the third Shift step restores Gboard's original candidates cleanly.
 */
final class RamblerSwiftKeyStripRecase {
    private static final int MAX_CONTROLLER_FIELDS = 64;

    private static final Map<Object, String> originalTexts =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Object> originalPayloads =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final ConcurrentHashMap<Class<?>, Field[]> LIST_FIELDS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field[]> HELPER_FIELDS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> NO_LIST_CONTROLLERS =
            new ConcurrentHashMap<>();

    private RamblerSwiftKeyStripRecase() {}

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

    /** Returns the live strip candidate list held by {@code controller} (or one-hop helper). */
    static List<Object> findCandidateList(Object controller, Class<?> candidateClass) {
        if (controller == null || candidateClass == null) return null;
        Class<?> controllerClass = controller.getClass();
        if (Boolean.TRUE.equals(NO_LIST_CONTROLLERS.get(controllerClass))) return null;

        Field[] controllerLists = listFieldsOf(controllerClass);
        List<Object> direct = bestCandidateList(controller, controllerLists, candidateClass);
        if (direct != null) return direct;

        boolean sawAnyListField = controllerLists.length > 0, sawUnresolvedHelper = false;
        List<Object> nested = null;
        for (Field field : helperFieldsOf(controllerClass)) {
            Object value = readField(field, controller);
            if (value == null) {
                sawUnresolvedHelper = true;
                continue;
            }
            Field[] helperLists = listFieldsOf(value.getClass());
            if (helperLists.length == 0) continue;
            sawAnyListField = true;
            List<Object> found = bestCandidateList(value, helperLists, candidateClass);
            if (found != null && (nested == null || found.size() > nested.size())) nested = found;
        }
        if (nested == null && !sawAnyListField && !sawUnresolvedHelper) {
            NO_LIST_CONTROLLERS.putIfAbsent(controllerClass, Boolean.TRUE);
        }
        return nested;
    }

    /** Locates the writable CharSequence display-text field matching {@code probeText}. */
    static Field findTextField(Class<?> candidateClass, Object probe, String probeText) {
        if (candidateClass == null || probe == null || probeText == null) return null;
        for (Class<?> type = candidateClass; type != null && type != Object.class; type = type.getSuperclass()) {
            Field[] fields;
            try { fields = type.getDeclaredFields(); } catch (Throwable ignored) { continue; }
            for (Field field : fields) {
                if (!CharSequence.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    if (field.get(probe) instanceof CharSequence text && probeText.contentEquals(text)) {
                        return field;
                    }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    /** Re-cases every recasable candidate in {@code candidates} and tags its payload for tap commit. */
    static int recaseInPlace(List<Object> candidates, Class<?> candidateClass, Field textField,
            Field dataField, int mode, int leftLen, int rightLen) {
        if (candidates == null || candidateClass == null || textField == null
                || mode == RamblerSwiftKeyStripCase.CASE_NONE) {
            return 0;
        }
        int recased = 0;
        for (Object candidate : candidates) {
            if (!candidateClass.isInstance(candidate)) continue;
            Object raw = readField(textField, candidate);
            if (!(raw instanceof CharSequence)) continue;
            String current = raw.toString();
            if (!RamblerSwiftKeyStripCase.isRecasable(current)) continue;

            String existingOriginal = originalTexts.get(candidate);
            String base = existingOriginal != null ? existingOriginal : current;
            String recasedText = RamblerSwiftKeyStripCase.applyCase(base, mode);
            if (existingOriginal != null && recasedText.equals(existingOriginal)) {
                Object origPayload = originalPayloads.get(candidate);
                if (!current.equals(existingOriginal)
                        && !writeField(textField, candidate, existingOriginal)) {
                    continue;
                }
                if (dataField != null) writeField(dataField, candidate, origPayload);
                originalTexts.remove(candidate);
                originalPayloads.remove(candidate);
                recased++;
                continue;
            }
            if (recasedText.equals(current)) {
                if (existingOriginal != null) {
                    tagCandidate(dataField, candidate, recasedText, leftLen, rightLen);
                    recased++;
                }
                continue;
            }
            Object savedPayload = existingOriginal == null ? readField(dataField, candidate) : null;
            if (!writeField(textField, candidate, recasedText)) continue;
            if (existingOriginal == null) {
                // Record original text & payload ONLY after the field write actually succeeded.
                originalTexts.put(candidate, base);
                originalPayloads.put(candidate, savedPayload);
            }
            tagCandidate(dataField, candidate, recasedText, leftLen, rightLen);
            recased++;
        }
        return recased;
    }

    /** Restores every re-cased candidate back to Gboard's original text and payload. */
    static int restoreAll(Field textField, Field dataField) {
        List<Object> touched;
        synchronized (originalTexts) { touched = new ArrayList<>(originalTexts.keySet()); }
        int restored = 0;
        for (Object candidate : touched) {
            String original = originalTexts.remove(candidate);
            Object payload = originalPayloads.remove(candidate);
            if (original == null) continue;
            boolean wroteText = textField != null && writeField(textField, candidate, original);
            boolean wrotePayload = dataField != null && writeField(dataField, candidate, payload);
            if (wroteText || wrotePayload) restored++;
        }
        return restored;
    }

    private static void tagCandidate(
            Field dataField, Object candidate, String text, int leftLen, int rightLen) {
        if (dataField != null) {
            writeField(dataField, candidate,
                    RamblerAtMentionStripRuntime.NativeMentionTag.stripCase(text, leftLen, rightLen));
        }
    }

    private static Field[] listFieldsOf(Class<?> holderClass) {
        return cachedFieldsOf(LIST_FIELDS_CACHE, holderClass, Integer.MAX_VALUE,
                List.class::isAssignableFrom);
    }

    private static Field[] helperFieldsOf(Class<?> controllerClass) {
        return cachedFieldsOf(HELPER_FIELDS_CACHE, controllerClass, MAX_CONTROLLER_FIELDS,
                type -> !isSkippedHelperType(type));
    }

    private static Field[] cachedFieldsOf(ConcurrentHashMap<Class<?>, Field[]> cache,
            Class<?> startClass, int maxInspected, Predicate<Class<?>> typeFilter) {
        Field[] cached = cache.get(startClass);
        if (cached != null) return cached;
        List<Field> found = new ArrayList<>();
        int inspected = 0;
        for (Class<?> type = startClass;
                type != null && type != Object.class && inspected < maxInspected;
                type = type.getSuperclass()) {
            Field[] fields;
            try { fields = type.getDeclaredFields(); } catch (Throwable ignored) { continue; }
            for (Field field : fields) {
                if (inspected++ >= maxInspected) break;
                if (!typeFilter.test(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    found.add(field);
                } catch (Throwable ignored) {}
            }
        }
        Field[] result = found.toArray(new Field[0]);
        cache.putIfAbsent(startClass, result);
        return result;
    }

    private static boolean isSkippedHelperType(Class<?> t) {
        return t.isPrimitive() || List.class.isAssignableFrom(t) || t.isArray() || t.isEnum()
                || t == String.class || Number.class.isAssignableFrom(t)
                || t == Boolean.class || t == Character.class;
    }

    private static List<Object> bestCandidateList(
            Object holder, Field[] listFields, Class<?> candidateClass) {
        List<Object> best = null;
        for (Field field : listFields) {
            if (!(readField(field, holder) instanceof List<?> list)) continue;
            List<Object> matches;
            try {
                matches = new ArrayList<>(list.size());
                for (Object element : list) {
                    if (candidateClass.isInstance(element)) matches.add(element);
                }
            } catch (Throwable ignored) {
                continue;
            }
            if (!matches.isEmpty() && (best == null || matches.size() > best.size())) best = matches;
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
        if (field == null) return null;
        try { return field.get(target); } catch (Throwable ignored) { return null; }
    }
}
