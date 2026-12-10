package app.morphe.extension.syncforreddit.help;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A help page, read out of one of the repository's own Markdown files in {@code docs/help/}.
 *
 * <p><b>The file is the only copy.</b> The build carries it into the bundle and the patch writes
 * it into the app, so what is shown in Sync is the file as it stood when the bundle was built and
 * cannot drift from what GitHub shows.
 *
 * <p><b>It is read as structure, not drawn as Markdown.</b> Only what a help page needs is
 * understood — headings, paragraphs, numbered steps, bullets, fenced code, GitHub's alerts, and
 * bold, code, and links inside a line — and each becomes a block the window draws natively. Two
 * things are added in HTML comments, which GitHub does not show, so the file reads as an ordinary
 * page there:
 *
 * <ul>
 *   <li>{@code <!-- choose: A question -->} up to {@code <!-- end -->} turns each heading inside
 *       it into an option the reader picks between, with only the picked one's steps shown.</li>
 *   <li>A heading ending in {@code (untested)} is an option that carries a badge saying so.</li>
 * </ul>
 *
 * <p>Nothing here touches Android, so every file in {@code docs/help/} is read by an offline test.
 */
public final class HelpDocument {
    /** One thing on the page. */
    public interface Block {}

    public static final class Heading implements Block {
        public final int level;
        public final String text;

        Heading(int level, String text) {
            this.level = level;
            this.text = text;
        }
    }

    public static final class Paragraph implements Block {
        public final String text;

        Paragraph(String text) {
            this.text = text;
        }
    }

    /** A list. Each item is blocks of its own, since a step may hold code or bullets. */
    public static final class ListBlock implements Block {
        public final boolean numbered;
        public final List<List<Block>> items;

        ListBlock(boolean numbered, List<List<Block>> items) {
            this.numbered = numbered;
            this.items = items;
        }
    }

    public static final class Code implements Block {
        public final String text;

        Code(String text) {
            this.text = text;
        }
    }

    /** GitHub's alerts: NOTE, TIP, IMPORTANT, WARNING, and CAUTION. A plain quote is a NOTE. */
    public static final class Callout implements Block {
        public final String kind;
        public final List<Block> blocks;

        Callout(String kind, List<Block> blocks) {
            this.kind = kind;
            this.blocks = blocks;
        }
    }

    public static final class Option {
        public final String title;
        public final boolean untested;
        public final List<Block> blocks;

        Option(String title, boolean untested, List<Block> blocks) {
            this.title = title;
            this.untested = untested;
            this.blocks = blocks;
        }
    }

    public static final class Choice implements Block {
        public final String question;
        public final List<Option> options;

        Choice(String question, List<Option> options) {
            this.question = question;
            this.options = options;
        }
    }

    /** One run of a line: words, and how they are set. */
    public static final class Run {
        public final String text;
        public final boolean bold;
        public final boolean code;
        /** Where it leads, or null where it is not a link. */
        public final String link;

        Run(String text, boolean bold, boolean code, String link) {
            this.text = text;
            this.bold = bold;
            this.code = code;
            this.link = link;
        }
    }

    public final String title;
    public final List<Block> blocks;

