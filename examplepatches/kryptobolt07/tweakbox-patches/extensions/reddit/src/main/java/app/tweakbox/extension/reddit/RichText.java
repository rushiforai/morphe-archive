package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reddit-flavoured markdown, as archived bodies keep it, to the rich-text document Reddit's app draws post and comment
 * bodies from ({@code content.richtext}): paragraphs, headings, quotes, lists, code, tables and rules; bold, italic,
 * strikethrough, superscript, inline code, spoilers, links and r/ and u/ mentions.
 */
final class RichText {
    private RichText() {}

    private static final int BOLD = 1, ITALIC = 2, STRIKE = 8, SUPER = 32, CODE = 64;
    private static final Pattern HR = Pattern.compile("^\\s{0,3}([-*_])(\\s*\\1){2,}\\s*$");
    private static final Pattern HEADING = Pattern.compile("^\\s{0,3}(#{1,6})\\s*(.*?)\\s*#*\\s*$");
    private static final Pattern BULLET = Pattern.compile("^(\\s{0,3})([-*+])\\s+(.*)$");
    private static final Pattern NUMBER = Pattern.compile("^(\\s{0,3})(\\d{1,9})[.)]\\s+(.*)$");
    private static final Pattern QUOTE = Pattern.compile("^\\s{0,3}(?:>|&gt;)\\s?(.*)$");
    private static final Pattern FENCE = Pattern.compile("^\\s{0,3}(```|~~~).*$");
    private static final Pattern TABLE_RULE = Pattern.compile("^\\s*\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)*\\|?\\s*$");
    private static final Pattern MENTION = Pattern.compile("(?<![\\w/])/?([ru])/([A-Za-z0-9_-]{2,21})");
    private static final Pattern BARE_LINK = Pattern.compile("https?://[^\\s<>\\]\\)\"]+[^\\s<>\\]\\)\".,;:!?']");

    /** The document as the JSON string Reddit sends. */
    static String document(String markdown) {
        return document(markdown, null);
    }

    /**
     * As {@link #document(String)}, turning images and gifs the body embeds (listed in the record's
     * {@code media_metadata}) into Reddit's own media blocks.
     */
    static String document(String markdown, JSONObject mediaMetadata) {
        MEDIA.set(mediaMetadata);
        try {
            JSONArray blocks = blocks(lines(decode(markdown == null ? "" : markdown)));
            return new JSONObject().put("document", blocks).toString();
        } catch (JSONException impossible) {
            return "{\"document\":[]}";
        } finally {
            MEDIA.remove();
        }
    }

    private static final ThreadLocal<JSONObject> MEDIA = new ThreadLocal<>();
    private static final Pattern MEDIA_LINE = Pattern.compile(
            "^!\\[[^\\]]*]\\(([^)\\s]+)(?:\\s+\"[^\"]*\")?\\)$|^(https://(?:preview|i)\\.redd\\.it/\\S+)$");

    /** A line that is only an embedded image or gif, as Reddit's media block; null otherwise. */
    private static JSONObject media(String line) throws JSONException {
        JSONObject metadata = MEDIA.get();
        if (metadata == null) return null;
        Matcher m = MEDIA_LINE.matcher(line.trim());
        if (!m.matches()) return null;
        JSONObject element = ArchiveMedia.mediaElement(m.group(1) != null ? m.group(1) : m.group(2), metadata);
        if (element == null) return null;
        // Reddit sends giphy and emote media inside a paragraph, and uploaded images as blocks of their own.
        String id = element.optString("id");
        return id.startsWith("giphy|") || id.startsWith("emote|")
                ? new JSONObject().put("e", "par").put("c", new JSONArray().put(element)) : element;
    }

    private static String decode(String text) {
        return text.replace("\r\n", "\n").replace("&#x200B;", "").replace("&nbsp;", " ")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&amp;", "&");
    }

    private static List<String> lines(String text) {
        List<String> lines = new ArrayList<>();
        for (String line : text.split("\n", -1)) lines.add(line.replace("\t", "    "));
        return lines;
    }

    // ---- Blocks -----------------------------------------------------------------------------------------------------

