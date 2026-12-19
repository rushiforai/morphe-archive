/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;
import app.hushgram.extension.shared.settings.BaseSettings;
import app.hushgram.extension.shared.settings.PauseForTests;


/**
 * Swipe through liked reels (#1143): a reel tapped in Your activity > Likes opens on its own, and the
 * viewer goes on through the reels Instagram answers after it in your likes, in that order.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 37})
public class LikedReelsTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    private static final String R1 = "3612000000000000001_25025320";
    private static final String R2 = "3612000000000000002_401115";
    private static final String R3 = "3612000000000000003_25025320";
    private static final String R4 = "3612000000000000004_9876543210";
    private static final String R5 = "3612000000000000005_401115";

    /** A viewer's builder: the reel it opens on and, built again, the reels it pages through. */
    private static final class Builder {
        final String reel;
        final List<String> reels;

        Builder(String reel, List<String> reels) {
            this.reel = reel;
            this.reels = reels;
        }
    }

    /** What was asked for, in order: null for the first page. */
    private final List<String> asked = Collections.synchronizedList(new ArrayList<>());

    @Before
    public void enable() {
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        Settings.SWIPE_LIKED_REELS.save(true);
        HookStatus.clear();
        readWith((builder, ids) -> new Builder(((Builder) builder).reel, new ArrayList<>(ids)));
        likes(new String[] {R1, R2, R3});
    }

    @After
    public void restore() throws Exception {
        LikedPages.stop();
        Utils.awaitBackgroundTasksForTests();
        LikedReels.readWithBridges();
        Settings.SWIPE_LIKED_REELS.resetToDefault();
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        HookStatus.clear();
    }

    private static void readWith(BiFunction<Object, List<String>, Object> viewers) {
        LikedReels.readWith(builder -> ((Builder) builder).reel, viewers);
    }

    /** Has Instagram answer your likes with the reels of [pages], each asked for by its number. */
    private void likes(String[]... pages) {
        LikedReels.likesWith((builder, after) -> {
            asked.add(after);
            int at = after == null ? 0 : Integer.parseInt(after);
            return new LikedPages.Page(Arrays.asList(pages[at]), at + 1 < pages.length ? String.valueOf(at + 1) : null);
        });
    }

    private static Object open(String tapped) {
        return LikedReels.opened(new Builder(tapped, null), null, null);
    }

    /** Every reel the viewer opened on [tapped] is handed until Instagram's end stands. */
    private static List<String> swiped(String tapped) throws Exception {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Utils.awaitBackgroundTasksForTests();
            String next = LikedReels.more(Collections.singletonList(tapped));
            if (next == null) return ids;
            if (next.isEmpty()) continue;
            JSONArray array = new JSONArray(next);
            for (int at = 0; at < array.length(); at++) ids.add(array.getString(at));
        }
        throw new AssertionError("no end after " + ids);
    }

    private static String[] reels(int from, int count) {
        String[] ids = new String[count];
        for (int i = 0; i < count; i++) ids[i] = (3612000000000001000L + from + i) + "_25025320";
        return ids;
    }

    /** How often [what] was counted for the liked reels family in the diagnostic report, 0 when never. */
    private static long counted(String what) {
        for (String line : HookStatus.report()) {
            int at = line.indexOf(what + " ");
            if (!line.startsWith(FamilyNames.LIKED_REELS_SWIPE) || at < 0) continue;
            int from = at + what.length() + 1;
            int to = from;
            while (to < line.length() && Character.isDigit(line.charAt(to))) to++;
            return Long.parseLong(line.substring(from, to));
        }
        return 0;
    }

    @Test
    public void theViewerOpensOnTheTappedReelAndGoesOnInTheLikesOrder() throws Exception {
        likes(new String[] {R4, R1}, new String[] {R3, R2}, new String[] {R5});
        Object opened = open(R1);
        assertTrue("built again: " + opened, opened instanceof Builder);
        assertEquals(R1, ((Builder) opened).reel);
        assertEquals(Collections.singletonList(R1), ((Builder) opened).reels);
        assertEquals(Arrays.asList(R3, R2, R5), swiped(R1));
        assertEquals("each page asked for once", Arrays.asList(null, "1", "2"), asked);
        assertEquals(1, counted(LikedReels.OPENED));
        assertEquals(0, counted(LikedReels.FELL_BACK));
    }

    /** Pages of photos alone, and the pages before a reel far down Likes, are gone past. */
    @Test
    public void aReelFarDownLikesIsFound() throws Exception {
        likes(reels(0, 20), new String[0], reels(20, 20), new String[] {R1, R2}, new String[0], new String[] {R3});
        open(R1);
        assertEquals(Arrays.asList(R2, R3), swiped(R1));
    }

    /** A second reel opened from Likes starts from the likes read for the first, asking for none before it. */
    @Test
    public void theLikesReadBeforeAreKeptForTheNextReel() throws Exception {
        likes(new String[] {R4, R1}, new String[] {R3, R2}, new String[] {R5});
        open(R1);
        assertEquals(Arrays.asList(R3, R2, R5), swiped(R1));
        asked.clear();
        open(R3);
        assertEquals(Arrays.asList(R2, R5), swiped(R3));
        assertEquals("nothing asked again", Collections.emptyList(), asked);
    }

    /** The next reel far down goes on from the page after the last one read, not from your newest like. */
    @Test
    public void aReelFurtherDownGoesOnFromTheLastPageRead() throws Exception {
        likes(new String[] {R1}, reels(0, 20), reels(20, 20), reels(40, 20));
        open(R1);
        Utils.awaitBackgroundTasksForTests();
        assertEquals(Arrays.asList(null, "1"), asked);
        asked.clear();
        String tapped = reels(0, 20)[5];
        open(tapped);
        assertEquals(Arrays.asList(reels(6, 54)), swiped(tapped));
        assertEquals("from the page after the last one read", Arrays.asList("2", "3"), asked);
    }

    /** A reel not among the likes read, such as one liked since, is searched for from your newest like. */
    @Test
    public void aReelNotReadBeforeIsSearchedForFromTheNewest() throws Exception {
        String[][][] feed = {{{R1, R2}, {R3}}};
        LikedReels.likesWith((builder, after) -> {
            asked.add(after);
            String[][] pages = feed[0];
            int at = after == null ? 0 : Integer.parseInt(after);
            return new LikedPages.Page(Arrays.asList(pages[at]), at + 1 < pages.length ? String.valueOf(at + 1) : null);
        });
        open(R2);
        assertEquals(Arrays.asList(R3), swiped(R2));
        feed[0] = new String[][] {{R5, R1}, {R2, R3}};
        asked.clear();
        open(R5);
        assertEquals(Arrays.asList(R1, R2, R3), swiped(R5));
        assertEquals(Arrays.asList(null, "1"), asked);
    }

    /** A viewer opened with the grid's reels goes on with the likes after the last of them, each once. */
    @Test
    public void theGridsReelsGoOnWithTheLikesAfterThem() throws Exception {
        LikedPages.forget();
        List<String> opened = Arrays.asList(R1, R2);
        LikedPages.start(opened, after -> {
            asked.add(after);
            return after == null ? new LikedPages.Page(Arrays.asList(R4, R1, R2), "1")
                    : new LikedPages.Page(Arrays.asList(R3, R5), null);
        });
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Utils.awaitBackgroundTasksForTests();
            List<String> next = LikedPages.next(opened);
            if (next == null) break;
            ids.addAll(next);
        }
        assertEquals(Arrays.asList(R3, R5), ids);
        assertNull("another viewer's", LikedPages.next(Collections.singletonList(R1)));
    }

    /** A reel below the likes read before is searched for from the page after them, not from your newest like. */
    @Test
    public void aReelBelowTheLikesReadGoesOnFromThem() throws Exception {
        likes(new String[] {R1}, reels(0, 20), reels(20, 20), new String[] {R5, R2});
        open(R1);
        Utils.awaitBackgroundTasksForTests();
        assertEquals(Arrays.asList(null, "1"), asked);
        asked.clear();
        open(R2);
        assertEquals(Collections.emptyList(), swiped(R2));
        assertEquals("from the page after the ones read", Arrays.asList("2", "3"), asked);
    }

    /** A reel liked since the likes were read isn't below them, so the search starts over from your newest like. */
    @Test
    public void aReelLikedSinceStartsOver() throws Exception {
        String[][][] feed = {{{R1}, reels(0, 20), {R2}}};
        LikedReels.likesWith((builder, after) -> {
            asked.add(after);
            String[][] pages = feed[0];
            int at = after == null ? 0 : Integer.parseInt(after);
            return new LikedPages.Page(Arrays.asList(pages[at]), at + 1 < pages.length ? String.valueOf(at + 1) : null);
        });
        open(R1);
        Utils.awaitBackgroundTasksForTests();
        feed[0] = new String[][] {{R5, R1}, reels(0, 20), {R2}};
        asked.clear();
        open(R5);
        List<String> expected = new ArrayList<>();
        expected.add(R1);
        expected.addAll(Arrays.asList(reels(0, 20)));
        expected.add(R2);
        assertEquals(expected, swiped(R5));
        assertEquals(Arrays.asList("2", null, "1", "2"), asked);
    }

    /**
     * With Likes sorted oldest first the grid's reels run the other way from the request's, newest first,
     * so after them come the likes newer than them, oldest first, as the screen goes on.
     */
    @Test
    public void likesSortedOldestFirstGoOnWithTheNewerOnesOldestFirst() throws Exception {
        LikedPages.forget();
        List<String> opened = Arrays.asList(R3, R2);
        LikedPages.start(opened, after -> {
            asked.add(after);
            return after == null ? new LikedPages.Page(Arrays.asList(R5, R4), "1")
                    : new LikedPages.Page(Arrays.asList(R1, R2, R3), null);
        });
        assertEquals(Arrays.asList(R1, R4, R5), handed(opened));
        assertEquals("no page past the grid's", Arrays.asList(null, "1"), asked);

        asked.clear();
        List<String> again = Arrays.asList(R2, R1);
        LikedPages.start(again, after -> {
            asked.add(after);
            return null;
        });
        assertEquals("from the likes read before", Arrays.asList(R4, R5), handed(again));
        assertEquals(Collections.emptyList(), asked);
    }

    /** Every reel handed to the viewer that opened with [opened], until its end. */
    private static List<String> handed(List<String> opened) throws Exception {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Utils.awaitBackgroundTasksForTests();
            List<String> next = LikedPages.next(opened);
            if (next == null) return ids;
            ids.addAll(next);
        }
        throw new AssertionError("no end after " + ids);
    }

    /** With no grid to read, the viewer opens on the tapped reel alone. */
    @Test
    public void noGridOpensOnTheTappedReelAlone() {
        assertEquals(Collections.singletonList(R1), LikedReels.gridReels(R1, null, null));
        assertEquals(0, counted(LikedReels.FROM_GRID));
    }

    /** The tap may name the reel by its number alone, where Instagram's answer has its owner after it. */
    @Test
    public void theTappedReelIsFoundByItsNumber() throws Exception {
        open("3612000000000000002");
        assertEquals(Arrays.asList(R3), swiped("3612000000000000002"));
    }

    @Test
    public void moreIsAskedForOnlyAsTheViewerGoesOn() throws Exception {
        likes(new String[] {R1}, reels(0, 20), reels(20, 20), reels(40, 20));
        open(R1);
        Utils.awaitBackgroundTasksForTests();
        assertEquals("enough ready", Arrays.asList(null, "1"), asked);
        List<String> all = new ArrayList<>(Arrays.asList(reels(0, 60)));
        assertEquals(all, swiped(R1));
    }

    /** A reel liked while the pages load moves the ones after it down, and each still comes once. */
    @Test
    public void aReelAnsweredTwiceComesOnce() throws Exception {
        likes(new String[] {R1, R2}, new String[] {R2, R1, R3});
        open(R1);
        assertEquals(Arrays.asList(R2, R3), swiped(R1));
    }

    @Test
    public void aReelNotAmongTheLikesEndsTheSwipes() throws Exception {
        open(R5);
        assertEquals(Collections.emptyList(), swiped(R5));
    }

    /** A request that fails is made again, and one that keeps failing ends the swipes rather than waiting on. */
    @Test
    public void aFailedRequestIsTriedAgainThenGivenUp() throws Exception {
        int[] fails = {1};
        LikedReels.likesWith((builder, after) -> {
            if (fails[0]-- > 0) throw new IllegalStateException("offline");
            return new LikedPages.Page(Arrays.asList(R1, R2), null);
        });
        open(R1);
        assertEquals(Arrays.asList(R2), swiped(R1));

        fails[0] = 0;
        LikedReels.likesWith((builder, after) -> {
            fails[0]++;
            return null;
        });
        open(R1);
        assertEquals(Collections.emptyList(), swiped(R1));
        assertEquals(LikedPages.TRIES, fails[0]);
    }

    /** Instagram answers a list of reels in an order of its own, so each page is put back in the likes'. */
    @Test
    public void eachPageIsPutBackInOrder() throws Exception {
        List<Object> mixed = Arrays.asList(R3, R2);
        assertSame("no liked reel opened", mixed, LikedReels.page(mixed, LikedReels.MODULE, id -> (String) id));
        open(R1);
        assertEquals(Arrays.asList(R2, R3), swiped(R1));
        assertEquals(Arrays.asList(R2, R3), LikedReels.page(mixed, LikedReels.MODULE, id -> (String) id));
        assertEquals("one not asked for goes last", Arrays.asList(R2, R3, R5),
                LikedReels.page(Arrays.asList(R5, R3, R2), LikedReels.MODULE, id -> (String) id));
        assertSame("the Reels tab's", mixed, LikedReels.page(mixed, "clips_viewer_clips_tab", id -> (String) id));
        List<Object> inOrder = Arrays.asList(R2, R3);
        assertSame("nothing to move", inOrder, LikedReels.page(inOrder, LikedReels.MODULE, id -> (String) id));
    }

    /** A tagged ad's reels page through the same list viewer, and stay Instagram's. */
    @Test
    public void anotherListViewerKeepsInstagramsEnd() throws Exception {
        assertNull("no liked reel opened", LikedReels.more(Arrays.asList(R3, R4)));
        open(R1);
        Utils.awaitBackgroundTasksForTests();
        assertNull(LikedReels.more(Arrays.asList(R1, R4)));
        assertNull(LikedReels.more(null));
    }

    @Test
    public void theSwitchGoingOffEndsTheSwipes() throws Exception {
        open(R1);
        Settings.SWIPE_LIKED_REELS.save(false);
        Utils.awaitBackgroundTasksForTests();
        assertNull(LikedReels.more(Collections.singletonList(R1)));
    }

    /** A reel opened from another Your activity screen, such as Comments, opens as before and isn't counted. */
    @Test
    public void aReelFromAnotherYourActivityScreenOpensAsBefore() {
        LikedReels.screensWith(builder -> 1);
        assertLeft(0);
    }

    @Test
    public void theSwitchStartsOff() {
        Settings.SWIPE_LIKED_REELS.resetToDefault();
        assertLeft(0);
    }

    @Test
    public void pausedLeavesInstagramsViewer() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(app.hushgram.extension.shared.settings.HushgramPause.Reason.SWITCH);
        assertLeft(0);
    }

    @Test
    public void aListViewerThatCantBeMadeKeepsInstagramsViewer() {
        readWith((builder, ids) -> null);
        assertLeft(1);
    }

    @Test
    public void aFailureKeepsInstagramsViewerAndIsReported() {
        readWith((builder, ids) -> {
            throw new IllegalStateException("no builder");
        });
        assertLeft(1);
        boolean reported = false;
        for (String line : HookStatus.report()) reported |= line.contains("liked reels viewer") && line.contains("threw");
        assertTrue("reported: " + HookStatus.report(), reported);
    }

    /** The bridges the patch hasn't written answer nothing, so an unpatched build changes no viewer. */
    @Test
    public void theUnwrittenBridgesLeaveTheViewerAlone() {
        LikedReels.readWithBridges();
        assertLeft(1);
    }

    @Test
    public void noBuilderIsLeftAlone() {
        assertNull(LikedReels.opened(null, null, null));
    }

    /** Instagram's own builder comes back, nothing is asked for, and it fell back [times] times. */
    private void assertLeft(int times) {
        Builder builder = new Builder(R2, null);
        assertSame(builder, LikedReels.opened(builder, null, null));
        assertEquals(times, counted(LikedReels.FELL_BACK));
        assertEquals(0, counted(LikedReels.OPENED));
        assertEquals(Collections.emptyList(), asked);
    }
}
