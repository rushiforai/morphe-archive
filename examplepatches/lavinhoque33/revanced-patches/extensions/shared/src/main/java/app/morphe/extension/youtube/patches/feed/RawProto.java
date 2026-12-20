/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.WireFormat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads and rewrites the fields of messages whose schema the extension does not have,
 * by their field numbers, such as the fields that the native elements of the server have in their model.
 */
final class RawProto {
    private RawProto() {
    }

    /**
     * @return The bytes of the first length-delimited field with the number, or null if absent.
     */
    @Nullable
    static ByteString field(ByteString message, int number) {
        try {
            CodedInputStream input = message.newCodedInput();
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    return null;
                }

                if (WireFormat.getTagFieldNumber(tag) == number
                        && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                    return input.readBytes();
                }
                input.skipField(tag);
            }
        } catch (IOException ex) {
            // Not a message of the expected shape.
        }

        return null;
    }

    /**
     * @return The value of the first varint field with the number, or null if absent.
     */
    @Nullable
    static Long varint(ByteString message, int number) {
        try {
            CodedInputStream input = message.newCodedInput();
            while (!input.isAtEnd()) {
                final int tag = input.readTag();
                if (tag == 0) {
                    return null;
                }

                if (WireFormat.getTagFieldNumber(tag) == number
                        && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_VARINT) {
                    return input.readInt64();
                }
                input.skipField(tag);
            }
        } catch (IOException ex) {
            // Not a message of the expected shape.
        }

        return null;
    }

    /**
     * Sets the length-delimited field of the message at the path, creating the messages that the path crosses.
     * The other fields of the message keep their bytes, and an existing field with the number is replaced.
     *
     * @param path Numbers of the length-delimited fields from the message to the one that holds the field.
     */
    static byte[] setField(byte[] message, int[] path, int number, byte[] value) throws IOException {
        return setField(message, path, 0, number, (writer, field) -> writer.writeByteArray(field, value),
                WireFormat.WIRETYPE_LENGTH_DELIMITED);
    }

    /**
     * Sets the varint field of the message at the path, creating the messages that the path crosses.
     * The other fields of the message keep their bytes, and an existing varint field with the number is replaced.
     *
     * @param path Numbers of the length-delimited fields from the message to the one that holds the field.
     */
    static byte[] setVarint(byte[] message, int[] path, int number, long value) throws IOException {
        return setField(message, path, 0, number, (writer, field) -> writer.writeUInt64(field, value),
                WireFormat.WIRETYPE_VARINT);
    }

    /**
     * @return The bytes of the field that the path leads to, or null if a field of the path is absent.
     */
    @Nullable
    static ByteString at(ByteString message, int... path) {
        ByteString current = message;
        for (int number : path) {
            current = field(current, number);
            if (current == null) {
                return null;
            }
        }

        return current;
    }

    /**
     * @return The fields of the message with the numbers, in their order and with their bytes,
     * and nothing for the others.
     */
    static byte[] copyFields(byte[] message, int... numbers) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(message.length);
        for (int[] field : scan(message)) {
            for (int number : numbers) {
                if (field[0] == number) {
                    out.write(message, field[2], field[4] - field[2]);
                    break;
                }
            }
        }

        return out.toByteArray();
    }

    /**
     * Writes the value of the field that {@link #setField} sets.
     */
    private interface FieldWriter {
        void write(CodedOutputStream writer, int number) throws IOException;
    }

    private static byte[] setField(byte[] message, int[] path, int depth, int number, FieldWriter value,
                                   int valueWireType) throws IOException {
        List<int[]> fields = scan(message);
        final boolean leaf = depth == path.length;
        final int target = leaf ? number : path[depth];
        final int wireType = leaf ? valueWireType : WireFormat.WIRETYPE_LENGTH_DELIMITED;
        ByteArrayOutputStream out = new ByteArrayOutputStream(message.length + 16);
        CodedOutputStream writer = CodedOutputStream.newInstance(out);
        boolean written = false;
        for (int[] field : fields) {
            final boolean match = field[0] == target && field[1] == wireType;
            if (!match) {
                copy(message, field, out, writer);
            } else if (!written) {
                written = true;
                writeField(message, field, path, depth, number, value, valueWireType, target, writer);
            } else if (!leaf) {
                // Another message with the same field number is kept as it is.
                copy(message, field, out, writer);
            }
        }
        if (!written) {
            if (leaf) {
                value.write(writer, target);
            } else {
                writer.writeByteArray(target,
                        setField(new byte[0], path, depth + 1, number, value, valueWireType));
            }
        }
        writer.flush();

        return out.toByteArray();
    }

    private static void writeField(byte[] message, int[] field, int[] path, int depth, int number,
                                   FieldWriter value, int valueWireType, int target, CodedOutputStream writer)
            throws IOException {
        if (depth == path.length) {
            value.write(writer, target);
        } else {
            writer.writeByteArray(target, setField(Arrays.copyOfRange(message, field[3], field[4]), path,
                    depth + 1, number, value, valueWireType));
        }
    }

    /**
     * @return For each field of the message: number, wire type, start, start of the payload, end.
     */
    private static List<int[]> scan(byte[] message) throws IOException {
        List<int[]> fields = new ArrayList<>();
        CodedInputStream input = CodedInputStream.newInstance(message);
        while (!input.isAtEnd()) {
            final int start = input.getTotalBytesRead();
            final int tag = input.readTag();
            if (tag == 0) {
                throw new InvalidProtocolBufferException("Zero tag");
            }

            final int wireType = WireFormat.getTagWireType(tag);
            int payloadStart = input.getTotalBytesRead();
            if (wireType == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                final int length = input.readRawVarint32();
                payloadStart = input.getTotalBytesRead();
                input.skipRawBytes(length);
            } else if (!input.skipField(tag)) {
                throw new InvalidProtocolBufferException("Unexpected end group");
            }
            fields.add(new int[] {WireFormat.getTagFieldNumber(tag), wireType, start, payloadStart,
                    input.getTotalBytesRead()});
        }

        return fields;
    }

    private static void copy(byte[] message, int[] field, ByteArrayOutputStream out, CodedOutputStream writer)
            throws IOException {
        writer.flush();
        out.write(message, field[2], field[4] - field[2]);
    }
}
