package com.rov3r.extension.vsco;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLException;

/** Bounded, local-only download outcomes. Never include exception messages or media identifiers. */
final class DownloadDiagnostics {
    private static final String KEY = "download_diagnostics";
    private static final int MAX_ENTRIES = 20;
    private static final String COMPARISON_KEY = KEY + "_comparison";
    private static final String COMPARISON_SECRET = KEY + "_comparison_secret";
    private static final String PROCESS = UUID.randomUUID().toString();

    enum Source { POST, PROFILE }

    enum Stage {
        DESTINATION, USER_FOLDER, NATIVE_CACHE, HTTP_RESPONSE, HLS_DOWNLOAD, HLS_PLAYLIST_HTTP,
        HLS_SEGMENT_HTTP, CREATE_DOCUMENT, OPEN_INPUT, OPEN_OUTPUT, READ_MEDIA,
        WRITE_DOCUMENT, CLOSE_DOCUMENT, EMPTY_MEDIA
    }

    private final Source source;
    private final boolean video;
    final boolean organizeByUsername;
    private final long started = System.nanoTime();
    private Stage stage = Stage.DESTINATION;
    private int httpStatus;
    private String nativeCache = "NOT_ATTEMPTED";

    void nativeCache(boolean hit) {
        nativeCache = hit ? "HIT" : "MISS";
    }
    private long bytes;
    private String error = "none";

    DownloadDiagnostics(Source source, boolean video, boolean organizeByUsername) {
        this.source = source;
        this.video = video;
        this.organizeByUsername = organizeByUsername;
    }

    // Only fixed, non-identifying labels are retained here. Never keep the URLs or error body.
    static final class UrlFacts {
        final String normalization;
        final String query;

        private UrlFacts(String normalization, String query) {
            this.normalization = normalization;
            this.query = query;
        }

        static UrlFacts compare(String original, String request) {
            if (original == null || request == null) {
                return new UrlFacts("UNKNOWN", "UNKNOWN");
            }
            String normalized = Reflect.ensureHttps(original);
            String normalization = original.equals(request) ? "SAME"
                : normalized.equals(request) ? "SCHEME_ONLY" : "CHANGED";
            String query = "UNKNOWN";
            try {
                String before = URI.create(normalized).getRawQuery();
                String after = URI.create(request).getRawQuery();
                if (before == null && after == null) query = "ABSENT";
                else if (before == null) query = "ADDED";
                else if (after == null) query = "REMOVED";
                else if (Objects.equals(before, after)) query = "PRESERVED";
                else query = "CHANGED";
            } catch (IllegalArgumentException ignored) {
                // Do not retain malformed input.
            }
            return new UrlFacts(normalization, query);
        }
    }

