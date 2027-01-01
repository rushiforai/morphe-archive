package app.ra1nify.f4t.extension.twitter.stock;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** JSON HTTP engine over the host signed OkHttp client. */
public final class StockHttpJsonEngine {

    public static final class HttpJsonResult {
        public final int code;
        public final boolean ok;
        public final JSONObject json;
        public final String rawBody;
        public final String error;
        public final long elapsedMs;
        public final String url;
        /** Seconds from the Retry-After header (0 when absent/unparseable). */
        public int retryAfterSec;
        /** OCF anti-abuse continuation header ("att") when present. */
        public String att;

        public HttpJsonResult(int code, boolean ok, JSONObject json, String rawBody,
                              String error, long elapsedMs, String url) {
            this.code = code;
            this.ok = ok;
            this.json = json;
            this.rawBody = rawBody;
            this.error = error;
            this.elapsedMs = elapsedMs;
            this.url = url;
        }
    }

    private static final String TAG = "F4TStockP0";
    private static final String GRAPHQL_BASE = "https://api.x.com/graphql/";
    private static final String JSON_MEDIA_TYPE = "application/json; charset=utf-8";
    // Send form body without charset.
    private static final String FORM_MEDIA_TYPE = "application/x-www-form-urlencoded";
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4);
    /** Long-running work (uploads, downloads) keeps off the interactive pool. */
    private static final ExecutorService MEDIA_POOL = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private StockHttpJsonEngine() {
    }

    public static void runBackground(Runnable task) {
        if (task != null) POOL.execute(task);
    }

    public static void runBackgroundMedia(Runnable task) {
        if (task != null) MEDIA_POOL.execute(task);
    }

    public static <T> void postSuccess(final BackendTypes.Callback<T> callback, final T value) {
        if (callback == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    callback.onSuccess(value);
                } catch (Throwable t) {
                    Log.w(TAG, "callback onSuccess threw", t);
                }
            }
        });
    }

    public static <T> void postError(final BackendTypes.Callback<T> callback,
                                     final BackendTypes.Error error) {
        if (callback == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    callback.onError(error != null
                            ? error
                            : BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "unknown error"));
                } catch (Throwable t) {
                    Log.w(TAG, "callback onError threw", t);
                }
            }
        });
    }

    /** Maps an HttpJsonResult (including GraphQL errors[] codes) into a normalized BackendError. */
    public static BackendTypes.Error toBackendError(HttpJsonResult res) {
        if (res == null) {
            return BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "null response");
        }
        int apiCode = 0;
        String apiMsg = res.error != null ? res.error : "";
        if (res.json != null) {
            JSONArray errs = res.json.optJSONArray("errors");
            if (errs != null && errs.length() > 0) {
                JSONObject first = errs.optJSONObject(0);
                if (first != null) {
                    apiCode = first.optInt("code", 0);
                    String m = first.optString("message", "");
                    if (!m.isEmpty()) apiMsg = m;
                }
            }
        }
        if (apiCode == 37 || apiCode == 64 || apiMsg.contains("Suspended")) {
            return new BackendTypes.Error(BackendTypes.ErrorKind.SUSPENDED, res.code, apiCode, apiMsg);
        }
        if (res.code == 401 || res.code == 403) {
            return new BackendTypes.Error(BackendTypes.ErrorKind.AUTH, res.code, apiCode, apiMsg);
        }
        if (res.code == 429 || apiCode == 88) {
            return new BackendTypes.Error(BackendTypes.ErrorKind.RATE_LIMIT, res.code, apiCode, apiMsg);
        }
        if (res.code == 999) {
            // Map HTTP 999 separately from UNKNOWN.
            return new BackendTypes.Error(BackendTypes.ErrorKind.SERVER, res.code, apiCode, apiMsg);
        }
        if (res.code == 404) {
            return new BackendTypes.Error(BackendTypes.ErrorKind.NOT_FOUND, res.code, apiCode, apiMsg);
        }
        if (res.code >= 500) {
            return new BackendTypes.Error(BackendTypes.ErrorKind.SERVER, res.code, apiCode, apiMsg);
        }
        if (res.code == 0) {
            return new BackendTypes.Error(BackendTypes.ErrorKind.NETWORK, 0, apiCode, apiMsg);
        }
        return new BackendTypes.Error(BackendTypes.ErrorKind.UNKNOWN, res.code, apiCode, apiMsg);
    }

    /** Executes a Stock X GraphQL POST operation and returns the lossless JSONObject response. */
    public static HttpJsonResult executeGraphqlPost(long userId, String opKeyOrName, JSONObject variables) {
        long start = System.currentTimeMillis();
        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
        if (transport == null) {
            return new HttpJsonResult(0, false, null, null,
                    "No UserTransport for uid=" + userId, elapsed(start), "");
        }
        OperationIdRegistry.OperationMeta meta = OperationIdRegistry.resolve(opKeyOrName);
        if (meta == null) {
            return new HttpJsonResult(0, false, null, null,
                    "Operation not registered: " + opKeyOrName, elapsed(start), "");
        }

        String url = GRAPHQL_BASE + meta.operationId + "/" + meta.operationName;
        try {
            JSONObject payload = new JSONObject();
            payload.put("variables", variables != null ? variables : new JSONObject());
            Map<String, Boolean> features = transport.evaluateFeatures(meta.operationName);
            if (features != null && !features.isEmpty()) {
                JSONObject featuresJson = new JSONObject();
                for (Map.Entry<String, Boolean> entry : features.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        featuresJson.put(entry.getKey(), entry.getValue().booleanValue());
                    }
                }
                payload.put("features", featuresJson);
            }
            return executeRequest(transport.callFactory, url, "POST", payload.toString(),
                    JSON_MEDIA_TYPE, start, null);
        } catch (Throwable t) {
            return new HttpJsonResult(0, false, null, null,
                    "Payload build error: " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Read-only GraphQL request with retries on transient failures. */
    public static HttpJsonResult executeGraphqlPostRead(long userId, String opKeyOrName,
                                                        JSONObject variables) {
        HttpJsonResult last = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            last = executeGraphqlPost(userId, opKeyOrName, variables);
            if (last.ok) return last;
            String err = last.error != null ? last.error : "";
            if (err.contains("No UserTransport") || err.contains("Operation not registered")) {
                return last;
            }
            boolean retryable = last.code == 0 || last.code == 999 || last.code == 429
                    || last.code >= 500
                    || err.contains("Timeout") || err.contains("timed out")
                    || err.contains("ETIMEDOUT");
            if (!retryable || attempt == 2) return last;
            Log.w(TAG, "read retry attempt=" + (attempt + 1) + " op=" + opKeyOrName
                    + " code=" + last.code + " err=" + err);
            long backoffMs = last.retryAfterSec > 0
                    ? Math.min(30000L, last.retryAfterSec * 1000L)
                    : 800L * (attempt + 1) + 137L * attempt;
            try {
                Thread.sleep(backoffMs);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                return last;
            }
        }
        return last;
    }

    /** Executes an authenticated REST GET request (e.g. /1.1/account/settings.json). */
    public static HttpJsonResult executeRestGet(long userId, String url) {
        long start = System.currentTimeMillis();
        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
        if (transport == null) {
            return new HttpJsonResult(0, false, null, null,
                    "No UserTransport for uid=" + userId, elapsed(start), url);
        }
        return executeRequest(transport.callFactory, url, "GET", null, null, start, null);
    }

    /** REST GET with explicit request headers on an already-resolved Call.Factory. */
    public static HttpJsonResult executeRestGetWithClient(Object callFactory, String url,
                                                          Map<String, String> headers) {
        return executeRequest(callFactory, url, "GET", null, null, System.currentTimeMillis(), headers);
    }

    /** Executes an authenticated REST form POST request (e.g. POST /1.1/account/settings.json). */
    public static HttpJsonResult executeRestPostForm(long userId, String url, Map<String, String> params) {
        long start = System.currentTimeMillis();
        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
        if (transport == null) {
            return new HttpJsonResult(0, false, null, null,
                    "No UserTransport for uid=" + userId, elapsed(start), url);
        }
        try {
            StringBuilder sb = new StringBuilder();
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    if (entry.getKey() == null || entry.getValue() == null) continue;
                    if (sb.length() > 0) sb.append('&');
                    sb.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
                    sb.append('=');
                    sb.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
                }
            }
            return executeRequest(transport.callFactory, url, "POST", sb.toString(),
                    FORM_MEDIA_TYPE, start, null);
        } catch (Throwable t) {
            return new HttpJsonResult(0, false, null, null,
                    "Form encode error: " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Executes an authenticated REST JSON POST request (e.g. POST /1.1/account/backup_code.json). */
    public static HttpJsonResult executeRestPostJson(long userId, String url, String jsonBody) {
        long start = System.currentTimeMillis();
        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
        if (transport == null) {
            return new HttpJsonResult(0, false, null, null,
                    "No UserTransport for uid=" + userId, elapsed(start), url);
        }
        return executeRequest(transport.callFactory, url, "POST",
                jsonBody != null ? jsonBody : "{}", JSON_MEDIA_TYPE, start, null);
    }

    /** REST form POST with explicit request headers on an already-resolved Call.Factory. */
    public static HttpJsonResult executeRestPostFormWithClient(Object callFactory, String url,
                                                               Map<String, String> params,
                                                               Map<String, String> headers) {
        long start = System.currentTimeMillis();
        try {
            StringBuilder sb = new StringBuilder();
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    if (entry.getKey() == null || entry.getValue() == null) continue;
                    if (sb.length() > 0) sb.append('&');
                    sb.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
                    sb.append('=');
                    sb.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
                }
            }
            return executeRequest(callFactory, url, "POST", sb.toString(),
                    FORM_MEDIA_TYPE, start, headers);
        } catch (Throwable t) {
            return new HttpJsonResult(0, false, null, null,
                    "Form encode error: " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Unified signed REST form POST for X API endpoints. */
    public static HttpJsonResult executeRestPostFormSigned(long userId, String url,
                                                           Map<String, String> params) {
        long start = System.currentTimeMillis();
        try {
            StockRequestAuth.Prepared prepared = prepareSigned(userId, "POST", url, params);
            return executeRequest(prepared.callFactory, url, "POST", encodeForm(params),
                    FORM_MEDIA_TYPE, start, prepared.headers);
        } catch (Throwable t) {
            Log.w(TAG, "signed form POST failed url=" + url, t);
            return new HttpJsonResult(0, false, null, null,
                    t.getClass().getSimpleName() + ": " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Unified signed REST JSON POST for X API endpoints. */
    public static HttpJsonResult executeRestPostJsonSigned(long userId, String url,
                                                           String jsonBody) {
        long start = System.currentTimeMillis();
        try {
            StockRequestAuth.Prepared prepared = prepareSigned(userId, "POST", url, null);
            return executeRequest(prepared.callFactory, url, "POST",
                    jsonBody != null ? jsonBody : "{}", JSON_MEDIA_TYPE, start, prepared.headers);
        } catch (Throwable t) {
            Log.w(TAG, "signed JSON POST failed url=" + url, t);
            return new HttpJsonResult(0, false, null, null,
                    t.getClass().getSimpleName() + ": " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Unified signed REST GET for X API endpoints. */
    public static HttpJsonResult executeRestGetSigned(long userId, String url) {
        long start = System.currentTimeMillis();
        try {
            StockRequestAuth.Prepared prepared = prepareSigned(userId, "GET", url, null);
            return executeRequest(prepared.callFactory, url, "GET", null, null, start,
                    prepared.headers);
        } catch (Throwable t) {
            Log.w(TAG, "signed GET failed url=" + url, t);
            return new HttpJsonResult(0, false, null, null,
                    t.getClass().getSimpleName() + ": " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Unified signed REST multipart POST (media, profile image/banner). */
    public static HttpJsonResult executeRestPostMultipartSigned(long userId, String url,
                                                                Map<String, String> fields,
                                                                String filePartName,
                                                                String fileName,
                                                                String mimeType,
                                                                byte[] bytes) {
        long start = System.currentTimeMillis();
        try {
            StockRequestAuth.Prepared prepared = prepareSigned(userId, "POST", url, null);
            return executeMultipart(prepared.callFactory, url, fields, filePartName, fileName,
                    mimeType, bytes, prepared.headers, start);
        } catch (Throwable t) {
            Log.w(TAG, "signed multipart POST failed url=" + url, t);
            return new HttpJsonResult(0, false, null, null,
                    t.getClass().getSimpleName() + ": " + t.getMessage(), elapsed(start), url);
        }
    }

    /** Unified signed REST multipart POST reading bytes from a file. */
    public static HttpJsonResult executeRestPostMultipartSigned(long userId, String url,
                                                                Map<String, String> fields,
                                                                String filePartName,
                                                                String fileName,
                                                                String mimeType,
                                                                File file) {
        long start = System.currentTimeMillis();
        if (file == null || !file.exists() || file.length() <= 0L) {
            return new HttpJsonResult(0, false, null, null,
                    "Multipart file missing or empty", 0L, url);
        }
        try {
            FileInputStream in = new FileInputStream(file);
            byte[] bytes = new byte[(int) file.length()];
            int off = 0;
            try {
                while (off < bytes.length) {
                    int n = in.read(bytes, off, bytes.length - off);
                    if (n <= 0) break;
                    off += n;
                }
            } finally {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
            if (off != bytes.length) {
                bytes = Arrays.copyOf(bytes, off);
            }
            StockRequestAuth.Prepared prepared = prepareSigned(userId, "POST", url, null);
            return executeMultipart(prepared.callFactory, url, fields, filePartName, fileName,
                    mimeType, bytes, prepared.headers, start);
        } catch (Throwable t) {
            Log.w(TAG, "signed multipart file POST failed url=" + url, t);
            return new HttpJsonResult(0, false, null, null,
                    t.getClass().getSimpleName() + ": " + t.getMessage(), elapsed(start), url);
        }
    }

    private static StockRequestAuth.Prepared prepareSigned(long userId, String method,
                                                           String url,
                                                           Map<String, String> formParams)
            throws Exception {
        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
        if (transport == null) {
            throw new IllegalStateException("No UserTransport for uid=" + userId);
        }
        if (isNativelySignedHost(url)) {
            return new StockRequestAuth.Prepared(transport.callFactory, null, "stock-client");
        }
        return StockRequestAuth.prepare(userId, transport.callFactory, method, url, formParams);
    }

    /** Matches hosts signed natively by com.x.oauth.d (via com.x.models.i4.c). */
    private static boolean isNativelySignedHost(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            String host = android.net.Uri.parse(url).getHost();
            if (host == null) return false;
            String h = host.toLowerCase(java.util.Locale.ROOT);
            return "x.com".equals(h) || h.endsWith(".x.com")
                    || "twitter.com".equals(h) || h.endsWith(".twitter.com")
                    || "pscp.tv".equals(h) || h.endsWith(".pscp.tv");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String encodeForm(Map<String, String> params) throws Exception {
        StringBuilder sb = new StringBuilder();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) continue;
                if (sb.length() > 0) sb.append('&');
                sb.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
                sb.append('=');
                sb.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            }
        }
        return sb.toString();
    }

    private static HttpJsonResult executeMultipart(Object callFactory,
                                                   String url,
                                                   Map<String, String> fields,
                                                   String filePartName,
                                                   String fileName,
                                                   String mimeType,
                                                   byte[] bytes,
                                                   Map<String, String> headers,
                                                   long startMs) {
        try {
            ClassLoader cl = callFactory.getClass().getClassLoader();
            Class<?> mediaTypeCls = Class.forName("okhttp3.MediaType", false, cl);
            Object partType = mediaTypeCls.getMethod("parse", String.class)
                    .invoke(null, mimeType != null && !mimeType.isEmpty()
                            ? mimeType : "application/octet-stream");
            Class<?> reqBodyCls = Class.forName("okhttp3.RequestBody", false, cl);
            Object fileBody = createByteRequestBody(reqBodyCls, mediaTypeCls, bytes, partType);

            Class<?> mpBuilderCls = Class.forName("okhttp3.MultipartBody$Builder", false, cl);
            Object mpBuilder = mpBuilderCls.getConstructor().newInstance();
            Class<?> mpCls = Class.forName("okhttp3.MultipartBody", false, cl);
            Object formType = mpCls.getField("FORM").get(null);
            mpBuilderCls.getMethod("setType", mediaTypeCls).invoke(mpBuilder, formType);
            if (fields != null) {
                Method addField = mpBuilderCls.getMethod("addFormDataPart", String.class, String.class);
                for (Map.Entry<String, String> f : fields.entrySet()) {
                    if (f.getKey() != null && f.getValue() != null) {
                        addField.invoke(mpBuilder, f.getKey(), f.getValue());
                    }
                }
            }
            if (filePartName != null && !filePartName.isEmpty() && bytes != null && bytes.length > 0) {
                mpBuilderCls.getMethod("addFormDataPart", String.class, String.class, reqBodyCls)
                        .invoke(mpBuilder, filePartName,
                                fileName != null && !fileName.isEmpty() ? fileName : "file",
                                fileBody);
            }
            Object multipart = mpBuilderCls.getMethod("build").invoke(mpBuilder);

            Class<?> reqBuilderCls = Class.forName("okhttp3.Request$Builder", false, cl);
            Object builder = reqBuilderCls.getConstructor().newInstance();
            reqBuilderCls.getMethod("url", String.class).invoke(builder, url);
            Method headerMethod = reqBuilderCls.getMethod("header", String.class, String.class);
            headerMethod.invoke(builder, "Accept", "application/json");
            if (headers != null) {
                for (Map.Entry<String, String> h : headers.entrySet()) {
                    if (h.getKey() != null && h.getValue() != null) {
                        headerMethod.invoke(builder, h.getKey(), h.getValue());
                    }
                }
            }
            reqBuilderCls.getMethod("post", reqBodyCls).invoke(builder, multipart);
            Object request = reqBuilderCls.getMethod("build").invoke(builder);
            return executeOkHttpRequest(callFactory, request, url, startMs);
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Log.w(TAG, "executeMultipart failed url=" + url, cause);
            return new HttpJsonResult(0, false, null, null,
                    cause.getClass().getSimpleName() + ": " + cause.getMessage(),
                    elapsed(startMs), url);
        }
    }

    private static Object createByteRequestBody(Class<?> reqBodyCls, Class<?> mediaTypeCls,
                                                byte[] bytes, Object mediaType) throws Exception {
        try {
            Field companionField = reqBodyCls.getField("Companion");
            Object companion = companionField.get(null);
            Method create = companion.getClass().getMethod(
                    "create", byte[].class, mediaTypeCls, int.class, int.class);
            return create.invoke(companion, bytes, mediaType, 0, bytes.length);
        } catch (Throwable ignored) {
        }
        try {
            Field instField = reqBodyCls.getField("INSTANCE");
            Object companion = instField.get(null);
            Method create = companion.getClass().getMethod(
                    "create", byte[].class, mediaTypeCls, int.class, int.class);
            return create.invoke(companion, bytes, mediaType, 0, bytes.length);
        } catch (Throwable ignored) {
        }
        try {
            return reqBodyCls.getMethod("create", mediaTypeCls, byte[].class)
                    .invoke(null, mediaType, bytes);
        } catch (Throwable ignored) {
            return reqBodyCls.getMethod("create", byte[].class, mediaTypeCls)
                    .invoke(null, bytes, mediaType);
        }
    }

    private static HttpJsonResult executeOkHttpRequest(Object callFactory, Object request,
                                                       String url, long startMs) {
        Object response = null;
        try {
            ClassLoader cl = callFactory.getClass().getClassLoader();
            Class<?> reqCls = Class.forName("okhttp3.Request", false, cl);
            Object call = callFactory.getClass().getMethod("newCall", reqCls)
                    .invoke(callFactory, request);
            response = call.getClass().getMethod("execute").invoke(call);

            int code = ((Integer) response.getClass().getMethod("code").invoke(response)).intValue();
            Object respBody = response.getClass().getMethod("body").invoke(response);
            String raw = respBody != null
                    ? (String) respBody.getClass().getMethod("string").invoke(respBody) : "";
            JSONObject parsed = null;
            String parseErr = null;
            if (raw != null && !raw.isEmpty() && raw.trim().startsWith("{")) {
                try {
                    parsed = new JSONObject(raw);
                } catch (Throwable t) {
                    parseErr = "JSON parse error: " + t.getMessage();
                }
            }
            boolean ok = code >= 200 && code < 300 && parseErr == null;
            if (code == 999) {
                String snippet = raw != null && raw.length() > 300 ? raw.substring(0, 300) : raw;
                Log.w(TAG, "host interceptor HTTP 999 url=" + url + " body=" + snippet);
            }
            String err = ok ? null : (parseErr != null ? parseErr : ("HTTP " + code));
            HttpJsonResult result = new HttpJsonResult(code, ok, parsed, raw, err,
                    elapsed(startMs), url);
            try {
                Object retryAfter = response.getClass().getMethod("header", String.class)
                        .invoke(response, "Retry-After");
                if (retryAfter != null) {
                    result.retryAfterSec = Math.max(0,
                            Integer.parseInt(String.valueOf(retryAfter).trim()));
                }
            } catch (Throwable ignored) {
            }
            try {
                Object att = response.getClass().getMethod("header", String.class)
                        .invoke(response, "att");
                if (att != null) {
                    String attStr = String.valueOf(att).trim();
                    if (!attStr.isEmpty()) result.att = attStr;
                }
            } catch (Throwable ignored) {
            }
            return result;
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Log.w(TAG, "executeRequest failed url=" + url, cause);
            return new HttpJsonResult(0, false, null, null,
                    cause.getClass().getSimpleName() + ": " + cause.getMessage(),
                    elapsed(startMs), url);
        } finally {
            if (response != null) {
                try {
                    response.getClass().getMethod("close").invoke(response);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static HttpJsonResult executeRequest(Object callFactory,
                                                 String url,
                                                 String method,
                                                 String bodyText,
                                                 String mediaTypeStr,
                                                 long startMs,
                                                 Map<String, String> headers) {
        Object response = null;
        try {
            ClassLoader cl = callFactory.getClass().getClassLoader();
            Class<?> reqBuilderCls = Class.forName("okhttp3.Request$Builder", false, cl);
            Object builder = reqBuilderCls.getConstructor().newInstance();

            Method urlMethod = reqBuilderCls.getMethod("url", String.class);
            urlMethod.invoke(builder, url);

            Method headerMethod = reqBuilderCls.getMethod("header", String.class, String.class);
            headerMethod.invoke(builder, "Accept", "application/json");
            if (headers != null) {
                for (Map.Entry<String, String> h : headers.entrySet()) {
                    if (h.getKey() != null && h.getValue() != null) {
                        headerMethod.invoke(builder, h.getKey(), h.getValue());
                    }
                }
            }

            if ("POST".equals(method)) {
                Object body;
                if (bodyText == null && (mediaTypeStr == null || mediaTypeStr.isEmpty())) {
                    body = createEmptyRequestBody(cl);
                } else {
                    body = createRequestBody(cl, bodyText != null ? bodyText : "",
                            mediaTypeStr != null ? mediaTypeStr : JSON_MEDIA_TYPE);
                }
                Class<?> reqBodyCls = Class.forName("okhttp3.RequestBody", false, cl);
                Method postMethod = reqBuilderCls.getMethod("post", reqBodyCls);
                postMethod.invoke(builder, body);
            } else {
                Method getMethod = reqBuilderCls.getMethod("get");
                getMethod.invoke(builder);
            }

            Object request = reqBuilderCls.getMethod("build").invoke(builder);
            return executeOkHttpRequest(callFactory, request, url, startMs);
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Log.w(TAG, "executeRequest failed url=" + url, cause);
            return new HttpJsonResult(0, false, null, null,
                    cause.getClass().getSimpleName() + ": " + cause.getMessage(), elapsed(startMs), url);
        }
    }

    private static Object createEmptyRequestBody(ClassLoader cl) throws Exception {
        Class<?> mediaTypeCls = Class.forName("okhttp3.MediaType", false, cl);
        Class<?> reqBodyCls = Class.forName("okhttp3.RequestBody", false, cl);
        try {
            Object companion = reqBodyCls.getField("INSTANCE").get(null);
            Method create = companion.getClass().getMethod("create",
                    byte[].class, mediaTypeCls);
            return create.invoke(companion, new byte[0], null);
        } catch (Throwable ignored) {
        }
        try {
            Object companion = reqBodyCls.getField("Companion").get(null);
            Method create = companion.getClass().getMethod("create",
                    byte[].class, mediaTypeCls);
            return create.invoke(companion, new byte[0], null);
        } catch (Throwable ignored) {
        }
        return createRequestBody(cl, "", JSON_MEDIA_TYPE);
    }

    private static Object createRequestBody(ClassLoader cl, String text, String mediaTypeStr)
            throws Exception {
        Class<?> mediaTypeCls = Class.forName("okhttp3.MediaType", false, cl);
        Object mediaType = mediaTypeCls.getMethod("parse", String.class).invoke(null, mediaTypeStr);
        Class<?> reqBodyCls = Class.forName("okhttp3.RequestBody", false, cl);
        if (FORM_MEDIA_TYPE.equals(mediaTypeStr)) {
            // Send byte body without charset.
            byte[] bytes = text.getBytes("UTF-8");
            return createByteRequestBody(reqBodyCls, mediaTypeCls, bytes, mediaType);
        }
        try {
            Field companionField = reqBodyCls.getField("Companion");
            Object companion = companionField.get(null);
            Method create = companion.getClass().getMethod("create", String.class, mediaTypeCls);
            return create.invoke(companion, text, mediaType);
        } catch (Throwable ignored) {
        }
        try {
            Field instanceField = reqBodyCls.getField("INSTANCE");
            Object companion = instanceField.get(null);
            Method create = companion.getClass().getMethod("create", String.class, mediaTypeCls);
            return create.invoke(companion, text, mediaType);
        } catch (Throwable ignored) {
        }
        try {
            Method create = reqBodyCls.getMethod("create", mediaTypeCls, String.class);
            return create.invoke(null, mediaType, text);
        } catch (Throwable ignored) {
            Method create = reqBodyCls.getMethod("create", String.class, mediaTypeCls);
            return create.invoke(null, text, mediaType);
        }
    }

    /** Downloads binary media to a file. */
    public static BackendTypes.BinaryDownloadResult downloadBinaryToFile(long userId, String url, File dest) {
        if (url == null || url.isEmpty() || dest == null) {
            return new BackendTypes.BinaryDownloadResult(0, "", 0L, "invalid args");
        }
        if (dest.getParentFile() != null && !dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }
        BackendTypes.BinaryDownloadResult last = new BackendTypes.BinaryDownloadResult(0, "", 0L, "not attempted");
        if (userId > 0L && isSignedDownloadHost(url)) {
            StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(userId);
            if (transport != null && transport.callFactory != null) {
                last = downloadViaOkHttp(transport.callFactory, url, dest);
                boolean looksHtml = last.contentType != null
                        && last.contentType.toLowerCase(java.util.Locale.ROOT).contains("text/html");
                if (last.code >= 200 && last.code < 300 && last.bytesWritten > 0L && !looksHtml) {
                    return last;
                }
                if (looksHtml) deleteQuietly(dest);
            }
        }
        BackendTypes.BinaryDownloadResult fallback = downloadViaHttpUrlConnection(url, dest);
        if (fallback.code >= 200 && fallback.code < 300 && fallback.bytesWritten > 0L) {
            return fallback;
        }
        return last.code != 0 ? last : fallback;
    }

    /** Signed client only targets X-owned hosts. */
    private static boolean isSignedDownloadHost(String url) {
        try {
            String host = android.net.Uri.parse(url).getHost();
            if (host == null) return false;
            String h = host.toLowerCase(java.util.Locale.ROOT);
            return "api.x.com".equals(h) || "upload.x.com".equals(h)
                    || h.endsWith(".twimg.com") || h.endsWith(".x.com");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static BackendTypes.BinaryDownloadResult downloadViaOkHttp(Object callFactory, String url, File dest) {
        Object response = null;
        InputStream in = null;
        File tmp = null;
        try {
            tmp = createTempSibling(dest);
            ClassLoader cl = callFactory.getClass().getClassLoader();
            Class<?> reqBuilderCls = Class.forName("okhttp3.Request$Builder", false, cl);
            Object builder = reqBuilderCls.getConstructor().newInstance();
            reqBuilderCls.getMethod("url", String.class).invoke(builder, url);
            reqBuilderCls.getMethod("header", String.class, String.class)
                    .invoke(builder, "Accept", "*/*");
            reqBuilderCls.getMethod("get").invoke(builder);
            Object request = reqBuilderCls.getMethod("build").invoke(builder);

            Class<?> reqCls = Class.forName("okhttp3.Request", false, cl);
            Object call = callFactory.getClass().getMethod("newCall", reqCls).invoke(callFactory, request);
            response = call.getClass().getMethod("execute").invoke(call);

            int code = ((Integer) response.getClass().getMethod("code").invoke(response)).intValue();
            String ct = "";
            try {
                Object h = response.getClass().getMethod("header", String.class)
                        .invoke(response, "Content-Type");
                if (h != null) ct = String.valueOf(h);
            } catch (Throwable ignored) {
            }
            Object respBody = response.getClass().getMethod("body").invoke(response);
            if (code < 200 || code >= 300 || respBody == null) {
                return new BackendTypes.BinaryDownloadResult(code, ct, 0L, "HTTP " + code);
            }
            in = (InputStream) respBody.getClass().getMethod("byteStream").invoke(respBody);
            long written = streamToFileAtomic(in, tmp, dest);
            long expected = parseContentLength(response);
            if (expected > 0L && written != expected) {
                deleteQuietly(dest);
                return new BackendTypes.BinaryDownloadResult(0, ct, written,
                        "truncated download");
            }
            return new BackendTypes.BinaryDownloadResult(code, ct, written, null);
        } catch (Throwable t) {
            deleteQuietly(tmp);
            return new BackendTypes.BinaryDownloadResult(0, "", 0L, t.getClass().getSimpleName() + ": " + t.getMessage());
        } finally {
            closeQuietly(in);
            if (response != null) {
                try {
                    response.getClass().getMethod("close").invoke(response);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** Authenticated GET returning bytes, or null on failure. */
    public static byte[] fetchBytesViaOkHttp(Object callFactory, String url) {
        if (callFactory == null || url == null || url.isEmpty()) return null;
        final long maxBytes = 25L * 1024L * 1024L;
        Object response = null;
        InputStream in = null;
        try {
            ClassLoader cl = callFactory.getClass().getClassLoader();
            Class<?> reqBuilderCls = Class.forName("okhttp3.Request$Builder", false, cl);
            Object builder = reqBuilderCls.getConstructor().newInstance();
            reqBuilderCls.getMethod("url", String.class).invoke(builder, url);
            reqBuilderCls.getMethod("header", String.class, String.class)
                    .invoke(builder, "Accept", "*/*");
            reqBuilderCls.getMethod("get").invoke(builder);
            Object request = reqBuilderCls.getMethod("build").invoke(builder);

            Class<?> reqCls = Class.forName("okhttp3.Request", false, cl);
            Object call = callFactory.getClass().getMethod("newCall", reqCls)
                    .invoke(callFactory, request);
            response = call.getClass().getMethod("execute").invoke(call);
            int code = ((Integer) response.getClass().getMethod("code").invoke(response)).intValue();
            if (code < 200 || code >= 300) return null;
            Object respBody = response.getClass().getMethod("body").invoke(response);
            if (respBody == null) return null;
            in = (InputStream) respBody.getClass().getMethod("byteStream").invoke(respBody);
            if (in == null) return null;
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            long total = 0L;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) return null;
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        } catch (Throwable t) {
            return null;
        } finally {
            closeQuietly(in);
            if (response != null) {
                try {
                    response.getClass().getMethod("close").invoke(response);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** Unsigned GET returning bytes, or null on failure. */
    public static byte[] fetchUnsignedBytes(String url) {
        java.net.HttpURLConnection conn = null;
        java.io.InputStream in = null;
        try {
            conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "*/*");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            in = conn.getInputStream();
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            long total = 0L;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
                total += n;
                if (total > 32L * 1024L * 1024L) return null;
            }
            return out.toByteArray();
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
            if (conn != null) conn.disconnect();
        }
    }

    /** Lightweight response container for unsigned third-party HTTP calls. */
    public static final class UnsignedHttpResult {
        public final int code;
        public final String body;

        public UnsignedHttpResult(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    /** Unsigned HTTP request returning status and body. */
    public static UnsignedHttpResult executeUnsignedRequest(String url, String method,
                                                            String body,
                                                            Map<String, String> headers) {
        java.net.HttpURLConnection conn = null;
        java.io.InputStream in = null;
        java.io.OutputStream outStream = null;
        try {
            conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            String m = method != null ? method.toUpperCase(java.util.Locale.ROOT) : "GET";
            conn.setRequestMethod(m);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (headers != null) {
                for (Map.Entry<String, String> e : headers.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        conn.setRequestProperty(e.getKey(), e.getValue());
                    }
                }
            }
            if ("POST".equals(m) && body != null) {
                byte[] payload = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                conn.setDoOutput(true);
                conn.setFixedLengthStreamingMode(payload.length);
                outStream = conn.getOutputStream();
                outStream.write(payload);
                outStream.flush();
            }
            int code = conn.getResponseCode();
            in = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (in == null) return new UnsignedHttpResult(code, "");
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            long total = 0L;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > 4L * 1024L * 1024L) {
                    return new UnsignedHttpResult(code, null);
                }
                out.write(buf, 0, n);
            }
            return new UnsignedHttpResult(
                    code, new String(out.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
        } catch (Throwable t) {
            return new UnsignedHttpResult(0, null);
        } finally {
            try {
                if (outStream != null) outStream.close();
            } catch (Throwable ignored) {
            }
            closeQuietly(in);
            if (conn != null) conn.disconnect();
        }
    }

    private static BackendTypes.BinaryDownloadResult downloadViaHttpUrlConnection(String url, File dest) {
        HttpURLConnection conn = null;
        InputStream in = null;
        File tmp = null;
        try {
            tmp = createTempSibling(dest);
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(25000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("Accept-Encoding", "identity");
            int code = conn.getResponseCode();
            String ct = conn.getContentType();
            if (code < 200 || code >= 300) {
                return new BackendTypes.BinaryDownloadResult(code, ct, 0L, "HTTP " + code);
            }
            in = conn.getInputStream();
            long written = streamToFileAtomic(in, tmp, dest);
            long expected = conn.getContentLengthLong();
            if (expected > 0L && written != expected) {
                deleteQuietly(dest);
                return new BackendTypes.BinaryDownloadResult(0, ct, written,
                        "truncated download");
            }
            return new BackendTypes.BinaryDownloadResult(code, ct, written, null);
        } catch (Throwable t) {
            deleteQuietly(tmp);
            return new BackendTypes.BinaryDownloadResult(0, "", 0L, t.getClass().getSimpleName() + ": " + t.getMessage());
        } finally {
            closeQuietly(in);
            if (conn != null) conn.disconnect();
        }
    }

    private static File createTempSibling(File dest) throws Exception {
        File parent = dest.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        return File.createTempFile(dest.getName() + ".", ".tmp", parent);
    }

    private static long parseContentLength(Object response) {
        try {
            Object h = response.getClass().getMethod("header", String.class)
                    .invoke(response, "Content-Length");
            if (h == null) return 0L;
            return Long.parseLong(String.valueOf(h).trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static long streamToFileAtomic(InputStream in, File tmp, File dest) throws Exception {
        if (in == null) {
            deleteQuietly(tmp);
            return 0L;
        }
        long total = 0L;
        FileOutputStream fos = new FileOutputStream(tmp);
        try {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) != -1) {
                fos.write(buf, 0, n);
                total += n;
            }
            fos.flush();
        } finally {
            try {
                fos.close();
            } catch (Throwable ignored) {
            }
        }
        if (total <= 0L) {
            deleteQuietly(tmp);
            return 0L;
        }
        if (!tmp.renameTo(dest)) {
            if (dest.exists()) dest.delete();
            if (!tmp.renameTo(dest)) {
                deleteQuietly(tmp);
                throw new IllegalStateException("rename failed");
            }
        }
        return total;
    }

    private static void closeQuietly(InputStream in) {
        if (in != null) {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void deleteQuietly(File f) {
        if (f != null && f.exists()) {
            try {
                f.delete();
            } catch (Throwable ignored) {
            }
        }
    }

    private static long elapsed(long startMs) {
        return Math.max(0L, System.currentTimeMillis() - startMs);
    }
}
