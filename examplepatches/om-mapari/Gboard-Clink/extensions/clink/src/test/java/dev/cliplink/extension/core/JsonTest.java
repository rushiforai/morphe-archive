package dev.cliplink.extension.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.Test;

public class JsonTest {
    private static Map<String, Object> parse(String text) throws JsonException {
        return Json.parse(text.getBytes(StandardCharsets.UTF_8));
    }

    private static void rejects(String text) {
        try {
            parse(text);
            fail("accepted: " + text);
        } catch (JsonException expected) {
            // ok
        }
    }

    @Test
    public void parsesAllValueKinds() throws Exception {
        Map<String, Object> m = parse(" {\"a\" : \"x\", \"b\":12, \"c\":-3, \"d\":1.5, \"e\":true,"
                + "\"f\":false,\"g\":null,\"h\":1e3 } ");
        assertEquals("x", m.get("a"));
        assertEquals(Long.valueOf(12), m.get("b"));
        assertEquals(Long.valueOf(-3), m.get("c"));
        assertEquals(Double.valueOf(1.5), m.get("d"));
        assertEquals(Boolean.TRUE, m.get("e"));
        assertEquals(Boolean.FALSE, m.get("f"));
        assertSame(Json.NULL, m.get("g"));
        assertEquals(Double.valueOf(1000.0), m.get("h"));
    }

    @Test
    public void emptyObjectIsValid() throws Exception {
        assertTrue(parse("{}").isEmpty());
    }

    @Test
    public void parsesEscapes() throws Exception {
        Map<String, Object> m = parse("{\"s\":\"a\\n\\t\\\"\\\\\\/\\b\\f\\r\\u00e9\\ud83d\\ude42\"}");
        assertEquals("a\n\t\"\\/\b\f\r\u00e9\uD83D\uDE42", m.get("s"));
    }

    @Test
    public void bigIntegerBecomesDouble() throws Exception {
        Object value = parse("{\"n\":99999999999999999999}").get("n");
        assertTrue(value instanceof Double);
    }

    @Test
    public void rejectsDuplicateKeys() {
        rejects("{\"a\":1,\"a\":2}");
    }

    @Test
    public void rejectsTrailingData() {
        rejects("{} x");
        rejects("{}{}");
        rejects("{\"a\":1},");
    }

    @Test
    public void rejectsNesting() {
        rejects("{\"a\":{}}");
        rejects("{\"a\":[]}");
        rejects("[]");
        rejects("[{}]");
    }

    @Test
    public void rejectsNonObjects() {
        rejects("");
        rejects("1");
        rejects("\"x\"");
        rejects("null");
        rejects("true");
    }

    @Test
    public void rejectsBadSyntax() {
        rejects("{");
        rejects("{\"a\"}");
        rejects("{\"a\":}");
        rejects("{\"a\":1,}");
        rejects("{,\"a\":1}");
        rejects("{a:1}");
        rejects("{'a':1}");
        rejects("{\"a\":1 \"b\":2}");
        rejects("{\"a\":tru}");
        rejects("{\"a\":nul}");
        rejects("{\"a\":True}");
    }

    @Test
    public void rejectsBadNumbers() {
        rejects("{\"a\":01}");
        rejects("{\"a\":-}");
        rejects("{\"a\":+1}");
        rejects("{\"a\":1.}");
        rejects("{\"a\":.5}");
        rejects("{\"a\":1e}");
        rejects("{\"a\":0x10}");
        rejects("{\"a\":NaN}");
        rejects("{\"a\":Infinity}");
        rejects("{\"a\":1e999}");
    }

    @Test
    public void rejectsBadEscapesAndControlCharacters() {
        rejects("{\"a\":\"\\x\"}");
        rejects("{\"a\":\"\\u12\"}");
        rejects("{\"a\":\"\\u12zz\"}");
        rejects("{\"a\":\"\\");
        rejects("{\"a\":\"line\nbreak\"}");
        rejects("{\"a\":\"tab\there\"}");
        rejects("{\"a\":\"nul\u0000\"}");
        rejects("{\"a\":\"unterminated}");
    }

    @Test
    public void rejectsLoneSurrogateEscapes() {
        rejects("{\"a\":\"\\ud83d\"}");
        rejects("{\"a\":\"\\ud83dx\"}");
        rejects("{\"a\":\"\\ude42\"}");
        rejects("{\"a\":\"\\ud83d\\u0041\"}");
    }

    @Test
    public void rejectsInvalidUtf8() {
        byte[] bad = {'{', '"', 'a', '"', ':', '"', (byte) 0xc3, (byte) 0x28, '"', '}'};
        try {
            Json.parse(bad);
            fail();
        } catch (JsonException expected) {
            // ok
        }
        byte[] overlong = {'{', '"', 'a', '"', ':', '"', (byte) 0xc0, (byte) 0xaf, '"', '}'};
        try {
            Json.parse(overlong);
            fail();
        } catch (JsonException expected) {
            // ok
        }
    }

    @Test
    public void rejectsByteOrderMark() {
        byte[] bom = {(byte) 0xef, (byte) 0xbb, (byte) 0xbf, '{', '}'};
        try {
            Json.parse(bom);
            fail();
        } catch (JsonException expected) {
            // ok
        }
    }

    @Test
    public void rejectsTooManyMembers() {
        StringBuilder text = new StringBuilder("{");
        for (int i = 0; i < 100; i++) {
            if (i > 0) {
                text.append(',');
            }
            text.append("\"k").append(i).append("\":1");
        }
        rejects(text.append('}').toString());
    }

    @Test
    public void validUnicodeInRawFormIsAccepted() throws Exception {
        assertEquals("\u00e9\uD83D\uDE42", parse("{\"a\":\"\u00e9\uD83D\uDE42\"}").get("a"));
    }

    @Test
    public void writerEscapesAndRoundTrips() throws Exception {
        String tricky = "q\"\\\n\r\t\b\f\u0001\u001f \u00e9\uD83D\uDE42";
        String json = Json.writer().string("type", "X").number("n", 42).bool("b", true)
                .string("s", tricky).build();
        Map<String, Object> m = parse(json);
        assertEquals("X", m.get("type"));
        assertEquals(Long.valueOf(42), m.get("n"));
        assertEquals(Boolean.TRUE, m.get("b"));
        assertEquals(tricky, m.get("s"));
        assertTrue(json.startsWith("{\"type\":\"X\""));
    }
}
