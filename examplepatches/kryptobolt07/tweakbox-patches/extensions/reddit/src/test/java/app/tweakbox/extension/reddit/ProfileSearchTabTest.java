package app.tweakbox.extension.reddit;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ProfileSearchTabTest {
    @Before
    public void reset() {
        ProfileSearchTab.reset();
    }

    @Test
    public void mapsSupportedProfileTabsAndIgnoresUnsupportedOnes() {
        assertEquals("posts", ProfileSearchTab.mapProfileTab("profile_post"));
        assertEquals("comments", ProfileSearchTab.mapProfileTab("profile_comment"));
        assertEquals(PersonalSearch.SAVED, ProfileSearchTab.mapProfileTab("profile_saved_posts"));
        assertEquals(PersonalSearch.SAVED, ProfileSearchTab.mapProfileTab("profile_saved_comments"));
        assertEquals(PersonalSearch.HISTORY, ProfileSearchTab.mapProfileTab("profile_history"));
        assertEquals(PersonalSearch.HIDDEN, ProfileSearchTab.mapProfileTab("profile_hidden"));
        assertEquals(PersonalSearch.UPVOTED, ProfileSearchTab.mapProfileTab("profile_upvoted"));
        assertEquals(PersonalSearch.DOWNVOTED, ProfileSearchTab.mapProfileTab("profile_downvoted"));
        assertNull(ProfileSearchTab.mapProfileTab("profile_about"));
        assertNull(ProfileSearchTab.mapProfileTab("profile_rich_entities"));
        assertNull(ProfileSearchTab.mapProfileTab(null));
    }

    @Test
    public void preservesProfileTabForSameProfileAndResetsOnExitOrProfileSwitch() {
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_comment");
        assertEquals("comments", ProfileSearchTab.resolve("u_alice", false, null, null));
        assertEquals("comments", ProfileSearchTab.resolve("Alice", false, null, null));

        // Different profile never inherits Alice's tab.
        assertNull(ProfileSearchTab.resolve("u_bob", false, null, null));

        // Non-profile searches always keep Reddit's native result.
        assertEquals("native", ProfileSearchTab.resolve(null, true, "comments", "native"));
        assertEquals("native", ProfileSearchTab.resolve("", false, null, "native"));

        // Exiting / opening a new profile clears pending state.
        ProfileSearchTab.onProfileScreenCreated();
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, null));
    }

    @Test
    public void refinementOriginPreservesActiveTabAndOverridesLaunchTab() {
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_comment");

        // Explicit switch to Media or Posts in Search wins on query edit.
        assertEquals("media", ProfileSearchTab.resolve("u_alice", true, "media", null));
        assertEquals("posts", ProfileSearchTab.resolve("u_alice", true, "posts", null));
        assertEquals("comments", ProfileSearchTab.resolve("u_alice", true, "comments", null));

        // Refinement cleared the older launch-from-profile tab.
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, null));
    }

    @Test
    public void privateTabsRequireEnabledListAndActiveOwner() {
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_saved_posts");
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, "fallback"));
        assertNull(ProfileSearchTab.resolve("u_alice", true, PersonalSearch.SAVED, "fallback"));
        assertNull(ProfileSearchTab.resolve("u_alice", true, PersonalSearch.HISTORY, "fallback"));
        assertNull(ProfileSearchTab.resolve("u_alice", true, PersonalSearch.HIDDEN, "fallback"));
        assertNull(ProfileSearchTab.resolve("u_alice", true, PersonalSearch.UPVOTED, "fallback"));
        assertNull(ProfileSearchTab.resolve("u_alice", true, PersonalSearch.DOWNVOTED, "fallback"));
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_hidden");
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, "fallback"));
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_upvoted");
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, "fallback"));
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_downvoted");
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, "fallback"));

        // Switching to an unsupported profile tab clears an earlier supported tab.
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_comment");
        ProfileSearchTab.enteredFromProfile("u_alice", "profile_about");
        assertNull(ProfileSearchTab.resolve("u_alice", false, null, null));
    }

    @Test
    public void keepSearchTabAndEmptySearchStartOff() {
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.KEEP_SEARCH_TAB));
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.EMPTY_SEARCH));
        assertFalse(ProfileSearchTab.allowEmptySearch());
        assertNull(ProfileSearchTab.resolveForProfile(new Object()));
    }

    @Test
    public void otherSearchesKeepAnyTabOfRedditsOwn() {
        assertEquals("media", ProfileSearchTab.elsewhere("media"));
        assertEquals("communities", ProfileSearchTab.elsewhere(" communities "));
        assertNull(ProfileSearchTab.elsewhere(null));
        assertNull(ProfileSearchTab.elsewhere(""));
        assertNull(ProfileSearchTab.elsewhere("unknown"));
        assertNull(ProfileSearchTab.elsewhere("ai_search"));
        assertNull(ProfileSearchTab.elsewhere(PersonalSearch.SAVED));
    }
}
