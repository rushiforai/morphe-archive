package oto.lyrics;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class LyricsFormats {
    private static final Pattern ENHANCED_LINE = Pattern.compile("^\\[(\\d{1,3}:\\d{2}(?:[.:]\\d{1,3})?)]\\s*(?:v\\d+:)?(.*)$");
    private static final Pattern WORD = Pattern.compile("<(\\d{1,3}:\\d{2}(?:[.:]\\d{1,3})?)>");
    private static final Pattern YRC = Pattern.compile("^\\[(\\d+),(\\d+)](.*)$");
    private static final Pattern YRC_WORD = Pattern.compile("\\((\\d+),(\\d+),\\d+\\)");
    private static final Pattern TTML = Pattern.compile("<(?:[\\w.-]+:)?tt(?:\\s|>)");
    private static final Pattern PARAGRAPH = Pattern.compile("<(?:[\\w.-]+:)?p(?:\\s|>)");
    private static final Pattern ERROR_TEXT = Pattern.compile(
            "(?is)(not found|no lyrics.*|instrumental|unauthorized|forbidden|service unavailable|error[: ].*)");

    static final class Word {
        final long start;
        final long end;
        final String text;

        Word(long start, long end, String text) {
            this.start = start;
            this.end = end;
            this.text = text;
        }
    }

    static final class Line {
        final long start;
        final long end;
        final List<Word> words;

        Line(long start, long end, List<Word> words) {
            this.start = start;
            this.end = end;
            this.words = words;
        }
    }

    private LyricsFormats() {}

    static String normalize(String value) {
        if (value == null) return "";
        String text = value.replace("\ufeff", "").trim();
        if (text.startsWith("<")) {
            String lower = text.toLowerCase(Locale.ROOT);
            return TTML.matcher(text).find() && !lower.contains("<!doctype") && !lower.contains("<!entity")
                    && PARAGRAPH.matcher(text).find() ? text : "";
        }
        if (text.isEmpty() || text.equals("[]") || text.equalsIgnoreCase("null") || text.startsWith("{")
                || ERROR_TEXT.matcher(text).matches()) return "";
        if (!WORD.matcher(text).find()) return text;
        List<Line> lines = new ArrayList<>();
        for (String part : text.split("\\R")) {
            Matcher line = ENHANCED_LINE.matcher(part);
            if (!line.matches()) continue;
            long start = timestamp(line.group(1));
            lines.add(new Line(start, -1, words(line.group(2), WORD, start, false)));
        }
        String ttml = ttml(lines);
        return ttml.isEmpty() ? text : ttml;
    }

    static String yrc(String value) {
        if (value.trim().isEmpty()) return "";
        List<Line> lines = new ArrayList<>();
        for (String part : value.split("\\R")) {
            Matcher line = YRC.matcher(part);
            if (!line.matches()) continue;
            long start = Long.parseLong(line.group(1));
            lines.add(new Line(start, start + Long.parseLong(line.group(2)),
                    words(line.group(3), YRC_WORD, start, true)));
        }
        return ttml(lines);
    }

    private static List<Word> words(String text, Pattern pattern, long start, boolean yrc) {
        List<Word> words = new ArrayList<>();
        Matcher word = pattern.matcher(text);
        int previous = 0;
        long end = -1;
        while (word.find()) {
            long time = yrc ? Long.parseLong(word.group(1)) : timestamp(word.group(1));
            if (previous != word.start()) {
                words.add(new Word(start, end >= 0 ? end : time, text.substring(previous, word.start())));
            }
            start = time;
            end = yrc ? time + Long.parseLong(word.group(2)) : -1;
            previous = word.end();
        }
        if (previous < text.length()) words.add(new Word(start, end, text.substring(previous)));
        return words;
    }

    static String ttml(List<Line> lines) {
        StringBuilder out = new StringBuilder("<tt xmlns=\"http://www.w3.org/ns/ttml\"><body><div>");
        boolean hasText = false;
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            if (line.start < 0 || line.words.stream().allMatch(word -> word.text.trim().isEmpty())) continue;
            long end = line.end;
            for (Word word : line.words) end = Math.max(end, Math.max(word.start + 1, word.end));
            if (line.end <= line.start) {
                long next = i + 1 < lines.size() ? lines.get(i + 1).start : -1;
                end = Math.max(end, next > end ? next : end + 1000);
            }
            hasText = true;
            out.append("<p begin=\"").append(clock(line.start)).append("\" end=\"").append(clock(end)).append("\">");
            for (int j = 0; j < line.words.size(); j++) {
                Word word = line.words.get(j);
                if (word.text.isEmpty()) continue;
                long next = j + 1 < line.words.size() ? line.words.get(j + 1).start : end;
                long wordEnd = Math.max(word.start + 1, word.end > word.start ? word.end : next);
                if (line.words.size() == 1) out.append(xml(word.text));
                else out.append("<span begin=\"").append(clock(word.start)).append("\" end=\"")
                        .append(clock(wordEnd)).append("\">").append(xml(word.text)).append("</span>");
            }
            out.append("</p>");
        }
        return hasText ? out.append("</div></body></tt>").toString() : "";
    }

    static String lrc(long time) {
        return String.format(Locale.ROOT, "[%02d:%02d.%03d]", time / 60000, time / 1000 % 60, time % 1000);
    }

    private static String clock(long time) {
        return String.format(Locale.ROOT, "%02d:%02d:%02d.%03d",
                time / 3600000, time / 60000 % 60, time / 1000 % 60, time % 1000);
    }

    private static String xml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static long timestamp(String value) {
        String[] parts = value.split("[:.]");
        long fraction = parts.length < 3 ? 0 : Long.parseLong((parts[2] + "000").substring(0, 3));
        return Long.parseLong(parts[0]) * 60000 + Long.parseLong(parts[1]) * 1000 + fraction;
    }
}
