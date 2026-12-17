package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.util.Log;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Dynamic reflection bridge to Gboard's {@code UserFeatureCache} {@code MUSE_STATS} biasing word
 * store and {@code pref_key_rambler_custom_instruction} preference. Fails closed if any symbol
 * supplied via {@link RamblerDynamicConfig} is unavailable.
 */
public final class RamblerMuseStatsBridge {
    private static final String TAG = "RamblerDict";
    public static final String CUSTOM_INSTRUCTION_PREF_KEY = "pref_key_rambler_custom_instruction";
    public static final int MAX_WORD_LENGTH = 64;
    /** Hard ceiling so biasing entries do not degrade speech recognition accuracy. */
    public static final int MAX_WORDS = 500;
    private static final long UPDATE_WAIT_TIMEOUT_MS = 1500L;
    private static final String MODULE_MANAGER_CLASS =
            "com.google.android.libraries.inputmethod.module.ModuleManager";
    private static final byte[] USER_ADDED_SOURCE_UTF8 = "USER_ADDED".getBytes(StandardCharsets.UTF_8);

    interface Backend {
        List<String> readWords(Context context);
        boolean addWords(Context context, Collection<String> words);
        boolean removeWord(Context context, String word);
        boolean clearAllWords(Context context);
        String readCustomInstruction(Context context);
        boolean writeCustomInstruction(Context context, String value);
    }

    private static final Backend REFLECTIVE_BACKEND = new DynamicReflectiveBackend();
    private static volatile Backend activeBackend = REFLECTIVE_BACKEND;

    private RamblerMuseStatsBridge() {}

    static void setBackendForTesting(Backend backend) {
        activeBackend = backend == null ? REFLECTIVE_BACKEND : backend;
    }

    public static boolean isAtCeiling(Context context) {
        List<String> current = readWords(context);
        return current != null && current.size() >= MAX_WORDS;
    }

    private static void syncNormalizerDictionaryWords(List<String> words) {
        if (words == null) return;
        try { GboardRamblerBanglaNormalizer.setUserDictionaryWords(words); } catch (Throwable ignored) {}
    }

    public static List<String> readWords(Context context) {
        if (context == null) return null;
        List<String> words = activeBackend.readWords(context);
        if (words != null) syncNormalizerDictionaryWords(words);
        return words;
    }

    public static boolean addWords(Context context, Collection<String> words) {
        if (context == null || words == null) return false;
        LinkedHashSet<String> sanitized = sanitizeWords(words);
        if (sanitized.isEmpty()) return readWords(context) != null;
        List<String> existing = readWords(context);
        int room = MAX_WORDS - (existing == null ? 0 : existing.size());
        if (room <= 0) {
            Log.w(TAG, "Biasing dictionary already at " + MAX_WORDS
                    + " words; refusing to add " + sanitized.size());
            return false;
        }
        if (sanitized.size() > room) {
            LinkedHashSet<String> limited = new LinkedHashSet<>();
            for (String word : sanitized) {
                if (limited.size() >= room) break;
                limited.add(word);
            }
            Log.w(TAG, "Biasing dictionary capped at " + MAX_WORDS + " words; adding "
                    + limited.size() + " of " + sanitized.size());
            sanitized = limited;
        }
        boolean ok = activeBackend.addWords(context, sanitized);
        if (ok) readWords(context);
        return ok;
    }

    public static boolean removeWord(Context context, String word) {
        if (context == null || word == null) return false;
        String trimmed = normalizeWord(word);
        if (trimmed.isEmpty()) return false;
        boolean ok = activeBackend.removeWord(context, trimmed);
        if (ok) readWords(context);
        return ok;
    }

    public static boolean clearAllWords(Context context) {
        if (context == null) return false;
        boolean ok = activeBackend.clearAllWords(context);
        if (ok) readWords(context);
        return ok;
    }

    public static String readCustomInstruction(Context context) {
        if (context == null) return "";
        String value = activeBackend.readCustomInstruction(context);
        if (value != null && !value.trim().isEmpty()) return value;
        if (activeBackend == REFLECTIVE_BACKEND) {
            String fallback = RamblerEnhancementsSettings.readCustomInstructionFallback(context);
            if (!fallback.isEmpty()) return fallback;
        }
        return value == null ? "" : value;
    }

