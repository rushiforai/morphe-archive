package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the intro and the credits of a target episode from audio shared with other episodes of the season. At least two
 * references must agree; an edge is the innermost edge of the references that saw it, always read on the target's own clock.
 * Anything uncertain gives no segment.
 *
 * The caller decides what is safe to compare: the same audio language on both sides, the file identity for duplicate rejection,
 * which episode is a finale, and a window's start time from the stream's own timestamps. A window with a timestamp gap or a short
 * decode must not reach this class. One instance at a time on one thread: it owns FFT work buffers.
 */
public final class Detector {

    public static final class Config {
        public double nccMin = 0.88, densityMin = 0.85, refLoose = 3.0;
        public int minRefs = 2, topLags = 5;
        /** Unanchored H0 false alarms never reach 4 s (18 cross-show pairs, max peak 0.027);
         * the floor sits above the distributor/studio-card class (shared idents run to ~10 s:
         * the ST 8.1 s logo would otherwise report as intro) and below the shortest true
         * bumpers (11.4 s Lost, 10.1 s hospital: thin but measured on both sides). */
        public double introMin = 10, introMax = 240, creditsMin = 20, creditsMax = 700;
        /** Intros shorter than this (the released floor) must carry an audio-event edge: a silence
         * trough at either edge or a centre stop. The 10 s floor rests on H0 (unstructured audio never
         * reaches 4 s); it says nothing about structured echoes, i.e. a score cue the show reuses in
         * story, which is shared, short and has no boundary of its own (Loki e04 238-251: 12.6 s, two
         * references, no trough at either edge, cut 12.6 s of story; also the R3 D2 decoy). Mirrors
         * anchorMin for credits, where the file-end anchor plays the same role. 0 disables. */
        public double introAnchorBelow = 15;
        /** Short intro groups (under introAnchorBelow) must also be shared by the earliest earlier episode among the references. */
        public boolean shortNeedsPremiere = true;
        /** SP-325: ...except when the group opens the file (starts within sameSpotStart s) and two or more later
         * episodes match it at the same spot (lag within sameSpotLag s): The Mentalist S1E04 12-18, the 12 s title
         * card at 2.6 s in E04, E05 and E06, refused because the pilot's title comes after a long cold open. */
        public boolean shortSameSpot = true;
        public double sameSpotStart = 5.0, sameSpotLag = 3.0;
        /** A short intro group never outranks a full-length one. */
        public boolean shortYields = true;
        /** A best group that fails a finishing rule hands over to the next accepted group. */
        public boolean fallback = true;
        /** Credits also group from the stretches at equal distance from both files' ends. */
        public boolean eofPool = true;
        /** Second tier when the strict gates find nothing: see loose(). */
        public boolean looseTier = true;
        /** A composite whose dissenters lie inside a unanimous subset of three or more reports that subset. */
        public boolean dropInner = true;
        /** File-end-anchored credits keep the anchored floor (anchorMin) after the clamp, as at the gate and after trimming. */
        public boolean anchoredFloor = true;
        /** Credits shorter than creditsMin need three references or a silence edge. */
        public boolean shortCreditsNeed3 = true;
        /** Waveform-tier intro candidates shorter than this need a start-side silence
         * trough (or a file-start anchor with a trough): the Wednesday 10.2 s title
         * sting (end edge only) is cut while Lost 10.2-11.0 s bumpers (start edge)
         * and file-start cards stay. Tuned on the data: kill-side max 10.23 s,
         * keep-side min 13.12 s (breakingbad 13.2 s+ exempt). */
        public double shortIntroMax = 12.0;
        /** SP-208: the short-intro rule above judges the length AFTER the edge snap. Breaking Bad S4E2 on the TV
         * (12-11): three neighbours matched the 17 s title card for 17.8, 20.6 and 15.3 s; their common part is
         * 14.8 s (one of them shares it 3 s later), the snap to a quiet spot near the end left 11.8 s, and the rule
         * for stings refused it. A sting is short in EVERY neighbour (Wednesday: 10.2 s). So a group that was not
         * short before the snap, with three supporters of which most share {@link #introAnchorBelow} seconds or
         * more with both edges observed, is not a sting: it is kept without a start edge. The range reported is
         * still the snapped one. False = the rule as before (for measurements). */
        public boolean shortBySupporters = true;
        /** Hash-tier candidates shorter than this need both strict silence troughs
         * or at least four agreeing references: landmark spans undercover, so a
         * 10 s hash match with no edges needs wide corroboration (Lost e06 has 4,
         * the Wednesday sting 3). */
        public double hashShortMax = 25.0;
        /** Anchored credits failing the floor may drop inner dissenters like intro composites. */
        public boolean dropInnerCredits = true;
        /** Same-lag stretches of one reference closer than this join (seconds); 0 disables. */
        public double stitchGap = 1.5;
        /** Intro end with no trough: a 1 s window this many dB below the segment median ends it; 0 disables. */
        public double dipDepth = 12;
        /** Both pieces must hold at least this ncc (and densityMin): a weak tail the correlator split off is not the same song. */
        public double stitchNcc = 0.80;
        public double nccLoose = 0.65, densityLoose = 0.70;
        public int looseMinRefs = 3;
        /** SP-203: a loose intro group whose supporters do not all agree on both edges still reports when it is one
         * shared span ({@code unanimous}), a majority of its supporters agree on both observed edges, and every other
         * supporter lies inside those, shares one observed edge with them tightly and covers more than half of them
         * (Dexter S2E1 on the TV: 290.2-386.8, 290.4-386.8 and one neighbour 299.8-386.8 with the same end). Only for
         * groups in which every supporter's two edges were observed (no window-clipped side). The WHOLE group then
         * goes through the gate, which takes the innermost edges; every supporter stays in the group for the replay
         * veto, and the spreads and the supporter count say what they are. A supporter that reaches outside the
         * agreeing ones leaves the group refused, as before. */
        public boolean looseInner = true;
        /** The loose tier also runs when every strict group failed a finishing rule. */
        public boolean looseAfterFail = true;
        /** Third tier when strict and loose find nothing: landmark-hash candidates (see hashCands).
         * Thresholds fitted leave-one-show-out (R7): q75 is the binding one (below 0.70 every
         * config cut story; at 0.70 none did, in all 32 folds). */
        public boolean hashTier = true;
        public double hashNccMin = 0.35, hashDensityMin = 0.45, hashQ75Min = 0.70, melMin = 0.70, hashCovMin = 0.65;
        /** Hash supporters must agree on both edges within this (cluster edges are coarser than waveform edges). */
        public double hashEdgeTol = 3.0;
        public int hashMinRefs = 3, hashMinVotes = 30, hashLags = 3;
        /** Hash tier: a long span that the landmarks cover and whose spectra match (mel, coverage) stands without the waveform
         * bars (ncc, density, q75). Dialogue or a re-mix over a song lowers the waveform correlation only (Vikings E03 credits:
         * ncc .34, q75 .55 against mel .99, coverage 1.0; Inuyashiki E03 intro under dialogue: ncc .29, mel .94-.98). The grouping,
         * the hashMinRefs agreement, the edge and the finishing rules are unchanged. */
        public boolean hashMusic = true;
        public double hashMusicLen = 40, hashMusicMel = 0.90, hashMusicCov = 0.95;
        /** Hash tier, three or more usable references: two agreeing references (edges within hashEdgeTol) report when the span is
         * at least hashTwoMin long and has the independent support a one- or two-reference group needs (lowrefSupported: silence
         * troughs at both edges, and for credits the file-end agreement as well). Without it the third reference had to exist. */
        public boolean hashTwoRefs = true;
        public double hashTwoMin = 25;
        public double dupFrac = 0.85;
        /** Same audio means one lag matching dupFrac of a window (a duplicate file lines up at a single lag), not matches
         * summed over lags: a 135 s credits song seen at five near lags summed past 85 percent of a 240 s tail and dropped
         * real references (Mandalorian). A tail-only match must be confirmed by the head at this share: long credits
         * filling a tail window are shared by every episode, a duplicate file shares the head too. */
        public boolean dupOneLag = true;
        public double dupHeadConfirm = 0.5;
        /** Probe every n-th block first, full correlation only when that gives no segment. 0 = always full. */
        public int probeEvery = 0;
        /** True: a probe result ends the search only with three references and tight edges. It cost 57 percent more CPU for one changed edge in testing. */
        public boolean probeStrict = false;
        /** References also agree when one edge matches this closely and the other does not; the inner intersection decides. */
        public double edgeTight = 0.35;
        /** A pool stretch may only narrow the picked span when it shares some member's lag-offset
         * within this (a genuinely shorter cut of the song aligns like the span; a sidelobe or a
         * slot-shifted repeat of the same bars does not, and must not drag the unanimous edges
         * inward: Ergo Proxy S1E5's ending lost 35 s to 17 s-off sidelobes, and further splits
         * erase short endings below the floor). Stretches with no same-reference member, and
         * null/NaN offsets, still narrow (fail-safe); the shift exemption itself applies only
         * to independently anchored groups (see finish(): three references or eof_agree). */
        public double clampOffTol = 1.0;
        /** SP-190: the centre stop is not applied at a step while, for at least two neighbour episodes, the sound of
         * each {@link #centreSharedSpan}-second window after the step matches that neighbour almost as well as the
         * sound before the step did, and never worse than this (see Detector.centreShared). 0 = the rule is off.
         * ON since 12-06: measured on the TV on the reported episode (match 0.987 before the step and 0.987 after
         * it, whole opening stored). Two outside reviews named mixes in which quiet dialogue could pass for some
         * seconds (the centre share is measured on the full band per 20 ms, the match on a 2 kHz band over 10 s);
         * the owner decided that a rare loss of a few seconds is worth openings that are skipped whole. On the
         * box the debug property debug.oneahead.sp190centre = 0 switches it off. */
        public double centreSharedMin = 0.975;
        /** SP-190: the window that is measured, seconds; a neighbour's stretch must cover all of it. */
        public double centreSharedSpan = 10.0;
        /** SP-190: of the 0.1 s windows in it, this share must match as well as the whole window has to. */
        public double centreSharedWindows = 0.90;
        /** SP-190: a neighbour vouches only when it matched at least this well in the 10 s before the step. */
        public double centreSharedBefore = 0.97;
        /** Intro only: two accepted groups closer than this, at the same offset to two references, are one segment. */
        public double slotGap = 25;
        /** Inward search for a silence trough from the end of credits, the end of an intro, the start of either, seconds. */
        public double trimCredits = 20, trimIntro = 12, trimStart = 6;
        /** Intro groups shorter than this must agree on both edges within refLoose; longer ones may assemble from staggered parts.
         * Unused, stays 0 (replaced by unanimous-pair agreement below): the cliff was fitted on
         * one show and cost 5 correct finds elsewhere. */
        public double agreeShort = 0;
        /** Credits with an end-of-file-anchored group (all refs agree on file-end distance)
         * may be shorter than creditsMin, down to anchorMin: BigBang's 12 s sting. Unanchored
         * H0 false alarms never reach 4 s (18 cross-show pairs, max peak 0.027), so 8 s is 2x
         * conservative for structured content with the guards below. */
        public double anchorMin = 8;
        /** Also evaluate stretches at the structurally expected lag: file-start alignment for heads, end-of-file
         * alignment for tails. A quiet shared theme under loud differing story (tag dialogue over the credits theme,
         * a cold open before the title) buries the whole-window correlation peak, so the top-lag search never visits
         * its lag and the shared audio is never examined (Office S3 credits: peak 0.026, 21 s shared at lag 0).
         * One extra stretches() call per pair and window; the gates decide as before. */
        public boolean anchorLags = false;
        /** best() prefers a decisively (2x) longer shared stretch over one more agreeing reference.
         * Kept true: length is the only axis that lets a 59 s title outrank a 10 s distributor
         * logo sharing more references (without it ST reports the logo, 6 real cuts). The D1
         * risk it created (57 s replayed premiere outranking the title) is closed structurally:
         * the replay is vetoed by the premiere-context check and the true title reports. */
        public boolean lenPrefer = true;
        /** Best-supported group: most references within refLoose of a seed at both edges, then the seed
         * with the latest start (a replayed cold open precedes the title it replays; on a tie the later
         * span is the title the veto needs). */
        public boolean tieLatest = false;
        /** A trough is this many dB below the segment's median level for at least troughMin seconds. */
        public double troughDepth = 24, troughMin = 0.10;
        public double noTroughCut = 1.0;
        /** Early end troughs only end the span when the audio after the trough is clearly
         * quieter than the span (median at least this many dB below the span median);
         * otherwise the LAST trough in the window is used. 6 dB separates a theme pause
         * (theme continues loud behind the dip) from a true end gap (card/jingle quiet).
         * 0 disables the level test only via the gate below; use earlyQuietGate=false
         * to restore today's earliest-trough behaviour in one value. */
        public double earlyQuietDb = 6.0;
        /** When true, the quiet-after-dip test above gates early end troughs (fallback LAST);
         * when false, today's earliest-trough behaviour. One-value restore switch. */
        public boolean earlyQuietGate = true;
        /** Credits references at the same distance from the file end within this earn the eof_agree gate, required only in a finale. */
        public double eofTol = 3;
        /** Post-credits preview slots the end-of-file agreement accepts: a 15 s or 30 s
         * next-episode preview shifts one episode's credits end from the file end without
         * moving the credits themselves (Fate UBW E02/E03: 16.0 vs 32.6 s from end). */
        public int[] eofSlots = {0, 15, 30};
        /** Credits neither at the references' distance from the file end nor within this of it are not credits.
         * True credits end 0-41 s from the file end in 110 of 113 truth rows of the three-reference set. The exceptions are Future Diary
         * E02 (99.1 s) and E03 (119.9 s; 121.3 s after the edge trim), a 90 s ending followed by a post-credits scene, and Cowboy Bebop
         * E02 (151.2 s, reported through file-end agreement, which this limit does not touch). 130 covers the second with a margin;
         * 700 s admits no further segment on any of the three test sets. */
        public double creditsFromEnd = 130;
        /** Loose tier, credits: a candidate that fails the end-of-file test no longer leaves the grouping when at least two
         * references that pass it agree on both edges over 60 s or more and the group as a whole reaches looseMinRefs
         * (Overlord E03: two references at 0.84 ncc agree on the file end, the third differs by its own post-credits scene). */
        public boolean looseKeepEof = true;
        /** A reference in another audio language than the target is kept (instead of dropped) for music matches only:
         * a landmark-hash span of at least crossLen seconds with mel and coverage at least crossMel / crossCov (a theme song
         * survives a dub), or a strict waveform stretch of at least crossLen. Such a reference never is the only support
         * of a segment shorter than crossAloneMin. */
        public boolean crossLang = true;
        public double crossLen = 30, crossMel = 0.90, crossCov = 0.95, crossAloneMin = 60;
        /** Credits with no silence at the start and no file-end agreement may start over a last scene: the start moves in this far. */
        public double leadInCut = 6;
    }

    public static final class Segment {
        public String type;
        public double start, end, confidence, nccMin, spreadStart, spreadEnd;
        public int refCount;
        public final List<String> gates = new ArrayList<>();
        Cand[] group;

        @Override
        public String toString() {
            return String.format(java.util.Locale.ROOT, "%s %.3f-%.3f refs=%d conf=%.2f nccMin=%.3f spread=%.2f/%.2f %s", type, start, end, refCount, confidence, nccMin, spreadStart, spreadEnd, gates);
        }
    }

    public static final class Result {
        public final List<Segment> segments = new ArrayList<>();
        public final List<String> notes = new ArrayList<>();
        /** SP-42: no-intro explanation (per-pair + summary + run lines). Empty on a match. Log-only. */
        public final List<String> sp42 = new ArrayList<>();
        /** SP-39: true when >=1 intro group reached the gate but all were clipped-rejected
         * (window-cut). Set in detect(); gates/notes/segments unchanged. */
        public boolean clipped;
    }

    /** One reference's stretch, on the target clock, with clip flags translated to file limits. */
    public static final class Cand {
        public int ref;
        public double start, end, ncc, density, off, eofTarget, eofRef;
        /** Top-quartile window NCC; centred log-band correlation; landmark bucket coverage (hash tier). */
        public double q75, mel, hcov;
        public boolean clipStart, clipEnd;
        /** From the structurally expected lag (see Config.anchorLags), not the top-lag search. */
        public boolean anchor;
        /** From a landmark-hash lag (see Config.hashTier); never enters the waveform tiers. */
        public boolean hash;
        /** From a reference in another audio language than the target (see Config.crossLang). */
        public boolean xlang;

        public double len() {
            return end - start;
        }

        /** A field-for-field copy: the memo stores and returns copies, so a caller that edits a candidate never edits the memo. */
        Cand copy() {
            Cand c = new Cand();
            c.ref = ref;
            c.start = start;
            c.end = end;
            c.ncc = ncc;
            c.density = density;
            c.off = off;
            c.eofTarget = eofTarget;
            c.eofRef = eofRef;
            c.q75 = q75;
            c.mel = mel;
            c.hcov = hcov;
            c.clipStart = clipStart;
            c.clipEnd = clipEnd;
            c.anchor = anchor;
            c.hash = hash;
            c.xlang = xlang;
            return c;
        }
    }

    /**
     * Remembers what one (target window, reference window) comparison produced, so a second detector run over the
     * same features (the early-stop check, its N-1 twin, the premiere-hint pass, the final run) does not redo the
     * FFT correlation. A hit returns exactly the candidates and duplicate fractions the correlation would, so the
     * detector output is identical with and without a memo; the hash tier and every decision stay outside it.
     * Keyed on the identity of both Track objects (they never change after construction) plus every input of the
     * comparison: window, probe pass, topLags, anchorLags, probeEvery and both file ends. A reference's position in
     * the caller's list is not part of the key: it is written into the returned copies. Bounded: at most
     * maxEntries entries and maxCands stored candidates (about 100 bytes each on a 32-bit VM), least recently used
     * out first. Holds Tracks only weakly. One job at a time uses it; the methods are synchronized anyway.
     */
    public static final class PairMemo {
        public static final int MAX_ENTRIES = 64, MAX_CANDS = 16384;

        private static final class Key {
            final int t, r, pass, topLags, probeEvery;
            final boolean head, anchorLags;

            Key(Track t, Track r, boolean head, int pass, Config cfg) {
                this.t = System.identityHashCode(t);
                this.r = System.identityHashCode(r);
                this.head = head;
                this.pass = pass;
                this.topLags = cfg.topLags;
                this.anchorLags = cfg.anchorLags;
                this.probeEvery = cfg.probeEvery;
            }

            @Override
            public boolean equals(Object o) {
                if (!(o instanceof Key)) return false;
                Key k = (Key) o;
                return t == k.t && r == k.r && head == k.head && pass == k.pass && topLags == k.topLags
                        && anchorLags == k.anchorLags && probeEvery == k.probeEvery;
            }

            @Override
            public int hashCode() {
                return ((t * 31 + r) * 31 + pass) * 31 + (head ? 1 : 0) + topLags * 7 + probeEvery * 13 + (anchorLags ? 3 : 0);
            }
        }

        private static final class Entry {
            final java.lang.ref.WeakReference<Track> t, r;
            final long tEnd, rEnd;
            final Cand[] cands;
            final double f0, f1;
            final boolean wasExact;

            Entry(Track t, Track r, double tEnd, double rEnd, Cand[] cands, double[] frac, boolean wasExact) {
                this.t = new java.lang.ref.WeakReference<>(t);
                this.r = new java.lang.ref.WeakReference<>(r);
                this.tEnd = Double.doubleToLongBits(tEnd);
                this.rEnd = Double.doubleToLongBits(rEnd);
                this.cands = cands;
                this.f0 = frac[0];
                this.f1 = frac[1];
                this.wasExact = wasExact;
            }
        }

        public final int maxEntries, maxCands;
        public int hits, misses, evictions;
        private int stored;
        private final java.util.LinkedHashMap<Key, Entry> map = new java.util.LinkedHashMap<>(16, 0.75f, true);

        public PairMemo() {
            this(MAX_ENTRIES, MAX_CANDS);
        }

        public PairMemo(int maxEntries, int maxCands) {
            this.maxEntries = Math.max(1, maxEntries);
            this.maxCands = Math.max(1, maxCands);
        }

        public synchronized int size() {
            return map.size();
        }

        /** Candidates held right now; never above maxCands. */
        public synchronized int candCount() {
            return stored;
        }

        public synchronized void clear() {
            map.clear();
            stored = 0;
        }

        /** The remembered comparison as fresh copies with ref = refIndex, frac filled in; null on a miss. */
        synchronized List<Cand> get(Track t, Track r, boolean head, int pass, Config cfg, double tEnd, double rEnd,
                                    int refIndex, double[] frac) {
            return get(t, r, head, pass, cfg, tEnd, rEnd, refIndex, frac, null);
        }

        /** As above, also reporting whether the fast path had gone exact (for exactWaveRetry skip). */
        synchronized List<Cand> get(Track t, Track r, boolean head, int pass, Config cfg, double tEnd, double rEnd,
                                    int refIndex, double[] frac, boolean[] wasExactOut) {
            Key k = new Key(t, r, head, pass, cfg);
            Entry e = map.get(k);
            if (e != null && (e.t.get() != t || e.r.get() != r || e.tEnd != Double.doubleToLongBits(tEnd)
                    || e.rEnd != Double.doubleToLongBits(rEnd))) {
                drop(k);
                e = null;
            }
            if (e == null) {
                misses++;
                return null;
            }
            hits++;
            List<Cand> out = new ArrayList<>(e.cands.length);
            for (Cand c : e.cands) {
                Cand n = c.copy();
                n.ref = refIndex;
                out.add(n);
            }
            frac[0] = e.f0;
            frac[1] = e.f1;
            if (wasExactOut != null && wasExactOut.length > 0) wasExactOut[0] = e.wasExact;
            return out;
        }

        synchronized void put(Track t, Track r, boolean head, int pass, Config cfg, double tEnd, double rEnd,
                              List<Cand> cands, double[] frac) {
            put(t, r, head, pass, cfg, tEnd, rEnd, cands, frac, false);
        }

