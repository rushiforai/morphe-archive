package app.pcx.ext;

import android.os.SystemClock;
import android.util.Log;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * In-memory response cache for read-only catalogue requests, the last application interceptor of every OkHttpClient the app builds (added in
 * OkHttpClient(Builder), so it sees the final request with the auth, banner and language headers). Only the allow-listed paths below are touched;
 * every other request passes through unchanged. Fresh for 30 s (no network), then served stale for up to 5 min while one background call
 * refreshes it; older entries are dropped. Key: method + URL + SHA-256 of the body + all request headers except tracing ids, so the
 * Authorization token (account), Site-Banner, Accept-Language and the store / cart / pcId fields in the URL or body all separate entries.
 * Memory only, LRU, at most 200 entries / 8 MB. Only HTTP 200 bodies of 1 B - 2 MB are kept.
 */
public final class PcxCache implements Yu.B {
    private static final String TAG = "PCXCACHE";
    static final PcxCache INSTANCE = new PcxCache();
    static final long FRESH_MS = 30_000, STALE_MS = 300_000;
    static final int MAX_ENTRIES = 200, MAX_BYTES = 8 << 20, MAX_BODY = 2 << 20, MAX_REQUEST = 64 << 10;
    private static final String API = "(?:/[^/?#]+)*/pcx-bff/api/v[0-9]/";
    /** GET product details: pcx-bff/api/v1/products/{productCode}; product codes start with a digit (20662893_EA). */
    private static final Pattern GET_OK = Pattern.compile(API + "products/[0-9][0-9A-Za-z_]*");
    /** POST reads: search (v1, v2), category listing (v1), listing page (v2), home page (homepage, slug/homepage-refresh). */
    private static final Pattern POST_OK = Pattern.compile(API + "(?:products/search|products/category/listing|listingPage/[^/]+|homepage|slug/homepage-refresh)");

    private static final class Entry {
        byte[] body; Yu.D type; Yu.I proto; String msg; int code; Yu.x headers; long at, refreshAt;
    }