    public static boolean writeCustomInstruction(Context context, String value) {
        if (context == null) return false;
        String normalized = value == null ? "" : value.trim();
        boolean nativeOk = activeBackend.writeCustomInstruction(context, normalized);
        if (activeBackend == REFLECTIVE_BACKEND) {
            boolean fallbackOk =
                    RamblerEnhancementsSettings.writeCustomInstructionFallback(context, normalized);
            return nativeOk || fallbackOk;
        }
        return nativeOk;
    }

    public static LinkedHashSet<String> parseWordList(String rawText) {
        LinkedHashSet<String> words = new LinkedHashSet<>();
        if (rawText == null || rawText.isEmpty()) return words;
        Set<String> seen = new HashSet<>();
        int n = rawText.length(), i = 0;
        while (i < n) {
            while (i < n) {
                char c = rawText.charAt(i);
                if (c != '\r' && c != '\n' && c != ',' && c != ';') break;
                i++;
            }
            if (i >= n) break;
            int start = i;
            while (i < n) {
                char c = rawText.charAt(i);
                if (c == '\r' || c == '\n' || c == ',' || c == ';') break;
                i++;
            }
            String normalized = normalizeWord(rawText.substring(start, i));
            if (!normalized.isEmpty() && normalized.length() <= MAX_WORD_LENGTH
                    && seen.add(normalized.toLowerCase(Locale.ROOT))) {
                words.add(normalized);
            }
        }
        return words;
    }

    public static LinkedHashSet<String> sanitizeWords(Collection<String> rawWords) {
        LinkedHashSet<String> words = new LinkedHashSet<>();
        if (rawWords == null) return words;
        Set<String> seen = new HashSet<>();
        for (String raw : rawWords) {
            String normalized = normalizeWord(raw);
            if (!normalized.isEmpty() && normalized.length() <= MAX_WORD_LENGTH
                    && seen.add(normalized.toLowerCase(Locale.ROOT))) {
                words.add(normalized);
            }
        }
        return words;
    }

    public static String formatExportText(List<String> words) {
        return (words == null || words.isEmpty()) ? "" : String.join("\n", words) + "\n";
    }

    /** Encodes a MuseWord proto: field 1 = spelling, field 4 = {@code "USER_ADDED"}. */
    static byte[] encodeWordProto(String word) {
        byte[] utf8 = word.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream(utf8.length + USER_ADDED_SOURCE_UTF8.length + 10);
        writeProtoStringField(out, 0x0A, utf8);
        writeProtoStringField(out, 0x22, USER_ADDED_SOURCE_UTF8);
        return out.toByteArray();
    }

    private static void writeProtoStringField(ByteArrayOutputStream out, int tag, byte[] utf8) {
        out.write(tag);
        int length = utf8.length;
        while ((length & ~0x7F) != 0) {
            out.write((length & 0x7F) | 0x80);
            length >>>= 7;
        }
        out.write(length);
        out.write(utf8, 0, utf8.length);
    }

