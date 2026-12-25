// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.xml.dom.TestXml;
import org.junit.Test;

public class UltraScreensTest {
    private static final String P = "com.laurencedawson.reddit_sync.ui.preferences.";
    private static final String ROW = P + "defaults.SyncPreference";
    private static final String HEADER = P + "defaults.CategoryHeaderPreference";
    private static final String INFO = P + "CategoryInfoHeaderPreference";

    private static final String LOCAL_BACKUP = "<PreferenceCategory><" + HEADER + "/>" + row("backup_dir", "") + row("backup_all", "")
            + row("backup_restore", "") + "</PreferenceCategory>";
    private static final String BACKUP = screen(LOCAL_BACKUP + "<" + P + "custom.DividerPreference android:key='ultra_backup_divider'/>"
            + "<PreferenceCategory android:key='ultra_backup'><" + HEADER + "/><" + INFO + "/>" + row("ultra_backup_all", "")
            + row("ultra_backup_restore", "") + row("ultra_backup_delete", "") + "</PreferenceCategory>");

    private static final String PREVIEWS = "<PreferenceCategory android:key='ultra_enhancements'><" + P
            + "defaults.SyncCheckBoxPreference android:key='ultra_website_previews' android:defaultValue='true'/></PreferenceCategory>";
    private static final String ULTRA = screen("<PreferenceCategory android:key='ultra_cloud_section'>"
            + "<" + HEADER + " app:categoryTitle='Cloud services'/>"
            + row("ultra_cloud", "Backup and restore settings per-account to the cloud")
            + row("ultra_paint", "Highlight users with custom colors and built-in automatic cloud-sync")
            + row("ultra_tag", "Tag users with custom text and built-in automatic cloud-sync")
            + "</PreferenceCategory>" + PREVIEWS + "<PreferenceCategory android:key='ultra_perks'>"
            + row("ultra_disabled_cloud", "Backup setting to the cloud and share across devices")
            + row("ultra_disabled_paint", "Tag users with custom colors and automatically sync across devices")
            + row("ultra_disabled_tag", "Tag users with custom tags and automatically sync across devices")
            + "</PreferenceCategory><PreferenceCategory><" + HEADER + " app:categoryTitle='Terms and conditions'/>"
            + "<" + INFO + " app:categoryInfoTitle='Monthly and yearly subscriptions will automatically renew and can be cancelled any time.'/>"
            + "<" + INFO + " app:categoryInfoTitle='Cloud backups are available for the duration of your subscription and will be "
            + "automatically removed when your subscription expires. Backups can also be manually removed from the backups page of the "
            + "settings.'/><" + INFO + " app:categoryInfoTitle=''/></PreferenceCategory>");

    private static final String SETTINGS = screen("<PreferenceCategory android:key='ultra_wrapper'><" + P + "custom.RootPreference "
            + "android:title='Sync Ultra' android:summary='Website previews, cloud backup, translation &amp; more'/></PreferenceCategory>");

    @Test
    public void removesCloudBackupAndRewordsWhatStaysOnTheDevice() throws Exception {
        TestXml backup = new TestXml(BACKUP);
        TestXml ultra = new TestXml(ULTRA);
        TestXml settings = new TestXml(SETTINGS);
        UltraScreens.edit("cat_backup", backup.root());
        UltraScreens.edit("cat_ultra", ultra.root());
        UltraScreens.edit("cat_root", settings.root());
        assertEquals(new TestXml(screen(LOCAL_BACKUP)).toString(), backup.toString());
        String colors = "Highlight users with colors saved on this device";
        String tags = "Add custom tags saved on this device";
        assertEquals(new TestXml(screen("<PreferenceCategory android:key='ultra_cloud_section'>"
                + "<" + HEADER + " app:categoryTitle='On this device'/>" + row("ultra_paint", colors) + row("ultra_tag", tags)
                + "</PreferenceCategory>" + PREVIEWS.replace("'true'", "'false'") + "<PreferenceCategory android:key='ultra_perks'>"
                + row("ultra_disabled_paint", colors)
                + row("ultra_disabled_tag", tags) + "</PreferenceCategory>")).toString(), ultra.toString());
        assertEquals(new TestXml(SETTINGS.replace("Website previews, cloud backup, translation", "Website previews, translation")).toString(),
                settings.toString());
    }

