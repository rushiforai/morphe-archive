package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class FeedPacingTest {
    private static final String OP = ActivityRecovery.FEED;

    private static JSONObject vars(String after) throws Exception {
        return new JSONObject().put("subredditName", "pacing_test").put("after", after == null ? JSONObject.NULL : after);
    }

    private static JSONObject page(boolean rows, String next) throws Exception {
        JSONArray edges = new JSONArray().put(new JSONObject().put("node",
                new JSONObject().put("__typename", "ProfilesNoContentBannerUnit")));
        if (rows) edges.put(new JSONObject().put("node", new JSONObject().put("__typename", "CellGroup")));
        JSONObject info = new JSONObject().put("hasNextPage", next != null).put("endCursor", next == null ? JSONObject.NULL : next);
        return new JSONObject().put("subredditV3", new JSONObject().put("elements",
                new JSONObject().put("edges", edges).put("pageInfo", info)));
    }

    @Test public void readsOnUntilSomethingMatches() throws Exception {
        JSONObject data = page(false, "c1");
        AtomicInteger reads = new AtomicInteger();
        FeedPacing.fill(OP, vars("c0"), data, cursor -> page(reads.incrementAndGet() == 3, "c" + (reads.get() + 1)));
        assertEquals(3, reads.get());
        assertFalse(FeedPacing.emptyWithMore(OP, data));
        assertEquals("c4", FeedPacing.endCursor(OP, data));
        assertEquals("the banner stays and one row is added", 2,
                ActivityRows.connection(OP, data).getJSONArray("edges").length());
    }

    @Test public void aBoundedScanStopsAndTryAgainCarriesOn() throws Exception {
        JSONObject data = page(false, "c1");
        AtomicInteger reads = new AtomicInteger();
        try {
            FeedPacing.fill(OP, vars("c0"), data, cursor -> page(false, "c" + (reads.incrementAndGet() + 1)));
            fail("an empty scan should hand the next step to Reddit's Try again");
        } catch (IOException expected) {
            // Reddit shows its paging error with Try again.
        }
        assertEquals(FeedPacing.MORE_PAGES, reads.get());
        assertEquals("c" + (FeedPacing.MORE_PAGES + 1), FeedPacing.resume(OP, vars("c0")));
        assertNull("a resume point is used once", FeedPacing.resume(OP, vars("c0")));
    }

    @Test public void theEndOfTheFeedNeedsNoScan() throws Exception {
        JSONObject data = page(false, null);
        FeedPacing.fill(OP, vars("c0"), data, cursor -> { throw new AssertionError("no read past the end"); });
        assertFalse(FeedPacing.emptyWithMore(OP, data));
    }
}
