package app.morphe.extension.shared.patches;

import android.content.Context;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Base64;
import android.os.Build;
import android.hardware.HardwareBuffer;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Switch;
import android.graphics.drawable.Drawable;
import java.util.Locale;

public final class PhotosModelSeeder {
    public static boolean isPatchIncluded() { return false; }
    private static final Object LOCK = new Object();
    private static volatile boolean isSeeded = false;
    private static volatile boolean isDownloading = false;

    private static final String MDD_MODELS_REL_PATH = "datadownload/shared/public";
    private static final String SHARED_PREFS_DIR_NAME = "shared_prefs";
    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_AUTO_DOWNLOAD_MODELS = "morphe_ai_models_auto_download";
    private static final String MDD_GROUPS_XML = "gms_icing_mdd_groups.xml";
    private static final String MDD_FILES_XML = "gms_icing_mdd_shared_files.xml";

    // Non-ML promo assets from old A/B experiments that are not genuine editing models
    private static final Set<String> EXCLUDED_NON_MODEL_GROUPS = new HashSet<>(
        Collections.singletonList("stamp_ab_on")
    );

    // GPU-exclusive model files that must be purged on low-tier devices to force CPU fallback
    private static final String[] GPU_ONLY_MODEL_FILES = new String[] {
        "pfdm_v2_gpu.tflite.enc",
        "pfdrff_v2_gpu.tflite.enc",
        "pfpfd_v2.tflite.enc",
        "pfdmtw_v2.tflite.enc"
    };

    private static volatile Boolean sIsLowTierGpu = null;
    private static volatile Set<String> sCachedExcludedGroups = null;

