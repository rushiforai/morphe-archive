// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.settingssearch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RetiredRowsTest {
    @Test
    public void leavesOutTheCloudPurchaseAndRestoreRows() {
        for (String key : new String[] {"ultra_cloud", "ultra_manage_preference", "ultra_signup_preference", "ultra_removed",
                "ultra_backup_all", "ultra_backup_restore", "ultra_backup_delete", "ultra_backup_divider"}) {
            assertTrue(key, RetiredRows.isRetired(key));
        }
    }

    @Test
    public void keepsTheOtherRows() {
        for (String key : new String[] {"ultra_website_previews", "ultra_paint", "ultra_tag", "ultra_translate", "ultra_cloud_section",
                "ultra_support", "backup_all", "backup_restore", "backup_dir", "ultra_removed_x"}) {
            assertFalse(key, RetiredRows.isRetired(key));
        }
        assertFalse(RetiredRows.isRetired(null));
        assertFalse(RetiredRows.isRetired(""));
    }

    @Test
    public void searchChecksAHiddenOrRetiredRowByAKeyItNeverLists() {
        assertEquals("ultra_paint", RetiredRows.searchKey("ultra_paint", true));
        assertNull(RetiredRows.searchKey(null, true));
        assertEquals(RetiredRows.UNLISTED, RetiredRows.searchKey("ultra_paint", false));
        assertEquals(RetiredRows.UNLISTED, RetiredRows.searchKey("ultra_cloud", true));
    }
}
