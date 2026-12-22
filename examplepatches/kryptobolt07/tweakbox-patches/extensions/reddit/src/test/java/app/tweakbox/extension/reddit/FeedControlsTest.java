package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class FeedControlsTest {
    @Test public void archivedVotesExcludeLiveHiddenRows() {
        assertFalse(ActivityBadges.archived(null));
        assertFalse(ActivityBadges.archived(ActivityBadges.Kind.HIDDEN));
        for (ActivityBadges.Kind kind : Arrays.asList(ActivityBadges.Kind.ARCHIVE,
                ActivityBadges.Kind.DELETED, ActivityBadges.Kind.REMOVED)) assertTrue(ActivityBadges.archived(kind));
    }

    @Test public void flairMenuAppliesAndResetsOnlyItsOwnState() throws Exception {
        ActivityFilters.State feed = new ActivityFilters.State();
        feed.flairIds = Arrays.asList("first", "second");
        int menu = command("MENU_FLAIR");
        assertTrue(ActivityFilters.select(menu + 3, feed));
        assertEquals("second", feed.flair);
        assertFalse(feed.isDefault());
        assertFalse(ActivityFilters.select(menu + 4, feed));
        assertTrue(ActivityFilters.select(menu + 1, feed));
        assertTrue(feed.isDefault());
        assertTrue(ActivityFilters.select(menu + 2, feed));
        assertTrue(ActivityFilters.select(command("ITEM_RESET"), feed));
        assertNull(feed.flair);
    }

    @Test public void postAndCommentPredicatesHaveIndependentLifetimes() throws Exception {
        ActivityFilters.State posts = ActivityFilters.getOrCreate("u/fixture");
        ActivityFilters.State replies = ActivityFilters.getOrCreate("c/u/fixture");
        assertTrue(ActivityFilters.select(command("TYPE_IMAGE"), posts));
        assertTrue(ActivityFilters.select(command("ACT_ARCHIVE"), replies));
        JSONObject row = ProfilePagesTest.row("abc", 100);
        assertTrue(ActivityMatching.matchesRecord(replies, row, true, ActivityBadges.Kind.ARCHIVE));
        assertFalse(ActivityMatching.matchesRecord(replies, row, true, ActivityBadges.Kind.HIDDEN));
        ActivityFilters.disable(ExtraFeatures.COMMENT_FILTERS);
        assertTrue(ActivityFilters.getOrCreate("c/u/fixture").isDefault());
        assertSame(posts, ActivityFilters.getOrCreate("u/fixture"));
        assertFalse(posts.isDefault());
        ActivityFilters.clear();
    }

    private static int command(String name) throws Exception {
        Field field = ActivityFilters.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(null);
    }

    @Test public void everyTypeHasItsOwnIconAndCanBeAppliedAndReset() throws Exception {
        ActivityFilters.State state = new ActivityFilters.State();
        Set<String> icons = new HashSet<>();
        for (ActivityFilters.PostType type : ActivityFilters.PostType.values()) {
            int command = command("TYPE_" + type);
            assertTrue(ActivityFilters.select(command, state));
            assertEquals(type, state.postType);
            String icon = ActivityFilters.choiceIcon(command, command("ITEM_POST_TYPE"));
            assertNotEquals("icon_filter", icon);
            assertTrue(icons.add(icon));
            JSONObject image = ProfilePagesTest.row("a", 100).put("post_hint", "image");
            assertEquals(type == ActivityFilters.PostType.ALL || type == ActivityFilters.PostType.IMAGE,
                    ActivityMatching.matchesRecord(state, image, false, ActivityBadges.Kind.ARCHIVE));
            assertTrue(ActivityFilters.select(command("ITEM_RESET"), state));
            assertTrue(state.isDefault());
        }
    }

    @Test public void filterScopeAndCalendarApplyToBothDataShapes() throws Exception {
        ActivityFilters.State state = new ActivityFilters.State();
        state.choices = Arrays.asList("sports", "News");
        assertEquals(Arrays.asList("News"), SubredditPicker.match(state.choices, " r/neW "));
        assertEquals(state.choices, SubredditPicker.match(state.choices, "r/"));
        state.more.communities.add(SubredditPicker.match(state.choices, "news").get(0));
        LocalDate day = LocalDate.of(2024, 2, 29);
        long start = day.atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
        state.dates = DateSheet.Choice.between(day, day.plusDays(1));
        JSONObject post = ProfilePagesTest.row("b", start);
        assertTrue(ActivityMatching.matchesRecord(state, post, false, ActivityBadges.Kind.ARCHIVE));
        assertTrue(ActivityMatching.matchesNode(state, ActivityRows.post(post, ""), false, true, null));
        assertFalse(ActivityMatching.matchesRecord(state, post.put("subreddit", "sports"), false, null));
        assertFalse(FeedCalendar.matches(state.dates, start - 1));
        assertTrue(FeedCalendar.matches(DateSheet.Choice.before(day), start - 1));
        assertFalse(FeedCalendar.matches(DateSheet.Choice.after(day), start));
        assertTrue(FeedCalendar.matches(DateSheet.Choice.on(Arrays.asList(day.minusDays(3), day)), start));
        assertEquals(start, state.minTimestamp(start));
        for (ActivityFilters.DateRange value : ActivityFilters.DateRange.values()) {
            assertTrue(ActivityFilters.select(command("DATE_" + value), state));
            assertNull(state.dates);
            assertEquals(value, state.date);
        }
        assertTrue(ActivityFilters.select(command("ITEM_RESET"), state));
        assertTrue(state.isDefault());
    }

    @Test public void sortsHaveObservableOrderingAndTimeBounds() throws Exception {
        JSONObject newer = ProfilePagesTest.row("a", 190000).put("score", 2).put("num_comments", 80);
        JSONObject older = ProfilePagesTest.row("b", 1000).put("score", 40).put("num_comments", 1);
        for (String sort : Arrays.asList("NEW", "BEST", "TOP", "HOT", "CONTROVERSIAL", "RISING")) {
            List<JSONObject> rows = new ArrayList<>(Arrays.asList(older, newer));
            FeedOrder order = new FeedOrder(new JSONObject().put("sort", sort).put("time", "ALL")
                    .put("feedContextInput", new JSONObject().put("layout", "CLASSIC")));
            assertTrue(order.compact);
            order.order(rows, false);
            assertSame(sort, "TOP".equals(sort) || "BEST".equals(sort) ? older : newer, rows.get(0));
            order.order(rows, true);
            assertSame(older, rows.get(0));
        }
        List<JSONObject> rows = new ArrayList<>(Arrays.asList(older, newer));
        new FeedOrder(new JSONObject().put("sort", "TOP").put("time", "YEAR")).order(rows, false);
        assertTrue(rows.isEmpty());
    }

    @Test public void onlyScopedElementsFailuresCanBeReplaced() throws Exception {
        JSONObject error = new JSONObject().put("path", new JSONArray().put("subredditV3").put("elements"));
        JSONObject reply = new JSONObject().put("errors", new JSONArray().put(error)).put("data",
                new JSONObject().put("subredditV3", new JSONObject().put("elements", JSONObject.NULL)));
        assertTrue(RecoveryInterceptor.missingElements(reply, "subredditV3"));
        error.put("code", "LEGAL_BLOCK");
        assertFalse(RecoveryInterceptor.missingElements(reply, "subredditV3"));
        error.remove("code");
        error.put("path", new JSONArray().put("profileFeed"));
        assertFalse(RecoveryInterceptor.missingElements(reply, "subredditV3"));
        // A suspended account's Posts feed, as Reddit answers it.
        JSONObject forbidden = new JSONObject().put("message", "Permission denied")
                .put("path", new JSONArray().put("profileFeed").put("elements"))
                .put("extensions", new JSONObject().put("code", "FORBIDDEN"));
        JSONObject profile = new JSONObject().put("errors", new JSONArray().put(forbidden)).put("data",
                new JSONObject().put("profileFeed", new JSONObject().put("__typename", "SDProfileFeed").put("elements", JSONObject.NULL)));
        assertTrue(RecoveryInterceptor.missingElements(profile, "profileFeed"));
        assertFalse(RecoveryInterceptor.missingElements(profile, "subredditV3"));
    }

    private enum Feed { HOME, SUBMITTED_POSTS }
    @Test public void samePostOnHomeNeverInheritsProfileBadge() throws Exception {
        Field field = ActivityBadges.class.getDeclaredField("POST_ID");
        field.setAccessible(true);
        ThreadLocal<?> id = (ThreadLocal<?>) field.get(null);
        ActivityBadges.setPostId("t3_a", Feed.SUBMITTED_POSTS);
        assertEquals("t3_a", id.get());
        ActivityBadges.setPostId("t3_a", Feed.HOME);
        assertNull(id.get());
    }

    @Test public void savedShowCommentsResetsPostOnlyFilters() throws Exception {
        ActivityFilters.State state = new ActivityFilters.State();
        state.postType = ActivityFilters.PostType.LINK;
        state.more.minComments = 100;
        state.more.sites.add("example.com");
        assertEquals(2, state.more.moreCount(true));
        assertEquals(0, state.more.moreCount(false));
        assertFalse(state.isDefault(true));
        assertTrue(state.isDefault(false));
        assertFalse(state.filtersItems(false));
        state.more.minScore = 10;
        assertEquals(1, state.more.moreCount(false));
        assertFalse(state.isDefault(false));
        assertTrue(state.filtersItems(false));
        assertTrue(ActivityFilters.select(command("MENU_SHOW") + 2, state));
        assertTrue(state.savedComments);
        assertEquals(ActivityFilters.PostType.ALL, state.postType);
        assertEquals(0, state.more.minComments);
        assertTrue(state.more.sites.isEmpty());
        assertEquals(10, state.more.minScore);
    }

    @Test public void authorAndSiteRowsRequireChoicesAndCalendar() {
        Set<String> empty = new HashSet<>();
        Set<String> one = new HashSet<>(Arrays.asList("alice"));
        assertFalse(ProfileFilterRows.hasPickerChoices(empty, empty, true));
        assertFalse(ProfileFilterRows.hasPickerChoices(one, empty, false));
        assertTrue(ProfileFilterRows.hasPickerChoices(one, empty, true));
        assertTrue(ProfileFilterRows.hasPickerChoices(empty, one, true));
    }
}
