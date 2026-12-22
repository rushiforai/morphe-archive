package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class SignedOutSearchTest {
    private static String scope(String... filters) {
        return SignedOutSearch.community(Arrays.asList(filters),
                item -> item.toString().split("=", 2)[0], item -> item.toString().split("=", 2)[1]);
    }

    @Test public void onlyAnActiveParentCanAuthorizeTheRequestAndItsContinuation() {
        CommunityRoute route = new CommunityRoute("example", 5);
        java.util.List<CommunityRoute> parents = new java.util.ArrayList<>();
        parents.add(route);
        assertNull(SignedOutSearch.lookup(parents, "example", null));
        route.publicId = "t5_test";
        assertSame(route, SignedOutSearch.lookup(parents, "Example", null));
        assertSame(route, SignedOutSearch.lookup(parents, null, "5"));
        assertNull(SignedOutSearch.lookup(parents, "other", null));
        assertNull(SignedOutSearch.lookup(parents, null, "4"));
        parents.clear();
        assertNull(SignedOutSearch.lookup(parents, null, "5"));
    }

    @Test public void singleCommunityIncludingSortAndContinuation() {
        assertEquals("example", scope("sort=new", "subreddit_names=example"));
        assertEquals("example", scope("subreddit_names=r/example", "t=all", "sort=top", "after=page"));
        assertNull(scope("sort=top"));
        assertNull(scope("subreddit_names=example", "author_names=user"));
        assertNull(scope("subreddit_names=example", "multireddit_label=multi"));
        assertNull(scope("subreddit_names=example", "subreddit_names=another"));
        assertNull(scope("subreddit_names=example+another"));
    }

    private static boolean own(Object... filters) {
        return SignedOutSearch.ownProfile(Arrays.asList(filters), item -> ((Object[]) item)[0],
                item -> ((Object[]) item)[1], "me"::equalsIgnoreCase);
    }

    @Test public void onlyResultSearchesGoSignedOutAndTheOwnProfileDoesNot() {
        assertTrue(SignedOutSearch.isSearch("DynamicSearch"));
        assertTrue(SignedOutSearch.isSearch("SearchComments"));
        for (String kept : new String[]{"SearchHistory", "SyncSearchHistory", "DeleteSearchHistory",
                "SearchDynamicTypeahead", "SearchChatGifs", "SearchPeople", null}) assertFalse(SignedOutSearch.isSearch(kept));
        assertTrue(own((Object) new Object[]{"author_names", "Me"}));
        assertTrue(own(new Object[]{"sort", "new"}, new Object[]{"author_names", Arrays.asList("u_me")}));
        assertFalse(own((Object) new Object[]{"author_names", "other"}));
        assertFalse(own((Object) new Object[]{"subreddit_names", "me"}));
        assertFalse(own());
    }
}
