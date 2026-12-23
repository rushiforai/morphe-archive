package app.tikkamasalla.stremio.subs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Pure-Java dialogue store for zero-story-cut witnesses. No android imports. Bounded 8-item LRU, log-only. */
public final class SubCues {
    static final int CAP = 8;
    static final double RECAP_WINDOW_SEC = 180.0;
    private static final Pattern ARROW = Pattern.compile("-->");
    private static final Pattern WS = Pattern.compile("\\s+");
    private SubCues() {}
    public static final class Cue {
        public final double startSec; public final double endSec;
        public final boolean spoken; public final boolean recap; public final String text;
        Cue(double s, double e, boolean sp, boolean rc, String t) { startSec = s; endSec = e; spoken = sp; recap = rc; text = t; }
    }
    static final class CueTrack {
        final double[] starts; final double[] ends; final boolean[] spoken; final boolean[] recap;
        final String[] normLines;
        final int spokenCount; final double maxSpokenEnd; final double recapAt; final boolean fullDialogue;
        CueTrack(double[] a, double[] b, boolean[] c, boolean[] d, String[] nl, int n, double m, double r, boolean f) {
            starts = a; ends = b; spoken = c; recap = d; normLines = nl;
            spokenCount = n; maxSpokenEnd = m; recapAt = r; fullDialogue = f;
        }
    }
    private static long trackSeq = 0L;
    private static final LinkedHashMap<String, CueTrack> TRACKS = new LinkedHashMap<String, CueTrack>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, CueTrack> e) { return size() > CAP; }
    };
    private static final LinkedHashMap<String, Double> KNOWN_INTROS = new LinkedHashMap<String, Double>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Double> e) { return size() > CAP; }
    };
    static String normKey(String id) { return id == null ? "" : id; }
    static boolean hasMusicNote(String t) {
        return t != null && (t.indexOf('\u266A') >= 0 || t.indexOf('\u266B') >= 0 || t.indexOf('\u2669') >= 0);
    }
    static boolean hasLetter(String t) {
        if (t == null) return false;
        for (int i = 0; i < t.length(); i++) if (Character.isLetter(t.charAt(i))) return true;
        return false;
    }
    static boolean isRecapText(String t, double s) {
        if (t == null || s < 0.0 || s > RECAP_WINDOW_SEC) return false;
        String l = t.toLowerCase(Locale.US);
        return l.contains("previously on") || l.contains("last time on");
    }
    static double parseStamp(String s) {
        try {
            if (s == null) return Double.NaN;
            String t = s.trim().replace(',', '.');
            int dot = t.lastIndexOf('.'); int ms = 0; String hms = t;
            if (dot >= 0) {
                String f = t.substring(dot + 1).trim(); hms = t.substring(0, dot);
                while (f.length() < 3) f += "0"; if (f.length() > 3) f = f.substring(0, 3);
                ms = Integer.parseInt(f);
            }
            String[] p = hms.split(":");
            long h = 0, m = 0, sec;
            if (p.length == 3) { h = Long.parseLong(p[0].trim()); m = Long.parseLong(p[1].trim()); sec = Long.parseLong(p[2].trim()); }
            else if (p.length == 2) { m = Long.parseLong(p[0].trim()); sec = Long.parseLong(p[1].trim()); }
            else return Double.NaN;
            return h * 3600.0 + m * 60.0 + sec + ms / 1000.0;
        } catch (Throwable ignored) { return Double.NaN; }
    }
    /** Parse SRT/VTT intervals; pure sound (isSoundCue && cleanCueText==null) and music-note lyrics are non-spoken. */
    public static List<Cue> parseTimed(String body) {
        List<Cue> out = new ArrayList<Cue>();
        if (body == null || body.isEmpty()) return out;
        String norm = body.replace("\r\n", "\n").replace('\r', '\n');
        if (!norm.isEmpty() && norm.charAt(0) == '\uFEFF') norm = norm.substring(1);
        String[] blocks = norm.split("\n[ \t\u00A0]*\n");
        for (int b = 0; b < blocks.length; b++) {
            String blk = blocks[b].trim();
            if (blk.isEmpty() || blk.startsWith("WEBVTT") || blk.startsWith("NOTE") || blk.startsWith("STYLE") || blk.startsWith("REGION")) continue;
            String[] lines = blocks[b].split("\n");
            String tl = null; int ti = -1;
            for (int i = 0; i < lines.length; i++) if (lines[i].indexOf("-->") >= 0) { tl = lines[i].trim(); ti = i; break; }
            if (tl == null) continue;
            String[] ar = ARROW.split(tl, -1);
            if (ar.length != 2) continue;
            double st = parseStamp(WS.split(ar[0].trim(), -1)[0]);
            double en = parseStamp(WS.split(ar[1].trim(), -1)[0]);
            if (Double.isNaN(st) || Double.isNaN(en) || !(en > st)) continue;
            StringBuilder tb = new StringBuilder(), spLines = new StringBuilder();
            for (int i = ti + 1; i < lines.length; i++) {
                String ln = lines[i].trim();
                if (ln.isEmpty()) continue;
                if (tb.length() > 0) tb.append('\n');
                tb.append(ln);
                if (!hasMusicNote(ln)) {
                    if (spLines.length() > 0) spLines.append('\n');
                    spLines.append(ln);
                }
            }
            String text = tb.toString().trim();
            if (text.isEmpty()) continue;
            String spSrc = spLines.toString().trim();
            String cleaned = spSrc.isEmpty() ? null : SdhLabels.cleanCueText(spSrc);
            boolean sp = cleaned != null && hasLetter(cleaned);
            out.add(new Cue(st, en, sp, isRecapText(text, st), text));
        }
        return out;
    }
    public static void noteTrack(String videoId, String body, boolean fullDialogue) {
        List<Cue> cues = parseTimed(body);
        int n = cues.size();
        double[] a = new double[n]; double[] b = new double[n];
        boolean[] sp = new boolean[n]; boolean[] rc = new boolean[n];
        String[] nl = new String[n];
        int cnt = 0; double max = Double.NaN; double at = Double.NaN;
        for (int i = 0; i < n; i++) {
            Cue c = cues.get(i);
            a[i] = c.startSec; b[i] = c.endSec; sp[i] = c.spoken; rc[i] = c.recap;
            if (c.spoken) {
                nl[i] = SubRecapMatcher.normalizeLine(c.text);
                cnt++;
                if (Double.isNaN(max) || c.endSec > max) max = c.endSec;
            }
            if (c.recap && Double.isNaN(at)) at = c.startSec;
        }
        CueTrack track = new CueTrack(a, b, sp, rc, nl, cnt, max, at, fullDialogue);
        synchronized (SubCues.class) { TRACKS.put(normKey(videoId), track); trackSeq++; }
    }

    /**
     * OP-26b: same as {@link #noteTrack} for pre-parsed Media3 subtitle events (SRT/VTT/ASS/TTML),
     * used by LateSubs on TV 1.6.12 without re-parsing raw bytes.
     */
    public static void noteTimed(String videoId, long[] startMs, long[] endMs, String[] text, boolean fullDialogue) {
        int n = (startMs != null && endMs != null && text != null)
                ? Math.min(startMs.length, Math.min(endMs.length, text.length)) : 0;
        List<Cue> cues = new ArrayList<Cue>(n);
        for (int i = 0; i < n; i++) {
            double st = startMs[i] / 1000.0;
            double en = endMs[i] / 1000.0;
            String raw = text[i];
            if (!(en > st) || st < 0.0 || raw == null) continue;
            String norm = raw.replace("\r\n", "\n").replace('\r', '\n');
            String[] lines = norm.split("\n");
            StringBuilder tb = new StringBuilder();
            StringBuilder spLines = new StringBuilder();
            for (int k = 0; k < lines.length; k++) {
                String ln = lines[k].trim();
                if (ln.isEmpty()) continue;
                if (tb.length() > 0) tb.append('\n');
                tb.append(ln);
                if (!hasMusicNote(ln)) {
                    if (spLines.length() > 0) spLines.append('\n');
                    spLines.append(ln);
                }
            }
            String joined = tb.toString().trim();
            if (joined.isEmpty()) continue;
            String spSrc = spLines.toString().trim();
            String cleaned = spSrc.isEmpty() ? null : SdhLabels.cleanCueText(spSrc);
            boolean sp = cleaned != null && hasLetter(cleaned);
            cues.add(new Cue(st, en, sp, isRecapText(joined, st), joined));
        }
        int m = cues.size();
        double[] a = new double[m]; double[] b = new double[m];
        boolean[] sp = new boolean[m]; boolean[] rc = new boolean[m];
        String[] nl = new String[m];
        int cnt = 0; double max = Double.NaN; double at = Double.NaN;
        for (int i = 0; i < m; i++) {
            Cue c = cues.get(i);
            a[i] = c.startSec; b[i] = c.endSec; sp[i] = c.spoken; rc[i] = c.recap;
            if (c.spoken) {
                nl[i] = SubRecapMatcher.normalizeLine(c.text);
                cnt++;
                if (Double.isNaN(max) || c.endSec > max) max = c.endSec;
            }
            if (c.recap && Double.isNaN(at)) at = c.startSec;
        }
        CueTrack track = new CueTrack(a, b, sp, rc, nl, cnt, max, at, fullDialogue);
        synchronized (SubCues.class) { TRACKS.put(normKey(videoId), track); trackSeq++; }
    }
    public static synchronized long generation() {
        return trackSeq;
    }

    /** OP-26d: true when timed cues are already stored for this episode (avoids duplicate fetches). */
    public static synchronized boolean hasTimed(String videoId) {
        CueTrack t = TRACKS.get(normKey(videoId));
        return t != null && t.starts != null && t.starts.length > 0;
    }
    public static synchronized void clear(String videoId) {
        String k = normKey(videoId);
        TRACKS.remove(k);
        KNOWN_INTROS.remove(k);
        trackSeq++;
    }
    static synchronized void clearAll() {
        TRACKS.clear();
        KNOWN_INTROS.clear();
        trackSeq++;
    }
    /** True iff fullDialogue, spoken>=25, maxEnd>=end+30, no spoken in [start+1.5,end-1.5], witness in pre/post. */
    public static synchronized boolean zeroDialogueWitness(String videoId, double start, double end) {
        if (Double.isNaN(start) || Double.isNaN(end) || start < 0.0 || !(end > start + 3.0)) return false;
        CueTrack t = TRACKS.get(normKey(videoId));
        if (t == null || !t.fullDialogue || t.spokenCount < 25) return false;
        if (Double.isNaN(t.maxSpokenEnd) || !(t.maxSpokenEnd >= end + 30.0)) return false;
        double qs = start + 1.5, qe = end - 1.5;
        if (qs < qe) for (int i = 0; i < t.starts.length; i++) if (t.spoken[i] && t.starts[i] < qe && t.ends[i] > qs) return false;
        double pl = Math.max(0.0, start - 30.0), ph = start + 1.0, ol = end - 1.0, oh = end + 30.0;
        for (int i = 0; i < t.starts.length; i++) {
            if (!t.spoken[i]) continue;
            if ((t.starts[i] <= ph && t.ends[i] >= pl) || (t.starts[i] <= oh && t.ends[i] >= ol)) return true;
        }
        return false;
    }
    /** Latest spoken end with start in [from,to) and end<=to+2, else NaN. Lyrics ignored (non-spoken). */
    public static synchronized double lastDialogueEndBefore(String videoId, double fromSec, double toSec) {
        CueTrack t = TRACKS.get(normKey(videoId));
        if (t == null) return Double.NaN;
        double best = Double.NaN;
        for (int i = 0; i < t.starts.length; i++) {
            if (!t.spoken[i]) continue;
            double s = t.starts[i], e = t.ends[i];
            if (!(s >= fromSec && s < toSec) || !(e <= toSec + 2.0)) continue;
            if (Double.isNaN(best) || e > best) best = e;
        }
        return best;
    }
    static String fmt1(double v) { return String.format(Locale.US, "%.1f", v); }
    /** Log-only: SubGapShadow vid=.. spoken=.. maxEnd=.. recapAt=.. zeroIntro=.. gaps=[..]. No skip range. */
    public static synchronized String gapShadowLine(String videoId, double introS, double introE) {
        CueTrack t = TRACKS.get(normKey(videoId));
        int n = t == null ? 0 : t.spokenCount;
        String mx = (t == null || Double.isNaN(t.maxSpokenEnd)) ? "none" : fmt1(t.maxSpokenEnd);
        String rc = (t == null || Double.isNaN(t.recapAt)) ? "none" : fmt1(t.recapAt);
        boolean z = zeroDialogueWitness(videoId, introS, introE);
        StringBuilder g = new StringBuilder("[");
        if (t != null && t.spokenCount >= 2) {
            int len = t.starts.length; int[] o = new int[len];
            for (int i = 0; i < len; i++) o[i] = i;
            for (int i = 1; i < len; i++) {
                int k = o[i], j = i - 1;
                while (j >= 0 && t.starts[o[j]] > t.starts[k]) { o[j + 1] = o[j]; j--; }
                o[j + 1] = k;
            }
            double pe = Double.NaN; boolean f = true;
            int shown = 0, extra = 0;
            for (int k = 0; k < len; k++) {
                int i = o[k];
                if (!t.spoken[i]) continue;
                if (!Double.isNaN(pe) && t.starts[i] - pe >= 15.0) {
                    if (shown < 20) {
                        if (!f) g.append(",");
                        g.append(fmt1(pe)).append("-").append(fmt1(t.starts[i])); f = false; shown++;
                    } else extra++;
                }
                if (Double.isNaN(pe) || t.ends[i] > pe) pe = t.ends[i];
            }
            if (extra > 0) g.append(",+").append(extra);
        }
        g.append("]");
        return "SubGapShadow vid=" + normKey(videoId) + " spoken=" + n + " maxEnd=" + mx + " recapAt=" + rc + " zeroIntro=" + (z ? "true" : "false") + " gaps=" + g;
    }

    /** OP-26: shortest/longest button-only recap span framed before an opening (seconds). */
    public static final double RECAP_MIN_LEN_S = 15.0;
    public static final double RECAP_MAX_LEN_S = 180.0;

    /**
     * OP-26: button-only recap proposal framed as Recap -> Opening (never auto-skip).
     * Requires a subtitle track with a "Previously on..." / "Last time on..." cue at recapAt in [0, 180 s],
     * followed by a known opening starting at introStartSec with (introStartSec - recapAt) in [15, 180 s].
     * Returns {startSec, endSec} for a manual Skip Recap button, or null when not framed.
     */
    public static synchronized double[] recapProposal(String videoId, double introStartSec) {
        if (!Double.isFinite(introStartSec) || introStartSec < RECAP_MIN_LEN_S) return null;
        CueTrack t = TRACKS.get(normKey(videoId));
        if (t == null || !t.fullDialogue || Double.isNaN(t.recapAt) || t.recapAt < 0.0 || t.recapAt > RECAP_WINDOW_SEC) return null;
        double start = t.recapAt;
        if (!(introStartSec - start >= RECAP_MIN_LEN_S && introStartSec - start <= RECAP_MAX_LEN_S)) return null;
        double end = introStartSec;
        double lastDlg = lastDialogueEndBefore(videoId, start, introStartSec);
        if (Double.isFinite(lastDlg) && lastDlg > start + RECAP_MIN_LEN_S && lastDlg < end) {
            end = Math.min(introStartSec, lastDlg + 0.5);
        }
        double len = end - start;
        if (!(len >= RECAP_MIN_LEN_S && len <= RECAP_MAX_LEN_S)) return null;
        return new double[]{start, end};
    }

    /** OP-26: log-only shadow line when an opening is known, to measure Recap -> Opening yield on live-action dramas. */
    public static synchronized String recapShadowLine(String videoId, double introStartSec) {
        double[] prop = recapProposal(videoId, introStartSec);
        CueTrack t = TRACKS.get(normKey(videoId));
        String rc = (t == null || Double.isNaN(t.recapAt)) ? "none" : fmt1(t.recapAt);
        String span = prop == null ? "none" : fmt1(prop[0]) + "-" + fmt1(prop[1]);
        return "Op26RecapShadow vid=" + normKey(videoId) + " recapAt=" + rc + " introStart=" + fmt1(introStartSec)
                + " button=" + span;
    }

    /**
     * OP-26: records the opening start for this episode (log-only) and returns an Op26RecapShadow line
     * immediately if a subtitle track is already cached for it; otherwise returns null so SdhPort emits
     * the shadow line once the subtitle finishes downloading.
     */
    public static synchronized String noteIntroStart(String videoId, double introStartSec) {
        String k = normKey(videoId);
        if (k.isEmpty() || !Double.isFinite(introStartSec) || introStartSec <= 0.0) return null;
        KNOWN_INTROS.put(k, introStartSec);
        return TRACKS.containsKey(k) ? recapShadowLine(k, introStartSec) : null;
    }

    /** OP-26: returns Op26RecapShadow if both a subtitle track and an opening start are known for videoId, else null. */
    public static synchronized String recapShadowLineIfIntroKnown(String videoId) {
        String k = normKey(videoId);
        if (k.isEmpty() || !TRACKS.containsKey(k)) return null;
        Double introStart = KNOWN_INTROS.get(k);
        return introStart == null ? null : recapShadowLine(k, introStart.doubleValue());
    }

    /** OP-26c: button-only recap proposal fusing cross-episode quote matching and explicit recap cues. */
    public static synchronized SubRecapMatcher.Proposal proposeRecap(String videoId, double introStartSec) {
        return SubRecapMatcher.propose(videoId, introStartSec, TRACKS);
    }
}
