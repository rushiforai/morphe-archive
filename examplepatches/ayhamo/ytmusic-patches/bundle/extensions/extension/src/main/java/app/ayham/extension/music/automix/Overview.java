package app.ayham.extension.music.automix;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Automix overview's view of one mix (crossfade.js overviewSnapshot and automix-overview.js
 * lanes): the coming mix, or the one playing, on its own clock, 0 at its start. What each song
 * plays at mix time t and how loud, read from the plan's curves (plan.schema.json), so it draws
 * any engine's plan unchanged.
 */
public final class Overview {
    /** Set: nothing to draw, and why (a pick for the pair can still be shown and cleared). */
    public String why;
    public String fromId, toId, pairKey, fromTitle, fromArtist, toTitle, toArtist;
    /** The user's edit of this pair (editor.md), or null: Auto. */
    public MixOverride override;
    /** The grids the editor snaps to: A's end grid and B's opening, {downbeatSec, beatSec, bpm}; null: none. */
    public double[] outGrid, inGrid;
    /** Each song's length (s), NaN unknown. */
    public double outDur = Double.NaN, inDur = Double.NaN;
    /** The first song time the mix can start now (the planner's earliest). */
    public double earliest = Double.NaN;
    public Planner.Plan plan;
    public Planner.LoopPlan loop;
    public Planner.LoopSchedule x;
    public Curves curves;
    /** The mix's length on its clock (a loop mix: to the handover). */
    public double D;
    /** Where the music is on the mix's clock (negative: before it), NaN unknown. */
    public double at = Double.NaN;
    /** Seconds until the decks take over (before the mix), NaN unknown. */
    public double left = Double.NaN;
    /**
     * Where Preview seeks (previewAt): 10 s before the mix is heard, once the mix is built; and
     * where it jumps when it isn't built in time (previewLateAt, the old jump), 0: none.
     */
    public double previewAt, previewLateAt;
    public boolean live, editable;
    /** Why there is no loop mix for this pair, when the search found none. */
    public String loopNone;
    /** Why the loop mix or the blend plays (Automix.choiceWhy), or null. */
    public String choice;
    /** Work still running for this pair ("Analysing the next song: finding the beats"), or null. */
    public String waiting;
    /** How far [waiting] is, 0..1, or -1 when unknown. */
    public float waitDone = -1;
    /** [waiting] is an outcome (a failed or skipped analysis): no bar, no %. */
    public boolean waitNoBar;
    /** The song being analysed, or null. */
    public String waitingFor;
    /** The plan is a stand-in fade until the analysis lands (it is planned again then). */
    public boolean provisional;

    public String style() {
        return loop != null ? "loop" : plan.style;
    }

    public int bars() {
        return loop != null ? loop.totalBars : plan.bars;
    }

    /** "Auto · Blend": what the planner chose, as the preset row names it with no override (editor.md §7). */
    /** Every name autoName gives (the editor's first chip is as wide as the widest). */
    public static final String[] AUTO_NAMES = {"Auto", "Auto · Loop", "Auto · Hand-over", "Auto · Bridge", "Auto · Fade",
            "Auto · Filter", "Auto · Drop-in", "Auto · Muffle", "Auto · Echo out", "Auto · Glide", "Auto · Blend"};

    public String autoName() {
        if (loop != null) return "Auto · Loop";
        if (plan == null) return "Auto";
        if ("crossfade".equals(plan.style)) return plan.handoff ? "Auto · Hand-over" : plan.bridge ? "Auto · Bridge" : "Auto · Fade";
        if ("filter".equals(plan.style)) return "Auto · Filter";
        if ("dropin".equals(plan.shape)) return "Auto · Drop-in";
        if ("muffle".equals(plan.shape)) return "Auto · Muffle";
        if ("echo".equals(plan.shape)) return "Auto · Echo out";
        return plan.glide != null ? "Auto · Glide" : "Auto · Blend";
    }

