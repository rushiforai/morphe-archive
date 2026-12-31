package app.hushmessenger.extension;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/**
 * The bottom bar marks the open tab by its place in Messenger's full tab list, so the list loses the tabs a Hush switch
 * hides. With People hidden, opening Notifications lit up Menu before this.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class TabListTest {
    /** Messenger's tab enum, by the constant names 584 uses. */
    enum Tab { INBOX, PEOPLE, AI, JEWEL, SEARCH, MORE }

    /** 587's bar with Stories, which the enum calls MONTAGE (#170). */
    enum StoriesBar { INBOX, MONTAGE, PEOPLE, MORE }

    @Test public void hideStoriesTabTakesTheMontageTab() {
        List<StoriesBar> stock = new ArrayList<>(Arrays.asList(StoriesBar.values()));
        assertSame("Off leaves Stories where Messenger put it", stock, Settings.visibleTabs(stock));

        restart();
        Settings.preferences.edit().putBoolean("tab_stories", true).commit();
        assertEquals(List.of(StoriesBar.INBOX, StoriesBar.PEOPLE, StoriesBar.MORE), Settings.visibleTabs(new ArrayList<>(Arrays.asList(StoriesBar.values()))));
        assertTrue(Settings.lastActive("tab_stories") > 0);
        Settings.preferences.edit().putBoolean("tab_stories", false).commit();
        assertEquals("The tab stays gone until a restart", Boolean.TRUE, Settings.heldUntilRestart("tab_stories"));

        restart();
        Settings.preferences.edit().putBoolean("tab_stories", true).putBoolean("paused", true).commit();
        assertEquals("Pause keeps it after the restart", List.of(StoriesBar.values()), Settings.visibleTabs(new ArrayList<>(Arrays.asList(StoriesBar.values()))));
    }

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        restart();
    }

    /** What a Messenger restart clears: the answers each tab held for the run. */
    @After public void restart() {
        Settings.metaAiTab = null;
        Settings.bottomTabs.clear();
    }

    private static List<Tab> bar() { return new ArrayList<>(Arrays.asList(Tab.values())); }

    @Test public void withNothingHiddenMessengerKeepsItsOwnList() {
        List<Tab> tabs = bar();
        assertSame(tabs, Settings.visibleTabs(tabs));
        assertTrue("A tab the bar keeps isn't a use", Settings.activeAt.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void eachSwitchTakesOnlyItsOwnTabAndTheRestKeepTheirOrder() {
        Settings.preferences.edit().putBoolean("tab_people", true).commit();
        assertEquals(List.of(Tab.INBOX, Tab.AI, Tab.JEWEL, Tab.SEARCH, Tab.MORE), Settings.visibleTabs(bar()));
        assertTrue(Settings.lastActive("tab_people") > 0);

        restart();
        Settings.preferences.edit().putBoolean("tab_people", false).putBoolean("tab_notifications", true).putBoolean("meta_ai", true).commit();
        assertEquals(List.of(Tab.INBOX, Tab.PEOPLE, Tab.SEARCH, Tab.MORE), Settings.visibleTabs(bar()));
        assertTrue(Settings.lastActive("tab_notifications") > 0);
        assertTrue(Settings.lastActive("meta_ai") > 0);
    }

    @Test public void theListHoldsTheSameAnswerAsTheTabItselfUntilARestart() {
        Settings.preferences.edit().putBoolean("tab_people", true).commit();
        assertTrue(Settings.hidePeopleTab());
        Settings.preferences.edit().putBoolean("tab_people", false).commit();
        assertFalse("The tab stays hidden until a restart, so the list leaves it out too", Settings.visibleTabs(bar()).contains(Tab.PEOPLE));
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertFalse(Settings.visibleTabs(bar()).contains(Tab.PEOPLE));

        restart();
        assertTrue("Pause brings the tab back after the restart", Settings.visibleTabs(bar()).contains(Tab.PEOPLE));

        restart();
        Settings.preferences.edit().putBoolean("paused", false).putBoolean("meta_ai", true).commit();
        assertTrue(Settings.hideMetaAiTab());
        Settings.preferences.edit().putBoolean("meta_ai", false).commit();
        assertFalse("The Meta AI tab keeps its own answer for the run too", Settings.visibleTabs(bar()).contains(Tab.AI));

        restart();
        assertTrue(Settings.visibleTabs(bar()).contains(Tab.AI));
        Settings.preferences.edit().putBoolean("paused", false).putBoolean("tab_people", true).commit();
        Settings.installed = Collections.emptySet();
        restart();
        assertEquals("Without the patch nothing is hidden", bar(), Settings.visibleTabs(bar()));
    }

    /** The bar on accounts where Messenger puts MUSE, its AI agent tab, in Meta AI's place. */
    enum MuseBar { INBOX, PEOPLE, MUSE, JEWEL, SEARCH, MORE }

    private static List<MuseBar> museBar() { return new ArrayList<>(Arrays.asList(MuseBar.values())); }

    @Test public void hideMetaAiTakesTheMuseVersionOfTheTabToo() {
        List<MuseBar> stock = museBar();
        assertSame("Off leaves the MUSE tab where Messenger put it", stock, Settings.visibleTabs(stock));

        restart();
        Settings.preferences.edit().putBoolean("meta_ai", true).commit();
        assertEquals(List.of(MuseBar.INBOX, MuseBar.PEOPLE, MuseBar.JEWEL, MuseBar.SEARCH, MuseBar.MORE), Settings.visibleTabs(museBar()));
        assertTrue(Settings.lastActive("meta_ai") > 0);

        restart();
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertEquals("Pause keeps it after the restart", museBar(), Settings.visibleTabs(museBar()));
    }

    /** The bar on accounts where the server leaves People out (#136): Chats, Meta AI, Notifications, Search, Menu. */
    private static List<Tab> withoutPeople() { return new ArrayList<>(List.of(Tab.INBOX, Tab.AI, Tab.JEWEL, Tab.SEARCH, Tab.MORE)); }

    @Test public void showPeopleTabPutsPeopleRightAfterChatsWhenMessengerLeftItOut() {
        List<Tab> stock = withoutPeople();
        assertSame("Off leaves Messenger's bar alone", stock, Settings.visibleTabs(stock));
        assertNull(Settings.hookErrors.get(Settings.SHOW_PEOPLE_TAB));

        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        assertEquals(List.of(Tab.INBOX, Tab.PEOPLE, Tab.AI, Tab.JEWEL, Tab.SEARCH, Tab.MORE), Settings.visibleTabs(withoutPeople()));
        assertTrue(Settings.lastActive(Settings.SHOW_PEOPLE_TAB) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        Settings.activeAt.clear();
        List<Tab> full = bar();
        assertSame("A bar that already has People keeps its own list", full, Settings.visibleTabs(full));
        assertNull("Nothing was added, so it isn't a use", Settings.activeAt.get(Settings.SHOW_PEOPLE_TAB));

        assertEquals("Other switches still take their tabs", List.of(Tab.INBOX, Tab.PEOPLE, Tab.SEARCH, Tab.MORE),
            visibleWith(withoutPeople(), "tab_notifications", "meta_ai"));
    }

    private List<Tab> visibleWith(List<Tab> tabs, String... keys) {
        restart();
        var edit = Settings.preferences.edit();
        for (String key : keys) edit.putBoolean(key, true);
        edit.commit();
        return Settings.visibleTabs(tabs);
    }

    @Test public void hidePeopleTabWinsOverShowPeopleTab() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).putBoolean("tab_people", true).commit();
        List<Tab> stock = withoutPeople();
        assertSame(stock, Settings.visibleTabs(stock));
        assertNull(Settings.activeAt.get(Settings.SHOW_PEOPLE_TAB));
        assertNull("Hide had no People tab to take either", Settings.activeAt.get("tab_people"));
        assertEquals(List.of(Tab.INBOX, Tab.AI, Tab.JEWEL, Tab.SEARCH, Tab.MORE), Settings.visibleTabs(bar()));
    }

    @Test public void showPeopleTabHoldsItsAnswerUntilARestart() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        assertTrue(Settings.visibleTabs(withoutPeople()).contains(Tab.PEOPLE));
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, false).commit();
        assertTrue("The bar keeps the tab it counted first", Settings.visibleTabs(withoutPeople()).contains(Tab.PEOPLE));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(Settings.SHOW_PEOPLE_TAB));

        restart();
        assertFalse(Settings.visibleTabs(withoutPeople()).contains(Tab.PEOPLE));
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).putBoolean("paused", true).commit();
        restart();
        assertFalse("Pause takes it away after the restart", Settings.visibleTabs(withoutPeople()).contains(Tab.PEOPLE));
    }

    /** Messenger's tab enum if a build drops its People constant. */
    enum NoPeopleBar { INBOX, AI, MORE }

    @Test public void withNoPeopleTabToAddTheBarStaysAsBuiltAndTheRowSaysSo() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        List<NoPeopleBar> noConstant = new ArrayList<>(Arrays.asList(NoPeopleBar.values()));
        assertSame(noConstant, Settings.visibleTabs(noConstant));
        assertNotNull(Settings.hookErrors.get(Settings.SHOW_PEOPLE_TAB));
        assertNull(Settings.activeAt.get(Settings.SHOW_PEOPLE_TAB));

        Settings.hookErrors.clear();
        List<Tab> noChats = new ArrayList<>(List.of(Tab.AI, Tab.JEWEL, Tab.MORE));
        assertSame("No Chats tab to stand next to", noChats, Settings.visibleTabs(noChats));
        assertEquals(List.of(Tab.AI, Tab.JEWEL, Tab.MORE), noChats);
        assertNotNull(Settings.hookErrors.get(Settings.SHOW_PEOPLE_TAB));
    }

    /** 587's enum with the settings tab Messenger's own gate keeps out of most bars (#184). */
    enum SettingsBar { INBOX, PEOPLE, JEWEL, MORE, ME_SETTING }

    private static List<SettingsBar> withoutSettings() {
        return new ArrayList<>(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL, SettingsBar.MORE));
    }

    @Test public void showSettingsTabPutsMessengersSettingsTabAtTheEndOfTheBar() {
        List<SettingsBar> stock = withoutSettings();
        assertSame("Off leaves Messenger's bar alone", stock, Settings.visibleTabs(stock));
        assertNull(Settings.hookErrors.get(Settings.SHOW_SETTINGS_TAB));

        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_SETTINGS_TAB, true).commit();
        assertEquals(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL, SettingsBar.MORE, SettingsBar.ME_SETTING),
            Settings.visibleTabs(withoutSettings()));
        assertTrue(Settings.lastActive(Settings.SHOW_SETTINGS_TAB) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        Settings.activeAt.clear();
        List<SettingsBar> already = new ArrayList<>(Arrays.asList(SettingsBar.values()));
        assertSame("A bar that already has it keeps Messenger's own list", already, Settings.visibleTabs(already));
        assertNull("Nothing was added, so it isn't a use", Settings.activeAt.get(Settings.SHOW_SETTINGS_TAB));
    }

    @Test public void theSettingsTabGoesOnTheEndWithOtherSwitchesTakingTheirOwnTabs() {
        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_SETTINGS_TAB, true).putBoolean("tab_notifications", true).commit();
        assertEquals(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.MORE, SettingsBar.ME_SETTING),
            Settings.visibleTabs(withoutSettings()));
        assertTrue(Settings.lastActive("tab_notifications") > 0);
        assertTrue(Settings.lastActive(Settings.SHOW_SETTINGS_TAB) > 0);
    }

    @Test public void showSettingsTabHoldsItsAnswerUntilARestart() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_SETTINGS_TAB, true).commit();
        assertTrue(Settings.visibleTabs(withoutSettings()).contains(SettingsBar.ME_SETTING));
        Settings.preferences.edit().putBoolean(Settings.SHOW_SETTINGS_TAB, false).commit();
        assertTrue("The bar keeps the tab it counted first", Settings.visibleTabs(withoutSettings()).contains(SettingsBar.ME_SETTING));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(Settings.SHOW_SETTINGS_TAB));

        restart();
        assertFalse(Settings.visibleTabs(withoutSettings()).contains(SettingsBar.ME_SETTING));
        Settings.preferences.edit().putBoolean(Settings.SHOW_SETTINGS_TAB, true).putBoolean("paused", true).commit();
        restart();
        assertFalse("Pause takes it away after the restart", Settings.visibleTabs(withoutSettings()).contains(SettingsBar.ME_SETTING));
    }

    @Test public void withNoSettingsTabToAddTheBarStaysAsBuiltAndTheRowSaysSo() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_SETTINGS_TAB, true).commit();
        List<Tab> noConstant = bar();
        assertSame(noConstant, Settings.visibleTabs(noConstant));
        assertEquals(List.of(Tab.values()), noConstant);
        assertNotNull(Settings.hookErrors.get(Settings.SHOW_SETTINGS_TAB));
        assertNull(Settings.activeAt.get(Settings.SHOW_SETTINGS_TAB));
    }

    @Test public void somethingThatIsntATabConstantStays() {
        Settings.preferences.edit().putBoolean("tab_people", true).commit();
        List<Object> odd = new ArrayList<>(Arrays.asList("PEOPLE", null, Tab.PEOPLE));
        assertEquals(Arrays.asList("PEOPLE", null), Settings.visibleTabs(odd));
    }

    /** A list that breaks on its first tab, before any tab could say whose switch it is. */
    private static List<Tab> broken() {
        return new AbstractList<Tab>() {
            @Override public Tab get(int index) { throw new IllegalStateException("moved"); }
            @Override public int size() { return 4; }
        };
    }

    @Test public void aFailureHandsBackMessengersListAndGoesOnTheSwitchesThatAreOn() {
        Settings.preferences.edit().putBoolean("meta_ai", true).commit();
        List<Tab> tabs = broken();
        assertSame(tabs, Settings.visibleTabs(tabs));
        assertEquals("Only Meta AI is on, so only its row says so", Collections.singleton("meta_ai"), Settings.hookErrors.keySet());

        Settings.hookErrors.clear();
        Settings.preferences.edit().putBoolean("meta_ai", false).putBoolean("tab_people", true).putBoolean("tab_notifications", true).commit();
        Settings.visibleTabs(broken());
        assertEquals(new HashSet<>(List.of("tab_people", "tab_notifications")), Settings.hookErrors.keySet());

        Settings.hookErrors.clear();
        Settings.preferences.edit().clear().putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        Settings.visibleTabs(broken());
        assertEquals(Collections.singleton(Settings.SHOW_PEOPLE_TAB), Settings.hookErrors.keySet());

        Settings.hookErrors.clear();
        Settings.preferences.edit().clear().commit();
        assertNotNull(Settings.visibleTabs(broken()));
        assertTrue("With every switch off no row takes the blame", Settings.hookErrors.isEmpty());
    }

    /** 587's tab enum has CREATION, the tab Instants lives in, though most accounts' layouts leave it out of the bar (#216). */
    enum CreationBar { INBOX, PEOPLE, CREATION, JEWEL, MORE, ME_SETTING }

    private static List<CreationBar> withoutInstants() {
        return new ArrayList<>(List.of(CreationBar.INBOX, CreationBar.PEOPLE, CreationBar.JEWEL, CreationBar.MORE));
    }

    @Test public void showInstantsTabPutsTheCreationTabInTheMiddleOfTheBar() {
        List<CreationBar> stock = withoutInstants();
        assertSame("Off leaves Messenger's bar alone", stock, Settings.visibleTabs(stock));

        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, true).commit();
        assertEquals(List.of(CreationBar.INBOX, CreationBar.PEOPLE, CreationBar.CREATION, CreationBar.JEWEL, CreationBar.MORE),
            Settings.visibleTabs(withoutInstants()));
        assertTrue(Settings.lastActive(Settings.SHOW_INSTANTS_TAB) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        Settings.activeAt.clear();
        List<CreationBar> already = new ArrayList<>(List.of(CreationBar.INBOX, CreationBar.CREATION, CreationBar.JEWEL));
        assertSame("A bar that already has it keeps Messenger's own list", already, Settings.visibleTabs(already));
        assertNull("Nothing was added, so it isn't a use", Settings.activeAt.get(Settings.SHOW_INSTANTS_TAB));
    }

    /** Messenger's own layouts with the tab put it third: Chats, Meta AI, Instants, Notifications. */
    @Test public void instantsLandsWhereMessengersOwnLayoutsPutIt() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, true).commit();
        assertEquals(List.of(CreationBar.INBOX, CreationBar.PEOPLE, CreationBar.CREATION, CreationBar.JEWEL),
            Settings.visibleTabs(new ArrayList<>(List.of(CreationBar.INBOX, CreationBar.PEOPLE, CreationBar.JEWEL))));
        assertEquals(List.of(CreationBar.INBOX, CreationBar.CREATION, CreationBar.JEWEL),
            Settings.visibleTabs(new ArrayList<>(List.of(CreationBar.INBOX, CreationBar.JEWEL))));
    }

    @Test public void instantsGoesInOnceTheOtherSwitchesHaveHadTheirSay() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, true).putBoolean(Settings.SHOW_SETTINGS_TAB, true)
            .putBoolean("tab_notifications", true).commit();
        assertEquals(List.of(CreationBar.INBOX, CreationBar.PEOPLE, CreationBar.CREATION, CreationBar.MORE, CreationBar.ME_SETTING),
            Settings.visibleTabs(withoutInstants()));
        assertTrue(Settings.lastActive(Settings.SHOW_INSTANTS_TAB) > 0);
        assertTrue(Settings.lastActive(Settings.SHOW_SETTINGS_TAB) > 0);
    }

    @Test public void showInstantsTabHoldsItsAnswerUntilARestart() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, true).commit();
        assertTrue(Settings.visibleTabs(withoutInstants()).contains(CreationBar.CREATION));
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, false).commit();
        assertTrue("The bar keeps the tab it counted first", Settings.visibleTabs(withoutInstants()).contains(CreationBar.CREATION));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(Settings.SHOW_INSTANTS_TAB));

        restart();
        assertFalse(Settings.visibleTabs(withoutInstants()).contains(CreationBar.CREATION));
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, true).putBoolean("paused", true).commit();
        restart();
        assertFalse("Pause takes it away after the restart", Settings.visibleTabs(withoutInstants()).contains(CreationBar.CREATION));
    }

    @Test public void withNoCreationTabToAddTheBarStaysAsBuiltAndTheRowSaysSo() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_INSTANTS_TAB, true).commit();
        List<Tab> noConstant = bar();
        assertSame(noConstant, Settings.visibleTabs(noConstant));
        assertEquals(List.of(Tab.values()), noConstant);
        assertNotNull(Settings.hookErrors.get(Settings.SHOW_INSTANTS_TAB));
        assertNull(Settings.activeAt.get(Settings.SHOW_INSTANTS_TAB));
    }

    @Test public void theInstantsRowSitsUnderTheSettingsTabRowAndStartsOff() {
        int settings = -1, instants = -1;
        for (int i = 0; i < SettingsActivity.CONTROLS.length; i++) {
            if (SettingsActivity.CONTROLS[i][0].equals(Settings.SHOW_SETTINGS_TAB)) settings = i;
            if (SettingsActivity.CONTROLS[i][0].equals(Settings.SHOW_INSTANTS_TAB)) instants = i;
        }
        assertEquals(settings + 1, instants);
        assertEquals("Show Instants tab", SettingsActivity.CONTROLS[instants][1]);
        assertEquals("tab_bar", SettingsActivity.CONTROLS[instants][3]);
        assertFalse(Settings.preferences.getBoolean(Settings.SHOW_INSTANTS_TAB, false));
    }

    @Test public void showMenuTabTurnsMessengersNoIntoAYesUntilARestart() {
        assertTrue("A yes from Messenger stays a yes", Settings.menuTab(1));
        assertFalse("Off leaves Messenger's no", Settings.menuTab(0));
        assertNull(Settings.activeAt.get(Settings.SHOW_MENU_TAB));

        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).commit();
        assertTrue(Settings.menuTab(0));
        assertTrue(Settings.lastActive(Settings.SHOW_MENU_TAB) > 0);
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, false).commit();
        assertTrue("The side menu and the bar keep the first answer until a restart", Settings.menuTab(0));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(Settings.SHOW_MENU_TAB));

        restart();
        assertFalse(Settings.menuTab(0));
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).putBoolean("paused", true).commit();
        restart();
        assertFalse("Pause gives Messenger's answer back after the restart", Settings.menuTab(0));
        Settings.preferences.edit().putBoolean("paused", false).commit();
        Settings.installed = Collections.emptySet();
        restart();
        assertFalse("Without the patch the answer is Messenger's", Settings.menuTab(0));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** 588's bar on an account that gets the side menu: no Menu tab, which the enum calls MORE (#207). */
    private static List<SettingsBar> sideMenuBar() {
        return new ArrayList<>(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL));
    }

    @Test public void showMenuTabPutsMenuInABarThatStillLacksIt() {
        List<SettingsBar> stock = sideMenuBar();
        assertSame("Off leaves Messenger's bar alone", stock, Settings.visibleTabs(stock));

        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).commit();
        assertEquals(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL, SettingsBar.MORE), Settings.visibleTabs(sideMenuBar()));
        assertTrue(Settings.lastActive(Settings.SHOW_MENU_TAB) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        // Where Messenger's settings tab took Menu's place, Menu goes ahead of it so the account picture stays last.
        List<SettingsBar> withSettings = new ArrayList<>(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL, SettingsBar.ME_SETTING));
        assertEquals(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL, SettingsBar.MORE, SettingsBar.ME_SETTING),
            Settings.visibleTabs(withSettings));

        Settings.activeAt.clear();
        List<SettingsBar> already = withoutSettings();
        assertSame("Once the check's yes put Menu in, Messenger's own list stays", already, Settings.visibleTabs(already));
        assertNull("Nothing was added, so it isn't a use", Settings.activeAt.get(Settings.SHOW_MENU_TAB));
    }

    @Test public void menuGoesAheadOfTheSettingsTabThatShowSettingsTabAdds() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).putBoolean(Settings.SHOW_SETTINGS_TAB, true).commit();
        assertEquals(List.of(SettingsBar.INBOX, SettingsBar.PEOPLE, SettingsBar.JEWEL, SettingsBar.MORE, SettingsBar.ME_SETTING),
            Settings.visibleTabs(sideMenuBar()));
        assertTrue(Settings.lastActive(Settings.SHOW_MENU_TAB) > 0);
        assertTrue(Settings.lastActive(Settings.SHOW_SETTINGS_TAB) > 0);
    }

    @Test public void theBarAndTheCheckHoldTheSameAnswer() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).commit();
        assertTrue(Settings.menuTab(0));
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, false).commit();
        assertTrue("The bar keeps the answer the check gave first", Settings.visibleTabs(sideMenuBar()).contains(SettingsBar.MORE));

        restart();
        assertFalse(Settings.visibleTabs(sideMenuBar()).contains(SettingsBar.MORE));
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).commit();
        assertFalse("The check keeps the bar's answer too", Settings.menuTab(0));
    }

    /** Messenger's tab enum if a build drops its Menu constant. */
    enum NoMenuBar { INBOX, PEOPLE, JEWEL }

    @Test public void withNoMenuTabToAddTheBarStaysAsBuiltAndTheRowSaysSo() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_MENU_TAB, true).commit();
        List<NoMenuBar> noConstant = new ArrayList<>(Arrays.asList(NoMenuBar.values()));
        assertSame(noConstant, Settings.visibleTabs(noConstant));
        assertEquals(List.of(NoMenuBar.values()), noConstant);
        assertNotNull(Settings.hookErrors.get(Settings.SHOW_MENU_TAB));
        assertNull(Settings.activeAt.get(Settings.SHOW_MENU_TAB));
    }

    @Test public void theMenuRowSitsUnderTheInstantsRowsAndStartsOff() {
        int instants = -1, menu = -1;
        for (int i = 0; i < SettingsActivity.CONTROLS.length; i++) {
            if (SettingsActivity.CONTROLS[i][0].equals("instants_button")) instants = i;
            if (SettingsActivity.CONTROLS[i][0].equals(Settings.SHOW_MENU_TAB)) menu = i;
        }
        // Show Instants tab and Hide the Instants button go together, so the Menu row comes after both.
        assertEquals(instants + 1, menu);
        assertEquals("Show Menu tab", SettingsActivity.CONTROLS[menu][1]);
        assertEquals("tab_bar", SettingsActivity.CONTROLS[menu][3]);
        assertFalse(Settings.preferences.getBoolean(Settings.SHOW_MENU_TAB, false));
    }

    /** 591's tab enum names Search too, the tab Messenger's builder adds for some accounts (#435). */
    enum SearchBar { INBOX, PEOPLE, JEWEL, SEARCH, MORE, ME_SETTING }

    // #435: Show Search tab puts Search where Messenger's own builder does, ahead of the first Menu or settings tab.
    @Test public void showSearchTabPutsSearchAheadOfMenuOrTheSettingsTabElseLast() {
        List<SearchBar> stock = new ArrayList<>(List.of(SearchBar.INBOX, SearchBar.PEOPLE, SearchBar.MORE));
        assertSame("Off leaves Messenger's bar alone", stock, Settings.visibleTabs(stock));

        restart();
        Settings.preferences.edit().putBoolean(Settings.SHOW_SEARCH_TAB, true).commit();
        assertEquals(List.of(SearchBar.INBOX, SearchBar.PEOPLE, SearchBar.SEARCH, SearchBar.MORE),
            Settings.visibleTabs(new ArrayList<>(List.of(SearchBar.INBOX, SearchBar.PEOPLE, SearchBar.MORE))));
        assertEquals(List.of(SearchBar.INBOX, SearchBar.JEWEL, SearchBar.SEARCH, SearchBar.ME_SETTING),
            Settings.visibleTabs(new ArrayList<>(List.of(SearchBar.INBOX, SearchBar.JEWEL, SearchBar.ME_SETTING))));
        assertEquals(List.of(SearchBar.INBOX, SearchBar.JEWEL, SearchBar.SEARCH),
            Settings.visibleTabs(new ArrayList<>(List.of(SearchBar.INBOX, SearchBar.JEWEL))));
        assertTrue(Settings.lastActive(Settings.SHOW_SEARCH_TAB) > 0);
        assertTrue(Settings.hookErrors.isEmpty());

        Settings.activeAt.clear();
        List<SearchBar> already = new ArrayList<>(List.of(SearchBar.INBOX, SearchBar.SEARCH, SearchBar.MORE));
        assertSame("A bar Messenger gave the tab keeps its own list", already, Settings.visibleTabs(already));
        assertNull(Settings.activeAt.get(Settings.SHOW_SEARCH_TAB));

        Settings.preferences.edit().putBoolean(Settings.SHOW_SEARCH_TAB, false).commit();
        assertTrue("The bar keeps the tab it counted first", Settings.visibleTabs(new ArrayList<>(List.of(SearchBar.INBOX))).contains(SearchBar.SEARCH));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(Settings.SHOW_SEARCH_TAB));
        restart();
        assertFalse(Settings.visibleTabs(new ArrayList<>(List.of(SearchBar.INBOX))).contains(SearchBar.SEARCH));
    }

    @Test public void searchGoesAheadOfTheMenuTabThatShowMenuTabAdds() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_SEARCH_TAB, true).putBoolean(Settings.SHOW_MENU_TAB, true).commit();
        assertEquals(List.of(SearchBar.INBOX, SearchBar.PEOPLE, SearchBar.JEWEL, SearchBar.SEARCH, SearchBar.MORE),
            Settings.visibleTabs(new ArrayList<>(List.of(SearchBar.INBOX, SearchBar.PEOPLE, SearchBar.JEWEL))));
    }

    @Test public void withNoSearchTabToAddTheBarStaysAsBuiltAndTheRowSaysSo() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_SEARCH_TAB, true).commit();
        List<CreationBar> noConstant = withoutInstants();
        assertSame(noConstant, Settings.visibleTabs(noConstant));
        assertNotNull(Settings.hookErrors.get(Settings.SHOW_SEARCH_TAB));
        assertNull(Settings.activeAt.get(Settings.SHOW_SEARCH_TAB));
    }

    @Test public void theSearchTabRowSitsUnderKeepTheSearchBarAndStartsOff() {
        int bar = -1, tab = -1;
        for (int i = 0; i < SettingsActivity.CONTROLS.length; i++) {
            if (SettingsActivity.CONTROLS[i][0].equals(Settings.SEARCH_BAR)) bar = i;
            if (SettingsActivity.CONTROLS[i][0].equals(Settings.SHOW_SEARCH_TAB)) tab = i;
        }
        assertEquals(bar + 1, tab);
        assertEquals("Show Search tab", SettingsActivity.CONTROLS[tab][1]);
        assertEquals("search", SettingsActivity.CONTROLS[tab][3]);
        assertFalse(Settings.preferences.getBoolean(Settings.SHOW_SEARCH_TAB, false));
        assertTrue(Settings.opensSearch(SearchBar.SEARCH));
        assertFalse(Settings.opensSearch(SearchBar.MORE));
        assertFalse(Settings.opensSearch("SEARCH"));
    }

    // #383: some accounts get the Instants tab in the middle of the bar from Messenger itself, a pencil that opens the
    // Instants camera. Hide Instants tab takes it off for the run, and Show Instants tab doesn't put it back.
    @Test public void hideInstantsTabTakesTheCreationTabAndWinsOverShowInstantsTab() {
        List<CreationBar> stock = new ArrayList<>(Arrays.asList(CreationBar.values()));
        assertSame("Off leaves the tab where Messenger put it", stock, Settings.visibleTabs(stock));

        restart();
        Settings.preferences.edit().putBoolean("tab_instants", true).commit();
        assertEquals(List.of(CreationBar.INBOX, CreationBar.PEOPLE, CreationBar.JEWEL, CreationBar.MORE, CreationBar.ME_SETTING),
            Settings.visibleTabs(new ArrayList<>(Arrays.asList(CreationBar.values()))));
        assertTrue(Settings.lastActive("tab_instants") > 0);
        Settings.preferences.edit().putBoolean("tab_instants", false).commit();
        assertEquals("The tab stays gone until a restart", Boolean.TRUE, Settings.heldUntilRestart("tab_instants"));

        restart();
        Settings.preferences.edit().putBoolean("tab_instants", true).putBoolean("tab_instants_show", true).commit();
        assertFalse("Hide wins over Show", Settings.visibleTabs(withoutInstants()).contains(CreationBar.CREATION));
    }
}
