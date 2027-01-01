// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Top-level Meltype Japanese/English automatic segmenter.
 * Ported from Meltype's CompositionDetector.
 */
public final class CompositionDetector {
    private static final Pattern DOTTED_LETTERS = Pattern.compile("^(?:[A-Za-z]\\.)+[A-Za-z]\\.?$");
    private static final Pattern DOLLAR_NAME = Pattern.compile("^[A-Za-z]+(?:\\$[A-Za-z]*)+$");

    public final WordJudge words;
    public final ReadingLattice lattice;

    public CompositionDetector(DictionaryLoader loader) {
        RomajiDetector romaji = new RomajiDetector();
        JapaneseLexicon lexicon = new JapaneseLexicon(loader);
        this.words = new WordJudge(loader, romaji, lexicon);
        this.lattice = new ReadingLattice(this.words);
    }

    public RomajiDetector romaji() {
        return words.romaji;
    }

    public ProperNouns properNouns() {
        return words.properNouns;
    }

    public JapaneseLexicon lexicon() {
        return words.lexicon;
    }

    public List<ReadingLattice.CompositionSegment> segmentRaw(
        LanguageMemory.View learning,
        String raw,
        boolean isFinal,
        Boolean precedingEnglish,
        Boolean followingEnglish,
        boolean englishSentence,
        boolean englishNameContext,
        boolean manual,
        boolean autoCanonical
    ) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();

        // Registered in Panta with these letters for its reading (obsidian -> Obsidian): English, so
        // that the word is among the candidates, unless the user made it Japanese since.
        String small = Chars.toLowerAscii(raw);
        if (!manual && words.isUserSpelled(small) && !Boolean.FALSE.equals(learning.get(small))) {
            return Collections.singletonList(new ReadingLattice.CompositionSegment(true, "", raw));
        }

        // User dictionary shortcut protection (e.g. Gboard personal dict "masa" -> email):
        // keep as Japanese so Mozc surfaces the user's registered shortcut candidate.
        if (!manual && words.isUserShortcutKey(Chars.toLowerAscii(raw))) {
            RomajiDetector.TokenizedInput tok = words.romaji.tokenize(raw, isFinal);
            StringBuilder kana = new StringBuilder();
            for (RomajiDetector.CompositionUnit u : tok.units) kana.append(u.kana);
            if (!tok.pending.isEmpty()) {
                kana.append(words.romaji.convertLenient(Chars.toLowerAscii(tok.pending), isFinal));
            }
            return Collections.singletonList(new ReadingLattice.CompositionSegment(false, kana.toString(), raw));
        }

        // English name introduction ("My name is Tanaka"): keep ASCII unless explicitly learned Japanese
        if (!manual && englishNameContext && !Boolean.FALSE.equals(followingEnglish)
            && Chars.allAsciiLetters(raw) && !Boolean.FALSE.equals(learning.get(Chars.toLowerAscii(raw)))) {
            return Collections.singletonList(new ReadingLattice.CompositionSegment(true, "", raw));
        }

        RomajiDetector.TokenizedInput tok = words.romaji.tokenize(raw, isFinal);
        boolean punctuateAfterEnglish = !(Boolean.TRUE.equals(precedingEnglish) && englishSentence);
        List<ReadingLattice.CompositionSegment> segs = segmentAlternatives(
            learning, tok.units, tok.pending, precedingEnglish, followingEnglish,
            manual, englishSentence, false, punctuateAfterEnglish, true, 1
        ).get(0);

