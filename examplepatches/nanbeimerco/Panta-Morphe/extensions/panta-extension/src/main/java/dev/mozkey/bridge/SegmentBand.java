package dev.mozkey.bridge;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.animation.PathInterpolator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The strip's segments as one band (design B): segments touch, a hairline marks each boundary,
 * the band's ends are round. A boundary can be tapped (the two segments join, with an undo for
 * a few seconds) or dragged (the boundary moves; boundaries it passes join, a range it passes
 * nothing in is segmented again by Mozc). The "+" after the last segment drags out a new
 * boundary (a split). While dragging, the segments beside the handle show their reading one
 * character per cell. The sentence lifts into a panel above the strip while dragging, and the
 * finger moves the handle like a trackpad; a bubble on the panel says what a release gives.
 */
final class SegmentBand extends View {

    interface Host {
        /** A segment was tapped (focus it). */
        void tapSegment(int index);

        /** Segment the sentence as [spec] (see MozkeyBridge.requestSegments); poke at [offset]. */
        void sendSegments(String spec, int offset, String trace);

        /** The band's height (lines) may have changed. */
        void bandResized();

        /** The completion after the sentence was tapped (take it). */
        void tapGhost();

        /** A long press on the completion: list the others. */
        void longPressGhost();
    }

    private static final int MOVE = 0, SPLIT = 1;
    private static final long UNDO_MS = 4000;
    private static final long PENDING_MS = 900;
    private static final long TWEEN_MS = 260;
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private final Host host;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ruby = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float[] radii = new float[8];

    // Sizes (px).
    private final float stepX, stepY, kanaCell;
    private final float cell, padX, minChip, lineGap, slop, target;
    private float outer;
    private float chipH;

    // The sentence: segments {value, reading}, their reading code points, starts.
    private String[] values = new String[0], readings = new String[0];
    private boolean[] focused = new boolean[0], low = new boolean[0];
    private int[] cps = new int[0];
    private int[] st = new int[0];
    private int n, total;
    private List<String[]>[] parts;
    private float[] partW;  // each segment's content width
    private boolean multi;

    // Colors.
    private int bg, chip, text, lowBg, lowText, accent, hint, split, strong, rest, splitTonal, sub;

    // The band at rest.
    private Flow restFlow;
    private float[] chipW = new float[0];

    // Undo after a join: the joined segment (reading start and reading), until a time.
    private int undoStart = -1;
    private String undoKey;
    // What the join changed: the segments that were there, from the reading position undoFrom on.
    private int undoFrom;
    private List<String[]> undoSegs;  // {value, reading}
    private final Runnable clearUndo = () -> {
        undoStart = -1;
        invalidate();
    };

    // After a release: the outcome is shown until the engine's answer comes.
    private List<String[]> pendingSegs;  // {value, reading}
    private String beforeSig;
    private final Runnable clearPending = () -> {
        pendingSegs = null;
        joinWatchStart = -1;
        rebuild();
    };
    // After a join of whole segments: where it starts (reading), its reading, and the values
    // joined. When the engine's answer shows the same text (血|ワッチ joined is 血ワッチ, where
    // ちわっち was wanted), the joined segment is selected so its candidates are listed.
    private int joinWatchStart = -1;
    private String joinWatchKey, joinWatchText;
    private String[] dataValues, dataReadings;
    private boolean[] dataFocused, dataLow;

    // The completion after the last segment (see SegmentStrip.showCompletion): faint text,
    // the rest of the word, or (full) an arrow and the whole word that replaces the end.
    private String ghost;
    private String ghostHead;
    private float ghostW;
    private boolean pressGhost;
    private final Runnable ghostLongPress = () -> {
        if (!pressGhost) return;
        pressGhost = false;
        invalidate();
        performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        longPressGhost();
    };

    private void longPressGhost() {
        host.longPressGhost();
    }

    // Press and drag.
    private int pressChip = -1;
    private boolean pressUndo;
    private Drag drag;

    // Readings converted for the bubble (helper session), reading -> value.
    private final Map<String, String> conv = new HashMap<>();
    private final java.util.Set<String> asked = new java.util.HashSet<>();

    SegmentBand(Context ctx, Host host) {
        super(ctx);
        this.host = host;
        cell = dp(30);
        padX = dp(11);
        minChip = dp(44);
        outer = dp(16);
        lineGap = dp(4);
        kanaCell = dp(22);
        stepX = dp(12);
        stepY = dp(30);
        slop = dp(6);
        target = dp(24);
        chipH = dp(48);
        base.setTextSize(sp(17));
        ruby.setTextSize(sp(10));
        small.setTextSize(sp(13));
        setWillNotDraw(false);
    }

    // ------------------------------------------------------------------ data

    /** The strip's colors: {background, chip, text, unsure chip, unsure text, accent}. */
    void setColors(int[] pal, boolean dark) {
        bg = pal[0];
        chip = pal[1];
        text = pal[2];
        lowBg = pal[3];
        lowText = pal[4];
        accent = pal[5];
        boolean dk = SegmentStrip.luminanceOf(bg) < 0.5;
        hint = SegmentStrip.mixColor(bg, text, dk ? 0.30f : 0.22f);
        float[] hsl = new float[3];
        SegmentStrip.toHsl(accent, hsl);
        split = SegmentStrip.fromHsl((hsl[0] + 150f) % 360f, dk ? 0.60f : 0.65f, dk ? 0.76f : 0.36f);
        strong = SegmentStrip.mixColor(chip, accent, dk ? 0.48f : 0.30f);
        rest = SegmentStrip.mixColor(chip, accent, dk ? 0.16f : 0.09f);
        splitTonal = SegmentStrip.mixColor(chip, split, dk ? 0.42f : 0.26f);
        sub = (text & 0x00FFFFFF) | 0xB0000000;
        invalidate();
    }

    /** The color the "+" handle and a split are drawn in. */
    int splitColor() {
        return split;
    }

    void setData(List<String[]> segs, boolean[] lowFlags, float chipHeight, boolean multiLine) {
        int k = segs.size();
        String[] v = new String[k], r = new String[k];
        boolean[] f = new boolean[k];
        for (int i = 0; i < k; i++) {
            v[i] = segs.get(i)[0];
            r[i] = segs.get(i)[1];
            f[i] = "1".equals(segs.get(i)[2]);
        }
        boolean modeChanged = multi != multiLine || chipH != chipHeight;
        dataValues = v;
        dataReadings = r;
        dataFocused = f;
        dataLow = lowFlags;
        chipH = chipHeight;
        multi = multiLine;
        if (pendingSegs != null) {
            String sig = String.join("|", r);
            if (!sig.equals(beforeSig) || k == 0) {  // the engine answered (or the sentence went)
                pendingSegs = null;
                removeCallbacks(clearPending);
                checkJoinWatch(v, r);
            }
        }
        if (drag != null) {
            boolean same = String.join("", r).equals(new String(cps, 0, cps.length));
            if (!same || modeChanged) endDrag(false);
            else if (String.join("|", r).equals(String.join("|", readings))) return;  // keep the drag's view
            else endDrag(false);
        }
        if (k == 0) {
            undoStart = -1;
            conv.clear();
            asked.clear();
        }
        rebuild();
    }

    /**
     * Shows [text] after the sentence (null: none). [head], when the word replaces the
     * sentence's end, is the word's part for what is typed: drawn small before [text].
     */
    void setGhost(String head, String text) {
        if (text != null && text.isEmpty()) text = null;
        if (head != null && head.isEmpty()) head = null;
        if (java.util.Objects.equals(text, ghost) && java.util.Objects.equals(head, ghostHead)) return;
        ghost = text;
        ghostHead = text == null ? null : head;
        pressGhost = false;
        rebuild();
        host.bandResized();
    }

    // Kana of the sentence in color, just put right by a typo correction (-1: none).
    private int markFrom = -1, markLen;

    /** Colors [length] kana from [start] on. */
    void setMark(int start, int length) {
        if (start == markFrom && length == markLen) return;
        markFrom = start;
        markLen = length;
        invalidate();
    }

    private static final int MARK_COLOR = 0xFF22B455;

    /** Behind a part of a segment, [from] on in the sentence: its marked kana, or all of it (kanji). */
    private void drawMark(Canvas c, String[] part, int from, float x, float w, float bb) {
        if (markFrom < 0 || markLen <= 0) return;
        String reading = part[1].isEmpty() ? part[0] : part[1];
        int len = reading.codePointCount(0, reading.length());
        int a = Math.max(0, markFrom - from), b = Math.min(len, markFrom + markLen - from);
        if (a >= b) return;
        float l = x, r = x + w;
        if (part[1].isEmpty()) {
            float at = x + (w - base.measureText(part[0])) / 2;
            l = at + base.measureText(part[0], 0, part[0].offsetByCodePoints(0, a));
            r = at + base.measureText(part[0], 0, part[0].offsetByCodePoints(0, b));
        }
        Paint.FontMetrics fm = base.getFontMetrics();
        fill.setStyle(Paint.Style.FILL);
        fill.setColor((MARK_COLOR & 0x00FFFFFF) | 0x73000000);
        rect.set(l - dp(1), bb + fm.ascent + dp(2), r + dp(1), bb + fm.descent);
        c.drawRoundRect(rect, dp(4), dp(4), fill);
        fill.setColor(MARK_COLOR);
        rect.set(l, bb + fm.descent - dp(2), r, bb + fm.descent);
        c.drawRect(rect, fill);
    }

    private boolean ghostShown() {
        return ghost != null && n > 0 && pendingSegs == null;
    }

    /** Index of the "+" in the rest layout (after the completion, when there is one). */
    private int plusIndex() {
        return n + (ghostShown() ? 1 : 0);
    }

    private void rebuild() {
        if (pendingSegs != null) {
            int k = pendingSegs.size();
            values = new String[k];
            readings = new String[k];
            focused = new boolean[k];
            low = new boolean[k];
            for (int i = 0; i < k; i++) {
                values[i] = pendingSegs.get(i)[0];
                readings[i] = pendingSegs.get(i)[1];
            }
        } else if (dataValues != null) {
            values = dataValues;
            readings = dataReadings;
            focused = dataFocused;
            low = dataLow != null && dataLow.length == dataValues.length ? dataLow : new boolean[dataValues.length];
        }
        n = values.length;
        StringBuilder all = new StringBuilder();
        for (String s : readings) all.append(s);
        cps = all.toString().codePoints().toArray();
        total = cps.length;
        st = new int[n];
        int a = 0;
        for (int i = 0; i < n; i++) {
            st[i] = a;
            a += readings[i].codePointCount(0, readings[i].length());
        }
        @SuppressWarnings("unchecked")
        List<String[]>[] p = new List[n];
        parts = p;
        partW = new float[n];
        chipW = new float[n];
        for (int i = 0; i < n; i++) {
            parts[i] = Ruby.parts(values[i], readings[i]);
            float w = 0;
            for (String[] part : parts[i]) w += Math.max(base.measureText(part[0]), ruby.measureText(part[1]));
            partW[i] = w;
            chipW[i] = Math.max(minChip, (float) Math.ceil(w) + 2 * padX);
        }
        ghostW = 0;
        if (ghost != null) {
            ghostW = base.measureText(ghost) + dp(16)
                + (ghostHead != null ? ruby.measureText(ghostHead) + dp(1) : 0);
        }
        buildPieces();
        restFlow = restLayout(multi ? Math.max(1, contentWidthForLines()) : 0);
        requestLayout();
        invalidate();
    }