    private static final LinkedHashMap<String, Entry> MAP = new LinkedHashMap<>(64, 0.75f, true);
    private static long bytes;
    private static final HashSet<String> INFLIGHT = new HashSet<>();
    private static final ThreadLocal<Boolean> REFRESH = new ThreadLocal<>();
    private static final ThreadPoolExecutor EXEC = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(16),
        new ThreadFactory() {
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "pcx-cache");
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY + 1);
                return t;
            }
        });

    static {
        EXEC.allowCoreThreadTimeOut(true);
    }

    private PcxCache() {}

    /** Hook: first instruction of OkHttpClient(Builder). Appends the cache once per builder (a copied builder already holds it). */
    public static void attach(Object builder) {
        try {
            ArrayList list = ((Yu.G) builder).c;
            if (!list.contains(INSTANCE)) list.add(INSTANCE);
        } catch (Throwable ignored) {
        }
    }

    @Override public Yu.S intercept(Yu.A a) {
        dv.e chain = (dv.e) a;
        Yu.K req = chain.e;
        String key;
        try {
            key = key(req);
        } catch (Throwable t) {
            key = null;
        }
        if (key == null) return chain.b(req);
        String path = path(req.a.toString());
        long now = SystemClock.elapsedRealtime();
        if (REFRESH.get() == null) {
            Entry e = get(key, now);
            if (e != null) {
                long age = now - e.at;
                if (age > FRESH_MS && now - e.refreshAt > FRESH_MS) {
                    e.refreshAt = now;
                    refresh(key, chain.a);
                }
                try {
                    Yu.S r = serve(e, req);
                    Log.d(TAG, (age > FRESH_MS ? "stale " : "hit ") + path + " age=" + age);
                    return r;
                } catch (Throwable t) {
                    Log.d(TAG, "serve failed " + path + " " + t);
                }
            }
        }
        Yu.S r = chain.b(req);
        store(key, r, now, path);
        return r;
    }

    /** Null unless the request is an allow-listed catalogue read. */
    static String key(Yu.K req) throws Exception {
        String url = req.a.toString();
        if (!url.startsWith("https://")) return null;
        String path = path(url);
        boolean get = "GET".equals(req.b);
        if (get ? !GET_OK.matcher(path).matches() : !"POST".equals(req.b) || !POST_OK.matcher(path).matches()) return null;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update((req.b + "\n" + url + "\n").getBytes("UTF-8"));
        Yu.P body = req.d;
        if (!get) {
            if (body == null || body.isOneShot() || body.isDuplex()) return null;
            qv.k buf = newBuffer();
            body.writeTo(buf);
            if (buf.b > MAX_REQUEST) return null;
            md.update(buf.i0());
        } else if (body != null) {
            return null;
        }
        String[] h = req.c != null ? req.c.a : null;
        ArrayList<String> hs = new ArrayList<>();
        if (h != null) {
            for (int i = 0; i + 1 < h.length; i += 2) {
                String n = h[i].toLowerCase(java.util.Locale.ROOT);
                if (n.equals("traceparent") || n.equals("tracestate") || n.equals("baggage") || n.equals("b3") || n.startsWith("x-b3-")
                    || n.equals("x-request-id") || n.equals("x-correlation-id") || n.startsWith("x-datadog-") || n.equals("newrelic")) continue;
                hs.add(n + ":" + h[i + 1]);
            }
        }
        Collections.sort(hs);
        for (String s : hs) md.update(("\n" + s).getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder(64);
        for (byte b : md.digest()) sb.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
        return sb.toString();
    }

    private static String path(String url) {
        int s = url.indexOf("://");
        int p = s < 0 ? -1 : url.indexOf('/', s + 3);
        if (p < 0) return "/";
        int q = url.indexOf('?', p);
        int f = url.indexOf('#', p);
        int end = q < 0 ? (f < 0 ? url.length() : f) : (f < 0 ? q : Math.min(q, f));
        return url.substring(p, end);
    }

    private static synchronized Entry get(String key, long now) {
        Entry e = MAP.get(key);
        if (e != null && now - e.at > STALE_MS) {
            MAP.remove(key);
            bytes -= e.body.length;
            return null;
        }
        return e;
    }

    private static void store(String key, Yu.S r, long now, String path) {
        try {
            if (r == null || r.d != 200 || r.g == null) return;
            if (r.f != null && r.f.a != null) {
                String[] h = r.f.a;
                for (int i = 0; i + 1 < h.length; i += 2) {
                    if ("cache-control".equalsIgnoreCase(h[i]) && h[i + 1] != null && h[i + 1].toLowerCase(java.util.Locale.ROOT).contains("no-store")) return;
                }
            }
            byte[] b = r.u(MAX_BODY + 1L).a();
            if (b == null || b.length == 0 || b.length > MAX_BODY) return;
            Entry e = new Entry();
            e.body = b;
            e.type = r.g.n();
            e.proto = r.b;
            e.msg = r.c == null ? "" : r.c;
            e.code = r.d;
            e.headers = r.f;
            e.at = now;
            e.refreshAt = now;
            synchronized (PcxCache.class) {
                Entry old = MAP.put(key, e);
                if (old != null) bytes -= old.body.length;
                bytes += b.length;
                Iterator<Map.Entry<String, Entry>> it = MAP.entrySet().iterator();
                while ((bytes > MAX_BYTES || MAP.size() > MAX_ENTRIES) && it.hasNext()) {
                    bytes -= it.next().getValue().body.length;
                    it.remove();
                }
            }
            Log.d(TAG, "store " + path + " " + b.length + " B" + (REFRESH.get() != null ? " (refresh)" : ""));
        } catch (Throwable t) {
            Log.d(TAG, "store failed " + path + " " + t);
        }
    }

    /** A new response for this request with the cached status, headers and a fresh copy of the body. */
    private static Yu.S serve(Entry e, Yu.K req) throws Exception {
        qv.k buf = newBuffer();
        buf.write(e.body);
        long t = System.currentTimeMillis();
        return new Yu.S(req, e.proto, e.msg, e.code, null, e.headers, new Yu.U(e.type, e.body.length, buf), null, null, null, t, t, null);
    }

    private static volatile java.lang.reflect.Method emptyBody;

    /** A new empty okio Buffer. R8 removed Buffer's constructor (the app writes new-instance + Object.<init>), so it is taken from an empty body of Yu.u.e(""), the factory the app's own interceptors use. */
    private static qv.k newBuffer() throws Exception {
        java.lang.reflect.Method m = emptyBody;
        if (m == null) {
            m = Class.forName("Yu.u").getDeclaredMethod("e", String.class);
            m.setAccessible(true);
            emptyBody = m;
        }
        return (qv.k) ((Yu.U) m.invoke(null, "")).s();
    }

    /** One background call per key: the same client and the call's original request (before the other interceptors added headers). */
    private static void refresh(final String key, cv.j call) {
        final Yu.H client;
        final Yu.K orig;
        try {
            client = call.a;
            orig = call.b;
        } catch (Throwable t) {
            return;
        }
        if (client == null || orig == null) return;
        synchronized (INFLIGHT) {
            if (!INFLIGHT.add(key)) return;
        }
        try {
            EXEC.execute(new Runnable() {
                @Override public void run() {
                    Yu.S r = null;
                    REFRESH.set(Boolean.TRUE);
                    try {
                        r = new cv.j(client, orig, false).execute();
                    } catch (Throwable t) {
                        Log.d(TAG, "refresh failed " + t);
                    } finally {
                        REFRESH.remove();
                        synchronized (INFLIGHT) { INFLIGHT.remove(key); }
                        try {
                            if (r != null) r.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            });
        } catch (Throwable t) {
            synchronized (INFLIGHT) { INFLIGHT.remove(key); }
        }
    }
}