        synchronized void put(Track t, Track r, boolean head, int pass, Config cfg, double tEnd, double rEnd,
                              List<Cand> cands, double[] frac, boolean wasExact) {
            if (cands.size() > maxCands) return;
            Key k = new Key(t, r, head, pass, cfg);
            drop(k);
            purgeDead();
            Cand[] copy = new Cand[cands.size()];
            for (int i = 0; i < copy.length; i++) copy[i] = cands.get(i).copy();
            map.put(k, new Entry(t, r, tEnd, rEnd, copy, frac, wasExact));
            stored += copy.length;
            java.util.Iterator<java.util.Map.Entry<Key, Entry>> it = map.entrySet().iterator();
            while ((map.size() > maxEntries || stored > maxCands) && it.hasNext()) {
                java.util.Map.Entry<Key, Entry> eldest = it.next();
                stored -= eldest.getValue().cands.length;
                it.remove();
                evictions++;
            }
        }

        private void drop(Key k) {
            Entry old = map.remove(k);
            if (old != null) stored -= old.cands.length;
        }

        private void purgeDead() {
            java.util.Iterator<Entry> it = map.values().iterator();
            while (it.hasNext()) {
                Entry e = it.next();
                if (e.t.get() == null || e.r.get() == null) {
                    stored -= e.cands.length;
                    it.remove();
                }
            }
        }
    }

    final Config cfg;
    private final Correlator corr = new Correlator();
    /** SP-190 (logging only): the last centre-step measurement, moved into the notes by finish(). */
    private String sp190CentreNote;

    /** Spans the waveform tiers rejected as short credits without edge or anchor (D3).
     * The hash tier must not resurrect the identical span: its added value is finding
     * different spans (mixes/edits), not relitigating the same audio (Made in Abyss
     * 10.5 s bed: strict, loose and hash all agree on [1411.1,1421.7]). True hash
     * spans (Daredevil 9 s) have no strict/loose twin and are unaffected. Cleared per run. */
    private final List<double[]> edgeVeto = new ArrayList<>();

    /** One reference's candidates for one window, as {@link #candidates} returns them. The bench replays cached
     * correlations through this; null (the app) correlates here. */
    public interface PairSource {
        /** frac[0]: the largest share of the shorter window matched at one lag; frac[1]: summed over the lags. */
        List<Cand> pair(EpisodeFeatures target, EpisodeFeatures ref, int refIndex, boolean head, double[] frac);
    }

    public PairSource pairSource;

    /** Optional: shared across the detectors of one run (see {@link PairMemo}); null correlates every time. */
    public PairMemo pairMemo;

    // SP-41n retry memo: Spec(0)+exact Lag[](1), Feat(2)+Match[](3); track id+head+cfg; LRU.
    public static final class RetryMemo {
        public static final int MAX_ENTRIES = 64;
        public int hits, misses, evictions;
        private final LinkedHashMap<Key, Entry> map = new LinkedHashMap<>(16, 0.75f, true);
        static final class Key {
            final int t, r, kind, a, b; final boolean head;
            Key(Track t, Track r, boolean head, int kind, int a, int b) {
                this.t = System.identityHashCode(t); this.r = r == null ? 0 : System.identityHashCode(r);
                this.head = head; this.kind = kind; this.a = a; this.b = b;
            }
            @Override public boolean equals(Object o) {
                if (!(o instanceof Key)) return false; Key k = (Key) o;
                return t == k.t && r == k.r && head == k.head && kind == k.kind && a == k.a && b == k.b;
            }
            @Override public int hashCode() { return (((((t * 31 + r) * 31 + kind) * 31 + a) * 31 + b) * 31 + (head ? 1 : 0)); }
        }
        static final class Entry {
            final java.lang.ref.WeakReference<Track> t, r; final Object v;
            Entry(Track t, Track r, Object v) {
                this.t = new java.lang.ref.WeakReference<>(t);
                this.r = r == null ? null : new java.lang.ref.WeakReference<>(r); this.v = v;
            }
        }
        synchronized Object get(Track t, Track r, boolean head, int kind, int a, int b) {
            Key k = new Key(t, r, head, kind, a, b); Entry e = map.get(k);
            if (e == null || e.t.get() != t || (r != null && (e.r == null || e.r.get() != r))) {
                if (e != null) map.remove(k); misses++; return null;
            }
            hits++; return e.v;
        }
        synchronized void put(Track t, Track r, boolean head, int kind, int a, int b, Object v) {
            map.put(new Key(t, r, head, kind, a, b), new Entry(t, r, v));
            java.util.Iterator<Entry> it = map.values().iterator();
            while (it.hasNext()) { Entry e = it.next(); if (e.t.get() == null || (e.r != null && e.r.get() == null)) it.remove(); }
            java.util.Iterator<java.util.Map.Entry<Key, Entry>> jt = map.entrySet().iterator();
            while (map.size() > MAX_ENTRIES && jt.hasNext()) { jt.next(); jt.remove(); evictions++; }
        }
        synchronized void clear() { map.clear(); warming.clear(); notifyAll(); }
        // SP-178: the items another thread is computing right now, and a look that does not count.
        private final java.util.HashSet<Key> warming = new java.util.HashSet<>();
        synchronized Object peek(Track t, Track r, boolean head, int kind, int a, int b) {
            Entry e = map.get(new Key(t, r, head, kind, a, b));
            return e == null || e.t.get() != t || (r != null && (e.r == null || e.r.get() != r)) ? null : e.v;
        }
        /** True when the caller is to compute this item (it is not in the memo and nobody computes it);
         * the caller then calls warmEnd, whatever happens. */
        synchronized boolean warmBegin(Track t, Track r, boolean head, int kind, int a, int b) {
            if (peek(t, r, head, kind, a, b) != null) return false;
            return warming.add(new Key(t, r, head, kind, a, b));
        }
        synchronized void warmEnd(Track t, Track r, boolean head, int kind, int a, int b) {
            warming.remove(new Key(t, r, head, kind, a, b));
            notifyAll();
        }
        /** Waits, at most maxMs, while this item is being computed by another thread. */
        synchronized void awaitWarm(Track t, Track r, boolean head, int kind, int a, int b, long maxMs) {
            if (warming.isEmpty()) return;
            Key k = new Key(t, r, head, kind, a, b);
            long end = System.nanoTime() + maxMs * 1_000_000L;
            while (warming.contains(k)) {
                long left = (end - System.nanoTime()) / 1_000_000L;
                if (left <= 0) return;
                try { wait(left); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return; }
            }
        }
        synchronized int warmingCount() { return warming.size(); }
        synchronized int size() { return map.size(); }
    }

    public RetryMemo retryMemo; // null recomputes.

    public Detector(Config cfg) {
        this.cfg = cfg;
    }

    /** Pass-1 detector for premiere-context hints: ranks by refcount only (no length preference), and on a
     * refcount tie fits the later span (a replayed cold open precedes the title it replays; the veto needs
     * the title), so a replay shared by fewer episodes cannot outrank the title when fitting the hint. */
    public static Detector hintDetector() {
        Config c = new Config();
        c.lenPrefer = false;
        c.tieLatest = true;
        c.hashTier = false; // hints stay waveform-fitted: a hash-fitted replay must not become the title
        c.anchorLags = true; // same structurally-expected lag as the main pass
        return new Detector(c);
    }

    /** SP-42: explain a no-intro detect. False for the hint pass (internal result, zero-cost when off). */
    public boolean wantSp42 = true;

    /** SP-42: head-window retry candidates (exact/hash tiers) for the no-intro explanation only.
     * Filled by exactWaveRetry/hashRetry when wantSp42 is true; cleared at each detect(). Logging only. */
    private final List<Cand> sp42RetryHead = new ArrayList<>();

    /** Stretches of target against one reference at its top lags. dup[0] is set when the pair is the same audio. */
    public static List<Cand> candidates(Correlator.Lag[] lags, Track t, double tEnd, Track r, double rEnd, int refIndex, double dupFrac, boolean[] dup) {
        double[] frac = new double[2];
        List<Cand> out = candidates(lags, t, tEnd, r, rEnd, refIndex, frac);
        if (frac[1] > dupFrac) dup[0] = true;
        return out;
    }

    /**
     * As above; frac[0] is the largest share of the shorter window matched at one lag, frac[1] the share
     * summed over lags. SP-237: for a narrow reference window strictly shorter than the target
     * (rSec < tSec, rSec <= 160 s) whose total match stays within intro length (<= 135 s), leaves
     * >= 5.0 s of non-matching flanking audio in r, and does not span both ends of r, divides by the
     * target window (tSec) so valid narrow references around a ~90 s intro are not falsely dropped as
     * dupFrac while true same-audio duplicates (including 100 s duplicates, mid-silence duplicates,
     * multi-lag split duplicates, and 180-300 s partial/byte-capped fetches) remain divided by shorter
     * and rejected.
     */
    public static List<Cand> candidates(Correlator.Lag[] lags, Track t, double tEnd, Track r, double rEnd, int refIndex, double[] frac) {
        List<Cand> out = new ArrayList<>();
        double tSec = t.n / (double) Track.SR;
        double rSec = r.n / (double) Track.SR;
        double shorter = Math.min(tSec, rSec);
        double[] lagMatched = new double[lags.length];
        double sumMatched = 0;
        boolean anyTouchesRStart = false, anyTouchesREnd = false, anyClippedAtR = false;
        double rStart = r.offset, rWinEnd = r.offset + rSec;
        for (int li = 0; li < lags.length; li++) {
            Correlator.Lag l = lags[li];
            double off = (t.offset - r.offset) + l.lag / (double) Track.SR;
            double matched = 0;
            for (Correlator.Stretch st : Correlator.stretches(t, r, l.lag)) {
                matched += st.len();
                double rStStart = st.start - off, rStEnd = st.end - off;
                if (rStStart - rStart <= 2.0) anyTouchesRStart = true;
                if (rWinEnd - rStEnd <= 2.0) anyTouchesREnd = true;
                Cand c = new Cand();
                c.ref = refIndex;
                c.start = st.start;
                c.end = st.end;
                c.ncc = st.ncc;
                c.density = st.density;
                c.q75 = st.q75;
                c.off = off;
                c.eofTarget = tEnd - st.end;
                c.eofRef = rEnd - rStEnd;
                // Only an analysis-window limit hides an edge. A file start is a real limit on that side, and on the
                // target's clock it can only move the edge inward.
                boolean atT = st.start - t.offset <= 0.3, atR = rStStart - rStart <= 0.3;
                boolean atREnd = rWinEnd - rStEnd <= 0.3;
                if ((atR && r.offset > 0)
                        || (atREnd && (Math.abs(rStEnd - rEnd) > 0.8 || r.offset == 0))) {
                    anyClippedAtR = true;
                }
                c.clipStart = st.clipStart && ((atT && t.offset > 0) || (atR && r.offset > 0));
                c.clipEnd = st.clipEnd && !(Math.abs(st.end - tEnd) <= 0.8 || Math.abs(rStEnd - rEnd) <= 0.8);
                out.add(c);
            }
            lagMatched[li] = matched;
            sumMatched += matched;
        }
        boolean narrowNonDup = rSec > 0 && rSec < tSec && rSec <= 160.0
                && sumMatched <= 135.0
                && (rSec - sumMatched) >= 5.0
                && !(anyTouchesRStart && anyTouchesREnd)
                && !anyClippedAtR;
        double denom = narrowNonDup ? tSec : shorter;
        if (denom > 0) {
            for (double matched : lagMatched) {
                frac[0] = Math.max(frac[0], matched / denom);
                frac[1] += matched / denom;
            }
        }
        return out;
    }

    /** End-of-file agreement for credits: two references earn eof_agree when their distances
     * from the file end differ by a standard preview length (0, 15, 30 s) within eofTol,
     * not only when the distances match. Heads keep the exact match: a head window has
     * no end-of-file anchor semantics, and slot-matching heads admits file-start motifs
     * (Vikings S01E02 0.8-50.0 intro) the top-lag search correctly ignored. */
    private boolean eofOk(boolean head, Cand c) {
        double d = Math.abs(c.eofTarget - c.eofRef);
        if (d <= cfg.eofTol) return true;
        if (head) return false;
        int[] slots = cfg.eofSlots != null ? cfg.eofSlots : new int[]{0};
        for (int p : slots) if (Math.abs(d - p) <= cfg.eofTol) return true;
        return false;
    }

    /** The whole flow for one target. References that fail the identity, language or finale rules are dropped first. */
    public Result detect(EpisodeFeatures target, List<EpisodeFeatures> refs) {
        return detect(target, refs, null);
    }

    /** Two-pass flow: hints maps episode id to its pass-1 intro [start, end] (target clock of
     * that episode). An intro group in a non-premiere episode that maps into the earliest
     * episode's audio more than 2 s before its hinted title is a replayed cold open, not an
     * intro (structural cold-open check; replaces the start-spread rule). Null hints = pass 1. */
    public Result detect(EpisodeFeatures target, List<EpisodeFeatures> refs, java.util.Map<String, double[]> hints) {
        Result res = new Result();
        edgeVeto.clear();
        sp42RetryHead.clear();
        List<EpisodeFeatures> usable = new ArrayList<>();
        java.util.List<Boolean> xl = new ArrayList<>();
        for (EpisodeFeatures r : refs) {
            boolean other = !Lang.same(target.language, r.language);
            if (r.sameFileAs(target)) res.notes.add("reference " + r.id + " dropped: same file");
            else if (other && !cfg.crossLang) res.notes.add("reference " + r.id + " dropped: language " + r.language);
            else {
                usable.add(r);
                xl.add(other);
                if (other) res.notes.add("reference " + r.id + " kept across languages: " + r.language);
            }
        }
        xlRef = new boolean[usable.size()];
        for (int i = 0; i < xlRef.length; i++) xlRef[i] = xl.get(i);
        boolean[] dupRef = new boolean[usable.size()];
        double[][] hf = new double[usable.size()][], tf = new double[usable.size()][];
        List<Cand> head = new ArrayList<>(), tail = new ArrayList<>();
        window(target, usable, true, head, hf, res);
        window(target, usable, false, tail, tf, res);
        List<Cand> headRaw = head;
        head = crossFilter(head);
        tail = crossFilter(tail);
        for (int i = 0; i < usable.size(); i++) {
            boolean dup;
            if (!cfg.dupOneLag) dup = (hf[i] != null && hf[i][1] > cfg.dupFrac) || (tf[i] != null && tf[i][1] > cfg.dupFrac);
            else dup = (hf[i] != null && hf[i][0] > cfg.dupFrac)
                    || (tf[i] != null && tf[i][0] > cfg.dupFrac && (hf[i] == null || hf[i][0] >= cfg.dupHeadConfirm));
            if (dup) {
                dupRef[i] = true;
                res.notes.add("reference " + usable.get(i).id + " dropped: same audio as the target");
            }
        }
        List<Cand> headKeep = drop(head, dupRef);
        Segment intro = decide(true, target, usable, headKeep, hints, res.notes);
        if (intro == null) intro = exactWaveRetry(true, target, usable, dupRef, hints, res.notes);
        if (intro == null) intro = hashRetry(true, target, usable, headKeep, dupRef, hints, res.notes);
        List<Cand> tailKeep = drop(tail, dupRef);
        Segment credits = decide(false, target, usable, tailKeep, hints, res.notes);
        if (credits == null) credits = exactWaveRetry(false, target, usable, dupRef, hints, res.notes);
        if (credits == null) credits = hashRetry(false, target, usable, tailKeep, dupRef, hints, res.notes);
        if (intro != null && crossAlone(intro)) {
            res.notes.add("intro group " + round(intro.start) + "-" + round(intro.end) + ": only cross-language support");
            intro = null;
        }
        if (credits != null && crossAlone(credits)) {
            res.notes.add("credits group " + round(credits.start) + "-" + round(credits.end) + ": only cross-language support");
            credits = null;
        }
        if (intro == null && wantSp42) {
            List<Cand> sp42Head = new ArrayList<>(headKeep);
            sp42Head.addAll(sp42RetryHead);
            explainNoIntro(target, refs, usable, headRaw, sp42Head, dupRef, res.notes, res.sp42);
        }
        if (intro != null) res.segments.add(intro);
        if (credits != null) res.segments.add(credits);
        res.clipped = intro == null && notesHaveIntroClipped(res.notes);
        return res;
    }

    /** SP-39: true when the notes hold at least one clipped-rejected intro group.
     * Pure; the detect above sets Result.clipped from it (intro==null required by caller). */
    static boolean notesHaveIntroClipped(List<String> notes) {
        if (notes == null) return false;
        for (String n : notes) {
            if (n == null || !n.startsWith("intro group ")) continue;
            if (n.contains(": clipped")) return true;
        }
        return false;
    }

    /** SP-42 (logging only): why a no-intro detect found nothing. Per-pair lines (best groups),
     * summary, run line plus the SP-59c tempo verdict for same-episode pairs only. Indices and numbers only: never an id, URL or show name. Max 14 lines (SP-208: one 'sp42 notes' line). */
    private void explainNoIntro(EpisodeFeatures target, List<EpisodeFeatures> refs, List<EpisodeFeatures> usable,
                                List<Cand> raw, List<Cand> head, boolean[] dupRef, List<String> notes, List<String> out) {
        int n = refs == null ? 0 : refs.size();
        List<String> gates = new ArrayList<>();
        int groups = 0;
        if (notes != null) for (String s : notes) {
            if (s == null || !s.startsWith("intro group ")) continue;
            gates.add(s);
            if (!s.contains("accepted, not best") && !s.contains("dissent dropped") && !s.contains("clamped to waveform")
                    && !s.contains("kept after the edge snap")) groups++;
        }
        double bestLen = 0, bestNcc = 0;
        java.util.Map<String, Integer> votes = new java.util.LinkedHashMap<>();
        String[] offs = new String[n];
        java.util.Arrays.fill(offs, "-");
        for (int i = 0; i < Math.min(n, 10); i++) {
            EpisodeFeatures r = refs.get(i);
            int u = usable == null || r == null ? -1 : usable.indexOf(r);
            Cand best = null;
            int agree = 0; String why;
            final String[] sp208Note = {null};
            if (u < 0) {
                why = "none-found";
                if (r != null && r.id != null && notes != null)
                    for (String s : notes)
                        if (s != null && s.startsWith("reference " + r.id + " dropped")) {
                            String low = s.toLowerCase(java.util.Locale.US);
                            why = (low.contains("same audio") || low.contains("same file")) ? "dupFrac"
                                    : low.contains("language") ? "language" : "none-found";
                            break;
                        }
            } else if (dupRef != null && u < dupRef.length && dupRef[u]) {
                why = "dupFrac";
            } else {
                List<Cand> mine = new ArrayList<>();
                for (Cand c : head) if (c.ref == u) mine.add(c);
                best = sp42Pick(mine, head);
                if (best == null) {
                    boolean hadRaw = false;
                    if (raw != null) for (Cand c : raw) if (c.ref == u) { hadRaw = true; break; }
                    why = (hadRaw && u < xlRef.length && xlRef[u]) ? "crossLen" : "none-found";
                } else {
                    agree = sp42Agree(best, head);
                    why = sp42Gate(gates, best, sp208Note);
                    offs[i] = String.format(java.util.Locale.US, "%+.1f", best.off);
                    if (best.len() > bestLen) bestLen = best.len();
                    if (best.ncc > bestNcc) bestNcc = best.ncc;
                }
            }
            String body = best == null
                    ? "lag=+0.0 ncc=0.000 dens=0.000 span=0.0-0.0 len=0.0 edges=none refs_agree=0"
                    : "lag=" + String.format(java.util.Locale.US, "%+.1f", best.off)
                    + " ncc=" + String.format(java.util.Locale.US, "%.3f", best.ncc)
                    + " dens=" + String.format(java.util.Locale.US, "%.3f", best.density)
                    + " span=" + round(best.start) + "-" + round(best.end) + " len=" + round(best.len())
                    + " edges=" + sp42Edges(target, best) + " refs_agree=" + agree;
            out.add("sp42 why ep=" + i + " " + body + " rejected_by=" + why + sp208NoteField(sp208Note[0]));
            votes.put(why, (votes.containsKey(why) ? votes.get(why) : 0) + 1);
        }
        String reason = "none-found";
        int top = -1;
        for (java.util.Map.Entry<String, Integer> e : votes.entrySet())
            if (e.getValue() > top) { top = e.getValue(); reason = e.getKey(); }
        out.add("sp42 summary refs=" + n + " groups=" + groups + " best_len=" + round(bestLen)
                + " best_ncc=" + String.format(java.util.Locale.US, "%.3f", bestNcc) + " reason=" + reason);
        // SP-208: every intro-group verdict of this detect, in order (eight at most): numbers and rule words only.
        StringBuilder sp208All = new StringBuilder();
        int sp208Shown = 0;
        for (String s : gates) {
            if (sp208Shown >= 8) break;
            String f = sp208NoteField(s);
            if (f.length() <= 6) continue;
            sp208All.append(sp208Shown == 0 ? "" : " | ").append(f.substring(6));
            sp208Shown++;
        }
        if (sp208Shown > 0) out.add("sp42 notes " + sp208All);
        out.add(sp42Run(target, refs, offs));
        Sp59Tempo.Decision win = sp59Winner(target, refs);
        if (win != null) out.add(win.line());
    }

    /** Best of the pair's top two by ncc; the wider-shared one explains the miss better. */
    private static Cand sp42Pick(List<Cand> mine, List<Cand> head) {
        if (mine.isEmpty()) return null;
        Cand a = null, b = null;
        for (Cand c : mine) {
            if (a == null || c.ncc > a.ncc) { b = a; a = c; }
            else if (b == null || c.ncc > b.ncc) b = c;
        }
        return (b != null && sp42Agree(b, head) > sp42Agree(a, head)) ? b : a;
    }

    /** Distinct references sharing the span (half of the shorter side overlaps). */
    private static int sp42Agree(Cand best, List<Cand> head) {
        java.util.Set<Integer> refs = new java.util.HashSet<>();
        for (Cand c : head)
            if (Math.min(c.end, best.end) - Math.max(c.start, best.start) >= 0.5 * Math.min(best.len(), c.len())) refs.add(c.ref);
        return refs.size();
    }

