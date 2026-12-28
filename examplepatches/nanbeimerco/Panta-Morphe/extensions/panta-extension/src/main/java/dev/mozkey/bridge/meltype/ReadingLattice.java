// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Viterbi minimum-cost lattice for Japanese/English mixed-text segmentation.
 * Ported faithfully from Meltype's ReadingLattice, LinkWeights, and Prepared.
 */
public final class ReadingLattice {
    public static final class CompositionSegment {
        public final boolean isEnglish;
        public final String kana;
        public final String raw;
        public final String pending;

        public CompositionSegment(boolean isEnglish, String kana, String raw) {
            this(isEnglish, kana, raw, "");
        }

        public CompositionSegment(boolean isEnglish, String kana, String raw, String pending) {
            this.isEnglish = isEnglish;
            this.kana = kana;
            this.raw = raw;
            this.pending = pending == null ? "" : pending;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CompositionSegment)) return false;
            CompositionSegment that = (CompositionSegment) o;
            return isEnglish == that.isEnglish && kana.equals(that.kana)
                && raw.equals(that.raw) && pending.equals(that.pending);
        }

        @Override
        public int hashCode() {
            int h = isEnglish ? 1 : 0;
            h = 31 * h + kana.hashCode();
            h = 31 * h + raw.hashCode();
            h = 31 * h + pending.hashCode();
            return h;
        }

        @Override
        public String toString() {
            return (isEnglish ? "EN:" : "JP:") + raw + (isEnglish ? "" : "=" + kana + pending);
        }
    }

    // ---- Japanese node costs ----
    private static final double JAPANESE_WORD_COST = 1.0;
    private static final double KATAKANA_WORD_COST = 1.1;
    private static final double RARE_WORD_COST = 2.5;
    private static final double SHORT_RARE_WORD_COST = 2.9;
    static final double UNKNOWN_KANA_COST = 3.0;
    static final double LIGHT_KANA_COST = 0.5;
    private static final double LOANWORD_MORA_COST = 1.0;

    private static final String[] LOANWORD_SOUNDS = {
        "しぇ", "ちぇ", "つぁ", "つぇ", "つぉ", "てぃ", "ふぁ", "ふぃ", "ふぇ", "ふぉ", "じぇ", "でぃ", "でゅ",
        "いぇ", "うぃ", "うぇ", "うぉ", "くぁ", "くぃ", "くぇ", "くぉ", "つぃ", "とぅ", "ぐぁ", "どぅ", "てゅ", "ふゅ"
    };

    // ---- English node costs ----
    private static final double KNOWN_ENGLISH_COST = 1.0;
    private static final double READABLE_ENGLISH_COST = 0.7;
    private static final double LEARNED_ENGLISH_COST = 0.7;
    private static final double SHORT_ENGLISH_COST = 1.0;
    private static final double UNKNOWN_LETTER_COST = 1.5;
    private static final double ENGLISH_PREFIX_COST = 2.5;
    private static final double READABLE_DOMAIN_LETTER_COST = 0.25;
    private static final double UNKNOWN_UPPER_COST = 1.0;
    private static final double NAME_LETTER_COST = 0.5;
    private static final double KANA_INPUT_ENGLISH_BIAS = -1.0;
    public static final double LEANING_ENGLISH_BIAS = -2.0;

    // ---- Link costs ----
    private static final double C_ROW_COST = 0.5;
    private static final double ENGLISH_TIE_BREAK = 1e-6;
    private static final int MAX_SPAN = 48;
    private static final double ALTERNATIVE_MARGIN = 1.0;
    private static final int PATHS_PER_STATE = 8;

    private static final int LINK_SWITCH = 0;
    private static final int LINK_SENTENCE_SWITCH = 1;
    private static final int LINK_ADJACENT_ENGLISH = 2;
    private static final int LINK_SANDWICH = 3;
    private static final int LINK_NAME_SPLIT = 4;
    private static final int LINK_SPELLED_SOKUON = 5;
    private static final int LINK_VOWEL_AFTER_ENGLISH = 6;
    private static final int LINK_DANGLING_SOKUON = 7;
    private static final int LINK_COUNT = 8;

    private static final double[] DEFAULT_LINK_WEIGHTS = {
        1.0, // Switch
        2.0, // SentenceSwitch
        1.0, // AdjacentEnglish
        1.0, // Sandwich
        3.0, // NameSplit
        2.0, // SpelledSokuon
        1.0, // VowelAfterEnglish
        UNKNOWN_KANA_COST - LIGHT_KANA_COST, // DanglingSokuon (2.5)
    };

    // Side enum encoded in bits 0..1
    private static final int SIDE_NONE = 0;
    private static final int SIDE_JAPANESE = 1;
    private static final int SIDE_ENGLISH = 2;
    private static final int SIDE_SENTENCE = 3;
    private static final int STATE_COUNT = 128;

    private static final String NO_SOKUON_BEFORE =
        "あいうえおがぎぐげござじずぜぞだぢづでどなにぬねのばびぶべぼまみむめもやゆよらりるれろわをん";

    private static final Set<String> NOUN_PARTICLES = new HashSet<>(Arrays.asList(
        "が", "を", "に", "で", "と", "の", "は", "も", "へ", "や", "から", "まで", "より", "って", "だ", "です", "では"
    ));

    private static final Set<String> FILE_EXTENSIONS = new HashSet<>(Arrays.asList(
        "a", "ace", "ada", "ado", "ann", "ape", "ase", "dae", "di", "do", "fifo", "fon", "geo", "go", "ifo", "ii", "ini", "ino", "ipa", "iso", "jade", "ko",
        "ma", "metadata", "midi", "mime", "mo", "mobi", "o", "oga", "ora", "oso", "otio", "po", "pyo", "ra", "re", "rego", "rei", "resi", "ru", "sami",
        "so", "suo", "tese", "ufo", "vue"
    ));

    private static final Set<String> DOMAIN_SUFFIXES = new HashSet<>(Arrays.asList(
        "ai", "app", "au", "be", "biz", "ca", "cn", "co", "com", "de", "dev", "edu", "eu", "fr", "gg", "gov",
        "info", "in", "io", "jp", "kr", "me", "moe", "net", "org", "uk", "us", "xyz"
    ));

    private static final Set<String> READABLE_STEM_FILE_EXTENSIONS = new HashSet<>(Arrays.asList(
        "aab", "aac", "apk", "avi", "avif", "bak", "bash", "bat", "bin", "bmp", "bz2", "cc", "cfg", "cjs", "class", "cmd", "conf", "cpp", "crt", "cs", "css", "csv", "cxx", "dart", "db", "deb", "dex", "diff", "dll", "dmg", "doc", "docx", "env", "epub", "exe", "fbx", "flac", "gif", "gradle", "gz", "heic", "hpp", "htm", "html", "ico", "img", "ini", "ipa", "ipynb", "iso", "jar", "java", "jpeg", "jpg", "js", "json", "jsx", "key", "kt", "kts", "lock", "log", "lua", "md", "mjs", "mkv", "mov", "msi", "obj", "ogg", "opus", "otf", "patch", "pdf", "pem", "php", "pl", "pm", "png", "ppt", "pptx", "ps1", "psd", "pub", "py", "rar", "rb", "rs", "rtf", "scala", "scss", "sh", "sql", "sqlite", "srt", "stl", "svelte", "svg", "swift", "tar", "tex", "tif", "tiff", "tmp", "toml", "ts", "tsv", "tsx", "ttf", "txt", "vue", "war", "wasm", "wav", "webm", "webp", "wmv", "woff", "xls", "xlsx", "xml", "xz", "yaml", "yml", "zig", "zip", "zsh", "zst"));
    private static final int MAX_READABLE_DOMAIN_STEM = 16;

    static boolean isKnownReadableStemSuffix(String s) {
        return DOMAIN_SUFFIXES.contains(s)
            || READABLE_STEM_FILE_EXTENSIONS.contains(s) || DIGIT_EXTENSIONS.contains(s);
    }

    /** Extensions with a digit in them: a particle right after one is Japanese (song.mp3を). */
    private static final Set<String> DIGIT_EXTENSIONS = new HashSet<>(Arrays.asList(
        "3g2", "3gp", "3mf", "7z", "bz2", "db3", "f4v", "h264", "h265", "jp2", "m2ts", "m3u", "m3u8", "m4a", "m4b",
        "m4p", "m4r", "m4v", "mp2", "mp3", "mp4", "ps1", "sqlite3", "woff2", "x264", "x265"
    ));

    private static final Set<String> PRERELEASE_NAMES = new HashSet<>(Arrays.asList(
        "alpha", "beta", "canary", "dev", "edge", "experimental", "final", "hotfix", "insiders", "lts",
        "next", "nightly", "pre", "preview", "rc", "release", "snapshot", "stable", "test", "twilight", "unstable"
    ));

    /** Units that read as romaji too (.5in), and the letters on the way to them. */
    private static final Set<String> SHORT_UNITS = new HashSet<>(Arrays.asList("i", "in", "mi", "min"));

    private static final String[] TRAILING_PARTICLES = {
        "kara", "made", "yori", "ga", "wo", "ni", "de", "no", "to", "mo", "ha", "wa", "ya"
    };

    private static final class Prepared {
        final int[] unreadable;
        final String raw;
        final int[] rawOffsets;
        final String kana;
        final int[] kanaOffsets;

        Prepared(int[] unreadable, String raw, int[] rawOffsets, String kana, int[] kanaOffsets) {
            this.unreadable = unreadable;
            this.raw = raw;
            this.rawOffsets = rawOffsets;
            this.kana = kana;
            this.kanaOffsets = kanaOffsets;
        }

        static Prepared of(List<RomajiDetector.CompositionUnit> units) {
            int n = units.size();
            int[] unreadable = new int[n + 1];
            StringBuilder raw = new StringBuilder();
            int[] rawOffsets = new int[n + 1];
            StringBuilder kana = new StringBuilder();
            int[] kanaOffsets = new int[n + 1];
            for (int i = 0; i < n; i++) {
                RomajiDetector.CompositionUnit u = units.get(i);
                boolean un = u.raw.length() == 1 && u.kana.equals(u.raw)
                    && Chars.isAsciiLetter(u.raw.charAt(0)) && !isLaughter(units, i);
                unreadable[i + 1] = unreadable[i] + (un ? 1 : 0);
                rawOffsets[i] = raw.length();
                raw.append(u.raw);
                kanaOffsets[i] = kana.length();
                kana.append(u.kana);
            }
            rawOffsets[n] = raw.length();
            kanaOffsets[n] = kana.length();
            return new Prepared(unreadable, raw.toString(), rawOffsets, kana.toString(), kanaOffsets);
        }

        private static boolean isLaughter(List<RomajiDetector.CompositionUnit> units, int k) {
            int i = k;
            while (i >= 0 && ("w".equals(units.get(i).raw) || "W".equals(units.get(i).raw))
                && units.get(i).kana.equals(units.get(i).raw)) {
                i--;
            }
            if (!(i < k && i >= 0)) return false;
            String prevKana = units.get(i).kana;
            if (prevKana.isEmpty()) return false;
            char kc = prevKana.charAt(0);
            if (!(kc >= 'ぁ' && kc <= 'ヺ')) return false;
            for (int j = k + 1; j < units.size(); j++) {
                String r = units.get(j).raw;
                if (r.isEmpty() || !Chars.isAsciiLetter(r.charAt(0))) break;
                if (!"w".equals(r) && !"W".equals(r)) return false;
            }
            return true;
        }

        String kanaRange(int start, int end) {
            return kana.substring(kanaOffsets[start], kanaOffsets[end]);
        }

        String rawRange(int start, int end) {
            return raw.substring(rawOffsets[start], rawOffsets[end]);
        }
    }

    private static final class LatticeEdge {
        final int start;
        final int end;
        final boolean english;
        final String kana;
        final boolean letters;
        final boolean particle;
        final boolean neutral;
        final boolean name;

        LatticeEdge(int start, int end, boolean english, String kana, boolean letters,
                    boolean particle, boolean neutral, boolean name) {
            this.start = start;
            this.end = end;
            this.english = english;
            this.kana = kana;
            this.letters = letters;
            this.particle = particle;
            this.neutral = neutral;
            this.name = name;
        }
    }

    private static final class WeightedEdge {
        final LatticeEdge edge;
        final double cost;

        WeightedEdge(LatticeEdge edge, double cost) {
            this.edge = edge;
            this.cost = cost;
        }
    }

    private static final class LatticeNode {
        final double cost;
        final LatticeNode previous;
        final LatticeEdge edge;

        LatticeNode(double cost, LatticeNode previous, LatticeEdge edge) {
            this.cost = cost;
            this.previous = previous;
            this.edge = edge;
        }
    }

    private static final class Lexeme {
        final int forcedEnd;
        final int domainEnd;
        final boolean technical;

        Lexeme(int forcedEnd, int domainEnd, boolean technical) {
            this.forcedEnd = forcedEnd;
            this.domainEnd = domainEnd;
            this.technical = technical;
        }
    }

    private static final class FinalEntry {
        final double cost;
        final LatticeNode node;

        FinalEntry(double cost, LatticeNode node) {
            this.cost = cost;
            this.node = node;
        }
    }

    private final WordJudge words;

    public ReadingLattice(WordJudge words) {
        this.words = words;
    }

    public List<List<CompositionSegment>> findSpanAlternatives(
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
        double englishBias,
        int count
    ) {
        Prepared prepared = Prepared.of(units);
        if (prepared.raw.length() + pending.length() == 0) {
            List<CompositionSegment> empty = Collections.singletonList(new CompositionSegment(false, "", ""));
            return Collections.singletonList(empty);
        }
        SpanSearch search = new SpanSearch(
            prepared, learning, units, pending,
            precedingEnglish, manual, englishSentence, kanaInput,
            punctuateAfterEnglish, englishMentions, englishBias,
            count > 1 ? PATHS_PER_STATE : 1
        );
        search.run();
        return search.alternatives(followingEnglish, count);
    }

    private static int stateKey(int side, boolean particle, boolean allEnglish,
                                boolean previousEnglish, boolean sokuon, boolean contextSwitch) {
        return side
            | (particle ? 4 : 0)
            | (allEnglish ? 8 : 0)
            | (previousEnglish ? 16 : 0)
            | (sokuon ? 32 : 0)
            | (contextSwitch ? 64 : 0);
    }

    private static boolean isEnglishSide(int side) {
        return side == SIDE_ENGLISH || side == SIDE_SENTENCE;
    }

    private final class SpanSearch {
        final Prepared prepared;
        final LanguageMemory.View learning;
        final List<RomajiDetector.CompositionUnit> units;
        final String pending;
        final Boolean precedingEnglish;
        final boolean manual;
        final boolean englishSentence;
        final boolean kanaInput;
        final boolean punctuateAfterEnglish;
        final boolean englishMentions;
        final double englishBias;
        final boolean englishLevel;
        final int keep;
        final String text;
        final String lowerText;
        final int length;
        final int unitsEnd;
        final int[] unitAt;
        final int[] unitOf;
        final int[] unknown;
        final LatticeNode[] best; // flat [pos * STATE_COUNT * keep + stateKey * keep + k]
        final Lexeme[] lexemes;
        final int[] linkCounts = new int[LINK_COUNT];

        SpanSearch(
            Prepared prepared, LanguageMemory.View learning,
            List<RomajiDetector.CompositionUnit> units, String pending,
            Boolean precedingEnglish, boolean manual, boolean englishSentence,
            boolean kanaInput, boolean punctuateAfterEnglish, boolean englishMentions,
            double englishBias, int keep
        ) {
            this.prepared = prepared;
            this.learning = learning;
            this.units = units;
            this.pending = pending;
            this.precedingEnglish = precedingEnglish;
            this.manual = manual;
            this.englishSentence = englishSentence;
            this.kanaInput = kanaInput;
            this.punctuateAfterEnglish = punctuateAfterEnglish;
            this.englishMentions = englishMentions;
            this.englishBias = englishBias;
            this.englishLevel = !manual;
            this.keep = keep;
            this.text = prepared.raw + pending;
            this.lowerText = Chars.toLowerAscii(this.text);
            this.length = this.text.length();
            this.unitsEnd = prepared.raw.length();

            this.unitAt = new int[length + 1];
            Arrays.fill(this.unitAt, -1);
            for (int k = 0; k < units.size(); k++) this.unitAt[prepared.rawOffsets[k]] = k;
            this.unitAt[unitsEnd] = units.size();

            this.unitOf = new int[unitsEnd];
            for (int k = 0; k < units.size(); k++) {
                for (int p = prepared.rawOffsets[k]; p < prepared.rawOffsets[k + 1]; p++) {
                    this.unitOf[p] = k;
                }
            }
            this.unknown = countUnknown();

            this.best = new LatticeNode[(length + 1) * STATE_COUNT * keep];
            int startSide = Boolean.TRUE.equals(precedingEnglish)
                ? (englishSentence ? SIDE_SENTENCE : SIDE_ENGLISH)
                : (Boolean.FALSE.equals(precedingEnglish) ? SIDE_JAPANESE : SIDE_NONE);
            boolean precEn = Boolean.TRUE.equals(precedingEnglish);
            int sk = stateKey(startSide, false, true, precEn, false, precEn);
            best[sk * keep] = new LatticeNode(0.0, null, new LatticeEdge(0, 0, false, "", false, false, false, false));

            this.lexemes = new Lexeme[length];
            for (int p = 0; p < length; p++) {
                if (isBoundary(p)) this.lexemes[p] = lex(p);
            }
        }

        boolean isBoundary(int pos) {
            return !kanaInput || unitAt[pos] >= 0 || pos == length;
        }

        private int[] countUnknown() {
            int[] counts = new int[length + 1];
            String finalPending = words.romaji.convertLenient(Chars.toLowerAscii(pending), true);
            boolean pendingUnreadable = Chars.anyAsciiLetter(finalPending);
            for (int p = 0; p < length; p++) {
                char c = text.charAt(p);
                boolean un = Chars.isAsciiUpper(c);
                if (!un) {
                    if (p < unitsEnd) {
                        int k = unitAt[p];
                        un = k >= 0 && prepared.unreadable[k + 1] > prepared.unreadable[k];
                    } else {
                        un = pendingUnreadable;
                    }
                }
                counts[p + 1] = counts[p] + (Chars.isAsciiLetter(c) && un ? 1 : 0);
            }
            return counts;
        }

        private void offer(int pos, int stateKey, LatticeNode node) {
            int base = (pos * STATE_COUNT + stateKey) * keep;
            int at = keep;
            while (at > 0) {
                LatticeNode worse = best[base + at - 1];
                if (worse != null && node.cost >= worse.cost) break;
                at--;
            }
            if (at == keep) return;
            for (int k = keep - 1; k > at; k--) best[base + k] = best[base + k - 1];
            best[base + at] = node;
        }

        private int spelledSokuons(int start, int end) {
            int count = 0;
            for (int i = start; i + 3 <= end; i++) {
                char c0 = Chars.toAsciiLower(text.charAt(i));
                if ((c0 != 'l' && c0 != 'x') || Chars.toAsciiLower(text.charAt(i + 1)) != 't') continue;
                int tail = Chars.toAsciiLower(text.charAt(i + 2)) == 's' ? i + 4 : i + 3;
                if (tail <= end && Chars.toAsciiLower(text.charAt(tail - 1)) == 'u' && tail < length) count++;
            }
            return count;
        }

        private boolean doubledAt(int pos) {
            return pos + 1 < length && Chars.isAsciiLetter(text.charAt(pos))
                && Chars.toAsciiLower(text.charAt(pos + 1)) == Chars.toAsciiLower(text.charAt(pos));
        }

        private double computeLinkCost(LatticeNode from, int sk, LatticeEdge edge) {
            Arrays.fill(linkCounts, 0);
            int side = sk & 3;
            boolean particle = (sk & 4) != 0;
            boolean prevEn = (sk & 16) != 0;
            boolean sokuon = (sk & 32) != 0;
            boolean ctxSwitch = (sk & 64) != 0;
            boolean japanese = !edge.english && !edge.neutral;

            if (japanese) {
                if (prevEn && edge.start > 0 && Chars.isAsciiLower(text.charAt(edge.start - 1)) && !edge.kana.isEmpty()) {
                    char head = edge.kana.charAt(0);
                    char prevCh = text.charAt(edge.start - 1);
                    if ("ぁぃぅぇぉ".indexOf(head) >= 0
                        || ("あいうえお".indexOf(head) >= 0 && "aeiou".indexOf(prevCh) < 0)) {
                        linkCounts[LINK_VOWEL_AFTER_ENGLISH]++;
                    }
                }
                if (!edge.particle && from.edge.name && from.edge.end == edge.start
                    && edge.start < length && Chars.isAsciiLower(text.charAt(edge.start))) {
                    linkCounts[LINK_NAME_SPLIT]++;
                }
                linkCounts[LINK_SPELLED_SOKUON] += spelledSokuons(edge.start, edge.end);
                if ("っ".equals(edge.kana) && doubledAt(edge.start) && side != SIDE_JAPANESE) {
                    linkCounts[LINK_DANGLING_SOKUON]++;
                }
                if (edge.particle && !from.edge.english && !from.edge.neutral
                    && from.edge.kana.length() >= 2 && from.edge.kana.endsWith("っ")
                    && from.edge.end == edge.start && !edge.kana.isEmpty()
                    && NO_SOKUON_BEFORE.indexOf(edge.kana.charAt(0)) >= 0) {
                    linkCounts[LINK_DANGLING_SOKUON]++;
                }
            } else if (sokuon) {
                linkCounts[LINK_DANGLING_SOKUON]++;
            }

            if (edge.english) {
                boolean betweenLetters = edge.start > 0 && Chars.isAsciiLetter(text.charAt(edge.start - 1))
                    && Chars.isAsciiLetter(text.charAt(edge.start));
                if (side == SIDE_JAPANESE && betweenLetters && isSandwiched(from, edge.start)) {
                    linkCounts[LINK_SANDWICH]++;
                }
                if (side == SIDE_JAPANESE && (!particle || particleSplitsEnglish(from.edge, edge))) {
                    linkCounts[LINK_SWITCH]++;
                }
                if (isEnglishSide(side) && betweenLetters) {
                    linkCounts[LINK_ADJACENT_ENGLISH]++;
                }
            } else if (japanese) {
                if (side == SIDE_SENTENCE) {
                    linkCounts[LINK_SENTENCE_SWITCH]++;
                } else if (isEnglishSide(side) && (!edge.particle || isShortReadableEnglish(from.edge))
                    && !(edge.kana.length() > 1 && NOUN_PARTICLES.contains(edge.kana.substring(0, 1))
                        && from.edge.english && from.edge.end - from.edge.start >= 3)) {
                    linkCounts[LINK_SWITCH]++;
                }
                if (ctxSwitch && edge.start > 0) {
                    linkCounts[englishSentence ? LINK_SENTENCE_SWITCH : LINK_SWITCH]++;
                }
            }

            double cost = 0.0;
            for (int i = 0; i < LINK_COUNT; i++) {
                if (linkCounts[i] != 0) cost += linkCounts[i] * DEFAULT_LINK_WEIGHTS[i];
            }
            return cost;
        }

        private boolean particleSplitsEnglish(LatticeEdge particle, LatticeEdge english) {
            if (particle.english || particle.neutral || !particle.particle || particle.end != english.start) return false;
            String joined = lowerText.substring(particle.start, english.end);
            return Chars.allAsciiLower(joined) && words.isDictionaryWord(joined);
        }

        private boolean isShortReadableEnglish(LatticeEdge edge) {
            if (!edge.english || edge.end - edge.start > 2) return false;
            String span = text.substring(edge.start, edge.end);
            if (!Chars.allAsciiLower(span)) return false;
            RomajiDetector.RomajiAnalysis a = words.romaji.analyzeFragment(span);
            return a.isValid && a.partial.isEmpty();
        }

        private boolean isSandwiched(LatticeNode from, int englishStart) {
            LatticeNode run = from;
            boolean hasParticle = run.edge.particle;
            while (run.previous != null && !run.edge.english && !run.edge.neutral) {
                if (run.previous.edge.english || run.previous.edge.neutral) break;
                run = run.previous;
                hasParticle |= run.edge.particle;
            }
            LatticeNode before = run.previous;
            if (before == null || !before.edge.english || before.edge.end != run.edge.start
                || run.edge.start <= 0 || !Chars.isAsciiLetter(text.charAt(run.edge.start - 1))) {
                return false;
            }
            if (!hasParticle) return true;
            return words.isEnglishBoundPrefix(lowerText.substring(before.edge.start, run.edge.start))
                || words.isEnglishBoundPrefix(lowerText.substring(before.edge.start, englishStart));
        }

        private int nextState(int sk, LatticeEdge edge) {
            int side = sk & 3;
            boolean allEn = (sk & 8) != 0;
            boolean ctxSwitch = (sk & 64) != 0;
            boolean japanese = !edge.english && !edge.neutral;
            int nSide;
            boolean nParticle;
            boolean nAllEn;
            boolean nPrevEn;
            boolean nCtxSwitch;
            if (edge.english) {
                nSide = (side == SIDE_SENTENCE && !Chars.isAsciiLetter(text.charAt(edge.start)))
                    ? SIDE_SENTENCE : SIDE_ENGLISH;
                nParticle = false;
                nAllEn = allEn;
                nPrevEn = true;
                nCtxSwitch = ctxSwitch;
            } else if (edge.neutral) {
                nSide = side;
                nParticle = (sk & 4) != 0;
                nAllEn = allEn;
                nPrevEn = false;
                nCtxSwitch = ctxSwitch;
            } else {
                nSide = SIDE_JAPANESE;
                nParticle = edge.particle && !needsInflection(edge.kana);
                nAllEn = allEn && !edge.letters;
                nPrevEn = false;
                nCtxSwitch = false;
            }
            boolean nSokuon = japanese && edge.kana.endsWith("っ") && doubledAt(edge.end - 1);
            return stateKey(nSide, nParticle, nAllEn, nPrevEn, nSokuon, nCtxSwitch);
        }

        private void offerEdge(LatticeNode from, int sk, LatticeEdge edge, double cost) {
            int side = sk & 3;
            if (!edge.english && !edge.neutral) {
                boolean penalize = false;
                if (JapaneseLexicon.isInflectionAuxiliary(edge.kana)) {
                    if (isEnglishSide(side)
                        || (side == SIDE_NONE && edge.end < length)
                        || (from.previous != null && !from.edge.english && !from.edge.neutral
                            && !words.lexicon.canFollow(from.edge.kana, edge.kana))) {
                        penalize = true;
                    }
                } else if ("し".equals(edge.kana) && edge.particle
                    && !from.edge.english && !from.edge.neutral
                    && words.lexicon.isIrrealisForm(from.edge.kana)) {
                    penalize = true;
                }
                if (penalize) cost = unknownKana(edge.kana);
            }
            if (edge.english) cost += ENGLISH_TIE_BREAK + englishBias;
            double lc = computeLinkCost(from, sk, edge);
            offer(edge.end, nextState(sk, edge), new LatticeNode(from.cost + cost + lc, from, edge));
        }

        private Lexeme lex(int p) {
            int unit = p < unitsEnd ? unitAt[p] : -1;
            boolean technical = !kanaInput && englishLevel && isTechnicalWordBeforeSuru(text, p);
            int domain = (unit >= 0 && !kanaInput && englishLevel)
                ? readableStemDotSuffixEnd(prepared, learning, units, unit, pending) : -1;
            if (unit < 0 || kanaInput) return new Lexeme(-1, domain, technical);
            int forced = lexRuleEnd(p, unit);
            return new Lexeme(forced, domain, technical);
        }

        private int lexRuleEnd(int p, int unit) {
            int r = leadingDotfileEnd(prepared, learning, units, unit, pending, manual);
            if (r >= 0) return r;
            int u = userNameEnd(prepared, units, unit, pending, englishMentions);
            if (u >= 0) return rawEnd(u);
            if (!englishLevel) return -1;
            r = escapeEnd(learning, text, p);
            if (r >= 0) return r;
            int h = hyphenatedWordEnd(prepared, learning, units, unit, pending);
            if (h >= 0) return rawEnd(h);
            r = properNounWithSymbolsEnd(lowerText, p);
            if (r >= 0) return r;
            r = words.mathFunctionNameEnd(learning, lowerText, p);
            if (r >= 0) return r;
            int v = versionSuffixEnd(units, unit, pending);
            if (v >= 0) return rawEnd(v);
            return -1;
        }

        private int rawEnd(int endUnit) {
            return endUnit == units.size() ? length : prepared.rawOffsets[endUnit];
        }

        void run() {
            for (int p = 0; p < length; p++) {
                if (isBoundary(p)) step(p);
            }
        }

        private void step(int p) {
            List<WeightedEdge> japanese = japaneseEdges(prepared, units, text, p, unitOf, unitsEnd, pending, kanaInput);
            List<WeightedEdge> english = englishEdges(prepared, learning, text, p, unknown, kanaInput, manual,
                this::isBoundary, Boolean.TRUE.equals(precedingEnglish));
            int unit = p < unitsEnd ? unitAt[p] : -1;
            LatticeEdge neutral = (unit >= 0 && !isKanaUnit(units.get(unit)) && !isLetterUnit(units.get(unit)))
                ? new LatticeEdge(p, prepared.rawOffsets[unit + 1], false, units.get(unit).kana, false, false, true, false)
                : null;

            int basePos = p * STATE_COUNT * keep;
            for (int slot = 0; slot < STATE_COUNT * keep; slot++) {
                LatticeNode node = best[basePos + slot];
                if (node == null) continue;
                int sk = slot / keep;
                extend(p, unit, node, sk, japanese, english, neutral);
            }
        }

        private void extend(int p, int unit, LatticeNode node, int sk,
                            List<WeightedEdge> japanese, List<WeightedEdge> english, LatticeEdge neutral) {
            Lexeme lx = lexemes[p];
            int to = lx.forcedEnd;
            if (to < 0 && followsDomainDot(unit, sk)) {
                LatticeNode word = node.previous;
                int suffix = word != null && endsJapanese(word)
                    ? readableStemSuffixEnd(prepared, units, unit, pending)
                    : dotSuffixEnd(prepared, learning, units, unit, pending);
                if (suffix > p) to = suffix;
            }
            if (to > p) {
                offerEdge(node, sk, new LatticeEdge(p, to, true, "", false, false, false, false), KNOWN_ENGLISH_COST);
                return;
            }
            if (lx.technical) {
                for (WeightedEdge we : english) offerEdge(node, sk, we.edge, we.cost);
                return;
            }
            if (lx.domainEnd > p) {
                int lastDot = text.lastIndexOf('.', lx.domainEnd - 1);
                int letterCount = 0;
                for (int i = p; i < lastDot; i++) {
                    if (Chars.isAsciiLetter(text.charAt(i))) letterCount++;
                }
                offerEdge(node, sk, new LatticeEdge(p, lx.domainEnd, true, "", false, false, false, false),
                    KNOWN_ENGLISH_COST + READABLE_DOMAIN_LETTER_COST * letterCount);
            }
            if (keepsHalfWidthSymbol(unit, sk, node)) {
                offerEdge(node, sk, new LatticeEdge(p, p + 1, true, "", false, false, false, false), 0.0);
                return;
            }
            if (neutral != null) offerEdge(node, sk, neutral, 0.0);
            if (!(p < unitsEnd && unitAt[p] < 0 && !node.edge.english)) {
                for (WeightedEdge we : japanese) offerEdge(node, sk, we.edge, we.cost);
            }
            for (WeightedEdge we : english) offerEdge(node, sk, we.edge, we.cost);
        }

        /** After Japanese, an English word that reads as Japanese too (yo, no, kana): the end of a sentence. */
        private boolean endsJapanese(LatticeNode node) {
            if (node == null || node.edge == null || !node.edge.english) return false;
            LatticeNode before = node.previous;
            if (before == null || before.edge == null || before.edge.english || before.edge.neutral
                || before.edge.end <= before.edge.start) return false;
            String w = text.substring(node.edge.start, node.edge.end);
            return !w.isEmpty() && Chars.allAsciiLower(w) && isReadableName(w);
        }

        private boolean followsDomainDot(int unit, int sk) {
            boolean prevEn = (sk & 16) != 0;
            return unit > 0 && englishLevel && !kanaInput && ".".equals(units.get(unit - 1).raw) && prevEn;
        }

        private boolean keepsHalfWidthSymbol(int unit, int sk, LatticeNode word) {
            boolean allEn = (sk & 8) != 0;
            boolean prevEn = (sk & 16) != 0;
            if (unit < 0 || kanaInput || !isAsciiSymbol(units.get(unit)) || !prevEn) return false;
            boolean cond = allEn || (".".equals(units.get(unit).raw)
                && (endsJapanese(word) ? readableStemSuffixEnd(prepared, units, unit + 1, pending)
                    : dotSuffixEnd(prepared, learning, units, unit + 1, pending)) > unit + 1);
            return cond && keepsPunctuationAfterEnglish(units, unit, pending, punctuateAfterEnglish);
        }

        List<List<CompositionSegment>> alternatives(Boolean followingEnglish, int count) {
            List<FinalEntry> finals = new ArrayList<>();
            int basePos = length * STATE_COUNT * keep;
            for (int slot = 0; slot < STATE_COUNT * keep; slot++) {
                LatticeNode node = best[basePos + slot];
                if (node == null) continue;
                int sk = slot / keep;
                int side = sk & 3;
                boolean particle = (sk & 4) != 0;
                boolean sokuon = (sk & 32) != 0;
                double cost = node.cost;
                if (sokuon) cost += DEFAULT_LINK_WEIGHTS[LINK_DANGLING_SOKUON];
                if (Boolean.TRUE.equals(followingEnglish) && side == SIDE_JAPANESE && !particle) {
                    cost += DEFAULT_LINK_WEIGHTS[LINK_SWITCH];
                }
                if (Boolean.FALSE.equals(followingEnglish) && isEnglishSide(side) && node.edge.english) {
                    cost += DEFAULT_LINK_WEIGHTS[LINK_SWITCH];
                }
                finals.add(new FinalEntry(cost, node));
            }
            finals.sort(Comparator.comparingDouble(f -> f.cost));
            if (finals.isEmpty()) {
                return Collections.singletonList(Collections.singletonList(new CompositionSegment(false, "", text)));
            }
            double chosenCost = finals.get(0).cost;
            List<List<CompositionSegment>> alts = new ArrayList<>();
            alts.add(path(finals.get(0).node));
            for (int i = 1; i < finals.size() && alts.size() < count; i++) {
                FinalEntry fe = finals.get(i);
                if (fe.cost > chosenCost + ALTERNATIVE_MARGIN) break;
                List<CompositionSegment> segs = path(fe.node);
                if (!alts.contains(segs)) alts.add(segs);
            }
            return alts;
        }

        private List<CompositionSegment> path(LatticeNode last) {
            List<LatticeEdge> edges = new ArrayList<>();
            for (LatticeNode node = last; node != null && node.previous != null; node = node.previous) {
                edges.add(node.edge);
            }
            Collections.reverse(edges);
            return toSegments(prepared, text, unitAt, unitsEnd, edges);
        }
    }

    private interface BoundaryCheck {
        boolean test(int pos);
    }

    // ---- Edge builders ----

    private static boolean isNounParticle(String kana) {
        return NOUN_PARTICLES.contains(kana) || WordJudge.isSuruForm(kana)
            || "し".equals(kana) || "さ".equals(kana) || "せ".equals(kana);
    }

    private static boolean needsInflection(String kana) {
        return kana.length() >= 2 && (kana.endsWith("させ") || kana.endsWith("られ")
            || kana.endsWith("てい") || kana.endsWith("でい"));
    }

    private boolean isTechnicalWordBeforeSuru(String text, int start) {
        int runEnd = start;
        while (runEnd < text.length() && Chars.isAsciiLetter(text.charAt(runEnd))) runEnd++;
        for (int end = start + 1; end < runEnd && end - start <= MAX_SPAN; end++) {
            String word = text.substring(start, end);
            if (!Chars.allAsciiLower(word) || !words.isTechnicalEnglishWord(word) || words.isJapaneseOriginWord(word)) {
                continue;
            }
            String reading = words.romaji.convertLenient(word, true);
            if (reading.isEmpty() || !Chars.allHiraganaOrLongMark(reading) || JapaneseLexicon.isFunctionWord(reading)) {
                continue;
            }
            String next = words.romaji.convertLenient(Chars.toLowerAscii(text.substring(end, runEnd)), true);
            if (Chars.allHiraganaOrLongMark(next) && WordJudge.isSuruForm(next)) {
                if (next.startsWith("させ") && words.lexicon.ichidanStems.contains(reading)) continue;
                return true;
            }
        }
        return false;
    }

    private static double unknownKana(String kana) {
        double sum = 0.0;
        for (int i = 0; i < kana.length(); i++) {
            char c = kana.charAt(i);
            if (c == 'っ' || c == 'ー') sum += LIGHT_KANA_COST;
            else if (i > 0 && Chars.isSmallKana(c)) sum += 0.0;
            else sum += UNKNOWN_KANA_COST;
        }
        return sum;
    }

    private static boolean isKanaUnit(RomajiDetector.CompositionUnit u) {
        return !u.kana.isEmpty() && Chars.allHiraganaOrLongMark(u.kana);
    }

    private static boolean isLetterUnit(RomajiDetector.CompositionUnit u) {
        return u.kana.equals(u.raw) && !u.raw.isEmpty() && Chars.allAsciiLetters(u.raw);
    }

    private static int cRowSpellings(String text, int start, int end) {
        int count = 0;
        for (int i = start; i < end; i++) {
            if (text.charAt(i) == 'c' && (i + 1 >= text.length() || text.charAt(i + 1) != 'h')) count++;
        }
        return count;
    }

    private WeightedEdge japaneseEdge(int start, int end, String kana) {
        boolean particle = isNounParticle(kana);
        double cost = words.lexicon.commonWordCost(kana);
        if (!Double.isNaN(cost)) {
            return new WeightedEdge(new LatticeEdge(start, end, false, kana, true, particle, false, false), cost);
        }
        if (words.lexicon.phrases.contains(kana) || words.isUserJapanese(kana)) {
            return new WeightedEdge(new LatticeEdge(start, end, false, kana, true, false, false, false), JAPANESE_WORD_COST);
        }
        if (words.lexicon.katakana.contains(kana) || words.lexicon.brands.contains(kana)) {
            return new WeightedEdge(new LatticeEdge(start, end, false, kana, true, false, false, false), KATAKANA_WORD_COST);
        }
        if (words.lexicon.isRareWord(kana)) {
            return new WeightedEdge(new LatticeEdge(start, end, false, kana, true, false, false, false),
                kana.length() < 5 ? SHORT_RARE_WORD_COST : RARE_WORD_COST);
        }
        return new WeightedEdge(new LatticeEdge(start, end, false, kana, true, false, false, false), Double.NaN);
    }

    private final class JapaneseEdgeList {
        final List<WeightedEdge> edges = new ArrayList<>();
        final String text;
        final int start;
        boolean first = true;

        JapaneseEdgeList(String text, int start) {
            this.text = text;
            this.start = start;
        }

        void add(int end, String reading, boolean wordOnly) {
            WeightedEdge we = japaneseEdge(start, end, reading);
            double cost = we.cost;
            if (Double.isNaN(cost) && start > 0 && Chars.isAsciiDigit(text.charAt(start - 1))
                && words.lexicon.counters.contains(reading)) {
                cost = JAPANESE_WORD_COST;
            }
            if (first && !wordOnly) {
                double unk;
                if (reading.isEmpty()) unk = 0.0;
                else if (reading.length() == 1 && "ぁぃぅぇぉ".indexOf(reading.charAt(0)) >= 0 && text.charAt(start) == 'x') {
                    unk = LIGHT_KANA_COST;
                } else {
                    unk = unknownKana(reading);
                }
                cost = Double.isNaN(cost) ? unk : Math.min(cost, unk);
                first = false;
            }
            if (!Double.isNaN(cost)) {
                edges.add(new WeightedEdge(we.edge, cost + C_ROW_COST * cRowSpellings(text, start, end)));
            }
        }

        void addSuruPrefix(String kana) {
            edges.add(new WeightedEdge(new LatticeEdge(start, text.length(), false, kana, true, true, false, false),
                JAPANESE_WORD_COST));
        }

        void addLetter() {
            if (!Chars.isAsciiLower(text.charAt(start))) return;
            int len = text.length();
            int laughter = start;
            while (laughter < len && text.charAt(laughter) == 'w') laughter++;
            if (laughter > start && start > 0
                && (Chars.isAsciiLower(text.charAt(start - 1)) || text.charAt(start - 1) == '?' || text.charAt(start - 1) == '!')
                && (laughter == len || !Chars.isAsciiLetter(text.charAt(laughter)))) {
                edges.add(new WeightedEdge(
                    new LatticeEdge(start, laughter, false, text.substring(start, laughter), true, false, false, false),
                    UNKNOWN_LETTER_COST));
            }
            edges.add(new WeightedEdge(
                new LatticeEdge(start, start + 1, false, String.valueOf(text.charAt(start)), true, false, false, false),
                UNKNOWN_KANA_COST));
        }
    }

    private List<WeightedEdge> japaneseEdges(
        Prepared prepared, List<RomajiDetector.CompositionUnit> units, String text,
        int start, int[] unitOf, int unitsEnd, String pending, boolean kanaInput
    ) {
        JapaneseEdgeList list = new JapaneseEdgeList(text, start);
        if (start >= unitsEnd) {
            String sub = text.substring(start);
            if (Chars.anyAsciiUpper(sub)) return list.edges;
            String tail = words.romaji.convertLenient(Chars.toLowerAscii(sub), true);
            if (Chars.allHiraganaOrLongMark(tail)) list.add(text.length(), tail, false);
            else list.addLetter();
            return list.edges;
        }
        int u = unitOf[start];
        String kana = "";
        if (start == prepared.rawOffsets[u]) {
            if (isLetterUnit(units.get(u))) {
                list.addLetter();
                return list.edges;
            }
        } else {
            int nextUnit = -1;
            String restKana = null;
            if (!kanaInput) {
                int maxNext = Math.min(units.size(), u + 3);
                for (int next = u + 1; next <= maxNext; next++) {
                    if (next > u + 1) {
                        String raw = units.get(next - 1).raw;
                        if (raw.isEmpty() || !Chars.allAsciiLower(raw)) break;
                    }
                    String rest = text.substring(start, prepared.rawOffsets[next]);
                    if (Chars.anyAsciiUpper(rest)) break;
                    RomajiDetector.RomajiAnalysis a = words.romaji.analyzeFragment(rest);
                    if (a.isValid && a.partial.isEmpty()) {
                        nextUnit = next;
                        restKana = a.kana;
                        break;
                    }
                }
            }
            if (restKana == null) {
                list.addLetter();
                return list.edges;
            }
            kana = restKana;
            list.add(prepared.rawOffsets[nextUnit], kana, false);
            if (nextUnit == units.size()) addPending(list, kana, text.length(), unitsEnd, pending);
            u = nextUnit;
        }
        addWords(list, prepared, units, text, u, kana, unitsEnd, pending, kanaInput);
        if (start == prepared.rawOffsets[unitOf[start]]) addLoanwords(list, prepared, units, start, u);
        return list.edges;
    }

    private static void addLoanwords(
        JapaneseEdgeList list, Prepared prepared, List<RomajiDetector.CompositionUnit> units, int start, int u
    ) {
        StringBuilder reading = new StringBuilder();
        for (int k = u; k < units.size() && prepared.rawOffsets[k + 1] - start <= MAX_SPAN; k++) {
            RomajiDetector.CompositionUnit unit = units.get(k);
            if (!isKanaUnit(unit) || Chars.anyAsciiUpper(unit.raw)) break;
            reading.append(unit.kana);
            String r = reading.toString();
            boolean hasLoanSound = false;
            for (String s : LOANWORD_SOUNDS) {
                if (r.contains(s)) {
                    hasLoanSound = true;
                    break;
                }
            }
            if (hasLoanSound) {
                int moras = 0;
                for (int i = 0; i < r.length(); i++) {
                    if (!Chars.isSmallKana(r.charAt(i))) moras++;
                }
                list.edges.add(new WeightedEdge(
                    new LatticeEdge(start, prepared.rawOffsets[k + 1], false, r, true, false, false, false),
                    Math.max(UNKNOWN_KANA_COST, LOANWORD_MORA_COST * moras)));
            }
        }
    }

    private void addWords(
        JapaneseEdgeList list, Prepared prepared, List<RomajiDetector.CompositionUnit> units,
        String text, int u, String kana, int unitsEnd, String pending, boolean kanaInput
    ) {
        for (int k = u; k < units.size(); k++) {
            if (!list.first && !isWordPrefix(kana)) break;
            RomajiDetector.CompositionUnit unit = units.get(k);
            if (!isKanaUnit(unit) || (!kanaInput && Chars.anyAsciiUpper(unit.raw))) break;
            int from = prepared.rawOffsets[k];
            if (!kanaInput && !list.first) {
                int limit = prepared.rawOffsets[k + 1];
                for (int end = from + 1; end < limit; end++) {
                    RomajiDetector.RomajiAnalysis head = words.romaji.analyzeFragment(
                        Chars.toLowerAscii(text.substring(from, end)));
                    if (head.isValid && head.partial.isEmpty()) {
                        list.add(end, kana + head.kana, true);
                    }
                }
            }
            kana = kana + unit.kana;
            list.add(prepared.rawOffsets[k + 1], kana, false);
            if (k + 1 == units.size()) addPending(list, kana, text.length(), unitsEnd, pending);
        }
    }

    private boolean isWordPrefix(String kana) {
        return words.lexicon.commonHasPrefix(kana)
            || words.lexicon.rareHasPrefix(kana)
            || words.lexicon.katakana.hasPrefix(kana)
            || words.lexicon.brands.hasPrefix(kana)
            || words.lexicon.phrases.hasPrefix(kana)
            || words.hasUserJapanesePrefix(kana);
    }

    private void addPending(JapaneseEdgeList list, String kana, int length, int unitsEnd, String pending) {
        if (unitsEnd == length) {
            if (!kana.isEmpty()) {
                for (String form : WordJudge.SURU_FORMS) {
                    if (form.length() > kana.length() && form.startsWith(kana)) {
                        list.addSuruPrefix(kana);
                        break;
                    }
                }
            }
            return;
        }
        if (Chars.anyAsciiUpper(pending)) return;
        String tail = words.romaji.convertLenient(Chars.toLowerAscii(pending), true);
        if (Chars.allHiraganaOrLongMark(tail)) {
            list.add(length, kana + tail, false);
        } else if (isPendingSuruForm(kana, pending)) {
            list.addSuruPrefix(kana);
        }
    }

    private boolean isPendingSuruForm(String kana, String pending) {
        if (!Chars.allAsciiLower(pending)) return false;
        String vowels = "aiueo";
        for (int i = 0; i < vowels.length(); i++) {
            String next = words.romaji.convertLenient(pending + vowels.charAt(i), true);
            if (WordJudge.isSuruForm(kana + next)) return true;
        }
        return false;
    }

    private List<WeightedEdge> englishEdges(
        Prepared prepared, LanguageMemory.View learning, String text, int start, int[] unknown,
        boolean kanaInput, boolean manual, BoundaryCheck isBoundary, boolean afterEnglish
    ) {
        List<WeightedEdge> edges = new ArrayList<>();
        if (!Chars.isAsciiLetter(text.charAt(start))) return edges;
        if (manual && !Chars.isAsciiUpper(text.charAt(start))) return edges;
        int len = text.length();
        for (int end = start + 1; end <= len && end - start <= MAX_SPAN; end++) {
            char c = text.charAt(end - 1);
            if (!Chars.isAsciiLetter(c) && c != '\'') break;
            if (!isBoundary.test(end)) continue;
            addEnglishSpan(edges, prepared, learning, text, start, end, unknown, kanaInput, afterEnglish);
        }
        return edges;
    }

    private void addEnglishSpan(
        List<WeightedEdge> edges, Prepared prepared, LanguageMemory.View learning, String text,
        int start, int end, int[] unknown, boolean kanaInput, boolean afterEnglish
    ) {
        String span = text.substring(start, end);
        String lower = Chars.toLowerAscii(span);
        if (span.indexOf('\'') >= 0) {
            if (isContraction(learning, span)) {
                edges.add(new WeightedEdge(new LatticeEdge(start, end, true, "", false, false, false, false), KNOWN_ENGLISH_COST));
            }
        } else if (words.isWordCasing(span) && words.isLatticeEnglishWord(learning, lower)
            && (span.length() > 1 || standalone(text, start, end, afterEnglish))
            && !words.isLowercaseJapaneseProperNoun(learning, span)) {
            addKnownWord(edges, learning, span, lower, start, end, kanaInput);
        } else if (Boolean.FALSE.equals(learning.get(lower))) {
            edges.add(new WeightedEdge(
                new LatticeEdge(start, end, false, words.romaji.convertLenient(lower, true), true, false, false, false),
                JAPANESE_WORD_COST));
        } else if (!kanaInput && end == text.length() && span.length() >= 4 && Chars.allAsciiLower(span)
            && unknown[Math.max(start, Math.min(end, prepared.raw.length()))] > unknown[start]
            && words.isEnglishPrefix(span)) {
            edges.add(new WeightedEdge(new LatticeEdge(start, end, true, "", false, false, false, false), ENGLISH_PREFIX_COST));
        } else if (!kanaInput && unknown[end] > unknown[start]) {
            edges.add(unknownWordEdge(start, end, span));
        }
    }

    private void addKnownWord(
        List<WeightedEdge> edges, LanguageMemory.View learning, String span, String lower,
        int start, int end, boolean kanaInput
    ) {
        double cost;
        if (Boolean.TRUE.equals(learning.get(lower))) {
            cost = LEARNED_ENGLISH_COST;
        } else {
            cost = (words.isReadableEnglish(lower) ? READABLE_ENGLISH_COST : KNOWN_ENGLISH_COST)
                + (span.length() <= 2 && Chars.allAsciiLower(span) ? SHORT_ENGLISH_COST : 0.0);
        }
        if (kanaInput && span.length() >= 4) cost += KANA_INPUT_ENGLISH_BIAS;
        if (Chars.allAsciiLower(span) && words.isJapaneseOriginWord(span)) {
            String reading = words.romaji.convertLenient(span, true);
            if (Chars.allHiraganaOrLongMark(reading)) {
                edges.add(new WeightedEdge(new LatticeEdge(start, end, false, reading, true, false, false, false),
                    JAPANESE_WORD_COST));
            }
        }
        edges.add(new WeightedEdge(new LatticeEdge(start, end, true, "", false, false, false, false), cost));
    }

    private WeightedEdge unknownWordEdge(int start, int end, String span) {
        boolean name = span.length() >= 3 && Chars.isAsciiUpper(span.charAt(0)) && Chars.isAsciiLower(span.charAt(1));
        double cost;
        if (name && words.isJapaneseName(span)) {
            cost = KNOWN_ENGLISH_COST;
        } else {
            cost = 0.0;
            for (int i = 0; i < span.length(); i++) {
                cost += Chars.isAsciiUpper(span.charAt(i)) ? UNKNOWN_UPPER_COST : (name ? NAME_LETTER_COST : UNKNOWN_LETTER_COST);
            }
        }
        return new WeightedEdge(new LatticeEdge(start, end, true, "", false, false, false, name), cost);
    }

    private static boolean standalone(String text, int start, int end, boolean afterEnglish) {
        boolean leftOk = start == 0 ? afterEnglish : !Chars.isAsciiLetter(text.charAt(start - 1));
        boolean rightOk = end == text.length() || !Chars.isAsciiLetter(text.charAt(end));
        return leftOk && rightOk;
    }

    private List<CompositionSegment> toSegments(
        Prepared prepared, String text, int[] unitAt, int unitsEnd, List<LatticeEdge> edges
    ) {
        List<CompositionSegment> segments = new ArrayList<>();
        for (LatticeEdge edge : edges) {
            String raw = text.substring(edge.start, edge.end);
            String kana = edge.english ? "" : edgeKana(prepared, text, unitAt, unitsEnd, edge);
            String pend = (!edge.english && edge.end > unitsEnd)
                ? text.substring(Math.max(edge.start, unitsEnd), edge.end) : "";
            if (!segments.isEmpty() && !edge.english && !segments.get(segments.size() - 1).isEnglish) {
                CompositionSegment last = segments.get(segments.size() - 1);
                segments.set(segments.size() - 1,
                    new CompositionSegment(false, last.kana + kana, last.raw + raw, last.pending + pend));
            } else {
                segments.add(new CompositionSegment(edge.english, kana, raw, pend));
            }
        }
        if (segments.isEmpty()) segments.add(new CompositionSegment(false, "", text));
        return segments;
    }

    private String edgeKana(Prepared prepared, String text, int[] unitAt, int unitsEnd, LatticeEdge edge) {
        int end = Math.min(edge.end, unitsEnd);
        if (edge.start >= end) return "";
        if (unitAt[edge.start] >= 0 && unitAt[end] >= 0) {
            return prepared.kanaRange(unitAt[edge.start], unitAt[end]);
        }
        if (edge.end <= unitsEnd) return edge.kana;
        return words.romaji.convertLenient(Chars.toLowerAscii(text.substring(edge.start, end)), false).replace('-', 'ー');
    }

    // ---- Lexeme rules ----

    private static int userNameEnd(
        Prepared prepared, List<RomajiDetector.CompositionUnit> units, int start, String pending, boolean englishMentions
    ) {
        int n = units.size();
        if (!isNameUnit(units.get(start)) || (start > 0 && isNameUnit(units.get(start - 1)))) return -1;
        boolean mention = start > 0 && "@".equals(units.get(start - 1).raw);
        int end = nameUnitsEnd(units, start);
        while (mention && end + 1 < n && (".".equals(units.get(end).raw) || "-".equals(units.get(end).raw))
            && isNameUnit(units.get(end + 1))) {
            end = nameUnitsEnd(units, end + 1);
        }
        String name = prepared.rawRange(start, end) + (end == n ? pending : "");
        if (!Chars.anyAsciiLetter(name)) return -1;
        int beforeAt = -1;
        if (mention && start >= 2) {
            String prev = units.get(start - 2).raw;
            if (!prev.isEmpty()) beforeAt = prev.charAt(prev.length() - 1);
        }
        boolean mentionAtStart = mention && Chars.mentionStartsAfter(beforeAt);
        if ((mention && (englishMentions || !mentionAtStart)) || name.indexOf('_') >= 0) return end;
        if (start == 0) return emailLocalPartEnd(units, end, pending);
        String prevRaw = units.get(start - 1).raw;
        if (" ".equals(prevRaw) || "<".equals(prevRaw) || "(".equals(prevRaw) || "\"".equals(prevRaw)
            || "'".equals(prevRaw) || ":".equals(prevRaw) || ",".equals(prevRaw)) {
            return emailLocalPartEnd(units, end, pending);
        }
        return -1;
    }

    private static boolean isNameUnit(RomajiDetector.CompositionUnit u) {
        if (u.raw.isEmpty()) return false;
        for (int i = 0; i < u.raw.length(); i++) {
            char c = u.raw.charAt(i);
            if (!Chars.isAsciiLetterOrDigit(c) && c != '_') return false;
        }
        return true;
    }

    private static int nameUnitsEnd(List<RomajiDetector.CompositionUnit> units, int start) {
        int end = start;
        while (end < units.size() && isNameUnit(units.get(end))) end++;
        return end;
    }

    private static int emailLocalPartEnd(List<RomajiDetector.CompositionUnit> units, int end, String pending) {
        int n = units.size();
        int local = end;
        while (local + 1 < n && (".".equals(units.get(local).raw) || "-".equals(units.get(local).raw)
            || "+".equals(units.get(local).raw)) && isNameUnit(units.get(local + 1))) {
            local = nameUnitsEnd(units, local + 1);
        }
        if (local >= n || !"@".equals(units.get(local).raw)) return -1;
        boolean domainStarts;
        if (local + 1 < n) {
            String r = units.get(local + 1).raw;
            domainStarts = !r.isEmpty() && Chars.isAsciiLetter(r.charAt(0));
        } else {
            domainStarts = local + 1 == n && !pending.isEmpty() && Chars.isAsciiLetter(pending.charAt(0));
        }
        return domainStarts ? local + 1 : -1;
    }

    private int readableStemDotSuffixEnd(
        Prepared prepared, LanguageMemory.View learning, List<RomajiDetector.CompositionUnit> units, int start, String pending
    ) {
        if (start > 0 && Chars.allAsciiLetters(units.get(start - 1).raw)) return -1;
        int dot = start;
        if (dot >= units.size() || !Chars.allAsciiLetters(units.get(dot).raw)) return -1;
        if (Chars.isAsciiUpper(units.get(dot).raw.charAt(0))) return -1;
        while (dot < units.size() && Chars.allAsciiLetters(units.get(dot).raw)) dot++;
        if (dot >= units.size() || !".".equals(units.get(dot).raw)) return -1;
        String full = prepared.raw + pending;
        int afterDotOffset = prepared.rawOffsets[dot + 1];
        if (afterDotOffset < full.length() && Chars.isAsciiUpper(full.charAt(afterDotOffset))) return -1;
        String stem = prepared.rawRange(start, dot);
        for (int k = start + 1; k < dot; k++) {
            String tail = prepared.rawRange(k, dot);
            if (!words.isKnownEnglishWord(learning, tail)) continue;
            RomajiDetector.RomajiAnalysis a = words.romaji.analyze(Chars.toLowerAscii(prepared.rawRange(start, k)));
            if (!a.isValid || !a.partial.isEmpty() || a.kana.isEmpty()) continue;
            char lastKana = a.kana.charAt(a.kana.length() - 1);
            if (Chars.isAsciiUpper(tail.charAt(0)) || "のはをがにでともへ".indexOf(lastKana) >= 0) return -1;
        }
        if (words.isKnownEnglishWord(learning, stem) && !words.isLowercaseJapaneseProperNoun(learning, stem)) {
            return -1;
        }
        boolean readableStem = isReadableName(Chars.toLowerAscii(stem));
        if (readableStem && stem.length() > MAX_READABLE_DOMAIN_STEM) return -1;
        int suffix = readableStem || stem.length() > MAX_READABLE_DOMAIN_STEM ? readableStemSuffixEnd(prepared, units, dot + 1, pending)
            : dotSuffixEnd(prepared, learning, units, dot + 1, pending);
        return (suffix > afterDotOffset && afterDotOffset < full.length() && !Chars.isAsciiDigit(full.charAt(afterDotOffset)))
            ? suffix : -1;
    }

    private int leadingDotfileEnd(
        Prepared prepared, LanguageMemory.View learning, List<RomajiDetector.CompositionUnit> units,
        int start, String pending, boolean manual
    ) {
        if (manual || start != 0 || units.isEmpty() || !".".equals(units.get(0).raw)) return -1;
        if (isNumberThenJapanese(units, 1, pending)) return -1;
        return dotSuffixEnd(prepared, learning, units, 1, pending);
    }

    /** Digits and readable romaji from [start] to the end (.10ikoudeha): a number, not a name. */
    private boolean isNumberThenJapanese(List<RomajiDetector.CompositionUnit> units, int start, String pending) {
        StringBuilder b = new StringBuilder();
        for (int i = start; i < units.size(); i++) b.append(units.get(i).raw);
        String rest = Chars.toLowerAscii(b.append(pending).toString());
        int n = 0;
        while (n < rest.length() && Chars.isAsciiDigit(rest.charAt(n))) n++;
        if (n == 0 || n == rest.length()) return false;
        String word = rest.substring(n);
        if (DIGIT_EXTENSIONS.contains(rest) || RomajiDetector.isUnitWord(word) || SHORT_UNITS.contains(word)) return false;
        for (int i = 0; i < word.length(); i++) if (!Chars.isAsciiLetter(word.charAt(i)) && word.charAt(i) != '-') return false;
        return isReadableName(word);
    }

    /** Where a known extension with a digit ends in [label], a particle after it; or -1. */
    private int particleAfterDigitExtension(String label) {
        for (int k = 2; k < label.length() && k <= 7; k++) {
            if (!DIGIT_EXTENSIONS.contains(label.substring(0, k))) continue;
            String rest = label.substring(k);
            for (String p : TRAILING_PARTICLES) {
                if (rest.startsWith(p) && (rest.length() == p.length() || isReadableName(rest.substring(p.length())))) return k;
            }
        }
        return -1;
    }

    /** After a stem that reads as Japanese only a real domain or extension makes a name. */
    private int readableStemSuffixEnd(Prepared prepared, List<RomajiDetector.CompositionUnit> units, int start, String pending) {
        int n = units.size();
        int end = suffixPartsEnd(units, start);
        while (end + 1 < n && (".".equals(units.get(end).raw) || "/".equals(units.get(end).raw) || "-".equals(units.get(end).raw))
            && isSuffixPart(units.get(end + 1))) {
            end = suffixPartsEnd(units, end + 1);
        }
        String lower = Chars.toLowerAscii(prepared.rawRange(start, end) + (end == n ? pending : ""));
        int rawEnd = prepared.rawOffsets[end] + (end == n ? pending.length() : 0);
        int slash = lower.indexOf('/');
        String host = slash < 0 ? lower : lower.substring(0, slash);
        String[] labels = host.split("\\.", -1);
        if (labels.length > 3) return -1;
        for (int i = 0; i + 1 < labels.length; i++) {
            if (labels[i].isEmpty() || labels[i].length() > 12) return -1;
        }
        String last = labels[labels.length - 1];
        if (isKnownReadableStemSuffix(last)) return rawEnd;
        if (slash >= 0) return -1;
        if (isReadableName(last)) return -1;  // netto is ねっと, not .net + と
        for (int k = Math.min(7, last.length() - 1); k >= 2; k--) {
            if (!isKnownReadableStemSuffix(last.substring(0, k))) continue;
            String rest = last.substring(k);
            for (String p : TRAILING_PARTICLES) {
                if (rest.startsWith(p) && (rest.length() == p.length() || isReadableName(rest.substring(p.length())))) {
                    return prepared.rawOffsets[start] + host.length() - last.length() + k;
                }
            }
        }
        return -1;
    }

    private int dotSuffixEnd(
        Prepared prepared, LanguageMemory.View learning, List<RomajiDetector.CompositionUnit> units, int start, String pending
    ) {
        int n = units.size();
        int end = suffixPartsEnd(units, start);
        while (end + 1 < n && (".".equals(units.get(end).raw) || "/".equals(units.get(end).raw) || "-".equals(units.get(end).raw))
            && isSuffixPart(units.get(end + 1))) {
            end = suffixPartsEnd(units, end + 1);
        }
        String name = prepared.rawRange(start, end) + (end == n ? pending : "");
        if (!Chars.anyAsciiLetter(name)) return -1;
        String lower = Chars.toLowerAscii(name);
        int lastSep = Math.max(lower.lastIndexOf('.'), lower.lastIndexOf('/'));
        String lastLabel = lower.substring(lastSep + 1);
        int rawEndOfEnd = prepared.rawOffsets[end] + (end == n ? pending.length() : 0);
        if (isKnownSuffix(lower) || isKnownSuffix(lastLabel)) return rawEndOfEnd;
        int digitExt = particleAfterDigitExtension(lastLabel);
        if (digitExt > 0) return prepared.rawOffsets[start] + lastSep + 1 + digitExt;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (Chars.isAsciiDigit(c) || c == '/' || c == '_' || c == '+') return rawEndOfEnd;
        }
        boolean readable = isReadableName(lower);
        int stemLen = particleAfterShortSuffix(learning, lower, readable);
        if (stemLen > 0) return prepared.rawOffsets[start] + stemLen;
        if (!readable) {
            int split = japaneseAfterUnreadable(prepared, units, start, end, pending);
            if (split >= 0) return prepared.rawOffsets[split] + (split == n ? pending.length() : 0);
        }
        return readable ? -1 : rawEndOfEnd;
    }

    private static boolean isSuffixPart(RomajiDetector.CompositionUnit u) {
        if (u.raw.isEmpty()) return false;
        for (int i = 0; i < u.raw.length(); i++) {
            char c = u.raw.charAt(i);
            if (!Chars.isAsciiLetterOrDigit(c) && c != '_' && c != '+') return false;
        }
        return true;
    }

    private static int suffixPartsEnd(List<RomajiDetector.CompositionUnit> units, int start) {
        int end = start;
        while (end < units.size() && isSuffixPart(units.get(end))) end++;
        return end;
    }

    private static boolean isKnownSuffix(String label) {
        return DOMAIN_SUFFIXES.contains(label) || FILE_EXTENSIONS.contains(label);
    }

    private boolean isReadableName(String text) {
        int len = text.length();
        int s = 0;
        for (int i = 0; i <= len; i++) {
            if (i == len || text.charAt(i) == '.' || text.charAt(i) == '-') {
                String label = text.substring(s, i);
                RomajiDetector.RomajiAnalysis a = words.romaji.analyze(label);
                if (!a.isValid || (!a.partial.isEmpty() && !"n".equals(a.partial))) return false;
                s = i + 1;
            }
        }
        return true;
    }

    private int particleAfterShortSuffix(LanguageMemory.View learning, String lower, boolean readable) {
        for (int k = 1; k <= 4 && k < lower.length(); k++) {
            String stem = lower.substring(0, k);
            String rest = lower.substring(k);
            String particle = null;
            for (String p : TRAILING_PARTICLES) {
                if (rest.startsWith(p)) {
                    particle = p;
                    break;
                }
            }
            if (particle == null) continue;
            String after = rest.substring(particle.length());
            if ((readable ? DOMAIN_SUFFIXES.contains(stem) : isKnownSuffix(stem))
                && (after.isEmpty() || isReadableName(after) || (stem.length() >= 3 && words.isKnownEnglishWord(learning, after)))) {
                return k;
            }
            if (!readable && !after.isEmpty() && isReadableName(rest) && !isReadableName(stem)) return k;
        }
        return -1;
    }

    private int japaneseAfterUnreadable(
        Prepared prepared, List<RomajiDetector.CompositionUnit> units, int start, int end, String pending
    ) {
        for (int k = start + 1; k < end; k++) {
            String stem = Chars.toLowerAscii(prepared.rawRange(start, k));
            if (isReadableName(stem)) continue;
            String rest = Chars.toLowerAscii(prepared.rawRange(k, end) + (end == units.size() ? pending : ""));
            if (!isReadableName(rest)) continue;
            String particle = "";
            for (String p : TRAILING_PARTICLES) {
                if (rest.startsWith(p)) {
                    particle = p;
                    break;
                }
            }
            String kana = words.romaji.convertLenient(rest.substring(particle.length()), true);
            for (int len = 3; len <= kana.length(); len++) {
                if (words.lexicon.hasCommonWord(kana, 0, len) || words.lexicon.katakana.contains(kana, 0, len)) {
                    return k;
                }
            }
        }
        return -1;
    }

    private int properNounWithSymbolsEnd(String text, int start) {
        int end = -1;
        boolean nonLetter = false;
        boolean letter = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c <= ' ' || c >= 0x7f) break;
            if (!words.properNouns.hasPrefix(text, start, i + 1)) break;
            nonLetter |= !Chars.isAsciiLetter(c);
            letter |= Chars.isAsciiLetter(c);
            if (nonLetter && letter && words.properNouns.contains(text, start, i + 1)) end = i + 1;
        }
        return end;
    }

    private int escapeEnd(LanguageMemory.View learning, String text, int p) {
        if (text.charAt(p) != '\\' || p + 1 >= text.length() || !Chars.isAsciiLetter(text.charAt(p + 1))) return -1;
        int end = p + 1;
        while (end < text.length() && Chars.isAsciiLetter(text.charAt(end))) end++;
        String letters = Chars.toLowerAscii(text.substring(p + 1, end));
        boolean whole = words.isLatticeEnglishWord(learning, letters);
        if (!whole) {
            RomajiDetector.RomajiAnalysis a = words.romaji.analyzeFragment(letters.substring(1));
            whole = !(a.isValid && (a.partial.isEmpty() || "n".equals(a.partial)));
        }
        return whole ? end : p + 2;
    }

    private int hyphenatedWordEnd(
        Prepared prepared, LanguageMemory.View learning, List<RomajiDetector.CompositionUnit> units, int start, String pending
    ) {
        int n = units.size();
        boolean afterJapaneseRomaji = start > 0 && Chars.allAsciiLetters(units.get(start - 1).raw)
            && !units.get(start - 1).kana.equals(units.get(start - 1).raw);
        if (start > 0 && Chars.allAsciiLetters(units.get(start - 1).raw) && !afterJapaneseRomaji) return -1;
        int dash = start;
        while (dash < n && Chars.allAsciiLetters(units.get(dash).raw)) dash++;
        if (dash == start || dash >= n || !"-".equals(units.get(dash).raw)) return -1;
        for (int end = n; end > dash + 1; end--) {
            String word = Chars.toLowerAscii(prepared.rawRange(start, end) + (end == n ? pending : ""));
            if (afterJapaneseRomaji ? WordJudge.NUMERIC_HYPHENATED_WORDS.contains(word)
                : words.isHyphenatedEnglishWord(learning, word)) {
                return end;
            }
        }
        return -1;
    }

    private static int versionSuffixEnd(List<RomajiDetector.CompositionUnit> units, int start, String pending) {
        int n = units.size();
        if (!"-".equals(units.get(start).raw)) return -1;
        int before = start;
        for (int part = 0; part < 3; part++) {
            int digits = before;
            while (before > 0 && Chars.allAsciiDigits(units.get(before - 1).raw)) before--;
            if (before == digits || (part < 2 && (before == 0 || !".".equals(units.get(--before).raw)))) return -1;
        }
        int end = -1;
        String name = "";
        int k = start + 1;
        for (; k < n; k++) {
            String nextName = name + Chars.toLowerAscii(units.get(k).raw);
            if (!anyPrereleaseStartsWith(nextName)) break;
            name = nextName;
            if (PRERELEASE_NAMES.contains(name)) end = k + 1;
        }
        if (k == n && name.length() + pending.length() > 0 && anyPrereleaseStartsWith(name + Chars.toLowerAscii(pending))) {
            return n;
        }
        if (end < 0) return -1;
        while (end < n && Chars.allAsciiDigits(units.get(end).raw)) end++;
        while (end + 1 < n && ".".equals(units.get(end).raw) && Chars.allAsciiDigits(units.get(end + 1).raw)) {
            end++;
            while (end < n && Chars.allAsciiDigits(units.get(end).raw)) end++;
        }
        return end;
    }

    private static boolean anyPrereleaseStartsWith(String prefix) {
        for (String p : PRERELEASE_NAMES) {
            if (p.startsWith(prefix)) return true;
        }
        return false;
    }

    private boolean isContraction(LanguageMemory.View learning, String span) {
        int ap = span.indexOf('\'');
        if (ap <= 0 || ap != span.lastIndexOf('\'')) return false;
        String stem = Chars.toLowerAscii(span.substring(0, ap));
        String suffix = Chars.toLowerAscii(span.substring(ap + 1));
        if (suffix.isEmpty() && stem.length() >= 3 && stem.endsWith("in") && Chars.allAsciiLower(stem)) {
            return words.isKnownEnglishWord(learning, stem + "g");
        }
        if (!Chars.allAsciiLower(stem)) return false;
        if (!("t".equals(suffix) || "s".equals(suffix) || "re".equals(suffix)
            || "ve".equals(suffix) || "ll".equals(suffix) || "d".equals(suffix) || "m".equals(suffix))) {
            return false;
        }
        if ("t".equals(suffix)) return stem.length() >= 2 && stem.charAt(stem.length() - 1) == 'n';
        return "i".equals(stem) || words.isDictionaryWord(stem) || words.properNouns.contains(stem);
    }

    private static boolean keepsPunctuationAfterEnglish(
        List<RomajiDetector.CompositionUnit> units, int i, String pending, boolean punctuateAfterEnglish
    ) {
        String r = units.get(i).raw;
        if ((!",".equals(r) && !".".equals(r)) || !punctuateAfterEnglish) return true;
        String next = i + 1 < units.size() ? units.get(i + 1).raw : pending;
        return ".".equals(r) && !next.isEmpty() && Chars.isAsciiLetterOrDigit(next.charAt(0));
    }

    private static boolean isAsciiSymbol(RomajiDetector.CompositionUnit u) {
        if (u.raw.length() != 1) return false;
        char c = u.raw.charAt(0);
        return c >= '!' && c <= '~' && !Chars.isAsciiLetterOrDigit(c) && c != '[' && c != ']';
    }
}
