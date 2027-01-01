package dev.cliplink.extension.core;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * One protocol message. A message has a {@link Type} and the fields of that type.
 * Fields that do not belong to the type are null (or 0).
 * Use the static factory methods to build a message. Use {@link #fromJson} to read one.
 * {@link #validate()} mirrors the rules of the Rust reference ({@code Message::validate}).
 */
public final class Message {
    public enum Type {
        PAIR_REQUEST,
        PAIR_OK,
        PAIR_ERROR,
        HELLO,
        IMAGE_SYNC_STATE,
        SET_IMAGE_SYNC,
        CLIP_TEXT,
        CLIP_IMAGE_META,
        IMAGE_CHUNK,
        ACK,
        PING,
        PONG,
        REVOKE,
        ERROR
    }

    public final Type type;
    public int v;
    public String desktopId;
    public String desktopName;
    public String nonceD;
    public String proofD;
    public String phoneId;
    public String phoneName;
    public String nonceP;
    public String proofP;
    public String code;
    public String message;
    public String deviceId;
    public String deviceName;
    public String role;
    public Boolean imageSettings;
    public boolean enabled;
    public String id;
    public String origin;
    public String hash;
    public long ts;
    public String text;
    public String mime;
    public long size;
    public long width;
    public long height;
    public long chunks;
    public long index;
    public String data;
    public long n;
    public String reason;

    private Message(Type type) {
        this.type = type;
    }

    // ---------------------------------------------------------------------------------------
    // Factories
    // ---------------------------------------------------------------------------------------

    public static Message pairRequest(String desktopId, String desktopName, String nonceD, String proofD) {
        Message m = new Message(Type.PAIR_REQUEST);
        m.v = Limits.PROTOCOL_VERSION;
        m.desktopId = desktopId;
        m.desktopName = desktopName;
        m.nonceD = nonceD;
        m.proofD = proofD;
        return m;
    }

    public static Message pairOk(String phoneId, String phoneName, String nonceP, String proofP) {
        Message m = new Message(Type.PAIR_OK);
        m.v = Limits.PROTOCOL_VERSION;
        m.phoneId = phoneId;
        m.phoneName = phoneName;
        m.nonceP = nonceP;
        m.proofP = proofP;
        return m;
    }

    public static Message pairError(String code, String text) {
        Message m = new Message(Type.PAIR_ERROR);
        m.code = code;
        m.message = text;
        return m;
    }

    public static Message hello(String deviceId, String deviceName, String role) {
        Message m = new Message(Type.HELLO);
        m.v = Limits.PROTOCOL_VERSION;
        m.deviceId = deviceId;
        m.deviceName = deviceName;
        m.role = role;
        return m;
    }

    public static Message hello(String deviceId, String deviceName, String role, boolean imageSettings) {
        Message m = hello(deviceId, deviceName, role);
        m.imageSettings = Boolean.valueOf(imageSettings);
        return m;
    }

    public static Message imageSyncState(boolean enabled) {
        Message m = new Message(Type.IMAGE_SYNC_STATE);
        m.enabled = enabled;
        return m;
    }

    public static Message setImageSync(boolean enabled) {
        Message m = new Message(Type.SET_IMAGE_SYNC);
        m.enabled = enabled;
        return m;
    }

    public static Message clipText(String id, String origin, String hash, long ts, String text) {
        Message m = new Message(Type.CLIP_TEXT);
        m.id = id;
        m.origin = origin;
        m.hash = hash;
        m.ts = ts;
        m.text = text;
        return m;
    }

    public static Message clipImageMeta(String id, String origin, String hash, long ts, String mime,
            long size, long width, long height, long chunks) {
        Message m = new Message(Type.CLIP_IMAGE_META);
        m.id = id;
        m.origin = origin;
        m.hash = hash;
        m.ts = ts;
        m.mime = mime;
        m.size = size;
        m.width = width;
        m.height = height;
        m.chunks = chunks;
        return m;
    }

    public static Message imageChunk(String id, long index, String data) {
        Message m = new Message(Type.IMAGE_CHUNK);
        m.id = id;
        m.index = index;
        m.data = data;
        return m;
    }

    public static Message ack(String id) {
        Message m = new Message(Type.ACK);
        m.id = id;
        return m;
    }

    public static Message ping(long n) {
        Message m = new Message(Type.PING);
        m.n = n;
        return m;
    }

    public static Message pong(long n) {
        Message m = new Message(Type.PONG);
        m.n = n;
        return m;
    }

    public static Message revoke(String reason) {
        Message m = new Message(Type.REVOKE);
        m.reason = reason;
        return m;
    }

    public static Message error(String code, String text) {
        Message m = new Message(Type.ERROR);
        m.code = code;
        m.message = text;
        return m;
    }

    // ---------------------------------------------------------------------------------------
    // JSON out
    // ---------------------------------------------------------------------------------------

    /** Writes the message as JSON. Keys are camelCase. Optional fields that are null are left out. */
    public String toJson() {
        Json.Writer w = Json.writer().string("type", type.name());
        switch (type) {
            case PAIR_REQUEST:
                w.number("v", v).string("desktopId", desktopId).string("desktopName", desktopName)
                        .string("nonceD", nonceD).string("proofD", proofD);
                break;
            case PAIR_OK:
                w.number("v", v).string("phoneId", phoneId).string("phoneName", phoneName)
                        .string("nonceP", nonceP).string("proofP", proofP);
                break;
            case PAIR_ERROR:
            case ERROR:
                w.string("code", code);
                if (message != null) {
                    w.string("message", message);
                }
                break;
            case HELLO:
                w.number("v", v).string("deviceId", deviceId).string("deviceName", deviceName)
                        .string("role", role);
                if (imageSettings != null) {
                    w.bool("imageSettings", imageSettings.booleanValue());
                }
                break;
            case IMAGE_SYNC_STATE:
            case SET_IMAGE_SYNC:
                w.bool("enabled", enabled);
                break;
            case CLIP_TEXT:
                w.string("id", id).string("origin", origin).string("hash", hash).number("ts", ts)
                        .string("text", text);
                break;
            case CLIP_IMAGE_META:
                w.string("id", id).string("origin", origin).string("hash", hash).number("ts", ts)
                        .string("mime", mime).number("size", size).number("width", width)
                        .number("height", height).number("chunks", chunks);
                break;
            case IMAGE_CHUNK:
                w.string("id", id).number("index", index).string("data", data);
                break;
            case ACK:
                w.string("id", id);
                break;
            case PING:
            case PONG:
                w.number("n", n);
                break;
            case REVOKE:
                if (reason != null) {
                    w.string("reason", reason);
                }
                break;
            default:
                throw new IllegalStateException("unknown type");
        }
        return w.build();
    }

    public byte[] toJsonUtf8() {
        return toJson().getBytes(StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------------------------------
    // JSON in
    // ---------------------------------------------------------------------------------------

    /** Reads and validates a message from a payload. Unknown fields are ignored like the Rust side. */
    public static Message parse(byte[] payload) throws ProtocolException {
        Map<String, Object> map;
        try {
            map = Json.parse(payload);
        } catch (JsonException e) {
            throw new ProtocolException("bad JSON: " + e.getMessage());
        }
        Message m = fromMap(map);
        m.validate();
        return m;
    }

    /**
     * Reads a message but does not run {@link #validate()}. The pairing window uses this to
     * answer a wrong version with the code "version" and not with "bad_request".
     */
    public static Message parseUnvalidated(byte[] payload) throws ProtocolException {
        try {
            return fromMap(Json.parse(payload));
        } catch (JsonException e) {
            throw new ProtocolException("bad JSON: " + e.getMessage());
        }
    }

    /** Reads a message from a parsed object. It does not run {@link #validate()}. */
    public static Message fromMap(Map<String, Object> map) throws ProtocolException {
        String typeName = reqString(map, "type");
        Type type;
        try {
            type = Type.valueOf(typeName);
        } catch (IllegalArgumentException e) {
            throw new ProtocolException("unknown message type");
        }
        Message m = new Message(type);
        switch (type) {
            case PAIR_REQUEST:
                m.v = reqVersion(map);
                m.desktopId = reqString(map, "desktopId");
                m.desktopName = reqString(map, "desktopName");
                m.nonceD = reqString(map, "nonceD");
                m.proofD = reqString(map, "proofD");
                break;
            case PAIR_OK:
                m.v = reqVersion(map);
                m.phoneId = reqString(map, "phoneId");
                m.phoneName = reqString(map, "phoneName");
                m.nonceP = reqString(map, "nonceP");
                m.proofP = reqString(map, "proofP");
                break;
            case PAIR_ERROR:
            case ERROR:
                m.code = reqString(map, "code");
                m.message = optString(map, "message");
                break;
            case HELLO:
                m.v = reqVersion(map);
                m.deviceId = reqString(map, "deviceId");
                m.deviceName = reqString(map, "deviceName");
                m.role = reqString(map, "role");
                if (!"phone".equals(m.role) && !"desktop".equals(m.role)) {
                    throw new ProtocolException("bad role");
                }
                m.imageSettings = optBoolean(map, "imageSettings");
                break;
            case IMAGE_SYNC_STATE:
            case SET_IMAGE_SYNC:
                m.enabled = reqBoolean(map, "enabled");
                break;
            case CLIP_TEXT:
                m.id = reqString(map, "id");
                m.origin = reqString(map, "origin");
                m.hash = reqString(map, "hash");
                m.ts = reqUnsigned(map, "ts", Long.MAX_VALUE);
                m.text = reqString(map, "text");
                break;
            case CLIP_IMAGE_META:
                m.id = reqString(map, "id");
                m.origin = reqString(map, "origin");
                m.hash = reqString(map, "hash");
                m.ts = reqUnsigned(map, "ts", Long.MAX_VALUE);
                m.mime = reqString(map, "mime");
                m.size = reqUnsigned(map, "size", Long.MAX_VALUE);
                m.width = reqUnsigned(map, "width", 0xFFFFFFFFL);
                m.height = reqUnsigned(map, "height", 0xFFFFFFFFL);
                m.chunks = reqUnsigned(map, "chunks", 0xFFFFFFFFL);
                break;
            case IMAGE_CHUNK:
                m.id = reqString(map, "id");
                m.index = reqUnsigned(map, "index", 0xFFFFFFFFL);
                m.data = reqString(map, "data");
                break;
            case ACK:
                m.id = reqString(map, "id");
                break;
            case PING:
            case PONG:
                m.n = reqUnsigned(map, "n", Long.MAX_VALUE);
                break;
            case REVOKE:
                m.reason = optString(map, "reason");
                break;
            default:
                throw new ProtocolException("unknown message type");
        }
        return m;
    }

    private static String reqString(Map<String, Object> map, String key) throws ProtocolException {
        Object value = map.get(key);
        if (!(value instanceof String)) {
            throw new ProtocolException("field " + key + " must be a string");
        }
        return (String) value;
    }

    private static String optString(Map<String, Object> map, String key) throws ProtocolException {
        Object value = map.get(key);
        if (value == null || value == Json.NULL) {
            return null;
        }
        if (!(value instanceof String)) {
            throw new ProtocolException("field " + key + " must be a string");
        }
        return (String) value;
    }

    private static boolean reqBoolean(Map<String, Object> map, String key) throws ProtocolException {
        Object value = map.get(key);
        if (!(value instanceof Boolean)) {
            throw new ProtocolException("field " + key + " must be a boolean");
        }
        return ((Boolean) value).booleanValue();
    }

    private static Boolean optBoolean(Map<String, Object> map, String key) throws ProtocolException {
        Object value = map.get(key);
        if (value == null || value == Json.NULL) {
            return null;
        }
        if (!(value instanceof Boolean)) {
            throw new ProtocolException("field " + key + " must be a boolean");
        }
        return (Boolean) value;
    }

    private static long reqUnsigned(Map<String, Object> map, String key, long max) throws ProtocolException {
        Object value = map.get(key);
        if (!(value instanceof Long)) {
            throw new ProtocolException("field " + key + " must be an integer");
        }
        long number = ((Long) value).longValue();
        if (number < 0 || number > max) {
            throw new ProtocolException("field " + key + " is out of range");
        }
        return number;
    }

    private static int reqVersion(Map<String, Object> map) throws ProtocolException {
        // The version is read as a number. A wrong value is a validation error, not a type error.
        return (int) reqUnsigned(map, "v", 0xFFFFFFFFL);
    }

    // ---------------------------------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------------------------------

    /** Checks the rules that JSON parsing cannot check. */
    public void validate() throws ProtocolException {
        switch (type) {
            case PAIR_REQUEST:
                requireVersion();
                require(DeviceIds.isValid(desktopId), "bad desktop ID");
                require(utf8Length(desktopName) <= Limits.MAX_NAME_BYTES, "desktop name too long");
                break;
            case PAIR_OK:
                requireVersion();
                require(DeviceIds.isValid(phoneId), "bad phone ID");
                require(utf8Length(phoneName) <= Limits.MAX_NAME_BYTES, "phone name too long");
                break;
            case HELLO:
                requireVersion();
                require(DeviceIds.isValid(deviceId), "bad device ID");
                require(utf8Length(deviceName) <= Limits.MAX_NAME_BYTES, "device name too long");
                break;
            case CLIP_TEXT:
                requireClipIdentity();
                require(!text.isEmpty(), "empty text");
                require(utf8Length(text) <= Limits.MAX_TEXT_BYTES, "text too large");
                break;
            case CLIP_IMAGE_META:
                requireClipIdentity();
                require(Limits.isAllowedImageMime(mime), "image type not allowed");
                require(size > 0 && size <= Limits.MAX_IMAGE_BYTES, "image size out of range");
                require(width > 0 && height > 0 && width <= Limits.MAX_IMAGE_SIDE
                        && height <= Limits.MAX_IMAGE_SIDE
                        && width * height <= Limits.MAX_IMAGE_PIXELS, "image dimensions out of range");
                require(chunks > 0 && chunks <= Limits.MAX_IMAGE_CHUNKS, "chunk count out of range");
                require(size <= chunks * Limits.MAX_CHUNK_BYTES && chunks <= size,
                        "chunk count does not fit the size");
                break;
            case IMAGE_CHUNK:
                requireClipId();
                require(data.length() <= Limits.MAX_CHUNK_DATA_CHARS, "chunk too large");
                break;
            case ACK:
                requireClipId();
                break;
            default:
                break;
        }
    }

    private void requireVersion() throws ProtocolException {
        require(v == Limits.PROTOCOL_VERSION, "unsupported version");
    }

    private void requireClipId() throws ProtocolException {
        require(id != null && !id.isEmpty() && id.length() <= Limits.MAX_ID_CHARS, "bad clip ID");
    }

    private void requireClipIdentity() throws ProtocolException {
        requireClipId();
        require(DeviceIds.isValid(origin), "bad origin");
        require(Hex.isValid256(hash), "bad hash");
    }

    private static void require(boolean ok, String reason) throws ProtocolException {
        if (!ok) {
            throw new ProtocolException(reason);
        }
    }

    /** Length of {@code s} in UTF-8 bytes. */
    public static int utf8Length(String s) {
        int bytes = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                bytes += 1;
            } else if (c < 0x800) {
                bytes += 2;
            } else if (Character.isHighSurrogate(c) && i + 1 < s.length()
                    && Character.isLowSurrogate(s.charAt(i + 1))) {
                bytes += 4;
                i++;
            } else if (Character.isSurrogate(c)) {
                bytes += 1;
            } else {
                bytes += 3;
            }
        }
        return bytes;
    }
}
