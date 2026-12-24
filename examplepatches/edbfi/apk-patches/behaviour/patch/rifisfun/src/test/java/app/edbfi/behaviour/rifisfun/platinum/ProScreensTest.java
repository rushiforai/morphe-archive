// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.platinum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.xml.dom.TestXml;
import java.util.Arrays;
import org.junit.Test;

public class ProScreensTest {
    private static final String SWITCH = "com.andrewshu.android.reddit.settings.CheckIfEnabledCheckBoxPreference";
    private static final String GENERAL = screen("<" + SWITCH + " android:key='MODERATOR_ENABLED' android:dependency='ADS_ENABLED'/>");
    private static final String ABOUT = screen("<Preference android:key='UPGRADE'/><Preference android:key='OTHER'/>");
    private static final String HISTORY = screen("<" + SWITCH + " android:key='SYNCCIT_ENABLED'/><Preference android:key='SYNCCIT_PREFS'/>");
    private static final String NEW_POSTS = "<" + SWITCH + " android:key='ENABLE_NEW_POST_NOTIFICATIONS'/>";
    private static final String MANAGE = "<Preference android:key='MANAGE_NEW_POST_NOTIFICATIONS'/>";
    private static final String NOTIFICATIONS = screen("<PreferenceCategory>" + NEW_POSTS + MANAGE + "</PreferenceCategory>");

    private static String screen(String rows) {
        return "<PreferenceScreen xmlns:android='a' xmlns:app='b'>" + rows + "</PreferenceScreen>";
    }

    @Test
    public void hidesTheRowsThatNeedServersThatAreGone() throws Exception {
        String hidden = " app:isPreferenceVisible='false'";
        assertEdits("general_preferences", GENERAL, GENERAL.replace(" android:dependency='ADS_ENABLED'", ""));
        assertEdits("about_preferences", ABOUT, ABOUT.replace("'UPGRADE'", "'UPGRADE'" + hidden));
        assertEdits("history_preferences", HISTORY, HISTORY.replace("'/>", "'" + hidden + "/>"));
        assertEdits("notification_preferences", NOTIFICATIONS,
                NOTIFICATIONS.replace("'/>", "'" + hidden + "/>").replace("Category>" + "<com", "Category" + hidden + "><com"));
    }

    @Test
    public void refusesAnotherScreen() throws Exception {
        for (String[] changed : new String[][] {
            {"general_preferences", GENERAL.replace("ADS_ENABLED", "OTHER")},
            {"about_preferences", ABOUT.replace("OTHER", "UPGRADE")},
            {"about_preferences", ABOUT.replace("UPGRADE", "GONE")},
            {"history_preferences", HISTORY.replace(SWITCH, "Preference")},
            {"notification_preferences", NOTIFICATIONS.replace(MANAGE, MANAGE + MANAGE)},
            {"notification_preferences", NOTIFICATIONS.replace(MANAGE, MANAGE + "<Preference android:key='OTHER'/>")},
            {"notification_preferences", screen(NEW_POSTS + MANAGE)},
        }) {
            assertThrows(changed[1], IllegalStateException.class, () -> ProScreens.edit(changed[0], new TestXml(changed[1]).root()));
        }
    }

    @Test
    public void hidesTheThemeListAndItsRefresh() throws Exception {
        TestXml list = new TestXml("<View xmlns:android='a'/>");
        TestXml refresh = new TestXml("<item xmlns:android='a'/>");
        ProScreens.hideShop(Arrays.asList(list.root()), refresh.root()).run();
        assertEquals("gone", list.root().get("android:visibility"));
        assertEquals("false", refresh.root().get("android:visible"));
        assertThrows(IllegalStateException.class, () -> ProScreens.hideShop(Arrays.asList(list.root()), refresh.root()));
    }

    @Test
    public void dropsRequiresAdsFromASummary() {
        assertEquals("Swipe", ProTexts.withoutRequiresAds("Requires ads enabled. Swipe"));
        assertEquals("", ProTexts.withoutRequiresAds("Requires ads enabled"));
        assertNull(ProTexts.withoutRequiresAds("Swipe. Requires ads enabled"));
    }

    private static void assertEdits(String name, String before, String after) throws Exception {
        TestXml screen = new TestXml(before);
        Runnable edit = ProScreens.edit(name, screen.root());
        assertEquals("" + new TestXml(before), "" + screen);
        edit.run();
        assertEquals("" + new TestXml(after), "" + screen);
    }
}
