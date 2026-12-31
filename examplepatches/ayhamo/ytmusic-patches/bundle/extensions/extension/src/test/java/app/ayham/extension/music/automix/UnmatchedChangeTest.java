package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.function.DoubleUnaryOperator;

import org.junit.Before;
import org.junit.Test;

/** Two songs whose beats can't be matched: the change as radio does it, and an echo out in the next song's beat. */
public class UnmatchedChangeTest {
    private static final DoubleUnaryOperator LOUD = t -> -10;

    @Before
    public void noHistory() {
        Planner.forgetMoves();
    }

    /** 8 LU a second quieter from [from] on. */
    private static DoubleUnaryOperator fades(double from) {
        return t -> t < from ? -10 : -10 - 8 * (t - from);
    }

    private static Analysis.Curve curve(double dur, DoubleUnaryOperator f) {
        Analysis.Curve c = new Analysis.Curve();
        c.step = 0.1;
        c.values = new double[(int) Math.round(dur / c.step)];
        for (int i = 0; i < c.values.length; i++) c.values[i] = f.applyAsDouble(i * c.step);
        return c;
    }

    /** 200 s on a steady grid from 0 s, as loud as [level] says. */
    private static Analysis song(String id, double bpm, DoubleUnaryOperator level) {
        Analysis a = PlannerTest.song(id, bpm, 200, 1);
        a.firstDownbeatSec = 0;
        a.tailGrid.firstDownbeatSec = 0;
        a.introEndSec = 0;
        a.loudnessCurve = curve(200, level);
        a.bassCurve = curve(200, t -> level.applyAsDouble(t) > -30 ? 1 : 0);
        return a;
    }

    private static Planner.Plan plan(Analysis a, Analysis b, Planner.Sung sung, MixOverride ov) {
        return Planner.plan(new Planner.Settings(), "a", "b", a, b, 200, 20, 26.5, sung, ov, 1, 1);
    }

    private static Planner.Plan plan(Analysis a, Analysis b) {
        return plan(a, b, null, null);
    }

    @Test
    public void theNextSongStartsWhereThePlayingOneHasDropped() {
        Planner.Plan p = plan(song("a", 120, fades(190)), song("b", 80, LOUD));
        assertTrue(p.toString(), p.segue && p.handoff);
        assertEquals(191, p.mixOutTrackTime, 1.2);
        assertTrue(p.durationSec >= 0.6 && p.durationSec <= 3);
        assertEquals(1, p.rate, 0);
        for (double[] q : p.curves.in.get("gain")) assertTrue(q[0] < 0.1 || q[1] > 0.99);
    }

    @Test
    public void aSongThatStopsDeadGetsItTooAndThePlayerLetsItThrough() {
        Planner.Plan p = plan(song("a", 120, LOUD), song("b", 80, LOUD));
        assertTrue(p.toString(), p.segue);
        assertTrue(p.mixOutTrackTime > 199 && p.mixOutTrackTime + p.durationSec <= 200);
        assertTrue(p.durationSec < 1);
        assertTrue("refused at " + p.durationSec + " s", Planner.longEnough(p));
        p.segue = false;
        assertFalse("any other mix still needs 1 s", Planner.longEnough(p));
    }

    /** The decks' own fader, not only the plan's curve. */
    @Test
    public void itIsPlayedAtFullLevelFromTheStart() {
        for (Analysis a : new Analysis[]{song("a", 120, fades(190)), song("a", 120, LOUD)}) {
            Planner.Plan p = plan(a, song("b", 80, LOUD));
            Mix m = Mix.blend(p, "a", "b", 200);
            assertEquals(0, m.in.gain.at(m.t0 - 0.001), 1e-6);
            assertTrue(p.durationSec + " s: " + m.in.gain.at(m.t0 + 0.02), m.in.gain.at(m.t0 + 0.02) > 0.99);
            assertEquals(1, m.out.gain.at(m.t0), 1e-3);
            assertEquals(0, m.out.gain.at(m.t0 + m.D), 1e-3);
            // YT is asked for the next song after the decks took over, and before the playing one ends
            assertTrue("asked at " + m.askAt, m.askAt > 0 && m.askAt < m.outEnd);
        }
        Planner.Plan other = plan(song("a", 120, LOUD), song("b", 80, LOUD));
        other.segue = false;
        Mix m = Mix.blend(other, "a", "b", 200);
        assertEquals("any other fade is still equal power", Math.sqrt(0.5), m.in.gain.at(m.t0 + m.D / 2), 0.01);
    }

