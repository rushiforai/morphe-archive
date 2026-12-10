package app.morphe.extension.syncforreddit.settings;

import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.SortedMap;
import java.util.TimeZone;
import java.util.TreeMap;

import javax.net.ssl.SSLException;

/**
 * The four requests a backup needs of S3-compatible storage: put one, fetch one, list them, and
 * take one away.
 *
 * <p><b>Over {@code HttpURLConnection}, never the app's okhttp.</b> The app's clients carry this
 * bundle's interceptors and Sync's own, none of which have any business with a backup, and a
 * request body written through okhttp's sink would name okio — which is in the app under another
 * name and throws the moment it is reached.
 *
 * <p>Nothing here is ever called on the drawing thread. Every caller is a background thread,
 * and every request is bounded, because storage that does not answer must cost a reader a few
 * seconds and not a hung screen.
 */
final class S3Client {
    private static final int CONNECTING = 10_000;
    private static final int READING = 30_000;

    /** What S3 lists at most per page; the list asks again where there are more. */
    private static final int PAGE = 1000;

    /** A refusal or a failure, worded for a reader rather than for a log. */
    static final class Failure extends Exception {
        Failure(String message) {
            super(message);
        }
    }

    private final String endpoint;
    private final String region;
    private final String bucket;
    private final boolean pathStyle;
    private final String accessKey;
    private final String secretKey;

    private S3Client(String endpoint, String region, String bucket, boolean pathStyle,
                     String accessKey, String secretKey) {
        this.endpoint = endpoint;
        this.region = region;
        this.bucket = bucket;
        this.pathStyle = pathStyle;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
    }

    /** @return A client for whatever is set now, or a failure saying what is missing. */
    static S3Client fromSettings() throws Failure {
        if (S3Settings.endpoint().isEmpty()) {
            throw new Failure("No endpoint is set.");
        }
        if (S3Settings.bucket().isEmpty()) {
            throw new Failure("No bucket is set.");
        }
        if (S3Settings.accessKey().isEmpty() || S3Settings.secretKey().isEmpty()) {
            throw new Failure("The access key ID and the secret access key are both needed.");
        }
        return new S3Client(S3Settings.endpoint(), S3Settings.region(), S3Settings.bucket(),
                S3Settings.pathStyle(), S3Settings.accessKey(), S3Settings.secretKey());
    }

    void put(String key, byte[] body, String contentType) throws Failure {
        SortedMap<String, String> none = new TreeMap<>();
        request("PUT", key, none, body, contentType);
    }

    byte[] get(String key) throws Failure {
        return request("GET", key, new TreeMap<>(), null, null);
    }

    void delete(String key) throws Failure {
        request("DELETE", key, new TreeMap<>(), null, null);
    }

    /** @return Every object key under the prefix, across as many pages as it takes. */
    List<String> list(String prefix) throws Failure {
        List<String> keys = new ArrayList<>();
        String continuation = null;
        // Bounded, so that a server answering truncated for ever cannot keep this going.
        for (int page = 0; page < 100; page++) {
            SortedMap<String, String> query = new TreeMap<>();
            query.put("list-type", "2");
            query.put("max-keys", String.valueOf(PAGE));
            query.put("prefix", prefix);
            if (continuation != null) {
                query.put("continuation-token", continuation);
            }
            byte[] answer = request("GET", "", query, null, null);
            continuation = readListing(answer, keys);
            if (continuation == null) {
                break;
            }
        }
        return keys;
    }

