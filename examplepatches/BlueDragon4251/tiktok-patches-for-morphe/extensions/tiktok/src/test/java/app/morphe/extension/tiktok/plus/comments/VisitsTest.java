package app.morphe.extension.tiktok.plus.comments;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VisitsTest {
    private static final long START = 1_800_000_000L;
    private static final String ACCOUNT = "11";
    private static final String OTHER = "110";
    private Context context;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        Visits.clear(context);
    }

    @After public void tearDown() {
        Visits.clear(context);
    }

    @Test public void initialVisitDoesNotMarkHistoryAndRevisitsUseAnOpenClosedWindowInSeconds() {
        Visits first = new Visits(context, ACCOUNT, "80", START);
        assertFalse(first.isNew(START - 10));
        assertFalse(first.isNew(START));

        Visits second = new Visits(context, ACCOUNT, "80", START + 20);
        assertFalse(second.isNew(0));
        assertFalse(second.isNew(START));
        assertTrue(second.isNew(START + 1));
        assertTrue(second.isNew(START + 20));
        assertFalse(second.isNew(START + 21));
        assertFalse(second.isNew((START + 1) * 1000));
    }

    @Test public void paginationAndRerankingDoNotMoveTheWatermark() {
        new Visits(context, ACCOUNT, "80", START);
        Visits current = new Visits(context, ACCOUNT, "80", START + 50);
        assertTrue(current.isNew(START + 42));
        assertFalse(current.isNew(START - 90));
        assertTrue(current.isNew(START + 2));
        assertTrue(current.isNew(START + 42));
        assertFalse(current.isNew(START + 51));

        Visits revisit = new Visits(context, ACCOUNT, "80", START + 55);
        assertFalse(revisit.isNew(START + 42));
        assertFalse(revisit.isNew(START + 50));
        assertTrue(revisit.isNew(START + 51));
        assertFalse(new Visits(context, ACCOUNT, "80", START + 55).isNew(START + 55));
    }

    @Test public void sameThreadIdsAreScopedByAccountAndVideo() {
        Visits first = new Visits(context, ACCOUNT, "80", START);
        first.watch("900", true);
        Visits differentVideo = new Visits(context, ACCOUNT, "81", START + 20);
        Visits otherUser = new Visits(context, OTHER, "80", START + 30);
        assertFalse(differentVideo.watched("900"));
        assertFalse(differentVideo.isNew(START + 10));
        assertFalse(otherUser.watched("900"));
        assertFalse(otherUser.isNew(START + 10));

        otherUser.watch("900", true);
        Visits.remove(context, ACCOUNT, "80/900");
        assertFalse(first.watched("900"));
        assertTrue(otherUser.watched("900"));
        assertEquals(Collections.singletonList("80/900"), Visits.bookmarks(context, OTHER));
        assertTrue(Visits.bookmarks(context, ACCOUNT).isEmpty());
        assertTrue(new Visits(context, ACCOUNT, "80", START + 40).isNew(START + 10));
    }

    @Test public void savedThreadsAreUniqueNewestFirstAndCanBeRemovedFromEitherMenu() {
        Visits first = new Visits(context, ACCOUNT, "80", START);
        first.watch("123", true);
        first.watch("123", true);
        Visits second = new Visits(context, ACCOUNT, "81", START + 5);
        second.watch("456", true);
        assertEquals(Arrays.asList("81/456", "80/123"), Visits.bookmarks(context, ACCOUNT));
        Visits revisit = new Visits(context, ACCOUNT, "80", START + 9);
        assertTrue(revisit.watched("123"));
        revisit.watch("123", false);
        assertEquals(Collections.singletonList("81/456"), Visits.bookmarks(context, ACCOUNT));
        Visits.remove(context, ACCOUNT, "81/456");
        assertFalse(second.watched("456"));
        assertTrue(Visits.bookmarks(context, ACCOUNT).isEmpty());
    }

    @Test public void visitAndBookmarkRetentionAreIndependentAndPerAccount() {
        Visits other = new Visits(context, OTHER, "1", START - 10);
        other.watch("1", true);
        for (int i = 1; i <= 301; i++) {
            Visits visit = new Visits(context, ACCOUNT, String.valueOf(i), START + i);
            if (i <= 101) visit.watch("1", true);
        }
        List<String> saved = Visits.bookmarks(context, ACCOUNT);
        assertEquals(100, saved.size());
        assertEquals("101/1", saved.get(0));
        assertEquals("2/1", saved.get(99));
        assertFalse(saved.contains("1/1"));

        // The second visit should still exist until the evicted video is opened again.
        assertTrue(new Visits(context, ACCOUNT, "2", START + 400).isNew(START + 350));
        assertFalse(new Visits(context, ACCOUNT, "1", START + 401).isNew(START + 350));
        assertEquals(Collections.singletonList("1/1"), Visits.bookmarks(context, OTHER));
        assertTrue(new Visits(context, OTHER, "1", START + 402).isNew(START));
    }

    @Test public void disableRetainsDataButClearResetsAllDiscussionStateOnly() {
        context.getSharedPreferences("unrelated", Context.MODE_PRIVATE).edit().putBoolean("keep", true).apply();
        new Visits(context, ACCOUNT, "80", START).watch("1", true);
        new Visits(context, OTHER, "80", START).watch("2", true);
        CommentTracker.disable();
        assertEquals(Collections.singletonList("80/1"), Visits.bookmarks(context, ACCOUNT));
        CommentTracker.clear(context);
        for (String id : Arrays.asList(ACCOUNT, OTHER)) {
            assertTrue(Visits.bookmarks(context, id).isEmpty());
            assertFalse(new Visits(context, id, "80", START + 10).isNew(START + 5));
        }
        assertTrue(context.getSharedPreferences("unrelated", Context.MODE_PRIVATE).getBoolean("keep", false));
    }
}
