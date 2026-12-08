package app.patchlab.music.aidj;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Private disk LRU cache for synthesized AI DJ audio clips.
 * Never stores credentials in cache keys or files; enforces max size and 7-day TTL.
 */
public final class DjCacheManager {
    private static final String CACHE_DIR_NAME = "patchlab_aidj_audio";
    private static final long TTL_MS = 7L * 24L * 60L * 60L * 1000L;

    private final File cacheDir;

    public DjCacheManager(Context ctx) {
        File base = (ctx != null && ctx.getCacheDir() != null) ? ctx.getCacheDir() : new File("/tmp");
        this.cacheDir = new File(base, CACHE_DIR_NAME);
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }
    }

    public DjCacheManager(File customDir) {
        this.cacheDir = customDir;
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }
    }

    public static String buildCacheKey(String model, String voice, String styleHash, String language, String spokenText) {
        String normalized = (spokenText == null ? "" : spokenText.trim().toLowerCase(java.util.Locale.ROOT));
        return DjSecurity.sha256Hex(model + "|" + voice + "|" + styleHash + "|" + language + "|" + normalized);
    }

    public synchronized byte[] get(String key) {
        if (key == null || key.isEmpty()) return null;
        File f = new File(cacheDir, key + ".audio");
        if (!f.isFile()) return null;
        long age = System.currentTimeMillis() - f.lastModified();
        if (age > TTL_MS) {
            f.delete();
            return null;
        }
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.min(f.length(), 4 * 1024 * 1024))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            f.setLastModified(System.currentTimeMillis());
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public synchronized void put(String key, byte[] audioBytes) {
        if (key == null || key.isEmpty() || audioBytes == null || audioBytes.length == 0) return;
        if (!cacheDir.exists()) cacheDir.mkdirs();
        File f = new File(cacheDir, key + ".audio");
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(audioBytes);
        } catch (Throwable ignored) {
            return;
        }
        enforceQuota();
    }

    public synchronized void enforceQuota() {
        File[] list = cacheDir.listFiles();
        if (list == null || list.length == 0) return;
        long now = System.currentTimeMillis();
        long maxBytes = DjSettings.getCacheMaxMb() * 1024L * 1024L;
        long total = 0L;
        for (File f : list) {
            if (!f.isFile()) continue;
            if ((now - f.lastModified()) > TTL_MS) {
                f.delete();
            } else {
                total += f.length();
            }
        }
        if (total <= maxBytes) return;
        Arrays.sort(list, Comparator.comparingLong(File::lastModified));
        for (File f : list) {
            if (total <= maxBytes) break;
            if (f.isFile()) {
                long len = f.length();
                if (f.delete()) {
                    total -= len;
                }
            }
        }
    }

    public synchronized long getTotalBytes() {
        File[] list = cacheDir.listFiles();
        if (list == null) return 0L;
        long total = 0L;
        for (File f : list) {
            if (f.isFile()) total += f.length();
        }
        return total;
    }

    public synchronized int getEntryCount() {
        File[] list = cacheDir.listFiles();
        if (list == null) return 0;
        int count = 0;
        for (File f : list) {
            if (f.isFile()) count++;
        }
        return count;
    }

    public synchronized void clearAll() {
        File[] list = cacheDir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isFile()) f.delete();
        }
    }
}
