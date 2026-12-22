package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class FilterPillsTest {
    private static ActivityFilters.TabSheet saved() {
        return new ActivityFilters.TabSheet("l/fixture/saved", new ActivityFilters.Offer(true, true, false, true, true)
                .buttons(ActivityFilters.Main.SAVED), () -> { });
    }

    private static List<FilterPills.Pill> pills(ActivityFilters.State state, List<FilterPills.Button> taps) {
        return FilterPills.pills(saved(), state, "row", taps::add);
    }

    @Test public void savedButtonsShowThePageTheSubredditsAndHowManyFiltersAreOn() {
        ActivityFilters.State state = new ActivityFilters.State();
        List<FilterPills.Button> taps = new ArrayList<>();
        List<FilterPills.Pill> plain = pills(state, taps);
        assertEquals(3, plain.size());
        assertEquals("Posts", plain.get(0).text);
        assertEquals("Subreddit", plain.get(1).text);
        assertEquals("Filters", plain.get(2).text);
        assertEquals(plain, pills(state, taps));

        state.savedComments = true;
        state.more.communities.addAll(Arrays.asList("Trips", "Cats"));
        state.more.vote = FeedFilter.Vote.UP;
        state.more.authors.add("Sam");
        List<FilterPills.Pill> on = pills(state, taps);
        assertEquals("Comments", on.get(0).text);
        assertEquals("2 subreddits", on.get(1).text);
        assertTrue(on.get(1).description.contains("Cats"));
        assertEquals("Filters \u00b7 2", on.get(2).text);
        assertNotEquals(plain.get(0), on.get(0));
        for (FilterPills.Pill pill : on) pill.tap.run();
        assertEquals(Arrays.asList(FilterPills.Button.values()), taps);
    }

    @Test public void oneSubredditShowsItsNameAndLongNamesAreCut() {
        assertEquals("Subreddit", FilterPills.communityText(Collections.emptyList()));
        assertEquals("r/pics", FilterPills.communityText(Collections.singletonList("pics")));
        String cut = FilterPills.communityText(Collections.singletonList("mildlyinteresting"));
        assertEquals(2 + FilterPills.NAME_LENGTH, cut.length());
        assertTrue(cut.endsWith("\u2026"));
    }

    @Test public void theSingleMenuIsOneButtonThatCountsEveryFilterIncludingSubreddits() {
        ActivityFilters.TabSheet sheet = new ActivityFilters.TabSheet("l/fixture/saved", new ActivityFilters.Offer(
                true, true, false, true, true).header(ActivityFilters.Main.SAVED, true), () -> { });
        ActivityFilters.State state = new ActivityFilters.State();
        List<FilterPills.Button> taps = new ArrayList<>();
        assertEquals("Feed options", FilterPills.pills(sheet, state, "row", taps::add).get(0).text);
        state.more.communities.add("Cats");
        state.more.vote = FeedFilter.Vote.UP;
        List<FilterPills.Pill> pills = FilterPills.pills(sheet, state, "row", taps::add);
        assertEquals(1, pills.size());
        assertEquals("Feed options \u00b7 2", pills.get(0).text);
        pills.get(0).tap.run();
        assertEquals(Collections.singletonList(FilterPills.Button.MAIN), taps);
    }

    @Test public void aSingleMenuHasThePostTypeRowItsOwnButtonOtherwiseHolds() {
        ActivityFilters.Offer hidden = new ActivityFilters.Offer(true, false, false, true, false);
        assertFalse(hidden.header(ActivityFilters.Main.TYPE, false).typeRow());
        assertTrue(hidden.header(ActivityFilters.Main.TYPE, true).typeRow());
        assertFalse(hidden.header(ActivityFilters.Main.TYPE, true).flat());
        assertTrue(hidden.header(ActivityFilters.Main.TYPE, false).flat());
    }

    @Test public void buttonsShareTheSpaceLeftWithinLimits() {
        assertEquals((411f - 48 - 3 * 26 - 124) / 6, FilterPills.padding(411, 27, 59, 38), .01f);
        assertEquals(FilterPills.MAX_PADDING, FilterPills.padding(900, 27, 59, 38), 0);
        assertEquals(FilterPills.MIN_PADDING, FilterPills.padding(300, 90, 90, 90), 0);
        assertEquals(52f, FilterPills.barHeightForScale(1.0f), 0);
        assertEquals(56f, FilterPills.barHeightForScale(1.15f), 0);
    }

    /** Reddit's menu on History takes 40 dp of the row; the last button used to slide under it. */
    @Test public void buttonsLeaveRoomForTheMenuBesideThem() {
        float[] labels = {73, 64, 42};
        float width = 411 - 40, padding = FilterPills.padding(width, labels);
        assertTrue(padding > FilterPills.MIN_PADDING && padding < FilterPills.padding(411, labels));
        assertEquals("they end exactly at the menu", width, 2 * 16 + 2 * 8 + 3 * (26 + 2 * padding) + 73 + 64 + 42, .01f);
        // A chosen name gets what the other labels leave over.
        float room = FilterPills.labelRoom(width, 1, 73, 120, 58);
        assertEquals(FilterPills.MIN_PADDING, FilterPills.padding(width, 73, room, 58), .01f);
    }

    @Test public void aLongNameShortensButStaysReadable() {
        assertEquals("r/LaptopDeals\u2026", FilterPills.shorter("r/LaptopDealsI\u2026"));
        assertEquals("r/Laptop\u2026", FilterPills.shorter("r/Laptops"));
        assertNull(FilterPills.shorter("r/Lapt\u2026"));
        assertNull(FilterPills.shorter("r/Cats"));
    }

    @Test public void theStripShowsOnTheWayUpAndHidesOnTheWayDown() {
        FilterPills.Direction direction = new FilterPills.Direction(false);
        assertFalse(direction.at(0, 0));
        assertFalse(direction.at(3, 40));
        assertTrue(direction.at(3, 10));
        assertTrue("a redraw without movement changes nothing", direction.at(3, 10));
        assertTrue("an earlier row wins over a larger offset", direction.at(2, 500));
        assertFalse("back at the top, row 0 is already visible", direction.at(0, 0));
        assertFalse(direction.at(2, 501));
    }

    @Test public void savedsStripAlsoStaysAtTheTop() {
        FilterPills.Direction direction = new FilterPills.Direction(true);
        assertTrue("before the list exists", direction.shown);
        assertTrue(direction.at(0, 0));
        assertFalse("scrolling down makes room", direction.at(0, 1));
        assertFalse(direction.at(4, 0));
        assertTrue(direction.at(3, 90));
        assertFalse(direction.at(4, 0));
        assertTrue("back at the top", direction.at(0, 0));
    }

    @Test public void theSortButtonNamesTheSortAndItsRange() {
        ActivityFilters.State state = new ActivityFilters.State();
        assertEquals("New", ProfileSort.sortLabel(state));
        state.sort = "TOP";
        state.range = "YEAR";
        assertEquals("Top \u00b7 Past year", ProfileSort.sortLabel(state));
        assertEquals("icon_top", ProfileSort.sortIcon(state));
        state.sort = "HOT";
        assertEquals("Hot", ProfileSort.sortLabel(state));
    }

    @Test public void redditsOwnPillKeepsItsFace() {
        assertEquals(16, FilterPills.pillPadding(16, new Object()), 0);
        assertEquals(20, FilterPills.pillIconSize(20, new Object()), 0);
        assertEquals("Feed options", FilterPills.labelText("Feed options", new Object()));
        assertEquals("Feed options", FilterPills.describe("Feed options", null));
        Object icon = new Object();
        assertSame(icon, FilterPills.pillIcon(icon, new Object()));
    }

    @Test public void yourVoteFiltersSavedRowsAndNeverHidesUnknownOnes() throws Exception {
        FeedFilter filter = new FeedFilter();
        filter.vote = FeedFilter.Vote.UP;
        assertEquals(1, filter.moreCount(true));
        FeedFilter.Row up = FeedFilter.fromRecord(new JSONObject().put(FeedFilter.VOTE, "UP"));
        FeedFilter.Row down = FeedFilter.fromRecord(new JSONObject().put(FeedFilter.VOTE, "DOWN"));
        FeedFilter.Row none = FeedFilter.fromRecord(new JSONObject().put(FeedFilter.VOTE, "NONE"));
        FeedFilter.Row unknown = FeedFilter.fromRecord(new JSONObject());
        assertTrue(filter.matches(up, true));
        assertFalse(filter.matches(down, true));
        assertFalse(filter.matches(none, false));
        assertTrue(filter.matches(unknown, false));
        filter.vote = FeedFilter.Vote.NONE;
        assertTrue(filter.matches(none, false));
        assertFalse(filter.matches(up, false));
        filter.reset();
        assertTrue(filter.matches(down, false));
    }
}
