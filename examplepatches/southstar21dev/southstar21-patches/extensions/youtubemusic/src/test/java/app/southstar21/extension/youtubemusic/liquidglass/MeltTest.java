package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.Spring;
import org.junit.Test;

/** The melting motions over time, against the times they were designed to take (ms). */
public class MeltTest {
    private static final float DP = 3f, DT = 1f / 240f, CELL = 12f;
    private static final boolean[] ALL = {true, true, true};
    private static final float[] FILLS = {0.06f, 0.12f, 0.06f};

    private interface Moment {
        void at(float t);
    }

    /** One piece from and until, and still from: ms, -1 for never. */
    private static final class Times {
        float from = -1, until = -1, still;
    }

    private static ButtonMelt row() {
        ButtonMelt row = new ButtonMelt(DP);
        for (int i = 0; i < 3; i++) {
            row.restX[i] = (97 + 98 * i) * DP;
            row.restY[i] = 158 * DP;
            row.size[i] = (i == 1 ? 72 : 56) * DP;
        }
        return row;
    }

    /**
     * Two tips meet in a cross for a frame as a neck parts, as drops do. Anything sharp that lasts
     * would be seen: frames so far go in and come out.
     */
    private static int creased(Loops loops, int before, float ms) {
        float sharpest = loops.sharpest();
        assertTrue("a spike at " + ms + ": " + sharpest, sharpest < 125f);
        int now = sharpest > 60f ? before + 1 : 0;
        assertTrue("creased for a while at " + ms, now <= 6);
        return now;
    }

    private static Times play(ButtonMelt row, float seconds, Moment moment) {
        Times out = new Times();
        Goo goo = new Goo();
        int creased = 0;
        for (int n = 0; n < seconds * 240; n++) {
            float t = n * DT;
            moment.at(t);
            row.step(DT);
            float ms = 1000 * (t + DT);
            row.shapes(goo, ALL, FILLS);
            Loops loops = Loops.of(goo, 0f, CELL);
            creased = creased(loops, creased, ms);
            if (row.joined()) {
                if (out.from < 0) out.from = ms;
                out.until = ms;
            }
            boolean off = false;
            for (int i = 0; i < 3; i++) {
                float w = row.sx[i] * row.size[i] / DP, h = row.sy[i] * row.size[i] / DP;
                if (i != 1) {
                    // Drawn along by play as far as it follows a finger.
                    float past = (i == 0 ? -row.x[0] : row.x[i]) / DP - Math.abs(row.x[1]) * 0.3f / DP;
                    assertTrue("past its place: " + past, past < 1f);
                }
                assertTrue("too large: " + w + " by " + h, i == 1 ? w < 75.7f && h < 75.7f : w < 62.5f && h < 58.9f);
                off |= Math.abs(row.x[i]) > 0.5f * DP || Math.abs(row.sx[i] - 1) * row.size[i] > 0.5f * DP
                        || Math.abs(row.sy[i] - 1) * row.size[i] > 0.5f * DP;
            }
            if (off) out.still = ms;
        }
        return out;
    }

    private static void rests(ButtonMelt row) {
        assertTrue(row.resting());
        for (int i = 0; i < 3; i++) {
            assertEquals(0f, row.x[i], 0f);
            assertEquals(1f, row.sx[i], 0f);
            assertEquals(1f, row.sy[i], 0f);
            assertEquals(0f, row.y[i], 0f);
            assertEquals(1f, row.alpha[i], 0f);
        }
    }

    /** The upper edge of the neck above {@code x}. */
    private static float edge(Goo goo, float x) {
        float out = 100 * DP, in = 158 * DP;
        for (int i = 0; i < 40; i++) {
            float y = (out + in) / 2f;
            if (goo.distance(x, y) < 0f) in = y;
            else out = y;
        }
        return in;
    }

