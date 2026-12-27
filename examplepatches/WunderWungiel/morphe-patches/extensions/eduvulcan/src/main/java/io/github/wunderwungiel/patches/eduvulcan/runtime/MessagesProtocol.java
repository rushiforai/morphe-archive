package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/** The app's own Messages requests. The native edits rename "mobile/" to "webmsg/" for exactly these paths. */
public final class MessagesProtocol {
    private static final String PREFIX = "/webmsg/";
    private static final Pattern MOBILE_MESSAGES = Pattern.compile("/mobile/(?:messages?|addressbook)(?:/|$)");
    /** Not used by the app. Codes 100, 108, 110 and 111 trigger account events and must never be returned. */
    private static final int FAILED = 9001;

    public enum Operation {
        RECEIVED("GET", "messages/received/byBox"),
        SENT("GET", "messages/sent/byBox"),
        DELETED("GET", "messages/deleted/byBox"),
        CONTACTS("GET", "addressbook"),
        STATUS("POST", "messages/status"),
        STATUSES("POST", "messages/statuses"),
        IMPORTANCE("POST", "messages/importance"),
        WITHDRAW("POST", "message/withdrawn"),
        SEND("POST", "messages");

        final String method;
        final String path;

        Operation(String method, String path) {
            this.method = method;
            this.path = path;
        }
    }

    private MessagesProtocol() { }

    /** Own unknown and original Messages paths too, so no mobile Messages request can leave the bridge. */
    public static boolean owns(String url) {
        String path = path(url);
        return path.contains(PREFIX) || MOBILE_MESSAGES.matcher(path).find();
    }

    @Nullable
    public static Operation operation(String method, String url) {
        String path = path(url);
        int start = path.indexOf(PREFIX);
        if (start < 0) return null;
        String name = path.substring(start + PREFIX.length());
        for (Operation operation : Operation.values()) {
            if (operation.method.equals(method) && operation.path.equals(name)) return operation;
        }
        return null;
    }

    public static Map<String, String> query(String url) {
        String raw = URI.create(url).getRawQuery();
        if (raw == null || raw.isEmpty()) return Collections.emptyMap();
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : raw.split("&")) {
            int split = pair.indexOf('=');
            try {
                values.put(URLDecoder.decode(split < 0 ? pair : pair.substring(0, split), "UTF-8"),
                    split < 0 ? "" : URLDecoder.decode(pair.substring(split + 1), "UTF-8"));
            } catch (UnsupportedEncodingException ex) {
                throw new IllegalStateException(ex);
            }
        }
        return values;
    }

    static String success(JsonElement value) {
        return envelope(value, 0, "OK");
    }

    static String failure() {
        return envelope(JsonNull.INSTANCE, FAILED, "Wiadomości są chwilowo niedostępne.");
    }

    private static String envelope(JsonElement value, int code, String message) {
        Date now = new Date();
        JsonObject status = new JsonObject();
        status.addProperty("Code", code);
        status.addProperty("Message", message);
        JsonObject answer = new JsonObject();
        answer.add("Envelope", value == null ? JsonNull.INSTANCE : value);
        answer.add("EnvelopeType", JsonNull.INSTANCE);
        answer.add("InResponseTo", JsonNull.INSTANCE);
        answer.addProperty("RequestId", UUID.randomUUID().toString());
        answer.add("Status", status);
        answer.addProperty("Timestamp", now.getTime());
        answer.addProperty("TimestampFormatted", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(now));
        return answer.toString();
    }

    private static String path(String url) {
        int end = url.length();
        for (char stop : new char[]{'?', '#'}) {
            int at = url.indexOf(stop);
            if (at >= 0) end = Math.min(end, at);
        }
        return url.substring(0, end);
    }
}
