package net.gtvbox.videoplayer;

import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Vimu rejects an external subtitle whose HTTP answer has no Content-Length ("Subtitle file size out of range: -1"),
 * and the Stremio server's /subtitles.srt?from= route sends none. Instead of that URL, forcedsrt gets a loopback URL of
 * this tiny in-process server: on the first request it fetches the real URL itself (subtitle bytes only, capped), then
 * answers with an explicit Content-Length. While it fetches, Vimu simply waits for the answer, so nothing blocks the
 * UI thread. Any failure (cannot bind, fetch error, timeout, empty, over the cap) answers 302 to the original URL,
 * which is exactly today's behaviour. Fail-soft everywhere: wrap() always returns a usable URL.
 */
final class VimuSubLocal {
    private static final String TAG = "VimuSubLocal";
    static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_ENTRIES = 12;
    private static final long FAIL_TTL_MS = 30000;
    private static final String PATH = "/vsub/";
    /** Total time for one fetch of the real URL; test hook. */
    static volatile int fetchBoundMs = 12000;

    private static final Object LOCK = new Object();
    private static ServerSocket server;
    private static final Map<String, Entry> byToken = new LinkedHashMap<String, Entry>(16, 0.75f, true);
    private static final Map<String, String> tokenByUrl = new HashMap<>();
    private static final SecureRandom RND = new SecureRandom();

    private static final class Entry {
        final String url;
        volatile byte[] bytes;
        volatile long failedAt;

        Entry(String url) {
            this.url = url;
        }
    }

    private VimuSubLocal() {}

    /** The URL to put in forcedsrt for this http(s) subtitle URL: a loopback one when the server runs, else url itself. */
    static String wrap(String url) {
        try {
            if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return url;
            synchronized (LOCK) {
                int port = ensureServer();
                if (port <= 0) {
                    Log.i(TAG, "vimu sub handoff mode=proxy bytes=0 len=unknown (no local server)");
                    return url;
                }
                String prefix = "http://127.0.0.1:" + port + PATH;
                if (url.startsWith(prefix)) return url;
                return prefix + tokenForLocked(url) + ".srt";
            }
        } catch (Throwable t) {
            Log.w(TAG, "wrap", t);
            return url;
        }
    }

