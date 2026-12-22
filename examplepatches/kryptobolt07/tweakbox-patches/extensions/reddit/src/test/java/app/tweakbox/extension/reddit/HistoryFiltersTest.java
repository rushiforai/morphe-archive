package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class HistoryFiltersTest {
    private static final long NOW = Instant.now().getEpochSecond();

    private static HistoryFilters.LinkFacts facts(
            String community,
            String author,
            String domain,
            boolean self,
            Boolean nsfw,
            Boolean spoiler,
            long score,
            long comments,
            long createdUtc,
            boolean video,
            boolean gallery,
            boolean crosspost,
            String postHint
    ) {
        return new HistoryFilters.LinkFacts(
                community, author, domain, self, nsfw, spoiler, score, comments,
                createdUtc, video, gallery, crosspost, postHint
        );
    }

    @Test public void classifiesAllSixPostTypesWithExpectedPrecedence() {
        assertEquals(ActivityFilters.PostType.CROSSPOST,
                facts("pics", "a", "i.redd.it", false, false, false, 1, 0, NOW, true, true, true, "image").postType());
        assertEquals(ActivityFilters.PostType.GALLERY,
                facts("pics", "a", "reddit.com", false, false, false, 1, 0, NOW, true, true, false, "image").postType());
        assertEquals(ActivityFilters.PostType.VIDEO,
                facts("videos", "a", "v.redd.it", false, false, false, 1, 0, NOW, true, false, false, "").postType());
        assertEquals(ActivityFilters.PostType.VIDEO,
                facts("videos", "a", "youtube.com", false, false, false, 1, 0, NOW, false, false, false, "rich:video").postType());
        assertEquals(ActivityFilters.PostType.IMAGE,
                facts("pics", "a", "example.com", false, false, false, 1, 0, NOW, false, false, false, "image").postType());
        assertEquals(ActivityFilters.PostType.IMAGE,
                facts("pics", "a", "i.redd.it", false, false, false, 1, 0, NOW, false, false, false, "").postType());
        assertEquals(ActivityFilters.PostType.TEXT,
                facts("askreddit", "a", "self.askreddit", true, false, false, 1, 0, NOW, false, false, false, "self").postType());
        assertEquals(ActivityFilters.PostType.TEXT,
                facts("askreddit", "a", "self.askreddit", false, false, false, 1, 0, NOW, false, false, false, "").postType());
        assertEquals(ActivityFilters.PostType.LINK,
                facts("news", "a", "www.reuters.com", false, false, false, 1, 0, NOW, false, false, false, "link").postType());
    }

    @Test public void matchesAllAxesAndResetsCleanly() {
        ActivityFilters.State state = new ActivityFilters.State();
        HistoryFilters.LinkFacts photo = facts("Alpha", "alice", "i.redd.it", false, true, false, 500, 12, NOW, false, false, false, "image");
        HistoryFilters.LinkFacts selfPost = facts("Beta", "bob", "self.Beta", true, false, true, 5, 0, NOW - 40L * 86_400L, false, false, false, "self");
        HistoryFilters.LinkFacts linkPost = facts("Alpha", "carol", "www.YouTube.com", false, false, false, 150, 120, NOW * 1000L, false, false, false, "link");

        // Date (also verifies millisecond createdUtc normalization).
        state.date = ActivityFilters.DateRange.MONTH;
        assertTrue(HistoryFilters.matches(state, photo));
        assertFalse(HistoryFilters.matches(state, selfPost));
        assertTrue(HistoryFilters.matches(state, linkPost));
        state.date = ActivityFilters.DateRange.ANY;

        // Post type.
        state.postType = ActivityFilters.PostType.LINK;
        assertFalse(HistoryFilters.matches(state, photo));
        assertFalse(HistoryFilters.matches(state, selfPost));
        assertTrue(HistoryFilters.matches(state, linkPost));
        state.postType = ActivityFilters.PostType.ALL;

        // Multi-select subreddit.
        state.more.communities.add("alpha");
        assertTrue(HistoryFilters.matches(state, photo));
        assertFalse(HistoryFilters.matches(state, selfPost));
        state.more.communities.add("Beta");
        assertTrue(HistoryFilters.matches(state, selfPost));
        state.more.communities.clear();

        // Multi-select author.
        state.more.authors.add("bob");
        state.more.authors.add("carol");
        assertFalse(HistoryFilters.matches(state, photo));
        assertTrue(HistoryFilters.matches(state, selfPost));
        assertTrue(HistoryFilters.matches(state, linkPost));
        state.more.authors.clear();

        // NSFW (Hide / Only / Show).
        state.more.nsfw = FeedFilter.Nsfw.HIDE;
        assertFalse(HistoryFilters.matches(state, photo));
        assertTrue(HistoryFilters.matches(state, selfPost));
        state.more.nsfw = FeedFilter.Nsfw.ONLY;
        assertTrue(HistoryFilters.matches(state, photo));
        assertFalse(HistoryFilters.matches(state, linkPost));
        state.more.nsfw = FeedFilter.Nsfw.SHOW;

        // Spoilers.
        state.more.hideSpoilers = true;
        assertFalse(HistoryFilters.matches(state, selfPost));
        assertTrue(HistoryFilters.matches(state, linkPost));
        state.more.hideSpoilers = false;

        // Min upvotes & min comments.
        state.more.minScore = 100;
        assertTrue(HistoryFilters.matches(state, photo));
        assertFalse(HistoryFilters.matches(state, selfPost));
        assertTrue(HistoryFilters.matches(state, linkPost));
        state.more.minScore = 0;

        state.more.minComments = 100;
        assertFalse(HistoryFilters.matches(state, photo));
        assertTrue(HistoryFilters.matches(state, linkPost));
        state.more.minComments = 0;

        // Link site hides self posts even when isSelf was false on the wire.
        HistoryFilters.LinkFacts selfDomainOnly = facts("Beta", "bob", "self.Beta", false, false, false, 5, 0, NOW, false, false, false, "");
        state.more.sites.add("youtube.com");
        assertFalse(HistoryFilters.matches(state, photo));
        assertFalse(HistoryFilters.matches(state, selfPost));
        assertFalse(HistoryFilters.matches(state, selfDomainOnly));
        assertTrue(HistoryFilters.matches(state, linkPost));

        // Reset restores defaults.
        assertTrue(ActivityFilters.select(0x7f900004, state));
        assertTrue(state.isDefault());
        assertTrue(HistoryFilters.matches(state, selfPost));
    }

    @Test public void populatesPickerChoicesEvenWhenNoFilterIsActive() {
        ActivityFilters.State state = new ActivityFilters.State();
        HistoryFilters.LinkFacts selfPost = facts("r/AskReddit", "u/alice", "self.AskReddit", true, false, false, 1, 0, NOW, false, false, false, "");
        HistoryFilters.LinkFacts ext = facts("r/Technology", "u/bob", "www.ArsTechnica.com", false, false, false, 5, 2, NOW, false, false, false, "link");
        assertTrue(HistoryFilters.matches(state, selfPost));
        assertTrue(HistoryFilters.matches(state, ext));
        assertTrue(state.more.seenCommunities.contains("AskReddit"));
        assertTrue(state.more.seenCommunities.contains("Technology"));
        assertTrue(state.more.seenAuthors.contains("alice"));
        assertTrue(state.more.seenAuthors.contains("bob"));
        assertFalse(state.more.seenSites.contains("self.askreddit"));
        assertTrue(state.more.seenSites.contains("arstechnica.com"));
    }

    @Test public void historySortMetadataAndDispatchCoverAllFourNativeSorts() {
        assertEquals(4, ActivityFilters.HISTORY_SORTS.length);
        assertEquals("RECENT", ActivityFilters.HISTORY_SORTS[0].name);
        assertEquals("UPVOTED", ActivityFilters.HISTORY_SORTS[1].name);
        assertEquals("DOWNVOTED", ActivityFilters.HISTORY_SORTS[2].name);
        assertEquals("HIDDEN", ActivityFilters.HISTORY_SORTS[3].name);

        AtomicReference<String> selected = new AtomicReference<>();
        ActivityFilters.TabSheet history = new ActivityFilters.TabSheet(
                "l/owner/history_index",
                new ActivityFilters.Offer(true, false, false, true, false),
                () -> {},
                "UPVOTED",
                selected::set
        );
        assertEquals("UPVOTED", history.currentSort);
        assertTrue(ActivityFilters.dispatchTabSort(ActivityFilters.ITEM_SORT_DOWNVOTED, history));
        assertEquals("DOWNVOTED", selected.get());
        assertTrue(ActivityFilters.dispatchTabSort(ActivityFilters.ITEM_SORT_HIDDEN, history));
        assertEquals("HIDDEN", selected.get());
        assertTrue(ActivityFilters.dispatchTabSort(ActivityFilters.ITEM_SORT_RECENT, history));
        assertEquals("RECENT", selected.get());
        assertFalse(ActivityFilters.dispatchTabSort(0x7f900002, history));

        ActivityFilters.TabSheet pinned = new ActivityFilters.TabSheet(
                "l/owner/hidden_index",
                new ActivityFilters.Offer(true, false, false, true, false),
                () -> {}
        );
        assertFalse(ActivityFilters.dispatchTabSort(ActivityFilters.ITEM_SORT_RECENT, pinned));
    }

    @Test public void disabledAndPinnedDataSourcesReturnOriginalListUntouched() {
        ActivityFilters.clear();
        Object nativeSource = new Object();
        Object pinnedSource = new Object();
        OwnProfileLists.bindDataSourceWithSort(pinnedSource, "HIDDEN");
        List<Object> input = new ArrayList<>(Arrays.asList("a", "b"));
        HistoryFilters.LinkFacts matching = facts("Alpha", "alice", "i.redd.it", false, false, false, 10, 1, NOW, false, false, false, "image");
        HistoryFilters.LinkFacts other = facts("Beta", "bob", "example.com", false, true, false, 1, 0, NOW, false, false, false, "link");

        // Disabled -> exact same instance returned without reading items.
        assertSame(input, HistoryFilters.filterLinks(nativeSource, input, false, "owner", item -> {
            throw new AssertionError("Should not read when disabled");
        }));

        // Pinned data source -> exact same instance returned without reading items.
        assertSame(input, HistoryFilters.filterLinks(pinnedSource, input, true, "owner", item -> {
            throw new AssertionError("Should not read for pinned data source");
        }));

        // Active filter on native History data source narrows list.
        ActivityFilters.State state = ActivityFilters.tabState(FilterPills.key("owner", PersonalLists.HISTORY));
        state.more.nsfw = FeedFilter.Nsfw.HIDE;
        List<Object> filtered = HistoryFilters.filterLinks(
                nativeSource,
                input,
                true,
                "owner",
                item -> "a".equals(item) ? matching : other
        );
        assertEquals(Collections.singletonList("a"), filtered);
        ActivityFilters.clear();
    }
}
