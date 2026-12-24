// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.settingssearch;

/**
 * With Ultra on, Settings Search lists every row of Sync Ultra's and the backup screen. These rows are gone or never
 * show: the cloud backup shortcut and rows, the Manage and signup cards, and Restore removed comments.
 */
public final class RetiredRows {
    private static final String[] RETIRED = {"ultra_cloud", "ultra_manage_preference", "ultra_signup_preference", "ultra_removed"};
    private static final String CLOUD_BACKUP = "ultra_backup_";
    /** The key of the promotions Search always leaves out. */
    static final String UNLISTED = "ultra_disabled";

    private RetiredRows() {}

    /**
     * The key Search checks a row by before it lists it: the row's own, or one Search never lists for a row that is
     * retired or not {@code shown} on its screen. Search reads each screen's layout without the screen's own code.
     */
    public static String searchKey(String key, boolean shown) {
        return shown && !isRetired(key) ? key : UNLISTED;
    }

    /** Whether the row with this key is gone or never shows. */
    static boolean isRetired(String key) {
        if (key == null) return false;
        for (String retired : RETIRED) {
            if (retired.equals(key)) return true;
        }
        return key.startsWith(CLOUD_BACKUP);
    }
}
