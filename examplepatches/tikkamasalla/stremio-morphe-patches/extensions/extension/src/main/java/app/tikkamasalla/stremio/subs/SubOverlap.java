package app.tikkamasalla.stremio.subs;

import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;

import androidx.media3.common.text.Cue;

import java.util.ArrayList;
import java.util.List;

/**
 * Overlap merge for Stremio's built-in player: two subtitle lines on screen at once stay
 * visible and stacked instead of one replacing or covering the other. Same-spot text cues are
 * merged into ONE cue whose text is the parts joined with a newline in stack order (later cue
 * first for bottom-anchored groups so the earliest stays at the bottom; list order for
 * top-anchored groups so the earliest stays on top). The painter lays the merged lines
 * out in a single StaticLayout, so the lines cannot collide whatever the cue sizes: a NUMBER
 * line step could not do this, because the stationary cue stays FRACTION-anchored 5% above the
 * NUMBER bottom slot (SsaParser gives plain dialogue line 0.95 FRACTION END) and one step
 * clears at most one of the moved cue's own rows. Applies on any build whose built-in player
 * is Exo (see {@link #exoEngine}): the merge is pure cue geometry on the public Cue API and
 * fails soft, so elsewhere the list passes through unchanged. No setting, no toggle.
 */
public final class SubOverlap {
    private static final String TAG = "SubOverlap";
    /** At most this many cues of one same-spot group are merged; the rest are left as is. */
    static final int MAX_STACKED = 4;

    private static volatile Boolean legacy;
    private static volatile Boolean exo;

    private SubOverlap() {
    }

    /**
     * True only on the 1.6.12-shaped app: the legacy PlayerFragment entry points exist and the
     * mpv engine of 1.10.4+ is absent (1.6.12 ships no mpv classes). Cached. Never throws.
     */
    public static boolean legacyBuild() {
        Boolean cached = legacy;
        if (cached != null) return cached.booleanValue();
        boolean found = false;
        try {
            Class.forName("com.stremio.common.players.MpvPlayer", false, SubOverlap.class.getClassLoader());
        } catch (Throwable noMpv) {
            try {
                Class<?> fragment = Class.forName("com.stremio.tv.views.player.PlayerFragment",
                        false, SubOverlap.class.getClassLoader());
                fragment.getDeclaredMethod("restoreDisplayMode");
                fragment.getDeclaredMethod("playbackFromState");
                found = true;
            } catch (Throwable notLegacy) {
                // Renamed builds (1.12.0 / phone 2.x) and Vimu: no merge.
            }
        }
        legacy = Boolean.valueOf(found);
        return found;
    }

    /**
     * True on any build whose built-in player engine is Exo: the 1.6.12 shape above, or any newer
     * build shipping Stremio's ExoPlayer wrapper (1.10.x keeps it beside mpv/VLC). Cached. Never
     * throws. Renamed builds resolve neither name and Vimu has neither class, so their behavior
     * is unchanged. A JVM without those app classes (self-tests) reads false unless a test
     * fixture provides the wrapper.
     */
    public static boolean exoEngine() {
        Boolean cached = exo;
        if (cached != null) return cached.booleanValue();
        boolean found = legacyBuild();
        if (!found) {
            try {
                Class.forName("com.stremio.common.players.ExoPlayer", false,
                        SubOverlap.class.getClassLoader());
                found = true;
            } catch (Throwable noExo) {
                // No Exo engine wrapper on this build: stock handling stays.
            }
        }
        exo = Boolean.valueOf(found);
        return found;
    }