    /** Halfway between the buttons their edges would show in the neck, unless they flow into each other. */
    @Test
    public void openingLeavesNoCreaseInTheNeck() {
        ButtonMelt row = row();
        row.page(0f, true, true, false);
        row.page(1f, true, true, false);
        Goo goo = new Goo();
        for (int n = 0; n < 60; n++) {
            row.step(DT);
            row.shapes(goo, ALL, FILLS);
            if (!row.joined() || row.x[0] > 30 * DP) continue;
            for (float x = 135 * DP; x < 158 * DP; x++) {
                float bend = edge(goo, x - 2f) - 2f * edge(goo, x) + edge(goo, x + 2f);
                assertTrue("a crease at " + x + ", step " + n + ": " + bend, Math.abs(bend) < 0.4f);
            }
        }
    }

    @Test
    public void openingPartsTheButtonsOutOfPlay() {
        ButtonMelt row = row();
        Spring page = new Spring(260f, 1f, 0.0005f);
        row.page(0f, true, true, true);
        page.target = 1f;
        Goo goo = new Goo();
        row.step(DT);
        row.shapes(goo, ALL, FILLS);
        assertEquals("one drop to begin with", 1, goo.count);
        Times t = play(row, 2.5f, at -> {
            page.step(DT);
            row.page(page.value, true, true, true);
        });
        assertEquals("joined about 0.14 s", 135, t.until - t.from, 25);
        assertTrue("calm soon: " + t.still, t.still < 290);
        rests(row);
    }

    @Test
    public void closingJoinsWithTheFinger() {
        ButtonMelt row = row();
        float[] page = {1f};
        play(row, 0.5f, at -> {
            page[0] = 1f - 0.1f * Math.min(1f, at / 0.3f);
            row.page(page[0], true, true, true);
        });
        assertTrue("halfway in", row.x[0] > 5 * DP && row.alpha[0] < 1f);
        // Let go before it closed: they come apart again.
        play(row, 2f, at -> row.page(Math.min(1f, page[0] + at * 0.3f), true, true, true));
        rests(row);
        play(row, 1f, at -> row.page(Math.max(0.03f, 1f - at * 2f), true, true, true));
        assertTrue("joined", row.joined());
    }

    @Test
    public void anOpeningStoppedHalfwayNeverJumps() {
        ButtonMelt row = row();
        row.page(0f, true, true, true);
        row.step(DT);
        float[] page = {0f}, last = {Float.NaN};
        play(row, 3f, at -> {
            page[0] = at < 0.4f ? at / 0.4f * 0.9f : at < 0.7f ? 0.9f - (at - 0.4f) * 0.8f : Math.min(1f, 0.66f + (at - 0.7f));
            row.page(page[0], true, true, true);
            if (!Float.isNaN(last[0])) assertTrue("jump at " + at, Math.abs(row.x[0] - last[0]) < 9 * DP);
            last[0] = row.x[0];
        });
        rests(row);
    }

    // region Presses

    private static void tapped(ButtonMelt row, int button, float at, float held) {
        if (Math.abs(at) < DT / 2) row.press(button);
        if (Math.abs(at - held) < DT / 2) row.release();
    }

    /** Felt more than seen: never one body, a few dp at most, and over soon. */
    private static Times lightly(ButtonMelt row, float seconds, Moment moment) {
        Times t = play(row, seconds, at -> {
            moment.at(at);
            assertFalse("joined", row.joined());
            for (int i = 0; i < 3; i++) assertTrue("far off: " + row.x[i] / DP, Math.abs(row.x[i]) < 8.1f * DP);
        });
        assertEquals("joined", -1f, t.from, 0f);
        return t;
    }

    @Test
    public void tappingPlayOnlyHasItsNeighboursLeanIn() {
        for (float held = 0.02f; held < 0.2f; held += 0.03f) {
            ButtonMelt row = row();
            float down = held;
            float[] most = {0f};
            Times t = lightly(row, 2f, at -> {
                tapped(row, ButtonMelt.PLAY, at, down);
                assertEquals("both the same", row.x[0], -row.x[2], 0.01f);
                assertEquals("play stays", 0f, row.x[1], 0f);
                most[0] = Math.max(most[0], row.x[0] / DP);
            });
            assertTrue("leans " + most[0], most[0] > 2f && most[0] < 3.6f);
            assertTrue("calm soon: " + t.still, t.still - 1000 * Math.max(0.08f, held) < 130);
            rests(row);
        }
    }

