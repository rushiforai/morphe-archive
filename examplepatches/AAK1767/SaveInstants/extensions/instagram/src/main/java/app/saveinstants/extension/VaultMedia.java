package app.saveinstants.extension;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import app.saveinstants.extension.InstantsVault.Item;

/** Private offline copies. A file becomes visible to the vault only after it is complete. */
final class VaultMedia {
    static final long MIB = 1024L * 1024;
    static final long MAX_VIDEO_BYTES = 128 * MIB;
    private static final Set<String> PENDING = ConcurrentHashMap.newKeySet();
    private static final ThreadPoolExecutor AUTO = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(24), work -> {
                Thread thread = new Thread(work, "SaveInstants-offline");
                thread.setDaemon(true);
                return thread;
            });

    private VaultMedia() {}

    static final class StorageFull extends IOException {
        StorageFull() { super("Offline storage limit reached"); }
    }

    private static final class SizeLimit extends IOException {
        SizeLimit() { super("Media exceeds the size limit"); }
    }

    static long limitBytes() {
        return Long.parseLong(Settings.OFFLINE_LIMIT_MIB.get()) * MIB;
    }

    private static File directory(Context context) {
        return new File(context.getFilesDir(), "save-instants-media");
    }

    private static File file(Context context, String name) {
        if (name == null || !name.matches("instant-[0-9]+\\.(jpg|png|webp|mp4)")) return null;
        return new File(directory(context), name);
    }

    static File offlineFile(Context context, Item item) {
        File file = item == null ? null : file(context, item.offlineName);
        return file != null && file.isFile() && file.length() == item.offlineBytes ? file : null;
    }

    static boolean isVideo(File file) {
        return file != null && file.getName().endsWith(".mp4");
    }

    static boolean hasCompleteCopy(Context context, Item item) {
        File offline = offlineFile(context, item);
        return offline != null && isVideo(offline) == item.isVideo;
    }

    static void discard(Context context, String name) {
        discard(file(context, name));
    }

    static void discard(File file) {
        if (file != null && file.exists() && !file.delete()) {
            Logger.printDebug(() -> "Could not remove an unused offline file");
        }
    }

    static void autoKeep(Context context, Item item) {
        if (hasCompleteCopy(context, item) || !PENDING.add(item.mediaId)) return;
        try {
            AUTO.execute(() -> {
                try {
                    if (Settings.SAVE_INSTANTS.get() && Settings.KEEP_INSTANTS_OFFLINE.get()) keep(context, item);
                } catch (IOException | RuntimeException failure) {
                    Logger.printDebug(() -> "Could not keep an Instant offline: " + failure);
                } finally {
                    PENDING.remove(item.mediaId);
                }
            });
        } catch (RejectedExecutionException busy) {
            PENDING.remove(item.mediaId);
        }
    }

    static void keep(Context context, Item requested) throws IOException {
        InstantsVault.Database db = InstantsVault.Database.get(context);
        Item current = db.item(requested.mediaId);
        if (current == null) throw new IOException("The Instant was removed");
        if (hasCompleteCopy(context, current)) return;

        long available = limitBytes() - db.offlineBytes() + current.offlineBytes;
        if (available <= 0) throw new StorageFull();
        File staged = null;
        try {
            try (InputStream input = openRemote(current.mediaUrl())) {
                staged = stage(context, input, MediaSave.extensionOf(current.mediaUrl(), current.isVideo),
                        Math.min(available, maxBytes(current.isVideo)));
            }
            db.installOffline(current, staged, limitBytes());
        } catch (SizeLimit failure) {
            if (available < maxBytes(current.isVideo)) throw new StorageFull();
            throw failure;
        } finally {
            discard(staged);
        }
    }

    static long maxBytes(boolean video) {
        return video ? MAX_VIDEO_BYTES : PictureFetch.MAX_BYTES;
    }

    static File stage(Context context, InputStream input, String extension, long limit) throws IOException {
        File staged = File.createTempFile("instant-", "." + extension, context.getCacheDir());
        try (OutputStream out = new FileOutputStream(staged)) {
            copy(input, out, limit);
            return staged;
        } catch (IOException | RuntimeException failure) {
            discard(staged);
            throw failure;
        }
    }

    static File promote(Context context, File staged) throws IOException {
        File directory = directory(context);
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Couldn't create offline storage");
        }
        File destination = file(context, staged.getName());
        if (destination == null || destination.exists() || !staged.renameTo(destination)) {
            throw new IOException("Couldn't move the offline copy into the vault");
        }
        return destination;
    }

    static InputStream openRemote(String url) throws IOException {
        if (url == null || url.isEmpty()) throw new IOException("Media is unavailable");
        HttpURLConnection connection = MediaUrls.open(url);
        try {
            return new FilterInputStream(connection.getInputStream()) {
                @Override public void close() throws IOException {
                    try { super.close(); } finally { connection.disconnect(); }
                }
            };
        } catch (IOException | RuntimeException failure) {
            connection.disconnect();
            throw failure;
        }
    }

    static void copy(InputStream input, OutputStream output, long limit) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        long bytes = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            bytes += count;
            if (bytes > limit) throw new SizeLimit();
            output.write(buffer, 0, count);
        }
        if (bytes == 0) throw new IOException("Media is empty");
    }
}