    /**
     * Pure group assignment, one entry per cue in list order (the merging resolver keeps
     * earliest-start-first). A group is cues sharing line, line type, line anchor, position and
     * position anchor (all-unset counts as one key); it gets a shared id >= 0. Bitmap cues and
     * unknown items never join (stay -1), as do singletons. Members beyond {@link #MAX_STACKED}
     * share the id but are left as separate cues by the merge.
     */
    static int[] groupIndex(float[] line, int[] lineType, int[] lineAnchor,
                            float[] position, int[] positionAnchor,
                            boolean[] bitmap, boolean[] known, int n) {
        int[] group = new int[n];
        for (int i = 0; i < n; i++) group[i] = -1;
        boolean[] done = new boolean[n];
        int[] members = new int[n];
        int next = 0;
        for (int i = 0; i < n; i++) {
            if (done[i] || !known[i] || bitmap[i]) continue;
            int size = 0;
            for (int j = i; j < n; j++) {
                if (done[j] || !known[j] || bitmap[j]) continue;
                if (line[j] == line[i] && lineType[j] == lineType[i] && lineAnchor[j] == lineAnchor[i]
                        && position[j] == position[i] && positionAnchor[j] == positionAnchor[i]) {
                    done[j] = true;
                    members[size++] = j;
                }
            }
            if (size < 2) continue;
            for (int k = 0; k < size; k++) group[members[k]] = next;
            next++;
        }
        return group;
    }

    /** Null alignment paints as CENTER in the 1.3.1 painter, so normalize it for comparison. */
    static Object normAlign(Object alignment) {
        return alignment == null ? Layout.Alignment.ALIGN_CENTER : alignment;
    }

    /**
     * One per-part size correction, in merged paint order. ratio > 0 means RelativeSizeSpan(ratio);
     * ratio NaN means AbsoluteSizeSpan(absPx, px). Pure: the spans themselves are device-only.
     */
    static final class SizeFix {
        final int part;
        final float ratio;
        final float absPx;

        SizeFix(int part, float ratio, float absPx) {
            this.part = part;
            this.ratio = ratio;
            this.absPx = absPx;
        }
    }

    /** Both fractional types scale with the view height, so their ratio holds without metrics. */
    static boolean sameSizeFamily(int a, int b) {
        if (a == b) {
            return a == Cue.TEXT_SIZE_TYPE_FRACTIONAL
                    || a == Cue.TEXT_SIZE_TYPE_FRACTIONAL_IGNORE_PADDING
                    || a == Cue.TEXT_SIZE_TYPE_ABSOLUTE;
        }
        return (a == Cue.TEXT_SIZE_TYPE_FRACTIONAL || a == Cue.TEXT_SIZE_TYPE_FRACTIONAL_IGNORE_PADDING)
                && (b == Cue.TEXT_SIZE_TYPE_FRACTIONAL || b == Cue.TEXT_SIZE_TYPE_FRACTIONAL_IGNORE_PADDING);
    }

    /**
     * Pure per-part size corrections against the merged cue's own size (the first cue's).
     * textSize/textSizeType are in merged paint order, count entries; parts equal to the base
     * need nothing. A fractional part against an absolute or unset base (or vice versa) cannot
     * be expressed without view metrics, so it renders at the merged size (documented).
     */
    static List<SizeFix> sizeFixes(float baseSize, int baseType,
                                   float[] textSize, int[] textSizeType, int count) {
        List<SizeFix> out = new ArrayList<SizeFix>();
        for (int i = 0; i < count; i++) {
            float partSize = textSize[i];
            int partType = textSizeType[i];
            if (partSize == Cue.DIMEN_UNSET || (partSize == baseSize && partType == baseType)) continue;
            if (partSize > 0 && baseSize > 0 && sameSizeFamily(partType, baseType)) {
                float ratio = partSize / baseSize;
                if (ratio != 1.0f) out.add(new SizeFix(i, ratio, Float.NaN));
            } else if (partType == Cue.TEXT_SIZE_TYPE_ABSOLUTE && partSize > 0) {
                out.add(new SizeFix(i, Float.NaN, partSize));
            }
        }
        return out;
    }

