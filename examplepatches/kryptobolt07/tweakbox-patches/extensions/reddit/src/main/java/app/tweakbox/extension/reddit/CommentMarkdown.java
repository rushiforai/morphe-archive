package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pure-Java markdown parser and formatting helpers for detailed profile comment cards.
 * Produces full untruncated plain display text with span ranges so both Android views and JVM tests share one path.
 */
final class CommentMarkdown {
    enum Kind {
        BOLD,
        ITALIC,
        BOLD_ITALIC,
        STRIKE,
        SPOILER,
        CODE,
        CODE_BLOCK,
        QUOTE,
        LINK,
        HEADING
    }

    static final class Span {
        final int start;
        final int end;
        final Kind kind;
        final String url;

        Span(int start, int end, Kind kind, String url) {
            this.start = start;
            this.end = end;
            this.kind = kind;
            this.url = url;
        }
    }

    static final class Parsed {
        final String text;
        final List<Span> spans;

        Parsed(String text, List<Span> spans) {
            this.text = text;
            this.spans = spans;
        }
    }

    private CommentMarkdown() {}

    /** Parses Reddit comment markdown into untruncated display text and style/link spans. */
    static Parsed parse(String raw) {
        return parse(raw, false);
    }

    /**
     * Parses Reddit comment markdown into untruncated display text and style/link spans.
     * When {@code stripMediaTokens} is true (a rendered media preview is present), standalone
     * {@code ![img](...)}, {@code ![gif](...)}, and {@code ![video](...)} tokens are omitted.
     */
    static Parsed parse(String raw, boolean stripMediaTokens) {
        if (raw == null || raw.isEmpty()) {
            return new Parsed("", Collections.emptyList());
        }
        String normalized = raw.replace("\r\n", "\n").replace('\r', '\n');
        StringBuilder out = new StringBuilder(normalized.length());
        List<Span> spans = new ArrayList<>();

        String[] lines = normalized.split("\n", -1);
        boolean inCodeBlock = false;
        int codeBlockStart = -1;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.trim();
            if (trimmed.startsWith("```")) {
                if (!inCodeBlock) {
                    if (out.length() > 0) out.append('\n');
                    inCodeBlock = true;
                    codeBlockStart = out.length();
                } else {
                    inCodeBlock = false;
                    if (out.length() > codeBlockStart) {
                        spans.add(new Span(codeBlockStart, out.length(), Kind.CODE_BLOCK, null));
                    }
                    codeBlockStart = -1;
                }
                continue;
            }
            if (inCodeBlock) {
                if (out.length() > codeBlockStart) out.append('\n');
                out.append(unescapeHtml(line));
                continue;
            }
            if (stripMediaTokens && isStandaloneMediaToken(trimmed)) {
                continue;
            }
            if (out.length() > 0) out.append('\n');

            int lineStart = out.length();
            boolean isQuote = false;
            boolean isHeading = false;
            String content = line;

            if (line.startsWith(">") && !line.startsWith(">!")) {
                isQuote = true;
                content = line.length() > 1 && line.charAt(1) == ' ' ? line.substring(2) : line.substring(1);
            } else {
                int hashes = countLeading(line, '#');
                if (hashes >= 1 && hashes <= 6 && hashes < line.length() && line.charAt(hashes) == ' ') {
                    isHeading = true;
                    content = line.substring(hashes + 1).trim();
                }
            }

            String unescaped = unescapeHtml(content);
            if (stripMediaTokens) unescaped = stripInlineMediaTokens(unescaped);
            parseInline(unescaped, out, spans);
            int lineEnd = out.length();
            if (lineEnd > lineStart) {
                if (isQuote) spans.add(new Span(lineStart, lineEnd, Kind.QUOTE, null));
                if (isHeading) spans.add(new Span(lineStart, lineEnd, Kind.HEADING, null));
            }
        }
        if (inCodeBlock && codeBlockStart >= 0 && out.length() > codeBlockStart) {
            spans.add(new Span(codeBlockStart, out.length(), Kind.CODE_BLOCK, null));
        }

