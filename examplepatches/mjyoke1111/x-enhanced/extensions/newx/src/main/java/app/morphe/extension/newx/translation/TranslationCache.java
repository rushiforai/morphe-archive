package app.morphe.extension.newx.translation;

import android.content.Context;

import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Shared in-memory translation cache with concurrent in-flight deduplication and epoch-guarded
 * invalidation across providers, post menus, inline/timeline/reply auto-translation, poll choices,
 * and articles.
 */
final class TranslationCache {
    @FunctionalInterface
    interface Loader {
        TranslationResult load() throws IOException;
    }

    static final class CachedHit {
        final TranslationResult result;
        final TranslationProvider provider;

        CachedHit(TranslationResult result, TranslationProvider provider) {
            this.result = result;
            this.provider = provider;
        }
    }

    private static final int MAX_ENTRIES = 4096;
    private static final String DISK_CACHE_FILE_NAME = "piko_translation_cache_v1.bin";
    private static final String DISK_CACHE_TMP_NAME = "piko_translation_cache_v1.bin.tmp";
    private static final int DISK_MAGIC = 0x50494B4F;
    private static final int DISK_VERSION = 1;
    private static final int MAX_DISK_ENTRIES = 2048;
    private static final int MAX_DISK_BYTES = 2_097_152;
    private static final int MAX_STRING_BYTES = 262_144;
    private static final long WRITE_DEBOUNCE_MS = 3_000L;

