// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketDeletedMomentsStore.java
// Java / Android API 26+ / Thread-safe bounded LRU JSON store for preserved deleted Locket moment UIDs

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Persists up to {@value #MAX_ENTRIES} deleted Locket moment {@code canonical_uid}s in a bounded
 * LRU {@link LinkedHashSet} backed by {@code files/locket_patches_deleted_moments.json}.
 *
 * <p>All disk writes run asynchronously on a dedicated single-threaded daemon executor using
 * atomic temp-file + {@code FileDescriptor.sync()} + rename so the UI thread is never blocked.
 */
@SuppressWarnings("unused")
public final class LocketDeletedMomentsStore {

    static final int MAX_ENTRIES = 1000;
    static final int MAX_UID_LENGTH = 128;
    private static final long MAX_STORE_FILE_BYTES = 4L * 1024L * 1024L;
    private static final String FILE_NAME = "locket_patches_deleted_moments.json";

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();
    private static final AtomicLong PERSIST_GEN = new AtomicLong(0L);
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDeletedMomentsIO");
        t.setDaemon(true);
        return t;
    });

    private static final LinkedHashSet<String> DELETED_UIDS = new LinkedHashSet<>();
    private static volatile File storeDir;
    private static boolean loaded;

    private LocketDeletedMomentsStore() {
    }

    /**
     * Initializes the store directory and schedules an asynchronous disk load if not yet loaded.
     * Safe to call repeatedly from any thread (including the UI thread).
     */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        File dir = context.getFilesDir();
        if (dir == null) {
            return;
        }
        boolean shouldLoadAsync = false;
        synchronized (LOCK) {
            if (!dir.equals(storeDir)) {
                storeDir = dir;
                loaded = false;
                DELETED_UIDS.clear();
                shouldLoadAsync = true;
            } else if (!loaded) {
                shouldLoadAsync = true;
            }
        }
        if (shouldLoadAsync) {
            IO_EXECUTOR.execute(() -> {
                synchronized (LOCK) {
                    ensureLoadedLocked();
                }
            });
        }
    }

    /** Package-private hook for deterministic JVM unit tests. */
    static void initDir(File dir) {
        synchronized (LOCK) {
            if (dir != null && !dir.equals(storeDir)) {
                storeDir = dir;
                loaded = false;
                DELETED_UIDS.clear();
            }
        }
    }

    /**
     * Validates {@code uid} (non-blank, {@code <= 128} chars), inserts/refreshes it in the bounded
     * LRU set (cap {@value #MAX_ENTRIES}), and schedules an asynchronous atomic disk save.
     */
    public static void recordDeletedUid(String uid) {
        if (uid == null) {
            return;
        }
        String clean = uid.trim();
        if (clean.isEmpty() || clean.length() > MAX_UID_LENGTH) {
            return;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (DELETED_UIDS.contains(clean)) {
                DELETED_UIDS.remove(clean);
            }
            DELETED_UIDS.add(clean);
            trimToCapLocked();
            schedulePersistLocked();
        }
    }

    /**
     * Exports all recorded deleted moment UIDs as a JSON object string
     * ({@code {"uid1":1,"uid2":1,...}} or {@code "{}"}) for {@code RNFBConfigModule.getConstants()}.
     */
    public static String exportJsonObjectString() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (DELETED_UIDS.isEmpty()) {
                return "{}";
            }
            JSONObject obj = new JSONObject();
            try {
                for (String uid : DELETED_UIDS) {
                    obj.put(uid, 1);
                }
            } catch (JSONException ignored) {
                return "{}";
            }
            return obj.toString();
        }
    }

    /** Returns the number of tracked deleted moment UIDs currently stored. */
    public static int getCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return DELETED_UIDS.size();
        }
    }

    /** Clears all tracked deleted moment UIDs from memory and deletes the persisted disk file. */
    public static void clearAll() {
        final File target;
        final long gen;
        synchronized (LOCK) {
            gen = PERSIST_GEN.incrementAndGet();
            DELETED_UIDS.clear();
            loaded = storeDir != null;
            target = storeFile();
        }
        if (target != null) {
            synchronized (IO_LOCK) {
                if (gen == PERSIST_GEN.get()) {
                    deleteFileQuietly(new File(target.getParentFile(), FILE_NAME + ".tmp"));
                    deleteFileQuietly(target);
                }
            }
        }
        LocketPatchesLogger.info("AntiUnsend", "Cleared saved deleted Locket moment markers");
    }

    private static File storeFile() {
        File dir = storeDir;
        if (dir == null) {
            return null;
        }
        return new File(dir, FILE_NAME);
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        File file = storeFile();
        if (file == null) {
            return;
        }
        loaded = true;
        if (!file.isFile()) {
            return;
        }
        String text;
        synchronized (IO_LOCK) {
            text = readFileUtf8(file);
        }
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        LinkedHashSet<String> pendingInMemory = DELETED_UIDS.isEmpty()
                ? null
                : new LinkedHashSet<>(DELETED_UIDS);
        DELETED_UIDS.clear();
        try {
            String trimmed = text.trim();
            if (trimmed.startsWith("[")) {
                JSONArray arr = new JSONArray(trimmed);
                for (int i = 0; i < arr.length(); i++) {
                    Object item = arr.opt(i);
                    if (item instanceof String) {
                        addValidatedLocked((String) item);
                    }
                }
            } else {
                JSONObject root = new JSONObject(trimmed);
                JSONArray uidsArr = root.optJSONArray("uids");
                if (uidsArr != null) {
                    for (int i = 0; i < uidsArr.length(); i++) {
                        Object item = uidsArr.opt(i);
                        if (item instanceof String) {
                            addValidatedLocked((String) item);
                        }
                    }
                } else {
                    Iterator<String> keys = root.keys();
                    while (keys.hasNext()) {
                        addValidatedLocked(keys.next());
                    }
                }
            }
        } catch (JSONException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Corrupt deleted moments JSON; resetting: " + e.getMessage());
            DELETED_UIDS.clear();
        }
        if (pendingInMemory != null) {
            for (String uid : pendingInMemory) {
                DELETED_UIDS.remove(uid);
                DELETED_UIDS.add(uid);
            }
        }
        trimToCapLocked();
    }

    private static void addValidatedLocked(String raw) {
        if (raw == null) {
            return;
        }
        String clean = raw.trim();
        if (clean.isEmpty() || clean.length() > MAX_UID_LENGTH) {
            return;
        }
        DELETED_UIDS.remove(clean);
        DELETED_UIDS.add(clean);
    }

    private static void trimToCapLocked() {
        while (DELETED_UIDS.size() > MAX_ENTRIES) {
            Iterator<String> it = DELETED_UIDS.iterator();
            if (!it.hasNext()) {
                break;
            }
            it.next();
            it.remove();
        }
    }

    private static String serializeArrayLocked() {
        JSONArray arr = new JSONArray();
        for (String uid : DELETED_UIDS) {
            arr.put(uid);
        }
        return arr.toString();
    }

    private static void schedulePersistLocked() {
        final File target = storeFile();
        if (target == null) {
            return;
        }
        final long gen = PERSIST_GEN.incrementAndGet();
        final boolean empty = DELETED_UIDS.isEmpty();
        final String snapshot = empty ? null : serializeArrayLocked();
        IO_EXECUTOR.execute(() -> {
            synchronized (IO_LOCK) {
                if (gen != PERSIST_GEN.get()) {
                    return;
                }
                if (empty) {
                    deleteFileQuietly(target);
                    return;
                }
                writeAtomicUtf8Locked(target, snapshot);
            }
        });
    }

    private static void writeAtomicUtf8Locked(File target, String content) {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return;
        }
        File tmp = new File(parent, FILE_NAME + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.getFD().sync();
        } catch (IOException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Failed writing deleted moments temp file: " + e.getMessage());
            return;
        }
        if (!tmp.renameTo(target)) {
            if (target.exists() && !target.delete()) {
                LocketPatchesLogger.warn("AntiUnsend", "Failed replacing deleted moments file");
                return;
            }
            if (!tmp.renameTo(target)) {
                LocketPatchesLogger.warn("AntiUnsend", "Failed renaming deleted moments temp file");
            }
        }
    }

    private static void deleteFileQuietly(File file) {
        if (file != null && file.exists() && !file.delete()) {
            LocketPatchesLogger.warn("AntiUnsend", "Failed deleting file: " + file.getName());
        }
    }

    private static String readFileUtf8(File file) {
        if (file == null || file.length() > MAX_STORE_FILE_BYTES) {
            LocketPatchesLogger.warn("AntiUnsend", "Deleted moments file exceeded 4 MiB safety cap");
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                total += n;
                if (total > MAX_STORE_FILE_BYTES) {
                    LocketPatchesLogger.warn("AntiUnsend", "Deleted moments stream exceeded 4 MiB safety cap");
                    return null;
                }
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Failed reading deleted moments file: " + e.getMessage());
            return null;
        }
    }
}
