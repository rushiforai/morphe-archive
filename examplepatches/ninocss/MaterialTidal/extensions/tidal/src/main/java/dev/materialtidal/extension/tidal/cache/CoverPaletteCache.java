package dev.materialtidal.extension.tidal.cache;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Unified RAM + disk cache for cover-derived Material 3 Expressive palettes (14 ARGB ints).
 *
 * <p>Keys incorporate the active {@code themeGeneration} and {@code accentMode} so theme
 * switches (Light/Dark, AMOLED, Monet style) automatically invalidate stale palettes.
 */
public final class CoverPaletteCache {

    public static final int PALETTE_FIELD_COUNT = 14;
    private static final int MAGIC = 0x4D545031; // "MTP1"
    private static final String DISK_DIR_NAME = "mt_palettes_v1";
    private static final String INDEX_FILE_NAME = "index.bin";

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, int[]> RAM_LRU = new LinkedHashMap<>(64, 0.75f, true);
    private static final LinkedHashMap<String, int[]> DISK_MIRROR = new LinkedHashMap<>(128, 0.75f, true);
    private static final ExecutorService DISK_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MaterialTidal-PaletteDisk");
        t.setDaemon(true);
        return t;
    });

    private static volatile File cacheDir;
    private static volatile int maxRamEntries = 160;
    private static volatile int maxDiskEntries = 400;
    private static volatile boolean diskLoaded = false;
    private static volatile boolean diskFlushScheduled = false;

    private CoverPaletteCache() {
    }

    public static void setCacheRootDir(File cacheRootDir) {
        if (cacheRootDir != null) {
            File dir = new File(cacheRootDir, DISK_DIR_NAME);
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            cacheDir = dir;
            if (!diskLoaded) {
                DISK_EXECUTOR.execute(CoverPaletteCache::ensureDiskLoaded);
            }
        }
    }

    public static void updateLimits(int ramEntries, int diskEntries) {
        synchronized (LOCK) {
            maxRamEntries = Math.max(32, ramEntries);
            maxDiskEntries = Math.max(64, diskEntries);
            evictToLimit(RAM_LRU, maxRamEntries);
            evictToLimit(DISK_MIRROR, maxDiskEntries);
        }
    }

    public static String buildCacheKey(int themeGen, int accentMode, String coverKey) {
        if (coverKey == null || coverKey.isEmpty()) {
            return null;
        }
        return themeGen + "|" + accentMode + "|" + coverKey;
    }

    /**
     * Computes a fast deterministic fingerprint from a {@link Drawable}'s underlying software
     * {@link Bitmap} without scaling or allocating a new Bitmap.
     */
    public static String fingerprintDrawable(Object drawableObj) {
        return AndroidFingerprint.fingerprintDrawable(drawableObj);
    }

    private static final class AndroidFingerprint {
        static String fingerprintDrawable(Object drawableObj) {
            if (!(drawableObj instanceof Drawable)) {
                return null;
            }
            Drawable drawable = (Drawable) drawableObj;
            try {
                if (drawable instanceof BitmapDrawable) {
                    Bitmap bmp = ((BitmapDrawable) drawable).getBitmap();
                    if (bmp == null || bmp.isRecycled()) {
                        return null;
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                            && bmp.getConfig() == Bitmap.Config.HARDWARE) {
                        return "hw:" + System.identityHashCode(bmp) + ":" + bmp.getWidth() + "x" + bmp.getHeight();
                    }
                    int w = bmp.getWidth();
                    int h = bmp.getHeight();
                    if (w <= 0 || h <= 0) {
                        return null;
                    }
                    long hash = 1469598103934665603L;
                    hash = (hash ^ w) * 1099511628211L;
                    hash = (hash ^ h) * 1099511628211L;
                    for (int gy = 0; gy < 4; gy++) {
                        int py = Math.min(h - 1, (gy * h) / 4 + Math.max(0, h / 8));
                        for (int gx = 0; gx < 4; gx++) {
                            int px = Math.min(w - 1, (gx * w) / 4 + Math.max(0, w / 8));
                            int argb = bmp.getPixel(px, py);
                            hash = (hash ^ (argb & 0xFFFFFFFFL)) * 1099511628211L;
                        }
                    }
                    return "px:" + Long.toHexString(hash);
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    public static int[] get(String fullKey) {
        if (fullKey == null || fullKey.isEmpty()) {
            return null;
        }
        ensureDiskLoaded();
        synchronized (LOCK) {
            int[] hit = RAM_LRU.get(fullKey);
            if (hit != null) {
                return hit.clone();
            }
            int[] diskHit = DISK_MIRROR.get(fullKey);
            if (diskHit != null) {
                int[] copy = diskHit.clone();
                RAM_LRU.put(fullKey, copy);
                evictToLimit(RAM_LRU, maxRamEntries);
                return copy.clone();
            }
        }
        return null;
    }

    public static void put(String fullKey, int[] colors, boolean persistAsync) {
        if (fullKey == null || fullKey.isEmpty() || colors == null || colors.length != PALETTE_FIELD_COUNT) {
            return;
        }
        int[] stored = colors.clone();
        synchronized (LOCK) {
            RAM_LRU.put(fullKey, stored);
            evictToLimit(RAM_LRU, maxRamEntries);
            DISK_MIRROR.put(fullKey, stored);
            evictToLimit(DISK_MIRROR, maxDiskEntries);
        }
        if (cacheDir != null) {
            if (persistAsync) {
                scheduleDiskFlush();
            } else {
                flushToDiskSync();
            }
        }
    }

    public static void trimRam(float keepFraction) {
        synchronized (LOCK) {
            if (keepFraction <= 0f) {
                RAM_LRU.clear();
                return;
            }
            int target = Math.max(16, Math.round(RAM_LRU.size() * Math.min(1f, keepFraction)));
            evictToLimit(RAM_LRU, target);
        }
    }

    public static void invalidateTheme(int activeThemeGen) {
        String prefix = activeThemeGen + "|";
        synchronized (LOCK) {
            Iterator<Map.Entry<String, int[]>> itRam = RAM_LRU.entrySet().iterator();
            while (itRam.hasNext()) {
                if (!itRam.next().getKey().startsWith(prefix)) {
                    itRam.remove();
                }
            }
            Iterator<Map.Entry<String, int[]>> itDisk = DISK_MIRROR.entrySet().iterator();
            while (itDisk.hasNext()) {
                if (!itDisk.next().getKey().startsWith(prefix)) {
                    itDisk.remove();
                }
            }
        }
        scheduleDiskFlush();
    }

    public static void clearAll() {
        synchronized (LOCK) {
            RAM_LRU.clear();
            DISK_MIRROR.clear();
        }
        File dir = cacheDir;
        if (dir != null) {
            File index = new File(dir, INDEX_FILE_NAME);
            if (index.exists()) {
                //noinspection ResultOfMethodCallIgnored
                index.delete();
            }
        }
    }

    public static int getRamCount() {
        synchronized (LOCK) {
            return RAM_LRU.size();
        }
    }

    public static int getDiskCount() {
        synchronized (LOCK) {
            return DISK_MIRROR.size();
        }
    }

    private static void evictToLimit(LinkedHashMap<String, int[]> map, int limit) {
        if (map.size() <= limit) {
            return;
        }
        Iterator<Map.Entry<String, int[]>> it = map.entrySet().iterator();
        while (it.hasNext() && map.size() > limit) {
            it.next();
            it.remove();
        }
    }

    private static void ensureDiskLoaded() {
        if (diskLoaded) {
            return;
        }
        File dir = cacheDir;
        if (dir == null) {
            return;
        }
        synchronized (LOCK) {
            if (diskLoaded) {
                return;
            }
            diskLoaded = true;
            File index = new File(dir, INDEX_FILE_NAME);
            if (!index.isFile()) {
                return;
            }
            try (DataInputStream dis = new DataInputStream(new FileInputStream(index))) {
                if (dis.readInt() != MAGIC) {
                    return;
                }
                int count = dis.readInt();
                if (count < 0 || count > 2000) {
                    return;
                }
                for (int i = 0; i < count; i++) {
                    String k = dis.readUTF();
                    int[] arr = new int[PALETTE_FIELD_COUNT];
                    for (int j = 0; j < PALETTE_FIELD_COUNT; j++) {
                        arr[j] = dis.readInt();
                    }
                    DISK_MIRROR.put(k, arr);
                }
                evictToLimit(DISK_MIRROR, maxDiskEntries);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void scheduleDiskFlush() {
        if (cacheDir == null || diskFlushScheduled) {
            return;
        }
        diskFlushScheduled = true;
        DISK_EXECUTOR.execute(() -> {
            diskFlushScheduled = false;
            flushToDiskSync();
        });
    }

    public static void flushToDiskSync() {
        File dir = cacheDir;
        if (dir == null) {
            return;
        }
        Map<String, int[]> snapshot;
        synchronized (LOCK) {
            snapshot = new LinkedHashMap<>(DISK_MIRROR);
        }
        File target = new File(dir, INDEX_FILE_NAME);
        File tmp = new File(dir, INDEX_FILE_NAME + ".tmp");
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(tmp))) {
            dos.writeInt(MAGIC);
            dos.writeInt(snapshot.size());
            for (Map.Entry<String, int[]> e : snapshot.entrySet()) {
                dos.writeUTF(e.getKey());
                int[] arr = e.getValue();
                for (int j = 0; j < PALETTE_FIELD_COUNT; j++) {
                    dos.writeInt(arr[j]);
                }
            }
            dos.flush();
        } catch (Throwable ignored) {
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
            return;
        }
        if (target.exists()) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        }
        if (!tmp.renameTo(target)) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }
}
