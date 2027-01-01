package dev.mozkey.bridge;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds words the user puts together because Mozc has none:
 * - part of a fixed word is deleted and another word is fixed where it was, at its end (豊穣 ->
 *   豊大), at its front (電気釜 -> 土釜) or inside it (東京駅 -> 東西駅);
 * - two words are fixed one after the other and what is between their ends is deleted (月読 +
 *   トキワ荘 -> 月読荘);
 * - single kanji are fixed one after the other (亜, 里, 沙);
 * - a reading that did not give the word is deleted whole and typed again in pieces.
 *
 * It follows the text around the cursor by comparing it with what it knows was there, so no
 * editor events are needed: whatever cannot be explained by a deletion or a move of the cursor
 * is forgotten. Plain Java (no Android classes): the tests run it off the phone. Not thread safe.
 */
final class WordMaker {
    /** A piece taken from a segment: characters [from, to) of [value], which reads [reading]. */
    static final class Part {
        final String value, reading;
        final int from, to;  // code points

        Part(String value, String reading, int from, int to) {
            this.value = value;
            this.reading = reading;
            this.from = from;
            this.to = to;
        }

        boolean cut() {
            return from > 0 || to < length(value);
        }

        String text() {
            return cps(value, from, to);
        }
    }

    /** A word put together, and the readings tried and given up before it (the latest first). */
    static final class Word {
        final String value;
        final List<Part> parts;
        final List<String> tried;
        /** Merged or picked on purpose: that it converts so by now is only its having been learned. */
        boolean chosen;

        Word(String value, List<Part> parts, List<String> tried) {
            this.value = value;
            this.parts = parts;
            this.tried = tried;
        }
    }

    /** Splits a kanji run's reading over its kanji: "kanji count:reading length,...", or "". */
    interface Splitter {
        String split(String kanji, String reading);
    }

    /** A stretch of the text: a segment, what is left of one, or a word put together. */
    private static final class Unit {
        List<Part> parts = new ArrayList<>();
        boolean known;            // typed here (else text that was there before)
        boolean made;             // put together
        boolean single;           // one kanji fixed by itself, or a word made of such
        long at;                  // when it was fixed
        String cutEnd, cutFront;  // deleted from its end, its front (null: nothing)
        long cutAt;

        Unit(Part p) {
            if (p != null) parts.add(p);
        }

        String text() {
            StringBuilder b = new StringBuilder();
            for (Part p : parts) b.append(p.text());
            return b.toString();
        }
    }

    private static final class Tried {
        final String reading;
        final long at;

        Tried(String reading, long at) {
            this.reading = reading;
            this.at = at;
        }
    }

    /** Text asked of the editor on each side of the cursor, at most. */
    static final int WINDOW = 64;
    private static final int MAX_CUT = 32, MAX_ON = 12;
    private static final int MIN_WORD = 2, MAX_WORD = 8;
    private static final long JOIN_MS = 120_000, TRIED_MS = 90_000;
    /** Kanji that stand by themselves in a sentence: not the start of a word spelled out. */
    private static final String ALONE = "私僕俺君彼今昨皆何";
    /** Deleting one of these is mending a sentence, not taking a word apart. */
    private static final java.util.Set<String> PARTICLES = new java.util.HashSet<>(java.util.Arrays.asList(
        "は", "が", "を", "に", "で", "と", "も", "の", "へ", "や", "だ", "な", "ね", "よ", "って",
        "から", "まで", "より", "には", "では", "とは", "です", "ます", "した", "して", "する"));

    private List<Unit> units;  // the text around the cursor, all of it (null: nothing known)
    private int cursor;        // in it, UTF-16
    private final List<Tried> tried = new ArrayList<>();

    /** The word last put together was cut or deleted by the last {@link #observe}. */
    boolean wordGone;
    private boolean byCut;  // the last word was made by deleting: its units are still apart

    private Word pending;

