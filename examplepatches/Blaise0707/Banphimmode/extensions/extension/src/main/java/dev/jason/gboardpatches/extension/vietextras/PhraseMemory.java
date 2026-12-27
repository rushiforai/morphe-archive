package dev.jason.gboardpatches.extension.vietextras;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * How often this user writes a word, and what comes after it. A phrase is never kept as a whole: it
 * comes back by going from each word to the one that nearly always follows. Pure Java, so it can be
 * tested off the device. Used by the main thread and by the one that saves it.
 */
final class PhraseMemory {
    static final int MOST_WORDS = 6;
    /** Written fewer times, it may be a slip of the finger, or something said just once. */
    private static final int USES = 3;
    /** The next word has to be this likely for the phrase to go on. */
    private static final float SHARE = 0.5f;
    private static final int LONGEST_WORD = 15;
    private static final int MOST_CAPITALS = 6;
    private static final int KEPT_WORDS = 4000;
    private static final int KEPT_STEPS = 16000;
    /** From here on everything is halved, so that new habits have a chance against old ones. */
    private static final int MOST_WORDS_COUNTED = 60000;
    private static final int MOST_STEPS_COUNTED = 60;
    /** Stands for the start of a sentence. */
    private static final String START = "^";

    /** Times it was used, and the day of the last time. */
    private static final class Use {
        int count;
        int day;
        /** For words: how it was last written with capitals in the middle of a sentence. */
        String form;
        /** How much more often lately that was than without capitals. */
        int capitals;

        void again(int today) {
            count++;
            day = today;
        }

        void written(String word, boolean capital) {
            if (capital) form = word;
            capitals = Math.max(0, Math.min(MOST_CAPITALS, capitals + (capital ? 1 : -1)));
        }
    }

    private final Map<String, Use> words = new HashMap<>();
    /** By the last word or the last two: what came next. */
    private final Map<String, Map<String, Use>> steps = new HashMap<>();
    private int stepCount;
    private int wordTotal;
    private boolean changed;

    /** What to write, and how much of the end of the text that replaces. */
    static final class Guess {
        final List<String> words;
        final int replaces;
        /** The words before, for {@link #forget}. */
        private final String two;
        private final String one;

        private Guess(List<String> words, int replaces, String two, String one) {
            this.words = words;
            this.replaces = replaces;
            this.two = two;
            this.one = one;
        }
    }

    private static final class Token {
        String word;
        int start;
        int end;
        /** In no way a word: a number, an address, a face. Nothing is learned across it. */
        boolean strange;
    }

    // Learning

    /** Learns what of the text ends after {@code known}, which was there before. */
    synchronized void learn(String text, int known, int today) {
        boolean shouting = text.equals(text.toUpperCase(Locale.ROOT));
        for (List<Token> sentence : sentences(text)) {
            String two = null;
            String one = START;
            boolean first = true;
            for (Token token : sentence) {
                if (token.strange) {
                    two = null;
                    one = null;
                    // A capital after a face says nothing about the word.
                    first = true;
                    continue;
                }
                String word = normalize(token.word);
                if (token.end > known) {
                    Use use = words.computeIfAbsent(word, w -> new Use());
                    use.again(today);
                    wordTotal++;
                    boolean capital = !token.word.equals(word);
                    if (!shouting && (!first || !capital)) use.written(token.word, capital);
                    if (one != null) step(one, word, today);
                    if (two != null) step(two + " " + one, word, today);
                    changed = true;
                }
                two = one;
                one = word;
                first = false;
            }
        }
        if (words.size() > KEPT_WORDS * 5 / 4) trimWords();
        if (wordTotal > MOST_WORDS_COUNTED) {
            halve(words);
            wordTotal = total(words);
        }
        if (stepCount > KEPT_STEPS * 5 / 4) trimSteps();
    }

    private void step(String from, String to, int today) {
        Map<String, Use> next = steps.computeIfAbsent(from, f -> new HashMap<>(2));
        Use use = next.get(to);
        if (use == null) {
            next.put(to, use = new Use());
            stepCount++;
        }
        use.again(today);
        if (use.count > MOST_STEPS_COUNTED) halve(next);
    }

    private static void halve(Map<String, Use> uses) {
        for (Use use : uses.values()) use.count = (use.count + 1) / 2;
    }

    /** What is rare and old goes first. */
    private static final Comparator<Use> WORTH =
            (a, b) -> a.count != b.count ? Integer.compare(b.count, a.count)
                    : Integer.compare(b.day, a.day);

    private void trimWords() {
        List<Map.Entry<String, Use>> all = new ArrayList<>(words.entrySet());
        all.sort(Map.Entry.comparingByValue(WORTH));
        for (Map.Entry<String, Use> entry : all.subList(KEPT_WORDS, all.size())) {
            words.remove(entry.getKey());
        }
        wordTotal = total(words);
    }

    private void trimSteps() {
        List<Use> all = new ArrayList<>();
        for (Map<String, Use> next : steps.values()) all.addAll(next.values());
        all.sort(WORTH);
        Use last = all.get(KEPT_STEPS);
        steps.values().removeIf(next -> {
            next.values().removeIf(use -> WORTH.compare(use, last) >= 0);
            return next.isEmpty();
        });
        stepCount = 0;
        for (Map<String, Use> next : steps.values()) stepCount += next.size();
    }