        String text = trimTrailingNewlines(out.toString());
        if (text.length() < out.length()) {
            int max = text.length();
            List<Span> bounded = new ArrayList<>(spans.size());
            for (Span span : spans) {
                if (span.start < max) {
                    int end = Math.min(span.end, max);
                    if (end > span.start) bounded.add(new Span(span.start, end, span.kind, span.url));
                }
            }
            return new Parsed(text, bounded);
        }
        return new Parsed(text, spans);
    }

    private static boolean isStandaloneMediaToken(String trimmed) {
        if (trimmed.isEmpty()) return false;
        String cleaned = stripInlineMediaTokens(trimmed).trim();
        return cleaned.isEmpty();
    }

    private static String stripInlineMediaTokens(String input) {
        if (input == null || input.indexOf("![") < 0) return input == null ? "" : input;
        StringBuilder out = new StringBuilder(input.length());
        int i = 0;
        int len = input.length();
        while (i < len) {
            if (input.startsWith("![", i)) {
                int closeBracket = input.indexOf(']', i + 2);
                if (closeBracket > i + 2 && closeBracket + 1 < len && input.charAt(closeBracket + 1) == '(') {
                    String alt = input.substring(i + 2, closeBracket).trim().toLowerCase(Locale.ROOT);
                    if ("img".equals(alt) || "gif".equals(alt) || "video".equals(alt)) {
                        int closeParen = findClosingParen(input, closeBracket + 2);
                        if (closeParen > closeBracket + 2) {
                            i = closeParen + 1;
                            continue;
                        }
                    }
                }
            }
            out.append(input.charAt(i));
            i++;
        }
        return out.toString();
    }

    private static void parseInline(String src, StringBuilder out, List<Span> spans) {
        int i = 0;
        int len = src.length();
        while (i < len) {
            char c = src.charAt(i);

            // Inline code: `...`
            if (c == '`') {
                int close = src.indexOf('`', i + 1);
                if (close > i + 1) {
                    int start = out.length();
                    out.append(src, i + 1, close);
                    spans.add(new Span(start, out.length(), Kind.CODE, null));
                    i = close + 1;
                    continue;
                }
            }

            // Markdown link: [label](url)
            if (c == '[') {
                int closeBracket = src.indexOf(']', i + 1);
                if (closeBracket > i + 1 && closeBracket + 1 < len && src.charAt(closeBracket + 1) == '(') {
                    int closeParen = findClosingParen(src, closeBracket + 2);
                    if (closeParen > closeBracket + 2) {
                        String rawUrl = src.substring(closeBracket + 2, closeParen).trim();
                        String safeUrl = sanitizeLinkUrl(rawUrl);
                        if (safeUrl != null) {
                            int start = out.length();
                            String label = src.substring(i + 1, closeBracket);
                            parseInline(label, out, spans);
                            if (out.length() > start) {
                                spans.add(new Span(start, out.length(), Kind.LINK, safeUrl));
                            }
                            i = closeParen + 1;
                            continue;
                        }
                    }
                }
            }

            // Spoiler: >!...!<
            if (src.startsWith(">!", i)) {
                int close = src.indexOf("!<", i + 2);
                if (close > i + 2) {
                    int start = out.length();
                    parseInline(src.substring(i + 2, close), out, spans);
                    if (out.length() > start) spans.add(new Span(start, out.length(), Kind.SPOILER, null));
                    i = close + 2;
                    continue;
                }
            }

            // Bold-italic: ***...***
            if (src.startsWith("***", i)) {
                int close = src.indexOf("***", i + 3);
                if (close > i + 3) {
                    int start = out.length();
                    parseInline(src.substring(i + 3, close), out, spans);
                    if (out.length() > start) spans.add(new Span(start, out.length(), Kind.BOLD_ITALIC, null));
                    i = close + 3;
                    continue;
                }
            }

            // Bold: **...** or __...__
            if (src.startsWith("**", i) || src.startsWith("__", i)) {
                String marker = src.substring(i, i + 2);
                int close = findClosingMarker(src, marker, i + 2);
                if (close > i + 2 && hugs(src, i + 2, close)) {
                    int start = out.length();
                    parseInline(src.substring(i + 2, close), out, spans);
                    if (out.length() > start) spans.add(new Span(start, out.length(), Kind.BOLD, null));
                    i = close + 2;
                    continue;
                }
            }

            // Strikethrough: ~~...~~
            if (src.startsWith("~~", i)) {
                int close = src.indexOf("~~", i + 2);
                if (close > i + 2) {
                    int start = out.length();
                    parseInline(src.substring(i + 2, close), out, spans);
                    if (out.length() > start) spans.add(new Span(start, out.length(), Kind.STRIKE, null));
                    i = close + 2;
                    continue;
                }
            }

            // Italic: *...* or _..._ (avoid splitting snake_case words on '_')
            if (c == '*' || (c == '_' && isWordBoundaryBefore(src, i))) {
                int close = findSingleDelimiterClose(src, c, i + 1);
                if (close > i + 1 && hugs(src, i + 1, close) && (c == '*' || isWordBoundaryAfter(src, close + 1))) {
                    int start = out.length();
                    parseInline(src.substring(i + 1, close), out, spans);
                    if (out.length() > start) spans.add(new Span(start, out.length(), Kind.ITALIC, null));
                    i = close + 1;
                    continue;
                }
            }

            // Escaped markdown punctuation
            if (c == '\\' && i + 1 < len && "\\`*_{}[]()#+-.!~>".indexOf(src.charAt(i + 1)) >= 0) {
                out.append(src.charAt(i + 1));
                i += 2;
                continue;
            }

            out.append(c);
            i++;
        }
    }

    /** Unescapes common named and numeric HTML entities returned by Reddit markdown fields. */
    static String unescapeHtml(String input) {
        if (input == null || input.indexOf('&') < 0) return input == null ? "" : input;
        StringBuilder out = new StringBuilder(input.length());
        int i = 0;
        int len = input.length();
        while (i < len) {
            char c = input.charAt(i);
            if (c == '&') {
                int semi = input.indexOf(';', i + 1);
                if (semi > i + 1 && semi - i <= 10) {
                    String entity = input.substring(i + 1, semi);
                    String decoded = decodeEntity(entity);
                    if (decoded != null) {
                        out.append(decoded);
                        i = semi + 1;
                        continue;
                    }
                }
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    private static String decodeEntity(String entity) {
        switch (entity) {
            case "amp": return "&";
            case "lt": return "<";
            case "gt": return ">";
            case "quot": return "\"";
            case "apos": return "'";
            case "nbsp": return " ";
            default:
                break;
        }
        if (entity.startsWith("#x") || entity.startsWith("#X")) {
            try {
                int code = Integer.parseInt(entity.substring(2), 16);
                return code >= 0 && code <= 0x10FFFF ? new String(Character.toChars(code)) : null;
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        if (entity.startsWith("#")) {
            try {
                int code = Integer.parseInt(entity.substring(1), 10);
                return code >= 0 && code <= 0x10FFFF ? new String(Character.toChars(code)) : null;
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    static final class ReplyParts {
        final String text;
        final int authorStart;
        final int authorEnd;
        final int opStart;
        final int opEnd;
        final int parentStart;
        final int parentEnd;
        final boolean parentDeleted;

        ReplyParts(String text, int authorStart, int authorEnd, int opStart, int opEnd,
                   int parentStart, int parentEnd, boolean parentDeleted) {
            this.text = text;
            this.authorStart = authorStart;
            this.authorEnd = authorEnd;
            this.opStart = opStart;
            this.opEnd = opEnd;
            this.parentStart = parentStart;
            this.parentEnd = parentEnd;
            this.parentDeleted = parentDeleted;
        }
    }

    /**
     * Builds the compact reply context line with exact highlight ranges for styling:
     * {@code "alice OP replied to bob · 2h"}, {@code "alice replied to [deleted] · 2h"},
     * {@code "alice commented · 2h"} for confirmed top-level comments,
     * or {@code "alice · 2h"} when no parent target is known. Never fabricates a parent.
     */
    static ReplyParts replyParts(String author, boolean isOP, String parentAuthor, boolean topLevel,
                                 String timePosted, String repliedToPattern, String commentedLabel, String opLabel) {
        String authorLabel = formatUser(author);
        String parentLabel = formatUser(parentAuthor);
        String time = timePosted == null ? "" : timePosted.trim();
        String op = (opLabel == null || opLabel.trim().isEmpty()) ? "OP" : opLabel.trim();

        if (authorLabel.isEmpty()) {
            return new ReplyParts(time, -1, -1, -1, -1, -1, -1, false);
        }

        StringBuilder sb = new StringBuilder();
        int authorStart = 0;
        sb.append(authorLabel);
        int authorEnd = sb.length();

        int opStart = -1;
        int opEnd = -1;
        if (isOP) {
            sb.append(' ');
            opStart = sb.length();
            sb.append(op);
            opEnd = sb.length();
        }

        int parentStart = -1;
        int parentEnd = -1;
        boolean parentDeleted = "[deleted]".equals(parentLabel);
        if (!parentLabel.isEmpty()) {
            String connector = extractRepliedToConnector(repliedToPattern);
            sb.append(connector);
            parentStart = sb.length();
            sb.append(parentLabel);
            parentEnd = sb.length();
        } else if (topLevel) {
            String verb = (commentedLabel == null || commentedLabel.trim().isEmpty())
                    ? "commented" : commentedLabel.trim();
            sb.append(' ').append(verb);
        }

        if (!time.isEmpty()) {
            sb.append(" · ").append(time);
        }
        return new ReplyParts(sb.toString(), authorStart, authorEnd, opStart, opEnd,
                parentStart, parentEnd, parentDeleted);
    }

    /** Convenience overload without {@code topLevel} / {@code commentedLabel}. */
    static ReplyParts replyParts(String author, boolean isOP, String parentAuthor, String timePosted,
                                 String repliedToPattern, String opLabel) {
        return replyParts(author, isOP, parentAuthor, false, timePosted, repliedToPattern, "commented", opLabel);
    }

    /** Convenience string form of {@link #replyParts}. */
    static String replyLine(String author, String parentAuthor, String timePosted, String repliedToPattern) {
        return replyParts(author, false, parentAuthor, false, timePosted, repliedToPattern, "commented", "OP").text;
    }

    private static String extractRepliedToConnector(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) return " replied to ";
        int first = pattern.indexOf("%1$s");
        int second = pattern.indexOf("%2$s");
        if (first >= 0 && second > first + 4) {
            String mid = pattern.substring(first + 4, second);
            if (!mid.isEmpty()) return mid;
        }
        return " replied to ";
    }

    private static String formatUser(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        if (value.isEmpty()) return "";
        if ("[deleted]".equalsIgnoreCase(value) || "[removed]".equalsIgnoreCase(value)) return "[deleted]";
        if (value.startsWith("u/") || value.startsWith("U/")) value = value.substring(2);
        return value.isEmpty() ? "" : value;
    }

    /** Formats a vote score compactly (e.g. {@code 42}, {@code 1.2k}, {@code 15.4k}, {@code -3}). */
    static String formatScore(int score) {
        int abs = Math.abs(score);
        if (abs < 1000) return Integer.toString(score);
        if (abs < 1_000_000) return formatUnit(score, 1000.0, "k");
        return formatUnit(score, 1_000_000.0, "m");
    }

    private static String formatUnit(int score, double divisor, String suffix) {
        double scaled = score / divisor;
        String text = String.format(Locale.US, "%.1f", scaled);
        if (text.endsWith(".0")) text = text.substring(0, text.length() - 2);
        return text + suffix;
    }

    static String normalizeVoteState(String raw) {
        if (raw == null) return "NONE";
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        if ("UP".equals(upper) || "DOWN".equals(upper)) return upper;
        return "NONE";
    }

    static String nextVoteState(String current, String tapped) {
        String cur = normalizeVoteState(current);
        String target = normalizeVoteState(tapped);
        if ("NONE".equals(target)) return "NONE";
        return cur.equals(target) ? "NONE" : target;
    }

    static int voteDelta(String from, String to) {
        return voteValue(to) - voteValue(from);
    }

    private static int voteValue(String state) {
        String norm = normalizeVoteState(state);
        if ("UP".equals(norm)) return 1;
        if ("DOWN".equals(norm)) return -1;
        return 0;
    }

    /** Builds a canonical reddit.com permalink URL for Share / Copy link actions. */
    static String permalinkUrl(String permalink, String postId, String commentId) {
        if (permalink != null) {
            String trimmed = permalink.trim();
            if (!trimmed.isEmpty()) {
                if (trimmed.startsWith("/")) return "https://www.reddit.com" + trimmed;
                if (trimmed.startsWith("https://www.reddit.com/") || trimmed.startsWith("https://reddit.com/")) {
                    return trimmed;
                }
            }
        }
        String post = stripPrefix(postId, "t3_");
        String comment = stripPrefix(commentId, "t1_");
        if (!post.isEmpty() && !comment.isEmpty()) {
            return "https://www.reddit.com/comments/" + post + "/_/" + comment + "/";
        }
        if (!post.isEmpty()) {
            return "https://www.reddit.com/comments/" + post + "/";
        }
        return "https://www.reddit.com";
    }

    static String stripSubredditPrefix(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        if (value.startsWith("r/") || value.startsWith("R/")) return value.substring(2);
        return value;
    }

    static String stripPrefix(String id, String prefix) {
        if (id == null) return "";
        String value = id.trim();
        return value.startsWith(prefix) ? value.substring(prefix.length()) : value;
    }

    private static String sanitizeLinkUrl(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        String lower = raw.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://") || lower.startsWith("http://")) return raw;
        if (raw.startsWith("/r/") || raw.startsWith("/u/")) return "https://www.reddit.com" + raw;
        if (raw.startsWith("r/") || raw.startsWith("u/")) return "https://www.reddit.com/" + raw;
        return null;
    }

    private static int findClosingParen(String src, int from) {
        int depth = 1;
        for (int i = from; i < src.length(); i++) {
            char c = src.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    private static int findClosingMarker(String src, String marker, int from) {
        int idx = from;
        while (idx <= src.length() - marker.length()) {
            int found = src.indexOf(marker, idx);
            if (found < 0) return -1;
            if (found == from || src.charAt(found - 1) != '\\') return found;
            idx = found + 1;
        }
        return -1;
    }

    /** Whether marks touch the text between them. {@code 2 * 3 * 4} is not italic. */
    private static boolean hugs(String src, int from, int to) {
        return !Character.isWhitespace(src.charAt(from)) && !Character.isWhitespace(src.charAt(to - 1));
    }

    private static int findSingleDelimiterClose(String src, char delimiter, int from) {
        for (int i = from; i < src.length(); i++) {
            char c = src.charAt(i);
            if (c == '\\') {
                i++;
                continue;
            }
            if (c == delimiter) {
                if (i + 1 < src.length() && src.charAt(i + 1) == delimiter) {
                    i++;
                    continue;
                }
                return i;
            }
        }
        return -1;
    }

    private static boolean isWordBoundaryBefore(String src, int index) {
        return index == 0 || !Character.isLetterOrDigit(src.charAt(index - 1));
    }

    private static boolean isWordBoundaryAfter(String src, int index) {
        return index >= src.length() || !Character.isLetterOrDigit(src.charAt(index));
    }

    private static int countLeading(String src, char ch) {
        int n = 0;
        while (n < src.length() && src.charAt(n) == ch) n++;
        return n;
    }

    private static String trimTrailingNewlines(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '\n') end--;
        return end == s.length() ? s : s.substring(0, end);
    }
}