    /**
     * Visible text for duplicate detection: ASS override blocks {\...} removed, trimmed.
     * Spans are ignored (toString), so a shadow layer and its fill layer compare equal.
     * Pure, JVM-testable.
     */
    public static String stripped(CharSequence text) {
        try {
            if (text == null) return "";
            String s = text.toString();
            StringBuilder sb = new StringBuilder(s.length());
            int i = 0;
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == '{') {
                    int close = s.indexOf('}', i + 1);
                    if (close > i) {
                        i = close + 1;
                        continue;
                    }
                }
                sb.append(c);
                i++;
            }
            String out = sb.toString().trim();
            out = out.replaceAll("[ \\t\\f\\x0B]+", " ");
            out = out.replaceAll(" *\\n *", "\n").trim();
            return out;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * SRT/VTT time to microseconds: HH:MM:SS,mmm or HH:MM:SS.mmm (also MM:SS). -1 on failure.
     * Pure, JVM-testable. Used to rebuild the true active set for sideloaded SRT, whose
     * Media3 SubripDecoder path delivers one cue per setCues (see LateSubs).
     */
    public static long srtTimeToUs(String s) {
        try {
            if (s == null) return -1L;
            String t = s.trim().replace(',', '.');
            int dot = t.lastIndexOf('.');
            long ms = 0L;
            String hms = t;
            if (dot >= 0) {
                String frac = t.substring(dot + 1);
                hms = t.substring(0, dot);
                while (frac.length() < 3) frac += "0";
                if (frac.length() > 3) frac = frac.substring(0, 3);
                ms = Long.parseLong(frac);
            }
            String[] p = hms.split(":");
            long h = 0L, m = 0L, sec = 0L;
            if (p.length == 3) {
                h = Long.parseLong(p[0]);
                m = Long.parseLong(p[1]);
                sec = Long.parseLong(p[2]);
            } else if (p.length == 2) {
                m = Long.parseLong(p[0]);
                sec = Long.parseLong(p[1]);
            } else {
                return -1L;
            }
            return ((h * 3600L + m * 60L + sec) * 1000L + ms) * 1000L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    /** One SRT/VTT cue with its interval, in microseconds. */
    public static final class Timed {
        final long startUs, endUs;
        final String text;

        Timed(long startUs, long endUs, String text) {
            this.startUs = startUs;
            this.endUs = endUs;
            this.text = text == null ? "" : text;
        }
    }

    /**
     * Minimal SRT/VTT cue list parse (index/counter lines optional, WEBVTT header skipped,
     * cue settings after the end time ignored, blank line ends a cue). Returns intervals in
     * file order; empty when nothing parses. Pure, JVM-testable.
     */
    public static List<Timed> parseSrt(String body) {
        List<Timed> out = new ArrayList<Timed>();
        try {
            if (body == null) return out;
            String norm = body.replace("\r\n", "\n").replace('\r', '\n');
            String[] lines = norm.split("\n", -1);
            int i = 0;
            if (lines.length > 0 && lines[0].trim().equalsIgnoreCase("WEBVTT")) i = 1;
            while (i < lines.length) {
                while (i < lines.length && lines[i].trim().length() == 0) i++;
                if (i >= lines.length) break;
                String timeLine = lines[i].trim();
                int arrow = timeLine.indexOf("-->");
                if (arrow < 0) {
                    i++;
                    continue;
                }
                String left = timeLine.substring(0, arrow).trim().split(" ")[0];
                String rightPart = timeLine.substring(arrow + 3).trim().split(" ")[0];
                long start = srtTimeToUs(left);
                long end = srtTimeToUs(rightPart);
                i++;
                StringBuilder tb = new StringBuilder();
                while (i < lines.length && lines[i].trim().length() > 0
                        && lines[i].indexOf("-->") < 0) {
                    if (tb.length() > 0) tb.append('\n');
                    tb.append(lines[i]);
                    i++;
                }
                if (start >= 0L && end > start && tb.length() > 0) {
                    out.add(new Timed(start, end, tb.toString().trim()));
                }
            }
        } catch (Throwable ignored) {
            // Partial list is still usable.
        }
        return out;
    }

    /** Decodes bytes as UTF-8 (BOM-tolerant) and parses SRT/VTT cues. */
    public static List<Timed> parseSrtBytes(byte[] data) {
        try {
            if (data == null || data.length == 0) return new ArrayList<Timed>();
            int off = 0;
            if (data.length >= 3 && (data[0] & 0xFF) == 0xEF && (data[1] & 0xFF) == 0xBB
                    && (data[2] & 0xFF) == 0xBF) off = 3;
            String body = new String(data, off, data.length - off, "UTF-8");
            return parseSrt(body);
        } catch (Throwable ignored) {
            return new ArrayList<Timed>();
        }
    }

    /**
     * True active texts at timeUs from a parsed SRT list (start &lt;= t &lt; end), in file order.
     * Pure, JVM-testable.
     */
    public static List<String> activeTexts(List<Timed> timed, long timeUs) {
        List<String> out = new ArrayList<String>();
        try {
            if (timed == null) return out;
            for (int i = 0; i < timed.size(); i++) {
                Timed t = timed.get(i);
                if (t.startUs <= timeUs && timeUs < t.endUs && t.text.length() > 0) out.add(t.text);
            }
        } catch (Throwable ignored) {
            // Partial list.
        }
        return out;
    }

    /**
     * Joins non-empty parts in paint order. Plain-String parts join to a plain String (no
     * android.text calls, JVM-testable); any Spanned part switches to SpannableStringBuilder so
     * colours/bold/italic/size spans survive the join.
     */
    static CharSequence joinText(CharSequence[] parts, int count) {
        boolean spanned = false;
        for (int i = 0; i < count; i++) {
            if (parts[i] instanceof Spanned) {
                spanned = true;
                break;
            }
        }
        if (!spanned) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) sb.append('\n');
                sb.append(parts[i]);
            }
            return sb.toString();
        }
        SpannableStringBuilder sb = new SpannableStringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append('\n');
            sb.append(parts[i]);
        }
        return sb;
    }

    /**
     * Merges each same-spot group (see {@link #groupIndex}) into one cue: the first
     * {@link #MAX_STACKED} members' texts joined with newlines in stack order (later cue first
     * for bottom-anchored groups so the earliest stays at the bottom; list order for
     * top-anchored so the earliest stays on top), rebuilt from the first cue so its position,
     * anchors, line, size, window and textSize settings are kept. Groups whose taken members
     * disagree on text alignment stay unchanged (the merged layout has one alignment). Same list
     * reference back when nothing merged. Spanned parts and size spans need device classes;
     * plain-String equal-size merges run anywhere.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static List mergeGroups(List cues) {
        int n = cues.size();
        if (n < 2) return cues;
        float[] line = new float[n];
        int[] lineType = new int[n];
        int[] lineAnchor = new int[n];
        float[] position = new float[n];
        int[] positionAnchor = new int[n];
        boolean[] bitmap = new boolean[n];
        boolean[] known = new boolean[n];
        Object[] alignment = new Object[n];
        for (int i = 0; i < n; i++) {
            Object item = cues.get(i);
            if (!(item instanceof Cue)) continue;
            Cue cue = (Cue) item;
            known[i] = true;
            bitmap[i] = cue.bitmap != null;
            line[i] = cue.line;
            lineType[i] = cue.lineType;
            lineAnchor[i] = cue.lineAnchor;
            position[i] = cue.position;
            positionAnchor[i] = cue.positionAnchor;
            alignment[i] = cue.textAlignment;
        }
        int[] groups = groupIndex(line, lineType, lineAnchor, position, positionAnchor,
                bitmap, known, n);
        int groupCount = 0;
        for (int i = 0; i < n; i++) {
            if (groups[i] + 1 > groupCount) groupCount = groups[i] + 1;
        }
        if (groupCount == 0) return cues;
        boolean[] consumed = new boolean[n];
        Object[] replacement = new Object[n];
        boolean any = false;
        int[] members = new int[n];
        for (int g = 0; g < groupCount; g++) {
            int size = 0;
            for (int i = 0; i < n; i++) {
                if (groups[i] == g) members[size++] = i;
            }
            if (size < 2) continue;
            int take = Math.min(size, MAX_STACKED);
            Object firstAlign = normAlign(alignment[members[0]]);
            boolean mergeable = true;
            for (int k = 1; k < take; k++) {
                if (!normAlign(alignment[members[k]]).equals(firstAlign)) {
                    mergeable = false;
                    break;
                }
            }
            if (!mergeable) continue;
            boolean top = lineAnchor[members[0]] == Cue.ANCHOR_TYPE_START;
            // Paint order, skipping empties and layered duplicates (same stripped visible
            // text: shadow plus fill). Keeps the first occurrence, drops later ones.
            CharSequence[] tmpParts = new CharSequence[take];
            float[] tmpSizes = new float[take];
            int[] tmpTypes = new int[take];
            String[] tmpStripped = new String[take];
            int tmpKept = 0;
            boolean dupDropped = false;
            for (int k = 0; k < take; k++) {
                int idx = top ? members[k] : members[take - 1 - k];
                Cue cue = (Cue) cues.get(idx);
                if (cue.text == null || cue.text.length() == 0) continue;
                String s = stripped(cue.text);
                if (s.length() == 0) continue;
                boolean dup = false;
                for (int q = 0; q < tmpKept; q++) {
                    if (s.equals(tmpStripped[q])) {
                        dup = true;
                        break;
                    }
                }
                if (dup) {
                    dupDropped = true;
                    continue;
                }
                tmpParts[tmpKept] = cue.text;
                tmpSizes[tmpKept] = cue.textSize;
                tmpTypes[tmpKept] = cue.textSizeType;
                tmpStripped[tmpKept] = s;
                tmpKept++;
            }
            if (tmpKept < 2) {
                if (tmpKept == 1 && dupDropped) {
                    replacement[members[0]] = cues.get(members[0]);
                    for (int k = 1; k < take; k++) consumed[members[k]] = true;
                    any = true;
                }
                continue;
            }
            int kept = tmpKept;
            CharSequence[] parts = new CharSequence[kept];
            float[] sizes = new float[kept];
            int[] types = new int[kept];
            for (int q = 0; q < kept; q++) {
                parts[q] = tmpParts[q];
                sizes[q] = tmpSizes[q];
                types[q] = tmpTypes[q];
            }
            CharSequence joined = joinText(parts, kept);
            List<SizeFix> fixes;
            Cue head = (Cue) cues.get(members[0]);
            fixes = sizeFixes(head.textSize, head.textSizeType, sizes, types, kept);
            if (!fixes.isEmpty() && !(joined instanceof SpannableStringBuilder)) {
                joined = new SpannableStringBuilder(joined);
            }
            if (joined instanceof SpannableStringBuilder) {
                SpannableStringBuilder ssb = (SpannableStringBuilder) joined;
                int pos = 0;
                for (int k = 0; k < kept; k++) {
                    int start = pos;
                    int end = pos + parts[k].length();
                    for (int f = 0; f < fixes.size(); f++) {
                        SizeFix fix = fixes.get(f);
                        if (fix.part != k) continue;
                        if (Float.isNaN(fix.ratio)) {
                            ssb.setSpan(new AbsoluteSizeSpan((int) fix.absPx, false),
                                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        } else {
                            ssb.setSpan(new RelativeSizeSpan(fix.ratio),
                                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                    }
                    pos = end + 1;
                }
            }
            Cue merged;
            try {
                merged = head.buildUpon().setText(joined).build();
            } catch (Throwable error) {
                continue;
            }
            replacement[members[0]] = merged;
            for (int k = 1; k < take; k++) consumed[members[k]] = true;
            any = true;
        }
        if (!any) return cues;
        List out = new ArrayList(n);
        for (int i = 0; i < n; i++) {
            if (consumed[i]) continue;
            out.add(replacement[i] != null ? replacement[i] : cues.get(i));
        }
        return out;
    }

    /**
     * SubtitleView.setCues hook tail: merge same-spot text cues. Same list
     * reference back when nothing changed (or off Exo-engine builds, or on any failure); a rebuilt list
     * otherwise, with nothing but the merged cues' text changed (Media3 buildUpon preserves every
     * field: Format.withManifestFormatInfoAppInfo and the WebVTT stagger rely on it).
     * The merge itself is pure geometry on genuine Cue objects, so it applies on every
     * Exo-engine build the typed funnel reaches (the renamed-build port has its own cleaner).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List separate(List cues) {
        try {
            if (cues == null || cues.size() < 2 || !exoEngine()) return cues;
            List merged = mergeGroups(cues);
            if (merged == cues) return cues;
            Log.i(TAG, "merged overlapping cues");
            return merged;
        } catch (Throwable error) {
            return cues;
        }
    }
}
