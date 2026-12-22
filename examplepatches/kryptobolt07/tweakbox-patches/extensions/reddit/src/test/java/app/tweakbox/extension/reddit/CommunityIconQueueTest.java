package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CommunityIconQueueTest {
    @After public void reset() { AuthorIcons.clear(); }

    @Test public void archiveRowsQueueTheirCommunityForOneBatchedLookup() throws Exception {
        ActivityIndex index = new ActivityIndex();
        JSONObject row = new JSONObject().put("id", "a").put("title", "Sample").put("created_utc", 400)
                .put("subreddit", "Topic").put("subreddit_id", "t5_abc");
        index.add(row, false, ActivityIndex.Source.ARCHIVE);
        Map<String, String> taken = AuthorIcons.takeWanted(10);
        assertEquals("Topic", taken.get("t5_abc"));
        assertTrue("taken once", AuthorIcons.takeWanted(10).isEmpty());
    }

    @Test public void knownIconsAndMalformedIdsAreNotQueued() {
        AuthorIcons.rememberIcon("Known", "https://styles.redditmedia.com/t5_k/styles/icon.png");
        AuthorIcons.wantCommunity("t5_known", "Known");
        AuthorIcons.wantCommunity("not-an-id", "Other");
        AuthorIcons.wantCommunity("t5_x", "");
        assertTrue(AuthorIcons.takeWanted(10).isEmpty());
    }

    @Test public void aLaterIconDropsAnAlreadyQueuedCommunity() {
        AuthorIcons.wantCommunity("t5_late", "Late");
        AuthorIcons.rememberIcon("Late", "https://styles.redditmedia.com/t5_l/styles/icon.png");
        assertTrue(AuthorIcons.takeWanted(10).isEmpty());
    }

    @Test public void oneReplyTakesAtMostTheLimit() {
        for (int i = 0; i < 30; i++) AuthorIcons.wantCommunity("t5_a" + i, "Sub" + i);
        assertEquals(10, AuthorIcons.takeWanted(10).size());
        assertEquals(20, AuthorIcons.takeWanted(50).size());
    }
}
