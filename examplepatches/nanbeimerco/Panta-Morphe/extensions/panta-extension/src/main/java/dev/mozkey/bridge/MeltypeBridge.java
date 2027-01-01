// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge;

import android.content.Context;
import android.util.Log;
import dev.mozkey.bridge.meltype.Chars;
import dev.mozkey.bridge.meltype.CompositionDetector;
import dev.mozkey.bridge.meltype.DictionaryLoader;
import dev.mozkey.bridge.meltype.LanguageMemory;
import dev.mozkey.bridge.meltype.ReadingLattice;
import dev.mozkey.bridge.meltype.RomajiDetector;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Android/JNI bridge hosting Meltype's automatic Japanese/English detector for Panta.
 *
 * Dictionaries (~1.45 MB compressed) are loaded asynchronously off the main/keystroke thread
 * from {@code assets/mozkey/meltype/meltype_dict.zip}. Until ready, {@link #segmentForNative}
 * returns {@code null} so Mozkey falls back cleanly to standard Japanese input.
 */
public final class MeltypeBridge {
    private static final String TAG = "MozkeyBridge";
    private static final String DICT_ASSET_PATH = "mozkey/meltype/meltype_dict.zip";

    private static volatile CompositionDetector detector;
    private static volatile LanguageMemory memory;
    private static volatile boolean loading;
    private static volatile boolean autoDetect = true;
    private static volatile boolean autoCanonical = true;
    /** {@link #precedingEnglish} when the open sentence was last read. */
    private static volatile Boolean typedAfterEnglish;
    private static volatile boolean useLearning = true;

    // Editor surrounding context updated by SoftCommit when a sentence starts
    private static volatile Boolean precedingEnglish;
    private static volatile Boolean followingEnglish;
    private static volatile boolean englishSentence;
    private static volatile boolean englishNameContext;
    private static volatile boolean passwordField;
    /** The editor asks for nothing to be learned from it (a private tab). */
    private static volatile boolean privateField;
    /** Mozc's own learning is on (学習 in the settings), not off or only read. */
    private static volatile boolean historyLearning = true;

    // Last user dictionary keys cached until detector finishes initializing
    private static volatile Collection<String> pendingUserDictKeys, pendingUserSpelled;

    private MeltypeBridge() {}

    static void init(Context context) {
        if (context == null || detector != null || loading) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        refreshSettings(app);
        loading = true;
        new Thread(() -> {
            long t0 = System.currentTimeMillis();
            try (InputStream in = app.getAssets().open(DICT_ASSET_PATH)) {
                DictionaryLoader loader = DictionaryLoader.fromZipStream(in);
                CompositionDetector det = new CompositionDetector(loader);
                File profile = new File(app.getFilesDir(), "mozkey_profile");
                LanguageMemory mem = new LanguageMemory(new File(profile, "meltype_languages.tsv"));
                mem.setPredicates(
                    w -> det.lexicon().isCommonJapanese(det.romaji(), w),
                    w -> {
                        RomajiDetector.RomajiAnalysis a = det.romaji().analyzeFragment(w);
                        return a.isValid && a.partial.isEmpty();
                    }
                );
                Collection<String> keys = pendingUserDictKeys;
                if (keys != null) det.words.updateUserDictionary(keys, pendingUserSpelled);
                memory = mem;
                detector = det;
                Log.i(TAG, "Meltype detector ready in " + (System.currentTimeMillis() - t0) + " ms");
            } catch (Throwable t) {
                Log.w(TAG, "Meltype detector unavailable: " + t);
            } finally {
                loading = false;
            }
        }, "mozkey-meltype-init").start();
    }

    static boolean isReady() {
        return detector != null;
    }

    static void refreshSettings(Context ctx) {
        if (ctx == null) return;
        autoDetect = Settings.bool(ctx, Settings.MELTYPE_AUTO_DETECT, false);
        autoCanonical = Settings.bool(ctx, Settings.MELTYPE_AUTO_CANONICAL, true);
        useLearning = Settings.bool(ctx, Settings.MELTYPE_USE_LEARNING, true);
        historyLearning = "DEFAULT_HISTORY".equals(
            Settings.string(ctx, "history_learning_level", "DEFAULT_HISTORY"));
    }

    static void setPrivateField(boolean on) {
        privateField = on;
    }

    /** Words may be learned here: not in private, with learning off, or while practising. */
    static boolean mayLearn() {
        return autoDetect && useLearning && historyLearning && !passwordField && !privateField
            && !Tutorial.active();
    }

    static void updateEditorContext(String before, String after, boolean isPassword) {
        passwordField = isPassword;
        if (isPassword) {
            precedingEnglish = null;
            followingEnglish = null;
            englishSentence = false;
            englishNameContext = false;
            return;
        }
        precedingEnglish = Chars.languageBefore(before);
        followingEnglish = Chars.languageOfStart(after);
        englishSentence = Chars.isEnglishSentence(before);
        englishNameContext = Chars.isEnglishNameContext(before);
    }

    /** The readings registered: [keys], and [spelled], words the user types in letters. */
    static void updateUserDictKeys(Collection<String> keys, Collection<String> spelled) {
        pendingUserSpelled = spelled;
        pendingUserDictKeys = keys;
        CompositionDetector det = detector;
        if (det != null) {
            det.words.updateUserDictionary(keys, spelled);
        }
    }

    /**
     * Called from native {@code libmozkey.so} ({@code mozcjni.cc}) via JNI.
     *
     * Returns {@code null} when disabled, not yet loaded, in a password field, or when Meltype
     * classifies the entire input as pure Japanese (fast path: normal Mozkey live conversion).
     *
     * Otherwise returns UTF-8 lines describing the mixed/English segmentation:
     * <ul>
     *   <li>{@code E\t<shown>\t<raw>}</li>
     *   <li>{@code J\t<kana>\t<pending>\t<raw>}</li>
     * </ul>
     */
    public static byte[] segmentForNative(byte[] rawUtf8, boolean isFinal) {
        CompositionDetector det = detector;
        if (det == null || !autoDetect || passwordField || rawUtf8 == null || rawUtf8.length == 0) {
            return null;
        }
        // Gboard's own editors (Translate's source box, Emoji/GIF search) fall back to stock
        // composing with the segment strip hidden: English read here could not be picked back,
        // the letters would stay as typed (dainari) with no candidates. The engine types them.
        if (SegmentStrip.isInlineEditorActive()) return null;
        String raw = new String(rawUtf8, StandardCharsets.UTF_8);
        typedAfterEnglish = precedingEnglish;
        try {
            LanguageMemory mem = useLearning ? memory : null;
            LanguageMemory.View view = new LanguageMemory.View(mem, precedingEnglish);
            List<ReadingLattice.CompositionSegment> segs = det.segmentForBridge(
                view, raw, isFinal,
                precedingEnglish, followingEnglish,
                englishSentence, englishNameContext,
                false, false);
            if (segs.isEmpty()) return null;

            boolean hasEnglish = false;
            for (ReadingLattice.CompositionSegment s : segs) {
                if (s.isEnglish) {
                    hasEnglish = true;
                    break;
                }
            }
            if (!hasEnglish) return null;

            StringBuilder out = new StringBuilder();
            for (ReadingLattice.CompositionSegment s : segs) {
                if (s.isEnglish) {
                    String shown = s.raw;
                    if (autoCanonical) {
                        String canon = det.properNouns().autoCanonical(s.raw);
                        if (canon != null) shown = canon;
                    }
                    out.append("E\t").append(shown).append('\t').append(s.raw).append('\n');
                } else {
                    String kana = s.kana;
                    String pend = s.pending;
                    if (isFinal && ("n".equalsIgnoreCase(pend) || "nn".equalsIgnoreCase(pend))) {
                        kana = kana + "ん";
                        pend = "";
                    }
                    out.append("J\t").append(kana).append('\t').append(pend).append('\t').append(s.raw).append('\n');
                }
            }
            return out.toString().getBytes(StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Log.w(TAG, "Meltype segment failed", t);
            return null;
        }
    }

    /**
     * Converts a raw ASCII word leniently to hiragana for Japanese alternative candidates
     * when the user taps an English segment in SegmentStrip.
     */
    public static byte[] toKanaForNative(byte[] rawUtf8) {
        CompositionDetector det = detector;
        if (det == null || rawUtf8 == null || rawUtf8.length == 0) return null;
        String raw = new String(rawUtf8, StandardCharsets.UTF_8);
        String kana = det.romaji().convertLenient(Chars.toLowerAscii(raw), true);
        if (kana.isEmpty() || !Chars.allHiraganaOrLongMark(kana)) return null;
        return kana.getBytes(StandardCharsets.UTF_8);
    }

    /** The reading of letters typed for one word, or null (see toKanaForNative). */
    static String kana(String raw) {
        byte[] b = toKanaForNative(raw.getBytes(StandardCharsets.UTF_8));
        return b == null ? null : new String(b, StandardCharsets.UTF_8);
    }

    /** Letters that are Japanese up to a capital (dorumagedonnX): "どるまげどん TAB X", or null. */
    public static byte[] headKanaForNative(byte[] rawUtf8) {
        if (rawUtf8 == null) return null;
        String[] h = WordPlace.head(new String(rawUtf8, StandardCharsets.UTF_8), MeltypeBridge::kana);
        return h == null ? null : (h[0] + "\t" + h[1]).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * For the typo correction: how many of the first letters of {@code rawUtf8} are an English
     * word to leave alone, in decimal. {@code english}: Meltype reads them as English; all of
     * them when the dictionary knows the word. Otherwise, and in Japanese, the word before
     * を (pcwo, uiwonaosu).
     */
    public static byte[] wordEndForNative(byte[] rawUtf8, boolean english) {
        CompositionDetector det = detector;
        int n = 0;
        if (det != null && rawUtf8 != null) {
            n = det.words.typoWordEnd(
                new LanguageMemory.View(useLearning ? memory : null, precedingEnglish),
                new String(rawUtf8, StandardCharsets.UTF_8), english);
        }
        return Integer.toString(n).getBytes(StandardCharsets.UTF_8);
    }

    /**
     * For the typo correction by taps: "0" when the letter before the tab in {@code rawUtf8},
     * which breaks the romaji, is not one of an English word. "1" until the words are loaded.
     */
    public static byte[] englishWordStartForNative(byte[] rawUtf8) {
        CompositionDetector det = detector;
        String s = rawUtf8 == null ? "" : new String(rawUtf8, StandardCharsets.UTF_8);
        int at = s.indexOf('\t');
        boolean english = det == null || at < 1
            || det.words.breaksInEnglish(new LanguageMemory.View(useLearning ? memory : null, precedingEnglish),
                s.substring(0, at) + s.substring(at + 1), at - 1);
        return (english ? "1" : "0").getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Maps a codepoint range [startCp, endCp) in the romaji-converted reading back to the
     * corresponding slice of {@code fullRawUtf8} (e.g. "kyouhasharur" [4, 8) -> "sharur").
     */
    public static byte[] rawSliceForReading(byte[] fullRawUtf8, int startCp, int endCp) {
        CompositionDetector det = detector;
        if (det == null || fullRawUtf8 == null || fullRawUtf8.length == 0 || startCp < 0 || endCp <= startCp) {
            return null;
        }
        String fullRaw = new String(fullRawUtf8, StandardCharsets.UTF_8);
        RomajiDetector.TokenizedInput tok = det.romaji().tokenize(fullRaw, false);
        StringBuilder out = new StringBuilder();
        int pos = 0;
        for (RomajiDetector.CompositionUnit u : tok.units) {
            int len = u.kana.length();
            int end = pos + len;
            if (end > startCp && pos < endCp) {
                if (pos < startCp || end > endCp) return null;
                out.append(u.raw);
            }
            pos = end;
        }
        if (!tok.pending.isEmpty()) {
            int len = tok.pending.length();
            int end = pos + len;
            if (end > startCp && pos < endCp) {
                if (pos < startCp || end > endCp) return null;
                out.append(tok.pending);
            }
        }
        if (out.length() == 0) return null;
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Synchronizes tracked raw ASCII {@code fullRawUtf8} against Mozc's actual reading
     * {@code mozcReadingUtf8} after a non-Meltype Backspace (where Mozc deletes 1 kana = 1..4
     * ASCII bytes or 1 pending consonant).
     *
     * Returns the longest prefix of {@code fullRawUtf8} whose romaji tokenization round-trips
     * to {@code mozcReadingUtf8}, an empty byte array if {@code mozcReadingUtf8} is empty,
     * or {@code null} if {@code fullRawUtf8} is desynchronized from Mozc.
     */
    public static byte[] syncRawToReading(byte[] fullRawUtf8, byte[] mozcReadingUtf8) {
        CompositionDetector det = detector;
        if (det == null || fullRawUtf8 == null) return null;
        if (mozcReadingUtf8 == null || mozcReadingUtf8.length == 0) return new byte[0];
        String fullRaw = new String(fullRawUtf8, StandardCharsets.UTF_8);
        String target = normalizeReadingForSync(new String(mozcReadingUtf8, StandardCharsets.UTF_8));
        if (target.isEmpty()) return new byte[0];
        int minLen = Math.max(0, fullRaw.length() - 8);
        for (int len = fullRaw.length(); len >= minLen; len--) {
            String cand = fullRaw.substring(0, len);
            if (rawToNormalizedReading(det, cand).equals(target)) {
                return cand.getBytes(StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    /**
     * Returns how many trailing ASCII bytes of a Japanese segment's raw prefix should be
     * removed by a single Backspace: 1 if ending in pending consonant(s), otherwise the
     * raw length of the last completed romaji unit (1..4 bytes).
     */
    public static int jpBackspaceBytes(byte[] rawPrefixUtf8) {
        CompositionDetector det = detector;
        if (det == null || rawPrefixUtf8 == null || rawPrefixUtf8.length == 0) return 1;
        String raw = new String(rawPrefixUtf8, StandardCharsets.UTF_8);
        RomajiDetector.TokenizedInput tok = det.romaji().tokenize(raw, false);
        if (!tok.pending.isEmpty()) return 1;
        if (tok.units.isEmpty()) return 1;
        int n = tok.units.get(tok.units.size() - 1).raw.length();
        return n > 0 ? Math.min(n, raw.length()) : 1;
    }

    private static String rawToNormalizedReading(CompositionDetector det, String raw) {
        if (raw.isEmpty()) return "";
        RomajiDetector.TokenizedInput tok = det.romaji().tokenize(raw, false);
        StringBuilder sb = new StringBuilder(raw.length());
        for (RomajiDetector.CompositionUnit u : tok.units) sb.append(u.kana);
        sb.append(tok.pending);
        return normalizeReadingForSync(sb.toString());
    }

    private static String normalizeReadingForSync(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0xFF01 && c <= 0xFF5E) {
                c = (char) (c - 0xFEE0);
            } else if (c == 0x3000) {
                c = ' ';
            }
            if (c >= 'A' && c <= 'Z') {
                c = (char) (c + 32);
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Records an explicit user language override (a merge, a candidate picked), when its sentence
     * is fixed: under what was before the sentence as it was typed, not what is before the cursor now.
     */
    public static void rememberForNative(byte[] rawUtf8, boolean english) {
        LanguageMemory mem = memory;
        if (mem == null || !mayLearn() || rawUtf8 == null || rawUtf8.length == 0) return;
        String raw = new String(rawUtf8, StandardCharsets.UTF_8);
        MozkeyBridge.trace("meltype learns " + raw + (english ? " as English" : " as Japanese"));
        mem.remember(raw, english, true, typedAfterEnglish);
    }

    static List<LanguageMemory.LearnedItem> learnedItems() {
        LanguageMemory mem = memory;
        return mem != null ? mem.items() : Collections.emptyList();
    }

    static void forgetLearned(String entryKey) {
        LanguageMemory mem = memory;
        if (mem != null) mem.remove(entryKey);
    }

    static void clearLearned() {
        LanguageMemory mem = memory;
        if (mem != null) mem.clear();
    }
}
