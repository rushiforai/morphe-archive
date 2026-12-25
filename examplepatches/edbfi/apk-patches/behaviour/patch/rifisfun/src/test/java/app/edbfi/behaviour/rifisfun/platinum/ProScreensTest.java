// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.platinum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.xml.dom.TestXml;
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
        return "<PreferenceScreen xmlns:android='a'>" + rows + "</PreferenceScreen>";
    }

    @Test
    public void removesTheRowsThatNeedServersThatAreGone() throws Exception {
        assertEdits("general_preferences", GENERAL, GENERAL.replace(" android:dependency='ADS_ENABLED'", ""));
        assertEdits("about_preferences", ABOUT, ABOUT.replace("<Preference android:key='UPGRADE'/>", ""));
        assertEdits("history_preferences", HISTORY, screen(""));
        assertEdits("notification_preferences", NOTIFICATIONS, screen(""));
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
            TestXml xml = new TestXml(changed[1]);
            assertThrows(changed[1], IllegalStateException.class, () -> ProScreens.edit(changed[0], xml.root()));
            assertEquals("" + new TestXml(changed[1]), "" + xml);
        }
    }

    @Test
    public void hidesTheThemeListAndItsRefresh() throws Exception {
        TestXml list = new TestXml("<View xmlns:android='a'/>");
        TestXml refresh = new TestXml("<item xmlns:android='a'/>");
        ProScreens.hideShopView(list.root());
        ProScreens.hideShopRefresh(refresh.root());
        assertEquals("gone", list.root().get("android:visibility"));
        assertEquals("false", refresh.root().get("android:visible"));
        assertThrows(IllegalStateException.class, () -> ProScreens.hideShopView(list.root()));
    }

    @Test
    public void dropsRequiresAdsFromASummary() {
        assertEquals("Swipe", ProTexts.withoutRequiresAds("Requires ads enabled. Swipe"));
        assertEquals("", ProTexts.withoutRequiresAds("Requires ads enabled"));
        assertNull(ProTexts.withoutRequiresAds("Swipe. Requires ads enabled"));
    }

    private static void assertEdits(String name, String before, String after) throws Exception {
        TestXml screen = new TestXml(before);
        ProScreens.edit(name, screen.root());
        assertEquals("" + new TestXml(after), "" + screen);
    }
}
