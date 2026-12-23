package app.tikkamasalla.stremio.liveear;

import app.tikkamasalla.stremio.oneahead.Correlator;
import app.tikkamasalla.stremio.oneahead.OneAheadPlanner;
import app.tikkamasalla.stremio.oneahead.Track;

/**
 * Live match: slide the heard audio against a season template and report the intro
 * as early as possible. The decision to skip on it lies with the merge (oneahead.ListenerSource), not here.
 *
 * <p>The query is the last {@link Config#querySec} seconds of heard audio, slid across the
 * whole template (not only its start), so a truncated OP or cold-open lead-in locks at its
 * internal offset and the reported range is shifted back by that offset. The strict
 * bit-error/density gates come from the detector's strict tier, tightened until the offline
 * false-positive count is 0 (see the step-2 REPORT for the numbers). Slope is 1 by
 * construction: every candidate is scored at one fixed lag. When unsure, say nothing
 * (return null).
 */
public final class LiveEarMatcher {
    private LiveEarMatcher() {
    }

    /** Match tuning; defaults are the starting point, the REPORT records the final values. */
    public static final class Config {
        /** Whole-span NCC over the query window. */
        public double nccMin = 0.80;
        /** Share of 0.1 s windows at NCC >= 0.6. */
        public double densMin = 0.65;
        /** 75th-percentile window NCC. */
        public double q75Min = 0.70;
        /** Query length: the last seconds of heard audio. */
        public double querySec = 8.0;
        /**
         * Sequential evidence (ledger row 54): when true, a lock also needs the previous
         * check's lock with the template offset advanced by about the check interval.
         * Measured in the offline harness; kept only if it measurably helps.
         */
        public boolean needConfirm = false;
    }

    /** A reported intro: file-clock range, confidence, and when the decision was available. */
    public static final class Decision {
        /** Reported intro start (file clock seconds). */
        public double start;
        /** Reported intro end (file clock seconds). */
        public double end;
        /** 0.55..0.99 from the NCC margin above the gate. */
        public double conf;
        /** Heard-audio end (file clock) at the deciding check. */
        public double heardEnd;
        /** Playhead at the deciding check (heardEnd - look-ahead depth). */
        public double playhead;
        /** start - playhead; positive means the skip could fire before the viewer hears the intro. */
        public double lead;
        /** Template offset the query locked at (internal offset for truncated OPs). */
        public double templateOff;
        public double ncc, dens, q75;
        /** True when the suffix verified and the reported end includes it. */
        public boolean suffixExtended;
        /** Lead-in seconds actually applied (0 when the build estimate failed verification). */
        public double leadInApplied;
    }

    /**
     * A template prepared for repeated live checks: the core's block spectra are computed
     * once (about 10 ms per 16 s block) and reused by every check, so a check costs one
     * 8 s query spectrum plus a small lag search (about 15 ms total on PC).
     */
    public static final class Prepared {
        public final LiveEarTemplate.Template template;
        public final Correlator.Spec coreSpec;
        public final Correlator.Spec preSpec;
        public final Correlator.Spec postSpec;
        public double bestScore;
        public double bestAt = -1.0;

        Prepared(LiveEarTemplate.Template template, Correlator.Spec coreSpec) {
            this(template, coreSpec, null, null);
        }

        Prepared(LiveEarTemplate.Template template, Correlator.Spec coreSpec,
                 Correlator.Spec preSpec, Correlator.Spec postSpec) {
            this.template = template;
            this.coreSpec = coreSpec;
            this.preSpec = preSpec;
            this.postSpec = postSpec;
        }
    }

    /** Prepare a template for live checks. The same Correlator may be reused. Never throws. */
    public static Prepared prepare(LiveEarTemplate.Template t) {
        return prepare(t, new Correlator());
    }

