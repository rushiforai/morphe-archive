package app.patchlab.youtube.net;

import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

/**
 * High-speed HTTPS connection helper for PatchLab YouTube extensions.
 *
 * Prefers YouTube's live CronetEngine (BoringSSL / HTTP/2 / QUIC connection pool) captured by
 * SpoofVideoStreamsHelper with cached reflection handles (zero per-request lookup overhead),
 * and falls back to a cached system TLS SSLSocketFactory with full certificate validation.
 */
public final class PatchLabHttp {
    private static volatile boolean spoofGetterChecked = false;
    private static volatile Method cachedGetCronetMethod = null;
    private static volatile Class<?> cachedEngineClass = null;
    private static volatile Method cachedOpenConnectionMethod = null;
    private static volatile SSLSocketFactory cachedTlsFactory = null;

    private PatchLabHttp() {}

    public static HttpURLConnection openConnection(URL url) throws Exception {
        // 1. Fast-path: use YouTube's live CronetEngine (shared QUIC/HTTP2 pool) via cached reflection.
        try {
            Method getter = resolveCronetGetter();
            if (getter != null) {
                Object engine = getter.invoke(null);
                if (engine != null) {
                    Method openConn = resolveOpenConnection(engine.getClass());
                    if (openConn != null) {
                        Object conn = openConn.invoke(engine, url);
                        if (conn instanceof HttpURLConnection) {
                            return (HttpURLConnection) conn;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Fallback to standard HttpURLConnection with cached system TLS SSLSocketFactory
        //    (preserves TLS session resumption and full platform certificate validation).
        URLConnection raw = url.openConnection();
        if (raw instanceof HttpsURLConnection) {
            SSLSocketFactory sf = getCachedTlsFactory();
            if (sf != null) {
                ((HttpsURLConnection) raw).setSSLSocketFactory(sf);
            }
        }
        return (HttpURLConnection) raw;
    }

    private static Method resolveCronetGetter() {
        if (!spoofGetterChecked) {
            spoofGetterChecked = true;
            try {
                Class<?> spoofCls = Class.forName("app.patchlab.video.SpoofVideoStreamsHelper");
                cachedGetCronetMethod = spoofCls.getMethod("getCronetEngine");
            } catch (Throwable ignored) {
            }
        }
        return cachedGetCronetMethod;
    }

    private static Method resolveOpenConnection(Class<?> engineClass) {
        if (cachedEngineClass == engineClass && cachedOpenConnectionMethod != null) {
            return cachedOpenConnectionMethod;
        }
        try {
            Method m = engineClass.getMethod("openConnection", URL.class);
            cachedOpenConnectionMethod = m;
            cachedEngineClass = engineClass;
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static SSLSocketFactory getCachedTlsFactory() {
        SSLSocketFactory sf = cachedTlsFactory;
        if (sf != null) return sf;
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, null, null);
            sf = sc.getSocketFactory();
            cachedTlsFactory = sf;
            return sf;
        } catch (Throwable ignored) {
            return null;
        }
    }
}