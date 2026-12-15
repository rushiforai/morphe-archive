/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4149
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.youtube.patches.CaptionXml.children;

import androidx.annotation.Nullable;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.function.BooleanSupplier;
import java.util.Locale;
import java.text.BreakIterator;

import app.morphe.extension.shared.utils.Logger;

/** Source-timed complete blocks; the renderer supplies the actual two-line capacity. */
final class StableCaptionBlockPolicy {
    static final int MAX_ATOMS = 20000, MAX_BLOCK_CHARS = 512;
    private static final int MAX_NATIVE_EVENTS = 80000;
    private static final long MAX_NATIVE_CUE_SAMPLES = 1000000;
    static final long MAX_PREVIEW_MS = 8000, MIN_DURATION_MS = 1500, MAX_GAP_MS = 2000;
    static final long MIN_DISPLAY_MS = 834, MAX_DISPLAY_MS = 7000, MAX_TAIL_MS = 1000;

    /**
     * Languages written without spaces between words, limited by characters instead of words.
     */
    private static final List<String> COMPACT_LANGUAGES = List.of("zh", "ja", "ko", "th", "lo", "km", "my");
    private static final int MAX_COMPACT_SOURCE_CHARS = 30;
    private static final int MAX_SOURCE_WORDS = 15;
    private static final int MAX_MULTI_ATOM_SOURCE_CHARS = 80;

    /**
     * Extra cost of a block that ends before its sentence or phrase does, such as "Dr." or "the". Measured
     * blocks only; the source blocks are the input of the translation.
     */
    private static final double AWKWARD_SPLIT_LOAD_SHARE = .3;
    private static final double AWKWARD_SPLIT_COST = 30;

    /**
     * Extra cost of a block that holds the end of one sentence and the start of the next, so a block does not
     * start in the middle of a sentence. It only applies if both sentences stay on screen for at least
     * {@link #MIN_DURATION_MS}, so a short sentence is never split off just to start a block.
     */
    private static final double SENTENCE_SPAN_COST = 120;

    interface Fit {
        boolean fits(String text);
    }

    static final class Block {
        final long start, end;
        final String text;
        final boolean fits;

        final long naturalEnd, displayEnd, hardClear, longAtomEnd;
        final boolean generated, joinsPrevious;

        Block(long start, long end, String text, boolean fits) {
            this(start, end, text, fits, end, end, Long.MAX_VALUE, -1, false, false);
        }

        Block(long start, long end, String text, boolean fits, long naturalEnd, long displayEnd,
              long hardClear, long longAtomEnd, boolean generated, boolean joinsPrevious) {
            this.start = start;
            this.end = end;
            this.text = text;
            this.fits = fits;
            this.naturalEnd = naturalEnd;
            this.displayEnd = displayEnd;
            this.hardClear = hardClear;
            this.longAtomEnd = longAtomEnd;
            this.generated = generated;
            this.joinsPrevious = joinsPrevious;
        }
    }

    private static final class Atom {
        final long start, end, clearAfter;
        final String text;
        final boolean barrierBefore;

        Atom(long start, long end, String text, boolean barrier) {
            this(start, end, text, barrier, Long.MAX_VALUE);
        }

        Atom(long start, long end, String text, boolean barrier, long clearAfter) {
            this.clearAfter = clearAfter;
            this.start = start;
            this.end = end;
            this.text = text;
            this.barrierBefore = barrier;
        }
    }

    private final List<Atom> atoms;
    private final int[] characters;
    private final boolean[] boundaries;
    /** If the atom starts a new sentence, because the text before it ends one. */
    private final boolean[] sentenceStarts;
    @Nullable
    private List<Block> sourcePlan;
    private boolean sourcePlanCompact;

    private final boolean generated;

