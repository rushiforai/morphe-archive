package dev.srwi.gintype.extension.multiglide;

import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.WordCandidate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Pure-JVM tracker that retains a bounded ringbuffer of recent MultiGlide decodes and emits
 * {@link CorrectionEvent}s when the user corrects a decoded word via the top bar or Backspace.
 */
public final class MultiGlideCorrectionTracker {

    static final int MAX_RECENT_WORDS = 20;
    static final int MAX_TOP_CANDIDATES = 10;
    static final int ANCHOR_MAX_CHARS = 64;
    static final long CONTINUATION_MERGE_WINDOW_MS = 15_000L;
    static final long PENDING_EXPIRY_MS = 20_000L;

    public enum Method {
        TOPBAR_CANDIDATE("topbar_candidate"),
        TOPBAR_HISTORY_WHEEL("topbar_history_wheel"),
        TOPBAR_SELECT_REWRITE("topbar_select_rewrite"),
        BACKSPACE_WHOLE_WORD("backspace_whole_word"),
        BACKSPACE_PARTIAL_EDIT("backspace_partial_edit");

        public final String wireName;

        Method(String wireName) {
            this.wireName = wireName;
        }
    }

    public interface Listener {
        void onCorrection(CorrectionEvent event);
    }

    public static final class DecodedWordRecord {
        public final long tsMs;
        public final int geomHash;
        public final MultiGlideGeometry geometry;
        public final boolean fromNativeLayout;
        public final int kbWidth;
        public final int kbHeight;
        public final String lang;
        public final List<String> activeLangs;
        public final String word;
        public final boolean capitalizeFirst;
        public final String capsMode;
        public final String prevWord;
        public final List<String> contextWords;
        public final String preWordBaseline;
        public final int beamWidth;
        public final float geoExponent;
        public final float freqWeightFloor;
        public final float beamFreqWeight;
        public final List<MultiGlideInputToken> tokens;
        public final List<WordCandidate> topCandidates;
        boolean corrected;

        public DecodedWordRecord(
                long tsMs,
                int geomHash,
                MultiGlideGeometry geometry,
                boolean fromNativeLayout,
                int kbWidth,
                int kbHeight,
                String lang,
                List<String> activeLangs,
                String word,
                boolean capitalizeFirst,
                String capsMode,
                String prevWord,
                List<String> contextWords,
                String preWordBaseline,
                int beamWidth,
                float geoExponent,
                float freqWeightFloor,
                float beamFreqWeight,
                List<MultiGlideInputToken> tokens,
                List<WordCandidate> topCandidates
        ) {
            this.tsMs = tsMs;
            this.geomHash = geomHash;
            this.geometry = geometry;
            this.fromNativeLayout = fromNativeLayout;
            this.kbWidth = kbWidth;
            this.kbHeight = kbHeight;
            this.lang = lang;
            this.activeLangs = activeLangs != null
                    ? Collections.unmodifiableList(new ArrayList<>(activeLangs))
                    : Collections.emptyList();
            this.word = word;
            this.capitalizeFirst = capitalizeFirst;
            this.capsMode = capsMode != null ? capsMode : "AUTO";
            this.prevWord = prevWord;
            this.contextWords = contextWords != null
                    ? Collections.unmodifiableList(new ArrayList<>(contextWords))
                    : Collections.emptyList();
            this.preWordBaseline = tail(preWordBaseline != null ? preWordBaseline : "", ANCHOR_MAX_CHARS);
            this.beamWidth = beamWidth;
            this.geoExponent = geoExponent;
            this.freqWeightFloor = freqWeightFloor;
            this.beamFreqWeight = beamFreqWeight;
            this.tokens = tokens != null
                    ? Collections.unmodifiableList(new ArrayList<>(tokens))
                    : Collections.emptyList();
            if (topCandidates != null && !topCandidates.isEmpty()) {
                int limit = Math.min(MAX_TOP_CANDIDATES, topCandidates.size());
                this.topCandidates = Collections.unmodifiableList(
                        new ArrayList<>(topCandidates.subList(0, limit)));
            } else {
                this.topCandidates = Collections.emptyList();
            }
            this.corrected = false;
        }
    }

    public static final class CorrectionEvent {
        public final DecodedWordRecord original;
        public final String correctedWord;
        public final Method method;
        public final long correctionTsMs;
        public final long delayMs;
        public final int correctedRank;

        public CorrectionEvent(
                DecodedWordRecord original,
                String correctedWord,
                Method method,
                long correctionTsMs
        ) {
            this.original = original;
            this.correctedWord = correctedWord;
            this.method = method;
            this.correctionTsMs = correctionTsMs;
            this.delayMs = Math.max(0L, correctionTsMs - original.tsMs);
            this.correctedRank = findCandidateRank(original.topCandidates, correctedWord);
        }

