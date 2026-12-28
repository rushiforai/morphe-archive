package io.github.osamudazai666.skipintro;

import android.media.MediaDataSource;
import android.net.ConnectivityManager;
import android.os.SystemClock;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A seekable view of the current progressive file. Never hand a URL to a system extractor. */
final class AudioSource extends MediaDataSource {
    private static final int BLOCK = 256 * 1024;
    private static final int MAX_REQUESTS = 192; // 48 MiB, including probes, seeks and repeated reads.
    private static final Pattern RANGE = Pattern.compile("bytes (\\d+)-(\\d+)/(\\d+)");
    private final Map<Long, byte[]> blocks = new LinkedHashMap<>(8, .75f, true);
    private final URL url;
    private final ConnectivityManager network;
    private final long deadline = SystemClock.elapsedRealtime() + 45000;
    private long length = -1;
    private int requests;
    private String version;
    private volatile boolean closed;

    AudioSource(String address, ConnectivityManager network) throws IOException {
        if (address == null || address.length() > 8192) throw new IOException();
        url = new URL(address);
        if (!("https".equals(url.getProtocol()) || "http".equals(url.getProtocol()))
            || url.getHost().isEmpty() || url.getUserInfo() != null || url.getRef() != null) throw new IOException();
        this.network = network;
    }

    void check() throws InterruptedIOException {
        if (closed || Thread.currentThread().isInterrupted() || SystemClock.elapsedRealtime() >= deadline)
            throw new InterruptedIOException();
    }

    // Drain the codec before a long, high-bitrate file exhausts the budget. A complete
    // opening within the decoded prefix can still match. A cut-off match is discarded.
    boolean nearLimit() {
        return requests >= MAX_REQUESTS - 2 || SystemClock.elapsedRealtime() >= deadline - 1000;
    }

    @Override public synchronized long getSize() throws IOException {
        check();
        if (length < 0) block(0);
        return length;
    }

    @Override public synchronized int readAt(long position, byte[] dst, int offset, int size) throws IOException {
        check();
        if (position < 0 || size < 0 || offset < 0 || size > dst.length - offset) throw new IOException();
        if (size == 0) return 0;
        if (position >= getSize()) return -1;
        int read = 0;
        while (read < size && position < length) {
            int inside = (int) (position % BLOCK);
            byte[] data = block(position - inside);
            int n = Math.min(size - read, data.length - inside);
            System.arraycopy(data, inside, dst, offset + read, n);
            read += n;
            position += n;
        }
        return read;
    }

    private byte[] block(long start) throws IOException {
        check();
        byte[] cached = blocks.get(start);
        if (cached != null) return cached;
        HttpURLConnection conn = null;
        try {
            if (++requests > MAX_REQUESTS || network == null || network.isActiveNetworkMetered()) throw new IOException();
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setUseCaches(false);
            conn.setConnectTimeout(3500);
            conn.setReadTimeout(3500);
            conn.setRequestProperty("Accept-Encoding", "identity");
            conn.setRequestProperty("Range", "bytes=" + start + "-" + (start + BLOCK - 1));
            if (conn.getResponseCode() != 206) throw new IOException();
            String encoding = conn.getContentEncoding();
            if (encoding != null && !"identity".equalsIgnoreCase(encoding)) throw new IOException();
            Matcher range = RANGE.matcher(String.valueOf(conn.getHeaderField("Content-Range")));
            if (!range.matches()) throw new IOException();
            long total = Long.parseLong(range.group(3));
            String tag = conn.getHeaderField("ETag");
            if (tag == null) tag = conn.getHeaderField("Last-Modified");
            if (total <= start || total > (1L << 42) || Long.parseLong(range.group(1)) != start
                || Long.parseLong(range.group(2)) != Math.min(total, start + BLOCK) - 1
                || (length >= 0 && (total != length || !java.util.Objects.equals(tag, version)))) throw new IOException();
            length = total;
            version = tag;
            int size = (int) Math.min(total - start, BLOCK);
            if (conn.getContentLength() >= 0 && conn.getContentLength() != size) throw new IOException();
            byte[] bytes = new byte[size];
            try (InputStream input = conn.getInputStream()) {
                for (int at = 0; at < size;) {
                    check();
                    int n = input.read(bytes, at, size - at);
                    if (n <= 0) throw new EOFException();
                    at += n;
                }
            }
            if (blocks.size() >= 8) blocks.remove(blocks.keySet().iterator().next());
            blocks.put(start, bytes);
            return bytes;
        } catch (IOException | RuntimeException ex) {
            // MediaExtractor can report a data source failure as end of stream.
            closed = true;
            throw new IOException();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** Reject manifests and unrelated content before opening a decoder. */
    boolean supported() throws IOException {
        byte[] bytes = block(0);
        return bytes.length >= 12 && ((bytes[0] & 255) == 0x1a && (bytes[1] & 255) == 0x45
            && (bytes[2] & 255) == 0xdf && (bytes[3] & 255) == 0xa3
            || bytes[4] == 'f' && bytes[5] == 't' && bytes[6] == 'y' && bytes[7] == 'p');
    }

    @Override public void close() {
        closed = true;
    }
}
