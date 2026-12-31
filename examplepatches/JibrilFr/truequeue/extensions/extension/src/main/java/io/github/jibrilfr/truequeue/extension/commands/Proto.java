package io.github.jibrilfr.truequeue.extension.commands;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/**
 * Reads and writes the few protobuf fields that are needed. The classes of the messages in the app have names that
 * change with every version, but the numbers of the fields never change.
 */
final class Proto {

    private static final int VARINT = 0;
    private static final int FIXED_64 = 1;
    private static final int LENGTH_DELIMITED = 2;
    private static final int FIXED_32 = 5;

    private Proto() {
    }

    /**
     * @param path The number of a field, then of a field inside it, and so on.
     * @return The content of the last field, or null if the message does not have it or is not valid.
     */
    @Nullable
    static byte[] read(byte[] message, int... path) {
        byte[] content = message;
        for (int field : path) {
            content = readField(content, field);
            if (content == null) return null;
        }
        return content;
    }

    @Nullable
    private static byte[] readField(byte[] message, int wanted) {
        int[] position = {0};
        while (position[0] < message.length) {
            long tag = readVarint(message, position);
            final int field = (int) (tag >>> 3);
            final long length;
            switch ((int) (tag & 7)) {
                case VARINT -> {
                    if (readVarint(message, position) < 0) return null;
                    length = 0;
                }
                case FIXED_64 -> length = 8;
                case FIXED_32 -> length = 4;
                case LENGTH_DELIMITED -> {
                    length = readVarint(message, position);
                    if (field == wanted && isAvailable(message, position[0], length)) {
                        return Arrays.copyOfRange(message, position[0], position[0] + (int) length);
                    }
                }
                default -> {
                    return null;
                }
            }
            if (tag < 0 || !isAvailable(message, position[0], length)) return null;
            position[0] += (int) length;
        }
        return null;
    }

    private static boolean isAvailable(byte[] message, int position, long length) {
        return length >= 0 && length <= message.length - position;
    }

    /** @return The number, or -1 if it is cut. Negative numbers are not needed. */
    private static long readVarint(byte[] message, int[] position) {
        long value = 0;
        for (int shift = 0; shift < 63 && position[0] < message.length; shift += 7) {
            byte next = message[position[0]++];
            value |= (long) (next & 0x7F) << shift;
            if (next >= 0) return value;
        }
        return -1;
    }

    static byte[] message(int field, byte[] content) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        writeVarint(output, (long) field << 3 | LENGTH_DELIMITED);
        writeVarint(output, content.length);
        output.write(content, 0, content.length);
        return output.toByteArray();
    }

    static byte[] number(int field, long value) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        writeVarint(output, (long) field << 3 | VARINT);
        writeVarint(output, value);
        return output.toByteArray();
    }

    static byte[] join(byte[] first, byte[] second) {
        byte[] joined = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, joined, first.length, second.length);
        return joined;
    }

    private static void writeVarint(ByteArrayOutputStream output, long value) {
        long rest = value;
        while ((rest & ~0x7FL) != 0) {
            output.write((int) (rest & 0x7F | 0x80));
            rest >>>= 7;
        }
        output.write((int) rest);
    }
}