    /** "Blend · 8 bars · 120→124 BPM · 16.0 s" (automix-overview.js describe). */
    public String describe() {
        if (loop != null) {
            return String.format(Locale.ROOT, "Loop mix · %d bars · %d→%d BPM · %.1f s", loop.totalBars, Math.round(loop.out.bpm), Math.round(loop.in.bpm), D);
        }
        if (plan != null && plan.noFade) return provisional ? "No mix yet · planned once analysed" : "No mix · the next song starts when this one ends";
        if (provisional) return String.format(Locale.ROOT, "Fade for now · %.1f s · replanned once analysed", D);
        // Automix v2 names its ways: the hand-over and bridge of a pair it can't beatmatch, the drop-in, muffle and glide
        if ("crossfade".equals(plan.style)) {
            return String.format(Locale.ROOT, "%s · %.1f s", plan.bridge ? "Beatless bridge" : plan.handoff ? "Hand-over" : "Fade", D)
                    + (plan.reason != null ? " · " + plan.reason : "");
        }
        // (editor.md §7: A's and B's BPM when they round apart, else the plan's)
        double outBpm = plan.outBpm > 0 ? plan.outBpm : plan.bpm;
        String bpm = plan.inBpm > 0 && Math.round(plan.inBpm) != Math.round(outBpm)
                ? Math.round(outBpm) + "→" + Math.round(plan.inBpm) + " BPM"
                : Math.round(plan.bpm) + " BPM";
        String kind = "filter".equals(plan.style) ? "Filter mix" : "dropin".equals(plan.shape) ? "Drop-in" : "muffle".equals(plan.shape) ? "Muffle"
                : "echo".equals(plan.shape) ? "Echo out" : plan.glide != null ? "Glide blend" : "Blend";
        return String.format(Locale.ROOT, "%s · %d bars · %s · %.1f s", kind, plan.bars, bpm, D);
    }

    /** The outgoing song's second at mix time t, NaN while it is silent. */
    public double outTrack(double t) {
        if (x != null) {
            if (t < 0) return loop.out.loopStart + t;
            return t < x.releaseAt ? seg(x.outChanges, t) : Double.NaN;
        }
        if (t < 0) return plan.mixOutTrackTime + t;
        if (t > D) return Double.NaN;
        // through its loop and its cue jumps, as heard (editor.md §14 rule 3)
        double[] c = cueAt(plan.cuesOut, t);
        if (c == null && plan.loopSec > 0) c = new double[]{0, plan.mixOutTrackTime, plan.loopSec};
        if (c == null) return outRun(t);
        double run = outRun(t) - outRun(c[0]);
        return c[1] + (c.length > 2 && c[2] > 0 ? run % c[2] : run);
    }

    private double outRun(double t) {
        return plan.glide != null ? clocks().out.applyAsDouble(t) : plan.mixOutTrackTime + t * plan.outRate;
    }

    /** The last jump at or before t, or null. */
    private static double[] cueAt(double[][] cues, double t) {
        double[] c = null;
        if (cues != null) for (double[] q : cues) if (q[0] <= t + 1e-9) c = q;
        return c;
    }

    /** The incoming song's second at mix time t, NaN while it is silent. */
    public double inTrack(double t) {
        if (t < 0) return Double.NaN;
        if (x != null) return t < x.releaseAt ? seg(x.inChanges, t) : loop.in.loopEnd + (t - x.releaseAt);
        double run = inRun(t);
        double[] c = Double.isNaN(run) ? null : cueAt(plan.cuesIn, t);
        if (c == null) return run;
        // (a jump's own speed up to the mix's end, then B's)
        double from = c.length > 3 ? (Math.min(t, D) - c[0]) * c[3] + (t > D ? run - inRun(D) : 0) : run - inRun(c[0]);
        return c[1] + (c.length > 2 && c[2] > 0 ? from % c[2] : from);
    }

    private double inRun(double t) {
        if ("blend".equals(plan.style) && plan.glide != null) return clocks().in.applyAsDouble(t);
        // as the decks play it (Mix.blend): B silent until its late entry (mix-file.md rule 2), at the
        // plan's rate (a playlist speed too, spotify-mixes.md rule 10), then on at its own speed
        double late = plan.inDelaySec > 0 ? Math.min(plan.inDelaySec, D) : 0;
        if (t < late) return Double.NaN;
        double rate = plan.rate > 0 ? plan.rate : 1, home = !Double.isNaN(plan.speedIn) ? plan.speedIn : 1;
        return t <= D ? plan.mixInTrackTime + (t - late) * rate : plan.mixInTrackTime + (D - late) * rate + (t - D) * home;
    }

    /** The glide's clocks, made once per plan: the waveform asks for them on every column. */
    private Planner.Plan clocksOf;
    private KickLock.Clocks clocks;

    private KickLock.Clocks clocks() {
        if (clocks == null || clocksOf != plan) {
            clocks = KickLock.blendClocks(plan);
            clocksOf = plan;
        }
        return clocks;
    }

    private static double seg(List<Planner.Change> changes, double t) {
        Planner.Change c = null;
        for (Planner.Change ch : changes) {
            if (ch.output <= t) c = ch;
            else break;
        }
        return c != null && c.active ? c.input + (t - c.output) * c.rate : Double.NaN;
    }

