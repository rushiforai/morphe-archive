package haodh;

import java.util.LinkedHashMap;
import java.util.WeakHashMap;

/** Maps an original-first reading position across a Vietnamese editing update. */
public final class ReaderAnchor {
    private static final WeakHashMap<Object, LinkedHashMap<Integer, String>> sources = new WeakHashMap<>();
    private static final WeakHashMap<Object, Object> pending = new WeakHashMap<>();
    public static synchronized void pending(Object reader, Object request) { pending.put(reader, request); }
    public static synchronized Object take(Object reader) { return pending.remove(reader); }
    private static void trace(String message) {
        try { android.util.Log.i("HaoDHAnchor", message); } catch (LinkageError ignored) { }
    }
    public static void choice(Object saved, Object explicit, int chapter) {
        trace("choose pending=" + (saved != null) + " explicit=" + (explicit != null) + " current=" + chapter);
    }

    public static synchronized void remember(Object reader, int chapter, CharSequence text) {
        LinkedHashMap<Integer, String> chapters = sources.get(reader);
        if (chapters == null) {
            chapters = new LinkedHashMap<>();
            sources.put(reader, chapters);
        }
        chapters.put(chapter, text.toString());
        trace("remember chapter=" + chapter + " length=" + text.length());
        while (chapters.size() > 8) chapters.remove(chapters.keySet().iterator().next());
    }

    public static synchronized boolean hasSource(Object reader, int chapter) {
        LinkedHashMap<Integer, String> chapters = sources.get(reader);
        return chapters != null && chapters.containsKey(chapter);
    }

    public static synchronized int map(Object reader, int chapter, CharSequence edited, int oldPosition, int oldLength, int fallback) {
        trace("map chapter=" + chapter + " position=" + oldPosition + " oldLength=" + oldLength + " newLength=" + edited.length());
        LinkedHashMap<Integer, String> chapters = sources.get(reader);
        if (chapters == null || !chapters.containsKey(chapter) || chapters.get(chapter).length() != oldLength) return fallback;
        return align(chapters.get(chapter), edited.toString(), oldPosition, fallback);
    }

    public static int viewport(Object reader, int chapter, CharSequence edited, int oldPosition, int oldLength) {
        int fallback = oldLength > 0 ? (int)((long)oldPosition * edited.length() / oldLength) : oldPosition;
        int mapped = map(reader, chapter, edited, oldPosition, oldLength, fallback);
        trace("viewport chapter=" + chapter + " oldPosition=" + oldPosition + " newPosition=" + mapped);
        return mapped;
    }

    public static int align(String source, String edited, int position, int fallback) {
        position = Math.max(0, Math.min(source.length(), position));
        if (source.equals(edited) || position == 0) return position;
        if (position == source.length()) return edited.length();
        int structured = structural(source, edited, position);
        if (structured >= 0) return structured;
        // Bound work independently of chapter size; unique nearby phrases avoid repeated dialogue.
        int leftOld = -1, leftNew = -1, rightOld = -1, rightNew = -1;
        for (int distance = 0; distance <= 2048; distance += 16) {
            if (leftOld < 0) {
                int start = position - distance - 24;
                int match = unique(source, edited, start);
                if (match >= 0) { leftOld = start + 24; leftNew = match + 24; }
            }
            if (rightOld < 0) {
                int start = position + distance;
                int match = unique(source, edited, start);
                if (match >= 0) { rightOld = start; rightNew = match; }
            }
            if (leftOld >= 0 && rightOld >= 0) break;
        }
        int mapped = fallback;
        if (leftOld >= 0 && rightOld >= 0 && rightOld > leftOld && rightNew >= leftNew) {
            mapped = leftNew + (int) ((long) (position - leftOld) * (rightNew - leftNew) / (rightOld - leftOld));
        } else if (leftOld >= 0 && rightOld >= 0 && rightOld == leftOld && rightNew == leftNew) {
            mapped = leftNew;
        } else if (leftOld >= 0 && rightOld < 0) {
            mapped = leftNew + position - leftOld;
        } else if (rightOld >= 0 && leftOld < 0) {
            mapped = rightNew - (rightOld - position);
        }
        return Math.max(0, Math.min(edited.length(), mapped));
    }

    // Only unchanged, unique sentence/paragraph text establishes correspondence.
    // Newline reflow is ignored; fully paraphrased regions remain approximate.
    private static int structural(String source, String edited, int position) {
        Normal old = new Normal(source), next = new Normal(edited);
        int leftOld = -1, leftNew = -1, rightOld = -1, rightNew = -1;
        java.util.regex.Matcher units = java.util.regex.Pattern.compile("[^.!?\u2026\\n]+(?:[.!?\u2026]+|$)").matcher(source);
        int considered = 0;
        while (units.find()) {
            int start = units.start(), end = units.end();
            if (end < position - 4096) continue;
            if (start > position + 4096 || considered++ >= 256) break;
            int a = old.index(start), b = old.index(end);
            while (a < b && old.text.charAt(a) == ' ') a++;
            while (b > a && old.text.charAt(b - 1) == ' ') b--;
            if (b - a < 12) continue;
            String unit = old.text.substring(a, b);
            if (old.text.indexOf(unit) != a || old.text.indexOf(unit, a + 1) >= 0) continue;
            int match = next.text.indexOf(unit);
            if (match < 0 || next.text.indexOf(unit, match + 1) >= 0) continue;
            int mappedStart = next.offsets[match], mappedEnd = next.end(match + unit.length());
            if (start <= position && position <= end) {
                int normalized = Math.max(a, Math.min(b - 1, old.index(position)));
                return next.offsets[match + normalized - a];
            }
            if (end <= position && end > leftOld) { leftOld = end; leftNew = mappedEnd; }
            if (start >= position && (rightOld < 0 || start < rightOld)) { rightOld = start; rightNew = mappedStart; }
        }
        if (leftOld >= 0 && rightOld > leftOld && rightNew >= leftNew)
            return leftNew + (int)((long)(position - leftOld) * (rightNew - leftNew) / (rightOld - leftOld));
        return -1;
    }
    private static final class Normal {
        final String text; final int[] offsets; final int length;
        Normal(String value) {
            length = value.length(); offsets = new int[length];
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < length; i++) {
                char c = value.charAt(i);
                if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                    if (out.length() == 0 || out.charAt(out.length() - 1) == ' ') continue;
                    c = ' ';
                }
                offsets[out.length()] = i; out.append(c);
            }
            text = out.toString();
        }
        int index(int raw) {
            int low = 0, high = text.length();
            while (low < high) { int mid = (low + high) >>> 1; if (offsets[mid] < raw) low = mid + 1; else high = mid; }
            return low;
        }
        int end(int normalized) { return normalized >= text.length() ? length : offsets[normalized]; }
    }

    private static int unique(String source, String edited, int start) {
        if (start < 0 || start + 24 > source.length()) return -1;
        String phrase = source.substring(start, start + 24);
        if (phrase.trim().length() < 12) return -1;
        if (source.indexOf(phrase) != start || source.indexOf(phrase, start + 1) >= 0) return -1;
        int match = edited.indexOf(phrase);
        return match < 0 || edited.indexOf(phrase, match + 1) >= 0 ? -1 : match;
    }
}
