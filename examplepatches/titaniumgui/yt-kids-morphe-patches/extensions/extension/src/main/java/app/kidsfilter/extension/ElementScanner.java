package app.kidsfilter.extension;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads Elements (server-driven UI) items of the section lists.
 * <p>
 * Home/browse sections deliver items as an app wrapper object that holds the element's
 * serialized data in a {@code byte[]} field (plus the ElementRenderer proto). Field names are
 * obfuscated, so the byte array is found by type. The bytes are a protobuf message; every
 * nested length-delimited value is scanned for strings without knowing the schema.
 */
final class ElementScanner {

    /** Class -> byte[] field (or {@link #NONE}). */
    private static final Map<Class<?>, Object> bytesFieldCache = new HashMap<>();
    private static final Object NONE = new Object();
    /** Marker: the class itself is an ElementRenderer proto. */
    private static final Object RENDERER = new Object();
    /** ElementRenderer extension holding the element data (verified: abpi, 172660663). */
    private static final long ELEMENT_DATA_EXTENSION = 172660663L;

    private static final int MAX_DEPTH = 24;
    private static final int MAX_STRINGS = 4000;

    private ElementScanner() {
    }

    /**
     * @return the element data bytes of a wrapper item, or null if the item is not an
     * element wrapper (protobuf messages themselves are not wrappers).
     */
    static byte[] elementBytes(Object item) {
        if (item == null) return null;
        Class<?> cls = item.getClass();
        Object cached;
        synchronized (bytesFieldCache) {
            cached = bytesFieldCache.get(cls);
        }
        if (cached == null) {
            cached = findBytesField(cls, item);
            synchronized (bytesFieldCache) {
                bytesFieldCache.put(cls, cached);
            }
        }
        if (cached == NONE) return null;
        if (cached == RENDERER) return ProtoReader.serialize(item);
        try {
            return (byte[]) ((Field) cached).get(item);
        } catch (Throwable t) {
            KidsFilter.logError("element bytes read failed for " + cls.getName(), t);
            return null;
        }
    }