    /**
     * The outgoing song's second at mix time t for the drawing (editor.md §14 rule 3): outTrack where
     * it is heard, and past its last heard moment on at its own speed (the part not heard, dimmed).
     * NaN where it is silent inside the mix (a loop mix's gap).
     */
    public double outDrawTrack(double t) {
        double v = outTrack(t);
        if (!Double.isNaN(v) || t < 0) return v;
        double end, at;
        if (x != null) {
            double[] last = lastActive(x.outChanges, x.releaseAt);
            if (last == null || t < last[0]) return Double.NaN;
            end = last[0];
            at = last[1];
        } else {
            end = D;
            at = outTrack(D);
        }
        if (Double.isNaN(at)) return Double.NaN;
        double own = plan != null && plan.speedOut > 0 ? plan.speedOut : 1;
        return at + (t - end) * own;
    }

    /**
     * The incoming song's second at mix time t for the drawing (§14 rule 3): inTrack where it is
     * heard, and before its first heard moment going backwards from where it enters (dimmed).
     */
    public double inDrawTrack(double t) {
        double v = inTrack(t);
        if (!Double.isNaN(v)) return v;
        double start, at;
        if (x != null) {
            Planner.Change first = null;
            for (Planner.Change c : x.inChanges) {
                if (c.active) {
                    first = c;
                    break;
                }
            }
            if (first == null) return Double.NaN;
            start = first.output;
            at = first.input;
        } else {
            boolean glide = "blend".equals(plan.style) && plan.glide != null;
            start = glide ? 0 : plan.inDelaySec > 0 ? Math.min(plan.inDelaySec, D) : 0;
            at = glide ? clocks().in.applyAsDouble(0) : plan.mixInTrackTime;
        }
        if (t >= start) return Double.NaN;
        double own = plan != null && plan.speedIn > 0 ? plan.speedIn : 1;
        return at - (start - t) * own;
    }

    /** The mix time and song second where the last active stretch before [until] ends, or null. */
    private static double[] lastActive(List<Planner.Change> changes, double until) {
        double[] out = null;
        for (int i = 0; i < changes.size(); i++) {
            Planner.Change c = changes.get(i);
            if (c.output >= until) break;
            if (!c.active) continue;
            double end = i + 1 < changes.size() ? Math.min(until, changes.get(i + 1).output) : until;
            out = new double[]{end, c.input + (end - c.output) * c.rate};
        }
        return out;
    }

    /** Whether song [lane] (0: the playing one) is heard at mix time t: not, it is drawn dimmed (§14 rule 3). */
    public boolean heard(int lane, double t) {
        return !Double.isNaN(lane == 0 ? outTrack(t) : inTrack(t));
    }

    /**
     * Whether song [lane] (0: the playing one) is drawn dimmed at mix time t (§14 rule 3): by the
     * window, not by what the decks play. The playing song after the window, the next song before
     * it; the playing song before the window and the next song after it in full colour. (A loop
     * mix's A goes quiet at its release, inside the window, and a late B entry comes in inside it:
     * both stay in full colour there.)
     */
    public boolean dimmed(int lane, double t) {
        return lane == 0 ? t > D : t < 0;
    }

    /**
     * The stretch of the mix's clock the drawing shows, {t0, t1}: the window [0, D] with a pad each
     * side (4 s, or 24% of D when longer), of which the part [f0, f1] (fractions of the whole) is in
     * view when zoomed.
     */
    public static double[] span(double D, double f0, double f1) {
        double pad = Math.max(4, D * 0.24), all = D + 2 * pad;
        return new double[]{-pad + f0 * all, -pad + f1 * all};
    }

    /** Where the mix starts on the playing song's clock: the loop's start, else the blend's mix-out. */
    public double start() {
        return loop != null ? loop.out.loopStart : plan.mixOutTrackTime;
    }

    /** Preview seeks this long before the mix is heard (editor.md §6; crossfade.js PREVIEW_LEAD). */
    public static final double PREVIEW_LEAD = 10;

    /** Where the mix is first heard: a loop's start, a blend's tempo ramp, else the mix-out. */
    static double heardAt(Planner.Plan plan, Planner.LoopPlan loop) {
        if (loop != null) return loop.out.loopStart;
        return plan.mixOutTrackTime - ("blend".equals(plan.style) ? plan.rampSongSec : 0);
    }

    /** Preview's seek once the mix is built and armed: PREVIEW_LEAD before it is heard. */
    static double previewAt(Planner.Plan plan, Planner.LoopPlan loop) {
        return heardAt(plan, loop) - PREVIEW_LEAD;
    }