    private static final AtomicLong EPOCH = new AtomicLong();
    private static final LinkedHashMap<String, TranslationResult> CACHE =
            new LinkedHashMap<String, TranslationResult>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, TranslationResult> eldest) {
                    return size() > MAX_ENTRIES;
                }
            };
    // Secondary index keyed by empty-source textKey so source=null lookups match hinted cache puts.
    private static final LinkedHashMap<String, TranslationResult> AUTO_INDEX =
            new LinkedHashMap<String, TranslationResult>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, TranslationResult> eldest) {
                    return size() > MAX_ENTRIES;
                }
            };
    private static final ConcurrentHashMap<String, CompletableFuture<TranslationResult>> IN_FLIGHT =
            new ConcurrentHashMap<>();
    private static final List<Runnable> CLEAR_LISTENERS = new CopyOnWriteArrayList<>();

    private static final Object DISK_LOCK = new Object();
    private static volatile File diskCacheDir;
    private static boolean diskInitStarted;
    private static ScheduledExecutorService diskExecutor;
    private static ScheduledFuture<?> pendingWriteTask;

    private TranslationCache() {
    }

    static long currentEpoch() {
        return EPOCH.get();
    }

    static void addClearListener(Runnable listener) {
        if (listener != null) CLEAR_LISTENERS.add(listener);
    }

    private static String textKey(
            TranslationProvider provider,
            String source,
            String target,
            String text
    ) {
        String providerKey = provider == null ? "" : provider.id() + "|" + provider.displayName();
        String sourceKey = source == null ? "" : source.toLowerCase(Locale.ROOT);
        String targetKey = target == null ? "" : target.toLowerCase(Locale.ROOT);
        return "T\u0000" + providerKey + "\u0000" + sourceKey + "\u0000" + targetKey + "\u0000" + text;
    }

    private static String postKey(
            TranslationProvider provider,
            String postId,
            String target
    ) {
        String providerKey = provider == null ? "" : provider.id() + "|" + provider.displayName();
        String targetKey = target == null ? "" : target.toLowerCase(Locale.ROOT);
        return "P\u0000" + providerKey + "\u0000" + targetKey + "\u0000" + postId;
    }

    static TranslationResult get(
            TranslationProvider provider,
            String source,
            String target,
            String text
    ) {
        if (text == null || text.isEmpty()) return null;
        String key = textKey(provider, source, target, text);
        synchronized (CACHE) {
            return CACHE.get(key);
        }
    }

    @Nullable
    static CachedHit getWithFallbacks(
            @Nullable TranslationProvider primary,
            @Nullable List<TranslationProvider> fallbacks,
            @Nullable String source,
            String target,
            String text
    ) {
        if (text == null || text.isEmpty()) return null;
        CachedHit hit = lookupWithAutoSource(primary, source, target, text);
        if (hit != null) return hit;
        if (fallbacks == null || fallbacks.isEmpty()) return null;
        for (TranslationProvider fallback : fallbacks) {
            hit = lookupWithAutoSource(fallback, source, target, text);
            if (hit != null) return hit;
        }
        return null;
    }

    @Nullable
    private static CachedHit lookupWithAutoSource(
            @Nullable TranslationProvider provider,
            @Nullable String source,
            String target,
            String text
    ) {
        if (provider == null) return null;
        String exactKey = textKey(provider, source, target, text);
        boolean hasSource = source != null && !source.isEmpty();
        String autoKey = hasSource ? textKey(provider, null, target, text) : exactKey;
        TranslationResult result;
        synchronized (CACHE) {
            result = CACHE.get(exactKey);
            if (result == null) {
                result = hasSource ? CACHE.get(autoKey) : AUTO_INDEX.get(autoKey);
            }
        }
        return result == null ? null : new CachedHit(result, provider);
    }

    private static void indexAutoEntryLocked(String key, TranslationResult result) {
        if (key == null || result == null || !key.startsWith("T\u0000")) return;
        int providerSep = key.indexOf('\u0000', 2);
        if (providerSep < 0) return;
        int sourceSep = key.indexOf('\u0000', providerSep + 1);
        if (sourceSep <= providerSep + 1) return;
        String autoKey = key.substring(0, providerSep + 1) + key.substring(sourceSep);
        AUTO_INDEX.put(autoKey, result);
    }

    static void put(
            TranslationProvider provider,
            String source,
            String target,
            String text,
            TranslationResult result
    ) {
        if (text == null || text.isEmpty() || result == null) return;
        String key = textKey(provider, source, target, text);
        synchronized (CACHE) {
            CACHE.put(key, result);
            indexAutoEntryLocked(key, result);
        }
        scheduleDiskWrite();
    }

    static void putIfEpoch(
            long expectedEpoch,
            TranslationProvider provider,
            String source,
            String target,
            String text,
            TranslationResult result
    ) {
        if (text == null || text.isEmpty() || result == null) return;
        String key = textKey(provider, source, target, text);
        boolean written = false;
        synchronized (CACHE) {
            if (EPOCH.get() == expectedEpoch) {
                CACHE.put(key, result);
                indexAutoEntryLocked(key, result);
                written = true;
            }
        }
        if (written) {
            scheduleDiskWrite();
        }
    }

    static TranslationResult getOrLoadText(
            TranslationProvider provider,
            String source,
            String target,
            String text
    ) throws IOException {
        if (text == null || text.isEmpty()) return new TranslationResult("", source);
        String key = textKey(provider, source, target, text);
        return getOrLoad(key, () -> provider.translateText(text, source, target));
    }

    static TranslationResult getOrLoadPost(
            TranslationProvider provider,
            String postId,
            String postText,
            String target
    ) throws IOException {
        if (postId == null || postId.trim().isEmpty()) {
            return provider.translatePost(postId, postText, target);
        }
        String key = postKey(provider, postId.trim(), target);
        return getOrLoad(key, () -> provider.translatePost(postId, postText, target));
    }

    static TranslationResult getOrLoad(String key, Loader loader) throws IOException {
        long startEpoch;
        synchronized (CACHE) {
            startEpoch = EPOCH.get();
            TranslationResult cached = CACHE.get(key);
            if (cached != null) return cached;
        }

        CompletableFuture<TranslationResult> created = new CompletableFuture<>();
        CompletableFuture<TranslationResult> existing = IN_FLIGHT.putIfAbsent(key, created);
        if (existing != null) {
            return awaitResult(existing);
        }

        try {
            TranslationResult result = loader.load();
            boolean written = false;
            if (result != null) {
                synchronized (CACHE) {
                    if (EPOCH.get() == startEpoch) {
                        CACHE.put(key, result);
                        indexAutoEntryLocked(key, result);
                        written = true;
                    }
                }
            }
            if (written) {
                scheduleDiskWrite();
            }
            created.complete(result);
            return result;
        } catch (IOException exception) {
            created.completeExceptionally(exception);
            throw exception;
        } catch (RuntimeException exception) {
            created.completeExceptionally(exception);
            throw exception;
        } catch (Error error) {
            created.completeExceptionally(error);
            throw error;
        } finally {
            IN_FLIGHT.remove(key, created);
        }
    }

    private static TranslationResult awaitResult(CompletableFuture<TranslationResult> future)
            throws IOException {
        try {
            return future.join();
        } catch (CompletionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof IOException io) throw io;
            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;
            throw new IOException("Translation request failed", cause);
        }
    }

    static void clear() {
        synchronized (CACHE) {
            EPOCH.incrementAndGet();
            CACHE.clear();
            AUTO_INDEX.clear();
        }
        IN_FLIGHT.clear();
        scheduleDiskClear();
        for (Runnable listener : CLEAR_LISTENERS) {
            try {
                listener.run();
            } catch (RuntimeException ignored) {
            }
        }
    }

    static void initDiskCache(@Nullable Context context) {
        try {
            if (context == null) return;
            File cacheDir = context.getCacheDir();
            if (cacheDir == null) return;
            synchronized (DISK_LOCK) {
                if (diskInitStarted) return;
                diskCacheDir = cacheDir;
                diskInitStarted = true;
                long startEpoch = EPOCH.get();
                File sourceFile = new File(cacheDir, DISK_CACHE_FILE_NAME);
                ensureDiskExecutorLocked().execute(() -> {
                    if (!cacheDir.equals(diskCacheDir)) return;
                    loadFromFile(sourceFile, startEpoch);
                });
            }
        } catch (Throwable ignored) {
        }
    }

    static void resetDiskCacheForTest() {
        synchronized (DISK_LOCK) {
            if (pendingWriteTask != null) {
                pendingWriteTask.cancel(false);
                pendingWriteTask = null;
            }
            diskCacheDir = null;
            diskInitStarted = false;
        }
    }

    static void saveDiskCacheToFileForTest(File targetFile) {
        if (targetFile == null) return;
        try {
            writeSnapshotToFile(targetFile, snapshotForDisk(-1L), -1L, null);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    static int loadDiskCacheFromFileForTest(File sourceFile, long expectedEpoch) {
        return loadFromFile(sourceFile, expectedEpoch);
    }

    private static ScheduledExecutorService ensureDiskExecutorLocked() {
        if (diskExecutor == null) {
            diskExecutor = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "Piko-Translation-DiskCache");
                thread.setDaemon(true);
                return thread;
            });
        }
        return diskExecutor;
    }

    private static void scheduleDiskWrite() {
        File dir = diskCacheDir;
        if (dir == null) return;
        try {
            synchronized (DISK_LOCK) {
                File activeDir = diskCacheDir;
                if (activeDir == null) return;
                if (pendingWriteTask != null) {
                    pendingWriteTask.cancel(false);
                }
                long scheduledEpoch = EPOCH.get();
                pendingWriteTask = ensureDiskExecutorLocked().schedule(
                        () -> writeDiskCacheIfEpoch(activeDir, scheduledEpoch),
                        WRITE_DEBOUNCE_MS,
                        TimeUnit.MILLISECONDS
                );
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleDiskClear() {
        File dir = diskCacheDir;
        if (dir == null) return;
        try {
            synchronized (DISK_LOCK) {
                File activeDir = diskCacheDir;
                if (activeDir == null) return;
                if (pendingWriteTask != null) {
                    pendingWriteTask.cancel(false);
                    pendingWriteTask = null;
                }
                ensureDiskExecutorLocked().execute(() -> deleteDiskCacheFiles(activeDir));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void deleteDiskCacheFiles(File dir) {
        try {
            File file = new File(dir, DISK_CACHE_FILE_NAME);
            File tmp = new File(dir, DISK_CACHE_TMP_NAME);
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void writeDiskCacheIfEpoch(File dir, long scheduledEpoch) {
        try {
            if (EPOCH.get() != scheduledEpoch || !dir.equals(diskCacheDir)) return;
            List<DiskEntry> entries = snapshotForDisk(scheduledEpoch);
            if (EPOCH.get() != scheduledEpoch || !dir.equals(diskCacheDir)) return;
            File targetFile = new File(dir, DISK_CACHE_FILE_NAME);
            writeSnapshotToFile(targetFile, entries, scheduledEpoch, dir);
        } catch (Throwable ignored) {
        }
    }

    private static List<DiskEntry> snapshotForDisk(long expectedEpoch) {
        List<String> keys;
        List<TranslationResult> values;
        synchronized (CACHE) {
            if (expectedEpoch >= 0 && EPOCH.get() != expectedEpoch) {
                return Collections.emptyList();
            }
            if (CACHE.isEmpty()) {
                return Collections.emptyList();
            }
            int size = CACHE.size();
            keys = new ArrayList<>(size);
            values = new ArrayList<>(size);
            for (Map.Entry<String, TranslationResult> entry : CACHE.entrySet()) {
                keys.add(entry.getKey());
                values.add(entry.getValue());
            }
        }

        List<DiskEntry> selected = new ArrayList<>(Math.min(keys.size(), MAX_DISK_ENTRIES));
        int totalBytes = 0;
        // CACHE is access-ordered with most-recent entries at the tail.
        for (int i = keys.size() - 1; i >= 0; i--) {
            if (selected.size() >= MAX_DISK_ENTRIES) break;
            String key = keys.get(i);
            TranslationResult result = values.get(i);
            if (key == null || key.isEmpty() || result == null || result.text == null) continue;
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            byte[] textBytes = result.text.getBytes(StandardCharsets.UTF_8);
            byte[] sourceBytes = result.sourceLanguage == null
                    ? null
                    : result.sourceLanguage.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length > MAX_STRING_BYTES
                    || textBytes.length > MAX_STRING_BYTES
                    || (sourceBytes != null && sourceBytes.length > MAX_STRING_BYTES)) {
                continue;
            }
            int entryBytes = keyBytes.length
                    + textBytes.length
                    + (sourceBytes == null ? 0 : sourceBytes.length);
            if (totalBytes + entryBytes > MAX_DISK_BYTES) {
                break;
            }
            totalBytes += entryBytes;
            selected.add(new DiskEntry(keyBytes, textBytes, sourceBytes));
        }
        // Write oldest-to-newest so sequential CACHE.put on reload preserves LRU tail order.
        Collections.reverse(selected);
        return selected;
    }

    private static void writeSnapshotToFile(
            File targetFile,
            List<DiskEntry> entries,
            long expectedEpoch,
            @Nullable File expectedDir
    ) throws IOException {
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        File tmpFile = new File(parent, targetFile.getName() + ".tmp");
        boolean moved = false;
        try {
            try (DataOutputStream out = new DataOutputStream(
                    new BufferedOutputStream(new FileOutputStream(tmpFile)))) {
                out.writeInt(DISK_MAGIC);
                out.writeInt(DISK_VERSION);
                out.writeInt(entries.size());
                for (DiskEntry entry : entries) {
                    out.writeInt(entry.keyBytes.length);
                    out.write(entry.keyBytes);
                    out.writeInt(entry.textBytes.length);
                    out.write(entry.textBytes);
                    if (entry.sourceBytes == null) {
                        out.writeInt(-1);
                    } else {
                        out.writeInt(entry.sourceBytes.length);
                        out.write(entry.sourceBytes);
                    }
                }
                out.flush();
            }
            if (expectedEpoch >= 0
                    && (EPOCH.get() != expectedEpoch
                    || (expectedDir != null && !expectedDir.equals(diskCacheDir)))) {
                return;
            }
            if (!tmpFile.renameTo(targetFile)) {
                Files.move(
                        tmpFile.toPath(),
                        targetFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
            moved = true;
        } finally {
            if (!moved && tmpFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmpFile.delete();
            }
        }
    }

    private static int loadFromFile(@Nullable File sourceFile, long expectedEpoch) {
        try {
            if (sourceFile == null || !sourceFile.isFile()) return 0;
            if (EPOCH.get() != expectedEpoch) return 0;
            List<LoadedEntry> loaded;
            try (DataInputStream in = new DataInputStream(
                    new BufferedInputStream(new FileInputStream(sourceFile)))) {
                int magic = in.readInt();
                if (magic != DISK_MAGIC) return 0;
                int version = in.readInt();
                if (version != DISK_VERSION) return 0;
                int count = in.readInt();
                if (count < 0 || count > MAX_DISK_ENTRIES) return 0;
                loaded = new ArrayList<>(count);
                long totalPayloadBytes = 0L;
                for (int i = 0; i < count; i++) {
                    byte[] keyBytes = readBoundedBytes(in, false);
                    byte[] textBytes = readBoundedBytes(in, false);
                    byte[] sourceBytes = readBoundedBytes(in, true);
                    if (keyBytes.length == 0) return 0;
                    totalPayloadBytes += keyBytes.length
                            + textBytes.length
                            + (sourceBytes == null ? 0 : sourceBytes.length);
                    if (totalPayloadBytes > MAX_DISK_BYTES) return 0;
                    String key = new String(keyBytes, StandardCharsets.UTF_8);
                    String text = new String(textBytes, StandardCharsets.UTF_8);
                    String sourceLanguage = sourceBytes == null
                            ? null
                            : new String(sourceBytes, StandardCharsets.UTF_8);
                    loaded.add(new LoadedEntry(key, new TranslationResult(text, sourceLanguage)));
                }
            }
            int merged = 0;
            synchronized (CACHE) {
                if (EPOCH.get() != expectedEpoch) return 0;
                for (LoadedEntry entry : loaded) {
                    if (!CACHE.containsKey(entry.key)) {
                        CACHE.put(entry.key, entry.result);
                        indexAutoEntryLocked(entry.key, entry.result);
                        merged++;
                    }
                }
            }
            return merged;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @Nullable
    private static byte[] readBoundedBytes(DataInputStream in, boolean allowNull) throws IOException {
        int length = in.readInt();
        if (length == -1) {
            if (!allowNull) throw new IOException("Unexpected null disk cache string");
            return null;
        }
        if (length < 0 || length > MAX_STRING_BYTES) {
            throw new IOException("Invalid disk cache string length: " + length);
        }
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return bytes;
    }

    private static final class DiskEntry {
        final byte[] keyBytes;
        final byte[] textBytes;
        @Nullable final byte[] sourceBytes;

        DiskEntry(byte[] keyBytes, byte[] textBytes, @Nullable byte[] sourceBytes) {
            this.keyBytes = keyBytes;
            this.textBytes = textBytes;
            this.sourceBytes = sourceBytes;
        }
    }

    private static final class LoadedEntry {
        final String key;
        final TranslationResult result;

        LoadedEntry(String key, TranslationResult result) {
            this.key = key;
            this.result = result;
        }
    }
}
