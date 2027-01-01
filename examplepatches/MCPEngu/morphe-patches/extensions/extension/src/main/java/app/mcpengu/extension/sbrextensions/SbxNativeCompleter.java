package app.mcpengu.extension.sbrextensions;

import android.content.Context;
import android.os.SystemClock;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.json.JSONObject;

/**
 * Completes installs that the browser's native webstorePrivate download started.
 *
 * Samsung Internet's native webstore flow downloads the CRX3 into its internal
 * "Webstore Downloads" directory but its own install step is amputated: the Chromium
 * crx_file library is stripped from libterrace.so and the CrxInstaller reads
 * manifest.json directly from the .crx file path, so completeInstall always fails with
 * "Not Supported:IDS_EXTENSION_MANIFEST_INVALID" after a fully successful download.
 * This class picks up the downloaded archive, validates it, and finishes the install
 * through the working path ({@link SbxInstaller#register} → {@link SbxManager#install}
 * → launchInstallCrx), so "native install routing" actually installs.
 *
 * Started once per process from {@link SbxWebStore#armStoreButton} when native routing
 * is on; the observer lives for the process lifetime.
 */
final class SbxNativeCompleter {
    private static final String OBSERVED_SUBDIR = "app_sbrowser/Webstore Downloads";
    /** How long to wait after stability so the browser's own (failing) install step is over. */
    private static final long HANDLE_TIMEOUT_MILLIS = 20000;
    /** Files handled or seen dead end at least once; never retried. */
    private static final java.util.Set<String> DONE =
            java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    private static final long MAX_CAPTURE_BYTES = 128L * 1024 * 1024;
    private static final Object POLL_LOCK = new Object();
    private static volatile long fastPollUntilMs = 0L;
    private static volatile boolean appForeground = true;
    private static final java.util.concurrent.atomic.AtomicInteger RESUMED_COUNT =
            new java.util.concurrent.atomic.AtomicInteger(0);

    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sbx-native-completer");
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });

    private SbxNativeCompleter() {
    }

    /**
     * Starts watching the native download directory. Safe to call repeatedly.
     *
     * Polls rather than a FileObserver: the browser can delete and recreate the
     * download directory between installs, which silently orphans an inotify watch
     * on the old inode (observed on device — a watching observer fired on the first
     * install and never again after a browser restart recreated the path).
     */
    /** Extends fast 1s polling for 120s when the user visits the Chrome Web Store. */
    static void notifyStoreActivity() {
        fastPollUntilMs = SystemClock.uptimeMillis() + 120_000L;
        synchronized (POLL_LOCK) {
            POLL_LOCK.notifyAll();
        }
    }

    static void startOnce(Context appContext) {
        if (!STARTED.compareAndSet(false, true)) return;
        try {
            registerLifecycleCallbacks(appContext);
            File dir = new File(appContext.getApplicationInfo().dataDir, OBSERVED_SUBDIR);
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            fastPollUntilMs = Math.max(fastPollUntilMs, SystemClock.uptimeMillis() + 30_000L);
            WORKER.execute(() -> {
                while (true) {
                    try {
                        File[] files = dir.isDirectory() ? dir.listFiles() : null;
                        if (files != null) {
                            for (File f : files) {
                                String n = f.getName();
                                if (isSafeCrxName(n) && !DONE.contains(n)) {
                                    try {
                                        handle(appContext, n);
                                    } catch (Throwable t) {
                                        SbxManager.log("webstore: completer error for "
                                                + n + ": " + t);
                                    }
                                }
                            }
                        }
                    } catch (Throwable t) {
                        SbxManager.log("webstore: completer scan failed: " + t);
                    }
                    try {
                        synchronized (POLL_LOCK) {
                            if (!appForeground && SystemClock.uptimeMillis() >= fastPollUntilMs) {
                                POLL_LOCK.wait();
                            } else {
                                long sleepMs = SystemClock.uptimeMillis() < fastPollUntilMs ? 1000L : 5000L;
                                POLL_LOCK.wait(sleepMs);
                            }
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });
            SbxManager.log("webstore: native completer watching " + dir);
        } catch (Throwable t) {
            SbxManager.log("webstore: completer start failed: " + t);
            STARTED.set(false);
        }
    }

    private static void registerLifecycleCallbacks(Context appContext) {
        if (!(appContext instanceof android.app.Application)) return;
        ((android.app.Application) appContext).registerActivityLifecycleCallbacks(
                new android.app.Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) { }
                    @Override public void onActivityStarted(android.app.Activity a) { }
                    @Override public void onActivityResumed(android.app.Activity a) {
                        RESUMED_COUNT.incrementAndGet();
                        appForeground = true;
                        synchronized (POLL_LOCK) {
                            POLL_LOCK.notifyAll();
                        }
                    }
                    @Override public void onActivityPaused(android.app.Activity a) {
                        if (RESUMED_COUNT.decrementAndGet() <= 0) {
                            RESUMED_COUNT.set(0);
                            appForeground = false;
                        }
                    }
                    @Override public void onActivityStopped(android.app.Activity a) { }
                    @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) { }
                    @Override public void onActivityDestroyed(android.app.Activity a) { }
                });
    }

    private static boolean isSafeCrxName(String name) {
        return name != null && name.endsWith(".crx") && !name.contains("/")
                && !name.contains("\\") && !name.contains("..") && name.indexOf('\0') < 0;
    }

    /** Blocking; runs on the single worker thread. */
    private static void handle(Context appContext, String name) {
        File dir = new File(appContext.getApplicationInfo().dataDir, OBSERVED_SUBDIR);
        File crx = new File(dir, name);
        if (!isSafeCrxName(name)) return;
        long deadline = System.currentTimeMillis() + HANDLE_TIMEOUT_MILLIS;
        // The staged file's whole lifetime can be ~2s on a fast connection: Chromium
        // writes the download into its final name, the amputated install step fails,
        // and the file is deleted. Waiting for a stability window loses the race
        // (observed on device). Instead: as soon as the CRX3 header is readable, copy
        // the bytes out incrementally, re-copying while the source grows, and stop when
        // the source vanishes (deleted) or stops growing.
        File target = tmpFile(appContext, name);
        File captured = null;
        long capturedBytes = 0L;
        boolean grew = true;
        while (System.currentTimeMillis() < deadline) {
            long size = crx.length();
            if (size <= 0) {
                if (captured != null) break;           // source deleted — we have our copy
                // 0 bytes = the filename reservation phase; keep waiting for bytes.
            } else {
                if (captured == null || capturedBytes < size) {
                    try {
                        if (size < capturedBytes) {
                            capturedBytes = 0L;
                        }
                        capturedBytes = appendFile(crx, target, capturedBytes);
                        captured = target;
                    } catch (Throwable t) {
                        // The browser may hold the file briefly; retry on the next tick.
                    }
                } else if (capturedBytes == size) {
                    if (!grew) break;                  // stable for a full tick: done
                    grew = false;
                } else {
                    grew = true;
                }
            }
            try {
                TimeUnit.MILLISECONDS.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        if (captured == null || !captured.isFile() || captured.length() == 0) {
            SbxManager.log("webstore: staged download vanished before capture: " + name);
            return;
        }
        DONE.add(name);
        byte[] spki;
        try {
            spki = CrxBuilder.verifyCrx3PublicKey(captured);
        } catch (Throwable t) {
            spki = null;
        }
        if (spki == null) {
            // Not a valid signed CRX3 (truncated, corrupted, or non-extension download) — leave it.
            SbxManager.log("webstore: staged file is not a valid CRX3: " + name);
            captured.delete();
            return;
        }
        String id = CrxBuilder.idForPublicKey(spki);
        if (id == null || id.length() != 32) {
            SbxManager.log("webstore: staged file has no usable id: " + name);
            captured.delete();
            return;
        }
        JSONObject entry = null;
        try {
            entry = SbxStore.entry(appContext, id);
        } catch (Throwable ignored) {
        }
        if (entry != null) {
            // Installed already — but the native flow may be delivering an UPDATE. Compare
            // versions like updateFromWebStore does; skip only when equal.
            String oldVersion = entry.optString("version", "");
            String newVersion = "";
            try {
                org.json.JSONObject m = CrxBuilder.manifest(captured);
                if (m != null) newVersion = m.optString("version", "");
            } catch (Throwable ignored) {
            }
            if (newVersion.isEmpty() || newVersion.equals(oldVersion)) {
                SbxManager.log("webstore: staged download already installed, skipped: "
                        + id.substring(0, 5));
                captured.delete();
                return;
            }
            SbxManager.log("webstore: staged download is an update " + oldVersion + " -> "
                    + newVersion + " for " + id.substring(0, 5));
        }
        final boolean isUpdate = entry != null;
        // The master archive must live somewhere stable the install can read; the store's
        // crx slot is where the rest of the code expects it (details page, updates).
        File crxSlot = SbxStore.crxFile(appContext, id);
        try {
            if (!captured.renameTo(crxSlot)) {
                copyFile(captured, crxSlot);
                captured.delete();
            }
            SbxManager.log("webstore: completing native download for " + id.substring(0, 5)
                    + " (" + crxSlot.length() + " bytes)");
            SbxInstaller.register(appContext, id, crxSlot, SbxInstaller.SOURCE_WEB_STORE, null);
            SbxManager.log("webstore: native download install finished: " + id.substring(0, 5));
            // Refresh the installed-id set from the live registry and push it to the last
            // store page (it must flip to the remove wording without a reload) - best
            // effort. refreshInstalled re-reads nativeExtensions() on its own thread and
            // then posts pushInstalled() onto the MAIN LOOPER: Terrace.evaluateJavaScript
            // CHECKs thread affinity (SIGTRAP if violated), and a push of the stale
            // arm-time set would relabel nothing (observed on device 2026-11-15).
            SbxWebStore.refreshInstalled();
            String extName = SbxWebStore.resolveDisplayName(appContext, id, id.substring(0, 5));
            SbxWebStore.showToast(appContext,
                    (isUpdate ? "Updated " : "Installed ") + extName,
                    android.widget.Toast.LENGTH_SHORT);
        } catch (Throwable t) {
            SbxManager.log("webstore: native download install failed: " + t);
            String err = t.getMessage() != null ? t.getMessage() : t.toString();
            SbxWebStore.showToast(appContext, "Install failed: " + err,
                    android.widget.Toast.LENGTH_LONG);
            // Remove the copied slot so a retry (page reload → new download) isn't
            // blocked by a half-installed entry; register() already rolled back its own
            // entry on failure, but the slot file may remain.
            //noinspection ResultOfMethodCallIgnored
            crxSlot.delete();
        }
    }

    /** Incremental capture target: one temp file per observed download name. */
    private static File tmpFile(Context appContext, String name) {
        return new File(new File(SbxStore.dir(appContext), "crx"),
                "native-" + name + ".capturing");
    }

    private static long appendFile(File src, File dst, long fromOffset) throws Exception {
        if (!Files.isRegularFile(src.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalStateException("source is not a regular file");
        }
        try (java.io.RandomAccessFile raf = new java.io.RandomAccessFile(src, "r");
             java.io.FileOutputStream out = new java.io.FileOutputStream(dst, fromOffset > 0)) {
            if (fromOffset > 0) {
                raf.seek(fromOffset);
            }
            byte[] buf = new byte[65536];
            long total = fromOffset;
            int n;
            while ((n = raf.read(buf)) > 0) {
                total += n;
                if (total > MAX_CAPTURE_BYTES) {
                    throw new IllegalStateException("staged download exceeds size limit");
                }
                out.write(buf, 0, n);
            }
            return total;
        }
    }

    private static void copyFile(File src, File dst) throws Exception {
        appendFile(src, dst, 0L);
    }
}
