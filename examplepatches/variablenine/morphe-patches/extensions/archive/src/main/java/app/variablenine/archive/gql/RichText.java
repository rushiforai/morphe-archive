package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.variablenine.archive.core.Text;

/**
 * Turns the markdown of a comment or post, as the archive stores it, into the "rich
 * text" the app draws.
 *
 * <p>The app does not draw a comment from its markdown. Reddit sends every text a
 * second time, as a list of paragraphs, quotes, lists and so on, each a small JSON
 * object, and that list is what the app draws: a comment without it is drawn as an
 * empty line. The archive has the markdown only, so the list is made here.</p>
 *
 * <p>What is written, as the app's own reader of it was read in version 2026.40.0:</p>
 * <pre>
 * {"document":[
 *   {"e":"par","c":[{"e":"text","t":"some bold text","f":[[1,5,4]]},
 *                   {"e":"link","t":"words","u":"https://.."},{"e":"br"},
 *                   {"e":"r/","t":"name","l":false},{"e":"u/","t":"name","l":false},
 *                   {"e":"spoilertext","c":[{"e":"text","t":".."}]}]},
 *   {"e":"blockquote","c":[{"e":"par",..}]},
 *   {"e":"list","o":false,"c":[{"e":"li","c":[{"e":"par",..}]}]},
 *   {"e":"h","l":2,"c":[{"e":"raw","t":".."}]},
 *   {"e":"code","c":[{"e":"raw","t":"one line"}]},
 *   {"e":"hr"},
 *   {"e":"table","h":[{"a":"L","c":[..]}],"c":[[{"c":[..]}]]}]}
 * </pre>
 * <p>{@code f} marks stretches of {@code t}: what, from where, how many characters. What:
 * 1 bold, 2 italic, 8 struck through, 32 raised, 64 code, added up.</p>
 *
 * <p>This is not Reddit's own converter, and where the two would differ a text looks a
 * little different from how Reddit showed it: nothing is lost, the marks of the markdown
 * are shown as they were typed. Pictures and animations inside a text are known to
 * Reddit by ids that only Reddit can turn into addresses; they are named in words.</p>
 */
public final class RichText {

    private static final int BOLD = 1;
    private static final int ITALIC = 2;
    private static final int STRUCK = 8;
    private static final int RAISED = 32;
    private static final int CODE = 64;

    /** Quotes inside quotes and lists inside lists, as deep as this. Deeper ones are drawn at this depth. */
    private static final int DEEPEST = 6;
    /** A text longer than this is cut. Reddit takes 40 000 characters for a post and 10 000 for a comment. */
    private static final int LONGEST = 60_000;
    /** No more than this many columns are made of a table. */
    private static final int WIDEST = 30;

    private RichText() {
    }

    /**
     * @param note     a line that is put in front of the text, in italics. Null: none.
     * @param markdown the text as the archive stores it: {@code < > &} written as HTML entities
     * @return the document as JSON text. Never null, and never anything the app cannot read:
     * a text that is not understood is written as plain paragraphs.
     */
    public static String document(String note, String markdown) {
        try {
            return new JSONObject().put("document", blocksOf(note, markdown)).toString();
        } catch (Throwable t) {
            // Nothing in there can fail for a reason that is known. If it does: no text at all.
            return "{\"document\":[]}";
        }
    }

    /**
     * The same as the list a document holds, for a text that is added to a document
     * which is there already. Never null and never throws.
     */
    static JSONArray blocksOf(String note, String markdown) {
        try {
            return blocks(note, markdown, true);
        } catch (Throwable t) {
            try {
                return blocks(note, markdown, false);
            } catch (Throwable again) {
                return new JSONArray();
            }
        }
    }

    /** @param marked whether the marks of markdown are read. Without, the text is written as plain paragraphs. */
    static String document(String note, String markdown, boolean marked) throws Exception {
        return new JSONObject().put("document", blocks(note, markdown, marked)).toString();
    }

    private static JSONArray blocks(String note, String markdown, boolean marked) throws Exception {
        JSONArray blocks = new JSONArray();
        if (note != null && !note.isEmpty()) blocks.put(note(note));
        String text = markdown == null ? "" : markdown;
        if (text.length() > LONGEST) text = text.substring(0, LONGEST);
        text = Text.unescape(text);
        if (marked) {
            blocks(lines(text), 0, blocks);
        } else {
            for (String part : text.split("\n\\s*\n")) {
                String words = part.trim();
                if (!words.isEmpty()) blocks.put(paragraph(new JSONArray().put(text(words, 0))));
            }
        }
        if (blocks.length() == 0) blocks.put(paragraph(new JSONArray().put(text("", 0))));
        return blocks;
    }

    /** A line of ours, in italics. It is not read as markdown. */
    static JSONObject note(String words) throws Exception {
        return paragraph(new JSONArray().put(text(words, ITALIC)));
    }

