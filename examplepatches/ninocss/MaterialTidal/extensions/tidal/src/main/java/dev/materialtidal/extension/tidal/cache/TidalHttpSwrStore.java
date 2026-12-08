package dev.materialtidal.extension.tidal.cache;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy.Category;
import dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy.MutationScope;

/**
 * Memory-bounded RAM LRU + atomic disk store for HTTP responses with Stale-While-Revalidate
 * (SWR) freshness states and targeted mutation invalidation.
 *
 * <p>Pure Java ({@code java.io.File} only) so JVM unit tests verify behavior directly.
 */
public final class TidalHttpSwrStore {

    public static final int MAX_ENTRY_BYTES = 2 * 1024 * 1024;
    private static final int DISK_FORMAT_MAGIC = 0x4D544331; // "MTC1"
    private static final String DISK_DIR_NAME = "mt_http_swr_v1";

    public enum Status {
        MISS,
        FRESH,
        STALE
    }

    public static final class CachedEntry {
        public final String cacheKey;
        public final Category category;
        public final int statusCode;
        public final String contentType;
        public final String etag;
        public final long storedAtMs;
        public final long freshMs;
        public final long swrMs;
        public final byte[] body;

        public CachedEntry(
                String cacheKey,
                Category category,
                int statusCode,
                String contentType,
                String etag,
                long storedAtMs,
                long freshMs,
                long swrMs,
                byte[] body
        ) {
            this.cacheKey = cacheKey;
            this.category = category;
            this.statusCode = statusCode;
            this.contentType = contentType != null ? contentType : "application/json; charset=utf-8";
            this.etag = etag;
            this.storedAtMs = storedAtMs;
            this.freshMs = freshMs;
            this.swrMs = swrMs;
            this.body = body;
        }

        public Status evaluate(long nowMs) {
            long age = Math.max(0L, nowMs - storedAtMs);
            if (age <= freshMs) {
                return Status.FRESH;
            }
            if (swrMs > 0L && age <= freshMs + swrMs) {
                return Status.STALE;
            }
            return Status.MISS;
        }
    }

    public static final class LookupResult {
        public final Status status;
        public final CachedEntry entry;

        public LookupResult(Status status, CachedEntry entry) {
            this.status = status;
            this.entry = entry;
        }
    }

