package app.kidsfilter.extension;

import java.lang.reflect.Method;
import java.nio.charset.Charset;

/**
 * Minimal, defensive protobuf wire-format reader.
 * <p>
 * Only what the allow-list needs: find the first length-delimited value of a given
 * field number at the top level of a message. Any malformed input throws
 * {@link MalformedException}; callers treat that as "unknown".
 */
final class ProtoReader {

    private static final Charset UTF_8 = Charset.forName("UTF-8");

    private static final int WIRE_VARINT = 0;
    private static final int WIRE_FIXED64 = 1;
    private static final int WIRE_LENGTH_DELIMITED = 2;
    private static final int WIRE_FIXED32 = 5;

    static final class MalformedException extends Exception {
        MalformedException(String message) {
            super(message);
        }
    }

    private static volatile Class<?> messageLiteClass;
    private static volatile Method toByteArrayMethod;

    private ProtoReader() {
    }

    /**
     * Serializes an app protobuf message (any {@code com.google.protobuf.MessageLite}) with
     * {@code toByteArray()}. The interface and method names are kept unobfuscated in the app.
     *
     * @return the bytes, or null if the object is not a MessageLite or serialization fails.
     */
    static byte[] serialize(Object message) {
        if (message == null) return null;
        try {
            Method method = toByteArrayMethod;
            Class<?> liteClass = messageLiteClass;
            if (method == null || liteClass == null) {
                liteClass = Class.forName("com.google.protobuf.MessageLite",
                        false, message.getClass().getClassLoader());
                method = liteClass.getMethod("toByteArray");
                messageLiteClass = liteClass;
                toByteArrayMethod = method;
            }
            if (!liteClass.isInstance(message)) return null;
            return (byte[]) method.invoke(message);
        } catch (Throwable t) {
            KidsFilter.logError("serialize failed for " + message.getClass().getName(), t);
            return null;
        }
    }

    /**
     * @return {offset, length} of the first length-delimited value with the given field number,
     * or null if the field is absent.
     */
    static int[] findLengthDelimited(byte[] buf, int offset, int length, long fieldNumber)
            throws MalformedException {
        if (buf == null) throw new MalformedException("null buffer");
        final int end = offset + length;
        if (offset < 0 || length < 0 || end > buf.length) {
            throw new MalformedException("bounds");
        }
        int[] pos = {offset};
        while (pos[0] < end) {
            long tag = readVarint(buf, pos, end);
            long field = tag >>> 3;
            int wireType = (int) (tag & 7);
            if (field == 0) throw new MalformedException("field 0");
            switch (wireType) {
                case WIRE_VARINT:
                    readVarint(buf, pos, end);
                    break;
                case WIRE_FIXED64:
                    skip(pos, 8, end);
                    break;
                case WIRE_FIXED32:
                    skip(pos, 4, end);
                    break;
                case WIRE_LENGTH_DELIMITED: {
                    long len = readVarint(buf, pos, end);
                    if (len < 0 || len > end - pos[0]) {
                        throw new MalformedException("length " + len);
                    }
                    if (field == fieldNumber) {
                        return new int[]{pos[0], (int) len};
                    }
                    pos[0] += (int) len;
                    break;
                }
                default:
                    // Groups (3/4) and reserved types are not expected in these messages.
                    throw new MalformedException("wire type " + wireType);
            }
        }
        return null;
    }

    /**
     * @return the first string value of the field, or null if absent.
     */
    static String findString(byte[] buf, int offset, int length, long fieldNumber)
            throws MalformedException {
        int[] range = findLengthDelimited(buf, offset, length, fieldNumber);
        if (range == null) return null;
        return new String(buf, range[0], range[1], UTF_8);
    }

    static String findString(byte[] buf, long fieldNumber) throws MalformedException {
        return findString(buf, 0, buf.length, fieldNumber);
    }

    private static long readVarint(byte[] buf, int[] pos, int end) throws MalformedException {
        long result = 0;
        for (int shift = 0; shift < 64; shift += 7) {
            if (pos[0] >= end) throw new MalformedException("truncated varint");
            byte b = buf[pos[0]++];
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return result;
        }
        throw new MalformedException("varint too long");
    }

    private static void skip(int[] pos, int count, int end) throws MalformedException {
        if (end - pos[0] < count) throw new MalformedException("truncated fixed");
        pos[0] += count;
    }
}
