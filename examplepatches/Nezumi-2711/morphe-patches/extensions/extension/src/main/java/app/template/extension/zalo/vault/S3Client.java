package app.template.extension.zalo.vault;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import app.template.extension.zalo.vault.crypto.StreamingAead;

/**
 * Minimal S3 client: GET, HEAD, PUT and DELETE of single objects and ListObjectsV2, with AWS Signature V4, path-style
 * addressing ({@code <endpoint>/<bucket>/<key>}), no SDK. Large uploads stream with
 * {@code UNSIGNED-PAYLOAD} (the body is still protected by TLS and by the object's own AEAD).
 * Not thread-confined; every call opens its own connection.
 */
final class S3Client {
    static final String UNSIGNED_PAYLOAD = "UNSIGNED-PAYLOAD";
    private static final String EMPTY_SHA256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
    private static final int CONNECT_TIMEOUT_MS = 20_000;
    private static final int READ_TIMEOUT_MS = 60_000;

    /** A non-2xx answer; {@link #status} is the HTTP code. */
    static final class S3Exception extends IOException {
        final int status;

        S3Exception(int status, String message) {
            super(message);
            this.status = status;
        }

        boolean isAuthFailure() {
            return status == 401 || status == 403;
        }
    }

    interface BodyWriter {
        void write(OutputStream out) throws IOException, GeneralSecurityException;
    }

    private final String endpoint;
    private final String region;
    private final String bucket;
    private final String accessKey;
    private final String secretKey;

    S3Client(String endpoint, String region, String bucket, String accessKey, String secretKey) {
        this.endpoint = endpoint;
        this.region = region;
        this.bucket = bucket;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
    }

    /** True when the object exists, false on 404. */
    boolean exists(String key) throws IOException {
        HttpURLConnection connection = open("HEAD", key, EMPTY_SHA256, -1);
        try {
            int status = connection.getResponseCode();
            if (status == 404) return false;
            if (status / 100 == 2) return true;
            throw new S3Exception(status, "HEAD " + status);
        } finally {
            connection.disconnect();
        }
    }

    /** Deletes the object; one that is already gone counts as deleted. */
    void delete(String key) throws IOException {
        HttpURLConnection connection = open("DELETE", key, EMPTY_SHA256, -1);
        try {
            int status = connection.getResponseCode();
            if (status / 100 != 2 && status != 404) throw new S3Exception(status, "DELETE " + status + readError(connection));
        } finally {
            connection.disconnect();
        }
    }

    /** Every object in the bucket, over as many requests as it takes (1000 objects each). */
    List<S3Listing.Listed> list() throws IOException {
        List<S3Listing.Listed> out = new ArrayList<>();
        String token = null;
        do {
            // Query parameters sorted by name, as the signature needs them.
            String query = (token == null ? "" : "continuation-token=" + encodeSegment(token) + "&") + "list-type=2&max-keys=1000";
            HttpURLConnection connection = open("GET", null, query, EMPTY_SHA256, -1);
            try {
                int status = connection.getResponseCode();
                if (status / 100 != 2) throw new S3Exception(status, "LIST " + status + readError(connection));
                String next;
                try (InputStream in = connection.getInputStream()) {
                    next = S3Listing.parse(in, out);
                }
                if (next != null && next.equals(token)) throw new IOException("listing does not advance");
                token = next;
            } finally {
                connection.disconnect();
            }
        } while (token != null);
        return out;
    }

    /** The first {@code length} bytes of the object (all of a shorter one); null on 404. */
    byte[] getStart(String key, int length) throws IOException {
        HttpURLConnection connection = open("GET", key, EMPTY_SHA256, -1);
        try {
            connection.setRequestProperty("Range", "bytes=0-" + (length - 1));
            int status = connection.getResponseCode();
            if (status == 404) return null;
            if (status / 100 != 2) throw new S3Exception(status, "GET " + status + readError(connection));
            // A server that ignores Range sends everything: stop after the part.
            byte[] buffer = new byte[length];
            return Arrays.copyOf(buffer, StreamingAead.readFully(connection.getInputStream(), buffer, length));
        } finally {
            connection.disconnect();
        }
    }

    /** Opens a GET; returns null on 404. The caller closes the stream (which disconnects). */
    Download get(String key) throws IOException {
        HttpURLConnection connection = open("GET", key, EMPTY_SHA256, -1);
        int status = connection.getResponseCode();
        if (status == 404) {
            connection.disconnect();
            return null;
        }
        if (status / 100 != 2) {
            String body = readError(connection);
            connection.disconnect();
            throw new S3Exception(status, "GET " + status + body);
        }
        return new Download(connection);
    }

    /** Small object GET; null on 404. */
    byte[] getBytes(String key) throws IOException {
        return getBytes(key, 1 << 20);
    }

