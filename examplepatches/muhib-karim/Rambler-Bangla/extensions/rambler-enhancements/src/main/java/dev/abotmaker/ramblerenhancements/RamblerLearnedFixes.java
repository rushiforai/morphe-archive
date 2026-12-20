package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.text.Normalizer;
import java.util.*;

/** Pure, fail-closed classifier/store for 1–3 word auto-learned correction pairs. */
public final class RamblerLearnedFixes {
    public static final String PREF_KEY_LEARNED_FIXES_JSON = "pref_rambler_learned_fixes_v1";
    public static final String PREF_KEY_LEARNED_FIXES_DISABLED_JSON = "pref_rambler_learned_fixes_disabled_v1";
    public static final int MAX_WORDS = 400, MAX_PAIR_WORDS = 3, MAX_RECORDS = 200, MINIMUM_COUNT = 2;
    private static final int MAX_LEVENSHTEIN_LEN = 128, MAX_DIFF_TOKENS = 128, MAX_DIFF_CELLS = 128 * 128;
    private static final String JOINERS = "-_/\\@#&+=~*.";
    private static final Set<String> I_FORMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("i", "i'm", "i'll", "i've", "i'd")));

    public static final class Word {
        public final String text;
        public final int start, end;
        public Word(String text, int start, int end) { this.text = text; this.start = start; this.end = end; }
    }

    public static final class WordHunk {
        public final int oldStart, oldEnd, newStart, newEnd;
        public WordHunk(int os, int oe, int ns, int ne) { oldStart = os; oldEnd = oe; newStart = ns; newEnd = ne; }
        public int oldCount() { return Math.max(0, oldEnd - oldStart); }
        public int newCount() { return Math.max(0, newEnd - newStart); }
        public boolean isOldEmpty() { return oldEnd <= oldStart; }
        public boolean isNewEmpty() { return newEnd <= newStart; }
    }

    public enum Outcome { KEPT, EDITED, REWRITTEN, UNDONE, DELETED, REDICTATED }

    public static final class EditPair {
        public final String heard, inserted, meant;
        public EditPair(String h, String i, String m) { heard = h == null ? "" : h; inserted = i == null ? "" : i; meant = m == null ? "" : m; }
    }

    public static final class DictationEdit {
        public final Outcome outcome;
        public final List<EditPair> pairs;
        public final int wordCount, changedWords;
        public final List<List<String>> keptHeard;
        public DictationEdit(Outcome o, List<EditPair> p, int wc, int cw, List<List<String>> kh) {
            outcome = o; pairs = p == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(p));
            wordCount = wc; changedWords = cw; keptHeard = kh == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(kh));
        }
        public boolean hasPairs() { return !pairs.isEmpty(); }
    }

    public static final class FixRecord {
        public final String heard, meant;
        public final int count, contradictions;
        public final long lastAtMs;
        public FixRecord(String h, String m, int c, int ct, long ts) {
            heard = trimOrEmpty(h); meant = trimOrEmpty(m); count = Math.max(1, c); contradictions = Math.max(0, ct); lastAtMs = Math.max(0L, ts);
        }
        public String id() { return fixId(heard, meant); }
    }

    public static final class RecordOutcome {
        public final List<FixRecord> mergedRecords, newlyLearned;
        public RecordOutcome(List<FixRecord> mr, List<FixRecord> nl) {
            mergedRecords = Collections.unmodifiableList(mr == null ? new ArrayList<>() : new ArrayList<>(mr));
            newlyLearned = Collections.unmodifiableList(nl == null ? new ArrayList<>() : new ArrayList<>(nl));
        }
    }

    private static final Object STORE_LOCK = new Object();
    private static SharedPreferences cachedActivePrefs;
    private static String cachedRecordsRaw, cachedDisabledRaw;
    private static List<FixRecord> cachedActiveFixes;

    private RamblerLearnedFixes() {}
    private static void invalidateActiveCacheLocked() { cachedActivePrefs = null; cachedRecordsRaw = cachedDisabledRaw = null; cachedActiveFixes = null; }
    private static String nfc(String s) { return Normalizer.normalize(s, Normalizer.Form.NFC); }

    public static List<Word> tokenizeWords(String text) {
        List<Word> words = new ArrayList<>();
        if (text == null || text.isEmpty()) return words;
        int ws = -1, len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            boolean hasNext = ws >= 0 && i + 1 < len;
            boolean join = (c == '\'' || c == '\u2019') && hasNext && Character.isLetter(text.charAt(i + 1));
            boolean zwJoin = (c == '\u200c' || c == '\u200d') && hasNext && (Character.isLetterOrDigit(text.charAt(i + 1)) || isCombiningMark(text.charAt(i + 1)));
            if (Character.isLetterOrDigit(c) || join || zwJoin || (isCombiningMark(c) && ws >= 0)) { if (ws < 0) ws = i; }
            else if (ws >= 0) { words.add(new Word(nfc(text.substring(ws, i)), ws, i)); ws = -1; }
        }
        if (ws >= 0) words.add(new Word(nfc(text.substring(ws)), ws, len));
        return words;
    }

    public static String wordKey(String w) { return w == null ? "" : nfc(w).toLowerCase(Locale.ROOT).replace('\u2019', '\''); }

    public static String phraseKey(String phrase) {
        List<Word> words = tokenizeWords(phrase);
        if (words.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.size(); i++) { if (i > 0) sb.append(' '); sb.append(wordKey(words.get(i).text)); }
        return sb.toString();
    }

    public static String lettersOnly(String text) {
        if (text == null || text.isEmpty()) return "";
        String lower = nfc(text).toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); i++) if (Character.isLetterOrDigit(lower.charAt(i))) sb.append(lower.charAt(i));
        return sb.toString();
    }

    public static boolean isCombiningMark(char c) {
        int t = Character.getType(c);
        return t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK || t == Character.ENCLOSING_MARK;
    }

    public static int levenshteinDistance(String a, String b) {
        if (a == null || a.isEmpty()) return b == null ? 0 : b.length();
        if (b == null || b.isEmpty()) return a.length();
        int origA = a.length(), origB = b.length(), n = Math.min(origA, MAX_LEVENSHTEIN_LEN), m = Math.min(origB, MAX_LEVENSHTEIN_LEN);
        int overflow = Math.max(0, Math.abs(origA - origB) - Math.abs(n - m));
        String r = a, c = b; if (m > n) { r = b; c = a; int tmp = n; n = m; m = tmp; }
        int[] prev = new int[m + 1], curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            curr[0] = i; char ca = r.charAt(i - 1);
            for (int j = 1; j <= m; j++) curr[j] = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + (ca == c.charAt(j - 1) ? 0 : 1));
            int[] sw = prev; prev = curr; curr = sw;
        }
        return prev[m] + overflow;
    }

    public static String fixId(String heard, String meant) { return phraseKey(heard) + " \u2192 " + phraseKey(meant); }

    public static List<WordHunk> wordDiffHunks(List<String> oldWords, List<String> newWords) {
        int os = oldWords.size(), ns = newWords.size(), prefix = 0, suffix = 0;
        while (prefix < os && prefix < ns && oldWords.get(prefix).equals(newWords.get(prefix))) prefix++;
        while (suffix < os - prefix && suffix < ns - prefix && oldWords.get(os - 1 - suffix).equals(newWords.get(ns - 1 - suffix))) suffix++;
        List<String> a = oldWords.subList(prefix, os - suffix), b = newWords.subList(prefix, ns - suffix);
        int n = a.size(), m = b.size();
        if (n == 0 && m == 0) return Collections.emptyList();
        if (n == 0 || m == 0 || n > MAX_DIFF_TOKENS || m > MAX_DIFF_TOKENS || (long) n * m > MAX_DIFF_CELLS) {
            return Collections.singletonList(new WordHunk(prefix, prefix + n, prefix, prefix + m));
        }
        int[][] tbl = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--) for (int j = m - 1; j >= 0; j--) tbl[i][j] = a.get(i).equals(b.get(j)) ? tbl[i + 1][j + 1] + 1 : Math.max(tbl[i + 1][j], tbl[i][j + 1]);
        List<WordHunk> hunks = new ArrayList<>();
        for (int i = 0, j = 0, openI = -1, openJ = -1; i <= n || j <= m; ) {
            if (i < n && j < m && a.get(i).equals(b.get(j))) {
                if (openI >= 0) { hunks.add(new WordHunk(prefix + openI, prefix + i, prefix + openJ, prefix + j)); openI = -1; }
                i++; j++;
            } else if (i < n || j < m) {
                if (openI < 0) { openI = i; openJ = j; }
                if (j >= m || (i < n && tbl[i + 1][j] >= tbl[i][j + 1])) i++; else j++;
            } else { if (openI >= 0) hunks.add(new WordHunk(prefix + openI, prefix + n, prefix + openJ, prefix + m)); break; }
        }
        return hunks;
    }

    public static DictationEdit classifyEdit(String heard, String inserted, String finalText, boolean undone) {
        List<Word> ins = tokenizeWords(inserted);
        if (ins.isEmpty() || ins.size() > MAX_WORDS) return null;
        List<String> insWords = textsOf(ins); List<Word> finalObjs = tokenizeWords(finalText);
        if (finalObjs.isEmpty()) return new DictationEdit(undone ? Outcome.UNDONE : Outcome.DELETED, Collections.emptyList(), ins.size(), ins.size(), Collections.emptyList());
        if (finalObjs.size() > MAX_WORDS * 2) return null;
        List<String> finalWords = textsOf(finalObjs);
        List<WordHunk> hunks = new ArrayList<>();
        for (WordHunk h : wordDiffHunks(insWords, finalWords)) if (!(h.isOldEmpty() && !h.isNewEmpty() && (h.oldStart == 0 || h.oldStart == insWords.size()))) hunks.add(h);
        HeardAlignment align = new HeardAlignment(resolveHeardWords(heard, insWords), insWords);
        if (hunks.isEmpty()) return new DictationEdit(Outcome.KEPT, Collections.emptyList(), ins.size(), 0, align.keptRuns(hunks, ins.size()));
        int changed = countChangedWords(hunks);
        if (changed > Math.max(1, ins.size() / 2)) return new DictationEdit(Outcome.REWRITTEN, Collections.emptyList(), ins.size(), changed, Collections.emptyList());
        return new DictationEdit(Outcome.EDITED, extractPairs(hunks, insWords, finalWords, finalObjs, finalText, align, startsUpper(insWords)),
                ins.size(), changed, align.keptRuns(hunks, ins.size()));
    }

    public static DictationEdit classifyRedictation(String prevHeard, String prevInserted, String nextInserted) {
        List<Word> oldObjs = tokenizeWords(prevInserted);
        if (oldObjs.isEmpty() || oldObjs.size() > MAX_WORDS) return null;
        List<String> oldWords = textsOf(oldObjs); List<Word> nextObjs = tokenizeWords(nextInserted);
        if (nextObjs.isEmpty() || nextObjs.size() > MAX_WORDS * 2) return new DictationEdit(Outcome.REDICTATED, Collections.emptyList(), oldObjs.size(), oldObjs.size(), Collections.emptyList());
        List<String> nextWords = textsOf(nextObjs); List<WordHunk> hunks = wordDiffHunks(keysOf(oldWords), keysOf(nextWords));
        int changed = countChangedWords(hunks);
        if (changed > Math.max(1, oldObjs.size() / 2)) return new DictationEdit(Outcome.REDICTATED, Collections.emptyList(), oldObjs.size(), changed, Collections.emptyList());
        HeardAlignment align = new HeardAlignment(resolveHeardWords(prevHeard, oldWords), oldWords);
        return new DictationEdit(Outcome.REDICTATED, extractPairs(hunks, oldWords, nextWords, nextObjs, nextInserted, align, startsUpper(nextWords)),
                oldObjs.size(), changed, Collections.emptyList());
    }

    private static List<String> resolveHeardWords(String heard, List<String> fallback) {
        List<String> w = (heard != null && !heard.isEmpty()) ? textsOf(tokenizeWords(heard)) : Collections.emptyList();
        return w.isEmpty() ? fallback : w;
    }
    private static int countChangedWords(List<WordHunk> hunks) { int c = 0; for (WordHunk h : hunks) c += Math.max(h.oldCount(), h.newCount()); return c; }
    private static boolean startsUpper(List<String> w) { return !w.isEmpty() && !w.get(0).isEmpty() && Character.isUpperCase(w.get(0).charAt(0)); }

    private static List<EditPair> extractPairs(List<WordHunk> hunks, List<String> oldWords, List<String> newWords,
            List<Word> newObjs, String newRaw, HeardAlignment align, boolean startsSent) {
        List<EditPair> pairs = new ArrayList<>();
        for (WordHunk h : hunks) {
            if (h.isOldEmpty() || h.isNewEmpty() || h.oldCount() > MAX_PAIR_WORDS || h.newCount() > MAX_PAIR_WORDS) continue;
            String ins = joinSlice(oldWords, h.oldStart, h.oldEnd), heard = align.heardFor(h.oldStart, h.oldEnd), meant = joinSlice(newWords, h.newStart, h.newEnd);
            if (heard == null) heard = ins;
            if (tokenizeWords(heard).size() > MAX_PAIR_WORDS || tokenizeWords(meant).size() > MAX_PAIR_WORDS || (!isPlausibleFix(ins, meant) && !isPlausibleFix(heard, meant))) continue;
            meant = normalizeSentenceCapital(meant, h.newStart == 0 ? startsSent : startsSentence(newObjs.get(h.newStart), newRaw));
            if (!meant.equals(ins)) pairs.add(new EditPair(heard, ins, meant));
        }
        return pairs;
    }

    public static boolean isPlausibleFix(String heard, String meant) {
        String a = lettersOnly(heard), b = lettersOnly(meant);
        return !a.isEmpty() && !b.isEmpty() && (a.equals(b) || levenshteinDistance(a, b) <= Math.max(2, Math.max(a.length(), b.length()) / 2));
    }

    public static List<FixRecord> merge(List<FixRecord> records, DictationEdit edit, long nowMs, Set<String> disabledIds) {
        List<FixRecord> out = new ArrayList<>(records == null ? Collections.emptyList() : records);
        if (edit == null) return out;
        Set<String> disabled = disabledIds == null ? Collections.emptySet() : disabledIds;
        for (EditPair p : edit.pairs) {
            String hk = phraseKey(p.heard), mk = phraseKey(p.meant), tm = p.meant.trim();
            if (hk.isEmpty() || mk.isEmpty() || tm.isEmpty() || tm.equals(p.heard) || (hk.equals(mk) && !hasUpperCase(tm))
                    || tokenizeWords(hk).size() > MAX_PAIR_WORDS || tokenizeWords(mk).size() > MAX_PAIR_WORDS) continue;
            int idx = -1;
            for (int i = 0; i < out.size(); i++) {
                FixRecord r = out.get(i);
                if (phraseKey(r.heard).equals(hk) && phraseKey(r.meant).equals(mk)) { idx = i; break; }
            }
            if (idx >= 0) { FixRecord old = out.get(idx); out.set(idx, new FixRecord(old.heard, tm, old.count + 1, old.contradictions, nowMs)); }
            else out.add(new FixRecord(hk, tm, 1, 0, nowMs));
        }
        for (int i = 0; i < out.size(); i++) {
            FixRecord f = out.get(i);
            if (!disabled.contains(f.id()) && contradicts(edit, f)) out.set(i, new FixRecord(f.heard, f.meant, f.count, f.contradictions + 1, f.lastAtMs));
        }
        if (out.size() > MAX_RECORDS) {
            List<Integer> idxList = new ArrayList<>(out.size());
            for (int i = 0; i < out.size(); i++) idxList.add(i);
            idxList.sort((a, b) -> {
                FixRecord ra = out.get(a), rb = out.get(b);
                int cmp = Integer.compare(ra.count, rb.count);
                return cmp != 0 ? cmp : Long.compare(ra.lastAtMs, rb.lastAtMs);
            });
            List<Integer> drop = new ArrayList<>(idxList.subList(0, out.size() - MAX_RECORDS));
            drop.sort(Collections.reverseOrder());
            for (int idx : drop) out.remove(idx);
        }
        return out;
    }

    public static List<FixRecord> learned(List<FixRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        Map<String, Group> groups = new LinkedHashMap<>();
        for (FixRecord r : records) {
            String hk = phraseKey(r.heard), mk = phraseKey(r.meant);
            if (hk.isEmpty() || mk.isEmpty() || tokenizeWords(hk).size() > MAX_PAIR_WORDS || tokenizeWords(mk).size() > MAX_PAIR_WORDS) continue;
            Group g = groups.computeIfAbsent(hk + " \u2192 " + mk, k -> new Group(hk, r.meant));
            g.count += r.count; g.contradictions += r.contradictions; g.lastAtMs = Math.max(g.lastAtMs, r.lastAtMs);
            if (hasUpperCase(r.meant)) g.meant = r.meant;
        }
        Map<String, Integer> counts = new HashMap<>();
        for (Group g : groups.values()) counts.merge(g.heard, 1, Integer::sum);
        List<FixRecord> res = new ArrayList<>();
        for (Group g : groups.values()) if (g.count >= MINIMUM_COUNT && g.contradictions == 0 && Integer.valueOf(1).equals(counts.get(g.heard))) res.add(new FixRecord(g.heard, g.meant, g.count, 0, g.lastAtMs));
        return res;
    }

    public static List<FixRecord> tracking(List<FixRecord> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        List<FixRecord> res = new ArrayList<>();
        for (FixRecord r : records) if (r.count > 0 && r.count < MINIMUM_COUNT && r.contradictions == 0) res.add(r);
        res.sort((a, b) -> Long.compare(b.lastAtMs, a.lastAtMs));
        return res;
    }

    public static List<FixRecord> active(List<FixRecord> learnedFixes, Set<String> disabledIds) {
        if (learnedFixes == null || learnedFixes.isEmpty()) return Collections.emptyList();
        if (disabledIds == null || disabledIds.isEmpty()) return new ArrayList<>(learnedFixes);
        List<FixRecord> out = new ArrayList<>(learnedFixes.size());
        for (FixRecord f : learnedFixes) if (!disabledIds.contains(f.id())) out.add(f);
        return out;
    }

    public static String apply(List<FixRecord> fixes, String text, Set<String> manualFindKeys) {
        if (fixes == null || fixes.isEmpty() || text == null || text.isEmpty()) return text == null ? "" : text;
        Map<List<String>, String> table = new HashMap<>(); int longest = 0;
        for (FixRecord f : fixes) {
            if (manualFindKeys != null && manualFindKeys.contains(phraseKey(f.heard))) continue;
            List<Word> hw = tokenizeWords(f.heard); String meant = trimOrEmpty(f.meant);
            if (hw.isEmpty() || hw.size() > MAX_PAIR_WORDS || tokenizeWords(meant).size() > MAX_PAIR_WORDS || meant.isEmpty()) continue;
            List<String> keys = new ArrayList<>(hw.size()); for (Word w : hw) keys.add(wordKey(w.text));
            if (!table.containsKey(keys)) { table.put(keys, meant); if (keys.size() > longest) longest = keys.size(); }
        }
        if (table.isEmpty()) return text;
        List<Word> words = tokenizeWords(text); StringBuilder out = new StringBuilder(text.length()); int copied = 0;
        for (int idx = 0; idx < words.size(); ) {
            int matched = 0;
            for (int c = Math.min(longest, words.size() - idx); c >= 1; c--) {
                List<Word> win = words.subList(idx, idx + c);
                if (!joinedBySpaces(win, text)) continue;
                List<String> keys = new ArrayList<>(c); for (Word w : win) keys.add(wordKey(w.text));
                String meant = table.get(keys);
                int s = win.get(0).start, e = win.get(c - 1).end;
                if (meant != null && isWordBounded(s, e, text)) { out.append(text, copied, s).append(matchCase(meant, text.substring(s, e))); copied = e; matched = c; break; }
            }
            idx += Math.max(1, matched);
        }
        return out.append(text, copied, text.length()).toString();
    }

    public static String apply(List<FixRecord> fixes, String text) { return apply(fixes, text, null); }
    private static SharedPreferences prefsOrNull(Context ctx) { return ctx == null ? null : preferencesCredentialOnlyOrNull(ctx); }

    private static boolean writePref(Context ctx, String key, String value, String errMsg) {
        SharedPreferences prefs = prefsOrNull(ctx);
        if (prefs == null) return false;
        synchronized (STORE_LOCK) { boolean ok = commitEdit(prefs, ed -> ed.putString(key, value), errMsg); invalidateActiveCacheLocked(); return ok; }
    }

    public static List<FixRecord> readRecords(Context ctx) {
        SharedPreferences prefs = prefsOrNull(ctx);
        if (prefs == null) return Collections.emptyList();
        synchronized (STORE_LOCK) { return parseRecordsJson(prefs.getString(PREF_KEY_LEARNED_FIXES_JSON, "")); }
    }
    public static boolean writeRecords(Context ctx, List<FixRecord> records) { return writePref(ctx, PREF_KEY_LEARNED_FIXES_JSON, serializeRecordsJson(records), "Failed to persist learned fixes"); }
    public static Set<String> readDisabledIds(Context ctx) {
        SharedPreferences prefs = prefsOrNull(ctx);
        if (prefs == null) return Collections.emptySet();
        synchronized (STORE_LOCK) { return parseDisabledIdsJson(prefs.getString(PREF_KEY_LEARNED_FIXES_DISABLED_JSON, "")); }
    }
    public static boolean writeDisabledIds(Context ctx, Set<String> ids) { return writePref(ctx, PREF_KEY_LEARNED_FIXES_DISABLED_JSON, serializeDisabledIdsJson(ids), "Failed to persist disabled fixes"); }

    public static List<FixRecord> readActiveFixes(Context ctx) {
        SharedPreferences prefs = prefsOrNull(ctx);
        if (prefs == null) return Collections.emptyList();
        synchronized (STORE_LOCK) {
            String recRaw = prefs.getString(PREF_KEY_LEARNED_FIXES_JSON, ""), disRaw = prefs.getString(PREF_KEY_LEARNED_FIXES_DISABLED_JSON, "");
            if (recRaw == null) recRaw = ""; if (disRaw == null) disRaw = "";
            if (cachedActiveFixes != null && cachedActivePrefs == prefs && recRaw.equals(cachedRecordsRaw) && disRaw.equals(cachedDisabledRaw)) return cachedActiveFixes;
            cachedActivePrefs = prefs; cachedRecordsRaw = recRaw; cachedDisabledRaw = disRaw;
            return cachedActiveFixes = Collections.unmodifiableList(active(learned(parseRecordsJson(recRaw)), parseDisabledIdsJson(disRaw)));
        }
    }

    public static RecordOutcome recordEdit(Context ctx, DictationEdit edit, long nowMs) {
        if (ctx == null || edit == null) return new RecordOutcome(Collections.emptyList(), Collections.emptyList());
        try {
            synchronized (STORE_LOCK) {
                List<FixRecord> before = readRecords(ctx); Set<String> disabled = readDisabledIds(ctx), beforeActive = new HashSet<>();
                for (FixRecord f : active(learned(before), disabled)) beforeActive.add(f.id());
                List<FixRecord> merged = merge(before, edit, nowMs, disabled);
                writeRecords(ctx, merged);
                List<FixRecord> newlyLearned = new ArrayList<>();
                for (FixRecord f : active(learned(merged), disabled)) if (!beforeActive.contains(f.id())) newlyLearned.add(f);
                return new RecordOutcome(merged, newlyLearned);
            }
        } catch (Throwable err) { warn("recordEdit failed; dropping this edit", err); return new RecordOutcome(Collections.emptyList(), Collections.emptyList()); }
    }

    public static boolean setFixDisabled(Context ctx, String fixId, boolean disabled) {
        if (ctx == null || isBlank(fixId)) return false;
        try { synchronized (STORE_LOCK) { LinkedHashSet<String> ids = new LinkedHashSet<>(readDisabledIds(ctx)); if (disabled) ids.add(fixId); else ids.remove(fixId); return writeDisabledIds(ctx, ids); } }
        catch (Throwable err) { warn("setFixDisabled failed", err); return false; }
    }

    public static boolean promoteRecordNow(Context ctx, String fixId, long nowMs) {
        if (ctx == null || isBlank(fixId)) return false;
        try {
            synchronized (STORE_LOCK) {
                List<FixRecord> records = new ArrayList<>(readRecords(ctx)); boolean changed = false;
                for (int i = 0; i < records.size(); i++) {
                    FixRecord r = records.get(i);
                    if (fixId.equals(r.id())) { records.set(i, new FixRecord(r.heard, r.meant, Math.max(r.count, MINIMUM_COUNT), 0, nowMs)); changed = true; }
                }
                if (changed) { writeRecords(ctx, records); setFixDisabled(ctx, fixId, false); }
                return changed;
            }
        } catch (Throwable err) { warn("promoteRecordNow failed", err); return false; }
    }

    public static boolean deleteRecord(Context ctx, String fixId) {
        if (ctx == null || isBlank(fixId)) return false;
        try {
            synchronized (STORE_LOCK) {
                List<FixRecord> records = new ArrayList<>(readRecords(ctx));
                boolean removed = records.removeIf(r -> fixId.equals(r.id()));
                if (removed) { writeRecords(ctx, records); LinkedHashSet<String> ids = new LinkedHashSet<>(readDisabledIds(ctx)); if (ids.remove(fixId)) writeDisabledIds(ctx, ids); }
                return removed;
            }
        } catch (Throwable err) { warn("deleteRecord failed", err); return false; }
    }

    public static boolean clearAll(Context ctx) {
        if (ctx == null) return false;
        try { synchronized (STORE_LOCK) { return writeRecords(ctx, Collections.emptyList()) && writeDisabledIds(ctx, Collections.emptySet()); } }
        catch (Throwable err) { warn("clearAll learned fixes failed", err); return false; }
    }

    public static String serializeRecordsJson(List<FixRecord> records) {
        return RamblerBackupManager.serializeJsonArray(records, r -> (r.heard.isEmpty() || r.meant.isEmpty()) ? null
                : new JSONObject().put("heard", r.heard).put("meant", r.meant).put("count", r.count).put("contradictions", r.contradictions).put("lastAtMs", r.lastAtMs));
    }

    public static List<FixRecord> parseRecordsJson(String raw) {
        return RamblerBackupManager.parseJsonArray(raw, "Corrupt learned-fixes store; starting empty", (obj, i) -> {
            String h = obj.optString("heard", ""), m = obj.optString("meant", "");
            return (!h.isEmpty() && !m.isEmpty()) ? new FixRecord(h, m, obj.optInt("count", 1), obj.optInt("contradictions", 0), obj.optLong("lastAtMs", 0L)) : null;
        });
    }

    public static String serializeDisabledIdsJson(Set<String> ids) {
        JSONArray arr = new JSONArray();
        if (ids != null) for (String id : ids) if (id != null && !id.isEmpty()) arr.put(id);
        return arr.toString();
    }

    public static Set<String> parseDisabledIdsJson(String raw) {
        Set<String> out = new LinkedHashSet<>();
        if (isBlank(raw)) return out;
        try { JSONArray arr = new JSONArray(raw); for (int i = 0; i < arr.length(); i++) { String id = arr.optString(i, ""); if (!id.isEmpty()) out.add(id); } }
        catch (Throwable err) { warn("Corrupt disabled-fixes store; starting empty", err); }
        return out;
    }

    private static final class Group {
        final String heard; String meant; int count, contradictions; long lastAtMs;
        Group(String h, String m) { heard = h; meant = m; }
    }

    private static final class HeardAlignment {
        private final List<String> heard; private final int[] srcStart, srcEnd; private final boolean[] same;
        HeardAlignment(List<String> heard, List<String> inserted) {
            this.heard = heard; int n = inserted.size(); srcStart = new int[n]; srcEnd = new int[n]; same = new boolean[n];
            Arrays.fill(srcStart, -1); Arrays.fill(srcEnd, -1);
            int h = 0, i = 0;
            for (WordHunk hunk : wordDiffHunks(keysOf(heard), keysOf(inserted))) {
                while (i < hunk.newStart && h < hunk.oldStart) { srcStart[i] = h; srcEnd[i] = h + 1; same[i] = true; h++; i++; }
                if (!hunk.isOldEmpty()) for (int k = hunk.newStart; k < hunk.newEnd && k < n; k++) { srcStart[k] = hunk.oldStart; srcEnd[k] = hunk.oldEnd; }
                h = hunk.oldEnd; i = hunk.newEnd;
            }
            while (i < n && h < heard.size()) { srcStart[i] = h; srcEnd[i] = h + 1; same[i] = true; h++; i++; }
        }
        String heardFor(int start, int end) {
            if (end <= start) return null;
            int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
            for (int idx = start; idx < end; idx++) { if (idx < 0 || idx >= srcStart.length || srcStart[idx] < 0) return null; lo = Math.min(lo, srcStart[idx]); hi = Math.max(hi, srcEnd[idx]); }
            return (lo < 0 || hi > heard.size() || hi <= lo) ? null : joinSlice(heard, lo, hi);
        }
        List<List<String>> keptRuns(List<WordHunk> hunks, int insertedCount) {
            boolean[] touched = new boolean[insertedCount];
            for (WordHunk h : hunks) for (int idx = Math.max(0, h.oldStart); idx < Math.min(insertedCount, h.oldEnd); idx++) touched[idx] = true;
            List<List<String>> runs = new ArrayList<>(); List<String> run = new ArrayList<>();
            for (int idx = 0; idx < insertedCount; idx++) {
                if (!touched[idx] && same[idx] && srcStart[idx] >= 0 && srcStart[idx] < heard.size()) run.add(wordKey(heard.get(srcStart[idx])));
                else if (!run.isEmpty()) { runs.add(run); run = new ArrayList<>(); }
            }
            if (!run.isEmpty()) runs.add(run);
            return runs;
        }
    }

    private static boolean contradicts(DictationEdit edit, FixRecord fix) {
        String hk = phraseKey(fix.heard), mk = phraseKey(fix.meant);
        List<String> heardRun = Arrays.asList(hk.split(" "));
        if (!hk.equals(mk) && !heardRun.isEmpty()) for (List<String> keptRun : edit.keptHeard) if (Collections.indexOfSubList(keptRun, heardRun) >= 0) return true;
        String fixMeantLetters = lettersOnly(fix.meant);
        for (EditPair p : edit.pairs) {
            String ph = phraseKey(p.heard), pi = phraseKey(p.inserted), pm = phraseKey(p.meant), pml = lettersOnly(p.meant);
            boolean extended = pml.length() > fixMeantLetters.length() && pml.startsWith(fixMeantLetters);
            if ((ph.equals(hk) && pi.equals(mk) && !p.meant.equals(fix.meant) && !extended) || (pm.equals(hk) && !pm.equals(mk) && (pi.equals(mk) || ph.equals(mk)))) return true;
        }
        return false;
    }

    private static boolean startsSentence(Word word, String text) {
        for (int i = word.start - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == '\n' || c == '\r') return true;
            if (!Character.isWhitespace(c) && "\"\u201C\u201D'\u2018\u2019([".indexOf(c) < 0) return ".!?\u2026\u0964\u0965".indexOf(c) >= 0;
        }
        return true;
    }

    private static String normalizeSentenceCapital(String meant, boolean sentenceStart) {
        if (meant == null || meant.isEmpty() || !sentenceStart) return meant == null ? "" : meant;
        char f = meant.charAt(0);
        if (!Character.isUpperCase(f)) return meant;
        for (int i = 1; i < meant.length(); i++) if (Character.isUpperCase(meant.charAt(i))) return meant;
        List<Word> words = tokenizeWords(meant);
        return (!words.isEmpty() && I_FORMS.contains(wordKey(words.get(0).text))) ? meant : Character.toLowerCase(f) + meant.substring(1);
    }

    private static boolean joinedBySpaces(List<Word> win, String text) {
        for (int i = 1; i < win.size(); i++) {
            int s = win.get(i - 1).end, e = win.get(i).start; if (e <= s) return false;
            for (int p = s; p < e; p++) if (text.charAt(p) != ' ' && text.charAt(p) != '\t') return false;
        }
        return true;
    }

    private static boolean isWordBounded(int start, int end, String text) {
        if (start > 0 && (JOINERS.indexOf(text.charAt(start - 1)) >= 0 || isCombiningMark(text.charAt(start - 1)))) return false;
        if (end >= text.length()) return true;
        char next = text.charAt(end);
        if (JOINERS.indexOf(next) < 0 && !isCombiningMark(next)) return true;
        if (next != '.') return false;
        if (end + 1 >= text.length()) return true;
        char f = text.charAt(end + 1);
        return Character.isWhitespace(f) || f == '.' || "\"\u201D\u2019')]".indexOf(f) >= 0;
    }

    private static String matchCase(String meant, String like) {
        StringBuilder letters = new StringBuilder();
        for (int i = 0; i < like.length(); i++) if (Character.isLetter(like.charAt(i))) letters.append(like.charAt(i));
        String ls = letters.toString();
        if (ls.length() >= 2 && ls.equals(ls.toUpperCase(Locale.ROOT)) && !ls.equals(ls.toLowerCase(Locale.ROOT))) return meant.toUpperCase(Locale.ROOT);
        if (hasUpperCase(meant)) return meant;
        for (int i = 0; i < like.length(); i++) {
            char c = like.charAt(i);
            if (Character.isLetter(c)) return (Character.isUpperCase(c) && !meant.isEmpty()) ? Character.toUpperCase(meant.charAt(0)) + meant.substring(1) : meant;
        }
        return meant;
    }

    private static boolean hasUpperCase(String s) { if (s != null) for (int i = 0; i < s.length(); i++) if (Character.isUpperCase(s.charAt(i))) return true; return false; }
    private static List<String> textsOf(List<Word> words) { List<String> out = new ArrayList<>(words.size()); for (Word w : words) out.add(w.text); return out; }
    private static List<String> keysOf(List<String> words) { List<String> out = new ArrayList<>(words.size()); for (String w : words) out.add(wordKey(w)); return out; }
    private static String joinSlice(List<String> words, int start, int end) { StringBuilder sb = new StringBuilder(); for (int i = start; i < end; i++) { if (i > start) sb.append(' '); sb.append(words.get(i)); } return sb.toString(); }
}
