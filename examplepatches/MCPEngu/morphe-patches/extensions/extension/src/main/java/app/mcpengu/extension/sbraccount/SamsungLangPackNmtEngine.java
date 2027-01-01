package app.mcpengu.extension.sbraccount;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Direct in-process NMT inference engine for Samsung Language Pack APKs
 * ({@code com.samsung.android.nmt.apps.t2t.languagepack.*} /
 * {@code com.samsung.sr.nmt.apps.t2t.languagepack.*}).
 *
 * <p>Loads {@code SrCppModelJni} ({@code libcpp_infer_lib.so}) and
 * {@code SentencePieceVocabJni} ({@code libsentencepiece_lib.so}) and the pack's
 * {@code assets/<pair>/} models/vocabs directly via {@code createPackageContext}
 * and {@link AssetManager#openFd(String)}, enabling 100% offline translation on any
 * Android device without root or {@code intellivoiceservice} {@code *ForExternal}.
 */
public final class SamsungLangPackNmtEngine {
    private static final String TAG = "app.mcpengu.sbr.LangPackNmt";
    private static final String SR_CPP_CLASS =
            "com.samsung.sr.nmt.t2t.translator.engine.model.SrCppModelJni";
    private static final String SP_VOCAB_CLASS =
            "com.samsung.sr.nmt.t2t.translator.engine.vocab.sentencepiece.SentencePieceVocabJni";

    private static final int MAX_LOADED_MODELS = 2;
    private static final int DEFAULT_BEAM_SIZE = 2;
    private static final long FAILED_COOLDOWN_MS = 60_000L;
    private static final int LONG_LINE_CHAR_THRESHOLD = 220;

    private static final Set<String> SKIP_ASSET_DIRS = new HashSet<>(Arrays.asList(
            "dexopt", "webkit", "images", "sounds"));

    private static final Map<String, PackJniRuntime> sRuntimes = new HashMap<>();
    private static volatile PackJniRuntime sSharedJniRuntime;
    private static final Object sRuntimeLock = new Object();

    private static final LinkedHashMap<String, LoadedDirection> sLoadedModels =
            new LinkedHashMap<>(4, 0.75f, true);
    private static final Object sCacheLock = new Object();
    private static final Object sLoadLock = new Object();
    private static final ConcurrentHashMap<String, Long> sFailedCooldown =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, List<String[]>> sDiscoveredDirections =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, DiscoveredConfig> sDiscoveredConfigs =
            new ConcurrentHashMap<>();
    private static final java.util.regex.Pattern LINE_SPLIT =
            java.util.regex.Pattern.compile("\\r?\\n");
    private static final long MAX_EXTRACTED_ASSET_BYTES = 256L * 1024 * 1024;

    private SamsungLangPackNmtEngine() {
    }

    public static void clearDiscoveryCache() {
        sDiscoveredDirections.clear();
        sDiscoveredConfigs.clear();
        sFailedCooldown.clear();
        synchronized (sCacheLock) {
            for (LoadedDirection ld : sLoadedModels.values()) {
                ld.closed = true;
                safeDeleteModel(ld.runtime, ld.srCppInstance, ld.modelHandle);
                safeClearSp(ld.runtime, ld.spInstance, ld.srcVocabHandle);
                if (ld.dstVocabHandle != ld.srcVocabHandle) {
                    safeClearSp(ld.runtime, ld.spInstance, ld.dstVocabHandle);
                }
            }
            sLoadedModels.clear();
        }
    }

    /**
     * Dynamically inspects an installed Samsung NMT language pack APK's {@code assets/&lt;root&gt;/configs/*.yaml}
     * to discover every supported {@code [sourceLanguage, targetLanguage]} direction without hardcoding.
     */
    public static List<String[]> discoverSupportedDirections(Context ctx, String packPkg) {
        if (ctx == null || isBlank(packPkg)) {
            return Collections.emptyList();
        }
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        if (!SamsungAiBinderBridge.isTrustedLanguagePack(appCtx, packPkg)) {
            return Collections.emptyList();
        }
        List<String[]> cached = sDiscoveredDirections.get(packPkg);
        if (cached != null) {
            return cached;
        }
        List<String[]> dirs = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try {
            AssetManager assets = appCtx.createPackageContext(packPkg, 0).getAssets();
            for (String root : listCandidateAssetRoots(assets, packPkg)) {
                String configsDir = root + "/configs";
                String[] files = null;
                try {
                    files = assets.list(configsDir);
                } catch (Throwable ignored) {
                }
                if (files == null) continue;
                for (String f : files) {
                    if (f == null || !f.toLowerCase(Locale.US).endsWith(".yaml")) continue;
                    PackModelConfig cfg = tryReadYamlAsset(assets, configsDir + "/" + f);
                    if (cfg == null) continue;
                    if (!"SrCpp".equals(cfg.engineType)
                            || !"sentencepiece".equalsIgnoreCase(cfg.vocabType)) {
                        continue;
                    }
                    if (isBlank(cfg.sourceLanguage) || isBlank(cfg.targetLanguage)
                            || isBlank(cfg.modelPath) || isBlank(cfg.sourceVocabPath)) {
                        continue;
                    }
                    String key = cfg.sourceLanguage + "|" + cfg.targetLanguage;
                    sDiscoveredConfigs.putIfAbsent(packPkg + "|" + key, new DiscoveredConfig(root, cfg));
                    if (seen.add(key)) {
                        dirs.add(new String[]{cfg.sourceLanguage, cfg.targetLanguage});
                    }
                }
            }
        } catch (Throwable t) {
            safeLogW("discoverSupportedDirections failed for " + packPkg, t);
        }
        List<String[]> result = Collections.unmodifiableList(dirs);
        sDiscoveredDirections.put(packPkg, result);
        return result;
    }

    /**
     * Translates {@code text} along a resolved language pack {@code route}
     * ({@code [src, dst]} or {@code [src, pivot, dst]}).
     * Returns {@code null} if any hop cannot be translated by an installed pack.
     */
    public static String translateRoute(
            Context ctx,
            Map<String, String> directPairToPkg,
            String text,
            List<String> route) {
        if (text == null) return null;
        if (text.trim().isEmpty()) return text;
        if (ctx == null || directPairToPkg == null || route == null || route.size() < 2) {
            return null;
        }
        String current = text;
        for (int i = 0; i + 1 < route.size(); i++) {
            String src = route.get(i);
            String dst = route.get(i + 1);
            String pkg = directPairToPkg.get(src + "|" + dst);
            if (isBlank(pkg)) {
                return null;
            }
            String hopResult = translateSingleHop(ctx, pkg, src, dst, current);
            if (hopResult == null) {
                return null;
            }
            current = hopResult;
        }
        return current;
    }

    static String translateSingleHop(
            Context ctx, String packPkg, String srcLang, String dstLang, String text) {
        if (text == null) return null;
        if (text.trim().isEmpty()) return text;

        LoadedDirection dir = getOrLoadDirection(ctx, packPkg, srcLang, dstLang);
        if (dir == null) {
            return null;
        }
        try {
            return translateMultiline(dir, text);
        } catch (Throwable t) {
            safeLogW("Inference failed for " + packPkg + " (" + srcLang + "->" + dstLang + ")", t);
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Multiline, Markdown & Chunked Translation Pipeline
    // -------------------------------------------------------------------------

    private static String translateMultiline(LoadedDirection dir, String text) throws Throwable {
        if (text.indexOf('\n') < 0) {
            return translateFormattedLine(dir, text);
        }
        String[] lines = text.split("\n", -1);
        StringBuilder out = new StringBuilder(text.length() + 32);
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) out.append('\n');
            String translated = translateFormattedLine(dir, lines[i]);
            if (translated == null) {
                return null;
            }
            out.append(translated);
        }
        return out.toString();
    }

    private static String translateFormattedLine(LoadedDirection dir, String line) throws Throwable {
        if (line == null || line.isEmpty() || !containsLetter(line)) {
            return line;
        }
        String[] parts = splitLineAffixes(line);
        String leading = parts[0];
        String core = parts[1];
        String trailing = parts[2];
        if (core.isEmpty() || !containsLetter(core)) {
            return line;
        }
        String translated = translateCoreWithChunking(dir, core);
        if (translated == null) {
            return null;
        }
        return leading + translated + trailing;
    }

    /**
     * Splits a single line into {@code [leadingWhitespaceAndMarkdownPrefix, coreText, trailingWhitespace]}.
     */
    static String[] splitLineAffixes(String line) {
        int len = line.length();
        int start = 0;
        while (start < len && Character.isWhitespace(line.charAt(start))) {
            start++;
        }
        int end = len;
        while (end > start && Character.isWhitespace(line.charAt(end - 1))) {
            end--;
        }
        String trimmed = line.substring(start, end);
        String[] prefixes = {"### ", "## ", "# ", "- ", "* "};
        for (String p : prefixes) {
            if (trimmed.startsWith(p)) {
                start += p.length();
                while (start < end && Character.isWhitespace(line.charAt(start))) {
                    start++;
                }
                break;
            }
        }
        return new String[]{
                line.substring(0, start),
                line.substring(start, end),
                line.substring(end)
        };
    }

    private static String translateCoreWithChunking(LoadedDirection dir, String core)
            throws Throwable {
        int maxTokens = Math.max(32, dir.cfg.maxInputLength - 4);
        dir.inferenceLock.lock();
        try {
            if (dir.closed) return null;
            if (core.length() <= LONG_LINE_CHAR_THRESHOLD) {
                int[] probe = encodeLocked(dir, core);
                if (probe == null || probe.length == 0) {
                    return core;
                }
                if (probe.length <= maxTokens) {
                    return translateEncodedLocked(dir, probe);
                }
            }

            List<String> sentences = splitSentencesForNmt(core);
            StringBuilder joined = new StringBuilder(core.length() + 32);
            for (String sent : sentences) {
                if (isBlank(sent)) continue;
                String partOut;
                if (!containsLetter(sent)) {
                    partOut = sent.trim();
                } else {
                    int[] ids = encodeLocked(dir, sent);
                    if (ids == null || ids.length == 0) {
                        partOut = sent.trim();
                    } else if (ids.length <= maxTokens) {
                        partOut = translateEncodedLocked(dir, ids);
                    } else {
                        StringBuilder chunked = new StringBuilder();
                        for (int off = 0; off < ids.length; off += maxTokens) {
                            int count = Math.min(maxTokens, ids.length - off);
                            int[] slice = Arrays.copyOfRange(ids, off, off + count);
                            String dec = translateEncodedLocked(dir, slice);
                            if (dec == null) return null;
                            if (chunked.length() > 0 && !dec.isEmpty()) chunked.append(' ');
                            chunked.append(dec);
                        }
                        partOut = chunked.toString();
                    }
                }
                if (partOut == null) return null;
                if (joined.length() > 0 && !partOut.isEmpty()) {
                    joined.append(' ');
                }
                joined.append(partOut);
            }
            return joined.toString();
        } finally {
            dir.inferenceLock.unlock();
        }
    }

    private static int[] encodeLocked(LoadedDirection dir, String segment) throws Throwable {
        String prep = segment.trim();
        if (prep.isEmpty()) return new int[0];
        if (dir.cfg.lowerCase) {
            prep = prep.toLowerCase(Locale.ROOT);
        }
        if (dir.cfg.dirTokId == -1 && !dir.cfg.dirTokStr.isEmpty()) {
            prep = dir.cfg.dirTokStr + " " + prep;
        }
        return (int[]) dir.runtime.spEncode.invoke(
                dir.spInstance, dir.srcVocabHandle, prep);
    }

    private static String translateEncodedLocked(LoadedDirection dir, int[] spIds)
            throws Throwable {
        if (spIds == null || spIds.length == 0) {
            return "";
        }
        int prefixCount = 0;
        if (dir.cfg.spaceTokId != -1) prefixCount++;
        if (dir.cfg.dirTokId != -1) prefixCount++;

        int maxBody = Math.max(1, dir.cfg.maxInputLength - prefixCount - 1);
        int bodyLen = Math.min(spIds.length, maxBody);
        int[] inputIds = new int[prefixCount + bodyLen + 1];
        int idx = 0;
        if (dir.cfg.spaceTokId != -1) {
            inputIds[idx++] = dir.cfg.spaceTokId;
        }
        if (dir.cfg.dirTokId != -1) {
            inputIds[idx++] = dir.cfg.dirTokId;
        }
        System.arraycopy(spIds, 0, inputIds, idx, bodyLen);
        inputIds[idx + bodyLen] = dir.cfg.eosId;

        int[] outIds = (int[]) dir.runtime.srTranslate.invoke(
                dir.srCppInstance,
                inputIds,
                dir.cfg.eosId,
                dir.modelHandle,
                1,
                DEFAULT_BEAM_SIZE);
        if (outIds == null || outIds.length == 0) {
            return "";
        }

        int[] filtered = filterOutputTokens(outIds, dir.cfg.padId, dir.cfg.eosId);
        if (filtered.length == 0) {
            return "";
        }
        String decoded = (String) dir.runtime.spDecode.invoke(
                dir.spInstance, dir.dstVocabHandle, filtered);
        return decoded != null ? decoded.trim() : null;
    }

    static int[] filterOutputTokens(int[] outIds, int padId, int eosId) {
        int[] buf = new int[outIds.length];
        int n = 0;
        for (int id : outIds) {
            if (id == padId) continue;
            if (id == eosId) {
                if (n > 0) break;
                continue;
            }
            buf[n++] = id;
        }
        return n == buf.length ? buf : Arrays.copyOf(buf, n);
    }

    static List<String> splitSentencesForNmt(String text) {
        List<String> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        int start = 0;
        int n = text.length();
        for (int i = 0; i < n; i++) {
            char ch = text.charAt(i);
            if (ch == '。' || ch == '！' || ch == '？') {
                String seg = text.substring(start, i + 1).trim();
                if (!seg.isEmpty()) out.add(seg);
                start = i + 1;
                continue;
            }
            if ((ch == '.' || ch == '!' || ch == '?')
                    && (i + 1 >= n || Character.isWhitespace(text.charAt(i + 1)))) {
                String seg = text.substring(start, i + 1).trim();
                if (!seg.isEmpty()) out.add(seg);
                start = i + 1;
            }
        }
        if (start < n) {
            String tail = text.substring(start).trim();
            if (!tail.isEmpty()) out.add(tail);
        }
        if (out.isEmpty()) out.add(text);
        return out;
    }

    // -------------------------------------------------------------------------
    // Model Loading & LRU Cache
    // -------------------------------------------------------------------------

    private static LoadedDirection getOrLoadDirection(
            Context ctx, String packPkg, String srcLang, String dstLang) {
        String key = packPkg + "|" + normalizeLang(srcLang) + "|" + normalizeLang(dstLang);
        Long failedAt = sFailedCooldown.get(key);
        if (failedAt != null && (System.currentTimeMillis() - failedAt) < FAILED_COOLDOWN_MS) {
            return null;
        }
        synchronized (sCacheLock) {
            LoadedDirection existing = sLoadedModels.get(key);
            if (existing != null && !existing.closed) {
                return existing;
            }
        }

        synchronized (sLoadLock) {
            synchronized (sCacheLock) {
                LoadedDirection existing = sLoadedModels.get(key);
                if (existing != null && !existing.closed) {
                    return existing;
                }
            }
            failedAt = sFailedCooldown.get(key);
            if (failedAt != null && (System.currentTimeMillis() - failedAt) < FAILED_COOLDOWN_MS) {
                return null;
            }

            LoadedDirection loaded = loadDirectionInternal(ctx, packPkg, srcLang, dstLang);
            if (loaded == null) {
                sFailedCooldown.put(key, System.currentTimeMillis());
                return null;
            }

            LoadedDirection evicted = null;
            synchronized (sCacheLock) {
                sLoadedModels.put(key, loaded);
                if (sLoadedModels.size() > MAX_LOADED_MODELS) {
                    Iterator<Map.Entry<String, LoadedDirection>> it =
                            sLoadedModels.entrySet().iterator();
                    if (it.hasNext()) {
                        evicted = it.next().getValue();
                        it.remove();
                    }
                }
            }
            if (evicted != null) {
                evicted.close();
            }
            return loaded;
        }
    }

    private static LoadedDirection loadDirectionInternal(
            Context ctx, String packPkg, String srcLang, String dstLang) {
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        PackJniRuntime runtime = getOrCreateRuntime(appCtx, packPkg);
        if (runtime == null) {
            return null;
        }

        DiscoveredConfig discovered = discoverConfig(runtime.assets, packPkg, srcLang, dstLang);
        if (discovered == null) {
            safeLogW("No config found in " + packPkg + " for " + srcLang + "->" + dstLang, null);
            return null;
        }
        PackModelConfig cfg = discovered.cfg;
        if (!"SrCpp".equals(cfg.engineType) || !"sentencepiece".equalsIgnoreCase(cfg.vocabType)) {
            safeLogW("Unsupported engine/vocab in " + packPkg + ": engine="
                    + cfg.engineType + ", vocab=" + cfg.vocabType, null);
            return null;
        }

        String root = discovered.assetRootDir;
        String modelAsset = joinAssetPath(root, cfg.modelPath);
        String hparamsAsset = joinAssetPath(root, cfg.hParamsPath);
        String srcVocabAsset = joinAssetPath(root, cfg.sourceVocabPath);
        String dstVocabAsset = joinAssetPath(root, cfg.targetVocabPath);

        Object srCppInstance = null;
        Object spInstance = null;
        long modelHandle = -1L;
        long srcVocabHandle = -1L;
        long dstVocabHandle = -1L;
        try {
            srCppInstance = runtime.srCppClass.getDeclaredConstructor().newInstance();
            spInstance = runtime.spVocabClass.getDeclaredConstructor().newInstance();

            try (FdHandle srcVocabFd = openAssetFdOrExtract(appCtx, runtime.assets, packPkg, srcVocabAsset)) {
                srcVocabHandle = (Long) runtime.spLoadByFd.invoke(
                        spInstance,
                        srcVocabFd.fd,
                        srcVocabFd.offset,
                        srcVocabFd.length);
            }
            if (srcVocabHandle == 0L || srcVocabHandle == -1L) {
                safeLogW("Invalid srcVocabHandle=" + srcVocabHandle + " for " + srcVocabAsset, null);
                return null;
            }

            if (cfg.useUnionVocab || dstVocabAsset.equals(srcVocabAsset)) {
                dstVocabHandle = srcVocabHandle;
            } else {
                try (FdHandle dstVocabFd = openAssetFdOrExtract(appCtx, runtime.assets, packPkg, dstVocabAsset)) {
                    dstVocabHandle = (Long) runtime.spLoadByFd.invoke(
                            spInstance,
                            dstVocabFd.fd,
                            dstVocabFd.offset,
                            dstVocabFd.length);
                }
                if (dstVocabHandle == 0L || dstVocabHandle == -1L) {
                    safeLogW("Invalid dstVocabHandle=" + dstVocabHandle + " for " + dstVocabAsset, null);
                    safeClearSp(runtime, spInstance, srcVocabHandle);
                    return null;
                }
            }

            try (FdHandle modelFd = openAssetFdOrExtract(appCtx, runtime.assets, packPkg, modelAsset);
                 FdHandle hparamsFd = openAssetFdOrExtract(appCtx, runtime.assets, packPkg, hparamsAsset)) {
                modelHandle = (Long) runtime.srLoadByFd.invoke(
                        srCppInstance,
                        modelFd.fd,
                        modelFd.offset,
                        modelFd.length,
                        hparamsFd.fd,
                        hparamsFd.offset,
                        hparamsFd.length,
                        true,
                        cfg.maxInputLength,
                        cfg.maxOutputLength,
                        cfg.modelType);
            }
            if (modelHandle == 0L || modelHandle == -1L) {
                safeLogW("Invalid modelHandle=" + modelHandle + " for " + modelAsset, null);
                safeClearSp(runtime, spInstance, srcVocabHandle);
                if (dstVocabHandle != srcVocabHandle) {
                    safeClearSp(runtime, spInstance, dstVocabHandle);
                }
                return null;
            }

            safeLogI("Loaded in-process NMT model: " + packPkg + " (" + srcLang + "->" + dstLang
                    + ", asset=" + modelAsset + ")");
            return new LoadedDirection(
                    runtime, srCppInstance, modelHandle,
                    spInstance, srcVocabHandle, dstVocabHandle, cfg);
        } catch (Throwable t) {
            safeLogW("Failed loading in-process NMT model " + packPkg + " (" + srcLang + "->" + dstLang + ")", t);
            if (srCppInstance != null && modelHandle != 0L && modelHandle != -1L) {
                safeDeleteModel(runtime, srCppInstance, modelHandle);
            }
            if (spInstance != null && srcVocabHandle != 0L && srcVocabHandle != -1L) {
                safeClearSp(runtime, spInstance, srcVocabHandle);
            }
            if (spInstance != null && dstVocabHandle != 0L && dstVocabHandle != -1L
                    && dstVocabHandle != srcVocabHandle) {
                safeClearSp(runtime, spInstance, dstVocabHandle);
            }
            return null;
        }
    }

    private static PackJniRuntime getOrCreateRuntime(Context appCtx, String packPkg) {
        synchronized (sRuntimeLock) {
            PackJniRuntime cached = sRuntimes.get(packPkg);
            if (cached != null) {
                return cached;
            }
            PackJniRuntime created = createRuntime(appCtx, packPkg);
            if (created != null) {
                sRuntimes.put(packPkg, created);
                if (sSharedJniRuntime == null) {
                    sSharedJniRuntime = created;
                }
            }
            return created;
        }
    }

    private static PackJniRuntime createRuntime(Context appCtx, String packPkg) {
        if (!SamsungAiBinderBridge.isTrustedLanguagePack(appCtx, packPkg)) {
            safeLogW("Refusing untrusted language pack runtime: " + packPkg, null);
            return null;
        }
        AssetManager assets = null;
        ClassLoader packCl = null;

        try {
            Context packCtx = appCtx.createPackageContext(
                    packPkg,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
            assets = packCtx.getAssets();
            packCl = packCtx.getClassLoader();
        } catch (Throwable t) {
            safeLogW("createPackageContext(INCLUDE_CODE) failed for " + packPkg + ", trying PathClassLoader", t);
        }

        if (assets == null || packCl == null) {
            try {
                if (assets == null) {
                    Context resCtx = appCtx.createPackageContext(packPkg, 0);
                    assets = resCtx.getAssets();
                }
                ApplicationInfo ai = appCtx.getPackageManager().getApplicationInfo(packPkg, 0);
                StringBuilder dexPath = new StringBuilder(ai.sourceDir);
                if (ai.splitSourceDirs != null) {
                    for (String split : ai.splitSourceDirs) {
                        dexPath.append(File.pathSeparator).append(split);
                    }
                }
                StringBuilder libPath = new StringBuilder();
                if (!isBlank(ai.nativeLibraryDir)) {
                    libPath.append(ai.nativeLibraryDir);
                }
                for (String abi : Build.SUPPORTED_ABIS) {
                    if (libPath.length() > 0) libPath.append(File.pathSeparator);
                    libPath.append(ai.sourceDir).append("!/lib/").append(abi);
                    if (ai.splitSourceDirs != null) {
                        for (String split : ai.splitSourceDirs) {
                            libPath.append(File.pathSeparator).append(split).append("!/lib/").append(abi);
                        }
                    }
                }
                Class<?> pathClCls = Class.forName("dalvik.system.PathClassLoader");
                packCl = (ClassLoader) pathClCls.getConstructor(
                        String.class, String.class, ClassLoader.class)
                        .newInstance(dexPath.toString(), libPath.toString(), ClassLoader.getSystemClassLoader());
            } catch (Throwable t) {
                safeLogW("PathClassLoader fallback failed for " + packPkg, t);
                return null;
            }
        }

        try {
            return resolveJniMethods(packCl, assets);
        } catch (UnsatisfiedLinkError ule) {
            if (sSharedJniRuntime != null) {
                safeLogI("Reusing shared JNI runtime for " + packPkg + " after UnsatisfiedLinkError");
                return sSharedJniRuntime.withAssets(assets);
            }
            safeLogW("UnsatisfiedLinkError loading JNI from " + packPkg, ule);
            return null;
        } catch (Throwable t) {
            if (t.getCause() instanceof UnsatisfiedLinkError && sSharedJniRuntime != null) {
                safeLogI("Reusing shared JNI runtime for " + packPkg + " after wrapped UnsatisfiedLinkError");
                return sSharedJniRuntime.withAssets(assets);
            }
            safeLogW("Failed to resolve JNI classes/methods from " + packPkg, t);
            return null;
        }
    }

    private static PackJniRuntime resolveJniMethods(ClassLoader cl, AssetManager assets)
            throws Throwable {
        Class<?> srCppCls = Class.forName(SR_CPP_CLASS, true, cl);
        Class<?> spVocabCls = Class.forName(SP_VOCAB_CLASS, true, cl);

        Method srLoadByFd = srCppCls.getDeclaredMethod(
                "loadModelByFileDescriptorInner",
                int.class, long.class, long.class,
                int.class, long.class, long.class,
                boolean.class, int.class, int.class, String.class);
        srLoadByFd.setAccessible(true);

        Method srTranslate = srCppCls.getDeclaredMethod(
                "translateInner",
                int[].class, int.class, long.class, int.class, int.class);
        srTranslate.setAccessible(true);

        Method srInterrupt = srCppCls.getDeclaredMethod("interruptInner", long.class);
        srInterrupt.setAccessible(true);

        Method srDelete = srCppCls.getDeclaredMethod("deleteInner", long.class);
        srDelete.setAccessible(true);

        Method spLoadByFd = spVocabCls.getDeclaredMethod(
                "loadInnerByFileDescriptorInner",
                int.class, long.class, long.class);
        spLoadByFd.setAccessible(true);

        Method spEncode = spVocabCls.getDeclaredMethod("encodeInner", long.class, String.class);
        spEncode.setAccessible(true);

        Method spDecode = spVocabCls.getDeclaredMethod("decodeInner", long.class, int[].class);
        spDecode.setAccessible(true);

        Method spClear = spVocabCls.getDeclaredMethod("clearInner", long.class);
        spClear.setAccessible(true);

        return new PackJniRuntime(
                assets, srCppCls, spVocabCls,
                srLoadByFd, srTranslate, srInterrupt, srDelete,
                spLoadByFd, spEncode, spDecode, spClear);
    }

    // -------------------------------------------------------------------------
    // Asset & Config Discovery + YAML Parser
    // -------------------------------------------------------------------------

    private static List<String> listCandidateAssetRoots(AssetManager assets, String packPkg) {
        List<String> candidateRoots = new ArrayList<>();
        int lpIdx = packPkg != null ? packPkg.indexOf(".languagepack.") : -1;
        if (lpIdx >= 0) {
            String suffix = packPkg.substring(lpIdx + ".languagepack.".length());
            if (!suffix.isEmpty()) candidateRoots.add(suffix);
        }
        try {
            String[] top = assets.list("");
            if (top != null) {
                for (String entry : top) {
                    if (entry != null && !SKIP_ASSET_DIRS.contains(entry)
                            && !candidateRoots.contains(entry)) {
                        candidateRoots.add(entry);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return candidateRoots;
    }

    static DiscoveredConfig discoverConfig(
            AssetManager assets, String packPkg, String srcLang, String dstLang) {
        if (assets == null) return null;
        String rawSrc = srcLang != null ? srcLang.trim().toLowerCase(Locale.US) : "";
        String rawDst = dstLang != null ? dstLang.trim().toLowerCase(Locale.US) : "";
        String normSrc = normalizeLang(srcLang);
        String normDst = normalizeLang(dstLang);

        DiscoveredConfig cachedExact = sDiscoveredConfigs.get(packPkg + "|" + rawSrc + "|" + rawDst);
        if (cachedExact != null) return cachedExact;

        List<String> candidateRoots = listCandidateAssetRoots(assets, packPkg);
        DiscoveredConfig fallback = null;

        for (String root : candidateRoots) {
            String configsDir = root + "/configs";
            PackModelConfig exact = tryReadYamlAsset(assets, configsDir + "/" + rawSrc + "2" + rawDst + ".yaml");
            if (exact != null) {
                DiscoveredConfig dc = new DiscoveredConfig(root, exact);
                sDiscoveredConfigs.putIfAbsent(packPkg + "|" + rawSrc + "|" + rawDst, dc);
                return dc;
            }
            if (!normSrc.equals(rawSrc) || !normDst.equals(rawDst)) {
                PackModelConfig exactNorm = tryReadYamlAsset(assets, configsDir + "/" + normSrc + "2" + normDst + ".yaml");
                if (exactNorm != null && fallback == null) {
                    fallback = new DiscoveredConfig(root, exactNorm);
                }
            }
            try {
                String[] files = assets.list(configsDir);
                if (files == null) continue;
                for (String f : files) {
                    if (f == null || !f.toLowerCase(Locale.US).endsWith(".yaml")) continue;
                    PackModelConfig cfg = tryReadYamlAsset(assets, configsDir + "/" + f);
                    if (cfg == null) continue;
                    if (rawSrc.equals(cfg.sourceLanguage) && rawDst.equals(cfg.targetLanguage)) {
                        DiscoveredConfig dc = new DiscoveredConfig(root, cfg);
                        sDiscoveredConfigs.putIfAbsent(packPkg + "|" + rawSrc + "|" + rawDst, dc);
                        return dc;
                    }
                    if (fallback == null
                            && normalizeLang(cfg.sourceLanguage).equals(normSrc)
                            && normalizeLang(cfg.targetLanguage).equals(normDst)) {
                        fallback = new DiscoveredConfig(root, cfg);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    private static PackModelConfig tryReadYamlAsset(AssetManager assets, String assetPath) {
        try (InputStream is = assets.open(assetPath)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) {
                baos.write(buf, 0, n);
            }
            return parseYamlConfig(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
            return null;
        }
    }

    static PackModelConfig parseYamlConfig(String yamlText) {
        if (yamlText == null) return null;
        PackModelConfig cfg = new PackModelConfig();
        String[] lines = LINE_SPLIT.split(yamlText);
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int colon = line.indexOf(':');
            if (colon <= 0) continue;
            String key = line.substring(0, colon).trim();
            String val = stripQuotes(line.substring(colon + 1).trim());
            switch (key) {
                case "sourceLanguage":
                    cfg.sourceLanguage = val.toLowerCase(Locale.US);
                    break;
                case "targetLanguage":
                    cfg.targetLanguage = val.toLowerCase(Locale.US);
                    break;
                case "engineType":
                    cfg.engineType = val;
                    break;
                case "modelPath":
                    cfg.modelPath = val;
                    break;
                case "hParamsPath":
                    cfg.hParamsPath = val;
                    break;
                case "modelType":
                    cfg.modelType = val;
                    break;
                case "vocabType":
                    cfg.vocabType = val;
                    break;
                case "useUnionVocab":
                    cfg.useUnionVocab = parseBool(val, false);
                    break;
                case "sourceVocabPath":
                    cfg.sourceVocabPath = val;
                    break;
                case "targetVocabPath":
                    cfg.targetVocabPath = val;
                    break;
                case "lowerCase":
                    cfg.lowerCase = parseBool(val, false);
                    break;
                case "dirTokId":
                    cfg.dirTokId = parseInt(val, -1);
                    break;
                case "dirTokStr":
                    cfg.dirTokStr = val;
                    break;
                case "spaceTokId":
                    cfg.spaceTokId = parseInt(val, -1);
                    break;
                case "maxInputLength":
                    cfg.maxInputLength = Math.max(1, Math.min(4096, parseInt(val, 256)));
                    break;
                case "maxOutputLength":
                    cfg.maxOutputLength = Math.max(1, Math.min(4096, parseInt(val, 256)));
                    break;
                case "padId":
                    cfg.padId = parseInt(val, 0);
                    break;
                case "eosId":
                    cfg.eosId = parseInt(val, 1);
                    break;
                case "compatibilityProcessLevel":
                    cfg.compatibilityProcessLevel = parseInt(val, 0);
                    break;
                case "needCompatibilityProcess":
                    cfg.needCompatibilityProcess = parseBool(val, false);
                    break;
                case "fairseqModelPath":
                    cfg.fairseqModelPath = val;
                    break;
                case "fairseqHParamsPath":
                    cfg.fairseqHParamsPath = val;
                    break;
                case "fairseqVocabPath":
                    cfg.fairseqVocabPath = val;
                    break;
                case "fairseqDirTokId":
                    cfg.fairseqDirTokId = parseInt(val, -1);
                    break;
                default:
                    break;
            }
        }
        if (cfg.dirTokId != -1) {
            cfg.dirTokStr = "";
        }
        if (cfg.compatibilityProcessLevel == 1 || cfg.needCompatibilityProcess) {
            cfg.modelPath = cfg.fairseqModelPath;
            cfg.hParamsPath = cfg.fairseqHParamsPath;
            cfg.sourceVocabPath = cfg.fairseqVocabPath;
            cfg.targetVocabPath = cfg.fairseqVocabPath;
            cfg.modelType = "fairseq";
            cfg.vocabType = "sentencepiece";
            cfg.useUnionVocab = true;
            if (cfg.compatibilityProcessLevel == 1) {
                cfg.dirTokId = cfg.fairseqDirTokId;
                if (cfg.dirTokId != -1) {
                    cfg.dirTokStr = "";
                }
            }
        }
        if (cfg.useUnionVocab || cfg.targetVocabPath.isEmpty()) {
            cfg.targetVocabPath = cfg.sourceVocabPath;
        }
        return cfg;
    }

    // -------------------------------------------------------------------------
    // Asset FD & Helpers
    // -------------------------------------------------------------------------

    private static FdHandle openAssetFdOrExtract(
            Context appCtx, AssetManager assets, String packPkg, String assetPath)
            throws IOException {
        if (assetPath == null || assetPath.isEmpty() || assetPath.startsWith("/")
                || assetPath.contains("..") || assetPath.contains("\\")) {
            throw new IOException("Unsafe asset path");
        }
        try {
            AssetFileDescriptor afd = assets.openFd(assetPath);
            return new FdHandle(
                    afd,
                    null,
                    afd.getParcelFileDescriptor().getFd(),
                    afd.getStartOffset(),
                    afd.getLength());
        } catch (IOException compressedOrMissing) {
            File baseCache = new File(appCtx.getCacheDir(), "nmt_pack_cache");
            File cacheDir = new File(baseCache, packPkg);
            String baseCanon = baseCache.getCanonicalPath();
            String dirCanon = cacheDir.getCanonicalPath();
            if (!dirCanon.startsWith(baseCanon + File.separator)) {
                throw new IOException("Unsafe pack cache path");
            }
            if (!cacheDir.exists() && !cacheDir.mkdirs()) {
                throw compressedOrMissing;
            }
            File outFile = new File(cacheDir, assetPath.replace('/', '_'));
            if (!outFile.getCanonicalPath().startsWith(dirCanon + File.separator)) {
                throw new IOException("Unsafe extracted asset path");
            }
            if (!outFile.exists() || outFile.length() == 0L) {
                File tmp = new File(cacheDir, outFile.getName() + ".tmp");
                try (InputStream in = assets.open(assetPath);
                     FileOutputStream fos = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[65536];
                    long total = 0L;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > MAX_EXTRACTED_ASSET_BYTES) {
                            throw new IOException("Extracted asset exceeds 256 MiB limit");
                        }
                        fos.write(buf, 0, n);
                    }
                    fos.getFD().sync();
                } catch (IOException e) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    throw e;
                }
                if (!tmp.renameTo(outFile) && !outFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    throw new IOException("Failed to stage compressed asset " + assetPath);
                }
            }
            ParcelFileDescriptor pfd = ParcelFileDescriptor.open(
                    outFile, ParcelFileDescriptor.MODE_READ_ONLY);
            return new FdHandle(null, pfd, pfd.getFd(), 0L, outFile.length());
        }
    }

    private static void safeDeleteModel(PackJniRuntime runtime, Object srCppInstance, long handle) {
        try {
            runtime.srInterrupt.invoke(srCppInstance, handle);
        } catch (Throwable ignored) {
        }
        try {
            runtime.srDelete.invoke(srCppInstance, handle);
        } catch (Throwable ignored) {
        }
    }

    private static void safeClearSp(PackJniRuntime runtime, Object spInstance, long handle) {
        try {
            runtime.spClear.invoke(spInstance, handle);
        } catch (Throwable ignored) {
        }
    }

    private static String joinAssetPath(String root, String rel) {
        if (rel == null || rel.isEmpty() || rel.startsWith("/")
                || rel.contains("..") || rel.contains("\\")) {
            throw new IllegalArgumentException("Unsafe relative asset path");
        }
        if (rel.startsWith(root + "/")) return rel;
        return root + "/" + rel;
    }

    private static String normalizeLang(String code) {
        if (code == null) return "";
        String c = code.trim().toLowerCase(Locale.US);
        if ("zhcn".equals(c) || "zh-cn".equals(c) || "zh_cn".equals(c) || "zh-hans".equals(c)) {
            return "zh";
        }
        if ("zhtw".equals(c) || "zh-tw".equals(c) || "zh_tw".equals(c) || "zh-hant".equals(c)) {
            return "zhtw";
        }
        if ("zhhk".equals(c) || "zh-hk".equals(c) || "zh_hk".equals(c)) {
            return "zhhk";
        }
        if ("ptbr".equals(c) || "pt-br".equals(c) || "pt_br".equals(c) || "pt".equals(c)) {
            return "pt";
        }
        if ("esmx".equals(c) || "es-mx".equals(c) || "es_mx".equals(c)
                || "esus".equals(c) || "es-us".equals(c) || "es_us".equals(c)) {
            return "es";
        }
        if ("frca".equals(c) || "fr-ca".equals(c) || "fr_ca".equals(c)) {
            return "fr";
        }
        if ("iw".equals(c)) return "he";
        if ("in".equals(c)) return "id";
        if ("jp".equals(c)) return "ja";
        if ("nb".equals(c) || "nn".equals(c)) return "no";
        if ("tl".equals(c)) return "fil";
        return c;
    }

    private static boolean containsLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetter(s.charAt(i))) return true;
        }
        return false;
    }

    private static String stripQuotes(String s) {
        if (s.length() >= 2) {
            char first = s.charAt(0);
            char last = s.charAt(s.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return s.substring(1, s.length() - 1);
            }
        }
        return s;
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static boolean parseBool(String s, boolean def) {
        if ("true".equalsIgnoreCase(s)) return true;
        if ("false".equalsIgnoreCase(s)) return false;
        return def;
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

    // -------------------------------------------------------------------------
    // Data Structures
    // -------------------------------------------------------------------------

    static final class PackModelConfig {
        String sourceLanguage = "";
        String targetLanguage = "";
        String engineType = "";
        String modelPath = "";
        String hParamsPath = "";
        String modelType = "t2t";
        String vocabType = "sentencepiece";
        boolean useUnionVocab = false;
        String sourceVocabPath = "";
        String targetVocabPath = "";
        boolean lowerCase = false;
        int dirTokId = -1;
        String dirTokStr = "";
        int spaceTokId = -1;
        int maxInputLength = 256;
        int maxOutputLength = 256;
        int padId = 0;
        int eosId = 1;
        int compatibilityProcessLevel = 0;
        boolean needCompatibilityProcess = false;
        String fairseqModelPath = "";
        String fairseqHParamsPath = "";
        String fairseqVocabPath = "";
        int fairseqDirTokId = -1;
    }

    static final class DiscoveredConfig {
        final String assetRootDir;
        final PackModelConfig cfg;

        DiscoveredConfig(String assetRootDir, PackModelConfig cfg) {
            this.assetRootDir = assetRootDir;
            this.cfg = cfg;
        }
    }

    private static final class PackJniRuntime {
        final AssetManager assets;
        final Class<?> srCppClass;
        final Class<?> spVocabClass;
        final Method srLoadByFd;
        final Method srTranslate;
        final Method srInterrupt;
        final Method srDelete;
        final Method spLoadByFd;
        final Method spEncode;
        final Method spDecode;
        final Method spClear;

        PackJniRuntime(
                AssetManager assets,
                Class<?> srCppClass,
                Class<?> spVocabClass,
                Method srLoadByFd,
                Method srTranslate,
                Method srInterrupt,
                Method srDelete,
                Method spLoadByFd,
                Method spEncode,
                Method spDecode,
                Method spClear) {
            this.assets = assets;
            this.srCppClass = srCppClass;
            this.spVocabClass = spVocabClass;
            this.srLoadByFd = srLoadByFd;
            this.srTranslate = srTranslate;
            this.srInterrupt = srInterrupt;
            this.srDelete = srDelete;
            this.spLoadByFd = spLoadByFd;
            this.spEncode = spEncode;
            this.spDecode = spDecode;
            this.spClear = spClear;
        }

        PackJniRuntime withAssets(AssetManager newAssets) {
            return new PackJniRuntime(
                    newAssets, srCppClass, spVocabClass,
                    srLoadByFd, srTranslate, srInterrupt, srDelete,
                    spLoadByFd, spEncode, spDecode, spClear);
        }
    }

    private static final class LoadedDirection {
        final ReentrantLock inferenceLock = new ReentrantLock();
        final PackJniRuntime runtime;
        final Object srCppInstance;
        final long modelHandle;
        final Object spInstance;
        final long srcVocabHandle;
        final long dstVocabHandle;
        final PackModelConfig cfg;
        volatile boolean closed;

        LoadedDirection(
                PackJniRuntime runtime,
                Object srCppInstance,
                long modelHandle,
                Object spInstance,
                long srcVocabHandle,
                long dstVocabHandle,
                PackModelConfig cfg) {
            this.runtime = runtime;
            this.srCppInstance = srCppInstance;
            this.modelHandle = modelHandle;
            this.spInstance = spInstance;
            this.srcVocabHandle = srcVocabHandle;
            this.dstVocabHandle = dstVocabHandle;
            this.cfg = cfg;
        }

        void close() {
            inferenceLock.lock();
            try {
                if (closed) return;
                closed = true;
                safeDeleteModel(runtime, srCppInstance, modelHandle);
                safeClearSp(runtime, spInstance, srcVocabHandle);
                if (dstVocabHandle != srcVocabHandle) {
                    safeClearSp(runtime, spInstance, dstVocabHandle);
                }
            } finally {
                inferenceLock.unlock();
            }
        }
    }

    private static final class FdHandle implements Closeable {
        final AssetFileDescriptor afd;
        final ParcelFileDescriptor pfd;
        final int fd;
        final long offset;
        final long length;

        FdHandle(AssetFileDescriptor afd, ParcelFileDescriptor pfd, int fd, long offset, long length) {
            this.afd = afd;
            this.pfd = pfd;
            this.fd = fd;
            this.offset = offset;
            this.length = length;
        }

        @Override
        public void close() {
            if (afd != null) {
                try {
                    afd.close();
                } catch (Throwable ignored) {
                }
            }
            if (pfd != null) {
                try {
                    pfd.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
