package app.patchlab.youtube.net;

import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;

/**
 * Safe HTTPS connection helper for PatchLab YouTube extensions.
 *
 * Prefers YouTube's live CronetEngine (BoringSSL / HTTP2 / QUIC) when captured by
 * SpoofVideoStreamsHelper, avoiding Google's "Blocked unpatched use of SSL stack" error on
 * devices/emulators without GMS ProviderInstaller, and falls back to standard system TLS
 * SSLContext (preserving full platform certificate validation).
 */
public final class PatchLabHttp {
    private PatchLabHttp() {}

    public static HttpURLConnection openConnection(URL url) throws Exception {
        // 1. Try YouTube's live CronetEngine via reflection (zero hard compile dependency on Cronet).
        try {
            Class<?> spoofCls = Class.forName("app.patchlab.video.SpoofVideoStreamsHelper");
            Method getter = spoofCls.getMethod("getCronetEngine");
            Object engine = getter.invoke(null);
            if (engine != null) {
                Method openConn = engine.getClass().getMethod("openConnection", URL.class);
                Object conn = openConn.invoke(engine, url);
                if (conn instanceof HttpURLConnection) {
                    return (HttpURLConnection) conn;
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Fallback to standard HttpURLConnection with explicit system TLS SSLContext.
        URLConnection raw = url.openConnection();
        if (raw instanceof HttpsURLConnection) {
            try {
                SSLContext sc = SSLContext.getInstance("TLS");
                sc.init(null, null, null);
                ((HttpsURLConnection) raw).setSSLSocketFactory(sc.getSocketFactory());
            } catch (Throwable ignored) {
            }
        }
        return (HttpURLConnection) raw;
    }
}