        private static int findCandidateRank(List<WordCandidate> candidates, String word) {
            if (candidates == null || word == null) return -1;
            for (int i = 0; i < candidates.size(); i++) {
                WordCandidate c = candidates.get(i);
                if (c != null && c.word != null && c.word.equalsIgnoreCase(word)) {
                    return i + 1;
                }
            }
            return -1;
        }
    }

    private static final class PendingCorrection {
        final DecodedWordRecord original;
        Method method;
        final String anchorBefore;
        final String anchorAfter;
        final long startedMs;
        int minRemainingLen;

        PendingCorrection(
                DecodedWordRecord original,
                Method method,
                String anchorBefore,
                String anchorAfter,
                long startedMs,
                int minRemainingLen
        ) {
            this.original = original;
            this.method = method;
            this.anchorBefore = tail(anchorBefore != null ? anchorBefore : "", ANCHOR_MAX_CHARS);
            this.anchorAfter = anchorAfter != null ? head(anchorAfter, ANCHOR_MAX_CHARS) : null;
            this.startedMs = startedMs;
            this.minRemainingLen = minRemainingLen;
        }
    }

    private final ArrayDeque<DecodedWordRecord> recentWords = new ArrayDeque<>(MAX_RECENT_WORDS);
    private PendingCorrection pendingCorrection = null;

    public void clear() {
        recentWords.clear();
        pendingCorrection = null;
    }

    public void onWordDecoded(DecodedWordRecord record, long nowMs) {
        if (record == null || record.word == null || record.word.isEmpty()) return;
        expirePendingIfStale(nowMs);
        if (pendingCorrection != null) {
            // Do not overwrite the original word or pollute the ringbuffer while the user is
            // actively composing a replacement for a pending correction.
            return;
        }
        DecodedWordRecord latest = recentWords.peekLast();
        if (latest != null
                && !latest.corrected
                && latest.preWordBaseline.equals(record.preWordBaseline)
                && (record.tsMs - latest.tsMs) >= 0L
                && (record.tsMs - latest.tsMs) <= CONTINUATION_MERGE_WINDOW_MS) {
            recentWords.removeLast();
        }
        if (recentWords.size() >= MAX_RECENT_WORDS) {
            recentWords.removeFirst();
        }
        recentWords.addLast(record);
    }

    public void onTopBarCandidateSelected(String chosenWord, long nowMs, Listener listener) {
        if (chosenWord == null || chosenWord.isEmpty()) return;
        expirePendingIfStale(nowMs);
        DecodedWordRecord latest = recentWords.peekLast();
        if (latest == null || latest.corrected || chosenWord.equalsIgnoreCase(latest.word)) {
            return;
        }
        latest.corrected = true;
        pendingCorrection = null;
        if (listener != null) {
            listener.onCorrection(
                    new CorrectionEvent(latest, chosenWord, Method.TOPBAR_CANDIDATE, nowMs));
        }
    }

    public void onTopBarHistoryWordReplaced(
            String oldWord, String newWord, long nowMs, Listener listener) {
        if (oldWord == null || oldWord.isEmpty() || newWord == null || newWord.isEmpty()) return;
        if (oldWord.equalsIgnoreCase(newWord)) return;
        expirePendingIfStale(nowMs);
        DecodedWordRecord match = findLatestUncorrectedByWord(oldWord);
        if (match == null) return;
        match.corrected = true;
        if (pendingCorrection != null && pendingCorrection.original == match) {
            pendingCorrection = null;
        }
        if (listener != null) {
            listener.onCorrection(
                    new CorrectionEvent(match, newWord, Method.TOPBAR_HISTORY_WHEEL, nowMs));
        }
    }

    public void onTopBarWordSelectedForEdit(
            String selectedWord,
            String textBeforeSelection,
            String textAfterSelection,
            long nowMs
    ) {
        if (selectedWord == null || selectedWord.isEmpty()) return;
        expirePendingIfStale(nowMs);
        DecodedWordRecord match = findLatestUncorrectedByWord(selectedWord);
        if (match == null) return;
        pendingCorrection = new PendingCorrection(
                match,
                Method.TOPBAR_SELECT_REWRITE,
                textBeforeSelection,
                textAfterSelection,
                nowMs,
                0);
    }

    public void onWholeWordBackspaceDeleted(long nowMs) {
        expirePendingIfStale(nowMs);
        DecodedWordRecord latest = recentWords.peekLast();
        if (latest == null || latest.corrected) return;
        pendingCorrection = new PendingCorrection(
                latest,
                Method.BACKSPACE_WHOLE_WORD,
                latest.preWordBaseline,
                null,
                nowMs,
                0);
    }

