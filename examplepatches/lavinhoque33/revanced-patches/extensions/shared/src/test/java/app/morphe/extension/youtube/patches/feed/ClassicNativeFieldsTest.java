/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import static app.morphe.extension.youtube.patches.feed.RawProtoTest.field;
import static app.morphe.extension.youtube.patches.feed.RawProtoTest.message;
import static app.morphe.extension.youtube.patches.feed.RawProtoTest.varint;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.google.protobuf.ByteString;

import org.junit.Test;

public class ClassicNativeFieldsTest {
    private static final int[] CLIENT_PATH = {6, 1, 217165905, 37, 1, 2};

    @Test
    public void addsTheFlagsOfTheNativeVideoAndKeepsTheFieldsOfTheConvertedOne() throws Exception {
        byte[] data = message(field(2, RawProtoTest.bytes("label")), field(31, RawProtoTest.bytes("key")));

        ByteString result = ByteString.copyFrom(ClassicNativeFields.withNativeFields(data));

        assertArrayEquals(RawProtoTest.bytes("label"), RawProto.field(result, 2).toByteArray());
        assertArrayEquals(RawProtoTest.bytes("key"), RawProto.field(result, 31).toByteArray());
        assertEquals(1L, (long) RawProto.varint(result, 19));
        assertEquals(0L, (long) RawProto.varint(result, 20));
        assertEquals(0L, (long) RawProto.varint(result, 39));
        assertNotNull(RawProto.field(result, 14));
        ByteString flags = RawProto.field(result, 7);
        assertEquals(1L, (long) RawProto.varint(flags, 92));
        assertEquals(0L, (long) RawProto.varint(flags, 4));
    }

    @Test
    public void takesTheClientOfTheCardFromTheInlineCommandsWithoutTheFieldAfterIt() throws Exception {
        byte[] client = message(varint(1, 60), varint(2, 10377), field(4, RawProtoTest.bytes("time")),
                field(25, RawProtoTest.bytes("tail")));
        byte[] data = field(6, field(1, field(217165905, field(37, field(1, field(2, client))))));

        ByteString result = ByteString.copyFrom(ClassicNativeFields.withNativeFields(data));

        ByteString card = RawProto.field(result, 24);
        assertEquals(60L, (long) RawProto.varint(card, 1));
        assertEquals(10377L, (long) RawProto.varint(card, 2));
        assertEquals(0L, (long) RawProto.varint(card, 3));
        assertArrayEquals(RawProtoTest.bytes("time"), RawProto.field(card, 4).toByteArray());
        assertNull(RawProto.field(card, 25));
        assertNotNull(RawProto.at(result, CLIENT_PATH));
    }

    @Test
    public void givesNoClientWhenTheCommandsHaveNone() throws Exception {
        ByteString result = ByteString.copyFrom(ClassicNativeFields.withNativeFields(
                field(2, RawProtoTest.bytes("label"))));

        assertNull(RawProto.field(result, 24));
    }

    @Test
    public void givesTheSameResultWhenTheFieldsAreAlreadyThere() throws Exception {
        byte[] once = ClassicNativeFields.withNativeFields(field(2, RawProtoTest.bytes("label")));

        assertArrayEquals(once, ClassicNativeFields.withNativeFields(once));
    }
}
