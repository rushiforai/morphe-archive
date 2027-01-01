/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.reddit;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public final class ArchiveResponseCache {
    /** Archive API replies and Wayback lookups. */
    public static final ArchiveResponseCache RESPONSES = new ArchiveResponseCache(
            "mix_archive_responses", false, 25L << 20, 4 << 20);
    /** Files replayed from the Wayback Machine, kept in the app's disposable cache. */
    public static final ArchiveResponseCache FILES = new ArchiveResponseCache(
            "mix_wayback_files", true, 96L << 20, 16 << 20);

    private static final long TTL_MS = TimeUnit.HOURS.toMillis(1);
    private static volatile Context context;

    private final String directoryName;
    private final boolean disposable;
    private final long maxBytes;
    private final int maxEntryBytes;

    private ArchiveResponseCache(String directoryName, boolean disposable, long maxBytes, int maxEntryBytes) {
        this.directoryName = directoryName;
        this.disposable = disposable;
        this.maxBytes = maxBytes;
        this.maxEntryBytes = maxEntryBytes;
    }

    public static void initialize(Context appContext) {
        context = appContext.getApplicationContext();
        ArchiveRecords.initialize(context);
    }

    static Context appContext() {
        return context;
    }

    public int maxEntryBytes() {
        return maxEntryBytes;
    }

    public synchronized byte[] get(String url) {
        try {
            File file = fileFor(url);
            if (!file.exists()) return null;
            try (DataInputStream input = new DataInputStream(new AtomicFile(file).openRead())) {
                long expiresAt = input.readLong();
                int size = input.readInt();
                if (expiresAt <= System.currentTimeMillis() || size < 0 || size > maxEntryBytes) {
                    remove(file);
                    return null;
                }
                byte[] body = new byte[size];
                input.readFully(body);
                if (!file.setLastModified(System.currentTimeMillis())) {
                    Log.w("MixArchive", "Could not update archive cache recency");
                }
                return body;
            } catch (IOException error) {
                Log.w("MixArchive", "Archive cache read failed", error);
                remove(file);
            }
        } catch (IOException error) {
            Log.w("MixArchive", "Archive cache unavailable", error);
        }
        return null;
    }

    public synchronized void put(String url, byte[] body) {
        put(url, body, TTL_MS);
    }

    public synchronized void put(String url, byte[] body, long ttlMs) {
        if (body == null || body.length > maxEntryBytes) return;
        try {
            File file = fileFor(url);
            AtomicFile atomic = new AtomicFile(file);
            FileOutputStream stream = null;
            try {
                stream = atomic.startWrite();
                DataOutputStream output = new DataOutputStream(stream);
                output.writeLong(System.currentTimeMillis() + ttlMs);
                output.writeInt(body.length);
                output.write(body);
                output.flush();
                atomic.finishWrite(stream);
            } catch (IOException error) {
                if (stream != null) atomic.failWrite(stream);
                throw error;
            }
            trim(file.getParentFile());
        } catch (IOException error) {
            Log.w("MixArchive", "Archive cache write failed", error);
        }
    }

    private File fileFor(String url) throws IOException {
        Context appContext = context;
        if (appContext == null) throw new IOException("Archive cache not initialized");
        File root = disposable ? appContext.getCacheDir() : appContext.getFilesDir();
        File directory = new File(root, directoryName);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Cannot create archive cache directory");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(url.getBytes(StandardCharsets.UTF_8));
            char[] hex = "0123456789abcdef".toCharArray();
            StringBuilder name = new StringBuilder(digest.length * 2 + 6);
            for (byte value : digest) {
                name.append(hex[(value & 0xff) >>> 4]).append(hex[value & 0x0f]);
            }
            return new File(directory, name.append(".cache").toString());
        } catch (NoSuchAlgorithmException error) {
            throw new IOException("SHA-256 unavailable", error);
        }
    }

    private void trim(File directory) throws IOException {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".cache"));
        if (files == null) throw new IOException("Cannot list archive cache directory");
        Arrays.sort(files, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        long bytes = 0;
        for (File file : files) bytes += file.length();
        for (File file : files) {
            if (bytes <= maxBytes) break;
            long size = file.length();
            if (!file.delete()) throw new IOException("Cannot evict archive cache entry");
            bytes -= size;
        }
    }

    private static void remove(File file) {
        if (!file.delete() && file.exists()) {
            Log.w("MixArchive", "Could not remove invalid archive cache entry");
        }
    }
}
