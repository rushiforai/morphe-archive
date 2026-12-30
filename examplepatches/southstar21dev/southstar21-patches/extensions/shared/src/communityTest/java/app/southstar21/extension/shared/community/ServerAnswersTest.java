package app.southstar21.extension.shared.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Answers of the server as it is and as it was, and the reports an older version kept on the phone. */
public class ServerAnswersTest {
    private static final String ISSUE = "https://github.com/southstar21dev/southstar21-patches/issues/183";

    @Before
    public void app() {
        CommunityApp.init(new TestCommunity("instagram", "Instagram"));
    }

    @After
    public void none() {
        CommunityApp.init(null);
    }

    private static Map<String, Object> map(Object... pairs) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) m.put((String) pairs[i], pairs[i + 1]);
        return m;
    }

    @Test
    public void aReportFromBeforeIsABugFromInstagram() {
        Bugs.Report r = Bugs.Report.from(map("id", "abc", "title", "Tab bar covers the keyboard", "patch", "Look",
                "state", "fixed", "issue", 183, "url", ISSUE, "fixedIn", "v1.9.0", "created", "2026-12-06 14:02:00.123Z",
                "replies", Collections.singletonList(map("author", "southstar21dev", "body", "Fixed", "owner", true,
                        "created", "2026-12-07T14:02:00Z"))));
        assertEquals("instagram", r.app);
        assertEquals(Kind.BUG, r.kind);
        assertEquals(Bugs.State.FIXED, r.state);
        assertEquals(183, r.issue);
        assertEquals(1796565720000L, r.created);
        assertEquals("v1.9.0", r.fixedIn);
        assertTrue(r.replies.get(0).owner);
    }

    @Test
    public void aSuggestionFromAnotherAppSaysSo() {
        Bugs.Report r = Bugs.Report.from(map("id", "abc", "app", "youtubemusic", "kind", "suggestion", "state", "open",
                "issue", 183.0, "url", "https://example.com/issues/183"));
        assertEquals("youtubemusic", r.app);
        assertEquals(Kind.SUGGESTION, r.kind);
        // Another site's link is never opened.
        assertEquals(ISSUE, r.url);
    }

    @Test
    public void whatIsNotAReportIsLeftOut() {
        assertEquals(1, Bugs.reports(Arrays.asList("x", null, map("id", "abc"))).size());
        assertEquals(0, Bugs.reports(null).size());
    }

    @Test
    public void openIssuesWithAndWithoutTheirKind() {
        Bugs.OpenList list = Bugs.openList(map("total", 2, "url", "https://github.com/southstar21dev/southstar21-patches/issues?q=x",
                "items", Arrays.asList(map("number", 181, "title", "One", "url", ISSUE, "labels", Arrays.asList("bug", "Look")),
                        map("number", 182, "kind", "suggestion", "title", "Two", "url", ISSUE, "fromApp", true))));
        assertEquals(2, list.total);
        assertEquals(Kind.BUG, list.items.get(0).kind);
        assertEquals(Arrays.asList("bug", "Look"), list.items.get(0).labels);
        assertEquals(Kind.SUGGESTION, list.items.get(1).kind);
        assertTrue(list.items.get(1).fromApp);
    }

    @Test
    public void anOlderServerOnlyGetsInstagramsBugs() {
        Bugs.Takes old = Bugs.Takes.from(map("total", 3, "items", Collections.emptyList()));
        assertTrue(old.takes("instagram", Kind.BUG));
        assertFalse(old.takes("instagram", Kind.SUGGESTION));
        assertFalse(old.takes("reddit", Kind.BUG));
        assertFalse(old.takes("reddit", Kind.SUGGESTION));
    }

    @Test
    public void aServerGetsWhatItNames() {
        Bugs.Takes now = Bugs.Takes.from(map("apps", Arrays.asList("instagram", "reddit"), "kinds", Arrays.asList("bug", "suggestion")));
        assertTrue(now.takes("instagram", Kind.SUGGESTION));
        assertTrue(now.takes("reddit", Kind.BUG));
        assertTrue(now.takes("reddit", Kind.SUGGESTION));
        assertFalse(now.takes("x", Kind.BUG));
        Bugs.Takes bugs = Bugs.Takes.from(map("apps", Collections.singletonList("reddit"), "kinds", Collections.singletonList("bug")));
        assertFalse(bugs.takes("reddit", Kind.SUGGESTION));
        assertFalse(Bugs.Takes.from(new HashMap<>()).takes("reddit", Kind.BUG));
    }
}
