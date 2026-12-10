package app.variablenine.archive.merge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * The merge is checked in two ways: a few situations written out by hand, and a
 * simulation of whole profiles with a Reddit that pages and an archive that returns only
 * so much at a time, where the outcome of scrolling to the very end is compared with
 * what the list should hold.
 */
public class MergerTest {

    /** A post or comment of the simulated person. */
    private static final class Thing implements Merger.Archived {
        final String id;
        final long created;
        /** Reddit lists it on the profile. */
        boolean listed;
        /** The archive has it. */
        boolean archived;
        /** Reddit lists it above everything else, whatever its age. */
        boolean pinned;

        Thing(String id, long created) {
            this.id = id;
            this.created = created;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public long created() {
            return created;
        }

        @Override
        public String toString() {
            return id + "@" + created;
        }
    }

    /** Reddit and the archive, as far as the merge can tell them apart from the real ones. */
    private static final class World {
        final List<Thing> things = new ArrayList<>();
        int pageSize = 5;
        int archiveLimit = 7;
        /** The archive answers "up to and including this second" when true, "before" otherwise. */
        boolean archiveInclusive = true;
        /** The archive breaks ties the other way round than Reddit does. */
        boolean archiveTiesReversed;
        /** An entry without a time, such as a banner, at this position of the first page. -1: none. */
        int bannerAt = -1;
        /** Reddit's page says which entries are pinned. Otherwise their place has to give them away. */
        boolean pinsAreMarked = true;

        Thing add(String id, long created, boolean listed, boolean archived) {
            Thing t = new Thing(id, created);
            t.listed = listed;
            t.archived = archived;
            things.add(t);
            return t;
        }

        /** Everything Reddit lists, in Reddit's order: pinned first, then newest first. */
        List<Thing> listing() {
            List<Thing> pinned = new ArrayList<>();
            List<Thing> rest = new ArrayList<>();
            for (Thing t : things) {
                if (!t.listed) continue;
                if (t.pinned) pinned.add(t);
                else rest.add(t);
            }
            Collections.sort(rest, (a, b) -> a.created != b.created
                    ? Long.compare(b.created, a.created) : b.id.compareTo(a.id));
            pinned.addAll(rest);
            return pinned;
        }

        /** What the archive returns for "newest first, not newer than this second". */
        List<Thing> archive(long notNewerThan) {
            List<Thing> all = new ArrayList<>();
            for (Thing t : things) {
                if (t.archived && t.created <= notNewerThan) all.add(t);
            }
            Collections.sort(all, (a, b) -> {
                if (a.created != b.created) return Long.compare(b.created, a.created);
                return archiveTiesReversed ? a.id.compareTo(b.id) : b.id.compareTo(a.id);
            });
            return new ArrayList<>(all.subList(0, Math.min(archiveLimit, all.size())));
        }
    }

    /** Everything that was shown after scrolling to the end, and how it got there. */
    private static final class Scroll {
        final List<String> ids = new ArrayList<>();
        final List<Boolean> fromArchive = new ArrayList<>();
        final List<Object> payloads = new ArrayList<>();
        int pages;
        int redditRequests;
        /** One line per page, printed when a check fails. */
        final StringBuilder trace = new StringBuilder();
    }

    private static final Object BANNER = "banner";

