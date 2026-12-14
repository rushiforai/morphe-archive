package oto.online;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.ParcelFileDescriptor;
import android.os.ProxyFileDescriptorCallback;
import android.os.SystemClock;
import android.os.storage.StorageManager;
import android.provider.OpenableColumns;
import android.system.ErrnoException;
import android.system.OsConstants;
import android.util.LruCache;
import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import oto.catalog.OnlineSource;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;

public final class YouTubeAudioProvider extends ContentProvider {
    private static final int BLOCK_SIZE = 512 * 1024;
    private static final int BLOCK_COUNT = 8;
    private static final Pattern RANGE = Pattern.compile("bytes (\\d+)-(\\d+)/(\\d+)");
    private static final int LOOKAHEAD = 2;
    private static final long STREAM_CACHE_MS = 5 * 60 * 1000;
    private static final StreamResolver<AudioStreamInfo> STREAMS = new StreamResolver<>(Executors.newFixedThreadPool(2),
            YouTubeAudioProvider::resolveStreams, SystemClock::elapsedRealtime, STREAM_CACHE_MS, 12);
    private static final ExecutorService PREFETCH = Executors.newFixedThreadPool(4);
    private static final AtomicInteger READ_INDEX = new AtomicInteger();
    private final Handler[] reads = new Handler[2];

