package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** What counts as followed for "Hide countries" and "Hide competitions" (FollowedIds). */
public class FollowedIdsTest {
    private static Set<Integer> set(Integer... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    @Test
    public void whileNothingIsKnownEverythingCountsAsFollowed() {
        FollowedIds followed = new FollowedIds();
        followed.restore(null);
        assertNull(followed.get());
        CountryData.Favourites unknown = new CountryData.Favourites(followed.get(), followed.get());
        assertTrue("a followed league must not go before the first set is there", unknown.league(47, 0));
        assertTrue(unknown.team(8650));
        followed.update(Collections.emptySet());
        CountryData.Favourites none = new CountryData.Favourites(followed.get(), followed.get());
        assertFalse("follows nothing: hidden leagues go", none.league(47, 0));
        assertFalse(none.team(8650));
    }

    @Test
    public void theSavedSetAnswersUntilFotMobBuiltItsOwn() {
        FollowedIds first = new FollowedIds();
        String saved = first.update(set(47, 8650));
        FollowedIds next = new FollowedIds();
        next.restore(saved);
        assertEquals(set(47, 8650), next.get());
        next.update(set(47));
        assertEquals(set(47), next.get());
    }

    @Test
    public void aLateRestoreDoesNotBringBackAnUnfollowedLeague() {
        FollowedIds followed = new FollowedIds();
        followed.update(set(47));
        followed.restore("47,87");
        assertEquals(set(47), followed.get());
    }

    @Test
    public void unfollowingEverythingIsRemembered() {
        FollowedIds followed = new FollowedIds();
        followed.update(set(47));
        assertEquals("", followed.update(Collections.emptySet()));
        FollowedIds next = new FollowedIds();
        next.restore("");
        assertTrue(next.get().isEmpty());
        assertNull("nothing new to save", next.update(Collections.emptySet()));
    }

    @Test
    public void anUnchangedSetIsNotSavedAgain() {
        FollowedIds followed = new FollowedIds();
        followed.update(set(47, 87));
        assertNull(followed.update(set(87, 47)));
    }

    @Test
    public void damagedTextAndForeignValuesAreSkipped() {
        FollowedIds followed = new FollowedIds();
        followed.restore("47,,x, 87 ,-3,0");
        assertEquals(set(47, 87), followed.get());
        followed.update(Arrays.<Object>asList(5, null, "9", -1));
        assertEquals(set(5), followed.get());
    }
}