    /**
     * Dynamically determines whether the device has a low-tier GPU or Gralloc driver
     * incapable of allocating HardwareBuffer.R_8 (format 56) with USAGE_GPU_SAMPLED_IMAGE (0x100).
     * Budget GPUs (e.g. Adreno 610/612 on Snapdragon 680/685) crash in libnative.so when attempting
     * GPU shader allocation. Falling back to the CPU pipeline (mochi_cpu / unblur_v1_cpu) runs cleanly.
     */
    public static boolean isLowTierGpuDevice() {
        if (sIsLowTierGpu != null) return sIsLowTierGpu;

        // 1. Android 10+ HardwareBuffer capability probe
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                if (!HardwareBuffer.isSupported(1, 1, HardwareBuffer.R_8, 1, HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE)) {
                    Logger.printInfo(() -> "PhotosModelSeeder: HardwareBuffer does not support R_8 + USAGE_GPU_SAMPLED_IMAGE. Flagging as low-tier GPU device.");
                    sIsLowTierGpu = true;
                    return true;
                }
                try (HardwareBuffer testBuf = HardwareBuffer.create(1, 1, HardwareBuffer.R_8, 1, HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE)) {
                    if (testBuf == null) {
                        Logger.printInfo(() -> "PhotosModelSeeder: HardwareBuffer.create returned null. Flagging as low-tier GPU device.");
                        sIsLowTierGpu = true;
                        return true;
                    }
                } catch (Throwable t) {
                    Logger.printInfo(() -> "PhotosModelSeeder: HardwareBuffer test allocation failed: " + t.getMessage() + ". Flagging as low-tier GPU device.");
                    sIsLowTierGpu = true;
                    return true;
                }
            } catch (Throwable t) {
                Logger.printInfo(() -> "PhotosModelSeeder: HardwareBuffer check exception: " + t.getMessage() + ". Flagging as low-tier GPU device.");
                sIsLowTierGpu = true;
                return true;
            }
        }

        // 2. Chipset & Board fallback list for budget SoCs with known Gralloc format 56 limitations
        final String board = Build.BOARD != null ? Build.BOARD.toLowerCase(Locale.ROOT) : "";
        final String hardware = Build.HARDWARE != null ? Build.HARDWARE.toLowerCase(Locale.ROOT) : "";
        final String socModel = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Build.SOC_MODEL != null)
                ? Build.SOC_MODEL.toLowerCase(Locale.ROOT)
                : "";

        List<String> lowTierKeywords = Arrays.asList(
            "sm6225", "sm6125", "sm6115", "sm4250", "sm4350",
            "bengal", "khaje", "trinket", "monaco",
            "sapphire", "sapphiren", "spes", "spesn", "topaz", "tapas"
        );

        for (String kw : lowTierKeywords) {
            if (board.contains(kw) || hardware.contains(kw) || socModel.contains(kw)) {
                final String matched = kw;
                Logger.printInfo(() -> "PhotosModelSeeder: Low-tier SoC matched keyword '" + matched +
                        "' (board=" + board + ", hardware=" + hardware + ", soc=" + socModel + "). Flagging as low-tier GPU device.");
                sIsLowTierGpu = true;
                return true;
            }
        }

        sIsLowTierGpu = false;
        return false;
    }

    /**
     * Returns the dynamic set of excluded groups based on device hardware capability.
     */
    public static Set<String> getExcludedGroups() {
        if (sCachedExcludedGroups != null) return sCachedExcludedGroups;
        Set<String> excluded = new HashSet<>(EXCLUDED_NON_MODEL_GROUPS);
        if (isLowTierGpuDevice()) {
            excluded.add("psyduck_gpu");
            excluded.add("unblur_v2_gpu");
            Logger.printInfo(() -> "PhotosModelSeeder: Low-tier GPU device detected. Excluded GPU groups: [psyduck_gpu, unblur_v2_gpu]");
        }
        sCachedExcludedGroups = Collections.unmodifiableSet(excluded);
        return sCachedExcludedGroups;
    }

    private static volatile int cachedExpectedCount = -1;

    private PhotosModelSeeder() {}

    public static int getExpectedModelCount() {
        if (cachedExpectedCount <= 0) {
            cachedExpectedCount = parseUrlToFileMapping().size();
        }
        return cachedExpectedCount;
    }

    public static volatile boolean isModelPatchEnabled = false;
    private static volatile Boolean sCachedAutoDownloadEnabled = null;
    private static volatile boolean sDownloadCancelled = false;
    // 3 parallel download threads: fast enough to complete quickly, low enough not to starve photo sync
    private static final int DOWNLOAD_PARALLELISM = 3;

    public static boolean isBypassAutoDownload() {
        return false;
    }

    public static boolean getDefaultAutoDownload() {
        return !isBypassAutoDownload();
    }

    public static boolean isAutoDownloadEnabled() {
        return isAutoDownloadEnabled(Utils.getContextOrNull());
    }

    public static boolean isAutoDownloadEnabled(Context context) {
        Boolean cached = sCachedAutoDownloadEnabled;
        if (cached != null) return cached;
        boolean fallback = getDefaultAutoDownload();
        try {
            Context ctx = context != null ? context : Utils.getContextOrNull();
            if (ctx != null) {
                boolean value = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .getBoolean(PREF_KEY_AUTO_DOWNLOAD_MODELS, fallback);
                sCachedAutoDownloadEnabled = value;
                return value;
            }
        } catch (Throwable ignored) {}
        return fallback;
    }

    public static void setAutoDownloadEnabled(Context context, boolean enabled) {
        sCachedAutoDownloadEnabled = enabled;
        sDownloadCancelled = !enabled;
        if (context != null) {
            try {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(PREF_KEY_AUTO_DOWNLOAD_MODELS, enabled)
                        .commit();
            } catch (Throwable t) {
                Logger.printException(() -> "PhotosModelSeeder: Failed saving auto-download pref", t);
            }
            if (!enabled) {
                try {
                    File modelsDir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH);
                    if (modelsDir.exists() && countModelsInDir(modelsDir) == 0) {
                        CdnAssetDownloader.unlockOwnerDirectory(modelsDir);
                    }
                } catch (Throwable ignored) {}
            }
        }
    }

    public static long getCachedModelsSizeBytes(Context context) {
        if (context == null) return 0L;
        File modelsDir = new File(context.getFilesDir(), MDD_MODELS_REL_PATH);
        if (!modelsDir.exists() || !modelsDir.isDirectory()) return 0L;
        long total = 0L;
        File[] files = modelsDir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f != null && f.isFile()) {
                    total += Math.max(0L, f.length());
                }
            }
        }
        return total;
    }

    private static String formatStorageBytes(long bytes) {
        if (bytes <= 0L) return "0 B";
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /**
     * Deletes all cached MDD AI model files to reclaim storage and pauses startup auto-download.
     * Leaves the empty model directory writable for owner so stock on-demand editing downloads still work.
     */
    public static long deleteCachedModels(Context context) {
        if (context == null) return 0L;
        Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        setAutoDownloadEnabled(appContext, false);
        isSeeded = false;

        long freedBytes = 0L;
        File modelsDir = new File(appContext.getFilesDir(), MDD_MODELS_REL_PATH);
        if (modelsDir.exists() && modelsDir.isDirectory()) {
            CdnAssetDownloader.unlockDirectory(modelsDir);
            File[] files = modelsDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f != null && f.isFile()) {
                        long len = Math.max(0L, f.length());
                        if (f.delete()) {
                            freedBytes += len;
                        }
                    }
                }
            }
            CdnAssetDownloader.unlockOwnerDirectory(modelsDir);
        }
        final long finalFreed = freedBytes;
        Logger.printInfo(() -> "PhotosModelSeeder: Deleted cached AI models (" + formatStorageBytes(finalFreed) + " freed)");
        return freedBytes;
    }

    private static volatile boolean sCrashGuardInstalled = false;
    private static final ThreadLocal<Boolean> sInCrashGuard = new ThreadLocal<>();

    public static void installMddCrashGuard() {
        if (sCrashGuardInstalled) return;
        synchronized (LOCK) {
            if (sCrashGuardInstalled) return;
            try {
                final Thread.UncaughtExceptionHandler defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
                final Thread.UncaughtExceptionHandler[] guardRef = new Thread.UncaughtExceptionHandler[1];
                guardRef[0] = (thread, throwable) -> {
                    if (Boolean.TRUE.equals(sInCrashGuard.get())) {
                        if (defaultHandler != null && defaultHandler != guardRef[0]) {
                            defaultHandler.uncaughtException(thread, throwable);
                        }
                        return;
                    }
                    sInCrashGuard.set(Boolean.TRUE);
                    boolean suppressed = false;
                    try {
                        if (isMddOrModelException(thread, throwable)) {
                            Logger.printInfo(() -> "MddCrashGuard: Safely intercepted and suppressed fatal MDD exception on thread [" +
                                    (thread != null ? thread.getName() : "unknown") + "]: " + throwable);
                            suppressed = true;
                        }
                    } catch (Throwable ignored) {
                        // Never block propagation to the default crash handler.
                    } finally {
                        sInCrashGuard.remove();
                    }
                    if (!suppressed && defaultHandler != null && defaultHandler != guardRef[0]) {
                        defaultHandler.uncaughtException(thread, throwable);
                    }
                };
                Thread.setDefaultUncaughtExceptionHandler(guardRef[0]);
                sCrashGuardInstalled = true;
                Logger.printInfo(() -> "PhotosModelSeeder: MDD thread crash guard successfully installed");
            } catch (Throwable t) {
                Logger.printInfo(() -> "PhotosModelSeeder: Failed to install MDD crash guard: " + t.getMessage());
            }
        }
    }

    private static boolean isMddOrModelException(Thread thread, Throwable t) {
        if (t == null) return false;
        String threadName = thread != null ? thread.getName() : "";
        if (threadName != null && (threadName.contains("MDD") || threadName.contains("ptz-rcs"))) {
            return true;
        }
        for (Throwable cur = t; cur != null; cur = cur.getCause()) {
            String clsName = cur.getClass().getName();
            if ("bvrh".equals(clsName) || clsName.endsWith(".bvrh") || clsName.contains("bvrh")) {
                return true;
            }
            StackTraceElement[] trace = cur.getStackTrace();
            if (trace != null) {
                for (StackTraceElement ste : trace) {
                    String cName = ste.getClassName();
                    if ("bvra".equals(cName) || "bvru".equals(cName) || "bvrl".equals(cName) || "bvrh".equals(cName)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void ensureManifestsFast(Context context) {
        if (context == null) return;
        String pkg = context.getPackageName();
        if (pkg == null || !pkg.contains("photos")) return;

        try {
            File filesDir = context.getFilesDir();
            File targetModelsDir = new File(filesDir, MDD_MODELS_REL_PATH);
            purgeGpuModelsIfUnsupported(targetModelsDir);

            // When auto-download is bypassed/paused and no cached models exist, avoid injecting
            // synthetic manifests so stock on-demand MDD behavior stays clean until user seeds manually.
            if (!isAutoDownloadEnabled(context) && countModelsInDir(targetModelsDir) == 0) {
                if (targetModelsDir.exists()) {
                    CdnAssetDownloader.unlockOwnerDirectory(targetModelsDir);
                }
                return;
            }

            File dataDir = new File(context.getApplicationInfo().dataDir);
            File prefsDir = new File(dataDir, SHARED_PREFS_DIR_NAME);
            File groupsXml = new File(prefsDir, MDD_GROUPS_XML);
            File sharedFilesXml = new File(prefsDir, MDD_FILES_XML);
            File migrationsXml = new File(prefsDir, "gms_icing_mdd_migrations.xml");

            boolean groupsOk = isManifestConfiguredForPackage(groupsXml, pkg);
            boolean sharedFilesOk = sharedFilesXml.exists() && sharedFilesXml.length() > 1000;
            boolean migrationsOk = migrationsXml.exists() && migrationsXml.length() > 20;

            if (!groupsOk || !sharedFilesOk || !migrationsOk) {
                Logger.printInfo(() -> "PhotosModelSeeder: ensureManifestsFast: Incomplete manifests (groups=" + groupsOk +
                        ", files=" + sharedFilesOk + ", mig=" + migrationsOk + ") for " + pkg + ". Injecting immediately...");
                CdnAssetDownloader.unlockOwnerDirectory(prefsDir);
                injectManifests(prefsDir, pkg);
            }
        } catch (Throwable t) {
            Logger.printInfo(() -> "PhotosModelSeeder: ensureManifestsFast failed: " + t.getMessage());
        }
    }

    public static void enableAndEnsureSeeded(Context context) {
        isModelPatchEnabled = true;
        if (context == null) return;
        final Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;

        // 1. Install crash guard to intercept fatal MDD thread exceptions
        installMddCrashGuard();

        // 2. Fast synchronous manifest check & injection so shared prefs exist before background threads run
        ensureManifestsFast(appContext);

        // 3. Start dynamic asset download & full seeding on a low-priority background thread
        Thread worker = new Thread(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            ensureSeeded(appContext);
        }, "PhotosModelSeederInit");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    public static void ensureSeeded(Context context) {
        ensureSeededInternal(context, false);
    }

    public static void seedAllManuallyAsync(Context context) {
        if (context == null) return;
        final Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        sDownloadCancelled = false;
        Thread worker = new Thread(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            ensureSeededInternal(appContext, true);
        }, "PhotosModelManualSeed");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    private static void ensureSeededInternal(Context context, boolean forceDownload) {
        if (!isModelPatchEnabled && !forceDownload) return;
        if (context == null) return;
        String pkg = context.getPackageName();
        if (pkg == null || !pkg.contains("photos")) return;
        if (isSeeded && !forceDownload) return;

        synchronized (LOCK) {
            if (isSeeded && !forceDownload) return;

            try {
                File filesDir = context.getFilesDir();
                File dataDir = new File(context.getApplicationInfo().dataDir);
                File prefsDir = new File(dataDir, SHARED_PREFS_DIR_NAME);
                File targetModelsDir = new File(filesDir, MDD_MODELS_REL_PATH);

                // Purge any residual GPU models if this device requires CPU fallback
                purgeGpuModelsIfUnsupported(targetModelsDir);

                // Seed authentic story fonts immediately in background when font patch is included
                if (StoryFontResolver.isPatchIncluded()) {
                    StoryFontResolver.ensureFontsAsync(context);
                }

                int expected = getExpectedModelCount();
                int modelCount = countModelsInDir(targetModelsDir);
                File groupsXml = new File(prefsDir, MDD_GROUPS_XML);
                File sharedFilesXml = new File(prefsDir, MDD_FILES_XML);
                File migrationsXml = new File(prefsDir, "gms_icing_mdd_migrations.xml");

                boolean groupsOk = isManifestConfiguredForPackage(groupsXml, pkg);
                boolean sharedFilesOk = sharedFilesXml.exists() && sharedFilesXml.length() > 1000;
                boolean migrationsOk = migrationsXml.exists() && migrationsXml.length() > 20;
                boolean manifestsComplete = groupsOk && sharedFilesOk && migrationsOk;
                boolean hasZeroBytes = hasZeroByteFiles(targetModelsDir);

                if (!forceDownload && !isAutoDownloadEnabled(context)) {
                    Logger.printInfo(() -> "PhotosModelSeeder: Auto-download is disabled by user preference; skipping startup model download.");
                    if (targetModelsDir.exists() && modelCount == 0) {
                        CdnAssetDownloader.unlockOwnerDirectory(targetModelsDir);
                    }
                    return;
                }

                // Inject manifest registry immediately if any manifest is missing or incomplete
                if (!manifestsComplete) {
                    Logger.printInfo(() -> "PhotosModelSeeder: Injecting/patching complete MDD manifests into shared_prefs for " + pkg);
                    CdnAssetDownloader.unlockOwnerDirectory(prefsDir);
                    injectManifests(prefsDir, pkg);
                }

                Logger.printInfo(() -> "PhotosModelSeeder: ensureSeeded() called for " + pkg + ". Current models count=" + modelCount +
                        ", expected=" + expected + ", manifestsComplete=" + manifestsComplete +
                        " (groups=" + groupsOk + ", files=" + sharedFilesOk + ", mig=" + migrationsOk + "), hasZeroBytes=" + hasZeroBytes);

                if (expected > 0 && modelCount >= expected && manifestsComplete && !hasZeroBytes) {
                    isSeeded = true;
                    return;
                }

                sDownloadCancelled = false;
                startDynamicDownload(context, targetModelsDir, prefsDir);

            } catch (Throwable t) {
                Logger.printInfo(() -> "PhotosModelSeeder: Failed in ensureSeeded: " + t.getMessage());
            }
        }
    }

    public static void purgeGpuModelsIfUnsupported(File targetModelsDir) {
        if (!isLowTierGpuDevice()) return;
        if (targetModelsDir == null || !targetModelsDir.exists() || !targetModelsDir.isDirectory()) return;
        boolean deletedAny = false;
        for (String filename : GPU_ONLY_MODEL_FILES) {
            File f = new File(targetModelsDir, filename);
            if (f.exists()) {
                if (!deletedAny) {
                    CdnAssetDownloader.unlockDirectory(targetModelsDir);
                }
                boolean deleted = f.delete();
                Logger.printInfo(() -> "PhotosModelSeeder: Purged incompatible GPU model " + filename + " (deleted=" + deleted + ") to enforce CPU fallback");
                deletedAny = true;
            }
        }
        if (deletedAny) {
            CdnAssetDownloader.lockDirectory(targetModelsDir);
        }
    }

    public static boolean hasZeroByteFiles(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return false;
        Map<String, String> expectedFiles = parseFileToShaMapping();
        for (String filename : expectedFiles.keySet()) {
            File f = new File(dir, filename);
            if (f.exists() && f.length() <= 0) return true;
        }
        return false;
    }

    public static boolean downloadGroup(Context context, String groupName) {
        if (context == null || groupName == null) return false;
        try {
            File filesDir = context.getFilesDir();
            File targetModelsDir = new File(filesDir, MDD_MODELS_REL_PATH);
            if (!targetModelsDir.exists()) targetModelsDir.mkdirs();

            Map<String, List<ModelEntry>> groupMap = parseAllGroupsFromManifests();
            List<ModelEntry> entries = groupMap.get(groupName);
            if (entries == null || entries.isEmpty()) {
                Logger.printInfo(() -> "PhotosModelSeeder: downloadGroup(): No models found for group " + groupName);
                return false;
            }

            Map<String, String> fileToSha = parseFileToShaMapping();
            Logger.printInfo(() -> "PhotosModelSeeder: Downloading " + entries.size() + " models on-demand for group " + groupName);
            CdnAssetDownloader.unlockDirectory(targetModelsDir);

            boolean allSuccess = true;
            for (ModelEntry entry : entries) {
                File dest = new File(targetModelsDir, entry.filename);
                String sha = fileToSha.get(entry.filename);
                if (!CdnAssetDownloader.download(entry.url, dest, sha)) {
                    allSuccess = false;
                }
            }

            CdnAssetDownloader.lockDirectory(targetModelsDir);
            return allSuccess;
        } catch (Throwable t) {
            Logger.printInfo(() -> "PhotosModelSeeder: downloadGroup failed for " + groupName + ": " + t.getMessage());
            return false;
        }
    }

    private static void startDynamicDownload(Context context, File targetModelsDir, File prefsDir) {
        if (isDownloading) return;
        isDownloading = true;

        // Coordinator thread: parses manifests, then fans out to DOWNLOAD_PARALLELISM worker threads
        Thread coordinator = new Thread(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);

            Logger.printInfo(() -> "PhotosModelSeeder: Initiating parallel CDN download of ML models in background...");

            try {
                if (!targetModelsDir.exists()) targetModelsDir.mkdirs();
                if (!prefsDir.exists()) prefsDir.mkdirs();

                CdnAssetDownloader.unlockDirectory(targetModelsDir);
                CdnAssetDownloader.unlockOwnerDirectory(prefsDir);

                Map<String, String> urlToFile = parseUrlToFileMapping();
                final Map<String, String> fileToSha = parseFileToShaMapping();
                if (urlToFile.isEmpty()) {
                    Logger.printInfo(() -> "PhotosModelSeeder: Dynamic manifest parser returned empty map!");
                    return;
                }

                final List<Map.Entry<String, String>> entries = new ArrayList<>(urlToFile.entrySet());
                final int total = entries.size();
                Logger.printInfo(() -> "PhotosModelSeeder: Dynamically discovered " + total + " ML models to download (" + DOWNLOAD_PARALLELISM + " parallel threads).");

                final AtomicInteger downloaded = new AtomicInteger(0);
                final CountDownLatch latch = new CountDownLatch(total);

                ExecutorService pool = Executors.newFixedThreadPool(DOWNLOAD_PARALLELISM, r -> {
                    Thread t = new Thread(r, "PhotosModelDL");
                    t.setPriority(Thread.MIN_PRIORITY);
                    t.setDaemon(true);
                    return t;
                });

                for (Map.Entry<String, String> entry : entries) {
                    final String urlStr = entry.getKey();
                    final String filename = entry.getValue();
                    final String expectedSha = fileToSha.get(filename);
                    pool.submit(() -> {
                        try {
                            if (sDownloadCancelled) return;
                            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                            File dest = new File(targetModelsDir, filename);
                            if (CdnAssetDownloader.download(urlStr, dest, expectedSha)) {
                                downloaded.incrementAndGet();
                            } else {
                                Logger.printInfo(() -> "PhotosModelSeeder: Failed to download " + filename);
                            }
                        } finally {
                            latch.countDown();
                        }
                    });
                }

                pool.shutdown();
                latch.await(); // wait for all downloads to finish

                final int finalDownloaded = downloaded.get();
                if (!sDownloadCancelled && finalDownloaded >= total) {
                    injectManifests(prefsDir, context.getPackageName());
                    CdnAssetDownloader.lockDirectory(targetModelsDir);
                    isSeeded = true;
                    Logger.printInfo(() -> "PhotosModelSeeder: All " + finalDownloaded + " models downloaded and seeded.");
                } else if (sDownloadCancelled) {
                    Logger.printInfo(() -> "PhotosModelSeeder: Background download stopped because auto-download was disabled.");
                } else {
                    Logger.printInfo(() -> "PhotosModelSeeder: Downloaded " + finalDownloaded + " of " + total + " models.");
                }

            } catch (Throwable t) {
                Logger.printInfo(() -> "PhotosModelSeeder: Parallel download failed: " + t.getMessage());
            } finally {
                isDownloading = false;
            }
        }, "PhotosModelCoordinator");
        coordinator.setPriority(Thread.MIN_PRIORITY);
        coordinator.start();
    }

    public static class ModelEntry {
        public final String url;
        public final String filename;
        public final String sha;

        public ModelEntry(String url, String filename, String sha) {
            this.url = url;
            this.filename = filename;
            this.sha = sha;
        }

        public ModelEntry(String url, String filename) {
            this(url, filename, null);
        }
    }

    private static final Pattern MDD_SHARED_FILE_ENTRY_PATTERN =
            Pattern.compile("<string name=\"([0-9a-f]{40})\\|0\">([^<]+)</string>");
    private static final Pattern MDD_DATA_DOWNLOAD_FILE_PATTERN =
            Pattern.compile("datadownloadfile_\\d+");
    private static final Pattern MDD_GROUP_ENTRY_PATTERN =
            Pattern.compile("<string name=\"([^\"]+)\">([^<]+)</string>");
    private static final Pattern MDD_URL_PATTERN =
            Pattern.compile("https?://[^\\s\\u0000-\\u001f\"<>()]+");
    private static final Pattern MDD_SHA1_PATTERN =
            Pattern.compile("[0-9a-f]{40}");
    private static final Pattern MDD_GROUP_NAME_FALLBACK_PATTERN =
            Pattern.compile("^[\\u0000-\\u001f]*([a-zA-Z0-9_\\-]+)");
    private static final Pattern MDD_XML_STRING_ENTRY_PATTERN =
            Pattern.compile("<string\\s+name=\"([^\"]+)\">([^<]+)</string>");

    private static volatile Map<String, String> sCachedShaToFile = null;
    private static volatile Map<String, String> sCachedFileToSha = null;
    private static volatile Map<String, String> sCachedUrlToFile = null;
    private static volatile Map<String, String> sCachedFileToUrl = null;

    public static Map<String, String> parseShaToFileMapping() {
        Map<String, String> cached = sCachedShaToFile;
        if (cached != null) return cached;
        Map<String, String> shaToFile = new HashMap<>();
        String sharedFilesXml = MddManifests.MANIFESTS.get(MDD_FILES_XML);
        if (sharedFilesXml == null) return Collections.emptyMap();

        Matcher matcher = MDD_SHARED_FILE_ENTRY_PATTERN.matcher(sharedFilesXml);

        while (matcher.find()) {
            String sha = matcher.group(1);
            String base64Val = matcher.group(2).trim();
            try {
                byte[] decoded = Base64.decode(base64Val, Base64.DEFAULT);
                String decodedStr = new String(decoded, "ISO-8859-1");
                Matcher fm = MDD_DATA_DOWNLOAD_FILE_PATTERN.matcher(decodedStr);
                if (fm.find()) {
                    shaToFile.put(sha, fm.group());
                }
            } catch (Exception ignored) {}
        }
        Map<String, String> snapshot = Collections.unmodifiableMap(shaToFile);
        sCachedShaToFile = snapshot;
        return snapshot;
    }

    public static Map<String, String> parseFileToShaMapping() {
        Map<String, String> cached = sCachedFileToSha;
        if (cached != null) return cached;
        Map<String, String> fileToSha = new HashMap<>();
        Map<String, List<ModelEntry>> groupMap = parseAllGroupsFromManifests();
        for (List<ModelEntry> entries : groupMap.values()) {
            for (ModelEntry entry : entries) {
                if (entry.filename != null && entry.sha != null) {
                    fileToSha.put(entry.filename, entry.sha);
                }
            }
        }
        Map<String, String> snapshot = Collections.unmodifiableMap(fileToSha);
        sCachedFileToSha = snapshot;
        return snapshot;
    }

    public static Map<String, String> parseUrlToFileMapping() {
        Map<String, String> cached = sCachedUrlToFile;
        if (cached != null) return cached;
        Map<String, String> urlToFile = new LinkedHashMap<>();
        Map<String, List<ModelEntry>> groupMap = parseAllGroupsFromManifests();
        for (List<ModelEntry> entries : groupMap.values()) {
            for (ModelEntry entry : entries) {
                urlToFile.put(entry.url, entry.filename);
            }
        }
        Map<String, String> snapshot = Collections.unmodifiableMap(urlToFile);
        sCachedUrlToFile = snapshot;
        return snapshot;
    }

    public static Map<String, String> parseFileToUrlMapping() {
        Map<String, String> cached = sCachedFileToUrl;
        if (cached != null) return cached;
        Map<String, String> fileToUrl = new HashMap<>();
        for (Map.Entry<String, String> e : parseUrlToFileMapping().entrySet()) {
            fileToUrl.put(e.getValue(), e.getKey());
        }
        Map<String, String> snapshot = Collections.unmodifiableMap(fileToUrl);
        sCachedFileToUrl = snapshot;
        return snapshot;
    }

    public static Map<String, List<ModelEntry>> parseAllGroupsFromManifests() {
        Map<String, List<ModelEntry>> groupMap = new LinkedHashMap<>();
        Map<String, String> shaToFile = parseShaToFileMapping();
        String groupsXml = MddManifests.MANIFESTS.get(MDD_GROUPS_XML);
        if (groupsXml == null || shaToFile.isEmpty()) return groupMap;

        Matcher entryMatcher = MDD_GROUP_ENTRY_PATTERN.matcher(groupsXml);

        while (entryMatcher.find()) {
            String keyB64 = entryMatcher.group(1).trim();
            String valB64 = entryMatcher.group(2).trim();

            String groupName = "unknown";
            try {
                byte[] rawKey = Base64.decode(keyB64, Base64.DEFAULT);
                if (rawKey.length > 2 && rawKey[0] == 0x0a) {
                    int len = rawKey[1] & 0xff;
                    if (rawKey.length >= 2 + len) {
                        groupName = new String(rawKey, 2, len, "ISO-8859-1");
                    }
                }
                if ("unknown".equals(groupName)) {
                    String decKey = new String(rawKey, "ISO-8859-1");
                    Matcher m = MDD_GROUP_NAME_FALLBACK_PATTERN.matcher(decKey);
                    if (m.find()) groupName = m.group(1);
                }
            } catch (Exception ignored) {}

            if (getExcludedGroups().contains(groupName)) {
                continue;
            }

            try {
                byte[] rawVal = Base64.decode(valB64, Base64.DEFAULT);
                String decVal = new String(rawVal, "ISO-8859-1");

                Matcher um = MDD_URL_PATTERN.matcher(decVal);
                List<Integer> urlIndices = new ArrayList<>();
                List<String> urls = new ArrayList<>();
                while (um.find()) {
                    urls.add(um.group());
                    urlIndices.add(um.start());
                }

                List<ModelEntry> entries = new ArrayList<>();
                for (int i = 0; i < urls.size(); i++) {
                    String url = urls.get(i);
                    int start = urlIndices.get(i) + url.length();
                    int end = (i + 1 < urlIndices.size()) ? urlIndices.get(i + 1) : decVal.length();
                    String sub = decVal.substring(start, end);

                    Matcher sm = MDD_SHA1_PATTERN.matcher(sub);
                    if (sm.find()) {
                        String sha = sm.group();
                        String filename = shaToFile.get(sha);
                        if (filename != null) {
                            entries.add(new ModelEntry(url, filename, sha));
                        }
                    }
                }

                if (!entries.isEmpty()) {
                    groupMap.put(groupName, entries);
                }
            } catch (Exception ignored) {}
        }
        return groupMap;
    }

    private static final String STOCK_PACKAGE = "com.google.android.apps.photos";
    private static final String MORPHE_PACKAGE = "app.morphe.android.apps.photos";

    private static boolean isManifestConfiguredForPackage(File groupsXml, String targetPackageName) {
        if (groupsXml == null || !groupsXml.exists() || groupsXml.length() < 500) return false;
        try {
            String content = readFileToString(groupsXml);
            String expectedKeyPart = STOCK_PACKAGE.equals(targetPackageName)
                    ? "Eh5jb20uZ29vZ2xlLmFuZHJvaWQuYXBwcy5waG90b3M"
                    : "Eh5hcHAubW9ycGhlLmFuZHJvaWQuYXBwcy5waG90b3M";
            String unexpectedKeyPart = STOCK_PACKAGE.equals(targetPackageName)
                    ? "Eh5hcHAubW9ycGhlLmFuZHJvaWQuYXBwcy5waG90b3M"
                    : "Eh5jb20uZ29vZ2xlLmFuZHJvaWQuYXBwcy5waG90b3M";
            if (!content.contains(expectedKeyPart) || content.contains("CgR1ZG9u" + unexpectedKeyPart)) {
                return false;
            }
            // Dynamic GPU manifest freshness check:
            // If on a low-tier device, manifest must NOT contain psyduck_gpu or unblur_v2_gpu.
            // If on a high-tier device, manifest MUST contain psyduck_gpu.
            boolean isLowTier = isLowTierGpuDevice();
            boolean hasGpuGroups = content.contains("Cgtwc3lkdWNrX2dwdR") || content.contains("Cg11bmJsdXJfdjJfZ3B1");
            if (isLowTier && hasGpuGroups) {
                Logger.printInfo(() -> "PhotosModelSeeder: Low-tier device has stale manifest containing GPU groups. Re-patch required.");
                return false;
            }
            if (!isLowTier && !hasGpuGroups) {
                Logger.printInfo(() -> "PhotosModelSeeder: High-tier device has stale manifest missing GPU groups. Re-patch required.");
                return false;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void injectManifests(File destDir, String newPackageName) {
        if (!destDir.exists()) destDir.mkdirs();
        for (Map.Entry<String, String> entry : MddManifests.MANIFESTS.entrySet()) {
            String filename = entry.getKey();
            String content = entry.getValue();
            File xml = new File(destDir, filename);
            try (FileOutputStream fos = new FileOutputStream(xml)) {
                fos.write(content.getBytes("UTF-8"));
            } catch (Exception e) {
                Logger.printInfo(() -> "Failed to write manifest " + filename + ": " + e.getMessage());
            }
        }
        patchMddManifests(destDir, newPackageName);
    }

    private static void patchMddManifests(File manifestsDir, String newPackageName) {
        File[] xmlFiles = manifestsDir.listFiles();
        if (xmlFiles == null) return;

        for (File xml : xmlFiles) {
            if (!xml.getName().endsWith(".xml")) continue;
            // MDD manifest patcher must ONLY operate on MDD manifest files, NEVER phenotype or account files
            if (!MddManifests.MANIFESTS.containsKey(xml.getName())) continue;
            if (xml.getName().contains("phenotype") || xml.getName().contains("account")) continue;
            try {
                String content = readFileToString(xml);
                Matcher m = MDD_XML_STRING_ENTRY_PATTERN.matcher(content);
                if (!m.find()) {
                    continue; // Skip files without <string name="..."> entries (e.g. metadata with only ints/booleans)
                }
                m.reset();

                boolean changed = false;
                Map<String, String> deduplicated = new LinkedHashMap<>();

                while (m.find()) {
                    String rawKeyB64 = m.group(1);
                    String rawValB64 = m.group(2);

                    if (MDD_GROUPS_XML.equals(xml.getName())) {
                        try {
                            byte[] rawKey = Base64.decode(rawKeyB64, Base64.DEFAULT);
                            String dec = new String(rawKey, "ISO-8859-1");
                            boolean skip = false;
                            for (String excluded : getExcludedGroups()) {
                                if (dec.contains(excluded)) {
                                    skip = true;
                                    break;
                                }
                            }
                            if (skip) {
                                changed = true;
                                continue;
                            }
                        } catch (Exception ignored) {}
                    }

                    String patchedKeyB64 = patchProtobufBase64(rawKeyB64, newPackageName, true);
                    String patchedValB64 = patchProtobufBase64(rawValB64, newPackageName, false);

                    if (!patchedKeyB64.equals(rawKeyB64) || !patchedValB64.equals(rawValB64)) {
                        changed = true;
                    }
                    deduplicated.put(patchedKeyB64, patchedValB64);
                }

                if (changed || deduplicated.size() < countXmlEntries(content)) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("<?xml version='1.0' encoding='utf-8'?>\n<map>\n");
                    for (Map.Entry<String, String> entry : deduplicated.entrySet()) {
                        sb.append("    <string name=\"")
                          .append(entry.getKey())
                          .append("\">")
                          .append(entry.getValue())
                          .append("</string>\n");
                    }
                    sb.append("</map>\n");

                    try (FileOutputStream fos = new FileOutputStream(xml)) {
                        fos.write(sb.toString().getBytes("UTF-8"));
                    }
                    Logger.printInfo(() -> "PhotosModelSeeder: Successfully patched manifest " + xml.getName() + " for " + newPackageName + " (" + deduplicated.size() + " entries)");
                }
            } catch (Exception e) {
                Logger.printInfo(() -> "PhotosModelSeeder: Failed to patch manifest " + xml.getName() + ": " + e.getMessage());
            }
        }
    }

    private static String patchProtobufBase64(String b64, String targetPackageName, boolean isKey) {
        if (b64 == null || b64.isEmpty()) return b64;
        try {
            byte[] decoded = Base64.decode(b64, Base64.DEFAULT);
            String decodedStr = new String(decoded, "ISO-8859-1");
            boolean modified = false;

            if (STOCK_PACKAGE.equals(targetPackageName)) {
                if (decodedStr.contains(MORPHE_PACKAGE)) {
                    decodedStr = decodedStr.replace(MORPHE_PACKAGE, STOCK_PACKAGE);
                    modified = true;
                }
            } else if (MORPHE_PACKAGE.equals(targetPackageName)) {
                if (decodedStr.contains(STOCK_PACKAGE)) {
                    decodedStr = decodedStr.replace(STOCK_PACKAGE, MORPHE_PACKAGE);
                    modified = true;
                }
            } else {
                if (targetPackageName.length() == STOCK_PACKAGE.length()) {
                    if (decodedStr.contains(MORPHE_PACKAGE)) {
                        decodedStr = decodedStr.replace(MORPHE_PACKAGE, targetPackageName);
                        modified = true;
                    }
                    if (decodedStr.contains(STOCK_PACKAGE)) {
                        decodedStr = decodedStr.replace(STOCK_PACKAGE, targetPackageName);
                        modified = true;
                    }
                }
            }

            if (modified) {
                int flags = Base64.NO_WRAP;
                if (isKey || !b64.endsWith("=")) {
                    flags |= Base64.NO_PADDING;
                }
                return Base64.encodeToString(decodedStr.getBytes("ISO-8859-1"), flags);
            }
        } catch (Throwable ignored) {}
        return b64;
    }

    private static int countXmlEntries(String content) {
        if (content == null) return 0;
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("<string ", idx)) != -1) {
            count++;
            idx += 8;
        }
        return count;
    }

    private static String readFileToString(File file) throws IOException {
        int initialCap = (int) Math.max(256L, Math.min(file.length(), 1024L * 1024L));
        try (FileInputStream fis = new FileInputStream(file);
             java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream(initialCap)) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = fis.read(buf)) != -1) {
                baos.write(buf, 0, read);
            }
            return new String(baos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private static void showToast(Context context, String msg) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast.makeText(context.getApplicationContext(), msg, Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {}
        });
    }

    private static int countModelsInDir(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return 0;
        Map<String, String> expectedFiles = parseFileToShaMapping();
        int count = 0;
        for (String filename : expectedFiles.keySet()) {
            File f = new File(dir, filename);
            if (f.exists() && f.length() > 0) {
                count++;
            }
        }
        return count;
    }

    public static class ModelHealthReport {
        public final int totalExpected;
        public int healthyCount = 0;
        public int corruptedCount = 0;
        public int missingCount = 0;
        public final List<String> corruptedFiles = new ArrayList<>();
        public final List<String> missingFiles = new ArrayList<>();

        public ModelHealthReport(int totalExpected) {
            this.totalExpected = totalExpected;
        }

        public boolean isAllHealthy() {
            return healthyCount == totalExpected && corruptedCount == 0 && missingCount == 0 && totalExpected > 0;
        }
    }

    public static ModelHealthReport evaluateHealth(Context context) {
        if (context == null) return new ModelHealthReport(0);
        File filesDir = context.getFilesDir();
        File targetModelsDir = new File(filesDir, MDD_MODELS_REL_PATH);
        Map<String, String> fileToSha = parseFileToShaMapping();
        int expected = fileToSha.size();
        ModelHealthReport report = new ModelHealthReport(expected);

        for (Map.Entry<String, String> entry : fileToSha.entrySet()) {
            String filename = entry.getKey();
            String expectedSha = entry.getValue();
            File f = new File(targetModelsDir, filename);
            if (!f.exists()) {
                report.missingCount++;
                report.missingFiles.add(filename);
            } else if (f.length() <= 0) {
                report.corruptedCount++;
                report.corruptedFiles.add(filename);
            } else {
                String actualSha = CdnAssetDownloader.calculateSha1(f);
                if (expectedSha != null && expectedSha.equalsIgnoreCase(actualSha)) {
                    report.healthyCount++;
                } else {
                    report.corruptedCount++;
                    report.corruptedFiles.add(filename);
                }
            }
        }
        return report;
    }

    public interface HealthRepairCallback {
        void onProgress(String status, int current, int total);
        void onComplete(ModelHealthReport finalReport);
    }

    public static void repairAllModelsAsync(Context context, HealthRepairCallback callback) {
        if (context == null) return;
        final Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;

        new Thread(() -> {
            try {
                File filesDir = appContext.getFilesDir();
                File targetModelsDir = new File(filesDir, MDD_MODELS_REL_PATH);
                File dataDir = new File(appContext.getApplicationInfo().dataDir);
                File prefsDir = new File(dataDir, SHARED_PREFS_DIR_NAME);
                if (!targetModelsDir.exists()) targetModelsDir.mkdirs();

                CdnAssetDownloader.unlockDirectory(targetModelsDir);
                CdnAssetDownloader.unlockOwnerDirectory(prefsDir);

                Map<String, String> fileToSha = parseFileToShaMapping();
                Map<String, String> fileToUrl = parseFileToUrlMapping();

                int total = fileToSha.size();
                int current = 0;
                List<String> needRepair = new ArrayList<>();

                for (Map.Entry<String, String> e : fileToSha.entrySet()) {
                    current++;
                    String fname = e.getKey();
                    String expectedSha = e.getValue();
                    if (callback != null) {
                        final int c = current;
                        callback.onProgress("Verifying integrity (" + c + "/" + total + ")...", c, total);
                    }
                    File f = new File(targetModelsDir, fname);
                    if (!f.exists() || f.length() <= 0) {
                        if (f.exists()) f.delete();
                        needRepair.add(fname);
                    } else {
                        String actualSha = CdnAssetDownloader.calculateSha1(f);
                        if (!expectedSha.equalsIgnoreCase(actualSha)) {
                            f.delete();
                            needRepair.add(fname);
                        }
                    }
                }

                if (!needRepair.isEmpty()) {
                    int dlTotal = needRepair.size();
                    int dlIdx = 0;
                    for (String fname : needRepair) {
                        dlIdx++;
                        String url = fileToUrl.get(fname);
                        String sha = fileToSha.get(fname);
                        if (callback != null) {
                            final int idx = dlIdx;
                            callback.onProgress("Repairing model (" + idx + "/" + dlTotal + ")...", idx, dlTotal);
                        }
                        if (url != null) {
                            File dest = new File(targetModelsDir, fname);
                            CdnAssetDownloader.download(url, dest, sha);
                        }
                    }
                }

                injectManifests(prefsDir, appContext.getPackageName());
                CdnAssetDownloader.lockDirectory(targetModelsDir);
                isSeeded = true;

                ModelHealthReport finalReport = evaluateHealth(appContext);
                if (callback != null) {
                    callback.onComplete(finalReport);
                }
            } catch (Throwable t) {
                Logger.printException(() -> "PhotosModelSeeder: repairAllModels failed", t);
                if (callback != null) {
                    callback.onComplete(evaluateHealth(appContext));
                }
            }
        }, "PhotosModelRepair").start();
    }

    public static void showModelManagerDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        float density = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        int warningColor = theme.isDark ? 0xFFFFB74D : 0xFFB45309;

        Dialog dialog = isLarge
                ? new Dialog(activity)
                : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        Window win = dialog.getWindow();
        if (win != null && !isLarge) {
            MorpheUiPrimitives.applyWindowChrome(win, theme);
        }

        int sidePad = (int) (16 * density);
        int topBasePad = (int) (8 * density);
        int bottomBasePad = (int) (16 * density);
        int fallbackStatusPx = MorpheUiPrimitives.resolveFallbackStatusBarHeight(activity, density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (isLarge) {
            root.setBackground(MorpheUiPrimitives.outlinedDrawable(
                    theme.surface, theme.cardBorder, (int) Math.max(1, density), 28 * density));
            MorpheUiPrimitives.clipToRoundedRect(root, 28 * density);
        } else {
            root.setBackgroundColor(theme.surface);
        }

        // Top Header Bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(sidePad, isLarge ? (int) (12 * density) : (fallbackStatusPx + topBasePad), sidePad, (int) (8 * density));

        if (!isLarge) {
            Drawable backDrawable = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (backDrawable == null) {
                backDrawable = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            }
            View btnBack = MorpheUiPrimitives.createHeaderIconButton(
                    activity, backDrawable, density, theme, "Navigate back", dialog::dismiss);
            ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins((int) (-8 * density), 0, (int) (4 * density), 0);
            topBar.addView(btnBack);
        } else {
            FrameLayout iconBox = new FrameLayout(activity);
            int ibSize = (int) (36 * density);
            LinearLayout.LayoutParams ibLp = new LinearLayout.LayoutParams(ibSize, ibSize);
            ibLp.rightMargin = (int) (10 * density);
            iconBox.setLayoutParams(ibLp);
            iconBox.setBackground(MorpheUiPrimitives.roundedDrawable(theme.primaryContainer, 10 * density));
            ImageView ivLead = new ImageView(activity);
            ivLead.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_DOWNLOAD, theme.onPrimaryContainer));
            iconBox.addView(ivLead, new FrameLayout.LayoutParams((int) (20 * density), (int) (20 * density), Gravity.CENTER));
            topBar.addView(iconBox);
        }

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("On-Device AI Models");
        tvTitle.setTextSize(19f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextColor(theme.textPrimary);
        titleCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText("Cryptographic Health & Integrity Manager");
        tvSub.setTextSize(12.5f);
        tvSub.setTextColor(theme.textSecondary);
        titleCol.addView(tvSub);
        topBar.addView(titleCol);

        if (isLarge) {
            View btnClose = MorpheUiPrimitives.createHeaderIconButton(
                    activity,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary),
                    density, theme, "Close", dialog::dismiss);
            topBar.addView(btnClose);
        }
        root.addView(topBar);

        View topDiv = new View(activity);
        topDiv.setBackgroundColor(theme.outline);
        topDiv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1, density)));
        root.addView(topDiv);

        // Main Body
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(sidePad, (int) (14 * density), sidePad, bottomBasePad);
        body.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Summary & Health Card
        LinearLayout sumCard = new LinearLayout(activity);
        sumCard.setOrientation(LinearLayout.VERTICAL);
        sumCard.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.headerCardBg, theme.cardBorder, (int) Math.max(1, density), 18 * density));
        int cPad = (int) (16 * density);
        sumCard.setPadding(cPad, cPad, cPad, cPad);

        File modelsDir = new File(activity.getFilesDir(), MDD_MODELS_REL_PATH);
        int expectedTotal = getExpectedModelCount();

        TextView tvStatus = new TextView(activity);
        tvStatus.setTextSize(15f);
        tvStatus.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        sumCard.addView(tvStatus);

        TextView tvHealthDetail = new TextView(activity);
        tvHealthDetail.setTextSize(12.5f);
        tvHealthDetail.setTextColor(theme.textSecondary);
        tvHealthDetail.setPadding(0, (int) (4 * density), 0, (int) (12 * density));
        sumCard.addView(tvHealthDetail);

        // Auto-download toggle row (keeps Morphe Settings clean while giving full storage control)
        LinearLayout autoDlRow = new LinearLayout(activity);
        autoDlRow.setOrientation(LinearLayout.HORIZONTAL);
        autoDlRow.setGravity(Gravity.CENTER_VERTICAL);
        autoDlRow.setMinimumHeight((int) (52 * density));
        autoDlRow.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.card, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        autoDlRow.setPadding((int) (12 * density), (int) (10 * density), (int) (12 * density), (int) (10 * density));
        LinearLayout.LayoutParams adLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        adLp.bottomMargin = (int) (12 * density);
        autoDlRow.setLayoutParams(adLp);

        LinearLayout adTextCol = new LinearLayout(activity);
        adTextCol.setOrientation(LinearLayout.VERTICAL);
        adTextCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvAutoTitle = new TextView(activity);
        tvAutoTitle.setText("Auto-download AI models");
        tvAutoTitle.setTextSize(13.5f);
        tvAutoTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvAutoTitle.setTextColor(theme.textPrimary);
        adTextCol.addView(tvAutoTitle);

        TextView tvAutoSub = new TextView(activity);
        tvAutoSub.setTextSize(11.5f);
        tvAutoSub.setTextColor(theme.textSecondary);
        adTextCol.addView(tvAutoSub);
        autoDlRow.addView(adTextCol);

        Switch swAutoDownload = new Switch(activity);
        boolean initialAutoDl = isAutoDownloadEnabled(activity);
        swAutoDownload.setChecked(initialAutoDl);
        tvAutoSub.setText(initialAutoDl
                ? "ON — Seeds missing editing models automatically"
                : "OFF — Paused to save device storage");
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.leftMargin = (int) (8 * density);
        swAutoDownload.setLayoutParams(swLp);
        autoDlRow.addView(swAutoDownload);
        autoDlRow.setClickable(true);
        autoDlRow.setFocusable(true);
        autoDlRow.setOnClickListener(v -> swAutoDownload.setChecked(!swAutoDownload.isChecked()));
        sumCard.addView(autoDlRow);

        // Action Buttons Row: Health Check & Repair + Delete Cached Models
        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView btnHealthCheck = new TextView(activity);
        btnHealthCheck.setText("Check & Repair");
        btnHealthCheck.setTextSize(13f);
        btnHealthCheck.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btnHealthCheck.setTextColor(theme.onPrimary);
        btnHealthCheck.setGravity(Gravity.CENTER);
        btnHealthCheck.setMinimumHeight((int) (44 * density));
        btnHealthCheck.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.primary, 0x22FFFFFF, theme.primary, 0, 12 * density));
        btnHealthCheck.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));
        btnHealthCheck.setClickable(true);
        btnHealthCheck.setFocusable(true);
        LinearLayout.LayoutParams bhLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bhLp.rightMargin = (int) (8 * density);
        btnHealthCheck.setLayoutParams(bhLp);
        actionRow.addView(btnHealthCheck);

        TextView btnDeleteCached = new TextView(activity);
        btnDeleteCached.setText("Delete Cached");
        btnDeleteCached.setTextSize(13f);
        btnDeleteCached.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btnDeleteCached.setTextColor(MorpheUiPrimitives.dangerFg(theme));
        btnDeleteCached.setGravity(Gravity.CENTER);
        btnDeleteCached.setMinimumHeight((int) (44 * density));
        btnDeleteCached.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                MorpheUiPrimitives.dangerBg(theme), 0x22FFFFFF, MorpheUiPrimitives.dangerFg(theme),
                (int) Math.max(1, density), 12 * density));
        btnDeleteCached.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));
        btnDeleteCached.setClickable(true);
        btnDeleteCached.setFocusable(true);
        actionRow.addView(btnDeleteCached);
        sumCard.addView(actionRow);

        body.addView(sumCard);

        final boolean[] ignoreSwitchCallback = new boolean[]{false};
        final Runnable[] refreshSummary = new Runnable[1];
        refreshSummary[0] = () -> {
            int curCount = countModelsInDir(modelsDir);
            boolean curHasZero = hasZeroByteFiles(modelsDir);
            long cachedBytes = getCachedModelsSizeBytes(activity);
            boolean autoDl = isAutoDownloadEnabled(activity);

            if (curCount >= expectedTotal && expectedTotal > 0 && !curHasZero) {
                tvStatus.setText(curCount + " / " + expectedTotal + " Models Installed (Healthy)");
                tvStatus.setTextColor(MorpheUiPrimitives.successFg(theme));
            } else if (curHasZero) {
                tvStatus.setText("Corrupted or truncated models detected");
                tvStatus.setTextColor(MorpheUiPrimitives.dangerFg(theme));
            } else if (!autoDl && curCount == 0) {
                tvStatus.setText("0 / " + expectedTotal + " Models Cached (Paused)");
                tvStatus.setTextColor(theme.textSecondary);
            } else {
                tvStatus.setText(curCount + " / " + expectedTotal + " Models Cached (Incomplete)");
                tvStatus.setTextColor(warningColor);
            }

            tvHealthDetail.setText((cachedBytes > 0L
                    ? formatStorageBytes(cachedBytes) + " cached on device • "
                    : "No cached model files • ") + "SHA-1 verified against MDD manifests.");

            tvAutoSub.setText(autoDl
                    ? "ON — Seeds missing editing models automatically"
                    : "OFF — Paused to save device storage");

            boolean hasFilesToDelete = cachedBytes > 0L;
            btnDeleteCached.setEnabled(hasFilesToDelete);
            btnDeleteCached.setAlpha(hasFilesToDelete ? 1.0f : 0.45f);
        };
        refreshSummary[0].run();

        swAutoDownload.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (ignoreSwitchCallback[0]) return;
            setAutoDownloadEnabled(activity, isChecked);
            refreshSummary[0].run();
            Toast.makeText(activity, isChecked
                    ? "Auto-download AI models enabled"
                    : "Auto-download paused — cached storage stays capped", Toast.LENGTH_SHORT).show();
        });

        // Scrollable Groups List
        ScrollView sv = new ScrollView(activity);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        svLp.topMargin = (int) (12 * density);
        svLp.bottomMargin = (int) (12 * density);
        sv.setLayoutParams(svLp);

        LinearLayout listLayout = new LinearLayout(activity);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        sv.addView(listLayout);
        body.addView(sv);

        // Method to populate group rows
        Map<String, List<ModelEntry>> allGroups = parseAllGroupsFromManifests();
        Map<String, String> fileToSha = parseFileToShaMapping();

        final Runnable[] refreshGroups = new Runnable[1];
        refreshGroups[0] = () -> {
            listLayout.removeAllViews();
            for (Map.Entry<String, List<ModelEntry>> entry : allGroups.entrySet()) {
                String groupName = entry.getKey();
                List<ModelEntry> entries = entry.getValue();

                int healthyCount = 0;
                int corruptedCount = 0;

                for (ModelEntry me : entries) {
                    File f = new File(modelsDir, me.filename);
                    if (!f.exists()) {
                        // missing
                    } else if (f.length() <= 0) {
                        corruptedCount++;
                    } else {
                        String expSha = fileToSha.get(me.filename);
                        String actSha = CdnAssetDownloader.calculateSha1(f);
                        if (expSha != null && expSha.equalsIgnoreCase(actSha)) {
                            healthyCount++;
                        } else {
                            corruptedCount++;
                        }
                    }
                }

                LinearLayout gRow = new LinearLayout(activity);
                gRow.setOrientation(LinearLayout.HORIZONTAL);
                gRow.setGravity(Gravity.CENTER_VERTICAL);
                gRow.setMinimumHeight((int) (60 * density));
                gRow.setBackground(MorpheUiPrimitives.outlinedDrawable(
                        theme.surfaceContainer, theme.cardBorder, (int) Math.max(1, density), 14 * density));
                gRow.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = (int) (8 * density);
                gRow.setLayoutParams(rLp);

                LinearLayout tCol = new LinearLayout(activity);
                tCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                tcLp.rightMargin = (int) (10 * density);
                tCol.setLayoutParams(tcLp);

                TextView gTitle = new TextView(activity);
                gTitle.setText(formatGroupName(groupName));
                gTitle.setTextSize(14f);
                gTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                gTitle.setTextColor(theme.textPrimary);
                tCol.addView(gTitle);

                TextView gSub = new TextView(activity);
                if (corruptedCount > 0) {
                    gSub.setText(corruptedCount + " corrupted file" + (corruptedCount > 1 ? "s" : "") + " (" + healthyCount + "/" + entries.size() + " verified)");
                    gSub.setTextColor(MorpheUiPrimitives.dangerFg(theme));
                } else {
                    gSub.setText(healthyCount + " of " + entries.size() + " files verified healthy");
                    gSub.setTextColor(theme.textSecondary);
                }
                gSub.setTextSize(12f);
                tCol.addView(gSub);
                gRow.addView(tCol);

                TextView badge = new TextView(activity);
                badge.setTextSize(12f);
                badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                badge.setGravity(Gravity.CENTER);
                badge.setMinimumHeight((int) (36 * density));
                badge.setPadding((int) (12 * density), (int) (6 * density), (int) (12 * density), (int) (6 * density));

                if (corruptedCount > 0) {
                    badge.setText("Repair");
                    badge.setTextColor(MorpheUiPrimitives.dangerFg(theme));
                    badge.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                            MorpheUiPrimitives.dangerBg(theme), 0x22FFFFFF, MorpheUiPrimitives.dangerFg(theme),
                            (int) Math.max(1, density), 10 * density));
                    badge.setClickable(true);
                    badge.setFocusable(true);
                    badge.setOnClickListener(v -> {
                        badge.setText("Repairing...");
                        badge.setClickable(false);
                        new Thread(() -> {
                            boolean success = downloadGroup(activity, groupName);
                            activity.runOnUiThread(() -> {
                                if (success) {
                                    Toast.makeText(activity, "Repaired group: " + formatGroupName(groupName), Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(activity, "Failed to repair some models for " + formatGroupName(groupName), Toast.LENGTH_SHORT).show();
                                }
                                refreshSummary[0].run();
                                refreshGroups[0].run();
                            });
                        }).start();
                    });
                } else if (healthyCount >= entries.size() && !entries.isEmpty()) {
                    badge.setText("Healthy");
                    badge.setTextColor(MorpheUiPrimitives.successFg(theme));
                    badge.setBackground(MorpheUiPrimitives.outlinedDrawable(
                            MorpheUiPrimitives.successBg(theme), MorpheUiPrimitives.successFg(theme),
                            (int) Math.max(1, density), 10 * density));
                } else {
                    badge.setText("Download");
                    badge.setTextColor(theme.onPrimary);
                    badge.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                            theme.primary, 0x22FFFFFF, theme.primary, 0, 10 * density));
                    badge.setClickable(true);
                    badge.setFocusable(true);
                    badge.setOnClickListener(v -> {
                        badge.setText("Downloading...");
                        badge.setClickable(false);
                        new Thread(() -> {
                            boolean success = downloadGroup(activity, groupName);
                            activity.runOnUiThread(() -> {
                                if (success) {
                                    Toast.makeText(activity, "Installed group: " + formatGroupName(groupName), Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(activity, "Failed to download some models for " + formatGroupName(groupName), Toast.LENGTH_SHORT).show();
                                }
                                refreshSummary[0].run();
                                refreshGroups[0].run();
                            });
                        }).start();
                    });
                }
                gRow.addView(badge);

                listLayout.addView(gRow);
            }
        };

        refreshGroups[0].run();

        // Wire Health Check & Repair Action
        btnHealthCheck.setOnClickListener(v -> {
            btnHealthCheck.setEnabled(false);
            btnHealthCheck.setText("Verifying integrity...");

            repairAllModelsAsync(activity, new HealthRepairCallback() {
                @Override
                public void onProgress(String status, int current, int total) {
                    activity.runOnUiThread(() -> btnHealthCheck.setText(status));
                }

                @Override
                public void onComplete(ModelHealthReport finalReport) {
                    activity.runOnUiThread(() -> {
                        btnHealthCheck.setEnabled(true);
                        btnHealthCheck.setText("Integrity Verified");
                        refreshSummary[0].run();
                        if (finalReport != null && finalReport.isAllHealthy()) {
                            Toast.makeText(activity, "All on-device AI models passed integrity check", Toast.LENGTH_LONG).show();
                        }
                        refreshGroups[0].run();
                    });
                }
            });
        });

        btnDeleteCached.setOnClickListener(v -> {
            long bytesToFree = getCachedModelsSizeBytes(activity);
            String sizeLabel = formatStorageBytes(bytesToFree);
            PhenotypeFlagManager.createM3MessageDialog(
                    activity,
                    "Delete Cached AI Models?",
                    "This deletes all cached on-device editing models (" + sizeLabel + ") and pauses automatic downloads.\n\n" +
                            "• Library browsing, backup, and exports work normally.\n" +
                            "• Editing tools (Magic Eraser, Unblur, Relight) can re-download models on demand anytime.",
                    "Delete Models",
                    () -> {
                        btnDeleteCached.setEnabled(false);
                        btnDeleteCached.setText("Deleting...");
                        new Thread(() -> {
                            long freed = deleteCachedModels(activity);
                            activity.runOnUiThread(() -> {
                                ignoreSwitchCallback[0] = true;
                                swAutoDownload.setChecked(false);
                                ignoreSwitchCallback[0] = false;
                                btnDeleteCached.setText("Delete Cached");
                                refreshSummary[0].run();
                                refreshGroups[0].run();
                                Toast.makeText(activity,
                                        "Freed " + formatStorageBytes(freed) + " of cached AI models",
                                        Toast.LENGTH_LONG).show();
                            });
                        }, "PhotosModelDelete").start();
                    },
                    true
            ).show();
        });

        // Primary Footer CTA
        TextView btnDownloadAll = new TextView(activity);
        btnDownloadAll.setText("Verify & Seed All Models");
        btnDownloadAll.setTextSize(14f);
        btnDownloadAll.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btnDownloadAll.setTextColor(theme.onPrimary);
        btnDownloadAll.setGravity(Gravity.CENTER);
        btnDownloadAll.setMinimumHeight((int) (46 * density));
        btnDownloadAll.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.primary, 0x22FFFFFF, theme.primary, 0, 14 * density));
        btnDownloadAll.setPadding((int) (16 * density), (int) (12 * density), (int) (16 * density), (int) (12 * density));
        btnDownloadAll.setClickable(true);
        btnDownloadAll.setFocusable(true);
        btnDownloadAll.setOnClickListener(v -> {
            btnDownloadAll.setText("Healing models in background...");
            btnDownloadAll.setEnabled(false);
            seedAllManuallyAsync(activity);
            Toast.makeText(activity, "Started background verification and download for all AI models", Toast.LENGTH_LONG).show();
            dialog.dismiss();
        });
        body.addView(btnDownloadAll);
        root.addView(body);

        if (!isLarge) {
            MorpheUiPrimitives.applyEdgeToEdgeInsets(
                    root, topBar, body, sidePad, topBasePad, bottomBasePad, fallbackStatusPx);
        }

        dialog.setContentView(root);
        dialog.show();

        if (isLarge) {
            PhenotypeFlagManager.applyAdaptiveDialogBounds(dialog, activity);
        } else if (win != null) {
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setGravity(Gravity.CENTER);
        }
    }

    private static String formatGroupName(String raw) {
        if (raw == null) return "AI Model Pack";
        String lower = raw.toLowerCase(Locale.ROOT);
        if (lower.contains("magic") || lower.contains("eraser") || lower.contains("inpaint") || lower.contains("buttercup") || lower.contains("udon")) return "Magic Eraser & Camouflage";
        if (lower.contains("portrait") || lower.contains("face") || lower.contains("relight") || lower.contains("segmenter")) return "Portrait Relight & Blur";
        if (lower.contains("sky") || lower.contains("color_pop")) return "Sky Suggestions & Color Pop";
        if (lower.contains("cinematic") || lower.contains("depth") || lower.contains("3d")) return "Cinematic 3D Depth";
        if (lower.contains("unblur") || lower.contains("mochi") || lower.contains("psyduck")) return "Photo Unblur & Fix";
        if (lower.contains("cubelut") || lower.contains("grainy") || lower.contains("light_leak") || lower.contains("tonefix")) return "Real Film & Texture Looks";
        if (lower.contains("template") || lower.contains("collage")) return "Collage & Layout Engine";
        return raw.replace("_", " ");
    }
}