    private HelpDocument(String title, List<Block> blocks) {
        this.title = title;
        this.blocks = blocks;
    }

    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*?)\\s*#*\\s*$");
    private static final Pattern NUMBERED = Pattern.compile("^(\\d+)\\.\\s+(.*)$");
    private static final Pattern BULLET = Pattern.compile("^[-*]\\s+(.*)$");
    private static final Pattern CHOOSE = Pattern.compile("^<!--\\s*choose:\\s*(.*?)\\s*-->$");
    private static final Pattern END = Pattern.compile("^<!--\\s*end\\s*-->$");
    private static final Pattern ALERT = Pattern.compile("^\\[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)]$");
    private static final Pattern UNTESTED = Pattern.compile("^(.*?)\\s*\\(untested\\)$",
            Pattern.CASE_INSENSITIVE);

    public static HelpDocument parse(String markdown) {
        List<String> lines = new ArrayList<>();
        Collections.addAll(lines, markdown.replace("\r\n", "\n").split("\n", -1));
        List<Block> blocks = blocks(lines);

        String title = "";
        if (!blocks.isEmpty() && blocks.get(0) instanceof Heading
                && ((Heading) blocks.get(0)).level == 1) {
            title = ((Heading) blocks.remove(0)).text;
        }
        return new HelpDocument(title, blocks);
    }

    private static List<Block> blocks(List<String> lines) {
        List<Block> out = new ArrayList<>();
        int at = 0;
        while (at < lines.size()) {
            String line = lines.get(at);
            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                at++;
                continue;
            }

            Matcher choose = CHOOSE.matcher(trimmed);
            if (choose.matches()) {
                int end = at + 1;
                while (end < lines.size() && !END.matcher(lines.get(end).trim()).matches()) {
                    end++;
                }
                out.add(choice(choose.group(1), lines.subList(at + 1, end)));
                at = end + 1;
                continue;
            }

            if (trimmed.startsWith("<!--")) {
                // Any other comment is for whoever reads the file, not for the page.
                while (at < lines.size() && !lines.get(at).contains("-->")) {
                    at++;
                }
                at++;
                continue;
            }

            if (trimmed.startsWith("```")) {
                StringBuilder code = new StringBuilder();
                at++;
                while (at < lines.size() && !lines.get(at).trim().startsWith("```")) {
                    if (code.length() > 0) {
                        code.append('\n');
                    }
                    code.append(lines.get(at));
                    at++;
                }
                out.add(new Code(dedentAll(code.toString())));
                at++;
                continue;
            }

            Matcher heading = HEADING.matcher(trimmed);
            if (heading.matches()) {
                out.add(new Heading(heading.group(1).length(), heading.group(2)));
                at++;
                continue;
            }

            if (trimmed.startsWith(">")) {
                List<String> inner = new ArrayList<>();
                while (at < lines.size() && lines.get(at).trim().startsWith(">")) {
                    String quoted = lines.get(at).trim().substring(1);
                    inner.add(quoted.startsWith(" ") ? quoted.substring(1) : quoted);
                    at++;
                }
                String kind = "NOTE";
                if (!inner.isEmpty()) {
                    Matcher alert = ALERT.matcher(inner.get(0).trim());
                    if (alert.matches()) {
                        kind = alert.group(1);
                        inner.remove(0);
                    }
                }
                out.add(new Callout(kind, blocks(inner)));
                continue;
            }

            boolean numbered = NUMBERED.matcher(trimmed).matches();
            if (numbered || BULLET.matcher(trimmed).matches()) {
                List<List<Block>> items = new ArrayList<>();
                int indent = indentOf(line);
                while (at < lines.size()) {
                    String here = lines.get(at);
                    if (here.trim().isEmpty()) {
                        // A blank line between two items is still one list.
                        int ahead = at + 1;
                        while (ahead < lines.size() && lines.get(ahead).trim().isEmpty()) {
                            ahead++;
                        }
                        if (ahead < lines.size() && indentOf(lines.get(ahead)) == indent
                                && (numbered ? NUMBERED : BULLET)
                                        .matcher(lines.get(ahead).trim()).matches()) {
                            at = ahead;
                            continue;
                        }
                        break;
                    }
                    String item = here.trim();
                    Matcher starts = numbered ? NUMBERED.matcher(item) : BULLET.matcher(item);
                    if (item.isEmpty() || indentOf(here) != indent || !starts.matches()) {
                        break;
                    }
                    String first = numbered ? starts.group(2) : starts.group(1);
                    int width = here.indexOf(first);
                    List<String> body = new ArrayList<>();
                    body.add(first);
                    at++;
                    while (at < lines.size()) {
                        String next = lines.get(at);
                        if (next.trim().isEmpty()) {
                            // A blank line ends the item unless what follows is still indented.
                            int ahead = at + 1;
                            if (ahead < lines.size() && indentOf(lines.get(ahead)) >= width
                                    && !lines.get(ahead).trim().isEmpty()) {
                                body.add("");
                                at++;
                                continue;
                            }
                            break;
                        }
                        if (indentOf(next) < width) {
                            break;
                        }
                        body.add(next.substring(Math.min(width, next.length())));
                        at++;
                    }
                    items.add(blocks(body));
                }
                out.add(new ListBlock(numbered, items));
                continue;
            }

            StringBuilder paragraph = new StringBuilder(trimmed);
            at++;
            while (at < lines.size()) {
                String next = lines.get(at).trim();
                if (next.isEmpty() || next.startsWith("#") || next.startsWith(">")
                        || next.startsWith("```") || next.startsWith("<!--")
                        || NUMBERED.matcher(next).matches() || BULLET.matcher(next).matches()) {
                    break;
                }
                paragraph.append(' ').append(next);
                at++;
            }
            out.add(new Paragraph(paragraph.toString()));
        }
        return out;
    }

    /** The options are the headings inside the block, all at the level of the first of them. */
    private static Choice choice(String question, List<String> lines) {
        List<Option> options = new ArrayList<>();
        int level = 0;
        String title = null;
        List<String> body = new ArrayList<>();
        boolean inCode = false;
        for (String line : lines) {
            if (line.trim().startsWith("```")) {
                inCode = !inCode;
            }
            Matcher heading = inCode ? null : HEADING.matcher(line.trim());
            if (heading != null && heading.matches()
                    && (level == 0 || heading.group(1).length() == level)) {
                if (title != null) {
                    options.add(option(title, body));
                }
                level = heading.group(1).length();
                title = heading.group(2);
                body = new ArrayList<>();
                continue;
            }
            if (title != null) {
                body.add(line);
            }
        }
        if (title != null) {
            options.add(option(title, body));
        }
        return new Choice(question, options);
    }

    private static Option option(String heading, List<String> body) {
        Matcher untested = UNTESTED.matcher(heading);
        boolean isUntested = untested.matches();
        return new Option(isUntested ? untested.group(1) : heading, isUntested,
                blocks(new ArrayList<>(body)));
    }

    private static int indentOf(String line) {
        int count = 0;
        while (count < line.length() && line.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

    /** Takes off whatever indent every line of a code block shares. */
    private static String dedentAll(String code) {
        String[] lines = code.split("\n", -1);
        int least = Integer.MAX_VALUE;
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                least = Math.min(least, indentOf(line));
            }
        }
        if (least == Integer.MAX_VALUE || least == 0) {
            return code;
        }
        StringBuilder out = new StringBuilder();
        for (int at = 0; at < lines.length; at++) {
            if (at > 0) {
                out.append('\n');
            }
            out.append(lines[at].length() >= least ? lines[at].substring(least) : "");
        }
        return out.toString();
    }

    private static final Pattern INLINE = Pattern.compile(
            "\\*\\*(.+?)\\*\\*|`([^`]+)`|\\[([^\\]]+)]\\(([^)\\s]+)\\)");

    /** @return A line split into runs: plain, bold, code, and links. */
    public static List<Run> inline(String text) {
        List<Run> runs = new ArrayList<>();
        Matcher matcher = INLINE.matcher(text);
        int at = 0;
        while (matcher.find()) {
            if (matcher.start() > at) {
                runs.add(new Run(text.substring(at, matcher.start()), false, false, null));
            }
            if (matcher.group(1) != null) {
                // Bold may hold a code span, as `**Settings → Backup**` does not but might.
                for (Run inner : inline(matcher.group(1))) {
                    runs.add(new Run(inner.text, true, inner.code, inner.link));
                }
            } else if (matcher.group(2) != null) {
                runs.add(new Run(matcher.group(2), false, true, null));
            } else {
                runs.add(new Run(matcher.group(3), false, false, matcher.group(4)));
            }
            at = matcher.end();
        }
        if (at < text.length()) {
            runs.add(new Run(text.substring(at), false, false, null));
        }
        return runs;
    }
}
