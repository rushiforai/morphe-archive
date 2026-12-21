package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class SearchMergeTest {
    private static SearchMerge.Row live(String id, long time, long score) {
        return new SearchMerge.Row(id, time, score, 0, true, id);
    }

    private static SearchMerge.Row archived(String id, long time, long score) {
        return new SearchMerge.Row(id, time, score, 0, false, id);
    }

    private static List<String> ids(List<SearchMerge.Row> rows) {
        List<String> out = new ArrayList<>();
        for (SearchMerge.Row row : rows) out.add(row.id);
        return out;
    }

    @Test public void countingDoesNotChangeOrderAndRestoringPreservesNativeOrder() {
        for (SearchMerge.Order order : SearchMerge.Order.values()) {
            SearchMerge merge = new SearchMerge(order);
            merge.addLive(Arrays.asList(live("a", 100, 2), live("b", 80, 3)), false);
            merge.addArchive(Arrays.asList(archived("c", 90, 6), archived("d", 70, 1)), 70, false);
            int ready = merge.ready();
            List<SearchMerge.Row> taken = merge.take(30);
            assertEquals(ready, taken.size());
            merge.restore(taken);
            assertEquals(ids(taken), ids(merge.take(30)));
        }
    }

    @Test public void newestFirstWaitsUntilBothSourcesReadPastARow() {
        SearchMerge merge = new SearchMerge(SearchMerge.Order.NEW);
        merge.addLive(Arrays.asList(live("a", 100, 1), live("c", 80, 1), live("e", 60, 1)), false);
        assertEquals(0, merge.ready());
        assertEquals(SearchMerge.Lane.ARCHIVE, merge.next());
        merge.addArchive(Arrays.asList(archived("b", 90, 1), archived("d", 70, 1)), 70, false);
        assertEquals(Arrays.asList("a", "b", "c", "d"), ids(merge.take(25)));
        assertEquals(SearchMerge.Lane.ARCHIVE, merge.next());
        merge.addArchive(Arrays.asList(archived("f", 65, 1), archived("h", 40, 1)), 40, false);
        assertEquals(Arrays.asList("f", "e"), ids(merge.take(25)));
        assertEquals(SearchMerge.Lane.LIVE, merge.next());
        merge.addLive(Arrays.asList(live("g", 50, 1)), true);
        merge.addArchive(new ArrayList<>(), 0, true);
        assertEquals(Arrays.asList("g", "h"), ids(merge.take(25)));
        assertEquals(false, merge.more());
    }

    @Test public void pageLimitKeepsTheRestInOrderForTheNextCursor() {
        SearchMerge merge = new SearchMerge(SearchMerge.Order.NEW);
        merge.addLive(Arrays.asList(live("a", 100, 1), live("b", 90, 1), live("c", 80, 1)), true);
        merge.addArchive(new ArrayList<>(), 0, true);
        SearchMerge copy = new SearchMerge(merge);
        assertEquals(Arrays.asList("a", "b"), ids(merge.take(2)));
        assertEquals(Arrays.asList("c"), ids(merge.take(2)));
        assertEquals(Arrays.asList("a", "b"), ids(copy.take(2)));
    }

    @Test public void redditsCopyReplacesAnUnshownArchiveCopy() {
        SearchMerge merge = new SearchMerge(SearchMerge.Order.NEW);
        merge.addArchive(Arrays.asList(archived("x", 75, 1)), 70, false);
        merge.addLive(Arrays.asList(live("x", 75, 9)), true);
        merge.addArchive(new ArrayList<>(), 0, true);
        List<SearchMerge.Row> rows = merge.take(25);
        assertEquals(1, rows.size());
        assertEquals(true, rows.get(0).live);
        merge.addArchive(Arrays.asList(archived("x", 75, 1)), 0, true);
        assertEquals(0, merge.ready());
    }

    @Test public void topRanksArchiveRowsAmongRedditsRows() {
        SearchMerge merge = new SearchMerge(SearchMerge.Order.TOP);
        merge.addLive(Arrays.asList(live("a", 10, 500), live("b", 20, 100)), false);
        merge.addArchive(Arrays.asList(archived("c", 30, 300), archived("d", 40, 50)), 30, false);
        assertEquals(Arrays.asList("a", "c", "b"), ids(merge.take(25)));
        merge.addLive(new ArrayList<>(), true);
        assertEquals(Arrays.asList("d"), ids(merge.take(25)));
    }

    @Test public void relevanceKeepsRedditsOrderThenArchiveNewestFirst() {
        SearchMerge merge = new SearchMerge(SearchMerge.Order.LIVE_FIRST);
        merge.addLive(Arrays.asList(live("a", 10, 1), live("b", 90, 1)), false);
        merge.addArchive(Arrays.asList(archived("c", 50, 1), archived("d", 80, 1)), 50, false);
        assertEquals(Arrays.asList("a", "b"), ids(merge.take(25)));
        assertEquals(SearchMerge.Lane.LIVE, merge.next());
        merge.addLive(new ArrayList<>(), true);
        assertEquals(Arrays.asList("d", "c"), ids(merge.take(25)));
        assertEquals(SearchMerge.Lane.ARCHIVE, merge.next());
    }

    @Test public void rowsThatCouldNotDrawReturnInPlace() {
        SearchMerge merge = new SearchMerge(SearchMerge.Order.NEW);
        merge.addLive(Arrays.asList(live("a", 100, 1)), true);
        merge.addArchive(Arrays.asList(archived("b", 90, 1), archived("c", 80, 1)), 0, true);
        List<SearchMerge.Row> taken = merge.take(25);
        merge.restore(taken.subList(1, taken.size()));
        assertEquals(Arrays.asList("b", "c"), ids(merge.take(25)));
    }

    @Test public void sortNamesMapToOrders() {
        assertEquals(SearchMerge.Order.NEW, SearchMerge.Order.of("new", false));
        assertEquals(SearchMerge.Order.TOP, SearchMerge.Order.of("top", true));
        assertEquals(SearchMerge.Order.COMMENTS, SearchMerge.Order.of("comments", false));
        assertEquals(SearchMerge.Order.LIVE_FIRST, SearchMerge.Order.of("comments", true));
        assertEquals(SearchMerge.Order.LIVE_FIRST, SearchMerge.Order.of("relevance", false));
        assertEquals(SearchMerge.Order.LIVE_FIRST, SearchMerge.Order.of("hot", false));
        assertEquals(1594905519L, SearchStreams.seconds("2020-07-16T13:18:39.000000+0000"));
        assertEquals(1594905519L, SearchStreams.seconds(ArchiveModel.iso(1594905519L)));
        assertEquals(60L, SearchStreams.seconds("1970-01-01T00:01:00Z"));
        assertEquals(0L, SearchStreams.seconds("nonsense"));
    }
}
