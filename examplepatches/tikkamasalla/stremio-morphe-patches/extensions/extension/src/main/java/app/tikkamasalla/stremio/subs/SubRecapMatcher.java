package app.tikkamasalla.stremio.subs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * OP-26c: Pure-Java subtitle recap detector combining:
 *  (1) Cross-episode distinctive multi-word subtitle quote matching against E-1..E-3 (or S-1 finale for E1),
 *      with strict cliffhanger-continuation and compactness guards (zero story cuts).
 *  (2) Explicit "Previously on..." / "Last time on..." cue framing against known opening start or a >=3 s pause.
 * Always produces button-only proposals ("Skip Recap"); never auto-skips.
 */
public final class SubRecapMatcher {
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern ASS_TAG = Pattern.compile("\\{[^}]+\\}");
    private static final Pattern SPEAKER = Pattern.compile("^[A-Za-z][A-Za-z0-9 .'\\-]{0,18}:\\s*");
    private static final Pattern NON_ALNUM = Pattern.compile("[^\\p{L}\\p{N}]+");

    static final double XEP_SCAN_MAX_SEC = 210.0;
    static final double XEP_CLUSTER_START_MAX_SEC = 60.0;
    static final double XEP_CLUSTER_GAP_MAX_SEC = 25.0;
    static final double XEP_CLUSTER_MIN_SPAN_SEC = 10.0;
    static final int XEP_MIN_DISTINCT_HITS = 3;
    static final double CLIFF_TAIL_SEC = 45.0;
    static final double CLIFF_SPAN_MAX_SEC = 25.0;
    static final double CUE_GAP_MIN_PAUSE_SEC = 3.0;
    static final double CUE_GAP_MAX_LEN_SEC = 95.0;
    static final int CUE_GAP_MIN_SPOKEN = 4;

    private SubRecapMatcher() {}

    public static final class Proposal {
        public final double startSec;
        public final double endSec;
        public final String mode;
        public final int hits;

        Proposal(double startSec, double endSec, String mode, int hits) {
            this.startSec = startSec;
            this.endSec = endSec;
            this.mode = mode;
            this.hits = hits;
        }
    }

    private static final class EpKey {
        final String show;
        final int season;
        final int episode;

        EpKey(String show, int season, int episode) {
            this.show = show;
            this.season = season;
            this.episode = episode;
        }
    }

    private static final class PrevOcc {
        double minTs;
        double maxTs;
        double epMaxEnd;

        PrevOcc(double ts, double epMaxEnd) {
            this.minTs = ts;
            this.maxTs = ts;
            this.epMaxEnd = epMaxEnd;
        }

        void add(double ts, double maxEnd) {
            if (ts < minTs) minTs = ts;
            if (ts > maxTs) maxTs = ts;
            if (maxEnd > epMaxEnd) epMaxEnd = maxEnd;
        }
    }

    private static final class Hit {
        final double start;
        final double end;
        final String norm;
        final double prevMinTs;
        final double prevMaxTs;
        final double prevEpMaxEnd;

        Hit(double start, double end, String norm, double prevMinTs, double prevMaxTs, double prevEpMaxEnd) {
            this.start = start;
            this.end = end;
            this.norm = norm;
            this.prevMinTs = prevMinTs;
            this.prevMaxTs = prevMaxTs;
            this.prevEpMaxEnd = prevEpMaxEnd;
        }
    }