    private StableCaptionBlockPolicy(List<Atom> atoms, boolean generated) {
        this.atoms = List.copyOf(atoms);
        this.generated = generated;
        characters = new int[atoms.size() + 1];
        boundaries = new boolean[atoms.size() + 1];
        sentenceStarts = new boolean[atoms.size() + 1];
        int[] offsets = new int[atoms.size()];
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < atoms.size(); i++) {
            String raw = atoms.get(i).text;
            offsets[i] = text.length() + raw.length() - raw.stripLeading().length();
            text.append(raw);
            characters[i + 1] =
                    characters[i] + atoms.get(i).text.codePointCount(0, atoms.get(i).text.length());
        }
        BreakIterator lines = BreakIterator.getLineInstance(Locale.ROOT);
        lines.setText(text.toString());
        for (int i = 1; i < atoms.size(); i++) {
            boundaries[i] = lines.isBoundary(offsets[i]);
            sentenceStarts[i] = CaptionLineBreaker.endsSentence(atoms.get(i - 1).text, atoms.get(i).text);
        }
    }

    /** Accept ordinary bottom-center authored captions, leaving special layouts native. */
    static StableCaptionBlockPolicy parseManual(Document document) {
        if (document == null) return null;
        for (String tag : List.of("wp", "ws")) {
            NodeList definitions = document.getElementsByTagName(tag);
            for (int i = 0; i < definitions.getLength(); i++) {
                Element e = (Element) definitions.item(i);
                if (!children(e).isEmpty()) return null;
                if (tag.equals("wp")) {
                    if (!attributes(e, "id", "ap", "ah", "av", "rc", "cc")
                            || !defaultValue(e, "ap", "7") || !defaultValue(e, "ah", "50")
                            || !defaultValue(e, "av", "100")) return null;
                } else if (!attributes(e, "id", "ju") || !defaultValue(e, "ju", "2")) return null;
            }
        }
        NodeList windows = document.getElementsByTagName("w");
        for (int i = 0; i < windows.getLength(); i++) {
            Element window = (Element) windows.item(i);
            if (!attributes(window, "t", "id", "wp", "ws")) return null;
            for (String tag : List.of("wp", "ws")) {
                if (!window.hasAttribute(tag)) continue;
                NodeList definitions = document.getElementsByTagName(tag);
                int matches = 0;
                for (int j = 0; j < definitions.getLength(); j++)
                    if (window.getAttribute(tag).equals(((Element) definitions.item(j)).getAttribute("id"))) matches++;
                if (matches != 1) return null;
            }
        }
        return parse(document, false, true);
    }

    /** Uses native complete cue text for translation; word-reveal events do not become fragments. */
    @Nullable
    static StableCaptionBlockPolicy fromNative(StableCaptionBlocks.Timeline timeline,
                                               BooleanSupplier current) {
        List<Long> times = timeline.patch_getCaptionEventTimes();
        if (times.size() < 2 || times.size() > MAX_NATIVE_EVENTS) return null;
        List<Atom> atoms = new ArrayList<>();
        for (int i = 0; i < times.size() - 1; i++) {
            if ((i & 63) == 0 && !current.getAsBoolean()) return null;
            long start = times.get(i), end = times.get(i + 1);
            if (start < 0 || end <= start) return null;
            List<?> cues = timeline.patch_getOriginalCaptions(start);
            if (cues == null || (long) cues.size() * times.size() > MAX_NATIVE_CUE_SAMPLES) return null;
            Set<String> texts = new LinkedHashSet<>();
            int characters = 0;
            for (Object item : cues) {
                if (!(item instanceof StableCaptionBlocks.Cue cue) || !cue.patch_isCaptionVisible()) continue;
                CharSequence full = cue.patch_getOriginalCaptionFull();
                if (full == null) continue;
                if (full.length() > 4096) return null;
                String text = full.toString().replace("\u200b", "").replace("\ufeff", "")
                        .replaceAll("\\s+", " ").strip();
                if (!text.isEmpty() && texts.add(text)) {
                    characters += text.length() + (texts.size() == 1 ? 0 : 1);
                    if (characters > 4096) return null;
                }
            }
            String text = String.join(" ", texts);
            if (text.isEmpty()) continue;
            if (!atoms.isEmpty()) {
                Atom last = atoms.get(atoms.size() - 1);
                if (last.end == start && last.text.equals(text)) {
                    atoms.set(atoms.size() - 1, new Atom(last.start, end, text, true));
                    continue;
                }
            }
            if (atoms.size() >= MAX_ATOMS) return null;
            atoms.add(new Atom(start, end, text, true));
        }
        return atoms.isEmpty() ? null : new StableCaptionBlockPolicy(atoms, false);
    }

    private static boolean defaultValue(Element element, String name, String value) {
        return !element.hasAttribute(name) || element.getAttribute(name).equals(value);
    }

    static StableCaptionBlockPolicy parse(Document d) {
        return parse(d, false);
    }

    /** Native ASR may contain untimed line wraps; retain its paragraph clock. */
    static StableCaptionBlockPolicy parseSource(Document d) {
        return parse(d, true);
    }

    private static StableCaptionBlockPolicy parse(Document d, boolean source) {
        return parse(d, source, false);
    }

    private static StableCaptionBlockPolicy parse(Document d, boolean source, boolean manual) {
        try {
            if (d == null || d.getElementsByTagName("pen").getLength() != 0) return null;
            Element root = d.getDocumentElement(), body = null;
            for (Element e : children(root))
                if (e.getTagName().equals("body")) {
                    if (body != null) return null;
                    body = e;
                }
            if (body == null) return null;
            String window = manual ? "" : null;
            List<Atom> atoms = new ArrayList<>();
            long previousParagraph = -1;
            boolean barrier = false;
            for (Element e : children(body)) {
                if (e.getTagName().equals("w")) {
                    if (window != null && !window.isEmpty() || number(e, "t") != 0 || e.getAttribute("id").isEmpty())
                        return null;
                    window = e.getAttribute("id");
                    continue;
                }
                if (window == null
                        || !e.getTagName().equals("p")
                        || !window.equals(e.getAttribute("w"))
                        || !attributes(e, "t", "d", "w", "a", "p")) return null;
                if (e.getAttribute("a").equals("1")) {
                    if (!e.getTextContent().equals("\n") || !children(e).isEmpty()) return null;
                    continue;
                }
                if (!e.getAttribute("a").isEmpty() && !e.getAttribute("a").equals("0")) return null;
                long start = number(e, "t"), duration = number(e, "d");
                if (start < 0
                        || start <= previousParagraph
                        || duration <= 0
                        || duration > 600000
                        || start > Long.MAX_VALUE - duration) return null;
                previousParagraph = start;
                List<Element> segments = children(e);
                if (segments.size() > 2048) return null;
                if (manual) {
                    if (e.hasAttribute("p") || e.hasAttribute("a")
                            || !atoms.isEmpty() && start < atoms.get(atoms.size() - 1).end) return null;
                    for (Element segment : segments)
                        if (!segment.getTagName().equals("s") || !children(segment).isEmpty()
                                || !attributes(segment, "t", "ac")
                                || segment.hasAttribute("t") && number(segment, "t") != 0) return null;
                    String authored = e.getTextContent();
                    if (authored.isBlank() && !atoms.isEmpty()) {
                        int previous = atoms.size() - 1;
                        Atom last = atoms.get(previous);
                        atoms.set(previous, new Atom(last.start, last.end, last.text, last.barrierBefore,
                                Math.min(last.clearAfter, start)));
                    }
                    if (!addAuthored(atoms, start, start + duration, authored)) return null;
                    continue;
                }
                int before = atoms.size();
                long previousOffset = -1;
                boolean first = true;
                StringBuilder whitespace = new StringBuilder();
                if (segments.isEmpty()) {
                    String text = e.getTextContent();
                    if (source) text = text.replaceAll("[\\r\\n]+", " ");
                    if (!add(atoms, start, start + duration, text, true, barrier))
                        return null;
                } else {
                    for (Node n = e.getFirstChild(); n != null; n = n.getNextSibling())
                        if ((n.getNodeType() == Node.TEXT_NODE
                                        || n.getNodeType() == Node.CDATA_SECTION_NODE)
                                && !n.getTextContent().isBlank()) return null;
                    for (Element segment : segments) {
                        if (!segment.getTagName().equals("s")
                                || !children(segment).isEmpty()
                                || !attributes(segment, "t", "p", "ac")) return null;
                        long offset = segment.hasAttribute("t") ? number(segment, "t") : 0;
                        if (offset < 0 || offset < previousOffset || offset >= duration) return null;
                        previousOffset = offset;
                        String text = segment.getTextContent();
                        if (source) text = text.replaceAll("[\\r\\n]+", " ");
                        if (text.isBlank()) {
                            if (text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) return null;
                            whitespace.append(text);
                        } else {
                            if (!add(
                                    atoms,
                                    start + offset,
                                    start + duration,
                                    whitespace + text,
                                    first,
                                    first && barrier)) return null;
                            whitespace.setLength(0);
                            first = false;
                        }
                    }
                }
                if (atoms.size() == before && !atoms.isEmpty()) {
                    Atom last = atoms.get(atoms.size() - 1);
                    if (last.start >= start) return null;
                    if (!barrier) {
                        atoms.set(atoms.size() - 1, new Atom(last.start, Math.min(last.end, start),
                                last.text, last.barrierBefore, start));
                    }
                    barrier = true;
                } else if (atoms.size() > before) {
                    barrier = false;
                }
            }
            return atoms.isEmpty() ? null : new StableCaptionBlockPolicy(atoms, !manual);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "parse failure", ex);
            return null;
        }
    }

    /**
     * Adds the text of a cue that the creator uploaded, with the line breaks the creator wrote.
     *
     * @return False if the source is too complex for stable blocks.
     */
    private static boolean addAuthored(List<Atom> atoms, long start, long end, String text) {
        return add(atoms, start, end, text.replace("\r\n", "\n").replace('\r', '\n'), false, true, true);
    }

    /**
     * @return False if the source is too complex for stable blocks.
     */
    private static boolean add(
            List<Atom> atoms,
            long time,
            long end,
            String text,
            boolean paragraph,
            boolean barrier) {
        return add(atoms, time, end, text, paragraph, barrier, false);
    }

    /**
     * @param keepBreaks If the text may hold the line breaks that the creator wrote.
     */
    private static boolean add(
            List<Atom> atoms,
            long time,
            long end,
            String text,
            boolean paragraph,
            boolean barrier,
            boolean keepBreaks) {
        if (text.length() > 4096 || text.indexOf('\r') >= 0 || !keepBreaks && text.indexOf('\n') >= 0)
            return false;
        if (text.isBlank()) return true;
        if (!atoms.isEmpty()) {
            Atom last = atoms.get(atoms.size() - 1);
            // Overlapping source words.
            if (time < last.start) return false;
            if (paragraph
                    && !Character.isWhitespace(last.text.charAt(last.text.length() - 1))
                    && !Character.isWhitespace(text.charAt(0))
                    && CaptionLineBreaker.closingPrefix(text) == 0) text = " " + text;
            if (time == last.start) {
                if (last.text.length() + text.length() > 4096) return false;
                atoms.set(
                        atoms.size() - 1,
                        new Atom(
                                time,
                                Math.max(end, last.end),
                                last.text + text,
                                last.barrierBefore));
                return true;
            }
        }
        if (atoms.size() >= MAX_ATOMS) return false;
        atoms.add(new Atom(time, end, text, barrier));
        return true;
    }

    private String text(int from, int to) {
        if (!generated) return atoms.get(from).text;

        StringBuilder s = new StringBuilder();
        for (int i = from; i < to; i++) s.append(atoms.get(i).text);
        return s.toString().strip().replaceAll("[ \\t]+", " ");
    }

    private boolean bounded(int from, int to) {
        return atoms.get(to - 1).start - atoms.get(from).start <= MAX_PREVIEW_MS
                && characters[to] - characters[from] <= MAX_BLOCK_CHARS;
    }

    private Block block(int from, int to, boolean fits) {
        Atom first = atoms.get(from), last = atoms.get(to - 1);
        long next = to < atoms.size() ? atoms.get(to).start : Long.MAX_VALUE;
        boolean chain = joinsPrevious(to);
        long natural = Math.min(last.end, next);
        long end = generated && chain ? next : natural;
        String text = text(from, to);

        long longAtomEnd = -1;
        for (int i = from; i < to; i++) {
            Atom atom = atoms.get(i);
            long activeEnd = i + 1 < atoms.size() ? Math.min(atom.end, atoms.get(i + 1).start) : atom.end;
            if (activeEnd - atom.start > MAX_DISPLAY_MS) longAtomEnd = activeEnd;
        }

        long display = displayEnd(first.start, natural, next, chain, last.clearAfter, longAtomEnd);
        return new Block(first.start, end, text, fits, natural, display, last.clearAfter,
                longAtomEnd, generated, joinsPrevious(from));
    }

    static long displayEnd(long start, long natural, long next, boolean chain, long clear, long longAtomEnd) {
        long tail = chain ? next : natural + MAX_TAIL_MS;
        long cap = Math.max(start + MAX_DISPLAY_MS, longAtomEnd);
        return Math.min(Math.min(tail, next), Math.min(clear, cap));
    }

    private boolean joinsPrevious(int index) {
        if (index <= 0 || index >= atoms.size()) return false;
        Atom previous = atoms.get(index - 1), next = atoms.get(index);
        return (!generated || !next.barrierBefore) && previous.clearAfter == Long.MAX_VALUE
                && next.start - previous.end <= MAX_GAP_MS;
    }

    private boolean boundary(int at) {
        if (at >= atoms.size() || atoms.get(at).barrierBefore) return true;
        if (!boundaries[at]) return false;
        String raw = atoms.get(at).text;
        String next = raw.stripLeading();
        if (next.isEmpty()) return false;
        return CaptionLineBreaker.closingPrefix(next) == 0;
    }

    /**
     * Uses the same reading-time planner before either translation or screen measurement.
     * The plan is kept, since toggling captions can create a new session on the main thread.
     */
    synchronized List<Block> sourceBlocks(String language) {
        String code = Locale.forLanguageTag(language).getLanguage();
        final boolean compact = COMPACT_LANGUAGES.contains(code);
        if (sourcePlan == null || sourcePlanCompact != compact) {
            sourcePlanCompact = compact;
            sourcePlan = plan(text -> (compact
                    ? text.codePointCount(0, text.length()) <= MAX_COMPACT_SOURCE_CHARS
                    : text.split("\\s+").length <= MAX_SOURCE_WORDS), true);
        }
        return sourcePlan;
    }

    List<Block> plan(Fit fit) {
        return plan(fit, false);
    }

    private List<Block> plan(Fit fit, boolean source) {
        int size = atoms.size();
        int[] next = new int[size];
        boolean[] supported = new boolean[size];
        long[] shortfall = new long[size + 1];
        double[] cost = new double[size + 1];
        for (int from = size - 1; from >= 0; from--) {
            int limit = from + 1;
            while (limit < size
                    && !atoms.get(limit).barrierBefore
                    && atoms.get(limit).start - atoms.get(limit - 1).end <= MAX_GAP_MS
                    && bounded(from, limit + 1)) limit++;
            int low = from + 1, high = limit, best = from;
            while (low <= high) {
                int mid = (low + high) >>> 1;
                if (bounded(from, mid) && fit.fits(text(from, mid))) {
                    best = mid;
                    low = mid + 1;
                } else high = mid - 1;
            }
            long bestShort = Long.MAX_VALUE;
            double bestCost = Double.POSITIVE_INFINITY;
            for (int to = from + 1; to <= best; to++) {
                if (!boundary(to)) continue;
                Block candidate = block(from, to, true);
                long duration = candidate.end - candidate.start;
                if (duration <= 0 || source && (candidate.naturalEnd - candidate.start > MAX_DISPLAY_MS
                        || to > from + 1
                        && candidate.text.codePointCount(0, candidate.text.length()) > MAX_MULTI_ATOM_SOURCE_CHARS)) continue;
                long missing = shortfall(candidate) + shortfall[to];
                if (source && generated && (candidate.joinsPrevious || joinsPrevious(to))
                        && CaptionLineBreaker.shortFragment(candidate.text, sourcePlanCompact)) {
                    missing += MIN_DISPLAY_MS;
                }
                int chars = candidate.text.codePointCount(0, candidate.text.length());
                // Relative reading load, not a language-specific characters-per-second limit.
                char last = candidate.text.charAt(candidate.text.length() - 1);
                double load = chars * (double) chars * 1000 / duration;
                double value =
                        cost[to]
                                + load
                                + 40
                                + (Character.isLetterOrDigit(last) ? 20 : 0)
                                + (source || to == size ? 0 : awkwardSplitCost(candidate.text, load))
                                + sentenceSpanCost(from, to, candidate.end);
                if (missing < bestShort || (missing == bestShort && value < bestCost)) {
                    bestShort = missing;
                    bestCost = value;
                    next[from] = to;
                    supported[from] = true;
                }
            }
            if (next[from] == 0) {
                int to = from + 1;
                while (to < size && !boundary(to) && (!source
                        || !atoms.get(to).barrierBefore
                                && atoms.get(to).start - atoms.get(to - 1).end <= MAX_GAP_MS)) to++;
                next[from] = to;
                Block nativeBlock = block(from, to, false);
                bestShort = shortfall(nativeBlock) + shortfall[to];
                bestCost = cost[to] + 40;
            }
            shortfall[from] = bestShort;
            cost[from] = bestCost;
        }
        List<Block> out = new ArrayList<>();
        for (int from = 0; from < size; from = next[from]) {
            Block b = block(from, next[from], supported[from]);
            out.add(b.fits && !fit.fits(b.text) ? block(from, next[from], false) : b);
        }
        return List.copyOf(out);
    }

    /**
     * @param blockEnd End of the block of the atoms from..to.
     * @return The cost of the sentence ends inside the block that could end a block, because the reader would
     * have time to read each side.
     */
    private double sentenceSpanCost(int from, int to, long blockEnd) {
        int spans = 0;
        for (int at = from + 1; at < to; at++) {
            if (!sentenceStarts[at] || !boundary(at)) continue;

            long sentenceStart = atoms.get(at).start;
            if (sentenceStart - atoms.get(from).start < MIN_DURATION_MS) continue;
            if (blockEnd - sentenceStart < MIN_DURATION_MS) continue;

            spans++;
        }
        return spans * SENTENCE_SPAN_COST;
    }

    private static double awkwardSplitCost(String blockText, double load) {
        return CaptionLineBreaker.endsAwkwardly(blockText) ? AWKWARD_SPLIT_LOAD_SHARE * load + AWKWARD_SPLIT_COST : 0;
    }

    /** Native timeline template used only while source text or a bounded borrowed gap is active. */
    long templateTime(long time) {
        int low = 0, high = atoms.size() - 1, found = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (atoms.get(mid).start <= time) {
                found = mid;
                low = mid + 1;
            } else high = mid - 1;
        }
        if (found < 0) return -1;
        Atom last = atoms.get(found);
        if (time < last.end) return last.start;
        if (found + 1 < atoms.size()) {
            Atom next = atoms.get(found + 1);
            if (!next.barrierBefore && next.start - last.end <= MAX_GAP_MS && time < next.start)
                return last.start;
        }
        return -1;
    }

    private static long shortfall(Block b) {
        return Math.max(0, MIN_DURATION_MS - (b.end - b.start));
    }

    static Block at(List<Block> blocks, long time) {
        int low = 0, high = blocks.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            Block b = blocks.get(mid);
            if (time < b.start) high = mid - 1;
            else if (time >= b.end) low = mid + 1;
            else return b;
        }
        return null;
    }

    /**
     * @return The time attribute, or -1 if it is missing or invalid.
     */
    private static long number(Element e, String key) {
        String s = e.getAttribute(key);
        return s.matches("[0-9]{1,10}") ? Long.parseLong(s) : -1;
    }

    private static boolean attributes(Element e, String... allowed) {
        List<String> keys = Arrays.asList(allowed);
        NamedNodeMap a = e.getAttributes();
        for (int i = 0; i < a.getLength(); i++)
            if (!keys.contains(a.item(i).getNodeName())) return false;
        return true;
    }
}