    private static boolean isAsciiWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == 0x0B;
    }

    private static String normalizeWord(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        int s = 0, e = raw.length();
        while (s < e && raw.charAt(s) <= ' ') s++;
        while (e > s && raw.charAt(e - 1) <= ' ') e--;
        if (s >= e) return "";
        boolean needsCollapse = false;
        boolean prevWs = false;
        for (int i = s; i < e; i++) {
            char c = raw.charAt(i);
            if (isAsciiWhitespace(c)) {
                if (c != ' ' || prevWs) { needsCollapse = true; break; }
                prevWs = true;
            } else {
                prevWs = false;
            }
        }
        if (!needsCollapse) return (s == 0 && e == raw.length()) ? raw : raw.substring(s, e);
        StringBuilder sb = new StringBuilder(e - s);
        prevWs = false;
        for (int i = s; i < e; i++) {
            char c = raw.charAt(i);
            if (isAsciiWhitespace(c)) {
                if (!prevWs) { sb.append(' '); prevWs = true; }
            } else {
                sb.append(c);
                prevWs = false;
            }
        }
        return sb.toString();
    }

    private static Class<?> loadClass(ClassLoader loader, String name) throws ClassNotFoundException {
        return Class.forName(name, false, loader);
    }

    private static final class Handles {
        final Class<?> ufcClass, museStatsClass, functionClass;
        final Method moduleGetInstance, moduleLoad, ufcRead, ufcUpdate;
        final Method protoParseBytes, protoToBuilder, protoMutableCopyList, builderCopyOnWrite,
                builderBuild, listIsModifiable;
        final Object museStatsEnum, museStatsDefault, museWordDefault;
        final Field museStatsWordsField, museWordTextField, builderInstanceField;
        final List<Field> museStatsExtraDeleteFields;

        private Handles(ClassLoader loader) throws Exception {
            Class<?> moduleManagerClass = loadClass(loader, MODULE_MANAGER_CLASS);
            ufcClass = loadClass(loader, RamblerDynamicConfig.UFC_INTERFACE_CLASS);
            Class<?> enumClass = loadClass(loader, RamblerDynamicConfig.UFC_FEATURE_ENUM_CLASS);
            museStatsClass = loadClass(loader, RamblerDynamicConfig.MUSE_STATS_CLASS);
            Class<?> wordClass = loadClass(loader, RamblerDynamicConfig.MUSE_WORD_CLASS);
            Class<?> protoBaseClass = loadClass(loader, RamblerDynamicConfig.PROTO_BASE_CLASS);
            Class<?> protoBuilderClass = loadClass(loader, RamblerDynamicConfig.PROTO_BUILDER_CLASS);
            Class<?> protoListClass = loadClass(loader, RamblerDynamicConfig.PROTO_LIST_CLASS);
            functionClass = loadClass(loader, RamblerDynamicConfig.FUNCTION_INTERFACE_CLASS);

            moduleGetInstance = moduleManagerClass.getMethod("getInstance", Context.class);
            moduleLoad = moduleManagerClass.getMethod(RamblerDynamicConfig.MODULE_LOAD_METHOD, Class.class);
            ufcRead = ufcClass.getMethod(RamblerDynamicConfig.UFC_READ_METHOD, enumClass, Class.class);
            ufcUpdate = ufcClass.getMethod(
                    RamblerDynamicConfig.UFC_UPDATE_METHOD, enumClass, Class.class, functionClass);

            museStatsEnum = enumClass.getMethod(RamblerDynamicConfig.UFC_ENUM_FROM_ID_METHOD, int.class)
                    .invoke(null, 23);
            if (museStatsEnum == null) {
                throw new IllegalStateException("MUSE_STATS enum lookup for id 23 returned null");
            }

            museStatsDefault = museStatsClass.getField(RamblerDynamicConfig.MUSE_STATS_DEFAULT_FIELD).get(null);
            museStatsWordsField = museStatsClass.getField(RamblerDynamicConfig.MUSE_STATS_WORDS_FIELD);
            List<Field> extraDelete = new ArrayList<>();
            String extraSpec = RamblerDynamicConfig.MUSE_STATS_EXTRA_DELETE_FIELDS;
            if (extraSpec != null && !extraSpec.trim().isEmpty()) {
                for (String rawName : extraSpec.split(",")) {
                    String name = rawName.trim();
                    if (name.isEmpty() || name.equals(RamblerDynamicConfig.MUSE_STATS_WORDS_FIELD)) continue;
                    try {
                        Field extraField = museStatsClass.getField(name);
                        if (protoListClass.isAssignableFrom(extraField.getType())) extraDelete.add(extraField);
                    } catch (Throwable ignored) {}
                }
            }
            museStatsExtraDeleteFields = Collections.unmodifiableList(extraDelete);
            museWordDefault = wordClass.getField(RamblerDynamicConfig.MUSE_WORD_DEFAULT_FIELD).get(null);
            museWordTextField = wordClass.getField(RamblerDynamicConfig.MUSE_WORD_TEXT_FIELD);

            protoParseBytes = protoBaseClass.getMethod(
                    RamblerDynamicConfig.PROTO_PARSE_METHOD, protoBaseClass, byte[].class);
            protoToBuilder = protoBaseClass.getMethod(RamblerDynamicConfig.PROTO_TO_BUILDER_METHOD);
            protoMutableCopyList = protoBaseClass.getMethod(
                    RamblerDynamicConfig.PROTO_MUTABLE_COPY_METHOD, protoListClass);
            builderCopyOnWrite = protoBuilderClass.getMethod(RamblerDynamicConfig.BUILDER_COPY_ON_WRITE_METHOD);
            builderBuild = protoBuilderClass.getMethod(RamblerDynamicConfig.BUILDER_BUILD_METHOD);
            builderInstanceField = protoBuilderClass.getField(RamblerDynamicConfig.BUILDER_INSTANCE_FIELD);
            listIsModifiable = protoListClass.getMethod(RamblerDynamicConfig.LIST_IS_MODIFIABLE_METHOD);
        }
    }

    private static final class PrefHandles {
        final Method getInstance, readString, writeString;

        private PrefHandles(ClassLoader loader) throws Exception {
            Class<?> prefsClass = loadClass(loader, RamblerDynamicConfig.PREFS_CLASS);
            getInstance = prefsClass.getMethod(RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD, Context.class);
            readString = prefsClass.getMethod(
                    RamblerDynamicConfig.PREFS_READ_STRING_METHOD, String.class, String.class);
            writeString = prefsClass.getMethod(
                    RamblerDynamicConfig.PREFS_WRITE_STRING_METHOD, String.class, String.class);
        }
    }

    private static final class DynamicReflectiveBackend implements Backend {
        private static final class HandlesEntry {
            final ClassLoader loader;
            final Handles handles;

            HandlesEntry(ClassLoader loader, Handles handles) {
                this.loader = loader;
                this.handles = handles;
            }
        }

        private static final class PrefHandlesEntry {
            final ClassLoader loader;
            final PrefHandles handles;

            PrefHandlesEntry(ClassLoader loader, PrefHandles handles) {
                this.loader = loader;
                this.handles = handles;
            }
        }

        private volatile HandlesEntry cachedHandlesEntry;
        private volatile PrefHandlesEntry cachedPrefHandlesEntry;

        private static ClassLoader resolveLoader(Context context) {
            ClassLoader loader = context.getClassLoader();
            return loader != null ? loader : RamblerMuseStatsBridge.class.getClassLoader();
        }

        private Handles handles(Context context) {
            ClassLoader loader = resolveLoader(context);
            HandlesEntry existing = cachedHandlesEntry;
            if (existing != null && existing.loader == loader) return existing.handles;
            try {
                Handles resolved = new Handles(loader);
                cachedHandlesEntry = new HandlesEntry(loader, resolved);
                return resolved;
            } catch (Throwable error) {
                Log.w(TAG, "MUSE_STATS handles unavailable", error);
                return null;
            }
        }

        private PrefHandles prefHandles(Context context) {
            ClassLoader loader = resolveLoader(context);
            PrefHandlesEntry existing = cachedPrefHandlesEntry;
            if (existing != null && existing.loader == loader) return existing.handles;
            try {
                PrefHandles resolved = new PrefHandles(loader);
                cachedPrefHandlesEntry = new PrefHandlesEntry(loader, resolved);
                return resolved;
            } catch (Throwable error) {
                Log.w(TAG, "Gboard Preferences handles unavailable", error);
                return null;
            }
        }

        private Object resolveStore(Context context, Handles handles) throws Exception {
            Object moduleManager = handles.moduleGetInstance.invoke(null, context);
            return moduleManager == null ? null : handles.moduleLoad.invoke(moduleManager, handles.ufcClass);
        }

        private static String extractWordText(Handles handles, Object item) throws Exception {
            if (item == null) return null;
            Object text = handles.museWordTextField.get(item);
            return text instanceof String s ? s.trim() : null;
        }

        @Override
        public List<String> readWords(Context context) {
            Handles handles = handles(context);
            if (handles == null) return null;
            try {
                Object store = resolveStore(context, handles);
                if (store == null) return null;
                Object current = handles.ufcRead.invoke(store, handles.museStatsEnum, handles.museStatsClass);
                if (current == null) return null;
                List<?> rawList = (List<?>) handles.museStatsWordsField.get(current);
                if (rawList == null || rawList.isEmpty()) return Collections.emptyList();
                List<String> result = new ArrayList<>(rawList.size());
                for (Object item : rawList) {
                    String value = extractWordText(handles, item);
                    if (value != null && !value.isEmpty()) result.add(value);
                }
                return Collections.unmodifiableList(result);
            } catch (Throwable error) {
                Log.w(TAG, "Failed to read MUSE_STATS words", error);
                return null;
            }
        }

        @Override
        public boolean addWords(Context context, Collection<String> words) {
            List<String> additions = new ArrayList<>(words);
            return runUpdate(context, (handles, draft, list) -> {
                Set<String> existing = new HashSet<>();
                for (Object item : list) {
                    String value = extractWordText(handles, item);
                    if (value != null) existing.add(value.toLowerCase(Locale.ROOT));
                }
                for (String word : additions) {
                    if (existing.add(word.toLowerCase(Locale.ROOT))) {
                        list.add(handles.protoParseBytes.invoke(
                                null, handles.museWordDefault, encodeWordProto(word)));
                    }
                }
            });
        }

        @Override
        public boolean removeWord(Context context, String word) {
            String targetLower = word.toLowerCase(Locale.ROOT);
            return runUpdate(context, (handles, draft, list) -> {
                removeMatchingFromList(handles, list, targetLower);
                for (Field extraField : handles.museStatsExtraDeleteFields) {
                    List<Object> extraList = ensureMutableProtoList(handles, draft, extraField);
                    if (extraList != null) removeMatchingFromList(handles, extraList, targetLower);
                }
            });
        }

        @Override
        public boolean clearAllWords(Context context) {
            return runUpdate(context, (handles, draft, list) -> {
                list.clear();
                for (Field extraField : handles.museStatsExtraDeleteFields) {
                    List<Object> extraList = ensureMutableProtoList(handles, draft, extraField);
                    if (extraList != null) extraList.clear();
                }
            });
        }

        private static void removeMatchingFromList(
                Handles handles, List<Object> list, String targetLower) throws Exception {
            for (int i = list.size() - 1; i >= 0; i--) {
                String value = extractWordText(handles, list.get(i));
                if (value != null && targetLower.equals(value.toLowerCase(Locale.ROOT))) list.remove(i);
            }
        }

        @SuppressWarnings("unchecked")
        private static List<Object> ensureMutableProtoList(
                Handles handles, Object draft, Field listField) throws Exception {
            Object rawList = listField.get(draft);
            if (rawList == null) return null;
            if (!Boolean.TRUE.equals(handles.listIsModifiable.invoke(rawList))) {
                rawList = handles.protoMutableCopyList.invoke(null, rawList);
                listField.set(draft, rawList);
            }
            return (List<Object>) rawList;
        }

        @Override
        public String readCustomInstruction(Context context) {
            PrefHandles handles = prefHandles(context);
            if (handles == null) return "";
            try {
                Object prefs = handles.getInstance.invoke(null, context);
                if (prefs == null) return "";
                Object value = handles.readString.invoke(prefs, CUSTOM_INSTRUCTION_PREF_KEY, "");
                return value instanceof String s ? s : "";
            } catch (Throwable error) {
                Log.w(TAG, "Failed to read Rambler custom instructions", error);
                return "";
            }
        }

        @Override
        public boolean writeCustomInstruction(Context context, String value) {
            PrefHandles handles = prefHandles(context);
            if (handles == null) return false;
            try {
                Object prefs = handles.getInstance.invoke(null, context);
                if (prefs == null) return false;
                handles.writeString.invoke(prefs, CUSTOM_INSTRUCTION_PREF_KEY, value);
                return true;
            } catch (Throwable error) {
                Log.w(TAG, "Failed to write Rambler custom instructions", error);
                return false;
            }
        }

        private interface ListMutator {
            void mutate(Handles handles, Object draftStats, List<Object> mutableList) throws Exception;
        }

        private boolean runUpdate(Context context, ListMutator mutator) {
            Handles handles = handles(context);
            if (handles == null) return false;
            try {
                Object store = resolveStore(context, handles);
                if (store == null
                        || handles.ufcRead.invoke(store, handles.museStatsEnum, handles.museStatsClass) == null) {
                    return false;
                }
                CountDownLatch applied = new CountDownLatch(1);
                AtomicBoolean appliedOk = new AtomicBoolean(false);
                Object fnProxy = Proxy.newProxyInstance(
                        handles.functionClass.getClassLoader(),
                        new Class<?>[]{handles.functionClass},
                        (proxy, method, args) -> switch (method.getName()) {
                            case "apply" -> {
                                Object current = (args != null && args.length > 0) ? args[0] : null;
                                try {
                                    Object builder = handles.protoToBuilder.invoke(
                                            current != null ? current : handles.museStatsDefault);
                                    handles.builderCopyOnWrite.invoke(builder);
                                    Object draft = handles.builderInstanceField.get(builder);
                                    List<Object> mutableList = ensureMutableProtoList(
                                            handles, draft, handles.museStatsWordsField);
                                    mutator.mutate(handles, draft, mutableList);
                                    Object updated = handles.builderBuild.invoke(builder);
                                    appliedOk.set(true);
                                    yield updated;
                                } finally {
                                    applied.countDown();
                                }
                            }
                            case "equals" -> args != null && args.length == 1 && proxy == args[0];
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "toString" -> "RamblerMuseStatsUpdater";
                            default -> null;
                        });
                handles.ufcUpdate.invoke(store, handles.museStatsEnum, handles.museStatsClass, fnProxy);
                return applied.await(UPDATE_WAIT_TIMEOUT_MS, TimeUnit.MILLISECONDS) && appliedOk.get();
            } catch (Throwable error) {
                Log.w(TAG, "Failed to update MUSE_STATS", error);
                return false;
            }
        }
    }
}
