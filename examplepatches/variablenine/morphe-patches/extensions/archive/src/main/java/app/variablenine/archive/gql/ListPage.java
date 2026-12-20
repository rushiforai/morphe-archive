package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.variablenine.archive.merge.Cursor;
import app.variablenine.archive.merge.Merger;

/**
 * A page of one of Reddit's lists: {@code {"pageInfo":{"hasNextPage":..,"endCursor":..},"edges":[..]}}
 * somewhere inside an answer. Posts and comments are both handed out this way.
 */
final class ListPage extends Page {

    /** Turns one entry of the list, as text, into what the merge needs to know about it. */
    interface Entries {
        Merger.Live<String> read(String edge);
    }

    /** Reddit's answer. Null: Reddit was not asked. */
    private final String text;
    /** Where the list is, when all of it has to be written anew. Null: only the three below. */
    private final int[] whole;
    private final int[] edges;
    private final int[] hasNextPage;
    private final int[] endCursor;
    /** What goes around the list where it is written in place of something larger that is missing. */
    private final String open;
    private final String close;

    private ListPage(String text, int[] whole, int[] edges, int[] hasNextPage, int[] endCursor,
                     List<Merger.Live<String>> entries, boolean hasNext, String next, String open, String close) {
        super(entries, hasNext, next);
        this.text = text;
        this.whole = whole;
        this.edges = edges;
        this.hasNextPage = hasNextPage;
        this.endCursor = endCursor;
        this.open = open;
        this.close = close;
    }

    /** Whether Reddit's answer reports errors. Such an answer is left alone. */
    static boolean failed(String text) {
        int[] errors = JsonText.find(text, "errors");
        if (errors == null || JsonText.isNull(text, errors)) return false;
        List<int[]> list = JsonText.elements(text, errors);
        return list == null || !list.isEmpty();
    }

    /**
     * @param list where the list is in the text. It may be null there: a person who
     *             hides everything has no list.
     * @return null if what is there is neither a list nor null
     */
    static ListPage read(String text, int[] list, Entries reader) {
        return read(text, list, reader, false);
    }

    /**
     * @param cursorOnly the list does not say whether there is a next page: it has one
     *                   wherever it names a cursor. That is how the list of a community
     *                   is handed out.
     */
    static ListPage read(String text, int[] list, Entries reader, boolean cursorOnly) {
        int[] edges = JsonText.member(text, list, "edges");
        int[] pageInfo = JsonText.member(text, list, "pageInfo");
        int[] hasNextPage = cursorOnly ? null : JsonText.member(text, pageInfo, "hasNextPage");
        int[] endCursor = JsonText.member(text, pageInfo, "endCursor");
        List<int[]> elements = JsonText.elements(text, edges);

        boolean hasNext = false;
        String next = null;
        if (endCursor != null && (cursorOnly || (hasNextPage != null && isText(text, hasNextPage, "true")))) {
            Object cursor = value(text, endCursor);
            // The app takes an empty cursor for the end of the list as well.
            if (cursor instanceof String && !((String) cursor).isEmpty()) {
                hasNext = true;
                next = (String) cursor;
            }
        }

        List<Merger.Live<String>> entries = new ArrayList<>();
        if (elements != null) {
            for (int[] element : elements) entries.add(reader.read(text.substring(element[0], element[1])));
        }

        // No list at all, or a list built in a way not seen before: all of it is written anew.
        boolean whole = elements == null || (hasNextPage == null && !cursorOnly) || endCursor == null;
        if (whole && !JsonText.isNull(text, list) && text.charAt(list[0]) != '{') return null;
        return new ListPage(text, whole ? list : null, edges, hasNextPage, endCursor, entries, hasNext, next,
                "", "");
    }

    /**
     * The page of an answer that has null where the object holding the list would be.
     *
     * @param place where that null is
     * @param open  what stands in front of the list inside that object
     * @param close and what stands behind it
     */
    static ListPage absent(String text, int[] place, String open, String close) {
        return new ListPage(text, place, null, null, null,
                Collections.<Merger.Live<String>>emptyList(), false, null, open, close);
    }

    static ListPage none() {
        return new ListPage(null, null, null, null, null,
                Collections.<Merger.Live<String>>emptyList(), false, null, "", "");
    }