    private static List<String> lines(String text) {
        List<String> lines = new ArrayList<>();
        int start = 0;
        int n = text.length();
        for (int i = 0; i <= n; i++) {
            if (i == n || text.charAt(i) == '\n') {
                int end = i > start && text.charAt(i - 1) == '\r' ? i - 1 : i;
                lines.add(text.substring(start, end).replace("\t", "    ").replace("\u200B", ""));
                start = i + 1;
            }
        }
        return lines;
    }

    // ---- blocks ------------------------------------------------------------------------------

    private static void blocks(List<String> lines, int depth, JSONArray out) throws Exception {
        int n = lines.size();
        int i = 0;
        while (i < n) {
            String line = lines.get(i);
            if (isBlank(line)) {
                i++;
                continue;
            }
            int indent = indent(line);
            String rest = line.substring(indent);

            // A fenced block of code: ``` to ```.
            if (indent < 4 && isFence(rest)) {
                char mark = rest.charAt(0);
                JSONArray code = new JSONArray();
                int j = i + 1;
                boolean closed = false;
                for (; j < n; j++) {
                    String inner = lines.get(j);
                    String trimmed = inner.trim();
                    if (trimmed.length() >= 3 && isFence(trimmed) && trimmed.charAt(0) == mark
                            && trimmed.replace(String.valueOf(mark), "").isEmpty()) {
                        closed = true;
                        break;
                    }
                    code.put(raw(inner));
                }
                if (closed || j >= n) {
                    if (code.length() == 0) code.put(raw(""));
                    out.put(new JSONObject().put("e", "code").put("c", code));
                    i = closed ? j + 1 : j;
                    continue;
                }
            }
            // An indented block of code.
            if (indent >= 4) {
                JSONArray code = new JSONArray();
                int j = i;
                int lastFull = i;
                for (; j < n; j++) {
                    String inner = lines.get(j);
                    if (isBlank(inner)) {
                        code.put(raw(""));
                        continue;
                    }
                    if (indent(inner) < 4) break;
                    code.put(raw(inner.substring(4)));
                    lastFull = j;
                }
                // Blank lines at the end belong to what follows.
                while (code.length() > lastFull - i + 1) code.remove(code.length() - 1);
                out.put(new JSONObject().put("e", "code").put("c", code));
                i = lastFull + 1;
                continue;
            }
            if (isRule(rest)) {
                out.put(new JSONObject().put("e", "hr"));
                i++;
                continue;
            }
            int level = heading(rest);
            if (level > 0) {
                String words = rest.substring(level).trim();
                // "## words ##"
                int end = words.length();
                while (end > 0 && words.charAt(end - 1) == '#') end--;
                if (end < words.length() && (end == 0 || words.charAt(end - 1) == ' ')) words = words.substring(0, end).trim();
                out.put(new JSONObject().put("e", "h").put("l", level)
                        .put("c", new JSONArray().put(raw(stripped(words)))));
                i++;
                continue;
            }
            if (isQuote(rest)) {
                List<String> inner = new ArrayList<>();
                int j = i;
                for (; j < n; j++) {
                    String q = lines.get(j);
                    if (isBlank(q)) break;
                    String t = q.substring(indent(q));
                    if (isQuote(t)) {
                        t = t.substring(1);
                        if (t.startsWith(" ")) t = t.substring(1);
                        inner.add(t);
                    } else if (startsBlock(t, q)) {
                        break;
                    } else {
                        // A line without the mark goes on with the quote, as Reddit has it.
                        inner.add(t);
                    }
                }
                JSONArray quoted = new JSONArray();
                if (depth < DEEPEST) blocks(inner, depth + 1, quoted);
                else for (String q : inner) if (!isBlank(q)) quoted.put(paragraph(inline(q.trim())));
                if (quoted.length() == 0) quoted.put(paragraph(new JSONArray().put(text("", 0))));
                out.put(new JSONObject().put("e", "blockquote").put("c", quoted));
                i = j;
                continue;
            }
            if (item(rest) != null) {
                i = list(lines, i, depth, out);
                continue;
            }
            if (i + 1 < n && rest.indexOf('|') >= 0 && isTableRule(lines.get(i + 1))) {
                i = table(lines, i, out);
                continue;
            }

            // A paragraph: up to an empty line or to the start of something else.
            StringBuilder words = new StringBuilder(rest);
            boolean hard = endsHard(line);
            JSONArray inline = new JSONArray();
            int j = i + 1;
            for (; j < n; j++) {
                String next = lines.get(j);
                if (isBlank(next)) break;
                String t = next.substring(indent(next));
                if (startsBlock(t, next) || (j + 1 < n && t.indexOf('|') >= 0 && isTableRule(lines.get(j + 1)))) break;
                if (hard) {
                    append(inline, inline(trimHard(words.toString())));
                    inline.put(new JSONObject().put("e", "br"));
                    words.setLength(0);
                } else {
                    words.append(' ');
                }
                words.append(t);
                hard = endsHard(next);
            }
            append(inline, inline(trimHard(words.toString())));
            if (inline.length() > 0) out.put(paragraph(inline));
            i = j;
        }
    }