    /** It is the next song's first sound that has to land on the beat, not the plan's start. */
    @Test
    public void theFirstSoundLandsOnThePlayingSongsBeat() {
        for (double silent : new double[]{0, 0.3, 1.2}) {
            for (double[] s : new double[][]{{120, 190}, {97, 189.3}, {133, 190.7}}) {
                Planner.Plan p = plan(song("a", s[0], fades(s[1])), song("b", s[0] * 0.67, t -> t < silent - 0.01 ? -90 : -10));
                assertTrue(p.toString(), p.segue);
                double beats = (p.mixOutTrackTime + silent - p.mixInTrackTime) / (60 / s[0]);
                assertEquals(s[0] + ", " + silent + " s of silence", Math.round(beats), beats, 0.06);
            }
        }
    }

    @Test
    public void silenceAtTheHeadIsSkipped() {
        Planner.Plan p = plan(song("a", 120, fades(190)), song("b", 80, t -> t < 1 ? -90 : -10));
        assertTrue(p.toString(), p.segue);
        assertTrue("in at " + p.mixInTrackTime, p.mixInTrackTime > 0.4 && p.mixInTrackTime <= 1);
    }

    /** A next song that opens quietly until [quiet], with no beat there. */
    private static Analysis opens(double quiet) {
        Analysis b = song("b", 80, t -> t < quiet ? -25 : -10);
        b.bassCurve = curve(200, t -> t < quiet ? 0 : 1);
        return b;
    }

    @Test
    public void aQuietOpeningStartsUnderThePlayingSongsEnd() {
        for (double quiet : new double[]{4, 8, 13}) {
            Planner.Plan p = plan(song("a", 120, LOUD), opens(quiet));
            assertTrue(p.toString(), p.segue && p.leadSec > 0);
            double full = p.mixOutTrackTime + quiet - p.mixInTrackTime;
            assertTrue(quiet + " s: full at " + full, full > 197 && full < 199.5);
            assertTrue(p.mixOutTrackTime + p.durationSec <= 200);
            Mix m = Mix.blend(p, "a", "b", 200);
            assertEquals("the playing song isn't lowered during the lead", 1, m.out.gain.at(m.t0 + p.leadSec - 0.05), 0.001);
            assertEquals(0, m.out.gain.at(m.t0 + m.D), 1e-3);
            assertTrue("the next one is never held back", m.in.gain.at(m.t0 + 0.015) > 0.99);
            // YT's title and lyrics stay on the playing song that long (or until 1.5 s before its end), and its player still has time to load
            assertEquals(Math.min(m.t0 + p.leadSec, m.outEnd - 1.5), m.askAt, 1e-9);
            assertTrue(m.askAt > m.t0 + p.leadSec - 1.5 && m.elementAt >= m.askAt + 1.5 + Mix.NEXT_LEAD - 1e-9);
        }
    }

    @Test
    public void notWithAnOpeningThatIsLongHasABeatOrIsSungOverTheLastLine() {
        Analysis a = song("a", 120, LOUD), beat = song("b", 80, t -> t < 8 ? -25 : -10);
        Planner.Sung over = new Planner.Sung(), after = new Planner.Sung();
        over.out = after.out = new double[][]{{150, 199}};
        over.in = new double[][]{{0, 8}};
        after.in = new double[][]{{20, 60}};
        assertEquals(0, plan(a, opens(20)).leadSec, 0);
        assertEquals(0, plan(a, beat).leadSec, 0);
        assertEquals(0, plan(a, opens(8), over, null).leadSec, 0);
        assertTrue(plan(a, opens(8), after, null).leadSec > 8);
        assertEquals("a playing song gone quiet itself", 0, plan(song("a", 120, t -> t < 170 ? -10 : -28), opens(8)).leadSec, 0);
    }

