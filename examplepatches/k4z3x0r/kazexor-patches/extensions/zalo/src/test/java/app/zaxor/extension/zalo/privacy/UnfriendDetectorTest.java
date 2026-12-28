package app.zaxor.extension.zalo.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
public class UnfriendDetectorTest {
    private static Map<String, String> friends(int from, int to) {
        Map<String, String> map = new HashMap<>();
        for (int i = from; i < to; i++) map.put("u" + i, "Name " + i);
        return map;
    }

    @Test public void reportsOnlyARealRemoval() {
        assertEquals("{u9=Name 9}", UnfriendDetector.diff(friends(0, 10), friends(0, 9)).toString());
        assertTrue(UnfriendDetector.diff(new HashMap<>(), friends(0, 3)).isEmpty());
        assertTrue(UnfriendDetector.diff(friends(0, 3), friends(0, 4)).isEmpty());
    }

    @Test public void distrustsEmptyPartialAndForeignLists() {
        assertNull(UnfriendDetector.diff(friends(0, 10), new HashMap<>()));
        assertNull(UnfriendDetector.diff(friends(0, 200), friends(0, 100)));
        assertNull(UnfriendDetector.diff(friends(0, 3), friends(50, 53)));
    }

    @Test public void keepsAccountsApartAndReportsOnce() {
        Context context = RuntimeEnvironment.getApplication();
        assertTrue(UnfriendDetector.apply(context, "a", friends(0, 10)).isEmpty());
        assertTrue(UnfriendDetector.apply(context, "b", friends(20, 30)).isEmpty());
        List<String> removed = UnfriendDetector.apply(context, "a", friends(0, 9));
        assertEquals("[Name 9]", removed.toString());
        assertTrue(UnfriendDetector.apply(context, "a", friends(0, 9)).isEmpty());
        assertTrue(UnfriendDetector.apply(context, "b", friends(20, 30)).isEmpty());
    }

    @Test public void reportsASuspiciousDropOnceItHolds() {
        Context context = RuntimeEnvironment.getApplication();
        UnfriendDetector.apply(context, "only", friends(0, 1), 0);
        assertTrue(UnfriendDetector.apply(context, "only", new HashMap<>(), 1_000).isEmpty());
        assertTrue(UnfriendDetector.apply(context, "only", new HashMap<>(), 30_000).isEmpty());
        assertEquals("[Name 0]", UnfriendDetector.apply(context, "only", new HashMap<>(), 61_000).toString());

        UnfriendDetector.apply(context, "bulk", friends(0, 20), 0);
        assertTrue(UnfriendDetector.apply(context, "bulk", friends(0, 5), 1_000).isEmpty());
        // A sync that recovers clears the pending reading, and later removals still report.
        assertTrue(UnfriendDetector.apply(context, "bulk", friends(0, 20), 2_000).isEmpty());
        assertTrue(UnfriendDetector.apply(context, "bulk", friends(0, 5), 90_000).isEmpty());
        assertEquals(15, UnfriendDetector.apply(context, "bulk", friends(0, 5), 160_000).size());
        assertEquals("[Name 4]", UnfriendDetector.apply(context, "bulk", friends(0, 4), 170_000).toString());
    }

    @Test public void picksOnlyThisAccountsFriendTable() {
        List<String> two = java.util.Arrays.asList("contact_profile_friend_1", "contact_profile_friend_2");
        assertEquals("contact_profile_friend_2", UnfriendDetector.friendTable(two, "2"));
        assertNull(UnfriendDetector.friendTable(two, "3"));
        assertEquals("contact_profile_friend_x", UnfriendDetector.friendTable(
            java.util.Collections.singletonList("contact_profile_friend_x"), "3"));
    }
}
