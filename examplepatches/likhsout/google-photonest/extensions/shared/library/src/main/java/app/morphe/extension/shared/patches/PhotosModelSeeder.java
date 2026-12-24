package app.morphe.extension.shared.patches;

import android.app.*;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.hardware.HardwareBuffer;
import android.os.*;
import android.os.Process;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.*;

import app.morphe.extension.shared.*;
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

import static app.morphe.extension.shared.settings.MorpheUiPrimitives.*;

public final class PhotosModelSeeder {
    public static boolean isPatchIncluded() { return false; }
    public static final String PREF_KEY_AUTO_DOWNLOAD_MODELS = "morphe_ai_models_auto_download";
    public static volatile boolean isModelPatchEnabled;

    private static final Object LOCK = new Object();
    private static final String MDD_MODELS_REL_PATH = "datadownload/shared/public", SHARED_PREFS_DIR_NAME = "shared_prefs",
            PREFS_NAME = "morphe_settings", MDD_GROUPS_XML = "gms_icing_mdd_groups.xml", MDD_FILES_XML = "gms_icing_mdd_shared_files.xml",
            STOCK_PACKAGE = "com.google.android.apps.photos", MORPHE_PACKAGE = "app.morphe.android.apps.photos";
    private static final String[] GPU_ONLY_MODEL_FILES = {"pfdm_v2_gpu.tflite.enc", "pfdrff_v2_gpu.tflite.enc", "pfpfd_v2.tflite.enc", "pfdmtw_v2.tflite.enc"};
    private static final String[] LOW_TIER_SOC_KEYWORDS = {"sm6225", "sm6125", "sm6115", "sm4250", "sm4350",
            "bengal", "khaje", "trinket", "monaco", "sapphire", "sapphiren", "spes", "spesn", "topaz", "tapas"};
    private static final Pattern MDD_SHARED_FILE_ENTRY = Pattern.compile("<string name=\"([0-9a-f]{40})\\|0\">([^<]+)</string>");
    private static final Pattern MDD_FILE_NAME = Pattern.compile("datadownloadfile_\\d+"),
            MDD_URL = Pattern.compile("https?://[^\\s\\u0000-\\u001f\"<>()]+"),
            MDD_SHA1 = Pattern.compile("[0-9a-f]{40}"),
            MDD_GROUP_FALLBACK = Pattern.compile("^[\\u0000-\\u001f]*([a-zA-Z0-9_\\-]+)"),
            MDD_XML_ENTRY = Pattern.compile("<string\\s+name=\"([^\"]+)\">([^<]+)</string>");

    private static volatile boolean isSeeded, isDownloading, sCrashGuardInstalled, sDownloadCancelled;
    private static volatile Boolean sIsLowTierGpu, sCachedAutoDownloadEnabled;
    private static volatile Set<String> sCachedExcludedGroups;
    private static volatile int cachedExpectedCount = -1;
    private static volatile Map<String, String> sCachedShaToFile, sCachedFileToSha, sCachedUrlToFile, sCachedFileToUrl;
    private static final ThreadLocal<Boolean> sInCrashGuard = new ThreadLocal<>();

    private PhotosModelSeeder() {}

