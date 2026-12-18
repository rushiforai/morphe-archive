package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SkipListTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void aMissingListIsFetched_cached_andReadBackLater() throws Exception {
        SkipList list = new SkipList("test_list", 60_000, fetch -> Collections.singletonMap("key", "a\tvalue\nof two"));
        assertNull("nothing yet", list.entries(context));
        await(list);

        SkipList later = new SkipList("test_list", 60_000, fetch -> {
            throw new AssertionError("a fresh cache isn't fetched again");
        });
        assertEquals(Collections.singletonMap("key", "a value of two"), later.entries(context));
        assertEquals("Updated the list: 1 entries", Extensions.latestStatus("test_list"));
    }

    @Test
    public void aFailedUpdateKeepsTheOldList_andSaysSo() throws Exception {
        new SkipList("test_failing", 60_000, fetch -> null)
                .keep(context, Collections.singletonMap("key", "old"), System.currentTimeMillis() - 120_000);
        SkipList list = new SkipList("test_failing", 60_000, fetch -> {
            throw new IOException("offline");
        });

        assertEquals("an old list still serves", "old", list.entries(context).get("key"));
        await(list);

        assertEquals("old", list.entries(context).get("key"));
        assertEquals("Couldn't update the list: offline", Extensions.latestStatus("test_failing"));
    }

    @Test
    public void anEmptyDownloadIsAFailure() throws Exception {
        SkipList list = new SkipList("test_empty", 60_000, fetch -> Collections.emptyMap());
        list.entries(context);
        await(list);

        assertNull(list.entries(context));
        assertEquals("Couldn't update the list: it's empty", Extensions.latestStatus("test_empty"));
    }

    /** Waits for the fetch that's running, or for one it starts when none is. */
    private void await(SkipList list) throws InterruptedException {
        CountDownLatch done = new CountDownLatch(1);
        list.refresh(context, done::countDown);
        assertTrue(done.await(10, TimeUnit.SECONDS));
    }
}