    /**
     * Preview's jump when the mix isn't built in time (the old jump, editor.md §6): the hand lead,
     * the tick's build lead [tailLead] + 3 s and the ramp before the mix-out (a loop: 8 s for the
     * build lead), so the tick still builds it after the jump.
     */
    static double previewLateAt(Planner.Plan plan, Planner.LoopPlan loop, double tailLead) {
        if (loop != null) return loop.out.loopStart - Mix.HAND_LEAD - 8;
        return plan.mixOutTrackTime - Mix.HAND_LEAD - (tailLead + 3 + plan.rampSongSec);
    }

    /** Preview waits for a mix of ours to be built: a loop mix or a blend, not Morphe's fade. */
    public boolean previewWaits() {
        return loop != null || plan != null && !plan.fallback;
    }

    /**
     * The play button's mode (editor.md §14 rule 6): "preview", "stop", "resume", or "" (not shown),
     * with [paused] whether YT's player is paused and no mix of ours heard. Near the mix is from
     * where Preview jumps to (its lead, a tempo ramp's too) on: there ■ stops rather than seeking.
     */
    public String playMode(boolean paused) {
        if (why != null || toId == null) return "";
        double left = Double.isNaN(at) ? Double.NaN : -at;
        // from the farther of Preview's two points: after its late jump too, ■ and not ▶ again
        double from = previewLateAt > 0 ? Math.min(previewAt, previewLateAt) : previewAt;
        double lead = plan == null && loop == null ? 0 : start() - from;
        boolean mixing = !Double.isNaN(left) && left <= 0 && -left <= D, near = left > 0 && left <= lead + 1;
        if (mixing || near) return paused ? "resume" : "stop";
        // a stand-in fade is editable and plays if the analysis doesn't land in time: it has its Preview
        // too (§6 greys it only with no mix planned; rule 6 hides it only with nothing editable)
        if (editable && previewAt > 0 && !Double.isNaN(left)) return paused ? "resume" : "preview";
        return "";
    }

    /**
     * The length pill's top (§14 rule 7) in a drawing [h] high whose window ends [edge] above its
     * foot: centred on the window's bottom edge, half over it, but never past the [room] under the
     * drawing (it was cut there, only the top half of its text showing).
     */
    public static float pillTop(float h, float edge, float pillH, float room) {
        float centred = h - edge - pillH / 2f;
        return Math.max(0, Math.min(centred, h + room - pillH));
    }

    /**
     * The play button's own press held until the player shows it (§14 rule 6): after our ■ or ▶ the
     * session still reads the old state for a moment, and a second tap meanwhile acted on that.
     */
    public static final class PlayHold {
        public static final long HOLD_MS = 1500;
        private boolean paused, on;
        private long until;

        /** Our press asked the player to be [paused] at [now] (ms). */
        public void set(boolean paused, long now) {
            this.paused = paused;
            on = true;
            until = now + HOLD_MS;
        }

        /** Whether to show the player paused: what was asked, until the session reads it or the hold runs out. */
        public boolean paused(boolean actual, long now) {
            if (!on) return actual;
            if (actual == paused || now >= until) {
                on = false;
                return actual;
            }
            return paused;
        }
    }

    public double gainOut(double t) {
        return value(curves.out.get("gain"), t, 1);
    }

    public double gainIn(double t) {
        return value(curves.in.get("gain"), t, 0);
    }

    /** A curve at t: held before its first point and after its last, linear between (plan.schema.json). */
    static double value(double[][] pts, double t, double neutral) {
        if (pts == null || pts.length == 0) return neutral;
        if (t <= pts[0][0]) return pts[0][1];
        for (int i = 1; i < pts.length; i++) {
            if (t <= pts[i][0]) {
                double a = pts[i - 1][0], b = pts[i][0];
                return pts[i - 1][1] + (pts[i][1] - pts[i - 1][1]) * ((t - a) / Math.max(1e-6, b - a));
            }
        }
        return pts[pts.length - 1][1];
    }

    /** The beats to draw between t0 and t1, {t, 1 on a bar's first beat}: the loop mix's own, else the blend's tempo. */
    public List<double[]> beats(double t0, double t1) {
        List<double[]> out = new ArrayList<>();
        if (x != null) {
            for (int k = 0; k < x.beatTimes.length; k++) out.add(new double[]{x.beatTimes[k], k % 4 == 0 ? 1 : 0});
            return out;
        }
        if (!(plan.bpm > 0) || "crossfade".equals(plan.style)) return out;
        double b = 60 / plan.bpm;
        for (long k = (long) Math.ceil(t0 / b); k * b <= t1; k++) out.add(new double[]{k * b, ((k % 4) + 4) % 4 == 0 ? 1 : 0});
        return out;
    }

