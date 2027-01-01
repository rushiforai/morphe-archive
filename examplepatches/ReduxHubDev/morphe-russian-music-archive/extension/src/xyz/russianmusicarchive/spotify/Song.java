package xyz.russianmusicarchive.spotify;

import android.media.MediaDataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Песня кусками по сети. Обложку в начале mp3 пропускаем: она весит сотни килобайт и задерживает старт.
 */
final class Song extends MediaDataSource {
    static final int HEAD = 65536;
    private static final int BLOCK = 128 * 1024;
    private static final int AHEAD = 4;
    private static final int KEEP = 96;
    private static final int TRIES = 3;

    private final String url;
    private final long skip;
    private final long size;
    private final ExecutorService ahead = Executors.newFixedThreadPool(2);
    private final Map<Long, Object> locks = new ConcurrentHashMap<>();
    private final Set<Long> queued = ConcurrentHashMap.newKeySet();
    private final Map<Long, byte[]> blocks = Collections.synchronizedMap(new LinkedHashMap<Long, byte[]>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, byte[]> eldest) {
            return size() > KEEP;
        }
    });
    private volatile boolean closed;

    private Song(String url, long skip, long size) {
        this.url = url;
        this.skip = skip;
        this.size = size;
    }

    /** Ошибка, если сервер не отдал первые 64 КБ: оборванный Cloudflare в России столько не отдаёт. */
    static Song open(String url) throws IOException {
        long[] total = new long[1];
        byte[] head = get(url, 0, HEAD, total);
        if (head.length < HEAD || total[0] <= HEAD) throw new IOException("звук оборван");
        long skip = tag(head);
        return new Song(url, skip < total[0] ? skip : 0, total[0] - (skip < total[0] ? skip : 0));
    }

    /** Плеер на старте читает начало и самый конец: качаем их сразу и вместе. */
    void warm() {
        preload(0);
        preload((size - 1) / BLOCK);
    }

    /** Длина ID3v2 вместе с заголовком. */
    static long tag(byte[] h) {
        if (h.length < 10 || h[0] != 'I' || h[1] != 'D' || h[2] != '3') return 0;
        long body = (h[6] & 127L) << 21 | (h[7] & 127L) << 14 | (h[8] & 127L) << 7 | (h[9] & 127L);
        return 10 + body + ((h[5] & 16) != 0 ? 10 : 0);
    }

    @Override
    public int readAt(long position, byte[] buffer, int offset, int length) throws IOException {
        if (position >= size) return -1;
        long index = position / BLOCK;
        byte[] block = block(index);
        for (long next = index + 1; next <= index + AHEAD && next * BLOCK < size; next++) preload(next);
        int from = (int) (position - index * BLOCK);
        int n = Math.min(length, block.length - from);
        System.arraycopy(block, from, buffer, offset, n);
        return n;
    }

    private void preload(long index) {
        if (closed || blocks.containsKey(index) || !queued.add(index)) return;
        try {
            ahead.execute(() -> {
                try {
                    block(index);
                } catch (IOException ignored) {
                    // Не вышло заранее: скачаем, когда дойдёт очередь.
                } finally {
                    queued.remove(index);
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            // Песню уже закрыли.
        }
    }

    private byte[] block(long index) throws IOException {
        synchronized (locks.computeIfAbsent(index, i -> new Object())) {
            byte[] ready = blocks.get(index);
            if (ready != null) return ready;
            long from = index * BLOCK;
            int length = (int) Math.min(BLOCK, size - from);
            for (int i = 1; ; i++) {
                if (closed) throw new IOException("закрыто");
                try {
                    byte[] data = get(url, skip + from, length, null);
                    if (data.length != length) throw new IOException("кусок оборван");
                    blocks.put(index, data);
                    return data;
                } catch (IOException e) {
                    if (i == TRIES) throw e;
                }
            }
        }
    }

    @Override
    public long getSize() {
        return size;
    }

    @Override
    public void close() {
        closed = true;
        ahead.shutdownNow();
        blocks.clear();
    }

    /** length = 0: весь ответ, но не больше мегабайта. */
    static byte[] get(String url, long from, int length, long[] total) throws IOException {
        HttpURLConnection http = (HttpURLConnection) new URL(url).openConnection();
        http.setConnectTimeout(5000);
        http.setReadTimeout(5000);
        http.setUseCaches(false);
        if (length > 0) http.setRequestProperty("Range", "bytes=" + from + "-" + (from + length - 1));
        int code = http.getResponseCode();
        if (code != (length > 0 ? 206 : 200)) {
            http.disconnect();
            throw new IOException("HTTP " + code);
        }
        if (total != null) {
            String range = http.getHeaderField("Content-Range");
            total[0] = range == null ? 0 : Long.parseLong(range.substring(range.indexOf('/') + 1));
        }
        int limit = length > 0 ? length : 1 << 20;
        ByteArrayOutputStream out = new ByteArrayOutputStream(length > 0 ? length : 4096);
        byte[] part = new byte[16384];
        // Поток закрываем, соединение нет: следующий кусок пойдёт по нему же.
        try (InputStream in = http.getInputStream()) {
            for (int n; out.size() < limit && (n = in.read(part, 0, Math.min(part.length, limit - out.size()))) > 0; ) out.write(part, 0, n);
            if (length > 0) in.read();
        }
        return out.toByteArray();
    }
}
