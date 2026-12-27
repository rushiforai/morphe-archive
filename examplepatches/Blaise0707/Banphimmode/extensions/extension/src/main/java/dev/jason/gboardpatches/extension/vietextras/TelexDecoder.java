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
    /** Words that are in no list count once they were written so often. */
    private static final int OWN_WORD_USES = 3;
    private static final float OWN_WORD_COST = 9f;
    /** The word list counts as much as so many words of the user. */
    private static final float WORD_TRUST = 5000;
    private static final float NEXT_TRUST = 30;
    private static final float MOST_LIKED = 4f;
    private static final float PENALTY_INNER_TONE = 0.3f;
    private static final float PENALTY_END_MARKS = 0.7f;
    /** People who mean a doubled letter usually linger on it; a clean swipe hints otherwise. */
    private static final float PENALTY_DOUBLED = 0.6f;
    private static final float PENALTY_NO_MARKS = 3.0f;
    private static final float PENALTY_ENGLISH = 4.0f;
    private static final String TONES = "\u0300\u0301\u0309\u0303\u0323";
    private static final String TONE_KEYS = "fsrxj";

    /** For {@link #context}: nothing is known about the word before. */
    private static final int NO_CONTEXT = -1;

    private static final class Template {
        final byte[] keys;
        final int word;
        final float penalty;
        /** A bit for each letter in it. */
        final int letters;

        Template(byte[] keys, int word, float penalty) {
            this.keys = keys;
            int bits = 0;
            for (byte letter : keys) bits |= 1 << letter;
            letters = bits;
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
    /** Turns the costs in {@link #priors} into shares of all words. */
    private final float everything;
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
        double sum = 0;
        for (int i = 0; i < vietnamese; i++) sum += Math.exp(-priors[i]);
        everything = (float) Math.log(sum);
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

    /** Decodes a few made-up swipes, which makes the ones that follow faster. */
    void warmUp() {
        Layout keys = new Layout();
        keys.keyWidth = 100;
        keys.keyHeight = 150;
        String[] rows = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        for (int row = 0; row < rows.length; row++) {
            for (int i = 0; i < rows[row].length(); i++) {
                keys.x[rows[row].charAt(i) - 'a'] = (i + 0.5f + new float[]{0, 0.5f, 1.5f}[row]) * 100;
                keys.y[rows[row].charAt(i) - 'a'] = (row + 0.5f) * 150;
            }
        }
        for (int round = 0; round < 24; round++) {
            String word = new String[]{"khong", "duocj", "nguwoif", "nhuw"}[round % 4];
            float[] xs = new float[word.length() * 12];
            float[] ys = new float[xs.length];
            for (int i = 0; i < xs.length; i++) {
                int from = word.charAt(i / 12) - 'a';
                int to = word.charAt(Math.min(word.length() - 1, i / 12 + 1)) - 'a';
                float part = i % 12 / 12f;
                xs[i] = keys.x[from] + part * (keys.x[to] - keys.x[from]);
                ys[i] = keys.y[from] + part * (keys.y[to] - keys.y[from]);
            }
            decode(xs, ys, xs.length, keys, null, 6);
        }
    }

    /** For {@link #gain}. {@code previous} is null at the start of a sentence. */
    private int context(String previous) {
        if (previous == null) return vietnamese;
        Integer id = index.get(previous);
        return id == null || id >= vietnamese ? NO_CONTEXT : id;
    }

    /** How much more likely this word is after that one. */
    private float gain(int context, int word) {
        if (context == NO_CONTEXT || word >= words.length) return 0;
        int found = Arrays.binarySearch(followers[context], word);
        return found < 0 ? 0 : LANGUAGE_WEIGHT * gains[context][found] / 5f;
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
        return decode(xs, ys, count, keys, previous, null, limit);
    }

    /** {@code habits} has what this user writes, or is null. */
    List<Candidate> decode(float[] xs, float[] ys, int count, Layout keys, String previous,
            Habits habits, int limit) {
        Layout layout = keys.along(xs, ys, count);
        int context = context(previous);
        float[] liked = habits == null ? null : habits.after(previous);
        List<Candidate> result = decode(xs, ys, count, layout, context, habits, liked, limit,
                END_RADIUS, 1.6f, 0.35f);
        return !result.isEmpty() ? result
                : decode(xs, ys, count, layout, context, habits, liked, limit, 3f, 6f, 1f);
    }

    /**
     * What one user writes more than others do: words, what follows them, and words that are in no
     * dictionary. Made anew after every change, so a decoder on another thread is not disturbed.
     */
    final class Habits {
        /** Words of the user's own, numbered after all others. */
        private final String[] own;
        private final List<List<Template>> byFirst = new ArrayList<>();
        private final float[] liked;
        private final PhraseMemory memory;

        Habits(PhraseMemory memory) {
            this.memory = memory;
            Map<String, Integer> counts = memory.wordCounts(2);
            List<String> found = new ArrayList<>();
            for (int i = 0; i < 26; i++) byFirst.add(new ArrayList<>());
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                String word = entry.getKey();
                if (index.containsKey(word) || entry.getValue() < OWN_WORD_USES) continue;
                boolean usable = false;
                for (Map.Entry<String, Float> spelling : spellings(word).entrySet()) {
                    byte[] keys = keys(spelling.getKey());
                    if (keys == null || keys.length < 2 || keys.length > longest) continue;
                    byFirst.get(keys[0]).add(
                            new Template(keys, words.length + found.size(), spelling.getValue()));
                    usable = true;
                }
                if (usable) found.add(word);
            }
            own = found.toArray(new String[0]);
            liked = new float[words.length + own.length];
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                int id = id(entry.getKey());
                if (id >= 0) {
                    liked[id] = liked(entry.getValue(), memory.wordTotal(), WORD_TRUST, usual(id));
                }
            }
        }

        private int id(String word) {
            Integer id = index.get(word);
            if (id != null) return id;
            for (int i = 0; i < own.length; i++) if (own[i].equals(word)) return words.length + i;
            return -1;
        }

        /** By how much each word is likelier than usual after this one. */
        float[] after(String previous) {
            Map<String, Integer> next = memory.nextCounts(previous);
            if (next.isEmpty()) return liked;
            int context = context(previous);
            int total = 0;
            for (int uses : next.values()) total += uses;
            float[] result = liked.clone();
            for (Map.Entry<String, Integer> entry : next.entrySet()) {
                int id = entry.getValue() < 2 ? -1 : id(entry.getKey());
                if (id < 0) continue;
                float usual = usual(id) - (gain(context, id) + liked[id]) / LANGUAGE_WEIGHT;
                result[id] += liked(entry.getValue(), total, NEXT_TRUST, usual);
            }
            return result;
        }

        int ownWords() {
            return own.length;
        }
    }

    /** The logarithm of how rare a word is, the way most people write. */
    private float usual(int word) {
        return word >= words.length ? OWN_WORD_COST + PENALTY_ENGLISH
                : priors[word] + everything + (word >= vietnamese ? PENALTY_ENGLISH : 0);
    }

    /**
     * What a word gains over one that was never used in the same time. If it was used just as often
     * as expected, that is the second logarithm, and it can be {@link #MOST_LIKED} better than that.
     */
    private static float liked(int uses, int total, float trust, float usual) {
        double expected = trust * Math.exp(-usual);
        return LANGUAGE_WEIGHT * (float) Math.min(Math.log(1 + uses / expected),
                MOST_LIKED + Math.log(1 + total / trust));
    }

    private List<Candidate> decode(float[] xs, float[] ys, int count, Layout layout,
            int context, Habits habits, float[] liked, int limit,
            float radius, float slack, float slackPerKey) {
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

        // Far from every point of the swipe, a letter is not in the word. And it cannot cost less
        // than at the point next to it. For each letter and point, "next" has the first point from
        // there on that is close to the letter, or n.
        int near = 0;
        float[] least = new float[26];
        short[] next = new short[26 * (n + 1)];
        for (int i = 0; i < 26; i++) {
            float distance = Float.MAX_VALUE;
            next[i * (n + 1) + n] = (short) n;
            for (int p = n - 1; p >= 0; p--) {
                float here = distance2(px[p], py[p], kx[i], ky[i]);
                next[i * (n + 1) + p] = here <= radius * radius
                        ? (short) p : next[i * (n + 1) + p + 1];
                distance = Math.min(distance, here);
            }
            if (distance <= radius * radius) near |= 1 << i;
            least[i] = KEY_WEIGHT * distance;
        }

        float[] apart = new float[26 * 26];
        for (int a = 0; a < 26; a++) {
            for (int b = 0; b < a; b++) {
                apart[a * 26 + b] = (float) Math.hypot(kx[a] - kx[b], ky[a] - ky[b]);
                apart[b * 26 + a] = apart[a * 26 + b];
            }
        }

        // The likeliest first, so that most of the others need no closer look.
        long[] order = new long[256];
        int found = 0;
        int total = words.length + (habits == null ? 0 : habits.own.length);
        for (int first = 0; first < 26; first++) {
            if ((near & 1 << first) == 0
                    || distance2(px[0], py[0], kx[first], ky[first]) > radius * radius) {
                continue;
            }
            List<Template> known = byFirst.get(first);
            List<Template> own = habits == null
                    ? Collections.emptyList() : habits.byFirst.get(first);
            for (int t = 0; t < known.size() + own.size(); t++) {
                Template template = t < known.size() ? known.get(t) : own.get(t - known.size());
                if ((template.letters & ~near) != 0) continue;
                byte[] keys = template.keys;
                int last = keys[keys.length - 1];
                if (distance2(px[n - 1], py[n - 1], kx[last], ky[last]) > radius * radius) {
                    continue;
                }
                int point = 0;
                for (int i = 0; i < keys.length && point < n; i++) {
                    point = next[keys[i] * (n + 1) + point];
                }
                if (point >= n) continue;
                float ideal = 0;
                for (int i = 1; i < keys.length; i++) ideal += apart[keys[i - 1] * 26 + keys[i]];
                if (Math.abs(ideal - length) > slack + slackPerKey * Math.max(ideal, length)) {
                    continue;
                }
                float bound = language(template, context, liked);
                for (byte key : keys) bound += least[key];
                if (found == order.length) order = Arrays.copyOf(order, found * 2);
                // What makes a word likelier can make this negative.
                order[found++] = (long) ((bound + 100) * 1000) << 32 | (long) first << 24 | t;
            }
        }
        Arrays.sort(order, 0, found);

        float[] best = new float[total];
        float[] bestSpatial = new float[total];
        Arrays.fill(best, Float.MAX_VALUE);
        float leader = Float.MAX_VALUE;
        float[] row = new float[longest];
        for (int i = 0; i < found; i++) {
            if ((order[i] >> 32) / 1000f - 100 >= leader + 9f) break;
            int first = (int) (order[i] >> 24) & 0xFF;
            int t = (int) order[i] & 0xFFFFFF;
            List<Template> known = byFirst.get(first);
            Template template = t < known.size() ? known.get(t)
                    : habits.byFirst.get(first).get(t - known.size());
            float language = language(template, context, liked);
            float cap = Math.min(best[template.word], leader + 9f);
            if (language >= cap) continue;
            float spatial = align(px, py, n, spacing, template.keys, kx, ky, cap - language, row);
            float cost = language + spatial;
            if (cost < best[template.word]) {
                best[template.word] = cost;
                bestSpatial[template.word] = spatial;
                if (cost < leader) leader = cost;
            }
        }
        List<Candidate> result = new ArrayList<>();
        for (int i = 0; i < best.length; i++) {
            if (best[i] <= leader + 9f && best[i] < Float.MAX_VALUE) {
                result.add(new Candidate(i < words.length ? words[i]
                        : habits.own[i - words.length], best[i], bestSpatial[i]));
            }
        }
        Collections.sort(result);
        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }

    private float language(Template template, int context, float[] liked) {
        int word = template.word;
        float usual = word >= words.length
                ? LANGUAGE_WEIGHT * OWN_WORD_COST + PENALTY_ENGLISH
                : LANGUAGE_WEIGHT * priors[word] + (word >= vietnamese ? PENALTY_ENGLISH : 0);
        return usual - gain(context, word) + template.penalty - (liked == null ? 0 : liked[word]);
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
