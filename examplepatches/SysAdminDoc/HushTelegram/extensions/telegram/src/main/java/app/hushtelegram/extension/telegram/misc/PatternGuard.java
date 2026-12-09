/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Whether a pattern from a rules file someone picked could run for minutes on one link (#142).
 * Android's regex engine has no time limit and copies a link before matching it, so a slow pattern
 * can't be stopped once it starts: it has to be turned away before it ever runs.
 *
 * <p>Two shapes make a backtracking engine slow. A repeated group whose passes can split the same
 * text more than one way, {@code (a+)+}, {@code (a|a)*} or {@code (a?a?)*}, takes time doubling with
 * every character. Such a group passes only when every pass starts, or every pass ends, on a
 * character nothing else in the group can take, the way ClearURLs' own {@code (?:[a-z0-9-]+\.)*}
 * ends each pass on its dot, which leaves one way to split. And a row of repeats that can all take
 * the same character, {@code a*a*a*b}, takes time growing with the link's length to the power of the
 * row's length. A row of two is quick on the longest link a picked list runs on, three isn't. Fixed
 * text right after a repeat pins down where it can stop, since text that can't overlap itself for p
 * characters turns up at most once in p; a short repeat like {@code s?} counts only its own few
 * ways; a search not tied to the link's start tries every start, which counts as one more repeat;
 * and a repeat that ends a search with nothing after it never has to give anything back, so it
 * counts for nothing. ClearURLs' own {@code ^https?:\/\/.*?awin1\.com\/.*?ued=([^&]+)} passes that
 * way, while {@code .*a.*a.*b} doesn't.
 *
 * <p>Back-references, quoted runs and comment mode aren't read at all, so a pattern holding one is
 * turned away, as is any pattern this reader can't follow.
 */
final class PatternGuard {
    private PatternGuard() {}

    /** A counted repeat allowing more than this many counts as one with no end. */
    static final int WIDE = 16;
    /**
     * A picked list runs only on links up to 2 to the power of this many characters, and a row of
     * repeats may split one at most this many bits twice over, the work of two free repeats.
     */
    static final int LINK_BITS = 11;
    /** The most fixed characters read to learn how often a run of them can turn up. */
    private static final int FIXED_READ = 64;

    /** The characters a piece is tried on to learn what it can take. */
    private static final String SAMPLES;

    static {
        StringBuilder all = new StringBuilder("\t\n\r");
        for (char c = 0x20; c < 0x7f; c++) all.append(c);
        // A Latin letter with an accent, a Cyrillic letter and a Chinese one.
        all.append((char) 0xe9).append((char) 0x416).append((char) 0x4e2d);
        SAMPLES = all.toString();
    }

    private static final Pattern COUNT = Pattern.compile("(\\d{1,6})(,(\\d{0,6}))?");

    /** Whether [regex] could run long on some link. A pattern this can't read counts as one that could. */
    static boolean couldStall(String regex) {
        return couldStall(regex, new HashMap<>());
    }

    /**
     * The same, sharing what [known] already learned about pieces (a list repeats the same few
     * hundred classes), so a whole rules file is read quickly.
     */
    static boolean couldStall(String regex, Map<String, BitSet> known) {
        try {
            Parser parser = new Parser(regex);
            List<List<Piece>> top = parser.alternatives();
            if (parser.at != regex.length()) return true;
            Checker checker = new Checker(known);
            for (List<Piece> alternative : top) checker.row(alternative, !anchored(alternative), true);
            for (List<Piece> alternative : top) checker.groups(alternative);
            return false;
        } catch (Refused refused) {
            return true;
        } catch (RuntimeException unreadable) {
            return true;
        }
    }

    private static boolean anchored(List<Piece> alternative) {
        return !alternative.isEmpty() && alternative.get(0).anchor;
    }

    /** Thrown where a pattern is turned away; it carries no stack. */
    private static final class Refused extends Exception {
        Refused() {
            super(null, null, false, false);
        }
    }

    /** One piece of a pattern: a character or class, a group, or something that takes no text. */
    private static final class Piece {
        /** An atom's own text, compiled on its own to learn what it takes; null for a group. */
        final String source;
        /** A group's alternatives; null for an atom. */
        final List<List<Piece>> body;
        /** Takes no text: ^, $, \b, a lookaround. */
        final boolean zeroWidth;
        /** ^, \A or \G: the match starts where the search does. */
        final boolean anchor;
        int min = 1;
        /** -1 for no end. */
        int max = 1;
        /** A possessive repeat or an atomic group, which never gives back what it took. */
        boolean possessive;
        BitSet set;

        Piece(String source, List<List<Piece>> body, boolean zeroWidth, boolean anchor) {
            this.source = source;
            this.body = body;
            this.zeroWidth = zeroWidth;
            this.anchor = anchor;
        }

        boolean wide() {
            return !possessive && !zeroWidth && (max == -1 || max > WIDE);
        }
    }

    private static final class Parser {
        final String regex;
        int at;

        Parser(String regex) {
            this.regex = regex;
        }

        private boolean next(String text) {
            return regex.startsWith(text, at);
        }

        List<List<Piece>> alternatives() throws Refused {
            List<List<Piece>> all = new ArrayList<>();
            List<Piece> current = new ArrayList<>();
            all.add(current);
            while (at < regex.length()) {
                char c = regex.charAt(at);
                if (c == ')') break;
                if (c == '|') {
                    at++;
                    current = new ArrayList<>();
                    all.add(current);
                    continue;
                }
                Piece piece = piece();
                if (piece == null) continue;
                repeat(piece);
                current.add(piece);
            }
            return all;
        }

        /** The piece at [at], or null for a group that only sets flags. */
        private Piece piece() throws Refused {
            int start = at;
            char c = regex.charAt(at++);
            switch (c) {
                case '^':
                    return new Piece(null, null, true, true);
                case '$':
                    return new Piece(null, null, true, false);
                case '[':
                    skipClass();
                    return atom(start);
                case '\\':
                    return escape(start);
                case '(':
                    return group();
                case '*':
                case '+':
                case '?':
                    throw new Refused();
                default:
                    return atom(start);
            }
        }

        private Piece atom(int start) {
            return new Piece(regex.substring(start, at), null, false, false);
        }

        private void skipClass() throws Refused {
            int depth = 1;
            if (next("^")) at++;
            if (next("]")) at++;
            while (at < regex.length()) {
                char c = regex.charAt(at++);
                if (c == '\\') {
                    at++;
                } else if (c == '[') {
                    depth++;
                } else if (c == ']' && --depth == 0) {
                    return;
                }
            }
            throw new Refused();
        }

        private Piece escape(int start) throws Refused {
            if (at >= regex.length()) throw new Refused();
            char e = regex.charAt(at++);
            // Back-references and quoted runs aren't read here.
            if (e >= '1' && e <= '9' || e == 'k' || e == 'Q' || e == 'E') throw new Refused();
            if (e == 'A' || e == 'G') return new Piece(null, null, true, true);
            if (e == 'b' || e == 'B' || e == 'z' || e == 'Z') return new Piece(null, null, true, false);
            if ((e == 'p' || e == 'P' || e == 'x' || e == 'N') && next("{")) {
                int close = regex.indexOf('}', at);
                if (close < 0) throw new Refused();
                at = close + 1;
            } else if (e == 'p' || e == 'P') {
                at += 1;
            } else if (e == 'x') {
                at += 2;
            } else if (e == 'u') {
                at += 4;
            } else if (e == 'c') {
                at += 1;
            } else if (e == '0') {
                for (int digits = 0; digits < 3 && at < regex.length() && regex.charAt(at) >= '0' && regex.charAt(at) <= '7'; digits++) at++;
            }
            if (at > regex.length()) throw new Refused();
            return atom(start);
        }

        private Piece group() throws Refused {
            boolean lookaround = false;
            boolean atomic = false;
            if (next("?")) {
                at++;
                if (next(":")) {
                    at++;
                } else if (next("=") || next("!")) {
                    at++;
                    lookaround = true;
                } else if (next("<=") || next("<!")) {
                    at += 2;
                    lookaround = true;
                } else if (next(">")) {
                    at++;
                    atomic = true;
                } else if (next("<")) {
                    int close = regex.indexOf('>', at);
                    if (close < 0) throw new Refused();
                    at = close + 1;
                } else {
                    int flags = at;
                    while (at < regex.length() && (Character.isLetter(regex.charAt(at)) || regex.charAt(at) == '-')) at++;
                    // Comment mode changes what the rest of the text means.
                    if (regex.substring(flags, at).indexOf('x') >= 0) throw new Refused();
                    if (next(")")) {
                        at++;
                        return null;
                    }
                    if (!next(":")) throw new Refused();
                    at++;
                }
            }
            List<List<Piece>> body = alternatives();
            if (!next(")")) throw new Refused();
            at++;
            Piece group = new Piece(null, body, lookaround, false);
            group.possessive = atomic;
            return group;
        }

        private void repeat(Piece piece) throws Refused {
            if (at >= regex.length()) return;
            char c = regex.charAt(at);
            int min;
            int max;
            if (c == '*') {
                min = 0;
                max = -1;
                at++;
            } else if (c == '+') {
                min = 1;
                max = -1;
                at++;
            } else if (c == '?') {
                min = 0;
                max = 1;
                at++;
            } else if (c == '{') {
                int close = regex.indexOf('}', at);
                if (close < 0) return;
                Matcher count = COUNT.matcher(regex.substring(at + 1, close));
                if (!count.matches()) return;
                min = Integer.parseInt(count.group(1));
                String upper = count.group(3);
                max = count.group(2) == null ? min : upper.isEmpty() ? -1 : Integer.parseInt(upper);
                at = close + 1;
            } else {
                return;
            }
            if (next("+")) {
                piece.possessive = true;
                at++;
            } else if (next("?")) {
                // Lazy: the same splits, tried in another order.
                at++;
            }
            if (at < regex.length() && "*+?".indexOf(regex.charAt(at)) >= 0) throw new Refused();
            if (piece.zeroWidth) return;
            piece.min = min;
            piece.max = max;
        }
    }

    private static final class Checker {
        final Map<String, BitSet> known;

        Checker(Map<String, BitSet> known) {
            this.known = known;
        }

        /** Every sample character. */
        private static BitSet everything() {
            BitSet all = new BitSet();
            all.set(0, SAMPLES.length());
            return all;
        }

        BitSet set(Piece piece) throws Refused {
            if (piece.set != null) return piece.set;
            BitSet set = new BitSet();
            if (piece.zeroWidth) {
                // Takes nothing.
            } else if (piece.body != null) {
                for (List<Piece> alternative : piece.body) for (Piece inner : alternative) set.or(set(inner));
            } else {
                BitSet learned = known.get(piece.source);
                if (learned == null) {
                    learned = new BitSet();
                    Pattern atom;
                    try {
                        atom = Pattern.compile(piece.source, Pattern.CASE_INSENSITIVE);
                    } catch (IllegalArgumentException refusedHere) {
                        throw new Refused();
                    }
                    for (int i = 0; i < SAMPLES.length(); i++) {
                        if (atom.matcher(SAMPLES.substring(i, i + 1)).matches()) learned.set(i);
                    }
                    known.put(piece.source, learned);
                }
                // A piece taking none of the samples takes some other character: count it as taking
                // anything, so it neither ends a row nor marks one way to split.
                set.or(learned.isEmpty() ? everything() : learned);
            }
            piece.set = set;
            return set;
        }

        /** [pieces] with every plain group, one alternative taken once, opened in place. */
        private static List<Piece> flat(List<Piece> pieces) {
            List<Piece> out = new ArrayList<>();
            for (Piece piece : pieces) {
                if (piece.body != null && !piece.zeroWidth && !piece.possessive && piece.body.size() == 1
                        && piece.min == 1 && piece.max == 1) {
                    out.addAll(flat(piece.body.get(0)));
                } else {
                    out.add(piece);
                }
            }
            return out;
        }

        /**
         * Turns [pieces] away when a row of repeats able to take one same character could split a
         * link more than 2 * {@link #LINK_BITS} bits of ways. A repeat with no end, or a group
         * holding one, is worth a whole link's {@link #LINK_BITS}, less what the fixed text right
         * after it pins down; a short repeat is worth its own count of ways; a search that may start
         * anywhere is a repeat in front. When [endsFree], nothing after [pieces] can fail, so a last
         * repeat that can't fail either is worth nothing.
         */
        void row(List<Piece> pieces, boolean startsAnywhere, boolean endsFree) throws Refused {
            List<Piece> flat = flat(pieces);
            BitSet shared = startsAnywhere ? everything() : null;
            double bits = startsAnywhere ? LINK_BITS - log2(period(flat, 0)) : 0;
            for (int i = 0; i < flat.size(); i++) {
                Piece piece = flat.get(i);
                if (piece.zeroWidth) continue;
                BitSet takes = set(piece);
                if (shared != null && !shared.intersects(takes)) {
                    shared = null;
                    bits = 0;
                }
                boolean wide = piece.wide();
                boolean holdsWide = piece.body != null && hasWide(piece.body);
                if (!wide && (piece.possessive || piece.min == piece.max && !holdsWide)) continue;
                double ways;
                boolean cantFail = piece.min == 0 || piece.body == null && piece.min <= WIDE;
                if (endsFree && i == flat.size() - 1 && cantFail) {
                    ways = 0;
                } else {
                    ways = piece.max == -1 || holdsWide ? LINK_BITS : Math.min(LINK_BITS, log2(piece.max - piece.min + 1.0));
                    ways = Math.min(ways, LINK_BITS - log2(period(flat, i + 1)));
                }
                if (shared == null) {
                    shared = (BitSet) takes.clone();
                    bits = ways;
                } else {
                    if (wide) shared.and(takes);
                    bits += ways;
                }
                if (bits > 2 * LINK_BITS + 1e-9) throw new Refused();
            }
        }

        /**
         * How far apart the fixed text in [flat] from [from] on can turn up in a link: the shortest
         * shift at which it could overlap itself, else its length. Short repeats in front of it are
         * passed over, as their ways are counted where they stand. 1 when no fixed text follows.
         */
        private int period(List<Piece> flat, int from) throws Refused {
            List<BitSet> text = new ArrayList<>();
            for (int i = from; i < flat.size() && text.size() < FIXED_READ; i++) {
                Piece piece = flat.get(i);
                if (piece.zeroWidth) continue;
                if (piece.body == null && piece.min == piece.max) {
                    for (int n = 0; n < piece.min && text.size() < FIXED_READ; n++) text.add(set(piece));
                } else if (!text.isEmpty() || piece.wide() || piece.body != null && hasWide(piece.body)) {
                    break;
                }
            }
            for (int shift = 1; shift < text.size(); shift++) {
                boolean overlaps = true;
                for (int i = 0; i + shift < text.size() && overlaps; i++) overlaps = text.get(i).intersects(text.get(i + shift));
                if (overlaps) return shift;
            }
            return Math.max(1, text.size());
        }

        private static double log2(double value) {
            return Math.log(value) / Math.log(2);
        }

        /** Checks every group in [pieces], and the rows inside each. */
        void groups(List<Piece> pieces) throws Refused {
            for (Piece piece : pieces) {
                if (piece.body == null) continue;
                if (needsOneSplit(piece) && !oneSplit(piece)) throw new Refused();
                for (List<Piece> alternative : piece.body) {
                    row(alternative, piece.zeroWidth, false);
                    groups(alternative);
                }
            }
        }

        private boolean needsOneSplit(Piece group) {
            if (group.possessive || group.zeroWidth) return false;
            boolean repeats = group.max == -1 || group.max > 1;
            boolean manyTimes = group.max == -1 || group.max > WIDE;
            return repeats && hasWide(group.body) || manyTimes && (group.body.size() > 1 || varies(group.body));
        }

        private static boolean hasWide(List<List<Piece>> body) {
            for (List<Piece> alternative : body) {
                for (Piece piece : alternative) {
                    if (piece.wide() || piece.body != null && hasWide(piece.body)) return true;
                }
            }
            return false;
        }

        /** Whether one pass through [body] can take more or fewer characters than another. */
        private static boolean varies(List<List<Piece>> body) {
            for (List<Piece> alternative : body) {
                for (Piece piece : alternative) {
                    if (piece.zeroWidth) continue;
                    if (piece.min != piece.max) return true;
                    if (piece.body != null && (piece.body.size() > 1 || varies(piece.body))) return true;
                }
            }
            return false;
        }

        /**
         * Whether every pass through [group] starts, or every pass ends, on a single character
         * that nothing else in the group can take, so the text splits into passes one way only.
         * Alternatives each need a mark of their own.
         */
        private boolean oneSplit(Piece group) throws Refused {
            return splitsAt(group, true) || splitsAt(group, false);
        }

        private boolean splitsAt(Piece group, boolean first) throws Refused {
            List<Piece> edges = new ArrayList<>();
            BitSet marks = new BitSet();
            for (List<Piece> alternative : group.body) {
                Piece edge = null;
                for (int i = 0; i < alternative.size(); i++) {
                    Piece piece = alternative.get(first ? i : alternative.size() - 1 - i);
                    if (piece.zeroWidth) continue;
                    edge = piece;
                    break;
                }
                if (edge == null || edge.body != null || edge.min != 1 || edge.max != 1) return false;
                BitSet takes = set(edge);
                if (takes.isEmpty() || takes.cardinality() > SAMPLES.length() / 2) return false;
                // Two alternatives on the same mark could both take one pass: (a|a)* splits 2^n ways.
                if (takes.intersects(marks)) return false;
                edges.add(edge);
                marks.or(takes);
            }
            for (List<Piece> alternative : group.body) {
                for (Piece piece : alternative) {
                    if (edges.contains(piece)) continue;
                    if (set(piece).intersects(marks)) return false;
                }
            }
            return true;
        }
    }
}
