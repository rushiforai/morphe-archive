package dev.cliplink.extension.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class MessageTest {
    static final String ID_A = "mfrggzdfmztwq2lknnwg23tpoa";
    static final String ID_B = "gezdgnbvgy3tqojqgezdgnbvgy";
    static final String HASH = Hex.sha256HexOfText("hello");

    private static Message parse(String json) throws ProtocolException {
        return Message.parse(json.getBytes(StandardCharsets.UTF_8));
    }

    private static void rejects(String json) {
        try {
            parse(json);
            fail("accepted: " + json);
        } catch (ProtocolException expected) {
            // ok
        }
    }

    private static void rejects(Message m) {
        try {
            m.validate();
            fail("accepted: " + m.toJson());
        } catch (ProtocolException expected) {
            // ok
        }
    }

    @Test
    public void everyTypeRoundTripsThroughJson() throws Exception {
        Message[] all = {
            Message.pairRequest(ID_A, "My PC", "AAECAwQFBgcICQoLDA0ODw", "zQuYHpJfFEnDYbM6exRx-TSCIrvsJZYBEyZN0C_5rCo"),
            Message.pairOk(ID_B, "Pixel", "EBESExQVFhcYGRobHB0eHw", "FgmOtrKcFVnIm3oYUyBwEIDqI7oKpCMTXDZw6G_Qg20"),
            Message.pairError("bad_proof", null),
            Message.pairError("bad_request", "why"),
            Message.hello(ID_A, "My PC", "desktop"),
            Message.hello(ID_A, "My PC", "desktop", true),
            Message.hello(ID_A, "My PC", "desktop", false),
            Message.imageSyncState(true),
            Message.imageSyncState(false),
            Message.setImageSync(true),
            Message.setImageSync(false),
            Message.clipText("id-1", ID_A, HASH, 1767000000000L, "hello"),
            Message.clipImageMeta("id-2", ID_A, HASH, 1767000000000L, "image/png", 1000, 10, 20, 1),
            Message.imageChunk("id-2", 0, "AAAA"),
            Message.ack("id-1"),
            Message.ping(7),
            Message.pong(7),
            Message.revoke(null),
            Message.revoke("bye"),
            Message.error("bad_hash", null),
            Message.error("busy", "later"),
        };
        for (Message m : all) {
            Message back = parse(m.toJson());
            assertEquals(m.toJson(), back.toJson());
            assertEquals(m.type, back.type);
        }
    }

    @Test
    public void jsonUsesCamelCaseKeysAndTheTypeFirst() {
        String json = Message.pairRequest(ID_A, "x", "n", "p").toJson();
        assertEquals("{\"type\":\"PAIR_REQUEST\",\"v\":1,\"desktopId\":\"" + ID_A
                + "\",\"desktopName\":\"x\",\"nonceD\":\"n\",\"proofD\":\"p\"}", json);
        assertEquals("{\"type\":\"PING\",\"n\":5}", Message.ping(5).toJson());
        assertEquals("{\"type\":\"REVOKE\"}", Message.revoke(null).toJson());
    }

    @Test
    public void unknownFieldsAreIgnored() throws Exception {
        Message m = parse("{\"type\":\"PING\",\"n\":3,\"extra\":\"x\",\"more\":true}");
        assertEquals(3, m.n);
    }

    @Test
    public void optionalFieldsMayBeNull() throws Exception {
        assertNull(parse("{\"type\":\"REVOKE\",\"reason\":null}").reason);
        assertNull(parse("{\"type\":\"ERROR\",\"code\":\"busy\"}").message);
    }

    @Test
    public void rejectsUnknownOrMissingType() {
        rejects("{\"n\":1}");
        rejects("{\"type\":\"NOPE\"}");
        rejects("{\"type\":\"ping\",\"n\":1}");
        rejects("{\"type\":5}");
        rejects("{\"type\":null}");
    }

    @Test
    public void rejectsMissingAndWrongTypedFields() {
        rejects("{\"type\":\"PING\"}");
        rejects("{\"type\":\"PING\",\"n\":\"1\"}");
        rejects("{\"type\":\"PING\",\"n\":1.5}");
        rejects("{\"type\":\"PING\",\"n\":-1}");
        rejects("{\"type\":\"ACK\"}");
        rejects("{\"type\":\"ACK\",\"id\":5}");
        rejects("{\"type\":\"ERROR\"}");
        rejects("{\"type\":\"ERROR\",\"code\":\"x\",\"message\":5}");
        rejects("{\"type\":\"CLIP_TEXT\",\"id\":\"a\",\"origin\":\"" + ID_A + "\",\"hash\":\"" + HASH
                + "\",\"ts\":\"1\",\"text\":\"x\"}");
        rejects("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A + "\",\"deviceName\":\"x\"}");
        rejects("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A + "\",\"deviceName\":\"x\",\"role\":\"admin\"}");
        rejects("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A
                + "\",\"deviceName\":\"x\",\"role\":\"desktop\",\"imageSettings\":\"true\"}");
        rejects("{\"type\":\"IMAGE_SYNC_STATE\"}");
        rejects("{\"type\":\"IMAGE_SYNC_STATE\",\"enabled\":null}");
        rejects("{\"type\":\"IMAGE_SYNC_STATE\",\"enabled\":1}");
        rejects("{\"type\":\"SET_IMAGE_SYNC\"}");
        rejects("{\"type\":\"SET_IMAGE_SYNC\",\"enabled\":\"false\"}");
    }

    @Test
    public void helloImageSettingsOptionalAndDefaultsToNull() throws Exception {
        Message legacy = parse("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A
                + "\",\"deviceName\":\"x\",\"role\":\"desktop\"}");
        assertNull(legacy.imageSettings);
        Message nulled = parse("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A
                + "\",\"deviceName\":\"x\",\"role\":\"desktop\",\"imageSettings\":null}");
        assertNull(nulled.imageSettings);
        Message disabled = parse("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A
                + "\",\"deviceName\":\"x\",\"role\":\"desktop\",\"imageSettings\":false}");
        assertEquals(Boolean.FALSE, disabled.imageSettings);
        Message enabled = parse("{\"type\":\"HELLO\",\"v\":1,\"deviceId\":\"" + ID_A
                + "\",\"deviceName\":\"x\",\"role\":\"desktop\",\"imageSettings\":true}");
        assertEquals(Boolean.TRUE, enabled.imageSettings);
    }

    @Test
    public void rejectsBadJsonAndUtf8() {
        rejects("not json");
        rejects("[]");
        rejects("{\"type\":\"PING\",\"n\":1,\"n\":2}");
        try {
            Message.parse(new byte[] {'{', '"', 't', (byte) 0xff, '"', ':', '1', '}'});
            fail();
        } catch (ProtocolException expected) {
            // ok
        }
    }

    @Test
    public void versionMustBeOne() {
        rejects("{\"type\":\"HELLO\",\"v\":2,\"deviceId\":\"" + ID_A + "\",\"deviceName\":\"x\",\"role\":\"phone\"}");
        rejects("{\"type\":\"HELLO\",\"v\":0,\"deviceId\":\"" + ID_A + "\",\"deviceName\":\"x\",\"role\":\"phone\"}");
        Message m = Message.pairRequest(ID_A, "x", "n", "p");
        m.v = 2;
        rejects(m);
        Message ok = Message.pairOk(ID_A, "x", "n", "p");
        ok.v = 3;
        rejects(ok);
    }

    @Test
    public void deviceIdsAndNamesAreChecked() {
        rejects(Message.hello("short", "x", "phone"));
        rejects(Message.hello(ID_A.toUpperCase(), "x", "phone"));
        rejects(Message.hello(ID_A, repeat('a', 65), "phone"));
        rejects(Message.pairRequest("bad", "x", "n", "p"));
        rejects(Message.pairRequest(ID_A, repeat('a', 65), "n", "p"));
        rejects(Message.pairOk("bad", "x", "n", "p"));
        rejects(Message.pairOk(ID_A, repeat('\u00e9', 33), "n", "p")); // 66 bytes
    }

    @Test
    public void nameLimitCountsUtf8Bytes() throws Exception {
        Message.hello(ID_A, repeat('a', 64), "phone").validate();
        Message.hello(ID_A, repeat('\u00e9', 32), "phone").validate(); // 64 bytes
        rejects(Message.hello(ID_A, repeat('\u00e9', 32) + "a", "phone"));
    }

    @Test
    public void clipTextRules() throws Exception {
        Message.clipText("a", ID_A, HASH, 1, "x").validate();
        Message.clipText(repeat('i', 64), ID_A, HASH, 1, "x").validate();
        rejects(Message.clipText("", ID_A, HASH, 1, "x"));
        rejects(Message.clipText(repeat('i', 65), ID_A, HASH, 1, "x"));
        rejects(Message.clipText("a", "bad", HASH, 1, "x"));
        rejects(Message.clipText("a", ID_A, HASH.toUpperCase(), 1, "x"));
        rejects(Message.clipText("a", ID_A, "abc", 1, "x"));
        rejects(Message.clipText("a", ID_A, HASH, 1, ""));
        Message.clipText("a", ID_A, HASH, 1, repeat('a', Limits.MAX_TEXT_BYTES)).validate();
        rejects(Message.clipText("a", ID_A, HASH, 1, repeat('a', Limits.MAX_TEXT_BYTES + 1)));
        // 43 691 three-byte characters are 131 073 bytes. This is above the limit.
        rejects(Message.clipText("a", ID_A, HASH, 1, repeat('\u20ac', 43_691)));
        Message.clipText("a", ID_A, HASH, 1, repeat('\u20ac', 43_690)).validate();
    }

    @Test
    public void imageMetaRules() throws Exception {
        meta("image/png", 1000, 10, 20, 1).validate();
        meta("image/jpeg", 1, 1, 1, 1).validate();
        meta("image/webp", 16_777_216L, 16_384, 4096, 86).validate();
        meta("image/gif", 16_777_216L, 16_384, 4096, 256).validate();
        rejects(meta("image/bmp", 1000, 10, 20, 1));
        rejects(meta("text/plain", 1000, 10, 20, 1));
        rejects(meta("image/png", 0, 10, 20, 1));
        rejects(meta("image/png", 16_777_217L, 10, 20, 100));
        rejects(meta("image/png", 1000, 0, 20, 1));
        rejects(meta("image/png", 1000, 10, 0, 1));
        rejects(meta("image/png", 1000, 16_385, 1, 1));
        rejects(meta("image/png", 1000, 1, 16_385, 1));
        rejects(meta("image/png", 1000, 16_384, 4097, 1)); // 67 125 824 pixels
        rejects(meta("image/png", 1000, 10, 20, 0));
        rejects(meta("image/png", 1000, 10, 20, 257));
        rejects(meta("image/png", 196_609, 10, 20, 1)); // one chunk holds 196 608 bytes
        rejects(meta("image/png", 3, 10, 20, 4)); // more chunks than bytes
        meta("image/png", 196_608, 10, 20, 1).validate();
        meta("image/png", 4, 10, 20, 4).validate();
    }

    private static Message meta(String mime, long size, long w, long h, long chunks) {
        return Message.clipImageMeta("id", ID_A, HASH, 1, mime, size, w, h, chunks);
    }

    @Test
    public void imageChunkRules() throws Exception {
        Message.imageChunk("id", 0, repeat('A', Limits.MAX_CHUNK_DATA_CHARS)).validate();
        rejects(Message.imageChunk("id", 0, repeat('A', Limits.MAX_CHUNK_DATA_CHARS + 1)));
        rejects(Message.imageChunk("", 0, "AAAA"));
        assertEquals(262_144, Limits.MAX_CHUNK_DATA_CHARS);
    }

    @Test
    public void utf8LengthHandlesAllWidths() {
        assertEquals(0, Message.utf8Length(""));
        assertEquals(1, Message.utf8Length("a"));
        assertEquals(2, Message.utf8Length("\u00e9"));
        assertEquals(3, Message.utf8Length("\u20ac"));
        assertEquals(4, Message.utf8Length("\uD83D\uDE42"));
        String mixed = "a\u00e9\u20ac\uD83D\uDE42";
        assertEquals(mixed.getBytes(StandardCharsets.UTF_8).length, Message.utf8Length(mixed));
    }

    @Test
    public void numbersUseTheFullUnsignedRanges() throws Exception {
        Message m = parse("{\"type\":\"CLIP_TEXT\",\"id\":\"a\",\"origin\":\"" + ID_A + "\",\"hash\":\"" + HASH
                + "\",\"ts\":9007199254740993,\"text\":\"x\"}");
        assertEquals(9007199254740993L, m.ts);
        rejects("{\"type\":\"IMAGE_CHUNK\",\"id\":\"a\",\"index\":4294967296,\"data\":\"AAAA\"}");
    }

    private static String repeat(char c, int count) {
        char[] chars = new char[count];
        java.util.Arrays.fill(chars, c);
        return new String(chars);
    }
}
