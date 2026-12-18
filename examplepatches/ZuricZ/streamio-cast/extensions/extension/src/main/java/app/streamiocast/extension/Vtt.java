package app.streamiocast.extension;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * WebVTT (and SRT-like) subtitles: parsed into cues, moved in time, and cut into windows small
 * enough for one Cast message. No Android classes, so it runs in unit tests.
 */
final class Vtt {
    private static final Pattern CUE_TIME = Pattern.compile(
            "^\\s*((?:\\d+:)?\\d{1,2}:\\d{2}[.,]\\d{3})\\s*-->\\s*((?:\\d+:)?\\d{1,2}:\\d{2}[.,]\\d{3})(.*)$");

    static final class Cue {
        /** The line before the times, or null. */
        final String id;
        final long startMs, endMs;
        /** What follows the end time on its line (WebVTT cue settings), or "". */
        final String settings;
        final String text;

        Cue(String id, long startMs, long endMs, String settings, String text) {
            this.id = id;
            this.startMs = startMs;
            this.endMs = endMs;
            this.settings = settings;
            this.text = text;
        }
    }

    private Vtt() {
    }

    /** The cues, in time order. Blocks without times (the WEBVTT header, notes) are left out. */
    static List<Cue> parse(String text) {
        List<Cue> cues = new ArrayList<>();
        for (String block : text.replace("\r", "").split("\n\n+")) {
            String[] lines = block.split("\n");
            for (int i = 0; i < lines.length; i++) {
                Matcher m = CUE_TIME.matcher(lines[i]);
                if (!m.matches()) continue;
                String id = i > 0 ? lines[i - 1] : null;
                StringBuilder body = new StringBuilder();
                for (int j = i + 1; j < lines.length; j++) {
                    if (body.length() > 0) body.append('\n');
                    body.append(lines[j]);
                }
                if (body.length() > 0) cues.add(new Cue(id, ms(m.group(1)), ms(m.group(2)), m.group(3), body.toString()));
                break;
            }
        }
        // Stremio's receiver finds the cue for a time by a binary search.
        Collections.sort(cues, (a, b) -> Long.compare(a.startMs, b.startMs));
        return cues;
    }

    /**
     * The cues moved {@code shiftMs} earlier. Cues that end before 0 are left out, and one that runs
     * across 0 starts at 0, so they stay in order.
     */
    static List<Cue> shift(List<Cue> cues, long shiftMs) {
        if (shiftMs == 0) return cues;
        List<Cue> result = new ArrayList<>(cues.size());
        for (Cue cue : cues) {
            long end = cue.endMs - shiftMs;
            if (end <= 0) continue;
            result.add(new Cue(cue.id, Math.max(0, cue.startMs - shiftMs), end, cue.settings, cue.text));
        }
        return result;
    }

    static String format(List<Cue> cues) {
        StringBuilder out = new StringBuilder("WEBVTT\n\n");
        for (Cue cue : cues) append(out, cue);
        return out.toString();
    }

    /** A part of the subtitles: the cues it has, and the time up to which it has all of them. */
    static final class Window {
        final String vtt;
        final long fromMs, toMs;
        final int cues;

        Window(String vtt, long fromMs, long toMs, int cues) {
            this.vtt = vtt;
            this.fromMs = fromMs;
            this.toMs = toMs;
            this.cues = cues;
        }
    }

    /**
     * The cues still on screen at {@code fromMs} or later, as long as the text stays within
     * {@code maxBytes} (UTF-8). {@code toMs} is where the next cue would have started, or
     * {@link Long#MAX_VALUE} when the window reaches the end.
     */
    static Window window(List<Cue> cues, long fromMs, int maxBytes) {
        StringBuilder out = new StringBuilder("WEBVTT\n\n");
        int bytes = out.length();
        int count = 0;
        long to = Long.MAX_VALUE;
        for (Cue cue : cues) {
            if (cue.endMs <= fromMs) continue;
            StringBuilder block = new StringBuilder();
            append(block, cue);
            int size = block.toString().getBytes(StandardCharsets.UTF_8).length;
            if (bytes + size > maxBytes && count > 0) {
                to = cue.startMs;
                break;
            }
            out.append(block);
            bytes += size;
            count++;
        }
        return new Window(out.toString(), fromMs, to, count);
    }

    private static void append(StringBuilder out, Cue cue) {
        if (cue.id != null) out.append(cue.id).append('\n');
        out.append(time(cue.startMs)).append(" --> ").append(time(cue.endMs)).append(cue.settings).append('\n')
                .append(cue.text).append("\n\n");
    }

    static long ms(String time) {
        String[] parts = time.replace(',', '.').split(":");
        long ms = 0;
        for (int i = 0; i < parts.length - 1; i++) ms = ms * 60 + Long.parseLong(parts[i].trim());
        String[] seconds = parts[parts.length - 1].split("\\.");
        return (ms * 60 + Long.parseLong(seconds[0].trim())) * 1000 + Long.parseLong(seconds[1]);
    }

    static String time(long ms) {
        return String.format(Locale.ROOT, "%02d:%02d:%02d.%03d",
                ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60, ms % 1000);
    }
}
