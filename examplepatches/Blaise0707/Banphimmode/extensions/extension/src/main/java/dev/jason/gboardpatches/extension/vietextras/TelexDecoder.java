package dev.jason.gboardpatches.extension.vietextras;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Decodes a swipe over a QWERTY layout into Vietnamese words spelled with Telex keys.
 *
 * <p>"như" is swiped as n-h-u-w, "người" as n-g-u-o-w-i-f. Marks may be swiped where they belong or
 * at the end of the word, and a swipe without marks still finds the word, at a penalty. A doubled
 * letter (aa, ee, oo, dd) leaves no trace in a swipe, so those words are told apart by frequency
 * and by the previous word. Pure Java, so it can be tested off the device.
 */
final class TelexDecoder {
    static final class Candidate implements Comparable<Candidate> {
        final String word;
        /** Negative log likelihood; lower is better. */
        final float cost;
        /** Part of the cost that comes from the finger missing the keys. */
        final float spatial;

        Candidate(String word, float cost, float spatial) {
            this.word = word;
            this.cost = cost;
            this.spatial = spatial;
        }

        @Override
        public int compareTo(Candidate other) {
            return Float.compare(cost, other.cost);
        }
    }

    /** Key centers in pixels, indexed by letter a-z. */
    static final class Layout {
        final float[] x = new float[26];
        final float[] y = new float[26];
        /** A split keyboard has G and V in both halves; NaN for letters that are there once. */
        final float[] otherX = new float[26];
        final float[] otherY = new float[26];
        boolean split;
        float keyWidth;
        float keyHeight;
        /** The space bar says so. */
        boolean vietnamese;
        /** The view of some letter, to see if it is a capital now. */
        Object key;

        Layout() {
            Arrays.fill(otherX, Float.NaN);
            Arrays.fill(otherY, Float.NaN);
        }

        /** From one key to the next. Q, W and E are neighbors on a split keyboard too. */
        float columns() {
            return (x['e' - 'a'] - x['q' - 'a']) / 2;
        }

        /** From one row to the next. */
        float rows() {
            return (y['z' - 'a'] - y['q' - 'a']) / 2;
        }

        /** With each letter where it is closer to this swipe. */
        private Layout along(float[] xs, float[] ys, int count) {
            if (!split) return this;
            Layout result = new Layout();
            result.keyWidth = keyWidth;
            result.keyHeight = keyHeight;
            for (int i = 0; i < 26; i++) {
                boolean other = !Float.isNaN(otherX[i])
                        && nearest(otherX[i], otherY[i], xs, ys, count)
                                < nearest(x[i], y[i], xs, ys, count);
                result.x[i] = other ? otherX[i] : x[i];
                result.y[i] = other ? otherY[i] : y[i];
            }
            return result;
        }

        private static float nearest(float x, float y, float[] xs, float[] ys, int count) {
            float best = Float.MAX_VALUE;
            for (int i = 0; i < count; i++) best = Math.min(best, distance2(x, y, xs[i], ys[i]));
            return best;
        }
    }

    private static final float PATH_WEIGHT = 3f;
    private static final float KEY_WEIGHT = 2.5f;
    private static final float END_WEIGHT = 6f;
    /** Against where the finger went. Measured with sentences from chats. */
    private static final float LANGUAGE_WEIGHT = 0.8f;

    private static final float ROW = 1.15f;
    private static final float STEP = 0.2f;
    private static final int MAX_POINTS = 160;
    private static final float END_RADIUS = 1.6f;
    private static final float PENALTY_INNER_TONE = 0.3f;
    private static final float PENALTY_END_MARKS = 0.7f;
    /** People who mean a doubled letter usually linger on it; a clean swipe hints otherwise. */
    private static final float PENALTY_DOUBLED = 0.6f;
    private static final float PENALTY_NO_MARKS = 3.0f;
    private static final float PENALTY_ENGLISH = 4.0f;
    private static final String TONES = "\u0300\u0301\u0309\u0303\u0323";
    private static final String TONE_KEYS = "fsrxj";

    private static final class Template {
        final byte[] keys;
        final int word;
        final float penalty;

        Template(byte[] keys, int word, float penalty) {
            this.keys = keys;
            this.word = word;
            this.penalty = penalty;
        }
    }

