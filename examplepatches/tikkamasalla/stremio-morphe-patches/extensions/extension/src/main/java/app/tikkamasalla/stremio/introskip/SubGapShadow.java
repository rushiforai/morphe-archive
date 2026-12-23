package app.tikkamasalla.stremio.introskip;

import android.util.Log;

import java.util.Locale;

// Shadow measurer for subtitle dialogue gaps. Log-only: no skip, button,
// timing or setting change. Holder keeps current episode line times (ms).
public final class SubGapShadow {
    private static final String TAG = "IntroSkip";
    static final long MIN_GAP_MS = 40000L;
    static final long HEAD_WINDOW_MS = 600000L;
    static final int MAX_HEAD = 3;
    private static final Object LOCK = new Object();
    private static long[] sStart = new long[0];
    private static long[] sEnd = new long[0];
    private static String[] sText = new String[0];
    private static boolean sHas = false;
    private static String sVideo = "";
    private static final int MAX_DEDUP = 16;
    private static final String[] sSeenType = new String[MAX_DEDUP];
    private static final long[] sSeenA = new long[MAX_DEDUP];
    private static final long[] sSeenB = new long[MAX_DEDUP];
    private static int sSeenCount = 0;
    private static int sSeenPos = 0;

    private SubGapShadow() {
    }

    public static boolean isDialogue(String text) {
        if (text == null) return false;
        String t = text.trim();
        if (t.isEmpty()) return false;
        if (t.indexOf("\u266A") >= 0 || t.indexOf("\u266B") >= 0) return false;
        String noTags;
        try {
            noTags = t.replaceAll("<[^>]*>", "").trim();
        } catch (Throwable ignored) {
            noTags = t;
        }
        if (noTags.isEmpty()) return false;
        String stripped;
        try {
            stripped = noTags.replaceAll("\\[[^\\]]*\\]", "").replaceAll("\\([^\\)]*\\)", "").trim();
        } catch (Throwable ignored) {
            stripped = noTags;
        }
        if (stripped.isEmpty()) return false;
        for (int i = 0; i < stripped.length(); i++) {
            char c = stripped.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9') || c > 127) return true;
        }
        return false;
    }

    public static long[][] largestGaps(long[] startMs, long[] endMs,
            long fromMs, long toMs, long minGapMs) {
        return largestGaps(startMs, endMs, null, fromMs, toMs, minGapMs, false);
    }

    public static long[][] largestGaps(long[] startMs, long[] endMs, String[] text,
            long fromMs, long toMs, long minGapMs, boolean ignoreNonDialogue) {
        if (toMs <= fromMs) return new long[0][];
        if (minGapMs < 0) minGapMs = 0;
        int n = 0;
        if (startMs != null && endMs != null) {
            n = Math.min(startMs.length, endMs.length);
            if (text != null) n = Math.min(n, text.length);
        }
        long[] cs = new long[n];
        long[] ce = new long[n];
        int m = 0;
        for (int i = 0; i < n; i++) {
            if (ignoreNonDialogue && text != null && !isDialogue(text[i])) continue;
            long s = Math.max(startMs[i], fromMs);
            long e = Math.min(endMs[i], toMs);
            if (e <= s) continue;
            if (s < fromMs) s = fromMs;
            if (e > toMs) e = toMs;
            if (e <= s) continue;
            cs[m] = s;
            ce[m] = e;
            m++;
        }
        for (int i = 1; i < m; i++) {
            long ks = cs[i];
            long ke = ce[i];
            int j = i - 1;
            while (j >= 0 && cs[j] > ks) {
                cs[j + 1] = cs[j];
                ce[j + 1] = ce[j];
                j--;
            }
            cs[j + 1] = ks;
            ce[j + 1] = ke;
        }
        long[] ms = new long[m];
        long[] me = new long[m];
        int k = 0;
        for (int i = 0; i < m; i++) {
            if (k == 0 || cs[i] > me[k - 1]) {
                ms[k] = cs[i];
                me[k] = ce[i];
                k++;
            } else if (ce[i] > me[k - 1]) {
                me[k - 1] = ce[i];
            }
        }
        long[] gs = new long[k + 1];
        long[] ge = new long[k + 1];
        int g = 0;
        long cursor = fromMs;
        for (int i = 0; i < k; i++) {
            if (ms[i] > cursor && ms[i] - cursor >= minGapMs) {
                gs[g] = cursor;
                ge[g] = ms[i];
                g++;
            }
            if (me[i] > cursor) cursor = me[i];
        }
        if (toMs > cursor && toMs - cursor >= minGapMs) {
            gs[g] = cursor;
            ge[g] = toMs;
            g++;
        }
        for (int i = 1; i < g; i++) {
            long ks = gs[i];
            long ke = ge[i];
            long kd = ke - ks;
            int j = i - 1;
            while (j >= 0 && (ge[j] - gs[j] < kd
                    || ((ge[j] - gs[j] == kd) && gs[j] > ks))) {
                gs[j + 1] = gs[j];
                ge[j + 1] = ge[j];
                j--;
            }
            gs[j + 1] = ks;
            ge[j + 1] = ke;
        }
        long[][] out = new long[g][];
        for (int i = 0; i < g; i++) out[i] = new long[]{gs[i], ge[i]};
        return out;
    }