    public static Prepared prepare(LiveEarTemplate.Template t, Correlator corr) {
        if (t == null) return null;
        try {
            Correlator.Spec core = corr.spec(t.core, null);
            Correlator.Spec pre = null, post = null;
            try {
                if (t.hasPre()) pre = corr.spec(t.pre, null);
            } catch (RuntimeException bad) {
                pre = null;
            }
            try {
                if (t.hasPost()) post = corr.spec(t.post, null);
            } catch (RuntimeException bad) {
                post = null;
            }
            return new Prepared(t, core, pre, post);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Match heard audio (Track at file clock, only [0, heardEnd) valid) against a prepared
     * template. The last {@link Config#querySec} seconds of heard audio are correlated
     * against the whole template (sample-exact lag search, so truncated OPs lock at their
     * internal offset); the best lag is verified under the strict gates. Returns null when
     * abstaining. Never throws. Core-only (no edge extension): existing callers keep
     * their exact behavior.
     */
    public static Decision match(Prepared p, Track heard, double heardEnd,
                                 double duration, double playhead, Config c) {
        try {
            return matchInner(p, heard, heardEnd, duration, playhead, c == null ? new Config() : c, false);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Match with stage-2 edge extension (step-3 step 3): after the core lock, grow into
     * the template's pre/post when this episode's heard audio confirms each side.
     * Used by the bench harness and the app's live poll; the plain {@link #match} stays
     * core-only. Never throws.
     */
    public static Decision matchExtended(Prepared p, Track heard, double heardEnd,
                                         double duration, double playhead, Config c) {
        try {
            return matchInner(p, heard, heardEnd, duration, playhead, c == null ? new Config() : c, true);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    private static Decision matchInner(Prepared p, Track heard, double heardEnd,
                                       double duration, double playhead, Config c, boolean extend) {
        if (p == null || p.template == null || p.coreSpec == null) return null;
        Track core = p.template.core;
        double coreLen = core.n / (double) Track.SR;
        boolean credits = LiveEarTemplate.TYPE_CREDITS.equals(p.template.type);
        double minLen = credits ? LiveEarTemplate.CRED_MIN : LiveEarTemplate.INTRO_MIN;
        double maxLen = credits ? LiveEarTemplate.CRED_MAX : LiveEarTemplate.INTRO_MAX;
        if (coreLen < minLen || coreLen > maxLen) return null;
        if (heard == null || heardEnd < c.querySec + 1.0) return null;
        if (duration <= 0) return null;
        double q0 = heardEnd - c.querySec; // query covers heard [q0, heardEnd), file clock
        if (q0 < heard.offset) return null;
        // Slice once so the stats never see unheard (zero) audio past heardEnd.
        Track h = heard.slice(0, heardEnd - heard.offset);
        Track q = h.slice(q0 - h.offset, heardEnd - h.offset);
        if (q.n < 4 * Track.SR) return null;
        Correlator corr = new Correlator();
        Correlator.Spec sq;
        try {
            sq = corr.spec(q, null);
        } catch (RuntimeException bad) {
            return null;
        }
        int minOverlap = Math.max(4 * Track.SR, Math.min(core.n - 4 * Track.SR, 6 * Track.SR));
        if (minOverlap < 4 * Track.SR || core.n - minOverlap < 100) return null;
        Correlator.Lag[] lags;
        try {
            lags = corr.topLags(sq, p.coreSpec, 5, minOverlap);
        } catch (RuntimeException bad) {
            return null;
        }
        double bestToff = -1, bestNcc = -2, bestDens = 0, bestQ75 = 0;
        for (Correlator.Lag lag : lags) {
            // Query array m matches core array m-k: query start (array 0) sits at
            // core array -k, i.e. template offset toff = -k/SR (core offset cancels: both
            // are array-relative here because stats() takes array-relative spans).
            double toff = -lag.lag / (double) Track.SR;
            // The query may overhang the core ends (short cores); the verify clamps to the
            // overlap, which must hold at least ~6 s of the query.
            double overlap = Math.min(toff + c.querySec, coreLen) - Math.max(toff, 0);
            if (overlap < 5.9) continue;
            double c0 = Math.max(0, toff), c1 = Math.min(coreLen, toff + c.querySec);
            if (c1 - c0 < 6.0) continue;
            // Lag between the full heard prefix and the core at this lock: heard array
            // position of query start is (q0 - h.offset)*SR; core array position is toff*SR.
            int k = (int) Math.round((toff - (q0 - h.offset)) * Track.SR);
            double[] ws;
            try {
                ws = Correlator.stats(core, h, k, c0, c1, 0.6);
            } catch (RuntimeException bad) {
                continue;
            }
            if (ws[0] > p.bestScore || p.bestAt < 0) {
                p.bestScore = ws[0];
                p.bestAt = heardEnd;
            }
            if (ws[0] >= c.nccMin && ws[1] >= c.densMin && ws[2] >= c.q75Min) {
                if (ws[0] > bestNcc) {
                    bestNcc = ws[0];
                    bestDens = ws[1];
                    bestQ75 = ws[2];
                    bestToff = toff;
                }
            }
        }
        if (bestToff < 0) return null;
        double corePos = q0 - bestToff; // where the core lock sits in heard file-clock
        // No lead-in transfer: the build-episode cold-open length does not transfer to
        // this episode, and an early start cuts story. The reported start is the core lock
        // (late but safe when the core sits mid-intro); the build-time leadIn estimate is
        // kept on the template for analysis only.
        double s = corePos;
        double e = s + coreLen;
        // Stage-2 edge extension (step-3 step 3): grow into the template-time pre/post
        // tracks only when THIS episode's heard audio confirms it (similarity under the
        // same gates plus a silence trough at the new edge and no speech onset), and
        // never past what was actually heard. Core-only callers skip this (opt-in).
        double[] ext = extend ? verifyExtension(p, h, heardEnd, s, e, c) : new double[]{s, e};
        s = ext[0];
        e = ext[1];
        // Suffix verification (ledger row 41): extend across the suffix only when the
        // heard audio past the core end matches it under the same strict gates.
        boolean suffixOk = false;
        Track suffix = p.template.suffix;
        if (suffix != null && suffix.n > 0) {
            double suffixLen = suffix.n / (double) Track.SR;
            if (e + suffixLen <= heardEnd + 1.0) {
                int ks = (int) Math.round((h.offset - e) * Track.SR);
                double[] ws = Correlator.stats(suffix, h, ks, 0, suffixLen, 0.6);
                if (ws[0] >= c.nccMin && ws[1] >= c.densMin && ws[2] >= c.q75Min) {
                    e += suffixLen;
                    suffixOk = true;
                }
            }
        }
        // Abstain: only inside the plausible position window (ledger row 42).
        if (credits) {
            double posMin = Math.max(0.5 * duration, duration - OneAheadPlanner.tailSec(duration));
            if (s < posMin || s >= duration) return null;
            if (e > duration && e <= duration + 10.0) e = duration;
            if (e - s < minLen) return null;
        } else {
            double posMax = Math.min(600.0, 0.25 * duration);
            if (s < 0 || s > posMax) return null;
        }
        if (e > duration + 1.0) return null;
        Decision d = new Decision();
        d.start = s;
        d.end = e;
        d.heardEnd = heardEnd;
        d.playhead = playhead;
        d.lead = s - playhead;
        d.templateOff = bestToff;
        d.ncc = bestNcc;
        d.dens = bestDens;
        d.q75 = bestQ75;
        d.suffixExtended = suffixOk;
        d.leadInApplied = 0;
        double margin = (bestNcc - c.nccMin) / Math.max(1e-9, 1.0 - c.nccMin);
        d.conf = Math.max(0.55, Math.min(0.99, 0.55 + 0.45 * margin));
        return d;
    }

    /** Verify heard tail covers and matches [start, end) across the whole credits core and its final query window. */
    static boolean verifyCore(Track core, Track heard, double start, double end, Config c) {
        try {
            if (core == null || heard == null || !(end > start) || heard.offset > start + 1.0) return false;
            Config cfg = c == null ? new Config() : c;
            double want = Math.min(core.n / (double) Track.SR, end - start), avail = heard.offset + heard.n / (double) Track.SR - start;
            if (want < LiveEarTemplate.CRED_MIN || avail < want - 1.5) return false;
            double len = Math.min(want, avail);
            int k = (int) Math.round((heard.offset - start) * Track.SR);
            double[] ws = Correlator.stats(core, heard, k, 0, len, 0.6);
            if (!(ws[0] >= cfg.nccMin && ws[1] >= cfg.densMin && ws[2] >= cfg.q75Min)) return false;
            double[] hw = Correlator.stats(core, heard, k, 0, Math.min(len, cfg.querySec), 0.6); // SP-334 (real-audio review): the head window too
            if (!(hw[0] >= cfg.nccMin && hw[1] >= cfg.densMin && hw[2] >= cfg.q75Min)) return false;
            if (len <= cfg.querySec + 1.0) return true;
            double[] tw = Correlator.stats(core, heard, k, len - cfg.querySec, len, 0.6);
            if (!(tw[0] >= cfg.nccMin && tw[1] >= cfg.densMin && tw[2] >= cfg.q75Min)) return false;
            double[] fw = Correlator.stats(core, heard, k, len - 3.0, len, 0.6); // ... and the final 3 s
            return fw[0] >= cfg.nccMin && fw[1] >= cfg.densMin && fw[2] >= cfg.q75Min;
        } catch (RuntimeException bad) { return false; }
    }

    /**
     * Stage-2 edge verification against heard audio (step-3 step 3). Grows [s, e] into
     * the template's pre/post only when this episode's heard track confirms each side
     * (same-gate similarity, silence trough at the new edge — or file start for the
     * start — and no speech onset), and never past heardEnd. A failed side keeps the
     * safe core edge. Never throws.
     */
    static double[] verifyExtension(Prepared p, Track h, double heardEnd, double s, double e, Config c) {
        double ns = verifyPreStart(p, h, s, e, c);
        double ne = verifyPostEnd(p, h, heardEnd, s, e, c);
        return new double[]{ns, ne};
    }

    /** Start-side verification (pre is before the core, so heard at lock time covers it). */
    static double verifyPreStart(Prepared p, Track h, double s, double e, Config c) {
        try {
            LiveEarTemplate.Template t = p.template;
            if (!t.hasPre()) return s;
            double preSec = t.preSec();
            if (preSec < 3.0) return s;
            double cand = s - preSec;
            if (cand < 0 || cand < h.offset - 1e-9) return s;
            int k = (int) Math.round((h.offset - cand) * Track.SR);
            double[] ws = null;
            try {
                ws = Correlator.stats(t.pre, h, k, 0, preSec, 0.6);
            } catch (RuntimeException bad) {
                return s;
            }
            boolean sim = ws != null && ws[0] >= c.nccMin && ws[1] >= c.densMin && ws[2] >= c.q75Min;
            boolean edge = cand <= 1.5 || LiveEarTemplate.troughOrStart(h, cand, e, true);
            boolean calm = LiveEarTemplate.pauseFraction(h, cand, s) <= 0.40;
            if (sim && edge && calm) return cand <= 1.5 ? 0.0 : cand;
            return s;
        } catch (RuntimeException bad) {
            return s;
        }
    }

    /** End-side verification (call again as heard grows; never extends past heardEnd). */
    public static double verifyPostEnd(Prepared p, Track h, double heardEnd, double s, double e, Config c) {
        try {
            LiveEarTemplate.Template t = p.template;
            if (!t.hasPost()) return e;
            double postSec = t.postSec();
            if (postSec < 3.0) return e;
            double cand = e + postSec;
            // Never extend past what was actually heard.
            if (cand > heardEnd + 1e-9) return e;
            int k = (int) Math.round((h.offset - e) * Track.SR);
            double[] ws = null;
            try {
                ws = Correlator.stats(t.post, h, k, 0, postSec, 0.6);
            } catch (RuntimeException bad) {
                return e;
            }
            boolean sim = ws != null && ws[0] >= c.nccMin && ws[1] >= c.densMin && ws[2] >= c.q75Min;
            boolean edge = LiveEarTemplate.troughOrStart(h, s, cand, false);
            boolean calm = LiveEarTemplate.pauseFraction(h, e, cand) <= 0.40;
            if (sim && edge && calm) return cand;
            return e;
        } catch (RuntimeException bad) {
            return e;
        }
    }

    /**
     * Sequential evidence across offsets (ledger row 54): the current lock confirms the
     * previous check's lock when the range agrees within 1 s and the template offset
     * advanced by about the heard advance. Pure function for the harness; the app keeps
     * the previous check's decision.
     */
    public static boolean confirmedBy(Decision prev, Decision curr, double heardAdvance) {
        if (prev == null || curr == null) return false;
        if (Math.abs(curr.start - prev.start) > 1.0) return false;
        double offAdvance = curr.templateOff - prev.templateOff;
        return offAdvance >= heardAdvance - 1.0 && offAdvance <= heardAdvance + 1.0;
    }
}
