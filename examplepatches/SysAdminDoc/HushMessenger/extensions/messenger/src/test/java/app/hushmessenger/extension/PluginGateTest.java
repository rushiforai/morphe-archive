package app.hushmessenger.extension;

import java.util.HashSet;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/**
 * Messenger asks one gate, by each plugin's full class name, whether the plugin may be built (#207). Show People tab lets
 * the People tab's content through on accounts whose kill switch took it, Hide QR code keeps the QR code plugins out and
 * Hide the Get started tip keeps out the empty chat list's prompt. Every answer is held for the run.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class PluginGateTest {
    private static final String QR_BUTTON = "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.qrcodebutton.qrcodetoolbarbutton.QrCodeToolBarButtonImplementation";
    private static final String QR_FOLDER = "com.facebook.messaging.navigation.plugins.qrcodefolder.folderitem.QrCodeFolderItem";
    private static final String QR_SETTING = "com.facebook.messaging.qrcode.plugins.mesettings.QrCodeSetting";
    private Set<String> shipped;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        shipped = Settings.installed;
        // The two new switches ship with their hook, so the preview manifest doesn't list them yet.
        Set<String> installed = new HashSet<>(shipped);
        installed.add(PluginGate.QR_CODE);
        installed.add(PluginGate.GET_STARTED_TIP);
        Settings.installed = installed;
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        restart();
    }

    /** What a Messenger restart clears: the answers held for the run. */
    @After public void restart() {
        Settings.bottomTabs.clear();
        PluginGate.resetForTests();
    }

    @After public void putTheShippedSwitchesBack() {
        if (shipped != null) Settings.installed = shipped;
    }

    @Test public void withEveryoneOffMessengerAnswersForItsOwnPlugins() {
        for (String plugin : PluginGate.SWITCHES.keySet()) assertEquals(plugin, 0, PluginGate.answer(plugin));
        assertFalse(PluginGate.hideSearchQr());
        assertTrue(Settings.activeAt.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void pluginsNoSwitchAnswersForAreMessengers() {
        Settings.preferences.edit().putBoolean(PluginGate.QR_CODE, true).putBoolean(PluginGate.GET_STARTED_TIP, true)
            .putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        assertEquals(0, PluginGate.answer("com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.composebutton.ComposeButtonImplementation"));
        assertEquals(0, PluginGate.answer(null));
        assertEquals(0, PluginGate.answer(""));
        assertTrue(Settings.activeAt.isEmpty());
    }

    @Test public void hideQrCodeKeepsEveryQrPluginOutAndTheSearchBarsButtonToo() {
        Settings.preferences.edit().putBoolean(PluginGate.QR_CODE, true).commit();
        assertEquals(-1, PluginGate.answer(QR_BUTTON));
        assertEquals(-1, PluginGate.answer(QR_FOLDER));
        assertEquals(-1, PluginGate.answer(QR_SETTING));
        assertTrue(PluginGate.hideSearchQr());
        assertTrue(Settings.lastActive(PluginGate.QR_CODE) > 0);
        assertEquals("The tip and the People tab aren't touched", 0, PluginGate.answer(PluginGate.EMPTY_CHAT_LIST));
        assertEquals(0, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void hideTheGetStartedTipKeepsOnlyTheEmptyListsPluginOut() {
        Settings.preferences.edit().putBoolean(PluginGate.GET_STARTED_TIP, true).commit();
        assertEquals(-1, PluginGate.answer(PluginGate.EMPTY_CHAT_LIST));
        assertTrue(Settings.lastActive(PluginGate.GET_STARTED_TIP) > 0);
        assertEquals(0, PluginGate.answer(QR_BUTTON));
        assertFalse(PluginGate.hideSearchQr());
        assertNull(Settings.activeAt.get(PluginGate.QR_CODE));
    }

    @Test public void showPeopleTabLetsTheTabsContentThroughTheKillSwitch() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        assertEquals(1, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));
        assertTrue(Settings.lastActive(Settings.SHOW_PEOPLE_TAB) > 0);
        assertEquals("The tab bar reads the same held answer", Boolean.TRUE, Settings.bottomTabs.get(Settings.SHOW_PEOPLE_TAB));
    }

    // #435: the Search tab's button throws without its plugin, and the top bar's search icon would be a second way in.
    @Test public void showSearchTabLetsTheTabsContentInAndKeepsTheTopBarIconOutUntilARestart() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_SEARCH_TAB, true).commit();
        assertEquals(1, PluginGate.answer(PluginGate.SEARCH_TAB_CONTENT));
        assertEquals(-1, PluginGate.answer(PluginGate.SEARCH_BUTTON));
        assertTrue(Settings.lastActive(Settings.SHOW_SEARCH_TAB) > 0);
        assertEquals("The tab bar reads the same held answer", Boolean.TRUE, Settings.bottomTabs.get(Settings.SHOW_SEARCH_TAB));
        assertEquals("Nothing else changes", 0, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));

        Settings.preferences.edit().putBoolean(Settings.SHOW_SEARCH_TAB, false).commit();
        assertEquals(1, PluginGate.answer(PluginGate.SEARCH_TAB_CONTENT));
        restart();
        assertEquals(0, PluginGate.answer(PluginGate.SEARCH_TAB_CONTENT));
        assertEquals(0, PluginGate.answer(PluginGate.SEARCH_BUTTON));
        assertTrue(shipped.contains(Settings.SHOW_SEARCH_TAB));
    }

    @Test public void hidePeopleTabWinsAndTheContentStaysMessengers() {
        Settings.preferences.edit().putBoolean(Settings.SHOW_PEOPLE_TAB, true).putBoolean("tab_people", true).commit();
        assertEquals(0, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));
        assertNull(Settings.activeAt.get(Settings.SHOW_PEOPLE_TAB));
    }

    @Test public void theAnswersHoldUntilARestart() {
        Settings.preferences.edit().putBoolean(PluginGate.QR_CODE, true).putBoolean(PluginGate.GET_STARTED_TIP, true)
            .putBoolean(Settings.SHOW_PEOPLE_TAB, true).commit();
        assertEquals(-1, PluginGate.answer(QR_BUTTON));
        assertEquals(-1, PluginGate.answer(PluginGate.EMPTY_CHAT_LIST));
        assertEquals(1, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));

        Settings.preferences.edit().putBoolean(PluginGate.QR_CODE, false).putBoolean(PluginGate.GET_STARTED_TIP, false)
            .putBoolean(Settings.SHOW_PEOPLE_TAB, false).commit();
        assertEquals("Messenger built its plugins already", -1, PluginGate.answer(QR_SETTING));
        assertTrue("The search bar agrees with the top bar", PluginGate.hideSearchQr());
        assertEquals(-1, PluginGate.answer(PluginGate.EMPTY_CHAT_LIST));
        assertEquals(1, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(PluginGate.QR_CODE));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(PluginGate.GET_STARTED_TIP));
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(Settings.SHOW_PEOPLE_TAB));

        restart();
        assertEquals(0, PluginGate.answer(QR_BUTTON));
        assertFalse(PluginGate.hideSearchQr());
        assertEquals(0, PluginGate.answer(PluginGate.EMPTY_CHAT_LIST));
        assertEquals(0, PluginGate.answer(PluginGate.PEOPLE_TAB_CONTENT));
        assertNull(Settings.heldUntilRestart(PluginGate.QR_CODE));

        Settings.preferences.edit().putBoolean(PluginGate.QR_CODE, true).commit();
        assertEquals("Turned on after the first ask, it waits for a restart", 0, PluginGate.answer(QR_BUTTON));
        assertEquals(Boolean.FALSE, Settings.heldUntilRestart(PluginGate.QR_CODE));
    }

    @Test public void pauseAndSafeModeLeaveEveryPluginToMessenger() {
        for (String state : new String[] {"paused", "safe"}) {
            Settings.preferences.edit().clear().putBoolean(PluginGate.QR_CODE, true).putBoolean(PluginGate.GET_STARTED_TIP, true)
                .putBoolean(Settings.SHOW_PEOPLE_TAB, true)
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
            restart();
            for (String plugin : PluginGate.SWITCHES.keySet()) assertEquals(state + " " + plugin, 0, PluginGate.answer(plugin));
            assertFalse(state, PluginGate.hideSearchQr());
            assertTrue(state, Settings.activeAt.isEmpty());
            assertTrue(state, Settings.hookErrors.isEmpty());
        }
    }

    @Test public void aFailureIsRecordedAndMessengerKeepsItsOwnAnswer() {
        Settings.preferences.edit().putBoolean(PluginGate.QR_CODE, true).commit();
        Settings.installed = null;
        assertEquals(0, PluginGate.answer(QR_BUTTON));
        assertNotNull(Settings.hookErrors.get(PluginGate.QR_CODE));
        Settings.hookErrors.clear();
        assertFalse(PluginGate.hideSearchQr());
        assertNotNull(Settings.hookErrors.get(PluginGate.QR_CODE));
        assertNull(Settings.activeAt.get(PluginGate.QR_CODE));
    }

    @Test public void showPeopleTabShipsWithTheExtension() {
        assertTrue(shipped.contains(Settings.SHOW_PEOPLE_TAB));
    }
}