    @Test
    public void refusesAnotherBackupScreen() throws Exception {
        String divider = "<" + P + "custom.DividerPreference android:key='ultra_backup_divider'/>";
        refuses(BACKUP, "PreferenceScreen", "PreferenceGroup");
        refuses(BACKUP, divider, "");
        refuses(BACKUP, divider, divider + divider);
        refuses(BACKUP, divider, "<PreferenceCategory>" + divider + "</PreferenceCategory>");
        refuses(BACKUP, divider, divider.replace("/>", "><a/></" + P + "custom.DividerPreference>"));
        refuses(BACKUP, "'ultra_backup'><" + HEADER, "'ultra_backup'><" + HEADER + " android:key=''");
        refuses(BACKUP, row("ultra_backup_delete", ""), "");
        refuses(BACKUP, row("ultra_backup_delete", ""), row("ultra_backup_delete", "") + row("another", ""));
        refuses(BACKUP, row("backup_all", ""), row("backup_all", "") + row("ultra_backup_all", ""));
        refuses(BACKUP, row("backup_all", ""), row("backup_all", "").replace(ROW, "Preference"));
        refuses(BACKUP, "<PreferenceCategory><", "<PreferenceCategory android:key='local'><");
    }

    @Test
    public void refusesAnotherUltraPage() throws Exception {
        String shortcut = row("ultra_cloud", "Backup and restore settings per-account to the cloud");
        refuses(ULTRA, "PreferenceScreen", "PreferenceGroup");
        refuses(ULTRA, "ultra_perks", "perks");
        refuses(ULTRA, shortcut, "");
        refuses(ULTRA, shortcut, shortcut.replace("/>", "><a/></" + ROW + ">"));
        refuses(ULTRA, "Tag users with custom text", "Tag users with text");
        refuses(ULTRA, "Cloud services", "Services");
        refuses(ULTRA, "<" + HEADER + " app:categoryTitle='Cloud services'/>", "<a><" + HEADER + " app:categoryTitle='Cloud services'/></a>");
        refuses(ULTRA, "can be cancelled any time", "can be cancelled");
        refuses(ULTRA, "app:categoryInfoTitle='Monthly", "app:categoryTitle='Monthly");
        refuses(ULTRA, "<PreferenceCategory><", "<PreferenceCategory android:key='terms'><");
        refuses(ULTRA, "<" + INFO + " app:categoryInfoTitle=''/>", "");
        refuses(ULTRA, " android:defaultValue='true'", "");
        refuses(ULTRA, "SyncCheckBoxPreference", "OtherPreference");
    }

    @Test
    public void refusesAnotherSettingsEntry() throws Exception {
        refuses(SETTINGS, "PreferenceScreen", "PreferenceGroup");
        refuses(SETTINGS, "cloud backup, ", "");
        refuses(SETTINGS, "Sync Ultra", "Ultra");
        refuses(SETTINGS, "ultra_wrapper", "wrapper");
        refuses(SETTINGS, "custom.RootPreference", "custom.OtherPreference");
    }

    /** With {@code from} replaced in the screen, there is no edit and nothing has changed. */
    private static void refuses(String screen, String from, String to) throws Exception {
        String changed = screen.replace(from, to);
        assertTrue(from, !changed.equals(screen));
        String name = screen.equals(BACKUP) ? "cat_backup" : screen.equals(ULTRA) ? "cat_ultra" : "cat_root";
        TestXml xml = new TestXml(changed);
        assertThrows(from + " -> " + to, IllegalStateException.class, () -> UltraScreens.edit(name, xml.root()));
        assertEquals("" + new TestXml(changed), "" + xml);
    }

    private static String screen(String content) {
        return "<PreferenceScreen xmlns:android='a' xmlns:app='b'>" + content + "</PreferenceScreen>";
    }

    private static String row(String key, String summary) {
        return "<" + ROW + " android:key='" + key + "' android:summary='" + summary + "'/>";
    }
}