    private static List<List<Token>> sentences(String text) {
        List<List<Token>> result = new ArrayList<>();
        List<Token> sentence = new ArrayList<>();
        int start = 0;
        for (int i = 0; i <= text.length(); i++) {
            char c = i == text.length() ? ' ' : text.charAt(i);
            boolean ends = c == '\n' || (c == '.' || c == '!' || c == '?' || c == '\u2026')
                    && (i + 1 >= text.length() || Character.isWhitespace(text.charAt(i + 1))
                            || ".!?\u2026".indexOf(text.charAt(i + 1)) >= 0);
            if (!ends && !Character.isWhitespace(c)) continue;
            if (i > start) sentence.add(token(text, start, i));
            start = i + 1;
            if (ends && !sentence.isEmpty()) {
                result.add(sentence);
                sentence = new ArrayList<>();
            }
        }
        if (!sentence.isEmpty()) result.add(sentence);
        return result;
    }

    private static Token token(String text, int start, int end) {
        Token token = new Token();
        token.end = end;
        while (start < end && "\"'([{\u201C\u2018,;:-".indexOf(text.charAt(start)) >= 0) start++;
        while (start < end && "\"')]},;:\u201D\u2019-".indexOf(text.charAt(end - 1)) >= 0) end--;
        token.start = start;
        String word = Normalizer.normalize(text.substring(start, end), Normalizer.Form.NFC);
        token.strange = word.isEmpty() || word.length() > LONGEST_WORD;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            token.strange |= !Character.isLetter(c)
                    || i > 1 && c == word.charAt(i - 1) && c == word.charAt(i - 2);
        }
        token.word = word;
        return token;
    }

    // Remembering

    /** How the text may go on. With {@code complete}, its last word is not going to change. */
    synchronized Guess guess(String text, boolean complete) {
        List<List<Token>> all = sentences(text);
        boolean ended = text.isEmpty() || Character.isWhitespace(text.charAt(text.length() - 1));
        if (all.isEmpty()) return null;
        List<Token> sentence = all.get(all.size() - 1);
        Token last = sentence.get(sentence.size() - 1);
        // After "xong. " or "xong, " something else begins.
        if (!text.substring(last.end).trim().isEmpty() || text.indexOf('\n', last.end) >= 0
                || !last.strange && !isPartOfWord(text.charAt(last.end - 1))) {
            return null;
        }
        boolean isPrefix = !ended && !complete;
        String prefix = "";
        int count = sentence.size();
        if (isPrefix) {
            if (last.strange) return null;
            prefix = normalize(last.word);
            count--;
        }
        String one = count > 0 ? word(sentence.get(count - 1)) : START;
        String two = count > 1 ? word(sentence.get(count - 2)) : count == 1 ? START : null;
        if (one == null) return null;
        String beforeOne = one;
        String beforeTwo = two;
        List<String> found = new ArrayList<>();
        while (found.size() < MOST_WORDS) {
            String next = next(two, one, found.isEmpty() ? prefix : "");
            if (next == null || found.contains(next)) break;
            found.add(next);
            two = one;
            one = next;
        }
        // Gboard itself knows single words well enough.
        if (found.size() < 2) return null;
        List<String> shown = new ArrayList<>();
        for (String word : found) shown.add(form(word));
        if (isPrefix && Character.isUpperCase(last.word.charAt(0))) {
            shown.set(0, TelexSwipe.capitalize(shown.get(0)));
        }
        return new Guess(shown, isPrefix ? text.length() - last.start : 0, beforeTwo, beforeOne);
    }

    private static boolean isPartOfWord(char c) {
        return Character.isLetter(c) || Character.getType(c) == Character.NON_SPACING_MARK;
    }

    private static String word(Token token) {
        return token.strange ? null : normalize(token.word);
    }

    /** Two words tell more than one, if they have been seen together. */
    private String next(String two, String one, String prefix) {
        if (two != null) {
            Map<String, Use> after = steps.get(two + " " + one);
            String word = after == null ? null : likeliest(after, prefix);
            if (word != null) return word;
            // It did go on from here, just never the same way.
            if (after != null && total(after) >= 2 * USES) return null;
        }
        Map<String, Use> after = steps.get(one);
        return after == null ? null : likeliest(after, prefix);
    }

    private static int total(Map<String, Use> uses) {
        int total = 0;
        for (Use use : uses.values()) total += use.count;
        return total;
    }

    private static String likeliest(Map<String, Use> after, String prefix) {
        String best = null;
        int most = 0;
        int total = 0;
        for (Map.Entry<String, Use> entry : after.entrySet()) {
            if (!begins(entry.getKey(), prefix)) continue;
            int count = entry.getValue().count;
            total += count;
            if (count > most) {
                most = count;
                best = entry.getKey();
            }
        }
        return most >= USES && most >= SHARE * (total + 1) ? best : null;
    }

    /** With Telex, "duo" can still become "được" and so can "đươ", but "họ" is no "hoa". */
    private static boolean begins(String word, String prefix) {
        if (prefix.length() > word.length()) return false;
        for (int i = 0; i < prefix.length(); i++) {
            if (!canBecome(prefix.charAt(i), word.charAt(i))) return false;
        }
        return true;
    }

    private static boolean canBecome(char typed, char letter) {
        if (typed == letter) return true;
        if (letter == '\u0111') return typed == 'd';
        if (letter < 0x80) return false;
        String now = Normalizer.normalize(String.valueOf(typed), Normalizer.Form.NFD);
        String then = Normalizer.normalize(String.valueOf(letter), Normalizer.Form.NFD);
        if (now.charAt(0) != then.charAt(0)) return false;
        for (int i = 1; i < now.length(); i++) if (then.indexOf(now.charAt(i)) < 0) return false;
        return true;
    }

    /** All words together. */
    synchronized int wordTotal() {
        return wordTotal;
    }

    /** Words written at least so often. */
    synchronized Map<String, Integer> wordCounts(int atLeast) {
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<String, Use> entry : words.entrySet()) {
            int count = entry.getValue().count;
            if (count >= atLeast) result.put(entry.getKey(), count);
        }
        return result;
    }

    /** What was written after this word, or first if it is null. */
    synchronized Map<String, Integer> nextCounts(String previous) {
        Map<String, Use> next = steps.get(previous == null ? START : previous);
        if (next == null) return Collections.emptyMap();
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<String, Use> entry : next.entrySet()) {
            result.put(entry.getKey(), entry.getValue().count);
        }
        return result;
    }

    /** As this user writes it: "FINN", not "finn". */
    synchronized String form(String word) {
        Use use = words.get(word);
        return use == null || use.form == null || use.capitals < 2 ? word : use.form;
    }

    /** This was offered and is not wanted again. */
    synchronized void forget(Guess guess) {
        String two = guess.two;
        String one = guess.one;
        for (String shown : guess.words) {
            String word = normalize(shown);
            remove(one, word);
            if (two != null) remove(two + " " + one, word);
            two = one;
            one = word;
        }
        changed = true;
    }

    private void remove(String from, String to) {
        Map<String, Use> next = steps.get(from);
        if (next != null && next.remove(to) != null) stepCount--;
    }

    synchronized void clear() {
        words.clear();
        steps.clear();
        stepCount = 0;
        wordTotal = 0;
        changed = true;
    }

    synchronized int[] size() {
        int often = 0;
        for (Map<String, Use> next : steps.values()) {
            for (Use use : next.values()) if (use.count >= USES) often++;
        }
        int known = 0;
        for (Use use : words.values()) if (use.count >= USES) known++;
        return new int[]{known, often};
    }

    // Keeping

    /** Null if nothing has changed since the last time. */
    synchronized String saveIfChanged() {
        if (!changed) return null;
        changed = false;
        return save();
    }

    synchronized String save() {
        StringBuilder out = new StringBuilder("1\n");
        for (Map.Entry<String, Use> entry : words.entrySet()) {
            Use use = entry.getValue();
            out.append("w\t").append(entry.getKey()).append('\t').append(use.count).append('\t')
                    .append(use.day).append('\t').append(use.form == null ? "" : use.form)
                    .append('\t').append(use.capitals).append('\n');
        }
        for (Map.Entry<String, Map<String, Use>> from : steps.entrySet()) {
            for (Map.Entry<String, Use> to : from.getValue().entrySet()) {
                out.append("s\t").append(from.getKey()).append('\t').append(to.getKey())
                        .append('\t').append(to.getValue().count).append('\t')
                        .append(to.getValue().day).append('\n');
            }
        }
        return out.toString();
    }

    /** Adds what was saved. Of two numbers for the same thing, the larger one counts. */
    synchronized void load(String saved) {
        if (!saved.startsWith("1\n")) return;
        for (String line : saved.split("\n")) {
            String[] part = line.split("\t", -1);
            try {
                Use use;
                if (part.length == 6 && part[0].equals("w")) {
                    use = words.computeIfAbsent(part[1], w -> new Use());
                    read(use, part[2], part[3]);
                    int capitals = Integer.parseInt(part[5]);
                    if (!part[4].isEmpty() && capitals >= use.capitals) {
                        use.form = part[4];
                        use.capitals = Math.min(MOST_CAPITALS, capitals);
                    }
                } else if (part.length == 5 && part[0].equals("s")) {
                    Map<String, Use> next =
                            steps.computeIfAbsent(part[1], f -> new HashMap<>(2));
                    use = next.get(part[2]);
                    if (use == null) {
                        next.put(part[2], use = new Use());
                        stepCount++;
                    }
                    read(use, part[3], part[4]);
                }
            } catch (NumberFormatException e) {
                // One broken line does not spoil the others.
            }
        }
        wordTotal = total(words);
    }

    private static void read(Use use, String count, String day) {
        use.count = Math.max(use.count, Integer.parseInt(count));
        use.day = Math.max(use.day, Integer.parseInt(day));
    }

    private static String normalize(String word) {
        return Normalizer.normalize(word, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }
}