    private final Object lock = new Object();
    private final LinkedHashMap<String, CachedEntry> ramLru = new LinkedHashMap<>(64, 0.75f, true);
    private final ConcurrentHashMap<String, Boolean> inFlightSwr = new ConcurrentHashMap<>();
    private final ExecutorService diskIoExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MaterialTidal-HttpCacheDisk");
        t.setDaemon(true);
        return t;
    });

    private volatile File diskDir;
    private volatile long ramMaxBytes;
    private volatile long diskMaxBytes;
    private long ramUsedBytes = 0L;

    public TidalHttpSwrStore(long ramMaxBytes, long diskMaxBytes, File cacheRootDir) {
        this.ramMaxBytes = Math.max(512L * 1024L, ramMaxBytes);
        this.diskMaxBytes = Math.max(0L, diskMaxBytes);
        setCacheRootDir(cacheRootDir);
    }

    public void setCacheRootDir(File cacheRootDir) {
        if (cacheRootDir != null) {
            File dir = new File(cacheRootDir, DISK_DIR_NAME);
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            this.diskDir = dir;
        }
    }

    public void updateLimits(long ramMaxBytes, long diskMaxBytes) {
        synchronized (lock) {
            this.ramMaxBytes = Math.max(512L * 1024L, ramMaxBytes);
            this.diskMaxBytes = Math.max(0L, diskMaxBytes);
            evictRamToLimitLocked(this.ramMaxBytes);
        }
    }

    public LookupResult get(String cacheKey, boolean allowDisk, long nowMs) {
        if (cacheKey == null || cacheKey.isEmpty()) {
            return new LookupResult(Status.MISS, null);
        }
        CachedEntry found;
        synchronized (lock) {
            found = ramLru.get(cacheKey);
        }
        if (found == null && allowDisk && diskDir != null && diskMaxBytes > 0L) {
            found = readFromDisk(cacheKey);
            if (found != null) {
                synchronized (lock) {
                    if (!ramLru.containsKey(cacheKey) && found.body.length <= ramMaxBytes / 2) {
                        ramLru.put(cacheKey, found);
                        ramUsedBytes += found.body.length;
                        evictRamToLimitLocked(ramMaxBytes);
                    }
                }
            }
        }
        if (found == null) {
            return new LookupResult(Status.MISS, null);
        }
        Status st = found.evaluate(nowMs);
        if (st == Status.MISS) {
            synchronized (lock) {
                CachedEntry removed = ramLru.remove(cacheKey);
                if (removed != null) {
                    ramUsedBytes = Math.max(0L, ramUsedBytes - removed.body.length);
                }
            }
            return new LookupResult(Status.MISS, null);
        }
        return new LookupResult(st, found);
    }

    public void put(CachedEntry entry, boolean writeDiskAsync) {
        if (entry == null || entry.cacheKey == null || entry.body == null
                || entry.body.length == 0 || entry.body.length > MAX_ENTRY_BYTES) {
            return;
        }
        synchronized (lock) {
            CachedEntry prev = ramLru.put(entry.cacheKey, entry);
            if (prev != null) {
                ramUsedBytes = Math.max(0L, ramUsedBytes - prev.body.length);
            }
            ramUsedBytes += entry.body.length;
            evictRamToLimitLocked(ramMaxBytes);
        }
        if (entry.category.allowDisk && diskDir != null && diskMaxBytes > 0L) {
            if (writeDiskAsync) {
                diskIoExecutor.execute(() -> writeToDisk(entry));
            } else {
                writeToDisk(entry);
            }
        }
    }

    public boolean tryBeginSwrRefresh(String cacheKey) {
        return cacheKey != null && inFlightSwr.putIfAbsent(cacheKey, Boolean.TRUE) == null;
    }

    public void finishSwrRefresh(String cacheKey) {
        if (cacheKey != null) {
            inFlightSwr.remove(cacheKey);
        }
    }

    public int invalidateByScope(MutationScope scope) {
        if (scope == null) {
            return 0;
        }
        int removed = 0;
        List<String> keysToDeleteOnDisk = new ArrayList<>();
        synchronized (lock) {
            Iterator<Map.Entry<String, CachedEntry>> it = ramLru.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, CachedEntry> e = it.next();
                CachedEntry ce = e.getValue();
                if (matchesScope(ce, scope)) {
                    it.remove();
                    ramUsedBytes = Math.max(0L, ramUsedBytes - ce.body.length);
                    keysToDeleteOnDisk.add(ce.cacheKey);
                    removed++;
                }
            }
        }
        // Also scan disk files so stale entries not currently in RAM are invalidated.
        File dir = diskDir;
        if (dir != null && dir.isDirectory()) {
            for (String k : keysToDeleteOnDisk) {
                deleteDiskFile(dir, k);
            }
            if (scope.invalidateCollection || scope.invalidateHome || scope.entityToken != null) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (!f.getName().endsWith(".bin")) {
                            continue;
                        }
                        CachedEntry diskEntry = readEntryHeaderAndKeyOnly(f);
                        if (diskEntry != null && matchesScope(diskEntry, scope)) {
                            //noinspection ResultOfMethodCallIgnored
                            f.delete();
                            removed++;
                        }
                    }
                }
            }
        }
        return removed;
    }

    public void invalidateCategory(Category category) {
        if (category == null) {
            return;
        }
        List<String> diskKeys = new ArrayList<>();
        synchronized (lock) {
            Iterator<Map.Entry<String, CachedEntry>> it = ramLru.entrySet().iterator();
            while (it.hasNext()) {
                CachedEntry ce = it.next().getValue();
                if (ce.category == category) {
                    it.remove();
                    ramUsedBytes = Math.max(0L, ramUsedBytes - ce.body.length);
                    diskKeys.add(ce.cacheKey);
                }
            }
        }
        File dir = diskDir;
        if (dir != null && dir.isDirectory()) {
            for (String k : diskKeys) {
                deleteDiskFile(dir, k);
            }
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".bin")) {
                        CachedEntry diskEntry = readEntryHeaderAndKeyOnly(f);
                        if (diskEntry != null && diskEntry.category == category) {
                            //noinspection ResultOfMethodCallIgnored
                            f.delete();
                        }
                    }
                }
            }
        }
    }

    public void trimRam(float keepFraction) {
        synchronized (lock) {
            if (keepFraction <= 0f) {
                ramLru.clear();
                ramUsedBytes = 0L;
                return;
            }
            long target = Math.round(ramUsedBytes * Math.min(1f, keepFraction));
            evictRamToLimitLocked(target);
        }
    }

    public void clearAll() {
        synchronized (lock) {
            ramLru.clear();
            ramUsedBytes = 0L;
        }
        inFlightSwr.clear();
        File dir = diskDir;
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
    }

    public long getRamUsedBytes() {
        synchronized (lock) {
            return ramUsedBytes;
        }
    }

    public int getRamEntryCount() {
        synchronized (lock) {
            return ramLru.size();
        }
    }

    public long getDiskUsedBytes() {
        File dir = diskDir;
        if (dir == null || !dir.isDirectory()) {
            return 0L;
        }
        long sum = 0L;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().endsWith(".bin")) {
                    sum += f.length();
                }
            }
        }
        return sum;
    }

    private static boolean matchesScope(CachedEntry ce, MutationScope scope) {
        if (scope.invalidateCollection && ce.category == Category.COLLECTION) {
            return true;
        }
        if (scope.invalidateHome && ce.category == Category.HOME) {
            return true;
        }
        if (scope.entityToken != null && !scope.entityToken.isEmpty()) {
            return ce.cacheKey.toLowerCase(Locale.ROOT).contains(scope.entityToken.toLowerCase(Locale.ROOT));
        }
        return false;
    }

    private void evictRamToLimitLocked(long maxBytes) {
        if (ramUsedBytes <= maxBytes) {
            return;
        }
        Iterator<Map.Entry<String, CachedEntry>> it = ramLru.entrySet().iterator();
        while (it.hasNext() && ramUsedBytes > maxBytes) {
            Map.Entry<String, CachedEntry> eldest = it.next();
            it.remove();
            ramUsedBytes = Math.max(0L, ramUsedBytes - eldest.getValue().body.length);
        }
    }

    private CachedEntry readFromDisk(String cacheKey) {
        File dir = diskDir;
        if (dir == null) {
            return null;
        }
        File file = fileForKey(dir, cacheKey);
        if (!file.isFile()) {
            return null;
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {
            int magic = dis.readInt();
            if (magic != DISK_FORMAT_MAGIC) {
                return null;
            }
            String storedKey = dis.readUTF();
            if (!cacheKey.equals(storedKey)) {
                return null;
            }
            int catOrd = dis.readInt();
            Category[] cats = Category.values();
            if (catOrd < 0 || catOrd >= cats.length) {
                return null;
            }
            int statusCode = dis.readInt();
            String contentType = dis.readUTF();
            String etag = dis.readUTF();
            long storedAtMs = dis.readLong();
            long freshMs = dis.readLong();
            long swrMs = dis.readLong();
            int len = dis.readInt();
            if (len <= 0 || len > MAX_ENTRY_BYTES) {
                return null;
            }
            byte[] body = new byte[len];
            dis.readFully(body);
            //noinspection ResultOfMethodCallIgnored
            file.setLastModified(System.currentTimeMillis());
            return new CachedEntry(
                    storedKey,
                    cats[catOrd],
                    statusCode,
                    contentType,
                    etag.isEmpty() ? null : etag,
                    storedAtMs,
                    freshMs,
                    swrMs,
                    body
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    private CachedEntry readEntryHeaderAndKeyOnly(File file) {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {
            if (dis.readInt() != DISK_FORMAT_MAGIC) {
                return null;
            }
            String storedKey = dis.readUTF();
            int catOrd = dis.readInt();
            Category[] cats = Category.values();
            if (catOrd < 0 || catOrd >= cats.length) {
                return null;
            }
            return new CachedEntry(storedKey, cats[catOrd], 200, "", null, 0L, 0L, 0L, new byte[0]);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void writeToDisk(CachedEntry entry) {
        File dir = diskDir;
        if (dir == null || diskMaxBytes <= 0L) {
            return;
        }
        File target = fileForKey(dir, entry.cacheKey);
        File tmp = new File(dir, target.getName() + ".tmp");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.min(65536, entry.body.length + 256));
            try (DataOutputStream dos = new DataOutputStream(baos)) {
                dos.writeInt(DISK_FORMAT_MAGIC);
                dos.writeUTF(entry.cacheKey);
                dos.writeInt(entry.category.ordinal());
                dos.writeInt(entry.statusCode);
                dos.writeUTF(entry.contentType != null ? entry.contentType : "");
                dos.writeUTF(entry.etag != null ? entry.etag : "");
                dos.writeLong(entry.storedAtMs);
                dos.writeLong(entry.freshMs);
                dos.writeLong(entry.swrMs);
                dos.writeInt(entry.body.length);
                dos.write(entry.body);
            }
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(baos.toByteArray());
                fos.flush();
            }
            if (target.exists()) {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
            }
            if (!tmp.renameTo(target)) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
            pruneDiskIfNeeded(dir);
        } catch (Throwable ignored) {
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    private void pruneDiskIfNeeded(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }
        long total = 0L;
        List<File> valid = new ArrayList<>(files.length);
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".bin")) {
                total += f.length();
                valid.add(f);
            }
        }
        if (total <= diskMaxBytes) {
            return;
        }
        valid.sort(Comparator.comparingLong(File::lastModified));
        long targetBytes = Math.round(diskMaxBytes * 0.80);
        for (File f : valid) {
            if (total <= targetBytes) {
                break;
            }
            long len = f.length();
            if (f.delete()) {
                total -= len;
            }
        }
    }

    private static void deleteDiskFile(File dir, String cacheKey) {
        try {
            File f = fileForKey(dir, cacheKey);
            if (f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static File fileForKey(File dir, String cacheKey) {
        return new File(dir, sha256Hex(cacheKey) + ".bin");
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return Integer.toHexString(Arrays.hashCode(input.toCharArray()));
        }
    }
}
