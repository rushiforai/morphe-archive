package app.mcpengu.extension.sbraccount;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Pure-Java offline AI engine for Galaxy AI in Samsung Internet:
 * <ul>
 *   <li>Fast network availability check.</li>
 *   <li>Persistent disk LRU caches for summaries and translations.</li>
 *   <li>Multi-language extractive summarizer (TextRank + TF-IDF + MMR) emitting SBrowser-compatible
 *       Markdown and {@code news_script} JSON.</li>
 *   <li>Tiered offline translation: disk cache -> Samsung {@code *ForExternal} NMT (when installed)
 *       -> Android 12+ {@code TranslationManager} on-device translator -> fast fail.</li>
 * </ul>
 * Compiles strictly against {@code android.jar} with zero external dependencies.
 */
public final class OfflineAiEngine {
    private static final String TAG = "app.mcpengu.sbr.Offline";

    private static final String CACHE_ROOT_NAME = "ss_ai_cache";
    private static final String CACHE_SUMMARIES_DIR = "summaries";
    private static final String CACHE_TRANS_DIR = "translations";
    private static final int MAX_SUMMARY_CACHE_ENTRIES = 100;
    private static final int MAX_TRANS_CACHE_ENTRIES = 2000;
    private static final int TRANS_PRUNE_INTERVAL = 50;

    private static final int MAX_CANDIDATE_SENTENCES = 200;
    private static final int TEXTRANK_ITERATIONS = 8;
    private static final double MMR_SIM_THRESHOLD = 0.55;

    private static final String PKG_SIVS = "com.samsung.android.intellivoiceservice";
    private static final String ACTION_NEURAL_TRANS_EXT =
            "intellivoiceservice.intent.action.BIND_TRANSLATION_FOR_EXTERNAL";
    private static final String DESC_NEURAL_TRANS =
            "com.samsung.android.sivs.ai.sdkcommon.translation.INeuralTranslationService";
    private static final String DESC_NEURAL_CB =
            "com.samsung.android.sivs.ai.sdkcommon.translation.INeuralTranslationCallback";

    private static final long EXT_BIND_COOLDOWN_MS = 60_000L;
    private static final long SYS_TRANS_COOLDOWN_MS = 120_000L;

