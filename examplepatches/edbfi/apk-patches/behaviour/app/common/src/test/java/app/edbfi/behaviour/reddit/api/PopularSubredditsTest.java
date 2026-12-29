// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

public final class PopularSubredditsTest {
    private static final String ORIGIN = "https://oauth.reddit.com";
    private static final String FIRST = ORIGIN + "/subreddits/popular.json?limit=100&raw_json=1";
    private static final Map<String, String> HEADERS = Collections.singletonMap("Authorization", "bearer one");

    private final List<String> asked = new ArrayList<>();
    private final List<Http.Reply> replies = new ArrayList<>();
    private final PopularSubreddits popular = new PopularSubreddits(new Random(1));

    /** Answers with the prepared replies in turn; without one, the connection is lost. */
    private Http.Reply send(String method, String url, Map<String, String> headers, byte[] body, int timeoutMs, int maxBytes)
            throws IOException {
        assertEquals("GET", method);
        asked.add(url);
        if (replies.isEmpty()) throw new IOException("Connection lost");
        return replies.remove(0);
    }

    private String pick() throws IOException {
        return popular.pick(this::send, ORIGIN, HEADERS);
    }

    private static Http.Reply reply(int status, String body) {
        return new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8), Collections.emptyMap());
    }

    private static String subreddit(String name, String type, String over18) {
        return "{\"kind\":\"t5\",\"data\":{\"display_name\":\"" + name + "\",\"subreddit_type\":\"" + type + "\",\"over18\":" + over18 + "}}";
    }

    private static Http.Reply page(String... children) {
        return reply(200, "{\"kind\":\"Listing\",\"data\":{\"children\":[" + String.join(",", children) + "]}}");
    }

    private static Http.Reply names(String... names) {
        return page(Arrays.stream(names).map(name -> subreddit(name, "public", "false")).toArray(String[]::new));
    }

    @Test
    public void readsOneMorePageWithEachPickUntilItHasReadBehindEveryStart() throws IOException {
        int pages = PopularSubreddits.STARTS.size();
        for (int i = 0; i < pages; i++) replies.add(names("a" + i, "b" + i));
        Set<String> picked = new HashSet<>();
        for (int i = 1; i <= 2 * pages; i++) {
            assertTrue(picked.add(pick()));
            assertEquals(Math.min(i, pages), asked.size());
        }
        assertNull(pick());
        Set<String> expected = new HashSet<>();
        for (String start : PopularSubreddits.STARTS) expected.add(start.isEmpty() ? FIRST : FIRST + "&after=t5_" + start);
        assertEquals(expected, new HashSet<>(asked));
        assertEquals(pages, expected.size());
    }

    /** The list as it was measured: 4,411 subreddits, with a starting point at every 98th. */
    private static final int LISTED = 4411;

    private static int rank(int start) {
        return Math.round(start * (LISTED - 100) / 44f);
    }

    /** What Reddit answers for each URL when the starting points in {@code gone} left the list: for those, the first page. */
    private static Map<String, Http.Reply> list(Set<Integer> gone) {
        String[] listed = new String[LISTED];
        for (int i = 0; i < LISTED; i++) listed[i] = subreddit("r" + i, "public", "false");
        listed[0] = listed[0].replace("\"display_name\"", "\"id\":\"" + PopularSubreddits.TOP.get(0) + "\",\"display_name\"");
        Map<String, Http.Reply> answers = new HashMap<>();
        for (int start = 0; start < PopularSubreddits.STARTS.size(); start++) {
            int from = gone.contains(start) ? 0 : rank(start);
            String url = start == 0 ? FIRST : FIRST + "&after=t5_" + PopularSubreddits.STARTS.get(start);
            answers.put(url, page(Arrays.copyOfRange(listed, from, from + 100)));
        }
        return answers;
    }

    /** How often each of the list's 44 parts of about 100 was a first pick, for 100 picks a part on average. */
    private static int[] firstPicks(Set<Integer> gone) throws IOException {
        Map<String, Http.Reply> answers = list(gone);
        Random random = new Random(1);
        int[] picks = new int[44];
        for (int i = 0; i < 4400; i++) {
            String pick = new PopularSubreddits(random).pick((method, url, headers, body, timeoutMs, maxBytes) -> answers.get(url), ORIGIN, HEADERS);
            picks[Integer.parseInt(pick.substring(1)) * 44 / LISTED]++;
        }
        return picks;
    }

    @Test
    public void firstPicksSpreadEvenlyOverTheWholeList() throws IOException {
        int[] picks = firstPicks(Collections.emptySet());
        // Chance alone moves a part by 10 either way, and past 40 practically never.
        for (int part : picks) assertEquals(Arrays.toString(picks), 100, part, 40);
    }

    @Test
    public void startingPointsThatLeftTheListDoNotFavourItsTop() throws IOException {
        int[] picks = firstPicks(new HashSet<>(Arrays.asList(1, 20, 21, 33, 44)));
        assertEquals(Arrays.toString(picks), 110, picks[0], 40);
    }

    /** Every starting point but the top has left the list: it doesn't try them all. */
    @Test
    public void takesTheFirstPageWhenOneStartingPointAfterAnotherIsGone() throws IOException {
        Set<Integer> gone = new HashSet<>();
        for (int i = 1; i < PopularSubreddits.STARTS.size(); i++) gone.add(i);
        Map<String, Http.Reply> answers = list(gone);
        for (int seed = 0; seed < 20; seed++) {
            asked.clear();
            assertNotNull(new PopularSubreddits(new Random(seed)).pick((method, url, headers, body, timeoutMs, maxBytes) -> {
                asked.add(url);
                return answers.get(url);
            }, ORIGIN, HEADERS));
            assertTrue(asked.size() <= PopularSubreddits.MAX_PAGES);
        }
    }

    @Test
    public void picksOnlyPublicSubredditsNotMarkedOver18() throws IOException {
        replies.add(page(subreddit("adult", "public", "true"), subreddit("unknown", "public", "null"),
                subreddit("closed", "private", "false"), subreddit("limited", "restricted", "false"),
                subreddit("old", "archived", "false"), subreddit("../x", "public", "false"), subreddit("good", "public", "false")));
        for (int i = 0; i < PopularSubreddits.MAX_PAGES; i++) replies.add(page());
        assertEquals("good", pick());
        assertNull(pick());
    }

    @Test
    public void readsOnWhenAPageHasNothingToPick() throws IOException {
        replies.addAll(Arrays.asList(page(subreddit("closed", "private", "false")), names("good")));
        assertEquals("good", pick());
    }

    /** Sync asks again as long as it filters the pick out: a list it filters out whole must end. */
    @Test
    public void endsOnceEveryNameHasComeAndThenStartsOver() throws IOException {
        for (int i = 0; i < PopularSubreddits.STARTS.size(); i++) replies.add(names("name" + i));
        String last = null;
        for (int round = 0; round < 20; round++) {
            Set<String> picked = new HashSet<>();
            for (String pick; (pick = pick()) != null; last = pick) {
                assertTrue(picked.add(pick));
                assertNotEquals(last, pick);
            }
            assertEquals(PopularSubreddits.STARTS.size(), picked.size());
        }
        assertEquals(PopularSubreddits.STARTS.size(), asked.size());
    }

    @Test
    public void asksForAnotherPageAfterAFailedOneOnlyAfterSomePicks() throws IOException {
        String[] first = new String[50];
        for (int i = 0; i < first.length; i++) first[i] = "name" + i;
        replies.addAll(Arrays.asList(names(first), reply(429, ""), names("more")));
        for (int i = 0; i < 2 + PopularSubreddits.PICKS_WITHOUT_PAGE; i++) assertNotNull(pick());
        assertEquals(2, asked.size());
        assertNotNull(pick());
        assertEquals(3, asked.size());
    }

    @Test
    public void startsOverWithWhatItHasWhenTheNextPageKeepsFailing() throws IOException {
        replies.add(names("one", "two"));
        for (int round = 0; round < 3; round++) {
            assertNotEquals(pick(), pick());
            assertNull(pick());
        }
    }

    @Test
    public void failsWithoutNamesAndAsksAgainNextTime() throws IOException {
        assertThrows(IOException.class, this::pick);
        for (Http.Reply bad : Arrays.asList(reply(403, ""), reply(200, "<html>"), reply(200, "{}"))) {
            replies.add(bad);
            assertThrows(IOException.class, this::pick);
        }
        replies.add(names("good"));
        assertEquals("good", pick());
    }

    @Test
    public void failsSoonWhenPagesHaveNothingToPick() throws IOException {
        for (int i = 0; i < PopularSubreddits.MAX_PAGES; i++) replies.add(page());
        assertThrows(IOException.class, this::pick);
        assertEquals(PopularSubreddits.MAX_PAGES, asked.size());
        replies.add(names("good"));
        assertEquals("good", pick());
    }

    @Test
    public void keepsNothingForAnotherAccount() throws IOException {
        replies.addAll(Arrays.asList(names("one", "two"), names("other")));
        pick();
        assertEquals("other", popular.pick(this::send, ORIGIN, Collections.singletonMap("Authorization", "bearer two")));
    }

    @Test
    public void readsBehindEveryStartAgainForANewToken() throws IOException {
        int pages = PopularSubreddits.STARTS.size();
        for (int i = 0; i <= pages; i++) replies.add(names("name" + i));
        for (int i = 0; i < pages; i++) pick();
        assertEquals("name" + pages, popular.pick(this::send, ORIGIN, Collections.singletonMap("Authorization", "bearer two")));
    }
}
