package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class ActivityIndexTest {
    private static JSONObject post(String id, String text) throws Exception {
        return new JSONObject().put("id", id).put("title", text).put("created_utc", 400).put("subreddit", "Topic");
    }

    @Test public void nativeIconsAreReadyBeforeTheCommunityPickerBinds() throws Exception {
        ActivityIndex index = new ActivityIndex();
        String url = "https://styles.redditmedia.com/t5_abc/styles/icon.png";
        try {
            JSONObject sub = new JSONObject().put("name", "Fixtures").put("styles", new JSONObject().put("icon", url));
            index.nativeRow(post("t3_a", "Sample").put("subreddit", sub), false);
            assertEquals(url, SubredditPicker.iconUrl("fixtures"));
            JSONObject metadata = new JSONObject().put("detailsString", "r/More").put("iconPath", url);
            JSONObject cell = new JSONObject().put("metadataCell", metadata);
            index.nativeRow(post("t3_b", "Sample").put("cells", new org.json.JSONArray().put(cell)), false);
            assertEquals(url, SubredditPicker.iconUrl("More"));
            assertEquals("", SubredditPicker.iconUrl(null));
        } finally { AuthorIcons.clear(); }
    }

    @Test public void allArrivalOrdersPreferNativeAndKeepDistinctFullnames() throws Exception {
        for (String order : new String[]{"npa", "nap", "pna", "pan", "anp", "apn"}) {
            ActivityIndex index = new ActivityIndex();
            for (char source : order.toCharArray()) {
                if (source == 'n') index.nativeRow(post("t3_b", "Native"), false);
                if (source == 'p') index.add(post("b", "Public"), false, ActivityIndex.Source.PUBLIC);
                if (source == 'a') index.add(post("b", "Archive"), false, ActivityIndex.Source.ARCHIVE);
            }
            index.add(post("a", "First"), false, ActivityIndex.Source.PUBLIC);
            index.add(post("b", "Other").put("body", "Reply").put("link_id", "t3_c"), true, ActivityIndex.Source.ARCHIVE);
            List<ActivityIndex.Item> posts = index.select(0, "");
            assertEquals(2, posts.size());
            assertEquals("t3_a", posts.get(0).id);
            assertEquals("Native", posts.get(1).text);
            assertEquals(400L, posts.get(1).time);
            assertEquals("t1_b", index.select(1, "reply").get(0).id);
            assertEquals(2, index.select(0, "TOPIC").size());
            assertTrue(index.select(0, "archive").isEmpty());
        }
    }

    @Test public void concurrentReadsShareOnePageAndFailuresCanRetry() throws Exception {
        ActivityIndex index = new ActivityIndex();
        AtomicInteger calls = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch waiting = new CountDownLatch(1);
        Callable<ActivityIndex.Page> load = () -> index.once("post", () -> {
            calls.incrementAndGet();
            waiting.await();
            return new ActivityIndex.Page(Collections.emptyList(), null);
        });
        try {
            Future<ActivityIndex.Page> one = pool.submit(load);
            Future<ActivityIndex.Page> two = pool.submit(load);
            waiting.countDown();
            assertSame(one.get(2, TimeUnit.SECONDS), two.get(2, TimeUnit.SECONDS));
            assertSame(one.get(), load.call());
            assertEquals(1, calls.get());
            assertNull(index.once("error", () -> null));
            assertNotNull(index.once("error", () -> one.get()));
        } finally { pool.shutdownNow(); }
    }
}