    public static int dialogueLinesInside(long[] startMs, long[] endMs,
            String[] text, long aMs, long bMs) {
        if (startMs == null || endMs == null || text == null) return 0;
        if (bMs <= aMs) return 0;
        int n = Math.min(startMs.length, Math.min(endMs.length, text.length));
        int c = 0;
        for (int i = 0; i < n; i++) {
            if (startMs[i] < bMs && endMs[i] > aMs && isDialogue(text[i])) c++;
        }
        return c;
    }

    static String fmt1(double sec) {
        return String.format(Locale.US, "%.1f", sec);
    }

    public static String formatCand(int lines, int dialogue, long[][] head, double lastDialogueSec) {
        StringBuilder sb = new StringBuilder("subgap cand lines=");
        sb.append(lines).append(" dialogue=").append(dialogue).append(" head=[");
        if (head != null) {
            for (int i = 0; i < head.length; i++) {
                if (i > 0) sb.append(",");
                sb.append(fmt1(head[i][0] / 1000.0)).append("-").append(fmt1(head[i][1] / 1000.0));
            }
        }
        sb.append("] lastDialogue=").append(fmt1(lastDialogueSec)).append(" src=late");
        return sb.toString();
    }

    public static String formatCheck(String type, double aSec, double bSec, int inside, boolean known) {
        String t = type == null ? "" : type;
        return "subgap check type=" + t + " span=" + fmt1(aSec) + "-" + fmt1(bSec)
                + " dialogueInside=" + inside + " known=" + (known ? "true" : "false");
    }

    static long[][] headGaps(long[] s, long[] e, String[] t) {
        if (s == null || e == null || t == null) return new long[0][];
        int n = Math.min(s.length, Math.min(e.length, t.length));
        long toMs = 0L;
        for (int i = 0; i < n; i++) {
            if (e[i] > toMs) toMs = e[i];
        }
        if (toMs <= 0L) return new long[0][];
        long[][] all = largestGaps(s, e, t, 0L, toMs, MIN_GAP_MS, true);
        int c = 0;
        for (int i = 0; i < all.length && c < MAX_HEAD; i++) {
            if (all[i][0] < HEAD_WINDOW_MS) c++;
        }
        long[][] out = new long[c][];
        int k = 0;
        for (int i = 0; i < all.length && k < c; i++) {
            if (all[i][0] < HEAD_WINDOW_MS) out[k++] = all[i];
        }
        return out;
    }

    static double lastDialogueSec(long[] s, long[] e, String[] t) {
        if (s == null || e == null || t == null) return 0.0;
        int n = Math.min(s.length, Math.min(e.length, t.length));
        long last = -1L;
        for (int i = 0; i < n; i++) {
            if (isDialogue(t[i]) && e[i] > last) last = e[i];
        }
        if (last < 0L) return 0.0;
        return last / 1000.0;
    }

    static int countDialogue(String[] t) {
        if (t == null) return 0;
        int c = 0;
        for (int i = 0; i < t.length; i++) {
            if (isDialogue(t[i])) c++;
        }
        return c;
    }

    public static final class Lines {
        public final long[] startMs;
        public final long[] endMs;
        public final String[] text;
        public Lines(long[] s, long[] e, String[] t) {
            startMs = s;
            endMs = e;
            text = t;
        }
    }