    /**
     * @param edges  the entries of the page, as the text of a JSON array
     * @param next   where the list continues. Null: it ends here.
     * @param before what stands in front of the list in an answer made from nothing
     * @param after  and what stands behind it
     */
    String write(CharSequence edges, Cursor next, String before, String after) {
        String cursor = next == null ? null : next.encode();
        String more = cursor == null ? "false" : "true";
        String end = cursor == null ? "null" : JSONObject.quote(cursor);

        if (text != null && whole == null) {
            Splice splice = new Splice(text).put(this.edges, edges).put(endCursor, end);
            if (hasNextPage != null) splice.put(hasNextPage, more);
            return splice.done();
        }
        String list = "{\"pageInfo\":{\"__typename\":\"PageInfo\",\"hasNextPage\":" + more
                + ",\"endCursor\":" + end + "},\"edges\":" + edges + "}";
        if (text == null) return before + list + after;
        // Nothing to put where Reddit had nothing: Reddit's answer as it was.
        if (cursor == null && edges.length() == 2 && JsonText.isNull(text, whole)) return text;
        return new Splice(text).put(whole, open + list + close).done();
    }

    /**
     * Reads the answer to a question about things by their ids: a list of objects, each
     * with its id, under one member of {@code data}.
     *
     * <p>Not everything in such a list says which thing it is about. Nothing at all in
     * the place of a thing is one case, and the shell of a post that was deleted from
     * somebody's profile is another: the app's question asks for the id of a post kind
     * by kind, and has no words for that kind. Both say that a thing is gone, which is
     * what is concluded about a thing that is missing anyway. Anything else that cannot
     * be placed is noted: see {@link LookupAnswer#unplaced}.</p>
     *
     * <p>An answer may also say something about the same thing twice. Where it says the
     * same both times, that is taken. Where it does not, neither is: nothing is known
     * about the thing then. Either way one of the two stands where something else was
     * expected, and that is noted as well.</p>
     *
     * @param prefix what the ids start with: t1_ or t3_
     * @return null if the answer is not an answer to the question
     */
    static LookupAnswer byId(String text, String member, String prefix) throws Exception {
        JSONObject root = new JSONObject(text);
        JSONArray errors = root.optJSONArray("errors");
        if (errors != null && errors.length() > 0) return null;
        JSONObject data = root.optJSONObject("data");
        // No list says nothing about any one of the things. An empty list says they are all gone.
        JSONArray list = data == null ? null : data.optJSONArray(member);
        if (list == null) return null;
        LookupAnswer out = new LookupAnswer();
        out.places = list.length();
        // The things the answer says two different things about.
        Set<String> contested = new HashSet<>();
        for (int i = 0; i < list.length(); i++) {
            if (list.isNull(i)) continue;
            JSONObject thing = list.optJSONObject(i);
            Object id = thing == null ? null : thing.opt("id");
            if (!(id instanceof String) || !((String) id).startsWith(prefix)) {
                if (!isShell(thing)) out.unplaced = true;
                continue;
            }
            String key = ((String) id).substring(prefix.length());
            JSONObject first = out.byId.get(key);
            if (first == null && !contested.contains(key)) {
                out.byId.put(key, thing);
                continue;
            }
            out.unplaced = true;
            if (first != null && !same(first, thing)) {
                out.byId.remove(key);
                contested.add(key);
            }
        }
        return out;
    }

    /** Whether two things of an answer say the same, word for word. */
    private static boolean same(JSONObject one, JSONObject other) {
        String text = one.toString();
        return text != null && text.equals(other.toString());
    }

    /** The shell of a thing that is gone, as it comes where the question did not ask for its id. */
    private static boolean isShell(JSONObject thing) {
        if (thing == null || !thing.isNull("id")) return false;
        Object type = thing.opt("__typename");
        return type instanceof String && ((String) type).startsWith("Deleted");
    }

    static boolean isText(String text, int[] range, String expected) {
        if (range == null) return false;
        if (text.charAt(range[0]) == '"') {
            return range[1] - range[0] == expected.length() + 2 && text.startsWith(expected, range[0] + 1);
        }
        return range[1] - range[0] == expected.length() && text.startsWith(expected, range[0]);
    }

    /** The JSON value in a range: text, a number, a boolean, {@link JSONObject#NULL}. */
    private static Object value(String text, int[] range) {
        try {
            return new JSONTokener(text.substring(range[0], range[1])).nextValue();
        } catch (Exception e) {
            return null;
        }
    }

    /** A count or score as the app can read it: a whole number that fits 32 bits. */
    static long whole(long value, long least) {
        return Math.max(least, Math.min(Integer.MAX_VALUE, value));
    }
}