    private static Object findBytesField(Class<?> cls, Object item) {
        if (isMessageLite(cls)) {
            // ElementRenderer proto (used directly by the watch-next tile list): carries the
            // element data in extension field ELEMENT_DATA_EXTENSION.
            try {
                byte[] bytes = ProtoReader.serialize(item);
                if (bytes != null && ProtoReader.findLengthDelimited(bytes, 0, bytes.length,
                        ELEMENT_DATA_EXTENSION) != null) {
                    KidsFilter.log("element renderer class: " + cls.getName());
                    return RENDERER;
                }
            } catch (Throwable ignored) {
            }
            return NONE;
        }
        Field found = null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (field.getType() != byte[].class) continue;
                if (found != null) return NONE; // Ambiguous.
                found = field;
            }
        }
        if (found == null) return NONE;
        try {
            found.setAccessible(true);
        } catch (Throwable t) {
            return NONE;
        }
        return found;
    }

    private static boolean isMessageLite(Class<?> cls) {
        try {
            Class<?> lite = Class.forName("com.google.protobuf.MessageLite", false, cls.getClassLoader());
            return lite.isAssignableFrom(cls);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Collects every string value found anywhere in the message (recursing into values
     * that parse as nested messages).
     */
    static List<String> strings(byte[] bytes) {
        ArrayList<String> out = new ArrayList<>();
        if (bytes != null) {
            scan(bytes, 0, bytes.length, 0, out);
        }
        return out;
    }

    /** YouTube channel id: "UC" + 22 base64url characters. */
    static boolean isChannelId(String s) {
        if (s.length() != 24 || !s.startsWith("UC")) return false;
        for (int i = 2; i < 24; i++) {
            if (!isIdChar(s.charAt(i))) return false;
        }
        return true;
    }

    /** YouTube video id: 11 base64url characters. */
    static boolean isVideoIdLike(String s) {
        if (s.length() != 11) return false;
        for (int i = 0; i < 11; i++) {
            if (!isIdChar(s.charAt(i))) return false;
        }
        return true;
    }

    private static boolean isIdChar(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                || c == '-' || c == '_';
    }

    private static final String THUMBNAIL_PREFIX = "i.ytimg.com/vi/";

    /** @return the video id of the first video thumbnail URL, or null. */
    static String thumbnailVideoId(List<String> strings) {
        for (String s : strings) {
            int start = s.indexOf(THUMBNAIL_PREFIX);
            if (start < 0) continue;
            start += THUMBNAIL_PREFIX.length();
            int end = s.indexOf('/', start);
            if (end < 0) continue;
            String id = s.substring(start, end);
            if (isVideoIdLike(id)) return id;
        }
        return null;
    }

    /** @return true if the element links to a video, playlist or channel. */
    static boolean hasContentLink(List<String> strings) {
        for (String s : strings) {
            if (s.contains("youtube.com/playlist?list=") || s.contains("youtube.com/watch")
                    || s.contains(THUMBNAIL_PREFIX) || s.startsWith("/@")) {
                return true;
            }
        }
        return false;
    }

    static Set<String> channelIds(List<String> strings) {
        LinkedHashSet<String> ids = new LinkedHashSet<>();
        for (String s : strings) {
            if (isChannelId(s)) ids.add(s);
        }
        return ids;
    }

    /**
     * Parses {@code [offset, offset+length)} as a message. Returns false (without adding
     * anything) if it is not a well-formed message.
     */
    private static boolean scan(byte[] buf, int offset, int length, int depth, List<String> out) {
        if (depth > MAX_DEPTH) return false;
        final int end = offset + length;
        // First pass: validate structure so random bytes are not treated as messages.
        ArrayList<int[]> values = new ArrayList<>();
        int pos = offset;
        while (pos < end) {
            long[] tag = readVarint(buf, pos, end);
            if (tag == null) return false;
            pos = (int) tag[1];
            long field = tag[0] >>> 3;
            int wireType = (int) (tag[0] & 7);
            if (field == 0) return false;
            switch (wireType) {
                case 0: {
                    long[] v = readVarint(buf, pos, end);
                    if (v == null) return false;
                    pos = (int) v[1];
                    break;
                }
                case 1:
                    if (end - pos < 8) return false;
                    pos += 8;
                    break;
                case 5:
                    if (end - pos < 4) return false;
                    pos += 4;
                    break;
                case 2: {
                    long[] v = readVarint(buf, pos, end);
                    if (v == null) return false;
                    pos = (int) v[1];
                    long len = v[0];
                    if (len < 0 || len > end - pos) return false;
                    values.add(new int[]{pos, (int) len});
                    pos += (int) len;
                    break;
                }
                default:
                    return false;
            }
        }
        if (pos != end) return false;
        for (int[] value : values) {
            if (out.size() >= MAX_STRINGS) break;
            String s = decodeText(buf, value[0], value[1]);
            if (s != null) {
                out.add(s);
                // Short printable text may also parse as a message; ids never matter there.
                continue;
            }
            if (value[1] > 0) {
                scan(buf, value[0], value[1], depth + 1, out);
            }
        }
        return true;
    }

    /** @return the value as text if it is valid UTF-8 without control characters. */
    private static String decodeText(byte[] buf, int offset, int length) {
        if (length == 0) return null;
        for (int i = offset; i < offset + length; i++) {
            int b = buf[i] & 0xFF;
            // Control bytes (including '\n' = tag of field 1) mean this is not plain text.
            if (b < 0x20) return null;
            if (b == 0x7F) return null;
        }
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            return decoder.decode(ByteBuffer.wrap(buf, offset, length)).toString();
        } catch (CharacterCodingException e) {
            return null;
        }
    }

    /** @return {value, newPos} or null. */
    private static long[] readVarint(byte[] buf, int pos, int end) {
        long result = 0;
        for (int shift = 0; shift < 64; shift += 7) {
            if (pos >= end) return null;
            byte b = buf[pos++];
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return new long[]{result, pos};
        }
        return null;
    }
}
