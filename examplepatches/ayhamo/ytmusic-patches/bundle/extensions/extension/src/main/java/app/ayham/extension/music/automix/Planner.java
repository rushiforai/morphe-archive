package app.ayham.extension.music.automix;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The YT Music Extension's automix planner (src/automix/automix.js: plan, filterMix, fallback,
 * the AutoDJ v2 additions, planLoopMix and loopSchedule), ported line by line. Times are song
 * seconds. Pure Java: it runs the same on a desktop JVM, where it is checked against automix.js.
 */
public final class Planner {
    private Planner() {
    }

    /** The extension's automix settings. */
    public static final class Settings {
        /** 0: Auto; else "Up to N bars". */
        public int bars;
        /** bars is a length the user picked for this pair: played as picked, whatever move plays it (editor.md §6). */
        public boolean userBars;
        /**
         * The mixes heard lately are left out (an effect heard twice running stays allowed): Best Mix
         * plans a whole queue, and the same queue has to score the same on every press.
         */
        public boolean noHistory;
    }

    /** An anchor's kind (change, outro, end, downbeat), its second, its score, and the mix-out it gives. */
    public static final class Anchor {
        public String kind;
        public double sec, score, mixOut;
    }

    /**
     * Echo out: [beats] repeats, a delay of [delaySec] with [feedback], the dry sound cut in [cutSec].
     * In the next song's beat (echoOnNext): fed from [fromSec] before the catch for [feedSec], held back
     * [preSec]; NaN: the playing song's last beat, in its own beat.
     */
    public static final class Echo {
        public double beats, delaySec, feedback, cutSec, fromSec = Double.NaN, preSec = Double.NaN, feedSec = Double.NaN;
    }

    /** Sung spans of each song from synced lyrics ([start, end] seconds), or null: the vocal mask. */
    public static final class Sung {
        public double[][] out, in;
    }

    public static final class Plan implements Cloneable {
        public String style;            // blend | filter | crossfade | loop
        public boolean fallback;
        /** The phone, a fallback: Morphe's crossfade is off, so the song plays to its end and the next one starts. */
        boolean noFade;
        /** A saved mix planned before both songs were analysed (editor.md §6): planned again once they are. */
        public boolean unanalysed;
        public String reason;
        /** The editor's preset whose curves replaced the planner's (editor.md §9), or null. */
        public String preset;
        /** What an override asked for that the planner would have refused or had to move (editor.md §6). */
        public List<String> warnings;
        /** The mix-in was placed in the editor: Automix v2's kick lock leaves it (editor.md §6). */
        public boolean windowIn;
        /** Automix v2's hand-over (the boundary switch) or beatless bridge, both crossfades. */
        public boolean handoff, bridge;
        /** A hand-over as radio does it (segue): the next song at full level from its first sound, 0.6 to 3 s long ([leadSec] longer). */
        public boolean segue;
        /** A segue into a quiet opening: the playing song stays at full level this long (mix seconds), then fades; 0: fades from the start. */
        public double leadSec;
        /** How far B's measured beats lie from A's inside the blend (seconds of B), past the kick lock's own reach: it tries that start too; 0: near enough, or not sure. */
        public double beatShift;
        /** How far B's measured beats lie from A's inside the blend (seconds of B) where they are steadily 40 to 120 ms apart: for the kick lock when the kicks can't be compared; 0: not so. */
        public double beatGap;
        /** The fallback ladder's shape: dropin | muffle, or null. */
        public String shape;
        public double muffleLead = Double.NaN;
        public double subBassContrast = Double.NaN, swapAt = Double.NaN;
        public String swapMoved;
        public Glide glide;
        public Harmonic harmonic;
        public Trim trim;
        public double clash;
        public String vocalsBy, keyClash;
        /** Where the search put Auto's own blend, or null. */
        BlendSearch.Spot spot;
        public double mixOutTrackTime, durationSec, mixInTrackTime;
        /** B's late entry (mix-file.md rule 2, plan.schema.json): silent and unstarted this long into the mix, then from mixInTrackTime; 0: with the mix. */
        public double inDelaySec;
        /**
         * B's cue jumps inside the mix (mix-file.md rule 2, plan.schema.json cuesIn): {mix second, B's
         * song second, loop length?}, the last without a loop; only on a plain blend or crossfade; null: B plays straight on.
         */
        public double[][] cuesIn;
        /**
         * A's cue jumps (plan.schema.json cuesOut): {mix second, A's song second, loop length?}, the first
         * from 0 s on, the last may loop to the mix's end. From the first on they replace the Looping lane.
         */
        public double[][] cuesOut;
        /** What Automix v2's own blend took from the editor's tools (versions.md "Auto's tools", plan.schema.json tools), or null. */
        public Tools tools;
        public double rate = 1, outRate = 1;
        /** Sync's glide back after the blend, B's rate change a second (editor.md §4, plan.schema.json); 0: Mix's own 1%. */
        public double glideBackPerSec;
        /** The beat a drawing's x counts in, in mix seconds (editor.md §10 rule 4); 0 when no drawing was read. */
        public double drawBeatSec;
        public int rampBeats;
        public double rampSongSec, beatSec = Double.NaN;
        /** The Looping lane (editor.md §13): A's seconds looped from mixOutTrackTime, 0: none. */
        public double loopSec;
        /** Each song's playlist speed (spotify-mixes.md rule 10, plan.schema.json), NaN: none. */
        public double speedOut = Double.NaN, speedIn = Double.NaN;
        public int bars;
        public double barSec, bpm = Double.NaN, outBpm = Double.NaN, inBpm = Double.NaN;
        public LoopPlan loop;
        /** What each deck does over the transition (spec/automix/plan.schema.json "curves"). */
        public Curves curves;
        /** Automix v2's kick lock applied to mixInTrackTime, or null. */
        public KickLock.Result kick;
        /** Where Automix v2 placed its own blend, filter mix or echo out (versions.md "Where the blend sits"), or null. */
        public Anchor anchor;
        /** The echo out's delay line (shape "echo"; editor.md §5), or null. */
        public Echo echo;