    public static boolean isLowTierGpuDevice() {
        if (sIsLowTierGpu != null) return sIsLowTierGpu;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                if (!HardwareBuffer.isSupported(1, 1, HardwareBuffer.R_8, 1, HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE)) return sIsLowTierGpu = true;
                try (HardwareBuffer buf = HardwareBuffer.create(1, 1, HardwareBuffer.R_8, 1, HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE)) {
                    if (buf == null) return sIsLowTierGpu = true;
                }
            } catch (Throwable t) { return sIsLowTierGpu = true; }
        }
        String board = Build.BOARD != null ? Build.BOARD.toLowerCase(Locale.ROOT) : "";
        String hw = Build.HARDWARE != null ? Build.HARDWARE.toLowerCase(Locale.ROOT) : "";
        String soc = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Build.SOC_MODEL != null) ? Build.SOC_MODEL.toLowerCase(Locale.ROOT) : "";
        for (String kw : LOW_TIER_SOC_KEYWORDS) if (board.contains(kw) || hw.contains(kw) || soc.contains(kw)) return sIsLowTierGpu = true;
        return sIsLowTierGpu = false;
    }

    public static Set<String> getExcludedGroups() {
        if (sCachedExcludedGroups != null) return sCachedExcludedGroups;
        Set<String> ex = new HashSet<>(Collections.singletonList("stamp_ab_on"));
        if (isLowTierGpuDevice()) { ex.add("psyduck_gpu"); ex.add("unblur_v2_gpu"); }
        return sCachedExcludedGroups = Collections.unmodifiableSet(ex);
    }

    public static int getExpectedModelCount() {
        if (cachedExpectedCount <= 0) cachedExpectedCount = parseUrlToFileMapping().size();
        return cachedExpectedCount;
    }

    public static boolean isBypassAutoDownload() { return false; }
    public static boolean getDefaultAutoDownload() { return !isBypassAutoDownload(); }
    public static boolean isAutoDownloadEnabled() { return isAutoDownloadEnabled(Utils.getContextOrNull()); }

    public static boolean isAutoDownloadEnabled(Context context) {
        if (sCachedAutoDownloadEnabled != null) return sCachedAutoDownloadEnabled;
        boolean fb = getDefaultAutoDownload();
        try {
            Context ctx = context != null ? context : Utils.getContextOrNull();
            if (ctx != null) return sCachedAutoDownloadEnabled = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(PREF_KEY_AUTO_DOWNLOAD_MODELS, fb);
        } catch (Throwable ignored) {}
        return fb;
    }

    public static void setAutoDownloadEnabled(Context context, boolean enabled) {
        sCachedAutoDownloadEnabled = enabled; sDownloadCancelled = !enabled;
        if (context == null) return;
        try { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(PREF_KEY_AUTO_DOWNLOAD_MODELS, enabled).commit(); }
        catch (Throwable t) { Logger.printException(() -> "Failed saving auto-download pref", t); }
        if (!enabled) try {
            File dir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH);
            if (dir.exists() && countModelsInDir(dir) == 0) CdnAssetDownloader.unlockOwnerDirectory(dir);
        } catch (Throwable ignored) {}
    }

    public static long getCachedModelsSizeBytes(Context context) {
        if (context == null) return 0L;
        File[] files = new File(context.getFilesDir(), MDD_MODELS_REL_PATH).listFiles();
        long total = 0L;
        if (files != null) for (File f : files) if (f != null && f.isFile()) total += Math.max(0L, f.length());
        return total;
    }

    private static String formatStorageBytes(long bytes) {
        if (bytes <= 0L) return "0 B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    public static long deleteCachedModels(Context context) {
        if (context == null) return 0L;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        setAutoDownloadEnabled(app, false); isSeeded = false;
        long freed = 0L; File dir = new File(app.getFilesDir(), MDD_MODELS_REL_PATH);
        if (dir.isDirectory()) {
            CdnAssetDownloader.unlockDirectory(dir);
            File[] files = dir.listFiles();
            if (files != null) for (File f : files) if (f != null && f.isFile()) { long len = Math.max(0L, f.length()); if (f.delete()) freed += len; }
            CdnAssetDownloader.unlockOwnerDirectory(dir);
        }
        return freed;
    }

    public static void installMddCrashGuard() {
        if (sCrashGuardInstalled) return;
        synchronized (LOCK) {
            if (sCrashGuardInstalled) return;
            try {
                Thread.UncaughtExceptionHandler def = Thread.getDefaultUncaughtExceptionHandler();
                Thread.UncaughtExceptionHandler[] ref = new Thread.UncaughtExceptionHandler[1];
                ref[0] = (t, err) -> {
                    if (Boolean.TRUE.equals(sInCrashGuard.get())) { if (def != null && def != ref[0]) def.uncaughtException(t, err); return; }
                    sInCrashGuard.set(Boolean.TRUE);
                    boolean suppressed = false;
                    try { suppressed = isMddOrModelException(t, err); } catch (Throwable ignored) {} finally { sInCrashGuard.remove(); }
                    if (!suppressed && def != null && def != ref[0]) def.uncaughtException(t, err);
                };
                Thread.setDefaultUncaughtExceptionHandler(ref[0]);
                sCrashGuardInstalled = true;
            } catch (Throwable ignored) {}
        }
    }

    private static boolean isMddOrModelException(Thread thread, Throwable t) {
        if (t == null) return false;
        String tn = thread != null ? thread.getName() : "";
        if (tn != null && (tn.contains("MDD") || tn.contains("ptz-rcs"))) return true;
        for (Throwable c = t; c != null; c = c.getCause()) {
            String cn = c.getClass().getName();
            if ("bvrh".equals(cn) || cn.endsWith(".bvrh") || cn.contains("bvrh")) return true;
            StackTraceElement[] tr = c.getStackTrace();
            if (tr != null) for (StackTraceElement ste : tr) {
                String s = ste.getClassName();
                if ("bvra".equals(s) || "bvru".equals(s) || "bvrl".equals(s) || "bvrh".equals(s)) return true;
            }
        }
        return false;
    }

    private static boolean manifestsReady(File prefsDir, String pkg) {
        File groups = new File(prefsDir, MDD_GROUPS_XML), files = new File(prefsDir, MDD_FILES_XML), mig = new File(prefsDir, "gms_icing_mdd_migrations.xml");
        return isManifestConfiguredForPackage(groups, pkg) && files.exists() && files.length() > 1000 && mig.exists() && mig.length() > 20;
    }

    public static void ensureManifestsFast(Context context) {
        if (context == null || context.getPackageName() == null || !context.getPackageName().contains("photos")) return;
        try {
            String pkg = context.getPackageName(); File dir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH);
            purgeGpuModelsIfUnsupported(dir);
            if (!isAutoDownloadEnabled(context) && countModelsInDir(dir) == 0) { if (dir.exists()) CdnAssetDownloader.unlockOwnerDirectory(dir); return; }
            File prefsDir = new File(context.getApplicationInfo().dataDir, SHARED_PREFS_DIR_NAME);
            if (!manifestsReady(prefsDir, pkg)) { CdnAssetDownloader.unlockOwnerDirectory(prefsDir); injectManifests(prefsDir, pkg); }
        } catch (Throwable ignored) {}
    }

    public static void enableAndEnsureSeeded(Context context) {
        isModelPatchEnabled = true; if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        installMddCrashGuard(); ensureManifestsFast(app);
        startBgWorker("PhotosModelSeederInit", () -> ensureSeeded(app));
    }

    public static void ensureSeeded(Context context) { ensureSeededInternal(context, false); }
    public static void seedAllManuallyAsync(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        sDownloadCancelled = false; startBgWorker("PhotosModelManualSeed", () -> ensureSeededInternal(app, true));
    }

    private static void startBgWorker(String name, Runnable r) {
        Thread t = new Thread(() -> { Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND); r.run(); }, name);
        t.setPriority(Thread.MIN_PRIORITY); t.start();
    }

    private static void ensureSeededInternal(Context context, boolean forceDownload) {
        if ((!isModelPatchEnabled && !forceDownload) || context == null) return;
        String pkg = context.getPackageName();
        if (pkg == null || !pkg.contains("photos") || (isSeeded && !forceDownload)) return;
        synchronized (LOCK) {
            if (isSeeded && !forceDownload) return;
            try {
                File prefsDir = new File(context.getApplicationInfo().dataDir, SHARED_PREFS_DIR_NAME);
                File modelsDir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH);
                purgeGpuModelsIfUnsupported(modelsDir);
                if (StoryFontResolver.isPatchIncluded()) StoryFontResolver.ensureFontsAsync(context);
                if (!forceDownload && !isAutoDownloadEnabled(context)) {
                    if (modelsDir.exists() && countModelsInDir(modelsDir) == 0) CdnAssetDownloader.unlockOwnerDirectory(modelsDir);
                    return;
                }
                if (!manifestsReady(prefsDir, pkg)) { CdnAssetDownloader.unlockOwnerDirectory(prefsDir); injectManifests(prefsDir, pkg); }
                if (getExpectedModelCount() > 0 && countModelsInDir(modelsDir) >= getExpectedModelCount() && !hasZeroByteFiles(modelsDir)) {
                    isSeeded = true; return;
                }
                sDownloadCancelled = false;
                startDynamicDownload(context, modelsDir, prefsDir);
            } catch (Throwable ignored) {}
        }
    }

    public static void purgeGpuModelsIfUnsupported(File dir) {
        if (!isLowTierGpuDevice() || dir == null || !dir.isDirectory()) return;
        boolean purged = false;
        for (String name : GPU_ONLY_MODEL_FILES) {
            File f = new File(dir, name);
            if (f.exists()) { if (!purged) CdnAssetDownloader.unlockDirectory(dir); f.delete(); purged = true; }
        }
        if (purged) CdnAssetDownloader.lockDirectory(dir);
    }

    public static boolean hasZeroByteFiles(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        for (String fn : parseFileToShaMapping().keySet()) { File f = new File(dir, fn); if (f.exists() && f.length() <= 0) return true; }
        return false;
    }

    public static boolean downloadGroup(Context context, String groupName) {
        if (context == null || groupName == null) return false;
        try {
            File dir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH); if (!dir.exists()) dir.mkdirs();
            List<ModelEntry> entries = parseAllGroupsFromManifests().get(groupName);
            if (entries == null || entries.isEmpty()) return false;
            Map<String, String> shas = parseFileToShaMapping();
            CdnAssetDownloader.unlockDirectory(dir);
            boolean ok = true;
            for (ModelEntry e : entries) if (!CdnAssetDownloader.download(e.url, new File(dir, e.filename), shas.get(e.filename))) ok = false;
            CdnAssetDownloader.lockDirectory(dir);
            return ok;
        } catch (Throwable ignored) { return false; }
    }

    private static void startDynamicDownload(Context context, File modelsDir, File prefsDir) {
        if (isDownloading) return;
        isDownloading = true;
        startBgWorker("PhotosModelCoordinator", () -> {
            try {
                if (!modelsDir.exists()) modelsDir.mkdirs();
                if (!prefsDir.exists()) prefsDir.mkdirs();
                CdnAssetDownloader.unlockDirectory(modelsDir); CdnAssetDownloader.unlockOwnerDirectory(prefsDir);
                Map<String, String> urlToFile = parseUrlToFileMapping(), fileToSha = parseFileToShaMapping();
                if (urlToFile.isEmpty()) return;
                AtomicInteger dl = new AtomicInteger(0); CountDownLatch latch = new CountDownLatch(urlToFile.size());
                ExecutorService pool = Executors.newFixedThreadPool(3, r -> { Thread t = new Thread(r, "PhotosModelDL"); t.setPriority(Thread.MIN_PRIORITY); t.setDaemon(true); return t; });
                for (Map.Entry<String, String> e : urlToFile.entrySet()) {
                    pool.submit(() -> {
                        try {
                            if (sDownloadCancelled) return;
                            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                            if (CdnAssetDownloader.download(e.getKey(), new File(modelsDir, e.getValue()), fileToSha.get(e.getValue()))) dl.incrementAndGet();
                        } finally { latch.countDown(); }
                    });
                }
                pool.shutdown(); latch.await();
                if (!sDownloadCancelled && dl.get() >= urlToFile.size()) {
                    injectManifests(prefsDir, context.getPackageName()); CdnAssetDownloader.lockDirectory(modelsDir); isSeeded = true;
                }
            } catch (Throwable ignored) {} finally { isDownloading = false; }
        });
    }

    public static class ModelEntry {
        public final String url, filename, sha;
        public ModelEntry(String url, String filename, String sha) { this.url = url; this.filename = filename; this.sha = sha; }
        public ModelEntry(String url, String filename) { this(url, filename, null); }
    }

    public static Map<String, String> parseShaToFileMapping() {
        if (sCachedShaToFile != null) return sCachedShaToFile;
        String xml = MddManifests.MANIFESTS.get(MDD_FILES_XML);
        if (xml == null) return Collections.emptyMap();
        Map<String, String> map = new HashMap<>(); Matcher m = MDD_SHARED_FILE_ENTRY.matcher(xml);
        while (m.find()) try {
            Matcher fm = MDD_FILE_NAME.matcher(new String(Base64.decode(m.group(2).trim(), Base64.DEFAULT), "ISO-8859-1"));
            if (fm.find()) map.put(m.group(1), fm.group());
        } catch (Exception ignored) {}
        return sCachedShaToFile = Collections.unmodifiableMap(map);
    }

    public static Map<String, String> parseFileToShaMapping() {
        if (sCachedFileToSha != null) return sCachedFileToSha;
        Map<String, String> map = new HashMap<>();
        for (List<ModelEntry> list : parseAllGroupsFromManifests().values()) for (ModelEntry e : list) if (e.filename != null && e.sha != null) map.put(e.filename, e.sha);
        return sCachedFileToSha = Collections.unmodifiableMap(map);
    }

    public static Map<String, String> parseUrlToFileMapping() {
        if (sCachedUrlToFile != null) return sCachedUrlToFile;
        Map<String, String> map = new LinkedHashMap<>();
        for (List<ModelEntry> list : parseAllGroupsFromManifests().values()) for (ModelEntry e : list) map.put(e.url, e.filename);
        return sCachedUrlToFile = Collections.unmodifiableMap(map);
    }

    public static Map<String, String> parseFileToUrlMapping() {
        if (sCachedFileToUrl != null) return sCachedFileToUrl;
        Map<String, String> map = new HashMap<>();
        for (Map.Entry<String, String> e : parseUrlToFileMapping().entrySet()) map.put(e.getValue(), e.getKey());
        return sCachedFileToUrl = Collections.unmodifiableMap(map);
    }

    public static Map<String, List<ModelEntry>> parseAllGroupsFromManifests() {
        Map<String, List<ModelEntry>> map = new LinkedHashMap<>();
        Map<String, String> shaToFile = parseShaToFileMapping();
        String xml = MddManifests.MANIFESTS.get(MDD_GROUPS_XML);
        if (xml == null || shaToFile.isEmpty()) return map;
        Matcher m = MDD_XML_ENTRY.matcher(xml);
        while (m.find()) {
            String group = "unknown";
            try {
                byte[] rk = Base64.decode(m.group(1).trim(), Base64.DEFAULT);
                if (rk.length > 2 && rk[0] == 0x0a && rk.length >= 2 + (rk[1] & 0xff)) group = new String(rk, 2, rk[1] & 0xff, "ISO-8859-1");
                else { Matcher fm = MDD_GROUP_FALLBACK.matcher(new String(rk, "ISO-8859-1")); if (fm.find()) group = fm.group(1); }
            } catch (Exception ignored) {}
            if (getExcludedGroups().contains(group)) continue;
            try {
                String decVal = new String(Base64.decode(m.group(2).trim(), Base64.DEFAULT), "ISO-8859-1");
                Matcher um = MDD_URL.matcher(decVal);
                List<String> urls = new ArrayList<>(); List<Integer> idx = new ArrayList<>();
                while (um.find()) { urls.add(um.group()); idx.add(um.start()); }
                List<ModelEntry> entries = new ArrayList<>();
                for (int i = 0; i < urls.size(); i++) {
                    int s = idx.get(i) + urls.get(i).length(), e = i + 1 < idx.size() ? idx.get(i + 1) : decVal.length();
                    Matcher sm = MDD_SHA1.matcher(decVal.substring(s, e));
                    if (sm.find()) { String fn = shaToFile.get(sm.group()); if (fn != null) entries.add(new ModelEntry(urls.get(i), fn, sm.group())); }
                }
                if (!entries.isEmpty()) map.put(group, entries);
            } catch (Exception ignored) {}
        }
        return map;
    }

    private static boolean isManifestConfiguredForPackage(File groupsXml, String pkg) {
        if (groupsXml == null || !groupsXml.exists() || groupsXml.length() < 500) return false;
        try {
            String c = LocalLibraryIndex.readUtf8File(groupsXml, 2 * 1024 * 1024);
            String stockB64 = "Eh5jb20uZ29vZ2xlLmFuZHJvaWQuYXBwcy5waG90b3M", morpheB64 = "Eh5hcHAubW9ycGhlLmFuZHJvaWQuYXBwcy5waG90b3M";
            String exp = STOCK_PACKAGE.equals(pkg) ? stockB64 : morpheB64, unexp = STOCK_PACKAGE.equals(pkg) ? morpheB64 : stockB64;
            if (!c.contains(exp) || c.contains("CgR1ZG9u" + unexp)) return false;
            boolean hasGpu = c.contains("Cgtwc3lkdWNrX2dwdR") || c.contains("Cg11bmJsdXJfdjJfZ3B1");
            return isLowTierGpuDevice() != hasGpu;
        } catch (Throwable ignored) { return false; }
    }

    private static void injectManifests(File destDir, String pkg) {
        if (!destDir.exists()) destDir.mkdirs();
        for (Map.Entry<String, String> e : MddManifests.MANIFESTS.entrySet()) {
            try (FileOutputStream fos = new FileOutputStream(new File(destDir, e.getKey()))) { fos.write(e.getValue().getBytes(StandardCharsets.UTF_8)); } catch (Exception ignored) {}
        }
        File[] files = destDir.listFiles();
        if (files == null) return;
        for (File xml : files) {
            String n = xml.getName();
            if (!n.endsWith(".xml") || !MddManifests.MANIFESTS.containsKey(n) || n.contains("phenotype") || n.contains("account")) continue;
            try {
                String content = LocalLibraryIndex.readUtf8File(xml, 4 * 1024 * 1024);
                Matcher m = MDD_XML_ENTRY.matcher(content);
                if (!m.find()) continue;
                m.reset();
                boolean changed = false; Map<String, String> dedup = new LinkedHashMap<>();
                while (m.find()) {
                    String rk = m.group(1), rv = m.group(2);
                    if (MDD_GROUPS_XML.equals(n)) {
                        try {
                            String dec = new String(Base64.decode(rk, Base64.DEFAULT), "ISO-8859-1");
                            boolean skip = false; for (String ex : getExcludedGroups()) if (dec.contains(ex)) { skip = true; break; }
                            if (skip) { changed = true; continue; }
                        } catch (Exception ignored) {}
                    }
                    String pk = patchProtobufBase64(rk, pkg, true), pv = patchProtobufBase64(rv, pkg, false);
                    if (!pk.equals(rk) || !pv.equals(rv)) changed = true;
                    dedup.put(pk, pv);
                }
                int entryCount = 0; for (int idx = 0; (idx = content.indexOf("<string ", idx)) != -1; idx += 8) entryCount++;
                if (changed || dedup.size() < entryCount) {
                    StringBuilder sb = new StringBuilder("<?xml version='1.0' encoding='utf-8'?>\n<map>\n");
                    for (Map.Entry<String, String> e : dedup.entrySet()) sb.append("    <string name=\"").append(e.getKey()).append("\">").append(e.getValue()).append("</string>\n");
                    try (FileOutputStream fos = new FileOutputStream(xml)) { fos.write(sb.append("</map>\n").toString().getBytes(StandardCharsets.UTF_8)); }
                }
            } catch (Exception ignored) {}
        }
    }

    private static String patchProtobufBase64(String b64, String targetPkg, boolean isKey) {
        if (b64 == null || b64.isEmpty()) return b64;
        try {
            String s = new String(Base64.decode(b64, Base64.DEFAULT), "ISO-8859-1"), orig = s;
            if (STOCK_PACKAGE.equals(targetPkg)) s = s.replace(MORPHE_PACKAGE, STOCK_PACKAGE);
            else if (MORPHE_PACKAGE.equals(targetPkg)) s = s.replace(STOCK_PACKAGE, MORPHE_PACKAGE);
            else if (targetPkg.length() == STOCK_PACKAGE.length()) s = s.replace(MORPHE_PACKAGE, targetPkg).replace(STOCK_PACKAGE, targetPkg);
            else {
                // Custom package name of another length: every enclosing protobuf length prefix must change too.
                byte[] raw = s.getBytes("ISO-8859-1");
                byte[] out = ProtoPackageRewriter.rewrite(raw, new String[]{MORPHE_PACKAGE, STOCK_PACKAGE}, targetPkg);
                if (out != null && out != raw) s = new String(out, "ISO-8859-1");
            }
            if (!s.equals(orig)) return Base64.encodeToString(s.getBytes("ISO-8859-1"), Base64.NO_WRAP | ((isKey || !b64.endsWith("=")) ? Base64.NO_PADDING : 0));
        } catch (Throwable ignored) {}
        return b64;
    }

    private static int countModelsInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return 0;
        int c = 0; for (String fn : parseFileToShaMapping().keySet()) { File f = new File(dir, fn); if (f.exists() && f.length() > 0) c++; }
        return c;
    }

    public static class ModelHealthReport {
        public final int totalExpected; public int healthyCount, corruptedCount, missingCount;
        public final List<String> corruptedFiles = new ArrayList<>(), missingFiles = new ArrayList<>();
        public ModelHealthReport(int totalExpected) { this.totalExpected = totalExpected; }
        public boolean isAllHealthy() { return healthyCount == totalExpected && corruptedCount == 0 && missingCount == 0 && totalExpected > 0; }
    }

    public static ModelHealthReport evaluateHealth(Context context) {
        if (context == null) return new ModelHealthReport(0);
        File dir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH); Map<String, String> shas = parseFileToShaMapping();
        ModelHealthReport r = new ModelHealthReport(shas.size());
        for (Map.Entry<String, String> e : shas.entrySet()) {
            File f = new File(dir, e.getKey());
            if (!f.exists()) { r.missingCount++; r.missingFiles.add(e.getKey()); }
            else if (f.length() > 0 && e.getValue().equalsIgnoreCase(CdnAssetDownloader.calculateSha1(f))) r.healthyCount++;
            else { r.corruptedCount++; r.corruptedFiles.add(e.getKey()); }
        }
        return r;
    }

    public interface HealthRepairCallback { void onProgress(String status, int current, int total); void onComplete(ModelHealthReport finalReport); }

    public static void repairAllModelsAsync(Context context, HealthRepairCallback callback) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        new Thread(() -> {
            try {
                File dir = new File(app.getFilesDir(), MDD_MODELS_REL_PATH), prefsDir = new File(app.getApplicationInfo().dataDir, SHARED_PREFS_DIR_NAME);
                if (!dir.exists()) dir.mkdirs();
                CdnAssetDownloader.unlockDirectory(dir); CdnAssetDownloader.unlockOwnerDirectory(prefsDir);
                Map<String, String> shas = parseFileToShaMapping(), urls = parseFileToUrlMapping();
                List<String> repair = new ArrayList<>(); int cur = 0, total = shas.size();
                for (Map.Entry<String, String> e : shas.entrySet()) {
                    cur++;
                    if (callback != null) callback.onProgress("Verifying integrity (" + cur + "/" + total + ")...", cur, total);
                    File f = new File(dir, e.getKey());
                    if (!f.exists() || f.length() <= 0 || !e.getValue().equalsIgnoreCase(CdnAssetDownloader.calculateSha1(f))) {
                        if (f.exists()) f.delete();
                        repair.add(e.getKey());
                    }
                }
                for (int i = 0; i < repair.size(); i++) {
                    String fn = repair.get(i), url = urls.get(fn);
                    if (callback != null) callback.onProgress("Repairing model (" + (i + 1) + "/" + repair.size() + ")...", i + 1, repair.size());
                    if (url != null) CdnAssetDownloader.download(url, new File(dir, fn), shas.get(fn));
                }
                injectManifests(prefsDir, app.getPackageName()); CdnAssetDownloader.lockDirectory(dir); isSeeded = true;
            } catch (Throwable ignored) {}
            if (callback != null) callback.onComplete(evaluateHealth(app));
        }, "PhotosModelRepair").start();
    }

    public static void showModelManagerDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float d = activity.getResources().getDisplayMetrics().density; Theme theme = Theme.get(activity);
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        int warnColor = theme.isDark ? 0xFFFFB74D : 0xFFB45309, side = dp(d, 16), topBase = dp(d, 8), botBase = dp(d, 16), fbStatus = resolveFallbackStatusBarHeight(activity, d);

        Dialog dialog = isLarge ? new Dialog(activity) : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); Window win = dialog.getWindow();
        if (win != null && !isLarge) applyWindowChrome(win, theme);

        LinearLayout root = col(activity, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (isLarge) { root.setBackground(outlinedDrawable(theme.surface, theme.cardBorder, Math.max(1, (int) d), 28 * d)); clipToRoundedRect(root, 28 * d); }
        else root.setBackgroundColor(theme.surface);

        LinearLayout topBar = pad(row(activity), side, isLarge ? dp(d, 12) : (fbStatus + topBase), side, dp(d, 8));
        if (!isLarge) {
            Drawable bk = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            View btnBack = createHeaderIconButton(activity, bk != null ? bk : new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary), d, theme, "Navigate back", dialog::dismiss);
            margins(btnBack, dp(d, -8), 0, dp(d, 4), 0); topBar.addView(btnBack);
        } else {
            topBar.addView(margins(iconWell(activity, d, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_DOWNLOAD, theme.onPrimaryContainer), theme.primaryContainer, 10f, 36, 20), 0, 0, dp(d, 10), 0));
        }
        LinearLayout titleCol = col(activity, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleCol.addView(mediumTv(activity, "On-Device AI Models", 19f, theme.textPrimary));
        titleCol.addView(tv(activity, "Cryptographic Health & Integrity Manager", 12.5f, theme.textSecondary));
        topBar.addView(titleCol);
        if (isLarge) topBar.addView(createHeaderIconButton(activity, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary), d, theme, "Close", dialog::dismiss));
        root.addView(topBar);
        View div = new View(activity); div.setBackgroundColor(theme.outline); div.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, (int) d))); root.addView(div);

        LinearLayout body = pad(col(activity, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)), side, dp(d, 14), side, botBase);
        LinearLayout sumCard = pad(col(activity), dp(d, 16), dp(d, 16));
        sumCard.setBackground(outlinedDrawable(theme.headerCardBg, theme.cardBorder, Math.max(1, (int) d), 18 * d));
        TextView tvStatus = mediumTv(activity, "", 15f, theme.textPrimary);
        TextView tvDetail = pad(tv(activity, "", 12.5f, theme.textSecondary), 0, dp(d, 4), 0, dp(d, 12));
        sumCard.addView(tvStatus); sumCard.addView(tvDetail);

        LinearLayout autoRow = pad(row(activity), dp(d, 12), dp(d, 10)); autoRow.setMinimumHeight(dp(d, 52));
        autoRow.setBackground(outlinedDrawable(theme.card, theme.cardBorder, Math.max(1, (int) d), 12 * d));
        autoRow.setLayoutParams(margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, dp(d, 12)));
        LinearLayout adCol = col(activity, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        adCol.addView(mediumTv(activity, "Auto-download AI models", 13.5f, theme.textPrimary));
        TextView tvAutoSub = tv(activity, "", 11.5f, theme.textSecondary); adCol.addView(tvAutoSub);
        Switch swAuto = new Switch(activity); swAuto.setChecked(isAutoDownloadEnabled(activity));
        swAuto.setLayoutParams(margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), dp(d, 8), 0, 0, 0));
        autoRow.addView(adCol); autoRow.addView(swAuto); autoRow.setOnClickListener(v -> swAuto.setChecked(!swAuto.isChecked()));
        sumCard.addView(autoRow);

        LinearLayout actRow = row(activity);
        TextView btnHealth = pillButton(activity, d, theme, "Check & Repair", true, null);
        btnHealth.setLayoutParams(margins(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, 0, dp(d, 8), 0));
        TextView btnDel = pillButton(activity, d, theme, "Delete Cached", dangerBg(theme), dangerFg(theme), dangerFg(theme), 18f, null);
        actRow.addView(btnHealth); actRow.addView(btnDel); sumCard.addView(actRow); body.addView(sumCard);

        File modelsDir = new File(activity.getFilesDir(), MDD_MODELS_REL_PATH); int expectedTotal = getExpectedModelCount();
        boolean[] ignoreSw = {false};
        Runnable refreshSum = () -> {
            int cur = countModelsInDir(modelsDir); boolean zero = hasZeroByteFiles(modelsDir);
            long bytes = getCachedModelsSizeBytes(activity); boolean autoDl = isAutoDownloadEnabled(activity);
            if (cur >= expectedTotal && expectedTotal > 0 && !zero) { tvStatus.setText(cur + " / " + expectedTotal + " Models Installed (Healthy)"); tvStatus.setTextColor(successFg(theme)); }
            else if (zero) { tvStatus.setText("Corrupted or truncated models detected"); tvStatus.setTextColor(dangerFg(theme)); }
            else if (!autoDl && cur == 0) { tvStatus.setText("0 / " + expectedTotal + " Models Cached (Paused)"); tvStatus.setTextColor(theme.textSecondary); }
            else { tvStatus.setText(cur + " / " + expectedTotal + " Models Cached (Incomplete)"); tvStatus.setTextColor(warnColor); }
            tvDetail.setText((bytes > 0L ? formatStorageBytes(bytes) + " cached on device • " : "No cached model files • ") + "SHA-1 verified against MDD manifests.");
            tvAutoSub.setText(autoDl ? "ON — Seeds missing editing models automatically" : "OFF — Paused to save device storage");
            btnDel.setEnabled(bytes > 0L); btnDel.setAlpha(bytes > 0L ? 1f : 0.45f);
        };
        refreshSum.run();

        swAuto.setOnCheckedChangeListener((b, checked) -> {
            if (ignoreSw[0]) return;
            setAutoDownloadEnabled(activity, checked); refreshSum.run();
            toast(activity, checked ? "Auto-download AI models enabled" : "Auto-download paused — cached storage stays capped");
        });

        ScrollView sv = fadedScroll(activity, d);
        sv.setLayoutParams(margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f), 0, dp(d, 12), 0, dp(d, 12)));
        LinearLayout listLayout = col(activity); sv.addView(listLayout); body.addView(sv);

        Map<String, List<ModelEntry>> allGroups = parseAllGroupsFromManifests(); Map<String, String> shas = parseFileToShaMapping();
        Runnable[] refreshGroups = new Runnable[1];
        refreshGroups[0] = () -> {
            listLayout.removeAllViews();
            for (Map.Entry<String, List<ModelEntry>> e : allGroups.entrySet()) {
                String gn = e.getKey(); List<ModelEntry> list = e.getValue(); int ok = 0, bad = 0;
                for (ModelEntry me : list) {
                    File f = new File(modelsDir, me.filename);
                    if (!f.exists()) continue;
                    if (f.length() > 0 && shas.get(me.filename) != null && shas.get(me.filename).equalsIgnoreCase(CdnAssetDownloader.calculateSha1(f))) ok++; else bad++;
                }
                LinearLayout gRow = pad(row(activity), dp(d, 14), dp(d, 10)); gRow.setMinimumHeight(dp(d, 60));
                gRow.setBackground(outlinedDrawable(theme.surfaceContainer, theme.cardBorder, Math.max(1, (int) d), 14 * d));
                gRow.setLayoutParams(margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, dp(d, 8)));
                LinearLayout tc = col(activity, margins(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, 0, dp(d, 10), 0));
                tc.addView(mediumTv(activity, formatGroupName(gn), 14f, theme.textPrimary));
                tc.addView(tv(activity, bad > 0 ? (bad + " corrupted file" + (bad > 1 ? "s" : "") + " (" + ok + "/" + list.size() + " verified)")
                        : (ok + " of " + list.size() + " files verified healthy"), 12f, bad > 0 ? dangerFg(theme) : theme.textSecondary));
                gRow.addView(tc); gRow.addView(buildGroupBadge(activity, d, theme, gn, bad, ok, list.size(), () -> { refreshSum.run(); refreshGroups[0].run(); }));
                listLayout.addView(gRow);
            }
        };
        refreshGroups[0].run();

        btnHealth.setOnClickListener(v -> {
            btnHealth.setEnabled(false); btnHealth.setText("Verifying integrity...");
            repairAllModelsAsync(activity, new HealthRepairCallback() {
                @Override public void onProgress(String s, int c, int t) { activity.runOnUiThread(() -> btnHealth.setText(s)); }
                @Override public void onComplete(ModelHealthReport r) {
                    activity.runOnUiThread(() -> {
                        btnHealth.setEnabled(true); btnHealth.setText("Integrity Verified"); refreshSum.run(); refreshGroups[0].run();
                        if (r != null && r.isAllHealthy()) toast(activity, "All on-device AI models passed integrity check", true);
                    });
                }
            });
        });

        btnDel.setOnClickListener(v -> createM3MessageDialog(activity, "Delete Cached AI Models?",
                "This deletes all cached on-device editing models (" + formatStorageBytes(getCachedModelsSizeBytes(activity)) + ") and pauses automatic downloads.\n\n"
                        + "• Library browsing, backup, and exports work normally.\n• Editing tools (Magic Eraser, Unblur, Relight) can re-download models on demand anytime.",
                "Delete Models", () -> {
                    btnDel.setEnabled(false); btnDel.setText("Deleting...");
                    new Thread(() -> {
                        long freed = deleteCachedModels(activity);
                        activity.runOnUiThread(() -> {
                            ignoreSw[0] = true; swAuto.setChecked(false); ignoreSw[0] = false;
                            btnDel.setText("Delete Cached"); refreshSum.run(); refreshGroups[0].run();
                            toast(activity, "Freed " + formatStorageBytes(freed) + " of cached AI models", true);
                        });
                    }, "PhotosModelDelete").start();
                }, true).show());

        TextView btnAll = pillButton(activity, d, theme, "Verify & Seed All Models", true, null);
        btnAll.setOnClickListener(v -> {
            btnAll.setText("Healing models in background..."); btnAll.setEnabled(false); seedAllManuallyAsync(activity);
            toast(activity, "Started background verification and download for all AI models", true); dialog.dismiss();
        });
        body.addView(btnAll); root.addView(body);
        if (!isLarge) applyEdgeToEdgeInsets(root, topBar, body, side, topBase, botBase, fbStatus);
        dialog.setContentView(root); dialog.show();
        if (isLarge) PhenotypeFlagManager.applyAdaptiveDialogBounds(dialog, activity);
        else if (win != null) { win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT); win.setGravity(Gravity.CENTER); }
    }

    private static TextView buildGroupBadge(Activity act, float d, Theme t, String gn, int bad, int ok, int total, Runnable onDone) {
        if (bad == 0 && ok >= total && total > 0) {
            TextView b = pad(mediumTv(act, "Healthy", 12f, successFg(t)), dp(d, 12), dp(d, 6));
            b.setMinimumHeight(dp(d, 36)); b.setGravity(Gravity.CENTER);
            b.setBackground(outlinedDrawable(successBg(t), successFg(t), Math.max(1, (int) d), 10 * d));
            return b;
        }
        boolean isRep = bad > 0;
        TextView[] ref = new TextView[1];
        ref[0] = pillButton(act, d, t, isRep ? "Repair" : "Download", isRep ? dangerBg(t) : t.primary, isRep ? dangerFg(t) : t.onPrimary,
                isRep ? dangerFg(t) : Color.TRANSPARENT, 18f, () -> {
                    ref[0].setText(isRep ? "Repairing..." : "Downloading..."); ref[0].setClickable(false);
                    new Thread(() -> {
                        boolean s = downloadGroup(act, gn);
                        act.runOnUiThread(() -> { toast(act, (s ? (isRep ? "Repaired group: " : "Installed group: ") : "Failed for ") + formatGroupName(gn)); onDone.run(); });
                    }).start();
                });
        ref[0].setTextSize(12f); ref[0].setMinimumHeight(dp(d, 36));
        return ref[0];
    }

    private static String formatGroupName(String raw) {
        if (raw == null) return "AI Model Pack";
        String l = raw.toLowerCase(Locale.ROOT);
        if (l.contains("magic") || l.contains("eraser") || l.contains("inpaint") || l.contains("buttercup") || l.contains("udon")) return "Magic Eraser & Camouflage";
        if (l.contains("portrait") || l.contains("face") || l.contains("relight") || l.contains("segmenter")) return "Portrait Relight & Blur";
        if (l.contains("sky") || l.contains("color_pop")) return "Sky Suggestions & Color Pop";
        if (l.contains("cinematic") || l.contains("depth") || l.contains("3d")) return "Cinematic 3D Depth";
        if (l.contains("unblur") || l.contains("mochi") || l.contains("psyduck")) return "Photo Unblur & Fix";
        if (l.contains("cubelut") || l.contains("grainy") || l.contains("light_leak") || l.contains("tonefix")) return "Real Film & Texture Looks";
        if (l.contains("template") || l.contains("collage")) return "Collage & Layout Engine";
        return raw.replace("_", " ");
    }
}
