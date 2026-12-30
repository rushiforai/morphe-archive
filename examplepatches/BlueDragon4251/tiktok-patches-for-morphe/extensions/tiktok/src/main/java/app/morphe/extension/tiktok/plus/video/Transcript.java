package app.morphe.extension.tiktok.plus.video;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Time-coded text, independent of the currently displayed subtitle view. All times are ms. */
final class Transcript {
    static final int LIMIT = 3000;
    private static final Pattern INTERVAL = Pattern.compile(
            "^(?:(\\d{1,2}):)?(\\d{1,2}):([0-5]\\d)[.,](\\d{3})\\s+-->\\s+"
            + "(?:(\\d{1,2}):)?(\\d{1,2}):([0-5]\\d)[.,](\\d{3})(?:\\s+.*)?$");
    private static final Pattern TAG = Pattern.compile("<[^>\\n]{1,128}>");
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern PUNCTUATION = Pattern.compile("[^\\p{L}\\p{N}]+");
    private final List<Cue> lines = new ArrayList<>();

    static final class Cue {
        final long start, end;
        final String text, terms;
        Cue(long start, long end, String text) {
            this.start = start;
            this.end = end;
            this.text = text;
            this.terms = fold(text);
        }

        long jumpTo() { return Math.max(0L, start - 2000L); }

        @Override public String toString() {
            long seconds = start / 1000;
            return String.format(Locale.ROOT, "%02d:%02d   %s", seconds / 60, seconds % 60, text);
        }
    }

    private static String fold(String value) {
        String lower = Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFKD);
        return PUNCTUATION.matcher(MARKS.matcher(lower).replaceAll("")).replaceAll(" ").trim();
    }

    void add(long start, long end, String text) {
        if (lines.size() >= LIMIT || start < 0 || end <= start || end > 86_400_000L || text == null) return;
        String cleaned = TAG.matcher(text.substring(0, Math.min(600, text.length()))).replaceAll("")
                .replace("&gt;", ">").replace("&lt;", "<").replace("&nbsp;", " ")
                .replace("&amp;", "&").replace('\n', ' ').trim();
        if (!cleaned.isEmpty()) lines.add(new Cue(start, end, cleaned));
    }

    boolean empty() { return lines.isEmpty(); }

    Transcript ordered() {
        Collections.sort(lines, new Comparator<Cue>() {
            @Override public int compare(Cue first, Cue second) { return Long.compare(first.start, second.start); }
        });
        return this;
    }

    List<Cue> find(String phrase) {
        if (phrase.trim().isEmpty()) return new ArrayList<>(lines);
        String query = fold(phrase);
        List<Cue> matches = new ArrayList<>();
        if (query.isEmpty()) return matches;
        for (int i = 0; i < lines.size(); i++) {
            Cue cue = lines.get(i);
            if (cue.terms.contains(query)) {
                matches.add(cue);
            } else if (query.contains(" ") && i + 1 < lines.size()) {
                Cue next = lines.get(i + 1);
                int at = (cue.terms + " " + next.terms).indexOf(query);
                if (at >= 0 && at < cue.terms.length() && next.start - cue.end <= 1500) {
                    matches.add(new Cue(cue.start, Math.max(cue.end, next.end), cue.text + " " + next.text));
                }
            }
        }
        return matches;
    }

    private static long time(Matcher m, int offset) {
        String hours = m.group(offset);
        long seconds = hours == null ? 0L : Long.parseLong(hours) * 3600;
        seconds += Long.parseLong(m.group(offset + 1)) * 60 + Long.parseLong(m.group(offset + 2));
        return seconds * 1000 + Long.parseLong(m.group(offset + 3));
    }

    static Transcript parseTimedText(String source) {
        Transcript result = new Transcript();
        String[] parts = source.replace("\r\n", "\n").replace('\r', '\n').replace("\uFEFF", "")
                .split("\n", LIMIT * 6);
        for (int i = 0; i < parts.length && result.lines.size() < LIMIT; i++) {
            Matcher interval = INTERVAL.matcher(parts[i].trim());
            if (!interval.matches()) continue;
            StringBuilder text = new StringBuilder();
            while (++i < parts.length && !parts[i].trim().isEmpty()) {
                if (parts[i].contains("-->")) { i--; break; }
                if (text.length() < 600) text.append(parts[i].trim()).append(' ');
            }
            result.add(time(interval, 1), time(interval, 5), text.toString());
        }
        return result.ordered();
    }
}
