/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.cache;

import android.media.MediaDataSource;
import android.util.Log;

import app.mix.extension.syncforreddit.media.MediaLinks;
import app.morphe.extension.shared.Utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.HttpUrl;

/**
 * Disk cache for inline comment media. Files are downloaded once, either ahead of display or
 * while they play, and read back by the inline player and by Glide.
 */
public final class MediaCache {
    private static final String TAG = "MixSyncMediaCache";
    private static final String DIR = "mix-inline-media";
    private static final String PART = ".part";
    private static final String TYPE = ".type";
    private static final long MAX_BYTES = 64L << 20;
    private static final long MAX_FILE_BYTES = 16L << 20;
    private static final int TIMEOUT_MS = 15_000;

    private static final Map<String, Download> ACTIVE = new HashMap<>();
    private static final ThreadPoolExecutor PREFETCH = new ThreadPoolExecutor(2, 2, 0,
            TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
    private static final ExecutorService ON_DEMAND = Executors.newFixedThreadPool(3);
    private static final Set<String> PINNED = new HashSet<>();

    private MediaCache() {
    }

    /** The complete cached file, or null. */
    public static File cached(String url) {
        String key = key(url);
        if (key == null) return null;
        File file = new File(dir(), name(key));
        if (!file.isFile()) return null;
        file.setLastModified(System.currentTimeMillis());
        return file;
    }

    public static String type(File file) {
        try {
            byte[] bytes = readAll(new File(file.getPath() + TYPE), 256);
            return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException error) {
            return null;
        }
    }

    public static byte[] read(File file) throws IOException {
        return readAll(file, MAX_FILE_BYTES);
    }

    /** Queues a download in the background unless the file is cached or already loading. */
    public static void prefetch(String thread, String url) {
        String key = key(url);
        if (key == null || new File(dir(), name(key)).isFile()) return;
        Download download = start(key, PREFETCH);
        download.thread = thread;
    }

    public static void pin(Set<String> urls) {
        synchronized (ACTIVE) {
            PINNED.clear();
            for (String url : urls) {
                String key = key(url);
                if (key != null) PINNED.add(name(key));
            }
        }
    }

    public static void cancelPrefetch(String thread) {
        synchronized (ACTIVE) {
            for (Download download : new java.util.ArrayList<>(ACTIVE.values())) {
                if (!thread.equals(download.thread) || download.needed || download.running.get()) continue;
                if (!PREFETCH.remove(download)) continue;
                ACTIVE.remove(download.key);
                download.cancel();
            }
            PINNED.clear();
        }
    }

    /**
     * Player input that reads the cached file, or the download as it arrives. Null when the file
     * cannot be cached, so the caller streams it instead.
     */
    public static MediaDataSource source(String url) {
        String key = key(url);
        if (key == null) return null;
        try {
            File file = cached(url);
            if (file != null) return new Source(file, null);
            Download download = start(key, ON_DEMAND);
            download.needed = true;
            return new Source(download.part, download);
        } catch (IOException error) {
            Log.w(TAG, "source failed: " + error.getClass().getSimpleName());
            return null;
        }
    }

    /** A small text page, such as one that names the media file to fetch. */
    public static String fetchText(String url, int maxBytes) throws IOException {
        HttpURLConnection connection = open(url);
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream input = connection.getInputStream()) {
                byte[] bytes = readAll(input, maxBytes);
                return new String(bytes, StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static Download start(String key, ExecutorService executor) {
        synchronized (ACTIVE) {
            Download active = ACTIVE.get(key);
            if (active != null) {
                // A file needed on screen does not wait behind the queued prefetches.
                if (executor == ON_DEMAND) {
                    active.needed = true;
                    if (!active.running.get()) ON_DEMAND.execute(active);
                }
                return active;
            }
            Download download = new Download(key);
            ACTIVE.put(key, download);
            executor.execute(download);
            return download;
        }
    }

    private static String key(String url) {
        HttpUrl parsed = url == null ? null : HttpUrl.parse(url);
        return parsed == null || !parsed.isHttps() ? null : parsed.toString();
    }

    private static String name(String key) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder();
            for (int i = 0; i < 16; i++) name.append(String.format("%02x", hash[i]));
            return name.toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }

    private static File dir() {
        File dir = new File(Utils.getContext().getCacheDir(), DIR);
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setInstanceFollowRedirects(true);
        return connection;
    }

    private static byte[] readAll(File file, long maxBytes) throws IOException {
        if (!file.isFile() || file.length() > maxBytes) return null;
        try (InputStream input = new java.io.FileInputStream(file)) {
            return readAll(input, maxBytes);
        }
    }

    private static byte[] readAll(InputStream input, long maxBytes) throws IOException {
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        int read;
        while ((read = input.read(buffer)) != -1) {
            if (output.size() + read > maxBytes) throw new IOException("too large");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    /** Removes the least recently used files beyond the cache size. */
    private static void trim() {
        File[] files = dir().listFiles(file -> file.isFile()
                && !file.getName().endsWith(PART) && !file.getName().endsWith(TYPE));
        if (files == null) return;
        long total = 0;
        for (File file : files) total += file.length();
        if (total <= MAX_BYTES) return;
        Arrays.sort(files, (left, right) -> Long.compare(left.lastModified(), right.lastModified()));
        for (File file : files) {
            if (total <= MAX_BYTES) break;
            synchronized (ACTIVE) {
                if (PINNED.contains(file.getName())) continue;
            }
            total -= file.length();
            file.delete();
            new File(file.getPath() + TYPE).delete();
        }
    }

    private static final class Download implements Runnable {
        final String key;
        final File part;
        final File done;
        final AtomicBoolean running = new AtomicBoolean();
        volatile String thread;
        volatile boolean needed;
        long written;
        long total = -1;
        boolean finished;
        boolean failed;

        Download(String key) {
            this.key = key;
            done = new File(dir(), name(key));
            part = new File(dir(), name(key) + PART);
            try {
                new FileOutputStream(part).close();
            } catch (IOException error) {
                failed = true;
                finished = true;
            }
        }

        void cancel() {
            synchronized (this) {
                failed = true;
                finished = true;
                notifyAll();
            }
            part.delete();
        }

        @Override public void run() {
            if (finished || !running.compareAndSet(false, true)) return;
            boolean complete = false;
            if (!failed) {
                try {
                    complete = download();
                } catch (IOException | RuntimeException error) {
                    Log.w(TAG, "download failed: " + error.getClass().getSimpleName());
                }
            }
            synchronized (this) {
                failed = !complete;
                finished = true;
                notifyAll();
            }
            synchronized (ACTIVE) {
                ACTIVE.remove(key);
            }
            if (!complete) part.delete();
            else trim();
        }

        private boolean download() throws IOException {
            HttpURLConnection connection = open(key);
            try {
                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK
                        // The address after redirects: imgur.com links answer from i.imgur.com.
                        || MediaLinks.isRemovalNotice(connection.getURL().toString(),
                        connection.getHeaderField("ETag"))) return false;
                long length = connection.getContentLength();
                if (length > MAX_FILE_BYTES) return false;
                synchronized (this) {
                    total = length;
                }
                try (InputStream input = connection.getInputStream();
                     FileOutputStream output = new FileOutputStream(part)) {
                    byte[] buffer = new byte[32 * 1024];
                    int read;
                    long count = 0;
                    while ((read = input.read(buffer)) != -1) {
                        count += read;
                        if (count > MAX_FILE_BYTES) return false;
                        output.write(buffer, 0, read);
                        output.flush();
                        synchronized (this) {
                            written = count;
                            notifyAll();
                        }
                    }
                    if (length >= 0 && count != length) return false;
                    synchronized (this) {
                        total = count;
                    }
                }
                String type = connection.getContentType();
                if (type != null) {
                    try (FileOutputStream output = new FileOutputStream(done.getPath() + TYPE)) {
                        output.write(type.getBytes(StandardCharsets.UTF_8));
                    }
                }
                return part.renameTo(done);
            } finally {
                connection.disconnect();
            }
        }
    }

    /** Reads a file whose bytes may still be arriving, waiting for the part being asked for. */
    private static final class Source extends MediaDataSource {
        private final RandomAccessFile file;
        private final Download download;

        Source(File file, Download download) throws IOException {
            this.file = new RandomAccessFile(file, "r");
            this.download = download;
        }

        @Override public int readAt(long position, byte[] buffer, int offset, int size) throws IOException {
            if (size == 0) return 0;
            long available = file.length();
            if (download != null) {
                synchronized (download) {
                    while (!download.finished && position >= download.written) {
                        try {
                            download.wait();
                        } catch (InterruptedException error) {
                            Thread.currentThread().interrupt();
                            throw new IOException(error);
                        }
                    }
                    if (download.failed) throw new IOException("download failed");
                    available = download.written;
                }
            }
            if (position >= available) return -1;
            int count = (int) Math.min(size, available - position);
            synchronized (file) {
                file.seek(position);
                return file.read(buffer, offset, count);
            }
        }

        @Override public long getSize() throws IOException {
            if (download == null) return file.length();
            synchronized (download) {
                return download.finished && !download.failed ? download.written : download.total;
            }
        }

        @Override public void close() throws IOException {
            file.close();
        }
    }
}