    /** Scrolls a profile to its end the way the interceptor does, page by page. */
    private static Scroll scroll(World world) {
        Scroll out = new Scroll();
        List<Thing> listing = world.listing();
        Cursor state = Cursor.start();
        while (state != null) {
            if (++out.pages > 10_000) fail("the list never ends");

            List<Merger.Live<Object>> live = new ArrayList<>();
            boolean hasNext = false;
            String next = null;
            if (!state.liveDone) {
                out.redditRequests++;
                int from = state.live == null ? 0 : Integer.parseInt(state.live);
                int to = Math.min(listing.size(), from + world.pageSize);
                for (int i = from; i < to; i++) {
                    Thing t = listing.get(i);
                    live.add(new Merger.Live<Object>(t.id, t.created, t.pinned && world.pinsAreMarked, t));
                }
                if (from == 0 && world.bannerAt >= 0) {
                    live.add(Math.min(world.bannerAt, live.size()), new Merger.Live<Object>(null, 0, BANNER));
                }
                hasNext = to < listing.size();
                next = hasNext ? String.valueOf(to) : null;
            }

            // The archive is asked for one second more than needed when it leaves the
            // named second out, exactly as the real client does, and the surplus is dropped.
            long bound = state.before;
            List<Thing> raw;
            if (bound == Cursor.NEWEST) raw = world.archive(Long.MAX_VALUE);
            else raw = world.archive(world.archiveInclusive ? bound + 1 : bound);
            boolean more = raw.size() >= world.archiveLimit;

            Merger.Result<Object, Thing> result = Merger.merge(state, live, hasNext, next, raw, more);
            assertNotNull("a listing sorted by time is always merged", result);
            if (out.pages <= 60) {
                out.trace.append("\n  page ").append(out.pages)
                        .append(" state[live=").append(state.live).append(" before=").append(state.before)
                        .append(" shown=").append(state.shown).append(state.again ? " again" : "")
                        .append(state.liveDone ? " liveDone" : "").append(" pinned=").append(state.pinned)
                        .append("] reddit=");
                for (Merger.Live<Object> e : live) out.trace.append(e.payload).append(e.pinned ? "*" : "").append(' ');
                out.trace.append(hasNext ? "(more)" : "(end)").append(" archive=").append(raw)
                        .append(more ? "(more)" : "(end)").append(" ->");
                for (Merger.Row<Object, Thing> row : result.rows) {
                    out.trace.append(' ').append(row.archived != null ? "+" + row.archived : row.live);
                }
            }
            int added = 0;
            for (Merger.Row<Object, Thing> row : result.rows) {
                assertTrue("a row is one or the other", (row.live == null) != (row.archived == null));
                if (row.archived != null) {
                    added++;
                    out.ids.add(row.archived.id);
                    out.fromArchive.add(true);
                    out.payloads.add(row.archived);
                } else {
                    out.ids.add(row.live == BANNER ? "banner" : ((Thing) row.live).id);
                    out.fromArchive.add(false);
                    out.payloads.add(row.live);
                }
            }
            assertEquals(added, result.added);

            // The state travels through the app as text and comes back as text.
            if (result.next == null) {
                state = null;
            } else {
                String text = result.next.encode();
                assertTrue(Cursor.isOurs(text));
                state = Cursor.decode(text);
                assertNotNull(state);
            }
        }
        return out;
    }

    /** Checks a finished scroll against what the list has to hold. */
    private static void check(World world, Scroll scroll, String what) {
        Map<String, Thing> byId = new HashMap<>();
        for (Thing t : world.things) byId.put(t.id, t);

        Set<String> seen = new HashSet<>();
        for (String id : scroll.ids) {
            assertTrue(what + ": shown twice: " + id + scroll.trace, seen.add(id));
        }
        for (Thing t : world.things) {
            if (t.listed || t.archived) {
                assertTrue(what + ": missing " + t + scroll.trace, seen.contains(t.id));
            } else {
                assertFalse(what + ": " + t + " is known to nobody", seen.contains(t.id));
            }
        }
        for (int i = 0; i < scroll.ids.size(); i++) {
            Thing t = byId.get(scroll.ids.get(i));
            if (t == null) continue;
            // What Reddit lists is shown as Reddit sent it; only the rest comes from the archive.
            assertEquals(what + ": source of " + t + scroll.trace, !t.listed, scroll.fromArchive.get(i));
        }
        long previous = Long.MAX_VALUE;
        for (String id : scroll.ids) {
            Thing t = byId.get(id);
            if (t == null || t.pinned) continue;
            assertTrue(what + ": out of order at " + t + scroll.trace, t.created <= previous);
            previous = t.created;
        }
    }

    private static List<Merger.Live<String>> live(Object... idAndTime) {
        List<Merger.Live<String>> out = new ArrayList<>();
        for (int i = 0; i < idAndTime.length; i += 2) {
            String id = (String) idAndTime[i];
            out.add(new Merger.Live<String>(id, ((Number) idAndTime[i + 1]).longValue(), id));
        }
        return out;
    }