    @Test
    public void aQuietOpeningMovedByHandKeepsItsKind() {
        Analysis a = song("a", 120, LOUD), b = opens(8);
        Planner.Plan own = plan(a, b), p = plan(a, b, null, placed(own.mixOutTrackTime - 3, own.mixInTrackTime));
        assertEquals(own.leadSec, p.leadSec, 1e-9);
        assertEquals(own.mixOutTrackTime - 3, p.mixOutTrackTime, 1e-6);
        // later than Auto's own place, with the playing song already past that
        double at = own.mixOutTrackTime;
        Planner.Plan late = Planner.plan(new Planner.Settings(), "a", "b", a, b, 200, at - 5, at + 0.1, null, placed(at + 0.2, own.mixInTrackTime), 1, 1);
        assertEquals(own.leadSec, late.leadSec, 1e-9);
        // the opening skipped: the two fade across each other
        Planner.Plan skipped = plan(a, b, null, placed(at, 20));
        assertTrue(skipped.toString(), skipped.leadSec == 0 && !skipped.segue && skipped.handoff);
        assertEquals(own.durationSec, skipped.durationSec, 1e-9);
        Mix m = Mix.blend(skipped, "a", "b", 200);
        assertTrue(m.out.gain.at(m.t0 + m.D * 0.6) < 0.8);
    }

    @Test
    public void aQuietOpeningNeverRunsPastThePlayingSongsEnd() {
        Analysis a = song("a", 120, LOUD), b = opens(8);
        // seeked to where its length no longer fits: what Auto plays from there
        for (double earliest : new double[]{192, 196}) {
            Planner.Plan p = Planner.plan(new Planner.Settings(), "a", "b", a, b, 200, earliest - 5, earliest, null, placed(150, plan(a, b).mixInTrackTime), 1, 1);
            assertEquals(p.toString(), 0, p.leadSec, 0);
            assertFalse(p.toString(), p.segue);
        }
        // dragged to the end at a playlist speed
        Planner.Plan own = Planner.plan(new Planner.Settings(), "a", "b", a, b, 200, 20, 26.5, null, null, 1.05, 0.96);
        Planner.Plan p = Planner.plan(new Planner.Settings(), "a", "b", a, b, 200, 20, 26.5, null, placed(1000, own.mixInTrackTime), 1.05, 0.96);
        assertTrue(p.toString(), p.leadSec > 0);
        assertEquals(199.9, p.mixOutTrackTime + p.durationSec * 1.05, 1e-3);
        assertEquals(Planner.windowLimits(p, 200, 200, 26.5)[1], p.mixOutTrackTime, 1e-3);
    }

    @Test
    public void atAPlaylistSpeedTheFullPartStillComesJustBeforeTheEnding() {
        Planner.Plan p = Planner.plan(new Planner.Settings(), "a", "b", song("a", 120, LOUD), opens(8), 200, 20, 26.5, null, null, 1.05, 0.96);
        assertTrue(p.toString(), p.leadSec > 0);
        double full = p.mixOutTrackTime + (8 - p.mixInTrackTime) / 0.96 * 1.05;
        assertTrue("full at " + full, full > 197 && full < 199.5);
        assertTrue(p.mixOutTrackTime + p.durationSec * 1.05 <= 200);
    }

    @Test
    public void matchedPairsAndPickedLengthsKeepTheirMix() {
        assertFalse(plan(song("a", 120, fades(190)), song("b", 122, LOUD)).segue);
        MixOverride ov = new MixOverride();
        ov.bars = 4;
        assertFalse(plan(song("a", 120, fades(190)), song("b", 80, LOUD), null, ov).segue);
    }

    private static MixOverride placed(double out, double in) {
        MixOverride ov = new MixOverride();
        if (out >= 0) ov.out = window(out);
        if (in >= 0) ov.in = window(in);
        return ov;
    }

    private static MixOverride.Position window(double sec) {
        return MixOverride.Position.secondsOnly(0, sec);
    }

    @Test
    public void movedInTheEditorItKeepsItsLengthAndFaders() {
        Analysis a = song("a", 120, fades(190)), b = song("b", 80, LOUD);
        Planner.Plan own = plan(a, b), p = plan(a, b, null, placed(own.mixOutTrackTime - 1.23, 0.4));
        assertTrue(p.toString(), p.segue && p.handoff && !p.fallback);
        assertEquals(own.mixOutTrackTime - 1.23, p.mixOutTrackTime, 1e-6);   // not snapped to a downbeat
        assertEquals(0.4, p.mixInTrackTime, 1e-6);
        assertEquals(own.durationSec, p.durationSec, 1e-9);
        Mix m = Mix.blend(p, "a", "b", 200);
        assertTrue(m.in.gain.at(m.t0 + 0.02) > 0.99);
        // the overview lets it go no further than the planner does
        assertEquals(200 - 0.1 - own.durationSec, Planner.windowLimits(own, 200, 200, 26.5)[1], 1e-9);
        // held inside the song; one already played: the planner's own
        assertEquals(200 - 0.1 - own.durationSec, plan(a, b, null, placed(199.9, -1)).mixOutTrackTime, 1e-6);
        assertEquals(own.mixOutTrackTime, plan(a, b, null, placed(5, -1)).mixOutTrackTime, 1e-6);
    }