    private int widthForLines = 0;

    /** For several lines: the width the band wraps in (the scroll view's width). */
    private int contentWidthForLines() {
        if (widthForLines > 0) return widthForLines;
        return getWidth() > 0 ? getWidth() : 0;
    }

    /** Lines the segments take in [width] (several-lines strip). */
    int countLines(int width) {
        widthForLines = width;
        placePlus(width);
        Flow f = restLayout(width);
        if (multi && drag == null) restFlow = f;
        // The "+" under the check button needs the strip's second line.
        return plusOut && n > 0 ? Math.max(2, f.lines) : f.lines;
    }

    /** Several lines: the "+" sits under the check button instead of wrapping onto a line of its own. */
    private boolean plusOut;

    boolean plusOutside() {
        return plusOut && n > 0;
    }

    /**
     * Several lines: once the sentence takes a second line (or the "+" would not fit after it),
     * the "+" stays under the check button; it goes back after the sentence only when the
     * sentence is on one line again with room to spare (no flicker).
     */
    private void placePlus(float width) {
        if (!multi || n == 0 || width <= 0) {
            plusOut = false;
            return;
        }
        boolean was = plusOut;
        plusOut = true;
        Flow chips = restLayout(width);
        float need = dp(4) + dp(34);
        if (chips.lines >= 2) plusOut = true;
        else plusOut = was ? chips.endX + need + dp(16) > width : chips.endX + need > width;
    }

