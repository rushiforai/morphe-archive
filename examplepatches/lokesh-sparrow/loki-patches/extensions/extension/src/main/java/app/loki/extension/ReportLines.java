/*
 * Copyright (C) 2027 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.loki.extension;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Log lines for a report that is pasted into an issue or a chat. Those cut long text at the end, so the newest line
 * comes first, a repeated line is written once with its count, and each section has a size limit.
 */
public final class ReportLines {
    private ReportLines() {}

    /** "01-01 15:19:11" with or without milliseconds, at the start of our own lines and of logcat's. */
    private static final Pattern STAMP = Pattern.compile("^(\\d\\d-\\d\\d \\d\\d:\\d\\d:\\d\\d)(?:\\.\\d+)?\\s+");
    private static final Pattern PROCESS = Pattern.compile("^([VDIWEFA]/[^(]*?)\\s*\\(\\s*\\d+\\):?");
    private static final Pattern CHANGING = Pattern.compile("0x[0-9a-fA-F]+|\\b[0-9a-f]{6,}\\b|\\d+");

    /** A frame of an error that logcat wrote as a line of its own. */
    private static final Pattern FRAME = Pattern.compile("^[VDIWEFA]/[^(]*\\(\\s*\\d+\\):\\s+(at \\S.*|\\.\\.\\. \\d+ more.*)$");
    private static final int FRAMES = 8;

    /** What Android and phone makers write for every app, patched or not. Left out of a pasted report only. */
    private static final Pattern SYSTEM_CHATTER = Pattern.compile(
            "important-while-foreground flag|BitmapDrawable created with null Bitmap|Access denied finding property|"
                    + "Missing inline cache|Monitor::Inflate|requestLayout\\(\\) improperly called|param skipped: index|"
                    + "(Audio|Video)Capabilities|TurboSchedMonitor|xlog|libubwcp|avc:\\s+denied|QueueBuffer time out|"
                    + "expected specified color aspects|max input size is in reasonable range|FrameInsert open fail|"
                    + "Failed to query component interface|Cleared Reference was only reachable|receiving stale buffer|"
                    + "Found a null ResourcesImpl");

    /** Newest first, repeats counted, at most [limit] characters. */
    public static List<String> compact(List<String> lines, int limit) {
        LinkedHashMap<String, String[]> seen = new LinkedHashMap<>();
        for (int i = lines.size() - 1; i >= 0; i--) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;
            // The frames of an error belong to the line above them: keep them together and in their own order.
            List<String> below = new ArrayList<>();
            for (String frame; (frame = frame(line)) != null && i > 0; line = lines.get(--i)) below.add(0, frame);
            StringBuilder frames = new StringBuilder();
            for (String frame : below.subList(0, Math.min(FRAMES, below.size()))) frames.append("\n    ").append(frame);
            if (below.size() > FRAMES) frames.append("\n    ... ").append(below.size() - FRAMES).append(" more");
            Matcher stamp = STAMP.matcher(line);
            String time = stamp.find() ? stamp.group(1) : "";
            String text = PROCESS.matcher(time.isEmpty() ? line : line.substring(stamp.end())).replaceFirst("$1:") + frames;
            String[] known = seen.get(key(text));
            if (known == null) seen.put(key(text), new String[]{time, text, "1"});
            else known[2] = String.valueOf(Integer.parseInt(known[2]) + 1);
        }
        List<String> out = new ArrayList<>();
        int used = 0;
        int left = seen.size();
        for (Map.Entry<String, String[]> entry : seen.entrySet()) {
            String[] parts = entry.getValue();
            String line = (parts[0] + " " + parts[1]).trim() + ("1".equals(parts[2]) ? "" : "  (x" + parts[2] + ")");
            if (used + line.length() > limit) {
                out.add("(" + left + " older kinds of line left out; Save report to file has everything)");
                break;
            }
            out.add(line);
            used += line.length() + 1;
            left--;
        }
        return out;
    }

    /** The line as a frame of the error above it, or null when it stands on its own. */
    private static String frame(String line) {
        Matcher stamp = STAMP.matcher(line);
        if (!stamp.find()) return line.trim();
        Matcher frame = FRAME.matcher(line.substring(stamp.end()));
        return frame.find() ? frame.group(1) : null;
    }

    /** The same event with other numbers in it is a repeat, except for our own errors, which are always told apart. */
    private static String key(String text) {
        return text.startsWith("E ") ? text : CHANGING.matcher(text).replaceAll("#");
    }

    /** Without the lines every app writes on this phone. */
    public static List<String> withoutChatter(List<String> lines) {
        List<String> kept = new ArrayList<>();
        for (String line : lines) if (!SYSTEM_CHATTER.matcher(line).find()) kept.add(line);
        return kept;
    }
}
