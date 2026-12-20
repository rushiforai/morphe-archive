package app.variablenine.archive.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.variablenine.archive.core.SortMenuTesting.Option;

/** The entry "Removed" of a community's sort menu, and what becomes of a choice. */
public class SortMenuTest {

    @Before
    public void setUp() {
        SortMenu.reset();
        FeaturesTesting.applied(false, false, true);
        SortMenuTesting.appHasTheWord();
    }

    @After
    public void tearDown() {
        SortMenu.reset();
        FeaturesTesting.restore();
    }

    @Test
    public void aCommunitysMenuGetsTheEntryBelowNew() {
        List<Object> menu = SortMenuTesting.communityMenu();
        List<Object> before = new ArrayList<>(menu);
        SortMenu.opened(null, menu);
        assertEquals(7, menu.size());
        Option added = (Option) menu.get(3);
        // The app's own entries are the same objects in the same order around it.
        List<Object> rest = new ArrayList<>(menu);
        rest.remove(3);
        for (int i = 0; i < before.size(); i++) assertTrue(before.get(i) == rest.get(i));

        Option byNew = (Option) menu.get(2);
        assertEquals(SortMenuTesting.REMOVED_LABEL, added.b);
        assertEquals(Integer.valueOf(SortMenuTesting.REMOVED_ICON), added.a);
        // The order is New's own object: the app goes on to cast it to its kind of order.
        assertTrue(added.c == byNew.c);
        assertTrue(added.d == byNew.d);
        assertNull(added.e);
        // The app finds the entry that is in force by comparing. New stays New.
        assertNotEquals(byNew, added);
        assertEquals(2, menu.indexOf(byNew));
    }

    @Test
    public void everyOtherMenuIsLeftAsItIs() {
        List<Object> profile = SortMenuTesting.profileMenu();
        List<Object> before = new ArrayList<>(profile);
        SortMenu.opened(null, profile);
        assertEquals(before, profile);

        // A community's menu that, for whatever reason, offers no New, or offers it twice.
        List<Object> noNew = new ArrayList<Object>(Arrays.asList(SortMenuTesting.option("best", 0),
                SortMenuTesting.option("hot", 1)));
        SortMenu.opened(null, noNew);
        assertEquals(2, noNew.size());
        List<Object> twice = SortMenuTesting.communityMenu();
        twice.add(SortMenuTesting.option("new", 9));
        SortMenu.opened(null, twice);
        assertEquals(7, twice.size());

        // Entries of a kind this code does not know, a list with a hole, no list at all.
        List<Object> strangers = new ArrayList<Object>(Arrays.asList("best", "new"));
        SortMenu.opened(null, strangers);
        assertEquals(Arrays.asList("best", "new"), strangers);
        List<Object> hole = SortMenuTesting.communityMenu();
        hole.add(null);
        SortMenu.opened(null, hole);
        assertEquals(7, hole.size());
        SortMenu.opened(null, null);
    }

    @Test
    public void switchedOffThereIsNoEntry() {
        SwitchesTesting.off(Switches.Switch.COMMUNITY_REMOVED);
        try {
            List<Object> menu = SortMenuTesting.communityMenu();
            SortMenu.opened(null, menu);
            assertEquals(6, menu.size());
        } finally {
            SwitchesTesting.restore();
        }
    }

    @Test
    public void withoutThePatchOrWithoutTheWordThereIsNoEntry() {
        FeaturesTesting.applied(true, true, false);
        List<Object> menu = SortMenuTesting.communityMenu();
        SortMenu.opened(null, menu);
        assertEquals(6, menu.size());

        FeaturesTesting.applied(false, false, true);
        SortMenu.names = new SortMenu.Names() {
            @Override
            public int label(Context context, int like) {
                return 0;
            }

            @Override
            public Integer icon(Context context, Integer like) {
                return like;
            }
        };
        SortMenu.opened(null, menu);
        assertEquals(6, menu.size());
    }

    @Test
    public void anAppThatIsAskedThroughNoScreenHasNoWord() {
        // The real lookup, without a screen to ask: nothing is added and nothing is thrown.
        SortMenu.reset();
        FeaturesTesting.applied(false, false, true);
        List<Object> menu = SortMenuTesting.communityMenu();
        SortMenu.opened(null, menu);
        assertEquals(6, menu.size());
    }

    @Test
    public void thePictureIsNewsOwnWhereTheAppHasNoOther() {
        final Integer[] asked = new Integer[1];
        SortMenu.names = new SortMenu.Names() {
            @Override
            public int label(Context context, int like) {
                // Asked with New's own label, which says where the app keeps its texts.
                assertEquals(202, like);
                return SortMenuTesting.REMOVED_LABEL;
            }

            @Override
            public Integer icon(Context context, Integer like) {
                asked[0] = like;
                return like;
            }
        };
        List<Object> menu = SortMenuTesting.communityMenu();
        SortMenu.opened(null, menu);
        assertEquals(Integer.valueOf(102), asked[0]);
        assertEquals(Integer.valueOf(102), ((Option) menu.get(3)).a);
    }

    @Test
    public void theChoiceGoesToTheListThatIsLoadedNext() {
        SortMenuTesting.chooseRemoved();
        assertTrue(SortMenu.firstPage("a|1", true));
        // It was used up: another list that is opened right after is its own.
        assertFalse(SortMenu.firstPage("b|1", true));
        // Refreshing the list keeps it as it is.
        assertTrue(SortMenu.firstPage("a|1", true));
        assertTrue(SortMenu.firstPage("a|1", true));
        // Another visit to the same community starts with Reddit's list.
        assertFalse(SortMenu.firstPage("a|2", true));
    }

    @Test
    public void anyOtherChoiceEndsIt() {
        SortMenuTesting.chooseRemoved();
        assertTrue(SortMenu.firstPage("a|1", true));
        SortMenuTesting.choose("new");
        assertFalse(SortMenu.firstPage("a|1", true));
        assertFalse(SortMenu.firstPage("a|1", true));

        // Another order, which the request itself shows.
        SortMenuTesting.chooseRemoved();
        assertTrue(SortMenu.firstPage("a|1", true));
        assertFalse(SortMenu.firstPage("a|1", false));
        assertFalse(SortMenu.firstPage("a|1", true));

        // Chosen for a list that is then loaded in another order after all: not kept for later.
        SortMenuTesting.chooseRemoved();
        assertFalse(SortMenu.firstPage("a|1", false));
        assertFalse(SortMenu.firstPage("a|1", true));
    }

    @Test
    public void aChoiceThatNoRequestFollowedIsForgotten() {
        SortMenuTesting.choicesStayFresh(0);
        SortMenuTesting.chooseRemoved();
        assertFalse(SortMenu.firstPage("a|1", true));
        SortMenuTesting.choicesStayFresh(Long.MAX_VALUE);
        assertFalse(SortMenu.firstPage("a|1", true));
    }

    @Test
    public void whatIsChosenIsToldByWhatItIsNotByWhereItStands() {
        // The entry of an earlier menu, or something that is no entry: not ours.
        List<Object> first = SortMenuTesting.communityMenu();
        SortMenu.opened(null, first);
        SortMenu.chosen("something else");
        assertFalse(SortMenu.firstPage("a|1", true));
        SortMenu.chosen(null);
        assertFalse(SortMenu.firstPage("a|1", true));
        // The menu was opened again since: the entry of the first one is an equal of the new one.
        List<Object> second = SortMenuTesting.communityMenu();
        SortMenu.opened(null, second);
        SortMenu.chosen(first.get(3));
        assertTrue(SortMenu.firstPage("a|1", true));
    }
}