    /**
     * {@link #observe}, for every single change: two deletions seen at once cannot be told apart.
     * The word made is kept for {@link #settled}.
     */
    void watch(String before, String after, long now) {
        Word w = observe(before, after, now);
        if (wordGone || !following()) pending = null;
        if (w != null) pending = w;
    }

    /** The word that stands now that nothing was changed for a while, once; or null. */
    Word settled() {
        Word w = pending;
        pending = null;
        return w;
    }

    boolean following() {
        if (units != null) for (Unit u : units) if (u.known) return true;
        return false;
    }

    void forget() {
        units = null;
        pending = null;
        tried.clear();
    }

    /** A sentence was typed and given up (deleted before it was fixed). */
    void tried(String reading, long now) {
        String r = hiragana(reading);
        if (length(r) < 2 || !allHiragana(r)) return;
        tried.removeIf(t -> t.reading.equals(r) || now - t.at > TRIED_MS);
        tried.add(0, new Tried(r, now));
        while (tried.size() > 6) tried.remove(tried.size() - 1);
    }

    /**
     * The cursor is between [before] and [after] now. A word put together before that lost its
     * end (豊大学 -> 豊大) is returned as it is now; null otherwise (see also {@link #wordGone}).
     */
    Word observe(String before, String after, long now) {
        wordGone = false;
        if (before == null) {
            forget();
            return null;
        }
        if (after == null) after = "";
        if (units != null) {
            String text = text(units);
            int n = text.length();
            for (int d = 0; d <= Math.min(MAX_CUT, n); d++) {
                for (int a = n - d; a >= 0; a--) {
                    if (!endsSame(text, a, before) || !startsSame(text, a + d, after)) continue;
                    cursor = a;
                    return d == 0 ? null : cut(a, a + d, now);
                }
            }
            // Something deleted, and the cursor moved on to the right since.
            for (int d = 1; d <= Math.min(MAX_CUT, n); d++) {
                for (int a = n - d; a >= 0; a--) {
                    String left = text.substring(0, a) + text.substring(a + d);
                    for (int c = a + 1; c <= Math.min(a + MAX_ON, left.length()); c++) {
                        if (!endsSame(left, c, before) || !startsSame(left, c, after)) continue;
                        cursor = c;
                        return cut(a, a + d, now);
                    }
                }
            }
        }
        units = new ArrayList<>();
        if (!before.isEmpty()) units.add(unknown(before));
        if (!after.isEmpty()) units.add(unknown(after));
        cursor = before.length();
        return null;
    }

    /**
     * A sentence was fixed: [segments] {value, reading} between [before] and [after], and
     * [typed] right behind it (a space). Returns the word it completes, or null.
     */
    Word committed(String before, String after, List<String[]> segments, String typed, long now) {
        observe(before, after, now);
        pending = null;
        byCut = false;
        if (units == null) return null;
        int at = open(cursor);
        List<Unit> fresh = new ArrayList<>();
        int added = typed.length();
        for (String[] s : segments) {
            added += s[0].length();
            Unit u = new Unit(new Part(s[0], s[1], 0, length(s[0])));
            u.known = true;
            u.at = now;
            u.single = segments.size() == 1 && length(s[0]) == 1
                && Character.isIdeographic(s[0].codePointAt(0)) && !ALONE.contains(s[0]);
            fresh.add(u);
        }
        Unit left = at > 0 ? units.get(at - 1) : null;
        Unit right = at < units.size() && typed.isEmpty() ? units.get(at) : null;
        units.addAll(at, fresh);
        if (!typed.isEmpty()) units.add(at + fresh.size(), unknown(typed));
        cursor += added;
        Word made = fresh.isEmpty() ? null : join(at, fresh.size(), left, right, now);
        if (made == null && !fresh.isEmpty()) made = spelled(at, now);
        // Far from the cursor: not needed any more.
        while (!units.isEmpty() && cursor - units.get(0).text().length() >= WINDOW) {
            cursor -= units.remove(0).text().length();
        }
        return made;
    }