    /** Whether a line begins something that ends the paragraph before it. */
    private static boolean startsBlock(String rest, String line) {
        if (indent(line) >= 4) return false;
        return isFence(rest) || isRule(rest) || heading(rest) > 0 || isQuote(rest) || item(rest) != null;
    }

    private static boolean isBlank(String line) {
        for (int i = 0; i < line.length(); i++) if (line.charAt(i) > ' ') return false;
        return true;
    }

    private static int indent(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) == ' ') i++;
        return i;
    }

    private static boolean endsHard(String line) {
        return line.endsWith("  ") || (line.endsWith("\\") && !line.endsWith("\\\\"));
    }

    private static String trimHard(String words) {
        String t = words;
        if (t.endsWith("\\") && !t.endsWith("\\\\")) t = t.substring(0, t.length() - 1);
        return t.trim();
    }

    private static boolean isFence(String rest) {
        return rest.startsWith("```") || rest.startsWith("~~~");
    }

    /** Three or more of * - _ and nothing else but spaces. */
    private static boolean isRule(String rest) {
        char mark = 0;
        int count = 0;
        for (int i = 0; i < rest.length(); i++) {
            char c = rest.charAt(i);
            if (c == ' ') continue;
            if (c != '*' && c != '-' && c != '_') return false;
            if (mark == 0) mark = c;
            else if (c != mark) return false;
            count++;
        }
        return count >= 3;
    }

    /** @return 1 to 6 for a heading line, 0 for any other */
    private static int heading(String rest) {
        int level = 0;
        while (level < rest.length() && rest.charAt(level) == '#') level++;
        if (level < 1 || level > 6) return 0;
        // "#1 of ten" is no heading.
        if (level < rest.length() && rest.charAt(level) != ' ') return 0;
        return level;
    }

    private static boolean isQuote(String rest) {
        // ">!" begins something hidden, where it is closed again on the line.
        return rest.startsWith(">") && !(rest.startsWith(">!") && rest.indexOf("!<", 2) > 0);
    }

    /**
     * @return for a line that begins an item of a list: whether the list is numbered, and
     * where the words of the item begin. Null: no such line.
     */
    private static int[] item(String rest) {
        int n = rest.length();
        if (n >= 2 && (rest.charAt(0) == '*' || rest.charAt(0) == '-' || rest.charAt(0) == '+')
                && rest.charAt(1) == ' ') {
            return new int[]{0, 2};
        }
        int digits = 0;
        while (digits < n && digits < 9 && rest.charAt(digits) >= '0' && rest.charAt(digits) <= '9') digits++;
        if (digits > 0 && digits + 1 < n && (rest.charAt(digits) == '.' || rest.charAt(digits) == ')')
                && rest.charAt(digits + 1) == ' ') {
            return new int[]{1, digits + 2};
        }
        return null;
    }

    /** A list that begins at line {@code from}. @return the line after it */
    private static int list(List<String> lines, int from, int depth, JSONArray out) throws Exception {
        int n = lines.size();
        int base = indent(lines.get(from));
        boolean ordered = item(lines.get(from).substring(base))[0] == 1;
        JSONArray items = new JSONArray();
        int i = from;
        while (i < n) {
            String line = lines.get(i);
            int indent = indent(line);
            int[] item = isBlank(line) ? null : item(line.substring(indent));
            // An item of this list begins at the list's own depth, give or take a space.
            if (item == null || indent < base || indent > base + 1) break;

            // The item: its own line, the lines that go on with it, and what stands further in.
            StringBuilder words = new StringBuilder(line.substring(indent + item[1]));
            List<String> inner = new ArrayList<>();
            int j = i + 1;
            for (; j < n; j++) {
                String next = lines.get(j);
                if (isBlank(next)) {
                    // One empty line, and then something further in: the item goes on.
                    if (j + 1 < n && !isBlank(lines.get(j + 1)) && indent(lines.get(j + 1)) >= base + 2) {
                        inner.add("");
                        continue;
                    }
                    break;
                }
                int nextIndent = indent(next);
                String nextRest = next.substring(nextIndent);
                if (nextIndent >= base + 2) {
                    if (inner.isEmpty() && item(nextRest) == null && !startsBlock(nextRest, next.substring(base + 2))) {
                        words.append(' ').append(nextRest);
                    } else {
                        inner.add(next.substring(base + 2));
                    }
                } else if (item(nextRest) != null || !inner.isEmpty() || startsBlock(nextRest, next)) {
                    break;
                } else {
                    // A line that is not set in goes on with the item all the same, as Reddit has it.
                    words.append(' ').append(nextRest);
                }
            }
            JSONArray content = new JSONArray();
            content.put(paragraph(inline(words.toString().trim())));
            if (!inner.isEmpty()) {
                if (depth < DEEPEST) {
                    blocks(inner, depth + 1, content);
                } else {
                    for (String s : inner) if (!isBlank(s)) content.put(paragraph(inline(s.trim())));
                }
            }
            items.put(new JSONObject().put("e", "li").put("c", content));
            i = j;
            // One empty line between two items of the same list is allowed.
            if (i + 1 < n && isBlank(lines.get(i))) {
                String after = lines.get(i + 1);
                int afterIndent = indent(after);
                int[] afterItem = isBlank(after) ? null : item(after.substring(afterIndent));
                if (afterItem != null && afterIndent >= base && afterIndent <= base + 1
                        && (afterItem[0] == 1) == ordered) {
                    i++;
                }
            }
        }
        out.put(new JSONObject().put("e", "list").put("o", ordered).put("c", items));
        return Math.max(i, from + 1);
    }

    /** {@code ---|:--:|--:} */
    private static boolean isTableRule(String line) {
        String t = line.trim();
        if (t.indexOf('-') < 0 || t.indexOf('|') < 0) return false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c != '-' && c != '|' && c != ':' && c != ' ') return false;
        }
        return true;
    }

    private static List<String> cells(String line) {
        String t = line.trim();
        if (t.startsWith("|")) t = t.substring(1);
        if (t.endsWith("|") && !t.endsWith("\\|")) t = t.substring(0, t.length() - 1);
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '\\' && i + 1 < t.length() && t.charAt(i + 1) == '|') {
                cell.append('|');
                i++;
            } else if (c == '|') {
                cells.add(cell.toString().trim());
                cell.setLength(0);
            } else {
                cell.append(c);
            }
        }
        cells.add(cell.toString().trim());
        return cells;
    }

    /** A table whose first line is {@code from}. @return the line after it */
    private static int table(List<String> lines, int from, JSONArray out) throws Exception {
        List<String> head = cells(lines.get(from));
        List<String> rule = cells(lines.get(from + 1));
        int columns = Math.min(WIDEST, Math.max(head.size(), rule.size()));
        JSONArray h = new JSONArray();
        for (int c = 0; c < columns; c++) {
            String r = c < rule.size() ? rule.get(c) : "";
            String align = r.startsWith(":") && r.endsWith(":") && r.length() > 1 ? "C" : r.endsWith(":") ? "R" : "L";
            h.put(new JSONObject().put("a", align).put("c", inline(c < head.size() ? head.get(c) : "")));
        }
        JSONArray rows = new JSONArray();
        int i = from + 2;
        for (; i < lines.size(); i++) {
            String line = lines.get(i);
            if (isBlank(line) || line.indexOf('|') < 0) break;
            List<String> cells = cells(line);
            JSONArray row = new JSONArray();
            for (int c = 0; c < columns; c++) {
                row.put(new JSONObject().put("c", inline(c < cells.size() ? cells.get(c) : "")));
            }
            rows.put(row);
        }
        out.put(new JSONObject().put("e", "table").put("h", h).put("c", rows));
        return i;
    }

    // ---- inside a line -----------------------------------------------------------------------

    private static JSONObject paragraph(JSONArray inline) throws Exception {
        return new JSONObject().put("e", "par").put("c", inline);
    }

    private static JSONObject raw(String text) throws Exception {
        return new JSONObject().put("e", "raw").put("t", text);
    }

    private static JSONObject text(String text, int style) throws Exception {
        JSONObject o = new JSONObject().put("e", "text").put("t", text);
        if (style != 0 && !text.isEmpty()) {
            o.put("f", new JSONArray().put(new JSONArray().put(style).put(0).put(text.length())));
        }
        return o;
    }

    private static void append(JSONArray to, JSONArray more) {
        for (int i = 0; i < more.length(); i++) to.put(more.opt(i));
    }

    /** Words with every mark taken out: for a heading, which the app draws in one style. */
    private static String stripped(String words) {
        StringBuilder out = new StringBuilder();
        for (Part part : new Inline(words).parts(0, words.length(), 0)) out.append(part.shown());
        return out.toString();
    }

    /** The parts of one paragraph, as the app reads them. */
    static JSONArray inline(String words) throws Exception {
        return written(new Inline(words).parts(0, words.length(), 0));
    }

    /** One piece of a paragraph. */
    private static final class Part {
        static final int TEXT = 0, LINK = 1, MENTION = 2, HIDDEN = 3, MARK = 4;

        final int kind;
        /** The characters, and the style of each. For a mention: the name. */
        final StringBuilder text = new StringBuilder();
        final List<Integer> styles = new ArrayList<>();
        /** A link: where it leads. A mention: "r/" or "u/". */
        String target;
        /** A mention: written with a / in front. */
        boolean slash;
        /** Something hidden: what is inside. */
        List<Part> inner;
        /** A mark that may begin or end a stretch of bold, italic or struck-through text. */
        char mark;
        int count;
        boolean opens, closes;

        Part(int kind) {
            this.kind = kind;
        }

        Part add(CharSequence chars, int style) {
            text.append(chars);
            for (int i = 0; i < chars.length(); i++) styles.add(style);
            return this;
        }

        void style(int more) {
            for (int i = 0; i < styles.size(); i++) styles.set(i, styles.get(i) | more);
            if (inner != null) for (Part part : inner) part.style(more);
        }

        /** As plain characters. */
        String shown() {
            if (kind == MENTION) return target + text;
            if (kind == HIDDEN) {
                StringBuilder b = new StringBuilder();
                for (Part part : inner) b.append(part.shown());
                return b.toString();
            }
            return text.toString();
        }

        /** The styled stretches: [style, from, length]. Null: there are none. */
        JSONArray formats() {
            JSONArray f = null;
            int n = styles.size();
            int from = 0;
            while (from < n) {
                int style = styles.get(from);
                int to = from + 1;
                while (to < n && styles.get(to) == style) to++;
                if (style != 0) {
                    if (f == null) f = new JSONArray();
                    f.put(new JSONArray().put(style).put(from).put(to - from));
                }
                from = to;
            }
            return f;
        }
    }

    private static JSONArray written(List<Part> parts) throws Exception {
        JSONArray out = new JSONArray();
        Part run = null;
        for (Part part : parts) {
            if (part.kind == Part.TEXT || part.kind == Part.MARK) {
                // A mark that found its partner has no characters left.
                if (part.text.length() == 0) continue;
                if (run == null) run = new Part(Part.TEXT);
                for (int i = 0; i < part.text.length(); i++) {
                    run.text.append(part.text.charAt(i));
                    run.styles.add(part.kind == Part.MARK ? 0 : part.styles.get(i));
                }
                continue;
            }
            if (run != null) out.put(writtenText(run));
            run = null;
            if (part.kind == Part.LINK) {
                JSONObject o = new JSONObject().put("e", "link").put("t", part.text.toString()).put("u", part.target);
                JSONArray f = part.formats();
                if (f != null) o.put("f", f);
                out.put(o);
            } else if (part.kind == Part.MENTION) {
                out.put(new JSONObject().put("e", part.target).put("t", part.text.toString()).put("l", part.slash));
            } else if (part.kind == Part.HIDDEN) {
                // Only text goes inside: the app's reader is known to take that.
                Part all = new Part(Part.TEXT);
                for (Part in : part.inner) {
                    String shown = in.shown();
                    for (int i = 0; i < shown.length(); i++) {
                        all.text.append(shown.charAt(i));
                        all.styles.add(in.kind == Part.TEXT || in.kind == Part.LINK ? in.styles.get(i) : 0);
                    }
                }
                out.put(new JSONObject().put("e", "spoilertext").put("c", new JSONArray().put(writtenText(all))));
            }
        }
        if (run != null) out.put(writtenText(run));
        return out;
    }

    private static JSONObject writtenText(Part run) throws Exception {
        JSONObject o = new JSONObject().put("e", "text").put("t", run.text.toString());
        JSONArray f = run.formats();
        if (f != null) o.put("f", f);
        return o;
    }

    /** Reads the marks inside a paragraph. */
    private static final class Inline {
        /** How deep marks inside marks are followed: links in raised text in hidden text and so on. */
        private static final int NESTED = 6;

        /** Brackets are looked for this far: the words of a link, an address, something raised. */
        private static final int WORDS = 1_000;
        private static final int ADDRESS = 2_100;
        /** A paragraph with more marks than this is somebody's drawing. Its marks are shown as typed. */
        private static final int MARKS = 2_000;

        final String s;
        /** Where the next "!<" is, counted from {@link #hiddenFrom}. -1: there is none from there on. */
        private int hiddenEnd;
        private int hiddenFrom = -1;

        Inline(String s) {
            this.s = s;
        }

        /** The parts of a stretch of the text, with bold, italic and struck-through stretches worked out. */
        List<Part> parts(int from, int to, int depth) {
            List<Part> parts = new ArrayList<>();
            int i = from;
            int plainFrom = from;
            while (i < to) {
                char c = s.charAt(i);
                int next = -1;
                List<Part> made = new ArrayList<>();
                switch (c) {
                    case '\\':
                        if (i + 1 < to && isMark(s.charAt(i + 1))) {
                            made.add(new Part(Part.TEXT).add(s.subSequence(i + 1, i + 2), 0));
                            next = i + 2;
                        }
                        break;
                    case '`':
                        next = code(i, to, made);
                        break;
                    case '*':
                    case '_':
                    case '~':
                        next = mark(i, from, to, made);
                        break;
                    case '^':
                        next = raised(i, to, depth, made);
                        break;
                    case '>':
                        if (i + 1 < to && s.charAt(i + 1) == '!') next = hidden(i, to, depth, made);
                        break;
                    case '!':
                        if (i + 1 < to && s.charAt(i + 1) == '[') next = picture(i, to, made);
                        break;
                    case '[':
                        next = link(i, to, depth, made);
                        break;
                    case 'h':
                    case 'H':
                    case 'w':
                    case 'W':
                        next = address(i, to, made);
                        break;
                    case '/':
                    case 'r':
                    case 'u':
                        next = mention(i, from, to, made);
                        break;
                    default:
                        break;
                }
                if (next > i) {
                    if (i > plainFrom) parts.add(new Part(Part.TEXT).add(s.subSequence(plainFrom, i), 0));
                    parts.addAll(made);
                    i = next;
                    plainFrom = next;
                } else {
                    i++;
                }
            }
            if (to > plainFrom) parts.add(new Part(Part.TEXT).add(s.subSequence(plainFrom, to), 0));
            int marks = 0;
            for (Part part : parts) if (part.kind == Part.MARK) marks++;
            if (marks <= MARKS) emphasis(parts);
            return parts;
        }

        private static boolean isMark(char c) {
            return "\\`*_{}[]()#+-.!~^>|<&:\"'/=$%@,;?".indexOf(c) >= 0;
        }

        /** `code`: nothing inside it is a mark. */
        private int code(int i, int to, List<Part> made) {
            int ticks = 0;
            while (i + ticks < to && s.charAt(i + ticks) == '`') ticks++;
            int at = i + ticks;
            while (at < to) {
                int close = s.indexOf('`', at);
                if (close < 0 || close >= to) return -1;
                int run = 0;
                while (close + run < to && s.charAt(close + run) == '`') run++;
                if (run == ticks) {
                    String inner = s.substring(i + ticks, close);
                    if (inner.length() > 1 && inner.startsWith(" ") && inner.endsWith(" ") && !inner.trim().isEmpty()) {
                        inner = inner.substring(1, inner.length() - 1);
                    }
                    made.add(new Part(Part.TEXT).add(inner, CODE));
                    return close + run;
                }
                at = close + run;
            }
            return -1;
        }

        /** A run of * or _ or ~: it may begin or end a stretch, which is worked out when the line is read. */
        private int mark(int i, int from, int to, List<Part> made) {
            char mark = s.charAt(i);
            int count = 0;
            while (i + count < to && s.charAt(i + count) == mark) count++;
            Part part = new Part(Part.MARK).add(s.subSequence(i, i + count), 0);
            part.mark = mark;
            part.count = count;
            char before = i > from ? s.charAt(i - 1) : ' ';
            char after = i + count < to ? s.charAt(i + count) : ' ';
            part.opens = after > ' ';
            part.closes = before > ' ';
            if (mark == '_') {
                // Not in the middle of a word: snake_case_names stay as they are.
                if (Character.isLetterOrDigit(before)) part.opens = false;
                if (Character.isLetterOrDigit(after)) part.closes = false;
            }
            if (mark == '~' && count != 2) part.opens = part.closes = false;
            made.add(part);
            return i + count;
        }

        /**
         * Pairs the marks of a line: each one that can end a stretch with the nearest one
         * before it that can begin one, and styles what is in between.
         */
        private static void emphasis(List<Part> parts) {
            // The marks that may still begin a stretch, by position, the nearest last.
            List<Integer> open = new ArrayList<>();
            for (int at = 0; at < parts.size(); at++) {
                Part closer = parts.get(at);
                if (closer.kind != Part.MARK) continue;
                while (closer.closes && closer.count > 0) {
                    int found = -1;
                    // Not further back than this many marks: a line of marks alone would take long otherwise.
                    for (int k = open.size() - 1; k >= 0 && k >= open.size() - 64; k--) {
                        Part candidate = parts.get(open.get(k));
                        if (candidate.mark == closer.mark && candidate.count > 0) {
                            found = k;
                            break;
                        }
                    }
                    if (found < 0) break;
                    int openerAt = open.get(found);
                    Part opener = parts.get(openerAt);
                    int use;
                    int style;
                    if (closer.mark == '~') {
                        use = 2;
                        style = STRUCK;
                    } else if (opener.count >= 2 && closer.count >= 2) {
                        use = 2;
                        style = BOLD;
                    } else {
                        use = 1;
                        style = ITALIC;
                    }
                    for (int k = openerAt + 1; k < at; k++) {
                        Part between = parts.get(k);
                        // A mark in between that found no partner is plain text from here on.
                        if (between.kind == Part.MARK) {
                            Part plain = new Part(Part.TEXT).add(between.text, 0);
                            parts.set(k, plain);
                            between = plain;
                        }
                        between.style(style);
                    }
                    // The marks in between can begin nothing any more.
                    while (open.size() > found + 1) open.remove(open.size() - 1);
                    opener.count -= use;
                    opener.text.setLength(opener.count);
                    while (opener.styles.size() > opener.count) opener.styles.remove(opener.styles.size() - 1);
                    closer.count -= use;
                    closer.text.setLength(closer.count);
                    while (closer.styles.size() > closer.count) closer.styles.remove(closer.styles.size() - 1);
                    if (opener.count == 0) open.remove(found);
                }
                if (closer.opens && closer.count > 0) open.add(at);
            }
        }

        /** ^word and ^(some words). */
        private int raised(int i, int to, int depth, List<Part> made) {
            int at = i;
            while (at < to && s.charAt(at) == '^') at++;
            if (at >= to || s.charAt(at) <= ' ') return -1;
            int start;
            int end;
            int next;
            if (s.charAt(at) == '(') {
                int close = paired(at, Math.min(to, at + WORDS), '(', ')');
                if (close < 0) return -1;
                start = at + 1;
                end = close;
                next = close + 1;
            } else {
                start = at;
                end = at;
                while (end < to && s.charAt(end) > ' ' && s.charAt(end) != '^') end++;
                next = end;
            }
            List<Part> inner = depth < NESTED ? parts(start, end, depth + 1)
                    : java.util.Collections.singletonList(new Part(Part.TEXT).add(s.subSequence(start, end), 0));
            for (Part part : inner) {
                if (part.kind == Part.MARK) part = new Part(Part.TEXT).add(part.text, 0);
                part.style(RAISED);
                made.add(part);
            }
            return next;
        }

        /** {@code >!hidden until tapped!<} */
        private int hidden(int i, int to, int depth, List<Part> made) {
            // Looked for once from each place, not once for each ">!".
            if (hiddenFrom < 0 || (hiddenEnd >= 0 && hiddenEnd < i + 2)) {
                hiddenFrom = i + 2;
                hiddenEnd = s.indexOf("!<", i + 2);
            }
            int close = hiddenEnd;
            if (close < 0 || close + 2 > to) return -1;
            int start = i + 2;
            int end = close;
            while (start < end && s.charAt(start) == ' ') start++;
            while (end > start && s.charAt(end - 1) == ' ') end--;
            Part part = new Part(Part.HIDDEN);
            part.inner = depth < NESTED ? parts(start, end, depth + 1) : new ArrayList<Part>();
            if (part.inner.isEmpty()) part.inner.add(new Part(Part.TEXT).add(s.subSequence(start, end), 0));
            made.add(part);
            return close + 2;
        }

        /** The matching closing bracket, with brackets inside counted. @return -1 if there is none */
        private int paired(int open, int to, char opening, char closing) {
            int depth = 0;
            for (int at = open; at < to; at++) {
                char c = s.charAt(at);
                if (c == '\\') {
                    at++;
                } else if (c == opening) {
                    depth++;
                } else if (c == closing && --depth == 0) {
                    return at;
                }
            }
            return -1;
        }

        /** [words](address) */
        private int link(int i, int to, int depth, List<Part> made) {
            int close = paired(i, Math.min(to, i + WORDS), '[', ']');
            if (close < 0 || close + 1 >= to || s.charAt(close + 1) != '(') return -1;
            int end = paired(close + 1, Math.min(to, close + ADDRESS), '(', ')');
            if (end < 0) return -1;
            String target = s.substring(close + 2, end).trim();
            // (address "title")
            int space = target.indexOf(' ');
            if (space > 0) target = target.substring(0, space);
            if (target.startsWith("<") && target.endsWith(">") && target.length() > 2) {
                target = target.substring(1, target.length() - 1);
            }
            String url = url(unescaped(target));
            if (url == null) return -1;

            Part link = new Part(Part.LINK);
            link.target = url;
            if (depth < NESTED) {
                for (Part part : parts(i + 1, close, depth + 1)) {
                    String shown = part.shown();
                    for (int k = 0; k < shown.length(); k++) {
                        link.text.append(shown.charAt(k));
                        link.styles.add(part.kind == Part.TEXT || part.kind == Part.LINK ? part.styles.get(k) : 0);
                    }
                }
            } else {
                link.add(unescaped(s.substring(i + 1, close)), 0);
            }
            if (link.text.toString().trim().isEmpty()) {
                link.text.setLength(0);
                link.styles.clear();
                link.add(url, 0);
            }
            made.add(link);
            return end + 1;
        }

        /** ![gif](giphy|id) and its like: Reddit's own pictures inside a text. */
        private int picture(int i, int to, List<Part> made) {
            int close = paired(i + 1, Math.min(to, i + WORDS), '[', ']');
            if (close < 0 || close + 1 >= to || s.charAt(close + 1) != '(') return -1;
            int end = paired(close + 1, Math.min(to, close + ADDRESS), '(', ')');
            if (end < 0) return -1;
            String what = s.substring(i + 2, close).trim().toLowerCase(Locale.ROOT);
            String target = s.substring(close + 2, end).trim();
            String words = "gif".equals(what) ? "[GIF]" : "[picture]";
            String url = null;
            if (target.startsWith("giphy|")) {
                String[] parts = target.split("\\|");
                if (parts.length >= 2 && isName(parts[1], 40)) url = "https://giphy.com/gifs/" + parts[1];
            } else if (target.startsWith("http://") || target.startsWith("https://")) {
                url = url(target);
            }
            if (url == null) {
                made.add(new Part(Part.TEXT).add(words, 0));
            } else {
                Part link = new Part(Part.LINK).add(words, 0);
                link.target = url;
                made.add(link);
            }
            return end + 1;
        }

        private static boolean isName(String text, int longest) {
            if (text.isEmpty() || text.length() > longest) return false;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) return false;
            }
            return true;
        }

        /** An address written out: https://… or www.… */
        private int address(int i, int to, List<Part> made) {
            if (i > 0 && Character.isLetterOrDigit(s.charAt(i - 1))) return -1;
            boolean www = s.regionMatches(true, i, "www.", 0, 4);
            if (!www && !s.regionMatches(true, i, "http://", 0, 7) && !s.regionMatches(true, i, "https://", 0, 8)) {
                return -1;
            }
            int end = i;
            int round = 0;
            while (end < to) {
                // Longer than any address that is accepted. Without this, a text of nothing but
                // "www." was read to its end once for every "www." in it.
                if (end - i > ADDRESS) return -1;
                char c = s.charAt(end);
                if (c <= ' ' || c == '<' || c == '>' || c == '"' || c == '[' || c == ']' || c == '`') break;
                if (c == '(') round++;
                if (c == ')' && --round < 0) break;
                // The marks of markdown that enclose an address do not belong to it.
                if ((c == '*' || c == '~') && end + 1 < to && s.charAt(end + 1) == c) break;
                end++;
            }
            while (end > i && ".,;:!?'*_~".indexOf(s.charAt(end - 1)) >= 0) end--;
            String shown = s.substring(i, end);
            if (shown.length() < (www ? 7 : 11) || shown.indexOf('.') < 0) return -1;
            String url = url(unescaped(www ? "https://" + shown : shown));
            if (url == null) return -1;
            Part link = new Part(Part.LINK).add(unescaped(shown), 0);
            link.target = url;
            made.add(link);
            return end;
        }

        /** r/name and u/name, with or without a / in front. */
        private int mention(int i, int from, int to, List<Part> made) {
            int at = i;
            boolean slash = s.charAt(at) == '/';
            if (slash) at++;
            if (at + 2 >= to || s.charAt(at + 1) != '/') return -1;
            char kind = s.charAt(at);
            if (kind != 'r' && kind != 'u') return -1;
            if (i > from) {
                char before = s.charAt(i - 1);
                if (Character.isLetterOrDigit(before) || before == '/' || before == '_' || before == '.'
                        || before == ':' || before == '-' || before == '=' || before == '@') {
                    return -1;
                }
            }
            int start = at + 2;
            int end = start;
            while (end < to && end - start < 21) {
                char c = s.charAt(end);
                boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_'
                        || (kind == 'u' && c == '-');
                if (!ok) break;
                end++;
            }
            if (end - start < (kind == 'r' ? 2 : 3)) return -1;
            // r/name/comments/…, or a name longer than names are: not a plain mention.
            if (end < to) {
                char c = s.charAt(end);
                if (Character.isLetterOrDigit(c) || c == '_' || c == '-') return -1;
                if (c == '/' && end + 1 < to && s.charAt(end + 1) > ' ') return -1;
            }
            Part mention = new Part(Part.MENTION);
            mention.text.append(s, start, end);
            mention.target = kind == 'r' ? "r/" : "u/";
            mention.slash = slash;
            made.add(mention);
            return end;
        }

        /** A piece of text with the backslashes in front of marks taken out. */
        private static String unescaped(String t) {
            if (t.indexOf('\\') < 0) return t;
            StringBuilder b = new StringBuilder(t.length());
            for (int k = 0; k < t.length(); k++) {
                char c = t.charAt(k);
                if (c == '\\' && k + 1 < t.length() && isMark(t.charAt(k + 1))) continue;
                b.append(c);
            }
            return b.toString();
        }

        /**
         * An address the app can be handed: one of the web, of mail, or one inside Reddit.
         *
         * @return null for anything else
         */
        private static String url(String target) {
            if (target.isEmpty() || target.length() > 2_000) return null;
            for (int k = 0; k < target.length(); k++) if (target.charAt(k) <= ' ') return null;
            String lower = target.toLowerCase(Locale.ROOT);
            if (lower.startsWith("https://") || lower.startsWith("http://")) return target.length() > 10 ? target : null;
            if (lower.startsWith("mailto:")) return target;
            if (lower.startsWith("www.")) return "https://" + target;
            if (target.startsWith("/r/") || target.startsWith("/u/") || target.startsWith("/user/")
                    || target.startsWith("/comments/") || target.startsWith("/message/") || target.startsWith("/wiki/")) {
                return "https://www.reddit.com" + target;
            }
            if (lower.startsWith("r/") || lower.startsWith("u/")) return "https://www.reddit.com/" + target;
            return null;
        }
    }
}