    /** The "+" under the check button: its touches run the same drag as the band's own "+". */
    boolean plusTouch(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            // The "+" under the check button is a view of its own: the touch is the band's all the same.
            touching = true;
            lastTouch = SystemClock.uptimeMillis();
            if (drag != null) {
                drag = null;
                hidePanel();
            }
            pressChip = -1;
            pressUndo = false;
            if (n == 0 || restFlow == null || pendingSegs != null) return false;
            startDrag(SPLIT, total, e);
            return true;
        }
        if (drag == null) return true;
        return onTouchEvent(e);
    }

    boolean splitPressed() {
        return drag != null && drag.kind == SPLIT;
    }

    int splitTonalColor() {
        return splitTonal;
    }

    /** Top of segment [i]'s line in the band (several lines), or -1. */
    int lineTop(int i) {
        if (restFlow == null || i < 0 || i >= n) return -1;
        return Math.round(restFlow.line[i] * lineHeight());
    }

    /** Left and right of segment [i] in the band (one line), or null. */
    float[] chipSpan(int i) {
        if (restFlow == null || i < 0 || i >= n) return null;
        return new float[] {restFlow.x[i], restFlow.x[i] + chipW[i]};
    }

    boolean dragging() {
        return drag != null;
    }

    private float lineHeight() {
        return chipH + lineGap;
    }

    /** One line: the chips' top (centred in the band). Several: 0. */
    private float top0() {
        return multi ? 0 : Math.max(0, (getHeight() - chipH) / 2f);
    }

    // ------------------------------------------------------------------ layout

    /** Items placed left to right, wrapping at [w] (0: one line); spots where boundaries are. */
    static final class Flow {
        float[] x;
        int[] line;
        final Map<Integer, List<float[]>> spots = new HashMap<>();  // pos -> {x, line}
        int lines;
        float endX;
        int endLine;
        float width;

        void spot(int pos, float x, int line) {
            List<float[]> l = spots.get(pos);
            if (l == null) spots.put(pos, l = new ArrayList<>());
            l.add(new float[] {x, line});
        }

        float[] first(int pos) {
            List<float[]> l = spots.get(pos);
            return l == null || l.isEmpty() ? null : l.get(0);
        }
    }

    /** entries: width, gap before, boundary position (-1: none), mark (a boundary is drawn there). */
    private static Flow flow(float[] w, float[] gap, int[] pos, boolean[] mark, float width) {
        Flow f = new Flow();
        int k = w.length;
        f.x = new float[k];
        f.line = new int[k];
        float x = 0;
        int line = 0;
        for (int i = 0; i < k; i++) {
            float g = gap[i];
            if (width > 0 && w[i] > 0 && x > 0 && x + g + w[i] > width) {
                if (pos[i] >= 0) f.spot(pos[i], x + 1, line);
                x = 0;
                line++;
                g = 0;
                if (pos[i] >= 0) f.spot(pos[i], -1, line);
            } else if (pos[i] >= 0 && mark[i]) {
                f.spot(pos[i], x + g / 2, line);
            }
            f.x[i] = x + g;
            f.line[i] = line;
            x += g + w[i];
        }
        f.lines = line + 1;
        f.endX = x;
        f.endLine = line;
        f.width = x;
        return f;
    }

    /** At rest: segments, the completion (if any), then the "+" handle. */
    private Flow restLayout(float width) {
        int g = ghostShown() ? 1 : 0;
        int k = n + g + (n > 0 && !plusOut ? 1 : 0);
        float[] w = new float[k], gap = new float[k];
        int[] pos = new int[k];
        boolean[] mark = new boolean[k];
        for (int i = 0; i < n; i++) {
            w[i] = chipW[i];
            pos[i] = st[i];
            mark[i] = i > 0;
        }
        if (g > 0) {
            w[n] = ghostW;
            gap[n] = dp(2);
            pos[n] = -1;
        }
        int p = n + g;
        if (k > p) {
            w[p] = dp(34);
            gap[p] = dp(4);
            pos[p] = total;
            mark[p] = true;
        }
        return flow(w, gap, pos, mark, width);
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int h;
        int w;
        if (multi) {
            w = MeasureSpec.getSize(wSpec);
            if (w > 0 && w != widthForLines) {
                widthForLines = w;
                restFlow = restLayout(w);
            }
            int lines = restFlow != null ? restFlow.lines : 1;
            h = Math.round(lines * lineHeight() - lineGap);
        } else {
            float content = restFlow != null ? restFlow.width : 0;
            View sc = scroller();
            int viewport = sc != null ? sc.getWidth() - sc.getPaddingLeft() - sc.getPaddingRight() : 0;
            w = Math.max((int) Math.ceil(content), viewport);
            h = MeasureSpec.getSize(hSpec);
            if (MeasureSpec.getMode(hSpec) == MeasureSpec.UNSPECIFIED) h = Math.round(chipH);
        }
        setMeasuredDimension(w, h);
    }

    // ------------------------------------------------------------------ outcome

    /** What a release at [p] gives. kind MOVE: boundary [s] moves; SPLIT: a boundary is added. */
    static final class Outcome {
        boolean none, split;
        final List<int[]> parts = new ArrayList<>();  // {start, end, flag ('F','A','K'), old index}
        char[] cls;  // per reading character: L as dragged, M joined, R converted again, S split
        int joinedAt = -1, leftPart = -1, rightPart = -1;
        boolean leftJoined, rightJoined, rightKept;
    }

    private boolean isB(int q) {
        for (int i = 1; i < n; i++) if (st[i] == q) return true;
        return false;
    }

    private int segAt(int j) {
        int i = 0;
        while (i + 1 < n && st[i + 1] <= j) i++;
        return i;
    }

    private int idxAt(int q) {
        if (q >= total) return n;
        for (int i = 0; i < n; i++) if (st[i] == q) return i;
        return n;
    }

    private int end(int i) {
        return i + 1 < n ? st[i + 1] : total;
    }

    private void keep(Outcome o, int from, int to) {
        for (int i = from; i < to; i++) o.parts.add(new int[] {st[i], end(i), 'K', i});
    }

    Outcome outcome(int kind, int s, int p) {
        Outcome o = new Outcome();
        o.cls = new char[total];
        if (kind == SPLIT) {
            if (p <= 0 || p >= total || isB(p)) {
                o.none = true;
                return o;
            }
            int i = segAt(p), a = st[i], c = end(i);
            keep(o, 0, i);
            o.leftPart = o.parts.size();
            o.parts.add(new int[] {a, p, 'F', -1});
            o.rightPart = o.parts.size();
            o.parts.add(new int[] {p, c, 'F', -1});
            keep(o, i + 1, n);
            for (int j = a; j < c; j++) o.cls[j] = 'S';
            o.split = true;
            return o;
        }
        if (p == s) {
            o.none = true;
            return o;
        }
        if (p > s) {
            int a = 0, over = 0;
            for (int i = 1; i < n; i++) {
                if (st[i] < s) a = st[i];
                if (st[i] > s && st[i] <= p) over++;
            }
            keep(o, 0, idxAt(a));
            o.leftPart = o.parts.size();
            o.parts.add(new int[] {a, p, 'F', -1});
            o.leftJoined = over > 0 || p == total;
            for (int j = a; j < p; j++) o.cls[j] = o.leftJoined ? 'M' : 'L';
            if (p < total) {
                if (isB(p)) {
                    keep(o, idxAt(p), n);
                    o.rightKept = true;
                } else {
                    int c = total;
                    for (int i = 1; i < n; i++) if (st[i] > p) { c = st[i]; break; }
                    o.rightPart = o.parts.size();
                    o.parts.add(new int[] {p, c, 'A', -1});
                    for (int j = p; j < c; j++) o.cls[j] = 'R';
                    keep(o, idxAt(c), n);
                }
            }
            o.joinedAt = o.leftJoined ? o.leftPart : -1;
            return o;
        }
        int c = total, over = 0;
        for (int i = 1; i < n; i++) if (st[i] > s) { c = st[i]; break; }
        for (int i = 1; i < n; i++) if (st[i] >= p && st[i] < s) over++;
        if (p == 0 || isB(p)) {
            keep(o, 0, idxAt(p));
        } else {
            int a = 0;
            for (int i = 1; i < n; i++) if (st[i] < p) a = st[i];
            keep(o, 0, idxAt(a));
            o.leftPart = o.parts.size();
            o.parts.add(new int[] {a, p, 'F', -1});
            for (int j = a; j < p; j++) o.cls[j] = 'L';
        }
        boolean joined = over > 0 || p == 0;
        o.rightJoined = joined;
        o.rightPart = o.parts.size();
        // The right segment grown leftwards: both its ends were set (the dragged boundary and
        // the one it ends at), so it is one segment, as the left one grown rightwards is
        // (ここでは|着物を -> ここで|はきものを, not ここで|は|着物を).
        o.parts.add(new int[] {p, c, 'F', -1});
        for (int j = p; j < c; j++) o.cls[j] = joined ? 'M' : 'L';
        keep(o, idxAt(c), n);
        o.joinedAt = joined ? o.rightPart : -1;
        return o;
    }

    private String reading(int a, int c) {
        return new String(cps, a, Math.max(0, c - a));
    }

    /** The engine's spec for an outcome (see MozkeyBridge.requestSegments). */
    private String spec(Outcome o) {
        StringBuilder b = new StringBuilder();
        for (int[] p : o.parts) {
            b.append((char) p[2]).append('\t').append(reading(p[0], p[1])).append('\t');
            if (p[2] == 'K') b.append(values[p[3]]);
            b.append('\n');
        }
        return b.toString();
    }

    /**
     * The sentence with a join taken back: [was], the segments that were there from the reading
     * position [from] on, in place of what is there now, every other segment as it is now. Null
     * when what is there now does not begin and end where [was] does, or reads otherwise.
     */
    static List<String[]> takenBack(String[] values, String[] readings, int from, List<String[]> was) {
        StringBuilder before = new StringBuilder();
        for (String[] s : was) before.append(s[1]);
        final String key = before.toString();
        List<String[]> out = new ArrayList<>();
        StringBuilder now = new StringBuilder();
        int at = 0;
        boolean done = false;
        for (int i = 0; i < readings.length; i++) {
            if (at < from || done) {
                out.add(new String[] {values[i], readings[i]});
            } else {
                if (now.length() == 0 && at != from) return null;
                now.append(readings[i]);
                if (!key.startsWith(now.toString())) return null;
                if (now.length() == key.length()) {
                    out.addAll(was);
                    done = true;
                }
            }
            at += readings[i].codePointCount(0, readings[i].length());
        }
        return done ? out : null;
    }

    /** Display offset (UTF-16, converted text) of reading position [q]'s segment. */
    private int displayOffset(int q) {
        int off = 0;
        for (int i = 0; i < n && end(i) <= q; i++) off += values[i].length();
        return off;
    }

    private String sig() {
        return String.join("|", readings);
    }

    /** Sends an outcome to the engine; the outcome is shown until the engine answers. */
    private void apply(Outcome o, String trace) {
        String before = sig();
        int first = Integer.MAX_VALUE;
        for (int[] p : o.parts) if (p[2] != 'K') first = Math.min(first, p[0]);
        List<String[]> shown = new ArrayList<>();
        for (int[] p : o.parts) {
            String r = reading(p[0], p[1]);
            String v = p[2] == 'K' ? values[p[3]] : conv.containsKey(r) ? conv.get(r) : r;
            shown.add(new String[] {v, r});
        }
        int offset = displayOffset(first == Integer.MAX_VALUE ? 0 : first);
        if (o.joinedAt >= 0) {
            int[] j = o.parts.get(o.joinedAt);
            int from = total, to = 0;
            for (int[] p : o.parts) {
                if (p[2] == 'K') continue;
                from = Math.min(from, p[0]);
                to = Math.max(to, p[1]);
            }
            List<String[]> was = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (st[i] >= from && end(i) <= to) was.add(new String[] {values[i], readings[i]});
            }
            offerUndo(j[0], reading(j[0], j[1]), from, was);
        } else {
            undoStart = -1;
        }
        watchJoin(o);
        host.sendSegments(spec(o), offset, trace);
        beforeSig = before;
        pendingSegs = shown;
        removeCallbacks(clearPending);
        postDelayed(clearPending, PENDING_MS);
        rebuild();
    }

    /** The engine answered a join: the joined segment selected when its text did not change. */
    private void checkJoinWatch(String[] v, String[] r) {
        int start = joinWatchStart;
        String key = joinWatchKey, text = joinWatchText;
        joinWatchStart = -1;
        if (start < 0 || key == null || text == null) return;
        int at = 0;
        for (int i = 0; i < r.length; i++) {
            if (at == start && r[i].equals(key)) {
                if (v[i].equals(text)) {
                    final int index = i;
                    MozkeyBridge.trace("strip join gave the same text " + text + ": segment " + i + " selected");
                    post(() -> host.tapSegment(index));
                }
                return;
            }
            at += r[i].codePointCount(0, r[i].length());
            if (at > start) return;
        }
    }

    /** Watches a join of whole segments ([o]'s joined part): see joinWatchStart. */
    private void watchJoin(Outcome o) {
        joinWatchStart = -1;
        if (o.joinedAt < 0) return;
        int[] j = o.parts.get(o.joinedAt);
        boolean startOk = j[0] == 0 || isB(j[0]);
        boolean endOk = j[1] == total || isB(j[1]);
        if (!startOk || !endOk) return;  // part of a segment joined: no text to compare with
        StringBuilder text = new StringBuilder();
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (st[i] >= j[0] && end(i) <= j[1]) {
                text.append(values[i]);
                count++;
            }
        }
        if (count < 2) return;
        joinWatchStart = j[0];
        joinWatchKey = reading(j[0], j[1]);
        joinWatchText = text.toString();
    }

    private void offerUndo(int start, String key, int from, List<String[]> was) {
        undoStart = start;
        undoKey = key;
        undoFrom = from;
        undoSegs = was;
        removeCallbacks(clearUndo);
        postDelayed(clearUndo, UNDO_MS);
    }

    private void join(int s) {
        int i = idxAt(s) - 1;
        if (i < 0 || i + 1 >= n) return;
        Outcome o = new Outcome();
        o.cls = new char[total];
        keep(o, 0, i);
        o.joinedAt = o.parts.size();
        o.parts.add(new int[] {st[i], end(i + 1), 'F', -1});
        keep(o, i + 2, n);
        apply(o, "strip boundary tap " + s);
    }

    private void undo() {
        if (undoSegs == null || undoStart < 0) return;
        // Only the join is taken back: what was typed or picked since then stays.
        List<String[]> shown = takenBack(values, readings, undoFrom, undoSegs);
        int offset = displayOffset(undoStart);
        undoStart = -1;
        removeCallbacks(clearUndo);
        if (shown == null) {
            invalidate();
            return;
        }
        StringBuilder spec = new StringBuilder();
        for (String[] s : shown) spec.append("K\t").append(s[1]).append('\t').append(s[0]).append('\n');
        joinWatchStart = -1;
        host.sendSegments(spec.toString(), offset, "strip undo");
        beforeSig = sig();
        pendingSegs = shown;
        removeCallbacks(clearPending);
        postDelayed(clearPending, PENDING_MS);
        rebuild();
    }

    /** The joined segment the undo is on, or -1. */
    private int undoIndex() {
        if (undoStart < 0 || drag != null) return -1;
        for (int i = 0; i < n; i++) {
            if (st[i] == undoStart && readings[i].equals(undoKey)) {
                return takenBack(values, readings, undoFrom, undoSegs) != null ? i : -1;
            }
        }
        return -1;
    }

    /**
     * The engine has taken the segments sent, and the band's data is what it made of them: had it
     * refused them, the band would go on showing them, and take no touch, until PENDING_MS.
     */
    void answered() {
        if (pendingSegs == null) return;
        removeCallbacks(clearPending);
        clearPending.run();
    }

    // ------------------------------------------------------------------ pieces

    // While dragging, kanji turn into kana only beside the handle, one kanji at a time where
    // the reading can be split over them (駅前: えき|まえ); a run that cannot (今日) turns
    // whole. Per reading character: the piece it is in, and at a piece's start its text.
    private int[] pStart = new int[0], pEnd = new int[0];
    private String[] pText = new String[0], pRuby = new String[0];
    private boolean[] pKanji = new boolean[0];
    /** Kanji run TAB reading -> its groups {kanji count, reading length}... (engine), or null: whole. */
    private final Map<String, int[]> splits = new HashMap<>();
    private final java.util.Set<String> splitAsked = new java.util.HashSet<>();

    private void buildPieces() {
        pStart = new int[total];
        pEnd = new int[total];
        pText = new String[total];
        pRuby = new String[total];
        pKanji = new boolean[total];
        List<String> ask = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int a = st[i], segEnd = end(i);
            boolean ok = true;
            List<int[]> ranges = new ArrayList<>();  // {start, end}
            List<String[]> texts = new ArrayList<>();  // {text, ruby, kanji}
            for (String[] part : parts[i]) {
                int[] b = part[0].codePoints().toArray();
                if (part[1].isEmpty()) {
                    for (int c : b) {
                        ranges.add(new int[] {a, a + 1});
                        texts.add(new String[] {new String(new int[] {c}, 0, 1), "", ""});
                        a++;
                    }
                    continue;
                }
                int len = part[1].codePointCount(0, part[1].length());
                String key = part[0] + "\t" + part[1];
                int[] sp = splits.get(key);
                if (b.length >= 2 && !splits.containsKey(key) && !splitAsked.contains(key)) ask.add(key);
                if (sp != null && fits(sp, b.length, len)) {
                    // Groups of kanji, each with its own reading ({kanji count, reading length}...).
                    int[] r = part[1].codePoints().toArray();
                    int at = 0, kat = 0;
                    for (int g = 0; g + 1 < sp.length; g += 2) {
                        ranges.add(new int[] {a + at, a + at + sp[g + 1]});
                        texts.add(new String[] {new String(b, kat, sp[g]), new String(r, at, sp[g + 1]), "1"});
                        kat += sp[g];
                        at += sp[g + 1];
                    }
                } else {
                    ranges.add(new int[] {a, a + len});
                    texts.add(new String[] {part[0], part[1], "1"});
                }
                a += len;
            }
            if (a != segEnd) ok = false;
            if (!ok) {  // the parts do not match the reading: the segment is one piece
                ranges.clear();
                texts.clear();
                ranges.add(new int[] {st[i], segEnd});
                texts.add(new String[] {values[i], readings[i], "1"});
            }
            for (int k = 0; k < ranges.size(); k++) {
                int[] r = ranges.get(k);
                for (int j = r[0]; j < r[1] && j < total; j++) {
                    pStart[j] = r[0];
                    pEnd[j] = r[1];
                }
                if (r[0] < total) {
                    pText[r[0]] = texts.get(k)[0];
                    pRuby[r[0]] = texts.get(k)[1];
                    pKanji[r[0]] = !texts.get(k)[2].isEmpty();
                }
            }
        }
        splitNeed = ask;
    }

    /** Kanji runs whose split is not known yet: asked for when a boundary is pressed. */
    private List<String> splitNeed = new ArrayList<>();

    private static boolean fits(int[] sp, int kanji, int reading) {
        int k = 0, r = 0;
        for (int g = 0; g + 1 < sp.length; g += 2) {
            if (sp[g] <= 0 || sp[g + 1] <= 0) return false;
            k += sp[g];
            r += sp[g + 1];
        }
        return k == kanji && r == reading;
    }

    /** The engine splits kanji runs' readings over their kanji, off the main thread. */
    private void askSplits(List<String> wanted) {
        List<String> keys = new ArrayList<>();
        for (String k : wanted) if (splitAsked.add(k)) keys.add(k);
        if (keys.isEmpty()) return;
        SegmentStrip.runOffMain(() -> {
            String out = MozkeyBridge.kanjiSplit(String.join("\n", keys));
            MozkeyBridge.trace("strip kanji split " + String.join("|", keys).replace('\t', ' ') + " -> " + out.replace('\n', '|'));
            String[] lines = out.split("\n", -1);
            Map<String, int[]> got = new HashMap<>();
            for (int i = 0; i < keys.size(); i++) {
                int[] v = null;
                if (i < lines.length && !lines[i].isEmpty()) {
                    try {
                        String[] f = lines[i].split(",");
                        v = new int[f.length * 2];
                        for (int k = 0; k < f.length; k++) {
                            String[] gl = f[k].split(":");
                            v[2 * k] = Integer.parseInt(gl[0]);
                            v[2 * k + 1] = Integer.parseInt(gl[1]);
                        }
                    } catch (NumberFormatException e) {
                        v = null;
                    }
                }
                got.put(keys.get(i), v);
            }
            post(() -> {
                splits.putAll(got);
                if (total > 0) buildPieces();
                if (drag != null && drag.layout != null) {
                    drag.layout = dragLayout(drag.kind, drag.s, drag.p, dragWidth());
                    place();
                }
            });
        });
    }

    /** A kanji piece shows kana while the handle is at its start, inside it or at its end. */
    private boolean pieceOpen(int start, int p) {
        return !pKanji[start] || (start <= p && p <= pEnd[start]);
    }

    // ------------------------------------------------------------------ drag

    /** Where things go while dragging: one element per reading character. */
    static final class DragLayout {
        Flow f;
        int[] kind;     // per character: 0 kana cell, 1 a kanji piece as kanji, 2 hidden (in one)
        int[] seg;      // per character: its segment
        float[] w, lead, content;  // per character: width, segment padding before, text width
        Outcome out;
        boolean[] cut;  // per position 0..total: a boundary after a release
    }

    final class Drag {
        int kind, s, p, lo;
        float x0, y0, cx, cy;    // raw (screen) finger: at the press, now
        float lastX, lastY;      // where the finger was at the last step
        float accX, accY;        // finger travel not yet turned into steps
        boolean moved, placed;
        int line;                // the line the handle is on
        int scrollLine;          // first line the panel shows
        DragLayout layout;
        // Per character: current place (panel layout coordinates) and where it is going.
        float[] curX, curY, curW, fromX, fromY, fromW, toX, toY, toW;
        long[] since;
        // The handle: a spring.
        float hx, hy, hvx, hvy, htx, hty;
        long last;
        String preview = "";
        // The colours under the letters, by line: all of the sentence, what is converted again, what changes.
        @SuppressWarnings("unchecked")
        final List<Sheet>[] sheets = new List[] {new ArrayList<Sheet>(), new ArrayList<Sheet>(), new ArrayList<Sheet>()};
        // The glass look's handle, and where the panel was when its glass was mixed.
        GlassLens lens;
        float[] litAt;
        int litOn, litTall;
    }

    /** One end of a sheet: at a place, or at the handle wherever that is; it goes there as the letters do. */
    private static final class Edge {
        private float at, off;
        private boolean held;       // by the handle
        private long since;

        float now(long now, float hx) {
            return (held ? hx : at) + (moving(now) ? off * (1 - EASE.getInterpolation((now - since) / (float) TWEEN_MS)) : 0);
        }

        boolean moving(long now) {
            return off != 0 && now - since < TWEEN_MS;
        }

        void set(float to, boolean hold) {
            at = to;
            held = hold;
            off = 0;
        }

        void go(float to, boolean hold, long now, float hx) {
            if (hold == held && (hold || Math.abs(to - at) < .01f)) return;
            float from = now(now, hx);
            set(to, hold);
            off = from - (hold ? hx : to);
            since = now;
        }
    }

    /** One colour on one line of the dragged sentence: a single shape, whatever its letters are doing. */
    private static final class Sheet {
        final Edge l = new Edge(), r = new Edge();
        boolean on;                 // else it is on its way out
        boolean first, last;        // it holds the sentence's first letter, its last
    }

    /** Where the colours go with the layout there is now: every one grows and shrinks at its ends only. */
    private void spread(Drag d, long now) {
        DragLayout L = d.layout;
        for (int g = 0; g < d.sheets.length; g++) {
            List<Sheet> sheets = d.sheets[g];
            int lines = Math.max(sheets.size(), L.f.lines);
            float[] l = new float[lines], r = new float[lines];
            int[] a = new int[lines], b = new int[lines];
            java.util.Arrays.fill(a, -1);
            for (int j = 0; j < total; j++) {
                char cl = L.out.cls[j];
                if (L.kind[j] == 2 || g == 1 && cl != 'R' || g == 2 && dragKind(cl) == 0) continue;
                int i = L.f.line[j];
                if (a[i] < 0) {
                    a[i] = j;
                    l[i] = L.f.x[j];
                }
                b[i] = L.kind[j] == 1 ? pEnd[j] : j + 1;
                r[i] = L.f.x[j] + L.w[j];
            }
            for (int i = 0; i < lines; i++) {
                if (i == sheets.size()) sheets.add(new Sheet());
                Sheet s = sheets.get(i);
                boolean above = i > 0 && a[i - 1] >= 0, below = i + 1 < lines && a[i + 1] >= 0;
                if (a[i] < 0) {  // back to where the rest of it is
                    if (!s.on) continue;
                    s.on = false;
                    if (g == 0 || above) s.r.go(s.l.at, s.l.held, now, d.hx);
                    else if (below) s.l.go(s.r.at, s.r.held, now, d.hx);
                    else {
                        s.l.go(0, true, now, d.hx);
                        s.r.go(0, true, now, d.hx);
                    }
                    continue;
                }
                boolean here = g > 0 && i == d.line, hl = here && a[i] == d.p, hr = here && b[i] == d.p;
                if (!d.placed) {
                    s.l.set(l[i], hl);
                    s.r.set(r[i], hr);
                } else {
                    if (!s.on && !s.l.moving(now) && !s.r.moving(now)) {  // it comes from where the rest of it is
                        float from = g == 0 || above ? l[i] : below ? r[i] : Math.max(l[i], Math.min(r[i], d.hx));
                        s.l.set(from, false);
                        s.r.set(from, false);
                    }
                    s.l.go(l[i], hl, now, d.hx);
                    s.r.go(r[i], hr, now, d.hx);
                }
                s.on = true;
                s.first = a[i] == 0;
                s.last = b[i] >= total;
            }
        }
    }

    private DragLayout dragLayout(int kind, int s, int p, float width) {
        DragLayout L = new DragLayout();
        L.out = outcome(kind, s, p);
        L.cut = new boolean[total + 1];
        for (int[] part : L.out.parts) L.cut[part[0]] = true;
        if (L.out.none) for (int i = 0; i < n; i++) L.cut[st[i]] = true;
        L.cut[p] = true;
        L.cut[0] = false;
        float[] w = new float[total], gap = new float[total];
        int[] pos = new int[total];
        boolean[] mark = new boolean[total];
        L.kind = new int[total];
        L.seg = new int[total];
        L.w = w;
        L.lead = new float[total];
        L.content = new float[total];
        float pad = dp(8);
        for (int i = 0; i < n; i++) {
            for (int j = st[i]; j < end(i); j++) {
                L.seg[j] = i;
                int ps = pStart[j];
                boolean open = pieceOpen(ps, p);
                if (!open && j != ps) {  // inside a kanji piece shown as kanji
                    L.kind[j] = 2;
                    pos[j] = -1;
                    continue;
                }
                float content;
                if (open) {
                    L.kind[j] = 0;
                    content = kanaCell;
                } else {
                    L.kind[j] = 1;
                    content = Math.max(base.measureText(pText[ps]), ruby.measureText(pRuby[ps]));
                }
                int coverEnd = open ? j + 1 : pEnd[ps];
                L.lead[j] = j == st[i] ? pad : 0;
                L.content[j] = content;
                w[j] = L.lead[j] + content + (coverEnd >= end(i) ? pad : 0);
                pos[j] = j;
                mark[j] = true;
            }
        }
        // The lens at the handle covers more than its two letters: the rest makes way.
        // At the end there is none on its right, and the segment's own padding on its left.
        if (p > 0 && (p == total || L.kind[p] != 2) && GlassLayer.active()) {
            boolean large = loupe();
            if (p < total) gap[p] = dp(large ? 14 : 20);
            if (large && p + 1 < total) gap[p + 1] = dp(7);
            if (large && p > 1) gap[p - 1] = dp(7);
        }
        L.f = flow(w, gap, pos, mark, width);
        L.f.spot(total, L.f.endX + (GlassLayer.active() && !loupe() ? dp(4) : 0), L.f.endLine);
        // A hidden character sits at the end of the piece it belongs to.
        float lastX = 0, lastW = 0;
        int lastLine = 0;
        for (int j = 0; j < total; j++) {
            if (L.kind[j] == 2) {
                L.f.x[j] = lastX + lastW;
                L.f.line[j] = lastLine;
            } else {
                lastX = L.f.x[j];
                lastW = w[j];
                lastLine = L.f.line[j];
            }
        }
        return L;
    }

    private boolean loupe() {
        return GlassLayer.active() && Glass.look(getContext()).loupe;
    }

    private void startDrag(int kind, int s, MotionEvent e) {
        Drag d = new Drag();
        d.kind = kind;
        d.s = s;
        d.p = s;
        d.lo = kind == SPLIT ? 1 : 0;
        d.x0 = d.cx = d.lastX = e.getRawX();
        d.y0 = d.cy = d.lastY = e.getRawY();
        d.curX = new float[total];
        d.curY = new float[total];
        d.curW = new float[total];
        d.fromX = new float[total];
        d.fromY = new float[total];
        d.fromW = new float[total];
        d.toX = new float[total];
        d.toY = new float[total];
        d.toW = new float[total];
        d.since = new long[total];
        drag = d;
        if (!splitNeed.isEmpty()) askSplits(splitNeed);
        ViewParent p = getParent();
        if (p != null) p.requestDisallowInterceptTouchEvent(true);
        invalidate();
    }

    /** The scroll view the band is in (sideways for one line, up and down for several). */
    private View scroller() {
        ViewParent p = getParent();
        while (p instanceof View) {
            if (p instanceof android.widget.HorizontalScrollView || p instanceof android.widget.ScrollView) return (View) p;
            p = p.getParent();
        }
        return null;
    }

    /** The whole strip (the scroll view's parent): the lifted panel is as wide as it. */
    private View stripView() {
        View sc = scroller();
        return sc != null && sc.getParent() instanceof View ? (View) sc.getParent() : sc;
    }

    /** Width the lifted panel wraps the sentence in: the strip's width inside the panel's padding. */
    private float dragWidth() {
        View st = stripView();
        float w = st != null && st.getWidth() > 0 ? st.getWidth() : getWidth();
        return Math.max(cell, w - 2 * panelPad());
    }

    private int dragLines = 3;

    /** There are [dp] around the segments for their shadows. */
    void setRoom(float dp) {
        if (slab.room == dp) return;
        slab.room = dp;
        invalidate();
    }

    void setCornerRadius(float r) {
        if (Math.abs(r - outer) < 0.5f) return;
        outer = r;
        invalidate();
    }

    /** Lines the lifted panel may grow to (the setting, never fewer than the strip's own). */
    void setDragLines(int lines) {
        dragLines = Math.max(1, lines);
    }

    /** The finger has moved far enough: the panel lifts and the drag begins. */
    private void beginMove() {
        Drag d = drag;
        d.moved = true;
        d.lastX = d.cx;
        d.lastY = d.cy;
        d.layout = dragLayout(d.kind, d.s, d.p, dragWidth());
        d.preview = preview(d.layout.out, d.kind);
        d.line = -1;
        d.last = SystemClock.uptimeMillis();
        place();
        showPanel();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /**
     * The finger works like a trackpad: sideways travel steps the handle one reading character
     * at a time (on through line ends), a longer travel up or down jumps a line.
     */
    private void track() {
        Drag d = drag;
        if (d == null || !d.moved) return;
        d.accX += d.cx - d.lastX;
        d.accY += d.cy - d.lastY;
        d.lastX = d.cx;
        d.lastY = d.cy;
        int p = d.p;
        int line = d.line;
        // Sideways stays on the handle's line: at a line's end it stops (up/down changes lines).
        while (d.accX >= stepX) {
            if (p >= total || !onLine(d, p + 1, line)) { d.accX = 0; break; }
            p++;
            d.accX -= stepX;
        }
        while (d.accX <= -stepX) {
            if (p <= d.lo || !onLine(d, p - 1, line)) { d.accX = 0; break; }
            p--;
            d.accX += stepX;
        }
        if (Math.abs(d.accY) >= stepY) {
            int dir = d.accY > 0 ? 1 : -1;
            int[] q = lineJump(d, p, dir);
            if (q != null) {
                p = q[0];
                line = q[1];
                d.accY -= dir * stepY;
                d.accX = 0;
            } else {
                d.accY = 0;
            }
        }
        if (p == d.p && line == d.line) {
            if (d.lens != null && panelView != null) panelView.postInvalidateOnAnimation();  // it leans to the finger
            return;
        }
        d.line = line;
        if (p == d.p) {  // the same boundary, drawn on the other line (a line break)
            place();
            return;
        }
        int lo = Math.min(p, d.p), hi = Math.max(p, d.p);
        boolean crossed = false;
        for (int i = 1; i < n; i++) if (st[i] != d.s && st[i] > lo && st[i] <= hi) crossed = true;
        performHapticFeedback(crossed ? HapticFeedbackConstants.VIRTUAL_KEY : HapticFeedbackConstants.CLOCK_TICK);
        d.p = p;
        d.layout = dragLayout(d.kind, d.s, p, dragWidth());
        d.preview = preview(d.layout.out, d.kind);
        place();
    }

    /** True when position [p], with the handle there, is drawn on [line]. */
    private boolean onLine(Drag d, int p, int line) {
        if (line < 0) return true;
        List<float[]> spots = dragLayout(d.kind, d.s, p, dragWidth()).f.spots.get(p);
        if (spots == null) return false;
        for (float[] q : spots) if ((int) q[1] == line) return true;
        return false;
    }

    /** The boundary on the line above or below ([dir]) nearest the handle: {position, line}, or null. */
    private int[] lineJump(Drag d, int p, int dir) {
        DragLayout L = dragLayout(d.kind, d.s, p, dragWidth());
        float[] at = spotOf(L, p, d.line);
        if (at == null) return null;
        int line = (int) at[1] + dir;
        if (line < 0 || line >= L.f.lines) return null;
        int best = -1;
        float bestD = Float.MAX_VALUE;
        for (Map.Entry<Integer, List<float[]>> en : L.f.spots.entrySet()) {
            int q = en.getKey();
            if (q < d.lo || q > total) continue;
            for (float[] sp : en.getValue()) {
                if ((int) sp[1] != line) continue;
                float dd = Math.abs(sp[0] - at[0]);
                if (dd < bestD) {
                    bestD = dd;
                    best = q;
                }
            }
        }
        return best < 0 ? null : new int[] {best, line};
    }

    /** Where position [p] is drawn: on [line] when it is there (a line break has two places). */
    private static float[] spotOf(DragLayout L, int p, int line) {
        List<float[]> spots = L.f.spots.get(p);
        if (spots == null || spots.isEmpty()) return null;
        for (float[] q : spots) if ((int) q[1] == line) return q;
        return spots.get(spots.size() - 1);
    }

    /** New targets for the characters and the handle (panel layout coordinates). */
    private void place() {
        Drag d = drag;
        DragLayout L = d.layout;
        long now = SystemClock.uptimeMillis();
        float lh = lineHeight();
        for (int j = 0; j < total; j++) {
            float tx = L.f.x[j];
            float ty = L.f.line[j] * lh;
            float tw = L.w[j];
            if (!d.placed) {
                d.curX[j] = d.fromX[j] = d.toX[j] = tx;
                d.curY[j] = d.fromY[j] = d.toY[j] = ty;
                d.curW[j] = d.fromW[j] = d.toW[j] = tw;
            } else if (tx != d.toX[j] || ty != d.toY[j] || tw != d.toW[j]) {
                d.fromX[j] = d.curX[j];
                d.fromY[j] = d.curY[j];
                d.fromW[j] = d.curW[j];
                d.toX[j] = tx;
                d.toY[j] = ty;
                d.toW[j] = tw;
                d.since[j] = now;
            }
        }
        float[] sp = spotOf(L, d.p, d.line);
        d.htx = sp != null ? sp[0] : 0;
        d.hty = sp != null ? sp[1] * lh : 0;
        d.line = sp != null ? (int) sp[1] : 0;
        if (!d.placed) {
            d.hx = d.htx;
            d.hy = d.hty;
        }
        spread(d, now);
        d.placed = true;
        // Lines beyond what the panel shows scroll, keeping the handle's line in view.
        int visible = visibleLines(L);
        if (d.line < d.scrollLine) d.scrollLine = d.line;
        if (d.line >= d.scrollLine + visible) d.scrollLine = d.line - visible + 1;
        d.scrollLine = Math.max(0, Math.min(d.scrollLine, L.f.lines - visible));
        updatePanel();
        if (panelView != null) panelView.postInvalidateOnAnimation();
    }

    private int visibleLines(DragLayout L) {
        return Math.max(1, Math.min(L.f.lines, dragLines));
    }

    private void endDrag(boolean release) {
        Drag d = drag;
        if (d == null) return;
        drag = null;
        hidePanel();
        MozkeyBridge.trace("strip drag end release=" + release + " moved=" + d.moved);
        if (release && d.moved) {
            Outcome o = outcome(d.kind, d.s, d.p);
            if (!o.none) {
                apply(o, "strip boundary drag " + (d.kind == SPLIT ? "split " : "move ") + d.s + "->" + d.p);
                if (!multi) keepInView(d.p);
            }
        }
        requestLayout();
        invalidate();
    }

    /** One line: scroll so the boundary at [pos] is in the middle. */
    private void keepInView(int pos) {
        post(() -> {
            View sc = scroller();
            if (restFlow == null || sc == null) return;
            float[] sp = restFlow.first(pos);
            if (sp == null) return;
            sc.scrollTo(Math.max(0, Math.round(sp[0] - (sc.getWidth() - sc.getPaddingLeft() - sc.getPaddingRight()) / 2f)), 0);
        });
    }

    // ------------------------------------------------------------------ bubble

    private String preview(Outcome o, int kind) {
        if (o.none) return kind == SPLIT ? "区切りを足す位置へ" : "そのまま";
        List<String> want = new ArrayList<>();
        String left = null, right = null;
        if (o.leftPart >= 0) {
            int[] p = o.parts.get(o.leftPart);
            left = reading(p[0], p[1]);
            want.add(left);
        }
        if (o.rightPart >= 0) {
            int[] p = o.parts.get(o.rightPart);
            right = reading(p[0], p[1]);
            want.add(right);
        }
        askConversions(want);
        if (o.split) return "ここで区切る → " + shown(left, false) + " ｜ " + shown(right, false);
        String lt = left != null ? shown(left, false) + (o.leftJoined ? "（結合）" : "") : "";
        String rt = right != null ? shown(right, o.rightPart >= 0 && o.parts.get(o.rightPart)[2] == 'A')
            + (o.rightJoined ? "（結合）" : "") : (o.rightKept ? "" : "（文末）");
        if (lt.isEmpty()) return rt;
        if (rt.isEmpty()) return lt;
        return lt + " ｜ " + rt;
    }

    private String shown(String reading, boolean spaced) {
        String v = conv.get(reading);
        if (v == null) return reading;
        return spaced ? v : v.replace(" ", "");
    }

    /** Mozc's conversion of readings for the bubble, off the main thread (helper session). */
    private void askConversions(List<String> readingsWanted) {
        List<String> need = new ArrayList<>();
        for (String r : readingsWanted) if (!conv.containsKey(r) && asked.add(r)) need.add(r);
        if (need.isEmpty()) return;
        SegmentStrip.runOffMain(() -> {
            String out = MozkeyBridge.readingCosts("", need);
            String[] lines = out.split("\n", -1);
            Map<String, String> got = new HashMap<>();
            for (int i = 0; i < need.size() && i + 1 < lines.length; i++) {
                String[] f = lines[i + 1].split("\t", -1);
                if (f.length >= 5 && !f[4].isEmpty()) got.put(need.get(i), f[4].replace('\u001f', ' '));
            }
            post(() -> {
                conv.putAll(got);
                if (drag != null && drag.layout != null) {
                    drag.preview = preview(drag.layout.out, drag.kind);
                    if (panelView != null) panelView.invalidate();
                }
            });
        });
    }

    // ------------------------------------------------------------------ lifted panel

    private android.widget.PopupWindow panel;
    private Panel panelView;
    private final int[] panelAt = new int[3];  // x, y, height it is shown at

    private float panelPad() {
        return dp(8);
    }

    private float bubbleSpace() {
        return dp(28) + dp(6);
    }

    /** The panel's size and place for the current drag: above the strip, growing upward. */
    private int[] panelGeometry() {
        Drag d = drag;
        View sc = scroller();
        if (d == null || d.layout == null || sc == null) return null;
        int lines = visibleLines(d.layout);
        float pad = panelPad();
        int h = Math.round(bubbleSpace() + pad + lines * lineHeight() - lineGap + pad);
        View strip = stripView();
        int w = strip.getWidth();
        int[] loc = new int[2];
        sc.getLocationInWindow(loc);
        int[] sl = new int[2];
        strip.getLocationInWindow(sl);
        int[] me = new int[2];
        getLocationInWindow(me);
        // The strip's top: the scroll view's top (several lines) or the chips' top (one line).
        int stripTop = multi ? loc[1] : me[1] + Math.round(top0());
        int x = sl[0];
        int y = stripTop - h - Math.round(dp(4));
        return new int[] {x, y, w, h};
    }

    private void showPanel() {
        int[] g = panelGeometry();
        if (g == null || getWindowToken() == null) return;
        Context ctx = getContext();
        if (panelView == null || panelView.getContext() != ctx) panelView = new Panel(ctx);
        if (panel == null) {
            panel = new android.widget.PopupWindow(panelView, g[2], g[3], false);
            panel.setTouchable(false);
            panel.setFocusable(false);
            panel.setOutsideTouchable(false);
            panel.setClippingEnabled(false);
            panel.setAnimationStyle(0);
            panel.setInputMethodMode(android.widget.PopupWindow.INPUT_METHOD_NOT_NEEDED);
        }
        android.graphics.drawable.GradientDrawable back = new android.graphics.drawable.GradientDrawable();
        back.setColor(bg);
        back.setCornerRadius(dp(18));
        boolean glass = GlassLayer.active();
        panel.setBackgroundDrawable(glass ? new GlassLayer.Ground(panelView, dp(18), dp(18), true) : back);
        panel.setElevation(dp(6));
        // The popup keeps the size it was made with: this drag's own size, every time.
        panel.setWidth(g[2]);
        panel.setHeight(g[3]);
        try {
            panel.showAtLocation(this, android.view.Gravity.NO_GRAVITY, g[0], g[1]);
            panelAt[0] = g[0];
            panelAt[1] = g[1];
            panelAt[2] = g[3];
            panelView.setAlpha(0f);
            panelView.setTranslationY(dp(12));
            panelView.animate().alpha(1f).translationY(0f).setDuration(160).setInterpolator(EASE).start();
            removeCallbacks(watchdog);
            postDelayed(watchdog, 400);
        } catch (RuntimeException e) {
            MozkeyBridge.trace("strip panel failed: " + e);
        }
    }

    private void updatePanel() {
        if (panel == null || !panel.isShowing()) return;
        int[] g = panelGeometry();
        if (g == null) return;
        if (g[0] != panelAt[0] || g[1] != panelAt[1] || g[3] != panelAt[2] || g[2] != panel.getWidth()) {
            panel.setWidth(g[2]);
            panel.setHeight(g[3]);
            panel.update(g[0], g[1], g[2], g[3]);
            panelAt[0] = g[0];
            panelAt[1] = g[1];
            panelAt[2] = g[3];
        }
    }

    private void hidePanel() {
        removeCallbacks(watchdog);
        android.widget.PopupWindow pw = panel;
        if (pw != null && pw.isShowing()) {
            try {
                pw.dismiss();
            } catch (RuntimeException e) {
                MozkeyBridge.trace("strip panel dismiss failed: " + e);
                panel = null;  // a fresh one next time
                if (panelView != null) panelView.setVisibility(View.GONE);
            }
        }
    }

    /** True from a finger going down on the band until it lifts or the touch is cancelled. */
    private boolean touching;
    private long lastTouch;

    /**
     * The panel lives in a window of its own: if the touch that lifted it never ends here (the
     * band was hidden, moved or swapped mid-drag), nothing else would take it down.
     */
    private final Runnable watchdog = new Runnable() {
        @Override
        public void run() {
            android.widget.PopupWindow pw = panel;
            if (pw == null || !pw.isShowing()) return;
            long idle = SystemClock.uptimeMillis() - lastTouch;
            boolean gone = drag == null || !drag.moved || !isAttachedToWindow() || !isShown()
                || getWindowVisibility() != View.VISIBLE || !touching || idle > 8000;
            if (gone) {
                MozkeyBridge.trace("strip panel watchdog drag=" + (drag != null) + " attached=" + isAttachedToWindow()
                    + " shown=" + isShown() + " touching=" + touching + " idle=" + idle);
                drag = null;
                hidePanel();
                requestLayout();
                invalidate();
                return;
            }
            postDelayed(this, 400);
        }
    };

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != View.VISIBLE && drag != null) {
            drag = null;
            touching = false;
            hidePanel();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        drag = null;
        touching = false;
        hidePanel();
        super.onDetachedFromWindow();
    }

    /** The lifted panel: the bubble on top, the sentence as it is being dragged below it. */
    final class Panel extends View {
        private final Glass.Piece sheet = new Glass.Piece();

        Panel(Context ctx) {
            super(ctx);
        }

        /** The lens's glass: one for the whole sentence, so that it does not flicker on the way. */
        private void mix(Drag d, float[] at, int visible) {
            if (d.lens == null) {
                d.lens = new GlassLens(getResources().getDisplayMetrics().density);
                d.lens.put(d.hx, d.hy + chipH / 2, handleWidth(), SystemClock.uptimeMillis());
            }
            if (d.litAt != null && d.litAt[0] == at[0] && d.litAt[1] == at[1] && d.litOn == Glass.drawn()
                && d.litTall == visible) return;
            RectF all = new RectF(0, 0, dragWidth(), visible * lineHeight() - lineGap);
            all.offset(at[0], at[1] + d.scrollLine * lineHeight());
            d.lens.g.milk = Glass.milk(getContext());
            d.lens.g.dense = Glass.dense(getContext(), all, 0, true, true);
            d.litAt = at;
            d.litOn = Glass.drawn();
            d.litTall = visible;
        }

        @Override
        protected void onDraw(Canvas c) {
            Drag d = drag;
            if (d == null || d.layout == null) {
                post(SegmentBand.this::hidePanel);
                return;
            }
            float pad = panelPad(), top = bubbleSpace() + pad;
            boolean glass = GlassLayer.active();
            float[] at = null;
            if (glass) {
                at = GlassLayer.on(this);
                at[1] -= getTranslationY();  // where it comes to rest
            }
            int visible = visibleLines(d.layout);
            float areaH = visible * lineHeight() - lineGap;
            c.save();
            // The lens stands out over the line; other lines are only there to scroll.
            float over = dp(glass && d.layout.f.lines <= visible ? 9 : 4);
            c.clipRect(0, top - over, getWidth(), top + areaH + over);
            c.translate(pad, top - d.scrollLine * lineHeight());
            if (glass) at = new float[] {at[0] + pad, at[1] + top - d.scrollLine * lineHeight()};
            if (glass) mix(d, at, visible);
            boolean more = drawDrag(c, d, at);
            c.restore();
            // The bubble: what a release gives, over the handle.
            String t = d.preview;
            if (!t.isEmpty()) {
                float tw = small.measureText(t);
                float h = dp(28), w = Math.min(getWidth() - dp(8), tw + dp(24));
                float hx = pad + d.hx;
                float x = Math.max(dp(4), Math.min(getWidth() - w - dp(4), hx - w / 2));
                float y = dp(4);
                rect.set(x, y, x + w, y + h);
                if (glass) {
                    sheet.box.set(rect);
                    sheet.round(h / 2);
                    sheet.lens = true;
                    float ox = at[0] - pad, oy = at[1] - top + d.scrollLine * lineHeight();
                    Glass.dress(getContext(), sheet, ox, oy, 0, true);
                    Glass.piece(getContext(), c, sheet, ox, oy);
                    small.setColor(text);
                } else {
                    fill.setStyle(Paint.Style.FILL);
                    fill.setColor((text & 0x00FFFFFF) | 0xF2000000);
                    c.drawRoundRect(rect, h / 2, h / 2, fill);
                    small.setColor(bg);
                }
                Paint.FontMetrics fm = small.getFontMetrics();
                c.save();
                c.clipRect(x + dp(8), y, x + w - dp(8), y + h);
                c.drawText(t, x + Math.max(dp(12), (w - tw) / 2), y + h / 2 - (fm.ascent + fm.descent) / 2, small);
                c.restore();
            }
            if (more) postInvalidateOnAnimation();
        }
    }

    // ------------------------------------------------------------------ touch

    private float downX, downY;

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int act = e.getActionMasked();
        lastTouch = SystemClock.uptimeMillis();
        if (act == MotionEvent.ACTION_DOWN) touching = true;
        else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) touching = false;
        switch (act) {
            case MotionEvent.ACTION_DOWN: {
                if (drag != null) {  // a drag whose end never came: drop it before anything new
                    MozkeyBridge.trace("strip stale drag dropped");
                    drag = null;
                    hidePanel();
                }
                pressChip = -1;
                pressUndo = false;
                if (n == 0 || restFlow == null || pendingSegs != null) return n > 0;
                downX = e.getX();
                downY = e.getY();
                float x = e.getX(), y = e.getY();
                int u = undoIndex();
                if (u >= 0 && undoRect(u).contains(x, y)) {
                    pressUndo = true;
                    ViewParent p = getParent();
                    if (p != null) p.requestDisallowInterceptTouchEvent(true);
                    return true;
                }
                // The boundary nearest the finger within its touch target.
                int best = -1;
                float bestD = Float.MAX_VALUE;
                for (int i = 1; i < n; i++) {
                    float[] sp = restFlow.first(st[i]);
                    if (sp == null) continue;
                    float top = multi ? sp[1] * lineHeight() : top0();
                    if (y < top - dp(4) || y > top + chipH + dp(4)) continue;
                    float dd = Math.abs(x - sp[0]);
                    if (dd <= target / 2 && dd < bestD) {
                        bestD = dd;
                        best = st[i];
                    }
                }
                if (best >= 0) {
                    startDrag(MOVE, best, e);
                    return true;
                }
                if (plusRect().contains(x, y)) {
                    startDrag(SPLIT, total, e);
                    return true;
                }
                if (ghostRect().contains(x, y)) {
                    pressGhost = true;
                    invalidate();
                    removeCallbacks(ghostLongPress);
                    postDelayed(ghostLongPress, android.view.ViewConfiguration.getLongPressTimeout());
                    return true;
                }
                for (int i = 0; i < n; i++) {
                    float top = multi ? restFlow.line[i] * lineHeight() : top0();
                    if (x >= restFlow.x[i] && x < restFlow.x[i] + chipW[i] && y >= top - dp(4) && y < top + chipH + dp(4)) {
                        pressChip = i;
                        return true;
                    }
                }
                return false;
            }
            case MotionEvent.ACTION_MOVE: {
                Drag d = drag;
                if (d != null) {
                    d.cx = e.getRawX();
                    d.cy = e.getRawY();
                    if (!d.moved) {
                        if (Math.abs(d.cx - d.x0) < slop && Math.abs(d.cy - d.y0) < slop) return true;
                        beginMove();
                    } else {
                        track();
                    }
                    return true;
                }
                if (pressChip >= 0 && (Math.abs(e.getX() - downX) > slop * 2 || Math.abs(e.getY() - downY) > slop * 2)) {
                    pressChip = -1;
                }
                if (pressGhost && (Math.abs(e.getX() - downX) > slop * 2 || Math.abs(e.getY() - downY) > slop * 2)) {
                    removeCallbacks(ghostLongPress);
                    pressGhost = false;
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (pressUndo) {
                    pressUndo = false;
                    int u = undoIndex();
                    if (u >= 0 && undoRect(u).contains(e.getX(), e.getY())) undo();
                    return true;
                }
                Drag d = drag;
                if (d != null) {
                    if (!d.moved) {
                        drag = null;
                        invalidate();
                        if (d.kind == MOVE) join(d.s);
                    } else {
                        endDrag(true);
                    }
                    return true;
                }
                if (pressChip >= 0) {
                    int i = pressChip;
                    pressChip = -1;
                    host.tapSegment(i);
                }
                removeCallbacks(ghostLongPress);
                if (pressGhost) {
                    pressGhost = false;
                    invalidate();
                    if (ghostRect().contains(e.getX(), e.getY())) host.tapGhost();
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                removeCallbacks(ghostLongPress);
                pressChip = -1;
                pressUndo = false;
                pressGhost = false;
                if (drag != null) {
                    drag = null;
                    hidePanel();
                    requestLayout();
                    invalidate();
                }
                return true;
            }
            default:
                return true;
        }
    }

    private RectF undoRect(int i) {
        float top = multi ? restFlow.line[i] * lineHeight() : top0();
        float r = restFlow.x[i] + chipW[i];
        return new RectF(r - dp(30), top - dp(4), r + dp(2), top + dp(26));
    }

    private RectF plusRect() {
        int p = plusIndex();
        if (n == 0 || restFlow == null || plusOut || restFlow.x.length <= p) return new RectF();
        float x = restFlow.x[p];
        float top = multi ? restFlow.line[p] * lineHeight() : top0();
        return new RectF(x - dp(4), top - dp(4), x + dp(38), top + chipH + dp(4));
    }

    private RectF ghostRect() {
        if (!ghostShown() || restFlow == null || restFlow.x.length <= n) return new RectF();
        float x = restFlow.x[n];
        float top = multi ? restFlow.line[n] * lineHeight() : top0();
        return new RectF(x - dp(2), top - dp(4), x + ghostW + dp(2), top + chipH + dp(4));
    }

    // ------------------------------------------------------------------ drawing

    @Override
    protected void onDraw(Canvas c) {
        if (restFlow == null || n == 0) return;
        Drag d = drag;
        float y0 = top0();
        int u = undoIndex();
        boolean glass = GlassLayer.active();
        if (glass) glassUnder(c, y0);
        for (int i = 0; i < n; i++) {
            float x = restFlow.x[i], w = chipW[i];
            int line = restFlow.line[i];
            float y = multi ? line * lineHeight() : y0;
            boolean lineStart = i == 0 || restFlow.line[i - 1] != line;
            boolean lineEnd = i == n - 1 || restFlow.line[i + 1] != line;
            int f = low[i] ? lowBg : chip;
            if (!glass) shape(c, x, y, w, chipH, lineStart ? outer : 0, lineEnd ? outer : 0, f);
            if (focused[i] && !glass) {
                fill.setStyle(Paint.Style.STROKE);
                fill.setStrokeWidth(dp(2));
                fill.setColor(accent);
                path.reset();
                rect.set(x + dp(1), y + dp(1), x + w - dp(1), y + chipH - dp(1));
                setRadii(lineStart ? outer - dp(1) : 0, lineEnd ? outer - dp(1) : 0);
                path.addRoundRect(rect, radii, Path.Direction.CW);
                c.drawPath(path, fill);
                fill.setStyle(Paint.Style.FILL);
            }
            int fg = low[i] ? lowText : text;
            drawChipText(c, i, x, w, y, fg, (fg & 0x00FFFFFF) | 0xB0000000);
        }
        // Boundaries: a hairline; the pressed one a thicker accent bar.
        for (int i = 1; i < n; i++) {
            float[] sp = restFlow.first(st[i]);
            if (sp == null || glass && d == null && (focused[i] || focused[i - 1])) continue;  // a gap there
            float y = multi ? sp[1] * lineHeight() : y0;
            boolean on = d != null && d.kind == MOVE && d.s == st[i];
            bar(c, sp[0], y + chipH / 2, on ? dp(3) : dp(1), on ? dp(34) : dp(26), on ? accent : hint);
        }
        // "+": drag out a new boundary.
        // The completion: faint, a dashed line under it (its head first, small, when it
        // replaces the end).
        if (ghostShown() && restFlow.x.length > n) {
            float x = restFlow.x[n] + dp(8);
            float y = multi ? restFlow.line[n] * lineHeight() : y0;
            int faint = pressGhost ? sub : SegmentStrip.mixColor(bg, text, 0.45f);
            if (glass) {
                // No pill, no glass: on the bare picture, only stronger.
                faint = pressGhost ? text : SegmentStrip.mixColor(bg, text, 0.8f);  // its dashes tell it apart
            }
            float bb = baseBaseline(y);
            float lx = x;
            if (ghostHead != null) {
                int rubyColor = ruby.getColor();
                ruby.setColor(SegmentStrip.mixColor(bg, text, glass ? 0.7f : 0.32f));
                c.drawText(ghostHead, x, bb, ruby);
                ruby.setColor(rubyColor);
                x += ruby.measureText(ghostHead) + dp(1);
            }
            base.setColor(faint);
            c.drawText(ghost, x, bb, base);
            float tw = x + base.measureText(ghost) - lx;
            x = lx;
            fill.setColor(faint);
            float ly = bb + dp(4);
            for (float dx = 0; dx < tw; dx += dp(6)) {
                c.drawRect(x + dx, ly, x + Math.min(tw, dx + dp(3)), ly + dp(1), fill);
            }
        }
        int pi = plusIndex();
        if (!plusOut && restFlow.x.length > pi) {
            float x = restFlow.x[pi];
            float y = multi ? restFlow.line[pi] * lineHeight() : y0;
            float cx = x + dp(17), cy = y + chipH / 2, r = dp(12);
            boolean on = d != null && d.kind == SPLIT;
            if (glass) {
                glassPlus(this, c, cx, cy, on);
            } else {
                fill.setStyle(on ? Paint.Style.FILL : Paint.Style.STROKE);
                fill.setStrokeWidth(dp(1.5f));
                fill.setColor(on ? splitTonal : split);
                c.drawCircle(cx, cy, r - dp(0.75f), fill);
                fill.setStyle(Paint.Style.FILL);
            }
            LucideIcon plus = new LucideIcon(LucideIcon.PLUS, glass ? text : split);
            int s = Math.round(dp(15));
            plus.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f), Math.round(cx + s / 2f), Math.round(cy + s / 2f));
            plus.draw(c);
        }
        if (u >= 0) {
            float r = restFlow.x[u] + chipW[u];
            float y = multi ? restFlow.line[u] * lineHeight() : y0;
            float cx = r - dp(13), cy = y + dp(11), rad = dp(10);
            fill.setColor(accent);
            c.drawCircle(cx, cy, rad, fill);
            LucideIcon undo = new LucideIcon(LucideIcon.UNDO, bg);
            int s = Math.round(dp(13));
            undo.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f), Math.round(cx + s / 2f), Math.round(cy + s / 2f));
            undo.draw(c);
        }
        if (d == null) drawGuide(c);
    }

    // ---- the glass look

    private final Glass.Piece slab = new Glass.Piece();

    /** Glass under the sentence: one piece as far as it goes, the picked segment a piece of its own. */
    private void glassUnder(Canvas c, float y0) {
        float[] at = GlassLayer.on(this);
        for (int i = 0; i < n; ) {
            int line = restFlow.line[i], e = i + 1;
            if (!focused[i]) while (e < n && restFlow.line[e] == line && !focused[e]) e++;
            float y = multi ? line * lineHeight() : y0;
            float x = restFlow.x[i], r = restFlow.x[e - 1] + chipW[e - 1];
            // The picked one is set apart from its neighbours.
            if (i > 0 && restFlow.line[i - 1] == line && (focused[i] || focused[i - 1])) x += dp(2.5f);
            if (e < n && restFlow.line[e] == line && (focused[i] || focused[e])) r -= dp(2.5f);
            slab.box.set(x, y, r, y + chipH);
            slab.round(outer);
            if (focused[i]) {
                slab.milk = accent;
                slab.dense = Glass.TINTED;
            } else {
                Glass.dress(getContext(), slab, at[0], at[1], 0, true);
            }
            slab.press = 0;
            if (pressChip >= i && pressChip < e) {
                slab.press = 1;
                slab.tx = restFlow.x[pressChip] + chipW[pressChip] / 2;
                slab.ty = y + chipH / 2;
            }
            Glass.piece(getContext(), c, slab, at[0], at[1]);
            for (int k = i; k < e; k++) {
                // Unsure: yellow. (The picked one has the accent already.)
                if (!low[k] || focused[k]) continue;
                shape(c, k == i ? x : restFlow.x[k], y, (k == e - 1 ? r : restFlow.x[k] + chipW[k]) - (k == i ? x : restFlow.x[k]),
                    chipH, k == i ? outer : 0, k == e - 1 ? outer : 0, Glass.lightInk() ? 0x59D89A00 : 0x66FFD21F);
            }
            i = e;
        }
    }

    private final Glass.Piece drop = new Glass.Piece();

    /** The "+": a drop of glass, in this view or in the one under the check button. */
    void glassPlus(android.view.View v, Canvas c, float cx, float cy, boolean on) {
        float[] at = GlassLayer.on(v);
        float r = dp(on ? 14 : 12.5f);
        drop.box.set(cx - r, cy - r, cx + r, cy + r);
        drop.round(r);
        Glass.dress(getContext(), drop, at[0], at[1], 0, false);
        drop.press = on ? 1 : 0;
        drop.tx = cx;
        drop.ty = cy;
        Glass.piece(getContext(), c, drop, at[0], at[1]);
        if (v == this) return;
        LucideIcon plus = new LucideIcon(LucideIcon.PLUS, text);
        int s = Math.round(dp(15));
        plus.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f), Math.round(cx + s / 2f), Math.round(cy + s / 2f));
        plus.draw(c);
    }

    /** What the tutorial asks to touch: a frame that softly comes and goes. */
    private void drawGuide(Canvas c) {
        int s = Tutorial.guided(Tutorial.SEGMENT);
        int drag = Tutorial.guided(Tutorial.DRAG_LEFT), join = Tutorial.guided(Tutorial.JOIN);
        int b = Math.max(drag, join);
        if (pendingSegs != null || (s < 0 || s >= n) && (b < 1 || b >= n)) return;
        float p = Tutorial.pulse();
        int glow = (accent & 0x00FFFFFF) | (Math.round(90 + 165 * p) << 24);
        fill.setColor(glow);
        if (s >= 0 && s < n) {
            float y = multi ? restFlow.line[s] * lineHeight() : top0(), in = dp(3);
            fill.setStyle(Paint.Style.STROKE);
            fill.setStrokeWidth(dp(2 + p));
            rect.set(restFlow.x[s] + in, y + in, restFlow.x[s] + chipW[s] - in, y + chipH - in);
            c.drawRoundRect(rect, dp(12), dp(12), fill);
            fill.setStyle(Paint.Style.FILL);
        } else {
            float[] sp = restFlow.first(st[b]);
            if (sp == null) return;
            float cy = (multi ? sp[1] * lineHeight() : top0()) + chipH / 2;
            bar(c, sp[0], cy, dp(4 + 2 * p), chipH - dp(8), glow);
            if (drag >= 0) {  // a finger's way to the left
                float t = Tutorial.sweep(), way = kanaCell * 1.2f + dp(8);
                float ease = EASE.getInterpolation(Math.min(1f, t * 1.4f));
                float a = t < 0.7f ? 1f : Math.max(0f, (1f - t) / 0.3f);
                fill.setColor((accent & 0x00FFFFFF) | (Math.round(150 * a) << 24));
                c.drawCircle(sp[0] - way * ease, cy, dp(11), fill);
            } else {  // a tap
                fill.setColor((accent & 0x00FFFFFF) | (Math.round(110 * (1 - p)) << 24));
                c.drawCircle(sp[0], cy, dp(8 + 10 * p), fill);
            }
        }
        if (Tutorial.moving()) postInvalidateOnAnimation();
    }

    private static int dragKind(char cl) {
        return cl == 'L' || cl == 'M' ? 2 : cl == 'S' ? 1 : 0;
    }

    /**
     * The colours under the letters. With the glass look only one, under what a release would change;
     * it goes on under the handle, whose lens [g] bends it, and the rest lies bare on the panel.
     * Without that look (null) the letters' chips too. True: still moving.
     */
    private boolean dragColours(Canvas c, Drag d, Glass.Piece g, long now) {
        boolean moving = false;
        int main = d.kind == SPLIT ? split : accent;
        // Letters read on it: it is between the ground and a colour they read on.
        int glassy = g == null ? 0 : Glass.legible(main) & 0x00FFFFFF | 0x99000000;
        if (g != null) g.dyes = 0;
        for (int k = g == null ? 0 : 2; k < d.sheets.length; k++) {
            int colour = g != null ? glassy : k == 0 ? chip : k == 1 ? rest : d.kind == SPLIT ? splitTonal : strong;
            for (int i = 0; i < d.sheets[k].size(); i++) {
                Sheet s = d.sheets[k].get(i);
                boolean still = !s.l.moving(now) && !s.r.moving(now);
                if (!still) moving = true;
                if (!s.on && still) continue;
                float l = s.l.now(now, d.hx), r = s.r.now(now, d.hx), y = i * lineHeight(), in = g == null ? 0 : dp(1.25f);
                if (r - l <= 4 * in + 0.5f) continue;
                if (g == null) {
                    shape(c, l, y, r - l, chipH, s.first ? outer : 0, s.last ? outer : 0, colour);
                } else {
                    shape(c, l + in, y, r - l - 2 * in, chipH, dp(13), dp(13), colour);
                    g.under(l + in, y, r - in, y + chipH, dp(13), colour);
                }
            }
        }
        return moving;
    }

    private float handleWidth() {
        return dp(loupe() ? 60 : 18);
    }

    /**
     * The sentence as it is being dragged, in panel layout coordinates; [at]: where its corner lies on
     * the glass look's picture, null without that look. True: still moving.
     */
    private boolean drawDrag(Canvas c, Drag d, float[] at) {
        long now = SystemClock.uptimeMillis();
        boolean moving = false;
        for (int j = 0; j < total; j++) {
            float t = d.since[j] == 0 ? 1f : Math.min(1f, (now - d.since[j]) / (float) TWEEN_MS);
            if (t < 1f) moving = true;
            float e = EASE.getInterpolation(t);
            d.curX[j] = d.fromX[j] + (d.toX[j] - d.fromX[j]) * e;
            d.curY[j] = d.fromY[j] + (d.toY[j] - d.fromY[j]) * e;
            d.curW[j] = d.fromW[j] + (d.toW[j] - d.fromW[j]) * e;
            if (t >= 1f) {
                d.curX[j] = d.toX[j];
                d.curY[j] = d.toY[j];
                d.curW[j] = d.toW[j];
            }
        }
        // The handle springs to where it goes (damping 0.6, stiffness 800).
        float dt = Math.min(0.032f, Math.max(0f, (now - d.last) / 1000f));
        d.last = now;
        float k = 800f, damp = 2f * 0.6f * (float) Math.sqrt(k);
        for (int step = 0; step < 4; step++) {
            float h = dt / 4f;
            d.hvx += (-k * (d.hx - d.htx) - damp * d.hvx) * h;
            d.hvy += (-k * (d.hy - d.hty) - damp * d.hvy) * h;
            d.hx += d.hvx * h;
            d.hy += d.hvy * h;
        }
        GlassLens lens = at == null ? null : d.lens;
        float move = 0;
        if (lens != null) {  // it leans a little to where the finger is on its way
            move = Glass.look(getContext()).pull;
            float lean = Math.max(-1, Math.min(1, d.accX / stepX)) * dp(3) * Math.min(1, move);
            if (lens.step(now, d.htx + lean, d.hty + chipH / 2, handleWidth(), true, move)) moving = true;
            d.hx = lens.x;
            d.hy = lens.y - chipH / 2;
            d.hvx = d.hvy = 0;
        }
        boolean springing = lens == null && (Math.abs(d.hx - d.htx) > 0.3f || Math.abs(d.hvx) > 1f
            || Math.abs(d.hy - d.hty) > 0.3f || Math.abs(d.hvy) > 1f);
        if (!springing && lens == null) {
            d.hx = d.htx;
            d.hy = d.hty;
            d.hvx = d.hvy = 0;
        }
        if (lens == null) {
            if (dragColours(c, d, null, now)) moving = true;
            dragLetters(c, d, false, true);
            int hc = d.kind == SPLIT ? split : accent;
            bar(c, d.hx, d.hy + chipH / 2, dp(3), dp(34), hc);
            fill.setColor(hc);
            c.drawCircle(d.hx, d.hy + chipH / 2 - dp(17) - dp(1), dp(4), fill);
            return moving || springing;
        }
        boolean large = loupe();
        lens.form(chipH + dp(10), large ? dp(10) : dp(4), dp(4), dp(large ? 24 : 12), large ? 1.18f : 1, move);
        if (dragColours(c, d, lens.g, now)) moving = true;
        c.save();
        c.clipOutPath(lens.shape);
        dragLetters(c, d, true, true);
        c.restore();
        lens.draw(getContext(), c, at);
        c.save();
        // Kana stand low in their line; in the lens there is no reading over them, so they come up.
        lens.into(c, d.hy + baseBaseline(0) - dp(7));
        if (large) c.translate(0, -dp(3) * Math.min(1, move));
        dragLetters(c, d, true, false);
        c.restore();
        bar(c, d.hx, d.hy + chipH / 2, dp(2), dp(28), text);
        return moving;
    }

    /** The sentence's letters as they are now, with [lines] between segments. */
    private void dragLetters(Canvas c, Drag d, boolean glass, boolean lines) {
        DragLayout L = d.layout;
        Outcome o = L.out;
        for (int j = 0; j < total; j++) {
            if (L.kind[j] == 2 || d.curW[j] < 0.5f) continue;
            char cl = o.cls[j];
            int fg = cl == 'R' && !glass ? sub : text;
            float x = d.curX[j], y = d.curY[j], w = d.curW[j];
            c.save();
            c.clipRect(x, y, x + w, y + chipH);
            // Text in the unit's content area (after the segment's padding when it starts one).
            float scale = L.w[j] > 0 ? w / L.w[j] : 1f;
            float cx = x + L.lead[j] * scale, cw = L.content[j] * scale;
            base.setColor(fg);
            if (L.kind[j] == 0) {
                String ch = new String(cps, j, 1);
                if (j == pStart[j] && !pKanji[j] && pText[j] != null) ch = pText[j];  // katakana stays
                float tw = base.measureText(ch);
                c.drawText(ch, cx + (cw - tw) / 2, baseBaseline(y), base);
            } else {
                String t = pText[j], r = pRuby[j];
                float bw = base.measureText(t), rw = ruby.measureText(r);
                c.drawText(t, cx + (cw - bw) / 2, baseBaseline(y), base);
                ruby.setColor((fg & 0x00FFFFFF) | 0xB0000000);
                float rb = y + chipH - (chipH < dp(47.5f) ? dp(3) : dp(4)) - dp(22) - ruby.getFontMetrics().descent + dp(1);
                c.drawText(r, cx + (cw - rw) / 2, rb, ruby);
            }
            c.restore();
            if (lines && j > 0 && L.cut[j] && !(glass && j == d.p)) bar(c, x, y + chipH / 2, dp(1), dp(26), glass ? text & 0x00FFFFFF | 0x70000000 : hint);
        }
    }

    private float baseBaseline(float y) {
        float padB = chipH < dp(47.5f) ? dp(3) : dp(4);
        return y + chipH - padB - base.getFontMetrics().descent;
    }

    private void drawChipText(Canvas c, int i, float x, float w, float y, int fg, int rubyFg) {
        float cx = x + (w - partW[i]) / 2;
        float bb = baseBaseline(y);
        float rb = y + chipH - (chipH < dp(47.5f) ? dp(3) : dp(4)) - dp(22) - ruby.getFontMetrics().descent + dp(1);
        int at = st[i];
        for (String[] part : parts[i]) {
            float bw = base.measureText(part[0]), rw = ruby.measureText(part[1]);
            float col = Math.max(bw, rw);
            drawMark(c, part, at, cx, col, bb);
            String kana = part[1].isEmpty() ? part[0] : part[1];
            at += kana.codePointCount(0, kana.length());
            base.setColor(fg);
            ruby.setColor(rubyFg);
            c.drawText(part[0], cx + (col - bw) / 2, bb, base);
            if (!part[1].isEmpty()) c.drawText(part[1], cx + (col - rw) / 2, rb, ruby);
            cx += col;
        }
    }

    private void setRadii(float l, float r) {
        radii[0] = radii[1] = l;  // top-left
        radii[2] = radii[3] = r;  // top-right
        radii[4] = radii[5] = r;  // bottom-right
        radii[6] = radii[7] = l;  // bottom-left
    }

    private void shape(Canvas c, float x, float y, float w, float h, float rl, float rr, int color) {
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(color);
        path.reset();
        rect.set(x, y, x + w, y + h);
        setRadii(Math.min(rl, w / 2), Math.min(rr, w / 2));
        path.addRoundRect(rect, radii, Path.Direction.CW);
        c.drawPath(path, fill);
    }

    private void bar(Canvas c, float cx, float cy, float w, float h, int color) {
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(color);
        rect.set(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2);
        c.drawRoundRect(rect, w / 2, w / 2, fill);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}
