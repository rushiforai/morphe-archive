package app.mapsvoice.extension.patchlog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds the last crash in the log and shortens it, so that it fits in one photo of the screen. No Android in here. */
final class LastCrash {
    /** "12-17 10:31:59.252 14000 14133 E AndroidRuntime: text" */
    private static final Pattern LINE =
            Pattern.compile("^(\\d\\d-\\d\\d \\d\\d:\\d\\d:\\d\\d)\\.\\d+ +(\\d+) +\\d+ [A-Z] ([^:]*?) *: ?(.*)$");
    static final String MARK = " ----- CRASH in thread ";
    /** Lines of code kept for each cause. */
    private static final int KEPT = 6;

    private LastCrash() {
    }

    /** The newest crash, its time first, or null if the log has none. */
    static String find(String log) {
        String[] lines = log.split("\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            int mark = lines[i].indexOf(MARK);
            if (mark >= 0) {   // written by PatchLog itself: the trace follows as it is
                List<String> trace = new ArrayList<>();
                for (int j = i + 1; j < lines.length && !LINE.matcher(lines[j]).find() && !lines[j].contains(" ----- "); j++) trace.add(lines[j]);
                return lines[i].substring(0, mark) + "\n" + shorten(trace);
            }
            Matcher line = LINE.matcher(lines[i]);
            if (!line.find()) continue;
            String tag = line.group(3), text = line.group(4);
            boolean java = tag.equals("AndroidRuntime") && text.startsWith("FATAL EXCEPTION");
            if (!java && !(tag.equals("libc") && text.startsWith("Fatal signal"))) continue;
            List<String> trace = new ArrayList<>();
            if (!java) trace.add(text);
            for (int j = i + 1; java && j < lines.length; j++) {
                Matcher next = LINE.matcher(lines[j]);
                if (!next.find()) {   // a long line goes on
                    if (!trace.isEmpty()) trace.add(lines[j]);
                } else if (next.group(2).equals(line.group(2)) && next.group(3).equals(tag)) {
                    if (!next.group(4).startsWith("Process: ")) trace.add(next.group(4));
                }
            }
            return line.group(1) + "\n" + shorten(trace);
        }
        return null;
    }

    /** What went wrong and its causes, each with only the first lines of where. */
    static String shorten(List<String> trace) {
        StringBuilder text = new StringBuilder();
        int where = 0;
        for (String line : trace) {
            String bare = line.trim();
            if (bare.isEmpty() || bare.startsWith("... ")) continue;
            if (bare.startsWith("at ")) {
                if (++where > KEPT) continue;
                text.append("  ");
            } else where = 0;
            text.append(bare.length() > 300 ? bare.substring(0, 300) + "…" : bare).append('\n');
        }
        return text.toString().trim();
    }
}