        /** A shallow copy (the kick lock moves the copy's cue). */
        public Plan copy() {
            try {
                return (Plan) clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        @Override
        public String toString() {
            if (loop != null) return loop.toString();
            StringBuilder b = new StringBuilder();
            b.append(String.format(Locale.US, "%s from %.2f s for %.2f s", style, mixOutTrackTime, durationSec));
            if (!style.equals("crossfade")) b.append(String.format(Locale.US, ", %d bars at %.1f BPM", bars, bpm));
            b.append(String.format(Locale.US, ", next song from %.2f s at x%.3f", mixInTrackTime, rate));
            if (inDelaySec > 0) b.append(String.format(Locale.US, ", %.2f s into the mix", inDelaySec));
            if (cuesIn != null) b.append(", B's cue jumps ").append(MixOverride.cueText(cuesIn, "B"));
            if (cuesOut != null) b.append(", A's cue jumps ").append(MixOverride.cueText(cuesOut, "A"));
            if (!Double.isNaN(speedOut)) b.append(String.format(Locale.US, ", playlist speeds x%.5f / x%.5f", speedOut, speedIn));
            else if (outRate > 1.0001) b.append(String.format(Locale.US, ", playing song up to x%.4f over %d beats", outRate, rampBeats));
            if (shape != null) b.append(", ").append(shape);
            if (echo != null) b.append(String.format(Locale.US, " (%.1f repeats, delay %.3f s, feedback %.2f)", echo.beats, echo.delaySec, echo.feedback));
            if (anchor != null) b.append(String.format(Locale.US, ", anchored on the %s at %.2f s (score %.3f)", anchor.kind, anchor.sec, anchor.score));
            // (a build-up moves the entry: the search's numbers aren't what plays then)
            if (spot != null && Math.abs(spot.mixIn - mixInTrackTime) < 0.2) b.append(", ").append(spot);
            if (glide != null) b.append(String.format(Locale.US, ", glide x%.4f over %d beats", glide.q, glide.beats));
            if (trim != null && (trim.outDb != 0 || trim.inDb != 0)) b.append(String.format(Locale.US, ", trim out %.1f / in %.1f dB", trim.outDb, trim.inDb));
            if (reason != null) b.append(" (").append(reason).append(')');
            if (tools != null) {
                b.append(" [Auto's tools: ").append(String.join(", ", tools.moves)).append(" (").append(String.join("; ", tools.why)).append(")]");
            } else if (preset != null || warnings != null) {
                b.append(" [editor: ").append(preset != null ? preset : "auto");
                if (warnings != null) for (String w : warnings) b.append("; ").append(w);
                b.append(']');
            }
            if (!style.equals("crossfade")) {
                b.append(String.format(Locale.US, " [AutoDJ: both sing %d%%", Math.round(clash * 100)));
                if (vocalsBy != null) b.append(" (").append(vocalsBy).append(')');
                if (keyClash != null) b.append("; keys clash (").append(keyClash).append(')');
                b.append(']');
            }
            return b.toString();
        }
    }

    // ───────── grid (upstream engine/grid.ts) ─────────
    static final int BEATS_PER_BAR = 4;
    static final int BEATS_PER_PHRASE = 32;

    static final class Grid {
        double beatSec, barSec, phraseSec, downbeatSec, bpm;
    }

    static Grid gridOf(Analysis a) {
        if (a == null || !(a.bpm > 0) || !(a.beatIntervalSec > 0) || Double.isNaN(a.firstDownbeatSec)) return null;
        Grid g = new Grid();
        g.beatSec = a.beatIntervalSec;
        g.barSec = g.beatSec * BEATS_PER_BAR;
        g.phraseSec = g.beatSec * BEATS_PER_PHRASE;
        g.downbeatSec = a.firstDownbeatSec;
        g.bpm = a.bpm;
        return g;
    }

    /** The analysis as the outgoing side sees it: its grid fields swapped for the tail grid. */
    public static Analysis asOutgoing(Analysis a) {
        if (!a.tailGridKnown) return a;
        Analysis o = a.copy();
        Analysis.LocalGrid t = a.tailGrid;
        if (t != null) {
            o.bpm = t.bpm;
            o.beatIntervalSec = t.beatIntervalSec;
            o.firstDownbeatSec = t.firstDownbeatSec;
            o.gridConfidence = t.gridConfidence;
        } else {
            o.beatIntervalSec = Double.NaN;
            o.firstDownbeatSec = Double.NaN;
            o.gridConfidence = 0;
        }
        return o;
    }

    static double phraseAtOrAfter(Grid g, double t) {
        return g.downbeatSec + Math.ceil((t - g.downbeatSec) / g.phraseSec) * g.phraseSec;
    }

    static double downbeatAtOrAfter(Grid g, double t) {
        return g.downbeatSec + Math.ceil((t - g.downbeatSec) / g.barSec) * g.barSec;
    }

    static double downbeatAtOrBefore(Grid g, double t) {
        return g.downbeatSec + Math.floor((t - g.downbeatSec) / g.barSec) * g.barSec;
    }

    static double naturalMixOut(Grid g, Analysis cur, double dur) {
        return downbeatAtOrBefore(g, cur.durationSec - g.barSec - dur);
    }

    // ───────── Auto blend length (upstream phone, TransitionPlanner.kt) ─────────
    static final int[] AUTO_BAR_CHOICES = {16, 8, 4};
    static final int AUTO_BEATS = 16;
    static final double AUTO_MAX_SEC = 12, AUTO_CALM_MAX_SEC = 16, AUTO_FILTER_MAX_SEC = 8;
    static final double CALM_ENERGY = 0.7;
    static final int ENERGY_WINDOW_BEATS = 8;
    static final double MAX_NEXT_SHARE = 0.4;

    /** The song's energy over [from, to] as a share of its mean; NaN: no curve. */
    static double energyShare(Analysis a, double from, double to) {
        double[] c = a == null ? null : a.energyCurve;
        if (c == null || c.length == 0 || !(a.durationSec > 0) || !(a.energy > 0)) return Double.NaN;
        double w = a.durationSec / c.length;
        int i0 = (int) Math.max(0, Math.min(c.length - 1, Math.floor(from / w)));
        int i1 = (int) Math.max(i0, Math.min(c.length - 1, Math.floor(Math.max(from, to - 1e-6) / w)));
        double sum = 0;
        for (int i = i0; i <= i1; i++) sum += c[i];
        return sum / (i1 - i0 + 1) / a.energy;
    }

    /** A long intro: 16 of B's bars or more. A picked preset with no length of its own plays twice as long over one (the caps 12 s -> 16 s, 16 s -> 32 s). */
    static final int LONG_INTRO_BARS = 16;
    static final double LONG_MAX_SEC = 16, LONG_CALM_MAX_SEC = 32;

    static int autoBars(Analysis cur, Analysis next, Grid g, double entrySec, boolean filter, boolean picked) {
        double window = ENERGY_WINDOW_BEATS * g.beatSec;
        double exit = cur.durationSec - g.barSec;
        double out = energyShare(cur, exit - window, exit);
        double into = energyShare(next, entrySec, entrySec + window);
        boolean calm = !Double.isNaN(out) && !Double.isNaN(into) && out < CALM_ENERGY && into < CALM_ENERGY;
        double inBar = next.beatIntervalSec > 0 ? next.beatIntervalSec * 4 : 0;
        boolean longIntro = picked && !filter && inBar > 0 && next.introEndSec > 0 && next.introEndSec - entrySec >= LONG_INTRO_BARS * inBar - 1e-6;
        int beats = AUTO_BEATS * (calm ? 2 : 1) * (longIntro ? 2 : 1);
        double cap = Math.min(Math.min(beats * g.beatSec, filter ? AUTO_FILTER_MAX_SEC
                        : longIntro ? (calm ? LONG_CALM_MAX_SEC : LONG_MAX_SEC) : calm ? AUTO_CALM_MAX_SEC : AUTO_MAX_SEC),
                next.durationSec > 0 ? next.durationSec * MAX_NEXT_SHARE : Double.POSITIVE_INFINITY);
        for (int b : AUTO_BAR_CHOICES) if (b * g.barSec <= cap + 1e-6) return b;
        return AUTO_BAR_CHOICES[AUTO_BAR_CHOICES.length - 1];
    }

    static int filterBars(Settings s, Analysis cur, Analysis next, Grid g, Grid toGrid) {
        return s.bars <= 0 ? autoBars(cur, next, g, toGrid != null ? toGrid.downbeatSec : 0, true, false) : s.bars;
    }

    // ───────── transition planner (upstream engine/transition-scheduler.ts) ─────────
    static final double MIN_GRID_CONFIDENCE = 0.2;
    public static final double TEMPO_STEP_PER_BEAT = 0.0075;
    /** Sync's glide back after the window, a rate a second (Spotify's, measured 2026-12-08: about 0.5%). */
    static final double SYNC_BACK_PER_SEC = 0.005;
    static final int FILTER_MAX_BARS = 8;

    /** The length picked for the pair being planned, in bars (automix.js pinnedBars); 0: none. */
    private static final ThreadLocal<Integer> PINNED = ThreadLocal.withInitial(() -> 0);
    /** A's playlist speed while the pair is planned (automix.js planSpeed.out, spotify-mixes.md rule 10); 1: none. */
    private static final ThreadLocal<Double> SPEED_OUT = ThreadLocal.withInitial(() -> 1.0);
    /** B's, while a plan is worked out. */
    private static final ThreadLocal<Double> SPEED_IN = ThreadLocal.withInitial(() -> 1.0);

    /**
     * A length picked (editor.md §6 "A length picked is kept", ruled 2026-11-26 [all]): whichever move
     * Automix picks plays at it. In seconds of A: its bars on A's end grid, else on A's own tempo; NaN
     * with no length picked, or for a song with no tempo at all (then the move keeps its own length).
     */
    static double pinnedSec(int bars, Analysis a) {
        if (bars <= 0 || a == null) return Double.NaN;
        Grid g = gridOf(asOutgoing(a));
        double bar = g != null && g.barSec > 0 ? g.barSec : a.beatIntervalSec > 0 ? a.beatIntervalSec * 4 : 0;
        return bar > 0 ? bars * bar : Double.NaN;
    }

    /**
     * The length picked as it plays: A's bars pass faster at A's playlist speed, N bars lasting N × 4
     * beats ÷ speedOut s (spotify-mixes.md rule 10, 2026-12-14), with or without beat match.
     */
    private static double pinnedSec(Analysis a) {
        return pinnedSec(PINNED.get(), a) / SPEED_OUT.get();
    }
    static final double FALLBACK_SEC = 12;

    static int effectiveBlendBars(int requested, double fromConf, double toConf) {
        double conf = Math.min(fromConf, toConf);
        if (conf >= 0.6) return requested;
        if (conf >= 0.45) return Math.min(requested, 8);
        return Math.min(requested, 4);
    }

    static double foldRate(double raw) {
        double best = raw;
        for (double r : new double[]{raw / 2, raw * 2}) if (Math.abs(r - 1) < Math.abs(best - 1)) best = r;
        return best;
    }

    static Analysis stub(String id, double durationSec) {
        Analysis a = new Analysis();
        a.fileKey = id;
        a.durationSec = durationSec;
        a.gridConfidence = 0;
        a.energy = 0.5;
        a.energyCurve = new double[0];
        a.stub = true;
        a.tailGridKnown = false;
        return a;
    }

    /**
     * The blend from the playing song into the next. from, to: analyses (null: not analysed yet);
     * durationSec: the playing song's length as the player reports it; pos: where it is now;
     * earliest: the first song time the blend can start.
     */
    public static Plan plan(Settings s, String fromId, String toId, Analysis from, Analysis to, double durationSec,
                            double pos, double earliest, Sung sung) {
        return plan(s, fromId, toId, from, to, durationSec, pos, earliest, sung, null);
    }

    /**
     * With the editor's override for this pair (editor.md §9; a pick from before the editor is
     * migrated as it's read). Its length comes before the setting; a preset other than Auto
     * replaces the plan's gain, shelves and filters, and the planner's tempo stays.
     */
    public static Plan plan(Settings s, String fromId, String toId, Analysis from, Analysis to, double durationSec,
                            double pos, double earliest, Sung sung, MixOverride ov) {
        return plan(s, fromId, toId, from, to, durationSec, pos, earliest, sung, ov, 1, 1);
    }

    /**
     * With each song's playlist speed (spotify-mixes.md rule 10, MixOverride.songSpeed): either one
     * off x1 and the blend plays A at speedOut and B at speedIn, no ramp or glide; a filter mix or
     * fade plays B at speedIn.
     */
    public static Plan plan(Settings s, String fromId, String toId, Analysis from, Analysis to, double durationSec,
                            double pos, double earliest, Sung sung, MixOverride ov, double speedOut, double speedIn) {
        final Settings asked = s;
        final MixOverride saved = ov;
        double sOut = speedOut > 0 ? speedOut : 1, sIn = speedIn > 0 ? speedIn : 1;
        double[] sp = Math.abs(sOut - 1) >= 1e-4 || Math.abs(sIn - 1) >= 1e-4 ? new double[]{sOut, sIn} : null;
        List<String> notes = new ArrayList<>();
        // a preset no longer offered plays as Automatic, and says so (editor.md §6)
        if (ov != null && ov.retiredPreset != null) {
            notes.add("the preset \"" + ov.retiredPreset + "\" is no longer offered: Automatic plays");
        }
        // beats counted on another app's grid at half or double time: on this one's (mix-file.md rule 4)
        if (ov != null && ov.gridBpm > 0) {
            Grid fg = from != null ? gridOf(asOutgoing(from)) : null;
            MixOverride.Fold f = MixOverride.fold(ov, fg != null ? fg.bpm : Double.NaN);
            if (f.note != null) notes.add(f.note);
            ov = f.ov;
        }
        // an imported mix beat-matches as Sync unless its file says otherwise (mix-file.md rule 6)
        if (ov != null && ov.beatMatch == null && !"auto".equals(ov.beatMatchOf())) {
            ov = ov.copy();
            ov.beatMatch = ov.beatMatchOf();
        }
        // a length the user picked is played as picked: only the songs' ends bound it (editor.md §6, only Automix has rules)
        int pinned = ov != null ? ov.pinnedBars() : 0;
        if (pinned > 0) {
            Settings p = new Settings();
            p.bars = pinned;
            p.userBars = true;
            p.noHistory = s.noHistory;
            s = p;
        }
        List<String> warnings = new ArrayList<>(notes);
        Integer pinnedBefore = PINNED.get();
        Double speedBefore = SPEED_OUT.get(), speedInBefore = SPEED_IN.get();
        PINNED.set(pinned);
        SPEED_OUT.set(sp != null ? sp[0] : 1.0);
        SPEED_IN.set(sp != null ? sp[1] : 1.0);
        Plan p;
        try {
            p = planFor(s, fromId, toId, from, to, durationSec, pos, earliest, sung, ov, warnings, sp);
        } finally {
            PINNED.set(pinnedBefore);
            SPEED_OUT.set(speedBefore);
            SPEED_IN.set(speedInBefore);
        }
        // a saved build-up whose window isn't the one played (its mix-out has passed, another tempo or speed): its roll
        // and chops would miss the beat and the drop, so Auto plans the pair again (editor.md §7, automix.js rollFits)
        if (from != null && to != null && ov != null && !ov.loop() && RollEdit.isRoll(ov.cuesOut) && !RollEdit.fits(ov, p)) {
            MixOverride rest = saved.copy();
            RollEdit.toAuto(rest);
            Plan again = plan(asked, fromId, toId, from, to, durationSec, pos, earliest, sung, rest, speedOut, speedIn);
            note(again, "the saved build-up doesn't fit here any more: Auto's mix instead");
            return again;
        }
        // each song's speed: A plays at its own from before the mix (the blend's outRate is it), B at its own
        if (sp != null) {
            p.speedOut = sp[0];
            p.speedIn = sp[1];
            // (a filter mix or fade: B at its speed, and A on at its own on our deck)
            // (an echo out is a blend in name only: no beat match, each song at its own speed)
            if (!"blend".equals(p.style) || "echo".equals(p.shape)) {
                p.rate = sp[1];
                p.outRate = sp[0];
            }
        }
        // B's late entry, set before the curves so A's trim follows B's heard rise (mix-file.md rule 2,
        // automix.js plan, extension audit 2026-11-27 M1); its warnings still go last
        List<String> lateNotes = null;
        if (ov != null && !ov.loop()) {
            List<String> before = p.warnings;
            p.warnings = null;
            lateEntry(p, ov);
            cueJumps(p, ov);
            lateNotes = p.warnings;
            p.warnings = before;
        }
        p.curves = Curves.blend(p);
        // a length picked is kept whatever the move (editor.md §6); only a song with no tempo can't take it
        if (ov != null && ov.bars > 0 && !ov.loop() && warnings.size() == notes.size()
                && Double.isNaN(pinnedSec(pinned, from)) && (p.handoff || p.bridge || p.fallback))
            warnings.add(ov.bars + " bars not used: " + (p.reason != null ? p.reason : "a plain fade here") + " (no tempo for this song)");
        if (ov != null && !ov.loop()) {
            // (a mix file's cue jumps alone move a song too: audit B3-02)
            if (ov.out != null || ov.in != null || (p.cuesIn != null && p.cuesIn.length > 0) || p.cuesOut != null) {
                String u = undecoded(p, from, to);
                if (u != null) warnings.add(u);
            }
            // (said, not dropped in silence: no mix until both songs are analysed)
            if (p.fallback && (from == null || to == null) && ov.preset != null && !ov.preset.equals("auto") && !ov.noTransition())
                warnings.add("a song not analysed in time: the saved mix can't play");
            if (!warnings.isEmpty()) p.warnings = warnings;
            if (ov.in != null && "blend".equals(p.style)) p.windowIn = true; // placed by the user: the kick lock leaves it
            boolean both = from != null && to != null;
            // a drawing's beats (editor.md §10 rule 4): the mix's beat of A, its glide steps; with no beat match, A's own beat
            boolean matched = !p.style.equals("crossfade") && p.barSec > 0;
            // (a saved mix's beats on its file's tempo: the same seconds as its length, overlap; editor.md §6, ruled 2026-12-08 [all])
            Grid aGrid = matched || from == null || ov.gridBpm > 0 ? null : gridOf(asOutgoing(from));
            // (without beat match A's own beat, in its song seconds, passes faster at A's playlist speed: the
            // mix's beat is that over the speed, as the length is; spotify-mixes.md rule 10, 2026-12-14)
            double sOutPlay = sp != null ? sp[0] : 1;
            double songBeat = ov.gridBpm > 0 ? 60 / ov.gridBpm : aGrid != null && aGrid.beatSec > 0 ? aGrid.beatSec : 0.5;
            double drawBeat = matched ? p.barSec / 4 : songBeat / sOutPlay;
            if (!matched) p.drawBeatSec = drawBeat;   // (plan.schema.json: only without beat match)
            Curves pc = !(p.fallback && !both) ? MixOverride.presetCurves(ov, p.durationSec, p.style.equals("crossfade") ? Double.NaN : p.beatSec,
                    drawBeat, matched ? p.glide : null) : null;
            if (pc != null) {
                // the preset's gain, shelves and filters; the planner's tempo stays
                if (p.curves.out.containsKey("rate")) pc.out.put("rate", p.curves.out.get("rate"));
                if (p.curves.in.containsKey("rate")) pc.in.put("rate", p.curves.in.get("rate"));
                p.curves = pc;
                p.preset = ov.preset;
                // the Looping lane (editor.md §13): N of A's beats, in A's song seconds (with no beat match
                // the drawing's beat back at A's own speed: the file's tempo, else A's grid)
                if (pc.loopBeats > 0) {
                    Grid g = p.beatSec > 0 || from == null ? null : gridOf(asOutgoing(from));
                    double own = ov.gridBpm > 0 ? 60 / ov.gridBpm : g != null && g.beatSec > 0 ? g.beatSec : 0.5;
                    p.loopSec = pc.loopBeats * (p.beatSec > 0 ? p.beatSec : own);
                }
                // the phone: Morphe's crossfade can't play a preset, our decks can
                if (both) p.fallback = false;
            }
            if (lateNotes != null) for (String w : lateNotes) note(p, w);
        }
        // Auto's tools (versions.md "Auto's tools" rule 1): Automix v2's own plain blend, nothing of the
        // editor picked but a length
        boolean own = from != null && to != null && (ov == null || (!ov.forced() && ov.family == null
                && (ov.preset == null || "auto".equals(ov.preset)) && (ov.beatMatch == null || "auto".equals(ov.beatMatch))
                && (ov.cuesIn == null || ov.cuesIn.length == 0) && (ov.cuesOut == null || ov.cuesOut.length == 0) && !(ov.in != null && ov.in.delaySec > 0)));
        if (own && "blend".equals(p.style) && p.shape == null && !p.fallback && !p.handoff && !p.bridge && !p.unanalysed
                && p.preset == null && p.cuesIn == null && p.cuesOut == null && !(p.inDelaySec > 0) && p.curves != null) {
            Analysis f = from.copy();
            f.durationSec = durationSec;
            Analysis cur = asOutgoing(f);
            Picks t = autoTools(p, cur, to, carved(sung, cur, to), !s.noHistory);
            if (t != null) applyTools(p, t);
        }
        // (after the tools: a build-up moves the next song's start)
        p.beatShift = beatShift(p, from, to);
        p.beatGap = beatGap(p, from, to);
        return p;
    }

    // ───────── Auto's tools (versions.md "Auto's tools", the user 2026-12-15: "auto should use all new tools") ─────────
    // Automix v2's own plain blend takes the editor's tools where the pair fits them: one lane move (a
    // preset's lanes), an Effects tail, the Looping lane, a cue of B to its hook (automix.js autoTools).
    static final double TOOL_UNSUNG = 0.3, TOOL_B_SUNG = 0.5, TOOL_BEAT = 0.3, TOOL_KEYS = 0.65, TOOL_CUE_GRID = 0.6;
    static final double TOOL_DROP = 1.4, TOOL_BUILD = 1.2, TOOL_FALL = 0.8, TOOL_STEADY = 1.18;

    /** On the plan (rule 9): the moves as rule 8 counts them, why each fits, and what was set. */
    public static final class Tools {
        public final List<String> moves = new ArrayList<>(), why = new ArrayList<>();
        public String lanes, fx, looping;
        public boolean cue;
        /** The build-up into B's drop (rule 10): alone, no other tool with it. */
        public boolean build;
    }

    /** What autoTools picked: each {value, why} or null; the cue {t, s} and its why. */
    static final class Picks {
        Build build;
        String[] lane, fx, looping;
        double[] cue;
        String cueWhy;
    }

    // Rule 10, the build-up into the next song's drop (the user, 2026-12-22; automix.js buildUp): the
    // playing song's last beat rolls (1 beat, then a half, then a quarter, chopped), thinning out, while
    // the next song builds under it; the cut is on the drop. Strict on purpose: a wrong one is worse than none.
    static final double BUILD_MAX_IN_SEC = 60, BUILD_AFTER = 0.9, BUILD_BEFORE = 0.1, BUILD_A_FULL = 0.7;
    static final double BUILD_HP_HZ = 400, BUILD_UNDER = 0.75, BUILD_BACK = 0.45, BUILD_A_LAST = 0.6;

    /** What buildUp found: B's mix-in, A's cues, the beat and the roll's start in mix seconds. */
    static final class Build {
        double mixIn, clash, beat, rollAt;
        double[][] cues;
        Trim trim;
        String why;
    }

    /**
     * The next song's first drop with [span] s of it before: a downbeat its level steps up on, with a
     * beat after; {second, step} or null (automix.js dropOf).
     */
    static double[] dropOf(Analysis next, Grid tg, double span, double uB) {
        double bar = tg.barSec, last = Math.min(next.durationSec / 4, BUILD_MAX_IN_SEC) + span;
        double[] best = null;
        for (double d = tg.downbeatSec; d <= last + 1e-6 && d + 4 * bar < next.durationSec; d += bar) {
            if (d - span < -1e-6) continue;
            if (best != null && d > best[0] + 1.5 * bar) break;   // (the step is spread over two bars at most: its strongest one)
            double after = ampMean(next, d, d + 4 * bar), step = after / Math.max(1e-9, ampMean(next, d - 2 * bar, d));
            // (a level that isn't known is NaN: no drop)
            if (!(step >= TOOL_DROP) || !(after >= BUILD_AFTER * uB) || !(ampMean(next, d - span, d) >= BUILD_BEFORE * uB)) continue;
            if (!(bassMean(next, d, d + 2 * bar) >= 0.5)) continue;
            if (best == null || step > best[1]) best = new double[]{d, step};
        }
        return best;
    }

    static Build buildUp(Plan p, Analysis cur, Analysis next, Sung sung, boolean history) {
        Grid g = gridOf(cur), tg = gridOf(next);
        if (g == null || tg == null) return null;
        int bars = p.bars;
        double D = p.durationSec;
        if (p.glide != null || bars < 4 || bars % 2 != 0 || !(cur.gridConfidence >= TOOL_CUE_GRID) || !(next.gridConfidence >= TOOL_CUE_GRID)) return null;
        // (never twice within three mixes: a trick heard often is no trick)
        if (p.harmonic != null && p.harmonic.severeClash || history && heardLately("build")) return null;
        double uA = usualLevel(cur), uB = usualLevel(next);
        if (!(uA > 0 && uB > 0)) return null;
        double inSpan = D * (p.rate > 0 ? p.rate : 1), o = p.mixOutTrackTime, beat = g.beatSec, span = bars * g.barSec;
        List<Object> key = Arrays.asList(next.loudnessCurve, next.bassCurve, next.durationSec, tg.downbeatSec, tg.barSec, inSpan, uB);
        double[] drop = DROPS.get(key);
        if (drop == null) {
            drop = dropOf(next, tg, inSpan, uB);
            DROPS.put(key, drop = drop != null ? drop : NO_DROP);
        }
        if (drop.length == 0) return null;
        double mixIn = drop[0] - inSpan;
        // (a beat of its own under the roll: with none, the thinning song leaves a hole before the drop)
        if (!(bassMean(next, mixIn, drop[0]) >= TOOL_BEAT)) return null;
        // (the phone keeps a long song decoded at its head and tail only, with room to hand B over: undecoded's rule)
        if (!kept(next.durationSec, mixIn - 1, drop[0] + 3)) return null;
        double[][] sOut = sung != null ? sung.out : null, sIn = sung != null ? sung.in : null;
        if (voiceRisk(next, mixIn, drop[0], sIn) >= TOOL_B_SUNG) return null;
        // the roll: half the window, or when the playing song is mid-line there, a bar later or earlier (2 bars at
        // least). The beat just heard rolls, and the song is never cut inside a line (its voice unknown: no build-up)
        int roll = 0;
        for (int n : new int[]{bars / 2, bars / 2 - 1, bars / 2 + 1}) {
            if (n < 2 || n >= bars) continue;
            double at = o + (bars - n) * g.barSec;
            if (ampMean(cur, o, at) >= BUILD_A_FULL * uA && ampMean(cur, at - beat, at) >= BUILD_A_LAST * uA
                    && unsung(voiceRisk(cur, at + 0.05, at + 0.05 + beat, sOut))) {
                roll = n;
                break;
            }
        }
        if (roll == 0) return null;
        double from = o + (bars - roll) * g.barSec - beat;
        double clash = or0(vocalOverlap(cur, next, o, span, mixIn, inSpan / span, sung != null ? sung : new Sung()));
        if (clash > V2_CLASH_MAX) return null;
        double b = D / (bars * 4), t0 = (bars - roll) * 4 * b;
        int n = roll * 4;
        Build u = new Build();
        u.mixIn = mixIn;
        u.clash = clash;
        u.beat = b;
        u.rollAt = t0;
        u.cues = new double[][]{{r3(t0), r3(from), r3(beat)}, {r3(t0 + n / 2.0 * b), r3(from), r3(beat / 2)}, {r3(t0 + n * 0.75 * b), r3(from), r3(beat / 4)}};
        u.trim = rollTrim(loudnessTrim(cur, o, span, next, mixIn, inSpan));
        u.why = String.format(Locale.US, "the next song drops at %.1f s (x%.2f): a %d-bar roll into it", drop[0], drop[1], roll);
        return u;
    }

    /** versions.md "The mix's ceiling" rule 6: a drop-in turns the playing song down by this much at least. */
    static final double DROP_IN_OUT_DB = -1.5;

    /** ... since B lands at full level on A's first beat (automix.js dropInTrim); a larger trim stands. */
    static Trim dropInTrim(Trim t) {
        return t != null && t.outDb <= DROP_IN_OUT_DB ? t : new Trim(t != null ? t.diffDb : Double.NaN, DROP_IN_OUT_DB, t != null ? t.inDb : 0);
    }

    /**
     * Never the playing song's trim under a build-up (automix.js rollTrim): it plays on full until its last
     * bar, and B before its drop is quieter than B as a whole, which turned A down by up to 6 dB.
     */
    static Trim rollTrim(Trim t) {
        return t != null && t.outDb != 0 ? new Trim(t.diffDb, 0, t.inDb) : t;
    }

    /**
     * The build-up's curves (automix.js buildCurves): A full, thinning out as it rolls, each repeat
     * chopped over its last bar, cut on the drop; B under it without its bass, back a step over the
     * last bar, whole on the drop; an echo of the last chop rings over it.
     */
    static Curves buildCurves(double D, Build u) {
        double b = u.beat;
        List<double[]> g = new ArrayList<>();
        g.add(new double[]{0, 1});
        // (each repeat its own chop, its length in the mix's seconds: the cues' are the song's own, longer where A is sped up)
        for (double t = D - 4 * b; t < D - 1e-3; ) {
            int k = -1;
            for (double[] c : u.cues) if (c[0] <= t + 2e-3) k++;
            double len = b / Math.pow(2, k), on = t + 0.7 * len;
            g.add(new double[]{t, 1});
            g.add(new double[]{on, 1});
            g.add(new double[]{on + 0.012, 0});
            t += len;
            if (t < D - 1e-3) g.add(new double[]{t - 0.012, 0});
        }
        g.add(new double[]{D, 0});
        Curves c = new Curves();
        c.durationSec = r4(D);
        c.out.put("gain", rounded(g.toArray(new double[0][])));
        c.out.put("highpassHz", rounded(new double[][]{{0, 20}, {u.rollAt, 20}, {D, BUILD_HP_HZ}}));
        c.out.put("echoSend", rounded(new double[][]{{0, 0}, {D - 2 * b, 0}, {D, 0.5}}));
        c.in.put("gain", rounded(new double[][]{{0, 0}, {2 * b, BUILD_UNDER}, {D - 4 * b, BUILD_UNDER}, {D - 2 * b, BUILD_BACK}, {D - 0.02, BUILD_BACK}, {D, 1}}));
        c.in.put("bassDb", rounded(new double[][]{{0, MixOverride.BASS_KILL_DB}, {D - 0.02, MixOverride.BASS_KILL_DB}, {D, 0}}));
        c.fxTime = MixOverride.fxTime(0.5, 0, b);
        return c;
    }

    private static double[][] rounded(double[][] c) {
        for (double[] q : c) q[0] = r4(q[0]);
        return c;
    }

    private static boolean unsung(double r) {
        return !Double.isNaN(r) && r < TOOL_UNSUNG;
    }

    private static double ratio(double x, double y) {
        return x > 0 && y > 0 ? x / y : Double.NaN;
    }

    private static String x2(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    /** Both keys known and at most 1 step apart on the circle of fifths. */
    static boolean keysClose(Analysis cur, Analysis next) {
        int[] a = parsedKey(cur.keyName), b = parsedKey(next.keyName);
        return a != null && b != null && BlendSearch.scaleSteps(a, b) <= 1;
    }

    /** The build-up (rule 10) alone, else rules 3-6 for a plain v2 blend; null when nothing fits or the grids are missing. */
    static Picks autoTools(Plan p, Analysis cur, Analysis next, Sung sung, boolean history) {
        Grid g = gridOf(cur), tg = gridOf(next);
        if (g == null || tg == null || !(p.bars > 0) || !(p.durationSec > 0)) return null;
        Build build = buildUp(p, cur, next, sung, history);
        if (build != null) {
            Picks only = new Picks();
            only.build = build;
            return only;
        }
        int bars = p.bars;
        double outSpan = bars * g.barSec;
        double inPerOut = p.glide != null && p.glide.q > 0 ? 1 / p.glide.q : (p.rate > 0 ? p.rate : 1) / (p.outRate > 0 ? p.outRate : 1);
        double inSpan = outSpan * inPerOut;
        double o = p.mixOutTrackTime, i = p.mixInTrackTime;
        double[][] sOut = sung != null ? sung.out : null, sIn = sung != null ? sung.in : null;
        java.util.function.BiFunction<Double, Double, Double> aL = (f0, f1) -> ampMean(cur, o + f0 * outSpan, o + f1 * outSpan);
        java.util.function.BiFunction<Double, Double, Double> bL = (f0, f1) -> ampMean(next, i + f0 * inSpan, i + f1 * inSpan);
        java.util.function.BiFunction<Double, Double, Double> aRisk = (f0, f1) -> voiceRisk(cur, o + f0 * outSpan, o + f1 * outSpan, sOut);
        java.util.function.BiFunction<Double, Double, Double> bRisk = (f0, f1) -> voiceRisk(next, i + f0 * inSpan, i + f1 * inSpan, sIn);
        double uA = cur.loudnessCurve != null && cur.loudnessCurve.values != null && cur.loudnessCurve.values.length > 0 ? usualLevel(cur) : Double.NaN;
        double uB = next.loudnessCurve != null && next.loudnessCurve.values != null && next.loudnessCurve.values.length > 0 ? usualLevel(next) : Double.NaN;
        boolean levels = uA > 0 && uB > 0;
        Harmonic h = p.harmonic;
        boolean keys = h != null && h.confidence >= TRUSTED_KEY && (h.score >= TOOL_KEYS || keysClose(cur, next));
        double clash = Double.isNaN(p.clash) ? 0 : p.clash;
        boolean midSwap = p.swapMoved == null || FOR_THE_BASS.equals(p.swapMoved);
        // rule 3: the lane moves that fit, in their order
        List<String[]> fits = new ArrayList<>();
        double aRise = levels ? ratio(aL.apply(0.5, 1.0), aL.apply(0.0, 0.5)) : Double.NaN;
        double bRise = levels ? ratio(bL.apply(0.5, 1.0), bL.apply(0.0, 0.5)) : Double.NaN;
        if (levels && bars % 2 == 0) {
            double drop = ratio(bL.apply(0.5, 0.75), bL.apply(0.25, 0.5)), beatF = 1.0 / (bars * 4);
            if (drop >= TOOL_DROP && bL.apply(0.5, 0.75) >= 0.8 * uB && aL.apply(0.25, 0.5) >= 0.7 * uA && unsung(aRisk.apply(0.5 - beatF, 0.5)))
                fits.add(new String[]{"slam", "the next song drops at the centre (x" + x2(drop) + "): a slam"});
        }
        if (bars >= 4 && keys && clash <= 0.1 && bRise >= TOOL_BUILD && aRise > TOOL_FALL)
            fits.add(new String[]{"rise", "the next song builds (x" + x2(bRise) + "): a rise"});
        if (bars >= 4 && keys && clash <= 0.15 && !Double.isNaN(aRise) && aRise <= TOOL_FALL && midSwap)
            fits.add(new String[]{"melt", "the playing song winds down (x" + x2(aRise) + "): a melt"});
        double aBass = bassMean(cur, o, o + outSpan), bBass = bassMean(next, i, i + tg.barSec);
        if (!Double.isNaN(aBass) && !Double.isNaN(bBass) && aBass < TOOL_BEAT && bBass >= 0.5)
            fits.add(new String[]{"bassStart", "no beat in the playing song, the next one's from its first bar: the bass swaps at the start"});
        if (bars >= 4 && keys && midSwap && clash > 0.1 && clash <= V2_CLASH_MAX)
            fits.add(new String[]{"blend", "both sing " + Math.round(clash * 100) + "%: a 3-band fade"});
        if (bars >= 4 && keys && clash <= 0.1 && midSwap && steady(aRise) && steady(bRise))
            fits.add(new String[]{"wave", "both songs steady: a wave"});
        // rule 8: a move heard on the last two mixes isn't picked; one not heard last time comes first
        String[] lane = null, first = null;
        for (String[] f : fits) {
            if (history && avoidedTool(f[0])) continue;
            if (first == null) first = f;
            if (!history || !heardLast(f[0])) {
                lane = f;
                break;
            }
        }
        if (lane == null) lane = first;
        String L = lane != null ? lane[0] : null;
        // rule 4: the tail
        String[] fx = null;
        if ("slam".equals(L)) {
            if (unsung(aRisk.apply(0.25, 0.5))) fx = new String[]{"reverbOutCenter", "the playing song rings on over the cut"};
        } else if (!"melt".equals(L) && !"bassStart".equals(L)) {
            boolean full = "rise".equals(L) || "blend".equals(L) || "wave".equals(L) || (levels && aL.apply(0.85, 1.0) >= 0.6 * uA);
            double bR = bRisk.apply(0.5, 1.0);
            if (full && unsung(aRisk.apply(0.5, 1.0)) && !(bR >= TOOL_B_SUNG)) {
                boolean calm = levels && aL.apply(0.5, 1.0) < 0.7 * uA;
                fx = calm ? new String[]{"reverbOutEnd", "a calm, unsung exit: a reverb tail"}
                        : new String[]{g.beatSec >= 0.55 ? "echoHalfOutEnd" : "echo1OutEnd", "an unsung exit at full level: an echo tail"};
            }
        }
        if (fx != null && history && avoidedTool(tailTool(fx[0]))) fx = null;
        // rule 5: the Looping lane
        String[] looping = null;
        if (p.glide == null && !"slam".equals(L) && uA > 0 && !(history && avoidedTool("looping"))) {
            int N = bars >= 8 ? 8 : 4;
            double span = N * g.beatSec;
            double l = ampMean(cur, o, o + span), beat = bassMean(cur, o, o + span);
            if (span < outSpan - 1e-6 && unsung(voiceRisk(cur, o, o + span, sOut)) && !Double.isNaN(beat) && beat >= TOOL_BEAT && l >= 0.5 * uA) {
                double after = voiceRisk(cur, o + span, o + outSpan, sOut), rest = ampMean(cur, o + span, o + outSpan);
                String gain = !Double.isNaN(after) && after >= TOOL_UNSUNG ? "the playing song sings later in the window"
                        : musicEnd(cur).durationSec < o + outSpan - 1e-6 ? "its music ends inside the window"
                        : !Double.isNaN(rest) && rest < 0.6 * l ? "it drops out after them" : null;
                if (gain != null) looping = new String[]{"loop" + N, N + " unsung beats looped: " + gain};
            }
        }
        // rule 6: B cued to its hook over the window's last bar
        double[] cue = null;
        String cueWhy = null;
        if (p.glide == null && !"slam".equals(L) && bars >= 2 && next.gridConfidence >= TOOL_CUE_GRID && uB > 0 && !(history && avoidedTool("cue"))) {
            double intro = next.introEndSec > 0 ? next.introEndSec : 0;
            double hook = phraseAtOrAfter(tg, Math.max(intro, tg.downbeatSec));
            double tc = p.durationSec * (bars - 1) / bars, at = i + tc * (p.rate > 0 ? p.rate : 1), sec = hook - tg.barSec;
            double phase = (sec - at) / tg.barSec, left = (hook - (i + inSpan)) / tg.barSec;
            double before = voiceRisk(next, at - 0.5, at, sIn);
            if (left >= 8 - 1e-6 && Math.abs(phase - Math.round(phase)) <= 0.02 && ampMean(next, hook, hook + 4 * tg.barSec) >= 0.8 * uB
                    && !(!Double.isNaN(before) && before >= TOOL_B_SUNG) && hook + 4 * tg.barSec < next.durationSec - 0.3
                    && tc >= 0.05 && tc <= 120 && p.durationSec - tc > 0.05
                    // (the phone keeps a long song decoded at its head and tail only: the cue's stretch must
                    // be there, with room to hand B over; undecoded's rule, audit B3-02)
                    && kept(next.durationSec, sec - 1, sec + (p.durationSec - tc) * (p.rate > 0 ? p.rate : 1) + 3)
                    && sec + (p.durationSec - tc) * (p.rate > 0 ? p.rate : 1) + 2.5 <= next.durationSec) {
                cue = new double[]{r3(tc), r3(sec)};
                cueWhy = "the next song's intro runs " + Math.round(left) + " more bars: cued to its hook at " + String.format(Locale.US, "%.1f", hook) + " s";
            }
        }
        if (lane == null && fx == null && looping == null && cue == null) return null;
        Picks t = new Picks();
        t.lane = lane;
        t.fx = fx;
        t.looping = looping;
        t.cue = cue;
        t.cueWhy = cueWhy;
        return t;
    }

    private static boolean steady(double r) {
        return !Double.isNaN(r) && r >= 1 / TOOL_STEADY && r <= TOOL_STEADY;
    }

    private static String tailTool(String fx) {
        return "reverbSend".equals(MixOverride.FX_SHAPES.get(fx).send) ? "reverbTail" : "echoTail";
    }

    /**
     * The tools on the plan (rule 9, automix.js applyTools): a lane move plays as a preset does (its
     * curves, the blend's tempo); a tail, a loop or a cue on Auto's own curves are added to them.
     */
    static void applyTools(Plan p, Picks t) {
        Tools tools = new Tools();
        double D = p.durationSec;
        if (t.build != null) {
            Build u = t.build;
            Curves c = buildCurves(D, u);
            // (the blend's tempo stays)
            if (p.curves != null && p.curves.out.containsKey("rate")) c.out.put("rate", p.curves.out.get("rate"));
            if (p.curves != null && p.curves.in.containsKey("rate")) c.in.put("rate", p.curves.in.get("rate"));
            p.mixInTrackTime = u.mixIn;
            p.cuesOut = u.cues;
            p.trim = u.trim;
            p.clash = u.clash;
            p.curves = c;
            p.preset = "custom";
            tools.moves.add("build");
            tools.moves.add("echoTail");
            tools.why.add(u.why);
            tools.why.add("an echo over the drop");
            tools.build = true;
            p.tools = tools;
            return;
        }
        // the tail repeats on the mix's beat at its end, where it rings over B (a glide's last step: B's own tempo)
        GlideSteps G = p.glide != null && p.glide.q > 0 ? glideSteps(p.glide.q, p.glide.beats, p.glide.beatOutSec) : null;
        double endBeat = G != null ? G.dur[G.dur.length - 1] : p.barSec > 0 ? p.barSec / 4 : p.beatSec;
        MixOverride.FxShape fs = t.fx != null ? MixOverride.FX_SHAPES.get(t.fx[0]) : null;
        double[] tail = fs == null ? null
                : MixOverride.fxTime(fs.send.equals("echoSend") ? fs.beats : 0, fs.send.equals("delaySend") ? fs.beats : 0, endBeat);
        if (t.lane != null) {
            MixOverride o = new MixOverride();
            o.preset = "custom";
            String[] lanes = "bassStart".equals(t.lane[0]) ? new String[]{"smooth", "startBassSwap", "none"} : MixOverride.lanesOf(t.lane[0]);
            for (int k = 0; k < 3; k++) o.setLane(k, lanes[k]);
            o.setLane(MixOverride.FX, t.fx != null ? t.fx[0] : "none");
            o.setLane(MixOverride.FX + 1, t.looping != null ? t.looping[0] : "none");
            Curves pc = MixOverride.presetCurves(o, D, p.beatSec, p.barSec / 4, p.glide, FOR_THE_BASS.equals(p.swapMoved) ? p.swapAt : Double.NaN);
            if (pc == null) return;
            if (p.curves.out.containsKey("rate")) pc.out.put("rate", p.curves.out.get("rate"));
            if (p.curves.in.containsKey("rate")) pc.in.put("rate", p.curves.in.get("rate"));
            if (tail != null) pc.fxTime = tail;
            p.curves = pc;
            p.preset = "bassStart".equals(t.lane[0]) ? "custom" : t.lane[0];
            tools.moves.add(t.lane[0]);
            tools.why.add(t.lane[1]);
            tools.lanes = t.lane[0];
        } else {
            if (fs != null) {
                double[][] pts = new double[fs.curve.length][];
                for (int k = 0; k < pts.length; k++) pts[k] = new double[]{Math.round(fs.curve[k][0] * D * 1e6) / 1e6, fs.curve[k][1]};
                p.curves.out.put(fs.send, pts);
                p.curves.fxTime = tail;
            }
            if (t.looping != null) p.curves.loopBeats = Integer.parseInt(t.looping[0].substring(4));
        }
        if (t.fx != null) {
            tools.moves.add(tailTool(t.fx[0]));
            tools.why.add(t.fx[1]);
            tools.fx = t.fx[0];
        }
        if (t.looping != null) {
            p.loopSec = Integer.parseInt(t.looping[0].substring(4)) * p.beatSec;
            tools.moves.add("looping");
            tools.why.add(t.looping[1]);
            tools.looping = t.looping[0];
        }
        if (t.cue != null) {
            p.cuesIn = new double[][]{t.cue};
            tools.moves.add("cue");
            tools.why.add(t.cueWhy);
            tools.cue = true;
        }
        if (!tools.moves.isEmpty()) p.tools = tools;
    }

    /**
     * B's late entry (mix-file.md rule 2 [all], automix.js plan): B stays silent that long into the mix,
     * then starts at its mix-in; the curves stay where they are. Only a plain blend or crossfade plays it.
     */
    static void lateEntry(Plan p, MixOverride ov) {
        double late = ov != null && !ov.loop() && ov.in != null ? ov.in.delaySec : 0;
        if (!(late > 0)) return;
        if (p.fallback || p.handoff || p.bridge || p.shape != null || p.glide != null || p.loop != null
                || !("blend".equals(p.style) || "crossfade".equals(p.style))) {
            note(p, "B's late start (" + num(late) + " s) isn't played in this kind of mix: B starts with it");
            return;
        }
        double most = Math.max(0, p.durationSec - 0.5);
        if (late > most + 1e-6) note(p, "B's late start of " + num(late) + " s is past the mix's end: " + String.format(Locale.US, "%.1f", most) + " s");
        p.inDelaySec = Math.round(Math.min(late, most) * 1e3) / 1e3;
    }

    /**
     * Each song's cue jumps (mix-file.md rule 2, automix.js plan, 2026-12-14, A's and a crossfade's
     * 2026-12-22): a plain blend or crossfade plays them on its deck (no fallback, hand-over, bridge,
     * shape or glide); elsewhere the song plays straight on, said. Cues within 50 ms of the mix's end,
     * and B's at or before its late entry, are left out, said; B's last one kept never loops.
     */
    static void cueJumps(Plan p, MixOverride ov) {
        if (ov == null || ov.loop()) return;
        boolean plain = !(p.fallback || p.handoff || p.bridge || p.shape != null || p.glide != null)
                && ("blend".equals(p.style) || "crossfade".equals(p.style));
        cuesOfB(p, ov.cuesIn, plain);
        double[][] cues = ov.cuesOut;
        if (cues == null || cues.length == 0) return;
        if (!plain) {
            note(p, "A's cue jumps aren't played in this kind of mix: A plays straight on");
            return;
        }
        List<double[]> out = new ArrayList<>();
        for (double[] q : cues) if (q[0] < p.durationSec - 0.05) out.add(q);
        if (out.size() < cues.length)
            note(p, (cues.length - out.size()) + " of A's cue jumps lie outside the mix (" + String.format(Locale.US, "%.1f", p.durationSec) + " s): left out");
        if (!out.isEmpty()) p.cuesOut = out.toArray(new double[0][]);
        if (RollEdit.isRoll(p.cuesOut)) p.trim = rollTrim(p.trim);
    }

    private static void cuesOfB(Plan p, double[][] cues, boolean plain) {
        if (cues == null || cues.length == 0) return;
        if (!plain) {
            note(p, "B's cue jumps aren't played in this kind of mix: B plays straight on");
            return;
        }
        List<double[]> in = new ArrayList<>();
        for (double[] q : cues) if (q[0] < p.durationSec - 0.05 && q[0] > (p.inDelaySec > 0 ? p.inDelaySec : 0)) in.add(q);
        if (in.size() < cues.length)
            note(p, (cues.length - in.size()) + " of B's cue jumps lie outside the mix (" + String.format(Locale.US, "%.1f", p.durationSec) + " s): left out");
        if (in.isEmpty()) return;
        // (a cue's speed holds until the next one with its own: written out, so each cue says its speed)
        double speed = 0;
        for (int i = 0; i < in.size(); i++) {
            double[] q = in.get(i);
            if (q.length > 3) speed = q[3];
            if (speed > 0) in.set(i, new double[]{q[0], q[1], q.length > 2 ? q[2] : 0, speed});
        }
        in.set(in.size() - 1, MixOverride.noLoop(in.get(in.size() - 1)));
        p.cuesIn = in.toArray(new double[0][]);
    }

    /** B's speed from its cue jump [cue] on: the cue's own, else the mix's [rate]. */
    static double cueSpeed(double[] cue, double rate) {
        return cue.length > 3 && cue[3] > 0 ? cue[3] : rate;
    }

    /**
     * How long B plays on from its mix-in before its first cue jump, in mix seconds (automix.js
     * firstCueRun): [D] without cues. The mix-in may then sit that close to B's end (a drawn mix: B's
     * line from 146.84 s of a 159 s song, then a jump back to 6 s).
     */
    static double firstCueRun(MixOverride pick, double D) {
        return pick != null && !pick.loop() && pick.cuesIn != null && pick.cuesIn.length > 0 && pick.cuesIn[0][0] > 0 ? Math.min(D, pick.cuesIn[0][0]) : D;
    }

    private static void note(Plan p, String w) {
        List<String> l = p.warnings != null ? new ArrayList<>(p.warnings) : new ArrayList<>();
        l.add(w);
        p.warnings = l;
    }

    /** A number as JS prints it (3, 3.2, 14.486). */
    private static String num(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    /**
     * Why the phone can't play a placed window, or null: each song's opening (Analyzer.HEAD_SEC) and
     * end (TAIL_SEC) are kept decoded, so a window in the middle of a longer song has no audio here,
     * and B's player needs about 2 s of B after the mix to take over. Morphe's crossfade then plays.
     */
    static String undecoded(Plan p, Analysis a, Analysis b) {
        if (p == null || p.fallback || !(p.durationSec > 0)) return null;
        if (a != null && a.durationSec > 0) {
            double rate = p.outRate > 0 ? p.outRate : 1, D = p.durationSec;
            double[][] c = p.cuesOut;
            if (!kept(a.durationSec, p.mixOutTrackTime - 1, p.mixOutTrackTime + (c != null ? c[0][0] : D) * rate + 1))
                return "the mix-out at " + clock(p.mixOutTrackTime) + " is in the middle of a long song, which isn't kept decoded";
            for (int k = 0; c != null && k < c.length; k++) {
                double run = ((k + 1 < c.length ? c[k + 1][0] : D) - c[k][0]) * rate;
                if (!kept(a.durationSec, c[k][1] - 1, c[k][1] + (c[k].length > 2 ? Math.min(c[k][2], run) : run) + 1))
                    return "A's cue jump to " + clock(c[k][1]) + " is in the middle of a long song, which isn't kept decoded";
            }
        }
        if (b == null || !(b.durationSec > 0)) return null;
        List<double[]> spans = inSpans(p);
        double inEnd = spans.get(spans.size() - 1)[1];
        if (inEnd + 2.5 > b.durationSec)
            return "the window ends " + String.format(Locale.US, "%.1f", Math.max(0, b.durationSec - inEnd)) + " s before the next song's end, too close to hand it over";
        for (int k = 0; k < spans.size(); k++) {
            double[] s = spans.get(k);
            if (!kept(b.durationSec, s[0] - 1, k == spans.size() - 1 ? s[1] + 3 : s[1]))
                return (k == 0 ? "the mix-in at " : "B's cue jump to ") + clock(s[0]) + " is in the middle of a long song, which isn't kept decoded";
        }
        return null;
    }

    /**
     * B's song seconds its deck plays over the mix, {from, to} in play order: from its mix-in to the
     * window's end, or with cue jumps (mix-file.md rule 2) up to the first cue, each cue's stretch
     * (its loop, or up to the next cue), and the last cue's on to the window's end.
     */
    static List<double[]> inSpans(Plan p) {
        List<double[]> r = new ArrayList<>();
        double rate = p.rate > 0 ? p.rate : 1, late = p.inDelaySec > 0 ? p.inDelaySec : 0;
        double[][] c = p.cuesIn;
        if (c == null || c.length == 0) {
            r.add(new double[]{p.mixInTrackTime, p.mixInTrackTime + p.durationSec * rate});
            return r;
        }
        r.add(new double[]{p.mixInTrackTime, p.mixInTrackTime + Math.max(0, c[0][0] - late) * rate});
        for (int k = 0; k < c.length; k++) {
            double run = ((k + 1 < c.length ? c[k + 1][0] : p.durationSec) - c[k][0]) * cueSpeed(c[k], rate);
            r.add(new double[]{c[k][1], c[k][1] + (k + 1 < c.length && c[k].length > 2 && c[k][2] > 0 ? Math.min(c[k][2], run) : run)});
        }
        return r;
    }

    /** Song seconds [from, to) lie in what is kept decoded of a song this long. */
    private static boolean kept(double dur, double from, double to) {
        if (dur <= Analyzer.HEAD_SEC + Analyzer.TAIL_SEC) return true;
        return to <= Analyzer.HEAD_SEC || from >= dur - Analyzer.TAIL_SEC;
    }

    private static String clock(double sec) {
        int s = (int) Math.max(0, Math.round(sec));
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    /**
     * Beat match Off (or Sync/Glide out of range): both songs at their own speed, overlapping over
     * the window and length asked for; with neither asked for, the plain crossfade at the song's end.
     */
    static Plan overlap(Analysis cur, Analysis next, Grid fromGrid, MixOverride ov, double earliest, String reason, List<String> warnings) {
        return overlap(cur, next, fromGrid, ov, earliest, reason, warnings, null);
    }

    /** [auto]: Auto's own plan for the pair from an earliest mix-out on, where it can't be beat-matched; null: not asked. */
    static Plan overlap(Analysis cur, Analysis next, Grid fromGrid, MixOverride ov, double earliest, String reason, List<String> warnings,
                        java.util.function.DoubleFunction<Plan> auto) {
        Plan base = fallback(cur, next, earliest, reason);
        MixOverride.Resolved outW = ov != null ? MixOverride.resolveWindow(ov.out, null) : null;
        MixOverride.Resolved inW = ov != null ? MixOverride.resolveWindow(ov.in, null) : null;
        // the length asked for (no preset sets one, editor.md §2)
        int bars = ov != null ? ov.pinnedBars() : 0;
        // Auto's hand-over (or change as radio does it), only moved: still that one, with its length and
        // faders, not a plain fade of the fade setting's length (editor.md §6). With its place given, the
        // kind doesn't hang on how far A has played
        Plan own = auto != null && bars == 0 && (outW != null || inW != null) && onlyMoved(ov) ? auto.apply(outW != null ? 0 : earliest) : null;
        double sOut = SPEED_OUT.get(), sIn = SPEED_IN.get();   // (song seconds a second of the mix, at a playlist speed)
        // (one that no longer fits before A's end: what Auto does from here. Half a second over is let
        // through: the earliest mix-out passes the last place by that much just before the mix starts there)
        if (own != null && own.handoff && outW != null && earliest > cur.durationSec + 0.4 - own.durationSec * sOut) own = auto.apply(earliest);
        if (own != null && own.handoff) {
            boolean played = outW != null && outW.sec < earliest - 0.01;
            if (played && warnings != null) warnings.add(playedNote(outW.sec));
            double last = Math.max(earliest, cur.durationSec - 0.1 - own.durationSec * sOut);
            if (outW != null) {
                own.mixOutTrackTime = played ? Math.min(Math.max(own.mixOutTrackTime, earliest), last)
                        : clampWindow(outW.sec, earliest, last, "the mix-out", warnings, null);
            }
            double opening = own.mixInTrackTime;
            if (inW != null) own.mixInTrackTime = clampWindow(inW.sec, 0, Math.max(0, next.durationSec - 0.3 - own.durationSec * sIn), "the mix-in", warnings, null);
            // (a quiet opening skipped: B is loud from its start, so the two fade across each other instead of A staying full)
            if (own.leadSec > 0 && own.mixInTrackTime > opening + 1) {
                own.segue = false;
                own.leadSec = 0;
                own.reason = reason;
            }
            return own;
        }
        if (bars == 0 && outW == null && inW == null) return base;
        // a placed mix-out may run to A's real end; a length alone stays within A's music (editor.md §6)
        double end = outW != null ? cur.durationSec : musicEnd(cur).durationSec, room = end - 0.3 - earliest;
        if (room < 1) {
            if (warnings != null) warnings.add("no room left in this song for the window asked for");
            return base;
        }
        // a saved mix's length in the file's seconds (its bars on gridBpm: Spotify's own seconds, whatever
        // tempo this app reads, folded or not: editor.md §6, ruled 2026-12-08 [all]); else on A's grid
        double barSec = ov != null && ov.gridBpm > 0 ? 240 / ov.gridBpm : fromGrid != null ? fromGrid.barSec : Double.NaN;
        boolean counted = bars > 0 && barSec > 0;
        double want = counted ? bars * barSec : base.durationSec > 0 ? base.durationSec : FALLBACK_SEC;
        if (counted && outW == null && want > room + 0.01 && warnings != null) {
            warnings.add(String.format(Locale.US, "%d bars don't fit before the end: %.1f s", bars, room));
        }
        // a placed mix-out keeps the whole length and may run past A's end (lastBar); a length alone fits
        double Ds = outW != null ? want : Math.min(want, room), hi = Math.max(earliest, end - 0.3 - (outW != null ? lastBar(Ds, barSec) : Ds));
        // (those are A's song seconds: at A's playlist speed the mix lasts that over the speed, spotify-mixes.md rule 10)
        double D = Ds / SPEED_OUT.get();
        double mixOut = hi;
        if (outW != null && outW.sec < earliest - 0.01) {
            if (warnings != null) warnings.add(playedNote(outW.sec));
        } else if (outW != null) {
            mixOut = clampWindow(outW.sec, earliest, hi, "the mix-out", warnings, fromGrid);
        }
        // (a next song not analysed yet has no length here: its mix-in as saved)
        double mixIn = inW != null ? clampWindow(inW.sec, 0, next.stub ? Double.POSITIVE_INFINITY : Math.max(0, next.durationSec - 0.3 - firstCueRun(ov, D)),
                "the mix-in", warnings, gridOf(next)) : base.mixInTrackTime;
        base.fallback = false;
        base.mixOutTrackTime = mixOut;
        base.durationSec = D;
        base.mixInTrackTime = mixIn;
        base.trim = loudnessTrim(cur, mixOut, D, next, mixIn, D);
        return base;
    }

    /** Auto on beat match Auto, with a place and nothing else to play (a late start or cue jumps need a plain fade). */
    private static boolean onlyMoved(MixOverride ov) {
        return (ov.preset == null || "auto".equals(ov.preset)) && "auto".equals(ov.beatMatchOrAuto())
                && (ov.cuesIn == null || ov.cuesIn.length == 0) && (ov.cuesOut == null || ov.cuesOut.length == 0)
                && !(ov.in != null && ov.in.delaySec > 0);
    }

    /**
     * A saved position held inside [lo, hi]; one past a limit moves to the nearest downbeat inside
     * it (the clamped second itself with no grid there), with the reason shown (editor.md §6).
     */
    static double clampWindow(double t, double lo, double hi, String what, List<String> warnings, Grid grid) {
        double c = clamp(t, lo, hi);
        if (Math.abs(c - t) <= 0.01) return c;
        if (grid != null && grid.barSec > 0) {
            double d = t < lo ? downbeatAtOrAfter(grid, lo) : downbeatAtOrBefore(grid, hi);
            if (d >= lo - 1e-6 && d <= hi + 1e-6) c = d;
        }
        if (warnings != null) {
            warnings.add(String.format(Locale.US, "%s moved to %.1f s (%s)", what, c, t < lo ? "before the song" : "too close to the end"));
        }
        return c;
    }

    /** A saved mix-out the playhead has passed: the planner's own plays (editor.md §6). */
    static String playedNote(double sec) {
        return String.format(Locale.US, "the mix-out at %.1f s has already played: Auto's mix-out instead", sec);
    }

    /** May Automix v2's kick lock move this plan's mix-in (automix.js kickLockAllowed): a blend not placed in the editor, not an echo out. */
    public static boolean kickLockAllowed(Plan p) {
        return p != null && "blend".equals(p.style) && !p.windowIn && !"echo".equals(p.shape) && !(p.inDelaySec > 0);
    }

    private static Plan planFor(Settings s, String fromId, String toId, Analysis from, Analysis to, double durationSec,
                                double pos, double earliest, Sung sung, MixOverride pick, List<String> warnings, double[] sp) {
        boolean both = from != null && to != null;
        Analysis cur;
        if (both) {
            Analysis f = from.copy();
            f.durationSec = durationSec;
            cur = asOutgoing(f);
        } else {
            cur = asOutgoing(stub(fromId, durationSec));
        }
        Analysis next = both ? to : stub(toId, 0);
        Grid fromGrid = gridOf(cur), toGrid = gridOf(next);
        // the lyrics' spans with the vocal mask's gaps cut out (versions.md "Where a song is sung" rule 2)
        sung = carved(sung, cur, next);
        final Sung sang = sung;
        boolean forced = pick != null && pick.forced();
        String bm = pick != null ? pick.beatMatchOrAuto() : "auto";
        String family = pick != null ? pick.family : null;

        // A saved mix and a song not analysed yet (editor.md §6, extension 4de0bf3): the mix as saved, on its
        // window in seconds and its file's tempo, without beat match; marked, so the tick plans it again once
        // both are analysed. The phone's decks play it from the decoded audio, which comes before the analysis
        if (!both && forced && !pick.loop() && !pick.noTransition() && (pick.out != null || pick.in != null || pick.pinnedBars() > 0)) {
            warnings.add("a song not analysed in time: the saved mix plays without beat match");
            Plan p = overlap(cur, next, null, pick, earliest, "songs not analysed in time", warnings);
            if (!p.fallback) p.unanalysed = true;
            return p;
        }
        if (bm.equals("off") && both) {
            return overlap(cur, next, fromGrid, pick, earliest, family != null || pick.migrated ? "picked in the overview" : "beat match off", warnings);
        }
        if (fromGrid == null || cur.gridConfidence < MIN_GRID_CONFIDENCE) {
            if (forced && both) {
                warnings.add("no beat grid at this song's end: plays without beat match");
                return overlap(cur, next, null, pick, earliest, "this song has no beat grid at its end", warnings,
                        soonest -> handoff(cur, next, soonest, "this song has no beat grid at its end", sang));
            }
            if (both) return handoff(cur, next, earliest, "this song has no beat grid at its end", sung);
            return fallback(cur, next, earliest, "songs not analysed in time");
        }
        boolean toWeak = toGrid == null || next.gridConfidence < MIN_GRID_CONFIDENCE;
        if (forced && both && toWeak) {
            warnings.add("the next song has no beat grid: plays without beat match");
            return overlap(cur, next, fromGrid, pick, earliest, "next song has no beat grid", warnings,
                    soonest -> unmatchedMix(s, cur, next, fromGrid, null, Math.min(pos, soonest), soonest, "next song has no beat grid", sang, sp != null));
        }
        // every tempo gate compares the played tempos: BPM x the song's playlist speed (spotify-mixes.md rule 10)
        double spOut = sp != null ? sp[0] : 1, spIn = sp != null ? sp[1] : 1;
        // Sync or Glide picked: always beat-matched, however far apart (folded, so at most about 41%);
        // the tempo gates below are Automix's own (editor.md §6, only Automix has rules)
        boolean userMatch = both && (bm.equals("sync") || bm.equals("glide"));
        if ("filter".equals(family)) {
            if (pick.out != null || pick.in != null) warnings.add("a Filter mix places itself: the saved window isn't used (pick a preset to use it)");
            Grid g = !toWeak ? toGrid : null;
            return filterMix(s, cur, next, fromGrid, g, filterBars(s, cur, next, fromGrid, toGrid), pos, earliest,
                    "picked in the overview", sung);
        }
        boolean speeds = spOut != 1 || spIn != 1;
        // v2, the next song with no beat grid: the "Tempo too far apart" ladder (2026-12-01; was the hand-over)
        if (toWeak) return unmatchedMix(s, cur, next, fromGrid, null, pos, earliest, "next song has no beat grid", sung, speeds);
        double ratio = foldRate(fromGrid.bpm / toGrid.bpm);
        // as the two songs play (the same as ratio without playlist speeds)
        double played = sp != null ? foldRate(fromGrid.bpm * spOut / (toGrid.bpm * spIn)) : ratio;
        // v2 never speeds a song up by more than V2_MAX_STRETCH: such a pair mixes without beat match
        if (!userMatch && stretchOf(played) > V2_MAX_STRETCH) {
            String why = "tempos " + Math.round(stretchOf(played) * 100) + "% apart (v2 stretches at most " + Math.round(V2_MAX_STRETCH * 100) + "%)";
            // (a length alone isn't the user's beat choice: the filter mix, PC audit 2026-12-16)
            if (!forced) return unmatchedMix(s, cur, next, fromGrid, toGrid, pos, earliest, why, sung, speeds);
            // the user's preset, length or window: played as asked without beat match (editor.md §6)
            warnings.add(why + ": plays without beat match");
            return overlap(cur, next, fromGrid, pick, earliest, why, warnings,
                    soonest -> unmatchedMix(s, cur, next, fromGrid, toGrid, Math.min(pos, soonest), soonest, why, sang, speeds));
        }
        double contrast = subBassContrast(cur, next);
        boolean styles = contrast >= V2_SUB_BASS_VETO;
        Harmonic harmonic = harmonicEvidence(cur, next);
        if (forced && styles) warnings.add("the productions clash (sub-bass " + String.format(Locale.US, "%.2f", contrast) + " apart)");
        if (forced && harmonic.severeClash) warnings.add("the keys clash (" + cur.keyName + " → " + next.keyName + ")");
        // Tempo only moves up: the next song faster, the playing one is brought up to it before the
        // blend; slower, it is sped up. Automix v2: over 4% apart, a glide on both songs instead
        // (glideSteps). The editor's Sync: always the speed-up; Glide: always the glide.
        // (each song's playlist speed, spotify-mixes.md rule 10: A at its speed with no ramp or glide,
        // B at A's played tempo, folded; after the mix B glides back to its own speed (Mix). This one
        // may slow a song)
        double glideQ = sp != null || bm.equals("sync") ? Double.NaN
                : bm.equals("glide") ? (Math.abs(ratio - 1) > 1e-4 ? 1 / ratio : Double.NaN)
                : stretchOf(ratio) > V2_MAX_CONSTANT ? 1 / ratio : Double.NaN;
        boolean gliding = !Double.isNaN(glideQ);
        // Sync picked (an imported mix plays as Sync): Spotify's way (DJ club Mixes, editor.md §4, ruled
        // 2026-12-08 [all]): A at its own tempo through the window, B at A's tempo, slowed or sped up, then
        // B back to its own after the window at SYNC_BACK_PER_SEC. Auto keeps "only up".
        boolean sync = bm.equals("sync") && sp == null;
        double rate = sp != null ? foldRate(sp[0] * fromGrid.bpm / toGrid.bpm) : gliding ? 1 : sync || ratio >= 1 ? ratio : 1;
        double outRate = sp != null ? sp[0] : gliding ? 1 : sync || ratio >= 1 ? 1 : 1 / ratio;
        int rampBeats = sp == null && outRate > 1.0001 ? (int) Math.ceil((outRate - 1) / TEMPO_STEP_PER_BEAT) : 0;
        double rampSongSec = rampBeats * fromGrid.beatSec;
        String keyClash = harmonic.shortBlend ? cur.keyName + " → " + next.keyName + ", " + js(harmonic.score) : null;
        // a length picked on a grid too weak to beat-match that many bars (effectiveBlendBars would cut it):
        // the length kept, played without beat match, as for no grid (editor.md §6, ruled 2026-11-26)
        if (s.userBars && effectiveBlendBars(s.bars, cur.gridConfidence, next.gridConfidence) < s.bars) {
            String why = "the beat grid is too weak to beat-match " + s.bars + " bars";
            warnings.add(why + ": plays without beat match");
            return overlap(cur, next, fromGrid, pick, earliest, why, warnings);
        }
        double inPerOut = gliding ? 1 / glideQ : rate / outRate, first = earliest + rampSongSec, soonest = Math.max(first, pos + rampSongSec);
        // one search places the blend (versions.md "Where the blend sits"): Auto's own, or a picked
        // preset with no window saved, at its one length; never a mix the user drew. Without the curves it reads: 4 bars at the end
        boolean canSearch = BlendSearch.canRun(cur, next), search = canSearch && !forced;
        // the listener's length first (this pair's, else the setting), whatever the keys
        int bars = s.bars > 0 ? s.bars : !forced && !canSearch ? PLAIN_BARS : keyClash != null ? keyClashBars(fromGrid)
                : autoBars(cur, next, fromGrid, toGrid.downbeatSec, false, forced);
        BlendSearch.Spot spot = canSearch && (pick == null || pick.out == null && pick.in == null && !"custom".equals(pick.preset))
                ? BlendSearch.best(cur, next, fromGrid, toGrid, inPerOut, soonest, keyClash != null || styles, forced ? bars : s.bars, sung) : null;
        if (spot != null) bars = spot.bars;
        int effBars = s.userBars ? bars : effectiveBlendBars(bars, cur.gridConfidence, next.gridConfidence);
        double outSpan = effBars * fromGrid.barSec;
        GlideSteps glide = gliding ? glideSteps(glideQ, effBars * 4, fromGrid.beatSec) : null;
        double dur = glide != null ? glide.total : outSpan / outRate;
        double mixOut = naturalMixOut(fromGrid, musicEnd(cur), outSpan);
        // no spot found: the ladder, where the playing song's own shape ends it (versions.md "Where the blend sits")
        Anchor anchor = search && spot == null ? anchoredMixOut(cur, fromGrid, outSpan, soonest, sung.out) : null;
        if (spot != null) mixOut = spot.mixOut;
        else if (anchor != null) mixOut = anchor.mixOut;
        if (mixOut < pos + rampSongSec) mixOut = phraseAtOrAfter(fromGrid, first);
        if (mixOut < first) mixOut = downbeatAtOrAfter(fromGrid, first);
        // the editor's window (editor.md §6): A's mix-out on A's end grid, clamped to what can still play
        MixOverride.Resolved wOut = pick != null ? MixOverride.resolveWindow(pick.out, fromGrid) : null;
        if (wOut != null && wOut.sec < first - 0.01) {
            warnings.add(playedNote(wOut.sec)); // already played: the planner's own mix-out
        } else if (wOut != null) {
            // up to A's real end, not its music end: a saved or imported window may run through the
            // outro, as Spotify's do (editor.md §6, ruled 2026-11-26 on Lush Life → Lean On)
            // (and past it, A playing out inside the mix as Spotify's do: A still plays a bar of the window,
            // editor.md §6, ruled 2026-12-08 [all] on Sorry -> One Dance)
            mixOut = clampWindow(wOut.sec, first, Math.max(first, cur.durationSec - 0.3 - lastBar(outSpan, fromGrid.barSec)), "the mix-out", warnings, fromGrid);
        }
        if (wOut != null && wOut.moved) warnings.add("the mix-out moved with a new beat grid");
        boolean placed = wOut != null && wOut.sec >= first - 0.01;
        if (!placed && mixOut + outSpan > cur.durationSec - 0.3) {
            if (forced) {
                warnings.add("too close to the end for the window asked for");
                return overlap(cur, next, fromGrid, pick, earliest, "too close to the end for a blend", warnings);
            }
            return echoOrHandoff(s, cur, next, fromGrid, toGrid, pos, earliest, "too close to the end for a blend", sung, speeds);
        }

        double mixIn = fullEnergyPhrase(next, toGrid) - outSpan * inPerOut;
        boolean introShort = mixIn < toGrid.downbeatSec - 1e-6;
        if (mixIn < toGrid.downbeatSec) mixIn = toGrid.downbeatSec;

        String vocalsBy = (sung.out != null ? "lyrics" : "mask") + "/" + (sung.in != null ? "lyrics" : "mask");
        double djClash = 0;
        MixOverride.Resolved wIn = pick != null ? MixOverride.resolveWindow(pick.in, toGrid) : null;
        if (wIn != null) {
            // (B's cue jumps: B plays straight only up to its first cue; B's song seconds, a cue's mix seconds
            // at B's rate, as windowLimits counts them: mix-file.md rule 2, PC audit 2026-12-16)
            double run = outSpan * inPerOut, cue = firstCueRun(pick, Double.POSITIVE_INFINITY);
            mixIn = clampWindow(wIn.sec, 0, Math.max(0, next.durationSec - 0.3 - Math.min(run, cue * rate)), "the mix-in", warnings, toGrid);
            if (wIn.moved) warnings.add("the mix-in moved with a new beat grid");
        }
        if (spot != null) {
            mixIn = spot.mixIn;
            djClash = spot.clash;
        } else if (wIn == null) {
            mixIn = capIncomingSkip(next, toGrid, mixIn);
            djClash = or0(vocalOverlap(cur, next, mixOut, outSpan, mixIn, inPerOut, sung));
        }
        // v2: the bass changes hands on a bar where the playing song isn't mid-line
        Swap swap = effBars >= 2 ? vocalSafeSwap(cur, mixOut, outSpan, effBars, sung.out) : null;

        // v2's fallback ladder for a pair that beatmatches but can't blend: a drop-in, then a
        // muffle, else the hand-over (an override plays as asked, with the reason as a warning)
        String shape = null, shapeWhy = null;
        double muffleLead = Double.NaN;
        if (forced) {
            if (wIn != null || wOut != null) djClash = or0(vocalOverlap(cur, next, mixOut, outSpan, mixIn, inPerOut, sung));
            if (djClash > V2_CLASH_MAX) warnings.add("both sing over " + Math.round(djClash * 100) + "% of the window");
        }
        if (!forced && spot == null && (search || djClash > V2_CLASH_MAX)) {
            String why = djClash > V2_CLASH_MAX ? "both would sing " + Math.round(djClash * 100) + "% of a blend"
                    : "no clean spot for a blend";
            String avoid = s.noHistory ? null : avoidedMove();   // an effect heard twice running isn't picked a third time
            // a drop-in plays at the user's length when one was picked
            int dBars = s.userBars ? effBars : DROP_IN_BARS;
            double dSpan = dBars * fromGrid.barSec;
            GlideSteps dGlide = gliding ? glideSteps(glideQ, dBars * 4, fromGrid.beatSec) : null;
            double lo = soonest;
            double natural = naturalMixOut(fromGrid, musicEnd(cur), dSpan);
            final Sung sg = sung;
            final String heardBy = vocalsBy;
            // the drop-in's exit k bars before its natural one, from kFrom bars while within [reach] s of music
            // (at most 12 s earlier; 24 s once no muffle fits either, V2_LAST_REACH_SEC)
            DropIn dropIn = (kFrom, reach) -> {
            for (int k = kFrom; !"dropin".equals(avoid) && k * fromGrid.barSec <= reach; k++) {
                double o = natural - k * fromGrid.barSec;
                if (o < lo) break;
                double cut = voiceRisk(cur, o + dSpan - 1.5, o + dSpan, sg.out);
                // a voice that sings out to the end is cut by any exit (versions.md "Adlib outro")
                if (!Double.isNaN(cut) && cut >= SWAP_CLEAR && !singsOut(cur, o + dSpan, sg.out)) continue;
                double bothSing = vocalOverlap(cur, next, o, dSpan, toGrid.downbeatSec, inPerOut, sg);
                if ((Double.isNaN(bothSing) ? 0 : bothSing) > V2_CLASH_MAX) continue;
                double dDur = dGlide != null ? dGlide.total : dSpan / outRate;
                Plan p = new Plan();
                p.style = "blend";
                p.shape = "dropin";
                p.reason = why + ": a drop-in on the next song's first beat" + (k > 0 ? " (exit " + k + " bar" + (k == 1 ? "" : "s") + " earlier, off a sung line)" : "");
                p.clash = Double.isNaN(bothSing) ? 0 : bothSing;
                p.vocalsBy = heardBy;
                p.keyClash = keyClash;
                p.subBassContrast = contrast;
                p.glide = dGlide != null ? new Glide(glideQ, dBars * 4, fromGrid.beatSec) : null;
                p.harmonic = harmonic;
                p.trim = dropInTrim(loudnessTrim(cur, o, dSpan, next, toGrid.downbeatSec, dSpan * inPerOut));
                p.mixOutTrackTime = o;
                p.durationSec = dDur;
                p.mixInTrackTime = toGrid.downbeatSec;
                p.rate = dGlide != null ? dGlide.inRate[0] : rate;
                p.outRate = outRate;
                p.rampBeats = rampBeats;
                p.rampSongSec = rampSongSec;
                p.beatSec = fromGrid.beatSec;
                p.bars = dBars;
                p.barSec = dGlide != null ? dDur / dBars : fromGrid.barSec / outRate;
                p.bpm = dGlide != null ? fromGrid.bpm * Math.sqrt(glideQ) : fromGrid.bpm * outRate;
                p.outBpm = fromGrid.bpm;
                p.inBpm = toGrid.bpm;
                return p;
            }
            return null;
            };
            Plan near = dropIn.at(0, MAX_DISCARD_SEC);
            if (near != null) return near;
            // muffle: the playing song keeps its level while a low-pass closes over it, the next
            // fades in over the bars before the bass swap and takes the bass on it
            int B = effBars * 4;
            // both sing at the swap: it moves to the bar nearest the middle where they don't (versions.md "The muffle's swap")
            double usual = swap != null ? swap.at : 0.5, at = usual;
            boolean clear = !bothSungAt(cur, next, mixOut, outSpan, mixIn, inPerOut, usual, sung);
            if (!clear) {
                double f = clearSwap(cur, next, mixOut, outSpan, mixIn, inPerOut, effBars, sung);
                if (!Double.isNaN(f)) {
                    at = f;
                    clear = true;
                }
            }
            int leadBeats = (int) Math.min(MUFFLE_LEAD_BEATS, Math.round(at * B));
            double lead = leadBeats / (double) B;
            double inAtLead = mixIn + (at - lead) * outSpan * inPerOut;
            double body = bassMean(cur, mixOut, mixOut + at * outSpan);
            boolean muffleFits = !"muffle".equals(avoid) && !introShort && leadBeats >= MUFFLE_MIN_LEAD_BEATS && at + MUFFLE_EXIT_BEATS / (double) B <= 1 + 1e-6
                    && (Double.isNaN(body) || body >= MUFFLE_MIN_BODY) && inAtLead >= MUFFLE_MIN_OPENING_SEC;
            if (!muffleFits || !clear) {
                // v2's last reach (V2_LAST_REACH_SEC): a drop-in up to 24 s back, then an echo out
                Plan far = dropIn.at((int) Math.floor(MAX_DISCARD_SEC / fromGrid.barSec) + 1, V2_LAST_REACH_SEC);
                Plan e = far != null ? far : echoOrHandoff(s, cur, next, fromGrid, toGrid, pos, earliest, why + " and no drop-in or muffle fits", sung, speeds);
                // both sing on every bar: the muffle after all, before a straight hand-over
                if (!muffleFits || !e.handoff) return e;
            }
            shape = "muffle";
            muffleLead = lead;
            shapeWhy = why + ": a muffle (" + (clear ? "the playing song closes behind a low-pass" : "the last resort: both sing on every bar") + ")";
            if (swap != null && at != usual) {
                long by = Math.round((at - usual) * effBars);
                swap.at = at;
                swap.moved = "off a bar both sing on, " + (by > 0 ? "+" : "") + by + " bar" + (Math.abs(by) == 1 ? "" : "s");
            }
        }
        // (a muffle has its own rule for its swap, above; a next song that comes in late is silent where its bass is read)
        if (swap != null && shape == null && !(pick != null && pick.in != null && pick.in.delaySec > 0)) swap = bassSwap(swap, cur, next, mixOut, outSpan, mixIn, inPerOut, effBars, sung.out);

        Plan p = new Plan();
        p.style = "blend";
        p.reason = shapeWhy;
        p.shape = shape;
        p.muffleLead = muffleLead;
        p.clash = djClash;
        p.vocalsBy = vocalsBy;
        p.spot = spot;
        p.keyClash = keyClash;
        // every blend carries its glide
        p.glide = glide != null ? new Glide(glideQ, effBars * 4, fromGrid.beatSec) : null;
        p.subBassContrast = contrast;
        p.swapAt = swap != null ? swap.at : Double.NaN;
        p.swapMoved = swap != null ? swap.moved : null;
        p.harmonic = harmonic;
        p.trim = loudnessTrim(cur, mixOut, outSpan, next, mixIn, outSpan * inPerOut);
        p.mixOutTrackTime = mixOut;
        p.durationSec = dur;
        p.mixInTrackTime = mixIn;
        p.rate = glide != null ? glide.inRate[0] : rate;
        p.outRate = outRate;
        p.rampBeats = rampBeats;
        p.rampSongSec = rampSongSec;
        p.beatSec = fromGrid.beatSec;
        if (sync && glide == null && Math.abs(p.rate - 1) >= 0.002) p.glideBackPerSec = SYNC_BACK_PER_SEC;
        p.bars = effBars;
        p.barSec = glide != null ? dur / effBars : fromGrid.barSec / outRate;
        p.bpm = glide != null ? fromGrid.bpm * Math.sqrt(glideQ) : fromGrid.bpm * outRate;
        p.outBpm = fromGrid.bpm;
        p.inBpm = toGrid.bpm;
        return p;
    }

    /** planFor's drop-in search: exits from [kFrom] bars before the natural one, within [reach] s of music. */
    private interface DropIn {
        Plan at(int kFrom, double reach);
    }

    /** The phone's DJ_FILTER: incoming on its own downbeat at its own tempo. */
    static Plan filterMix(Settings s, Analysis cur, Analysis next, Grid fromGrid, Grid toGrid, int requested, double pos,
                          double earliest, String reason, Sung sung) {
        return filterMix(s, cur, next, fromGrid, toGrid, requested, pos, earliest, reason, sung, Double.NaN);
    }

    /** anchorLo: Automix v2's own filter mix (a tempo gap) is placed as its blend is, from there on (NaN: not). */
    static Plan filterMix(Settings s, Analysis cur, Analysis next, Grid fromGrid, Grid toGrid, int requested, double pos,
                          double earliest, String reason, Sung sung, double anchorLo) {
        return filterMix(s, cur, next, fromGrid, toGrid, requested, pos, earliest, reason, sung, anchorLo, s.userBars, Double.NaN);
    }

    /** picked: [requested] plays as asked (no FILTER_MAX_BARS); at: a set exit (quieterFilter's search; NaN: placed as usual). */
    static Plan filterMix(Settings s, Analysis cur, Analysis next, Grid fromGrid, Grid toGrid, int requested, double pos,
                          double earliest, String reason, Sung sung, double anchorLo, boolean picked, double at) {
        // the 8-bar cap is Automix's own: a length the user picked plays as picked
        int bars = picked ? requested : Math.min(requested, FILTER_MAX_BARS);
        double dur = bars * fromGrid.barSec;
        double mixOut = naturalMixOut(fromGrid, musicEnd(cur), dur);
        Anchor anchor = Double.isNaN(at) && !Double.isNaN(anchorLo) ? anchoredMixOut(cur, fromGrid, dur, anchorLo, sung.out) : null;
        if (anchor != null) mixOut = anchor.mixOut;
        if (!Double.isNaN(at)) mixOut = at;   // unmatchedMix's search: a set exit
        if (mixOut < pos) mixOut = phraseAtOrAfter(fromGrid, earliest);
        if (mixOut < earliest) mixOut = downbeatAtOrAfter(fromGrid, earliest);
        double room = cur.durationSec - 0.3 - mixOut;
        if (dur > room) {
            bars = (int) Math.max(1, Math.floor(room / fromGrid.barSec));
            dur = bars * fromGrid.barSec;
        }
        if (room < fromGrid.barSec) return fallback(cur, next, earliest, reason);
        double mixIn = toGrid != null ? toGrid.downbeatSec : Math.min(Double.isNaN(next.introEndSec) ? 0 : next.introEndSec, 1);
        double clash = or0(vocalOverlap(cur, next, mixOut, dur, mixIn, 1, sung));
        Plan p = new Plan();
        p.style = "filter";
        p.reason = reason;
        p.clash = clash;
        p.anchor = anchor;
        p.mixOutTrackTime = mixOut;
        p.durationSec = dur;
        p.mixInTrackTime = mixIn;
        p.rate = 1;
        p.bars = bars;
        p.barSec = fromGrid.barSec;
        p.bpm = fromGrid.bpm;
        p.inBpm = toGrid != null ? toGrid.bpm : Double.NaN;
        return p;
    }

    // ───────── AutoDJ: upstream phone ideas ─────────
    static final double VOCAL_SUNG = 0.25;
    static final double MAX_DISCARD_SEC = 12;
    // Automix v2's last reach (2026-12-01): Spotify's mixes leave the playing song a median 28 s before its
    // music ends; where every exit within 12 s has both songs singing (or no unsung beat to echo), v2 looks
    // up to 24 s back before it gives up a move
    static final double V2_LAST_REACH_SEC = 24;
    static final double MAX_IN_SKIP = 0.25;

    /** 2 bars, 4 where that is under 4 s. */
    static int keyClashBars(Grid g) {
        return 2 * g.barSec >= 4 ? 2 : 4;
    }

    /**
     * The window's limits as the planner clamps them (editor.md §6, automix.js windowLimits), in song
     * seconds, {outLo, outHi, inLo, inHi}: A's mix-out from the earliest it can still start (with the
     * tempo ramp before a blend) to where A still plays a bar of the window (length − 0.3 − a bar: a
     * placed window may run through a fading outro and past A's end, as Spotify's do, A playing out
     * inside the mix); B's mix-in from 0 to where the window ends 0.3 s before B's end.
     */
    public static double[] windowLimits(Plan m, double outDur, double inDur, double earliest) {
        boolean blend = m != null && "blend".equals(m.style) && m.beatSec > 0 && m.bars > 0;
        double outSpan = blend ? m.bars * 4 * m.beatSec : m != null ? m.durationSec : 0;
        double inSpan = blend ? outSpan * (m.glide != null && m.glide.q > 0 ? 1 / m.glide.q : m.rate / m.outRate) : outSpan * (m != null && m.handoff && m.speedIn > 0 ? m.speedIn : 1);
        double dur = outDur > 0 ? outDur : 0;
        double lo = Math.max(0, earliest > 0 ? earliest : 0) + (blend && m.rampSongSec > 0 ? m.rampSongSec : 0);
        // (a hand-over keeps its whole length inside the song, as overlap clamps it)
        double hi = m != null && m.handoff ? dur - 0.1 - outSpan * (m.speedOut > 0 ? m.speedOut : 1) : dur - 0.3 - lastBar(outSpan, blend ? 4 * m.beatSec : m != null ? m.barSec : 0);
        // (B's cue jumps, mix-file.md rule 2: B plays straight from its mix-in only up to its first cue)
        double cue = m != null && m.cuesIn != null && m.cuesIn.length > 0 && m.cuesIn[0][0] > 0 ? m.cuesIn[0][0] * (m.rate > 0 ? m.rate : 1) : Double.POSITIVE_INFINITY;
        return new double[]{lo, Math.max(lo, hi), 0, Math.max(0, (inDur > 0 ? inDur : 0) - 0.3 - Math.min(inSpan, cue))};
    }

    /**
     * What of a placed window A must still play (editor.md §6, ruled 2026-12-08 [all]): a bar of it,
     * the span itself when shorter, 2 s with no tempo. The rest may run past A's end (Spotify's Sorry
     * -> One Dance, 6 s past Sorry's end on its DJ club Mixes): A plays out inside the mix.
     */
    static double lastBar(double span, double barSec) {
        return Math.min(span, barSec > 0 ? barSec : 2);
    }

    static Analysis musicEnd(Analysis a) {
        double end = a.contentEndSec;
        if (!(end > 0) || end >= a.durationSec - 1) return a;
        Analysis o = a.copy();
        o.durationSec = Math.max(end, a.durationSec - 20);
        return o;
    }

    /** The next song's first phrase at full energy: where a blend into it should end. */
    static double fullEnergyPhrase(Analysis next, Grid tg) {
        return phraseAtOrAfter(tg, Math.max(or0(next.introEndSec), tg.downbeatSec));
    }

    static double capIncomingSkip(Analysis next, Grid toGrid, double mixIn) {
        double cap = next.durationSec > 0 ? next.durationSec * MAX_IN_SKIP : Double.POSITIVE_INFINITY;
        if (mixIn <= cap) return mixIn;
        return Math.max(toGrid.downbeatSec, mixIn - Math.ceil((mixIn - cap) / toGrid.barSec) * toGrid.barSec);
    }

    /** Sung or not at song second t: 1/0 from lyric spans, else the mask; NaN where neither knows. */
    static double vocalAt(Analysis a, double t, double[][] spans) {
        if (spans != null) {
            for (double[] x : spans) if (t >= x[0] && t < x[1]) return 1;
            return 0;
        }
        for (Analysis.VocalWindow w : a.vocals) {
            long i = Math.round((t - w.startSec) * w.fps);
            if (i >= 0 && i < w.curve.length) return w.curve[(int) i];
        }
        return Double.NaN;
    }

    /** The share of the blend where both sing; NaN when the sources cover under half of it. */
    static double vocalOverlap(Analysis cur, Analysis next, double mixOut, double outSpan, double mixIn, double inPerOut, Sung sung) {
        int both = 0, n = 0, steps = 0;
        for (double t = mixOut; t < mixOut + outSpan; t += 0.05) {
            steps++;
            double a = vocalAt(cur, t, sung.out), b = vocalAt(next, mixIn + (t - mixOut) * inPerOut, sung.in);
            if (Double.isNaN(a) || Double.isNaN(b)) continue;
            n++;
            if (a >= VOCAL_SUNG && b >= VOCAL_SUNG) both++;
        }
        return steps > 0 && n >= steps * 0.5 ? both / (double) n : Double.NaN;
    }

    /** AutoMix's fallback: a plain 12 s equal-power fade that ends with the song. */
    static Plan fallback(Analysis cur, Analysis next, double earliest, String reason) {
        double picked = pinnedSec(cur);   // a length picked: the crossfade runs it
        double len = Double.isNaN(picked) ? FALLBACK_SEC : picked;
        double target = cur.durationSec - 0.3 - len;
        double mixOut = Math.max(earliest, target);
        double dur = Math.max(0, Math.min(len, cur.durationSec - 0.3 - mixOut));
        Plan p = new Plan();
        p.style = "crossfade";
        p.fallback = true;
        p.reason = reason;
        p.mixOutTrackTime = mixOut;
        p.durationSec = dur;
        p.mixInTrackTime = Double.isNaN(next.introEndSec) ? 0 : next.introEndSec;
        p.rate = 1;
        p.bars = 0;
        p.barSec = 0;
        return p;
    }

    public static boolean gridOk(Analysis a) {
        return gridOf(a) != null && a.gridConfidence >= MIN_GRID_CONFIDENCE;
    }

    // ───────── Automix v2: versions.md ─────────
    // 12% (8% until 2026-12-01: too many pairs unmatched): over 4% the glide plays it, each song at x1.0 at its
    // loud end. The loop mix keeps 8% (planLoopMix): both loops are heard at the ramped tempo
    static final double V2_MAX_STRETCH = 0.12, V2_LOOP_MAX_STRETCH = 0.08, V2_MAX_CONSTANT = 0.04;
    static final double V2_SUB_BASS_VETO = 0.9;
    public static final double V2_SWITCH_SEC = 1.5;
    static final double SWAP_SINGING = 0.5;
    /** Not final only so analysis-cases' threshold test (AnalysisCases.layer2) can move it by 5%; nothing else writes it. */
    static double SWAP_CLEAR = 0.3;
    static final double V2_CLASH_MAX = 0.3;
    /** The blend of a pair without the curves the search reads. */
    static final int PLAIN_BARS = 4;
    static final int DROP_IN_BARS = 2;
    static final int MUFFLE_LEAD_BEATS = 8, MUFFLE_MIN_LEAD_BEATS = 4, MUFFLE_EXIT_BEATS = 2;
    static final double MUFFLE_MIN_BODY = 0.3, MUFFLE_MIN_OPENING_SEC = 2;
    static final double BRIDGE_MIN_SEC = 4, BRIDGE_MAX_SEC = 12, BRIDGE_MAX_SKIP_SEC = 16, BEATLESS = 0.3;
    static final double TRUSTED_KEY = 0.65;
    static final double CLASH_CORRELATION = -0.3, CLASH_CONFIDENCE = 0.5, KEY_CONTEXT_SEC = 24;
    static final double TRIM_TOLERANCE_DB = 1, TRIM_MAX_DB = 6;

    /** The speed-up a pair needs, however it is split. */
    static double stretchOf(double ratio) {
        return Math.max(ratio, 1 / ratio) - 1;
    }

    /** A glide as the plan states it: the folded tempo ratio (next / playing), its beats, the playing song's beat. */
    public static final class Glide {
        public final double q, beatOutSec;
        public final int beats;

        Glide(double q, int beats, double beatOutSec) {
            this.q = q;
            this.beats = beats;
            this.beatOutSec = beatOutSec;
        }
    }

    /** glideSteps: each beat's rate on both songs, its output length and start, the next song's beat. */
    public static final class GlideSteps {
        public double[] outRate, inRate, dur, at;
        public double total, beatInSec;
    }

    /**
     * v2's glide, one step per beat of the blend: the shared tempo moves geometrically from the
     * playing song's to the next one's; beat k plays the playing song at q^x and the next at
     * q^(x - 1), x = (k + 0.5) / beats, so both play one beat of their own in the same output time.
     */
    public static GlideSteps glideSteps(double q, int beats, double beatOutSec) {
        GlideSteps g = new GlideSteps();
        g.outRate = new double[beats];
        g.inRate = new double[beats];
        g.dur = new double[beats];
        g.at = new double[beats];
        double t = 0;
        for (int k = 0; k < beats; k++) {
            double x = (k + 0.5) / beats;
            g.outRate[k] = Math.pow(q, x);
            g.inRate[k] = Math.pow(q, x - 1);
            g.at[k] = t;
            g.dur[k] = beatOutSec / g.outRate[k];
            t += g.dur[k];
        }
        g.total = t;
        g.beatInSec = beatOutSec / q;
        return g;
    }

    /** The two songs' sub-bass ratios apart, or NaN. */
    static double subBassContrast(Analysis a, Analysis b) {
        if (a == null || b == null || Double.isNaN(a.subBassRatio) || Double.isNaN(b.subBassRatio)) return Double.NaN;
        return Math.abs(a.subBassRatio - b.subBassRatio);
    }

    // keys
    public static final class Harmonic {
        public double score, confidence, keyScore = Double.NaN, chromaScore = Double.NaN;
        public boolean severeClash, shortBlend;
    }

    private static final String[] KEY_NAMES = {"C", "B#", "C#", "DB", "D", "D#", "EB", "E", "FB", "F", "E#", "F#", "GB", "G", "G#", "AB", "A", "A#", "BB", "B", "CB"};
    private static final int[] KEY_ROOTS = {0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 8, 8, 9, 10, 10, 11, 11};

    // (compiled once: every plan reads several key names)
    private static final Pattern KEY = Pattern.compile("^(\\S+)\\s+(major|minor)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern SHARP = Pattern.compile("♯"), FLAT = Pattern.compile("♭");

    /** {root, minor ? 1 : 0}, or null. */
    static int[] parsedKey(String name) {
        if (name == null) return null;
        java.util.regex.Matcher m = KEY.matcher(name.trim());
        if (!m.matches()) return null;
        String root = FLAT.matcher(SHARP.matcher(m.group(1).toUpperCase(Locale.ROOT)).replaceFirst("#")).replaceFirst("B");
        for (int i = 0; i < KEY_NAMES.length; i++) if (KEY_NAMES[i].equals(root)) return new int[]{KEY_ROOTS[i], m.group(2).equalsIgnoreCase("minor") ? 1 : 0};
        return null;
    }

    static double keyRelationship(int[] a, int[] b) {
        if (a == null || b == null) return Double.NaN;
        int cw = (b[0] - a[0] + 12) % 12, d = Math.min(cw, 12 - cw);
        if (a[1] != b[1]) {
            if ((a[1] == 0 && cw == 9) || (a[1] == 1 && cw == 3)) return 0.95;
            return d == 0 ? 0.7 : d == 5 ? 0.55 : d == 6 ? 0.05 : 0.35;
        }
        return d == 0 ? 1 : d == 5 ? 0.85 : d == 2 ? 0.65 : d == 1 ? 0.3 : d == 6 ? 0 : 0.45;
    }

    static double cosine(double[] a, double[] b) {
        if (a == null || a.length != 12 || b == null || b.length != 12) return Double.NaN;
        double dot = 0, pa = 0, pb = 0;
        for (int k = 0; k < 12; k++) {
            dot += a[k] * b[k];
            pa += a[k] * a[k];
            pb += b[k] * b[k];
        }
        return pa > 0 && pb > 0 ? clamp(dot / Math.sqrt(pa * pb), 0, 1) : Double.NaN;
    }

    /** The keys on v2's table (0.7) and the whole-song pitch profiles (0.3); severe under 0.2, short under 0.55. */
    static Harmonic harmonicEvidence(Analysis a, Analysis b) {
        double keyScore = keyRelationship(parsedKey(a.keyName), parsedKey(b.keyName));
        double chromaScore = cosine(a.chroma, b.chroma);
        double score = !Double.isNaN(keyScore) && !Double.isNaN(chromaScore) ? keyScore * 0.7 + chromaScore * 0.3
                : !Double.isNaN(keyScore) ? keyScore : !Double.isNaN(chromaScore) ? chromaScore : 0.5;
        double confidence = Math.sqrt(clamp(a.keyConfidence, 0, 1) * clamp(b.keyConfidence, 0, 1));
        Harmonic h = new Harmonic();
        h.score = r3(score);
        h.confidence = r3(confidence);
        h.keyScore = r3(keyScore);
        h.chromaScore = r3(chromaScore);
        h.severeClash = confidence >= TRUSTED_KEY && score < 0.2;
        h.shortBlend = confidence >= TRUSTED_KEY && score < 0.55;
        return h;
    }

    /** {profile[12], mean weight} over [from, to], or null. */
    static double[][] chromaProfile(Analysis a, double from, double to) {
        Analysis.ChromaCurve c = a == null ? null : a.chromaCurve;
        if (c == null || c.values.length == 0 || !(to >= from)) return null;
        double[] profile = new double[12];
        double weight = 0;
        int frames = 0;
        for (int i = 0; i < c.values.length; i++) {
            double t = c.start + i * c.step;
            double[] f = c.values[i];
            if (t < from || t > to || f == null) continue;
            for (int k = 0; k < 12; k++) profile[k] += f[k] * c.weights[i];
            weight += c.weights[i];
            frames++;
        }
        return frames > 0 ? new double[][]{profile, {weight / frames}} : null;
    }

    static double pearson(double[] a, double[] b) {
        double ma = 0, mb = 0;
        for (double v : a) ma += v;
        for (double v : b) mb += v;
        ma /= a.length;
        mb /= b.length;
        double cov = 0, pa = 0, pb = 0;
        for (int k = 0; k < a.length; k++) {
            cov += (a[k] - ma) * (b[k] - mb);
            pa += (a[k] - ma) * (a[k] - ma);
            pb += (b[k] - mb) * (b[k] - mb);
        }
        return pa > 0 && pb > 0 ? cov / Math.sqrt(pa * pb) : 0;
    }

    static double tonality(double[][] side) {
        double total = 0, max = Double.NEGATIVE_INFINITY;
        for (double v : side[0]) {
            total += v;
            max = Math.max(max, v);
        }
        if (!(total > 0)) return 0;
        return clamp((max / (total / 12) - 1.3) / 0.4, 0, 1) * clamp(side[1][0], 0, 1);
    }

    /** Where the two songs meet: {correlation, confidence, severe ? 1 : 0}, or null (no chroma). */
    static double[] overlapHarmony(Analysis cur, Analysis next, double outFrom, double outTo, double inFrom, double inTo) {
        double[][] left = chromaProfile(cur, Math.min(outFrom, outTo - KEY_CONTEXT_SEC), outTo);
        double[][] right = chromaProfile(next, inFrom, Math.max(inTo, inFrom + KEY_CONTEXT_SEC));
        if (left == null || right == null) return null;
        double confidence = Math.min(tonality(left), tonality(right)), correlation = pearson(left[0], right[0]);
        return new double[]{r3(correlation), r3(confidence), correlation <= CLASH_CORRELATION && confidence >= CLASH_CONFIDENCE ? 1 : 0};
    }

    // loudness
    public static final class Trim {
        public double diffDb, outDb, inDb;

        Trim(double diffDb, double outDb, double inDb) {
            this.diffDb = diffDb;
            this.outDb = outDb;
            this.inDb = inDb;
        }
    }

    /** A region's EBU R128 gated loudness from the song's 100 ms levels, or NaN. */
    static double regionLoudness(Analysis a, double from, double dur) {
        Analysis.Curve c = a == null ? null : a.loudnessCurve;
        if (c == null || c.values.length == 0 || !(dur > 0)) return Double.NaN;
        int i0 = (int) Math.max(0, Math.round((from - c.start) / c.step));
        int i1 = (int) Math.min(c.values.length, Math.round((from + dur - c.start) / c.step));
        if (i1 <= i0) return Double.NaN;
        double[] p = new double[i1 - i0];
        for (int i = i0; i < i1; i++) p[i - i0] = Math.pow(10, c.values[i] / 10);
        List<Double> loud = new ArrayList<>();
        for (int i = 0; i + 4 <= p.length; i++) {
            double x = (p[i] + p[i + 1] + p[i + 2] + p[i + 3]) / 4;
            if (lufs(x) > -70) loud.add(x);
        }
        if (loud.isEmpty()) {
            double s = 0;
            for (double v : p) s += v;
            return Math.max(-70, lufs(s / p.length));
        }
        double s = 0;
        for (double x : loud) s += x;
        double rel = lufs(s / loud.size()) - 10;
        double t = 0;
        int n = 0;
        for (double x : loud) {
            if (lufs(x) > rel) {
                t += x;
                n++;
            }
        }
        return lufs(t / n);
    }

    private static double lufs(double x) {
        return -0.691 + 10 * Math.log10(x + 1e-30);
    }

    /** The whole song's loudness (regionLoudness over it), once per curve and length: the trim reads it every tick. */
    static double wholeLoudness(Analysis a) {
        if (a == null || a.loudnessCurve == null) return regionLoudness(a, 0, a == null ? 0 : a.durationSec);
        List<Object> key = Arrays.asList(a.loudnessCurve, a.durationSec);
        Double hit = WHOLE_LOUDNESS.get(key);
        if (hit == null) WHOLE_LOUDNESS.put(key, hit = regionLoudness(a, 0, a.durationSec));
        return hit;
    }

    /** Each region against its whole song; more than 1 dB apart, the louder side is trimmed (at most 6 dB). */
    static Trim loudnessTrim(Analysis cur, double outFrom, double outDur, Analysis next, double inFrom, double inDur) {
        double o = regionLoudness(cur, outFrom, outDur), i = regionLoudness(next, inFrom, inDur);
        double ow = wholeLoudness(cur), iw = wholeLoudness(next);
        if (Double.isNaN(o) || Double.isNaN(i) || Double.isNaN(ow) || Double.isNaN(iw)) return null;
        double diff = (o - ow) - (i - iw);
        if (Math.abs(diff) <= TRIM_TOLERANCE_DB) return new Trim(r1(diff), 0, 0);
        double t = r1(Math.min(Math.abs(diff), TRIM_MAX_DB));
        return diff > 0 ? new Trim(r1(diff), -t, 0) : new Trim(r1(diff), 0, -t);
    }

    // ───────── Automix v2: where the blend sits (versions.md "Where the blend sits") ─────────
    // the mix-out's anchor (automix.js anchoredMixOut)
    static final double ANCHOR_SEARCH_SEC = 60, ANCHOR_SEARCH_SHARE = 0.4, ANCHOR_SIDE_SEC = 2, ANCHOR_STEP_SEC = 0.5;
    static final double NOVELTY_MIN = 0.14, NOVELTY_MERGE_SEC = 4, AUDIBLE_SHARE = 0.1;
    static final double OUTRO_BELOW = 0.6, OUTRO_MIN_SEC = 6, OUTRO_NOT_BEFORE = 0.6, OUTRO_MAX_EARLY_SEC = 20;

    private static double anchorSource(String kind) {
        return kind.equals("change") || kind.equals("outro") ? 4 : kind.equals("end") ? 3 : 2;
    }

    /** The loudness curve as amplitude, mean over [from, to); NaN: none there. */
    static double ampMean(Analysis a, double from, double to) {
        Analysis.Curve c = a == null ? null : a.loudnessCurve;
        if (c == null || c.values == null || c.values.length == 0) return Double.NaN;
        int i0 = (int) Math.max(0, Math.floor((from - c.start) / c.step));
        int i1 = (int) Math.min(c.values.length, Math.ceil((to - c.start) / c.step));
        if (i1 <= i0) return Double.NaN;
        double s = 0;
        for (int i = i0; i < i1; i++) s += Math.pow(10, c.values[i] / 20);
        return s / (i1 - i0);
    }

    static double or0(double x) {
        return Double.isNaN(x) ? 0 : x;
    }

    /** The song's 85th-percentile second (amplitude): its usual level; NaN: none. Once per curve and length: every plan reads it. */
    static double usualLevel(Analysis a) {
        if (a.loudnessCurve == null) return usualLevelWalk(a);
        List<Object> key = Arrays.asList(a.loudnessCurve, a.durationSec);
        Double hit = USUAL_LEVEL.get(key);
        if (hit == null) USUAL_LEVEL.put(key, hit = usualLevelWalk(a));
        return hit;
    }

    static double usualLevelWalk(Analysis a) {
        List<Double> xs = new ArrayList<>();
        for (double t = 0; t + 1 <= a.durationSec; t += 1) {
            double v = ampMean(a, t, t + 1);
            if (!Double.isNaN(v)) xs.add(v);
        }
        if (xs.isEmpty()) return Double.NaN;
        Collections.sort(xs);
        return xs.get(Math.min(xs.size() - 1, (int) Math.floor(xs.size() * 0.85)));
    }

    /** The last half second at a tenth of the usual level, within the music. */
    static double audibleEnd(Analysis a, double level) {
        double t = Math.min(musicEnd(a).durationSec, a.durationSec - 0.3);
        while (t > a.durationSec / 2 && or0(ampMean(a, t - ANCHOR_STEP_SEC, t)) < AUDIBLE_SHARE * level) t -= ANCHOR_STEP_SEC;
        return t;
    }

    private static double meanOf(double[] xs, int from, int to) {
        double s = 0;
        for (int i = from; i < to; i++) s += xs[i];
        return s / (to - from);
    }

    private static final class Cand {
        final String kind;
        final double sec, end, conf, stab;
        /** 1 - its sung risk over the 1.5 s before its end (0.35: unknown). */
        double clean;

        Cand(String kind, double sec, double end, double conf, double stab) {
            this.kind = kind;
            this.sec = sec;
            this.end = end;
            this.conf = conf;
            this.stab = stab;
        }
    }

    /**
     * Candidates over the playing song's last min(60 s, 40%), each a mix-out on its end grid
     * [g] for a blend of [span] song seconds starting no earlier than [lo], scored by v2's
     * rules; null when none fits (the natural point then).
     */
    static Anchor anchoredMixOut(Analysis cur, Grid g, double span, double lo, double[][] sung) {
        // the song's walks once per song, grid, span and spans (they don't move with lo); only lo moves each tick
        List<Object> key = Arrays.asList(cur.loudnessCurve, cur.bassCurve, cur.vocals, cur.durationSec, cur.contentEndSec,
                cur.gridConfidence, g.downbeatSec, g.beatSec, g.barSec, g.phraseSec, span, new Deep(sung));
        AnchorCands ac = ANCHOR_CANDS.get(key);
        if (ac == null) ANCHOR_CANDS.put(key, ac = anchorCands(cur, g, span, sung));
        if (ac.cands == null) return null;
        Anchor best = null;
        for (Cand c : ac.cands) {
            double start = c.end - span, cut = Math.max(0, ac.keepUntil - c.end);
            if (start < lo - 1e-6 || start < ac.dur / 2 || c.end > ac.audible + 1e-6 || c.end > ac.dur - 0.3 || cut > MAX_DISCARD_SEC) continue;
            double score = anchorSource(c.kind) / 4 * 0.2 + c.conf * 0.55 + c.stab * 0.15 + c.clean * 0.1 - cut / MAX_DISCARD_SEC * 0.15;
            if (best == null || score > best.score + 1e-9) {
                best = new Anchor();
                best.kind = c.kind;
                best.sec = Math.round(c.sec * 1000) / 1000.0;
                best.mixOut = start;
                best.score = Math.round(score * 1000) / 1000.0;
            }
        }
        return best;
    }

    /** The anchor search's candidates (null: no curves to search), with what a tick's choice reads. */
    static final class AnchorCands {
        List<Cand> cands;
        double audible, keepUntil, dur;
    }

    private static AnchorCands anchorCands(Analysis cur, Grid g, double span, double[][] sung) {
        AnchorCands out = new AnchorCands();
        if (cur.loudnessCurve == null || cur.loudnessCurve.values == null || cur.loudnessCurve.values.length == 0
                || cur.bassCurve == null || cur.bassCurve.values == null || cur.bassCurve.values.length == 0) return out;
        double level = usualLevel(cur);
        if (!(level > 0)) return out;
        double dur = cur.durationSec;
        double audible = audibleEnd(cur, level);
        double from = Math.max(dur / 2, audible - Math.min(ANCHOR_SEARCH_SEC, ANCHOR_SEARCH_SHARE * dur));
        java.util.function.DoubleBinaryOperator E = (x, y) -> Math.min(1.5, or0(ampMean(cur, x, y)) / level);
        java.util.function.DoubleBinaryOperator L = (x, y) -> Math.min(1.5, or0(bassMean(cur, x, y)));
        java.util.function.DoubleBinaryOperator V = (x, y) -> or0(voiceRisk(cur, x, y, sung));
        // how steady the energy is over [x, x + 2 s): 1 - 2 x its spread in half seconds
        java.util.function.DoubleUnaryOperator steady = (x) -> {
            double[] e = new double[4];
            for (int k = 0; k < 4; k++) e[k] = E.applyAsDouble(x + k * 0.5, x + k * 0.5 + 0.5);
            double m = meanOf(e, 0, 4), v = 0;
            for (double y : e) v += (y - m) * (y - m);
            return clamp(1 - 2 * Math.sqrt(v / 4), 0, 1);
        };
        double grid = clamp(Double.isNaN(cur.gridConfidence) ? 0 : cur.gridConfidence, 0, 1);
        List<Cand> cands = new ArrayList<>();
        // a section change: the novelty (energy 0.55, low end 0.25, voice 0.2), the 2 s after against the 2 s before
        List<double[]> frames = new ArrayList<>();
        for (double t = from + ANCHOR_SIDE_SEC; t <= audible - ANCHOR_SIDE_SEC; t += ANCHOR_STEP_SEC) {
            double a0 = t - ANCHOR_SIDE_SEC, b1 = t + ANCHOR_SIDE_SEC;
            double n = Math.abs(E.applyAsDouble(t, b1) - E.applyAsDouble(a0, t)) / 1.5 * 0.55
                    + Math.abs(L.applyAsDouble(t, b1) - L.applyAsDouble(a0, t)) / 1.5 * 0.25
                    + Math.abs(V.applyAsDouble(t, b1) - V.applyAsDouble(a0, t)) * 0.2;
            frames.add(new double[]{t, clamp(n, 0, 1)});
        }
        List<double[]> peaks = new ArrayList<>();
        for (int i = 1; i < frames.size() - 1; i++) {
            double[] f = frames.get(i);
            if (f[1] < NOVELTY_MIN || f[1] < frames.get(i - 1)[1] || f[1] < frames.get(i + 1)[1]) continue;
            double[] last = peaks.isEmpty() ? null : peaks.get(peaks.size() - 1);
            if (last != null && f[0] - last[0] < NOVELTY_MERGE_SEC) {
                if (f[1] > last[1]) peaks.set(peaks.size() - 1, f);
                continue;
            }
            peaks.add(f);
        }
        for (double[] p : peaks) {
            double end = g.downbeatSec + Math.round((p[0] - g.downbeatSec) / g.barSec) * g.barSec;
            double stab = Math.max(steady.applyAsDouble(p[0] - ANCHOR_SIDE_SEC), steady.applyAsDouble(p[0]));
            cands.add(new Cand("change", end, end, clamp(p[1] * 0.65 + grid * 0.2 + stab * 0.15, 0, 1), stab));
        }
        // the outro, walking back from the end: energy over 3 s under 0.6 of the song's median to the end, 6 s or
        // more; the blend ENDS on the phrase that opens it (else the first beat in it), so the next song
        // is in by the time the playing one drops. Its music doesn't count as cut.
        List<Double> sl = new ArrayList<>();
        for (double t = 0; t + 1 <= audible; t += 1) sl.add(or0(ampMean(cur, t, t + 1)));
        double[] secs = new double[sl.size()];
        for (int i = 0; i < secs.length; i++) secs[i] = sl.get(i);
        double keepUntil = audible;   // the music a blend ending early cuts: up to the outro
        if (secs.length > 0) {
            double[] sorted = secs.clone();
            Arrays.sort(sorted);
            double body = sorted[secs.length / 2];
            int o = secs.length - 1;
            while (o >= 0 && meanOf(secs, Math.max(0, o - 1), Math.min(secs.length, o + 2)) < OUTRO_BELOW * body) o--;
            o++;
            if (body > 0 && secs.length - o >= OUTRO_MIN_SEC && o >= OUTRO_NOT_BEFORE * dur && o >= audible - OUTRO_MAX_EARLY_SEC) {
                double phrase = g.downbeatSec + Math.floor((o + 2 * g.beatSec - g.downbeatSec) / g.phraseSec) * g.phraseSec;
                double start = o - phrase <= g.barSec ? phrase : g.downbeatSec + Math.ceil((o - g.downbeatSec) / g.beatSec) * g.beatSec;
                double drop = 1 - meanOf(secs, o, secs.length) / body, stab = steady.applyAsDouble(start);
                cands.add(new Cand("outro", start, start, clamp(drop * 0.65 + grid * 0.2 + stab * 0.15, 0, 1), stab));
                keepUntil = Math.min(audible, start);
            }
        }
        // the end of the music (today's point), and each downbeat in the search as downbeat evidence
        double natural = naturalMixOut(g, musicEnd(cur), span) + span;
        cands.add(new Cand("end", natural, natural, 0.5, steady.applyAsDouble(natural - ANCHOR_SIDE_SEC)));
        for (double t = g.downbeatSec + Math.ceil((from - g.downbeatSec) / g.barSec) * g.barSec; t <= audible; t += g.barSec) {
            double stab = steady.applyAsDouble(t - ANCHOR_SIDE_SEC);
            cands.add(new Cand("downbeat", t, t, Math.min(0.6, grid * 0.35 + stab * 0.35 + (1 - V.applyAsDouble(t - 1, t + 1)) * 0.3), stab));
        }
        // what each candidate is, whatever the tick: its sung risk at the hand-over
        for (Cand c : cands) {
            double risk = voiceRisk(cur, c.end - 1.5, c.end, sung);
            c.clean = Double.isNaN(risk) ? 0.35 : 1 - risk;
        }
        out.cands = cands;
        out.audible = audible;
        out.keepUntil = keepUntil;
        out.dur = dur;
        return out;
    }

    /**
     * Automix v2, a pair too far apart in tempo to beatmatch (versions.md "Tempo too far apart"):
     * the beatless bridge, else a change as radio does it (segue), else a filter mix at an anchor, else (both would sing over the filter
     * mix) an echo out at one, else a shorter or earlier filter mix, else an echo out up to 24 s back,
     * else the hand-over. Also the next song with no beat grid ([toGrid] null, 2026-12-01).
     */
    static Plan unmatchedMix(Settings s, Analysis cur, Analysis next, Grid fromGrid, Grid toGrid, double pos, double earliest, String why, Sung sung, boolean speeds) {
        double[] b = new double[3];
        if (beatlessBridge(cur, next, sung, b) == null && b[0] >= earliest) return handoff(cur, next, earliest, why, sung);
        Plan radio = segue(cur, next, fromGrid, earliest, why, sung);
        if (radio != null) return radio;
        double lo = Math.max(earliest, pos);
        String avoid = s.noHistory ? null : avoidedMove();
        String fWhy = why + ": a filter mix (no beat match)";
        Plan f = filterMix(s, cur, next, fromGrid, toGrid, filterBars(s, cur, next, fromGrid, toGrid), pos, earliest,
                fWhy, sung, lo);
        if ("filter".equals(f.style) && f.clash <= V2_CLASH_MAX && !"filter".equals(avoid)) return f;
        boolean search = "filter".equals(f.style) && !"filter".equals(avoid) && !s.userBars;
        String sang = !"filter".equals(f.style) ? "" : "filter".equals(avoid) ? ", a filter mix the last two times"
                : f.clash > V2_CLASH_MAX ? ", both would sing " + Math.round(f.clash * 100) + "% of a filter mix" : "";
        // playlist speeds (spotify-mixes.md rule 10): no echo out, a blend at x1 that would not keep B
        // at speedIn through the mix (upstream audit 1a #1)
        boolean noEcho = "echo".equals(avoid) || speeds;
        Plan e = noEcho ? null : echoOut(cur, next, fromGrid, toGrid, lo, why + sang + ": an echo out (no beat match)", sung);
        if (e != null) return e;
        // no echo out: a shorter filter mix, or one further back, then an echo out up to 24 s back
        Plan q2 = search ? quieterFilter(s, cur, next, fromGrid, toGrid, f, pos, earliest, fWhy, lo, 2, sung) : null;
        if (q2 != null) return q2;
        Plan e2 = noEcho ? null : echoOut(cur, next, fromGrid, toGrid, lo, why + sang + ": an echo out (no beat match, the song sings to its end)", sung, V2_LAST_REACH_SEC);
        // (the reason as spotify-mixes.md rule 10 and automix.js word it)
        return e2 != null ? e2 : handoff(cur, next, earliest, why + sang + ", and no " + ("echo".equals(avoid) ? "third echo out in a row or " : "")
                + "filter mix" + (speeds ? " (no echo out at a playlist speed)" : " or echo out") + " fits", sung);
    }

    /**
     * A filter mix whose two songs sang at once: the same exit with fewer bars (down to [min]), then
     * exits up to 12 s of music earlier (POL MAX_DISCARDED_MUSIC_SECONDS), each length longest first;
     * the first where they sing under V2_CLASH_MAX of it; tried after the echo out, which lays no
     * voices over each other (Spotify's mixes, 331 pairs: 4 bars a fifth of the time, 2 bars 4%).
     */
    static Plan quieterFilter(Settings s, Analysis cur, Analysis next, Grid g, Grid toGrid, Plan f, double pos, double earliest,
                              String reason, double lo, int min, Sung sung) {
        List<Integer> lengths = new ArrayList<>();
        for (int b : new int[]{f.bars, 4, 2}) if (b <= f.bars && b >= min && !lengths.contains(b)) lengths.add(b);
        for (int k = 0; k * g.barSec <= MAX_DISCARD_SEC; k++) {
            for (int bars : lengths) {
                if (k == 0 && bars == f.bars) continue;
                double at = f.mixOutTrackTime + (f.bars - bars) * g.barSec - k * g.barSec;
                if (at < lo - 1e-6) continue;
                Plan c = filterMix(s, cur, next, g, toGrid, bars, pos, earliest,
                        reason + " (" + bars + " bars" + (k > 0 ? ", exit " + k + " bar" + (k == 1 ? "" : "s") + " earlier" : "") + ", off a sung line)",
                        sung, Double.NaN, true, at);
                if ("filter".equals(c.style) && c.bars == bars && c.clash <= V2_CLASH_MAX) return c;
            }
        }
        return null;
    }

    /**
     * No blend fits (the productions or keys clash, no intro, no room): an echo out, the playing song's
     * dry sound gone on the catch, before a straight hand-over (2026-12-01; versions.md "Beatmatch or do nothing").
     */
    static Plan echoOrHandoff(Settings s, Analysis cur, Analysis next, Grid fromGrid, Grid toGrid, double pos, double earliest, String why,
                              Sung sung, boolean speeds) {
        String avoid = s.noHistory ? null : avoidedMove();
        double lo = Math.max(earliest, pos);
        boolean no = "echo".equals(avoid) || speeds;
        Plan e = no ? null : echoOut(cur, next, fromGrid, toGrid, lo, why + ": an echo out", sung);
        if (e == null && !no) e = echoOut(cur, next, fromGrid, toGrid, lo, why + ": an echo out (the song sings to its end)", sung, V2_LAST_REACH_SEC);
        return e != null ? e : handoff(cur, next, earliest, why + ", and no echo out fits", sung);
    }

    // ---------------------------------------------------------------------------------------------
    // the adlib outro (versions.md "Adlib outro")

    static final double SINGS_OUT_TAIL_SEC = 4, LINE_PAUSE_SEC = 2;

    /**
     * From [time] to the music's end the voice never pauses 2 s for a line to finish, while the beat
     * is gone over the last 4 s (beat presence under 0.5 at 2 s and at 0.5 s before the end). Any
     * exit cuts such a voice, the song's own end included, so an exit may cut it.
     */
    static boolean singsOut(Analysis a, double time, double[][] spans) {
        double end = Math.min(musicEnd(a).durationSec, a.durationSec - 0.3);
        if (!(end - time >= SINGS_OUT_TAIL_SEC)) return false;
        double closing = beatPresence(a, end - SINGS_OUT_TAIL_SEC / 2), last = beatPresence(a, end - 0.5);
        if (Double.isNaN(closing) || closing >= 0.5 || (Double.isNaN(last) ? 1 : last) >= 0.5) return false;
        double pause = 0;
        for (double at = time; at < end - 1; at += 0.25) {
            double r = voiceRisk(a, at, at + 0.5, spans);
            if (Double.isNaN(r)) return false;
            pause = r < 0.3 ? pause + 0.25 : 0;
            if (pause >= LINE_PAUSE_SEC) return false;
        }
        return true;
    }

    // ---------------------------------------------------------------------------------------------
    // no effect three times in a row (versions.md)

    static final int RECENT_MOVES = 16;
    static final List<String> EFFECT_MOVES = java.util.Arrays.asList("filter", "echo", "dropin", "muffle");
    private static final List<String> recentMoves = new ArrayList<>();
    private static final List<List<String>> recentTools = new ArrayList<>();

    /** A mix's move: its shape (filter mix, echo out, drop-in, muffle, loop, blend, bridge, hand-over) or crossfade. */
    static String moveOf(Plan p) {
        if (p == null) return null;
        if ("filter".equals(p.style)) return "filter";
        if ("loop".equals(p.style)) return "loop";
        if ("blend".equals(p.style)) return p.shape != null ? p.shape : "blend";
        return "crossfade";
    }

    /** A mix heard (to its real end, ended()): kept in order, the last 16. */
    public static synchronized void heard(String move) {
        heard(move, null);
    }

    /** A mix heard, with its tools ("Auto's tools" rule 8; null or empty: none). */
    public static synchronized void heard(String move, List<String> tools) {
        if (move == null) return;
        recentMoves.add(move);
        recentTools.add(tools != null ? new ArrayList<>(tools) : new ArrayList<>());
        while (recentMoves.size() > RECENT_MOVES) recentMoves.remove(0);
        while (recentTools.size() > RECENT_MOVES) recentTools.remove(0);
    }

    /** A tool heard on both of the last two mixes isn't picked for the next one ("Auto's tools" rule 8). */
    static synchronized boolean avoidedTool(String t) {
        int n = recentTools.size();
        return n >= 2 && recentTools.get(n - 1).contains(t) && recentTools.get(n - 2).contains(t);
    }

    /** Heard on either of the last two mixes (rule 10: no build-up twice within three). */
    static synchronized boolean heardLately(String t) {
        int n = recentTools.size();
        return heardLast(t) || n > 1 && recentTools.get(n - 2).contains(t);
    }

    static synchronized boolean heardLast(String t) {
        int n = recentTools.size();
        return n > 0 && recentTools.get(n - 1).contains(t);
    }

    static synchronized List<List<String>> recentTools() {
        List<List<String>> r = new ArrayList<>();
        for (List<String> t : recentTools) r.add(new ArrayList<>(t));
        return r;
    }

    /**
     * A mix that ended: counted only once it played to its real end (versions.md "No effect three
     * times running" rule 1, audit 2026-11-24). Armed, called off, or aborted after its hand-over: not heard.
     */
    static void ended(String move, boolean ok, boolean handedOver) {
        ended(move, null, ok, handedOver);
    }

    /** A loop mix has no tools: those of the blend planned for the pair weren't heard. */
    static void ended(Plan p, boolean loop, boolean ok, boolean handedOver) {
        ended(loop ? "loop" : moveOf(p), !loop && p != null && p.tools != null ? p.tools.moves : null, ok, handedOver);
    }

    static void ended(String move, List<String> tools, boolean ok, boolean handedOver) {
        if (ok && handedOver) heard(move, tools);
    }

    public static void heard(Plan p) {
        heard(moveOf(p), p != null && p.tools != null ? p.tools.moves : null);
    }

    static synchronized List<String> recentMoves() {
        return new ArrayList<>(recentMoves);
    }

    static synchronized void forgetMoves() {
        recentMoves.clear();
        recentTools.clear();
    }

    /** The effect move heard the last two times (skipped for the next mix), or null. */
    static synchronized String avoidedMove() {
        int n = recentMoves.size();
        String m = n > 0 ? recentMoves.get(n - 1) : null;
        return n >= 2 && EFFECT_MOVES.contains(m) && m.equals(recentMoves.get(n - 2)) ? m : null;
    }

    // ---------------------------------------------------------------------------------------------
    // where a song is sung (versions.md "Where a song is sung")

    /** A synced line's shape, without its text: seconds; end NaN when the provider gives none; wordTimes null when untimed. */
    public static final class LineShape {
        public final double start, end;
        public final int words;
        public final double[][] wordTimes;
        /** A credit or tag line, not sung (creditLine): the loop mix doesn't count it. */
        public final boolean credit;

        public LineShape(double start, double end, int words, double[][] wordTimes) {
            this(start, end, words, wordTimes, false);
        }

        public LineShape(double start, double end, int words, double[][] wordTimes, boolean credit) {
            this.start = start;
            this.end = end;
            this.words = words;
            this.wordTimes = wordTimes;
            this.credit = credit;
        }
    }

    // versions.md "The loop mix's baseline" rule 6: a credit word followed by ":", "：", " - " or "by"; or any line opening "prod. "
    private static final Pattern CREDIT = Pattern.compile(
            "^\\s*[\\[(]?\\s*(?:(?:作词|作詞|作曲|编曲|編曲|词|詞|曲|制作人|製作人|监制|監製|混音|母带|母帶|和声|和聲|录音|錄音|出品|发行|發行|"
                    + "letra|música|compositor(?:es)?|autor(?:es)?|lyrics?|lyricist|written|writers?|words|music|composed|composer|"
                    + "composition|arranged|arrangement|arranger|produced|producers?|prod\\.?|mixed|mixing|mastered|mastering|recorded|"
                    + "engineer(?:ed)?)(?:\\s*[:：]|\\s+-\\s|\\s+by\\b)|prod\\.\\s)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /**
     * A credit or tag line, not sung: its text is the song's title or artist (or both), a credit
     * ("作曲: …", "Letra: …", "Lyrics by …", "Prod. …", "Written by …"), or symbols only (♪, ...).
     */
    public static boolean creditLine(String text, String title, String artist) {
        if (text == null) return true;
        String t = text.trim();
        if (t.isEmpty() || !t.codePoints().anyMatch(Character::isLetterOrDigit)) return true;
        String n = norm(t);
        String ti = norm(title), ar = norm(artist);
        if (!n.isEmpty() && (n.equals(ti) || n.equals(ar) || n.equals(ar + ti) || n.equals(ti + ar))) return true;
        return CREDIT.matcher(t).find();
    }

    /** Letters and digits only, lower case, no accents: "Cris MJ - SI NO ES CONTIGO" and "cris mj si no es contigo" compare equal. */
    private static String norm(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        String plain = Normalizer.normalize(s, Normalizer.Form.NFKD).replaceAll("\\p{M}+", "");
        plain.toLowerCase(Locale.ROOT).codePoints().filter(Character::isLetterOrDigit).forEach(b::appendCodePoint);
        return b.toString();
    }

    static final double LINE_WORD_SEC = 0.35, LINE_PAD_SEC = 0.5, LINE_MAX_SEC = 10, WORD_TAIL_SEC = 0.3, MASK_GAP = 0.3;

    /**
     * Where each line is sung (sorted by start). With word times: the first word's start to the last
     * word's end + 0.3 s. Without: the line's start to the earliest of the next line's start, the
     * start + its words x 0.35 s + 0.5 s, its own end when given, and 10 s.
     */
    public static double[][] sungSpansFromLines(List<LineShape> shapes) {
        List<double[]> spans = new ArrayList<>();
        for (int i = 0; i < shapes.size(); i++) {
            LineShape l = shapes.get(i);
            if (l.wordTimes != null && l.wordTimes.length > 0) {
                double a = Double.POSITIVE_INFINITY, b = Double.NEGATIVE_INFINITY;
                for (double[] w : l.wordTimes) {
                    a = Math.min(a, w[0]);
                    b = Math.max(b, w[1]);
                }
                spans.add(new double[]{a, b + WORD_TAIL_SEC});
                continue;
            }
            if (l.words <= 0) continue; // a line with no words is a gap (versions.md "Where a song is sung" rule 1)
            double next = Double.POSITIVE_INFINITY;
            for (int j = i + 1; j < shapes.size(); j++) {
                if (shapes.get(j).start > l.start) {
                    next = shapes.get(j).start;
                    break;
                }
            }
            double end = Math.min(Math.min(next, l.start + l.words * LINE_WORD_SEC + LINE_PAD_SEC),
                    Math.min(Double.isNaN(l.end) ? Double.POSITIVE_INFINITY : l.end, l.start + LINE_MAX_SEC));
            spans.add(new double[]{l.start, Math.max(end, l.start)});
        }
        return spans.toArray(new double[0][]);
    }

    static final double LOOP_LYRIC_LEAD_SEC = 0.15, LOOP_LYRIC_TAIL_SEC = 0.35;

    /**
     * The loop mix's sung spans, as the baseline reads lines (the extension's loopSpansFromLines,
     * 320b20f): each line padded 0.15 s before and 0.35 s after; a line with word times ends at its
     * last word, one without at its own end, else at the next line, 10 s at most.
     */
    public static double[][] loopSpansFromLines(List<LineShape> all) {
        // a credit or tag line (creditLine) or one before the song starts isn't sung: left out
        // before anything else, so a sung line never ends at one
        List<LineShape> shapes = new ArrayList<>();
        for (LineShape l : all) if (Double.isFinite(l.start) && l.start >= 0 && !l.credit) shapes.add(l);
        List<double[]> spans = new ArrayList<>();
        for (int i = 0; i < shapes.size(); i++) {
            LineShape l = shapes.get(i);
            double end;
            if (l.wordTimes != null && l.wordTimes.length > 0) {
                end = Double.NEGATIVE_INFINITY;
                for (double[] w : l.wordTimes) end = Math.max(end, w[1]);
            } else {
                double next = Double.NaN;
                for (int j = i + 1; j < shapes.size(); j++) {
                    if (shapes.get(j).start > l.start) {
                        next = shapes.get(j).start;
                        break;
                    }
                }
                double own = !Double.isNaN(l.end) ? l.end : !Double.isNaN(next) ? next : l.start + LINE_MAX_SEC;
                end = Math.min(l.start + LINE_MAX_SEC, own);
            }
            spans.add(new double[]{l.start - LOOP_LYRIC_LEAD_SEC, Math.max(end, l.start) + LOOP_LYRIC_TAIL_SEC});
        }
        return spans.toArray(new double[0][]);
    }

    /**
     * The mask still hears gaps: inside a sung span, a run of a beat or more (0.5 s without a grid)
     * with the vocal mask under 0.3 isn't sung. Spans that touch or overlap are joined first, so a
     * breath across a line change is one gap. Without a mask the spans stand.
     */
    public static double[][] carveSung(double[][] spans, Analysis a) {
        if (spans == null || a == null || a.vocals == null || a.vocals.isEmpty()) return spans;
        double beat = a.beatIntervalSec > 0 ? a.beatIntervalSec : 0.5;
        // planned every tick: cached on what it reads, not on the analysis (copied each plan)
        List<Object> key = Arrays.asList(new Deep(spans), a.vocals, beat);
        double[][] hit = CARVED.get(key);
        if (hit == null) CARVED.put(key, hit = carve(spans, a, beat));
        return Deep.copy(hit);
    }

    private static double[][] carve(double[][] spans, Analysis a, double beat) {
        double[][] sorted = spans.clone();
        java.util.Arrays.sort(sorted, (p, q) -> Double.compare(p[0], q[0]));
        List<double[]> runs = new ArrayList<>();
        for (double[] s : sorted) {
            double[] last = runs.isEmpty() ? null : runs.get(runs.size() - 1);
            if (last != null && s[0] <= last[1]) last[1] = Math.max(last[1], s[1]);
            else runs.add(new double[]{s[0], s[1]});
        }
        List<double[]> out = new ArrayList<>();
        for (double[] r : runs) {
            double x = r[0], y = r[1], from = x, gapAt = Double.NaN;
            // the same steps as automix.js (t += 0.02 from x)
            for (double t = x; t < y; t += 0.02) {
                double m = vocalAt(a, t, null);
                if (!Double.isNaN(m) && m < MASK_GAP) {
                    if (Double.isNaN(gapAt)) gapAt = t;
                    continue;
                }
                if (!Double.isNaN(gapAt) && t - gapAt >= beat) {
                    if (gapAt > from) out.add(new double[]{from, gapAt});
                    from = t;
                }
                gapAt = Double.NaN;
            }
            if (!Double.isNaN(gapAt) && y - gapAt >= beat) {
                if (gapAt > from) out.add(new double[]{from, gapAt});
            } else if (y > from) out.add(new double[]{from, y});
        }
        return out.toArray(new double[0][]);
    }

    // ───────── per-song walks the plan repeats every tick (Automix plans every 250 ms) ─────────
    // The extension's crackle (564df62): a cache keyed on the analysis object missed every tick, as
    // the planner copies it (asOutgoing, musicEnd). These are keyed on the parts the walk reads
    // (curves, the vocal mask, sung spans and the grid), which the copies share.

    /** A few results by key, the least recently used dropped first. */
    static final class Memo<V> {
        private final java.util.LinkedHashMap<List<Object>, V> map = new java.util.LinkedHashMap<List<Object>, V>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(java.util.Map.Entry<List<Object>, V> e) {
                return size() > 16;
            }
        };
        /** Walks done (a test reads it). */
        int misses;

        synchronized V get(List<Object> key) {
            return map.get(key);
        }

        synchronized void put(List<Object> key, V v) {
            misses++;
            map.put(key, v);
        }

        synchronized void clear() {
            map.clear();
            misses = 0;
        }
    }

    static final Memo<double[][]> CARVED = new Memo<>();
    static final Memo<Double> WHOLE_LOUDNESS = new Memo<>();
    static final Memo<Double> USUAL_LEVEL = new Memo<>();
    /** The next song's drop (dropOf), or NO_DROP, as a null would be looked for again. */
    static final Memo<double[]> DROPS = new Memo<>();
    static final double[] NO_DROP = new double[0];
    static final Memo<AnchorCands> ANCHOR_CANDS = new Memo<>();

    /** Spans compared by their numbers (each plan may build them again). */
    static final class Deep {
        final double[][] x;

        Deep(double[][] x) {
            this.x = x;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Deep && Arrays.deepEquals(x, ((Deep) o).x);
        }

        @Override
        public int hashCode() {
            return Arrays.deepHashCode(x);
        }

        static double[][] copy(double[][] x) {
            if (x == null) return null;
            double[][] c = new double[x.length][];
            for (int i = 0; i < x.length; i++) c[i] = x[i].clone();
            return c;
        }
    }

    /** Each side's spans carved by its own song's mask. None for a music video, whose audio rarely runs on the song's lyric times: its mask. */
    static Sung carved(Sung sung, Analysis cur, Analysis next) {
        Sung c = new Sung();
        if (sung == null) return c;
        c.out = cur != null && cur.musicVideo ? null : carveSung(sung.out, cur);
        c.in = next != null && next.musicVideo ? null : carveSung(sung.in, next);
        return c;
    }

    // Echo out (editor.md §5)
    static final int ECHO_BEATS = 8;
    static final double ECHO_FEEDBACK = 0.53, ECHO_CUT_SEC = 0.01, ECHO_FIRST_BEAT_MAX_SEC = 10;

    /**
     * The beat before the catch (a bar line, at an anchor) is fed to a 1-beat delay with feedback
     * 0.53; the playing song's dry sound is cut on the catch in 10 ms and the next song comes in
     * there at full level on its first downbeat (its first 10 s; else from its start), at its own
     * speed, under 8 beats of echo. The repeated beat may not be sung; at most 12 s from the anchor.
     */
    static Plan echoOut(Analysis cur, Analysis next, Grid g, Grid toGrid, double lo, String reason, Sung sung) {
        return echoOut(cur, next, g, toGrid, lo, reason, sung, MAX_DISCARD_SEC);
    }

    /** [reach]: how far from the anchor (12 s; 24 s as the last try before a hand-over, V2_LAST_REACH_SEC). */
    static Plan echoOut(Analysis cur, Analysis next, Grid g, Grid toGrid, double lo, String reason, Sung sung, double reach) {
        int pinned = PINNED.get();
        int beats = pinned > 0 ? pinned * 4 : ECHO_BEATS;   // a length picked: the echo runs it
        double beat = g.beatSec, D = beats * beat;
        double end = Math.min(musicEnd(cur).durationSec, cur.durationSec - 0.3);
        Anchor a = anchoredMixOut(cur, g, beat, lo, sung.out);
        java.util.function.DoubleUnaryOperator bar = (t) -> g.downbeatSec + Math.floor((t - g.downbeatSec + 1e-6) / g.barSec) * g.barSec;
        double first = a != null ? bar.applyAsDouble(a.mixOut + beat) : bar.applyAsDouble(end - beat);
        // the anchor's bar, then the nearest bars either side (earlier first), within 12 s of it
        for (int j = 0; j <= 2 * (int) Math.floor(reach / g.barSec); j++) {
            int k = j % 2 == 1 ? (j + 1) / 2 : -j / 2;   // 0, 1, -1, 2, -2, ...: k bars earlier
            double c = first - k * g.barSec;
            if (c - beat < lo - 1e-6 || c < cur.durationSec / 2 || c + D > cur.durationSec - 0.3 || c > end) continue;
            if (or0(voiceRisk(cur, c - beat, c, sung.out)) >= SWAP_CLEAR) continue;   // the beat that repeats is sung
            Plan p = new Plan();
            p.style = "blend";
            p.shape = "echo";
            p.reason = reason + (k != 0 ? " (" + Math.abs(k) + " bar" + (Math.abs(k) == 1 ? "" : "s") + " " + (k > 0 ? "earlier" : "later") + ", off a sung beat)" : "");
            p.anchor = a;
            p.echo = new Echo();
            p.echo.beats = beats;
            p.echo.delaySec = beat;
            p.echo.feedback = ECHO_FEEDBACK;
            p.echo.cutSec = ECHO_CUT_SEC;
            p.mixOutTrackTime = c;
            p.durationSec = D;
            p.mixInTrackTime = toGrid != null && toGrid.downbeatSec <= ECHO_FIRST_BEAT_MAX_SEC ? toGrid.downbeatSec : 0;
            if (p.mixInTrackTime > 0 || toGrid != null && toGrid.downbeatSec == 0) {
                for (Echo e : echoOnNext(beat, toGrid)) {
                    if (c - e.fromSec < lo - 1e-6 || or0(voiceRisk(cur, c - e.fromSec, c - e.fromSec + beat, sung.out)) >= SWAP_CLEAR) continue;
                    e.beats = D / e.delaySec;
                    p.echo = e;
                    break;
                }
            }
            p.rate = 1;
            p.outRate = 1;
            p.beatSec = beat;
            p.bars = beats / 4;
            p.barSec = g.barSec;
            p.bpm = g.bpm;
            p.outBpm = g.bpm;
            p.inBpm = toGrid != null ? toGrid.bpm : Double.NaN;
            return p;
        }
        return null;
    }

    /**
     * The echo in the next song's beat (it plays at its own speed from the catch on): repeats that beat
     * apart, or half or double it, whichever is nearest the playing song's. The first lands on the catch,
     * and what is fed starts whole beats of the playing song before it, no longer than a beat or a repeat.
     * Repeats longer than a beat need the beat before the last too; where that one is sung, half of them
     * (second in the list) take the last beat alone.
     */
    static List<Echo> echoOnNext(double beat, Grid toGrid) {
        List<Echo> r = new ArrayList<>();
        if (toGrid == null || !(toGrid.beatSec > 0)) return r;
        double near = Double.NaN;
        for (double k : new double[]{0.5, 1, 2}) {
            double x = k * toGrid.beatSec;
            if (Double.isNaN(near) || Math.abs(Math.log(x / beat)) < Math.abs(Math.log(near / beat))) near = x;
        }
        for (double delay : near > beat + 1e-6 ? new double[]{near, near / 2} : new double[]{near}) {
            Echo e = new Echo();
            e.delaySec = delay;
            e.feedback = ECHO_FEEDBACK;
            e.cutSec = ECHO_CUT_SEC;
            e.fromSec = Math.ceil(delay / beat - 1e-6) * beat;
            e.preSec = Math.max(0, e.fromSec - delay);
            e.feedSec = Math.min(beat, delay);
            r.add(e);
        }
        return r;
    }

    // ---------------------------------------------------------------------------------------------
    // a change as radio does it (versions.md "Tempo too far apart" 1b)

    static final double SEGUE_DROP_LU = 8, SEGUE_TAIL_LU = 20, SEGUE_TAIL_SEC = 15, SEGUE_FADE_MIN_SEC = 0.6, SEGUE_FADE_MAX_SEC = 3, SEGUE_SLOW_SEC = 2;
    static final double SEGUE_SOUND_LU = 35, SEGUE_OVER_SEC = 2, SEGUE_LEAD_SEC = 0.03, SEGUE_LINE_SEC = 4;
    /** A quiet opening under the playing song's end: its full part comes this long before the ending, by averages over 2 s (about 1 s as heard). */
    static final double LEAD_BEFORE_SEC = 2, LEAD_MAX_SEC = 14, LEAD_BASS = 0.3, LEAD_SUNG_SEC = 1;
    /** The shortest mix the player lets through; a segue's is shorter (0.6 s where the playing song stops dead). */
    static final double SHORTEST_SEC = 1, SHORTEST_SEGUE_SEC = 0.5;

    /** Long enough to be played as a mix. */
    static boolean longEnough(Plan p) {
        return p.durationSec >= (p.segue ? SHORTEST_SEGUE_SEC : SHORTEST_SEC);
    }

    /** The loudness over [t, t + len) in LUFS; -99: silent or unknown. */
    private static double levelAt(Analysis a, double t, double len) {
        double m = ampMean(a, t, t + len);
        return m > 0 ? 20 * Math.log10(m) - 0.691 : -99;
    }

    /**
     * The last moment within [drop] LU of the song's loudness [whole], from [end] back. Read over 2 s: a
     * last hit alone after the music has dropped doesn't count.
     */
    private static double lastWithin(Analysis a, double whole, double drop, double end) {
        double t = end;
        while (t > end / 2 && (levelAt(a, t - 0.4, 0.4) < whole - drop - 4 || levelAt(a, t - SEGUE_OVER_SEC, SEGUE_OVER_SEC) < whole - drop)) t -= 0.1;
        return t;
    }

    /**
     * The playing song runs to its ending; once it has dropped 8 LU under its own loudness for good (20
     * where a tail longer than 15 s follows) and its last line is sung, the next song starts at full level
     * from its first sound, on the playing song's next beat where the quiet allows it, and what is left of
     * the playing one fades under it. A next song that opens quietly for over 2 s starts that much earlier,
     * under this one's end ([Plan.leadSec]), so its full part arrives just before the ending: when the
     * opening has no beat, is at most 14 s long and the two hardly sing at once. Null where it can't: no
     * loudness curves, a length picked, too late, or over 2 s of quiet around the change (it would leave a hole).
     */
    static Plan segue(Analysis cur, Analysis next, Grid grid, double earliest, String reason, Sung sung) {
        if (PINNED.get() > 0 || !BlendSearch.canRun(cur, next)) return null;
        double la = wholeLoudness(cur), lb = wholeLoudness(next);
        if (Double.isNaN(la) || Double.isNaN(lb)) return null;
        double end = Math.min(musicEnd(cur).durationSec, cur.durationSec - 0.3);
        double audible = lastWithin(cur, la, SEGUE_SOUND_LU, end), out = lastWithin(cur, la, SEGUE_DROP_LU, end);
        if (audible - out > SEGUE_TAIL_SEC) out = lastWithin(cur, la, SEGUE_TAIL_LU, end);
        // the last line is sung to its end
        double until = Math.min(audible, out + SEGUE_LINE_SEC);
        while (out < until && or0(voiceRisk(cur, out, out + 0.4, sung == null ? null : sung.out)) >= SWAP_SINGING) out += 0.1;
        if (out < earliest) return null;
        double from = 0;
        while (from < 20 && levelAt(next, from, 0.4) < lb - SEGUE_SOUND_LU) from += 0.1;
        // (levelAt looks 0.4 s ahead: on to the 0.1 s its first sound is in, which is what lands on the beat)
        Analysis.Curve head = next.loudnessCurve;
        double first = from;
        while (first < from + 0.4) {
            int i = (int) Math.round((first - head.start) / head.step);
            if (!((i >= 0 && i < head.values.length ? head.values[i] : 0) < lb - SEGUE_SOUND_LU)) break;
            first += 0.1;
        }
        double inAt = Math.max(0, first - SEGUE_LEAD_SEC), full = from;
        while (full < from + 60 && levelAt(next, full, SEGUE_OVER_SEC) < lb - SEGUE_DROP_LU) full += 0.1;
        // the quiet around the change: this song's before it, the next one's after it
        double quietA = 0, quietB = 0;
        while (quietA < 60 && levelAt(cur, out - quietA - 0.4, 0.4) < la - SEGUE_DROP_LU) quietA += 0.1;
        if (quietA > SEGUE_SLOW_SEC) return null;
        if (full - from > SEGUE_SLOW_SEC) {
            double bass = bassMean(next, from, full);
            if (full - from > LEAD_MAX_SEC || Double.isNaN(bass) || bass >= LEAD_BASS) return null;
            // (the lead in the mix's seconds: at a playlist speed each song passes faster or slower than that)
            double sOut = SPEED_OUT.get(), sIn = SPEED_IN.get();
            double tail = clamp(audible - out, SEGUE_FADE_MIN_SEC, SEGUE_FADE_MAX_SEC), ending = Math.min(out, cur.durationSec - 0.1 - tail * sOut);
            double lead = (full - inAt) / sIn + LEAD_BEFORE_SEC, mixOut = ending - lead * sOut, both = 0;
            if (mixOut < earliest || inAt + (lead + tail) * sIn > next.durationSec - 0.3) return null;
            for (double t = 0; t < lead + tail; t += 0.1) {
                if (or0(vocalAt(cur, mixOut + t * sOut, sung == null ? null : sung.out)) >= VOCAL_SUNG
                        && or0(vocalAt(next, inAt + t * sIn, sung == null ? null : sung.in)) >= VOCAL_SUNG) both += 0.1;
            }
            if (both >= LEAD_SUNG_SEC) return null;
            Plan p = radio(mixOut, lead + tail, inAt, reason + ", so the next song opens quietly under this one's end");
            p.leadSec = lead;
            return p;
        }
        while (quietB < 60 && levelAt(next, from + quietB, 0.4) < lb - SEGUE_DROP_LU) quietB += 0.1;
        if (quietA + quietB > SEGUE_SLOW_SEC) return null;
        // the next song's first sound on this song's next beat, counted on past its ending
        if (grid != null && grid.beatSec > 0) {
            double beats = (out + first - inAt - grid.downbeatSec) / grid.beatSec, wait = (Math.ceil(beats - 0.05) - beats) * grid.beatSec;
            if (quietA + wait + quietB <= SEGUE_SLOW_SEC && out + wait <= cur.durationSec - 0.1 - SEGUE_FADE_MIN_SEC) out += wait;
        }
        double D = clamp(audible - out, SEGUE_FADE_MIN_SEC, SEGUE_FADE_MAX_SEC), mixOut = Math.min(out, cur.durationSec - 0.1 - D * SPEED_OUT.get());
        if (mixOut < earliest) return null;
        return radio(mixOut, D, inAt, reason + ", so the next song starts as this one's ending fades");
    }

    private static Plan radio(double mixOut, double D, double mixIn, String reason) {
        Plan p = new Plan();
        p.style = "crossfade";
        p.handoff = true;
        p.segue = true;
        p.reason = reason;
        p.mixOutTrackTime = mixOut;
        p.durationSec = D;
        p.mixInTrackTime = mixIn;
        p.rate = 1;
        return p;
    }

    /**
     * How far the next song's measured beats lie from the playing one's inside the blend, in its own seconds,
     * where that is more than the kick lock can reach by itself: a grid fits a whole song and can be off in
     * the part that is mixed. The kick lock tries the start it points to as well. 0: near enough, or not sure.
     */
    static double beatShift(Plan m, Analysis cur, Analysis next) {
        if (!"blend".equals(m.style) || m.shape != null || !(m.beatSec > 0) || cur == null || next == null
                || cur.tailBeats == null || cur.tailBeats.beats == null || next.headBeats == null || next.headBeats.beats == null) return 0;
        KickLock.Clocks ck = KickLock.blendClocks(m);
        double a = beatPhase(cur.tailBeats.beats, m.mixOutTrackTime, ck.out.applyAsDouble(ck.D), m.beatSec);
        double b = beatPhase(next.headBeats.beats, m.mixInTrackTime, ck.in.applyAsDouble(ck.D), m.beatSec * ck.inPerOut);
        if (Double.isNaN(a) || Double.isNaN(b)) return 0;
        double d = b - a - Math.round(b - a);
        return Math.abs(d) > KickLock.LIMIT / (double) KickLock.BINS ? Math.round(d * m.beatSec * ck.inPerOut * 1e4) / 1e4 : 0;
    }

    static final int NEAR_BEATS = 8;
    static final double NEAR_SPREAD_SEC = 0.015, NEAR_EARLY_SEC = 0.04, NEAR_LATE_SEC = 0.05, NEAR_MAX_SEC = 0.12;

    /**
     * How far the next song's measured beats lie from the playing one's inside the blend, in its own seconds:
     * each beat against the nearest one of the other song, in the mix's time. Only a steady gap that is heard
     * (40 ms early or 50 ms late, to 120 ms) and doesn't take the mix-in before the song's start; else 0.
     */
    static double beatGap(Plan m, Analysis cur, Analysis next) {
        if (!"blend".equals(m.style) || m.shape != null || !(m.beatSec > 0) || cur == null || next == null
                || cur.tailBeats == null || cur.tailBeats.beats == null || next.headBeats == null || next.headBeats.beats == null) return 0;
        KickLock.Clocks ck = KickLock.blendClocks(m);
        double[] a = heardAt(cur.tailBeats.beats, ck.out, ck.D), b = heardAt(next.headBeats.beats, ck.in, ck.D);
        if (a.length < NEAR_BEATS || b.length < NEAR_BEATS) return 0;
        // (a song read at half the other's tempo: its fewer beats are the ones paired)
        boolean fewer = a.length < b.length * 0.75;
        double[] from = fewer ? a : b, to = fewer ? b : a, gaps = new double[from.length];
        for (int i = 0; i < from.length; i++) {
            double gap = 9;
            for (double u : to) if (Math.abs(from[i] - u) < Math.abs(gap)) gap = from[i] - u;
            gaps[i] = fewer ? -gap : gap;
        }
        double gap = middle(gaps);
        for (int i = 0; i < gaps.length; i++) gaps[i] = Math.abs(gaps[i] - gap);
        if (middle(gaps) > NEAR_SPREAD_SEC || Math.abs(gap) > NEAR_MAX_SEC || gap > -NEAR_EARLY_SEC && gap < NEAR_LATE_SEC) return 0;
        // (heard seconds into the next song's: its own speed in the mix)
        double shift = gap * (ck.in.applyAsDouble(ck.D) - ck.in.applyAsDouble(0)) / ck.D;
        return m.mixInTrackTime + shift >= 0 ? Math.round(shift * 1e4) / 1e4 : 0;
    }

    /** The beats a song plays inside the blend, in the mix's seconds by its [clock]. */
    private static double[] heardAt(double[] beats, java.util.function.DoubleUnaryOperator clock, double D) {
        double from = clock.applyAsDouble(0) - 0.1, to = clock.applyAsDouble(D) + 0.1;
        return Arrays.stream(beats).filter(t -> t >= from && t <= to).map(t -> {
            double lo = -1, hi = D + 1;
            for (int k = 0; k < 40; k++) {
                double mid = (lo + hi) / 2;
                if (clock.applyAsDouble(mid) < t) lo = mid;
                else hi = mid;
            }
            return (lo + hi) / 2;
        }).toArray();
    }

    private static double middle(double[] values) {
        double[] v = values.clone();
        Arrays.sort(v);
        return v[v.length / 2];
    }

    /** The beats inside [from, to] as one phase of a beat [iv] long, counted from [from]; NaN: under 8, or they don't agree. */
    private static double beatPhase(double[] beats, double from, double to, double iv) {
        double x = 0, y = 0;
        int n = 0;
        for (double t : beats) {
            if (t < from - 0.1 || t > to + 0.1) continue;
            double a = 2 * Math.PI * (t - from) / iv;
            x += Math.cos(a);
            y += Math.sin(a);
            n++;
        }
        return n >= 8 && Math.hypot(x, y) >= 0.5 * n ? Math.atan2(y, x) / (2 * Math.PI) : Double.NaN;
    }

    // the hand-over and the beatless bridge

    /** "Beatmatch or do nothing": a beatless bridge when both edges have one, else the playing song runs out with a short fade. */
    static Plan handoff(Analysis cur, Analysis next, double earliest, String reason, Sung sung) {
        // a length picked: the bridge or hand-over runs it, ending where it would have ended
        double len = pinnedSec(cur);
        double[] b = new double[3];
        String none = beatlessBridge(cur, next, sung, b);
        if (none == null && b[0] >= earliest) {
            double bEnd = b[0] + b[1], bOut = !Double.isNaN(len) ? Math.max(earliest, bEnd - len) : b[0], bDur = bEnd - bOut;
            Plan p = new Plan();
            p.style = "crossfade";
            p.bridge = true;
            p.reason = reason + ": a beatless bridge (" + String.format(Locale.US, "%.1f", bDur) + " s, no beat on either side)";
            p.mixOutTrackTime = bOut;
            p.durationSec = bDur;
            p.mixInTrackTime = b[2];
            p.rate = 1;
            p.trim = loudnessTrim(cur, bOut, bDur, next, b[2], bDur);
            return p;
        }
        double end = Math.min(musicEnd(cur).durationSec, cur.durationSec - 0.3);
        double mixOut = Math.max(earliest, end - (Double.isNaN(len) ? V2_SWITCH_SEC : len));
        Plan p = new Plan();
        p.style = "crossfade";
        p.handoff = true;
        p.reason = reason + ", so a straight hand-over (no beatless bridge: " + (none != null ? none : "past the playhead") + ")";
        p.mixOutTrackTime = mixOut;
        p.durationSec = Math.max(0, end - mixOut);
        p.mixInTrackTime = 0;
        p.rate = 1;
        return p;
    }

    /** The bass curve's mean over [from, to], or NaN. */
    static double bassMean(Analysis a, double from, double to) {
        Analysis.Curve c = a == null ? null : a.bassCurve;
        if (c == null || c.values.length == 0) return Double.NaN;
        int i0 = (int) Math.max(0, Math.floor((from - c.start) / c.step));
        int i1 = (int) Math.min(c.values.length - 1, Math.floor((to - c.start) / c.step));
        if (i1 < i0) return Double.NaN;
        double s = 0;
        for (int i = i0; i <= i1; i++) s += c.values[i];
        return s / (i1 - i0 + 1);
    }

    /** Beat presence: 0 in a beatless passage, 1 once kick and bass are in; NaN unmeasured. */
    static double beatPresence(Analysis a, double t) {
        double m = bassMean(a, t - 0.5, t + 0.5);
        return Double.isNaN(m) ? Double.NaN : clamp((m - 0.1) / 0.4, 0, 1);
    }

    static double beatlessRun(Analysis a, double from, double limit, double step) {
        double run = 0;
        for (double t = from; step > 0 ? t < limit : t > limit; t += step) {
            double p = beatPresence(a, t);
            if (Double.isNaN(p) || p >= BEATLESS) break;
            run += Math.abs(step);
        }
        return run;
    }

    /** The bridge into [into] {mixOut, dur, mixIn}; returns null, or why there is none. */
    static String beatlessBridge(Analysis cur, Analysis next, Sung sung, double[] into) {
        if (cur.bassCurve == null || next.bassCurve == null) return "no bass curves";
        if (subBassContrast(cur, next) >= V2_SUB_BASS_VETO) return "the productions clash";
        double end = Math.min(musicEnd(cur).durationSec, cur.durationSec - 0.3);
        double outRun = beatlessRun(cur, end - 0.125, end - BRIDGE_MAX_SEC, -0.25);
        double nextDur = next.durationSec > 0 ? next.durationSec : 60;
        double inRun = beatlessRun(next, 0.125, Math.min(nextDur, 60), 0.25);
        if (Math.min(outRun, inRun) < BRIDGE_MIN_SEC) return "beatless ending " + js(outRun) + " s, opening " + js(inRun) + " s";
        double beat = cur.beatIntervalSec > 0 ? cur.beatIntervalSec : 0.5;
        double dur = Math.floor(Math.min(Math.min(outRun, inRun), BRIDGE_MAX_SEC) / beat) * beat;
        if (dur < BRIDGE_MIN_SEC) return "beatless edges too short";
        double skip = Math.min(Math.max(0, inRun - dur), BRIDGE_MAX_SKIP_SEC);
        double both = vocalOverlap(cur, next, end - dur, dur, skip, 1, sung);
        if ((Double.isNaN(both) ? 0 : both) > 0.25) return "voices meet over the bridge";
        double risk = voiceRisk(next, skip - 0.5, skip + 1, sung.in);
        if ((Double.isNaN(risk) ? 0 : risk) >= 0.5) return "the next song would fade in mid-line";
        double[] keys = overlapHarmony(cur, next, end - dur, end, skip, skip + dur);
        if (keys != null && keys[2] > 0) return "the keys clash where they meet (" + js(keys[0]) + ")";
        into[0] = end - dur;
        into[1] = dur;
        into[2] = skip;
        return null;
    }

    /** The voice risk over [from, to): the vocal mask mapped to 0..1 (lyric lines: sung or not); NaN unknown. */
    static double voiceRisk(Analysis a, double from, double to, double[][] spans) {
        double sum = 0;
        int n = 0;
        for (double t = from; t < to; t += 0.05) {
            double v = vocalAt(a, t, spans);
            if (Double.isNaN(v)) continue;
            sum += spans != null ? v : clamp((v - 0.15) / 0.45, 0, 1);
            n++;
        }
        return n > 0 ? sum / n : Double.NaN;
    }

    /** Both songs sung (the playing one 0.5 or more, the next 0.7 or more) within half a second of [f] of the blend. */
    private static boolean bothSungAt(Analysis cur, Analysis next, double mixOut, double outSpan, double mixIn, double inPerOut, double f, Sung sung) {
        double o = mixOut + f * outSpan, i = mixIn + f * outSpan * inPerOut;
        // (NaN, unknown, isn't sung)
        return voiceRisk(cur, o - 0.5, o + 0.5, sung.out) >= 0.5 && voiceRisk(next, i - 0.5, i + 0.5, sung.in) >= 0.7;
    }

    /** The bar nearest the middle, a quarter to three quarters into the blend, where not both are sung; NaN: none. */
    private static double clearSwap(Analysis cur, Analysis next, double mixOut, double outSpan, double mixIn, double inPerOut, int bars, Sung sung) {
        int best = 0;
        for (int b = 1; b < bars; b++) {
            double f = b / (double) bars;
            if (f < 0.25 || f > 0.75 || bothSungAt(cur, next, mixOut, outSpan, mixIn, inPerOut, f, sung)) continue;
            // (the distance to the middle in half bars, whole numbers: a tie is a tie)
            if (best == 0 || Math.abs(2 * b - bars) < Math.abs(2 * best - bars)) best = b;
        }
        return best == 0 ? Double.NaN : best / (double) bars;
    }

    static final class Swap {
        double at;
        String moved;
    }

    /** [Swap.moved] of a bass swap that waits for (or comes with) the next song's bass. */
    static final String FOR_THE_BASS = "for the bass";
    static final double SWAP_BASS = 0.3, SWAP_AFTER_SEC = 8, SWAP_SAVES_SEC = 1;

    /**
     * The bass swap where the next song really has bass: of the bars from a quarter to three quarters of the
     * blend where the playing song isn't singing, the one with the shortest stretch without bass, when that is
     * at least 1 s shorter than at [swap]. Else [swap].
     */
    static Swap bassSwap(Swap swap, Analysis cur, Analysis next, double mixOut, double outSpan, double mixIn, double inPerOut, int bars, double[][] spans) {
        if (cur.bassCurve == null || next.bassCurve == null) return swap;
        double usual = noBass(swap.at, cur, next, mixOut, outSpan, mixIn, inPerOut), least = usual, best = swap.at;
        for (int k = 1; k < bars; k++) {
            double f = k / (double) bars;
            if (f < 0.25 || f > 0.75) continue;
            double r = voiceRisk(cur, mixOut + f * outSpan - 0.5, mixOut + f * outSpan + 0.5, spans);
            if (!Double.isNaN(r) && r >= SWAP_SINGING) continue;
            double x = noBass(f, cur, next, mixOut, outSpan, mixIn, inPerOut);
            if (x < least - 1e-6 && usual - x >= SWAP_SAVES_SEC) {
                best = f;
                least = x;
            }
        }
        if (best == swap.at) return swap;
        Swap s = new Swap();
        s.at = best;
        s.moved = FOR_THE_BASS;
        return s;
    }

    /** The longest stretch without bass over a blend and the 8 s after it, with the swap at [f] of it. */
    private static double noBass(double f, Analysis cur, Analysis next, double mixOut, double outSpan, double mixIn, double inPerOut) {
        double run = 0, max = 0;
        for (double t = 0; t < outSpan + SWAP_AFTER_SEC; t += 0.1) {
            double m = t < f * outSpan ? bassMean(cur, mixOut + t, mixOut + t + 0.1)
                    : bassMean(next, mixIn + t * inPerOut, mixIn + t * inPerOut + 0.1);
            run = or0(m) >= SWAP_BASS ? 0 : run + 0.1;
            max = Math.max(max, run);
        }
        return max;
    }

    /** The bass swap by the playing song's voice: the bar nearest the middle, moved off a sung line. */
    static Swap vocalSafeSwap(Analysis cur, double mixOut, double outSpan, int bars, double[][] spans) {
        Swap s = new Swap();
        double mid = clamp(Math.round(bars / 2.0), 1, bars - 1) / bars;
        double here = voiceRisk(cur, mixOut + mid * outSpan - 0.5, mixOut + mid * outSpan + 0.5, spans);
        s.at = mid;
        if (Double.isNaN(here) || here < SWAP_SINGING) return s;
        List<Double> moves = new ArrayList<>();
        for (int k = 1; k < bars; k++) {
            double f = k / (double) bars;
            if (f < 0.25 || f > 0.75 || Math.abs(f - mid) < 1e-9) continue;
            double r = voiceRisk(cur, mixOut + f * outSpan - 0.5, mixOut + f * outSpan + 0.5, spans);
            if (!Double.isNaN(r) && r < SWAP_CLEAR) moves.add(f);
        }
        moves.sort((x, y) -> {
            int c = Double.compare(Math.abs(x - 0.5), Math.abs(y - 0.5));
            return c != 0 ? c : Double.compare(x, y);
        });
        if (moves.isEmpty()) {
            s.moved = "sung at the middle, no clear bar";
            return s;
        }
        long by = Math.round((moves.get(0) - mid) * bars);
        s.at = moves.get(0);
        s.moved = "off a sung line, " + (by > 0 ? "+" : "") + by + " bar" + (Math.abs(by) == 1 ? "" : "s");
        return s;
    }

    static double clamp(double x, double lo, double hi) {
        return Math.min(hi, Math.max(lo, x));
    }

    private static double r1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    private static double r3(double v) {
        return Double.isNaN(v) ? Double.NaN : Math.round(v * 1000) / 1000.0;
    }

    private static double r4(double v) {
        return Math.round(v * 1e4) / 1e4;
    }

    /** A number as JavaScript prints it in a template string. */
    static String js(double v) {
        if (Double.isNaN(v)) return "null";
        if (v == Math.rint(v) && Math.abs(v) < 1e15) return Long.toString((long) v);
        String s = Double.toString(v);
        return s.contains("E") ? java.math.BigDecimal.valueOf(v).toPlainString() : s;
    }


    // ───────── the loop mix (upstream engine/loopMix.ts) ─────────
    static final int LOOP_BARS = 4;
    static final int[] LOOP_LENGTHS = {4, 2, 1};
    static final int ENTER_BARS = 4;
    static final int SETTLE_BARS = 2;
    static final double MAX_BPM_PER_BAR = 2.5;
    static final int MIN_RAMP_BARS = 2, MAX_RAMP_BARS = 24;
    static final double VOCAL_ACTIVE = 0.25;
    static final double MAX_SUNG_SHARE = 0.03;
    static final double MAX_SUNG_RUN_SEC = 0.2;
    static final double LYRIC_GUARD_SEC = 0.3;
    static final double MIN_LOUDNESS = 0.6;
    static final double OUT_SEARCH_SEC = 60, IN_SEARCH_SEC = 45;
    public static final double OUT_REGION_SEC = OUT_SEARCH_SEC + 5, IN_REGION_SEC = IN_SEARCH_SEC + 40;
    public static final double LOOP_SETUP_SEC = 15;
    public static final double BASS_CUT_DB = -18;

    /** A decoded song for the loop search: its loudness (channel 0, the extension's rms) and length. */
    public interface Audio {
        double duration();

        double rms(double from, double to);
    }

    public static final class LoopSide {
        public String key;
        public double loopStart, loopEnd;
        public int bars;
        public double beatSec, bpm, vocal;
        public String checkedBy;
    }

    public static final class LoopPlan {
        public LoopSide out, in;
        public double fold;
        public int enterBars, rampBars, totalBars;
        public double exitBars;
        /** Set when a side has no instrumental bars. */
        public String none;
        /** What each deck does over the loop mix (spec/automix/plan.schema.json "curves"). */
        public Curves curves;

        @Override
        public String toString() {
            if (none != null) return "no loop mix: " + none;
            return String.format(Locale.US, "loop mix: %d-bar loop at %.2f s (%.1f BPM, %s) into a %d-bar loop at %.2f s (%.1f BPM, %s), ramp %d bars, %d bars in all",
                    out.bars, out.loopStart, out.bpm, "lyrics".equals(out.checkedBy) ? "no lyric line" : String.format(Locale.US, "sung %.1f%%", out.vocal * 100),
                    in.bars, in.loopStart, in.bpm, "lyrics".equals(in.checkedBy) ? "no lyric line" : String.format(Locale.US, "sung %.1f%%", in.vocal * 100),
                    rampBars, totalBars);
        }
    }

    /** null when there is no usable grid; a plan with [none] when a side has no instrumental bars. */
    public static LoopPlan planLoopMix(Analysis out, Audio outBuffer, Analysis inn, Audio inBuffer, double earliestOutSec, Sung sung) {
        if (!(out.beatIntervalSec > 0) || Double.isNaN(out.firstDownbeatSec) || !(out.bpm > 0)) return null;
        if (!(inn.beatIntervalSec > 0) || Double.isNaN(inn.firstDownbeatSec) || !(inn.bpm > 0)) return null;
        // A music video (2026-12-01): its analysis is of its own audio, so its beats and vocal mask are the
        // video's; what doesn't fit it is the song's synced lyrics (Automix.loopSung leaves them out) and a
        // constant grid run over a spoken intro or a skit. Its loops sit on the beat model's own downbeats only.
        if (sung == null) sung = new Sung();
        if (out.musicVideo || inn.musicVideo) {
            Sung v = new Sung();
            v.out = out.musicVideo ? null : sung.out;
            v.in = inn.musicVideo ? null : sung.in;
            sung = v;
        }
        double outBar = out.beatIntervalSec * 4;
        double inBar = inn.beatIntervalSec * 4;

        double outEnd = Math.min(out.durationSec - 0.5, outBuffer.duration() - 0.1);
        double outFirst = Math.max(earliestOutSec, out.durationSec - OUT_SEARCH_SEC);
        // the baseline (versions.md "The loop mix's baseline", the extension's 320b20f): each song's own
        // grid and the loop's padded lyric spans (loopSpansFromLines) as given
        Clean outPick = firstClean(bars -> {
            List<double[]> l = loopsBetween(out.tailBeats, out.firstDownbeatSec, outBar, outFirst, outEnd, bars, out.musicVideo);
            Collections.reverse(l);
            return l;
        }, outBuffer, out.vocals, sung.out, out.beatIntervalSec);
        if (outPick == null) return none("no instrumental bars near the end of the playing song" + (out.musicVideo ? " (a music video: on its own downbeats only)" : ""));
        double inEnd = Math.min(IN_SEARCH_SEC + LOOP_BARS * inBar, inBuffer.duration() - 20);
        Clean inPick = firstClean(bars -> loopsBetween(inn.headBeats, inn.firstDownbeatSec, inBar, 0, inEnd, bars, inn.musicVideo),
                inBuffer, inn.vocals, sung.in, inn.beatIntervalSec);
        if (inPick == null) return none("no instrumental bars in the opening of the next song" + (inn.musicVideo ? " (a music video: on its own downbeats only)" : ""));
        double outBeat = (outPick.end - outPick.start) / (outPick.bars * 4);
        double inBeat = (inPick.end - inPick.start) / (inPick.bars * 4);
        double outBpm = 60 / outBeat, inBpm = 60 / inBeat;
        double fold = 1;
        for (double f : new double[]{2, 0.5}) {
            if (Math.abs(Math.log(inBpm / f / outBpm)) < Math.abs(Math.log(inBpm / fold / outBpm))) fold = f;
        }
        double target = inBpm / fold;
        // v2: the loop ramps the tempo over its bars, both loops heard at the ramped tempo, so it keeps the
        // 8% cap (a wider gap: a blend or filter mix instead; Stereo Love -> Midnight Sun, 11%, is never a loop)
        if (stretchOf(target / outBpm) > V2_LOOP_MAX_STRETCH) {
            return none("tempos " + Math.round(stretchOf(target / outBpm) * 100) + "% apart (a v2 loop mix stretches at most " + Math.round(V2_LOOP_MAX_STRETCH * 100) + "%)");
        }
        double contrast = subBassContrast(out, inn);
        if (contrast >= V2_SUB_BASS_VETO) return none("different sub-bass styles (" + String.format(Locale.US, "%.2f", contrast) + " apart)");
        Harmonic harmonic = harmonicEvidence(out, inn);
        if (harmonic.severeClash) return none("the keys clash (" + out.keyName + " → " + inn.keyName + ", " + js(harmonic.score) + ")");
        int rampBars = (int) Math.min(MAX_RAMP_BARS, Math.max(MIN_RAMP_BARS, Math.ceil(Math.abs(target - outBpm) / MAX_BPM_PER_BAR)));
        double inLoopOutBars = inPick.bars / fold;
        double totalBars = Math.ceil((ENTER_BARS + rampBars + 2) / inLoopOutBars) * inLoopOutBars;
        LoopPlan p = new LoopPlan();
        p.out = side(out.fileKey, outPick, outBeat, outBpm);
        p.in = side(inn.fileKey, inPick, inBeat, inBpm);
        p.fold = fold;
        p.enterBars = ENTER_BARS;
        p.rampBars = rampBars;
        p.totalBars = (int) Math.round(totalBars);
        p.exitBars = totalBars - ENTER_BARS - rampBars;
        p.curves = Curves.loop(p);
        return p;
    }

    private static LoopPlan none(String why) {
        LoopPlan p = new LoopPlan();
        p.none = why;
        return p;
    }

    private static LoopSide side(String key, Clean c, double beatSec, double bpm) {
        LoopSide s = new LoopSide();
        s.key = key;
        s.loopStart = c.start;
        s.loopEnd = c.end;
        s.bars = c.bars;
        s.beatSec = beatSec;
        s.bpm = bpm;
        s.vocal = c.vocal;
        s.checkedBy = c.checkedBy;
        return s;
    }

    /**
     * [bars]-bar loops in [from, to]: on the model's own downbeats where it has them, else the constant grid.
     * modelOnly (a music video): no constant grid when the model's downbeats give no loop.
     */
    static List<double[]> loopsBetween(Analysis.BeatSide side, double anchor, double bar, double from, double to, int bars, boolean modelOnly) {
        List<double[]> loops = new ArrayList<>();
        double[] downs = side == null ? new double[0] : side.downbeats;
        if (side != null && downs.length >= bars + 1) {
            double beat = 60 / side.bpm;
            for (double start : downs) {
                if (start < from) continue;
                double target = start + bars * 4 * beat;
                double end = downs[0];
                for (double d : downs) if (Math.abs(d - target) < Math.abs(end - target)) end = d;
                if (Math.abs(end - target) > beat / 4 || end > to) continue;
                loops.add(new double[]{start, end});
            }
            if (!loops.isEmpty()) return loops;
        }
        if (to < from || modelOnly) return loops;
        double len = bars * bar;
        for (double t = anchor + Math.ceil((from - anchor) / bar) * bar; t + len <= to; t += bar) loops.add(new double[]{t, t + len});
        return loops;
    }

    /** Why the next song's opening has no loop (a log line): its grid, its downbeats, its sung spans and each 4-bar candidate. */
    static String openingWhy(Analysis inn, Audio buf, double[][] sung) {
        StringBuilder b = new StringBuilder(String.format(Locale.US, "opening of the next song: %.2f BPM, downbeat %.3f s, model downbeats",
                inn.bpm, inn.firstDownbeatSec));
        double[] downs = inn.headBeats == null ? new double[0] : inn.headBeats.downbeats;
        for (double d : downs) if (d < 50) b.append(String.format(Locale.US, " %.2f", d));
        b.append("; sung");
        if (sung == null) b.append(" (the vocal mask)");
        else for (double[] x : sung) if (x[0] < 60) b.append(String.format(Locale.US, " %.2f-%.2f", x[0], x[1]));
        double inBar = inn.beatIntervalSec * 4, inEnd = Math.min(IN_SEARCH_SEC + LOOP_BARS * inBar, buf.duration() - 20);
        b.append(String.format(Locale.US, "; search to %.2f s (decoded %.1f s); 4-bar loops", inEnd, buf.duration()));
        for (double[] l : loopsBetween(inn.headBeats, inn.firstDownbeatSec, inBar, 0, inEnd, 4, inn.musicVideo)) {
            double min = Double.POSITIVE_INFINITY;
            for (int k = 0; k < 4; k++) min = Math.min(min, buf.rms(l[0] + k * (l[1] - l[0]) / 4, l[0] + (k + 1) * (l[1] - l[0]) / 4));
            b.append(String.format(Locale.US, " %.2f-%.2f (%.3f)", l[0], l[1], min));
        }
        return b.toString();
    }

    interface Candidates {
        List<double[]> of(int bars);
    }

    static final class Clean {
        double start, end, vocal;
        int bars;
        String checkedBy;
    }

    static Clean firstClean(Candidates candidates, Audio buffer, List<Analysis.VocalWindow> vocals, double[][] sung, double beatSec) {
        for (int bars : LOOP_LENGTHS) {
            List<double[]> loops = candidates.of(bars);
            if (loops.isEmpty()) continue;
            double[] louds = new double[loops.size()];
            for (int i = 0; i < louds.length; i++) {
                double[] l = loops.get(i);
                double min = Double.POSITIVE_INFINITY;
                for (int b = 0; b < bars; b++) {
                    min = Math.min(min, buffer.rms(l[0] + (b * (l[1] - l[0])) / bars, l[0] + ((b + 1) * (l[1] - l[0])) / bars));
                }
                louds[i] = min;
            }
            double[] sorted = louds.clone();
            Arrays.sort(sorted);
            int at = (int) Math.floor(louds.length * 0.6);
            double typical = at < sorted.length ? sorted[at] : 0;
            for (int i = 0; i < loops.size(); i++) {
                double[] l = loops.get(i);
                if (louds[i] < typical * MIN_LOUDNESS || louds[i] <= 0.01) continue;
                if (sung != null) {
                    double from = l[0] - LYRIC_GUARD_SEC;
                    boolean hit = false;
                    for (double[] x : sung) if (x[0] < l[1] && x[1] > from) { hit = true; break; }
                    if (hit) continue;
                    Clean c = new Clean();
                    c.start = l[0];
                    c.end = l[1];
                    c.bars = bars;
                    c.vocal = 0;
                    c.checkedBy = "lyrics";
                    return c;
                }
                double[] m = maskStats(vocals, l[0] - beatSec, l[1]);
                if (m == null || m[0] > MAX_SUNG_SHARE || m[1] > MAX_SUNG_RUN_SEC) continue;
                Clean c = new Clean();
                c.start = l[0];
                c.end = l[1];
                c.bars = bars;
                c.vocal = m[0];
                c.checkedBy = "mask";
                return c;
            }
        }
        return null;
    }

    /** {share sung, longest sung run s}, or null when the mask covers under 80% of [from, to). */
    static double[] maskStats(List<Analysis.VocalWindow> windows, double from, double to) {
        int sung = 0, n = 0, run = 0, longest = 0;
        double covered = 0, fps = 1;
        for (Analysis.VocalWindow w : windows) {
            int a = (int) Math.max(0, Math.ceil((from - w.startSec) * w.fps));
            int b = (int) Math.min(w.curve.length, Math.floor((to - w.startSec) * w.fps));
            for (int i = a; i < b; i++) {
                n++;
                if (w.curve[i] > VOCAL_ACTIVE) {
                    sung++;
                    run++;
                    longest = Math.max(longest, run);
                } else {
                    run = 0;
                }
            }
            if (b > a) {
                covered += (b - a) / w.fps;
                fps = w.fps;
            }
        }
        return n > 0 && covered >= (to - from) * 0.8 ? new double[]{sung / (double) n, longest / fps} : null;
    }

    /** One deck tempo/position change (the extension's LoopDeck schedule entry). */
    public static final class Change {
        public double output, input, rate;
        public boolean active;
        public double[] loop;

        Change(double output, double input, double rate, boolean active, double[] loop) {
            this.output = output;
            this.input = input;
            this.rate = rate;
            this.active = active;
            this.loop = loop;
        }
    }

    public static final class LoopSchedule {
        public double t0;
        public double[] beatTimes;
        public List<Change> outChanges = new ArrayList<>(), inChanges = new ArrayList<>();
        public double releaseAt, elementAt, elementTrackTime, enterEnd, rampEnd, mid, bar, handoffAt;
        public int beats, settleBeats, rampFrom, rampTo;
    }

    /** The whole loop mix on one beat clock from [t0] (the audio time the outgoing song reaches its loop start). */
    public static LoopSchedule loopSchedule(LoopPlan plan, double t0) {
        LoopSide out = plan.out, inn = plan.in;
        double fold = plan.fold;
        int beats = plan.totalBars * 4;
        int settleBeats = (int) Math.round((SETTLE_BARS * 4) / fold);
        int rampFrom = plan.enterBars * 4;
        int rampTo = (plan.enterBars + plan.rampBars) * 4;
        double target = inn.bpm / fold;
        double[] beatTimes = new double[beats + settleBeats + 1];
        beatTimes[0] = t0;
        for (int k = 0; k < beats + settleBeats; k++) beatTimes[k + 1] = beatTimes[k] + 60 / tempo(k, rampFrom, rampTo, out.bpm, target);
        int outLoopBeats = out.bars * 4;
        int inLoopBeats = inn.bars * 4;
        double inPerBeat = fold * inn.beatSec;
        LoopSchedule x = new LoopSchedule();
        double[] outLoop = {out.loopStart, out.loopEnd}, inLoop = {inn.loopStart, inn.loopEnd};
        for (int k = 0; k < beats; k++) {
            double t = beatTimes[k], T = tempo(k, rampFrom, rampTo, out.bpm, target);
            x.outChanges.add(new Change(t, out.loopStart + (k % outLoopBeats) * out.beatSec, (T * out.beatSec) / 60, true, outLoop));
            x.inChanges.add(new Change(t, inn.loopStart + ((k * fold) % inLoopBeats) * inn.beatSec, (T * inPerBeat) / 60, true, inLoop));
        }
        double releaseAt = beatTimes[beats];
        x.outChanges.add(new Change(releaseAt + 0.05, out.loopStart, 1, false, null));
        x.inChanges.add(new Change(releaseAt, inn.loopEnd, 1, true, null));
        double elementAt = beatTimes[beats + settleBeats];
        double elementTrackTime = inn.loopEnd + (elementAt - releaseAt);
        x.inChanges.add(new Change(elementAt + 0.1, elementTrackTime + 0.1, 1, false, null));
        int midBeat = (int) Math.round((rampFrom + rampTo) / 2.0);
        x.t0 = t0;
        x.beatTimes = beatTimes;
        x.releaseAt = releaseAt;
        x.elementAt = elementAt;
        x.elementTrackTime = elementTrackTime;
        x.enterEnd = beatTimes[rampFrom];
        x.rampEnd = beatTimes[rampTo];
        x.mid = beatTimes[midBeat];
        x.bar = 4 * (60 / tempo(midBeat, rampFrom, rampTo, out.bpm, target));
        x.handoffAt = beatTimes[midBeat];
        x.beats = beats;
        x.settleBeats = settleBeats;
        x.rampFrom = rampFrom;
        x.rampTo = rampTo;
        return x;
    }

    static double tempo(int k, int rampFrom, int rampTo, double outBpm, double target) {
        return k < rampFrom ? outBpm : k >= rampTo ? target : outBpm + ((target - outBpm) * (k - rampFrom + 0.5)) / (rampTo - rampFrom);
    }
}