    public void onBackspaceEditorSnapshot(String textBeforeCursor, long nowMs) {
        if (textBeforeCursor == null) return;
        expirePendingIfStale(nowMs);
        if (pendingCorrection != null) {
            if (pendingCorrection.method == Method.TOPBAR_SELECT_REWRITE) {
                return;
            }
            String suffix = extractSuffixAfterAnchor(textBeforeCursor, pendingCorrection.anchorBefore);
            if (suffix == null) {
                pendingCorrection = null;
                return;
            }
            if (suffix.isEmpty()) {
                pendingCorrection.method = Method.BACKSPACE_WHOLE_WORD;
                pendingCorrection.minRemainingLen = 0;
            } else if (suffix.length() < pendingCorrection.minRemainingLen) {
                pendingCorrection.minRemainingLen = suffix.length();
            }
            return;
        }

        DecodedWordRecord latest = recentWords.peekLast();
        if (latest == null || latest.corrected) return;
        String suffix = extractSuffixAfterAnchor(textBeforeCursor, latest.preWordBaseline);
        if (suffix == null) return;
        if (suffix.isEmpty()) {
            pendingCorrection = new PendingCorrection(
                    latest, Method.BACKSPACE_WHOLE_WORD, latest.preWordBaseline, null, nowMs, 0);
        } else if (suffix.length() < latest.word.length()
                && startsWithIgnoreCase(latest.word, suffix)) {
            // Strict non-empty prefix (e.g. "backfill" -> "back") arms partial edit.
            // Equal length ("Seiten " -> "Seiten" for MG-13 compound attachment) does NOT arm.
            pendingCorrection = new PendingCorrection(
                    latest,
                    Method.BACKSPACE_PARTIAL_EDIT,
                    latest.preWordBaseline,
                    null,
                    nowMs,
                    suffix.length());
        }
    }

    public void onEditorStateObserved(
            String textBeforeCursor,
            String textAfterCursor,
            boolean isDelimiterOrCommit,
            long nowMs,
            Listener listener
    ) {
        expirePendingIfStale(nowMs);
        if (pendingCorrection == null) return;

        String suffix = textBeforeCursor != null
                ? extractSuffixAfterAnchor(textBeforeCursor, pendingCorrection.anchorBefore)
                : null;
        if (suffix == null) {
            if (isDelimiterOrCommit) {
                pendingCorrection = null;
            }
            return;
        }

        if (!isDelimiterOrCommit) {
            if (pendingCorrection.method != Method.TOPBAR_SELECT_REWRITE) {
                if (suffix.isEmpty()) {
                    pendingCorrection.method = Method.BACKSPACE_WHOLE_WORD;
                    pendingCorrection.minRemainingLen = 0;
                } else if (suffix.length() < pendingCorrection.minRemainingLen) {
                    pendingCorrection.minRemainingLen = suffix.length();
                }
            }
            return;
        }

        PendingCorrection active = pendingCorrection;
        pendingCorrection = null;

        if (active.method == Method.TOPBAR_SELECT_REWRITE
                && active.anchorAfter != null
                && !active.anchorAfter.isEmpty()
                && textAfterCursor != null
                && !matchesAfterAnchor(textAfterCursor, active.anchorAfter)) {
            return;
        }

        String replacement = extractReplacementWord(suffix);
        if (replacement.isEmpty() || containsWhitespace(replacement) || !containsLetter(replacement)) {
            return;
        }
        if (replacement.equalsIgnoreCase(active.original.word)) {
            return;
        }

        active.original.corrected = true;
        if (listener != null) {
            listener.onCorrection(
                    new CorrectionEvent(active.original, replacement, active.method, nowMs));
        }
    }

    public boolean hasPendingCorrection() {
        return pendingCorrection != null;
    }

    public int recentWordCount() {
        return recentWords.size();
    }

    /**
     * Strips the trailing {@code decodedWord} (and an optional trailing space) from
     * {@code textBeforeCursor} to recover the exact pre-word baseline anchor.
     */
    public static String computePreWordBaseline(String textBeforeCursor, String decodedWord) {
        if (textBeforeCursor == null) return "";
        if (decodedWord == null || decodedWord.isEmpty()) {
            return tail(textBeforeCursor, ANCHOR_MAX_CHARS);
        }
        int end = textBeforeCursor.length();
        if (end > 0 && textBeforeCursor.charAt(end - 1) == ' ') {
            end--;
        }
        int wordLen = decodedWord.length();
        if (end >= wordLen
                && textBeforeCursor.regionMatches(true, end - wordLen, decodedWord, 0, wordLen)) {
            return tail(textBeforeCursor.substring(0, end - wordLen), ANCHOR_MAX_CHARS);
        }
        return tail(textBeforeCursor, ANCHOR_MAX_CHARS);
    }

