package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PersonalPaginationTest {
    private static final String PANE = PersonalSearch.SAVED;

    @Before
    public void setUp() {
        PersonalListPages.reset();
        SavedPages.reset();
    }

    @After
    public void tearDown() {
        PersonalListPages.reset();
        SavedPages.reset();
    }

    private static ListRecord row(int index) {
        String id = "t3_r" + index;
        return new ListRecord(id, id, "Title " + index, "author", "sub", "post", "", 1000L + index, false);
    }

    private static List<ListRecord> rows(int start, int count) {
        List<ListRecord> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(row(start + i));
        return out;
    }

    private static Set<String> idSet(int... indices) {
        Set<String> set = new HashSet<>();
        for (int i : indices) set.add("t3_r" + i);
        return set;
    }

    private static JSONObject pageInfo(boolean hasNext, String endCursor) throws JSONException {
        JSONObject info = new JSONObject().put("hasNextPage", hasNext);
        info.put("endCursor", endCursor == null ? JSONObject.NULL : endCursor);
        return new JSONObject().put("pageInfo", info).put("edges", new JSONArray());
    }

    private static final class FakeSource implements PersonalSearch.ScanSource {
        final List<ListRecord> db = new ArrayList<>();
        final List<List<ListRecord>> upstreamPages = new ArrayList<>();
        final Set<String> filteredIds = new HashSet<>();
        final List<Integer> loadLimits = new ArrayList<>();
        int upstreamIndex;
        int advanceCalls;
        int failOnAdvance = -1;
        IOException failure = new IOException("offline");
        IOException activeError;
        boolean returnMoreAfterLastPage;

        @Override
        public List<ListRecord> read(int offset, int limit) {
            List<ListRecord> out = new ArrayList<>();
            for (int i = offset; i < db.size() && out.size() < limit; i++) {
                out.add(db.get(i));
            }
            return out;
        }

        @Override
        public Map<String, JSONObject> load(List<ListRecord> batch, int limit) {
            loadLimits.add(limit);
            return new HashMap<>();
        }

        @Override
        public JSONObject render(ListRecord row, Map<String, JSONObject> live) throws JSONException {
            if (filteredIds.contains(row.id)) return null;
            return new JSONObject().put("id", row.id);
        }

        @Override
        public boolean advance() throws Exception {
            advanceCalls++;
            if (advanceCalls == failOnAdvance) throw failure;
            if (upstreamIndex < upstreamPages.size()) {
                db.addAll(upstreamPages.get(upstreamIndex++));
                return upstreamIndex < upstreamPages.size() || returnMoreAfterLastPage;
            }
            return returnMoreAfterLastPage;
        }

        @Override
        public void checkActive() throws IOException {
            if (activeError != null) throw activeError;
        }
    }

    // --- 1. Cursor parsing, formatting, and empty-state rules ---

    @Test
    public void cursorParseAndFormatHandleNormalAndZeroCardContinuations() throws IOException {
        PersonalSearch.Cursor initial = PersonalSearch.Cursor.parse(null, PANE);
        assertEquals(PANE, initial.pane);
        assertEquals(0, initial.offset);
        assertFalse(initial.emittedBefore);

        PersonalSearch.Cursor blank = PersonalSearch.Cursor.parse("", PANE);
        assertEquals(0, blank.offset);
        assertFalse(blank.emittedBefore);

        PersonalSearch.Cursor other = PersonalSearch.Cursor.parse("opaque_host_cursor", PANE);
        assertEquals(0, other.offset);
        assertFalse(other.emittedBefore);

        PersonalSearch.Cursor normal = PersonalSearch.Cursor.parse("tbx_list:tbx_saved:25", "tbx_history");
        assertEquals("tbx_saved", normal.pane);
        assertEquals(25, normal.offset);
        assertTrue(normal.emittedBefore);

        PersonalSearch.Cursor zeroOffsetNormal = PersonalSearch.Cursor.parse("tbx_list:tbx_saved:0", PANE);
        assertEquals(0, zeroOffsetNormal.offset);
        assertFalse(zeroOffsetNormal.emittedBefore);

        PersonalSearch.Cursor zeroChunk = PersonalSearch.Cursor.parse("tbx_list:tbx_saved:50:0", PANE);
        assertEquals("tbx_saved", zeroChunk.pane);
        assertEquals(50, zeroChunk.offset);
        assertFalse(zeroChunk.emittedBefore);

        PersonalSearch.Cursor zeroChunkAtStart = PersonalSearch.Cursor.parse("tbx_list:tbx_saved:0:0", PANE);
        assertEquals(0, zeroChunkAtStart.offset);
        assertFalse(zeroChunkAtStart.emittedBefore);

        assertEquals("tbx_list:tbx_saved:25", PersonalSearch.Cursor.format(PANE, 25, true));
        assertEquals("tbx_list:tbx_saved:25:0", PersonalSearch.Cursor.format(PANE, 25, false));
        assertEquals("tbx_list:tbx_saved:0:0", PersonalSearch.Cursor.format(PANE, 0, false));
    }

    @Test
    public void cursorParseRejectsMalformedValues() {
        String[] bad = {
                "tbx_list:",
                "tbx_list:tbx_saved",
                "tbx_list::25",
                "tbx_list:tbx_saved:-1",
                "tbx_list:tbx_saved:abc",
                "tbx_list:tbx_saved:25:1",
                "tbx_list:tbx_saved:25:0:extra"
        };
        for (String value : bad) {
            try {
                PersonalSearch.Cursor.parse(value, PANE);
                fail("Expected IOException for " + value);
            } catch (IOException expected) {
                // expected
            }
        }
    }

    @Test
    public void zeroCardContinuationCursorCountsAsPrivateCacheKey() throws JSONException {
        JSONObject key = new JSONObject().put("variables", new JSONObject().put("options",
                new JSONArray().put(new JSONObject().put("key", "after").put("value", "tbx_list:tbx_saved:50:0"))));
        assertTrue(PersonalSearch.isPrivateCacheKey(key.toString()));
    }

    @Test
    public void shouldEmitEmptyOnlyWhenNoChildrenNoMoreAndNothingEmittedBefore() {
        assertTrue(PersonalSearch.shouldEmitEmpty(0, false, false));
        assertFalse(PersonalSearch.shouldEmitEmpty(0, true, false));
        assertFalse(PersonalSearch.shouldEmitEmpty(0, false, true));
        assertFalse(PersonalSearch.shouldEmitEmpty(0, true, true));
        assertFalse(PersonalSearch.shouldEmitEmpty(1, false, false));
        assertFalse(PersonalSearch.shouldEmitEmpty(1, true, false));
    }

    // --- 2. Bounded scan chunks ---

    @Test
    public void reachingMaxLoadRoundsReturnsContinuationChunkInsteadOfThrowing() throws Exception {
        FakeSource source = new FakeSource();
        source.returnMoreAfterLastPage = true;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, false, 3, 5, 10, source);

        assertEquals(5, result.rounds);
        assertEquals(5, source.advanceCalls);
        assertEquals(0, result.children.length());
        assertEquals(0, result.scanOffset);
        assertFalse(result.hasPreviousPage);
        assertTrue(result.hasNextPage);
        assertFalse(result.emitEmpty);
        assertEquals("tbx_list:tbx_saved:0:0", result.endCursor);
    }

    @Test
    public void reachingMaxLoadRoundsWithPartialMatchesReturnsThemWithNextCursor() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 2));
        source.returnMoreAfterLastPage = true;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, false, 5, 3, 10, source);

        assertEquals(3, result.rounds);
        assertEquals(2, result.children.length());
        assertEquals(2, result.scanOffset);
        assertTrue(result.hasNextPage);
        assertFalse(result.emitEmpty);
        assertEquals("tbx_list:tbx_saved:2", result.endCursor);
    }

    @Test
    public void lastRoundRowsAreConsumedBeforeYielding() throws Exception {
        FakeSource source = new FakeSource();
        // Round 1 & 2 add nothing; round 3 (the maxLoadRounds boundary) adds 2 matching rows.
        source.upstreamPages.add(Collections.emptyList());
        source.upstreamPages.add(Collections.emptyList());
        source.upstreamPages.add(rows(10, 2));
        source.returnMoreAfterLastPage = true;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, false, 5, 3, 10, source);

        assertEquals(3, result.rounds);
        assertEquals(2, result.children.length());
        assertEquals(2, result.scanOffset);
        assertTrue(result.hasNextPage);
        assertEquals("tbx_list:tbx_saved:2", result.endCursor);
    }

    @Test
    public void zeroCardContinuationReachingEndEmitsEmpty() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 2));
        source.filteredIds.addAll(idSet(0, 1));
        PersonalSearch.Cursor cursor = PersonalSearch.Cursor.parse("tbx_list:tbx_saved:0:0", PANE);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, false, false, 3, 5, 10, source);

        assertEquals(0, result.children.length());
        assertFalse(result.hasNextPage);
        assertFalse(result.hasPreviousPage);
        assertTrue(result.emitEmpty);
        assertNull(result.endCursor);
    }

    @Test
    public void emittedBeforeContinuationReachingEndDoesNotEmitEmpty() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 4));
        source.filteredIds.add("t3_r3");
        PersonalSearch.Cursor cursor = PersonalSearch.Cursor.parse("tbx_list:tbx_saved:3", PANE);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, false, false, 3, 5, 10, source);

        assertEquals(0, result.children.length());
        assertEquals(4, result.scanOffset);
        assertTrue(result.hasPreviousPage);
        assertFalse(result.hasNextPage);
        assertFalse(result.emitEmpty);
        assertNull(result.endCursor);
    }

    @Test
    public void staleOrIneligibleCheckStillThrowsSearchInterrupted() throws Exception {
        FakeSource source = new FakeSource();
        source.returnMoreAfterLastPage = true;
        source.activeError = new IOException("Search interrupted");
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        try {
            PersonalSearch.scanPage(PANE, cursor, true, false, 3, 5, 10, source);
            fail("Expected Search interrupted");
        } catch (IOException expected) {
            assertEquals("Search interrupted", expected.getMessage());
        }
    }

    // --- 3. Post-filter card top-up ---

    @Test
    public void topUpFillsPageAcrossFilteredLocalBatchesAndStopsCleanly() throws Exception {
        FakeSource source = new FakeSource();
        // 6 local rows: r1 and r3 are filtered out -> exact 4 visible rows fill pageSize=4 with no next page.
        source.db.addAll(rows(0, 6));
        source.filteredIds.addAll(idSet(1, 3));
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, false, false, 4, 5, 10, source);

        assertEquals(4, result.children.length());
        assertEquals("t3_r0", result.children.getJSONObject(0).getString("id"));
        assertEquals("t3_r2", result.children.getJSONObject(1).getString("id"));
        assertEquals("t3_r4", result.children.getJSONObject(2).getString("id"));
        assertEquals("t3_r5", result.children.getJSONObject(3).getString("id"));
        assertEquals(6, result.scanOffset);
        assertFalse(result.hasNextPage);
        assertNull(result.endCursor);
        // Batch 1 needed 4 (consumed 4, not the +1 lookahead); batch 2 needed 2.
        assertEquals(2, source.loadLimits.size());
        assertEquals(Integer.valueOf(4), source.loadLimits.get(0));
        assertEquals(Integer.valueOf(2), source.loadLimits.get(1));
    }

    @Test
    public void topUpSetsHasNextPageWhenUnconsumedLocalRowRemains() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 6));
        source.filteredIds.add("t3_r1");
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, false, false, 4, 5, 10, source);

        assertEquals(4, result.children.length());
        assertEquals(5, result.scanOffset);
        assertTrue(result.hasNextPage);
        assertEquals("tbx_list:tbx_saved:5", result.endCursor);
    }

    @Test
    public void topUpAdvancesUpstreamWhenLocalRowsExhaustedAfterFiltering() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 3));
        source.filteredIds.addAll(idSet(0, 2));
        source.upstreamPages.add(rows(3, 4));
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, false, 4, 5, 10, source);

        assertEquals(4, result.children.length());
        assertEquals("t3_r1", result.children.getJSONObject(0).getString("id"));
        assertEquals("t3_r3", result.children.getJSONObject(1).getString("id"));
        assertEquals("t3_r4", result.children.getJSONObject(2).getString("id"));
        assertEquals("t3_r5", result.children.getJSONObject(3).getString("id"));
        assertEquals(6, result.scanOffset);
        assertEquals(1, result.rounds);
        assertTrue(result.hasNextPage);
        assertEquals("tbx_list:tbx_saved:6", result.endCursor);
    }

    @Test
    public void localSafetyCapStopsPathologicalAllFilteredDatabase() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 20));
        for (int i = 0; i < 20; i++) source.filteredIds.add("t3_r" + i);
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, false, false, 3, 5, 2, source);

        assertEquals(0, result.children.length());
        assertEquals(6, result.scanOffset);
        assertTrue(result.hasNextPage);
        assertFalse(result.emitEmpty);
        assertEquals("tbx_list:tbx_saved:6:0", result.endCursor);
    }

    // --- 4. Offline mid-scan handling ---

    @Test
    public void offlineMidScanReturnsCollectedCardsWithHasNextPage() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 2));
        source.failOnAdvance = 1;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, false, 4, 5, 10, source);

        assertEquals(2, result.children.length());
        assertEquals(2, result.scanOffset);
        assertTrue(result.offlineMore);
        assertTrue(result.hasNextPage);
        assertFalse(result.emitEmpty);
        assertEquals("tbx_list:tbx_saved:2", result.endCursor);
    }

    @Test
    public void offlineMidScanWithZeroVisibleCardsPropagatesIOException() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 2));
        source.filteredIds.addAll(idSet(0, 1));
        source.failOnAdvance = 1;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        try {
            PersonalSearch.scanPage(PANE, cursor, true, false, 4, 5, 10, source);
            fail("Expected offline IOException");
        } catch (IOException expected) {
            assertEquals("offline", expected.getMessage());
        }
    }

    @Test
    public void offlineOnFreshCheckReturnsCachedRowsWithRetryCursor() throws Exception {
        FakeSource source = new FakeSource();
        source.db.addAll(rows(0, 2));
        source.failOnAdvance = 1;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, true, 4, 5, 10, source);

        assertEquals(1, source.advanceCalls);
        assertEquals(2, result.children.length());
        assertTrue(result.offlineMore);
        assertTrue(result.hasNextPage);
        assertEquals("tbx_list:tbx_saved:2", result.endCursor);
    }

    @Test
    public void offlineOnFreshCheckWithNoVisibleMatchesThrowsInsteadOfEmptyState() throws Exception {
        FakeSource source = new FakeSource();
        source.failOnAdvance = 1;
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        try {
            PersonalSearch.scanPage(PANE, cursor, true, true, 4, 5, 10, source);
            fail("Expected offline IOException");
        } catch (IOException expected) {
            assertEquals("offline", expected.getMessage());
        }
    }

    @Test
    public void freshCheckReturningFalseWithNoRowsEmitsEmptyState() throws Exception {
        FakeSource source = new FakeSource();
        PersonalSearch.Cursor cursor = new PersonalSearch.Cursor(PANE, 0, false);

        PersonalSearch.PageResult result = PersonalSearch.scanPage(
                PANE, cursor, true, true, 4, 5, 10, source);

        assertEquals(1, source.advanceCalls);
        assertEquals(0, result.children.length());
        assertFalse(result.hasNextPage);
        assertFalse(result.offlineMore);
        assertTrue(result.emitEmpty);
        assertNull(result.endCursor);
    }

    // --- 5. Passive sequential cursor handoff ---

    @Test
    public void personalListPagesAcceptsOnlySequentialCursors() throws JSONException {
        PersonalListPages pages = PersonalListPages.current(PersonalLists.HIDDEN);
        assertTrue(pages.fresh());
        assertEquals("", pages.nextCursor());
        assertEquals(0, pages.observedCount());

        // Out-of-order page before initial page is ignored.
        assertFalse(pages.applyObservation("c1", pageInfo(true, "c2"), 25));
        assertTrue(pages.fresh());
        assertEquals("", pages.nextCursor());
        assertEquals(0, pages.observedCount());

        // Null connection is ignored.
        assertFalse(pages.applyObservation("", null, 10));
        assertEquals(0, pages.observedCount());

        // Initial page (null after normalized to "") advances to c1.
        assertTrue(pages.applyObservation(null, pageInfo(true, "c1"), 20));
        assertFalse(pages.fresh());
        assertEquals("c1", pages.nextCursor());
        assertEquals(20, pages.observedCount());

        // Stale refresh of page 1 and skipped page 3 are ignored.
        assertFalse(pages.applyObservation("", pageInfo(true, "c1_refresh"), 15));
        assertFalse(pages.applyObservation("c2", pageInfo(true, "c3"), 15));
        assertEquals("c1", pages.nextCursor());
        assertEquals(20, pages.observedCount());

        // Sequential page 2 with negative rowCount clamps to 0 and advances to c2.
        assertTrue(pages.applyObservation("c1", pageInfo(true, "c2"), -5));
        assertEquals("c2", pages.nextCursor());
        assertEquals(20, pages.observedCount());

        // Final page exhausts cursor.
        assertTrue(pages.applyObservation("c2", pageInfo(false, null), 7));
        assertNull(pages.nextCursor());
        assertEquals(27, pages.observedCount());

        // Further observations after exhaustion are ignored.
        assertFalse(pages.applyObservation("", pageInfo(true, "c9"), 10));
        assertFalse(pages.applyObservation("c2", pageInfo(true, "c9"), 10));
        assertNull(pages.nextCursor());
        assertEquals(27, pages.observedCount());
    }

    @Test
    public void savedPagesTracksPostsAndCommentsIndependently() throws JSONException {
        SavedPages pages = SavedPages.current();
        assertTrue(pages.fresh());

        // Posts advance from "" -> "p1". Comments are still fresh.
        assertTrue(pages.applyObservation(false, "", pageInfo(true, "p1"), 12));
        assertTrue(pages.fresh());
        assertEquals("p1", pages.nextCursor(false));
        assertEquals(12, pages.observedCount(false));
        assertEquals("", pages.nextCursor(true));
        assertEquals(0, pages.observedCount(true));

        // Posts cursor is rejected for comments slot.
        assertFalse(pages.applyObservation(true, "p1", pageInfo(true, "c_bad"), 5));
        assertEquals("", pages.nextCursor(true));
        assertEquals(0, pages.observedCount(true));

        // Comments advance from null -> "c1". Now neither slot is fresh.
        assertTrue(pages.applyObservation(true, null, pageInfo(true, "c1"), 8));
        assertFalse(pages.fresh());
        assertEquals("c1", pages.nextCursor(true));
        assertEquals(8, pages.observedCount(true));

        // Comments exhaust without affecting posts.
        assertTrue(pages.applyObservation(true, "c1", pageInfo(false, null), 3));
        assertNull(pages.nextCursor(true));
        assertEquals(11, pages.observedCount(true));
        assertEquals("p1", pages.nextCursor(false));
        assertEquals(12, pages.observedCount(false));
    }

    @Test
    public void observeNoOpsSafelyWhenOwnerMissingOrDisabled() throws JSONException {
        PersonalListPages feed = PersonalListPages.current(PersonalLists.UPVOTED);
        feed.observe(null, "", pageInfo(true, "c1"), 5);
        feed.observe("wrong-owner", "", pageInfo(true, "c1"), 5);
        assertEquals("", feed.nextCursor());
        assertEquals(0, feed.observedCount());

        SavedPages saved = SavedPages.current();
        saved.observe(null, false, "", pageInfo(true, "p1"), 5);
        saved.observe("wrong-owner", true, "", pageInfo(true, "c1"), 5);
        assertNotNull(saved.nextCursor(false));
        assertEquals("", saved.nextCursor(false));
        assertEquals("", saved.nextCursor(true));
        assertEquals(0, saved.observedCount(false));
        assertEquals(0, saved.observedCount(true));
    }
}