    private final String[] words;
    private final float[] priors;
    private final int vietnamese;
    private final Map<String, Integer> index = new HashMap<>();
    /** For each word those that often come after it, sorted, and how much that is worth. */
    private final int[][] followers;
    private final byte[][] gains;
    /** Vietnamese syllables without their tones, and everything they can begin with. */
    private final Set<String> syllables = new HashSet<>();
    private final Set<String> starts = new HashSet<>();
    private final List<List<Template>> byFirst = new ArrayList<>();
    private int longest;

    TelexDecoder(String[] words, float[] priors, int vietnamese,
            int[][] followers, byte[][] gains) {
        this.words = words;
        this.priors = priors;
        this.vietnamese = vietnamese;
        this.followers = followers;
        this.gains = gains;
        for (int i = 0; i < 26; i++) byFirst.add(new ArrayList<>());
        for (int i = 0; i < words.length; i++) {
            index.put(words[i], i);
            if (i < vietnamese) {
                String plain = withoutTones(words[i]);
                if (syllables.add(plain)) {
                    for (int end = 1; end <= plain.length(); end++) {
                        starts.add(plain.substring(0, end));
                    }
                }
            }
            for (Map.Entry<String, Float> spelling : spellings(words[i]).entrySet()) {
                byte[] keys = keys(spelling.getKey());
                if (keys != null && keys.length > 1) {
                    byFirst.get(keys[0]).add(new Template(keys, i, spelling.getValue()));
                    longest = Math.max(longest, keys.length);
                }
            }
        }
    }

    boolean contains(String word) {
        return index.containsKey(word);
    }

    /** Whatever its tone. Also "đm" and the like, which are in no dictionary. */
    boolean isSyllable(String word) {
        String plain = withoutTones(word);
        return syllables.contains(plain) || plain.matches("\u0111[bcdghklmnpqrstvx]{1,3}");
    }

    /** True if a syllable begins like this, whatever its tone. */
    boolean isStart(String letters) {
        return starts.contains(withoutTones(letters));
    }

    /** Small letters, with the marks that make another letter but without tones. */
    static String withoutTones(String word) {
        String parts = Normalizer.normalize(word.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            if (TONES.indexOf(parts.charAt(i)) < 0) result.append(parts.charAt(i));
        }
        return Normalizer.normalize(result, Normalizer.Form.NFC);
    }