    private static JSONArray blocks(List<String> lines) throws JSONException {
        JSONArray out = new JSONArray();
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                i++;
                continue;
            }
            Matcher m;
            JSONObject media = media(line);
            if (media != null) {
                out.put(media);
                i++;
            } else if (FENCE.matcher(line).matches()) {
                String fence = line.trim().substring(0, 3);
                List<String> code = new ArrayList<>();
                i++;
                while (i < lines.size() && !lines.get(i).trim().startsWith(fence)) code.add(lines.get(i++));
                i++;
                out.put(code(code));
            } else if (line.startsWith("    ")) {
                List<String> code = new ArrayList<>();
                while (i < lines.size() && (lines.get(i).startsWith("    ") || lines.get(i).trim().isEmpty())) {
                    code.add(lines.get(i).length() >= 4 ? lines.get(i).substring(4) : "");
                    i++;
                }
                while (!code.isEmpty() && code.get(code.size() - 1).trim().isEmpty()) code.remove(code.size() - 1);
                out.put(code(code));
            } else if (HR.matcher(line).matches()) {
                out.put(new JSONObject().put("e", "hr"));
                i++;
            } else if ((m = HEADING.matcher(line)).matches() && line.trim().startsWith("#")) {
                out.put(new JSONObject().put("e", "h").put("l", m.group(1).length()).put("c", raw(inline(m.group(2)))));
                i++;
            } else if (QUOTE.matcher(line).matches()) {
                List<String> quoted = new ArrayList<>();
                while (i < lines.size() && !lines.get(i).trim().isEmpty()
                        && (m = QUOTE.matcher(lines.get(i))).matches()) {
                    quoted.add(m.group(1));
                    i++;
                }
                out.put(new JSONObject().put("e", "blockquote").put("c", blocks(quoted)));
            } else if (BULLET.matcher(line).matches() || NUMBER.matcher(line).matches()) {
                i = list(lines, i, out);
            } else if (i + 1 < lines.size() && line.contains("|") && TABLE_RULE.matcher(lines.get(i + 1)).matches()) {
                i = table(lines, i, out);
            } else {
                List<String> paragraph = new ArrayList<>();
                while (i < lines.size() && !lines.get(i).trim().isEmpty() && (paragraph.isEmpty()
                        || !startsBlock(lines.get(i)))) {
                    paragraph.add(lines.get(i++));
                }
                out.put(new JSONObject().put("e", "par").put("c", paragraph(paragraph)));
            }
        }
        return out;
    }

    private static boolean startsBlock(String line) {
        return HR.matcher(line).matches() || line.trim().startsWith("#") || QUOTE.matcher(line).matches()
                || BULLET.matcher(line).matches() || NUMBER.matcher(line).matches() || FENCE.matcher(line).matches();
    }

    private static JSONObject code(List<String> lines) throws JSONException {
        JSONArray raw = new JSONArray();
        for (String line : lines) raw.put(new JSONObject().put("e", "raw").put("t", line));
        return new JSONObject().put("e", "code").put("c", raw);
    }

    /** Joins a paragraph's lines: a line ending in two spaces breaks, others run on with a space. */
    private static JSONArray paragraph(List<String> lines) throws JSONException {
        JSONArray out = new JSONArray();
        StringBuilder run = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            boolean hardBreak = line.endsWith("  ") && i < lines.size() - 1;
            if (run.length() > 0) run.append(' ');
            run.append(line.trim());
            if (hardBreak) {
                append(out, inline(run.toString()));
                out.put(new JSONObject().put("e", "br"));
                run.setLength(0);
            }
        }
        if (run.length() > 0) append(out, inline(run.toString()));
        return out;
    }

    private static int list(List<String> lines, int i, JSONArray out) throws JSONException {
        boolean ordered = NUMBER.matcher(lines.get(i)).matches();
        JSONArray items = new JSONArray();
        while (i < lines.size()) {
            Matcher m = (ordered ? NUMBER : BULLET).matcher(lines.get(i));
            if (!m.matches()) break;
            int indent = m.group(1).length();
            List<String> body = new ArrayList<>();
            body.add(m.group(3));
            i++;
            while (i < lines.size()) {
                String next = lines.get(i);
                if (next.trim().isEmpty()) {
                    if (i + 1 < lines.size() && lines.get(i + 1).startsWith(repeat(' ', indent + 2))) {
                        body.add("");
                        i++;
                        continue;
                    }
                    break;
                }
                Matcher sibling = (ordered ? NUMBER : BULLET).matcher(next);
                if (sibling.matches() && sibling.group(1).length() <= indent) break;
                if (!next.startsWith(" ") && startsBlock(next)) break;
                body.add(stripIndent(next, indent + 2));
                i++;
            }
            items.put(new JSONObject().put("e", "li").put("c", blocks(body)));
            if (i < lines.size() && lines.get(i).trim().isEmpty()) {
                int ahead = i;
                while (ahead < lines.size() && lines.get(ahead).trim().isEmpty()) ahead++;
                if (ahead < lines.size() && (ordered ? NUMBER : BULLET).matcher(lines.get(ahead)).matches()) {
                    i = ahead;
                }
            }
        }
        out.put(new JSONObject().put("e", "list").put("o", ordered).put("c", items));
        return i;
    }

    private static int table(List<String> lines, int i, JSONArray out) throws JSONException {
        List<String> header = cells(lines.get(i));
        List<String> rule = cells(lines.get(i + 1));
        JSONArray head = new JSONArray();
        List<String> aligns = new ArrayList<>();
        for (int c = 0; c < header.size(); c++) {
            String spec = c < rule.size() ? rule.get(c).trim() : "";
            String align = spec.startsWith(":") && spec.endsWith(":") ? "C" : spec.endsWith(":") ? "R" : "L";
            aligns.add(align);
            head.put(new JSONObject().put("a", align).put("c", inline(header.get(c).trim())));
        }
        JSONArray rows = new JSONArray();
        i += 2;
        while (i < lines.size() && lines.get(i).contains("|") && !lines.get(i).trim().isEmpty()) {
            List<String> row = cells(lines.get(i++));
            JSONArray cells = new JSONArray();
            for (int c = 0; c < header.size(); c++) {
                cells.put(new JSONObject().put("a", aligns.get(c))
                        .put("c", inline(c < row.size() ? row.get(c).trim() : "")));
            }
            rows.put(cells);
        }
        out.put(new JSONObject().put("e", "table").put("h", head).put("c", rows));
        return i;
    }

    private static List<String> cells(String line) {
        String trimmed = line.trim();
        if (trimmed.startsWith("|")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("|") && !trimmed.endsWith("\\|")) trimmed = trimmed.substring(0, trimmed.length() - 1);
        List<String> cells = new ArrayList<>();
        for (String cell : trimmed.split("(?<!\\\\)\\|", -1)) cells.add(cell.replace("\\|", "|"));
        return cells;
    }

    private static String stripIndent(String line, int indent) {
        int n = 0;
        while (n < indent && n < line.length() && line.charAt(n) == ' ') n++;
        return line.substring(n);
    }

    private static String repeat(char c, int count) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < count; i++) b.append(c);
        return b.toString();
    }

    // ---- Inline -----------------------------------------------------------------------------------------------------

    /** One formatted stretch of text, or a link, mention or spoiler element. */
    private static final class Run {
        final String text;
        final int format;
        final JSONObject element;

        Run(String text, int format) {
            this.text = text;
            this.format = format;
            this.element = null;
        }

        Run(JSONObject element) {
            this.text = null;
            this.format = 0;
            this.element = element;
        }
    }

    static JSONArray inline(String text) throws JSONException {
        List<Run> runs = new ArrayList<>();
        parse(text, 0, runs);
        return elements(runs);
    }

    /** Text runs merged into Reddit's {@code text} elements, with {@code f: [[format, start, length]]} ranges. */
    private static JSONArray elements(List<Run> runs) throws JSONException {
        JSONArray out = new JSONArray();
        StringBuilder text = new StringBuilder();
        JSONArray formats = new JSONArray();
        for (Run run : runs) {
            if (run.element != null) {
                flush(out, text, formats);
                out.put(run.element);
                continue;
            }
            if (run.text.isEmpty()) continue;
            int start = text.codePointCount(0, text.length());
            text.append(run.text);
            if (run.format != 0) {
                int length = run.text.codePointCount(0, run.text.length());
                JSONArray last = formats.length() == 0 ? null : formats.getJSONArray(formats.length() - 1);
                if (last != null && last.getInt(0) == run.format && last.getInt(1) + last.getInt(2) == start) {
                    last.put(2, last.getInt(2) + length);
                } else {
                    formats.put(new JSONArray().put(run.format).put(start).put(length));
                }
            }
        }
        flush(out, text, formats);
        return out;
    }

    private static void flush(JSONArray out, StringBuilder text, JSONArray formats) throws JSONException {
        if (text.length() == 0) return;
        JSONObject element = new JSONObject().put("e", "text").put("t", text.toString());
        if (formats.length() > 0) element.put("f", new JSONArray(formats.toString()));
        out.put(element);
        text.setLength(0);
        while (formats.length() > 0) formats.remove(0);
    }

    private static void append(JSONArray out, JSONArray more) throws JSONException {
        for (int i = 0; i < more.length(); i++) out.put(more.get(i));
    }

    private static void parse(String s, int format, List<Run> runs) throws JSONException {
        StringBuilder plain = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length() && "\\`*_{}[]()#+-.!~^>|".indexOf(s.charAt(i + 1)) >= 0) {
                plain.append(s.charAt(i + 1));
                i += 2;
                continue;
            }
            int end;
            if (c == '`' && (end = s.indexOf('`', i + 1)) > i + 1) {
                text(plain, format, runs);
                runs.add(new Run(s.substring(i + 1, end), format | CODE));
                i = end + 1;
                continue;
            }
            if (s.startsWith(">!", i) && (end = s.indexOf("!<", i + 2)) > i + 2) {
                text(plain, format, runs);
                List<Run> inner = new ArrayList<>();
                parse(s.substring(i + 2, end), format, inner);
                runs.add(new Run(new JSONObject().put("e", "spoilertext").put("c", elements(inner))));
                i = end + 2;
                continue;
            }
            String delimiter = s.startsWith("**", i) ? "**" : s.startsWith("__", i) ? "__"
                    : s.startsWith("~~", i) ? "~~" : c == '*' ? "*" : c == '_' ? "_" : null;
            if (delimiter != null && opens(s, i, delimiter)
                    && (end = closing(s, i + delimiter.length(), delimiter)) > 0) {
                text(plain, format, runs);
                int flag = "~~".equals(delimiter) ? STRIKE : delimiter.length() == 2 ? BOLD : ITALIC;
                parse(s.substring(i + delimiter.length(), end), format | flag, runs);
                i = end + delimiter.length();
                continue;
            }
            if (c == '^' && i + 1 < s.length() && !Character.isWhitespace(s.charAt(i + 1))) {
                text(plain, format, runs);
                if (s.charAt(i + 1) == '(' && (end = s.indexOf(')', i + 2)) > 0) {
                    parse(s.substring(i + 2, end), format | SUPER, runs);
                    i = end + 1;
                } else {
                    end = i + 1;
                    while (end < s.length() && !Character.isWhitespace(s.charAt(end))) end++;
                    parse(s.substring(i + 1, end), format | SUPER, runs);
                    i = end;
                }
                continue;
            }
            if (c == '[' && (end = link(s, i)) > 0) {
                int close = matching(s, i, '[', ']');
                String label = s.substring(i + 1, close);
                String url = s.substring(close + 2, end).trim();
                int space = url.indexOf(' ');
                if (space > 0) url = url.substring(0, space);
                if (url.startsWith("<") && url.endsWith(">")) url = url.substring(1, url.length() - 1);
                text(plain, format, runs);
                List<Run> inner = new ArrayList<>();
                parse(label, 0, inner);
                StringBuilder labelText = new StringBuilder();
                for (Run run : inner) if (run.text != null) labelText.append(run.text);
                JSONObject element = new JSONObject().put("e", "link").put("t", labelText.toString())
                        .put("u", absolute(url));
                JSONArray inside = elements(inner);
                JSONObject first = inside.length() == 1 ? inside.optJSONObject(0) : null;
                if (first != null && first.has("f")) element.put("f", first.get("f"));
                if (format != 0 && !element.has("f")) {
                    element.put("f", new JSONArray().put(new JSONArray().put(format).put(0)
                            .put(labelText.codePointCount(0, labelText.length()))));
                }
                runs.add(new Run(element));
                i = end + 1;
                continue;
            }
            if ((c == 'h') && (s.startsWith("http://", i) || s.startsWith("https://", i))
                    && (i == 0 || !Character.isLetterOrDigit(s.charAt(i - 1)))) {
                Matcher m = BARE_LINK.matcher(s);
                if (m.find(i) && m.start() == i) {
                    text(plain, format, runs);
                    runs.add(new Run(new JSONObject().put("e", "link").put("t", m.group()).put("u", m.group())));
                    i = m.end();
                    continue;
                }
            }
            if ((c == 'r' || c == 'u' || c == '/') && (i == 0 || !Character.isLetterOrDigit(s.charAt(i - 1))
                    && s.charAt(i - 1) != '/')) {
                Matcher m = MENTION.matcher(s);
                if (m.find(i) && m.start() == i) {
                    text(plain, format, runs);
                    runs.add(new Run(new JSONObject().put("e", m.group(1) + "/").put("t", m.group(2))
                            .put("l", m.group().startsWith("/"))));
                    i = m.end();
                    continue;
                }
            }
            plain.append(c);
            i++;
        }
        text(plain, format, runs);
    }

    private static void text(StringBuilder plain, int format, List<Run> runs) {
        if (plain.length() == 0) return;
        runs.add(new Run(plain.toString(), format));
        plain.setLength(0);
    }

    /** A delimiter opens when followed by text; an underscore only at the start of a word. */
    private static boolean opens(String s, int i, String delimiter) {
        int after = i + delimiter.length();
        if (after >= s.length() || Character.isWhitespace(s.charAt(after))) return false;
        return delimiter.charAt(0) != '_' || i == 0 || !Character.isLetterOrDigit(s.charAt(i - 1));
    }

    private static int closing(String s, int from, String delimiter) {
        int at = from;
        while ((at = s.indexOf(delimiter, at)) > from) {
            boolean afterText = !Character.isWhitespace(s.charAt(at - 1));
            boolean wordEnd = delimiter.charAt(0) != '_' || at + delimiter.length() >= s.length()
                    || !Character.isLetterOrDigit(s.charAt(at + delimiter.length()));
            boolean notLonger = delimiter.length() == 2 || at + 1 >= s.length() || s.charAt(at + 1) != delimiter.charAt(0)
                    || (at + 2 < s.length() && s.charAt(at + 2) == delimiter.charAt(0));
            if (afterText && wordEnd && notLonger) return at;
            at += delimiter.length();
        }
        return -1;
    }

    private static int matching(String s, int open, char left, char right) {
        int depth = 0;
        for (int i = open; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') {
                i++;
            } else if (c == left) {
                depth++;
            } else if (c == right && --depth == 0) {
                return i;
            }
        }
        return -1;
    }

    /** The index of the {@code )} ending {@code [label](url)} at {@code open}, or -1. */
    private static int link(String s, int open) {
        int close = matching(s, open, '[', ']');
        if (close < 0 || close + 1 >= s.length() || s.charAt(close + 1) != '(') return -1;
        return matching(s, close + 1, '(', ')');
    }

    private static String absolute(String url) {
        if (url.startsWith("/")) return "https://www.reddit.com" + url;
        if (url.matches("(?i)[a-z][a-z0-9+.-]*:.*")) return url;
        return "https://" + url;
    }

    /** Reddit sends heading text as unformatted {@code raw} nodes; links and mentions stay as they are. */
    private static JSONArray raw(JSONArray nodes) throws JSONException {
        for (int i = 0; i < nodes.length(); i++) {
            JSONObject node = nodes.getJSONObject(i);
            if ("text".equals(node.optString("e"))) {
                node.put("e", "raw");
                node.remove("f");
            }
        }
        return nodes;
    }
}