    @Test
    public void tappingNextMovesOnlyNext() {
        ButtonMelt row = row();
        Times t = lightly(row, 2f, at -> {
            tapped(row, ButtonMelt.NEXT, at, 0.09f);
            for (int i = 0; i < 2; i++) assertTrue("the others stay", row.x[i] == 0f && row.sx[i] == 1f);
            assertTrue("in: " + row.x[2] / DP, row.x[2] > -4.1f * DP);
        });
        assertTrue("calm soon: " + t.still, t.still < 250);
        rests(row);
    }

    @Test
    public void aHeldButtonKeepsStillAndApart() {
        for (int button = 0; button < 3; button++) {
            ButtonMelt row = row();
            int b = button;
            Goo goo = new Goo();
            Times t = lightly(row, 3f, at -> {
                tapped(row, b, at, 1f);
                // As far as a finger ever pulls it.
                if (at > 0.3f && at < 1f) row.pull(4 * DP, 3 * DP);
                if (at < 0.6f || at > 0.99f) return;
                assertEquals(b == 1 ? 4f : b == 0 ? 8f : 0f, row.x[b] / DP, 0.2f);
                row.shapes(goo, ALL, FILLS);
                assertEquals("apart", 3, Loops.of(goo, 0f, CELL).loops.size());
            });
            assertTrue("calm soon: " + t.still, t.still - 1000 < 200);
            rests(row);
        }
    }

    /** Tapped quickly it stays where the taps have it, instead of nodding with each. */
    @Test
    public void quickTapsKeepStill() {
        for (float every = 0.1f; every < 0.3f; every += 0.04f) {
            ButtonMelt row = row();
            float gap = every;
            lightly(row, 5 * gap + 1.5f, at -> {
                for (int n = 0; n < 5; n++) tapped(row, ButtonMelt.PLAY, at - n * gap, 0.06f);
                if (at > gap + 0.15f && at < 5 * gap) assertEquals("nods at " + at, 3.5f, row.x[0] / DP, 0.3f);
            });
            rests(row);
        }
    }

    @Test
    public void aSecondTapTakesOverFromWhereItIs() {
        for (int second = 0; second < 3; second++) {
            for (float gap = 0.05f; gap < 0.6f; gap += 0.05f) {
                ButtonMelt row = row();
                float[] last = new float[6];
                float at2 = gap;
                int button = second;
                boolean[] first = {true};
                play(row, 2.5f, at -> {
                    if (Math.abs(at) < DT / 2) row.press(ButtonMelt.PLAY);
                    if (Math.abs(at - 0.04f) < DT / 2) row.release();
                    if (Math.abs(at - at2) < DT / 2) row.press(button);
                    if (Math.abs(at - at2 - 0.08f) < DT / 2) row.release();
                    for (int i = 0; i < 3; i++) {
                        if (!first[0]) {
                            assertTrue("jump at " + at, Math.abs(row.x[i] - last[i]) < 0.5f * DP);
                            assertTrue("jump at " + at, Math.abs(row.sx[i] - last[3 + i]) < 0.01f);
                        }
                        last[i] = row.x[i];
                        last[3 + i] = row.sx[i];
                    }
                    first[0] = false;
                });
                rests(row);
            }
        }
    }

    /** Tapped again and again, at any pace, it goes no further than held once. */
    @Test
    public void quickTapsNeverAddUp() {
        for (int button = 0; button < 3; button++) {
            float[] once = tapping(button, 1, 1f, 0.5f);
            for (float every = 0.09f; every < 0.5f; every += 0.03f) {
                float[] many = tapping(button, 8, every, 0.06f);
                for (int k = 0; k < once.length; k++) {
                    assertTrue("button " + button + " every " + every + ", " + k + ": " + many[k] + " held " + once[k],
                            many[k] <= once[k] + 0.05f);
                }
            }
        }
    }