    /** Reads one page of a listing into the keys. @return The next page's token, or null. */
    private static String readListing(byte[] answer, List<String> keys) throws Failure {
        try {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(new ByteArrayInputStream(answer), "UTF-8");
            boolean inContents = false;
            boolean truncated = false;
            String token = null;
            for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT;
                 event = parser.next()) {
                if (event == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    if ("Contents".equals(name)) {
                        inContents = true;
                    } else if ("Key".equals(name) && inContents) {
                        keys.add(parser.nextText());
                    } else if ("IsTruncated".equals(name)) {
                        truncated = "true".equalsIgnoreCase(parser.nextText().trim());
                    } else if ("NextContinuationToken".equals(name)) {
                        token = parser.nextText();
                    }
                } else if (event == XmlPullParser.END_TAG && "Contents".equals(parser.getName())) {
                    inContents = false;
                }
            }
            return truncated && token != null && !token.isEmpty() ? token : null;
        } catch (Exception ex) {
            throw new Failure("The storage answered with something that is not a listing.");
        }
    }

    // region One request

    private byte[] request(String method, String key, SortedMap<String, String> query,
                           byte[] body, String contentType) throws Failure {
        HttpURLConnection connection = null;
        try {
            URL base = new URL(endpoint);
            String basePath = base.getPath() == null ? "" : base.getPath();
            while (basePath.endsWith("/")) {
                basePath = basePath.substring(0, basePath.length() - 1);
            }

            String host = base.getHost();
            int port = base.getPort();
            if (!pathStyle) {
                host = bucket + "." + host;
            }
            String hostHeader = port == -1 || port == base.getDefaultPort()
                    ? host : host + ":" + port;

            String path = basePath + (pathStyle ? "/" + S3Signer.encode(bucket, false) : "")
                    + "/" + S3Signer.encode(key, true);

            String queryText = S3Signer.canonicalQuery(query);
            URL url = new URL(base.getProtocol(), host, port,
                    path + (queryText.isEmpty() ? "" : "?" + queryText));

            byte[] payload = body == null ? new byte[0] : body;
            String payloadHash = body == null
                    ? S3Signer.EMPTY_PAYLOAD : S3Signer.hex(S3Signer.sha256(payload));

            SimpleDateFormat stamp = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US);
            stamp.setTimeZone(TimeZone.getTimeZone("UTC"));
            String amzDate = stamp.format(new Date());

            SortedMap<String, String> headers = new TreeMap<>();
            headers.put("host", hostHeader);
            headers.put("x-amz-content-sha256", payloadHash);
            headers.put("x-amz-date", amzDate);

            String authorization = S3Signer.authorization(method, path, query, headers,
                    payloadHash, amzDate, region, accessKey, secretKey);

            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(CONNECTING);
            connection.setReadTimeout(READING);
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod(method);
            connection.setRequestProperty("Authorization", authorization);
            connection.setRequestProperty("x-amz-content-sha256", payloadHash);
            connection.setRequestProperty("x-amz-date", amzDate);
            // Identity, so the body read back is the body the storage holds.
            connection.setRequestProperty("Accept-Encoding", "identity");

            if (body != null) {
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(payload.length);
                if (contentType != null) {
                    connection.setRequestProperty("Content-Type", contentType);
                }
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(payload);
                }
            }

            int code = connection.getResponseCode();
            if (code >= 200 && code < 300) {
                return readAll(connection.getInputStream());
            }
            byte[] error = readAll(connection.getErrorStream());
            throw new Failure(explain(code, error));
        } catch (Failure failure) {
            throw failure;
        } catch (UnknownHostException ex) {
            throw new Failure("Could not find the endpoint. " + check("Check its address"
                    + (pathStyle ? "." : ", or turn on path-style addressing.")));
        } catch (SocketTimeoutException ex) {
            throw new Failure("The storage did not answer in time.");
        } catch (SSLException ex) {
            throw new Failure("Could not make a secure connection to the endpoint.");
        } catch (IOException ex) {
            throw new Failure("Could not reach the storage: " + ex.getMessage());
        } catch (Exception ex) {
            throw new Failure("Could not ask the storage: " + ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        if (in == null) {
            return new byte[0];
        }
        try (InputStream from = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = from.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    /**
     * @return What to do about it: the advice, or where the build is locked and nothing here can
     *         be changed, who can.
     */
    private static String check(String advice) {
        return S3Settings.locked()
                ? "Whoever patched this app has to correct the storage settings."
                : advice;
    }

    /** @return What a refusal means, from the code S3 puts in the body where it puts one. */
    private String explain(int status, byte[] body) {
        String code = errorCode(body);
        if ("AccessDenied".equals(code)) {
            // Garage answers a wrong secret and an unknown key as AccessDenied too, and says
            // which in the message, so that a typo is not reported as a missing permission.
            String message = tagIn(body, "Message");
            if (message != null && message.contains("Invalid signature")) {
                code = "SignatureDoesNotMatch";
            } else if (message != null && message.contains("No such key")) {
                code = "InvalidAccessKeyId";
            }
        }
        if (code != null) {
            switch (code) {
                case "SignatureDoesNotMatch":
                    return "The secret access key does not match the access key ID.";
                case "InvalidAccessKeyId":
                    return "The storage does not recognise the access key ID.";
                case "NoSuchBucket":
                    return "There is no bucket called " + bucket + ".";
                case "AccessDenied":
                    return "The key is not allowed to do this in " + bucket + ".";
                case "NoSuchKey":
                    return "That backup is no longer in the bucket.";
                case "AuthorizationHeaderMalformed":
                case "InvalidRegion":
                    return "The region does not match the bucket's. " + check("Check the region.");
                case "RequestTimeTooSkewed":
                    return "This device's clock is too far out for the storage to accept.";
                case "PermanentRedirect":
                    return "The bucket is in another region or at another endpoint.";
                default:
                    return "The storage refused: " + code + " (" + status + ").";
            }
        }
        if (status == 301 || status == 307) {
            return "The bucket is in another region or at another endpoint.";
        }
        if (status == 403) {
            return "The storage refused the key (403).";
        }
        if (status == 404) {
            return "Nothing was found at that address. "
                    + check("Check the endpoint and the bucket.");
        }
        return "The storage answered " + status + ".";
    }

    private static String errorCode(byte[] body) {
        return tagIn(body, "Code");
    }

    /** @return The text of the first such element in an error body, or null. */
    private static String tagIn(byte[] body, String tag) {
        if (body == null || body.length == 0) {
            return null;
        }
        String text = new String(body, StandardCharsets.UTF_8);
        int open = text.indexOf("<" + tag + ">");
        int close = text.indexOf("</" + tag + ">");
        if (open < 0 || close <= open) {
            return null;
        }
        return text.substring(open + tag.length() + 2, close).trim();
    }

    // endregion
}