    @Test
    public void movedWithAChoiceOfItsOwnItIsAsPicked() {
        Analysis a = song("a", 120, fades(190)), b = song("b", 80, LOUD);
        MixOverride length = placed(180, -1), preset = placed(180, -1), match = placed(180, -1);
        length.bars = 4;
        preset.preset = "smooth";
        match.beatMatch = "off";
        for (MixOverride ov : new MixOverride[]{length, preset, match}) {
            Planner.Plan p = plan(a, b, null, ov);
            assertFalse(p.toString(), p.segue || p.handoff);
        }
    }

    @Test
    public void theLastLineIsSungToItsEnd() {
        Planner.Sung sung = new Planner.Sung();
        sung.out = new double[][]{{150, 192}};
        Planner.Plan p = plan(song("a", 120, t -> t < 190 ? -10 : t < 196 ? -19 : -60), song("b", 80, LOUD), sung, null);
        assertTrue(p.toString(), p.segue);
        assertTrue("out at " + p.mixOutTrackTime, p.mixOutTrackTime >= 191.7 && p.mixOutTrackTime < 192.6);
    }

    @Test
    public void anEchoOutRepeatsInTheNextSongsBeat() {
        // both sing to the end and from the start, and the next song starts too quietly for a radio change
        Planner.Sung sung = new Planner.Sung();
        sung.out = new double[][]{{140, 185.4}, {186.1, 200}};
        sung.in = new double[][]{{0, 60}};
        int seen = 0;
        for (double bpm : new double[]{80, 88, 150, 165}) {
            Planner.Plan p = plan(song("a", 120, LOUD), song("b", bpm, t -> t < 8 ? -20 : -10), sung, null);
            if (p.echo == null) continue;
            seen++;
            double k = p.echo.delaySec / (60 / bpm);
            assertTrue(bpm + ": " + p.echo.delaySec, Math.abs(k - 0.5) < 1e-6 || Math.abs(k - 1) < 1e-6 || Math.abs(k - 2) < 1e-6);
            assertEquals(p.echo.fromSec, p.echo.preSec + p.echo.delaySec, 1e-6);
            assertEquals("the echo lasts as long as the mix", p.durationSec, p.echo.beats * p.echo.delaySec, 1e-6);
            assertEquals("the beat before the last is sung: only the last one is fed", 0.5, p.echo.fromSec, 1e-6);
            double[][] hp = p.curves.out.get("highpassHz");
            assertNotNull(hp);
            assertEquals("the bass goes on the catch, not before it", 20, hp[0][1], 1e-6);
            for (double[] q : hp) assertTrue(q[0] < 0.1 || q[1] == 200);
        }
        assertTrue("only " + seen + " of 4 pairs got an echo", seen >= 3);
    }

    private static Analysis.BeatSide beats(double from) {
        Analysis.BeatSide b = new Analysis.BeatSide();
        b.bpm = 120;
        b.beats = new double[80];
        for (int i = 0; i < 80; i++) b.beats[i] = from + i * 0.5;
        b.downbeats = new double[0];
        return b;
    }

    @Test
    public void theMeasuredBeatsSayHowFarTheNextSongIsOffPastTheKickLocksReach() {
        for (double late : new double[]{0.12, -0.1, 0, 0.03, -0.05}) {
            Analysis a = song("a", 120, LOUD), b = song("b", 120, LOUD);
            a.tailBeats = beats(160);
            b.headBeats = beats(late);
            Planner.Plan p = plan(a, b);
            assertEquals(p.toString(), "blend", p.style);
            assertEquals(p.toString(), Math.abs(late) > 0.0625 ? late : 0, p.beatShift, 0.01);
        }
    }
}