    /**
     * SP-208: the detector's own note behind a 'rejected_by' word, for the log line (" note=284.7-299.5:short_and_no_start_edge").
     * Several rules share one word of the small vocabulary ('short-intro veto' is five rules): Breaking Bad S4E2 on
     * the TV, 12-11, had three neighbours agreeing on the 17 s title card and the line could not say which rule
     * refused it. Letters, digits and ".:-_" only, 96 characters at most; "" for no note. Never throws.
     */
    static String sp208NoteField(String note) {
        try {
            if (note == null || note.isEmpty()) return "";
            String s = note.startsWith("intro group ") ? note.substring("intro group ".length()) : note;
            // (review round 2) the premiere rule's note ends with an episode id: never an id in a log line
            int absent = s.indexOf(" absent from ");
            if (absent >= 0) s = s.substring(0, absent) + " absent from premiere";
            StringBuilder b = new StringBuilder(" note=");
            for (int i = 0; i < s.length() && b.length() < 102; i++) {
                char ch = s.charAt(i);
                if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')
                        || ch == '.' || ch == ':' || ch == '-') b.append(ch);
                else if (ch == ' ' && b.charAt(b.length() - 1) != '_' && b.charAt(b.length() - 1) != ':' && b.charAt(b.length() - 1) != '=') b.append('_');
            }
            return b.length() <= 6 ? "" : b.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * SP-208, the rule of step 2 over the group's own supporters only (kept for its self test; finish() uses
     * {@link #sp208LongAt} and {@link #sp208Kept}): the group was at least {@link Config#shortIntroMax} long before
     * the snap and three neighbours or more match for {@link Config#introAnchorBelow} seconds or more.
     */
    boolean sp208LongBeforeSnap(Segment best, double preLen) {
        if (best == null) return false;
        double a = Double.NEGATIVE_INFINITY, b = Double.POSITIVE_INFINITY;
        if (best.group != null) for (Cand c : best.group) if (c != null) { a = Math.max(a, c.start); b = Math.min(b, c.end); }
        return sp208Kept(best, preLen, sp208LongRefs(best, null, a, b));
    }

    /** SP-208 (step 3): the rule itself: not short before the snap, a group of two or more, and THREE neighbours
     * or more that each match {@link Config#introAnchorBelow} seconds or more over the common part. */
    boolean sp208Kept(Segment best, double preLen, int longRefs) {
        return cfg.shortBySupporters && best != null && best.group != null && best.refCount >= 2
                && preLen >= cfg.shortIntroMax && longRefs >= 3
                && !sp208Clipped(best) && sp208Strict(best) >= 2;
    }

    /** SP-208 (review): true when a supporter of the group has a window-clipped edge: the gate and the clamp pass
     * over such an edge, so the length before the snap would be wider than what that supporter heard. */
    static boolean sp208Clipped(Segment best) {
        if (best == null || best.group == null) return true;
        for (Cand c : best.group) if (c == null || c.clipStart || c.clipEnd) return true;
        return false;
    }

    /** SP-208 (review): the group's supporters of strict waveform quality (a recap bed under changing voices
     * matches at loose strength only). */
    int sp208Strict(Segment best) {
        int n = 0;
        if (best != null && best.group != null)
            for (Cand c : best.group) if (c != null && !c.hash && c.ncc >= cfg.nccMin && c.density >= cfg.densityMin) n++;
        return n;
    }

    /**
     * SP-208 (step 3): how many different neighbours match the playing episode for {@link Config#introAnchorBelow}
     * seconds or more over the group's common part [preStart, preEnd], counted over the group's supporters AND the
     * list given (finish() gives every candidate of the tier through {@link #sp208LongAt}: a neighbour just under
     * the strict floor is no member of a strict pair and is not in the strict pool, yet it heard the same sound).
     * A stretch counts when both its edges were observed (not window-clipped), it covers
     * nine tenths of the common part, and it is at least of loose-tier strength. Never throws.
     */
    int sp208LongRefs(Segment best, List<Cand> pool, double preStart, double preEnd) {
        try {
            if (best == null || best.group == null || !(preEnd > preStart)) return 0;
            java.util.Set<Integer> refsSeen = new java.util.HashSet<>();
            List<Cand> all = new ArrayList<>(Arrays.asList(best.group));
            if (pool != null) all.addAll(pool);
            for (Cand c : all) {
                if (c == null || c.clipStart || c.clipEnd || c.hash) continue;
                if (c.end - c.start < cfg.introAnchorBelow) continue;
                if (c.ncc < cfg.nccLoose || c.density < cfg.densityLoose) continue;
                double ov = Math.min(c.end, preEnd) - Math.max(c.start, preStart);
                if (ov >= 0.9 * (preEnd - preStart)) refsSeen.add(c.ref);
            }
            return refsSeen.size();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** SP-208 step 5: {@link #sp208LongRefs} over every candidate of the tier ({@code cands}: also those under the
     *  strict floor, which the pool leaves out) and the pool. */
    int sp208LongAt(Segment best, List<Cand> cands, List<Cand> pool, double preStart, double preEnd) {
        List<Cand> all = new ArrayList<>();
        if (cands != null) all.addAll(cands);
        if (pool != null) all.addAll(pool);
        return sp208LongRefs(best, all, preStart, preEnd);
    }

    /** Gate word for the pair: the verdict the detector's own notes recorded for its group. */
    private String sp42Gate(List<String> gates, Cand best, String[] noteOut) {
        boolean weak = best.ncc < cfg.nccMin || best.density < cfg.densityMin;
        for (String s : gates) {
            if (s.contains("accepted, not best") || s.contains("dissent dropped") || s.contains("clamped to waveform")
                    || s.contains("kept after the edge snap")) continue;
            int at = s.indexOf(": ");
            if (at < 0) continue;
            double[] span = sp42Span(s.substring("intro group ".length(), at));
            if (span == null) continue;
            double ov = Math.min(span[1], best.end) - Math.max(span[0], best.start);
            // First verdict wins: the strict tier rules before the loose/hash retakes.
            // A below-floor candidate never qualified for a singleton: "only 1 reference"
            // is the absence of a group, not a verdict, so it keeps the floor (dup ep1);
            // a real loose/hash rejection (edges disagree, short, replay, ...) still reports.
            if (ov >= 0.5 * Math.min(best.len(), span[1] - span[0])) {
                String w = sp42Word(s.substring(at + 2));
                if (weak && w.equals("min refs")) continue;
                if (noteOut != null && noteOut.length > 0) noteOut[0] = s;
                return w;
            }
        }
        if (weak) return "ncc/density floor";
        if (best.clipStart || best.clipEnd) return "window-cut";
        if (best.len() <= cfg.introAnchorBelow) return "introAnchorBelow";
        return "none-found";
    }

    private static double[] sp42Span(String s) {
        try {
            String[] p = s.split("-");
            return new double[]{Double.parseDouble(p[0]), Double.parseDouble(p[1])};
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** The detector's group verdicts in the prompt's gate vocabulary. */
    private static String sp42Word(String note) {
        String s = note.toLowerCase(java.util.Locale.US);
        if (s.contains("only cross-language support")) return "crossLen";
        if (s.contains("replay of ") || s.contains("absent from")) return "replay/premiere veto";
        if (s.contains("no audio-event")) return "introAnchorBelow";
        if (s.contains("no start edge") || s.contains("short without corroboration")
                || s.contains("two references and short") || s.equals("length")) return "short-intro veto";
        if (s.contains("waveform edges disagree") || s.contains("dissenting reference outside")) return "composite";
        if (s.contains("edges disagree")) return "unanimous";
        if (s.contains("composite")) return "composite";
        if (s.contains("too short after the other")) return "short-intro veto";
        if (s.contains("reference") || s.contains("low-ref")) return "min refs";
        if (s.contains("same span rejected without edges") || s.contains("too short after edge trim")) return "edge/trough";
        if (s.contains("clipped")) return "window-cut";
        if (s.contains("position")) return "none-found";
        return "composite";
    }

    /** Trough flags at the candidate's edges on the target head (same helpers as the edge rules). */
    private String sp42Edges(EpisodeFeatures target, Cand best) {
        Track t = target == null ? null : target.head;
        if (t == null || t.env == null || best.end <= best.start) return "none";
        int thr = (int) Math.round(medianLevel(t, best.start, best.end) + cfg.troughDepth);
        boolean s = !troughs(t, Math.max(t.offset, best.start - 1.5), Math.min(t.end(), best.start + 1.5), thr).isEmpty();
        boolean e = !troughs(t, Math.max(t.offset, best.end - 1.5), Math.min(t.end(), best.end + 1.5), thr).isEmpty();
        return s ? (e ? "both" : "start") : (e ? "end" : "none");
    }

    /** SP-59c: same episode = same id (target vs its stand-in copy). Different ids are references. Pure. */
    static boolean sameEpisode(EpisodeFeatures t, EpisodeFeatures r) {
        return t != null && r != null && t.id != null && !t.id.isEmpty() && t.id.equals(r.id);
    }

    /** SP-59c: plain length comparison for DIFFERENT-episode refs only. Never a speed, never clamped,
     * never through Sp59Tempo, never rescaling or touching lags. Max |raw|; 0 when no pair qualifies. Pure. */
    static double lenRatioPct(EpisodeFeatures target, List<EpisodeFeatures> refs) {
        double best = 0;
        if (target != null && refs != null) for (EpisodeFeatures r : refs) {
            if (r == null || sameEpisode(target, r)) continue;
            if (!(target.duration > 0) || !(r.duration > 0)
                    || !Double.isFinite(target.duration) || !Double.isFinite(r.duration)) continue;
            double p = 100.0 * (r.duration - target.duration) / target.duration;
            if (Math.abs(p) > Math.abs(best)) best = p;
        }
        return best;
    }

    /** Once-per-run line: analysis track, language, each reference's offset, same-episode tempo plus
     * the plain different-episode length comparison (labelled lenratio so nobody reads it as a speed).
     * The tempo VALUE comes only from same-episode pairs (+0.0% sentinel when none); lenratio is raw. */
    private static String sp42Run(EpisodeFeatures target, List<EpisodeFeatures> refs, String[] offs) {
        Track t = target == null ? null : (target.head != null ? target.head : target.tail);
        StringBuilder ob = new StringBuilder();
        for (int i = 0; i < offs.length && i < 10; i++) ob.append(i > 0 ? "/" : "").append(offs[i]);
        // SP-59c: tempo from full-file container durations of SAME-episode pairs only (never the partially
        // decoded track length hiding in fileEnd()), clamped to the +-6% owner cap. Different episodes
        // report their plain length ratio as lenratio (never clamped, never a speed, never rescaled).
        Sp59Tempo.Decision win = sp59Winner(target, refs);
        double tempo = win == null ? 0 : win.usedPct;
        return "sp42 run sr=" + Track.SR + " bits=" + (t == null ? 0 : t.bits())
                + " cenv=" + (t != null && t.cenv != null ? "yes" : "no")
                + " lang=" + (target == null || target.language == null ? "none" : target.language)
                + " refs=" + (refs == null ? 0 : refs.size()) + " offs=" + ob
                + " tempo=" + Sp59Tempo.fmt(tempo) + " lenratio=" + Sp59Tempo.fmt(lenRatioPct(target, refs));
    }

    /** SP-59c: winning tempo decision across SAME-EPISODE refs only (target vs stand-in, max |raw|).
     * Null when no same-episode pair exists (different-episode ratios are lenratio, never tempo). */
    static Sp59Tempo.Decision sp59Winner(EpisodeFeatures target, List<EpisodeFeatures> refs) {
        Sp59Tempo.Decision win = null;
        if (target != null && refs != null) for (EpisodeFeatures r : refs) {
            if (r == null || !sameEpisode(target, r)) continue;
            Sp59Tempo.Decision d = Sp59Tempo.decide(target.duration, "header", r.duration, "header");
            if (win == null || Math.abs(d.rawPct) > Math.abs(win.rawPct)) win = d;
        }
        return win;
    }

    /** Cross-language references per usable index (see Config.crossLang); set by detect(). */
    private boolean[] xlRef = new boolean[0];
    private boolean[] headExact = new boolean[0], tailExact = new boolean[0];
    /** Test seam: number of exact topLags pair correlations executed by exactWaveRetry in this Detector. */
    int exactWaveRetryPairsForTest;
    /** Test seam: number of target full-rate spectra built inside topLagsFast fallback in this Detector. */
    int exactFallbackTargetSpecsForTest() { return corr.exactFallbackTargetSpecsForTest; }

    /** Tags the candidates of cross-language references and keeps only their music matches. */
    private List<Cand> crossFilter(List<Cand> in) {
        boolean any = false;
        for (boolean x : xlRef) any |= x;
        if (!any) return in;
        List<Cand> out = new ArrayList<>();
        for (Cand c : in) {
            if (c.ref < xlRef.length && xlRef[c.ref]) {
                c.xlang = true;
                boolean music = c.hash ? (c.mel >= cfg.crossMel && c.hcov >= cfg.crossCov)
                        : (c.ncc >= cfg.nccMin && c.density >= cfg.densityMin);
                if (!music || c.len() < cfg.crossLen) continue;
            }
            out.add(c);
        }
        return out;
    }

    /** A segment short of crossAloneMin whose every supporter is a cross-language reference. */
    private boolean crossAlone(Segment s) {
        if (s.group == null || s.end - s.start >= cfg.crossAloneMin) return false;
        for (Cand c : s.group) if (!c.xlang) return false;
        return true;
    }

    /** Premiere-context replay test. Episode order comes from the id tail sXXeYY. A group
     * is a replay when it maps into the earliest episode mostly BEFORE its pass-1 title:
     * the non-overlapping pre-title part exceeds half the mapped span (logo/ident lead-ins
     * are short minorities and stay; cold-open recaps dominate their span). The 2 s margin
     * absorbs edge tolerance on both sides.
     *
     * The same test guards the earliest episode itself: a group starting before its own pass-1
     * title with a pre-title majority is the replay the hint pass fitted, not the title (the
     * title replays nothing before itself). The 2 s margin absorbs edge tolerance on both sides. */
    private boolean isReplay(EpisodeFeatures target, List<EpisodeFeatures> refs, Segment seg,
                             java.util.Map<String, double[]> hints, List<String> notes) {
        if (hints == null || seg.group == null) return false;
        int[] te = epOrder(target.id);
        int ei = -1;
        int[] be = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE};
        for (int i = 0; i < refs.size(); i++) {
            int[] re = epOrder(refs.get(i).id);
            if ((re[0] < te[0] || (re[0] == te[0] && re[1] < te[1]))
                    && (re[0] < be[0] || (re[0] == be[0] && re[1] < be[1]))) {
                ei = i;
                be = re;
            }
        }
        double[] hint;
        double ms, me;
        if (ei < 0) return isSelfReplay(target, seg, hints, notes);
        double off = 0;
        boolean mapped = false;
        for (Cand c : seg.group) {
            if (c.ref == ei && Math.abs(c.off) <= 2.0) {
                off = c.off;
                mapped = true;
                break;
            }
        }
        if (!mapped) return false;
        if (hints.isEmpty()) return false;
        hint = hints.get(refs.get(ei).id);
        if (hint == null) return false; // no title found in the earliest episode: abstain, keep
        ms = seg.start - off;
        me = seg.end - off;
        if (ms < hint[0] - 2.0) {
            double ov = Math.min(me, hint[1]) - Math.max(ms, hint[0]);
            if (ov < 0.5 * (me - ms)) {
                notes.add("intro group " + round(seg.start) + "-" + round(seg.end)
                        + ": replay of premiere story (maps " + round(ms) + " before title " + round(hint[0]) + ")");
                return true;
            }
        }
        return false;
    }

    /** Self-replay test for the earliest episode itself: a group starting before its own pass-1 title with a
     * pre-title majority is the replay the hint pass fitted, not the title (the title replays nothing before
     * itself). The 2 s margin absorbs edge tolerance on both sides. */
    private boolean isSelfReplay(EpisodeFeatures target, Segment seg,
                                 java.util.Map<String, double[]> hints, List<String> notes) {
        if (hints == null || hints.isEmpty() || seg.group == null) return false;
        double[] hint = hints.get(target.id);
        if (hint == null) return false;
        double ms = seg.start, me = seg.end;
        if (ms < hint[0] - 2.0) {
            double ov = Math.min(me, hint[1]) - Math.max(ms, hint[0]);
            if (ov < 0.5 * (me - ms)) {
                notes.add("intro group " + round(seg.start) + "-" + round(seg.end)
                        + ": replay of own premiere story (starts " + round(ms) + " before own title " + round(hint[0]) + ")");
                return true;
            }
        }
        return false;
    }

    /** A short intro group that the earliest earlier episode among the references does not share at all: a title
     * sequence is in the premiere too, while a "previously on" sting or a reused score cue first exists in later
     * episodes (Mandalorian e03 80.9-92.5, e06 41.0-52.4: shared by e02-e06 at varying positions, absent from e01). */
    boolean absentFromPremiere(EpisodeFeatures target, List<EpisodeFeatures> refs, Segment seg, List<Cand> cands, List<String> notes) {
        int[] te = epOrder(target.id);
        int ei = -1;
        int[] be = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE};
        for (int i = 0; i < refs.size(); i++) {
            int[] re = epOrder(refs.get(i).id);
            if ((re[0] < te[0] || (re[0] == te[0] && re[1] < te[1]))
                    && (re[0] < be[0] || (re[0] == be[0] && re[1] < be[1]))) {
                ei = i;
                be = re;
            }
        }
        if (ei < 0) return false;
        for (Cand c : cands) {
            if (c.ref == ei && Math.min(c.end, seg.end) - Math.max(c.start, seg.start) >= 0.5 * (seg.end - seg.start)) return false;
        }
        if (sp325SameSpot(seg, cands, ei) >= 2) {
            seg.gates.add("same_spot");
            return false;
        }
        notes.add("intro group " + round(seg.start) + "-" + round(seg.end) + ": short and absent from " + refs.get(ei).id);
        return true;
    }

    /** SP-325: how many later episodes (any reference but {@code premiere}) match the group where it opens the file at
     * the same spot: strict waveform strength, same language, edges observed, lag within {@link Config#sameSpotLag},
     * nine tenths of the group covered. A sting or score cue the later episodes share sits at varying positions
     * (Mandalorian e03 80.9 s, e06 41.0 s); a title card at the very start of every episode does not. 0 when the
     * switch is off or the group starts after {@link Config#sameSpotStart}. Never throws. */
    int sp325SameSpot(Segment seg, List<Cand> cands, int premiere) {
        if (!cfg.shortSameSpot || seg == null || seg.start > cfg.sameSpotStart || !(seg.end > seg.start)) return 0;
        List<Cand> all = new ArrayList<>();
        if (cands != null) all.addAll(cands);
        if (seg.group != null) all.addAll(Arrays.asList(seg.group));
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (Cand c : all) {
            if (c == null || c.ref == premiere || c.hash || c.xlang || c.clipStart || c.clipEnd) continue;
            if (c.ncc < cfg.nccMin || c.density < cfg.densityMin || !(Math.abs(c.off) <= cfg.sameSpotLag)) continue;
            if (Math.min(c.end, seg.end) - Math.max(c.start, seg.start) >= 0.9 * (seg.end - seg.start)) seen.add(c.ref);
        }
        return seen.size();
    }

    /** [season, episode] from a bench id like show_s02e05 or a Stremio video id like tt0903747:5:3 (kitsu:7442:3 reads
     * the anime id as the season, which orders episodes of one show correctly). Unknown sorts last so it never counts as
     * earliest. Before R5 only the bench form parsed, so on the TV every id was unknown and the premiere checks
     * (replay veto, hint pass) never ran. Public for the live-ear season template path. */
    public static int[] epOrder(String id) {
        int[] unknown = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE};
        if (id == null) return unknown;
        int at = id.lastIndexOf("_s");
        if (at >= 0) {
            try {
                String[] se = id.substring(at + 2).split("e");
                return new int[]{Integer.parseInt(se[0]), Integer.parseInt(se[1])};
            } catch (RuntimeException bad) {
                return unknown;
            }
        }
        String[] p = id.split(":");
        if (p.length < 3) return unknown;
        try {
            int ep = Integer.parseInt(p[p.length - 1]);
            // episode 0 is a special or a recap reel, never the premiere
            return ep < 1 ? unknown : new int[]{Integer.parseInt(p[p.length - 2]), ep};
        } catch (RuntimeException bad) {
            return unknown;
        }
    }

    /** True when episode order a comes before b (both known). */
    static boolean before(int[] a, int[] b) {
        if (a[0] == Integer.MAX_VALUE || b[0] == Integer.MAX_VALUE) return false;
        return a[0] < b[0] || (a[0] == b[0] && a[1] < b[1]);
    }

    private void window(EpisodeFeatures target, List<EpisodeFeatures> refs, boolean head, List<Cand> out, double[][] frac, Result res) {
        Track t = head ? target.head : target.tail;
        if (t == null) return;
        if (pairSource != null) {
            out.clear();
            for (int i = 0; i < refs.size(); i++) {
                EpisodeFeatures r = refs.get(i);
                Track rt = head ? r.head : r.tail;
                if (rt == null || (!head && r.finale)) continue;
                frac[i] = new double[2];
                out.addAll(pairSource.pair(target, r, i, head, frac[i]));
            }
            return;
        }
        for (int pass = cfg.probeEvery > 0 ? 0 : 1; pass < 2; pass++) {
            boolean[] mask = pass == 0 ? Correlator.probeMask(t.n, cfg.probeEvery) : null;
            boolean[] exact = head ? (headExact = new boolean[refs.size()]) : (tailExact = new boolean[refs.size()]);
            Correlator.Spec st = null; // built on the first comparison the memo cannot answer
            Correlator.Spec[] stFull = new Correlator.Spec[1]; // full-rate target spectrum, built at most once per window()
            // SP-304: reuse sp178 pre-warmed target full-rate spectrum from retryMemo without blocking or counting a miss.
            Correlator.Spec preWarmedSt = (mask == null && retryMemo != null)
                    ? (Correlator.Spec) retryMemo.peek(t, null, head, 0, 0, 0) : null;
            if (preWarmedSt != null && preWarmedSt.t == t) stFull[0] = preWarmedSt;
            Track dt = null; // decimated target for the fast lag search (same memo sharing)
            Correlator.Spec cst = null; // its spectrum, built once per window
            out.clear();
            final int nRefs = refs.size();
            @SuppressWarnings("unchecked")
            final List<Cand>[] cached = new List[nRefs];
            final int[] todo = new int[nRefs];
            int nTodo = 0;
            for (int i = 0; i < nRefs; i++) {
                EpisodeFeatures r = refs.get(i);
                Track rt = head ? r.head : r.tail;
                if (rt == null || (!head && r.finale)) continue;
                frac[i] = new double[2];
                if (pairMemo != null) {
                    boolean[] was = new boolean[1];
                    List<Cand> seen = pairMemo.get(t, rt, head, pass, cfg, target.fileEnd(), r.fileEnd(), i, frac[i], was);
                    if (seen != null) {
                        cached[i] = seen;
                        exact[i] = was[0];
                        continue;
                    }
                }
                todo[nTodo++] = i;
            }
            if (mask == null && sp303CanParallel(nTodo)) {
                if (dt == null) {
                    dt = Correlator.decimate(t);
                    cst = corr.spec(dt, null);
                }
                final Correlator.Spec cstFinal = cst;
                @SuppressWarnings("unchecked")
                final List<Cand>[] computed = new List[nRefs];
                final int todoCount = nTodo;
                final int[] c2ExactSpecs = new int[1];
                java.util.concurrent.Future<?> oddFut = null;
                try {
                    oddFut = SP303_PAIR_EXEC.submit(() -> {
                        Correlator c2 = new Correlator();
                        try {
                            for (int k = 1; k < todoCount; k += 2) {
                                if (Thread.currentThread().isInterrupted()) return;
                                int idx = todo[k];
                                EpisodeFeatures r = refs.get(idx);
                                Track rt = head ? r.head : r.tail;
                                Correlator.Lag[] lags = c2.topLagsFast(t, rt, cstFinal, stFull, cfg.topLags, Correlator.MIN_OVERLAP);
                                exact[idx] = c2.lastFastExact;
                                List<Cand> lc = new ArrayList<>(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), idx, frac[idx]));
                                if (cfg.anchorLags) addAnchors(head, target, r, t, rt, idx, lags, lc);
                                computed[idx] = lc;
                            }
                        } finally {
                            c2ExactSpecs[0] = c2.exactFallbackTargetSpecsForTest;
                        }
                    });
                } catch (RuntimeException | OutOfMemoryError rejected) {
                    oddFut = null;
                }
                for (int k = 0; k < todoCount; k += (oddFut != null ? 2 : 1)) {
                    int idx = todo[k];
                    EpisodeFeatures r = refs.get(idx);
                    Track rt = head ? r.head : r.tail;
                    Correlator.Lag[] lags = corr.topLagsFast(t, rt, cstFinal, stFull, cfg.topLags, Correlator.MIN_OVERLAP);
                    exact[idx] = corr.lastFastExact;
                    List<Cand> lc = new ArrayList<>(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), idx, frac[idx]));
                    if (cfg.anchorLags) addAnchors(head, target, r, t, rt, idx, lags, lc);
                    computed[idx] = lc;
                }
                if (oddFut != null) {
                    boolean fallbackOdd = false;
                    try {
                        oddFut.get();
                    } catch (InterruptedException ie) {
                        oddFut.cancel(true);
                        Thread.currentThread().interrupt();
                        return;
                    } catch (java.util.concurrent.ExecutionException ee) {
                        fallbackOdd = true;
                    }
                    corr.exactFallbackTargetSpecsForTest += c2ExactSpecs[0];
                    if (fallbackOdd) {
                        for (int k = 1; k < todoCount; k += 2) {
                            int idx = todo[k];
                            if (computed[idx] != null) continue;
                            EpisodeFeatures r = refs.get(idx);
                            Track rt = head ? r.head : r.tail;
                            Correlator.Lag[] lags = corr.topLagsFast(t, rt, cstFinal, stFull, cfg.topLags, Correlator.MIN_OVERLAP);
                            exact[idx] = corr.lastFastExact;
                            List<Cand> lc = new ArrayList<>(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), idx, frac[idx]));
                            if (cfg.anchorLags) addAnchors(head, target, r, t, rt, idx, lags, lc);
                            computed[idx] = lc;
                        }
                    }
                }
                for (int i = 0; i < nRefs; i++) {
                    if (cached[i] != null) {
                        out.addAll(cached[i]);
                    } else if (computed[i] != null) {
                        out.addAll(computed[i]);
                        if (pairMemo != null) {
                            EpisodeFeatures r = refs.get(i);
                            Track rt = head ? r.head : r.tail;
                            pairMemo.put(t, rt, head, pass, cfg, target.fileEnd(), r.fileEnd(), computed[i], frac[i], exact[i]);
                        }
                    }
                }
            } else {
                for (int i = 0; i < nRefs; i++) {
                    if (cached[i] != null) {
                        out.addAll(cached[i]);
                        continue;
                    }
                    EpisodeFeatures r = refs.get(i);
                    Track rt = head ? r.head : r.tail;
                    if (rt == null || (!head && r.finale)) continue;
                    int mark = out.size();
                    Correlator.Lag[] lags;
                    if (mask == null) {
                        // Fast path: coarse-to-fine lag search with identical peaks (proven
                        // by DetectEqualSelfTest); the memo still shares across runs.
                        if (dt == null) {
                            dt = Correlator.decimate(t);
                            cst = corr.spec(dt, null);
                        }
                        lags = corr.topLagsFast(t, rt, cst, stFull, cfg.topLags, Correlator.MIN_OVERLAP);
                        exact[i] = corr.lastFastExact;
                    } else {
                        if (st == null) st = corr.spec(t, mask);
                        Correlator.Spec sr = corr.spec(rt, null);
                        lags = corr.topLags(st, sr, cfg.topLags);
                        sr = null;
                    }
                    out.addAll(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), i, frac[i]));
                    if (cfg.anchorLags) addAnchors(head, target, r, t, rt, i, lags, out);
                    if (pairMemo != null) pairMemo.put(t, rt, head, pass, cfg, target.fileEnd(), r.fileEnd(), out.subList(mark, out.size()), frac[i], mask == null && exact[i]);
                }
            }
            if (mask == null && retryMemo != null && preWarmedSt == null && stFull[0] != null) {
                retryMemo.put(t, null, head, 0, 0, 0, stFull[0]);
            }
            if (pass == 0) {
                boolean[] dupHere = new boolean[refs.size()];
                for (int i = 0; i < refs.size(); i++) dupHere[i] = frac[i] != null && frac[i][cfg.dupOneLag ? 0 : 1] > cfg.dupFrac;
                Segment p = decide(head, target, drop(out, dupHere), new ArrayList<String>());
                if (p != null && (!cfg.probeStrict || (p.refCount >= 3 && p.gates.contains("tight")))) {
                    res.notes.add((head ? "head" : "tail") + ": probes were enough");
                    return;
                }
                res.notes.add((head ? "head" : "tail") + ": probes gave nothing, full correlation");
            }
        }
    }

    private static List<Cand> drop(List<Cand> all, boolean[] dupRef) {
        List<Cand> o = new ArrayList<>();
        for (Cand c : all) if (!dupRef[c.ref]) o.add(c);
        return o;
    }

    /** Clusters the candidates of one window and applies the gates. Returns the best segment, or null when uncertain. */
    public Segment decide(boolean head, EpisodeFeatures target, List<Cand> cands, List<String> notes) {
        return decide(head, target, null, cands, null, notes);
    }

    /** Full path with the premiere-context replay veto: intro groups that map into the earliest
     * episode's audio before its pass-1 title are replays; they are dropped before best-pick so
     * a weaker true group (the title they precede) still reports. Null refs/hints skip the veto. */
    public Segment decide(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands,
                          java.util.Map<String, double[]> hints, List<String> notes) {
        // Landmark candidates never enter the waveform tiers (their density counts a lower window
        // threshold); they get their turn only after every waveform path reported nothing.
        List<Cand> wave = new ArrayList<>(), hash = new ArrayList<>();
        for (Cand c : cands) (c.hash ? hash : wave).add(c);
        Segment got = decideWave(head, target, refs, wave, hints, notes);
        if (got != null || !cfg.hashTier || hash.isEmpty()) return got;
        return decideHash(head, target, refs, cands, hash, hints, notes);
    }

    private Segment decideWave(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands,
                               java.util.Map<String, double[]> hints, List<String> notes) {
        if (cfg.stitchGap > 0) cands = stitch(cands);
        if (!cfg.anchorLags) return decideCore(head, target, refs, cands, hints, notes);
        // Anchor-lag stretches only get their turn when the top-lag search finds nothing: they expose
        // genuinely shared audio the lag ranking buries, but they must not disturb grouping that already
        // reports (a shared logo at lag 0 would otherwise consume the title's references).
        List<Cand> strict = new ArrayList<>(), anchor = new ArrayList<>();
        for (Cand c : cands) (c.anchor ? anchor : strict).add(c);
        Segment got = decideCore(head, target, refs, strict, hints, notes);
        if (got != null || anchor.isEmpty()) return got;
        notes.add((head ? "intro" : "credits") + ": top lags found nothing, retrying with anchor-lag stretches");
        got = decideCore(head, target, refs, cands, hints, notes);
        // The anchor retry can only add; when the top lags already accepted groups the retry never runs.
        // A replayed cold open is the one shape the retry must not newly report: it is the season's shared
        // prefix, so the anchor lag always exposes it, and the premiere-context veto cannot see it (the fitted
        // hint is the replay itself). Veto an anchor-only intro group that is a self-replay of its own pass-1
        // title: without the replay there is no second group to confuse it with (the title reports on the
        // strict path), and a title shared from the file start replays nothing before itself. Strict-tier groups
        // are untouched: the veto only fires on the anchor retry path.
        if (got != null && head && hints != null && isSelfReplay(target, got, hints, notes)) return null;
        return got;
    }

    private Segment decideCore(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands,
                               java.util.Map<String, double[]> hints, List<String> notes) {
        List<Cand> pool = new ArrayList<>();
        for (Cand c : cands) {
            if (c.ncc < cfg.nccMin || c.density < cfg.densityMin) continue;
            pool.add(c);
        }
        if (head) sp190Pool(pool, notes); // SP-190 (logging only): what the grouping started from
        boolean[] used = new boolean[pool.size()];
        java.util.Set<String> failed = new java.util.HashSet<String>();
        List<Segment> accepted = new ArrayList<>();
        while (true) {
            Cand[] group = bestGroup(pool, used, failed);
            if (group == null) break;
            double m0 = median(group, true), m1 = median(group, false);
            List<Integer> markedHere = new ArrayList<>();
            for (int i = 0; i < pool.size(); i++) {
                Cand c = pool.get(i);
                // A much longer version of the same tail (full ED vs preview bed) seeds its
                // own group instead of being consumed: the longer win is decided in better().
                // Strict tier only, and only genuine long versions (60 s+, same end).
                if (!head && m1 - m0 < 60.0 && m0 - c.start > 10.0
                        && c.end - c.start >= 60.0 && Math.abs(c.end - m1) <= 3.0) continue;
                if (!used[i] && Math.min(c.end, m1) - Math.max(c.start, m0) > 0.5 * (m1 - m0)) {
                    used[i] = true;
                    markedHere.add(i);
                }
            }
            if (markedHere.isEmpty()) {
                // Safety valve: a short seed joined only by spared long extenders consumes
                // nothing (median lands between them). Force-consume one member so the
                // loop terminates; the spared extender still seeds its own group next.
                for (int i = 0; i < pool.size(); i++) {
                    if (pool.get(i) == group[0]) {
                        used[i] = true;
                        markedHere.add(i);
                        break;
                    }
                }
            }
            Segment s = gate(head, target, group, notes);
            if (s != null && head && refs != null && isReplay(target, refs, s, hints, notes)) continue;
            if (s == null) {
                // A rejected cluster must not bury its members (YuYu E02: the failed
                // {E04,E05} pair would consume E03, hiding the {E03,E04} containment).
                // Release them for regrouping and remember the set so it is never
                // retried (used set still grows on accepts: terminates).
                for (int i : markedHere) used[i] = false;
                failed.add(sigOf(pool, group));
                continue;
            }
            accepted.add(s);
        }
        if (!head && cfg.eofPool) {
            // Credits anchored to the file end: a song that repeats its bars matches several near lags, and the
            // best-ncc pick per reference can mix lags so no group agrees on the file-end distance (Mandalorian
            // e03-e06). Grouping only the stretches that sit at the same distance from both files' ends keeps the
            // anchored reading; it competes with the others under the same gates.
            List<Cand> anchored = new ArrayList<>();
            for (Cand c : pool) if (eofOk(head, c)) anchored.add(c);
            boolean[] used2 = new boolean[anchored.size()];
            java.util.Set<String> failed2 = new java.util.HashSet<String>();
            while (true) {
                Cand[] group = bestGroup(anchored, used2, failed2);
                if (group == null) break;
                double m0 = median(group, true), m1 = median(group, false);
                List<Integer> markedHere = new ArrayList<>();
                for (int i = 0; i < anchored.size(); i++) {
                    Cand c = anchored.get(i);
                    if (m1 - m0 < 60.0 && m0 - c.start > 10.0
                            && c.end - c.start >= 60.0 && Math.abs(c.end - m1) <= 3.0) continue;
                    if (!used2[i] && Math.min(c.end, m1) - Math.max(c.start, m0) > 0.5 * (m1 - m0)) {
                        used2[i] = true;
                        markedHere.add(i);
                    }
                }
                if (markedHere.isEmpty()) {
                    for (int i = 0; i < anchored.size(); i++) {
                        if (anchored.get(i) == group[0]) {
                            used2[i] = true;
                            markedHere.add(i);
                            break;
                        }
                    }
                }
                Segment s = gate(false, target, group, notes);
                if (s == null) {
                    for (int i : markedHere) used2[i] = false;
                    failed2.add(sigOf(anchored, group));
                    continue;
                }
                accepted.add(s);
            }
        }
        List<Cand> clampPool = pool;
        boolean looseRan = false;
        if (accepted.isEmpty() && cfg.looseTier) {
            clampPool = loose(head, target, refs, cands, hints, accepted, notes);
            looseRan = true;
        }
        Segment got = pickFinish(head, target, refs, cands, clampPool, accepted, notes);
        if (got != null || looseRan || !cfg.looseTier || !cfg.looseAfterFail) return got;
        // every strict group failed a finishing rule: the second tier gets its turn
        List<Segment> second = new ArrayList<>();
        List<Cand> lp = loose(head, target, refs, cands, hints, second, notes);
        return pickFinish(head, target, refs, cands, lp, second, notes);
    }

    private Segment pickFinish(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands,
                               List<Cand> pool, List<Segment> accepted, List<String> notes) {
        if (accepted.isEmpty()) return null;
        // Best first; with fallback, a best that fails a finishing rule hands over to the next accepted group, which must
        // pass every rule on its own (the replay veto already works this way: a weaker true title still reports).
        List<Segment> tried = new ArrayList<>();
        while (true) {
            Segment pick = null;
            for (Segment s : accepted) if (!tried.contains(s) && (pick == null || better(s, pick))) pick = s;
            if (pick == null) return null;
            tried.add(pick);
            List<Segment> rest = new ArrayList<>();
            for (Segment s : accepted) if (!tried.contains(s)) rest.add(copy(s));
            Segment out = finish(head, target, refs, cands, pool, copy(pick), rest, notes);
            if (out != null || !cfg.fallback) return out;
        }
    }

    /** Effective supporter floor for the second/third tiers: with 1-2 usable references a
     * single supporter may group (the app never runs below two refs; the bench runs one).
     * Null refs (unit direct calls) and 3+ refs keep the configured floor. */
    private int lowrefNeed(java.util.List<EpisodeFeatures> refs, int configured) {
        return (refs != null && refs.size() < 3) ? Math.min(1, configured) : configured;
    }

    /** Independent support for a loose- or hash-tier group that only passes because fewer
     * than three references are usable (1-2 refs): short motifs the shows reuse inside
     * story (Made in Abyss 1411 10.7 s, Gachiakuta 1330 12 s) also agree across episodes,
     * so agreement alone cannot admit them. Credits need either the canonical anime
     * ending length (82-95 s) with a silence edge at one end (Overlord 88 s), or
     * file-end agreement (preview slots allowed) with silence edges at both ends.
     * Hash-tier intros need silence edges at both ends (the friends s05e02 28.5 s
     * hash intro has none); loose-tier intros keep the tier's own gates (no loose-tier
     * intro wrong on either set). Groups with three or more supporters never reach here. */
    private boolean lowrefSupported(boolean head, Segment s) {
        boolean startT = s.gates.contains("start_trough") || s.gates.contains("start_at_trough");
        boolean endT = s.gates.contains("end_trough") || s.gates.contains("end_at_trough");
        double len = s.end - s.start;
        if (head) return s.gates.contains("hash") ? (startT && endT) : true;
        boolean canonical = len >= 82.0 && len <= 95.0 && (startT || endT);
        boolean anchored = s.gates.contains("eof_agree") && startT && endT;
        return canonical || anchored;
    }

    /** Second tier, only when the strict gates found nothing in this window: the same music in a different mix
     * (credits over a changing tag, a re-recorded theme) correlates below nccMin. It is accepted only with more
     * structure than the strict tier asks for: looseMinRefs references, and credits anchored at the same distance from
     * both files' ends, intros agreeing on both edges in every pair and at least introAnchorBelow long. */
    private List<Cand> loose(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands,
                             java.util.Map<String, double[]> hints, List<Segment> accepted, List<String> notes) {
        List<Cand> lp = new ArrayList<>();
        for (Cand c : cands) {
            if (c.ncc < cfg.nccLoose || c.density < cfg.densityLoose) continue;
            if (!head && !eofOk(head, c)) continue;
            lp.add(c);
        }
        boolean[] used = new boolean[lp.size()];
        while (true) {
            Cand[] group = bestGroup(lp, used, null);
            if (group == null) break;
            double m0 = median(group, true), m1 = median(group, false);
            for (int i = 0; i < lp.size(); i++) {
                Cand c = lp.get(i);
                if (!used[i] && Math.min(c.end, m1) - Math.max(c.start, m0) > 0.5 * (m1 - m0)) used[i] = true;
            }
            if (group.length < lowrefNeed(refs, cfg.looseMinRefs)) continue;
            String sp203Note = null;
            if (head && !bothEdges(group)) {
                Cand[] sub = cfg.looseInner ? looseInnerSubset(group) : null;
                if (sub == null) {
                    notes.add("intro group " + round(group[0].start) + "-" + round(group[0].end) + ": loose, edges disagree");
                    continue;
                }
                // (the note keeps the words 'dissent dropped' so the sp42 verdict line passes over it; it is written
                // only once the group has passed the gate, the length floor and the replay veto below)
                sp203Note = "intro group " + round(group[0].start) + "-" + round(group[0].end) + ": loose, "
                        + (group.length - sub.length) + " inner dissent dropped from the edge vote, the shared part reports";
            }
            // SP-203 (review): the whole group, never the agreeing part alone. The rule only opens when every
            // supporter's two edges were observed (no window-clipped side), and gate() takes the innermost observed
            // edges, so the gate reports nothing that one of the supporters does not share. The finishing steps
            // (a merge with an adjacent accepted group, the snap to the file start, the edge troughs) then apply as
            // to any other group.
            Segment s = gate(head, target, group, notes);
            if (s == null) continue;
            if (head && s.end - s.start < cfg.introAnchorBelow) continue;
            if (group.length < cfg.looseMinRefs) s.gates.add("lowref"); // checked in finish(), after edges() sets trough gates
            if (head && refs != null && isReplay(target, refs, s, hints, notes)) continue;
            if (sp203Note != null) {
                notes.add(sp203Note);
                s.gates.add("loose_inner");
            }
            s.gates.add("loose");
            accepted.add(s);
        }
        if (!head && cfg.looseKeepEof && accepted.isEmpty()) looseKeepEof(target, refs, cands, accepted, notes);
        return lp;
    }

    /** Second look of the loose tier at credits groups the end-of-file pre-filter cut apart: the group is formed
     * from every loose candidate, and it reports only when the members that pass the end-of-file test are at
     * least two, agree on both edges and share 60 s or more; gate() then keeps that subset (eofSubset). */
    private void looseKeepEof(EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands, List<Segment> accepted, List<String> notes) {
        List<Cand> lq = new ArrayList<>();
        for (Cand c : cands) if (c.ncc >= cfg.nccLoose && c.density >= cfg.densityLoose) lq.add(c);
        boolean[] used = new boolean[lq.size()];
        while (true) {
            Cand[] group = bestGroup(lq, used, null);
            if (group == null) break;
            double m0 = median(group, true), m1 = median(group, false);
            for (int i = 0; i < lq.size(); i++) {
                Cand c = lq.get(i);
                if (!used[i] && Math.min(c.end, m1) - Math.max(c.start, m0) > 0.5 * (m1 - m0)) used[i] = true;
            }
            if (group.length < lowrefNeed(refs, cfg.looseMinRefs)) continue;
            List<Cand> ok = new ArrayList<>();
            for (Cand c : group) if (eofOk(false, c)) ok.add(c);
            if (ok.size() == group.length || ok.size() < 2) continue; // all pass: the first pass saw it; fewer than two: no agreement
            Cand[] okArr = ok.toArray(new Cand[0]);
            if (!bothEdges(okArr) || median(okArr, false) - median(okArr, true) < 60.0) continue;
            Segment s = gate(false, target, group, notes);
            if (s == null) continue;
            s.gates.add("loose");
            s.gates.add("eof_kept");
            accepted.add(s);
        }
    }

    /** Anchor-lag stretches (file-start for heads; EOF and +-15/30 s preview slots for tails). */
    private static void addAnchors(boolean head, EpisodeFeatures target, EpisodeFeatures r, Track t, Track rt,
                                   int refIndex, Correlator.Lag[] lags, List<Cand> out) {
        List<Long> anchors = new ArrayList<>();
        anchors.add(Long.valueOf(Math.round(((head ? 0 : target.fileEnd() - r.fileEnd()) - (t.offset - rt.offset)) * Track.SR)));
        if (!head) for (int previewDelta : new int[]{-30, -15, 15, 30}) {
            long a = Math.round(((target.fileEnd() - r.fileEnd() + previewDelta) - (t.offset - rt.offset)) * Track.SR);
            boolean near = false;
            for (Correlator.Lag l : lags) if (Math.abs(a - l.lag) <= 50) { near = true; break; }
            if (!near) for (Long b : anchors) if (Math.abs(a - b.longValue()) <= 50) { near = true; break; }
            if (!near) anchors.add(Long.valueOf(a));
        }
        for (Long anchor : anchors) {
            List<Cand> ac = candidates(new Correlator.Lag[]{new Correlator.Lag(anchor.intValue(), 1, 0)},
                    t, target.fileEnd(), rt, r.fileEnd(), refIndex, new double[2]);
            for (Cand c : ac) c.anchor = true;
            out.addAll(ac);
        }
    }

    /**
     * SP-303: bounded 1-thread daemon helper paired with the calling thread for 2-way parallel
     * reference-pair evaluation in window(), hashCands(), and exactWaveRetry() after Wave-1 reads
     * complete (keeps 2 of 4 ARM A55 cores free for playback; results merged in exact ref order).
     */
    static final java.util.concurrent.ExecutorService SP303_PAIR_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread th = new Thread(r, "oneahead-pair");
                th.setDaemon(true);
                th.setPriority(Thread.NORM_PRIORITY - 1);
                return th;
            });

    static volatile boolean SP303_PARALLEL = true;

    private static boolean sp303CanParallel(int workCount) {
        return SP303_PARALLEL && workCount >= 2 && HeapGate.fits(2L * HeapGate.DETECT_BYTES);
    }

    /** True when all ref indices in todo[0..n) point to distinct Track objects (avoids RetryMemo races). */
    private static boolean sp303DistinctTracks(List<EpisodeFeatures> refs, boolean head, int[] todo, int n) {
        for (int a = 0; a < n; a++) {
            Track ta = head ? refs.get(todo[a]).head : refs.get(todo[a]).tail;
            for (int b = a + 1; b < n; b++) {
                Track tb = head ? refs.get(todo[b]).head : refs.get(todo[b]).tail;
                if (ta == tb) return false;
            }
        }
        return true;
    }

    /** SP-178: the retry tiers wait at most this long for an item the warm-up thread is computing. */
    static final long SP178_WAIT_MS = 4000L;

    /**
     * SP-178: computes, on the caller's thread, what the landmark tier (hashCands) asks the retry memo for ONE
     * head pair: each head's landmark features, then the pair's matches (the same calls, a Landmark of its
     * own). t == null: the reference's features only. Nothing is decided here. The pair is marked as in
     * flight only while its own matches are computed. Returns the number of items computed.
     */
    public int warmHashHead(Track t, Track rt) {
        RetryMemo rm = retryMemo;
        if (rm == null || rt == null || !cfg.hashTier || pairSource != null) return 0;
        Landmark lm = new Landmark();
        int[] n = {0};
        Landmark.Feat fr = sp178Feat(rm, lm, rt, n);
        if (t == null || t == rt) return n[0];
        Landmark.Feat ft = sp178Feat(rm, lm, t, n);
        if (!rm.warmBegin(t, rt, true, 3, cfg.hashLags, cfg.hashMinVotes)) return n[0];
        try {
            Landmark.Match[] mm = lm.match(t, ft, rt, fr, cfg.hashLags, cfg.hashMinVotes);
            rm.put(t, rt, true, 3, cfg.hashLags, cfg.hashMinVotes, mm.clone());
            return n[0] + 1;
        } finally {
            rm.warmEnd(t, rt, true, 3, cfg.hashLags, cfg.hashMinVotes);
        }
    }

    /** SP-178: one head's landmark features from the memo, from another thread that is on them, or computed here. */
    private static Landmark.Feat sp178Feat(RetryMemo rm, Landmark lm, Track x, int[] n) {
        Landmark.Feat f = (Landmark.Feat) rm.peek(x, null, true, 2, 0, 0);
        if (f != null) return f;
        boolean mine = rm.warmBegin(x, null, true, 2, 0, 0);
        try {
            if (!mine) {
                rm.awaitWarm(x, null, true, 2, 0, 0, SP178_WAIT_MS);
                f = (Landmark.Feat) rm.peek(x, null, true, 2, 0, 0);
                if (f != null) return f;
            }
            f = lm.feat(x);
            rm.put(x, null, true, 2, 0, 0, f);
            n[0]++;
            return f;
        } finally {
            if (mine) rm.warmEnd(x, null, true, 2, 0, 0);
        }
    }

    /**
     * SP-178: the same for the exact tier (exactWaveRetry): each head's full-rate spectrum, then the pair's
     * exact lags (a correlator of its own). Heads without a bright window are left alone, as the tier does.
     */
    public int warmExactHead(Track t, Track rt) {
        RetryMemo rm = retryMemo;
        if (rm == null || rt == null || pairSource != null || cfg.probeEvery > 0) return 0;
        if (!Correlator.hasBrightWindow(rt)) return 0;
        Correlator c = new Correlator();
        int[] n = {0};
        Correlator.Spec sr = sp178Spec(rm, c, rt, n);
        if (t == null || t == rt || !Correlator.hasBrightWindow(t)) return n[0];
        Correlator.Spec st = sp178Spec(rm, c, t, n);
        if (!rm.warmBegin(t, rt, true, 1, cfg.topLags, 0)) return n[0];
        try {
            Correlator.Lag[] lags = c.topLags(st, sr, cfg.topLags);
            rm.put(t, rt, true, 1, cfg.topLags, 0, lags.clone());
            return n[0] + 1;
        } finally {
            rm.warmEnd(t, rt, true, 1, cfg.topLags, 0);
        }
    }

    /** SP-178: one head's spectrum from the memo, from another thread that is on it, or computed here. */
    private static Correlator.Spec sp178Spec(RetryMemo rm, Correlator c, Track x, int[] n) {
        Correlator.Spec s = (Correlator.Spec) rm.peek(x, null, true, 0, 0, 0);
        if (s != null) return s;
        boolean mine = rm.warmBegin(x, null, true, 0, 0, 0);
        try {
            if (!mine) {
                rm.awaitWarm(x, null, true, 0, 0, 0, SP178_WAIT_MS);
                s = (Correlator.Spec) rm.peek(x, null, true, 0, 0, 0);
                if (s != null) return s;
            }
            s = c.spec(x, null);
            rm.put(x, null, true, 0, 0, 0, s);
            n[0]++;
            return s;
        } finally {
            if (mine) rm.warmEnd(x, null, true, 0, 0, 0);
        }
    }

    /** SP-178: both tiers' share of one head pair (the landmark tier is the one the TV runs; the exact tier
     * costs nothing where a head has no bright window). */
    public int warmHead(Track t, Track rt) {
        return warmHashHead(t, rt) + warmExactHead(t, rt);
    }

    /** Exact full-rate waveform retry on a fast-path miss: topLagsFast's 4:1 boxcar decimation
     * aliases 500-1500 Hz audio when the true lag is not a multiple of 4, shifting coarse peaks
     * outside REFINE_WIN. Running exact topLags only on misses costs 0 ms on hits and recovers
     * full waveform accuracy before falling back to the slower landmark hash tier. */
    private Segment exactWaveRetry(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs,
                                   boolean[] dupRef, java.util.Map<String, double[]> hints, List<String> notes) {
        if (pairSource != null || cfg.probeEvery > 0) return null;
        Track t = head ? target.head : target.tail;
        if (!Correlator.hasBrightWindow(t)) return null;
        boolean[] exact = head ? headExact : tailExact;
        RetryMemo rm = retryMemo;
        final int nRefs = refs.size();
        final int[] todo = new int[nRefs];
        int nTodo = 0, nUncached = 0;
        for (int i = 0; i < nRefs; i++) {
            if ((dupRef != null && dupRef[i]) || (exact != null && i < exact.length && exact[i])) continue;
            EpisodeFeatures r = refs.get(i);
            Track rt = head ? r.head : r.tail;
            if (rt == null || (!head && r.finale) || !Correlator.hasBrightWindow(rt)) continue;
            todo[nTodo++] = i;
            if (rm == null || rm.peek(t, rt, head, 1, cfg.topLags, 0) == null) nUncached++;
        }
        List<Cand> out = new ArrayList<>();
        if (sp303CanParallel(nUncached) && sp303DistinctTracks(refs, head, todo, nTodo)) {
            if (rm != null) rm.awaitWarm(t, null, head, 0, 0, 0, SP178_WAIT_MS);
            Correlator.Spec st0 = rm == null ? null : (Correlator.Spec) rm.get(t, null, head, 0, 0, 0);
            if (st0 == null) { st0 = corr.spec(t, null); if (rm != null) rm.put(t, null, head, 0, 0, 0, st0); }
            final Correlator.Spec stFinal = st0;
            @SuppressWarnings("unchecked")
            final List<Cand>[] perRef = new List[nRefs];
            final int todoCount = nTodo;
            final int[] oddPairs = new int[1];
            java.util.concurrent.Future<?> oddFut = null;
            try {
                oddFut = SP303_PAIR_EXEC.submit(() -> {
                    Correlator c2 = new Correlator();
                    for (int k = 1; k < todoCount; k += 2) {
                        if (Thread.currentThread().isInterrupted()) return;
                        int idx = todo[k];
                        EpisodeFeatures r = refs.get(idx);
                        Track rt = head ? r.head : r.tail;
                        if (rm != null) {
                            rm.awaitWarm(rt, null, head, 0, 0, 0, SP178_WAIT_MS);
                            rm.awaitWarm(t, rt, head, 1, cfg.topLags, 0, SP178_WAIT_MS);
                        }
                        Correlator.Lag[] lags = rm == null ? null : (Correlator.Lag[]) rm.get(t, rt, head, 1, cfg.topLags, 0);
                        if (lags != null) lags = lags.clone();
                        else {
                            Correlator.Spec sr = rm == null ? null : (Correlator.Spec) rm.get(rt, null, head, 0, 0, 0);
                            if (sr == null) { sr = c2.spec(rt, null); if (rm != null) rm.put(rt, null, head, 0, 0, 0, sr); }
                            oddPairs[0]++;
                            lags = c2.topLags(stFinal, sr, cfg.topLags);
                            if (rm != null) rm.put(t, rt, head, 1, cfg.topLags, 0, lags.clone());
                        }
                        List<Cand> lc = new ArrayList<>(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), idx, new double[2]));
                        if (cfg.anchorLags) addAnchors(head, target, r, t, rt, idx, lags, lc);
                        perRef[idx] = lc;
                    }
                });
            } catch (RuntimeException | OutOfMemoryError rejected) {
                oddFut = null;
            }
            for (int k = 0; k < todoCount; k += (oddFut != null ? 2 : 1)) {
                if (Thread.currentThread().isInterrupted()) {
                    if (oddFut != null) oddFut.cancel(true);
                    return null;
                }
                int idx = todo[k];
                EpisodeFeatures r = refs.get(idx);
                Track rt = head ? r.head : r.tail;
                if (rm != null) {
                    rm.awaitWarm(rt, null, head, 0, 0, 0, SP178_WAIT_MS);
                    rm.awaitWarm(t, rt, head, 1, cfg.topLags, 0, SP178_WAIT_MS);
                }
                Correlator.Lag[] lags = rm == null ? null : (Correlator.Lag[]) rm.get(t, rt, head, 1, cfg.topLags, 0);
                if (lags != null) lags = lags.clone();
                else {
                    Correlator.Spec sr = rm == null ? null : (Correlator.Spec) rm.get(rt, null, head, 0, 0, 0);
                    if (sr == null) { sr = corr.spec(rt, null); if (rm != null) rm.put(rt, null, head, 0, 0, 0, sr); }
                    exactWaveRetryPairsForTest++;
                    lags = corr.topLags(stFinal, sr, cfg.topLags);
                    if (rm != null) rm.put(t, rt, head, 1, cfg.topLags, 0, lags.clone());
                }
                List<Cand> lc = new ArrayList<>(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), idx, new double[2]));
                if (cfg.anchorLags) addAnchors(head, target, r, t, rt, idx, lags, lc);
                perRef[idx] = lc;
            }
            if (oddFut != null) {
                boolean fallbackOdd = false;
                try {
                    oddFut.get();
                } catch (InterruptedException ie) {
                    oddFut.cancel(true);
                    Thread.currentThread().interrupt();
                    return null;
                } catch (java.util.concurrent.ExecutionException ee) {
                    fallbackOdd = true;
                }
                exactWaveRetryPairsForTest += oddPairs[0];
                if (fallbackOdd) {
                    for (int k = 1; k < todoCount; k += 2) {
                        int idx = todo[k];
                        if (perRef[idx] != null) continue;
                        EpisodeFeatures r = refs.get(idx);
                        Track rt = head ? r.head : r.tail;
                        Correlator.Lag[] lags = rm == null ? null : (Correlator.Lag[]) rm.get(t, rt, head, 1, cfg.topLags, 0);
                        if (lags != null) lags = lags.clone();
                        else {
                            Correlator.Spec sr = rm == null ? null : (Correlator.Spec) rm.get(rt, null, head, 0, 0, 0);
                            if (sr == null) { sr = corr.spec(rt, null); if (rm != null) rm.put(rt, null, head, 0, 0, 0, sr); }
                            exactWaveRetryPairsForTest++;
                            lags = corr.topLags(stFinal, sr, cfg.topLags);
                            if (rm != null) rm.put(t, rt, head, 1, cfg.topLags, 0, lags.clone());
                        }
                        List<Cand> lc = new ArrayList<>(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), idx, new double[2]));
                        if (cfg.anchorLags) addAnchors(head, target, r, t, rt, idx, lags, lc);
                        perRef[idx] = lc;
                    }
                }
            }
            for (int k = 0; k < todoCount; k++) {
                List<Cand> lc = perRef[todo[k]];
                if (lc != null) out.addAll(lc);
            }
        } else {
            Correlator.Spec st = null;
            boolean stChecked = false;
            for (int k = 0; k < nTodo; k++) {
                if (Thread.currentThread().isInterrupted()) return null;
                int i = todo[k];
                EpisodeFeatures r = refs.get(i);
                Track rt = head ? r.head : r.tail;
                if (rm != null) { // SP-178: the warm-up thread may be on this head or this pair
                    rm.awaitWarm(rt, null, head, 0, 0, 0, SP178_WAIT_MS);
                    rm.awaitWarm(t, rt, head, 1, cfg.topLags, 0, SP178_WAIT_MS);
                }
                Correlator.Lag[] lags = rm == null ? null : (Correlator.Lag[]) rm.get(t, rt, head, 1, cfg.topLags, 0);
                if (lags != null) lags = lags.clone();
                else {
                    if (!stChecked) {
                        stChecked = true;
                        if (rm != null) {
                            rm.awaitWarm(t, null, head, 0, 0, 0, SP178_WAIT_MS); // SP-178: the warm-up thread may be on it
                            st = (Correlator.Spec) rm.get(t, null, head, 0, 0, 0);
                        }
                        if (st == null) { st = corr.spec(t, null); if (rm != null) rm.put(t, null, head, 0, 0, 0, st); }
                    }
                    Correlator.Spec sr = rm == null ? null : (Correlator.Spec) rm.get(rt, null, head, 0, 0, 0);
                    if (sr == null) { sr = corr.spec(rt, null); if (rm != null) rm.put(rt, null, head, 0, 0, 0, sr); }
                    exactWaveRetryPairsForTest++;
                    lags = corr.topLags(st, sr, cfg.topLags);
                    if (rm != null) rm.put(t, rt, head, 1, cfg.topLags, 0, lags.clone());
                }
                out.addAll(candidates(lags, t, target.fileEnd(), rt, r.fileEnd(), i, new double[2]));
                if (cfg.anchorLags) addAnchors(head, target, r, t, rt, i, lags, out);
            }
        }
        if (out.isEmpty()) return null;
        List<Cand> filtered = crossFilter(out);
        if (head && wantSp42) sp42RetryHead.addAll(filtered);
        return decide(head, target, refs, filtered, hints, notes);
    }

    /** App path only (the bench precomputes): landmark candidates are built lazily, once the
     * waveform tiers reported nothing in this window, so their CPU is spent only on misses. */
    private Segment hashRetry(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> wave,
                              boolean[] dupRef, java.util.Map<String, double[]> hints, List<String> notes) {
        if (!cfg.hashTier || pairSource != null) return null;
        List<Cand> hc = crossFilter(hashCands(head, target, refs, dupRef));
        if (hc.isEmpty()) return null;
        if (head && wantSp42) sp42RetryHead.addAll(hc);
        List<Cand> all = new ArrayList<>(wave);
        all.addAll(hc);
        return decide(head, target, refs, all, hints, notes);
    }

    private final Landmark landmark = new Landmark();

    /** Landmark candidates of one window against every usable reference (dup and finale rules as window()). */
    private List<Cand> hashCands(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, boolean[] dupRef) {
        List<Cand> out = new ArrayList<>();
        Track t = head ? target.head : target.tail;
        if (t == null) return out;
        RetryMemo rm = retryMemo;
        if (rm != null) rm.awaitWarm(t, null, head, 2, 0, 0, SP178_WAIT_MS); // SP-178: the warm-up thread may be on it
        Landmark.Feat ft = rm == null ? null : (Landmark.Feat) rm.get(t, null, head, 2, 0, 0);
        if (ft == null) { ft = landmark.feat(t); if (rm != null) rm.put(t, null, head, 2, 0, 0, ft); }
        final int nRefs = refs.size();
        final int[] todo = new int[nRefs];
        int nTodo = 0, nUncached = 0;
        for (int i = 0; i < nRefs; i++) {
            if (dupRef != null && dupRef[i]) continue;
            EpisodeFeatures r = refs.get(i);
            Track rt = head ? r.head : r.tail;
            if (rt == null || (!head && r.finale)) continue;
            todo[nTodo++] = i;
            if (rm == null || rm.peek(t, rt, head, 3, cfg.hashLags, cfg.hashMinVotes) == null) nUncached++;
        }
        if (sp303CanParallel(nUncached) && sp303DistinctTracks(refs, head, todo, nTodo)) {
            final Landmark.Feat ftFinal = ft;
            @SuppressWarnings("unchecked")
            final List<Cand>[] perRef = new List[nRefs];
            final int todoCount = nTodo;
            java.util.concurrent.Future<?> oddFut = null;
            try {
                oddFut = SP303_PAIR_EXEC.submit(() -> {
                    Landmark lm2 = new Landmark();
                    for (int k = 1; k < todoCount; k += 2) {
                        if (Thread.currentThread().isInterrupted()) return;
                        int idx = todo[k];
                        perRef[idx] = hashOneRef(lm2, head, target, t, ftFinal, refs.get(idx), idx, rm);
                    }
                });
            } catch (RuntimeException | OutOfMemoryError rejected) {
                oddFut = null;
            }
            for (int k = 0; k < todoCount; k += (oddFut != null ? 2 : 1)) {
                int idx = todo[k];
                perRef[idx] = hashOneRef(landmark, head, target, t, ftFinal, refs.get(idx), idx, rm);
            }
            if (oddFut != null) {
                boolean fallbackOdd = false;
                try {
                    oddFut.get();
                } catch (InterruptedException ie) {
                    oddFut.cancel(true);
                    Thread.currentThread().interrupt();
                    return out;
                } catch (java.util.concurrent.ExecutionException ee) {
                    fallbackOdd = true;
                }
                if (fallbackOdd) {
                    for (int k = 1; k < todoCount; k += 2) {
                        int idx = todo[k];
                        if (perRef[idx] == null) perRef[idx] = hashOneRef(landmark, head, target, t, ftFinal, refs.get(idx), idx, rm);
                    }
                }
            }
            for (int k = 0; k < todoCount; k++) {
                List<Cand> lc = perRef[todo[k]];
                if (lc != null) out.addAll(lc);
            }
        } else {
            for (int k = 0; k < nTodo; k++) {
                int i = todo[k];
                out.addAll(hashOneRef(landmark, head, target, t, ft, refs.get(i), i, rm));
            }
        }
        return out;
    }

    private List<Cand> hashOneRef(Landmark lm, boolean head, EpisodeFeatures target, Track t, Landmark.Feat ft,
                                  EpisodeFeatures r, int refIdx, RetryMemo rm) {
        Track rt = head ? r.head : r.tail;
        if (rm != null) rm.awaitWarm(rt, null, head, 2, 0, 0, SP178_WAIT_MS); // SP-178
        Landmark.Feat fr = rm == null ? null : (Landmark.Feat) rm.get(rt, null, head, 2, 0, 0);
        if (fr == null) { fr = lm.feat(rt); if (rm != null) rm.put(rt, null, head, 2, 0, 0, fr); }
        if (rm != null) rm.awaitWarm(t, rt, head, 3, cfg.hashLags, cfg.hashMinVotes, SP178_WAIT_MS); // SP-178
        Landmark.Match[] mm = rm == null ? null : (Landmark.Match[]) rm.get(t, rt, head, 3, cfg.hashLags, cfg.hashMinVotes);
        if (mm != null) mm = mm.clone();
        else { mm = lm.match(t, ft, rt, fr, cfg.hashLags, cfg.hashMinVotes); if (rm != null) rm.put(t, rt, head, 3, cfg.hashLags, cfg.hashMinVotes, mm.clone()); }
        List<Cand> res = new ArrayList<>();
        for (Landmark.Match m : mm) res.addAll(candidatesHash(m, ft, fr, t, target.fileEnd(), rt, r.fileEnd(), refIdx));
        return res;
    }

    /** Relaxed waveform stretches at one landmark lag, verified per span: landmark coverage and
     * centred log-band correlation must both hold for the third tier to group the candidate. */
    public static List<Cand> candidatesHash(Landmark.Match m, Landmark.Feat ft, Landmark.Feat fr,
                                            Track t, double tEnd, Track r, double rEnd, int refIndex) {
        List<Cand> out = new ArrayList<>();
        double off = (t.offset - r.offset) + m.lag / (double) Track.SR;
        for (Correlator.Stretch st : Correlator.stretches(t, r, m.lag, 0.35, 48, 6.0, 0.55)) {
            // Span: the waveform core widened to its landmark hit cluster (anchors <=2 s apart).
            // Quiet onsets/tails match spectrally before the waveform reaches the edge threshold
            // (Lost: core 6-9 s, cluster 11-12 s); every added second holds matched peaks, and
            // the waveform stats below are recomputed over the widened span that would report.
            double cs = st.start, ce = st.end;
            int gapF = (int) Math.round(2.0 * Track.SR / 128);
            for (int i = 0; i < m.hitFrames.length; i++) {
                int j = i;
                while (j + 1 < m.hitFrames.length && m.hitFrames[j + 1] - m.hitFrames[j] <= gapF) j++;
                double a = t.offset + m.hitFrames[i] * 128.0 / Track.SR, b = t.offset + m.hitFrames[j] * 128.0 / Track.SR + 128.0 / Track.SR;
                if (a < st.end && b > st.start) { cs = Math.min(cs, a); ce = Math.max(ce, b); }
                i = j;
            }
            double[] ws = Correlator.stats(t, r, m.lag, cs - t.offset, ce - t.offset, 0.35);
            Cand c = new Cand();
            c.ref = refIndex;
            c.start = cs;
            c.end = ce;
            c.ncc = ws[0];
            c.density = ws[1];
            c.q75 = ws[2];
            st.start = cs;
            st.end = ce;
            st.clipStart |= cs - t.offset <= 0.15 || cs - off - r.offset <= 0.15;
            st.clipEnd |= t.end() - ce <= 0.15 || r.end() - (ce - off) <= 0.15;
            c.off = off;
            c.eofTarget = tEnd - st.end;
            c.eofRef = rEnd - (st.end - off);
            boolean atT = st.start - t.offset <= 0.3, atR = st.start - off - r.offset <= 0.3;
            c.clipStart = st.clipStart && ((atT && t.offset > 0) || (atR && r.offset > 0));
            c.clipEnd = st.clipEnd && !(Math.abs(st.end - tEnd) <= 0.8 || Math.abs(st.end - off - rEnd) <= 0.8);
            c.hash = true;
            c.hcov = Landmark.coverage(m, t, st.start, st.end);
            c.mel = Landmark.melCos(ft, fr, m.lagFrames, t, r, st.start, st.end);
            out.add(c);
        }
        // Dense hit clusters with no waveform core (same theme, waveform never sustains the edge
        // threshold: Office e01 title). The span is the cluster; stats are measured over it and
        // the third tier's verifiers decide. Clusters already carried by a core are skipped.
        int gapF = (int) Math.round(2.0 * Track.SR / 128);
        for (int i = 0; i < m.hitFrames.length; i++) {
            int j = i;
            while (j + 1 < m.hitFrames.length && m.hitFrames[j + 1] - m.hitFrames[j] <= gapF) j++;
            double a = t.offset + m.hitFrames[i] * 128.0 / Track.SR, b = t.offset + m.hitFrames[j] * 128.0 / Track.SR + 128.0 / Track.SR;
            int nh = j - i + 1;
            i = j;
            if (b - a < 8.0 || nh < 8 * (b - a)) continue;
            boolean covered = false;
            for (Cand c0 : out) if (Math.min(c0.end, b) - Math.max(c0.start, a) > 0.5 * (b - a)) covered = true;
            if (covered) continue;
            double[] ws = Correlator.stats(t, r, m.lag, a - t.offset, b - t.offset, 0.35);
            Cand c = new Cand();
            c.ref = refIndex;
            c.start = a;
            c.end = b;
            c.ncc = ws[0];
            c.density = ws[1];
            c.q75 = ws[2];
            c.off = off;
            c.eofTarget = tEnd - b;
            c.eofRef = rEnd - (b - off);
            c.clipStart = a - t.offset <= 0.15 && t.offset > 0;
            c.clipEnd = t.end() - b <= 0.15 && Math.abs(b - tEnd) > 0.8;
            c.hash = true;
            c.hcov = Landmark.coverage(m, t, a, b);
            c.mel = Landmark.melCos(ft, fr, m.lagFrames, t, r, a, b);
            out.add(c);
        }
        // Two cores widened to one cluster are one candidate.
        List<Cand> ded = new ArrayList<>();
        for (Cand c : out) {
            boolean dup = false;
            for (Cand d : ded) if (Math.min(d.end, c.end) - Math.max(d.start, c.start) > 0.8 * Math.min(d.len(), c.len())) dup = true;
            if (!dup) ded.add(c);
        }
        return ded;
    }

    /** Third tier: the same music in a different mix. More structure than the loose tier asks for:
     * hashMinRefs references agreeing on both edges (credits too, and EOF-anchored), intros at
     * least introAnchorBelow, and every supporter verified (top-quartile window NCC, landmark
     * coverage, centred log-band correlation). Edges and finishing rules are the existing ones. */
    private Segment decideHash(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> all,
                               List<Cand> hash, java.util.Map<String, double[]> hints, List<String> notes) {
        List<Cand> hp = new ArrayList<>();
        for (Cand c : hash) {
            boolean music = cfg.hashMusic && c.len() >= cfg.hashMusicLen && c.mel >= cfg.hashMusicMel && c.hcov >= cfg.hashMusicCov;
            if (!music && (c.ncc < cfg.hashNccMin || c.density < cfg.hashDensityMin || c.q75 < cfg.hashQ75Min)) continue;
            if (c.mel < cfg.melMin || c.hcov < cfg.hashCovMin) continue;
            if (!head && !eofOk(head, c)) continue;
            hp.add(c);
        }
        List<Segment> accepted = new ArrayList<>();
        boolean[] used = new boolean[hp.size()];
        while (true) {
            Cand[] group = bestGroup(hp, used, null);
            if (group == null) break;
            double m0 = median(group, true), m1 = median(group, false);
            for (int i = 0; i < hp.size(); i++) {
                Cand c = hp.get(i);
                if (!used[i] && Math.min(c.end, m1) - Math.max(c.start, m0) > 0.5 * (m1 - m0)) used[i] = true;
            }
            boolean two = cfg.hashTwoRefs && group.length == 2 && lowrefNeed(refs, cfg.hashMinRefs) > 2;
            if (group.length < lowrefNeed(refs, cfg.hashMinRefs) && !two) continue;
            if (two) {
                if (!bothEdges(group, cfg.hashEdgeTol)) {
                    notes.add((head ? "intro" : "credits") + " group " + round(m0) + "-" + round(m1) + ": hash, edges disagree");
                    continue;
                }
            } else if (refs != null && refs.size() < 3 && group.length < cfg.hashMinRefs) {
                // Fewer than three usable references: no larger subset exists, so the
                // pair/triple only needs to agree within the hash edge tolerance itself.
                if (!bothEdges(group, cfg.hashEdgeTol)) {
                    notes.add((head ? "intro" : "credits") + " group " + round(m0) + "-" + round(m1) + ": hash, edges disagree");
                    continue;
                }
            } else {
                group = tightSubset(group, cfg.hashEdgeTol);
                if (group == null) {
                    notes.add((head ? "intro" : "credits") + " group " + round(m0) + "-" + round(m1) + ": hash, edges disagree");
                    continue;
                }
            }
            Segment s = gate(head, target, group, notes);
            if (s == null) continue;
            if (two) {
                // Two references are enough only above hashTwoMin and with the independent support of a one- or
                // two-reference group (lowrefSupported, checked in finish() once edges() has set the trough gates).
                if (s.end - s.start < cfg.hashTwoMin) {
                    notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end) + ": hash, two references and short");
                    continue;
                }
                s.gates.add("hash2");
            }
            // Short hash intro spans undercover: a 10 s landmark match with no silence
            // edges is usually a reused cue, not a title (Wednesday sting, refs=3).
            // It reports only with tight silence troughs on both sides, or with at
            // least four agreeing references (Lost e06 bumper, refs=4). Credits keep
            // their own path (Daredevil 9 s hash credits stay eof-anchored).
            if (head && s.end - s.start < cfg.hashShortMax) {
                boolean bothStrict = nearTroughStrict(target, s, true) && nearTroughStrict(target, s, false);
                if (!bothStrict && s.refCount < 4) {
                    notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end)
                            + ": hash, short without corroboration");
                    continue;
                }
            }
            // A hash span must not extend past the waveform-supported region (Seven
            // Deadly Sins E02): clamp edges beyond strict-tier coverage instead of
            // reporting narration beds the waveform tiers never saw.
            {
                double covLo = Double.POSITIVE_INFINITY, covHi = Double.NEGATIVE_INFINITY;
                for (Cand c : all) {
                    if (c.hash || c.ncc < cfg.nccMin || c.density < cfg.densityMin) continue;
                    double ov = Math.min(c.end, s.end) - Math.max(c.start, s.start);
                    if (ov < 10.0) continue;
                    if (!c.clipStart) covLo = Math.min(covLo, c.start);
                    if (!c.clipEnd) covHi = Math.max(covHi, c.end);
                }
                if (covLo <= covHi && covHi - covLo >= 30.0) {
                    if (s.start < covLo - 5.0) {
                        notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end)
                                + ": hash, start clamped to waveform support " + round(covLo));
                        s.start = covLo;
                    }
                    if (s.end > covHi + 5.0) {
                        notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end)
                                + ": hash, end clamped to waveform support " + round(covHi));
                        s.end = covHi;
                    }
                }
            }
            // Cross-tier span veto (see edgeVeto): the waveform tiers already rejected
            // this exact span for lack of edges; the hash tier must not resurrect it
            // (Made in Abyss 10.5 s bed). Spans without a waveform twin (Daredevil 9 s,
            // Lost bumper) are unaffected.
            for (double[] v : edgeVeto) {
                if (v[0] != (head ? 1.0 : 0.0)) continue;
                if (Math.abs(v[1] - s.start) <= 1.0 && Math.abs(v[2] - s.end) <= 1.0) {
                    notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end)
                            + ": hash, same span rejected without edges");
                    s = null;
                    break;
                }
            }
            if (s == null) continue;
            if (group.length < cfg.hashMinRefs) s.gates.add("lowref"); // checked in finish(), after edges() sets trough gates
            if (waveformContradicts(s, all)) {
                notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end) + ": hash, waveform edges disagree");
                continue;
            }
            if (head && dissentsOutside(s, hp)) {
                notes.add("intro group " + round(s.start) + "-" + round(s.end) + ": hash, dissenting reference outside");
                continue;
            }
            // Short hash intros keep the detector's short-intro contract (premiere-shared in
            // finish()); their audio event is a silence trough within 5 s of an edge (hash spans
            // undercover, so the trough can sit just outside: Lost's bumper ends into black).
            // A story cue embedded in dialogue has no trough there (the D2 decoy).
            if (head && s.end - s.start < cfg.introAnchorBelow) {
                if (!premiereSupports(target, refs, s) || !nearTrough(target, s)) continue;
                s.gates.add("hash_event");
            }
            if (head && refs != null && isReplay(target, refs, s, hints, notes)) continue;
            s.gates.add("hash");
            accepted.add(s);
        }
        return pickFinish(head, target, refs, all, hp, accepted, notes);
    }

    /** Every pair of supporters agrees on both edges within refLoose (window-clipped sides excepted). */
    private boolean bothEdges(Cand[] g) {
        return bothEdges(g, cfg.refLoose);
    }

    private boolean bothEdges(Cand[] g, double tol) {
        for (int i = 0; i < g.length; i++) for (int j = i + 1; j < g.length; j++) {
            Cand a = g[i], b = g[j];
            if (!(a.clipStart || b.clipStart) && Math.abs(a.start - b.start) > tol) return false;
            if (!(a.clipEnd || b.clipEnd) && Math.abs(a.end - b.end) > tol) return false;
        }
        return true;
    }

    /** SP-203: the agreeing part of a loose intro group that does not agree on both edges as a whole, or null.
     * The part is a strict majority of the supporters (2 of 3, 3 of 4, 3 of 5) that agree on both edges within
     * refLoose, with two observed (not window-clipped) starts and two observed ends at least. The whole group must be
     * one shared span ({@link #unanimous}); no supporter, clipped or not, may reach outside the part's observed span
     * by more than refLoose; and every supporter left out must share one OBSERVED edge with the part within edgeTight
     * and cover more than half of it. So a supporter that only shares a short tail or head of the part, or one that
     * runs on past it, keeps the group refused. The caller reports the whole group, not this part.
     * (review round 2) EVERY supporter must have both edges observed: gate() and finish() pass over a window-clipped
     * edge (it says nothing), so a supporter cut by its read window could neither narrow the reported range nor
     * vouch for the others, and seconds only two supporters back could be reported (three supporters, one clipped
     * at 155 s of a 100-200 s group), or a clipped supporter could fill up a majority (two of four). With any
     * clipped side in the group the rule does not open. Package-private for its self test. */
    Cand[] looseInnerSubset(Cand[] g) {
        int n = g.length;
        if (n < 3 || n > 12 || !unanimous(g)) return null;
        for (Cand c : g) if (c.clipStart || c.clipEnd) return null;
        Cand[] best = null;
        double bestScore = -1;
        for (int mask = (1 << n) - 2; mask > 0; mask--) {
            int k = Integer.bitCount(mask);
            if (k < 2 || 2 * k <= n || (best != null && k < best.length)) continue;
            Cand[] sub = new Cand[k];
            double score = 0, s0 = Double.POSITIVE_INFINITY, e1 = Double.NEGATIVE_INFINITY;
            int seenS = 0, seenE = 0;
            for (int i = 0, j = 0; i < n; i++) {
                if ((mask & (1 << i)) == 0) continue;
                Cand c = g[i];
                sub[j++] = c;
                score += c.ncc * (c.end - c.start);
                if (!c.clipStart) { s0 = Math.min(s0, c.start); seenS++; }
                if (!c.clipEnd) { e1 = Math.max(e1, c.end); seenE++; }
            }
            if (seenS < 2 || seenE < 2 || e1 <= s0 || !bothEdges(sub, cfg.refLoose)) continue;
            boolean ok = true;
            for (int i = 0; i < n && ok; i++) {
                Cand c = g[i];
                if (c.start < s0 - cfg.refLoose || c.end > e1 + cfg.refLoose) { ok = false; break; }
                if ((mask & (1 << i)) != 0) continue;
                boolean startMatch = !c.clipStart && Math.abs(c.start - s0) <= cfg.edgeTight;
                boolean endMatch = !c.clipEnd && Math.abs(c.end - e1) <= cfg.edgeTight;
                double ov = Math.min(c.end, e1) - Math.max(c.start, s0);
                if ((!startMatch && !endMatch) || ov <= 0.5 * (e1 - s0)) ok = false;
            }
            if (!ok) continue;
            if (best == null || k > best.length || score > bestScore) { best = sub; bestScore = score; }
        }
        return best;
    }

    /** Largest subset of at least hashMinRefs supporters pairwise agreeing within tol (best sum ncc on ties). */
    private Cand[] tightSubset(Cand[] g, double tol) {
        int n = g.length;
        if (n > 12) return bothEdges(g, tol) ? g : null;
        Cand[] best = null;
        double bestScore = -1;
        for (int mask = (1 << n) - 1; mask > 0; mask--) {
            int k = Integer.bitCount(mask);
            if (k < cfg.hashMinRefs || (best != null && k < best.length)) continue;
            Cand[] sub = new Cand[k];
            double score = 0;
            for (int i = 0, j = 0; i < n; i++) if ((mask & (1 << i)) != 0) { sub[j++] = g[i]; score += g[i].ncc; }
            if (!bothEdges(sub, tol)) continue;
            if (best == null || k > best.length || score > bestScore) { best = sub; bestScore = score; }
        }
        return best;
    }

    /** Waveform stretches at strict strength covering most of the span whose edges disagree:
     * the same music edited differently per episode (a score cue), which cluster widening
     * must not paper over. Fragments covering half or less say nothing either way. Only
     * strict-tier stretches veto: a loose alignment of a differently-edited episode (Sins
     * E04's 45 s OP against E02's 88 s one) must not veto the strict+hash agreement. */
    private boolean waveformContradicts(Segment s, List<Cand> all) {
        java.util.Map<Integer, Cand> byRef = new LinkedHashMap<>();
        for (Cand c : all) {
            if (c.hash || c.ncc < cfg.nccMin || c.density < cfg.densityMin) continue;
            double ov = Math.min(c.end, s.end) - Math.max(c.start, s.start);
            if (ov <= 0.5 * (s.end - s.start)) continue;
            Cand have = byRef.get(c.ref);
            if (have == null || ov > Math.min(have.end, s.end) - Math.max(have.start, s.start)) byRef.put(c.ref, c);
        }
        if (byRef.size() < 2) return false;
        return !bothEdges(byRef.values().toArray(new Cand[0]), cfg.refLoose);
    }

    /** A silence trough (the existing definition) within 5 s outside either edge of a short hash intro. */
    private boolean nearTrough(EpisodeFeatures target, Segment s) {
        Track t = target.head;
        if (t == null || t.env == null) return false;
        int thr = (int) Math.round(medianLevel(t, s.start, s.end) + cfg.troughDepth);
        return !troughs(t, Math.max(t.offset, s.start - 5), s.start + 2, thr).isEmpty()
                || !troughs(t, s.end - 2, Math.min(t.end(), s.end + 5), thr).isEmpty();
    }

    /** A silence trough within 1.5 s of the given edge (the same tight window the
     * waveform tier's edges() uses): a dialogue pause 4 s away (Wednesday sting)
     * does not count, a fade directly at the boundary does. */
    private boolean nearTroughStrict(EpisodeFeatures target, Segment s, boolean startEdge) {
        Track t = target.head;
        if (t == null || t.env == null) return false;
        double center = startEdge ? s.start : s.end;
        int thr = (int) Math.round(medianLevel(t, s.start, s.end) + cfg.troughDepth);
        return !troughs(t, Math.max(t.offset, center - 1.5), Math.min(t.end(), center + 1.5), thr).isEmpty();
    }

    /** A non-supporter reference sharing most of the span but reaching outside it: a composite
     * the group hid by omission (the Mouse replay's fifth reference starts at the age card). */
    private boolean dissentsOutside(Segment s, List<Cand> hp) {
        java.util.Set<Integer> sup = new java.util.HashSet<>();
        for (Cand c : s.group) sup.add(c.ref);
        for (Cand c : hp) {
            if (sup.contains(c.ref)) continue;
            double ov = Math.min(c.end, s.end) - Math.max(c.start, s.start);
            if (ov > 0.5 * (s.end - s.start) && (c.start < s.start - cfg.refLoose || c.end > s.end + cfg.refLoose)) return true;
        }
        return false;
    }

    /** The earliest earlier reference is a supporter (or the target is itself the earliest). */
    private boolean premiereSupports(EpisodeFeatures target, List<EpisodeFeatures> refs, Segment s) {
        if (refs == null || s.group == null) return false;
        int[] te = epOrder(target.id);
        int ei = -1;
        int[] be = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE};
        for (int i = 0; i < refs.size(); i++) {
            int[] re = epOrder(refs.get(i).id);
            if ((re[0] < te[0] || (re[0] == te[0] && re[1] < te[1])) && (re[0] < be[0] || (re[0] == be[0] && re[1] < be[1]))) { ei = i; be = re; }
        }
        if (ei < 0) return true;
        for (Cand c : s.group) if (c.ref == ei) return true;
        return false;
    }

    /** Stretches of one reference at the same lag separated by less than stitchGap are one stretch: the montage under a
     * title can lose the match for a moment (a sound effect mixed over one episode) without leaving the alignment.
     * Kingdom e02 shares the 5.5-95.7 title with the other episodes in five parts with 0.6-0.9 s breaks; as parts its
     * shortest piece set the group's inner edge (9.8 s, rejected). ncc and density are length-weighted; both pieces must be strong. */
    private List<Cand> stitch(List<Cand> in) {
        List<Cand> out = new ArrayList<>();
        boolean[] gone = new boolean[in.size()];
        for (int i = 0; i < in.size(); i++) {
            if (gone[i]) continue;
            Cand a = in.get(i);
            Cand m = null;
            boolean grew = true;
            while (grew) {
                grew = false;
                for (int j = 0; j < in.size(); j++) {
                    if (j == i || gone[j]) continue;
                    Cand b = in.get(j);
                    Cand cur = m == null ? a : m;
                    if (b.ref != cur.ref || Math.abs(b.off - cur.off) > 0.01) continue;
                    if (b.ncc < cfg.stitchNcc || b.density < cfg.densityMin || cur.ncc < cfg.stitchNcc || cur.density < cfg.densityMin) continue;
                    double gap = b.start >= cur.end ? b.start - cur.end : cur.start - b.end;
                    if (gap < 0 || gap > cfg.stitchGap) continue;
                    Cand n = new Cand();
                    n.ref = cur.ref;
                    n.off = cur.off;
                    boolean bFirst = b.start < cur.start;
                    Cand first = bFirst ? b : cur, last = bFirst ? cur : b;
                    n.start = first.start;
                    n.clipStart = first.clipStart;
                    n.end = last.end;
                    n.clipEnd = last.clipEnd;
                    n.eofTarget = last.eofTarget;
                    n.eofRef = last.eofRef;
                    double la = cur.len(), lb = b.len();
                    n.ncc = (cur.ncc * la + b.ncc * lb) / (la + lb);
                    n.density = (cur.density * la + b.density * lb) / (la + lb); // the bridged gap is not a miss
                    m = n;
                    gone[j] = true;
                    grew = true;
                }
            }
            out.add(m == null ? a : m);
        }
        return out;
    }

    private static Segment copy(Segment s) {
        Segment c = new Segment();
        c.type = s.type;
        c.start = s.start;
        c.end = s.end;
        c.confidence = s.confidence;
        c.nccMin = s.nccMin;
        c.spreadStart = s.spreadStart;
        c.spreadEnd = s.spreadEnd;
        c.refCount = s.refCount;
        c.gates.addAll(s.gates);
        c.group = s.group;
        return c;
    }

    /** Merge, clamp, edge and anchor rules for one picked group; null when it fails any. */
    private Segment finish(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, List<Cand> cands, List<Cand> pool,
                           Segment best, List<Segment> accepted, List<String> notes) {        // Slot gaps bridged by the merge: no single candidate spans them, so the
        // clamp below must not let a one-sided candidate cut the merged span back.
        List<double[]> gaps = new ArrayList<>();
        final double sp208S0 = best.start, sp208E0 = best.end; // SP-208: the gate's own range, before any merge
        if (head) merge(best, accepted, gaps);
        final boolean sp208Merged = best.start != sp208S0 || best.end != sp208E0;
        for (Segment s : accepted) {
            notes.add((head ? "intro" : "credits") + " group " + round(s.start) + "-" + round(s.end) + ": accepted, not best");
        }
        // a reference that left the group still overlaps: it may hold a shorter cut of the same song, so it limits the edges too
        for (Cand c : pool) {
            if (oneSided(c, gaps, best)) continue;
            double ov = Math.min(c.end, best.end) - Math.max(c.start, best.start);
            if (ov > 0.5 * (best.end - best.start)) {
                // An eof-anchored segment's edges come from refs that agree on the file-end
                // distance; a ref anchored elsewhere (YuYu E03 E05) must not pull them to
                // its own span. (Without this, the eof-subset rescue is undone here.)
                boolean eofDis = best.gates.contains("eof_agree") && !eofOk(head, c);
                // Same for the lag-offset, but only for independently anchored groups
                // (three references, or file-end agreement): a stretch of the same song
                // at a shifted alignment (a repeated chorus, a preview-slot echo)
                // overlaps most of the span but is not a shorter cut of it, so it must
                // not move the unanimous edges either. A two-reference group formed one
                // period early keeps the old narrowing: the true-lag stretches in the
                // pool clamp it back instead of being dismissed as shifted.
                boolean anchored = best.refCount >= 3 || best.gates.contains("eof_agree");
                boolean offDis = anchored && offDisjoint(best.group, c);
                double sp190s = best.start, sp190e = best.end;
                if (!c.clipStart && !eofDis && !offDis) best.start = Math.max(best.start, c.start);
                if (!c.clipEnd && !eofDis && !offDis) best.end = Math.min(best.end, c.end);
                if (head && (best.start != sp190s || best.end != sp190e)) // SP-190 (logging only): who narrowed the picked opening
                    notes.add("intro narrowed " + round(sp190s) + "-" + round(sp190e) + " by ref=" + c.ref + " lag=" + round(c.off)
                            + " span=" + round(c.start) + "-" + round(c.end) + " to " + round(best.start) + "-" + round(best.end));
            }
        }
        if (best.end - best.start < (head ? cfg.introMin : (cfg.anchoredFloor && best.gates.contains("eof_agree") ? Math.min(cfg.anchorMin, cfg.creditsMin) : cfg.creditsMin))) {
            notes.add((head ? "intro" : "credits") + " group " + round(best.start) + "-" + round(best.end) + ": too short after the other references");
            return null;
        }
        double preSnap = best.start;
        final double sp208PreLen = best.end - best.start; // SP-208: what the supporters share, before the edge snap
        final double sp208PreStart = best.start, sp208PreEnd = best.end;
        edges(head, target, refs, best);
        if (sp190CentreNote != null) { // SP-190 (logging only): what the centre rule measured
            notes.add(sp190CentreNote);
            sp190CentreNote = null;
        }
        if (head && target.head != null && target.head.offset <= 0.5 && preSnap <= 2.5
                && best.end - preSnap >= cfg.introMin && fileStartZero(best, preSnap)) {
            // File-start zero: the window's audio simply begins at the file start and the
            // accepted group agrees the shared audio reaches the very beginning (some
            // unclipped supporter starts within 2 s of it and still matches 5 s past the
            // gated start), while the inward-only edge rules (inner-max gate, clamp, trough
            // snap) would land the start seconds late. The match is already full-length
            // before zeroing, so this only moves the start of a segment that would report
            // anyway (a sub-floor card like the 8 s ST logo stays rejected). Report 0.0.
            // A real later start (cold open) gates -- and every supporter starts -- seconds
            // past the file start, so this never fires there.
            best.start = 0.0;
            best.gates.add("start_file_zero");
        }
        if (best.gates.contains("lowref") && !lowrefSupported(head, best)) {
            // A loose/hash group admitted only because fewer than three references are
            // usable, without the independent support (canonical length or file-end
            // agreement with silence edges) that distinguishes a shared ending from a
            // story motif the episodes reuse (Made in Abyss 1411 10.7 s).
            notes.add((head ? "intro" : "credits") + " group " + round(best.start) + "-" + round(best.end)
                    + ": low-ref without independent support");
            return null;
        }
        if (head && best.end - best.start <= cfg.introAnchorBelow && !best.gates.contains("start_trough")
                && !best.gates.contains("start_at_trough") && !best.gates.contains("end_trough")
                && !best.gates.contains("end_at_trough") && !best.gates.contains("centre_stop")
                && !best.gates.contains("hash_event")) {
            notes.add("intro group " + round(best.start) + "-" + round(best.end) + ": short and no audio-event edge");
            return null;
        }
        if (head && !best.gates.contains("hash") && best.end - best.start < cfg.shortIntroMax) {
            // Short waveform intros need a start-side silence edge (or a file-start
            // anchor with an edge): the Wednesday 10.2 s sting ends at a trough but
            // never starts at one, while Lost bumpers start into black.
            boolean startEdge = best.gates.contains("start_trough") || best.gates.contains("start_at_trough");
            boolean fileStart = best.start < 5.0
                    && (startEdge || best.gates.contains("end_trough") || best.gates.contains("end_at_trough"));
            if (!startEdge && !fileStart) {
                final int sp208Long = sp208LongAt(best, cands, pool, sp208PreStart, sp208PreEnd);
                final boolean sp208EndTrough = best.gates.contains("end_trough") || best.gates.contains("end_at_trough");
                if (sp208Merged || !sp208EndTrough || !sp208Kept(best, sp208PreLen, sp208Long)) {
                    // (the note still holds the words 'no start edge'; the rest says what the SP-208 rule saw)
                    notes.add("intro group " + round(best.start) + "-" + round(best.end) + ": short and no start edge (pre "
                            + round(sp208PreLen) + " long " + sp208Long + " grp " + best.refCount + " strict " + sp208Strict(best)
                            + (sp208Clipped(best) ? " clipped" : "") + (sp208Merged ? " merged" : "")
                            + " end " + (sp208EndTrough ? "trough" : best.gates.contains("centre_stop") ? "centre" : "other") + ")");
                    return null;
                }
                // (the words 'kept after the edge snap' are passed over by the sp42 verdict line)
                notes.add("intro group " + round(best.start) + "-" + round(best.end) + ": kept after the edge snap, "
                        + round(sp208PreLen) + " s shared before it and most supporters " + round(cfg.introAnchorBelow) + " s or more");
            }
        }
        if (head && cfg.shortNeedsPremiere && refs != null && best.end - best.start <= cfg.introAnchorBelow
                && absentFromPremiere(target, refs, best, cands, notes)) return null;
        if (best.end - best.start < (head ? cfg.introMin : (best.gates.contains("eof_agree") ? Math.min(cfg.anchorMin, cfg.creditsMin) : cfg.creditsMin))) {
            // Edge trimming can shrink a group below the floor (the ST 8 s logo gates at 12 s,
            // then trims to 8): the floor binds on what would actually be skipped.
            notes.add((head ? "intro" : "credits") + " group " + round(best.start) + "-" + round(best.end) + ": too short after edge trim");
            return null;
        }
        if (!head && cfg.shortCreditsNeed3 && best.end - best.start < cfg.creditsMin && !best.gates.contains("hash")) {
            // Below creditsMin a short span needs a silence edge of its own, or the
            // file-end anchor: with strict-tier support behind the span (the Made in
            // Abyss 10.5 s bed is 0.99 waveform across refs) the anchor also needs
            // same-start evidence (strangerthings e06 starts together to 0.01 s while
            // the bed spreads 0.57 s) or four-episode corroboration (strangerthings
            // e04 8 s tail, refs 4); a span only the loose tier sees (BigBang 12 s,
            // OPM 16 s partial, Gachiakuta 12 s) is admitted on the anchor alone.
            // Hash-tier stings keep their own path (Daredevil 9 s).
            boolean edge = best.gates.contains("start_trough") || best.gates.contains("start_at_trough")
                    || best.gates.contains("end_trough") || best.gates.contains("end_at_trough");
            int strictRefs = 0;
            {
                java.util.Set<Integer> seen = new java.util.HashSet<Integer>();
                double need = 0.5 * (best.end - best.start);
                for (Cand c : cands) {
                    if (c.hash || c.ncc < cfg.nccMin || c.density < cfg.densityMin) continue;
                    if (seen.contains(c.ref)) continue;
                    if (Math.min(c.end, best.end) - Math.max(c.start, best.start) >= need) {
                        seen.add(c.ref);
                        strictRefs++;
                    }
                }
            }
            boolean anchored = best.gates.contains("eof_agree")
                    && (strictRefs < 2 || Math.max(best.spreadStart, best.spreadEnd) <= cfg.edgeTight
                        || best.spreadStart <= cfg.edgeTight || best.refCount >= 4);
            if (!edge && !anchored) {
                notes.add("credits group " + round(best.start) + "-" + round(best.end) + ": short without edge or anchor");
                edgeVeto.add(new double[]{head ? 1.0 : 0.0, best.start, best.end});
                return null;
            }
        }
        if (!head) {
            boolean agree = best.gates.contains("eof_agree");
            if (!agree && target.fileEnd() - best.end > cfg.creditsFromEnd) {
                notes.add("credits group " + round(best.start) + "-" + round(best.end) + ": far from the file end and no file-end agreement");
                return null;
            }
            if (!agree && !best.gates.contains("start_trough") && !best.gates.contains("start_at_trough") && best.end - best.start - cfg.leadInCut >= cfg.creditsMin) {
                best.start += cfg.leadInCut;
                best.gates.add("start_lead_in_cut");
            }
            if (!agree && !best.gates.contains("start_trough") && !best.gates.contains("start_at_trough")
                    && !best.gates.contains("end_trough") && !best.gates.contains("end_at_trough")) {
                // Credits with no silence boundary at either edge and no file-end anchor are not
                // provably credits (shared story montage, tag scenes): abstain. True credits in
                // this corpus always have a start trough (hospital band credits), an end trough,
                // or file-end agreement; the veto fired only on story montages and tag scenes.
                notes.add("credits group " + round(best.start) + "-" + round(best.end) + ": no silence boundary and no file-end anchor");
                return null;
            }
        }
        return best;
    }

    /** File-start zero test for an accepted intro group: some unclipped supporter starts
     * within 2 s of the file start (the audio simply begins there) and still matches at
     * least 5 s past the gated start, so the match is solid over the following seconds.
     * Clipped starts are window-cut, not evidence, and are ignored like in the gate. */
    private static boolean fileStartZero(Segment s, double preSnap) {
        if (s.group == null) return false;
        for (Cand c : s.group) {
            if (c.clipStart || c.start > 2.0 || c.end < preSnap + 5.0) continue;
            return true;
        }
        return false;
    }

    private boolean better(Segment a, Segment b) {
        if (cfg.shortYields && a.type.equals("intro")) {
            // A short shared stretch needs extra evidence even to report (introAnchorBelow); it never outranks a
            // full-length group that passed every gate (D2: a 12 s cue in three references over the 20 s title in two).
            boolean sa = a.end - a.start < cfg.introAnchorBelow, sb = b.end - b.start < cfg.introAnchorBelow;
            if (sa != sb) return sb;
        }
        if (a.refCount != b.refCount) {
            // A decisively longer shared stretch is more evidence than one more agreeing reference
            // (a 10 s distributor logo must not outrank the 59 s title theme it precedes).
            if (cfg.lenPrefer) {
                if (a.end - a.start >= 2 * (b.end - b.start)) return true;
                if (b.end - b.start >= 2 * (a.end - a.start)) return false;
            }
            return a.refCount > b.refCount;
        }
        return a.end - a.start > b.end - b.start;
    }

    /** A clamp candidate lying wholly on one side of a merged slot gap: it cannot judge the merged span. */
    private static boolean oneSided(Cand c, List<double[]> gaps, Segment best) {
        for (double[] g : gaps) {
            if (best.start <= g[0] && best.end >= g[1] && (c.end <= g[0] || c.start >= g[1])) return true;
        }
        return false;
    }

    /** True when the clamper shares no group member's lag-offset (within {@link Config#clampOffTol}):
     * it is the same audio at a shifted alignment, not a shorter cut of the picked span.
     * Fail-safe: null/NaN/empty groups and clampers with no same-reference member return
     * false (allow the clamp). The caller applies this only to independently anchored
     * groups; see finish(). */
    private boolean offDisjoint(Cand[] group, Cand c) {
        if (group == null || c == null || Double.isNaN(c.off)) return false;
        boolean sawSameRef = false;
        for (Cand m : group) {
            if (m == null || m.ref != c.ref || Double.isNaN(m.off)) continue;
            sawSameRef = true;
            if (Math.abs(m.off - c.off) <= cfg.clampOffTol) return false;
        }
        return sawSameRef;
    }

    /** Parts of one title sequence around a slot that differs per episode: same offset to at least two references on both sides. */
    private void merge(Segment best, List<Segment> all, List<double[]> gaps) {
        boolean again = true;
        while (again) {
            again = false;
            for (Segment o : all) {
                if (o == best) continue;
                double gap = o.start >= best.end ? o.start - best.end : best.start - o.end;
                if (gap <= 0 || gap > cfg.slotGap) continue;
                int same = 0;
                for (Cand x : best.group) {
                    for (Cand y : o.group) {
                        if (x.ref == y.ref && Math.abs(x.off - y.off) <= 0.25) {
                            same++;
                            break;
                        }
                    }
                }
                if (same < 2) continue;
                gaps.add(o.start >= best.end
                        ? new double[]{best.end, o.start}
                        : new double[]{o.end, best.start});
                best.start = Math.min(best.start, o.start);
                best.end = Math.max(best.end, o.end);
                best.refCount = Math.min(best.refCount, o.refCount);
                best.nccMin = Math.min(best.nccMin, o.nccMin);
                if (!best.gates.contains("slot_merged")) best.gates.add("slot_merged");
                all.remove(o);
                again = true;
                break;
            }
        }
    }

    /** Runs of low level inside [from, to] of the target's level track, as {start, end}. */
    private List<double[]> troughs(Track t, double from, double to, int thr) {
        List<double[]> out = new ArrayList<>();
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = Math.max(0, (int) ((from - t.offset) / fr)), i1 = Math.min(t.env.length, (int) Math.ceil((to - t.offset) / fr));
        int need = Math.max(1, (int) Math.round(cfg.troughMin / fr));
        for (int i = i0; i < i1; ) {
            if (t.env[i] < thr) {
                i++;
                continue;
            }
            int j = i;
            while (j < i1 && t.env[j] >= thr) j++;
            if (j - i >= need) out.add(new double[]{t.offset + i * fr, t.offset + j * fr});
            i = j;
        }
        return out;
    }

    /** Start of the first 1 s window inside [from, to] whose median level is at or below thr (env is dB below full
     * scale, so at or above the number), or -1. */
    private double dip(Track t, double from, double to, int thr) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int w = (int) Math.round(1.0 / fr);
        int i0 = Math.max(0, (int) ((from - t.offset) / fr)), i1 = Math.min(t.env.length, (int) ((to - t.offset) / fr));
        int[] buf = new int[w];
        for (int i = i0; i + w <= i1; i += 5) {
            for (int j = 0; j < w; j++) buf[j] = t.env[i + j] & 127;
            Arrays.sort(buf);
            if (buf[w / 2] >= thr) return t.offset + i * fr;
        }
        return -1;
    }

    private int medianLevel(Track t, double from, double to) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = Math.max(0, (int) ((from - t.offset) / fr)), i1 = Math.min(t.env.length, (int) ((to - t.offset) / fr));
        int[] h = new int[128];
        for (int i = i0; i < i1; i++) h[t.env[i] & 127]++;
        int half = (i1 - i0) / 2, seen = 0;
        for (int v = 0; v < 128; v++) {
            seen += h[v];
            if (seen > half) return v;
        }
        return 0;
    }

    /** Audio-only edge step. It only moves an edge inward: a song ends in a fade or a gap, and what follows it in a shared stretch is a card or a jingle. */
    private void edges(boolean head, EpisodeFeatures target, List<EpisodeFeatures> refs, Segment seg) {
        Track t = head ? target.head : target.tail;
        if (t == null || t.env == null) return;
        double lo = head ? cfg.introMin : cfg.creditsMin;
        int thr = (int) Math.round(medianLevel(t, seg.start, seg.end) + cfg.troughDepth);
        double span = head ? cfg.trimIntro : cfg.trimCredits;
        List<double[]> near = troughs(t, Math.max(seg.start + lo, seg.end - span), seg.end + 0.5, thr);
        if (!near.isEmpty() && cfg.earlyQuietGate) {
            // An early dip ends the span only when the audio after it is clearly quieter
            // than the span; a pause inside the theme leaves loud audio behind it, so the
            // LAST dip in the window (least harmful cut) is used instead. No dips at all
            // keeps today's dip / noTroughCut path below. Start edge unchanged.
            double origEnd = seg.end;
            int spanMed = medianLevel(t, seg.start, origEnd);
            double chosen = -1;
            for (int k = 0; k < near.size(); k++) {
                double ds = near.get(k)[0], de = near.get(k)[1];
                if (ds >= origEnd) continue;
                int afterMed = (de >= origEnd) ? spanMed : medianLevel(t, de, origEnd);
                if (afterMed >= spanMed + cfg.earlyQuietDb) {
                    chosen = ds;
                    break;
                }
            }
            if (chosen < 0) chosen = near.get(near.size() - 1)[0];
            if (chosen < seg.end) {
                seg.end = chosen;
                seg.gates.add("end_trough");
            } else seg.gates.add("end_at_trough");
        } else if (!near.isEmpty()) {                                  // the earliest one: anything after it is the card or the jingle
            double e = near.get(0)[0];
            if (e < seg.end) {
                seg.end = e;
                seg.gates.add("end_trough");
            } else seg.gates.add("end_at_trough");
        } else if (head && cfg.dipDepth > 0 && dip(t, Math.max(seg.start + lo, seg.end - span), seg.end, (int) Math.round(thr - cfg.troughDepth + cfg.dipDepth)) >= 0) {
            // No silence, but the music fades well below its body before the shared audio ends: the title ended at
            // the fade and the music runs on under the next scene (Crown e02: 14 dB decay 244-247.5 at the picture cut).
            seg.end = dip(t, Math.max(seg.start + lo, seg.end - span), seg.end, (int) Math.round(thr - cfg.troughDepth + cfg.dipDepth));
            seg.gates.add("end_dip");
        } else if (target.fileEnd() - seg.end > 2.5 && seg.end - seg.start - cfg.noTroughCut >= lo) {
            seg.end -= cfg.noTroughCut;
            seg.gates.add("end_unconfirmed");
        }
        List<double[]> first = troughs(t, seg.start - 0.5, Math.min(seg.start + cfg.trimStart, seg.end - lo), thr);
        if (!first.isEmpty()) {                                 // the last one: what precedes it is a logo or a sting
            double b = first.get(first.size() - 1)[1] - 0.1;
            if (b > seg.start) {
                seg.start = b;
                seg.gates.add("start_trough");
            } else seg.gates.add("start_at_trough");
        }
        if (head && t.cenv != null) centreStop(t, refs, seg);
    }

    /** Hard stop at the first sustained centre-fraction step-up inside an intro: post-title
     * dialogue drives C ~7x over score (0.055 theme vs 0.38 dialogue, identical in 3
     * episodes) while the mono mix shows nothing. Regularized relative test on 5 s windows
     * (1.5 s windows ride dialogue pauses and theme swells): fire where the window exceeds
     * max(0.10 floor, 1.5x the segment median) AND 3x the 3 s before it (a level change,
     * not a swell), persisting 3 windows, moving the end only inward. The floor protects
     * zero-centre mixes; the ratio protects vocal themes (documented limit, no regression).
     * Stereo (cenv null) falls back to the trough path above. */
    private void centreStop(Track t, List<EpisodeFeatures> refs, Segment seg) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR; // cenv shares the 20 ms grid
        int i0 = Math.max(0, (int) ((seg.start - t.offset) / fr));
        int i1 = Math.min(t.cenv.length, (int) Math.ceil((Math.min(seg.end + 15.0, t.end()) - t.offset) / fr));
        if (i1 - i0 < 250) return;
        int n = i1 - i0;
        int[] s = new int[n];
        for (int i = 0; i < n; i++) s[i] = t.cenv[i0 + i] & 0xFF;
        Arrays.sort(s);
        double med = s[n / 2] / 127.0;
        double thr = Math.max(0.10, 1.5 * med);
        int win = (int) Math.round(5.0 / fr); // 5 s window median (1.5 s windows ride pauses/swells)
        int step = (int) Math.round(1.0 / fr); // 1 s stride
        int nm = (n - win) / step + 1;
        double[] m = new double[nm];
        int[] w = new int[win];
        for (int i = 0; i < nm; i++) {
            for (int j = 0; j < win; j++) w[j] = t.cenv[i0 + i * step + j] & 0xFF;
            Arrays.sort(w);
            m[i] = w[win / 2] / 127.0;
        }
        int need = 3; // persist 3 windows (~7 s of signal)
        int pre = (int) Math.round(3.0 / fr); // 3 s before the candidate step
        int fire = -1;
        for (int i = 0; i + need <= nm; i++) {
            if (m[i] <= thr) continue;
            int b0 = Math.max(0, i0 + i * step - pre), b1 = i0 + i * step;
            int bn = b1 - b0;
            if (bn < 50) continue;
            int[] b = new int[bn];
            for (int j = 0; j < bn; j++) b[j] = t.cenv[b0 + j] & 0xFF;
            Arrays.sort(b);
            double before = Math.max(0.02, b[bn / 2] / 127.0);
            if (m[i] < 3.0 * before) continue; // a level change, not a swell
            boolean ok = true;
            for (int k = i + 1; k < i + need; k++) {
                if (m[k] <= thr) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                // SP-190: a step the neighbours share (a song whose vocals sit on the centre channel) is followed
                // window by window for as long as the centre stays up; where the sound stops being shared the
                // opening ends (dialogue that begins as the vocals end shows no new step). Then the scan goes on.
                double at0 = t.offset + (i0 + i * step) * fr;
                if (at0 < seg.end && seg.end - at0 >= 1.0 && at0 - seg.start >= cfg.introMin && centreShared(t, refs, seg, at0, at0)) {
                    int jEnd = i;
                    while (jEnd < nm && m[jEnd] > thr) jEnd++; // the end of this raised stretch (5 s medians)
                    // (review 3) a stretch that stays raised to the end of the read sound ends with the opening
                    double raisedEnd = jEnd >= nm ? seg.end : Math.min(seg.end, t.offset + (i0 + jEnd * step) * fr + 2.5);
                    double bad = -1, lastA = at0;
                    for (double a = at0 + 2.0; a + cfg.centreSharedSpan <= raisedEnd; a += 2.0) {
                        lastA = a;
                        if (!centreShared(t, refs, seg, at0, a)) {
                            bad = a;
                            break;
                        }
                    }
                    double last = raisedEnd - cfg.centreSharedSpan; // the window that ends where the raised stretch ends
                    if (bad < 0 && last > lastA + 1e-6 && !centreShared(t, refs, seg, at0, last)) bad = last; // (review 3) not the same window twice
                    if (bad >= 0) {
                        if (bad < seg.end && bad - seg.start >= cfg.introMin) {
                            seg.end = bad;
                            seg.gates.add("centre_stop");
                        }
                        return;
                    }
                    if (!seg.gates.contains("centre_shared")) seg.gates.add("centre_shared"); // (review 3) only a stretch shared to its end
                    i = jEnd;
                    continue;
                }
                fire = i;
                break;
            }
        }
        if (fire < 0) return;
        double at = t.offset + (i0 + fire * step) * fr;
        if (at < seg.end && seg.end - at >= 1.0 && at - seg.start >= cfg.introMin) {
            seg.end = at;
            seg.gates.add("centre_stop");
        }
    }

    /** SP-190: median of the centre channel's share of the sound over [from, to] of the track (0 when too short). */
    private static double cenvMed(Track t, double from, double to) {
        double fr = Track.ENV_SAMPLES / (double) Track.SR;
        int i0 = Math.max(0, (int) ((from - t.offset) / fr)), i1 = Math.min(t.cenv.length, (int) Math.ceil((to - t.offset) / fr));
        if (i1 - i0 < 25) return 0;
        int[] s = new int[i1 - i0];
        for (int i = 0; i < s.length; i++) s[i] = t.cenv[i0 + i] & 0xFF;
        Arrays.sort(s);
        return s[s.length / 2] / 127.0;
    }

    /** SP-190: the rule's floor: the configured value; 0 (off) when the box's debug property debug.oneahead.sp190centre is 0. */
    private double centreSharedFloor() {
        if (!(cfg.centreSharedMin > 0)) return 0;
        try {
            Object v = Class.forName("android.os.SystemProperties").getMethod("get", String.class)
                    .invoke(null, "debug.oneahead.sp190centre");
            return "0".equals(String.valueOf(v).trim()) ? 0 : cfg.centreSharedMin;
        } catch (Throwable notAndroid) {
            return cfg.centreSharedMin;
        }
    }

    /**
     * SP-190: true when the sound of the window [winAt, winAt + span] is shared with at least two neighbour
     * episodes although the centre channel's share has been up since the step at stepAt: a song's vocals on the
     * centre channel, not this episode's dialogue (Fool Night S1E2, a 5.1 copy: three stereo neighbours matched
     * the whole opening 39.6-130.5 and the centre stop cut it to 40.5-59.5; measured on the TV 12-06: share
     * 0.05 -> 0.18 at 59.5, match with each neighbour 0.987 before the step and 0.987 after it).
     * <p>
     * Per neighbour of the group whose stretch spans from 5 s before the step to the end of the window: n0 = the
     * match of the (up to) 10 s before the step, n1 = the match of the window, both on the sound itself at the
     * neighbour's own alignment (Correlator.stats; never the stretch's whole-length score). A 5.1 file is mixed
     * 0.3 (FL+FR) + 0.3 C + 0.05 (BL+BR) (MonoDownsampler): sound that only this episode has on its centre, with
     * the share c above the share c0 from before the step, carries about r = 0.5 (c - c0) / (1 - c) of the rest's
     * energy in the mix, and the match would fall to about n0 / sqrt(1 + r). The window counts as shared with a
     * neighbour only when n0 is at least {@link Config#centreSharedBefore}, n1 has fallen less than half of that
     * and is at least the floor, and {@link Config#centreSharedWindows} of the 0.1 s windows reach the same level.
     * Two different neighbour episodes must pass. The caller asks again for every later window while the centre
     * stays up, so sound that stops being shared ends the opening about where it begins.
     * Limits, from the outside reviews: the share is measured on the full band per 20 ms and the match on a 2 kHz
     * band, so r is an estimate, not a bound (see Config.centreSharedMin for the decision to run it).
     */
    private boolean centreShared(Track t, List<EpisodeFeatures> refs, Segment seg, double stepAt, double winAt) {
        try {
            double floor = centreSharedFloor();
            if (!(floor > 0) || refs == null || seg == null || seg.group == null || t == null || t.cenv == null) return false;
            double w1 = winAt + cfg.centreSharedSpan;
            if (w1 > seg.end + 0.5) return false; // the whole window must lie inside the opening
            double c0 = Math.min(cenvMed(t, Math.max(seg.start, stepAt - 10.0), stepAt), cenvMed(t, Math.max(seg.start, stepAt - 3.0), stepAt));
            double c1 = cenvMed(t, winAt, w1);
            if (c1 >= 0.999) return false;
            double r = 0.5 * Math.max(0.0, c1 - c0) / (1.0 - c1);
            java.util.Set<String> ok = new java.util.HashSet<String>();
            StringBuilder why = new StringBuilder("intro: centre step at=" + round(stepAt) + " window=" + round(winAt) + " share="
                    + String.format(java.util.Locale.ROOT, "%.2f", c0) + "->" + String.format(java.util.Locale.ROOT, "%.2f", c1));
            for (Cand c : seg.group) {
                if (c == null || c.hash || c.xlang) continue;
                if (c.start > stepAt - 5.0 || c.end < w1) continue;
                EpisodeFeatures rf = c.ref >= 0 && c.ref < refs.size() ? refs.get(c.ref) : null;
                Track rt = rf == null ? null : rf.head;
                if (rt == null) continue;
                int k = (int) Math.round((c.off - (t.offset - rt.offset)) * Track.SR);
                double p0 = Math.max(c.start, stepAt - 10.0);
                double n0 = Math.min(1.0, Correlator.stats(t, rt, k, p0 - t.offset, stepAt - t.offset, 0.35)[0]);
                if (!(n0 >= cfg.centreSharedBefore)) {
                    why.append(String.format(java.util.Locale.ROOT, " | ref=%d before=%.3f too-low", c.ref, n0));
                    continue;
                }
                double fallen = n0 / Math.sqrt(1.0 + r);
                double need = Math.max(floor, fallen + 0.5 * (n0 - fallen));
                double[] post = Correlator.stats(t, rt, k, winAt - t.offset, w1 - t.offset, need);
                boolean pass = post[0] >= need && post[1] >= cfg.centreSharedWindows;
                if (pass) ok.add(rf.id == null ? "#" + c.ref : rf.id);
                why.append(String.format(java.util.Locale.ROOT, " | ref=%d before=%.3f after=%.3f need=%.3f windows=%.2f %s",
                        c.ref, n0, post[0], need, post[1], pass ? "shared" : "not-shared"));
            }
            boolean shared = ok.size() >= Math.max(2, cfg.minRefs);
            if (winAt == stepAt || !shared) sp190CentreNote = why.append(shared ? " => shared" : " => stop").toString();
            return shared;
        } catch (RuntimeException bad) {
            return false;
        }
    }

    /** Member-index signature of a supporter set (pool order), for failed-set memory. */
    private static String sigOf(List<Cand> pool, Cand[] group) {
        List<Integer> idx = new ArrayList<Integer>();
        for (Cand c : group) idx.add(pool.indexOf(c));
        Collections.sort(idx);
        return idx.toString();
    }

    /** Best-supported group: most references within refLoose of a seed at both edges, then the longest seed
     * (or the latest-starting seed when the hint pass fits premiere-context titles).
     * Previously failed member sets are skipped (a rejected cluster releases its
     * members for regrouping instead of burying them: YuYu E02). */
    private Cand[] bestGroup(List<Cand> pool, boolean[] used, java.util.Set<String> failed) {
        Cand[] best = null;
        double bestLen = -1, bestStart = -1;
        for (int i = 0; i < pool.size(); i++) {
            if (used[i]) continue;
            Cand s = pool.get(i);
            Map<Integer, Cand> sup = new LinkedHashMap<>();
            for (int j = 0; j < pool.size(); j++) {
                Cand c = pool.get(j);
                if (used[j]) continue;
                double ds = Math.abs(c.start - s.start), de = Math.abs(c.end - s.end);
                boolean both = ds <= cfg.refLoose && de <= cfg.refLoose;
                boolean one = (ds <= cfg.edgeTight || de <= cfg.edgeTight)
                        && Math.min(c.end, s.end) - Math.max(c.start, s.start) >= 0.5 * Math.min(c.len(), s.len());
                // Same segment with shifted edges (CodeGeass E03 ED: edges 3.1-3.4 s apart,
                // lengths within 0.3 s, alignment lag within 0.1 s): tolerance on the
                // lag-consistent offset, not a hard 3.0 s on each edge.
                boolean lag = Math.abs(c.len() - s.len()) <= 1.0 && Math.abs(c.off - s.off) <= 0.5
                        && Math.min(c.end, s.end) - Math.max(c.start, s.start) >= 0.5 * Math.min(c.len(), s.len());
                // A shorter cut of the same song (YuYu E02: E03's 88.8 s span fully inside
                // E04's 199 s span): near-total containment groups them; the gates decide.
                double cov = Math.min(c.end, s.end) - Math.max(c.start, s.start);
                boolean contain = cov >= 0.95 * Math.min(c.len(), s.len());
                if (!both && !one && !lag && !contain) continue;
                Cand have = sup.get(c.ref);
                if (have == null || c.ncc > have.ncc) sup.put(c.ref, c);
            }
            if (failed != null) {
                Cand[] cand = sup.values().toArray(new Cand[0]);
                if (failed.contains(sigOf(pool, cand))) continue;
            }
            if (best == null || sup.size() > best.length
                    || (sup.size() == best.length && (cfg.tieLatest ? s.start > bestStart : s.len() > bestLen))) {
                best = sup.values().toArray(new Cand[0]);
                bestLen = s.len();
                bestStart = s.start;
            }
        }
        return best;
    }

    private static double median(Cand[] g, boolean start) {
        double[] v = new double[g.length];
        for (int i = 0; i < g.length; i++) v[i] = start ? g[i].start : g[i].end;
        Arrays.sort(v);
        return v.length % 2 == 1 ? v[v.length / 2] : 0.5 * (v[v.length / 2 - 1] + v[v.length / 2]);
    }

    /** Every pair of supporters must share the span under the bestGroup join condition.
     * Staggered composites fail (the echo's starts step 0.1/4.8/5.1/9.2 with pairwise gaps;
     * replayed cold opens mix premiere cards, idents and recaps) while true titles pass
     * (hospital's supporters share the title end; Lost/BCS shorts agree on both edges).
     * Window-clipped edges are uninformative on that side and skipped (clipped ends still
     * veto in gate); no new tolerance, no length cliff. */
    private boolean unanimous(Cand[] g) {
        for (int i = 0; i < g.length; i++) for (int j = i + 1; j < g.length; j++) {
            Cand a = g[i], b = g[j];
            double ds = Math.abs(a.start - b.start), de = Math.abs(a.end - b.end);
            boolean both = (a.clipStart || b.clipStart || ds <= cfg.refLoose)
                    && (a.clipEnd || b.clipEnd || de <= cfg.refLoose);
            boolean one = ((a.clipStart || b.clipStart || ds <= cfg.edgeTight)
                    || (a.clipEnd || b.clipEnd || de <= cfg.edgeTight))
                    && Math.min(a.end, b.end) - Math.max(a.start, b.start) >= 0.5 * Math.min(a.len(), b.len());
            if (!both && !one) return false;
        }
        return true;
    }

    /** The largest subset of at least minRefs supporters agreeing on both edges; an outlier that only
     * reaches outside the others (a shorter cut held by one reference, or one a hair past the
     * tolerance) does not make the rest a composite (Made in Abyss E02 intro: E04 extends 5 s
     * past E03/E05, who agree; the floor is minRefs so this runs for 3-candidate groups). */
    private Cand[] innerSubset(Cand[] g) {
        int n = g.length;
        int minKeep = Math.max(2, cfg.minRefs);
        for (int k = 1; n - k >= minKeep; k++) {
            Cand[] best = null;
            double bestScore = -1;
            int m = n - k;
            int[] idx = new int[m];
            for (int i = 0; i < m; i++) idx[i] = i;
            while (true) {
                Cand[] sub = new Cand[m];
                for (int i = 0; i < m; i++) sub[i] = g[idx[i]];
                if (unanimous(sub) || bothEdges(sub, cfg.refLoose)) {
                    double sc = 0;
                    for (Cand c : sub) sc += c.ncc * (c.end - c.start);
                    if (sc > bestScore) { bestScore = sc; best = sub; }
                }
                int p = m - 1;
                while (p >= 0 && idx[p] == n - m + p) p--;
                if (p < 0) break;
                idx[p]++;
                for (int i = p + 1; i < m; i++) idx[i] = idx[i - 1] + 1;
            }
            if (best != null) return best;
        }
        return null;
    }

    /** Inner edges, spreads and end agreements of one group. */
    private static final class Edges {
        double s = Double.NEGATIVE_INFINITY, e = Double.POSITIVE_INFINITY;
        double sMin = Double.POSITIVE_INFINITY, eMax = Double.NEGATIVE_INFINITY;
        int seenS, seenE;
        double nccMin = 1;
        boolean exactAgree;
    }

    private Edges edgesOf(Cand[] g, boolean head) {
        Edges a = new Edges();
        a.exactAgree = !head;
        for (Cand c : g) {
            a.nccMin = Math.min(a.nccMin, c.ncc);
            if (!c.clipStart) {
                a.s = Math.max(a.s, c.start);
                a.sMin = Math.min(a.sMin, c.start);
                a.seenS++;
            }
            if (!c.clipEnd) {
                a.e = Math.min(a.e, c.end);
                a.eMax = Math.max(a.eMax, c.end);
                a.seenE++;
            }
            a.exactAgree &= Math.abs(c.eofTarget - c.eofRef) <= cfg.eofTol;
        }
        return a;
    }

    /** Best unanimous subset of at least minRefs members that all agree on the
     * file-end distance (YuYu E03: E05 recruited via one-sided edge agreement
     * poisons eofAgree although E02+E04 agree; the subset reports instead). */
    private Cand[] eofSubset(Cand[] g) {
        int n = g.length;
        if (n > 12) return null;
        Cand[] best = null;
        double bestScore = -1;
        for (int mask = (1 << n) - 1; mask > 0; mask--) {
            int k = Integer.bitCount(mask);
            if (k < cfg.minRefs || (best != null && k < best.length)) continue;
            Cand[] sub = new Cand[k];
            double score = 0;
            boolean ok = true;
            for (int i = 0, j = 0; i < n; i++) {
                if ((mask & (1 << i)) == 0) continue;
                Cand c = g[i];
                if (!eofOk(false, c)) { ok = false; break; }
                sub[j++] = c;
                score += c.ncc;
            }
            if (!ok || !unanimous(sub)) continue;
            if (best == null || k > best.length || score > bestScore) { best = sub; bestScore = score; }
        }
        return best;
    }

    private Segment gate(boolean head, EpisodeFeatures target, Cand[] g, List<String> notes) {
        String kind = head ? "intro" : "credits";
        if (g.length < cfg.minRefs) {
            notes.add(kind + " group " + round(g[0].start) + "-" + round(g[0].end) + ": only " + g.length + " reference");
            return null;
        }
        // inner intersection; a reference clipped by its analysis window says nothing about that edge.
        // Clipped starts fall back to the innermost observed start (safe side, see below).
        Edges a = edgesOf(g, head);
        // End-of-file agreement is voted only by members that define the reported edges:
        // a container holding a much longer cut (YuYu E02 E04) votes on a different
        // span and must not poison the agreement of the contained members.
        boolean eofAgree = !head;
        if (!head) {
            List<Cand> voters = new ArrayList<>();
            for (Cand c : g) {
                boolean startOff = !c.clipStart && Math.abs(c.start - a.s) > cfg.refLoose;
                boolean endOff = !c.clipEnd && Math.abs(c.end - a.e) > cfg.refLoose;
                if (c.clipStart || c.clipEnd || !startOff || !endOff) voters.add(c);
            }
            if (voters.isEmpty()) for (Cand c : g) voters.add(c);
            eofAgree = true;
            for (Cand c : voters) eofAgree &= eofOk(head, c);
            // A recruited outlier must not poison a agreeing subset (YuYu E03 E05):
            // evaluate the agreement on the best subset instead.
            if (!eofAgree) {
                Cand[] sub = eofSubset(g);
                if (sub != null) {
                    notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": "
                            + (g.length - sub.length) + " eof dissent dropped");
                    g = sub;
                    a = edgesOf(g, head);
                    eofAgree = true;
                }
            }
        }
        // Finales need the exact file-end distance (a preview-shifted agreement is still a
        // shift: Ghost Hound e22 runs the ending song over the last scene, so finale
        // credits must end where the season's do).
        boolean exactAgree = a.exactAgree;
        boolean edgeClipped = false;
        if (a.seenS < cfg.minRefs || a.seenE < cfg.minRefs) {
            // A window-clipped start hides the true start on the safe side: the observed
            // position is window-cut, so the innermost observed start can only under-cover.
            // Count clipped starts only for EOF-anchored credits groups (all refs agree on the
            // file-end distance, so the extent is fixed): BigBang-type stings and window-cut
            // clean credits. Unanchored clipped starts say nothing (a genuinely agreeing but
            // early start would report a wrong). A clipped end still vetoes: the match continues
            // past the window, so the segment's true extent is unknown.
            if (!head && eofAgree) for (Cand c : g) {
                if (c.clipStart) {
                    a.s = Math.max(a.s, c.start);
                    a.sMin = Math.min(a.sMin, c.start);
                    a.seenS++;
                    edgeClipped = true;
                }
            }
        }
        if (a.seenS < cfg.minRefs || a.seenE < cfg.minRefs) {
            StringBuilder ms = new StringBuilder();
            for (Cand c : g) ms.append(" [r").append(c.ref).append(" ").append(round(c.start)).append("-").append(round(c.end)).append(c.clipStart ? "S" : "").append(c.clipEnd ? "E" : "").append("]");
            notes.add(kind + " group " + round(g[0].start) + "-" + round(g[0].end) + ": clipped" + ms);
            return null;
        }
        double len = a.e - a.s;
        // EOF-anchored credits groups (all refs agree on the file-end distance) may be as
        // short as anchorMin: the end-of-file anchor collapses the trial count, so the H0
        // floor applies. Unanchored groups keep the full minima.
        double lo = head ? cfg.introMin : (eofAgree ? Math.min(cfg.anchorMin, cfg.creditsMin) : cfg.creditsMin);
        double hi = head ? cfg.introMax : cfg.creditsMax;
        if (len < lo && !head && eofAgree && cfg.dropInnerCredits) {
            // File-end-anchored credits where some references hold a shorter cut of the closing song (Big Bang e05:
            // three references to 1235.1, two to 1229.0, all at their own file-end distance): the subset that agrees on
            // both edges reports, as for intros; the dissenters must lie inside it.
            Cand[] sub = innerSubset(g);
            if (sub != null) {
                notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": " + (g.length - sub.length) + " inner dissent dropped");
                return gate(head, target, sub, notes);
            }
        }
        if (len < lo || len > hi) {
            notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": length");
            return null;
        }
        if (head && !unanimous(g) && cfg.dropInner) {
            Cand[] sub = innerSubset(g);
            if (sub != null) {
                notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": " + (g.length - sub.length) + " inner dissent dropped");
                return gate(head, target, sub, notes);
            }
        }
        if (head && !unanimous(g)) {
            // A shared span means every pair of supporters shares it: staggered composites
            // (the in-score echo, replayed cold opens) fail this while true titles pass, with
            // no length cliff and no new tolerance (reuses the join condition).
            notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": composite");
            return null;
        }
        double fileEnd = target.fileEnd();
        if (head ? a.s > 0.6 * fileEnd : a.s < 0.5 * fileEnd) {
            notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": position");
            return null;
        }
        Segment seg = new Segment();
        seg.type = kind;
        seg.start = a.s;
        seg.end = a.e;
        seg.refCount = g.length;
        seg.group = g;
        seg.nccMin = a.nccMin;
        seg.spreadStart = a.s - a.sMin;
        seg.spreadEnd = a.eMax - a.e;
        seg.gates.addAll(Arrays.asList("refs", "ncc", "density", "length", "position", "not_clipped"));
        if (edgeClipped) seg.gates.add("edge_clipped");
        double conf = 0.55 + 0.20 * Math.min(1, Math.max(0, (a.nccMin - 0.90) / 0.08));
        if (g.length >= 3) conf += 0.10;
        if (Math.max(seg.spreadStart, seg.spreadEnd) <= 0.25) {
            conf += 0.10;
            seg.gates.add("tight");
        }
        if (eofAgree) seg.gates.add("eof_agree");
        if (target.finale) {
            // finales run the ending song over the last scene (Ghost Hound e22): credits must end where the season's do
            if (!head && !a.exactAgree) {
                notes.add(kind + " group " + round(a.s) + "-" + round(a.e) + ": finale without file-end agreement");
                return null;
            }
            conf -= 0.15;
            seg.gates.add("finale");
        }
        seg.confidence = Math.min(0.99, Math.max(0, conf));
        return seg;
    }

    /** SP-190 (logging only): the ten longest opening stretches that passed the score floors, as notes
     * 'intro: pool ref= lag= span= ncc= clip=' ('S'/'E' = runs into the start/end of what was read). Numbers only;
     * a line already noted (the grouping runs more than once) is not repeated. */
    private static void sp190Pool(List<Cand> pool, List<String> notes) {
        if (pool == null || notes == null) return;
        List<Cand> by = new ArrayList<>(pool);
        java.util.Collections.sort(by, new java.util.Comparator<Cand>() {
            @Override
            public int compare(Cand x, Cand y) {
                return Double.compare(y.len(), x.len());
            }
        });
        for (int i = 0; i < by.size() && i < 10; i++) {
            Cand c = by.get(i);
            String line = "intro: pool ref=" + c.ref + " lag=" + round(c.off) + " span=" + round(c.start) + "-" + round(c.end)
                    + " ncc=" + String.format(java.util.Locale.ROOT, "%.3f", c.ncc) + " clip=" + (c.clipStart ? "S" : "-")
                    + (c.clipEnd ? "E" : "-") + (c.anchor ? " anchor" : "") + (c.hash ? " hash" : "");
            if (!notes.contains(line)) notes.add(line);
        }
    }

    private static String round(double v) {
        return String.format(java.util.Locale.ROOT, "%.1f", v);
    }
}