    public static Lines linesFromEvents(long[] timesUs, String[] textPerEvent) {
        if (timesUs == null || textPerEvent == null) {
            return new Lines(new long[0], new long[0], new String[0]);
        }
        int n = Math.min(timesUs.length, textPerEvent.length);
        long[] ts = new long[n];
        long[] te = new long[n];
        String[] tt = new String[n];
        int m = 0;
        for (int i = 0; i < n; i++) {
            String txt = textPerEvent[i];
            if (txt == null || txt.length() == 0) continue;
            long s = timesUs[i] / 1000L;
            long e;
            if (i + 1 < timesUs.length) {
                e = timesUs[i + 1] / 1000L;
            } else {
                e = s + 2000L;
            }
            ts[m] = s;
            te[m] = e;
            tt[m] = txt;
            m++;
        }
        long[] os = java.util.Arrays.copyOf(ts, m);
        long[] oe = java.util.Arrays.copyOf(te, m);
        String[] ot = java.util.Arrays.copyOf(tt, m);
        return new Lines(os, oe, ot);
    }

    static String normKey(String k) {
        return k == null ? "" : k;
    }

    public static void noteLines(long[] startMs, long[] endMs, String[] text) {
        noteLines("", startMs, endMs, text);
    }

    public static void noteLines(String videoKey, long[] startMs, long[] endMs, String[] text) {
        long[] cs = startMs == null ? new long[0] : startMs.clone();
        long[] ce = endMs == null ? new long[0] : endMs.clone();
        String[] ct = text == null ? new String[0] : text.clone();
        String vk = normKey(videoKey);
        synchronized (LOCK) {
            sStart = cs;
            sEnd = ce;
            sText = ct;
            sHas = true;
            sVideo = vk;
            sSeenCount = 0;
            sSeenPos = 0;
        }
        try {
            Log.i(TAG, formatCand(cs.length, countDialogue(ct), headGaps(cs, ce, ct),
                    lastDialogueSec(cs, ce, ct)));
        } catch (Throwable ignored) {
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            sStart = new long[0];
            sEnd = new long[0];
            sText = new String[0];
            sHas = false;
            sVideo = "";
            sSeenCount = 0;
            sSeenPos = 0;
        }
    }

    public static void clearForVideo(String newVideoKey) {
        String nk = normKey(newVideoKey);
        synchronized (LOCK) {
            if (sHas && nk.length() > 0 && sVideo.equals(nk)) {
                return;
            }
            sStart = new long[0];
            sEnd = new long[0];
            sText = new String[0];
            sHas = false;
            sVideo = nk;
            sSeenCount = 0;
            sSeenPos = 0;
        }
    }

    static boolean shouldLogCheck(String type, double aSec, double bSec) {
        String t = type == null ? "" : type;
        long a10 = Math.round(aSec * 10.0);
        long b10 = Math.round(bSec * 10.0);
        synchronized (LOCK) {
            for (int i = 0; i < sSeenCount; i++) {
                if (sSeenA[i] == a10 && sSeenB[i] == b10 && sSeenType[i].equals(t)) {
                    return false;
                }
            }
            if (sSeenCount < MAX_DEDUP) {
                sSeenType[sSeenCount] = t;
                sSeenA[sSeenCount] = a10;
                sSeenB[sSeenCount] = b10;
                sSeenCount++;
            } else {
                sSeenType[sSeenPos] = t;
                sSeenA[sSeenPos] = a10;
                sSeenB[sSeenPos] = b10;
                sSeenPos = (sSeenPos + 1) % MAX_DEDUP;
            }
            return true;
        }
    }

    public static String checkFor(String type, double aSec, double bSec) {
        long[] cs;
        long[] ce;
        String[] ct;
        boolean has;
        synchronized (LOCK) {
            cs = sStart;
            ce = sEnd;
            ct = sText;
            has = sHas && cs.length > 0;
        }
        long aMs = (long) (aSec * 1000.0);
        long bMs = (long) (bSec * 1000.0);
        int inside = has ? dialogueLinesInside(cs, ce, ct, aMs, bMs) : 0;
        return formatCheck(type, aSec, bSec, inside, has);
    }

    public static void logCheck(String type, double aSec, double bSec) {
        if (!shouldLogCheck(type, aSec, bSec)) return;
        Log.i(TAG, checkFor(type, aSec, bSec));
    }
}