    @Override public boolean onCreate() {
        OnlineQueueState.initialize(getContext());
        for (int i = 0; i < reads.length; i++) {
            HandlerThread thread = new HandlerThread("Oto YouTube audio " + i);
            thread.start();
            reads[i] = new Handler(thread.getLooper());
        }
        return true;
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) {
            throw new FileNotFoundException("Brano online assente dalla coda");
        }
        try {
            for (AudioStreamInfo stream : sources(uri)) {
                try {
                    RangeFile audio = new RangeFile(stream.url);
                    StorageManager storage = getContext().getSystemService(StorageManager.class);
                    try {
                        Handler handler = reads[Math.floorMod(READ_INDEX.getAndIncrement(), reads.length)];
                        ParcelFileDescriptor file = storage.openProxyFileDescriptor(ParcelFileDescriptor.MODE_READ_ONLY, audio, handler);
                        OnlineAudioInfo.selected(uri, stream);
                        return file;
                    } catch (IOException | RuntimeException error) {
                        audio.onRelease();
                        throw error;
                    }
                } catch (IOException ignored) {
                    // The same recording may have another compatible audio rendition.
                }
            }
        } catch (IOException | RuntimeException | LinkageError error) {
            android.util.Log.d("OtoOnline", "Sorgente YouTube non disponibile: " + error.getClass().getSimpleName());
        }
        throw new FileNotFoundException("L’audio di YouTube non è disponibile");
    }

    static List<AudioStreamInfo> sources(Uri uri) throws IOException {
        String video = OnlineSource.videoId(uri.toString());
        if (video == null) throw new FileNotFoundException("Identificatore YouTube Music non valido");
        return STREAMS.resolve(video);
    }

    private static List<AudioStreamInfo> resolveStreams(String video) throws IOException {
        try {
            return YouTubeMusic.streams("https://www.youtube.com/watch?v=" + video);
        } catch (ExtractionException | RuntimeException | LinkageError error) {
            throw new IOException("Sorgente YouTube non disponibile", error);
        }
    }

    static void warm(Uri uri) {
        String video = OnlineSource.videoId(uri.toString());
        if (video != null) STREAMS.warm(video);
    }

    static void invalidate(Uri uri) {
        String video = OnlineSource.videoId(uri.toString());
        if (video != null) {
            STREAMS.invalidate(video);
            OnlineAudioInfo.selected(uri, null);
        }
    }

    @Override public String getType(Uri uri) { return "audio/mp4"; }

    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
                                  String sortOrder) {
        String id = OnlineSource.videoId(uri.toString());
        String[] columns = projection == null
                ? new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE} : projection;
        MatrixCursor cursor = new MatrixCursor(columns);
        if (id != null) {
            Object[] row = new Object[columns.length];
            for (int i = 0; i < columns.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) row[i] = id + ".m4a";
            }
            cursor.addRow(row);
        }
        return cursor;
    }

    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) {
        throw new UnsupportedOperationException();
    }

    private static final class RangeFile extends ProxyFileDescriptorCallback {
        private final String stream;
        private final long size;
        private final LruCache<Long, byte[]> blocks = new LruCache<>(BLOCK_COUNT);
        private final Map<Long, Future<byte[]>> pending = new HashMap<>();
        private long lastKey = 0;

        RangeFile(String stream) throws IOException {
            this.stream = stream;
            Block first = load(this.stream, 0, BLOCK_SIZE - 1);
            size = first.total;
            blocks.put(0L, first.data);
            prefetch(0);
        }

        @Override public long onGetSize() { return size; }

        @Override public int onRead(long offset, int requested, byte[] output) throws ErrnoException {
            if (offset >= size) return 0;
            int count = (int) Math.min(Math.min(requested, output.length), size - offset);
            int copied = 0;
            try {
                while (copied < count) {
                    long key = offset / BLOCK_SIZE;
                    int inBlock = (int) (offset % BLOCK_SIZE);
                    byte[] data = blocks.get(key);
                    if (data == null) {
                        data = readBlock(key);
                        blocks.put(key, data);
                    }
                    if (lastKey != key) prefetch(key);
                    int length = Math.min(count - copied, data.length - inBlock);
                    if (length <= 0) throw new EOFException("Blocco audio incompleto");
                    System.arraycopy(data, inBlock, output, copied, length);
                    copied += length;
                    offset += length;
                }
                return copied;
            } catch (IOException error) {
                throw new ErrnoException("YouTube range", OsConstants.EIO, error);
            }
        }

        private byte[] readBlock(long key) throws IOException {
            Future<byte[]> read = pending.remove(key);
            if (read == null) return fetchBlock(key);
            try {
                return read.get();
            } catch (ExecutionException error) {
                return fetchBlock(key);
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IOException("Lettura audio interrotta", error);
            }
        }

        private byte[] fetchBlock(long key) throws IOException {
            long start = key * BLOCK_SIZE;
            Block block = load(stream, start, start + (Math.min(BLOCK_SIZE, size - start) - 1));
            if (block.total != size) throw new IOException("Lo stream audio è cambiato");
            return block.data;
        }

        private void prefetch(long current) {
            lastKey = current;
            pending.entrySet().removeIf(entry -> {
                if (entry.getKey() > current && entry.getKey() <= current + LOOKAHEAD) return false;
                entry.getValue().cancel(true);
                return true;
            });
            long lastBlock = (size - 1) / BLOCK_SIZE;
            for (long key = current + 1; key <= Math.min(current + LOOKAHEAD, lastBlock); key++) {
                if (blocks.get(key) == null) pending.computeIfAbsent(key, next -> PREFETCH.submit(() -> fetchBlock(next)));
            }
        }

        @Override public void onRelease() {
            for (Future<byte[]> read : pending.values()) read.cancel(true);
            pending.clear();
            blocks.evictAll();
        }
    }

    private static Block load(String stream, long from, long to) throws IOException {
        HttpURLConnection connection = YouTubeMusic.connect(stream);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept-Encoding", "identity");
        connection.setRequestProperty("Range", "bytes=" + from + "-" + to);
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_PARTIAL) {
                throw new IOException("Lo stream non accetta letture parziali");
            }
            String header = connection.getHeaderField("Content-Range");
            Matcher range = RANGE.matcher(header == null ? "" : header);
            if (!range.matches()) throw new IOException("Range non valido");
            long start = rangeNumber(range.group(1));
            long end = rangeNumber(range.group(2));
            long total = rangeNumber(range.group(3));
            if (start != from) throw new IOException("Range non valido");
            if (total <= from || end != Math.min(to, total - 1)) throw new IOException("Lunghezza non valida");
            byte[] data = new byte[(int) (end - from + 1)];
            try (InputStream input = connection.getInputStream()) {
                for (int read = 0; read < data.length;) {
                    if (Thread.currentThread().isInterrupted()) throw new IOException("Lettura audio interrotta");
                    int count = input.read(data, read, data.length - read);
                    if (count < 0) throw new EOFException("Risposta audio troncata");
                    read += count;
                }
            }
            return new Block(total, data);
        } finally {
            connection.disconnect();
        }
    }

    private static long rangeNumber(String value) throws IOException {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException malformed) {
            throw new IOException("Range non valido", malformed);
        }
    }

    private static final class Block {
        final long total;
        final byte[] data;

        Block(long total, byte[] data) {
            this.total = total;
            this.data = data;
        }
    }
}
