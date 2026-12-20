package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.util.Log;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Dynamic reflection bridge to Gboard's {@code UserFeatureCache} {@code MUSE_STATS} biasing word store. */
public final class RamblerMuseStatsBridge {
    private static final String TAG = "RamblerDict";
    public static final String CUSTOM_INSTRUCTION_PREF_KEY = "pref_key_rambler_custom_instruction";
    public static final int MAX_WORD_LENGTH = 64, MAX_WORDS = 500;
    private static final long UPDATE_WAIT_TIMEOUT_MS = 1500L;
    private static final String MODULE_MANAGER_CLASS = "com.google.android.libraries.inputmethod.module.ModuleManager";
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

    static void setBackendForTesting(Backend backend) { activeBackend = backend == null ? REFLECTIVE_BACKEND : backend; }

    public static boolean isAtCeiling(Context context) {
        List<String> current = readWords(context);
        return current != null && current.size() >= MAX_WORDS;
    }

    public static List<String> readWords(Context context) {
        if (context == null) return null;
        List<String> words = activeBackend.readWords(context);
        if (words != null) {
            try { GboardRamblerBanglaNormalizer.setUserDictionaryWords(words); } catch (Throwable ignored) {}
        }
        return words;
    }

    public static boolean addWords(Context context, Collection<String> words) {
        if (context == null || words == null) return false;
        LinkedHashSet<String> sanitized = sanitizeWords(words);
        if (sanitized.isEmpty()) return readWords(context) != null;
        List<String> existing = readWords(context);
        int room = MAX_WORDS - (existing == null ? 0 : existing.size());
        if (room <= 0) {
            Log.w(TAG, "Biasing dictionary already at " + MAX_WORDS + " words; refusing to add " + sanitized.size());
            return false;
        }
        if (sanitized.size() > room) {
            LinkedHashSet<String> limited = new LinkedHashSet<>();
            for (String word : sanitized) {
                if (limited.size() >= room) break;
                limited.add(word);
            }
            Log.w(TAG, "Biasing dictionary capped at " + MAX_WORDS + " words; adding " + limited.size() + " of " + sanitized.size());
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
        String normalized = RamblerEnhancementsSettings.trimOrEmpty(value);
        boolean nativeOk = activeBackend.writeCustomInstruction(context, normalized);
        return activeBackend == REFLECTIVE_BACKEND
                ? RamblerEnhancementsSettings.writeCustomInstructionFallback(context, normalized) || nativeOk
                : nativeOk;
    }

    public static LinkedHashSet<String> parseWordList(String rawText) {
        LinkedHashSet<String> words = new LinkedHashSet<>();
        if (rawText == null || rawText.isEmpty()) return words;
        Set<String> seen = new HashSet<>();
        for (int n = rawText.length(), i = 0; i < n; ) {
            while (i < n && "\r\n,;".indexOf(rawText.charAt(i)) >= 0) i++;
            int start = i;
            while (i < n && "\r\n,;".indexOf(rawText.charAt(i)) < 0) i++;
            if (i > start) addNormalizedUnique(words, seen, rawText.substring(start, i));
        }
        return words;
    }

    public static LinkedHashSet<String> sanitizeWords(Collection<String> rawWords) {
        LinkedHashSet<String> words = new LinkedHashSet<>();
        if (rawWords == null) return words;
        Set<String> seen = new HashSet<>();
        for (String raw : rawWords) addNormalizedUnique(words, seen, raw);
        return words;
    }

    private static void addNormalizedUnique(LinkedHashSet<String> out, Set<String> seen, String raw) {
        String normalized = normalizeWord(raw);
        if (!normalized.isEmpty() && normalized.length() <= MAX_WORD_LENGTH && seen.add(normalized.toLowerCase(Locale.ROOT))) {
            out.add(normalized);
        }
    }

    public static String formatExportText(List<String> words) {
        return (words == null || words.isEmpty()) ? "" : String.join("\n", words) + "\n";
    }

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

    private static String normalizeWord(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        int s = 0, e = raw.length();
        while (s < e && raw.charAt(s) <= ' ') s++;
        while (e > s && raw.charAt(e - 1) <= ' ') e--;
        if (s >= e) return "";
        StringBuilder sb = null;
        boolean prevWs = false;
        for (int i = s; i < e; i++) {
            char c = raw.charAt(i);
            boolean ws = c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == 0x0B;
            if (ws) {
                if (c != ' ' || prevWs) {
                    if (sb == null) { sb = new StringBuilder(e - s).append(raw, s, i); }
                    if (!prevWs) sb.append(' ');
                } else if (sb != null) {
                    sb.append(' ');
                }
                prevWs = true;
            } else {
                if (sb != null) sb.append(c);
                prevWs = false;
            }
        }
        return sb != null ? sb.toString() : (s == 0 && e == raw.length() ? raw : raw.substring(s, e));
    }

    private static final class Handles {
        final Class<?> ufcClass, museStatsClass, functionClass;
        final Method moduleGetInstance, moduleLoad, ufcRead, ufcUpdate;
        final Method protoParseBytes, protoToBuilder, protoMutableCopyList, builderCopyOnWrite, builderBuild, listIsModifiable;
        final Object museStatsEnum, museStatsDefault, museWordDefault;
        final Field museStatsWordsField, museWordTextField, builderInstanceField;
        final List<Field> museStatsExtraDeleteFields;

        private Handles(ClassLoader loader) throws Exception {
            Class<?> mmCls = Class.forName(MODULE_MANAGER_CLASS, false, loader);
            ufcClass = Class.forName(RamblerDynamicConfig.UFC_INTERFACE_CLASS, false, loader);
            Class<?> enumCls = Class.forName(RamblerDynamicConfig.UFC_FEATURE_ENUM_CLASS, false, loader);
            museStatsClass = Class.forName(RamblerDynamicConfig.MUSE_STATS_CLASS, false, loader);
            Class<?> wordCls = Class.forName(RamblerDynamicConfig.MUSE_WORD_CLASS, false, loader);
            Class<?> pbCls = Class.forName(RamblerDynamicConfig.PROTO_BASE_CLASS, false, loader);
            Class<?> bldCls = Class.forName(RamblerDynamicConfig.PROTO_BUILDER_CLASS, false, loader);
            Class<?> listCls = Class.forName(RamblerDynamicConfig.PROTO_LIST_CLASS, false, loader);
            functionClass = Class.forName(RamblerDynamicConfig.FUNCTION_INTERFACE_CLASS, false, loader);

            moduleGetInstance = mmCls.getMethod("getInstance", Context.class);
            moduleLoad = mmCls.getMethod(RamblerDynamicConfig.MODULE_LOAD_METHOD, Class.class);
            ufcRead = ufcClass.getMethod(RamblerDynamicConfig.UFC_READ_METHOD, enumCls, Class.class);
            ufcUpdate = ufcClass.getMethod(RamblerDynamicConfig.UFC_UPDATE_METHOD, enumCls, Class.class, functionClass);
            museStatsEnum = enumCls.getMethod(RamblerDynamicConfig.UFC_ENUM_FROM_ID_METHOD, int.class).invoke(null, 23);
            if (museStatsEnum == null) throw new IllegalStateException("MUSE_STATS enum lookup for id 23 returned null");

            museStatsDefault = museStatsClass.getField(RamblerDynamicConfig.MUSE_STATS_DEFAULT_FIELD).get(null);
            museStatsWordsField = museStatsClass.getField(RamblerDynamicConfig.MUSE_STATS_WORDS_FIELD);
            List<Field> extra = new ArrayList<>();
            String extraSpec = RamblerDynamicConfig.MUSE_STATS_EXTRA_DELETE_FIELDS;
            if (!RamblerEnhancementsSettings.isBlank(extraSpec)) {
                for (String raw : extraSpec.split(",")) {
                    String name = raw.trim();
                    if (name.isEmpty() || name.equals(RamblerDynamicConfig.MUSE_STATS_WORDS_FIELD)) continue;
                    try {
                        Field f = museStatsClass.getField(name);
                        if (listCls.isAssignableFrom(f.getType())) extra.add(f);
                    } catch (Throwable ignored) {}
                }
            }
            museStatsExtraDeleteFields = Collections.unmodifiableList(extra);
            museWordDefault = wordCls.getField(RamblerDynamicConfig.MUSE_WORD_DEFAULT_FIELD).get(null);
            museWordTextField = wordCls.getField(RamblerDynamicConfig.MUSE_WORD_TEXT_FIELD);

            protoParseBytes = pbCls.getMethod(RamblerDynamicConfig.PROTO_PARSE_METHOD, pbCls, byte[].class);
            protoToBuilder = pbCls.getMethod(RamblerDynamicConfig.PROTO_TO_BUILDER_METHOD);
            protoMutableCopyList = pbCls.getMethod(RamblerDynamicConfig.PROTO_MUTABLE_COPY_METHOD, listCls);
            builderCopyOnWrite = bldCls.getMethod(RamblerDynamicConfig.BUILDER_COPY_ON_WRITE_METHOD);
            builderBuild = bldCls.getMethod(RamblerDynamicConfig.BUILDER_BUILD_METHOD);
            builderInstanceField = bldCls.getField(RamblerDynamicConfig.BUILDER_INSTANCE_FIELD);
            listIsModifiable = listCls.getMethod(RamblerDynamicConfig.LIST_IS_MODIFIABLE_METHOD);
        }
    }

    private static final class PrefHandles {
        final Method getInstance, readString, writeString;
        private PrefHandles(ClassLoader loader) throws Exception {
            Class<?> prefsClass = Class.forName(RamblerDynamicConfig.PREFS_CLASS, false, loader);
            getInstance = prefsClass.getMethod(RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD, Context.class);
            readString = prefsClass.getMethod(RamblerDynamicConfig.PREFS_READ_STRING_METHOD, String.class, String.class);
            writeString = prefsClass.getMethod(RamblerDynamicConfig.PREFS_WRITE_STRING_METHOD, String.class, String.class);
        }
    }

    private static final class DynamicReflectiveBackend implements Backend {
        private static final class LoaderSlot<T> {
            final ClassLoader loader;
            final T handles;
            LoaderSlot(ClassLoader loader, T handles) { this.loader = loader; this.handles = handles; }
        }

        private volatile LoaderSlot<Handles> cachedHandles;
        private volatile LoaderSlot<PrefHandles> cachedPrefHandles;

        private static ClassLoader resolveLoader(Context context) {
            ClassLoader loader = context.getClassLoader();
            return loader != null ? loader : RamblerMuseStatsBridge.class.getClassLoader();
        }

        private Handles handles(Context context) {
            ClassLoader loader = resolveLoader(context);
            LoaderSlot<Handles> cur = cachedHandles;
            if (cur != null && cur.loader == loader) return cur.handles;
            try {
                Handles resolved = new Handles(loader);
                cachedHandles = new LoaderSlot<>(loader, resolved);
                return resolved;
            } catch (Throwable err) { Log.w(TAG, "MUSE_STATS handles unavailable", err); return null; }
        }

        private PrefHandles prefHandles(Context context) {
            ClassLoader loader = resolveLoader(context);
            LoaderSlot<PrefHandles> cur = cachedPrefHandles;
            if (cur != null && cur.loader == loader) return cur.handles;
            try {
                PrefHandles resolved = new PrefHandles(loader);
                cachedPrefHandles = new LoaderSlot<>(loader, resolved);
                return resolved;
            } catch (Throwable err) { Log.w(TAG, "Gboard Preferences handles unavailable", err); return null; }
        }

        private Object resolveStore(Context context, Handles h) throws Exception {
            Object mm = h.moduleGetInstance.invoke(null, context);
            return mm == null ? null : h.moduleLoad.invoke(mm, h.ufcClass);
        }

        private static String extractWordText(Handles h, Object item) throws Exception {
            return item != null && h.museWordTextField.get(item) instanceof String s ? s.trim() : null;
        }

        @Override
        public List<String> readWords(Context context) {
            Handles h = handles(context);
            if (h == null) return null;
            try {
                Object store = resolveStore(context, h);
                Object current = store == null ? null : h.ufcRead.invoke(store, h.museStatsEnum, h.museStatsClass);
                if (current == null) return null;
                List<?> rawList = (List<?>) h.museStatsWordsField.get(current);
                if (rawList == null || rawList.isEmpty()) return Collections.emptyList();
                List<String> result = new ArrayList<>(rawList.size());
                for (Object item : rawList) {
                    String value = extractWordText(h, item);
                    if (value != null && !value.isEmpty()) result.add(value);
                }
                return Collections.unmodifiableList(result);
            } catch (Throwable err) { Log.w(TAG, "Failed to read MUSE_STATS words", err); return null; }
        }

        @Override
        public boolean addWords(Context context, Collection<String> words) {
            List<String> additions = new ArrayList<>(words);
            return runUpdate(context, (h, draft, list) -> {
                Set<String> existing = new HashSet<>();
                for (Object item : list) {
                    String value = extractWordText(h, item);
                    if (value != null) existing.add(value.toLowerCase(Locale.ROOT));
                }
                for (String word : additions) {
                    if (existing.add(word.toLowerCase(Locale.ROOT))) {
                        list.add(h.protoParseBytes.invoke(null, h.museWordDefault, encodeWordProto(word)));
                    }
                }
            });
        }

        @Override
        public boolean removeWord(Context context, String word) {
            String targetLower = word.toLowerCase(Locale.ROOT);
            return applyToAllWordLists(context, (h, list) -> {
                for (int i = list.size() - 1; i >= 0; i--) {
                    String value = extractWordText(h, list.get(i));
                    if (value != null && targetLower.equals(value.toLowerCase(Locale.ROOT))) list.remove(i);
                }
            });
        }

        @Override
        public boolean clearAllWords(Context context) {
            return applyToAllWordLists(context, (h, list) -> list.clear());
        }

        private interface ListVisitor { void visit(Handles h, List<Object> list) throws Exception; }

        private boolean applyToAllWordLists(Context context, ListVisitor visitor) {
            return runUpdate(context, (h, draft, list) -> {
                visitor.visit(h, list);
                for (Field f : h.museStatsExtraDeleteFields) {
                    List<Object> extra = ensureMutableProtoList(h, draft, f);
                    if (extra != null) visitor.visit(h, extra);
                }
            });
        }

        @SuppressWarnings("unchecked")
        private static List<Object> ensureMutableProtoList(Handles h, Object draft, Field listField) throws Exception {
            Object rawList = listField.get(draft);
            if (rawList == null) return null;
            if (!Boolean.TRUE.equals(h.listIsModifiable.invoke(rawList))) {
                rawList = h.protoMutableCopyList.invoke(null, rawList);
                listField.set(draft, rawList);
            }
            return (List<Object>) rawList;
        }

        @Override
        public String readCustomInstruction(Context context) {
            PrefHandles ph = prefHandles(context);
            if (ph == null) return "";
            try {
                Object prefs = ph.getInstance.invoke(null, context);
                return prefs != null && ph.readString.invoke(prefs, CUSTOM_INSTRUCTION_PREF_KEY, "") instanceof String s ? s : "";
            } catch (Throwable err) { Log.w(TAG, "Failed to read Rambler custom instructions", err); return ""; }
        }

        @Override
        public boolean writeCustomInstruction(Context context, String value) {
            PrefHandles ph = prefHandles(context);
            if (ph == null) return false;
            try {
                Object prefs = ph.getInstance.invoke(null, context);
                if (prefs == null) return false;
                ph.writeString.invoke(prefs, CUSTOM_INSTRUCTION_PREF_KEY, value);
                return true;
            } catch (Throwable err) { Log.w(TAG, "Failed to write Rambler custom instructions", err); return false; }
        }

        private interface ListMutator {
            void mutate(Handles handles, Object draftStats, List<Object> mutableList) throws Exception;
        }

        private boolean runUpdate(Context context, ListMutator mutator) {
            Handles h = handles(context);
            if (h == null) return false;
            try {
                Object store = resolveStore(context, h);
                if (store == null || h.ufcRead.invoke(store, h.museStatsEnum, h.museStatsClass) == null) return false;
                CountDownLatch applied = new CountDownLatch(1);
                AtomicBoolean appliedOk = new AtomicBoolean(false);
                Object fnProxy = Proxy.newProxyInstance(h.functionClass.getClassLoader(), new Class<?>[]{h.functionClass},
                        (proxy, method, args) -> switch (method.getName()) {
                            case "apply" -> {
                                Object current = (args != null && args.length > 0) ? args[0] : null;
                                try {
                                    Object builder = h.protoToBuilder.invoke(current != null ? current : h.museStatsDefault);
                                    h.builderCopyOnWrite.invoke(builder);
                                    Object draft = h.builderInstanceField.get(builder);
                                    mutator.mutate(h, draft, ensureMutableProtoList(h, draft, h.museStatsWordsField));
                                    Object updated = h.builderBuild.invoke(builder);
                                    appliedOk.set(true);
                                    yield updated;
                                } finally { applied.countDown(); }
                            }
                            case "equals" -> args != null && args.length == 1 && proxy == args[0];
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "toString" -> "RamblerMuseStatsUpdater";
                            default -> null;
                        });
                h.ufcUpdate.invoke(store, h.museStatsEnum, h.museStatsClass, fnProxy);
                return applied.await(UPDATE_WAIT_TIMEOUT_MS, TimeUnit.MILLISECONDS) && appliedOk.get();
            } catch (Throwable err) { Log.w(TAG, "Failed to update MUSE_STATS", err); return false; }
        }
    }
}
