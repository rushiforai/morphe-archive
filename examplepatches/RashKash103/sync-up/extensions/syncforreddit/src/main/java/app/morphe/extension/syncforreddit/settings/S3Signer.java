package app.morphe.extension.syncforreddit.settings;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.SortedMap;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Signs a request to S3-compatible storage with AWS Signature Version 4.
 *
 * <p><b>Written out rather than taken from an SDK.</b> The whole of the protocol a backup needs
 * is four requests, and signing them is a canonical form of the request hashed and keyed four
 * times over. The AWS SDK would be several megabytes of dependency inside a patched app for the
 * sake of these hundred lines, and it would bring okio with it under its own name — which the
 * app holds under another and which throws {@code NoClassDefFoundError} when named.
 *
 * <p>Nothing here touches Android, so it is checked offline against the examples AWS publishes
 * in its own documentation of the scheme.
 */
public final class S3Signer {
    public static final String ALGORITHM = "AWS4-HMAC-SHA256";

    /** What an empty body hashes to, which is every request here but an upload. */
    public static final String EMPTY_PAYLOAD =
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private S3Signer() {}

    /**
     * @param method       The HTTP method, as sent.
     * @param canonicalUri The path, already encoded, beginning with a slash.
     * @param query        The query parameters, not yet encoded, in sorted order.
     * @param headers      Every header to sign, names in lower case, in sorted order. It must
     *                     carry {@code host}, {@code x-amz-content-sha256}, and
     *                     {@code x-amz-date}.
     * @param payloadHash  The hex SHA-256 of the body, as also sent in a header.
     * @param amzDate      The moment, as {@code yyyyMMdd'T'HHmmss'Z'} in UTC.
     * @return The value of the {@code Authorization} header.
     */
    public static String authorization(String method, String canonicalUri,
                                       SortedMap<String, String> query,
                                       SortedMap<String, String> headers,
                                       String payloadHash, String amzDate, String region,
                                       String accessKey, String secretKey) {
        StringBuilder canonicalHeaders = new StringBuilder();
        StringBuilder signedHeaders = new StringBuilder();
        for (Map.Entry<String, String> header : headers.entrySet()) {
            canonicalHeaders.append(header.getKey()).append(':')
                    .append(header.getValue().trim()).append('\n');
            if (signedHeaders.length() > 0) {
                signedHeaders.append(';');
            }
            signedHeaders.append(header.getKey());
        }

        String canonicalRequest = method + '\n'
                + canonicalUri + '\n'
                + canonicalQuery(query) + '\n'
                + canonicalHeaders + '\n'
                + signedHeaders + '\n'
                + payloadHash;

        String day = amzDate.substring(0, 8);
        String scope = day + '/' + region + "/s3/aws4_request";
        String toSign = ALGORITHM + '\n'
                + amzDate + '\n'
                + scope + '\n'
                + hex(sha256(canonicalRequest.getBytes(StandardCharsets.UTF_8)));

        byte[] key = hmac(("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8), day);
        key = hmac(key, region);
        key = hmac(key, "s3");
        key = hmac(key, "aws4_request");
        String signature = hex(hmac(key, toSign));

        return ALGORITHM + " Credential=" + accessKey + '/' + scope
                + ", SignedHeaders=" + signedHeaders
                + ", Signature=" + signature;
    }

    /** @return The query as it is both signed and sent: each part encoded, in sorted order. */
    public static String canonicalQuery(SortedMap<String, String> query) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, String> each : query.entrySet()) {
            if (out.length() > 0) {
                out.append('&');
            }
            out.append(encode(each.getKey(), false)).append('=')
                    .append(encode(each.getValue() == null ? "" : each.getValue(), false));
        }
        return out.toString();
    }

    /**
     * Encodes as S3 insists: everything but the unreserved characters, in upper case hex, with
     * a space as {@code %20} rather than a plus.
     *
     * @param keepSlash Whether a slash is left alone, which it is in a path and not in a query.
     */
    public static String encode(String value, boolean keepSlash) {
        StringBuilder out = new StringBuilder();
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            char c = (char) (b & 0xff);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '-' || c == '_' || c == '.' || c == '~' || (keepSlash && c == '/')) {
                out.append(c);
            } else {
                out.append('%').append(Character.toUpperCase(HEX[(b >> 4) & 0xf]))
                        .append(Character.toUpperCase(HEX[b & 0xf]));
            }
        }
        return out.toString();
    }

    public static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    private static byte[] hmac(byte[] key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC-SHA256 is not available", ex);
        }
    }

    public static String hex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int at = 0; at < bytes.length; at++) {
            out[at * 2] = HEX[(bytes[at] >> 4) & 0xf];
            out[at * 2 + 1] = HEX[bytes[at] & 0xf];
        }
        return new String(out);
    }
}
