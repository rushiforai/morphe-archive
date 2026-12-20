package dev.srwi.gintype.extension.multiglide;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.UserDictionary;
import android.util.Log;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;

/**
 * Manages MultiGlide prefix Tries and BigramTables extracted at runtime directly from
 * Gboard's installed/downloaded Delight5 {@code .lm} language models, layered with
 * Gboard's dynamic language models ({@code USER_HISTORY}, {@code PERSONAL_DICTIONARY},
 * {@code CONTACTS}), Android's UserDictionary, and in-session committed words.
 */
public final class GboardMultiGlideDictionaryManager {

    private static final String TAG = "GboardMultiGlideDict";
    private static final long MISS_RETRY_COOLDOWN_MS = 1500L;
    private static final long REFRESH_PROBE_INTERVAL_MS = 10_000L;
    private static final int MAX_DIR_SCAN_DEPTH = 5;
    static final int MAX_ACTIVE_LANGUAGES = 4;

    public static final class LanguagePack {
        public final String lang;
        public final MultiGlideTrie trie;
        public final MultiGlideBigramTable bigrams;
        public final boolean hasDedicatedUmlauts;
        public final String sourcePath;
        public final long sourceLastModified;
        public final long sourceLength;
        public volatile String dynamicLmFingerprint = "";
        public volatile long dynamicLmTotalBytes = 0L;
        public final java.util.concurrent.locks.ReentrantReadWriteLock rwLock =
                new java.util.concurrent.locks.ReentrantReadWriteLock();

        public LanguagePack(String lang, MultiGlideTrie trie, MultiGlideBigramTable bigrams) {
            this(lang, trie, bigrams, false, "", 0L, 0L);
        }

        public LanguagePack(
                String lang,
                MultiGlideTrie trie,
                MultiGlideBigramTable bigrams,
                boolean hasDedicatedUmlauts,
                String sourcePath,
                long sourceLastModified,
                long sourceLength
        ) {
            this.lang = lang;
            this.trie = trie;
            this.bigrams = bigrams;
            this.hasDedicatedUmlauts = hasDedicatedUmlauts;
            this.sourcePath = sourcePath != null ? sourcePath : "";
            this.sourceLastModified = sourceLastModified;
            this.sourceLength = sourceLength;
        }

        boolean matches(File file, boolean umlauts) {
            if (this.hasDedicatedUmlauts != umlauts || file == null) {
                return false;
            }
            return this.sourcePath.equals(file.getAbsolutePath())
                    && this.sourceLastModified == file.lastModified()
                    && this.sourceLength == file.length();
        }
    }

    private static final String DELIGHT5_FACILITATOR_CLASS =
            "com.google.android.apps.inputmethod.libs.delight5.Delight5Facilitator";

    static final class DynamicLmSource {
        final File file;
        final int type;
        final String language;
        final String country;

        DynamicLmSource(File file, int type, String language, String country) {
            this.file = file;
            this.type = type;
            this.language = language != null ? language : "";
            this.country = country != null ? country : "";
        }
    }

