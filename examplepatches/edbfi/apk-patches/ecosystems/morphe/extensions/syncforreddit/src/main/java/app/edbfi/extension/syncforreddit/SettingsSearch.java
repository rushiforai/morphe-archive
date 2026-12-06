// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

/**
 * With Ultra on, Settings Search lists every row of Sync Ultra's and the backup screen. These rows are gone or never
 * show: the cloud backup shortcut and rows, the Manage and signup cards, and Restore removed comments. Reseam lists the
 * same keys in its {@code SettingsSearchEdits.kt}: change both.
 */
public final class SettingsSearch {
    private static final String[] RETIRED = {"ultra_cloud", "ultra_manage_preference", "ultra_signup_preference", "ultra_removed"};
    private static final String CLOUD_BACKUP = "ultra_backup_";

    private SettingsSearch() {}

    /** Whether Search leaves out the row with this key whatever the app says. */
    public static boolean isRetired(String key) {
        if (key == null) return false;
        for (String retired : RETIRED) {
            if (retired.equals(key)) return true;
        }
        return key.startsWith(CLOUD_BACKUP);
    }
}
