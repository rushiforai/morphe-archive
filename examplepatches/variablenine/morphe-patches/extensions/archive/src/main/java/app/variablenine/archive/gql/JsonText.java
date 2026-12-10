package app.variablenine.archive.gql;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds where things are inside a JSON text, without turning the text into objects.
 *
 * <p>A response of Reddit's is changed by cutting its text at the right places and
 * putting new pieces in between. Everything Reddit sent stays exactly as it was sent,
 * character for character: numbers keep their spelling, unknown fields stay, and a
 * field added by a later version of Reddit cannot get lost on the way through.
 * Reading the whole response into objects and writing it out again would be shorter
 * to write and could do none of that.</p>
 *
 * <p>Positions are indexes into the text; a range is {@code [start, end)}. Member names
 * are compared as they are written in the text, which is right for the plain names of a
 * GraphQL response and would miss a name that the sender chose to write with escapes.</p>
 */
public final class JsonText {

    /** Deeper than any response of Reddit's by far. Stops a hostile text from exhausting the stack. */
    private static final int MAX_DEPTH = 200;

    private JsonText() {
    }

    /** The text is not JSON, or not shaped the way the caller needs. */
    public static final class Malformed extends RuntimeException {
        Malformed(String message) {
            super(message, null, false, false);
        }
    }

    /**
     * Makes sure the text is one complete JSON value and nothing else, so that cutting
     * it up cannot turn a damaged text into a different damaged text.
     *
     * @throws Malformed if it is not
     */
    public static void check(String text) {
        int end = skipSpace(text, skipValue(text, skipSpace(text, 0), 0));
        if (end != text.length()) throw new Malformed("text after the end");
    }

    /**
     * @param path names of object members to walk down from the root
     * @return where the value at the end of the path is, or null if a member on the way is
     * missing or is not an object
     */
    public static int[] find(String text, String... path) {
        int start = skipSpace(text, 0);
        for (String name : path) {
            if (start >= text.length() || text.charAt(start) != '{') return null;
            start = member(text, start, name);
            if (start < 0) return null;
        }
        return new int[]{start, skipValue(text, start, 0)};
    }

    /** @return where the value of the member is inside the object starting at {@code object}, or null */
    public static int[] member(String text, int[] object, String name) {
        if (object == null || text.charAt(object[0]) != '{') return null;
        int start = member(text, object[0], name);
        return start < 0 ? null : new int[]{start, skipValue(text, start, 0)};
    }

    /** @return the elements of the array at {@code array}, or null if there is no array there */
    public static List<int[]> elements(String text, int[] array) {
        if (array == null || array[0] >= text.length() || text.charAt(array[0]) != '[') return null;
        List<int[]> out = new ArrayList<>();
        int i = skipSpace(text, array[0] + 1);
        if (at(text, i) == ']') return out;
        while (true) {
            int end = skipValue(text, i, 0);
            out.add(new int[]{i, end});
            i = skipSpace(text, end);
            char c = at(text, i);
            if (c == ']') return out;
            if (c != ',') throw new Malformed("array");
            i = skipSpace(text, i + 1);
        }
    }

    public static boolean isNull(String text, int[] range) {
        return range != null && text.startsWith("null", range[0]) && range[1] - range[0] == 4;
    }

    /** @return the start of the member's value, or -1 */
    private static int member(String text, int object, String name) {
        int i = skipSpace(text, object + 1);
        if (at(text, i) == '}') return -1;
        while (true) {
            if (at(text, i) != '"') throw new Malformed("member name");
            int nameEnd = skipString(text, i);
            boolean match = nameEnd - i - 2 == name.length() && text.startsWith(name, i + 1);
            i = skipSpace(text, nameEnd);
            if (at(text, i) != ':') throw new Malformed("colon");
            i = skipSpace(text, i + 1);
            if (match) return i;
            i = skipSpace(text, skipValue(text, i, 0));
            char c = at(text, i);
            if (c == '}') return -1;
            if (c != ',') throw new Malformed("object");
            i = skipSpace(text, i + 1);
        }
    }

    /** @return the index just behind the value that starts at {@code i} */
    private static int skipValue(String text, int i, int depth) {
        if (depth > MAX_DEPTH) throw new Malformed("too deep");
        char c = at(text, i);
        if (c == '"') return skipString(text, i);
        if (c == '{') {
            i = skipSpace(text, i + 1);
            if (at(text, i) == '}') return i + 1;
            while (true) {
                if (at(text, i) != '"') throw new Malformed("member name");
                i = skipSpace(text, skipString(text, i));
                if (at(text, i) != ':') throw new Malformed("colon");
                i = skipSpace(text, skipValue(text, skipSpace(text, i + 1), depth + 1));
                c = at(text, i);
                if (c == '}') return i + 1;
                if (c != ',') throw new Malformed("object");
                i = skipSpace(text, i + 1);
            }
        }
        if (c == '[') {
            i = skipSpace(text, i + 1);
            if (at(text, i) == ']') return i + 1;
            while (true) {
                i = skipSpace(text, skipValue(text, i, depth + 1));
                c = at(text, i);
                if (c == ']') return i + 1;
                if (c != ',') throw new Malformed("array");
                i = skipSpace(text, i + 1);
            }
        }
        // One of true, false, null, or a number.
        if (c == 't') return word(text, i, "true");
        if (c == 'f') return word(text, i, "false");
        if (c == 'n') return word(text, i, "null");
        int start = i;
        while (i < text.length()) {
            c = text.charAt(i);
            boolean numeric = (c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E';
            if (!numeric) break;
            i++;
        }
        if (i == start) throw new Malformed("value");
        return i;
    }

    private static int word(String text, int i, String word) {
        if (!text.startsWith(word, i)) throw new Malformed("value");
        return i + word.length();
    }

    /** @return the index just behind the closing quote of the string that starts at {@code i} */
    private static int skipString(String text, int i) {
        int n = text.length();
        for (i++; i < n; i++) {
            char c = text.charAt(i);
            if (c == '\\') i++;
            else if (c == '"') return i + 1;
        }
        throw new Malformed("string");
    }

    private static int skipSpace(String text, int i) {
        int n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c != ' ' && c != '\n' && c != '\r' && c != '\t') break;
            i++;
        }
        return i;
    }

    private static char at(String text, int i) {
        if (i >= text.length()) throw new Malformed("ends early");
        return text.charAt(i);
    }
}