    byte[] getBytes(String key, int limit) throws IOException {
        Download download = get(key);
        if (download == null) return null;
        try (InputStream in = download.stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) >= 0) {
                out.write(buffer, 0, count);
                if (out.size() > limit) throw new IOException("object too large");
            }
            return out.toByteArray();
        }
    }

    void putBytes(String key, byte[] body) throws IOException {
        put(key, body.length, sha256Hex(body), out -> out.write(body));
    }

    /** Streams exactly {@code length} bytes from {@code writer} as the object body. */
    void put(String key, long length, String payloadHash, BodyWriter writer) throws IOException {
        HttpURLConnection connection = open("PUT", key, payloadHash, length);
        try {
            try (OutputStream out = connection.getOutputStream()) {
                writer.write(out);
            } catch (GeneralSecurityException failure) {
                throw new IOException("encryption failed", failure);
            }
            int status = connection.getResponseCode();
            if (status / 100 != 2) throw new S3Exception(status, "PUT " + status + readError(connection));
        } finally {
            connection.disconnect();
        }
    }

    static final class Download {
        final InputStream stream;
        final long length;

        Download(HttpURLConnection connection) throws IOException {
            InputStream raw = connection.getInputStream();
            this.length = connection.getContentLengthLong();
            this.stream = new java.io.FilterInputStream(raw) {
                @Override
                public void close() throws IOException {
                    try {
                        super.close();
                    } finally {
                        connection.disconnect();
                    }
                }
            };
        }
    }

    private HttpURLConnection open(String method, String key, String payloadHash, long length) throws IOException {
        return open(method, key, "", payloadHash, length);
    }

    /** {@code key} null addresses the bucket; {@code query} is already encoded and sorted. */
    private HttpURLConnection open(String method, String key, String query, String payloadHash, long length)
            throws IOException {
        String path = "/" + encodeSegment(bucket) + (key == null ? "" : "/" + encodePath(key));
        URL url = new URL(endpoint + path + (query.isEmpty() ? "" : "?" + query));
        if (!"https".equalsIgnoreCase(url.getProtocol()) && !"http".equalsIgnoreCase(url.getProtocol())) {
            throw new IOException("unsupported endpoint scheme");
        }
        String host = url.getHost();
        int port = url.getPort();
        if (port != -1 && port != url.getDefaultPort()) host = host + ":" + port;
        String canonicalUri = (url.getPath() == null || url.getPath().isEmpty()) ? "/" : url.getPath();
        // The endpoint may carry a base path; the signature covers the full path that is sent.
        canonicalUri = canonicalUri.substring(0, canonicalUri.length() - path.length()) + path;

        Date now = new Date();
        String amzDate = format("yyyyMMdd'T'HHmmss'Z'", now);
        String day = format("yyyyMMdd", now);
        String scope = day + "/" + region + "/s3/aws4_request";
        String signedHeaders = "host;x-amz-content-sha256;x-amz-date";
        String canonicalRequest = method + "\n" + canonicalUri + "\n" + query + "\n"
            + "host:" + host + "\n"
            + "x-amz-content-sha256:" + payloadHash + "\n"
            + "x-amz-date:" + amzDate + "\n\n"
            + signedHeaders + "\n" + payloadHash;
        String signature;
        try {
            String stringToSign = "AWS4-HMAC-SHA256\n" + amzDate + "\n" + scope + "\n"
                + sha256Hex(canonicalRequest.getBytes(StandardCharsets.UTF_8));
            byte[] signingKey = hmac(("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8), day);
            signingKey = hmac(signingKey, region);
            signingKey = hmac(signingKey, "s3");
            signingKey = hmac(signingKey, "aws4_request");
            signature = hex(hmac(signingKey, stringToSign));
        } catch (GeneralSecurityException failure) {
            throw new IOException("signing failed", failure);
        }

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setRequestMethod(method);
        connection.setRequestProperty("x-amz-date", amzDate);
        connection.setRequestProperty("x-amz-content-sha256", payloadHash);
        connection.setRequestProperty("Authorization", "AWS4-HMAC-SHA256 Credential=" + accessKey + "/" + scope
            + ", SignedHeaders=" + signedHeaders + ", Signature=" + signature);
        if ("PUT".equals(method)) {
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(length);
            connection.setRequestProperty("Content-Type", "application/octet-stream");
        }
        return connection;
    }

    private static String readError(HttpURLConnection connection) {
        try (InputStream error = connection.getErrorStream()) {
            if (error == null) return "";
            byte[] buffer = new byte[512];
            int count = error.read(buffer);
            if (count <= 0) return "";
            String text = new String(buffer, 0, count, StandardCharsets.UTF_8);
            int start = text.indexOf("<Code>");
            int end = text.indexOf("</Code>");
            return start >= 0 && end > start ? " " + text.substring(start + 6, end) : "";
        } catch (IOException | RuntimeException ignored) {
            return "";
        }
    }

    private static String format(String pattern, Date date) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(date);
    }

    /** S3 URI encoding of one path segment (RFC 3986 unreserved characters kept). */
    static String encodeSegment(String value) {
        StringBuilder out = new StringBuilder();
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xFF;
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '-' || c == '_' || c == '.' || c == '~') {
                out.append((char) c);
            } else {
                out.append('%').append(Character.toUpperCase(Character.forDigit(c >> 4, 16)))
                    .append(Character.toUpperCase(Character.forDigit(c & 15, 16)));
            }
        }
        return out.toString();
    }

    static String encodePath(String key) {
        StringBuilder out = new StringBuilder();
        String[] parts = key.split("/", -1);
        for (int index = 0; index < parts.length; index++) {
            if (index > 0) out.append('/');
            out.append(encodeSegment(parts[index]));
        }
        return out.toString();
    }

    private static byte[] hmac(byte[] key, String data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    static String sha256Hex(byte[] data) throws IOException {
        try {
            return hex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (GeneralSecurityException failure) {
            throw new IOException(failure);
        }
    }

    static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            out.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
        }
        return out.toString();
    }
}