    private static final int MAX_ERROR_BYTES = 4096;
    private static final long ERROR_READ_WAIT_MS = 750;
    // One worker and one queued task at most. A socket read may ignore interruption;
    // the failed-download owner disconnects it in its existing finally block.
    private static final ThreadPoolExecutor ERROR_READER = new ThreadPoolExecutor(
        0, 1, 15, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1), runnable -> {
            Thread thread = new Thread(runnable, "VSCO-Download-Diagnostic");
            thread.setDaemon(true);
            return thread;
        });
    private static final Pattern HTML_TITLE = Pattern.compile(
        "<title\\b[^>]*>\\s*([^<]{1,160})\\s*</title\\s*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern ERROR_CODE = Pattern.compile(
        "<Code>\\s*([A-Za-z_]{1,48})\\s*</Code>"
            + "|\"(?:code|error)\"\\s*:\\s*\"([A-Za-z_]{1,48})\"",
        Pattern.CASE_INSENSITIVE
    );

    private UrlFacts urlFacts = new UrlFacts("UNKNOWN", "UNKNOWN");
    private String finalUrl = "UNKNOWN";
    private String serverError = "UNKNOWN";
    private String authChallenge = "UNKNOWN";
    private String finalHost = "UNKNOWN";
    private String cacheAge = "UNKNOWN";
    private String errorBody = "UNKNOWN";
    private String responseType = "UNKNOWN";
    private String cdnHint = "UNKNOWN";
    private String challengeHint = "UNKNOWN";
    private String cacheResult = "UNKNOWN";
    private String retryAfter = "UNKNOWN";
    // Transient only: used for local equality checks when recording this attempt.
    private String requestedForComparison;
    private String finalForComparison;

    void urlFacts(UrlFacts facts) {
        if (facts != null) urlFacts = facts;
    }

    void inspectHttpResponse(HttpURLConnection connection, String requestedUrl, int status) {
        try {
            // This only detects a changed final URL, not redirects back to the same URL.
            requestedForComparison = requestedUrl;
            finalForComparison = connection.getURL().toString();
            finalUrl = requestedUrl.equals(finalForComparison) ? "SAME" : "CHANGED";
            finalHost = new URL(requestedUrl).getHost().equalsIgnoreCase(connection.getURL().getHost())
                ? "SAME" : "CHANGED";
            cacheAge = classifyAge(connection.getHeaderField("Age"));
            responseType = classifyResponseType(connection.getHeaderField("Content-Type"));
            cdnHint = classifyCdn(connection);
            challengeHint = "challenge".equalsIgnoreCase(connection.getHeaderField("cf-mitigated"))
                ? "EXPLICIT" : "NOT_INDICATED";
            cacheResult = classifyCacheResult(connection.getHeaderField("CF-Cache-Status"),
                connection.getHeaderField("X-Cache"));
            retryAfter = connection.getHeaderField("Retry-After") == null ? "ABSENT" : "PRESENT";
            if (status != 401 && status != 403) return;
            authChallenge = connection.getHeaderField("WWW-Authenticate") == null ? "NO" : "YES";
            serverError = classifyCode(connection.getHeaderField("x-amz-error-code"));
            if ("UNKNOWN".equals(serverError)) {
                serverError = classifyCode(connection.getHeaderField("x-ms-error-code"));
            }
            if ("UNKNOWN".equals(serverError)) {
                // The request already failed. Only inspect its existing error stream;
                // never issue another request, change the socket policy, or export raw data.
                BodyResult result = inspectErrorBody(connection, responseType);
                errorBody = result.state;
                serverError = result.category;
            } else {
                errorBody = "HEADER_CODE";
            }
        } catch (IOException | RuntimeException ignored) {
            // Best effort only; diagnostics must not change the transfer result.
        }
    }

    private static final class BodyResult {
        final String state;
        final String category;

        BodyResult(String state, String category) {
            this.state = state;
            this.category = category;
        }
    }

    private static BodyResult inspectErrorBody(HttpURLConnection connection, String type) {
        Future<BodyResult> task;
        try {
            task = ERROR_READER.submit(() -> readErrorBody(connection, type));
        } catch (RejectedExecutionException ignored) {
            return new BodyResult("BUSY", "UNKNOWN");
        }
        try {
            return task.get(ERROR_READ_WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException ignored) {
            return new BodyResult("TIMEOUT", "UNKNOWN");
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            return new BodyResult("INTERRUPTED", "UNKNOWN");
        } catch (ExecutionException ignored) {
            return new BodyResult("READ_ERROR", "UNKNOWN");
        } finally {
            if (!task.isDone()) {
                task.cancel(true);
                ERROR_READER.remove((Runnable) task);
            }
        }
    }

    private static BodyResult readErrorBody(HttpURLConnection connection, String type) throws IOException {
        InputStream input = connection.getErrorStream();
        if (input == null) return new BodyResult("NO_STREAM", "UNKNOWN");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] chunk = new byte[512];
        while (bytes.size() < MAX_ERROR_BYTES && !Thread.currentThread().isInterrupted()) {
            int count = input.read(chunk, 0, Math.min(chunk.length, MAX_ERROR_BYTES - bytes.size()));
            if (count <= 0) break;
            bytes.write(chunk, 0, count);
            String body = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            String category = "HTML".equals(type) ? classifyHtml(body) : classifyBody(body);
            if (!"UNKNOWN".equals(category)) return new BodyResult("READ", category);
        }
        return new BodyResult(bytes.size() == 0 ? "EMPTY"
            : bytes.size() == MAX_ERROR_BYTES ? "LIMIT" : "READ", "UNKNOWN");
    }

    // Only explicit, allowlisted title phrases, not arbitrary body text.
    static String classifyHtml(String body) {
        if (body == null) return "UNKNOWN";
        Matcher title = HTML_TITLE.matcher(body);
        if (!title.find()) return "UNKNOWN";
        String value = title.group(1).trim().replaceAll("\\s+", " ").toLowerCase(Locale.US);
        switch (value) {
            case "access denied":
            case "403 forbidden":
            case "forbidden":
            case "error 403 (forbidden)":
                return "ACCESS_DENIED";
            case "request blocked":
            case "the request could not be satisfied":
                return "REQUEST_BLOCKED";
            case "just a moment...":
            case "attention required! | cloudflare":
                return "POSSIBLE_CHALLENGE";
            case "too many requests":
            case "429 too many requests":
                return "RATE_LIMITED";
            case "bad gateway":
            case "502 bad gateway":
            case "503 service unavailable":
                return "GATEWAY_ERROR";
            default:
                return "UNKNOWN";
        }
    }

    static String classifyCdn(HttpURLConnection connection) {
        String server = connection.getHeaderField("Server");
        boolean cloudflare = connection.getHeaderField("CF-Ray") != null
            || "cloudflare".equalsIgnoreCase(server);
        boolean cloudfront = connection.getHeaderField("X-Amz-Cf-Id") != null
            || connection.getHeaderField("X-Amz-Cf-Pop") != null
            || "cloudfront".equalsIgnoreCase(server);
        boolean azure = connection.getHeaderField("X-Azure-Ref") != null;
        boolean akamai = "AkamaiGHost".equalsIgnoreCase(server);
        int count = (cloudflare ? 1 : 0) + (cloudfront ? 1 : 0) + (azure ? 1 : 0) + (akamai ? 1 : 0);
        if (count > 1) return "MULTIPLE";
        if (cloudflare) return "CLOUDFLARE_HINT";
        if (cloudfront) return "CLOUDFRONT_HINT";
        if (azure) return "AZURE_HINT";
        if (akamai) return "AKAMAI_HINT";
        return "NONE_RECOGNIZED";
    }

    static String classifyCacheResult(String cf, String generic) {
        String value = cf != null ? cf : generic;
        if (value == null) return "ABSENT";
        switch (value.trim().toLowerCase(Locale.US)) {
            case "hit":
            case "hit from cloudfront":
                return "HIT";
            case "miss":
            case "miss from cloudfront":
                return "MISS";
            case "error from cloudfront":
                return "ERROR";
            case "bypass":
            case "dynamic":
                return "BYPASS";
            case "expired":
            case "stale":
            case "revalidated":
                return "STALE_OR_REVALIDATED";
            default:
                return "OTHER";
        }
    }

    static String classifyResponseType(String type) {
        if (type == null) return "ABSENT";
        String mime = type.split(";", 2)[0].trim().toLowerCase(Locale.US);
        if ("text/html".equals(mime)) return "HTML";
        if ("application/json".equals(mime) || mime.endsWith("+json")) return "JSON";
        if ("text/xml".equals(mime) || "application/xml".equals(mime) || mime.endsWith("+xml")) return "XML";
        if (mime.startsWith("image/")) return "IMAGE";
        if (mime.startsWith("video/")) return "VIDEO";
        if ("text/plain".equals(mime)) return "TEXT";
        return "OTHER";
    }

    static String classifyAge(String age) {
        if (age == null) return "ABSENT";
        try {
            long seconds = Long.parseLong(age.trim());
            return seconds < 0 ? "UNKNOWN" : seconds == 0 ? "ZERO" : "POSITIVE";
        } catch (NumberFormatException ignored) {
            return "UNKNOWN";
        }
    }

    // Persist only the most recent keyed equality markers, never URLs. The random
    // local key, markers and process nonce are not exported and are deleted on clear.
    private static String fingerprint(String secret, String url) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal(url.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(digest.length * 2);
        for (byte value : digest) {
            hex.append(Character.forDigit((value & 0xff) >>> 4, 16));
            hex.append(Character.forDigit(value & 0xf, 16));
        }
        return hex.toString();
    }

    static String comparePrevious(String previous, String current) {
        return previous == null || previous.isEmpty() || current == null || current.isEmpty()
            ? "UNKNOWN" : previous.equals(current) ? "SAME" : "CHANGED";
    }

    private static String comparison(SharedPreferences prefs, SharedPreferences.Editor editor,
                                     String requested, String resolved) {
        String unknown = " previousProcess=UNKNOWN previousRequest=UNKNOWN previousFinal=UNKNOWN";
        if (requested == null || resolved == null) {
            editor.remove(COMPARISON_KEY);
            return unknown;
        }
        try {
            String secret = prefs.getString(COMPARISON_SECRET, "");
            String previous = prefs.getString(COMPARISON_KEY, "");
            if (secret.isEmpty()) {
                secret = UUID.randomUUID().toString() + UUID.randomUUID();
                editor.putString(COMPARISON_SECRET, secret);
                previous = "";
            }
            String request = fingerprint(secret, requested);
            String target = fingerprint(secret, resolved);
            String[] parts = previous.split(":", -1);
            editor.putString(COMPARISON_KEY, PROCESS + ":" + request + ":" + target);
            if (parts.length != 3) return unknown;
            return " previousProcess=" + comparePrevious(parts[0], PROCESS)
                + " previousRequest=" + comparePrevious(parts[1], request)
                + " previousFinal=" + comparePrevious(parts[2], target);
        } catch (GeneralSecurityException | RuntimeException ignored) {
            editor.remove(COMPARISON_KEY);
            return unknown;
        }
    }

    static String classifyBody(String body) {
        if (body == null) return "UNKNOWN";
        Matcher matcher = ERROR_CODE.matcher(body);
        while (matcher.find()) {
            String category = classifyCode(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
            if (!"UNKNOWN".equals(category)) return category;
        }
        return "UNKNOWN";
    }

    static String classifyCode(String code) {
        if (code == null) return "UNKNOWN";
        switch (code.trim()) {
            case "ExpiredToken":
            case "RequestExpired":
            case "TokenExpired":
            case "expired_token":
                return "EXPIRED";
            case "SignatureDoesNotMatch":
            case "InvalidSignature":
            case "InvalidToken":
            case "invalid_token":
            case "invalid_signature":
                return "INVALID_SIGNATURE_OR_TOKEN";
            case "AccessDenied":
            case "Forbidden":
            case "AuthorizationFailure":
            case "access_denied":
            case "insufficient_scope":
                return "ACCESS_DENIED";
            case "AuthenticationFailed":
            case "InvalidAccessKeyId":
            case "Unauthorized":
            case "unauthorized":
                return "AUTH_REQUIRED";
            default:
                return "UNKNOWN";
        }
    }

    void stage(Stage stage) {
        this.stage = stage;
    }

    void httpStatus(int status) {
        httpStatus = status >= 100 && status <= 599 ? status : 0;
        if (httpStatus >= 300 || (status != 0 && httpStatus < 200)) {
            error = "HTTP_STATUS";
        }
    }

    void bytesWritten(int count) {
        bytes += count;
    }

    boolean hasBytes() {
        return bytes > 0;
    }

    void failure(Exception failure) {
        if (failure instanceof HlsDownloader.HttpStatusException) {
            HlsDownloader.HttpStatusException http = (HlsDownloader.HttpStatusException) failure;
            stage = http.playlist ? Stage.HLS_PLAYLIST_HTTP : Stage.HLS_SEGMENT_HTTP;
            httpStatus(http.status);
            error = "HTTP_STATUS";
        } else if (failure instanceof SecurityException) {
            error = "SECURITY";
        } else if (failure instanceof SocketTimeoutException) {
            error = "TIMEOUT";
        } else if (failure instanceof UnknownHostException) {
            error = "DNS";
        } else if (failure instanceof SSLException) {
            error = "TLS";
        } else if (failure instanceof MalformedURLException) {
            error = "INVALID_URL";
        } else if (failure instanceof FileNotFoundException) {
            error = "FILE_NOT_FOUND";
        } else if (failure instanceof IOException) {
            error = "IO";
        } else {
            error = "RUNTIME";
        }
    }

    void record(Context context, boolean saved) {
        // All fields are fixed labels, booleans or numbers; never serialize exception text,
        // URLs, file names, destination URIs, user names, post IDs or response headers.
        String line = (saved ? "SAVED" : "FAILED")
            + " source=" + source + " media=" + (video ? "video" : "image")
            + " usernameFolders=" + organizeByUsername + " stage=" + stage
            + " error=" + (!saved && "none".equals(error) ? "NO_RESULT" : error)
            + " http=" + (httpStatus == 0 ? "-" : Integer.toString(httpStatus))
            + " normalization=" + urlFacts.normalization + " query=" + urlFacts.query
            + " finalUrl=" + finalUrl + " serverError=" + serverError
            + " authChallenge=" + authChallenge
            + " finalHost=" + finalHost + " cacheAge=" + cacheAge + " errorBody=" + errorBody
            + " responseType=" + responseType
            + " cdnHint=" + cdnHint + " challengeHint=" + challengeHint
            + " cacheResult=" + cacheResult + " retryAfter=" + retryAfter
            + " nativeCache=" + nativeCache
            + " bytes=" + bytes + " elapsedMs=" + ((System.nanoTime() - started) / 1000000L);
        try {
            append(context, line, requestedForComparison, finalForComparison);
        } catch (RuntimeException ignored) {
            // Diagnostics must never interrupt a download.
        } finally {
            requestedForComparison = null;
            finalForComparison = null;
        }
    }

    private static synchronized void append(Context context, String line, String requested, String resolved) {
        SharedPreferences prefs = PatchSettings.preferences(context);
        String history = prefs.getString(KEY, "");
        String[] lines = history.isEmpty() ? new String[0] : history.split("\\n");
        StringBuilder bounded = new StringBuilder();
        for (int i = Math.max(0, lines.length - MAX_ENTRIES + 1); i < lines.length; i++) {
            bounded.append(lines[i]).append('\n');
        }
        SharedPreferences.Editor editor = prefs.edit();
        bounded.append(line).append(comparison(prefs, editor, requested, resolved));
        editor.putString(KEY, bounded.toString()).apply();
    }

    static synchronized String report(Context context) {
        String history = PatchSettings.preferences(context).getString(KEY, "");
        return "Rov3r VSCO download diagnostics (oldest first)\n"
            + (history.isEmpty() ? "No completed download attempts." : history);
    }

    static synchronized void clear(Context context) {
        PatchSettings.preferences(context).edit().remove(KEY).remove(COMPARISON_KEY)
            .remove(COMPARISON_SECRET).apply();
    }
}
