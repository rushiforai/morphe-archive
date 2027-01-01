package app.laftel.extension.settings;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.style.LeadingMarginSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.View;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The little Markdown the release notes and the announcement use, as styled text: headings, bullets,
 * bold, code marks and links. Anything else stays as it was written.
 */
final class Markdown {

    interface LinkHandler {
        void open(String url);
    }

    /** The commit a release note line ends with: " ([d1c252f](https://…/commit/…))". */
    private static final Pattern COMMIT = Pattern.compile("\\s*\\(\\[[0-9a-f]{7,40}]\\([^)\\s]*\\)\\)");
    private static final Pattern IMAGE = Pattern.compile("!\\[[^\\[\\]]*]\\([^()]*\\)");
    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*?)\\s*#*$");
    private static final Pattern BULLET = Pattern.compile("^(\\s*)[*+-]\\s+(.*)$");
    /** A bare address ends before Korean text (a particle) and the punctuation of the sentence. */
    private static final Pattern INLINE = Pattern.compile(
            "\\*\\*(.+?)\\*\\*|`([^`]+)`|\\[([^]]+)]\\((https?://[^)\\s]+)\\)|"
                    + "(https?://[A-Za-z0-9\\-._~:/?#@!$&'*+,;=%]*[A-Za-z0-9/#=&_~\\-])");

    private Markdown() {
    }

    /** The text without what is not shown: comments, images, carriage returns, outer blank lines. */
    static String clean(String markdown) {
        String text = markdown.replace("\uFEFF", "").replace("\r\n", "\n").replace('\r', '\n');
        return IMAGE.matcher(withoutComments(text)).replaceAll("")
                .replaceAll("[ \\t]+\n", "\n").replaceAll("\n{3,}", "\n\n").trim();
    }

    /** A comment that has its lines to itself goes with its line break: no gap stays. */
    private static String withoutComments(String text) {
        StringBuilder out = new StringBuilder();
        int done = 0;
        while (true) {
            int start = text.indexOf("<!--", done);
            int end = start < 0 ? -1 : text.indexOf("-->", start + 4);
            if (end < 0) return out.append(text, done, text.length()).toString();
            end += 3;
            int lineStart = start;
            while (lineStart > done && isBlank(text.charAt(lineStart - 1))) lineStart--;
            int lineEnd = end;
            while (lineEnd < text.length() && isBlank(text.charAt(lineEnd))) lineEnd++;
            boolean ownLines = (lineStart == 0 || text.charAt(lineStart - 1) == '\n')
                    && lineEnd < text.length() && text.charAt(lineEnd) == '\n';
            out.append(text, done, ownLines ? lineStart : start);
            done = ownLines ? lineEnd + 1 : end;
        }
    }

    private static boolean isBlank(char c) {
        return c == ' ' || c == '\t';
    }

    /** The text of the heading in the first line, or null. */
    static String title(String clean) {
        Matcher heading = HEADING.matcher(firstLine(clean));
        return heading.matches() ? render(heading.group(2), 1f, null).toString().trim() : null;
    }

    static String withoutFirstLine(String clean) {
        return clean.substring(firstLine(clean).length()).trim();
    }

    private static String firstLine(String text) {
        int end = text.indexOf('\n');
        return end < 0 ? text : text.substring(0, end);
    }

    static CharSequence render(String clean, float density, LinkHandler links) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        boolean blank = false;
        boolean code = false;
        for (String raw : COMMIT.matcher(clean).replaceAll("").split("\n")) {
            String line = raw.trim();
            if (line.isEmpty()) {
                blank = out.length() > 0;
                continue;
            }
            if (line.startsWith("```")) {
                code = !code;
                continue;
            }
            if (code) {
                if (out.length() > 0) out.append(blank ? "\n\n" : "\n");
                out.append(raw);
                blank = false;
                continue;
            }
            Matcher heading = HEADING.matcher(line);
            Matcher bullet = BULLET.matcher(raw);
            boolean isHeading = heading.matches();
            boolean isBullet = !isHeading && bullet.matches();
            if (out.length() > 0) out.append(blank || isHeading ? "\n\n" : "\n");
            blank = false;
            int start = out.length();
            if (isHeading) {
                inline(out, heading.group(2), links);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (heading.group(1).length() <= 2) {
                    out.setSpan(new RelativeSizeSpan(1.15f), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            } else if (isBullet) {
                int level = Math.min(3, bullet.group(1).replace("\t", "  ").length() / 2);
                out.append("•  ");
                inline(out, bullet.group(2), links);
                int indent = Math.round(14 * level * density);
                out.setSpan(new LeadingMarginSpan.Standard(indent, indent + Math.round(12 * density)),
                        start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                inline(out, line, links);
            }
        }
        return out;
    }

    private static void inline(SpannableStringBuilder out, String text, LinkHandler links) {
        Matcher matcher = INLINE.matcher(text);
        int done = 0;
        while (matcher.find()) {
            out.append(text, done, matcher.start());
            done = matcher.end();
            int start = out.length();
            if (matcher.group(1) != null) {
                inline(out, matcher.group(1), links);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else if (matcher.group(2) != null) {
                out.append(matcher.group(2));
            } else {
                String url = matcher.group(4) != null ? matcher.group(4) : matcher.group(5);
                if (matcher.group(3) != null) inline(out, matcher.group(3), null);
                else out.append(url);
                if (links != null) {
                    out.setSpan(new ClickableSpan() {
                        @Override
                        public void onClick(View widget) {
                            links.open(url);
                        }
                    }, start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
        }
        out.append(text, done, text.length());
    }
}
