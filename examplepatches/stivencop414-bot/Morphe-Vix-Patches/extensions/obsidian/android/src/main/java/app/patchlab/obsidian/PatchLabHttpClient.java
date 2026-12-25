package app.patchlab.obsidian;

import android.util.Base64;
import android.webkit.WebView;
import org.json.JSONObject;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * TLS-verified native HTTP/HTTPS client with streaming SSE support,
 * cancellation, and native Android Keystore {{SECRET:key}} placeholder substitution.
 * Never bypasses TLS certificate or hostname verification.
 */
public final class PatchLabHttpClient {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(6);
    private static final ConcurrentHashMap<String, ActiveRequest> ACTIVE = new ConcurrentHashMap<>();

    private static final class ActiveRequest {
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        volatile HttpURLConnection conn;
    }

    private PatchLabHttpClient() {}

    public static void executeAsync(String reqId, String specJson, WebView webView) {
        ActiveRequest active = new ActiveRequest();
        ACTIVE.put(reqId, active);
        POOL.submit(() -> {
            JSONObject resp = new JSONObject();
            HttpURLConnection conn = null;
            try {
                JSONObject spec = new JSONObject(specJson);
                String rawUrl = PatchLabKeystore.resolvePlaceholders(spec.getString("url"));
                String method = spec.optString("method", "GET").toUpperCase();
                int timeoutMs = Math.max(1000, Math.min(300000, spec.optInt("timeoutMs", 30000)));
                boolean responseBase64 = spec.optBoolean("responseBase64", false);

                validateUrlScheme(rawUrl);

                conn = (HttpURLConnection) new URL(rawUrl).openConnection();
                active.conn = conn;
                conn.setConnectTimeout(timeoutMs);
                conn.setReadTimeout(timeoutMs);
                conn.setInstanceFollowRedirects(spec.optBoolean("followRedirects", true));
                setMethodSafe(conn, method);

                JSONObject headers = spec.optJSONObject("headers");
                if (headers != null) {
                    Iterator<String> keys = headers.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        String v = PatchLabKeystore.resolvePlaceholders(headers.optString(k, ""));
                        conn.setRequestProperty(k, v);
                    }
                }

                if (spec.has("bodyBase64") && !spec.isNull("bodyBase64")) {
                    byte[] bytes = Base64.decode(spec.getString("bodyBase64"), Base64.DEFAULT);
                    conn.setDoOutput(true);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(bytes);
                    }
                } else if (spec.has("body") && !spec.isNull("body")) {
                    byte[] bytes = PatchLabKeystore.resolvePlaceholders(spec.getString("body")).getBytes(StandardCharsets.UTF_8);
                    conn.setDoOutput(true);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(bytes);
                    }
                }

                if (active.cancelled.get()) {
                    throw new InterruptedException("Request cancelled");
                }

                int status = conn.getResponseCode();
                InputStream is = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
                byte[] bodyBytes = readAllBounded(is, 24 * 1024 * 1024, active.cancelled);

                JSONObject respHeaders = new JSONObject();
                Map<String, List<String>> hdrMap = conn.getHeaderFields();
                if (hdrMap != null) {
                    for (Map.Entry<String, List<String>> e : hdrMap.entrySet()) {
                        if (e.getKey() != null && e.getValue() != null && !e.getValue().isEmpty()) {
                            String lk = e.getKey().toLowerCase();
                            if (!lk.equals("set-cookie")) {
                                respHeaders.put(lk, e.getValue().get(0));
                            }
                        }
                    }
                }

                resp.put("ok", status >= 200 && status < 300);
                resp.put("status", status);
                resp.put("headers", respHeaders);
                if (responseBase64) {
                    resp.put("bodyBase64", Base64.encodeToString(bodyBytes, Base64.NO_WRAP));
                } else {
                    resp.put("body", new String(bodyBytes, StandardCharsets.UTF_8));
                }
            } catch (Throwable t) {
                try {
                    resp.put("ok", false);
                    resp.put("status", 0);
                    resp.put("error", PatchLabKeystore.redactText(t.getClass().getSimpleName() + ": " + t.getMessage()));
                } catch (Throwable ignored) {}
            } finally {
                if (conn != null) {
                    try { conn.disconnect(); } catch (Throwable ignored) {}
                }
                ACTIVE.remove(reqId);
                dispatchToJs(webView, "__patchlabOnHttpResult", reqId, resp.toString());
            }
        });
    }

    public static void streamAsync(String reqId, String specJson, WebView webView) {
        ActiveRequest active = new ActiveRequest();
        ACTIVE.put(reqId, active);
        POOL.submit(() -> {
            HttpURLConnection conn = null;
            try {
                JSONObject spec = new JSONObject(specJson);
                String rawUrl = PatchLabKeystore.resolvePlaceholders(spec.getString("url"));
                String method = spec.optString("method", "POST").toUpperCase();
                int timeoutMs = Math.max(1000, Math.min(300000, spec.optInt("timeoutMs", 60000)));
                validateUrlScheme(rawUrl);

                conn = (HttpURLConnection) new URL(rawUrl).openConnection();
                active.conn = conn;
                conn.setConnectTimeout(timeoutMs);
                conn.setReadTimeout(timeoutMs);
                setMethodSafe(conn, method);

                JSONObject headers = spec.optJSONObject("headers");
                if (headers != null) {
                    Iterator<String> keys = headers.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        conn.setRequestProperty(k, PatchLabKeystore.resolvePlaceholders(headers.optString(k, "")));
                    }
                }

                if (spec.has("body") && !spec.isNull("body")) {
                    byte[] bytes = PatchLabKeystore.resolvePlaceholders(spec.getString("body")).getBytes(StandardCharsets.UTF_8);
                    conn.setDoOutput(true);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(bytes);
                    }
                }

                int status = conn.getResponseCode();
                InputStream is = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
                if (status >= 400) {
                    byte[] errBytes = readAllBounded(is, 256 * 1024, active.cancelled);
                    JSONObject err = new JSONObject();
                    err.put("done", true);
                    err.put("status", status);
                    err.put("error", PatchLabKeystore.redactText(new String(errBytes, StandardCharsets.UTF_8)));
                    dispatchToJs(webView, "__patchlabOnStreamEvent", reqId, err.toString());
                    return;
                }

                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line;
                    while (!active.cancelled.get() && (line = br.readLine()) != null) {
                        JSONObject ev = new JSONObject();
                        ev.put("line", line);
                        ev.put("done", false);
                        dispatchToJs(webView, "__patchlabOnStreamEvent", reqId, ev.toString());
                    }
                }
                JSONObject fin = new JSONObject();
                fin.put("done", true);
                fin.put("status", status);
                fin.put("cancelled", active.cancelled.get());
                dispatchToJs(webView, "__patchlabOnStreamEvent", reqId, fin.toString());
            } catch (Throwable t) {
                try {
                    JSONObject err = new JSONObject();
                    err.put("done", true);
                    err.put("status", 0);
                    err.put("error", PatchLabKeystore.redactText(t.getClass().getSimpleName() + ": " + t.getMessage()));
                    dispatchToJs(webView, "__patchlabOnStreamEvent", reqId, err.toString());
                } catch (Throwable ignored) {}
            } finally {
                if (conn != null) {
                    try { conn.disconnect(); } catch (Throwable ignored) {}
                }
                ACTIVE.remove(reqId);
            }
        });
    }

    public static boolean cancel(String reqId) {
        ActiveRequest req = ACTIVE.remove(reqId);
        if (req == null) return false;
        req.cancelled.set(true);
        HttpURLConnection c = req.conn;
        if (c != null) {
            POOL.submit(() -> {
                try { c.disconnect(); } catch (Throwable ignored) {}
            });
        }
        return true;
    }

    private static void validateUrlScheme(String rawUrl) throws Exception {
        URL parsed = new URL(rawUrl);
        String scheme = parsed.getProtocol() != null ? parsed.getProtocol().toLowerCase() : "";
        if ("https".equals(scheme)) return;
        if ("http".equals(scheme)) {
            String host = parsed.getHost() != null ? parsed.getHost().toLowerCase() : "";
            if (isLoopbackOrPrivateHost(host)) {
                return;
            }
            if (PatchLabPrefs.getBool("allow_insecure_http_custom", false)) {
                return;
            }
            throw new SecurityException("HTTPS required for remote endpoints (plain HTTP allowed only for localhost/LAN)");
        }
        throw new SecurityException("Unsupported URL scheme: " + scheme);
    }

    private static boolean isLoopbackOrPrivateHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.startsWith("[") && host.endsWith("]") ? host.substring(1, host.length() - 1) : host;
        if ("localhost".equals(h) || "127.0.0.1".equals(h) || "::1".equals(h)) return true;
        String[] parts = h.split("\\.");
        if (parts.length == 4) {
            try {
                int a = Integer.parseInt(parts[0]);
                int b = Integer.parseInt(parts[1]);
                int c = Integer.parseInt(parts[2]);
                int d = Integer.parseInt(parts[3]);
                if (a < 0 || a > 255 || b < 0 || b > 255 || c < 0 || c > 255 || d < 0 || d > 255) return false;
                if (a == 127 || a == 10) return true;
                if (a == 192 && b == 168) return true;
                if (a == 172 && b >= 16 && b <= 31) return true;
            } catch (NumberFormatException ignored) {}
        }
        return false;
    }

    private static void setMethodSafe(HttpURLConnection conn, String method) throws Exception {
        try {
            conn.setRequestMethod(method);
        } catch (java.net.ProtocolException e) {
            // Support WebDAV/REST methods (PROPFIND, MKCOL, PATCH) on both HttpURLConnection and DelegatingHttpsURLConnection
            conn.setRequestProperty("X-HTTP-Method-Override", method);
            boolean patched = setMethodFieldRecursive(conn, method);
            if (!patched) {
                conn.setRequestMethod("POST");
            }
        }
    }

    private static boolean setMethodFieldRecursive(Object target, String method) {
        if (target == null) return false;
        boolean updated = false;
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                java.lang.reflect.Field f = cls.getDeclaredField("method");
                f.setAccessible(true);
                f.set(target, method);
                updated = true;
            } catch (Throwable ignored) {}
            try {
                java.lang.reflect.Field df = cls.getDeclaredField("delegate");
                df.setAccessible(true);
                Object inner = df.get(target);
                if (inner != null && inner != target) {
                    if (setMethodFieldRecursive(inner, method)) {
                        updated = true;
                    }
                }
            } catch (Throwable ignored) {}
            cls = cls.getSuperclass();
        }
        return updated;
    }

    private static byte[] readAllBounded(InputStream is, int maxBytes, AtomicBoolean cancelled) throws Exception {
        if (is == null) return new byte[0];
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (InputStream bis = new BufferedInputStream(is)) {
            byte[] buf = new byte[8192];
            int n;
            while (!cancelled.get() && (n = bis.read(buf)) >= 0) {
                if (bos.size() + n > maxBytes) throw new IllegalStateException("Response exceeds max size");
                bos.write(buf, 0, n);
            }
        }
        return bos.toByteArray();
    }

    public static void dispatchToJs(WebView webView, String fnName, String id, String payloadJson) {
        if (webView == null) return;
        String js = "window." + fnName + "&&window." + fnName + "("
                + JSONObject.quote(id) + "," + JSONObject.quote(payloadJson) + ");";
        webView.post(() -> {
            try {
                webView.evaluateJavascript(js, null);
            } catch (Throwable ignored) {}
        });
    }
}