    /** The most each button reaches past its place, and gets wide and high, dp. */
    private static float[] tapping(int button, int taps, float every, float held) {
        ButtonMelt row = row();
        float[] most = new float[9];
        play(row, taps * every + 1.5f, at -> {
            for (int n = 0; n < taps; n++) tapped(row, button, at - n * every, held);
            for (int i = 0; i < 3; i++) {
                most[i] = Math.max(most[i], Math.abs(row.x[i]) / DP);
                most[3 + i] = Math.max(most[3 + i], row.sx[i] * row.size[i] / DP);
                most[6 + i] = Math.max(most[6 + i], row.sy[i] * row.size[i] / DP);
            }
        });
        rests(row);
        return most;
    }

    // endregion

    // region The docked player

    private static Times dock(DockMelt dock, float seconds, Moment moment) {
        Times out = new Times();
        Goo goo = new Goo();
        for (int n = 0; n < seconds * 240; n++) {
            float t = n * DT;
            moment.at(t);
            dock.step(DT);
            float ms = 1000 * (t + DT);
            float right = (382 - 72 * dock.room()) * DP;
            dock.shapes(goo, 8 * DP, 100 * DP, right, 164 * DP, 350 * DP, 56 * DP, 8 * DP, 382 * DP, 68 * DP, 48 * DP, 0f, DP);
            Loops loops = Loops.of(goo, 0f, CELL);
            assertTrue("past its place", dock.room() < 1f + 2f / 72 && dock.rise() < 1f + 2f / 64);
            if (dock.joined()) {
                assertTrue("holes or pieces at " + ms, loops.loops.size() <= 3);
                if (out.from < 0) out.from = ms;
                out.until = ms;
            }
            float target = dock.isOut() ? 1 : 0;
            if (Math.abs(dock.room() - target) * 72 > 0.5f || Math.abs(dock.rise() - target) * 64 > 0.5f) out.still = ms;
        }
        return out;
    }

    @Test
    public void theDockedPlayerPullsOutOfTheBar() {
        DockMelt dock = new DockMelt();
        dock.go(true);
        Times t = dock(dock, 2f, at -> { });
        assertEquals("joined about 0.2 s each", 250, t.until, 40);
        assertTrue("calm soon: " + t.still, t.still < 400);
        assertFalse(dock.moving());
        Goo goo = new Goo();
        dock.shapes(goo, 24, 300, 930, 492, 1050, 168, 24, 1146, 204, 144, 0f, DP);
        assertEquals("the bar, the song bar and the cover, no necks", 3, goo.count);
        assertEquals(24, dock.song[0], 0.01f);
        assertEquals(1146, dock.song[2], 0.01f);
        assertEquals(204 - 72, dock.song[1], 0.01f);
        assertEquals(1f, dock.coverScale(), 0.001f);
        assertEquals(1f, dock.ringAlpha(), 0f);
        assertEquals(1f, dock.textAlpha(), 0f);
    }

    @Test
    public void theDockedPlayerMeltsBack() {
        DockMelt dock = new DockMelt();
        dock.snap(true);
        dock.go(false);
        Times t = dock(dock, 2f, at -> { });
        assertTrue("calm soon: " + t.still, t.still < 400);
        assertFalse(dock.moving());
        Goo goo = new Goo();
        dock.shapes(goo, 24, 300, 1146, 492, 1050, 168, 24, 1146, 204, 144, 0f, DP);
        assertEquals("only the bar", 1, goo.count);
    }

    @Test
    public void aSongThatStopsAtOnceTurnsBack() {
        for (float stop = 0.03f; stop < 0.5f; stop += 0.04f) {
            DockMelt dock = new DockMelt();
            float at2 = stop;
            float[] last = {0f, 0f};
            dock(dock, 2.5f, at -> {
                if (Math.abs(at) < DT / 2) dock.go(true);
                if (Math.abs(at - at2) < DT / 2) dock.go(false);
                assertTrue("jump at " + at, Math.abs(dock.room() - last[0]) < 0.08f);
                assertTrue("jump at " + at, Math.abs(dock.rise() - last[1]) < 0.08f);
                last[0] = dock.room();
                last[1] = dock.rise();
            });
            assertFalse(dock.moving());
            assertEquals(0f, dock.room(), 0f);
            assertEquals(0f, dock.rise(), 0f);
        }
    }

