package app.variablenine.archive.gql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JsonTextTest {

    private static String cut(String text, int[] range) {
        return range == null ? null : text.substring(range[0], range[1]);
    }

    @Test
    public void findsAValueByItsPath() {
        String text = "{\"data\":{\"a\":{\"edges\":[1,2],\"n\":null},\"b\":\"x\"},\"extensions\":{}}";
        assertEquals("[1,2]", cut(text, JsonText.find(text, "data", "a", "edges")));
        assertEquals("null", cut(text, JsonText.find(text, "data", "a", "n")));
        assertTrue(JsonText.isNull(text, JsonText.find(text, "data", "a", "n")));
        assertFalse(JsonText.isNull(text, JsonText.find(text, "data", "b")));
        assertEquals("\"x\"", cut(text, JsonText.find(text, "data", "b")));
        assertEquals("{}", cut(text, JsonText.find(text, "extensions")));
        assertEquals(text, cut(text, JsonText.find(text)));
    }

    @Test
    public void aMissingMemberIsNotAnError() {
        String text = "{\"data\":{\"a\":null,\"list\":[{\"a\":1}]}}";
        assertNull(JsonText.find(text, "data", "missing"));
        assertNull("null has no members", JsonText.find(text, "data", "a", "edges"));
        assertNull("an array has no members", JsonText.find(text, "data", "list", "a"));
        assertNull(JsonText.find(text, "errors"));
    }

    @Test
    public void namesInsideStringsAndDeeperObjectsDoNotCount() {
        String text = "{\"x\":\"\\\"edges\\\":[9]\",\"y\":{\"edges\":[8]},\"edges\":[7],\"edge\":[6],\"edgesX\":[5]}";
        assertEquals("[7]", cut(text, JsonText.find(text, "edges")));
        assertEquals("[6]", cut(text, JsonText.find(text, "edge")));
    }

    @Test
    public void whitespaceAndEscapesAreSteppedOver() {
        String text = " {\n \"a\" :\t[ {\"s\":\"q\\\"]}\\\\\"} ,\r\n [ ] , \"}\" , -1.5e+3 , true ]\n, \"b\" : 1 } ";
        int[] a = JsonText.find(text, "a");
        List<int[]> elements = JsonText.elements(text, a);
        assertEquals(5, elements.size());
        assertEquals("{\"s\":\"q\\\"]}\\\\\"}", cut(text, elements.get(0)));
        assertEquals("[ ]", cut(text, elements.get(1)));
        assertEquals("\"}\"", cut(text, elements.get(2)));
        assertEquals("-1.5e+3", cut(text, elements.get(3)));
        assertEquals("true", cut(text, elements.get(4)));
        assertEquals("1", cut(text, JsonText.find(text, "b")));
    }

    @Test
    public void elementsOfAnEmptyArrayAndOfSomethingElse() {
        String text = "{\"a\":[],\"b\":{},\"c\":null}";
        assertEquals(0, JsonText.elements(text, JsonText.find(text, "a")).size());
        assertNull(JsonText.elements(text, JsonText.find(text, "b")));
        assertNull(JsonText.elements(text, JsonText.find(text, "c")));
        assertNull(JsonText.elements(text, null));
    }

    @Test
    public void memberOfAnObjectInsideAnArray() {
        String text = "{\"edges\":[{\"node\":{\"id\":\"t1_a\"}},{\"node\":null}]}";
        List<int[]> elements = JsonText.elements(text, JsonText.find(text, "edges"));
        assertEquals("{\"id\":\"t1_a\"}", cut(text, JsonText.member(text, elements.get(0), "node")));
        assertEquals("null", cut(text, JsonText.member(text, elements.get(1), "node")));
        assertNull(JsonText.member(text, elements.get(0), "cursor"));
    }

    @Test
    public void brokenTextIsRefused() {
        String[] broken = {
                "", " ", "{", "{\"a\"", "{\"a\":", "{\"a\":1", "{\"a\":[1,2", "{\"a\":\"x", "{\"a\" 1}", "{a:1}",
                "{\"a\":[1 2]}", "{\"a\":{\"b\":1 \"c\":2}}", "{\"a\":}", "{\"a\":[,]}", "{\"a\":1}}",
                "{\"a\":1} x", "{\"a\":tru}", "{\"a\":nil}", "{\"a\":1,}", "[1,]", "{\"a\":\"x\\\"}",
        };
        for (String text : broken) {
            try {
                JsonText.check(text);
                fail("accepted: " + text);
            } catch (JsonText.Malformed expected) {
                // Refused, which is what a broken text deserves.
            }
        }
        for (String fine : new String[]{"{}", "[]", " {\"a\":[1,-2.5e3,true,false,null,\"x\",{}]} \n", "1", "\"s\""}) {
            JsonText.check(fine);
        }
    }

    @Test
    public void aTextNestedBeyondReasonIsRefusedInsteadOfOverflowingTheStack() {
        StringBuilder deep = new StringBuilder("{\"a\":");
        for (int i = 0; i < 100_000; i++) deep.append('[');
        try {
            JsonText.find(deep.toString(), "a");
            fail();
        } catch (JsonText.Malformed expected) {
            // Good.
        }
    }

    /** Random documents: every member that a real JSON library finds is found at the same place. */
    @Test
    public void agreesWithARealJsonLibraryOnRandomDocuments() throws Exception {
        Random random = new Random(42);
        for (int round = 0; round < 400; round++) {
            JSONObject root = object(random, 0);
            String text = round % 2 == 0 ? root.toString() : root.toString(2);
            JsonText.check(text);
            walk(text, new ArrayList<String>(), new JSONObject(text));
        }
    }

    private static void walk(String text, List<String> path, JSONObject object) throws Exception {
        for (java.util.Iterator<String> names = object.keys(); names.hasNext(); ) {
            String name = names.next();
            // Names are compared as written: one that needs escaping is out of scope, and
            // the only thing asked of it is that it is stepped over correctly.
            if (name.indexOf('"') >= 0 || name.indexOf('\\') >= 0) continue;
            path.add(name);
            int[] range = JsonText.find(text, path.toArray(new String[0]));
            assertNotNull(path.toString(), range);
            Object expected = object.get(name);
            String piece = text.substring(range[0], range[1]);
            // Parsed on its own, the piece must be the same value the library found.
            Object actual = new JSONObject("{\"v\":" + piece + "}").get("v");
            assertEquals(path.toString(), String.valueOf(expected), String.valueOf(actual));
            if (expected instanceof JSONObject) walk(text, path, (JSONObject) expected);
            if (expected instanceof JSONArray) {
                List<int[]> elements = JsonText.elements(text, range);
                JSONArray array = (JSONArray) expected;
                assertEquals(array.length(), elements.size());
                for (int i = 0; i < array.length(); i++) {
                    Object element = new JSONObject("{\"v\":" + cut(text, elements.get(i)) + "}").get("v");
                    assertEquals(String.valueOf(array.get(i)), String.valueOf(element));
                }
            }
            path.remove(path.size() - 1);
        }
    }

    private static final String[] NAMES = {"data", "edges", "node", "id", "a b", "ü", "x\"y", "back\\slash", "", "n"};
    private static final String[] STRINGS = {"", "plain", "quote \" inside", "back \\ slash", "{[,]}:", "tab\tnew\nline",
            "ä中😀", "\\\"", "null"};

    private static JSONObject object(Random random, int depth) throws Exception {
        JSONObject out = new JSONObject();
        int members = random.nextInt(5);
        for (int i = 0; i < members; i++) {
            out.put(NAMES[random.nextInt(NAMES.length)] + (random.nextBoolean() ? "" : i), value(random, depth));
        }
        return out;
    }

    private static Object value(Random random, int depth) throws Exception {
        switch (random.nextInt(depth > 4 ? 5 : 7)) {
            case 0:
                return STRINGS[random.nextInt(STRINGS.length)];
            case 1:
                return random.nextInt(2000) - 1000;
            case 2:
                return random.nextBoolean();
            case 3:
                return JSONObject.NULL;
            case 4:
                return random.nextInt(100000) / 64.0;
            case 5:
                return object(random, depth + 1);
            default:
                JSONArray array = new JSONArray();
                int n = random.nextInt(4);
                for (int i = 0; i < n; i++) array.put(value(random, depth + 1));
                return array;
        }
    }
}
