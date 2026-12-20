/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;

import java.io.ByteArrayOutputStream;

import org.junit.Test;

public class RawProtoTest {
    private static final byte[] KEY = bytes("key-1");

    @Test
    public void setsAFieldAtAPathAndCreatesTheMissingMessages() throws Exception {
        byte[] message = message(varint(9, 300), field(2, message(field(3, bytes("old")), varint(8, 1))));

        byte[] existing = RawProto.setField(message, new int[] {2}, 3, KEY);
        byte[] created = RawProto.setField(message, new int[] {5, 6}, 7, KEY);

        ByteString inner = RawProto.field(ByteString.copyFrom(existing), 2);
        assertArrayEquals(KEY, RawProto.field(inner, 3).toByteArray());
        assertEquals(1L, (long) RawProto.varint(inner, 8));
        assertArrayEquals(KEY, RawProto.at(ByteString.copyFrom(created), 5, 6, 7).toByteArray());
        assertEquals(300L, (long) RawProto.varint(ByteString.copyFrom(created), 9));
    }

    @Test
    public void setsAVarintAndKeepsALengthDelimitedFieldWithTheSameNumber() throws Exception {
        byte[] message = message(varint(9, 300), field(2, message(field(3, bytes("text")), varint(3, 1))));

        byte[] replaced = RawProto.setVarint(message, new int[] {2}, 3, 0);
        byte[] created = RawProto.setVarint(message, new int[] {5, 6}, 7, 4);

        ByteString inner = RawProto.field(ByteString.copyFrom(replaced), 2);
        assertEquals(0L, (long) RawProto.varint(inner, 3));
        assertArrayEquals(bytes("text"), RawProto.field(inner, 3).toByteArray());
        assertEquals(4L, (long) RawProto.varint(RawProto.at(ByteString.copyFrom(created), 5, 6), 7));
        assertEquals(300L, (long) RawProto.varint(ByteString.copyFrom(created), 9));
    }

    @Test
    public void copiesOnlyTheFieldsWithTheNumbers() throws Exception {
        byte[] message = message(varint(1, 60), field(2, bytes("a")), varint(3, 5), field(4, bytes("b")));

        assertArrayEquals(message(varint(1, 60), field(4, bytes("b"))), RawProto.copyFields(message, 1, 4));
    }

    static byte[] bytes(String text) {
        return text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    static byte[] message(byte[]... fields) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] field : fields) {
            out.write(field);
        }

        return out.toByteArray();
    }

    static byte[] field(int number, byte[] value) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CodedOutputStream writer = CodedOutputStream.newInstance(out);
        writer.writeByteArray(number, value);
        writer.flush();

        return out.toByteArray();
    }

    static byte[] varint(int number, long value) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        CodedOutputStream writer = CodedOutputStream.newInstance(out);
        writer.writeInt64(number, value);
        writer.flush();

        return out.toByteArray();
    }
}
