/*
 * [INPUT]: WebVTT 文字與時間碼
 * [OUTPUT]: 清除標記後的字幕片段
 * [POS]: 下載器的 WebVTT 解析器
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java WebVTT parser supporting WEBVTT header, NOTE/STYLE/REGION blocks,
 * HH:MM:SS.mmm and MM:SS.mmm timestamps ('.' or ','), cue settings, tags, and HTML entities.
 */
public final class WebVttParser {
    private static final Pattern TIMING_LINE = Pattern.compile(
            "^\\s*((?:\\d{1,2}:)?\\d{2}:\\d{2}[.,]\\d{1,3})\\s*-->\\s*((?:\\d{1,2}:)?\\d{2}:\\d{2}[.,]\\d{1,3})(?:\\s+.*)?$");
    private static final Pattern TAG_PATTERN = Pattern.compile("<[^>]*>");
    private static final Pattern NUMERIC_ENTITY = Pattern.compile("&#(x[0-9a-fA-F]+|\\d+);");

    private WebVttParser() {}

    public static SubtitleTimeline parse(String content) {
        if (content == null || content.isEmpty()) {
            return SubtitleTimeline.EMPTY;
        }
        // Strip UTF-8 BOM if present.
        if (content.charAt(0) == '\uFEFF') {
            content = content.substring(1);
        }
        String[] lines = content.split("\\r?\\n", -1);
        List<SubtitleCue> cues = new ArrayList<SubtitleCue>();

        int i = 0;
        // Skip header line(s) until first blank line if starts with WEBVTT.
        if (i < lines.length && lines[i].trim().startsWith("WEBVTT")) {
            i++;
            while (i < lines.length && !lines[i].trim().isEmpty()) {
                i++;
            }
        }

        while (i < lines.length) {
            String trimmed = lines[i].trim();
            if (trimmed.isEmpty()) {
                i++;
                continue;
            }
            if (trimmed.equals("NOTE") || trimmed.startsWith("NOTE ") || trimmed.startsWith("NOTE\t")
                    || trimmed.equals("STYLE") || trimmed.startsWith("STYLE ")
                    || trimmed.equals("REGION") || trimmed.startsWith("REGION ")) {
                i++;
                while (i < lines.length && !lines[i].trim().isEmpty()) {
                    i++;
                }
                continue;
            }

            Matcher matcher = TIMING_LINE.matcher(lines[i]);
            if (!matcher.matches()) {
                // Likely a cue identifier line; peek at the next line.
                if (i + 1 < lines.length) {
                    Matcher nextMatcher = TIMING_LINE.matcher(lines[i + 1]);
                    if (nextMatcher.matches()) {
                        i++;
                        matcher = nextMatcher;
                    } else {
                        i++;
                        continue;
                    }
                } else {
                    break;
                }
            }

            long startMs = parseTimestampMs(matcher.group(1));
            long endMs = parseTimestampMs(matcher.group(2));
            i++;

            StringBuilder text = new StringBuilder();
            while (i < lines.length && !lines[i].trim().isEmpty()) {
                String cleaned = cleanTextLine(lines[i]);
                if (!cleaned.isEmpty()) {
                    if (text.length() > 0) {
                        text.append('\n');
                    }
                    text.append(cleaned);
                }
                i++;
            }
            if (startMs >= 0 && endMs > startMs && text.length() > 0) {
                cues.add(new SubtitleCue(startMs, endMs, text.toString()));
            }
        }
        return new SubtitleTimeline(cues);
    }

    static long parseTimestampMs(String raw) {
        if (raw == null) {
            return -1L;
        }
        String normalized = raw.trim().replace(',', '.');
        int dot = normalized.indexOf('.');
        String msPart = "0";
        String hmsPart = normalized;
        if (dot >= 0) {
            hmsPart = normalized.substring(0, dot);
            msPart = normalized.substring(dot + 1);
        }
        String[] parts = hmsPart.split(":");
        try {
            long hours = 0L;
            long minutes;
            long seconds;
            if (parts.length == 3) {
                hours = Long.parseLong(parts[0]);
                minutes = Long.parseLong(parts[1]);
                seconds = Long.parseLong(parts[2]);
            } else if (parts.length == 2) {
                minutes = Long.parseLong(parts[0]);
                seconds = Long.parseLong(parts[1]);
            } else {
                return -1L;
            }
            while (msPart.length() < 3) {
                msPart = msPart + "0";
            }
            if (msPart.length() > 3) {
                msPart = msPart.substring(0, 3);
            }
            long ms = Long.parseLong(msPart);
            return ((hours * 3600L) + (minutes * 60L) + seconds) * 1000L + ms;
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    static String cleanTextLine(String raw) {
        String noTags = TAG_PATTERN.matcher(raw).replaceAll("");
        String unescaped = decodeEntities(noTags);
        return unescaped.trim();
    }

    static String decodeEntities(String input) {
        if (input == null || input.indexOf('&') < 0) {
            return input == null ? "" : input;
        }
        String s = input
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&nbsp;", "\u00A0")
                .replace("&lrm;", "")
                .replace("&rlm;", "");
        Matcher m = NUMERIC_ENTITY.matcher(s);
        if (m.find()) {
            StringBuffer sb = new StringBuffer();
            do {
                String token = m.group(1);
                try {
                    int codePoint = (token.startsWith("x") || token.startsWith("X"))
                            ? Integer.parseInt(token.substring(1), 16)
                            : Integer.parseInt(token, 10);
                    String rep = Character.isValidCodePoint(codePoint)
                            ? new String(Character.toChars(codePoint))
                            : m.group(0);
                    m.appendReplacement(sb, Matcher.quoteReplacement(rep));
                } catch (IllegalArgumentException e) {
                    m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
                }
            } while (m.find());
            m.appendTail(sb);
            s = sb.toString();
        }
        // Decode &amp; last to avoid double-unescaping sequences like &amp;lt;.
        return s.replace("&amp;", "&");
    }
}