    // ------------------------------------------------------------------ words in kana

    private static final int MIN_KANA = 3, MAX_KANA = 24;

    /**
     * What may be a name no dictionary has, fixed in kana or letters: those of [segments] {value,
     * reading, "m" + particles when the user merged it or picked it for several segments} that are,
     * the merged ones first. Katakana also when it came by itself (Zenz's レイ・ペンバー); others
     * only when merged.
     */
    static List<Word> kanaWords(List<String[]> segments) {
        List<Word> out = new ArrayList<>();
        int chosen = 0;
        for (int i = 0; i < segments.size(); i++) {
            String[] s = segments.get(i);
            boolean merged = s.length > 2 && s[2].startsWith("m");
            String value = s[0], reading = hiragana(s[1]);
            // レイ・ | ペンバー
            while (!merged && i + 1 < segments.size() && allKatakana(value)
                    && (value.endsWith("・") || segments.get(i + 1)[0].startsWith("・"))) {
                String[] next = segments.get(++i);
                value += next[0];
                reading += hiragana(next[1]);
            }
            String tail = merged ? s[2].substring(1) : "";
            if (!merged) {
                int n = 0;
                while (n < value.length() && isKatakana(value.charAt(n))) n++;
                tail = value.substring(n);
                if (!AFTER.matcher(tail).matches()) continue;
            }
            if (!value.endsWith(tail) || !reading.endsWith(tail)) continue;
            value = value.substring(0, value.length() - tail.length());
            reading = reading.substring(0, reading.length() - tail.length());
            while (value.endsWith("・")) value = value.substring(0, value.length() - 1);
            boolean kana = allKatakana(value) && !value.startsWith("・");
            if (!kana && !(merged && (allHiragana(value) || letters(value)))) continue;
            int n = length(value);
            if (n < MIN_KANA || n > MAX_KANA || length(reading) < 2 || !allHiragana(reading)) continue;
            List<Part> parts = new ArrayList<>();
            parts.add(new Part(value, reading, 0, n));
            Word w = new Word(value, parts, new ArrayList<>());
            w.chosen = merged || value.contains("・");
            out.add(w.chosen ? chosen++ : out.size(), w);
        }
        return out;
    }

    private static boolean isKatakana(int c) {
        return (c >= 0x30A1 && c <= 0x30FA) || c == 0x30FC || c == '・';
    }

    private static boolean allKatakana(String s) {
        for (int c : s.codePoints().toArray()) if (!isKatakana(c)) return false;
        return !s.isEmpty();
    }

