package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Automatic "learn from my fixes" engine for Rambler voice typing.
 *
 * <p>Pure, fail-closed classifier/store for 1–3 word correction pairs; opt-in, sensitive-field,
 * ceiling, and per-session budget gates are enforced by {@link RamblerLearnedFixesTracker}.</p>
 */
public final class RamblerLearnedFixes {
    private static final String TAG = "RamblerEnhancements";

    public static final String PREF_KEY_LEARNED_FIXES_JSON = "pref_rambler_learned_fixes_v1";
    public static final String PREF_KEY_LEARNED_FIXES_DISABLED_JSON =
            "pref_rambler_learned_fixes_disabled_v1";

    public static final int MAX_WORDS = 400;
    public static final int MAX_PAIR_WORDS = 3;
    public static final int MAX_RECORDS = 200;
    public static final int MINIMUM_COUNT = 2;

    private static final int MAX_LEVENSHTEIN_LEN = 128;
    private static final int MAX_DIFF_TOKENS = 128;
    private static final int MAX_DIFF_CELLS = MAX_DIFF_TOKENS * MAX_DIFF_TOKENS;
    private static final String JOINERS = "-_/\\@#&+=~*.";
    private static final Set<String> I_FORMS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("i", "i'm", "i'll", "i've", "i'd")));

    public static final class Word {
        public final String text;
        public final int start, end;

        public Word(String text, int start, int end) {
            this.text = text;
            this.start = start;
            this.end = end;
        }
    }

    public static final class WordHunk {
        public final int oldStart, oldEnd, newStart, newEnd;

        public WordHunk(int oldStart, int oldEnd, int newStart, int newEnd) {
            this.oldStart = oldStart;
            this.oldEnd = oldEnd;
            this.newStart = newStart;
            this.newEnd = newEnd;
        }

        public int oldCount() { return Math.max(0, oldEnd - oldStart); }
        public int newCount() { return Math.max(0, newEnd - newStart); }
        public boolean isOldEmpty() { return oldEnd <= oldStart; }
        public boolean isNewEmpty() { return newEnd <= newStart; }
    }

    public enum Outcome {
        KEPT, EDITED, REWRITTEN, UNDONE, DELETED, REDICTATED
    }

    public static final class EditPair {
        public final String heard, inserted, meant;

        public EditPair(String heard, String inserted, String meant) {
            this.heard = heard == null ? "" : heard;
            this.inserted = inserted == null ? "" : inserted;
            this.meant = meant == null ? "" : meant;
        }
    }

    public static final class DictationEdit {
        public final Outcome outcome;
        public final List<EditPair> pairs;
        public final int wordCount, changedWords;
        public final List<List<String>> keptHeard;

        public DictationEdit(Outcome outcome, List<EditPair> pairs, int wordCount, int changedWords,
                List<List<String>> keptHeard) {
            this.outcome = outcome;
            this.pairs = pairs == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(pairs));
            this.wordCount = wordCount;
            this.changedWords = changedWords;
            this.keptHeard = keptHeard == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(keptHeard));
        }

        public boolean hasPairs() { return !pairs.isEmpty(); }
    }

    public static final class FixRecord {
        public final String heard, meant;
        public final int count, contradictions;
        public final long lastAtMs;

        public FixRecord(String heard, String meant, int count, int contradictions, long lastAtMs) {
            this.heard = heard == null ? "" : heard.trim();
            this.meant = meant == null ? "" : meant.trim();
            this.count = Math.max(1, count);
            this.contradictions = Math.max(0, contradictions);
            this.lastAtMs = Math.max(0L, lastAtMs);
        }

        public String id() { return fixId(heard, meant); }
    }

    public static final class RecordOutcome {
        public final List<FixRecord> mergedRecords, newlyLearned;

        public RecordOutcome(List<FixRecord> mergedRecords, List<FixRecord> newlyLearned) {
            this.mergedRecords = Collections.unmodifiableList(
                    mergedRecords == null ? new ArrayList<>() : new ArrayList<>(mergedRecords));
            this.newlyLearned = Collections.unmodifiableList(
                    newlyLearned == null ? new ArrayList<>() : new ArrayList<>(newlyLearned));
        }
    }

    private static final Object STORE_LOCK = new Object();
    private static SharedPreferences cachedActivePrefs;
    private static String cachedRecordsRaw, cachedDisabledRaw;
    private static List<FixRecord> cachedActiveFixes;

    private RamblerLearnedFixes() {
    }

    private static void invalidateActiveCacheLocked() {
        cachedActivePrefs = null;
        cachedRecordsRaw = null;
        cachedDisabledRaw = null;
        cachedActiveFixes = null;
    }

    // ---- Tokenization & normalization ----

    private static String nfc(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFC);
    }

    public static List<Word> tokenizeWords(String text) {
        List<Word> words = new ArrayList<>();
        if (text == null || text.isEmpty()) return words;
        int wordStart = -1, len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            boolean hasNext = wordStart >= 0 && i + 1 < len;
            boolean join = (c == '\'' || c == '\u2019') && hasNext && Character.isLetter(text.charAt(i + 1));
            boolean zwJoiner = (c == '\u200c' || c == '\u200d') && hasNext
                    && (Character.isLetterOrDigit(text.charAt(i + 1)) || isCombiningMark(text.charAt(i + 1)));
            boolean isWordChar = Character.isLetterOrDigit(c) || join || zwJoiner
                    || (isCombiningMark(c) && wordStart >= 0);
            if (isWordChar) {
                if (wordStart < 0) wordStart = i;
            } else if (wordStart >= 0) {
                words.add(new Word(nfc(text.substring(wordStart, i)), wordStart, i));
                wordStart = -1;
            }
        }
        if (wordStart >= 0) words.add(new Word(nfc(text.substring(wordStart)), wordStart, len));
        return words;
    }

    public static String wordKey(String word) {
        return word == null ? "" : nfc(word).toLowerCase(Locale.ROOT).replace('\u2019', '\'');
    }

    public static String phraseKey(String phrase) {
        List<Word> words = tokenizeWords(phrase);
        if (words.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(wordKey(words.get(i).text));
        }
        return sb.toString();
    }

    public static String lettersOnly(String text) {
        if (text == null || text.isEmpty()) return "";
        String lower = nfc(text).toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (Character.isLetterOrDigit(c)) sb.append(c);
        }
        return sb.toString();
    }

    public static boolean isCombiningMark(char c) {
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    public static int levenshteinDistance(String a, String b) {
        if (a == null || a.isEmpty()) return b == null ? 0 : b.length();
        if (b == null || b.isEmpty()) return a.length();
        int origA = a.length(), origB = b.length();
        int n = Math.min(origA, MAX_LEVENSHTEIN_LEN), m = Math.min(origB, MAX_LEVENSHTEIN_LEN);
        int overflow = Math.max(0, Math.abs(origA - origB) - Math.abs(n - m));
        String rowStr = a, colStr = b;
        if (m > n) {
            rowStr = b;
            colStr = a;
            int tmp = n;
            n = m;
            m = tmp;
        }
        int[] prev = new int[m + 1], curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            char ca = rowStr.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = ca == colStr.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost);
            }
            int[] swap = prev;
            prev = curr;
            curr = swap;
        }
        return prev[m] + overflow;
    }

    public static String fixId(String heard, String meant) {
        return phraseKey(heard) + " \u2192 " + phraseKey(meant);
    }

    // ---- Word LCS diff ----

    public static List<WordHunk> wordDiffHunks(List<String> oldWords, List<String> newWords) {
        int oldSize = oldWords.size(), newSize = newWords.size();
        int prefix = 0;
        while (prefix < oldSize && prefix < newSize && oldWords.get(prefix).equals(newWords.get(prefix))) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < oldSize - prefix && suffix < newSize - prefix
                && oldWords.get(oldSize - 1 - suffix).equals(newWords.get(newSize - 1 - suffix))) {
            suffix++;
        }
        List<String> a = oldWords.subList(prefix, oldSize - suffix);
        List<String> b = newWords.subList(prefix, newSize - suffix);
        int n = a.size(), m = b.size();
        if (n == 0 && m == 0) return Collections.emptyList();
        if (n == 0 || m == 0 || n > MAX_DIFF_TOKENS || m > MAX_DIFF_TOKENS || (long) n * m > MAX_DIFF_CELLS) {
            return Collections.singletonList(new WordHunk(prefix, prefix + n, prefix, prefix + m));
        }

        int[][] table = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--) {
            String ai = a.get(i);
            for (int j = m - 1; j >= 0; j--) {
                table[i][j] = ai.equals(b.get(j))
                        ? table[i + 1][j + 1] + 1
                        : Math.max(table[i + 1][j], table[i][j + 1]);
            }
        }

        List<WordHunk> hunks = new ArrayList<>();
        int i = 0, j = 0, openI = -1, openJ = -1;
        while (i < n || j < m) {
            if (i < n && j < m && a.get(i).equals(b.get(j))) {
                if (openI >= 0) {
                    hunks.add(new WordHunk(prefix + openI, prefix + i, prefix + openJ, prefix + j));
                    openI = -1;
                }
                i++;
                j++;
            } else {
                if (openI < 0) {
                    openI = i;
                    openJ = j;
                }
                if (j >= m || (i < n && table[i + 1][j] >= table[i][j + 1])) i++;
                else j++;
            }
        }
        if (openI >= 0) hunks.add(new WordHunk(prefix + openI, prefix + n, prefix + openJ, prefix + m));
        return hunks;
    }

    // ---- Classifiers ----

    public static DictationEdit classifyEdit(String heard, String inserted, String finalText, boolean undone) {
        List<Word> ins = tokenizeWords(inserted);
        if (ins.isEmpty() || ins.size() > MAX_WORDS) return null;
        List<String> insertedWords = textsOf(ins);
        List<Word> finalWordObjs = tokenizeWords(finalText);
        if (finalWordObjs.isEmpty()) {
            return new DictationEdit(undone ? Outcome.UNDONE : Outcome.DELETED,
                    Collections.emptyList(), ins.size(), ins.size(), Collections.emptyList());
        }
        if (finalWordObjs.size() > MAX_WORDS * 2) return null;

        List<String> finalWords = textsOf(finalWordObjs);
        List<WordHunk> hunks = new ArrayList<>();
        for (WordHunk h : wordDiffHunks(insertedWords, finalWords)) {
            boolean edgeInsertion = h.isOldEmpty() && !h.isNewEmpty()
                    && (h.oldStart == 0 || h.oldStart == insertedWords.size());
            if (!edgeInsertion) hunks.add(h);
        }

        HeardAlignment alignment = new HeardAlignment(resolveHeardWords(heard, insertedWords), insertedWords);
        if (hunks.isEmpty()) {
            return new DictationEdit(Outcome.KEPT, Collections.emptyList(), ins.size(), 0,
                    alignment.keptRuns(hunks, ins.size()));
        }

        int changed = countChangedWords(hunks);
        if (changed > Math.max(1, ins.size() / 2)) {
            return new DictationEdit(Outcome.REWRITTEN, Collections.emptyList(), ins.size(), changed,
                    Collections.emptyList());
        }
        List<EditPair> pairs = extractPairs(hunks, insertedWords, finalWords, finalWordObjs, finalText,
                alignment, startsUpper(insertedWords));
        return new DictationEdit(Outcome.EDITED, pairs, ins.size(), changed,
                alignment.keptRuns(hunks, ins.size()));
    }

    public static DictationEdit classifyRedictation(
            String previousHeard, String previousInserted, String nextInserted) {
        List<Word> oldObjs = tokenizeWords(previousInserted);
        if (oldObjs.isEmpty() || oldObjs.size() > MAX_WORDS) return null;
        List<String> oldWords = textsOf(oldObjs);
        List<Word> nextObjs = tokenizeWords(nextInserted);
        if (nextObjs.isEmpty() || nextObjs.size() > MAX_WORDS * 2) {
            return new DictationEdit(Outcome.REDICTATED, Collections.emptyList(),
                    oldObjs.size(), oldObjs.size(), Collections.emptyList());
        }
        List<String> nextWords = textsOf(nextObjs);
        List<WordHunk> hunks = wordDiffHunks(keysOf(oldWords), keysOf(nextWords));
        int changed = countChangedWords(hunks);
        if (changed > Math.max(1, oldObjs.size() / 2)) {
            return new DictationEdit(Outcome.REDICTATED, Collections.emptyList(),
                    oldObjs.size(), changed, Collections.emptyList());
        }
        HeardAlignment alignment = new HeardAlignment(resolveHeardWords(previousHeard, oldWords), oldWords);
        List<EditPair> pairs = extractPairs(hunks, oldWords, nextWords, nextObjs, nextInserted,
                alignment, startsUpper(nextWords));
        return new DictationEdit(Outcome.REDICTATED, pairs, oldObjs.size(), changed, Collections.emptyList());
    }

    private static List<String> resolveHeardWords(String heard, List<String> fallback) {
        if (heard != null && !heard.isEmpty()) {
            List<String> words = textsOf(tokenizeWords(heard));
            if (!words.isEmpty()) return words;
        }
        return fallback;
    }

    private static int countChangedWords(List<WordHunk> hunks) {
        int changed = 0;
        for (WordHunk h : hunks) changed += Math.max(h.oldCount(), h.newCount());
        return changed;
    }

    private static boolean startsUpper(List<String> words) {
        return !words.isEmpty() && !words.get(0).isEmpty() && Character.isUpperCase(words.get(0).charAt(0));
    }

    private static List<EditPair> extractPairs(List<WordHunk> hunks, List<String> oldWords,
            List<String> newWords, List<Word> newWordObjs, String newRawText,
            HeardAlignment alignment, boolean startsSentence) {
        List<EditPair> pairs = new ArrayList<>();
        for (WordHunk hunk : hunks) {
            if (hunk.isOldEmpty() || hunk.isNewEmpty()
                    || hunk.oldCount() > MAX_PAIR_WORDS || hunk.newCount() > MAX_PAIR_WORDS) {
                continue;
            }
            String insertedText = joinSlice(oldWords, hunk.oldStart, hunk.oldEnd);
            String heardText = alignment.heardFor(hunk.oldStart, hunk.oldEnd);
            if (heardText == null) heardText = insertedText;
            String meantText = joinSlice(newWords, hunk.newStart, hunk.newEnd);
            if (tokenizeWords(heardText).size() > MAX_PAIR_WORDS
                    || tokenizeWords(meantText).size() > MAX_PAIR_WORDS) {
                continue;
            }
            if (!isPlausibleFix(insertedText, meantText) && !isPlausibleFix(heardText, meantText)) {
                continue;
            }
            boolean atSentenceStart = hunk.newStart == 0
                    ? startsSentence
                    : startsSentence(newWordObjs.get(hunk.newStart), newRawText);
            meantText = normalizeSentenceCapital(meantText, atSentenceStart);
            if (!meantText.equals(insertedText)) {
                pairs.add(new EditPair(heardText, insertedText, meantText));
            }
        }
        return pairs;
    }

    public static boolean isPlausibleFix(String heard, String meant) {
        String a = lettersOnly(heard), b = lettersOnly(meant);
        if (a.isEmpty() || b.isEmpty()) return false;
        if (a.equals(b)) return true;
        return levenshteinDistance(a, b) <= Math.max(2, Math.max(a.length(), b.length()) / 2);
    }

    // ---- Merging, contradiction tracking, learning ----

    public static List<FixRecord> merge(
            List<FixRecord> records, DictationEdit edit, long nowMs, Set<String> disabledIds) {
        List<FixRecord> out = new ArrayList<>(records == null ? Collections.emptyList() : records);
        if (edit == null) return out;
        Set<String> disabled = disabledIds == null ? Collections.emptySet() : disabledIds;

        for (EditPair pair : edit.pairs) {
            String heardKey = phraseKey(pair.heard);
            String meantKey = phraseKey(pair.meant);
            String trimmedMeant = pair.meant.trim();
            if (heardKey.isEmpty() || meantKey.isEmpty() || trimmedMeant.isEmpty()
                    || trimmedMeant.equals(pair.heard)
                    || (heardKey.equals(meantKey) && !hasUpperCase(trimmedMeant))
                    || tokenizeWords(heardKey).size() > MAX_PAIR_WORDS
                    || tokenizeWords(meantKey).size() > MAX_PAIR_WORDS) {
                continue;
            }
            int existingIdx = -1;
            for (int i = 0; i < out.size(); i++) {
                FixRecord r = out.get(i);
                if (phraseKey(r.heard).equals(heardKey) && phraseKey(r.meant).equals(meantKey)) {
                    existingIdx = i;
                    break;
                }
            }
            if (existingIdx >= 0) {
                FixRecord old = out.get(existingIdx);
                out.set(existingIdx, new FixRecord(old.heard, trimmedMeant, old.count + 1, old.contradictions, nowMs));
            } else {
                out.add(new FixRecord(heardKey, trimmedMeant, 1, 0, nowMs));
            }
        }

        for (int i = 0; i < out.size(); i++) {
            FixRecord fix = out.get(i);
            if (!disabled.contains(fix.id()) && contradicts(edit, fix)) {
                out.set(i, new FixRecord(fix.heard, fix.meant, fix.count, fix.contradictions + 1, fix.lastAtMs));
            }
        }

        if (out.size() > MAX_RECORDS) {
            List<Integer> indices = new ArrayList<>(out.size());
            for (int i = 0; i < out.size(); i++) indices.add(i);
            indices.sort((a, b) -> {
                FixRecord ra = out.get(a), rb = out.get(b);
                int cmp = Integer.compare(ra.count, rb.count);
                return cmp != 0 ? cmp : Long.compare(ra.lastAtMs, rb.lastAtMs);
            });
            List<Integer> toDrop = new ArrayList<>(indices.subList(0, out.size() - MAX_RECORDS));
            toDrop.sort(Collections.reverseOrder());
            for (int idx : toDrop) out.remove(idx);
        }
        return out;
    }

    public static List<FixRecord> learned(List<FixRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        Map<String, Group> groups = new LinkedHashMap<>();
        for (FixRecord record : records) {
            String heardKey = phraseKey(record.heard), meantKey = phraseKey(record.meant);
            if (heardKey.isEmpty() || meantKey.isEmpty()
                    || tokenizeWords(heardKey).size() > MAX_PAIR_WORDS
                    || tokenizeWords(meantKey).size() > MAX_PAIR_WORDS) {
                continue;
            }
            Group group = groups.computeIfAbsent(
                    heardKey + " \u2192 " + meantKey, k -> new Group(heardKey, record.meant));
            group.count += record.count;
            group.contradictions += record.contradictions;
            group.lastAtMs = Math.max(group.lastAtMs, record.lastAtMs);
            if (hasUpperCase(record.meant)) group.meant = record.meant;
        }
        Map<String, Integer> meaningsPerHeard = new HashMap<>();
        for (Group g : groups.values()) {
            Integer prev = meaningsPerHeard.get(g.heard);
            meaningsPerHeard.put(g.heard, prev == null ? 1 : prev + 1);
        }
        List<FixRecord> result = new ArrayList<>();
        for (Group g : groups.values()) {
            Integer meaningCount = meaningsPerHeard.get(g.heard);
            if (g.count >= MINIMUM_COUNT && g.contradictions == 0
                    && meaningCount != null && meaningCount == 1) {
                result.add(new FixRecord(g.heard, g.meant, g.count, 0, g.lastAtMs));
            }
        }
        return result;
    }

    public static List<FixRecord> tracking(List<FixRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        List<FixRecord> result = new ArrayList<>();
        for (FixRecord r : records) {
            if (r.count > 0 && r.count < MINIMUM_COUNT && r.contradictions == 0) result.add(r);
        }
        result.sort((a, b) -> Long.compare(b.lastAtMs, a.lastAtMs));
        return result;
    }

    public static List<FixRecord> active(List<FixRecord> learnedFixes, Set<String> disabledIds) {
        if (learnedFixes == null || learnedFixes.isEmpty()) return Collections.emptyList();
        if (disabledIds == null || disabledIds.isEmpty()) return new ArrayList<>(learnedFixes);
        List<FixRecord> out = new ArrayList<>(learnedFixes.size());
        for (FixRecord fix : learnedFixes) {
            if (!disabledIds.contains(fix.id())) out.add(fix);
        }
        return out;
    }

    public static String apply(List<FixRecord> fixes, String text, Set<String> manualFindKeys) {
        if (fixes == null || fixes.isEmpty() || text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }
        Map<List<String>, String> table = new HashMap<>();
        int longest = 0;
        for (FixRecord fix : fixes) {
            if (manualFindKeys != null && manualFindKeys.contains(phraseKey(fix.heard))) continue;
            List<Word> heardWords = tokenizeWords(fix.heard);
            String meant = fix.meant == null ? "" : fix.meant.trim();
            if (heardWords.isEmpty() || heardWords.size() > MAX_PAIR_WORDS
                    || tokenizeWords(meant).size() > MAX_PAIR_WORDS || meant.isEmpty()) {
                continue;
            }
            List<String> keys = new ArrayList<>(heardWords.size());
            for (Word w : heardWords) keys.add(wordKey(w.text));
            if (!table.containsKey(keys)) {
                table.put(keys, meant);
                if (keys.size() > longest) longest = keys.size();
            }
        }
        if (table.isEmpty()) return text;
        List<Word> words = tokenizeWords(text);
        StringBuilder out = new StringBuilder(text.length());
        int copied = 0, index = 0;
        while (index < words.size()) {
            int matched = 0;
            for (int count = Math.min(longest, words.size() - index); count >= 1; count--) {
                List<Word> window = words.subList(index, index + count);
                if (!joinedBySpaces(window, text)) continue;
                List<String> keys = new ArrayList<>(count);
                for (Word w : window) keys.add(wordKey(w.text));
                String meant = table.get(keys);
                if (meant == null) continue;
                int start = window.get(0).start, end = window.get(count - 1).end;
                if (!isWordBounded(start, end, text)) continue;
                out.append(text, copied, start).append(matchCase(meant, text.substring(start, end)));
                copied = end;
                matched = count;
                break;
            }
            index += Math.max(1, matched);
        }
        return out.append(text, copied, text.length()).toString();
    }

    public static String apply(List<FixRecord> fixes, String text) {
        return apply(fixes, text, null);
    }

    // ---- Persistence ----

    private static SharedPreferences prefsOrNull(Context context) {
        return context == null ? null : RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
    }

    private static boolean writePref(Context context, String key, String value, String errorMsg) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) return false;
        synchronized (STORE_LOCK) {
            try {
                boolean ok = prefs.edit().putString(key, value).commit();
                invalidateActiveCacheLocked();
                return ok;
            } catch (Throwable err) {
                logWarningSafely(errorMsg, err);
                return false;
            }
        }
    }

    public static List<FixRecord> readRecords(Context context) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) return Collections.emptyList();
        synchronized (STORE_LOCK) {
            return parseRecordsJson(prefs.getString(PREF_KEY_LEARNED_FIXES_JSON, ""));
        }
    }

    public static boolean writeRecords(Context context, List<FixRecord> records) {
        return writePref(context, PREF_KEY_LEARNED_FIXES_JSON,
                serializeRecordsJson(records), "Failed to persist learned fixes");
    }

    public static Set<String> readDisabledIds(Context context) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) return Collections.emptySet();
        synchronized (STORE_LOCK) {
            return parseDisabledIdsJson(prefs.getString(PREF_KEY_LEARNED_FIXES_DISABLED_JSON, ""));
        }
    }

    public static boolean writeDisabledIds(Context context, Set<String> disabledIds) {
        return writePref(context, PREF_KEY_LEARNED_FIXES_DISABLED_JSON,
                serializeDisabledIdsJson(disabledIds), "Failed to persist disabled fixes");
    }

    public static List<FixRecord> readActiveFixes(Context context) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) return Collections.emptyList();
        synchronized (STORE_LOCK) {
            String recRaw = prefs.getString(PREF_KEY_LEARNED_FIXES_JSON, "");
            String disRaw = prefs.getString(PREF_KEY_LEARNED_FIXES_DISABLED_JSON, "");
            if (recRaw == null) recRaw = "";
            if (disRaw == null) disRaw = "";
            if (cachedActiveFixes != null && cachedActivePrefs == prefs
                    && recRaw.equals(cachedRecordsRaw) && disRaw.equals(cachedDisabledRaw)) {
                return cachedActiveFixes;
            }
            List<FixRecord> computed = Collections.unmodifiableList(
                    active(learned(parseRecordsJson(recRaw)), parseDisabledIdsJson(disRaw)));
            cachedActivePrefs = prefs;
            cachedRecordsRaw = recRaw;
            cachedDisabledRaw = disRaw;
            cachedActiveFixes = computed;
            return computed;
        }
    }

    public static RecordOutcome recordEdit(Context context, DictationEdit edit, long nowMs) {
        if (context == null || edit == null) {
            return new RecordOutcome(Collections.emptyList(), Collections.emptyList());
        }
        try {
            synchronized (STORE_LOCK) {
                List<FixRecord> before = readRecords(context);
                Set<String> disabled = readDisabledIds(context);
                Set<String> beforeActiveIds = new HashSet<>();
                for (FixRecord f : active(learned(before), disabled)) beforeActiveIds.add(f.id());
                List<FixRecord> merged = merge(before, edit, nowMs, disabled);
                writeRecords(context, merged);
                List<FixRecord> newlyLearned = new ArrayList<>();
                for (FixRecord f : active(learned(merged), disabled)) {
                    if (!beforeActiveIds.contains(f.id())) newlyLearned.add(f);
                }
                return new RecordOutcome(merged, newlyLearned);
            }
        } catch (Throwable err) {
            logWarningSafely("recordEdit failed; dropping this edit", err);
            return new RecordOutcome(Collections.emptyList(), Collections.emptyList());
        }
    }

    public static boolean setFixDisabled(Context context, String fixId, boolean disabledFlag) {
        if (context == null || fixId == null || fixId.trim().isEmpty()) return false;
        try {
            synchronized (STORE_LOCK) {
                LinkedHashSet<String> ids = new LinkedHashSet<>(readDisabledIds(context));
                if (disabledFlag) ids.add(fixId);
                else ids.remove(fixId);
                return writeDisabledIds(context, ids);
            }
        } catch (Throwable err) {
            logWarningSafely("setFixDisabled failed", err);
            return false;
        }
    }

    public static boolean promoteRecordNow(Context context, String fixId, long nowMs) {
        if (context == null || fixId == null || fixId.trim().isEmpty()) return false;
        try {
            synchronized (STORE_LOCK) {
                List<FixRecord> records = new ArrayList<>(readRecords(context));
                boolean changed = false;
                for (int i = 0; i < records.size(); i++) {
                    FixRecord r = records.get(i);
                    if (fixId.equals(r.id())) {
                        records.set(i, new FixRecord(r.heard, r.meant, Math.max(r.count, MINIMUM_COUNT), 0, nowMs));
                        changed = true;
                    }
                }
                if (changed) {
                    writeRecords(context, records);
                    setFixDisabled(context, fixId, false);
                }
                return changed;
            }
        } catch (Throwable err) {
            logWarningSafely("promoteRecordNow failed", err);
            return false;
        }
    }

    public static boolean deleteRecord(Context context, String fixId) {
        if (context == null || fixId == null || fixId.trim().isEmpty()) return false;
        try {
            synchronized (STORE_LOCK) {
                List<FixRecord> records = new ArrayList<>(readRecords(context));
                boolean removed = records.removeIf(r -> fixId.equals(r.id()));
                if (removed) {
                    writeRecords(context, records);
                    LinkedHashSet<String> ids = new LinkedHashSet<>(readDisabledIds(context));
                    if (ids.remove(fixId)) writeDisabledIds(context, ids);
                }
                return removed;
            }
        } catch (Throwable err) {
            logWarningSafely("deleteRecord failed", err);
            return false;
        }
    }

    public static boolean clearAll(Context context) {
        if (context == null) return false;
        try {
            synchronized (STORE_LOCK) {
                boolean a = writeRecords(context, Collections.emptyList());
                boolean b = writeDisabledIds(context, Collections.emptySet());
                return a && b;
            }
        } catch (Throwable err) {
            logWarningSafely("clearAll learned fixes failed", err);
            return false;
        }
    }

    public static String serializeRecordsJson(List<FixRecord> records) {
        JSONArray array = new JSONArray();
        if (records != null) {
            for (FixRecord r : records) {
                if (r == null || r.heard.isEmpty() || r.meant.isEmpty()) continue;
                try {
                    array.put(new JSONObject()
                            .put("heard", r.heard)
                            .put("meant", r.meant)
                            .put("count", r.count)
                            .put("contradictions", r.contradictions)
                            .put("lastAtMs", r.lastAtMs));
                } catch (Throwable ignored) {
                }
            }
        }
        return array.toString();
    }

    public static List<FixRecord> parseRecordsJson(String raw) {
        List<FixRecord> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;
                String heard = obj.optString("heard", ""), meant = obj.optString("meant", "");
                if (!heard.isEmpty() && !meant.isEmpty()) {
                    out.add(new FixRecord(heard, meant,
                            obj.optInt("count", 1), obj.optInt("contradictions", 0), obj.optLong("lastAtMs", 0L)));
                }
            }
        } catch (Throwable err) {
            logWarningSafely("Corrupt learned-fixes store; starting empty", err);
        }
        return out;
    }

    public static String serializeDisabledIdsJson(Set<String> disabledIds) {
        JSONArray array = new JSONArray();
        if (disabledIds != null) {
            for (String id : disabledIds) {
                if (id != null && !id.isEmpty()) array.put(id);
            }
        }
        return array.toString();
    }

    public static Set<String> parseDisabledIdsJson(String raw) {
        Set<String> out = new LinkedHashSet<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                String id = array.optString(i, "");
                if (!id.isEmpty()) out.add(id);
            }
        } catch (Throwable err) {
            logWarningSafely("Corrupt disabled-fixes store; starting empty", err);
        }
        return out;
    }

    // ---- Internal helpers ----

    private static final class Group {
        final String heard;
        String meant;
        int count, contradictions;
        long lastAtMs;

        Group(String heard, String meant) {
            this.heard = heard;
            this.meant = meant;
        }
    }

    private static final class HeardAlignment {
        private final List<String> heard;
        private final int[] sourceStart, sourceEnd;
        private final boolean[] same;

        HeardAlignment(List<String> heard, List<String> inserted) {
            this.heard = heard;
            int insSize = inserted.size();
            this.sourceStart = new int[insSize];
            this.sourceEnd = new int[insSize];
            this.same = new boolean[insSize];
            Arrays.fill(sourceStart, -1);
            Arrays.fill(sourceEnd, -1);

            int h = 0, i = 0;
            for (WordHunk hunk : wordDiffHunks(keysOf(heard), keysOf(inserted))) {
                while (i < hunk.newStart && h < hunk.oldStart) {
                    sourceStart[i] = h;
                    sourceEnd[i] = h + 1;
                    same[i] = true;
                    h++;
                    i++;
                }
                if (!hunk.isOldEmpty()) {
                    for (int k = hunk.newStart; k < hunk.newEnd && k < insSize; k++) {
                        sourceStart[k] = hunk.oldStart;
                        sourceEnd[k] = hunk.oldEnd;
                    }
                }
                h = hunk.oldEnd;
                i = hunk.newEnd;
            }
            while (i < insSize && h < heard.size()) {
                sourceStart[i] = h;
                sourceEnd[i] = h + 1;
                same[i] = true;
                h++;
                i++;
            }
        }

        String heardFor(int start, int end) {
            if (end <= start) return null;
            int lower = Integer.MAX_VALUE, upper = Integer.MIN_VALUE;
            for (int idx = start; idx < end; idx++) {
                if (idx < 0 || idx >= sourceStart.length || sourceStart[idx] < 0) return null;
                lower = Math.min(lower, sourceStart[idx]);
                upper = Math.max(upper, sourceEnd[idx]);
            }
            return (lower < 0 || upper > heard.size() || upper <= lower) ? null : joinSlice(heard, lower, upper);
        }

        List<List<String>> keptRuns(List<WordHunk> hunks, int insertedCount) {
            boolean[] touched = new boolean[insertedCount];
            for (WordHunk h : hunks) {
                for (int idx = Math.max(0, h.oldStart); idx < Math.min(insertedCount, h.oldEnd); idx++) {
                    touched[idx] = true;
                }
            }
            List<List<String>> runs = new ArrayList<>();
            List<String> run = new ArrayList<>();
            for (int idx = 0; idx < insertedCount; idx++) {
                if (!touched[idx] && same[idx] && sourceStart[idx] >= 0 && sourceStart[idx] < heard.size()) {
                    run.add(wordKey(heard.get(sourceStart[idx])));
                } else if (!run.isEmpty()) {
                    runs.add(run);
                    run = new ArrayList<>();
                }
            }
            if (!run.isEmpty()) runs.add(run);
            return runs;
        }
    }

    private static boolean contradicts(DictationEdit edit, FixRecord fix) {
        String heardKey = phraseKey(fix.heard), meantKey = phraseKey(fix.meant);
        List<String> heardRun = Arrays.asList(heardKey.split(" "));
        if (!heardKey.equals(meantKey) && !heardRun.isEmpty()) {
            for (List<String> keptRun : edit.keptHeard) {
                if (Collections.indexOfSubList(keptRun, heardRun) >= 0) return true;
            }
        }
        String fixMeantLetters = lettersOnly(fix.meant);
        for (EditPair pair : edit.pairs) {
            String pairHeard = phraseKey(pair.heard), pairInserted = phraseKey(pair.inserted);
            String pairMeant = phraseKey(pair.meant), pairMeantLetters = lettersOnly(pair.meant);
            boolean extended = pairMeantLetters.length() > fixMeantLetters.length()
                    && pairMeantLetters.startsWith(fixMeantLetters);
            boolean changedFix = pairHeard.equals(heardKey) && pairInserted.equals(meantKey)
                    && !pair.meant.equals(fix.meant) && !extended;
            boolean reversed = pairMeant.equals(heardKey) && !pairMeant.equals(meantKey)
                    && (pairInserted.equals(meantKey) || pairHeard.equals(meantKey));
            if (changedFix || reversed) return true;
        }
        return false;
    }

    private static boolean startsSentence(Word word, String text) {
        for (int i = word.start - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == '\n' || c == '\r') return true;
            if (Character.isWhitespace(c) || "\"\u201C\u201D'\u2018\u2019([".indexOf(c) >= 0) continue;
            return ".!?\u2026\u0964\u0965".indexOf(c) >= 0;
        }
        return true;
    }

    private static String normalizeSentenceCapital(String meant, boolean sentenceStart) {
        if (meant == null || meant.isEmpty() || !sentenceStart) return meant == null ? "" : meant;
        char first = meant.charAt(0);
        if (!Character.isUpperCase(first)) return meant;
        for (int i = 1; i < meant.length(); i++) {
            if (Character.isUpperCase(meant.charAt(i))) return meant;
        }
        List<Word> words = tokenizeWords(meant);
        if (!words.isEmpty() && I_FORMS.contains(wordKey(words.get(0).text))) return meant;
        return Character.toLowerCase(first) + meant.substring(1);
    }

    private static boolean joinedBySpaces(List<Word> window, String text) {
        for (int i = 1; i < window.size(); i++) {
            int gapStart = window.get(i - 1).end, gapEnd = window.get(i).start;
            if (gapEnd <= gapStart) return false;
            for (int p = gapStart; p < gapEnd; p++) {
                char c = text.charAt(p);
                if (c != ' ' && c != '\t') return false;
            }
        }
        return true;
    }

    private static boolean isWordBounded(int start, int end, String text) {
        if (start > 0) {
            char prev = text.charAt(start - 1);
            if (JOINERS.indexOf(prev) >= 0 || isCombiningMark(prev)) return false;
        }
        if (end >= text.length()) return true;
        char next = text.charAt(end);
        if (JOINERS.indexOf(next) < 0 && !isCombiningMark(next)) return true;
        if (next != '.') return false;
        if (end + 1 >= text.length()) return true;
        char following = text.charAt(end + 1);
        return Character.isWhitespace(following) || following == '.' || "\"\u201D\u2019')]".indexOf(following) >= 0;
    }

    private static String matchCase(String meant, String like) {
        StringBuilder letters = new StringBuilder();
        for (int i = 0; i < like.length(); i++) {
            char c = like.charAt(i);
            if (Character.isLetter(c)) letters.append(c);
        }
        String letterStr = letters.toString();
        if (letterStr.length() >= 2 && letterStr.equals(letterStr.toUpperCase(Locale.ROOT))
                && !letterStr.equals(letterStr.toLowerCase(Locale.ROOT))) {
            return meant.toUpperCase(Locale.ROOT);
        }
        if (hasUpperCase(meant)) return meant;
        for (int i = 0; i < like.length(); i++) {
            char c = like.charAt(i);
            if (Character.isLetter(c)) {
                return (Character.isUpperCase(c) && !meant.isEmpty())
                        ? Character.toUpperCase(meant.charAt(0)) + meant.substring(1) : meant;
            }
        }
        return meant;
    }

    private static boolean hasUpperCase(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isUpperCase(s.charAt(i))) return true;
        }
        return false;
    }

    private static List<String> textsOf(List<Word> words) {
        List<String> out = new ArrayList<>(words.size());
        for (Word w : words) out.add(w.text);
        return out;
    }

    private static List<String> keysOf(List<String> words) {
        List<String> out = new ArrayList<>(words.size());
        for (String w : words) out.add(wordKey(w));
        return out;
    }

    private static String joinSlice(List<String> words, int start, int end) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (i > start) sb.append(' ');
            sb.append(words.get(i));
        }
        return sb.toString();
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
        }
    }
}