    private void expirePendingIfStale(long nowMs) {
        if (pendingCorrection != null && (nowMs - pendingCorrection.startedMs) > PENDING_EXPIRY_MS) {
            pendingCorrection = null;
        }
    }

    private DecodedWordRecord findLatestUncorrectedByWord(String word) {
        Iterator<DecodedWordRecord> it = recentWords.descendingIterator();
        while (it.hasNext()) {
            DecodedWordRecord rec = it.next();
            if (!rec.corrected && rec.word != null && rec.word.equalsIgnoreCase(word)) {
                return rec;
            }
        }
        return null;
    }

    static String extractSuffixAfterAnchor(String textBeforeCursor, String anchorBefore) {
        if (textBeforeCursor == null) return null;
        if (anchorBefore == null || anchorBefore.isEmpty()) {
            return textBeforeCursor;
        }
        if (textBeforeCursor.endsWith(anchorBefore)) {
            return "";
        }
        int idx = textBeforeCursor.lastIndexOf(anchorBefore);
        if (idx >= 0) {
            return textBeforeCursor.substring(idx + anchorBefore.length());
        }
        // Fallback when textBeforeCursor was truncated at the start by InputConnection windowing:
        // match the longest suffix of anchorBefore at the start of textBeforeCursor? No, if
        // anchorBefore is <= 64 chars and InputConnection returns >= 256 chars, lastIndexOf
        // succeeds unless the user deleted before anchorBefore.
        return null;
    }

    private static boolean matchesAfterAnchor(String textAfterCursor, String anchorAfter) {
        if (textAfterCursor.startsWith(anchorAfter)) return true;
        String trimmedCurrent = trimLeadingSpaces(textAfterCursor);
        String trimmedAnchor = trimLeadingSpaces(anchorAfter);
        return !trimmedAnchor.isEmpty() && trimmedCurrent.startsWith(trimmedAnchor);
    }

    private static String trimLeadingSpaces(String s) {
        int i = 0;
        while (i < s.length() && s.charAt(i) == ' ') {
            i++;
        }
        return s.substring(i);
    }

    private static String extractReplacementWord(String rawSuffix) {
        if (rawSuffix == null) return "";
        int start = 0;
        int end = rawSuffix.length();
        while (start < end && Character.isWhitespace(rawSuffix.charAt(start))) {
            start++;
        }
        while (end > start) {
            char c = rawSuffix.charAt(end - 1);
            if (Character.isWhitespace(c) || isTrailingDelimiterPunctuation(c)) {
                end--;
            } else {
                break;
            }
        }
        return rawSuffix.substring(start, end);
    }

    private static boolean isTrailingDelimiterPunctuation(char c) {
        return c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':'
                || c == ')' || c == ']' || c == '}' || c == '\u00bb' || c == '\u2026'
                || c == '"' || c == '\'';
    }

    private static boolean containsWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean containsLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetter(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean startsWithIgnoreCase(String value, String prefix) {
        if (value == null || prefix == null || prefix.length() > value.length()) {
            return false;
        }
        return value.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static String tail(String s, int maxChars) {
        if (s == null) return "";
        return s.length() <= maxChars ? s : s.substring(s.length() - maxChars);
    }

    private static String head(String s, int maxChars) {
        if (s == null) return "";
        return s.length() <= maxChars ? s : s.substring(0, maxChars);
    }

    public static List<String> extractRecentContextWords(String baselineBeforeText, int maxWords) {
        if (baselineBeforeText == null || baselineBeforeText.isEmpty() || maxWords <= 0) {
            return Collections.emptyList();
        }
        List<String> words = new ArrayList<>();
        int end = baselineBeforeText.length();
        while (end > 0 && words.size() < maxWords) {
            while (end > 0 && !Character.isLetterOrDigit(baselineBeforeText.charAt(end - 1))) {
                end--;
            }
            if (end <= 0) break;
            int start = end;
            while (start > 0 && (Character.isLetterOrDigit(baselineBeforeText.charAt(start - 1))
                    || baselineBeforeText.charAt(start - 1) == '\''
                    || baselineBeforeText.charAt(start - 1) == '-')) {
                start--;
            }
            String token = baselineBeforeText.substring(start, end);
            if (!token.isEmpty()) {
                words.add(0, token.toLowerCase(Locale.ROOT));
            }
            end = start;
        }
        return words;
    }
}