    @Test
    public void theSongBarFollowsThePlayersPage() {
        DockMelt dock = new DockMelt();
        dock.snap(true);
        float[] last = {1f};
        for (int n = 0; n < 480; n++) {
            float t = n * DT;
            // Opened in a blink, closed again a second later just as fast.
            dock.follow(t < 1f ? 0f : 1f, DT);
            assertEquals("the cover isn't part of it", 1f, dock.room(), 0f);
            assertTrue("jump at " + t, Math.abs(dock.rise() - last[0]) < 0.08f);
            last[0] = dock.rise();
            if (n == 235) assertEquals(0f, dock.rise(), 0f);
        }
        assertEquals(1f, dock.rise(), 0f);
        assertEquals(1f, dock.textAlpha(), 0f);
    }

    // endregion

    // region The song bar

    private static float[] song(SongMelt song, float seconds, Moment moment) {
        float[] most = new float[4];
        Goo goo = new Goo();
        for (int n = 0; n < seconds * 240; n++) {
            moment.at(n * DT);
            song.step(DT);
            song.shapes(goo, 8 * DP, 382 * DP, 100 * DP, 48 * DP, 0f);
            Loops loops = Loops.of(goo, 0f, CELL);
            assertEquals("one piece", 1, loops.loops.size());
            goo.measure();
            most[0] = Math.max(most[0], 8 - goo.left / DP);
            most[1] = Math.max(most[1], goo.right / DP - 382);
            most[2] = Math.max(most[2], (goo.bottom - goo.top) / DP);
            most[3] = Math.max(most[3], 48 - song.height(48 * DP) / DP);
        }
        return most;
    }

    @Test
    public void theSongBarGivesWithASwipe() {
        SongMelt song = new SongMelt(DP);
        float[] most = song(song, 2f, at -> {
            if (at < 0.26f) song.swipe(-60 * DP * at / 0.26f);
            else if (Math.abs(at - 0.26f) < DT) song.letGo();
        });
        assertTrue("reaches out " + most[0], most[0] > 1f && most[0] < 3.5f);
        assertTrue("never past its other end: " + most[1], most[1] < 2f);
        assertTrue("thinner " + most[3], most[3] < 4f);
        assertTrue(song.resting());
        assertEquals(48 * DP, song.height(48 * DP), 0f);
    }

    @Test
    public void theGlassSwellsUnderAPressedButton() {
        SongMelt song = new SongMelt(DP);
        float[] once = song(song, 1f, at -> {
            if (at == 0f) song.press(111 * DP);
            if (Math.abs(at - 0.12f) < DT / 2) song.release();
        });
        assertTrue("swells " + once[2], once[2] > 51f && once[2] < 58f);
        assertTrue(song.resting());
        float[] many = song(song, 3f, at -> {
            for (int n = 0; n < 8; n++) {
                if (Math.abs(at - n * 0.15f) < DT / 2) song.press(111 * DP);
                if (Math.abs(at - n * 0.15f - 0.06f) < DT / 2) song.release();
            }
        });
        assertTrue("adds up: " + many[2], many[2] < once[2] + 0.7f);
        assertTrue(song.resting());
    }

    // endregion

    /** A squarer look keeps its corners while the glass moves: no jump to round ends and back. */
    @Test
    public void theSongBarKeepsItsCorners() {
        SongMelt song = new SongMelt(DP);
        Goo goo = new Goo();
        song.shapes(goo, 0f, 900f, 100f, 144f, 0.7f);
        // Its corner's radius is 0.3 of half its height: this point is outside a round end only.
        assertTrue(goo.distance(8f, 36f) < 0f);
        song.shapes(goo, 0f, 900f, 100f, 144f, 0f);
        assertTrue(goo.distance(8f, 36f) > 0f);
    }
}
