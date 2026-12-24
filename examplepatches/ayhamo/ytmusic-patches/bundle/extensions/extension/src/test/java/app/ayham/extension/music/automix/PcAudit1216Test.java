package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/** The PC audit of 2026-12-16 checked on the phone: one regression test per fix made here. */
public class PcAudit1216Test {
    @SuppressWarnings("unchecked")
    private static MixOverride ov(String json) {
        return MixOverride.fromJson((Map<String, Object>) Json.parse(json));
    }

    private static Analysis song(String id, double bpm, double dur) {
        Analysis a = PlannerTest.song(id, bpm, dur, 1);
        a.firstDownbeatSec = 0.4;
        a.tailGrid.firstDownbeatSec = 0.4;
        a.introEndSec = 0;
        return a;
    }

    /** A length alone on a pair too far apart for v2: the filter mix, as with no pick at all. */
    @Test
    public void aLengthAloneOnAPairTooFarApartPlaysTheFilterMix() {
        Planner.Settings s = new Planner.Settings();
        s.version = 3;
        Analysis a = song("a", 140, 240), b = song("b", 100, 240);
        Planner.Plan none = Planner.plan(s, "a", "b", a, b, 240, 60, 60 + PlannerTest.EARLIEST_LEAD, null, null, 1, 1, false);
        Planner.Plan len = Planner.plan(s, "a", "b", a, b, 240, 60, 60 + PlannerTest.EARLIEST_LEAD, null, ov("{\"v\":1,\"bars\":8}"), 1, 1, false);
        assertEquals(none.toString(), none.style, len.style);
        assertTrue(String.valueOf(len.warnings), len.warnings == null || len.warnings.stream().noneMatch(w -> w.contains("plays without beat match")));
    }

    /** B's room before its first cue counts the cue at B's rate, also when Auto speeds A up. */
    @Test
    public void theMixInsRoomBeforeTheFirstCueIsAtBsRate() {
        String json = "{\"v\":1,\"preset\":\"custom\",\"bars\":8,\"lanes\":{\"volume\":\"overlap\",\"eq\":\"none\",\"effect\":\"none\"},"
                + "\"window\":{\"out\":{\"sec\":102.6},\"in\":{\"sec\":148.9}},\"cues\":{\"in\":[[10.15,6.15]]}}";
        Planner.Plan p = Planner.plan(PlannerTest.original(), "a", "b", song("a", 140, 204), song("b", 130, 159), 204, 20, 24.5, null, ov(json), 1, 1, false);
        assertTrue(p.toString(), p.mixInTrackTime <= 159 - 0.3 - 10.15 * p.rate + 1e-6);
    }

    /** Sync's glide back in the plan's rate curve: its own 0.5% a second, as the decks play it. */
    @Test
    public void syncsGlideBackIsItsOwnSpeed() {
        // Mix's own step count for the deck (Mix.java: ceil of the gap over 0.5% x 0.25 s), about 12 s, not 1%'s 6 s
        double deck = Math.ceil(Math.abs(1.06 - 1) / (Planner.SYNC_BACK_PER_SEC * Mix.GLIDE_STEP_SEC)) * Mix.GLIDE_STEP_SEC;
        assertEquals(deck, Curves.glideSec(1.06, 1, Planner.SYNC_BACK_PER_SEC), 1e-9);
        assertTrue(deck >= 12);
        assertEquals(Math.ceil(Math.abs(1.06 - 1) / Mix.GLIDE_STEP) * Mix.GLIDE_STEP_SEC, Curves.glideSec(1.06, 1, 0), 1e-9);
        assertEquals(0, Curves.glideSec(1.001, 1, Planner.SYNC_BACK_PER_SEC), 1e-9);
    }

    /** editor.md §10 rule 4: without beat match the drawing beat is the file's gridBpm over A's playlist speed. */
    @Test
    public void aDrawingsBeatWithoutBeatMatch() {
        String json = "{\"v\":1,\"preset\":\"custom\",\"bars\":8,\"beatMatch\":\"off\",\"gridBpm\":120,"
                + "\"lanes\":{\"volume\":\"overlap\",\"eq\":\"none\",\"effect\":\"none\"}}";
        Planner.Plan p = Planner.plan(PlannerTest.original(), "a", "b", song("a", 140, 240), song("b", 140, 240), 240, 60, 60 + PlannerTest.EARLIEST_LEAD, null, ov(json), 1, 1, false);
        assertEquals(p.toString(), 0.5, p.drawBeatSec, 1e-9);
        Planner.Plan q = Planner.plan(PlannerTest.original(), "a", "b", song("a", 140, 240), song("b", 140, 240), 240, 60, 60 + PlannerTest.EARLIEST_LEAD, null, ov(json), 1.25, 1, false);
        assertEquals(q.toString(), 0.4, q.drawBeatSec, 1e-9);
    }

    /** best-mix.md rule 9.4: the queue read again before the append. */
    @Test
    public void aBlockIsAppendedOnlyToTheQueueItWasDrawnFor() {
        List<String> songs = new ArrayList<>();
        for (int i = 0; i < 10; i++) songs.add("s" + i);
        BestMix.Run r = new BestMix.Run(songs, "s0");
        r.written.addAll(Arrays.asList("s1", "s2"));
        assertNull(r.beforeAppend("s2", "s1", false, Collections.singletonList("s2")));
        assertEquals("wait", r.beforeAppend("s2", "s1", false, Arrays.asList("s2", "x9")));
        assertEquals("Shuffle is on", r.beforeAppend("s2", "s1", true, Collections.singletonList("s2")));
        assertEquals("the queue was replaced", r.beforeAppend("s2", "other", false, Collections.singletonList("y")));
    }

    /** analyse-queue.md rule 7: Automix off while the last song is analysed: stopped, not "Queue analysed". */
    @Test
    public void automixOffDuringTheLastSongStopsTheRun() {
        boolean[] on = {true};
        AnalyseQueue.Host h = new AnalyseQueue.Host() {
            public boolean enabled() { return on[0]; }
            public boolean mixPlaying() { return false; }
            public String known(String id) { return null; }
            public File download(String id) { return new File("slot", id + ".webm"); }
            public String analyse(String id, File file, long waitMs) {
                if (id.equals("b")) on[0] = false;
                return "done";
            }
            public void release(File file) { }
            public void sleep(long ms) { }
        };
        AnalyseQueue.State s = new AnalyseQueue.State();
        s.running = true;
        List<String> notes = new ArrayList<>();
        AnalyseQueue.run(s, Arrays.asList("a", "b"), h, st -> notes.add(AnalyseQueue.text(st)), 100, 300000, 0);
        assertTrue(s.stopped);
        assertEquals("Automix v2 is off", s.why);
        assertFalse(notes.get(notes.size() - 1), notes.get(notes.size() - 1).contains("Queue analysed"));
    }
}