        if (!autoCanonical) return segs;
        return applyAutoCanonical(segs);
    }

    /**
     * Bridge-oriented segmentation for Panta's live-conversion engine:
     * 1) Merges adjacent English spans (e.g. EN:goo + EN:g -> EN:goog).
     * 2) While typing (isFinal == false), collapses a trailing pure-pending lowercase romaji
     *    consonant (e.g. "k", "ky", "h", "s" in "kyouh", "kyouhakensak") that is not an English
     *    dictionary word back into Japanese pending so pure Japanese typing stays on the native
     *    Mozc live-conversion fast path with zero flicker.
     */
    public List<ReadingLattice.CompositionSegment> segmentForBridge(
        LanguageMemory.View learning,
        String raw,
        boolean isFinal,
        Boolean precedingEnglish,
        Boolean followingEnglish,
        boolean englishSentence,
        boolean englishNameContext,
        boolean manual,
        boolean autoCanonical
    ) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        RomajiDetector.TokenizedInput tok = words.romaji.tokenize(raw, isFinal);
        List<ReadingLattice.CompositionSegment> rawSegs = segmentRaw(
            learning, raw, isFinal, precedingEnglish, followingEnglish,
            englishSentence, englishNameContext, manual, false);
        if (rawSegs.isEmpty()) return rawSegs;

        // 1. Merge adjacent English segments (keeping raw concatenation intact)
        List<ReadingLattice.CompositionSegment> merged = new ArrayList<>(rawSegs.size());
        for (ReadingLattice.CompositionSegment s : rawSegs) {
            if (!merged.isEmpty() && s.isEnglish && merged.get(merged.size() - 1).isEnglish) {
                ReadingLattice.CompositionSegment prev = merged.get(merged.size() - 1);
                merged.set(merged.size() - 1,
                    new ReadingLattice.CompositionSegment(true, "", prev.raw + s.raw, ""));
            } else {
                merged.add(s);
            }
        }

        // 2. While typing, collapse trailing pure-pending lowercase romaji consonant into JP pending,
        //    and prevent 1-3 char English steal flickers on an unfinished consonant after Japanese
        //    (e.g. "kyouhag" -> hag, "kyouhaiit" -> it, "kyouhaiitenkid" -> kid). On commit
        //    (isFinal == true) or next non-vowel key, full Meltype classification still applies.
        if (!isFinal && !tok.pending.isEmpty() && Chars.allAsciiLower(tok.pending)) {
            int lastIdx = merged.size() - 1;
            ReadingLattice.CompositionSegment last = merged.get(lastIdx);
            if (last.isEnglish && last.raw.equals(tok.pending)
                && !words.isDictionaryWord(tok.pending)
                && !words.properNouns.contains(tok.pending)
                && !Boolean.TRUE.equals(learning.get(tok.pending))) {
                if (lastIdx > 0 && !merged.get(lastIdx - 1).isEnglish) {
                    ReadingLattice.CompositionSegment prev = merged.get(lastIdx - 1);
                    merged.set(lastIdx - 1, new ReadingLattice.CompositionSegment(
                        false, prev.kana, prev.raw + last.raw, prev.pending + tok.pending));
                    merged.remove(lastIdx);
                } else if (lastIdx == 0) {
                    merged.set(0, new ReadingLattice.CompositionSegment(
                        false, "", last.raw, tok.pending));
                }
            } else if (last.isEnglish && last.raw.endsWith(tok.pending)
                && !Boolean.TRUE.equals(learning.get(last.raw))) {
                // Suppress English steal flickers on an unfinished consonant:
                // - 1-3 chars after a JP segment ("kyouhaiit" -> it, "hellotoit" -> it) if
                //   stripping pending ended in JP;
                // - any length if stripping pending leaves no English at all: a sentence read as
                //   Japanese up to the last vowel stays Japanese ("...kudasai.s" was turned to
                //   ASCII across the 。 on every consonant, then replayed back on every vowel).
                boolean shortSteal = lastIdx > 0 && last.raw.length() <= 3
                    && Chars.allAsciiLower(last.raw) && !merged.get(lastIdx - 1).isEnglish;
                String withoutPending = raw.substring(0, raw.length() - tok.pending.length());
                List<ReadingLattice.CompositionSegment> prevCheck = withoutPending.isEmpty()
                    ? Collections.emptyList()
                    : segmentRaw(learning, withoutPending, false, precedingEnglish, followingEnglish,
                        englishSentence, englishNameContext, manual, false);
                // A real English word ("test" after これは) is still taken as typed.
                boolean knownExt = false;
                int dotAt = last.raw.lastIndexOf('.');
                if (dotAt > 0 && dotAt + 1 < last.raw.length()) {
                    String ext = Chars.toLowerAscii(last.raw.substring(dotAt + 1));
                    knownExt = ReadingLattice.isKnownReadableStemSuffix(ext) && !words.romaji.analyze(ext).isValid;
                }
                boolean allJapanese = !prevCheck.isEmpty() && !knownExt
                    && !words.isDictionaryWord(Chars.toLowerAscii(last.raw))
                    && !words.properNouns.contains(last.raw);
                for (ReadingLattice.CompositionSegment s : prevCheck) {
                    if (s.isEnglish) {
                        allJapanese = false;
                        break;
                    }
                }
                if (!prevCheck.isEmpty() && !prevCheck.get(prevCheck.size() - 1).isEnglish
                    && (shortSteal || allJapanese)) {
                    List<ReadingLattice.CompositionSegment> rebuilt = new ArrayList<>(prevCheck);
                    int lastPrev = rebuilt.size() - 1;
                    ReadingLattice.CompositionSegment tailJp = rebuilt.get(lastPrev);
                    rebuilt.set(lastPrev, new ReadingLattice.CompositionSegment(
                        false, tailJp.kana, tailJp.raw + tok.pending, tailJp.pending + tok.pending));
                    return autoCanonical ? applyAutoCanonical(rebuilt) : rebuilt;
                }
            }
        }

        return autoCanonical ? applyAutoCanonical(merged) : merged;
    }

    public List<List<ReadingLattice.CompositionSegment>> segmentAlternatives(
        LanguageMemory.View learning,
        List<RomajiDetector.CompositionUnit> units,
        String pending,
        Boolean precedingEnglish,
        Boolean followingEnglish,
        boolean manual,
        boolean englishSentence,
        boolean kanaInput,
        boolean punctuateAfterEnglish,
        boolean englishMentions,
        int count
    ) {
        StringBuilder rawBuf = new StringBuilder();
        for (RomajiDetector.CompositionUnit u : units) rawBuf.append(u.raw);
        rawBuf.append(pending);
        String token = rawBuf.toString();

        if (isOpaqueToken(token, kanaInput, englishMentions)) {
            return Collections.singletonList(
                Collections.singletonList(new ReadingLattice.CompositionSegment(true, "", token)));
        }

        List<List<ReadingLattice.CompositionSegment>> alts = new ArrayList<>(
            lattice.findSpanAlternatives(
                learning, units, pending, precedingEnglish, followingEnglish, manual,
                englishSentence && Boolean.TRUE.equals(precedingEnglish),
                kanaInput, punctuateAfterEnglish, englishMentions, 0.0, count));

        if (alts.size() < count && !kanaInput) {
            StringBuilder kanaBuf = new StringBuilder();
            for (RomajiDetector.CompositionUnit u : units) kanaBuf.append(u.kana);
            String fullKana = kanaBuf.toString();
            String pendingKana = words.romaji.convertLenient(Chars.toLowerAscii(pending), true);
            if (!Chars.anyAsciiLetter(fullKana + pendingKana)) {
                List<ReadingLattice.CompositionSegment> jp = Collections.singletonList(
                    new ReadingLattice.CompositionSegment(false, fullKana, token));
                if (!alts.contains(jp)) alts.add(jp);
            }
        }
        return alts;
    }

    public List<ReadingLattice.CompositionSegment> segmentLeaningEnglish(
        LanguageMemory.View learning,
        String raw
    ) {
        RomajiDetector.TokenizedInput tok = words.romaji.tokenize(raw, true);
        return lattice.findSpanAlternatives(
            learning, tok.units, tok.pending, null, null, false, false, false, true, true,
            ReadingLattice.LEANING_ENGLISH_BIAS, 1).get(0);
    }

    private List<ReadingLattice.CompositionSegment> applyAutoCanonical(List<ReadingLattice.CompositionSegment> segs) {
        List<ReadingLattice.CompositionSegment> out = null;
        for (int i = 0; i < segs.size(); i++) {
            ReadingLattice.CompositionSegment s = segs.get(i);
            if (s.isEnglish) {
                String canonical = words.properNouns.autoCanonical(s.raw);
                if (canonical != null && !canonical.equals(s.raw)) {
                    if (out == null) out = new ArrayList<>(segs);
                    out.set(i, new ReadingLattice.CompositionSegment(true, "", canonical));
                }
            }
        }
        return out != null ? out : segs;
    }

    private static boolean isOpaqueToken(String token, boolean kanaInput, boolean englishMentions) {
        if (kanaInput || token.isEmpty()) return false;
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c < '!' || c > '~') return false;
        }
        if (token.indexOf('@') >= 0 && Chars.anyAsciiLetter(token) && (englishMentions || !onlyMentionAts(token))) {
            return true;
        }
        if (token.indexOf('_') >= 0 || token.contains("://")) return true;
        return isStylizedName(token) || isHexColor(token);
    }

    private static boolean onlyMentionAts(String token) {
        for (int i = 0; i < token.length(); i++) {
            if (token.charAt(i) == '@' && !Chars.mentionStartsAfter(i > 0 ? token.charAt(i - 1) : -1)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isHexColor(String token) {
        int len = token.length();
        if ((len != 4 && len != 5 && len != 7 && len != 9) || token.charAt(0) != '#') return false;
        for (int i = 1; i < len; i++) {
            if (!Chars.isAsciiHexDigit(token.charAt(i))) return false;
        }
        int i = 1;
        while (i < len && Chars.isAsciiDigit(token.charAt(i))) i++;
        for (; i < len; i++) {
            if (Chars.isAsciiDigit(token.charAt(i))) return true;
        }
        return false;
    }

    private static boolean isStylizedName(String token) {
        if (Chars.anyAsciiUpper(token) && DOTTED_LETTERS.matcher(token).matches()) return true;
        return !token.isEmpty() && Chars.isAsciiUpper(token.charAt(0)) && DOLLAR_NAME.matcher(token).matches();
    }
}