    /** Telex key strings for a word, doubled keys included, with a penalty for each. */
    static Map<String, Float> spellings(String word) {
        StringBuilder inline = new StringBuilder();
        StringBuilder innerTone = new StringBuilder();
        StringBuilder bare = new StringBuilder();
        StringBuilder marks = new StringBuilder();
        String tone = "";
        String decomposed = Normalizer.normalize(word, Normalizer.Form.NFD);
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            int t = TONES.indexOf(c);
            if (t >= 0) {
                tone = TONE_KEYS.substring(t, t + 1);
                innerTone.append(tone);
            } else if (c == '\u0302' || c == '\u0306' || c == '\u031B') {
                char mark = c == '\u0302' ? bare.charAt(bare.length() - 1) : 'w';
                inline.append(mark);
                // NFD puts a dot below before the vowel mark; Telex types the mark first.
                int end = innerTone.length();
                boolean toneFirst = !tone.isEmpty() && innerTone.charAt(end - 1) == tone.charAt(0);
                innerTone.insert(toneFirst ? end - 1 : end, mark);
                if (marks.indexOf(String.valueOf(mark)) < 0) marks.append(mark);
            } else if (c == '\u0111') {
                inline.append("dd");
                innerTone.append("dd");
                bare.append('d');
                marks.append('d');
            } else {
                inline.append(c);
                innerTone.append(c);
                bare.append(c);
            }
        }
        Map<String, Float> result = new HashMap<>();
        // Lowest penalty wins when two spellings are the same keys.
        add(result, inline + tone, 0f);
        add(result, inline.toString().replace("uwow", "uow") + tone, 0f);
        add(result, inline.toString().replace("uwow", "uwo") + tone, 0f);
        add(result, innerTone.toString(), PENALTY_INNER_TONE);
        add(result, innerTone.toString().replace("uwow", "uow"), PENALTY_INNER_TONE);
        add(result, innerTone.toString().replace("uwow", "uwo"), PENALTY_INNER_TONE);
        add(result, bare.toString() + marks + tone, PENALTY_END_MARKS);
        add(result, bare + tone, PENALTY_NO_MARKS * 0.6f);
        add(result, inline.toString().replace("uwow", "uow"), PENALTY_NO_MARKS * 0.8f);
        add(result, bare.toString(), PENALTY_NO_MARKS);
        return result;
    }

    private static void add(Map<String, Float> map, String keys, float penalty) {
        StringBuilder collapsed = new StringBuilder();
        for (int i = 0; i < keys.length(); i++) {
            if (i == 0 || keys.charAt(i) != keys.charAt(i - 1)) collapsed.append(keys.charAt(i));
            else penalty += PENALTY_DOUBLED;
        }
        String key = collapsed.toString();
        Float old = map.get(key);
        if (old == null || old > penalty) map.put(key, penalty);
    }

    private static byte[] keys(String spelling) {
        byte[] result = new byte[spelling.length()];
        for (int i = 0; i < result.length; i++) {
            int key = spelling.charAt(i) - 'a';
            if (key < 0 || key > 25) return null;
            result[i] = (byte) key;
        }
        return result;
    }

    /**
     * Best candidates first. {@code previous} is the word before, or null at the start of a
     * sentence. A sloppy swipe still gives the words that resemble it most.
     */
    List<Candidate> decode(
            float[] xs, float[] ys, int count, Layout keys, String previous, int limit) {
        Layout layout = keys.along(xs, ys, count);
        List<Candidate> result = decode(
                xs, ys, count, layout, previous, limit, END_RADIUS, 1.6f, 0.35f);
        return result.isEmpty()
                ? decode(xs, ys, count, layout, previous, limit, 3f, 6f, 1f) : result;
    }

    private List<Candidate> decode(float[] xs, float[] ys, int count, Layout layout,
            String previous, int limit, float radius, float slack, float slackPerKey) {
        if (count < 2 || layout.keyWidth <= 0 || layout.keyHeight <= 0) {
            return Collections.emptyList();
        }
        float sx = 1f / layout.keyWidth;
        float sy = ROW / layout.keyHeight;
        float[] kx = new float[26];
        float[] ky = new float[26];
        for (int i = 0; i < 26; i++) {
            kx[i] = layout.x[i] * sx;
            ky[i] = layout.y[i] * sy;
        }
        float length = 0;
        for (int i = 1; i < count; i++) {
            length += (float) Math.hypot((xs[i] - xs[i - 1]) * sx, (ys[i] - ys[i - 1]) * sy);
        }
        int n = Math.max(8, Math.min(MAX_POINTS, Math.round(length / STEP) + 1));
        float[] px = new float[n];
        float[] py = new float[n];
        resample(xs, ys, count, sx, sy, length, px, py);
        float spacing = length / (n - 1);

        Integer context = previous == null ? Integer.valueOf(vietnamese) : index.get(previous);
        if (context != null && previous != null && context >= vietnamese) context = null;
        int[] follow = context == null ? null : followers[context];

        float[] best = new float[words.length];
        float[] bestSpatial = new float[words.length];
        Arrays.fill(best, Float.MAX_VALUE);
        float leader = Float.MAX_VALUE;
        float[] row = new float[longest];
        for (int first = 0; first < 26; first++) {
            if (distance2(px[0], py[0], kx[first], ky[first]) > radius * radius) continue;
            for (Template template : byFirst.get(first)) {
                int last = template.keys[template.keys.length - 1];
                if (distance2(px[n - 1], py[n - 1], kx[last], ky[last])
                        > radius * radius) {
                    continue;
                }
                float ideal = 0;
                for (int i = 1; i < template.keys.length; i++) {
                    int a = template.keys[i - 1];
                    int b = template.keys[i];
                    ideal += (float) Math.hypot(kx[a] - kx[b], ky[a] - ky[b]);
                }
                if (Math.abs(ideal - length) > slack + slackPerKey * Math.max(ideal, length)) {
                    continue;
                }
                float language = priors[template.word];
                int found = follow == null ? -1 : Arrays.binarySearch(follow, template.word);
                if (found >= 0) language -= gains[context][found] / 5f;
                language = LANGUAGE_WEIGHT * language + template.penalty;
                if (template.word >= vietnamese) language += PENALTY_ENGLISH;
                float cap = Math.min(best[template.word], leader + 9f);
                if (language >= cap) continue;
                float spatial = align(
                        px, py, n, spacing, template.keys, kx, ky, cap - language, row);
                float cost = language + spatial;
                if (cost < best[template.word]) {
                    best[template.word] = cost;
                    bestSpatial[template.word] = spatial;
                    if (cost < leader) leader = cost;
                }
            }
        }
        List<Candidate> result = new ArrayList<>();
        for (int i = 0; i < best.length; i++) {
            if (best[i] <= leader + 9f && best[i] < Float.MAX_VALUE) {
                result.add(new Candidate(words[i], best[i], bestSpatial[i]));
            }
        }
        Collections.sort(result);
        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }

    /**
     * Cheapest way to walk the swipe along the template: every point pays its distance to the
     * segment it is on, and moving to the next segment pays the distance to the key in between.
     */
    private static float align(float[] px, float[] py, int n, float spacing, byte[] keys,
            float[] kx, float[] ky, float cap, float[] row) {
        int segments = keys.length - 1;
        Arrays.fill(row, 0, segments, Float.MAX_VALUE);
        row[0] = END_WEIGHT * distance2(px[0], py[0], kx[keys[0]], ky[keys[0]]);
        float unit = PATH_WEIGHT * spacing;
        for (int i = 0; i < n; i++) {
            float min = Float.MAX_VALUE;
            for (int s = segments - 1; s >= 0; s--) {
                float cost = row[s];
                if (s > 0 && row[s - 1] < Float.MAX_VALUE) {
                    int key = keys[s];
                    float enter = row[s - 1]
                            + KEY_WEIGHT * distance2(px[i], py[i], kx[key], ky[key]);
                    if (enter < cost) cost = enter;
                }
                if (cost < Float.MAX_VALUE) {
                    int a = keys[s];
                    int b = keys[s + 1];
                    cost += unit * segment2(px[i], py[i], kx[a], ky[a], kx[b], ky[b]);
                    if (cost < min) min = cost;
                }
                row[s] = cost;
            }
            if (min > cap) return min;
        }
        int last = keys[keys.length - 1];
        return row[segments - 1] >= Float.MAX_VALUE ? Float.MAX_VALUE
                : row[segments - 1]
                        + END_WEIGHT * distance2(px[n - 1], py[n - 1], kx[last], ky[last]);
    }

    private static void resample(float[] xs, float[] ys, int count, float sx, float sy,
            float length, float[] px, float[] py) {
        int n = px.length;
        float gap = length / (n - 1);
        float walked = 0;
        int out = 1;
        px[0] = xs[0] * sx;
        py[0] = ys[0] * sy;
        for (int i = 1; i < count && out < n; i++) {
            float ax = xs[i - 1] * sx;
            float ay = ys[i - 1] * sy;
            float bx = xs[i] * sx;
            float by = ys[i] * sy;
            float d = (float) Math.hypot(bx - ax, by - ay);
            while (out < n && d > 0 && walked + d >= out * gap) {
                float t = (out * gap - walked) / d;
                px[out] = ax + t * (bx - ax);
                py[out] = ay + t * (by - ay);
                out++;
            }
            walked += d;
        }
        for (; out < n; out++) {
            px[out] = xs[count - 1] * sx;
            py[out] = ys[count - 1] * sy;
        }
    }

    private static float distance2(float ax, float ay, float bx, float by) {
        float dx = ax - bx;
        float dy = ay - by;
        return dx * dx + dy * dy;
    }

    private static float segment2(float x, float y, float ax, float ay, float bx, float by) {
        float dx = bx - ax;
        float dy = by - ay;
        float d = dx * dx + dy * dy;
        float t = d == 0 ? 0 : ((x - ax) * dx + (y - ay) * dy) / d;
        t = t < 0 ? 0 : t > 1 ? 1 : t;
        return distance2(x, y, ax + t * dx, ay + t * dy);
    }
}