    private static List<Thing> archived(Object... idAndTime) {
        List<Thing> out = new ArrayList<>();
        for (int i = 0; i < idAndTime.length; i += 2) {
            out.add(new Thing((String) idAndTime[i], ((Number) idAndTime[i + 1]).longValue()));
        }
        return out;
    }

    private static List<String> names(Merger.Result<String, Thing> result) {
        List<String> out = new ArrayList<>();
        for (Merger.Row<String, Thing> row : result.rows) {
            out.add(row.live != null ? row.live : "+" + row.archived.id);
        }
        return out;
    }

    @Test
    public void nothingArchivedLeavesThePageAsItIs() {
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(),
                live("c", 30, "b", 20, "a", 10), true, "next", new ArrayList<Thing>(), false);
        assertEquals(Arrays.asList("c", "b", "a"), names(r));
        assertEquals(0, r.added);
        assertEquals("next", r.next.live);
        assertEquals(10, r.next.before);
        assertEquals(Collections.singletonList("a"), r.next.shown);
        assertFalse(r.next.again);
        assertFalse(r.next.liveDone);
    }

    @Test
    public void lastPageWithNothingArchivedEndsTheList() {
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(),
                live("b", 20, "a", 10), false, null, new ArrayList<Thing>(), false);
        assertEquals(Arrays.asList("b", "a"), names(r));
        assertNull(r.next);
    }

    @Test
    public void archivedThingsAreSlottedInByTime() {
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(),
                live("e", 50, "c", 30, "a", 10), true, "next",
                archived("f", 60, "e", 50, "d", 40, "c", 30, "b", 20, "a", 10, "z", 5), false);
        // z is older than the page reaches: it belongs to a later page.
        assertEquals(Arrays.asList("+f", "e", "+d", "c", "+b", "a"), names(r));
        assertEquals(3, r.added);
        assertEquals(new HashSet<>(Arrays.asList("e", "c", "a")), r.known.keySet());
        assertEquals(10, r.next.before);
    }

    @Test
    public void aHiddenProfileIsFilledFromTheArchiveAlone() {
        // Reddit: nothing at all. The archive: more than one request returns.
        Merger.Result<String, Thing> first = Merger.merge(Cursor.start(),
                new ArrayList<Merger.Live<String>>(), false, null,
                archived("e", 50, "d", 40, "c", 30), true);
        // The oldest returned second may be incomplete, so it waits for the next page.
        assertEquals(Arrays.asList("+e", "+d"), names(first));
        assertTrue(first.next.liveDone);
        assertEquals(30, first.next.before);

        Merger.Result<String, Thing> second = Merger.merge(first.next,
                new ArrayList<Merger.Live<String>>(), false, null,
                archived("c", 30, "b", 20), false);
        assertEquals(Arrays.asList("+c", "+b"), names(second));
        assertNull("the archive had no more: the list ends", second.next);
    }

    @Test
    public void whenTheArchiveHasMoreThanItReturnedThePageEndsEarlyAndRedditIsAskedAgain() {
        // Reddit's page reaches down to 10, the archive's answer only to 40.
        Merger.Result<String, Thing> first = Merger.merge(Cursor.start(),
                live("f", 60, "b", 20, "a", 10), true, "next",
                archived("g", 70, "f", 60, "e", 50, "d", 40), true);
        assertEquals(Arrays.asList("+g", "f", "+e"), names(first));
        assertTrue("the same page of Reddit's is needed once more", first.next.again);
        assertNull("which was the first page", first.next.live);
        assertEquals(40, first.next.before);

        Merger.Result<String, Thing> second = Merger.merge(first.next,
                live("f", 60, "b", 20, "a", 10), true, "next",
                archived("d", 40, "c", 30, "b", 20, "a", 10), false);
        // f was shown and is left out now.
        assertEquals(Arrays.asList("+d", "+c", "b", "a"), names(second));
        assertFalse(second.next.again);
        assertEquals("next", second.next.live);
    }

    @Test
    public void thingsOfTheSameSecondAreNeitherLostNorDoubledAtAPageBoundary() {
        // Reddit's first page ends inside second 20; x was made in the same second and is hidden.
        Merger.Result<String, Thing> first = Merger.merge(Cursor.start(),
                live("c", 30, "b2", 20), true, "next",
                archived("c", 30, "b2", 20, "x", 20, "b1", 20, "a", 10), false);
        assertEquals(Arrays.asList("c", "b2"), names(first));
        assertEquals(20, first.next.before);
        assertEquals(Collections.singletonList("b2"), first.next.shown);

        Merger.Result<String, Thing> second = Merger.merge(first.next,
                live("b1", 20, "a", 10), false, null,
                archived("b2", 20, "x", 20, "b1", 20, "a", 10), false);
        assertEquals(Arrays.asList("b1", "+x", "a"), names(second));
        assertNull(second.next);
    }

    @Test
    public void aSecondWithMoreThanTheArchiveReturnsIsShownOnceAndLeftBehind() {
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(),
                new ArrayList<Merger.Live<String>>(), false, null,
                archived("c", 30, "b", 30, "a", 30), true);
        assertEquals(Arrays.asList("+c", "+b", "+a"), names(r));
        assertEquals("continues below that second instead of asking for it forever", 29, r.next.before);
    }

    @Test
    public void pinnedPostsStayOnTopAndAreNotAddedASecondTime() {
        // p is old but pinned. The archive knows it too.
        Merger.Result<String, Thing> first = Merger.merge(Cursor.start(),
                live("p", 5, "c", 30, "b", 20), true, "next",
                archived("c", 30, "x", 25, "b", 20), false);
        assertEquals(Arrays.asList("p", "c", "+x", "b"), names(first));
        assertEquals(Collections.singletonList("p"), first.next.pinned);

        Merger.Result<String, Thing> second = Merger.merge(first.next,
                live("a", 10), false, null,
                archived("b", 20, "a", 10, "p", 5, "o", 4), false);
        assertEquals(Arrays.asList("a", "+o"), names(second));
    }

    @Test
    public void entriesThatAreNotPostsKeepTheirPlace() {
        List<Merger.Live<String>> page = new ArrayList<>();
        page.add(new Merger.Live<String>(null, 0, "banner"));
        page.add(new Merger.Live<String>("b", 20, "b"));
        page.add(new Merger.Live<String>(null, 0, "footer"));
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(), page, false, null,
                archived("c", 30, "a", 10), false);
        assertEquals(Arrays.asList("banner", "+c", "b", "footer", "+a"), names(r));
    }

    @Test
    public void aPageWithOnlyABannerGetsTheArchiveBehindIt() {
        List<Merger.Live<String>> page = new ArrayList<>();
        page.add(new Merger.Live<String>(null, 0, "banner"));
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(), page, false, null,
                archived("b", 20, "a", 10), false);
        assertEquals(Arrays.asList("banner", "+b", "+a"), names(r));
        assertEquals(2, r.added);
        assertNull(r.next);
    }

    @Test
    public void aListingThatIsNotSortedByTimeIsNotMerged() {
        List<Merger.Live<String>> page = new ArrayList<>();
        for (int i = 0; i < 30; i++) page.add(new Merger.Live<String>("t" + i, (i * 7919) % 101, "t" + i));
        assertNull(Merger.merge(Cursor.start(), page, true, "next", archived("x", 50), false));
    }

    @Test
    public void aPageWhoseRowsDoNotSayWhenTheyWereMadeIsNotMerged() {
        // Posts or comments, by their ids, and none with a time that can be read: a page
        // built in a way that is not known here. Nothing can be put between such rows.
        List<Merger.Live<String>> page = new ArrayList<>();
        for (int i = 0; i < 11; i++) page.add(new Merger.Live<String>("t" + i, Merger.UNTIMED, "t" + i));
        assertNull(Merger.merge(Cursor.start(), page, false, null, archived("x", 50), false));
        // A few such rows are put up with: they stay where they are.
        page.remove(0);
        Merger.Result<String, Thing> r = Merger.merge(Cursor.start(), page, false, null, archived("x", 50), false);
        assertNotNull(r);
        assertEquals(11, r.rows.size());
        assertEquals("+x", names(r).get(10));
        // Without the archive there is nothing to put in between, so nothing to refuse.
        page.add(new Merger.Live<String>("t99", Merger.UNTIMED, "t99"));
        assertNotNull(Merger.withoutArchive(Cursor.start(), page, false, null));
    }

    @Test
    public void whatTheArchiveReturnsAboveTheBoundIsIgnored() {
        Cursor state = new Cursor("page2", 20, Collections.singletonList("b"), false, false, null);
        Merger.Result<String, Thing> r = Merger.merge(state,
                live("a", 10), false, null,
                // 21 is newer than where the previous page stopped: it was dealt with there.
                archived("n", 21, "b", 20, "x", 20, "a", 10), false);
        assertEquals(Arrays.asList("+x", "a"), names(r));
    }

    @Test
    public void wholeProfilesScrollToTheEndCompleteAndInOrder() {
        Random random = new Random(20261208L);
        for (int round = 0; round < 4000; round++) {
            World world = new World();
            world.pageSize = 1 + random.nextInt(6);
            world.archiveLimit = 4 + random.nextInt(8);
            world.archiveInclusive = random.nextBoolean();
            world.archiveTiesReversed = random.nextBoolean();

            int count = random.nextInt(40);
            // Few distinct seconds force ties. The one case that cannot be complete is a
            // moment that holds more than the archive returns at once: one answer has to
            // have room for the surplus second, for what was shown of the boundary second
            // and for the next second in full.
            int seconds = 1 + random.nextInt(60);
            int[] perSecond = new int[seconds + 1];
            int mostPerSecond = (world.archiveLimit - 1) / 3;
            double listedShare = random.nextDouble();
            double archivedShare = random.nextInt(4) == 0 ? 1.0 : random.nextDouble();
            for (int i = 0; i < count; i++) {
                int second = 1 + random.nextInt(seconds);
                if (perSecond[second] >= mostPerSecond) continue;
                perSecond[second]++;
                world.add("t" + i, second, random.nextDouble() < listedShare, random.nextDouble() < archivedShare);
            }
            if (random.nextInt(3) == 0) {
                int pins = 0;
                for (Thing t : world.things) {
                    if (t.listed && pins < 3 && random.nextInt(4) == 0) {
                        t.pinned = true;
                        pins++;
                    }
                }
                // Unmarked pins can only be told from their place when the newest thing that
                // is not pinned shares the first page with them, as it does on real pages.
                world.pinsAreMarked = world.pageSize <= pins || random.nextBoolean();
            }
            if (random.nextInt(4) == 0) world.bannerAt = random.nextInt(3);

            Scroll scroll = scroll(world);
            String what = "round " + round + " (page " + world.pageSize + ", archive " + world.archiveLimit + ")";
            if (world.bannerAt >= 0) {
                assertEquals(what + ": the banner is shown once", 1, Collections.frequency(scroll.ids, "banner"));
                scroll.fromArchive.remove(scroll.ids.indexOf("banner"));
                scroll.ids.remove("banner");
            }
            check(world, scroll, what);
        }
    }

    @Test
    public void aLongHiddenHistoryTakesOnePageOfTheArchivePerPage() {
        World world = new World();
        world.archiveLimit = 50;
        for (int i = 0; i < 1000; i++) world.add("t" + i, 1_000_000 + i * 60, false, true);
        Scroll scroll = scroll(world);
        check(world, scroll, "hidden profile");
        assertEquals(1000, scroll.ids.size());
        assertEquals("Reddit is asked once, then never again", 1, scroll.redditRequests);
        assertTrue("about as many pages as the archive needs: " + scroll.pages, scroll.pages <= 22);
    }

    @Test
    public void aMostlyHiddenHistoryDoesNotStallOnRedditsPages() {
        // 10 things listed among 600 hidden ones, Reddit pages of 25: one page of Reddit's
        // spans far more than the archive returns at once.
        World world = new World();
        world.pageSize = 25;
        world.archiveLimit = 50;
        for (int i = 0; i < 600; i++) world.add("t" + i, 1_000_000 + i * 60, i % 60 == 0, true);
        Scroll scroll = scroll(world);
        check(world, scroll, "mostly hidden profile");
        assertEquals(600, scroll.ids.size());
        assertTrue("pages: " + scroll.pages, scroll.pages <= 14);
    }
}