    private static boolean letters(String s) {
        boolean any = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) any = true;
            else if (" -'.".indexOf(c) < 0) return false;
        }
        return any;
    }

    // ------------------------------------------------------------------ joining

    /** Units [at, at + n) were fixed beside what is left of [left] and [right]. */
    private Word join(int at, int n, Unit left, Unit right, long now) {
        List<Unit> fresh = units.subList(at, at + n);
        Part first = fresh.get(0).parts.get(0), last = fresh.get(n - 1).parts.get(0);
        String[] core = core(first.value, first.reading);
        // A kanji or two by itself: else it may be the sentence going on.
        boolean bare = n == 1 && core != null && core[0].equals(first.value) && length(core[0]) <= 2;
        boolean l = left != null && core != null
            // Its end is gone, or its start is and it goes on (未来 -> 来夢). A word already put
            // together goes on too (豊来 + 夢).
            && (goesOn(left, now) ? !left.made || bare
                : bare && startsAfter(left, now) && whole(left.text()));
        String[] tail = right == null || !startsAfter(right, now) ? null : core(right.text(), "");
        boolean r = tail != null && whole(last);
        if (l && r) {
            // The middle was typed anew: all of it belongs to the word, or none of the right.
            for (Unit u : fresh) r &= whole(u.parts.get(0));
            if (r) {
                Word w = make(chain(at - 1, now), at + n, 0, length(tail[0]), now);
                if (w != null) return w;
            }
        }
        if (l) return make(chain(at - 1, now), at, 0, length(core[0]), now);
        if (r) return make(at + n - 1, at + n, 0, length(tail[0]), now);
        return null;
    }

    /**
     * [l] and [r] side by side are one word by what was deleted: from between them, or (kanji by
     * kanji) from the end of [r] (月 + 読む -> 月読). Fixed together, or what is left of one word
     * (東京科学大 -> 東科大), the end of [l] must be gone: else a sentence is being mended.
     */
    private static boolean linked(Unit l, Unit r, long now) {
        if (!l.known || !r.known) return false;
        int[] t = l.text().codePoints().toArray();
        if (t.length == 0 || isHiragana(t[t.length - 1])) return false;
        for (int c : t) if (!isJapanese(c)) return false;
        if (core(r.text(), "") == null) return false;
        return goesOn(l, now) || (l.at != r.at && startsAfter(r, now)) || (l.single && goesOn(r, now));
    }

    /** The first of the units linked up to [at]. */
    private int chain(int at, long now) {
        while (at > 0 && linked(units.get(at - 1), units.get(at), now)) at--;
        return at;
    }

    /** The word made by deleting something at [pos] (UTF-16), or null. The units stay apart. */
    private Word joinedAt(int pos, long now) {
        int i = 0, at = 0;
        while (i < units.size() && at < pos) at += units.get(i++).text().length();
        if (at != pos) return null;
        // The unit after the place, or (the end of a unit deleted) the one before it.
        int last = i > 0 && i < units.size() && linked(units.get(i - 1), units.get(i), now) ? i : i - 1;
        if (last < 1) return null;
        int first = chain(last, now);
        // What was joined behind it before (東京科|大, then 東|科|大).
        while (last + 1 < units.size() && linked(units.get(last), units.get(last + 1), now)) last++;
        if (first == last) return null;
        String[] core = core(units.get(last).text(), "");
        if (core == null) return null;
        List<Unit> before = new ArrayList<>(units);
        Word w = make(first, last, 0, length(core[0]), now);
        units = before;
        return w;
    }

    /** What is left of [u] waits for an end. */
    private static boolean goesOn(Unit u, long now) {
        if (!u.known || u.cutEnd == null || now - u.cutAt > JOIN_MS) return false;
        String removed = u.cutEnd.trim().replace("\u3000", "");
        if (removed.isEmpty() || PARTICLES.contains(removed)) return false;
        int[] t = u.text().codePoints().toArray();
        if (t.length == 0 || isHiragana(t[t.length - 1])) return false;
        for (int c : t) if (!isJapanese(c)) return false;
        return true;
    }

    /** What is left of [u] waits for a start: more than an お or a particle went. */
    private static boolean startsAfter(Unit u, long now) {
        if (!u.known || u.cutFront == null || now - u.cutAt > JOIN_MS) return false;
        for (int c : u.cutFront.codePoints().toArray()) {
            if (isJapanese(c) && !isHiragana(c)) return true;
        }
        return length(u.cutFront) >= 2 && allHiragana(u.cutFront) && !PARTICLES.contains(u.cutFront);
    }

    /**
     * Makes units [from, to] one word: from character [skip] of the first (after kana of its own,
     * お|豊) to character [end] of the last. Null (and nothing changed) when it is no word.
     */
    private Word make(int from, int to, int skip, int end, long now) {
        int[] h = units.get(from).text().codePoints().toArray();
        while (skip < h.length && isHiragana(h[skip])) skip++;
        List<Part> parts = new ArrayList<>();
        boolean single = true;
        for (int i = from; i <= to; i++) {
            Unit u = units.get(i);
            int len = length(u.text());
            parts.addAll(slice(u.parts, i == from ? skip : 0, i == to ? end : len));
            single &= u.single;
        }
        Unit w = new Unit(null);
        w.parts = parts;
        w.known = w.made = true;
        w.single = single;
        w.at = now;
        int n = length(w.text());
        if (parts.size() < 2 || n < MIN_WORD || n > MAX_WORD) return null;
        List<Unit> pieces = new ArrayList<>();
        if (skip > 0) pieces.add(piece(units.get(from), 0, skip));
        pieces.add(w);
        int len = length(units.get(to).text());
        if (end < len) pieces.add(piece(units.get(to), end, len));
        List<Unit> old = units.subList(from, to + 1);
        old.clear();
        old.addAll(pieces);
        return word(w, now);
    }

    /** The unit at [at], fixed just now, ends a word spelled out: kanji by kanji, or in pieces. */
    private Word spelled(int at, long now) {
        Unit u = units.get(at);
        if (at == 0) return null;
        Unit prev = units.get(at - 1);
        if (u.single && prev.single && now - prev.at <= JOIN_MS) return make(at - 1, at, 0, 1, now);
        Part p = u.parts.get(0);
        String[] core = core(p.value, p.reading);
        if (core == null || core[1].isEmpty()) return null;
        String reading = core[1];
        boolean one = length(core[0]) == 1;
        long since = now;
        for (int i = at - 1; i >= 0 && i >= at - 3; i--) {
            Unit x = units.get(i);
            // Each piece fixed by itself: within one sentence they are just its words.
            if (!x.known || x.made || x.parts.size() != 1 || x.parts.get(0).cut() || x.at >= since
                    || now - x.at > TRIED_MS || !whole(x.parts.get(0))) return null;
            since = x.at;
            one |= length(x.text()) == 1;
            reading = hiragana(x.parts.get(0).reading) + reading;
            if (!one || length(reading) < 3) continue;
            for (Tried t : tried) {
                if (t.at <= since && now - t.at <= TRIED_MS && t.reading.startsWith(reading)) {
                    return make(i, at, 0, length(core[0]), now);
                }
            }
        }
        return null;
    }

    private static boolean whole(String text) {
        String[] c = core(text, "");
        return c != null && c[0].equals(text) && !isHiragana(text.codePointBefore(text.length()));
    }

    private static boolean whole(Part p) {
        String[] c = core(p.value, p.reading);
        return c != null && c[0].equals(p.value);
    }

    /** What may follow a word in its segment. */
    private static final java.util.regex.Pattern AFTER = java.util.regex.Pattern.compile(
        "(?:さん|ちゃん|くん|さま|たち|は|が|を|に|で|と|も|の|へ|や|だ|な|ね|よ|から|まで|より|だけ|など"
        + "|って|です|でした|だった|なら|しか|ばかり|くらい|ぐらい|ほど|する|した|して|します|しました)*");
    /** Verbs whose -い form is a noun as well (洗い): not 白い, 焚い(た). */
    private static final String NOUN_I = "洗扱違使払習笑囲祝争誓思匂行拾食買吸狂問合会救願戦占";
    private static final String NOUN_TE = "立建捨当宛";

    /**
     * The word a segment starts with and its reading ("": not known), without what follows it
     * (大さんが -> 大, 焚きの -> 焚き), or null: no noun (焚いた).
     */
    private static String[] core(String value, String segmentReading) {
        int[] v = value.codePoints().toArray();
        int n = 0;
        while (n < v.length && isJapanese(v[n])) n++;
        boolean whole = n == v.length;
        if (n == 0 || isHiragana(v[0])) return null;
        int k = n;
        while (isHiragana(v[k - 1])) k--;
        int e = k;
        while (e < n && !AFTER.matcher(cps(value, e, n)).matches()) e++;
        if (e > k && !noun(v[k - 1], cps(value, k, e))) return null;
        String reading = hiragana(segmentReading);
        if (e < v.length) {
            String kana = cps(value, e, v.length);
            reading = whole && reading.endsWith(kana) && reading.length() > kana.length()
                ? reading.substring(0, reading.length() - kana.length()) : "";
        }
        return new String[] {cps(value, 0, e), reading};
    }

    /** A kanji and the kana after it make a noun (敷き, 受け). */
    private static boolean noun(int kanji, String kana) {
        String k = new String(Character.toChars(kanji)), end = kana.substring(kana.length() - 1);
        if (end.equals("い")) return kana.length() == 1 && NOUN_I.contains(k);
        if (end.equals("て")) return kana.length() == 1 && NOUN_TE.contains(k);
        return "きしちにひみりぎじぢびぴえけせねへめれげぜべぺ".contains(end);
    }

    private Word word(Unit u, long now) {
        List<String> t = new ArrayList<>();
        for (Tried x : tried) if (now - x.at <= TRIED_MS) t.add(x.reading);
        return new Word(u.text(), new ArrayList<>(u.parts), t);
    }

    private static Unit unknown(String s) {
        return new Unit(new Part(s, "", 0, length(s)));
    }

    private static String text(List<Unit> units) {
        StringBuilder b = new StringBuilder();
        for (Unit u : units) b.append(u.text());
        return b.toString();
    }

    /** Characters [from, to) of what [parts] show. */
    private static List<Part> slice(List<Part> parts, int from, int to) {
        List<Part> out = new ArrayList<>();
        int at = 0;
        for (Part p : parts) {
            int n = p.to - p.from, s = Math.max(0, from - at), e = Math.min(n, to - at);
            at += n;
            if (s < e) out.add(new Part(p.value, p.reading, p.from + s, p.from + e));
        }
        return out;
    }

    /** Characters [from, to) of [u], as a unit of its own. */
    private static Unit piece(Unit u, int from, int to) {
        Unit x = new Unit(null);
        x.parts = slice(u.parts, from, to);
        x.known = u.known;
        x.made = u.made && x.parts.size() > 1;
        x.at = u.at;
        if (from == 0) x.cutFront = u.cutFront;
        if (to == length(u.text())) x.cutEnd = u.cutEnd;
        x.cutAt = u.cutAt;
        return x;
    }

    /** The index of the unit that starts at [pos] (UTF-16); one around it is parted there. */
    private int open(int pos) {
        int at = 0;
        for (int i = 0; i < units.size(); i++) {
            if (at >= pos) return i;
            Unit u = units.get(i);
            String t = u.text();
            if (pos < at + t.length()) {
                int k = t.codePointCount(0, pos - at);
                units.set(i, piece(u, 0, k));
                units.add(i + 1, piece(u, k, length(t)));
                return i + 1;
            }
            at += t.length();
        }
        return units.size();
    }

    // ------------------------------------------------------------------ deleting

    /** Takes [a, b) (UTF-16) out of the text. */
    private Word cut(int a, int b, long now) {
        Word made = null;
        wordGone = byCut;
        byCut = false;
        StringBuilder gone = new StringBuilder();
        List<Unit> next = new ArrayList<>();
        int at = 0;
        for (Unit u : units) {
            String t = u.text();
            int s = at, e = at + t.length();
            at = e;
            if (e <= a || s >= b) {
                next.add(u);
                continue;
            }
            int from = Math.max(a, s) - s, to = Math.min(b, e) - s;
            wordGone |= u.made;
            if (from == 0 && to == t.length()) {
                // Fixed and then deleted whole: a reading that did not give the word wanted.
                if (u.known && !u.made) gone.append(u.parts.get(0).reading);
                continue;
            }
            String removed = t.substring(from, to);
            int len = length(t);
            if (from > 0) {
                Unit x = piece(u, 0, t.codePointCount(0, from));
                x.cutEnd = to < t.length() || u.cutEnd == null ? removed : removed + u.cutEnd;
                x.cutAt = now;
                next.add(x);
                if (x.made && length(x.text()) >= MIN_WORD) made = word(x, now);
            }
            if (to < t.length()) {
                Unit x = piece(u, t.codePointCount(0, to), len);
                x.cutFront = from > 0 || u.cutFront == null ? removed : u.cutFront + removed;
                x.cutAt = now;
                next.add(x);
            }
        }
        units = next;
        if (gone.length() > 0) tried(gone.toString(), now);
        if (made == null) {
            made = joinedAt(a, now);
            byCut = made != null;
        }
        return made;
    }

    /** [before] ends as the first [n] of [known] do, as far as both were seen. */
    private static boolean endsSame(String known, int n, String before) {
        if (before.length() < n && before.length() < WINDOW) return false;
        if (n == 0) return before.isEmpty() || before.length() >= WINDOW;
        int k = Math.min(n, before.length());
        return known.regionMatches(n - k, before, before.length() - k, k);
    }

    /** [after] starts as [known] does from [from] on, as far as both were seen. */
    private static boolean startsSame(String known, int from, String after) {
        int n = known.length() - from;
        if (after.length() < n && after.length() < WINDOW) return false;
        if (n == 0) return after.isEmpty();
        return known.regionMatches(from, after, 0, Math.min(n, after.length()));
    }

    // ------------------------------------------------------------------ reading

    /**
     * How [w] reads: what was tried for it first, when that can be its reading (ここあ for
     * こころ + あい: 心愛), else its parts' readings one after the other. "" when not known.
     */
    static String reading(Word w, Splitter splitter) {
        List<String> parts = new ArrayList<>();
        StringBuilder joined = new StringBuilder();
        for (Part p : w.parts) {
            String r = partReading(p, splitter);
            parts.add(r);
            if (r != null && joined != null) joined.append(r);
            else joined = null;
        }
        String j = joined == null ? "" : joined.toString();
        for (String t : w.tried) {
            if (t.equals(j)) return j;
            if (j.startsWith(t)) continue;  // the same reading, left half typed
            if (readsAs(w.value, t, splitter)) return t;
            if (joined != null && shortened(parts, 0, t)) return t;
        }
        return j;
    }

    /** Every character of [value] has a reading of its own in [reading]. */
    private static boolean readsAs(String value, String reading, Splitter splitter) {
        int n = length(value);
        for (int c : value.codePoints().toArray()) if (Ruby.isKana(c)) return false;
        if (n < 2 || length(reading) < n) return false;
        String s = splitter.split(value, reading);
        return !s.isEmpty() && s.split(",").length == n;
    }

    /** [t] is made of the start of each part's reading, in order. */
    private static boolean shortened(List<String> parts, int i, String t) {
        if (i == parts.size()) return t.isEmpty();
        String p = parts.get(i);
        for (int n = Math.min(p.length(), t.length()); n > 0; n--) {
            if (t.startsWith(p.substring(0, n)) && shortened(parts, i + 1, t.substring(n))) return true;
        }
        return false;
    }

    /** The reading of the characters a part keeps of its segment, or null when not known. */
    static String partReading(Part p, Splitter splitter) {
        String whole = hiragana(p.reading);
        if (whole.isEmpty() || !allHiragana(whole)) return null;
        if (!p.cut()) return whole;
        StringBuilder out = new StringBuilder();
        int at = 0;
        for (String[] run : Ruby.parts(p.value, whole)) {
            int n = length(run[0]), s = Math.max(0, p.from - at), e = Math.min(n, p.to - at);
            at += n;
            if (s >= e) continue;
            boolean kana = true;
            for (int c : run[0].codePoints().toArray()) kana &= Ruby.isKana(c);
            if (kana) {
                out.append(cps(hiragana(run[0]), s, e));
            } else if (run[1].isEmpty()) {
                return null;
            } else if (s == 0 && e == n) {
                out.append(run[1]);
            } else {
                String groups = splitter.split(run[0], run[1]);
                if (groups.isEmpty()) return null;
                int k = 0, r = 0, from = s == 0 ? 0 : -1, to = -1;
                for (String g : groups.split(",")) {
                    String[] f = g.split(":");
                    k += Integer.parseInt(f[0]);
                    r += Integer.parseInt(f[1]);
                    if (k == s) from = r;
                    if (k == e) to = r;
                }
                if (from < 0 || to < 0) return null;  // the cut is inside a group (今日)
                out.append(cps(run[1], from, to));
            }
        }
        if (out.length() == 0) return null;
        return out + verbEnd(p);
    }

    /**
     * A verb without its last kana reads as its noun: 読む -> 読 (よみ). Not for く, つ and る,
     * which end other words (早く, 一つ) or drop out (見る -> み).
     */
    private static String verbEnd(Part p) {
        if (p.to != length(p.value) - 1 || !Character.isIdeographic(p.value.codePointBefore(
                p.value.offsetByCodePoints(0, p.to)))) return "";
        int i = "うぐすぬぶむ".indexOf(cps(p.value, p.to, p.to + 1));
        return i < 0 ? "" : "いぎしにびみ".substring(i, i + 1);
    }

    // ------------------------------------------------------------------ characters

    static int length(String s) {
        return s.codePointCount(0, s.length());
    }

    static String cps(String s, int from, int to) {
        return s.substring(s.offsetByCodePoints(0, from), s.offsetByCodePoints(0, to));
    }

    static String hiragana(String s) {
        StringBuilder b = new StringBuilder();
        for (int c : s.codePoints().toArray()) b.appendCodePoint(Ruby.fold(c));
        return b.toString();
    }

    /**
     * What a field keeps of [composing], behind [before]: an n at its end is ん behind Japanese or
     * by itself (らーめn), not behind letters (Python, 3n, C#n; the reading obsidian).
     */
    static String settled(String before, String composing) {
        int n = composing.length() - 1;
        if (n < 0 || (composing.charAt(n) != 'n' && composing.charAt(n) != '\uFF4E')) return composing;
        String b = n > 0 ? composing.substring(0, n) : before;
        if (!b.isEmpty() && !isJapanese(b.codePointBefore(b.length()))) return composing;
        return composing.substring(0, n) + "ん";
    }

    /** What the reading's field holds, as it is registered: hiragana, or small letters (obsidian). */
    static String reading(String typed) {
        String r = settled("", hiragana(typed));
        return allHiragana(r) ? r : r.toLowerCase(java.util.Locale.ROOT);
    }

    /** A word may be registered with [r]: kana, or letters for a word typed in them. */
    static boolean isReading(String r) {
        return allHiragana(r) || spelled(r);
    }

    /** A reading in letters: a word as it is typed in English. */
    static boolean spelled(String r) {
        return r.matches("[a-z][a-z0-9]*");
    }

    /** What a field takes of [text], pasted: one line, of a reading only the kana unless it is all
     *  letters, [room] at most. */
    static String pasted(String text, boolean reading, int room) {
        String t = text.replaceAll("[\\p{Cntrl}\u2028\u2029]", "").trim();
        if (reading && spelled(t.toLowerCase(java.util.Locale.ROOT))) reading = false;
        if (reading) t = hiragana(t);
        StringBuilder b = new StringBuilder();
        for (int c : t.codePoints().toArray()) {
            if (b.length() + Character.charCount(c) > room) break;
            if (!reading || isHiragana(c) || c == 0x30FC) b.appendCodePoint(c);
        }
        return b.toString();
    }

    static boolean allHiragana(String s) {
        for (int c : s.codePoints().toArray()) if (!isHiragana(c) && c != 0x30FC) return false;
        return !s.isEmpty();
    }

    private static boolean isHiragana(int c) {
        return c >= 0x3041 && c <= 0x3096;
    }

    /** Kanji, kana, 々 and ー: what a word put together is made of. */
    private static boolean isJapanese(int c) {
        return Ruby.isKana(c) || c == 0x3005 || c == 0x3006 || Character.isIdeographic(c);
    }
}