    static String normalizeLine(String cleaned) {
        if (cleaned == null || cleaned.isEmpty()) return null;
        String s = ASS_TAG.matcher(cleaned).replaceAll(" ");
        s = HTML_TAG.matcher(s).replaceAll(" ");
        s = SPEAKER.matcher(s.trim()).replaceFirst("");
        s = NON_ALNUM.matcher(s.toLowerCase(Locale.US)).replaceAll(" ").trim();
        if (s.length() < 16) return null;
        int words = 1;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == ' ') words++;
        }
        return words >= 4 ? s : null;
    }

    private static EpKey parseEpKey(String videoId) {
        if (videoId == null || videoId.isEmpty()) return null;
        int c2 = videoId.lastIndexOf(':');
        if (c2 <= 0 || c2 >= videoId.length() - 1) return null;
        int c1 = videoId.lastIndexOf(':', c2 - 1);
        if (c1 <= 0) return null;
        try {
            int s = Integer.parseInt(videoId.substring(c1 + 1, c2).trim());
            int e = Integer.parseInt(videoId.substring(c2 + 1).trim());
            String show = videoId.substring(0, c1).trim();
            if (show.isEmpty() || s <= 0 || e <= 0) return null;
            return new EpKey(show, s, e);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static boolean isEarlierEpisode(EpKey prev, EpKey cur) {
        if (prev == null || cur == null || !prev.show.equals(cur.show)) return false;
        if (prev.season == cur.season) {
            return prev.episode < cur.episode && cur.episode - prev.episode <= 3;
        }
        return cur.episode == 1 && prev.season == cur.season - 1 && prev.episode >= 1;
    }

    private static List<String> phraseKeys(String norm) {
        List<String> out = new ArrayList<>();
        if (norm == null || norm.isEmpty()) return out;
        out.add("L:" + norm);
        String[] w = norm.split(" ");
        if (w.length >= 5) {
            StringBuilder sb = new StringBuilder(64);
            for (int i = 0; i + 5 <= w.length; i++) {
                sb.setLength(0);
                sb.append("S:").append(w[i]).append(' ').append(w[i + 1]).append(' ')
                        .append(w[i + 2]).append(' ').append(w[i + 3]).append(' ').append(w[i + 4]);
                out.add(sb.toString());
            }
        }
        return out;
    }

    private static int[] sortedIndices(double[] starts) {
        int n = starts.length;
        int[] o = new int[n];
        for (int i = 0; i < n; i++) o[i] = i;
        for (int i = 1; i < n; i++) {
            int k = o[i], j = i - 1;
            while (j >= 0 && starts[o[j]] > starts[k]) {
                o[j + 1] = o[j];
                j--;
            }
            o[j + 1] = k;
        }
        return o;
    }

    private static Proposal matchCrossEpisode(String videoId, SubCues.CueTrack cur,
                                              double introStartSec, Map<String, SubCues.CueTrack> tracks) {
        EpKey curKey = parseEpKey(videoId);
        if (curKey == null || cur == null || !cur.fullDialogue || cur.normLines == null || tracks == null) {
            return null;
        }
        Map<String, PrevOcc> prevIndex = new HashMap<>();
        for (Map.Entry<String, SubCues.CueTrack> en : tracks.entrySet()) {
            String pk = en.getKey();
            SubCues.CueTrack pt = en.getValue();
            if (pt == null || !pt.fullDialogue || pt.normLines == null || Double.isNaN(pt.maxSpokenEnd)) continue;
            EpKey prevKey = parseEpKey(pk);
            if (!isEarlierEpisode(prevKey, curKey)) continue;
            for (int i = 0; i < pt.normLines.length; i++) {
                if (!pt.spoken[i] || pt.normLines[i] == null) continue;
                double ts = pt.starts[i];
                for (String key : phraseKeys(pt.normLines[i])) {
                    PrevOcc occ = prevIndex.get(key);
                    if (occ == null) prevIndex.put(key, new PrevOcc(ts, pt.maxSpokenEnd));
                    else occ.add(ts, pt.maxSpokenEnd);
                }
            }
        }
        if (prevIndex.isEmpty()) return null;

        double scanLimit = (Double.isFinite(introStartSec) && introStartSec > 0.0)
                ? Math.min(XEP_SCAN_MAX_SEC, introStartSec + 0.5)
                : XEP_SCAN_MAX_SEC;
        int[] ord = sortedIndices(cur.starts);
        List<Hit> hits = new ArrayList<>();
        for (int idx : ord) {
            if (!cur.spoken[idx] || cur.normLines[idx] == null) continue;
            double st = cur.starts[idx];
            if (st < 0.0 || st >= scanLimit) continue;
            PrevOcc best = null;
            for (String key : phraseKeys(cur.normLines[idx])) {
                PrevOcc occ = prevIndex.get(key);
                if (occ != null) {
                    if (best == null || occ.minTs < best.minTs) best = occ;
                }
            }
            if (best != null) {
                hits.add(new Hit(st, cur.ends[idx], cur.normLines[idx], best.minTs, best.maxTs, best.epMaxEnd));
            }
        }
        if (hits.size() < XEP_MIN_DISTINCT_HITS) return null;

        // Walk clusters separated by > XEP_CLUSTER_GAP_MAX_SEC
        int i = 0;
        while (i < hits.size()) {
            int j = i + 1;
            double lastEnd = hits.get(i).end;
            while (j < hits.size() && hits.get(j).start - lastEnd <= XEP_CLUSTER_GAP_MAX_SEC) {
                if (hits.get(j).end > lastEnd) lastEnd = hits.get(j).end;
                j++;
            }
            double firstStart = hits.get(i).start;
            if (firstStart <= XEP_CLUSTER_START_MAX_SEC && lastEnd - firstStart >= XEP_CLUSTER_MIN_SPAN_SEC) {
                Set<String> distinct = new HashSet<>();
                double minPrev = Double.POSITIVE_INFINITY;
                double maxPrev = Double.NEGATIVE_INFINITY;
                boolean allFromTail = true;
                for (int k = i; k < j; k++) {
                    Hit h = hits.get(k);
                    distinct.add(h.norm);
                    if (h.prevMinTs < minPrev) minPrev = h.prevMinTs;
                    if (h.prevMaxTs > maxPrev) maxPrev = h.prevMaxTs;
                    if (h.prevMinTs < h.prevEpMaxEnd - CLIFF_TAIL_SEC) {
                        allFromTail = false;
                    }
                }
                boolean cliffhangerOnly = allFromTail && (maxPrev - minPrev) < CLIFF_SPAN_MAX_SEC;
                if (distinct.size() >= XEP_MIN_DISTINCT_HITS && !cliffhangerOnly) {
                    double start = firstStart <= 8.0 ? 0.0 : Math.max(0.0, firstStart - 1.0);
                    double end = lastEnd + 0.5;
                    if (Double.isFinite(introStartSec) && introStartSec > 0.0) {
                        if (introStartSec > lastEnd && introStartSec - lastEnd <= 8.0) {
                            end = introStartSec;
                        } else if (end > introStartSec) {
                            end = introStartSec;
                        }
                    }
                    double len = end - start;
                    if (len >= SubCues.RECAP_MIN_LEN_S && len <= SubCues.RECAP_MAX_LEN_S) {
                        return new Proposal(start, end, "xep", distinct.size());
                    }
                }
            }
            i = j;
        }
        return null;
    }

    private static Proposal matchCuePause(SubCues.CueTrack t) {
        if (t == null || !t.fullDialogue || Double.isNaN(t.recapAt)
                || t.recapAt < 0.0 || t.recapAt > SubCues.RECAP_WINDOW_SEC) {
            return null;
        }
        int[] ord = sortedIndices(t.starts);
        int spokenAfter = 0;
        double prevEnd = Double.NaN;
        for (int idx : ord) {
            if (!t.spoken[idx]) continue;
            double st = t.starts[idx], en = t.ends[idx];
            if (st < t.recapAt - 0.5) continue;
            if (!Double.isNaN(prevEnd)) {
                double gap = st - prevEnd;
                double span = prevEnd - t.recapAt;
                if (gap >= CUE_GAP_MIN_PAUSE_SEC && spokenAfter >= CUE_GAP_MIN_SPOKEN
                        && span >= SubCues.RECAP_MIN_LEN_S && span <= CUE_GAP_MAX_LEN_SEC) {
                    double start = t.recapAt <= 8.0 ? 0.0 : t.recapAt;
                    double end = prevEnd + 0.5;
                    if (end - start >= SubCues.RECAP_MIN_LEN_S && end - start <= SubCues.RECAP_MAX_LEN_S) {
                        return new Proposal(start, end, "cue-gap", 1);
                    }
                }
                if (st - t.recapAt > CUE_GAP_MAX_LEN_SEC + 10.0) break;
            }
            spokenAfter++;
            if (Double.isNaN(prevEnd) || en > prevEnd) prevEnd = en;
        }
        return null;
    }

    static Proposal propose(String videoId, double introStartSec, Map<String, SubCues.CueTrack> tracks) {
        String k = SubCues.normKey(videoId);
        if (k.isEmpty() || tracks == null) return null;
        SubCues.CueTrack t = tracks.get(k);
        if (t == null || !t.fullDialogue) return null;

        boolean hasCue = !Double.isNaN(t.recapAt) && t.recapAt >= 0.0 && t.recapAt <= SubCues.RECAP_WINDOW_SEC;
        Proposal xep = matchCrossEpisode(k, t, introStartSec, tracks);
        if (hasCue && xep != null) {
            double start = Math.min(t.recapAt, xep.startSec);
            if (start <= 8.0) start = 0.0;
            double end = xep.endSec;
            double len = end - start;
            if (len >= SubCues.RECAP_MIN_LEN_S && len <= SubCues.RECAP_MAX_LEN_S) {
                return new Proposal(start, end, "cue+xep", xep.hits);
            }
        }
        if (xep != null) return xep;

        if (hasCue && Double.isFinite(introStartSec) && introStartSec >= SubCues.RECAP_MIN_LEN_S) {
            double[] framed = SubCues.recapProposal(k, introStartSec);
            if (framed != null) {
                double start = framed[0] <= 8.0 ? 0.0 : framed[0];
                double len = framed[1] - start;
                if (len >= SubCues.RECAP_MIN_LEN_S && len <= SubCues.RECAP_MAX_LEN_S) {
                    return new Proposal(start, framed[1], "cue", 1);
                }
            }
        }
        return hasCue ? matchCuePause(t) : null;
    }
}