    /**
     * Seed prefetched subtitle bytes (RAM only, never disk) for a direct addon URL, e.g. the body
     * Stremio's sub-prefetch already downloaded and handed over in the launch extras. The next
     * request for the wrapped URL is then served from memory with an explicit Content-Length and
     * no network fetch. Unknown, empty or oversize bodies are ignored: the entry still fetches on
     * demand, exactly as today. Fail-soft everywhere.
     */
    static void seed(String url, byte[] body) {
        try {
            if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return;
            if (body == null || body.length == 0 || body.length > MAX_BYTES) return;
            synchronized (LOCK) {
                String token = tokenForLocked(url);
                Entry e = byToken.get(token);
                if (e != null && e.bytes == null) {
                    e.bytes = body;
                    e.failedAt = 0;
                    Log.i(TAG, "vimu sub handoff mode=local-seed bytes=" + body.length + " len=known");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "seed", t);
        }
    }

    /** Token for a source URL, creating the entry (and evicting the eldest) when new. LOCK must be held. */
    private static String tokenForLocked(String url) {
        String token = tokenByUrl.get(url);
        if (token != null) return token;
        byte[] raw = new byte[16];
        RND.nextBytes(raw);
        StringBuilder sb = new StringBuilder();
        for (byte b : raw) sb.append(String.format("%02x", b & 0xff));
        token = sb.toString();
        tokenByUrl.put(url, token);
        byToken.put(token, new Entry(url));
        Iterator<Map.Entry<String, Entry>> it = byToken.entrySet().iterator();
        while (byToken.size() > MAX_ENTRIES && it.hasNext()) {
            Map.Entry<String, Entry> eldest = it.next();
            tokenByUrl.remove(eldest.getValue().url);
            it.remove();
        }
        return token;
    }

    /** The original URL behind a wrapped one (so callers comparing against the addon list still match), else the input. */
    static String original(String url) {
        if (url == null) return null;
        synchronized (LOCK) {
            int i = url.indexOf(PATH);
            if (i < 0 || !url.startsWith("http://127.0.0.1:")) return url;
            String token = url.substring(i + PATH.length());
            if (token.endsWith(".srt")) token = token.substring(0, token.length() - 4);
            Entry e = byToken.get(token);
            return e == null ? url : e.url;
        }
    }

    /** Port of the running server, starting it when needed; 0 when it cannot run. The bind runs on its own thread. */
    private static int ensureServer() {
        if (server != null && !server.isClosed()) return server.getLocalPort();
        final CountDownLatch up = new CountDownLatch(1);
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                ServerSocket ss;
                try {
                    ss = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
                } catch (Throwable e) {
                    Log.w(TAG, "bind", e);
                    up.countDown();
                    return;
                }
                server = ss;
                up.countDown();
                while (!ss.isClosed()) {
                    try {
                        final Socket s = ss.accept();
                        Thread h = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                serve(s);
                            }
                        }, "VimuSubLocal-conn");
                        h.setDaemon(true);
                        h.start();
                    } catch (IOException e) {
                        return;
                    }
                }
            }
        }, "VimuSubLocal");
        t.setDaemon(true);
        t.start();
        try {
            up.await(1000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        return server != null && !server.isClosed() ? server.getLocalPort() : 0;
    }

    /** Test hook: closes the server and forgets every entry. */
    static void reset() {
        synchronized (LOCK) {
            try {
                if (server != null) server.close();
            } catch (IOException ignored) {
                // closing anyway
            }
            server = null;
            byToken.clear();
            tokenByUrl.clear();
        }
    }

    private static void serve(Socket s) {
        try {
            s.setSoTimeout(10000);
            InputStream in = s.getInputStream();
            ByteArrayOutputStream head = new ByteArrayOutputStream();
            int b, tail = 0;
            while (head.size() < 8192 && (b = in.read()) >= 0) {
                head.write(b);
                tail = b == '\n' ? tail + 1 : (b == '\r' ? tail : 0);
                if (tail == 2) break;
            }
            String[] line = new String(head.toByteArray(), "ISO-8859-1").split("\r?\n")[0].split(" ");
            boolean headOnly = line.length > 1 && "HEAD".equals(line[0]);
            Entry e = null;
            if (line.length > 1 && ("GET".equals(line[0]) || headOnly) && line[1].startsWith(PATH)) {
                String token = line[1].substring(PATH.length());
                int dot = token.indexOf('.');
                if (dot >= 0) token = token.substring(0, dot);
                synchronized (LOCK) {
                    e = byToken.get(token);
                }
            }
            OutputStream out = s.getOutputStream();
            if (e == null) {
                out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".getBytes("ISO-8859-1"));
            } else {
                byte[] body = load(e);
                if (body == null) {
                    out.write(("HTTP/1.1 302 Found\r\nLocation: " + e.url
                            + "\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes("ISO-8859-1"));
                } else {
                    out.write(("HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=utf-8\r\nContent-Length: " + body.length
                            + "\r\nConnection: close\r\n\r\n").getBytes("ISO-8859-1"));
                    if (!headOnly) out.write(body);
                }
            }
            out.flush();
        } catch (Throwable t) {
            Log.w(TAG, "serve", t);
        } finally {
            try {
                s.close();
            } catch (IOException ignored) {
                // done
            }
        }
    }

    /** The subtitle bytes for an entry: cached, else fetched now (one fetch at a time per entry); null on any failure. */
    private static byte[] load(Entry e) {
        synchronized (e) {
            if (e.bytes != null) return e.bytes;
            if (e.failedAt != 0 && System.currentTimeMillis() - e.failedAt < FAIL_TTL_MS) return null;
            byte[] got = fetch(e.url, fetchBoundMs);
            if (got == null && e.bytes != null) return e.bytes; // seeded while fetching: the failure is stale
            if (got == null) {
                e.failedAt = System.currentTimeMillis();
                Log.i(TAG, "vimu sub handoff mode=proxy bytes=0 len=unknown");
            } else {
                e.bytes = got;
                e.failedAt = 0;
                Log.i(TAG, "vimu sub handoff mode=local bytes=" + got.length + " len=known");
            }
            return got;
        }
    }

    /** Subtitle bytes of url within boundMs: 200 only, 1..MAX_BYTES bytes; null otherwise. */
    static byte[] fetch(String url, int boundMs) {
        HttpURLConnection c = null;
        try {
            long deadline = System.currentTimeMillis() + boundMs;
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(Math.min(boundMs, 3000));
            c.setReadTimeout(boundMs);
            if (c.getResponseCode() != 200) return null;
            if (c.getContentLength() > MAX_BYTES) return null;
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BYTES || System.currentTimeMillis() > deadline) return null;
            }
            return out.size() == 0 ? null : out.toByteArray();
        } catch (Throwable t) {
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