    /** What a song row shows at its right end (editor.md §14 rule 2): "120 BPM", the Camelot pill, "3:20"; null: none. */
    public static final class SongTags {
        public String bpm, camelot, keyName, duration;

        /** One string per look, so the rows are made again only when it changes. */
        public String sig() {
            return bpm + "|" + camelot + "|" + keyName + "|" + duration;
        }
    }

    /**
     * The row's tags from the song's saved analysis (rule 2); a song not analysed yet has no BPM and
     * no pill, its duration from YT's player when it is the song playing.
     */
    public static SongTags songTags(String id) {
        Analysis a = id == null || Automix.context() == null ? null : Analyzer.getAny(Automix.context(), id);
        double playerSec = Double.NaN;
        if ((a == null || !(a.durationSec > 0)) && id != null && id.equals(Automix.currentId())) {
            long ms = Automix.durationMs();
            if (ms > 0) playerSec = ms / 1000.0;
        }
        return songTags(a, playerSec);
    }

    /** The tags from analysis [a] (null: not analysed), [playerSec] the length the player knows (NaN: none). */
    public static SongTags songTags(Analysis a, double playerSec) {
        SongTags t = new SongTags();
        if (a != null) {
            if (a.bpm > 0) t.bpm = Math.round(a.bpm) + " BPM";
            t.camelot = camelot(a.camelotNum, a.camelotLetter, a.keyName, a.keyConfidence);
            if (t.camelot != null && a.keyName != null && !a.keyName.isEmpty()) t.keyName = a.keyName;
        }
        double dur = a != null && a.durationSec > 0 ? a.durationSec : playerSec;
        if (dur > 0) t.duration = clock(dur);
        return t;
    }

    /** The confidence a key is shown at (as Best Mix and the planner take a key): under it, no pill. */
    public static final double KEY_MIN_CONFIDENCE = 0.5;

    /**
     * A key's Camelot code ("2B") for the pill (editor.md §14 rule 8): the analysis' own, else from
     * its key name by the analyser's own table (BeatGrid.camelot: "F# major", "E♭ minor", "Eb min");
     * null with no key or a key under KEY_MIN_CONFIDENCE. A display mapping only: the analysis is
     * not changed.
     */
    public static String camelot(int num, char letter, String keyName, double confidence) {
        if (!(confidence >= KEY_MIN_CONFIDENCE)) return null;
        if (num > 0 && (letter == 'A' || letter == 'B')) return num + "" + letter;
        if (keyName == null || keyName.trim().isEmpty()) return null;
        String k = keyName.trim();
        // (the analyser reads any second word but "maj…" as minor: a name here says which)
        String[] parts = k.split("\\s+");
        String mode = parts.length == 2 ? parts[1].toLowerCase(Locale.ROOT) : "";
        if (!mode.startsWith("maj") && !mode.startsWith("min")) return null;
        Analysis scratch = new Analysis();
        if (!BeatGrid.camelot(Character.toUpperCase(k.charAt(0)) + k.substring(1), scratch)) return null;
        return scratch.camelotNum + "" + scratch.camelotLetter;
    }

    /**
     * The length pill's text (editor.md §14 rule 7) for the edit [ov] (null: Auto): the bars asked,
     * else "Auto · N bars" with the plan's; a Loop pick its loop's bars; a plan with no bars (a
     * crossfade-style one) its seconds.
     */
    public String pillText(MixOverride ov) {
        int asked = ov != null ? ov.bars : 0;
        boolean loopPick = ov != null && "loop".equals(ov.preset);
        int shown = why != null ? 0 : loop != null ? loop.totalBars : plan != null && !"crossfade".equals(plan.style) ? plan.bars : 0;
        String secs = why == null && D > 0 ? String.format(Locale.ROOT, "%.1f s", D) : "";
        if (asked > 0 && !loopPick) return shown == 0 && !secs.isEmpty() ? secs : asked + " bars";
        if (shown > 0) return loopPick ? shown + " bars" : "Auto · " + shown + " bars";
        return secs.isEmpty() ? "Auto" : secs;
    }

    public static String clock(double s) {
        long v = Math.max(0, Math.round(Double.isNaN(s) ? 0 : s));
        return v / 60 + ":" + String.format(Locale.ROOT, "%02d", v % 60);
    }
}
