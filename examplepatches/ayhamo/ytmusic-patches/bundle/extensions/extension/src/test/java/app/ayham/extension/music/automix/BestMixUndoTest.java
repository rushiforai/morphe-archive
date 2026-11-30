package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** best-mix.md rules 1 and 7 on a queue of plain entries: the moves, the undo, Restore (QueueOrder's pure part). */
public class BestMixUndoTest {

    /** A queue entry: YT keeps its own objects, compared by identity. */
    private static final class Entry {
        final String id;

        Entry(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    private static List<Entry> entries(String... ids) {
        List<Entry> out = new ArrayList<>();
        for (String id : ids) out.add(new Entry(id));
        return out;
    }

    private static List<String> ids(List<?> es) {
        List<String> out = new ArrayList<>();
        for (Object e : es) out.add(((Entry) e).id);
        return out;
    }

    /** The moves played on [queue] as YT's patch_jamMove does them. */
    private static void apply(List<Object> queue, List<?> want, BestMix.Undo[] undo) throws Exception {
        BestMix.Undo kept = undo[0];
        List<Object> now = new ArrayList<>(queue);
        BestMix.play(BestMix.moves(now, new ArrayList<Object>(want)), () -> undo[0] = BestMix.undoFor(kept, now, "cur", ids(now), now, null, null),
                (from, to) -> queue.add(to, queue.remove(from)));
    }

    @Test
    public void undoIsSavedBeforeTheFirstMove() {
        List<Object> queue = new ArrayList<>(entries("a", "b", "c", "d"));
        List<Object> want = Arrays.asList(queue.get(3), queue.get(2), queue.get(1), queue.get(0));
        BestMix.Undo[] undo = {null};
        int[] made = {0};
        try {
            BestMix.play(BestMix.moves(queue, want), () -> undo[0] = new BestMix.Undo("cur", ids(queue), new ArrayList<>(queue), null, null), (from, to) -> {
                if (made[0] == 1) throw new IllegalStateException("YT refused");
                queue.add(to, queue.remove(from));
                made[0]++;
            });
            fail("the second move fails");
        } catch (Exception e) {
            assertEquals("YT refused", e.getMessage());
        }
        // half sorted, and Restore can put it back
        assertEquals(Arrays.asList("d", "a", "b", "c"), ids(queue));
        BestMix.Restore r = BestMix.restore(undo[0], queue, queue);
        assertNull(r.refused);
        assertEquals(Arrays.asList("a", "b", "c", "d"), ids(r.want));
    }

    @Test
    public void nothingToMoveSavesNoUndo() throws Exception {
        List<Object> queue = new ArrayList<>(entries("a", "b"));
        boolean[] ran = {false};
        assertEquals(0, BestMix.play(BestMix.moves(queue, queue), () -> ran[0] = true, (f, t) -> fail()));
        assertTrue(!ran[0]);
    }

    @Test
    public void aSecondSortKeepsTheFirstUndo() throws Exception {
        List<Object> queue = new ArrayList<>(entries("a", "b", "c", "d"));
        BestMix.Undo[] undo = {null};
        apply(queue, Arrays.asList(queue.get(2), queue.get(0), queue.get(3), queue.get(1)), undo);
        BestMix.Undo first = undo[0];
        assertEquals(Arrays.asList("a", "b", "c", "d"), first.ids);
        // a song added since, then sorted again
        queue.add(new Entry("e"));
        apply(queue, Arrays.asList(queue.get(4), queue.get(1), queue.get(0), queue.get(3), queue.get(2)), undo);
        // the first undo kept, the song added since after its songs
        assertEquals(Arrays.asList("a", "b", "c", "d", "e"), undo[0].ids);
        // Restore: the old order, the song added since after it
        BestMix.Restore r = BestMix.restore(undo[0], queue, queue);
        assertNull(r.refused);
        assertEquals(Arrays.asList("a", "b", "c", "d", "e"), ids(r.want));
    }

    @Test
    public void aReplacedQueueStartsANewUndo() {
        List<Entry> old = entries("a", "b", "c");
        BestMix.Undo first = new BestMix.Undo("cur", ids(old), old, null, null);
        List<Entry> fresh = entries("a", "b", "c");   // the same songs, new entries: a new playlist
        BestMix.Undo next = BestMix.undoFor(first, fresh, "cur", ids(fresh), fresh, null, null);
        assertNotSame(first, next);
    }

    @Test
    public void restoreAfterAReplacedQueueIsRefused() {
        List<Entry> old = entries("a", "b", "c");
        BestMix.Undo u = new BestMix.Undo("cur", ids(old), old, null, null);
        List<Entry> fresh = entries("a", "b", "c");
        BestMix.Restore r = BestMix.restore(u, fresh, fresh.subList(1, 3));
        assertEquals("the queue was replaced", r.refused);
        assertTrue(r.spent);
        assertNull(r.want);
    }

    @Test
    public void restoreWhenItsSongsHavePlayed() {
        List<Entry> queue = entries("p", "a", "b", "x");
        BestMix.Undo u = new BestMix.Undo("p", Arrays.asList("a", "b"), queue.subList(1, 3), null, null);
        // "b" plays now: none of the moved songs is still to come
        BestMix.Restore r = BestMix.restore(u, queue, queue.subList(3, 4));
        assertTrue(r.refused, r.refused.startsWith("nothing to restore"));
        assertTrue(r.spent);
    }

    /** After going back a song, the song that played then leads the restored songs (audit 2026-11-28). */
    @Test
    public void theSongThatPlayedLeadsAfterGoingBack() {
        List<Entry> queue = entries("p", "c", "a", "b");
        BestMix.Undo u = new BestMix.Undo("c", Arrays.asList("a", "b"), queue.subList(2, 4), queue.get(1), Arrays.asList("p", "c"));
        // sorted to b, a; then back a song: p plays, c is upcoming again
        List<Entry> now = Arrays.asList(queue.get(0), queue.get(1), queue.get(3), queue.get(2));
        BestMix.Restore r = BestMix.restore(u, now, now.subList(1, 4));
        assertNull(r.refused);
        assertEquals(Arrays.asList("c", "a", "b"), ids(r.want));
        assertTrue(u.earlier.contains("p"));
    }

    /** Rule 1: fewer than half of its songs still in the queue, and it was replaced (audit 2026-11-28). */
    @Test
    public void fewerThanHalfLeftIsAReplacedQueue() {
        List<Entry> old = entries("a", "b", "c", "d");
        BestMix.Undo u = new BestMix.Undo("cur", ids(old), old, null, null);
        // a new playlist that kept one old entry (a song queued again by hand)
        List<Object> fresh = new ArrayList<>(entries("x", "y", "z"));
        fresh.add(old.get(0));
        BestMix.Restore r = BestMix.restore(u, fresh, fresh);
        assertEquals("the queue was replaced", r.refused);
        assertTrue(r.spent);
        assertNotSame(u, BestMix.undoFor(u, fresh, "cur", ids(fresh), fresh, null, null));
        // half of them still there: not replaced
        List<Object> half = new ArrayList<>(Arrays.asList(old.get(0), old.get(1), new Entry("x")));
        assertNull(BestMix.restore(u, half, half).refused);
        // kept, with the song it did not know after its own
        assertEquals(Arrays.asList("a", "b", "c", "d", "x"), BestMix.undoFor(u, half, "cur", ids(half), half, null, null).ids);
    }

    @Test
    public void nothingSavedNothingToRestore() {
        BestMix.Restore r = BestMix.restore(null, entries("a"), entries("a"));
        assertEquals("nothing to restore", r.refused);
    }

    /** Rule 1: after going back two songs, the songs before the restored ones stay first (audit of 15fd97f). */
    @Test
    public void twoStepsBackKeepsTheEarlierSongsFirst() {
        List<Entry> q = entries("Y", "Z", "A", "B", "C", "D", "E");
        // sorted at A: B C D E became E D C B
        BestMix.Undo u = new BestMix.Undo("A", Arrays.asList("B", "C", "D", "E"), q.subList(3, 7), q.get(2), Arrays.asList("Y", "Z", "A"));
        List<Entry> now = Arrays.asList(q.get(0), q.get(1), q.get(2), q.get(6), q.get(5), q.get(4), q.get(3));
        // back twice: Y plays, Z and A are upcoming again
        BestMix.Restore r = BestMix.restore(u, now, now.subList(1, 7));
        assertNull(r.refused);
        assertEquals(Arrays.asList("Z", "A", "B", "C", "D", "E"), ids(r.want));
        // a song queued to play next stays first as well
        List<Object> next = new ArrayList<>(now.subList(3, 7));
        next.add(0, new Entry("N"));
        List<Object> items = new ArrayList<>(now.subList(0, 3));
        items.addAll(next);
        assertEquals(Arrays.asList("N", "B", "C", "D", "E"), ids(BestMix.restore(u, items, next).want));
    }

    /** Rule 1: a second sort once the first one's songs have all played starts a new undo (audit of 15fd97f). */
    @Test
    public void aSecondSortAfterItsSongsPlayedStartsANewUndo() {
        List<Entry> q = entries("p", "a", "b", "x", "y", "z");
        BestMix.Undo first = new BestMix.Undo("p", Arrays.asList("a", "b"), q.subList(1, 3), q.get(0), Arrays.asList("p"));
        // x plays now: a and b have played, y and z are to come
        List<Entry> up = q.subList(4, 6);
        BestMix.Undo next = BestMix.undoFor(first, q, "x", ids(up), up, q.get(3), Arrays.asList("p", "a", "b", "x"));
        assertNotSame(first, next);
        assertEquals("x", next.current);
        assertEquals(Arrays.asList("y", "z"), next.ids);
        assertNull(BestMix.restore(next, q, up).refused);
    }

    /** Rule 1: the kept undo gains the songs it doesn't know, in their order before the sort (audit of 15fd97f). */
    @Test
    public void aKeptUndoAddsTheNewSongsInTheirOldOrder() throws Exception {
        List<Object> queue = new ArrayList<>(entries("a", "b", "c"));
        BestMix.Undo[] undo = {null};
        apply(queue, Arrays.asList(queue.get(2), queue.get(0), queue.get(1)), undo);   // c a b
        BestMix.Undo first = undo[0];
        // nothing new: the same undo
        assertSame(first, BestMix.undoFor(first, queue, "cur", ids(queue), queue, null, null));
        queue.add(0, new Entry("y"));   // played next
        queue.add(2, new Entry("x"));   // y c x a b
        apply(queue, Arrays.asList(queue.get(3), queue.get(2), queue.get(0), queue.get(4), queue.get(1)), undo);   // a x y b c
        assertEquals("cur", undo[0].current);
        assertEquals(Arrays.asList("a", "b", "c", "y", "x"), undo[0].ids);
        assertEquals(Arrays.asList("a", "b", "c", "y", "x"), ids(BestMix.restore(undo[0], queue, queue).want));
    }
}