    private static final AtomicInteger sTransWriteCount = new AtomicInteger(0);
    private static final AtomicInteger sSummaryWriteCount = new AtomicInteger(0);
    private static final Object sCachedPairsLock = new Object();
    private static volatile Set<String> sCachedPairs;
    private static final Object sExternalLock = new Object();
    private static volatile IBinder sExternalTransBinder;
    private static volatile long sExternalBindFailedAtMs;
    private static final ConcurrentHashMap<String, Long> sSysTransCooldown =
            new ConcurrentHashMap<>();
    private static volatile Set<String> sSysOnDevicePairs;
    private static volatile long sSysOnDevicePairsTime;
    private static final long SYS_CAPABILITIES_TTL_MS = 10_000L;
    private static final Executor sSysTransExecutor = new java.util.concurrent.ThreadPoolExecutor(
            1, 4, 30L, TimeUnit.SECONDS,
            new java.util.concurrent.LinkedBlockingQueue<>(64),
            r -> {
                Thread t = new Thread(r, "sbx-sys-trans");
                t.setDaemon(true);
                return t;
            },
            new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
    private static final ThreadLocal<MessageDigest> sSha256Tls = new ThreadLocal<MessageDigest>() {
        @Override
        protected MessageDigest initialValue() {
            try {
                return MessageDigest.getInstance("SHA-256");
            } catch (Throwable t) {
                return null;
            }
        }
    };

    private static final Set<String> ABBREVIATIONS = new HashSet<>(Arrays.asList(
            "mr", "mrs", "ms", "dr", "prof", "sr", "jr", "st", "vs", "etc", "inc", "ltd",
            "co", "corp", "fig", "no", "vol", "pp", "ed", "rev", "est", "approx", "jan",
            "feb", "mar", "apr", "aug", "sep", "sept", "oct", "nov", "dec"
    ));

    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            // English
            "the", "and", "for", "that", "this", "with", "from", "are", "was", "were", "have",
            "has", "had", "not", "but", "you", "your", "they", "their", "them", "she", "her",
            "his", "him", "its", "our", "out", "can", "will", "would", "could", "should",
            "may", "might", "into", "about", "than", "then", "when", "where", "which", "who",
            "whom", "what", "why", "how", "all", "any", "both", "each", "more", "most", "other",
            "some", "such", "only", "own", "same", "too", "very", "just", "also", "been", "being",
            "did", "does", "doing", "there", "here", "these", "those", "over", "under", "after",
            "before", "between", "through", "during", "while", "because", "until", "against",
            // Vietnamese (lowercased)
            "của", "và", "các", "là", "trong", "cho", "với", "không", "được", "những", "một",
            "này", "đã", "để", "người", "có", "từ", "tại", "về", "như", "khi", "theo", "trên",
            "nhưng", "hoặc", "nếu", "thì", "mà", "vào", "ra", "lại", "cũng", "đến", "nên",
            // Spanish / French / German
            "que", "los", "las", "por", "para", "con", "una", "del", "les", "des", "est", "pour",
            "dans", "avec", "sur", "pas", "plus", "der", "die", "das", "und", "ist", "mit", "für",
            "nicht", "ein", "eine", "auf", "den", "von", "zu", "sich"
    ));

    private OfflineAiEngine() {
    }

    // -------------------------------------------------------------------------
    // Network Availability
    // -------------------------------------------------------------------------

    /** Returns {@code true} if an active network with internet capability is available. */
    public static boolean isNetworkAvailable(Context ctx) {
        if (ctx == null) {
            return false;
        }
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return false;
            }
            Network active = cm.getActiveNetwork();
            if (active == null) {
                return false;
            }
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable t) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Persistent Disk LRU Caches
    // -------------------------------------------------------------------------

    public static String buildSummaryCacheKey(
            String inputText,
            String levelStr,
            String subTaskStr,
            Map<String, String> extraPrompt) {
        String docType = extraPrompt != null ? safeStr(extraPrompt.get("document_type")) : "";
        String respType = extraPrompt != null ? safeStr(extraPrompt.get("response_type")) : "";
        String lines = extraPrompt != null ? safeStr(extraPrompt.get("count_of_summary_lines")) : "";
        String trimmed = inputText != null ? inputText.trim() : "";
        return safeStr(levelStr) + "|" + safeStr(subTaskStr) + "|"
                + docType + "|" + respType + "|" + lines + "|" + trimmed;
    }

    public static String getCachedSummary(Context ctx, String cacheKey) {
        File dir = getCacheSubdir(ctx, CACHE_SUMMARIES_DIR);
        return getCachedFile(dir, cacheKey);
    }

    public static void clearAllCaches(Context ctx) {
        if (ctx == null) return;
        try {
            File base = new File(ctx.getApplicationContext().getCacheDir(), CACHE_ROOT_NAME);
            deleteTree(base);
            synchronized (sCachedPairsLock) {
                sCachedPairs = null;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void deleteTree(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteTree(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    public static void putCachedSummary(Context ctx, String cacheKey, String content) {
        if (content == null || content.trim().isEmpty()) {
            return;
        }
        File dir = getCacheSubdir(ctx, CACHE_SUMMARIES_DIR);
        boolean prune = (sSummaryWriteCount.incrementAndGet() % 32) == 0;
        putCachedFileInternal(dir, cacheKey, content, MAX_SUMMARY_CACHE_ENTRIES, prune);
    }

    public static String getCachedTranslation(
            Context ctx, String fromLang, String toLang, String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        File dir = getCacheSubdir(ctx, CACHE_TRANS_DIR);
        String key = safeStr(fromLang) + "|" + safeStr(toLang) + "|" + text;
        return getCachedFile(dir, key);
    }

    public static void putCachedTranslation(
            Context ctx, String fromLang, String toLang, String text, String translated) {
        if (text == null || text.trim().isEmpty()
                || translated == null || translated.trim().isEmpty()) {
            return;
        }
        File dir = getCacheSubdir(ctx, CACHE_TRANS_DIR);
        String normFrom = safeStr(fromLang);
        String normTo = safeStr(toLang);
        String key = normFrom + "|" + normTo + "|" + text;
        boolean prune = (sTransWriteCount.incrementAndGet() % TRANS_PRUNE_INTERVAL) == 0;
        putCachedFileInternal(dir, key, translated, MAX_TRANS_CACHE_ENTRIES, prune);
        recordCachedPair(ctx, normFrom, normTo);
    }

    public static boolean hasCachedTranslationPair(Context ctx, String fromLang, String toLang) {
        if (ctx == null || isBlank(fromLang) || isBlank(toLang)) {
            return false;
        }
        String normFrom = SamsungScsGrpcClient.normalizeLangCode(fromLang);
        String normTo = SamsungScsGrpcClient.normalizeLangCode(toLang);
        return getCachedPairs(ctx).contains(normFrom + "|" + normTo);
    }

    public static Set<String> getCachedTranslationLanguages(Context ctx) {
        if (ctx == null) {
            return Collections.emptySet();
        }
        Set<String> pairs = getCachedPairs(ctx);
        if (pairs.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> langs = new LinkedHashSet<>();
        for (String p : pairs) {
            int sep = p.indexOf('|');
            if (sep > 0 && sep + 1 < p.length()) {
                langs.add(p.substring(0, sep));
                langs.add(p.substring(sep + 1));
            }
        }
        return langs;
    }

    private static Set<String> getCachedPairs(Context ctx) {
        Set<String> current = sCachedPairs;
        if (current != null) {
            return current;
        }
        synchronized (sCachedPairsLock) {
            if (sCachedPairs != null) {
                return sCachedPairs;
            }
            Set<String> loaded = Collections.synchronizedSet(new LinkedHashSet<String>());
            try {
                File base = ctx.getCacheDir();
                if (base != null) {
                    File pairsFile = new File(new File(base, CACHE_ROOT_NAME), "cached_pairs.txt");
                    if (pairsFile.isFile()) {
                        try (FileInputStream fis = new FileInputStream(pairsFile);
                             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                            byte[] buf = new byte[1024];
                            int n;
                            while ((n = fis.read(buf)) != -1) {
                                bos.write(buf, 0, n);
                            }
                            String content = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                            for (String line : content.split("\\r?\\n")) {
                                String t = line.trim();
                                if (!t.isEmpty()) {
                                    loaded.add(t);
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            sCachedPairs = loaded;
            return loaded;
        }
    }

    private static void recordCachedPair(Context ctx, String fromLang, String toLang) {
        if (ctx == null || isBlank(fromLang) || isBlank(toLang)) {
            return;
        }
        String pair = fromLang + "|" + toLang;
        Set<String> pairs = getCachedPairs(ctx);
        if (pairs.add(pair)) {
            synchronized (sCachedPairsLock) {
                try {
                    File base = ctx.getCacheDir();
                    if (base != null) {
                        File root = new File(base, CACHE_ROOT_NAME);
                        if (root.exists() || root.mkdirs()) {
                            File pairsFile = new File(root, "cached_pairs.txt");
                            try (FileOutputStream fos = new FileOutputStream(pairsFile, true)) {
                                fos.write((pair + "\n").getBytes(StandardCharsets.UTF_8));
                                fos.flush();
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static File getCacheSubdir(Context ctx, String subDirName) {
        if (ctx == null) {
            return null;
        }
        try {
            File base = ctx.getCacheDir();
            if (base == null) {
                return null;
            }
            return new File(new File(base, CACHE_ROOT_NAME), subDirName);
        } catch (Throwable t) {
            return null;
        }
    }

    public static String getCachedFile(File dir, String key) {
        if (dir == null || key == null || !dir.isDirectory()) {
            return null;
        }
        try {
            File file = new File(dir, sha256Hex(key) + ".txt");
            if (!file.isFile()) {
                return null;
            }
            file.setLastModified(System.currentTimeMillis());
            try (FileInputStream fis = new FileInputStream(file);
                 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    bos.write(buf, 0, n);
                }
                return new String(bos.toByteArray(), StandardCharsets.UTF_8);
            }
        } catch (Throwable t) {
            return null;
        }
    }

    public static void putCachedFile(File dir, String key, String value, int maxEntries) {
        putCachedFileInternal(dir, key, value, maxEntries, true);
    }

    private static void putCachedFileInternal(
            File dir, String key, String value, int maxEntries, boolean checkPrune) {
        if (dir == null || key == null || value == null) {
            return;
        }
        try {
            if (!dir.exists() && !dir.mkdirs()) {
                return;
            }
            String hex = sha256Hex(key);
            File target = new File(dir, hex + ".txt");
            File tmp = new File(dir, hex + ".tmp." + Thread.currentThread().getId());
            byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(bytes);
                fos.flush();
            }
            if (!tmp.renameTo(target)) {
                if (target.exists()) {
                    target.delete();
                }
                if (!tmp.renameTo(target)) {
                    tmp.delete();
                }
            }
            if (checkPrune && maxEntries > 0) {
                pruneDirectory(dir, maxEntries);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void pruneDirectory(File dir, int maxEntries) {
        File[] files = dir.listFiles();
        if (files == null || files.length <= maxEntries) {
            return;
        }
        final int len = files.length;
        final long[] mtimes = new long[len];
        final Integer[] indices = new Integer[len];
        for (int i = 0; i < len; i++) {
            mtimes[i] = files[i].lastModified();
            indices[i] = i;
        }
        Arrays.sort(indices, (a, b) -> Long.compare(mtimes[a], mtimes[b]));
        int toDelete = len - maxEntries;
        for (int i = 0; i < toDelete; i++) {
            //noinspection ResultOfMethodCallIgnored
            files[indices[i]].delete();
        }
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = sSha256Tls.get();
            if (md == null) return Integer.toHexString(s.hashCode());
            md.reset();
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable t) {
            return Integer.toHexString(s.hashCode());
        }
    }

    // -------------------------------------------------------------------------
    // Offline Summarizer (Cache + Pure-Java Extractive Engine)
    // -------------------------------------------------------------------------

    /**
     * Returns a cached Cloud Galaxy AI summary if available on disk, otherwise runs the
     * pure-Java extractive summarizer.
     */
    public static String summarizeOfflineOrCached(
            Context ctx,
            String inputText,
            String levelStr,
            String subTaskStr,
            Map<String, String> extraPrompt) {
        String key = buildSummaryCacheKey(inputText, levelStr, subTaskStr, extraPrompt);
        String cached = getCachedSummary(ctx, key);
        if (cached != null && !cached.trim().isEmpty()) {
            safeLogI("Serving cached summary offline");
            return cached;
        }
        safeLogI("Generating offline extractive summary");
        return summarizeExtractive(inputText, levelStr, extraPrompt);
    }

    /**
     * Pure-Java multi-language extractive summarizer (no Android {@code Context} required).
     * Emits {@code SummaryMarkdownParser}-compatible Markdown or {@code news_script} JSON.
     */
    public static String summarizeExtractive(
            String inputText,
            String levelStr,
            Map<String, String> extraPrompt) {
        String docType = extraPrompt != null ? safeStr(extraPrompt.get("document_type")) : "";
        String respType = extraPrompt != null ? safeStr(extraPrompt.get("response_type")) : "";
        String linesStr = extraPrompt != null ? safeStr(extraPrompt.get("count_of_summary_lines")) : "";

        boolean jsonMode = "news_script".equalsIgnoreCase(docType)
                || "json".equalsIgnoreCase(respType);

        int targetBullets = resolveTargetBulletCount(levelStr, docType, linesStr, jsonMode);
        String raw = inputText != null ? inputText.trim() : "";

        if (raw.isEmpty()) {
            return formatOutput(jsonMode, "Summary", Collections.singletonList("No readable content found."));
        }

        // Handle YouTube transcript format: "Video title > <title>\nVideo caption > <body>"
        String explicitTitle = null;
        String bodyText = raw;
        if (raw.startsWith("Video title > ")) {
            int capIdx = raw.indexOf("\nVideo caption > ");
            if (capIdx > 0) {
                explicitTitle = raw.substring("Video title > ".length(), capIdx).trim();
                bodyText = raw.substring(capIdx + "\nVideo caption > ".length()).trim();
            }
        }

        // Split paragraphs and detect leading title line
        String[] rawParagraphs = bodyText.split("\\r?\\n+");
        List<String> paragraphs = new ArrayList<>();
        for (String p : rawParagraphs) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) {
                paragraphs.add(trimmed);
            }
        }

        if (explicitTitle == null && paragraphs.size() >= 2) {
            String first = paragraphs.get(0);
            if (first.length() >= 8 && first.length() <= 120 && !endsWithSentencePunct(first)) {
                explicitTitle = stripLeadingMarkers(first);
                paragraphs.remove(0);
            }
        }

        List<String> candidates = new ArrayList<>();
        for (String para : paragraphs) {
            List<String> split = splitSentences(para);
            for (String s : split) {
                String clean = stripLeadingMarkers(s);
                if (clean.isEmpty() || isNoiseSentence(clean)) {
                    continue;
                }
                candidates.add(clean);
                if (candidates.size() >= MAX_CANDIDATE_SENTENCES) {
                    break;
                }
            }
            if (candidates.size() >= MAX_CANDIDATE_SENTENCES) {
                break;
            }
        }

        if (candidates.isEmpty()) {
            // Fall back to keeping any non-empty paragraph lines
            for (String para : paragraphs) {
                String clean = stripLeadingMarkers(para);
                if (!clean.isEmpty()) {
                    candidates.add(clean);
                }
            }
        }
        if (candidates.isEmpty()) {
            String title = !isBlank(explicitTitle) ? explicitTitle : deriveTitle(bodyText);
            return formatOutput(jsonMode, title, Collections.singletonList(bodyText));
        }

        // Remove very short fragments if we have enough substantive sentences
        List<String> filtered = new ArrayList<>();
        for (String s : candidates) {
            if (s.length() >= 12) {
                filtered.add(s);
            }
        }
        if (filtered.size() >= 3) {
            candidates = filtered;
        }

        String title = !isBlank(explicitTitle) ? explicitTitle : deriveTitle(candidates.get(0));
        int desiredTotal = jsonMode ? Math.max(2, Math.min(targetBullets, 6))
                : (candidates.size() >= 2 ? targetBullets + 1 : 1);
        desiredTotal = Math.min(desiredTotal, candidates.size());

        List<String> selected = selectTopSentences(candidates, title, desiredTotal);
        return formatOutput(jsonMode, title, selected);
    }

    private static int resolveTargetBulletCount(
            String levelStr, String docType, String linesStr, boolean jsonMode) {
        if (!linesStr.isEmpty()) {
            try {
                int parsed = Integer.parseInt(linesStr.trim());
                if (parsed > 0) {
                    return Math.max(2, Math.min(parsed, 10));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        if (jsonMode) {
            return 5;
        }
        if ("IN_MORE_DETAIL".equalsIgnoreCase(levelStr) || "detail".equalsIgnoreCase(docType)) {
            return 6;
        }
        return 4;
    }

    private static String formatOutput(boolean jsonMode, String title, List<String> selected) {
        String safeTitle = isBlank(title) ? "Summary" : title.trim();
        if (jsonMode) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"title\":\"").append(escapeJsonString(safeTitle)).append("\",\"scripts\":[");
            for (int i = 0; i < selected.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append('"').append(escapeJsonString(selected.get(i))).append('"');
            }
            sb.append("]}");
            return sb.toString();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(safeTitle).append("\n\n");
        if (selected.size() >= 2) {
            sb.append(selected.get(0)).append("\n\n");
            sb.append("### Key Points\n");
            for (int i = 1; i < selected.size(); i++) {
                sb.append("- ").append(selected.get(i)).append('\n');
            }
        } else {
            sb.append("### Key Points\n");
            for (String s : selected) {
                sb.append("- ").append(s).append('\n');
            }
        }
        return sb.toString().trim();
    }

    private static List<String> selectTopSentences(
            List<String> sentences, String title, int count) {
        int n = sentences.size();
        if (n <= count) {
            return new ArrayList<>(sentences);
        }

        List<List<String>> tokensPerSentence = new ArrayList<>(n);
        Map<String, Integer> df = new HashMap<>();
        for (int i = 0; i < n; i++) {
            List<String> toks = tokenize(sentences.get(i));
            tokensPerSentence.add(toks);
            Set<String> unique = new HashSet<>(toks);
            for (String t : unique) {
                Integer prev = df.get(t);
                df.put(t, prev == null ? 1 : prev + 1);
            }
        }

        // Precompute IDF once per unique term
        Map<String, Double> idfMap = new HashMap<>(df.size() * 2);
        for (Map.Entry<String, Integer> e : df.entrySet()) {
            idfMap.put(e.getKey(), Math.log((n + 1.0) / (e.getValue() + 1.0)) + 1.0);
        }

        // Build L2-normalized TF-IDF vectors
        List<Map<String, Double>> vectors = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Map<String, Double> vec = new HashMap<>();
            List<String> toks = tokensPerSentence.get(i);
            for (String t : toks) {
                Double idfObj = idfMap.get(t);
                double idf = idfObj != null ? idfObj : (Math.log(n + 1.0) + 1.0);
                Double cur = vec.get(t);
                vec.put(t, (cur != null ? cur : 0.0) + idf);
            }
            double norm = 0.0;
            for (double v : vec.values()) {
                norm += v * v;
            }
            norm = Math.sqrt(norm);
            if (norm > 0.0) {
                for (Map.Entry<String, Double> e : vec.entrySet()) {
                    e.setValue(e.getValue() / norm);
                }
            }
            vectors.add(vec);
        }

        // Pairwise cosine similarity matrix
        double[][] sim = new double[n][n];
        double[] outSum = new double[n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double s = cosineSim(vectors.get(i), vectors.get(j));
                if (s > 0.0) {
                    sim[i][j] = s;
                    sim[j][i] = s;
                    outSum[i] += s;
                    outSum[j] += s;
                }
            }
        }

        // TextRank power iteration (double-buffered + precomputed tr[j]/outSum[j])
        double[] tr = new double[n];
        double[] next = new double[n];
        double[] weighted = new double[n];
        Arrays.fill(tr, 1.0);
        for (int iter = 0; iter < TEXTRANK_ITERATIONS; iter++) {
            for (int j = 0; j < n; j++) {
                weighted[j] = outSum[j] > 0.0 ? (tr[j] / outSum[j]) : 0.0;
            }
            for (int i = 0; i < n; i++) {
                double sum = 0.0;
                double[] row = sim[i];
                for (int j = 0; j < n; j++) {
                    if (i != j && row[j] > 0.0) {
                        sum += row[j] * weighted[j];
                    }
                }
                next[i] = 0.15 + 0.85 * sum;
            }
            double[] tmp = tr;
            tr = next;
            next = tmp;
        }

        double maxTr = 0.0;
        for (double v : tr) {
            if (v > maxTr) {
                maxTr = v;
            }
        }

        Set<String> titleTokens = new HashSet<>(tokenize(title));
        double[] combinedScore = new double[n];
        for (int i = 0; i < n; i++) {
            double trNorm = maxTr > 0.0 ? (tr[i] / maxTr) : 0.0;
            double posScore = 1.0 / (1.0 + 0.18 * i);
            double titleOverlap = 0.0;
            if (!titleTokens.isEmpty()) {
                int hits = 0;
                Set<String> sToks = vectors.get(i).keySet();
                for (String tt : titleTokens) {
                    if (sToks.contains(tt)) {
                        hits++;
                    }
                }
                titleOverlap = (double) hits / (double) titleTokens.size();
            }
            double lenScore = computeLengthScore(sentences.get(i).length());
            combinedScore[i] = 0.55 * trNorm + 0.20 * posScore + 0.15 * titleOverlap + 0.10 * lenScore;
        }

        // MMR greedy selection with redundancy threshold, then sort in document order
        boolean[] picked = new boolean[n];
        List<Integer> chosen = new ArrayList<>(count);
        for (int step = 0; step < count; step++) {
            int bestIdx = -1;
            double bestScore = -1.0;
            for (int i = 0; i < n; i++) {
                if (picked[i]) {
                    continue;
                }
                double maxSimToChosen = 0.0;
                for (int cIdx : chosen) {
                    if (sim[i][cIdx] > maxSimToChosen) {
                        maxSimToChosen = sim[i][cIdx];
                    }
                }
                if (maxSimToChosen >= MMR_SIM_THRESHOLD) {
                    continue;
                }
                if (combinedScore[i] > bestScore) {
                    bestScore = combinedScore[i];
                    bestIdx = i;
                }
            }
            // Relax threshold if every remaining sentence is similar
            if (bestIdx == -1) {
                for (int i = 0; i < n; i++) {
                    if (!picked[i] && combinedScore[i] > bestScore) {
                        bestScore = combinedScore[i];
                        bestIdx = i;
                    }
                }
            }
            if (bestIdx == -1) {
                break;
            }
            picked[bestIdx] = true;
            chosen.add(bestIdx);
        }

        Collections.sort(chosen);
        List<String> out = new ArrayList<>(chosen.size());
        for (int idx : chosen) {
            out.add(sentences.get(idx));
        }
        return out;
    }

    private static double computeLengthScore(int len) {
        if (len >= 40 && len <= 240) {
            return 1.0;
        }
        if (len < 25) {
            return Math.max(0.1, len / 40.0);
        }
        if (len < 40) {
            return len / 40.0;
        }
        if (len <= 400) {
            return 1.0 - 0.4 * ((len - 240.0) / 160.0);
        }
        return 0.4;
    }

    private static double cosineSim(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        Map<String, Double> small = a.size() <= b.size() ? a : b;
        Map<String, Double> large = a.size() <= b.size() ? b : a;
        double sum = 0.0;
        for (Map.Entry<String, Double> e : small.entrySet()) {
            Double v = large.get(e.getKey());
            if (v != null) {
                sum += e.getValue() * v;
            }
        }
        return sum;
    }

    private static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return tokens;
        }
        int len = text.length();
        StringBuilder word = new StringBuilder();
        StringBuilder cjkRun = new StringBuilder();

        for (int i = 0; i < len; i++) {
            char ch = text.charAt(i);
            if (isCjkOrThai(ch)) {
                flushWord(word, tokens);
                cjkRun.append(ch);
            } else if (Character.isLetterOrDigit(ch)) {
                flushCjkRun(cjkRun, tokens);
                word.append(Character.toLowerCase(ch));
            } else {
                flushWord(word, tokens);
                flushCjkRun(cjkRun, tokens);
            }
        }
        flushWord(word, tokens);
        flushCjkRun(cjkRun, tokens);
        return tokens;
    }

    private static void flushWord(StringBuilder word, List<String> tokens) {
        if (word.length() == 0) {
            return;
        }
        String w = word.toString();
        word.setLength(0);
        if (w.length() >= 2 && !STOPWORDS.contains(w)) {
            tokens.add(w);
        }
    }

    private static void flushCjkRun(StringBuilder run, List<String> tokens) {
        int n = run.length();
        if (n == 0) {
            return;
        }
        if (n == 1) {
            tokens.add(run.toString());
        } else {
            for (int i = 0; i < n - 1; i++) {
                tokens.add(run.substring(i, i + 2));
            }
        }
        run.setLength(0);
    }

    private static boolean isCjkOrThai(char ch) {
        return (ch >= 0x4E00 && ch <= 0x9FFF)
                || (ch >= 0x3040 && ch <= 0x30FF)
                || (ch >= 0xAC00 && ch <= 0xD7AF)
                || (ch >= 0x0E00 && ch <= 0x0E7F);
    }

    private static List<String> splitSentences(String para) {
        List<String> out = new ArrayList<>();
        String normalized = para.replaceAll("\\s+", " ").trim();
        if (normalized.isEmpty()) {
            return out;
        }
        int start = 0;
        int n = normalized.length();
        for (int i = 0; i < n; i++) {
            char ch = normalized.charAt(i);
            if (ch == '。' || ch == '！' || ch == '？') {
                String seg = normalized.substring(start, i + 1).trim();
                if (!seg.isEmpty()) {
                    out.add(seg);
                }
                start = i + 1;
                continue;
            }
            if (ch == '.' || ch == '!' || ch == '?') {
                boolean atEnd = (i + 1 >= n);
                boolean followedBySpace = !atEnd && Character.isWhitespace(normalized.charAt(i + 1));
                if (!atEnd && !followedBySpace) {
                    continue;
                }
                if (ch == '.' && !atEnd && isAbbreviationOrDecimal(normalized, i)) {
                    continue;
                }
                String seg = normalized.substring(start, i + 1).trim();
                if (!seg.isEmpty()) {
                    out.add(seg);
                }
                start = i + 1;
            }
        }
        if (start < n) {
            String tail = normalized.substring(start).trim();
            if (!tail.isEmpty()) {
                out.add(tail);
            }
        }
        return out;
    }

    private static boolean isAbbreviationOrDecimal(String text, int dotIdx) {
        if (dotIdx + 1 < text.length() && Character.isDigit(text.charAt(dotIdx + 1))) {
            return true;
        }
        int ws = dotIdx - 1;
        while (ws >= 0 && !Character.isWhitespace(text.charAt(ws))) {
            ws--;
        }
        String token = text.substring(ws + 1, dotIdx);
        if (token.isEmpty()) {
            return false;
        }
        // Single capital initial (e.g., "J.") or multi-dot acronym (e.g., "U.S." / "e.g.")
        if (token.length() == 1 && Character.isUpperCase(token.charAt(0))) {
            return true;
        }
        if (token.indexOf('.') >= 0) {
            return true;
        }
        return ABBREVIATIONS.contains(token.toLowerCase(Locale.US));
    }

    private static boolean endsWithSentencePunct(String s) {
        if (s.isEmpty()) {
            return false;
        }
        char last = s.charAt(s.length() - 1);
        return last == '.' || last == '!' || last == '?'
                || last == '。' || last == '！' || last == '？';
    }

    private static String stripLeadingMarkers(String s) {
        String out = s.trim();
        while (out.startsWith("- ") || out.startsWith("* ") || out.startsWith("#")) {
            if (out.startsWith("- ") || out.startsWith("* ")) {
                out = out.substring(2).trim();
            } else {
                out = out.substring(1).trim();
            }
        }
        return out;
    }

    private static boolean isNoiseSentence(String s) {
        String lower = s.toLowerCase(Locale.US);
        if ((lower.startsWith("http://") || lower.startsWith("https://")) && !s.contains(" ")) {
            return true;
        }
        boolean hasLetterOrDigit = false;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetterOrDigit(s.charAt(i))) {
                hasLetterOrDigit = true;
                break;
            }
        }
        return !hasLetterOrDigit;
    }

    private static String deriveTitle(String lead) {
        if (lead == null) {
            return "Summary";
        }
        String clean = stripLeadingMarkers(lead).replaceAll("\\s+", " ").trim();
        if (clean.length() <= 70) {
            return clean.isEmpty() ? "Summary" : clean;
        }
        int cut = clean.lastIndexOf(' ', 70);
        if (cut < 25) {
            cut = 70;
        }
        return clean.substring(0, cut).trim() + "...";
    }

    private static String escapeJsonString(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Offline Translation (Tier 1: Disk Cache, Tier 2: *ForExternal, Tier 3: Android 12+)
    // -------------------------------------------------------------------------

    /**
     * Attempts offline translation using:
     * <ol>
     *   <li>Persistent disk cache.</li>
     *   <li>Direct in-process Samsung Language Pack NMT ({@link SamsungLangPackNmtEngine}).</li>
     *   <li>Samsung SIVS {@code *ForExternal} on-device NMT (fallback if installed).</li>
     *   <li>Android 12+ {@code TranslationManager} on-device translator (if available on OS).</li>
     * </ol>
     * Returns {@code null} if no offline translation is available.
     */
    public static String translateOffline(
            Context ctx, String text, String srcLang, String dstLang) {
        if (text == null || text.trim().isEmpty()) {
            return text != null ? text : "";
        }
        String normFrom = SamsungScsGrpcClient.normalizeLangCode(srcLang);
        String normTo = SamsungScsGrpcClient.normalizeLangCode(dstLang);
        if (normFrom.equalsIgnoreCase(normTo)) {
            return text;
        }

        // Tier 1: Persistent disk cache
        String cached = getCachedTranslation(ctx, normFrom, normTo, text);
        if (cached != null) {
            return cached;
        }
        if (ctx == null) {
            return null;
        }

        // Tier 2a: Direct in-process Samsung Language Pack NMT (works on any device)
        SamsungAiBinderBridge.InstalledLangPacks packs =
                SamsungAiBinderBridge.detectInstalledLangPacks(ctx, false);
        List<String> route = SamsungAiBinderBridge.resolveOfflineLangPackRoute(
                packs.directPairToPkg, normFrom, normTo);
        if (route != null) {
            String direct = SamsungLangPackNmtEngine.translateRoute(
                    ctx, packs.directPairToPkg, text, route);
            if (!isBlank(direct)) {
                putCachedTranslation(ctx, normFrom, normTo, text, direct);
                return direct;
            }
            // Tier 2b: Fallback to Samsung *ForExternal SIVS if installed
            if (SamsungAiBinderBridge.isPackageInstalled(ctx, PKG_SIVS)) {
                String ext = tryTranslateViaExternalSivsRoute(ctx, text, route);
                if (!isBlank(ext)) {
                    putCachedTranslation(ctx, normFrom, normTo, text, ext);
                    return ext;
                }
            }
        }

        // Tier 3: Android 12+ TranslationManager on-device translator (direct or en-pivot)
        if (Build.VERSION.SDK_INT >= 31) {
            if (hasSystemOnDevicePair(ctx, normFrom, normTo) || getSystemOnDeviceTranslationPairs(ctx).isEmpty()) {
                String sys = tryTranslateViaAndroidSystem(ctx, text, normFrom, normTo);
                if (!isBlank(sys)) {
                    putCachedTranslation(ctx, normFrom, normTo, text, sys);
                    return sys;
                }
            }
            if (!"en".equals(normFrom) && !"en".equals(normTo)
                    && hasSystemOnDevicePair(ctx, normFrom, "en")
                    && hasSystemOnDevicePair(ctx, "en", normTo)) {
                String mid = tryTranslateViaAndroidSystem(ctx, text, normFrom, "en");
                if (!isBlank(mid)) {
                    String sys = tryTranslateViaAndroidSystem(ctx, mid, "en", normTo);
                    if (!isBlank(sys)) {
                        putCachedTranslation(ctx, normFrom, normTo, text, sys);
                        return sys;
                    }
                }
            }
        }

        return null;
    }

    public static void invalidateSystemTranslationCache() {
        sSysOnDevicePairsTime = 0L;
        sSysTransCooldown.clear();
    }

    public static boolean hasSystemOnDevicePair(Context ctx, String fromLang, String toLang) {
        if (ctx == null || isBlank(fromLang) || isBlank(toLang)) {
            return false;
        }
        String normFrom = SamsungScsGrpcClient.normalizeLangCode(fromLang);
        String normTo = SamsungScsGrpcClient.normalizeLangCode(toLang);
        Set<String> pairs = getSystemOnDeviceTranslationPairs(ctx);
        if (pairs.contains(normFrom + "|" + normTo)) {
            return true;
        }
        return !"en".equals(normFrom) && !"en".equals(normTo)
                && pairs.contains(normFrom + "|en")
                && pairs.contains("en|" + normTo);
    }

    public static Set<String> getSystemOnDeviceLanguages(Context ctx) {
        Set<String> pairs = getSystemOnDeviceTranslationPairs(ctx);
        if (pairs.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> langs = new LinkedHashSet<>();
        for (String p : pairs) {
            int sep = p.indexOf('|');
            if (sep > 0 && sep + 1 < p.length()) {
                langs.add(p.substring(0, sep));
                langs.add(p.substring(sep + 1));
            }
        }
        return langs;
    }

    public static Set<String> getSystemOnDeviceTranslationPairs(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 31) {
            return Collections.emptySet();
        }
        long now = System.currentTimeMillis();
        Set<String> cached = sSysOnDevicePairs;
        if (cached != null && (now - sSysOnDevicePairsTime) < SYS_CAPABILITIES_TTL_MS) {
            return cached;
        }
        Set<String> pairs = new LinkedHashSet<>();
        try {
            Object tm = ctx.getSystemService("translation");
            if (tm != null) {
                Method getCaps = tm.getClass().getMethod(
                        "getOnDeviceTranslationCapabilities", int.class, int.class);
                Object capsObj = getCaps.invoke(tm, 1, 1); // DATA_FORMAT_TEXT = 1
                if (capsObj instanceof Set<?>) {
                    Method mGetState = null, mGetSrcSpec = null, mGetDstSpec = null;
                    Method mGetLocale = null, mToLangTag = null;
                    for (Object cap : (Set<?>) capsObj) {
                        if (cap == null) continue;
                        if (mGetState == null) {
                            Class<?> capCls = cap.getClass();
                            mGetState = capCls.getMethod("getState");
                            mGetSrcSpec = capCls.getMethod("getSourceSpec");
                            mGetDstSpec = capCls.getMethod("getTargetSpec");
                        }
                        int state = (Integer) mGetState.invoke(cap);
                        if (state != 3) continue; // STATE_ON_DEVICE = 3
                        Object srcSpec = mGetSrcSpec.invoke(cap);
                        Object dstSpec = mGetDstSpec.invoke(cap);
                        if (srcSpec == null || dstSpec == null) continue;
                        if (mGetLocale == null) {
                            mGetLocale = srcSpec.getClass().getMethod("getLocale");
                        }
                        Object srcLoc = mGetLocale.invoke(srcSpec);
                        Object dstLoc = mGetLocale.invoke(dstSpec);
                        if (srcLoc == null || dstLoc == null) continue;
                        if (mToLangTag == null) {
                            mToLangTag = srcLoc.getClass().getMethod("toLanguageTag");
                        }
                        String srcTag = (String) mToLangTag.invoke(srcLoc);
                        String dstTag = (String) mToLangTag.invoke(dstLoc);
                        String normSrc = SamsungScsGrpcClient.normalizeLangCode(srcTag);
                        String normDst = SamsungScsGrpcClient.normalizeLangCode(dstTag);
                        if (!isBlank(normSrc) && !isBlank(normDst) && !normSrc.equals(normDst)) {
                            pairs.add(normSrc + "|" + normDst);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            safeLogW("getOnDeviceTranslationCapabilities failed", t);
        }
        Set<String> result = Collections.unmodifiableSet(pairs);
        sSysOnDevicePairs = result;
        sSysOnDevicePairsTime = now;
        if (!result.isEmpty()) {
            safeLogI("Android TranslationManager STATE_ON_DEVICE pairs (" + result.size() + "): " + result);
        }
        return result;
    }

    private static String tryTranslateViaExternalSivsRoute(
            Context ctx, String text, List<String> route) {
        if (route.size() == 2) {
            return tryTranslateViaExternalSivs(ctx, text, route.get(0), route.get(1), false);
        }
        if (route.size() == 3) {
            String directPivot = tryTranslateViaExternalSivs(
                    ctx, text, route.get(0), route.get(2), true);
            if (!isBlank(directPivot)) {
                return directPivot;
            }
            String mid = tryTranslateViaExternalSivs(
                    ctx, text, route.get(0), route.get(1), false);
            if (!isBlank(mid)) {
                return tryTranslateViaExternalSivs(
                        ctx, mid, route.get(1), route.get(2), false);
            }
        }
        return null;
    }

    private static String tryTranslateViaExternalSivs(
            Context ctx, String text, String srcLang, String dstLang, boolean forcePivot) {
        IBinder binder = getOrBindExternalTranslator(ctx);
        if (binder == null || !binder.isBinderAlive()) {
            return null;
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<String> resultRef = new AtomicReference<>();

        Binder cb = new Binder() {
            @Override
            protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                    throws android.os.RemoteException {
                if (code == INTERFACE_TRANSACTION) {
                    reply.writeString(DESC_NEURAL_CB);
                    return true;
                }
                if (code == 1) { // onSuccess(Bundle)
                    data.enforceInterface(DESC_NEURAL_CB);
                    Bundle res = data.readInt() != 0 ? Bundle.CREATOR.createFromParcel(data) : null;
                    if (res != null) {
                        resultRef.set(res.getString("targetText"));
                    }
                    reply.writeNoException();
                    latch.countDown();
                    return true;
                }
                if (code == 2) { // onFailure(int)
                    data.enforceInterface(DESC_NEURAL_CB);
                    data.readInt();
                    reply.writeNoException();
                    latch.countDown();
                    return true;
                }
                return super.onTransact(code, data, reply, flags);
            }
        };

        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            Bundle req = new Bundle();
            req.putString("sourceLanguage", srcLang);
            req.putString("targetLanguage", dstLang);
            req.putString("sourceText", text);
            req.putString("id", "offline-" + System.nanoTime());
            req.putBoolean("forcePivot", forcePivot);

            data.writeInterfaceToken(DESC_NEURAL_TRANS);
            data.writeInt(1);
            req.writeToParcel(data, 0);
            data.writeStrongBinder(cb);
            binder.transact(2, data, reply, 0);
            reply.readException();
            latch.await(4000L, TimeUnit.MILLISECONDS);
            return resultRef.get();
        } catch (Throwable t) {
            safeLogW("External SIVS offline translate failed", t);
            return null;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static IBinder getOrBindExternalTranslator(Context ctx) {
        IBinder current = sExternalTransBinder;
        if (current != null && current.isBinderAlive()) {
            return current;
        }
        long now = System.currentTimeMillis();
        if (now - sExternalBindFailedAtMs < EXT_BIND_COOLDOWN_MS) {
            return null;
        }
        synchronized (sExternalLock) {
            current = sExternalTransBinder;
            if (current != null && current.isBinderAlive()) {
                return current;
            }
            if (System.currentTimeMillis() - sExternalBindFailedAtMs < EXT_BIND_COOLDOWN_MS) {
                return null;
            }
            final CountDownLatch latch = new CountDownLatch(1);
            final AtomicReference<IBinder> ref = new AtomicReference<>();
            ServiceConnection conn = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    ref.set(service);
                    latch.countDown();
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    sExternalTransBinder = null;
                }
            };
            if (!isSystemApp(ctx, PKG_SIVS)) {
                sExternalBindFailedAtMs = System.currentTimeMillis();
                return null;
            }
            boolean bound = false;
            try {
                Intent intent = new Intent(ACTION_NEURAL_TRANS_EXT).setPackage(PKG_SIVS);
                bound = ctx.getApplicationContext().bindService(
                        intent, conn, Context.BIND_AUTO_CREATE);
                if (!bound) {
                    sExternalBindFailedAtMs = System.currentTimeMillis();
                    return null;
                }
                latch.await(2000L, TimeUnit.MILLISECONDS);
                IBinder b = ref.get();
                if (b != null) {
                    sExternalTransBinder = b;
                    return b;
                }
                try {
                    ctx.getApplicationContext().unbindService(conn);
                } catch (Throwable ignored) {
                }
            } catch (Throwable t) {
                if (bound) {
                    try {
                        ctx.getApplicationContext().unbindService(conn);
                    } catch (Throwable ignored) {
                    }
                }
                safeLogW("bindService *ForExternal failed", t);
            }
            sExternalBindFailedAtMs = System.currentTimeMillis();
            return null;
        }
    }

    static boolean isSystemApp(Context ctx, String pkg) {
        if (ctx == null || isBlank(pkg)) return false;
        try {
            android.content.pm.ApplicationInfo ai = ctx.getPackageManager().getApplicationInfo(pkg, 0);
            int mask = android.content.pm.ApplicationInfo.FLAG_SYSTEM
                    | android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP;
            return (ai.flags & mask) != 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static volatile boolean sSysTransReflectReady;
    private static Method sForLangTag;
    private static Constructor<?> sSpecCtor;
    private static Constructor<?> sCtxBuilderCtor;
    private static Method sCtxBuilderBuild;
    private static Method sCreateOnDeviceTranslator;
    private static Method sReqValForText;
    private static Constructor<?> sReqBuilderCtor;
    private static Method sReqBuilderSetVals;
    private static Method sReqBuilderBuild;
    private static Method sTranslatorTranslate;
    private static Method sTranslatorDestroy;
    private static Method sRespGetValues;
    private static Method sSparseGet;
    private static Method sRespValGetText;

    private static final java.util.LinkedHashMap<String, Object> sTranslatorPool =
            new java.util.LinkedHashMap<String, Object>(8, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    if (size() > 4) {
                        destroyTranslatorQuietly(eldest.getValue());
                        return true;
                    }
                    return false;
                }
            };

    private static void destroyTranslatorQuietly(Object translator) {
        if (translator == null || sTranslatorDestroy == null) return;
        try {
            sTranslatorDestroy.invoke(translator);
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void ensureSysTransReflection(ClassLoader cl, Object tm) throws Exception {
        if (sSysTransReflectReady) return;
        Class<?> uLocaleCls = Class.forName("android.icu.util.ULocale", false, cl);
        sForLangTag = uLocaleCls.getMethod("forLanguageTag", String.class);
        Class<?> specCls = Class.forName("android.view.translation.TranslationSpec", false, cl);
        sSpecCtor = specCls.getConstructor(uLocaleCls, int.class);
        Class<?> ctxBuilderCls = Class.forName("android.view.translation.TranslationContext$Builder", false, cl);
        sCtxBuilderCtor = ctxBuilderCls.getConstructor(specCls, specCls);
        sCtxBuilderBuild = ctxBuilderCls.getMethod("build");
        Class<?> transCtxCls = Class.forName("android.view.translation.TranslationContext", false, cl);
        sCreateOnDeviceTranslator = tm.getClass().getMethod(
                "createOnDeviceTranslator", transCtxCls, Executor.class, Consumer.class);
        Class<?> reqValCls = Class.forName("android.view.translation.TranslationRequestValue", false, cl);
        sReqValForText = reqValCls.getMethod("forText", CharSequence.class);
        Class<?> reqBuilderCls = Class.forName("android.view.translation.TranslationRequest$Builder", false, cl);
        sReqBuilderCtor = reqBuilderCls.getConstructor();
        sReqBuilderSetVals = reqBuilderCls.getMethod("setTranslationRequestValues", List.class);
        sReqBuilderBuild = reqBuilderCls.getMethod("build");
        Class<?> reqCls = Class.forName("android.view.translation.TranslationRequest", false, cl);
        Class<?> cancelCls = Class.forName("android.os.CancellationSignal", false, cl);
        Class<?> translatorCls = Class.forName("android.view.translation.Translator", false, cl);
        sTranslatorTranslate = translatorCls.getMethod(
                "translate", reqCls, cancelCls, Executor.class, Consumer.class);
        sTranslatorDestroy = translatorCls.getMethod("destroy");
        Class<?> respCls = Class.forName("android.view.translation.TranslationResponse", false, cl);
        sRespGetValues = respCls.getMethod("getTranslationResponseValues");
        Class<?> sparseCls = sRespGetValues.getReturnType();
        sSparseGet = sparseCls.getMethod("get", int.class);
        Class<?> respValCls = Class.forName("android.view.translation.TranslationResponseValue", false, cl);
        sRespValGetText = respValCls.getMethod("getText");
        sSysTransReflectReady = true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String tryTranslateViaAndroidSystem(
            Context ctx, String text, String srcLang, String dstLang) {
        String pairKey = srcLang + "|" + dstLang;
        Long failedAt = sSysTransCooldown.get(pairKey);
        if (failedAt != null && (System.currentTimeMillis() - failedAt) < SYS_TRANS_COOLDOWN_MS) {
            return null;
        }
        try {
            Object tm = ctx.getSystemService("translation");
            if (tm == null) {
                sSysTransCooldown.put(pairKey, System.currentTimeMillis());
                return null;
            }
            ensureSysTransReflection(ctx.getClassLoader(), tm);
            Object translator;
            synchronized (sTranslatorPool) {
                translator = sTranslatorPool.get(pairKey);
            }
            if (translator == null) {
                Object srcLocale = sForLangTag.invoke(null, toBcp47(srcLang));
                Object dstLocale = sForLangTag.invoke(null, toBcp47(dstLang));
                Object srcSpec = sSpecCtor.newInstance(srcLocale, 1);
                Object dstSpec = sSpecCtor.newInstance(dstLocale, 1);
                Object ctxBuilder = sCtxBuilderCtor.newInstance(srcSpec, dstSpec);
                Object transCtx = sCtxBuilderBuild.invoke(ctxBuilder);

                final CountDownLatch createLatch = new CountDownLatch(1);
                final AtomicReference<Object> translatorRef = new AtomicReference<>();
                sCreateOnDeviceTranslator.invoke(tm, transCtx, sSysTransExecutor, new Consumer() {
                    @Override
                    public void accept(Object t) {
                        translatorRef.set(t);
                        createLatch.countDown();
                    }
                });
                createLatch.await(2500L, TimeUnit.MILLISECONDS);
                translator = translatorRef.get();
                if (translator == null) {
                    sSysTransCooldown.put(pairKey, System.currentTimeMillis());
                    return null;
                }
                synchronized (sTranslatorPool) {
                    Object existing = sTranslatorPool.get(pairKey);
                    if (existing != null) {
                        destroyTranslatorQuietly(translator);
                        translator = existing;
                    } else {
                        sTranslatorPool.put(pairKey, translator);
                    }
                }
            }

            Object reqVal = sReqValForText.invoke(null, text);
            Object reqBuilder = sReqBuilderCtor.newInstance();
            sReqBuilderSetVals.invoke(reqBuilder, Collections.singletonList(reqVal));
            Object req = sReqBuilderBuild.invoke(reqBuilder);

            final CountDownLatch transLatch = new CountDownLatch(1);
            final AtomicReference<Object> respRef = new AtomicReference<>();
            sTranslatorTranslate.invoke(translator, req, null, sSysTransExecutor, new Consumer() {
                @Override
                public void accept(Object resp) {
                    respRef.set(resp);
                    transLatch.countDown();
                }
            });
            transLatch.await(3500L, TimeUnit.MILLISECONDS);
            Object resp = respRef.get();
            if (resp == null) {
                synchronized (sTranslatorPool) {
                    sTranslatorPool.remove(pairKey);
                }
                destroyTranslatorQuietly(translator);
                sSysTransCooldown.put(pairKey, System.currentTimeMillis());
                return null;
            }
            Object sparseArr = sRespGetValues.invoke(resp);
            if (sparseArr != null) {
                Object respVal = sSparseGet.invoke(sparseArr, 0);
                if (respVal != null) {
                    CharSequence cs = (CharSequence) sRespValGetText.invoke(respVal);
                    if (cs != null && cs.length() > 0) {
                        return cs.toString();
                    }
                }
            }
        } catch (Throwable t) {
            synchronized (sTranslatorPool) {
                Object broken = sTranslatorPool.remove(pairKey);
                destroyTranslatorQuietly(broken);
            }
            safeLogW("Android TranslationManager unavailable for " + pairKey, t);
            sSysTransCooldown.put(pairKey, System.currentTimeMillis());
        }
        return null;
    }

    private static String toBcp47(String norm) {
        if ("zhtw".equalsIgnoreCase(norm)) return "zh-TW";
        if ("zhhk".equalsIgnoreCase(norm)) return "zh-HK";
        if ("ptbr".equalsIgnoreCase(norm)) return "pt-BR";
        if ("esmx".equalsIgnoreCase(norm)) return "es-MX";
        if ("esus".equalsIgnoreCase(norm)) return "es-US";
        if ("frca".equalsIgnoreCase(norm)) return "fr-CA";
        return norm;
    }

    // -------------------------------------------------------------------------
    // Helpers (avoid android.text.TextUtils / android.util.Log crashes on host JVM)
    // -------------------------------------------------------------------------

    private static String safeStr(String s) {
        return s != null ? s : "";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static void safeLogI(String msg) {
        try {
            Log.i(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    private static void safeLogW(String msg, Throwable t) {
        try {
            Log.w(TAG, msg, t);
        } catch (Throwable ignored) {
        }
    }
}