    private static final Map<String, LanguagePack> PACKS = new ConcurrentHashMap<>();
    private static final Map<String, FutureTask<LanguagePack>> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final Map<String, Long> LAST_MISS_MS = new ConcurrentHashMap<>();
    private static final Map<String, Long> LAST_REFRESH_PROBE_MS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> COMMIT_COUNTS = new ConcurrentHashMap<>();
    private static final Map<String, String> COMMIT_DISPLAY_FORMS = new ConcurrentHashMap<>();
    private static final Object REFLECTION_LOCK = new Object();
    private static final ExecutorService LOADER_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "GboardMultiGlideDictLoader");
        t.setDaemon(true);
        return t;
    });

    private static volatile Method getFacilitatorNoArgMethod;
    private static volatile Method getFacilitatorContextMethod;
    private static volatile Method getLocaleMethod;
    private static volatile Field facilitatorLocaleListField;
    private static volatile List<Method> facilitatorLmListMethods;
    private static volatile List<Method> facilitatorLmCollectionMethods;
    private static volatile Field lmDescFileField;
    private static volatile Field lmDescLangField;
    private static volatile Field lmDescTypeField;
    private static volatile boolean reflectionProbed = false;

    private GboardMultiGlideDictionaryManager() {}

    public static String detectActiveLanguage(Context context) {
        List<String> langs = detectActiveLanguages(context);
        return langs.isEmpty() ? "de" : langs.get(0);
    }

    /**
     * Detects all active Gboard languages in priority order (primary language first, followed by
     * secondary multilingual languages from {@code Delight5Facilitator}'s active locale list and
     * loaded {@code MAIN} LM descriptors), deduplicated and capped at {@link #MAX_ACTIVE_LANGUAGES}.
     */
    public static List<String> detectActiveLanguages(Context context) {
        List<String> out = new ArrayList<>(MAX_ACTIVE_LANGUAGES);
        try {
            Object facilitator = getDelight5Facilitator(context);
            if (facilitator != null) {
                if (getLocaleMethod != null) {
                    Object localeObj = getLocaleMethod.invoke(facilitator);
                    if (localeObj instanceof Locale) {
                        addNormalizedLanguage(out, ((Locale) localeObj).getLanguage());
                    }
                }
                collectActiveLocalesFromFacilitatorField(facilitator, out);
                collectMainLmLanguagesFromFacilitator(facilitator, out);
            }
        } catch (Throwable ignored) {
        }
        if (out.isEmpty()) {
            try {
                Locale def = Locale.getDefault();
                if (def != null) {
                    addNormalizedLanguage(out, def.getLanguage());
                }
            } catch (Throwable ignored) {
            }
        }
        if (out.isEmpty()) {
            out.add("de");
        }
        return out;
    }

    private static void addNormalizedLanguage(List<String> out, String rawLang) {
        if (rawLang == null || rawLang.trim().isEmpty() || out.size() >= MAX_ACTIVE_LANGUAGES) {
            return;
        }
        String norm = normalizeLanguageKey(rawLang);
        if (!out.contains(norm)) {
            out.add(norm);
        }
    }

    private static void collectActiveLocalesFromFacilitatorField(Object facilitator, List<String> out) {
        try {
            Field f = facilitatorLocaleListField;
            if (f == null) {
                f = findLocaleListField(facilitator);
                if (f != null) {
                    facilitatorLocaleListField = f;
                }
            }
            if (f == null) return;
            Object val = f.get(facilitator);
            if (val instanceof List<?>) {
                List<?> list = (List<?>) val;
                for (int i = 0; i < list.size() && out.size() < MAX_ACTIVE_LANGUAGES; i++) {
                    Object item = list.get(i);
                    if (item instanceof Locale) {
                        addNormalizedLanguage(out, ((Locale) item).getLanguage());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static Field findLocaleListField(Object facilitator) {
        if (facilitator == null) return null;
        try {
            Field sField = facilitator.getClass().getDeclaredField("s");
            if (!Modifier.isStatic(sField.getModifiers()) && List.class.isAssignableFrom(sField.getType())) {
                sField.setAccessible(true);
                Object val = sField.get(facilitator);
                if (isLocaleList(val)) {
                    return sField;
                }
            }
        } catch (Throwable ignored) {
        }
        for (Field f : facilitator.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) {
                continue;
            }
            try {
                f.setAccessible(true);
                Object val = f.get(facilitator);
                if (isLocaleList(val)) {
                    return f;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static boolean isLocaleList(Object val) {
        if (!(val instanceof List<?>)) return false;
        List<?> list = (List<?>) val;
        return !list.isEmpty() && list.get(0) instanceof Locale;
    }

    private static void collectMainLmLanguagesFromFacilitator(Object facilitator, List<String> out) {
        List<Method> methods = facilitatorLmListMethods;
        if (methods == null || out.size() >= MAX_ACTIVE_LANGUAGES) return;
        for (Method listMethod : methods) {
            Object listObj;
            try {
                listObj = listMethod.invoke(facilitator);
            } catch (Throwable ignored) {
                continue;
            }
            if (!(listObj instanceof List<?>)) continue;
            List<?> descriptors = (List<?>) listObj;
            for (int i = 0; i < descriptors.size() && out.size() < MAX_ACTIVE_LANGUAGES; i++) {
                Object desc = descriptors.get(i);
                if (desc == null) continue;
                Integer type = extractDescriptorType(desc);
                if (type != null && type != 1) continue;
                String descLang = extractDescriptorLanguage(desc);
                if (descLang != null && !descLang.isEmpty()) {
                    File file = extractDescriptorFile(desc);
                    if (file != null && GboardLmReader.isLmFile(file)) {
                        addNormalizedLanguage(out, descLang);
                    }
                }
            }
        }
    }

    public static List<LanguagePack> getOrScheduleLoads(
            Context context,
            List<String> langs,
            boolean hasDedicatedUmlauts
    ) {
        if (langs == null || langs.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<LanguagePack> ready = new ArrayList<>(langs.size());
        for (int i = 0; i < langs.size(); i++) {
            LanguagePack pack = getOrScheduleLoad(context, langs.get(i), hasDedicatedUmlauts);
            if (pack != null) {
                ready.add(pack);
            }
        }
        return ready;
    }

    public static List<LanguagePack> getLoadedIfReady(List<String> langs, boolean hasDedicatedUmlauts) {
        if (langs == null || langs.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<LanguagePack> ready = new ArrayList<>(langs.size());
        for (int i = 0; i < langs.size(); i++) {
            LanguagePack pack = getLoadedIfReady(langs.get(i), hasDedicatedUmlauts);
            if (pack != null) {
                ready.add(pack);
            }
        }
        return ready;
    }

    public static List<LanguagePack> loadBlockingIfNeeded(
            Context context,
            List<String> langs,
            boolean hasDedicatedUmlauts
    ) {
        if (langs == null || langs.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<LanguagePack> ready = new ArrayList<>(langs.size());
        for (int i = 0; i < langs.size(); i++) {
            String lang = langs.get(i);
            // Block (within UI timeout) only for the primary language; schedule secondary packs
            // asynchronously so multilingual decoding never stalls the UI thread.
            LanguagePack pack = (i == 0)
                    ? loadBlockingIfNeeded(context, lang, hasDedicatedUmlauts)
                    : getOrScheduleLoad(context, lang, hasDedicatedUmlauts);
            if (pack != null) {
                ready.add(pack);
            }
        }
        return ready;
    }

    public static LanguagePack getOrScheduleLoad(Context context, String lang, boolean hasDedicatedUmlauts) {
        String key = normalizeLanguageKey(lang);
        LanguagePack existing = PACKS.get(key);
        long now = System.currentTimeMillis();

        if (existing != null && existing.hasDedicatedUmlauts == hasDedicatedUmlauts) {
            if (context != null) {
                Long lastProbe = LAST_REFRESH_PROBE_MS.get(key);
                if (lastProbe == null || now - lastProbe >= REFRESH_PROBE_INTERVAL_MS) {
                    LAST_REFRESH_PROBE_MS.put(key, now);
                    Context appContext = context.getApplicationContext() != null
                            ? context.getApplicationContext()
                            : context;
                    scheduleLoadTask(appContext, key, hasDedicatedUmlauts, true);
                }
            }
            return existing;
        }

        if (existing == null) {
            Long lastMiss = LAST_MISS_MS.get(key);
            if (lastMiss != null && now - lastMiss < MISS_RETRY_COOLDOWN_MS) {
                return null;
            }
        }

        if (context == null) return existing;

        Context appContext = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        scheduleLoadTask(appContext, key, hasDedicatedUmlauts, false);
        return existing;
    }

    public static LanguagePack getLoadedIfReady(String lang, boolean hasDedicatedUmlauts) {
        String key = normalizeLanguageKey(lang);
        LanguagePack existing = PACKS.get(key);
        if (existing != null && existing.hasDedicatedUmlauts == hasDedicatedUmlauts) {
            return existing;
        }
        return null;
    }

    public static LanguagePack loadBlockingIfNeeded(Context context, String lang, boolean hasDedicatedUmlauts) {
        String key = normalizeLanguageKey(lang);
        LanguagePack existing = PACKS.get(key);
        if (existing != null && existing.hasDedicatedUmlauts == hasDedicatedUmlauts) {
            return existing;
        }
        if (context == null) return existing;

        Long lastMiss = LAST_MISS_MS.get(key);
        if (existing == null && lastMiss != null && System.currentTimeMillis() - lastMiss < MISS_RETRY_COOLDOWN_MS) {
            return null;
        }

        Context appContext = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        FutureTask<LanguagePack> task = scheduleLoadTask(appContext, key, hasDedicatedUmlauts, false);
        try {
            LanguagePack loaded = isMainThread()
                    ? task.get(UI_THREAD_LOAD_TIMEOUT_MS, java.util.concurrent.TimeUnit.MILLISECONDS)
                    : task.get();
            if (loaded != null) {
                return loaded;
            }
        } catch (java.util.concurrent.TimeoutException e) {
            Log.w(TAG, "Timed out waiting " + UI_THREAD_LOAD_TIMEOUT_MS
                    + "ms on UI thread for Gboard LM load (" + key + "); continuing asynchronously");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            Log.w(TAG, "Blocking Gboard LM load failed for " + key, e.getCause());
        }
        LanguagePack current = PACKS.get(key);
        if (current != null && current.hasDedicatedUmlauts == hasDedicatedUmlauts) {
            return current;
        }
        return existing;
    }

    private static final long UI_THREAD_LOAD_TIMEOUT_MS = 150L;

    private static boolean isMainThread() {
        try {
            android.os.Looper main = android.os.Looper.getMainLooper();
            return main != null && android.os.Looper.myLooper() == main;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static FutureTask<LanguagePack> scheduleLoadTask(
            Context appContext,
            String key,
            boolean hasDedicatedUmlauts,
            boolean onlyIfFileChanged
    ) {
        String requestKey = key + "|" + (hasDedicatedUmlauts ? '1' : '0');
        FutureTask<LanguagePack> existingTask = IN_FLIGHT.get(requestKey);
        if (existingTask != null) {
            return existingTask;
        }

        final FutureTask<LanguagePack>[] holder = new FutureTask[1];
        FutureTask<LanguagePack> task = new FutureTask<>(() -> {
            try {
                LanguagePack current = PACKS.get(key);
                if (onlyIfFileChanged && current != null && current.hasDedicatedUmlauts == hasDedicatedUmlauts) {
                    File liveLm = resolveLmFile(appContext, key);
                    if (liveLm == null || current.matches(liveLm, hasDedicatedUmlauts)) {
                        boolean needsFullRebuild = refreshDynamicSourcesIfChanged(appContext, current, key);
                        if (!needsFullRebuild) {
                            return current;
                        }
                    }
                } else if (!onlyIfFileChanged && current != null && current.hasDedicatedUmlauts == hasDedicatedUmlauts) {
                    return current;
                }

                LanguagePack loaded = buildLanguagePack(appContext, key, hasDedicatedUmlauts);
                if (loaded != null) {
                    PACKS.put(key, loaded);
                    LAST_MISS_MS.remove(key);
                    LAST_REFRESH_PROBE_MS.put(key, System.currentTimeMillis());
                    return loaded;
                }
                LAST_MISS_MS.put(key, System.currentTimeMillis());
                return PACKS.get(key);
            } catch (Throwable t) {
                LAST_MISS_MS.put(key, System.currentTimeMillis());
                Log.w(TAG, "Gboard LM load failed for " + key, t);
                return PACKS.get(key);
            } finally {
                IN_FLIGHT.remove(requestKey, holder[0]);
            }
        });
        holder[0] = task;

        FutureTask<LanguagePack> raced = IN_FLIGHT.putIfAbsent(requestKey, task);
        if (raced != null) {
            return raced;
        }
        LOADER_EXECUTOR.execute(task);
        return task;
    }

    private static LanguagePack buildLanguagePack(
            Context context,
            String key,
            boolean hasDedicatedUmlauts
    ) throws IOException {
        File lmFile = resolveLmFile(context, key);
        if (lmFile == null) {
            return null;
        }
        long startNs = System.nanoTime();
        GboardLmReader.LmDictionaries dicts = GboardLmReader.read(lmFile, key, hasDedicatedUmlauts);
        List<DynamicLmSource> dynamicSources = resolveDynamicLmSources(context, key);
        int dynamicMerged = mergeDynamicLmSources(
                context, dynamicSources, dicts.trie, dicts.bigrams, key, hasDedicatedUmlauts);
        loadUserDictionaryIntoTrie(context, dicts.trie, key, hasDedicatedUmlauts);
        applyRecordedCommits(dicts.trie, key, hasDedicatedUmlauts);
        dicts.trie.compact();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.i(TAG, "Loaded Gboard LM for '" + key + "' from " + lmFile.getName()
                    + " in " + elapsedMs + " ms (words=" + dicts.cleanWordCount
                    + ", compounds=" + dicts.compoundWordCount
                    + ", bigrams=" + dicts.bigramCount
                    + ", dynamicMerged=" + dynamicMerged + ")");
        }
        LanguagePack pack = new LanguagePack(
                key,
                dicts.trie,
                dicts.bigrams,
                hasDedicatedUmlauts,
                lmFile.getAbsolutePath(),
                lmFile.lastModified(),
                lmFile.length());
        pack.dynamicLmFingerprint = computeDynamicLmFingerprint(dynamicSources);
        pack.dynamicLmTotalBytes = computeDynamicLmTotalBytes(dynamicSources);
        return pack;
    }

    private static File resolveLmFile(Context context, String langKey) {
        if (context == null) return null;

        // 1. Primary: query Delight5Facilitator's live loaded main LM descriptors.
        File fromFacilitator = findLmFromFacilitator(context, langKey);
        if (fromFacilitator != null) {
            return fromFacilitator;
        }

        // 2. Fallback: scan Gboard app storage (superpacks / delight) for an unpacked main .lm.
        return scanDiskForMainLm(context, langKey);
    }

    private static File findLmFromFacilitator(Context context, String langKey) {
        try {
            Object facilitator = getDelight5Facilitator(context);
            if (facilitator == null || facilitatorLmListMethods == null) {
                return null;
            }
            for (Method listMethod : facilitatorLmListMethods) {
                Object listObj;
                try {
                    listObj = listMethod.invoke(facilitator);
                } catch (Throwable ignored) {
                    continue;
                }
                if (!(listObj instanceof List<?>)) continue;
                List<?> descriptors = (List<?>) listObj;
                File match = pickMatchingDescriptorFile(descriptors, langKey);
                if (match != null) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static File pickMatchingDescriptorFile(List<?> descriptors, String langKey) {
        if (descriptors == null || descriptors.isEmpty()) return null;
        File fallbackAnyMainLm = null;
        for (Object desc : descriptors) {
            if (desc == null) continue;
            File file = extractDescriptorFile(desc);
            if (file == null || !GboardLmReader.isLmFile(file)) {
                continue;
            }
            Integer type = extractDescriptorType(desc);
            // Type 1 == Lyxi.MAIN; ignore user history / contacts / shortcuts if present.
            if (type != null && type != 1) {
                continue;
            }
            String descLang = extractDescriptorLanguage(desc);
            if (languageMatches(descLang, langKey) || filenameMatchesLanguage(file.getName(), langKey)) {
                return file;
            }
            if (fallbackAnyMainLm == null && descLang == null) {
                fallbackAnyMainLm = file;
            }
        }
        return fallbackAnyMainLm;
    }

    private static File extractDescriptorFile(Object desc) {
        try {
            Field cached = lmDescFileField;
            if (cached != null && cached.getDeclaringClass().isInstance(desc)) {
                Object v = cached.get(desc);
                if (v instanceof String) {
                    File f = new File((String) v);
                    if (f.isFile()) return f;
                }
            }
            for (Field f : desc.getClass().getDeclaredFields()) {
                if (f.getType() != String.class || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(desc);
                if (!(val instanceof String)) continue;
                String s = (String) val;
                if (s.startsWith("/")) {
                    File file = new File(s);
                    if (file.isFile()) {
                        lmDescFileField = f;
                        return file;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String extractDescriptorLanguage(Object desc) {
        try {
            Field cached = lmDescLangField;
            if (cached != null && cached.getDeclaringClass().isInstance(desc)) {
                Object v = cached.get(desc);
                if (v instanceof String && !((String) v).isEmpty()) {
                    return (String) v;
                }
            }
            // In Lyxj proto: fields are (f=path, i=language, j=country). Pick shortest lowercase tag [2..3] chars or BCP47 tag.
            String candidate = null;
            Field candidateField = null;
            for (Field f : desc.getClass().getDeclaredFields()) {
                if (f.getType() != String.class || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(desc);
                if (!(val instanceof String)) continue;
                String s = (String) val;
                if (s.isEmpty() || s.startsWith("/")) continue;
                boolean allLower = true;
                for (int i = 0; i < s.length(); i++) {
                    char c = s.charAt(i);
                    if (!(c >= 'a' && c <= 'z') && c != '-') {
                        allLower = false;
                        break;
                    }
                }
                if (allLower && s.length() >= 2 && s.length() <= 8) {
                    candidate = s;
                    candidateField = f;
                    break;
                }
            }
            if (candidateField != null) {
                lmDescLangField = candidateField;
            }
            return candidate;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer extractDescriptorType(Object desc) {
        try {
            Field cached = lmDescTypeField;
            if (cached != null && cached.getDeclaringClass().isInstance(desc)) {
                return cached.getInt(desc);
            }
            // Prefer int field equal to 1 when path exists, or inspect named 'e' as hint.
            Field fallbackField = null;
            for (Field f : desc.getClass().getDeclaredFields()) {
                if (f.getType() != int.class || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                if ("e".equals(f.getName())) {
                    lmDescTypeField = f;
                    return f.getInt(desc);
                }
                int v = f.getInt(desc);
                if (v >= 1 && v <= 20 && !"b".equals(f.getName()) && !"c".equals(f.getName())) {
                    fallbackField = f;
                }
            }
            if (fallbackField != null) {
                lmDescTypeField = fallbackField;
                return fallbackField.getInt(desc);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static File scanDiskForMainLm(Context context, String langKey) {
        List<File> roots = new ArrayList<>(6);
        File filesDir = context.getFilesDir();
        if (filesDir != null) {
            roots.add(new File(filesDir, "superpacks"));
            roots.add(new File(filesDir, "delight"));
            roots.add(new File(filesDir, "delight5"));
            roots.add(filesDir);
        }
        try {
            File noBackup = context.getNoBackupFilesDir();
            if (noBackup != null) {
                roots.add(noBackup);
            }
        } catch (Throwable ignored) {
        }

        File bestExact = null;
        for (File root : roots) {
            if (root == null || !root.isDirectory()) continue;
            Deque<File> stack = new ArrayDeque<>();
            Deque<Integer> depths = new ArrayDeque<>();
            stack.push(root);
            depths.push(0);
            while (!stack.isEmpty()) {
                File dir = stack.pop();
                int depth = depths.pop();
                File[] children = dir.listFiles();
                if (children == null) continue;
                for (File child : children) {
                    if (child.isDirectory()) {
                        if (depth < MAX_DIR_SCAN_DEPTH) {
                            String dn = child.getName().toLowerCase(Locale.ROOT);
                            if (dn.contains("delight") || dn.contains("superpacks") || depth < 2
                                    || dn.contains("lm") || dn.contains("fst") || dn.contains("lang")) {
                                stack.push(child);
                                depths.push(depth + 1);
                            }
                        }
                    } else if (child.isFile()) {
                        String name = child.getName().toLowerCase(Locale.ROOT);
                        if (!name.endsWith(".lm") && !name.contains("main")) continue;
                        if (name.contains("userhistory") || name.contains("contacts")
                                || name.contains("shortcut") || name.contains("blocklist")) {
                            continue;
                        }
                        if (child.length() < 100_000L || !GboardLmReader.isLmFile(child)) {
                            continue;
                        }
                        if (filenameMatchesLanguage(name, langKey)) {
                            if (bestExact == null || child.lastModified() > bestExact.lastModified()) {
                                bestExact = child;
                            }
                        }
                    }
                }
            }
            if (bestExact != null) {
                return bestExact;
            }
        }
        return null;
    }

    private static boolean languageMatches(String candidate, String targetKey) {
        if (candidate == null || candidate.isEmpty()) return false;
        String norm = normalizeLanguageKey(candidate);
        return targetKey.equals(norm);
    }

    private static boolean filenameMatchesLanguage(String filename, String targetKey) {
        String lower = filename.toLowerCase(Locale.ROOT);
        return lower.startsWith(targetKey + "-")
                || lower.startsWith(targetKey + "_")
                || lower.contains("/" + targetKey + "-")
                || lower.contains("/" + targetKey + "_")
                || lower.contains("-" + targetKey + "-")
                || lower.contains("_" + targetKey + "_")
                || lower.endsWith("_" + targetKey)
                || lower.endsWith("-" + targetKey)
                || lower.contains("_" + targetKey + ".")
                || lower.contains("-" + targetKey + ".");
    }

    private static List<DynamicLmSource> resolveDynamicLmSources(Context context, String langKey) {
        List<DynamicLmSource> out = new ArrayList<>();
        if (context == null) return out;
        Set<String> seenPaths = new HashSet<>();

        // 1. Query Delight5Facilitator's Collection/Set/List descriptor methods for active dynamic LMs.
        try {
            Object facilitator = getDelight5Facilitator(context);
            List<Method> methods = facilitatorLmCollectionMethods;
            if (facilitator != null && methods != null) {
                for (Method colMethod : methods) {
                    Object colObj;
                    try {
                        colObj = colMethod.invoke(facilitator);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    if (!(colObj instanceof Collection<?>)) continue;
                    for (Object desc : (Collection<?>) colObj) {
                        if (desc == null) continue;
                        Integer type = extractDescriptorType(desc);
                        if (type == null || !isSupportedDynamicLmType(type)) continue;
                        File file = extractDescriptorFile(desc);
                        if (file == null || !file.isFile() || file.length() <= 0L) continue;
                        String descLang = extractDescriptorLanguage(desc);
                        // Contacts and personal dictionaries may be language-agnostic (empty lang).
                        boolean langOk = (descLang == null || descLang.isEmpty())
                                || languageMatches(descLang, langKey)
                                || filenameMatchesLanguage(file.getName(), langKey);
                        if (!langOk) continue;
                        String path = file.getAbsolutePath();
                        if (seenPaths.add(path)) {
                            out.add(new DynamicLmSource(file, type, descLang, ""));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Disk-scan fallback for userhistory / personal / contacts dynamic LM files.
        scanDiskForDynamicLms(context, langKey, seenPaths, out);
        return out;
    }

    private static boolean isSupportedDynamicLmType(int type) {
        return type == GboardDynamicLmReader.LM_TYPE_USER_HISTORY
                || type == GboardDynamicLmReader.LM_TYPE_PERSONAL_DICTIONARY
                || type == GboardDynamicLmReader.LM_TYPE_CONTACTS;
    }

    private static void scanDiskForDynamicLms(
            Context context,
            String langKey,
            Set<String> seenPaths,
            List<DynamicLmSource> out
    ) {
        List<File> roots = new ArrayList<>(5);
        File filesDir = context.getFilesDir();
        if (filesDir != null) {
            roots.add(new File(filesDir, "personal"));
            roots.add(new File(filesDir, "delight"));
            roots.add(new File(filesDir, "delight5"));
            roots.add(filesDir);
        }
        try {
            File noBackup = context.getNoBackupFilesDir();
            if (noBackup != null) {
                roots.add(noBackup);
            }
        } catch (Throwable ignored) {
        }

        for (File root : roots) {
            if (root == null || !root.isDirectory()) continue;
            Deque<File> stack = new ArrayDeque<>();
            Deque<Integer> depths = new ArrayDeque<>();
            stack.push(root);
            depths.push(0);
            while (!stack.isEmpty()) {
                File dir = stack.pop();
                int depth = depths.pop();
                File[] children = dir.listFiles();
                if (children == null) continue;
                for (File child : children) {
                    if (child.isDirectory()) {
                        if (depth < MAX_DIR_SCAN_DEPTH) {
                            String dn = child.getName().toLowerCase(Locale.ROOT);
                            if (dn.contains("personal") || dn.contains("user")
                                    || dn.contains("delight") || dn.contains("lm")
                                    || depth < 2) {
                                stack.push(child);
                                depths.push(depth + 1);
                            }
                        }
                    } else if (child.isFile() && child.length() > 0L) {
                        String name = child.getName().toLowerCase(Locale.ROOT);
                        if (name.endsWith(".tmp") || name.endsWith(".bak") || name.contains("blocklist")) {
                            continue;
                        }
                        int type = -1;
                        if (name.contains("userhistory")) {
                            type = GboardDynamicLmReader.LM_TYPE_USER_HISTORY;
                        } else if (name.contains("personal")) {
                            type = GboardDynamicLmReader.LM_TYPE_PERSONAL_DICTIONARY;
                        } else if (name.contains("contacts")) {
                            type = GboardDynamicLmReader.LM_TYPE_CONTACTS;
                        }
                        if (type < 0) continue;
                        if (type == GboardDynamicLmReader.LM_TYPE_USER_HISTORY
                                && !filenameMatchesLanguage(name, langKey)
                                && !name.equals("userhistory.lm")
                                && !name.startsWith("userhistory.")) {
                            // UserHistory files for other locales (e.g. fr_fr when active is en) are skipped.
                            if (containsOtherLocaleTag(name, langKey)) {
                                continue;
                            }
                        }
                        String path = child.getAbsolutePath();
                        if (seenPaths.add(path)) {
                            out.add(new DynamicLmSource(child, type, langKey, ""));
                        }
                    }
                }
            }
        }
    }

    private static boolean containsOtherLocaleTag(String lowerFilename, String langKey) {
        // Detect patterns like "userhistory.en_us" or "userhistory_de-de" belonging to another language.
        int dot = lowerFilename.indexOf('.');
        String tail = dot >= 0 ? lowerFilename.substring(dot + 1) : lowerFilename;
        if (tail.length() >= 2 && tail.length() <= 10) {
            int sep = tail.indexOf('_');
            if (sep < 0) sep = tail.indexOf('-');
            if (sep == 2 || sep == 3) {
                String prefix = tail.substring(0, sep);
                boolean allAlpha = true;
                for (int i = 0; i < prefix.length(); i++) {
                    char c = prefix.charAt(i);
                    if (c < 'a' || c > 'z') {
                        allAlpha = false;
                        break;
                    }
                }
                if (allAlpha && !prefix.equals(langKey)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int mergeDynamicLmSources(
            Context context,
            List<DynamicLmSource> sources,
            MultiGlideTrie trie,
            MultiGlideBigramTable bigrams,
            String lang,
            boolean hasDedicatedUmlauts
    ) {
        if (sources == null || sources.isEmpty() || trie == null) {
            return 0;
        }
        int totalMerged = 0;
        for (int i = 0; i < sources.size(); i++) {
            DynamicLmSource src = sources.get(i);
            GboardDynamicLmReader.DynamicLmEntries entries = GboardDynamicLmReader.read(
                    context, src.file, src.type, src.language, src.country);
            int merged = GboardDynamicLmReader.mergeIntoPack(
                    entries, trie, bigrams, lang, hasDedicatedUmlauts);
            if (Log.isLoggable(TAG, Log.DEBUG)) {
                Log.d(TAG, "DynamicLm source for '" + lang + "': type=" + src.type
                        + " file=" + src.file.getName() + " size=" + src.file.length()
                        + " merged=" + merged);
            }
            totalMerged += merged;
        }
        return totalMerged;
    }

    private static String computeDynamicLmFingerprint(List<DynamicLmSource> sources) {
        if (sources == null || sources.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(sources.size() * 48);
        for (int i = 0; i < sources.size(); i++) {
            DynamicLmSource src = sources.get(i);
            sb.append(src.type).append(':')
                    .append(src.file.getAbsolutePath()).append(':')
                    .append(src.file.lastModified()).append(':')
                    .append(src.file.length()).append(';');
        }
        return sb.toString();
    }

    private static long computeDynamicLmTotalBytes(List<DynamicLmSource> sources) {
        if (sources == null || sources.isEmpty()) return 0L;
        long total = 0L;
        for (int i = 0; i < sources.size(); i++) {
            total += sources.get(i).file.length();
        }
        return total;
    }

    /**
     * Refreshes dynamic LMs when their metadata changes. Returns {@code true} when dynamic LMs
     * shrank/cleared (e.g. user deleted learned words in Gboard), signaling the caller to perform
     * a clean background pack rebuild so deleted words are removed from the trie.
     */
    private static boolean refreshDynamicSourcesIfChanged(Context appContext, LanguagePack pack, String key) {
        if (appContext == null || pack == null) return false;
        try {
            List<DynamicLmSource> sources = resolveDynamicLmSources(appContext, key);
            String newFp = computeDynamicLmFingerprint(sources);
            if (newFp.equals(pack.dynamicLmFingerprint)) {
                return false;
            }
            long newTotalBytes = computeDynamicLmTotalBytes(sources);
            if (newTotalBytes < pack.dynamicLmTotalBytes) {
                return true;
            }
            // Read dynamic LMs outside the write lock so decoding is never stalled on file I/O.
            List<GboardDynamicLmReader.DynamicLmEntries> fetched = new ArrayList<>(sources.size());
            for (int i = 0; i < sources.size(); i++) {
                DynamicLmSource src = sources.get(i);
                fetched.add(GboardDynamicLmReader.read(
                        appContext, src.file, src.type, src.language, src.country));
            }
            pack.rwLock.writeLock().lock();
            try {
                int merged = 0;
                for (int i = 0; i < fetched.size(); i++) {
                    merged += GboardDynamicLmReader.mergeIntoPack(
                            fetched.get(i), pack.trie, pack.bigrams, key, pack.hasDedicatedUmlauts);
                }
                loadUserDictionaryIntoTrie(appContext, pack.trie, key, pack.hasDedicatedUmlauts);
                applyRecordedCommits(pack.trie, key, pack.hasDedicatedUmlauts);
                pack.trie.compact();
                pack.dynamicLmFingerprint = newFp;
                pack.dynamicLmTotalBytes = newTotalBytes;
                if (Log.isLoggable(TAG, Log.DEBUG)) {
                    Log.i(TAG, "Refreshed dynamic LMs for '" + key + "' (merged=" + merged + ")");
                }
            } finally {
                pack.rwLock.writeLock().unlock();
            }
        } catch (Throwable t) {
            Log.w(TAG, "Incremental dynamic LM refresh failed for " + key + ": " + t.getMessage());
        }
        return false;
    }

    private static void applyRecordedCommits(MultiGlideTrie trie, String key, boolean hasDedicatedUmlauts) {
        String prefix = key + "|";
        for (Map.Entry<String, Integer> entry : COMMIT_COUNTS.entrySet()) {
            if (!entry.getKey().startsWith(prefix)) continue;
            if (entry.getValue() < KineticaConstants.PERSONAL_MERGE_MIN_COUNT) continue;
            String display = COMMIT_DISPLAY_FORMS.get(entry.getKey());
            String word = (display != null && !display.isEmpty())
                    ? display
                    : entry.getKey().substring(prefix.length());
            int existingFreq = trie.lookupFrequency(word);
            int freqByte = Math.min(255, Math.max(128, existingFreq + 8));
            boolean isProper = word.length() > 0 && Character.isUpperCase(word.charAt(0));
            MultiGlideDictionaryLoader.insertWordIntoTrie(
                    trie, word, freqByte, isProper, key, hasDedicatedUmlauts);
        }
    }

    public static void loadUserDictionaryIntoTrie(Context context, MultiGlideTrie trie, String lang) {
        loadUserDictionaryIntoTrie(context, trie, lang, false);
    }

    public static void loadUserDictionaryIntoTrie(
            Context context,
            MultiGlideTrie trie,
            String lang,
            boolean hasDedicatedUmlauts
    ) {
        if (context == null || trie == null) return;
        String targetKey = normalizeLanguageKey(lang);
        try {
            ContentResolver cr = context.getContentResolver();
            if (cr == null) return;
            Uri uri = UserDictionary.Words.CONTENT_URI;
            String[] projection = new String[] {
                    UserDictionary.Words.WORD,
                    UserDictionary.Words.FREQUENCY,
                    UserDictionary.Words.LOCALE
            };
            try (Cursor cursor = cr.query(uri, projection, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int wordCol = cursor.getColumnIndex(UserDictionary.Words.WORD);
                    int freqCol = cursor.getColumnIndex(UserDictionary.Words.FREQUENCY);
                    int localeCol = cursor.getColumnIndex(UserDictionary.Words.LOCALE);
                    do {
                        String entryLocale = (localeCol >= 0) ? cursor.getString(localeCol) : null;
                        if (entryLocale != null && !entryLocale.trim().isEmpty()
                                && !languageMatches(entryLocale, targetKey)) {
                            continue;
                        }
                        String word = (wordCol >= 0) ? cursor.getString(wordCol) : null;
                        if (word != null && word.length() >= 2) {
                            int rawFreq = (freqCol >= 0) ? cursor.getInt(freqCol) : 128;
                            int freqByte = Math.max(120, Math.min(255, rawFreq > 0 ? rawFreq : 128));
                            boolean isProper = Character.isUpperCase(word.charAt(0));
                            MultiGlideDictionaryLoader.insertWordIntoTrie(
                                    trie, word, freqByte, isProper, lang, hasDedicatedUmlauts);
                        }
                    } while (cursor.moveToNext());
                }
            }
        } catch (Throwable t) {
            Log.w("GboardMultiGlideDict", "UserDictionary query skipped: " + t.getMessage());
        }
    }

    /**
     * Learns an in-session committed word into the active MultiGlideTrie & BigramTable.
     * Persistent learned words come directly from Gboard's {@code USER_HISTORY} Dynamic LM
     * and Android's {@code UserDictionary}.
     */
    public static void recordCommittedWord(String prevWord, String committedWord, String lang) {
        if (!GboardDynamicLmReader.isValidLearnedWord(committedWord)) return;
        String key = normalizeLanguageKey(lang);

        String countKey = key + "|" + committedWord.toLowerCase(Locale.ROOT);
        COMMIT_DISPLAY_FORMS.merge(countKey, committedWord, (existing, incoming) -> {
            if (incoming.length() > 0 && Character.isUpperCase(incoming.charAt(0))) {
                return incoming;
            }
            return existing;
        });
        int commits = COMMIT_COUNTS.merge(countKey, 1, Integer::sum);

        LanguagePack pack = PACKS.get(key);
        if (pack == null) return;

        boolean learnWord = commits >= KineticaConstants.PERSONAL_MERGE_MIN_COUNT;
        boolean learnBigram = prevWord != null && GboardDynamicLmReader.isValidLearnedWord(prevWord);
        if (!learnWord && !learnBigram) return;

        // Perform trie mutation + re-compaction asynchronously on LOADER_EXECUTOR so
        // uncompactForMutation() never blocks the UI thread and the trie stays compacted.
        final LanguagePack targetPack = pack;
        final String targetPrev = prevWord;
        final String targetWord = COMMIT_DISPLAY_FORMS.getOrDefault(countKey, committedWord);
        final String targetKey = key;
        final boolean doLearnWord = learnWord;
        final boolean doLearnBigram = learnBigram;
        LOADER_EXECUTOR.execute(() -> {
            targetPack.rwLock.writeLock().lock();
            try {
                if (doLearnWord) {
                    int existingFreq = targetPack.trie.lookupFrequency(targetWord);
                    int freqByte = Math.min(255, Math.max(128, existingFreq + 8));
                    boolean isProper = targetWord.length() > 0 && Character.isUpperCase(targetWord.charAt(0));
                    MultiGlideDictionaryLoader.insertWordIntoTrie(
                            targetPack.trie, targetWord, freqByte, isProper, targetKey, targetPack.hasDedicatedUmlauts);
                    targetPack.trie.compact();
                }
                if (doLearnBigram) {
                    targetPack.bigrams.put(targetPrev, targetWord, 50);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Async recordCommittedWord failed: " + t.getMessage());
            } finally {
                targetPack.rwLock.writeLock().unlock();
            }
        });
    }

    static String normalizeLanguageKey(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "de";
        String lower = lang.trim().toLowerCase(Locale.ROOT);
        int sep = lower.indexOf('-');
        if (sep < 0) sep = lower.indexOf('_');
        String base = (sep > 0) ? lower.substring(0, sep) : lower;
        return base.isEmpty() ? "de" : base;
    }

    private static Object getDelight5Facilitator(Context context) {
        probeFacilitatorReflection(context);
        try {
            if (getFacilitatorNoArgMethod != null) {
                Object inst = getFacilitatorNoArgMethod.invoke(null);
                if (inst != null) return inst;
            }
            if (getFacilitatorContextMethod != null && context != null) {
                return getFacilitatorContextMethod.invoke(null, context);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void probeFacilitatorReflection(Context context) {
        if (reflectionProbed) return;
        synchronized (REFLECTION_LOCK) {
            if (reflectionProbed) return;
            try {
                ClassLoader cl = context != null
                        ? context.getClassLoader()
                        : GboardMultiGlideDictionaryManager.class.getClassLoader();
                Class<?> cls = Class.forName(DELIGHT5_FACILITATOR_CLASS, false, cl);
                List<Method> lmListMethods = new ArrayList<>();
                List<Method> lmCollectionMethods = new ArrayList<>();
                for (Method m : cls.getDeclaredMethods()) {
                    int mods = m.getModifiers();
                    if (Modifier.isStatic(mods) && m.getReturnType() == cls) {
                        Class<?>[] params = m.getParameterTypes();
                        if (params.length == 0) {
                            m.setAccessible(true);
                            getFacilitatorNoArgMethod = m;
                        } else if (params.length == 1 && Context.class.isAssignableFrom(params[0])) {
                            m.setAccessible(true);
                            getFacilitatorContextMethod = m;
                        }
                    } else if (!Modifier.isStatic(mods) && m.getParameterCount() == 0) {
                        if (m.getReturnType() == Locale.class) {
                            m.setAccessible(true);
                            getLocaleMethod = m;
                        } else if (List.class.isAssignableFrom(m.getReturnType())) {
                            m.setAccessible(true);
                            lmListMethods.add(m);
                            lmCollectionMethods.add(m);
                        } else if (Collection.class.isAssignableFrom(m.getReturnType())) {
                            m.setAccessible(true);
                            lmCollectionMethods.add(m);
                        }
                    }
                }
                facilitatorLmListMethods = lmListMethods;
                facilitatorLmCollectionMethods = lmCollectionMethods;
            } catch (Throwable ignored) {
            } finally {
                reflectionProbed = true;
            }
        }
    }
}
