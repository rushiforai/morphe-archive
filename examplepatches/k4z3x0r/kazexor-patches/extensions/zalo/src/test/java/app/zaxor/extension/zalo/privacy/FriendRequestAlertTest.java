package app.zaxor.extension.zalo.privacy;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
public class FriendRequestAlertTest {
    private static Map<String, String> requests(String... uids) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String uid : uids) map.put(uid, "name " + uid);
        return map;
    }

    @Test
    public void reportsOnlyRequestsNeverSeenBefore() {
        Context context = RuntimeEnvironment.getApplication();
        // Requests already waiting when the switch is turned on stay quiet.
        assertEquals(Collections.emptyList(), UnfriendDetector.newRequests(context, "me", requests("1")));
        assertEquals(Arrays.asList("name 2"), UnfriendDetector.newRequests(context, "me", requests("1", "2")));
        // Zalo empties and refills the table when it syncs.
        assertEquals(Collections.emptyList(), UnfriendDetector.newRequests(context, "me", requests()));
        assertEquals(Collections.emptyList(), UnfriendDetector.newRequests(context, "me", requests("1", "2")));
        assertEquals(Collections.emptyList(), UnfriendDetector.newRequests(context, "other", requests("3")));
    }
}
